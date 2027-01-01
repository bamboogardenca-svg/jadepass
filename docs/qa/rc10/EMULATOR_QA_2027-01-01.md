# JadePass (`玉通`) — rc10 Follow-Up Emulator QA (2027-01-01)

> **Purpose:** close the emulator rows left PENDING in `docs/qa/DEVICE_QA_2027-01.md` after the rc9/rc10 pass, using the **rc10 release APK** (`1.0.0-rc10`, `versionCode 10`, APK SHA-256 `4c7937b6781c10b8e5d24f3b7195f125ba6572cc9f10e9cb12036fc5a64e1464`).
> **Scope:** emulator only. This does **not** replace physical-device QA, TalkBack, Bluetooth, or the API 26–36 physical matrix (still pending).
> **Evidence:** `docs/qa/rc10/evidence/90_*` … `102b_*`.

## Device / configuration

| Field | Value |
| :--- | :--- |
| Emulator | `emulator-5556` — AVD `ubvodx86`, Android 11 / **API 30** (`sdk_gphone_x86` / `generic_x86_arm`) |
| Display — functional checks | `wm size 1280x800` request overridden; effective `1080×1600` at density `420` (~411dp wide) — emulator clamps override short/long side on this AVD |
| Display — XL checks | override `900×1600` at density `400` = **360dp wide × 640dp tall**, `font_scale 1.5`, Aa → `Reading & translation size` → `Extra large` |
| Locale / theme | default emulator locale (en-US), Night Market dark |
| Track | switched via Home track picker from Cantonese to **Mandarin** for Sound Lab/Review checks |
| Data | fresh install (`pm clear app.jadepass`), onboarding via `Cantonese` → `Skip to Home →`; all 2 seeded due cards graded `Easy` during empty-deck check |

## Results

