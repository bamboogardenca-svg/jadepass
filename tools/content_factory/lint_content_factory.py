#!/usr/bin/env python3
"""Lint JadePass Content Factory anchors and packs against executable lexicon rules."""
from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path

FACTORY_DIR = Path(__file__).resolve().parent
ANCHORS_FILE = FACTORY_DIR / "anchors.json"
RULES_FILE = FACTORY_DIR / "lexicon_rules.json"
PACKS_DIR = FACTORY_DIR / "packs"
SAFE_FILE_RE = re.compile(r"^[a-zA-Z0-9._-]+\.ogg$")
PINYIN_BRACE_RE = re.compile(r"\{[a-zA-Z]+[1-5]?\}")


def lint_anchors(anchors_data: dict, rules: dict) -> tuple[list[str], list[str]]:
    errors: list[str] = []
    warnings: list[str] = []
    deny_list = anchors_data.get("polyphone_deny_list", [])
    forbidden_yue = anchors_data.get("cantonese_forbidden_openers", [])
    seen_ids: set[str] = set()

    for anchor in anchors_data.get("anchors", []):
        sid = anchor.get("speaker_id", "")
        if not sid or sid in seen_ids:
            errors.append(f"anchors.json: duplicate or empty speaker_id '{sid}'")
            continue
        seen_ids.add(sid)

        prompt = anchor.get("prompt_text", "")
        ctrl = anchor.get("control_prefix", "")
        legacy = bool(anchor.get("legacy_locked", False))
        lang = anchor.get("lang", "")

        if ctrl and ctrl.endswith(" "):
            errors.append(f"anchor {sid}: control_prefix has trailing space")
        if prompt.startswith(" "):
            errors.append(f"anchor {sid}: prompt_text has leading space")

        if not legacy:
            for word in deny_list:
                if word in prompt:
                    errors.append(
                        f"anchor {sid}: prompt_text contains polyphone '{word}' from deny-list"
                    )
            if lang == "zh-HK":
                for opener in forbidden_yue:
                    if opener in prompt:
                        errors.append(
                            f"anchor {sid}: Cantonese anchor contains Mandarin-shared opener '{opener}'"
                        )

        plan_b = " ".join(anchor.get("plan_b", [])).lower()
        if "s2-pro" in plan_b and "not self-hosted" not in plan_b:
            errors.append(f"anchor {sid}: plan_b references s2-pro without paid-API license guard")
        for exc in rules.get("excluded_sources", []):
            if exc in plan_b:
                errors.append(f"anchor {sid}: plan_b mentions excluded source '{exc}'")

    return errors, warnings


