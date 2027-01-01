# JadePass — Pica Full zh-HK Re-voice Run & Acoustic Audit (`2026-12-31`)

> **Run:** Colab T4 (free) on `bambootiger818@gmail.com` Drive · `pica_cantonese_full.ipynb` · `koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview` (Apache-2.0), `float16` · **143 entries** = 141 unique zh-HK ogg targets (A1 89 · A2 28 · G1 24) + 2 燒賣 tag probes · output 24 kHz mono float32 WAV.
> **Artifacts:** raw WAVs `pica_full_out/wav/*.wav` (143), `manifest_pica_full.jsonl` (143), `audit_pica_full.json` were local/external scratch (not committed); Drive `jadepass_factory/pica_full/out/pica_full_out.zip`; review sheets `pica_full_review_{A1,A2,G1,siumaai}.html` were local browser files (not committed). **Committed DSP/QC evidence:** `tools/build_audio/pica_full/qc/dsp_pica_merge.py`, `tools/build_audio/pica_full/qc/qc.json`; feedback `tools/build_audio/pica_full/feedback/`; README `tools/build_audio/pica_full/README.md`.
> **Status:** **SUPERSEDED / MERGED** — merged as part of rc7 (commit `8c25834`). Owner native-ear review completed 2026-12-31: **140 zh-HK clips flagged** (pica 87 / tie 38 / vox 11 / bad 4) + `rev_wan_yue` unflagged (confirmed keep Pica 2027-01-01). Final mix: **129 Pica files + 12 retained old VoxCPM2 files** (not the planned 130+11); pack total after the 2027-01-01 zh-CN/zh-TW retakes is **`3,528,372` B** (`312` clip IDs / `286` files). zh-CN/zh-TW native-ear QA is complete (134 Good + **11 retakes 2027-01-01**, see `docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md` and `docs/qa/rc8/RETAKE_SIGNOFF.md`).

## Completeness

- 143/143 generated, **0 missing / 0 extra**. Plain: A1 89, A2 28, G1 24. Tag probes: `rev_siumaai_yue_tag_a`, `rev_siumaai_yue_tag_b`.
- Includes the 2 deferred Line-1 share-card Cantonese sides (`sc_hk_eat_yue`, `sc_hk_tea_yue` — no old clip) and the 15 legacy un-speakered clips (speakers mapped in `build_full_pack.py`).
- **0 clipped samples across all 143** (peak max: A2 −0.6 dBFS, G1 −2.5 dBFS, A1 −5.1 dBFS). Pilot G1 clipping is gone → **level-normalised G1 anchor works** (−6.3 dB → −17.0 LUFS, peak −6.4 dBFS; bundle sha `6ce7f6…`, orig sha `2e0353…`).

## Acoustic summary (plain, vs old VoxCPM2 durations)

| Speaker | n | Pica/old ratio min / med / max | peak max | clipped clips | lead med / max | trail med | centroid med |
| :--- | ---: | :--- | ---: | ---: | :--- | ---: | ---: |
| **A1_male_clear** | 89 | 0.50 / **1.27** / 6.15 | −5.1 dBFS | 0 | 0 / 0 ms | 222 ms | 1994 Hz |
| **A2_female_news** | 28 | 0.94 / **1.15** / 1.69 | −0.6 dBFS | 0 | 386 / 423 ms | 188 ms | 1692 Hz |
| **G1_uncle_bo** | 24 | 0.98 / **1.60** / 2.75 | −2.5 dBFS | 0 | 246 / 800 ms | 219 ms | 2158 Hz |

- A2 carries the same ~0.39 s lead silence as the pilot; G1 lead ~0.25 s (max 800 ms `rev_kautzi_yue`); A1 lead 0 ms. All removed by the canonical −48 dB trim + 25 ms collar in DSP.
- Centroid measured with mag-weighted 1024-pt FFT median (ffmpeg `aspectralstats` agrees on a sample); compare relatively only (earlier pilot numbers used a different weighting).

## Review flags (native ear)

### 燒賣 — dictionary `siu1 maai2` kept, recording tuned

