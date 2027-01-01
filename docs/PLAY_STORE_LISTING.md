# Google Play Store Listing & Compliance Sheet — JadePass (`玉通`)

## 1. Store Listing Copy

- **App Name (≤ 30 chars):** `JadePass: Canto & Mandarin` *(26 chars)*
- **Short Description (≤ 80 chars):** `Offline Cantonese & Mandarin bridge: 151K dictionary, FSRS-6 & 5 cities.` *(72 chars)*
- **Category:** Education
- **Tags / Keywords:** Cantonese, Mandarin, Jyutping, Pinyin, Hong Kong, Guangzhou, Beijing, Taipei, Chinese dictionary, flashcards, offline
- **Full Description:**

```text
JadePass (玉通) helps you learn real spoken Cantonese and Mandarin across 5 city themes — individually or side by side — completely offline with no account required.

KEY FEATURES
• 5 Connected City Lines (25 Episodes): Explore Hong Kong (Cha Chaan Teng & Temple St.), Guangzhou (Yum Cha & Old Arcades), Beijing (Hutongs & Subway Life), Taipei (Night Market & 7-ELEVEN), and Cross-Border Slang — peek between Cantonese, Mandarin, and Bridge comparisons in one tap.
• 151,023-Entry Offline Dictionary (FTS5): Instant search by Traditional/Simplified Hanzi, toneless Jyutping or Pinyin, and English — zero network needed.
• Pocket Cinema (11 Graded Stories, Easy / Mid / Challenging): Short stories across all 5 lines with tappable words, ruby annotations, Play All queue, and 0.75×/1.0×/1.25× playback.
• X-Ray Character Lab (26 Characters): Explore phono-semantic families (形聲字) with clear Real Etymology vs. Memory Hook labels, readable picker chips (glyph + Jyutping + English), plus an interactive trace pad.
• FSRS-6 Spaced Repetition Review: Smart due-date scheduling with 8/day new-card cap, city filters, Undo with quota restore, romanization fade, and Acoustic Tone Colors (+ 6 contour shapes, including a CVD-Safe palette).
• Sound Lab & Tone Duel: Train checked stops (-t/-k), changed tones (變調), lazy consonants, and all 6 Cantonese tones — with Quiet Mode for transit.
• Local-First Companion Pass & 28 Bridge Cards: Track mastery with Passport Stamps, skill badges, shareable PNG cards (including the 3-way 土豆 Tri-Bridge card), and Word of the Day widget.
• Privacy-First & Zero Permissions: No accounts, no ads, no analytics, and zero runtime or network permissions. Export or import your progress anytime as JSON.

OPEN DATA & AUDIO ATTRIBUTION
Offline dictionary adapted from CC-CEDICT (CC BY-SA 4.0), CC-Canto & CC-CEDICT Canto Readings (CC BY-SA 3.0), and JadePass editorial overrides (CC BY 4.0). Pronunciation audio (312 offline Opus clip IDs across 286 files) synthesized with koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview (Apache-2.0) for Cantonese takes and openbmb/VoxCPM2 (Apache-2.0) for Mandarin, Taiwanese and retained takes; all 28/28 share-card sides and 78/78 review-card sides are bundled offline (no TTS fallback). words.hk, espeak-ng, and edge-tts are strictly excluded.
```

