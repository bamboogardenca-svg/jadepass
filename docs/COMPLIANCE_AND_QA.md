# JadePass (`玉通`) — Google Play Compliance & QA Record

> Tracks locked policy decisions, AAB size budget, cold-start checks, AI-content declaration review, and per-clip mixed-engine provenance QA.

---

## 1. Release Metadata & Policy Declarations

| Field | Locked Decision | Status |
| :--- | :--- | :--- |
| **Package ID** | `app.jadepass` | Locked |
| **Privacy Policy URL** | `https://bamboogardenca-svg.github.io/jadepass/privacy-policy.html` | Hosted on GitHub Pages |
| **Data Safety Form** | Zero data collected, zero data shared, 100% offline local storage | Ready for Play Console |
| **Target Age Group** | **13+** (single locked choice — NOT child-directed; store copy & screenshots audited) | Locked |
| **Google Play AI Declaration** | Not triggered by static pre-rendered offline assets (no dynamic runtime generation). Re-verify current questionnaire wording at submission and log below! | Verify at submission |
| **In-App AI Attribution** | `SettingsAttributionSheet.kt`: *"synthesized with koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview (Apache 2.0) for Cantonese takes and openbmb/VoxCPM2 (Apache 2.0) for Mandarin, Taiwanese and retained takes — voice-cloned from our own anchor voices"* + dynamic counts shown as **“286 audio files · 312 clip IDs”** (`audioPlayer.clipCount` / `audioPlayer.clipIdCount`; also in the Pass sheet About block and Tone Duel) | Implemented ✅ (rc8) |
| **Base Module Size Budget** | **`50.77 MiB`** (`dictionary.db` `39.62 MiB` compressed / `82.95 MiB` raw, `libsqliteJni.so` `3.20 MiB` across 4 ABIs / `~0.80 MiB` per device, **`286` audio files / `312` clip IDs = `~3.36 MiB`** (3,528,372 B), code/Media3 `~4.8 MiB`) vs Play base download limit (verify against current Play Console policy — safe under both 200 MB and 500 MB) | Verified ✅ (audio pack `3,528,372` B after 2027-01-01 retakes) |

### AI-Content Questionnaire Review Log
| Date | Reviewer | Play Console Questionnaire Version | Static Pre-Rendered Field Present? | Outcome / Action |
| :--- | :--- | :--- | :--- | :--- |
| 2026-12-30 | `bamboogarden` | Store Listing Review → **"AI asset declaration"** (*"Regulations require that content that uses AI-generated assets be labeled under certain circumstances."*) | **No** (store listing assets only: `Don't label assets` vs `Label assets as created or edited using AI`) | Selected **`Don't label assets`** — icon, feature graphic, and 8 screenshots are Pillow/vector & real emulator captures (not AI-generated imagery/video); in-app VoxCPM2 audio disclosed in Full Description & `SettingsAttributionSheet.kt`. |

---

## 2. Architecture & Runtime Safety Checks

- **Room `user_data.db` version:** Locked at **`version = 1`** (no destructive migrations).
- **Offline dictionary extraction (`DictionaryRepository.kt`):**
  - Runs strictly on **`Dispatchers.IO`** (verified — zero main-thread ANR risk during `82.95 MiB` first-launch copy).
  - Writes to `noBackupFilesDir/dictionary.db.tmp`, deletes `.tmp` on any failure, atomically renames to `dictionary.db`.
- **Media3 Opus decoder (`AudioPlayer.kt`):**
  - Uses AndroidX Media3 `ExoPlayer` (`OggExtractor` + platform Opus decoder) — supports `.ogg` Opus down to **API 21+** (does NOT rely on `MediaPlayer`/`SoundPool` which require API 29+).
- **Excluded / Quarantined Sources:**
  - `words.hk`, `espeak-ng`, `edge-tts`, `seed-tts` free-tier outputs, and self-hosted `fishaudio/s2-pro` research weights are **strictly excluded**.
  - Approved Plan B fallbacks (commercial terms verified): **Azure Neural TTS** (`zh-HK` / `zh-TW` / `zh-CN`), **Fish Audio paid API** (NOT self-hosted weights or free tier), and **consented human recordings**.

---

## 3. Canonical Audio DSP Spec (v2 Locked)

