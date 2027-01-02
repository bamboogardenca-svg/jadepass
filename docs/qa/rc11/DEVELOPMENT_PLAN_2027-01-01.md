# JadePass (`玉通`) — rc11 Pre-Clock Polish Development Plan (2027-01-01)

> **Status:** `PLAN ONLY` at authoring — no application source edited by the planning agent. **Execution completed 2027-01-01 and release submitted 2027-01-01 — see §11.** Final release `1.0.0-rc11` (`versionCode 11`) is committed as `8a9dfe6` on `origin/main` (GitHub Actions CI run `53249614320` success), **published on Play Closed Testing 2027-01-02** (`Released on Jan 2 12:23 AM`, available to selected testers; rc10 superseded), and uploaded to Internal app sharing 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; share link not stored in repo); Play Console Main store listing full description + 8 refreshed phone screenshots submitted for review 2027-01-02 (`2 changes sent for review`; `Changes in review`). This document is the single implementation-ready plan for **`1.0.0-rc11` (`versionCode 11`)**. Historical rc10 material stays intact (`docs/qa/rc10/`, `docs/qa/DEVICE_QA_2027-01.md` rc10 note, `docs/PLAY_STORE_LISTING.md` rc10 section).
> **Authority:** owner-approved rc11 pre-clock polish window (P1 layout items + low-risk Wave C items) before the Closed Testing 12-tester × 14-day clock starts. Baseline `HEAD = 5fb6827` (working tree clean at planning time, `git rev-parse --short HEAD` → `5fb6827`; `git status --short` → empty).
> **Hard invariants (never change):** audio/content/provenance counts **286 audio files / 312 clip IDs / 3,528,372 B**; Room schema **v1**; global `Aa` semantics (same modes, same labels, same hidden-confirmation behavior); excluded-source rules (`words.hk`, `espeak-ng`, `edge-tts` never bundled); no Play Console mutation, no git commit/push by impl agents, no keystore/secret output.

---

## 1. Objective & Baseline

| Field | Value | Source |
| :--- | :--- | :--- |
| Baseline commit | `5fb6827` | `git log --oneline -1` / `git rev-parse --short HEAD` |
| Live release | **rc10** (`versionCode 10`, `1.0.0-rc10`) — published Closed Testing 2027-01-01 4:06 PM, Internal app sharing 4:17 PM | `docs/qa/rc10/RELEASE.md:3` |
| Pre-clock state | Testers still being recruited; 14-day clock NOT started | task brief; `docs/qa/rc10/RELEASE.md:65` |
| Known QA baseline | Emulator subset P0 = 0, minor XL layout notes; rc10 follow-up closed pending emulator rows | `docs/qa/DEVICE_QA_2027-01.md:98-108`; `docs/qa/rc10/EMULATOR_QA_2027-01-01.md:27-28,30-35` |
| Why rc11 | Fix P1-1…P1-6 layout defects + minor XL notes (Tone Duel, X-Ray) + low-risk Wave C subset before the clock starts | task brief; `docs/DEVELOPMENT_WAVE_PLAN_2027-01-01.md:98-109` |
| Target version | `versionCode = 11`, `versionName = "1.0.0-rc11"` | task brief; current `app/build.gradle.kts:52-53` is `10` / `1.0.0-rc10` |
| Candidate state | rc11 = **local candidate**, not uploaded; upload/Closed Testing update is owner-only after verification | task brief |

**Objective:** produce a signed, verified rc11 release AAB and emulator evidence that (a) fixes every P1 layout defect at `360dp + fontScale 1.5 + Aa Extra large` and at `360dp / 1.0` / `411dp / 1.0`, (b) closes the low-risk Wave C items C1.1, C1.2, C1.3, C2.1, C2.3 (verify/no-op), C4.1 (deferral + stale-doc truth), without changing audio, content, provenance counts, Room schema, global Aa semantics, or excluded-source rules.

---

## 2. Scope & Exclusions

### 2.1 In scope (rc11)

1. **P1 layout fixes:** P1-1, P1-2, P1-3, P1-4, P1-5, P1-6 (details in §5).
2. **Minor XL notes:** XL-TD (Tone Duel subtitle + clipped third tone tab), XL-XR (X-Ray subtitle/top layout/roles).
3. **Low-risk Wave C subset:**
   - **C1.1** theme-matched splash/window background so Paper Tea does not flash dark **without regressing the default Night Market (dark) start**; app theme is an in-app setting independent of system `uiMode` (see C1.1 design).
   - **C1.2** ≥48dp tap targets or accessible alternatives + clipped horizontal strips (DictionarySearch chips/filters, BottomSheets Aa options/X-Ray buttons, Home line strip + Quick Lab row, Tone Duel T4 strip, Review city filter strip, X-Ray picker strip; Share filter strip handled with P1-3 since same file).
   - **C1.3** `WordOfTheDayWidget` preview/theme awareness, friendly backup error copy (no raw exception messages), unused imports/naming cleanup in the touched files.
   - **C2.1** move `audio_manifest.json` asset read off the main thread with safe default; startup/audio behavior intact.
   - **C2.3** inspect `docs/provenance/audio_build_manifest.json` schema aliases + root `LICENSE`; if already standardized, record **verified/no-op** without risky schema edits.
   - **C4.1** `_staging/` cleanup deferred until after rc11 QA + stale-docs cleanup (truth sync).
4. **VER-11** version bump `11` / `1.0.0-rc11`, `tools/verify_release_aab.py` expectations, `PassSettingsAboutSheetTest` assertions, release docs preserving rc10 history and stating rc11 is local/not uploaded.
5. Build/test/QA verification sequence (§6) and expert checkpoints (§7).

### 2.2 Explicitly excluded

- **C3.1** per-syllable Lines 2–5 rendering (`simpleLine`/`RubySyllable` tone colors) — excluded, remains deferred.
- **ALL Wave D** (social backend, `char_xray.db`, new content/retakes, AGP upgrade, fonts/soundscapes, KMP iOS, CI/CD).
- **Any audio, content, provenance data, or manifest byte changes** — 286 `.ogg` / 312 clip IDs / 3,528,372 B frozen; `audio_manifest.json` 58,297 B; provenance all 286 `native_ear_reviewed_ok`.
- **Room schema v1 changes** or new DataStore/Room/backup persistence. **Sole allowed exception:** C1.1's isolated UI-only SharedPreferences theme hint (device-local, not in backup, no DataStore key/backup JSON change) — record this explicitly in the rc11 release doc; if the owner rejects it, fall back to resource-only dark default + documented Paper Tea limitation (do not flip the default to light).
- **Global `Aa` semantics changes** (modes, labels, hidden-confirm, size mapping) — only layout/hit-target/preview fixes.
- **New features.**
- **Play Console upload/publication**, **git commit/push**.
- **Store screenshot recapture** — existing `docs/play_store/` assets remain rc10-era; record as **pending owner recapture** in rc11 release doc.
- **Backfilling Pica listener/date/source metadata (C2.3 optional tail)** — not in rc11; document only (Wave D / later).
- Deleting `_staging/` before rc11 QA evidence is committed.

---

## 3. File Ownership Map & Disjoint Parallel Workstreams

**Rule:** one owner per file; no workstream edits a file owned by another. Impl subagents never run gradle/emulator/git; the **main agent** owns build, tests, gates, emulator, commits, and shared docs. Every workstream must keep its diffs limited to its listed files; if another file is needed, stop and report.

| Workstream | Files owned (exclusive) | Tasks | Notes |
| :--- | :--- | :--- | :--- |
| **A — Home & Onboarding UI** | `app/src/main/kotlin/app/jadepass/ui/screens/RailHomeScreen.kt`, `app/src/main/kotlin/app/jadepass/ui/screens/OnboardingScreen.kt` | P1-1, P1-6, P1-5, C1.2 (Home track chip, line strip, Quick Lab row, rail row min height) | No other workstream touches these files. |
| **B — Review & Share UI** | `app/src/main/kotlin/app/jadepass/ui/screens/ReviewScreen.kt`, `app/src/main/kotlin/app/jadepass/ui/screens/ShareCardScreen.kt` | P1-2, P1-3, C1.2 (Review city filter strip wrap; Share filter strip wrap under P1-3) | Preserve Share Meaning block + jadepass.app pill + full PNG export; card `lineLabel` must not ellipsize. |
| **C — Aa sheet & ruby preview** | `app/src/main/kotlin/app/jadepass/ui/components/BottomSheets.kt`, `app/src/main/kotlin/app/jadepass/ui/components/RubySentenceFlow.kt` | P1-4, C1.2 (Aa options audit) | Only additive opt-in preview behavior in `RubySentenceFlow`; default rendering elsewhere unchanged. |
| **D — Tone Duel & X-Ray UI** | `app/src/main/kotlin/app/jadepass/ui/screens/ToneDuelScreen.kt`, `app/src/main/kotlin/app/jadepass/ui/screens/XRayLabScreen.kt` | XL-TD, XL-XR, C1.2 (T4 strip, X-Ray buttons, X-Ray picker strip wrap) | No content/target string edits beyond layout/overflow. |
| **E — Dictionary Search UI** | `app/src/main/kotlin/app/jadepass/ui/screens/DictionarySearchScreen.kt` | C1.2 (search filters/quick chips), C1.3 (import-order cleanup in this file) | Do not alter pinyin-guard logic (`displayReadings`) or result content. |
| **F — Platform/Resources/Audio/VM** | `app/src/main/res/values/themes.xml`, new `app/src/main/res/values/colors.xml` (if color resources are used), optional `values-v31/themes.xml`, `app/src/main/kotlin/app/jadepass/MainActivity.kt`, `app/src/main/kotlin/app/jadepass/data/PrefsStore.kt` (UI theme-hint helper only; no DataStore key/schema changes), `app/src/main/kotlin/app/jadepass/widget/WordOfTheDayWidget.kt`, `app/src/main/res/layout/widget_word_of_day.xml`, new `app/src/main/res/layout/widget_word_of_day_light.xml`, `app/src/main/res/xml/widget_word_of_day_info.xml`, `app/src/main/kotlin/app/jadepass/ui/components/SettingsAttributionSheet.kt`, `app/src/main/kotlin/app/jadepass/vm/JadePassViewModel.kt`, `app/src/main/kotlin/app/jadepass/data/AudioPlayer.kt` | C1.1, C1.3, C2.1 | `MainActivity.kt` and `PrefsStore.kt` are **owned by F**. `values/colors.xml` is owned by F if created. No `values-night` themes (app theme is not system-qualified). Do not touch `AndroidManifest.xml`. |
| **G — Version, Verifier, Version Test** | `app/build.gradle.kts` (lines 52–53 only), `tools/verify_release_aab.py`, `app/src/androidTest/kotlin/app/jadepass/PassSettingsAboutSheetTest.kt` | VER-11 (code part) | Disjoint from A–F. Apply before main-agent build/connected tests. |
| **Main agent — Build/QA/Docs** | `docs/qa/rc11/RELEASE.md` (new), `docs/qa/DEVICE_QA_2027-01.md` (rc11 header note only), `docs/PLAY_STORE_LISTING.md`, `README.md`, `docs/DEEPSEEK_HANDOFF_2026-12-31.md`, `docs/DEVELOPMENT_WAVE_PLAN_2027-01-01.md` (execution log row), `docs/ROADMAP_AND_DECISIONS.md` (candidate pointer), `docs/COMPLIANCE_AND_QA.md` (version/truth lines only), `docs/privacy-policy.html` / `docs/PRIVACY_POLICY.md` (version text only, if updated), `docs/qa/rc11/DEVELOPMENT_PLAN_2027-01-01.md` (checklist status), `docs/qa/rc11/evidence/**` (new) | C2.3 verification record, C4.1 stale-docs cleanup + post-QA `_staging/` deletion, VER-11 docs, gates/build/emulator/evidence | Also grep `docs/LOCAL_HANDOFF.md` and any other live doc for current-candidate/version references and update under C4.1. Never rewrite historical `docs/qa/rc10/*`, `docs/qa/rc9/*`, `docs/qa/rc8/*` content. |

**Dependency ordering:** A–G code/resource workstreams are file-disjoint and can run in parallel. **G (version bump) must be applied before** main agent builds/tests (so `PassSettingsAboutSheetTest` rc11 assertions and `verify_release_aab.py` expectations match). Main agent runs gates/tests/build/emulator only after all code workstreams report complete. Docs updates (C4.1/VER-11 docs) happen after build/emulator evidence exists. `_staging/` deletion happens last (post-QA evidence commit).

---

## 4. Design Guardrails for Every Task

- Match existing Kotlin/Compose idioms (`LocalJadePassColors`, `Modifier.heightIn(min = 48.dp)`, `FlowRow` with `@OptIn(ExperimentalLayoutApi::class)`, `TextOverflow`, `LocalDensity.current.fontScale`). No new dependencies if avoidable.
- Compose tap-target rule: every clickable/selectable target ≥ 48×48dp or has an equivalent accessible alternative with ≥48dp bounds; decorative icons inside a larger clickable row are exempt.
- Text rule: learner reading/translation text must not truncate with ellipsis where the full string is required for learning; wrap or auto-fit instead. Use `softWrap = true` + word-boundary wrapping; avoid `maxLines = 1` on labels that wrap at 1.5×.
- No audio/content changes; no changes to `app/src/main/assets/**`, `app/src/main/kotlin/app/jadepass/data/Line*.kt`, `SeedContent.kt`, `ContentRegistry.kt`, `docs/provenance/**`, `LICENSE`.
- Do not change Room entities/DAOs/database version or the DataStore `PrefsStore` key/schema/backup JSON. C1.1 may add an isolated **UI-only SharedPreferences theme hint** (see C1.1) inside `PrefsStore.kt`/`MainActivity.kt`; it must not alter DataStore keys, backup format, or counts.
- Do not touch `AndroidManifest.xml` permissions/theme name (theme resource content under the existing `Theme.JadePass` name is fine).
- Any temporary test artifacts must not be committed; evidence goes under `docs/qa/rc11/evidence/`.

