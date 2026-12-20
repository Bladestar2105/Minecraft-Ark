# Island traversal survey

Generator 5 · seed 19930611 · definition `dd41fc3f` · implementation `d03a75c5`

The local play-world archive includes a terrain map in `Inseln/island-traversal.png`.

## Terrain

The offline scan evaluated every block column within each island's polygon bounds, padded by at least 272 blocks and rounded out to chunks. The generator limits island influence to a 250-block margin. The six survey rectangles include a small overlap over open water. The totals count evaluations and count each land chunk once. Continuous ocean surrounds each island. No land bridge connects the six island regions. River channels separate four dry sections of Muerta. The inland basin on Tacaño is enclosed.

| Island | Land columns | Land chunks | Coastal chunks | Highest ground | Main dry walking area |
| --- | ---: | ---: | ---: | ---: | ---: |
| Matanceros | 17,418,952 | 69,143 | 2,193 | 174 | 17,323,418 |
| Muerta | 17,504,558 | 69,639 | 2,599 | 129 | 14,575,083 |
| Nublar | 59,681,281 | 235,108 | 2,573 | 216 | 59,542,885 |
| Pena | 8,327,116 | 33,141 | 1,048 | 288 | 8,281,481 |
| Sorna | 124,038,467 | 487,680 | 5,437 | 246 | 123,624,430 |
| Tacano | 16,424,154 | 65,142 | 1,299 | 205 | 16,417,240 |

In total the scan made 395,893,248 height evaluations, including 243,394,528 dry columns across 959,853 chunks. It found 172,176 dry blocks facing open water in 15,149 coastal chunks. The Peña ridge adjustment reduced the area at the generator limit Y=288 from 1,108,217 to 15,566 columns. Height values use the generator's build limit. Walking areas use cardinal neighbors with a maximum one-block step across bare dry terrain.

## Paths and access

* All 20 trails, covering 33,991 sampled center points including shared endpoints, have a connected route over the generated road. Maximum centerline height change is one block. The test allows movement within the road width, using the viaduct deck where applicable.
* All 46 catalog entries and 57 access points were checked. Each of the 55 land access points has a path to the surrounding area and a reachable position within 7 horizontal blocks of the landmark center. The other two access points are on the river. All five visitor-center rooms are reachable from the exterior forecourt. The test allows turns around furniture, trees and terrain.
* The vehicle test sampled 19,638 vehicle positions and 434,401 support columns across 583 chunks. Each car traverses the 7,410.258-block loop plus ten blocks in the boarding area. With the route's speed schedule, yaw and 1.93 × 2.94 half-extents, no obstruction was found in the four blocks above the surface. A single-car sweep on the earlier route encountered overhanging leaves in 43 positions.
* All 2,468 samples of the Sorna boat route have a connected 3 × 3 water footprint and two blocks of overhead clearance. This includes the adjusted approach to the river pier. Ocean-connected water lies six horizontal blocks from the center of each of the five dock sites. At the eastern aviary berth it lies two blocks from the end of the pier.

## Scope of the checks

These are offline generator measurements. The local same-package Java probes read the project's Terrain and TerrainData, collect the real generateNoise and generateSurface calls for routes, ports and landmark windows, and represent block data by material for clearance checks. The coast scan uses terrain across every column. Ocean connectivity additionally overlays generated blocks at built areas and river crossings. The pathfinder checks support, two blocks of headroom, one-block steps and space for jumps. It approximates collision shapes and excludes non-walkable block types. It does not simulate vehicle physics, player input, changing world state or chunk loading. Small points can overlap at map scale.

[Terrain totals](coast.txt) · [Access measurements](access.txt) · [Trail checks](tracks.txt) · [Vehicle sweep](sweep.txt) · [Boat route](marine.txt) · [Ocean connections](ocean.txt)

The access file records a target offset when furniture or terrain occupies a site's exact center. A value of −1 for water distance means no reachable water edge in that local window. In the ocean file, −1 means no connection within the 150-block search area.
