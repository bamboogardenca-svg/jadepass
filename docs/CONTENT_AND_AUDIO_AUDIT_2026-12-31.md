# JadePass (`玉通`) — Deep-Dive Content, Script & Audio Audit (`2026-12-31`)

Unified findings from 3 parallel reviews of `1.0.0-rc4` (`4e484d7`):
1. **Cantonese Script & Jyutping Auditor** (`SeedContent`, `StoryContent`, `Line2–5Content`, all `zh-HK` packs & manifest)
2. **Mandarin / Beijing / Taiwan Script Auditor** (`SeedContent`, `StoryContent`, `Line2–5Content`, all `zh-CN`/`zh-TW` packs & manifest)
3. **Full `268`-file `.ogg` Signal & Loudness Auditor** (duration, active RMS, brightness/muffling proxy, internal gaps, leading/trailing silence, clipping)

> **Status:** **Historical audit (rc4 → rc5 input)** — its findings were fixed across **rc5–rc8**; this file is retained as the audit record. For current counts/QA see `docs/COMPLIANCE_AND_QA.md` §4 (`286 audio files · 312 clip IDs`, `3,528,372` B, **286/286 files accepted**, 0 review flags pending — owner final audition accepted all 11 retake files 2027-01-01; 8 Good-with-note accepted as-is) and `docs/ROADMAP_AND_DECISIONS.md`. The original rc5 plan below is historical; do not read “zero files edited yet” as current state.

---

## 1. Executive Summary

| Severity | Count | Biggest Wins |
| :--- | :---: | :--- |
| **🚨 P0 — Broken / Wrong** | **7** | `cmn_story_lf_2.ogg` truncated (`0.54s` for 8 chars); all 5 Line 4 TW Share Cards speak Mainland words (`地铁`/`视频`/`盒饭`) while displaying TW (`捷運`/`影片`/`便當`); 2 wrong Jyutping (`hip3→hip6`, `gin4→kin4`); `微糖` `wēitáng→wéitáng`; `ep_23` missing `“是”字`; `了/和` leaking into Canto `textSc`; **`M2_male_clear` muffled voice baseline** (`0.068` brightness vs `G1_uncle_bo` `0.200`) |
| **⚠️ P1 — Quality / Drift** | **11** | `T1_xiao_lin` `15 dB` volume swing (`-28.0` to `-13.1 dB`); ~25+ clips with `0.3–1.4s` leading dead air; `得了→得嘞！`; `士多/小賣部` logic; `ep_09` register clash (`谢谢惠顾`); 6 TW story paragraphs tagged `zh-CN`; `rf_2_cmn` mixed Trad/Simp; `ep_18` TW voiced by Mainland male `M2`; 26 truncated `BridgePreview` + 3 truncated `StoryParagraph` Jyutping strings; stale `line_01_gaps.json` + polluted manifest `text` fields; **Line 1's 7 review cards (14 clips) still have no `.ogg`** |
| **💡 P2 — Polish** | **10** | Neutral tones & 3+3 sandhi fixes (`rènao`, `wó gǎn`, `déng wǒ`, `huí bu liǎo`, `wó kǎolǜ`, `kèqì`, `dìdao`); changed-tone `變調` notes (`dau6*2`, `cin4*2`, `fong4*2`); `一碟`/`一籠` & `發票` B2B nuance; `唔該/多謝` repetition; `simpleLine()` flattening per-syllable tones across Lines 2–5 |

---

## 2. Audio Signal Audit (`268` Unique `.ogg` Files)

