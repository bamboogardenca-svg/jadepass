# JadePass (`玉通`) — Updated Roadmap & Locked Decisions (`1.0.0-rc1`)

> **Status Snapshot:** All initial waves (**Waves 0–6**) are **built, audited, tested, and verified** at `versionName = "1.0.0-rc1"` inside `/home/antigravity/jadepass/`. All remaining work requires local-machine assets (signing keystore, native audio recordings, physical device QA) or belongs to post-1.0 phases.

---

## 1. Completed Wave Status (Waves 0–6 ✅)

| Wave | Scope | Status | Verified Output |
| :--- | :--- | :--- | :--- |
| **Wave 0** | Market research, expert design audit, UI prototype v3, icon v2, Phase 1 scaffold | ✅ Done | Archived in `docs/` (`design_proposal.md`, `expert_review_synthesis.md`, `ui_mock_audit.md`, `jadepass_ui_prototype.html`, `jadepass_icon_v2.jpg`) |
| **Wave 1** | Ep. 01–05 (*Line 1: Cha Chaan Teng*), L0 Sound Lab, real FSRS-6 due-date queue + Undo, `hasOnboarded` routing, Passport Stamps, SAF JSON backup, OSS attribution | ✅ Done | `:core-srs` FSRS v6 scheduler + unit tests; `user_data.db` (`Room 2.7`, `exportSchema = true`); `AudioPlayer.kt` strict locale isolation + `AudioClipCatalog` auto-resolver |
| **Wave 2** | Full offline bilingual dictionary + reproducible Python pipeline + FTS5 search | ✅ Done | `dictionary.db` (**151,023 entries**, **151,023 FTS5 rows**, **126,322 Jyutping / 83.6%**, **0 `words.hk` leaks**, `82.95 MiB` raw / `39.59 MiB` compressed in AAB) + `tools/build_dicts/ATTRIBUTION_AND_SOURCES.md` |
| **Wave 3** | Pocket Cinema graded stories (L1–L3) & X-Ray Character Lab (`形聲字` + Real Etymology vs Memory Hook badges) | ✅ Done | `StoryContent.kt`, `PocketCinemaScreen.kt`, `XRayLabScreen.kt` |
| **Wave 4** | On-device Tone Duel (all 6 HK Cantonese tones `T1–T6` + checked `-t`) & `:core-dsp` MPM pitch engine | ✅ Done | `:core-dsp` unit tests pass; `ToneDuelScreen.kt` with calibration, Quiet Mode bypass, & honest touch-trace UI |
| **Wave 5a** | Local-first motivation & retention: vinyl companions, Stages 1–5 evolution, anti-grind Mastery Score caps, Smartcard skins, skill badges (*incl. Quiet Commuter*), Fluency Radar, Hide Rankings Focus Mode | ✅ Done | `:feature-social` unit tests pass; `CompanionPassScreen.kt` (persisted prefs, theme-aware WCAG contrast) |
| **Wave 6** | R8 full mode, `lintVitalRelease`, Auto Backup allowlist, `WordOfTheDayWidget`, signing config, audio pack contract, preflight check, AAB build | ✅ Done | `app-debug.apk` (`70M`), `app-release.apk` (`49M`), `app-release.aab` (`47.37 MiB`), `tools/preflight_check.sh` exit `0` |

*Full historical wave details & original planning live in `docs/design_proposal.md`.*

---

## 2. Locked Product, Architecture & Release Decisions

