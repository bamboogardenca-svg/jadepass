# JadePass (`玉通`) — Free / Open-Weight Cantonese TTS Model Research (`2026-12-31`)

> **Purpose:** Find the best freely usable (open-weight, commercially licensed) Cantonese TTS models we can adopt for JadePass's offline pre-rendered audio pack, and decide what to pilot next.
> **Scope of evidence:** Hugging Face / GitHub model cards, vendor benchmarks, and public docs retrieved 2026-12-31. Benchmark numbers are **as reported by the publishing project** unless noted — different test sets are **not** directly comparable.
> **Baseline at authoring time (pre-Pica / pre-rc7 historical):** `openbmb/VoxCPM2` (Apache-2.0, 2B, 48 kHz, Mode 2 Ultimate Cloning, `306` clip IDs / `280` `.ogg`). Pack split then: **`150` zh-HK clip IDs (`138` unique files; `A1_male_clear` 84, `G1_uncle_bo` 26, `A2_female_news` 25, `legacy/None` 15 by clip ID)**, `126` zh-CN clip IDs, `30` zh-TW clip IDs. **Current (2027-01-01, after Pica zh-HK pass + 6-file lang fix + 2027-01-01 retakes):** `312` clip IDs / `286` audio files / `3,528,372` B — clip-ID buckets `153 zh-HK / 129 zh-CN / 30 zh-TW`; file buckets `141 zh-HK / 120 zh-CN / 25 zh-TW`; zh-HK is now `129 Pica files + 12 retained VoxCPM2 files` (the Pica pilot recommended in §1 below was adopted).
>
> **Changelog 2026-12-31 (later same day):** added sweep finds (`SoulX-Podcast`, `pokka`, `Kuih-TTS`, `ZONOS3-Small`, `OmniVoice` etc.) and corrected the cloud notes (Azure now has **6** `zh-HK` voices; **ElevenLabs now lists Cantonese `yue`**; MiniMax 2 presets + Jyutping overrides; Fish Audio S3 Pro lists Cantonese at Tier 4). See §5 and §5a.

---

## 1. TL;DR — Recommendation

| Rank | Model | License | Why it matters for JadePass |
| :--- | :--- | :--- | :--- |
| **1 — Top pick to pilot** | **`koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview`** (Qwen3-TTS 1.7B fine-tune) | **Apache-2.0** | Best published Cantonese results: colloquial HK Cantonese + **Cantonese–English code-switching** + **inline Jyutping override tags** (`<\|phon_start\|>saa<\|t1\|> de<\|t1\|><\|phon_end\|>`) + zero-shot cloning from own 5–15 s anchor clips. Directly beats `VoxCPM2-ZS` on every reported Cantonese metric (see §4). 24 kHz, CUDA/ROCm. **Preview release** (2026-12) — pin weights, native-ear QA first. |
| **2 — Cleanest provenance / CPU** | **`jmtl/hk-cantonese-cc0-qwen3-tts`** (LoRA on Qwen3-TTS 1.7B) + GGUF (`v0.0.6`, 2026-12-25) | **Apache-2.0** | Trained **only on CC0 Common Voice `yue` (47 h)**; same Qwen3-TTS Cantonese architecture family; runs **CPU via GGUF** (q8 2.0 GB + 291 MB codec; ~30 s per short line on 2 cores) or GPU via `qwen-tts`/`qwen3-tts.cpp`; also reads Mandarin (`cmn`). **Single baked female voice** (`hk_voice_343`) → good for A2-style narrator, not 7 personas. 0.6B variant exists but maintainer says it **fails the quality gate** (≈2× CER, lost endings). |
| **3 — Second Qwen3-TTS-line option** | **`cantonese-dev/cantonese-1.2-0.6b`** / **`cantonese-1.2-1.7b`** / **`1.7b-v1.1`** (own Qwen3-TTS-architecture fork) | **Apache-2.0** | 0.6B q8 GGUF **0.99 GB** + 0.27 GB codec; `ggk`/`gguf-core` runtime; **OpenAI-compatible `/v1/audio/speech`**, voice design + voice cloning, 24 kHz. New (Nov–Dec 2026) with thin docs and **no published benchmarks** — cheap to test, don't rely on it without A/B. |
| **4 — Heavyweight unified multilingual** | **`OpenMOSS-Team/MOSS-TTS-v1.5`** (+ `MOSS-TTS-Local-Transformer-v1.5`) | **Apache-2.0** | **31 languages incl. Cantonese (`yue`)**; zero-shot cloning, Pinyin/IPA pronunciation control, `[pause 3.2s]` inline pauses, long-form; 8B Delay model (production) — heavy GPU. **No public Cantonese benchmark yet.** Good candidate if we want one engine for zh-CN/zh-TW/Cantonese later. |
| **5 — Research-backed Cantonese baseline** | **`ASLP-lab/Cosyvoice2-Yue`** / **`Cosyvoice2-Yue-ZoengJyutGaai`** (WSYue-TTS) | **Apache-2.0** | Dedicated CosyVoice2 0.5B Cantonese models trained on **WenetSpeech-Yue (21,800 h)**; zero-shot cloning + instruct `用粤语说这句话`. WSYue-eval: MER 10.33/9.49, SIM 0.62/0.67; Pica's benchmark scores it CER 12.13 % on colloquial HK prompts. Solid independent baseline (non-Qwen family). |
| **6 — Tiny CPU** | **`ASLP-lab/M5-TTS`** (50M) | **Apache-2.0** | 50M LM; 6 languages + `--lang Chinese --accent yue` (Cantonese) & Sichuan; zero-shot cloning; 24 kHz; **CPU streaming RTF 0.653**, 225 ms first chunk on Xeon. Lowest Cantonese MER in its own table (8.55/8.70) but **low speaker similarity** (0.47/0.51). |
| **7 — Keep for Mandarin/TW (now)** | **`openbmb/VoxCPM2`** (current) | **Apache-2.0** | 48 kHz, 30 languages + 9 Chinese dialects incl. `粤语`; excellent for zh-CN/zh-TW lines already built; **weak on Cantonese polyphones/tones** (tone error 22.42 % vs Pica 4.74 %; colloquial CER 6.90 % vs 1.79 %; own MiniMax MLS Cantonese WER 38.584). Keep for Lines 2–4 unless Qwen3-TTS wins there too. |
| **8 — Persona fine-tuning** | **`RVC-Boss/GPT-SoVITS`** | **MIT** (weights `lj1995/GPT-SoVITS` also MIT) | `yue` supported (cross-lingual); 5 s zero-shot clone + few-shot fine-tune per voice; good for one-off character voices; no official Cantonese benchmark. |
| **9 — Minimal CPU fallback** | **`typangaa/canto-tts`** (`MOSS-TTS-Nano` 0.1B fine-tune) | **Apache-2.0** | CPU ONNX, 48 kHz; HK Cantonese + English code-switch only (**no Mandarin**); **single baked voice**, no cloning in ONNX path; gates: CER 11.82 %, tone accuracy 84.22 %, code-switch CER 13.87 %; `best_of_n` ASR reranking option. |
| **10 — Niche / caution** | `jmtl/hk-cantonese-cc0-kitten-tts-2-qat` | Stellon Labs Community License (**commercial free only under US$1 M revenue/funding** — verify) | 1.4B ternary, 1.26 GB, CC0-trained; **slow** (27–31 s/line cold CPU; phone 12–16× slower) and less natural than Qwen3-TTS per author. |

