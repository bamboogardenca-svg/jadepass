# JadePass (`玉通`) — `1.0.0-rc11` Release Record

> **Status (2027-01-02, final rc11 build after P1-1 spacing fix):** **`1.0.0-rc11` (`versionCode 11`) is published on Play Closed Testing – Alpha** — Play Console shows `Available to selected testers · 1 version code · Released on Jan 2 12:23 AM`, Active, 178 countries/regions; **rc10 is superseded**. rc11 is committed as `8a9dfe6` on `origin/main` (GitHub Actions CI run `53249614320` success, 3m39s; Pages deployment succeeded), and uploaded to Internal app sharing 2027-01-01 11:57 PM (version name `1.0.0-rc11`; expires 2027-03-02 11:57 PM; unique share link not stored in repo). **Store listing update:** local rc11 captures rebuilt/verified (`afe6e94`) and uploaded to Play Console Default store listing with updated full description on 2027-01-02; submitted for review (`2 changes sent for review`; Publishing overview `Changes in review`; AI asset declaration `Don't label assets`). **14-day Closed Testing clock has NOT started** (`JadePass Testing` email list has 3 users).
>
> **Baseline:** `5fb6827` (`test: close rc10 follow-up emulator QA checks and record CI success`); rc11 committed as `8a9dfe6`; submission-status docs `8d9a10e`; store screenshot refresh/docs `afe6e94` (all pushed to `origin/main`). Final rc11 artifacts on disk were rebuilt 2027-01-01 after the compact-Home spacing fix. Historical rc10 record: `docs/qa/rc10/RELEASE.md` (kept intact; superseded on Closed Testing by rc11 2027-01-02). Emulator QA: `docs/qa/rc11/EMULATOR_QA_2027-01-01.md`. Development plan/status: `docs/qa/rc11/DEVELOPMENT_PLAN_2027-01-01.md` §11.

---

## 1. Identity and Artifacts

