# JadePass — Delivery Verification vs UI & Content Analysis + Next-Wave Plan (`2027-01-01`)

> **Post-A3.3a update (2027-01-01, later pass):** the owner completed the final retake audition — **11/11 retake files accepted; 8 Good-with-note clips accepted as-is; provenance all 286 `native_ear_reviewed_ok`; 286/286 accepted is now claimed** (alongside the Pica QA-log caveat). The baseline findings below remain as the verification record at `6beecc0`/Wave A start.
>

> **Scope:** independently verify the rc7/post-rc7 deliverables against the UI review, content/audio audit, and backlog docs; cross-check `ROADMAP_AND_DECISIONS.md` / `DESIGN_DETAIL_V2.md` / `DESIGN_AND_CONTENT_BACKLOG.md`; propose the next waves in priority order.
> **Baseline:** `main` @ `6beecc0` (17 commits ahead of `origin/main`, not pushed) · pack `312` clip IDs / `286` `.ogg` / `3,528,372` B · native-ear review `286/286` files (0 review flags pending; at baseline 275 accepted + 11 retake files pending owner final audition — **post-A3.3a update: 11/11 accepted, 286/286 accepted** (`docs/qa/rc8/RETAKE_SIGNOFF.md`)).
> **Method:** four independent read-only expert subagent audits (UI, content, audio/QA/doc truthfulness, roadmap/design) + main-agent live re-tests on `Pixel_8_Virtual` (API 37, fresh debug build from current source). No source files were edited by the audits; this report records findings only.
> **Bottom line:** the substance of the UI, content and native-ear work is real and the audio gates pass, but **“all UI packets complete” is overstated** (partial items + 2 missed sub-requirements), several learner-facing content strings and factory packs lag the audio that was actually fixed, and multiple live docs are stale. Fix those in the rc8 wave before upload.

---

## 1. Verdict Summary

| Stream | Verdict | Detail |
| :--- | :--- | :--- |
| **UI review deliveries** | **Conditional pass — not “all complete”** | 7 Done · 7 Partial · 0 whole packet missing; 2 missed sub-requirements (warn before `Hidden`; `Aa` on onboarding track picker) + several residual small-text/jargon items. |
| **Content analysis deliveries** | **Mostly genuine, residual debt** | 21 Done · 7 Partial · 2 Open · 5 stale-doc. Core P0/P1 content fixes, 26 X-Ray, 11 stories, 78/78 + 28/28 wiring verified; factory packs drift from final manifest; a few Kotlin strings lag audio; P2 residuals. |
| **Audio / provenance / doc truthfulness** | **Audio pack PASS; truth-sync partial** | 312/312 clip IDs, 286 `.ogg`, 3,528,372 B, all 286 SHA-256 match, 0 orphans, gates exit 0; 0 review flags pending (at baseline 275 accepted + 11 retakes pending; **post-A3.3a update: 286/286 accepted**); but in-app count = 286 (files, not 312 IDs), 6-file `zh-TW`/`zh-CN` manifest drift, 26 null manifest `speaker_id`s, `pica_run` says 141 flagged (actual 140 + rev_wan), several live docs stale. |
| **Live emulator re-test** | **Pass on tested flows** | Home, Aa (incl. new size control), Pass sheet, Search `zau bing`→走冰, Share Cards, Read/X-Ray, Sound Lab, Tone Duel, Episode 02 Bridge + reply, Review, StoryReader — no P0 blocker. |

---

## 2. UI Deliveries vs `UI_REVIEW_ENGLISH_LEARNER_2026-12-31.md`

### 2.1 Status matrix

