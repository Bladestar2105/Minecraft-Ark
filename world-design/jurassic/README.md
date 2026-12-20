# Jurassic Archipelago — reproducible test world

**Intermediate delivery for six islands.** The playable survey save includes the
2,048-square Nublar reference, all 46 registered landmark footprints and their
access coordinates. Intervening chunks load on demand. See the [native results
and Java views](RESULTS.md), [coverage manifest](world-manifest.json) and
[device matrix](acceptance.md). The [island survey](reports/traversal-v5/README.md)
records the tested areas and distinguishes generator checks from Java client visits.

`classic_adventure` combines Nublar 1993 and Sorna 1997/2001. The four outer islands
and shortened sea crossings are design choices. Nublar is additional to Las Cinco
Muertes; the 1993 Gallimimus scene belongs there. `world_2015` is disabled and
cannot add a second historical visitor center. See [sources](references.md).

## Definitions and build

`archipelago.json` defines seed, border, individual coasts, ridges, rivers and trails.
`landmarks.json` provides stable IDs, provenance, footprints, access and five
camera positions. Use the centers of the X/Z blocks, the recorded Y at the
player's feet and Minecraft yaw/pitch. `look_at` is an aiming point. The
landmark status in this source is a plan. The manifest records saved coverage.
`generate.py` compiles immutable Java data/resources. The Paper generator separates
terrain, vegetation and structural passes. `plan` never marks a place generated.

```sh
python3 world-design/jurassic/generate.py compile
python3 -m unittest discover -s world-design/jurassic -p 'test_*.py'
python3 scripts/build_plugins.py
```

Builds use Java 25. The opt-in `jurassic` module produces
`jurassic-plugin/build/ArkJurassic-0.1.0.jar`; it is excluded from default fresh
installation modules. The existing `world-release.json` remains `world-2026-11-06`.

On an isolated server with the verified JAR:

```text
jurassic open
jurassic generate reference
jurassic status
jurassic pause
jurassic resume
```

Reference bounds are **x=7168..9215, z=2048..4095**: 16,384 chunks at their final
coordinates. The terrain has a 1400×800 meadow, low hill, fallen trunk and wooded
shoulders. See the separate camera and chase evidence for actual Java views.
`jurassic generate all` explicitly requests **4,194,304 chunks** for the complete
32,768-square border. Plan it from the measured reference; no full-square
completion is claimed.

To add a bounded area, use `jurassic generate area 8000 4260 8200 4900`.
The four arguments are inclusive minimum X/Z and maximum X/Z in blocks.
The job expands to chunk edges and supports up to 128 chunks per axis.
Finish the existing job first. Batches default to four chunks. The isolated
fixtures pass `-Dark.jurassic.batch=16` before `-jar` on the JVM command line.
The plugin clamps the setting to 1–16. World access and checkpoints run on the
server thread. Async generation modifies only ChunkData. No permanent
plugin chunk tickets are retained. Pause stops new submissions. Wait for
`job.inflight:false` before a clean checkpoint. Resume rechecks the completed
prefix in slices of sixteen, rewinding at the first unsaved chunk. It also audits
a completed job. Repeated requests reuse saved chunks. Only the two sign chunks
need persistent frames. Their map IDs are local to the save.

Generator 5 requires a fresh save or its own generated archive. Keep the
November and earlier December saves with their original JARs. The builds
report plugin version 0.1.0, but their hashes and bindings differ.
Binding includes UUID, seed, generator version, definition SHA and implementation
SHA. Existing unbound worlds and changed identities are refused. Previously
explicitly bound worlds reopen on server load by default; neither a new world nor
a generation job starts automatically. Configure reopening in
`plugins/ArkJurassic/config.yml`. **No played-terrain migration is implemented.**
Use a reviewed migration or another isolated world; do not remove binding guards.

### Generator 5 and the two tour cars

Open the park with `jurassic open`. Cars **04** and **05** appear when visitors
approach the road outside Nublar's visitor centre. For a local test, use these
console commands with the player's actual name. Allow the road to load.

```text
execute in minecraft:jurassic_archipelago run tp PlayerName 8200.5 92 4906.5 180 0
gamemode survival PlayerName
```

