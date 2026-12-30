# JadePass (`玉通`) — Content Factory Schema & Single-Compile Wave Checklist

> **Purpose:** Connects all 5 planned city lines (**`Line 1–5`**) to **one reusable VoxCPM2 generation pipeline** and defines the **batch-first build checklist** so each wave compiles **exactly once**.

---

## 1. Master 5-Line Content Total (Complete Planned Universe)

| Line | City Theme | Cast (`Recurring + Guest`) | Episodes | Stories | Share Cards | Review Cards | Audio Clips | Est. Opus Size |
| :-: | :--- | :--- | :-: | :-: | :-: | :-: | :-: | :-: |
| **1** *(Live ✅)* | **Hong Kong** (`香港`) | Wing & A-Mei (`A1`/`A2`, `M1`/`M2`) | 5 (`ep_01–05`) | 3 | 4 | 7 | 32 + 2 fix | `~260 KB` |
| **2** *(Plan ✅)* | **Guangzhou** (`廣州`) | A-Mei + **Uncle Bo `波叔`** (`G1`) | 5 (`ep_06–10`) | 2 | 6 | 8 | `~43` | `~330 KB` |
| **3** *(Plan ✅)* | **Beijing** (`北京`) | A-Mei + **Auntie Zhang `张姨`** (`B1`) | 5 (`ep_11–15`) | 2 | 6 | 8 | `~43` | `~330 KB` |
| **4** *(Plan ✅)* | **Taipei** (`台北`) | A-Mei + **Xiao Lin `小林`** (`T1`) | 5 (`ep_16–20`) | 2 | 6 | 8 | `~43` | `~330 KB` |
| **5** *(Plan ✅)* | **Cross-Border & Slang** | All-star reunion (`A1`/`A2`, `M1`/`M2`) | 5 (`ep_21–25`) | 2 | 6 | 8 | `~42` | `~320 KB` |
| **TOTAL** | **5 Connected Arcs** | **4 core + 3 local guest voices** | **25** | **11** | **28** | **39** | **~205** | **`~1.57 MB`!** |

*(Plus **16 X-Ray Character Lab families** and **24+ unlockable "Did You Know?" curiosity pills** — ALL inside ~**`1.6 MB`** of crisp 48 kHz Opus audio!)*

---

## 2. `LinePack` JSON Schema (`tools/content_factory/packs/<line_id>.json`)

Every audio line lives in one declarative JSON file per city line:

```json
{
  "schema_version": 1,
  "line_id": "line_gz",
  "theme_id": "gz_yum_cha",
  "primary_track": "canto",
  "clips": [
    {
      "clip_id": "ep06_t1_yue",
      "file": "yue_ep06_t1.ogg",
      "lang": "zh-HK",
      "speaker_id": "G1_uncle_bo",
      "display_text": "呢度滿晒喇，唔介意同我哋搭檯呀？",
      "synth_text": "呢度滿晒喇，唔介意同我哋搭檯呀？",
      "normalize": true,
      "cfg_value": 1.6,
      "carrier_target": null,
      "qa_note": "Verify colloquial toi2 changed tone on 搭檯"
    }
  ]
}
```

### Field Guarantees
- **`clip_id`**: Semantic stable ID (never breaks if copy changes slightly).
- **`display_text` vs `synth_text`**: Lets us keep clean UI Hanzi while giving VoxCPM2 comma pauses, `{pinyin}` overrides (`normalize: false`), or Cantonese colloquial carriers without mutating app text!
- **`carrier_target`** *(optional)*: `{ "start_s": null, "end_s": null, "hint": "final word" }` — marks clips that need silence-envelope slicing.
- **`speaker_id`**: Maps to the locked golden anchor table in `tools/content_factory/anchors.json`.

---

## 3. `lexicon_rules.json` (Empirical VoxCPM2 Pronunciation Rules)

### Cantonese (`zh-HK` — Mode 2 Ultimate Cloning ALWAYS)
| Word / Phrase | Target Reading | Rule Applied |
| :--- | :--- | :--- |
| `正` (*awesome!*) | `zeng3` (NOT `zing3`) | Generate inside colloquial phrase (`呢間好正！`) and splice if paired with bare opener |
| `廟街` | `miu6 gaai1` | Place comma pause immediately before `廟街` (`九點，廟街見？`) |
| `平` (*cheap*) | `peng4` (NOT `ping4`) | Keep inside colloquial context (`好平呀` / `平少少`) |
| `一碟` | `jat1 dip2` | Clause-final carrier (`唔該，要多一碟。`) then slice target |
| `八` / `食` / `你` | `baat3` / `sik6` / `nei5` | Pause-isolated carrier (`一二三四五六七，八！`, `好肚餓，我想食。`, `呢個字係，你。`) |
| New anchors | Pure Cantonese | **NO Mandarin-shared openers (`你好`)**, **NO stray space after `)`** |

