# JadePass (`玉通`) — Play Rollout Log (`1.0.0-rc11` published on Closed Testing 2027-01-02 → Production)

> **Owner-operated log** for Google Play Internal Testing → Closed Testing → Production (Wave A `A0.1`, `A3.4`, Wave B `B4.2`). **No secret values, tester emails or console tokens belong in this file** — record tester display names / counts and dates only (use private Play Console for contact details).
> **Current release: `1.0.0-rc11` (`versionCode = 11`) is published on Closed Testing – Alpha 2027-01-02** — Play Console shows `Available to selected testers · 1 version code · Released on Jan 2 12:23 AM`, Active, 178 countries/regions; **rc10 is superseded**. rc11 is committed as `8a9dfe6` on `origin/main` (GitHub Actions CI run `53249614320` success; Pages deployment succeeded), uploaded to Internal app sharing 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; share link not stored in repo), and its store listing full description + 8 refreshed rc11 phone screenshots were uploaded/submitted for review 2027-01-02 (`2 changes sent for review`; `Changes in review`; local store assets `afe6e94`). See `docs/qa/rc11/RELEASE.md` for AAB/APK hashes, observed gates/build/emulator QA, and remaining items (C1.3 runtime widget/backup UI not exercised, physical/TalkBack/BT/API-matrix QA, store-listing review publication). **Internal app sharing** has rc11 (uploaded 2027-01-01 11:57 PM, expires 2027-03-02 11:57 PM) and rc10 (uploaded 4:17 PM, expires 2027-03-02 4:17 PM); **Internal Testing holds `1.0.0-rc9` (`versionCode = 9`, published 2027-01-01)**. Tester list `JadePass Testing` has **3 users**; the **14-day Closed Testing clock has NOT started**. See `docs/qa/rc11/RELEASE.md` and historical `docs/qa/rc10/RELEASE.md`.
> **Historical rc10 note:** `1.0.0-rc10` (`versionCode = 10`) was built/verified 2027-01-01, **published on Closed Testing (2027-01-01 4:06 PM, available to selected testers)**, and uploaded to **Internal app sharing** (2027-01-01 4:17 PM, expires 2027-03-02). Play Console rejected reusing versionCode 9 on another track ("Version code 9 has already been used"), so rc10 bumps versionCode to 10 and includes the About-copy update + Share card footer layout fix.
> **rc11 published status (2027-01-02, final build):** `1.0.0-rc11` (`versionCode = 11`) is committed as `8a9dfe6` (GitHub Actions CI run `53249614320` success) and **published on Closed Testing 2027-01-02** (`Available to selected testers · 1 version code · Released on Jan 2 12:23 AM`; 1 warning: missing native debug symbols; 0 errors; release name `1.0.0-rc11 (11)`, 100% rollout; release notes entered; rc10 superseded); Internal AAB/APK verified: AAB **`53,678,587` B**, SHA-256 `ced03963fab4fb7c15d426c8b1e3c7e64fb836d1e88384ee2bd36b8f4dc3c052` (verifier 9/9 PASS), final QA APK `54,899,145` B SHA-256 `5229cb1998e04a5424cb86aad22741b2311b85499f88294b236cb7c0f53ce01c`; Python gates PASS; 96 JVM tests PASS; connected instrumentation **13/13 PASS on API 30 `ubvodx86`**; emulator QA final: P1-1..P1-6, XL-TD (T3 tap captured), XL-XR, C1.2, C2.1 PASS; C1.1 four-combination early-frame cold starts PASS; C2.3 verified/no-op; C4.1 cleanup done (`_staging/` removed); C1.3 code/static PASS with runtime widget/backup UI not exercised. **Internal app sharing uploaded rc11 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; share link not stored in repo). Closed Testing shows rc11 (versionCode 11) as the live release; 14-day clock not started.** Store listing full description + 8 refreshed phone screenshots submitted for review 2027-01-02 (`2 changes sent for review`; `Changes in review`). See `docs/qa/rc11/RELEASE.md`.
> **Historical rc10 status (2027-01-01, updated after rc10 bump):** **rc10 is built/verified** (96 JVM tests PASS; signed AAB `53,620,443` B, SHA-256 `211b499259941336e74b716c50b23742c648b0613d2b4277f1ce078c5a6f050b`; `tools/verify_release_aab.py` → `RESULT: PASS` 9/9; Compose PASS 13/13 on API 37 + API 30; emulator subset P0=0 on rc9 build); owner sign-offs complete (About copy + LICENSE split, A2.9 thresholds, 11/11 retake audition accepted + 8 Good-with-note accepted as-is; provenance all 286 `native_ear_reviewed_ok`). **rc9 (`versionCode 9`) is published on Internal Testing (2027-01-01, owner-reported). Closed Testing published 2027-01-01 4:06 PM** (stale `2 (1.0.0-rc2)` artifact removed from the draft; 1 warning: missing native debug symbols): Play Console Closed testing - Alpha shows `Active`, release `1.0.0-rc10 (10)` **Available to selected testers · 1 version code · Released on Jan 1 4:06 PM**, 178 countries/regions. **Internal app sharing uploaded** 2027-01-01 4:17 PM (expires Mar 2, 2027 4:17 PM; `Anyone you shared the link with can download` selected; share link generated and kept out of repo). **Play Console App content:** Need attention 0, 10 actioned declarations (last edited Dec 30, 2026), policy center `No issues found`; **no separate AI-generated content declaration is listed**. **Tester recruitment remains pending** (`JadePass Testing` email list has 3 users; 14-day clock has not started); physical-device/TalkBack QA remains pending.

