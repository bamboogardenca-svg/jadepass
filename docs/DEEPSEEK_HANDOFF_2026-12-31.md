# JadePass (`玉通`) — Complete Engineering, Audio & Release Handoff (for DeepSeek Agent)

> **Date:** 2026-12-31 (authored at **rc6**; rc7/rc8/rc10/rc11 status notes updated 2027-01-01; **rc12 local-candidate status added 2027-01-02**)
>
> **Repo:** `d:\PlayGround\JadePass` (`https://github.com/bamboogardenca-svg/jadepass`, branch `main`)
>
> **Current state:** **LOCAL CANDIDATE (2027-01-02): `1.0.0-rc12` (`versionCode = 12`) — Wave C2 usability build (U1 per-syllable tone rendering Lines 2–5; U2 global `Aa` script consistency; U3 accessibility/cleanup; U4/Phase 0 runtime checks where applicable) — is the current source version in `app/build.gradle.kts` in the uncommitted working tree; NOT committed, NOT pushed, GitHub Actions CI NOT run, NOT uploaded to Play.** Rebuilt rc12 AAB `53,709,067` B SHA-256 `39904366d0ed702927d5823f5445da0c8b526435b83543efd58ffe0a2da12a1d`, APK `54,899,145` B SHA-256 `283588fe36ef80c629ebbbaf8e85fb2387fc59cb2146a09c397e0ee325adba15`; `verify_release_aab.py` 9/9 PASS; deterministic gates PASS (one pre-existing manifest-sync WARN `Line4Content.kt ep_20 mando turn1`); connected instrumentation **21/21 PASS** on isolated API 30 `emulator-5556`; emulator QA **PASS** (`docs/qa/rc12/EMULATOR_QA_2027-01-02.md`); audio truth unchanged (`286`/`312`/`3,528,372` B). Known limits: physical/TalkBack/BT/API matrix/TTS fallback/colorblind runtime/widget launcher render/StrictMode not run; uiautomator XML doesn't expose Compose `Role.Tab`/`progressBarRangeInfo`. **`1.0.0-rc11` (`versionCode = 11`) remains the LIVE Play Closed Testing release** — committed as `8a9dfe6` on `origin/main` (GitHub Actions CI run `53249614320` success), published on Play Closed Testing 2027-01-02 (Play Console `Available to selected testers`, `Released on Jan 2 12:23 AM`, 178 countries/regions; rc10 superseded), and uploaded to Internal app sharing 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; share link not stored in repo). Play Console Main store listing full description + 8 refreshed rc11 phone screenshots uploaded/submitted for review 2027-01-02 (`2 changes sent for review`; `Changes in review`); local store assets committed `afe6e94`. Final rc11 build (2027-01-01: AAB `53,678,587` B SHA-256 `ced03963fab4fb7c15d426c8b1e3c7e64fb836d1e88384ee2bd36b8f4dc3c052`, QA APK `54,899,145` B SHA-256 `5229cb1998e04a5424cb86aad22741b2311b85499f88294b236cb7c0f53ce01c`): verifier 9/9 PASS; Python gates PASS; 96 JVM tests PASS; connected instrumentation **13/13 PASS on API 30 `ubvodx86`**; final emulator QA: P1-1..P1-6, XL-TD (T3 tap captured), XL-XR, C1.1 four-combination early-frame cold starts, C1.2 bounds/strips, C2.1 cold start/About/audio smoke PASS; C1.3 code/static PASS (runtime widget/backup UI not exercised); C2.3 verified/no-op; C4.1 cleanup done (`_staging/` removed). **Pending:** physical/TalkBack/BT/API matrix, C1.3 runtime widget/backup UI, C1.1 frame-exact/API31+, C2.1 StrictMode capture, store-listing review publication, rc12 owner review/commit/push/upload; Wave D deferred. See `docs/qa/rc12/RELEASE.md`, `docs/qa/rc11/RELEASE.md`, `docs/qa/rc11/EMULATOR_QA_2027-01-01.md`. **Play state:** rc11 (`1.0.0-rc11`, versionCode 11) is the live Closed Testing release (`Available to selected testers`, released Jan 2 12:23 AM; rc10 superseded); Internal app sharing has rc11 uploaded 2027-01-01 11:57 PM, expires 2027-03-02 11:57 PM, and rc10 uploaded 4:17 PM, expires 2027-03-02 4:17 PM; `JadePass Testing` list has 3 users; **14-day clock NOT started**. Store listing changes are in review. rc12 has NOT been uploaded anywhere.
>
> **Purpose:** Self-contained takeover guide covering codebase architecture, local build/signing setup, **Colab + Google Drive VoxCPM2 Content Factory coordination**, canonical DSP/audio specs, Google Play status, verified artifacts, known pitfalls, and every remaining P0/P1/P2 item.

---

## 1. Executive Snapshot (Verified as of `2026-12-31`; rc7/rc8/rc10/rc11 updates noted)