| Take | dur | peak | centroid | note |
| :--- | ---: | ---: | ---: | :--- |
| `rev_siumaai_yue` (plain) | 1.44 s | −8.8 dBFS | 1553 Hz | old VoxCPM2 1.06 s; pilot plain was Pica-preferred |
| `rev_siumaai_yue_tag_a` (full `<|phon_start|>siu<|t1|> maai<|t2|><|phon_end|>`) | 1.52 s | −10.2 dBFS | 2552 Hz | brighter |
| `rev_siumaai_yue_tag_b` (`燒<|phon_start|>maai<|t2|><|phon_end|>`) | 1.20 s | −8.5 dBFS | 2024 Hz | shortest |

→ pick in `pica_full_review_siumaai.html` (exports `pica_full_siumaai_choice.json`; options plain / tag_a / tag_b / keep old VoxCPM2).

### G1 (24 plain) — 0 clipped now, but long

- Peaks −2.5 … −9.5 dBFS, 0 clipped. Lead 215–800 ms (median 246 ms) → trimmed in DSP.
- Longer than old: `ep10_t2_yue` 8.56 s vs 3.11 (**2.75×**, gap 690 ms) · `tt_3_yue` 4.40 vs 2.20 (**2.00×**, gap 860 ms) · `rev_wan_yue` 0.88 vs 0.36 (2.44×) · `rev_daaptoi_yue` 1.84 vs 0.79 (2.32×) · `rev_fangaau_yue` 1.68 vs 0.76 (2.21×) · `rev_kautzi_yue` 1.92 vs 0.87 (2.21×) · `rev_syutgwai_yue` 1.20 vs 0.57 (2.10×) · `rev_haagaau_yue` 0.80 vs 0.40 (2.01×) · `sc_gz_thanks_yue` 2.32 vs 1.16 (2.00×) · `ep06_t1_yue` 3.04 vs 1.75 (1.74×) · `tt_1_yue` 4.08 vs 2.48 (1.64×, gap 860 ms) · `ep10_t1_yue` 6.56 vs 4.64 (1.41×, gap 1390 ms).
- All 24 in `pica_full_review_G1.html`; fallback = old VoxCPM2 per clip if any still sound off.

### A1/A2 duration outliers (>1.7× or <0.65× old) — 22 clips

| Clip | Ratio | Pica / old | Note |
| :--- | ---: | ---: | :--- |
| `rev_doze_yue` | 6.15 | 1.60 / 0.27 s | 多謝 (old Vox was very terse) |
| `l0_sik6` | 5.64 | 2.48 / 0.44 s | legacy Sound Lab drill (unused in Kotlin); gap 2140 ms |
| `l0_dip2` | 3.14 | 1.60 / 0.51 s | legacy drill |
| `l0_nei5` | 2.81 | 1.60 / 0.57 s | legacy drill |
| `rev_gt_yue` | 2.64 | 1.12 / 0.43 s | 高鐵 |
| `rev_ss_yue` | 2.55 | 2.88 / 1.13 s | 笑死 |
| `rev_nin_yue` | 2.50 | 1.60 / 0.64 s | 你 |
| `rev_fp_yue` | 2.46 | 1.60 / 0.65 s | 發票 |
| `sc_bj_ok_yue` | 2.42 | 1.04 / 0.43 s | 得！ |
| `rev_meishir_yue` | 2.25 | 1.44 / 0.64 s | 冇事 |
| `rev_bd_yue` | 1.94 | 1.04 / 0.54 s | 飯盒 |
| `rev_rang_yue` | 1.94 | 1.28 / 0.66 s | 借借 |
| `sc_hk_beibun_yue` | 1.90 | 1.52 / 0.80 s | share card (pilot-preferred slower) |
| `sc_hk_bill` | 1.88 | 2.24 / 1.19 s | share card (pilot-preferred slower) |
| `rev_zanmen_yue` | 1.84 | 1.60 / 0.87 s | 怎麼 |
| `l0_baat3` | 1.80 | 0.88 / 0.49 s | legacy drill |
| `ep01_tea_yue` | 1.76 | 2.16 / 1.23 s | legacy onboarding clip |
| `ep05_t1_yue` | 1.73 | 2.48 / 1.43 s | A1 ep05 (legacy speaker mapped A1) |
| `rev_shifu_yue` | 1.73 | 1.28 / 0.74 s | 師傅 |
| `rev_saifan_yue` | 1.71 | 1.28 / 0.75 s | 西餐 |
| `rev_pb_yue` | 0.64 | 0.64 / 1.00 s | 尿袋 (Pica faster) |
| `rev_hl_yue` | 0.50 | 0.72 / 1.44 s | 係囉！(Pica faster) |