| Field | Value | Source |
| :--- | :--- | :--- |
| versionCode | **`11`** | `app/build.gradle.kts:52`; merged release manifest |
| versionName | **`1.0.0-rc11`** | `app/build.gradle.kts:53`; merged release manifest |
| Package | `app.jadepass` | `app/build.gradle.kts` |
| compileSdk / targetSdk / minSdk | `36` / `36` / `26` | `app/build.gradle.kts` |
| Release AAB (final build) | `app/build/outputs/bundle/release/app-release.aab` — **`53,678,587` bytes**, SHA-256 `ced03963fab4fb7c15d426c8b1e3c7e64fb836d1e88384ee2bd36b8f4dc3c052` | read-only `hashlib` over on-disk file + `tools/verify_release_aab.py` 9/9 `RESULT: PASS` |
| Release APK (final build) | `app/build/outputs/apk/release/app-release.apk` — **`54,899,145` bytes**, SHA-256 `5229cb1998e04a5424cb86aad22741b2311b85499f88294b236cb7c0f53ce01c` | `hashlib`; installed for final rc11 QA/build checks |
| Earlier rc11 iteration APKs (history) | first pass `9e1e40ca…b010`; rebuild 1 `9cdd0728…f398`; rebuild 2 `e81f7399…81e8`; rebuild 3 `dc5643…8020` | QA report / evidence `*_rebuild*` |
| Signer | `JADEPASS` (not debug); `jarsigner -verify` exit 0, `jar verified` | `verify_release_aab.py` |
| Merged release manifest | `versionCode="11"` / `versionName="1.0.0-rc11"`; only permission `app.jadepass.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (self-permission), no `INTERNET`/`ACCESS_NETWORK_STATE`/runtime permissions | verify_release_aab.py output |
| Audio pack (unchanged) | `286` `.ogg` files / `312` clip IDs / **`3,528,372` B**; `audio_manifest.json` `58,297` B | verifier output; `check_audio_pack.py --strict` exit 0 |
| Room schema | **v1 unchanged** | code audit; no Room files modified |
| Global `Aa` semantics / excluded sources | unchanged (`words.hk`, `espeak-ng`, `edge-tts` never bundled) | code audit; gates |
| Candidate control | rc11 committed `8a9dfe6`; **published on Closed Testing 2027-01-02** (`Released on Jan 2 12:23 AM`, available to selected testers; rc10 superseded); Internal app sharing uploaded 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; link not stored); store listing description + screenshots submitted for review 2027-01-02 | `docs/qa/rc8/PLAY_ROLLOUT.md`, `docs/qa/rc10/RELEASE.md` |

---

## 2. What Changed in rc11

rc11 is a pre-clock polish candidate: P1 layout fixes at 360dp + fontScale 1.5 + Extra large, minor XL notes, and a low-risk Wave C subset. Audio bytes, content counts, provenance, Room v1, global `Aa` semantics and excluded-source rules were not changed.

| Task | Status | Summary / evidence |
| :--- | :--- | :--- |
| **P1-1** Home header/brand + Continue CTA at 360dp/1.5/XL | **PASS** | `RailHomeScreen.kt`: compact stacked header (`BoxWithConstraints`), atomic `玉通`, 48dp Pass/Aa, track chip full-width, CTA after header; compact padding 6dp / spacing 6dp final fix. Final build XL: ScrollView `[0,60][900,1277]`, CTA clickable `[50,480][850,1265]` (12px margin; full rounded border visible); all CTA text visible. 411dp/1.0 inline header retained. Evidence `p1_1_home_360dp_fs15_xl_fixed.png/.xml`, `p1_1_home_411dp_fs10_final_rebuild.*`. |
| **P1-2** Review reveal at 360dp/1.5/XL + 411dp | **PASS** | `ReviewScreen.kt`: hoisted scroll + measured auto-scroll; compact spacing; top-edge guard. XL `Tap to reveal` on first frame; after tap answer/meaning inside ScrollView with no mid-glyph cut; 411dp reveal captured. Evidence `p1_2_review_*_final_rebuild.*`. |
| **P1-3** Share card preview at 411dp/360dp/XL; Meaning + pill; export | **PASS** | `ShareCardScreen.kt`: bounded layout (fixed header/filter, weighted pager, pinned controls), bounded page scroll, non-ellipsizing `lineLabel`, compact spacing, wrapping filter strip. XL rest viewport 236.8dp; reading row fully inside; 411dp rest/scrolled + exported PNG 974×1241 complete; 360dp/1.0 rest/scrolled; long labels full; XL exported PNG 800×1134 complete. Evidence `p1_3_*_final_rebuild.*`. |
| **P1-4** Aa Reading-only preview at 360dp/1.5 | **PASS** | `BottomSheets.kt`: per-syllable preview groups wrap within preview; all 4 syllables visible with no ellipsis; Both and 411dp unchanged. Evidence `p1_4_aa_*`. |
| **P1-5** Onboarding brand/Aa at 360dp/1.5 | **PASS** | `OnboardingScreen.kt`: fixed back/Aa header, atomic 3-line brand block, footer in scroll, 48dp Aa; Aa stays visible after scrolling; all tracks reachable. Evidence `p1_5_onboard_*`. |
| **P1-6** Home track chip at 360dp/1.0 | **PASS** | `RailHomeScreen.kt`: unified wrapping `TrackPickerChip` (`maxLines=1`, no soft wrap, `heightIn(min=48.dp)`); `Cantonese ▾` / `Mandarin ▾` / `Bridge ▾` single-line 320×48dp; inline at 411dp/1.0. Evidence `p1_6_home_360dp_fs10_final_rebuild.*`, `p1_6_home_360dp_fs10_after.*`. |
| **XL-TD** Tone Duel subtitle + tabs at 360dp/1.5/XL | **PASS** | `ToneDuelScreen.kt`: wrapping subtitle, FlowRow tone tabs 48dp height, no horizontal clipping. T5/T6/Checked require vertical scroll at rest; after scroll all 7 tabs visible 48dp; tapping `T3 Mid (33)` shows `試 si3 · try / test` + `Pitch contour pad for T3 Mid (33)`. Evidence `xl_td_360dp_fs15_final.*`, `xl_td_t3_selected_360dp_fs15_final.*`, `xl_td_t3_selected_scrolled_360dp_fs15_final.*`. |
| **XL-XR** X-Ray top/roles at 360dp/1.5/XL | **PASS** | `XRayLabScreen.kt`: wrapping subtitle (2 lines), FlowRow picker, compact identity/audio stack, wrapping role cards, 48dp buttons. Evidence `xl_xr_*`. |
| **C1.2** ≥48dp targets + clipped horizontal strips | **PASS** | Wrapping strips + ≥48dp targets across Search, Aa/WordGloss, Review, Share, Home line strip/Quick Lab/rail, Tone Duel tabs/buttons, X-Ray picker/buttons. Bounds audit `docs/qa/rc11/evidence/c1_2_bounds_audit.md`; 360dp/1.0 sweep completed for Search/Review/Share/Home/Quick Lab/Tone Duel/X-Ray/Aa/WordGloss. |
| **C1.1** Theme-matched splash/window background | **PASS (early-frame, rebuild 3; C1.1 code unchanged final)** | `values/colors.xml` (dark `#14161B` / light `#F6F3EC`), `values/themes.xml` dark default windowBackground + `Theme.JadePass.PaperTea`, `values-v31/themes.xml` windowSplashScreenBackground; shared theme hint in PrefsStore/MainActivity. Four cold-start combinations verified on rebuild 3: default Night Market + system light/dark corner RGB (20,22,27); Paper Tea hint + system light/dark corner RGB (246,243,236). Early-frame captures ~250–400ms, not frame-exact splash; API 31+ splash attrs not exercised on API 30. Evidence `c1_1_*`. |
| **C1.3** Widget theme awareness, friendly backup errors, imports | **PASS (code/static); runtime UI not exercised** | `WordOfTheDayWidget.kt`: shared `readThemeHint`, dark default / Paper Tea light layout, `refreshAll` wired on theme change, `previewLayout` set; `JadePassViewModel.kt`: friendly export/import errors branch by exception type with no raw `it.message`; unused imports removed. Compile/unit gates pass; static evidence `c1_3_backup_error_copy.txt`, `c1_3_static_verification.txt`. Widget on launcher + backup picker/toast runtime not exercised in emulator QA. |
| **C2.1** Move `audio_manifest.json` read off main thread | **PASS** | `AudioPlayer.kt`: owned `SupervisorJob() + Dispatchers.IO` scope, catalog via `Deferred` with empty safe fallback, counts via `StateFlow` (0/0 → 286/312), `play()` resolves/checks assets off main with token guards. **Final build emulator QA:** cold start `Status: ok`, `LaunchState: COLD`, TotalTime 3631ms at 360dp+XL, no app crash/ANR; About `Version 1.0.0-rc11 (11)` + `286 audio files · 312 clip IDs`; final-build Review/Share audio logs show audio/opus decoder + audio focus, no TTS. No direct StrictMode capture; code audit + engineering verifier confirm no main-thread asset I/O. Evidence `c2_1_cold_start_final_build.txt`, `c2_1_review_audio_logcat_final_build.txt`, `c2_1_share_audio_logcat_final_build.txt`, `c2_1_about_counts_360dp_fs15_final.*`. |
| **C2.3** Provenance schema + root LICENSE inspection | **PASS (verified/no-op)** | Read-only command output `1 286 312 286 3528372 286`; `git diff --exit-code docs/provenance LICENSE` exit 0. Evidence `c2_3_provenance_license_check.txt`. No provenance/LICENSE edits/backfill. |
| **C4.1** Stale-docs cleanup + `_staging/` | **PASS** | Live docs resynced to rc11 local-candidate truth; final docs grep `c4_1_docs_grep.txt`; `_staging/` removed (`Test-Path '_staging'` false; `c4_1_cleanup_result.txt`). C3.1 and Wave D remain deferred. |
| **VER-11** Version bump + verifier + About test | **PASS** | `app/build.gradle.kts` `11` / `1.0.0-rc11`; `tools/verify_release_aab.py` expects 11 / rc11 and passes 9/9 on final AAB `ced03963…c052`; connected instrumentation **13/13 PASS on API 30 `ubvodx86`** including `PassSettingsAboutSheetTest` rc11 assertions; evidence `connected_api30_rc11_13of13.xml`. |

