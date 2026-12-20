import hashlib
import base64
import json
import os
from pathlib import Path
import shutil
import tempfile
import unittest
import uuid
from unittest.mock import patch
import zipfile

import install_plugins
import package


PLUGINS = {"dino": ("ArkDinos", "1.2.2"), "atlas": ("ArkAtlas", "1.0.2"),
           "panel": ("ArkPanelBridge", "1.0.0"), "accounts": ("ArkAccounts", "1.0.2"),
           "wardrobe": ("ArkWardrobe", "1.0.0"), "support": ("ArkSupport", "1.0.2"),
           "access": ("ArkAccessBridge", "1.1.1"), "jurassic": ("ArkJurassic", "0.1.0")}


def plugins_fixture(root):
    entries = []
    for module, (name, version) in PLUGINS.items():
        path = f"{module}-plugin/build/{name}-{version}.jar"
        target = root / path
        target.parent.mkdir(parents=True)
        target.write_bytes((module + " jar fixture").encode())
        entries.append({"module": module, "name": name, "version": version, "path": path,
                        "sha256": hashlib.sha256(target.read_bytes()).hexdigest()})
    (root / "own-plugins.json").write_text(json.dumps({"format": 1, "plugins": entries}))
    return entries


DAY_FILES = {
    "pack.mcmeta": '{"pack":{"min_format":[121,0],"max_format":[121,0],"description":"fixture"}}\n',
    "data/minecraft/tags/function/load.json": '{"values":["ark_long_days:load"]}\n',
    "data/ark_long_days/function/load.mcfunction": 'function ark_long_days:tick\n',
    "data/ark_long_days/function/tick.mcfunction": 'schedule function ark_long_days:tick 1t replace\n',
    "data/ark_long_days/function/day.mcfunction": 'time of minecraft:overworld rate 0.33333334\n',
    "data/ark_long_days/function/night.mcfunction": 'time of minecraft:overworld rate 1\n',
}


def day_pack_fixture(root):
    for name, content in DAY_FILES.items():
        path = root / "world-design/long_days" / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content)


def install_fixture(root):
    entries = plugins_fixture(root)
    day_pack_fixture(root)
    (root / "data/ark").mkdir(parents=True)
    (root / "data/ark/level.dat").write_bytes(b"world")
    (root / "config").mkdir()
    for name in ("geyser.yml", "floodgate.yml", "skinsrestorer.yml", "permissions.yml"):
        (root / "config" / name).write_text("fixture: true\n")
    (root / "config/floodgate.yml").write_text('metrics:\n  enabled: true\n  uuid: ${metrics.uuid}\n')
    (root / "config/prism").mkdir()
    (root / "config/prism/prism.conf").write_text('actions { item-remove = true }\n')
    (root / "config/prism/storage.conf").write_text('primary-storage-type = SQLITE\n')
    (root / "dependencies-runtime.json").write_text(json.dumps([
        {"kind": "plugin", "project": "skinsrestorer", "name": "SkinsRestorer.jar", "url": "https://example.org/skins.jar", "sha256": "0" * 64},
        {"kind": "plugin", "project": "geyser", "name": "Geyser.jar", "url": "https://example.org/geyser.jar", "sha256": "0" * 64}]))
    return entries


def package_fixture(root):
    entries = plugins_fixture(root)
    (root / "README.md").write_text("Public fixture\n")
    (root / ".env.example").write_text("EULA=FALSE\n")
    (root / "check.mjs").write_text("export {};\n")
    allowlist = [".env.example", "README.md", "check.mjs", "distribution-files.json"]
    (root / "distribution-files.json").write_text(json.dumps(allowlist))
    return entries


def dino_models_fixture(root):
    source = next(parent / 'dino-items/egg-assets.json' for parent in Path(__file__).resolve().parents
                  if (parent / 'dino-items/egg-assets.json').is_file())
    (root / 'dino-items').mkdir()
    (root / 'dino-items/egg-assets.json').write_bytes(source.read_bytes())
    species = ('trex', 'triceratops', 'stegosaurus', 'brachiosaurus', 'velociraptor', 'pteranodon', 'dilophosaurus', 'mosasaurus', 'gallimimus')
    models = [('dino-models', 'ark_' + name) for name in species]
    models += [('dino-items', 'ark_egg_' + name) for name in species if name != 'mosasaurus']
    for directory, model in models:
        folder = root / directory / 'models' / model
        folder.mkdir(parents=True)
        texture = b'\x89PNG\r\n\x1a\nfixture'
        (folder / (model + '.bbmodel')).write_text(json.dumps({'textures': [{'source': 'data:image/png;base64,' + base64.b64encode(texture).decode()}]}))
        for suffix in ('.geo.json', '.animation.json'):
            (folder / (model + suffix)).write_text('{"fixture":true}\n')
        (folder / 'config.json').write_text('{"fixture":true}\n')