| ID | Status | What is verified / what is partial |
| :--- | :--- | :--- |
| P1-01 Reading aids | **Partial** | `ROMANIZATION_ONLY` ("Reading only"), plain checks, `ReadingTextSize` (`Standard`/`Large`/`Extra large`, 14sp base) + persistence (`PrefsStore` key `reading_text_size`, `BackupManager`) are wired to `RubySentenceFlow`, chat, story, review, WordGloss, onboarding gloss, and Aa preview. **Missing:** confirmation/warning before selecting `Hidden` ("No reading"); the "14sp minimum" claim is not global (see §2.2). |
| P1-02 Entry points | **Done** | `Pass 1/25` + contentDescription; top-level `Language track` row (`SettingsAttributionSheet.kt`). |
| P1-03 Onboarding | **Partial** | Order screen has `Aa`, English gloss, romanized tips, new CTAs and speed labels. **Missing:** `Aa` on the initial track-picker screen (`OnboardingTrackScreen` has no `onOpenAa`). |
| P1-04 Aa labels | **Done** | Plain labels/helpers/theme names; romanized HK glyph note. Minor abbreviation (`Hong Kong Trad` / `Mainland Simp`). |
| P1-05 X-Ray | **Partial** | Picker chips are glyph + Jyutping + gloss; 26 items/notes largely romanized. Residual bare-Hanzi component roles in `Line5Content` (`x_zung`, `x_zyu`) and `SeedContent` WordEntry `形聲字`. |
| P1-06 Bridge/Story | **Done** | Bilingual bridge summaries; StoryReader Mandarin via `RubySentenceFlow` + `Play Mandarin` + hint. |
| P1-07 Dictionary search | **Done** | NFD normalization, syllable-exact Jyutping/Pinyin ranking, dedupe; exact queries verified (`nǐ hǎo`, `nei5 hou2`, `hai6 me1`, `fan3 gaau3`, `zau bing`, `qùbīng`). Tests cover `plan()`, not SQL ranking. |
| P1-08 Dictionary “Mando” | **Partial** | Fake-Mando hidden in the WordGloss sheet, dedupe/separator/Try chips/`Done` fixed. **Search rows still print `pinyinMark` unconditionally** (`DictionarySearchScreen.kt:256-258`) for entries with no real Mandarin equivalent (~25,358 HK rows) — contradicts the store-listing claim; speaker icon is decorative. |
| P1-09 Sound Lab | **Partial** | `ttsText` real Hanzi on all 16 options; labels `變調 (bin3 diu3)` / `懶音 (laan5 jam1)` romanized. Option schema still inconsistent across drills: some options show Hanzi+gloss, others only romanization (“lei5” / “n → l merger”, “low 21”). |
| P1-10 Naming/jargon | **Partial** | `Cantonese / Mandarin / Bridge` mostly standardized (`Practice ahead`, `Bridge Deck (Cantonese base)`). Residual `Canto`/`Mando` in StoryReader lens + X-Ray reading line, `FSRS-6` in Review empty copy, raw `1.0×/0.75×` StoryReader speed, short `cityTag`s. |
| P1-11 Interaction clarity | **Done** | Chat outgoing reading/English, `Hide translations`, `Restart` confirm; Story hint/slow; Review reveal; Tone Duel glosses/`Hear target`/friendly copy/legend. |
| P1-12 Did-You-Know & notes | **Done** | 10 Line 4/5 DYK pills English-first + romanized; bridgeShift bilingual. Residual `走甜/走青` unromanized in one SeedContent note. |
| C2 metadata readings | **Done** | `zhLabelReading` on 24/24 episodes, `titleReading` on 11/11 stories; shown Home/shelf/reader; ep01 station readings hard-coded. |
| P2 quick list | **Partial** | Share Cards title, `Taiwan Mandarin`, Companion copy/tokens/stage/badges/hide rankings, `Hear target`/`AI voice clips`, Quiet Mode copy, `Done`, nav `Home/Share`, `Yuk6 Tung1` done. Residual: `Meaning:` 13sp (not 14–15), `Line2Content` share `lineLabel` still has Hanzi (`GZ · 走 = HOLD`, `ORDER FLIP · 先`), Home tab uses ArrowForward not home icon, Companion radar labels “Characters/Speak” map to savedWords/tone-duel passes (misleading meaning). |

### 2.2 UI gaps to fix / correct (ranked)

