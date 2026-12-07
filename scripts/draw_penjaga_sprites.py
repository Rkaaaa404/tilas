"""Draws the Penjaga sprite sheet (content/sprites/penjaga.png + .json), the letter-delivery envelope
(content/sprites/envelope.png) and a QA sheet (art/qa/penjaga-sheet.png).

The Penjaga is an original spirit of a place, never a real person: a Surabaya man in a white beskap, batik blangkon and
jarik (style B, chosen 7 December 2026 from the mockups). No keris, no religious symbols or gestures. One sheet serves
all three keeper landmarks. Frames hold the hands still while only the mouth moves, so talking never flickers a limb.
Run from the repo root: py scripts/draw_penjaga_sprites.py
"""
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
SPRITES = ROOT / "content" / "sprites"
QA = ROOT / "art" / "qa" / "penjaga-sheet.png"

W, H = 32, 44
INK = (32, 51, 61)
SKIN, SKIN_D, BLUSH = (205, 150, 108), (166, 110, 76), (214, 120, 96)
CREAM, WHITE, GREY = (244, 232, 206), (251, 246, 234), (196, 190, 176)
GOLD, GOLD_D = (200, 150, 62), (150, 104, 40)
RED, RED_D = (162, 58, 53), (122, 38, 35)
BLUE = (62, 106, 138)
SOGAN, SOGAN_D, SOGAN_L = (120, 74, 44), (82, 50, 32), (196, 150, 96)
SHOE = (44, 46, 54)
EYE_HI = (255, 255, 255)


