"""Generate original Sappadu Story icons (iOS AppIcon set, Android mipmaps, README icon).

Draws a steaming bowl on an orange-red gradient with PIL. Run from repo root:
    python3 tools/make_icons.py
"""
import json
import os

from PIL import Image, ImageDraw


def make_icon(size):
    img = Image.new("RGB", (size, size), (194, 60, 12))
    px = img.load()
    top = (107, 26, 6)
    mid = (194, 60, 12)
    bottom = (232, 122, 31)
    for y in range(size):
        t = y / max(size - 1, 1)
        if t < 0.5:
            c = tuple(int(top[i] + (mid[i] - top[i]) * (t * 2)) for i in range(3))
        else:
            c = tuple(int(mid[i] + (bottom[i] - mid[i]) * ((t - 0.5) * 2)) for i in range(3))
        for x in range(size):
            px[x, y] = c
    d = ImageDraw.Draw(img, "RGBA")
    s = size / 1024.0
    # steam curves
    for cx, h in [(380, 300), (512, 360), (644, 300)]:
        x0, y0 = cx * s, 400 * s
        w = 26 * s
        for i in range(int(h * s)):
            t = i / max(h * s, 1)
            x = x0 + 34 * s * (1 if int(t * 3) % 2 == 0 else -1) * (t ** 1.5) * (1 - t) * 3
            y = y0 - i
            d.ellipse([x - w / 2, y - w / 2, x + w / 2, y + w / 2], fill=(255, 255, 255, 235))
    # bowl body
    d.pieslice([212 * s, 430 * s, 812 * s, 900 * s], start=0, end=180, fill=(255, 255, 255))
    d.rectangle([212 * s, 430 * s, 812 * s, 560 * s], fill=(255, 255, 255))
    # soup surface
    d.ellipse([212 * s, 500 * s, 812 * s, 600 * s], fill=(255, 176, 66))
    # tomato + curry leaf accents on soup
    d.ellipse([360 * s, 520 * s, 440 * s, 580 * s], fill=(220, 38, 38))
    d.ellipse([590 * s, 525 * s, 665 * s, 575 * s], fill=(34, 150, 60))
    # base stand
    d.rectangle([392 * s, 820 * s, 632 * s, 870 * s], fill=(255, 255, 255))
    return img


def main():
    base = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    icon1024 = make_icon(1024)
    icon1024.save(os.path.join(base, "icon-1024.png"))

    ios_dir = os.path.join(base, "Assets.xcassets", "AppIcon.appiconset")
    os.makedirs(ios_dir, exist_ok=True)
    sizes = [
        ("20x20", 1, 20), ("20x20", 2, 40), ("20x20", 3, 60),
        ("29x29", 1, 29), ("29x29", 2, 58), ("29x29", 3, 87),
        ("40x40", 1, 40), ("40x40", 2, 80), ("40x40", 3, 120),
        ("60x60", 2, 120), ("60x60", 3, 180),
        ("1024x1024", 1, 1024),
    ]
    images = []
    for point, scale, pixels in sizes:
        if pixels == 1024:
            icon1024.save(os.path.join(ios_dir, "AppIcon-1024.png"))
            fname = "AppIcon-1024.png"
        else:
            fname = f"AppIcon-{pixels}.png"
            make_icon(pixels).save(os.path.join(ios_dir, fname))
        images.append({
            "filename": fname,
            "idiom": "iphone",
            "scale": f"{scale}x",
            "size": point,
        })
    # marketing icon entry uses universal idiom in newer Xcode; keep iphone entry above
    contents = {
        "images": images,
        "info": {"author": "xcode", "version": 1},
    }
    with open(os.path.join(ios_dir, "Contents.json"), "w") as f:
        json.dump(contents, f, indent=2)
    with open(os.path.join(base, "Assets.xcassets", "Contents.json"), "w") as f:
        json.dump({"info": {"author": "xcode", "version": 1}}, f, indent=2)

    android_sizes = [("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)]
    for name, pixels in android_sizes:
        d = os.path.join(base, "android", "app", "src", "main", "res", f"mipmap-{name}")
        os.makedirs(d, exist_ok=True)
        make_icon(pixels).save(os.path.join(d, "ic_launcher.png"))
    print("icons generated")


if __name__ == "__main__":
    main()
