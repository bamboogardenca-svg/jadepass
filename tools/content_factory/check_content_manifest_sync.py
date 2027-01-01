#!/usr/bin/env python3
"""Check Kotlin content text / pinyin / speaker sync against the bundled audio manifest.

Read-only audit for Wave A A1.1 tracked fixes:
1. Parses `tools/build_audio/audio_manifest.json` (clip id -> text / speaker_id / lang).
2. Parses `ChatEpisode` blocks in `Line2Content.kt` .. `Line5Content.kt` and `SeedContent.kt`.
3. Verifies the tracked clip-bearing text / pinyin / speaker fields match the manifest and
   the expected reading strings (ep09 bridge, ep18 speaker IDs + cin4*2 note, ep20 TW bridge,
   ep22 扣一/八八, ep24 wó kǎolǜ, SeedContent ep03 bridge).
4. Rejects stale strings: `扣1，88`, `扣1`, `谢谢惠顾` / `惠顾` in Line 2, `跨城玩` in the TW
   ep20 bridge, `M2_male_clear` on ep18, `wǒ kǎolǜ`, `fat6 cin2`.
5. Allows explicitly documented intentional differences:
   - TTS expansions (666 -> 六六六, 88 -> 八八, 886 -> 八八六)
   - punctuation / whitespace differences
   - dialect-mirror previews that are not clip-bearing (documented allowlist below)
   - pre-existing, non-tracked drift reported as warnings (never silently fixed here)

Exits 0 only when every tracked check passes and no stale string remains.
"""
from __future__ import annotations

import json
import re
import sys
import unicodedata
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
MANIFEST_PATH = ROOT / "tools/build_audio/audio_manifest.json"
DATA_DIR = ROOT / "app/src/main/kotlin/app/jadepass/data"
LINE_FILES = ["Line2Content.kt", "Line3Content.kt", "Line4Content.kt", "Line5Content.kt"]
CONTENT_FILES = LINE_FILES + ["SeedContent.kt"]

# Explicit intentional TTS expansions: digit slang is spoken as Hanzi in audio/manifest.
TTS_EXPANSIONS = {
    "886": "八八六",
    "666": "六六六",
    "88": "八八",
}

# Documented non-clip dialect-mirror previews (learners see these as bridge quotes, not audio).
# (file, episode, lesson, field) -> reason
DIALECT_MIRRORS = {
    ("Line4Content.kt", "ep_20", "mando", "bridgeTurn2"):
        "Cantonese-mirror bridge preview paraphrases ep20_t2_yue audio (audio keeps 跨城玩; "
        "the TW audio clip ep20_t2_tw omits it and is checked separately).",
}

# Pre-existing, non-tracked drift that is outside A1.1's tracked fix list. Reported as warnings.
UNTRACKED_DRIFT_ALLOWLIST = {
    ("Line4Content.kt", "ep_20", "mando", "turn1", "ep20_t1_tw"):
        "Pre-existing margin wording (Kotlin 拍支影片 vs audio 拍個影片); not in A1.1 tracked fixes.",
}

BS = chr(92)


def normalize_for_compare(text: str) -> str:
    """Apply explicit TTS expansions, then drop punctuation / symbols / whitespace."""
    out = text
    for spoken, hanzi in TTS_EXPANSIONS.items():
        out = out.replace(spoken, hanzi)
    return "".join(
        ch for ch in out
        if unicodedata.category(ch)[0] not in ("P", "S", "Z") and not ch.isspace()
    )


def read_kotlin_string(src: str, i: int) -> tuple[str, int]:
    """Read a double-quoted Kotlin string starting at src[i] == '\"'."""
    assert src[i] == '"'
    chars: list[str] = []
    i += 1
    while i < len(src):
        ch = src[i]
        if ch == BS:
            chars.append(src[i:i + 2])
            i += 2
        elif ch == '"':
            i += 1
            break
        else:
            chars.append(ch)
            i += 1
    raw = "".join(chars)
    raw = raw.replace(BS + '"', '"').replace(BS + "n", chr(10)).replace(BS + BS, BS)
    return raw, i


