# JadePass — Development Wave Plan Review (`2027-01-01`)

> **Subject:** `docs/DEVELOPMENT_WAVE_PLAN_2027-01-01.md` (first draft)
> **Reviewers:** 3 independent read-only expert agents (Android release engineer; product/release/QA lead; verification/traceability auditor) + main-agent verification of flagged claims.
> **Outcome:** all three returned “ready/approve **with required changes**” (no approve-as-is). Required changes were incorporated into the final plan; this file records verdicts and dispositions.

## 1. Verdicts

| Reviewer | Verdict | Main finding |
| :--- | :--- | :--- |
| Engineering feasibility | **Ready with fixes** | File/line/count claims mostly correct, but parallel lanes contradicted each other; two data tasks would break regeneration/gates if applied literally; two B-wave tasks were infeasible as written (missing clip IDs; no Android test deps/CI emulator); BuildConfig/Compose-link details missing; malformed gradle command. |
| Product / release / QA | **Approve with required changes** | Wave order right; but release-signing hard gate must precede rc8 build; Closed Testing recruitment must start immediately (not after store assets); production-build/version control undefined; thresholds/units/copy need exact fix; retake final-file sign-off + committed evidence missing; several truth-sync/Play/About acceptance gaps; scope contradictions (C tasks after rc8 AAB). |
| Traceability / coverage | **Complete in structure, material gaps** | Plan mirrors report order, but one stale-doc item (`DESIGN_DETAIL_V2`), several weak coverages (P1-08 icon, P1-07 SQL test, `ZH_NATIVE` counts/dates, `PICA README`, `DEEPSEEK:16`, `PLAY_STORE:31`, `_staging` refs beyond retake, `rev_mgoi_cmn`/`yyds` handling), and ambiguous sync/step wording; confirmed numeric corrections (6 lang files → zh-TW; 26 null speaker_ids; 3 missing qa_status; pica 140+1). |

## 2. Required Changes → Disposition in Final Plan

