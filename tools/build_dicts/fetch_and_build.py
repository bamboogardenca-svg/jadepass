#!/usr/bin/env python3
"""
Cross-platform (Windows / macOS / Linux) helper to download the official
CC-CEDICT, CC-Canto, and CC-CEDICT Canto Readings archives into
tools/build_dicts/raw/, extract them, and rebuild dictionary.db.

Uses only the Python standard library — works with C:\\Python314\\python.exe or python3.
"""

from __future__ import annotations

import gzip
import hashlib
import shutil
import subprocess
import sys
import urllib.request
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
RAW_DIR = Path(__file__).resolve().parent / "raw"
BUILD_SCRIPT = Path(__file__).resolve().parent / "build_dict.py"
OUT_DB = ROOT / "app/src/main/assets/databases/dictionary.db"
OUT_MANIFEST = ROOT / "app/src/main/assets/databases/dictionary_manifest.json"

ARCHIVES = [
    {
        "name": "cedict_1_0_ts_utf-8_mdbg.txt.gz",
        "url": "https://www.mdbg.net/chinese/export/cedict/cedict_1_0_ts_utf-8_mdbg.txt.gz",
        "sha256": None,  # MDBG publishes rolling CC-CEDICT updates
        "extract": "gz",
        "extracted_name": "cedict_1_0_ts_utf-8_mdbg.txt",
    },
    {
        "name": "cccanto-170202.zip",
        "url": "https://cantonese.org/cccanto-170202.zip",
        "sha256": "0cc9e600a19c02405064d6d227d96563c09da1a0af1c7717508c0f231028af27",
        "extract": "zip",
        "extracted_name": "cccanto-webdist.txt",
    },
    {
        "name": "cccedict-canto-readings-150923.zip",
        "url": "https://cantonese.org/cccedict-canto-readings-150923.zip",
        "sha256": "f6d99991791f49aaf96d97b2838a3ba9e057e060a5a9e24311cf851f8f71a950",
        "extract": "zip",
        "extracted_name": "cccedict-canto-readings-150923.txt",
    },
]


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def download(url: str, dest: Path) -> None:
    print(f"Downloading {url} -> {dest.name} ...")
    req = urllib.request.Request(url, headers={"User-Agent": "JadePass-DictBuilder/1.0"})
    with urllib.request.urlopen(req, timeout=120) as resp, dest.open("wb") as out:
        shutil.copyfileobj(resp, out)


def main() -> int:
    RAW_DIR.mkdir(parents=True, exist_ok=True)
    for item in ARCHIVES:
        archive_path = RAW_DIR / item["name"]
        if not archive_path.exists():
            download(item["url"], archive_path)
        digest = sha256_file(archive_path)
        if item["sha256"] and digest != item["sha256"]:
            print(f"ERROR: SHA-256 mismatch for {item['name']}: got {digest}, expected {item['sha256']}", file=sys.stderr)
            return 1
        print(f"Verified {item['name']} (sha256: {digest[:16]}...)")

        extracted_path = RAW_DIR / item["extracted_name"]
        if not extracted_path.exists():
            if item["extract"] == "gz":
                with gzip.open(archive_path, "rb") as src, extracted_path.open("wb") as dst:
                    shutil.copyfileobj(src, dst)
            else:
                with zipfile.ZipFile(archive_path) as zf:
                    member = next(m for m in zf.namelist() if m.endswith(item["extracted_name"]))
                    with zf.open(member) as src, extracted_path.open("wb") as dst:
                        shutil.copyfileobj(src, dst)
            print(f"Extracted {extracted_path.name}")

    cmd = [
        sys.executable,
        str(BUILD_SCRIPT),
        "--cedict", str(RAW_DIR / "cedict_1_0_ts_utf-8_mdbg.txt"),
        "--cccanto", str(RAW_DIR / "cccanto-webdist.txt"),
        "--cedict-canto", str(RAW_DIR / "cccedict-canto-readings-150923.txt"),
        "--out", str(OUT_DB),
        "--manifest", str(OUT_MANIFEST),
    ]
    print("Running:", " ".join(cmd))
    return subprocess.call(cmd)


if __name__ == "__main__":
    raise SystemExit(main())
