# rc11 C1.2 Touch-Target Bounds & Strip Audit (emulator-5556, rc11 release APK)

Measured from raw `uiautomator dump` XML files in `docs/qa/rc11/evidence/`.
- **360dp + 1.5 + XL**: `wm size 900x1600`, `wm density 400` (2.5 px/dp), `font_scale 1.5`, Aa → Reading & translation size → Extra large.
- **411dp + 1.0**: `wm size 1080x1600`, `wm density 420` (2.625 px/dp), `font_scale 1.0`, Aa Standard.
- Target rule: ≥48×48dp (heightIn/widthIn min 48dp). Widths are from clickable container bounds; a few text nodes are smaller.

## Audited controls (clickable container bounds)

| Screen / config | Control | Bounds (px) | Size (dp) | ≥48×48dp |
| :--- | :--- | :--- | :--- | :--- |
| Home XL (`p1_1_home_360dp_fs15_xl_after.xml`) | Aa | [730,90][850,210] | 48×48 | yes |
| Home XL | Pass 1/25 chip | [576,230][850,350] | 110×48 | yes |
| Home XL | Track chip (Cantonese ▾) | [50,370][850,490] | 320×48 | yes |
| Home XL | Continue Episode 02 CTA | [50,525][850,1290] | 320×306 | yes |
| Home XL | Bottom nav tabs | 186×180 each | 70×72 each | yes |
| Home XL (`c1_2_home_line_strip_360dp_fs15.xml`) | Line strip chips (HK/GZ/Beijing/Taipei/Cross-Border) | 5 chips | all 48 high (117–179 wide) | yes |
| Home XL (`c1_2_home_rail_360dp_fs15.xml`) | Quick Lab cards (Sound Lab/Tone Duel/Companion) | 156×100 each | 156×100 | yes |
| Home XL | Station rail row (Cha Chaan Teng) | [50,891][850,1290] | 320×160 | yes |
| Home 360dp/1.0 (`p1_6_home_360dp_fs10_after.xml`) | Track chip | [50,370][850,490] | 320×48 | yes |
| Review XL (`p1_2_review_360dp_fs15_xl_before.xml`) | Filter chips (All due, Hong Kong, Guangzhou, Beijing, Taipei, Cross-Border) | 6 chips | 80/112/115/80/72/130 × 48 | yes |
| Review XL | Speed 1.0× / Aa | [442,85][737,205] / [741,85][861,205] | 118×48 / 48×48 | yes |
| Review XL | Audio chip | [590,660][800,790] | 84×52 | yes |
| Share XL (`p1_3_share_360dp_fs15_xl_top_after_rebuild2.xml`) | Filter chips All/HK/GZ/Beijing/Taipei/Cross-Border | 6 chips | 48.0/104.4/106.8/71.6/64.4/121.6 × 48 | yes (final rebuild 2; first pass All was 46.8×48) |
| Share XL | Card: Dark / Card: Light | [55,1002][445,1122] / [455,1002][845,1122] | 156×48 each | yes |
| Share XL | Share Card (PNG) | [50,1137][850,1262] | 320×50 | yes |
| Tone Duel XL (`c1_2_tone_tabs_360dp_fs15.xml`) | Back / Quiet Mode | [30,100][150,220] / [589,70][870,190] | 48×48 / 112×48 | yes |
| Tone Duel XL | T1–T6 + Checked (-t) tabs | 7 chips | 127–172 × 48 each | yes |
| Tone Duel XL | Pitch range Low/Mid/High | 3 chips | 101–102 × 72 each | yes |
| Tone Duel XL | Hear target | [458,1182][810,1302] | 141×48 | yes |
| X-Ray XL (`xl_xr_detail_top_360dp_fs15_after.xml`) | Back | [30,115][150,235] | 48×48 | yes |
| X-Ray XL | Picker card 湖 | [50,238][517,444] | 187×82 | yes |
| X-Ray XL | HK / CN audio | [90,923][238,1043] / [253,923][402,1043] | 59×48 / 60×48 | yes |
| X-Ray XL (`xl_xr_tracepad_360dp_fs15_after.xml` + later dump) | Hide guide | [514,641][810,761] | 118×48 | yes |
| X-Ray XL | Undo stroke / Clear | [90,1250][440,1370] / [460,1250][810,1370] | 140×48 each | yes |
| Search XL (`c1_2_search_strips_360dp_fs15.xml`) | Aa / Search field | 48×48 / 262×48 | yes | yes |
| Search XL | Filters All/Saved/Cantonese/Mandarin/HK-GZ swaps | 5 chips | 52/81/121/110/195 × 48 | yes |
| Search XL | Try chips dumplings/thank you/no ice/m4 goi1/zau bing | 5 chips | 100/95/65/81/84 × 48 | yes |
| Search 360dp/1.0 (`c1_2_search_360dp_fs10.xml`) | Filters All/Saved/Cantonese/Mandarin/HK-GZ | 5 chips | 48/64/91/84/140 × 48 | yes |
| Search 360dp/1.0 | Try chips (5) | 5 chips | 72/68/48/59/62 × 48 | yes |
| Search 360dp/1.0 | Save to review deck bookmark | [730,1061][850,1181] | 48×48 | yes |
| Onboarding 360dp/1.5 (`p1_5_onboard_360dp_fs15_after.xml`) | Aa (fixed header) | [715,100][840,220] | 50×48 | yes |
| Onboarding 360dp/1.5 | Track card Cantonese | [60,1039][840,1417] | 312×151 | yes |

