# Google Play Store Listing & Compliance Sheet — JadePass (`玉通`)

## 1. Store Listing Copy

- **App Name (≤ 30 chars):** `JadePass: Canto & Mandarin` *(26 chars)*
- **Short Description (≤ 80 chars):** `Offline Cantonese & Mandarin bridge: 151K dictionary, FSRS-6 & stories.` *(75 chars)*
- **Category:** Education
- **Tags / Keywords:** Cantonese, Mandarin, Putonghua, Jyutping, Pinyin, Hong Kong, Chinese dictionary, flashcards, offline
- **Full Description:**

```text
JadePass (玉通) helps you learn real spoken Cantonese (Guangzhou & Hong Kong) and Mandarin (Mainland & Taiwan themes) — individually or side by side — completely offline with no account required.

KEY FEATURES
• Spoken Cantonese & Mandarin: Start with Line 1 (Hong Kong theme: Cha Chaan Teng, texting a friend, wrong drink order, Temple Street night walk, splitting the bill) and peek between Cantonese, Mandarin, and Bridge comparisons in one tap.
• 151,023-Entry Offline Dictionary (FTS5): Instant search by Traditional/Simplified Hanzi, toneless Jyutping or Pinyin, and English — zero network needed.
• Pocket Cinema Graded Stories (L1–L3): Short Hong Kong stories with tappable words, ruby annotations, and speed-adjustable playback.
• X-Ray Character Lab: Explore phono-semantic families (形聲字) with clear Real Etymology vs. Memory Hook labels plus an interactive trace pad.
• FSRS-6 Spaced Repetition Review: Smart due-date scheduling with Undo, romanization fade, and Acoustic Tone Colors (+ 6 contour shapes, including a CVD-Safe palette).
• L0 Sound Lab & Tone Duel: Train HK checked stops (-t/-k), changed tones (變調), lazy consonants, and all 6 Cantonese tones — with Quiet / Ear-Only Mode for transit.
• Local-First Companion Pass: Track real mastery milestones with vinyl-style companions, Passport Stamps, skill badges, and Shareable Bridge Cards.
• Privacy-First & Zero Permissions: No accounts, no ads, no analytics, and zero runtime or network permissions. Export or import your progress anytime as JSON.

OPEN DATA ATTRIBUTION
Offline dictionary adapted from CC-CEDICT (CC BY-SA 4.0), CC-Canto & CC-CEDICT Canto Readings (CC BY-SA 3.0), and JadePass editorial overrides (CC BY 4.0). words.hk and espeak-ng are strictly excluded.
```

## 2. Release Notes (`1.0.0-rc1`, Internal Testing)
```text
Initial release candidate (1.0.0-rc1):
• Complete Line 1 (Episodes 01–05, Hong Kong theme) in Cantonese, Mandarin, and Bridge modes
• Bundled 151,023-entry offline FTS5 dictionary (CC-CEDICT + CC-Canto)
• Pocket Cinema stories (L1–L3), X-Ray Character Lab, L0 Sound Lab, and Tone Duel
• FSRS-6 spaced-repetition review with Undo, Acoustic Tone Colors & Paper Tea light mode
• Local-first Jade Companion Pass, Passport Stamps, Share Cards, and Word of the Day widget
• Zero-permission SAF JSON backup/restore; verified on Android API 37 (16 KB page size)
```

## 3. Google Play Data Safety Form Answers
Because `AndroidManifest.xml` declares **zero network/runtime permissions** and there are **zero third-party analytics/ad SDKs**:
- **Does your app collect or share any of the required user data types?** → **No**
- **Is all of the user data collected by your app encrypted in transit?** → **Not applicable** (no data collected or transmitted)
- **Do you provide a way for users to request that their data be deleted?** → **Not applicable** (users can clear app data or uninstall anytime)
- **Independent security review / ads?** → **No ads**

## 4. Content Rating & Audience
- **Contains ads:** No
- **Target audience:** General / Ages 13+ (or 18+ if keeping simple initially)
- **Violence / Sexual / Profanity / Gambling / User-generated social content:** None (no online chat or public feeds in `1.0.0-rc1`)

## 5. Play Console Pre-Upload Checklist
- [x] Signed `.aab` built & verified: `app/build/outputs/bundle/release/app-release.aab` (`47.41 MiB`, `SHA384withRSA`)
- [x] `tools/preflight_check.sh` exit `0` (`0` `words.hk` leaks, all tests passing)
- [x] Emulator QA verified (`API 37`, `16 KB` page size, Airplane Mode, `360dp` + `1.5x` font scale, Night Market & Paper Tea themes)
- [ ] Enable **Play App Signing** in Google Play Console and upload `app-release.aab` to **Internal Testing**
- [x] Host `docs/privacy-policy.html` at a public HTTPS URL (`https://bamboogardenca-svg.github.io/jadepass/privacy-policy.html`) and paste into Play Console
- [x] Export Play Store visual assets (generated via `tools/build_store_assets.py` into `docs/play_store/`):
  - [x] App icon: `docs/play_store/icon_512x512.png` (`512×512` RGB PNG)
  - [x] Feature graphic: `docs/play_store/feature_graphic_1024x500.png` (`1024×500` RGB PNG)
  - [x] 8 framed phone screenshots (`1080×1920` `9:16` RGB PNGs) in `docs/play_store/screenshots/`
- [x] Add public repository / `dictionary.db` build-script URL (`https://github.com/bamboogardenca-svg/jadepass`) to `SettingsAttributionSheet.kt` for **CC BY-SA 4.0** compliance
- [x] Generate & encode all 32 offline `.ogg` clips (`16` Cantonese + `16` Mandarin, `246.6 KB` total, `openbmb/VoxCPM2` Apache-2.0 synthetic Voice Design anchors, provenance logged in `docs/provenance/audio_build_manifest.json`) matching `app/src/main/assets/audio/audio_manifest.json`