1. **Warn before `Hidden`** — `BottomSheets.kt` (`rubyMode` onSelect) applies `HIDDEN` immediately; P1-01 asked for a warning.
2. **`Aa` on onboarding track picker** — `OnboardingScreen.kt:44-48` / `MainActivity.kt:211-218`.
3. **Misleading Mandarin in search rows** — guard `entry.pinyinMark` on real equivalence or label it “literal reading” (`DictionarySearchScreen.kt:256-258`).
4. **“14sp minimum” overclaim** — readings/glosses still 10–13sp in `DictionarySearchScreen.kt:289-305` (11/13sp), `ShareCardScreen.kt:294,433`, `SoundLabScreen.kt:272-276`, `LessonChatScreen.kt:783-784` (hint), `RailHomeScreen.kt:271,466`, `PocketCinemaScreen.kt:322,490`, `XRayLabScreen.kt:163-177` (10sp), plus non-scaled helper text in `BottomSheets`. Either extend sizing/raise critical text or soften the doc wording.
5. **Sound Lab option schema** — normalize Hanzi/reading/gloss columns across all drills (`SeedContent.kt:617-703`, `SoundLabScreen.kt`).
6. **Residual naming** — `PocketCinemaScreen.kt:700` (`Canto/Mando` lens), `XRayLabScreen.kt:213`, `ReviewScreen.kt:142` (`FSRS-6`), `PocketCinemaScreen.kt:453-455` speed, short city tags.
7. **P2 residual** — Share `lineLabel` Hanzi (`Line2Content.kt:343,347`), `Meaning:` size 13sp, Companion radar axis labels/semantics (`CompanionPassScreen.kt:380-386`), Home tab icon.
8. **360dp / large-font risk** — 4-option `SegmentedSettingRow` (12sp, maxLines=1) may truncate `Fade mastered / Reading only` at 360dp; segments are 44dp (<48dp); `RubySentenceFlow` `overflow = Clip` at `Extra large` (1.45×) and Review `28sp` Hanzi may clip. Needs device matrix check.
9. **Docs overclaim** — `docs/UI_REVIEW_ENGLISH_LEARNER_2026-12-31.md:95` says all packets complete; either fix items above or narrow wording; line 93's old “Still open” list should be removed/marked historical.
10. **Tests** — no BackupManager/Prefs/UI tests for the new `ReadingTextSize` field; add round-trip test with `BackupManager` (Room remains v1; verified `UserDatabase` unchanged).

---

## 3. Content Deliveries vs `CONTENT_AND_AUDIO_AUDIT_2026-12-31.md` + Content Backlog

### 3.1 Verified Done
- P0-1 TW share cards (Tri-Bridge speakers), P0-2 `hip3→hip6`/`gin4→kin4`, P0-3 微糖, P0-4 ep23 “是”字, P0-5 Canto `textSc` leaks; P1 TW paragraph re-tags, `rf_2_cmn` simplified, ep18 recast (clips), 26+3 truncated readings, Line-1 7 review cards/14 clips; P2 glosses/phrasing; 7 WordEntry glosses; 128 bilingual bridges (96 `BridgePreview` + 32 story notes); 27 share chips/Tri-Bridge/`Taiwan Mandarin`/13 `bridgeShift`; 10 new X-Ray families (16→26, test asserts 26, live picker verified); 10 DYK pills Line 4/5 romanized; 24/24 episode + 11/11 story readings; 11 stories; 78/78 review sides + 28/28 share cards wired to bundled audio; 8 Good-with-note clips unchanged.

### 3.2 Gaps / overclaims (ranked)
1. **Factory packs drift from the final audio manifest (medium-high rebuild risk).** Examples: `line_02_gz.json` `ep08_t1_yue` still “士多” vs manifest “小卖部”; `line_03_bj.json` old ep11 texts; `line_04_tw.json` ep17/ep20 old; `line_05_slang.json` ep22/ep23 old; `line_01_story_fix.json:132` old ep09 “谢谢惠顾”; `batch_cards_2to5.json` 36 file/text drifts, `batch_reviews_2to5.json` 3, `batch_stories_2to5.json` 2; `lint_content_factory.py` 3 `yyds` warnings. Re-syncing/retiring these packs before any regeneration is important.
2. **Kotlin text lags re-recorded audio (medium):**
   - `Line5Content.kt:93,108-109` still `扣1，88` / options, while `audio_manifest` `ep22_t2_cmn` says `扣一，八八`.
   - `Line2Content.kt:226` ep09 bridge preview still `谢谢惠顾` (audio/manifest `拿好啊！` for `ep09_t2_cmn`).
   - `Line4Content.kt:244,252` ep20 `跨城玩` still in Canto line/bridge preview while TW audio says `去深圳跟香港玩`.
   - `Line4Content.kt:126` ep18 `speakerId = "M2_male_clear"` while recast clips use `T1_xiao_lin`.
