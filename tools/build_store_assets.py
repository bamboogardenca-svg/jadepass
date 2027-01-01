#!/usr/bin/env python3
"""
Generate Google Play Store visual assets for JadePass (玉通) into docs/play_store/:
  - icon_512x512.png (RGB, 512x512, zero transparency)
  - feature_graphic_1024x500.png (RGB, 1024x500, zero transparency)
  - screenshots/01_line_home_dark.png .. 08_bridge_cards.png
    (RGB, 1080x1920 9:16 framed store screenshots, zero transparency)

Run:
  python tools/build_store_assets.py --captures <path-to-emulator-screenshots-dir>

Capture filenames are candidate-neutral (no rc3/rc7/rc8 prefix). The capture
directory must contain these exact 8 PNG files:

  capture_01_home.png          Home tab (Night Market dark)              -> screenshots/01_line_home_dark.png
  capture_02_search.png        Search tab with results (keyboard hidden) -> screenshots/02_dictionary_fts5.png
  capture_03_bridge_chat.png   Bridge lesson chat (Paper Tea light)      -> screenshots/03_bridge_chat_light.png
  capture_04_read.png          Read tab / Pocket Cinema story (light)    -> screenshots/04_pocket_cinema.png
  capture_05_xray.png          X-Ray Character Lab (badge + trace pad)   -> screenshots/05_xray_lab.png
  capture_06_toneduel.png      Tone Duel drill                           -> screenshots/06_tone_duel.png
  capture_07_companion.png     Companion Pass (Jade Companion)           -> screenshots/07_companion_pass.png
  capture_08_bridge_cards.png  Share tab / Tri-Bridge share card         -> screenshots/08_bridge_cards.png

Missing captures fail with a clear list (exit code 1) unless --allow-partial is
passed. Legacy rc3_* capture filenames are accepted as a fallback ONLY when
--allow-legacy-capture-names is explicitly passed.

All output assets are re-opened and verified after writing: PNG, exact Play
dimensions (1080x1920 screenshots, 512x512 icon, 1024x500 feature graphic),
RGB mode with no alpha channel; a summary is printed and any failure exits 1.
"""

from __future__ import annotations

import argparse
from dataclasses import dataclass
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
ICON_SRC = ROOT / "docs" / "jadepass_icon_v2.jpg"
OUT_DIR = ROOT / "docs" / "play_store"
SHOTS_DIR = OUT_DIR / "screenshots"

ICON_SIZE = (512, 512)
FEATURE_SIZE = (1024, 500)
SHOT_SIZE = (1080, 1920)

# JadePass palette (from JadePassTheme.kt)
DARK_BG = (20, 22, 27)        # #14161B
DARK_SURFACE = (28, 31, 38)   # #1C1F26
DARK_BORDER = (48, 53, 66)    # #303542
DARK_TEXT = (236, 232, 225)   # #ECE8E1
DARK_MUTED = (155, 162, 176)  # #9BA2B0
JADE = (60, 181, 146)         # #3CB592
JADE_SOFT = (30, 56, 51)
AMBER = (229, 172, 88)        # #E5AC58
AMBER_SOFT = (54, 45, 32)

LIGHT_BG = (246, 243, 236)    # #F6F3EC
LIGHT_SURFACE = (255, 255, 255)
LIGHT_BORDER = (221, 213, 198)
LIGHT_TEXT = (27, 30, 35)     # #1B1E23
LIGHT_MUTED = (88, 95, 107)   # #585F6B
LIGHT_JADE = (27, 107, 85)    # #1B6B55


@dataclass(frozen=True)
class ShotSpec:
    """One framed store screenshot: capture file -> output file + overlay copy."""

    capture: str
    legacy_capture: str
    output: str
    screen: str
    badge: str
    headline: str
    subtitle: str
    light_theme: bool = False
    crop_top_px: int = 110
    crop_bottom_px: int = 56


