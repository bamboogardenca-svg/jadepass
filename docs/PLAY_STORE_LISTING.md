# Google Play Store Listing & Compliance Sheet — JadePass (`玉通`)

## 1. Store Listing Copy

- **App Name (≤ 30 chars):** `JadePass: Canto & Mandarin` *(26 chars)*
- **Short Description (≤ 80 chars):** `Offline Cantonese & Mandarin bridge: 151K dictionary, FSRS-6 & 5 cities.` *(72 chars)*
- **Category:** Education
- **Tags / Keywords:** Cantonese, Mandarin, Jyutping, Pinyin, Hong Kong, Guangzhou, Beijing, Taipei, Chinese dictionary, flashcards, offline
- **Full Description:**

```text
JadePass (玉通) helps you learn real spoken Cantonese and Mandarin across 5 city themes — individually or side by side — completely offline with no account required.

KEY FEATURES
• 5 Connected City Lines (25 Episodes): Explore Hong Kong (Cha Chaan Teng & Temple St.), Guangzhou (Yum Cha & Old Arcades), Beijing (Hutongs & Subway Life), Taipei (Night Market & 7-ELEVEN), and Cross-Border Slang — peek between Cantonese, Mandarin, and Bridge comparisons in one tap.
• 151,023-Entry Offline Dictionary (FTS5): Instant search by Traditional/Simplified Hanzi, toneless Jyutping or Pinyin, and English — zero network needed.
• Pocket Cinema (11 Graded Stories, Easy / Mid / Challenging): Short stories across all 5 lines with tappable words, ruby annotations, Play All queue, and 0.75×/1.0×/1.25× playback.
• X-Ray Character Lab (26 Characters): Explore phono-semantic families (形聲字) with clear Real Etymology vs. Memory Hook labels, readable picker chips (glyph + Jyutping + English), plus an interactive trace pad.
• FSRS-6 Spaced Repetition Review: Smart due-date scheduling with 8/day new-card cap, city filters, Undo with quota restore, romanization fade, and Acoustic Tone Colors (+ 6 contour shapes, including a CVD-Safe palette).
• Sound Lab & Tone Duel: Train checked stops (-t/-k), changed tones (變調), lazy consonants, and all 6 Cantonese tones — with Quiet Mode for transit.
• Local-First Companion Pass & 28 Bridge Cards: Track mastery with Passport Stamps, skill badges, shareable PNG cards (including the 3-way 土豆 Tri-Bridge card), and Word of the Day widget.
• Privacy-First & Zero Permissions: No accounts, no ads, no analytics, and zero runtime or network permissions. Export or import your progress anytime as JSON.

OPEN DATA & AUDIO ATTRIBUTION
Offline dictionary adapted from CC-CEDICT (CC BY-SA 4.0), CC-Canto & CC-CEDICT Canto Readings (CC BY-SA 3.0), and JadePass editorial overrides (CC BY 4.0). Pronunciation audio (312 offline Opus clip IDs across 286 files) synthesized with koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview (Apache-2.0) for Cantonese takes and openbmb/VoxCPM2 (Apache-2.0) for Mandarin, Taiwanese and retained takes; all 28/28 share-card sides and 78/78 review-card sides are bundled offline (no TTS fallback). words.hk, espeak-ng, and edge-tts are strictly excluded.
```

## 2. Release Notes (`1.0.0-rc11`, local candidate — NOT uploaded to Play)

> **Internal record (not user-facing):** `1.0.0-rc11` (`versionCode = 11`) is a **local release candidate only — NOT uploaded to Google Play** (`docs/qa/rc11/RELEASE.md`). Final local AAB `53,678,587` B, SHA-256 `ced03963fab4fb7c15d426c8b1e3c7e64fb836d1e88384ee2bd36b8f4dc3c052`, signed `JADEPASS`; `tools/verify_release_aab.py` `RESULT: PASS` 9/9 (merged release manifest 11 / 1.0.0-rc11, only self-permission, 286 `.ogg` / 3,528,372 B); Python gates PASS; 96 JVM tests PASS; connected instrumentation **13/13 PASS on API 30 `ubvodx86`**; final QA APK `54,899,145` B SHA-256 `5229cb1998e04a5424cb86aad22741b2311b85499f88294b236cb7c0f53ce01c`; emulator QA final PASS for P1-1..P1-6/XL-TD (T3 tap captured)/XL-XR/C1.1 four-combination early-frame/C1.2/C2.1; C1.3 code/static PASS (runtime widget/backup UI not exercised); C2.3 verified/no-op; C4.1 cleanup done; audio/provenance/Room v1/global Aa unchanged. **Play state unchanged:** Closed Testing currently has `1.0.0-rc10` (`versionCode 10`) available to selected testers (`JadePass Testing` list 3 users; 14-day clock not started); Internal app sharing has rc10; rc11 is the local candidate to upload before the clock starts. Store screenshots not recaptured for rc11.

