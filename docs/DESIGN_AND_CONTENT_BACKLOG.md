# JadePass (`玉通`) — Design & Content Expansion Backlog

> **Working Document (Living Spec):** Captures gesture-first UX improvements, curiosity-driven content expansion ideas, multi-city theme scenarios, and the scalable **VoxCPM2 Content Factory** architecture. No code changes are required until items are pulled into an implementation wave.
>
> **Status note (updated 2027-01-01):** Sections 1–7 are the original Wave 7a planning notes (historical). Section 8's checkboxes carry 2027-01-01 status annotations; shipped state is tracked in `docs/COMPLIANCE_AND_QA.md` and `docs/ROADMAP_AND_DECISIONS.md`.
>
> **Core North Star:** *Fun, memorable, and easy to spark curiosity*—make every tap teach something surprising while keeping interactions effortless for one-handed use.

---

## 1. Gesture-First Audio UX (Easier Playback Without Hunting for Small Icons)

**Core Principle:** *Turn the speaker icon into a living indicator (pulses while playing), and make the **whole bubble, card, or phrase** the tap target.*

### Universal Muscle Memory
- **Tap = `1.0×` natural speed**
- **Long-press = `0.75×` slow** (no reaching up to the top-bar speed chip)
- **Active-playback feedback:** Subtle **jade border glow + animated 3-bar pulse + light haptic tick** so you immediately know a tap registered (even on muted/low volume).
- **Global "Auto-play audio" toggle:** Automatically speaks new turns, cards, and drill prompts for hands-free commuting (off automatically when **Quiet Mode** is enabled).

### Screen-by-Screen Design Matrix

| Screen | File | Planned Interaction | Notes / Open Decision |
| :--- | :--- | :--- | :--- |
| **Lesson Chat** | `LessonChatScreen.kt` | • Tap word or bubble → play `1.0×`<br>• **Long-press word** → dictionary popup<br>• **Long-press bubble margin** → play `0.75×` slow<br>• Tap Bridge strip → play companion language (`Mandarin` ↔ `Cantonese`)<br>• Optional **Auto-play** on incoming partner reply (voice-note feel) | **Locked:** Audio-first (`tap=play`, `long-press word=dict`). |
| **Review Cards** | `ReviewScreen.kt` | • Auto-play front audio when card appears (if Auto-play on & not Quiet Mode)<br>• Tap big Hanzi/card face → replay `1.0×`<br>• Long-press card face → `0.75×` slow<br>• Tap Bridge row on back → play companion language | Keep **Swipe up / Show Answer** (or single-tap reveal vs double-tap audio—confirm during Wave 7a). |
| **Bridge Cards** | `ShareCardScreen.kt` | • **Tap top half (Cantonese)** → play Cantonese<br>• **Tap bottom half (Mandarin)** → play Mandarin<br>• Horizontal swipe keeps changing cards | Massive natural targets; zero tiny play buttons needed. |
| **Sound Lab & Tone Duel** | `SoundLabScreen.kt`<br>`ToneDuelScreen.kt` | • Auto-play prompt on new round (respects Quiet Mode)<br>• Tap the big syllable/target card itself → replay `1.0×`<br>• Long-press → `0.75×` slow (ideal for checked stops `-t`/`-k`) | Keep existing post-answer A/B replay. |
| **Pocket Cinema** | `PocketCinemaScreen.kt` | • Sticky **Play All / Auto-advance** bar at bottom (mini-podcast mode)<br>• Softly highlight active sentence line while reading aloud<br>• Tap margin/line number to jump & play from that sentence | Great for commuting / passive immersion. |

### Recommended First Batch (Wave 7a — Low Risk, High Impact)
1. Whole-surface **tap = `1.0×` / long-press = `0.75×`** on **Bridge Cards**, **Sound Lab**, **Tone Duel**, and **Review Cards**.
2. Active-playback **jade glow + 3-bar pulse + haptic tick** shared component.
3. Resolve the **Lesson Chat** audio-first vs dictionary-first tap rule (test on phone).
4. Add global **Auto-play** toggle wired to Quiet Mode.

---

## 2. Content Philosophy — Curiosity First

Great language apps don't just drill translations—they make you think **"Wait, *why* do they say it like that?"** Every new episode, story, and card should deliver:
- **1 memorable real-life moment** (humor, minor panic, warmth, surprise—never textbook filler).
- **1 "aha!" contrast** (`Cantonese` ↔ `Mandarin`, or `HK` ↔ `Guangzhou`, or `Mainland` ↔ `Taiwan`).
- **1 curiosity hook** (etymology, cultural lore, funny literal meaning, or false friend).

