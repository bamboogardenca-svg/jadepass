# JadePass (`玉通`) — Master Design Detail Document v2 (Lines 1–5)

> **Status:** Complete reviewed specification (**0 Kotlin edits · 0 Gradle compiles**).
> Synthesizes **3 independent specialist reviews** across the entire 5-line universe (**Line 1 Hong Kong → Line 2 Guangzhou → Line 3 Beijing → Line 4 Taipei → Line 5 Cross-Border & Slang**), Gesture-First Audio UX, Multi-Line Architecture, and the VoxCPM2 Content Factory.
>
> **Working Rule:** Review & lock this document first, then execute **1 single compile gate per wave** (`7b` → `7c` → `8` → `9`).

---

## 1. Executive Summary & Ship-Blocking P0 Fixes

Three read-only specialist reviewers (**Linguistics & Pedagogy**, **Product UX & Curiosity**, **Principal Android Architecture & ML Pipeline**) audited all live Kotlin files and planning docs. **Total verdict:** The concept, narrative arc, and curiosity-first design are genuinely standout—and fixing the P0 items below *before* writing Lines 2–5 prevents major bugs, wasted compiles, and awkward linguistic slips.

### P0 Architectural & UX Blockers (Must Land in Wave 7b)
| # | Area | Exact Finding | Required Fix |
| :-: | :--- | :--- | :--- |
| **1** | **Audio Locale Bug** | `AudioLocale.isMandarin()` (`AudioPlayer.kt:23-39`) rejects `zh-TW` / `zh-Hant-TW` (`strictBucket("zh-TW") == null`), silently dropping every Taipei clip! | Add `zh-tw`/`zh-hant-tw` to `isMandarin()` + distinct `"cmn-tw"` bucket for catalog lookup. |
| **2** | **Audio Key Collisions** | `AudioClipCatalog` (`AudioPlayer.kt:50-65`) keys only by `(bucket to text.trim())` — identical lines spoken by `G1_uncle_bo` vs `A1`, `B1` vs `M1`, or `T1` vs `M1` silently overwrite each other. | Upgrade to 3-tier lookup: `1) clipId` (highest priority) → `2) (bucket, speakerId, text)` → `3) legacy (bucket, text)`. |
| **3** | **Day-1 Review Dump** | `JadePassViewModel.kt:89-90, 229` loads ALL `SeedContent.reviewCards` as due on Day 1. Adding Lines 2–5 would hit brand-new users with **`39` due cards** immediately! | Add `unlockEpisodeId: String?` on `ReviewCardItem`. Show only `3–4` Day-1 starter cards, auto-enroll on episode completion (preserving any card already in Room), and cap **new unseen cards/day at `8`**. |
| **4** | **28-Dot Overflow & Live `fontScale` Bug** | `ShareCardScreen.kt:264-279` draws `repeat(cards.size)` dots (`402dp` for 28 cards > `360dp`!). Line `141` locks `fontScale = 1f` on the **visible interactive card**, breaking low-vision accessibility. | Replace dots with capsule progress bar + counter (`Card 12 of 28`) + city pack filter chips. Apply `fontScale = 1f` **only during off-screen PNG export**, never on live UI. |
| **5** | **7 Hardcoded Line 1 Files** | `RailHomeScreen`, `CompanionPassScreen` (hardcodes `ep_01–05`!), `LessonChatScreen`, `SettingsAttributionSheet` (hardcodes `32 clips` & `Line 1`), `ReviewScreen`, `SoundLabScreen`, `JadePassViewModel`. | Drive every count, header, rail, stamp group, and `CompanionPass` progress bar from `CityLine` + `ContentRegistry`. Read clip count dynamically from `audioPlayer.clipCount`. |
| **6** | **TalkBack & Gesture Conflict** | Nested `combinedClickable` inside `IncomingMessageBubble` + `RubySentenceFlow` creates ambiguous double-tap-and-hold behavior; `ReviewScreen` card root `clickable` competes with Hanzi box audio. | Add `CustomAccessibilityAction`s (`"Play slowly (0.75×)"`, `"Show dictionary gloss"`), keep gesture hint visible until used once (`PrefsStore`), and wire `ReviewScreen` back-side Bridge row as playable! |
| **7** | **Room Migration Verdict** | Verified **`user_data.db` stays at `version = 1` (ZERO migration!)** | `lesson_progress(episodeId)` and `fsrs_cards(cardKey, trackId)` accept arbitrary keys. Only DataStore (`PrefsStore`) adds `autoPlayAudio` + `activeLineId`. |

