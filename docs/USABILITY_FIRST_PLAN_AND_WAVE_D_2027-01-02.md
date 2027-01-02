# JadePass (`玉通`) — Usability-First Remaining Work & Wave D Plan (2027-01-02)

> **Status:** Plan + execution status — Wave C2 (U1–U3) implemented in the uncommitted working tree as **`1.0.0-rc12` local candidate** (not uploaded, not committed, not pushed, CI not run). Execution log in §10 below; release record `docs/qa/rc12/RELEASE.md`.
> **Current release:** **`1.0.0-rc11` (`versionCode 11`) remains the LIVE Play Closed Testing release** (`Available to selected testers · Released on Jan 2 12:23 AM`, 178 countries/regions); rc10 superseded. Store listing full description + 8 refreshed screenshots are in review. **`1.0.0-rc12` (`versionCode 12`) is a LOCAL CANDIDATE only** (owner review pending). `docs/qa/rc11/RELEASE.md`, `docs/qa/rc12/RELEASE.md`.
> **Owner direction:** Do **not** rush Production. Make JadePass practical, usable, and effective for learners first. Continue iterating through rc12+ while Closed Testing/recruitment continues.
> **Hard invariants until explicitly changed by owner:** audio truth `286` `.ogg` / `312` clip IDs / `3,528,372` B; Room `user_data.db` schema v1; global `Aa` semantics; offline/first-class, no accounts, zero runtime/network permissions, no analytics; `words.hk`, `espeak-ng`, `edge-tts`, seed-tts free tier and self-hosted `fishaudio/s2-pro` quarantined; no secrets/keystores/WAVs/`_staging/` in commits.

---

## 1. Snapshot — what is done vs. what really remains

### Already shipped by rc11 / current Closed Testing build
- **Core product/content:** 5 city lines / 25 episodes, 11 Pocket Cinema stories, 26 X-Ray characters, 39 review cards (`78/78` sides), `28/28` share cards offline, `151,023`-entry offline FTS5 dictionary.
- **UI polish (rc11):** P1-1..P1-6, XL-TD, XL-XR, C1.2 ≥48dp targets + wrapping strips, C1.1 theme-matched startup, C2.1 async audio catalog/playback, C2.3/no-op, C4.1 cleanup.
- **Audio/content:** 286/286 files accepted (275 prior + 11 owner-accepted retakes 2027-01-01; 8 Good-with-note accepted as-is); provenance all 286 `native_ear_reviewed_ok`.
- **Release/store:** 96 JVM tests PASS, connected instrumentation 13/13 PASS on API 30, AAB verify 9/9; rc11 published on Closed Testing; store listing update submitted for review.

### Remaining UI/content work from the wave plan
1. **C3.1 — per-syllable tone rendering for Lines 2–5** (the only substantive pre-Production UI/content engineering item still open).
2. **Script-profile (`Aa`) consistency backlog** — some labels still hard-coded Traditional (Home route-station labels, Pocket Cinema titles, Share Card Cantonese row).
3. **Accessibility/TalkBack semantic backlog** — `Role.Tab`/selected on strips/chips, Share card progress description, small micro-copy/cleanup items.
4. **Runtime/QA validation gaps** — C1.3 widget + backup picker UI, C1.1 frame-exact/API31+, C2.1 StrictMode capture, physical-device/TalkBack/Bluetooth/API 26–36/TTS-fallback matrix.
5. **Wave D** — full post-1.0 content & platform expansion (D1–D4).

### Explicitly not launch blockers
- P2 strip clipping and ≥48dp targets were addressed in rc11 C1.2; re-verify in QA rather than reopen as new scope.
- Store listing review is a Play Console approval wait, not code work; verify the live listing once approved.

---

## 2. Guiding principles for this plan

1. **Usability before reach.** Finish the things a learner feels every session (tone colors across all lines, script consistency, TalkBack/accessibility, widget/backup reliability) before social backends or platform rewrites.
2. **Stable baseline, small releases.** Keep rc11 as the known-good Closed Testing baseline. Ship usability work as **rc12** after gates/review/QA; do not mix large Wave D content/platform work into rc12.
3. **No silent content/audio drift.** Text-only content polish can land without audio changes; any new audio/retakes/cards require owner approval, native-ear listening, manifest/provenance updates, count updates, and gate/store-copy updates.
4. **Offline-first & privacy remain product identity.** Social sync is opt-in only behind `:feature:social`; the app must remain fully usable offline with no account and no required backend.
5. **Each wave has explicit exit criteria.** No "done" claim without tests, evidence, emulator/device verification, doc truth sync, and expert review for UI/content work.
6. **License gate before new data/audio/fonts.** Unihan/IDS/stroke data, HSK/Cifu, regional fonts, sound loops, SenseVoice, etc. require recorded license verification before bundling.