- Everything else A1/A2 is 0.65–1.70×. Review words are standalone flashcards — a slower take may be fine or may feel draggy; ear decides.

## Review sheets (self-contained, flag buttons + JSON export)

| Sheet | Rows | Export file |
| :--- | ---: | :--- |
| `C:/Users/jcen/Downloads/pica_full_review_siumaai.html` | 3 takes + old ref | `pica_full_siumaai_choice.json` |
| `C:/Users/jcen/Downloads/pica_full_review_G1.html` | 24 | `pica_full_flags_G1_uncle_bo.json` |
| `C:/Users/jcen/Downloads/pica_full_review_A2.html` | 28 | `pica_full_flags_A2_female_news.json` |
| `C:/Users/jcen/Downloads/pica_full_review_A1.html` | 89 | `pica_full_flags_A1_male_clear.json` |

## Native-ear verdict (project owner, 2026-12-31)

Raw feedback archived: `tools/build_audio/pica_full/feedback/` (`pica_full_flags_{A1_male_clear,A2_female_news,G1_uncle_bo}.json`, `pica_full_siumaai_choice.json`); 140/141 clips flagged by the owner.

| Speaker | n | Pica | Tie | VoxCPM2 (keep old) | Bad (retake) | Unflagged | Notes |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | :--- |
| A1_male_clear | 89 | 59 | 22 | 7 | 1 | 0 | `ep02_t2_yue` pica, note `zeng` |
| A2_female_news | 28 | 11 | 16 | 1 | 0 | 0 | `ep03_t1_yue` vox, note `ling2`; `ep19_t1_yue` pica, note `loo2` |
| G1_uncle_bo | 24 | 17 | 0 | 3 | 3 | 1 (`rev_wan_yue`) | notes on 燙/檯/賬/餃 errors, `ep10_t2_yue` "last ah too long" |
| **Total** | **141** | **87** | **38** | **11** | **4** | **1** | |

- **燒賣 pick:** `rev_siumaai_yue_tag_b` (syllable-only tag `燒<|phon_start|>maai<|t2|><|phon_end|>`) — use this take for `yue_rev_siumaai_yue.ogg`.
- **Keep old VoxCPM2 (11 files):** `ep23_t2_yue`, `ep25_t1_yue`, `l0_nei5`, `l0_sik6`, `pb_1_yue`, `pb_3_yue`, `sc_sl_hsr_yue` (A1) · `ep03_t1_yue` (A2) · `ep10_t1_yue`, `rev_gitzoeng_yue`, `tt_3_yue` (G1).
- **BAD → retake (4):** `rev_nin_yue` (你) · `ep07_t1_yue` (燙 `tong3`; Pica said ting) · `rev_daaptoi_yue` (檯 `toi2`; Pica said cui) · `rev_haagaau_yue` (蝦餃 `haa1 gaau2`; Pica said ha kao). Fallback if retake fails = old VoxCPM2.
- **Retake also for noted take:** `ep10_t2_yue` (Pica chosen, "last ah too long") → `ep10_t2_yue_retake_plain` (new seed) + `ep10_t2_yue_retake_tag_aa`.
- **Probe for ambiguous note:** `ep19_t1_yue_retake_tag_lou5` (滷 lou5).
- **Plan (superseded by actual outcome — 129 Pica + 12 VoxCPM2, not 130+11):** adopt Pica for pica + tie + unflagged (126/141) — with `rev_siumaai_yue` = `tag_b`; keep old Vox for 11; retake 4 BAD (+ ep10_t2 / ep19 probe). Planned pack was **141 yue oggs = 130 Pica + 11 VoxCPM2** (pending retake outcomes), **312 clip IDs / 286 `.ogg`**. Actual merge below: **129 Pica files + 12 retained VoxCPM2 files** (retake `rev_nin_yue` reverted to old Vox; `ep10_t2`/`ep19` retakes adopted → 5 retakes).

### Retake pass (seed 2027)

