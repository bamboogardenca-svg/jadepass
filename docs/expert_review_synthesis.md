# Multi-Agent Expert Review Synthesis (`JadePass` / `玉通`)

Three independent specialist agents reviewed `design_proposal.md` v1.0:
1. **Mandarin & Cantonese Applied Linguist / SLA Curriculum Designer**
2. **Principal Mobile Product Designer & Behavioral Retention Strategist**
3. **Staff Android / Kotlin / Jetpack Compose Architect & Open-Source Licensing Auditor**

> **Executive Verdict:** All three reviewers validated the **core market whitespace** (English-first Hong Kong Cantonese + seamless Mandarin **Bridge Mode**), the **anti-guilt weekly habit loop**, and the **offline-first no-account stance**. However, all three caught **serious contradictions and Day-1 traps** that would have sunk Phase 1 if built as originally drafted. Every critical catch below has been folded into **`design_proposal.md` v2.0**.

---

## 1. Unanimous Blockers (Caught by All 3 Reviewers)

| # | Blocker | Why It Would Have Failed | Resolution in v2.0 |
| :- | :--- | :--- | :--- |
| **1** | **Phase 1 Android System TTS Contradiction** | §2 warned Android TTS mangles Cantonese, yet §7 recommended shipping Phase 1 on it. Stock ROMs often lack `zh-HK`, silently read Traditional in Mandarin, and butcher colloquial glyphs (`咗/嘅/啲/喺/冇`), `變調`, and polyphones. | **Invert audio priority:** Ship **pre-recorded human native OGG/Opus clips (~3–8 MB)** for the entire Phase 1 starter unit & L0 drills. Reserve System TTS strictly for labeled fallback on user-mined dictionary lookups. |
| **2** | **SenseVoice Misframed as a Tone Grader + Dangerous "Amber Homophones"** | SenseVoice is a contextual ASR model whose LM *autocorrects* wrong tones — it cannot score tones/GOP. Marking tone-different *near*-homophones (`買 mǎi` vs `賣 mài`, `八 baat3` vs `霸 baa3`) as "amber / close enough" actively fossilizes tonal errors. | Position SenseVoice strictly for **rough lexical comprehension checks** (not tone accuracy). True same-syllable-and-tone homophones = **green**; wrong tone/aspiration/coda = **error**. |
| **3** | **Color-Only Tone Coding & Dark-Mode Halation** | Red-green CVD (~8% of males) breaks 6-hue Cantonese coding. Worse, mapping Colors 1–4 to Tone *Numbers* 1–4 fails acoustically (Mando T3 `214` ≠ Canto T3 `33`; Mando T4 `51` ≠ Canto T4 `21`). Bright neon glow on dense Traditional CJK causes eye fatigue. | Map colors to **acoustic pitch contour/height**, use an optional **Okabe-Ito colorblind-safe palette**, always pair with **non-color cues** (`¹–⁶` / contour marks / underlines), and keep reading surfaces **matte & glow-free**. |
| **4** | **Phase 1 Severe Scope Creep** | Draft Phase 1 tried to build 6 apps at once (throwaway 50-word dictionary, panning canvas map, unverified stroke-quiz engine, dual repainting themes, premature radar chart, 4+ lesson engines). | Cut ruthlessly to **one unforgettable core loop**: 15s Tea House onboarding → 5-episode L1 story arc + L0 ear drills → thumb-zone Switchboard → human audio → Quiet Mode → FSRS-6 review → Shareable Bridge Card PNG. |
| **5** | **Uncurated Open-Data Quality Traps** | `Make Me a Hanzi` teaches fake etymologies & omits HK glyphs; `shenzhen-strokes` is brand-new/unverified + PRC stroke order; *Ham Baang Laang* is kids' picture books; `Tatoeba` is translationese; raw `Cifu` top-300 is swamped by fillers; `OpenCC` creates broken Cantonese-Simplified hybrids. | Audit/curate every dataset before exposing it; stop X-Ray at **phono-semantic (`形聲字`)** level; quarantine *Ham Baang Laang* as an optional beginner picture shelf; curate L0–L3 by hand; split into **3 script profiles** (`CN`, `TW`, `HK`) and lock `簡` out of colloquial HK Cantonese. |

---

## 2. Domain-Specific Critical Catches

### A. Linguistics & SLA Pedagogy
- **Missing Cantonese phonology pillars:**
  - **Changed tones (`變調`):** Everyday shifts like `碟 dip6*2`, `女 neoi5*2`, `糖 tong4*2`, `檯 toi4*2`, `袋 doi6*2`, `橙 caang2`.
  - **Lazy pronunciation (`懶音`):** `n- → l-` (`你 lei5`, `男 laam4`), `ng- → Ø`, `-ng → -n` (`香港`), `-k → -t` (`百 baat3`), `gw-/kw- → g-/k-` — teach *recognition* from Day 1 while modeling standard HK output.
  - **Checked tones (`-p/-t/-k`):** Short (~80–120 ms) unreleased stops; need duration/energy grading & ear training, plus note on traditional `7/8/9` numbering.
