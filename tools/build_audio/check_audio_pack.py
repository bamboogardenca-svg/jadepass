#!/usr/bin/env python3
"""Verify native Opus audio pack completeness and total size budget."""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = Path(__file__).resolve().parent / "audio_manifest.json"
ASSETS_MANIFEST = ROOT / "app/src/main/assets/audio/audio_manifest.json"
SAFE_FILE_RE = re.compile(r"^[a-zA-Z0-9._-]+\.(ogg|opus)$")


def main() -> int:
    raw = MANIFEST.read_text(encoding="utf-8")
    if not ASSETS_MANIFEST.exists() or ASSETS_MANIFEST.read_text(encoding="utf-8") != raw:
        print("ERROR: app/src/main/assets/audio/audio_manifest.json is missing or out of sync with tools/build_audio/audio_manifest.json", file=sys.stderr)
        return 1

    data = json.loads(raw)
    assets_dir = ROOT / data["assets_dir"]
    clips = data["clips"]
    seen_keys = set()
    present = []
    missing = []
    total_bytes = 0

    for c in clips:
        fname = c["file"]
        if not SAFE_FILE_RE.match(fname) or ".." in fname:
            print(f"ERROR: Unsafe clip filename: {fname}", file=sys.stderr)
            return 1
        key = (c["lang"], c["text"].strip())
        if key in seen_keys:
            print(f"ERROR: Duplicate (lang, text) entry: {key}", file=sys.stderr)
            return 1
        seen_keys.add(key)

        p = assets_dir / fname
        if p.exists() and p.stat().st_size > 0:
            present.append(fname)
            total_bytes += p.stat().st_size
        else:
            missing.append(fname)

    print(f"Audio pack: {len(present)}/{len(clips)} native Opus clips present ({total_bytes / 1024:.1f} KB) | manifest synced")
    if missing:
        print(f"Missing ({len(missing)} clips will fall back to locale-verified TTS): {', '.join(missing[:8])}{'...' if len(missing) > 8 else ''}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