- Pack `tools/build_audio/pica_full/pica_retake_2026-12-31.json` (8 takes), notebook `pica_cantonese_retake.ipynb` (same pipeline, `SEED = 2027`, output `pica_retake_out.zip`), bundle `pica_retake_bundle.zip` (pack + normalised anchors; local scratch bundle, not committed).
- Uploaded to Drive `jadepass_factory/pica_retake/`: bundle `1yAoV9Bi6sEFCoEh8K0CNXcGg8bE58wqa`, notebook `1a5gtY-af22bfXv-7zTmDu-r1d1c2KF3d` (folder `1hH3p5G2lqIsjyvOfBFBKpU9ZHJGUe-yS`).
- Open questions for owner: (a) `ep03_t1_yue` note `ling2` — Pica mis-said ling2 (keep Vox) or expected reading? app uses `ling4`; (b) `ep19_t1_yue` note `loo2` — Pica said lou2 (wrong, want tag `lou5` take) or accepted? (c) `ep02_t2_yue` note `zeng` = confirmation 正 `zeng3` correct? (assumed yes).

#### Retake results (run 2026-12-31, seed 2027, 8/8 generated, 0 clipped)

Artifacts (external scratch, not committed): `pica_retake_out/wav/*.wav` + `audit_pica_retake.json`; Drive `jadepass_factory/pica_retake/out/pica_retake_out.zip` (870 KB). Picker: local `pica_retake_picker.html` (6 clips, 20 players: old Vox / full-run Pica / retakes) → exports `pica_retake_choice.json` (archived at `tools/build_audio/pica_full/feedback/pica_retake_choice.json`).

| Take | dur | peak | lead | centroid | note |
| :--- | ---: | ---: | ---: | ---: | :--- |
| `rev_nin_yue_retake_tag` | **5.04 s** | −19.7 dB | 0 | 1982 | ⚠ elongated/quiet (active RMS −32 dB) — likely bad; fallback old Vox (0.64 s) |
| `ep07_t1_yue_retake_tag` | 3.36 s | −8.2 dB | 195 ms | 2180 | candidate (tag 燙 tong3) |
| `rev_daaptoi_yue_retake_tagfull` | 0.96 s | −7.1 dB | 68 ms | 2801 | candidate (full tag daap3 toi2; old 0.79 / full-run 1.84) |
| `rev_daaptoi_yue_retake_tagtoi` | 1.20 s | −9.4 dB | 298 ms | 2037 | candidate (tag toi2) |
| `rev_haagaau_yue_retake_tag` | 0.72 s | −5.1 dB | 68 ms | 2189 | candidate (tag haa1 gaau2; old 0.40 / full-run 0.80) |
| `ep10_t2_yue_retake_plain` | 2.88 s | −11.7 dB | 94 ms | 2452 | fixes 8.56 s full-run; candidate |
| `ep10_t2_yue_retake_tag_aa` | 2.48 s | −5.5 dB | 114 ms | 2473 | candidate (tag final 呀 aa3) |
| `ep19_t1_yue_retake_tag_lou5` | 3.04 s | −2.5 dB | 73 ms | 1611 | probe (tag 滷 lou5) |

→ owner picks in `pica_retake_picker.html` (per clip: old Vox / full-run Pica / retake take, optional note); then DSP + merge.

### Retake choices (owner, 2026-12-31; `tools/build_audio/pica_full/feedback/pica_retake_choice.json`)

| Source clip | Choice | Note |
| :--- | :--- | :--- |
| `rev_nin_yue` 你 | **no Pica take** — keep old VoxCPM2 | note: *"why the other two pica has the sound so long"* — full-run 1.60 s held vowel −26→−31 dB; retake `nei5` 5.04 s held ~−32 dB; isolated monosyllable stretches in Pica (old Vox 0.64 s retained) |
| `ep07_t1_yue` 小心燙呀 | `ep07_t1_yue_retake_tag` (tag 燙 `tong3`) | — |
| `rev_daaptoi_yue` 搭檯 | `rev_daaptoi_yue_retake_tagtoi` (tag `toi2`) | — |
| `rev_haagaau_yue` 蝦餃 | `rev_haagaau_yue_retake_tag` (tag `haa1 gaau2`) | note: *"miss haa1"* (logged) |
| `ep10_t2_yue` 厚衫呀 | `ep10_t2_yue_retake_tag_aa` (tag final 呀 `aa3`) | note: *"missed ha"* (logged) |
| `ep19_t1_yue` 滷花生 | `ep19_t1_yue_retake_tag_lou5` (tag 滷 `lou5`) | — |

