# JadePass (`玉通`) — Free / Open-Weight Mandarin (zh-CN & zh-TW) TTS Model Research (`2026-12-31`)

> **Purpose:** Same exercise as `docs/CANTONESE_TTS_MODEL_RESEARCH_2026-12-31.md`, but for the Mandarin half of the JadePass pack: which free/open-weight, commercially licensed TTS models fit **zh-CN (Mandarin)** and **zh-TW (Taiwan Guoyu)** lines — and whether we should unify with the Cantonese pick (Qwen3-TTS family).
> **Scope of evidence:** Hugging Face / GitHub model cards, public benchmarks, and a June-2026 independent Taiwan-Mandarin comparison (`JacobLinCool/zh-tw-tts-comparison`), retrieved 2026-12-31. Benchmark numbers are **as reported by each project**; different test sets are **not** directly comparable.
> **Baseline at authoring time (pre-Pica / pre-rc7 historical):** `openbmb/VoxCPM2` (Apache-2.0, 2B, 48 kHz, Mode 2 Ultimate Cloning, `306` clip IDs / `280` `.ogg`). **Current (2027-01-01, after Pica zh-HK pass + 6-file lang fix + 2027-01-01 retakes):** `312` clip IDs / `286` audio files / `3,528,372` B — clip-ID buckets `153 zh-HK / 129 zh-CN / 30 zh-TW`; file buckets `141 zh-HK / 120 zh-CN / 25 zh-TW`; zh-HK is `129 Pica files + 12 retained VoxCPM2 files`, zh-CN/zh-TW remain VoxCPM2 (`145` files / `159` clip IDs, all native-ear accepted 2026-12-31 + 11 retakes 2027-01-01).

---

## 0. Pack split & requirements (historical baseline at authoring time)

From `tools/build_audio/audio_manifest.json` at authoring time (clip IDs / unique files; **historical snapshot — see current buckets above**):

| Lang | Clip IDs | Unique `.ogg` | Speakers (clip IDs) |
| :--- | ---: | ---: | :--- |
| **zh-CN** | **126** | 117 | `M1_approved` 81, `B1_auntie_zhang` 21, `M2_male_clear` 13, `None`/legacy 11 |
| **zh-TW** | **30** | 25 | `T1_xiao_lin` 30 |
| **Mandarin total** | **156** | **142** | 4 anchors (+ legacy) vs 150 zh-HK |

*Current Mandarin bucket (after the 2027-01-01 lang fix on 6 T1 files and the 11 retakes): `129` zh-CN clip IDs / `120` files + `30` zh-TW clip IDs / `25` files = `159` clip IDs / `145` files; all 26 formerly-null `speaker_id`s are backfilled (`14 legacy_v1_1`, `10 A1_male_clear`, `2 A2_female_news`).*

Requirements (same as Cantonese research, plus Mandarin specifics):
1. **Commercial-friendly license** (Apache-2.0 / MIT) + audio redistribution.
2. **zh-CN quality** incl. Beijing flavor for `B1_auntie_zhang` (Line 3) and Guangzhou-line content; **zh-TW (Taiwan Guoyu)** for `T1_xiao_lin` (Line 4) — TW vocabulary/readings like `捷運` `jiéyùn`, `影片`, `便當`, `悠遊卡`, `不會`, `垃圾` (ㄌㄜˋ ㄙㄜˋ in Taiwan), not Mainland synonyms (`地铁/视频/盒饭/交通卡/不客气`).
3. **Zero-shot / ICL cloning** from the 4 self-recorded anchors (`M1`, `M2`, `B1`, `T1`) so persona timbre stays consistent; **no third-party voice cloning**.
4. **Pronunciation control** for polyphones/neutral-tone fixes from the audit (`rènao`, `wó gǎn`, `déng wǒ`, `huí bu liǎo`, `wó kǎolǜ`, `kèqì`, `dìdao`, `土豆`, `得嘞`, etc.). VoxCPM2 currently supports `{pinyin}` overrides (`normalize=False`).
5. **48 kHz Opus 48 kbps** output target; 24 kHz sources acceptable (resample).
6. **Stability**: no truncation, no long leading silence, speaker-level BS.1770 −17 LUFS.

---

## 1. TL;DR — Recommendation