- **Format:** Mono `48 kHz` Opus `.ogg`, `48 kbps` VBR
- **Onset-safe trim:** Check `0–15 ms` for impulse/DC transient only (**never blind `60 ms` cut**), threshold `-48 dB` with `25 ms` pre-onset collar, `8 ms` cosine fade-in, `140 ms` post-pad
- **Speaker-level loudness:** Concatenate all clips from one speaker → measure integrated loudness per **ITU-R BS.1770** → apply **one uniform static gain offset** targeting **`-16` to `-18 LUFS`** (`-17 LUFS` default) → cap at **`-1 dBTP`**. **NEVER measure LUFS per clip** (0.4 s entering-tone clips cannot be validly measured with BS.1770's 400 ms blocks).

---

## 4. Per-Clip Mixed-Engine QA Log

> **Historical-batch note (2027-01-01):** rows dated 2026-12-30/31 record each batch as merged at that date. Every non-legacy entry marked **“Acoustic audit OK (pending native ear)”** in the pre-Pica rows below is **superseded** — native-ear review has now covered all **286/286** `.ogg` files with **0 review flags pending**, but 11 DSP-processed retake files still await the owner's final audition (see coverage line below, `docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md`, `docs/qa/rc8/RETAKE_SIGNOFF.md`); do not claim “all 286 accepted / QA complete” until that sign-off is recorded. The `pica_full` row’s `3,519,623 B` and the `line_hk_closure` row’s `310/284` are **historical merge-time values**; current totals are `312/312` clip IDs / `286` `.ogg` files / **`3,528,372` B**.

| Pack / Line | Engine & Version | Anchor / Voice | QA Listener | Date | Result / Notes |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `line_hk` (32 clips, v1.1) | `openbmb/VoxCPM2 @ 7936080b41163874f38610f46f438e2c0757f9fd` | `A1`, `A2`, `M1`, `M2` | User (native) | 2026-12-30 | **PASS** (spliced `yue_ep02_t2` + trimmed `A1` + sliced `l0_*`) |
| `line_01_gaps` (15 clips) | `openbmb/VoxCPM2 @ 7936080b…` (Mode 2) | `A1`, `A2`, `M1`, `M2` | Acoustic audit OK (pending native ear) | 2026-12-30 | **MERGED** (`sc_hk_bill` trimmed to `1.19s`; `story_np_2_cmn` re-taken to `2.84s`) |
| `line_02_gz` Gate 0 (3 guest anchors + 8 tests) | `openbmb/VoxCPM2` (Colab T4, Mode 2 Ultimate) | `G1_uncle_bo` (`2e035349…`), `B1_auntie_zhang` (`e9c41733…`), `T1_xiao_lin` (`d78ac0d4…`) | User (native) | 2026-12-30 | **PASS** — Mode 2 winner; minor accents acceptable; `T1` `-29.8 dB` RMS confirms speaker-level BS.1770 `-17 LUFS` required |
| `line_02_gz` (20 clips) | `openbmb/VoxCPM2 @ 7936080b…` (Mode 2; `ep09_t2_cmn` Mode 1) | `G1_uncle_bo`, `M1`, `M2` | Acoustic audit OK (pending native ear) | 2026-12-30 | **MERGED** (`ep09_t2_cmn` v2 re-take `2.75s`, `-7 dB` / `-1 dBTP`) |
| `line_03_bj` (20 clips) | `openbmb/VoxCPM2 @ 7936080b…` (Mode 2) | `B1_auntie_zhang`, `A1`, `A2` | Acoustic audit OK (pending native ear) | 2026-12-30 | **MERGED** (all 20 clips clean, 0 duration/gap outliers) |
| `line_04_tw` (23 clips) | `openbmb/VoxCPM2 @ 7936080b…` (Mode 2) | `T1_xiao_lin`, `A1`, `A2`, `M1` | Acoustic audit OK (pending native ear) | 2026-12-30 | **MERGED** (incl. 3 `土豆` Tri-Bridge clips; `ep18_t2_tw` re-taken to `3.51s`) |
| `line_05_slang` (20 clips) | `openbmb/VoxCPM2 @ 7936080b…` (Mode 2) | `A1`, `A2`, `M1`, `M2` | Acoustic audit OK (pending native ear) | 2026-12-30 | **MERGED** (`ep21_t2_cmn`/`ep24_t1_cmn` re-taken; `ep25_t1_cmn` trimmed to `3.04s`, `ep24_t1_yue` trimmed to `2.76s`) |
| `rc4` (`line_01_story_fix` + `batch_reviews/stories/cards_2to5`, 169 clips) | `openbmb/VoxCPM2 @ 7936080b…` (Mode 2) | `A1`, `A2`, `G1`, `B1`, `T1`, `M1`, `M2` | Acoustic audit OK (pending native ear) | 2026-12-31 | **MERGED** (re-ran 8 silent/truncated clips + trimmed lead gaps + deduped 20 shared files) |
| `rc5` (`polish_rc5`, 57 clips + 105 local `ffmpeg` polishes) | `openbmb/VoxCPM2 @ 7936080b…` (Mode 2) | `A1`, `A2`, `G1`, `B1`, `T1`, `M1`, `M2` | Acoustic audit OK (pending native ear) | 2026-12-31 | **MERGED** (fixed truncated `story_lf_2_cmn`, recast `ep_18`→`T1_xiao_lin`, 5 Line-4 Tri-Bridge cards, muffled CN re-takes, Line-1 7 review cards; removed dead `ep03_t2_cmn` → **`306` clip IDs / `280` `.ogg` files**) |
| `line_hk_closure` (4 of 6 clips; 2 Cantonese deferred) | `openbmb/VoxCPM2 @ 7936080b…` (Mode 2) | `A1_male_clear`, `M1_approved` | Acoustic audit OK (pending native ear) | 2026-12-31 | **MERGED** — `rev_mgoi_mafanni_cmn`, `sc_hk_eat_cmn`, `sc_hk_tea_cmn`, `sc_hk_beibun_yue` → `310` clip IDs / `284` `.ogg` files (superseded by `pica_full` row below: now **`312` clip IDs / `286` `.ogg` files**, **`28/28` share cards fully offline**). |
| `pica_full_2026-12-31` + `pica_retake_2026-12-31` (143 takes → 129 zh-HK files adopted) | `koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview` (Apache-2.0; base `Qwen/Qwen3-TTS-12Hz-1.7B-Base`; G1 anchor level-normalised −6.3 dB → −17.0 LUFS) | `A1_male_clear`, `A2_female_news`, `G1_uncle_bo` | **User (native) — 140 clips flagged in full Pica sheet + retake picker, 2026-12-31 (`rev_wan_yue` unflagged; owner confirmed keep Pica 2027-01-01)** | 2026-12-31 | **MERGED** — 129 Pica files (123 full-run + `rev_siumaai_yue` = syllable-tag take `tag_b` + 5 retakes; incl. new `sc_hk_eat_yue` / `sc_hk_tea_yue`) + 12 retained VoxCPM2 zh-HK files (owner preferred old / 1 fallback) → **`312` clip IDs / `286` `.ogg` files**; `78/78` review sides; **`28/28` share cards fully offline**. *(Historical merge-time bytes `3,519,623` B; after the 2027-01-01 zh-CN/zh-TW retakes the pack is **`3,528,372` B**.)* DSP: 48 kHz, −48 dB trim + 25 ms collar, 8 ms cosine fade-in, 140 ms post-pad, speaker-level BS.1770 −17 LUFS (A1 +6.20 / A2 +0.20 / G1 +2.00 dB), −1 dBTP cap; 0 clipped. Docs: `docs/PICA_PILOT_RESULTS_2026-12-31.md`, `docs/PICA_FULL_AUDIT_2026-12-31.md`; DSP/QC evidence `tools/build_audio/pica_full/qc/{dsp_pica_merge.py,qc.json}`. |
| zh-CN / zh-TW native-ear review (145 files / 159 clip IDs: M1 79 · M2 13 · B1 17 · T1 25 · legacy 11) | `openbmb/VoxCPM2 @ 7936080b…` | `M1_approved`, `M2_male_clear`, `B1_auntie_zhang`, `T1_xiao_lin`, `legacy_v1_1` | **User (native) — all 145 files listened, 2026-12-31** | 2026-12-31 | **134 Good · 3 Bad · 7 Unsure · 1 flagged (no verdict)** → **11 follow-up files / 13 clip IDs**: Bad — `cmn_sc_gz_wan_cmn` 找朋友, `cmn_ep25_t1_cmn` 最后一首啦…, `cmn_nm_1_cmn` 突然飄小雨…; Unsure — `cmn_sc_gz_zau_cmn` 不要辣，不加糖, `cmn_ep06_t2_cmn` "shuang kuai", `cmn_ep09_t1_cmn` "first half sentence wrong", `cmn_ep24_t1_cmn` "peng you is wrong", `cmn_ep11_t2_cmn` "sound quality not good", `cmn_rev_juele_cmn` "missing le", `cmn_rev_zanmen_cmn` "meng needs longer"; no verdict — `cmn_rev_fangaau_cmn` "jiao too short". 8 Good clips carry minor notes (no retake). Flags archived `tools/build_audio/zh_native_review_2026-12-31/`; provenance synced (`qa_listener = User (native)`, `qa_status` = `native_ear_reviewed_ok` / `_bad` / `_unsure` / `_flagged`, `qa_note`). All 11 follow-ups were retaken and merged (next row). See `docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md`. |
| zh-CN / zh-TW VoxCPM2 retake pass (35 takes → 11 files adopted 2027-01-01) | `openbmb/VoxCPM2 @ 7936080b…` (Mode 2) | `M1_approved`, `M2_male_clear`, `B1_auntie_zhang`, `T1_xiao_lin` | **User (native) — owner picked takes in `zh_retake_picker.html`, 2027-01-01** | 2027-01-01 | **11/11 MERGED** — picks: `cmn_rev_fangaau_cmn`←A, `cmn_sc_gz_wan_cmn`←C, `cmn_sc_gz_zau_cmn`←B, `cmn_ep06_t2_cmn`←C, `cmn_ep09_t1_cmn`←A, `cmn_ep25_t1_cmn`←C, `cmn_ep11_t2_cmn`←**D** (audit: old take f0 163 Hz male-like; D 296 Hz / B1 anchor 276 Hz), `cmn_rev_juele_cmn`←C, `cmn_rev_zanmen_cmn`←C, `cmn_nm_1_cmn`←C, `cmn_ep24_t1_cmn`←**C with non-matching first half cut** (owner: active 0.85–6.19 s "something else", silence 6.19–6.79 s, matching script 6.79–9.67 s → cut at 6.45 s → 3.08 s). DSP: 0–15 ms guard, −48 dB trim + 25 ms collar, 8 ms fade-in, 140 ms pad, speaker-level BS.1770 −17 LUFS (batch gains M1 −7.70 / M2 +1.60 [4 clips] / B1 −3.00 / T1 +5.70 dB), −1.5 dBTP pre-cap (3 capped: `ep24_t1`, `ep25_t1`, `nm_1`), Opus 48 kbps; decoded TP max **−1.2 dBTP**; 0 clipped. Feedback `tools/build_audio/zh_retake_2027-01-01/feedback/zh_retake_choice.json`; QC `tools/build_audio/zh_retake_2027-01-01/qc/qc.json` (scripts `qc/dsp_zh_retake.py`, `qc/audit_zh_retake.py`; final-file sign-off matrix `docs/qa/rc8/RETAKE_SIGNOFF.md`); pack total now **`3,528,372` B** (`3445.7 KB`), `312/312` clip IDs / `286` `.ogg`. |

**Native-ear coverage (after 2027-01-01):** zh-CN / zh-TW — **145 / 145 files reviewed**: 134 Good (accepted) + 11 DSP-processed retake files adopted 2027-01-01 **pending owner final audition** (`docs/qa/rc8/RETAKE_SIGNOFF.md`); zh-HK — **141 / 141 verdict-recorded** (`yue_rev_wan_yue.ogg` 搵: owner confirmed keep Pica 2027-01-01). **286 / 286 `.ogg` files reviewed, 0 review flags pending — 275 accepted + 11 pending owner final audition; “286 / 286 accepted / QA complete” is NOT claimed until the A3.3a sign-off is completed.** Provenance: all 286 entries carry `qa_status` — 275 `native_ear_reviewed_ok` + 11 `owner_final_audition_pending` (the 275 = 272 from the original/zh-HK review + 3 legacy entries `yue_ep03_t1.ogg`, `yue_l0_nei5.ogg`, `yue_l0_sik6.ogg` backfilled with `qa_note = "Pica review 2026-12-31: owner kept legacy VoxCPM2 take"`). **Caveat:** 128/129 Pica entries carry `qa_status` only (no per-entry `qa_listener`/`qa_reviewed_on`/source fields; only `yue_rev_wan_yue.ogg` has full metadata) — the archived feedback in `tools/build_audio/pica_full/feedback/` backs them; standardizing those entries is deferred (C2.3). Audio pack: `312/312` clip IDs, `286` `.ogg` files (`286 audio files · 312 clip IDs`), `3,528,372` B (`3445.7 KB`).
