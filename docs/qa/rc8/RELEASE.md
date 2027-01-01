# JadePass (`玉通`) — `1.0.0-rc8` Release Record

> **Status at time of writing (2027-01-01, updated after the required-findings fix pass): SOURCE COMPLETE; UNIT TESTS + SIGNED rc8 AAB BUILT & VERIFIED; EMULATOR A2.8 + OWNER APPROVALS PENDING.**
> `app/build.gradle.kts` is bumped to `versionCode = 8` / `versionName = "1.0.0-rc8"`, all Wave A source/doc changes are in the working tree (uncommitted). 2027-01-01 integration-fix gate: **unit tests green** (`./gradlew.bat :core-srs:test :core-dsp:test :feature-social:test :app:testDebugUnitTest :app:bundleRelease --no-daemon` → `BUILD SUCCESSFUL in 5m 40s`), **signed rc8 AAB built** (`53,615,170` B, SHA-256 `7961caae19b630da9ff1042c105efda5af2e34a2a72fe6337af555b1b16554b0`), **`tools/verify_release_aab.py` → `RESULT: PASS` (7/7 checks)**. Still **NOT RUN / PENDING**: rc8 emulator checks (A2.8), signing-gate negative Gradle tests, owner approvals (About copy/LICENSE, final audition of the 11 retake files, A2.9 thresholds).
> This file is the single internal release record; Play user-facing notes live in `docs/PLAY_STORE_LISTING.md` §2.

---

## 1. Identity

| Field | Value | Source |
| :--- | :--- | :--- |
| versionCode | **`8`** | `app/build.gradle.kts:51` |
| versionName | **`1.0.0-rc8`** | `app/build.gradle.kts:52` |
| Package | `app.jadepass` | `app/build.gradle.kts` |
| compileSdk / targetSdk / minSdk | `36` / `36` / `26` | `app/build.gradle.kts` |
| Release signing | hard gate: release packaging tasks fail without signing unless `-PallowDebugRelease=true` | `app/build.gradle.kts:112-132` |
| Signer alias required | `JADEPASS` (not debug) | `tools/verify_release_aab.py` |
| Audio pack | `286` `.ogg` files / `312` clip IDs / **`3,528,372` B** (`3445.7 KB`) | `app/src/main/assets/audio/audio_manifest.json`, `docs/provenance/audio_build_manifest.json` |
| Native-ear QA | `286/286` files reviewed, 0 review flags pending — **275 accepted + 11 retake files pending owner final audition (A3.3a; “286/286 accepted” NOT claimed yet)**; provenance: 275 `native_ear_reviewed_ok` + 11 `owner_final_audition_pending` | `docs/COMPLIANCE_AND_QA.md` §4, `docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md`, `docs/qa/rc8/RETAKE_SIGNOFF.md` |

## 2. Build & Verification — Current Gate Status

### 2.1 Run and observed on 2027-01-01 (doc truth-sync turn; read-only commands)

