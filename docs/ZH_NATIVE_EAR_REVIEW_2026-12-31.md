# JadePass — zh-CN / zh-TW VoxCPM2 Native-Ear Review (`2026-12-31`)

> **Scope:** all **145** bundled zh-CN / zh-TW `openbmb/VoxCPM2` files (**159** clip IDs) — current buckets: **120 zh-CN files (129 clip IDs) + 25 zh-TW files (30 clip IDs)** (the review sheets at authoring time had bucketed 126 zh-CN + 19 zh-TW because the 6 T1 files `cmn_m7_1..3_cmn.ogg`, `cmn_nm_1..3_cmn.ogg` were mis-tagged `zh-CN`; all 6 are `T1_xiao_lin` Traditional TW text and were aligned to `zh-TW` on 2027-01-01 — see `docs/COMPLIANCE_AND_QA.md` §4 and `tools/build_audio/pica_full/README.md`).
> **Reviewer:** project owner (native listener) · local date **2026-12-31**.
> **Sheets:** `zh_review_index.html` → `zh_review_{M1_approved,M2_male_clear,B1_auntie_zhang,T1_xiao_lin,other}.html` (built from `tools/build_audio/audio_manifest.json` + `docs/provenance/audio_build_manifest.json`; local review files, not committed).
> **Raw feedback (archived):** `tools/build_audio/zh_native_review_2026-12-31/` (`zh_review_flags_<group>.json` × 5 + derived `zh_review_summary.json`).
> **Provenance:** the 134 Good files carry `qa_listener = "User (native)"`, `qa_reviewed_on = "2026-12-31"` and `qa_status = "native_ear_reviewed_ok"`; the **11 retake files** were adopted on **2027-01-01** after owner take picks and **owner final audition accepted 2027-01-01** (`docs/qa/rc8/RETAKE_SIGNOFF.md`); they now carry `qa_reviewed_on = "2027-01-01"`, `qa_status = "native_ear_reviewed_ok"`, `qa_note = "Final retake audition accepted by owner 2027-01-01 (A3.3a)"`, `retake_take_id` / `retake_seed` / `retake_variant` in the same file. The 3 legacy zh-HK entries (`yue_ep03_t1.ogg`, `yue_l0_nei5.ogg`, `yue_l0_sik6.ogg`) were backfilled 2027-01-01 with `qa_status = "native_ear_reviewed_ok"` + `qa_reviewed_on = "2026-12-31"` (see `docs/COMPLIANCE_AND_QA.md` §4 coverage for the Pica-schema caveat).

---

## 1. Result Summary

| Sheet / speaker | Files | Clips | Good | Bad | Unsure | No verdict | With notes |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| `M1_approved` (zh-CN) | 79 | 84 | 76 | 1 | 1 | 1 | 8 |
| `M2_male_clear` (zh-CN) | 13 | 13 | 9 | 1 | 3 | 0 | 3 |
| `B1_auntie_zhang` (zh-CN) | 17 | 21 | 14 | 0 | 3 | 0 | 3 |
| `T1_xiao_lin` (all 25 files are `zh-TW`; review sheets showed 19 zh-TW · 6 zh-CN before the 2027-01-01 lang fix) | 25 | 30 | 24 | 1 | 0 | 0 | 1 |
| `other` (`legacy_v1_1`, earlier line-HK baseline) | 11 | 11 | 11 | 0 | 0 | 0 | 0 |
| **Total** | **145** | **159** | **134** | **3** | **7** | **1** | **15** |

- **134 / 145 files Good** (146 / 159 clip IDs) — marked `native_ear_reviewed_ok` (8 of these carry a minor pronunciation note, logged below; owner still passed them).
- **11 files / 13 clip IDs need follow-up** — `Bad` 3, `Unsure` 7, flagged with no verdict 1 → **proposed zh-CN / zh-TW retake pack** (§3).
- `T1_xiao_lin` Taiwanese prosody passed broadly (24/25 Good; only `cmn_nm_1_cmn.ogg` flagged Bad).
- `B1_auntie_zhang` erhua passed (14/17 Good; 3 Unsure, no Bad).

### Manifest status mapping (`docs/provenance/audio_build_manifest.json`)

| Verdict | `qa_status` | Files |
| :--- | :--- | ---: |
| Good | `native_ear_reviewed_ok` | 134 |
| Bad | `native_ear_reviewed_bad` | 3 |
| Unsure | `native_ear_reviewed_unsure` | 7 |
| Flagged, no verdict | `native_ear_reviewed_flagged` | 1 |

`qa_note` carries the owner's note verbatim (e.g. `shuang kuai`, `missing le`, `jiao too short`).

---

## 2. Follow-Up Queue (11 files / 13 clip IDs)