---

## 3. Phase 0 — Close out rc11 & complete validation (no new feature code)

**Goal:** Confirm the published rc11 baseline is clean and capture missing QA evidence before changing any code.

| ID | Task | Files / systems | Acceptance / evidence | Est. |
| :--- | :--- | :--- | :--- | :--- |
| **V0.1** | Confirm store listing review result; verify live Play listing shows updated description + 8 rc11 screenshots | Play Console | Observe Main store listing live copy/screenshots after review; if rejected, fix copy/asset and resubmit | 0.5 day |
| **V0.2** | C1.3 runtime validation: Word of the Day widget on launcher (dark + Paper Tea), preview layout, theme refresh; backup export/import error picker/toast copy | Emulator/device + `WordOfTheDayWidget.kt`, `JadePassViewModel.kt` | Screenshots/uiautomator evidence for widget/light-dark and friendly backup error toast; no raw exception text | 0.5–1 day |
| **V0.3** | C1.1 frame-exact/API31+ check + C2.1 StrictMode capture (optional evidence) | Emulator API 30 / API 31+ if available | Record actual rendered splash frames and API31 starting-window behavior; StrictMode log/audit if run. Record "not run" if unavailable | 0.5–1 day |
| **V0.4** | Physical-device QA matrix: install/update rc11 from Closed Testing, airplane-mode audio, TalkBack, Bluetooth, API 26–36 devices, TTS fallback, large-font 360dp | Physical phones + `docs/qa/DEVICE_QA_2027-01.md` | Completed device matrix rows; P0/P1 bugs logged with device/API/steps; any fix goes to a dedicated rc12 ticket | owner/device time |
| **V0.5** | Tester feedback triage buffer from Closed Testing | Play Console/testers | Triage real tester reports into rc12 P0/P1/P2; P0/P1 fixes prioritized before Wave D | ongoing |

**Exit:** rc11 remains stable; missing validation is documented with evidence or explicit "not exercised"; tester feedback list triaged.

---

## 4. Wave C2 — Usability & Coherence Polish (recommended next build: rc12)

**Goal:** Make the app feel consistent, legible, accessible, and trustworthy across all five lines and all three script/theme/font settings before adding post-launch breadth.

**Release framing:** one `rc12` build (`versionCode 12`, `1.0.0-rc12`) containing U1–U3/U4 code fixes, or separate rc12/rc13 if scope grows. No audio/content/room changes. Full deterministic gates + connected tests + emulator QA + independent expert review; upload to Closed Testing only after owner review.

### U1 — C3.1: Per-syllable tone rendering for Lines 2–5 (P1, recommended to do now)
**Why:** Tone colors and FSRS fade are a signature learner aid; today Lines 2–5 still use flat single-MID `simpleLine` rendering while Line 1 uses per-syllable display. Consistency across all city lines is directly user-effective.

**Scope**
- Replace flat `simpleLine()` usage on Lines 2–5 with per-syllable rendering equivalent to Line 1 (`RubySentenceFlow`/`RubySyllable` path):
  - parse Jyutping tone digits (`1–6`, changed tone `*2`, neutral/low punctuation, multi-syllable readings, punctuation, spaces);
  - parse Pinyin tone marks/digits for Mandarin lines;
  - preserve exact visible text, readings, glosses, TTS/clip source text, and line/city semantics;
  - support all three tone display modes (`Off`, `Colored`, `Colorblind safe` with contour shapes), global `Aa` modes, and FSRS fade in Review.
- Add pure helper/parser unit tests covering: neutral tone, changed tone `*2`, punctuation, multi-character words, Latin/loan words, ambiguous readings, simplified/traditional variants, empty/missing readings.
- Add content regression tests asserting all Lines 2–5 tone metadata parses without fallback to flat tone on normal text.