def find_string_field(block: str, name: str) -> str | None:
    m = re.search(r"\b" + re.escape(name) + r'\s*=\s*"', block)
    if not m:
        return None
    value, _ = read_kotlin_string(block, m.end() - 1)
    return value


def find_bridge_preview(block: str, name: str) -> list[str] | None:
    """Return [text, reading, shiftSummary, langTag] for BridgePreview(...)."""
    m = re.search(r"\b" + re.escape(name) + r"\s*=\s*BridgePreview\(", block)
    if not m:
        return None
    i = m.end()
    args: list[str] = []
    while i < len(block):
        while i < len(block) and block[i] in " \t\r\n,":
            i += 1
        if i >= len(block):
            break
        if block[i] == ")":
            break
        if block[i] == '"':
            value, i = read_kotlin_string(block, i)
            args.append(value)
        else:
            j = i
            while j < len(block) and block[j] not in ",)":
                j += 1
            args.append(block[i:j].strip())
            i = j
    return args


def parse_episodes(files: list[str]) -> dict[tuple[str, str], dict]:
    """Parse ChatEpisode blocks into { (filename, episodeId): {episodeSpeaker, canto, mando} }."""
    episodes: dict[tuple[str, str], dict] = {}
    for fname in files:
        path = DATA_DIR / fname
        if not path.exists():
            continue
        text = path.read_text(encoding="utf-8")
        for part in text.split("ChatEpisode(")[1:]:
            ep_id = find_string_field(part, "episodeId")
            if not ep_id:
                continue
            ep_speaker_match = re.search(
                r'lineId\s*=\s*"[^"]+",\s*speakerId\s*=\s*"([^"]+)"', part
            )
            ep_speaker = ep_speaker_match.group(1) if ep_speaker_match else None
            canto_m = re.search(r"\n\s*canto\s*=\s*ChatLessonData\(", part)
            mando_m = re.search(r"\n\s*mando\s*=\s*ChatLessonData\(", part)
            lessons: dict[str, str] = {}
            if canto_m and mando_m and canto_m.start() < mando_m.start():
                lessons["canto"] = part[canto_m.start():mando_m.start()]
                lessons["mando"] = part[mando_m.start():]
            elif canto_m:
                lessons["canto"] = part[canto_m.start():]
            elif mando_m:
                lessons["mando"] = part[mando_m.start():]
            episodes[(fname, ep_id)] = {
                "episodeSpeaker": ep_speaker,
                "rawBlock": part,
                "lessons": lessons,
            }
    return episodes


def build_lesson_fields(block: str) -> dict:
    fields: dict = {}
    for turn in ("1", "2"):
        fields[f"turn{turn}Tts"] = find_string_field(block, f"turn{turn}Tts")
        fields[f"turn{turn}Reading"] = find_string_field(block, f"turn{turn}Reading")
        fields[f"turn{turn}ClipId"] = find_string_field(block, f"turn{turn}ClipId")
        fields[f"turn{turn}SpeakerId"] = find_string_field(block, f"turn{turn}SpeakerId")
        fields[f"bridgeTurn{turn}"] = find_bridge_preview(block, f"bridgeTurn{turn}")
        fields[f"bridgeTurn{turn}ClipId"] = find_string_field(block, f"bridgeTurn{turn}ClipId")
    return fields


class Report:
    def __init__(self) -> None:
        self.errors: list[str] = []
        self.warnings: list[str] = []
        self.tracked_checks = 0
        self.sweep_fields = 0
        self.exceptions: list[str] = []

    def expect(self, condition: bool, message: str) -> None:
        self.tracked_checks += 1
        if not condition:
            self.errors.append(message)

    def expect_eq(self, actual, expected, label: str) -> None:
        self.tracked_checks += 1
        if actual != expected:
            self.errors.append(f"{label}: expected {expected!r}, got {actual!r}")


def clip_text_matches(manifest_clip: dict, kotlin_text: str | None) -> bool:
    if kotlin_text is None:
        return False
    return normalize_for_compare(kotlin_text) == normalize_for_compare(manifest_clip.get("text", ""))


