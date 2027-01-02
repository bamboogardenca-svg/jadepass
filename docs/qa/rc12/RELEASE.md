# JadePass (`玉通`) — `1.0.0-rc12` Release Record

> **Status (2027-01-02):** **LOCAL CANDIDATE — ready for owner review; NOT uploaded to Play, NOT committed, NOT pushed, and GitHub Actions CI has NOT run for rc12.** All rc12 changes are uncommitted in the working tree on `main`. **`1.0.0-rc11` (`versionCode 11`) remains the LIVE Play Closed Testing release** (published 2027-01-02, released Jan 2 12:23 AM; rc10 superseded), with its store listing update still in review. rc12 is a usability-only build (`versionCode 12`, `1.0.0-rc12`) built from `docs/USABILITY_FIRST_PLAN_AND_WAVE_D_2027-01-02.md` Wave C2 (U1–U3) plus applicable U4/Phase 0 runtime checks.
>
> **Baseline:** `main` @ `a9c83c0` (`docs: record rc11 Closed Testing publication and store listing submission`) plus the uncommitted rc12 working-tree changes. rc11 record: `docs/qa/rc11/RELEASE.md` (kept intact). rc12 emulator QA: `docs/qa/rc12/EMULATOR_QA_2027-01-02.md`; evidence: `docs/qa/rc12/evidence/`.

---

## 1. Identity and Artifacts