# 8 store screenshots. Capture names are candidate-neutral; copy reflects
# current app facts (26 Phono-Semantic Families, 151,023-entry FTS5 dictionary,
# 11 graded stories, bottom nav labels Home / Read / Search / Review / Share).
# Legacy rc3_* names are fallback-only and require --allow-legacy-capture-names.
SPECS: tuple[ShotSpec, ...] = (
    ShotSpec(
        "capture_01_home.png",
        "rc3_01_home.png",
        "01_line_home_dark.png",
        "Home tab, Night Market dark theme, 5 City Lines visible",
        "Home · 5 City Lines · Night Market",
        "Real Cantonese & Mandarin",
        "Home · Read · Search · Review · Share — zero accounts",
        False,
        110,
        56,
    ),
    ShotSpec(
        "capture_02_search.png",
        "rc3_02_search.png",
        "02_dictionary_fts5.png",
        "Search tab with dictionary results visible (keyboard dismissed)",
        "Search · Offline Dictionary",
        "151,023-Entry FTS5 Search",
        "Hanzi, Jyutping, Pinyin & English — no network",
        False,
        110,
        56,
    ),
    ShotSpec(
        "capture_03_bridge_chat.png",
        "rc3_03_chat_light.png",
        "03_bridge_chat_light.png",
        "Bridge lesson chat, Paper Tea light theme, comparison visible",
        "Bridge Chat · Paper Tea",
        "Lesson Chat & Tone Contours",
        "Compare Cantonese & Mandarin in 1 tap",
        True,
        110,
        56,
    ),
    ShotSpec(
        "capture_04_read.png",
        "rc3_04_read_light.png",
        "04_pocket_cinema.png",
        "Read tab / Pocket Cinema story with ruby annotations, Paper Tea light theme",
        "Read · Pocket Cinema",
        "11 Graded 5-City Stories",
        "Easy / Mid / Challenging · ruby script & audio",
        True,
        110,
        56,
    ),
    ShotSpec(
        "capture_05_xray.png",
        "rc3_05_xray.png",
        "05_xray_lab.png",
        "X-Ray Character Lab detail with etymology badge and trace pad",
        "X-Ray Character Lab",
        "26 Phono-Semantic Families",
        "Real Etymology badges + stroke trace pad",
        False,
        110,
        56,
    ),
    ShotSpec(
        "capture_06_toneduel.png",
        "rc3_06_toneduel.png",
        "06_tone_duel.png",
        "Tone Duel Cantonese 6-tone drill screen",
        "6-Tone Cantonese Duel",
        "Train Every Tone Contour",
        "Quiet Mode ready · offline on-device drills",
        False,
        110,
        56,
    ),
    ShotSpec(
        "capture_07_companion.png",
        "rc3_07_companion.png",
        "07_companion_pass.png",
        "Jade Companion / Companion Pass screen with vinyl companion or stamps",
        "Jade Companion",
        "Calm, Anti-Grind Mastery",
        "Vinyl companions, Passport Stamps & badges",
        False,
        110,
        56,
    ),
    ShotSpec(
        "capture_08_bridge_cards.png",
        "rc3_08_tribridge.png",
        "08_bridge_cards.png",
        "Share tab with Tri-Bridge share-card preview (HK · Mainland · Taiwan)",
        "Share · Tri-Bridge Cards",
        "HK · Mainland · Taiwan",
        "Export crisp PNG cards · 100% offline",
        False,
        110,
        56,
    ),
)


def capture_mapping_text() -> str:
    """Human-readable required capture mapping for --help and error output."""
    width = max(len(s.capture) for s in SPECS)
    out_width = max(len(f"screenshots/{s.output}") for s in SPECS)
    lines = []
    for s in SPECS:
        lines.append(
            f"  {s.capture:<{width}}  ->  {f'screenshots/{s.output}':<{out_width}}  {s.screen}"
        )
    return "\n".join(lines)


def load_font(candidates: list[str], size: int) -> ImageFont.FreeTypeFont:
    for path in candidates:
        p = Path(path)
        if p.exists():
            return ImageFont.truetype(str(p), size)
    return ImageFont.load_default()