| Item | Verified Value |
| :--- | :--- |
| **App / Package ID** | `JadePass: Canto & Mandarin` (`app.jadepass`) |
| **Latest Release Candidate** | **LOCAL CANDIDATE (2027-01-02): `1.0.0-rc12` (`versionCode = 12`) — Wave C2 usability build (U1–U3 + U4/Phase 0 runtime checks where applicable); uncommitted working tree, NOT pushed, CI not run, NOT uploaded to Play.** Rebuilt AAB `53,709,067` B SHA-256 `39904366d0ed702927d5823f5445da0c8b526435b83543efd58ffe0a2da12a1d`; APK `54,899,145` B SHA-256 `283588fe36ef80c629ebbbaf8e85fb2387fc59cb2146a09c397e0ee325adba15`; verifier 9/9 PASS; deterministic gates PASS (one pre-existing manifest-sync WARN `Line4Content.kt ep_20 mando turn1`); connected instrumentation **21/21 PASS** on isolated API 30 `emulator-5556`; emulator QA **PASS**; physical/TalkBack/BT/API matrix/TTS fallback/colorblind runtime/widget launcher render/StrictMode not run. **LIVE: `1.0.0-rc11` (`versionCode = 11`) — published on Closed Testing 2027-01-02 (`Released on Jan 2 12:23 AM`, available to selected testers, 178 countries/regions; rc10 superseded), committed `8a9dfe6`, GitHub Actions CI success, Internal app sharing uploaded 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; link not stored); store listing copy + screenshots submitted for review 2027-01-02 (2027-01-01 pre-clock polish, final build)**. rc11 status: 96 JVM tests PASS + final signed AAB verified 9/9 + connected instrumentation 13/13 PASS on API 30 + final emulator QA PASS for P1-1..P1-6/XL-TD/XL-XR/C1.1 early-frame/C1.2/C2.1; C1.3 code/static PASS (runtime widget/backup UI not exercised); C2.3 verified/no-op; C4.1 cleanup done; C3.1 now implemented in the rc12 local candidate (uncommitted); Wave D deferred; rc11 store screenshots recaptured 2027-01-02 (`docs/qa/rc11/captures/` → `docs/play_store/`, 10 verified assets, committed `afe6e94`), uploaded to Play Console Main store listing with updated full description and submitted for review 2027-01-02 (`2 changes sent for review`; `Changes in review`) (`docs/qa/rc11/RELEASE.md`, `docs/qa/rc11/EMULATOR_QA_2027-01-01.md`; rc12 `docs/qa/rc12/RELEASE.md`, `docs/qa/rc12/EMULATOR_QA_2027-01-02.md`). **Live Play state:** **rc11 is published on Closed Testing** (`Available to selected testers`, released Jan 2 12:23 AM, 178 countries/regions; rc10 superseded); Internal app sharing has rc11 uploaded 11:57 PM expires 2027-03-02 11:57 PM and rc10 uploaded 4:17 PM expires 2027-03-02 4:17 PM; `JadePass Testing` list has 3 users; 14-day clock not started; rc12 not uploaded. rc8 (`8`, commit `22dd0c4`) and rc7 (`7`, commit `8c25834`) are historical. rc10 historical record: `docs/qa/rc10/RELEASE.md`. |
| **Signed AAB (Google Play)** | rc6 values were `50.74 MiB` (`53,206,717` bytes), signed `META-INF/JADEPASS.RSA`. **On disk now (rebuilt 2027-01-02) is the rc12 LOCAL CANDIDATE AAB — `53,709,067` bytes, SHA-256 `39904366d0ed702927d5823f5445da0c8b526435b83543efd58ffe0a2da12a1d`, signed `JADEPASS` — verified by `tools/verify_release_aab.py` → `RESULT: PASS` (9/9 checks; version 12 / 1.0.0-rc12; merged release manifest only self-permission; 286 `.ogg` / `3,528,372` B; `cmn_ep11_t2_cmn.ogg` SHA matches provenance); NOT uploaded/committed/pushed.** The **rc11 release** final AAB (LIVE on Closed Testing) is **`53,678,587` bytes**, SHA-256 `ced03963fab4fb7c15d426c8b1e3c7e64fb836d1e88384ee2bd36b8f4dc3c052`, signed `JADEPASS` — verified 2027-01-01 by `tools/verify_release_aab.py` → `RESULT: PASS` (9/9 checks; version 11 / 1.0.0-rc11). **Published on Play Closed Testing 2027-01-02 (`Released on Jan 2 12:23 AM`, available to selected testers); Internal app sharing uploaded 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; link not stored).** *(Historical AABs: rc10 `53,620,443` B `211b4992…050b`; rc8 `53,615,170` B `7961caae…54b0`; rc7 `53,584,238` B — superseded.)* |
| **Signed APK (sideload / QA)** | rc6-time value was `51.98 MiB` (`54,509,031` bytes), `minSdk = 26`, `targetSdk = 36`, `CN=jamescen, O=bamboogarden`; on-disk `app/build/outputs/apk/release/app-release.apk` is now the **rc12 local-candidate QA release APK** — **`54,899,145` B, SHA-256 `283588fe36ef80c629ebbbaf8e85fb2387fc59cb2146a09c397e0ee325adba15`** (rebuilt 2027-01-02). rc11 final QA release APK (LIVE on Closed Testing): **`54,899,145` B, SHA-256 `5229cb1998e04a5424cb86aad22741b2311b85499f88294b236cb7c0f53ce01c`**. Earlier rc11 APKs in QA report: `9e1e40ca…`, `9cdd0728…`, `e81f7399…`, `dc564366…`. *(Historical rc10 APK: `54,881,405` B, SHA-256 `4c7937b6…1464`.)* |
| **Offline Dictionary** | `app/src/main/assets/databases/dictionary.db` — **`151,023` entries**, `41,547,786` B compressed / `86,982,656` B raw (`dictionary_manifest.json` alongside); **0 `words.hk` leaks** |
| **Bundled Opus Audio** | **`312/312` manifest clip IDs** across **`286` unique `.ogg` files** (**`3.36 MiB`** / `3,528,372` B, under `4096 KB` hard cap); zh-HK re-voiced with Pica (129 files, 2026-12-31) + 12 retained VoxCPM2; zh-CN/zh-TW 11 VoxCPM2 retakes merged 2027-01-01 (native-ear review 286/286 accepted, 0 review flags pending; 275 prior + 11 retake files owner-accepted 2027-01-01) |
| **Audio Coverage (HONEST)** | **100% bundled:** all 25 episodes (5 cities), L0 Sound Lab, all 11 Pocket Cinema stories, all 6 Tri-Bridge share cards, all **`28/28`** share cards, all **`78/78`** review-card sides — zero TTS fallback. Engine mix: zh-HK = 129 Pica (Apache-2.0) + 12 retained VoxCPM2 (owner preferred old / fallback); zh-CN/zh-TW = VoxCPM2 (Apache-2.0). See Section 6. |
| **Latest Build Gate Result** | rc6-era result: `:app:testDebugUnitTest :app:assembleRelease :app:bundleRelease --no-daemon` → `BUILD SUCCESSFUL in 8m 18s` (only expected AGP `8.6.1` vs `compileSdk 36` advisory warning). **rc8 build PASSED (2027-01-01):** `BUILD SUCCESSFUL in 5m 40s`. **rc10 build (2027-01-01):** 96 JVM tests PASS; signed rc10 AAB; verifier 9/9; Compose PASS 13/13 on API 37 + API 30 (`docs/qa/rc10/RELEASE.md`). **rc11 final build (2027-01-01):** **96 JVM tests (app 73 / feature-social 9 / core-srs 8 / core-dsp 6, 0 failures/errors)**; final signed AAB `53,678,587` B SHA-256 `ced03963…c052`, final QA APK `5229cb19…e01c`; `tools/verify_release_aab.py` `RESULT: PASS` 9/9; Python gates exit 0; **connected instrumentation 13/13 PASS on API 30 `ubvodx86`**. Release record `docs/qa/rc11/RELEASE.md`. **rc12 local candidate (2027-01-02):** `:core-srs:test :core-dsp:test :feature-social:test :app:testDebugUnitTest :app:bundleRelease :app:assembleRelease` PASS; rebuilt AAB `53,709,067` B SHA-256 `39904366…2a12a1d`, APK `54,899,145` B SHA-256 `283588fe…5adba15`; `verify_release_aab.py` 9/9 PASS; Python gates PASS (one pre-existing manifest-sync WARN); **connected instrumentation 21/21 PASS on isolated API 30 `emulator-5556`**; emulator QA PASS. Not committed/pushed/uploaded. Release record `docs/qa/rc12/RELEASE.md`. |
| **Python Gates (all PASS)** | `check_audio_pack.py --strict` (`312/312`, `3445.7 KB`, `0` orphans, `0` hash mismatches), `lint_content_factory.py` (`0` errors, `0` warnings after the documented 3-entry `slang_warning_allowlist` in `lexicon_rules.json`), `verify_kotlin_sync.py --strict-assets` (**rc12: 307 explicit + 4 legacy onboarding text-resolved + 1 alias = 312/312 manifest IDs**, 286 pack entries; 24 episodes / 32 story paragraphs / 78 review sides / 28 share cards / 16 SoundDrillOptions), `tools/content_factory/check_pack_drift.py` (0 drift, 11 active packs / 286 entries), `tools/content_factory/check_content_manifest_sync.py` (OK; 1 pre-existing untracked drift WARN `Line4Content.kt ep_20 mando turn1` 拍支影片 vs audio 拍個影片 — pre-existing, not introduced by rc12), `bash tools/test_preflight_check.sh` (9/9 PASS) — re-run 2027-01-02 for rc12 |
| **CI Status** | `.github/workflows/ci.yml` enforces `--strict-assets` on `push`/`pull_request` to `main`, and also runs `check_content_manifest_sync.py`, `check_pack_drift.py` and the offline preflight signing-gate test step; GitHub Actions CI run `53249614320` for rc11 commit `8a9dfe6` **completed success** (3m39s; 2027-01-02T04:42:05Z), and the Pages deployment succeeded. B2.1 shell tests exist (`tools/test_preflight_check.sh`, 9/9 PASS locally). |
| **Play Store Screenshots** | `docs/play_store/` icon `512×512`, feature graphic `1024×500`, `screenshots/01..08_*.png` (`1080×1920`, RGB no alpha) — **refreshed 2027-01-02 for rc11**: 8 captures from the rc11 release APK on isolated AVD `rc11_capture` (API 30, 1080x1920, gesture nav) in `docs/qa/rc11/captures/` → `tools/build_store_assets.py --captures docs/qa/rc11/captures` → 10 verified RGB assets in `docs/play_store/` (output `docs/qa/rc11/evidence/store_assets_rc11_build_output.txt`, hashes `store_assets_rc11_sha256.txt`, notes `store_assets_rc11_capture_notes.txt`). **The refreshed full description and 8 screenshots were uploaded to Play Console Main store listing and submitted for review 2027-01-02 (`2 changes sent for review`; `Changes in review`); the live listing remains old until review completes.** Historical rc10 refresh: 7 rc9 captures + `capture_08_bridge_cards.png` refreshed from the rc10 release APK (`docs/qa/rc9/captures/`; `docs/qa/rc10/evidence/80_build_store_assets_output.txt`, `81_asset_verify.txt`). |
| **Google Play Status** | Personal dev account `bamboogarden` **verified**; App Content declarations complete; Internal Testing active (`JadePass Testing`); user uploads `.aab` **manually**. **Current Play state:** Closed Testing has **rc11 (`1.0.0-rc11`, versionCode 11) published and available to selected testers** (released Jan 2 12:23 AM, 178 countries/regions; rc10 superseded); Internal app sharing has **rc11** (uploaded 2027-01-01 11:57 PM, expires 2027-03-02 11:57 PM; share link not stored in repo) and rc10 (uploaded 4:17 PM, expires 2027-03-02 4:17 PM); tester list `JadePass Testing` has **3 users**; **14-day clock not started**. Main store listing full description + 8 phone screenshots submitted for review 2027-01-02 (`Changes in review`). **rc12 local candidate is NOT uploaded to Play/Internal app sharing; owner review pending.** See Section 7 and `docs/qa/rc8/PLAY_ROLLOUT.md`. |