| Field | Value | Source |
| :--- | :--- | :--- |
| versionCode | **`12`** | `app/build.gradle.kts` (uncommitted diff); merged release manifest |
| versionName | **`1.0.0-rc12`** | `app/build.gradle.kts`; merged release manifest |
| Package | `app.jadepass` | `app/build.gradle.kts` |
| compileSdk / targetSdk / minSdk | `36` / `36` / `26` | `app/build.gradle.kts` |
| Release AAB (rebuilt 2027-01-02) | `app/build/outputs/bundle/release/app-release.aab` — **`53,709,067` bytes**, SHA-256 `39904366d0ed702927d5823f5445da0c8b526435b83543efd58ffe0a2da12a1d` | read-only SHA-256 over on-disk file; `python tools/verify_release_aab.py` → 9/9 PASS |
| Release APK (rebuilt 2027-01-02) | `app/build/outputs/apk/release/app-release.apk` — **`54,899,145` bytes**, SHA-256 `283588fe36ef80c629ebbbaf8e85fb2387fc59cb2146a09c397e0ee325adba15` | SHA-256 over on-disk file; installed for rc12 emulator QA |
| Signer | `JADEPASS` (not debug); `jarsigner -verify` exit 0, `jar verified` | `verify_release_aab.py` |
| Merged release manifest | `versionCode="12"` / `versionName="1.0.0-rc12"`; only permission `app.jadepass.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (self-permission); no `INTERNET`/`ACCESS_NETWORK_STATE`/runtime permissions | `verify_release_aab.py` 9/9 PASS |
| Audio pack (unchanged) | `286` `.ogg` files / `312` clip IDs / **`3,528,372` B**; `audio_manifest.json` synced | `verify_release_aab.py`; `check_audio_pack.py --strict` |
| Room schema | **v1 unchanged** | code audit; no Room files modified |
| Global `Aa` semantics / excluded sources | unchanged (global `Aa` retained; `words.hk`, `espeak-ng`, `edge-tts`, self-hosted `fishaudio/s2-pro` never bundled) | code audit; gates |
| Candidate control | **LOCAL CANDIDATE only** — uncommitted working tree on `main`; NOT uploaded to Play, NOT committed, NOT pushed, CI not run; **rc11 remains live on Closed Testing** | `git status`; this record |

---

## 2. What Changed in rc12

Usability-first Wave C2 implementation per `docs/USABILITY_FIRST_PLAN_AND_WAVE_D_2027-01-02.md`. No audio/content/room/schema changes: audio truth remains `286` `.ogg` / `312` clip IDs / `3,528,372` B; content counts unchanged.

| Task | Status | Summary / evidence |
| :--- | :--- | :--- |
| **U1 — C3.1 per-syllable tone rendering for Lines 2–5** | **Implemented + verified** | Lines 2–5 now use per-syllable tone parsing/rendering equivalent to Line 1 rather than flat single-MID `simpleLine`: new `ToneLineParser.kt` parses Jyutping tone digits (1–6, changed tone `*2`, neutral, punctuation/spaces) and Pinyin tone marks/digits; `Line2Content.kt`–`Line5Content.kt` and `RubySentenceFlow.kt` updated for tone parsing/rendering and wrapping; `Models.kt`/`SeedContent.kt`/`StoryContent.kt` changes are U2 script-variant additions. Word groups wrap internally via `FlowRow(... Modifier.weight(1f, fill = false) ...)` in `RubySentenceFlow.kt`. New tests: `ToneLineParserTest.kt`, `Line2To5ToneRenderingRegressionTest.kt`. Emulator QA confirmed multi-tone per-syllable colors/contours on Lines 2–5 at 411dp/1.0 and wrapping at 360dp/1.5/Extra large with no clipping (including the previously clipped Line 4 `ep_16` target phrase `請問甜度冰塊怎麼調整？` → two rows of 5 syllables, all 10 syllables + `？` visible). Evidence: `rc12b_u1_line2/3/4/5_*_411dp_fs10.*`, `46d_line4_chat_360dp_fs15_xl_target_fixed.*`. |
| **U2 — global `Aa` script consistency** | **Implemented + verified** | Routed remaining hard-coded Chinese display labels through the `ScriptProfile` display resolution (Home route/station labels, Pocket Cinema story titles, Share Card Cantonese row) while preserving regional vocabulary (e.g. HK `地鐵` / TW `捷運` wording is not normalized away). New tests: `ScriptProfileDisplayTest.kt` and the `ui/` test folder. Emulator QA verified HK Trad / TW Trad / CN Simp switching updates Home, Pocket Cinema and Share Card labels with regional terms preserved; XL script switch `過關北上` → `过关北上`, Line 4 route stations `捷運怎麼走`/`土豆是花生？` → simplified. Evidence: `rc12b_aa_script_hk*`, `rc12b_aa_script_mainland_selected*`, `rc12b_home_xl_after_script_cn*`, `rc12b_home_line4_cn_stations*`, prior `14b`, `17`, `19c`, `20`, `20b`, `22`, `24`, `24d`, `26`–`35c`. |
| **U3 — accessibility semantics, cleanup & micro-copy** | **Implemented + verified (with XML caveat)** | Added `selected`/`Role.Tab` semantics to Metro Line strip, Lesson Chat switchboard, filter chips, Share Card progress description, `Aa` segmented controls; new connected test `U3AccessibilitySemanticsTest.kt` (8 tests). Home locked-episode copy zero-padded (`Complete Ep. 17 first to unlock Ep. 18`) with `toIntOrNull()` guard; micro-copy/cleanup items in touched screens; Share card progress exposes `Share card 1 of 28` / `1 of 6`. Emulator QA verifies `selected="true"` on active tabs/chips, `ProgressBar` content-desc, `checkable/checked=true` on Aa segments; **caveat:** `uiautomator` XML does not expose Compose `Role.Tab`/`progressBarRangeInfo` and TalkBack remains unverified. Evidence: `connected_api30_rc12_full_rerun.xml` (includes `U3AccessibilitySemanticsTest` 8 tests), `rc12b_home_locked_tap_360dp_fs15_xl.*`, `rc12b_share_card_360dp_fs15_xl.*`, `rc12b_aa_extra_large_selected*`, `46d`–`46f`. |
| **U4 / Phase 0 — runtime UX checks where applicable** | **Exercised on emulator where reachable; feedback triage ongoing / owner-dependent** | Runtime checks on API 30 `emulator-5556`: locked-episode copy/toast, backup import error friendly toast, `Aa`/Extra-large and script checks, Word of the Day provider registration + widget picker listing. Existing rc11/runtime backup error toast (`That file doesn't look like a valid JadePass backup.`) retained; widget code untouched. **Not closed:** Closed Testing tester-feedback triage remains ongoing/owner-dependent — no real tester feedback batch beyond existing evidence was available. Widget placement/theme rendering on launcher, physical-device QA, TalkBack, Bluetooth, API 26–36 matrix, TTS fallback path remain not run. Evidence: `rc12b_home_locked_tap*`, `c1_3_backup_invalid_error_toast.png`, `55b_after_key_select.*`, `58_widget_picker.*`, `dumpsys appwidget` re-check. |
| **VER-12** | **Done locally** | Version bump `12` / `1.0.0-rc12` in `app/build.gradle.kts`; `tools/verify_release_aab.py` expectations updated to 12 / rc12; `PassSettingsAboutSheetTest.kt` updated; verifier 9/9 PASS on rebuilt AAB; connected instrumentation 21/21 PASS. |