---

## 3. Gates, Tests and Release Build — Observed Results

### 3.1 Python gates

| Check | Observed result |
| :--- | :--- |
| `C:/Python314/python.exe -I -X utf8 tools/build_audio/check_audio_pack.py --strict` | exit 0 — `Audio pack: 312/312 native Opus clips present (3445.7 KB / 4096 KB cap) \| orphans=0 \| hash_mismatches=0 \| manifest synced` |
| `verify_kotlin_sync.py --strict-assets` | exit 0 — 312/312 manifest IDs covered |
| `lint_content_factory.py` | exit 0 — 0 errors, 0 warnings |
| `check_content_manifest_sync.py` / `check_pack_drift.py` | exit 0 |
| `tools/test_preflight_check.sh` | 9/9 PASS |

### 3.2 JVM tests

- **96 JVM tests, 0 failures/errors/skipped** — app 73 tests across 9 suites, feature-social 9, core-srs 8, core-dsp 6.
- `BUILD SUCCESSFUL` for `:core-srs:test :core-dsp:test :feature-social:test :app:testDebugUnitTest :app:bundleRelease :app:assembleRelease --no-daemon` on the final rc11 build.

### 3.3 Connected instrumentation

- **PASS — 13/13 tests on API 30 AVD `ubvodx86` (`emulator-5556`)**, rc11 debug/test build with `ANDROID_SERIAL=emulator-5556`; clean uninstall of the prior release-signed app fixed the earlier `INSTALL_FAILED_UPDATE_INCOMPATIBLE` 0-test run. Evidence `docs/qa/rc11/evidence/connected_api30_rc11_13of13.xml` (`tests="13" failures="0" errors="0" skipped="0"`), including `PassSettingsAboutSheetTest` asserting `1.0.0-rc11` / `11`.