| # | Required change (source) | Disposition |
| :--- | :--- | :--- |
| 1 | Move release-signing hard gate before rc8 build; verify signer cert/alias not debug; verify AAB assets/hashes (release QA; engineering) | **A3.3** now includes `preflight --release` all-4-values/storeFile validation, Gradle guard against debug fallback, signer alias `JADEPASS` check, `unzip -l` 286 ogg/3,528,372 B, SHA-256 inside AAB vs provenance. B2.1 keeps CI/preflight test follow-through. |
| 2 | Start Closed Testing recruitment day 0; A3.4 = Internal Testing only; B4.2 owns 14-day clock + Production access (release QA) | Added **A0.1** (recruit 12+ testers immediately, track opt-in date/daily count); A3.4 → Internal only; B4.2 owns Closed Testing 14 continuous days from 12th opt-in + staged rollout. |
| 3 | Define production build/version; avoid rc8 becoming stale after B/C code changes (release QA; engineering) | **A2.9** thresholds moved into Wave A; **B1.0** production-candidate control (rc9 rebuild if any runtime code changes post-rc8); C scope limited to low-risk with explicit waiver/release-candidate rule. |
| 4 | Thresholds semantics/copy/tests exact (release QA; engineering) | **A2.9** now: Stage 3 hint “25 review-card **sides**”; Stage 4 `stableCards>=50 && bridgeCards>=20`; Stage 5 `stableCards>=70 && bridgeCards>=30 && completedStories>=10`; boundary tests 49/50,19/20,29/30,69/70,9/10, maxima 78/39/11; update existing fixtures/assert (`MasteryIncentivesTest.kt:27-37,77-84`). |
| 5 | Retake final-file QA matrix + committed evidence + narrow claim (release QA; engineering) | Added **A3.3a**: 11-file/13-clip-ID matrix, consumers, expected text/speaker, SHA-256/duration, owner audition; verify 28/28 share cards + 78/78 review sides resolve/render; evidence committed under `docs/qa/rc8/`; audio freeze after sign-off. |
| 6 | A1.1 complete strings/pinyin/speaker IDs + durable check (engineering) | **A1.1** now includes ep09 full line/reading/gloss removal; ep20 only TW bridge :252/:277 (Canto :244 `跨城玩` deliberately matches yue audio — keep); ep22 :93,:108-109,:116; ep18 :126 **and** :170 Mando speaker IDs; `cin4*2` at :138-139,:146; `wó kǎolǜ`; new `check_content_manifest_sync.py` gate. |
| 7 | A1.2 pack drift approach safe for regeneration/gates/yyds/rev_mgoi (engineering; traceability) | **A1.2** now: mandatory `check_pack_drift.py` (Hanzi-normalized, explicit exceptions), `polish_rc5` precedence, archive only superseded duplicate entries (keep unique IDs for non-recursive pack sync), `_sync_note` key, `yyds` via documented allowlist/smoke note (response: keep manifest text), keep `rev_mgoi_cmn` in manifest (alias note only). |
| 8 | A1.3 manifest/provenance/doc details & sanitized scripts (engineering; traceability) | **A1.3**: exact 6-file zh-TW fix (provenance/pack/retake `nm_1`/qc note), corrected buckets **153/129/30 IDs; 141/120/25 files**, ZH_NATIVE:3/7/18 + COMPLIANCE + PICA README wording; 26 null speaker_id breakdown (legacy_v1_1 placeholder note); 3 legacy qa_status backfill; `rev_wan_yue` exact; `_staging` evidence copied/sanitized into repo (`dsp`/`audit`/qc + pica merge evidence), `_staging/` gitignored; QA-schema caveat. |
| 9 | A1.4 clip-count design + canonical wording (engineering; traceability) | **A1.4** now adds `AudioClipCatalog.clipIdCount`/`AudioPlayer.clipIdCount`/`JadePassUiState.totalClipIdCount`; Pass sheet/Tone Duel show **“286 audio files · 312 clip IDs”**; remove `clipCount=312` default; COMPLIANCE:16/62 + historical note; all docs/decisions use same canonical wording. |
| 10 | A1.5 missing stale docs/lines (engineering; traceability) | **A1.5** expanded: `docs/PRIVACY_POLICY.md` + `docs/privacy-policy.html:62,70,74`, `DESIGN_DETAIL_V2:3,14-23,175-182`, `ROADMAP:18,22`, `ZH_NATIVE:3,7,18`, `PICA README:12-13`, `DEEPSEEK:16`, `PLAY_STORE:31`, `PICA_FULL_AUDIT:5,96,137-141`, retake README/COMPLIANCE/ZH_NATIVE `_staging` refs, `build_store_assets.py:238` 16→26, UI_REVIEW:93 annotation (not delete; Stage 4/5 open until A2.9) & :95 pending until A2.8/A3.5, final rc8 count lines deferred to **A1.5b** after A3.2. |
| 11 | A2.3 helper/icon; A2.4 all 16 options; A2.5 10 X-Ray items; A2.6 line numbers (engineering; traceability) | **A2.3** `displayReadings(entry)` helper + unit test + actionable/removed speaker icon; **A2.4** enumerates all 16 options incl. 4 Mando drills at `SeedContent.kt:668-705`; **A2.5** lists `Line2Content:352-357`, `Line5Content:320-323`, `SeedContent:46,94,781`, DYK Line2/3, `AudioPlayer:48`; **A2.6** line refs corrected (`CompanionPassScreen:380-386,400`; Home icon `MainActivity:529`; `Line2Content:343,347`). |
| 12 | A2.7 explicit policy + commands + Share 433/exporter (engineering; traceability) | **A2.7** now states explicit policy choice, includes ShareCardScreen:294 **and :433**, RubySentenceFlow:219; exact `adb shell wm size 1080x1920; wm density 480; settings put system font_scale 1.5` + reset commands; verify exported Share PNG after font change. |
| 13 | A3.1/A3.2 ordering, BuildConfig/links, remove default (engineering; release QA) | **A3.2** version bump moved before **A3.1**; A3.1 specifies `buildConfig = true` + `BuildConfig` or `PackageManager`, LinkAnnotation opt-in note, `LocalUriHandler` in `runCatching` + plain-text fallback; removes `clipCount=312` default; owner approves About copy/credits/LICENSE first (decision #8). |
| 14 | B2.2 achievable coverage requires missing content IDs; B2.3 split tests; B3.1/4.1 measurable (engineering; release QA) | **B2.2** adds explicit clip IDs to `StoryContent.kt` paragraphs, `SoundDrillOption.clipId`, `SoundLabScreen` wiring, Line-1 episode turn IDs, resolver test, `rev_mgoi_cmn` alias rule, exact `ContentRegistryTest`; **B2.3a** pure-JVM (+coroutines-test/Robolectric), **B2.3b** Android instrumentation/Compose (run on device/emulator, not CI); **B3.1** P0=0, P1 fixed/written waiver, devices/API/build hash/cases; **B4.1** screenshot capture method + Play declaration acceptance. |
| 15 | Scope contradictions (C3.2/C2.2/C3.1) & stale-doc/discovery (release QA; traceability) | **C3.2 optional content → Wave D2.1**; **AGP upgrade → Wave D4** (with Gradle wrapper 8.11.1+ + Kotlin/KSP check); **C3.1** effort **M** (parser/tests) with waiver option; `.gitignore _staging/` added; `_staging` refs addressed; `REVIEW` doc created (this file); batches replaced with single-owner batches (§9) to eliminate file conflicts; emulator/tests assigned to main agent only. |

## 3. Review-Flagged Risks Retained in Plan

- Final owner sign-off on 11 **merged** files + 8 Good-with-note clips (decision #5; A3.3a).
- Closed Testing start date = 12th tester opt-in; daily tracking + Production access review buffer (A0.1/B4.2).
- Any post-rc8 code change → rc9 production candidate rebuild (B1.0); otherwise rc8 is Production candidate.
- About copy/credits + root LICENSE need owner approval before A3.1 (decision #8).
- Audio/content freeze after final build; no new TTS/content before Production unless owner overrides.

## 4. Residual Reviewer Notes Accepted Without Further Change

- `128/129` Pica provenance entries lack listener/date/source fields; archived feedback backs them; caveat added (A1.5/COMPLIANCE) and standardization deferred to C2.3 with explicit owner-provided schema (not blocking).
- `story_receipt_fortune` city ambiguity and backlog DYK/false-friend topics are non-regressions → Wave D2.1.
- Optional 8 Good-with-note retakes rejected for v1.0 (decision #5 default: accept as-is); revisit post-launch only on owner reversal.

*No source files were modified during the plan review; only docs added/changed.*
