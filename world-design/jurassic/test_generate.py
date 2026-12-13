import base64
import hashlib
import importlib.util
import json
from pathlib import Path
import tempfile
import unittest
import zlib

HERE = Path(__file__).resolve().parent
spec = importlib.util.spec_from_file_location("jurassic_generate", HERE / "generate.py")
generate = importlib.util.module_from_spec(spec)
spec.loader.exec_module(generate)


class DefinitionTests(unittest.TestCase):
    def test_island_gate_preserves_every_original_block_and_sign_pixel(self):
        source = json.loads((generate.GATE / "gate-model.json").read_bytes())
        payload = generate.gate_payload()
        blocks = [[-x, y, 4-z, payload["palette"][index]] for x, y, z, index in payload["blocks"]]
        self.assertEqual(blocks, source["blocks"])
        self.assertEqual(len(blocks), 1456)
        occupied = {(x, y, z) for x, y, z, _ in payload["blocks"]}
        self.assertFalse(any(abs(x) <= 6 and 1 <= y <= 15 for x, y, z in occupied))
        self.assertEqual(len(payload["tiles"]), 56)
        for tile, original in zip(payload["tiles"], source["mapSign"]["tiles"], strict=True):
            self.assertEqual(set(tile), {"x", "y", "z", "pixels"})
            x, y, z = tile["x"], tile["y"], tile["z"]
            self.assertNotIn((x, y, z), occupied)
            self.assertEqual([x-480, y+113, z-376], original["position"])
            pixels = zlib.decompress(base64.b64decode(tile["pixels"]))
            self.assertEqual(len(pixels), 128*128)
            self.assertEqual(hashlib.sha256(pixels).hexdigest(), original["sha256"])

    def test_one_new_district_per_film_and_registered_sources(self):
        config, sites = generate.load()
        self.assertEqual(config["generator_version"], "4")
        districts = [s for s in sites["landmarks"] if s["kind"] == "district"]
        self.assertEqual(len(districts), 7)
        self.assertEqual(len({s["source_ids"][0] for s in districts}), 7)
        sources = (HERE / "references.md").read_text()
        for s in districts:
            self.assertTrue(s["interpretation"] and "design_addition" in s["source_ids"])
            self.assertIn(s["source_ids"][0], sources)
            self.assertEqual(s["access"][0], [s["position"][0], s["position"][1]+s["extent"][1]//2])

    def test_unique_ids_and_safe_border(self):
        config, landmarks = generate.load()
        self.assertEqual(config["border"]["size"], 32768)
        self.assertEqual(len(config["islands"]), 6)
        self.assertEqual(len({s["id"] for s in landmarks["landmarks"]}), len(landmarks["landmarks"]))
        self.assertIn("nublar_gallimimus", {s["id"] for s in landmarks["landmarks"]})

    def test_compilation_deterministic(self):
        config, landmarks = generate.load()
        self.assertEqual(generate.java_source(config, landmarks), generate.java_source(config, landmarks))
        changed = json.loads(json.dumps(config))
        changed["seed"] += 1
        self.assertNotEqual(generate.identity(config, landmarks), generate.identity(changed, landmarks))

    def test_rejects_duplicate_landmark_and_wrong_profile(self):
        config, landmarks = generate.load()
        invalid = json.loads(json.dumps(landmarks))
        invalid["landmarks"].append(invalid["landmarks"][0])
        with self.assertRaises(ValueError):
            generate.validate(config, invalid)
        config["profile"] = "world_2015"
        with self.assertRaises(ValueError):
            generate.validate(config, landmarks)

    def test_camera_contract_rejects_bad_ids_coordinates_or_aim(self):
        for key, invalid in (("id", "ground_flight"), ("id", "unknown"), ("look_at", [8234, 3020]),
                             ("look_at", [8234, 320, 3020]), ("position", [8085, 319, 3060]),
                             ("look_at", [17000, 81, 3020]), ("position", [True, 93, 3060]),
                             ("look_at", [8085, 93, 3060]), ("yaw", -104), ("pitch", 5.1),
                             ("yaw", float("nan")), ("pitch", False)):
            with self.subTest(key=key, invalid=invalid):
                config, sites = generate.load()
                meadow = next(s for s in sites["landmarks"] if s["id"] == "nublar_gallimimus")
                meadow["cameras"][0][key] = invalid
                with self.assertRaisesRegex(ValueError, "camera"):
                    generate.validate(config, sites)

    def test_manifest_never_claims_generated_from_plan(self):
        config, landmarks = generate.load()
        manifest = generate.manifest(config, landmarks)
        self.assertEqual(manifest["generated_regions"], [])
        self.assertTrue(all(s["status"] == "planned" for s in manifest["landmarks"]))

    def test_reference_receipt_does_not_accept_unbuilt_islands(self):
        config, sites=generate.load()
        receipt={"passed":True,"initial":{"definition_sha256":generate.identity(config,sites),
                 "implementation_sha256":generate.implementation_identity()},
                 "full_chunk_validation":{"status":"passed","verified_chunks":16384,
                     "bounds":[7168,2048,9216,4096]},"inputs":{"plugin_sha256":"a"*64},
                 "archive":{"filename":"dimension.tar.gz","sha256":"b"*64,"bytes":100}}
        result=generate.coverage_manifest(config,sites,receipt)
        self.assertEqual(result["accepted_regions"],[])
        self.assertEqual([s["id"] for s in result["landmarks"] if s["status"]=="generated"],["nublar_gallimimus"])
        self.assertEqual(next(s for s in result["islands"] if s["id"]=="sorna")["status"],"planned")
        receipt["full_chunk_validation"]["verified_chunks"]=16383
        with self.assertRaises(ValueError):
            generate.coverage_manifest(config,sites,receipt)


if __name__ == "__main__":
    unittest.main()
