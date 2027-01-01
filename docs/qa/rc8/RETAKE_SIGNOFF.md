# JadePass (`玉通`) — `1.0.0-rc8` Retake Final-File Sign-off Matrix

> **Scope (Wave A task A3.3a):** the **11 zh-CN / zh-TW VoxCPM2 retake files** merged 2027-01-01 (mapping to **13 clip IDs**), which closed the 2026-12-31 native-ear review's 11 follow-up files. This matrix is the committed evidence for the final-file retake sign-off; owner audition completed 2027-01-01 (11/11 accepted, 8 Good-with-note accepted as-is), so **286/286 files accepted** is now claimed with the QA-log caveat in `docs/COMPLIANCE_AND_QA.md` §4.
> **Status (updated 2027-01-01):** file facts verified from `tools/build_audio/zh_retake_2027-01-01/qc/qc.json` and `docs/provenance/audio_build_manifest.json`; **owner final audition COMPLETE 2027-01-01 — all 11 final retake files accepted; 8 Good-with-note files accepted as-is**; provenance `qa_status` flipped for all 11 retake entries to `native_ear_reviewed_ok`.
> **Audio is frozen as of this sign-off (2027-01-01)** (no further file/content changes to these 11 files after sign-off without a new build).

---

## 1. Final-File Matrix (11 files → 13 clip IDs)