| Decision Area | Locked Choice | Rationale / Notes |
| :--- | :--- | :--- |
| **Brand Name** | **JadePass (`玉通`)** | Clean, memorable transit-card metaphor matching the UI. |
| **Language Labels** | **`Cantonese` (`廣東話`)** & **`Mandarin` (`普通话`)** | Updated for broader clarity: regional differences (HK vs Guangzhou, Mainland vs Taiwan) are framed inside theme scenarios instead of locking language labels to one region. |
| **Database Isolation** | Strictly separate `user_data.db` vs read-only `dictionary.db` (zero SQLite `ATTACH`) | Protects Android's 25 MB Auto Backup quota & keeps CC BY-SA 4.0 data cleanly isolated from user progress. |
| **Dictionary Licensing** | `CC-CEDICT` (CC BY-SA 4.0) + `CC-Canto` & `CC-CEDICT Canto Readings` (CC BY-SA 3.0) + editorial overrides (CC BY 4.0). **`words.hk` & `espeak-ng` strictly excluded.** | Automated gate in `tools/preflight_check.sh` enforces `0` `words.hk` leaks. See `tools/build_dicts/ATTRIBUTION_AND_SOURCES.md`. |
| **Dictionary Packaging (v1.0)** | **Keep `dictionary.db` bundled inside base APK/AAB** (`~39.59 MiB` compressed; total AAB `47.37 MiB`) | Guarantees 100% offline day-1 & simple sideloading for v1.0. Revisit on-demand Play Asset Delivery later only if large audio/regional packs are added. |
| **Audio Strategy** | **Zero-edit drop-in Ogg/Opus pack** (`32` clips, `assets/audio/audio_manifest.json`, `246.6 KB`) synthesized with **`openbmb/VoxCPM2`** (Apache-2.0) + strict `zh-HK` ↔ `zh-CN` TTS fallback | Proven across Rounds 1–4; `AudioClipCatalog` auto-detects `.ogg`/`.opus` files with zero cross-locale fallback. Human recordings preserved offline outside Git for A/B reference. |
| **VoxCPM2 Production Recipe** | Pinned `openbmb/VoxCPM2 @ 7936080b41163874f38610f46f438e2c0757f9fd`, **Mode 2 Ultimate Cloning** (`prompt_wav_path` + `prompt_text`), `cfg_value=1.6`, `inference_timesteps=20`, `retry_badcase=True`, smart leading-silence trim (`-35 dB`, skip initial `60 ms` pop, `40 ms` pre-pad), speaker-level gain (`-1 dBTP` cap), mono `48 kHz` Opus `48 kbps` | Anchor prompts must have **no Mandarin-shared opener (`你好`)** and **no space after `)`**. Golden cast: `A1_male_clear` + `A2_female_news` (`zh-HK`), `M1_approved` + `M2_male_clear` (`zh-CN`). Mandatory `normalize=False` on Mandarin `{pinyin}` overrides (`{ni2}{hao3}`, `{bu2}{shi4}`, `{yi4}{bei1}`). Full provenance in `docs/provenance/audio_build_manifest.json`. |
| **Cantonese Homograph & Carrier Rules** | Explicit colloquial cues + pause isolation for Cantonese TTS | `正` (*awesome* = `zeng3`, not literary `zing3`) → colloquial context phrase (e.g., `呢間好正！`) spliced cleanly; `廟街` (`miu6`) → comma pause before `廟街`; `平` (*cheap* = `peng4`, not `ping4`) → `好平呀`; `一碟` (`dip2`), `八` (`baat3`), `食` (`sik6`), `你` (`nei5`) → clause-final / pause-isolated carriers trimmed to target word. |
| **Release Signing Setup** | **Local `keystore.properties` (git-ignored) now**; switch to **`JADEPASS_*` env vars** later for CI/CD | Env vars automatically take precedence in `app/build.gradle.kts`. Always use absolute paths for `storeFile`. Enable Google Play App Signing. |
| **Wave 5 Avatar Style** | **HK/TW Vinyl-Toy Animal Companions** (*Tram Cat `叮叮貓`, Lantern Fox `燈籠狐`, Dim Sum Red Panda `點心熊貓`, Ink Crane `墨鶴`*) | Evolves across Stages 1–5 from real mastery milestones — never infinite-XP grind. |
| **Wave 5 Rankings Rollout** | **Local-first (Wave 5a shipped)** → optional **Wave 5b backend** later | Keeps v1.0 100% offline with zero forced accounts; social sync stays behind `:feature:social`. |

---

## 3. Remaining v1.0 Launch Steps (Local Machine)

1. **Generate & configure upload keystore** (`jadepass-upload.jks` + git-ignored `keystore.properties`) per `LOCAL_HANDOFF.md` & `tools/SIGNING_SETUP.md`.
2. **Record & drop 32 native Opus `.ogg` clips** into `app/src/main/assets/audio/` matching `tools/build_audio/audio_manifest.json`, then verify with `python3 tools/build_audio/check_audio_pack.py`.
3. **Physical device QA** (`zh-HK` & `zh-CN` playback in airplane mode, TalkBack pass, compact phone `360dp` + `fontScale = 1.5x`, API 26–35 edge-to-edge).
4. **CC BY-SA 4.0 public URL**: Add your public repository / source-DB download URL to `SettingsAttributionSheet.kt` once published.
5. **Signed Play Store upload**: Run `bash tools/preflight_check.sh`, then `gradle --no-daemon :app:bundleRelease` and upload to Google Play Internal Testing.

---

## 4. Future Phases Roadmap (Post-1.0)

### Phase A — Wave 5b: Optional Social Sync (Opt-In Only)
- Lightweight backend (e.g., **Cloudflare Workers + D1** or **Firebase Auth + Firestore**) plugged behind `:feature:social` without breaking offline mode.
- **Friend Pods** (5–15 learners via invite code, cheer reactions, zero toxic DMs) & **Weekly Pace-Matched Cohort Boards** (Casual / Steady / Intense; Monday reset; 1-tap *Hide Rankings*).
- Teen privacy / anonymous alias-only design + Data Safety update.

### Phase B — Content & Linguistics Depth
- **Lines 2–5** (*Street Food*, *Texting & Slang*, *Convenience Store*, *Dating & Friends*).
- Expanded **Pocket Cinema** L1–L4 story shelf + optional CC BY 4.0 *Ham Baang Laang* beginner shelf (after verifying audio/art terms).
- **License-gated data additions:** `HSK 3.0` syllabus tagging & `Cifu` (only after confirming exact licenses/edition).
- **Taiwanese Guoyu (`國語`)** audio/vocab regional pack + **subsetted `Noto Sans CJK` (`HK`/`TC`/`SC`)** static fonts for exact regional glyph shapes.
- **Ambient study soundscapes** toggle (*Rainy Cha Chaan Teng*, *Star Ferry Harbour*, *Taipei Rooftop Lo-Fi*).

### Phase C — Advanced On-Device Speech, Packaging & Cross-Platform
- **Optional `sherpa-onnx` SenseVoice pack** (`arm64-v8a`, Play Asset Delivery) for lenient sentence shadowing (after commercial/redistribution license audit + 16 KB ELF CI check).
- **Play Asset Delivery (on-demand)** migration if combined audio + regional dictionary packs outgrow a comfortable base download.
- **Stroke-order animation pack** (`carr-engineering/shenzhen-strokes` audit vs *Make Me a Hanzi* fallback) for interactive X-Ray tracing.
- **Kotlin Multiplatform (iOS)** evaluation reusing `:core-srs`, `:core-dsp`, and domain models.
- **CI/CD pipeline** switching signing to `JADEPASS_*` secrets + automated `preflight_check.sh` on every PR.
