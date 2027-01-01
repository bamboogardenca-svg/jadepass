# JadePass (`玉通`) — `1.0.0-rc8` Wave A Exit Review / Sign-off (`A3.5`)

> **HISTORICAL / SUPERSEDED AS PRODUCTION CANDIDATE (2027-01-01, rc10):** this is the rc8 Wave A exit review. Wave B changed runtime code after the rc8 build, so **`1.0.0-rc10` (`versionCode = 10`) is the current Production candidate — see `docs/qa/rc10/RELEASE.md`** and the Wave B execution log in `docs/DEVELOPMENT_WAVE_PLAN_2027-01-01.md`. The table below records what was true for rc8 on 2027-01-01 and is kept as history; rows marked PENDING/NOT RUN are rc8-time status unless the rc10 record says otherwise (rc10: emulator subset run with P0=0 in `docs/qa/DEVICE_QA_2027-01.md`; Compose instrumented suite PASSES 13/13 on API 37 + API 30 (`docs/qa/rc10/RELEASE.md`); owner approvals/audition: A3.3a completed later on 2027-01-01 — 11/11 retakes accepted, 8 Good-with-note accepted as-is, About/License/A2.9 approved; provenance all 286 `native_ear_reviewed_ok`).
>
> **Date:** 2027-01-01 (post-integration-fix pass) · **Branch:** `main` working tree (uncommitted, no push)
> **Scope:** Wave A tasks A1.1–A1.5, A2.1–A2.9, A3.1–A3.5. This record is the A3.5 exit review (`docs/qa/rc8/RC8_SIGNOFF.md`); it complements `docs/qa/rc8/RELEASE.md`, `docs/qa/rc8/RETAKE_SIGNOFF.md`, `docs/qa/rc8/PLAY_ROLLOUT.md` (updated for the rc10 candidate).
> **Bottom line:** source fixes are in place; **unit tests, Python gates and the signed rc8 AAB are built and verified**; **emulator A2.8, signing-gate negative Gradle tests, AAB proto-manifest version check and owner approvals remain PENDING** — rc8 is NOT yet cleared for upload/commit until those close.

---

## 1. Verified in This Pass (commands actually run 2027-01-01)

| Check | Command | Observed result |
| :--- | :--- | :--- |
| Release signing gate + all Python gates + gradle tests | `bash tools/preflight_check.sh --release` (JDK 21 on PATH) | **exit 0**: `RELEASE SIGNING: OK (all 4 values present, non-blank; storeFile exists and is readable)`; `OK: release signing gate passed`; dictionary pipeline tests 6/6 OK; dictionary.db `151023` entries / `0 words.hk leaks`; `Audio pack: 312/312 native Opus clips present (3445.7 KB / 4096 KB cap) \| orphans=0 \| hash_mismatches=0 \| manifest synced`; lint `7 anchors, 11 packs, 286 clips \| 0 errors, 0 warnings`; `verify_kotlin_sync.py --strict-assets` OK (`98 Lines 2-5 clipIds verified, 286 total pack entries`); gradle `BUILD SUCCESSFUL in 25s` |
| Unit tests + signed rc8 AAB build | `./gradlew.bat :core-srs:test :core-dsp:test :feature-social:test :app:testDebugUnitTest :app:bundleRelease --no-daemon` | **BUILD SUCCESSFUL in 5m 40s** (88 tasks); test XMLs: app `testDebugUnitTest` 6 suites / **30 tests** / 0 failures / 0 errors; feature-social **9 tests** / 0 failures; core-srs **8 tests** / 0 failures; core-dsp **6 tests** / 0 failures |
| Signed AAB verification | `/c/Python314/python tools/verify_release_aab.py` | **exit 0, `RESULT: PASS`, `checks: 7 passed, 0 failed`**: versionCode `8` / `1.0.0-rc8`; AAB `app/build/outputs/bundle/release/app-release.aab` `53,615,170` B, SHA-256 `7961caae19b630da9ff1042c105efda5af2e34a2a72fe6337af555b1b16554b0`; audio count `286` / bytes `3,528,372`; `cmn_ep11_t2_cmn.ogg` SHA-256 `199b5127…3ee2` matches provenance; `audio_manifest.json` present (`58,297` B); `META-INF` signer block `JADEPASS`; `jarsigner -verify` exit 0 (`jar verified`, signed by `JADEPASS`, not debug) |
| Provenance QA status check | Python read of `docs/provenance/audio_build_manifest.json` | all 286 entries carry `qa_status`: **275 `native_ear_reviewed_ok` + 11 `owner_final_audition_pending`** (the 11 entries with `retake_take_id`); JSON valid |

## 2. Integration-Fix Findings Closed

