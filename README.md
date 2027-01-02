# JadePass (`玉通`) — Android App (`1.0.0-rc12` local candidate; `1.0.0-rc11` live on Closed Testing)

An offline-first **Cantonese (`廣東話`) & Mandarin (`普通话`)** learning app built with **Kotlin + Jetpack Compose + Material 3**, designed for English-speaking teens and adults across 5 city lines.

## Modules (4 Clean Modules)
- **`:core-srs`** — Pure Kotlin/JVM **FSRS v6** scheduler (21 default parameters, pure UTC epoch millis) + unit tests.
- **`:core-dsp`** — Pure Kotlin/JVM MPM pitch tracker, log-semitone Chao 1–5 normalization, DTW matcher, and checked-tone evaluation + unit tests.
- **`:feature-social`** — Vinyl companions (`叮叮貓`, `燈籠狐`, `點心熊貓`, `墨鶴`), Stages 1–5 evolution, anti-grind Mastery Score caps, badges, and local-only Pace Goals + unit tests.
  - **`:app`** — Native Android Jetpack Compose app (`minSdk 26`, `compileSdk 36`, `targetSdk 36`; **source version `versionCode 12` / `1.0.0-rc12` — LOCAL CANDIDATE, uncommitted/not uploaded**; **live Play Closed Testing release remains `versionCode 11` / `1.0.0-rc11`** published 2027-01-02 (released Jan 2 12:23 AM; rc10 `versionCode 10` superseded), R8 full mode, Room `exportSchema = true`):
  - **Calm Night Market (Dark) & Paper Tea House (Light)** themes with WCAG AA tokens and Okabe-Ito CVD-safe tone ramp.
  - **5-Tab Navigation:** `Home` (5 city lines: Hong Kong, Guangzhou, Beijing, Taipei & Cross-Border Slang — 25 episodes + L0 Sound Lab + 26-character X-Ray Lab), `Read` (Pocket Cinema 11 `Easy` / `Mid` / `Challenging` stories), `Search` (offline 151,023-entry FTS5 dictionary), `Review` (FSRS-6 swipe cards + Undo quota restore + Practice ahead), and `Share` (28 Bridge Cards + Companion Pass).
  - **Tone Duel:** All 6 Cantonese tones (`T1–T6`) + checked `-t` contour practice.
  - **Strictly Isolated Databases:** `user_data.db` (Room 2.7 + `BundledSQLiteDriver`, backed up via Auto Backup allowlist & SAF JSON export/import) stays completely separate from read-only `dictionary.db` (`noBackupFilesDir`, `SQLITE_OPEN_READONLY`, zero `ATTACH`).
  - **Offline Opus Pack (`AudioPlayer`):** Automatically resolves `assets/audio/audio_manifest.json` (**`286 audio files · 312 clip IDs`**, `3,528,372 B` / `~3.36 MiB` — 129 zh-HK files / 140 clip IDs re-voiced with Pica (Apache-2.0), 12 retained zh-HK files / 13 clip IDs + all zh-CN/zh-TW files on VoxCPM2 (Apache-2.0); native-ear review 286/286 files accepted, 0 review flags pending — 275 prior + 11 DSP retake files owner-accepted 2027-01-01, see docs/qa/rc8/RETAKE_SIGNOFF.md) via 3-tier `AudioClipCatalog` + singleton Media3 `ExoPlayer` (`0.75× / 1.0× / 1.25×`), covering all 25 episodes, 11 stories, 39 review cards (`78/78` sides), and `28/28` share cards fully offline. Story/Sound Lab/Line-1 content clips resolve by explicit clip IDs (`verify_kotlin_sync.py --strict-assets` enforces **312/312** manifest IDs: 307 explicit + 4 legacy onboarding text-resolved + 1 alias `rev_mgoi_cmn -> sc_gz_thanks_cmn`); `ContentClipIdResolverTest` asserts every active content clip resolves without text fallback.

