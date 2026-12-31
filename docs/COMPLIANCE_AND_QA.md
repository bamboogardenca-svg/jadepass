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
| **In-App AI Attribution** | `SettingsAttributionSheet.kt`: *"Pronunciation audio synthesized with VoxCPM2, Apache-2.0"* + dynamic `clipCount` | Implemented ✅ |
| **Base Module Size Budget** | **`50.75 MiB`** (`dictionary.db` `39.62 MiB` compressed / `82.95 MiB` raw, `libsqliteJni.so` `3.20 MiB` across 4 ABIs / `~0.80 MiB` per device, **`280` unique `.ogg` files / `306` clip IDs = `~3.06 MiB`**, code/Media3 `~4.8 MiB`) vs Play base download limit (verify against current Play Console policy — safe under both 200 MB and 500 MB) | Verified ✅ |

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