| # | Speaker | File | Clip IDs | Text | Verdict | Owner note |
| ---: | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | `M1_approved` | `cmn_rev_fangaau_cmn.ogg` | `rev_fangaau_cmn`, `sc_gz_fan_cmn` | 睡觉 | — (flagged) | `jiao too short` |
| 2 | `M1_approved` | `cmn_sc_gz_wan_cmn.ogg` | `sc_gz_wan_cmn` | 找朋友 | **Bad** | |
| 3 | `M1_approved` | `cmn_sc_gz_zau_cmn.ogg` | `sc_gz_zau_cmn` | 不要辣，不加糖 | Unsure | |
| 4 | `M2_male_clear` | `cmn_ep06_t2_cmn.ogg` | `ep06_t2_cmn` | 爽快！先点一笼虾饺还是烧卖？ | Unsure | `shuang kuai` |
| 5 | `M2_male_clear` | `cmn_ep09_t1_cmn.ogg` | `ep09_t1_cmn` | 这盘萝卜糕刚煎好，二十块一份！ | Unsure | `first half sentence wrong` |
| 6 | `M2_male_clear` | `cmn_ep24_t1_cmn.ogg` | `ep24_t1_cmn` | 朋友，要不要办张健身卡？今天打折！ | Unsure | `peng you is wrong` |
| 7 | `M2_male_clear` | `cmn_ep25_t1_cmn.ogg` | `ep25_t1_cmn` | 最后一首啦！你唱粤语歌还是国语歌？ | **Bad** | |
| 8 | `B1_auntie_zhang` | `cmn_ep11_t2_cmn.ogg` | `ep11_t2_cmn` | 得嘞！要试试豆汁儿吗？ | Unsure | `sound quality not good`; owner follow-up: *sounds like a male voice* |
| 9 | `B1_auntie_zhang` | `cmn_rev_juele_cmn.ogg` | `rev_juele_cmn` | 绝了 | Unsure | `missing le` |
| 10 | `B1_auntie_zhang` | `cmn_rev_zanmen_cmn.ogg` | `rev_zanmen_cmn`, `sc_bj_zan_cmn` | 咱们 | Unsure | `meng needs longer` |
| 11 | `T1_xiao_lin` | `cmn_nm_1_cmn.ogg` | `nm_1_cmn` | 突然飄小雨，夜市裡大家都撐起傘。 | **Bad** | |

> **Proposed fix:** one VoxCPM2 retake batch (`openbmb/VoxCPM2 @ 7936080b…`, Mode 2 Ultimate Cloning, `cfg_value=1.6`, `inference_timesteps=20`, same anchors `M1_approved` / `M2_male_clear` / `B1_auntie_zhang` / `T1_xiao_lin`) targeting these 11 files; then canonical DSP, acoustic audit, owner A/B review, and pack merge. Multi-clip files (`cmn_rev_fangaau_cmn.ogg`, `cmn_rev_zanmen_cmn.ogg`) update 2 clip IDs each from one re-generated file.
>
> **Retake pass built (2027-01-01):** `tools/build_audio/zh_retake_2027-01-01/` — **35 takes** = 10 files × 3 candidates (A/B/C, seeds 20270101–03) + **`cmn_ep11_t2_cmn.ogg` × 5 candidates (A–E**, extra two because the old take sounds like a male voice), canonical recipe (`cfg=1.6`, `inference_timesteps=20`, `normalize=True`, `retry_badcase=True`), SHA-verified anchors. Notebook `zh_retake_voxcpm2.ipynb`, local bundle `zh_retake_bundle.zip` (scratch file, not committed); uploaded to Drive `jadepass_factory/zh_retake/` (folder `1LQrOf-GOd_5tsCCCGYRuug1LIICewFsE`, bundle `1iJRzU70Jh-BGy3X1IbCaVKVhpE_1Lj-5`, notebook `1e86v5EOY9KOI9iXzILIe9jScgUoRthWp`). Outputs are raw WAVs (external, not committed); canonical DSP + A/B picker follow after the owner's run.
>
> **Retake outcome (2027-01-01):** owner reviewed all 35 takes in `zh_retake_picker.html` and exported `zh_retake_choice.json` (11/11 chosen; archived `tools/build_audio/zh_retake_2027-01-01/feedback/zh_retake_choice.json`). **11 / 11 merged** via canonical DSP (repo-local evidence: `tools/build_audio/zh_retake_2027-01-01/qc/dsp_zh_retake.py`, `qc/audit_zh_retake.py`, `qc/qc.json`; scripts read the feedback JSON; raw takes/anchors external): `cmn_rev_fangaau_cmn`←A, `cmn_sc_gz_wan_cmn`←C, `cmn_sc_gz_zau_cmn`←B, `cmn_ep06_t2_cmn`←C, `cmn_ep09_t1_cmn`←A, `cmn_ep25_t1_cmn`←C, `cmn_ep11_t2_cmn`←**D** (picker audit: old take f0 163 Hz male-like vs D 296 Hz / B1 anchor 276 Hz), `cmn_rev_juele_cmn`←C, `cmn_rev_zanmen_cmn`←C, `cmn_nm_1_cmn`←C, **`cmn_ep24_t1_cmn`←C with the non-matching first half cut** (owner instruction: active speech 0.85–6.19 s was *"something else"*, silence 6.19–6.79 s, matching script 6.79–9.67 s → cut at 6.45 s → 3.08 s final). Speaker-batch gains: M1 −7.70 dB · M2 **+1.60 dB** (4 clips incl. ep24) · B1 −3.00 dB · T1 +5.70 dB; −1.5 dBTP pre-cap (3 capped: `ep24_t1`, `ep25_t1`, `nm_1`); decoded true peak max **−1.2 dBTP**; 0 clipped. Pack total **3,528,372 B** (`3445.7 KB`; `312/312` clip IDs, `286` `.ogg`). Final-file SHA-256 / duration / LUFS / true-peak matrix: `docs/qa/rc8/RETAKE_SIGNOFF.md` (**owner final audition accepted 2027-01-01: 11/11; 8 Good-with-note accepted as-is**).