### Recent Git History (`main`) — historical log through rc6 (later commits: `8c25834` rc7, `e2aae29`…`d9d31f5` zh-CN/zh-TW QA & retakes, `6beecc0` Reading & translation size, `3e0f3ff`/`9f86fd5` verification + wave plan)
```text
a5a5233 release: 1.0.0-rc6 (versionCode 6) - wire Line-1 review clips, enforce --strict-assets in CI/preflight, Undo guard, themed Snackbar & honest docs
c67c7ea release: 1.0.0-rc5 (versionCode 5) — 307/307 polished offline VoxCPM2 clips (281 .ogg, 3.07 MiB)
747a0be content+audio: rc5 script/Jyutping/Pinyin/Tri-Bridge fixes, local ffmpeg polish (105 files, 3.01 MiB) & polish_rc5.json
bfb9f38 docs: add 3-part content, script & 268-file audio deep-dive audit
4e484d7 release: bump to 1.0.0-rc4 (versionCode 4) with 288/288 offline VoxCPM2 audio
20e52d7 audio: merge 169 new VoxCPM2 Opus clips -> 288/288 offline coverage (3.18 MiB, --strict-assets green)
992875a 1.0.0-rc3: fix ShareCard export, Undo quota, X-Ray 16 chars, Companion metrics, docs sync, store screenshots & Colab packs
80754b7 docs(backlog): add 16-item X-Ray fix and 2-tier char_xray.db hybrid design
689216f docs(backlog): log 1.0.0-rc3/1.0.0 polish, Easy/Mid/Challenging, script & audio items
84d8e26 fix(ci): restore +x on gradlew/preflight_check.sh and add Content Factory checks
851dd59 chore(release): bump targetSdk/compileSdk to 36, versionCode 2 (1.0.0-rc2), enable symbol table
1dd3481 docs(store): update Play Store listing for 5 cities and prep line_01_story_fix pack
```

---

## 2. Hard Rules & Non-Negotiable Constraints

1. **Honest claims only:** State exact counts: **`286 audio files · 312 clip IDs`** (`3,528,372` B), **`78/78` review sides**, **`28/28` share cards fully offline**, zero TTS fallback; zh-HK = 129 Pica files (140 clip IDs) + 12 retained VoxCPM2 files (13 clip IDs), zh-CN/zh-TW = VoxCPM2. The former Line-1 gap is closed: `rev_mgoi_mafanni_cmn` (麻烦你) + `sc_hk_eat_yue` / `sc_hk_tea_yue` are bundled; manifest `rev_mgoi_cmn` remains as an alias of `sc_gz_thanks_cmn` (shared file says 谢谢) and is not wired to the `麻烦你` side.
2. **Room database locked at `version = 1`:** Do **not** trigger destructive migrations in `UserDatabase.kt`. Persist new scalar flags (like quota dates or history) in `PrefsStore.kt` + `BackupManager.kt` unless a real Room migration is explicitly planned and tested.
3. **Keep global `Aa` script toggle:** Users switch `HK Trad` / `TW Trad` / `CN Simp` globally. Keep languages named **`Cantonese`** and **`Mandarin`** everywhere (regional accents/vocab live inside city line scenarios, not separate language silos).
4. **Never commit secrets or raw assets:** Never stage `keystore.properties`, `*.jks`, `*.keystore`, `local.properties`, raw WAV files, or untracked emulator screenshot dumps.
5. **Excluded / Quarantined Sources (STRICT):**
   - **Dictionary:** `words.hk` is strictly forbidden (automated gate checks 0 occurrences in `dictionary.db`).
   - **Audio / TTS:** `espeak-ng`, `edge-tts`, `seed-tts` free-tier outputs, and **self-hosted `fishaudio/s2-pro` open weights** (Research/non-commercial license) are strictly excluded.
   - **Approved Plan B audio fallbacks (commercial terms OK):**
     - **Azure Neural TTS** (`zh-HK-WanLungNeural`, `zh-TW-HsiaoChenNeural` / `zh-TW-YunJheNeural`, `zh-CN-XiaoxiaoNeural`)
     - **Fish Audio paid API** (pay-as-you-go — **NOT** self-hosted weights or free web tier)
     - **Direct consented human recordings** (log written consent in provenance)
6. **Windows PowerShell 5.1 syntax:** The local shell is PowerShell 5.1 — use `;` (never `&&` or `||`), and pipe inline Python scripts via `@' ... '@ | C:\Python314\python.exe -`.
7. **Google Drive safety:** Never mutate, overwrite, or delete files in Google Drive unless the user explicitly asks.
8. **Click-through honesty:** Report verified outputs only; never mark audio as native-reviewed unless a human native listener listened and passed it.

---

## 3. Local Machine Environment & Build / Signing Commands

### Exact Tool Paths (Windows Host)
- **Workspace:** `d:\Playground\JadePass`
- **JDK 21:** `C:\Users\jcen\tools\jdk-21.0.12.1+1`
- **Android SDK:** `C:\Users\jcen\AppData\Local\Android\Sdk`
- **Python 3.14:** `C:\Python314\python.exe`
- **Emulator (used in `rc3`/`rc4` QA):** `emulator-5554` (`sdk_gphone16k_x86_64`, API 37, `1080×2400`) — note it may still have an older RC (`rc3`/`rc4`/`rc6`) installed unless you reinstall the current APK. (2027-01-01 verification also used `Pixel_8_Virtual`, API 37, `1080×2400`.)

### Toolchain Versions (`gradle/libs.versions.toml` & `app/build.gradle.kts`)
- **AGP:** `8.6.1` *(advisory warning with `compileSdk = 36`, tested up to `35`)*
- **Kotlin:** `2.0.21` | **KSP:** `2.0.21-1.0.27`
- **SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, `buildToolsVersion = "36.0.0"`
- **Compose BOM:** `2024.10.01` | **Navigation Compose:** `2.8.5` | **DataStore:** `1.1.1`
- **Room:** `2.7.0` + `androidx.sqlite:sqlite-bundled:2.5.0` (bundled SQLite 3.46+ for deterministic FTS5 on API 26–36)
- **Media3 ExoPlayer:** `1.4.1` | **Coroutines:** `1.9.0` | **JUnit:** `4.13.2`
- **Release build:** `isMinifyEnabled = true`, `isShrinkResources = true`, `ndk { debugSymbolLevel = "SYMBOL_TABLE" }`

### Signing Configuration (`app/build.gradle.kts` & `tools/SIGNING_SETUP.md`)
`app/build.gradle.kts` loads signing from either:
1. Env vars (highest priority, for CI): `JADEPASS_KEYSTORE_PATH`, `JADEPASS_STORE_PASSWORD`, `JADEPASS_KEY_ALIAS`, `JADEPASS_KEY_PASSWORD`
2. Git-ignored root file `keystore.properties` (already configured on this machine — **do NOT read/print its passwords into git or logs**)

> **Note (updated rc8, 2027-01-01):** The silent debug fallback is **gone**. In the current working tree, release packaging tasks (`assembleRelease`, `bundleRelease`, `signReleaseBundle`, …) fail via a Gradle `taskGraph.whenReady` guard when release signing is absent unless a local smoke build passes `-PallowDebugRelease=true`; `tools/preflight_check.sh --release` validates the 4 signing inputs first (never prints secrets), and `tools/verify_release_aab.py` checks `jarsigner -verify` + signer alias `JADEPASS` (not debug). Always verify `META-INF/JADEPASS.RSA` (AAB) or `apksigner verify --print-certs` (APK) before handing a build to the user for Play upload.

### Standard Verification & Build Commands (PowerShell 5.1)
```powershell
# 1. Python dictionary, audio & Content Factory strict gates (fast, run before every commit)
C:\Python314\python.exe -m unittest discover -s tools/build_dicts -v
C:\Python314\python.exe tools/build_audio/check_audio_pack.py --strict
C:\Python314\python.exe tools/content_factory/lint_content_factory.py
C:\Python314\python.exe tools/content_factory/verify_kotlin_sync.py --strict-assets

# 2. Full unit tests + signed release APK & AAB (slow: ~6-8 min due to R8)
$env:JAVA_HOME = "C:\Users\jcen\tools\jdk-21.0.12.1+1"
$env:ANDROID_HOME = "C:\Users\jcen\AppData\Local\Android\Sdk"
.\gradlew.bat :core-srs:test :core-dsp:test :feature-social:test :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease --no-daemon

# 3. Full bash preflight (in Git Bash / WSL / CI)
bash tools/preflight_check.sh
```

