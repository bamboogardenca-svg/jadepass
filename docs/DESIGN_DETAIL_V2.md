# JadePass (`玉通`) — Master Design Detail Document v2 (Lines 1–5)

> **Status (historical — pre-Wave-7b planning spec, superseded):** Written before Wave 7b and retained for design rationale. Its P0 fix list and batch plan were implemented across Waves 7b–9 and rc3–rc8 (see `docs/ROADMAP_AND_DECISIONS.md`, `docs/COMPLIANCE_AND_QA.md`, `docs/DELIVERY_VERIFICATION_AND_NEXT_WAVES_2027-01-01.md`); where this document differs from `docs/COMPLIANCE_AND_QA.md` §3 (DSP) or current counts (`286 audio files · 312 clip IDs`, 26 X-Ray, 11 stories, 28/28 share cards), the newer documents win.
> Synthesizes **3 independent specialist reviews** across the entire 5-line universe (**Line 1 Hong Kong → Line 2 Guangzhou → Line 3 Beijing → Line 4 Taipei → Line 5 Cross-Border & Slang**), Gesture-First Audio UX, Multi-Line Architecture, and the VoxCPM2 Content Factory.
>
> **Working Rule (historical):** Review & lock this document first, then execute **1 single compile gate per wave** (`7b` → `7c` → `8` → `9`).

---

## 1. Executive Summary & Ship-Blocking P0 Fixes

Three read-only specialist reviewers (**Linguistics & Pedagogy**, **Product UX & Curiosity**, **Principal Android Architecture & ML Pipeline**) audited all live Kotlin files and planning docs. **Total verdict:** The concept, narrative arc, and curiosity-first design are genuinely standout—and fixing the P0 items below *before* writing Lines 2–5 prevents major bugs, wasted compiles, and awkward linguistic slips.

### P0 Architectural & UX Blockers (Must Land in Wave 7b) — **historical: all 7 shipped in Wave 7b+ / rc3–rc8** (no action needed; kept for audit trail)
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
- **[P0] `ep_03` Turn 2 Alignment:** Align Cantonese (`加一碟燒賣？`) and Mandarin (**`一笼烧卖`** — dim sum steamer basket, NOT `一盘`!) so both tracks share the same Turn 2 meaning + update `ep03.canto.turn2Options[0]` to reply directly.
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
- **[P1] Cultural & Voice Polish:** Anchor prompt `哦！` → **`喔！`**; `ep_19` realistic pairing **`要不要吃這家滷土豆，再買個胡椒餅？`** (note in `DidYouKnow` that Taipei menus use both `土豆` and `花生` for peanuts); `ep_20` Canto `影條片` → **`拍條片`**, Mando `深圳和香港` → **`深圳跟香港`** (or `{han4}`); `story_night_market_rain` `借我靠一下` → **`借我躲一下雨`** / **`避一避雨`**; mention **`要統編嗎？` & `有會員嗎？`** in 7-11 pill; add visual **boba sugar ladder** (`全 100% · 少 70% · 半 50% · 微 30% · 一分 10% · 無 0%`)!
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
- **Sync gate (`verify_kotlin_sync.py`):** Matches strictly by **`clipId`** (never raw text equality — lets `Line4Content.kt` keep Traditional TW display while `packs/line_04_tw.json` uses Simplified + `{pinyin}` `synth_text`!). Includes **reverse check:** assert `turn1ClipId != null && turn2ClipId != null` for every `ChatEpisode` in `line_gz..line_slang`, and **fail `preflight_check.sh`** if any active line's clip is missing from `audio_manifest.json`.
- **Feature-flag gating:** Keep unfinished lines out of `ContentRegistry.activeLines` until their `.ogg` pack merges (prevents silent-audio release bundles AND lets `verify_kotlin_sync.py` stay permanently enforced!).

