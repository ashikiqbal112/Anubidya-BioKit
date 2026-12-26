#!/usr/bin/env python3
"""Draws the BioKit flask icon at every size Android and Windows need."""
import pathlib
from PIL import Image, ImageDraw
root = pathlib.Path(__file__).parent.parent
S = 1024
VIOLET, WHITE, PINK = (75, 42, 133, 255), (255, 255, 255, 255), (233, 93, 143, 255)

def flask(scale=1.0):
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    p = lambda x, y: (S / 2 + (x - S / 2) * scale, S / 2 + (y - S / 2) * scale)
    body = [p(432, 230), p(592, 230), p(592, 440), p(790, 770), p(740, 820), p(284, 820), p(234, 770), p(432, 440)]
    d.polygon(body, fill=WHITE)
    d.polygon([p(360, 610), p(664, 610), p(752, 760), p(726, 784), p(298, 784), p(272, 760)], fill=PINK)
    d.rounded_rectangle([p(392, 190), p(632, 256)], radius=30 * scale, fill=WHITE)
    for x, y, r in [(455, 690, 34), (560, 730, 24), (540, 540, 26), (500, 450, 16)]:
        d.ellipse([p(x - r, y - r), p(x + r, y + r)], fill=WHITE if y > 610 else PINK)
    return im

full = Image.new("RGBA", (S, S), (0, 0, 0, 0))
ImageDraw.Draw(full).rounded_rectangle([0, 0, S - 1, S - 1], radius=220, fill=VIOLET)
full.alpha_composite(flask())
full.save(root / "icon/icon.png")
full.save(root / "windows/icon.ico", sizes=[(n, n) for n in (16, 24, 32, 48, 64, 128, 256)])
fore = flask(0.68)
for name, k in [("mdpi", 1), ("hdpi", 1.5), ("xhdpi", 2), ("xxhdpi", 3), ("xxxhdpi", 4)]:
    out = root / f"android/res/mipmap-{name}"
    out.mkdir(parents=True, exist_ok=True)
    full.resize((int(48 * k),) * 2, Image.LANCZOS).save(out / "ic_launcher.png")
    fore.resize((int(108 * k),) * 2, Image.LANCZOS).save(out / "ic_foreground.png")