### Speaker Loudness & Brightness Baseline
| Speaker | Files | Active RMS (min / med / max) | Brightness Proxy (min / med / max) | Assessment |
| :--- | :---: | :---: | :---: | :--- |
| `A1_male_clear` (HK) | 68 | `-21.0 / -15.4 / -12.5 dB` | `0.068 / 0.111 / 0.218` | OK level; ~25 clips have **long leading silence (`220–1,400 ms`)** |
| `A2_female_news` (HK) | 24 | `-16.8 / -15.5 / -14.3 dB` | `0.093 / 0.108 / 0.142` | **Very consistent** (`2.5 dB` spread!) |
| `G1_uncle_bo` (GZ) | 24 | `-21.5 / -16.9 / -14.7 dB` | `0.165 / 0.200 / 0.237` | **Bright & crisp**, some `220–760 ms` lead silence |
| `B1_auntie_zhang` (BJ) | 18 | `-23.4 / -16.5 / -14.0 dB` | `0.157 / 0.190 / 0.339` | **Bright & crisp** (`cmn_rev_rang_cmn` `-6.9 dB` outlier) |
| `M1_approved` (CN) | 52 | `-19.0 / -15.6 / -12.8 dB` | `0.089 / 0.121 / 0.179` | Consistent & clear |
| **`M2_male_clear` (CN)** | **23** | `-21.6 / -16.0 / -12.7 dB` | **`0.043 / 0.068 / 0.130`** | **🚨 3× darker/muffled ("numb") vs new anchors!** Includes **truncated `cmn_story_lf_2.ogg`** |
| **`T1_xiao_lin` (TW)** | **27** | **`-28.0 / -19.0 / -13.1 dB`** | `0.065 / 0.218 / 0.267` | **🚨 `15 dB` swing!** `tw_sc_tw_mrt_tw` (`-28.0 dB`), `tw_sc_tw_vid_tw` (`bri=0.065`, `-6.9 dB`) |
| `unknown` (Line 1 legacy) | 32 | `-19.2 / -16.4 / -14.4 dB` | `0.044 / 0.112 / 0.182` | `cmn_ep02_t1` (`bri=0.044`), `cmn_ep03_t2` (`0.060`), `cmn_ep04_t1` (`0.068`), `cmn_ep05_t1` (`0.071`) muffled |

### Top Audio Defects
- **Truncated (MUST re-run):** `cmn_story_lf_2.ogg` (`0.54s` / `0.34s` active for 8-char `"记得谢谢明天的你。"`!)
- **Most muffled / "numb" clips (consider re-taking or gentle presence EQ):**
  - `cmn_ep07_t2_cmn.ogg` (`bri=0.043`), `cmn_ep02_t1.ogg` (`0.044`, too fast), `cmn_ep06_t1_cmn.ogg` (`0.059`), `cmn_ep03_t2.ogg` (`0.060`), `cmn_ep21_t2_cmn.ogg` (`0.061`), `cmn_ep24_t1_cmn.ogg` (`0.061`), `cmn_ep12_t2_cmn.ogg` (`0.061`), `cmn_story_np_2.ogg` (`0.062`), `tw_sc_tw_vid_tw.ogg` (`0.065`), `yue_rev_yp_yue.ogg` (`0.068` + `1,060 ms` lead silence), `cmn_ep04_t1.ogg` (`0.068`), `cmn_ep05_t1.ogg` (`0.071`).
  - *Tip:* Switching `M2_male_clear` lines to a **fresh brighter Mode 2 male anchor** (or gentle `highshelf +3 dB @ 3.5 kHz` + uniform re-leveling) fixes the "numb" tone across the whole male Mandarin cast!
- **Worst leading dead air (fixable 100% locally via `ffmpeg` trim — zero Colab needed!):**
  - `yue_ep12_t1_yue.ogg` (`1,400 ms`), `yue_pb_3_yue.ogg` (`1,320 ms`), `yue_kf_1_yue.ogg` (`1,220 ms`), `yue_rev_yp_yue.ogg` (`1,060 ms`), `yue_ep23_t1_yue.ogg` (`1,020 ms`), `yue_sc_tw_card_yue.ogg` (`1,000 ms`), `yue_sc_tw_tudou.ogg` (`960 ms`), `yue_wg_1_yue.ogg` (`880 ms`), `yue_ep21_t1_yue.ogg` (`860 ms`), `yue_sc_sl_hsr_yue.ogg` (`820 ms`), `yue_story_lf_2.ogg` (`820 ms`), `yue_nm_1_yue.ogg` (`760 ms`), `yue_rev_daaptoi_yue.ogg` (`760 ms`), `yue_ep10_t2_yue.ogg` (`740 ms`), `yue_ep21_t2_yue.ogg` (`720 ms`), `yue_rev_pb_yue.ogg` (`700 ms`), `yue_rev_sj_yue.ogg` (`700 ms`), `yue_kf_2_yue.ogg` (`660 ms`), `yue_sc_bj_jue_yue.ogg` (`660 ms`), `yue_rev_hg_yue.ogg` (`640 ms`), `yue_ep01_waiter.ogg` (`620 ms`), `yue_rev_wt_yue.ogg` (`620 ms`), `yue_ep18_t2_yue.ogg` (`580 ms`), `yue_ep23_t2_yue.ogg` (`580 ms`), `yue_m7_1_yue.ogg` (`580 ms`), `yue_b14_1_yue.ogg` (`560 ms`), `yue_ep09_t2_yue.ogg` (`560 ms`), `yue_ep09_t1_yue.ogg` (`540 ms`), `yue_rev_hl_yue.ogg` (`540 ms`), `yue_rev_haagaau_yue.ogg` (`520 ms`).