Also adopted from earlier notes: `ep02_t2_yue` Pica with note `zeng` (正 kept); `ep03_t1_yue` old Vox kept (note `ling2`; app text stays `ling4`; no text change).

## Merge outcome (2026-12-31)

- **Selection:** 129 Pica files (123 full-run takes + `rev_siumaai_yue` = `rev_siumaai_yue_tag_b` + 5 retakes) + 12 retained old VoxCPM2 zh-HK files (`ep03_t1_yue`, `ep10_t1_yue`, `rev_gitzoeng_yue`, `tt_3_yue`, `ep23_t2_yue`, `ep25_t1_yue`, `l0_nei5`, `l0_sik6`, `pb_1_yue`, `pb_3_yue`, `sc_sl_hsr_yue`, `rev_nin_yue`).
- **DSP (`tools/build_audio/pica_full/qc/dsp_pica_merge.py`, QC `tools/build_audio/pica_full/qc/qc.json`):** 48 kHz resample; −48 dB trim + 25 ms collar; 8 ms cosine fade-in; 140 ms post-pad; speaker-level BS.1770 **−17.0 LUFS** (gains: A1 **+6.20 dB**, A2 **+0.20 dB**, G1 **+2.00 dB**; pre-gain speaker loudness −23.2 / −17.2 / −19.0 LUFS); −1 dBTP cap with 0.5 dB codec margin (17 A1 / 4 A2 / 2 G1 clips peak-capped; decoded TP max −1.3 / −1.4 / −1.2 dBFS); mono Opus 48 kbps VBR. Pica encoded bytes: 1,778,698. QC file: 129 clips (123 `pica_full` + 1 `pica_tag_b` + 5 retake).
- **Merged into `app/src/main/assets/audio/`:** 127 replaced + 2 new (`yue_sc_hk_eat_yue.ogg`, `yue_sc_hk_tea_yue.ogg`) = **129 Pica files added/replaced**; at merge time **312/312 clip IDs, 286 unique `.ogg`, 3,519,623 B (~3.36 MiB)**, all under the 4096 KB cap. *(Historical merge-time total — after the 2027-01-01 zh-CN/zh-TW retakes the pack total is **`3,528,372` B**, still 312 clip IDs / 286 files.)*
- **Code/docs updated:** `SeedContent.kt` share cards #1/#3 now `cantoClipId = "sc_hk_eat_yue"` / `"sc_hk_tea_yue"` → **28/28 share cards fully offline**; `SettingsAttributionSheet.kt` (rc8 shows canonical `286 audio files · 312 clip IDs` via `fileCount`/`clipIdCount`; About block added), `ToneDuelScreen.kt` subtitle; `tools/build_audio/audio_manifest.json` == `app/src/main/assets/audio/audio_manifest.json` (2 new clips added); `docs/provenance/audio_build_manifest.json` (per-clip Pica entries, engine mix, pack_version `2.1-pica-full-zhhk-5line-episodes`, totals).
- **Open questions from notes (non-blocking, logged):** `ep03_t1_yue` `ling2` (kept Vox; dictionary stays `ling4`), `ep02_t2_yue` `zeng` (kept Pica; 正 `zeng3` confirmed), residual retake notes `miss haa1` (`rev_haagaau_yue`) and `missed ha` (`ep10_t2_yue`).
- **Outcome (completed):** gates passed (`check_audio_pack.py --strict` 312/312, `verify_kotlin_sync.py --strict-assets`, unit tests); merged and committed as **`1.0.0-rc7` (`versionCode = 7`, commit `8c25834`)** on 2026-12-31 when the owner confirmed. **zh-CN/zh-TW native-ear review completed 2026-12-31 (134 Good) + 11 retakes merged and owner-final-audition accepted 2027-01-01 (A3.3a, `docs/qa/rc8/RETAKE_SIGNOFF.md`; 8 Good-with-note accepted as-is; 286/286 accepted)** (`docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md`); rc8 (`versionCode = 8`) rebuild/verification is tracked in `docs/qa/rc8/RELEASE.md`.
