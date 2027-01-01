# JadePass (`玉通`) — Android App (`1.0.0-rc5`)

An offline-first **Cantonese (`廣東話`) & Mandarin (`普通话`)** learning app built with **Kotlin + Jetpack Compose + Material 3**, designed for English-speaking teens and adults across 5 city lines.

## Modules (4 Clean Modules)
- **`:core-srs`** — Pure Kotlin/JVM **FSRS v6** scheduler (21 default parameters, pure UTC epoch millis) + unit tests.
- **`:core-dsp`** — Pure Kotlin/JVM MPM pitch tracker, log-semitone Chao 1–5 normalization, DTW matcher, and checked-tone evaluation + unit tests.
- **`:feature-social`** — Vinyl companions (`叮叮貓`, `燈籠狐`, `點心熊貓`, `墨鶴`), Stages 1–5 evolution, anti-grind Mastery Score caps, badges, and local-only Pace Goals + unit tests.
- **`:app`** — Native Android Jetpack Compose app (`minSdk 26`, `compileSdk 36`, `targetSdk 36`, `versionCode 5`, R8 full mode, Room `exportSchema = true`):
  - **Calm Night Market (Dark) & Paper Tea House (Light)** themes with WCAG AA tokens and Okabe-Ito CVD-safe tone ramp.
  - **5-Tab Navigation:** `Line` (5 city lines: Hong Kong, Guangzhou, Beijing, Taipei & Cross-Border Slang — 25 episodes + L0 Sound Lab + 26-character X-Ray Lab), `Read` (Pocket Cinema `Easy` / `Mid` / `Challenging` stories), `Search` (offline 151,023-entry FTS5 dictionary), `Review` (FSRS-6 swipe cards + Undo quota restore + Practice Ahead), and `Cards` (28 Bridge Cards + Companion Pass).
  - **Tone Duel:** All 6 Cantonese tones (`T1–T6`) + checked `-t` contour practice.
  - **Strictly Isolated Databases:** `user_data.db` (Room 2.7 + `BundledSQLiteDriver`, backed up via Auto Backup allowlist & SAF JSON export/import) stays completely separate from read-only `dictionary.db` (`noBackupFilesDir`, `SQLITE_OPEN_READONLY`, zero `ATTACH`).
  - **Offline Opus Pack (`AudioPlayer`):** Automatically resolves `assets/audio/audio_manifest.json` (`312/312` clip IDs / `286` unique `.ogg` files, `~3.36 MiB` — 129 zh-HK clips re-voiced with Pica (Apache-2.0), 12 retained zh-HK takes + all zh-CN/zh-TW takes on VoxCPM2 (Apache-2.0)) via 3-tier `AudioClipCatalog` + singleton Media3 `ExoPlayer` (`0.75× / 1.0× / 1.25×`), covering all 25 episodes, 11 stories, 39 review cards (`78/78` sides), and `28/28` share cards fully offline.

## Build & Verify
```bash
# Run full pre-flight suite (Python dict tests, DB/license gate, audio manifest check, JVM + Android unit tests)
bash tools/preflight_check.sh

# Assemble debug & release APKs + Play Store App Bundle (.aab)
gradle --no-daemon :app:assembleDebug :app:assembleRelease :app:bundleRelease
```

## Key Docs
- [LOCAL_HANDOFF.md](LOCAL_HANDOFF.md) — checklist for moving the project to your local machine and shipping to Google Play.
- [tools/SIGNING_SETUP.md](tools/SIGNING_SETUP.md) — production upload keystore setup (`keystore.properties` or `JADEPASS_*` env vars).
- [tools/build_dicts/ATTRIBUTION_AND_SOURCES.md](tools/build_dicts/ATTRIBUTION_AND_SOURCES.md) — CC BY-SA 4.0 / 3.0 / CC BY 4.0 dictionary sources, checksums, and rebuild command.
- [app/src/main/assets/audio/README.md](app/src/main/assets/audio/README.md) — native Opus audio pack encoding specs & drop-in contract.
