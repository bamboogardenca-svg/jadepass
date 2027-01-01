#!/usr/bin/env python3
"""Build the full zh-HK Pica re-voice pack (one entry per unique yue ogg + tag probes)."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
MAN = json.loads((ROOT / "tools/build_audio/audio_manifest.json").read_text(encoding="utf-8"))
OUT = ROOT / "tools/build_audio/pica_full/pica_full_2026-12-31.json"

# Legacy clips have no speaker_id in audio_manifest.json (provenance: legacy_v1_1).
# Speaker inferred from content: SeedContent episode speakerId / story narration pattern / Sound Lab.
LEGACY_SPEAKER = {
    "ep01_tea_yue": "A1_male_clear",
    "ep02_t1_yue": "A1_male_clear", "ep02_t2_yue": "A1_male_clear",
    "ep03_t1_yue": "A2_female_news", "ep03_t2_yue": "A2_female_news",
    "ep04_t1_yue": "A1_male_clear", "ep04_t2_yue": "A1_male_clear",
    "ep05_t1_yue": "A1_male_clear", "ep05_t2_yue": "A1_male_clear",
    "l0_baat3": "A1_male_clear", "l0_dip2": "A1_male_clear",
    "l0_nei5": "A1_male_clear", "l0_sik6": "A1_male_clear",
    "story_rt_1_yue": "A2_female_news", "story_rt_3_yue": "A1_male_clear",
}

clips = []
by_file = {}
for c in MAN["clips"]:
    if c["lang"] != "zh-HK":
        continue
    f = c["file"]
    if f in by_file:
        by_file[f]["clip_ids"].append(c["id"])
        continue
    spk = c.get("speaker_id") or LEGACY_SPEAKER.get(c["id"])
    assert spk in ("A1_male_clear", "A2_female_news", "G1_uncle_bo"), (c["id"], spk)
    entry = {
        "clip_id": c["id"],
        "clip_ids": [c["id"]],
        "source_clip_id": c["id"],
        "file": f,
        "lang": "zh-HK",
        "speaker_id": spk,
        "display_text": c["text"].strip(),
        "synth_text": c["text"].strip(),
        "variant": "plain",
        "qa_note": "" if c.get("speaker_id") else "legacy clip: speaker mapped from content",
    }
    by_file[f] = entry
    clips.append(entry)

# Line-1 share cards #1 / #3 Cantonese sides were deferred from the VoxCPM2 closure pass.
for cid, text, note in [
    ("sc_hk_eat_yue", "佢食緊嘢", "Line-1 share card #1 Cantonese side; deferred from VoxCPM2 closure (clipped end)"),
    ("sc_hk_tea_yue", "凍檸茶，走冰！", "Line-1 share card #3 Cantonese side; deferred from VoxCPM2 closure (lead noise / drawn-out)"),
]:
    assert all(c["clip_id"] != cid for c in clips) and f"yue_{cid}.ogg" not in by_file
    e = {
        "clip_id": cid, "clip_ids": [cid], "source_clip_id": cid,
        "file": f"yue_{cid}.ogg", "lang": "zh-HK", "speaker_id": "A1_male_clear",
        "display_text": text, "synth_text": text, "variant": "plain", "qa_note": note,
    }
    by_file[cid] = e
    clips.append(e)

# 燒賣 tuning probes: keep dictionary reading siu1 maai2, retry tag renderings (owner 2026-12-31).
base = next(c for c in clips if c["clip_id"] == "rev_siumaai_yue")
for suffix, synth, note in [
    ("_tag_a", "<|phon_start|>siu<|t1|> maai<|t2|><|phon_end|>",
     "燒賣 tag probe A: full-syllable tag, dictionary siu1 maai2 (re-run)"),
    ("_tag_b", "燒<|phon_start|>maai<|t2|><|phon_end|>",
     "燒賣 tag probe B: tag only changed syllable 賣 maai2"),
]:
    clips.append({
        "clip_id": base["clip_id"] + suffix,
        "clip_ids": [base["clip_id"] + suffix],
        "source_clip_id": base["clip_id"],
        "file": base["file"], "lang": "zh-HK", "speaker_id": base["speaker_id"],
        "display_text": base["display_text"], "synth_text": synth,
        "variant": "jyutping_tags", "qa_note": note,
    })

pack = {
    "schema_version": 1,
    "pack_id": "pica_full_2026-12-31",
    "engine": "koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview",
    "engine_license": "Apache-2.0",
    "base_model": "Qwen/Qwen3-TTS-12Hz-1.7B-Base",
    "purpose": "Full zh-HK (Cantonese) re-voice with Pica after the 29-clip native-ear pilot; Mandarin/TW stay VoxCPM2.",
    "notes": [
        "One entry per unique yue .ogg (clip_ids lists every manifest id that shares the file).",
        "G1_uncle_bo.wav in the bundle is level-normalised: -6.3 dB linear gain -> -17.0 LUFS, peak -6.4 dBFS (original: -10.7 LUFS, peak -0.1 dBFS) to stop G1 PCM clipping.",
        "Notebook writes float32 WAVs (24 kHz mono); resample/trim/LUFS + Opus encode happen in the local DSP step.",
        "rev_siumaai_yue_tag_a/_tag_b are tuning probes for 燒賣 (dictionary siu1 maai2; do not auto-adopt).",
    ],
    "clips": clips,
}
OUT.parent.mkdir(parents=True, exist_ok=True)
OUT.write_text(json.dumps(pack, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
plain = sum(1 for c in clips if c["variant"] == "plain")
print("wrote", OUT, "| entries:", len(clips), "(plain", plain, "+ tags", len(clips) - plain, ") | unique files:", len({c["file"] for c in clips if c["variant"] == "plain"}))
