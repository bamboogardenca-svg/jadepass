# JadePass (`玉通`) — Device QA, 2027-01-01 (rc9)


> **rc11 note (2027-01-01, final build):** the rc11 release (`1.0.0-rc11`, `versionCode 11`; final QA APK `54,899,145` B SHA-256 `5229cb19…e01c`, AAB `53,678,587` B SHA-256 `ced03963…c052`) emulator QA on API 30 AVD `ubvodx86` (`emulator-5556`) is recorded in **`docs/qa/rc11/EMULATOR_QA_2027-01-01.md`** with evidence under `docs/qa/rc11/evidence/`. Final outcomes: **PASS** — P1-1 (Home XL CTA `[50,480][850,1265]` fully inside ScrollView `[0,60][900,1277]`), P1-2, P1-3, P1-4, P1-5, P1-6, XL-TD (T3 tap evidenced), XL-XR, C1.1 four-combination early-frame cold starts, C1.2 bounds/strips incl. 360dp/1.0 sweep, C2.1 cold start/About/audio smoke; C1.3 code/static PASS (runtime widget/backup UI not exercised); C2.3 verified/no-op; C4.1 cleanup done; connected instrumentation 13/13 PASS on API 30. **Physical-device QA, TalkBack, Bluetooth audio, API 26–36 physical matrix and TTS fallback remain PENDING** (unchanged from below). rc11 is committed as `8a9dfe6` (GitHub Actions CI success), uploaded to Play Closed Testing and submitted for review 2027-01-01 (`Changes in review`), and uploaded to Internal app sharing 2027-01-01 11:57 PM (expires 2027-03-02 11:57 PM; share link not stored in repo); rc10 remains the live Closed Testing release until rc11 review completes (`docs/qa/rc11/RELEASE.md` §7).

> **Build note (rc10, 2027-01-01):** QA/evidence in this report was executed on the rc9 build (APK SHA-256 `4dd84eb9…8525`; AAB `e0e90564…07cd`), then rc9 was rebuilt after A3.3a About-copy wording update (APK `45c24e02…b83a`; AAB `03383bf4…3a0d`). **rc10 (`versionCode = 10`, `1.0.0-rc10`) was the Play upload candidate at the time of this note and is now the last Play-published Closed Testing release; rc11 (`versionCode = 11`, `1.0.0-rc11`) is committed as `8a9dfe6` and submitted for Closed Testing review 2027-01-01 (Internal app sharing uploaded 2027-01-01 11:57 PM; expires 2027-03-02 11:57 PM; share link not stored)** (see rc11 note above and `docs/qa/rc11/RELEASE.md`). rc10 has identical runtime/audio/content to final rc9 except versionCode/versionName (and the About version line); rebuilt/verified 2027-01-01 (`docs/qa/rc10/RELEASE.md`). QA results below apply to the identical runtime; **on 2027-01-01 `capture_08_bridge_cards.png` was recaptured on the rc10 release APK (SHA-256 `4c7937b6…1464`) to reflect the rc10 Share card footer layout.** **rc10 follow-up emulator QA (2027-01-01):** the previously PENDING emulator rows below were closed on API 30 AVD `ubvodx86` (`emulator-5556`) with the rc10 release APK — see `docs/qa/rc10/EMULATOR_QA_2027-01-01.md` and evidence `docs/qa/rc10/evidence/90_*`–`102b_*`; physical/TalkBack/Bluetooth/API-matrix remain pending.

> **Scope:** B3.1 emulator subset, A2.8 regression, B4.1 store screenshots for `1.0.0-rc9` (versionCode `9`).
> **Overall:** **P0 = 0.** All emulator checks listed below were executed on `emulator-5554` during this pass and are backed by `uiautomator` dumps / screenshots under `docs/qa/rc9/evidence/`. Physical-device, TalkBack, Bluetooth and API-range checks were **not run** and are marked **PENDING** below. Several 360dp / 1.5× / Extra-large layout polish items are recorded as **P1/P2 notes** (none blocked navigation or data).
> **Not claimed:** no physical-device testing, no TalkBack pass, no BT audio test, no API 26–36 matrix run.

---

## 1. Device, build & install

