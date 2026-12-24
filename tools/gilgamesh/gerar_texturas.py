# Gilgamesh's textures: the soul (item/soul_gilgamesh.png, the crystal every soul has, in gold, with his portal and a sword)
# and the body (entity/gilgamesh.png, the armour of the approved preview, forja/gilgamesh-kit/src/2rig.js, on a 64x64 skin).
# python3 tools/gilgamesh/gerar_texturas.py
import glob, math, os, random
import numpy as np
from PIL import Image, ImageDraw

T = os.path.join(os.path.dirname(__file__), '../../src/main/resources/assets/soulsbattlegrounds/textures/')


def soul():
    ls, a = [], None
    for f in sorted(glob.glob(T + 'item/soul_*.png')):
        i = Image.open(f).convert('RGBA')
        if i.size != (128, 128) or f.endswith('soul_gilgamesh.png'):
            continue
        v = np.asarray(i).astype(float)
        l = v[..., :3] @ [.3, .59, .11]
        m = v[..., 3] > 128
        l = (l - np.percentile(l[m], 2)) / (np.percentile(l[m], 98) - np.percentile(l[m], 2))
        ls.append(np.clip(l, 0, 1))
        a = m if a is None else a & m
    l = np.median(ls, 0)
    ramp = np.array([[58, 26, 4], [122, 66, 8], [196, 122, 20], [245, 176, 30], [255, 226, 122], [255, 250, 214]], float)
    k = np.clip(l, 0, 1) * (len(ramp) - 1)
    k = np.round(k * 2) / 2
    lo = np.floor(k).astype(int).clip(0, len(ramp) - 2)
    rgb = ramp[lo] + (ramp[lo + 1] - ramp[lo]) * (k - lo)[..., None]
    out = Image.fromarray(np.dstack([rgb, a * 255.]).astype('uint8'), 'RGBA')
    d = ImageDraw.Draw(out)
    cx, cy = 64, 63
    for r, c in ((20, '#5a2c04'), (18, '#fff0a8'), (15, '#8a4a08'), (13, '#ffd257'), (10, '#5a2c04'), (8, '#c88a18')):
        d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=c)
    # the sword coming out of it
    def sword(o, c1, c2, c3):
        d.polygon([(cx, cy + 27 + o), (cx - 4 - o, cy + 18), (cx - 4 - o, cy - 6 - o), (cx + 4 + o, cy - 6 - o), (cx + 4 + o, cy + 18)], fill=c1)
        if not o:
            d.polygon([(cx, cy + 27), (cx, cy - 6), (cx + 4, cy - 6), (cx + 4, cy + 18)], fill=c2)
        d.rectangle((cx - 10 - o, cy - 9 - o, cx + 10 + o, cy - 6 + o), fill=c3)
        d.rectangle((cx - 2 - o, cy - 20 - o, cx + 2 + o, cy - 9), fill=c3)
    sword(2, '#3a1a04', None, '#3a1a04')
    sword(0, '#fffbe0', '#ffd76a', '#a8142a')
    out.save(T + 'item/soul_gilgamesh.png')


G = dict(au='#f5b01e', auL='#ffe27a', auD='#c07a14', auX='#7a4408', sk='#f3d3b4', skD='#d9a986', h='#f4cf5a', hD='#c08f2c', hL='#fff0a8', eye='#e01020',
         red='#a81420', redD='#6a0a16', blk='#1b1720', blkL='#2c2634', blu='#2f62c4')


