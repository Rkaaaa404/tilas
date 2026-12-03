"""Draws the 44 landmark pixel sprites (content/sprites/landmarks/<id>.png) and a QA sheet (art/qa/landmarks-sheet.png).

Original pixel art in the Tilas palette, drawn from each landmark's public silhouette, not traced from photos.
Tugu Pahlawan, Jembatan Merah and Balai Pemuda are the hand-drawn grids approved in design/tilas-wireframe.figcraft;
the rest are composed from shared shapes (shaded boxes, gables, domes, trees, water) and get an automatic ink outline.
Run from the repo root: py scripts/draw_landmark_sprites.py
"""
import json
import math
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "content" / "sprites" / "landmarks"
QA = ROOT / "art" / "qa" / "landmarks-sheet.png"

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


# ---- The three approved hand-drawn grids (already outlined). ----
TUGU = ["..........kk..........", ".........kWWk.........", "........kWWWWk........", "........kWWWtk........",
        *[".........kWtk........."] * 8, *["........kWWttk........"] * 3, *[".......kWWWtttk......."] * 2,
        *["......kWWWWttttk......"] * 2, ".....kkkkkkkkkkkk.....", ".....ksssssssssssk....", "....kttttttttttttk....",
        "...kttttttttttttttk...", "...kssssssssssssssk...", "..kkkkkkkkkkkkkkkkkk..", "..knnnnnnnnnnnnnnnnk..",
        "..kkkkkkkkkkkkkkkkkk.."]
JEMBATAN = ["...k..........................k...", "..krk.....k.....k.....k......krk..",
            "..krrk...krk...krk...krk....krrk..", "..krRrkkkrRrkkkrRrkkkrRrkkkkrRrk..",
            "..krkrRrrrkrRrrrkrRrrrkrRrrrrkrk..", "..krk.krRrk.krRrk.krRrk.krRrkkrk..",
            "..krk..krk...krk...krk...krk.krk..", "kkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkk",
            "krrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrk", "kRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRk",
            "kkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkk", "btk.......................btk..ttk",
            "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "blbbbbblbbbbbbblbbbbbbblbbbbbblbbb",
            "bbbblbbbbbbblbbbbbbblbbbbbbblbbbbb"]
BALAI = ["....kk......................kk....", "...kRRk....................kRRk...", "..kRRRRk..................kRRRRk..",
         "..kRRRRk..................kRRRRk..", "..kkkkkk...kkkkkkkkkkkk...kkkkkk..", "..kWWWWk..kRRRRRRRRRRRRk..kWWWWk..",
         "..kWkkWk.kRRRRRRRRRRRRRRk.kWkkWk..", "..kWkkWkkkkkkkkkkkkkkkkkkkkWkkWk..", "..kWWWWkWWWWWWWWWWWWWWWWWWkWWWWk..",
         "..kWkkWkWkkWWkkWWkkWWkkWWkWkkWWk..", "..kWkkWkWkkWWkkWWkkWWkkWWkWkkWWk..", "..kWWWWkWWWWWWWWWWWWWWWWWWkWWWWk..",
         "..kWkkWkWkkWWkkWkkkkWkkWWkWkkWWk..", "..kWkkWkWkkWWkkWkddkWkkWWkWkkWWk..", "..kWWWWkWWWWWWWWkddkWWWWWWkWWWWk..",
         "..kkkkkkkkkkkkkkkddkkkkkkkkkkkkk..", ".ktttttttttttttttttttttttttttttk..", "kkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkk.",
         ".nnnnnnn..................nnnnnnn."]


def colonial(c, x, y, w, h, roof='R', wall='W', win='k'):
    c.box(x, y, w, h, wall, 't')
    c.windows(x + 1, y + 1, w - 2, h - 2, win)
    c.hip(x + 1, y - 2, w - 2, 2, roof, 'R')