| Field | Value | Source / command |
| :--- | :--- | :--- |
| Emulator | `emulator-5554` — `sdk_gphone16k_x86_64` / `emu64xa16k` (`Pixel_8_Virtual`, task-provided AVD name) | `adb devices -l` |
| Android / API | Android 17 / **API 37** | `adb -s emulator-5554 shell getprop ro.build.version.sdk` → `37`; `...release` → `17` |
| Physical display | 1080×2400 @ 420 dpi (restored after QA) | `adb shell wm size` / `wm density` |
| APK tested | `app/build/outputs/apk/release/app-release.apk` — `54,881,401` B | `ls -la` / `output-metadata.json` |
| APK SHA-256 | `4dd84eb91a1ecf31f2d81e0146fbb8a550d8b64760c746b71c4ff9c6aaa98525` | `C:/Python314/python.exe -I -X utf8 -c "import hashlib; ..."` (hashlib over the APK bytes) |
| Package version | `versionName=1.0.0-rc9`, `versionCode=9`, `minSdk=26`, `targetSdk=36` | `adb shell dumpsys package app.jadepass` |
| Install | `adb -s emulator-5554 uninstall app.jadepass` → `Failure [DELETE_FAILED_INTERNAL_ERROR]` (no prior package); `adb -s emulator-5554 install -r app/build/outputs/apk/release/app-release.apk` → `Performing Streamed Install` / `Success`. `firstInstallTime == lastUpdateTime == 2027-01-01 11:03:03` (clean install) | install output + `dumpsys package` |
| Test config — 360dp pass | `wm size 1080x1920`, `wm density 480` (360dp width), `settings put system font_scale 1.5` | `wm size` → `Override size: 1080x1920`, `Override density: 480` |
| Test config — store captures | `wm size 1080x1920`, `wm density reset` → physical `420` (411dp width), `font_scale 1.0`; `pm clear app.jadepass` + onboarding via **Skip to Home** (clean state); Night Market (Dark) default, Paper Tea (Light) switched for captures 03/04; locale en-US (emulator default); screen kept awake with `svc power stayon true` (restored to `false`) | evidence `53_home_clean_density420.png` … `74_*` |
| Emulator restore | `wm size reset` → `Physical size: 1080x2400`; `wm density reset` → `Physical density: 420`; `font_scale 1.0`; `airplane_mode_on=0`; `svc power stayon false` | post-run `adb` output (see §6) |

**State-prep notes:** Airplane mode was enabled (`cmd connectivity airplane-mode enable`, `settings get global airplane_mode_on` → `1`) for Sound Lab / Review / Share audio checks, and disabled afterwards. The emulator screen slept once during QA (wake-up required `KEYCODE_WAKEUP` + swipe); `svc power stayon true` was set from that point on. `pm clear` was used before store captures; this reset onboarding/progress, so store captures show a fresh profile (Pass `1/25`, stop 01 done/replay, `2 due` reviews).

---

## 2. Case results (emulator subset B3.1 + A2.8 regression)

Status values: **PASS** = executed and observed as described; **FAIL** = executed and did not meet expectation; **PENDING** = not run / not reachable in this pass. Evidence paths are relative to `docs/qa/rc9/evidence/` unless absolute.

