# Minecraft ARK 🦕

A prepared survival adventure world, separate creative area and Java/Bedrock crossplay. **Minecraft Java 26.3 · Paper 26.3/278 · Java 25 · no client mods.** Both webinterfaces offer English and German; existing adventure content is mainly German.

[Official wiki](https://github.com/Bladestar2105/Minecraft-Ark/wiki) · [Deutsch](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Home-DE) · [All-in-One guide](https://github.com/Bladestar2105/Minecraft-Ark/wiki/All-in-One) · [Fixed world download](https://github.com/Bladestar2105/Minecraft-Ark/releases/tag/world-2026-11-06)

The optional [Jurassic Archipelago world](world-design/jurassic/README.md)
adds reproducible generation, shared landmark data, Gallimimus and multi-world
maps. The [second spawn portal](world-design/jurassic/README.md#second-spawn-portal) connects the west side of the main plaza to the Nublar tour cars. The [December field tests](world-design/jurassic/RESULTS.md) cover the
Nublar valley, six islands' landmark areas and rendered Java views. Full-island
and device acceptance remain open. The opt-in save leaves the fixed download
and existing player saves unchanged. [Checked versions](world-design/jurassic/versions.json)
distinguish source pins, test runtimes and dated upstream checks.

- 20,480 × 20,480 survival blocks, seed `20261103`, 1,638,400 pregenerated chunks.
- 16 villages/64 houses, 12 dinosaur habitats, trader/witch/pirate camps, boss arenas, quests and an atlas with 55 locations.
- Dinosaur care includes owner feeding to heal injured pets, `/dinos` compass tracking, and Pteranodons that follow a flying owner or land for fish. Meat predators remain hostile throughout feeding; only the final bone completes taming. The source now includes nine models, with Gallimimus in the Jurassic extension, alongside surface swimming, public riding and existing second seats. Real Java/Bedrock/console visual acceptance remains open. See the [dinosaur review](docs/Dinosaur-Review-2026-11-10.md) and [November 16 update notes](docs/Update-2026-11-16.md).
- Separate creative inventories, ender chest and experience; items drop on death in survival.
- Local administration plus an isolated player portal with shared server passwords, optional recovery and own statistics.
- Optional built-in skin editor/wardrobe/signing and persistent private support requests.

## Choose an installation

[`app-2026-12-29.1`](https://github.com/Bladestar2105/Minecraft-Ark/releases/tag/app-2026-12-29.1) uses Geyser 2.13.0-b1359 and ViaVersion 5.13.2 for [Bedrock 26.40–26.71](https://geysermc.org/wiki/geyser/supported-versions/) on stable Paper 26.3. Update ArkDinos 1.2.3 and BetterModel 3.9.0 together. The [in-game Jurassic atlas](atlas-plugin/README.md#jurassic-archipelago) and [wild dinosaur encounters](world-design/jurassic/README.md#animals-and-optional-scene) remain available. For another source revision, build below or use a matching successful [Checks workflow artifact](https://github.com/Bladestar2105/Minecraft-Ark/actions/workflows/checks.yml).

**Binary All-in-One** includes the Docker stack and all eight project JARs. Verify `Minecraft-Ark-app-2026-12-29.1-all-in-one.zip` against the release's `SHA256SUMS` and extract into a new empty directory. Choose the [Jurassic setup command](#independent-modules-and-sign-ins) for the island world or run the default setup below.

```sh
python3 scripts/setup.py
```

Host requirements are Docker with Compose v2, Python 3.10+, an archive extractor and internet. **No host JDK is needed for this binary package.** Setup verifies the JARs, downloads/checks the separate fixed `world-2026-11-06` snapshot, installs pinned dependencies and generates `.env` and private local secrets. It does not accept the EULA or start containers. Do not create `.env`, `data`, `secrets` or `panel-state` before fresh setup.

**From source:** use JDK 25 as well, then:

```sh
git clone https://github.com/Bladestar2105/Minecraft-Ark.git
cd Minecraft-Ark
python3 scripts/build_plugins.py
python3 scripts/setup.py
```

After either route, read the [Minecraft EULA](https://www.minecraft.net/en-us/eula), set `EULA=TRUE` in the generated `.env` only if accepted, and review ports/hosts/permissions. Start explicitly:

```sh
docker compose config --quiet
docker compose build
docker compose up -d
docker compose logs -f minecraft
```

The default `admin` Compose profile starts Minecraft, the panel and the isolated player app. It does not include AdGuard/public DNS. Leave `COMPOSE_PROFILES` empty for game-only startup. The local panel is `http://localhost:8090`, all accounts use the same root login and OP menus appear automatically; read the locally generated recovery admin login privately in `secrets/panel-login.txt`. At least 8 GiB host RAM is a starting recommendation; allow separate disk space for archive, world, renders and backups. [Installation and checks](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Installation) · [Administration](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Administration).

Application releases and world snapshots are separate. New app releases must not change the world's fixed download tag. A world archive alone does not install new plugins. Never extract over a played server or treat fresh setup as an updater.

## Independent modules and sign-ins

Setup installs six plugins by default (ArkDinos, ArkAtlas, ArkPanelBridge, ArkAccounts, ArkWardrobe and ArkSupport). ArkJurassic and ArkAccessBridge are optional. The `--modules` flag selects the entire set to install. Wardrobe and Support require Accounts. See [Modules](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Modules).

To include ArkJurassic alongside all six defaults on a **fresh** installation, use this command in place of the setup step above.

```sh
python3 scripts/setup.py --modules dino,atlas,panel,accounts,wardrobe,support,jurassic
```

After startup, follow the [second spawn portal guide](world-design/jurassic/README.md#second-spawn-portal) to open the island world, separate inventories, configure both portals and enable wild dinosaurs. Then [add the island to BlueMap](docs/Administration.md#jurassic-archipelago).

ArkAccounts owns passwords, recovery, profile and sessions. All players use the root login with their server name/password; `/web` is an alternative for authenticated players. A fresh `/web` check allows first-password/unknown-password setup for five minutes. Registered OPs use the same login and personal pages; administration menus appear after a current server-side OP check and disappear when those rights are removed. The separate local recovery admin remains usable without Minecraft and does not receive player features.

ArkWardrobe adds the own editor/library, `/wardrobe list` and `/wardrobe wear <name>`. Operators configure their own MineSkin key or self-hosted Microsoft/Minecraft account; no shared credentials are supplied. ArkSupport adds `/support [low|normal|high] Message`, private tickets and replies. Admin password resets under **Players** belong to Accounts and stay available without either optional module.

[Player portal](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Player-Portal) · [Account security](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Account-Security) · [Support](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Support) · [Skin editor](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Skin-Editor) · [Signing](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Skin-Signing) · [Dino riding](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Dino-Riding).

## Security, acceptance and licenses

The fresh stack uses Java `online-mode=true` and Floodgate. Existing offline servers that use ArkAccessBridge must [upgrade to ArkAccessBridge 1.2.0 and AuthMe 6.1.0 for Paper together](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Installation#upgrading-arkaccessbridge). A global link alone cannot unlock an existing unbound AuthMe account. Preserve verified local mutual links and private identity data. See [Security](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Security).

Java defaults to port 25565, Bedrock to 19132. PS5/Switch may need a separate connection method. Real OAuth/Minecraft access, client skin display and Bedrock/console controls require actual account/device acceptance; fixture tests do not establish them. No production deployment is implied by these instructions.

Original code/docs: [MIT](LICENSE). Original world design: [CC BY 4.0](WORLD-LICENSE.md), including commercial use with attribution. [Third-party software and credits](THIRD_PARTY.md) retain their own licenses. [Build and tests](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Development). This is not an official Minecraft, Mojang or Microsoft product.