---

## 2. Linguistics & Content Errata (All P0 & Key P1 Fixes Across Lines 1–5)

### Line 1 — Hong Kong (`SeedContent.kt` & `StoryContent.kt`)
- **[P0] Share Card #4 (`BILL`):** `"埋單，多謝晒！"` → **`"埋單，唔該晒！"`** (`m4 · goi1 · saai3`, service vs gift rule!).
- **[P0] `ep_03` Turn 2 Alignment:** Align Cantonese (`加一碟燒賣？`) and Mandarin (`少冰还是去冰？`) so both tracks share the same Turn 2 meaning (recommended: keep **`一碟燒賣`** hook on both tracks + update `ep03.canto.turn2Options[0]` to reply directly!).
- **[P0] `ep_04` `宜` Reading:** Mirror `citationReading = "yí", surfaceReading = "yi"` (matching `rev_pengdi`).
- **[P0] Missing `wordId` Keys:** Verify or seed `cmn_ma5`, `yue_siu2bing1`, `yue_jat1dip2`, `yue_mou5`, `yue_m4goi1`, `cmn_xie4xie5`, `yue_keoi5`, `yue_hai2`, `yue_tai2`.
- **[P1] Framing Fix:** Change `ep_01` Mandarin label `"Taipei / Shanghai Café"` → **`"HK Café (Mandarin lens)"`** (`RailHomeScreen.kt:71`, `OnboardingScreen.kt:183`).
- **[P1] `ep_05` Mando Turn 2:** Add a 2nd reply option (parity with every other episode).
- **[P1] `ep_03` Naturalness:** Add note for real HK waiter phrasing **`係咪呀？`** (`hai6 mai6 aa3?`); update `lf_1` Mando `这艘船` → `这班船`.
- **[P1] Backfill Line 1 `didYouKnow` Pills (5):** (1) why HK drops `一杯`, (2) `變調` changed tones, (3) `平 peng4 vs ping4`, (4) `唔該 vs 多謝`, (5) `AA 制` split bills.
- **[P1] Missing Line 1 Audio Reality Check:** Audit confirmed missing clips beyond Ep. 03 T2 Bridges (`不好意思！加一盘烧卖吗？` & `唔好意思！少冰定走冰？`) — also missing `ep_01` waiter replies (2), `story_night_photo` (6), `story_last_ferry` (4), and 4 Share Cards (8). Prioritize `ep_03` bridges + 2 stories in Wave 7c!

### Line 2 — Guangzhou (`CONTENT_PLAN_LINE_2_GZ.md`)
- **[P0] Share Card #5 (`ORDER FLIP`):** `一間房 ↔ 一个房间` is **not** a word-order flip! Replace with **`叫蝦餃先` (`giu3 haa1 gaau2 sin1`) ↔ `先点虾饺` (`xiān diǎn xiājiǎo`)** (`V + 先` vs `先 + V`).
- **[P0] Share Card Deduplication:** Live Line 1 already has `走冰` (`shareCards[2]`). Pivot Line 2's card to **`走辣 / 走甜 / 走蔥` (`zau2` = hold it!) vs Mandarin `走` (*walk*)**.
- **[P0] `ep_07` Turn 2:** `哇` → **`嘩`** (`waa3` standard HK/GZ).
- **[P0] `ep_10` History:** Fix reversed `埋單` / `結賬` note — **`埋單` originated in Cantonese** and spread nationwide as `买单`! Write `"喺廣州同香港，叫埋單或者結賬都得！"`. (Keep TW `結帳` with `巾` distinct in Line 4.)
- **[P0] Key Typos & Wording:** `rev_zaulap` → **`rev_zaulaat`**, `rev_daapto` → **`rev_daaptoi`**, `ep_08` `同義唔同字！` → **`意思一樣，叫法唔同！`**.
- **[P1] Naturalness & Pacing:** Shorten `ep_06` Turn 1 (`呢度滿晒，搭檯得唔得？`); add **`一盅兩件`** & `叩指禮` finger-count rule (2 peers / 5 elders / 1 junior); `ep_07` `輕輕叩兩下檯`; `ep_08` swap dated `波士` → **`巴士 / 芝士 / 的士`**; `ep_09` add **`廿蚊`**, change `好味呀` → **`好食呀`**, clarify seller voice beat; `story_receipt_fortune` Line 2 TW text → **`可以對獎喔！`**.
- **[P1] `G1_uncle_bo` Anchor Fix:** **Remove `普洱`** from the anchor prompt (polyphone risk `pou2 nei2` vs `pou2 ji5`).

