# Native atlases for separate worlds

Existing `config.yml` `map-id`, `sites.yml`, `terrain.png`, starter records and
old map items continue to refer to `ark`. Keep that MapView ID together with the
server's native map data when backing up or importing worlds. Never reuse a map
ID for a different world.

## Jurassic Archipelago

For a fresh setup, select both `atlas` and `jurassic`. The installer copies the
island files and enables the map in a new or standard single-world config.
It preserves custom configs. Check the world entry below if you use one.

For an existing server with the standard Generator 5 islands (seed 19930611),
verify `Jurassic-Atlas-<release>.zip` against `SHA256SUMS`. Extract it separately
and copy its `jurassic_archipelago/` folder into `data/plugins/ArkAtlas/`.
Update the three files inside that folder. Merge any custom markers into
`sites.yml` and keep the five zoom divisors. Leave the main world's files
and all assigned map IDs in place. The same files are in the full bundle
under `config/arkatlas/jurassic_archipelago/`.

If needed, merge the island entry below into `data/plugins/ArkAtlas/config.yml`.
Use `-1` only for an unassigned map. Load the islands and run `/arkatlas reload`.
Use `/atlas` in Survival on the islands and right-click the map to zoom.

```yaml
map-id: -1 # Keep an existing installation's actual legacy ID.
leaderboard-world: ark
worlds:
  jurassic_archipelago:
    map-id: -1 # Allocated once after the world and image are available.
    sites-file: jurassic_archipelago/sites.yml
    terrain-file: jurassic_archipelago/terrain.png
```

The bundled image keeps 40,936 saved surface samples and fills the remaining
4,153,368 pixels from Generator 5. This static overview shows all six islands.
It does not generate chunks or update BlueMap. The `partial` status in
`terrain-report.json` describes the saved survey. The `atlas` section records
the composite image. A fresh survey export can contain transparent gaps.

The 46 markers in `sites.yml` come from the landmark catalog. This example
shows the layout with an empty marker list. The origin is the center of the
square image and `extent` is its half-width in blocks.

```yaml
world: jurassic_archipelago
origin-x: 0
origin-z: 0
extent: 16384
zoom-divisors: [1, 4, 8, 16, 32]
sites: []
```

Island map and landmarks © 2026 [Bladestar2105](https://github.com/Bladestar2105/Minecraft-Ark),
[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).

## Atlas behavior

Both PNGs must be square and 128–2048 pixels per side. Publish actual generated coverage and
render bounds separately. The panel can display the generated subsection with
`terrain_bounds` inside the full world's 32,768-block bounds.

Use fully transparent pixels for areas outside the survey. The in-game atlas
shows a brown grid there and preserves the terrain colors in surveyed areas.
The player's arrow takes priority. Landmarks are placed in `sites.yml` order.
Icons and names that would cover an earlier marker or name are skipped at that
scale. Zoom in to separate nearby sites. A held use key counts as one zoom
until there has been a gap of at least eight ticks between interactions.

Reload with `/arkatlas reload`. Invalid files or duplicate/cross-world map IDs
retain the active atlases. Each configured world has its own map item identity,
zoom state and starter grant. An old `ark` atlas cannot satisfy the new world's
starter. No atlas is granted in Creative. Replacement `/atlas` still requires a
free inventory slot, and automatic grants wait for Multiverse's inventory
restoration. Inventory groups themselves are configured separately.

`leaderboard-world` places the existing leaderboard at that world's spawn; it
does not create an additional ranking or change saved adventure points.
