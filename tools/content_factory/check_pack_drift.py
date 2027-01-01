#!/usr/bin/env python3
"""Read-only drift check: active Content Factory packs vs the bundled audio manifest.

For every active clip in ``tools/content_factory/packs/*.json`` (non-recursive;
``packs/_archive/`` is historical and never scanned), compare:

* ``display_text`` (Hanzi-normalized) against ``tools/build_audio/audio_manifest.json`` ``text``
* ``speaker_id`` and ``lang`` against the manifest entry
* ``clip_id`` against the manifest (unknown ids are drift)
* no duplicate ``clip_id`` across active packs (``polish_rc5.json`` has precedence;
  superseded duplicates live in ``packs/_archive/``)

Intentionally ignored by design:

* punctuation, whitespace, Latin letters and other non-Hanzi characters
  (the comparison is Hanzi-normalized, per A1.2)
* intentional TTS expansions ``666``->``六六六``, ``886``->``八八六``,
  ``88``->``八八``, ``1%``->``百分之一`` (mirrors lexicon_rules.json slang_expansions)
* pack generation filenames (``file``) -- these are historical factory names and
  differ from the runtime filenames in the manifest (e.g. ``yue_sc_gz_fan_yue.ogg``)
* top-level underscore metadata keys such as ``_sync_note``

Exit code is 0 only when the active pack set is completely clean.
"""
from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PACKS_DIR = Path(__file__).resolve().parent / "packs"
DEFAULT_MANIFEST = ROOT / "tools" / "build_audio" / "audio_manifest.json"

HANZI_RE = re.compile(r"[\u3400-\u4dbf\u4e00-\u9fff\uf900-\ufaff]")
# Longest keys first so 886 is not consumed as 88 + 6.
TTS_EXPANSIONS = (
    ("666", "六六六"),
    ("886", "八八六"),
    ("88", "八八"),
    ("1%", "百分之一"),
)


def normalize_hanzi(text: str | None) -> str:
    """Apply documented TTS expansions, then keep only Hanzi characters."""
    s = text or ""
    for src, dst in TTS_EXPANSIONS:
        s = s.replace(src, dst)
    return "".join(HANZI_RE.findall(s))


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--manifest", type=Path, default=DEFAULT_MANIFEST)
    args = ap.parse_args()

    manifest_data = json.loads(args.manifest.read_text(encoding="utf-8"))
    manifest_by_id = {c["id"]: c for c in manifest_data.get("clips", [])}
    print(f"Manifest: {args.manifest} ({len(manifest_by_id)} clip IDs)")

    pack_files = sorted(PACKS_DIR.glob("*.json")) if PACKS_DIR.exists() else []
    if not pack_files:
        print(f"ERROR: no active pack files found in {PACKS_DIR}", file=sys.stderr)
        return 1

    seen_ids: dict[str, str] = {}
    duplicate_ids: list[tuple[str, str, str]] = []
    unknown_ids: list[tuple[str, str]] = []
    text_drift: list[tuple[str, str, str, str]] = []
    field_drift: list[tuple[str, str, str, str, str]] = []
    total_clips = 0

    for pack_path in pack_files:
        data = json.loads(pack_path.read_text(encoding="utf-8"))
        clips = data.get("clips", [])
        pack_text = 0
        pack_fields = 0
        for clip in clips:
            total_clips += 1
            cid = clip.get("clip_id", "")
            if cid in seen_ids:
                duplicate_ids.append((cid, seen_ids[cid], pack_path.name))
            else:
                seen_ids[cid] = pack_path.name

            m = manifest_by_id.get(cid)
            if m is None:
                unknown_ids.append((pack_path.name, cid))
                continue

            pack_norm = normalize_hanzi(clip.get("display_text"))
            man_norm = normalize_hanzi(m.get("text"))
            if pack_norm != man_norm:
                pack_text += 1
                text_drift.append(
                    (pack_path.name, cid, clip.get("display_text", ""), m.get("text", ""))
                )

            for field in ("speaker_id", "lang"):
                want = m.get(field)
                got = clip.get(field)
                # speaker_id may be null in the manifest; any explicit pack value is then
                # reported until the manifest is backfilled.
                if got != want:
                    pack_fields += 1
                    field_drift.append((pack_path.name, cid, field, str(got), str(want)))

        status = "clean" if pack_text == 0 and pack_fields == 0 else "DRIFT"
        print(
            f"Pack {pack_path.name}: {len(clips)} active clips | "
            f"text_drift={pack_text} field_drift={pack_fields} [{status}]"
        )

    if text_drift:
        print("\nText drift (display_text Hanzi-normalized vs manifest text):")
        for pn, cid, got, want in text_drift:
            print(f"  {pn} [{cid}]: pack={got!r} manifest={want!r}")
    if field_drift:
        print("\nSpeaker/lang drift:")
        for pn, cid, field, got, want in field_drift:
            print(f"  {pn} [{cid}]: {field} pack={got!r} manifest={want!r}")
    if unknown_ids:
        print("\nUnknown clip IDs (not in manifest):")
        for pn, cid in unknown_ids:
            print(f"  {pn} [{cid}]")
    if duplicate_ids:
        print("\nDuplicate clip IDs across active packs (superseded entries belong in packs/_archive/):")
        for cid, first, second in duplicate_ids:
            print(f"  {cid}: {first} vs {second}")

    clean = not (text_drift or field_drift or unknown_ids or duplicate_ids)
    print(
        f"\nDrift summary: {len(pack_files)} active packs, {total_clips} entries, "
        f"{len(seen_ids)} unique clip IDs | text_drift={len(text_drift)} "
        f"field_drift={len(field_drift)} unknown={len(unknown_ids)} duplicates={len(duplicate_ids)}"
    )
    if clean:
        print("CLEAN: active packs match audio_manifest.json (Hanzi-normalized; TTS expansions and generation filenames ignored).")
        return 0
    print("DRIFT: active packs are out of sync with audio_manifest.json.", file=sys.stderr)
    return 1


if __name__ == "__main__":
    raise SystemExit(main())