3. **P2 residuals (low-medium):** missing `罰錢 cin4*2` changed-tone note (`Line4Content.kt:138-146`); `Line5Content.kt:198,210` still `wǒ kǎolǜ` (should `wó kǎolǜ`); `simpleLine()` for Lines 2–5 still flattens to a single `AcousticTone.MID` syllable, disabling tone colors/FSRS fade there (P2 “per-syllable simpleLine” open).
4. **Unromanized Hanzi outside C1 scope (low-medium for zero-Hanzi persona):** `Line3Content.kt:180` DYK (`扫你`, `表情包`, `貼圖`), `Line3Content.kt:233` (`充电宝`), some `Line2Content` DYK/notes; `AudioPlayer.kt:48` comment still “Taiwan Guoyu”.
5. **Manifest / ID hygiene (low):** `rev_mgoi_cmn` is an unused clip ID (file used by `sc_gz_thanks_cmn`); `verify_kotlin_sync.py --strict-assets` explicitly checks only 98 Lines 2–5 IDs (Line-1/L0/story IDs resolve implicitly); `ContentRegistryTest` only asserts `>=` counts for stories/reviews/shares (X-Ray exact 26).
6. **Backlog items not implemented (optional, not regressions):** 8/4 fortune and 菠蘿油 DYK topics; 房間/間房 false-friend card; `story_receipt_fortune` `lineId=line_gz`/`cityTag=TW` ambiguity.
7. **Stale docs/comments:** `CONTENT_AND_AUDIO_AUDIT_2026-12-31.md:8` still “zero files edited yet”; `README.md:1,9` (`1.0.0-rc5`, `versionCode 5`); `ContentRegistry.kt:13` comment (`310/310`, 284 files, `26/28` share cards); `DESIGN_AND_CONTENT_BACKLOG.md:62,164,168,181-182` unchecked done items; `DEEPSEEK_HANDOFF_2026-12-31.md:270-281,312` still claims 4 cards/7 clips TTS-fallback remain (false).

---

## 4. Audio / Provenance / Doc Truthfulness

### 4.1 Passes (verified by independent hash/count sweep + gates)
- `312` manifest clip IDs, `286` unique `.ogg`, `0` orphans, `0` duplicate IDs, both `audio_manifest.json` copies byte-identical, total bytes `3,528,372` == provenance `total_bytes`.
- **286/286 SHA-256 hashes match** actual files; `check_audio_pack.py --strict` exit 0 (`312/312`, `3445.7 KB`, `hash_mismatches=0`); `verify_kotlin_sync.py --strict-assets` exit 0 (286 pack entries).
- Native-ear status (final): 286/286 carry `qa_status = native_ear_reviewed_ok` (275 prior incl. 3 legacy backfilled + 11 retake entries updated after A3.3a sign-off 2027-01-01); **0 review flags pending; 286/286 accepted**; zh-HK 141 files = 129 Pica + 12 retained VoxCPM2; zh-CN/TW 145 = 134 Good + 11 retakes with `retake_take_id`/`seed`/gain/LUFS/true-peak (final DSP files owner-final-audition accepted 2027-01-01 per `docs/qa/rc8/RETAKE_SIGNOFF.md`); `rev_wan_yue` note keep Pica; `ep24_t1` `retake_cut_start_s: 6.45`, `duration_s: 3.079`; `ep11_t2` retake D.
- Retake QC: gains M1 −7.70 / M2 +1.60 / B1 −3.00 / T1 +5.70 dB; 3 TP-capped; decoded TP max −1.2 dBTP; clipped 0; per-clip LUFS outliers (`rev_zanmen` −21.0, `rev_juele` −15.2, `ep06_t2` −18.3) are expected from speaker-batch leveling (same as prior batches).

