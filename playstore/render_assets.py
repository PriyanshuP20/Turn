#!/usr/bin/env python3
"""
Render Play Store assets for TURN that match the in-app adaptive icon
(drawable/ic_launcher_foreground.xml + ic_launcher_background.xml).

Outputs:
  playstore/icon_512.png          (512x512)  Play Store app icon
  playstore/feature_graphic.png   (1024x500) Play Store feature graphic
  playstore/icon_1024.png         (1024x1024) high-res master icon
"""
from __future__ import annotations
import math
import os

from PIL import Image, ImageDraw, ImageFilter, ImageFont

# ----------------------------------------------------------------------------
# Palette (mirrors ui/theme/Color.kt)
# ----------------------------------------------------------------------------
NIGHT_CENTER = (27, 34, 71)        # #1B2247
NIGHT_MID = (18, 22, 51)           # #121633
NIGHT_EDGE = (8, 11, 28)           # #080B1C
BOARD_SURFACE = (36, 42, 69)       # #242A45
BOARD_STROKE = (75, 82, 116)       # #4B5274
GRID = (51, 58, 94)                # #333A5E
VIOLET_HI = (207, 198, 255)
VIOLET = (124, 108, 255)
VIOLET_LO = (91, 75, 212)
MINT_HI = (190, 248, 221)
MINT = (72, 224, 164)
MINT_LO = (43, 184, 136)
GOLD_HI = (255, 235, 168)
GOLD = (255, 209, 102)
GOLD_LO = (232, 176, 60)
SNOW = (245, 247, 255)
MIST = (155, 163, 204)

ROOT = os.path.dirname(os.path.abspath(__file__))
OUT = ROOT


# ----------------------------------------------------------------------------
# Helpers
# ----------------------------------------------------------------------------
def lerp(a, b, t):
    return a + (b - a) * t


def lerp_color(c1, c2, t):
    return tuple(int(round(lerp(c1[i], c2[i], t))) for i in range(3))


def radial_gradient(size, center, radius, stops):
    """stops: list of (offset, color). Returns RGBA Image."""
    cx, cy = center
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    px = img.load()
    # Precompute stop colors
    for y in range(size):
        for x in range(size):
            dx = x - cx
            dy = y - cy
            d = math.hypot(dx, dy) / radius
            if d > 1:
                d = 1.0
            # find segment
            col = stops[-1][1]
            for i in range(len(stops) - 1):
                o0, c0 = stops[i]
                o1, c1 = stops[i + 1]
                if o0 <= d <= o1:
                    lt = (d - o0) / (o1 - o0) if o1 > o0 else 0
                    col = lerp_color(c0, c1, lt)
                    break
            px[x, y] = (col[0], col[1], col[2], 255)
    return img


def ball(size, cx, cy, r, hi, mid, lo):
    """Glossy ball with radial gradient + specular highlight + soft shadow."""
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # soft shadow
    sh = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    sd = ImageDraw.Draw(sh)
    sd.ellipse([cx - r + 2, cy - r + 3, cx + r + 2, cy + r + 3], fill=(0, 0, 0, 90))
    sh = sh.filter(ImageFilter.GaussianBlur(r * 0.35))
    img.alpha_composite(sh)
    # body radial gradient (highlight upper-left)
    grad = radial_gradient(size, (cx - r * 0.35, cy - r * 0.35), r * 1.35,
                           [(0.0, hi), (0.55, mid), (1.0, lo)])
    mask = Image.new("L", (size, size), 0)
    md = ImageDraw.Draw(mask)
    md.ellipse([cx - r, cy - r, cx + r, cy + r], fill=255)
    body = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    body.paste(grad, (0, 0), mask)
    img.alpha_composite(body)
    # rim
    d.ellipse([cx - r, cy - r, cx + r, cy + r], outline=(0, 0, 0, 60), width=max(1, int(r * 0.06)))
    # specular highlight
    hr = r * 0.28
    hx, hy = cx - r * 0.38, cy - r * 0.38
    spec = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    sp = ImageDraw.Draw(spec)
    sp.ellipse([hx - hr, hy - hr, hx + hr, hy + hr], fill=(255, 255, 255, 180))
    spec = spec.filter(ImageFilter.GaussianBlur(hr * 0.6))
    img.alpha_composite(spec)
    return img