| Rank | Model | License | Why it matters for JadePass |
| :--- | :--- | :--- | :--- |
| **0 — Keep as default** | **`openbmb/VoxCPM2`** (current) | **Apache-2.0** | Already integrated (48 kHz, `{pinyin}` overrides, 9 Chinese dialects). Independent June-2026 Taiwan benchmark ranks it **#1 (Taiwan-tuned ASR) / tied top-5 (Qwen3-ASR)** for Taiwan Mandarin + code-switching, and it stays robust on long inputs. **Do not replace wholesale for Mandarin without an A/B win.** |
| **1 — Best challenger / unified stack** | **`Qwen/Qwen3-TTS-12Hz-1.7B-Base`** (+ `CustomVoice` presets) | **Apache-2.0** | Best reported Mandarin CER (Seed-TTS-eval **1.23 / SIM 71.7** in VoxCPM2's table; **1.22 / 0.770** in LongCat's), 3 s zero-shot cloning for all 4 anchors, instruction control, 9 preset voices incl. **Beijing male (`Dylan`)**, Sichuan (`Eric`), `Vivian`, `Serena`, `Uncle_Fu`. Same family as Pica → one stack could cover HK Cantonese + CN Mandarin. 24 kHz, CUDA/ROCm. |
| **2 — Fast, strong, independent** | **`FunAudioLLM/Fun-CosyVoice3-0.5B-2512`** | **Apache-2.0** | 0.5B; `test-zh` CER **1.21 / SIM 78.0** (RL 0.81 / 77.4), `test-hard` 6.71; 9 languages + **18+ Chinese dialects** (incl. Guangdong, Sichuan, etc.); zero-shot cloning + instruct control; 6.1 GB VRAM, RTF 0.49 (A100). **#1 on Qwen3-ASR in the Taiwan benchmark** (median MER 0.035; Breeze ASR 0.064) — good for BOTH zh-CN and zh-TW. |
| **3 — Best MIT license** | **`meituan-longcat/LongCat-AudioDiT-1B`** / **`-3.5B`** | **MIT** | Zero-shot cloning (prompt audio + text); Seed-benchmark **ZH CER 1.18 (1B) / 1.09 (3.5B)**, **ZH SIM 0.812 / 0.818** (SOTA speaker similarity), ZH-Hard 6.33 / 6.04; 24 kHz; `zh, en` only (no dialect/TW controls documented); 3.5B is heavy. |
| **4 — Unified multilingual + pronunciation control** | **`OpenMOSS-Team/MOSS-TTS-v1.5`** (+ `Local-Transformer-v1.5`) | **Apache-2.0** | 31 languages incl. `yue`; **Pinyin/IPA pronunciation control**, `[pause 3.2s]` inline pauses, long-form, zero-shot cloning; v1.5 Delay = **8.49B** (Qwen3-8B backbone, 24 kHz mono); Local-Transformer-v1.5 = **4B** with **48 kHz stereo** tokenizer (downmix to mono for JadePass); official GGUF/ONNX via llama.cpp. MOSS-TTS 1.0: ZH CER 1.85 / 73.4 (VoxCPM2 table) or 1.20 / 0.788 (LongCat table); Taiwan benchmark top-5 tied (0.044 / 0.067; 13.8 GB VRAM). Heavy — evaluate only if unification matters. |
| **5 — Taiwan specialists** | **`OpenFormosa/BlueMagpie-TTS`** (v1) / **`BlueMagpie-TTS-v2`** | **Apache-2.0** (weights) | Taiwan Mandarin + **Chinese–English code-switching** (v1: **48 kHz**); v2 adds Taiwanese Hokkien + explicit **pronunciation / duration / pause / stress control** (e.g. `垃圾` → ㄌㄜˋ ㄙㄜˋ) but **outputs 16 kHz only**. VoxCPM-derived → fits existing pipeline; ref-audio cloning from own `T1_xiao_lin` anchor. **Bundled speaker vectors are research-only — extract your own embedding.** |
| **6 — Taiwan control** | **`MediaTek-Research/BreezyVoice`** | **Apache-2.0** | CosyVoice-based Taiwan Mandarin with **注音 (bopomofo) phonetic control** + zero-shot cloning. June-2026 benchmark: **weakest of 7** (MER 0.178 raw), long-form degradation (+0.272), huge VRAM (median 13 GB, peaks 48 GB) — but phonetic control helps most (`−0.071` MER). Use only if 注音 control is needed. |
| **7 — Tiny TW / CPU** | **`Jakevin/luroufan-tts`** | **Apache-2.0** | 4.5M-param `chibi-tts`, **3.3 MiB** WASM/GGUF; 100 % from-scratch Taiwan Mandarin on **CC0** Common Voice 25 zh-TW (Taiwan accent); default single voice `luroufan_girl`; Whisper CER 2.71 % (ZH, N=30), TW-accent prob 0.91; no cloning. |
| **8 — Compact multilingual** | **`bgub/pokka`** | **Apache-2.0** | 421M, **497 MB Q8**, 25 languages incl. `zh` + `yue`; zero-shot cloning; MiniMax 50-prompt Mandarin CER **1.09 %** (Mini 0.97 %); Rust runtime, CPU/Metal/WASM fast. Good compact fallback; self-reported. |
| **9 — Per-voice fine-tune** | **`RVC-Boss/GPT-SoVITS`** | **MIT** | zh + yue; 5 s zero-shot + few-shot fine-tune per persona; more setup; no official Mandarin benchmark. |
| **10 — Legacy / no-clone** | Kokoro-82M (Apache-2.0; MiniMax zh CER 1.42 %, no cloning), MeloTTS (MIT; zh; no cloning), Piper (no cloning), PaddleSpeech | — | Low priority; useful only as non-cloning offline fallbacks. |