---

## 3. Multi-City Theme Expansion Roadmap

Follows the locked naming decision: languages stay **`Cantonese`** and **`Mandarin`** everywhere; regional vocabulary, phrasing, and accents are celebrated through **city theme scenarios**.

| Line | City Theme | Primary → Bridge | Vibe & Episodes Sketch | Curiosity / Regional Contrast Hooks |
| :-: | :--- | :--- | :--- | :--- |
| **Line 1** *(Live ✅)* | **Hong Kong** (`香港`) | Cantonese → Mandarin | *Cha Chaan Teng, Texting a Friend, Wrong Drink Order, Temple St. Night Walk, Splitting the Bill* | `凍檸茶`, `埋單 AA 制`, `廟街`, `平 = peng4`, `一碟 = dip2` |
| **Line 2** *(Next)* | **Guangzhou** (`廣州`) | Cantonese → Mandarin | *Yum Cha Table Grab, Bargaining at Shangxiajiu, Metro Transfer Rush, Rainy Arcade Milk Tea, Old Friend Catch-Up* | **HK vs GZ wording:** `埋單` vs `結賬/買單`, `雪櫃` vs `冰箱`, `波士/老細`, tea-tapping finger thank-you (`叩指禮`), why yum cha is called "drink tea" |
| **Line 3** | **Beijing** (`北京`) | Mandarin → Cantonese | *Hutong Breakfast Cart, Didi Pickup Confusion, Subway Peak Hour, Dumpling Stall Banter, Borrowing a Charger* | **`儿化音` (*erhua*) curiosity**, respectful `您`, `打车`, `加个微信`, `豆汁儿` reaction, Beijing vs HK taxi talk |
| **Line 4** | **Taipei** (`台北`) | Mandarin *(Guoyu)* → Cantonese | *Night Market Queue, 7-ELEVEN Everything Counter, Ordering Bubble Tea, MRT Etiquette, Convenience Store Receipt Lottery* | **Mainland vs Taiwan wording:** `捷運` vs `地鐵`, `微糖去冰`, `統一發票` receipt lottery, `不好意思` superpower, `便當` |
| **Line 5** *(Special)* | **Cross-Border & Slang** | Dual / Choice | *Shenzhen ↔ HK Border Run, Group Chat Slang, Dating & Polite Turn-Downs, Karaoke Night, Ordering Spicy Level* | Texting abbreviations (`唔使` / `88` / `666`), funny literal idioms, Cantonese particle power (`啦/㗎/咩/囉`) |

---

## 4. High-Curiosity Content Additions (Inside Existing Features)

### A. Expand Pocket Cinema Stories — **DONE**: 11 stories shipped (`Easy` / `Mid` / `Challenging`) across all 5 lines; the 3 below (`rainy_tram`, `night_photo`, `last_ferry`) were the original starting set, and the 5 ideas in this list plus 3 more were delivered in rc3–rc5
- **The Tea-Tapping Secret (L1, Guangzhou):** Why diners silently tap two fingers on the table when A-Mei pours jasmine tea.
- **The Two-Dollar Receipt Fortune (L2, Taipei):** Checking convenience-store `發票` lottery numbers over night-market soup.
- **Wrong Gate, Best Dumplings (L2, Beijing):** Taking the wrong hutong turn and accidentally finding a 60-year-old grandma's stall.
- **The 11 PM Power-Bank Rescue (L1, Shenzhen/HK):** Shared power bank panic before a late-night meet-up.
- **Why My Drink Has No Lemon (L3, Cross-City):** Comparing ordering tea across HK, Guangzhou, Beijing, and Taipei.

### B. "Wait… Same Character, Different Meaning!" (False Friends & Funny Mix-Ups)
Perfect for **Bridge Cards** (shareable + tap top/bottom to hear both!):
- `走` — Mandarin *walk* vs Cantonese *run away / leave* (and `走冰` = no ice!)
- `唔該` vs `多謝` — when saying the wrong "thank you" sounds slightly weird
- `找` vs `搵` — "looking for"
- `睡覺` vs `瞓覺` — everyday spoken vs literary roots
- `房間` vs `間房` — flipped word order & measure words
- `好平` (`peng4` cheap) vs `便宜` (`piányi`) — why a written character swaps sounds