**Files (primary):** `Line2Content.kt`, `Line3Content.kt`, `Line4Content.kt`, `Line5Content.kt`, shared `simpleLine`/`RubySentenceFlow` helper, associated content tests.

**Acceptance / verification**
- Lines 2–5 tone colors, colorblind shapes, and FSRS fade match Line 1 behavior; no line silently falls back to single-MID except genuinely unparseable punctuation.
- No change to audio text/manifest, clip IDs, counts, Room schema, or `Aa` labels.
- Content lint/sync, `verify_kotlin_sync.py --strict-assets`, JVM tests, connected instrumentation pass.
- Emulator evidence at 411dp/1.0 and 360dp/1.5/XL for Lines 2–5 (including Review) showing tone colors and no clipping.
- Independent expert UI/content review PASS.
**Estimate:** M — ~3–5 eng-days + QA.

### U2 — Global `Aa` script consistency across remaining hard-coded labels (P1)
**Why:** If the user chooses `Mainland Simp` or `Taiwan Trad`, every Chinese label they see should honor it. Mixed scripts look broken and reduce trust, especially for Mandarin/Simplified learners.

**Scope**
- Audit and route through `ScriptProfile` / display resolution:
  - Home episode/route-station labels and right-hand station labels (`RailHomeScreen`, `RailStation.zhLabel`, episode `zhLabel`);
  - Pocket Cinema story titles (`PocketStory.titleZh`);
  - Share Card Cantonese row (`BridgeSharePayload.cantoText`) — recommend glyph script follows global `Aa` while **regional vocabulary stays intact** (e.g., HK `地鐵` vs TW `捷運` wording must not be normalized away); record decision in docs;
  - any remaining hard-coded Chinese labels found by repo-wide grep (`zhLabel`, `titleZh`, `cantoText`, literal Traditional strings in UI).
- Keep `Aa` toggle behavior identical (same labels/modes/tests); update mapping helpers/tests for HK Trad / TW Trad / CN Simp.
- Do not change audio text/manifest, dictionary data, or regional vocabulary.

**Acceptance**
- Toggling `Aa` updates Home labels, Pocket titles, Share Cantonese row and any other display fields immediately; no mixed Traditional/Simplified in one phrase.
- Regional terms remain correct for each city; test cases cover `地鐵/地铁`, `捷運`, `薯仔/土豆`, etc.
- Content/UI tests + emulator screenshots for all 3 script profiles; expert review PASS.
**Estimate:** M — ~2–4 eng-days.

### U3 — Accessibility, TalkBack semantics & micro-cleanup (P1/P2)
**Scope**
- Add `Role.Tab` + `selected` semantics to: Metro Line Strip, Lesson Chat Switchboard, Review/Share/Pocket Cinema filter chips, Tone Duel tone tabs, `Aa` segmented options if applicable.
- Add `contentDescription`/stateDescription to Share card capsule progress, play/pause indicators, and non-text visual indicators (audit all interactive icons).
- Verify minimum 48dp targets remain after semantics changes; no clipped strips at 360dp/1.5×.
- Cleanup backlog items that are still open after audit:
  - zero-pad "Complete Ep. 07" lock label and guard `toIntOrNull()`;
  - strip `"TW: " / "CN: " / "HK: " / "Mandarin: "` prefixes and parenthetical English from TTS fallback text in Review/Share paths;
  - ensure stable `clipId` playback guard is used (verify; no page-index regression);
  - Lesson Chat outgoing bubble consistency on mid-chat lens switch;
  - remove unused `stamps` param/imports in `SettingsAttributionSheet.kt` if still unused;
  - review existing design-backlog P2 notes from `DESIGN_AND_CONTENT_BACKLOG.md` and either fix or explicitly mark waived.
- TalkBack walkthrough on emulator (and physical if available): Home, Read, Search, Review, Share, Lesson Chat, Aa sheet, Sound Lab, Tone Duel, Pass sheet/About/Backup.

**Acceptance:** TalkBack focus order/labels/selected states correct; no clipped/overlapping controls; zero unused-import warnings in touched files; tests/CD pass; evidence in `docs/qa/rc12/evidence/`.
**Estimate:** M — ~2–3 eng-days + TalkBack QA.