---

## 1. Closed Testing Requirement (Google Play, personal developer accounts)

- Personal accounts created after Nov 2023 must run **Closed Testing with at least 12 testers opted in for 14 continuous days** before applying for Production access.
- **Clock start = the date the 12th tester opts in** to Closed Testing (not the invite date). If opted-in count drops below 12 on any day, the 14 continuous days restart.
- Track the opted-in count **daily** (evidence for the Production access application).

## 2. Owner Task A0.1 — Tester Recruitment & Track Setup (start now)

| Item | Status | Notes / fill-in |
| :--- | :--- | :--- |
| Play Console Closed Testing track created (or reused) | ☑ 2027-01-01 | Track name: `Closed testing - Alpha`; Active; 178 countries/regions |
| Tester list built (12+ people; name + invite status) | ☐ pending | Email list `JadePass Testing` currently has **3 users** (Play Console Testers tab, 2027-01-01); need 9+ more added/opted in. Use private console/spreadsheet for emails; list only counts/aliases here |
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

## 3. Owner Task A3.4 — rc9 Internal Testing upload / rc10 Closed Testing upload

**Do not upload until `docs/qa/rc10/RELEASE.md` §2.2 is closed** (unit tests, signed AAB, `tools/verify_release_aab.py` → `RESULT: PASS`, emulator subset reviewed/waived P1/P2 notes, Compose instrumented test failure resolved or explicitly waived, owner About copy approval + 11-retake final audition (both approved/accepted 2027-01-01)). The rc8 AAB is superseded; upload the **rc10** AAB.