### Good with minor notes (8 files — no retake required)

| Speaker | File | Clip IDs | Text | Note |
| :--- | :--- | :--- | :--- | :--- |
| `M1_approved` | `cmn_ep22_t2_cmn.ogg` | `ep22_t2_cmn` | 今晚约吗？行就扣一，八八！ | `bye bye` |
| `M1_approved` | `cmn_rev_mgoi_mafanni_cmn.ogg` | `rev_mgoi_mafanni_cmn` | 麻烦你 | `ni needs longer` |
| `M1_approved` | `cmn_rev_sj_cmn.ogg` | `rev_sj_cmn`, `sc_sl_sai_cmn` | yyds | `shen needs longer` |
| `M1_approved` | `cmn_rev_zaubing_cmn.ogg` | `rev_zaubing_cmn` | 去冰 | `bing needs longer` |
| `M1_approved` | `cmn_rev_zaulaat_cmn.ogg` | `rev_zaulaat_cmn` | 不要辣 | `la needs longer` |
| `M1_approved` | `cmn_sc_cn_mrt_cmn.ogg` | `sc_cn_mrt_cmn` | 地铁 | `tie needs longer` |
| `M1_approved` | `cmn_sc_cn_vid_cmn.ogg` | `sc_cn_vid_cmn` | 视频 | `pin needs longer` |
| `T1_xiao_lin` | `cmn_m7_1_cmn.ogg` | `m7_1_cmn` | 半夜十二點，台北的便利商店還亮著燈。 | `ban` |

---

## 3. zh-HK Residual (from the Pica full review)

- 129 Pica files + 12 retained old VoxCPM2 zh-HK files were reviewed 2026-12-31 in the Pica full sheet (`tools/build_audio/pica_full/feedback/`). **140/141 clips were flagged.**
- **Resolved 2027-01-01:** the 1 un-verdicted clip `yue_rev_wan_yue.ogg` (`rev_wan_yue`, 搵, `G1_uncle_bo`, Pica full-run take) was A/B-checked by the owner in `yue_rev_wan_check.html` → **keep Pica**; provenance updated to `native_ear_reviewed_ok` (`qa_reviewed_on = 2027-01-01`). **141/141 zh-HK clips verdict-recorded.**
- The 9 retained VoxCPM2 zh-HK files adjudicated in that review (`ep10_t1_yue`, `rev_gitzoeng_yue`, `tt_3_yue`, `ep23_t2_yue`, `ep25_t1_yue`, `pb_1_yue`, `pb_3_yue`, `sc_sl_hsr_yue` — owner preferred Vox; `rev_nin_yue` — owner kept old Vox after Pica bad/retake) are now marked `native_ear_reviewed_ok` in provenance (previously still pending by omission). The 3 legacy v1.1 files (`yue_ep03_t1.ogg`, `yue_l0_nei5.ogg`, `yue_l0_sik6.ogg`) already carried `User (native)`; on 2027-01-01 they also received `qa_status = "native_ear_reviewed_ok"`, `qa_reviewed_on = "2026-12-31"` and `qa_note = "Pica review 2026-12-31: owner kept legacy VoxCPM2 take"` so all 286 provenance entries now carry `qa_status`.

---

## 4. Outcome After Sync

- **zh-CN / zh-TW:** 145 / 145 files reviewed: 134 Good listened 2026-12-31 (**134 Good**); **11 retakes adopted and owner-final-audition accepted 2027-01-01** (`ep24_t1` = candidate C trimmed to matching second half).
- **zh-HK:** **141 / 141 files verdict-recorded** (`rev_wan_yue` → owner confirmed keep Pica, 2027-01-01).
- **Overall native-ear:** **286 / 286 unique `.ogg` files accepted — 0 review flags pending**; **275 prior accepted + 11 retake files owner-final-audition accepted 2027-01-01** (A3.3a sign-off complete in `docs/qa/rc8/RETAKE_SIGNOFF.md`; 8 Good-with-note accepted as-is; provenance all 286 `native_ear_reviewed_ok`).
- **Gates (after 2027-01-01 merge):** `check_audio_pack.py --strict` → `312/312` clips · `3445.7 KB` · 0 orphans · 0 hash mismatches · manifest synced; `verify_kotlin_sync.py --strict-assets` → OK (98 Lines 2–5 clipIds, 286 pack entries).