def market(c, awning=('r', 'W'), goods=None):
    c.box(4, 12, 30, 12, 'w', 't')
    for i in range(30): c.rect(4 + i, 9, 1, 3, awning[(i // 3) % 2])
    c.hip(6, 6, 26, 3, 'R', 'R')
    c.rect(8, 15, 22, 1, 'd'); c.rect(8, 16, 1, 7, 'd'); c.rect(29, 16, 1, 7, 'd')
    for i, col in enumerate(goods or 'oyGr'):
        c.box(10 + i * 5, 19, 4, 3, col)
    c.rect(2, 24, 34, 2, 's')


def stadium(c, roof, field='n', lights=True):
    c.box(3, 12, 34, 10, 'w', 't')
    c.rect(3, 9, 34, 3, roof); c.rect(5, 8, 30, 1, roof)
    for x in range(5, 36, 3): c.rect(x, 14, 1, 6, 's')
    c.rect(8, 20, 24, 2, field)
    if lights:
        for x in (1, 38):
            c.rect(x, 3, 1, 19, 'e'); c.rect(x - 1, 2, 3, 2, 'y')


def build():
    S = {}

    def draw(lid, fn, w=40, h=36):
        c = Canvas(w, h); fn(c); S[lid] = outline(c.text())

    S['tugu-pahlawan'] = TUGU
    S['jembatan-merah'] = JEMBATAN
    S['balai-pemuda'] = BALAI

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
        c.box(4, 12, 28, 12, 'W', 't'); c.windows(5, 14, 26, 8, 'b', dx=3)
        c.box(28, 2, 8, 22, 'W', 't'); c.windows(29, 6, 6, 16, 'b', dx=2)
        c.rect(27, 0, 10, 2, 'r'); c.rect(29, 4, 6, 1, 'r'); c.rect(4, 11, 24, 1, 'r')
        c.rect(2, 24, 36, 2, 's')
    draw('museum-surabaya', siola)

    def kebun_binatang(c):
        c.tree(5, 22, 4); c.tree(34, 22, 4)
        c.rect(10, 10, 3, 14, 'd'); c.rect(27, 10, 3, 14, 'd'); c.rect(9, 7, 22, 4, 'n'); c.rect(9, 7, 22, 1, 'G')
        c.rect(13, 8, 14, 2, 'y')
        # giraffe peeking through the gate
        c.rect(19, 3, 2, 15, 'o'); c.box(17, 1, 5, 3, 'o'); c.px(18, 0, 'D'); c.px(21, 0, 'D'); c.px(18, 2, 'k')
        c.px(19, 6, 'd'); c.px(20, 10, 'd'); c.px(19, 14, 'd')
        c.box(15, 17, 10, 5, 'o'); c.px(17, 18, 'd'); c.px(22, 19, 'd')
        c.rect(16, 22, 1, 2, 'o'); c.rect(23, 22, 1, 2, 'o')
        c.grass(0, 24, 40)
    draw('kebun-binatang', kebun_binatang)

    def suro_boyo(c):
        # shark (blue-grey) arcing over the crocodile (green), on a round pedestal
        # shark rises from the left, head at the top centre
        for i in range(13):
            y = 18 - int(14 * math.sin(i / 24 * math.pi)); c.rect(5 + i, y, 3, 4, 'b'); c.px(5 + i, y + 3, 'l')
        c.rect(9, 7, 2, 3, 'b'); c.px(9, 6, 'b')                         # dorsal fin
        c.rect(3, 17, 2, 3, 'b'); c.rect(2, 15, 2, 2, 'b'); c.rect(2, 20, 2, 2, 'b')  # tail
        c.px(17, 6, 'k'); c.rect(18, 8, 2, 1, 'W')                         # eye, teeth
        # crocodile rises from the right, snout meeting the shark
        for i in range(14):
            y = 19 - int(14 * math.sin(i / 26 * math.pi)); c.rect(34 - i, y, 3, 4, 'n'); c.px(34 - i, y, 'N' if i % 2 else 'G')
        c.rect(18, 9, 4, 2, 'n'); c.rect(19, 11, 2, 1, 'W'); c.px(22, 8, 'k')  # snout, teeth, eye
        c.rect(35, 21, 4, 2, 'n'); c.rect(29, 22, 2, 2, 'N'); c.rect(33, 22, 2, 2, 'N')  # tail, legs
        c.box(8, 20, 24, 3, 't', 's'); c.box(5, 23, 30, 3, 's', 'e')
    draw('patung-suro-boyo', suro_boyo)

    def grha_its(c):
        c.box(3, 14, 34, 10, 'c', 't'); c.windows(4, 16, 32, 6, 'b', dx=2, wh=3)
        c.dome(20, 15, 12, 'b', 'B'); c.dome(20, 15, 9, 'l')
        for x in range(10, 31, 4): c.rect(x, 7, 1, 8, 'b')
        c.rect(1, 24, 38, 2, 's')
    draw('grha-its', grha_its)

    def infinits(c):
        c.grass(1, 10, 38, 14)
        for cx in (12, 27):
            c.disc(cx, 17, 6, 'b'); c.disc(cx, 17, 2, 'n')
        c.rect(17, 16, 6, 3, 'b'); c.rect(8, 15, 3, 1, 'l'); c.rect(25, 19, 3, 1, 'l')
        c.tree(4, 13, 3); c.tree(36, 13, 3); c.tree(20, 11, 2)
    draw('infinits-park', infinits)

    def titik_nol(c):
        # The ITS emblem as a monument: a two-tone blue gear (Techno-Shield) holding the white Tugu Pahlawan
        # and the gold wijayakusuma flower, raised on a stone plinth.
        cx, cy = 19, 13
        for k in range(10):                                    # gear teeth
            a = k * math.pi / 5
            tx, ty = cx + round(12 * math.cos(a)), cy + round(12 * math.sin(a))
            c.rect(tx - 1, ty - 1, 3, 3, 'B')
        c.disc(cx, cy, 11, 'B'); c.disc(cx, cy, 9, 'b'); c.disc(cx, cy, 7, 'l')
        c.rect(cx, cy - 7, 1, 11, 'W'); c.rect(cx - 1, cy - 8, 3, 2, 'W'); c.px(cx, cy - 9, 'W')   # tugu
        c.rect(cx - 1, cy + 1, 3, 3, 'W'); c.rect(cx - 2, cy + 4, 5, 1, 't')
        for dx, dy in ((-3, 4), (3, 4), (-2, 6), (2, 6), (0, 7)): c.px(cx + dx, cy + dy, 'g')    # wijayakusuma
        c.px(cx - 4, cy + 3, 'y'); c.px(cx + 4, cy + 3, 'y')
        c.box(cx - 3, cy + 12, 7, 4, 'c', 't')                 # neck
        c.box(cx - 9, cy + 16, 19, 3, 't', 's'); c.box(cx - 12, cy + 19, 25, 2, 's', 'e')
        c.grass(cx - 15, cy + 21, 31)
    draw('titik-nol-its', titik_nol)

    def garuda(c):
        c.box(13, 18, 14, 3, 'b', 'B'); c.box(10, 21, 20, 4, 't', 's')
        c.rect(18, 4, 4, 14, 'g'); c.rect(19, 1, 2, 3, 'g'); c.px(21, 2, 'o'); c.px(19, 2, 'k')
        for i in range(8):
            c.rect(17 - i * 2, 9 - i, 2, 4, 'g'); c.rect(21 + i * 2, 9 - i, 2, 4, 'g')
            if i % 2: c.px(17 - i * 2, 12 - i, 'o'); c.px(22 + i * 2, 12 - i, 'o')
        c.rect(16, 14, 8, 3, 'y'); c.rect(18, 17, 1, 1, 'g'); c.rect(21, 17, 1, 1, 'g')
    draw('garuda-mukti', garuda)

    def cakrawala(c):
        c.box(10, 22, 20, 3, 't', 's')
        for i in range(20):
            x = 18 + int(4 * math.sin(i / 19 * math.pi)); c.rect(x, 21 - i, 3, 1, 'W'); c.px(x + 2, 21 - i, 't')
        c.rect(23, 3, 2, 6, 'W'); c.rect(25, 1, 2, 3, 'W')
        c.px(28, 0, 'y'); c.rect(27, 1, 3, 1, 'y'); c.px(28, 2, 'y')
        c.grass(6, 25, 28)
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

    draw('gelora-10-november', lambda c: stadium(c, 'g'))

    def polri(c):
        c.box(8, 22, 24, 3, 't', 's'); c.box(12, 18, 16, 4, 'c', 't')
        c.box(17, 4, 6, 14, 'W', 't'); c.rect(17, 3, 6, 1, 'B')
        c.disc(19, 9, 2, 'g'); c.px(19, 9, 'B')
        c.rect(14, 19, 12, 1, 'B'); c.grass(4, 25, 32)
    draw('monumen-polri', polri)

    def jalesveva(c):
        c.water(0, 23, 40, 3)
        c.box(9, 14, 22, 9, 't', 's'); c.rect(9, 14, 22, 1, 'c'); c.windows(11, 16, 18, 5, 's', dx=4)
        c.rect(18, 3, 4, 11, 'N'); c.disc(19, 2, 2, 'N'); c.rect(17, 1, 5, 1, 'W')
        c.rect(16, 5, 2, 6, 'N'); c.rect(22, 5, 2, 6, 'N')
    draw('monumen-jalesveva', jalesveva)

    def jembatan_suroboyo(c):
        c.water(0, 20, 40, 5)
        for cx in (12, 28):
            for i in range(-7, 8):
                c.px(cx + i, 8 + (i * i) // 7, 'r')
                c.px(cx + i, 9 + (i * i) // 7, 'r')
        c.rect(0, 16, 40, 2, 'c'); c.rect(0, 18, 40, 1, 's')
        for x in range(2, 40, 4): c.px(x, 15, 'y')
        for x in (5, 19, 21, 35): c.rect(x, 9, 1, 7, 'r')
    draw('taman-suroboyo', jembatan_suroboyo)

    def mastrip(c):
        c.box(9, 21, 22, 4, 't', 's'); c.box(13, 17, 14, 4, 'c', 't')
        c.rect(18, 7, 4, 10, 'N'); c.disc(19, 5, 2, 'p'); c.rect(17, 3, 6, 1, 'N'); c.rect(18, 2, 4, 1, 'N')
        c.rect(16, 8, 2, 6, 'N'); c.rect(22, 8, 2, 5, 'N')
        c.flag(25, 2, 15)
        c.grass(5, 25, 30)
    draw('monumen-mastrip', mastrip)

    def pelangi(c):
        for i, col in enumerate('rovyGbv'):
            r = 15 - i
            for a in range(0, 181, 3):
                x = 20 + round(r * math.cos(math.radians(a))); y = 22 - round(r * math.sin(math.radians(a)))
                c.px(x, y, col); c.px(x, y + 1, col)
        c.grass(0, 23, 40, 3); c.palm(3, 22, 8); c.palm(37, 22, 8)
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
        c.grass(0, 20, 40, 5)
        c.box(13, 17, 14, 4, 't', 's'); c.box(16, 12, 8, 5, 'c', 't')
        c.water(14, 18, 12, 2); c.rect(19, 5, 2, 7, 'l'); c.px(17, 6, 'l'); c.px(22, 6, 'l'); c.px(16, 9, 'l'); c.px(23, 9, 'l')
        for x, col in ((3, 'r'), (6, 'y'), (9, 'v'), (30, 'o'), (33, 'r'), (36, 'y')):
            c.rect(x, 18, 2, 2, col); c.px(x, 20, 'N')
        c.tree(4, 16, 3); c.tree(36, 16, 3)
    draw('taman-puspa-raya', puspa_raya)

    def gbt(c):
        c.box(2, 13, 36, 10, 'c', 't')
        for i in range(36):
            y = 11 - int(5 * math.sin(i / 35 * math.pi)); c.rect(2 + i, y, 1, 13 - y, 'r'); c.px(2 + i, y, 'R')
        c.rect(2, 14, 36, 2, 'b'); c.windows(4, 17, 32, 5, 'B', dx=4)
        c.rect(0, 23, 40, 2, 's')
    draw('gelora-bung-tomo', gbt)

    def tandes(c):
        c.box(8, 13, 16, 9, 'w', 't'); c.windows(10, 15, 12, 5, 'k', dx=3)
        c.hip(9, 10, 14, 3, 'R', 'R'); c.rect(24, 14, 14, 1, 'b'); c.rect(25, 15, 1, 7, 'e'); c.rect(36, 15, 1, 7, 'e')
        c.rect(14, 8, 4, 2, 'W'); c.rect(1, 23, 38, 1, 'e'); c.rect(1, 25, 38, 1, 'e')
        for x in range(2, 39, 3): c.rect(x, 22, 1, 4, 'd')
    draw('stasiun-tandes', tandes)

    def kapasan(c):
        c.box(6, 2, 26, 9, 'w', 't'); c.windows(8, 4, 22, 5, 'b', dx=4); c.rect(6, 1, 26, 1, 'R')
        market(c, ('v', 'y'), '....')
        for i, col in enumerate('rvbonGy'):      # bolts of cloth hanging under the awning
            c.rect(9 + i * 3, 12, 2, 6 + (i % 3) * 2, col)
    draw('pasar-kapasan', kapasan)

    def blauran(c):
        market(c, ('b', 'W'), 'rbGd')
        c.disc(34, 4, 3, 'g'); c.disc(34, 4, 1, '.'); c.px(34, 0, 'l')
    draw('pasar-blauran', blauran)

    def menara_suar(c):
        c.water(0, 24, 40, 2); c.box(11, 21, 18, 3, 's', 'e')
        for i in range(17):
            w = 6 + i // 3; x = 20 - w // 2; c.rect(x, 4 + i, w, 1, 'r' if (i // 4) % 2 == 0 else 'W')
        c.box(17, 1, 6, 3, 'y'); c.rect(16, 0, 8, 1, 'k'); c.rect(15, 4, 10, 1, 'k')
        c.px(13, 2, 'y'); c.px(26, 2, 'y'); c.px(12, 1, 'y'); c.px(27, 1, 'y')
    draw('menara-suar', menara_suar)

    def jangkar(c):
        c.grass(0, 22, 40, 3)
        c.rect(19, 4, 2, 16, 'e'); c.disc(19, 3, 2, 'e'); c.px(19, 3, '.'); c.rect(14, 7, 12, 2, 'e')
        for i in range(8):
            c.rect(12 + i, 19 - i // 2 + (i * i) // 14, 2, 2, 'e'); c.rect(26 - i, 19 - i // 2 + (i * i) // 14, 2, 2, 'e')
        c.rect(12, 14, 2, 3, 'e'); c.rect(26, 14, 2, 3, 'e')
        c.tree(4, 22, 3); c.tree(35, 22, 3)
        for x, col in ((8, 'r'), (31, 'y')): c.px(x, 22, col)
    draw('taman-jangkar', jangkar)

    def simo(c):
        # open shed on posts: roof, stalls and baskets of produce
        c.hip(6, 6, 28, 5, 'R', 'R'); c.rect(3, 11, 34, 1, 'k')
        for x in (5, 19, 34): c.rect(x, 12, 1, 11, 'd')
        c.box(7, 17, 11, 4, 'd', 'D', 'o'); c.box(21, 17, 12, 4, 'd', 'D', 'G')
        for x, col in ((8, 'r'), (11, 'o'), (14, 'y'), (22, 'G'), (26, 'r'), (30, 'n')): c.disc(x + 1, 16, 1, col)
        for x in (2, 36): c.box(x, 20, 3, 3, 'y', 'g')
        c.rect(1, 23, 38, 2, 's')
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
        # two-storey concrete market with a sign band and roll-up shutters
        c.box(4, 6, 32, 18, 'c', 't'); c.rect(4, 5, 32, 1, 'e')
        c.rect(8, 8, 24, 3, 'o'); c.rect(12, 9, 16, 1, 'W')
        c.windows(6, 13, 28, 3, 'b', dx=4, dy=3, ww=2, wh=2)
        for x in range(6, 34, 7): c.box(x, 18, 5, 6, 'e', 's'); c.rect(x, 20, 5, 1, 's')
        c.box(1, 20, 3, 4, 'G'); c.box(36, 20, 3, 4, 'o')
        c.rect(1, 24, 38, 2, 's')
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
        assert len(grid[0]) <= 42 and len(grid) <= 38, lid  # canvas plus outline
        png(grid).save(OUT / f"{lid}.png")
    # QA sheet: 6 columns, number + name under each sprite at 4x.
    cols, cw, ch = 6, 200, 190
    sheet = Image.new('RGB', (cols * cw, math.ceil(len(catalog) / cols) * ch), P['w'])
    d = ImageDraw.Draw(sheet)
    for i, l in enumerate(catalog):
        x, y = (i % cols) * cw, (i // cols) * ch
        im = png(sprites[l["id"]], 4)
        sheet.paste(im, (x + (cw - im.width) // 2, y + 150 - im.height), im)
        d.text((x + 8, y + 158), f"#{i + 1:02d} {l['name'][:28]}", fill=P['k'])
    QA.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(QA)
    print(len(sprites), "sprites ->", OUT.relative_to(ROOT), "| sheet", QA.relative_to(ROOT))


if __name__ == "__main__":
    main()