| ID | Task | Check / procedure | Observed evidence | Status |
| :--- | :--- | :--- | :--- | :--- |
| B3.1-01 | B3.1 | Clean install rc9 release APK; confirm `versionName 1.0.0-rc9` / `versionCode 9` | `dumpsys package app.jadepass` → `versionName=1.0.0-rc9`, `versionCode=9`; §1 SHA-256 | **PASS** |
| B3.1-02 | B3.1 | 360dp + fontScale 1.5 onboarding layout: Aa button present (≥48dp), tracks reachable, no crash | `10_onboard_360dp_fs15.png/.txt`: `View | Reading display settings [860,154][1008,298]` (148×144 px ≈ 49×48 dp), `Aa` label; `11_onboard_scrolled_360dp_fs15.png/.txt`: Mandarin & Both (Bridge) visible after scroll; `12_aa_sheet_360dp_fs15.png` opens sheet from onboarding | **PASS** (layout notes P1-5/6) |
| B3.1-03 | B3.1 | Aa → `Reading only` (hides Hanzi, shows romanization only) | `13_aa_reading_only_360dp_fs15.png/.txt`: preview `gam1 maan5 dak1 haan4` (Chinese chars absent); `Reading only` selected. Note: preview ellipsizes 4th syllable `gam1 maan5 dak1 haa…` at 360dp/1.5 (P1-4) | **PASS** |
| B3.1-04 | B3.1 / A2.8 | Aa → `No reading` shows warning dialog; Cancel keeps previous mode; `Hide readings` applies | `14_aa_hidden_warning_360dp_fs15.png/.txt`: `Hide readings?` / `Hides reading — you can switch back in Aa anytime` / `Cancel` / `Hide readings`; `15_aa_hidden_cancel_360dp_fs15.txt`: still Reading only (`gam1 maan5 dak1 haan4`); `16_aa_hidden_confirmed_360dp_fs15.png/.txt`: preview shows `今晚得閒` only, `No reading` selected | **PASS** |
| B3.1-05 | B3.1 | Aa → `Reading & translation size` → `Extra large` | `17_aa_size_section_360dp_fs15.txt`: Standard / Large / Extra large; `18_aa_extra_large_360dp_fs15.png`: Extra large selected; `18b_aa_extra_large_preview_360dp_fs15.png`: larger translation preview | **PASS** |
| B3.1-06 | B3.1 | Onboarding track → order screen at 360dp/1.5/XL: order card, waiter reply, Bridge Morph expand, Continue to Home | `19_onboard_order_360dp_fs15_xl.png`; `20_onboard_ordered_360dp_fs15_xl.txt` (`Ordered ✓ · Tap to replay`, `Continue to Home →`); `22_onboard_waiter_bridge_360dp_fs15_xl.png` (waiter `好，凍檸茶一杯！` + `Hou2, dung3 ling4 caa4 jat1 bui1! …`); `23`/`24_onboard_bridge_morph_bottom_360dp_fs15_xl.*`: both Cantonese & Mandarin lines wrap fully; `25_home_360dp_fs15_xl.png`: Home loaded | **PASS** (layout notes P1-1/5) |
| B3.1-07 | B3.1 / A2.8 | Search pinyin guard: Cantonese-only row must not show unflagged Mandarin pinyin; rows with real Mandarin equivalents keep pinyin | `29_search_dung_ling_360dp_fs15_xl.png/.txt`: query `dung3 ling4 caa4` → `凍檸茶 | Cantonese | dung3 ling4 caa4 | iced lemon tea` (no `dòng níng chá`). `30_search_m4goi1_360dp_fs15_xl.png/.txt`: `m4 goi1` → `唔該 | Cantonese | m4 goi1 · máfan nǐ | …` with real equivalents; save target `[876,1122][1020,1266]` = 144×144 px (48dp). `48_cold_search_thankyou_360dp_fs15_xl.txt`: `thank you` → `多謝 | do1 ze6 · xièxie`; `謝謝 | ze6 ze6 · xiè xie` (Shared) | **PASS** |
| B3.1-08 | B3.1 / A2.8 | Sound Lab options carry real Hanzi + reading + tone label + concise gloss | `31_soundlab_360dp_fs15_xl.png/.txt`; `32_soundlab_options_360dp_fs15_xl.png/.txt`; `34_soundlab_drills_2to4.txt`; `35_soundlab_current_top.txt`; `36_soundlab_drill4_360dp_fs15_xl.png/.txt`. Observed Cantonese drills: 1/4 八 `baat3` Mid checked (-t) eight / 霸 `baa3` Mid level (open) dominate; 2/4 食 `sik6` Low checked (-k) to eat / 事 `si6` Low level (open) matter/thing; 3/4 `Changed Tone · 變調 (bin3 diu3)` 一碟 `jat1 dip6*2` High rising shift / 碟 `dip6 (citation)`; 4/4 `HK Lazy Sounds · 懶音 (laan5 jam1)` 你 `lei5` n→l merger / 呢 High level·wrong tone. (Mandarin-track option set not exercised — PENDING under A2.8-11.) | **PASS** (Cantonese set) |
| B3.1-09 | B3.1 / A2.8 | Sound Lab playback in airplane mode; sampled clips must not fall back to TTS | Airplane `airplane_mode_on=1`. Tapped `Tap = hear` and options: logcat shows `app.jadepass` (pid 8552) creating `c2.android.opus.decoder`, `media type: audio/opus`, `Configuring decoder: 48000 Hz, 1 channels`, `requestAudioFocus() … callingPack=app.jadepass`; `dumpsys audio` during playback: `AudioPlaybackConfiguration piid:1463 … type:android.media.AudioTrack u/pid:10237/8552 state:started … usage=USAGE_MEDIA content=CONTENT_TYPE_SPEECH … sampleRate=48000` (mono). Logcat filter for `texttospeech` / `tts` / `speak` returned **no TTS speak entries** (only the local Opus decode path). Answer → `Next drill →` → … → `Finish Sound Lab →` → `Ear check complete` `3/4` (`33`, `37`, `38_soundlab_complete_360dp_fs15_xl.png/.txt`) | **PASS** |
| B3.1-10 | B3.1 / A2.8 | Review audio playback in airplane mode; reveal + grading UI | `39_review_360dp_fs15_xl.png/.txt`: `Cantonese Deck`, card `唔該` (`m4 goi1`), `Audio`; tapping Audio → logcat `requestAudioFocus … app.jadepass` + `c2.android.opus.decoder` / `audio/opus` (11:26:40), no TTS. `40_review_revealed_360dp_fs15_xl.png/.txt`: after reveal, `Again 10m / Hard 12m / Good 2d / Easy 8d`; `41_review_revealed_scrolled_360dp_fs15_xl.png/.txt`: answer `Excuse me / Thanks for a service (HK); Trouble you / Excuse me (CN)` reachable by scrolling (P1-2) | **PASS** |
| B3.1-11 | B3.1 | Share tab audio playback in airplane mode | `42_share_360dp_fs15_xl.png/.txt`; tapping Cantonese card phrase (11:29:43) → logcat `requestAudioFocus … app.jadepass` + `audio/opus` decoder created, no TTS | **PASS** |
| B3.1-12 | B3.1 / A2.8 | Share PNG export opens system share sheet with rendered card | `43_share_scrolled_360dp_fs15_xl.txt`; tapping `Share Card (PNG)` → `mCurrentFocus=com.android.intentresolver/…ChooserActivityLauncher`; `44_share_png_sheet_360dp_fs15_xl.png/.txt`: `Sharing image`, thumbnail preview shows full card (`JadePass · 玉通`, `LINE 01 · MK`, `佢食緊嘢 keoi5 · sik6 · gan2 · je5`, `他在吃東西 tā · zài · chī · dōngxi`, shift chips, `Meaning: “He / she is eating.”`), targets Quick Share/Drive/Google/Print/Maps. Exported at device fontScale 1.5 + Reading Extra large; PNG rendered at locked 1.0 scale | **PASS** |
| B3.1-13 | B3.1 / A2.8 | About JadePass block: rc9 version, audio counts, attribution, links | `46_pass_about_360dp_fs15_xl.png/.txt`, `46b_pass_about_links_360dp_fs15_xl.txt`, `46c_pass_about_links_360dp_fs15_xl.png/.txt`: `Version 1.0.0-rc9 (10)`; `Audio Pack · 286 audio files · 312 clip IDs`; Pica/VoxCPM2 attribution; `What's new … (captured before A3.3a wording update; final copy drops the pending-retake phrase), Reading & translation size options (Standard / Large / Extra large)…`; `Project source code` + plain-text `https://github.com/bamboogardenca-svg/jadepass` (row + content-desc `Project source code on GitHub, opens in browser: …`); `Privacy policy` + plain-text `https://bamboogardenca-svg.github.io/jadepass/privacy-policy.html`; link rows are 48dp+ (GitHub row 318 px ≈ 106 dp, Privacy row 390 px ≈ 130 dp). URL launch in a browser was not opened (link targets/rows only) | **PASS** |
| B3.1-14 | B3.1 | Cold-start app in airplane mode and run offline dictionary search | `47_cold_start_360dp_fs15_xl.txt`: `am force-stop` then `am start -W` → `LaunchState: COLD`, `TotalTime: 3471`, Home loaded directly (onboarding skipped for returning user), `FATAL EXCEPTION` lines: 0; `48_cold_search_thankyou_360dp_fs15_xl.png/.txt`: `thank you` → `多謝`, `唔該`, `謝謝` … while `airplane_mode_on=1` | **PASS** |
| A2.8-01 | A2.8 | Hidden-reading confirmation dialog (copy, cancel, confirm) | Same as B3.1-04 (`14`–`16`) | **PASS** |
| A2.8-02 | A2.8 | Onboarding `Aa` button opens global Aa sheet | Same as B3.1-02 (`12`) | **PASS** |
| A2.8-03 | A2.8 | Dictionary display readings policy (Jyutping always; Pinyin only Pan-Chinese/real equivalent; no decorative speaker on rows) | Same as B3.1-07 (`29`, `30`, `48`); result rows show bookmark icon only (no speaker icon) in `29`/`30`/`48` dumps | **PASS** |
| A2.8-04 | A2.8 | Sound Lab 16-option schema (Hanzi + reading + toneTag + gloss) | Cantonese 4 drills / 8 options verified (`31`–`38`); Mandarin-track 4 drills / 8 options **not opened** in this pass | **PASS** (Cantonese) / **PENDING** (Mandarin set, not run) |
| A2.8-05 | A2.8 | Romanized X-Ray component roles/terms and share labels | `56_xray_screen_fs10.png/.txt`, `58*`: `Phono-Semantic · 形聲字 (jing4 sing1 zi6)`, `Meaning: water (氵 = water radical)`, `Sound: hú / wu4`, `Sound family: 湖 lake (hú/wu4) · 糊 paste (hú/hù · wu4/wu2) · …`. `71`/`72`: `Cantonese`, `Mandarin (Mainland)`, `Taiwan Mandarin` labels; bridge chips `TW 捷運 (jiéyùn) = MRT` (`74`). DYK terms not separately opened | **PASS** (X-Ray + share labels) / **PENDING** (DYK term strings, not opened) |
| A2.8-06 | A2.8 | Naming/labels: lens labels Cantonese/Mandarin/Bridge, Speed 1.0×, city names, Home tab icon | `61_story_reader_light_fs10.txt` + `capture_04_read`: lens row `Cantonese / Mandarin / Bridge`; `65_lesson_bridge_light_fs10.txt` + `capture_03`: Bridge lens selected; `Speed 1.0×` on Home/Reader/Lesson/Sound Lab/Review; Home line chips `Hong Kong / Guangzhou / Beijing / Taipei / Cross-Border`; bottom nav `Home` icon + labels. **rc10 follow-up:** Lesson 02 speed toggles `Speed 1.0×` ⇄ `Slow 0.75×`; Story reader cycles `Speed 1.0×` → `Fast 1.25×` → `Slow 0.75×` → `Speed 1.0×` with matching `Play All` label (`docs/qa/rc10/evidence/90*`, `91a/b/c*`). `Home` icon semantics beyond label not separately exercised | **PASS** (labels + speed cycle) / **PENDING** (Home icon semantics beyond label) |
| A2.8-07 | A2.8 | ReadingTextSize scaling on named learner surfaces at 360dp + fontScale 1.5 + Extra large | Observed on: onboarding order card reading/translation, Bridge Morph samples, Home/Review/Share screen, Aa preview (`18b`, `19`, `22`, `24`, `25`, `39`, `42`). **rc10 follow-up at 360dp/1.5/XL** (`900×1600 @ 400dpi`, `font_scale 1.5`, Aa `Extra large`): Lesson reply notes wrap/scale fully with scroll (`100*`), Tone Duel target/gloss + pitch pad reachable with scroll (`101*`; minor subtitle ellipsis `Mandarin · 4 Ton…` and horizontally clipped third tone tab), X-Ray classification/roles/sound family wrap cleanly with scroll (`102*`; subtitle wraps to 2 lines) | **PASS** (all named surfaces) with minor XL layout notes |
| A2.8-08 | A2.8 | `ShareCardExporter` PNG at Extra large / 1.5× font | Same as B3.1-12 (`44`): full card exported and previewed in chooser; card fonts rendered at 1.0 while device is 1.5 (intended lock), all text fits | **PASS** |
| A2.8-09 | A2.8 | Review empty copy without `FSRS-6` | rc10 follow-up: graded both seeded due cards `Easy`; zero-due screen shows `Session complete`, `Smart spaced repetition scheduled your next review automatically.`, `0 Again / 0 Hard / 0 Good / 2 Easy`, `Practice ahead (2 cards)`; no `FSRS-6` string (`97_review_empty_deck.*`). Truly card-less deck not created | **PASS** (zero-due session-complete state) |
| A2.8-10 | A2.8 | Companion radar labels/values match (`Sound Lab / Tone duels / Stories / Words saved / Episodes`) | `68_companion_fs10.png/.txt` covers header/vinyl/shop/badges. **rc10 follow-up scrolled to radar (`98_companion_radar.*`):** accessibility summary + labels `Sound Lab 100%`, `Tone duels 0%`, `Stories 0%`, `Words saved 0%`, `Episodes 4%` match state; benchmarks `Mastery Score: 66 points`, `Good reviews this session: 2 / 30` | **PASS** |
| A2.8-11 | A2.8 | Mandarin track Sound Lab options at XL | **rc10 follow-up switched primary track to Mandarin:** Sound Lab header `Mandarin Sandhi & Tones`; all 4 drills / 8 options observed (`92`–`96`): 3+3 你好 (surface natural/robotic), 不 不是 (2+4 natural / 4+4 citation), 一 一杯 (4+1 natural / 1+1 counting), Half-Third 北京 (low 21 natural / full 214 citation); completed `Ear check complete` / `Sound Lab complete`; Companion radar `Sound Lab 100%`. (Observed at 411dp; XL scaling checked separately for Lesson/Tone Duel/X-Ray in `100`–`102`.) | **PASS** |

