#!/usr/bin/env python3
"""
Generate Google Play Store visual assets for JadePass (玉通) into docs/play_store/:
  - icon_512x512.png (RGB, 512x512, zero transparency)
  - feature_graphic_1024x500.png (RGB, 1024x500)
  - screenshots/01..08_*.png (RGB, 1080x1920 9:16 framed store screenshots)

Run:
  python tools/build_store_assets.py --captures <path-to-emulator-screenshots-dir>
"""

from __future__ import annotations

import argparse
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
ICON_SRC = ROOT / "docs" / "jadepass_icon_v2.jpg"
OUT_DIR = ROOT / "docs" / "play_store"
SHOTS_DIR = OUT_DIR / "screenshots"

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
    icon = src.resize((512, 512), Image.Resampling.LANCZOS)
    icon.save(OUT_DIR / "icon_512x512.png", format="PNG", optimize=True)
    print("Wrote icon_512x512.png")


def build_feature_graphic() -> None:
    W, H = 1024, 500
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
    W, H = 1080, 1920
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


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--captures", required=True, help="Directory containing emulator QA PNG screenshots")
    parser.add_argument("--allow-partial", action="store_true", help="Skip missing captures instead of failing")
    args = parser.parse_args()
    cap = Path(args.captures)

    OUT_DIR.mkdir(parents=True, exist_ok=True)
    SHOTS_DIR.mkdir(parents=True, exist_ok=True)

    build_icon()
    build_feature_graphic()

    specs = [
        ("rc3_01_home.png", "01_line_home_dark.png", "5 City Lines · Night Market", "Real Cantonese & Mandarin", "HK, GZ, Beijing, Taipei & Slang · zero accounts", False, 110, 56),
        ("rc3_02_search.png", "02_dictionary_fts5.png", "Offline Dictionary", "151,023-Entry FTS5 Search", "Hanzi, Jyutping, Pinyin & English — no network", False, 110, 56),
        ("rc3_03_chat_light.png", "03_bridge_chat_light.png", "Paper Tea · Bridge Mode", "Live Chat & Tone Contours", "Compare Cantonese & Mandarin in 1 tap", True, 110, 56),
        ("rc3_04_read_light.png", "04_pocket_cinema.png", "Pocket Cinema", "Graded 5-City Stories", "Easy / Mid / Challenging · ruby script & audio", True, 110, 56),
        ("rc3_05_xray.png", "05_xray_lab.png", "X-Ray Character Lab", "16 Phono-Semantic Families", "Real etymology badges + stroke trace pad", False, 110, 56),
        ("rc3_06_toneduel.png", "06_tone_duel.png", "6-Tone Cantonese Duel", "Train Every Tone Contour", "Quiet Mode ready · offline on-device drills", False, 110, 56),
        ("rc3_07_companion.png", "07_companion_pass.png", "Jade Companion", "Calm, Anti-Grind Mastery", "Vinyl companions, badges & style locker", False, 110, 56),
        ("rc3_08_tribridge.png", "08_bridge_cards.png", "Tri-Bridge Share Cards", "HK · Mainland · Taiwan", "Export crisp PNG cards · 100% offline", False, 110, 56),
    ]

    missing = 0
    for src_name, dst_name, badge, headline, sub, light, ct, cb in specs:
        src_file = cap / src_name
        if not src_file.exists():
            print(f"ERROR: Missing {src_file}")
            missing += 1
            continue
        build_framed_screenshot(src_file, SHOTS_DIR / dst_name, badge, headline, sub, light, ct, cb)

    if missing and not args.allow_partial:
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
