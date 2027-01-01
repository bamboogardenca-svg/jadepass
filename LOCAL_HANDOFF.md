# JadePass (`玉通`) — Local Machine Handoff Checklist

Everything that can be completed remotely is built, tested, and verified. Use this checklist when moving `jadepass/` to your local machine to sign, record audio, and upload to Google Play.

## 1. Local Prerequisites
- **JDK 17–21** (verify with `java -version`)
- **Android SDK** with `compileSdk 36` / `targetSdk 36` / `build-tools 36.0.0` (Android Studio Ladybug+ or `sdkmanager`)
- **Gradle 8.8** (or Android Studio's Gradle sync)
- **Python 3.10+** (for `tools/preflight_check.sh`, `check_audio_pack.py`, and `build_dict.py`)
- **Optional:** `ffmpeg` with `libopus` (to convert recorded WAV/M4A voice clips into `.ogg`)

## 2. What to Transfer (and What to Skip)
- **Transfer:** the entire `jadepass/` directory — this includes:
  - Prebuilt 151,023-entry `app/src/main/assets/databases/dictionary.db` and `dictionary_manifest.json`
  - `docs/ROADMAP_AND_DECISIONS.md` *(current Waves 0–6 status, all locked decisions, & post-1.0 roadmap)*
  - `docs/design_proposal.md`, `docs/expert_review_synthesis.md`, `docs/ui_mock_audit.md`, `docs/jadepass_ui_prototype.html`, `docs/jadepass_icon_v2.jpg`
- **Can skip (regenerated locally):** `.gradle/`, `.kotlin/`, `*/build/`
- **Optional (already git-ignored):** `tools/build_dicts/raw/` (only needed if you want to rebuild `dictionary.db` from scratch; exact checksums are recorded in `tools/build_dicts/ATTRIBUTION_AND_SOURCES.md`).
- **Never commit:** `*.jks`, `*.keystore`, `keystore.properties` (already in `.gitignore`).

## 3. Generate Your Production Upload Keystore (Solo Local Setup)
```bash
keytool -genkeypair -v \
  -keystore /absolute/path/to/jadepass-upload.jks \
  -keyalg RSA -keysize 4096 -validity 9125 \
  -alias jadepass-upload
```
1. Store `jadepass-upload.jks` and both passwords in your password manager (1Password / Bitwarden).
2. Copy `keystore.properties.example` → `keystore.properties` at the project root and set **absolute** `storeFile` plus `storePassword`, `keyAlias`, `keyPassword`.
   *(Tip: Later, when setting up CI/CD, switch to `JADEPASS_KEYSTORE_PATH`, `JADEPASS_STORE_PASSWORD`, `JADEPASS_KEY_ALIAS`, and `JADEPASS_KEY_PASSWORD` env vars — they automatically take precedence over `keystore.properties`.)*

## 4. Bundled Opus Audio Pack (`312/312` Clips Bundled Offline)
- **Already bundled:** **`312/312`** clip IDs (`286` unique mono Ogg/Opus files, `~3.36 MiB` / `3,519,623 B` in `app/src/main/assets/audio/`) covering all 25 episodes across 5 city lines, L0 Sound Lab, all 11 Pocket Cinema stories, all **39** FSRS-6 review cards (`78/78` sides), and **28/28** Bridge Share Cards fully offline (incl. 6 Tri-Bridge cards). Engine mix: zh-HK = 129 Pica (Apache-2.0) + 12 retained VoxCPM2; zh-CN/zh-TW = VoxCPM2 (Apache-2.0).
- Verify anytime with:
  ```bash
  python3 tools/build_audio/check_audio_pack.py --strict
  python3 tools/content_factory/verify_kotlin_sync.py --strict-assets
  ```

## 5. Final Verification & Signed Google Play Build
```bash
# Confirm signing is detected, DB/license gates pass, and all tests succeed
bash tools/preflight_check.sh

# Build signed Play Store App Bundle (.aab)
gradle --no-daemon :app:bundleRelease
```
Upload `app/build/outputs/bundle/release/app-release.aab` to **Google Play Console** (Internal Testing track first) with **Play App Signing** enabled.

## 6. Store & Licensing Checklist
- Public repository & CC BY-SA 4.0 build script live at `https://github.com/bamboogardenca-svg/jadepass` (linked in `SettingsAttributionSheet.kt`).
- Public privacy policy live at `https://bamboogardenca-svg.github.io/jadepass/privacy-policy.html`.
- Complete physical-device QA (`zh-HK`, `zh-TW`, `zh-CN` playback in airplane mode) before promoting from Internal Testing to Public Production. Native-ear: all **145 zh-CN/zh-TW** files listened 2026-12-31 (**134 Good**); **10 retakes merged 2027-01-01**, **1 held** (`cmn_ep24_t1_cmn.ogg` — picked candidate C noted "first half is something else"); zh-HK **141/141** verdict-recorded (`rev_wan_yue` keep Pica). See `docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md`.