### U4 — Runtime UX checks from Phase 0 + closed-testing feedback fixes (P1/P2)
- Fold in P0/P1 fixes from tester feedback and V0.2/V0.3 validation (only code fixes that are practical/usability-critical; no feature creep).
- Verify Review empty-deck/onboarding empty states, Companion radar labels, Mandarin Sound Lab options, Speed 0.75×/1.0×/1.25× cycle, Tone Duel/X-Ray/Lesson XL scaling where not already covered.
- Ensure all fixes have emulator evidence and update QA docs.

### Wave C2 exit criteria
- rc12 signed AAB/APK built; `verify_release_aab.py` PASS; 96+ JVM tests (plus new parser/script/TalkBack tests) PASS; connected instrumentation PASS; deterministic gates PASS.
- Emulator QA PASS for U1/U2/U3/U4 and regression on rc11 P1 screens; independent UI/content/engineering experts PASS.
- No audio/content/provenance/Room changes; release notes and docs truth-synced; upload rc12 to Closed Testing only after owner review.
- If you prefer not to implement C3.1 before Production, record an explicit written waiver and move it to Wave D; do not leave claims of per-syllable tone colors on Lines 2–5.

---

## 5. Wave D — Post-1.0 Content & Platform (detailed work plan)

**Recommended order (value/risk):** D4 foundation → D2.1 content quick wins → D2.2 X-Ray hybrid → D2.3 story/card expansion → D3 platform additions → D1 social last. Each subwave is independently releasable and can be paused if tester priorities shift.

### D4 — Delivery engineering foundation (do first; lowers future risk)
**Scope**
- **D4.1 CI/CD signing & PR gates:** move signing to `JADEPASS_*` GitHub Actions secrets (owner creates secrets; no secrets in repo); add `preflight_check.sh` to PR checks; ensure release checklist automation and artifact hash reporting.
- **D4.2 Toolchain refresh:** AGP `8.6.1` → `8.9+/8.10+`, Gradle wrapper `8.8` → `8.11.1+`, Kotlin/KSP compatibility, full R8/AGP release verification, `compileSdk 36` advisory closed.
- **D4.3 Release/monitoring decision:** offline-respecting monitoring only if privacy-compatible; default **no telemetry** to preserve zero-data promise; document if Play Vitals only.
- Note: **B5.1 keystore password rotation** remains an owner pre-Production task (not code); complete before Production access application.

**Acceptance:** signed release build works with env secrets; PR CI blocks unsigned/broken release paths; AGP upgrade regression suite + AAB verify pass; no privacy regression.
**Estimate:** S–M — ~2–4 eng-days + owner secret setup.

### D2.1 — Content quick wins (text-first; no new audio unless approved)
**Scope**
- Add missing DYK / curiosity micro-cards after auditing existing `DidYouKnowPill` content against backlog: `8/4` fortune vs skipped floors, `菠蘿油` food culture, `畀/給`, `AA 制`, `兒化音` etc. only where not already present.
- False-friend content for `房間 / 間房` — prefer adding as in-app DYK/lesson note first; if promoted to a share card with audio, route through D2.3 audio pipeline and count updates.
- Resolve `story_receipt_fortune` city placement (`line_gz` vs `TW` teaser) — choose and implement one city placement/labeling, update tests/content lint.
- Add explicit no-audio-change guarantee to content manifest checks; no TTS fallback claims changed.

**Acceptance:** content lint/pack checks pass; no stale `line_gz`/TW mismatch; visible in UX at appropriate unlock point; no audio/provenance/count changes.
**Estimate:** S — ~1–2 eng-days.

### D2.2 — X-Ray 2-tier hybrid (`char_xray.db`) + hero expansion
**Step 1 — License/data feasibility gate (must pass before build):**
- Verify commercial/redistribution licenses for Unicode Unihan, IDS decomposition data, and stroke-order data/graphics (e.g., Make Me a Hanzi vs shenzhen-strokes); record licenses, versions, checksums, and attribution obligations in `docs/provenance/`.
- Decide Tier 2 coverage target (3,500–9,000 characters) and size budget (`~1–2 MB` target), and whether stroke-order graphics ship bundled or generated from vector paths.
- Build deterministic offline `char_xray.db` **separate read-only database** (never attach to `user_data.db`; no `INTERNET` permission); include build script + manifest checksum + unit tests.

