#!/usr/bin/env python3
"""Immagine principale del README (docs/hero.png, 1920x720 come lo schermo dell'auto).

Stessa impaginazione per tutte le app MG4: a sinistra il nome dell'app, la variante e una frase breve in italiano e in
inglese; a destra due schermate VERE dell'app (giorno davanti, notte dietro) dentro una cornice che ricorda lo schermo
dell'auto, leggermente in prospettiva, con ombra morbida. Solo colori della PALETTE MG4 (Theme.java della SWI68).
Niente loghi, niente foto prese dal web.

Uso (dalla cartella del repository):
  python3 tools/hero.py --giorno docs/home-SWI133-0.4.0-giorno.png --notte docs/home-SWI133-0.4.0-notte.png \
      --titolo "MG4 Launcher" --variante "SWI133 · MG4 Luxury MY24" \
      --it "La home della tua MG4, più chiara e più comoda" --en "Your MG4 home screen, clearer and easier" \
      --versione 0.4.0 --out docs/hero.png

Carattere: Inter (licenza OFL). Se non è installato si usa DejaVu Sans; il risultato cambia un po'.
Servono Pillow e numpy (pip install pillow numpy).
"""
import argparse
import os

from PIL import Image, ImageDraw, ImageFilter, ImageFont

W, H = 1920, 720

# PALETTE MG4 (giorno / notte), dal Theme.java della SWI68
DAY_BG = (0xE6, 0xE8, 0xEB)
DAY_TRACK = (0xE1, 0xE4, 0xE8)
DAY_CHIP = (0xF1, 0xF3, 0xF5)
DAY_TEXT = (0x11, 0x13, 0x18)
DAY_SUB = (0x55, 0x5C, 0x66)
NIGHT_PANEL = (0x15, 0x17, 0x1B)
NIGHT_CHIP = (0x1E, 0x21, 0x26)

FONT_DIRS = ["/usr/share/fonts/opentype/inter", "/usr/share/fonts/truetype/inter", "/usr/local/share/fonts",
             os.path.expanduser("~/Library/Fonts"), "/Library/Fonts", "/System/Library/Fonts"]


def font(weight, size):
    names = {"bold": ["Inter-SemiBold.otf", "Inter-SemiBold.ttf"], "medium": ["Inter-Medium.otf", "Inter-Medium.ttf"],
             "regular": ["Inter-Regular.otf", "Inter-Regular.ttf"]}[weight]
    for d in FONT_DIRS:
        for n in names:
            p = os.path.join(d, n)
            if os.path.exists(p):
                return ImageFont.truetype(p, size)
    fallback = "DejaVuSans-Bold.ttf" if weight == "bold" else "DejaVuSans.ttf"
    for d in ["/usr/share/fonts/truetype/dejavu"]:
        p = os.path.join(d, fallback)
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()


def background():
    """Sfumatura leggera tra due grigi della palette giorno (bg in alto a sinistra, track in basso a destra)."""
    img = Image.new("RGB", (W, H), DAY_BG)
    px = img.load()
    for y in range(H):
        for x in range(0, W, 1):
            t = (x / W) * 0.6 + (y / H) * 0.4
            px[x, y] = tuple(round(DAY_BG[i] + (DAY_TRACK[i] - DAY_BG[i]) * t) for i in range(3))
    return img


def rounded_mask(size, r):
    m = Image.new("L", size, 0)
    ImageDraw.Draw(m).rounded_rectangle([0, 0, size[0] - 1, size[1] - 1], r, fill=255)
    return m