**Suggested decision:** run a **1–2 day pilot of Pica** on the `150` zh-HK clip IDs (starting with the polyphone/re-take problem clips from the 2026-12-31 audit), with `jmtl` 1.7B GGUF (CPU) and `cantonese-dev` 0.6B as cheap parallel checks, judged by **`koelony/Qwen3-ASR-1.7B-Cantonese-HK`** + native ear. Keep VoxCPM2 for zh-CN/zh-TW. If Pica wins, re-render only the zh-HK clips, update provenance/attribution, keep old `.ogg` for rollback.

---

## 2. Requirements this research scores against

From the repo (`docs/ROADMAP_AND_DECISIONS.md`, `docs/COMPLIANCE_AND_QA.md`, `docs/provenance/audio_build_manifest.json`, `SettingsAttributionSheet.kt`):

1. **License:** must allow commercial distribution (Play Store app) **and** redistribution of generated audio; pref. OSI (Apache-2.0 / MIT). Repo already excludes `words.hk`, `espeak-ng`, `edge-tts`, `seed-tts`, and `fishaudio/s2-pro` research weights.
2. **Cantonese quality:** HK Cantonese 6 tones, changed tones (`變調`), polyphones (e.g. `正 zeng3`, `平 peng4`, `廟街 miu6`, `一碟 dip2`), colloquial particles (`係/喺/嘅/咗/㗎/咩/喎/啦`), English code-switching.
3. **Voice casts:** 7 self-recorded anchor personas (`A1_male_clear`, `A2_female_news`, `G1_uncle_bo`, `B1_auntie_zhang`, `T1_xiao_lin`, `M1_approved`, `M2_male_clear`) + `legacy_v1_1`; **zero-shot / ICL cloning from own anchors** preferred (no third-party voice cloning).
4. **Mandarin coverage:** zh-CN + zh-TW lines (Lines 2–4) ideally from the same or a known-good engine.
5. **Control:** ability to override polyphone readings (Jyutping / pinyin tags) would directly prevent the `rc5` class of fixes.
6. **Offline build:** batch synthesis on Colab T4 / local GPU (free compute) or CPU; **JadePass ships pre-rendered Ogg/Opus**, no on-device model.
7. **Stability:** no truncation, no long leading dead air, consistent loudness (existing `check_audio_pack.py` + DSP v2 spec).
8. **Output format:** 48 kHz mono Opus 48 kbps preferred; 24 kHz source is acceptable (resample to 48 kHz before Opus).
9. **Provenance:** record engine, version/commit/SHA, license, and per-clip QA in `docs/provenance/audio_build_manifest.json`.

---

## 3. Candidate details (free / open-weight, commercially usable)

### 3.1 `koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview` — top pick to pilot

- **URL:** https://huggingface.co/koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview · code https://github.com/koelony/koel-tts-pica
- **License:** Apache-2.0 (same as base `Qwen/Qwen3-TTS-12Hz-1.7B-Base`).
- **Weights:** BF16 safetensors, 4.54 GB (`3.86 GB` talker + `682 MB` 12 Hz tokenizer), 24 kHz output; `qwen-tts` (CUDA / ROCm). SHA-256 checksums in `SHA256SUMS.txt`.
- **Capabilities:** colloquial Hong Kong Cantonese, **Cantonese–English code-switching**, zero-shot cloning from 5–15 s reference (`ref_audio` + `ref_text` ICL mode, or `x_vector_only_mode=True`), optional **inline Jyutping tags**: `<|phon_start|>saa<|t1|> de<|t1|><|phon_end|>`.
- **Usage constraints from card:** `language="auto"`, `non_streaming_mode=True`; keep chunks **≤ ~55 CJK chars** (split at punctuation; repo CLI `--max-chars 55`); rare literary polyphones may still take the colloquial reading unless tagged.
- **Reported benchmarks (Pica card):** see §4. Also reports 100 % natural end-of-speech completion; speaker cosine 0.9909 (Qwen3-TTS speaker encoder).
- **Limitations:** explicitly a **Preview** release (2026-12); evaluated only on HK Cantonese/code-switching — Mandarin/English-only may be worse than stock base; long-form prosody and hard polyphones "actively being improved"; use only consented voices (anchors are self-recorded → OK).
- **Fit:** direct replacement for the zh-HK lines; 24 kHz → resample to 48 kHz for the existing Opus pipeline.

### 3.2 `jmtl/hk-cantonese-cc0-qwen3-tts` (v0.0.6, 2026-12-25) + GGUF