- **Missing Mandarin phonology rules:** Half-third tone (`21`, more common than full `214`), `3+3 → 2+3`, `不`/`一` sandhi, neutral tone pitch assimilation, **display Pinyin with diacritics (`mā`) not numbers**, and pick *one* default standard (Mainland *Putonghua* vs Taiwan *Guoyu*) with explicit regional tags (`垃圾`, `星期`, `法國`, `和`).
- **Bridge Mode is *triglossia* + grammar, not word swaps:** Separate **Spoken Mandarin ↔ Standard Written Chinese ↔ Spoken HK Cantonese**. Teach structural shifts (`我畀本書你` double-object flip, `我高過你` comparative, `你行先` / `食多啲` postverbal adverbs, `畀` passive, `唔/冇/未` negation split) and high-frequency false friends (`走`, `行`, `平`, `凍`, `細`, `唔該` vs `多謝`). Fix particle bug: remove `嗎` from spoken Cantonese (use `咩 me1` / `呀 aa4` / `係咪`).
- **X-Ray fake etymology trap:** ~80% of Hanzi are **phono-semantic (`形聲字`)** — `湖` is `氵` (water) + phonetic `胡` (`hú`/`wu4`), NOT "ancient moon water"! Also `Make Me a Hanzi` mislabels `⺼` (`肉` flesh) as `月` (moon), and `示`/`衣` and left/right `阝`.
- **Romanization interference & polyphone fading:** Never force Pinyin + Jyutping side-by-side on Day-1 beginners (`j` is `[tɕ]` in Pinyin vs `[j]` "y" in Jyutping!). Key FSRS ruby fading to `(word_in_context, reading)`, never bare Hanzi (`好 hǎo` ≠ `愛好 àihào`).
- **Slang tagging & SLA balance:** Tag slang by region (`超讚` = TW, `世一` = HK, `躺平` = CN, `Chur` = HK-EN). Use multi-talker HVPT bisyllabic tone pairs in L0 and add optional free-output prompts.
- **Chinese brand nuance (`玉通`):** Native ears hear `X通` as courier (`申通/圓通/中通`), transit card (`八達通`), or telecom (`聯通`). Works well with transit-pass lore, but sanity-check with 5–10 native HK/TW/CN young adults.

### B. UX, Product & Retention
- **`JadePass` battle-pass baggage:** Heavy mobile gamers associate "Jade Pass" with F2P monetization/season passes (*Jade Hand*, *Murim Gaeup*, *TangLuck*), and it doesn't signal *language learning* on the Play Store. **Fix:** Either rebrand English name (e.g., *JadeLine*, *NightLine*, *BridgeHK*) OR pair *JadePass* with an unmistakable MTR-card icon + *"Cantonese & Mandarin"* subtitle. **Lead Play Store wedge with Cantonese + Mandarin Bridge**, not crowded generic Mandarin.
- **1-Tap "Quiet / Ear-Only Mode":** Crucial for commuters, students, and bedtime study — swaps speaking/pitch drills silently for ear-training with zero penalty. Defer `RECORD_AUDIO` prompt until first voluntary mic tap.
- **Fix top-corner control overload:** 5 competing controls in the thumb dead zone is brutal. Put the `Mando | Canto | Bridge` Switchboard in the **bottom thumb zone** (defined explicitly as a **non-destructive peek lens**), and tuck `繁/简`, tone colors, and romanization fading into a clean `Aa` bottom sheet.
- **Fix Day 1–7 pacing & retention:**
  - **15-second interactive onboarding** (*1 intent pick → playable Tea House order + 1 Bridge Morph → optional 5/7 rhythm*).
  - **1–2 mechanics per 2–3 min node** (avoid 5-mechanic whiplash).
  - **5-episode micro-story arc** with light cliffhangers so motivated learners don't exhaust 40–60 words on Day 2.
  - **Kill empty XP & premature Fluency Radar** (radar unlocks after 50+ reviews; Day 1 shows *"You can read X% of a Cha Chaan Teng menu!"*).
  - **Tie earned stamps to cosmetic atmosphere unlocks** (lo-fi streetscapes, Smartcard skins).
  - **Add 100% offline Shareable Bridge Cards (PNG)** via Android share sheet for organic TikTok/IG/Discord growth.
- **TalkBack & CJK font hygiene:** Replace Phase 1 canvas Metro Map with a stylized **Transit Line Station Card Rail** (instant TalkBack support, 1/5th the build time). Bundle region-correct `Noto Sans CJK` subsets, test at `360dp` + `fontScale = 1.5f`, and configure `TtsSpan` locales.