| # | File | Clip ID(s) | Speaker | Text (manifest) | Consumer / screen | Pick (variant / seed) | Duration | Bytes | LUFS | True peak (dBTP) | TP-capped | Cut | Final SHA-256 | Owner final audition |
| ---: | :--- | :--- | :--- | :--- | :--- | :--- | ---: | ---: | ---: | ---: | :---: | :---: | :--- | :--- |
| 1 | `cmn_rev_fangaau_cmn.ogg` | `rev_fangaau_cmn`, `sc_gz_fan_cmn` | `M1_approved` | 睡觉 | Review card `rev_fangaau` (Line 2, ep08) + Share card `GZ · SLEEP` | A / 20270101 | 0.645 s | 3,735 | −17.1 | −7.3 | no | — | `93a35d5f47859fd301d808d90560e56a4049b021cb2ffa6e3e63620997c9ac70` | ☑ accepted (owner, 2027-01-01) |
| 2 | `cmn_sc_gz_wan_cmn.ogg` | `sc_gz_wan_cmn` | `M1_approved` | 找朋友 | Share card `GZ · FIND` (Line 2) | C / 20270103 | 0.819 s | 4,760 | −16.8 | −7.5 | no | — | `52ef5017477175b647119a78cdf2ad03aa959f011b26b8ab090d7048658e513c` | ☑ accepted (owner, 2027-01-01) |
| 3 | `cmn_sc_gz_zau_cmn.ogg` | `sc_gz_zau_cmn` | `M1_approved` | 不要辣，不加糖 | Share card `GZ · 走 (zau2) = HOLD` (Line 2) | B / 20270102 | 1.425 s | 8,151 | −16.5 | −7.3 | no | — | `5071be985af5ef48d5759972e4dc53f59efeec9359959eba36d2b449bc9fe755` | ☑ accepted (owner, 2027-01-01) |
| 4 | `cmn_ep06_t2_cmn.ogg` | `ep06_t2_cmn` | `M2_male_clear` | 爽快！先点一笼虾饺还是烧卖？ | Line 2 ep06 turn 2 (LessonChat; bridge `Line2Content.kt:55,77`) | C / 20270103 | 3.209 s | 18,975 | −18.3 | −2.9 | no | — | `b10a31abb4af791481c2e683255f4edb0d72e75c4b04e03e985f3c1cbfd1ef9a` | ☑ accepted (owner, 2027-01-01) |
| 5 | `cmn_ep09_t1_cmn.ogg` | `ep09_t1_cmn` | `M2_male_clear` | 这盘萝卜糕刚煎好，二十块一份！ | Line 2 ep09 turn 1 (LessonChat; `Line2Content.kt:229,251`) | A / 20270101 | 2.558 s | 15,272 | −17.2 | −1.5 | no | — | `b789a701d6df58d28a736886e03bfd882413a3ab1b8be0f53bf49340493c1c04` | ☑ accepted (owner, 2027-01-01) |
| 6 | `cmn_ep24_t1_cmn.ogg` | `ep24_t1_cmn` | `M2_male_clear` | 朋友，要不要办张健身卡？今天打折！ | Line 5 ep24 turn 1 (LessonChat; `Line5Content.kt:202,224`) | C / 20270103 | 3.079 s | 18,038 | −17.9 | −1.2 | **yes** | **6.45 s** | `04fcd8fc9cc3025f5a150461c6df8413dfe7b5621e1d2651b93d7912e3324c35` | ☑ accepted (owner, 2027-01-01) |
| 7 | `cmn_ep25_t1_cmn.ogg` | `ep25_t1_cmn` | `M2_male_clear` | 最后一首啦！你唱粤语歌还是国语歌？ | Line 5 ep25 turn 1 (LessonChat; `Line5Content.kt:255,277`) | C / 20270103 | 2.997 s | 17,554 | −18.2 | −1.7 | **yes** | — | `ddb1207826b25e39035562f588f44a2b32601c53bf5adfc75198580556abe559` | ☑ accepted (owner, 2027-01-01) |
| 8 | `cmn_ep11_t2_cmn.ogg` | `ep11_t2_cmn` | `B1_auntie_zhang` | 得嘞！要试试豆汁儿吗？ | Line 3 ep11 turn 2 (LessonChat; `Line3Content.kt:43,65`) | **D** / 20270104 | 2.527 s | 15,029 | −16.9 | −3.1 | no | — | `199b51279d2486a74b779b913c42267f6f1aa2542a365be8bc526ad18b093ee2` | ☑ accepted (owner, 2027-01-01) |
| 9 | `cmn_rev_juele_cmn.ogg` | `rev_juele_cmn` | `B1_auntie_zhang` | 绝了 | Review card `rev_juele` (Line 3, ep14) | C / 20270103 | 0.955 s | 5,580 | −15.2 | −4.2 | no | — | `bc74c8d9dd60a1247cbf527ba1e5e51ec604bbd4c33a453df8f46b18bdd9b133` | ☑ accepted (owner, 2027-01-01) |
| 10 | `cmn_rev_zanmen_cmn.ogg` | `rev_zanmen_cmn`, `sc_bj_zan_cmn` | `B1_auntie_zhang` | 咱们 | Review card `rev_zanmen` (Line 3, ep12) + Share card `BJ · INCLUSIVE WE` | C / 20270103 | 0.616 s | 4,867 | −21.0 | −5.8 | no | — | `39f9b6442425e5aabd1c822b34f68573fdf4fa47ba7e41f0be481fdf7deebce3` | ☑ accepted (owner, 2027-01-01) |
| 11 | `cmn_nm_1_cmn.ogg` | `nm_1_cmn` | `T1_xiao_lin` (`zh-TW`) | 突然飄小雨，夜市裡大家都撐起傘。 | Story `night_market_rain` paragraph `nm_1` Mandarin (`Line4Content.kt:291`) | C / 20270103 | 3.773 s | 23,068 | −17.9 | −1.6 | **yes** | — | `13adb36971c774f7a105a48682e864ea0f0aee39d2b1ec048c9555d22635cfdc` | ☑ accepted (owner, 2027-01-01) |

**Totals:** 11 files / 13 clip IDs; total bytes **135,029 B** (sum of the 11 `bytes` values in `qc.json`); 3 files TP-capped (`ep24_t1`, `ep25_t1`, `nm_1`); decoded true-peak max **−1.2 dBTP**; 0 clipped; `pending_files: []` in `qc.json`.

### Special handling notes

