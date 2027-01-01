# JadePass (`玉通`) — Updated Roadmap & Locked Decisions (`1.0.0-rc7`)

> **Status Snapshot:** Waves **0–9** plus the **`rc5`–`rc7` quality, content & English-learner hardening** are **built, audited, tested, and verified** at `versionName = "1.0.0-rc7"` (`versionCode = 7`, `compileSdk/targetSdk = 36`). All 5 city lines (25 episodes), **`312/312`** bundled Opus clip IDs (`286` unique `.ogg` files, `3.36 MiB`; zh-HK re-voiced with Pica 129 files + 12 retained VoxCPM2, zh-CN/zh-TW VoxCPM2), `151,023`-entry offline dictionary, `26` X-Ray characters, `39` review cards (`78/78` sides), **`28/28` share cards fully offline** (`6` Tri-Bridge; zero TTS fallback), and `11` Pocket Cinema stories (`Easy` / `Mid` / `Challenging`) are live.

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
| **Wave 6** | R8 full mode, `lintVitalRelease`, Auto Backup allowlist, `WordOfTheDayWidget`, signing config, audio pack contract, preflight check, AAB build | ✅ Done | Signed `.aab` pipeline, `tools/preflight_check.sh` exit `0` |
| **Waves 7b–9** | 5-city multi-line refactor (`HK`, `GZ`, `BJ`, `TW`, `Slang`), `ContentRegistry`, 3-tier `AudioClipCatalog`, Gate 0 anchor QA, 98 new VoxCPM2 clips (`130` total), API 36 target, Play Store setup | ✅ Done | `130/130` `.ogg` clips (`1.76 MiB`), `25` episodes, `11` stories, `28` share cards, `16` X-Ray chars, `46` review cards |
| **1.0.0-rc3** | Deep-dive review fixes: `ShareCardExporter` `FLAG_ACTIVITY_NEW_TASK`, `undoLastGrade()` quota restore, X-Ray 6→16 wiring, honest Companion metrics + next-stage hint, `Easy/Mid/Challenging` labels, doc/hash sync, refreshed screenshots | ✅ Done | `versionCode = 3`, `compileSdk/targetSdk = 36` |
| **1.0.0-rc4** | Full offline audio milestone: merged `169` new VoxCPM2 Opus clips (`line_01_story_fix` + all Lines 2–5 stories, review cards, share cards) → `288/288` offline | ✅ Done | `versionCode = 4`, `268` unique `.ogg` files (`3.18 MiB`) |
| **1.0.0-rc5** | 3-part deep-dive polish: fixed scripts/Jyutping/Pinyin/sandhi, 5 Line 4 Tri-Bridge cards, truncated `story_lf_2`, `ep_18` TW recast, muffled CN re-takes, Line 1's 7 review cards, local trim/level across 105 files | ✅ Done | `versionCode = 5`, `307/307` clipIds (`281` `.ogg` files, `3.07 MiB`) |
| **1.0.0-rc6** | Hardening & truthfulness: wired Line-1 review `clipId`s, removed dead `ep03_t2_cmn`, enforced `--strict-assets` in `preflight_check.sh` & CI, Undo double-tap guard, track-aware Tone Duel radar denominator, themed `Snackbar`, honest docs & `COMPLIANCE_AND_QA.md` | ✅ Released | `versionCode = 6`, **`306/306`** clipIds (`280` `.ogg` files, `3.06 MiB`) |
| **1.0.0-rc7** | Cantonese voice pass with Pica (129 zh-HK files; 12 retained VoxCPM2; normalised G1 anchor) → `312/312` clipIds / `286` `.ogg` / `28/28` share cards offline; persistent CompanionPass metrics; English-learner readability U1–U4 (Reading-only mode, `Aa` in onboarding, plain labels, bilingual bridges/share chips/X-Ray/DYK, dictionary romanization search fix, Sound Lab TTS fix, chat/story/Tone Duel polish); 26 X-Ray characters | ✅ Ready | `versionCode = 7`, **`312/312`** clipIds (`286` `.ogg` files, `3.36 MiB`), 26 X-Ray characters |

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
| **Audio Strategy** | **Zero-edit drop-in Ogg/Opus pack** (`312/312` clip IDs / `286` unique `.ogg` files, `assets/audio/audio_manifest.json`, `3.36 MiB`) — zh-HK: **`koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview`** (Apache-2.0, 129 files) + 12 retained VoxCPM2; zh-CN/zh-TW: **`openbmb/VoxCPM2`** (Apache-2.0) | `AudioClipCatalog` resolves `clipId → speaker → text` (`cmn-tw` → `cmn` fallback only where no TW clip exists). `verify_kotlin_sync.py --strict-assets` enforced in preflight & CI (`39` review cards `78/78` sides; **`28/28` share cards fully offline**, zero TTS fallback). Pica pipeline: 24 kHz float32 → 48 kHz, −48 dB trim + 25 ms collar, 8 ms fade-in, 140 ms pad, speaker-level BS.1770 −17 LUFS, −1 dBTP cap, Opus 48 kbps VBR; native-ear reviewed by owner 2026-12-31 (full 141-clip sheet + retake picker). See `docs/PICA_FULL_AUDIT_2026-12-31.md`. |
| **VoxCPM2 Production Recipe** | Pinned `openbmb/VoxCPM2 @ 7936080b41163874f38610f46f438e2c0757f9fd`, **Mode 2 Ultimate Cloning** (`prompt_wav_path` + `prompt_text`), `cfg_value=1.6`, `inference_timesteps=20`, `retry_badcase=True`, smart leading-silence trim (`-35 dB`, skip initial `60 ms` pop, `40 ms` pre-pad), speaker-level gain (`-1 dBTP` cap), mono `48 kHz` Opus `48 kbps` | Anchor prompts must have **no Mandarin-shared opener (`你好`)** and **no space after `)`**. Golden cast: `A1_male_clear` + `A2_female_news` (`zh-HK`), `M1_approved` + `M2_male_clear` (`zh-CN`). Mandatory `normalize=False` on Mandarin `{pinyin}` overrides (`{ni2}{hao3}`, `{bu2}{shi4}`, `{yi4}{bei1}`). Full provenance in `docs/provenance/audio_build_manifest.json`. |
| **Cantonese Homograph & Carrier Rules** | Explicit colloquial cues + pause isolation for Cantonese TTS | `正` (*awesome* = `zeng3`, not literary `zing3`) → colloquial context phrase (e.g., `呢間好正！`) spliced cleanly; `廟街` (`miu6`) → comma pause before `廟街`; `平` (*cheap* = `peng4`, not `ping4`) → `好平呀`; `一碟` (`dip2`), `八` (`baat3`), `食` (`sik6`), `你` (`nei5`) → clause-final / pause-isolated carriers trimmed to target word. |
| **Release Signing Setup** | **Local `keystore.properties` (git-ignored) now**; switch to **`JADEPASS_*` env vars** later for CI/CD | Env vars automatically take precedence in `app/build.gradle.kts`. Always use absolute paths for `storeFile`. Enable Google Play App Signing. |
| **Wave 5 Avatar Style** | **HK/TW Vinyl-Toy Animal Companions** (*Tram Cat `叮叮貓`, Lantern Fox `燈籠狐`, Dim Sum Red Panda `點心熊貓`, Ink Crane `墨鶴`*) | Evolves across Stages 1–5 from real mastery milestones — never infinite-XP grind. |
| **Wave 5 Rankings Rollout** | **Local-first (Wave 5a shipped)** → optional **Wave 5b backend** later | Keeps v1.0 100% offline with zero forced accounts; social sync stays behind `:feature:social`. |

