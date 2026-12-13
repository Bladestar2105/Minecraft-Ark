# Jurassic archipelago: acceptance protocol

The [generator 5 comparison](RESULTS.md#generator-5--13-december-2026)
records the island visits and two-car trials separately. The [access log](reports/traversal-v5/island-visits.json)
distinguishes uninterrupted movement from travel between test points.
Use a fresh save when changing generator versions.

### Convoy checks

1. Start the bound park without visitors. Check `jurassic status` for zero
   vehicles, seats in use and parts. Walk up to the boarding bays and check
   for two cars with distinct number plates.
2. Seat four riders in each car. Check the first rider starts one countdown,
   a duplicate request does not reserve a second seat and neither car accepts
   a fifth. Leave one seat, rejoin and disconnect a different player. Fill
   the vacancy. Check eight distinct passenger mounts at departure.
3. Stay on board without teleporting. Record the two vehicles at the gate
   on both passes, the health of the rendered passenger, the seated counts
   and the final dismount. Check both parked cars disappear after everyone
   leaves. Repeat a shorter trip with a single rider and exit by sneaking.
4. In a separate disposable fixture, obstruct the road ahead of the cars.
   Check for a safe stop with the obstructing block still in place.

The [generator 4 pass](RESULTS.md#generator-4--13-december-2026) covers the
tour gate and new sets. Keep these measurements separate from the previous
device and gameplay runs. No new console acceptance is implied.

The [Java retest](RESULTS.md#generator-3-and-the-java-retest) covers two
generator versions. The long journey and nest runs used the corrected plugins
on generator 2. The later landmark and Multiverse runs used generator 3.
The matrix combines these observations with earlier tests and records the
client used. It does not certify every route on the latest generator.

The [latest model and cache measurements](reports/optimized-models-20261212.json)
supplement the earlier observations. A separate protocol-only Multiverse
trial covered 16 portal crossings, inventory and Ender chest groups, map
identity, a permission denial, restarts and respawn. The two-viewer Java
packet test covered ordinary cleanup and the departure of a Creative guest
for another world. The table counts only rendered observations.

The [package refresh](reports/packages-20261212.json) adds single-model
observations on Java 26.3 with Paper build 273. A Creative viewer saw each
of the nine species separately in a modified copy of the test world.
The aquatic test used a constructed pool. The other eight used a flat patch
of grass. Camera distances vary. These views do not time the animation cycle.

A later [Java clip gallery](https://github.com/Bladestar2105/Minecraft-Ark/releases/download/jurassic-models-2026-12-12/java-animationen-273.zip)
contains two original screenshots for each of the 44 named clips. A test
fixture asked BetterModel 3.8.0 to play one looping clip at a time on a
stationary carrier with the adult body scale. The tracker accepted every
request and reported the viewer present. This isolates the model renderer.
It does not verify natural triggers, transitions, full growth or playback
timing. The archive includes an offline index, camera positions and hashes.

The December [rendered Java observations](reports/java-client-20261212.json)
are limited to isolated local runs. The client used the built-in renderer and
screenshot capture with automated camera moves. Terrain-only and model-enabled
sessions ran separately. OBSERVED records evidence for part of a check.
NOT RUN indicates a missing test. No row implies device sign-off.

## Device matrix

| Check | Java rendered client | Windows Bedrock | Mobile Bedrock | Physical Switch / Switch 2 |
| --- | --- | --- | --- | --- |
| Join empty vanilla test region | OBSERVED · flat lobby | NOT RUN | NOT RUN | NOT RUN |
| Load final pack with no nearby custom entities | OBSERVED · local Java pack | NOT RUN | NOT RUN | NOT RUN |
| One stationary custom model | OBSERVED · single land models, separate aquatic view | NOT RUN | NOT RUN | NOT RUN |
| Each animation in isolation | OBSERVED · 44 forced loops, 88 Java captures | NOT RUN | NOT RUN | NOT RUN |
| One egg, then multiple nests | OBSERVED · 1, 8 and 32 in the site milestone | NOT RUN | NOT RUN | NOT RUN |
| Gallimimus herd and optional Rex scene | OBSERVED · stationary retest without passenger warnings | NOT RUN | NOT RUN | NOT RUN |
| Driver, passenger, dismount and owner rights | OBSERVED · [Triceratops with public riding enabled](https://github.com/Bladestar2105/Minecraft-Ark/releases/download/jurassic-models-2026-12-12/java-triceratops-273.zip), both seating orders | NOT RUN | NOT RUN | NOT RUN |
| Death, respawn and correct inventory/world | OBSERVED · forced death, Jurassic respawn, empty inventory, level zero, Ender chest retained | NOT RUN | NOT RUN | NOT RUN |
| World change, reconnect and repeated join | OBSERVED · three Java launches on the same local server | NOT RUN | NOT RUN | NOT RUN |
| Cold pack cache, then warm cache | OBSERVED · one local HTTP download followed by two cached joins | NOT RUN | NOT RUN | NOT RUN |
| Fast movement and inter-island travel | OBSERVED · teleports, Muerta channel, solo Pteranodon flight, 991.81-block Sorna–Tacaño retest | NOT RUN | NOT RUN | NOT RUN |
| Five Gallimimus scene camera views | OBSERVED · terrain only | NOT RUN | NOT RUN | NOT RUN |

A Java protocol bot can establish connectivity and server behavior. It cannot
establish Java rendering, Bedrock rendering, console memory stability or a
physical console application's successful operation. Without a physical Switch,
that device's acceptance remains open.

## Capture one controlled run

1. Record the exact source commit, generator version, world UUID, seed, profile,
   generated bounds, Minecraft/Paper build and Java version. Read actual minimum
   and maximum height from the running server API. Keep the historical world
   release identity separate.
2. Record installed JAR SHA-256 values and the final resource-pack SHA-256,
   manifest UUIDs/versions, compressed bytes and client-reported cache state.
   A matching version label or merged PR does not prove the correct JAR is loaded.
3. Record device model/OS, game build, render/simulation distance, resource pack
   settings and network route. Use the same route and scene for comparisons.
4. Start with the empty region. Change one variable per comparison: pack load,
   one idle species, one animation, one egg, nests, then herd and Rex. Record the
   count and model/bone/cube/texture budgets at each step.
5. For a cold-cache run, explicitly remove only the test pack through the
   client's supported cache controls and record that action. Rejoin and capture
   the download/prompt and time to control. A reconnect alone is not proof of a
   cold cache. Repeat without clearing for the warm-cache comparison.
6. Capture process outcome precisely: normal join, disconnect/timeout, frozen
   client, or application-process crash. Preserve visible message and timestamp;
   correlate server logs. A server timeout is not a confirmed process crash.
7. Record scene start, abort after all spectators leave, cooldown and restart.
   Check that only this scene's temporary actors were removed. Record entity,
   tracker and chunk-ticket counts before, during and after, including plugin
   disable/reload and world unload where supported.

## Runtime and generation measurements

Record samples rather than an unqualified “fast” or “stable”. An initial bounded
run informs the larger job; a short run does not establish long-term stability.

| Field | Required evidence |
| --- | --- |
| Generated chunks | Planned rectangle and successfully saved chunk count, including chunk-edge convention |
| Generation time | Wall time, CPU time if available, warm/cold fixture state, and chunks/second |
| Storage | Saved world bytes after clean stop; archive bytes and SHA-256 |
| Memory | JVM arguments, sampled/max RSS, heap usage and sampling method |
| Tick performance | TPS and MSPT distribution, sample interval and duration; report generation and traversal separately |
| Loaded environment | Active chunks, loaded entities, custom trackers and visible models per view |
| Client behavior | Join-to-control times, observed FPS/stutters and device/process outcome |
| Model budget | Cubes, bones, texture dimensions/bytes, animation channels and concurrent instances from the delivered pack |
| Extrapolation | Measured base, formula and uncertainty for 4,194,304 chunks; no unmeasured total claimed |

Pause/resume must keep world UUID, seed, generator version and configuration
hash bound to the same job. Interrupt at a saved boundary, resume, then compare
with an uninterrupted fixture. A fresh world with a matching name is not the
same job. Test regeneration order independently; compare terrain, vegetation
and structures, not unstable timestamps or compression bytes alone.

## World and integration checks

- Confirm all six island identities and separation, no accidental land bridges,
  no structure footprints outside the border, and the correct Nublar Gallimimus
  assignment. Distinguish planned, generated and visually accepted features.
- Visit every mandatory landmark's access points; inspect silhouette,
  proportions, central interiors and camera views. A sign is not a completed set.
- Verify safe spawns/respawns and walkable paths, boats and mounted flight
  through the intended routes. Test driver and second-passenger world changes.
- Test old atlas maps and starter allocation as well as new maps; world identity,
  origin, extent, zoom, MapView IDs and leaderboard positions must agree.
- Test survival/creative inventory separation, portals, permissions and relevant
  protection rules with ordinary players, not only an administrator bypass.
- Test a wild animal crossing into another suitable area without relocation,
  removal or forced return. Test tame ownership, named animals, nests, feeding,
  growth and existing ride/passenger behavior separately from scene actors.
- Compare runtime clearance with the final animated geometry, including the
  entire Mosasaurus cycle. Bedrock `visible_bounds` alone is not a clearance test.
- Verify PR #14's actual installed receiver hash before its reproduction tests;
  the property-validation fix is not proof of a resolved Switch crash. Keep
  egg/nest geometry load experiments independent of that earlier defect.

## Release evidence

Keep large worlds outside normal source commits. A world artifact requires a
clean-stop receipt, exact source/config identity, world UUID, generated chunk
bounds/counts, per-file or archive checksums, import instructions and backup /
rollback procedure. Never overlay generated terrain onto a played world without
an explicit migration. Preserve existing players, inventories and the separate
`world-2026-11-06` release identity.

The archipelago is complete only after all six islands and required locations
have both generation evidence and recorded acceptance. A playable Nublar
reference region is a useful intermediate delivery, not final world acceptance.