def body():
    random.seed(7)
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    p = im.load()

    def col(c):
        c = G.get(c, c).lstrip('#')
        return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))

    def put(x, y, c, j=.0):
        k = 1 + random.uniform(-j, j)
        p[x, y] = tuple(min(255, int(v * k)) for v in col(c)) + (255,)

    def fill(x, y, w, h, c, j=.05):
        for b in range(h):
            for a in range(w):
                put(x + a, y + b, c, j)

    def plate(x, y, w, h, orn=0):
        fill(x, y, w, h, 'au', .04)
        for a in range(w):
            put(x + a, y, 'auL')
            put(x + a, y + h - 1, 'auD')
        for b in range(1, h - 1):
            put(x + w - 1, y + b, 'auD')
        if orn == 1:
            for b in range(2, h - 1, 3):
                for a in range(1, w - 1):
                    put(x + a, y + b, 'auX')
        if orn == 2:
            for b in range(1, h - 1):
                put(x + w // 2, y + b, 'auX')
        if orn == 3 and h > 2:
            for a in range(1, w - 1):
                put(x + a, y + h // 2, 'blu')

    def art(x, y, rows, key):
        for b, r in enumerate(rows):
            for a, c in enumerate(r):
                if c != '.':
                    put(x + a, y + b, key[c], .02)
    K = {'h': 'h', 'd': 'hD', 'l': 'hL', 's': 'sk', 'e': 'eye', 'w': '#ffffff', 'k': '#3a1414', 'x': 'skD', 'm': '#a8604e'}
    # the head: top, under, right side, face, left side, back
    fill(8, 0, 8, 8, 'h', .09)
    fill(16, 0, 8, 8, 'skD', .02)
    art(8, 8, ['hhlhhhlh', 'hhhlhhhh', 'hdhhdhdh', 'dssdhssd', 'skkssskk', 'swessews', 'ssssxsss', 'xssmmmsx'], K)
    art(0, 8, ['hhlhhhhh', 'hhhhlhhh', 'dhhhhhhh', 'hhhhhdss', 'hdhhhsss', 'hhhsxsss', 'dhsssxss', 'xsssssss'], K)
    art(16, 8, ['hhhhhlhh', 'hhhlhhhh', 'hhhhhhhd', 'ssdhhhhh', 'ssshhhdh', 'sssxshhh', 'ssxssshd', 'sssssssx'], K)
    art(24, 8, ['hhhlhhhh', 'hlhhhhlh', 'hhhhdhhh', 'dhhhhhhd', 'hhdhhdhh', 'hdhhhhdh', 'dhhdhhhd', 'xdxxdxdx'], K)
    # the hair over it, standing up: only the tips, so the face stays clear
    for x0, w in ((32, 8), (40, 8), (48, 8), (56, 8)):
        for a in range(w):
            for b in range(1 + (a * 7 + x0) % 3 + (0 if x0 == 40 else 1)):
                put(x0 + a, 8 + b, ('h', 'hL', 'hD')[(a + b + x0) % 3], .03)
    fill(40, 0, 8, 8, 'h', .12)
    for a in range(0, 8, 2):
        for b in range(8):
            if (a + b) % 3:
                put(40 + a, b, 'hL', .03)
    # the earrings
    for x in (34, 53):
        put(x, 13, 'au'), put(x, 14, 'auL'), put(x, 12, 'red')

    # chest: black mesh under, breastplate over (second layer), and the red cloth from the belt down
    for x, w in ((16, 4), (20, 8), (28, 4), (32, 8)):
        fill(x, 20, w, 12, 'blk', .08)
    fill(20, 16, 16, 4, 'blk')
    for x, w in ((16, 4), (20, 8), (28, 4), (32, 8)):
        plate(x, 36, w, 5, 2 if w == 8 else 0)
        plate(x, 41, w, 2, 0)
        plate(x, 43, w, 3, 3)
        plate(x, 46, w, 2, 0)
    fill(20, 32, 16, 4, 'au')
    for x, y in ((23, 37), (24, 37), (23, 38), (24, 38)):
        put(x, y, 'eye' if y == 37 else 'red')

    # arms and legs: the armour in plates on the second layer, the cloth and the mesh under it
    def limb(ux, uy, ox, oy, arm):
        fill(ux + 4, uy, 8, 4, 'au' if arm else 'red')
        fill(ux, uy + 4, 16, 12, 'blk' if arm else 'red', .08)
        if arm:
            fill(ux, uy + 14, 16, 2, 'au')
            fill(ux + 8, uy, 4, 4, 'auD')
        else:
            for a in range(0, 16, 3):
                for b in range(6):
                    put(ux + a, uy + 4 + b, 'redD')
            fill(ux + 8, uy, 4, 4, 'auX')
        fill(ox + 4, oy, 4, 4, 'au')
        for i in range(4):
            x = ox + i * 4
            if arm:
                plate(x, oy + 4, 4, 3, 0)
                plate(x, oy + 7, 4, 2, 0)
                plate(x, oy + 11, 4, 4, 1 if i % 2 else 3)
            else:
                plate(x, oy + 4, 4, 3, 1)
                plate(x, oy + 9, 4, 2, 0)
                plate(x, oy + 11, 4, 5, 2 if i == 1 else 1)
    limb(40, 16, 40, 32, True)
    limb(32, 48, 48, 48, True)
    limb(0, 16, 0, 32, False)
    limb(16, 48, 0, 48, False)
    im.save(T + 'entity/gilgamesh.png')


soul()
body()