| Check | Command | Result |
| :--- | :--- | :--- |
| Audio pack strict gate | `C:/Python314/python.exe tools/build_audio/check_audio_pack.py --strict` | **PASS** (exit 0): `Audio pack: 312/312 native Opus clips present (3445.7 KB / 4096 KB cap) \| orphans=0 \| hash_mismatches=0 \| manifest synced` |
| Content factory lint | `C:/Python314/python.exe -I -X utf8 tools/content_factory/lint_content_factory.py` | **PASS** (exit 0): `Lint summary: 7 anchors, 11 packs, 286 clips \| 0 errors, 0 warnings` |
| Active pack drift | `C:/Python314/python.exe -I -X utf8 tools/content_factory/check_pack_drift.py` | **PASS** (exit 0): `Drift summary: 11 active packs, 286 entries, 286 unique clip IDs \| text_drift=0 field_drift=0 unknown=0 duplicates=0` + `CLEAN` |
| Kotlin ↔ manifest sync | `C:/Python314/python.exe -I -X utf8 tools/content_factory/check_content_manifest_sync.py` | **PASS** (exit 0): `tracked checks: 34 run, 0 failed`; `clip-bearing text sweep: 168 fields; 1 documented exception(s)`; `stale-string scan: 0 hit(s)`; 1 pre-existing untracked drift WARN (`ep_20` mando turn1 `拍支影片` vs `拍個影片`) + 1 documented dialect-mirror NOTE |
| Kotlin ↔ Content Factory sync | `C:/Python314/python.exe -I -X utf8 tools/content_factory/verify_kotlin_sync.py --strict-assets` | **PASS** (exit 0): `OK: Kotlin <-> Content Factory sync passed (98 Lines 2-5 clipIds verified, 286 total pack entries)` |
| AAB verifier (historical, before rebuild, on stale rc7 AAB) | `C:/Python314/python.exe tools/verify_release_aab.py` | **FAIL as expected** (exit 1) on the **stale rc7 AAB**: version PASS (8 / 1.0.0-rc8); AAB exists PASS (`53,584,238` B, sha256 `263ec41490e449f760539af7515dceb6f87e19570713b97f3501165dab39cb8b`); audio count 286 PASS but bytes `3,519,623` ≠ `3,528,372` **FAIL**; `cmn_ep11_t2_cmn.ogg` SHA mismatch **FAIL** (aab `116ca39f…`, size 10,643 vs provenance `199b5127…`, 15,029); `audio_manifest.json` exists PASS (57,335 B); signer block `JADEPASS` PASS; `jarsigner -verify` PASS (exit 0, `jar verified`, signed by `JADEPASS`). `checks: 5 passed, 2 failed` |
| Release signing gate | `bash tools/preflight_check.sh --release` (with JDK 21 on PATH) | **PASS** (exit 0): `RELEASE SIGNING: OK (all 4 values present, non-blank; storeFile exists and is readable)`; `OK: release signing gate passed`; gates PASS; gradle tests `BUILD SUCCESSFUL in 25s` on re-run |
| Unit tests (all modules) + signed rc8 build | `./gradlew.bat :core-srs:test :core-dsp:test :feature-social:test :app:testDebugUnitTest :app:bundleRelease --no-daemon` | **PASS** — `BUILD SUCCESSFUL in 5m 40s` (88 tasks); test XMLs: app `testDebugUnitTest` 6 suites / 30 tests / 0 failures / 0 errors, feature-social 9 tests / 0 failures, core-srs 8 tests / 0 failures, core-dsp 6 tests / 0 failures |
| Signed rc8 AAB | `app/build/outputs/bundle/release/app-release.aab` | **BUILT 2027-01-01 09:50** — `53,615,170` B, SHA-256 `7961caae19b630da9ff1042c105efda5af2e34a2a72fe6337af555b1b16554b0` |
| AAB verifier after rebuild | `C:/Python314/python.exe tools/verify_release_aab.py` | **PASS** (exit 0, `RESULT: PASS`, `checks: 7 passed, 0 failed`): version 8 / 1.0.0-rc8; AAB `53,615,170` B sha256 `7961caae…54b0`; audio count `286` / bytes `3,528,372`; `cmn_ep11_t2_cmn.ogg` SHA-256 `199b5127…3ee2` matches provenance; `audio_manifest.json` present (`58,297` B); signer block `JADEPASS`; `jarsigner -verify` exit 0 (`jar verified`, signed by `JADEPASS`, not debug) |

### 2.2 Still pending / not run — required before rc8 upload