---

## 3. B4.1 Store screenshots & asset regeneration

**Raw captures:** `docs/qa/rc9/captures/` — all 8 required filenames, captured with `adb exec-out screencap -p` at **1080×1920** with `wm size 1080x1920`, `wm density reset` (physical **420 dpi**, 411dp width), `font_scale 1.0`, clean app data (`pm clear`), en-US, Night Market dark except captures 03 & 04 (Paper Tea light). Raw screencaps are **RGBA** (opaque; `screencap` always writes an alpha channel); the Play outputs below are converted to **RGB** by the script.

| Required capture file | Screen / state prepared | Save evidence | Raw size |
| :--- | :--- | :--- | :--- |
| `capture_01_home.png` | Home, Night Market dark, clean profile (Pass 1/25, stop 01 done, 2 due), onboarding skipped via `Skip to Home →` | `docs/qa/rc9/captures/capture_01_home.png` (hierarchy evidence `53_home_clean_density420.txt`; the `53_home_clean_density420.png` shot was taken during the launch splash and was re-shot into the capture) | 1080×1920 RGBA |
| `capture_02_search.png` | Search tab, query `thank you` (tap Try chip; no IME), results 多謝/唔該/謝謝 visible, keyboard hidden (`mInputShown=false`) | `capture_02_search.png` (evidence `54_search_try_thankyou_fs10.*`) | 1080×1920 RGBA |
| `capture_03_bridge_chat.png` | Bridge lesson chat, Paper Tea light: primary track switched to `Both (Bridge)`; Episode 02 `Texting a Friend` opened; Bridge lens selected; Cantonese + Mandarin comparison visible | `capture_03_bridge_chat.png` (evidence `65_lesson_bridge_light_fs10.*`) | 1080×1920 RGBA |
| `capture_04_read.png` | Read tab → story `Rain on the 11pm Tram`, Paper Tea light, ruby annotations + translation + lens row | `capture_04_read.png` (evidence `61_story_reader_light_fs10.*`) | 1080×1920 RGBA |
| `capture_05_xray.png` | Read tab → `X-Ray Character Lab` → 湖 detail (dark), scrolled to show `REAL ETYMOLOGY` badge + Trace Pad · 12 strokes + grid top | `capture_05_xray.png` (evidence `58b_xray_badge_pad_fs10.png`) | 1080×1920 RGBA |
| `capture_06_toneduel.png` | Home → Tone Duel, Cantonese · 6 Tones + Checked, T1 High (55) 詩 `si1`, target card + pitch contour pad (dark) | `capture_06_toneduel.png` (evidence `69_toneduel_fs10.*`) | 1080×1920 RGBA |
| `capture_07_companion.png` | Home → Companion (`Jade Companion`, dark): Stage 1 Tourist, Tram Cat companion, Choose Companion, Style Shop, Skill Badges | `capture_07_companion.png` (evidence `68_companion_fs10.*`) | 1080×1920 RGBA |
| `capture_08_bridge_cards.png` | **Recaptured 2027-01-01 on rc10 release APK** (`4c7937b6…1464`), Share tab (dark) → Taipei filter → Card 2 of 6 `TRANSIT NAME` (`HK · Mainland · Taiwan`); card scrolled so Mandarin (Mainland) / Taiwan Mandarin rows, shift chips `TW 捷運 (jiéyùn) = MRT` / `HK/CN 地鐵 (dei6 tit3 / dìtiě) = metro`, `Meaning: “City rail, two names.”`, and the new colored `jadepass.app` pill are all visible. Card header/Cantonese row clipped above by the card scroll viewport (P1-3); screenshot hash `b72cd03c…6844` | `docs/qa/rc9/captures/capture_08_bridge_cards.png`; `docs/qa/rc10/evidence/80_build_store_assets_output.txt`, `81_asset_verify.txt` | 1080×1920 RGBA |

