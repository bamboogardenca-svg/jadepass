# Pica Cantonese Pilot — Qwen3-TTS 1.7B HK Cantonese vs VoxCPM2

Quick native-ear A/B before deciding whether to re-voice the 150 zh-HK clip IDs with a Cantonese-specialised model.

- **Model:** `koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview` — Apache-2.0, 1.7B, 24 kHz, 4.54 GB BF16, fork of `Qwen/Qwen3-TTS-12Hz-1.7B-Base` (pinned by HF repo; zero-shot ICL cloning from 5–15 s reference).
- **Why:** Pica's card reports HK colloquial CER 1.79 % / code-switch CER 1.75 % / polyphone tone accuracy 78.68 % (96.62 % with inline Jyutping tags) / tone error 4.74 %, vs VoxCPM2-ZS 6.90 % / 7.22 % / 71.49 % / 22.42 %. Our own audit also hit VoxCPM2 tone/polyphone misses and lead-noise / clipped-ending artefacts.
- **Voice rights:** clones only our self-recorded anchors `A1_male_clear`, `A2_female_news`, `G1_uncle_bo` from `jadepass_factory/anchors/` (no third-party voices).

## Files

| File | What |
|---|---|
| `pica_pilot_2026-12-31.json` | 29-clip pilot pack: **22 base clips** (A1 ×10, A2 ×7, G1 ×5) + **7 inline-Jyutping tag probes** (`*_tag`). Each entry carries `file` = existing bundled VoxCPM2 `.ogg` for the A/B pairing. |
| `pica_cantonese_pilot.ipynb` | Colab notebook (T4). Mounts Drive, loads Pica, clones A1/A2/G1 prompts, generates clips into `jadepass_factory/pica_pilot/wav/`, builds `qa_pica_pilot.html`. |

## Pilot sample coverage

- **Polyphones / changed tones:** `正` `zeng3` (rev_juele, ep14_t1, ep20_t1), `平` `peng4` (story_np_2), `廟街` `miu6 gaai1` (story_np_1), `搭檯` `toi2` (ep06_t1, rev_daaptoi), `燒賣` `maai2` (rev_siumaai), `叩檯` (ep07_t2), `行` (ep18_t1).
- **Particles / colloquial:** ep18_t2 (`㗎`, `畀`, `爭啲`), ep23_t1 (`係`字), sc_sl / sc_hk share lines, `kf_2`, `rf_2`.
- **Cantonese–English code-switch:** ep22_t1 (`加一俾個 Like`).
- **Numbers / long sentences:** ep21_t1 (`十四`, `分鐘`), ep25_t2, ep08_t1.
- **7 tag probes** using Pica's `<|phon_start|>…<|phon_end|>` syntax: `rev_juele_yue_tag`, `story_np_2_yue_tag`, `story_np_1_yue_tag`, `ep14_t1_yue_tag`, `ep06_t1_yue_tag`, `rev_siumaai_yue_tag`, `rev_daaptoi_yue_tag`.

## How to run

1. Upload `pica_pilot_2026-12-31.json` to Google Drive → `jadepass_factory/packs/` (or ask the agent to upload via `gdrive`).
2. Open `pica_cantonese_pilot.ipynb` in Colab → **Runtime → Change runtime type → T4 GPU**.
3. Run **Cells 1 → 6**. (4.54 GB model download + 29 short clips; `float16` on T4, `bf16` on Ampere+. Outputs are saved incrementally to Drive, so a disconnect resumes with `RESUME=True`.)
4. Open `jadepass_factory/pica_pilot/qa_pica_pilot.html` (or download the Cell 6 zip): **left audio = current VoxCPM2, right audio = Pica**.
5. Say **"done"** to the agent → it fetches `pica_pilot/` from Drive and runs the acoustic audit (durations, peaks/RMS/clipping, lead/trail silence, tags) + comparison summary.

If a clip is bad, set `ONLY_IDS = ['clip_id', …]` in Cell 1 and re-run Cells 4 → 5 while the T4 is still connected (`RESUME` skipped only when `ONLY_IDS` is empty).

## What would trigger a full re-voice

- Pica clearly preferred on the polyphone probes (tagged or untagged) and the colloquial / code-switch lines for **all three anchors** → re-voice the `150` zh-HK clip IDs (`138` unique `.ogg`) with Pica, keep VoxCPM2 for zh-CN/zh-TW, resample 24 kHz → 48 kHz, update `docs/provenance/audio_build_manifest.json`, `SettingsAttributionSheet.kt` (add Qwen3-TTS/Pica Apache-2.0), and bump to `rc7` / `versionCode 7`.
- Mixed results → use Pica selectively (e.g. polyphone-sensitive clips) or run the `jmtl/hk-cantonese-cc0-qwen3-tts` CC0 variant as a second opinion.
- Needs human native-ear QA — the notebook is an A/B listening aid, not an automated pass/fail.

## Fallback when Colab free-GPU quota is exhausted (Kaggle free GPU)

- Kaggle gives a separate free GPU quota (P100 16GB / T4).
- Upload this local zip as a Kaggle Dataset: `_staging/pica_pilot_kaggle_bundle.zip` (~1.9 MiB: `anchors/` A1+A2+G1 wavs + `anchors.json`, `ogg/` 22 existing VoxCPM2 clips, and `pica_pilot_2026-12-31.json`).
- Open `pica_cantonese_pilot_kaggle.ipynb` in a new Kaggle Notebook: **File -> Import Notebook** -> upload the `.ipynb`; **Add Input** -> the dataset you just created; **Settings** -> *Accelerator = GPU P100*, *Internet = On*.
- Run **Cells 1 -> 6** (~4.5 GB model download + 29 short clips). Download `/kaggle/working/pica_pilot_out.zip` from the **Output** panel and save it to `C:/Users/jcen/Downloads/pica_pilot_out.zip`; the agent will unzip + audit it.
- Do **not** use Colab "Connect without GPU": 1.7B autoregressive TTS on the free CPU runtime is impractically slow.

## Notes / caveats

- **Pica is a Preview** (Dec 2026); pin the HF revision/SHA if adopted. 24 kHz output (VoxCPM2 is 48 kHz) — resample in the DSP step and re-check brightness.
- On T4, `bfloat16` is not native; notebook falls back to `float16`. If T4 output quality looks off, try Colab Pro L4/A100 (bf16).
- No HF token needed (model is public, Apache-2.0). The notebook writes only under `jadepass_factory/pica_pilot/`.