### Model Extensions (`Models.kt` — Backward-Compatible Defaults, Zero Room Migration)
- **`CityLine`**: `lineId`, `lineNumber`, `cityEn`, `cityZh`, `subtitle`, `primaryLangTag`, `defaultLens`, `guestSpeakerId`, `episodeIds`, `masterStampLabel`, `masterStampGlyph`.
- **`DidYouKnowPill`**: `pillId`, `title`, `body`, `tag` (`Culture` | `Linguistics` | `Slang`).
- **`ChatEpisode`**: `+ lineId`, `speakerId`, `didYouKnow`, `stampGlyph`.
- **`ChatLessonData`**: `+ turn1SpeakerId`, `turn2SpeakerId`, `turn1ClipId`, `turn2ClipId`, `bridgeTurn1ClipId`, `bridgeTurn2ClipId`.
- **`ChatReplyOption`**: support optional dual-language fields for Line 5.
- **`ReviewCardItem`**: `+ lineId`, `unlockEpisodeId`, `regionalBadge`.
- **`PocketStory`**: `+ lineId`, `didYouKnow`.
- **`BridgeSharePayload`**: `+ lineId`, `category`, optional 3rd row (`TriBridgeSharePayload`).
- **`PrefsStore` & `BackupManager`**: add `autoPlayAudio`, `activeLineId`, `hasUsedDictLongPress`, `hasUsedSlowLongPress`, AND daily review cap persistence (**`newCardQuotaDate`, `newCardsStudiedToday`, `extraNewCardsGranted`** — keeps Room at `version = 1` across app restarts!) — plus patch pre-existing `BackupManager` omission (`companionName`, `equippedAccessoryId`, `equippedSkinId`, `hideRankings`).
- **Cross-lens `trackId` safety (`JadePassViewModel`):** If a `CANTO`-primary user jumps into Line 4 (`Taipei`) and enrolls `rev_tudou`, resolve review audio from the card's explicit `langTag`/`clipId` (`cmn-tw` / `cmn-cn`), never a missing Cantonese key.
- **Auto-play rotation guard (`JadePassViewModel`):** Track `lastAutoPlayedTurnKey` in the ViewModel (not just a Compose `LaunchedEffect`) so screen rotation or theme toggles never replay incoming turns, and cancel the `400ms` pending coroutine immediately if the user manually taps any bubble.
- **`AudioPlayer.kt` (must remain Media3 / ExoPlayer-backed!):**
  1. Media3 `OggExtractor` + platform Opus decoder works down to **API 21** — never delegate `.ogg` Opus playback to native `MediaPlayer`/`SoundPool` (API 29+ only!).
  2. Add `zh-tw`/`zh-hant-tw` to `AudioLocale.isMandarin()` + `"cmn-tw"` sub-bucket.
  3. 3-tier `AudioClipCatalog` (`clipId` → `(bucket, speakerId, text)` → legacy `(bucket, text)`).
  4. Replace `endedClipId: SharedFlow<String>` with **`PlaybackEndedEvent(clipId: String, token: Long)`** (`BufferOverflow.DROP_OLDEST`, `extraBufferCapacity = 8`). `PocketCinemaScreen` Play All advances **only when `event.token == activeQueueToken`** (prevents double-advancing on manual taps and avoids silently dropping intermediate end events).
  5. Expose `clipCount: Int` & delete unused `soundPoolInstance`.

---

## 5. VoxCPM2 Content Factory Hardening