**Bottom line:** **Yes, do the Mandarin study — the answer is “don’t rip out VoxCPM2 yet, but run a 3-way A/B (VoxCPM2 vs Qwen3-TTS 1.7B vs Fun-CosyVoice3 0.5B, plus LongCat 1B and BlueMagpie for TW if needed).”** VoxCPM2 is already top-tier in the only independent Taiwan-Mandarin benchmark, while Qwen3-TTS/Fun-CosyVoice3 could win on zh-CN / Taiwan code-switching and let us unify on one family with the Cantonese pick (Pica).

---

## 2. Benchmark evidence (as reported — mind the eval kit)

### 2.1 Seed-TTS-eval (Mandarin) — cross-model table reproduced in VoxCPM2 README

| Model | Params | ZH CER (%) ↓ | ZH SIM ↑ | EN WER (%) ↓ | EN SIM ↑ | Hard CER ↓ |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| `Qwen3-TTS` | 1.7B | **1.23** | 71.7 | 1.22 | 77.0 | 6.76 |
| `VoxCPM2` (current) | 2B | 1.84 | 75.3 | 0.97 | 79.5 | 8.13 |
| `MOSS-TTS` | 8B | 1.85 | 73.4 | 1.20 | 78.8 | — |
| `LongCat-Audio-DiT` | 3.5B | 1.50 | 78.6 | 1.09 | 81.8 | 6.04 |
| `CosyVoice2` | 0.5B | 1.45 | 75.7 | 2.57 | 65.9 | 6.83 |
| `Fun-CosyVoice3-0.5B-2512` (own card) | 0.5B | 1.21 | 78.0 | 2.24 | 71.8 | 6.71 |
| `Fun-CosyVoice3-0.5B-2512_RL` (own card) | 0.5B | 0.81 | 77.4 | 1.68 | 69.5 | 5.44 |
| `IndexTTS2` | 1.5B | 2.23 | 70.6 | 1.03 | 76.5 | 7.12 |
| `VibeVoice` | 1.5B | 3.04 | 68.9 | 1.16 | 74.4 | — |
| `HiggsAudio-v2` | 3B | 2.44 | 67.7 | 1.50 | 74.0 | 55.07 |
| `OpenAudio-s1-mini` | 0.5B | 1.94 | 55.0 | 1.18 | 68.5 | 23.37 |
| `VoxCPM-0.5B` | 0.6B | 1.85 | 72.9 | 0.93 | 77.2 | 8.87 |
| `FishAudio S2` | 4B | 0.99 | — | 0.54 | — | 5.99 |

*Caveat: implementations/eval configs differ per paper (e.g. Qwen3-TTS shows 1.22/0.770 in LongCat’s table, 1.23/71.7 here). Compare within a column, not across columns.*

### 2.2 LongCat-AudioDiT table (Seed benchmark, ZH only)