```text
JadePass 1.0.0-rc11 (versionCode 11) — local candidate, not yet uploaded to Play:
• Compact & extra-large screen polish: improved Home header/Continue card placement, Review reveal auto-scroll, Share card preview/PNG layout, Aa Reading-only preview wrap, Onboarding brand/Aa, Home track chip, Tone Duel subtitle/tabs, and X-Ray top/roles at 360dp + 1.5× font + Extra large
• Accessibility & layout: ≥48dp tap targets and wrapping chip/tab strips across Search, Review, Share, Home, Tone Duel, X-Ray and Aa/WordGloss sheets
• Theme & startup: Paper Tea/Night Market cold-start window backgrounds now match the in-app theme; audio manifest loads off the main thread with safe defaults; audio pack remains 286 files / 312 clip IDs, fully offline
• Reliability: backup export/import failures now show friendly messages without raw exception text
• No audio, content, provenance or Room schema changes
```

### Historical release notes — `1.0.0-rc10` (`versionCode 10`, published Closed Testing + Internal app sharing 2027-01-01; superseded as local candidate by rc11)

> **Internal record (not user-facing):** rc10 was the Production candidate per B1.0 at the time of this record (`versionCode = 10` / `versionName = "1.0.0-rc10"`, `app/build.gradle.kts:52-53`); it is now the last Play-published Closed Testing release and superseded as local candidate by rc11 (`1.0.0-rc11`, NOT uploaded — see §2 current section). Built and verified 2027-01-01: 96 JVM tests PASS (app 73 / feature-social 9 / core-srs 8 / core-dsp 6), signed AAB `53,620,443` B (SHA-256 `211b499259941336e74b716c50b23742c648b0613d2b4277f1ce078c5a6f050b`, signed `JADEPASS`), `tools/verify_release_aab.py` → `RESULT: PASS` 9/9 (incl. merged release manifest: no network/runtime permissions, version 10 / 1.0.0-rc10), Python gates green (312/312 clip IDs; 307 explicit + 4 legacy onboarding + 1 alias), `tools/test_preflight_check.sh` 9/9 PASS; emulator subset P0=0 (`docs/qa/DEVICE_QA_2027-01.md`); store screenshots/icons/feature graphic regenerated (7 rc9 captures + Share `capture_08` refreshed from rc10 on 2027-01-01 to show the new footer layout). **Compose instrumentation (B2.3b): PASS 13/13** on API 37 (`Pixel_8_Virtual`) and API 30 (`ubvodx86`) after pinning Espresso 3.7.0 / androidx.test runner 1.7.0 / ext:junit 1.3.0 and fixing the 4 dictionary smoke selectors (evidence `docs/qa/rc9/evidence/40_connected_api37.*`, `41_connected_api30.xml`). **Owner sign-off DONE 2027-01-01:** 11/11 retake files accepted; 8 Good-with-note accepted as-is; About copy/LICENSE/A2.9 approved; pending-retake phrase removed from About copy and rc10 AAB rebuilt. **Play Console:** rc10 (`versionCode 10`) published on Closed Testing 2027-01-01 4:06 PM (available to selected testers; 178 countries/regions) and uploaded to Internal app sharing 2027-01-01 4:17 PM (expires Mar 2, 2027); Internal Testing holds rc9 (`versionCode 9`). App content declarations observed all caught up (10 actioned; policy status no issues; no separate AI declaration listed). **Still NOT done/pending:** physical-device/TalkBack/Bluetooth/API-matrix QA; P1/P2 emulator layout notes triage; Closed Testing tester recruitment (`JadePass Testing` list has 3 users; 14-day clock not started). The rc8 AAB is superseded (rc8 record kept in `docs/qa/rc8/`). See `docs/qa/rc10/RELEASE.md`. rc10 remains the live Closed Testing release while rc11 is a local candidate.