## 2. Release Notes (`1.0.0-rc7`, Internal Testing)
```text
JadePass 1.0.0-rc7 (versionCode 7):
• Complete Cantonese voice pass: 129 Hong Kong Cantonese clips re-voiced with Pica Qwen3-TTS (natural HK colloquial readings, changed tones & code-switch), 12 keeps on VoxCPM2 — 312/312 offline Opus clip IDs across 286 files (~3.36 MiB); every review-card side (78/78) and share-card side (28/28) bundled offline (zero TTS fallback)
• English-learner readability: new "Reading only" mode hides characters and shows large Jyutping/Pinyin; Aa settings available during onboarding; plain-language labels; English glosses + romanized tips in onboarding; bilingual Bridge notes, romanized share-card chips, English-first X-Ray Lab (26 characters) with readable picker, and English-first Did-You-Know notes
• Dictionary: fixed tone-marked / tone-numbered Jyutping & Pinyin search (e.g. "nǐ hǎo", "zau bing", "hai6 me1"), removed misleading Mandarin readings for Cantonese-only entries, de-duplicated results and English-first suggestions
• Interaction polish: Sound Lab pronunciation clips fixed (10 options), chat keeps your reply's romanization/English, Story reader shows Pinyin for Mandarin, Tone Duel target glosses & clearer scoring feedback, Restart confirmation, and Companion Pass weekly activity now persists across sessions

Previous (1.0.0-rc6): 306/306 offline Opus clips (280 files), script/Jyutping/Pinyin polish and content fixes.
```

## 3. Google Play Data Safety Form Answers
Because `AndroidManifest.xml` declares **zero network/runtime permissions** and there are **zero third-party analytics/ad SDKs**:
- **Does your app collect or share any of the required user data types?** → **No**
- **Is all of the user data collected by your app encrypted in transit?** → **Not applicable** (no data collected or transmitted)
- **Do you provide a way for users to request that their data be deleted?** → **Not applicable** (users can clear app data or uninstall anytime)
- **Independent security review / ads?** → **No ads**

## 4. Content Rating & Audience
- **Contains ads:** No
- **Target audience:** **13+** (single locked choice: `13–15`, `16–17`, `18 and over` — NOT child-directed)
- **Violence / Sexual / Profanity / Gambling / User-generated social content:** None (no online chat or public feeds in `1.0.0-rc7`)

## 5. Play Console Pre-Upload Checklist
- [x] Signed `.aab` built & verified for `rc7` (`versionCode = 7`, `1.0.0-rc7`, `targetSdk = 36`, `312/312` clipIds / `286` unique `.ogg` files + `dictionary.db`; `app-release.aab` 53,584,238 B, jarsigner verified 2026-12-31) — **note:** this AAB predates the 11 zh-CN/zh-TW retake files merged 2027-01-01 → rebuild as **rc8** before upload
- [x] Strict Python gates passing (`0` `words.hk` leaks, `312/312` Opus clips, `0` orphans, `0` SHA-256 mismatches, `verify_kotlin_sync.py --strict-assets` exit `0`, lint `0` errors)
- [x] Emulator QA verified (`API 37`, `16 KB` page size, Airplane Mode, Share Card PNG Share Sheet, X-Ray 26 chars, 5-city Metro Strip, Review empty-city fix, `土豆` Tri-Bridge; `rc7` English-learner flows: onboarding `Aa`/Reading-only, `Pass 1/25`, Share Cards chips, dictionary `zau bing` → 走冰, Episode 02 translations/Restart, Sound Lab labels)
- [x] **Play App Signing** enabled in Google Play Console (`app.jadepass` Internal Testing active)
- [x] Host `docs/privacy-policy.html` at a public HTTPS URL (`https://bamboogardenca-svg.github.io/jadepass/privacy-policy.html`, verified `HTTP 200`)
- [x] Export refreshed 5-city Play Store visual assets into `docs/play_store/` (`icon_512x512.png`, `feature_graphic_1024x500.png`, 8 screenshots)
- [x] Public repository / `dictionary.db` build-script URL (`https://github.com/bamboogardenca-svg/jadepass`) in `SettingsAttributionSheet.kt` for **CC BY-SA 4.0** compliance
- [x] Play Console AI asset declaration logged in `docs/COMPLIANCE_AND_QA.md` (`Don't label assets`)
- [x] Native-ear QA complete: all **286** bundled files accepted — zh-HK 141/141 (Pica review + `rev_wan_yue` keep Pica); zh-CN/zh-TW 145/145 (134 Good + 11 VoxCPM2 retakes adopted 2027-01-01; `ep24_t1` = candidate C trimmed to matching second half). Records: `docs/ZH_NATIVE_EAR_REVIEW_2026-12-31.md`, `docs/COMPLIANCE_AND_QA.md` §4
