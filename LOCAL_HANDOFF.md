# JadePass (`玉通`) — Local Machine Handoff Checklist

Everything that can be completed remotely is built, tested, and verified. Use this checklist when moving `jadepass/` to your local machine to sign, record audio, and upload to Google Play.

## 1. Local Prerequisites
- **JDK 17** (verify with `java -version`)
- **Android SDK** with `compileSdk 35` / `build-tools 35.0.0` (Android Studio Ladybug+ or `sdkmanager`)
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

## 4. Add Native Opus Audio Clips (Optional Before First Beta, Recommended for Launch)
1. Record the **32** lines listed in `tools/build_audio/audio_manifest.json` (`16` HK Cantonese `zh-HK`, `16` Putonghua `zh-CN`).
2. Encode each clip to mono Ogg/Opus (`24–32 kbps`, `-16 LUFS`):
   ```bash
   ffmpeg -i input.wav -af "loudnorm=I=-16:TP=-1.5:LRA=11" \
     -ac 1 -ar 48000 -c:a libopus -b:a 28k \
     app/src/main/assets/audio/<exact_filename>.ogg
   ```
3. Drop the `.ogg` files into `app/src/main/assets/audio/`. `AudioPlayer.kt` (`AudioClipCatalog`) picks them up automatically — zero Kotlin edits needed.
4. Run `python3 tools/build_audio/check_audio_pack.py` to confirm count & total size.

## 5. Final Verification & Signed Google Play Build
```bash
# Confirm signing is detected, DB/license gates pass, and all tests succeed
bash tools/preflight_check.sh

# Build signed Play Store App Bundle (.aab)
gradle --no-daemon :app:bundleRelease
```
Upload `app/build/outputs/bundle/release/app-release.aab` to **Google Play Console** (Internal Testing track first) with **Play App Signing** enabled.

## 6. Before Going Public (Store & Licensing Checklist)
- Publish `tools/build_dicts/build_dict.py` (and/or a download link for the adapted `dictionary.db`) in your public repository/release notes for **CC BY-SA 4.0** compliance, and add that URL to `SettingsAttributionSheet.kt`.
- Verify `zh-HK` and `zh-CN` playback on at least one physical Android device (both airplane mode with Opus clips and TTS fallback).
- Prepare Play Store listing assets (privacy policy stating 100% offline / zero data collection, feature graphic, screenshots, icon from `ic_jadepass_logo.xml` / `jadepass_icon_v2`).