### Line 3 — Beijing (`CONTENT_PLAN_LINE_3_BJ.md`)
- **[P0] `ep_13` Title Mismatch:** `地铁早高峰` (morning!) contradicts `5:55 pm` → **`地铁晚高峰`**.
- **[P0] `ep_12` Cantonese Bridge Leak:** `好嘞…我哋行啦！` → **`好啦，扣好安全帶，出發啦！`**.
- **[P0] Pinyin 3+3 Sandhi:** `wǎng lǐ` → **`wáng lǐ`**, `wǒ sǎo nǐ` → **`wǒ sáo nǐ`**.
- **[P1] Naturalness:** `ep_11` `我勇敢试试` → **`我敢试试`**; `ep_12` `八六二四` → **`八一二四`** (actually demonstrates `1 = yāo`!); `ep_13` `一路顺风` → **`您慢走！`**; `ep_15` `救命了` → **`救大命了！`**; `story_wrong_gate_dumplings` **`地铁站儿`** → **`地铁站`** (no fake *erhua*!); `story_powerbank_rescue` `黑晒` → **`黑咗屏`**; tag **`尿袋`** clearly as **HK slang** (GZ favors `充電寶`).
- **[P2] Bridge Flip Intro:** Add a 1-card **"Track Flip: Mandarin First"** intro beat before `ep_11`.

### Line 4 — Taipei (`CONTENT_PLAN_LINE_4_TW.md`)
- **[P0] `ep_17` Mistranslation:** `電子飛 / 對飛` (*ticket*!) → **`電子單 / 電子收據`** and **`對單 / 對發票`**.
- **[P0] `ep_19` Classifier:** `一份胡椒餅` → **`一個胡椒餅`**.
- **[P1] Cultural & Voice Polish:** Anchor prompt `哦！` → **`喔！`**; `ep_19` realistic pairing **`要不要吃這家滷土豆，再買個胡椒餅？`**; `ep_20` Canto `影條片` → **`拍條片`**, Mando `深圳和香港` → **`深圳跟香港`** (or `hàn`); `story_night_market_rain` `借我靠一下` → **`借我躲一下雨`** / **`避一避雨`**; mention **`要統編嗎？` & `有會員嗎？`** in 7-11 pill; add visual **boba sugar ladder** (`全 100% · 少 70% · 半 50% · 微 30% · 一分 10% · 無 0%`)!
- **[P2] Dual/Tri-Bridge Cards:** Add `TriBridgeSharePayload` for **`土豆`** (`TW peanut` | `CN potato` | `HK 薯仔`) + `regionalBadge` on `rev_tudou` so review cards clearly tell users *which* city's meaning is quizzed!

### Line 5 — Cross-Border & Slang (`CONTENT_PLAN_LINE_5_SLANG.md`)
- **[P0] Wrong Jyutping:** `ep_21` Turn 2 `廣東話` = `gwong2 zau1 waa2` → **`gwong2 dung1 waa2`**!
- **[P0] Wrong Character:** `ep_21` `遊水` → **`游水`**.
- **[P1] HK vs CN Slang Separation:** `ep_22` Turn 1 Canto `666` → **`+1 / 俾個 Like`** (keep `666`/`扣 1` on Mandarin!); Turn 2 `約嗎？` → **`約唔約？`**; `必須打卡` → **`一定要打卡`**; add `886` (TW) & `yyds` peak note; `ep_23` Mando `差超远` → `差好远`; `ep_24` `祝你愉快` → **`祝你玩得開心`**; `story_ktv_finale` HK `視像` (not TW `視訊`) & `翻譯軟件 / App`; `ep_25` pill names **`協音`** (Cantopop melody-tone match!).
- **[P1] X-Ray Count Correction:** `6` (L1) + `6` (L2) + `3` new (`中`, `主`, `巴`) + `1` expansion (`青`) = **`15` unique families** (add 1–2 quick L3/L4 glyphs like `您 = 你 + 心` and `票/豆/餅` to bring to `16–18` evenly distributed!).