1. **Residual learner-visible “Canto/Mando” + “FSRS-6” strings** — fixed in `Line2Content.kt:347` (`(Cantonese)` / `(Mandarin)`), `Line5Content.kt:157-158` (`Cantonese equivalent:`), `DictionaryRepository.kt:350,366` (`Cantonese … ↔ Mandarin …`), `XRayMoreContent.kt:96` (`Cantonese b- and p-`), `SettingsAttributionSheet.kt:259` (`study progress`, no `FSRS-6`).
2. **A2.7 policy choice + typography** — recorded **option (a)**: named learner reading/gloss surfaces wired to `ReadingTextSize` at the 14sp baseline — `ToneDuelScreen.kt:299` (target reading/gloss), `OnboardingScreen.kt:354-356` (Bridge samples + false-friend note), `XRayLabScreen.kt:264,274,278-279` (classification, component roles, sound family, deepNote), `LessonChatScreen.kt:345` (reply notes). `docs/PLAY_STORE_LISTING.md:35` and `docs/UI_REVIEW_ENGLISH_LEARNER_2026-12-31.md:97` narrowed/annotated accordingly. A2.7 acceptance checks (360dp + fontScale 1.5×, `ShareCardExporter` PNG) remain **pending emulator A2.8**.
3. **QA overclaim (“286/286 accepted / 0 pending / QA complete”)** — docs now consistently say **286/286 reviewed, 0 review flags pending — 275 accepted + 11 retake files pending owner final audition** across `docs/COMPLIANCE_AND_QA.md`, `README.md`, `docs/ROADMAP_AND_DECISIONS.md`, `docs/DEEPSEEK_HANDOFF_2026-12-31.md`, `docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md`, `docs/DESIGN_AND_CONTENT_BACKLOG.md`, `docs/PLAY_STORE_LISTING.md`, `docs/qa/rc8/RETAKE_SIGNOFF.md`, `docs/qa/rc8/RELEASE.md`, `docs/CONTENT_AND_AUDIO_AUDIT_2026-12-31.md`, `docs/PICA_FULL_AUDIT_2026-12-31.md`, `docs/DELIVERY_VERIFICATION_AND_NEXT_WAVES_2027-01-01.md`; provenance retake entries marked `owner_final_audition_pending`; `PLAY_STORE_LISTING.md:80` and `DESIGN_AND_CONTENT_BACKLOG.md:183` unchecked pending owner sign-off.
4. **About copy “native-ear-verified audio retakes”** — `SettingsAttributionSheet.kt:335` now reads `updated audio retakes (final listening check pending)`. Owner approval of About copy + LICENSE scope still pending (A3.1).
5. **Signed rc8 AAB / A3.5** — AAB rebuilt and verified (see §1); this exit-review document created.
6. **rc8 unit-test status** — docs updated from “NOT RUN / not yet run” to the observed 2027-01-01 PASS results (`RELEASE.md` §2.1–§2.3, `PLAY_STORE_LISTING.md:73`, `ROADMAP_AND_DECISIONS.md:3,24,50,55`, `DEEPSEEK_HANDOFF_2026-12-31.md:15-16,24`, `PLAY_ROLLOUT.md`).

## 3. Open Items (not closed by this pass)

| Item | Status | Owner / next step |
| :--- | :--- | :--- |
| Owner final audition of the 11 DSP-processed retake files (A3.3a) | **DONE 2027-01-01 (post-rc8 record)** — 11/11 accepted, 8 Good-with-note accepted as-is; provenance all 286 `native_ear_reviewed_ok`; docs updated to “286/286 accepted” | Owner signed off; see `RETAKE_SIGNOFF.md` |
| Owner approval: About user-facing copy + LICENSE scope (A3.1) | **APPROVED 2027-01-01** | Owner approved; root `LICENSE` added; A2.9 thresholds also approved |
| Owner confirmation: A2.9 Stage 4/5 thresholds | **PENDING** (unit tests PASS) | Owner confirmation |
| Emulator verification A2.8 (Pixel_8_Virtual API 37; 360dp + fontScale 1.5×; ShareCard PNG at Extra large; Aa/Hidden warning; onboarding Aa; dictionary display readings; Sound Lab schema; X-Ray/DYK/share labels; city names; About links + TalkBack) | **NOT RUN** in this pass (emulator execution excluded) | Main agent / emulator lane; save screenshots/dumps under `docs/qa/rc8/` |
| Signing-gate negative Gradle tests (`:app:bundleRelease` without signing must fail; `-PallowDebugRelease=true` allowed) | **NOT RUN** | Release lane |
| AAB proto-manifest `versionCode`/`versionName` check (`bundletool`/`aapt2` or Play Console) | **PENDING** (`verify_release_aab.py` reads `app/build.gradle.kts`, not the proto manifest) | Release lane / Play Console |
| Plain `tools/preflight_check.sh` without `--release` | **NOT RUN** separately (`--release` end-to-end PASS covers the same gates plus signing validation) | Optional |
| Physical-device QA / TalkBack matrix (Wave B) | **PENDING** | Wave B |
| Commit → push → upload rc8 to Play Internal Testing → Closed Testing log | **PENDING** (no commits/push made in this pass) | Owner go-ahead |

## 4. Claim → Evidence Index

- Audio pack counts/bytes/hashes: `tools/build_audio/check_audio_pack.py --strict` output (§1); `tools/verify_release_aab.py` output (§1).
- QA review status: `docs/qa/rc8/RETAKE_SIGNOFF.md` (11 rows pending; §4/§5), `docs/provenance/audio_build_manifest.json` (`qa_status` counts validated read-only: 275 + 11).
- Reading-size wiring: `app/src/main/kotlin/app/jadepass/data/Models.kt:31-34,58-60` (`ReadingTextSize` scale; `readingFontSp`/`translationFontSp = 14f * scale`) and the screen lines listed in §2.2.
- Release identity: `app/build.gradle.kts:51-52` (`versionCode = 8`, `versionName = "1.0.0-rc8"`); `docs/qa/rc8/RELEASE.md` §1–§3.
