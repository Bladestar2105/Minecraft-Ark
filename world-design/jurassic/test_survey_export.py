from pathlib import Path
import json
import tempfile
import unittest
from unittest.mock import patch

import generate
import native_render
import runtime
import site_survey


class SurveyExportTests(unittest.TestCase):
    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        base = Path(temporary.name)
        self.destination = base / "out"
        self.config, self.sites = generate.load()
        self.reference = base / "reference"
        (self.reference / "region").mkdir(parents=True)
        self.world = base / "fixture/dimensions/minecraft/jurassic_archipelago"
        (self.world / "region").mkdir(parents=True)
        binding = dict(world_uuid="01111111-2222-4333-8444-555555555555", seed=self.config["seed"],
                       generator_version=self.config["generator_version"],
                       implementation_sha256=generate.implementation_identity(),
                       definition_sha256=generate.identity(self.config, self.sites))
        (self.world / "ark-jurassic.json").write_text(json.dumps(binding))
        (base / "plugins").mkdir()
        plugin = base / "plugins/ArkJurassic.jar"
        plugin.write_bytes(b"generator")
        paper = base / "paper.jar"
        paper.write_bytes(b"server")
        inputs = dict(paper_sha256=runtime.sha256(paper), plugin_sha256=runtime.sha256(plugin))
        archive = base / "jurassic_archipelago-survey-isolated-save.tar.gz"
        archive.write_bytes(b"isolated survey")
        self.receipt = base / "report.json"
        self.receipt.write_text(json.dumps(dict(passed=True, inputs=inputs,
            initial=dict(binding, world_folder=str(self.reference), world=self.config["world"]),
            full_chunk_validation=dict(status="passed", verified_chunks=16384, bounds=[7168, 2048, 9216, 4096]))))
        areas, bounds, count, chunks = site_survey.survey_scope(self.config, self.sites["landmarks"], True)
        self.samples = {s["id"]: {"center": [s["position"][0], 79, s["position"][1], "grass_block", "plains"]}
                        for s in self.sites["landmarks"]}
        self.report = dict(binding, passed=True, inputs=inputs, world=self.config["world"],
            completed_area_jobs=areas, imported_reference_bounds=bounds, unique_survey_chunks=count,
            verified_unique_full_chunks=len(chunks), sites=self.samples,
            isolated_save_archive=dict(filename=archive.name, bytes=archive.stat().st_size,
                                       sha256=runtime.sha256(archive), level_name="fixture"))
        self.survey = base / "sites.json"
        self.survey.write_text(json.dumps(self.report))
        (base / "access-grades.json").write_text("[]")
        # Native NBT decoding is exercised separately. Keep the receipt and union checks real.
        audit = patch.object(site_survey, "audit", return_value=self.samples)
        self.audit = audit.start()
        self.addCleanup(audit.stop)
        render = patch.object(native_render, "render", side_effect=self.render)
        self.renderer = render.start()
        self.addCleanup(render.stop)

    def render(self, regions, output, *, size, resolution, **options):
        output.write_bytes(b"overview" if size == 32768 else b"detail")
        return {"status": "partial" if size == 32768 else "passed",
                "verified_chunks": 16384 if size == 2048 else self.report["verified_unique_full_chunks"]}

    def test_survey_exports_verified_footprints_without_claiming_acceptance(self):
        generate.export(self.config, self.sites, self.receipt, self.destination, self.survey)
        manifest = json.loads((self.destination / "world-manifest.json").read_text())
        self.assertEqual(manifest["accepted_regions"], [])
        self.assertEqual([r["id"] for r in manifest["generated_regions"]], ["nublar_reference"])
        self.assertEqual(manifest["world_uuid"], self.report["world_uuid"])
        self.assertEqual(manifest["survey"]["verified_unique_full_chunks"], self.report["verified_unique_full_chunks"])
        self.assertEqual(manifest["artifacts"][-1]["sha256"], self.report["isolated_save_archive"]["sha256"])
        statuses = {s["id"]: s["status"] for s in manifest["landmarks"]}
        self.assertEqual(statuses["nublar_gallimimus"], "generated")
        self.assertEqual(set(statuses.values()), {"generated"})
        self.assertEqual(len(statuses),46)
        self.assertTrue(all(i["status"]=="partially_generated" for i in manifest["islands"]))
        quests = json.loads((self.destination / "quest-landmarks.json").read_text())
        self.assertEqual({s["id"]: s["status"] for s in quests["landmarks"]}, statuses)
        atlas = self.destination / "plugins/ArkAtlas/jurassic_archipelago"
        atlas_ids = [json.loads(line.split(": ", 1)[1]) for line in (atlas / "sites.yml").read_text().splitlines()
                     if line.startswith("  - id: ")]
        self.assertCountEqual(atlas_ids, self.samples.keys())
        self.assertEqual(self.renderer.call_args_list[0].kwargs["resolution"], 2048)
        self.assertTrue(self.renderer.call_args_list[0].kwargs["allow_partial"])
        self.assertTrue(all(call.args[0] == self.world / "region" for call in self.renderer.call_args_list))
        panel = self.destination / "admin-map"
        world = json.loads((panel / "worlds.json").read_text())["worlds"][0]
        self.assertEqual(world["terrain_bounds"], dict(min_x=-16384, max_x=16384, min_z=-16384, max_z=16384))
        self.assertIn("partial", world["name"])
        self.assertEqual((panel / "jurassic_archipelago.png").read_bytes(), b"overview")
        self.assertEqual((panel / "jurassic_archipelago-reference.png").read_bytes(), b"detail")

    def test_mismatch_refused_before_export(self):
        for key, invalid in (("seed", 1), ("world_uuid", "aaaaaaaa-2222-4333-8444-555555555555"),
                             ("verified_unique_full_chunks", 16384), ("sites", {}), ("completed_area_jobs", []),
                             ("inputs", dict(self.report["inputs"], plugin_sha256="0" * 64))):
            with self.subTest(key=key):
                self.survey.write_text(json.dumps(dict(self.report, **{key: invalid})))
                with self.assertRaises(ValueError):
                    generate.export(self.config, self.sites, self.receipt, self.destination, self.survey)
                self.assertFalse(self.destination.exists())
        self.renderer.assert_not_called()

    def test_reference_world_mismatch_refused_before_export(self):
        receipt = json.loads(self.receipt.read_text())
        receipt["initial"]["world"] = "other"
        self.receipt.write_text(json.dumps(receipt))
        with self.assertRaisesRegex(ValueError, "Reference world"):
            generate.export(self.config, self.sites, self.receipt, self.destination, self.survey)
        self.renderer.assert_not_called()

    def test_reference_only_keeps_one_site_and_detail_map(self):
        generate.export(self.config, self.sites, self.receipt, self.destination)
        self.audit.assert_not_called()
        self.assertTrue(all(call.args[0] == self.reference / "region" for call in self.renderer.call_args_list))
        quests = json.loads((self.destination / "quest-landmarks.json").read_text())
        self.assertEqual([s["id"] for s in quests["landmarks"]], ["nublar_gallimimus"])
        self.assertEqual((self.destination / "admin-map/jurassic_archipelago.png").read_bytes(), b"detail")