- **`cmn_ep24_t1_cmn.ogg` (take C, cut at 6.45 s):** owner instruction — active speech 0.85–6.19 s was *“something else”*, silence 6.19–6.79 s, matching script 6.79–9.67 s → cut at **6.45 s** → final **3.079 s** (`retake_cut_start_s: 6.45` in provenance). Verify the final file starts cleanly on `朋友，要不要办张健身卡？今天打折！`.
- **`cmn_ep11_t2_cmn.ogg` (take D):** the old take sounded like a male voice; picker audit measured old take f0 **163 Hz** (male-like) vs take D **296 Hz** vs `B1_auntie_zhang` anchor **276 Hz** → female-consistent.
- **`cmn_nm_1_cmn.ogg`:** this file is **`zh-TW`** (Traditional TW text, `T1_xiao_lin`); its `lang` in provenance was aligned from `zh-CN` to `zh-TW` on 2027-01-01 (`nm_1` annotation in `tools/build_audio/zh_retake_2027-01-01/qc/qc.json` + `zh_retake_2027-01-01.json`).
- **Multi-clip files:** `cmn_rev_fangaau_cmn.ogg` updates `rev_fangaau_cmn` + `sc_gz_fan_cmn`; `cmn_rev_zanmen_cmn.ogg` updates `rev_zanmen_cmn` + `sc_bj_zan_cmn` (one file serves both clip IDs; identical text/speaker/lang).

## 2. DSP & Speaker Batches (all 11 files)

- Canonical DSP v2: 48 kHz resample; 0–15 ms transient guard; **−48 dB trim + 25 ms collar**; **8 ms cosine fade-in**; **140 ms post-pad**; speaker-level **ITU-R BS.1770 −17.0 LUFS**; **−1.5 dBTP pre-cap** (0.5 dB codec margin, capped at −1 dBTP) → Opus 48 kHz / 48 kbps VBR.
- Speaker-batch gains (from `qc.json`):
  - `M1_approved` — pre −9.3 LUFS / pre TP −0.0 dBTP → **−7.70 dB** (3 clips)
  - `M2_male_clear` — pre −18.6 LUFS / pre TP −0.7 dBTP → **+1.60 dB** (4 clips incl. `ep24_t1`)
  - `B1_auntie_zhang` — pre −14.0 LUFS / pre TP −0.4 dBTP → **−3.00 dB** (3 clips)
  - `T1_xiao_lin` — pre −22.7 LUFS / pre TP −6.4 dBTP → **+5.70 dB** (1 clip)
- Per-clip LUFS outliers (`rev_zanmen` −21.0, `rev_juele` −15.2, `ep06_t2` −18.3) are expected from speaker-batch leveling (same behavior as prior batches).

## 3. Evidence Paths (repo-local)

- QC: `tools/build_audio/zh_retake_2027-01-01/qc/qc.json` (11 clips, gains, pick `variant`/`seed`, duration, bytes, sha256, lufs, true_peak_db, peak_capped, cut_start_s, notes; `pending_files: []`)
- Sanitized scripts: `tools/build_audio/zh_retake_2027-01-01/qc/dsp_zh_retake.py`, `tools/build_audio/zh_retake_2027-01-01/qc/audit_zh_retake.py` (read `feedback/zh_retake_choice.json`; raw takes/anchors are external and not end-to-end runnable from the repo alone)
- Owner take picks: `tools/build_audio/zh_retake_2027-01-01/feedback/zh_retake_choice.json`
- Retake pack/notebook: `tools/build_audio/zh_retake_2027-01-01/zh_retake_2027-01-01.json`, `zh_retake_voxcpm2.ipynb`, `README.md`
- Provenance entries: `docs/provenance/audio_build_manifest.json` (`clips["cmn_<...>.ogg"]` — `retake_take_id`, `retake_seed`, `retake_variant`, `retake_cut_start_s`, `sha256`, `duration_s`, `lang`, `speaker_id`, `qa_status = native_ear_reviewed_ok` (final audition accepted 2027-01-01), `qa_reviewed_on = 2027-01-01`)
- Related zh-HK evidence: `tools/build_audio/pica_full/qc/qc.json` (129 clips: 123 `pica_full` + 1 `pica_tag_b` + 5 retake), `tools/build_audio/pica_full/qc/dsp_pica_merge.py`, `tools/build_audio/pica_full/feedback/`

