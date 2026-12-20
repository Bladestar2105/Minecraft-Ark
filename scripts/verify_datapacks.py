"""Verify the world generation ZIPs with the same pins and downloader as setup."""
import json
from pathlib import Path
import tempfile
import zipfile

from build_plugins import ROOT, download


def verify(root=ROOT):
    target = json.loads((root / "world-design/long_days/pack.mcmeta").read_bytes())["pack"]["min_format"]
    items = json.loads((root / "dependencies-runtime.json").read_bytes())
    with tempfile.TemporaryDirectory() as folder:
        for item in items:
            if item["kind"] != "datapack":
                continue
            with zipfile.ZipFile(download(item, Path(folder), root=root)) as archive:
                pack = json.loads(archive.read("pack.mcmeta"))["pack"]
                low, high = pack["min_format"], pack["max_format"]
                minimum = [low, 0] if isinstance(low, int) else low
                maximum = [high, 65535] if isinstance(high, int) else high
                if not minimum <= target <= maximum:
                    raise ValueError(f"{item['name']} does not support data pack format {target}")
                if not any(path.startswith("data/") and "/worldgen/" in path
                           and path.endswith(".json") for path in archive.namelist()):
                    raise ValueError(f"No world generation data in {item['name']}")
                print(f"Verified {item['project']} {item['version']} installed as {item['name']}")


if __name__ == "__main__":
    verify()