**Step 2 — Tier 1 curated hero families:**
- Add next 10 planned families (`票`, `白`, `口`, `皮`, `台`, `分`, `丁`, `同`, `司`, `走` false-friend spotlight) with honest `Real Etymology` vs `Memory Hook` badges and cultural notes.
- Content lint + cross-query validation; avoid pseudo-etymology overclaims.

**Step 3 — UI integration:**
- Add an **X-Ray** tab/entry in `WordGlossSheet` for any single character tapped in dictionary, lessons, Pocket Cinema and X-Ray; show component split, shared phonetic core cross-query into `dictionary.db` (Jyutping + Pinyin), stroke count, animated trace pad, and pinned Tier 1 card when available.
- Accessibility/semantics and 360dp/1.5× scaling; preserve global `Aa` script selection.

**Acceptance:** license evidence recorded; DB separate/read-only/offline; cross-query works for all tested chars; Tier 1 cards lint clean; UI QA + TalkBack; gates/verify pass; no change to Room v1/`user_data.db` or permissions.
**Estimate:** L — ~10–15 eng-days + license audit/content writing.

### D2.3 — Pocket Cinema / Bridge Card / audio content expansion
**Scope**
- Draft an original CC BY 4.0 story/card pack (e.g., 3–5 new Pocket Cinema stories across underrepresented cities, 4–6 new Tri-Bridge/false-friend cards) using existing episode/city style and curiosity-first rules.
- Text pass first: scripts/Jyutping/Pinyin/glosses/content lint; native-speaker review of language; story/card UI selection.
- Audio pass only after owner approval: synthesize new clips via approved pipeline (Pica/VoxCPM2), native-ear listening review, DSP spec, manifest/provenance updates, counts updated everywhere (`About`, store copy, README/docs), audio pack under size cap; update audio gates and `verify_kotlin_sync.py --strict-assets`.
- HSK 3.0 syllabus tagging and Cifu additions only after explicit license verification; otherwise skip.

**Acceptance:** new content optional/labeled; all new clips accepted by human listener; `check_audio_pack.py --strict`, sync, lint, drift, manifest match pass; store copy/counts updated; release bump.
**Estimate:** L — ~2–4 weeks depending audio/retakes; separate owner approval gate before generating audio.

### D3 — Platform / runtime enhancements (separate RFC per item)
Order by learner value and risk:
1. **D3.1 Regional fonts (`Noto Sans CJK` HK/TC/SC subset)** — exact regional glyph shapes while keeping app size budget; font license (OFL) and build size check; preview under `Aa`.
2. **D3.2 Stroke-order animation pack** — license audit of chosen dataset; integrate with X-Ray trace pad; fallback to current trace guide; size/performance check.
3. **D3.3 Ambient study soundscapes** — e.g., Rainy Cha Chaan Teng / Star Ferry Harbour / Taipei Rooftop Lo-Fi; original/owned/licensed loops only; separate mute/volume controls; disabled by default; audio mix with clips; size budget; no autoplay surprise.
4. **D3.4 `sherpa-onnx` SenseVoice optional shadowing pack** — only after license audit + arm64-v8a / 16 KB ELF CI check + model size/performance test; Play Asset Delivery/optional download; gracefully absent offline.
5. **D3.5 Play Asset Delivery (PAD) evaluation** — only if audio + regional packs outgrow comfortable base download; keep base offline day-1 experience; test install flow.
6. **D3.6 KMP iOS evaluation** — reuse `:core-srs`, `:core-dsp`, domain models; prototype only, no commitment; evaluate after Android 1.0 stability.

**Acceptance:** per-item RFC/decision, license/asset provenance, size/performance numbers, regression gates, UX mock/emulator evidence, and no privacy/offline regression.
**Estimate:** each S–L; do not bundle without separate decision.

### D1 — Social Wave 5b (last; optional post-1.0)
**Why last:** highest privacy/backend complexity; core app must stay fully offline/no-account. Only start after owner decision and privacy/threat review.

