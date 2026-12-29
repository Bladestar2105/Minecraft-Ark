# Installation from source

[Deutsch](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Installation-DE) · [Binary All-in-One package](https://github.com/Bladestar2105/Minecraft-Ark/wiki/All-in-One) · [Modules](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Modules)

Use Docker with Compose v2, Python 3.10+ and **JDK 25** for the source build. Provide internet access to the pinned dependency publishers. An SSD and at least 8 GiB host RAM are starting recommendations; the ten-player default is not a tested capacity claim. Keep space for downloads, the extracted world, render data and private backups.

## Fresh source checkout

```sh
git clone --branch app-2026-12-29.1 https://github.com/Bladestar2105/Minecraft-Ark.git
cd Minecraft-Ark
# Set JAVA_HOME to JDK 25 if PATH uses another JDK.
python3 scripts/build_plugins.py
python3 scripts/setup.py
```

Do **not** create `.env`, `data`, `secrets` or `panel-state` before fresh setup. It refuses existing installations. The build creates all eight project JARs and their hash manifest. Setup installs six default modules, downloads the fixed [world-2026-11-06 snapshot](https://github.com/Bladestar2105/Minecraft-Ark/wiki/World-Download), installs pinned third-party dependencies and generates local `.env`/secrets. [Module selection](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Modules) can omit Wardrobe or Support; both require Accounts.

If you use a verified binary ZIP, skip the JDK/build step and follow [All-in-One](https://github.com/Bladestar2105/Minecraft-Ark/wiki/All-in-One). Setup never accepts the EULA or starts services.

With the dinosaur module, provide a player-reachable address during setup: `python3 scripts/setup.py --portal-url https://mc.example.org/`. Java downloads the generated model pack through `/resources/dinos.zip`; `localhost` is suitable only for local tests. This requires the default `admin` profile. Without that profile, host the generated `data/plugins/BetterModel/build.zip` yourself and update `resource-pack` in `data/server.properties`. Java and Bedrock require their respective resource packs. Check rendering and controls for all nine models on the devices you use.

## Review and start

Read the [Minecraft EULA](https://www.minecraft.net/en-us/eula), then set `EULA=TRUE` in the generated `.env` only after accepting it. Review `JAVA_PORT`, `BEDROCK_PORT`, trusted hosts, the Compose profile and Linux permissions using [Administration](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Administration).

```sh
docker compose config --quiet
docker compose build
docker compose up -d
docker compose logs -f minecraft
docker compose exec minecraft rcon-cli plugins
```

The generated configuration enables the admin/player applications through `COMPOSE_PROFILES=admin`. The shared login is `http://localhost:8090/`; personal and authorized administrative menus use the same interface. Old `/play/` links redirect to `/`. The initial local admin credentials are in `secrets/panel-login.txt`; read them privately. For game-only startup, leave `COMPOSE_PROFILES` empty.

The fresh stack uses Java `online-mode=true` and Floodgate for Bedrock; AuthMe/ArkAccessBridge are not installed by default. Existing offline/AuthMe servers need a separate identity migration. Never switch an active server's online/offline mode casually or copy private account links into a public package.

## Upgrading ArkAccessBridge

On existing servers that use ArkAccessBridge, pair **ArkAccessBridge 1.2.0** with [AuthMe 6.1.0 for Paper](https://github.com/AuthMe/AuthMeReloaded/releases/tag/6.1.0) (build 2795). Setup does not install AuthMe automatically.

1. Test the upgrade on an isolated copy first. Stop the server before replacing files and back up the previous JARs, accounts, identity mappings and configuration.
2. Replace both JARs together. Keep only one version of each plugin. Preserve PacketEvents 2.15.1 and private identity mappings. Keep AuthMe's `settings.enablePremium` disabled because ArkAccessBridge verifies premium logins.
3. Start the server and run `arkaccess status` in the console. Keep access closed until you see `ARKACCESS READY` and have tested the login methods you use. If a check fails, restore both previous JARs and their matching data together.

## Public HTTPS access

For a public address such as `https://mc.example.org`, let Caddy terminate HTTPS and proxy the entire hostname to the panel's private HTTP port 8090. Preserve the original `Host` and forward `X-Forwarded-Proto`. Players and administrators share the login and interface at `/`; personal API requests use `/api/player/*`, and port 8091 remains internal. If Caddy runs on another host, bind 8090 to a dedicated private interface and allow only the proxy through the firewall; the default loopback binding is reachable only locally.

Set these values in the respective **Compose service environment** and recreate the services; adding unreferenced values to `.env` alone is insufficient:

- `panel`: `PANEL_COOKIE_SECURE=1`, `PANEL_TRUSTED_HOSTS=mc.example.org`, `FORWARDED_ALLOW_IPS=192.0.2.10`.
- `players`: `PLAYER_COOKIE_SECURE=1`, `PLAYER_TRUST_PROXY=1`, `PLAYER_TRUSTED_HOSTS=mc.example.org`.

Replace the example hostname in both allowlists. The documentation-only IP `192.0.2.10` stands for the verified proxy peer seen by Gunicorn after any container networking; use that exact trusted address, never `*`. Gunicorn uses it to trust the forwarded HTTPS scheme. Secure-cookie settings activate only with the exact value `1`; `PANEL_COOKIE_SECURE` otherwise defaults to disabled. Once enabled, log in through HTTPS: plain LAN HTTP does not retain these login cookies. Set ArkAccounts' `portal-url` to `https://mc.example.org/` as well.

HTTPS proxying does not replace the existing game-port forwarding: keep Java TCP 25565 and Bedrock TCP/UDP 19132 for the current Geyser/NetherNet configuration. No PROXY protocol or Caddy Layer 4 change is needed. If you already operate private console DNS, retain TCP/UDP 53 for its intended clients only.

## Before inviting players

On Paper 26.3 build 278, Geyser 2.13.0-b1359 needs the Java 26.4.1 protocol. Setup installs [ViaVersion 5.13.2](https://github.com/ViaVersion/ViaVersion/releases/tag/5.13.2) to support it. Check both plugins in the server console with `version ViaVersion` and `geyser version`.

Check Multiverse-Core/-Inventories/-Portals, protection, quests, Geyser/Floodgate and selected project modules. Keep the server closed if inventory separation or protection is unavailable. Use a fresh non-OP test player to visit both worlds, recover separate inventories, build outside protected areas and try an atlas, dinosaur and quest.

Java uses TCP 25565 by default. Bedrock uses 19132; Compose publishes TCP and UDP. Forward only needed game ports. Administrative/private API ports stay internal or loopback. PS5/Switch need a suitable connection method; no public DNS service is supplied.

Set the generated `data/plugins/ArkAccounts/config.yml` `portal-url` to your externally reachable root URL `/`. Configure [your own signing provider](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Skin-Signing) only if Wardrobe is installed. Verify real account/device behavior on your installation; local fixtures do not establish Microsoft/Minecraft authorization or Bedrock acceptance.

The world is already built. Do not invoke build/reset functions or replace only `region/`; preserve the full dimension tree. First startup may download server files and take several minutes. See [Troubleshooting](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Troubleshooting), [Backups](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Administration#private-backups-and-updates) and [Security](https://github.com/Bladestar2105/Minecraft-Ark/wiki/Security).

A public/global Floodgate link alone does not unlock an existing unbound AuthMe account. Confirm the original Java password or premium ownership first. Verified local mutual linking is retained through the reviewed AuthMe/Floodgate integration; do not replace it with an unchecked global lookup.
