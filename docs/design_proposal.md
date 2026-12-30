# Project Proposal v2.0: Dual Cantonese & Mandarin Learning App (Android)

> **Status:** Revised post-expert review (see [expert_review_synthesis.md](file:///home/antigravity/.gemini/jetski/brain/v1/default/jetski_remote_agents_3p_devbox/97e34e56-0eb8-4f09-8839-3e4fef480c5d/expert_review_synthesis.md)).
> **Working Vision:** An offline-first, high-retention Android app (Kotlin + Jetpack Compose) that turns learning **HK Cantonese (廣東話)** and **Mandarin (普通話 / 國語)** — and **bridging between them** — into an atmospheric, witty, *genuinely addictive* daily world for English-speaking teens and adults.

---

## 1. Competitive Landscape & Strategic Wedge

### Market Comparison

| Segment | Top Apps | Strengths | Key Gaps |
| :--- | :--- | :--- | :--- |
| **Mandarin** | HelloChinese, SuperChinese, Du Chinese, Hanly, Duolingo, Lingo Legend, Pleco | Strong beginner paths (HelloChinese), graded stories (Du Chinese), character decoding (Hanly), RPG loop (Lingo Legend), reference (Pleco) | Mandarin-only; fragmented across 3–4 apps; rigid streaks or paywalls; minimal spoken-vs-written contrast |
| **Cantonese** | ChineseSkill, Drops, Ling, Cantone, Lichi / Jyut Dictionary, Duolingo (from Mandarin) | Decent beginner drills (ChineseSkill), live pitch curve (Cantone), offline dictionaries (Lichi/Pleco) | **No English-first flagship** bridging Cantonese ↔ Mandarin; Duolingo requires knowing Mandarin first; sparse teen/adult graded immersion |

### Strategic Wedge (Play Store Positioning)
Instead of fighting Duolingo/HelloChinese head-on in the crowded generic Mandarin market, **lead with the blue-ocean hook:**
> ***"Learn Real Hong Kong Cantonese — and bridge straight to Mandarin."***
(Learners can still pick **Mandarin**, **Cantonese**, or **Both** inside the app from Day 1.)

---

## 2. Open-Source Libraries, Datasets & Licensing Compliance

All core data runs **100% offline**. *(Compliance notes below are engineering guardrails, not formal legal advice — obtain counsel sign-off before commercial release.)*

### Core Android / Kotlin Stack

| Layer | Technology | Role & Critical Guardrails | License |
| :--- | :--- | :--- | :--- |
| **Database & Search** | **Room 2.7+ + `androidx.sqlite:sqlite-bundled`** | Deterministic SQLite 3.45+ with FTS5 across `minSdk 26–36`. **Verify 16 KB ELF alignment.** Pre-tokenized Hanzi **unigram + bigram** shadow columns + compact toneless Romanization (`ü`/`v` normalized). | Apache 2.0 |
| **Spaced Repetition** | [`open-spaced-repetition/FSRS-Kotlin`](https://github.com/open-spaced-repetition/FSRS-Kotlin) | FSRS v6 (21 params). **Store UTC epoch millis** (never `LocalDateTime`). Mandatory **golden-vector JUnit tests** vs. `fsrs-rs`/`py-fsrs` + append-only `ReviewLog`. | MIT |
| **Stroke Order & Components** *(Phase 2)* | [`carr-engineering/shenzhen-strokes`](https://github.com/carr-engineering/shenzhen-strokes) behind `:core:strokes` adapter | **Gate before adopting:** verify Maven Central signing, inspect 1.2 MB vector fidelity, audit top-500 HK `粵字` (`佢/嘅/咗/啲/喺/冇/畀/睇/搵/嘢/嚟/啱/瞓/唞/𡃁`), and label **Mainland GB stroke order** vs. HK EDB. Keep **Make Me a Hanzi** fallback. | MIT code / Arphic PL (drawings) |
| **Audio Playback** | **`SoundPool`** + **single `Media3 ExoPlayer`** | `SoundPool` for <3 s / <1 MB PCM word/UI clips; single `ExoPlayer` for story audio (`0.75x–1.25x` pitch-preserving); `AudioTrack` only for raw TTS PCM. | Apache 2.0 |
| **Pitch / Tone Contour** *(Phase 2)* | Pure Kotlin **MPM (McLeod Pitch Method)** + `VOICE_RECOGNITION` 16 kHz PCM | Replaces raw YIN to resist creaky-voice octave jumps. Log-semitone **Chao 1–5** vocal calibration + DTW against **human reference curves**. Grade `-p/-t/-k` checked syllables by **duration + energy envelope + height**, not slope. | Custom |
| **Offline Speech Check** *(Phase 3)* | [`k2-fsa/sherpa-onnx`](https://github.com/k2-fsa/sherpa-onnx) + `SenseVoice` *(gated)* | `arm64-v8a` only via **Play Asset Delivery** (~200+ MB), 16 KB ELF CI check, RAM guard & lazy load/unload. **Lexical comprehension check ONLY — NOT a tone/GOP grader!** **Audit SenseVoice & `WenetSpeech-Yue` commercial license before shipping.** | Apache 2.0 engine (model license **TBD audit**) |
| **Attribution** | `aboutlibraries` + generated `manifest.json` | In-app **Data & Open-Source Attribution** screen shipped in Phase 1. | Apache 2.0 |

### Content & Linguistic Datasets (Pinned Commits + SHA-256)

| Dataset | Role | License & Mandatory Gate / Caution |
| :--- | :--- | :--- |
| **Pre-recorded Native Audio** *(Phase 1)* | **Core L0–L1 human OGG/Opus packs (~3–8 MB)** — multi-talker HK Cantonese & Mandarin | Original commissioned/licensed clips. **Never concatenate syllables to fake sentences.** |
| **CC-CEDICT** | Mandarin dictionary (Simp, Trad, Pinyin, EN) | **CC BY-SA 4.0** — keep isolated in `dictionary.db` open-data pack! Add editorial override table for neutral tone / regional readings. |
| **CC-Canto** (Pleco) | Cantonese colloquial + Jyutping readings | **CC BY-SA 3.0** (upwardly compatible with 4.0; keep both notices in `dictionary.db`). |
| **開放粵語詞典 (Kaifangcidian)** | Extra Cantonese entries | **CC BY 3.0** — audit upstream provenance for zero `words.hk` leakage. |
| **HSK 3.0 Vocabulary** | Mandarin curriculum reference | **Gate:** Confirm exact syllabus edition (2021 `GF0025` vs. 2025/2026 exam list), incremental vs. cumulative counts (`300/500/1,000`), and repo license before bundling. |
| **Cifu** (`gwinterstein/Cifu`) | HK Cantonese frequency **coverage audit** | **Gate:** Verify license. Use to *audit* coverage — **do not** sequence L1 linearly from raw frequency (dominated by particles/fillers). |
| **Make Me a Hanzi** + **Unihan** | Character decomposition / cross-refs | Separate licenses: `graphics.txt` (**Arphic PL**), `dictionary.txt` (**LGPL 3**), Unihan (**Unicode v3**). Do **not** blindly dump raw etymologies (many are dry or mislabel `⺼`/`肉` flesh as `月` moon). |
| **Ham Baang Laang (冚唪唥)** *(Phase 2)* | Optional *"Easy Picture Reader"* shelf | **CC BY 4.0** — confirm **audio & art** share CC BY 4.0. Note: **children's picture books** — keep separate from flagship teen/adult *Pocket Cinema*. |
| **Tatoeba** *(Phase 2, hand-curated)* | Extra example sentences | **CC BY 2.0 FR** — filter per-sentence license (audio differs!). Hand-curate only; skip translationese. |
| **words.hk (粵典)** | **DO NOT BUNDLE** | ⚠️ **Non-Commercial Open Data License.** Only support as optional independent user-imported file (no hotlinking, no copying glosses). |

---

## 3. Immersion, Accessibility & High-Retention Design

### A. Calm-Chrome Atmosphere ("Urban After-Dark" + "Paper Tea House")
- **Neon Night Market** (dark default *when OS prefers dark*) & **Paper Tea House** (crisp daylight mode): follow system light/dark on first launch.
- **No halation on dense Traditional CJK:** Keep neon jade/amber accents *strictly in chrome* (headers, transit badges, stamps, scene banners). Keep **reading & drill cards matte and glow-free** (`#181A20` charcoal + `#EAE6DF` soft off-white in dark mode; pre-baked textures instead of live `Modifier.blur()`).
- **Bundle region-correct `Noto Sans CJK` subsets** (HK / TC / SC) so HK Cantonese glyphs (`佢/嘅/啲/喺/𡃁`) never render as tofu or wrong regional variants.

### B. Acoustic Tone Colors (Colorblind-Safe!)
Never map colors to Tone *Numbers* 1–4 across languages (Mando T3 `214` ≠ Canto T3 `33`; Mando T4 `51` ≠ Canto T4 `21`). Map **pitch shape/height** with an optional **Okabe-Ito colorblind-safe palette**, separated from UI success/error colors, and **always paired with non-color cues** (diacritics/numbers/underlines):
- **High level (`55`):** Sky/Cyan → Mando `T1 (mā)`, Canto `T1 (si1 / dik1)`
- **Rising (`35`/`25`/`23`):** Emerald/Mint → Mando `T2 (má)`, Canto `T2 (si2)` & `T5 (si5, dotted)`
- **Mid level (`33`):** Soft Gold/Slate → Canto `T3 (si3 / baat3)`
- **Low / Dipping / Low-falling (`21(4)`/`21`/`22`):** Warm Amber → Mando `T3 (mǎ)`, Canto `T4 (si4)` & `T6 (si6 / sik6, underlined)`
- **High falling (`51`):** Vermilion → Mando `T4 (mà)`
- **Neutral (`輕聲`):** Muted Gray → Mando neutral (`dōngxi`)
- *Always display Mandarin Pinyin with **diacritics** (`mā`) visually (reserve tone numbers for Jyutping & search input).*

### C. Core UX Pillars & Signature Features
1. **15-Second Interactive Onboarding (Zero Account Wall):**
   - 1 lightweight intent pick (*HK Cantonese / Mandarin / Both*) → immediately drop into a **playable Cha Chaan Teng order** with **1 interactive Bridge Morph reveal** → optional **5-of-7 Weekly Rhythm** goal.
2. **Thumb-Zone Switchboard (`MANDO | CANTO | BRIDGE`) + `Aa` Sheet:**
   - Placed in the **bottom thumb zone** (or anchored to the active card), explicitly defined as a **non-destructive peek lens** (does not corrupt your active SRS deck).
   - Move `繁/简` (3 script profiles: **CN Simplified / TW Traditional / HK Traditional** — locking `簡` out of colloquial HK Cantonese!), tone colors, and ruby fading into a clean **`Aa` quick-settings bottom sheet**.
3. **Triglossia "Bridge Mode" (Grammar + Register, Not Just Word Swaps):**
   - Frame shifts accurately across **Spoken Mandarin ↔ Standard Written Chinese ↔ Spoken HK Cantonese**.
   - Highlight *real* structural differences (`我畀本書你` double-object flip, `我高過你` comparative, `你行先`/`食多啲` postverbal adverbs, `畀` passive, `唔/冇/未` negation) and false friends (`走`, `行`, `平`, `凍`, `細`, `唔該` vs `多謝`).
   - Show **real-world HK speech notes**: changed tones (`變調` marked `dip6*2`, `tong4*2`) and `懶音` awareness (`n→l`, `ng→Ø`, `-ng→-n`, `-k→-t`).
   - Gate dual Pinyin+Jyutping display behind opt-in **Bridge Mode** for Day-1 beginners (prevents `j` = `[tɕ]` vs `[j]` romanization clash!).
4. **Texting & Voice-Note Simulator:**
   - Real teen/adult group-chat format teaching colloquial glue and **tonally contrastive Cantonese SFPs** (`啦 laa1` vs `喇 laa3`, `嘅 ge3` vs `ge2`, `咩 me1`, `呀 aa4`, `喎 wo3` — *not* literary `嗎`!).
   - **Tag every slang card by region** (`HK`, `TW`, `CN`, `Pan-Chinese`, `HK-EN` — e.g., `世一` [HK], `超讚` [TW], `躺平` [CN], `Chur` [HK-EN]).
5. **1-Tap "Quiet / Ear-Only Mode":**
   - Built into Phase 1 — silently swaps any speaking/pitch prompt for ear-training minimal pairs or particle vibe checks with zero XP/streak penalty (essential for commutes, classrooms, and bedtime). Defer `RECORD_AUDIO` prompt until first voluntary mic tap.
6. **"X-Ray" Character Decoder *(Phono-Semantic First!)*:**
   - Over 80% of Hanzi are **phono-semantic (`形聲字`)**. Show **Type Badge** + **Semantic Radical** + **Phonetic Series** first (`湖 = 氵 water + 胡 hú/wu4` → family: `糊, 蝴, 葫, 鬍`), marking whether each card is **Real Etymology** or a **Memory Hook**. Collapsed optional breakdown warns of `⺼`/`肉` (flesh) vs `月` (moon), `示`/`衣`, and left/right `阝`.
7. **Custom Single-Node `RubyParagraph` + Context-Keyed Fading:**
   - Built with cached `TextMeasurer` layouts, **word-level grouping** (avoids Jyutping `gwaang3` width collisions), CJK hanging punctuation, single pointer hit-test map, `360dp` / `1.5x fontScale` safety, and TalkBack `TtsSpan` (`zh-HK` / `zh-CN` / `zh-TW`).
   - Key FSRS fading to **`(word_in_context, reading)`**, never bare Hanzi (`好 hǎo` ≠ `愛好 àihào`, Canto `好 hou2` ≠ `hou3`).
8. **Healthy Habits + Tangible Early Progress + Offline Shareability:**
   - **5-of-7 Weekly Rhythm Ring** + earned **Grace Days** (no guilt-spiral streaks).
   - **Day 1–7 metric:** Tangible mastery copy (*"You can read 38% of a Cha Chaan Teng menu!"*), **NOT** an empty radar chart (unlock Fluency Radar after 50+ FSRS reviews!).
   - **Cosmetic stamp rewards:** Unlock Smartcard skins & optional lo-fi streetscape ambiences (*"Rainy Mong Kok"*, *"Taipei Rooftop"*).
   - **100% Offline Shareable Bridge Cards (PNG)** via Android native share sheet (Wordle-style organic growth on TikTok/IG/Discord!).

---

## 4. Technical Architecture (Three-Database Offline-First)

```mermaid
flowchart TD
    UI["Jetpack Compose UI (Calm Night Market / Paper Tea House + RubyParagraph)"]
    VM["ViewModels + Unidirectional StateFlow"]
    subgraph Domain["Domain Layer (:core:srs + Pure Kotlin)"]
        SRS["FSRS-Kotlin v6 (UTC Epoch Millis + Append-Only ReviewLog)"]
        Session["Lesson & Bridge Peek Engine"]
        Pitch["MPM Pitch Analyzer (Phase 2, :core:dsp)"]
    end
    subgraph Data["Three Strictly Separate SQLite DBs (NO SQLite ATTACH)"]
        Dict["dictionary.db (Read-Only, CC BY-SA 4.0)\nCC-CEDICT + CC-Canto + Unigram/Bigram FTS5"]
        Curr["curriculum.db (Read-Only, Original / CC BY 4.0)\n5-Ep Stories, Bridge Shifts, Curated Mnemonics\nRefs dictionary by immutable entry_uid"]
        User["user_data.db (Read-Write, Auto Backup <25MB + SAF JSON)\nCardState, ReviewLog, Progress, RhythmDays"]
    end
    Audio["SpeechPlayer: SoundPool (<3s) + Media3 ExoPlayer (Stories) + TTS Fallback"]

    UI --> VM
    VM --> Domain
    Domain --> Data
    VM --> Audio
```

### Key Engineering Rules Locked In
1. **Never mix dictionary, curriculum, and user progress in one DB:** `dictionary.db` (CC BY-SA 4.0) and `curriculum.db` replace atomically on app updates with zero migration risk or ShareAlike contamination; `user_data.db` uses strict forward-only Room migrations + `MigrationTestHelper`. Resolve cross-DB lookups in Kotlin via immutable deterministic **`entry_uid`** keys established on **Day 1**.
2. **Auto Backup & SAF Export from Day 1:** Configure `data_extraction_rules.xml` & `backup_rules.xml` immediately to **exclude** `dictionary.db`, `curriculum.db`, audio packs, and models so Auto Backup never exceeds its **25 MB quota** and silently wipes user progress! Include manual **SAF JSON export/import**.
3. **Lean Phase 1 Modularization:** Start with **2–3 Gradle modules**: `:app` (clean package boundaries), pure-JVM `:core:srs` (fast JUnit golden-vector FSRS-6 testing), and optional `:core:dsp`. Extract `:core:audio`, `:core:strokes`, and `:feature:asr` only when Phases 2–3 earn them.
4. **Python Build Pipeline:** Pin upstream commits + SHA-256 checksums, output deterministic sorted SQLite + `manifest.json`, pre-segment Cantonese lessons/stories at build time (don't trust Mandarin `jieba`!), and fail CI on missing readings or invalid Jyutping tones.

---

## 5. Sharpened Phased Roadmap

### Phase 1 — Unforgettable Core Loop MVP (First Build)
- **2–3 modules** (`:app`, `:core:srs`), `minSdk 26`, bundled `sqlite-bundled`, 3-DB schema + immutable `entry_uid` + Auto Backup exclusions + SAF JSON export + OSS Attribution screen.
- **Calm Neon Night Market & Paper Tea House** themes (following OS setting), bundled `Noto Sans CJK` subsets, **`RubyParagraph`** (`360dp` / `1.5x fontScale` / TalkBack safe, Okabe-Ito + non-color tone cues).
- **15-second interactive onboarding** → **Transit Line Station Card Rail** (TalkBack-friendly MTR strip — no heavy canvas map yet!).
- **1 cohesive 5-episode L1 Tea House / Night Market story arc** + **L0 HVPT bisyllabic tone-pair ear drills** (multi-talker **human Opus audio**, ~3–8 MB — zero System TTS in core lessons!).
- **Thumb-zone Switchboard (`Mando | Canto | Bridge` peek lens)** + **`Aa` bottom sheet** (3 script profiles, tone cues, ruby fade).
- **Lean Lesson Player** (1–2 mechanics per 2–3 min node: Branching Texting/Dialogue Chat, Bridge Morph Tap-Reveal, Tile/Audio Check) + **1-tap Quiet Mode**.
- **FSRS-6 Review Deck** + **Day 1–7 Dashboard** (5-of-7 Weekly Rhythm Ring, *"Menu % Read"*, **Shareable Bridge Card PNG**).
- *Lightweight tap-to-peek phono-semantic character card* (curated starter set only).

### Phase 2 — Full Dictionary, Immersion Reader, Strokes & Pitch
- Build-time Python pipeline for full **`CC-CEDICT` + `CC-Canto` + verified `HSK 3.0`** `dictionary.db` (unigram/bigram FTS5 search + one-tap "Add to Deck").
- **Pocket Cinema** graded reader (original teen/adult episodes + optional *Easy Picture Reader* shelf for CC BY 4.0 *Ham Baang Laang*) with context-keyed FSRS ruby fading.
- **X-Ray Character Lab** behind `:core:strokes` adapter (after `shenzhen-strokes` HK glyph & quality audit passes; Make Me a Hanzi fallback).
- **Live Tone Duel** using **MPM** pitch contour analyzer + duration/energy grading for `-p/-t/-k` checked endings.
- **Fluency Radar** (unlocked at 50+ reviews), heatmap, & cosmetic Smartcard/ambience unlocks.

### Phase 3 — On-Device AI & Polish
- Optional Play Asset Delivery **`sherpa-onnx` SenseVoice** pack (*gated on commercial model-weight audit + 16 KB ELF CI check*, `arm64-v8a` only) for **lenient lexical comprehension checks** (exact homophones = green; tone errors never masked as amber).
- Optional vetted neural TTS pack (no GPLv3 `espeak-ng` linking!).
- **Glance Home-Screen Widget** (`WorkManager`-rotated frequent/daily word, staying under 1 MB Binder limit; trampoline-safe audio tap on API 34–36).

---

## 6. Brand Check & Final Decisions Before Scaffolding

- **Avoid `Lantern`** (collides with Lantern VPN + Dec 2026 security breach headline).
- **`JadePass` (`玉通`) caveat:** Clean in language-learning apps, *but* "Jade Pass" is used as a mobile-game battle-pass name, and native Chinese ears hear `X通` as courier/transit/telecom (`申通`/`八達通`/`聯通`). If keeping `JadePass`, pair with a **rectangular MTR-card icon** (avoid circular Octopus trade dress!) and explicit Play Store subtitle (*"JadePass: Cantonese & Mandarin"*). Test `玉通` with 5–10 native HK/TW/CN young adults. Alternative battle-pass-free English names: **`JadeLine`**, **`NightLine`**, **`Yutong`**, or **`BridgeHK`**.

### Locked Decisions (Approved for UI Mockups → Phase 1)
1. **English Brand:** **JadePass** (**玉通**) — paired with Play Store subtitle *"Cantonese & Mandarin"* and a clean **rectangular MTR-card icon** (avoiding circular Octopus trade dress).
2. **Default Mandarin Standard:** **Mainland Putonghua** (aligns directly with HSK 3.0; regional TW differences tagged inline).
3. **Current Step:** **UI Mockups First** — minimalist, modern, high-ease-of-use interactive prototype in [jadepass_ui_prototype.html](file:///home/antigravity/.gemini/jetski/brain/v1/default/jetski_remote_agents_3p_devbox/97e34e56-0eb8-4f09-8839-3e4fef480c5d/jadepass_ui_prototype.html) + brand icon concept before scaffolding Kotlin + Jetpack Compose.
