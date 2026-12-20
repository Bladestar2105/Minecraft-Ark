#!/usr/bin/env python3
"""Validate/compile shared definitions. World blocks are written only by Paper."""
import argparse
import base64
import hashlib
import json
import math
import runpy
import zlib
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
GATE = HERE.parent / "jurassic-gate"


def identity(config, landmarks):
    return hashlib.sha256(json.dumps([config, landmarks], sort_keys=True,
                                    separators=(",", ":")).encode()).hexdigest()


def implementation_identity():
    code=ROOT / "jurassic-plugin/src/main/java/de/ark/jurassic"
    sources = [code / name for name in
        ("Terrain.java", "Structures.java", "Details.java", "NublarDetails.java",
         "SornaDetails.java", "IslandDetails.java", "ClassicSites.java", "WorldSites.java",
         "GateModel.java", "GateSign.java", "JurassicGenerator.java")]
    sources.extend(GATE / name for name in ("gate-model.json", "glyphs.json", "sign_maps.py"))
    sources.append(HERE / "generate.py")
    return hashlib.sha256(b"".join(path.read_bytes() for path in sources)).hexdigest()


def gate_payload():
    """Port the project model, never its spawn coordinates, map IDs or entity UUIDs."""
    model = json.loads((GATE / "gate-model.json").read_bytes())
    sign, colors = runpy.run_path(str(GATE / "sign_maps.py"))["build_sign"](model)
    if model["mapSign"] != sign or model["front"] != "-Z" or model["bounds"]["max"][2] != 8:
        raise ValueError("Check the gate orientation or regenerate the sign masks")
    palette = sorted({row[3] for row in model["blocks"]})
    # Centre the nine rows on the road. Paper rotates directional block states.
    blocks = [[-x, y, 4-z, palette.index(state)] for x, y, z, state in model["blocks"]]
    tiles = []
    for tile in sign["tiles"]:
        x, y, z = tile["position"]
        pixels = colors[tile["mapId"]]
        tiles.append(dict(x=x+480, y=y-113, z=z+376,
                          pixels=base64.b64encode(zlib.compress(pixels, 9)).decode("ascii")))
    return dict(palette=palette, blocks=blocks, tiles=tiles)


def validate_cameras(meadow):
    expected = {"crest_herd", "ground_flight", "behind_log_rex", "chase_side", "valley_panorama"}
    cameras = meadow.get("cameras")
    if (not isinstance(cameras, list) or len(cameras) != len(expected)
            or any(not isinstance(c, dict) or not isinstance(c.get("id"), str) for c in cameras)
            or {c["id"] for c in cameras} != expected):
        raise ValueError("Missing, duplicate or unknown Gallimimus camera ID")

    cx, cz = meadow["position"]
    width, depth = meadow["extent"]
    for camera in cameras:
        for key in ("position", "look_at"):
            point = camera.get(key)
            min_y, max_y = (-63, 318) if key == "position" else (-64, 319)
            if (not isinstance(point, list) or len(point) != 3 or any(type(n) is not int for n in point)
                    or abs(point[0] - cx) * 2 > width or abs(point[2] - cz) * 2 > depth
                    or not min_y <= point[1] <= max_y):
                raise ValueError(f"Invalid camera {key} for {camera['id']}")
        x, y, z = camera["position"]
        tx, ty, tz = camera["look_at"]
        if (x, z) == (tx, tz):
            raise ValueError("A camera sight line needs a horizontal direction")
        # Sight lines start at standing eye level. Minecraft yaw zero faces +Z.
        yaw = math.degrees(math.atan2(x - tx, tz - z))
        pitch = math.degrees(math.atan2(y + 1.62 - ty, math.hypot(tx - x, tz - z)))
        for key, angle in (("yaw", yaw), ("pitch", pitch)):
            value = camera.get(key)
            if type(value) not in (int, float) or not -180 <= value <= 180 or abs(value - angle) > .005:
                raise ValueError(f"Inconsistent camera {key} for {camera['id']}")