> **Note on `versionCode`:** Google Play strictly requires incrementing `versionCode` on every upload. Current `app/build.gradle.kts` is **`12`** (`"1.0.0-rc12"`) — **LOCAL CANDIDATE only, uncommitted, not pushed, CI not run, not uploaded to Play** (rebuilt AAB `53,709,067` B `39904366…2a12a1d`; APK `54,899,145` B `283588fe…5adba15`; verifier 9/9; deterministic gates PASS with one pre-existing manifest-sync WARN; connected instrumentation 21/21 on API 30; emulator QA PASS; audio truth unchanged `286`/`312`/`3,528,372` B; see `docs/qa/rc12/RELEASE.md`). **`11`** (`"1.0.0-rc11"`), committed as **`8a9dfe6`**, **remains the LIVE release published on Play Closed Testing 2027-01-02** (`Released on Jan 2 12:23 AM`, available to selected testers; rc10 superseded), and uploaded to Internal app sharing 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; link not stored) (final AAB `53,678,587` B `ced03963…c052`; QA APK `54,899,145` B `5229cb19…e01c`; verifier 9/9; connected instrumentation 13/13; final emulator QA PASS with C1.3 runtime widget/backup UI not exercised, see `docs/qa/rc11/RELEASE.md`); **`10`** (`"1.0.0-rc10"`, rc10 AAB `53,620,443` B `211b4992…050b`) is **superseded on Closed Testing by rc11** (was published 2027-01-01; Internal app sharing has rc10 and rc11; 3 testers; 14-day clock not started); `8` (`"1.0.0-rc8"`, commit `22dd0c4`) and `7` (`"1.0.0-rc7"`) are historical (rc6 was `6`, `"1.0.0-rc6"`). rc11 is live on Closed Testing; store listing changes are pending review; rc12 awaits owner review.

---

## 4. Repository & Architecture Map

### Modules
- `app/` — Android Compose app, Room DB (`user_data.db`), offline dictionary repo, Media3 audio player, widget, 5 city lines.
- `core-srs/` — Pure JVM FSRS-6 scheduler (`FsrsModels.kt`, `FsrsScheduler.kt`, `FsrsSchedulerTest.kt`).
- `core-dsp/` — Pure JVM pitch detection for Tone Duel (`PitchEngine.kt`, `PitchEngineTest.kt`).
- `feature-social/` — Pure JVM Companion Pass / incentives logic (`MasteryIncentives.kt`, `MasteryIncentivesTest.kt`).

### Key `app/` Source Files
- **Entry & Theme:** `MainActivity.kt` (themed `Snackbar` at `:426`), `ui/theme/JadePassTheme.kt`, `widget/WordOfTheDayWidget.kt`
- **State / ViewModel:** `vm/JadePassViewModel.kt` (`isGrading` double-tap guard + `try/finally` in `undoLastGrade()`, fresh `_uiState.value` read inside `gradeReviewCard()`, top-level `rollbackNewCardQuota`, `lastAutoPlayedTurnKey` guard)
- **Data Layer (`app/src/main/kotlin/app/jadepass/data/`):**
  - `Models.kt` — Core models (`ChatEpisode`, `StoryParagraph` incl. `mandoLangTag`, `BridgeSharePayload`, `ReviewCard`, etc.)
  - `ContentRegistry.kt` — Aggregates all 5 city lines (`line_hk`, `line_gz`, `line_bj`, `line_tw`, `line_slang`), `activeLineIds`, `allXRayItems` (26 families)
  - `SeedContent.kt` — Line 1 Hong Kong (`ep_01`–`ep_05`), 7 Line-1 review cards, 4 Line-1 share cards
  - `StoryContent.kt` — Line 1 Pocket Cinema stories (`rainy_tram`, `night_photo`, `last_ferry`) + story registry
  - `Line2Content.kt` — Line 2 Guangzhou (`ep_06`–`ep_10`, Uncle Bo `G1_uncle_bo`)
  - `Line3Content.kt` — Line 3 Beijing (`ep_11`–`ep_15`, Auntie Zhang `B1_auntie_zhang`)
  - `Line4Content.kt` — Line 4 Taipei (`ep_16`–`ep_20`, Xiao Lin `T1_xiao_lin`, 5 Tri-Bridge cards)
  - `Line5Content.kt` — Line 5 Cross-Border & Slang (`ep_21`–`ep_25`, all-star cast)
- `AudioPlayer.kt` — **Media3 ExoPlayer** (`OggExtractor`, supports `.ogg` Opus down to API 21+; **never** use `MediaPlayer`/`SoundPool`!). 3-tier `AudioClipCatalog` (`clipId → speaker → text`). `cmn-tw` bucket at `:48–51`, falls back to `cmn` at `:125–126`. `audio/audio_manifest.json` is loaded on an owned `Dispatchers.IO` scope via `Deferred` with safe empty fallback (C2.1 DONE in rc11; previously main-thread P2 item fixed).
  - `DictionaryRepository.kt` — First-launch `82.95 MiB` `dictionary.db` copy from `assets/databases/` strictly on `Dispatchers.IO` via atomic `.tmp` rename.
  - `UserDatabase.kt` — Room `version = 1` (`user_data.db`).
  - `PrefsStore.kt` & `BackupManager.kt` — Preferences, `autoPlayAudio`, `activeLineId`, new-card quota persistence (`newCardQuotaDate`, `newCardsStudiedToday`, `extraNewCardsGranted`), offline backup/restore.
  - `ShareCardExporter.kt` — PNG export (`resolveChooserFlags(context is Activity)` fixes `FLAG_ACTIVITY_NEW_TASK`).
- **UI Screens (`ui/screens/`):** `RailHomeScreen.kt`, `OnboardingScreen.kt`, `LessonChatScreen.kt`, `PocketCinemaScreen.kt`, `ReviewScreen.kt`, `ShareCardScreen.kt`, `DictionarySearchScreen.kt`, `SoundLabScreen.kt`, `ToneDuelScreen.kt`, `XRayLabScreen.kt`, `CompanionPassScreen.kt`
- **UI Components (`ui/components/`):** `AudioWaveIcon.kt`, `BottomSheets.kt`, `RubySentenceFlow.kt`, `SettingsAttributionSheet.kt` (rc8: explicit `fileCount` + `clipIdCount` params, no `clipCount=312` default; About JadePass section)
- **Tests:** `core-srs/.../FsrsSchedulerTest.kt`, `core-dsp/.../PitchEngineTest.kt`, `feature-social/.../MasteryIncentivesTest.kt`; `app/src/test/...`: `AudioClipCatalogTest.kt`, `BackupManagerTest.kt` (new rc10), `ContentClipIdResolverTest.kt` (new rc10), `ContentRegistryTest.kt`, `DictionaryDisplayReadingsTest.kt`, `DictionaryRankingTest.kt` (new rc10, SQL/JDBC), `DictionaryRomanizationTest.kt`, `StudyMetricsTest.kt`, `Rc3RegressionTest.kt` — **96 JVM tests, all PASS 2027-01-01**. **New rc10 instrumented smoke tests** under `app/src/androidTest/kotlin/app/jadepass/` (`AaReadingSettingsHiddenWarningTest`, `OnboardingTrackAaTest`, `DictionarySearchPinyinGuardTest`, `PassSettingsAboutSheetTest`) — **PASS 13/13 on API 37 and API 30** (Espresso 3.7.0 / runner 1.7.0 / ext:junit 1.3.0; dictionary selector fix).

### Key Docs Reference
- `docs/ROADMAP_AND_DECISIONS.md` — Locked product decisions & wave history
- `docs/COMPLIANCE_AND_QA.md` — Play policy declarations, DSP spec, per-pack QA log
- `docs/CONTENT_AND_AUDIO_AUDIT_2026-12-31.md` — Full 3-part Cantonese/Mandarin/268-file spectral audit that drove `rc5`
- `docs/CONTENT_FACTORY_SCHEMA.md` — Original Content Factory JSON schema *(note: DSP section there has older `-35 dB` / `60 ms` draft text — **always follow the locked v2 DSP spec in Section 5 below and `docs/COMPLIANCE_AND_QA.md`**!)*
- `docs/DESIGN_DETAIL_V2.md` — Master v2 architectural specification
- `docs/DESIGN_AND_CONTENT_BACKLOG.md` — Future ideas (2-tier `char_xray.db` hybrid, gesture UX backlog, etc.)
- `docs/CANTONESE_TTS_MODEL_RESEARCH_2026-12-31.md` — Model comparison & licensing analysis
- `docs/PLAY_STORE_LISTING.md` — Store title, descriptions, tags
- `docs/PRIVACY_POLICY.md` & `docs/privacy-policy.html` — GitHub Pages privacy policy source
- `docs/qa/rc12/RELEASE.md` / `docs/qa/rc12/EMULATOR_QA_2027-01-02.md` — rc12 local-candidate record & QA (uncommitted; rc11 remains live)
- `docs/USABILITY_FIRST_PLAN_AND_WAVE_D_2027-01-02.md` — Wave C2 usability plan, execution status and deferred Wave D plan