## 4. Coverage Claims Backed by This Matrix

- **zh-CN / zh-TW:** 145/145 files reviewed — 134 Good accepted (`qa_reviewed_on = 2026-12-31`) + these 11 retakes (`qa_reviewed_on = 2027-01-01`, **owner final audition accepted 2027-01-01**); manifest/provenance buckets `120 zh-CN / 25 zh-TW` files (`129 / 30` clip IDs).
- **zh-HK:** 141/141 verdict-recorded — 129 Pica files (140 clips flagged: pica 87 / tie 38 / vox 11 / bad 4, + 5 retakes) + 12 retained VoxCPM2 files; `rev_wan_yue` unflagged → owner confirmed keep Pica 2027-01-01.
- **Overall:** `286/286` `.ogg` files reviewed, **0 review flags pending** — **286/286 accepted** (141 zh-HK verdict-recorded + 134 zh-CN/zh-TW Good + 11 retake final files accepted 2027-01-01); **286/286 accepted claim allowed after §5 sign-off (completed 2027-01-01)**; `312/312` clip IDs; `3,528,372` B.
- **28/28 share cards + 78/78 review sides offline:** the retake clips are present in `audio_manifest.json` and wired in the content files listed above (this matrix checked the 13 clip IDs). A full “resolve + render” check (every card opens/plays from bundled assets) is **pending emulator verification** (A2.8/A3.5) — not yet executed for rc8.

## 5. Pending Owner Sign-off Items

1. **Audition the 11 final DSP-processed files above** → **DONE 2027-01-01: all 11 accepted** (owner audition via `jadepass_retake_audition/index.html`).
2. **Accept the 8 “Good with minor note” clips as-is** — **DONE 2027-01-01: 8/8 accepted as-is (no retake)** (from `docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md` §2):

| Speaker | File | Clip ID(s) | Text | Owner note (still passed Good) |
| :--- | :--- | :--- | :--- | :--- |
| `M1_approved` | `cmn_ep22_t2_cmn.ogg` | `ep22_t2_cmn` | 今晚约吗？行就扣一，八八！ | `bye bye` |
| `M1_approved` | `cmn_rev_mgoi_mafanni_cmn.ogg` | `rev_mgoi_mafanni_cmn` | 麻烦你 | `ni needs longer` |
| `M1_approved` | `cmn_rev_sj_cmn.ogg` | `rev_sj_cmn`, `sc_sl_sai_cmn` | yyds | `shen needs longer` |
| `M1_approved` | `cmn_rev_zaubing_cmn.ogg` | `rev_zaubing_cmn` | 去冰 | `bing needs longer` |
| `M1_approved` | `cmn_rev_zaulaat_cmn.ogg` | `rev_zaulaat_cmn` | 不要辣 | `la needs longer` |
| `M1_approved` | `cmn_sc_cn_mrt_cmn.ogg` | `sc_cn_mrt_cmn` | 地铁 | `tie needs longer` |
| `M1_approved` | `cmn_sc_cn_vid_cmn.ogg` | `sc_cn_vid_cmn` | 视频 | `pin needs longer` |
| `T1_xiao_lin` | `cmn_m7_1_cmn.ogg` | `m7_1_cmn` | 半夜十二點，台北的便利商店還亮著燈。 | `ban` |

- ☑ Owner accepts the 11 final retake files — owner/date: `Owner (user) — 2027-01-01`
- ☑ Owner accepts the 8 Good-with-note files as-is — owner/date: `Owner (user) — 2027-01-01`
- ☑ Audio/content frozen after this sign-off — date: `2027-01-01`