- **Worst internal silence gaps (`MID_GAP` 0.86–1.34s):**
  - `yue_rev_zj_yue.ogg` (`1.34s`), `yue_rev_sf_yue.ogg` (`1.24s`), `yue_sc_tw_yw_yue.ogg` (`1.20s`), `tw_ep20_t2_tw.ogg` (`1.00s`), `cmn_kf_2_cmn.ogg` (`0.88s`), `cmn_ep10_t2_cmn.ogg` (`0.88s`), `yue_rev_juele_yue.ogg` (`0.86s`), `tw_ep18_t2_tw.ogg` (`0.86s`).
- **Speaker-level & clip loudness fixes (fixable locally!):**
  - `tw_sc_tw_mrt_tw.ogg` (`-28.0 dB`), `tw_sc_tw_vid_tw.ogg` (`-25.9 dB`), `cmn_rev_rang_cmn.ogg` (`-23.4 dB`), `yue_rev_meishir_yue.ogg` (`-21.0 dB`), `tw_sc_tw_tudou.ogg` (`-13.1 dB`, `+5.9 dB` hot!).

---

## 3. P0 — Script, Reading & Audio-Display Mismatches

1. **All 5 Line 4 Share Cards play Mainland words while displaying TW words** (`Line4Content.kt:324–328`, `batch_cards_2to5.json`, `audio_manifest.json`):
   - `sc_tw_mrt_tw` (shows `捷運` `jiéyùn`, plays `地铁`)
   - `sc_tw_yw_tw` (shows `不會！` `búhuì!`, plays `不客气`)
   - `sc_tw_vid_tw` (shows `影片` `yǐngpiàn`, plays `视频`)
   - `sc_tw_card_tw` (shows `悠遊卡` `Yōuyóukǎ`, plays `交通卡`)
   - `sc_tw_box_tw` (shows `便當` `biàndang`, plays `盒饭`)
   - **Fix:** Convert all 5 to **Tri-Bridge** (HK · Mainland CN · Taiwan Guoyu) like `土豆`! Re-synth TW clips (`捷運`, `不會！`, `影片`, `悠遊卡`, `便當`) as `zh-TW` and Mainland clips (`地铁`, `不客气`, `视频`, `交通卡`, `盒饭`) as `zh-CN` (`M1_approved`).
2. **Wrong Cantonese Jyutping:**
   - `Line5Content.kt:228` (`ep_25`, `dyk_ep25`): `協音 (hip3 jam1)` → **`hip6 jam1`**
   - `Line5Content.kt:327` (`rev_gonbui`, `nuanceCanto`): `NOT gin4!` → **`NOT kin4 (乾隆/乾坤)!`**
3. **TW `微糖` mismatch:** `Line4Content.kt:50` & `:332` show `wēitáng` while audio (`rev_wt_tw`) forces TW `{wei2}{tang2}` → update Kotlin display to **`wéitáng`**.
4. **Broken Mandarin line (`ep_23`):** `Line5Content.kt:142,150` (`ep23_t1_cmn`): `"你知道吗，一个是换个语气词，感觉差好远！"` → **`"你知道吗，一个“是”字换个语气词，感觉差好远！"`** (and `ep23_t2_cmn`: `"再来句“是啦”收尾就满分！"`).
5. **Mandarin leakage in Cantonese `textSc`:** `Line5Content.kt:27` (`带齐了` → **`带齐喇`**) and `:28` (`和电子钱包` → **`同电子钱包`**); also `SeedContent.kt:172` (`係咩？` in `textSc` → `系咩？`).
6. **Slang / digit / polyphone hazards in `synth_text`:**
   - `ep22_t2_cmn`: `扣1` → **`扣一`**
   - `rev_xing_cmn` / `sc_bj_ok_cmn`: bare **`行`** → **`{xing2}`** (`normalize=false`)
   - `ep07_t1_cmn`: **`普洱`** → verify `pǔ'ěr` (or `{pu3}{er3}`)
   - `ep12_t2_cmn`: **`系好安全带`** → verify `jì` (or `{ji4}`)
   - `ep17_t2_tw`: **`中大獎`** → verify `zhòng` (or `{zhong4}`)
   - `ep_12` reply `num`: guard `八一二四` → `{ba1}{yao1}{er4}{si4}` if ever spoken
   - `yyds` (`ep22_t1_cmn`, `sc_sl_sai_cmn`, `rev_sj_cmn`): verify pronunciation on ear QA, or replace `synth_text` with `永远的神`

