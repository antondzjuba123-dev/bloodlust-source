"""Rebuilds the fonts, font definitions and mod icon in src/main/resources/assets/bloodlust.

You only need this if you want to change the fonts or icons. The results are already in the project.

    pip install fonttools pillow
    python tools/build_assets.py <Inter-Medium.ttf> <Inter-SemiBold.ttf> <Inter LICENSE.txt> <lucide.ttf> <Lucide LICENSE>

Inter:  https://github.com/rsms/inter/releases   (SIL Open Font License 1.1)
Lucide: https://www.npmjs.com/package/lucide-static   (ISC)
"""
import json
import shutil
import sys
from pathlib import Path

from fontTools import subset
from fontTools.ttLib import TTFont
from PIL import Image, ImageDraw, ImageFont

ASSETS = Path(__file__).resolve().parent.parent / "src" / "main" / "resources" / "assets" / "bloodlust"

# Must match Canvas.MIN_SCALE, MAX_SCALE and the sizes in TextStyle.java.
SCALES = [n / 2 for n in range(2, 17)]
SIZES = {"medium": (8, 10), "semibold": (8, 10, 14), "icons": (10, 12, 20)}

TEXT_RANGES = [(0x20, 0x7E), (0xA0, 0x17F), (0x370, 0x3FF), (0x400, 0x4FF), (0x2010, 0x2027), (0x2030, 0x203A)]
# Must match Icon.java.
ICONS = {
    # The menu itself
    "swords": 0xE2B4, "wind": 0xE1B0, "user-round": 0xE468, "earth": 0xE1F3, "eye": 0xE0BA, "eye-off": 0xE0BB,
    "zap": 0xE1B4, "map-pinned": 0xE53D, "palette": 0xE1DD, "search": 0xE151, "x": 0xE1B2, "sunset": 0xE17A,
    "crosshair": 0xE0AC, "plus": 0xE13D, "trash-2": 0xE18E, "check": 0xE06C, "skull": 0xE221, "triangle-alert": 0xE193,
    "wifi": 0xE1AE, "star": 0xE176, "users": 0xE1A4, "user-plus": 0xE1A2, "folder-open": 0xE247, "save": 0xE14D,
    "copy": 0xE09E, "download": 0xE0B2, "move": 0xE121, "settings": 0xE154, "layout-grid": 0xE0FF,
    "arrow-left": 0xE048, "panels-top-left": 0xE12C, "sliders-horizontal": 0xE29A,
    # Combat
    "sword": 0xE2B3, "target": 0xE180, "mouse-pointer-click": 0xE120, "axe": 0xE050, "shirt": 0xE1CA,
    "heart-pulse": 0xE36E, "anvil": 0xE580, "bow-arrow": 0xE65E, "locate": 0xE1DA, "mouse": 0xE28E, "sparkles": 0xE412,
    "timer": 0xE1E0, "shield-check": 0xE1FF, "shield-off": 0xE15A, "arrow-up-right": 0xE04D, "test-tube": 0xE405,
    "scan": 0xE257, "orbit": 0xE3E7, "repeat": 0xE146, "diamond": 0xE2D2, "bomb": 0xE2FF,
    # Movement
    "feather": 0xE0BE, "gauge": 0xE1BF, "rabbit": 0xE4F6, "footprints": 0xE3B9, "chevrons-up": 0xE074,
    "arrow-big-up": 0xE1E4, "bug": 0xE20C, "wind-arrow-down": 0xE631, "fence": 0xE582, "snail": 0xE4F8,
    "backpack": 0xE2C8, "move-up-right": 0xE493, "redo-dot": 0xE450, "arrow-big-up-dash": 0xE420, "rocket": 0xE286,
    "chevrons-right": 0xE073, "umbrella": 0xE199, "waves-ladder": 0xE63B, "fish-symbol": 0xE4F4, "move-horizontal": 0xE1C6,
    "door-open": 0xE3D6, "hourglass": 0xE296, "octagon-pause": 0xE21B, "ship": 0xE3BA, "hand": 0xE1D7,
    # Player
    "waves": 0xE283, "utensils": 0xE2F6, "ruler": 0xE14B, "refresh-cw": 0xE145, "fish": 0xE3A6, "package-open": 0xE2CC,
    "rotate-ccw": 0xE148, "coffee": 0xE096, "arrow-down-wide-narrow": 0xE047, "log-out": 0xE10E,
    "wrench": 0xE1B1, "heart-handshake": 0xE2D7, "graduation-cap": 0xE234, "grab": 0xE1E6, "anchor": 0xE03F,
    "drumstick": 0xE25B, "construction": 0xE3B4,
    # World
    "gem": 0xE242, "package": 0xE129, "user-round-search": 0xE578, "navigation-2": 0xE124, "lightbulb": 0xE1C2,
    "map-pin": 0xE111, "blocks": 0xE4FA, "pickaxe": 0xE5C6, "hammer": 0xE0EC, "layers": 0xE529,
    "waypoints": 0xE542, "wheat": 0xE39E, "tornado": 0xE218, "shovel": 0xE15D, "droplets": 0xE0B5, "wand-sparkles": 0xE357,
    "box": 0xE061, "arrow-down-to-line": 0xE455, "brick-wall": 0xE581, "square-dashed": 0xE1CB, "building-2": 0xE290,
    # Visuals
    "info": 0xE0F9, "shield-half": 0xE517, "sun": 0xE178, "zoom-in": 0xE1B6, "cloud-off": 0xE08D, "tag": 0xE17F,
    "ghost": 0xE20E, "route": 0xE53E, "spline": 0xE38B, "video": 0xE1A5,
    "flask-conical": 0xE0D5, "keyboard": 0xE284, "radar": 0xE497, "clock": 0xE087, "undo-2": 0xE2A1,
    "bone": 0xE358, "ban": 0xE051, "type": 0xE198, "chart-line": 0xE2A5, "film": 0xE0D0, "cone": 0xE523, "flag": 0xE0D1,
    "party-popper": 0xE343, "activity": 0xE038, "cloud-rain": 0xE08E, "rainbow": 0xE4C2, "cpu": 0xE0A9,
    # Online
    "plug-zap": 0xE45C, "quote": 0xE239, "trophy": 0xE373, "users-round": 0xE46E, "user-check": 0xE1A0, "wifi-off": 0xE1AF,
    "terminal": 0xE181, "gamepad-2": 0xE0DF,
}


