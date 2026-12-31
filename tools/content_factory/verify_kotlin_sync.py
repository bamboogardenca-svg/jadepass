#!/usr/bin/env python3
"""Verify Kotlin ContentRegistry / LineXContent clipIds stay in sync with audio manifests & factory packs.

Checks:
1) Reverse check: every ChatEpisode in Lines 2-5 MUST have non-null turn1ClipId and turn2ClipId
   on BOTH canto and mando ChatLessonData blocks.
2) Forward check: every clipId referenced in Kotlin Lines 2-5 exists in tools/content_factory/packs/*.json.
3) Active-line check: with --strict-assets, asserts every clipId in ContentRegistry.activeLineIds
   exists in app/src/main/assets/audio/audio_manifest.json and as a real .ogg file on disk.
"""
from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DATA_DIR = ROOT / "app/src/main/kotlin/app/jadepass/data"
PACKS_DIR = ROOT / "tools/content_factory/packs"
ASSETS_MANIFEST = ROOT / "app/src/main/assets/audio/audio_manifest.json"
ASSETS_DIR = ROOT / "app/src/main/assets/audio"

CLIP_ID_RE = re.compile(
    r'(?:turn[12]ClipId|bridgeTurn[12]ClipId|cantoClipId|mandoClipId|thirdClipId|clipId)\s*=\s*"([^"]+)"'
)
# Also catch positional clip IDs passed to StoryParagraph / BridgeSharePayload / ReviewCardSide
POS_CLIP_RE = re.compile(r'"((?:ep\d+_t[12]|sc_[a-z0-9_]+|rev_[a-z0-9_]+|[a-z0-9]+_\d+)_(?:yue|cmn|tw))"')
LINE_FILES = {
    "line_gz": "Line2Content.kt",
    "line_bj": "Line3Content.kt",
    "line_tw": "Line4Content.kt",
    "line_slang": "Line5Content.kt",
}


def load_active_line_ids() -> set[str]:
    reg = (DATA_DIR / "ContentRegistry.kt").read_text(encoding="utf-8")
    m = re.search(r'activeLineIds[^=]*=\s*setOf\(([^)]*)\)', reg)
    if not m:
        return {"line_hk"}
    return set(re.findall(r'"([^"]+)"', m.group(1)))