### Bonus High-Value FSRS-6 Review Cards to Add
- **L1:** `得閒 ↔ 有空`, `唔好意思`, `係咪`, `一陣見`, HK `埋單`
- **L2:** `叫…先 ↔ 先点…`, `蝦餃`, `過癮`, `蚊 ↔ 块`, `幫襯`
- **L3:** `豆汁儿`, `打车 / 尾号`, `表情包 ↔ 貼圖`, `扫你`, `有点儿`
- **L4:** **`載具`**, **`悠遊卡 ↔ 八達通`**, `環保杯`, `好險`, `對獎 / 中獎`
- **L5:** `撈埋`, `打卡`, `覆`, `係㗎` (completes `係咩/係囉/係㗎` trio!)

---

## 3. UI / UX & Accessibility Design Specification

### Home Screen (`RailHomeScreen.kt`) — One Active City Line at a Time
- **Header:** Dynamic `Line ${activeLine.lineNumber}` + `玉 $totalStamps/25` (wraps cleanly onto 2 rows at `fontScale >= 1.3f`).
- **Metro Line Strip** (`horizontalScroll`, `48dp` pills): `HK 5/5` · `GZ 2/5` · `BJ 0/5` · `TW 0/5` · `Slang 0/5`.
  - **Soft Progression:** All 5 lines remain browsable Day 1 with gentle recommendations (`Start here`, `Finale · Best after 2+ cities`). Switching pills swaps **only** the 5-station vertical rail + Weekly Rhythm Ring + Continue CTA (never a 25-station wall!).
- **Line Default Lens:** Each `CityLine` specifies `defaultLens` (`L1/L2 = CANTO`, `L3/L4 = MANDO`, `L5 = BRIDGE`). Opening a line switches `peekLens` locally—**never** mutating `primaryTrack` or the Review deck!
- **Quick Lab Row:** Switch from rigid 3-col `weight(1f)` to `FlowRow` or `horizontalScroll` (`minWidth = 116.dp`) when `fontScale >= 1.3f`.

### End-of-Line Celebration & "Did You Know?" Lore
- When `episode.lineId != nextEpisode.lineId`, show a **City Line Complete** card (`Line 1 Complete · HK Stamp 玉`) instead of silently skipping into `ep_06`.
- **`Did You Know?` Pill:** Inline expandable amber note inside the `chatTurn == 3` completion card + re-readable inside `PassSettingsSheet` when tapping any unlocked stamp. **Zero modal popups!**
- **Character Avatars:** Compact single-glyph/name badge (`波`, `张`, `林`, `Wing`, `A-Mei`) inside chat sender pills & story speakers. In `ep_22` group chat, label each turn's sender city!

### Review Screen (`ReviewScreen.kt`)
- **Starter Set + Auto-Enroll:** Filter by `unlockEpisodeId == null || unlockEpisodeId in completedEpisodeIds || entity != null`. Cap newly introduced unseen cards at **`8 / day`** (with calm `"Study 5 more new"` button on completion).
- **Dynamic City Filter Chips:** `Due (all)` + only cities with `≥ 1` enrolled card.
- **Unflipped Tap Clarity:** Keep `"Tap to reveal"` prominent; add micro-caption `"Tap word = replay · Hold = 0.75×"` below Hanzi. Wire back-side **`bridgeText`** as `combinedClickable` (`1.0×` / `0.75×`).
- **System Gesture Exclusion:** Restrict `.systemGestureExclusion()` away from edge-back zones.