def validate(config, landmarks):
    if config["world"] != "jurassic_archipelago" or config["profile"] != "classic_adventure":
        raise ValueError("Only the separate classic_adventure test world is implemented")
    if config["border"] != {"center": [0, 0], "size": 32768}:
        raise ValueError("The archipelago requires its explicit 32768 border")
    islands = config["islands"]
    expected = {"sorna", "nublar", "matanceros", "muerta", "pena", "tacano"}
    if {i["id"] for i in islands} != expected or len(islands) != 6:
        raise ValueError("Exactly the six named islands are required")
    ids = set()
    for island in islands:
        if len(island["polygon"]) < 12:
            raise ValueError("Coast needs an individual outline")
        for x, z in island["polygon"]:
            if not (-16384 < x < 16384 and -16384 < z < 16384):
                raise ValueError("Island outside border")
    for trail in config["trails"]:
        if len(trail) < 2 or any(type(n) is not int or not -16384 <= n < 16384
                                 for x, z in trail for n in (x, z)):
            raise ValueError("Invalid trail or trail outside the border")
    for site in landmarks["landmarks"]:
        if site["id"] in ids or site["island"] not in expected:
            raise ValueError("Duplicate site or unknown island")
        ids.add(site["id"])
        if site["profile"] != "classic_adventure":
            raise ValueError("Overlapping historical states require a separate world profile")
        if not site["source_ids"] or not site["access"]:
            raise ValueError("Every site requires provenance and access")
        x, z = site["position"]
        width, depth = site["extent"]
        if width <= 0 or depth <= 0 or abs(x) + width / 2 >= 16384 or abs(z) + depth / 2 >= 16384:
            raise ValueError("Unsafe landmark footprint")
    galli = next((s for s in landmarks["landmarks"] if s["id"] == "nublar_gallimimus"), None)
    if not galli or galli["island"] != "nublar":
        raise ValueError("1993 Gallimimus scene belongs on Nublar")
    validate_cameras(galli)


def load():
    config = json.loads((HERE / "archipelago.json").read_text())
    sites = json.loads((HERE / "landmarks.json").read_text())
    validate(config, sites)
    return config, sites