| Step | Status | Evidence to record |
| :--- | :--- | :--- |
| Unit tests + gates green (`docs/qa/rc10/RELEASE.md` §2.1) | ☑ 2027-01-01 | `BUILD SUCCESSFUL in 41s` (`:app:testDebugUnitTest :app:assembleDebug`): app 73 tests / 9 suites, feature-social 9, core-srs 8, core-dsp 6 = 96 JVM tests, 0 failures/errors; Python gates (audio pack, lint, `verify_kotlin_sync --strict-assets` 312/312, manifest sync, pack drift) exit 0; `tools/test_preflight_check.sh` 9/9 PASS |
| Instrumented Compose tests (`:app:connectedDebugAndroidTest`) | ☑ PASS 2027-01-01 | 13/13 tests pass on API 37 (`Pixel_8_Virtual`) and API 30 (`ubvodx86`) after pinning Espresso 3.7.0 / runner 1.7.0 / ext:junit 1.3.0 and clearing seeded query field in DictionarySearchPinyinGuardTest; evidence `docs/qa/rc9/evidence/40_connected_api37.*`, `41_connected_api30.xml` |
| Signed rc10 AAB built (`JADEPASS`, not debug) | ☑ 2027-01-01 | `53,620,443` B, SHA-256 `211b499259941336e74b716c50b23742c648b0613d2b4277f1ce078c5a6f050b`, signed `JADEPASS` (`docs/qa/rc10/RELEASE.md` §2.3) |
| `tools/verify_release_aab.py` → `RESULT: PASS` | ☑ 2027-01-01 | `RESULT: PASS`, 9 passed / 0 failed (incl. merged manifest no network/runtime permissions, version 10 / 1.0.0-rc10) |
| AAB manifest shows `versionCode=10` / `versionName=1.0.0-rc10` | ☑ local 2027-01-01 | merged manifest `app/build/intermediates/merged_manifests/release/processReleaseManifest/AndroidManifest.xml` → 10 / 1.0.0-rc10; Play Console Closed Testing artifact shows `10 (1.0.0-rc10)` (2027-01-01) |
| Emulator subset QA (`docs/qa/DEVICE_QA_2027-01.md`) | ☑ emulator / ☐ physical | P0=0; P1/P2 layout notes need owner triage/waiver; physical/TalkBack/BT/API matrix pending |
| Store assets regenerated (`docs/play_store/`, 8 screenshots + icon + feature graphic) | ☑ 2027-01-01 | 7 rc9 captures + **`capture_08_bridge_cards.png` recaptured from rc10** (`docs/qa/rc9/captures/` → `docs/qa/rc10/evidence/80_build_store_assets_output.txt`, `81_asset_verify.txt`); `screenshots/08_bridge_cards.png` shows new colored `jadepass.app` footer; owner visual review pending |
| Privacy policy URL live (`https://bamboogardenca-svg.github.io/jadepass/privacy-policy.html`) | ☑ 2027-01-01 | curl HTTP 200, 5,167 bytes, page shows `1.0.0-rc10` (verified 2027-01-01 after push `9ccf221`) |
| Release notes updated from `docs/PLAY_STORE_LISTING.md` §2 (rc10) | ☐ not entered | Optional Play Console release-notes field left blank (0 languages) in the 2027-01-01 Closed Testing submission; planned text remains in `docs/PLAY_STORE_LISTING.md` §2 |
| **Uploaded to Internal Testing** | ☑ rc9 2027-01-01 | owner reported rc9 (`versionCode 9`, `1.0.0-rc9`) uploaded/published on Internal Testing (Play Console shows "Available to internal testers · Not reviewed"); **rc10 uploaded to Closed Testing, submitted for review, and published 2027-01-01 4:06 PM** (stale `2 (1.0.0-rc2)` artifact removed; warning only: missing native debug symbols; Play Console release shows `Available to selected testers · 1 version code · Released on Jan 1 4:06 PM`) |
| Internal Testing smoke install on a device (fresh install, airplane mode) | ☐ pending | device/API, result |
| Commit + push `origin/main` (user go-ahead) | ☑ 2027-01-01 | commit `9ccf221` on `origin/main` |

### rc11 submission (2027-01-01)

- **Commit / CI:** rc11 committed as `8a9dfe6` and pushed to `origin/main`; GitHub Actions CI run `53249614320` **success** (3m39s); Pages deployment succeeded.
- **Closed Testing:** `1.0.0-rc11 (11)` uploaded to Closed Testing - Alpha (100% rollout; release name `1.0.0-rc11 (11)`); validation 1 warning (missing native debug symbols) and 0 errors; en-US release notes entered; submitted for review 2027-01-01 and **published 2027-01-02** — Play Console shows `Available to selected testers · 1 version code · Released on Jan 2 12:23 AM`, Active, 178 countries/regions; rc10 superseded.
- **Internal app sharing:** rc11 uploaded 2027-01-01 **11:57 PM** (version name `1.0.0-rc11`; expires **Mar 2, 2027 11:57 PM**; testers 0 at upload); share link generated and **not stored in repo**.
- **Store assets:** rc11 screenshots recaptured 2027-01-02 on isolated AVD `rc11_capture` (API 30, 1080x1920, gesture nav) into `docs/qa/rc11/captures/` → `python tools/build_store_assets.py --captures docs/qa/rc11/captures` → 10 verified assets in `docs/play_store/`; Play Console Main store listing upload pending owner.