**Store asset build:**

1. Required command as written in the task:
   `C:/Python314/python.exe -I -X utf8 tools/build_store_assets.py --captures docs/qa/rc9/captures`
   → **failed with exit 1**: `ModuleNotFoundError: No module named 'PIL'` (Pillow is installed only in user site `C:\Users\jcen\AppData\Roaming\Python\Python314\site-packages`, which `-I` disables). This is an environment/tooling issue, not a script or capture defect.
2. Same script/args without isolated mode (so user-site Pillow loads):
   `C:/Python314/python.exe -X utf8 tools/build_store_assets.py --captures docs/qa/rc9/captures`
   → **exit 0**; output saved in `docs/qa/rc9/evidence/80_build_store_assets_output.txt` (first rc9 build) and `docs/qa/rc10/evidence/80_build_store_assets_output.txt` (rc10 capture_08 rebuild):
   - `Wrote icon_512x512.png`, `Wrote feature_graphic_1024x500.png`, `Wrote 01_line_home_dark.png` … `08_bridge_cards.png` (8/8).
   - Script verification summary: icon `512x512 RGB no alpha OK`; feature graphic `1024x500 RGB no alpha OK`; all 8 screenshots `1080x1920 RGB no alpha OK`; `Summary: 10 asset(s) written and verified (8/8 screenshots …)`.