### Share Cards (`ShareCardScreen.kt`) & Pocket Cinema (`PocketCinemaScreen.kt`)
- **Share Cards:** Replace 28 overflowing dots with a **capsule progress bar + counter** (`Card 12 of 28`) + city/pack filter chips (`All · HK · False Friends · BJ · TW · Slang`). Support **`TriBridgeSharePayload`** (3-row TW/CN/HK card). **Remove live `fontScale = 1f` wrapper** (use `fontScale = 1f` only during off-screen PNG export).
- **Pocket Cinema:** Add **City filter chip** next to `StoryLevel`. Combine sticky **`Play All`** bar + `Canto | Mando | Bridge` Switchboard into **one compact two-row bottom dock** (`48dp` each row), driven by `AudioPlayer.endedClipId: SharedFlow<String>` (fires *only* on `STATE_ENDED`, never on `stop()`/error!).

### Gesture-First Audio & `48dp` / `1.5×` Polish
- Add **`DisplaySettings.autoPlayAudio: Boolean = true`** in `PrefsStore` + `AaReadingSettingsSheet` (*"Auto-paused when Quiet Mode is On"*). Wire `LessonChatScreen` incoming turns to auto-play after a `400ms` beat post-typing indicator.
- Add **light haptic tick** + subtle animated border/alpha pulse via shared `audioSurfaceModifier`.
- Add `CustomAccessibilityAction`s on `IncomingMessageBubble` (`"Play slowly (0.75×)"`) and tagged words (`"Show dictionary gloss"`).
- Store `hasUsedDictLongPress` / `hasUsedSlowLongPress` in `PrefsStore` so the gesture hint persists until actually discovered!
- Fix all `<48dp` touch targets (`Show EN`, `Replay`, Switchboard tabs, `Listen`/`Mando ▸`, `ToneDuel` chips/range buttons/Target button, `ShareCard` dots).
- Make `LessonChatScreen` bottom reply dock scrollable (`heightIn(max = 240.dp).verticalScroll(...)`) so `1.5×` never crushes the thread!
- Clean `ToneDuelScreen` vocal range labels (`"Low"` / `"85–210 Hz"`).

---

## 4. Architecture & Data Strategy

### Hybrid Strategy (Compile-Time Safety + Zero Drift)
- **App runtime:** Split Kotlin seed files (`Line1Content.kt`..`Line5Content.kt`, aggregated via `ContentRegistry.kt` / `SeedContent.kt` facade) — zero runtime JSON parsing, full R8/Compose `@Immutable` safety, fast incremental compiles!
- **Audio pipeline:** `tools/content_factory/packs/line_0X_<city>.json` (strict naming: `line_01_hk.json` .. `line_05_slang.json`) holds synth specs ONLY.
- **Sync gate:** `tools/content_factory/verify_kotlin_sync.py` (~60 lines) extracts every `turn*Tts`, `bridgeTurn*`, `cantoTts`, `mandoTts`, and `clipId` from Kotlin and **fails `preflight_check.sh`** if any clip is missing!

### Model Extensions (`Models.kt` — Backward-Compatible Defaults, Zero Room Migration)
- **`CityLine`**: `lineId`, `lineNumber`, `cityEn`, `cityZh`, `subtitle`, `primaryLangTag`, `defaultLens`, `guestSpeakerId`, `episodeIds`, `masterStampLabel`, `masterStampGlyph`.
- **`DidYouKnowPill`**: `pillId`, `title`, `body`, `tag` (`Culture` | `Linguistics` | `Slang`).
- **`ChatEpisode`**: `+ lineId`, `speakerId`, `didYouKnow`, `stampGlyph`.
- **`ChatLessonData`**: `+ turn1SpeakerId`, `turn2SpeakerId`, `turn1ClipId`, `turn2ClipId`, `bridgeTurn1ClipId`, `bridgeTurn2ClipId`.
- **`ChatReplyOption`**: support optional dual-language fields for Line 5.
- **`ReviewCardItem`**: `+ lineId`, `unlockEpisodeId`, `regionalBadge`.
- **`PocketStory`**: `+ lineId`, `didYouKnow`.
- **`BridgeSharePayload`**: `+ lineId`, `category`, optional 3rd row (`TriBridgeSharePayload`).
- **`PrefsStore` & `BackupManager`**: add `autoPlayAudio`, `activeLineId`, `hasUsedDictLongPress`, `hasUsedSlowLongPress` — and patch pre-existing `BackupManager` omission (`companionName`, `equippedAccessoryId`, `equippedSkinId`, `hideRankings`).
- **`AudioPlayer.kt`**:
  1. Add `zh-tw`/`zh-hant-tw` to `AudioLocale.isMandarin()` + `"cmn-tw"` sub-bucket.
  2. 3-tier `AudioClipCatalog` (`clipId` → `(bucket, speakerId, text)` → legacy `(bucket, text)`).
  3. Add `endedClipId: SharedFlow<String>` (`extraBufferCapacity = 1`).
  4. Expose `clipCount: Int` & delete unused `soundPoolInstance`.