def hole(size, cx, cy, r):
    """Dark hole with inner shadow + subtle rim."""
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    # outer rim (slightly lighter)
    d = ImageDraw.Draw(img)
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(16, 23, 58, 255))
    # dark center
    cr = r * 0.82
    grad = radial_gradient(size, (cx, cy - r * 0.1), cr * 1.2,
                           [(0.0, (2, 3, 12)), (0.7, (7, 11, 34)), (1.0, (16, 23, 58))])
    mask = Image.new("L", (size, size), 0)
    md = ImageDraw.Draw(mask)
    md.ellipse([cx - cr, cy - cr, cx + cr, cy + cr], fill=255)
    img.paste(grad, (0, 0), mask)
    d.ellipse([cx - r, cy - r, cx + r, cy + r], outline=(0, 0, 0, 120), width=max(1, int(r * 0.08)))
    return img


def rounded_rect_shadow(size, box, radius, blur, alpha=120, offset=(0, 0)):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([box[0] + offset[0], box[1] + offset[1],
                         box[2] + offset[0], box[3] + offset[1]],
                        radius=radius, fill=(0, 0, 0, alpha))
    return img.filter(ImageFilter.GaussianBlur(blur))


def draw_board(size, cx, cy, half, tilt_deg):
    """Draw the tilted puzzle board with grid, hole and balls. Returns RGBA layer."""
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))

    # Work in a sub-image centered on board, then rotate.
    pad = int(half * 1.6)
    sub_size = pad * 2
    sub = Image.new("RGBA", (sub_size, sub_size), (0, 0, 0, 0))
    sd = ImageDraw.Draw(sub)
    sc = pad  # sub-center

    # board body
    box = [sc - half, sc - half, sc + half, sc + half]
    radius = int(half * 0.19)
    sd.rounded_rectangle(box, radius=radius, fill=BOARD_SURFACE + (255,),
                         outline=BOARD_STROKE + (255,), width=max(1, int(half * 0.03)))

    # grid (3x3)
    cell = (half * 2) / 3
    gw = max(1, int(half * 0.02))
    for i in (1, 2):
        x = sc - half + cell * i
        sd.line([x, sc - half + radius, x, sc + half - radius], fill=GRID + (255,), width=gw)
        y = sc - half + cell * i
        sd.line([sc - half + radius, y, sc + half - radius, y], fill=GRID + (255,), width=gw)

    # cell centers (3x3)
    def cell_center(row, col):
        return (sc - half + cell * (col + 0.5), sc - half + cell * (row + 0.5))

    br = half * 0.135  # ball radius
    hr = half * 0.125  # hole radius

    # hole bottom-left (row 2, col 0)
    hx, hy = cell_center(2, 0)
    sub.alpha_composite(hole(sub_size, int(hx), int(hy), int(hr)))

    # balls
    violet = ball(sub_size, *map(int, cell_center(0, 0)), int(br), VIOLET_HI, VIOLET, VIOLET_LO)
    mint = ball(sub_size, *map(int, cell_center(0, 2)), int(br), MINT_HI, MINT, MINT_LO)
    gold = ball(sub_size, *map(int, cell_center(2, 2)), int(br), GOLD_HI, GOLD, GOLD_LO)
    sub.alpha_composite(violet)
    sub.alpha_composite(mint)
    sub.alpha_composite(gold)

    # rotate
    sub = sub.rotate(tilt_deg, resample=Image.BICUBIC, expand=False)
    # paste onto main at (cx, cy)
    img.alpha_composite(sub, (int(cx - sub_size / 2), int(cy - sub_size / 2)))
    return img


def draw_turn_arrow(size, cx, cy, radius, start_deg, end_deg, thickness, color):
    """A bold arc with an arrowhead, suggesting rotation."""
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    # draw arc as a thick ring segment using many thin pies? Simpler: draw an
    # annulus arc via two concentric ellipse arcs filled as a chord band.
    # We'll render by stamping circles along the arc.
    steps = max(40, int(abs(end_deg - start_deg) * 2))
    r = thickness / 2
    for i in range(steps + 1):
        t = i / steps
        ang = math.radians(start_deg + (end_deg - start_deg) * t)
        x = cx + radius * math.cos(ang)
        y = cy + radius * math.sin(ang)
        d.ellipse([x - r, y - r, x + r, y + r], fill=color + (255,))

    # arrowhead at end
    end_ang = math.radians(end_deg)
    # tangent direction (clockwise increasing angle in screen coords y-down)
    tx = -math.sin(end_ang)
    ty = math.cos(end_ang)
    tip = (cx + radius * math.cos(end_ang), cy + radius * math.sin(end_ang))
    base = (tip[0] - thickness * 1.6 * tx, tip[1] - thickness * 1.6 * ty)
    nx, ny = -ty, tx
    w = thickness * 1.1
    p1 = (base[0] + w * nx, base[1] + w * ny)
    p2 = (base[0] - w * nx, base[1] - w * ny)
    d.polygon([tip, p1, p2], fill=color + (255,))
    return img


