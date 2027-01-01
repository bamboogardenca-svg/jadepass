# JadePass (`玉通`) — Play Rollout Log (`1.0.0-rc8` → Production)

> **Owner-operated log** for Google Play Internal Testing → Closed Testing → Production (Wave A `A0.1`, `A3.4`, Wave B `B4.2`). **No secret values, tester emails or console tokens belong in this file** — record tester display names / counts and dates only (use private Play Console for contact details).
> **Status at time of writing (2027-01-01):** all upload/rollout steps below are **PENDING** — rc8 **is built/verified** (2027-01-01 unit tests PASS + signed AAB `53,615,170` B + `tools/verify_release_aab.py` `RESULT: PASS`, see `docs/qa/rc8/RELEASE.md`), but emulator A2.8 and owner approvals (About copy, 11-retake final audition) are still pending, no upload has happened, and tester recruitment has not been recorded. Nothing in this file claims Closed Testing has started.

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

## 3. Owner Task A3.4 — rc8 Upload to Internal Testing (after build verification)

**Do not upload until `docs/qa/rc8/RELEASE.md` §2.2 is fully green** (unit tests, signed AAB, `tools/verify_release_aab.py` → `RESULT: PASS`, emulator A2.8, owner About copy approval).

| Step | Status | Evidence to record |
| :--- | :--- | :--- |
| Unit tests + gates green (`RELEASE.md` §2.2) | ☑ 2027-01-01 | `BUILD SUCCESSFUL in 5m 40s`; app 30 / feature-social 9 / core-srs 8 / core-dsp 6 tests, 0 failures/errors; Python gates green (`RELEASE.md` §2.1) |
| Signed rc8 AAB built (`JADEPASS`, not debug) | ☑ 2027-01-01 | `53,615,170` B, SHA-256 `7961caae…54b0`, signed `JADEPASS` (`RELEASE.md` §2.3) |
| `tools/verify_release_aab.py` → `RESULT: PASS` | ☑ 2027-01-01 | `RESULT: PASS`, 7 passed / 0 failed (`RELEASE.md` §2.1) |
| AAB manifest shows `versionCode=8` / `versionName=1.0.0-rc8` (bundletool/aapt2 or Play Console review) | ☐ pending | tool + output |
| Privacy policy URL live and showing `1.0.0-rc8` (`https://bamboogardenca-svg.github.io/jadepass/privacy-policy.html`) | ☐ pending | checked date |
| Release notes updated from `docs/PLAY_STORE_LISTING.md` §2 (rc8) | ☐ pending | Play Console release name |
| **Uploaded to Internal Testing** | ☐ pending | upload date/time, Play Console release status |
| Internal Testing smoke install on a device (fresh install, airplane mode) | ☐ pending | device/API, result |
| Commit + push `origin/main` (user go-ahead) | ☐ pending | commit hash |

## 4. Owner Task B4.2 — Closed Testing Clock → Production Rollout

| Step | Requirement | Status | Date / notes |
| :--- | :--- | :--- | :--- |
| Upload rc8 (or later rc9 candidate) to **Closed Testing** | — | ☐ pending | `__________` |
| 12+ testers opted in | ≥ 12 | ☐ pending | 12th opt-in date: `__________` |
| 14 continuous days with ≥ 12 opted in | 14 days | ☐ pending | Day 14 completed: `__________` |
| Apply/prepare Production access review | Console | ☐ pending | applied: `__________` |
| Production access granted | Console | ☐ pending | granted: `__________` |
| Physical-device QA matrix passed (Wave B B3.1: 3 locales airplane mode, TalkBack, 360dp + 1.5× font, API 26–36) | P0/P1 resolved / waivers logged | ☐ pending | report path: `__________` |
| Store assets refreshed from rc8 (8 screenshots, `docs/play_store/`) | — | ☐ pending | capture date/build/device: `__________` |
| Play declarations re-checked (Data Safety zero collection, content rating 13+, ads No, AI declaration) | — | ☐ pending | date: `__________` |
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

- If a P0 issue appears during Closed Testing or staged rollout: halt rollout in Play Console, fix on a branch, rebuild the next candidate (`rc9` if the rc8 AAB is already published — `versionCode` must increase for every upload), re-run `docs/qa/rc8/RELEASE.md` gates (retitled for the candidate), and log the incident + dates here.
- Any post-rc8 runtime code change makes rc8 stale → new candidate per Wave B `B1.0`.