---

## 4. P1 — Script Naturalness, Locale Tags, Sync & Completeness

- **6 TW story paragraphs tagged `lang: "zh-CN"`:** `nm_1..3_cmn`, `m7_1..3_cmn` (`batch_stories_2to5.json`, `audio_manifest.json`, `Line4Content.kt:285–298`) → re-tag `"zh-TW"` (and add `mandoLangTag` to `StoryParagraph`).
- **Mixed Trad inside Simp story `rf_2_cmn` (`Line2Content.kt:329`):** `"買杯奶茶的發票可以對獎喔！"` (`M1_approved`, `zh-CN`) → convert to Simplified `"买杯奶茶的发票可以对奖喔！"`.
- **Mainland speaker on TW `ep_18`:** `ep18_t1_tw` / `ep18_t2_tw` use `M2_male_clear` — recast to `T1_xiao_lin` or add a male `zh-TW` anchor.
- **Unnatural phrasing upgrades:**
  - `SeedContent.kt:345` (`ep_03`): `"好，冰的去冰！"` → **`"好，柠檬茶去冰！"`**
  - `Line2Content.kt:149,154` (`ep_08`): A-Mei says `士多` then user corrects her → change A-Mei to **`"我哋搵間小賣部買水？"`** (or soften reply)
  - `Line2Content.kt:185` (`ep_08`): `"下次再多发现！"` → **`"下次再多发现几个！"`**
  - `Line2Content.kt:237` (`ep_09`): `"没问题，算你十八块吧，谢谢惠顾。"` → **`"行，算你十八块吧，拿好啊！"`** (also align `Line2Content.kt:246` & `line_02_gz.json` speaker to `M2_male_clear`)
  - `Line3Content.kt:23` (`ep_11` Canto): `"你好，今日食啲咩？"` → **`"你好，今日想食啲咩呀？"`**
  - `Line3Content.kt:54` (`ep_11` BJ): `"得了！"` (sounds dismissive!) → **`"得嘞！要试试豆汁儿吗？"`**
  - `Line4Content.kt:75` (`ep_17` Canto): `"儲電子單"` → **`"要唔要留電子收據？"`**
  - `Line4Content.kt:262` (`ep_20` TW): `"跨城玩"` → **`"下次一起去深圳跟香港玩！"`**
  - `Line5Content.kt:54` (`ep_21` CN): `"切换着聊"` → **`"过了关还可以粤语、普通话随时切换！"`**
  - `Line5Content.kt:267` (`ep_25`): `"超开心，666！"` → **`"太牛了，666！"`**
  - `StoryContent.kt:48,63` (`rt_2`→`rt_3`): add umbrella-offer trigger before `"唔該，我返屋企好近！"`
- **Truncated readings (Kotlin):**
  - **26 `BridgePreview(..., "zh-HK")`** entries drop trailing syllables
  - **3 `StoryParagraph` `cantoReading`** strings truncated: `wg_2` (`Line3Content.kt:286`), `nm_2` (`Line4Content.kt:286`), `b14_2` (`Line5Content.kt:286`)
- **Missing Line 1 Review Card audio:** All 7 `SeedContent.kt` review cards (`rev_mgoi`, `rev_pengdi`, `rev_beibunsyu`, `rev_zaubing`, `rev_siumaai`, `rev_saifan`, `rev_doze` — **14 clips**) still have no bundled `.ogg`.
- **Manifest & pack hygiene:**
  - Strip UI glosses from `audio_manifest.json` `text` (`"尿袋 (HK slang)"`, `"唔該 vs 多謝"`, `"/"` separators)
  - Archive/delete superseded `story_np_*`/`story_lf_*` from `line_01_gaps.json` and duplicate `ep09_t2_cmn` from `line_02_gz.json`
  - Sync `file` fields for the 20 deduped clips in `batch_cards_2to5.json` / `batch_reviews_2to5.json`
  - Remove orphaned `ep03_t2_cmn` once replaced