def main() -> int:
    report = Report()
    if not MANIFEST_PATH.exists():
        print(f"ERROR: missing manifest {MANIFEST_PATH}", file=sys.stderr)
        return 1
    manifest_clips = {
        c["id"]: c
        for c in json.loads(MANIFEST_PATH.read_text(encoding="utf-8")).get("clips", [])
    }
    if not manifest_clips:
        print("ERROR: manifest has no clips", file=sys.stderr)
        return 1

    raw_files = {
        fname: (DATA_DIR / fname).read_text(encoding="utf-8")
        for fname in CONTENT_FILES
        if (DATA_DIR / fname).exists()
    }
    episodes = parse_episodes(CONTENT_FILES)

    def lesson(fname: str, ep_id: str, which: str) -> dict:
        ep = episodes.get((fname, ep_id))
        if not ep or which not in ep["lessons"]:
            report.errors.append(f"Missing episode/lesson {fname} {ep_id} {which}")
            return build_lesson_fields("")
        return build_lesson_fields(ep["lessons"][which])

    # -------- 1) Tracked sync checks (A1.1) --------
    # ep09: bridgeTurn2 + Mando turn2 must match manifest ep09_t2_cmn and its pinyin.
    ep09_reading = "xíng, suàn nǐ shíbā kuài ba, ná hǎo a!"
    c = lesson("Line2Content.kt", "ep_09", "canto")
    m = lesson("Line2Content.kt", "ep_09", "mando")
    clip = manifest_clips.get("ep09_t2_cmn", {})
    report.expect(
        clip_text_matches(clip, c["bridgeTurn2"][0] if c["bridgeTurn2"] else None),
        f"ep09 canto.bridgeTurn2 text != ep09_t2_cmn manifest text "
        f"(Kotlin={c['bridgeTurn2'][0] if c['bridgeTurn2'] else None!r}, manifest={clip.get('text')!r})",
    )
    report.expect_eq(c["bridgeTurn2"][1] if c["bridgeTurn2"] else None, ep09_reading, "ep09 canto.bridgeTurn2 reading")
    report.expect(
        "惠顾" not in (c["bridgeTurn2"][2] if c["bridgeTurn2"] else ""),
        "ep09 canto.bridgeTurn2 shiftSummary still mentions 惠顾",
    )
    report.expect(
        clip_text_matches(clip, m["turn2Tts"]),
        f"ep09 mando.turn2Tts != ep09_t2_cmn manifest text "
        f"(Kotlin={m['turn2Tts']!r}, manifest={clip.get('text')!r})",
    )
    report.expect_eq(m["turn2Reading"], ep09_reading, "ep09 mando.turn2Reading")

    # ep18: speaker IDs (episode, Mando turns; Canto stays A1_male_clear) + cin4*2 note.
    ep18 = episodes.get(("Line4Content.kt", "ep_18"), {})
    c18 = lesson("Line4Content.kt", "ep_18", "canto")
    m18 = lesson("Line4Content.kt", "ep_18", "mando")
    report.expect_eq(ep18.get("episodeSpeaker"), "T1_xiao_lin", "ep18 episode speakerId")
    report.expect_eq(m18["turn1SpeakerId"], manifest_clips.get("ep18_t1_tw", {}).get("speaker_id"), "ep18 mando.turn1SpeakerId vs ep18_t1_tw")
    report.expect_eq(m18["turn2SpeakerId"], manifest_clips.get("ep18_t2_tw", {}).get("speaker_id"), "ep18 mando.turn2SpeakerId vs ep18_t2_tw")
    report.expect_eq(c18["turn1SpeakerId"], manifest_clips.get("ep18_t1_yue", {}).get("speaker_id"), "ep18 canto.turn1SpeakerId vs ep18_t1_yue")
    report.expect_eq(c18["turn2SpeakerId"], manifest_clips.get("ep18_t2_yue", {}).get("speaker_id"), "ep18 canto.turn2SpeakerId vs ep18_t2_yue")
    report.expect(
        "M2_male_clear" not in ep18.get("rawBlock", ""),
        "ep18 still contains M2_male_clear",
    )
    report.expect(
        clip_text_matches(manifest_clips.get("ep18_t2_yue", {}), c18["turn2Tts"]),
        "ep18 canto.turn2Tts != ep18_t2_yue manifest text",
    )
    report.expect(
        "fat6 cin4*2" in (c18["turn2Reading"] or ""),
        f"ep18 canto.turn2Reading missing 'fat6 cin4*2' (got {c18['turn2Reading']!r})",
    )
    b18 = c18["bridgeTurn2"] or ["", "", "", ""]
    report.expect(
        clip_text_matches(manifest_clips.get("ep18_t2_tw", {}), b18[0]),
        "ep18 canto.bridgeTurn2 text != ep18_t2_tw manifest text",
    )
    report.expect("cin4*2" in b18[2], f"ep18 TW bridge gloss missing cin4*2 note (got {b18[2]!r})")
    report.expect(
        "fáqián (cin4*2)" in b18[2],
        f"ep18 TW bridge gloss missing 'fáqián (cin4*2)' (got {b18[2]!r})",
    )

    # ep20: keep Canto turn2 (ep20_t2_yue, with 跨城玩) and change ONLY the TW bridge (ep20_t2_tw).
    ep20_reading = "búhuì! xiàcì yìqǐ qù Shēnzhèn gēn Xiānggǎng wán!"
    c20 = lesson("Line4Content.kt", "ep_20", "canto")
    m20 = lesson("Line4Content.kt", "ep_20", "mando")
    report.expect(
        clip_text_matches(manifest_clips.get("ep20_t2_yue", {}), c20["turn2Tts"]),
        "ep20 canto.turn2Tts != ep20_t2_yue manifest text (跨城玩 Canto line must stay synced to audio)",
    )
    report.expect(
        "跨城玩" in (c20["turn2Tts"] or ""),
        "ep20 canto.turn2Tts lost 跨城玩 (should match ep20_t2_yue audio)",
    )
    b20 = c20["bridgeTurn2"] or ["", "", "", ""]
    report.expect(
        clip_text_matches(manifest_clips.get("ep20_t2_tw", {}), b20[0]),
        f"ep20 TW bridge text != ep20_t2_tw manifest text (Kotlin={b20[0]!r})",
    )
    report.expect_eq(b20[1], ep20_reading, "ep20 canto.bridgeTurn2 TW reading")
    report.expect("跨城玩" not in b20[0] and "跨城玩" not in b20[2], "ep20 TW bridge still contains 跨城玩")
    report.expect("kuàchéng" not in b20[1], "ep20 TW bridge reading still contains kuàchéng")
    report.expect(
        clip_text_matches(manifest_clips.get("ep20_t2_tw", {}), m20["turn2Tts"]),
        "ep20 mando.turn2Tts != ep20_t2_tw manifest text",
    )

    # ep22: 扣一，八八 in bridgeTurn2 + Mando turn2, gloss 扣一.
    ep22_reading = "jīnwǎn yuē ma? xíng jiù kòu yī, bābā!"
    c22 = lesson("Line5Content.kt", "ep_22", "canto")
    m22 = lesson("Line5Content.kt", "ep_22", "mando")
    b22 = c22["bridgeTurn2"] or ["", "", "", ""]
    report.expect(
        clip_text_matches(manifest_clips.get("ep22_t2_cmn", {}), b22[0]),
        f"ep22 canto.bridgeTurn2 text != ep22_t2_cmn manifest text (Kotlin={b22[0]!r})",
    )
    report.expect_eq(b22[1], ep22_reading, "ep22 canto.bridgeTurn2 reading")
    report.expect("扣一" in b22[2] and "扣1" not in b22[2], f"ep22 bridge gloss should say 扣一, got {b22[2]!r}")
    report.expect(
        clip_text_matches(manifest_clips.get("ep22_t2_cmn", {}), m22["turn2Tts"]),
        f"ep22 mando.turn2Tts != ep22_t2_cmn manifest text (Kotlin={m22['turn2Tts']!r})",
    )
    report.expect_eq(m22["turn2Reading"], ep22_reading, "ep22 mando.turn2Reading")

    # ep24: wó kǎolǜ (3+3 sandhi) in Mando bridge gloss + reply reading.
    c24 = lesson("Line5Content.kt", "ep_24", "canto")
    m24_block = episodes.get(("Line5Content.kt", "ep_24"), {}).get("lessons", {}).get("mando", "")
    b24 = c24["bridgeTurn1"] or ["", "", "", ""]
    report.expect(
        clip_text_matches(manifest_clips.get("ep24_t1_cmn", {}), b24[0]),
        "ep24 canto.bridgeTurn1 text != ep24_t1_cmn manifest text",
    )
    report.expect(
        "wó kǎolǜ" in b24[2] and "wǒ kǎolǜ" not in b24[2],
        f"ep24 bridgeTurn1 gloss should use wó kǎolǜ, got {b24[2]!r}",
    )
    try_opt = re.search(
        r'ChatReplyOption\(\s*"think"\s*,\s*"((?:[^"\\]|\\.)*)"\s*,\s*"((?:[^"\\]|\\.)*)"\s*,\s*"((?:[^"\\]|\\.)*)"',
        m24_block,
    )
    think_reading = try_opt.group(3) if try_opt else None
    report.expect(
        think_reading is not None and "wó kǎolǜ" in think_reading and "wǒ kǎolǜ" not in think_reading,
        f"ep24 Mando 'think' reply reading should use wó kǎolǜ, got {think_reading!r}",
    )

    # SeedContent Line 1 ep03 bridge (kept synced to manifest).
    if ("SeedContent.kt", "ep_03") in episodes:
        c03 = lesson("SeedContent.kt", "ep_03", "canto")
        m03 = lesson("SeedContent.kt", "ep_03", "mando")
        report.expect(
            clip_text_matches(manifest_clips.get("ep03_t2_cmn_bridge", {}), c03["bridgeTurn2"][0] if c03["bridgeTurn2"] else None),
            "SeedContent ep03 canto.bridgeTurn2 text != ep03_t2_cmn_bridge manifest text",
        )
        report.expect(
            clip_text_matches(manifest_clips.get("ep03_t2_cmn_bridge", {}), m03["turn2Tts"]),
            "SeedContent ep03 mando.turn2Tts != ep03_t2_cmn_bridge manifest text",
        )
        report.expect(
            clip_text_matches(manifest_clips.get("ep03_t2_yue", {}), c03["turn2Tts"]),
            "SeedContent ep03 canto.turn2Tts != ep03_t2_yue manifest text",
        )

    # -------- 2) Clip-bearing text sweep across all parsed episodes --------
    for (fname, ep_id), ep in episodes.items():
        for which, block in ep["lessons"].items():
            fields = build_lesson_fields(block)
            for turn in ("1", "2"):
                clip_id = fields[f"turn{turn}ClipId"]
                if not clip_id:
                    continue
                report.sweep_fields += 1
                clip = manifest_clips.get(clip_id)
                if clip is None:
                    report.errors.append(f"{fname} {ep_id} {which} turn{turn}: clipId {clip_id!r} missing from manifest")
                    continue
                if not clip_text_matches(clip, fields[f"turn{turn}Tts"]):
                    key = (fname, ep_id, which, f"turn{turn}", clip_id)
                    msg = (
                        f"{fname} {ep_id} {which} turn{turn} ({clip_id}): Kotlin "
                        f"{fields[f'turn{turn}Tts']!r} vs manifest {clip.get('text')!r}"
                    )
                    if key in UNTRACKED_DRIFT_ALLOWLIST:
                        report.warnings.append(f"pre-existing untracked drift: {msg} — {UNTRACKED_DRIFT_ALLOWLIST[key]}")
                    else:
                        report.errors.append(msg)
                bridge_clip = fields[f"bridgeTurn{turn}ClipId"]
                if bridge_clip:
                    report.sweep_fields += 1
                    bclip = manifest_clips.get(bridge_clip)
                    if bclip is None:
                        report.errors.append(f"{fname} {ep_id} {which} bridgeTurn{turn}: clipId {bridge_clip!r} missing from manifest")
                        continue
                    btext = fields[f"bridgeTurn{turn}"][0] if fields[f"bridgeTurn{turn}"] else None
                    if not clip_text_matches(bclip, btext):
                        key = (fname, ep_id, which, f"bridgeTurn{turn}", bridge_clip)
                        msg = (
                            f"{fname} {ep_id} {which} bridgeTurn{turn} ({bridge_clip}): Kotlin {btext!r} "
                            f"vs manifest {bclip.get('text')!r}"
                        )
                        if key in UNTRACKED_DRIFT_ALLOWLIST:
                            report.warnings.append(f"pre-existing untracked drift: {msg} — {UNTRACKED_DRIFT_ALLOWLIST[key]}")
                        elif (fname, ep_id, which, f"bridgeTurn{turn}") in DIALECT_MIRRORS:
                            report.exceptions.append(
                                f"dialect mirror {ep_id} {which} bridgeTurn{turn} — "
                                f"{DIALECT_MIRRORS[(fname, ep_id, which, f'bridgeTurn{turn}')]}"
                            )
                        else:
                            report.errors.append(msg)

    # -------- 3) Stale-string rejection --------
    stale_rules = [
        ("扣1，88", CONTENT_FILES),
        ("扣1", ["Line5Content.kt"]),
        ("谢谢惠顾", ["Line2Content.kt"]),
        ("惠顾", ["Line2Content.kt"]),
        ("wǒ kǎolǜ", CONTENT_FILES),
        ("fat6 cin2", CONTENT_FILES),
    ]
    stale_hits = 0
    for token, files in stale_rules:
        for fname in files:
            if token in raw_files.get(fname, ""):
                stale_hits += 1
                report.errors.append(f"stale token {token!r} still present in {fname}")

    # ep18 M2_male_clear (episode or lesson speaker IDs)
    ep18_raw = episodes.get(("Line4Content.kt", "ep_18"), {}).get("rawBlock", "")
    if "M2_male_clear" in ep18_raw:
        stale_hits += 1
        report.errors.append("stale speaker M2_male_clear still present in Line4Content.kt ep_18")

    # TW ep20 bridge 跨城玩 (the Canto ep20_t2_yue line legitimately keeps it)
    if "跨城玩" in b20[0] or "跨城玩" in b20[2] or "kuàchéng" in b20[1]:
        stale_hits += 1
        report.errors.append("stale 跨城玩/kuàchéng still present in ep20 TW bridge")

    # -------- 4) Summary --------
    print("Content <-> audio manifest sync check")
    print(f"  manifest: {len(manifest_clips)} clip IDs from {MANIFEST_PATH.relative_to(ROOT).as_posix()}")
    print(f"  parsed: {len(episodes)} ChatEpisode blocks across {len(raw_files)} Kotlin content files")
    print(f"  tracked checks: {report.tracked_checks} run, {len(report.errors)} failed")
    print(f"  clip-bearing text sweep: {report.sweep_fields} fields; {len(report.exceptions)} documented exception(s)")
    print(f"  stale-string scan: {stale_hits} hit(s)")
    print(
        "  allowed intentional exceptions: TTS expansions "
        + ", ".join(f"{k}→{v}" for k, v in TTS_EXPANSIONS.items())
        + "; punctuation/whitespace; documented dialect mirrors; non-tracked drift warnings"
    )
    for exc in report.exceptions:
        print(f"  NOTE: {exc}")
    for warn in report.warnings:
        print(f"  WARN: {warn}")
    for err in report.errors:
        print(f"  ERROR: {err}", file=sys.stderr)
    if report.errors:
        return 1
    print("OK: Kotlin content is in sync with the bundled audio manifest for all tracked fixes")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