---

## 3. Deterministic Gates, Tests and Release Build — Observed Results

All deterministic gates and Gradle tasks were run on 2027-01-02 after the final fixes; all PASS.

### 3.1 Python / shell gates

| Check | Observed result |
| :--- | :--- |
| `python tools/build_audio/check_audio_pack.py --strict` | **PASS** — `312/312 native Opus clips present (3445.7 KB / 4096 KB cap) | orphans=0 | hash_mismatches=0 | manifest synced` |
| `python tools/content_factory/verify_kotlin_sync.py --strict-assets` | **PASS** — `307 explicit content clipIds verified`, `312/312 manifest IDs covered`, `286 total pack entries`; 24 ChatEpisodes, 32 StoryParagraphs, 78 ReviewCardSides, 28 BridgeSharePayloads, 16 SoundDrillOptions |
| `python tools/content_factory/lint_content_factory.py` | **PASS** — 11 packs, 286 clips, 0 errors / 0 warnings |
| `python tools/content_factory/check_pack_drift.py` | **PASS** — clean: 11 active packs, 286 entries, `text_drift=0 field_drift=0 unknown=0 duplicates=0` |
| `python tools/content_factory/check_content_manifest_sync.py` | **OK with 1 pre-existing WARN** — untracked drift `Line4Content.kt ep_20 mando turn1` (Kotlin `拍支影片` vs audio `拍個影片`). Pre-existing, not introduced by rc12; documented honestly. |
| `bash tools/test_preflight_check.sh` | **PASS 9/9** (offline signing-gate tests) |
| `python tools/verify_release_aab.py` | **PASS 9/9** — `versionCode=12` / `versionName=1.0.0-rc12`; merged manifest only self-permission; AAB `286` `.ogg` files = `3,528,372` B; audio SHA sample matches provenance; signer `JADEPASS`; `jarsigner -verify` verified. |

### 3.2 Gradle tests and release build

- `gradle :core-srs:test :core-dsp:test :feature-social:test :app:testDebugUnitTest :app:bundleRelease :app:assembleRelease` → **PASS** (including new `ToneLineParserTest`, `Line2To5ToneRenderingRegressionTest`, `ScriptProfileDisplayTest` and updated `PassSettingsAboutSheetTest`).
- Rebuilt artifacts: AAB `53,709,067` B / SHA-256 `39904366…2a12a1d`; APK `54,899,145` B / SHA-256 `283588fe…5adba15`.

### 3.3 Connected instrumentation

- **PASS — 21/21 tests on isolated API 30 emulator `emulator-5556` (AVD `ubvodx86`)** — `tests=21 failures=0 errors=0 skipped=0`, `time=94.132s`, timestamp `2027-01-02T18:31:38`, `BUILD SUCCESSFUL in 2m 43s`. Includes `U3AccessibilitySemanticsTest` (8), `AaReadingSettingsHiddenWarningTest` (2), `DictionarySearchPinyinGuardTest` (4), `OnboardingTrackAaTest` (3), `PassSettingsAboutSheetTest` (4).
- **Process note:** the first connected run failed to compile (`U3AccessibilitySemanticsTest.kt` unresolved `onAllNodes` import, 0 tests); after fixing the import, a second run ran 21 tests with one assertion collision (two nodes containing `"Easy"`); the test was then qualified by `Role.Tab` and the full suite passed 21/21. The stale rc11 XML (13 tests, `2027-01-02T04:00:38`) was **not** used as rc12 evidence.
- Evidence: **`docs/qa/rc12/evidence/connected_api30_rc12_full_rerun.xml`** and **`.log`**.

---

## 4. Emulator QA Summary (PASS)

Full report: **`docs/qa/rc12/EMULATOR_QA_2027-01-02.md`**; evidence: `docs/qa/rc12/evidence/`. Device: isolated API 30 `emulator-5556` (AVD `ubvodx86`); shared `emulator-5554` was never touched (only listed by `adb devices -l`).