| Model | ZH CER ↓ | ZH SIM ↑ | ZH-Hard CER ↓ | ZH-Hard SIM ↑ |
| :--- | ---: | ---: | ---: | ---: |
| `CosyVoice3.5` (not on HF) | **0.87** | 0.797 | **5.71** | 0.786 |
| `LongCat-AudioDiT-3.5B` (MIT) | 1.09 | **0.818** | 6.04 | **0.797** |
| `LongCat-AudioDiT-1B` (MIT) | 1.18 | 0.812 | 6.33 | 0.787 |
| `MOSS-TTS` | 1.20 | 0.788 | — | — |
| `Qwen3-TTS` | 1.22 | 0.770 | 6.76 | 0.748 |
| `CosyVoice3-1.5B` | 1.12 | 0.781 | **5.83** | 0.758 |
| `IndexTTS2` | 1.03 | 0.765 | 7.12 | 0.755 |
| `CosyVoice2` | 1.45 | 0.748 | 6.83 | 0.724 |
| `F5-TTS` (NC) | 1.56 | 0.741 | 8.67 | 0.713 |
| `Spark-TTS` (NC) | 1.20 | 0.672 | — | — |

### 2.3 Independent Taiwan-Mandarin + code-switching comparison (June 2026)

`JacobLinCool/zh-tw-tts-comparison` — 25 Taiwan code-switch sentences (`tw-codeswitch-ner` quick test), shared Taiwan reference voice, A100-80GB; **median MER = CER(zh) + WER(en)**; two ASRs: `qwen3` = Qwen3-ASR-1.7B, `breeze` = MediaTek Breeze-ASR-25 (Taiwan-tuned). Best condition per model:

| Model | MER (Qwen3 ASR) ↓ | MER (Breeze ASR) ↓ | RTF (A100) | Peak VRAM | Long-form Δ | Notes |
| :--- | ---: | ---: | ---: | ---: | ---: | :--- |
| `cosyvoice3` (Fun-CosyVoice3 0.5B) | **0.035** | 0.064 | **0.49** | 6.1 GB | −0.000 | Top on Qwen3 ASR; robust long inputs |
| **`voxcpm2` (current)** | 0.043 | **0.049** | 1.11 | 8.6 GB | −0.007 | **#1 on Breeze ASR; top-5 tied** |
| `moss` | 0.044 | 0.067 | 0.99 | 13.8 GB | −0.028 | Top-5 tied |
| `omnivoice` (weights **CC-BY-NC** → excluded) | 0.045 | 0.085 | 0.15 | 3.4 GB | +0.004 | Fast but non-commercial |
| `qwen3tts` | 0.051 | 0.067 | 1.46 | 6.4 GB | +0.021 | Top-5 tied; no phonetic-control path |
| `chatterbox` | 0.091 | 0.130 | 1.03 | 7.8 GB | +0.097 | Significantly worse |
| `breezyvoice` | 0.106 | 0.149 | 1.59 | 48.4 GB (peak) | +0.272 | Significantly worse; best phonetic-control lift (−0.071) |

**Reading of the benchmark:** top 5 models are **statistically tied** on MER (paired-bootstrap CIs include 0); only Chatterbox & BreezyVoice are significantly worse. ASR choice flips the #1 (CosyVoice3 vs VoxCPM2). n=25 sentences → not a crowning result, but it says **VoxCPM2 is already competitive for Taiwan Mandarin** and **Fun-CosyVoice3 is the strongest cheap challenger**. Not covered in this benchmark: BlueMagpie (Dec 2026), LongCat-AudioDiT, luroufan-tts. The repo also has a MUSHRA-style blind-listening protocol (`outputs/EVAL_METHOD.md`) we can copy for native-ear QA.

### 2.4 Other reported numbers

