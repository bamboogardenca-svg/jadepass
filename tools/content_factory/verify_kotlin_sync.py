#!/usr/bin/env python3
"""Verify Kotlin content clipIds stay in sync with the audio manifest, assets & factory packs.

Scope (B2.2):
1) Structured content checks across all active content files (Lines 1-5, SeedContent, StoryContent):
   - every ChatEpisode has turn1ClipId/turn2ClipId (and bridgeTurn1/2ClipId) on BOTH canto & mando
     ChatLessonData blocks (24 episodes: ep_02..ep_25; ep_01 is the onboarding stop, see legacy note),
   - every StoryParagraph has cantoClipId and mandoClipId (named on StoryContent.kt; positional on
     Lines 2-5),
   - every ReviewCardSide has one clipId,
   - every BridgeSharePayload has cantoClipId + mandoClipId (and thirdClipId when it has a third arm),
   - every SoundDrillOption has an explicit clipId (the shared `l0_*` prompt clip).
2) Forward pack check: every named clipId referenced in Lines 2-5 exists in
   tools/content_factory/packs/*.json (non-recursive; packs/_archive is historical).
3) Asset check (--strict-assets):
   - every explicit clipId referenced by active content exists in
     app/src/main/assets/audio/audio_manifest.json and as a real .ogg file on disk,
   - every one of the 312 manifest clip IDs is covered by active content using:
       * direct explicit content clipIds,
       * the documented `rev_mgoi_cmn` -> `sc_gz_thanks_cmn` alias (same shared
         `cmn_rev_mgoi_cmn.ogg` asset; manifest keeps 312 IDs, no fake Kotlin reference),
       * the 4 legacy Line-1 onboarding (`ep01_*`) clips, which are played through the audio
         catalog's bucket+text lookup by OnboardingScreen/JadePassViewModel (no clipId field
         exists on onboarding content); each is verified by a unique manifest (bucket, text)
         pair AND a matching literal text in main Kotlin sources.
"""
from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DATA_DIR = ROOT / "app/src/main/kotlin/app/jadepass/data"
MAIN_KOTLIN_DIR = ROOT / "app/src/main/kotlin"
PACKS_DIR = ROOT / "tools/content_factory/packs"
ASSETS_MANIFEST = ROOT / "app/src/main/assets/audio/audio_manifest.json"
ASSETS_DIR = ROOT / "app/src/main/assets/audio"

CLIP_ID_RE = re.compile(
    r'\b(?:turn[12]ClipId|bridgeTurn[12]ClipId|cantoClipId|mandoClipId|thirdClipId|clipId)\s*=\s*"([^"]+)"'
)
# Also catch positional clip IDs passed to StoryParagraph / BridgeSharePayload / ReviewCardSide
POS_CLIP_RE = re.compile(r'"((?:ep\d+_t[12]|sc_[a-z0-9_]+|rev_[a-z0-9_]+|[a-z0-9]+_\d+)_(?:yue|cmn|tw))"')
LINE_FILES = {
    "line_gz": "Line2Content.kt",
    "line_bj": "Line3Content.kt",
    "line_tw": "Line4Content.kt",
    "line_slang": "Line5Content.kt",
}
LINE1_FILES = ("SeedContent.kt", "StoryContent.kt")
ALL_CONTENT_FILES = tuple(LINE_FILES.values()) + LINE1_FILES

# Documented manifest alias: kept so the manifest stays at 312 clip IDs; it shares the
# `cmn_rev_mgoi_cmn.ogg` file with sc_gz_thanks_cmn ("谢谢") and must NOT be faked as a Kotlin
# content reference (the Line-1 rev_mgoi card's Mandarin side explicitly uses
# rev_mgoi_mafanni_cmn, not this alias).
ALIAS_CLIP_IDS = {
    "rev_mgoi_cmn": "sc_gz_thanks_cmn",
}
# Legacy ep_01 onboarding clips: played by OnboardingScreen / JadePassViewModel via the
# AudioClipCatalog bucket+text legacy lookup (no explicit clipId field in onboarding content).
LEGACY_ONBOARDING_TEXT_IDS = (
    "ep01_tea_cmn",
    "ep01_tea_yue",
    "ep01_waiter_cmn",
    "ep01_waiter_yue",
)