3. Independent re-check (`docs/qa/rc9/evidence/81_asset_verify.txt` for the original build; `docs/qa/rc10/evidence/81_asset_verify.txt` after the rc10 capture_08 refresh): every file in `docs/play_store/` icon/feature + 8 screenshots is **RGB, no alpha**, exact Play dimensions (`512×512`, `1024×500`, `1080×1920`); raw captures are `1080×1920 RGBA`. After the rc10 recapture, `screenshots/08_bridge_cards.png` is `157,677` B, SHA-256 `de0d04a2…7ef74e`.

**Capture caveats (honest notes):** at 411dp width the Home city-line strip shows `Hong Kong / Guangzhou / Beijing` and a clipped `Taipei` chip (5th `Cross-Border` scrolls in); the store overlay copy says “5 City Lines” and the 5-line strip is present (`capture_01_home.png`). Density for store captures was reset to physical `420` (not `480`) after the 360dp pass because at 360dp/font 1.0 the Home track chip wrapped as `Canton/ese` (`52_home_clean_fs10.png`); both states are recorded. Capture 08 requires scrolling within the Share card so its overflow content is visible; the rc10 recapture (Card 2 of 6) shows Mandarin (Mainland) / Taiwan Mandarin rows plus shift chips, Meaning and the colored `jadepass.app` pill (header/Cantonese clipped above, P1-3). The `Share Cards` header/filter strip is not in frame. No old/rc8 images were reused; captures 01–07 are from the rc9 session, capture_08 was recaptured on rc10 2027-01-01.