- **URL:** https://huggingface.co/jmtl/hk-cantonese-cc0-qwen3-tts · GGUF https://huggingface.co/jmtl/hk-cantonese-cc0-qwen3-tts-GGUF · recipe https://github.com/dandelion-love/qwen3-tts-cantonese-recipe
- **License:** Apache-2.0. **Training data:** only CC0 Common Voice `yue` (47 h) — the cleanest Cantonese provenance in the landscape (though base Qwen3-TTS was trained on 5 M+ h undisclosed sources; the card makes no "purity" claim for the base).
- **Form:** PEFT **LoRA adapter** on `Qwen3-TTS-12Hz-1.7B-Base`; GGUF q8 2.0 GB / q4 1.3 GB + `qwen-tokenizer-12hz` 291 MB; CPU via `ggtts` (MIT Rust engine) or `qwen3-tts.cpp`, GPU via `qwen-tts`/recipe.
- **Voice:** single baked female speaker `hk_voice_343` (speaker id 3000); **Cantonese = `language="chinese"` / `-l zh`**; Mandarin = `cmn`/`mandarin` (v0.0.6 adds it; checked by one Cantonese speaker, not a native Mandarin judge).
- **Quality/limits (card):** keep **≤ ~35–40 chars** per piece; in the **ten non-Cantonese languages**, 8-bit ≈1 in 40 clips and 4-bit ≈1 in 20 lost a final word/character (mostly 12–14 s clips; none in base); Cantonese uses v0.0.5 weights unchanged. CPU ~30 s per short line on 2 cores, 1.4–2.4× slower than real time on a busy i9; blind listener v0.0.5 vs v0.0.1: 15 wins / 8 losses / 16 ties.
- **0.6B variant:** pre-release, **fails the 1.7B quality gate** (~2× CER, lost endings, drawn-out final phrases) — only if 1.7B doesn't fit.
- **Fit:** best "free, offline, CPU, CC0-data" option; A2-style narrator or fallback; not multi-persona unless we clone via base + adapter experiments.

### 3.3 `cantonese-dev` models (`cantonese-1.2-0.6b`, `cantonese-1.2-1.7b`, `cantonese-1.7b-v1.1`)

- **URL:** https://huggingface.co/cantonese-dev · guide https://cantonese.dev/llms-full.txt · runtime `ggk` (pip) or `gguf-core`.
- **License:** Apache-2.0. **Architecture:** custom `cantonese` talker (12 Hz speech tokenizer, 24 kHz encoder; configs resemble Qwen3-TTS layout, but the cards do not name an upstream base — not stock `qwen-tts`).
- **Files/CPU:** `cantonese-1.2-0.6b-q8_0.gguf` **0.99 GB** + `tts-tokenizer-12hz-q8_0.gguf` 0.27 GB + optional `pig_cantonese_0.6b_adapter-test-f16.gguf` 40 MB; 24 kHz; CPU/Metal/CUDA/ROCm/Vulkan.
- **Features:** plain TTS, **voice design** (plain-words description), **voice cloning** (5–15 s ref; with/without transcript), OpenAI-compatible `POST /v1/audio/speech` server, `--serve`, `--voice-dir`, `max_duration` 60 s default, `seed` default 42.
- **Status:** very new (Nov 2026), sparse docs, **no benchmarks** — cheap to evaluate, not yet trustworthy as a primary.
- **Fit:** low-footprint server / voice-design experiments; `cantonese-1.7b-v1.1` adds voice design + clone on 1.7B.

### 3.4 `OpenMOSS-Team/MOSS-TTS-v1.5` (+ `MOSS-TTS-Local-Transformer-v1.5`)

