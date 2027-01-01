# JadePass — Pica (Qwen3-TTS 1.7B HK Cantonese) 29-Clip Pilot Audit (`2026-12-31`)

> **Run:** Colab T4 (free) · `koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview` (Apache-2.0) in `float16` · ICL voice cloning from our own `A1_male_clear` / `A2_female_news` / `G1_uncle_bo` anchors · 29 clips (22 plain + 7 inline-Jyutping `*_tag` probes) · 274 s total generation (~4.6 s/clip) · output 24 kHz mono PCM16 WAV.
> **Artifacts:** `_staging/pica_pilot_out/wav/*.wav`, `manifest_pica_pilot.jsonl`, `qa_pica_pilot.html` (29 rows × 2 players: left = current VoxCPM2, right = Pica; 7 TAG PROBE rows). Pilot inputs: `tools/build_audio/pica_pilot/`.
> **Status:** acoustic audit + **native-ear A/B verdict (project owner, 2026-12-31)** complete — see below. Superseded by the full zh-HK re-voice run: see `docs/PICA_FULL_AUDIT_2026-12-31.md`.

## Acoustic summary (native 24 kHz decode; vs bundled VoxCPM2 reference)

| Speaker | Clips (plain + tag) | Pica dur / VoxCPM2 dur | Peak / clipping (24 kHz) | Active RMS | Lead silence | Trailing decay | Spectral centroid | Verdict |
| :--- | :---: | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **A1_male_clear** | 10 + 3 | 0.88–1.37× (2 short share-card lines **1.88–1.90×** slower: `sc_hk_bill`, `sc_hk_beibun_yue`) | −7.7 … −12.3 dBFS · **0 clipped** | −19.5 … −26.0 dB | 0 ms | 170–260 ms, tail −66…−91 dB ✅ | 380–843 Hz (VoxCPM2 A1 baseline 518–833) | ✅ **acoustically clean** |
| **A2_female_news** | 7 + 2 | 1.03–1.35× | −1.2 … −5.1 dBFS · **0 clipped** | −14.1 … −17.1 dB | **≈0.39 s on most** (trim needed; `story_np_1` 0.20 s) | 100–230 ms, tail −64…−84 dB ✅ | 448–623 Hz | ✅ **acoustically clean** (trim lead) |
| **G1_uncle_bo** | 5 + 2 | **1.28–2.95×**, long internal gaps (0.39–0.76 s) | **CLIPS at 0 dBFS** (`ep07_t2` 177 samples, `ep10_t1` 164, `ep06_t1_tag` 29, `rev_daaptoi_tag` 18, `ep06_t1` 15) | **−8.5 … −16.3 dB** (hot) | 230–350 ms | mixed (5 ms–836 ms) | **1302–1508 Hz** | ❌ **problematic** |

**G1 root cause (observed):** the `G1_uncle_bo` anchor itself is hot and bright — anchor stats: **peak −0.1 dBFS, RMS −10.9 dB, centroid 1379 Hz** vs A1 (peak −6.4, RMS −19.9, centroid 565) and A2 (−1.5, −14.6, 503). Pica faithfully clones that level; the notebook wrote PCM16, so samples hit 0 dBFS and clip, and G1 takes are drawn out / gappy. Fix before any G1 use: level-normalise the anchor (e.g. −17 LUFS / −3 dBTP), write float32 + peak-cap output, re-run; otherwise keep VoxCPM2 for G1.

## Tag probes (`<|phon_start|>…<|phon_end|>`)

Durations stay in family with their plain counterparts (no tag text leaked into speech):

| Probe | Plain dur | Tag dur | Note |
| :--- | ---: | ---: | :--- |
| `rev_juele_yue` (好正 zeng3) | 1.12 s | 1.28 s | same class, no clip, clean tail |
| `story_np_2_yue` (平 peng4) | 1.68 s | 2.72 s | tagged take 1.6× longer (more pauses) |
| `story_np_1_yue` (廟街 miu6 gaai1) | 2.24 s | 2.16 s | same |
| `ep14_t1_yue` (正 zeng3) | 2.96 s | 3.12 s | same |
| `ep06_t1_yue` (搭檯 toi2) | 4.72 s | **2.88 s** | tagged take removes base's long gaps, but still G1-clipped (29 samples) |
| `rev_siumaai_yue` (燒賣 maai2) | 1.44 s | 1.52 s | centroid jumps 650→1210 Hz (listen) |
| `rev_daaptoi_yue` (搭檯 toi2) | 1.04 s | 1.36 s | G1, still clipped (18 samples) |

⚠️ Pronunciation/tone correctness of tagged vs plain is **not** verified acoustically — native ear required.

