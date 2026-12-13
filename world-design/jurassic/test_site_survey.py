"""Bounded jobs, native saved columns and archived reference provenance."""
import io
import json
from pathlib import Path
import tarfile
import tempfile
import unittest

import generate
import runtime
import site_survey as survey
from test_native_render import chunk_nbt, write_region


class SiteSurveyTests(unittest.TestCase):
    def test_gate_requires_model_materials_and_full_clearance(self):
        blocks = json.loads((generate.GATE / "gate-model.json").read_bytes())["blocks"]
        samples = {}
        for x, y, z, state in blocks:
            column = samples.setdefault((-x, 4-z), (None, dict.fromkeys(range(1, 16), "air")))[1]
            column[y] = state.split("[")[0].removeprefix("minecraft:")
        self.assertEqual(survey.check_gate(samples, 0, 0, blocks)["model_materials"], 1456)
        samples[6, -4][1][15] = "jungle_leaves"
        with self.assertRaisesRegex(ValueError, "passage obstructed"):
            survey.check_gate(samples, 0, 0, blocks)
        samples[9, 3][1][6] = "air"
        with self.assertRaisesRegex(ValueError, "model mismatch"):
            survey.check_gate(samples, 0, 0, blocks)

    def test_survey_covers_anchors_access_and_signature_offsets_including_child_rooms(self):
        config, definitions = generate.load()
        sites = definitions["landmarks"]
        self.assertEqual({s["island"] for s in sites}, {i["id"] for i in config["islands"]})
        self.assertEqual(survey.SIGNATURES.keys(), {s["id"] for s in sites})
        areas = survey.survey_plan(sites)
        self.assertTrue(all(0 <= z1 - z0 < 128 and 0 <= x1 - x0 < 128 for x0, z0, x1, z1 in areas))
        covered = set.union(*(survey.chunks(bounds) for bounds in areas))
        self.assertLessEqual(len(covered), 30000)
        for site in sites:
            x, z = site["position"]
            dx, dz = (n // 2 for n in site["extent"])
            footprint = survey.chunk_bounds(x - dx, z - dz, x + dx, z + dz)
            self.assertTrue(survey.chunks(footprint) <= covered, site["id"])
            markers = [(x + dx, z + dz) for dx, dz, _ in survey.SIGNATURES.get(site["id"], ())]
            for px, pz in [site["position"], *site["access"], *markers]:
                self.assertIn((px // 16, pz // 16), covered, site["id"])

    def test_outlying_child_room_is_not_covered_by_parent(self):
        _, definitions = generate.load()
        sites = definitions["landmarks"]
        next(s for s in sites if s.get("parent_id"))["position"] = [0, 0]
        with self.assertRaisesRegex(ValueError, "Uncovered site footprint"):
            survey.survey_plan(sites)

    def test_downstream_bend_and_banks_are_in_the_river_survey(self):
        river = next(s for s in generate.load()[1]["landmarks"] if s["id"] == "sorna_river_route")
        areas = survey.survey_plan([river])
        covered = set.union(*(survey.chunks(bounds) for bounds in areas))
        downstream = river["route"][river["route"].index(river["position"]):]
        for x, z in survey.centerline(downstream):
            for dx, dz in ((0, 0), (0, 16), (0, -16), (16, 0), (-16, 0)):
                self.assertIn(((x+dx)//16, (z+dz)//16), covered)

    def test_chunk_bounds_floor_at_negative_edges_and_reject_out_of_border(self):
        self.assertEqual(survey.chunk_bounds(-17, -16, -1, 0), (-2, -1, -1, 0))
        for bounds in ((-16385, 0, 0, 0), (0, 0, 0, 16384), (1, 0, 0, 0)):
            with self.assertRaises(ValueError):
                survey.chunk_bounds(*bounds)

    def test_tour_centerline_checks_intermediate_columns_for_headroom_and_steps(self):
        route = list(survey.centerline([(-2, 0), (0, 0), (0, 1)]))
        self.assertEqual(route, [(-2, 0), (-1, 0), (0, 0), (0, 1)])
        samples = {p: (None, {63: "gravel", 64: "air", 65: "air"}) for p in route}
        samples[0, 1] = None, {64: "coarse_dirt", 65: "air", 66: "air"}
        self.assertEqual(survey.tour_profile(samples, route)["largest_step"], 1)
        samples[-1, 0][1][65] = "jungle_log"
        with self.assertRaisesRegex(ValueError, "air blocks"):
            survey.tour_profile(samples, route)

        samples[-1, 0] = None, {65: "gravel", 66: "air", 67: "air"}
        with self.assertRaisesRegex(ValueError, "height step"):
            survey.tour_profile(samples, route)

    def test_ravine_has_no_floating_ground_cover(self):
        column = {179: "basalt", 180: "water", 205: "fern"}
        with self.assertRaisesRegex(ValueError, "ravine"):
            survey.check_ravine(column)
        column[205] = "air"
        self.assertEqual(survey.check_ravine(column), 180)

    def test_saved_columns_require_actual_signature_and_full_unsampled_chunks(self):
        site = {"id": "nublar_kitchen", "position": [-10, -5], "access": [[-11, -7]]}
        with tempfile.TemporaryDirectory() as tmp:
            regions = Path(tmp)
            write_region(regions, -1, -1, {(-1, -1): chunk_nbt(-1, -1)})
            grades = {(-11, -7): 0}
            with self.assertRaisesRegex(ValueError, "No smoker"):
                survey.audit(regions, {(-1, -1)}, [site], grades)
            write_region(regions, -1, -1, {(-1, -1): chunk_nbt(-1, -1, "minecraft:smoker"),
                                            (-2, -1): chunk_nbt(-2, -1, status="minecraft:light")})
            result = survey.audit(regions, {(-1, -1)}, [site], grades)[site["id"]]
            self.assertEqual(result["center"], [-10, 0, -5, "smoker", "plains"])
            self.assertEqual(result["access"], [[-11, 0, -7, "smoker", "smoker", "smoker"]])
            self.assertEqual(result["signatures"], [[-3, 15, -5, "smoker"]])
            for bad in ((-2, -1), (-3, -1)):
                with self.assertRaisesRegex(ValueError, "incomplete saved chunk"):
                    survey.audit(regions, {(-1, -1), bad}, [site], grades)

    def test_import_only_checked_fixture_without_plugins_or_checkpoint(self):
        config, sites = generate.load()
        inputs = {"paper_sha256": "a" * 64, "plugin_sha256": "b" * 64}
        with tempfile.TemporaryDirectory() as tmp:
            source = Path(tmp)
            destination = source / "new"
            archive = source / "jurassic_archipelago-isolated-save.tar.gz"
            with tarfile.open(archive, "w:gz") as snapshot:
                for name in ("fixture/level.dat", "plugins/ArkJurassic/job.json"):
                    member = tarfile.TarInfo(name)
                    member.size = 3
                    snapshot.addfile(member, io.BytesIO(b"abc"))
            receipt = dict(passed=True, inputs=inputs, isolated_save_archive={"sha256": runtime.sha256(archive)},
                           initial=dict(definition_sha256=generate.identity(config, sites),
                                        implementation_sha256=generate.implementation_identity(), world_uuid="fixture"),
                           full_chunk_validation=dict(status="passed", verified_chunks=16384,
                                                      bounds=[7168, 2048, 9216, 4096]))
            (source / "report.json").write_text(json.dumps(receipt))
            self.assertEqual(survey.import_reference(source, destination, config, sites, inputs), "fixture")
            self.assertEqual((destination / "fixture/level.dat").read_bytes(), b"abc")
            self.assertFalse((destination / "plugins").exists())
            archive.write_bytes(b"changed")
            with self.assertRaisesRegex(ValueError, "do not match"):
                survey.import_reference(source, destination, config, sites, inputs)


if __name__ == "__main__":
    unittest.main()