**Historical — rc8 (`versionCode = 8`, superseded candidate; kept for the record):** unit tests + gates + signed AAB verified 2027-01-01 (`53,615,170` B, SHA-256 `7961caae19b630da9ff1042c105efda5af2e34a2a72fe6337af555b1b16554b0`, `verify_release_aab.py` 7/7 `RESULT: PASS`; app 30 tests; see `docs/qa/rc8/RELEASE.md`). No rc8 upload was made; rc10 replaces it per B1.0.

## 4. Owner Task B4.2 — Closed Testing Clock → Production Rollout

| Step | Requirement | Status | Date / notes |
| :--- | :--- | :--- | :--- |
| Upload rc10 (`1.0.0-rc10`, `versionCode 10`) to **Closed Testing** | — | ☑ published 2027-01-01 4:06 PM | Play Console Closed testing - Alpha: Active; release `1.0.0-rc10 (10)` **Available to selected testers · 1 version code · Released on Jan 1 4:06 PM**; 178 countries/regions; 7 pending changes submitted (full rollout, countries, unsync from production, resume track, tester email list JadePass Testing, feedback channel; 1 warning: missing native debug symbols) |
| Upload rc11 (`1.0.0-rc11`, `versionCode 11`) to **Closed Testing** | — | ☑ published 2027-01-02 12:23 AM | AAB `53,678,587` B SHA-256 `ced03963…c052`; release `1.0.0-rc11 (11)`, 100% rollout, en-US release notes entered; validation 1 debug-symbol warning, 0 errors; submitted for review 2027-01-01 and published 2027-01-02 — Play Console: `Available to selected testers · 1 version code · Released on Jan 2 12:23 AM`, Active, 178 countries/regions; rc10 superseded. Internal app sharing rc11 uploaded 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; link not stored in repo). |
| Play Console Main store listing update (full description + 8 rc11 phone screenshots) | — | ☑ submitted for review 2027-01-02 | Full description updated to current copy (286 files/312 clip IDs, 26 X-Ray characters, Pica+VoxCPM2 attribution); phone screenshots replaced with 8 refreshed rc11 captures in order `01_line_home_dark.png` … `08_bridge_cards.png`; AI asset declaration `Don't label assets`; Play Console `2 changes sent for review`; Publishing overview `Changes in review`; local assets `afe6e94`. |
| 12+ testers opted in | ≥ 12 | ☐ pending | Play Console Testers tab: email list `JadePass Testing` checked, currently **3 users** (2027-01-01); 12th opt-in date: `__________` |
| 14 continuous days with ≥ 12 opted in | 14 days | ☐ pending | Day 14 completed: `__________` |
| Apply/prepare Production access review | Console | ☐ pending | applied: `__________` |
| Production access granted | Console | ☐ pending | granted: `__________` |
| Physical-device QA matrix passed (Wave B B3.1: 3 locales airplane mode, TalkBack, 360dp + 1.5× font, API 26–36) | P0/P1 resolved / waivers logged | ☐ pending | emulator subset evidence: `docs/qa/DEVICE_QA_2027-01.md`; physical report path: `__________` |
| Store assets refreshed from rc10 (8 screenshots + icon + feature graphic, `docs/play_store/`) | — | ☑ refreshed 2027-01-01 / ☐ owner visual review | 7 captures from rc9 + `capture_08_bridge_cards.png` recaptured from rc10 release APK on `emulator-5554` (API 37); output `docs/qa/rc10/evidence/80_build_store_assets_output.txt`, `81_asset_verify.txt` |
| Play declarations re-checked (Data Safety zero collection, merged manifest zero network/runtime permissions, content rating, ads No, AI declaration) | — | ☑ observed 2027-01-01 (owner review optional) | Play Console App content: **Need attention 0 / You're all caught up**, **10 actioned declarations** (last edited Dec 30, 2026): Health apps, Advertising ID (`doesn't use advertising ID`), Financial features, Government apps, Data safety (`App doesn't collect or share data`; `Data isn't encrypted`), Content ratings (IARC Completed, submitted Dec 30 2026 10:02 PM; icons incl. ESRB E, PEGI 3, USK 0, IARC 3+), Target audience and content (`13-15, 16-17, 18 and over`), Sign in details, Ads (`doesn't contain ads`), Privacy policy (correct live URL). **Policy status: No issues found.** **No separate AI-generated content declaration appears in App content** — verify whether Google requires one for this account/app |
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