def lint_pack(pack_path: Path, rules: dict, known_speakers: set[str]) -> tuple[list[str], list[str], int]:
    errors: list[str] = []
    warnings: list[str] = []
    data = json.loads(pack_path.read_text(encoding="utf-8"))
    clips = data.get("clips", [])
    seen_ids: set[str] = set()
    seen_files: set[str] = set()
    stage_res = [re.compile(p, re.IGNORECASE) for p in rules.get("stage_direction_patterns", [])]
    slang_allowlist = {
        (item.get("clip_id"), item.get("term"))
        for item in rules.get("slang_warning_allowlist", [])
    }

    for c in clips:
        cid = c.get("clip_id", "")
        fname = c.get("file", "")
        lang = c.get("lang", "")
        speaker = c.get("speaker_id", "")
        synth = c.get("synth_text", "")
        norm = c.get("normalize", True)

        if not cid or cid in seen_ids:
            errors.append(f"{pack_path.name}: duplicate/empty clip_id '{cid}'")
        seen_ids.add(cid)

        if not SAFE_FILE_RE.match(fname) or ".." in fname:
            errors.append(f"{pack_path.name} [{cid}]: unsafe filename '{fname}'")
        if fname in seen_files:
            errors.append(f"{pack_path.name} [{cid}]: duplicate filename '{fname}'")
        seen_files.add(fname)

        if speaker not in known_speakers:
            errors.append(f"{pack_path.name} [{cid}]: unknown speaker_id '{speaker}'")

        if not synth.strip():
            errors.append(f"{pack_path.name} [{cid}]: empty synth_text")

        for rx in stage_res:
            if rx.search(synth):
                errors.append(f"{pack_path.name} [{cid}]: stage direction found in synth_text '{synth}'")

        has_braces = bool(PINYIN_BRACE_RE.search(synth))
        if rules.get("require_normalize_false_when_pinyin_braces", True) and has_braces and norm:
            errors.append(f"{pack_path.name} [{cid}]: synth_text uses {{pinyin}} braces but normalize=True")

        # Exact synth overrides (e.g. 八一二四 -> {ba1}{yao1}{er4}{si4})
        for ov in rules.get("exact_synth_overrides", []):
            if ov["pattern"] in synth:
                errors.append(
                    f"{pack_path.name} [{cid}]: '{ov['pattern']}' must be replaced with '{ov['required_replacement']}' ({ov['note']})"
                )
            if ov["required_replacement"] in synth and norm != ov["required_normalize"]:
                errors.append(
                    f"{pack_path.name} [{cid}]: '{ov['required_replacement']}' requires normalize={ov['required_normalize']}"
                )

        # Taiwan Guoyu overrides
        if lang == "zh-TW":
            for tw in rules.get("tw_reading_overrides", []):
                term = tw["term"]
                if term in synth and tw["override"] not in synth:
                    errors.append(
                        f"{pack_path.name} [{cid}]: zh-TW clip contains '{term}' without override '{tw['override']}' ({tw['note']})"
                    )

        # Slang expansions
        for sl in rules.get("slang_expansions", []):
            term = sl["term"]
            if term in synth:
                if sl.get("warn_only"):
                    if (cid, term) in slang_allowlist:
                        continue
                    warnings.append(f"{pack_path.name} [{cid}]: slang '{term}' — {sl['note']}")
                else:
                    errors.append(
                        f"{pack_path.name} [{cid}]: slang '{term}' must expand to '{sl['replacement']}' in synth_text"
                    )

        # Cantonese homograph advisories
        if lang == "zh-HK":
            for hm in rules.get("cantonese_homograph_warnings", []):
                if hm["term"] in synth and not c.get("qa_note"):
                    warnings.append(f"{pack_path.name} [{cid}]: Cantonese homograph '{hm['term']}' — {hm['note']}")

    return errors, warnings, len(clips)


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--strict-warnings", action="store_true")
    args = ap.parse_args()

    anchors_data = json.loads(ANCHORS_FILE.read_text(encoding="utf-8"))
    rules = json.loads(RULES_FILE.read_text(encoding="utf-8"))
    known_speakers = {a["speaker_id"] for a in anchors_data.get("anchors", [])}

    all_errors: list[str] = []
    all_warnings: list[str] = []

    a_err, a_warn = lint_anchors(anchors_data, rules)
    all_errors.extend(a_err)
    all_warnings.extend(a_warn)

    total_clips = 0
    pack_files = sorted(PACKS_DIR.glob("*.json")) if PACKS_DIR.exists() else []
    for pp in pack_files:
        p_err, p_warn, count = lint_pack(pp, rules, known_speakers)
        all_errors.extend(p_err)
        all_warnings.extend(p_warn)
        total_clips += count
        print(f"Pack {pp.name}: {count} clips checked ({len(p_err)} errors, {len(p_warn)} warnings)")

    print(
        f"Lint summary: {len(known_speakers)} anchors, {len(pack_files)} packs, "
        f"{total_clips} clips | {len(all_errors)} errors, {len(all_warnings)} warnings"
    )
    for w in all_warnings:
        print(f"  WARN: {w}")
    for e in all_errors:
        print(f"  ERROR: {e}", file=sys.stderr)

    if all_errors or (args.strict_warnings and all_warnings):
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