### 4.2 Discrepancies / overclaims
1. **In-app runtime clip count is 286, not 312** — `MainActivity.kt:463` passes `state.totalClipCount` = `AudioPlayer.clipCount` = `presentClipCount` = count of `.ogg` files (286), while `COMPLIANCE_AND_QA.md:16` claims dynamic `clipCount` (312); live Pass sheet shows **“Audio Pack (286 clips)”** and Tone Duel **“286 AI voice clips”**. Store listing says “312 offline Opus clip IDs across 286 files”. Fix wording or expose both numbers (“286 files · 312 clip IDs”).
2. **6-file language drift** — `audio_manifest.json` (both copies) marks `cmn_m7_1..3_cmn.ogg` and `cmn_nm_1..3_cmn.ogg` as `lang:"zh-TW"`, while provenance, `batch_stories_2to5.json`, and `zh_retake_2027-01-01.json` say `zh-CN`. Decide correct bucket and align all three; document bucket counts (126 zh-CN + 19 zh-TW per provenance, or 120/25 per manifest).
3. **26 manifest entries have `speaker_id: null`** (11 zh-CN + 15 zh-HK) while provenance backfills 26 (14 `legacy_v1_1`, 10 `A1_male_clear`, 2 `A2_female_news`). `tools/build_audio/pica_full/README.md:12` wrongly says all 15 zh-HK legacy are `provenance legacy_v1_1`. Backfill or document.
4. **`pica_run.native_ear_review` metadata says “141 zh-HK plain clips flagged”** — archived feedback has **140 flagged** (A1 89 + A2 28 + G1 23) + `rev_wan_yue` unflagged (owner confirmed keep Pica 2027-01-01). Fix provenance metadata.
5. **QA schema inconsistency** — 3 legacy entries lack `qa_status` (only `qa_listener`); 128/129 Pica entries have `qa_status` only (no listener/date/source; only `rev_wan_yue` has full metadata). Supporting archived feedback exists, but the per-entry record overstates standardization; add a caveat or backfill.
6. **Attribution/About** — `SettingsAttributionSheet.kt` has Pica + VoxCPM2 wording and plain-text repo/privacy URLs; **version/build and tappable links/About label are not present yet** (correctly queued for rc8). Default param `clipCount: Int = 312` is inconsistent with runtime value 286.
7. **Stale live docs (fix in doc pass):**
   - `COMPLIANCE_AND_QA.md:16` “dynamic clipCount (312)”; `:62` historical row mixes `140/141 flagged` and pre-retake `3,519,623 B`; rows 53–61 still say “pending native ear” with no superseded note.
   - `PICA_FULL_AUDIT_2026-12-31.md:5,141` still says native-ear pending/zh-CN/TW pending; `:138` pre-retake bytes (add note); `:96` “130 Pica + 11 Vox” plan superseded by 129+12.
   - `DEEPSEEK_HANDOFF_2026-12-31.md:5,15,106,352` still HEAD `a5a5233`/rc6/next 7; `:16` rc6 AAB; `:258` 280 files; `:271-281,312` 4 cards/7 clips TTS fallback; `:308-311` metrics P1 already fixed.
   - `README.md:1,9` rc5/versionCode 5; `PRIVACY_POLICY.md:5,13,16` rc6; `DESIGN_AND_CONTENT_BACKLOG.md:180-182` unchecked audio QA; `CANTONESE_TTS_MODEL_RESEARCH…:5` + `MANDARIN_TTS_MODEL_RESEARCH…:5,15-16` pre-Pica baselines (306/280) unlabeled; `ZH_NATIVE_EAR_REVIEW…:7` says all reviewed files `qa_reviewed_on=2026-12-31` though 11 retakes are 2027-01-01 (retake section documents it).
   - `_staging/` is untracked: docs cite `_staging/zh_retake_merge_out/qc.json` and `_staging/dsp_*.py`, so QC evidence is not reproducible from the repo — commit/move evidence (e.g., `tools/build_audio/zh_retake_2027-01-01/qc/`) or summarize in doc.
   - Wording: README/PLAY_STORE say “129 zh-HK clips … 12 keeps” — these are files (140/13 clip IDs).
   - `README.md:14` / `PLAY_STORE_LISTING.md:31` mention 129/12; keep files vs IDs distinction explicit.

---

## 5. Live Emulator Re-Test (main agent, Pixel_8_Virtual API 37, debug build from `6beecc0`)