- If a P0 issue appears during Closed Testing or staged rollout: halt rollout in Play Console, fix on a branch, rebuild the next candidate (`rc10` if the rc10 AAB is already published — `versionCode` must increase for every upload), re-run the gates recorded in `docs/qa/rc10/RELEASE.md` (retitled for the candidate), and log the incident + dates here.
- Any post-rc10 runtime code change makes rc10 stale → new candidate per Wave B `B1.0`. (rc8 was superseded by rc10 for this reason; rc8 record kept in `docs/qa/rc8/RELEASE.md`.)
- Wave C was **deferred to post-launch / rc10+** in the rc10 pass; the rc11 submission includes the approved low-risk subset — **C1.1** theme-matched window/splash (early-frame cold-start matrix PASS), **C1.2** >=48dp targets + wrapping strips (bounds audit PASS), **C1.3** widget theme hint/friendly backup copy (code/static PASS; runtime widget/backup picker UI not exercised), **C2.1** async audio catalog (PASS, no direct StrictMode capture), **C2.3** verified/no-op, **C4.1** docs cleanup + `_staging/` removed. **C3.1** per-syllable Lines 2–5 and **all Wave D** remain deferred.

## 7. Internal App Sharing (optional wider testing outside the 12-tester list)

- Play Console → **Testing → Internal app sharing** (or `https://play.google.com/console/internal-app-sharing/`) → upload the same rc10 AAB → copy share link.
- Under **Uploaders and testers**, choose **Anyone you shared the link with can download** (or restrict to an email list).
- Testers need a Google account and must enable internal app sharing in the Play Store app: **Menu → Settings → About → tap Play Store version 7 times → toggle Internal app sharing ON**.
- Limit: **100 users per link**; links expire **60 days** after upload; versionCode need not be new (same rc10 AAB works); Play re-signs with an internal app sharing test certificate.
- Internal app sharing is **not** a testing track and **does not count** toward the Closed Testing 12-testers × 14-continuous-days requirement for Production access. Use Closed Testing for compliance and internal app sharing for extra ad-hoc testers.
- **Resolved gate (2027-01-01):** with only an Internal Testing release (`versionCode 9`, shown as "Available to internal testers · Not reviewed"), uploading to Internal app sharing failed with "The app 'app.jadepass' needs to be published before you can use internal app sharing." After the Closed Testing release `1.0.0-rc10 (10)` was published (available to selected testers 2027-01-01 4:06 PM), the same rc10 AAB uploaded successfully to **Internal app sharing** at 2027-01-01 4:17 PM (version name `1.0.0-rc10`; expires Mar 2, 2027 4:17 PM; `Anyone you shared the link with can download` selected; testers count 0 at upload; share link generated but not stored in this repo). Internal app sharing downloads do **not** count toward the Closed Testing 12-tester / 14-day clock; Closed Testing is published and the clock starts when the 12th tester opts in.
- **Alternative while Closed Testing is pending:** add up to 100 tester emails under Internal Testing → Testers and share the Internal Testing opt-in link (testers are designated, not link-only; Internal app sharing remains the link-only option once unlocked).