---

## 5. Colab + Google Drive VoxCPM2 Content Factory Coordination

### A. Google Drive Coordinates (Verified)
- **Signed-in Drive account:** `creekmont4rest@gmail.com`
- **Root factory folder:** `jadepass_factory` — **Folder ID: `1DE9eDrDqjrJ5eQn7RnBaUvP9c8DF_qkH`**
  - Mounted in Colab at: `/content/drive/MyDrive/jadepass_factory`
- **Known subfolder / file IDs:**
  - `packs/` — **`1rAAZI7aL0aA_VVXbQoCRjOieyao0xB8V`**
  - `ogg/` — **`1JPsRWg-CRoJ6hkq7UTvonLELkmZZqil4`**
  - `packs/polish_rc5.json` — **`1fkNFz0nmvl3TwSu1spqiu-033wB33WsT`**
- **Subdirectory layout inside `jadepass_factory/`:**
  ```text
  jadepass_factory/
  ├── anchors/                      # anchors.json + 7 locked golden .wav reference files
  ├── packs/                        # Input LinePack JSON files (uploaded from tools/content_factory/packs/)
  ├── wav_raw/                      # Raw 48 kHz outputs from VoxCPM2 (<clip_id>.wav)
  ├── wav_norm/                     # Trimmed + BS.1770 speaker-leveled WAVs (<clip_id>.wav)
  ├── ogg/                          # Final mono 48 kHz Opus .ogg 48 kbps VBR (<file>.ogg)
  ├── manifest_partial_<line>.jsonl # Resume checkpoint (appended after every clip!)
  ├── provenance_<line>.json        # Per-file SHA-256 + metadata + speaker_gain_db
  └── qa_<line>.html                # Self-contained base64-embedded A/B listening QA sheet
  ```

### B. Pinned VoxCPM2 Engine & Colab T4 Settings
- **Notebook:** `tools/content_factory/voxcpm2_factory_run.ipynb`
  *(Older spike notebooks also remain in `tools/build_audio/voxcpm2_*.ipynb` for reference.)*
- **Model:** `openbmb/VoxCPM2 @ 7936080b41163874f38610f46f438e2c0757f9fd` (**Apache-2.0**)
- **Cell 1 config vars:**
  - `PACK_PATH = '<pack_filename>.json'` (must exist in Drive `jadepass_factory/packs/`)
  - `ONLY_IDS = []` (set to e.g. `['rev_mgoi_cmn', 'sc_hk_img_yue']` for targeted reruns; overrides checkpoint skip!)
  - `USE_DRIVE = True`
  - `TARGET_LUFS = -17.0` (speaker-level only!)
  - `TRUE_PEAK_DB = -1.0`
- **Critical T4 / PyTorch Guardrails (DO NOT BREAK):**
  - Load with `VoxCPM.from_pretrained(model_dir, load_denoiser=False, optimize=False)`.
  - **DO NOT manually call `model.to(torch.float16)`** — prompt WAV `conv1d` inputs are `float32` and manual casting crashes with dtype mismatch! Let VoxCPM2 handle native autocast.
  - Inspect `model._generate` signature (never wrapper `model.generate` blindly).
  - Generation params: `cfg_value=1.6`, `inference_timesteps=20`, `retry_badcase=True`, `normalize` **per-clip** (`False` whenever `{pinyin}` overrides appear in `synth_text`, `True` otherwise).
  - `0.42 s/cjk` duration check is an **advisory anomaly warning ONLY** — native-ear listening is the real pass/fail gate.
  - Wall-clock budget on free Colab T4: ~**60–90 min** for large batches (download ~4.6 GB model + `optimize=False` ~0.8–1.5 RTF + retries). `manifest_partial_<line_id>.jsonl` makes disconnects completely resumable!

### C. Canonical Audio DSP Spec (v2 Locked — Implemented in Notebook Cell 5)
- **Codec:** Mono `48 kHz` Opus `.ogg`, `48 kbps` VBR (`libopus`)
- **Onset-safe trimming (`trim_onset_safe`):**
  - Inspect **`0–15 ms`** for impulse/DC transient ONLY (`max > max(0.35, body_rms * 8.0)`) — **NEVER do a blind `60 ms` cut** (decapitates `p/t/k/s/f/h` initials!).
  - Silence threshold: **`-48 dB`** (NOT `-35 dB`, which slices voiceless fricatives `s-/sh-/f-/x-/h-`).
  - Pre-onset collar: **`25 ms`** | Cosine fade-in: **`8 ms`** | Post-pad: **`140 ms`** (for Bluetooth A2DP/LE Audio buffer headroom on `-p/-t/-k` stops).
- **Loudness normalization:**
  - **Concatenate ALL trimmed clips from ONE speaker** → measure **ITU-R BS.1770 integrated loudness** (`pyloudnorm`) → apply **one uniform static gain offset** targeting **`-17.0 LUFS`** (`-16` to `-18 LUFS` range) → 4× oversampled **`-1 dBTP`** peak cap.
  - **NEVER measure LUFS per clip!** BS.1770 uses 400 ms momentary blocks that produce broken gain boosts on 0.4 s entering-tone clips (`baat3`, `sik6`).
  - *(Special case in notebook: skip gain if speaker total duration `< 0.45 s`.)*

### D. Locked Golden Voice Anchors (`tools/content_factory/anchors.json`)
All 7 anchors use **Mode 2 Ultimate Cloning (`ultimate_cloning_prompt_wav_and_text`)** (user chose Mode 2 over Mode 1 during Gate 0; minor accents accepted).

| `speaker_id` | File | Lang | Line | Status | SHA-256 Prefix |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `A1_male_clear` | `A1_male_clear.wav` | `zh-HK` | `line_hk` | `approved_existing` (locked) | `9712261111...` |
| `A2_female_news` | `A2_female_news.wav` | `zh-HK` | `line_hk` | `approved_existing` (locked) | `ce5cca7ec7...` |
| `M1_approved` | `M1_approved.wav` | `zh-CN` | `line_hk` | `approved_existing` (locked) | `ff724239e6...` |
| `M2_male_clear` | `M2_male_clear.wav` | `zh-CN` | `line_hk` | `approved_existing` (locked) | `4cd0978c84...` |
| `G1_uncle_bo` | `G1_uncle_bo.wav` | `zh-HK` | `line_gz` | `mode2_gate0_passed_by_user` | `2e035349ac...` |
| `B1_auntie_zhang` | `B1_auntie_zhang.wav` | `zh-CN` | `line_bj` | `mode2_gate0_passed_by_user` | `e9c41733f2...` |
| `T1_xiao_lin` | `T1_xiao_lin.wav` | `zh-TW` | `line_tw` | `mode2_gate0_passed_by_user` | `d78ac0d4d5...` |

- **Polyphone deny-list (enforced by linter on anchors):** `普洱`, `長/长`, `行`, `重`, `樂/乐`, `還/还`, `得`, `著/着`, `為/为`, `相`, `正`, `平`, `中`, `傳/传`, `調/调`
- **Cantonese forbidden openers on anchors:** `你好`, `您好`
- **Highest dialect risk:** `T1_xiao_lin` (`zh-TW`) — VoxCPM2 has no official named Taiwanese Mandarin dialect (if a user flags Mainland retroflex drift on specific clips, fall back to Azure `zh-TW-HsiaoChenNeural` / consented native anchor and log mixed-engine provenance).

### E. Existing Factory Packs (`tools/content_factory/packs/`)
| Pack File | `line_id` | Clips | Notes |
| :--- | :--- | :-: | :--- |
| `line_01_gaps.json` | `line_hk_gaps` | 5 | Line 1 gap clips |
| `line_01_story_fix.json` | `line_hk_story_fix` | 11 | Line 1 story fixes (`rc4`) |
| `line_02_gz.json` | `line_gz` | 19 | Line 2 episodes |
| `line_03_bj.json` | `line_bj` | 20 | Line 3 episodes |
| `line_04_tw.json` | `line_tw` | 23 | Line 4 episodes + 3 `土豆` Tri-Bridge |
| `line_05_slang.json` | `line_slang` | 20 | Line 5 episodes *(1 legacy `yyds` lint warning)* |
| `batch_cards_2to5.json` | `lines_2to5_cards` | 46 | Lines 2–5 share cards *(1 legacy `yyds` lint warning)* |
| `batch_reviews_2to5.json` | `lines_2to5_reviews` | 64 | Lines 2–5 review cards *(1 legacy `yyds` lint warning)* |
| `batch_stories_2to5.json` | `lines_2to5_stories` | 48 | Lines 2–5 stories |
| `polish_rc5.json` | `polish_rc5` | 57 | `rc5` polish/recast/Line-1 review batch (`0` warnings) |