def java_source(config, landmarks):
    q = json.dumps
    def points(values):
        return "new int[][]{" + ",".join("{" + f"{x},{z}" + "}" for x, z in values) + "}"
    islands = []
    for i in config["islands"]:
        ridges = ",".join(f'new Terrain.Ridge({points(r["points"])},{r["height"]},{r["width"]})' for r in i["ridges"])
        rivers = ",".join(f'new Terrain.River({points(r["points"])},{r["width"]})' for r in i["rivers"])
        islands.append(f'new Terrain.Island({q(i["id"])},{q(i["style"])},{points(i["polygon"])},new Terrain.Ridge[]{{{ridges}}},new Terrain.River[]{{{rivers}}})')
    sites = []
    for s in landmarks["landmarks"]:
        if s.get("parent_id"):
            continue
        x, z = s["position"]
        w, d = s["extent"]
        sites.append(f'new Terrain.Site({q(s["id"])},{q(s["kind"])},{x},{z},{w},{d},{s["rotation"]},{points(s["access"])})')
    implementation=implementation_identity()
    b=config["reference_bounds"]
    reference=[b[k]//16 for k in ("min_x","min_z","max_x","max_z")]
    return ('// Generated by world-design/jurassic/generate.py compile; do not edit.\n'
            'package de.ark.jurassic;\nfinal class TerrainData {\n'
            f'    static final String HASH = {q(identity(config, landmarks))};\n'
            f'    static final String IMPLEMENTATION = {q(implementation)};\n'
            '    static final int[] REFERENCE = {'+','.join(map(str,reference))+'};\n'
            f'    static final String VERSION = {q(str(config["generator_version"]))};\n'
            f'    static final String WORLD = {q(config["world"])};\n'
            f'    static final long SEED = {config["seed"]}L;\n'
            f'    static final int SEA = {config["sea_level"]};\n'
            '    static final Terrain.Island[] ISLANDS = {\n        ' + ',\n        '.join(islands) + '\n    };\n'
            '    static final int[][][] TRAILS = {\n        ' + ',\n        '.join(map(points, config["trails"])) + '\n    };\n'
            '    static final Terrain.Site[] SITES = {\n        ' + ',\n        '.join(sites) + '\n    };\n}\n')


def manifest(config, landmarks):
    return {"format": 1, "world": config["world"], "seed": config["seed"],
            "profile": config["profile"], "generator_version": config["generator_version"],
            "definition_sha256": identity(config, landmarks), "border": config["border"],
            "implementation_sha256": implementation_identity(),
            "full_square_chunks": 4194304, "generated_regions": [], "accepted_regions": [],
            "islands": [{"id": i["id"], "status": "planned"} for i in config["islands"]],
            "landmarks": [{"id": s["id"], "status": "planned"} for s in landmarks["landmarks"]],
            "previous_world_release": "world-2026-11-06", "acceptance": "pending"}


def coverage_manifest(config,sites,receipt):
    initial=receipt.get("initial",{})
    full=receipt.get("full_chunk_validation",{})
    b=config["reference_bounds"]
    bounds=[b["min_x"],b["min_z"],b["max_x"]+1,b["max_z"]+1]
    if (receipt.get("passed") is not True or initial.get("definition_sha256")!=identity(config,sites)
            or initial.get("implementation_sha256")!=implementation_identity()
            or full.get("status")!="passed" or full.get("verified_chunks")!=16384 or full.get("bounds")!=bounds):
        raise ValueError("A matching, exhaustively verified native reference receipt is required")
    result=manifest(config,sites)
    result["generated_regions"]=[{"id":"nublar_reference","bounds":b,"full_chunks":16384,
                                  "validation":"native_saved_full_chunks","accepted":False}]
    generated=set()
    for site in sites["landmarks"]:
        x,z=site["position"];w,d=site["extent"]
        if b["min_x"]<=x-w/2 and x+w/2<=b["max_x"] and b["min_z"]<=z-d/2 and z+d/2<=b["max_z"]:
            generated.add(site["id"])
    for site in result["landmarks"]:
        if site["id"] in generated: site["status"]="generated"
    for island in result["islands"]:
        if island["id"]=="nublar": island["status"]="partially_generated"
    result["artifacts"]=[receipt[k] for k in ("generation_archive","isolated_save_archive","archive","complete_save_archive") if k in receipt]
    result["native_plugin_sha256"]=receipt["inputs"]["plugin_sha256"]
    if "delivered_plugin_sha256" in receipt:
        result["delivered_plugin_sha256"]=receipt["delivered_plugin_sha256"]
    result["limitations"]=["Film likeness and official-client/device acceptance remain pending.",
                            "Only the reference rectangle is generated; outer islands and other sites are planned.",
                            "Dynamic dinosaur encounters are not baked into the terrain archive."]
    return result


def add_survey_coverage(state, survey):
    """Only call after rechecking every chunk touching every site rectangle."""
    if survey["sites"].keys() != {s["id"] for s in state["landmarks"]}:
        raise ValueError("Survey must verify every landmark anchor")
    state["world_uuid"] = survey["world_uuid"]
    state["survey"] = {
        "bounds_format": "inclusive chunk coordinates [minX,minZ,maxX,maxZ]",
        "imported_reference_bounds": survey["imported_reference_bounds"],
        "completed_area_jobs": survey["completed_area_jobs"],
        "unique_survey_chunks": survey["unique_survey_chunks"],
        "verified_unique_full_chunks": survey["verified_unique_full_chunks"],
        "verified_anchors": len(survey["sites"]),
        "verified_footprints": len(survey["sites"]),
    }
    state["artifacts"].append(dict(survey["isolated_save_archive"], kind="survey_isolated_native_save"))
    for site in state["landmarks"]:
        site["status"] = "generated"
    for island in state["islands"]:
        island["status"] = "partially_generated"
    state["limitations"] = [
        "The Nublar reference and all catalogue rectangles have FULL chunks. Unvisited areas between them generate on demand.",
        "Block samples confirm selected features. Complete routes, interiors and whole islands still require gameplay review.",
        "Atlas and panel show partial saved terrain. Transparent pixels indicate missing samples.",
        "Film likeness, gameplay and device acceptance remain pending.",
        "Dynamic dinosaur encounters are not baked into the terrain archive.",
    ]


def export(config, sites, receipt_path, destination, survey_path=None):
    import native_render
    receipt = json.loads(receipt_path.read_text())
    state = coverage_manifest(config, sites, receipt)
    surveyed = survey_path is not None
    if surveyed:
        import site_survey
        if receipt["initial"].get("world") != config["world"]:
            raise ValueError("Reference world differs from the survey")
        survey, world = site_survey.verify_survey(survey_path, receipt, config, sites)
        add_survey_coverage(state, survey)
    else:
        world = Path(receipt["initial"]["world_folder"])
    if not (world / "region").is_dir():
        raise ValueError("Receipt's saved region source is unavailable")
    destination.mkdir(parents=True, exist_ok=False)
    atlas = destination / "plugins/ArkAtlas/jurassic_archipelago"
    panel = destination / "admin-map"
    atlas.mkdir(parents=True)
    panel.mkdir()
    status = {s["id"]: s["status"] for s in state["landmarks"]}
    visible = [s for s in sites["landmarks"] if status[s["id"]] == "generated"]
    lines = ["world: jurassic_archipelago", "origin-x: 0", "origin-z: 0", "extent: 16384",
             "zoom-divisors: [1, 4, 8]", "sites:"]
    for site in visible:
        marker = "dino" if site["id"] == "nublar_gallimimus" else "adventure"
        lines.extend(["  - id: " + json.dumps(site["id"]), "    name: " + json.dumps(site["name"]),
                      "    type: " + marker, "    x: " + str(site["position"][0]), "    z: " + str(site["position"][1])])
    (atlas / "sites.yml").write_text("\n".join(lines) + "\n")

    # One pixel per chunk keeps even isolated access points visible in the survey.
    overview = native_render.render(world / "region", atlas / "terrain.png", size=32768,
                                    resolution=2048 if surveyed else 1024, allow_partial=True)
    overview["output"] = "terrain.png"
    (atlas / "terrain-report.json").write_text(json.dumps(overview, indent=2) + "\n")
    image = panel / "jurassic_archipelago.png"
    detail = panel / "jurassic_archipelago-reference.png" if surveyed else image
    report = native_render.render(world / "region", detail, size=2048, resolution=512,
                                  center_x=8192, center_z=3072, verify_all_chunks=True)
    if report["status"] != "passed":
        raise ValueError("Saved native reference changed after its receipt")
    b = config["reference_bounds"]
    bounds = {"min_x": -16384, "max_x": 16384, "min_z": -16384, "max_z": 16384}
    terrain_bounds = {"min_x": b["min_x"], "max_x": b["max_x"] + 1, "min_z": b["min_z"], "max_z": b["max_z"] + 1}
    name = "Jurassic Archipelago (reference)"
    if surveyed:
        # Panel supports one image per dimension. Use the transparent overview for
        # navigation and keep the high-resolution reference as a separate detail.
        image.write_bytes((atlas / "terrain.png").read_bytes())
        terrain_bounds = bounds
        name = "Jurassic Archipelago (partial survey)"
        visible = [dict(s, status=status[s["id"]]) for s in visible]
    record = dict(id="minecraft:jurassic_archipelago", name=name, **bounds, terrain_bounds=terrain_bounds)
    (panel / "worlds.json").write_text(json.dumps({"worlds": [record]}, indent=2) + "\n")
    quests = {"world": config["world"], "landmarks": visible}
    (destination / "quest-landmarks.json").write_text(json.dumps(quests, indent=2) + "\n")
    (destination / "world-manifest.json").write_text(json.dumps(state, indent=2) + "\n")
    print("Exported actual native coverage, atlas, panel and quest landmark data to " + str(destination))


def compile_definitions():
    config, landmarks = load()
    target = ROOT / "jurassic-plugin/src/main/java/de/ark/jurassic/TerrainData.java"
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(java_source(config, landmarks))
    resources = ROOT / "jurassic-plugin/src/main/resources"
    resources.mkdir(parents=True, exist_ok=True)
    for name in ("archipelago.json", "landmarks.json"):
        (resources / name).write_bytes((HERE / name).read_bytes())
    (resources / "nublar-gate.json").write_text(json.dumps(gate_payload(), separators=(",", ":")))
    print(f"Compiled {len(landmarks['landmarks'])} shared sites; definitions {identity(config, landmarks)}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=["plan", "compile", "export"])
    parser.add_argument("--output", type=Path)
    parser.add_argument("--receipt", type=Path)
    parser.add_argument("--survey", type=Path, help="Stopped combined fixture's sites.json for verified landmark anchors")
    args = parser.parse_args()
    if args.survey and args.action != "export":
        parser.error("--survey is only valid for export")
    config, sites = load()
    if args.action == "compile":
        compile_definitions()
    elif args.action=="export":
        if not args.output or not args.receipt:
            parser.error("export requires --output NEW_DIRECTORY and --receipt NATIVE_REPORT")
        export(config, sites, args.receipt, args.output, args.survey)
    else:
        content = json.dumps(manifest(config, sites), indent=2) + "\n"
        if args.output:
            with args.output.open("x") as stream:
                stream.write(content)
        else:
            print(content, end="")


if __name__ == "__main__":
    main()