- **Fun-CosyVoice3-0.5B-2512** (HF card, Dec 2025): test-zh CER 1.21 / SIM 78.0; RL model 0.81 / 77.4; test-hard 6.71 / 75.8 (RL 5.44 / 75.0); 9 languages + 18+ dialects; zero-shot clone; instruct.
- **Qwen3-TTS** (Qwen README): 10 languages + dialectal voice profiles; **9 CustomVoice presets** — Chinese: `Vivian`, `Serena`, `Uncle_Fu`; Beijing: `Dylan`; Sichuan: `Eric`; English: `Ryan`, `Aiden`; Japanese: `Ono_Anna`; no Cantonese/Taiwan preset. 3 s clone from Base; streaming ~97 ms; instructions control (emotion/pace). Apache-2.0.
- **LongCat-AudioDiT** (Meituan, MIT): 1B & 3.5B; `zh, en`; 24 kHz; zero-shot cloning (`prompt_audio` + `prompt_text`); `guidance_method apg`; max_wav_duration 30 s; no dialect/TW controls documented.
- **MOSS-TTS v1.5** (Apache-2.0): 31 langs; Pinyin/IPA control; `[pause 3.2s]`; Local-Transformer v1.5 = 48 kHz stereo; MOSS-TTS 1.0 ZH CER 1.85 / 73.4 (VoxCPM2 table).
- **BlueMagpie-TTS v1** (Apache-2.0 weights; OpenFormosa): 48 kHz; Taiwan Mandarin + Chinese–English code-switching; internal test CER **7.44 %** vs baseline **11.45 %**; ref-audio cloning (no transcript needed, 3 s+); `retry_badcase`; CPU RTF ~2.5 / MPS ~1.1 / MLX ~0.77; ~8 GB model; VoxCPM-derived. **Bundled `speaker_centroids.pt` research-only** → use own `T1_xiao_lin` embedding.
- **BlueMagpie-TTS v2** (Apache-2.0; gated auto-approve; Dec 2026): Taiwan Mandarin + **Taiwanese Hokkien** + code-switching; explicit **pronunciation / duration / pause / stress control** in text (`垃圾` → ㄌㄜˋ ㄙㄜˋ); **16 kHz output only**; needs 2.6 GB + 2.3 GB Barbet; CPU/GPU (~6 GB VRAM); extra components (CAM++, watermark, CMU dict, MFA, MOE dictionary CC BY-ND 3.0 TW) outside Apache.
- **BreezyVoice** (MediaTek, Apache-2.0): Taiwan Mandarin, 注音 control (`[:ㄏㄠ3]`), zero-shot cloning; benchmark above.
- **luroufan-tts** (Apache-2.0): 4.5M params, 3.3 MiB; single voice; CC0 Taiwan data; Whisper CER 2.71 % ZH; 76× RT on M4 Pro via WebAssembly.
- **pokka** (Apache-2.0): 421M; 497 MB Q8; MiniMax 50-prompt Mandarin CER **1.09 %** (Pokka Mini **0.97 %**); Cantonese 2.08 % self-reported; zero-shot cloning 5–10 s; 25 languages. Same table: Qwen3-TTS **0.6B** 2.32 % on finished clips (but 17.32 % counting unfinished — it had 8/750 runaway clips), Kokoro-82M 1.42 %.
- **VibeVoice-1.5B** (MIT): zh/en; long-form 4-speaker; **automatically embeds an audible “generated by AI” disclaimer in every synthesized file** → unsuitable for 1–4 s learning clips.
- **Step-Audio-TTS-3B** (Apache-2.0): zh/en; SEED test-zh CER 1.53 (their table); emotion/style + rap/humming; official card doesn’t document zero-shot cloning (3rd-party nodes claim clone).
- **Chatterbox-Multilingual-zh-cmn** (MIT; 2.14 GB): single-language pack for Mandarin; zero-shot cloning; weakest-but-one in the Taiwan benchmark; no phonetic control.
- **Kokoro-82M** (Apache-2.0): has Mandarin voices; MiniMax zh CER 1.42 %; no cloning (fixed voices only).
- **Cloud**: Azure has `zh-CN` + `zh-TW` neural voices (project-approved Plan B), Google `cmn-CN`/`cmn-TW`, MiniMax, ElevenLabs Mandarin; not open weights.

---

## 3. Excluded (license or unsupported)

| Model | Reason |
| :--- | :--- |
| **`IndexTeam/IndexTTS-2.5`** | **bilibili-model-license** (commercial use requires contact); languages zh/en/ja/es/ar — no Cantonese/TW-specific; great emotion control but not free for our Play Store use. |
| **`fishaudio/s2-pro`, `s1-mini`** | Fish Audio research/non-commercial license (repo already excludes s2-pro); paid API is approved fallback. |
| **`k2-fsa/OmniVoice`** | Code Apache-2.0 but **weights CC-BY-NC** (Emilia-derived) — excluded; benchmark-only reference. |
| **`SWivid/F5-TTS`**, **`SparkAudio/Spark-TTS`** | CC-BY-NC / CC-BY-NC-SA. |
| **`herimor/voxtream3`** | CC-BY-NC-4.0. |
| **`bosonai/higgs-audio-v2-*`** | `license: other` (non-standard; not verified commercial-friendly). |
| **`microsoft/VibeVoice-1.5B`** | MIT, but auto-embeds audible AI disclaimer in every output → unusable for short clips. |
| **`facebook/mms-tts-*`**, **MMS** | CC-BY-NC-4.0. |
| **`typangaa/canto-tts`** (Cantonese fine-tune of `MOSS-TTS-Nano`) | No Mandarin by design (the base `MOSS-TTS-Nano-100M` has `zh` but is older/smaller — not a Mandarin contender). |