### Canonical Encoding Spec (DSP-Hardened — Resolve Current Drift!)
Align `audio_manifest.json`, `encode_audio_pack.ps1`, and `CONTENT_FACTORY_SCHEMA.md` to **one single standard**:
> **Mono `48 kHz` Opus `.ogg`, `48 kbps` VBR; leading trim threshold **`-48 dB`** (protects quiet voiceless fricatives `s-/sh-/f-/x-/h-`) with **`25 ms` pre-onset collar** (no blind `60 ms` pop skip — only trim a detected DC/impulse transient in `0–15 ms` + **`5–10 ms` cosine fade-in**); **`120–150 ms` post-pad** (Bluetooth A2DP/LE Audio safe for abrupt `-p/-t/-k` stops); **speaker-level gated integrated loudness: concatenate all voice-active clips from one speaker → measure integrated loudness per ITU-R BS.1770 (`-16` to `-18 LUFS`) → apply one uniform static gain offset to every clip from that voice → cap at `-1 dBTP`. Never measure LUFS per clip** (`0.4s` entering-tone clips cannot be validly measured with BS.1770's `400 ms` blocks!). **Canonical locked values (2027-01-01, `docs/COMPLIANCE_AND_QA.md` §3): 8 ms cosine fade-in, 140 ms post-pad, -17 LUFS default, -1 dBTP cap, Opus 48 kHz / 48 kbps VBR.**

### Regional Dialect Reality & Guest Anchor Plan B (Before Burning Colab Hours!)
VoxCPM2's **9 official named dialects** include Cantonese (`粤语`) but do **NOT** officially list **Taiwanese Mandarin (`台湾国语`)** or **Beijing dialect (`北京话`)** — and external Cantonese benchmarks put VoxCPM2's WER higher than FishAudio S2 / Minimax even though its entering-tone preservation is strong. Treat **native-listener pass/fail** (not duration!) as the real gate:
- **`G1_uncle_bo` (GZ elderly male, `zh-HK`) — Wave 7b OPENING GATE:** Pure Cantonese prompt (zero `你好`, no space after `)`, no polyphones). Run **3-clip smoke test FIRST** (`-t/-k` stop, `搭檯 toi2`, `平 peng4`). Treat `0.42 s/cjk` as an **anomaly warning only**. **Plan B if failed:** paid Azure `zh-HK`, direct human recording, or **`Fish Audio paid API` (not self-hosted `s2-pro` research weights or free tier!)** for Cantonese only.
- **`B1_auntie_zhang` (Beijing *erhua*, `zh-CN`):** Moderately Beijing-warm (1–2 mild *erhua* words max). Smoke test `哪儿`/`玩儿`/`这儿` (`normalize` is **strictly per-clip**, NEVER global!).
- **`T1_xiao_lin` (Taiwan *Guoyu*, `zh-TW`) — Highest Dialect Risk:** Test Trad vs Simp `synth_text` on 3 sentences + explicit **`tw_reading_overrides`**: `垃圾 → {le4}{se4}`, `法國 → {fa4}{guo2}`, `星期 → {xing1}{qi2}`, `微糖 → {wei2}{tang2}`, `載具 → {zai4}{ju4}`, `和 → 跟 / {han4}`. **Pre-approved Plan B:** consented 10 s native Taiwanese reference anchor OR static Azure Neural TTS (`zh-TW-HsiaoChenNeural` / `zh-TW-YunJheNeural`, pennies for ~43 clips).

### Executable `lexicon_rules.json` & `anchors.json` Pre-Flight Linter
Run locally before firing any GPU batch:
- **`anchors.json` polyphone deny-list:** Fail anchor generation if any anchor prompt contains known polyphones (`普洱`, `長`, `行`, `重`, `樂`, `還`, `得`, `著`, `為`, `相`, `正`, `平`, `中`, `傳`, `調`), `你好` in `zh-HK`, or a stray space after `)`.
- **Reject stage directions** (`（輕輕叩檯兩下）`) — never send to VoxCPM2!
- **Per-clip `normalize` rule:** Require `"normalize": false` whenever `synth_text` contains `{...}` (never flip `normalize` globally!).
- **Explicit `synth_text` expansions:** `八一二四` → **`{ba1}{yao1}{er4}{si4}`** (`normalize=False`, proves `1 = yāo`!), `666` → `六六六`, `886` → `八八六`, `1%` → `百分之一`; smoke-test `yyds` (English letters vs `歪歪滴艾斯` / `永远的神`), strip inner quotes (`「」`/`“”`). Verify `wǒ` in `我扫你` is half-third `21` (note rapid `wó sáo nǐ`).
- Flag known Cantonese homographs (`正`, `平`, `廟街`, `一碟`, `燒賣`, `相`, `屋企`, `檯`, `瞓覺`, `行唔郁`, `兩下`, `中大獎`, `罰錢`, `撈埋`, `啱啱`, `係咩/係囉/係㗎`, `辛苦喇`, `乾杯`) & Mandarin homographs (`得了`, `系好`, `回不了`, `差点儿`, `调整`, `載具`, `中了`, `傳到`, `便宜`, `萝卜糕`, `结账`).

### Colab T4 Hardware Reality, Checkpointing & AAB Budget
- **T4 constraints:** Turing SM 7.5 has **no native `bfloat16`** — pin **`float16` or `float32`**, pass **`optimize=False`** (disables `torch._dynamo` stalls) and **`load_denoiser=False`**.
- **Realistic wall-clock budget:** Plan for **`60–90 min` total Colab wall-clock** across ~180–200 remaining clips (multi-take QA + ~4.6 GB model loads). Incremental **Google Drive checkpointing (`manifest_partial.jsonl`) + `--only-ids`** retry flag are **mandatory**.
- **`check_audio_pack.py --strict`:** Unique `clip_id`, unique `(lang, speaker, text)`, SHA-256 vs sorted `docs/provenance/audio_build_manifest.json` (with **per-clip engine & consent field** if any fallback voice is mixed in!), zero orphan `.ogg` files, hard size cap `4 MB` (warn `> 2.5 MB`).
- **Verified AAB Size Breakdown (no mystery bloat!):** Current `47.71 MiB` compressed = **`dictionary.db` (`39.62 MiB`, `82.95 MiB` raw)** + `libsqliteJni.so` (`3.20 MiB` total across 4 ABIs, **`~0.80 MiB` delivered per device**) + code/Media3/32 clips/resources (`~4.89 MiB`). Projected 5-line AAB **`~49.1 MiB`** vs Google Play's **500 MB** base compressed download limit (**~10% used**!).

### Google Play AI-Content & Compliance Clarity
- **Play Console AI declaration:** Static pre-rendered audio ships with **no runtime generative AI** — generally **not required**. At Wave 9 submission, the submitter verifies the current Play Console AI-content questionnaire wording, completes it if static audio applies, or logs the questionnaire version reviewed in `docs/COMPLIANCE_AND_QA.md`.
- **In-app attribution & mixed-engine QA log:** Keep concise Apache-2.0 VoxCPM2 disclosure (dynamic `audioPlayer.clipCount`) inside `SettingsAttributionSheet.kt`. Record per-clip `engine`, `engine_version`, `consent_ref` (if human/paid fallback used), and **`qa_listener`** in `docs/provenance/audio_build_manifest.json` so mixed-source provenance stays auditable.
- **Wave 9 release gate compliance items:** Public Privacy Policy HTTPS URL, Data Safety answers (zero collection), **single locked target age group: `13+`** (confirm zero child-directed store metadata), and store graphic audit.
- **Verified Play base-module limit:** Official `developer.android.com` / Play Console limit is **`500 MB`** compressed download (historically `150`/`200 MB`); projected 5-line AAB (`~49.1 MiB`) is **`~10%`** of the `500 MB` limit (or `~24.5%` even under legacy `200 MB` limits).

---

## 6. Final Batch-First Wave Plan (Reordered & De-Risked!) — **historical pre-7b plan; superseded by shipped rc5–rc8**

> **Superseded (2027-01-01):** Waves 7b–9 all shipped (rc3–rc5), and rc7–rc8 added the Pica zh-HK voice pass, English-learner readability, Reading & translation size, native-ear QA + 11 retakes, and (rc8 work) About block, hard release-signing gate and `versionCode 8` / `1.0.0-rc8`. Current totals: 25 episodes, 11 stories, 26 X-Ray families, 39 review cards (`78/78` sides), `28/28` share cards offline, `286 audio files · 312 clip IDs` (`3,528,372` B). This table is retained as the original plan, not as current work.

| Wave | Exact Batched Scope | Compile / Release Gate |
| :--- | :--- | :---: |
| **Wave 7b** *(Gate 0 Smoke Test + Foundation + Line 1 Fixes + Line 2 Flagged)* | **0. Opening Go/No-Go Gate (BEFORE refactoring!):** Run `G1_uncle_bo` **3-clip Cantonese smoke test** (`-t/-k` stop, `搭檯 toi2`, `平 peng4`) — native-listener pass/fail! If No-Go, lock Plan B (Azure `zh-HK` / human / `Fish Audio paid API` — not open weights) before writing Line 2.<br>1. All P0/P1 fixes in `Models.kt`, `AudioPlayer.kt` (Media3 `OggExtractor`, `zh-TW`, 3-tier `clipId`, `PlaybackEndedEvent(clipId, token)`, `clipCount`), `PrefsStore.kt` & `BackupManager.kt` (`newCardQuotaDate`, `newCardsStudiedToday`, `extraNewCardsGranted`, `autoPlayAudio`, `activeLineId`, hint flags), `JadePassViewModel` (`lastAutoPlayedTurnKey`, cross-lens `trackId`).<br>2. Multi-line `CityLine` refactor across 9 screens + `ShareCardScreen` (capsule bar, live `fontScale` fix, `TriBridgeSharePayload`) + accessibility (`CustomAccessibilityAction`, `48dp` targets, scrollable chat dock, `1.5×` Home/Nav).<br>3. **Line 1 errata fixes** + 5 `didYouKnow` pills + `ep_05` Mando 2nd option.<br>4. **`Line2Content.kt`** with pre-assigned `clipId`s — **kept behind `ContentRegistry.activeLines` feature toggle until Wave 7c merges `.ogg` pack** (no silent-audio release bundle!).<br>5. JVM unit tests (`AudioClipCatalog` collision/`zh-TW`, `unlockedReviewCards` + daily cap persistence, `CityLine` stamp grouping). | Up to 2 fast `:app:compileDebugKotlin` checkpoints mid-wave (syntax/type checks only — do **not** count as wave complete!) + **1 release gate** (`preflight_check.sh` + `:app:testDebugUnitTest` + `:app:bundleRelease`) |
| **Wave 7c** *(Content Factory v1 + L1 Gaps + L2 Audio)* | 1. Build `tools/content_factory/` (`anchors.json` w/ polyphone deny-list, executable `lexicon_rules.json`, `packs/line_01_gaps.json` + `packs/line_02_gz.json`, `verify_kotlin_sync.py` w/ null-`clipId` reverse check, `voxcpm2_factory_run.ipynb` w/ `float16/32`, `optimize=False`, Drive checkpointing, `--only-ids`).<br>2. Apply DSP-hardened encoding spec (`-48 dB` trim + `25 ms` collar, `120–150 ms` post-pad, gated `-16/-18 LUFS`).<br>3. Generate **Line 1 gaps** (`ep_03` bridges + 2 stories + 4 share cards) + **Line 2 (`~45` clips)** → HTML A/B QA → slice & bundle.<br>4. Flip `line_gz` ON in `ContentRegistry.activeLines`, update `audio_manifest.json` + sorted `audio_build_manifest.json` (per-clip engine provenance). | **1 release gate** (`verify_kotlin_sync.py` + `check_audio_pack.py --strict` + `preflight_check.sh` + `:app:bundleRelease`) |
| **Wave 8** *(Lines 3 BJ + 4 TW — Audio First!)* | 1. 3-clip smoke tests FIRST for `B1_auntie_zhang` (*erhua* + `八一二四`) & **`T1_xiao_lin` (`zh-TW` tones — activate Plan B native/Azure if VoxCPM2 drifts!)**.<br>2. Generate & QA ~86 clips (`Line 3 + Line 4`) → update manifests.<br>3. Land `Line3Content.kt` & `Line4Content.kt` (ALL P0/P1 fixes, `clipId`s, Track Flip intro card, X-Ray `您`/`票/豆/餅`) + enable in `ContentRegistry.activeLines`. | **1 release gate** (`verify_kotlin_sync.py` + `check_audio_pack.py --strict` + `preflight_check.sh` + `:app:bundleRelease`) |
| **Wave 9** *(Line 5 + Cinema Play All + Play Store Compliance)* | 1. Generate & QA ~42 clips for `Line 5` (w/ `666`/`886`/`yyds` expansions).<br>2. Land `Line5Content.kt` + 4 X-Ray families + sticky **Play All + Switchboard** dock in `PocketCinemaScreen.kt` (uses `PlaybackEndedEvent` + `token`!).<br>3. Full physical-device QA (`360dp`, `1.5×`, Airplane Mode, TalkBack, `zh-HK`/`zh-CN`/`zh-TW` audio, BT headphone stop tails, and cold-start `dictionary.db` `82.95 MiB` extraction strictly on `Dispatchers.IO` with interrupted `.tmp` cleanup).<br>4. **Play Store Release Compliance Check:** Privacy Policy URL live, Data Safety (zero collection), **single locked target age `13+`**, AI questionnaire version reviewed & logged, mixed-engine per-clip QA log (`engine`, `engine_version`, `qa_listener`) audited. | **1 release gate** (final signed Play Store release!) |