| Check | Command | Status |
| :--- | :--- | :--- |
| Unit tests (all modules) | `./gradlew.bat :core-srs:test :core-dsp:test :feature-social:test :app:testDebugUnitTest :app:bundleRelease --no-daemon` | **PASS** (2027-01-01) — 30 app tests + 9 feature-social + 8 core-srs + 6 core-dsp, 0 failures/errors (includes new `DictionaryDisplayReadingsTest` 5 tests, `MasteryIncentivesTest` 9 tests) |
| Release build (signed) | `./gradlew.bat :app:bundleRelease --no-daemon` (with `keystore.properties` or `JADEPASS_*` env; pre-check `bash tools/preflight_check.sh --release`) | **PASS** (2027-01-01) — signed `JADEPASS`, AAB `53,615,170` B, SHA-256 `7961caae19b630da9ff1042c105efda5af2e34a2a72fe6337af555b1b16554b0` |
| Signing-gate negative tests (Gradle) | `:app:bundleRelease` without signing must fail; `-PallowDebugRelease=true` allowed; `:app:testDebugUnitTest` / `:app:assembleDebug` unaffected | **NOT RUN** — preflight `--release` signing validator PASSED 2027-01-01, but the no-signing failure path + `-PallowDebugRelease=true` smoke were not exercised in this pass |
| AAB verifier after rebuild | `C:/Python314/python.exe tools/verify_release_aab.py` | **PASS** — `RESULT: PASS`, 7 passed / 0 failed (see §2.1) |
| AAB manifest versionCode/versionName | none in repo (`verify_release_aab.py` reads `app/build.gradle.kts`, not the proto manifest) | **PENDING** — check with `bundletool`/`aapt2` or Play Console |
| Full `preflight_check.sh` (normal + `--release`, incl. gradle) | `bash tools/preflight_check.sh --release` | **PASS** (`--release` end-to-end, exit 0, includes signing validator + gates + gradle tests); plain `preflight_check.sh` without `--release` not run separately |
| Emulator verification A2.8 (Pixel_8_Virtual API 37) | — | **NOT RUN** for rc8 UI changes (Hidden warning, onboarding `Aa`, dictionary display readings, Sound Lab schema, romanized X-Ray/DYK/share labels, city names, About links + TalkBack, Extra-large/360dp layout, ShareCard PNG at Extra large) |
| Owner approvals | — | **PENDING**: About user-facing copy + LICENSE scope (A3.1); final audition verdict on the 11 merged retake files (A3.3a, `RETAKE_SIGNOFF.md`); A2.9 threshold numbers |

### 2.3 Fields to fill after the build (do not pre-fill)

- rc8 `app-release.aab` size: `53,615,170` bytes
- rc8 `app-release.aab` SHA-256: `7961caae19b630da9ff1042c105efda5af2e34a2a72fe6337af555b1b16554b0`
- `jarsigner -verify` output + signer alias: exit 0, `jar verified`, signed by `JADEPASS` (not debug)
- Unit-test summary (`BUILD SUCCESSFUL`): `BUILD SUCCESSFUL in 5m 40s` (app 30 / feature-social 9 / core-srs 8 / core-dsp 6 tests, 0 failures/errors)
- Date/time + JDK/gradle used: 2027-01-01 ~09:44–09:50 local; JDK 21.0.12.1 (Temurin), Gradle 8.8 wrapper

## 3. What Changed in rc8 (Wave A task map)