| Flow | Verified |
| :--- | :--- |
| Home | `Pass 25/25` (+ contentDescription), `Aa`, full city names (`Hong Kong / Guangzhou / Beijing / Taipei`), episode metadata readings (`約朋友出街 joek3 pang4 jau5 ceot1 gaai1`), Sound Lab/Tone Duel shortcuts |
| `Aa` sheet | `Reading & translation size` with Standard / Large / Extra large; preview shows reading + translation; **Large** scales reading bounds 92→113 px and translation 667→801 px; persists after Done → reopen; restored Standard (`_staging/ui_fontsize_*.png`, `_staging/ui_fontsize_*.xml`) |
| Pass sheet | `JadePass · 玉通 (Yuk6 Tung1)`, `Passport, Backup & Credits`, `Language track` row, `Offline Backup`, `Open-Source & Data Notices`; expanded shows dictionary + `Audio Pack (286 clips)` Pica/VoxCPM2 attribution + privacy URL (plain text) |
| Search | chip `zau bing` → top result `走冰` (rendered `去冰` under active Mainland Simp profile), `zau2 bing1 · qùbīng`, “no ice; hold the ice (drink order)”, Canto↔Putonghua line |
| Share | `Share Cards`, `Card 1 of 28`, romanized chips/English senses, `Meaning: "He / she is eating."`, `Share Card (PNG)` |
| Read / X-Ray | `0 of 11 stories`, title readings; X-Ray picker chips glyph+Jyutping+English; detail romanized (`形聲字 (jing4 sing1 zi6)`), sound family, trace pad |
| Sound Lab | header, `Speed 1.0×`, drill options `八/baat3/eight`, `霸/baa3/dominate` |
| Tone Duel | `How this works`, target gloss `si1 · poem`, `Hear target`, 5–4–3–2–1 labels, friendly tone descriptions, `286 AI voice clips` |
| Episode 02 | `Hide translations`, `Speed 1.0×`, `Aa`, `Wing · Bridge`, bilingual Bridge summary, Mandarin pinyin, reply option readings/English; after selecting `得啦！` outgoing bubble shows `得啦！ / dak1 laa1 / Sure, I'm free!` |
| Review | `Bridge Deck (Cantonese base)`, `All due`, full city names, `Tap to reveal`, hint, `Recall tone & meaning first` |
| StoryReader | title reading, `Hide translations`, `Aa`, `Speed 1.0×`, `Tap paragraph = play · Hold = slow (0.75×)` |

**Live caveats:** audio playback not audible on headless emulator (`ERROR_CODE_AUDIO_TRACK_INIT_FAILED` artifact); no 360dp / `fontScale 1.5×` matrix yet; emulator had `Mainland Simp` active (explains `去冰` glyph rendering for `走冰`).

---

## 6. Roadmap & Design Cross-Check → Next Waves in Priority

### 6.1 Current state reconciliation
- **Done:** Waves 0–4 core + Waves 7b–9 five-city content (25 episodes, 11 stories, 28 share cards, 39 review cards, 26 X-Ray); rc3–rc7 + English-learner U1–U4/C1/C2/P2 + Reading & translation size; native-ear review 286/286 accepted (0 review flags pending; 275 prior + 11 retakes accepted 2027-01-01), Line-1 closure; P1 Companion metrics (`1ee846c`).
- **Open:** rc8 packaging + About block; Stage 4/5 thresholds (bug: `600 stable` + `50 bridge` and `1,200 stable` exceed 78 card-sides / 39 cross-bridge pairs — unreachable); physical-device QA; Play Closed Testing (12+ testers/14 days); stale store screenshots (Dec 30/rc3); release gates (preflight only warns on missing signing; `verify_kotlin_sync` covers only 98 Lines 2–5 IDs); P2 tech debt; post-1.0 social/`char_xray.db`/fonts/etc.

### 6.2 Recommended waves (priority order)