def check_episode_reverse_clip_ids(path: Path) -> list[str]:
    """Ensure every ChatEpisode in Lines 2-5 assigns turn1ClipId & turn2ClipId on both tracks."""
    text = path.read_text(encoding="utf-8")
    errors: list[str] = []
    # Split on ChatEpisode( occurrences
    parts = text.split("ChatEpisode(")
    for part in parts[1:]:
        ep_m = re.search(r'episodeId\s*=\s*"([^"]+)"', part)
        ep_id = ep_m.group(1) if ep_m else "<unknown>"
        t1_hits = re.findall(r'turn1ClipId\s*=\s*"([^"]+)"', part)
        t2_hits = re.findall(r'turn2ClipId\s*=\s*"([^"]+)"', part)
        if len(t1_hits) < 2:
            errors.append(f"{path.name} [{ep_id}]: expected 2 turn1ClipId assignments (canto+mando), found {len(t1_hits)}")
        if len(t2_hits) < 2:
            errors.append(f"{path.name} [{ep_id}]: expected 2 turn2ClipId assignments (canto+mando), found {len(t2_hits)}")
    return errors


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--strict-assets", action="store_true", help="Fail if active line clipIds lack bundled .ogg files")
    args = ap.parse_args()

    errors: list[str] = []
    warnings: list[str] = []

    active_lines = load_active_line_ids()
    print(f"Active release lines: {sorted(active_lines)}")

    # Load all pack clip_ids
    pack_clip_ids: set[str] = set()
    if PACKS_DIR.exists():
        for pp in sorted(PACKS_DIR.glob("*.json")):
            data = json.loads(pp.read_text(encoding="utf-8"))
            for c in data.get("clips", []):
                pack_clip_ids.add(c["clip_id"])

    # Load live asset manifest clip_ids
    manifest_ids: set[str] = set()
    manifest_files: dict[str, str] = {}
    if ASSETS_MANIFEST.exists():
        mdata = json.loads(ASSETS_MANIFEST.read_text(encoding="utf-8"))
        for c in mdata.get("clips", []):
            manifest_ids.add(c["id"])
            manifest_files[c["id"]] = c["file"]

    # Check Lines 2-5
    all_kt_ids: set[str] = set()
    for line_id, fname in LINE_FILES.items():
        path = DATA_DIR / fname
        if not path.exists():
            errors.append(f"Missing Kotlin file: {path}")
            continue
        rev_errs = check_episode_reverse_clip_ids(path)
        errors.extend(rev_errs)

        raw_kt = path.read_text(encoding="utf-8")
        kt_ids = set(CLIP_ID_RE.findall(raw_kt))
        pos_ids = set(POS_CLIP_RE.findall(raw_kt)) - kt_ids
        all_kt_ids |= kt_ids
        missing_in_packs = sorted(kt_ids - pack_clip_ids)
        pos_missing = sorted(pos_ids - pack_clip_ids)
        if missing_in_packs:
            errors.append(f"{fname}: {len(missing_in_packs)} named episode clipIds missing from tools/content_factory/packs/: {missing_in_packs[:6]}")
        if pos_missing and line_id not in active_lines:
            warnings.append(f"{fname}: {len(pos_missing)} story/card/review clipIds awaiting pack expansion before flipping {line_id} active")
        if line_id in active_lines:
            missing_ep_assets = sorted(kt_ids - manifest_ids)
            missing_ep_files = sorted(
                cid for cid in (kt_ids & manifest_ids)
                if not (ASSETS_DIR / manifest_files[cid]).exists()
            )
            if missing_ep_assets:
                errors.append(f"ACTIVE line {line_id} ({fname}): {len(missing_ep_assets)} named episode/TriBridge clipIds missing from audio_manifest.json: {missing_ep_assets[:6]}")
            if missing_ep_files:
                errors.append(f"ACTIVE line {line_id} ({fname}): {len(missing_ep_files)} .ogg files missing on disk: {missing_ep_files[:6]}")
            missing_pos_assets = sorted(pos_ids - manifest_ids)
            if missing_pos_assets:
                if args.strict_assets:
                    errors.append(f"ACTIVE line {line_id} ({fname}): {len(missing_pos_assets)} story/card/review clipIds missing (TTS fallback active)")
                else:
                    warnings.append(f"ACTIVE line {line_id} ({fname}): {len(missing_pos_assets)} story/card/review clipIds using locale-verified TTS fallback")
        print(f"  {fname} ({line_id}): {len(kt_ids)} ep clipIds + {len(pos_ids)} card/story clipIds | active={line_id in active_lines} | missing_ep_in_packs={len(missing_in_packs)}")

    # Check Line 1 SeedContent + StoryContent (report any gap clipIds gracefully)
    line1_ids: set[str] = set()
    for fname in ("SeedContent.kt", "StoryContent.kt"):
        p = DATA_DIR / fname
        if p.exists():
            line1_ids |= set(CLIP_ID_RE.findall(p.read_text(encoding="utf-8")))
    line1_missing = sorted(line1_ids - manifest_ids)
    if line1_missing:
        msg = f"Line 1 explicit clipIds awaiting gap batch ({len(line1_missing)}): {line1_missing}"
        if args.strict_assets:
            errors.append(msg)
        else:
            warnings.append(msg)

    for w in warnings:
        print(f"  WARN: {w}")
    for e in errors:
        print(f"  ERROR: {e}", file=sys.stderr)

    if errors:
        return 1
    print(f"OK: Kotlin <-> Content Factory sync passed ({len(all_kt_ids)} Lines 2-5 clipIds verified, {len(pack_clip_ids)} total pack entries)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