## Clipped strip / wrap checks (observed in dumps + screenshots)

| Strip | Config | Result |
| :--- | :--- | :--- |
| Search filter chips | 360dp/1.5/XL | Wrapped 3+2 (`All Saved Cantonese` / `Mandarin HK/GZ word swaps`), all 5 visible, no right clipping (`c1_2_search_strips_360dp_fs15.png`) |
| Search Try chips | 360dp/1.5/XL | Wrapped 3+2 (`dumplings thank you no ice` / `m4 goi1 zau bing`), all 5 visible (`c1_2_search_strips_360dp_fs15.png`) |
| Search filter + Try chips | 360dp/1.0 | All 5 filters and 5 Try chips visible, no right clipping (`c1_2_search_360dp_fs10.png`) |
| Review city filter strip | 360dp/1.5/XL | Wrapped 3+3 (`All due Hong Kong Guangzhou` / `Beijing Taipei Cross-Border`), all 6 visible (`p1_2_review_360dp_fs15_xl_before.png`) |
| Review city filter strip | 411dp/1.0 | Wrapped 5+1, all 6 visible (`p1_2_review_411dp_fs10_before.png`) |
| Share filter strip | 360dp/1.5/XL | Wrapped 3+3, all 6 visible (`p1_3_share_360dp_fs15_xl_top_after.png`) |
| Share filter strip | 411dp/1.0 | Wrapped 5+1, all 6 visible (`p1_3_share_411dp_fs10_top_after.png`) |
| Home city line strip | 360dp/1.5/XL | Wrapped 1+2+2, all 5 visible incl. Cross-Border (`c1_2_home_line_strip_360dp_fs15.png`, `c1_2_home_scrolled_360dp_fs15_xl.png`) |
| Home city line strip | 360dp/1.0 | Wrapped 2+2+1, all 5 visible; Cross-Border chip clickable bounds end at bottom-nav top 1320 (bottom border flush at nav boundary) (`p1_6_home_360dp_fs10_after.png`) |
| Home Quick Lab row | 360dp/1.5/XL | Wrapped 2+1 (Sound Lab + Tone Duel / Companion), all 3 fully visible (`c1_2_home_quick_lab_360dp_fs15.png`) |
| Tone Duel tone tabs | 360dp/1.5/XL | Wrapped 2+2+2+1 (T1/T2, T3/T4, T5/T6, Checked), all 7 visible, no right clipping (`c1_2_tone_tabs_360dp_fs15.png`) |
| X-Ray picker chips | 360dp/1.5/XL | Wrapping card grid; long card `請 ceng2 / cing2, treat / everyday please` spans width 746px (< 900 screen), no right clipping (`xl_xr_360dp_fs15_after.png`) |
| Aa sheet options | 360dp/1.5/XL | `Both`, `Fade mastered`, `Reading only`, `No reading` 154×48 each; `Large` 154×48, `Extra large` 312×48; labels not ellipsized (`c1_2_aa_options_360dp_fs15.png`, `c1_2_aa_options_top_360dp_fs15.png`) |