class Canvas:
    def __init__(self, w=W, h=H):
        self.w, self.h = w, h
        self.g = [[None] * w for _ in range(h)]

    def px(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.g[y][x] = c

    def rect(self, x, y, w, h, c):
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                self.px(xx, yy, c)

    def row(self, y, x0, x1, c):
        for x in range(x0, x1 + 1):
            self.px(x, y, c)

    def ellipse(self, cx, cy, rx, ry, c):
        for y in range(self.h):
            for x in range(self.w):
                if ((x + .5 - cx) / rx) ** 2 + ((y + .5 - cy) / ry) ** 2 <= 1:
                    self.px(x, y, c)

    def outline(self):
        src = [r[:] for r in self.g]
        for y in range(self.h):
            for x in range(self.w):
                if src[y][x] is None and any(0 <= x + dx < self.w and 0 <= y + dy < self.h and src[y + dy][x + dx] not in (None, INK)
                                             for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    self.g[y][x] = INK

    def image(self):
        im = Image.new('RGBA', (self.w, self.h), (0, 0, 0, 0))
        for y in range(self.h):
            for x in range(self.w):
                if self.g[y][x]:
                    im.putpixel((x, y), self.g[y][x] + (255,))
        return im


def penjaga(eyes, mouth, gesture=False, bow=False):
    """eyes: open|closed|smile|sad, mouth: closed|open|smile|frown."""
    c = Canvas()
    J, Jd = WHITE, GREY
    dy = 1 if bow else 0
    c.rect(10, 41, 5, 2, SHOE); c.rect(17, 41, 5, 2, SHOE)
    # jarik: sogan batik wrap with the wiru pleat down the front
    for i, y in enumerate(range(32, 41)):
        x0, x1 = 9 + i // 4, 22 - i // 4
        c.row(y, x0, x1, SOGAN)
        for x in range(x0, x1 + 1):
            if (x + y * 2) % 5 == 0: c.px(x, y, SOGAN_L)
            elif (x * 3 + y) % 7 == 0: c.px(x, y, SOGAN_D)
    for y in range(32, 41): c.px(16, y, SOGAN_L); c.px(17, y, SOGAN_D)
    # white beskap with its diagonal, buttoned closure and gold stand collar
    for i, y in enumerate(range(20, 33)):
        x0, x1 = 8 - (1 if i > 3 else 0), 23 + (1 if i > 3 else 0)
        c.row(y, x0, x1, J); c.px(x0 + 1, y, Jd)
    c.row(32, 7, 24, Jd)
    for i, y in enumerate(range(21, 32)):
        x = 13 + (i * 8) // 11
        c.px(x, y, Jd)
        if i % 3 == 1: c.px(x + 1, y, GOLD)
    c.row(20, 12, 19, GOLD); c.px(15, 20, SKIN_D); c.px(16, 20, SKIN_D)
    # sleeves; hands clasped in front (ngapurancang), or the right hand open toward the listener
    for y in range(22, 31): c.px(6, y, Jd); c.px(7, y, J); c.px(24, y, J); c.px(25, y, Jd)
    if gesture:
        for y in range(21, 31): c.px(24, y, None); c.px(25, y, None)
        c.rect(23, 21, 3, 3, J); c.px(25, 23, Jd); c.rect(25, 21, 3, 2, J); c.px(26, 22, Jd)
        c.rect(27, 18, 3, 3, SKIN); c.px(29, 17, SKIN); c.px(27, 17, SKIN); c.px(28, 20, SKIN_D)
        c.rect(14, 29, 4, 2, SKIN); c.rect(8, 28, 6, 2, J); c.px(14, 30, SKIN_D)
    else:
        c.rect(8, 29, 6, 2, J); c.rect(18, 29, 6, 2, J)
        c.rect(14, 28, 4, 3, SKIN); c.row(30, 14, 17, SKIN_D); c.px(15, 29, SKIN_D)
    # head and ears
    c.ellipse(16, 13.5 + dy, 7.5, 7, SKIN)
    c.rect(9, 13 + dy, 1, 3, SKIN_D); c.rect(22, 13 + dy, 1, 3, SKIN_D)
    c.row(19 + dy, 12, 19, SKIN_D)
    # blangkon: hugs the skull, parang diagonals, dark wiron band, mondolan knot behind the ear
    c.ellipse(16, 10 + dy, 8, 4.6, SOGAN); c.rect(8, 10 + dy, 17, 2, SOGAN)
    for x in range(8, 25):
        for y in range(5 + dy, 12 + dy):
            if c.g[y][x] == SOGAN and (x + y) % 4 in (0, 1): c.px(x, y, SOGAN_L)
    c.row(11 + dy, 8, 24, SOGAN_D); c.row(12 + dy, 9, 23, SOGAN_D)
    c.px(8, 12 + dy, SOGAN_D); c.px(24, 12 + dy, SOGAN_D)
    c.rect(23, 11 + dy, 3, 3, SOGAN_D); c.px(24, 11 + dy, SOGAN); c.px(25, 12 + dy, SOGAN_L)
    # face
    ey = 14 + dy
    if eyes == 'closed':
        c.row(ey, 12, 13, INK); c.row(ey, 18, 19, INK)
    elif eyes == 'smile':
        for x0 in (12, 17):
            c.px(x0, ey, INK); c.px(x0 + 1, ey - 1, INK); c.px(x0 + 2, ey, INK)
    else:
        c.rect(12, ey, 2, 2, INK); c.rect(18, ey, 2, 2, INK); c.px(12, ey, EYE_HI)
        if eyes == 'sad':
            c.px(11, ey - 2, INK); c.px(12, ey - 2, INK); c.px(19, ey - 2, INK); c.px(20, ey - 2, INK)
        else:
            c.px(18, ey, EYE_HI)
    if eyes != 'sad': c.px(11, ey + 2, BLUSH); c.px(20, ey + 2, BLUSH)
    c.row(ey + 3, 14, 17, SKIN_D)                       # thin moustache
    my = ey + 4
    if mouth == 'open': c.rect(15, my, 2, 2, RED_D); c.row(my, 15, 16, INK)
    elif mouth == 'smile': c.px(14, my, INK); c.row(my + 1, 15, 16, INK); c.px(17, my, INK)
    elif mouth == 'frown': c.px(14, my + 1, INK); c.row(my, 15, 16, INK); c.px(17, my + 1, INK)
    elif mouth == 'frown-open': c.rect(15, my, 2, 2, RED_D); c.px(14, my + 1, INK); c.px(17, my + 1, INK)
    else: c.row(my, 15, 16, INK)
    c.outline()
    return c.image()


# Frame order is the sheet's column order; PenjagaSpriteTest and KeeperPortrait rely on the animation names below.
FRAMES = [
    penjaga('open', 'closed'),                       # 0 idle
    penjaga('closed', 'closed'),                     # 1 blink
    penjaga('open', 'open'),                         # 2 talking, hands clasped
    penjaga('smile', 'open', gesture=True),          # 3 hopeful, explaining with an open hand
    penjaga('smile', 'smile'),                       # 4 hopeful
    penjaga('sad', 'frown', bow=True),               # 5 sad
    penjaga('sad', 'frown-open', bow=True),          # 6 sad, talking
    penjaga('smile', 'smile', gesture=True),         # 7 hopeful, open hand, mouth closed
]
ANIMATIONS = {
    'idle': {'frames': [0, 0, 0, 0, 0, 0, 1, 0], 'fps': 4, 'loop': True},
    'idle-talk': {'frames': [2, 0], 'fps': 6, 'loop': True},
    'hopeful': {'frames': [4], 'fps': 1, 'loop': False},
    'hopeful-talk': {'frames': [3, 7], 'fps': 6, 'loop': True},
    'sad': {'frames': [5], 'fps': 1, 'loop': False},
    'sad-talk': {'frames': [6, 5], 'fps': 5, 'loop': True},
}


def envelope(frame):
    """0 closed with the wax seal, 1 flap open, 2 the letter rising out of the pocket."""
    c = Canvas(30, 30)
    oy, flap = 10, (236, 222, 190)
    if frame >= 1:
        for i in range(11):
            c.row(oy + 2 - i, 1 + i + (i > 0), 28 - i - (i > 0), flap)
        for i in range(11): c.px(1 + i, oy + 2 - i, GOLD); c.px(28 - i, oy + 2 - i, GOLD)
        c.rect(14, oy - 7, 2, 2, RED); c.px(14, oy - 7, RED_D)
    if frame == 2:
        c.rect(5, oy - 4, 20, 10, WHITE)
        for y in (oy - 2, oy, oy + 2): c.row(y, 8, 21, GREY)
        c.row(oy - 2, 8, 13, BLUE)
    c.rect(1, oy + 3, 28, 16, CREAM)
    for x in range(1, 29): c.px(x, oy + 18, RED if (x // 2) % 2 == 0 else BLUE)
    for y in range(oy + 3, oy + 19):
        col = RED if (y // 2) % 2 == 0 else BLUE
        c.px(1, y, col); c.px(28, y, col)
    for i in range(9): c.px(2 + i, oy + 17 - i, GOLD_D); c.px(27 - i, oy + 17 - i, GOLD_D)
    if frame == 0:
        c.row(oy + 2, 1, 28, RED)
        for i in range(10): c.row(oy + 3 + i, 2 + i, 27 - i, flap)
        for i in range(11): c.px(2 + i, oy + 3 + i, GOLD); c.px(27 - i, oy + 3 + i, GOLD)
        c.rect(13, oy + 11, 4, 4, RED)
        for x, y in ((13, 11), (16, 11), (13, 14), (16, 14)): c.px(x, oy + y, None)
        c.px(14, oy + 12, RED_D); c.px(15, oy + 13, (210, 110, 100))
    else:
        for x in range(1, 29): c.px(x, oy + 3, GOLD_D)
    c.outline()
    return c.image()


def strip(images):
    w, h = images[0].size
    out = Image.new('RGBA', (w * len(images), h), (0, 0, 0, 0))
    for i, im in enumerate(images): out.paste(im, (i * w, 0))
    return out


def main():
    sheet = strip(FRAMES)
    sheet.save(SPRITES / "penjaga.png")
    manifest = {'schemaVersion': 1, 'id': 'penjaga', 'sheet': 'penjaga.png', 'frameWidth': W, 'frameHeight': H,
                'columns': len(FRAMES), 'frameCount': len(FRAMES), 'baselineY': 42, 'pivot': [16, 42], 'filter': 'nearest',
                'mipmaps': False, 'alpha': 'cutout', 'source': 'scripts/draw_penjaga_sprites.py',
                'license': 'Original project art, drawn by script', 'animations': ANIMATIONS}
    (SPRITES / "penjaga.json").write_text(json.dumps(manifest, indent=2) + "\n", encoding='utf-8')
    env = strip([envelope(i) for i in range(3)])
    env.save(SPRITES / "envelope.png")
    QA.parent.mkdir(parents=True, exist_ok=True)
    qa = Image.new('RGBA', (sheet.width * 6, (H + 32) * 6), (244, 232, 206, 255))
    qa.alpha_composite(sheet.resize((sheet.width * 6, H * 6), Image.NEAREST), (0, 0))
    qa.alpha_composite(env.resize((env.width * 6, 30 * 6), Image.NEAREST), (0, H * 6 + 12))
    qa.save(QA)


if __name__ == '__main__':
    main()