### 3.4 Release artifact and verifier

- Command: `C:/Python314/python.exe -I -X utf8 tools/verify_release_aab.py` → **exit 0, `RESULT: PASS`, `checks: 9 passed, 0 failed`**:
  - version `11` / `1.0.0-rc11`; merged release manifest version `11` / `1.0.0-rc11`;
  - AAB `53,678,587` bytes, SHA-256 `ced03963fab4fb7c15d426c8b1e3c7e64fb836d1e88384ee2bd36b8f4dc3c052`;
  - audio pack `286` `.ogg` / `3,528,372` B / 0 duplicates; `cmn_ep11_t2_cmn.ogg` SHA-256 matches provenance; `audio_manifest.json` `58,297` B;
  - signer blocks `['JADEPASS']`; `jarsigner -verify` exit 0 (`jar verified`, `JADEPASS`, not debug);
  - only allowlisted self-permission `app.jadepass.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`; no `INTERNET`, `ACCESS_NETWORK_STATE`, `RECORD_AUDIO`, location or contacts.
- Final APK: `54,899,145` bytes, SHA-256 `5229cb1998e04a5424cb86aad22741b2311b85499f88294b236cb7c0f53ce01c`.
- **GitHub Actions:** CI run `53249614320` for commit `8a9dfe6` **success** (3m39s; 2027-01-02T04:42:05Z); Pages deployment succeeded.

---

## 4. C2.3 — Provenance / LICENSE Verification (verified/no-op)

Evidence file `docs/qa/rc11/evidence/c2_3_provenance_license_check.txt`:
`1 286 312 286 3528372 286` (schema_version, total_clips, total_clip_ids, total_files, total_bytes, clips entries); `git diff --exit-code docs/provenance LICENSE` exit 0 (no edits). Schema aliases are already standardized; root `LICENSE` exists with owner-approved split (code Apache-2.0; dictionary data CC BY-SA 4.0; audio pack + original app content CC BY 4.0). Pica per-entry metadata backfill remains deferred.

---

## 5. Emulator QA Summary (API 30, `emulator-5556`)

Full report: **`docs/qa/rc11/EMULATOR_QA_2027-01-01.md`**; evidence: `docs/qa/rc11/evidence/`.