---

## 5. VoxCPM2 Content Factory Hardening

### Canonical Encoding Spec (Resolve Current Drift!)
Align `audio_manifest.json`, `encode_audio_pack.ps1`, and `CONTENT_FACTORY_SCHEMA.md` to **one single standard**:
> **Mono `48 kHz` Opus `.ogg`, `48 kbps` VBR, smart leading trim (`-35 dB`, skip `60 ms` pop, `40 ms` pre-pad / `80 ms` post-pad, `5 ms` fade-in), speaker-level uniform gain (`-18 dBFS` RMS target, `-1 dBTP` hard cap).**

### Guest Anchor Hardening & Smoke Tests (Before Full Batch!)
- **`G1_uncle_bo` (GZ elderly male, `zh-HK`):** Pure Cantonese prompt (**remove `普洱`**, zero `你好`, no space after `)`). **3-clip smoke test first** (`-t/-k` stop, `搭檯 toi2`, `平 peng4`). Allow `0.42 s/cjk` duration cap.
- **`B1_auntie_zhang` (Beijing *erhua*, `zh-CN`):** Moderately Beijing-warm (1–2 mild *erhua* words max, NOT caricatured). Smoke test `哪儿`/`玩儿`/`这儿` (`normalize=True` vs `{pinyin}`).
- **`T1_xiao_lin` (Taiwan *Guoyu*, `zh-TW`):** Smoke test **Traditional vs Simplified `synth_text`** + maintain **`tw_reading_overrides`** (`微糖`, `客氣`, `便當`, `垃圾`, `星期`, `品質`, `研究`, `法國`, `和` → `跟`/`hàn`).

### Executable `lexicon_rules.json` Pre-Flight Linter
Run locally before firing any GPU batch:
- Reject `你好` in `zh-HK` anchor prompts or stray space after `)`.
- Reject **stage directions** (`（輕輕叩檯兩下）`) — never send to VoxCPM2!
- Require `"normalize": false` whenever `synth_text` contains `{...}`.
- Warn on numbers/acronyms (`666`, `88`, `1%`, `14`, `yyds`, `KTV`) and strip inner quotes (`「」`/`“”`) in `synth_text`.
- Flag known Cantonese homographs (`正`, `平`, `廟街`, `一碟`, `燒賣`, `相`, `屋企`, `檯`, `瞓覺`, `行唔郁`, `兩下`, `中大獎`, `罰錢`, `撈埋`, `啱啱`, `係咩/係囉/係㗎`, `辛苦喇`, `乾杯`) & Mandarin homographs (`得了`, `系好`, `回不了`, `差点儿`, `调整`, `載具`, `中了`, `傳到`, `便宜`, `萝卜糕`, `结账`).

### `check_audio_pack.py --strict` + Incremental Colab Checkpointing
- Stay on **Colab T4** (~20 min total GPU time across ALL remaining waves!) with **incremental Google Drive checkpointing** (`manifest_partial.jsonl` + `--only-ids` retry flag).
- Enforce: unique `clip_id`, unique `(lang, speaker, text)`, SHA-256 check against sorted `docs/provenance/audio_build_manifest.json`, zero orphan `.ogg` files, hard size cap `4 MB` (warn `> 2.5 MB`).
- **AAB Budget:** Current `47.74 MiB` → projected 5-line AAB **`~49.1 MiB`** (Play base limit `200 MB` = **~25% used!**).