## Build & Verify
```bash
# Run full pre-flight suite (Python dict tests, DB/license gate, audio manifest check, JVM + Android unit tests)
bash tools/preflight_check.sh

# Release-signing pre-check (validates keystore.properties / JADEPASS_* values; never prints secrets)
bash tools/preflight_check.sh --release

# Offline signing-gate tests (fake values in a temp dir; never touches real keystore.properties)
bash tools/test_preflight_check.sh

# Assemble debug & release APKs + Play Store App Bundle (.aab)
gradle --no-daemon :app:assembleDebug :app:assembleRelease :app:bundleRelease
```
Release packaging tasks (`assembleRelease`, `bundleRelease`, `signReleaseBundle`, …) require release signing (`keystore.properties` or `JADEPASS_*` env vars — see `tools/SIGNING_SETUP.md`); without it they fail unless a local smoke build explicitly opts in with `-PallowDebugRelease=true`. There is no silent debug fallback.
AAB verification after a release build: `python tools/verify_release_aab.py` (version, merged release manifest permissions/version, audio file count/bytes, provenance SHA-256, signer alias `JADEPASS` via `jarsigner -verify`).
Compose instrumentation tests: **PASS 21/21** for the rc12 local candidate on isolated API 30 (`ubvodx86`, `emulator-5556`) on 2027-01-02 (`docs/qa/rc12/evidence/connected_api30_rc12_full_rerun.xml/.log`); rc11 passed **13/13** on API 30 on 2027-01-01 (`docs/qa/rc11/evidence/connected_api30_rc11_13of13.xml`); historical rc10 run passed 13/13 on API 37 (`Pixel_8_Virtual`) + API 30 (`docs/qa/rc9/evidence/40_connected_api37.*`, `41_connected_api30.xml`).
Current live release: **`1.0.0-rc11`** (`versionCode = 11`) — committed as `8a9dfe6` and pushed to `origin/main` (GitHub Actions CI run `53249614320` success), **published on Play Closed Testing 2027-01-02** (Play Console: `Available to selected testers · 1 version code · Released on Jan 2 12:23 AM`; 178 countries/regions; 1 debug-symbol warning only; rc10 superseded), and uploaded to **Internal app sharing** 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; share link not stored in repo). Play Console Main store listing full description + 8 refreshed rc11 phone screenshots uploaded/submitted for review 2027-01-02 (`2 changes sent for review`; `Changes in review`); local store assets committed `afe6e94`. Final emulator QA on API 30: P1-1..P1-6, XL-TD, XL-XR, C1.1 early-frame cold starts, C1.2 bounds/strips, C2.1 cold start/audio smoke, C2.3 verified/no-op, C4.1 cleanup PASS; C1.3 code/static PASS (runtime widget/backup UI not exercised); connected instrumentation 13/13 PASS. See [docs/qa/rc11/RELEASE.md](docs/qa/rc11/RELEASE.md) and [docs/qa/rc11/EMULATOR_QA_2027-01-01.md](docs/qa/rc11/EMULATOR_QA_2027-01-01.md) (historical rc10: [docs/qa/rc10/RELEASE.md](docs/qa/rc10/RELEASE.md)).

**Local candidate (2027-01-02): `1.0.0-rc12`** (`versionCode = 12`) — Wave C2 usability build (U1 per-syllable tone rendering Lines 2–5; U2 global `Aa` script consistency; U3 accessibility semantics/cleanup; U4/Phase 0 runtime checks where applicable), **NOT committed, NOT pushed, CI not run, NOT uploaded to Play**; rc11 remains live. Rebuilt AAB `53,709,067` B SHA-256 `39904366d0ed702927d5823f5445da0c8b526435b83543efd58ffe0a2da12a1d`; APK `54,899,145` B SHA-256 `283588fe36ef80c629ebbbaf8e85fb2387fc59cb2146a09c397e0ee325adba15`; `verify_release_aab.py` 9/9 PASS; deterministic gates PASS with one pre-existing manifest-sync WARN (`Line4Content.kt ep_20 mando turn1`); connected instrumentation **21/21 PASS** on API 30 `emulator-5556`; emulator QA **PASS** (`docs/qa/rc12/EMULATOR_QA_2027-01-02.md`); audio truth unchanged (`286`/`312`/`3,528,372` B). Known limits: physical/TalkBack/BT/API matrix/TTS fallback/colorblind runtime/widget launcher render/StrictMode not run; uiautomator XML doesn't expose Compose `Role.Tab`/`progressBarRangeInfo`. See [docs/qa/rc12/RELEASE.md](docs/qa/rc12/RELEASE.md).

## Key Docs
- [LOCAL_HANDOFF.md](LOCAL_HANDOFF.md) — checklist for moving the project to your local machine and shipping to Google Play.
- [tools/SIGNING_SETUP.md](tools/SIGNING_SETUP.md) — production upload keystore setup (`keystore.properties` or `JADEPASS_*` env vars).
- [tools/build_dicts/ATTRIBUTION_AND_SOURCES.md](tools/build_dicts/ATTRIBUTION_AND_SOURCES.md) — CC BY-SA 4.0 / 3.0 / CC BY 4.0 dictionary sources, checksums, and rebuild command.
- [app/src/main/assets/audio/README.md](app/src/main/assets/audio/README.md) — native Opus audio pack encoding specs & drop-in contract.
