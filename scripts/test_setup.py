import contextlib
import hashlib
import importlib.util
import io
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

from init import initialize
from build_plugins import download


class SetupTests(unittest.TestCase):
    def test_dino_module_uses_a_stable_model_digest_at_the_public_pack_origin(self):
        from test_distribution import dino_models_fixture
        from urllib.parse import parse_qs, urlsplit
        urls = []
        for changed in (False, False, True):
            with self.subTest(changed=changed), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                (root / 'data/ark').mkdir(parents=True)
                (root / 'data/ark/level.dat').write_bytes(b'fixture')
                (root / 'data/plugins').mkdir()
                (root / 'data/plugins/ArkDinos-1.2.3.jar').write_bytes(b'fixture')
                (root / '.env.example').write_text('EULA=FALSE\n')
                dino_models_fixture(root)
                if changed:
                    path = root / 'dino-models/models/ark_trex/ark_trex.bbmodel'
                    model = json.loads(path.read_text()); model['fixtureVersion'] = 2
                    path.write_text(json.dumps(model))
                with contextlib.redirect_stdout(io.StringIO()):
                    initialize(root, portal_url='https://portal.example:8443/?welcome=1')
                properties = (root / 'data/server.properties').read_text()
                url = next(line.split('=', 1)[1] for line in properties.splitlines() if line.startswith('resource-pack='))
                urls.append(url)
                parsed = urlsplit(url)
                self.assertEqual((parsed.scheme, parsed.netloc, parsed.path), ('https', 'portal.example:8443', '/resources/dinos.zip'))
                query = parse_qs(parsed.query)
                self.assertEqual(set(query), {'v'})
                self.assertRegex(query['v'][0], r'^[0-9a-f]{64}$')
                self.assertIn('require-resource-pack=true\n', properties)
                self.assertNotIn('resource-pack-sha1=', properties, 'The pack is generated only on server startup')
        self.assertEqual(urls[0], urls[1], 'Identical public model inputs must reuse the same cache address')
        self.assertNotEqual(urls[0], urls[2], 'Changed model inputs must invalidate the cache address')

    def test_public_portal_url_is_initialized_once_and_invalid_url_fails_before_credentials(self):
        for url in ['https://portal.example/', 'http://localhost:8090/', 'https://[::1]:8443/']:
            with self.subTest(url=url), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                (root / 'data/ark').mkdir(parents=True)
                (root / 'data/ark/level.dat').write_bytes(b'fixture')
                (root / '.env.example').write_text('EULA=FALSE\n')
                with contextlib.redirect_stdout(io.StringIO()):
                    initialize(root, portal_url=url)
                config = (root / 'data/plugins/ArkAccounts/config.yml').read_text()
                self.assertIn('portal-url: ' + json.dumps(url), config)
                self.assertIn('portal-announcement-seconds: 300', config)
                self.assertIn('portal-spawn-display: true', config)
                self.assertEqual((root / 'data/plugins/ArkAccounts').stat().st_mode & 0o777, 0o755)
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / 'data/ark').mkdir(parents=True)
            (root / 'data/ark/level.dat').write_bytes(b'fixture')
            (root / '.env.example').write_text('EULA=FALSE\n')
            config = root / 'data/plugins/ArkAccounts/config.yml'
            config.parent.mkdir(parents=True)
            config.write_text('portal-url: https://existing.example/\n')
            with contextlib.redirect_stdout(io.StringIO()):
                initialize(root, portal_url='https://new.example/')
            self.assertEqual(config.read_text(), 'portal-url: https://existing.example/\n')
        for url in ['https://user@example.com/', 'https://bad_host/', 'https://example.com/#', 'https://example.com:0/']:
            with self.subTest(url=url), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                (root / 'data/ark').mkdir(parents=True)
                (root / 'data/ark/level.dat').write_bytes(b'fixture')
                with self.assertRaises(ValueError):
                    initialize(root, portal_url=url)
                self.assertFalse((root / 'secrets').exists())

    def test_fresh_credentials_are_private_and_never_overwritten(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "data/ark").mkdir(parents=True)
            (root / "data/ark/level.dat").write_bytes(b"fixture")
            (root / ".env.example").write_text("EULA=FALSE\n")
            output = io.StringIO()
            with contextlib.redirect_stdout(output):
                initialize(root)
            credentials = json.loads((root / "secrets/panel.json").read_text())
            password = (root / "secrets/panel-login.txt").read_text().split("Password: ")[1].strip()
            self.assertNotIn(password, output.getvalue())
            method, salt, digest = credentials["password_hash"].split("$")
            self.assertEqual(method, "scrypt:32768:8:1")
            actual = hashlib.scrypt(password.encode(), salt=salt.encode(), n=32768,
                                    r=8, p=1, maxmem=128 * 1024 * 1024, dklen=64).hex()
            self.assertEqual(actual, digest)
            if importlib.util.find_spec("werkzeug"):
                from werkzeug.security import check_password_hash
                self.assertTrue(check_password_hash(credentials["password_hash"], password))
            self.assertEqual((root / "secrets").stat().st_mode & 0o777, 0o700)
            self.assertEqual((root / "secrets/panel-login.txt").stat().st_mode & 0o777, 0o600)
            before = (root / "secrets/panel.json").read_bytes()
            with self.assertRaises(ValueError):
                initialize(root)
            self.assertEqual(before, (root / "secrets/panel.json").read_bytes())
            self.assertIn("online-mode=true", (root / "data/server.properties").read_text())
            settings = dict(line.split("=", 1) for line in (root / "data/server.properties").read_text().splitlines() if "=" in line)
            self.assertEqual(settings.get("view-distance"), "14")

    def test_portal_credentials_are_separate_and_upgrade_keeps_existing_secrets(self):
        from init import initialize_portal
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "data/ark").mkdir(parents=True)
            (root / "data/ark/level.dat").write_bytes(b"fixture")
            (root / "secrets").mkdir(mode=0o700)
            (root / "secrets/panel.json").write_text('{"existing":"admin"}')
            initialize_portal(root)
            private = root / "secrets"
            player = (private / "wardrobe-player-token").read_text().strip()
            admin = (private / "wardrobe-admin-token").read_text().strip()
            session = json.loads((private / "player.json").read_text())["session_secret"]
            self.assertGreaterEqual(len(player), 48)
            self.assertEqual(len({player, admin, session}), 3)
            before = {p.name: p.read_bytes() for p in private.iterdir()}
            initialize_portal(root)
            self.assertEqual(before, {p.name: p.read_bytes() for p in private.iterdir()})
            self.assertEqual((private / "panel.json").read_text(), '{"existing":"admin"}')
            (private / "wardrobe-admin-token").unlink()
            (private / "wardrobe-admin-token").symlink_to(private / "wardrobe-player-token")
            with self.assertRaises(ValueError):
                initialize_portal(root)

    def test_world_required_and_cached_artifact_tampering_rejected(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            with self.assertRaises(ValueError):
                initialize(root)
            self.assertFalse((root / "secrets").exists())
            (root / "library.jar").write_bytes(b"tampered")
            with self.assertRaises(ValueError):
                download({"name": "library.jar", "sha256": "0" * 64}, root)

    def test_reviewed_bridge_patch_publishes_and_reuses_only_verified_output(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            source = root / "upstream.jar"
            source.write_bytes(b"upstream fixture")
            result = b"patched fixture"
            item = {"name": "bridge.jar", "url": source.as_uri(),
                    "source_sha256": hashlib.sha256(source.read_bytes()).hexdigest(),
                    "sha256": hashlib.sha256(result).hexdigest(),
                    "patch": "geyser-model-engine-task-publication"}
            def transform(command, **kwargs):
                Path(command[-1]).write_bytes(result)
            with patch("build_plugins.subprocess.run", side_effect=transform):
                try:
                    target = download(item, root / "installed")
                except ValueError as error:
                    self.fail("Verified upstream and derived artifact should install: " + str(error))
            self.assertEqual(target.read_bytes(), result)
            with patch("build_plugins.subprocess.run", side_effect=AssertionError("cached patch must not run again")):
                self.assertEqual(download(item, target.parent).read_bytes(), result)
            self.assertEqual(sorted(path.name for path in target.parent.iterdir()), ["bridge.jar"])

    def test_reviewed_bridge_patch_rejects_unverified_source_or_output(self):
        for invalid in ("source", "output"):
            with self.subTest(invalid=invalid), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                source = root / "upstream.jar"
                source.write_bytes(b"upstream fixture")
                item = {"name": "bridge.jar", "url": source.as_uri(),
                        "source_sha256": "0" * 64 if invalid == "source" else hashlib.sha256(source.read_bytes()).hexdigest(),
                        "sha256": hashlib.sha256(b"expected patch").hexdigest(),
                        "patch": "geyser-model-engine-task-publication"}
                def transform(command, **kwargs):
                    Path(command[-1]).write_bytes(b"unverified patch")
                with patch("build_plugins.subprocess.run", side_effect=transform), self.assertRaises(ValueError):
                    download(item, root / "installed")
                self.assertFalse((root / "installed/bridge.jar").exists())

    def test_unknown_or_unpinned_artifact_patch_is_refused(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            for metadata in ({"patch": "unknown"}, {"patch": "geyser-model-engine-task-publication"}):
                with self.subTest(metadata=metadata), self.assertRaises(ValueError):
                    download({"name": "bridge.jar", "sha256": "0" * 64, **metadata}, root)
            self.assertEqual(list(root.iterdir()), [])

    def test_mission_patch_uses_pinned_transformer_and_verifies_bundled_output(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            source = root / "upstream.jar"
            source.write_bytes(b"upstream quest fixture")
            result = b"ordered native quests"
            item = {"name": "Quests-5.3.2.jar", "url": source.as_uri(),
                    "source_sha256": hashlib.sha256(source.read_bytes()).hexdigest(),
                    "sha256": hashlib.sha256(result).hexdigest(),
                    "patch": "quests-mission-availability",
                    "bundled_path": "runtime-dependencies/Quests-5.3.2.jar"}
            def transform(command, **kwargs):
                self.assertTrue(command[-3].endswith("config/quests/upstream-patches/QuestsMissionAvailabilityFix.java"))
                Path(command[-1]).write_bytes(result)
            with patch("build_plugins.subprocess.run", side_effect=transform):
                self.assertEqual(download(item, root / "built", root=root).read_bytes(), result)
            bundled = root / item["bundled_path"]
            bundled.parent.mkdir(); bundled.write_bytes(result)
            with patch("build_plugins.urlopen", side_effect=AssertionError("must use bundled quests")), \
                    patch("build_plugins.subprocess.run", side_effect=AssertionError("must not need Java")):
                self.assertEqual(download(item, root / "installed", root=root).read_bytes(), result)
                bundled.write_bytes(b"tampered")
                with self.assertRaisesRegex(ValueError, "Artifact checksum"):
                    download(item, root / "rejected", root=root)
            self.assertFalse((root / "rejected" / item["name"]).exists())

    def test_portal_upgrade_can_create_private_directory_but_requires_world(self):
        from init import initialize_portal
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            with self.assertRaises(ValueError):
                initialize_portal(root)
            self.assertFalse((root / "secrets").exists())
            (root / "data/ark").mkdir(parents=True)
            (root / "data/ark/level.dat").write_bytes(b"fixture")
            initialize_portal(root)
            self.assertEqual((root / "secrets").stat().st_mode & 0o777, 0o700)

    def test_portal_upgrade_rejects_public_directory_and_equivalent_role_tokens(self):
        from init import initialize_portal
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "data/ark").mkdir(parents=True)
            (root / "data/ark/level.dat").write_bytes(b"fixture")
            private = root / "secrets"
            private.mkdir(mode=0o700)
            private.chmod(0o755)
            with self.assertRaises(ValueError):
                initialize_portal(root)
            self.assertEqual(list(private.iterdir()), [])
            private.chmod(0o700)
            (private / "wardrobe-player-token").write_text("a" * 64 + "\n")
            (private / "wardrobe-admin-token").write_text("a" * 64)
            with self.assertRaises(ValueError):
                initialize_portal(root)

    def test_crossplay_plugins_match_the_build_and_include_protocol_translation(self):
        root = Path(__file__).resolve().parents[1]
        runtime = json.loads((root / "dependencies-runtime.json").read_text())
        build = json.loads((root / "dependencies-build.json").read_text())
        plugins = {item["url"]: item["sha256"] for item in runtime
                   if item["kind"] == "plugin" and "sha256" in item}
        for prefix in ("geyser-spigot-", "floodgate-spigot-", "bettermodel-"):
            pin, = [item for item in build if item["name"].startswith(prefix)]
            self.assertEqual(plugins[pin["url"]], pin["sha256"])
        # Geyser speaks Java 26.4.1 on a Paper 26.3 server.
        self.assertIn("viaversion", [item.get("project") for item in runtime if item["kind"] == "plugin"])

    def test_runtime_manifest_preserves_world_enabled_datapack_names(self):
        root = Path(__file__).resolve().parents[1]
        items = json.loads((root / "dependencies-runtime.json").read_text())
        packs = [item["name"] for item in items if item["kind"] == "datapack"]
        self.assertEqual(sorted(packs), ["Dungeons and Taverns v6.1.0.zip", "Geophilic v3.7.dp.zip"])
        self.assertEqual(len(items), len({item["name"] for item in items}))
        for item in items:
            self.assertTrue(item["url"].startswith("https://"))
            self.assertEqual(Path(item["name"]).name, item["name"])
            self.assertTrue("sha256" in item or "sha512" in item)


class FirstSetupTests(unittest.TestCase):
    def test_one_command_uses_verified_binaries_and_keeps_eula_unaccepted(self):
        from setup import setup
        from test_distribution import plugins_fixture, day_pack_fixture
        from test_world_setup import fixture
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            fixture(root)
            plugins_fixture(root)
            day_pack_fixture(root)
            (root / ".env.example").write_text("EULA=FALSE\n")
            (root / "dependencies-runtime.json").write_text("[]")
            (root / "config").mkdir()
            for name in ("geyser.yml", "floodgate.yml", "permissions.yml", "skinsrestorer.yml", "prism/prism.conf", "prism/storage.conf"):
                (root / "config" / name).parent.mkdir(parents=True, exist_ok=True)
                (root / "config" / name).write_text("fixture: true\n")
            output = io.StringIO()
            with contextlib.redirect_stdout(output):
                setup(root, ["accounts", "support"], portal_url="https://portal.example/")
            self.assertEqual((root / "data/ark/level.dat").read_bytes(), b"world")
            self.assertTrue((root / "data/plugins/ArkAccounts-1.0.2.jar").is_file())
            self.assertTrue((root / "data/plugins/ArkSupport-1.0.2.jar").is_file())
            self.assertFalse((root / "data/plugins/ArkWardrobe-1.0.0.jar").exists())
            self.assertTrue((root / "secrets/panel-login.txt").is_file())
            self.assertIn('portal-url: "https://portal.example/"', (root / 'data/plugins/ArkAccounts/config.yml').read_text())
            self.assertEqual((root / ".env").read_text(), "EULA=FALSE\n")
            self.assertFalse((root / "data/eula.txt").exists())
            self.assertIn("docker compose", output.getvalue())
            self.assertIn("EULA", output.getvalue())
            before = (root / "secrets/panel.json").read_bytes()
            with self.assertRaises(ValueError):
                setup(root, ["accounts", "support"])
            self.assertEqual((root / "secrets/panel.json").read_bytes(), before)

    def test_preflight_rejects_bad_binaries_or_existing_installation_before_world_download(self):
        from setup import setup
        from test_distribution import plugins_fixture
        from unittest.mock import patch
        for existing in (False, True):
            with self.subTest(existing=existing), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                entries = plugins_fixture(root)
                if existing:
                    (root / "data").mkdir()
                else:
                    (root / entries[0]["path"]).write_bytes(b"tampered")
                with patch("setup.install_world", side_effect=AssertionError("must preflight")):
                    with self.assertRaises(ValueError):
                        setup(root)
                self.assertFalse((root / "secrets").exists())