```text
JadePass 1.0.0-rc10 (versionCode 10):
• Audio reliability: every episode, story, review card and share card now resolves by an explicit clip ID verified against all 312 bundled audio clip IDs (286 files), with an automated resolver test guarding against mismatches
• Dictionary fix: Mandarin-only filter on search results now returns the correct Mandarin entries instead of failing silently
• Cleaner install: the unused network-state permission pulled in by the media library is removed — zero runtime or network permissions
• More automated checks: expanded offline unit tests (backup/restore round-trip, study metrics, spaced-repetition quota rollback, dictionary ranking/SQL) and refreshed Play Store screenshots
• Includes everything from 1.0.0-rc8: 286-file/312-clip-ID audio pack with 11 clearer owner-accepted retakes (2027-01-01), Reading & translation size options, warn-before-"No reading", onboarding Aa, dictionary reading guard, Sound Lab option schema, romanized X-Ray/notes, plain labels, About JadePass links, and achievable Companion Pass Stage 4/5 goals

Previous (1.0.0-rc8): native-speaker pass over all 286 audio files (312 clip IDs) with 11 retakes (all accepted 2027-01-01), Reading & translation size (Standard / Large / Extra large), warn-before-"No reading", Aa on onboarding, dictionary reading guard, Sound Lab option schema, romanized X-Ray/notes, About JadePass section, Companion Pass Stage 4/5 goals fixed.
Previous (1.0.0-rc7): complete Cantonese voice pass with Pica Qwen3-TTS (129 zh-HK files re-voiced, 12 retained on VoxCPM2 — 286 audio files / 312 clip IDs, ~3.36 MiB), English-learner readability (Reading-only mode, Aa during onboarding, plain labels, bilingual Bridge notes, 26 X-Ray characters), dictionary romanization-search fix, and interaction polish.
Previous (1.0.0-rc6): 306/306 offline Opus clips (280 files), script/Jyutping/Pinyin polish and content fixes.
```

### Historical release notes — `1.0.0-rc8` (`versionCode 8`; superseded by rc10)

```text
JadePass 1.0.0-rc8 (versionCode 8):
• Voice quality: native-speaker listening pass over all 286 audio files (312 clip IDs) — 286/286 files accepted — 275 native-ear accepted and 11 Mandarin/Taiwanese lines re-recorded with clearer takes accepted 2027-01-01; every review-card side (78/78) and share-card side (28/28) bundled offline (zero TTS fallback)
• Reading & translation size: new Standard / Large / Extra large control in Aa scales the main Jyutping/Pinyin readings and English translations/glosses (14sp baseline) in lessons, stories, review, dictionary, onboarding, Tone Duel, X-Ray and Sound Lab
• Reading clarity: "No reading" now asks for confirmation first; Aa is available on the first track picker; dictionary search hides misleading Mandarin readings and labels literal readings; Sound Lab options show Hanzi + reading + gloss consistently; X-Ray Lab and Did-You-Know notes romanized; plain labels (Cantonese / Mandarin / Bridge, full city names, plain speed labels)
• New "About JadePass" section in the Pass sheet: version/build, audio pack counts, voice attribution and tappable links to the source repository and privacy policy
• Progress fix: Companion Pass Stage 4/5 unlock requirements now match what's achievable with the 39 review cards (78 sides) and 28 share cards
```

### Historical release notes — `1.0.0-rc7` (Internal Testing, 2026-12-31; superseded by rc8/rc10)

```text
JadePass 1.0.0-rc7 (versionCode 7):
• Complete Cantonese voice pass: 129 Hong Kong Cantonese files (140 clip IDs) re-voiced with Pica Qwen3-TTS (natural HK colloquial readings, changed tones & code-switch), 12 retained zh-HK files (13 clip IDs) on VoxCPM2 — 286 audio files / 312 offline Opus clip IDs (~3.36 MiB); every review-card side (78/78) and share-card side (28/28) bundled offline (zero TTS fallback)
• English-learner readability: new "Reading only" mode hides characters and shows large Jyutping/Pinyin; Aa settings available during onboarding; plain-language labels; English glosses + romanized tips in onboarding; bilingual Bridge notes, romanized share-card chips, English-first X-Ray Lab (26 characters) with readable picker, and English-first Did-You-Know notes
• Dictionary: fixed tone-marked / tone-numbered Jyutping & Pinyin search (e.g. "nǐ hǎo", "zau bing", "hai6 me1"), removed misleading Mandarin readings for Cantonese-only entries, de-duplicated results and English-first suggestions
• Interaction polish: Sound Lab pronunciation clips fixed (10 options), chat keeps your reply's romanization/English, Story reader shows Pinyin for Mandarin, Tone Duel target glosses & clearer scoring feedback, Restart confirmation, and Companion Pass weekly activity now persists across sessions

Previous (1.0.0-rc6): 306/306 offline Opus clips (280 files), script/Jyutping/Pinyin polish and content fixes.
```