### C. X-Ray Character Lab Expansion (10 High-Payoff Phono-Semantic Families)
Always tag **Real Etymology** vs **Memory Hook** honestly:
1. `青` → `請` (please/treat), `清` (clear), `晴` (sunny), `情` (feeling), `精` (sharp/essence) *(already started—expand!)*
2. `馬` → `媽` (mom), `嗎` (question), `罵` (scold), `碼` (number/pier)
3. `包` → `抱` (hug), `跑` (run), `飽` (full), `泡` (soak/bubble tea!)
4. `巴` → `把` (hold), `吧` (bar/particle), `爸` (dad), `疤` (scar), `肥` *(contrast!)*
5. `方` → `房` (room), `放` (put/release), `訪` (visit), `防` (prevent)
6. `可` → `河` (river), `何` (what/who), `哥` (older bro), `歌` (song)
7. `工` → `紅` (red), `空` (empty/free), `江` (river), `功` (skill)
8. `交` → `較` (compare), `校` (school), `咬` (bite), `膠` (plastic/tape!)
9. `主` → `住` (live), `注` (note/pour), `柱` (pillar), `註` (annotate)
10. `中` → `種` (seed/kind), `鐘` (clock/bell), `忠` (loyal), `腫` (swollen)

### D. Micro "Did You Know?" Curiosity Cards
Short 1–2 sentence unlockable notes tucked behind episode completion stamps:
- Why HK uses `AA 制` for splitting the bill.
- Why `8` (`baat3` / `bā`) means fortune while `4` is skipped on elevators.
- Why `畀` (*give*) looks different from `給` (and why Cantonese keeps ancient Chinese words alive!).
- Why Beijing adds `-r` (*erhua*) and Cantonese stacks particles (`呀`, `囉`, `咩`, `㗎`).
- How Taiwan's `便當` and HK's `菠蘿油` evolved from local food culture.

### E. Extra Episode Audio Polish (Small Backlog)
- ~~Generate **2 missing Ep. 03 Turn 2 Bridge clips** (currently fall back to TTS)~~ — **DONE**: `ep03_t1_cmn`/`ep03_t2_cmn_bridge` and `ep03_t1_yue`/`ep03_t2_yue` are bundled (`SeedContent.kt:348-351,399-402`); zero TTS fallback across all 312 clip IDs.
- Add **Guangzhou/Taiwan accent notes** without changing core `zh-HK`/`zh-CN` locale safety (optional, open).

---

## 5. Two-Part Scalable Content Factory Architecture

Learned directly from the verified **VoxCPM2 Rounds 1–4** pipeline (commit `9380ced`):

```
[ Part 1: Content Factory (Offline Tooling) ]
  LinePack JSON (semantic clip_id, theme_id, speaker_id, display_text, synth_text)
       ├── Cantonese homograph / carrier rules (zeng3, miu6, peng4, dip2, baat3, sik6, nei5)
       ├── Mandarin {pinyin} overrides (normalize=False)
       ├── Golden Voice Design anchors (A1_male_clear, A2_female_news, M1_approved, M2_male_clear, + new city hosts)
       └── VoxCPM2 @ 7936080b4116 (Mode 2 Ultimate Cloning, cfg=1.6, steps=20, retry_badcase=True)
             ├── Run on Colab T4 (free/AI Pro) or Modal ($30/mo free credits for headless batch)
             ├── Canonical DSP v2 (see docs/COMPLIANCE_AND_QA.md §3): 0–15 ms transient guard only,
             │     -48 dB trim + 25 ms collar, 8 ms cosine fade-in, 140 ms post-pad
             ├── Speaker-level BS.1770 uniform loudness (-16 to -18 LUFS, -17 default, -1 dBTP cap)
             ├── Mono 48 kHz Opus (.ogg, 48 kbps VBR)
             └── Outputs: assets/audio/*.ogg + docs/provenance/audio_build_manifest.json + HTML A/B QA sheet

[ Part 2: JadePass Android App (Consumer) ]
  Reads LinePack / SeedContent + auto-detects .ogg via AudioClipCatalog (strict locale isolation!)
```

### Locked Synthesis Guardrails (Never Regress)
- **No Mandarin-shared openers (`你好`)** and **no stray space after `)`** when creating new Cantonese Voice Design anchors.
- **Always use Mode 2 Ultimate Cloning (`prompt_wav_path` + `prompt_text`)** for Cantonese.
- **Inspect `model._generate` signature** (not wrapper `model.generate`) when filtering kwargs.
- **Auto-retry duration outliers** (`cjk_chars * 0.36 + 1.0` s cap, up to 3 attempts).
- **Mandatory `normalize=False`** on Mandarin `{pinyin}` overrides.
- **Keep `words.hk`, `espeak-ng`, `edge-tts`, and Seed-TTS free-tier outputs excluded.**

---

