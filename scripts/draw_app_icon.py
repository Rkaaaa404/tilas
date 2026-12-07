"""Generates the adaptive Android launcher icon for Tilas from the Burung Pos sprite
(content/sprites/postbird.png, frame 0) with a pixel airmail stripe, plus monochrome
themed icons, vector background, adaptive-icon XMLs, and a 512x512 QA preview
(art/qa/app-icon-preview.png).

Run from the repo root: py scripts/draw_app_icon.py
"""
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
SPRITE = ROOT / "content" / "sprites" / "postbird.png"
RES = ROOT / "android" / "app" / "src" / "main" / "res"
QA_PREVIEW = ROOT / "art" / "qa" / "app-icon-preview.png"

CREAM = (244, 232, 206)
CREAM_D = (234, 220, 188)
RED = (162, 58, 53)
BLUE = (62, 106, 138)
INK = (32, 51, 61)

DENSITIES = [
    ("mdpi", 108),
    ("hdpi", 162),
    ("xhdpi", 216),
    ("xxhdpi", 324),
    ("xxxhdpi", 432),
]

BACKGROUND_XML = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="#F4E8CE"
        android:pathData="M0,0h108v108h-108z" />
    <path
        android:fillColor="#EADCBC"
        android:pathData="M54,14a40,40 0 1,0 0,80a40,40 0 1,0 0,-80z" />
</vector>
"""

ADAPTIVE_ICON_XML = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    <monochrome android:drawable="@mipmap/ic_launcher_monochrome" />
</adaptive-icon>
"""


def load_bird_frame0() -> Image.Image:
    sheet = Image.open(SPRITE).convert("RGBA")
    frame0 = sheet.crop((0, 0, 32, 32))
    bbox = frame0.getbbox()
    return frame0.crop(bbox) if bbox else frame0


def draw_foreground(bird: Image.Image, size: int) -> Image.Image:
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    dp = size / 108.0

    # Largest whole integer scale factor that keeps the bird within the central 60dp
    max_bird = int(60 * dp)
    scale = max(1, max_bird // max(bird.width, bird.height))
    bird_scaled = bird.resize(
        (bird.width * scale, bird.height * scale), Image.Resampling.NEAREST
    )

    # Center horizontally, nudged slightly up so the airmail stripe sits cleanly inside the 66dp safe zone
    bx = (size - bird_scaled.width) // 2
    by = round(50.5 * dp) - bird_scaled.height // 2
    canvas.paste(bird_scaled, (bx, by), bird_scaled)

    # Airmail stripe: ~26dp wide, ~3dp tall, drawn in whole-pixel blocks
    blk = max(1, round(dp))
    cols, rows = 26, 3
    stripe_w = cols * blk
    sx = (size - stripe_w) // 2
    sy = by + bird_scaled.height + max(blk, round(2.5 * dp))
    stripe_colors = (RED, CREAM, BLUE, CREAM)

    draw = ImageDraw.Draw(canvas)
    for r in range(rows):
        for c in range(cols):
            color = stripe_colors[((c + r) // 2) % len(stripe_colors)]
            x0 = sx + c * blk
            y0 = sy + r * blk
            draw.rectangle([x0, y0, x0 + blk - 1, y0 + blk - 1], fill=color + (255,))

    return canvas


def to_monochrome(fg: Image.Image) -> Image.Image:
    mono = Image.new("RGBA", fg.size, (0, 0, 0, 0))
    src = fg.load()
    dst = mono.load()
    w, h = fg.size
    for y in range(h):
        for x in range(w):
            a = src[x, y][3]
            if a > 0:
                dst[x, y] = (255, 255, 255, a)
    return mono


def write_preview(xxxhdpi_fg: Image.Image) -> None:
    size = 512
    bg = Image.new("RGBA", (size, size), CREAM + (255,))
    draw = ImageDraw.Draw(bg)
    r = round(40 / 108.0 * size)
    c = size // 2
    draw.ellipse([c - r, c - r, c + r, c + r], fill=CREAM_D + (255,))

    fg_scaled = xxxhdpi_fg.resize((size, size), Image.Resampling.NEAREST)
    bg.alpha_composite(fg_scaled)

    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).ellipse([0, 0, size - 1, size - 1], fill=255)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.paste(bg, (0, 0), mask)

    QA_PREVIEW.parent.mkdir(parents=True, exist_ok=True)
    out.save(QA_PREVIEW)


def main() -> None:
    bird = load_bird_frame0()
    xxxhdpi_fg = None

    for density, size in DENSITIES:
        out_dir = RES / f"mipmap-{density}"
        out_dir.mkdir(parents=True, exist_ok=True)

        fg = draw_foreground(bird, size)
        fg.save(out_dir / "ic_launcher_foreground.png")

        mono = to_monochrome(fg)
        mono.save(out_dir / "ic_launcher_monochrome.png")

        if density == "xxxhdpi":
            xxxhdpi_fg = fg

    (RES / "drawable").mkdir(parents=True, exist_ok=True)
    (RES / "drawable" / "ic_launcher_background.xml").write_text(
        BACKGROUND_XML, encoding="utf-8"
    )

    anydpi = RES / "mipmap-anydpi-v26"
    anydpi.mkdir(parents=True, exist_ok=True)
    (anydpi / "ic_launcher.xml").write_text(ADAPTIVE_ICON_XML, encoding="utf-8")
    (anydpi / "ic_launcher_round.xml").write_text(ADAPTIVE_ICON_XML, encoding="utf-8")

    if xxxhdpi_fg is not None:
        write_preview(xxxhdpi_fg)

    print("Generated adaptive launcher icons and preview:", QA_PREVIEW)


if __name__ == "__main__":
    main()