EXPECTED_COUNTS = {
    "episodes": 24,
    "story_paragraphs": 32,
    "review_sides": 78,
    "share_cards": 28,
    "sound_drill_options": 16,
}


def load_active_line_ids() -> set[str]:
    reg = (DATA_DIR / "ContentRegistry.kt").read_text(encoding="utf-8")
    m = re.search(r'activeLineIds[^=]*=\s*setOf\(([^)]*)\)', reg)
    if not m:
        return {"line_hk"}
    return set(re.findall(r'"([^"]+)"', m.group(1)))


def iter_call_blocks(text: str, call_name: str):
    """Yield each `call_name(...)` block (string-aware balanced parentheses)."""
    pattern = re.compile(r'(?<![A-Za-z0-9_])' + re.escape(call_name) + r'\s*\(')
    pos = 0
    while True:
        m = pattern.search(text, pos)
        if not m:
            return
        open_paren = m.end() - 1
        depth = 0
        in_str = False
        esc = False
        i = open_paren
        while i < len(text):
            ch = text[i]
            if in_str:
                if esc:
                    esc = False
                elif ch == "\\":
                    esc = True
                elif ch == '"':
                    in_str = False
            else:
                if ch == '"':
                    in_str = True
                elif ch == "(":
                    depth += 1
                elif ch == ")":
                    depth -= 1
                    if depth == 0:
                        yield text[m.start():i + 1]
                        pos = i + 1
                        break
            i += 1
        else:
            return


def strict_bucket(lang_tag: str) -> str | None:
    """Mirror AudioLocale.strictBucket in AudioPlayer.kt."""
    lower = (lang_tag or "").lower()
    if lower.startswith("zh-hk") or lower.startswith("zh-hant-hk") or lower.startswith("yue"):
        return "yue"
    if lower.startswith("zh-tw") or lower.startswith("zh-hant-tw"):
        return "cmn-tw"
    if (
        lower.startswith("zh-cn")
        or lower.startswith("zh-hans-cn")
        or lower.startswith("cmn")
        or lower.startswith("zh-sg")
    ):
        return "cmn"
    return None


