# zh-CN / zh-TW VoxCPM2 Retake Pass — 2027-01-01

Follow-up to the owner's 2026-12-31 native-ear review (`docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md`): retake candidates for the **11 flagged zh-CN/zh-TW files** (3 Bad · 7 Unsure · 1 flagged no verdict).

## Contents

- `zh_retake_2027-01-01.json` — **35 takes**:
  - 10 flagged files × 3 candidates (`A/B/C`, seeds `20270101/02/03`)
  - `cmn_ep11_t2_cmn.ogg` × **5 candidates** (`A–E`, seeds `20270101–05`) — the old take also sounds like a male voice
  - canonical VoxCPM2 recipe: `openbmb/VoxCPM2 @ 7936080b41163874f38610f46f438e2c0757f9fd`, Mode 2 Ultimate Cloning, `cfg_value=1.6`, `inference_timesteps=20`, `normalize=True`, `retry_badcase=True`
  - anchors: `M1_approved`, `M2_male_clear`, `B1_auntie_zhang`, `T1_xiao_lin` (SHA-256 verified against `tools/content_factory/anchors.json`)
- `zh_retake_voxcpm2.ipynb` — Colab T4 notebook (no Drive mount; reads `/content/zh_retake_bundle.zip`, writes raw WAVs + `manifest_zh_retake.jsonl` → `zh_retake_out.zip`)
- Local bundle: external scratch bundle (anchors + pack + notebook README), not committed. Raw retake WAVs and anchors are external and not part of the repo.

## Drive (bambootiger818@gmail.com)

- Folder `jadepass_factory/zh_retake/`: `1LQrOf-GOd_5tsCCCGYRuug1LIICewFsE`
- `zh_retake_bundle.zip`: `1iJRzU70Jh-BGy3X1IbCaVKVhpE_1Lj-5`
- `zh_retake_voxcpm2.ipynb`: `1e86v5EOY9KOI9iXzILIe9jScgUoRthWp`
  → `https://colab.research.google.com/drive/1e86v5EOY9KOI9iXzILIe9jScgUoRthWp`

## Flow

1. Open the notebook in Colab (T4 GPU).
2. Upload `zh_retake_bundle.zip` via Files to `/content/zh_retake_bundle.zip`.
3. **Run all** → download `zh_retake_out.zip` → tell the agent **done**.
4. Agent audits outputs, builds the old-vs-A/B/C picker; owner picks one take per file (or keep old); agent applies canonical DSP (48 kHz, −48 dB trim + 25 ms collar, 8 ms fade-in, 140 ms pad, speaker-level BS.1770 −17 LUFS, −1 dBTP cap, Opus 48 kbps VBR) and merges the winners, updating `audio_manifest.json` + `docs/provenance/audio_build_manifest.json`.

**Notes:** `ep11_t2` uses the `polish_rc5` text (`得嘞！要试试豆汁儿吗？`). `cmn_rev_fangaau_cmn.ogg` updates clip IDs `rev_fangaau_cmn` + `sc_gz_fan_cmn`; `cmn_rev_zanmen_cmn.ogg` updates `rev_zanmen_cmn` + `sc_bj_zan_cmn`. Do not auto-adopt any take.

## Outcome (2027-01-01)

- Owner reviewed all 35 takes (`zh_retake_picker.html`) → `feedback/zh_retake_choice.json`; **11 / 11 adopted**:
  `rev_fangaau`←A, `sc_gz_wan`←C, `sc_gz_zau`←B, `ep06_t2`←C, `ep09_t1`←A, `ep25_t1`←C, `ep11_t2`←D (female f0 296 Hz vs old male-like 163 Hz), `rev_juele`←C, `rev_zanmen`←C, `nm_1`←C, `ep24_t1`←C **with non-matching first half cut** (active 0.85–6.19 s was "something else"; cut at 6.45 s inside the 6.19–6.79 s silence → 3.08 s final, phrases 0.25 / 1.08 / 0.61 s).
- Canonical DSP + provenance merge archived as `qc/dsp_zh_retake.py` (acoustic audit `qc/audit_zh_retake.py`; QC `qc/qc.json`): speaker-batch gains M1 −7.70 / M2 +1.60 (4 clips) / B1 −3.00 / T1 +5.70 dB; −1.5 dBTP pre-cap (3 capped); decoded TP max −1.2 dBTP; 0 clipped; pack total **3,528,372 B** (`3445.7 KB`).

## Evidence in repo

- `qc/qc.json` — merged 11-file QC (gains, LUFS, true peak, SHA-256, notes); the `cmn_nm_1_cmn.ogg` record is annotated `lang: zh-TW` (corrected from zh-CN, with `lang_note`) to match the manifest/provenance.
- `qc/dsp_zh_retake.py`, `qc/audit_zh_retake.py` — sanitized archival reference copies (hardcoded machine-specific paths removed; feedback read from `feedback/zh_retake_choice.json`). Raw takes and anchors are external and not committed, so these scripts are archival reference and **not end-to-end runnable** from a clean checkout.