From the portal landing, walk north to car 05 at **8200, 92, 4916**.
Stand on the road within five blocks of the car to board. The portal is
out of range. Use **`/parktour 5`** here or **`/parktour 4`** ten blocks
farther north at **8200, 92, 4906**. `/parktour` selects
the nearer car. Each has two rows of two seats. The first passenger starts
a shared 20-second boarding window at 20 TPS. Both vehicles depart together,
even when one is empty. They follow the gate, lagoon, breakout enclosure
and valley roads before returning through the gate. Riders can look around
freely. The route and speed are automatic.

Sneak or use **`/parktour stop`** to leave your seat. Other passengers keep
riding. When everyone leaves, the trip ends. The vehicles also stop if the
road ahead is blocked. They never remove blocks. Temporary display entities and
occupied seats do not persist in the save. The administrator's `jurassic status`
shows the phase, occupied seats per car, boarding ticks and route progress.
Passenger positioning uses the Paper 26.3 native entity API. Recheck it when
upgrading the server. The car bodies use vanilla blocks and text displays.

### Generator 4 and the tour gate

The [source register](references.md#generator-4-additions) lists the film
locations, adaptations and deliberate limits. Nine more sites appear in the
atlas. The two new visitor centre rooms connect via the existing side galleries.
The seven new districts have a southern entrance and a trail from an existing
road or landing. Gyrospheres, transport equipment and the gate leaves are static.

Start at the visitor centre forecourt (8200, 4925), follow the road north
via (8180, 4710), (8150, 4550) and (8050, 4470), then approach the south face
at (8000, 4340). The gate spans the road at (8000, 4300). The Java command
below puts an operator on that approach inside the isolated world.

```text
/execute in minecraft:jurassic_archipelago run tp @s 8000.5 84 4340.5 180 -14
```

The build compiles the original gate and map artwork from `../jurassic-gate`.
No spawn-world save or migration script is used. **Keep ArkJurassic enabled.**
Paper persists locked map identities and the supporting frames. The plugin
renders the 56 map faces on load. The stored map pixels alone do not contain
the lettering. Back up the entire save, including its map data.

### Generator 3 and the playtest fixes

The regular terrain pass builds [thirteen new sets](references.md#generator-3-additions)
on the six islands. These additions continue in generators 4 and 5.
For the two-car tour, use the **generator 5 play ZIP** in an empty server
directory, or generate a fresh world using the plugin from this revision.
The archived survey in the manifest used an earlier build of the same
terrain generator and keeps its original plugin for reproducibility.
Install ArkDinos and, for map tests, ArkAtlas from this revision, one JAR per plugin.
The [test results](RESULTS.md) identify these builds by SHA-256. The optimized
model inputs and Java pack from the December model release still apply.
Using its older ArkDinos binary skips the mount fixes.

In the bound world, the Nublar landing, boarding bays and visitor center suppress hostile
spawns, targeting and damage to players from hostile mobs. Explosions preserve
the terrain there. The 5×5 landing also reserves its floor and two blocks of
clearance. If the original target lacks two air blocks above grass or dirt,
teleport and respawn can use clear grass or dirt at the same elevation within eight
blocks in loaded chunks. If none is available, the original target is retained.
No terrain is rebuilt and the world's difficulty is unchanged.

## Native test and artifacts

```sh
python3 world-design/jurassic/runtime.py \
  --paper-cache /path/to/bootstrapped-paper \
  --paper-jar /path/to/verified-paper.jar --java-home /path/to/jdk25 \
  --output /path/to/new-test-artifacts
```

Use the printed fixture directory as `REFERENCE` after the reference passes.
Run the survey in its own new output directory. It extracts the checked save,
reopens its UUID and generates each registered rectangle in the copy.

```sh
python3 world-design/jurassic/site_survey.py \
  --paper-cache /path/to/bootstrapped-paper \
  --paper-jar /path/to/verified-paper.jar --java-home /path/to/jdk25 \
  --reference "$REFERENCE" --output /path/to/new-survey-artifacts
```

The loopback-only fixture uses cached inputs and opens no historical world. It
records actual versions, hashes, API heights, TPS/MSPT/RSS, disk use and native
blocks. Checks include clean restart and deliberately overstated-checkpoint
recovery. The latter is fault injection, **not an actual process-crash test**.
Header-entry counts are metrics; coverage requires exhaustive decompression,
matching coordinates and `full` status. Trunk and persistent leaves are checked.

Paper 26.3 stores dimensions inside the primary save. A dimension payload alone
is **not a standalone save**. The separate complete test-save archive includes
primary `level.dat`, dimensions and matching plugin/state. Keep its original JAR.
Extract to a **fresh isolated server directory**, set `level-name=fixture` in
`server.properties`,
bind loopback while testing and verify `jurassic open` / `jurassic status` before
admitting players. Use `jurassic_archipelago-survey-isolated-save.tar.gz` for
all sites. The smaller isolated save contains the initial reference alone.
Both start players in a separate flat lobby. To visit the valley, use the
following operator command with the actual test player name.

```text
execute in minecraft:jurassic_archipelago run tp PlayerName 8192.5 80 3072.5
```

Never overlay metadata or player data onto a played server.
Existing-save import remains a separate migration task. Large archives/images
belong in checksummed artifacts, not source commits.

`native_render.py` reads saved surface blocks/biomes; its map is **not a client
screenshot**. Source-model galleries are likewise not client evidence.

## Shared integration files

```sh
python3 world-design/jurassic/generate.py export \
  --receipt "$REFERENCE/report.json" --survey "$SURVEY/sites.json" \
  --output /path/to/new-integration-files
```

Set `SURVEY` to the stopped survey fixture. Keep its saved regions, grade data,
archive and JARs alongside the report. Export checks the shared UUID, inputs,
archive, complete rectangle union, marker blocks and sampled road columns. The
2,048-pixel survey overview has one pixel per chunk, with missing
coverage transparent. A 512-pixel detail map shows the Nublar reference.
Omit `--survey` to export the reference alone.

The [in-game atlas](../../atlas-plugin/README.md#jurassic-archipelago) ships
with `terrain.png`, `sites.yml` and `terrain-report.json` in
[`config/arkatlas/jurassic_archipelago/`](../../config/arkatlas/jurassic_archipelago/).
Generator 5 fills gaps between saved survey samples. All five zoom levels
(1, 4, 8, 16, 32) work independently of BlueMap and the survey export.

Unbuilt landmarks are not advertised as built. Quest output is coordinate data,
not an installed mission. Merge panel world records; retain existing maps. Follow
[Atlas configuration](../../atlas-plugin/README.md) for independent world IDs and
starter grants.

Before players enter, register the bound world in the deployment's Multiverse
setup and merge an independent inventory group into its existing groups file:

```yaml
groups:
  jurassic:
    worlds: [jurassic_archipelago]
    shares: [all]
```

Keep existing Survival and Creative groups intact. Panel validation rejects a
Jurassic group mixed with either. See the [Java retest](RESULTS.md#playtest-scope)
for Multiverse portal, inventory and respawn observations, a solo flight and a
boat crossing. Mounted portal travel and longer passenger journeys remain open.

## Second spawn portal

Use the **west** arch on the main spawn plaza at **−506, 114, −355**.
It takes you to the Nublar visitor centre at **8200, 92, 4927**, facing the
tour cars. Walk west through the arch at **8194, 92, 4927** to return to the
main spawn. Dismount first. The east arch still leads to Creative.

For an existing server, check the two sites before building. The template
assumes the main plaza from this deployment. Adapt its coordinates if your
spawn differs. Keep players out until the inventory group above is active.

1. Open a fresh world with `jurassic open` or reopen its matching bound save.
   With the world open, register it in Multiverse Core if missing using
   `mv import jurassic_archipelago normal --generator ArkJurassic`.
   Set `mv modify jurassic_archipelago set auto-load false` so ArkJurassic
   owns startup and validates the binding. Keep respawn in the same world.
2. With the server stopped, merge the two entries in [portals.yml](portals.yml)
   under the existing `portals` key. Preserve the Creative pair. Grant the two
   corresponding public permissions from [permissions.yml](../../config/permissions.yml).
   Add `jurassic_archipelago` to both ArkDinos lists, `survival-worlds` and
   `prototype-worlds`, and enable `wild-spawning.enabled`.
3. Start normally. Check `jurassic status`, `mv list`, `mvinv list` and
   `mvp list`. Each trigger is three blocks wide along Z and four high.
   Keep the opening empty. Frame it with a five-block threshold one block
   below foot level, pillars at Z ± 2 and a lit lintel four blocks above
   foot level. Protect the return arch and landing against edits. Test both
   directions as a regular Survival player and verify inventory restoration.

Once the islands are open, run these commands in the server console to
disable vanilla spawning and raids in Jurassic only.

```text
execute in minecraft:jurassic_archipelago run gamerule minecraft:spawn_mobs false
execute in minecraft:jurassic_archipelago run gamerule minecraft:spawn_monsters false
execute in minecraft:jurassic_archipelago run gamerule minecraft:spawn_patrols false
execute in minecraft:jurassic_archipelago run gamerule minecraft:spawn_phantoms false
execute in minecraft:jurassic_archipelago run gamerule minecraft:spawn_wandering_traders false
execute in minecraft:jurassic_archipelago run gamerule minecraft:spawn_wardens false
execute in minecraft:jurassic_archipelago run gamerule minecraft:spawner_blocks_work false
execute in minecraft:jurassic_archipelago run gamerule minecraft:raids false
```

These rules leave existing mobs in place. Avoid blanket monster removal and
WorldGuard `mob-spawning` bans. ArkDinos uses Ravagers tagged `ark_dino` for
several predators and respects WorldGuard spawn restrictions.

To open the visitor centre in the admin panel, [enable the Jurassic Archipelago map in BlueMap](../../docs/Administration.md#jurassic-archipelago).

## Animals and optional scene

Only in `jurassic_archipelago`, ArkDinos checks for wild spawns every 50 ticks
and doubles `per-player` and `nearby-limit` up to 32 each. With default settings,
that allows 16 wild dinosaurs per living Survival player, up to 64 per world
and 12 within 96 blocks of a spawn site. Each check can add up to two animals.
On a moving tour, ArkDinos looks for sites 32–60 blocks ahead on either side
of the road. Other worlds keep their configured limits and 200-tick interval.

Gallimimus is a separate species, model, animation/export set and egg. Its final
independent design and measured bounds are tested alongside existing dinosaurs.
Wild herds graze and navigate near loaded Survival players, share a nearby Rex
threat and use separation/native pathfinding. Owner, rider, Stay and leash control
is preserved. Biomes choose first spawns; a biome crossing does not teleport or
remove an animal.

`/dinos scene start|stop|status` requires `ark.jurassic.scene`. This optional
prototype creates eight temporary Gallimimus plus one Rex only with spectators,
loaded safe positions and enough space under the configured limits. The scene
uses the original values even in Jurassic. Defaults of eight per player and
six nearby cannot admit nine extras. For an empty test area, try twelve per
player and twelve nearby. Existing populations count.
There is no automatic respawn loop. Timed phases, no-viewer abort, five-minute
cooldown and UUID/tag-scoped cleanup preserve animals tamed during the scene.

The pinned Paper 26.3 activation policy can otherwise stop a distant grazing
carrier. The scene keeps only its exact temporary actors active with a short
portal cooldown and restores each original value immediately on taming or
cleanup. Re-run the native over-200-tick scene checks when changing Paper.
Loaded chunks must also tick entities: the scene refuses to start, or aborts,
when an actor's chunk stops entity ticking. It adds no chunk tickets and does
not increase simulation distance. Move close enough to keep the whole scene
within the server's simulation distance.

The [chase fixture](../../dino-plugin/src/encounter/README.md) runs on actual
terrain with `--chase-only --jurassic-plugin jurassic-plugin/build/ArkJurassic-0.1.0.jar`.
The rendered Java observations are separate. Film timing, multiplayer load
and Bedrock/Switch rendering still need testing.