**Taiwan Mandarin dataset/eval resources:** `JacobLinCool/common_voice_25_zh-TW_taiwan_accent` (**CC0-1.0**, Common Voice 25 Taiwan-accent subset), `JacobLinCool/tw-codeswitch-ner` (no license field — use as private eval), `OpenFormosa` demos; `WenetSpeech-Yue`/MDCC are Cantonese, not Mandarin.

---

## 4. What this means for JadePass

### 4.1 Keep VoxCPM2 as the Mandarin baseline
- Independent Taiwan-Mandarin + code-switch benchmark (June 2026): VoxCPM2 is **#1 with Taiwan-tuned ASR** and statistically tied for #1 with Qwen3-ASR; robust on long inputs; only 8.6 GB VRAM; already integrated at 48 kHz with `{pinyin}` overrides and 9 dialects.
- zh-CN: VoxCPM2's Seed-TTS-eval ZH CER 1.84 / SIM 75.3 is mid-pack — Qwen3-TTS (1.23), Fun-CosyVoice3 (1.21), LongCat (1.09–1.50), MOSS (1.85) all look competitive or better on paper, but the only independent *Taiwan* test puts VoxCPM2 at the top for TW; zh-CN needs our own A/B on real JadePass lines (the benchmark mix is Taiwan code-switching only).

### 4.2 Why an A/B is still worth it
1. **Unification with Cantonese:** If Pica (Qwen3-TTS) wins the HK lines, using **Qwen3-TTS 1.7B Base** for zh-CN too means one engine, one cloning API, one provenance record. Test if its Mandarin cloning (M1/M2/B1) and TW (T1) matches VoxCPM2.
2. **TW vocabulary/pronunciation:** `T1_xiao_lin` has 30 zh-TW clips with TW-specific words (`捷運`, `影片`, `便當`, `悠遊卡`, `不會`). **BlueMagpie-TTS v1** (48 kHz, Taiwan Mandarin frontend, ref-audio cloning from `T1_xiao_lin`) and **Fun-CosyVoice3** (top on Qwen3-ASR in the TW benchmark) are the two most relevant challengers; **BlueMagpie v2** adds explicit TW pronunciation control if the 16 kHz output is acceptable for short clips (then upsampled to 48 kHz Opus).
3. **Polyphone control:** VoxCPM2 has `{pinyin}` overrides and MOSS-TTS v1.5 has Pinyin/IPA control; Qwen3-TTS/Fun-CosyVoice3 do not document inline pinyin tags — verify whether their text frontends handle the audit's P2 polyphone fixes (`rènao`, `wó gǎn`, `déng wǒ`, `huí bu liǎo`, `wó kǎolǜ`, `kèqì`, `dìdao`) without hacks.
4. **B1 Beijing flavor / M2 muffled baseline:** Qwen3-TTS CustomVoice `Dylan` is male Beijing (not female); for `B1_auntie_zhang` (female), cloning from her own anchor on Qwen3-TTS Base or VoxCPM2 both preserve her Beijing lilt. `M2_male_clear` was the muffled baseline in the audit — test a fresh Qwen3-TTS or LongCat clone for M2 (`13` clips).

### 4.3 Suggested pilot (1–2 days, ~20–30 representative Mandarin clips)
- **Sample:** 12 zh-CN (`M1` ×4, `B1` ×3, `M2` ×3, legacy ×2) + 8 zh-TW (`T1`, incl. `捷運/影片/便當/悠遊卡/不會`, Tri-Bridge clips) + the audit's P2 polyphone lines.
- **Contenders:**
  1. `Qwen/Qwen3-TTS-12Hz-1.7B-Base` — ICL clone from `M1/M2/B1/T1` anchors (5–15 s + transcript); also test `CustomVoice` presets (`Vivian/Serena/Uncle_Fu` for CN, `Dylan` for Beijing male, none for TW).
  2. `FunAudioLLM/Fun-CosyVoice3-0.5B-2512` — zero-shot clone from same anchors (6.1 GB VRAM, RTF 0.49).
  3. `meituan-longcat/LongCat-AudioDiT-1B` (MIT) — zero-shot cloning (`prompt_audio` + `prompt_text`), 24 kHz.
  4. `OpenFormosa/BlueMagpie-TTS` (v1, 48 kHz) — `T1` zh-TW only; own `T1_xiao_lin` embedding (not bundled centroids).
  5. (optional) `OpenMOSS-Team/MOSS-TTS-v1.5` / `Local-Transformer-v1.5` if pinyin control / long-form matters.
  6. Baseline: current VoxCPM2 `.ogg` clips.