---

## 4. Findings summary

**P0 (blockers / crashes / data loss): 0.** No crash, ANR, or data-loss event observed; logcat `FATAL EXCEPTION` count 0 after cold start; all functional checks passed.

**P1 notes (layout/visual polish — none blocks the tested flows):**

- **P1-1 (360dp + fontScale 1.5 + Extra large Home header):** brand lockup breaks across lines — `玉通` stacks as `玉`/`通` beside `JadePass`, `Line 1 · Hong Kong` wraps; `Continue Episode 02` card partly below fold. Evidence: `25_home_360dp_fs15_xl.png`, `.txt` (`玉通 [454,364][502,580]`). App remains readable/navigable.
- **P1-2 (360dp + 1.5 + XL Review reveal):** after `Tap to reveal`, revealed answer/meaning is hidden below the fold of the card’s scroll viewport and the card is cut mid-glyph at rest; the reading/meaning only appears after scrolling inside the card. Evidence: `39`, `40_review_revealed_360dp_fs15_xl.png/.txt` (`m4 goi1` clipped to y 958–993), `41_review_revealed_scrolled_360dp_fs15_xl.png/.txt` (content reachable).
- **P1-3 (Share tab card preview clipped):** at 1080×1920 (411dp @420dpi and 360dp @480dpi) the Tri-Bridge card’s 3-language content is taller than the pager viewport/pinned controls, so the bottom rows (third language, shift chips, meaning) are cut until the inner column is scrolled. Evidence: `71_share_taipei_fs10.png/.txt` (Taiwan row clipped at y≈1279), `72_share_taipei_scrolled_fs10.png/.txt` (all 3 rows visible, bottom still clipped), `74_share_taipei_card2_scrolled_fs10.png/.txt` (`TW 捷運` chip visible, second chip/meaning below fold). Same at 1.5 (`42`, `43`).
- **P1-4 (Aa preview truncation in Reading only at 1.5):** reading line ellipsizes at 360dp: `gam1 maan5 dak1 haa…` (`13_aa_reading_only_360dp_fs15.png/.txt`); in `Both` mode the reading wraps to two lines.
- **P1-5 (Onboarding 360dp + 1.5):** brand row wraps `玉通 · Yuk6` / `Tung1` beside the badge; fixed 2-line footer note leaves the first track card clipped at the fold (scrollable: `10`/`11`). Also the onboarding `Aa` button is inside the scrollable header and scrolls out of view when the track list is scrolled (`11` dump has no `Reading display settings` node); it returns on scroll-to-top.
- **P1-6 (Home track chip at 360dp, fontScale 1.0):** `Cantonese ▾` wraps as `Canton` / `ese ▾` in a 116px-wide pill and squeezes against `Line 1 · Hong Kong` (`52_home_clean_fs10.png/.txt`, bounds `[443,160][559,304]`). Not present at 411dp/420dpi (`53_home_clean_density420.png`).
- **P2 (right-edge clipping of horizontally scrollable chip strips):** Search filter chips clip `Mandarin` at 360dp/1.5 (`28`, `29`) and `HK/GZ word swaps` at 411dp (`54`, `capture_02_search.png`); Share filter strip clips `Cross-Border` (`71`). All strips scroll horizontally.