## 3. Google Play Data Safety Form Answers
Because `AndroidManifest.xml` declares **zero network/runtime permissions** and there are **zero third-party analytics/ad SDKs**:
- **Does your app collect or share any of the required user data types?** → **No**
- **Is all of the user data collected by your app encrypted in transit?** → **Not applicable** (no data collected or transmitted)
- **Do you provide a way for users to request that their data be deleted?** → **Not applicable** (users can clear app data or uninstall anytime)
- **Independent security review / ads?** → **No ads**

## 4. Content Rating & Audience
- **Contains ads:** No
- **Target audience:** **13+** (single locked choice: `13–15`, `16–17`, `18 and over` — NOT child-directed)
- **Violence / Sexual / Profanity / Gambling / User-generated social content:** None (no online chat or public feeds in `1.0.0-rc11` local candidate / `1.0.0-rc10` current Closed Testing release)

## 5. Play Console Pre-Upload Checklist

**Current target: `1.0.0-rc11` (`versionCode = 11`) — local candidate, NOT uploaded to Play**
- [x] Signed rc11 `.aab` built & verified — **2027-01-01 (final build):** AAB `53,678,587` B, SHA-256 `ced03963fab4fb7c15d426c8b1e3c7e64fb836d1e88384ee2bd36b8f4dc3c052`, signed `JADEPASS`; `tools/verify_release_aab.py` re-run → `RESULT: PASS` (9/9 checks: version 11 / 1.0.0-rc11; merged release manifest only self-permission `app.jadepass.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, no network/runtime permissions; 286 `.ogg` / `3,528,372` B; `audio_manifest.json` 58,297 B). Details `docs/qa/rc11/RELEASE.md` §1/§3
- [x] Python gates + 96 JVM tests + local preflight tests — **2027-01-01:** audio pack 312/312, lint 0/0, `--strict-assets` 312/312 (307 explicit), pack drift 0, content manifest sync OK (one pre-existing warning), `tools/test_preflight_check.sh` 9/9 PASS (preflight not re-run in latest docs pass); 96 JVM tests (app 73 + feature-social 9 + core-srs 8 + core-dsp 6), 0 failures/errors (result XMLs 22:02)
- [x] Connected Compose instrumentation on rc11 — **PASS 13/13 on API 30 `ubvodx86`** on the final build incl. `PassSettingsAboutSheetTest` rc11 assertions (`docs/qa/rc11/evidence/connected_api30_rc11_13of13.xml`; `tests="13" failures="0" errors="0" skipped="0"`)
- [x] Emulator QA on final rc11 APK (`5229cb19…e01c`) — **PASS:** P1-1..P1-6, XL-TD (T3 tap captured), XL-XR, C1.2 bounds/strips incl. 360dp/1.0 sweep, C2.1 final-build cold start 3631ms + About counts + Review/Share audio smoke; C1.1 four-combination early-frame cold starts PASS on rebuild 3 (C1.1 code unchanged in final build); C1.3 code/static PASS (runtime widget/backup UI not exercised); C2.3 verified/no-op; C4.1 cleanup done. Physical/TalkBack/BT/API matrix still PENDING. See `docs/qa/rc11/EMULATOR_QA_2027-01-01.md` / `docs/qa/rc11/evidence/`
- [x] C1.1 runtime theme wiring + cold-start matrix — **DONE / emulator QA PASS on rebuild 3 (C1.1 code unchanged in final build):** `PrefsStore` UI theme hint + `MainActivity` theme/window background implemented; default Night Market corner RGB `(20,22,27)` `#14161B` and Paper Tea hint corner RGB `(246,243,236)` `#F6F3EC` under both system light/dark; early-frame captures ~250–400ms, not frame-exact splash; API 31+ starting window attr untested on API 30; `c1_1_*` evidence
- [~] C1.3 widget theme + widget/backup emulator QA — **CODE/STATIC PASS; runtime UI not exercised:** shared theme-hint reader/writer, widget `readThemeHint`/light layout/refresh hook/previewLayout and friendly type-branched backup toasts implemented; compile/unit gates pass; static evidence `c1_3_backup_error_copy.txt`, `c1_3_static_verification.txt`; launcher widget + backup picker/toast runtime evidence pending manual QA
- [x] C2.3 provenance/LICENSE read-only verification — **verified/no-op:** `1 286 312 286 3528372 286`; `git diff --exit-code docs/provenance LICENSE` exit 0; no edits; evidence file `c2_3_provenance_license_check.txt`
- [ ] Physical-device QA matrix (real device, airplane mode, TalkBack, Bluetooth, API 26–36) — **PENDING (not run)**
- [ ] Store screenshots recaptured for rc11 — **PENDING owner:** `docs/play_store/` remains rc10-era (capture_08 rc10 layout); recapture before updating Play listing/screenshots
- [ ] Play Console upload / Closed Testing update to rc11 — **NOT DONE (owner only):** Closed Testing still has rc10 (`versionCode 10`) available to selected testers; Internal app sharing has rc10; `JadePass Testing` list has 3 users; 14-day clock not started; rc11 local candidate to upload before clock starts after open caveats review
- [x] Stale-docs truth sync (rc11 local candidate; rc10 historical preserved) — **2027-01-01:** README, listing, roadmap, handoff, compliance, privacy docs, device QA note, wave plan/log, rc10 superseded note, rollout log updated to final rc11 build facts; `c4_1_docs_grep.txt` regenerated; `_staging/` removed
- [ ] Keystore password rotation (B5.1) — **PENDING owner** (`tools/SIGNING_SETUP.md`)

### Historical checklist — `1.0.0-rc10` (`versionCode = 10`, current Play Closed Testing release; superseded as local candidate by rc11)
- [x] Signed rc10 `.aab` built & verified — **2027-01-01:** AAB `53,620,443` B, SHA-256 `211b499259941336e74b716c50b23742c648b0613d2b4277f1ce078c5a6f050b`, signed `JADEPASS` (not debug); `python tools/verify_release_aab.py` → `RESULT: PASS` (9/9 checks: version 10 / 1.0.0-rc10; merged release manifest only self-permission `app.jadepass.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, no `ACCESS_NETWORK_STATE`/`INTERNET`/other permissions; 286 `.ogg` / `3,528,372` B; `cmn_ep11_t2_cmn.ogg` SHA matches provenance; `audio_manifest.json` 58,297 B; `jarsigner -verify` exit 0). Recorded in `docs/qa/rc10/RELEASE.md` §2.1/§2.3
- [x] Merged release manifest permissions verified clean: `app/src/main/AndroidManifest.xml` removes media3's transitive `ACCESS_NETWORK_STATE` with `xmlns:tools` + `tools:node="remove"`; merged manifest contains only the AndroidX Core self-permission `app.jadepass.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (declared `<permission>`, not runtime/network, not user-grantable)
- [x] Release-signing gate: `bash tools/test_preflight_check.sh` → `9/9 PASS` (offline: missing env/props, blank password, missing 4th env var, nonexistent storeFile, empty env override, valid env/props, no secret leak); `--signing-only` mode added; `:app:bundleRelease` signed `JADEPASS` (not debug). Full `bash tools/preflight_check.sh --release` end-to-end **PASS exit 0** on 2027-01-01 (`docs/qa/rc9/evidence/50_preflight_release.txt`); CI workflow not executed on GitHub Actions (no push).
- [x] Unit tests + Python gates run for rc10 — **2027-01-01:** `./gradlew.bat :app:testDebugUnitTest :app:assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 41s` (**96 JVM tests, 0 failures/errors**: app 9 suites / 73 tests incl. new `BackupManagerTest` 13, `DictionaryRankingTest` 12, `ContentClipIdResolverTest` 5, `ContentRegistryTest` 9, `StudyMetricsTest` 12, `Rc3RegressionTest` 5; feature-social 9; core-srs 8; core-dsp 6); `check_audio_pack.py --strict` (312/312, 3445.7 KB, 0 orphans, 0 mismatches), `verify_kotlin_sync.py --strict-assets` (307 explicit + 4 legacy onboarding + 1 alias = **312/312** manifest IDs, 286 pack entries), `lint_content_factory.py` (0 errors/0 warnings), `check_pack_drift.py` (0 drift), `check_content_manifest_sync.py` (OK; 1 pre-existing untracked drift WARN)
- [x] Instrumented Compose smoke tests (B2.3b): **PASS** — `:app:connectedDebugAndroidTest` **13/13 tests pass** on API 37 (`Pixel_8_Virtual`) and API 30 (`ubvodx86`) on 2027-01-01. Initial API 37 failure was test-infra only (Espresso 3.5.0 `NoSuchMethodException: android.hardware.input.InputManager.getInstance`); fixed by pinning Espresso 3.7.0 / androidx.test runner 1.7.0 / ext:junit 1.3.0 in `app/build.gradle.kts` and clearing the seeded query field in `DictionarySearchPinyinGuardTest` so Hanzi assertions target only the result row. Classes: `AaReadingSettingsHiddenWarningTest` (2), `OnboardingTrackAaTest` (3), `DictionarySearchPinyinGuardTest` (4), `PassSettingsAboutSheetTest` (4). Evidence: `docs/qa/rc9/evidence/40_connected_api37.txt/.xml`, `41_connected_api30.xml`.
- [x] Emulator subset QA (B3.1 subset + A2.8 regression) on rc10 release APK (`4c7937b6…1464`): **P0 = 0**; 360dp + fontScale 1.5 pass; onboarding Aa; Reading only; Hidden warning cancel/confirm; Extra large; Search pinyin guard; Sound Lab Cantonese drills local Opus in airplane mode with zero TTS speak logs; Review + Share audio; Share PNG chooser; About `Version 1.0.0-rc10 (10)` + `286 audio files · 312 clip IDs` + link rows; cold start 3471 ms, 0 crash lines; offline search. **P1/P2 layout polish notes recorded (owner triage pending); Mandarin Sound Lab options, Review empty-deck copy, Companion radar, Speed toggle, Tone Duel/X-Ray/Lesson XL scaling not reached.** See `docs/qa/DEVICE_QA_2027-01.md`
- [ ] Physical-device QA matrix (B3.1: real device install/smoke/audio, `zh-HK`/`zh-TW`/`zh-CN` airplane mode, TalkBack, 360dp + 1.5×, Bluetooth, API 26–36) — **PENDING (not run)**
- [x] Store assets refreshed (7 rc9 captures + Share `capture_08_bridge_cards.png` recaptured from rc10 on 2027-01-01 showing the colored `jadepass.app` footer pill): 8 neutral-named 1080×1920 RGBA captures (`docs/qa/rc9/captures/`) → `tools/build_store_assets.py` → `docs/play_store/` icon `512×512`, feature graphic `1024×500`, 8 screenshots `1080×1920` all RGB/no alpha verified (`docs/qa/rc10/evidence/80_build_store_assets_output.txt`, `81_asset_verify.txt`). Capture caveats (density 420; capture_08 card-scroll viewport clipping) in `DEVICE_QA_2027-01.md` §3. **Owner visual review pending**
- [x] About block + version bump in source: `SettingsAttributionSheet.kt` About JadePass section (brand, `BuildConfig.VERSION_NAME`/`VERSION_CODE`, `286 audio files · 312 clip IDs`, Pica + VoxCPM2 attribution, credits, tappable repo + privacy URLs with visible plain-text fallback); `versionCode = 10` / `1.0.0-rc10`; **owner approved About copy + LICENSE split (Apache-2.0 code / CC BY-SA 4.0 dictionary / CC BY 4.0 audio+content; root `LICENSE` added) and A2.9 thresholds on 2027-01-01; `(final listening check pending)` removed from About copy 2027-01-01; rc10 AAB rebuilt**
- [x] **Play App Signing** enabled in Google Play Console (`app.jadepass` Internal Testing active)
- [x] Host `docs/privacy-policy.html` at a public HTTPS URL (`https://bamboogardenca-svg.github.io/jadepass/privacy-policy.html`; **verified live 2027-01-01: HTTP 200, 5,164 bytes, showed `1.0.0-rc9`; repo updated to `1.0.0-rc10`, pending commit/push**)
- [x] Public repository / `dictionary.db` build-script URL (`https://github.com/bamboogardenca-svg/jadepass`) in `SettingsAttributionSheet.kt` for **CC BY-SA 4.0** compliance
- [x] Play Console AI asset declaration logged in `docs/COMPLIANCE_AND_QA.md` (`Don't label assets`; re-verify at submission)
- [ ] Play Console declarations (Data Safety zero collection, content rating 13+, ads No, AI declaration) re-checked for rc10 — **PENDING owner**
- [x] Native-ear QA — **286/286 files accepted, 0 review flags pending — 275 prior + 11 retake files owner-final-audition accepted 2027-01-01; 8 Good-with-note clips accepted as-is** — zh-HK 141/141 verdict-recorded (Pica review; `rev_wan_yue` confirmed keep Pica 2027-01-01); zh-CN/zh-TW 134 Good + 11 VoxCPM2 retakes adopted and accepted 2027-01-01 (`ep24_t1` = candidate C trimmed at 6.45 s; `ep11_t2` = take D). Provenance all 286 `native_ear_reviewed_ok`. Records: `docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md`, `docs/COMPLIANCE_AND_QA.md` §4, `docs/qa/rc8/RETAKE_SIGNOFF.md`
- [x] Strict Python gates passing on the current tree (`0` `words.hk` leaks, `312/312` Opus clips / `3445.7 KB`, `0` orphans, `0` SHA-256 mismatches, `verify_kotlin_sync.py --strict-assets` exit `0` with 312/312 manifest IDs covered, lint `0` errors/`0` warnings, pack drift `0`, content↔manifest sync OK)
- [x] Owner upload rc9 AAB to Internal Testing — **DONE 2027-01-01 (owner-reported published, versionCode 9)**; **rc10 (versionCode 10) built for Closed Testing**; remaining: upload rc10 to Closed Testing (12+ testers × 14 continuous days) → staged rollout 10/50/100% — **PENDING owner** (`docs/qa/rc8/PLAY_ROLLOUT.md`); keystore password rotation (B5.1) **PENDING owner** (`tools/SIGNING_SETUP.md`)

**Historical — `1.0.0-rc8` (`versionCode = 8`; superseded by rc10)**
- [x] Signed rc8 `.aab` built & verified 2027-01-01 — AAB `53,615,170` B, SHA-256 `7961caae19b630da9ff1042c105efda5af2e34a2a72fe6337af555b1b16554b0`, signed `JADEPASS`; `verify_release_aab.py` `RESULT: PASS` 7/7; rc8 unit tests `BUILD SUCCESSFUL in 5m 40s` (app 30 / feature-social 9 / core-srs 8 / core-dsp 6, 0 failures). Superseded as Production candidate by rc10 (Wave B runtime code changes); full record `docs/qa/rc8/RELEASE.md`
- [x] About block, Reading & translation size, warn-before-Hidden, onboarding Aa, dictionary display readings, Sound Lab option schema, romanized X-Ray/DYK/share labels, Companion Pass Stage 4/5 thresholds implemented in rc8 and carried into rc10

**Historical — `1.0.0-rc7` (`versionCode = 7`)**
- [x] Signed `.aab` built & verified for `rc7` (`versionCode = 7`, `1.0.0-rc7`, `targetSdk = 36`, `312/312` clipIds / `286` unique `.ogg` files + `dictionary.db`; `app-release.aab` 53,584,238 B, jarsigner verified 2026-12-31) — **stale:** predates the 11 zh-CN/zh-TW retake files merged 2027-01-01 → rebuild as **rc8** before upload
- [x] Emulator QA verified for rc7-era flows (`API 37`, `16 KB` page size, Airplane Mode, Share Card PNG Share Sheet, X-Ray 26 chars, 5-city Metro Strip, Review empty-city fix, `土豆` Tri-Bridge; `rc7` English-learner flows: onboarding `Aa`/Reading-only, `Pass 1/25`, Share Cards chips, dictionary `zau bing` → 走冰, Episode 02 translations/Restart, Sound Lab labels)
- [x] Exported 5-city Play Store visual assets into `docs/play_store/` (`icon_512x512.png`, `feature_graphic_1024x500.png`, 8 screenshots) — files dated 2026-12-30 (rc3-era, unchanged through rc7); refresh from rc8 is Wave B B4.1