- **ASR judges:** `MediaTek-Research/Breeze-ASR-25` (Apache-2.0, Taiwan-tuned, code-switch) + `Qwen/Qwen3-ASR-1.7B` (general zh) → **median MER = CER(zh) + WER(en)**, following `JacobLinCool/zh-tw-tts-comparison` (same metric lets us compare to its numbers).
- **Also check:** truncation/endings; leading silence; brightness proxy (`check_audio_pack.py`); speaker similarity (reuse `Qwen3-TTS` speaker encoder / WavLM); native-ear blind A/B (user).

### 4.4 Adoption & bookkeeping (if a model wins)
- Re-render only the winning subset (zh-CN or zh-TW or both); keep VoxCPM2 `.ogg` for rollback.
- Update: `docs/provenance/audio_build_manifest.json` (engine, license, SHA, cloning mode, params, per-clip QA), `tools/build_audio/audio_manifest.json`, `SettingsAttributionSheet.kt:307` (currently “VoxCPM2 (Apache 2.0)”), **`ToneDuelScreen.kt:473`** (“AI-synthesized clips (VoxCPM2)”), `docs/COMPLIANCE_AND_QA.md` §1/§4, `docs/ROADMAP_AND_DECISIONS.md` “Audio Strategy”, `README.md:14`, `LOCAL_HANDOFF.md:53`, `docs/DESIGN_AND_CONTENT_BACKLOG.md`.
- Re-run `python3 tools/build_audio/check_audio_pack.py --strict`, `python3 tools/content_factory/verify_kotlin_sync.py --strict-assets`, `bash tools/preflight_check.sh`.
- **TW sample-rate note:** BlueMagpie v2 is 16 kHz → would need upsampling and a brightness check; v1 is 48 kHz (same as VoxCPM2) → cleaner.
- **Provenance note:** Qwen3-TTS base = 5 M+ h undisclosed data; Fun-CosyVoice3/CosyVoice = large in-house corpus; LongCat = MIT; BlueMagpie = VoxCPM-derived + OpenFormosa data (weights Apache-2.0; speaker centroids research-only); VoxCPM2 = 2 M+ h. Record whichever is used.

---

## 4a. Runtime reality check — Colab free T4 vs CPU-only Windows PC (verified 2026-12-31)

**Colab free tier = NVIDIA T4, ~15–16 GB VRAM, ~12.7 GB RAM.** T4 has **no native bf16** → prefer `float16` where loading is slow/unsupported; `flash-attn` optional.

| Model | Colab free T4 | Local Windows PC, **no GPU** |
| :--- | :--- | :--- |
| **VoxCPM2 (current)** | ✅ current pipeline | ❌ GPU only in practice |
| **Qwen3-TTS 1.7B Base / CustomVoice** | ✅ ~4.5 GB (0.6B ~1.8 GB); fp16 on T4 | ❌ impractical |
| **Fun-CosyVoice3-0.5B-2512** | ✅ ~6.1 GB VRAM observed; RTF 0.49 (A100) | ❌ too slow in practice |
| **LongCat-AudioDiT-1B / 3.5B** | ✅ 1B safe (~3–4 GB fp16 + UMT5/VAE); 3.5B ⚠️ tight on 15 GB — test with `batch=1`, short text | ❌ |
| **MOSS-TTS v1.5** | ❌ 8.49B Delay won't fit 16 GB; ⚠️ Local-Transformer-v1.5 is 4B (48 kHz stereo) — quantize/offload or skip on T4 | ❌ |
| **BlueMagpie-TTS v1 (48 kHz)** | ✅ ~8 GB download; CUDA/MLX/MPS/CPU | ⚠️ CPU supported (RTF ~2.5 on Apple M; x86 slower); **Windows untested** → use WSL/Colab |
| **BlueMagpie-TTS v2 (16 kHz)** | ✅ ~6 GB VRAM; needs 2.6 GB + 2.3 GB Barbet | ⚠️ Docker/Linux tested; Windows via container only |
| **BreezyVoice** | ⚠️ VRAM median ~13 GB, **peak 48 GB** in benchmark → may OOM on T4; CPU possible but slow | ⚠️ CPU possible, slow |
| **Chatterbox-Multilingual-zh-cmn** | ✅ (~8 GB); weak in TW benchmark | ❌/slow |
| **pokka (421M, zh+yue)** | ✅ easily | ✅ **`pip install pokka-tts`** — Windows x64 wheels (Py 3.12+), Rust CPU backend, 497 MB Q8, cloning; ~9.7× RT on M4 Pro CPU |
| **luroufan-tts (TW, 4.5M)** | ✅ trivial | ✅ 3.3 MiB WASM/Node — runs on any PC; single voice, no cloning |
| **Kokoro-82M / MeloTTS / PaddleSpeech (zh)** | ✅ | ✅ CPU real-time-ish; **no cloning** (fixed voices) |
| **IndexTTS-2.5 / Fish S2 / F5 / Spark / OmniVoice** | (hardware yes) | (hardware yes) — but **excluded by license**, see §3 |