**Phases**
- **D1.1 Privacy & architecture RFC:** choose Cloudflare Workers + D1 vs Firebase Auth + Firestore; alias-only/anonymous identity; invite-code Friend Pods (5–15 learners); weekly pace cohorts (Casual/Steady/Intense), Monday reset, no toxic DMs; teen safety/data retention/export/delete; update `PRIVACY_POLICY`/Data Safety/Play declarations.
- **D1.2 Sync backend:** minimal API (join pod, sync aggregate pace/mastery, cheer reaction, leave/delete); rate limiting/abuse controls; offline queue; no personal messages; no ads/tracking.
- **D1.3 Client (`:feature:social`):** opt-in toggle (default off), clearly offline-safe; local-first progress remains source of truth; conflict strategy; hide rankings; error/empty states; no regression to core flow/permissions (note: adding network requires explicit manifest permission and privacy disclosure — keep separate flavor/decision).
- **D1.4 Rollout:** feature flag/Closed Testing cohort first; monitor crash/privacy feedback; docs/Data Safety update.
**Acceptance:** full privacy/threat review, security tests, offline unaffected, no personal data leaks, explicit owner approval before any production activation.
**Estimate:** XL — ~3–6 weeks.

---

## 6. Suggested execution sequence (review gates between phases)

1. **Now — V0.1–V0.5:** verify store listing post-review + complete rc11 runtime/physical QA gaps + triage tester feedback. No code changes unless P0/P1 bug.
2. **Next build — rc12 / Wave C2:** implement U1 (C3.1) + U2 (script consistency) + U3 (accessibility/cleanup) + U4 (runtime fixes); full gates + expert review + emulator QA; upload to Closed Testing after owner review.
3. **After rc12 stable — Wave D foundation (D4.1/D4.2):** CI signing/preflight automation + AGP/Gradle upgrade on isolated branch; verify R8/release.
4. **Wave D content quick wins (D2.1):** DYK/false-friend/cityTag text-only pack — small rc bump, no audio changes.
5. **Wave D X-Ray depth (D2.2):** license/data gate → `char_xray.db` + next 10 hero families + WordGloss X-Ray UI.
6. **Wave D story/card expansion (D2.3):** text pack first; owner-approved audio pack later with manifest/provenance/sign-off.
7. **Wave D platform (D3) + Social (D1):** each item separate RFC/decision; social last.
8. **Production gate (not rushed):** only after rc12 usability wave + physical/TalkBack/BT/API matrix + 12 opt-in testers × 14 continuous days + B5.1 keystore rotation + B5.1/Play declarations + final release review. Staged rollout 10% → 50% → 100%.

---

## 7. Verification & release rules for every wave

- **Code:** compile clean; no new warnings/overclaims; Room v1; global `Aa`; excluded-source rules; no secrets/keystores/WAVs/`_staging/`.
- **Tests/gates:** Python content/audio/lint/sync/pack-drift gates; JVM unit tests; connected instrumentation (`ANDROID_SERIAL=emulator-5556` or isolated capture AVD; never rely on shared `emulator-5554`); `tools/verify_release_aab.py` 9/9; AAB/APK hash record.
- **UI/content QA:** emulator at 411dp/1.0 + 360dp/1.5/XL; TalkBack/large font where applicable; visual/evidence files under `docs/qa/rcNN/evidence/`; independent expert review for UI/content/UX changes (per [[verify-with-agents-and-emulator]]).
- **Truth sync:** update `README`, `docs/qa/rcNN/RELEASE.md`, `docs/DEVELOPMENT_WAVE_PLAN_2027-01-01.md`/this plan, `docs/PLAY_STORE_LISTING.md`, handoff/compliance docs, test copy, and store assets/copy when counts/claims change; never claim unverified/not-run items.
- **Play changes:** mutate Play Console only with explicit user go-ahead; upload/publish only after owner review; record actual observed state and timestamps; keep share link out of repo.
- **Commits/pushes:** only when user asks.

---

## 8. Open decisions for owner (recommended defaults)

| Decision | Recommended default | Why |
| :--- | :--- | :--- |
| **C3.1 timing** | Do it now in **rc12/Wave C2** before Production | Not rushing Production; fixes cross-line learner consistency; no audio/content changes |
| **Share Card Cantonese row script** | Follow global `Aa` for glyph script only; preserve HK vocabulary | Consistency without rewriting regional language |
| **D2.2 X-Ray dataset** | Only proceed past license gate; else keep curated hero cards | Avoid licensing/compliance risk; keeps offline DB safe |
| **New story/card audio** | Text pack first; audio only with owner approval + human listening + provenance/count update | Protects 286/312 audio truth and native-ear quality |
| **D3 fonts/soundscapes/sherpa/PAD/KMP** | Separate RFC each; no bundle-everything release | Controls size, license, battery, regression risk |
| **D1 social timing** | Last, opt-in only, separate privacy/threat review; default off | Offline/no-account identity is core trust; social is not needed for a useful v1 |
| **Production rollout** | Wait until rc12 usability wave + physical matrix + 12×14-day Closed Testing complete | User preference not to rush; meets Play requirements cleanly |

