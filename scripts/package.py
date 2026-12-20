#!/usr/bin/env python3
"""Create reproducible public binary artifacts from the explicit source allowlist."""
import argparse
import json
import os
from pathlib import Path, PurePosixPath
import re
import shutil
import stat
import tempfile
import zipfile
from build_plugins import ROOT, PATCHES, download
from fetch_world import safe_path
from install_plugins import (ATLAS_FILES, JURASSIC_ATLAS, JURASSIC_TERRAIN, PLUGINS, sha256,
                             verify_jurassic_terrain, verify_own_plugins)

TIMESTAMP = (2026, 11, 7, 0, 0, 0)
PRIVATE = {".git", ".env", "secrets", "data", "panel-state", ".cache", ".deps", ".venv",
           "dist", "build", "__pycache__", "node_modules", "test-fixtures", "fixtures", "output"}
TEXT_SUFFIXES = {".mcmeta", ".mcfunction", ".py", ".java", ".json", ".bbmodel", ".patch", ".conf", ".yml", ".yaml", ".md", ".txt", ".html", ".css", ".js", ".mjs", ".sh", ".properties", ".xml", ".toml"}
TEXT_NAMES = {".env.example", ".gitignore", ".dockerignore", "Dockerfile", "LICENSE", "requirements.txt"}


def source_files(root):
    names = json.loads(safe_path(root, "distribution-files.json").read_text())
    if (not isinstance(names, list) or not all(isinstance(name, str) for name in names)
            or names != sorted(set(names)) or "distribution-files.json" not in names):
        raise ValueError("Source allowlist must be a sorted unique list including itself.")
    for name in names:
        if name == JURASSIC_TERRAIN:
            verify_jurassic_terrain(root)
            continue
        parts = PurePosixPath(name).parts
        if (any(part in PRIVATE and not (index == 2 and parts[:3] == ("world-design", "long_days", "data"))
                for index, part in enumerate(parts)) or name == "own-plugins.json" or any(part.startswith(".env") and part != ".env.example" for part in parts)
                or not parts or Path(name).suffix not in TEXT_SUFFIXES and parts[-1] not in TEXT_NAMES):
            raise ValueError("Private or non-source allowlist path: " + name)
        source = safe_path(root, name)
        if not source.is_file():
            raise ValueError("Missing source allowlist file: " + name)
        content = source.read_bytes()
        try:
            content.decode("utf-8")
        except UnicodeDecodeError:
            raise ValueError("Source allowlist contains a binary file: " + name) from None
        if b"\x00" in content:
            raise ValueError("Source allowlist contains a binary file: " + name)
    return names


def write_zip(archive, files):
    with zipfile.ZipFile(archive, "x", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as bundle:
        for name, source in sorted(files.items()):
            info = zipfile.ZipInfo(name, TIMESTAMP)
            info.create_system = 3
            info.external_attr = (stat.S_IFREG | 0o644) << 16
            info.compress_type = zipfile.ZIP_DEFLATED
            with source.open("rb") as content, bundle.open(info, "w") as output:
                shutil.copyfileobj(content, output, 1024 * 1024)


def package(root=ROOT, version=None):
    if not isinstance(version, str) or not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]{0,63}", version):
        raise ValueError("Provide a safe release version, for example app-2026-11-07.")
    root = Path(root).resolve()
    own = verify_own_plugins(root, list(PLUGINS))
    names = source_files(root) + ["own-plugins.json"] + [item["path"] for item in own]
    atlas = {f"jurassic_archipelago/{name}": f"{JURASSIC_ATLAS}/{name}" for name in ATLAS_FILES}
    if any(source in names for source in atlas.values()):
        atlas.update({"README.md": "atlas-plugin/README.md", "WORLD-LICENSE.md": "WORLD-LICENSE.md"})
        if not set(atlas.values()).issubset(names):
            raise ValueError("Incomplete Jurassic atlas allowlist")
    else:
        atlas = {}
    dist = safe_path(root, "dist")
    target = safe_path(root, "dist/" + version)
    if target.exists():
        raise ValueError("Release output already exists: " + str(target))
    bundled = {}
    if "dependencies-runtime.json" in names:
        for item in json.loads((root / "dependencies-runtime.json").read_text()):
            if "bundled_path" not in item:
                continue
            expected = PATCHES.get(item.get("patch"))
            if expected is None or item["bundled_path"] != expected[1] or expected[1] in bundled:
                raise ValueError("Unexpected or duplicate bundled dependency")
            source = download(item, root / ".deps", root=root)
            if sha256(source) != item["sha256"]:
                raise ValueError("Bundled dependency checksum mismatch")
            bundled[expected[1]] = source
    dist.mkdir(exist_ok=True)
    staging = Path(tempfile.mkdtemp(prefix=".package-", dir=dist))
    try:
        archive = staging / f"Minecraft-Ark-{version}-all-in-one.zip"
        files = {name: safe_path(root, name) for name in names}
        write_zip(archive, {**files, **bundled})
        if atlas:
            write_zip(staging / f"Jurassic-Atlas-{version}.zip",
                      {target: files[source] for target, source in atlas.items()})
        for item in own:
            shutil.copyfile(root / item["path"], staging / Path(item["path"]).name)
        artifacts = sorted(staging.iterdir())
        (staging / "SHA256SUMS").write_text("".join(sha256(path) + "  " + path.name + "\n" for path in artifacts))
        if target.exists() or target.is_symlink():
            raise ValueError("Release output appeared during packaging.")
        os.rename(staging, target)
    finally:
        if staging.exists():
            shutil.rmtree(staging)
    print("Public binary artifacts ready: " + str(target))
    return target


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--version", required=True, help="New release output directory under dist/")
    package(version=parser.parse_args().version)
