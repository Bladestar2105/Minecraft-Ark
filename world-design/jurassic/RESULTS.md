# Native site surveys and rendered Java views

## Generator 5 · 13 December 2026

The [two tour cars](README.md#generator-5-and-the-two-tour-cars) use the
same island definitions and terrain implementation as the generator 5 survey.
Use ArkJurassic 0.1.0 SHA-256
`a4f9551ca187a68718eb3aa9de5ebd203e2789ccc8232c4dd2edfd37d9af8c74`
for the two four-seat vehicles and the sheltered boarding area.
The [player instructions](README.md#generator-5-and-the-two-tour-cars)
include both stop coordinates. The [vehicle references](references.md#generator-5-tour-cars)
describe how the numbered bodies were designed.

### Island fixes and scope

The [terrain scan](reports/traversal-v5/README.md) checked six padded island
rectangles, including their coastlines. It covered 959,853 distinct land
chunks, the 20 trails, the Sorna boat route and the 46 catalogued places.
The scan evaluated generator heights and audited the generated surfaces of
specific routes. It did not save every chunk. Intervening terrain generates
on demand. A complete 4,194,304-chunk prebuild and physical device acceptance
remain open.

The first vehicle trial stopped at overhanging leaves near (8007, 3216).
The generator now paves after placing trees, keeps the road clear above the
surface and builds structures last. Three steep approaches have gentler grades.
A viaduct crosses the Nublar gorge. The eastern Sorna aviary berth now connects
to the deck. A new river bend provides a continuous navigable channel near the
old pier. Two overlapping survey rectangles keep the bend and both banks in
the saved area within the existing 30,000-chunk landmark budget. The Peña ridge
reaches the generator ceiling on 15,566 columns, down from 1,108,217.

### Java travel

The [Java client comparison](reports/traversal-v5/island-visits.json)
covers two isolated saves on Paper 26.3 build 277. A rendered Java 26.3 client
visited every landmark on each pass. The 57 listed approaches correspond to
55 distinct positions. The player walked at 53 and swam at two in Survival
on Peaceful with saturation, ending each test at 20 HP. Teleports separated
locations. The second pass included seven Spectator flights totalling 2,011.73
horizontal blocks. The first run logged a watchdog dump on Tacaño. Waiting
for terrain before each leg and increasing the server view distance from five
to seven chunks coincided with a clean repeat. These are local observations
under varying host load.

The three additional uninterrupted Survival routes covered 628.54 blocks on
the viaduct, through the aviary to its eastern pier and in the river. In the
wet forest a spruce root directly north of the approach still requires a turn.
From (-8000, -7042), walk three blocks west before heading north.

The reference and landmark surveys and the second island visit used the
earlier generator 5 build `5917f2e1`. Its checkpoint test completed all
16,384 FULL reference chunks in 388.04 seconds including restart. The
two-car plugin preserves the seed, definitions and generator implementation.
The original survey archive retains its original plugin checksum.

The [survey report](reports/sites-v5-20261213.json) confirms **40,936 unique
FULL chunks** in the union of the reference and the 29,204 landmark chunks.
Its 41 bounded jobs took 1,373 seconds on a busy local machine. The saved
blocks passed 134 feature checks. The gate matched all 1,456 materials.
The [manifest](world-manifest.json) records the source archive, which
predates the two-car update. The separate local play ZIP includes the
two-car plugin. After extraction on a fresh isolated server, the saved
UUID reopened with the same definition and implementation hashes. ArkDinos,
ArkAtlas and ArkJurassic loaded together. The test found 56 sign frames and
zero car parts before visitors arrived. A guest joined, boarded car 05
with `/parktour 5` and dismounted with `/parktour stop`. The two parked cars had 204
display parts. After disconnect the world contained zero car parts and the
server shut down cleanly.

### Two-car trials

The [multiplayer log](reports/traversal-v5/multiplayer.json) separates two
local Java protocol tests. In the first, the earlier parking arrangement
left car 04 on a step. Both cars completed the ride with four occupants
each through 482 samples. The ninth client could replace someone who left,
but could not enter a full car. The two cars crossed the gate in both
directions. The passengers received eight arrival messages.

The final stop is six blocks closer to the visitor centre. Both cars now
park on level ground. The [clearance sweep](reports/traversal-v5/sweep.txt)
checks both paths, including the terminal, at all 19,638 vehicle positions.
The convoy stops before moving into an obstruction. In the second protocol
test a stone block at (8200, 93, 4896) stopped both cars. Eight riders
received the stop message and the block remained intact. Reboarding worked
after the tester cleared the road. No temporary seats or panels remained
after the players left the world.

The [test-client check](reports/traversal-v5/teleport-check.json) identifies
the cause of movement warnings during scripted boarding. A protocol client
treated relative teleports like absolute coordinates. Repeating the test with
the corrected acknowledgement eliminated the warnings. This change only
affected the test harness.

### Riding in car 04

The [client trace](reports/traversal-v5/tour-client.json) records the
7,420-block trip on the two-car build. One Java 26.3 client rendered the
ride. Eight protocol clients joined the boarding test. One disconnected
and another took the vacant seat. All 1,513 occupancy checks during
the drive found four guests in each car. The two cars crossed the gate
northbound and southbound without teleporting the riders. The local
passenger had 20 HP through the last sample. The moving portion took
490.64 seconds. Both cars parked empty after the trip.

Earlier views showed the seat sliding relative to the body and the body
turning almost black at the lagoon. The seat and body now use block
displays with the same interpolation. The outdoor panels use sky light.
The repeat showed the paint on the hill and at the lagoon. All
4,763 client samples found the 100 body blocks of the passenger's car
within four blocks. On a steep descent the 14-block sampling sphere
contained only the lead car in 5 samples. The count measures proximity.
The camera can still be facing away from either car.

In the separate exterior run a spectator watched eight protocol guests
cross the gate. One guest left car 04 and another disconnected. Both
vehicles kept moving after the last two guests in 04 dismounted. The four
guests in 05 kept their seats. The final dismount removed the convoy.
Closing all clients at once in the first exterior run produced four chat
delivery warnings after the test. Waiting for each logout in the repeat
avoided those warnings. The local clients used offline identities and
could not access account or Realms services. No console was involved.

## Generator 4 · 13 December 2026

This pass extends generator 3 with the original Jurassic Ark gate, two
rooms in the visitor centre and seven districts. The [film inventory](references.md#generator-4-additions)
distinguishes the production references from the invented geography.
Use the [generator 4 instructions](README.md#generator-4-and-the-tour-gate) and
the matching ArkJurassic 0.1.0 binary, SHA-256
`45ca2f3978424caa79d3dabac7e5363ae91491414004fbaa6ec8e4eefc317c83`.
The generator binds a fresh save. The deployed world, its release identity,
existing saves and the original spawn gate remain untouched.

The Paper 26.3 build 273 reference run on Temurin 25.0.5+8 stopped and
restarted at a checkpoint. It recovered a deliberately overstated progress
counter and completed the 16,384 reference chunks. The saved files contained
the expected native FULL status for every reference chunk. Repeating the
open operation with a different seed or implementation is rejected by the binding checks.

The [survey save](reports/sites-v4-20261213.json) contains 41,723 verified
FULL chunks across six islands. The 29,991 chunks intersecting landmark
rectangles overlap the initial reference. The survey includes 46 locations,
134 material checks and 57 approach columns. The nine new entries all have
two blocks of air above the approach surface. The original river and aviary
access points include water approaches. Intervening terrain generates as
players travel. This is partial coverage of the 4,194,304-chunk border.

The Java structure tests follow 25 routes inside the new districts. They check
the ground, steps, overhead space and both new entrances from the rotunda.
Separate terrain tests sample the seven connecting trails up to the district
entrances. The old riverbank near Matanceros had a five-block step and flooded
sections. The graded approach now rises at most one block per sample.

A rendered Minecraft Java 26.3 client on macOS started at the visitor centre
forecourt, followed five waypoints to the gate and crossed it in both directions
using movement input. The seven uninterrupted segments covered 804.5 horizontal
blocks in 741 intermediate position samples plus segment endpoints. The player reached the southern approach with
20/20 health. The test used Survival on Peaceful with saturation, on foot.
Client auto-jump was enabled for the approach and the controller never
issued a manual jump. Both gate crossings were level at Y=84.
The server view and simulation distances were 10 and 7 chunks.
Host load varied. The largest distance between samples was 7.30 blocks on
the approach. No teleport interrupted the walk. On rejoining after restart
Paper logged one movement warning at the saved coordinates. The client
appeared at the recorded finish position. No displacement was observed.

The [gate and client measurements](reports/gate-v4-20261213.json) compare
the stopped Java save to the original project gate. All 1,456 block states
matched after the 180-degree turn. Eight fires were lit. The 13 × 15 × 9
passage was clear. All 686 road samples from the north approach to the
forecourt had two blocks of headroom and steps of at most one block.
The same 56 frames and maps survived a clean restart. In both client sessions,
the SHA-256 hashes of all 56 received colour arrays matched the original
128 × 128 tiles at their expected positions. The plugin supplies 917,504
pixels at runtime. Zero stored native pixels is expected for these custom
renderers. The map display needs the plugin after a restart.

A separate Java client visited the seven districts, auditorium and restaurant
in Spectator mode. The first runs requested four heights before their chunks
were generated. They also exposed clouds or unloaded terrain in some views.
The final run waited for the surrounding 13 × 13 chunks before querying the
height and comparing the biome key, surface and block above. It completed
without those warnings. The camera log includes daylit views inside the
underwater gallery and the filling station. These were isolated test worlds
using the same JAR, seed and definitions as the survey.

These are static sets. No automated vehicle, moving auditorium or erupting
volcano was tested. The new sites do not constitute a complete traversal of
the archipelago. The earlier multiplayer, mounted travel, dinosaur and
inventory results below apply to the versions named there. A physical
Switch, Bedrock clients and production deployment remain outside this run.

### Package update and gate retest · 13 December 2026

The [stable Paper build](https://fill.papermc.io/v3/projects/paper/versions/26.3/builds/277)
and compiler API are now 26.3/277. The server JAR has SHA-256
`7b1ede07ecd07adea3b6fa1f6438a4e05c9ad7884306f9f91529e702be66c425`.
All 12 shared Java library pins still match Paper's embedded library list.
The eight plugin JARs rebuilt byte-for-byte with API 277 and
[PacketEvents 2.15.1](https://github.com/retrooper/packetevents/releases/tag/v2.15.1).
The Paper builds available for Minecraft 26.4 were still alpha.

The extracted survey package passed 382 file checks and reopened world
`7fc3af36-12cd-4a5f-a95b-efef0a327fd5` on 277. ArkJurassic, ArkAtlas,
ArkDinos, BetterModel 3.8.0, PacketEvents 2.15.1, GeyserUtils-Spigot and the
patched GeyserModelEngine 1.0.10 started together. Loading the two sign chunks
found 56 frames. The test released both tickets and shut down without errors.

Build 277 [changed map updates](https://github.com/PaperMC/Paper/pull/14534).
The [separate client retest](reports/gate-277-20261213.json) used only
ArkJurassic and fresh Java 26.3 profiles. Seven views before restart and
three after it matched all 917,504 pixels and 56 tile positions each time.
The original walking test and island survey above remain build 273 results.

The runtime manifest selects [Dungeons and Taverns 6.2.0](https://modrinth.com/datapack/dungeons-and-taverns/version/oEMI4EMf)
for fresh installs of the main world. Its installed name preserves the
world's enabled pack ID. The isolated island package uses its own generator.
It does not include that datapack. CI checks the publisher hashes, pack
formats and world generation files separately with `scripts/verify_datapacks.py`.

## Previous baseline · 12 December 2026

This revision builds on PR #17 at `4ce28ea91365b7d6a466b7ab0c9bf9d79f81f796`.
It leaves the deployed server, inventories and fixed world release unchanged.
The source dependency pins were refreshed. The November measurements below describe the older
generator. Keep each save together with the JAR that generated it. Neither the
November save nor the earlier December survey is bound to generator 3.

## Generator 3 and the Java retest

Follow the [generator 3 instructions](README.md#generator-3-and-the-playtest-fixes).
This version adds detail at thirteen existing locations on all six islands.
It uses a new world binding with the same seed, nine optimized dinosaur
models and eight nest models. See the [production research](references.md#generator-3-additions)
for each design choice and the [site measurements](reports/sites-v3-20261212.json)
for saved blocks, coordinates and actual coverage. These are the new plugin binaries for Paper 26.3 build 273 and
Temurin 25.0.5+8. The earlier release archives identify the files delivered
at those milestones.

| Plugin | SHA-256 |
| --- | --- |
| ArkJurassic 0.1.0 | `7a501cf1b7b4bc8a6ffb2c82a2cc5526455bdceb4e22a787d7b50d5c610ff785` |
| ArkDinos 1.2.2 | `064c4337bea6a35a1689b95861d24935f32bbde9998e3152dd4656a2b78e62bc` |
| ArkAtlas 1.0.1 | `7d83a2a659b2637ceff1e11b0ded835f6ef92537e0b7d680b9486d17f1e06983` |

### Playtest scope

The generator 3 reference and all 33 area jobs produced 41,289 distinct
FULL chunks. The saved-region audit covered 37 landmark footprints, 90
marker blocks and 48 approach columns. Four columns at the Sorna aviary
and river route are water approaches. A column sample cannot establish a
walkable path. The survey archive is 96,132,424 bytes. Its SHA-256 is
`c96eb97c528a25b5b20841b63bdcc9fb5ec78d0652602c2c9985216fee74bd9a`.

A rendered Java client visited all 37 sites in a new generator 3 world.
An earlier build left 57 short-grass blocks above the 255 spruce floor
blocks at the Nublar field clinic. The corrected generator clears that layer
before adding the furniture. The saved survey contains all 255 planks, 199
air blocks, 26 stone blocks, 18 iron blocks, six posts and six barrels at
the inspected layers. A new Java close-up confirms the cleared floor.

The Tacaño test walked from the west bank across the planted span to the
east bank with no intermediate teleport. The road underneath and the climb
to the observation deck each had their own start. All five movement legs
finished within one block along the tested axis with 20 HP. The player
used Survival on Peaceful with saturation and held jump for the two climbs.
Another client run loaded the checked survey archive, verified its UUID
and generator binding, visited the 13 changed sites and landed on grass
at 8192.5 / 80 / 3072.5 with 20 HP. A camera inside the foliage at Tacaño
was repositioned over the road. Both clients and servers exited cleanly.

The initial gameplay retest used generator 2 with the new arrival logic
(ArkJurassic SHA-256 prefix `08bf2055`). A rendered Java 26.3 client on macOS
visited all 37 sites, attempted 34 short walks, passed seven continuous road
checkpoints and reached all three visitor interiors. It stayed mounted for
34 flight samples and 72 boat samples over a 991.81-block Sorna–Tacaño crossing.
All four Pteranodon relocation controls and the rest of the session recorded
zero unknown-passenger messages. All 32 test nests lost their actors and
nest records on removal. The largest sampled rolling mean during the herd
was 15.77 ms. The cold lobby reached 56.79 ms. The earlier 151.09 ms herd
sample did not recur. Local load varied and these observations cannot
establish a cause or measure a frame-rate improvement.

Separate protocol tests passed 155 core and 22 additional checks against
the ArkDinos build above, including the mounted logout, swim recovery and
a real-time feeding cycle. The 14 offline checks do not establish device
compatibility. No Windows Bedrock, mobile Bedrock or physical Switch client
was used.

### Arrival, maps and world boundaries

Two night arrivals in Multiverse on Easy each involved two zombies, a
skeleton and a hit attributed to a nearby zombie. All 30 health samples
were 20/20. The same hit caused damage outside the shelter. The player
walked from the visitor entrance to the control room, kitchen and hatchery
on Easy, unarmored with saturation. Explosion tests preserved the landing
and visitor floor. An unprotected control lost its floor. The cause of the
original hole is unknown.

After removing the entire landing floor in a disposable copy, teleport
and respawn both moved the player to grass at 8189.5 / 80 / 3069.5.
The hole remained open. Fire and liquid at the center also triggered a
safe redirect. Multiverse selected a Jurassic respawn even with lava at the
target. A separate vanilla personal spawn point in lava could instead send
the player to the default world before this plugin had a Jurassic target.

The main Java client run completed 13 allowed portal trips, one denied attempt
and a restart with separate inventories. Seven held uses across two zoom cycles
each advanced the atlas once. The portal runs used the final generator with
an earlier 37-site atlas. The final export produced byte-identical terrain
and marker files. A third start with this export verified all three zoom
widths and one Jurassic map. Crowded symbols and captions now yield to
earlier markers and the player. Brown grid cells indicate missing survey
data. They do not predict the terrain.

Slimes killed the test player twice in the separate flat Ark test world
after a restart. The operator moved the slimes, recovered the dropped
emeralds and map and reset the test level to 3 in Ark. The next Jurassic
arrival retained the original Jurassic inventory and level 11. The Ark
recovery does not test automatic inventory retention after death. The third
session added two uninterrupted portal crossings at 20 HP. Both directions
preserved the expected inventories, map IDs, levels and Ender chest contents.

### Mounts and tracking

The previous ArkDinos build sent a final passenger list after the client
had forgotten a persistent Pteranodon. The [two-viewer regression](../../dino-plugin/src/encounter/README.md)
now checks range departure, a return to the same animal and a world change.
The second observer kept the model. Five native encounter runs passed 96
checks including repeated controls, contact, lazy chunks and distant viewers.
The two-viewer run passed all 34 checks again on generator 3.
Disconnecting in the saddle also passed with WorldGuard 7.0.21 after moving
the dismount ahead of session teardown.

The old persistence test started a Velociraptor close to a 64-block drop.
It was missing before restart. The exact cause was not logged. The combined
flight and restart test now uses a larger enclosed floor. All 24 original
UUIDs and species were present in saved chunks before and after restart.

## Earlier generator 2 milestones

The remaining December sections describe the original survey and model
downloads. Their archives have separate identities from generator 3.

### Optimized assets and viewer cleanup

The [model update](https://github.com/Bladestar2105/Minecraft-Ark/releases/tag/jurassic-models-2026-12-12)
uses the same generator and survey save as the original site milestone.
The original model release used ArkDinos SHA-256
`652dbfec59f525fb041b5dd7079b18cf43dd1ae703d698d0e9e6bdb8715f41e6`
with its matching model inputs and packs. The version label alone is ambiguous.
The [measurement file](reports/optimized-models-20261212.json) records the
exact binaries, baseline, model counts, cache observations and control runs.

All nine species retain the same animation data, bones, embedded skins and
collision shapes. The optimized exports have 1,751 cubes and 10,073 faces,
down from 1,762 and 10,572. The compiled Java pack removes 499 faces and
11 whole cubes. The Bedrock pack removes 998 faces and 22 cubes across
normal and tinted geometry. The Java ZIP is 1,949,898 bytes, down from
1,953,422 with the same optional player modules. No FPS gain is inferred.

The offline renderer produced 704 identical image pairs at 320 × 240.
For each of 44 clips, the comparison sampled 0%, 25%, 50% and 75% of the
duration from the front, side and two opposite diagonal views. The
[17 separate client pairs](https://github.com/Bladestar2105/Minecraft-Ark/releases/download/jurassic-models-2026-12-12/modellvergleich.html)
used fixed camera positions, an isolated grass patch or a pool and the
same earlier ArkDinos build (`7ce3c3ad`) on both sides. A repeat pool
session captured a full Mosasaurus. Movement, light and clouds vary.

On the earlier build the protocol client saw nine empty passenger messages
after removal of their native carriers. Unpairing on ordinary tracking
loss fixed that path. A second observer still saw nine stale messages
during a world change. The final adapter also unpairs a departing viewer
before a cross-world teleport. On the final JAR the two-viewer test passed
31 checks in 440 ticks. Neither client retained any of the nine carriers
or 97 displays. A separate stationary rendered run reached cooldown without
the passenger warnings. The ordinary lifecycle and controlled-contact
tests passed 23 and 11 checks respectively.

For the Java cache check a new isolated client profile connected to the
same loopback server three times, restarting the client each time. The
first start downloaded the required pack once. The next two needed no HTTP
request and retained a byte-identical file. The client rendered Gallimimus
each time. Offline profile and Realms authentication were unavailable.
These observations do not cover Bedrock caches or physical consoles.

In the [two-rider Triceratops trial](https://github.com/Bladestar2105/Minecraft-Ark/releases/download/jurassic-models-2026-12-12/java-triceratops-273.zip),
the rendered Java owner and a protocol guest exchanged roles on a flat
test area with public riding enabled. The two rides covered 7.2 and 9.9
blocks. At rest the seats were 1.2 blocks apart. The passenger could
dismount alone. When the driver dismounted first, both riders were released.
The front rider partly obstructed the rear rider's first-person view.
The fixture set ownership and permissions directly. This did not test
the menu, private riding restrictions or mounted world changes.

An independent Multiverse trial used ArkAtlas and ArkJurassic in a private
copy with three inventory groups and test portals. One non-operator protocol
player completed 16 crossings, a denied permission check, rejoining and a
death with respawn on Nublar. Survival, Creative and Jurassic retained
separate items, Ender chests and experience. Map IDs 0 and 1 remained tied
to Survival and Jurassic across restarts. The trial used a test image for
the existing map. Multiverse logged a warning when probing the generator
with an unrelated world name. See the [integration notes and measurements](https://github.com/Bladestar2105/Minecraft-Ark/releases/download/jurassic-models-2026-12-12/multiverse-273.zip).

## Earlier package refresh after the reference run

[The new package report](reports/packages-20261212.json) records the current
artifacts separately from the original terrain and camera measurements.
The saved world and generator are unchanged. Paper 26.3 build 273 reopened
the combined save with its original UUID. ArkDinos was rebuilt for BetterModel
3.8.0, PacketEvents 2.15.0, Geyser 2.12.2-b1333 and GeyserModelEngine 1.0.10.
Use the matching Java pack with the new ArkDinos JAR. Both ArkDinos builds
report 1.2.2, so verify their SHA-256 values before use. The generated Java
pack used for the rendered test and the protocol fixture differ in ZIP metadata.
All extracted filenames and contents match. The Bedrock downloads are the
post-restart files from the native Geyser test.

The previous upstream release stopped serving both 1.0.9 assets. Fetching
1.0.10 into an empty cache reproduced the original early-viewer failure in
the unpatched bridge. With the updated transformer, exactly one initial
actor packet reached the test viewer. The native model checks covered nine
registrations, the Gallimimus seat and run, four actual passenger rebuilds
and growth after restart. A separate translator test covered eight rideable
species. The chase passed all 22 checks again. Neither protocol test included
a physical Bedrock client.

The 36-image world gallery below documents the first run on build 258.
The individual species gallery and stationary pack comparison use build 273.
Live server upgrades require a backup and a coordinated replacement of
versioned plugins, Geyser extensions and client packs. Do not retain duplicate
old plugin JARs. Existing world datapacks keep the names enabled by the
original save. No automatic migration or production installation was run.

## Scope of the December build

The [world manifest](world-manifest.json) counts generated rectangles separately
from acceptance. The continuous reference spans X 7168–9215 and Z 2048–4095.
The separate survey starts from its stopped save, reopens the same UUID and
adds the full catalogue rectangles, including three rooms inside the visitor
center. Each site rectangle includes both edges around the registered center.
Area jobs expand outward to chunk boundaries. Duplicate chunks count once.

| Area | Features available for inspection |
| --- | --- |
| Nublar valley | Grassy hill, sheltered fallen tree with horizontal bark, wooded ridges, unobstructed start positions and a trail around the herd |
| Nublar park | Arrival cascade and landing pad, Brachiosaurus and Triceratops clearings, open gate, tour road, visitor center with lit rotunda, skeleton, kitchen, control and hatchery, breached fence, raptor pen, utility plant, forest junction and East Dock |
| Sorna | Landing, herbivore meadow, wet forest, trailer and collection camps, nests, long grass, worker village, falls, airstrip, wreck, laboratory, elevated wire aviary, river, workboat, crane and beach |
| Matanceros and Muerta | Sheltered bay and pier on one island, mangroves, tidal channel and raised monitoring station on the other |
| Tacaño and Peña | Basin causeway and power station, cliff-top landing pad and wind indicator |

These are original builds for `classic_adventure`. [The source ledger](references.md)
identifies the design additions and screen references. A built location does
not imply scripted encounters, new species or film-fidelity approval. Camera
positions, shorelines and the distances between locations are gameplay choices.
The 2015 profile remains disabled.

### Generation and recovery

[The reference run](reports/reference-native-20261212.json) used Paper 26.3/258
and Temurin 25.0.5+8. A 3 GiB heap ceiling and 16 concurrent chunk requests
per batch were used in the isolated fixture. The default batch remains four.
API build heights were −64 through 319. The 16,384 FULL chunks took 166.33 s
including restart and checkpoint fault injection. When the saved cursor was
advanced from 48 to 1,024, the prefix audit rewound it to 48. A clean restart
also preserved a legitimately paused cursor. The test did not simulate power loss.

For 52 active in-flight samples the median reported MSPT was 1.61, maximum
32.10 and lowest one-minute TPS 19.95. Peak sampled process RSS was 1,385,392
KiB. The saved dimension used 92,592,581 bytes including its partial boundary
chunks. Scaling this inland run linearly gives about 11.8 hours and 22.1 GiB
for 4,194,304 chunks. Ocean, buildings, concurrent activity and region overhead
will vary. No full-square job or production tuning was attempted.

[The survey](reports/sites-20261212.json) lists the job rectangles and actual
block signatures. Its 33 jobs bring the union to 41,289 FULL chunks. The
[independent restore](reports/restore-20261212.json) reopened the same UUID
and verified the saved columns without starting a generation job. The
606 sampled columns from the gate to the paved forecourt have two blocks of
headroom and a maximum one-block step. The five-block-wide waterway checks
sample terrain depth and exclude boardwalks. They do not prove an entire
inter-island voyage. Water and elevated walkways can lie above the recorded
terrain grade, especially at the aviary. Use spectator mode to inspect an
unfamiliar site before moving a player there. The final build closes the
18-block gap in the approach and suppresses ground plants on reshaped sites.
At X −4508, Z −6550 the saved ravine has water at Y 180 and air above it.

An initial terrain test found a dry barrier across the southern Muerta
channel and a shallow bend near the Sorna crane. The regenerated save keeps
these channels open. In a separate copy a rendered Java player boarded a
vanilla oak boat at X −3867.5, Z 10800.5. Automated forward input moved the
boat past Z 10909 and the player coasted to Z 10913.90. This verifies the
short Muerta exit. A [separate single-player boat run](https://github.com/Bladestar2105/Minecraft-Ark/releases/download/jurassic-sites-2026-12-12/java-sorna-tacano-273.zip)
later covered 991.2 blocks between Sorna and Tacaño.

### Chase and rendered observations

[The separate native chase](reports/valley-chase-20261212.json) ran for 440
ticks with eight Gallimimus, a Rex and a single protocol 777 Survival viewer
on fresh v2 terrain. All nine animals used native paths. All eight prey moved
away repeatedly, three were sampled grazing. The closest recorded predator–prey
separation was 35.325 blocks. No contact is inferred. Median reported MSPT was
4.284, with up to 841 loaded chunks. No scene actors, herd trackers or forced
or plugin-held chunks remained. The viewer loaded the chunks without test
tickets. See the [Java observations](reports/java-client-20261212.json) and
[device matrix](acceptance.md) for the separate rendered runs.

For the views, isolated copies used a loopback-only Paper server, the local
Java 26.3 client, no installed client mods and a test driver that requests the
client screenshot function. Coordinates were set by server commands. The
first five terrain frames use the landmark cameras, without model plugins. Herd and
Rex frames use additional positions and a locally selected Java resource pack.
The server allowed natural loading beyond the saved patches. Those transient
chunks, test players and animals are excluded from the delivered archives.

The moving herd and Rex sessions logged 12 and 13 passenger updates for
unknown vehicles respectively. A stationary control logged nine at removal,
with no rider involved. Rendering continued. The later packet checks and
cleanup fix are described above. This observation was separate from the
earlier GeyserUtils property issue. No Bedrock client or physical console was used.

The [model audit](reports/model-budget-20261212.md) covers all nine species,
all eight placed eggs and both pack formats. The proposed changes to textures,
geometry and keyframes were experiments at this stage. Only the removal
of enclosed geometry was adopted in the subsequent model update.

### Acceptance remaining at the original site milestone

Pending work includes film comparison, interior and path playthroughs, travel
between all islands, inventory/portal/respawn validation in a production-like
stack, rider and passenger coverage, nest stress tests, pack cache comparisons
and Bedrock/Switch testing. No complete island or device has been signed off.

---

# Historical reference delivery · 22 November 2026

This is a reviewable **intermediate delivery**. The complete six-island world,
the finished Gallimimus film landscape and milestone B's visual acceptance are
not complete. No mandatory film set is declared finished. No production world,
player inventory or existing world release was replaced.

The branch builds on PR #15, including its latest gate correction at
`edf95c041bc3315948686bc4199a3ac5fcae3140`. PR #14's verified receiver property
validation patch is included as source and a checksummed dependency. Neither PR
being open nor a JAR's version name is treated as deployment evidence. See
[versions.json](versions.json) for the distinct source, fixture and observed
server versions.

## What exists

* Native Paper-generated Nublar reference: **2,048 × 2,048 blocks**, at
  x=7168..9215 and z=2048..4095, seed 19930611. All **16,384** requested chunks
  were decompressed and checked for matching coordinates and `minecraft:full`.
  The terrain contains grassland, wooded shoulders, a low hill, persistent
  foliage, a fallen trunk and an access path. The oval clearing and straight
  gravel path need further landscape design. The five camera positions are
  provisional.
* Six distinct island definitions, 37 landmark records, documented interpretations
  and a 32,768-square border. These records are not evidence that the other
  islands or film buildings have been generated or accepted. `world_2015` is
  reserved and disabled.
* An opt-in native generator with four-chunk batches, pause/resume, a bounded
  saved-prefix audit and UUID/seed/version/definition/implementation binding.
  Existing played-terrain migration is not implemented. Reopening a valid bound
  world does not start a generation job.
* A separate Gallimimus species, original model and Java/Bedrock exports, egg,
  care/growth/riding integration, loose herds and an optional nine-animal scene.
  The final design was assigned to **GPT-6.2 Sol, High**: 179 cubes, 12 bones,
  a small toothless beak, S-shaped neck, long running legs and balancing tail.
  Feathering and colour are explicitly reconstruction choices.
* Shared six-axis bounds from the final animated geometry. In particular the
  Mosasaurus upper extent is about 3.634845 blocks; water and size checks now
  consume the same generated limits instead of the old 3.5-block assumption.
* Per-world Atlas identity, MapView IDs and starter grants with legacy support;
  shared landmark/map exports and strict panel validation for a separate
  Jurassic inventory group. These are not native Multiverse acceptance results.

## Measurements and checks

The [reference receipt](reports/reference-native-20261122.json) records Paper
26.3/258, API heights -64..320 and Java 25.0.5+8. Generation, including the
pause/restart and checkpoint experiment, took **1,059.658 seconds**. The custom
dimension occupied **92,584,387 bytes**. Sampled rolling-average MSPT had median
0.509 and p95 1.358; these are not raw tick percentiles. No players or custom
models were present in that terrain measurement. Peak sampled RSS was about
1.26 GB. A linear full-square estimate is roughly 75 hours and 23.7 GB of
dimension data; differing terrain, structures and active players can change it.

The final binding JAR reopened the saved reference and audited all 16,384 chunks.
Copied UUID bindings and a wrong-UUID checkpoint were refused. Clean pause/restart
preserved the cursor. An intentionally overstated checkpoint rewound from 1,024
to the actual 36 saved chunks; this was fault injection, not a process-crash test.

Verification completed on the relevant scopes:

| Scope | Result and actual boundary |
|---|---|
| Model source/export/riding/gait/bounds suite | 49 Python tests; 26,004,552 transformed corner samples across all nine dinosaurs |
| Dinosaur rules | 16 Java test programs, including herd/scene budgets, ownership, growth, riding, movement and shared bounds |
| Full custom-plugin build | All eight modules built; final affected Dino, Atlas and generator JARs rebuilt and checked separately after review fixes |
| Jurassic source/runtime parsers | 29 Python tests and four Java test programs |
| Existing world-design suite on latest PR15 base | 21 tests, including the new gate wrapper |
| Panel | 203 tests with its installed Flask/requests environment |
| Installer/package scripts | 55 passed, two existing optional upstream-fixture skips |
| Atlas | 47 Java assertions; native Paper257 protocol fixture 17/17 including restart, old cards, per-world grants and atomic rejected reloads |
| Real model engines | Seven native gameplay groups on Paper246: all nine registrations, actual packs, Gallimimus single rider/run clip, four existing passenger species and restart |
| Water bounds | Paper246 aquatic 21/21 and swimming 10/10 with the new shared bounds; historical swimming cases do not establish Gallimimus swimming acceptance |
| Wildlife | Seven native groups including biome crossing without UUID/species replacement and preserved owned/named/leashed animals |
| Encounter | Final f08 on Paper258: 90 successful lifecycle/pathfinding/ticking-boundary checks and 11 controlled-contact checks. A separate correctly guard-aborted 410-tick edge run is excluded from full-duration positives; see the exact cohorts and limits in the scene/contact receipts |
| Receiver property guard | Original dependency reproduced failures; derived dependency passed the 12-case regression on Geyser1298 and1303; this does not prove a Switch crash fixed |

Native model, wildlife and water receipts deliberately identify their own
earlier frozen JARs. Later scene-only fixes were checked against the final scene
binary; the receipts are not relabelled as one identical full-stack run.

The actual generated Bedrock pack, manifest UUID/version, ZIP and canonical
content hashes are in the model receipt. A negative control proved that the
pinned bridge can reuse old 59-cube geometry even after installing the 179-cube
inputs. Follow the stopped-server cache backup procedure in
[dino-items/README.md](../../dino-items/README.md); actual cold/warm device-cache
acceptance is still open. Source complexity counts and repeated nests are not
FPS or console-load measurements.

## Usable files and remaining acceptance

The checksummed reference archive includes a complete isolated native save and
its final matching generator JAR/state. Its primary level is named `fixture`.
Follow the [import instructions](README.md#native-test-and-artifacts), use a fresh
isolated directory and never overlay it onto a played server. Generated Atlas
and panel PNGs are maps of saved block/biome data. Gallimimus galleries are source
model renders. **Neither is an actual Minecraft client screenshot.** Large
archives, images and integration exports are separate release artifacts.

No official Java rendered client, Windows/mobile Bedrock client or physical
Switch was used for this delivery. Protocol clients established native gameplay
and packet/server behaviour only. Device acceptance remains `NOT RUN` in
[acceptance.md](acceptance.md). Film framing, many visible nests, client joins
and cache states, protection/portal/respawn/inventory integration, inter-island
boat/flight journeys and second-passenger travel require their own acceptance.

Next required world work is the organic Gallimimus valley and five real camera
views, then Nublar's mandatory architecture/interiors, Sorna's film regions and
the four additional islands. The [manifest](world-manifest.json) keeps generated
and accepted coverage separate; its accepted-region list is empty. The full
4,194,304-chunk square has not been pregenerated.