## Notes / minor findings

- **Share filter `All` chip at 360dp+1.5+XL**: first pass measured `[37,170][154,290]` = 117×120px = **46.8×48dp** — width was 1.2dp below the 48dp minimum. **Rebuild re-check:** `[50,155][170,275]` = 120×120px = **48.0×48.0dp** (all other chips 104.4/106.8/71.6/64.4/121.6 × 48.0dp) — fixed (`p1_3_share_360dp_fs15_xl_top_after_rebuild.xml`); confirmed on final rebuild 2 (`p1_3_share_360dp_fs15_xl_top_after_rebuild2.xml`).
- **Search XL bookmark**: `Save to review deck` sits at the bottom edge of the first viewport in Search XL (`[730,1286][850,1290]`, 48×2dp visible) because the first result card is partially below the fold; it is scrollable content and measured 48×48dp at 360dp/1.0 (`c1_2_search_360dp_fs10.xml`). Not a persistent clipped target.
- Several list/card containers touch the bottom edge of their scroll viewport at rest (expected for scroll content); reported individually under P1-1/P1-3.
- **360dp/1.0 sweep (completed 2027-01-01 on rebuild 3 `dc564366…`, density 400 = 2.5 px/dp; same non-Home UI code as final build `5229cb19…`):**
  - Review (`c1_2_review_360dp_fs10.xml`): city filter wraps 4+2, 6 chips 48dp high (61/82/84/61/56/94 × 48); Audio 67×48; Speed 85×48; Aa 48×48.
  - Share (`c1_2_share_360dp_fs10.xml`): filter chips 48dp high, `All` 48.0×48.0dp; pager viewport `[0,405][900,802]`; scrolled bottom Meaning `[110,587][790,637]`, pill `[572,667][765,727]`.
  - Home (`c1_2_home_line_strip_360dp_fs10.xml`, `c1_2_home_quick_lab_360dp_fs10.xml`): line chips 116/118/92/87/130 × 48dp; Quick Lab cards 102/101/101 × 75dp; station row 320×89dp.
  - Tone Duel (`c1_2_tone_tabs_360dp_fs10.xml`): Back 48×48; Quiet Mode 81×48; pitch range 101–102 × 48 (taller 72 when fully visible); tabs 92–122 × 48dp, all 7 visible without scroll; Hear target 108×48.
  - X-Ray (`c1_2_xray_picker_360dp_fs10.xml`): Back 48×48; picker cards 156×58dp (long 請 card 174×58dp).
  - Aa (`c1_2_aa_options_360dp_fs10.xml`, `c1_2_aa_options_size_360dp_fs10.xml`): mode options 154×48dp; size options 101×48dp; Done 60×48; Tone Colors options 101×48dp.
  - WordGloss (`c1_2_wordgloss_360dp_fs10.xml`): Close sheet 360×84; Save 56×48; Cantonese 104×48; Mandarin 97×48; Done 320×48.
- Note: On rebuild 3 the Home XL CTA bounds `[50,505][850,1290]` exceeded ScrollView bottom `1277` (structural clip reported under P1-1). Fixed on the final build: compact Home padding/spacing now gives CTA `[50,480][850,1265]` inside ScrollView `[0,60][900,1277]` (`p1_1_home_360dp_fs15_xl_fixed.xml`).
- **Plan-named aliases:** `c1_2_review_filter_strip_360dp_fs15.png/.txt` is the rebuild2 Review pre-reveal capture `p1_2_review_360dp_fs15_xl_before_rebuild2.png/.xml`; `c1_2_xray_picker_360dp_fs15.png/.txt` is `xl_xr_360dp_fs15_after.png/.xml` (picker capture; X-Ray code unchanged since).