**Verification limits of this pass:** `docs/qa/rc8/RELEASE.md` §2.2–2.3 lists pending rc8 items; this pass addresses the emulator UI subset only. The AAB/APK signing, unit tests and release build were not re-run here (APK supplied). The exact `-I` store-asset command failed on Pillow path (see §3); the script was run without `-I` instead.

---

## 5. PENDING — not run in this pass (owner / device required)

| ID | Item | Reason |
| :--- | :--- | :--- |
| DEV-01 | Physical Android device install / smoke / audio output | No physical device attached; emulator only |
| DEV-02 | TalkBack accessibility sweep (focus order, labels, custom actions, onboarding Aa, About links) | Not run (no TalkBack verification in this pass) |
| DEV-03 | Bluetooth audio routing (A2DP / headset controls) | Not run (emulator; no BT device) |
| DEV-04 | Android API range matrix (minSdk 26 … targetSdk 36) | Only API 37 emulator available/run |
| DEV-05 | TTS fallback path for non-sampled text (voice availability notices, zh-HK vs zh-CN/TW guard) | Not exercised; only sampled-clip playback was in scope/verified |
| A2.8-09/10/11 | Review empty copy (no FSRS-6), Companion radar labels/values, Mandarin Sound Lab options, Speed toggle cycle, Tone Duel/X-Ray/Lesson at 360dp+1.5+XL | **Closed in rc10 follow-up emulator QA 2027-01-01** (`docs/qa/rc10/EMULATOR_QA_2027-01-01.md`; evidence `docs/qa/rc10/evidence/90*`–`102b*`) — all PASS; minor XL layout notes on Tone Duel subtitle/tab strip, X-Ray subtitle wrap, XL scroll needed |
| — | Store asset build under `python -I` | Blocked by user-site Pillow; succeeded without `-I` (`80_build_store_assets_output.txt`) |

---

## 6. Emulator restore (post-QA)

Commands run after QA and verified output:

```
adb -s emulator-5554 shell wm size reset        → Physical size: 1080x2400
adb -s emulator-5554 shell wm density reset     → Physical density: 420
adb -s emulator-5554 shell settings put system font_scale 1.0  → get: 1.0
adb -s emulator-5554 shell cmd connectivity airplane-mode disable → airplane_mode_on: 0
adb -s emulator-5554 shell svc power stayon false
```

`dumpsys package app.jadepass` after restore still reports `versionName=1.0.0-rc9`, `versionCode=9` (clean-profile app data left as captured).

## 7. Evidence index

- `docs/qa/rc9/evidence/` — UI hierarchy dumps (`.txt`/`.xml`) and screenshots (`.png`) referenced above; `80_build_store_assets_output.txt` (asset build log), `81_asset_verify.txt` (dimension/mode re-check).
- `docs/qa/rc9/captures/` — 8 raw 1080×1920 RGBA store captures with required neutral names.
- `docs/play_store/` — regenerated `icon_512x512.png`, `feature_graphic_1024x500.png`, `screenshots/01…08` (all RGB, verified).
