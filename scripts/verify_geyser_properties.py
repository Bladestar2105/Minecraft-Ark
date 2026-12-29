#!/usr/bin/env python3
"""Verify the derived GeyserUtils JAR against pinned Geyser APIs without a server."""
import argparse
import json
from pathlib import Path
import subprocess

from build_plugins import ROOT, download


GEYSER_BUILDS = {
    "2.12.1-b1298": "57f375b1788ff3c59016396e5ddefda1a71c51be30a3c44a30a13f14e67d0c96",
    "2.12.1-b1303": "1b0c239e97117853cc4618753e23a0e06c7dc351c81abdd46926012b9fce6710",
    "2.12.2-b1333": "d4175b4346180deab0a5d2dce6a51d0844f3f82c39f3e4158dff353c089cb310",
    "2.13.0-b1359": "507d90811ba94cdea772153e7c107129721d535f45b850af2f23ae68607ac6ff",
}


def verify(root=ROOT, maven="mvn"):
    root = Path(root).resolve()
    items = json.loads((root / "dependencies-runtime.json").read_text())
    item = next(item for item in items if item.get("project") == "geyser-utils-geyser")
    extension = download(item, root / ".deps", root=root)
    pom = root / "dino-plugin/upstream-patches/geyserutils-tests/pom.xml"
    current = next(i["version"] for i in items if i.get("project") == "geyser")
    if current not in GEYSER_BUILDS:
        raise ValueError(f"Missing standalone Geyser test checksum for {current}")
    for release, checksum in GEYSER_BUILDS.items():
        version, build = release.split("-b")
        api = download({
            "name": f"Geyser-Standalone-{release}.jar",
            "url": f"https://download.geysermc.org/v2/projects/geyser/versions/{version}/builds/{build}/downloads/standalone",
            "sha256": checksum,
        }, root / ".deps", root=root)
        print(f"Testing derived GeyserUtils with Geyser {release}", flush=True)
        subprocess.run([maven, "-B", "-ntp", "-f", str(pom),
                        f"-Dgeyser.test.jar={api}", f"-Dgeyserutils.test.jar={extension}",
                        "clean", "test"], cwd=root, check=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--maven", default="mvn", help="Maven executable (default: mvn)")
    verify(maven=parser.parse_args().maven)