def make_subset(source: Path, target: Path, codepoints) -> None:
    options = subset.Options()
    options.layout_features = []
    options.hinting = False
    options.name_IDs = [0, 1, 2, 13, 14]
    font = TTFont(source)
    for table in ("GSUB", "GPOS", "GDEF"):  # Minecraft ignores these, and Lucide ships a broken GSUB
        if table in font:
            del font[table]
    subsetter = subset.Subsetter(options)
    subsetter.populate(unicodes=codepoints)
    subsetter.subset(font)
    target.parent.mkdir(parents=True, exist_ok=True)
    font.save(target)
    print(f"{target.name}: {target.stat().st_size // 1024} KB, {len(font.getBestCmap())} characters")


def write_definitions() -> None:
    folder = ASSETS / "font"
    for old in folder.glob("*.json"):
        old.unlink()
    for face, sizes in SIZES.items():
        for px in sorted({int(size * scale) for size in sizes for scale in SCALES}):
            definition = {"providers": [{"type": "ttf", "file": f"bloodlust:{face}.ttf", "size": px, "oversample": 1}]}
            (folder / f"{face}_{px}.json").write_text(json.dumps(definition), encoding="utf-8")
    print(f"{len(list(folder.glob('*.json')))} font definitions")


def draw_icon(icon_font: Path) -> None:
    size, big = 128, 512
    tile = Image.new("RGBA", (big, big))
    start, end = (157, 92, 255), (63, 224, 232)
    for y in range(big):
        for x in range(0, big):
            t = (x + y) / (2 * big - 2)
            tile.putpixel((x, y), tuple(round(a + (b - a) * t) for a, b in zip(start, end)) + (255,))
    mask = Image.new("L", (big, big))
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, big - 1, big - 1), radius=120, fill=255)
    tile.putalpha(mask)
    ImageDraw.Draw(tile).text((big / 2, big / 2), chr(ICONS["sunset"]), font=ImageFont.truetype(str(icon_font), 330),
                              fill=(20, 16, 31, 255), anchor="mm")
    tile.resize((size, size), Image.LANCZOS).save(ASSETS / "icon.png")


def main() -> None:
    medium, semibold, inter_license, lucide, lucide_license = (Path(p) for p in sys.argv[1:6])
    text = [c for a, b in TEXT_RANGES for c in range(a, b + 1)]
    fonts = ASSETS / "font"
    make_subset(medium, fonts / "medium.ttf", text)
    make_subset(semibold, fonts / "semibold.ttf", text)
    make_subset(lucide, fonts / "icons.ttf", ICONS.values())
    write_definitions()
    draw_icon(fonts / "icons.ttf")

    licenses = ASSETS / "licenses"
    licenses.mkdir(exist_ok=True)
    shutil.copyfile(inter_license, licenses / "Inter-OFL.txt")
    shutil.copyfile(lucide_license, licenses / "Lucide-ISC.txt")

    for name in ("medium", "icons"):
        font = TTFont(fonts / f"{name}.ttf")
        glyphs, cmap, em = font["glyf"], font.getBestCmap(), font["head"].unitsPerEm
        sample = ["H", "x"] if name == "medium" else [chr(c) for c in ICONS.values()]
        for char in sample:
            glyph = glyphs[cmap[ord(char)]]
            print(f"  {name} U+{ord(char):04X} y {glyph.yMin / em:.3f}..{glyph.yMax / em:.3f} "
                  f"x {glyph.xMin / em:.3f}..{glyph.xMax / em:.3f} advance {font['hmtx'][cmap[ord(char)]][0] / em:.3f}")


if __name__ == "__main__":
    main()