---

## 9. Next action recommendation

Start **V0 validation/triage in parallel with rc12 planning**, then implement **rc12 Wave C2 (U1 + U2 + U3 + U4)** as the next code deliverable. This gives the largest practical usability gain while keeping rc11 as the stable Closed Testing build and leaving Wave D as a clear, staged post-1.0 expansion path.

---

## 10. Execution Status Log — 2027-01-02 (rc12 local candidate)

> **Original task definitions in §3–§5 are unchanged.** This log records execution of Wave C2 against them. Authoritative release record: **`docs/qa/rc12/RELEASE.md`**; emulator QA: **`docs/qa/rc12/EMULATOR_QA_2027-01-02.md`**; evidence: `docs/qa/rc12/evidence/`.
> **Candidate control:** **`1.0.0-rc12` (`versionCode = 12`) is a LOCAL CANDIDATE only** — all changes are uncommitted in the working tree on `main`; NOT committed, NOT pushed, GitHub Actions CI has NOT run, and it is NOT uploaded to Play. **`1.0.0-rc11` (`versionCode = 11`) remains the LIVE Play Closed Testing release** (published 2027-01-02, released Jan 2 12:23 AM; store listing update in review). Rebuilt rc12 artifacts: AAB `53,709,067` B SHA-256 `39904366d0ed702927d5823f5445da0c8b526435b83543efd58ffe0a2da12a1d`; APK `54,899,145` B SHA-256 `283588fe36ef80c629ebbbaf8e85fb2387fc59cb2146a09c397e0ee325adba15`; `python tools/verify_release_aab.py` 9/9 PASS (12 / 1.0.0-rc12; merged manifest only self-permission; 286 `.ogg` / 3,528,372 B; `JADEPASS` signer). Baseline `a9c83c0`.