## 6. Suggested Implementation Order (Next Waves)

1. **Wave 7a — Gesture-First Audio UX:** Whole-surface tap (`1.0×`) + long-press (`0.75×`), active-playback jade glow/pulse/haptic, global Auto-play toggle (Quiet-Mode aware), and finalized Lesson Chat tap rule.
2. **Wave 7b — Content Expansion Pack 1 (Curiosity Sprint):**
   - Draft **Line 2: Guangzhou Theme** (5 episodes, HK vs GZ contrast notes!)
   - Add **2 new Pocket Cinema stories** (*Tea-Tapping Secret* & *Two-Dollar Receipt Fortune*)
   - Add **4–6 new X-Ray families** + **False Friends Bridge Card pack**
   - Add **Did You Know?** unlockable lore notes
3. **Wave 7c — Content Factory v1 + Audio Pack:**
   - Extract `LinePack` JSON schema & automated VoxCPM2 batch notebook / Modal script.
   - Generate, QA, and bundle all Line 2 + Story + False Friends `.ogg` clips (+ the 2 Ep. 03 Bridge clips).
   - Add **Play Asset Delivery** evaluation only when total bundled audio grows past ~20–30 MB (at current `246.6 KB` for 32 clips, even **500 clips** is only ~`4 MB`!).

---

## 7. Locked Decisions (Wave 7a & 7b)
- [x] **Lesson Chat tap rule:** **Audio-first** — tap word/bubble plays `1.0×` line; **long-press word** opens dictionary popup; **long-press bubble margin** replays `0.75×` slow.
- [x] **Line 2 priority:** **Guangzhou (`廣州` theme)** — `Cantonese` main, `Mandarin` bridge, featuring **HK vs GZ wording contrasts & yum cha culture/lore**.
- [x] **Voice cast per city:** Keep **`A1`/`A2` & `M1`/`M2`** as recurring core narrators + add **1 local guest voice per city** (Guangzhou guest: warm teahouse host **Uncle Bo `波叔`**).
- [x] **Story characters:** Bring back **A-Mei** across every city (shared travel friend arc) + introduce **1 local friend per city**.

---

## 8. Next Release Backlog (`1.0.0-rc3` / `1.0.0` Public Launch)

*(Logged 2026-12-30 after launching `1.0.0-rc2` (`versionCode = 2`, API 36, 130 offline VoxCPM2 clips) to Google Play Internal Testing. Items marked `[x]` landed in rc3–rc8; unchecked items are still open as of 2027-01-01.)*

### A. Read Tab, X-Ray Lab & Filter UX
- [x] **Wire all 16 X-Ray characters in `XRayLabScreen.kt:71` — DONE, then expanded to 26:** `ContentRegistry.allXRayItems` drives the picker (16 wired in rc3, 26 in rc7 via `XRayMoreContent.kt`; `ContentRegistryTest` asserts 26).
- [ ] **X-Ray Lab 2-Tier Hybrid Architecture (Future Expansion — open, Wave D):**
  - **Tier 1 — Curated Hero Families (~30–40 total):** Hand-crafted curiosity cards with honest **Real Etymology** vs. **Memory Hook** badges tied to city lines. Next 10 planned: `票`, `白`, `口`, `皮`, `台`, `分`, `丁`, `同`, `司`, and false-friend spotlight `走`.
  - **Tier 2 — Scalable `char_xray.db` (~1–2 MB, 3,500–9,000 chars):** Companion read-only SQLite built offline from open-license data (verify commercial license of Unicode Unihan + IDS decomposition + stroke-order graphics before bundling — never attach to `user_data.db`). Tap any single character in dictionary/lessons/stories to open an **X-Ray** tab in `WordGlossSheet` showing component split, live "shared sound core" cross-query into `dictionary.db` (Jyutping + Pinyin), stroke count + animated trace pad, with Tier 1 curiosity card pinned on top when available.
- [x] **Rename `L1 / L2 / L3` → `Easy / Mid / Challenging`** (`StoryLevel` labels) — DONE (rc3).
- [x] **Separate Difficulty vs. City filters visually** in `PocketCinemaScreen.kt` — DONE: difficulty chips + 1dp vertical divider + amber city chips, all 48dp min height (`PocketCinemaScreen.kt:160-215`).
- [ ] **Resolve `story_receipt_fortune` city placement (open, Wave D — non-regression):** still `lineId = "line_gz"`, `cityTag = "TW"`, `setting = "Taipei Teaser · TW"` (`Line2Content.kt:329-332`); decide whether to move it under `TW` or label it clearly as a `GZ → TW` teaser.