def atlas_fixture(root):
    source = install_plugins.JURASSIC_ATLAS
    shutil.copytree(install_plugins.ROOT / source, root / source)
    return root / "data/plugins/ArkAtlas"


class InstallerTests(unittest.TestCase):
    def test_island_atlas_preserves_main_id_and_custom_worlds(self):
        legacy = "# Map data\nmap-id: 17"
        custom = "map-id: 17\nworlds:\n  jurassic_archipelago:\n    enabled: false\n"
        for original in (None, legacy, custom):
            with self.subTest(original=original), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                install_fixture(root)
                atlas = atlas_fixture(root)
                atlas.mkdir(parents=True)
                config = atlas / "config.yml"
                if original:
                    config.write_text(original)
                (atlas / "terrain.png").write_bytes(b"main world")
                with patch.object(install_plugins, "download"):
                    install_plugins.install(root, ["atlas", "jurassic"])
                self.assertEqual((atlas / "terrain.png").read_bytes(), b"main world")
                for name in install_plugins.ATLAS_FILES:
                    self.assertEqual((atlas / "jurassic_archipelago" / name).read_bytes(),
                                     (root / install_plugins.JURASSIC_ATLAS / name).read_bytes())
                if original == custom:
                    self.assertEqual(config.read_text(), custom)
                else:
                    self.assertTrue(config.read_text().startswith(original or "map-id: -1\n"))
                    self.assertIn("\nworlds:\n  jurassic_archipelago:\n    map-id: -1\n", config.read_text())

    def test_atlas_preflight_rejects_collisions_links_and_corrupt_terrain(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(install_plugins, "download") as download:
            root = Path(tmp)
            install_fixture(root)
            atlas = atlas_fixture(root)
            sites = atlas / "jurassic_archipelago/sites.yml"
            sites.parent.mkdir(parents=True)
            sites.write_text("custom")
            with self.assertRaisesRegex(ValueError, "Existing installation"):
                install_plugins.install(root, ["jurassic", "atlas"])
            self.assertEqual(sites.read_text(), "custom")
            sites.unlink()
            (atlas / "config.yml").symlink_to(sites)
            with self.assertRaisesRegex(ValueError, "Symlink"):
                install_plugins.install(root, ["jurassic", "atlas"])
            (atlas / "config.yml").unlink()
            (root / install_plugins.JURASSIC_TERRAIN).write_bytes(b"changed")
            with self.assertRaisesRegex(ValueError, "image checksum"):
                install_plugins.install(root, ["jurassic", "atlas"])
            download.assert_not_called()

    def test_jurassic_module_is_explicit_and_does_not_replace_world_release(self):
        self.assertEqual(install_plugins.PLUGINS.get("jurassic"), ("ArkJurassic", "0.1.0"))
        self.assertNotIn("jurassic", install_plugins.DEFAULT_MODULES)

    def test_jurassic_map_is_opt_in_and_preserves_existing_maps(self):
        source = Path("config/bluemap/jurassic_archipelago.conf")
        for module in ("jurassic", "accounts"):
            with self.subTest(module=module), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                install_fixture(root)
                (root / source).parent.mkdir()
                (root / source).write_bytes((install_plugins.ROOT / source).read_bytes())
                maps = root / "data/plugins/BlueMap/maps"
                maps.mkdir(parents=True)
                (maps / "ark.conf").write_text("operator settings")
                with patch.object(install_plugins, "download"):
                    install_plugins.install(root, [module])
                self.assertEqual((maps / "ark.conf").read_text(), "operator settings")
                target = maps / source.name
                self.assertEqual(target.exists(), module == "jurassic")
                if target.exists():
                    config = json.loads(target.read_text())
                    self.assertEqual(config["world"], "ark")
                    self.assertEqual(config["dimension"], "minecraft:jurassic_archipelago")
                    self.assertEqual(config["start-pos"], {"x": 8200, "z": 4927})

    def test_jurassic_map_leaves_first_run_defaults_and_refuses_overwrites(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            install_fixture(root)
            maps = root / "data/plugins/BlueMap/maps"
            target = maps / "jurassic_archipelago.conf"
            maps.mkdir(parents=True)
            target.write_text("custom map")
            with patch.object(install_plugins, "download") as download:
                with self.assertRaisesRegex(ValueError, "Existing installation"):
                    install_plugins.install(root, ["jurassic"])
                download.assert_not_called()
                self.assertEqual(target.read_text(), "custom map")
                target.unlink()
                maps.rmdir()
                with patch("builtins.print") as output:
                    install_plugins.install(root, ["jurassic"])
                self.assertFalse(maps.exists())
                self.assertIn("bluemap reload light", str(output.call_args_list))

    def test_support_release_pin_matches_current_notification_module(self):
        self.assertEqual(install_plugins.PLUGINS["support"], ("ArkSupport", "1.0.2"))

    def test_day_cycle_pack_installs_bundled_functions_and_preserves_world(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            install_fixture(root)
            with patch.object(install_plugins, "download"):
                install_plugins.install(root, ["accounts"])
            target = root / "data/ark/datapacks/ark_long_days"
            self.assertTrue(target.is_dir(), "Fresh installs need the reviewed 30-minute day pack")
            self.assertEqual({p.relative_to(target).as_posix(): p.read_text()
                              for p in target.rglob("*") if p.is_file()}, DAY_FILES)
            self.assertEqual((root / "data/ark/level.dat").read_bytes(), b"world")

    def test_day_pack_preflight_rejects_missing_sources_and_occupied_or_linked_targets(self):
        for change in ("missing", "source-link", "target-link", "existing"):
            with self.subTest(change=change), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                install_fixture(root)
                source = root / "world-design/long_days/pack.mcmeta"
                target = root / "data/ark/datapacks/ark_long_days"
                if change == "missing":
                    source.unlink()
                elif change == "source-link":
                    source.unlink(); source.symlink_to(root / "README.md")
                else:
                    target.parent.mkdir(parents=True)
                    if change == "target-link":
                        target.symlink_to(root / "world-design/long_days", target_is_directory=True)
                    else:
                        target.mkdir(); (target / "operator.mcfunction").write_text("operator settings\n")
                with patch.object(install_plugins, "download") as download:
                    with self.assertRaises(ValueError):
                        install_plugins.install(root, ["accounts"])
                    download.assert_not_called()
                self.assertFalse((root / "data/plugins").exists())
                self.assertEqual((root / "data/ark/level.dat").read_bytes(), b"world")

    def test_audit_configs_install_and_existing_settings_refuse_before_download(self):
        for existing in (None, 'prism.conf', 'storage.conf'):
            with self.subTest(existing=existing), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                install_fixture(root)
                folder = root / 'data/plugins/prism'
                if existing:
                    folder.mkdir(parents=True)
                    (folder / existing).write_text('operator audit settings\n')
                with patch.object(install_plugins, 'download') as download:
                    if existing:
                        with self.assertRaisesRegex(ValueError, 'Existing installation'):
                            install_plugins.install(root, ['accounts'])
                        download.assert_not_called()
                        self.assertEqual((folder / existing).read_text(), 'operator audit settings\n')
                    else:
                        install_plugins.install(root, ['accounts'])
                        for name in ('prism.conf', 'storage.conf'):
                            self.assertEqual((folder / name).read_bytes(), (root / 'config/prism' / name).read_bytes())

    def test_species_egg_pack_and_mappings_preserve_existing_model_pack_and_cache(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            install_fixture(root)
            dino_models_fixture(root)
            geyser = root / 'data/plugins/Geyser-Spigot'
            preserved = [geyser / 'packs/other.mcpack', geyser / 'custom_mappings/operator.json',
                         geyser / 'extensions/geysermodelengineextension/generated_pack.zip',
                         root / 'data/plugins/BetterModel/.cache/model.json']
            for path in preserved:
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_bytes(b'operator model cache')
            with patch.object(install_plugins, 'download'):
                install_plugins.install(root, ['dino'])
            pack = geyser / 'packs/ark-dino-eggs.mcpack'
            self.assertTrue(pack.is_file(), 'Dino installation must include the Bedrock egg graphics')
            with zipfile.ZipFile(pack) as archive:
                atlas = json.loads(archive.read('textures/item_texture.json'))['texture_data']
                self.assertEqual(len(atlas), 9)
                self.assertEqual(len({archive.read(value['textures'] + '.png') for value in atlas.values()}), 9)
            mappings = json.loads((geyser / 'custom_mappings/ark-dino-eggs.json').read_text())
            self.assertEqual(len(mappings['items']['minecraft:sniffer_egg']), 9)
            self.assertTrue(all(path.read_bytes() == b'operator model cache' for path in preserved))

    def test_model_dependencies_and_required_bedrock_pack_follow_module_selection(self):
        for modules in (['accounts'], ['dino']):
            with self.subTest(modules=modules), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                install_fixture(root)
                dino_models_fixture(root)
                (root / 'config/geyser.yml').write_text('gameplay:\n  force-resource-packs: false\n')
                (root / 'dependencies-runtime.json').write_text(json.dumps([
                    {'kind': 'plugin', 'project': 'bettermodel', 'name': 'BetterModel.jar'},
                    {'kind': 'geyser-extension', 'project': 'geyser-model-engine-extension', 'name': 'Bridge.jar'},
                    {'kind': 'plugin', 'project': 'packetevents', 'name': 'PacketEvents.jar'}]))
                fetched = []
                def download(item, folder, **kwargs):
                    fetched.append((item['name'], folder.relative_to(root.resolve()).as_posix()))
                with patch.object(install_plugins, 'download', side_effect=download):
                    install_plugins.install(root, modules)
                if 'dino' in modules:
                    self.assertEqual(fetched, [('BetterModel.jar', 'data/plugins'), ('Bridge.jar', 'data/plugins/Geyser-Spigot/extensions'), ('PacketEvents.jar', 'data/plugins')])
                    self.assertIn('force-resource-packs: true', (root / 'data/plugins/Geyser-Spigot/config.yml').read_text())
                else:
                    self.assertEqual(fetched, [])
                    self.assertFalse((root / 'data/plugins/BetterModel').exists())
                    self.assertIn('force-resource-packs: false', (root / 'data/plugins/Geyser-Spigot/config.yml').read_text())

    def test_missing_invalid_or_existing_model_rejects_before_installation_changes(self):
        for change in ('missing', 'texture', 'existing', 'egg_missing', 'egg_texture', 'egg_existing'):
            with self.subTest(change=change), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                install_fixture(root)
                dino_models_fixture(root)
                model = 'ark_egg_pteranodon' if change.startswith('egg_') else 'ark_pteranodon'
                source = root / ('dino-items' if change.startswith('egg_') else 'dino-models') / 'models' / model
                if change.endswith('missing'):
                    (source / 'config.json').unlink()
                elif change.endswith('texture'):
                    (source / (model + '.bbmodel')).write_text('{"textures":[{"source":"data:image/png;base64,YmFk"}]}')
                else:
                    target = root / 'data/plugins/BetterModel/models' / (model + '.bbmodel')
                    target.parent.mkdir(parents=True)
                    target.write_text('existing operator model')
                with patch.object(install_plugins, 'download', side_effect=AssertionError('must preflight models')):
                    with self.assertRaises((ValueError, FileNotFoundError)):
                        install_plugins.install(root, ['dino'])
                self.assertFalse(list((root / 'data/plugins').glob('*.jar')) if (root / 'data/plugins').exists() else [])
                self.assertFalse((root / 'data/plugins/Geyser-Spigot/config.yml').exists())
                if change.endswith('existing'):
                    self.assertEqual(target.read_text(), 'existing operator model')

    def test_dino_selection_installs_nine_animals_and_eight_placed_egg_models(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            install_fixture(root)
            dino_models_fixture(root)
            with patch.object(install_plugins, 'download'):
                install_plugins.install(root, ['dino'])
            java = root / 'data/plugins/BetterModel/models'
            bedrock = root / 'data/plugins/Geyser-Spigot/extensions/geysermodelengineextension/input'
            self.assertEqual(len(list(java.glob('ark_*.bbmodel'))), 17)
            self.assertEqual(len(list(bedrock.glob('ark_*'))), 17)
            self.assertEqual(len(list(java.glob('ark_egg_*.bbmodel'))), 8)
            self.assertFalse((java / 'ark_egg_mosasaurus.bbmodel').exists())
            for folder in bedrock.iterdir():
                self.assertEqual(sorted(p.name for p in folder.iterdir()),
                                 [folder.name + '.animation.json', folder.name + '.geo.json', folder.name + '.png', 'config.json'])
                self.assertEqual((folder / (folder.name + '.png')).read_bytes(), b'\x89PNG\r\n\x1a\nfixture')

    def test_local_linking_extension_installs_in_floodgate_directory(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            install_fixture(root)
            provider = root / "publisher-provider.jar"
            provider.write_bytes(b"verified sqlite provider fixture")
            (root / "dependencies-runtime.json").write_text(json.dumps([{
                "kind": "floodgate-extension", "project": "floodgatedb",
                "name": "floodgate-sqlite-database.jar", "url": provider.as_uri(),
                "sha256": hashlib.sha256(provider.read_bytes()).hexdigest()}]))
            try:
                install_plugins.install(root, ["accounts"])
            except ValueError as error:
                self.fail("Local linking installation was rejected: " + str(error))
            floodgate = root / "data/plugins/floodgate"
            self.assertEqual((floodgate / "floodgate-sqlite-database.jar").read_bytes(), provider.read_bytes())
            self.assertFalse((root / "data/plugins/floodgate-sqlite-database.jar").exists())
            config = (floodgate / "config.yml").read_text()
            metrics_uuid = config.split('uuid: ')[1].strip()
            self.assertNotEqual(metrics_uuid, '${metrics.uuid}')
            self.assertEqual(str(uuid.UUID(metrics_uuid)), metrics_uuid)
            self.assertEqual(config.replace(metrics_uuid, '${metrics.uuid}'), (root / "config/floodgate.yml").read_text())
            self.assertEqual(sorted(p.name for p in floodgate.iterdir()), ["config.yml", "floodgate-sqlite-database.jar"])

    def test_accounts_and_support_install_without_skin_dependency_or_access(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            install_fixture(root)
            fetched = []
            def download(item, folder, **kwargs):
                fetched.append(item["name"])
                folder.mkdir(parents=True, exist_ok=True)
                (folder / item["name"]).write_bytes(b"dependency")
            with patch.object(install_plugins, "download", side_effect=download):
                install_plugins.install(root, ["accounts", "support"])
            self.assertEqual(fetched, ["Geyser.jar"])
            self.assertEqual(sorted(p.name for p in (root / "data/plugins").glob("*.jar")),
                             ["ArkAccounts-1.0.2.jar", "ArkSupport-1.0.2.jar", "Geyser.jar"])
            self.assertFalse((root / "data/plugins/SkinsRestorer").exists())

    def test_defaults_include_six_modules_and_optional_modules_require_accounts(self):
        self.assertEqual(install_plugins.selected_modules(None), ["dino", "atlas", "panel", "accounts", "wardrobe", "support"])
        for modules in (["support"], ["wardrobe"], ["unknown"], ["accounts", "accounts"]):
            with self.subTest(modules=modules), self.assertRaises(ValueError):
                install_plugins.selected_modules(modules)

    def test_all_selected_hashes_checked_before_world_changes_or_download(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            entries = install_fixture(root)
            support = next(item for item in entries if item["module"] == "support")
            (root / support["path"]).write_bytes(b"tampered")
            with patch.object(install_plugins, "download", side_effect=AssertionError("must preflight")):
                with self.assertRaises(ValueError):
                    install_plugins.install(root, ["accounts", "support"])
            self.assertEqual(list((root / "data").iterdir()), [root / "data/ark"])

    def test_native_jar_paths_symlinks_and_existing_configs_are_rejected(self):
        for change in ("symlink", "escape", "config", "floodgate-config", "data-link"):
            with self.subTest(change=change), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                entries = install_fixture(root)
                accounts = next(item for item in entries if item["module"] == "accounts")
                if change == "symlink":
                    path = root / accounts["path"]
                    path.unlink()
                    path.symlink_to(root / entries[0]["path"])
                elif change == "escape":
                    accounts["path"] = "../private.jar"
                    (root / "own-plugins.json").write_text(json.dumps({"format": 1, "plugins": entries}))
                elif change == "config":
                    path = root / "data/plugins/Geyser-Spigot/config.yml"
                    path.parent.mkdir(parents=True)
                    path.write_text("operator: settings")
                elif change == "floodgate-config":
                    path = root / "data/plugins/floodgate/config.yml"
                    path.parent.mkdir(parents=True)
                    path.write_text("operator: settings")
                    (path.parent / "linked-players.db").write_bytes(b"private links")
                else:
                    (root / "data/plugins").symlink_to(root / "config", target_is_directory=True)
                with patch.object(install_plugins, "download", side_effect=AssertionError("must preflight")):
                    with self.assertRaises(ValueError):
                        install_plugins.install(root, ["accounts"])
                if change == "floodgate-config":
                    self.assertEqual(path.read_text(), "operator: settings")
                    self.assertEqual((path.parent / "linked-players.db").read_bytes(), b"private links")


class DistributionTests(unittest.TestCase):
    def test_atlas_zip_is_reproducible_and_only_the_reviewed_image_is_allowed(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            package_fixture(root)
            atlas_fixture(root)
            listed = root / "distribution-files.json"
            names = json.loads(listed.read_text())
            for name in ("atlas-plugin/README.md", "WORLD-LICENSE.md"):
                (root / name).parent.mkdir(exist_ok=True)
                (root / name).write_text("fixture")
                names.append(name)
            names.extend(f"{install_plugins.JURASSIC_ATLAS}/{name}" for name in install_plugins.ATLAS_FILES)
            listed.write_text(json.dumps(sorted(names)))
            first = package.package(root, "first") / "Jurassic-Atlas-first.zip"
            second = package.package(root, "second") / "Jurassic-Atlas-second.zip"
            self.assertEqual(first.read_bytes(), second.read_bytes())
            with zipfile.ZipFile(first) as archive:
                self.assertEqual(set(archive.namelist()), {"README.md", "WORLD-LICENSE.md",
                                 "jurassic_archipelago/terrain.png", "jurassic_archipelago/sites.yml",
                                 "jurassic_archipelago/terrain-report.json"})
                self.assertEqual(archive.read("jurassic_archipelago/terrain.png"),
                                 (root / install_plugins.JURASSIC_TERRAIN).read_bytes())
            names.remove("WORLD-LICENSE.md")
            listed.write_text(json.dumps(sorted(names)))
            with self.assertRaisesRegex(ValueError, "Incomplete Jurassic"):
                package.package(root, "partial")
            (root / "other.png").write_text("unapproved")
            listed.write_text(json.dumps(sorted(names + ["other.png"])))
            with self.assertRaisesRegex(ValueError, "non-source"):
                package.source_files(root)
            (root / install_plugins.JURASSIC_TERRAIN).write_bytes(b"changed")
            with self.assertRaisesRegex(ValueError, "image checksum"):
                package.source_files(root)

    def test_packaging_allows_only_the_bundled_day_pack_data_scope(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            package_fixture(root)
            day_pack_fixture(root)
            names = sorted(json.loads((root / "distribution-files.json").read_text())
                           + ["world-design/long_days/" + name for name in DAY_FILES])
            (root / "distribution-files.json").write_text(json.dumps(names))
            self.assertEqual(package.source_files(root), names)
            for name in ("data/ark/pack.mcmeta", "world-design/other/data/tick.mcfunction",
                         "world-design/long_days/data/secrets/private.mcfunction"):
                path = root / name
                path.parent.mkdir(parents=True, exist_ok=True); path.write_text("private\n")
                (root / "distribution-files.json").write_text(json.dumps(sorted(names + [name])))
                with self.assertRaisesRegex(ValueError, "Private or non-source"):
                    package.source_files(root)

    def test_binary_dino_setup_uses_verified_bundled_bridge_without_host_java(self):
        from build_plugins import download
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            package_fixture(root)
            day_pack_fixture(root)
            derived = root / ".deps/bridge.jar"
            derived.parent.mkdir()
            derived.write_bytes(b"verified derived bridge fixture")
            item = {"kind": "plugin", "project": "geyser-model-engine", "name": "GeyserModelEngine-1.0.10.jar",
                    "url": "https://example.org/upstream.jar", "source_sha256": "0" * 64,
                    "sha256": hashlib.sha256(derived.read_bytes()).hexdigest(),
                    "patch": "geyser-model-engine-task-publication",
                    "bundled_path": "runtime-dependencies/GeyserModelEngine-1.0.10.jar"}
            (root / "dependencies-runtime.json").write_text(json.dumps([item]))
            names = sorted(json.loads((root / "distribution-files.json").read_text()) + ["dependencies-runtime.json"]
                           + ["world-design/long_days/" + name for name in DAY_FILES])
            (root / "distribution-files.json").write_text(json.dumps(names))
            with patch("package.download", return_value=derived, create=True):
                output = package.package(root, "bundled-bridge")
            with zipfile.ZipFile(next(output.glob("*.zip"))) as bundle:
                self.assertIn(item["bundled_path"], bundle.namelist())
                self.assertEqual(bundle.read(item["bundled_path"]), derived.read_bytes())
                extracted = root / "extracted"
                bundle.extractall(extracted)
            (extracted / "data/ark").mkdir(parents=True)
            (extracted / "data/ark/level.dat").write_bytes(b"world")
            (extracted / "config").mkdir()
            for name in ("geyser.yml", "floodgate.yml", "permissions.yml", "prism/prism.conf", "prism/storage.conf"):
                (extracted / "config" / name).parent.mkdir(parents=True, exist_ok=True)
                (extracted / "config" / name).write_text("fixture: true\n")
            dino_models_fixture(extracted)
            (extracted / "dependencies-runtime.json").write_text(json.dumps([item]))
            with patch.dict(os.environ, {"PATH": ""}, clear=True), \
                    patch("build_plugins.urlopen", side_effect=AssertionError("bundled install must not download")):
                install_plugins.install(extracted, modules=["dino"])
                self.assertEqual((extracted / "data/plugins" / item["name"]).read_bytes(), derived.read_bytes())
                (extracted / item["bundled_path"]).write_bytes(b"tampered")
                with self.assertRaises(ValueError):
                    download(item, extracted / "rejected", root=extracted)
                self.assertFalse((extracted / "rejected" / item["name"]).exists())
            self.assertEqual(len(list(output.glob("*.jar"))), len(PLUGINS))
            derived.write_bytes(b"tampered before packaging")
            with patch("package.download", return_value=derived), self.assertRaisesRegex(ValueError, "Bundled dependency checksum"):
                package.package(root, "rejected-bridge")
            self.assertFalse((root / "dist/rejected-bridge").exists())

    def test_bundled_geyserutils_installs_in_extensions_without_host_java_or_network(self):
        from build_plugins import download
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            install_fixture(root)
            dino_models_fixture(root)
            content = b"verified GeyserUtils property validation fixture"
            item = {"kind": "geyser-extension", "project": "geyser-utils-geyser",
                    "name": "geyserutils-geyser-1.0-SNAPSHOT.jar",
                    "url": "https://example.org/geyserutils.jar", "source_sha256": "0" * 64,
                    "sha256": hashlib.sha256(content).hexdigest(),
                    "patch": "geyser-utils-entity-property-validation",
                    "bundled_path": "runtime-dependencies/geyserutils-geyser-1.0-SNAPSHOT.jar"}
            bundled = root / item["bundled_path"]
            bundled.parent.mkdir()
            bundled.write_bytes(content)
            (root / "dependencies-runtime.json").write_text(json.dumps([item]))
            with patch.dict(os.environ, {"PATH": ""}, clear=True), \
                    patch("build_plugins.urlopen", side_effect=AssertionError("must use bundled JAR")):
                install_plugins.install(root, modules=["dino"])
                target = root / "data/plugins/Geyser-Spigot/extensions" / item["name"]
                self.assertEqual(target.read_bytes(), content)
                self.assertFalse((root / "data/plugins" / item["name"]).exists())
                bundled.write_bytes(b"tampered")
                with self.assertRaisesRegex(ValueError, "Artifact checksum mismatch"):
                    download(item, root / "rejected", root=root)
                self.assertFalse((root / "rejected" / item["name"]).exists())

    def test_project_bundle_contains_dinosaur_and_island_sources_and_checks(self):
        root = Path(__file__).resolve().parents[1]
        names = set(package.source_files(root))
        self.assertIn("config/bluemap/jurassic_archipelago.conf", names)
        for name in install_plugins.ATLAS_FILES:
            self.assertIn(f"{install_plugins.JURASSIC_ATLAS}/{name}", names)
        required = {str(path.relative_to(root))
                    for pattern in ('dino-plugin/src/**/*.java', 'dino-plugin/src/**/*.yml',
                                    'dino-plugin/src/**/*.properties', 'dino-plugin/*-test.py',
                                    'dino-plugin/*-test.mjs', 'dino-plugin/*-checks.mjs',
                                    'world-design/*fence*.py', 'dino-models/verify_*.py',
                                    'jurassic-plugin/src/**/*.java', 'jurassic-plugin/src/**/*.yml',
                                    'world-design/jurassic/*.py', 'world-design/jurassic/*.json',
                                    'world-design/jurassic-gate/gate-model.json',
                                    'world-design/jurassic-gate/glyphs.json',
                                    'world-design/jurassic-gate/sign_maps.py')
                    for path in root.glob(pattern)}
        self.assertFalse(required - names, f'Missing runnable sources: {sorted(required - names)}')

    def test_bundle_keeps_both_pinned_dependencies_and_refuses_cross_patch_path(self):
        from build_plugins import PATCHES, download
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            package_fixture(root)
            items = []
            sources = {}
            for index, (patch_name, (_, bundled_path)) in enumerate(PATCHES.items()):
                source = root / (str(index) + ".jar")
                source.write_bytes(patch_name.encode())
                item = {"name": Path(bundled_path).name, "url": "https://example.org/upstream.jar",
                        "source_sha256": "0" * 64, "sha256": hashlib.sha256(source.read_bytes()).hexdigest(),
                        "patch": patch_name, "bundled_path": bundled_path}
                items.append(item); sources[item["name"]] = source
            (root / "dependencies-runtime.json").write_text(json.dumps(items))
            names = json.loads((root / "distribution-files.json").read_text()) + ["dependencies-runtime.json"]
            (root / "distribution-files.json").write_text(json.dumps(sorted(names)))
            with patch("package.download", side_effect=lambda item, *args, **kwargs: sources[item["name"]]):
                output = package.package(root, "both-patches")
            with zipfile.ZipFile(next(output.glob("*.zip"))) as bundle:
                for item in items:
                    self.assertEqual(bundle.read(item["bundled_path"]), sources[item["name"]].read_bytes())
            invalid = {**items[1], "bundled_path": items[0]["bundled_path"]}
            with self.assertRaisesRegex(ValueError, "Unexpected bundled dependency path"):
                download(invalid, root / "rejected", root=root)

    def test_editable_dinosaur_models_are_allowed_as_text_sources(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            package_fixture(root)
            name = 'dino-models/models/ark_trex/ark_trex.bbmodel'
            model = root / name
            model.parent.mkdir(parents=True)
            model.write_text('{"textures":[{"source":"data:image/png;base64,cHVibGlj"}]}\n')
            names = json.loads((root / 'distribution-files.json').read_text()) + [name]
            (root / 'distribution-files.json').write_text(json.dumps(sorted(names)))
            with zipfile.ZipFile(next(package.package(root, 'models').glob('*.zip'))) as bundle:
                self.assertEqual(bundle.read(name), model.read_bytes())

    def test_reviewed_upstream_patch_is_text_and_keeps_binary_and_private_path_guards(self):
        name = "dino-plugin/upstream-patches/geyser-model-engine-task-publication.patch"
        source = next(parent / name for parent in Path(__file__).resolve().parents if (parent / name).is_file())
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            package_fixture(root)
            target = root / name
            target.parent.mkdir(parents=True)
            target.write_bytes(source.read_bytes())
            names = sorted(json.loads((root / "distribution-files.json").read_text()) + [name])
            (root / "distribution-files.json").write_text(json.dumps(names))
            with zipfile.ZipFile(next(package.package(root, "patch-source").glob("*.zip"))) as bundle:
                self.assertEqual(bundle.read(name), source.read_bytes())
            for content in (b"diff with NUL\x00", b"invalid UTF8\xff"):
                target.write_bytes(content)
                with self.assertRaisesRegex(ValueError, "binary file"):
                    package.package(root, "refused")
                self.assertFalse((root / "dist/refused").exists())
            (root / "data").mkdir()
            (root / "data/bridge.patch").write_text("private patch content")
            for rejected in ("data/bridge.patch", "../bridge.patch"):
                (root / "distribution-files.json").write_text(json.dumps(sorted(["distribution-files.json", rejected])))
                reason = "Private or non-source allowlist path" if rejected.startswith("data/") else "Unsafe path"
                with self.assertRaisesRegex(ValueError, reason):
                    package.package(root, "refused")
                self.assertFalse((root / "dist/refused").exists())

    def test_audit_hocon_configs_package_as_text_with_private_and_binary_guards(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            package_fixture(root)
            name = 'config/prism/storage.conf'
            target = root / name
            target.parent.mkdir(parents=True)
            target.write_text('primary-storage-type = SQLITE\n')
            names = sorted(json.loads((root / 'distribution-files.json').read_text()) + [name])
            (root / 'distribution-files.json').write_text(json.dumps(names))
            with zipfile.ZipFile(next(package.package(root, 'audit-config').glob('*.zip'))) as bundle:
                self.assertEqual(bundle.read(name), target.read_bytes())
            for content in (b'config\x00', b'config\xff'):
                target.write_bytes(content)
                with self.assertRaisesRegex(ValueError, 'binary file'):
                    package.package(root, 'refused')
            (root / 'secrets').mkdir()
            (root / 'secrets/audit.conf').write_text('private audit data')
            (root / 'distribution-files.json').write_text(json.dumps(['distribution-files.json', 'secrets/audit.conf']))
            with self.assertRaisesRegex(ValueError, 'Private or non-source allowlist path'):
                package.package(root, 'refused')

    def test_bundle_is_reproducible_contains_allowlisted_sources_and_seven_verified_jars(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            entries = package_fixture(root)
            (root / ".env").write_text("SECRET=private")
            (root / "unlisted.txt").write_text("private")
            first = package.package(root, "test-1")
            second = package.package(root, "test-2")
            archives = [next(path.glob("*.zip")) for path in (first, second)]
            self.assertEqual(archives[0].read_bytes(), archives[1].read_bytes())
            with zipfile.ZipFile(archives[0]) as bundle:
                self.assertEqual(set(bundle.namelist()), {".env.example", "README.md", "check.mjs", "distribution-files.json", "own-plugins.json", *[item["path"] for item in entries]})
                self.assertTrue(all(info.date_time == (2026, 11, 7, 0, 0, 0) for info in bundle.infolist()))
            self.assertEqual(len(list(first.glob("*.jar"))), len(PLUGINS))
            sums = (first / "SHA256SUMS").read_text().splitlines()
            self.assertEqual(len(sums), len(PLUGINS)+1)
            for line in sums:
                digest, name = line.split("  ")
                self.assertEqual(hashlib.sha256((first / name).read_bytes()).hexdigest(), digest)
            with self.assertRaises((ValueError, FileExistsError)):
                package.package(root, "test-1")

    def test_package_rejects_tampered_binaries_private_paths_and_symlink_sources(self):
        for change in ("binary", "private", "escape", "symlink", "unlisted-build"):
            with self.subTest(change=change), tempfile.TemporaryDirectory() as tmp:
                root = Path(tmp)
                entries = package_fixture(root)
                if change == "binary":
                    (root / entries[0]["path"]).write_bytes(b"tampered")
                else:
                    name = {"private": ".env", "escape": "../secret.txt", "symlink": "README.md", "unlisted-build": "dino-plugin/build/private.txt"}[change]
                    if change == "symlink":
                        (root / name).unlink()
                        (root / name).symlink_to(root / ".env.example")
                    elif change != "escape":
                        (root / name).write_text("private")
                    allowlist = [".env.example", "distribution-files.json", name]
                    (root / "distribution-files.json").write_text(json.dumps(sorted(allowlist)))
                with self.assertRaises(ValueError):
                    package.package(root, "test")
                self.assertFalse((root / "dist/test").exists())

    def test_package_rejects_unsafe_version_names(self):
        with tempfile.TemporaryDirectory() as tmp:
            for version in ("../escape", "", ".", "a/b"):
                with self.subTest(version=version), self.assertRaises(ValueError):
                    package.package(Path(tmp), version)