## Other flags
- `sc_hk_bill` (2.24 s vs 1.19 s) & `sc_hk_beibun_yue` (1.52 s vs 0.80 s): A1 short share-card lines spoken ~1.9× slower than VoxCPM2 — check whether natural or drawled.
- A2 clips carry ~0.39 s leading silence (VoxCPM2 files have ≤30 ms) → needs the same canonical DSP trim before any merge (no clipping anywhere for A1/A2).
- All Pica outputs 24 kHz PCM16 (VoxCPM2 pack is 48 kHz Opus 48 kbps) → resample + Opus encode + speaker-level BS.1770 −17 LUFS when/if adopted.
- Loudness spread across speakers is anchor-driven (A1 ≈ −22 dB RMS, A2 ≈ −15 dB, G1 ≈ −11 dB) — reinforces that the pipeline must level anchors before cloning and normalise per speaker afterwards.

## Native-ear A/B verdict (project owner, 2026-12-31)

Raw flags: `tools/build_audio/pica_pilot/pica_pilot_flags_2026-12-31.json` (29/29 clips flagged, exported `2026-12-31T20:15:07Z` from `pica_pilot_review.html` — VoxCPM2 vs Pica, tag probes also vs Pica plain).

### Tally

| Set | Pica better | Tie | VoxCPM2 better | Both bad |
| :--- | ---: | ---: | ---: | ---: |
| A1 plain (10) | 9 | 1 | 0 | 0 |
| A2 plain (7) | 4 | 3 | 0 | 0 |
| G1 plain (5) | 1 | 1 | 2 | 1 |
| **Plain total (22)** | **14** | **5** | **2** | **1** |
| Tag probes (7) | 6 | — | — | 1 |

Tag verdicts (7 probes): **helps 4** (`rev_juele_yue_tag`, `story_np_2_yue_tag`, `ep06_t1_yue_tag`, `rev_daaptoi_yue_tag`) · **no difference 3** (`story_np_1_yue_tag`, `ep14_t1_yue_tag`, `rev_siumaai_yue_tag`) · **hurts 0**.

### Per-clip flags

| # | Clip | Spk | Text | Winner | Tag verdict | Note |
|---:|---|---|---|---|---|---|
| 1 | `rev_juele_yue` | A1 | 好正 | Pica | — | |
| 2 | `story_np_2_yue` | A1 | 呢張好平，睇後面！ | Tie | — | |
| 3 | `ep18_t1_yue` | A1 | 請問地鐵站點行呀？ | Pica | — | |
| 4 | `ep18_t2_yue` | A1 | 真㗎？唔該提我，爭啲畀人罰錢！ | Pica | — | |
| 5 | `ep21_t1_yue` | A1 | 搭高鐵去深圳，十四分鐘就到！帶齊證件未？ | Pica | — | |
| 6 | `ep22_t1_yue` | A2 | 呢間奶茶世一！大家快啲加一俾個 Like！ | Tie | — | |
| 7 | `ep23_t1_yue` | A1 | 你知唔知，一個係字換個尾音，語氣差好遠？ | Pica | — | |
| 8 | `sc_hk_bill` | A1 | 埋單，唔該晒！ | Pica | — | 1.9× slower than Vox still preferred |
| 9 | `sc_hk_beibun_yue` | A1 | 畀本書你 | Pica | — | 1.9× slower than Vox still preferred |
| 10 | `kf_2_yue` | A1 | 乾杯！從凍檸茶到珍珠奶茶，你已經識晒！ | Pica | — | |
| 11 | `rev_siumaai_yue` | A1 | 燒賣 | Pica | — | dictionary `siu1 maai2` kept — see below |
| 12 | `ep08_t1_yue` | A2 | 廣州嘅騎樓好靚呀，我哋搵間小賣部買水？ | Pica | — | |
| 13 | `ep11_t2_yue` | A2 | 得喇！試唔試下豆汁呀？ | Pica | — | |
| 14 | `ep14_t1_yue` | A2 | 呢間餃子好正！不如加個微信啦？ | Pica | — | |
| 15 | `ep20_t1_yue` | A2 | 呢個夜景超正，拍唔拍條片？ | Tie | — | |
| 16 | `ep25_t2_yue` | A2 | 全場大合唱！多謝你陪我哋行完五站！ | Tie | — | |
| 17 | `story_np_1_yue` | A2 | 佢喺廟街搵到張舊相。 | Pica | — | |
| 18 | `ep06_t1_yue` | G1 | 呢度滿晒，搭檯得唔得？ | VoxCPM2 | — | |
| 19 | `ep07_t2_yue` | G1 | 嘩，你識叩檯呀？夠晒老廣！ | VoxCPM2 | — | |
| 20 | `ep10_t1_yue` | G1 | 食飽未呀？喺廣州同香港，叫埋單或者結賬都得！ | Tie | — | |
| 21 | `rev_daaptoi_yue` | G1 | 搭檯 | Both bad | — | |
| 22 | `rf_2_yue` | G1 | 買杯奶茶嘅發票可以對獎㗎！ | Pica | — | |
| 23 | `rev_juele_yue_tag` | A1 | `<|phon_start|>hou<|t2|> zeng<|t3|><|phon_end|>` | Pica | helps | |
| 24 | `story_np_2_yue_tag` | A1 | 呢張好`<|phon_start|>peng<|t4|><|phon_end|>`，睇後面！ | Pica | helps | |
| 25 | `story_np_1_yue_tag` | A2 | 佢喺`<|phon_start|>miu<|t6|> gaai<|t1|><|phon_end|>`搵到張舊相。 | Pica | none | |
| 26 | `ep14_t1_yue_tag` | A2 | 呢間餃子好`<|phon_start|>zeng<|t3|><|phon_end|>`！不如加個微信啦？ | Pica | none | |
| 27 | `ep06_t1_yue_tag` | G1 | 呢度滿晒，`<|phon_start|>daap<|t3|> toi<|t2|><|phon_end|>`得唔得？ | Pica | helps | still G1-clipped (29 samples) |
| 28 | `rev_siumaai_yue_tag` | A1 | `<|phon_start|>siu<|t1|> maai<|t2|><|phon_end|>` | Both bad | none | dictionary `siu1 maai2` kept; re-tune recording |
| 29 | `rev_daaptoi_yue_tag` | G1 | `<|phon_start|>daap<|t3|> toi<|t2|><|phon_end|>` | Pica | helps | still G1-clipped (18 samples) |

