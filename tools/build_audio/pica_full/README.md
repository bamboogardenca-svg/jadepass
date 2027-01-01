# Pica Full zh-HK Re-voice — `pica_full_2026-12-31`

Full Cantonese re-voice with `koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview` (Apache-2.0), after the 29-clip native-ear pilot (`docs/PICA_PILOT_RESULTS_2026-12-31.md`: A1/A2 Pica preferred 13 P / 4 tie / 0 VoxCPM2; G1 mixed — Pica G1 clipped from the hot anchor). Mandarin (`zh-CN`, `zh-TW`) stays VoxCPM2.

- **Pack:** `pica_full_2026-12-31.json` — **143 entries** = **141 plain** unique zh-HK `.ogg` targets (A1 89 · A2 28 · G1 24) + **2 燒賣 tag probes** (`rev_siumaai_yue_tag_a` full tag, `_tag_b` syllable-only tag).
- **Notebook:** `pica_cantonese_full.ipynb` — Colab T4 (float16 on T4; bf16 on Ampere+). Mounts Drive, unpacks `jadepass_factory/pica_full/pica_full_bundle.zip`, generates float32 24 kHz WAVs (resume-safe), writes `manifest_pica_full.jsonl`, copies wavs + zip to Drive `jadepass_factory/pica_full/out/`.
- **Generator:** `build_full_pack.py` — rebuilds the pack from `tools/build_audio/audio_manifest.json`.

## What's included beyond the 139 existing zh-HK files

- **2 deferred Line-1 share-card Cantonese sides** (previously TTS-only): `sc_hk_eat_yue` (佢食緊嘢), `sc_hk_tea_yue` (凍檸茶，走冰！), both A1.
- **15 zh-HK clips with no `speaker_id` in the old manifest** — backfilled from provenance on 2027-01-01 as **10 `A1_male_clear` + 2 `A2_female_news` + 3 `legacy_v1_1`** (not all legacy):
  - `A1_male_clear` (10): `ep01_tea_yue`, `ep02_t1_yue`, `ep02_t2_yue`, `ep04_t1_yue`, `ep04_t2_yue`, `ep05_t1_yue`, `ep05_t2_yue`, `l0_baat3`, `l0_dip2`, `story_rt_3_yue`; `A2_female_news` (2): `ep03_t2_yue`, `story_rt_1_yue`; `legacy_v1_1` (3): `ep03_t1_yue`, `l0_nei5`, `l0_sik6`. **`legacy_v1_1` is a legacy-class placeholder, not a voice/speaker identity.** (The 11 zh-CN nulls are all `legacy_v1_1`.)
- **G1 anchor normalised** in the bundle (`anchors/G1_uncle_bo.wav`): −6.3 dB linear gain → **−17.0 LUFS, peak −6.4 dBFS** (original −10.7 LUFS, peak −0.1 dBFS; original sha `2e0353…`, normalised sha `6ce7f6…`). A1/A2 anchors unchanged.
- **燒賣** — owner decision 2026-12-31: keep dictionary `siu1 maai2` (`siu1 maai6*2`), do not change text; tune the recording. Probes: `_tag_a` `<|phon_start|>siu<|t1|> maai<|t2|><|phon_end|>`, `_tag_b` `燒<|phon_start|>maai<|t2|><|phon_end|>`.

## Post-run (agent, local)

1. Download `jadepass_factory/pica_full/out/pica_full_out.zip` from Drive → unzip to external scratch (not committed).
2. Acoustic audit (durations, peaks/clipping, lead/trail, centroid) vs current VoxCPM2.
3. Pick 燒賣 take (`rev_siumaai_yue` plain vs `_tag_a` vs `_tag_b`), build review sheets if needed.
4. DSP: float32 → 24 kHz→48 kHz resample; 0–15 ms transient check, −48 dB trim + 25 ms collar, 8 ms fade-in, 140 ms post-pad; speaker-level BS.1770 −17 LUFS / −1 dBTP; Opus 48 kbps VBR; 310→312 clip IDs (adds `sc_hk_eat_yue`, `sc_hk_tea_yue`), 284→286 oggs.
5. Update `SeedContent.kt` (wire share cards #1/#3 `cantoClipId`), manifests, provenance, attribution (`Qwen3-TTS/Pica, Apache-2.0` + VoxCPM2), QA doc, `rc7` (`versionCode 7`).

## Drive layout (new Colab account)

- `jadepass_factory/pica_full/pica_full_bundle.zip` (pack + anchors + `ogg/` 139 old clips)
- `jadepass_factory/pica_full/pica_cantonese_full.ipynb`
- `jadepass_factory/pica_full/README.md`
- Outputs: `jadepass_factory/pica_full/out/{wav/*.wav, manifest_pica_full.jsonl, pica_full_out.zip}`

## QC evidence in repo

- `qc/qc.json` — Pica merge QC (129 clips: 123 `pica_full`, 1 `pica_tag_b`, 5 `retake`; speaker-batch gains A1 +6.20 / A2 +0.20 / G1 +2.00 dB).
- `qc/dsp_pica_merge.py` — sanitized archival reference copy of the DSP/merge script (hardcoded local path removed; reads committed `feedback/`). Raw Pica WAVs and outputs are external scratch and not committed, so the script is archival reference, not end-to-end runnable from a clean checkout.