---

## 5. P2 — Sandhi, `變調` Notes, Glosses & Consistency

- **Pinyin tone/sandhi:** `rènào→rènao` (`tt_1`), `wǒ gǎn→wó gǎn` (`ep_11`), `děng wǒ→déng wǒ` (`ep_12`), `guòqù→guòqu` (`ep_14`), `huí bù liǎo→huí bu liǎo` (`pb_3`), `wǒ kǎolǜ→wó kǎolǜ` (`ep_24`, `sc_sl_no_cmn`), `kèqi→kèqì` (TW `ep_18`), `biàndang→biàndāng` (TW), `dìdào→dìdao` (CN `ep_07`), `StoryContent.kt` citation tones (`宜 yí/yi`, `得 dé/de`).
- **Changed-tone `變調` notes:** `土豆 dau6*2` (`ep_19`), `罰錢 cin4*2` (`ep_18`), `房 fong4*2` (`x_fong`), `泡 pou5` vs `pou3` (`x_baau`), `吧 baa1` vs `baa6` (`x_baa`).
- **Gloss & phrasing polish:** `一碟` = plate vs `一籠` = steamer (`SeedContent.kt:60`); `發票` B2B nuance (`rev_fapiao`); HK `埋單` vs formal/GZ `結賬` (`ep_10`); `dyk_ep08` tie to `士多/雪櫃`; `拼` = pool/combine (not "patch", `rev_daaptoi`); `AA 制`→`AA 吧` (`ep_05`); `真有趣`→`真有意思` (`ep_08`); `地图突然黑屏。`→`黑屏了。` (`pb_1`); `是的呀`→`是啊，对呀` (`rev_haigaa`); `拍一個`→`拍一支影片` (TW `ep_20`).
- **Architecture (larger follow-up):** Upgrade `simpleLine()` in Lines 2–5 to per-syllable `RubySyllable`s so Tone Colors, FSRS Romanization Fade, and word-level lookup work identically across all 5 cities!

---

## 6. Recommended Execution Plan (`1.0.0-rc5`)

1. **Batch 1 — Kotlin, Pack & Manifest Cleanup (local, zero Colab):** Fix ALL P0/P1/P2 text, Jyutping, Pinyin, sandhi, `Tri-Bridge` conversion on the 5 Line 4 Share Cards, 26+3 truncated readings, polluted manifest labels, stale pack entries, and run `lint_content_factory.py` + `verify_kotlin_sync.py`.
2. **Batch 2 — Local Audio Polish (local `ffmpeg`, zero Colab):** Trim leading silence (`> 120 ms` → `25 ms` pre-pad + `8 ms` fade-in) on ~30 clips, clamp internal gaps > `0.6s`, normalize `T1_xiao_lin` & outlier clips evenly to `-16 LUFS` speaker-level (fixes the `15 dB` swing!).
3. **Batch 3 — Single Clean Colab Polish Pack (`polish_rc5.json`, ~35 clips):**
   - `cmn_story_lf_2.ogg` (truncated!)
   - 5 TW Share Cards × 2 tracks (`10` clips: TW `捷運/不會！/影片/悠遊卡/便當` + CN `地铁/不客气/视频/交通卡/盒饭`)
   - Rewritten scripts (`ep23_t1_cmn`, `ep23_t2_cmn`, `ep11_t2_cmn` `得嘞！`, `ep11_t1_yue`, `ep08_t1_yue`, `ep09_t2_cmn`, `ep17_t1_yue`, `ep20_t2_tw`, `ep21_t2_cmn`, `ep22_t2_cmn`, `rf_2_cmn`, `pb_1_cmn` — `12` clips)
   - Most muffled/numb re-takes (optional: switch `M2_male_clear` to a brighter male anchor!)
   - Optional: Line 1's 7 review cards (`14` clips) for 100% app-wide offline audio!
4. **Rebuild `1.0.0-rc5` (`versionCode = 5`)** → verify in Airplane Mode + commit/push!