def framed(shot_path, width, bezel_color, radius=26, bezel=14):
    """Schermata dentro una cornice scura arrotondata, come lo schermo dell'auto."""
    shot = Image.open(shot_path).convert("RGB")
    h = round(width * shot.height / shot.width)
    shot = shot.resize((width, h), Image.LANCZOS)
    fw, fh = width + 2 * bezel, h + 2 * bezel
    frame = Image.new("RGBA", (fw, fh), (0, 0, 0, 0))
    frame.paste(Image.new("RGBA", (fw, fh), bezel_color + (255,)), (0, 0), rounded_mask((fw, fh), radius))
    frame.paste(shot, (bezel, bezel), rounded_mask((width, h), radius - bezel // 2))
    return frame


def perspective(img, tilt):
    """Prospettiva leggera: il lato destro un po' più basso (tilt in pixel per lato)."""
    w, h = img.size
    # quadrilatero di arrivo: angoli (sx alto, sx basso, dx basso, dx alto)
    dst = [(0, 0), (0, h), (w, h - tilt), (w, tilt)]
    src = [(0, 0), (0, h), (w, h), (w, 0)]
    coeffs = find_coeffs(dst, src)
    return img.transform((w, h), Image.PERSPECTIVE, coeffs, Image.BICUBIC)


def find_coeffs(pa, pb):
    import numpy as np
    m = []
    for p1, p2 in zip(pa, pb):
        m.append([p1[0], p1[1], 1, 0, 0, 0, -p2[0] * p1[0], -p2[0] * p1[1]])
        m.append([0, 0, 0, p1[0], p1[1], 1, -p2[1] * p1[0], -p2[1] * p1[1]])
    a = np.array(m, dtype=float)
    b = np.array(pb, dtype=float).reshape(8)
    return np.linalg.solve(a, b).tolist()


def paste_with_shadow(canvas, img, pos, blur=34, offset=(0, 22), alpha=0.28):
    """Ombra morbida (nero con trasparenza, come shadow della palette) sotto l'immagine."""
    a = img.split()[3]
    sh = Image.new("RGBA", img.size, (0, 0, 0, 0))
    sh.putalpha(a.point(lambda v: int(v * alpha)))
    pad = blur * 3
    big = Image.new("RGBA", (img.width + 2 * pad, img.height + 2 * pad), (0, 0, 0, 0))
    big.paste(sh, (pad, pad), sh)
    big = big.filter(ImageFilter.GaussianBlur(blur))
    canvas.alpha_composite(big, (pos[0] - pad + offset[0], pos[1] - pad + offset[1]))
    canvas.alpha_composite(img, pos)


def wrap(draw, text, fnt, width):
    words, lines, cur = text.split(), [], ""
    for w in words:
        t = (cur + " " + w).strip()
        if draw.textlength(t, font=fnt) <= width:
            cur = t
        else:
            lines.append(cur)
            cur = w
    if cur:
        lines.append(cur)
    return lines


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--giorno", required=True)
    ap.add_argument("--notte", required=True)
    ap.add_argument("--titolo", required=True)
    ap.add_argument("--variante", default="")
    ap.add_argument("--it", required=True)
    ap.add_argument("--en", required=True)
    ap.add_argument("--versione", default="")
    ap.add_argument("--out", default="docs/hero.png")
    a = ap.parse_args()

    canvas = background().convert("RGBA")

    # schermate: notte dietro (più in alto e a destra), giorno davanti
    night = perspective(framed(a.notte, 820, NIGHT_CHIP), 20)
    day = perspective(framed(a.giorno, 900, NIGHT_PANEL), 24)
    paste_with_shadow(canvas, night, (W - night.width - 40, 78), alpha=0.22)
    paste_with_shadow(canvas, day, (W - day.width - 110, H - day.height - 84), alpha=0.30)

    # testi a sinistra
    d = ImageDraw.Draw(canvas)
    x, maxw = 96, 740
    y = 168
    if a.variante:
        d.text((x, y), a.variante.upper(), font=font("medium", 24), fill=DAY_SUB)
        y += 48
    title = font("bold", 84)
    d.text((x, y), a.titolo, font=title, fill=DAY_TEXT)
    y += 116
    for line in wrap(d, a.it, font("medium", 32), maxw):
        d.text((x, y), line, font=font("medium", 32), fill=DAY_TEXT)
        y += 48
    y += 10
    for line in wrap(d, a.en, font("regular", 30), maxw):
        d.text((x, y), line, font=font("regular", 30), fill=DAY_SUB)
        y += 42
    if a.versione:
        y += 30
        f = font("medium", 26)
        label = a.versione
        tw = d.textlength(label, font=f)
        d.rounded_rectangle([x, y, x + tw + 44, y + 50], 25, fill=DAY_CHIP)
        d.text((x + 22, y + 10), label, font=f, fill=DAY_TEXT)

    os.makedirs(os.path.dirname(a.out) or ".", exist_ok=True)
    canvas.convert("RGB").save(a.out, optimize=True)
    print("scritta", a.out, canvas.size)


if __name__ == "__main__":
    main()