---

## 5. Per-Task Specification

> Evidence required for every UI task: before/after PNG screenshots **and** `uiautomator dump` hierarchy files under `docs/qa/rc11/evidence/`, captured by the main agent on the API 30 AVD `ubvodx86` (`emulator-5556`) with the rc11 release APK. 360dp config = `wm size 900x1600`, `wm density 400` (or the emulator's accepted equivalent recorded in the evidence), `settings put system font_scale 1.5`, Aa → Reading & translation size → Extra large; 411dp config = effective `1080x1600` @ `420` dpi with `font_scale 1.0`, Aa Standard. Record actual `wm size`/`wm density`/`font_scale` outputs in evidence.

### P1-1 — Home header/brand + Continue Episode 02 position (360dp + 1.5 + XL)
**File:** `app/src/main/kotlin/app/jadepass/ui/screens/RailHomeScreen.kt`

**Observed defect (read):** Header `Row` (`RailHomeScreen.kt:130-182`) gives the left `Column(weight(1f))` only the residual width beside the fixed Pass chip + `Aa` box (`:155-181`). The brand `Row` (`:150-153`) then wraps `玉通` glyph-by-glyph (`玉`/`通`) beside `JadePass`; `Line 1 · Hong Kong` (`:137`) wraps awkwardly; the compact track chip branch only kicks in at `fontScale >= 1.3f` (`:138,:184-196`). The primary Continue CTA (`:250-290`) sits after the metro strip (`:199-228`) and the weekly rhythm card (`:230-248`), so at 360dp + 1.5 + XL it is partly below the first fold (evidence `DEVICE_QA_2027-01.md:102`, `25_home_360dp_fs15_xl.png/.txt`).

**Approach:**
1. Wrap the Home header in `BoxWithConstraints` (or compute `compact = fontScale >= 1.3f || maxWidth < 360.dp`) and render a **compact stacked header** when compact:
   - Row 1: brand `Text("JadePass")` + `Text("玉通")` in one `Row` (or single text `"JadePass · 玉通"` with `maxLines = 1`, `softWrap = false` is NOT acceptable if it clips — verify full width ≤ 320dp at 1.5; if too wide, put `玉通` on a second line) with `Aa` 48dp box; **never** let `玉通` break into two lines (`maxLines = 1` on the `玉通` token guarantees atomic glyph pair; if the row can't fit, move `玉通` to its own line rather than wrapping characters).
   - Row 2: `Line N · City` (`maxLines = 2`, word wrap) with `Pass X/Y` chip (`heightIn(min = 48.dp)`), so the line label gets the full width minus the 48dp-high Pass chip; if still tight, stack Pass chip below/next line.
   - Row 3 (compact): existing full-width track picker chip (`:184-196`, `heightIn(min = 48.dp)`).
2. Keep the existing normal-scale header unchanged at 411dp / fontScale 1.0 (no visual regression).
3. At compact/XL, move the **Continue/Replay Episode CTA** (`:250-290`) to appear immediately after the header (before the metro strip and weekly rhythm card), or equivalently reduce header vertical footprint enough that the CTA card is fully inside the initial viewport (bounds within screen, bottom ≤ visible content bottom). Acceptance requires the CTA (label `Continue Episode 02` or current next episode label, title, reading) fully visible without scrolling at 360×640dp + 1.5 + XL. Preserve all callbacks and content; no logic changes.
4. Keep `StationRailRow` (`:375-490`) unchanged except any C1.2 min-height adjustment.

**Acceptance criteria:**
- At 360dp + 1.5 + XL: `uiautomator` dump shows `玉通` as a single node/bounds containing both glyphs (no vertical `玉`/`通` split), `Line 1 · Hong Kong` on ≤2 lines without clipping, and the Continue/Replay Episode CTA card fully inside the visible viewport on first frame.
- At 411dp + 1.0: header matches rc10 layout (screenshot diff review; no new wrap/clipping).
- No tap target regressions; Pass/Aa 48dp, track chip ≥48dp height.
- Cold-start/Home navigation unchanged; `:app:compileDebugKotlin` clean.

**Required evidence:** `docs/qa/rc11/evidence/p1_1_home_360dp_fs15_xl_before.png/.txt`, `p1_1_home_360dp_fs15_xl_after.png/.txt`, `p1_1_home_411dp_fs10_after.png/.txt`; note exact wm/font commands.

---

### P1-2 — Review revealed answer/meaning below fold / clipped (360dp + 1.5 + XL)
**File:** `app/src/main/kotlin/app/jadepass/ui/screens/ReviewScreen.kt`

**Observed defect (read):** Revealed block (`ReviewScreen.kt:465-513`: divider, `card.english`, `nuance`, peek toggle, optional bridge row) lives inside the vertically scrollable card area (`:270-275`, card `:345-537`, padding 22dp/18dp spacing `:389-390`). At 360dp + 1.5 + XL the pinned 2×2 rating row (`:552-575`, triggered at `fontScale >= 1.4f`) plus card height pushes the revealed answer/meaning below the fold; the card is cut mid-glyph at rest (evidence `DEVICE_QA_2027-01.md:103`, `40_review_revealed_360dp_fs15_xl.png/.txt`, `41...scrolled...`).

**Approach:**
1. Hoist the inner scroll state: `val scrollState = rememberScrollState()` on the `Column(weight(1f).verticalScroll(scrollState))` (`:270-275`), and attach a `BringIntoViewRequester` (or `onGloballyPositioned` offset tracking) to the revealed answer block (`:465-513`).
2. On `state.reviewFlipped == true`, in `LaunchedEffect(state.reviewFlipped, safeIndex)` call `bringIntoViewRequester.bringIntoView()` (after a frame / small delay so layout is measured) so the revealed English answer + nuance meaning scroll into the card viewport automatically. Ensure when content exceeds the available viewport above the rating row, the scroll lands so the English answer and the first meaning line are fully visible (no mid-glyph cut at the card/viewport edge); the remaining content (peek toggle/bridge) remains reachable by scrolling.
3. For compact/XL (`fontScale >= 1.3f` or narrow width via `BoxWithConstraints`), reduce card vertical padding/spacing modestly (e.g., padding 22→16dp, spacedBy 18→12dp) and keep the rating row pinned 2×2; do not shrink learner text below `state.display.readingFontSp`/`translationFontSp`. Do not remove the "Tap to reveal" 48dp button.
4. Keep swipe-to-grade (`detectHorizontalDragGestures` `:354-380`), auto-play effect (`:258-262`), bridge peek (`:481-512`) behavior unchanged.

**Acceptance criteria:**
- At 360dp + 1.5 + XL: after `Tap to reveal` (no manual scroll), `uiautomator` dump + screenshot show the full English answer text and at least the first line of the nuance/meaning inside the visible card viewport with no clipped glyph at the viewport boundary; scrolling still reaches peek/bridge.
- At 411dp + 1.0: reveal behaves as rc10 (rating row 1×4 unchanged); no layout regression.
- All grading actions (`Again/Hard/Good/Easy`) remain reachable and functional.
- No change to card data/content/FsrsRating logic.

**Required evidence:** `p1_2_review_360dp_fs15_xl_before.png/.txt`, `p1_2_review_revealed_360dp_fs15_xl_after.png/.txt`, `p1_2_review_revealed_scrolled_360dp_fs15_xl_after.png/.txt`, `p1_2_review_411dp_fs10_after.png/.txt`; logcat snippet showing no crash.

---

### P1-3 — Share card preview clipped/cramped (411dp, 360dp, XL) with full-width Meaning + right-aligned colored jadepass.app pill + full PNG export
**File:** `app/src/main/kotlin/app/jadepass/ui/screens/ShareCardScreen.kt`

**Observed defect (read):** Outer `Column` (`ShareCardScreen.kt:117-430`) pins the card toggle + `Share Card (PNG)` controls at the bottom (`:369-429`) and puts header + filter strip + `HorizontalPager` (`:160-335`) + progress in a top `verticalScroll` column (`:123-367`). Tri-Bridge cards (`:253-278`) plus shift chips (`:280-301`) and the Meaning/jadepass.app footer (`:303-332`) are taller than the pager viewport so bottom rows are cut until scrolled; at 1.5/XL the card is much taller; at 411dp it is cramped (evidence `DEVICE_QA_2027-01.md:104`, `71`/`72`/`74`, `42`/`43`, `capture_08` note `:78,92`). Export relies on `graphicsLayer.record { drawContent() }` (`:168-172`) and locks density `fontScale = 1f` during export (`:112-114`, `:406-427`).

**Approach:**
1. Restructure the screen to a bounded layout:
   - Outer `Column(fillMaxSize)`: fixed header (compact at narrow/XL, see step 4), fixed filter strip (`:145-158`, converted from `horizontalScroll` to wrapping `FlowRow` so no chip is clipped at 360dp/1.5 or 411dp), then the `HorizontalPager` with `Modifier.weight(1f)` (bounded viewport), then the progress bar (`:345-359`, keep 6dp bar only), then the pinned controls (`:369-429`).
   - Each pager page: `Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 4.dp))` containing the **full card** `Column` (same visual container: clip RoundedCornerShape(24dp), cardBg, border, padding 24dp or responsive 20dp at 360dp) so all card content scrolls inside the card region and nothing is hidden under the pinned controls. Add bottom content padding inside the scroll so the last row clears the card border.
2. Keep the `captureModifier` (`graphicsLayer.record`) on the card `Column` (which stays fully measured even inside the scroll container because `verticalScroll` measures its child with unbounded height), so exported PNG remains the **complete card**. Re-verify full PNG at 411dp/1.0 **and** at XL/1.5 (device fontScale 1.5 + Reading Extra large) — export must lock to fontScale 1.0 as today.
3. **Fix the card header `lineLabel` truncation:** the right-aligned `payload.lineLabel` Text (`ShareCardScreen.kt:199-208`) currently has `maxLines = 2, overflow = TextOverflow.Ellipsis`; long labels such as `TRIPLE FALSE FRIEND` (`Line4Content.kt:312`) and `YOU'RE WELCOME` (`Line4Content.kt:341`) need >2 lines at 360dp/1.5 beside the brand row and would ellipsize. Restructure the card header (e.g., `Column`/`FlowRow`) so the brand `Row` (`JadePassLogoBadge` + `JadePass · 玉通`) and `payload.lineLabel` get full card width when compact (`fontScale >= 1.3f` or narrow width) and `lineLabel` wraps fully without ellipsis (`softWrap = true`, allow up to 3 lines or unbounded; keep end alignment on wide layouts, start/wrap on compact). Never truncate the label on screen or in the exported PNG.
4. **Concrete vertical-budget rule for 360×640dp + 1.5 + XL:** define `compact = fontScale >= 1.3f || maxWidth < 360.dp` (via `BoxWithConstraints`). When `compact`:
   - Hide the external two-line hint text (`:360-365`) and keep discoverability via `contentDescription` on the pager/card; keep only the 6dp progress bar above the pinned controls (reclaims ~40–50dp).
   - Header becomes compact (title + `Card N of M` on one line; no extra vertical padding); filter strip may wrap to at most 2 rows (`FlowRow`) and uses compact vertical padding.
   - Card padding 20dp (instead of 24dp) and internal spacing 14→10dp; keep all text sizes as-is (do not shrink learner text).
   - Acceptance measurement: at 360×640dp/1.5/XL the pager viewport height must be **≥ 200dp** and at rest (no scroll) the brand header + full `lineLabel` + Cantonese row must have bounds fully inside the pager viewport (above the progress bar/pinned controls), verified in the `uiautomator` dump. At 411dp/1.0 keep the current full header/hint layout.
5. **Preserve** the footer contract: `Meaning: ${payload.gloss}` as a full-width block (`fillMaxWidth`, current 15sp / 20sp lineHeight can stay) followed by the right-aligned colored `jadepass.app` pill (`Arrangement.End`, `jade` color, tinted pill background `:315-331`). Do not move the pill beside Meaning.
6. Ensure card content is never clipped horizontally at 360dp+1.5: `CardPhraseRow` labels such as `Mandarin (Mainland)` (`:239`, no maxLines at `:465`) wrap; text/labels use `softWrap`.
7. Ensure `ShareFilterChip` (`:480-499`) stays ≥48dp high and the filter strip wraps. CardPhraseRow clickable height ≥48dp (verify dump).

**Acceptance criteria:**
- At 411dp + 1.0, 360dp + 1.0, and 360dp + 1.5 + XL: the preview card scrolls inside its own bounded region; by scrolling to the card bottom, the **entire** bottom content is visible above the pinned controls: all language rows, shift chips, full-width `Meaning: “…”` block, and right-aligned colored `jadepass.app` pill; no row is permanently cut by the viewport or controls; no clipped glyphs.
- At 360dp + 1.5 + XL at rest (no scroll): pager viewport height ≥ 200dp (bounds recorded from dump); brand header + full `lineLabel` (no `…`, e.g., `TRIPLE FALSE FRIEND` and `YOU'RE WELCOME` both fully shown) + Cantonese row are inside the pager viewport bounds above the progress bar/pinned controls; the card region has clear bounds above the pinned controls.
- At 411dp + 1.0 at rest: card top (brand header + lineLabel + Cantonese row) visible and uncut; header/hint layout otherwise as rc10 unless intentionally compacted.
- Exported PNG at 411dp/1.0 **and** at 360dp/1.5+XL opens the system share sheet with thumbnail showing the **full card** (header incl. full lineLabel, all rows for Tri-Bridge, chips, Meaning, jadepass.app pill) rendered at 1.0 scale (evidence like rc9 `44_share_png_sheet_360dp_fs15_xl.png` but rc11).
- Filter strip chips all reachable/visible without horizontal clipping at 360dp+1.5.
- Card audio taps/long-press (slow) and dark/light toggle unchanged; no crash.

**Required evidence:** `p1_3_share_411dp_fs10_top_after.png/.txt`, `p1_3_share_411dp_fs10_scrolled_after.png/.txt`, `p1_3_share_360dp_fs10_after.png/.txt`, `p1_3_share_360dp_fs15_xl_top_after.png/.txt`, `p1_3_share_360dp_fs15_xl_scrolled_after.png/.txt`, `p1_3_share_png_sheet_411dp_fs10_after.png/.txt`, `p1_3_share_png_sheet_360dp_fs15_xl_after.png/.txt` (+ exported bitmap dimensions/hash if captured); before screenshots referenced from rc9 evidence `71/74` or recaptured. Record pager viewport height and visible-text bounds from the dump.

---

### P1-4 — Aa Reading-only preview ellipsis (360dp + 1.5)
**Files:** `app/src/main/kotlin/app/jadepass/ui/components/BottomSheets.kt`, `app/src/main/kotlin/app/jadepass/ui/components/RubySentenceFlow.kt`

**Observed defect (read):** Aa preview strip (`BottomSheets.kt:124-143`) calls `RubySentenceFlow(groups = previewGroups, display = display, centered = true)` (`:135`). In `RubyDisplayMode.ROMANIZATION_ONLY` ("Reading only"), `SyllableStack` renders each syllable as a single-line `Text(surfaceReading, fontSize = hanziFontSize, maxLines = 1, overflow = TextOverflow.Ellipsis)` (`RubySentenceFlow.kt:200-211`). At 360dp + 1.5 the 4-syllable preview (`gam1 maan5 dak1 haan4`) exceeds row width and the 4th syllable ellipsizes (`gam1 maan5 dak1 haa…`; `DEVICE_QA_2027-01.md:105`, `13_aa_reading_only_360dp_fs15.png/.txt`). In `Both` mode reading wraps to two lines and is fine.

**Approach:**
1. Add an opt-in parameter to `RubySentenceFlow` (e.g., `romanizationWrap: Boolean = false` — exact name owner's choice) that, when `true` and `romanizationOnly`, wraps **between syllables inside a group**: both preview groups are a single `WordGroup` of four syllables (`BottomSheets.kt:74-88`), so a per-group `FlowRow` alone would NOT fix the ellipsis. Inside the existing group rendering, replace the inner syllable `Row` (the `group.syllables.forEach { SyllableStack(...) }` Row at `RubySentenceFlow.kt:105-107/137-146`) with a syllable-level `FlowRow` when `romanizationWrap` and `romanizationOnly` are true, and drop `maxLines = 1` / ellipsis on the romanization `Text` (`:200-211`) so each syllable keeps its intrinsic width and the sentence wraps to 2+ centered lines. Default `false` preserves current rendering on all other screens (Home, Lesson, Review, Onboarding, Story, Tone Duel preview, etc.).
2. Use the new flag **only** in the Aa preview strip (`BottomSheets.kt:135`). Keep the preview sentence content unchanged (`今晚得閒` / `gam1 maan5 dak1 haan4` and Mandarin `jīn wǎn yǒu kòng`). Ensure the preview Box still fills width and centers wrapped lines; keep translation preview below (`:137-141`) using `display.translationFontSp`.
3. Do **not** change global `Aa` semantics, mode enum, labels, or hidden-confirmation dialog (`:285-312`).

**Acceptance criteria:**
- At 360dp + 1.5 + Reading only: preview shows all four syllables in full (`gam1 maan5 dak1 haan4`, wrapped to 2+ lines as needed) — no `…`, no clipped glyph; translation preview fully visible.
- At 360dp + 1.5 + Both / No reading / Reading & translation size Extra large: preview remains readable, no regression (existing B3.1-03/04/05 behavior).
- At 411dp + 1.0: preview identical to rc10.
- No change to any screen other than Aa sheet preview (verify Home/Lesson/Review quick screenshots or code audit).

**Required evidence:** `p1_4_aa_reading_only_360dp_fs15_before.png/.txt`, `p1_4_aa_reading_only_360dp_fs15_after.png/.txt`, `p1_4_aa_both_360dp_fs15_after.png/.txt`, `p1_4_aa_reading_only_411dp_fs10_after.png/.txt`.

---

### P1-5 — Onboarding brand row wrap + Aa scrolls out of view (360dp + 1.5)
**File:** `app/src/main/kotlin/app/jadepass/ui/screens/OnboardingScreen.kt`

**Observed defect (read):** In `OnboardingTrackScreen`, the back + `Aa` top bar is inside the scrollable `Column` (`OnboardingScreen.kt:68-109`), so scrolling the track list scrolls `Aa` out of view (evidence `DEVICE_QA_2027-01.md:106`, `11_onboard_scrolled_360dp_fs15.txt` has no `Reading display settings` node). The brand row (`:110-122`) places `JadePass` + `玉通 · Yuk6 Tung1` in one `Row`, which breaks `玉通 · Yuk6` / `Tung1` at 1.5. The fixed footer note (`:177-185`) sits outside the scroll column in the `SpaceBetween` layout, shrinking the scroll viewport so the first track card is clipped at the fold (`10`/`11`).

**Approach:**
1. Move the top bar (`back` + `Aa` when present, `:74-109`) **outside** the scrollable `Column` into a fixed header row at the top of `OnboardingTrackScreen` (still inside the status-bar-padded container). Keep it always visible while the track list scrolls; keep `Aa` 48dp and content description `Reading display settings`.
2. Restructure the brand block (`:110-122`) **without changing any copy strings**: keep the exact existing texts `JadePass`, `玉通 · Yuk6 Tung1`, and `Cantonese & Mandarin`. Use `Column` beside the badge: line 1 `Text("JadePass")` (`maxLines = 1`), line 2 `Text("玉通 · Yuk6 Tung1")` (`maxLines = 1` at 360dp+1.5 — verify it fits in the available width; it fits on one line at 14sp×1.5 in ~260dp) so `玉`/`通` stay together and `Yuk6 Tung1` is never broken across lines; line 3 `Text("Cantonese & Mandarin")` wraps if needed. Do not concatenate/rename copy.
3. Move the footer hint (`:177-185`) **inside** the scrollable column after the track cards (so the scroll viewport is not reduced and the first track card is not pre-clipped at the fold), or keep a fixed footer only if it does not clip the first track card; acceptance is no clipped first track card at rest. Track cards already are ≥48dp (padding 18dp); keep them scrollable and reachable (`Cantonese`, `Mandarin`, `Both (Bridge)` with `Flagship` badge).
4. `OnboardingOrderScreen` already has a fixed header row inside its layout (top bar at `:216-253` is inside its own structure, but B3.1-06 passed at 360dp+1.5/XL); keep P1-5 minimal: do not change the order screen unless rc11 QA shows the `Aa`/Speed row scrolls out of view there (verify and record; prefer no change).

**Acceptance criteria:**
- At 360dp + 1.5: `Aa` button remains present and visible (`Reading display settings` in `uiautomator` dump) after scrolling the track list to the bottom; tapping it opens the global Aa sheet.
- Brand block dump contains the exact strings `JadePass`, `玉通 · Yuk6 Tung1`, and `Cantonese & Mandarin`; `玉通 · Yuk6 Tung1` is rendered as a single unbroken line (no `玉`/`通` split, no `Yuk6`/`Tung1` split across lines); brand block fits without clipping.
- First track card is fully visible at the fold or cleanly reachable by scroll without overlapping/clipping; all three tracks (`Cantonese`, `Mandarin`, `Both (Bridge)`) selectable.
- At 411dp + 1.0: brand block and track cards look as rc10; `Aa` still works.
- `OnboardingOrderScreen` (order, waiter reply, Bridge Morph, Continue to Home) unaffected at 360dp+1.5/XL.

**Required evidence:** `p1_5_onboard_360dp_fs15_before.png/.txt`, `p1_5_onboard_360dp_fs15_after.png/.txt`, `p1_5_onboard_scrolled_360dp_fs15_after.png/.txt` (must include `Reading display settings` node and brand node bounds), `p1_5_onboard_411dp_fs10_after.png/.txt`, `p1_5_onboard_order_360dp_fs15_after.png/.txt`.

---

### P1-6 — Home track chip Cantonese/Mandarin wraps badly (360dp, default font 1.0)
**File:** `app/src/main/kotlin/app/jadepass/ui/screens/RailHomeScreen.kt` (same owner as P1-1)

**Observed defect (read):** At `fontScale < 1.3f`, the track chip is placed inside the same `Row` as `Line N · City` (`RailHomeScreen.kt:136-149`); at 360dp/1.0 the pill is squeezed to ~116px (`DEVICE_QA_2027-01.md:107`, `52_home_clean_fs10.png/.txt`, bounds `[443,160][559,304]`) and `Cantonese ▾` wraps as `Canton`/`ese ▾`. The compact chip is only rendered full-width at `fontScale >= 1.3f` (`:184-196`) so 360dp/1.0 misses it. Chip also lacks 48dp min height in the inline branch (`:144` padding 6dp vertical).

**Approach:**
1. Make the line label + track chip a wrapping row (`FlowRow` with `@OptIn(ExperimentalLayoutApi::class)`) or use `BoxWithConstraints` to stack the chip below the line label when width is tight (e.g., `maxWidth < 380.dp`), so the chip gets its intrinsic width and never splits `Cantonese`/`Mandarin`/`Bridge`.
2. Enforce `maxLines = 1`, `softWrap = false` on the chip text, `heightIn(min = 48.dp)` on the chip target (with horizontal padding), and a minimum width (e.g., `widthIn(min = 96.dp)` or wrap-content with no weight squeeze).
3. Remove or align the duplicate compact chip block (`:184-196`) with the unified wrapping solution so there is one chip at a time; keep the `Change primary track` click label and `onOpenTracks` callback.
4. At 411dp/1.0 keep chip inline beside `Line 1 · Hong Kong` as today (FlowRow naturally keeps inline when it fits).

**Acceptance criteria:**
- At 360dp + fontScale 1.0: chip displays `Cantonese ▾` on one line (no `Canton`/`ese` break), bounds height ≥48dp, does not overlap `Line 1 · Hong Kong`; switching track shows `Mandarin ▾` / `Bridge ▾` cleanly on one line.
- At 411dp + 1.0: chip stays inline as rc10.
- At 360dp + 1.5: compact chip full-width (P1-1) still works, single chip node.

**Required evidence:** `p1_6_home_360dp_fs10_before.png/.txt`, `p1_6_home_360dp_fs10_after.png/.txt`, `p1_6_home_411dp_fs10_after.png/.txt`.

---

### XL-TD — Tone Duel subtitle truncation + clipped third tone tab (360dp + 1.5 + XL)
**File:** `app/src/main/kotlin/app/jadepass/ui/screens/ToneDuelScreen.kt`

**Observed defect (read):** Header subtitle `Text` has `maxLines = 1, overflow = TextOverflow.Ellipsis` (`ToneDuelScreen.kt:162-168`) → renders `Mandarin · 4 Ton…` at 360dp+1.5 (evidence `EMULATOR_QA_2027-01-01.md:27,33`, `101_xl_toneduel_360dp.*`). The target selector strip is a `Row(horizontalScroll)` (`:249-276`), clipping the third tone tab at the right edge (also C1.2 "Tone Duel T4 strip"). Header title/subtitle share a `Row` with Back (`:150-159`) and Quiet Mode (`:170-186`), squeezing the subtitle column.

**Approach:**
1. Subtitle (`:162-168`): allow wrapping (`maxLines = 2`, remove `TextOverflow.Ellipsis` or use `softWrap = true`) so `Cantonese · 6 Tones + Checked` and `Mandarin · 4 Tones` render fully. Give the title/subtitle `Column(weight(1f))` room; if the header row is too tight at 1.5, allow the subtitle to occupy full width under the title row (e.g., place title+subtitle in a column above or wrap header actions) without shrinking the 48dp Back/Quiet targets.
2. Target selector strip (`:249-276`): replace `Row(horizontalScroll)` with a wrapping `FlowRow` (`@OptIn(ExperimentalLayoutApi::class)`, `horizontalArrangement = spacedBy(8.dp)`, `verticalArrangement = spacedBy(8.dp)`) so all tone tabs (Cantonese T1–T6 + Checked; Mandarin T1–T4) wrap into rows and none is clipped at 360dp+1.5; keep each tab `heightIn(min = 48.dp)`, same selected/passed styling and click behavior. (Alternative: keep scroll only if no clipping at rest — FlowRow wrap is preferred per C1.2 acceptance "no clipping at 360dp".)
3. No changes to tone targets/content (`ToneTarget` list `:97-116`), pitch canvas, or Pack rows copy (`286`/`312` values come from state `:525-530`).

**Acceptance criteria:**
- At 360dp + 1.5 + XL: subtitle displays complete text (no `…`), wraps to ≤2 lines; all tone tabs are reachable without horizontal clipping (no tab cut at screen edge); each tab ≥48dp height; tapping the third tab selects it and shows its target card.
- At 411dp + 1.0: header and tone strip look as rc10 (or improved wrap only if needed); no regression in pitch pad drag/evaluate flow, `Next tone` navigation, Quiet Mode toggle, Back.
- Pack rows still display canonical counts from state (`286 audio files · 312 clip IDs`).

**Required evidence:** `xl_td_360dp_fs15_before.png/.txt`, `xl_td_360dp_fs15_after.png/.txt`, `xl_td_360dp_fs15_scrolled_after.png/.txt`, `xl_td_411dp_fs10_after.png/.txt`.

---

### XL-XR — X-Ray subtitle/top layout/roles (360dp + 1.5 + XL)
**File:** `app/src/main/kotlin/app/jadepass/ui/screens/XRayLabScreen.kt`

**Observed defect (read):** Header (`XRayLabScreen.kt:95-117`) has back 48dp + title/subtitle; subtitle wraps to two lines at 360dp+1.5 (evidence `EMULATOR_QA_2027-01-01.md:28,34`, `102_xl_xray_360dp.*`). Summary card top `Row` (`:195-251`) puts the glyph/meaning/reading `Column(weight(1f))` beside a horizontal `Row` of HK/CN audio buttons (`:221-250`), squeezing the reading/meaning lines at XL; component roles row (`:254-276`) renders two side-by-side weighted columns with `leftRole`/`rightRole` at `translationFontSp` (XL) and can cramp long role text at 360dp. Picker strip is horizontal scroll (`:126-183`).

**Approach:**
1. Header (`:95-117`): keep title/subtitle in `Column(weight(1f))` with subtitle `maxLines = 2` (no ellipsis) and ensure title (`X-Ray Character Lab`) fits or wraps cleanly at 1.5 without overlapping the 48dp back button. Do not reduce below current font sizes.
2. Summary card (`:186-280`):
   - Move the HK/CN audio buttons out of the title/reading `Row` into a separate row beneath the glyph/meaning/reading block (or into a `FlowRow`) when compact/XL (`fontScale >= 1.3f` or narrow width via `BoxWithConstraints`), so glyph + meaning + `Cantonese … · Mandarin …` readings get full card width and wrap cleanly; keep both buttons ≥48×48dp (add `widthIn(min = 48.dp)`) and their content descriptions/click labels (`xr_hk`/`xr_cn`).
   - At normal scale (411dp/1.0) keep the current inline layout or accept the clean stacked layout only if visually verified (prefer conditional to minimize regression).
   - Component roles (`:254-276`): at compact/XL, stack the left and right component cards vertically (Column) or allow each role label to wrap fully (`softWrap = true`, no maxLines) so `leftRole`/`rightRole` are not clipped; keep `leftComponent`/`rightComponent` glyph sizes, classification text (`:254`), and sound-family/deep-note text (`:278-279`) intact.
3. Trace Pad header row (`:293-318`): ensure `Trace Pad · N strokes` + `strokeOrderCue` and `Hide guide/Show guide` don't collide at 1.5; allow cue to wrap (`weight(1f)` already) and keep button 48dp. Picker strip (`:127-183`) stays horizontally scrollable (each chip ≥48dp tall) — optional wrap not required for XL-XR, but check no clipping of the selected chip text; keep `contentDescription`.
4. Ensure all interactive X-Ray buttons ≥48×48dp (also C1.2).

**Acceptance criteria:**
- At 360dp + 1.5 + XL: header title + subtitle fully readable (no truncation/overlap), glyph/meaning/reading + HK/CN buttons readable without squeezing or clipping; component role cards show full `leftRole`/`rightRole` text (wrapped/stacked), classification and sound family fully readable with scroll; all buttons ≥48dp; no horizontal overflow; no crash.
- At 411dp + 1.0: layout regression-free (screenshot review).
- `xr_hk`/`xr_cn` audio buttons still trigger playback (ids unchanged) and trace pad drag/undo/clear still works.

**Required evidence:** `xl_xr_360dp_fs15_before.png/.txt`, `xl_xr_360dp_fs15_after.png/.txt`, `xl_xr_360dp_fs15_scrolled_after.png/.txt`, `xl_xr_411dp_fs10_after.png/.txt`.

---

### C1.1 — Theme-matched splash/window background (Paper Tea no dark flash; default Night Market no bright flash)
**Files (workstream F):** `app/src/main/res/values/themes.xml`, new `app/src/main/res/values/colors.xml` (if color resources are used), optional `app/src/main/res/values-v31/themes.xml`, `app/src/main/kotlin/app/jadepass/data/PrefsStore.kt` (UI theme hint only), `app/src/main/kotlin/app/jadepass/MainActivity.kt` (theme selection + window background).

**Observed state (read):**
- `app/src/main/res/values/themes.xml:1-3` has only `<style name="Theme.JadePass" parent="android:Theme.Material.NoActionBar" />` (dark, no `windowBackground`); `AndroidManifest.xml:29` sets `android:theme="@style/Theme.JadePass"`.
- App theme is a pure **in-app** setting, independent of system `uiMode`: `Models.kt:26-29` defines `ThemeMode { NIGHT_MARKET, PAPER_TEA }` (no "follow system" mode); `Models.kt:48` defaults `themeMode = ThemeMode.NIGHT_MARKET`; `PrefsStore.kt:65,148` default `NIGHT_MARKET`; `docs/qa/DEVICE_QA_2027-01.md:24` records "Night Market (Dark) default". `PrefsStore` is DataStore-backed/async (`PrefsStore.kt:12,55-65`), so there is no synchronous persisted-theme read today.
- Palette backgrounds: Night Market `#14161B` (`app/src/main/kotlin/app/jadepass/ui/theme/JadePassTheme.kt:51`), Paper Tea `#F6F3EC` (`JadePassTheme.kt:75`).
- **Consequence:** system resource qualifiers (`values`/`values-night`) cannot represent the app's in-app theme. Setting `values/themes.xml` (system-light default) to light Paper Tea would make the **default** Night Market (dark) app flash bright cream on system-light devices — a regression. The default resource theme must stay dark (`#14161B`); Paper Tea needs a runtime theme/window selection based on the persisted app theme.

**Approach:**
1. **Resources (default stays dark):** in `values/themes.xml` keep `Theme.JadePass` with dark parent `android:Theme.Material.NoActionBar` and an explicit `android:windowBackground` = Night Market bg `#14161B` (define colors in new `values/colors.xml`, owned by F, e.g. `jadepass_window_bg_dark` / `jadepass_window_bg_light`). Add a second style `Theme.JadePass.PaperTea` with parent `android:Theme.Material.Light.NoActionBar` and `android:windowBackground` = Paper Tea bg `#F6F3EC`. Optionally add `values-v31/themes.xml` setting `android:windowSplashScreenBackground` dark on `Theme.JadePass` and light on `Theme.JadePass.PaperTea`. Do **not** add `values-night` or change `AndroidManifest.xml` theme name.
2. **Synchronous UI theme hint (minimal, isolated):** because DataStore is async and window theme must be known before first content draw, add a tiny UI-only `SharedPreferences` hint helper in `PrefsStore.kt` (e.g., prefs file `"jadepass_ui_hints"`, key `"theme_mode"` = `"NIGHT_MARKET"`/`"PAPER_TEA"`, default `"NIGHT_MARKET"`): `readThemeHint(context): ThemeMode` (synchronous) and `writeThemeHint(context, ThemeMode)`. Write-through on **every** theme/display write path in `PrefsStore` (initial prefs load sync if absent so existing Paper Tea users are synced after first rc11 launch, `updateDisplay`/theme toggle, backup restore/import path that updates display settings). Do not change DataStore keys/schema, backup JSON, or `BackupManager`; the hint is device-local UI state (cleared by clear-data like other prefs; not part of backup).
3. **Apply early in `MainActivity.onCreate` (`MainActivity.kt:111-118`):** before `super.onCreate(savedInstanceState)`, read the hint synchronously and call `setTheme(R.style.Theme_JadePass_PaperTea)` when hint is `PAPER_TEA` (otherwise `Theme.JadePass`); after `super` and before `setContent`, set `window.setBackgroundDrawable(ColorDrawable(resolvedBgColor))` early. Also update the window background when `state.display.themeMode` changes in-app (e.g., `SideEffect`/effect on theme mode) so the window behind Compose matches during theme switches. Keep `enableEdgeToEdge()` and existing `WindowCompat` insets controller.
4. **Honest API-31+ starting-window limitation:** on Android 12+ the system starting window/system splash is created by the platform from the manifest theme before app code runs; the in-app Paper Tea theme is applied in `onCreate` (window background + Compose content) and in `Theme.JadePass.PaperTea` for the activity window. Verify cold start on API 30 QA AVD (`emulator-5556`) for all four combinations; if an API 31+ emulator/device is available, check additional behavior and document any residual system-splash frame honestly in `docs/qa/rc11/RELEASE.md` (do not claim full elimination on unverified APIs; adding `androidx.core:core-splashscreen` is out of scope).
5. Do not change theme names, manifest, or Compose palette colors; keep C1.3 widget theme choice consistent with the same hint (see C1.3).

**Acceptance criteria (all four combinations verified on `emulator-5556` with `cmd uimode night no|yes`):**
- **Default Night Market (fresh install / no hint) + system-light:** cold start shows dark window/background (no bright cream/white flash); matches rc10 default behavior.
- **Default Night Market + system-dark:** cold start shows dark window/background (no flash).
- **Paper Tea selected (hint written; cold start/relaunch) + system-light:** cold start shows light `#F6F3EC` window/background (no dark flash).
- **Paper Tea selected + system-dark:** cold start shows light window/background (no dark flash).
- In-app theme toggle updates window background and Compose theme immediately; both themes render correctly after startup; no crash; status bar/icon contrast preserved; `Theme.JadePass` resolves; no manifest changes.
- Exact scoping of each capture (system `uiMode`, in-app theme, hint present/absent) recorded; any API 31+ limitation documented.

**Required evidence:** `c1_1_coldstart_default_systemlight.png`, `c1_1_coldstart_default_systemdark.png`, `c1_1_coldstart_papertea_systemlight.png`, `c1_1_coldstart_papertea_systemdark.png` (frame grabs/screenshots + `cmd uimode`/hint state notes), plus `c1_1_theme_toggle_notes.txt`; explanation of covered scenario(s) and any documented limitation.

---

### C1.2 — Tap targets ≥48dp / accessible alternatives + clipped horizontal strips
**Files (distributed by owner):**
- `DictionarySearchScreen.kt` (E): filter chips `heightIn(min = 44.dp)` at `:182` → `48.dp`; quick "Try:" chips (`:198-222`) have no min height (padding 4dp vertical, 11sp) → make each chip `heightIn(min = 48.dp)` (or equivalent accessible alternative) with vertical centering; convert filter chip `Row(horizontalScroll)` (`:168-194`) and quick-chip `Row(horizontalScroll)` (`:199-205`) to wrapping `FlowRow` so no chip is clipped at 360dp/1.5 or 411dp/1.0 (evidence `DEVICE_QA_2027-01.md:108`, `28/29`, `54`). Keep `displayReadings`/result rows untouched; row bookmark/clear/Aa already 48dp (`:103-114`, `:152-162`, `:325-341`).
- `BottomSheets.kt` (C): audit every clickable/selectable in the Aa sheet (`Done` `:111-121`, `SegmentedSettingRow` option boxes `:556-582`, auto-play `:236-252`, quiet mode `:264-280`) and WordGlossSheet (`Save` `:379-395`, `SmallAudioChip` `:500-520`, Done `:484-494`) — bounds ≥48×48dp; `SegmentedSettingRow` already sets `heightIn(min = 48.dp)` at `:568`; verify option labels at 360dp+1.5 are not ellipsized (adjust `maxLines`/wrapping only if QA shows truncation; keep 2×2 grid logic `:537-541`). Report audit bounds.
- `ReviewScreen.kt` (B): the city filter strip (`CityFilterStrip`, `ReviewScreen.kt:82-98`) uses `Row(horizontalScroll)` over `All due` + 5 city chips; at 360dp + 1.5 + XL only `All due`/`Hong Kong`/`Guangzhou` are visible (`40_review_revealed_360dp_fs15_xl.txt` — Beijing/Taipei/Cross-Border off-screen). Convert to wrapping `FlowRow` so all city filter chips are visible without horizontal clipping at 360dp; `ReviewFilterChip` already `heightIn(min = 48.dp)` (`:580-599`). Same strip in both empty-state (`:109`) and card state (`:315`). Keep filter callbacks (`onSetLineFilter`, `state.reviewLineFilter`).
- `XRayLabScreen.kt` (D): HK/CN audio buttons (`:222-249`) and all buttons ≥48×48dp (add `widthIn(min = 48.dp)` to compact chips); picker chips ≥48dp (`:137-146` already 58dp); convert the picker `Row(horizontalScroll)` (`:127-183`) to wrapping `FlowRow` so no picker chip is clipped at 360dp/1.5/XL (each chip `widthIn(min = 156.dp)` wraps 2 per row); trace guide (`:303-317`), undo/clear (`:383-418`) already 48dp high — verify.
- `RailHomeScreen.kt` (A): Pass/Aa 48dp already; track chip inline branch add `heightIn(min = 48.dp)` (`:144`) and keep compact branch 48dp (`:190`); metro strip boxes already `heightIn(min = 48.dp)` (`:215`) — convert the horizontal scroll strip (`:199-228`) to wrapping `FlowRow` so the 5th line (`Cross-Border`) is not clipped at 360dp; **Home Quick Lab row** (`:292-332`): at `fontScale >= 1.3f` it is a horizontal scroll of three cards with `widthIn(min = 124.dp)` (≈388dp total vs 320dp content width) so one card is clipped at 360dp/1.5 — convert to wrapping `FlowRow`/rows (or 2-column wrap) so Sound Lab, Tone Duel, and Companion cards are all fully visible without horizontal clipping; station rows (`StationRailRow` `:392-399`) ensure clickable row `heightIn(min = 48.dp)` (content already ~48dp+ with vertical padding 12dp; verify dump bounds).
- `ToneDuelScreen.kt` (D): target strip converted to `FlowRow` in XL-TD; tabs keep `heightIn(min = 48.dp)` (`:264`); verify back (`:150-159`), quiet toggle (`:170-186`), voice presets (`:229-243`), hear target (`:303-315`), next tone (`:490-505`), PackRows (`:556-580`) ≥48dp; add `heightIn(min = 48.dp)` to `PackRow` clickable if dump shows <48dp.
- `ShareCardScreen.kt` (B): filter strip wrap under P1-3; chips already `heightIn(min = 48.dp)` (`:488`); card toggle/Share PNG already 48/50dp; `CardPhraseRow` clickable height verify ≥48dp (`:446-457` add `heightIn(min = 48.dp)` if dump shows smaller).

**Acceptance criteria:**
- `uiautomator` bounds sweep at 360dp + 1.0 and 360dp + 1.5 + XL shows every interactive control in the listed screens has bounds ≥48×48dp (or documented accessible alternative).
- No clipped horizontal chip/tab strips at 360dp: **Search filter chips, Search Try chips, Review city filter strip (`All due` + all 5 cities), Share filter strip, Home city line strip (all 5 lines incl. `Cross-Border`), Home Quick Lab row (all 3 cards), Tone Duel tone tabs (all tabs incl. T4/Checked), and X-Ray picker chips** are fully visible/reachable without right-edge clipping at 360dp (wrap layouts preserve order, selection state, and callbacks; no retained scroll strip may hide chips).
- No content/logic changes to dictionary results, Aa modes, X-Ray items, Home stations, Tone Duel targets, Review cards/filters, or Share cards.

**Required evidence:** per-screen bounds dumps (`c1_2_*.txt`) incl. `c1_2_review_filter_strip_360dp_fs15.png/.txt`, `c1_2_home_quick_lab_360dp_fs15.png/.txt`, `c1_2_search_strips_360dp_fs15.png/.txt`, `c1_2_home_line_strip_360dp_fs15.png/.txt`, `c1_2_tone_tabs_360dp_fs15.png/.txt`, `c1_2_xray_picker_360dp_fs15.png/.txt` and before/after screenshots at 360dp/1.5 and 360dp/1.0; a short table of audited controls/bounds in `docs/qa/rc11/evidence/c1_2_bounds_audit.md`.

---

### C1.3 — Widget preview/theme awareness, friendly backup errors, imports/naming cleanup
**Files:** `app/src/main/kotlin/app/jadepass/widget/WordOfTheDayWidget.kt`, `app/src/main/res/layout/widget_word_of_day.xml`, new `app/src/main/res/layout/widget_word_of_day_light.xml`, `app/src/main/res/xml/widget_word_of_day_info.xml`, `app/src/main/kotlin/app/jadepass/ui/components/SettingsAttributionSheet.kt`, `app/src/main/kotlin/app/jadepass/vm/JadePassViewModel.kt`, plus import/name cleanup in files owned by other workstreams only if reported through that owner (E: `DictionarySearchScreen.kt` import ordering `:49-51`). Shares the C1.1 theme hint (`PrefsStore.kt`) in workstream F.

**Observed state (read):**
- Widget layout `widget_word_of_day.xml` hardcodes dark Night Market colors (`#14161B`, `#ECE8E1`, `#E5AC58`, `#9BA2B0`, `#3CB592`); `WordOfTheDayWidget` uses `RemoteViews(context.packageName, R.layout.widget_word_of_day)` and updates three text IDs + root click (`WordOfTheDayWidget.kt:57-64`). `widget_word_of_day_info.xml` has no `previewLayout`/`previewImage`. The app default theme is Night Market dark (`Models.kt:48`), so the existing dark widget matches the default app look.
- Backup toasts in `JadePassViewModel.kt:753-776`: `showToast("Export failed: ${it.message}")` (`:758`) and `showToast("Import failed: ${it.message}")` (`:771`) expose raw exception messages (potential file paths/SQLite internals).
- `BackupManager.kt`: input validation uses `require(...)` → `IllegalArgumentException` (`:158-210`); `importFromUri` wraps parse + IO + transaction in one `runCatching` `Result` (`:386-392`), so failures can also be `org.json.JSONException` from JSON parsing or IO/other exceptions. Branch on **exception type**, never on `message` strings.
- Unused imports observed in `SettingsAttributionSheet.kt`: `TextOverflow` (`:38`), `CityLine` (`:42`) (re-verify with compiler/grep; getValue/setValue at `:26,:29` are used by delegates and must stay).

**Approach:**
1. **Widget theme awareness (follows in-app theme, default unchanged):** keep `res/layout/widget_word_of_day.xml` as the existing **dark (Night Market)** default (matches the default app theme; no default-look change on system-light devices) and add `res/layout/widget_word_of_day_light.xml` with the **Paper Tea** light palette (bg `#FBF8F2`/`#F6F3EC`, text `#1B1E23`, muted `#585F6B`, jade `#1B6B55`, amber `#875512`); identical IDs (`widget_root`, `widget_canto`, `widget_mando`, `widget_gloss`) and structure. In `WordOfTheDayWidget.onUpdate`, choose `R.layout.widget_word_of_day_light` when `readThemeHint(context) == ThemeMode.PAPER_TEA`, else the dark layout (uses C1.1 `PrefsStore` helper; default dark if hint absent). Add a `refreshAll(context)` helper that calls `AppWidgetManager.updateAppWidget` for the widget IDs and invoke it when the in-app theme changes (`JadePassViewModel.updateDisplay` when `themeMode` changes) so the widget updates without waiting for the daily refresh. Do not change widget data/rotation logic (`:29-45`) or PendingIntent flags.
2. **Preview:** add `android:previewLayout="@layout/widget_word_of_day"` to `xml/widget_word_of_day_info.xml` (dark default layout; compileSdk 36 supports it; older launchers ignore unknown attrs). Document that the widget follows the **in-app** theme (via the UI hint), not system `uiMode`; if theme changes before the hint is written, widget defaults to dark (same as app default).
3. **Friendly backup errors:** in `JadePassViewModel.exportBackup`/`importBackup` (`:753-776`) replace raw `it.message` interpolation with fixed friendly strings, e.g. export failure → `"Couldn't export backup. Check storage space or choose another location."`; import failure → if the thrown exception type is `IllegalArgumentException` or `org.json.JSONException` (validation/parse) → `"That file doesn't look like a valid JadePass backup."`; any other exception type (e.g., IO/storage) → `"Couldn't import backup. Please check the file and try again."`. Branch on exception **types only** (never inspect/compare `it.message` text, never interpolate exception text/stack/path). Do not change `BackupManager` format/version/logic. Grep the ViewModel for other raw `it.message` toasts and fix only backup-related ones in scope; report others if outside scope.
4. **Imports/naming cleanup:** remove verified unused imports in `SettingsAttributionSheet.kt` (`:38`, `:42`) and any other unused imports in touched files (compile/lint confirmation); normalize `DictionarySearchScreen.kt:49-51` import order (`java.util.Locale` with other java imports) via owner E; keep naming minimal (no broad renames that could break tests/content IDs). Do not edit `SettingsAttributionSheet` user-facing copy/credits (About copy was owner-approved; version line already uses `BuildConfig` `:317`).
5. No widget manifest changes; no new permissions.

**Acceptance criteria:**
- Widget renders the dark layout when in-app theme is Night Market (default, and system-light or system-dark) and the light layout when in-app theme is Paper Tea; toggling in-app theme refreshes the widget; all four text IDs present and legible; tap opens app; widget preview shows the dark default layout in the widget picker (API 31+ emulator if available; otherwise document).
- Invalid import (e.g., non-JSON file via SAF) and export failure show friendly sentence(s) with no raw exception text, no `Exception`, no file path, no stack trace; successful export/import toasts unchanged. Existing `BackupManagerTest` remain green.
- `SettingsAttributionSheet.kt` compiles with unused `TextOverflow`/`CityLine` removed; `:app:compileDebugKotlin` produces no new warnings from touched files (record compiler output in evidence).

**Required evidence:** `c1_3_widget_default_dark.png/.txt`, `c1_3_widget_paper_tea_light.png/.txt` (home screen with widget added, system mode noted, in-app theme toggled), `c1_3_widget_picker.png` (if picker available), `c1_3_backup_error_copy.txt` (code excerpt/grep showing type-based branching and no `it.message` interpolation + emulator screenshot of friendly toast if triggered; otherwise log evidence + code review), compiler/lint output snippet.

---

### C2.1 — Move `audio_manifest.json` asset read off main thread, safe default, startup/audio intact
**Files:** `app/src/main/kotlin/app/jadepass/data/AudioPlayer.kt`, `app/src/main/kotlin/app/jadepass/vm/JadePassViewModel.kt` (workstream F; same owner as C1.3)

**Observed state (read):**
- `AudioClipCatalog` is loaded by `private val clipCatalog: AudioClipCatalog by lazy { loadClipCatalog() }` (`AudioPlayer.kt:170`); `loadClipCatalog()` lists `assets.list("audio")` and opens/reads `audio/audio_manifest.json` (`:196-222`), wrapped in `runCatching` with empty-list/empty-set defaults.
- `JadePassViewModel` constructs `AudioPlayer(app)` (`JadePassViewModel.kt:152`) and its initial `MutableStateFlow` reads `audioPlayer.clipCount` and `audioPlayer.clipIdCount` (`:168-172`), forcing the lazy asset read **on the main thread during ViewModel init**. `AudioPlayer.play()` (`:287-364`) also resolves via `clipCatalog` (and `assetExists()` opens an asset at `:305,:386`) synchronously on the caller (main) thread.

**Approach (design contract for implementer):**
1. Remove main-thread I/O: `AudioPlayer` must never open `assets.list("audio")` or `assets.open("audio/...")` on the main thread.
2. Add an owned background scope `CoroutineScope(SupervisorJob() + Dispatchers.IO)` (cancelled in `release()`), start async catalog load in `init` (or on first need) into a `Deferred<AudioClipCatalog>`; on any failure return the safe default `AudioClipCatalog(emptyList(), emptySet())` (same semantics as today's `runCatching` fallbacks: resolver returns `null` → existing strict TTS fallback path).
3. Expose counts without triggering I/O on the getter: e.g., `data class AudioClipCounts(val files: Int, val ids: Int)` in a `StateFlow<AudioClipCounts>` (initial `0/0` or last known) updated when catalog finishes loading; keep `clipCount`/`clipIdCount` as non-suspending read-only getters backed by loaded state (no `by lazy` forcing I/O on caller thread) or migrate callers to the flow. In `JadePassViewModel`, initialize `totalFileCount`/`totalClipIdCount` from loaded state (0/0 until loaded is acceptable; once loaded flow updates `_uiState` so About/Pass sheet `:80,323` and Tone Duel `:526-530` show `286 audio files · 312 clip IDs`). Make sure Settings sheet opened before load refreshes when state updates (it is driven by `state.totalFileCount`/`totalClipIdCount`).
4. Make `play()` async-safe while preserving its public contract:
   - Keep synchronous signature returning `token` (or `0L` if released) and set `activePlayback`/`_playingId.value = id` as today (`:299-302`) so UI state behaves identically.
   - Move catalog resolution and `assetPath` existence check into the IO scope. Valid Kotlin (guard **inside** `withContext`, because `withContext`'s block is not inline and `return@launch` inside it is rejected): `ioScope.launch { val catalog = catalogDeferred.await(); val resolved = ...; withContext(Dispatchers.Main.immediate) { if (isReleased || activePlayback?.token != token) return@withContext; /* existing ExoPlayer branch or TTS branch */ } }`. (All current callers ignore the returned token — `MainActivity.kt:225-510`, `JadePassViewModel.kt:428,1022` — but keep the return type/contract unchanged.)
   - Guard against stale async results: `stop()` (`:366-371`) already clears `activePlayback`; check token + `isReleased` before touching ExoPlayer/TTS. `stop()` while resolution is in flight must prevent delayed playback start.
   - Preserve exact behavior after resolution: asset `asset:///$resolvedAsset`, `PlaybackParameters(speed)`, `prepare()/play()`, `_endedEvents` token emission on `STATE_ENDED`, TTS fallback and notices, `release()` cancels scope + releases player/TTS.
   - Fast path: if catalog is already loaded when `play()` is called, resolution is pure map lookup; launch on IO still fine or use `catalogIfLoaded` fast path to minimize latency (don't perform disk I/O on Main either way).
5. Do not change `AudioClipCatalog` resolution semantics/keys, `audio_manifest.json`, or any clip IDs.

**Acceptance criteria:**
- Code audit / StrictMode evidence shows **no** `assets.open`/`assets.list`/manifest JSON read on the main thread during ViewModel construction, first frame, or first playback (e.g., enable debug StrictMode `detectDiskReads`/`detectDiskWrites` in a temporary emulator check or inspect logcat/StrictMode output; record how verified).
- Cold start (`am start -W`) succeeds with no ANR/crash; Home loads; About/Pass sheet shows `Version 1.0.0-rc11 (11)` and `286 audio files · 312 clip IDs` after load; Tone Duel pack row shows same counts.
- Playback works for: bundled clip in Sound Lab (airplane mode), Review reveal card Audio, Share card phrase tap (and 0.75× slow), first tap immediately after cold start (before/while catalog loads) resolves and plays the bundled `.ogg` (no wrong TTS fallback when a clip exists). Logcat shows `audio/opus` decoder, no `FATAL EXCEPTION`.
- Existing JVM tests (`AudioClipCatalogTest`, etc.) and instrumented tests pass.

**Required evidence:** `c2_1_startup_and_playback_log.txt` (commands, logcat audio/opus lines, crash count 0, StrictMode/no-main-IO observation), `c2_1_about_counts.png/.txt`, `c2_1_audio_smoke_notes.md`; code review confirmation of no main-thread asset I/O.

---

### C2.3 — Provenance schema aliases + root LICENSE inspection (verified/no-op)
**Files:** read-only `docs/provenance/audio_build_manifest.json`, `LICENSE`; record in `docs/qa/rc11/RELEASE.md` (main agent). **Do not edit provenance JSON or LICENSE** in rc11.

**Observed state (verified during planning):**
- `docs/provenance/audio_build_manifest.json` keys include `schema_version = 1`, `total_clips = 286` (line 62), `total_bytes = 3528372`, `total_clip_ids = 312` (line 4882), `total_files = 286` (line 4883); `clips` array length 286; `pica_run` object present. Schema aliases are already standardized.
- Root `LICENSE` exists with owner-approved split: code Apache-2.0; dictionary data CC BY-SA 4.0; audio pack + original app content CC BY 4.0 (lines 1–30 read during planning).

**Approach:** run read-only verification command(s) (below) and record exact output in `docs/qa/rc11/RELEASE.md` as **C2.3 verified/no-op**; no schema edits, no backfill, no byte/count changes. Optional note: 128/129 Pica entries carry `qa_status` only per existing COMPLIANCE caveat (already documented in rc10 records); leave unchanged in rc11.

**Verification command (main agent):**
`C:/Python314/python.exe -I -X utf8 -c "import json; p=json.load(open('docs/provenance/audio_build_manifest.json', encoding='utf-8')); print(p['schema_version'], p['total_clips'], p['total_clip_ids'], p['total_files'], p['total_bytes'], len(p['clips']))"`
Expected: `1 286 312 286 3528372 286` (and `git diff --exit-code docs/provenance LICENSE` → empty).

**Acceptance criteria:** command output matches; `git diff` shows zero changes under `docs/provenance/`, `LICENSE`, `app/src/main/assets/audio/`; release doc records verified/no-op.

**Required evidence:** `docs/qa/rc11/evidence/c2_3_provenance_license_check.txt` (command + output + `git diff --name-only` showing no changes) and release doc note.

---

### C4.1 — `_staging/` cleanup (deferred until after QA) + stale-docs cleanup
**Owner:** main agent (docs + post-QA cleanup). **Files:** docs listed in §3; filesystem `_staging/`.

**Observed state (read):** `_staging/` exists (~127 MB, untracked; `git status --short` clean because `.gitignore:29` already contains `_staging/`). `_staging/` contains scratch evidence/build logs/scripts (e.g., `line_01_closure/`, `build_rc10*.txt`, `connected_*.txt`, `audit_*.py`) that are not cited as committed evidence (rc10 evidence lives under `docs/qa/rc10/evidence/`).

**Approach:**
1. **Deferred deletion:** do **not** delete `_staging/` before rc11 QA evidence is captured and committed under `docs/qa/rc11/evidence/`. After QA + docs sync, main agent removes `_staging/` (and confirms it is not tracked), verifies `git status --short` clean and `git check-ignore _staging` confirms ignore rule still present. If QA is incomplete at handoff, record `_staging/` deletion as **deferred/pending** in the release doc rather than deleting prematurely.
2. **Stale-docs cleanup (truth sync):** update live docs only, preserving all historical rc10 sections:
   - New `docs/qa/rc11/RELEASE.md`: rc11 identity (`versionCode = 11`, `versionName = 1.0.0-rc11`), explicit **"LOCAL CANDIDATE — NOT UPLOADED TO PLAY"**, what changed vs rc10, observed gate/test/build/AAB outputs, emulator QA summary, deferred items (C3.1, Wave D, physical/TalkBack/BT/API matrix, store screenshot recapture pending, `_staging` status), C2.3 no-op note.
   - `docs/qa/DEVICE_QA_2027-01.md`: add an rc11 header note pointing to rc11 evidence/local candidate without rewriting rc9/rc10 rows.
   - `docs/PLAY_STORE_LISTING.md`: add rc11 release-notes draft + checklist status as local candidate (not uploaded); retain rc10/rc8/rc7 historical sections untouched; state store screenshots not recaptured (pending).
   - `docs/DEVELOPMENT_WAVE_PLAN_2027-01-01.md`: append execution-log rc11 row: Wave C subset status (C1.1/C1.2/C1.3/C2.1/C2.3(no-op)/C4.1(stale docs, staging deferred)), C3.1/Wave D excluded; candidate pointer updated.
   - `README.md` (`:1` title `1.0.0-rc10`, `:9` `versionCode 10 / 1.0.0-rc10`, `:33` "Current release candidate: 1.0.0-rc10") and `docs/DEEPSEEK_HANDOFF_2026-12-31.md` (`:7,18,109,344` current candidate/version statements): update live current-candidate/version pointers to **rc11 local candidate — not uploaded**, preserving historical rc10 build/AAB facts as labeled history (do not delete rc10 records). Also grep `docs/LOCAL_HANDOFF.md` and any other live doc for current-candidate/version statements and update equivalently.
   - `docs/ROADMAP_AND_DECISIONS.md`, `docs/COMPLIANCE_AND_QA.md`, `docs/PRIVACY_POLICY.md` / `docs/privacy-policy.html`: update only live current-candidate/version references to rc11 local candidate while preserving historical rc10 rows and without changing policy/counts; note live privacy URL remains rc10 until owner pushes/deploys (do not claim live shows rc11).
3. Never edit `docs/qa/rc10/*` historical record content; never claim rc11 is on Play.

**Acceptance criteria:** stale-doc grep for `rc10` across live docs (`README.md`, `docs/PLAY_STORE_LISTING.md`, `docs/ROADMAP_AND_DECISIONS.md`, `docs/COMPLIANCE_AND_QA.md`, `docs/DEEPSEEK_HANDOFF_2026-12-31.md`, `docs/qa/DEVICE_QA_2027-01.md`, `docs/DEVELOPMENT_WAVE_PLAN_2027-01-01.md`, `docs/LOCAL_HANDOFF.md`, privacy docs) shows only historical/labeled references and no live doc calls rc10 the current candidate (except labeled historical rows); rc11 release doc states local candidate not uploaded; `_staging/` removed after QA or explicitly recorded deferred; `git status --short` clean at handoff.

**Required evidence:** `docs/qa/rc11/evidence/c4_1_docs_grep.txt` (command + output for the live-doc files above), `git status --short` before/after, `_staging` removal/deferral note.

---

### VER-11 — Version bump `11` / `1.0.0-rc11` + verifier + About test + release docs
**Files:** `app/build.gradle.kts` (:52–53 only), `tools/verify_release_aab.py`, `app/src/androidTest/kotlin/app/jadepass/PassSettingsAboutSheetTest.kt`, plus docs in §3 (main agent).

**Observed state (read):**
- `app/build.gradle.kts:52-53`: `versionCode = 10`, `versionName = "1.0.0-rc10"`.
- `tools/verify_release_aab.py`: `EXPECTED_VERSION_CODE = 10` (line 48), `EXPECTED_VERSION_NAME = "1.0.0-rc10"` (line 49); docstring line 5 still says `10 / 1.0.0-rc10`; line 11 docstring stale `9 / 1.0.0-rc9`; manifest version check uses the EXPECTED constants (`:170-178`); comment line 198 stale `rc9 expectation`.
- `PassSettingsAboutSheetTest.kt`: asserts `"1.0.0-rc10"` / `10` with comment "Current production candidate: 1.0.0-rc10 / 10" (in `aboutBlockShowsBuildConfigVersionAndCanonicalAudioCounts` test); other tests use counts 286/312 and URL constants (unchanged).

**Approach:**
1. `app/build.gradle.kts:52-53` → `versionCode = 11`, `versionName = "1.0.0-rc11"`. No other gradle changes.
2. `tools/verify_release_aab.py` → `EXPECTED_VERSION_CODE = 11`, `EXPECTED_VERSION_NAME = "1.0.0-rc11"`; update docstring/comments to rc11 (line 5, line 11 `11 / 1.0.0-rc11`, line 198). Do not change audio/count/permission checks or logic.
3. `PassSettingsAboutSheetTest.kt` → assert `"1.0.0-rc11"` and `11`; update comment to note rc11 local candidate; keep counts/URL tests unchanged.
4. Main agent after gates/build/QA updates docs in C4.1/VER-11: rc11 local candidate not uploaded to Play; preserve historical rc10; update `docs/PLAY_STORE_LISTING.md` release notes draft/checklist (rc11 local candidate), `README.md` (`:1,:9,:33`), `docs/DEEPSEEK_HANDOFF_2026-12-31.md` (`:7,:18,:109,:344`), new `docs/qa/rc11/RELEASE.md` with actual observed AAB size/SHA-256/build timings (never invent values), `docs/qa/DEVICE_QA_2027-01.md` rc11 note, `docs/DEVELOPMENT_WAVE_PLAN_2027-01-01.md` execution log, `docs/ROADMAP_AND_DECISIONS.md` candidate pointer. Do not change `audio_manifest.json`, counts, or claim upload/publication.
5. Verify no other source hardcodes `1.0.0-rc10`/`10` (planning grep found `app/src` only in the About test; docs/tools historical references stay historical).

**Acceptance criteria:**
- `grep` shows `versionCode = 11` / `versionName = "1.0.0-rc11"` in `app/build.gradle.kts`, verifier expects 11/rc11, About test expects 11/rc11; `verify_release_aab.py` prints version 11 / 1.0.0-rc11 and passes 9/9 against the rebuilt rc11 AAB.
- Connected test `PassSettingsAboutSheetTest` passes with `Version 1.0.0-rc11 (11)` visible in Pass sheet (emulator + instrumentation).
- Docs preserve historical rc10 and state rc11 is a local candidate not yet uploaded to Play.

**Required evidence:** `grep -n` output for version strings, `verify_release_aab.py` full output (9/9 PASS), connected test XML, docs diff excerpts; release record in `docs/qa/rc11/RELEASE.md`.

---

## 6. Test / Build / QA Sequence (Main Agent Only)

> Impl subagents **do not** run gradle/emulator/git. Main agent runs the following in order after all code workstreams (A–G) are complete and file-disjoint diffs are reviewed. Exact commands mirror rc10 records (`docs/qa/rc10/RELEASE.md:38-50`). Never print secrets/keystore values.

**Step 0 — Static review:** `git status --short`; review diffs file-by-file against ownership map; confirm no files under `app/src/main/assets/**`, `docs/provenance/**`, `LICENSE`, or Room files changed; confirm JSON/resource XML well-formed.

**Step 1 — Python gates (all must pass, record output under `docs/qa/rc11/evidence/`):**
```bash
C:/Python314/python.exe tools/build_audio/check_audio_pack.py --strict
C:/Python314/python.exe -I -X utf8 tools/content_factory/lint_content_factory.py
C:/Python314/python.exe -I -X utf8 tools/content_factory/verify_kotlin_sync.py --strict-assets
C:/Python314/python.exe -I -X utf8 tools/content_factory/check_pack_drift.py
C:/Python314/python.exe -I -X utf8 tools/content_factory/check_content_manifest_sync.py
bash tools/test_preflight_check.sh
```
Expected invariants: `312/312 native Opus clips`, `286` files, `3445.7 KB` / `3,528,372 B`, `0 orphans`, `hash_mismatches=0`, lint `0 errors, 0 warnings`, `312/312 manifest IDs covered`, `307 explicit content clipIds verified`, pack drift `0`, `passed=9 failed=0` (signing gate tests). Record exact outputs (1 pre-existing untracked drift WARN in content manifest sync is expected to remain unchanged).

**Step 2 — JVM unit tests:**
```bash
./gradlew.bat :core-srs:test :core-dsp:test :feature-social:test :app:testDebugUnitTest --no-daemon
```
Baseline 96 JVM tests, 0 failures/errors/skipped (`docs/qa/rc10/RELEASE.md:38`). Any new tests for C1.3/C2.1 must be included; existing tests must stay green.

**Step 3 — Connected Compose instrumentation on API 30 emulator `emulator-5556` (AVD `ubvodx86`):**
```bash
ANDROID_SERIAL=emulator-5556 ./gradlew.bat :app:connectedDebugAndroidTest --no-daemon
```
Expect 13/13 (or more if tests added) pass, including updated `PassSettingsAboutSheetTest` (11/rc11). Record XML/console output. (If API 37 AVD is available, optional parity run as in rc10; required gate is API 30 emulator-5556 per task.)

**Step 4 — Release AAB + APK build and verifier:**
```bash
./gradlew.bat :app:bundleRelease :app:assembleRelease --no-daemon
C:/Python314/python.exe tools/verify_release_aab.py
```
Expected: `RESULT: PASS`, `checks: 9 passed, 0 failed` with version `11` / `1.0.0-rc11`; audio pack 286 `.ogg` / 3,528,372 B; signer `JADEPASS`; jarsigner exit 0. Record AAB/APK byte sizes, SHA-256, merged-manifest permissions output in `docs/qa/rc11/RELEASE.md`. Never print secrets.

**Step 5 — Emulator QA on API 30 AVD `ubvodx86` (`emulator-5556`) with rc11 release APK:**
- **Uninstall debug test package first:** Step 3 installs a debug-signed `app.jadepass`; installing the release APK over it fails with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. Run `adb -s emulator-5556 uninstall app.jadepass` (ignore "not installed"), then `adb -s emulator-5556 install -r app/build/outputs/apk/release/app-release.apk`; `pm clear app.jadepass` for clean state as needed; verify `dumpsys package app.jadepass` reports `versionName=1.0.0-rc11`, `versionCode=11`.
- Config A — 360dp + 1.5 + XL: `wm size 900x1600`, `wm density 400` (record actual effective size), `settings put system font_scale 1.5`, Aa → Reading & translation size → Extra large. Capture evidence for P1-1, P1-2, P1-3 (incl. pager viewport height + lineLabel), P1-4, P1-5, XL-TD, XL-XR, C1.2 bounds audit incl. Review city filter strip, Home Quick Lab row, X-Ray picker strip.
- Config B — 411dp + 1.0: effective `1080x1600` @ `420` dpi, `font_scale 1.0`, Aa Standard. Regression screenshots for P1-1, P1-2, P1-3 (incl. exported PNG share sheet at 411dp), P1-4, P1-5, XL-TD, XL-XR, and core flows (Home, Search, Review, Share, Onboarding).
- Config C — 360dp + 1.0: P1-6 track chip, C1.2 search/Home/Tone Duel/Review/X-Ray strips.
- C1.1 cold-start matrix: verify all four combinations via `cmd uimode night no|yes` — default Night Market (system-light + system-dark) and Paper Tea selected (system-light + system-dark); capture cold-start frames/screenshots + `uimode`/hint notes; record any API 31+ limitation (this AVD is API 30).
- C1.3 widget (in-app Night Market default + in-app Paper Tea, system mode noted; toggle refresh), backup friendly error copy (invalid import via SAF if practical or code/log evidence), C2.1 audio playback in airplane mode (Sound Lab, Review, Share; first tap soon after cold start; About counts 286/312; no fatal/crash lines).
- C2.3 verification command; C4.1 doc grep.
- Restore emulator after QA: `wm size reset`, `wm density reset`, `font_scale 1.0`, `cmd uimode night no` (restore prior state), airplane off, `svc power stayon false`; record output in evidence.

**Step 6 — Docs finalization & C4.1 cleanup:** update `docs/qa/rc11/RELEASE.md`, `docs/qa/DEVICE_QA_2027-01.md` rc11 note, `docs/PLAY_STORE_LISTING.md`, `README.md`, `docs/DEEPSEEK_HANDOFF_2026-12-31.md`, `docs/DEVELOPMENT_WAVE_PLAN_2027-01-01.md`, `docs/ROADMAP_AND_DECISIONS.md`, compliance/privacy version lines (and any other live doc found by grep, e.g., `docs/LOCAL_HANDOFF.md`); delete `_staging/` only after rc11 evidence committed (or record deferred); final `git status --short`.

**Not run by this plan/ask:** all gradle/emulator/gates commands above (planning agent does not run them; they are the implementation/QA sequence). Store screenshot recapture remains **pending owner** and is not part of rc11 gate.

---

## 7. Expert Review / Verification Checkpoints

| Checkpoint | When | Reviewer | Must verify / pass criteria |
| :--- | :--- | :--- | :--- |
| **CP-A — Plan/ownership gate** | Before any code edit | Main agent + expert reviewer | Ownership map has no file overlap; all **15** task IDs mapped (P1-1…P1-6, XL-TD, XL-XR, C1.1, C1.2, C1.3, C2.1, C2.3, C4.1, VER-11); exclusions explicit; invariants stated. |
| **CP-B — Code review gate** | After A–G report complete, before build | Expert reviewer (fresh eyes) | Diffs match acceptance per task; no audio/content/Room/Aa-semantics/excluded-source edits; no manifest/permission edits; XML/resources valid; `RubySentenceFlow` opt-in default unchanged; Theme.JadePass name kept (dark default + PaperTea style); UI theme hint isolated from DataStore keys/backup JSON; backup branching is on exception types only; no secrets printed; imports clean. |
| **CP-C — Gate/test gate** | After Steps 1–3 | Main agent | Python gates output matches expected invariants; JVM tests green (≥96); connected tests pass on API 30 `emulator-5556` including About rc11; evidence files saved. |
| **CP-D — Release artifact gate** | After Step 4 | Main agent + expert reviewer | `verify_release_aab.py` 9/9 PASS for 11/rc11; AAB size/SHA recorded; signer `JADEPASS`; audio bytes unchanged (286/3,528,372); zero network permissions; no secret leakage in logs. |
| **CP-E — Emulator QA gate** | After Step 5 | Main agent + expert reviewer | Every P1/XL task has before/after screenshot + dump showing acceptance at stated config; P0 = 0; C1.1 four-combination cold-start evidence (default dark no bright flash, Paper Tea no dark flash), C1.2 bounds/strip audit incl. Review city strip + Home Quick Lab + X-Ray picker, C1.3 widget/backup evidence, C2.1 audio evidence present; P1-3 full PNG export verified at both 411dp/1.0 and XL/1.5 with full lineLabel and pager-height/card-top bounds; any residual limitation documented (not silently waived). |
| **CP-F — Docs truth gate** | After Step 6 | Expert reviewer | rc10 historical records intact; all live docs label rc11 as local candidate **not uploaded**; rc11 not claimed live/uploaded; counts canonical (`286 audio files · 312 clip IDs`, 3,528,372 B); store screenshot recapture pending recorded; C3.1/Wave D/`_staging` status accurate; `git status --short` clean. |
| **CP-G — Handoff for upload** | End | Main agent | Owner receives rc11 local AAB path/size/hash + checklist; upload/Closed Testing remains owner-only; no agent touched Play Console or git remote. |

---

## 8. Risks, Rollback & Mitigations

| Risk | Likelihood / impact | Mitigation / rollback |
| :--- | :--- | :--- |
| **C2.1 async catalog changes playback timing/first-tap race** | Med / high | Preserve token guard + `isReleased` checks; test first tap immediately after cold start for bundled clip and TTS fallback; keep resolution logic identical; rollback = revert `AudioPlayer.kt` + `JadePassViewModel.kt` C2.1 hunks only (restore sync read if need, but then C2.1 marked deferred, not falsely claimed). Never ship audio regression; rc10 remains live candidate. |
| **P1-3 Share card restructure breaks full PNG export / header lineLabel truncation / tight vertical budget** | Med / high | Keep `captureModifier` on the fully laid-out card column; give `lineLabel` full width/wrap without ellipsis; use the compact rule (hide external hint, 20dp card padding, 6dp bar only) and record pager viewport height ≥200dp from dump; verify exported PNG at **both** 411dp/1.0 and 360dp/1.5+XL in share sheet; if export incomplete, fall back to current card structure + targeted padding/scroll tuning and record; do not alter `ShareCardExporter`/card content. |
| **P1-1/P1-5 header reorders regress 411dp/store-capture look** | Med / medium | Gate compact behavior on `fontScale`/width; keep P1-5 copy strings unchanged; capture 411dp after screenshots; revert/adjust if normal layout changes unintentionally. Store screenshots not recaptured in rc11 (pending owner), so no store asset claim. |
| **C1.1 theme hint (SharedPreferences) misses a write path or adds startup cost** | Med / medium | Write-through on every theme/display write path incl. backup restore + initial prefs sync; hint is tiny synchronous read (single string; no disk I/O beyond SharedPreferences) and isolated from DataStore/backup schema; fallback is default dark (`#14161B`, same as rc10) so worst case degrades to rc10 behavior, not a regression; test all four cold-start combos. If owner rejects any new storage hint, fallback option is resource-only dark + documented Paper Tea limitation (do not flip default to light). |
| **C1.1 API 31+ system starting window uses manifest theme** | Low / medium | Platform splash on API 31+ is created before app code; plan applies `setTheme`/window background in `onCreate` for activity content and verifies on API 30 QA AVD; any residual system-splash frame on API 31+ documented honestly, not claimed fixed. |
| **C1.2 FlowRow wrapping changes chip order/height and pushes content** | Low / low | Content scrolls (`verticalScroll` surfaces); verify all callbacks/selected states; keep 48dp and normal-scale layout where fits; revert per-file if regression. |
| **XL-TD/XL-XR FlowRow/stacked layout changes 411dp layout** | Low / low | Prefer conditional on compact/XL; verify 411dp screenshots; keep strings/content untouched. |
| **C1.3 widget theme choice diverges from app or default look changes** | Low / low | Keep dark layout as default (matches Night Market default and current widget); choose light layout only when in-app theme hint is Paper Tea; refresh widget on theme toggle; verify both in-app themes and picker preview; no data logic changes. |
| **Friendly backup copy hides actionable info** | Low / low | Use category-specific but non-technical messages branched on exception type only; successful toasts unchanged; backup tests stay green. |
| **Accidental audio/content/provenance change** | Low / critical | Ownership map forbids assets/content/provenance; gates verify 312/286/3,528,372/hash; CP-B/CP-D inspect `git diff --name-only`; any accidental change blocked before build. |
| **Docs overclaim (rc11 called uploaded/published)** | Med / medium | CP-F truth gate; explicit "local candidate — not uploaded" wording; historical rc10 sections intact. |
| **Scope creep (touching C3.1/Wave D/new features)** | Low / medium | Explicit exclusions §2.2; CP-B rejects out-of-scope diffs. |
| **Emulator config drift (size/density/font)** | Low / low | Record exact `wm size`/`wm density`/`font_scale` outputs in evidence; restore emulator after QA per previous pattern. |

**Rollback strategy:** all rc11 work is file-disjoint and commit-free until main agent commits. If a task fails acceptance or introduces regression, revert only that workstream's files to baseline `5fb6827` and either (a) fix within the same owner, or (b) mark the task deferred/waived in the rc11 release doc (with owner approval) while keeping other verified tasks. Because rc10 is already live on Closed Testing and the 14-day clock has not started, there is **no audio/content rollback required** — audio bytes, content, provenance, and Room schema are untouched by design. If rc11 cannot be verified, rc10 remains the last verified candidate.

---

## 9. Docs Truth Rules (rc11)

1. **Preserve history:** do not rewrite/delete rc10 records (`docs/qa/rc10/*`, `docs/qa/DEVICE_QA_2027-01.md` rc9/rc10 rows, `docs/PLAY_STORE_LISTING.md` rc10/rc8/rc7 sections, `docs/qa/rc9/*`, `docs/qa/rc8/*`). Add rc11 notes/sections above or alongside; mark rc10 as historical/published Closed Testing 2027-01-01 where live docs need a current pointer.
2. **rc11 status wording:** "`1.0.0-rc11` (`versionCode 11`) is a **local release candidate — not uploaded to Play**; upload/Closed Testing update is owner-only." Never say rc11 is published, live, or available to testers.
3. **Canonical counts:** always **"286 audio files · 312 clip IDs"** and **3,528,372 B**; audio/content/provenance unchanged from rc10; no claim of new audio, retakes, or content edits in rc11.
4. **Only observed facts:** every gate/test/build/emulator claim cites pasted command output or evidence file under `docs/qa/rc11/evidence/`; do not pre-fill AAB size/SHA-256 or pass results before the command runs; mark anything not run as PENDING/NOT RUN.
5. **Store screenshots:** rc11 does not recapture `docs/play_store/` or `docs/qa/rc9/captures/`; record store screenshot recapture as **pending owner** and note existing assets are rc10-era.
6. **Deferred items labeled:** C3.1 per-syllable Lines 2–5, ALL Wave D, physical-device/TalkBack/Bluetooth/API 26–36 matrix, TTS fallback, `_staging/` removal (if not yet performed) explicitly listed as NOT DONE / DEFERRED.
7. **Privacy/listing docs:** update only version/current-candidate references; do not alter policy substance or claims about zero permissions/zero collection; note live privacy URL remains rc10 until owner pushes/deploys.
8. **Evidence location:** rc11 evidence lives under `docs/qa/rc11/evidence/` (never `_staging/`); no secrets/keystore values anywhere.

---


## 10. Task Checklist

| ID | Task | Owner workstream | Files (primary) | Status |
| :--- | :--- | :--- | :--- | :--- |
| **P1-1** | Home header/brand + Continue Episode 02 position at 360dp + 1.5 + XL | A | `RailHomeScreen.kt` | [x] **DONE — PASS on final build:** ScrollView `[0,60][900,1277]`, CTA clickable `[50,480][850,1265]` (12px inside; full rounded border visible); text all visible; 411dp/1.0 inline header unchanged. Evidence `p1_1_home_360dp_fs15_xl_fixed.png/.xml`. |
| **P1-2** | Review revealed answer/meaning below fold/clipped at 360dp + 1.5 + XL | B | `ReviewScreen.kt` | [x] **DONE — emulator QA PASS** (XL answer/meaning fully inside; 411dp second-card reveal captured); `p1_2_review_*_final_rebuild.*` |
| **P1-3** | Share card preview clipped/cramped at 411dp/360dp/XL; preserve Meaning + pill; full PNG export | B | `ShareCardScreen.kt` | [x] **DONE — emulator QA PASS** (XL rest viewport 236.8dp; 411dp scrolled + exported PNG 974×1241; 360dp/1.0 rest/scrolled; long labels full; XL PNG 800×1134); `p1_3_*_final_rebuild.*` |
| **P1-4** | Aa Reading-only preview ellipsis at 360dp + 1.5 | C | `BottomSheets.kt` | [x] **DONE — emulator QA PASS** (all four syllables wrap, no ellipsis; Both/411dp unchanged); `p1_4_aa_*` |
| **P1-5** | Onboarding brand row wrap + Aa scrolls out of view at 360dp + 1.5 | A | `OnboardingScreen.kt` | [x] **DONE — emulator QA PASS** (brand unbroken; fixed Aa stays visible while scrolling); `p1_5_onboard_*` |
| **P1-6** | Home track chip Cantonese/Mandarin wrap at 360dp default 1.0 | A | `RailHomeScreen.kt` | [x] **DONE — emulator QA PASS** (single-line 320×48dp across tracks); `p1_6_home_360dp_fs10_final_rebuild.*` |
| **XL-TD** | Tone Duel subtitle truncation + clipped third tone tab at 360dp + 1.5 + XL | D | `ToneDuelScreen.kt` | [x] **DONE — emulator QA PASS:** full subtitle, 7 wrapped 48dp tabs, no horizontal clipping; T5/T6/Checked below fold at rest but reachable by vertical scroll; T3 tap captured on final build (`試 si3 · try / test`, `Pitch contour pad for T3 Mid (33)`); `xl_td_*_final.*` |
| **XL-XR** | X-Ray subtitle/top layout/roles at 360dp + 1.5 + XL | D | `XRayLabScreen.kt` | [x] **DONE — emulator QA PASS**; `xl_xr_*` |
| **C1.1** | Theme-matched splash/window background | F | `values/themes.xml`, `values/colors.xml`, `values-v31/themes.xml`, `MainActivity.kt`, `PrefsStore.kt` | [x] **DONE — code + four-combination early-frame cold starts PASS on rebuild 3 (C1.1 code unchanged in final build)** (default dark/light `#14161B`; Paper Tea dark/light `#F6F3EC`); `c1_1_*`; early-frame caveat |
| **C1.2** | ≥48dp tap targets/alternatives + clipped horizontal strips | A, B, C, D, E | UI screen/component files | [x] **DONE — emulator QA PASS + bounds audit** incl. 360dp/1.0 sweep; `c1_2_bounds_audit.md`, `c1_2_*` |
| **C1.3** | Widget preview/theme awareness + friendly backup errors + imports cleanup | F (+E import order) | `WordOfTheDayWidget.kt`, widget layouts/info, `SettingsAttributionSheet.kt`, `JadePassViewModel.kt` | [~] **CODE/STATIC PASS; runtime widget + backup picker UI not exercised:** friendly type-branched copy, theme-hint layout, refresh hook, previewLayout, imports cleanup implemented; compile/unit gates pass; `c1_3_backup_error_copy.txt`, `c1_3_static_verification.txt` |
| **C2.1** | Move `audio_manifest.json` read off main thread with safe default, audio intact | F | `AudioPlayer.kt`, `JadePassViewModel.kt` | [x] **DONE — code audit + final-build emulator PASS:** off-main Deferred/StateFlow, token guards; final cold start 3631ms at 360dp+XL, no crash/ANR; final About `Version 1.0.0-rc11 (11)` + 286/312 counts; final Review/Share audio/opus logcat no TTS; `c2_1_cold_start_final_build.txt`, `c2_1_review_audio_logcat_final_build.txt`, `c2_1_share_audio_logcat_final_build.txt`, `c2_1_about_counts_360dp_fs15_final.*`; no direct StrictMode capture |
| **C2.3** | Inspect provenance aliases + root LICENSE; record verified/no-op | Main (read-only) | `docs/provenance/audio_build_manifest.json`, `LICENSE` | [x] **DONE — verified/no-op:** `1 286 312 286 3528372 286`; `git diff --exit-code docs/provenance LICENSE` exit 0; `c2_3_provenance_license_check.txt` |
| **C4.1** | Stale-docs cleanup; `_staging/` deletion | Main | live docs; `_staging/` | [x] **DONE:** live docs resynced to final rc11 truth preserving rc10/rc9/rc8 history; `_staging/` removed; `c4_1_cleanup_result.txt`, `c4_1_docs_grep.txt`; C3.1/Wave D remain deferred |
| **VER-11** | Version bump 11 / 1.0.0-rc11; verifier + About test; rc11 local candidate docs preserving rc10 | G + Main | `app/build.gradle.kts:52-53`, `tools/verify_release_aab.py`, `PassSettingsAboutSheetTest.kt`, docs | [x] **DONE — PASS:** version 11/rc11; verifier 9/9 PASS on final AAB `53,678,587` B SHA `ced03963…c052`; 96 JVM tests PASS; **connected instrumentation 13/13 PASS on API 30 `ubvodx86`** incl. About rc11 assertions (`connected_api30_rc11_13of13.xml`); rc11 committed `8a9dfe6`, GitHub Actions CI success, **published on Play Closed Testing 2027-01-02** (`Released on Jan 2 12:23 AM`, available to selected testers; rc10 superseded), Internal app sharing uploaded 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; link not stored); store listing copy + screenshots submitted for review 2027-01-02 |

*Final checklist status after the P1-1 compact-spacing fix, rebuild, connected-test rerun, and final emulator QA/evidence update. Observed commands and evidence pointers are in `docs/qa/rc11/RELEASE.md`, `docs/qa/rc11/EMULATOR_QA_2027-01-01.md`, and §11 below.*

---

## 11. Execution Status (rc11 published on Closed Testing 2027-01-02 — final build, 2027-01-01)

> **Release state:** **`1.0.0-rc11` (`versionCode 11`) is published on Play Closed Testing – Alpha 2027-01-02** — Play Console shows `Available to selected testers · 1 version code · Released on Jan 2 12:23 AM`, Active, 178 countries/regions; **rc10 is superseded**. rc11 is committed as `8a9dfe6` on `origin/main` (GitHub Actions CI run `53249614320` success, 3m39s; Pages deployment succeeded), and uploaded to Internal app sharing 2027-01-01 11:57 PM (version name `1.0.0-rc11`; expires 2027-03-02 11:57 PM; unique share link not stored in repo). Local store assets refreshed/committed `afe6e94`; Play Console Main store listing full description + 8 refreshed phone screenshots submitted for review 2027-01-02 (`2 changes sent for review`; `Changes in review`). Final artifacts on disk (read-only `hashlib` + verifier run): AAB `app/build/outputs/bundle/release/app-release.aab` **`53,678,587` bytes**, SHA-256 `ced03963fab4fb7c15d426c8b1e3c7e64fb836d1e88384ee2bd36b8f4dc3c052`; release APK `app/build/outputs/apk/release/app-release.apk` **`54,899,145` bytes**, SHA-256 `5229cb1998e04a5424cb86aad22741b2311b85499f88294b236cb7c0f53ce01c`. `tools/verify_release_aab.py`: exit 0, `RESULT: PASS`, 9/9 checks. **Live Play state:** Closed Testing has **rc11 (`versionCode 11`) available to selected testers** (`Released on Jan 2 12:23 AM`); `JadePass Testing` list has 3 users; **14-day clock not started**; store listing changes are in review. Baseline `5fb6827`. Historical rc10 record: `docs/qa/rc10/RELEASE.md`. Full release record: `docs/qa/rc11/RELEASE.md`.

| Area | Observed rc11 result (final build, APK `5229cb19…`) | Evidence |
| :--- | :--- | :--- |
| **P1-1** | **PASS:** CTA clickable `[50,480][850,1265]` inside ScrollView `[0,60][900,1277]` with 12px margin; brand/line/Pass/track chip visible; 411dp/1.0 unchanged. | `p1_1_home_360dp_fs15_xl_fixed.png/.xml`, `p1_1_home_411dp_fs10_final_rebuild.*`; `EMULATOR_QA_2027-01-01.md` |
| **P1-2, P1-3, P1-4, P1-5, P1-6, XL-XR** | **PASS** (P1-2 XL+411dp; P1-3 XL+411dp+360dp/1.0+long labels+PNG exports; P1-4/P1-5/P1-6/XL-XR verified). | `docs/qa/rc11/RELEASE.md` §2; `docs/qa/rc11/evidence/` |
| **XL-TD** | **PASS:** full subtitle, 7 wrapped 48dp tabs, no horizontal clipping; T5/T6/Checked reachable by vertical scroll; T3 tap captured on final build. | `xl_td_360dp_fs15_final.*`, `xl_td_t3_selected_360dp_fs15_final.*`, `xl_td_t3_selected_scrolled_360dp_fs15_final.*` |
| **C1.1** | **PASS (early-frame, rebuild 3; code unchanged final):** four cold-start combinations default/Paper Tea × system light/dark corner RGB match `#14161B`/`#F6F3EC`; not frame-exact splash; API 31+ not exercised. | `c1_1_coldstart_notes.txt`, `c1_1_coldstart_*` |
| **C1.2** | **PASS:** bounds audit + 360dp/1.0 sweep; controls ≥48dp; wrapping strips no right-edge clipping. | `c1_2_bounds_audit.md`, `c1_2_*` |
| **C1.3** | **CODE/STATIC PASS; runtime widget + backup picker UI not exercised.** | `c1_3_backup_error_copy.txt`, `c1_3_static_verification.txt` |
| **C2.1** | **PASS (final build):** off-main catalog load + StateFlow counts; final cold start 3631ms; final About 286/312; final Review/Share audio/opus logs no TTS; no direct StrictMode capture. | `c2_1_cold_start_final_build.txt`, `c2_1_review_audio_logcat_final_build.txt`, `c2_1_share_audio_logcat_final_build.txt`, `c2_1_about_counts_360dp_fs15_final.*` |
| **C2.3** | **PASS — verified/no-op:** provenance `1 286 312 286 3528372 286`, `git diff --exit-code docs/provenance LICENSE` exit 0; no edits. | `c2_3_provenance_license_check.txt` |
| **C4.1** | **PASS:** docs resynced to final rc11 truth preserving rc10 history; `_staging/` removed. | `c4_1_cleanup_result.txt`, `c4_1_docs_grep.txt` |
| **VER-11** | **PASS:** version 11/rc11; verifier 9/9 PASS on final AAB; 96 JVM tests PASS; connected instrumentation **13/13 PASS on API 30 `ubvodx86`** incl. About rc11 assertions. | `connected_api30_rc11_13of13.xml`; `docs/qa/rc11/RELEASE.md` §3 |
| **Gates / tests** | **PASS:** audio pack 312/312 (3445.7 KB, 0 orphans/mismatches), sync 312/312 across 286, lint 0/0, pack drift 0, content↔manifest sync OK, preflight tests 9/9, Gradle unit+release build exit 0, AAB verify 9/9. | `docs/qa/rc11/RELEASE.md` §3 |
| **Deferred / pending** | C3.1 per-syllable Lines 2–5 **deferred**; all Wave D **pending post-launch**; physical-device/TalkBack/Bluetooth/API 26–36 matrix/TTS fallback **pending**; C1.3 widget/backup runtime UI, C1.1 frame-exact/API31+, C2.1 StrictMode capture **not exercised**; rc11 store screenshots **recaptured 2027-01-02** (`docs/qa/rc11/captures/` → 10 verified assets in `docs/play_store/`, committed `afe6e94`), uploaded to Play Console Main store listing with updated full description and **submitted for review 2027-01-02** (`2 changes sent for review`; `Changes in review`); rc11 **published on Closed Testing 2027-01-02** (`Released on Jan 2 12:23 AM`, available to selected testers); GitHub Actions CI **PASS** (run `53249614320`, commit `8a9dfe6`). | `docs/qa/rc11/RELEASE.md` §7 |