| Task | Summary | Key files / evidence |
| :--- | :--- | :--- |
| **A1.1** | Kotlin content ↔ audio manifest sync: ep09 bridge `行，算你十八块吧，拿好啊！` (+ `惠顾` gloss removed); ep18 `speakerId`/Mando `turn1/2SpeakerId` → `T1_xiao_lin`; `cin4*2` notes (`罰錢`/`罚钱`, bridge quote); ep20 TW bridge `不會！下次一起去深圳跟香港玩！` (Canto `跨城玩` kept to match `ep20_t2_yue`); ep22 `扣一，八八` + gloss; `wó kǎolǜ`. New `tools/content_factory/check_content_manifest_sync.py` (34 tracked checks, 168-field sweep, stale-string scan). | `Line2Content.kt`, `Line3Content.kt`, `Line4Content.kt`, `Line5Content.kt`, `SeedContent.kt`, `ContentRegistry.kt`, `check_content_manifest_sync.py` |
| **A1.2** | Pack reconciliation: 33 superseded duplicate entries archived to `tools/content_factory/packs/_archive/superseded_duplicates_polish_rc5.json`; active packs = 11 files / 286 entries / 286 unique clip IDs; every active pack has `_sync_note`; `polish_rc5` precedence; `rev_mgoi_cmn` kept in manifest as alias of `sc_gz_thanks_cmn`; 3-entry `slang_warning_allowlist` in `lexicon_rules.json`; new `tools/content_factory/check_pack_drift.py`. | `tools/content_factory/packs/*.json`, `lexicon_rules.json`, `lint_content_factory.py`, `check_pack_drift.py` |
| **A1.3** | Manifest/provenance hygiene: 6 T1 files (`cmn_m7_1..3_cmn.ogg`, `cmn_nm_1..3_cmn.ogg`) aligned to `zh-TW`; buckets now clip IDs `153 zh-HK / 129 zh-CN / 30 zh-TW`, files `141 / 120 / 25`; 26 null `speaker_id`s backfilled (`14 legacy_v1_1`, `10 A1_male_clear`, `2 A2_female_news`); `pica_run.native_ear_review` corrected (140 flagged + `rev_wan_yue` unflagged → keep Pica 2027-01-01; 129 Pica + 12 old VoxCPM2); 3 legacy entries given `qa_status = native_ear_reviewed_ok` (286/286 carry `qa_status`); sanitized QC evidence copied to `tools/build_audio/zh_retake_2027-01-01/qc/` and `tools/build_audio/pica_full/qc/`; READMEs updated; `_staging/` added to `.gitignore`. Both `audio_manifest.json` copies byte-identical. | manifests, `docs/provenance/audio_build_manifest.json`, READMEs, `.gitignore`, `qc/` dirs |
| **A1.4** | In-app clip counts: `AudioClipCatalog.clipIdCount` / `AudioPlayer.clipIdCount` added; `JadePassUiState.totalFileCount` + `totalClipIdCount`; Pass sheet + Audio Pack attribution + Tone Duel show **“286 audio files · 312 clip IDs”**; removed `clipCount=312` default. | `AudioPlayer.kt`, `JadePassViewModel.kt`, `MainActivity.kt`, `SettingsAttributionSheet.kt`, `ToneDuelScreen.kt` |
| **A2.1** | `Aa` Reading mode `HIDDEN` now opens a confirmation dialog (“Hides reading — you can switch back in Aa anytime”); cancel keeps previous mode. | `BottomSheets.kt` |
| **A2.2** | `Aa` button added to onboarding track picker (`OnboardingTrackScreen`), wired in `MainActivity.kt`; global Aa sheet renders on all routes. | `OnboardingScreen.kt`, `MainActivity.kt` |
| **A2.3** | Dictionary `displayReadings(entry)` policy: show Jyutping; show Pinyin only for Pan-Chinese rows or real Mandarin equivalents, otherwise omit (or flag `literal reading`); decorative non-clickable speaker icon removed; bookmark target 48dp. New test `DictionaryDisplayReadingsTest`. | `DictionaryRepository.kt`, `DictionarySearchScreen.kt`, `DictionaryDisplayReadingsTest.kt` |
| **A2.4** | All 16 Sound Lab options now carry real Hanzi in `hanzi` + reading label + concise toneTag/gloss + real-Hanzi `ttsText`; `SoundDrillOption` schema documented. | `SeedContent.kt`, `SoundLabScreen.kt` |
| **A2.5** | Romanized/glossed X-Ray component roles and terms; `走/走甜/走青`, `形聲字 (jing4 sing1 zi6)`, radicals given readings; `Taiwan Guoyu` → `Taiwan Mandarin`; DYK terms romanized. | `Line2Content.kt`, `Line3Content.kt`, `Line5Content.kt`, `SeedContent.kt`, `AudioPlayer.kt` |
| **A2.6** | Naming/label fixes: `Cantonese / Mandarin / Bridge` lens labels; `Speed 1.0×/Slow 0.75×/Fast 1.25×`; full city names; X-Ray reading line; Review empty copy without `FSRS-6`; Companion radar labels/values match (`Sound Lab / Tone duels / Stories / Words saved / Episodes`); share `lineLabel` romanized (`GZ · 走 (zau2) = HOLD`, `ORDER FLIP · 先 (sin1)`); Home tab icon `Home`. | `PocketCinemaScreen.kt`, `XRayLabScreen.kt`, `ReviewScreen.kt`, `CompanionPassScreen.kt`, `Line2Content.kt`, `MainActivity.kt`, `SoundLabScreen.kt` |
| **A2.7** | `ReadingTextSize` scaling extended to key learner text; **policy choice recorded: option (a) — extend the named learner reading/gloss surfaces** (`ToneDuelScreen` target reading/gloss, `OnboardingScreen` Bridge samples + false-friend note, `XRayLabScreen` classification/component roles/sound family/deepNote, `LessonChatScreen` reply notes) wired to `state.display.readingFontSp` / `translationFontSp` (14sp baseline: Standard 14sp / Large 16.8sp / Extra large 20.3sp), and the docs claim narrowed from “14sp minimum everywhere” to the named surfaces; A2.7 acceptance checks at 360dp + fontScale 1.5× and `ShareCardExporter` PNG **still pending emulator verification (A2.8, not run)**; Share `Meaning:` 15sp with wrapping; `SegmentedSettingRow` wraps 4-option rows to 2×2 at narrow width / large font, ≥48dp segments, radio roles; `RubySentenceFlow` reading overflow `Ellipsis` instead of `Clip`; Share header `lineLabel` wraps 2 lines. | `BottomSheets.kt`, `RubySentenceFlow.kt`, `ShareCardScreen.kt`, `DictionarySearchScreen.kt`, `PocketCinemaScreen.kt`, `RailHomeScreen.kt`, `XRayLabScreen.kt`, `LessonChatScreen.kt`, `SoundLabScreen.kt` |
| **A2.9** | Stage thresholds rescaled to achievable units (card sides / bridge cards): LOCAL `25` sides / `2` stories; BRIDGE_WALKER `50` sides + `20` bridge cards; MASTER `70` sides + `30` bridge cards + `10` stories; Stage 3–5 `unlockHint` copy updated; `MasteryIncentivesTest` boundary tests + fixtures updated. **Unit tests PASS** (`feature-social` 9 tests / 0 failures, 2027-01-01); **owner confirmation pending.** | `MasteryIncentives.kt`, `MasteryIncentivesTest.kt` |
| **A3.1** | Always-visible **About JadePass** section in Pass sheet: brand `JadePass · 玉通 (Yuk6 Tung1)`, `Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})`, `Audio Pack · 286 audio files · 312 clip IDs`, Pica + VoxCPM2 attribution, credits line, two tappable URL rows (repo + privacy) via `LocalUriHandler.openUri` in `runCatching` with visible plain-text URLs + TalkBack text, 48dp targets. `buildFeatures.buildConfig = true` added. | `SettingsAttributionSheet.kt`, `app/build.gradle.kts`, `MainActivity.kt` |
| **A3.2** | Version bump `versionCode = 8`, `versionName = "1.0.0-rc8"`; Play release notes + roadmap row updated. | `app/build.gradle.kts`, `PLAY_STORE_LISTING.md`, `ROADMAP_AND_DECISIONS.md` |
| **A3.3** | Hard release-signing gate: `preflight_check.sh --release` validates all 4 signing inputs + storeFile (no secrets printed); Gradle `taskGraph.whenReady` guard blocks release packaging tasks without signing unless `-PallowDebugRelease=true`, no silent debug fallback; new `tools/verify_release_aab.py` (AAB exists, 286 `.ogg` count + `3,528,372` B, provenance SHA-256 of `cmn_ep11_t2_cmn.ogg` + size, `audio_manifest.json` present, `META-INF` block `JADEPASS`, `jarsigner -verify`). **Built/verified 2027-01-01: unit tests + signed AAB + verifier PASS (7/7).** Signing-gate negative Gradle tests still NOT RUN. | `app/build.gradle.kts`, `tools/preflight_check.sh`, `tools/verify_release_aab.py` |
| **A3.3a** | 11-file → 13-clip-ID retake sign-off matrix with final SHA-256/duration/LUFS/true peak, speakers, texts, consumers, owner verdict column. **Owner final audition verdict PENDING** — docs no longer claim “286/286 accepted / QA complete” (now “286/286 reviewed, 0 review flags pending — 275 accepted + 11 retakes pending owner final audition”); provenance retake entries marked `owner_final_audition_pending`. | `docs/qa/rc8/RETAKE_SIGNOFF.md`, `docs/provenance/audio_build_manifest.json` |
| **A1.5 / A3.5 (partial)** | Live-doc truth-sync sweep + release/rollout docs: README, PRIVACY policy (md + html) to `1.0.0-rc8`, COMPLIANCE_AND_QA, ROADMAP, PLAY_STORE_LISTING, DEEPSEEK_HANDOFF, DESIGN_AND_CONTENT_BACKLOG, DESIGN_DETAIL_V2, PICA_FULL_AUDIT, CONTENT_AND_AUDIO_AUDIT, research baselines, ZH_NATIVE_EAR_REVIEW, UI_REVIEW annotations, `docs/qa/rc8/{RELEASE,RETAKE_SIGNOFF,PLAY_ROLLOUT}.md`. rc8 live-sync lines (`A1.5b`) were done in the same pass since A3.2 is already in `build.gradle.kts`; A3.5 exit review recorded in `docs/qa/rc8/RC8_SIGNOFF.md` (build/tests/AAB verified; emulator A2.8 + owner approvals pending). | see `git status` / `git diff`; `docs/qa/rc8/RC8_SIGNOFF.md` |