### Mandarin (`zh-CN` / TW *Guoyu* — Mode 2 Ultimate Cloning)
| Override | Flag | Note |
| :--- | :--- | :--- |
| `{ni2}{hao3}`, `{bu2}{shi4}`, `{yi4}{bei1}` | `normalize: false` | Proven Round 1 & Round 4 sandhi overrides |
| `{bu2}{yao4}`, `{bu2}{jie4}{yi4}` | `normalize: false` | Verify `不 → bú` before 4th tones in Lines 2–4 |
| `{yi2}{tao4}`, `{yi4}{long2}`, `{yi2}{kuai4}` | `normalize: false` | Verify `一` sandhi in Lines 2–3 |
| Taiwan *Guoyu* (`T1_xiao_lin`) | `normalize: true` | Use `T1_xiao_lin.wav` anchor for authentic soft Taiwanese rhythm |

### Pipeline Guardrails (Locked)
- **Pinned engine:** `openbmb/VoxCPM2 @ 7936080b41163874f38610f46f438e2c0757f9fd` (Apache-2.0)
- **Signature inspection:** Always inspect `model._generate` (never wrapper `model.generate`)
- **Params:** `cfg_value=1.6`, `inference_timesteps=20`, `retry_badcase=True`, `48 kHz` native
- **Duration guardrail:** Auto-retry up to `3×` if `dur > max(2.2, cjk * 0.36 + 1.0)`
- **Smart leading trim:** Skip initial `60 ms` pop, scan `>= -35 dB`, keep `40 ms` pre-pad / `80 ms` post-pad, `5 ms` fade-in
- **Speaker-level loudness:** `-18 dBFS RMS` target, `-1 dBTP` hard cap → mono `48 kHz` Opus `48 kbps` VBR
- **Excluded sources:** `words.hk`, `espeak-ng`, `edge-tts`, Seed-TTS free-tier outputs

---

## 4. Batch-First Execution Plan (1 Compile Per Wave!)

### Wave 7b — Multi-Line Architecture + Line 2 (Guangzhou) Code Batch
- [ ] Add `CityLine` model + Line Selector on Home + Passport Stamps grouped by city
- [ ] Add unlockable **"Did You Know?"** curiosity pill on episode/story completion
- [ ] Add global **Auto-play audio** toggle inside `AaSheet` (Quiet-Mode aware)
- [ ] Implement **Line 2 (`ep_06`–`ep_10`)** + **2 stories** + **6 False Friends Share Cards** + **6 X-Ray families** + **8 FSRS-6 Review cards**
- [ ] **Single Compile Gate #1:** `preflight_check.sh` + unit tests + signed APK/AAB → commit & push

### Wave 7c — Content Factory v1 + Line 2 Audio Batch
- [ ] Build `tools/content_factory/` (`anchors.json`, `lexicon_rules.json`, `packs/line_02_gz.json`, `voxcpm2_factory_run.ipynb`)
- [ ] Run **1 Colab T4 batch (~6 min)** for `G1_uncle_bo.wav` + 45 new clips (incl. 2 missing Ep. 03 Bridge clips)
- [ ] Review single HTML A/B QA sheet → splice/trim → swap into `app/src/main/assets/audio/` → update `audio_manifest.json` + `docs/provenance/audio_build_manifest.json`
- [ ] **Single Compile Gate #2:** `preflight_check.sh` + signed APK/AAB → commit & push

### Wave 8 — Lines 3 (Beijing) & 4 (Taipei) Combined Batch
- [ ] Add `ep_11`–`ep_20`, 4 stories, 12 Share Cards, 16 Review cards
- [ ] Run 1 Colab T4 batch (~8 min) for `B1_auntie_zhang` + `T1_xiao_lin` + ~86 clips → QA → bundle
- [ ] **Single Compile Gate #3:** `preflight_check.sh` + signed APK/AAB → commit & push

### Wave 9 — Line 5 (Cross-Border & Slang) + Pocket Cinema "Play All"
- [ ] Add `ep_21`–`ep_25`, 2 finale stories, 6 Share Cards, 4 bonus X-Ray families, 8 Review cards
- [ ] Add sticky **Play All / Auto-advance** podcast bar to `PocketCinemaScreen.kt`
- [ ] Run 1 Colab T4 batch (~6 min) for ~42 clips → QA → bundle
- [ ] **Single Compile Gate #4:** Full QA pass (`360dp`, `1.5x` font scale, Airplane Mode, TalkBack) + signed release → commit & push
