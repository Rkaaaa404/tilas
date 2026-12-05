"""Draws the 44 landmark pixel sprites (content/sprites/landmarks/<id>.png) and a QA sheet (art/qa/landmarks-sheet.png).

Original pixel art in the Tilas palette, drawn from each landmark's public silhouette, not traced from photos.
Where the user supplied reference photos (references/, kept out of git) the composition follows them. Every sprite is
composed from shared shapes (shaded boxes, gables, domes, trees, water, lettering) and gets an automatic ink outline.
Run from the repo root: py scripts/draw_landmark_sprites.py
"""
import json
import math
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "content" / "sprites" / "landmarks"
QA = ROOT / "art" / "qa" / "landmarks-sheet.png"
# Canvas widths above the default 40 px. Keep in step with LandmarkSpritesTest.
WIDE = {'infinits-park': 62}

P = {'k': (32, 51, 61), 'w': (244, 232, 206), 'W': (255, 255, 255), 't': (185, 178, 163), 's': (142, 134, 118),
     'r': (162, 58, 53), 'R': (122, 38, 35), 'g': (200, 150, 62), 'y': (246, 213, 142), 'n': (73, 118, 107),
     'N': (49, 84, 76), 'G': (122, 160, 96), 'b': (62, 106, 138), 'B': (40, 72, 98), 'l': (157, 203, 200),
     'p': (231, 185, 160), 'o': (224, 138, 60), 'd': (120, 86, 60), 'D': (78, 56, 42), 'c': (220, 214, 200),
     'e': (112, 122, 122), 'v': (124, 96, 150)}


class Canvas:
    def __init__(self, w=40, h=36):
        self.w, self.h = w, h
        self.g = [['.'] * w for _ in range(h)]

    def px(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.g[y][x] = c

    def rect(self, x, y, w, h, c):
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                self.px(xx, yy, c)

    def box(self, x, y, w, h, c, shade=None, top=None):
        """Filled box lit from the left: darker right column, optional lighter top row."""
        self.rect(x, y, w, h, c)
        if shade: self.rect(x + w - 1, y, 1, h, shade)
        if top: self.rect(x, y, w - (1 if shade else 0), 1, top)

    def frame(self, x, y, w, h, c='k'):
        self.rect(x, y, w, 1, c); self.rect(x, y + h - 1, w, 1, c)
        self.rect(x, y, 1, h, c); self.rect(x + w - 1, y, 1, h, c)

    def windows(self, x, y, w, h, c='k', dx=2, dy=3, ww=1, wh=2):
        for yy in range(y, y + h - wh + 1, dy):
            for xx in range(x, x + w - ww + 1, dx):
                self.rect(xx, yy, ww, wh, c)

    def line(self, x0, y0, x1, y1, c):
        n = max(abs(x1 - x0), abs(y1 - y0), 1)
        for i in range(n + 1):
            self.px(round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n), c)

    def ellipse(self, cx, cy, rx, ry, c, rows=None):
        """Filled ellipse; `rows` limits it to a (top, bottom) band of rows."""
        for y in range(self.h):
            if rows and not rows[0] <= y <= rows[1]: continue
            for x in range(self.w):
                if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1: self.px(x, y, c)

    def glyphs(self, x, y, text, font, colours, gap=1):
        """Pixel lettering: each char's rows from `font`, coloured per char; returns the x after the last char."""
        for ch, col in zip(text, colours):
            if ch == ' ': x += gap; continue
            for dy, row in enumerate(font[ch]):
                for dx, p in enumerate(row):
                    if p != '.': self.px(x + dx, y + dy, col)
            x += len(font[ch][0]) + gap
        return x

    def gable(self, cx, y, half, c, shade=None):
        """Triangle roof with its apex at (cx, y), `half` rows tall."""
        for i in range(half):
            self.rect(cx - i, y + i, 2 * i + 1, 1, c)
            if shade and i: self.px(cx + i, y + i, shade)

    def hip(self, x, y, w, rows, c, shade=None):
        """Trapezoid roof that widens by one pixel per side each row."""
        for i in range(rows):
            self.rect(x - i, y + i, w + 2 * i, 1, c)
            if shade: self.px(x - i + w + 2 * i - 1, y + i, shade)

    def dome(self, cx, base, r, c, shade=None):
        for dy in range(r):
            half = int(round(math.sqrt(max(r * r - (r - dy) ** 2, 0))))
            self.rect(cx - half, base - r + dy, 2 * half + 1, 1, c)
            if shade: self.px(cx + half, base - r + dy, shade)

    def disc(self, cx, cy, r, c):
        for y in range(cy - r, cy + r + 1):
            for x in range(cx - r, cx + r + 1):
                if (x - cx) ** 2 + (y - cy) ** 2 <= r * r + r * 0.6:
                    self.px(x, y, c)

    def tree(self, cx, base, r=3, leaf='n', dark='N'):
        self.rect(cx, base - 2, 1, 3, 'd')
        self.disc(cx, base - 2 - r, r, leaf)
        for y in range(base - 2 - 2 * r, base - 1):
            for x in range(cx + 1, cx + r + 1):
                if self.g[y][x] == leaf and (x - cx) + (y - (base - 2 - r)) > r - 1: self.px(x, y, dark)
        self.px(cx - r + 1, base - 2 - r - 1, 'G')

    def palm(self, cx, base, h=8):
        self.rect(cx, base - h, 1, h + 1, 'd')
        for dx, dy in ((-3, 1), (-2, 0), (-1, 0), (1, 0), (2, 0), (3, 1), (-3, 2), (3, 2)):
            self.px(cx + dx, base - h + dy, 'n')
        self.px(cx, base - h - 1, 'n')

    def water(self, x, y, w, h):
        self.rect(x, y, w, h, 'b')
        for yy in range(y, y + h):
            for xx in range(x + (yy * 3) % 5, x + w - 1, 5):
                self.rect(xx, yy, 2, 1, 'l')

    def grass(self, x, y, w, h=2):
        self.rect(x, y, w, h, 'n')
        for xx in range(x, x + w, 3): self.px(xx, y, 'G')

    def flag(self, x, top, h=6):
        self.rect(x, top, 1, h, 'k')
        self.rect(x + 1, top, 4, 1, 'r'); self.rect(x + 1, top + 1, 4, 1, 'W')

    def text(self):
        return [''.join(r) for r in self.g]


