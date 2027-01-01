# JadePass (`玉通`) — Play Rollout Log (`1.0.0-rc9` → Production)

> **Owner-operated log** for Google Play Internal Testing → Closed Testing → Production (Wave A `A0.1`, `A3.4`, Wave B `B4.2`). **No secret values, tester emails or console tokens belong in this file** — record tester display names / counts and dates only (use private Play Console for contact details).
> **Current candidate: `1.0.0-rc9` (`versionCode = 9`)** — Wave B runtime code changes superseded rc8 as the upload candidate (B1.0). See `docs/qa/rc9/RELEASE.md`.
> **Status at time of writing (2027-01-01):** all upload/rollout steps below are **PENDING** for rc9 — rc9 **is built/verified** (2027-01-01: 96 JVM tests PASS; signed AAB `53,619,830` B, SHA-256 `e0e9056473af44851576e7eff5faed077bb0e98d4644f01a569f5c1f380707cd`; `tools/verify_release_aab.py` → `RESULT: PASS` 9/9; emulator subset P0=0 per `docs/qa/DEVICE_QA_2027-01.md`; store assets regenerated from rc9 captures), but owner approvals (About copy, 11-retake final audition), Play Console declarations, Compose instrumented suite PASS 13/13 on API 37 + API 30 (`docs/qa/rc9/evidence/40_connected_api37.*`, `41_connected_api30.xml`), physical-device/TalkBack QA and tester recruitment are still pending, and no upload has happened. **Nothing in this file claims Closed Testing has started.**

---

## 1. Closed Testing Requirement (Google Play, personal developer accounts)

- Personal accounts created after Nov 2023 must run **Closed Testing with at least 12 testers opted in for 14 continuous days** before applying for Production access.
- **Clock start = the date the 12th tester opts in** to Closed Testing (not the invite date). If opted-in count drops below 12 on any day, the 14 continuous days restart.
- Track the opted-in count **daily** (evidence for the Production access application).

## 2. Owner Task A0.1 — Tester Recruitment & Track Setup (start now)

| Item | Status | Notes / fill-in |
| :--- | :--- | :--- |
| Play Console Closed Testing track created (or reused) | ☐ pending | Track name: `__________` |
| Tester list built (12+ people; name + invite status) | ☐ pending | Use private console/spreadsheet for emails; list only counts/aliases here |
| Invites sent | ☐ pending | Date: `__________` · Number invited: `____` |
| **12th tester opted in** (start of 14-day clock) | ☐ pending | Date: `__________` |
| Daily opted-in count tracked | ☐ pending | Table §5 |
| Play Console tester list verified ≥ 12 opted in | ☐ pending | Verified on: `__________` |

### Tester roster (aliases only)

| # | Alias | Invite date | Opt-in date | Notes |
| ---: | :--- | :--- | :--- | :--- |
| 1 | `__________` | | | |
| 2 | `__________` | | | |
| 3 | `__________` | | | |
| 4 | `__________` | | | |
| 5 | `__________` | | | |
| 6 | `__________` | | | |
| 7 | `__________` | | | |
| 8 | `__________` | | | |
| 9 | `__________` | | | |
| 10 | `__________` | | | |
| 11 | `__________` | | | |
| 12 | `__________` | | | |
| 13+ | `__________` | | | optional buffer |

## 3. Owner Task A3.4 — rc9 Upload to Internal Testing (after build verification)

**Do not upload until `docs/qa/rc9/RELEASE.md` §2.2 is closed** (unit tests, signed AAB, `tools/verify_release_aab.py` → `RESULT: PASS`, emulator subset reviewed/waived P1/P2 notes, Compose instrumented test failure resolved or explicitly waived, owner About copy approval + 11-retake final audition). The rc8 AAB is superseded; upload the **rc9** AAB.

| Step | Status | Evidence to record |
| :--- | :--- | :--- |
| Unit tests + gates green (`docs/qa/rc9/RELEASE.md` §2.1) | ☑ 2027-01-01 | `BUILD SUCCESSFUL in 41s` (`:app:testDebugUnitTest :app:assembleDebug`): app 73 tests / 9 suites, feature-social 9, core-srs 8, core-dsp 6 = 96 JVM tests, 0 failures/errors; Python gates (audio pack, lint, `verify_kotlin_sync --strict-assets` 312/312, manifest sync, pack drift) exit 0; `tools/test_preflight_check.sh` 9/9 PASS |
| Instrumented Compose tests (`:app:connectedDebugAndroidTest`) | ☑ PASS 2027-01-01 | 13/13 tests pass on API 37 (`Pixel_8_Virtual`) and API 30 (`ubvodx86`) after pinning Espresso 3.7.0 / runner 1.7.0 / ext:junit 1.3.0 and clearing seeded query field in DictionarySearchPinyinGuardTest; evidence `docs/qa/rc9/evidence/40_connected_api37.*`, `41_connected_api30.xml` |
| Signed rc9 AAB built (`JADEPASS`, not debug) | ☑ 2027-01-01 | `53,619,830` B, SHA-256 `e0e9056473af44851576e7eff5faed077bb0e98d4644f01a569f5c1f380707cd`, signed `JADEPASS` (`docs/qa/rc9/RELEASE.md` §2.3) |
| `tools/verify_release_aab.py` → `RESULT: PASS` | ☑ 2027-01-01 | `RESULT: PASS`, 9 passed / 0 failed (incl. merged manifest no network/runtime permissions, version 9 / 1.0.0-rc9) |
| AAB manifest shows `versionCode=9` / `versionName=1.0.0-rc9` (merged manifest verified locally; Play Console review pending upload) | ☑ local / ☐ Play | merged manifest `app/build/intermediates/merged_manifests/release/processReleaseManifest/AndroidManifest.xml` → 9 / 1.0.0-rc9 |
| Emulator subset QA (`docs/qa/DEVICE_QA_2027-01.md`) | ☑ emulator / ☐ physical | P0=0; P1/P2 layout notes need owner triage/waiver; physical/TalkBack/BT/API matrix pending |
| Store assets regenerated from rc9 captures (`docs/play_store/`, 8 screenshots + icon + feature graphic) | ☑ 2027-01-01 | `docs/qa/rc9/captures/` → `docs/qa/rc9/evidence/80_build_store_assets_output.txt`; owner visual review pending |
| Privacy policy URL live and showing `1.0.0-rc9` (`https://bamboogardenca-svg.github.io/jadepass/privacy-policy.html`; repo docs updated to rc9) | ☐ pending | checked date |
| Release notes updated from `docs/PLAY_STORE_LISTING.md` §2 (rc9) | ☐ pending | Play Console release name |
| **Uploaded to Internal Testing** | ☐ pending | upload date/time, Play Console release status |
| Internal Testing smoke install on a device (fresh install, airplane mode) | ☐ pending | device/API, result |
| Commit + push `origin/main` (user go-ahead) | ☐ pending | commit hash |

