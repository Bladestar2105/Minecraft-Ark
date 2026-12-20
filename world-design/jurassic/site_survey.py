#!/usr/bin/env python3
"""Generate bounded landmark patches on isolated Paper and audit the stopped native save."""
import argparse
from collections import defaultdict
import json
import os
from pathlib import Path
import secrets
import subprocess
import tarfile
import tempfile
import time
import uuid

import generate
import native_render
import runtime


def chunk_bounds(x0, z0, x1, z1):
    if not (-16384 <= x0 <= x1 < 16384 and -16384 <= z0 <= z1 < 16384):
        raise ValueError("Invalid block window")
    return x0 // 16, z0 // 16, x1 // 16, z1 // 16


def chunks(bounds):
    x0, z0, x1, z1 = bounds
    return {(x, z) for z in range(z0, z1 + 1) for x in range(x0, x1 + 1)}


def survey_plan(sites):
    areas = []
    covered = set()
    for site in sites:
        if site.get("parent_id"):
            continue
        x, z = site["position"]
        # Request every chunk touching the catalogue rectangle. Narrow road
        # records additionally need the bends and approaches outside the box.
        dx, dz = (n // 2 for n in site["extent"])
        x0, z0, x1, z1 = x - dx, z - dz, x + dx, z + dz
        if site["id"] == "sorna_river_route":
            # The downstream bend runs south of the long main reach. Keep the
            # complete channel and both banks without surveying a huge dry corner.
            downstream = [(rx, rz) for rx, rz in site["route"] if rx >= x1]
            xs, zs = zip(*downstream)
            bend = chunk_bounds(min(xs)-32, min(zs)-32, max(xs)+32, max(zs)+32)
            if bend[2]-bend[0] >= 128 or bend[3]-bend[1] >= 128:
                raise ValueError("Oversized downstream survey rectangle")
            areas.append(bend)
            covered.update(chunks(bend))
            z0 = min(z0, zs[0]-32)
        for ax, az in site["access"]:
            if site["id"] == "sorna_river_route" and ax > x1:
                continue
            margin = 16 if site["id"] == "nublar_tour_road" else 0
            x0, z0 = min(x0, ax - margin), min(z0, az - margin)
            x1, z1 = max(x1, ax + margin), max(z1, az + margin)
        bounds = chunk_bounds(x0, z0, x1, z1)
        if bounds[2] - bounds[0] >= 128 or bounds[3] - bounds[1] >= 128:
            raise ValueError(f"Oversized survey rectangle: {site['id']}")
        areas.append(bounds)
        covered.update(chunks(bounds))
    for site in sites:
        # Child rooms share their parent's patch. Refuse a catalogue that
        # would silently advertise a room whose footprint is outside it.
        x, z = site["position"]
        dx, dz = (n // 2 for n in site["extent"])
        if not chunks(chunk_bounds(x - dx, z - dz, x + dx, z + dz)) <= covered:
            raise ValueError(f"Uncovered site footprint: {site['id']}")
        for ax, az in site["access"]:
            if (ax // 16, az // 16) not in covered:
                raise ValueError(f"Uncovered site approach: {site['id']}")
    if len(covered) > 30000 or len(areas) > 128:
        raise ValueError("Survey exceeds the bounded area budget")
    return areas


def import_reference(source, directory, config, sites, inputs):
    # Read the checked, portable snapshot only. Never open the original level with Paper.
    report = json.loads((source / "report.json").read_text())
    generate.coverage_manifest(config, sites, report)
    archive = source / "jurassic_archipelago-isolated-save.tar.gz"
    if inputs != report["inputs"] or runtime.sha256(archive) != report["isolated_save_archive"]["sha256"]:
        raise ValueError("Reference archive or native inputs do not match")
    with tarfile.open(archive, "r:gz") as snapshot:
        for member in snapshot:
            if member.name.startswith("fixture/"):
                if not (member.isfile() or member.isdir()) or ".." in Path(member.name).parts:
                    raise ValueError("Unsafe member in the isolated reference save")
                snapshot.extract(member, directory, filter="data")
    if not (directory / "fixture/level.dat").is_file():
        raise ValueError("Missing reference level.dat")
    return report["initial"]["world_uuid"]


def generate_areas(directory, java, rcon, areas, sites, expected, timeout):
    deadline = time.monotonic() + timeout
    log = directory / "console.log"
    with log.open("wb") as stream:
        server = subprocess.Popen([str(java), "-Xms256M", "-Xmx2G", "-Dark.jurassic.batch=16",
                                   "-Duser.language=en", "-Duser.country=US",
                                   "-Dterminal.jline=false", "-Dterminal.ansi=false", "-jar", "paper.jar", "--nogui"],
                                  cwd=directory, stdin=subprocess.PIPE, stdout=stream, stderr=stream)

    def check():
        if server.poll() is not None:
            raise RuntimeError("Paper exited. Inspect " + str(log))
        if time.monotonic() > deadline:
            raise TimeoutError("Native survey timed out")

    try:
        while b"Done (" not in log.read_bytes():
            check()
            time.sleep(.25)
        version = runtime.paper_version(log)
        initial = runtime.parse_status(rcon.command("jurassic open"))
        world = directory / "fixture/dimensions/minecraft" / expected["world"]
        if (any(initial.get(k) != v for k, v in expected.items())
                or Path(initial["world_folder"]).resolve() != world):
            raise ValueError("Paper world does not match local definitions, generator or UUID")
        for index, bounds in enumerate(areas, 1):
            check()
            x0, z0, x1, z1 = bounds
            command = f"jurassic generate area {16*x0} {16*z0} {16*x1+15} {16*z1+15}"
            status = runtime.parse_status(rcon.command(command))
            while status["job"]["active"] or status["job"]["inflight"]:
                check()
                time.sleep(.4)
                status = runtime.parse_status(rcon.command("jurassic status"))
            job = status["job"]
            if (job["bounds"] != list(bounds) or job["done"] != job["total"] or job["total"] != len(chunks(bounds))
                    or status["world_uuid"] != initial["world_uuid"]):
                raise ValueError(f"Unexpected result for {command}: {job}")
            print(f"{index}/{len(areas)} areas | {bounds} | {job['done']} chunks", flush=True)
        grades = {}
        for x, z in sorted({tuple(p) for site in sites for p in site["access"]}):
            check()
            probe = json.loads(rcon.command(f"jurassic probe {x} {z}"))
            if (probe["x"], probe["z"]) != (x, z) or not initial["min_height"] <= probe["height"] < initial["max_height"]:
                raise ValueError(f"Invalid grade probe at {x}, {z}")
            grades[x, z] = probe["height"]
        rcon.command("save-all flush")
        server.communicate(b"stop\n", timeout=90)
        if server.returncode:
            raise RuntimeError("Paper shutdown failed")
        return initial["world_uuid"], version, world, grades
    finally:
        if server.poll() is None:
            try:
                server.communicate(b"stop\n", timeout=60)
            except subprocess.TimeoutExpired:
                server.kill()
                server.wait()


# Expected material at a known horizontal offset. Record its actual Y in the saved column.
SIGNATURES = {
    "nublar_gallimimus": [(-6, -10, "dark_oak_log"), (-20, -11, "dark_oak_log")],
    "nublar_arrival_falls": [(0, 0, "white_concrete"), (-12, -36, "water")],
    "nublar_brachiosaurus": [(0, 0, "grass_block"),
                             (-29, -4, "water"), (-33, -6, "clay")],
    "nublar_main_gate": [(side*x, z, "campfire") for side in (-1, 1) for x, z in ((9, 3), (8, 2), (8, 1))]
                        + [(0, 12, "cut_sandstone"), (-19, 0, "dark_oak_log"), (8, 9, "lantern"),
                           (14, 0, "iron_chain")],
    "nublar_theatre": [(0, -12, "light_blue_concrete"), (-9, -5, "red_terracotta")],
    "nublar_dining": [(0, -10, "cake"), (0, -14, "green_terracotta")],
    "nublar_perimeter": [(-21, -6, "jungle_planks"), (-21, -11, "jungle_log"),
                         (23, -19, "waxed_weathered_cut_copper"), (0, -27, "yellow_concrete"),
                         (21, -21, "cartography_table")],
    "sorna_high_hide": [(0, -4, "waxed_oxidized_cut_copper"), (0, -4, "polished_deepslate"),
                        (12, -4, "spruce_log"), (-24, 11, "cartography_table"),
                        (19, -4, "waxed_exposed_cut_copper")],
    "sorna_refuge": [(20, -4, "spruce_planks"), (17, -12, "barrel"), (-23, 0, "birch_planks"),
                     (-23, -4, "orange_concrete"), (-30, 26, "yellow_wool")],
    "matanceros_resort": [(0, -28, "sea_lantern"), (-43, -27, "blue_concrete"), (-36, 23, "cyan_concrete"),
                          (43, -37, "water"), (32, -27, "glass"), (29, -39, "sea_lantern")],
    "pena_evacuation": [(-43, -25, "red_concrete"), (43, -25, "yellow_concrete"), (37, 24, "orange_concrete")],
    "tacano_sanctuary": [(0, -28, "waxed_lightning_rod"), (-43, -25, "honey_block"), (43, -25, "black_stained_glass")],
    "muerta_research": [(0, -28, "waxed_oxidized_copper"), (-43, -25, "waxed_exposed_copper"),
                        (43, -25, "sea_lantern"), (-52, 15, "black_stained_glass"), (-49, 41, "light_blue_stained_glass")],
    "nublar_tour_road": [(0, 0, "gravel")],
    "nublar_visitor_center": [(0, 3, "bone_block"), (0, 0, "polished_andesite")],
    "nublar_kitchen": [(7, 0, "smoker")],
    "nublar_control_room": [(-6, 0, "lime_stained_glass")],
    "nublar_lab_hatchery": [(6, 0, "tinted_glass")],
    "nublar_rex_breakout": [(0, 0, "yellow_concrete"), (12, 35, "iron_bars"), (32, 0, "mossy_cobblestone"),
                            (11, 40, "quartz_block"), (-16, -30, "spruce_planks")],
    "nublar_raptor_pen": [(28, 4, "iron_bars"), (0, 0, "water"),
                          (-7, -12, "orange_terracotta"), (-34, 2, "weathered_cut_copper")],
    "nublar_triceratops": [(0, 0, "grass_block"),
                           (11, -8, "red_concrete"), (-16, -11, "water")],
    "nublar_maintenance": [(16, 8, "bricks")],
    "nublar_nedry_route": [(0, 0, "mud"), (18, 1, "yellow_concrete")],
    "nublar_east_dock": [(-90, 0, "oak_planks"),
                         (-13, -21, "sea_lantern"), (-16, -9, "iron_bars")],
    "sorna_coastal_landing": [(0, -140, "oak_planks")],
    "sorna_herbivore_country": [(0, 0, "grass_block")],
    "sorna_wet_forest": [(0, 0, "grass_block")],
    "sorna_trailer_camp": [(0, 0, "glass"), (7, 23, "black_concrete")],
    "sorna_collection_camp": [(21, 0, "brown_wool"), (-5, 0, "campfire"),
                              (20, 40, "black_concrete"), (25, 40, "orange_concrete")],
    "sorna_rex_family": [(0, 0, "brown_terracotta"), (0, 0, "turtle_egg")],
    "sorna_tall_grass": [(0, 0, "tall_grass")],
    "sorna_worker_village": [(19, 2, "iron_bars"), (70, -60, "weathered_cut_copper"),
                             (-11, 5, "red_terracotta"), (0, -14, "waxed_exposed_cut_copper")],
    "sorna_forest_falls": [(-12, 0, "water")],
    "sorna_airstrip": [(0, 0, "white_concrete"), (20, 320, "white_concrete"), (20, -320, "white_concrete"),
                       (28, 0, "sea_lantern"), (27, 4, "yellow_concrete")],
    "sorna_crash_route": [(0, 0, "white_concrete"), (-14, 0, "red_concrete")],
    "sorna_ingen_lab": [(-36, -15, "tinted_glass"), (-34, -15, "turtle_egg"),
                        (0, 42, "sea_lantern"), (-23, 42, "cyan_stained_glass")],
    "sorna_raptor_nests": [(0, 0, "brown_terracotta"), (0, 0, "turtle_egg")],
    "sorna_aviary": [(0, 0, "polished_andesite"), (0, 0, "dark_oak_planks"), (4, 4, "iron_bars")],
    "sorna_river_route": [(0, 0, "water")],
    "sorna_river_dock": [(0, 40, "oak_planks")],
    "sorna_river_crane": [(0, 0, "yellow_concrete"), (31, 0, "iron_bars")],
    "sorna_rescue_beach": [(0, 0, "sand")],
    "matanceros_bay": [(12, 0, "bamboo_mosaic"), (0, 0, "oak_planks"),
                       (-22, -32, "smooth_quartz"), (-54, -38, "yellow_concrete"), (-21, -48, "blue_concrete")],
    "muerta_mangrove_station": [(17, 11, "redstone_lamp"), (0, 0, "oak_planks"),
                                (1, -12, "sea_lantern"), (11, -23, "redstone_block"), (6, -13, "red_terracotta")],
    "tacano_basin_trail": [(17, -4, "iron_bars"),
                           (0, 36, "waxed_weathered_cut_copper"), (-8, 37, "yellow_concrete"),
                           (25, 30, "coarse_dirt"), (-25, 30, "coarse_dirt"), (11, 49, "shroomlight")],
    "pena_cliff_landing": [(0, 0, "white_concrete"),
                           (17, -35, "orange_concrete"), (32, -31, "redstone_block")],
}


def saved_samples(regions, requested, positions):
    """Check all coordinates and FULL states, decoding palettes only at sample columns."""
    by_region = defaultdict(list)
    by_chunk = defaultdict(set)
    for cx, cz in requested:
        by_region[cx // 32, cz // 32].append((cx, cz))
    for x, z in positions:
        if (x // 16, z // 16) not in requested:
            raise ValueError(f"Uncovered sample: {x}, {z}")
        by_chunk[x // 16, z // 16].add((x, z))
    samples = {}
    for (rx, rz), coords in sorted(by_region.items()):
        with native_render.RegionFile(regions / f"r.{rx}.{rz}.mca") as region:
            for cx, cz in coords:
                points = by_chunk.get((cx, cz), ())
                fields = native_render.SURFACE_FIELDS if points else native_render.STATUS_FIELDS
                chunk = region.read_chunk(cx, cz, fields)
                if not chunk or chunk.get("Status") not in ("minecraft:full", "full"):
                    raise ValueError(f"Missing or incomplete saved chunk: {cx}, {cz}")
                for x, z in points:
                    y, biome, block = native_render.surface_at(chunk, x & 15, z & 15)
                    column = {}
                    for section in chunk["sections"]:
                        if "block_states" in section:
                            for dy in range(16):
                                cell = dy * 256 + (z & 15) * 16 + (x & 15)
                                material = native_render.palette_value(section["block_states"], cell, 4096, 4)
                                column[section["Y"] * 16 + dy] = material.removeprefix("minecraft:")
                    samples[x, z] = ([x, y, z, block.removeprefix("minecraft:"), biome.removeprefix("minecraft:")],
                                     column)
    return samples


def centerline(vertices):
    """One block per step on the longer axis, with intermediate coordinates rounded."""
    for (x0, z0), (x1, z1) in zip(vertices, vertices[1:]):
        steps = max(abs(x1 - x0), abs(z1 - z0))
        for i in range(steps):
            yield round(x0 + (x1 - x0) * i / steps), round(z0 + (z1 - z0) * i / steps)
    yield tuple(vertices[-1])


def tour_profile(samples, route):
    road_blocks = {"gravel", "coarse_dirt", "rooted_dirt", "dark_oak_planks", "cut_sandstone"}
    heights = []
    for point in route:
        column = samples[point][1]
        floor = max((y for y, block in column.items() if block in road_blocks), default=None)
        if floor is None or any(column.get(floor + dy) != "air" for dy in (1, 2)):
            raise ValueError(f"Missing road surface or two air blocks at {point}")
        heights.append(floor)
    largest_step = max(abs(a - b) for a, b in zip(heights, heights[1:]))
    if largest_step > 1:
        raise ValueError(f"Road centerline height step of {largest_step} blocks")
    return dict(columns=len(heights), min_y=min(heights), max_y=max(heights),
                largest_step=largest_step, two_air_blocks_above=True)


def check_gate(samples, x, z, blocks):
    """Audit the whole nine-row model and the free opening under the arch."""
    column = samples[x, z][1]
    grade = max((y for y, m in column.items() if m in {"coarse_dirt", "gravel"}), default=None)
    if grade is None:
        raise ValueError("Missing gate threshold")
    for dx, dy, dz, state in blocks:
        material = state.split("[")[0].removeprefix("minecraft:")
        if samples[x-dx, z+4-dz][1].get(grade+dy) != material:
            raise ValueError(f"Gate model mismatch at {x-dx}, {grade+dy}, {z+4-dz}")
    for dx in range(-6, 7):
        for dz in range(-4, 5):
            passage = samples[x+dx, z+dz][1]
            if any(passage.get(grade+dy) != "air" for dy in range(1, 16)):
                raise ValueError(f"Gate passage obstructed at {x+dx}, {z+dz}")
    return dict(grade=grade, model_materials=len(blocks), clear_width=13, clear_height=15, depth=9)


def check_ravine(column):
    water = max((y for y, block in column.items() if block == "water"), default=None)
    if water is None or any(block != "air" for y, block in column.items() if y > water):
        raise ValueError("Missing or obstructed ravine pool")
    return water


def audit(regions, requested, sites, grades):
    positions = set()
    tour = []
    for site in sites:
        x, z = site["position"]
        positions.update(tuple(p) for p in [site["position"], *site["access"]])
        if site["id"] == "nublar_main_gate":
            model = json.loads((generate.GATE / "gate-model.json").read_bytes())["blocks"]
            positions.update((x-dx, z+4-dz) for dx, _, dz, _ in model)
        if site["id"] == "nublar_tour_road":
            # Continue past the catalogued access point to the paved entrance.
            visitor = next(s for s in sites if s["id"] == "nublar_visitor_center")
            vx, vz = visitor["position"]
            gate = next(s for s in sites if s["id"] == "nublar_main_gate")
            if gate["access"][-1] != site["access"][0]:
                raise ValueError("Gate is disconnected from the visitor-centre road")
            tour = list(centerline([*gate["access"], *site["access"][1:], [vx, vz - 75]]))
            positions.update(tour)
        if site["id"] == "sorna_trailer_camp":
            positions.add((x - 8, z - 50))
        for dx, dz, _ in SIGNATURES[site["id"]]:
            positions.add((x + dx, z + dz))
    samples = saved_samples(regions, requested, positions)
    results = {}
    for site in sites:
        x, z = site["position"]
        signatures = []
        for dx, dz, material in SIGNATURES[site["id"]]:
            column = samples[x + dx, z + dz][1]
            matches = [y for y, block in column.items() if block == material]
            if not matches:
                raise ValueError(f"No {material} in saved {site['id']} column {x+dx}, {z+dz}")
            signatures.append([x + dx, max(matches), z + dz, material])
        access = []
        for ax, az in site["access"]:
            y = grades[ax, az]
            blocks = samples[ax, az][1]
            access.append([ax, y, az, blocks[y], blocks.get(y + 1), blocks.get(y + 2)])
        results[site["id"]] = dict(center=samples[x, z][0], access=access, signatures=signatures)
        if site["id"] == "nublar_main_gate":
            results[site["id"]]["gate"] = check_gate(samples, x, z, model)
        if site["id"] == "sorna_trailer_camp":
            pool = check_ravine(samples[x - 8, z - 50][1])
            results[site["id"]]["open_ravine_pool"] = [x - 8, pool, z - 50]
    if tour:
        results["nublar_tour_road"]["centerline"] = tour_profile(samples, tour)
    return results


def survey_scope(config, sites, include_reference):
    areas = [list(bounds) for bounds in survey_plan(sites)]
    requested = set.union(*(chunks(bounds) for bounds in areas))
    surveyed = len(requested)
    reference = None
    if include_reference:
        b = config["reference_bounds"]
        reference = list(chunk_bounds(b["min_x"], b["min_z"], b["max_x"], b["max_z"]))
        known = chunks(reference)
        areas = [bounds for bounds in areas if not chunks(bounds) <= known]
        requested.update(known)
    return areas, reference, surveyed, requested


def verify_survey(path, receipt, config, sites):
    """Recheck the combined stopped fixture before rendering or exporting its coverage."""
    generate.coverage_manifest(config, sites, receipt)
    try:
        return _verify_files(Path(path), receipt, config, sites)
    except (OSError, KeyError, TypeError, AttributeError) as error:
        raise ValueError(f"Missing or malformed native survey evidence: {error}") from error


def _verify_files(path, receipt, config, sites):
    report = json.loads(path.read_text())
    world = path.parent / "fixture/dimensions/minecraft" / config["world"]
    areas, bounds, surveyed, requested = survey_scope(config, sites["landmarks"], True)
    if (report.get("passed") is not True or report.get("world") != config["world"]
            or report.get("inputs") != receipt["inputs"]
            or report.get("seed") != config["seed"] or report.get("generator_version") != str(config["generator_version"])
            or report.get("completed_area_jobs") != areas or report.get("imported_reference_bounds") != bounds
            or report.get("verified_unique_full_chunks") != len(requested)
            or report.get("unique_survey_chunks") != surveyed):
        raise ValueError("Survey does not match the reference inputs or the expected area jobs")
    if not uuid.UUID(report["world_uuid"]).int:
        raise ValueError("Missing world UUID")
    if (runtime.sha256(path.parent / "plugins/ArkJurassic.jar") != report["inputs"]["plugin_sha256"]
            or runtime.sha256(path.parent / "paper.jar") != report["inputs"]["paper_sha256"]):
        raise ValueError("Native survey JARs differ from the recorded inputs")
    binding = json.loads((world / "ark-jurassic.json").read_text())
    for key in ("seed", "world_uuid", "definition_sha256", "implementation_sha256", "generator_version"):
        if binding.get(key) != receipt["initial"][key] or report.get(key) != binding[key]:
            raise ValueError(f"Survey binding differs at {key}")
    archive = path.parent / "jurassic_archipelago-survey-isolated-save.tar.gz"
    if report["isolated_save_archive"] != dict(filename=archive.name, bytes=archive.stat().st_size,
                                               sha256=runtime.sha256(archive), level_name="fixture"):
        raise ValueError("Survey archive does not match the saved receipt")
    grades = {(x, z): y for x, y, z in json.loads((path.parent / "access-grades.json").read_text())}
    if audit(world / "region", requested, sites["landmarks"], grades) != report["sites"]:
        raise ValueError("Survey samples do not match saved native blocks")
    return report, world


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=os.environ.get("JURASSIC_TEST_OUTPUT", tempfile.gettempdir()))
    parser.add_argument("--paper-cache", type=Path, default=os.environ.get("JURASSIC_PAPER_CACHE"))
    parser.add_argument("--paper-jar", type=Path, default=os.environ.get("JURASSIC_PAPER_JAR"))
    parser.add_argument("--java-home", type=Path, default=os.environ.get("JAVA_HOME"))
    parser.add_argument("--plugin", type=Path, default=generate.ROOT / "jurassic-plugin/build/ArkJurassic-0.1.0.jar")
    parser.add_argument("--reference", type=Path, help="Stopped successful runtime.py fixture containing report.json and portable save")
    parser.add_argument("--timeout", type=int, default=1800)
    args = parser.parse_args(argv)
    if not args.paper_cache or not args.paper_jar or not args.java_home or args.timeout <= 0:
        parser.error("Provide a Paper cache, Paper JAR, Java home and positive timeout")
    args.output.mkdir(parents=True, exist_ok=True)
    directory = Path(tempfile.mkdtemp(prefix="jurassic-sites-", dir=args.output.resolve()))
    print("Fixture:", directory, flush=True)
    config, definitions = generate.load()
    sites = definitions["landmarks"]
    inputs = dict(paper_sha256=runtime.sha256(args.paper_jar), plugin_sha256=runtime.sha256(args.plugin))
    identity = dict(world=config["world"], seed=config["seed"], generator_version=str(config["generator_version"]),
                    definition_sha256=generate.identity(config, definitions),
                    implementation_sha256=generate.implementation_identity())
    areas, reference, surveyed, requested = survey_scope(config, sites, bool(args.reference))
    if args.reference:
        identity["world_uuid"] = import_reference(args.reference, directory, config, definitions, inputs)
    password = secrets.token_hex(24)
    port, rcon_port = runtime.free_port(), runtime.free_port()
    while port == rcon_port:
        rcon_port = runtime.free_port()
    runtime.prepare_fixture(directory, args.paper_cache, args.paper_jar, args.plugin, port, rcon_port, password)
    started = time.monotonic()
    world_uuid, version, world, grades = generate_areas(directory, args.java_home.resolve() / "bin/java",
                                                       runtime.Rcon(rcon_port, password), areas, sites,
                                                       identity, args.timeout)
    elapsed = round(time.monotonic() - started, 2)
    identity["world_uuid"] = world_uuid
    (directory / "access-grades.json").write_text(json.dumps([[x, y, z] for (x, z), y in grades.items()]) + "\n")
    results = audit(world / "region", requested, sites, grades)
    archive = directory / "jurassic_archipelago-survey-isolated-save.tar.gz"
    if not (directory / "fixture/level.dat").is_file():
        raise ValueError("Missing primary level.dat")
    with tarfile.open(archive, "w:gz") as output:
        for item in ("fixture", "plugins/ArkJurassic.jar", "plugins/ArkJurassic/job.json"):
            output.add(directory / item, arcname=item, filter=runtime.portable_tar_info)
    report = dict(passed=True, server_version=version, inputs=inputs, **identity, server_seconds=elapsed,
                  requested_batch_chunks=16,
                  bounds_format="inclusive chunk coordinates [minX,minZ,maxX,maxZ]",
                  imported_reference_bounds=reference, completed_area_jobs=areas,
                  unique_survey_chunks=surveyed, verified_unique_full_chunks=len(requested),
                  site_sample_format="center: WORLD_SURFACE [x,y,z,block,biome], signatures: [x,y,z,block]",
                  access_format="saved at terrain grade [x,y,z,block,block above,next above], null if unavailable",
                  limitations="FULL site rectangles and selected block samples. No whole-island or travel acceptance.",
                  sites=results, isolated_save_archive=dict(filename=archive.name, bytes=archive.stat().st_size,
                                                           sha256=runtime.sha256(archive), level_name="fixture"))
    report_path = directory / "sites.json"
    report_path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n")
    print("Report:", report_path)
    return report_path


if __name__ == "__main__":
    main()