def outline(grid):
    """Ink outline on transparent pixels touching the art (4-neighbour), then crop with one pixel of air."""
    h, w = len(grid) + 2, max(len(r) for r in grid) + 2
    g = [['.'] * w for _ in range(h)]
    for y, row in enumerate(grid):
        for x, ch in enumerate(row): g[y + 1][x + 1] = ch
    out = [r[:] for r in g]
    for y in range(h):
        for x in range(w):
            if g[y][x] != '.': continue
            if any(0 <= y + dy < h and 0 <= x + dx < w and g[y + dy][x + dx] not in '.k'
                   for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                out[y][x] = 'k'
    return crop([''.join(r) for r in out])


def crop(grid):
    ys = [y for y, r in enumerate(grid) if r.strip('.')]
    xs = [x for r in grid for x, ch in enumerate(r) if ch != '.']
    x0, x1 = min(xs), max(xs)
    return [r[x0:x1 + 1].ljust(x1 - x0 + 1, '.') for r in grid[ys[0]:ys[-1] + 1]]


def gear(c, cx, cy, r_in, r_body, r_tip, teeth, left='B', right='b', tooth=0.36):
    """Open gear ring, one tooth pointing straight up; 4x4 supersampled so every tooth survives at sprite size.
    Returns the number of teeth found on the tooth circle, so callers can assert the count."""
    period = 2 * math.pi / teeth
    for y in range(c.h):
        for x in range(c.w):
            hits = 0
            for sy in range(4):
                for sx in range(4):
                    dx, dy = x + (sx + .5) / 4 - .5 - cx, y + (sy + .5) / 4 - .5 - cy
                    r = math.hypot(dx, dy)
                    phase = (math.atan2(dx, -dy) + period / 2) % period - period / 2
                    if r_in <= r <= (r_tip if abs(phase) < tooth * period / 2 else r_body): hits += 1
            if hits >= 8: c.px(x, y, left if x <= cx else right)
    ring = [c.g[round(cy - (r_body + r_tip) / 2 * math.cos(a))][round(cx + (r_body + r_tip) / 2 * math.sin(a))] != '.'
            for a in (i * math.pi / 180 for i in range(360))]
    return sum(1 for i in range(360) if ring[i] and not ring[i - 1])


def colonial(c, x, y, w, h, roof='R', wall='W', win='k'):
    c.box(x, y, w, h, wall, 't')
    c.windows(x + 1, y + 1, w - 2, h - 2, win)
    c.hip(x + 1, y - 2, w - 2, 2, roof, 'R')


def build():
    S = {}

    def draw(lid, fn, w=40, h=36):
        c = Canvas(w, h); fn(c); S[lid] = outline(c.text())

    def tugu(c):
        # A tall slender white obelisk with gold bands near the tip and at the foot, on a dark green plinth.
        c.px(19, 0, 'W'); c.rect(19, 1, 2, 2, 'W'); c.px(20, 2, 't')
        c.rect(18, 3, 4, 2, 'g'); c.rect(18, 3, 1, 2, 'y')                     # gold band near the tip
        c.rect(18, 5, 4, 20, 'W'); c.rect(21, 5, 1, 20, 't')                   # shaft
        c.rect(17, 25, 6, 1, 'g'); c.rect(23, 25, 1, 1, 'g')
        for x in range(17, 23, 2): c.px(x, 24, 'y')                             # jagged gold crown at the foot
        c.rect(16, 26, 8, 1, 'g')
        c.rect(15, 27, 10, 1, 'n'); c.box(14, 28, 12, 2, 'N', None, 'n'); c.rect(15, 30, 10, 1, 'N')
        c.flag(8, 10, 21)
        for cx in (4, 33): c.gable(cx, 26, 5, 'n', 'N')                          # green pyramids
        c.rect(3, 31, 34, 1, 'c'); c.grass(0, 32, 40, 2)
    draw('tugu-pahlawan', tugu)

    def jembatan(c):
        # A flat bridge with a red railing on a grey concrete deck and piers, over a brown river;
        # a white colonial facade with a red roof behind.
        c.box(25, 3, 14, 8, 'W', 't'); c.hip(26, 0, 12, 3, 'r', 'R'); c.windows(26, 5, 12, 4, 'k', dx=3)
        c.rect(0, 9, 40, 1, 'r'); c.rect(0, 14, 40, 1, 'r')                    # top and bottom rails
        for x in range(0, 40, 6):
            c.rect(x, 9, 1, 6, 'R')
            c.line(x + 1, 10, x + 5, 13, 'r'); c.line(x + 1, 13, x + 5, 10, 'r') if x + 5 < 40 else None
        c.box(0, 15, 40, 2, 'c', None, 'W'); c.rect(0, 17, 40, 1, 's'); c.rect(0, 18, 40, 1, 'D')
        c.rect(0, 19, 40, 6, 'd')
        for y in range(19, 25):
            for x in range((y * 4) % 7, 40, 7): c.rect(x, y, 2, 1, 's')
        for x in (7, 23): c.box(x, 18, 5, 5, 's', 'e'); c.rect(x, 22, 5, 1, 'D')
    draw('jembatan-merah', jembatan)

    def balai(c):
        # A white neo-Renaissance hall: a central red-and-white striped onion dome with a spire, gabled wings with
        # round windows, terracotta roofs, and a low brown-roofed porch along the front.
        cx = 19
        c.rect(cx, 0, 1, 3, 'e')
        for i, w in enumerate((1, 3, 5, 7, 9, 9, 9)):                           # striped dome
            for x in range(cx - w // 2, cx + w // 2 + 1): c.px(x, 3 + i, 'r' if (x - cx) % 2 == 0 else 'W')
        c.box(cx - 5, 10, 11, 2, 'W', 't')                                      # drum
        c.box(cx - 5, 12, 11, 9, 'W', 't')
        for x in (cx - 5, cx + 4): c.rect(x, 9, 2, 3, 'W'); c.px(x, 8, 'W')       # corner turrets
        c.rect(cx - 3, 14, 2, 3, 'k'); c.rect(cx + 2, 14, 2, 3, 'k')               # arched windows
        for x0, gx in ((2, 7), (26, 32)):                                        # wings
            c.box(x0, 14, 12, 7, 'W', 't'); c.hip(x0 + 1, 11, 10, 3, 'r', 'R')
            c.gable(gx, 8, 6, 'W', 't'); c.rect(gx, 6, 1, 2, 'W'); c.disc(gx, 11, 1, 'k')
            c.windows(x0 + 1, 16, 10, 3, 'k', dx=3)
        c.rect(0, 20, 40, 1, 'd'); c.rect(0, 21, 40, 1, 'D')                    # porch roof
        c.rect(1, 22, 38, 3, 'c'); c.rect(cx - 2, 22, 5, 3, 'k')
        for x in range(1, 40, 4): c.rect(x, 22, 1, 3, 'W')
        c.rect(38, 12, 1, 13, 'e'); c.rect(37, 11, 2, 1, 'y')                    # lamp post
        c.rect(0, 25, 40, 1, 's')
    draw('balai-pemuda', balai)

    def kantor_gubernur(c):
        colonial(c, 2, 14, 36, 10)
        c.box(15, 5, 10, 19, 'W', 't'); c.rect(17, 7, 6, 4, 'w'); c.disc(19, 8, 2, 'k'); c.px(19, 8, 'W'); c.px(20, 7, 'W')
        c.hip(16, 2, 8, 3, 'R'); c.rect(19, 0, 1, 2, 'g')
        c.rect(18, 18, 4, 6, 'D'); c.rect(1, 24, 38, 2, 's')
    draw('kantor-gubernur', kantor_gubernur)

    def internatio(c):
        colonial(c, 6, 12, 28, 12)
        for x in (2, 32):
            c.box(x, 7, 7, 17, 'W', 't'); c.windows(x + 1, 9, 5, 13, 'k', dx=2)
            c.gable(x + 3, 3, 4, 'R', 'R')
        c.rect(17, 18, 6, 6, 'D'); c.rect(1, 24, 39, 2, 's')
    draw('gedung-internatio', internatio)

    def sampoerna(c):
        c.box(4, 11, 32, 13, 'W', 't')
        c.gable(20, 3, 8, 'W', 't'); c.rect(18, 7, 5, 2, 'g')
        for x in (7, 13, 25, 31): c.box(x, 11, 3, 13, 'c', 't')
        c.rect(17, 15, 7, 9, 'D'); c.rect(4, 10, 32, 1, 'k')
        c.rect(2, 24, 36, 2, 's')
    draw('house-of-sampoerna', sampoerna)

    def kembang_jepun(c):
        for i, col in enumerate('wcwc'):
            c.box(1 + i * 9, 12, 9, 12, col, 't'); c.windows(3 + i * 9, 14, 6, 8, 'k', dx=3)
        c.rect(6, 6, 2, 18, 'r'); c.rect(30, 6, 2, 18, 'r')
        c.rect(4, 5, 30, 2, 'r'); c.hip(5, 2, 28, 3, 'n', 'N'); c.rect(14, 7, 10, 2, 'g')
        c.rect(0, 24, 38, 2, 's')
    draw('kembang-jepun', kembang_jepun)

    def grahadi(c):
        c.box(2, 13, 36, 10, 'W', 't'); c.windows(3, 15, 8, 6); c.windows(30, 15, 7, 6)
        c.gable(20, 4, 7, 'W', 't'); c.rect(19, 7, 3, 2, 'g')
        for x in (13, 17, 22, 26): c.box(x, 11, 2, 12, 'c')
        c.rect(12, 10, 16, 1, 'k'); c.rect(18, 17, 4, 6, 'D')
        c.grass(0, 23, 40, 3); c.rect(18, 23, 4, 3, 't')
    draw('gedung-grahadi', grahadi)

    def kapal_selam(c):
        c.rect(3, 13, 34, 7, 'e'); c.dome(3, 20, 3, 'e'); c.rect(3, 18, 34, 2, 'k')
        c.rect(3, 13, 34, 1, 'c'); c.dome(36, 20, 4, 'e')
        c.box(15, 7, 8, 6, 'e', 'k', 'c'); c.rect(18, 3, 1, 4, 'k'); c.rect(20, 4, 1, 3, 'k')
        c.rect(25, 15, 4, 2, 'W'); c.rect(8, 20, 2, 4, 's'); c.rect(30, 20, 2, 4, 's')
        c.rect(2, 24, 36, 2, 's')
    draw('monumen-kapal-selam', kapal_selam)

    def siola(c):
        # Siola: a corner building with a red facade, white pilasters and window frames, a stepped white parapet
        # and a small white dome over the rounded corner bay.
        c.box(2, 7, 36, 18, 'r', 'R')
        c.box(14, 4, 12, 21, 'r', 'R'); c.dome(19, 4, 3, 'W', 't'); c.rect(19, 0, 1, 2, 'e')
        c.rect(14, 4, 12, 1, 'W')
        for x in range(2, 38, 3): c.rect(x, 6, 2, 1, 'W')                        # stepped parapet
        c.rect(2, 7, 36, 1, 'W')
        for x in (2, 8, 14, 25, 31, 37): c.rect(x, 7, 1, 18, 'W')                 # pilasters
        for x in (17, 19, 21, 23): c.rect(x, 5, 1, 15, 'W')                      # corner bay strips
        for x0 in (4, 10, 27, 33):                                               # framed windows
            for y in (9, 13, 17): c.rect(x0, y, 3, 3, 'W'); c.rect(x0 + 1, y + 1, 1, 1, 'k'); c.px(x0 + 2, y + 1, 'k')
        c.rect(2, 21, 36, 4, 'k'); c.windows(4, 22, 32, 2, 'b', dx=4, ww=2)
        for x in (2, 14, 25, 37): c.rect(x, 21, 1, 4, 'W')
        c.rect(0, 25, 40, 1, 's')
    draw('museum-surabaya', siola)

    def kebun_binatang(c):
        # The zoo's entrance building: red letters on top, a wide animal mural billboard, a red band, a grey wall.
        for x0, n in ((1, 5), (8, 7), (17, 8), (27, 5)):                          # four red words
            for i in range(n): c.rect(x0 + i, 0, 1, 3, 'r') if i % 2 == 0 else c.px(x0 + i, 0, 'r')
        c.rect(1, 3, 38, 1, 'W')
        c.rect(1, 4, 38, 5, 'l'); c.rect(1, 9, 38, 3, 'G'); c.disc(8, 5, 1, 'y')  # mural sky and grass
        c.box(4, 7, 5, 4, 'e', 's'); c.rect(3, 9, 1, 2, 'e')                        # elephant
        c.box(11, 8, 4, 3, 'g', 'o'); c.disc(11, 8, 1, 'd')                       # lion
        c.box(17, 7, 4, 4, 'D')                                                   # bear
        c.box(23, 9, 4, 2, 'W'); c.px(24, 9, 'k'); c.px(26, 10, 'k')              # zebra
        c.rect(31, 4, 1, 6, 'o'); c.rect(31, 4, 2, 1, 'o'); c.box(29, 9, 4, 2, 'o'); c.px(30, 9, 'd'); c.px(31, 6, 'd')  # giraffe
        c.box(34, 9, 4, 2, 'e', 's')                                              # rock
        c.rect(1, 12, 38, 2, 'r'); c.rect(1, 13, 38, 1, 'R')
        c.box(1, 14, 38, 7, 'e', 's', 'c')
        c.rect(9, 15, 5, 6, 'o'); c.rect(10, 16, 3, 5, 'R')                        # door
        c.rect(27, 15, 6, 4, 'o'); c.rect(28, 16, 4, 2, 'B')                       # window
        c.palm(3, 21, 9)
        for x in range(16, 24, 2): c.px(x, 20, 'y'); c.px(x + 1, 20, 'k')         # barrier
        c.grass(0, 21, 40, 2)
    draw('kebun-binatang', kebun_binatang)

    def suro_boyo(c):
        # The real statue: a white shark across the top (head left, tail up right) and an upright scaly crocodile
        # biting at it, both white stone among dark grey seaweed blades, on a stone base.
        def blade(x0, height, bend, col='e'):
            for i in range(height):
                t = i / height
                x = x0 + round(bend * t * t)
                c.rect(x, 27 - i, 2 if t < .6 else 1, 1, col)

        for x0, h, b in ((8, 13, -5), (27, 25, 3), (33, 18, 5)): blade(x0, h, b)                     # back blades
        for i in range(22):                                    # shark body, head left, rising to the right
            t = i / 21
            x, y, th = 8 + i, round(11 - 9 * t - 2 * math.sin(t * math.pi)), max(1, round(4 - 3 * t))
            c.rect(x, y, 1, th, 'W'); c.px(x, y + th - 1, 'c') if th > 1 else None
        c.rect(3, 10, 6, 4, 'W'); c.rect(2, 11, 1, 2, 'W'); c.rect(3, 13, 6, 1, 'c')                 # head
        c.rect(4, 12, 5, 1, 'k'); c.px(5, 12, 'W'); c.px(7, 12, 'W'); c.px(5, 10, 'k')               # jaws, eye
        c.rect(10, 6, 1, 3, 'W'); c.px(9, 5, 'W')                                                     # dorsal fin
        c.px(2, 15, 'W'); c.rect(3, 14, 2, 1, 'W')                                                    # pectoral fin
        c.rect(30, 0, 1, 2, 'W'); c.rect(31, 1, 3, 1, 'W'); c.px(29, 0, 'W'); c.px(34, 0, 'W')        # tail flukes
        head = [(12, 7, 2), (12, 8, 4), (13, 9, 5), (14, 10, 6), (15, 11, 7)]                         # snout up-left
        for x, y, w in head: c.rect(x, y, w, 1, 'c'); c.px(x, y, 'W')
        c.px(17, 9, 'k'); c.px(13, 8, 'W')
        for y in range(12, 26):                                # body, upright with a slight sway, scales
            x0 = 16 + round(2 * math.sin((y - 12) / 13 * math.pi))
            for x in range(x0, x0 + 7):
                c.px(x, y, 'W' if x == x0 else ('t' if (x + y) % 2 and x > x0 + 1 else 'c'))
        c.rect(13, 13, 3, 1, 'c'); c.px(12, 12, 'c'); c.rect(24, 15, 2, 1, 'c'); c.px(26, 14, 'c')     # arms
        c.rect(14, 23, 2, 1, 'c'); c.rect(24, 24, 2, 2, 'c')                                          # legs
        for i in range(6): c.rect(15 - i * 2, 26 + i // 3, 3, 1, 'c')                                 # tail sweeps left
        for x0, h, b in ((10, 9, -2), (30, 12, 2)): blade(x0, h, b)                                    # front blades
        c.box(6, 28, 28, 2, 't', 's'); c.box(4, 30, 32, 1, 's')
    draw('patung-suro-boyo', suro_boyo)

    def grha_its(c):
        # Tiered orange roof: a tall pointed crown, a grey clerestory band, a wide flared lower roof, on posts by a pond.
        cx = 19
        c.px(cx, 0, 'k'); c.px(cx, 1, 'r')
        for i in range(12):                                    # crown, steep then flaring
            half = round(i * 0.55 + max(0, i - 7) * 0.6)
            c.rect(cx - half, 2 + i, 2 * half + 1, 1, 'o')
            c.rect(cx + 1 + half // 2, 2 + i, half - half // 2, 1, 'r')
        c.rect(cx - 9, 14, 19, 1, 'W'); c.rect(cx - 8, 15, 17, 2, 'c'); c.windows(cx - 7, 15, 15, 2, 'B', dx=2, wh=1)
        for i in range(5):                                     # lower roof
            half = 12 + i * 2 - (1 if i == 0 else 0)
            c.rect(cx - half, 17 + i, 2 * half + 1, 1, 'o'); c.rect(cx + half // 2, 17 + i, half - half // 2 + 1, 1, 'r')
        c.rect(cx - 19, 22, 39, 1, 'W')
        c.rect(cx - 15, 23, 31, 4, 'c')
        for x in range(cx - 14, cx + 16, 4): c.rect(x, 23, 1, 4, 'e')
        c.rect(cx - 2, 24, 5, 3, 'B'); c.rect(cx - 1, 23, 3, 1, 'B')
        c.palm(cx - 9, 26, 6); c.palm(cx + 8, 26, 5); c.tree(3, 27, 3); c.tree(36, 27, 3)
        c.grass(0, 27, 40, 2); c.water(0, 29, 40, 3)
        for i in range(3): c.rect(cx - 3 + i, 29 + i, 7 - 2 * i, 1, 'o')   # roof reflection
    draw('grha-its', grha_its)

    def infinits(c):
        # The park's letter sign in the real sign's even bold weight: blue "infinITS" and yellow "Park" on a grey
        # wall, a white swoosh panel, flowers in front. The one sprite wider than 40 px (WIDE), so the words stay legible.
        W = c.w
        font = {'i': ["ii", "..", "ii", "ii", "ii", "ii", "ii"],
                'n': [".....", ".....", "nnnn.", "nn.nn", "nn.nn", "nn.nn", "nn.nn"],
                'f': [".fff", "ff..", "ffff", "ff..", "ff..", "ff..", "ff.."], 'I': ["II"] * 7,
                'T': ["TTTTTT", "TTTTTT"] + ["..TT.."] * 5,
                'S': [".SSSS", "SS...", "SS...", ".SSS.", "...SS", "...SS", "SSSS."],
                'P': ["PPPP.", "PP.PP", "PP.PP", "PPPP.", "PP...", "PP...", "PP..."],
                'a': [".....", ".....", ".aaa.", "...aa", ".aaaa", "aa.aa", ".aaaa"],
                'r': ["....", "....", "rrrr", "rr..", "rr..", "rr..", "rr.."],
                'k': ["KK...", "KK...", "KK.KK", "KKKK.", "KKK..", "KK.KK", "KK.KK"]}
        end = c.glyphs(0, 3, "infinITS Park", font, "bbbbbbbb yyyy")
        assert end == W + 1, end                                                  # lettering spans the canvas
        for x in range(0, W, 3):                                                  # legs down to the wall
            if c.g[9][x] != '.': c.px(x, 10, 'e')
        c.box(0, 11, W, 7, 'e', 's', 'c')
        o = W - 40                                                                # swoosh panel at the right end
        c.rect(23 + o, 13, 17, 6, 'W'); c.rect(20 + o, 15, 3, 4, 'W'); c.rect(21 + o, 14, 2, 1, 'W')
        c.rect(20 + o, 19, 20, 1, 'b'); c.rect(30 + o, 14, 4, 1, 'b'); c.rect(30 + o, 16, 7, 1, 'k'); c.rect(25 + o, 17, 4, 1, 'k')
        for i in range((18 + o) // 2): c.rect(1 + i * 2, 18, 2, 2, 'Wyv'[i % 3])
        c.rect(0, 20, W, 2, 'r')
        for xx in range(1, W, 3): c.px(xx, 21, 'R')
    draw('infinits-park', infinits, w=WIDE['infinits-park'])

    def titik_nol(c):
        # The ITS emblem as a monument: an open 7-tooth gear (navy left, light blue right) around the white Tugu
        # and the yellow wijayakusuma, on a dark slab, a cream cap and a stone block with a white plaque.
        cx, cy = 19, 12
        assert gear(c, cx, cy, 6.5, 8.5, 11.5, 7, tooth=0.4) == 7, "the ITS gear has 7 teeth"
        emblem = ["......W......",                              # tugu rising out of the five-petal wijayakusuma
                  "......W......",
                  "......Wt.....",
                  "......Wt.....",
                  "......y......",
                  "..y..yyg..y..",
                  "..yg.yyg.yg..",
                  "y.yg.yyg.yg.y",
                  "yygyyyyyygyyg",
                  ".ggggggggggg.",
                  "...WWWWWWt...",
                  "....WWWWt...."]
        for dy, row in enumerate(emblem):
            for dx, p in enumerate(row):
                if p != '.': c.px(cx - 6 + dx, cy - 6 + dy, p)
        c.box(cx - 8, cy + 9, 17, 2, 'k', None, 'e')           # dark marble slab
        c.box(cx - 7, cy + 11, 15, 1, 'c')
        c.box(cx - 8, cy + 12, 17, 1, 'w', 't')                # cream cap
        c.box(cx - 7, cy + 13, 15, 7, 's', 'e')                # stone block
        c.box(cx - 5, cy + 14, 11, 4, 'W', 't'); c.rect(cx - 4, cy + 15, 9, 1, 't'); c.rect(cx - 3, cy + 16, 7, 1, 't')
        c.box(cx - 9, cy + 20, 19, 2, 's', 'e'); c.box(cx - 11, cy + 22, 23, 1, 'e')
    draw('titik-nol-its', titik_nol)

    def garuda(c):
        # Unair's Garuda Mukti: a grey carved stone stela with a rounded top. The relief is kept abstract (wing
        # and feather texture, a bird head), on a white lettered plinth with flagpoles behind.
        for x, f in ((2, 'rW'), (7, 'yb'), (32, 'yb'), (37, 'rW')):
            c.rect(x, 3, 1, 23, 'c'); c.rect(x + 1, 3, 2, 1, f[0]); c.rect(x + 1, 4, 2, 1, f[1])
        c.dome(19, 9, 8, 'e', 's'); c.box(11, 9, 17, 15, 'e', 's')
        c.rect(18, 4, 3, 13, 'c'); c.rect(18, 4, 3, 1, 't'); c.px(21, 5, 'c'); c.px(19, 5, 'k')   # body and head
        for k in range(6):                                                         # wings
            c.rect(17 - k, 12 - k // 2, 1, 4 + k // 2, 'c'); c.rect(21 + k, 12 - k // 2, 1, 4 + k // 2, 'c')
            c.px(17 - k, 15 + k // 4, 's'); c.px(21 + k, 15 + k // 4, 's')
        for y in range(17, 23):                                                   # feather scales
            for x in range(12 + y % 2, 27, 2): c.px(x, y, 's' if (x + y) % 4 else 'c')
        c.rect(11, 23, 17, 1, 's')
        c.box(3, 24, 34, 4, 'W', 't')
        for x in range(6, 34, 2): c.px(x, 25, 'k')
    draw('garuda-mukti', garuda)

    def cakrawala(c):
        # A long flock of white flying figures rising to the right, carried on thin diagonal poles over a stepped plaza.
        c.box(6, 22, 33, 2, 'e', 's', 'c')
        for k in range(12):
            fx, fy = 8 + round(k * 2.5), 17 - round(k * 1.1)
            c.line(fx - 3, 22, fx + 1, fy + 2, 'c')                                # pole
        for k in range(12):
            fx, fy = 8 + round(k * 2.5), 17 - round(k * 1.1)
            c.rect(fx, fy, 3, 2, 'W'); c.px(fx + 3, fy - 1, 'W'); c.px(fx + 1, fy - 1, 'W'); c.px(fx - 1, fy + 2, 't')
        c.rect(4, 24, 35, 1, 'c'); c.rect(2, 25, 38, 1, 's'); c.rect(0, 26, 40, 1, 'c'); c.rect(0, 27, 40, 1, 't')
        c.palm(3, 23, 12); c.palm(6, 25, 7)
    draw('menggapai-cakrawala', cakrawala)

    def taman_flora(c):
        c.tree(7, 20, 5); c.tree(20, 17, 6, 'G', 'n'); c.tree(32, 20, 5)
        for x in range(1, 39, 3): c.rect(x, 21, 1, 3, 'W')
        c.rect(1, 22, 38, 1, 'W')
        for x, col in ((4, 'r'), (12, 'y'), (17, 'v'), (25, 'r'), (29, 'o'), (35, 'y')): c.px(x, 24, col)
        c.grass(0, 24, 40)
    draw('taman-flora', taman_flora)

    def etnografi(c):
        c.box(6, 15, 28, 9, 'w', 't'); c.windows(8, 17, 24, 5, 'd', dx=4)
        c.hip(14, 5, 12, 5, 'D'); c.hip(9, 10, 22, 5, 'd', 'D')
        c.rect(18, 18, 4, 6, 'D'); c.rect(4, 24, 32, 2, 's')
    draw('museum-etnografi', etnografi)

    def gubeng(c):
        c.box(2, 13, 36, 9, 'W', 't'); c.windows(3, 15, 34, 5, 'k', dx=3)
        c.gable(20, 4, 9, 'R', 'R'); c.box(16, 9, 8, 4, 'W'); c.disc(19, 10, 1, 'k')
        c.rect(0, 11, 40, 2, 'r')
        c.rect(0, 23, 40, 1, 'e'); c.rect(0, 25, 40, 1, 'e')
        for x in range(1, 40, 3): c.rect(x, 22, 1, 4, 'd')
    draw('stasiun-gubeng-lama', gubeng)

    def soepratman(c):
        c.box(8, 14, 22, 10, 'W', 't'); c.hip(10, 9, 18, 5, 'R', 'R')
        c.rect(12, 17, 3, 4, 'b'); c.rect(23, 17, 3, 4, 'b'); c.rect(17, 17, 4, 7, 'D')
        c.flag(32, 9, 15)
        c.grass(4, 24, 32)
    draw('museum-wr-soepratman', soepratman)

    def gelora_10(c):
        # Tambaksari's facade: an orange frame grid with grey athlete-relief panels, a taller striped central bay
        # with an emblem, an orange name band, a balcony and gates.
        c.rect(1, 3, 38, 1, 'e')
        for x in range(1, 39, 4): c.line(x, 3, x + 2, 1, 'e')                     # roof truss
        c.rect(1, 1, 38, 1, 'e')
        for x0 in (0, 26):
            c.box(x0, 4, 14, 20, 'o', 'g')
            c.rect(x0 + 1, 5, 12, 4, 'e')
            for x in range(x0 + 2, x0 + 12, 3): c.px(x, 6, 'W'); c.px(x + 1, 7, 'W'); c.px(x, 8, 'W')   # relief figures
            c.windows(x0 + 1, 10, 12, 6, 'e', dx=3, dy=3, ww=2, wh=2)
            c.rect(x0 + 1, 18, 12, 5, 'c'); c.windows(x0 + 2, 18, 10, 5, 's', dx=2, wh=5)
        c.box(14, 0, 12, 24, 'o', 'g')
        for x in range(15, 25, 3): c.rect(x, 1, 2, 10, 'e')                       # striped bay
        c.rect(19, 4, 2, 3, 'B'); c.px(19, 5, 'y')                                # emblem
        c.rect(15, 12, 10, 2, 'g'); c.windows(16, 12, 8, 2, 'W', dx=2, wh=1)       # name band
        c.rect(15, 15, 10, 1, 'c'); c.rect(15, 18, 10, 5, 'c'); c.windows(16, 18, 8, 5, 's', dx=2, wh=5)
        c.rect(0, 23, 40, 1, 's'); c.tree(4, 23, 3); c.tree(35, 23, 3)
    draw('gelora-10-november', gelora_10)

    def polri(c):
        # Two dark granite slabs with a sword-shaped gap, gold shields, a gold relief band and a gold lotus crown.
        for x0 in (11, 21):
            c.box(x0, 7, 8, 21, 'B', 'k', 'e'); c.rect(x0, 7, 1, 21, 'e')
            for y in range(15, 21, 2): c.rect(x0 + 2, y, 4, 1, 'e')            # carved names
        c.rect(19, 9, 2, 19, 'k')                                               # the gap holds a dark sword
        c.rect(18, 17, 4, 2, 'k'); c.rect(18, 20, 4, 3, 'k'); c.px(19, 8, 'k'); c.px(20, 8, 'k')
        for sx in (13, 23):                                                     # gold shields
            c.rect(sx, 11, 3, 2, 'g'); c.px(sx + 1, 13, 'g'); c.px(sx, 11, 'y'); c.px(sx + 1, 12, 'k')
        c.box(11, 23, 18, 4, 'g', 'd', 'y')                                     # relief band
        for x in range(13, 28, 2): c.rect(x, 24, 1, 3, 'd')
        c.rect(11, 27, 18, 1, 'k')
        c.rect(9, 6, 22, 1, 'g'); c.rect(10, 5, 20, 1, 'y')                     # lotus crown
        for x0, w, top in ((10, 6, 3), (24, 6, 3), (15, 10, 1)):
            for y in range(top, 6): c.rect(x0 + (1 if y == top else 0), y, w - (2 if y == top else 0), 1, 'y')
            c.rect(x0 + w - 1, top + 1, 1, 5 - top, 'g')
        c.rect(19, 0, 2, 1, 'y'); c.px(20, 1, 'g')
        c.box(9, 28, 22, 1, 'c'); c.box(7, 29, 26, 1, 't'); c.box(5, 30, 30, 1, 's')
        c.flag(34, 4, 26); c.grass(1, 31, 38)
    draw('monumen-polri', polri)

    def jalesveva(c):
        # A patina-green naval officer with cap and sword, standing on a round white tower by the water.
        c.rect(18, 0, 4, 1, 'n'); c.rect(17, 1, 6, 1, 'n'); c.px(19, 0, 'g')                        # cap
        c.rect(18, 2, 4, 2, 'l'); c.px(21, 2, 'n'); c.px(21, 3, 'n')                                # face
        c.rect(17, 4, 6, 7, 'l'); c.rect(22, 4, 1, 7, 'n'); c.rect(16, 4, 8, 1, 'l'); c.px(23, 4, 'n')   # jacket
        c.px(18, 6, 'y'); c.px(19, 6, 'y'); c.px(18, 7, 'g'); c.rect(17, 10, 6, 1, 'n')            # medals, hem
        c.rect(16, 5, 1, 5, 'l'); c.rect(23, 5, 1, 5, 'n')                                          # arms
        c.px(15, 9, 'n'); c.px(16, 10, 'n')                                                         # hand on the hilt
        for i in range(6): c.px(15 - i // 2, 11 + i, 'n')                                           # sword
        c.rect(17, 11, 2, 5, 'l'); c.rect(21, 11, 2, 5, 'n'); c.px(17, 15, 'n'); c.px(18, 15, 'n')  # legs
        c.box(14, 16, 12, 1, 'W'); c.box(15, 17, 10, 1, 'c'); c.rect(21, 17, 6, 1, 'b')            # plinth, name
        c.box(13, 18, 14, 2, 'W', 'c'); c.windows(14, 19, 12, 1, 'k', dx=2, wh=1)
        c.box(12, 20, 16, 2, 'W', 'c')
        c.box(9, 22, 22, 1, 'W'); c.box(10, 23, 20, 1, 'c')                                         # flared ledge
        c.box(11, 24, 18, 4, 'W', 'c'); c.windows(12, 24, 16, 3, 'B', dx=2, wh=3)
        c.rect(11, 28, 18, 1, 'c')
        c.box(11, 29, 18, 3, 'W', 'c'); c.windows(12, 29, 16, 3, 't', dx=2, wh=3); c.windows(13, 30, 14, 1, 'B', dx=4, wh=1)
        c.box(3, 32, 34, 1, 'c'); c.tree(5, 32, 3); c.tree(34, 32, 3)
        c.water(0, 33, 40, 2)
    draw('monumen-jalesveva', jalesveva)

    def taman_suroboyo(c):
        # Kenjeran's coastal park: the sea behind, a tall twisting green statue on a round plinth,
        # a checkered plaza, and the "taman Suroboyo" letters along the front wall.
        c.water(0, 8, 40, 5)
        for x in (3, 11, 30, 36): c.rect(x, 9, 3, 1, 'W'); c.px(x + 1, 8, 'r')       # boats
        c.grass(0, 13, 40, 13)
        for y in range(1, 19):                                                    # twisting statue
            s = round(2 * math.sin(y / 2.6))
            c.rect(17 + s, y, 3, 1, 'G'); c.rect(20 - s, y, 3, 1, 'n')
        c.px(17, 0, 'G'); c.px(16, 1, 'G'); c.px(23, 0, 'n'); c.px(24, 1, 'n')       # fin tips
        c.px(18, 6, 'W'); c.px(22, 11, 'W'); c.px(19, 15, 'W')
        c.rect(15, 18, 10, 1, 'W'); c.box(14, 19, 12, 2, 'c', 't'); c.rect(13, 21, 14, 1, 's')
        for y in range(22, 26):                                                   # checkered plaza
            for x in range(6, 34): c.px(x, y, 'e' if (x // 2 + y) % 2 else 'c')
        c.tree(3, 24, 3); c.tree(36, 24, 3)
        for i in range(5): c.rect(4 + i * 2, 26, 1, 2, 'r')                        # taman
        for i in range(8): c.rect(16 + i * 2, 26, 1, 2, 'W')                       # Suroboyo
        c.rect(0, 28, 40, 2, 'e'); c.rect(0, 28, 40, 1, 'c')
    draw('taman-suroboyo', taman_suroboyo)

    def mastrip(c):
        # Four dark bronze student soldiers on a white angular pedestal with dark panels, "MONUMEN TRIP" in front.
        c.tree(4, 26, 4); c.tree(35, 26, 4)
        def figure(x, top, w=4, legs=4, head=2):               # dark bronze figure: head, shoulders, body, legs
            hx = x + (w - head) // 2
            c.rect(hx, top, head, head, 'e')
            c.rect(x, top + head, w, 12 - top - head - legs + 1, 'e'); c.rect(x, top + head, 1, 12 - top - head - legs + 1, 's')
            c.rect(x, 13 - legs, 1, legs, 's'); c.rect(x + w - 1, 13 - legs, 1, legs, 'e')
        figure(18, 1)                                                                               # leader
        c.rect(22, 0, 1, 4, 'e')                                                  # pointing up
        figure(11, 3, 3)                                                                            # arm raised forward
        c.px(10, 4, 'e'); c.px(9, 3, 'e'); c.px(8, 2, 'e')
        figure(15, 7, 2, 2)                                                                         # child
        figure(25, 3)                                                                               # rifleman
        for i in range(7): c.px(23 + i, 11 - i, 'D')
        c.box(9, 13, 22, 2, 'W', 'c'); c.rect(11, 15, 18, 1, 'c')                                   # top slab
        c.rect(18, 16, 4, 9, 'W'); c.rect(21, 16, 1, 9, 'c')                                        # central pillar
        for i in range(9):                                                                          # flared legs
            c.rect(13 - i // 4, 16 + i, 2, 1, 'W'); c.rect(25 + i // 4, 16 + i, 2, 1, 'c')
            c.rect(15 - i // 4, 16 + i, 3 + i // 4, 1, 'k') if i > 1 else None
            c.rect(22, 16 + i, 3 + i // 4, 1, 'k') if i > 1 else None
        c.box(16, 21, 8, 4, 'W', 't'); c.rect(17, 22, 6, 1, 's')                                    # plaque
        c.rect(7, 25, 26, 1, 'k')
        for i in range(12): c.rect(3 + i * 3, 26, 2, 2, 'W')                                       # letter row
        c.grass(1, 28, 38)
    draw('monumen-mastrip', mastrip)

    def pelangi(c):
        # A row of parallel slanted fins rising left to right over a fountain pool, lit in rainbow colours at night.
        for i, col in enumerate('vvbbllGyyoo'):
            x0, h = 2 + i * 3, 5 + i * 2
            for j in range(h): c.rect(x0 + j // 4, 25 - j, 2, 1, col)
            c.px(x0 + 1, 24, 'W'); c.px(x0 + 2, 23, 'l')                       # spray at the foot
        c.rect(0, 26, 40, 1, 'c'); c.water(0, 27, 40, 2); c.rect(0, 29, 40, 1, 's')
        c.grass(0, 30, 40, 2)
        c.rect(3, 30, 16, 1, 'r'); c.rect(21, 30, 16, 1, 'y')
    draw('taman-pelangi', pelangi)

    def mangrove(c, tower=False):
        c.water(0, 20, 40, 6)
        for cx in (6, 16, 31):
            c.disc(cx, 10, 5, 'n'); c.disc(cx + 2, 9, 2, 'G')
            for dx in (-3, -1, 1, 3): c.rect(cx + dx, 14, 1, 7, 'd')
            c.rect(cx - 3, 19, 7, 1, 'D')
        c.rect(0, 22, 40, 1, 'd'); c.rect(0, 23, 40, 1, 'D')
        for x in range(2, 40, 5): c.rect(x, 22, 1, 3, 'D')
        if tower:
            c.rect(22, 4, 1, 18, 'D'); c.rect(27, 4, 1, 18, 'D'); c.rect(21, 3, 8, 3, 'd'); c.hip(22, 0, 6, 3, 'R')
            for y in (9, 14, 19): c.rect(22, y, 6, 1, 'd')
    draw('mangrove-gunung-anyar', lambda c: mangrove(c))
    draw('mangrove-wonorejo', lambda c: mangrove(c, tower=True))

    def waduk(c, reeds=False):
        c.grass(0, 14, 40, 2); c.water(0, 16, 40, 8)
        c.box(13, 8, 14, 10, 'c', 't'); c.rect(15, 11, 3, 7, 'e'); c.rect(22, 11, 3, 7, 'e')
        c.hip(14, 5, 12, 3, 'b', 'B'); c.rect(9, 17, 22, 2, 's')
        if reeds:
            for x in (3, 5, 33, 35, 37): c.rect(x, 11, 1, 6, 'G'); c.px(x, 10, 'd')
        else:
            c.tree(4, 14, 3); c.tree(35, 14, 3)
    draw('waduk-kedurus', lambda c: waduk(c))
    draw('waduk-jugrug', lambda c: waduk(c, reeds=True))

    def hutan(c):
        for cx, base, r, leaf in ((6, 24, 5, 'N'), (34, 24, 5, 'N'), (13, 22, 6, 'n'), (27, 22, 6, 'n'), (20, 20, 7, 'G')):
            c.tree(cx, base, r, leaf, 'N')
        c.grass(0, 24, 40)
    draw('hutan-kota-unesa', hutan)

    def danau_unesa(c):
        c.grass(0, 14, 40, 12); c.water(3, 17, 34, 8)
        c.rect(23, 9, 1, 8, 'd'); c.rect(31, 9, 1, 8, 'd'); c.hip(24, 5, 7, 4, 'R', 'R'); c.rect(22, 16, 11, 1, 'd')
        c.tree(6, 15, 4); c.tree(13, 13, 3)
    draw('danau-unesa', danau_unesa)

    def puspa_raya(c):
        # Citraland's Square Park: tall trees, a low stone sign wall with white letters, a trimmed hedge, orange posts.
        c.tree(7, 18, 6); c.tree(20, 16, 7, 'G', 'n'); c.tree(33, 18, 6)
        c.grass(0, 18, 40, 9)
        c.box(5, 20, 26, 4, 's', 'e', 't')
        for x0, n in ((7, 6), (15, 4)):                                           # SQUARE PARK
            for i in range(n): c.rect(x0 + i, 21, 1, 2, 'W') if i % 2 == 0 else c.px(x0 + i, 21, 'W')
        for x in range(21, 29, 2): c.px(x, 22, 'W')
        c.rect(0, 24, 40, 2, 'n')                                                 # hedge
        for x in range(1, 40, 3): c.px(x, 24, 'G')
        c.rect(34, 20, 1, 4, 'o'); c.rect(37, 20, 1, 4, 'o')
    draw('taman-puspa-raya', puspa_raya)

    def gbt(c):
        # Bung Tomo stadium: a red roof canopy over the oval stands, a green-and-white facade with green pylons.
        c.ellipse(19.5, 10, 19.5, 8, 'r')
        c.ellipse(19.5, 9, 14, 5, 'n'); c.ellipse(19.5, 7, 9, 2.4, 'y')          # back stands
        c.ellipse(19.5, 10, 8, 2.5, 'G')                                          # pitch
        c.ellipse(19.5, 10, 19.5, 8, 'r', rows=(12, 18))                          # front roof
        for x in range(4, 37, 4): c.px(x, 12 + abs(x - 19) // 6, 'R')
        c.box(1, 17, 38, 8, 'W', 't')
        for x in range(2, 38, 6): c.box(x, 16, 2, 9, 'n', 'N')                     # green pylons
        for x in range(5, 36, 6): c.rect(x, 19, 2, 2, 'r'); c.rect(x, 22, 3, 1, 'B')
        c.rect(0, 25, 40, 1, 's')
    draw('gelora-bung-tomo', gbt)

    def tandes(c):
        c.box(8, 13, 16, 9, 'w', 't'); c.windows(10, 15, 12, 5, 'k', dx=3)
        c.hip(9, 10, 14, 3, 'R', 'R'); c.rect(24, 14, 14, 1, 'b'); c.rect(25, 15, 1, 7, 'e'); c.rect(36, 15, 1, 7, 'e')
        c.rect(14, 8, 4, 2, 'W'); c.rect(1, 23, 38, 1, 'e'); c.rect(1, 25, 38, 1, 'e')
        for x in range(2, 39, 3): c.rect(x, 22, 1, 4, 'd')
    draw('stasiun-tandes', tandes)

    def kapasan(c):
        # Pasar Surya Kapasan: a glass entrance tower under a slanted dark canopy, blue and maroon pillars,
        # silver wings with louvres, a pink sign band and side stairs.
        for x0 in (1, 26):                                                     # wings
            c.box(x0, 7, 13, 17, 'W', 'c', 'c')
            c.rect(x0 + 2, 9, 3, 4, 's'); c.rect(x0 + 8, 9, 3, 4, 's')
            for y in (10, 12): c.rect(x0 + 2, y, 3, 1, 'e'); c.rect(x0 + 8, y, 3, 1, 'e')
            c.rect(x0, 14, 13, 2, 'p'); c.rect(x0, 16, 13, 2, 's'); c.rect(x0, 17, 13, 1, 'e')
            c.rect(x0, 18, 13, 6, 'c'); c.windows(x0 + 1, 19, 11, 4, 'k', dx=3, wh=4)
        for x in (1, 7, 32, 38): c.rect(x, 6, 1, 9, 'R'); c.px(x, 5, 'y')                 # facade fins
        for i in range(6): c.rect(5 + i, 23 - i, 2, 1, 'e'); c.rect(33 - i, 23 - i, 2, 1, 'e')  # stairs
        c.rect(14, 4, 1, 20, 'R'); c.rect(25, 4, 1, 20, 'R')                               # tower
        c.rect(15, 4, 2, 20, 'b'); c.rect(23, 4, 2, 20, 'b'); c.rect(15, 4, 1, 20, 'l')
        c.rect(17, 4, 6, 5, 'c'); c.windows(17, 5, 6, 4, 's', dx=1, dy=2, wh=1)
        c.rect(17, 9, 6, 15, 'B'); c.windows(17, 12, 6, 12, 'b', dx=1, dy=4, wh=1); c.rect(19, 9, 1, 15, 'b')
        c.rect(17, 21, 6, 3, 'k')
        for y in range(3): c.rect(11 + y, y, 16, 1, 'e')                                  # slanted canopy
        c.rect(12, 3, 16, 1, 's')
        c.rect(0, 24, 40, 2, 's'); c.tree(3, 24, 2)
    draw('pasar-kapasan', kapasan)

    def blauran(c):
        # Pasar Blauran Baru: a red cylindrical tower with a yellow cap, a yellow-and-white striped facade with a
        # blue louvre band, and a dark row of stalls under a brown awning.
        c.box(3, 2, 5, 22, 'r', 'R'); c.rect(3, 0, 5, 2, 'y'); c.rect(7, 0, 1, 2, 'g'); c.px(5, 0, 'W')
        for x in range(8, 38): c.rect(x, 5, 1, 11, 'y' if ((x - 8) // 4) % 2 == 0 else 'W')
        c.rect(8, 4, 30, 1, 'c')
        c.rect(14, 7, 14, 3, 'b'); c.rect(14, 8, 14, 1, 'B')                       # louvres
        c.rect(30, 6, 6, 5, 'e'); c.rect(31, 7, 4, 3, 'W')                         # empty sign frame
        for x in range(12, 30, 2): c.px(x, 12, 'D'); c.px(x, 14, 'D')              # PASAR BLAURAN BARU
        c.rect(1, 16, 38, 2, 'd'); c.rect(1, 17, 38, 1, 'D')                       # awning
        c.rect(1, 18, 38, 6, 'k'); c.rect(19, 18, 2, 6, 'd')
        for i, col in enumerate('rbyWGvory'):
            x = 2 + i * 4 + (2 if i > 4 else 0)
            c.rect(x, 21, 3, 3, col); c.px(x + 1, 20, col)
        c.rect(0, 24, 40, 1, 's')
    draw('pasar-blauran', blauran)

    def menara_suar(c):
        c.water(0, 24, 40, 2); c.box(11, 21, 18, 3, 's', 'e')
        for i in range(17):
            w = 6 + i // 3; x = 20 - w // 2; c.rect(x, 4 + i, w, 1, 'r' if (i // 4) % 2 == 0 else 'W')
        c.box(17, 1, 6, 3, 'y'); c.rect(16, 0, 8, 1, 'k'); c.rect(15, 4, 10, 1, 'k')
        c.px(13, 2, 'y'); c.px(26, 2, 'y'); c.px(12, 1, 'y'); c.px(27, 1, 'y')
    draw('menara-suar', menara_suar)

    def jangkar(c):
        # Taman Jangkar: a striped futsal pitch behind a fence, and big colourful letters "Jangkar" lying in the grass.
        for x in range(6, 34, 3): c.rect(x, 5, 3, 9, 'G' if (x // 3) % 2 else 'n')     # pitch stripes
        c.frame(6, 5, 28, 9, 'W'); c.rect(19, 5, 1, 9, 'W'); c.disc(19, 9, 1, 'W'); c.px(19, 9, 'G')
        c.rect(5, 8, 1, 3, 'W'); c.rect(34, 8, 1, 3, 'W')                          # goals
        for x in (4, 35): c.rect(x, 2, 1, 12, 'e')
        c.rect(4, 2, 32, 1, 'e')
        c.grass(0, 14, 40, 12)
        c.rect(0, 15, 40, 2, 'c')                                                 # path
        c.tree(3, 16, 3); c.tree(36, 16, 3)
        font = {'J': ["JJJ", "..J", "..J", "J.J", ".J."], 'a': ["aa.", "..a", "aaa", "a.a", "aaa"],
                'n': ["...", "nn.", "n.n", "n.n", "n.n"], 'g': ["ggg", "g.g", "ggg", "..g", "gg."],
                'k': ["k..", "k.k", "kk.", "k.k", "k.k"], 'r': ["..", "rr", "r.", "r.", "r."]}
        c.glyphs(5, 19, "Jangkar", font, "yGrbrWp", gap=2)
        for y in range(23, 18, -1):                                               # drop shadows
            for xx in range(4, 36):
                if c.g[y][xx] in 'yGrbWp' and c.g[y + 1][xx + 1] == 'n': c.px(xx + 1, y + 1, 'N')
    draw('taman-jangkar', jangkar)

    def simo(c):
        # Pasar Simo: low stalls under rusty tin roofs, a terracotta house roof behind, a blue-and-yellow sign,
        # banana bunches, a black water tank and a tin counter.
        c.hip(23, 0, 14, 4, 'r', 'R'); c.box(22, 4, 17, 3, 'W', 't')
        for x in range(0, 40): c.rect(x, 7 + (x // 3) % 2, 1, 2, 'd' if (x // 3) % 2 else 'D')   # tin roofs
        c.box(3, 1, 13, 7, 'y', 'g'); c.rect(3, 1, 13, 2, 'b'); c.frame(3, 1, 13, 7, 'W')
        for x in range(5, 14, 2): c.px(x, 4, 'k'); c.px(x, 6, 'b')
        c.rect(1, 10, 38, 12, 'D'); c.rect(1, 10, 38, 1, 'k')
        for x0 in (2, 5):                                                          # banana bunches
            for y in range(11, 19, 2): c.rect(x0, y, 2, 2, 'y'); c.px(x0 + 1, y + 1, 'G')
        c.box(10, 12, 4, 6, 'k', None, 'e'); c.rect(10, 11, 4, 1, 'e')            # water tank
        c.rect(16, 13, 10, 1, 'd'); c.px(17, 12, 'r'); c.px(20, 12, 'o'); c.px(23, 12, 'G')
        c.box(17, 16, 10, 5, 'c', 't')                                            # tin counter
        c.rect(30, 12, 1, 6, 'W'); c.rect(32, 12, 2, 4, 'b'); c.rect(35, 12, 2, 5, 'W')   # hanging clothes
        c.rect(0, 22, 40, 1, 's')
    draw('pasar-simo', simo)

    def bulak_banteng(c):
        # coastal fish market: low shed, fish on a line, a perahu pulled up in front
        c.box(5, 9, 28, 9, 'w', 't'); c.hip(6, 5, 26, 4, 'b', 'B')
        c.rect(7, 11, 24, 1, 'k')
        for x in range(8, 30, 4): c.rect(x, 12, 2, 4, 'l'); c.px(x, 16, 'b'); c.px(x + 1, 13, 'k')
        c.water(0, 22, 40, 4)
        c.rect(8, 19, 24, 3, 'r'); c.rect(10, 22, 20, 1, 'R'); c.rect(6, 18, 3, 2, 'r'); c.rect(31, 18, 3, 2, 'r')
        c.rect(12, 19, 16, 1, 'y'); c.rect(20, 12, 1, 7, 'd')
    draw('pasar-bulak-banteng', bulak_banteng)

    def kendangsari(c):
        # Pasar Kendangsari: a low shed under a green corrugated roof, a blue-white-yellow sign board,
        # bananas hanging in the dark interior, and a yellow wavy fence in front.
        c.hip(5, 1, 30, 6, 'n', 'N')
        for y in range(1, 7):                                                     # corrugation ribs
            for x in range(1, 40, 2): c.px(x, y, 'G') if c.g[y][x] == 'n' else None
        c.rect(0, 7, 40, 1, 'c')
        c.rect(2, 8, 36, 13, 'k')
        for x in (2, 37): c.rect(x, 8, 1, 13, 'e')
        for x0 in (4, 7):
            for y in range(9, 15, 2): c.rect(x0, y, 2, 2, 'y'); c.px(x0 + 1, y + 1, 'g')
        c.rect(29, 9, 3, 4, 'G'); c.rect(33, 9, 2, 5, 'r')                         # hanging clothes
        c.rect(26, 15, 10, 1, 'd'); c.px(27, 14, 'o'); c.px(30, 14, 'y'); c.px(33, 14, 'W')
        c.rect(11, 9, 14, 2, 'b'); c.rect(11, 11, 14, 2, 'W'); c.rect(11, 13, 14, 3, 'y')    # sign
        c.frame(11, 9, 14, 7, 'W'); c.rect(14, 11, 4, 1, 'b'); c.rect(18, 11, 3, 1, 'o'); c.rect(13, 14, 10, 1, 'k')
        c.rect(1, 18, 38, 1, 'y'); c.rect(1, 21, 38, 1, 'y')                      # fence rails
        for x in range(1, 39, 2): c.rect(x, 17 + (x // 2) % 2, 1, 4, 'y'); c.px(x, 21, 'g')
        c.rect(0, 22, 40, 1, 's')
    draw('pasar-kendangsari', kendangsari)

    def brilian(c):
        c.box(4, 11, 32, 12, 'c', 't'); c.dome(20, 12, 15, 'b', 'B'); c.dome(20, 12, 12, 'l')
        c.rect(4, 14, 32, 2, 'r'); c.windows(6, 17, 28, 5, 'b', dx=4)
        c.rect(17, 18, 6, 5, 'D'); c.rect(2, 23, 36, 2, 's')
    draw('brilian-stadium', brilian)
    return S


def png(grid, scale=1):
    im = Image.new('RGBA', (len(grid[0]), len(grid)), (0, 0, 0, 0))
    for y, row in enumerate(grid):
        for x, ch in enumerate(row):
            if ch in P: im.putpixel((x, y), P[ch] + (255,))
    return im.resize((im.width * scale, im.height * scale), Image.NEAREST) if scale > 1 else im


def main():
    catalog = json.loads((ROOT / "content" / "places" / "surabaya-landmarks.json").read_text(encoding="utf-8"))["landmarks"]
    sprites = build()
    missing = [l["id"] for l in catalog if l["id"] not in sprites]
    assert not missing, f"no sprite for {missing}"
    OUT.mkdir(parents=True, exist_ok=True)
    for lid, grid in sprites.items():
        assert len(grid[0]) <= WIDE.get(lid, 40) + 2 and len(grid) <= 38, lid  # canvas plus outline
        png(grid).save(OUT / f"{lid}.png")
    # QA sheet: 6 columns, number + name under each sprite at 4x.
    cols, cw, ch = 6, 200, 190
    sheet = Image.new('RGB', (cols * cw, math.ceil(len(catalog) / cols) * ch), P['w'])
    d = ImageDraw.Draw(sheet)
    for i, l in enumerate(catalog):
        x, y = (i % cols) * cw, (i // cols) * ch
        im = png(sprites[l["id"]], 4 if len(sprites[l["id"]][0]) <= 42 else 3)
        sheet.paste(im, (x + (cw - im.width) // 2, y + 150 - im.height), im)
        d.text((x + 8, y + 158), f"#{i + 1:02d} {l['name'][:28]}", fill=P['k'])
    QA.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(QA)
    print(len(sprites), "sprites ->", OUT.relative_to(ROOT), "| sheet", QA.relative_to(ROOT))


if __name__ == "__main__":
    main()