### F. Step-by-Step Colab ↔ Repo Workflow (How to Add or Rerun Clips)
1. **Author pack JSON locally** under `tools/content_factory/packs/<new_pack>.json` (schema in `docs/CONTENT_FACTORY_SCHEMA.md` §2). Keep `display_text` clean for UI; put `{pinyin}` (`normalize: false`), comma pauses, or colloquial carriers in `synth_text`.
2. **Lint locally BEFORE Colab:**
   ```powershell
   C:\Python314\python.exe tools/content_factory/lint_content_factory.py
   ```
   Fix all errors before uploading!
3. **Upload pack JSON to Google Drive** folder `jadepass_factory/packs/` (`1rAAZI7aL0aA_VVXbQoCRjOieyao0xB8V`) — either user uploads via browser or via Drive CLI (`gdrive` plugin if available, only when user approves mutation).
4. **Run Colab notebook** `tools/content_factory/voxcpm2_factory_run.ipynb` on a **T4 GPU**:
   - Set `PACK_PATH = '<new_pack>.json'` (and `ONLY_IDS = [...]` if rerunning specific failed clips).
   - Run Cells 1 → 5 sequentially.
   - Outputs land automatically in Drive `jadepass_factory/ogg/`, `provenance_<line_id>.json`, and `qa_<line_id>.html`.
5. **Download & audit outputs** (never trust Colab blindly — in `rc4`/`rc5` we caught silent `-91 dB` and truncated `0.22–0.54 s` takes!):
   - **Important Drive CLI gotcha:** Shared Drive API quota hits **`403 RATE_LIMIT_EXCEEDED`** on bulk loops! Add short sleeps + 3-attempt exponential backoff. Also `gdrive` OAuth does **not** inherit inside Python `subprocess` — invoke `gdrive` directly from PowerShell.
   - Check EVERY `.ogg`: duration (> `0.35 s` and sane `s/cjk`), RMS/peak (not silent, not clipped), leading/trailing silence, mid-gap duration, and spectral brightness (muffled detection).
   - Put bad IDs in `ONLY_IDS` and rerun in Colab **before** disconnecting the T4 runtime!
6. **Merge into repo & keep ALL 4 files strictly in sync:**
   - Copy `.ogg` files into `app/src/main/assets/audio/`.
   - **Dedupe rule (`check_audio_pack.py`):** If two clip IDs have identical `(lang, text, speaker_id)`, they **MUST** point to the **same `.ogg` filename** (otherwise `check_audio_pack.py` fails!).
   - Update **BOTH** identical manifest copies:
     - `tools/build_audio/audio_manifest.json`
     - `app/src/main/assets/audio/audio_manifest.json`
     *(byte-for-byte identical — `check_audio_pack.py` enforces exact equality!)*
   - Update `docs/provenance/audio_build_manifest.json` with exact SHA-256 hashes (all `286` files under `clips` dict), `total_clip_ids` (`312`), `total_files` (`286`), `total_bytes` (`3,528,372`), `updated_utc`.
   - Wire `clipId`s in Kotlin (`SeedContent.kt`, `Line2–5Content.kt`, `StoryContent.kt`).
7. **Run all 3 strict Python gates** (`check_audio_pack.py --strict`, `lint_content_factory.py`, `verify_kotlin_sync.py --strict-assets`).
8. **Native-ear QA** using `qa_<line_id>.html` (update `docs/COMPLIANCE_AND_QA.md` §4 QA log!).

---

## 6. TTS-Fallback Closure — CLOSED (no remaining fallback items)

> **Closed 2026-12-31 / 2027-01-01 — this section's former “4 cards / 7 short clips remain” list is obsolete and removed.** The Line-1 review/share-card gap is fully closed:
> - `rev_mgoi_mafanni_cmn` (`M1_approved`, `"麻烦你"`) was generated in the `line_hk_closure` pack and wired; the old manifest ID `rev_mgoi_cmn` remains in the manifest as an **alias of `sc_gz_thanks_cmn`** only (shared file `cmn_rev_mgoi_cmn.ogg` says `"谢谢"`), and is not wired to the `"麻烦你"` side.
> - The 3 Line-1 share cards now have bundled Cantonese + Mandarin audio: `sc_hk_eat_yue` + `sc_hk_eat_cmn`, `sc_hk_beibun_yue` + `rev_beibunsyu_cmn`, and `sc_hk_tea_yue` + `sc_hk_tea_cmn` (`SeedContent.kt` shareCards).
> - Current totals: **`286 audio files · 312 clip IDs`**, `3,528,372` B, all 25 episodes, 11 stories, `78/78` review sides, `28/28` share cards fully offline — **zero TTS fallback**.

> **Update 2026-12-31 (after Pica re-voice):** all zh-HK clips re-voiced — 129 Pica (Apache-2.0) files + 12 retained VoxCPM2 zh-HK files → **`312/312` clip IDs / `286` `.ogg` files / `78/78` review sides / `28/28` share cards fully offline**. `sc_hk_eat_yue` + `sc_hk_tea_yue` merged (Pica). Docs: `docs/PICA_PILOT_RESULTS_2026-12-31.md`, `docs/PICA_FULL_AUDIT_2026-12-31.md`.

> **Update 2027-01-01 (native-ear review complete; owner final audition accepted 2027-01-01):** all **145** zh-CN/zh-TW VoxCPM2 files listened — 134 Good + **11 retakes adopted and owner-accepted 2027-01-01** (`zh_retake_2027-01-01`, canonical DSP; `ep11_t2` fixed from male-like old take to female take D; `ep24_t1` candidate C trimmed to matching second half); all **141** zh-HK files verdict-recorded (`rev_wan_yue` keep Pica). **286/286 files reviewed and accepted, 0 review flags pending — 275 prior + 11 retake files owner-accepted 2027-01-01** (A3.3a complete); flags/feedback `tools/build_audio/zh_native_review_2026-12-31/` + `tools/build_audio/zh_retake_2027-01-01/feedback/`; QC evidence `tools/build_audio/zh_retake_2027-01-01/qc/` and `tools/build_audio/pica_full/qc/`; see `docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md` and `docs/qa/rc8/RETAKE_SIGNOFF.md`.

---

## 7. Google Play Console Status & Release Path

- **Developer Account:** `bamboogarden` (`bamboogarden.ca@gmail.com`) — personal account **verification complete** ✅
- **App:** `JadePass: Canto & Mandarin` (`app.jadepass`)
- **Completed App Content & Store Listing Declarations:**
  - Privacy Policy URL: `https://bamboogardenca-svg.github.io/jadepass/privacy-policy.html` (live on GitHub Pages)
  - Data Safety: **Zero data collected, zero data shared**, 100% offline
  - Target Age Group: **`13+`** (single locked choice — NOT child-directed)
  - Category: `App` → `Education` | Ads: **No ads** | Sign-in: **Not required**
  - Store Listing AI Asset Declaration: **`Don't label assets`** (icon, feature graphic, and 8 screenshots are vector/Pillow/real emulator captures; VoxCPM2 audio disclosed in Full Description + `SettingsAttributionSheet.kt`)
- **Testing Track:** Internal Testing active with email list **`JadePass Testing`**
- **Upload method:** **Manual** (no Play Developer API integration configured) — user drags `app/build/outputs/bundle/release/app-release.aab` into Play Console.
- **Public Production Gate:** Personal accounts created after Nov 2023 require **12+ testers opted in for 14 continuous days** on **Closed Testing** before applying for Public Production access.

---

## 8. Prioritized Open Work Backlog (Exact Locations)

### P0 — Largest Remaining Product Risk
- **Native-ear review (2027-01-01; owner final audition accepted 2027-01-01):** **286/286** bundled files reviewed and accepted, 0 review flags pending — **275 prior + 11 retake files owner-accepted 2027-01-01** (A3.3a, `docs/qa/rc8/RETAKE_SIGNOFF.md`). **zh-CN / zh-TW** — 145 files / 159 clip IDs listened 2026-12-31 (134 Good) + **11/11 VoxCPM2 retakes merged 2027-01-01** (35-take pass; feedback `tools/build_audio/zh_retake_2027-01-01/feedback/zh_retake_choice.json`; canonical DSP; `ep11_t2` old f0 163 Hz male-like → take D 296 Hz; `ep24_t1` = candidate C with non-matching first half cut at 6.45 s); **zh-HK** — 141/141 verdict-recorded (`yue_rev_wan_yue.ogg` 搵: owner confirmed keep Pica). Pack `3,528,372` B (`3445.7 KB`). See `docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md`.