- Device: `emulator-5556`, AVD `ubvodx86`, Android 11 / API 30; `emulator-5554` untouched. Final QA APK `1.0.0-rc11` (`versionCode=11`, SHA-256 `5229cb19…e01c`). Configs: 360dp+1.5+Extra large (`900×1600 @ 400dpi`), 411dp+1.0 (`1080×1600 @ 420dpi`), 360dp+1.0.
- **Final results:** P1-1, P1-2, P1-3, P1-4, P1-5, P1-6, XL-TD, XL-XR, C1.2 (bounds/strips), C2.1 (final-build cold start/About/audio smoke), C2.3 (verified/no-op), C4.1 cleanup, VER-11 (13/13 connected) **PASS**. C1.1 four-combination early-frame cold-start matrix PASS on rebuild 3 (C1.1 code unchanged in final build). C1.3 code/static PASS; runtime widget on launcher + backup error picker/toast not exercised.
- **Honest limits:** physical-device QA, TalkBack, Bluetooth, API 26–36 physical matrix, TTS fallback path remain pending; C1.1 captures are early-frame (~250–400ms), not frame-exact splash; C2.1 has no direct StrictMode capture (code audit + engineering verification); rc11 store screenshots were recaptured separately on 2027-01-02 (see §9) and are ready for Play Console listing upload (owner action); share-sheet third-party target not tested. See QA report for details.

---

## 6. C4.1 Cleanup and Stale-Docs Truth Sync

- **Stale-docs cleanup:** current-version/current-candidate references in `README.md`, `docs/PLAY_STORE_LISTING.md`, `docs/ROADMAP_AND_DECISIONS.md`, `docs/DEEPSEEK_HANDOFF_2026-12-31.md`, `docs/COMPLIANCE_AND_QA.md`, `docs/PRIVACY_POLICY.md`, `docs/privacy-policy.html`, `docs/qa/rc8/PLAY_ROLLOUT.md`, `docs/qa/DEVICE_QA_2027-01.md`, `docs/DEVELOPMENT_WAVE_PLAN_2027-01-01.md`, `docs/qa/rc10/RELEASE.md` and plan execution log resynced to final rc11 state, preserving historical rc10 rc9 rc8 records. Final grep `c4_1_docs_grep.txt`.
- **Live privacy URL:** after rc11 push/Pages deployment, `curl` verified the hosted privacy page shows `1.0.0-rc11` (repo copies match `1.0.0-rc11`).
- **`_staging/`:** removed (`Test-Path '_staging'` false; `c4_1_cleanup_result.txt`). No tracked evidence is cited from `_staging/`.
- **C3.1** (per-syllable Lines 2–5 rendering) remains **deferred**, not implemented. **All Wave D** items remain **pending post-launch**. **Store screenshot recapture** for rc11 is **DONE (2027-01-02)** — 8 captures on isolated AVD `rc11_capture` (1080x1920, API 30), rebuilt/verified 10 assets in `docs/play_store/`; uploading them to Play Console Main store listing remains **pending owner**.

---

## 7. Pending / Deferred / Owner Items

| Item | Status / owner |
| :--- | :--- |
| Upload rc11 to Play / update Closed Testing | **DONE & PUBLISHED (2027-01-02)** — Closed Testing release `1.0.0-rc11 (11)` published: Play Console shows `Available to selected testers · 1 version code · Released on Jan 2 12:23 AM`, Active, 178 countries/regions; rc10 superseded; 1 debug-symbol warning only, 0 errors. Internal app sharing rc11 uploaded 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; share link not stored in repo). 14-day clock not started (3 users in `JadePass Testing`). |
| Play Console store listing update | **SUBMITTED FOR REVIEW (2027-01-02)** — full description + 8 refreshed rc11 phone screenshots uploaded to Default store listing (screenshots in order 01..08); AI asset declaration `Don't label assets`; `2 changes sent for review`; Publishing overview `Changes in review` (live listing stays old until review completes). |
| C1.3 widget on launcher / backup error picker runtime exercise | **PENDING manual/device QA** — code/static/compile PASS; no runtime widget/backup picker evidence. |
| C1.1 frame-exact splash/API 31+ behavior; C2.1 direct StrictMode capture | **Not exercised** — early-frame API30 cold starts and code audit stand in; record honestly. |
| Physical-device QA, TalkBack, Bluetooth, API 26–36 matrix, TTS fallback | **PENDING owner/device** |
| Store screenshot recapture for rc11 | **DONE (2027-01-02)** — 8 rc11 captures under `docs/qa/rc11/captures/` (isolated AVD `rc11_capture`, 1080x1920 API 30, gesture nav) → `python tools/build_store_assets.py --captures docs/qa/rc11/captures` → 10 verified RGB assets in `docs/play_store/`; output/hashes `store_assets_rc11_build_output.txt`, `store_assets_rc11_sha256.txt` |
| Upload refreshed rc11 screenshots to Play Console Main store listing | **DONE & SUBMITTED FOR REVIEW (2027-01-02)** — 8 refreshed rc11 phone screenshots uploaded in order `01_line_home_dark.png` … `08_bridge_cards.png` along with the updated full description; Play Console `2 changes sent for review`; Publishing overview `Changes in review` (live listing remains old until review completes) |
| C3.1 per-syllable Lines 2–5; Wave D | **DEFERRED / not implemented** |
| GitHub Actions CI for rc11 | **PASS** — run `53249614320` on commit `8a9dfe6`, success (3m39s); Pages deployment succeeded. |
| Docs/evidence commit | **DONE** — rc11 code/docs/evidence committed as `8a9dfe6` and pushed to `origin/main`; this post-submission status update is committed separately. |