## 4. Known Residuals / Caveats at rc8

- **Pre-existing untracked content drift (WARN, left as-is):** `Line4Content.kt` ep20 Mando turn 1 Kotlin `這個夜景超讚，要不要拍支影片？` vs manifest `ep20_t1_tw` `這個夜景超讚，要不要拍個影片？` (outside A1.1 tracked list; non-clip preview wording margin).
- **Non-tracked DYK strings with bare Hanzi (outside A2.5 listed scope):** `Line2Content.kt` ep06/ep08 DYK (`飲茶`, `一盅兩件`, `巴士`, `士多`, `冰箱`, `雪櫃`, `小賣部`) and `Line3Content.kt` ep12 DYK `幺`.
- **Radical readings without dictionary rows:** 8 radical forms (`扌 sau2`, `氵 seoi2`, `亻 jan4`, `訁 jin4`, `糹 si1`, `攵 pok3`, `阝 fau6`, `疒 nik6`) were annotated from standard linguistic readings, not `dictionary.db`.
- **QA provenance caveat:** 128/129 Pica entries carry `qa_status` only (no per-entry listener/date/source; only `yue_rev_wan_yue.ogg` has full metadata). Archived feedback backs them; standardizing is deferred (C2.3). **A3.3a pending:** the 11 retake entries carry `qa_status = owner_final_audition_pending` until the owner signs `RETAKE_SIGNOFF.md`; “286/286 accepted / QA complete” must not be claimed before then.
- **A2.7 scope:** policy option (a) applied to the named learner surfaces only (14sp baseline via `ReadingTextSize`); non-scaling micro-labels/buttons retain existing sizes. A2.7 acceptance checks (360dp + fontScale 1.5×, `ShareCardExporter` PNG) remain pending emulator A2.8.
- **Emulator A2.8 not run** in the integration-fix pass (no emulator execution); rc8 UI/360dp/fontScale/ShareCard PNG checks remain pending.
- **Signing-gate negative Gradle tests** (no-signing fail path, `-PallowDebugRelease=true` smoke) not run in the integration-fix pass.
- **Provenance schema:** mixed `total_clips` vs `total_clip_ids`, alias listing (`rev_mgoi_cmn`) and root `LICENSE` remain open (P1 hygiene).
- **`verify_kotlin_sync.py --strict-assets`** still checks only the 98 Lines 2–5 clip IDs + 286 pack entries; Line-1/L0/story IDs resolve implicitly (B2.2).
- **Store screenshots** still Dec 30 / rc3-era; refresh in Wave B (B4.1).
- **No commits/push** were made by the rc8 implementation lanes or this doc sync; working tree only.

## 5. Next Steps to Close rc8

1. ~~`bash tools/preflight_check.sh --release` → unit tests → `:app:bundleRelease` → `python tools/verify_release_aab.py` → record §2.3 fields~~ — **DONE 2027-01-01** (all PASS; recorded in §2.3).
2. Emulator A2.8 verification (Pixel_8_Virtual API 37) + 360dp/fontScale 1.5× pass + ShareCard PNG at Extra large; check AAB manifest versionCode/versionName with `bundletool`/`aapt2` or Play Console; run signing-gate negative tests; update `docs/UI_REVIEW_ENGLISH_LEARNER_2026-12-31.md` and `PLAY_STORE_LISTING.md` checklist.
3. Owner: approve About copy/License scope (incl. updated “final listening check pending” wording); audition the 11 merged retake files (`RETAKE_SIGNOFF.md`) and flip provenance `owner_final_audition_pending` → `native_ear_reviewed_ok`; confirm A2.9 thresholds.
4. Commit → push `origin/main` (user go-ahead) → upload rc8 AAB to Play Internal Testing → start Closed Testing log (`PLAY_ROLLOUT.md`).