**Wave A — rc8 release readiness (Priority 0, S–M; start now)**
1. **A1 Truth/data consistency (from this verification):**
   - Fix Kotlin text vs audio: `Line5Content` `扣1/88` → `扣一/八八`; `Line2Content` ep09 bridge `谢谢惠顾` → `拿好啊`; `Line4Content` ep20 `跨城玩`; ep18 `speakerId`; `cin4*2` note; `wó kǎolǜ`.
   - Re-sync/retire drifting factory packs (`line_02_gz`, `line_03_bj`, `line_04_tw`, `line_05_slang`, `line_01_story_fix`, `batch_*`); clear 3 `yyds` warnings.
   - Align manifest `lang` for the 6 T1 files; backfill 26 null `speaker_id`s (or document); fix `pica_run` 140/141/rev_wan; add `qa_status` to 3 legacy entries; move QC (`_staging` dsp/qc) into `tools/build_audio/zh_retake_2027-01-01/` or docs.
   - Fix in-app clip-count wording (`286 files · 312 clip IDs`) + `COMPLIANCE_AND_QA.md:16/62`; sync stale live docs (`README`, `PRIVACY_POLICY` version, `DEEPSEEK_HANDOFF`, `ContentRegistry.kt` comment, `DESIGN_AND_CONTENT_BACKLOG` checkboxes, `PICA_FULL_AUDIT` status, `UI_REVIEW` line 93/95, research baselines, `ZH_NATIVE…` date nuance).
2. **A2 UI gap fixes (mostly small):** warn before `Hidden`; `Aa` on onboarding track picker; guard `pinyinMark` (or label literal reading); Sound Lab option schema (Hanzi + reading + gloss consistently); romanize `Line2Content` share `lineLabel`; replace residual `Canto/Mando`, `FSRS-6`, story speed `1.0×`; Share `Meaning:` 14–15sp; Companion radar label semantics; extend 14sp+ sizing to key residual small text OR narrow the claim; check/fix 360dp + Extra-large clipping (segmented rows, RubySentenceFlow `overflow`).
3. **A3 rc8 package:** **About block** in `SettingsAttributionSheet.kt` (version/build, explicit About, tappable repo/privacy URLs, changelog/credits); bump `app/build.gradle.kts` to `1.0.0-rc8` / `versionCode 8`; rebuild + sign AAB from current assets (rc7 AAB 53,584,238 B predates 11 retakes); re-run unit tests + gates + emulator spot checks; update `PLAY_STORE_LISTING` rc8 notes/checklist; **push origin** (17 commits ahead).
   - *Exit:* signed rc8 AAB contains 286 `.ogg` / 3,528,372 B and passes gates; About shows rc8/8; no “all complete” overclaims; Closed Testing started.

**Wave B — Pre-Production hardening & device QA (Priority 1, M/L; runs during Closed Testing, blocks Production)**
- **Thresholds:** rescale Stage 4/5 in `MasteryIncentives.kt` + copy (`unlockHint`), update `MasteryIncentivesTest`. Proposal: Stage 4 `stableCards ≥ 50` + `bridgeCards ≥ 20`; Stage 5 `stableCards ≥ 70` + `completedStories ≥ 10` (max 78 sides / 39 cross-bridge pairs). Confirm units before coding.
- **Gates/tests:** make `preflight_check.sh` hard-fail missing release signing; extend `verify_kotlin_sync.py --strict-assets` to Line-1/L0/story/card IDs; add BackupManager round-trip, Prefs/study metrics, dictionary extraction/search, ViewModel/undo tests; tighten `ContentRegistryTest` exact counts; optional Compose smoke tests.
- **Device matrix:** physical phones — `zh-HK`/`zh-TW`/`zh-CN` in airplane mode, TalkBack, `360dp` + `fontScale 1.5×`, API 26–36 edge-to-edge, Bluetooth stop/tails; Play Closed Testing 12+ testers × 14 continuous days.
- **Store assets:** refresh 8 Play screenshots from rc8 (current are Dec 30/rc3-era; `build_store_assets.py` expects untracked `rc3_*.png`).
- **Security:** rotate keystore password into password manager.

**Wave C — Polish & engineering debt (Priority 2, M; do before Production where low-risk)**
- Light-theme splash (`res/values/themes.xml` currently dark parent); remaining sub-48dp tap targets / clipped strips; `WordOfTheDayWidget` preview/dark-only; backup error Snackbars; `SettingsAttributionSheet` naming/unused-import cleanup; `AudioPlayer.kt` main-thread manifest read → IO; AGP `8.6.1`→`8.9+/8.10+` + R8 re-verify; root `LICENSE`; per-syllable `simpleLine` upgrade for Lines 2–5 tone colors/FSRS fade; optional content backlog (8/4 fortune, 菠蘿油 DYK, 房間/間房 false friend); clean `_staging`.