def check_structured_blocks(path: Path, stats: dict[str, int]) -> list[str]:
    """Validate explicit clipId fields/positional args across content blocks."""
    text = path.read_text(encoding="utf-8")
    errors: list[str] = []

    for block in iter_call_blocks(text, "ChatEpisode"):
        stats["episodes"] += 1
        ep_m = re.search(r'episodeId\s*=\s*"([^"]+)"', block)
        ep_id = ep_m.group(1) if ep_m else "<unknown>"
        for field in ("turn1ClipId", "turn2ClipId", "bridgeTurn1ClipId", "bridgeTurn2ClipId"):
            hits = re.findall(rf'\b{field}\s*=\s*"([^"]+)"', block)
            if len(hits) != 2:
                errors.append(
                    f"{path.name} [{ep_id}]: expected 2 {field} assignments (canto+mando), found {len(hits)}"
                )

    for block in iter_call_blocks(text, "StoryParagraph"):
        stats["story_paragraphs"] += 1
        pid_m = re.search(r'paragraphId\s*=\s*"([^"]+)"', block)
        if pid_m:
            pid = pid_m.group(1)
        else:
            first = re.search(r'StoryParagraph\s*\(\s*"([^"]+)"', block)
            pid = first.group(1) if first else "<unknown>"
        named_canto = re.findall(r'\bcantoClipId\s*=\s*"([^"]+)"', block)
        named_mando = re.findall(r'\bmandoClipId\s*=\s*"([^"]+)"', block)
        pos_hits = POS_CLIP_RE.findall(block)
        if named_canto or named_mando:
            if len(named_canto) != 1 or len(named_mando) != 1:
                errors.append(
                    f"{path.name} [{pid}]: expected named cantoClipId + mandoClipId, "
                    f"found canto={len(named_canto)} mando={len(named_mando)}"
                )
        else:
            if len(pos_hits) != 2:
                errors.append(
                    f"{path.name} [{pid}]: expected 2 positional StoryParagraph clipIds (yue+cmn), found {len(pos_hits)}"
                )
        for cid in named_canto + named_mando + pos_hits:
            if not cid:
                errors.append(f"{path.name} [{pid}]: empty StoryParagraph clipId")

    for block in iter_call_blocks(text, "ReviewCardSide"):
        stats["review_sides"] += 1
        named = set(re.findall(r'\bclipId\s*=\s*"([^"]+)"', block))
        pos_hits = set(POS_CLIP_RE.findall(block))
        ids = named | pos_hits
        if len(ids) != 1:
            errors.append(
                f"{path.name}: ReviewCardSide expected exactly 1 clipId, found {len(ids)}: {sorted(ids)[:4]}"
            )

    for block in iter_call_blocks(text, "BridgeSharePayload"):
        stats["share_cards"] += 1
        named = set(re.findall(r'\b(?:cantoClipId|mandoClipId|thirdClipId)\s*=\s*"([^"]+)"', block))
        pos_hits = set(POS_CLIP_RE.findall(block))
        ids = named | pos_hits
        has_third = "thirdLabel" in block or "thirdText" in block
        expected = 3 if has_third else 2
        if len(ids) != expected:
            errors.append(
                f"{path.name}: BridgeSharePayload expected {expected} clipIds"
                f"{' (incl. thirdClipId)' if has_third else ''}, found {len(ids)}: {sorted(ids)[:4]}"
            )

    for block in iter_call_blocks(text, "SoundDrillOption"):
        stats["sound_drill_options"] += 1
        hits = re.findall(r'\bclipId\s*=\s*"([^"]+)"', block)
        if len(hits) != 1 or not hits[0]:
            errors.append(
                f"{path.name}: SoundDrillOption expected exactly 1 explicit clipId, found {len(hits)}"
            )

    return errors


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument(
        "--strict-assets",
        action="store_true",
        help="Fail on any missing asset/coverage gap for all 312 manifest clip IDs",
    )
    args = ap.parse_args()

    errors: list[str] = []
    warnings: list[str] = []

    active_lines = load_active_line_ids()
    print(f"Active release lines: {sorted(active_lines)}")

    # Load all pack clip_ids (active packs only; _archive is historical)
    pack_clip_ids: set[str] = set()
    if PACKS_DIR.exists():
        for pp in sorted(PACKS_DIR.glob("*.json")):
            data = json.loads(pp.read_text(encoding="utf-8"))
            for c in data.get("clips", []):
                pack_clip_ids.add(c["clip_id"])

    # Load live asset manifest clip_ids
    manifest_ids: set[str] = set()
    manifest_files: dict[str, str] = {}
    manifest_records: dict[str, dict] = {}
    duplicates: list[str] = []
    if ASSETS_MANIFEST.exists():
        mdata = json.loads(ASSETS_MANIFEST.read_text(encoding="utf-8"))
        for c in mdata.get("clips", []):
            cid = c["id"]
            if cid in manifest_ids:
                duplicates.append(cid)
            manifest_ids.add(cid)
            manifest_files[cid] = c["file"]
            manifest_records[cid] = c
    if duplicates:
        errors.append(f"audio_manifest.json has duplicate clip IDs: {sorted(set(duplicates))[:6]}")

    stats = {k: 0 for k in EXPECTED_COUNTS}
    direct_ids: set[str] = set()
    file_stats: list[tuple[str, int, int, int]] = []

    # 1) Structured block + explicit clipId checks across all content files
    for fname in ALL_CONTENT_FILES:
        path = DATA_DIR / fname
        if not path.exists():
            errors.append(f"Missing Kotlin content file: {path}")
            continue
        errors.extend(check_structured_blocks(path, stats))
        text = path.read_text(encoding="utf-8")
        named = set(CLIP_ID_RE.findall(text))
        pos = set(POS_CLIP_RE.findall(text))
        direct_ids |= named | pos
        file_stats.append((fname, len(named), len(pos - named), len(named | pos)))

    for key, expected in EXPECTED_COUNTS.items():
        if stats[key] != expected:
            errors.append(f"Expected {expected} {key} across content files, found {stats[key]}")
    print(
        "Structured content: "
        f"{stats['episodes']} ChatEpisodes, {stats['story_paragraphs']} StoryParagraphs, "
        f"{stats['review_sides']} ReviewCardSides, {stats['share_cards']} BridgeSharePayloads, "
        f"{stats['sound_drill_options']} SoundDrillOptions"
    )

    # 2) Forward pack checks for Lines 2-5 named clipIds (unchanged contract)
    for line_id, fname in LINE_FILES.items():
        path = DATA_DIR / fname
        if not path.exists():
            continue
        text = path.read_text(encoding="utf-8")
        named = set(CLIP_ID_RE.findall(text))
        pos = set(POS_CLIP_RE.findall(text)) - named
        missing_in_packs = sorted(named - pack_clip_ids)
        pos_missing = sorted(pos - pack_clip_ids)
        if missing_in_packs:
            errors.append(
                f"{fname}: {len(missing_in_packs)} named episode/TriBridge clipIds missing from "
                f"tools/content_factory/packs/: {missing_in_packs[:6]}"
            )
        if pos_missing and line_id not in active_lines:
            warnings.append(
                f"{fname}: {len(pos_missing)} story/card/review clipIds awaiting pack expansion "
                f"before flipping {line_id} active"
            )
        print(
            f"  {fname} ({line_id}): {len(named)} named + {len(pos)} positional clipIds | "
            f"active={line_id in active_lines} | missing_in_packs={len(missing_in_packs)}"
        )

    # 3) Asset checks for every explicit content reference
    referenced_missing_manifest = sorted(direct_ids - manifest_ids)
    referenced_missing_files = sorted(
        cid for cid in direct_ids
        if cid in manifest_files and not (ASSETS_DIR / manifest_files[cid]).is_file()
    )
    if referenced_missing_manifest:
        errors.append(
            f"Active content references {len(referenced_missing_manifest)} clipIds missing from "
            f"audio_manifest.json: {referenced_missing_manifest[:8]}"
        )
    if referenced_missing_files:
        errors.append(
            f"Active content references {len(referenced_missing_files)} clipIds whose .ogg files are "
            f"missing on disk: {referenced_missing_files[:8]}"
        )

    # 4) Coverage of ALL manifest clip IDs by active content
    alias_covered: dict[str, str] = {}
    for alias, canonical in ALIAS_CLIP_IDS.items():
        if alias not in manifest_ids:
            errors.append(f"Documented alias clipId '{alias}' missing from audio_manifest.json")
            continue
        if canonical not in manifest_ids:
            errors.append(f"Alias target '{canonical}' (for '{alias}') missing from audio_manifest.json")
            continue
        if manifest_files[alias] != manifest_files[canonical]:
            errors.append(
                f"Alias '{alias}' shares no asset with '{canonical}': "
                f"{manifest_files[alias]} vs {manifest_files[canonical]}"
            )
            continue
        if canonical not in direct_ids:
            errors.append(
                f"Alias target '{canonical}' must be explicitly referenced by active content"
            )
            continue
        if alias not in direct_ids:
            alias_covered[alias] = canonical

    # Legacy ep_01 onboarding clips: resolve uniquely by bucket+text from a literal in main Kotlin.
    all_kotlin_src = "\n".join(
        p.read_text(encoding="utf-8") for p in sorted(MAIN_KOTLIN_DIR.rglob("*.kt"))
    )
    bucket_text_index: dict[tuple[str, str], list[str]] = {}
    for rec in manifest_records.values():
        bucket = strict_bucket(rec.get("lang", ""))
        text = (rec.get("text") or "").strip()
        if bucket and text:
            bucket_text_index.setdefault((bucket, text), []).append(rec["id"])

    legacy_covered: set[str] = set()
    for cid in LEGACY_ONBOARDING_TEXT_IDS:
        if cid not in manifest_ids:
            msg = f"Legacy onboarding clipId '{cid}' missing from audio_manifest.json"
            if args.strict_assets:
                errors.append(msg)
            else:
                warnings.append(msg)
            continue
        rec = manifest_records[cid]
        bucket = strict_bucket(rec.get("lang", ""))
        text = (rec.get("text") or "").strip()
        matches = bucket_text_index.get((bucket, text), []) if bucket and text else []
        resolved_ok = matches == [cid] or (cid in matches and len(matches) == 1)
        literal_ok = f'"{text}"' in all_kotlin_src
        file_ok = (ASSETS_DIR / manifest_files[cid]).is_file()
        if cid in direct_ids:
            continue  # explicitly referenced; no legacy exception needed
        if not (resolved_ok and literal_ok and file_ok):
            msg = (
                f"Legacy onboarding clipId '{cid}' failed text-resolution checks: "
                f"unique_bucket_text={resolved_ok} kotlin_literal={literal_ok} file_present={file_ok}"
            )
            if args.strict_assets:
                errors.append(msg)
            else:
                warnings.append(msg)
            continue
        legacy_covered.add(cid)

    covered = direct_ids | set(alias_covered) | legacy_covered
    uncovered = sorted(manifest_ids - covered)
    if uncovered:
        msg = (
            f"{len(uncovered)} of {len(manifest_ids)} manifest clip IDs are not covered by active "
            f"content: {uncovered[:10]}"
        )
        if args.strict_assets:
            errors.append(msg)
        else:
            warnings.append(msg)

    # Strict mode also requires every manifest asset file to exist on disk.
    if args.strict_assets:
        missing_manifest_files = sorted(
            cid for cid in manifest_ids if not (ASSETS_DIR / manifest_files[cid]).is_file()
        )
        if missing_manifest_files:
            errors.append(
                f"{len(missing_manifest_files)} manifest clipIds have missing .ogg files on disk: "
                f"{missing_manifest_files[:8]}"
            )

    print(
        f"Coverage: {len(direct_ids)} direct + {len(legacy_covered)} legacy-onboarding-text + "
        f"{len(alias_covered)} alias = {len(covered)}/{len(manifest_ids)} manifest clip IDs"
    )
    if alias_covered:
        print(
            "  alias: "
            + ", ".join(f"{a} -> {c}" for a, c in sorted(alias_covered.items()))
        )
    if legacy_covered:
        print(f"  legacy onboarding text-resolved: {sorted(legacy_covered)}")
    print(
        "Explicit clip IDs by file: "
        + "; ".join(
            f"{fname}={union} ({named} named + {pos_only} positional-only)"
            for fname, named, pos_only, union in file_stats
        )
    )

    for w in warnings:
        print(f"  WARN: {w}")
    for e in errors:
        print(f"  ERROR: {e}", file=sys.stderr)

    if errors:
        return 1
    print(
        "OK: Kotlin <-> Content Factory sync passed "
        f"({len(direct_ids)} explicit content clipIds verified, "
        f"{len(covered)}/{len(manifest_ids)} manifest IDs covered, "
        f"{len(pack_clip_ids)} total pack entries)"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