### P1 — Accuracy, Metrics, Tests & Gates
1. **`CompanionPassScreen.kt` metrics & naming — FIXED in rc7** (commit `1ee846c`: persisted weekly active days, quiet-mode sessions and cross-bridge cards; `a30f4a2`: plain-English copy/criteria/radar; `AudioPlayer` main-thread manifest read P2 fixed in rc11 C2.1). Keep Room at `version = 1`.
2. **Optional 100% Line-1 audio closure — DONE** (Pica zh-HK pass + `line_hk_closure`: `rev_mgoi_mafanni_cmn`, `sc_hk_eat_yue`, `sc_hk_tea_yue` bundled → `286 audio files · 312 clip IDs`, `78/78` review sides, `28/28` share cards offline, zero TTS fallback). See Section 6.
3. **GitHub Actions CI run for `a5a5233`:** historical rc6 check; `--strict-assets` is enforced in `.github/workflows/ci.yml`. Re-verify the workflow run for the rc8 commit when pushed.
4. **Extend `verify_kotlin_sync.py --strict-assets` — DONE in rc10 (B2.2):** now parses 24 `ChatEpisode`s / 32 `StoryParagraph`s / 78 `ReviewCardSide`s / 28 `BridgeSharePayload`s / 16 `SoundDrillOption`s and enforces **312/312 manifest clip IDs** (307 explicit + 4 legacy onboarding text-resolved `ep01_tea_cmn/ep01_tea_yue/ep01_waiter_cmn/ep01_waiter_yue` + 1 alias `rev_mgoi_cmn -> sc_gz_thanks_cmn`). Explicit clip IDs added in `StoryContent.kt`/`SeedContent.kt`/`Models.kt`/`SoundLabScreen.kt`/`MainActivity.kt`; new `ContentClipIdResolverTest` asserts every active content clip resolves without text fallback.
5. **Harden `tools/preflight_check.sh` — DONE tool-side (rc8) + rc10 tests:** `--release` validates all 4 signing values + storeFile exists/readable; rc10 adds `--signing-only` and `tools/test_preflight_check.sh` (offline, **9/9 PASS**: missing env/props, blank password, missing 4th env var, nonexistent storeFile, empty env override, valid env/props, no secret leak) and wires it into `.github/workflows/ci.yml`; `app/build.gradle.kts` task-graph guard refuses release packaging tasks without signing unless `-PallowDebugRelease=true`; `tools/verify_release_aab.py` extended to 9 checks (version, merged release manifest permissions/version, AAB audio count/bytes, provenance SHA-256, signer `JADEPASS`). Full `bash tools/preflight_check.sh --release` end-to-end PASS exit 0 on 2027-01-01 (`docs/qa/rc9/evidence/50_preflight_release.txt`).
6. **Deepen automated tests — rc10 (B2.3a + B2.3b done):** new rc10 JVM tests `BackupManagerTest` (13), `DictionaryRankingTest` (12, SQL/JDBC incl. MANDO FTS filter fix `e.entry_uid`), `ContentClipIdResolverTest` (5), expanded `StudyMetricsTest` (12) and `Rc3RegressionTest` (5); 96 JVM tests PASS. Compose UI test classes (`app/src/androidTest/...`) **PASS 13/13 on API 37 and API 30** (`:app:connectedDebugAndroidTest`; Espresso 3.7.0 / runner 1.7.0 / ext:junit 1.3.0, dictionary selector fix). ViewModel/DAO integration tests still open.
7. **Provenance & Repo hygiene — C2.3 verified/no-op in rc11:** 2027-01-01 hygiene aligned manifest `lang`/`speaker_id`s and provenance QA fields (`qa_status = native_ear_reviewed_ok` on all 286 entries (11 retake entries updated after A3.3a 2027-01-01)), root `LICENSE` added 2027-01-01 (owner-approved split: Apache-2.0 code / CC BY-SA 4.0 dictionary / CC BY 4.0 audio+content). rc11 read-only check: `schema_version 1`, `total_clips 286`, `total_clip_ids 312`, `total_files 286`, `total_bytes 3528372`, `len(clips) 286`, `git diff --exit-code docs/provenance LICENSE` exit 0 — schema aliases already standardized, no edits/backfill. Optional Pica per-entry metadata backfill remains deferred.

### P2 — Non-Blocking Polish & Tech Debt
- **Light-theme splash screen — C1.1 DONE/verified in rc11:** resources (`values/colors.xml`: `#14161B` dark / `#F6F3EC` light; `values/themes.xml` dark default windowBackground + `Theme.JadePass.PaperTea`; `values-v31/themes.xml` `windowSplashScreenBackground`) plus runtime wiring in `PrefsStore.kt` (UI-only `jadepass_ui_hints/theme_mode` reader/writer synced on initial prefs/updateDisplay) and `MainActivity.kt` (`setTheme(PaperTea/dark)` before `super.onCreate`, window background from hint, update on theme change). Rebuild 3 four-combination cold-start QA PASS: default Night Market corner `#14161B` under system light/dark; Paper Tea hint corner `#F6F3EC` under system light/dark (`c1_1_*`, `c1_1_coldstart_notes.txt`). Caveats: captures ~250–400ms after `am start` (early-frame, not frame-exact); API 31+ starting-window limitation untested (API 30 AVD).
- **Accessibility / layout — C1.2 DONE/verified in rc11:** wrapping strips and ≥48dp targets across Search, Aa/WordGloss, Review, Share, Home line strip/Quick Lab/rail, Tone Duel tabs/buttons, X-Ray picker/buttons; 360dp/1.0 bounds sweep completed (`docs/qa/rc11/evidence/c1_2_bounds_audit.md`; QA PASS). Home XL CTA structural clip fixed on final build (P1-1 PASS; `p1_1_home_360dp_fs15_xl_fixed.*`).
- **Main-thread I/O — C2.1 DONE/verified in rc11:** `AudioPlayer.kt` loads `audio/audio_manifest.json` in an IO scope (`SupervisorJob() + Dispatchers.IO`) with a `Deferred` catalog, safe empty fallback, `StateFlow` counts (0/0 → 286/312), and async `play()` resolution with token/release guards; final-build emulator QA PASS: cold start 3631ms at 360dp+XL (`c2_1_cold_start_final_build.txt`), crash buffer empty; About/Pass sheet shows `Version 1.0.0-rc11 (11)` and `286 audio files · 312 clip IDs` (`c2_1_about_counts_360dp_fs15_final.*`); final-build Review and Share audio taps log `requestAudioFocus … callingPack=app.jadepass` + `audio/opus` decoder (48000 Hz mono) with no TTS (`c2_1_review_audio_logcat_final_build.txt`, `c2_1_share_audio_logcat_final_build.txt`). Earlier-build measurements retained as history. No direct StrictMode capture (code audit + engineering verifier only).
- **`cmn-tw` fallback nuance:** `AudioPlayer.kt:125–126` falls back from `cmn-tw` to `cmn` when exact text matches and no TW clip exists (keep documented honestly).
- **AGP upgrade:** Upgrade AGP `8.6.1` → `8.9+` / `8.10+` to cleanly remove the `compileSdk = 36` advisory warning (also check `AndroidX` compatibility and re-verify R8) — Wave D pending.
- **Widget & misc UI — C1.3 CODE/STATIC PASS (runtime UI not exercised) in rc11:** `widget_word_of_day_light.xml` added; `WordOfTheDayWidget` uses shared `readThemeHint` from `PrefsStore.kt` to select dark default / Paper Tea light layout, `refreshAll(context)` wired on theme change, `previewLayout` set; backup export/import toasts in `JadePassViewModel.kt` now fixed friendly sentences branched on `IllegalArgumentException`/`org.json.JSONException` vs other (no raw exception message interpolation); unused imports removed in `SettingsAttributionSheet.kt`; `DictionarySearchScreen.kt` import order cleaned. Evidence `c1_3_backup_error_copy.txt`, `c1_3_static_verification.txt`. **Not exercised:** launcher widget rendering/refresh/picker and backup picker/toast runtime UI (pending manual/device QA).
- **In-app About block — IMPLEMENTED in rc8, verified on rc10 emulator (`docs/qa/DEVICE_QA_2027-01.md` B3.1-13):** `SettingsAttributionSheet.kt` has an always-visible **About JadePass** section (brand, `BuildConfig.VERSION_NAME`/`VERSION_CODE`, canonical `286 audio files · 312 clip IDs`, Pica + VoxCPM2 attribution, credits line, tappable repo + privacy-policy URL rows via `LocalUriHandler` in `runCatching` with visible plain-text URLs/TalkBack text); `app/build.gradle.kts` enables `buildConfig = true`. Owner approved user-facing About copy + LICENSE split on 2027-01-01 (root `LICENSE` added: Apache-2.0 code, CC BY-SA 4.0 dictionary, CC BY 4.0 audio+content); the "(final listening check pending)" phrase was removed on A3.3a sign-off 2027-01-01 and rc10 rebuilt.
- **Screenshot reproducibility (updated rc10):** `tools/build_store_assets.py` now expects candidate-neutral capture names `capture_01_home.png` … `capture_08_bridge_cards.png` (legacy `rc3_*` only with explicit `--allow-legacy-capture-names`), fails clearly on missing/corrupt captures unless `--allow-partial`, and verifies PNG RGB/no-alpha + exact Play dimensions; captures are in `docs/qa/rc9/captures/` (7 from rc9; `capture_08_bridge_cards.png` refreshed from rc10 on 2027-01-01).
- **Backlog items (`docs/DESIGN_AND_CONTENT_BACKLOG.md`):** Check off completed items and design the 2-tier `char_xray.db` hybrid dictionary integration.
- **rc12 local candidate (2027-01-02, uncommitted — owner review pending):** U1 per-syllable tone rendering Lines 2–5 (`ToneLineParser.kt`, Lines 2–5 content, `RubySentenceFlow.kt` FlowRow wrapping); U2 global `Aa` script consistency for Home/Pocket Cinema/Share Card with regional vocabulary preserved; U3 accessibility semantics/selected states, Share progress description, zero-padded locked copy and cleanup (`U3AccessibilitySemanticsTest.kt`); U4/Phase 0 runtime checks exercised on emulator where reachable (feedback triage ongoing/owner-dependent). rc11 remains live; physical/TalkBack/BT/API matrix/TTS fallback/colorblind runtime/widget launcher render/StrictMode and Wave D remain pending/not started. See `docs/qa/rc12/RELEASE.md`.