| ID | Check | Observed | Status | Evidence |
| :--- | :--- | :--- | :--- | :--- |
| RC10-E1 | Speed control — Lesson (Episode 02) & Story reader | Lesson `Speed 1.0×` toggles ⇄ `Slow 0.75×` (2-state). Story reader cycles **`Speed 1.0×` → `Fast 1.25×` → `Slow 0.75×` → `Speed 1.0×`**; `Play All (3 lines · …)` label follows the selected speed each time. | **PASS** | `90_speed_cycle_episode02.*`, `91_story_speed_cycle.*`, `91a_story_speed_fast_360dp.*`, `91b_story_speed_slow_360dp.*`, `91c_story_speed_normal_360dp.txt`, `90_speed_cycle_observations.txt` |
| RC10-E2 | Mandarin Sound Lab — 4 drills / 8 options | Primary track `Mandarin` → Sound Lab header **`Mandarin Sandhi & Tones`**, progress `1/4` … `4/4`. Each drill showed 2 options: <br>1) `3+3 Tone Sandhi` 你好 — `2 + 3 (surface)` Spoken sandhi / `hello (natural)` vs `3 + 3 (both dip)` Citation only / `hello (robotic)`.<br>2) `不 (bù) Sandhi Rule` 不是 — `2 + 4 (sandhi)` Before T4 / `is not (natural)` vs `4 + 4 (citation)` Unchanged / `is not (dictionary)`.<br>3) `一 (yī) Sandhi Rule` 一杯 — `4 + 1 (sandhi)` Before T1 / `one cup (natural)` vs `1 + 1 (counting)` Unchanged / `one cup (counting)`.<br>4) `Half-Third Tone (21)` 北京 — `low 21` Half-third · before T1 / `Beijing (natural)` vs `full 214` Dipping rise · pause-final / `north (citation)`.<br>Completion screen: `Ear check complete` / `Sound Lab complete`; Companion radar later showed `Sound Lab 100%`. | **PASS** | `92_mandarin_soundlab_options.*`, `93_mandarin_soundlab_drill2.*`, `94_mandarin_soundlab_drill3.*`, `95_mandarin_soundlab_drill4.*`, `96_mandarin_soundlab_complete.*` |
| RC10-E3 | Review zero-due / session-complete copy (no `FSRS-6`) | After grading both seeded cards `Easy`: screen heading **`Session complete`**, subtitle `Smart spaced repetition scheduled your next review automatically.`, counts `0 Again / 0 Hard / 0 Good / 2 Easy`, action `Practice ahead (2 cards)`; Home card became `All reviews caught up`. No `FSRS-6` string on the zero-due screen. (A truly card-less deck was not created; this covers the reachable zero-due session-complete state.) | **PASS** (zero-due state) | `97_review_empty_deck.*` |
| RC10-E4 | Companion Progress radar labels/values | Scrolled Companion to `Fluency radar chart`: content description and five labels read **Sound Lab 100% · Tone duels 0% · Stories 0% · Words saved 0% · Episodes 4%` — matches state (Sound Lab completed, 0 tone duels/stories/saved words, 1/25 episodes ≈ 4%). Benchmarks block showed `Mastery Score: 66 points`, `Good reviews this session: 2 / 30`. | **PASS** | `98_companion_radar.*` |
| RC10-E5 | XL scaling — Lesson chat reply notes (360dp, font 1.5, Reading Extra large) | Home at XL wraps `Line 1 · Hong Kong` / brand as already noted P1-1. Lesson header fits (`Speed 1.0×`, `Aa`, back/progress). Prompt `Are you free tonight?` and reply notes scale to XL; replies wrap fully (`Sure, sounds great!`, `Works for me!`, `Really?`) and the screen scrolls so later reply cards are reachable; no clipped glyphs. | **PASS** (scroll required; P1-1 Home wrap remains) | `99_xl_home_360dp.*`, `100_xl_lesson_reply_360dp.*`, `100b_xl_lesson_reply_scrolled_360dp.*` |
| RC10-E6 | XL scaling — Tone Duel (360dp, font 1.5, XL) | Text scales and screen scrolls; `Pitch Height Guide`, tone tabs, `媽 / 妈`, `mā · mom`, and `Pitch contour pad for T1 High (55)` are all reachable/readable. **New minor XL notes:** top-bar subtitle truncates to `Mandarin · 4 Ton…`; tone-tab strip clips the third tab at the right edge (horizontally scrollable). No functional blocker. | **PASS** (minor XL layout notes) | `101_xl_toneduel_360dp.*`, `101b_xl_toneduel_scrolled_360dp.*` |
| RC10-E7 | XL scaling — X-Ray Character Lab (360dp, font 1.5, XL) | Classification/roles scale and wrap cleanly: `Phono-Semantic · 形聲字 (jing4 sing1 zi6)`, `Meaning: water (氵 = water radical)`, `Sound: hú / wu4`, `Sound family: 湖 lake (hú/wu4) · 糊 paste (hú/hù · wu4/wu2) · …`. Top subtitle wraps to two lines (`Sound families · origin · trace` / `pad`); screen scrolls. No clipped text beyond viewport scroll. | **PASS** (scroll/wrap notes) | `102_xl_xray_360dp.*`, `102b_xl_xray_scrolled_360dp.*` |

## Findings summary

- **P0 = 0** in this follow-up.
- **No new functional failures.** All six previously PENDING emulator rows now have observed results (flexible on exact wording: Review checks the zero-due session-complete state; truly card-less state still not created).
- **Minor XL layout notes (non-blocking):** Tone Duel subtitle ellipsis + clipped horizontally-scrollable tone-tab strip at 360dp/1.5/XL; X-Ray top subtitle wraps to 2 lines; XL screens require scrolling. Existing P1/P2 layout list in `docs/qa/DEVICE_QA_2027-01.md` remains for owner triage/waiver before Production.
- **GitHub Actions:** CI run `53204780502` on commit `41a5578` completed **success** (job `verify`, 21 steps incl. dictionary pipeline tests, audio/content checks, signing-gate tests, dictionary.db zero-words.hk gate, JVM+Android unit tests); Pages build/deployment `53204779248` also success.