def make_background(size, cx, cy, radius):
    return radial_gradient(size, (cx, cy), radius,
                           [(0.0, NIGHT_CENTER), (0.6, NIGHT_MID), (1.0, NIGHT_EDGE)])


def make_icon(size):
    cx = cy = size // 2
    img = make_background(size, cx, cy - size * 0.07, size * 0.72).convert("RGBA")

    # board geometry: occupy ~46% of icon width
    half = size * 0.225
    # drop shadow
    sh = rounded_rect_shadow(size, [cx - half, cy - half, cx + half, cy + half],
                             int(half * 0.19), size * 0.025, alpha=110, offset=(0, size * 0.012))
    img.alpha_composite(sh)
    # board
    img.alpha_composite(draw_board(size, cx, cy, half, tilt_deg=-8))

    # turn arrow (upper-right, clockwise)
    arc_r = size * 0.305
    img.alpha_composite(draw_turn_arrow(size, cx, cy, arc_r,
                                        start_deg=-82, end_deg=-8,
                                        thickness=size * 0.045, color=VIOLET))
    return img


def make_feature_graphic():
    W, H = 1024, 500
    img = make_background(W, W // 2, H // 2 - 30, W * 0.75).convert("RGBA")
    # crop/resize to 1024x500
    img = img.resize((W, H), Image.LANCZOS)

    # place icon on the left
    icon_size = 360
    icon = make_icon(icon_size)
    # give the icon a subtle rounded card so it pops on the bg
    card = Image.new("RGBA", (icon_size + 40, icon_size + 40), (0, 0, 0, 0))
    cd = ImageDraw.Draw(card)
    cd.rounded_rectangle([0, 0, card.width - 1, card.height - 1],
                         radius=90, fill=(20, 26, 57, 120))
    card = card.filter(ImageFilter.GaussianBlur(0.5))
    ix = 90
    iy = (H - card.height) // 2
    img.alpha_composite(card, (ix, iy))
    img.alpha_composite(icon, (ix + 20, iy + 20))

    # wordmark "TURN"
    title = "TURN"
    sub = "Tilt. Roll. Solve."
    font = _load_font(int(150))
    sub_font = _load_font(int(46))
    td = ImageDraw.Draw(img)
    # measure
    bbox = td.textbbox((0, 0), title, font=font)
    tw = bbox[2] - bbox[0]
    th = bbox[3] - bbox[1]
    tx = ix + card.width + 70
    ty = (H - th) // 2 - 30
    # soft shadow
    td.text((tx + 4, ty + 6), title, font=font, fill=(0, 0, 0, 160))
    td.text((tx, ty), title, font=font, fill=SNOW + (255,))
    # accent underline
    td.rectangle([tx, ty + th + 18, tx + tw, ty + th + 26], fill=VIOLET + (255,))
    # subtitle
    td.text((tx + 6, ty + th + 50), sub, font=sub_font, fill=MIST + (255,))
    return img


def _load_font(size):
    candidates = [
        "/System/Library/Fonts/Supplemental/Avenir Next Bold.ttf",
        "/System/Library/Fonts/Supplemental/Avenir Next Demi Bold.ttf",
        "/System/Library/Fonts/Helvetica.ttc",
        "/System/Library/Fonts/SFNSDisplay.ttf",
    ]
    for c in candidates:
        try:
            return ImageFont.truetype(c, size)
        except Exception:
            continue
    return ImageFont.load_default()


def main():
    icon512 = make_icon(512)
    icon512.save(os.path.join(OUT, "icon_512.png"))
    print("wrote icon_512.png")

    icon1024 = make_icon(1024)
    icon1024.save(os.path.join(OUT, "icon_1024.png"))
    print("wrote icon_1024.png")

    fg = make_feature_graphic()
    fg.save(os.path.join(OUT, "feature_graphic.png"))
    print("wrote feature_graphic.png")


if __name__ == "__main__":
    main()