**Historical — rc8 (`versionCode = 8`, superseded candidate; kept for the record):** unit tests + gates + signed AAB verified 2027-01-01 (`53,615,170` B, SHA-256 `7961caae19b630da9ff1042c105efda5af2e34a2a72fe6337af555b1b16554b0`, `verify_release_aab.py` 7/7 `RESULT: PASS`; app 30 tests; see `docs/qa/rc8/RELEASE.md`). No rc8 upload was made; rc9 replaces it per B1.0.

## 4. Owner Task B4.2 — Closed Testing Clock → Production Rollout

| Step | Requirement | Status | Date / notes |
| :--- | :--- | :--- | :--- |
| Upload rc9 (`1.0.0-rc9`, `versionCode 9`) to **Closed Testing** | — | ☐ pending | `__________` |
| 12+ testers opted in | ≥ 12 | ☐ pending | 12th opt-in date: `__________` |
| 14 continuous days with ≥ 12 opted in | 14 days | ☐ pending | Day 14 completed: `__________` |
| Apply/prepare Production access review | Console | ☐ pending | applied: `__________` |
| Production access granted | Console | ☐ pending | granted: `__________` |
| Physical-device QA matrix passed (Wave B B3.1: 3 locales airplane mode, TalkBack, 360dp + 1.5× font, API 26–36) | P0/P1 resolved / waivers logged | ☐ pending | emulator subset evidence: `docs/qa/DEVICE_QA_2027-01.md`; physical report path: `__________` |
| Store assets refreshed from rc9 (8 screenshots + icon + feature graphic, `docs/play_store/`) | — | ☑ captured 2027-01-01 / ☐ owner visual review | captured from rc9 release build on `emulator-5554` (API 37); `docs/qa/rc9/captures/`; output `docs/qa/rc9/evidence/80_build_store_assets_output.txt` |
| Play declarations re-checked (Data Safety zero collection, merged manifest zero network/runtime permissions, content rating 13+, ads No, AI declaration) | — | ☐ pending owner | date: `__________` |
| **Production staged rollout 10%** | — | ☐ pending | start: `__________` → end: `__________` |
| **Production staged rollout 50%** | — | ☐ pending | start: `__________` → end: `__________` |
| **Production staged rollout 100%** | — | ☐ pending | start: `__________` |

Rollout gate: no open P0/P1 crash/ANR or content regression at each stage before widening (10% → 50% → 100%).

## 5. Daily Opted-In Count Log (Closed Testing)

| Day | Date | Opted-in testers | ≥ 12? | Continuous days counted | Notes |
| ---: | :--- | ---: | :---: | ---: | :--- |
| 1 | `__________` | `____` | ☐ | `____` | |
| 2 | `__________` | `____` | ☐ | `____` | |
| 3 | `__________` | `____` | ☐ | `____` | |
| 4 | `__________` | `____` | ☐ | `____` | |
| 5 | `__________` | `____` | ☐ | `____` | |
| 6 | `__________` | `____` | ☐ | `____` | |
| 7 | `__________` | `____` | ☐ | `____` | |
| 8 | `__________` | `____` | ☐ | `____` | |
| 9 | `__________` | `____` | ☐ | `____` | |
| 10 | `__________` | `____` | ☐ | `____` | |
| 11 | `__________` | `____` | ☐ | `____` | |
| 12 | `__________` | `____` | ☐ | `____` | |
| 13 | `__________` | `____` | ☐ | `____` | |
| 14 | `__________` | `____` | ☐ | `____` | |

*(Extend rows if the 12-tester threshold is missed on any day — the counter restarts on the next day with ≥ 12 opted in.)*

## 6. Rollback / Hotfix Notes

- If a P0 issue appears during Closed Testing or staged rollout: halt rollout in Play Console, fix on a branch, rebuild the next candidate (`rc10` if the rc9 AAB is already published — `versionCode` must increase for every upload), re-run the gates recorded in `docs/qa/rc9/RELEASE.md` (retitled for the candidate), and log the incident + dates here.
- Any post-rc9 runtime code change makes rc9 stale → new candidate per Wave B `B1.0`. (rc8 was superseded by rc9 for this reason; rc8 record kept in `docs/qa/rc8/RELEASE.md`.)
- Wave C is **deferred to post-launch / rc9+** by owner status recorded in `docs/DEVELOPMENT_WAVE_PLAN_2027-01-01.md` — do not block rc9 upload/rollout on Wave C items.