| Task | rc12 status (2027-01-02) | Evidence / notes |
| :--- | :--- | :--- |
| **U1 — C3.1 per-syllable tone rendering Lines 2–5** | **IMPLEMENTED + VERIFIED** | `ToneLineParser.kt` (Jyutping digits, `*2`, neutral, punctuation; Pinyin marks/digits); Lines 2–5 now render per syllable instead of flat single-MID `simpleLine`; `FlowRow` word-group wrapping in `RubySentenceFlow.kt`; tests `ToneLineParserTest.kt`, `Line2To5ToneRenderingRegressionTest.kt`. Emulator QA PASS at 411dp/1.0 and 360dp/1.5/XL (Line 4 `ep_16` target phrase wraps 5+5 cleanly). Evidence `rc12b_u1_line2/3/4/5_*`, `46d_line4_chat_360dp_fs15_xl_target_fixed.*`. |
| **U2 — global `Aa` script consistency** | **IMPLEMENTED + VERIFIED** | Home route/station labels, Pocket Cinema titles and Share Card Cantonese row resolve through `ScriptProfile`; regional vocabulary preserved; `ScriptProfileDisplayTest.kt` + `ui/` tests. Emulator QA PASS for HK/TW/CN with regional wording intact. Evidence `rc12b_aa_script_*`, `rc12b_home_*_cn*`, prior `14b`, `17`, `19c`, `20`, `22`, `24`, `26`–`35c`. |
| **U3 — accessibility, TalkBack semantics & micro-cleanup** | **IMPLEMENTED + VERIFIED (XML caveat; TalkBack not run)** | Selected/tab semantics on strips/chips/switchboard, Share Card progress description (`Share card 1 of 28` / `1 of 6`), zero-padded locked-episode copy (`Complete Ep. 17 first to unlock Ep. 18`), touched-screen cleanup; new connected `U3AccessibilitySemanticsTest.kt` (8 tests). Emulator QA PASS on `selected="true"`, `ProgressBar` content-desc, `checkable/checked=true`; **caveat:** uiautomator XML does not expose Compose `Role.Tab`/`progressBarRangeInfo`; TalkBack walkthrough remains unverified. Evidence `connected_api30_rc12_full_rerun.xml`, `rc12b_home_locked_tap*`, `rc12b_share_card*`, `rc12b_aa_extra_large_selected*`. |
| **U4 / Phase 0 — runtime UX validation** | **PARTIAL / exercised where reachable; feedback triage ongoing/owner-dependent** | Runtime checks exercised on isolated API 30 `emulator-5556`: locked-episode copy/toast, friendly backup error toast, Aa/XL/script checks, widget provider registration + picker listing. **Not closed:** Closed Testing tester-feedback triage (V0.5) — no real tester feedback batch beyond existing evidence was available; widget placement/theme render on launcher, physical-device QA, TalkBack, Bluetooth, API 26–36 matrix, TTS fallback path, colorblind-safe runtime screenshots, StrictMode/logcat sweep remain not run. |
| **Deterministic gates** | **ALL PASS** | `check_audio_pack.py --strict` (312/312, 3445.7 KB / 4096 KB cap, 0 orphans, 0 hash mismatches, manifest synced); `verify_kotlin_sync.py --strict-assets` (307 explicit, 312/312 manifest IDs, 286 entries; 24 episodes / 32 story paragraphs / 78 review sides / 28 share cards / 16 SoundDrillOptions); `lint_content_factory.py` (11 packs, 286 clips, 0/0); `check_pack_drift.py` (clean, 11 active packs, 286 entries, 0 drift); `check_content_manifest_sync.py` **OK with one pre-existing WARN** (`Line4Content.kt ep_20 mando turn1` Kotlin 拍支影片 vs audio 拍個影片 — pre-existing, not introduced by rc12); `test_preflight_check.sh` 9/9 PASS; `verify_release_aab.py` 9/9 PASS. |
| **Gradle / tests** | **PASS** | `:core-srs:test :core-dsp:test :feature-social:test :app:testDebugUnitTest :app:bundleRelease :app:assembleRelease` PASS; connected instrumentation **21/21 PASS** on isolated API 30 `emulator-5556` (`tests=21 failures=0 errors=0 skipped=0`, `connected_api30_rc12_full_rerun.xml/.log`; stale rc11 XML not used). |
| **Emulator QA** | **PASS** | `docs/qa/rc12/EMULATOR_QA_2027-01-02.md` — U1/U2/U3 PASS, backup friendly error and artifact identity PASS, widget provider/picker PASS (placement/render not exercised), connected 21/21 PASS. Minor non-blocking notes: wrapped-group trailing punctuation placement, pre-existing Pocket Cinema reader title ellipsis at XL, XL filter strip scroll, semantics XML caveat, widget launcher rendering not exercised. |
| **V0.1–V0.4 / remaining validation** | **NOT RUN / pending owner** | V0.1 store listing review result not yet confirmed; V0.2 widget launcher placement/theme + backup UI re-capture not exercised (prior rc12 backup evidence retained); V0.3 C1.1 frame-exact/API31+ and C2.1 StrictMode capture not run; V0.4 physical-device/TalkBack/BT/API 26–36/TTS fallback pending. |
| **Wave D** | **NOT STARTED per plan sequence** | D1–D4 remain pending post-rc12; no Wave D code or content started. |
| **Release / Play / Git** | **LOCAL CANDIDATE ONLY** | Not committed, not pushed, CI not run, not uploaded to Play; store assets untouched. **rc11 remains the LIVE Closed Testing release.** Next step: owner review → commit/push/upload rc12. |

**Key rc12 docs/evidence:** `docs/qa/rc12/RELEASE.md`, `docs/qa/rc12/EMULATOR_QA_2027-01-02.md`, `docs/qa/rc12/evidence/connected_api30_rc12_full_rerun.xml`, `docs/qa/rc12/evidence/connected_api30_rc12_full_rerun.log`, `docs/qa/rc12/evidence/46d_line4_chat_360dp_fs15_xl_target_fixed.png/.xml`, `docs/qa/rc12/evidence/rc12b_u1_line2_ep06_chat_411dp_fs10.png/.xml` (+ line3/4/5 sets).