Bottom line: **free Colab T4 covers all recommended Mandarin picks except MOSS-TTS 8B (and BreezyVoice is VRAM-risky)**; **CPU-only Windows local is realistic only for `pokka` (zh+yue + cloning), `luroufan-tts` (TW single voice), and Kokoro/MeloTTS (zh fixed voices)** — enough for quick offline auditions, not for the quality re-render.

## 5. Sources

- `VoxCPM2`: https://huggingface.co/openbmb/VoxCPM2 · https://github.com/OpenBMB/VoxCPM
- `Qwen3-TTS`: https://huggingface.co/Qwen/Qwen3-TTS-12Hz-1.7B-Base · https://huggingface.co/Qwen/Qwen3-TTS-12Hz-1.7B-CustomVoice · https://github.com/QwenLM/Qwen3-TTS (arXiv:2601.15621)
- `Fun-CosyVoice3-0.5B-2512`: https://huggingface.co/FunAudioLLM/Fun-CosyVoice3-0.5B-2512 · https://github.com/QwenAudio/CosyVoice
- `LongCat-AudioDiT`: https://huggingface.co/meituan-longcat/LongCat-AudioDiT-3.5B · https://huggingface.co/meituan-longcat/LongCat-AudioDiT-1B
- `MOSS-TTS-v1.5`: https://huggingface.co/OpenMOSS-Team/MOSS-TTS-v1.5 · https://huggingface.co/OpenMOSS-Team/MOSS-TTS-Local-Transformer-v1.5 · https://github.com/OpenMOSS/MOSS-TTS (arXiv:2603.18090)
- Taiwan-Mandarin comparison: https://github.com/JacobLinCool/zh-tw-tts-comparison (`outputs/REPORT.md`, `outputs/EVAL_METHOD.md`)
- `BlueMagpie-TTS`: https://github.com/OpenFormosa/BlueMagpie-TTS · https://huggingface.co/OpenFormosa/BlueMagpie-TTS · `BlueMagpie-TTS-v2`: https://github.com/OpenFormosa/BlueMagpie-TTS-v2 · https://huggingface.co/OpenFormosa/BlueMagpie-TTS-v2
- `BreezyVoice`: https://github.com/mtkresearch/BreezyVoice · https://huggingface.co/MediaTek-Research/BreezyVoice (arXiv:2501.17790)
- `luroufan-tts`: https://huggingface.co/Jakevin/luroufan-tts · https://github.com/Jakevin/luroufan-tts
- `pokka`: https://huggingface.co/bgub/pokka · https://github.com/bgub/pokka
- `Chatterbox-Multilingual-zh-cmn`: https://huggingface.co/ResembleAI/Chatterbox-Multilingual-zh-cmn
- `VibeVoice-1.5B`: https://huggingface.co/microsoft/VibeVoice-1.5B
- `Step-Audio-TTS-3B`: https://huggingface.co/stepfun-ai/Step-Audio-TTS-3B
- `Kokoro-82M`: https://huggingface.co/hexgrad/Kokoro-82M
- ASR judges: https://huggingface.co/MediaTek-Research/Breeze-ASR-25 · https://huggingface.co/Qwen/Qwen3-ASR-1.7B
- Datasets: https://huggingface.co/datasets/JacobLinCool/common_voice_25_zh-TW_taiwan_accent (CC0-1.0) · https://huggingface.co/datasets/JacobLinCool/tw-codeswitch-ner
- Cloud (verify at use): Azure Speech language support (zh-CN / zh-TW voices); Google Cloud TTS (`cmn-CN`, `cmn-TW`); MiniMax; ElevenLabs (Mandarin).