| Check | Result | Key evidence |
| :--- | :--- | :--- |
| U1 / C3.1 Lines 2–5 per-syllable tone colors/contours (Colored mode; baseline 411dp/1.0 and XL 360dp/1.5/Extra large) | **PASS** | `rc12b_u1_line2_ep06_chat_411dp_fs10.*`, `rc12b_u1_line3_ep11_chat_411dp_fs10.*` (+`_top`), `rc12b_u1_line4_ep16_chat_411dp_fs10.*` (+`_top`), `rc12b_u1_line5_ep21_chat_canto_411dp_fs10.*` (+`_top`), `04_aa_colored_selected_411dp_fs10.*` |
| U2 `Aa` script consistency HK/TW/CN with regional vocabulary preserved | **PASS** | `rc12b_aa_script_hk_360dp_fs15_xl.*`, `rc12b_aa_script_mainland_selected_360dp_fs15_xl.*`, `rc12b_home_xl_after_script_cn.*`, `rc12b_home_line4_cn_stations_360dp_fs15_xl.*`, prior `14b`, `17`, `19c`, `20`, `22`, `24`, `26`–`35c` |
| U3 accessibility semantics / selected states / Share card progress / locked copy | **PASS (with XML caveat)** | `46d_line4_chat_360dp_fs15_xl_target_fixed.xml`, `rc12b_share_card_360dp_fs15_xl.*`, `rc12b_share_taipei_filter_360dp_fs15_xl.*`, `rc12b_home_locked_tap_360dp_fs15_xl.*`, `rc12b_aa_extra_large_selected_360dp_fs15_xl.xml`, `rc12b_aa_script_mainland_selected_360dp_fs15_xl.xml` |
| 360dp / fontScale 1.5 / Extra large wrapping (Line 4 `ep_16` fixed; Line 5 4+1/4+2 wraps) | **PASS** | **`46d_line4_chat_360dp_fs15_xl_target_fixed.png/.xml`**, `46e`, `46f`, `rc12b_line5_chat_canto_360dp_fs15_xl_wrapped.*`, `rc12b_line5_chat_canto_360dp_fs15_xl_long_clause.*`; historical clipped `46c` retained unchanged |
| C1.3 backup friendly error UI | **PASS (prior evidence retained; code untouched by blocker diff)** | `55b_after_key_select.*`, `c1_3_backup_invalid_error_toast.png`, `50_pass_sheet.*`, `51*`–`52e*` |
| C1.3 Word of the Day widget | **Provider registered + picker listing verified; launcher placement/theme rendering NOT exercised** | `58_widget_picker.*`, `58b`, `58c`, `59_after_widget_drag.*`, `dumpsys appwidget` re-check |
| Artifacts / version identity | **PASS** — sizes, SHA-256, version match on-disk outputs | `app/build/outputs/apk/release/output-metadata.json`, verifier output |
| Connected instrumentation | **PASS 21/21** | `connected_api30_rc12_full_rerun.xml/.log` |

### Minor non-blocking observations / not exercised (honest)

1. **Wrapped word-group punctuation placement (minor cosmetic):** when a single word group wraps, trailing punctuation anchors to the right edge of the wrapped phrase block rather than immediately after the last syllable (observed Line 5 XL `帶齊證件未？` 4+1 and `十四分鐘就到！` 4+2). All glyphs visible/readable.
2. **Pocket Cinema story reader top bar at XL (pre-existing, not from this change):** title ellipsizes (`Rain ...`) and squeezes header reading; paragraph body (`RubySentenceFlow`) wraps correctly. Recommended follow-up layout pass.
3. **Pocket Cinema filter strip at XL (minor):** horizontally scrollable; `Challenging` is clipped at rest until swiped.
4. **Semantics XML caveat (unchanged):** `uiautomator` does not expose Compose `Role.Tab` / `progressBarRangeInfo`; containers show `selected="true"` but `checkable=false`; **TalkBack remains unverified**.
5. **Widget placement/theme rendering on launcher** not exercised (provider registration + picker listing only).
6. **Backup error toast / widget picker** were not re-captured on the rebuilt APK; prior rc12 PASS evidence retained and their code was untouched by the FlowRow/test blocker diff.
7. **Widget `dumpsys appwidget` re-check** was verified live during the QA rerun; raw command output was not saved to the evidence folder.

### Not run / pending (honest)

- Physical-device QA, TalkBack walkthrough, Bluetooth, API 26–36 device matrix, TTS fallback path.
- Colorblind-safe tone mode runtime screenshots (Colored mode used for U1 evidence).
- Widget placement/theme render on launcher; StrictMode/logcat crash sweep.
- rc12 Play Console upload, commit/push, GitHub Actions CI, store-asset refresh (not requested; rc12 not uploaded).
- Wave D — not started per plan sequence.