---

## 8. Evidence Index

- **Emulator QA report:** `docs/qa/rc11/EMULATOR_QA_2027-01-01.md`
- **Evidence folder:** `docs/qa/rc11/evidence/` (final captures `p1_1_home_360dp_fs15_xl_fixed.*`, rebuild-3 unchanged-screen captures `*_final_rebuild.*`, `xl_td_*_final.*`, C1.1 `c1_1_*`, C1.2 bounds/strips `c1_2_*` + `c1_2_bounds_audit.md`, C1.3 `c1_3_*`, C2.1 `c2_1_*`, C2.3 `c2_3_provenance_license_check.txt`, C4.1 `c4_1_cleanup_result.txt` + `c4_1_docs_grep.txt`, connected `connected_api30_rc11_13of13.xml`); rc11 store captures `docs/qa/rc11/captures/`; store asset build/notes `store_assets_rc11_build_output.txt`, `store_assets_rc11_sha256.txt`, `store_assets_rc11_capture_notes.txt`; Play Console publication/store-listing submission observation `play_console_rc11_publication_and_store_listing_submission.txt`
- **Plan / status:** `docs/qa/rc11/DEVELOPMENT_PLAN_2027-01-01.md` §11 execution status
- **Historical:** `docs/qa/rc10/RELEASE.md` (rc10 published Closed Testing / Internal app sharing), `docs/qa/rc10/EMULATOR_QA_2027-01-01.md`, `docs/qa/rc8/PLAY_ROLLOUT.md`

---

## 9. Store Asset Refresh (2027-01-02)

- **Captured on:** isolated AVD `rc11_capture` (Pixel 8 profile, API 30 google_apis x86, headless port 5556; `emulator-5554` untouched), 1080x2400 physical with `wm size 1080x1920` override, density 420, font_scale 1.0, gesture navigation enabled, rc11 release APK `5229cb19…e01c`.
- **Captures:** 8 PNGs at 1080x1920 RGBA under `docs/qa/rc11/captures/`: Home dark, Search results, Bridge chat light, Read story light, X-Ray detail dark, Tone Duel dark, Companion Pass dark, Share card dark (Taipei card 2/6 TRANSIT NAME scrolled to the new Meaning + `jadepass.app` pill layout).
- **Build/verify:** `python tools/build_store_assets.py --captures docs/qa/rc11/captures` → 10 assets written and verified into `docs/play_store/` (8 screenshots 1080x1920 RGB no alpha; icon 512x512; feature graphic 1024x500). Output `docs/qa/rc11/evidence/store_assets_rc11_build_output.txt`; hashes `store_assets_rc11_sha256.txt`; capture notes `store_assets_rc11_capture_notes.txt`.
- **Uploaded:** 2027-01-02 to Play Console Default store listing in order 01..08 together with the updated full description; Play Console shows `2 changes sent for review` / Publishing overview `Changes in review`; owner visual confirmation of the live listing remains pending after review.