### B. Script Consistency (Keeping Global `Aa` Toggle!)
- [x] **Locked decision:** Keep the **global `Aa` Character Script toggle** (`HK Trad` / `TW Trad` / `CN Simp`). The offline dictionary (`dictionary.db`, 151,023 entries) already stores all 3 variants and follows `Aa` automatically via `resolveDisplayText(script)`.
- [ ] Wire remaining hardcoded Traditional labels through `ScriptProfile`:
  - Home route-station right-hand labels (`RailStation.zhLabel` in `RailHomeScreen.kt`)
  - Pocket Cinema story titles (`PocketStory.titleZh` in `PocketCinemaScreen.kt`)
  - Share Card Cantonese row (`BridgeSharePayload.cantoText` — decide whether to follow `Aa` or stay Traditional)

### C. Audio Alignment & Completion (Before Public Production)
- [ ] **Phone native-ear QA sign-off — PENDING owner final audition of 11 retake files (2026-12-31 review / 2027-01-01 retakes merged):** **286/286 files reviewed, 0 review flags pending — 275 accepted** (zh-HK 141/141 Pica review + `rev_wan_yue` keep Pica; zh-CN/zh-TW 134 Good) **+ 11 VoxCPM2 retake files adopted 2027-01-01 pending owner final audition** (`docs/qa/rc8/RETAKE_SIGNOFF.md`). All 286 provenance entries carry `qa_status` (275 `native_ear_reviewed_ok` + 11 `owner_final_audition_pending`; 3 legacy entries backfilled from `qa_listener`); caveat: 128/129 Pica entries carry `qa_status` only (archived feedback backs them; see `docs/COMPLIANCE_AND_QA.md` §4, `docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md`, `docs/qa/rc8/RETAKE_SIGNOFF.md`).
- [x] **Run `tools/content_factory/packs/line_01_story_fix.json` (`11` clips) — DONE (rc4):** Line-1 story fixes merged (8 silent/truncated re-runs + lead trims + dedupe); `ep09_t2_cmn` is now male `M2_male_clear` (text `行，算你十八块吧，拿好啊！`).
- [x] **Zero-TTS-fallback batch — DONE:** all Lines 2–5 story/share-card/review-card clips bundled → `286 audio files · 312 clip IDs`, `78/78` review sides and `28/28` share cards fully offline; `verify_kotlin_sync.py --strict-assets` exits `0`, `check_audio_pack.py --strict` passes `312/312` (`3,528,372` B).

### D. Accessibility & P2 Polish (From 5-City Expert Audits)
- [ ] Add `Role.Tab` + `selected` semantics on Metro Line Strip, Lesson Chat Switchboard, and Review / Share / Pocket Cinema filter chips.
- [ ] Strip English prefixes (`"TW: "`, `"CN: "`, `"HK: "`, `"Mandarin: "`) before sending `ReviewScreen` `bridgeText` fallback to TTS.
- [ ] Guard `ShareCardScreen` `playingId` using stable `clipId` (instead of `$page`) and strip parenthetical English (`" (potato)"`) from TTS fallback text.
- [ ] Add `contentDescription` on `ShareCardScreen` capsule progress bar and avoid crowding `isTriBridge` (`土豆`) on `360dp` at `1.5×` font scale.
- [ ] Keep `LessonChatScreen` `chatHistory` outgoing bubbles consistent on mid-chat lens switches.
- [ ] Remove unused `stamps` param / unused imports (`CityLine`, `TextOverflow`) in `SettingsAttributionSheet.kt`.
- [ ] Refresh `RailHomeScreen` lock label formatting (`"Complete Ep. 7"` → `"Complete Ep. 07"`, guard `toIntOrNull()`).

### E. Store Listing & Launch Readiness
- [ ] Refresh `docs/play_store/screenshots/` (`01`–`08`) to showcase the **5-city Metro Line Strip**, **Guangzhou / Beijing / Taipei**, and the **3-row `土豆` Tri-Bridge card**.
- [ ] Remove stale `Line2Content`–`Line5Content` line-9 comments claiming those lines are still gated out of `activeLineIds`.
- [ ] Track Google Play **Closed Testing** (**12+ opted-in testers for 14 continuous days**) before applying for Public Production — **pending owner** (tester recruitment + opt-in dates logged in `docs/qa/rc8/PLAY_ROLLOUT.md`; 14 continuous days count from the 12th tester's opt-in).
- [ ] Update `app/build.gradle.kts` AGP version when ready to silence the `compileSdk = 36` AGP `8.6.1` advisory warning.