### Findings

- **A1/A2 plain (17):** Pica better **13**, Tie **4**, zero VoxCPM2 wins — clear owner preference for Pica on A1 (9/10) and A2 (4/7, rest ties; incl. the `Like` code-switch tie). The two A1 short share lines that Pica says ~1.9× slower (`sc_hk_bill`, `sc_hk_beibun_yue`) were still preferred as Pica.
- **A1/A2 tag probes (5):** Pica better on 4 (2 "helps", 2 "no difference"); `rev_siumaai_yue_tag` marked both bad due to the reading below. No tag "hurts".
- **G1 (7 rows):** mixed — Pica better only on `rf_2_yue` plain + both G1 tag probes (`ep06_t1_yue_tag`, `rev_daaptoi_yue_tag` — tag helps); VoxCPM2 kept on `ep06_t1_yue`, `ep07_t2_yue`; `ep10_t1_yue` tie; `rev_daaptoi_yue` both bad. Pica's G1 takes still clip at 0 dBFS from the hot G1 anchor → keep VoxCPM2 for G1 unless/until G1 is re-run with a level-normalised anchor + float32 peak-safe output.
- **燒賣 reading — owner decision (2026-12-31): keep the dictionary reading `siu1 maai2` (`siu1 maai6*2`, changed tone 6→2); do NOT change dictionary/card/lesson text — tune the recording to match the dictionary instead.** The tag probe `rev_siumaai_yue_tag` (tagged `siu<|t1|> maai<|t2|>`) scored "Both bad" while plain `rev_siumaai_yue` was preferred as Pica, so the tagged rendering—not the dictionary reading—is what failed. Re-voice plan: re-run `rev_siumaai_yue` plain and retry tag variants (e.g. tag only the changed syllable `燒<|phon_start|>maai<|t2|><|phon_end|>`, and the full `<|phon_start|>siu<|t1|> maai<|t2|><|phon_end|>`), listen for a clear `siu1 maai2`, and pick the best take. Dictionary entry, review card, notes, lesson turns, and existing `rev_siumaai_yue.ogg` / lesson clips stay as-is (`siu1 maai2`).

### Decision needed
1. Approve Pica re-voice for **A1 + A2 zh-HK clips** (G1 stays VoxCPM2 for now) with pipeline fixes: A2 lead trim (~0.39 s), float32 / peak-safe write, 24 kHz→48 kHz resample, speaker-level BS.1770 −17 LUFS, keep the 0–15 ms transient + −48 dB trim policy.
2. **燒賣 reading** — decided 2026-12-31: keep dictionary `siu1 maai2`, tune the recording (re-take/re-probe as above; no text change).
3. Then: update attribution (`Qwen3-TTS/Pica, Apache-2.0` + VoxCPM2), provenance/manifest, and cut `rc7` (`versionCode 7`).