---

## 6. Final Batch-First Wave Plan (1 Compile Per Wave!)

| Wave | Exact Batched Scope | Compile Gate |
| :--- | :--- | :---: |
| **Wave 7b** *(Foundation + Line 1 Polish + Line 2 GZ)* | 1. All P0/P1 fixes in `Models.kt`, `AudioPlayer.kt` (`zh-TW`, 3-tier `clipId`, `endedClipId`, `clipCount`), `PrefsStore.kt`, `BackupManager.kt`.<br>2. Multi-line `CityLine` refactor across `RailHomeScreen`, `LessonChatScreen`, `CompanionPassScreen`, `ReviewScreen`, `SoundLabScreen`, `ShareCardScreen` (capsule bar + live `fontScale` fix + `TriBridgeSharePayload`), `PocketCinemaScreen`, `ToneDuelScreen`, `SettingsAttributionSheet`.<br>3. Accessibility (`CustomAccessibilityAction`, persistent gesture hints, `48dp` targets, scrollable chat dock, `1.5×` Home/Nav).<br>4. **Line 1 errata fixes** + 5 `didYouKnow` pills + `ep_05` Mando 2nd option.<br>5. **`Line2Content.kt`** (`ep_06–10`, 2 stories, 6 Share Cards, 6 X-Ray families, 13 Review cards incl. high-value gaps) with **pre-assigned `clipId`s** (zero Kotlin edits needed in Wave 7c!).<br>6. JVM unit tests (`AudioClipCatalog` collision/`zh-TW`, `unlockedReviewCards`, `CityLine` stamp grouping). | **1 compile** (`preflight_check.sh` + `:app:testDebugUnitTest` + `:app:bundleRelease`) |
| **Wave 7c** *(Content Factory v1 + L1 Gaps + L2 Audio)* | 1. Build `tools/content_factory/` (`anchors.json`, executable `lexicon_rules.json`, `packs/line_01_gaps.json` + `packs/line_02_gz.json`, `verify_kotlin_sync.py`, `voxcpm2_factory_run.ipynb` w/ Drive checkpointing).<br>2. Standardize canonical encoding spec.<br>3. 3-clip `G1_uncle_bo` smoke test → generate **Line 1 gaps** (`ep_03` bridges + 2 stories + 4 share cards) + **Line 2 (`~45` clips)** → HTML A/B QA → slice & bundle.<br>4. Update `audio_manifest.json` + sorted `audio_build_manifest.json`. | **1 compile** (`verify_kotlin_sync.py` + `check_audio_pack.py --strict` + `preflight_check.sh` + `:app:bundleRelease` — zero Kotlin edits!) |
| **Wave 8** *(Lines 3 BJ + 4 TW Combined)* | 1. `Line3Content.kt` & `Line4Content.kt` with ALL P0/P1 linguistics fixes & pre-assigned `clipId`s + Track Flip intro card + X-Ray glyphs (`您`, `票/豆/餅`).<br>2. 3-clip smoke tests for `B1_auntie_zhang` (*erhua*) & `T1_xiao_lin` (*TW tones*) → 1 Colab batch (`~86` clips) → QA → bundle. | **1 compile** (`verify_kotlin_sync.py` + `check_audio_pack.py --strict` + `preflight_check.sh` + `:app:bundleRelease`) |
| **Wave 9** *(Line 5 Slang + Cinema Play All + QA)* | 1. `Line5Content.kt` with ALL P0/P1 fixes (`gwong2 dung1 waa2`, `游水`, HK `+1/俾個 Like`, `視像`, `協音`) + 4 X-Ray families.<br>2. Combined sticky **Play All + Switchboard** dock in `PocketCinemaScreen.kt` (uses `endedClipId` shipped in 7b!).<br>3. ~42-clip batch → QA → bundle.<br>4. Full physical-device QA (`360dp`, `1.5×`, Airplane Mode, TalkBack, `zh-HK`/`zh-CN`/`zh-TW` clip verification). | **1 compile** (final signed Play Store release!) |