- **URLs:** https://huggingface.co/OpenMOSS-Team/MOSS-TTS-v1.5 · https://huggingface.co/OpenMOSS-Team/MOSS-TTS-Local-Transformer-v1.5 · GitHub https://github.com/OpenMOSS/MOSS-TTS · paper arXiv:2603.18090
- **License:** Apache-2.0. **Languages:** 31 incl. **Cantonese (`yue`)**, Chinese, English, Japanese, Korean, etc.
- **Capabilities:** zero-shot voice cloning, long-form, token-level duration control, **Pinyin/IPA pronunciation control**, code-switching, `[pause X.Ys]` inline pauses; v1.5: stronger language-tagged synthesis, more stable cloning, better long-reference/short-text cloning.
- **Size:** `MOSS-TTS-v1.5` = **8.49B** params (Qwen3-8B backbone; 24 kHz mono; recommended for production); `MOSS-TTS-Local-Transformer-v1.5` = **4B** (Qwen3-4B; **48 kHz stereo**). Official GGUF/ONNX paths exist via llama.cpp per the project README. Requires Transformers 5.0 / torch 2.9.1 + CUDA; heavy for a T4 (8B won't fit 16 GB).
- **Evidence:** no Canton-specific benchmark published; MOSS-TTS 1.0 topped Seed-TTS-eval (zh/en). **Fit:** future unified engine candidate; low priority for the immediate 150-clip Cantonese fix.

### 3.5 `ASLP-lab/WSYue-TTS` → `Cosyvoice2-Yue` & `Cosyvoice2-Yue-ZoengJyutGaai`

- **URLs:** https://huggingface.co/ASLP-lab/WSYue-TTS · dataset https://huggingface.co/datasets/ASLP-lab/WenetSpeech-Yue · GitHub https://github.com/ASLP-lab/WenetSpeech-Yue
- **License:** **Apache-2.0** (models). Training corpus **WenetSpeech-Yue 21,800 h is CC-BY-NC-4.0** (dataset itself non-commercial; models released Apache-2.0 — note the provenance mismatch if strict).
- **Base:** CosyVoice2-0.5B; zero-shot cloning via reference speech; `inference_instruct2(text, '用粤语说这句话', prompt_speech_16k)`; 24 kHz.
- **Benchmarks (WSYue-eval):** Easy MER 10.33 / SIM 0.62; Hard MER 9.49 / SIM 0.67.
- **Fit:** strong independent (non-Qwen) baseline; quality below Pica on Pica's colloquial test; good if we want a "second opinion" engine.

### 3.6 `FunAudioLLM/Fun-CosyVoice3-0.5B-2512` (and `CosyVoice2-0.5B`)

- **URLs:** https://huggingface.co/FunAudioLLM/Fun-CosyVoice3-0.5B-2512 · repo https://github.com/QwenAudio/CosyVoice
- **License:** Apache-2.0 (0.5B). **Languages:** 9 + **18+ Chinese dialects/accents incl. Guangdong**; instruct support (`请用广东话表达`); zero-shot cloning; 24 kHz; CV3-eval. No public Cantonese-only benchmark; a general-purpose fallback rather than a Cantonese specialist.

### 3.7 `ASLP-lab/M5-TTS` (50M) and `ASLP-lab/Llasa-1B-Yue`

- **M5-TTS:** Apache-2.0, 50M LM (uses Qwen3-TTS tokenizer), 24 kHz, `--lang Chinese --accent yue` (Cantonese) + Sichuan; zero-shot cloning; CPU streaming RTF **0.653** (4-core Xeon), 225 ms first chunk. Cantonese WSYue-eval: **Easy MER 8.55 / SIM 0.47; Hard MER 8.70 / SIM 0.51** — lowest MER, lowest SIM. Great cheap baseline / on-device future option.
- **Llasa-1B-Yue:** Apache-2.0, 1B; Easy MER 10.89 / SIM 0.51; Hard MER 12.78 / SIM 0.55. Weaker than CosyVoice2-Yue on both.

### 3.8 `RVC-Boss/GPT-SoVITS` (v2Pro / v3 / v4 / v5)

- **URL:** https://github.com/RVC-Boss/GPT-SoVITS · weights https://huggingface.co/lj1995/GPT-SoVITS
- **License:** **MIT** (code; pretrained HF model card lists MIT).
- **Cantonese:** `'yue': Cantonese` supported (cross-lingual + inference; Korean/Cantonese added 2024); 5 s zero-shot + few-shot fine-tune; pretrained weights for v2Pro/V5.
- **Caveat:** no official Cantonese benchmark; v3/v4 are picky about audio quality (per README). Good for locking a single persona with fine-tuning; more setup than Qwen3-TTS.

### 3.9 `typangaa/canto-tts` (MOSS-TTS-Nano 0.1B Cantonese fine-tune)

- **URLs:** https://github.com/typangaa/canto-tts · https://huggingface.co/typangaa/canto-tts-nano
- **License:** Apache-2.0 (inherits MOSS-TTS-Nano).
- **What:** CPU-first ONNX Runtime; 0.1B GPT-2 backbone; jyutping-phoneme input (auto Hanzi→Jyutping via `canto_hk_g2p`); **HK Cantonese + English code-switching only, no Mandarin**; 48 kHz stereo WAV; **single baked voice**, no runtime voice selection/cloning in ONNX path (torch backend/checkpoint supports zero-shot with `--ref-audio`).
- **Gates (author-reported):** CER **11.82 %**, tone accuracy **84.22 %**, code-switch CER **13.87 %** (100-sentence gate, N=5, Qwen3-ASR judge); `quality="best_of_n"` reranker (Whisper/SenseVoice) available. Pretrained on privately sourced data (not released).
- **Fit:** ultra-light offline fallback / pronunciation-verification toy; not primary quality.

### 3.10 `indiejoseph/JyutVoice` vs `hon9kon9ize/JyutVoice`

- **`indiejoseph/JyutVoice`** (GitHub, **MIT**): NAR TTS for Cantonese (13 M acoustic model + frozen CosyVoice2 flow decoder/vocoder, 24 kHz, ONNX CPU ~450 MB, RTF 0.55–0.76), yue/zh/en, **Jyutping phoneme input** (`--phone "ni1 zek3 ..."`), SSML `<phoneme alphabet="jyutping">`, code-mixing. **Weights not clearly published** on HF → currently a research/code reference only; repo says "academic and research purposes only".
- **`hon9kon9ize/JyutVoice`** (HF): CosyVoice2-based, small (13 M acoustic), ONNX CPU, SSML + Jyutping, code-mixing — **weights license = `jyutvoice-research-only`**, commercial use requires contacting the author → **excluded** for Play Store distribution unless a license is obtained.

### 3.11 `jmtl/hk-cantonese-cc0-kitten-tts-2-qat` (niche, license caveat)

- **License:** `stellon-labs-community-license` (free commercial use only for organizations **< US$1 M annual revenue and < US$1 M total funding** — read the license before shipping).
- 1.4 B ternary (1.26 GB), CC0-trained, GGUF; **slow** (27–31 s/line cold CPU, phone 12–16× slower), less natural than Qwen3-TTS per author; recognizer character error fell 0.37→0.06 (and 0.32→0.05) on held-out Cantonese.

### 3.12 Legacy / low-quality (listed for completeness)

| Model | License | Notes |
| :--- | :--- | :--- |
| `PaddleSpeech` Cantonese example (`examples/canton/tts3`, 2023) | Apache-2.0 | Old, low quality, not competitive. |
| `ekho` (hgneng/ekho) | GPL (verify) | Rule-based/diphone; robotic; not suitable for a premium learning app. |
| `hon9kon9ize/bert-vits2-cantonese` | MIT (HF card) | 2024-era; superseded by JyutVoice/Qwen3-TTS; no current benchmark. |
| `facebook/mms-tts-*` | CC-BY-NC-4.0 (MMS) | No `yue` MMS-TTS voice found; non-commercial. |
| `Spark-TTS` / `F5-TTS` / `IndexTTS-2.5` | CC-BY-NC-SA / CC-BY-NC / bilibili license | **Non-commercial** and/or no Cantonese. |

---

## 4. Cantonese benchmark evidence (as reported — not apples-to-apples)

### 4.1 Pica Preview card — HK colloquial + code-switch + tone/polyphone suite

| Metric | Stock `Qwen3-TTS-1.7B-Base` | `CosyVoice2-Yue` | `VoxCPM2-ZS` (2B, current) | **Pica Preview (1.7B)** |
| :--- | ---: | ---: | ---: | ---: |
| `tts-test-v1` (35 colloquial/particle/code-switch/number/name prompts) CER ↓ | 3.28 % (3-ref mean) | 12.13 % | 6.90 % | **1.79 %** (median 0.00 %) |
| `mce-test-100` (100 Cantonese–English code-switch prompts) CER ↓ | n/a | n/a | 7.22 % | **1.75 %** |
| Speaker cosine similarity (tts-test-v1) ↑ | n/a | 0.9747 | 0.9671 | **0.9909** |
| Natural end-of-speech completion ↑ | 100 % | 100 % | 100 % | **100 %** |
| Polyphone 6-tone accuracy (w2v-BERT judge) ↑ | n/a | n/a | 71.49 % | **78.68 %** plain / **96.62 %** with inline Jyutping tags |
| Intelligibility CER on polyphone suite ↓ | n/a | n/a | 11.60 % | **1.85 %** (1.93 % tagged) |
| Monosyllabic tone error ↓ | n/a | n/a | 22.42 % | **4.74 %** |

*Caveats: Pica-reported, self-selected test sets; ASR judge = `koelony/Qwen3-ASR-1.7B-Cantonese-HK`; w2v-BERT tone judge agreed with a human on 91.8 % of 158 clips; VoxCPM2 was run in zero-shot (ZS) mode only.*

### 4.2 WSYue-eval / M5-TTS card (Cantonese, WenetSpeech-Yue hard/easy)

| Model | Easy MER ↓ | Easy SIM ↑ | Hard MER ↓ | Hard SIM ↑ |
| :--- | ---: | ---: | ---: | ---: |
| **M5-TTS (GRPO)** | **8.55** | 0.47 | **8.70** | 0.51 |
| `CosyVoice2-Yue` | 10.33 | **0.62** | 9.49 | **0.67** |
| `Llasa-1B-Yue` | 10.89 | 0.51 | 12.78 | 0.55 |

### 4.3 `VoxCPM2` own MiniMax-MLS test (Cantonese WER ↓)

`MiniMax 34.111` · `ElevenLabs 51.513` · `FishAudio S2 30.670` · **`VoxCPM2 38.584`** — confirms Cantonese is VoxCPM2's weak spot in its own published table.

### 4.4 `canto-tts` gates

CER **11.82 %** · tone accuracy **84.22 %** · code-switch CER **13.87 %** (100-sentence gate, N=5, Qwen3-ASR judge) — roughly C-tier vs Qwen3-TTS fine-tunes.

---

## 5. Excluded — license or no Cantonese support

| Model | Reason |
| :--- | :--- |
| `fishaudio/s2-pro`, `fishaudio/s1-mini` | Fish Audio **research/non-commercial license** (repo already excludes s2-pro); paid Fish Audio API is the approved commercial fallback. (Note: S2 shows WER 30.67 in VoxCPM2's MiniMax Cantonese table, but Fish's own 80+ language list omits `yue` — Cantonese support is third-party-unverified; weights not usable anyway.) |
| `IndexTeam/IndexTTS-2.5` | **bilibili-model-license**; languages `zh, en, ja, es, ar` — no Cantonese. |
| `SWivid/F5-TTS` | CC-BY-NC-4.0; no Cantonese. |
| `SparkAudio/Spark-TTS-0.5B` | CC-BY-NC-SA-4.0; Cantonese only via unofficial fine-tunes. |
| `facebook/mms-tts-*` | CC-BY-NC-4.0; no `yue` voice found. |
| `stepfun-ai/Step-Audio-TTS-3B` | Apache-2.0, but its card only claims zh/en; the WenetSpeech-Yue paper benchmarked it on Cantonese and it scored **MER 27.79 Base / 24.25 Coverage** (poor; not a Cantonese option). |
| `meituan-longcat/LongCat-AudioDiT-*` | MIT but `zh, en` only. |
| `ResembleAI/chatterbox` (+ Single Language Pack) | MIT, 23 languages + 6 packs (zh-cmn, es-mx, pt-br, es-es, pt-pt, hi) — **no Cantonese**. |
| `Supertone/supertonic-3` | OpenRAIL; 32 languages, **no Chinese/Cantonese**. |
| `hexgrad/Kokoro-82M`, `rhasspy/piper-voices`, `myshell-ai/MeloTTS` | No Cantonese voice. |
| `VibeVoice`, `Higgs Audio v2`, `NeuTTS`, `Dia`, `Kyutai TTS`, `Kani-TTS`, `Marvis-TTS` | No Cantonese locale. |
| `hon9kon9ize/JyutVoice` | Weights **research-only** (`jyutvoice-research-only`) — commercial license needed. |
| `ASLP-lab/WenetSpeech-Yue` dataset | **CC-BY-NC-4.0** — fine for evaluation, not for commercial training. |
| `Kitten-TTS-2` base for Cantonese | Community license with **US$1 M revenue/funding threshold** (verify before shipping); slow, less natural than Qwen3-TTS. |

### 5a. Additional Cantonese-capable 2026 releases found in the follow-up sweep

| Model / repo | License | What it is | Verdict for JadePass |
| :--- | :--- | :--- | :--- |
| **`Soul-AILab/SoulX-Podcast-1.7B-dialect`** | Apache-2.0 | 1.7B long-form multi-speaker podcast TTS; Mandarin, English, Sichuanese, Henanese, **Cantonese**; cross-dialect zero-shot cloning + paralinguistic events (laughter/sighs) | Interesting for Line-5 dialogue/story intros; not a short-clip primary; worth a look if multi-speaker dialogues expand. |
| **`bgub/pokka`** | Apache-2.0 | 421M LM TTS, 25 languages incl. `zh` + `yue`; **497 MB Q8**, pure-Rust runtime (Metal/WebGPU/WASM/CPU ~9.7× RT); zero-shot cloning (5–10 s), 40 studio voices. Self-reported Cantonese CER **2.08 %**; MiniMax 50-prompt Mandarin CER **1.09 %** (`Pokka Mini` 0.97 %; Qwen3-TTS 2.32 % on finished clips — note Qwen3-TTS had more unfinished clips). | Compact local/CPU option; quality claims self-reported; good third engine to sanity-check. |
| **`Zyphra/ZONOS3-Small`** | Apache-2.0 | 61B total / 3.9B-active MoE TTS+ASR; 100+ speech languages incl. **Cantonese** | Overkill for batch clip generation (ZONOS3-Mini does **not** list `yue`). |
| **`Suarify/kuih-tts-*-cantonese-*`** | CC-BY-4.0 (metadata; card also mentions Apache-2.0 — verify) | 1 MB / 9 MB ONNX Cantonese-only TTS, 24 kHz CPU; OmniVoice-teacher; voices `yiklung`, `yvonne`, `yeeling` | Novel ultra-tiny option; license ambiguity + unverified quality. |
| **`Edge0/Audio8-TTS-Preview-0.6b`** | Apache-2.0 | 0.6B zero-shot TTS, 11 languages incl. `yue` (23 in Realistic Air) | **Weak on Cantonese** by its own data: 31.35 % error on MiniMax 24-language set (only language >20 %). Not recommended. |
| **`k2-fsa/OmniVoice`** (2026-03) | Code Apache-2.0; **weights CC-BY-NC** (Emilia-derived) | 0.6B Qwen3-0.6B-based, 600+ languages incl. `yue`; zero-shot/cloning/voice design; paper: Cantonese WER 17.709 (Whisper) / 2.273 % (SenseVoice), SIM-o 0.838 | **Excluded** (non-commercial weights); also the teacher for Kuih-TTS; useful as a leaderboard reference only. |
| **`herimor/voxtream3`** | CC-BY-NC-4.0 | ~0.95 GB FP streaming zero-shot TTS, 80 languages incl. `yue` | **Excluded** (NC). |
| **`hgneng/coqui-cantonese-model`** | Coqui Public Model License (NC) | XTTS-v2 fine-tune on MDCC | **Excluded** (NC). |
| **`Bruiseunderskin/cantonese-e12-tts`** | MIT | 299 K-param int8 (359 KB) distilled from Qwen3-TTS synthetic Cantonese; ESP32-S3 target | Experimental embedded curiosity; synthetic-teacher artifacts; not for production clips. |
| **`SuYue iRead Matcha-TTS` Cantonese voices** (`JustDoItXgh/suyue-tts-models`) | **Unclear** (no license file) | 4 HK voices, ~69 MB each Matcha-TTS/sherpa-onnx | Do not use until license is explicit. |
| **`hon9kon9ize/bert-vits2-cantonese`, `Jan`** | MIT | 2024 legacy | Superseded; no current benchmark. |

**Dedicated Cantonese TTS benchmark:** **`ASLP-lab/WSYue-TTS-eval`** (CC-BY-NC-4.0) — zero-shot Cantonese TTS eval, `Base` 1,000 prompt–text pairs from Common Voice + a `Coverage` set (domains, polyphones, tone sandhi, code-switching, proper nouns/numerals). Use it for apples-to-apples model comparison. (Note: `CV3-Eval` has **no** `yue` split — don't cite it as Cantonese eval.)

**Datasets (for reference, not needed for inference):** Common Voice `yue` (CC0 — used by jmtl); `cantonese-dev/cantonese-hk-8545` & `cantonese-v1-5gb` (CC0-1.0, CV27-derived); WenetSpeech-Yue (CC-BY-NC-4.0, 21,800 h); MDCC (research-only); `Scicom-intl/YouTube-Cantonese-Emilia` (5,312 h, **no license asserted** — avoid); `alvanlii/cantonese-youtube-tts` (no license); MagicData Dialect Cantonese TTS Lite (metadata Apache-2.0 vs card CC-BY-NC-ND conflict — treat as NC).

**Cloud / paid reference (not open weights; for fallback only — verify ToS & pricing at use time):**

- **Azure Speech `zh-HK`:** **6 voices** (verified 2026-12-31 on MS Learn): `zh-HK-HiuMaanNeural`, `-WanLungNeural`, `-HiuGaaiNeural` (standard); `zh-HK-Hiumaan:DragonHDOmniV2Neural`, `zh-HK-Wanlung:DragonHDOmniV2Neural` (HD Omni); `zh-HK-PerlaCourante:DragonLatestNeural` (multilingual). Free tier ~0.5 M chars/month; ~US$15/1 M chars — already project-approved Plan B.
- **Google Cloud TTS `yue-HK`:** 34 voices (30 Chirp3-HD + 4 Standard); Standard/WaveNet ~US$4/1 M chars with ~4 M free/month (billing account required); Chirp3-HD ~US$30/1 M with 1 M free.
- **MiniMax Audio:** `language_boost: "Chinese,Yue"`, 2 official Cantonese presets (`Cantonese_GentleLady`, `Cantonese_podacast_host_1`) + inline **Jyutping pronunciation overrides**; ~US$5/mo; 5 free trials.
- **ElevenLabs:** **now lists Cantonese (`yue`)** under its Eleven v3 (70+ languages) and Eleven v4 (90+ languages) families (verified on elevenlabs.io/docs/overview/models 2026-12-31; earlier “no Cantonese” was stale). Paid API only.
- **Fish Audio:** S3 Pro lists Cantonese under “Tier 4: Extended (28 languages)” — short-phrase/general-use tier; self-hosted S2/S1-mini weights remain **research/non-commercial**; paid API is project-approved fallback.
- (Some quota figures are from canto-gen.com's 2026-12-30 comparison; re-verify pricing before relying on exact quotas.)

---

## 6. Why Qwen3-TTS-based Cantonese is the lead candidate

1. **Architecture fit:** `Qwen3-TTS-12Hz` (Apache-2.0) is natively a 3-second-clone, streaming, instruction-controlled TTS; the Cantonese community (Pica, jmtl, cantonese-dev) converged on it within months and publishes **noise-free, code-switch-aware** fine-tunes.
2. **Direct comparison vs current VoxCPM2-ZS** (Pica card): better colloquial CER (1.79 % vs 6.90 %), code-switch CER (1.75 % vs 7.22 %), tone error (4.74 % vs 22.42 %), polyphone tone accuracy (78.68 % plain / 96.62 % with Jyutping tags vs 71.49 %).
3. **Control:** inline Jyutping override solves the exact failure class in `CONTENT_AND_AUDIO_AUDIT_2026-12-31.md` (wrong readings like `hip3→hip6`, `gin4→kin4`, `正 zeng3`, `平 peng4`).
4. **Voice cast:** zero-shot ICL cloning from each self-recorded anchor (5–15 s + transcript) preserves the 7 personas without third-party voices — same consent model as today.
5. **Licensing:** Apache-2.0 across Qwen3-TTS Base, Pica, jmtl, cantonese-dev → Play Store distribution safe; attribution update only.
6. **Budget:** free weights; Colab T4 / local CUDA once; outputs are small Opus clips.

**Trade-offs / risks:**
- Pica is a **Preview** (Dec 2026); no independent third-party evaluation yet — run native-ear QA and keep VoxCPM2 clips as rollback.
- 24 kHz output (vs VoxCPM2 48 kHz) — resample in the existing DSP; verify brightness proxy after resample.
- Chunk limit ≤ 55 CJK chars — JadePass clips are short (< ~4 s), so fine.
- qwen-tts requires CUDA/ROCm; CPU alternative = jmtl GGUF (`ggtts`) or cantonese-dev (`ggk`); both slower and (jmtl) single-speaker.
- Compliance: Qwen3-TTS base trained on 5 M+ h undisclosed data — same class of provenance as VoxCPM2 (2 M+ h); jmtl's adapter is CC0-CV-only, but base is not. Record engine + weights SHA in provenance as done today.

---

## 7. Suggested pilot & adoption plan

### Phase 0 — prep (no code changes)
- Export the `150` zh-HK clip texts + current `.ogg` references; list the **polyphone/re-take clips** from the 2026-12-31 audit (`ep_09`, `ep_23` `"是"字`, `正/平/廟街/一碟/八/食/你`, `yue_rev_*`, `yue_ep*_yue`).
- Prepare each HK anchor's reference clip (5–15 s clean, exact transcript) from the existing anchor WAVs (`A1_male_clear.wav`, `A2_female_news.wav`, `G1_uncle_bo.wav`).

### Phase 1 — Pica pilot (Colab T4 / local RTX)
> **Pilot assets ready (2026-12-31):** `tools/build_audio/pica_pilot/` — `pica_pilot_2026-12-31.json` (29 clips: 22 base + 7 Jyutping tag probes), `pica_cantonese_pilot.ipynb` (Colab T4), `README.md`.
- Install `qwen-tts` in a fresh venv; load `koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview` (bf16); pin SHA-256 from `SHA256SUMS.txt`.
- For each anchor: `create_voice_clone_prompt(ref_audio=anchor.wav, ref_text=anchor_prompt_text, x_vector_only_mode=False)`; generate each clip with `language="auto"`, `non_streaming_mode=True`, `temperature=0.9`, `top_k=50`, `top_p=1.0`, `repetition_penalty=1.05`, `subtalker_*` defaults from card.
- Use inline `<|phon_start|>…<|phon_end|>` Jyutping tags for every polyphone from the audit; A/B tagged vs plain.
- Export 24 kHz WAV → run existing DSP v2 (resample 48 k, onset-safe trim, speaker-level BS.1770 −17 LUFS, −1 dBTP, Opus 48 kbps) → temp folder (do **not** overwrite `assets/audio` yet).

```python
# pip install qwen-tts soundfile   (fresh venv; CUDA/ROCm PyTorch)
import soundfile as sf, torch
from qwen_tts import Qwen3TTSModel

tts = Qwen3TTSModel.from_pretrained(
    "koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview",
    dtype=torch.bfloat16, device_map="cuda:0",
)
prompt = tts.create_voice_clone_prompt(
    ref_audio="A1_male_clear.wav",
    ref_text="唔該，今日天氣好好呀，不如去茶餐廳飲杯凍檸茶，叫返個菠蘿油慢慢傾啦。",
    x_vector_only_mode=False,
)
wavs, sr = tts.generate_voice_clone(
    text="呢間茶餐廳個<|phon_start|>saa<|t1|> de<|t1|><|phon_end|>牛肉麵真係幾好食。",
    language="auto", voice_clone_prompt=prompt, non_streaming_mode=True,
    temperature=0.9, top_k=50, top_p=1.0, repetition_penalty=1.05,
    subtalker_dosample=True, subtalker_temperature=0.38,
    subtalker_top_p=0.8, subtalker_top_k=15,
)
sf.write("out.wav", wavs[0], sr)  # 24 kHz
```

### Phase 2 — cheap parallel baselines (optional, same clips)
- `jmtl/hk-cantonese-cc0-qwen3-tts` 1.7B q8 GGUF on CPU (`ggtts`) — provenance-friendly; expect slower.
- `cantonese-dev/cantonese-1.2-0.6b` via `ggk --serve` — 1 GB, OpenAI endpoint; check voice design/clone.
- `ASLP-lab/M5-TTS` (50 M) `--accent yue` — fastest CPU baseline.
- `ASLP-lab/Cosyvoice2-Yue` — non-Qwen baseline.

### Phase 3 — evaluation (objective + native ear)
- ASR judge: `koelony/Qwen3-ASR-1.7B-Cantonese-HK` (or `hon9kon9ize/Qwen3-ASR-1.7B-Yue`): transcribe each generated clip → CER vs target text; flag tone/polyphone misses.
- Reuse `tools/build_audio/check_audio_pack.py` for duration / active-RMS / brightness / leading-silence / clipping; check for truncation (compare expected syllable count).
- Native-ear blind A/B vs current VoxCPM2 clips (user is native listener, as in §4 QA log).

### Phase 4 — adopt if it wins
- Re-render **only zh-HK clips** (138 unique files → 150 clip IDs) with Pica; keep VoxCPM2 files as `audio_legacy` or git history for rollback.
- Update `tools/build_audio/audio_manifest.json` (add `engine`/`speaker_id` where changed — manifest currently has no engine field, add in provenance), `docs/provenance/audio_build_manifest.json` (new `engine`, `engine_license`, commit/SHA, cloning mode, per-clip `qa_listener`), `SettingsAttributionSheet.kt:307` line (e.g. *"Cantonese clips: Qwen3-TTS / Pica (Apache 2.0); Mandarin/Taiwan clips: VoxCPM2 (Apache 2.0)"*), **`ToneDuelScreen.kt:473`** subtitle (`"${state.totalClipCount} AI-synthesized clips (VoxCPM2)"`), `docs/COMPLIANCE_AND_QA.md` §1 + §4 QA log, `docs/ROADMAP_AND_DECISIONS.md` "Audio Strategy" row, `README.md:14`, `LOCAL_HANDOFF.md:53`, `docs/DESIGN_AND_CONTENT_BACKLOG.md`, `docs/CONTENT_AND_AUDIO_AUDIT_2026-12-31.md` if referenced.
- Rerun `python3 tools/build_audio/check_audio_pack.py --strict`, `python3 tools/content_factory/verify_kotlin_sync.py --strict-assets`, `bash tools/preflight_check.sh`.
- If Pica also improves Mandarin/TW (test `M1_approved`/`T1_xiao_lin` refs on Pica or stock `Qwen3-TTS-1.7B-Base`), consider consolidating; otherwise keep VoxCPM2 for zh-CN/zh-TW.

### Phase 5 — fallback / later
- If Pica preview regresses or stalls: `jmtl` 1.7B (CC0 data, CPU-capable), `cantonese-dev` 1.7B, or `Cosyvoice2-Yue`.
- If a single unified engine is wanted: benchmark `MOSS-TTS-v1.5` (31 langs incl. yue) on a cloud GPU.
- Longer term: LoRA fine-tune `Qwen3-TTS-1.7B-Base` (or `VoxCPM2`) on our 7 anchors' recordings (consented, self-recorded) to lock persona timbre + pronunciation glossary; or use `GPT-SoVITS` per persona.

---

## 7a. Runtime reality check — Colab free T4 vs CPU-only Windows PC (verified 2026-12-31)

**Colab free tier = NVIDIA T4, ~15–16 GB VRAM, ~12.7 GB system RAM.** Caveat: T4 is Turing — **no native bfloat16**; if a card's `bfloat16` sample is slow/unsupported, load in `float16` (most scripts accept `dtype=torch.float16`), and skip `flash-attn` (optional for Qwen3-TTS; Pica card says it runs without SoX/flash-attn).

| Model | Colab free T4 | Local Windows PC, **no GPU** |
| :--- | :--- | :--- |
| **Pica (Qwen3-TTS 1.7B)** | ✅ 4.54 GB weights, CUDA; use fp16 if bf16 is slow | ❌ impractical (full GPU `qwen-tts`; no official CPU build) |
| **Qwen3-TTS 1.7B Base/CustomVoice** | ✅ (~4.5 GB); 0.6B (~1.8 GB) | ❌ impractical |
| **jmtl 1.7B (`hk-cantonese-cc0`)** | ✅ (GGUF CPU works too; or base+LoRA on GPU) | ✅ **best CPU-local Cantonese**: `ggtts-v1.1.7-x86_64-windows-cpu-ggml-af97976.zip` (9.2 MB) + 1.7B q8 GGUF (2.0 GB) + codec (291 MB); ~30 s per short line on 2 cores, 1.4–2.4× slower than real time on i9; single baked voice |
| **cantonese-dev 1.2-0.6b / 1.7b** | ✅ (GGUF q8 0.99 GB / 2.08 GB) | ⚠️ CPU works (`ggk`/`gguf-core`) but **needs C compiler + cmake** (experimental; WSL recommended; no ready Windows binary verified) |
| **Fun-CosyVoice3-0.5B / CosyVoice2-Yue** | ✅ (~6 GB VRAM) | ❌ CPU possible in theory, too slow in practice |
| **MOSS-TTS v1.5** | ❌ 8.49B Delay (does not fit 16 GB T4); ⚠️ Local-Transformer-v1.5 is 4B (48 kHz stereo) — may fit only with quantization/offload (official GGUF exists) | ❌ |
| **pokka (421M, zh+yue)** | ✅ easily | ✅ **`pip install pokka-tts`** — Windows x64 wheels (Python 3.12+), pure-Rust **CPU** backend (`backend="cpu"`), 497 MB Q8, zero-shot cloning; ~9.7× RT on M4 Pro CPU (x86 slower) |
| **canto-tts (MOSS-TTS-Nano 0.1B)** | ✅ | ✅ ONNX CPU, single voice, no Mandarin |
| **VoxCPM2 (current)** | ✅ (current pipeline) | ❌ GPU only in practice |
| **SoulX-Podcast-1.7B-dialect** | ✅ likely (1.7B) | ❌ |
| **Kitten-TTS-2 Cantonese (1.4B ternary)** | ✅ | ⚠️ slow (27–31 s/line CPU) + community license |

Bottom line: **free Colab T4 covers every recommended Cantonese pick except the 8B MOSS-TTS**; **CPU-only Windows local is realistic only for `jmtl` GGUF, `pokka`, `canto-tts` (and `cantonese-dev 0.6B` if you accept WSL/build friction)** — i.e. good enough for a quick native-ear audition offline, not for the full high-quality re-render.

## 8. Sources

- Pica: https://huggingface.co/koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview ; https://github.com/koelony/koel-tts-pica
- jmtl: https://huggingface.co/jmtl/hk-cantonese-cc0-qwen3-tts ; …-GGUF ; …-0.6B ; …-kitten-tts-2-qat ; https://github.com/dandelion-love/qwen3-tts-cantonese-recipe
- cantonese-dev: https://huggingface.co/cantonese-dev ; https://cantonese.dev/llms-full.txt
- MOSS-TTS: https://huggingface.co/OpenMOSS-Team/MOSS-TTS-v1.5 ; …/MOSS-TTS-Local-Transformer-v1.5 ; https://github.com/OpenMOSS/MOSS-TTS (arXiv:2603.18090)
- WSYue-TTS / WenetSpeech-Yue: https://huggingface.co/ASLP-lab/WSYue-TTS ; https://huggingface.co/datasets/ASLP-lab/WenetSpeech-Yue ; https://github.com/ASLP-lab/WenetSpeech-Yue (arXiv:2509.03959)
- M5-TTS: https://github.com/ASLP-lab/M5-TTS ; https://huggingface.co/ASLP-lab/M5-TTS-50M-CustomVoice ; Llasa-1B-Yue: https://huggingface.co/ASLP-lab/Llasa-1B-Yue
- CosyVoice: https://huggingface.co/FunAudioLLM/Fun-CosyVoice3-0.5B-2512 ; https://github.com/QwenAudio/CosyVoice
- Qwen3-TTS: https://huggingface.co/Qwen/Qwen3-TTS-12Hz-1.7B-Base ; https://github.com/QwenLM/Qwen3-TTS (arXiv:2601.15621)
- VoxCPM2: https://huggingface.co/openbmb/VoxCPM2 ; https://github.com/OpenBMB/VoxCPM
- GPT-SoVITS: https://github.com/RVC-Boss/GPT-SoVITS ; https://huggingface.co/lj1995/GPT-SoVITS
- canto-tts: https://github.com/typangaa/canto-tts ; https://huggingface.co/typangaa/canto-tts-nano
- JyutVoice: https://github.com/hon9kon9ize/JyutVoice ; https://huggingface.co/hon9kon9ize/JyutVoice ; https://github.com/indiejoseph/JyutVoice
- ASR judges: https://huggingface.co/koelony/Qwen3-ASR-1.7B-Cantonese-HK ; https://huggingface.co/hon9kon9ize/Qwen3-ASR-1.7B-Yue
- New sweep finds: https://huggingface.co/Soul-AILab/SoulX-Podcast-1.7B-dialect ; https://huggingface.co/bgub/pokka ; https://huggingface.co/Zyphra/ZONOS3-Small ; https://huggingface.co/k2-fsa/OmniVoice ; https://huggingface.co/Edge0/Audio8-TTS-Preview-0.6b ; https://huggingface.co/herimor/voxtream3 ; https://huggingface.co/hgneng/coqui-cantonese-model
- Benchmarks/datasets: https://huggingface.co/datasets/ASLP-lab/WSYue-TTS-eval ; https://huggingface.co/datasets/JacobLinCool/common_voice_25_zh-TW_taiwan_accent
- Cloud primary sources: https://learn.microsoft.com/en-us/azure/ai-services/speech-service/language-support?tabs=tts (6 `zh-HK` voices) ; https://elevenlabs.io/docs/overview/models (Cantonese `yue` listed) ; https://canto-gen.com/blog/best-cantonese-tts (2026-12-30 third-party snapshot)