---

## 5. Pending / Deferred / Owner Items

| Item | Status / owner |
| :--- | :--- |
| Owner review of rc12 local candidate | **PENDING (next step)** — review this record, QA report and evidence; then owner decides commit/push/upload to Play Closed Testing |
| Commit / push / upload rc12 | **NOT DONE** — uncommitted working tree on `main`; not pushed; no CI run; not uploaded to Play |
| rc11 on Closed Testing | **LIVE** — `1.0.0-rc11` (`versionCode 11`) remains the published Closed Testing release (2027-01-02, released Jan 2 12:23 AM); store listing update still in review |
| Closed-testing feedback triage (U4/V0.5) | **Ongoing / owner-dependent** — no real tester feedback batch available beyond existing evidence |
| Physical-device / TalkBack / Bluetooth / API 26–36 / TTS fallback QA | **PENDING owner/device** |
| Colorblind-safe tone mode runtime evidence; widget launcher render; StrictMode/logcat sweep | **Not exercised** |
| Pre-existing manifest-sync WARN (`Line4Content.kt ep_20 mando turn1` 拍支影片 vs 拍個影片) | **Pre-existing, not introduced by rc12** — left unchanged; content/lint gates otherwise clean |
| Wave D (D1–D4) | **NOT STARTED** per plan sequence (after rc12 stabilises) |

---

## 6. Evidence Index

- **Release record:** this file (`docs/qa/rc12/RELEASE.md`)
- **Emulator QA report:** `docs/qa/rc12/EMULATOR_QA_2027-01-02.md`
- **Evidence folder:** `docs/qa/rc12/evidence/` — new rerun captures `rc12b_*`, `46d`–`46f`; connected `connected_api30_rc12_full_rerun.xml/.log`; historical earlier-run captures retained (`46c` clipped target kept as history)
- **Plan & execution status:** `docs/USABILITY_FIRST_PLAN_AND_WAVE_D_2027-01-02.md`
- **Working-tree changes (uncommitted):** code/tests in `app/**` and `tools/verify_release_aab.py`; documentation updates in `README.md`, `docs/**`
- **Prior releases:** `docs/qa/rc11/RELEASE.md` (LIVE Closed Testing), `docs/qa/rc10/RELEASE.md`, `docs/qa/rc8/RELEASE.md` (historical)

---

## 7. Next Step

1. **Owner reviews rc12** (`docs/qa/rc12/RELEASE.md`, `docs/qa/rc12/EMULATOR_QA_2027-01-02.md`, evidence folder, working-tree diff).
2. On approval: commit the rc12 working tree, push to `origin/main` (triggers GitHub Actions CI — not yet run for rc12), then upload the signed AAB to Play Closed Testing and record observed timestamps. Otherwise, address any review feedback before re-running affected gates.
3. **Wave D remains deferred** until rc12 is reviewed/stabilised, per `docs/USABILITY_FIRST_PLAN_AND_WAVE_D_2027-01-02.md` sequence.
---

## 8. Independent Verification (2027-01-02)

Two independent read-only verifier rounds were run; the first round produced documentation-only findings (three stale status lines in existing docs plus three low-severity precision notes), all corrected with no code changes. Round 2 results:

- **Engineering verifier — PASS**, no findings: version identity `12` / `1.0.0-rc12`; U1 parser/rendering/wrapping; U2 script variants/resolvers; U3 semantics/cleanup and connected test fix; audio `286`/`312`/`3,528,372` B, Room v1, global `Aa`, excluded sources, no secrets/keystores/WAVs; gates and artifact hashes match evidence; no overclaim of commit/push/CI/upload.
- **UI/QA evidence verifier — PASS**, no blocking findings: U1 Lines 2–5 per-syllable tone evidence and `46d` 5+5 XL wrap fix; U2 HK/TW/CN script evidence with regional vocabulary preserved; U3 semantics/locked copy/backup/widget picker evidence; connected XML 21/21; artifact hashes/sizes; limitations stated honestly.
- **Release/docs verifier — PASS**, no findings: rc12 consistently labeled local candidate (not committed/pushed/uploaded; CI not run), rc11 remains live Closed Testing, historical rc10/rc11 records preserved, artifact/gate/QA claims match on-disk files and evidence, no sensitive files/links added.