def font_latin(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    if bold:
        return load_font([
            r"C:\Windows\Fonts\segoeuib.ttf",
            "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
        ], size)
    return load_font([
        r"C:\Windows\Fonts\segoeui.ttf",
        "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
    ], size)


def font_cjk(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    if bold:
        return load_font([
            r"C:\Windows\Fonts\msyhbd.ttc",
            r"C:\Windows\Fonts\msyh.ttc",
        ], size)
    return load_font([
        r"C:\Windows\Fonts\msyh.ttc",
        r"C:\Windows\Fonts\segoeuib.ttf",
    ], size)


def round_mask(size: tuple[int, int], radius: int) -> Image.Image:
    w, h = size
    scale = 2
    m = Image.new("L", (w * scale, h * scale), 0)
    d = ImageDraw.Draw(m)
    d.rounded_rectangle((0, 0, w * scale - 1, h * scale - 1), radius=radius * scale, fill=255)
    return m.resize((w, h), Image.Resampling.LANCZOS)


def build_icon() -> None:
    src = Image.open(ICON_SRC).convert("RGB")
    icon = src.resize(ICON_SIZE, Image.Resampling.LANCZOS)
    icon.save(OUT_DIR / "icon_512x512.png", format="PNG", optimize=True)
    print("Wrote icon_512x512.png")


def build_feature_graphic() -> None:
    W, H = FEATURE_SIZE
    img = Image.new("RGB", (W, H), DARK_BG)
    draw = ImageDraw.Draw(img)

    # Subtle transit-line geometric motif on right side
    line_color = (34, 48, 49)
    draw.line([(680, 0), (880, 500)], fill=line_color, width=6)
    draw.line([(760, 0), (960, 500)], fill=(38, 35, 30), width=4)
    draw.line([(0, 420), (1024, 420)], fill=(32, 36, 44), width=2)
    draw.line([(56, 420), (620, 420)], fill=JADE, width=4)
    for x, fill in [(120, JADE), (280, JADE), (440, AMBER), (600, DARK_SURFACE)]:
        draw.ellipse((x - 9, 411, x + 9, 429), fill=fill, outline=JADE if fill != AMBER else AMBER, width=3)

    # Right decorative miniature route-card motif
    card = (748, 92, 964, 384)
    draw.rounded_rectangle(card, radius=24, fill=DARK_SURFACE, outline=DARK_BORDER, width=2)
    draw.rounded_rectangle((776, 124, 844, 154), radius=15, fill=JADE_SOFT)
    draw.text((810, 139), "HK", fill=JADE, font=font_latin(16, bold=True), anchor="mm")
    draw.rounded_rectangle((856, 124, 924, 154), radius=15, fill=AMBER_SOFT)
    draw.text((890, 139), "CN", fill=AMBER, font=font_latin(16, bold=True), anchor="mm")

    draw.text((776, 174), "凍檸茶", fill=DARK_TEXT, font=font_cjk(40, bold=True))
    draw.text((776, 226), "dung3 ling4 caa4", fill=JADE, font=font_latin(17, bold=False))
    draw.line([(776, 266), (936, 266)], fill=DARK_BORDER, width=2)
    draw.text((776, 286), "冰柠檬茶", fill=DARK_TEXT, font=font_cjk(30, bold=True))
    draw.text((776, 326), "bīng níngméngchá", fill=AMBER, font=font_latin(15, bold=False))

    # App icon badge (exact jade mark bbox so there is no dark halo)
    src = Image.open(ICON_SRC).convert("RGB")
    badge_img = src.crop((267, 266, 758, 758)).resize((112, 112), Image.Resampling.LANCZOS)
    mask = round_mask((112, 112), 26)
    img.paste(badge_img, (64, 96), mask)

    # Title & CJK wordmark
    draw.text((198, 98), "JadePass", fill=DARK_TEXT, font=font_latin(58, bold=True))
    draw.text((466, 116), "玉通", fill=JADE, font=font_cjk(38, bold=True))
    draw.text((200, 172), "Cantonese & Mandarin Bridge", fill=DARK_MUTED, font=font_latin(23, bold=False))

    # Main value prop
    draw.text((64, 246), "Real spoken Cantonese & Mandarin —", fill=DARK_TEXT, font=font_latin(28, bold=True))
    draw.text((64, 286), "individually or side by side, 100% offline.", fill=DARK_MUTED, font=font_latin(24, bold=False))

    # Feature pills
    pills = [
        ("151K FTS5 Dictionary", JADE_SOFT, JADE),
        ("FSRS-6 Review", AMBER_SOFT, AMBER),
        ("Zero Ads · Offline", (36, 40, 49), DARK_TEXT),
    ]
    px = 64
    pfont = font_latin(17, bold=True)
    for label, bg, fg in pills:
        bbox = draw.textbbox((0, 0), label, font=pfont)
        pw = (bbox[2] - bbox[0]) + 34
        draw.rounded_rectangle((px, 344, px + pw, 386), radius=21, fill=bg, outline=DARK_BORDER if bg == (36, 40, 49) else bg, width=1)
        draw.text((px + pw / 2, 365), label, fill=fg, font=pfont, anchor="mm")
        px += pw + 12

    img.save(OUT_DIR / "feature_graphic_1024x500.png", format="PNG", optimize=True)
    print("Wrote feature_graphic_1024x500.png")


def build_framed_screenshot(
    src_path: Path,
    out_path: Path,
    badge: str,
    headline: str,
    subtitle: str,
    light_theme: bool = False,
    crop_top_px: int = 110,
    crop_bottom_px: int = 56,
) -> None:
    W, H = SHOT_SIZE
    bg = LIGHT_BG if light_theme else DARK_BG
    surface = LIGHT_SURFACE if light_theme else DARK_SURFACE
    border = LIGHT_BORDER if light_theme else DARK_BORDER
    text_col = LIGHT_TEXT if light_theme else DARK_TEXT
    muted_col = LIGHT_MUTED if light_theme else DARK_MUTED
    accent = LIGHT_JADE if light_theme else JADE
    badge_bg = (224, 238, 232) if light_theme else JADE_SOFT

    canvas = Image.new("RGB", (W, H), bg)
    draw = ImageDraw.Draw(canvas)

    # Top badge pill
    bfont = font_latin(24, bold=True)
    bb = draw.textbbox((0, 0), badge.upper(), font=bfont)
    bw = (bb[2] - bb[0]) + 44
    bx = (W - bw) // 2
    draw.rounded_rectangle((bx, 68, bx + bw, 118), radius=25, fill=badge_bg)
    draw.text((bx + 22, 77), badge.upper(), fill=accent, font=bfont)

    # Centered headline & subtitle
    hfont = font_latin(52, bold=True)
    sfont = font_latin(29, bold=False)
    hb = draw.textbbox((0, 0), headline, font=hfont)
    draw.text(((W - (hb[2] - hb[0])) // 2, 138), headline, fill=text_col, font=hfont)
    sb = draw.textbbox((0, 0), subtitle, font=sfont)
    draw.text(((W - (sb[2] - sb[0])) // 2, 208), subtitle, fill=muted_col, font=sfont)

    # Crop status bar & gesture pill if requested for spotless store framing
    shot = Image.open(src_path).convert("RGB")
    sw, sh = shot.size
    shot = shot.crop((0, crop_top_px, sw, sh - crop_bottom_px))

    # Fit inside phone frame area
    max_w, max_h = 748, 1560
    scale = min(max_w / shot.width, max_h / shot.height)
    rw, rh = int(round(shot.width * scale)), int(round(shot.height * scale))
    shot_resized = shot.resize((rw, rh), Image.Resampling.LANCZOS)

    fx = (W - rw) // 2
    fy = 290

    # Subtle outer bezel & border
    bezel = 14
    draw.rounded_rectangle(
        (fx - bezel, fy - bezel, fx + rw + bezel, fy + rh + bezel),
        radius=52,
        fill=surface if light_theme else (14, 16, 20),
        outline=border,
        width=3,
    )
    mask = round_mask((rw, rh), 40)
    canvas.paste(shot_resized, (fx, fy), mask)

    canvas.save(out_path, format="PNG", optimize=True)
    print(f"Wrote {out_path.name}")


def verify_play_asset(path: Path, expected_size: tuple[int, int]) -> list[str]:
    """Verify a written asset meets Google Play requirements. Returns problems."""
    problems: list[str] = []
    if not path.is_file():
        return [f"{path}: file was not written"]
    try:
        with Image.open(path) as im:
            fmt = im.format
            mode = im.mode
            size = im.size
            has_alpha = ("A" in im.getbands()) or ("transparency" in im.info)
    except Exception as exc:  # noqa: BLE001 - report any decode failure clearly
        return [f"{path}: cannot re-open written asset: {exc}"]
    if fmt != "PNG":
        problems.append(f"{path}: format is {fmt}, expected PNG")
    if size != expected_size:
        problems.append(f"{path}: size is {size[0]}x{size[1]}, expected {expected_size[0]}x{expected_size[1]}")
    if mode != "RGB":
        problems.append(f"{path}: mode is {mode}, expected RGB")
    if has_alpha:
        problems.append(f"{path}: has alpha/transparency, Play requires opaque RGB")
    return problems


def print_asset_summary(paths: list[tuple[Path, tuple[int, int]]]) -> None:
    rows: list[tuple[str, str, str, str, str]] = []
    for path, _expected_size in paths:
        with Image.open(path) as im:
            size = im.size
            mode = im.mode
            has_alpha = ("A" in im.getbands()) or ("transparency" in im.info)
        try:
            label = path.relative_to(ROOT).as_posix()
        except ValueError:
            label = str(path)
        rows.append((
            label,
            f"{size[0]}x{size[1]}",
            mode,
            "yes" if has_alpha else "no",
            f"{path.stat().st_size:,}",
        ))
    width = max(len(r[0]) for r in rows)
    print("\nPlay asset verification summary:")
    print(f"  {'asset':<{width}}  {'dimensions':<11}  {'mode':<4}  {'alpha':<5}  {'bytes':>9}  status")
    for label, dims, mode, alpha, nbytes in rows:
        print(f"  {label:<{width}}  {dims:<11}  {mode:<4}  {alpha:<5}  {nbytes:>9}  OK")


def resolve_captures(
    cap_dir: Path, allow_legacy: bool
) -> tuple[list[tuple[ShotSpec, Path]], list[tuple[ShotSpec, Path]], list[tuple[ShotSpec, Path]]]:
    """Return (resolved, missing, legacy_used) capture lists."""
    resolved: list[tuple[ShotSpec, Path]] = []
    missing: list[tuple[ShotSpec, Path]] = []
    legacy_used: list[tuple[ShotSpec, Path]] = []
    dir_exists = cap_dir.is_dir()
    for spec in SPECS:
        neutral = cap_dir / spec.capture
        if dir_exists and neutral.is_file():
            resolved.append((spec, neutral))
            continue
        if allow_legacy and dir_exists:
            legacy = cap_dir / spec.legacy_capture
            if legacy.is_file():
                resolved.append((spec, legacy))
                legacy_used.append((spec, legacy))
                continue
        missing.append((spec, neutral))
    return resolved, missing, legacy_used


def main() -> int:
    parser = argparse.ArgumentParser(
        description=(
            "Build JadePass Google Play assets into docs/play_store/: "
            "icon_512x512.png, feature_graphic_1024x500.png, and 8 framed "
            "1080x1920 screenshots in docs/play_store/screenshots/."
        ),
        epilog=(
            "REQUIRED CAPTURE FILES (candidate-neutral names, in --captures directory):\n"
            + capture_mapping_text()
            + "\n\nLegacy rc3_* capture filenames are accepted only as a fallback when "
            "--allow-legacy-capture-names is explicitly passed.\n\n"
            "Exit codes: 0 all requested assets written and verified; "
            "1 missing captures (without --allow-partial), unreadable inputs, or failed verification."
        ),
        formatter_class=argparse.RawDescriptionHelpFormatter,
    )
    parser.add_argument(
        "--captures",
        required=True,
        help="Directory containing the 8 emulator QA PNG screenshots (see required names below)",
    )
    parser.add_argument(
        "--allow-partial",
        action="store_true",
        help="Skip missing captures instead of exiting non-zero (present captures are still built)",
    )
    parser.add_argument(
        "--allow-legacy-capture-names",
        action="store_true",
        help=(
            "Fallback to legacy rc3_* capture filenames (rc3_01_home.png, ...) when a "
            "neutral capture_NN_*.png file is missing. Off by default; never required."
        ),
    )
    args = parser.parse_args()
    cap = Path(args.captures)

    resolved, missing, legacy_used = resolve_captures(
        cap, args.allow_legacy_capture_names
    )

    if legacy_used:
        print("NOTICE: using legacy rc3_* capture fallback (--allow-legacy-capture-names):")
        for spec, legacy in legacy_used:
            print(f"  {legacy.name}  ->  {spec.capture}")

    if missing and not args.allow_partial:
        print(f"ERROR: missing {len(missing)} of {len(SPECS)} required capture file(s) in {cap}:")
        for spec, expected in missing:
            print(f"  - {expected.name}  ({spec.screen})")
        print("\nRequired capture mapping:")
        print(capture_mapping_text())
        if not cap.is_dir():
            print(f"\nERROR: captures directory does not exist: {cap}")
        print(
            "\nCapture all screens on the emulator with the exact neutral names above, "
            "pass a corrected --captures directory, or pass --allow-partial to skip missing captures."
        )
        return 1

    if missing:
        print(f"WARNING: --allow-partial: skipping {len(missing)} missing capture(s):")
        for spec, expected in missing:
            print(f"  - {expected.name}  ({spec.screen})")

    if not ICON_SRC.is_file():
        print(f"ERROR: icon source image missing: {ICON_SRC}")
        return 1

    # Validate all present captures before writing anything so a corrupt file fails clearly.
    unreadable: list[str] = []
    for spec, src_file in resolved:
        try:
            with Image.open(src_file) as im:
                im.verify()
        except Exception as exc:  # noqa: BLE001 - report any image decode failure
            unreadable.append(f"  - {src_file.name}: {exc}")
    if unreadable:
        print("ERROR: unreadable capture image(s):")
        print("\n".join(unreadable))
        return 1

    if not cap.is_dir() and not resolved:
        print(f"NOTE: captures directory does not exist ({cap}); only icon and feature graphic will be built.")

    OUT_DIR.mkdir(parents=True, exist_ok=True)
    SHOTS_DIR.mkdir(parents=True, exist_ok=True)

    build_icon()
    build_feature_graphic()

    for spec, src_file in resolved:
        build_framed_screenshot(
            src_file,
            SHOTS_DIR / spec.output,
            spec.badge,
            spec.headline,
            spec.subtitle,
            spec.light_theme,
            spec.crop_top_px,
            spec.crop_bottom_px,
        )

    # Verify every asset written in this run (Play: PNG, exact size, RGB, no alpha).
    to_verify: list[tuple[Path, tuple[int, int]]] = [
        (OUT_DIR / "icon_512x512.png", ICON_SIZE),
        (OUT_DIR / "feature_graphic_1024x500.png", FEATURE_SIZE),
    ]
    for spec, _src_file in resolved:
        to_verify.append((SHOTS_DIR / spec.output, SHOT_SIZE))

    problems: list[str] = []
    for path, expected_size in to_verify:
        problems.extend(verify_play_asset(path, expected_size))

    if problems:
        print("\nERROR: Play asset verification failed:")
        for problem in problems:
            print(f"  - {problem}")
        return 1

    print_asset_summary(to_verify)
    print(
        f"\nSummary: {len(to_verify)} asset(s) written and verified "
        f"({len(resolved)}/8 screenshots, icon {ICON_SIZE[0]}x{ICON_SIZE[1]} RGB, "
        f"feature graphic {FEATURE_SIZE[0]}x{FEATURE_SIZE[1]} RGB; 1080x1920 screenshots, "
        f"no alpha). Output: {OUT_DIR}"
    )
    if missing:
        print(f"Skipped {len(missing)} missing capture(s) due to --allow-partial: "
              + ", ".join(expected.name for _spec, expected in missing))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