---

## 3. Remaining Before Public Production

1. **Upload `1.0.0-rc8` (`versionCode = 8`)** once rebuilt from the 2027-01-01 audio (the signed rc7 AAB, 53,584,238 B / 2026-12-31, predates the 11 retake merges) to Google Play Internal Testing & Closed Testing (`12+` testers / 14 days for personal accounts).
2. **Rebuild for rc8+ packaging (post-rc7 audio fixes):** 11 zh-CN/zh-TW retake files merged 2027-01-01 (native-ear QA complete: 286/286 files — zh-HK 141/141, zh-CN/TW 145/145); `app-release.aab` at rc7 is stale → bump `versionCode` (rc8), rebuild + sign AAB, re-run gates, and include the About block (item 5). See `docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md`.
3. **Physical device QA** (`zh-HK`, `zh-TW`, `zh-CN` in airplane mode, TalkBack pass, compact phone `360dp` + `fontScale = 1.5x`, API 26–36 edge-to-edge).
4. **Rotate keystore password** to a strong password manager entry before long-term maintenance (Play App Signing enabled).
5. **Next packaging (rc8+) — in-app About block:** in `SettingsAttributionSheet.kt` (Pass sheet, currently "Passport, Backup & Credits") show the app version/build (`1.0.0-rcX`, versionCode), add an explicit "About JadePass" label, make the repo + privacy-policy URLs tappable, and include a concise changelog/credits line.

---

## 4. Future Phases Roadmap (Post-1.0)

### Phase A — Wave 5b: Optional Social Sync (Opt-In Only)
- Lightweight backend (e.g., **Cloudflare Workers + D1** or **Firebase Auth + Firestore**) plugged behind `:feature:social` without breaking offline mode.
- **Friend Pods** (5–15 learners via invite code, cheer reactions, zero toxic DMs) & **Weekly Pace-Matched Cohort Boards** (Casual / Steady / Intense; Monday reset; 1-tap *Hide Rankings*).
- Teen privacy / anonymous alias-only design + Data Safety update.

### Phase B — Content & Linguistics Depth
- **2-Tier Hybrid X-Ray (`char_xray.db`)** with next 10 hero families (see `docs/DESIGN_AND_CONTENT_BACKLOG.md` Section 8).
- Expanded **Pocket Cinema** stories + optional CC BY 4.0 *Ham Baang Laang* beginner shelf (after verifying audio/art terms).
- **License-gated data additions:** `HSK 3.0` syllabus tagging & `Cifu` (only after confirming exact licenses/edition).
- **Subsetted `Noto Sans CJK` (`HK`/`TC`/`SC`)** static fonts for exact regional glyph shapes.
- **Ambient study soundscapes** toggle (*Rainy Cha Chaan Teng*, *Star Ferry Harbour*, *Taipei Rooftop Lo-Fi*).

### Phase C — Advanced On-Device Speech, Packaging & Cross-Platform
- **Optional `sherpa-onnx` SenseVoice pack** (`arm64-v8a`, Play Asset Delivery) for lenient sentence shadowing (after commercial/redistribution license audit + 16 KB ELF CI check).
- **Play Asset Delivery (on-demand)** migration if combined audio + regional dictionary packs outgrow a comfortable base download.
- **Stroke-order animation pack** (`carr-engineering/shenzhen-strokes` audit vs *Make Me a Hanzi* fallback) for interactive X-Ray tracing.
- **Kotlin Multiplatform (iOS)** evaluation reusing `:core-srs`, `:core-dsp`, and domain models.
- **CI/CD pipeline** switching signing to `JADEPASS_*` secrets + automated `preflight_check.sh` on every PR.