**Wave D — Post-launch content/platform (Priority 3, L; after Production)**
- Wave 5b optional social sync; 2-tier `char_xray.db` + next X-Ray families; more Pocket Cinema stories/cards; HSK 3.0 / Cifu only after license checks; subset regional fonts; ambient soundscapes; `sherpa-onnx` shadowing (license audit); stroke-order pack; KMP iOS; CI/CD.

### 6.3 User decisions needed
1. **Push `origin/main`?** (17 commits ahead) — recommend yes after rc8 commit; never stage `_staging/`.
2. **Stage 4/5 threshold numbers** — choose above proposal (current 600/50 & 1,200 impossible).
3. **Play rollout timing** — start Closed Testing with rc8 now (12+ testers / 14 days), promote after Wave B device QA; staged rollout 10% → 50% → 100%.
4. **Accept 8 Good-with-note audio clips as-is** — recommend yes (owner marked Good in the 286-file review; notes recorded; **owner accepted all 8 as-is and the 11 retakes on 2027-01-01**).
5. **Launch scope freeze** — no new content/social/optional TTS before Production; optional DYK/false-friend and 8 clips wait.
6. **App clip-count wording** — prefer “286 audio files · 312 clip IDs” over calling them 286 clips or 312 clips.

### 6.4 Stale roadmap/design lines to correct
- `ROADMAP_AND_DECISIONS.md:18` historical 130/16/46 summary needs “historical wave output” footnote; `PLAY_STORE_LISTING.md:28-37,52` rc7 notes/AAB checklist → rc8; `COMPLIANCE_AND_QA.md:62` historical row vs 64/66 current; `DESIGN_AND_CONTENT_BACKLOG.md:62,116-120,164-170,179-182` old 3 stories / old DSP draft (`-35 dB`, 60 ms cut, −18 dBFS RMS) / 98-clip QA / TTS work; `DESIGN_DETAIL_V2.md:3,14-23,175-182` pre-7b pending text; `DEEPSEEK_HANDOFF_2026-12-31.md:5,15,106,258,270-281,308-314,352`; `README.md:1,9,14`; `PRIVACY_POLICY.md:5,13,16`; `UI_REVIEW…:93,95`; `CANTONESE/MANDARIN_TTS_MODEL_RESEARCH…:5,15-16`.

### 6.5 Risks (top 5)
| Risk | Mitigation |
| :--- | :--- |
| Stale docs/artifacts cause wrong AAB or false “done” claim | Wave A single release manifest: version bump + AAB post-retake check + doc truth-sync; push after. |
| Closed Testing 12×14 days slips | Start rc8 Closed Testing immediately; recruit testers now. |
| Stage 4/5 unreachable progression dead-end | Approve thresholds in Wave B; update copy/tests; boundary tests. |
| Device/TalkBack/large-font regressions after rc7 readability changes | Physical 3-locale/airplane/TalkBack/360dp/1.5×/API 26–36 matrix before Production. |
| Gate blind spots (unsigned preflight exits 0; sync scope partial) | Harden preflight; extend sync coverage; add BackupManager/ViewModel/DAO tests. |

---

## 7. Suggested Immediate Action List (before rc8 build)

1. [ ] Content/text sync fixes (`扣1/88`, ep09 bridge, ep20 `跨城玩`, ep18 speaker, `cin4*2`, `wó kǎolǜ`) + factory pack re-sync/retire + 3 `yyds` warnings.
2. [ ] UI fixes: warn on `Hidden`; `Aa` on onboarding track picker; `pinyinMark` guard; Sound Lab option schema; Line2 `lineLabel`; residual Canto/Mando + FSRS wording; Share Meaning size; Companion radar labels; check 360dp/large-font.
3. [ ] Data truth: manifest language for 6 T1 files; 26 null speaker_ids; `pica_run` 140/141/rev_wan; 3 legacy `qa_status`; commit QC/DSP under tools; in-app count wording.
4. [ ] Doc truth-sync (list §4.2/§6.4).
5. [ ] About block + rc8 bump + signed AAB rebuild + gates/tests/emulator + PLAY_STORE rc8 notes + push.
6. [ ] Stage 4/5 thresholds decision + implementation + tests (Wave B).
7. [ ] Play Closed Testing setup / tester recruitment (user).

*Report generated 2027-01-01 from read-only subagent audits + live emulator session; source tree unchanged by verification (only this report added).*