---

## 9. Known Pitfalls & Debugging History (Avoid Repeating!)

| Symptom / Trap | Root Cause | Fixed In / Rule |
| :--- | :--- | :--- |
| Share Card PNG crash | `ShareCardExporter` called `startActivity()` on `Application` context without `FLAG_ACTIVITY_NEW_TASK` | Fixed in `rc3` with `resolveChooserFlags(context is Activity)` |
| Undo double-tap / stale quota | `undoLastGrade()` lacked in-flight guard; `gradeReviewCard()` captured state before suspend | Fixed in `rc6` (`isGrading` + `try/finally` + fresh `_uiState.value`); `rollbackNewCardQuota` MUST remain top-level for `Rc3RegressionTest.kt` |
| Dead `ep03_t2_cmn` / silent `.ogg` | `cmn_ep03_t2.ogg` stayed in manifest after refactor; Colab occasionally outputs `-91 dB` silent or `0.22–0.54 s` truncated clips | Always run acoustic audit on EVERY downloaded Colab batch BEFORE disconnecting T4 |
| `MediaPlayer` / `SoundPool` Opus failure on API 26–28 | Native Android `MediaPlayer` only supports `.ogg` Opus on API 29+ | Keep `AudioPlayer` strictly **Media3 ExoPlayer** (`OggExtractor`) |
| Colab `model.to(float16)` crash | Prompt WAV `conv1d` inputs stay `float32` | Never manually cast model dtype in Cell 3; use `load_denoiser=False, optimize=False` |
| Blind `60 ms` trim / `-35 dB` / per-clip LUFS | Slices voiceless initials/fricatives and boosts 0.4 s entering-tone clips | Always use v2 DSP: `0–15 ms` transient-only, `-48 dB` + `25 ms` collar, **speaker-level** BS.1770 `-17 LUFS` |
| Google Drive `403 RATE_LIMIT_EXCEEDED` | Per-minute shared API quota hit during bulk downloads | Add short sleeps + 3-attempt backoff; invoke `gdrive` directly from PowerShell (not Python subprocess) |
| `Line4Content.kt` positional arg off-by-one | `cantoClipId` is positional arg 10 (not 9) | Prefer named arguments when editing `BridgeSharePayload` |
| `rc3_02_search.png` keyboard trap | `adb shell input keyevent 4` closed Search instead of keyboard | Tap the `dumplings` quick chip to populate results without raising the IME |
| Play Store API 35 rejection | `rc1` targeted API 35; Play requires API 36+ | Keep `compileSdk = 36` / `targetSdk = 36` |

---

## 10. Ready-to-Paste Starter Prompt for DeepSeek Agent

```text
You are taking over the JadePass (玉通) Android project at d:\Playground\JadePass (repo https://github.com/bamboogardenca-svg/jadepass, branch main; **current source version: 1.0.0-rc12 / versionCode 12 — LOCAL CANDIDATE in the uncommitted working tree, NOT committed/pushed/uploaded/CI; Wave C2 U1–U3 + U4/Phase 0 runtime checks; rebuilt AAB 53,709,067 B SHA-256 39904366…2a12a1d, APK 54,899,145 B SHA-256 283588fe…5adba15, verifier 9/9 PASS, deterministic gates PASS with one pre-existing manifest-sync WARN, connected instrumentation 21/21 PASS on API 30 emulator-5556, emulator QA PASS; physical/TalkBack/BT/API matrix/TTS fallback/colorblind runtime/widget launcher render/StrictMode not run; Audio truth unchanged 286/312/3,528,372 B**). **Live Play release remains 1.0.0-rc11 / versionCode 11 — committed 8a9dfe6, GitHub Actions CI success, published on Play Closed Testing 2027-01-02 (released Jan 2 12:23 AM, available to selected testers), Internal app sharing uploaded 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; share link not stored); final AAB 53,678,587 B SHA-256 ced03963…c052 verified 9/9, final QA APK 54,899,145 B SHA-256 5229cb19…e01c, 96 JVM tests PASS; connected instrumentation 13/13 PASS on API 30 ubvodx86; final emulator QA: P1-1..P1-6, XL-TD, XL-XR, C1.1 early-frame, C1.2, C2.1 PASS; C1.3 code/static PASS (runtime widget/backup UI not exercised); C2.3 verified/no-op; C4.1 cleanup done; physical/TalkBack/BT/API matrix, C1.3 runtime UI, C1.1 frame-exact/API31+, C2.1 StrictMode capture, store-listing review publication pending; C3.1 implemented only in uncommitted rc12 local candidate; Wave D deferred.** Live Play state: rc11 / versionCode 11 is published on Closed Testing 2027-01-02 (available to selected testers, 178 countries, 3 users in JadePass Testing), Internal app sharing has rc11 and rc10, 14-day clock NOT started; store listing copy + screenshots submitted for review 2027-01-02; rc12 not uploaded).

Start by reading:
1. docs/DEEPSEEK_HANDOFF_2026-12-31.md (complete takeover guide — Colab/Drive IDs, DSP spec, gates, rules, open P0/P1/P2 backlog)
2. docs/COMPLIANCE_AND_QA.md
3. git status && git log -n 5 --oneline

Follow all rules in Section 2 of docs/DEEPSEEK_HANDOFF_2026-12-31.md strictly:
- Never overstate audio coverage (current truth: 312/312 clip IDs, 286 .ogg files, 3.36 MiB / 3,528,372 B, 78/78 review sides, 28/28 share cards fully offline — zero TTS fallback; zh-HK = 129 Pica + 12 retained VoxCPM2, zh-CN/zh-TW = VoxCPM2; native-ear review 286/286 accepted on 2027-01-01, 0 review flags pending — 275 prior + 11 retake files owner-accepted 2027-01-01).
- Keep Room at version = 1, keep global Aa toggle, keep excluded sources quarantined (no words.hk, no self-hosted fishaudio/s2-pro weights, no espeak-ng/edge-tts).
- On Windows PowerShell 5.1, use `;` (not `&&`) and C:\Python314\python.exe.
- Do not mutate Google Drive or commit secrets/keystores/WAVs.

Confirm you have read the handoff, report git status, and ask which priority item we should tackle first (recommended: read docs/qa/rc11/RELEASE.md and docs/qa/rc11/EMULATOR_QA_2027-01-01.md; next steps: rc11 is published on Closed Testing — recruit/track 12+ testers for 14 continuous days, finish physical-device/TalkBack/BT/API matrix and C1.3 runtime widget/backup UI, confirm store listing changes clear review; 14-day clock not started).
```
