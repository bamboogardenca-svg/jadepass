# Mock UI Expert Audit Summary (`jadepass_ui_prototype.html` v1 → v2)

Three specialist auditors inspected all 1,463 lines of the initial interactive prototype:
1. **Linguistics Prototype Auditor** — verified every Hanzi, Pinyin, Jyutping, sandhi rule, script toggle, and TTS guard.
2. **UX Prototype Auditor** — audited minimalism, contrast, touch targets, colorblind cues, interactions, and Day-1 delight.
3. **Android Compose Auditor** — audited Compose translatability, `minSdk 26` constraints, Room schema readiness, and `fontScale = 1.5x` safety.

---

## Key Issues Caught & Fixed in Prototype v2.0

### 1. Linguistics & Phonology
- **Pinyin typos fixed:** `啲` (`diē` → `dī`, equiv `点/些`), `畀` (`bǐ` → `bì`, equiv `给`), `唔` (`bù` → equiv `不`, reading `wú/ńg` syllabic nasal).
- **Mandarin 3+3 sandhi added:** `给` before `你` in `给你一本书` now shows surface **`géi`** (base `gěi`) alongside `一` (`yī → yì`).
- **Putonghua `唔該` equivalent fixed:** Replaced dated northern `劳驾` with **`麻烦你` / `谢谢`** (keeping `劳驾` as a northern note).
- **Syllable-level tone coloring:** Replaced misleading whole-phrase coloring on `今晚` (`gam1 maan5` / `jīnwǎn`), `得唔得閒` (`dak1 m4 dak1 haan4`), `有空` (`yǒukòng`), and `东西` (`dōngxi`) with **per-syllable colors & cues** inside word-grouped tap targets.
- **Script vs. language decoupled:** `WORDS.sc` now stores true Simplified conversions (`得闲`, `食`, `紧`, `嘢`, `呀`) separate from `mandarinEquiv` (`有空`, `吃`, `在`, `东西`, `啊`). Wired `tw` (`TW Trad`) so all 3 script profiles actually switch text.
- **Question & register accuracy:** Fixed `得閒` literal gloss (`"get-not-get leisure"`), stopped equating A-not-A `呀` with `吗`, noted `ning4 → ling4` (`n→l` across HK speakers under ~50), added `文讀 ping4` vs `白讀 peng4` on `平`, added `m4 goi1` & `一杯冰柠檬茶，谢谢 (xièxie)` in Onboarding, noted `凍` means "cold/iced in general", and updated Share Card to `他/她/它 → 佢`.
- **Voice picker guard mirrored:** Fixed `pickBestVoice` so Mandarin never falls back to `zh-HK`/`zh-MO`/`yue`; broadened Cantonese regex to match pure `粵語`, `粤语`, `HiuGaai`, and `WanLung`; reused a single `AudioContext` and stopped speech on navigation.

### 2. UX, Minimalism & Accessibility
- **Separated `primaryTrack` from `peekLens`:** Flipping `Canto | Mando | Bridge` inside a lesson no longer mutates your `Review` deck! And Onboarding now respects **Putonghua** or **HK Cantonese** selection.
- **Fixed dead-ends & fake affordances:** Added outgoing reply bubble + **Continue** button after natural replies, stopped wrong replies from advancing the progress bar, removed spoiler badges (`Warm + Casual` / `Tone check`) before answering, removed the immersion-breaking `· 湖` snippet from Wing's chat (accessible via a clean sidebar X-Ray shortcut or inline word card), and added Play buttons on reply options & Bridge lines.
- **Removed scroll wipe & nav inconsistencies:** Preserved chat scroll position across taps, kept `Review 3` matching actual deck size, added persistent `Line | Review | Cards` bottom nav across main tabs, and added dynamic per-station rail connectors (no hardcoded `76px`).
- **WCAG AA contrast & 6-tone non-color cues:** Replaced `opacity: 0.52` on locked stations with explicit readable colors + lock glyph; darkened light-mode amber (`#8F5B14`) on Share Card & mid/low/neutral tone tokens; brightened dark coral (`#E88473`); removed `opacity-75` on FSRS intervals; added **all 6 non-color pitch cues** (tiny micro-contour glyphs that never collide with descenders or flat Hanzi strokes).
- **Screen-reader & keyboard hygiene:** Converted tappable words to `<button>`s with `focus-visible` rings, `lang="zh-HK"`/`"zh-CN"`, `aria-hidden="true"` + `visibility: hidden` on faded ruby, `role="dialog"` + Escape close on `#phoneSheet`, `aria-live="polite"` toast, and larger touch targets.
- **Sharper copy:** Replaced `"42% of a HK tea house menu"` → `"6 HK tea house drinks unlocked"`, `"100% Offline Card"` → `"LINE 01 · MK"`, `"Enter JadePass Rail →"` → `"Board Line 1 →"`, and added a quick waiter payoff (`好，凍檸茶一杯！`) on Onboarding order.

### 3. Kotlin / Jetpack Compose Handoff Blueprint (Ready for Scaffolding)
- **`RubySentenceFlow`**: Custom Compose `Layout` wrapping by syllable, binding trailing punctuation to the preceding syllable (no orphan `？`), grouping taps/highlights by `wordGroupKey`, fading readings via `graphicsLayer { alpha = 0f } + invisibleToUser()`, and drawing **all 6** contour micro-glyphs in `drawBehind`.
- **State separation**: `primaryTrack` in DataStore vs. ephemeral `peekLens` in `LessonUiState`.
- **Three-DB schema**: `dictionary.db` (CC BY-SA 4.0) + `curriculum.db` (original / CC BY 4.0) + `user_data.db` (`FsrsCardEntity`, append-only `ReviewLogEntity` keyed by immutable `entry_uid`, `track_id`, `reading_id`; Auto Backup exclusions Day 1).
- **Font & insets**: Subsetted `Noto Sans CJK` (`HK`/`TC`/`SC`) with `LocaleList` + `enableEdgeToEdge()` + `ModalBottomSheet` flat scrim (no blur on `minSdk 26`) + `fontScale >= 1.4f` 2×2 FSRS button wrap.
- **Audio & Share PNG**: Singleton `Media3 ExoPlayer` for `.opus` clips (`0.75f` speed) + `SoundPool` (`maxStreams = 4`) for chimes only; `rememberGraphicsLayer()` (`fontScale = 1f` wrapper + `ARGB_8888` copy on API 26–28) → `cacheDir/share/` + `FileProvider` (zero storage permissions).
