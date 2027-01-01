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
• X-Ray Character Lab (16 Characters): Explore phono-semantic families (形聲字) with clear Real Etymology vs. Memory Hook labels plus an interactive trace pad.
• FSRS-6 Spaced Repetition Review: Smart due-date scheduling with 8/day new-card cap, city filters, Undo with quota restore, romanization fade, and Acoustic Tone Colors (+ 6 contour shapes, including a CVD-Safe palette).
• L0 Sound Lab & Tone Duel: Train checked stops (-t/-k), changed tones (變調), lazy consonants, and all 6 Cantonese tones — with Quiet / Ear-Only Mode for transit.
• Local-First Companion Pass & 28 Bridge Cards: Track mastery with Passport Stamps, skill badges, shareable PNG cards (including the 3-way 土豆 Tri-Bridge card), and Word of the Day widget.
• Privacy-First & Zero Permissions: No accounts, no ads, no analytics, and zero runtime or network permissions. Export or import your progress anytime as JSON.

OPEN DATA & AUDIO ATTRIBUTION
Offline dictionary adapted from CC-CEDICT (CC BY-SA 4.0), CC-Canto & CC-CEDICT Canto Readings (CC BY-SA 3.0), and JadePass editorial overrides (CC BY 4.0). Pronunciation audio (312 offline Opus clip IDs across 286 files) synthesized with koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview (Apache-2.0) for Cantonese takes and openbmb/VoxCPM2 (Apache-2.0) for Mandarin, Taiwanese and retained takes; all 28/28 share-card sides and 78/78 review-card sides are bundled offline (no TTS fallback). words.hk, espeak-ng, and edge-tts are strictly excluded.
```

## 2. Release Notes (`1.0.0-rc6`, Internal Testing)
```text
JadePass 1.0.0-rc6 (versionCode 6):
• Full 3-part content & audio polish: 306/306 offline Opus clip IDs (280 files, ~3.06 MiB) covering all 25 episodes, 11 stories, 39 review cards (77/78 sides), and 25/28 share cards (incl. 6 Tri-Bridge Share Cards)
• Fixed truncated story clip, recast ep_18 to native-style Taiwan voice, re-recorded muffled Mandarin lines (3× clearer), and trimmed dead air / leveled loudness across 105 files
• Tidied scripts, Jyutping, Pinyin sandhi, Taiwan Guoyu readings (微糖 wéitáng), and restored all 24+3 truncated BridgePreview/story readings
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
- **Violence / Sexual / Profanity / Gambling / User-generated social content:** None (no online chat or public feeds in `1.0.0-rc6`)

## 5. Play Console Pre-Upload Checklist
- [x] Signed `.aab` built & verified (`versionCode = 6`, `1.0.0-rc6`, `targetSdk = 36`, `306/306` clipIds / `280` unique `.ogg` files + `dictionary.db`)
- [x] Strict Python gates passing (`0` `words.hk` leaks, `306/306` Opus clips, `0` orphans, `0` SHA-256 mismatches, `verify_kotlin_sync.py --strict-assets` exit `0`)
- [x] Emulator QA verified (`API 37`, `16 KB` page size, Airplane Mode, Share Card PNG Share Sheet, X-Ray 16 chars, 5-city Metro Strip, Review empty-city fix, `土豆` Tri-Bridge)
- [x] **Play App Signing** enabled in Google Play Console (`app.jadepass` Internal Testing active)
- [x] Host `docs/privacy-policy.html` at a public HTTPS URL (`https://bamboogardenca-svg.github.io/jadepass/privacy-policy.html`, verified `HTTP 200`)
- [x] Export refreshed 5-city Play Store visual assets into `docs/play_store/` (`icon_512x512.png`, `feature_graphic_1024x500.png`, 8 screenshots)
- [x] Public repository / `dictionary.db` build-script URL (`https://github.com/bamboogardenca-svg/jadepass`) in `SettingsAttributionSheet.kt` for **CC BY-SA 4.0** compliance
- [x] Play Console AI asset declaration logged in `docs/COMPLIANCE_AND_QA.md` (`Don't label assets`)
- [ ] Complete phone native-ear QA on the `98` newly generated clips + optional `line_01_story_fix.json` (`10` `story_np`/`story_lf` clips + optional male `ep09_t2_cmn`) before Public Production