### C. Android Architecture, DSP & Open-Source Licensing
- **3 Strictly Separate SQLite Databases (No Shared DB, No SQLite `ATTACH`):**
  1. `dictionary.db` (read-only, CC BY-SA 4.0 open-data pack — prevents ShareAlike contamination & replaces atomically).
  2. `curriculum.db` (read-only, original/CC BY 4.0 lessons, Bridge notes, mnemonics — references dictionary via immutable `entry_uid` keys defined Day 1).
  3. `user_data.db` (read-write, tiny, Auto Backup + SAF JSON export, strict forward-only Room migrations + `MigrationTestHelper`).
- **Room 2.7+ + `androidx.sqlite:sqlite-bundled`:** Stock `minSdk 26` SQLite 3.18.2 lacks reliable FTS5/trigram, and default `unicode61` fails on unsegmented CJK and 1–2 char lookups. Use bundled SQLite 3.45+ with pre-tokenized **unigram + bigram** FTS5 shadow columns, exact B-tree Hanzi indexes, and compact toneless Romanization columns (`ü/v` normalized).
- **Auto Backup 25 MB Quota Trap:** Exclude `dictionary.db`, `curriculum.db`, models, and cached audio via `data_extraction_rules.xml` & `backup_rules.xml` on **Day 1**, and move **SAF JSON export/import** up from Phase 3 to Phase 1/early Phase 2.
- **Audio, DSP & Play Compliance:**
  - **`SoundPool`** (<3 s / <1 MB PCM word clips) + **single `Media3 ExoPlayer`** (stories with `0.75x–1.25x` pitch-preserving speed) + `AudioTrack` (raw TTS PCM only). Add `<queries>` TTS intent in Manifest.
  - **MPM (McLeod Pitch Method)** instead of raw YIN (avoids creaky-voice octave jumps) over `VOICE_RECOGNITION` 16 kHz mono PCM, log-semitone Chao calibration + DTW, energy/duration grading for `-p/-t/-k`.
  - **Model-weight & phonemizer licensing:** `sherpa-onnx` is Apache 2.0, **but** SenseVoice / `WenetSpeech-Yue` / Piper voice weights have separate terms (audit for commercial/NC restrictions!) and avoid bundling **GPLv3 `espeak-ng`**.
  - **16 KB ELF page alignment** (Google Play API 35+ mandate), `arm64-v8a` only, **Play Asset Delivery** for ~200+ MB model weights, RAM check + lazy unload.
  - **`FSRS-Kotlin` guardrails:** Audit FSRS-6 (21 params), store **UTC epoch millis** (never `LocalDateTime`), write **golden-vector JUnit tests** vs `fsrs-rs`/`py-fsrs`, persist **append-only `ReviewLog`**.
  - **Custom single-node `RubyParagraph`** (`TextMeasurer` + punctuation hanging + cached hit-test rects, NOT `FlowRow { Column }`). Pre-bake neon glows instead of live `Modifier.blur()`.
  - **Pragmatic modularization:** Start with **2–3 Gradle modules** (`:app` + pure-JVM `:core:srs`, optional `:core:dsp`) instead of 6.
  - **Build-time Python pipeline:** Pin dataset commits + SHA-256, output deterministic `manifest.json`, block unverified licenses (`Cifu`, chosen `HSK 3.0` repo), verify `Ham Baang Laang` art/audio license and `Tatoeba` per-sentence licenses, include an **in-app OSS & Data Attribution screen** via `aboutlibraries`.
  - **Trade dress note:** Avoid circular smartcard icon design too close to HK's **Octopus (`八達通`)**.

---

## 3. Open Decisions Requiring Your Sign-Off Before Scaffolding

1. **English Brand Name:** Keep **`JadePass`** (paired with *"Cantonese & Mandarin"* subtitle + rectangular MTR-card icon), or switch to a battle-pass-free English name (e.g., **`JadeLine`**, **`NightLine`**, or **`Yutong`**)?
2. **Play Store Wedge:** Lead positioning explicitly with **HK Cantonese + Mandarin Bridge** (recommended blue-ocean hook)?
3. **Default Mandarin Standard:** **Mainland Putonghua** (matches HSK 3.0) or **Taiwan Guoyu** (shares Traditional script naturally with HK Cantonese)?
4. **Phase 1 Scope Confirmation:** Confirm the **sharpened Phase 1 MVP** (5-episode Tea House story arc + human Opus audio + Switchboard peek lens + `RubyParagraph` + Quiet Mode + FSRS-6 + Shareable Bridge Card PNG + 3-DB schema), deferring full dictionary, `shenzhen-strokes` quizzes, Pitch Karaoke, and `sherpa-onnx` to Phases 2–3.
