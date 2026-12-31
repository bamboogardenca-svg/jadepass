#!/usr/bin/env python3
"""Verify native Opus audio pack completeness, provenance hashes, orphans, and size budget."""
import argparse
import hashlib
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = Path(__file__).resolve().parent / "audio_manifest.json"
ASSETS_MANIFEST = ROOT / "app/src/main/assets/audio/audio_manifest.json"
PROVENANCE = ROOT / "docs/provenance/audio_build_manifest.json"
SAFE_FILE_RE = re.compile(r"^[a-zA-Z0-9._-]+\.(ogg|opus)$")
HARD_CAP_BYTES = 4 * 1024 * 1024  # 4 MB hard cap across all 5 city lines (~1.6 MB expected)


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--strict", action="store_true", help="Fail on missing clips, orphans, or provenance hash drift")
    args = ap.parse_args()

    raw = MANIFEST.read_text(encoding="utf-8")
    if not ASSETS_MANIFEST.exists() or ASSETS_MANIFEST.read_text(encoding="utf-8") != raw:
        print("ERROR: app/src/main/assets/audio/audio_manifest.json is missing or out of sync with tools/build_audio/audio_manifest.json", file=sys.stderr)
        return 1

    data = json.loads(raw)
    assets_dir = ROOT / data["assets_dir"]
    clips = data["clips"]
    seen_keys = {}
    seen_ids = set()
    expected_files = set()
    present = []
    counted_files = set()
    missing = []
    total_bytes = 0

    for c in clips:
        cid = c.get("id", "")
        fname = c["file"]
        if not cid or cid in seen_ids:
            print(f"ERROR: Duplicate or empty clip id: {cid}", file=sys.stderr)
            return 1
        seen_ids.add(cid)

        if not SAFE_FILE_RE.match(fname) or ".." in fname:
            print(f"ERROR: Unsafe clip filename: {fname}", file=sys.stderr)
            return 1
        expected_files.add(fname)

        key = (c["lang"], c["text"].strip(), c.get("speaker_id", ""))
        if key in seen_keys and seen_keys[key] != fname:
            print(f"ERROR: Duplicate (lang, text, speaker_id) pointing to different files: {key} -> {seen_keys[key]} vs {fname}", file=sys.stderr)
            return 1
        seen_keys[key] = fname

        p = assets_dir / fname
        if p.exists() and p.stat().st_size > 0:
            present.append(fname)
            if fname not in counted_files:
                counted_files.add(fname)
                total_bytes += p.stat().st_size
        else:
            missing.append(fname)

    # Orphan check
    disk_audio = {p.name for p in assets_dir.glob("*.ogg")} | {p.name for p in assets_dir.glob("*.opus")}
    orphans = sorted(disk_audio - expected_files)

    # Size hard cap
    if total_bytes > HARD_CAP_BYTES:
        print(f"ERROR: Audio pack {total_bytes / (1024*1024):.2f} MB exceeds 4 MB hard cap!", file=sys.stderr)
        return 1

    # Provenance SHA-256 check (if provenance lists per-clip hashes)
    hash_mismatches = []
    if PROVENANCE.exists():
        prov = json.loads(PROVENANCE.read_text(encoding="utf-8"))
        prov_clips = prov.get("clips", {})
        if isinstance(prov_clips, dict):
            for fname, meta in prov_clips.items():
                expected_sha = meta.get("sha256")
                p = assets_dir / fname
                if expected_sha and p.exists():
                    actual_sha = sha256_file(p)
                    if actual_sha != expected_sha:
                        hash_mismatches.append((fname, expected_sha[:10], actual_sha[:10]))

    print(
        f"Audio pack: {len(present)}/{len(clips)} native Opus clips present "
        f"({total_bytes / 1024:.1f} KB / 4096 KB cap) | orphans={len(orphans)} | "
        f"hash_mismatches={len(hash_mismatches)} | manifest synced"
    )
    if missing:
        print(f"Missing ({len(missing)} clips will fall back to locale-verified TTS): {', '.join(missing[:8])}{'...' if len(missing) > 8 else ''}")
    if orphans:
        print(f"Orphan files on disk: {', '.join(orphans)}")
    if hash_mismatches:
        print(f"Provenance SHA-256 mismatches: {hash_mismatches}")

    if args.strict and (missing or orphans or hash_mismatches):
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
