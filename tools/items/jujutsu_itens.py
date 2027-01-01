"""Modelos, texturas e ícones dos itens das estruturas de Jujutsu (Stark 2027-01-01, item/JujutsuLootItems) e as texturas do que
eles deixam no mundo (client/JjItemFxRenderer) e dos alvos das missões (client/JjAlvoRenderer). Tudo desenhado aqui.

Cada item é esculpido em voxels (um dicionário de posição para cor), juntado em caixas, e o ícone é uma foto dele de frente.
Rodar da raiz do repositório: python3 tools/items/jujutsu_itens.py
"""
import json
import math
import os
import random

import numpy as np
from PIL import Image

RES = 'src/main/resources/assets/soulsbattlegrounds'


def rgb(h):
    return ((h >> 16) & 255, (h >> 8) & 255, h & 255)


def mul(c, k):
    return tuple(max(0, min(255, int(round(v * k)))) for v in c)


def mix(a, b, t):
    return tuple(int(round(x + (y - x) * t)) for x, y in zip(a, b))


def noise(*v):
    h = 0x9E3779B9
    for a in v:
        h = ((h ^ (int(a) * 0x85EBCA6B & 0xffffffff)) * 0xC2B2AE35) & 0xffffffff
        h ^= h >> 15
    return h / 2 ** 32


# ------------------------------------------------------------------ voxels to a model

def boxes(vox):
    left, out = set(vox), []
    for p in sorted(vox, key=lambda q: (q[1], q[2], q[0])):
        if p not in left:
            continue
        x, y, z = p
        X = x
        while (X + 1, y, z) in left:
            X += 1
        Z = z
        while all((i, y, Z + 1) in left for i in range(x, X + 1)):
            Z += 1
        Y = y
        while all((i, Y + 1, k) in left for i in range(x, X + 1) for k in range(z, Z + 1)):
            Y += 1
        for i in range(x, X + 1):
            for j in range(y, Y + 1):
                for k in range(z, Z + 1):
                    left.discard((i, j, k))
        out.append((x, y, z, X + 1, Y + 1, Z + 1))
    return out


class Atlas:
    def __init__(self, size):
        self.n, self.im, self.x, self.y, self.h, self.seen = size, Image.new('RGBA', (size, size), (0, 0, 0, 0)), 0, 0, 0, {}

    def put(self, rows):
        key = tuple(map(tuple, rows))
        if key in self.seen:
            return self.seen[key]
        w, h = len(rows[0]), len(rows)
        if self.x + w > self.n:
            self.x, self.y, self.h = 0, self.y + self.h, 0
        if self.y + h > self.n:
            raise OverflowError
        for j, r in enumerate(rows):
            for i, c in enumerate(r):
                self.im.putpixel((self.x + i, self.y + j), c + (255,))
        k = 16 / self.n
        uv = [self.x * k, self.y * k, (self.x + w) * k, (self.y + h) * k]
        self.x += w
        self.h = max(self.h, h)
        self.seen[key] = uv
        return uv


def faces(vox, b):
    x0, y0, z0, x1, y1, z1 = b
    look = {
        'up': ((0, 1, 0), [[(x, y1 - 1, z) for x in range(x0, x1)] for z in range(z0, z1)]),
        'down': ((0, -1, 0), [[(x, y0, z) for x in range(x0, x1)] for z in range(z1 - 1, z0 - 1, -1)]),
        'south': ((0, 0, 1), [[(x, y, z1 - 1) for x in range(x0, x1)] for y in range(y1 - 1, y0 - 1, -1)]),
        'north': ((0, 0, -1), [[(x, y, z0) for x in range(x1 - 1, x0 - 1, -1)] for y in range(y1 - 1, y0 - 1, -1)]),
        'east': ((1, 0, 0), [[(x1 - 1, y, z) for z in range(z1 - 1, z0 - 1, -1)] for y in range(y1 - 1, y0 - 1, -1)]),
        'west': ((-1, 0, 0), [[(x0, y, z) for z in range(z0, z1)] for y in range(y1 - 1, y0 - 1, -1)]),
    }
    for name, (d, rows) in look.items():
        if any((p[0] + d[0], p[1] + d[1], p[2] + d[2]) not in vox for r in rows for p in r):
            yield name, [[vox[p] for p in r] for r in rows]


def model(name, vox, unit, origin, display, icon, size=128):
    """unit: o lado de um voxel; origin: onde fica o voxel (0, 0, 0)."""
    bs = boxes(vox)
    while True:
        atlas, els = Atlas(size), []
        try:
            for b in bs:
                fs = {n: {'uv': atlas.put(rows), 'texture': '#0'} for n, rows in faces(vox, b)}
                if fs:
                    els.append({'from': [round(origin[i] + b[i] * unit, 4) for i in range(3)], 'to': [round(origin[i] + b[i + 3] * unit, 4) for i in range(3)], 'faces': fs})
            break
        except OverflowError:
            size *= 2
    for e in els:
        assert min(e['from']) >= -16 and max(e['to']) <= 32, (name, e['from'], e['to'])
    t = 'soulsbattlegrounds:item/' + name + '_modelo'
    save(atlas.im, 'textures/item/' + name + '_modelo.png')
    dump('models/item/' + name + '_3d.json', {'textures': {'0': t, 'particle': t}, 'elements': els, 'display': display, 'gui_light': 'front'})
    dump('models/item/' + name + '_icone.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'soulsbattlegrounds:item/' + name}})
    dump('models/item/' + name + '.json', {'loader': 'neoforge:separate_transforms', 'gui_light': 'front', 'base': {'parent': 'soulsbattlegrounds:item/' + name + '_3d'},
                                           'perspectives': {'gui': {'parent': 'soulsbattlegrounds:item/' + name + '_icone'}}})
    save(icon if isinstance(icon, Image.Image) else photo(vox, *icon), 'textures/item/' + name + '.png')
    print(name, len(vox), 'voxels', len(els), 'caixas', size)


def dump(path, d):
    os.makedirs(os.path.dirname(os.path.join(RES, path)), exist_ok=True)
    with open(os.path.join(RES, path), 'w') as f:
        json.dump(d, f, separators=(',', ':'))


def save(im, path):
    os.makedirs(os.path.dirname(os.path.join(RES, path)), exist_ok=True)
    im.save(os.path.join(RES, path), optimize=True)


def photo(vox, yaw, pitch, roll=0, n=32, fill=30):
    """Foto de longe, sem perspectiva: cada pixel fica com a cor mais comum dele, e um contorno escuro em volta."""
    a, b, c = (math.radians(v) for v in (yaw, pitch, roll))
    ry = np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
    rx = np.array([[1, 0, 0], [0, math.cos(b), -math.sin(b)], [0, math.sin(b), math.cos(b)]])
    rz = np.array([[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]])
    m = rz @ rx @ ry
    pts, cols = [], []
    light = np.array([-0.45, 0.75, 0.5])
    for (x, y, z), col in vox.items():
        for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            if (x + d[0], y + d[1], z + d[2]) in vox:
                continue
            nn = m @ np.array(d, float)
            if nn[2] <= 0.01:
                continue
            k = 0.78 + 0.34 * max(0, float(nn @ light))
            cc = mul(col, k)
            for u in np.linspace(-.5, .5, 5):
                for v in np.linspace(-.5, .5, 5):
                    o = [d[i] * .5 for i in range(3)]
                    ax = [i for i in range(3) if d[i] == 0]
                    o[ax[0]] += u
                    o[ax[1]] += v
                    pts.append((x + o[0], y + o[1], z + o[2]))
                    cols.append(cc)
    q = np.array(pts) @ m.T
    lo, hi = q[:, :2].min(0), q[:, :2].max(0)
    s = fill / max(hi - lo)
    ss = 4
    g = np.zeros((n * ss, n * ss, 3), int) - 1
    depth = np.full((n * ss, n * ss), -1e9)
    mid = (lo + hi) / 2
    for (x, y, z), c in zip(q, cols):
        i, j = int((n / 2 + (x - mid[0]) * s) * ss), int((n / 2 - (y - mid[1]) * s) * ss)
        if 0 <= i < n * ss and 0 <= j < n * ss and z > depth[j, i]:
            depth[j, i], g[j, i] = z, c
    im = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    for j in range(n):
        for i in range(n):
            cell = g[j * ss:j * ss + ss, i * ss:i * ss + ss].reshape(-1, 3)
            cell = [tuple(int(v) for v in c) for c in cell if c[0] >= 0]
            if len(cell) >= ss * ss * .4:
                im.putpixel((i, j), max(set(cell), key=lambda c: (cell.count(c), sum(c))) + (255,))
    im2 = im.copy()
    for j in range(n):
        for i in range(n):
            if im.getpixel((i, j))[3] == 0:
                near = [im.getpixel((i + d, j + e))[:3] for d, e in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= i + d < n and 0 <= j + e < n and im.getpixel((i + d, j + e))[3]]
                if near:
                    im2.putpixel((i, j), mul(near[0], .32) + (255,))
    return im2


HAND = {
    'thirdperson_righthand': {'rotation': [10, 0, 0], 'translation': [0, 2.5, .5], 'scale': [.55] * 3},
    'thirdperson_lefthand': {'rotation': [10, 0, 0], 'translation': [0, 2.5, .5], 'scale': [.55] * 3},
    'firstperson_righthand': {'rotation': [0, -25, 8], 'translation': [1.5, 3.5, -1], 'scale': [.6] * 3},
    'firstperson_lefthand': {'rotation': [0, -25, 8], 'translation': [1.5, 3.5, -1], 'scale': [.6] * 3},
    'ground': {'translation': [0, 3, 0], 'scale': [.5] * 3}, 'fixed': {'scale': [1] * 3}, 'head': {'translation': [0, 13, 0]},
}


class Draw:
    """Ícone desenhado direto nos 32x32, um traço por cima do outro, cada um com o seu contorno."""
    def __init__(self):
        self.im = Image.new('RGBA', (32, 32), (0, 0, 0, 0))

    def put(self, x, y, c):
        if 0 <= x < 32 and 0 <= y < 32:
            self.im.putpixel((x, y), c + (255,))

    def tube(self, path, width, color, rim):
        """path: pontos; width(t); color(t, k): t ao longo, k de -1 (sombra) a 1 (luz)."""
        near = {}
        n = len(path)
        for i, (px, py) in enumerate(path):
            w = width(i / n)
            for x in range(int(px - w - 2), int(px + w + 3)):
                for y in range(int(py - w - 2), int(py + w + 3)):
                    dx, dy = x + .5 - px, y + .5 - py
                    d = math.hypot(dx, dy)
                    if d < w + 1 and ((x, y) not in near or d / (w + 1) < near[x, y][0]):
                        near[x, y] = (d / (w + 1), i / n, d <= w, -(dx * .5 + dy) / (w * 1.12))
        for (x, y), (_, t, inside, k) in near.items():
            self.put(x, y, color(t, k) if inside else rim)


# ------------------------------------------------------------------ the items

def selo():
    """Selo da Barreira: a talha de madeira com o papel de selo enrolado nela e o cordão com as contas."""
    v = {}
    wood, paper, ink, red = rgb(0x6B4A2E), rgb(0xEDE3C8), rgb(0x23202C), rgb(0xB3242E)
    for y in range(0, 40):
        w = 9 if 3 < y < 34 else 8 if y > 1 else 7
        if y >= 34:
            w = max(3, 9 - (y - 33))
        for x in range(-w, w + 1):
            for z in range(-2, 3):
                edge = abs(x) == w or abs(z) == 2 and abs(x) > w - 2
                v[x, y, z] = mul(wood, (.78 if edge else 1) * (.9 + .2 * noise(x // 1, y // 6, 3)) * (.86 if (x + y // 9) % 5 == 0 else 1))
    for y in range(7, 31):
        for x in range(-7, 8):
            jag = 7 - (1 if noise(y, 9) < .3 else 0)
            if abs(x) > jag:
                continue
            for z in (-3, 3):
                v[x, y, z] = mul(paper, .9 + .1 * noise(x, y, z) - (.08 if y < 9 or y > 28 else 0))
    # the seal: a ring, the strokes inside it and the line of signs
    for y in range(7, 31):
        for x in range(-7, 8):
            d = math.hypot(x, y - 21)
            on = 5.0 <= d < 6.1 or d < 3.9 and (x == 0 or y == 21 or abs(x) == abs(y - 21) and abs(x) < 3) or y in (9, 11, 13) and abs(x) < 5 and noise(x, y) < .72
            if on:
                v[x, y, 3] = v[x, y, -3] = red if d < 2 else ink
    for y in (5, 6, 31, 32):
        for x in range(-10, 11):
            for z in range(-4, 5):
                if (x, y, z) not in v and (abs(x) == 10 or abs(z) == 3 and abs(x) < 10):
                    v[x, y, z] = mul(red, .8 + .3 * ((x + z + y) % 3 == 0))
    # the cord and its tassel
    for i in range(40):
        a = i / 39 * math.pi * 2
        x, y = round(4 * math.sin(a)), round(42 + 4 * -math.cos(a)) + 1
        for z in (0, 1):
            v.setdefault((x, y, z), mul(red, .9 + .2 * (i % 2)))
    for k, (bx, by) in enumerate(((11, 20), (11, 15), (11, 10))):
        for x in range(-2, 3):
            for y in range(-2, 3):
                for z in range(-2, 3):
                    if x * x + y * y + z * z < 6:
                        v.setdefault((bx + x, by + y, z), mul(rgb(0x3E6FC0), 1.25 if x < 0 and y > 0 else .9))
    for y in range(22, 32):
        v.setdefault((11, y, 0), red)
    for y in range(1, 8):
        for x in range(10, 13):
            for z in (-1, 0, 1):
                v.setdefault((x, y, z), mul(red, .7 + .4 * noise(x, z)))
    model('selo_barreira', v, .3, (8, 1.2, 8), HAND, (18, -14, 0))


def corda():
    """Corda Negra: a corda trançada enrolada em voltas, uma ponta solta com franja."""
    v = {}
    dark, mid, pale = rgb(0x15121E), rgb(0x4A4062), rgb(0xA48EE0)
    path = []
    for i in range(1900):
        t = i / 1900
        a = t * math.pi * 2 * 3.6
        r = 7.5 + 2.75 * 3.6 * t
        path.append((r * math.cos(a), 3 + 1.4 * math.sin(a * 2.3) * t, r * math.sin(a), i))
    x, y, z, n = path[-1]
    for i in range(240):
        t = i / 240
        path.append((x + 6 * t, y - 1.5 * t, z - 15 * t - 4 * math.sin(t * 3), n + i))
    # two turns that tie the coil
    for i in range(300):
        a = i / 300 * math.pi * 4
        path.append((-12 + 6.6 * math.cos(a), 3 + 3.6 * math.sin(a), -2 + i / 75, i))
    for px, py, pz, i in path:
        for s in range(3):
            w = i * .11 + s * math.pi * 2 / 3
            cx, cy, cz = px + 1.15 * math.cos(w), py + 1.15 * math.sin(w), pz + .8 * math.cos(w + 1)
            for dx in (-1, 0, 1):
                for dy in (-1, 0, 1):
                    for dz in (-1, 0, 1):
                        if dx * dx + dy * dy + dz * dz > 1:
                            continue
                        k = (round(cx) + dx, round(cy) + dy, round(cz) + dz)
                        if k not in v:
                            v[k] = mul(pale if s == 0 and i % 40 < 7 else mid if s == 1 or dy > 0 else dark, .85 + .3 * noise(*k))
    x, y, z, _ = path[2139]
    for i in range(26):
        a, r = noise(i, 1) * 6.28, noise(i, 2) * 2
        for k in range(7):
            p = (round(x + math.cos(a) * (r + k * .2)), round(y - k), round(z + math.sin(a) * (r + k * .2)))
            v.setdefault(p, mul(mid, .7 + .5 * noise(i)))
    lo = min(p[1] for p in v)
    icon = Draw()
    rim = rgb(0x0A0810)
    def strand(t, k, n):
        q = (t * n + k * .35) % 1
        return rgb(0x8D78CC) if q < .2 and k > -.2 else rgb(0x564A74) if k > .25 else rgb(0x3A3150) if q < .6 else rgb(0x241E34)
    for rx, ry, n in ((13.3, 9.6, 17), (9.3, 6.2, 12), (5.3, 2.9, 7)):
        pts = [(16 + rx * math.cos(a / 300 * math.tau), 17.5 + ry * math.sin(a / 300 * math.tau)) for a in range(300)]
        icon.tube(pts, lambda t: 1.55, lambda t, k, n=n: strand(t, k, n), rim)
    icon.tube([(5.5 + 3.4 * math.cos(a / 99 * math.tau), 14.5 + 6.8 * math.sin(a / 99 * math.tau)) for a in range(99)], lambda t: 1.5, lambda t, k: strand(t, k, 7), rim)
    icon.tube([(25 + 3.5 * t / 60, 23 + 3 * t / 60) for t in range(60)] , lambda t: 1.5, lambda t, k: strand(t, k, 2), rim)
    for x, y in ((29, 27), (30, 28), (28, 28), (29, 29), (27, 29), (30, 26)):
        icon.put(x, y, rgb(0x564A74) if (x + y) % 2 else rgb(0x241E34))
    model('corda_negra', v, .36, (8, 1 - lo * .36, 8), HAND, icon.im)


def katana():
    """Katana da Alma Partida: lâmina longa e larga com a têmpera em ondas, guarda com pelo e cabo enfaixado."""
    v = {}
    steel, edge, back, fur, wrap = rgb(0x8C96A8), rgb(0xEAF0F8), rgb(0x3A3F4C), rgb(0x2B2630), rgb(0xD8D2C4)
    n = 84
    def bow(y):
        return -round(4.2 * (y / n) ** 2)
    for y in range(0, n):
        w = 4 if y < n - 6 else max(1, (n - y) * 4 // 6)
        for x in range(0, w):
            wave = 1.6 + .9 * math.sin(y * .42) + .5 * math.sin(y * .17)
            c = edge if x < wave and x < w else steel if x < 3 else back
            if y >= n - 6 and x == 0:
                c = edge
            v[bow(y) + 2 - x + (0), y, 0] = mul(c, .95 + .08 * noise(x, y // 3))
            if 0 < x:
                v[bow(y) + 2 - x, y, 1] = mul(c, .93)
    # the break across the blade: a dark line that never closes
    for k in range(0, 30):
        y = 14 + k * 2
        v[bow(y), y, 0] = v[bow(y), y, 1] = rgb(0x59E0E8) if k % 3 == 0 else rgb(0x1E6E86)
    for y in range(-3, 0):
        for x in range(-4, 5):
            for z in range(-3, 5):
                if math.hypot(x, z - .5) < 4.4:
                    v[x, y, z] = mul(rgb(0x6A5A3A), 1.2 if y == -2 else .85)
    # the fur round the guard
    for i in range(150):
        a, l = noise(i, 1) * 6.28, 3 + noise(i, 2) * 4.5
        for k in range(int(l)):
            r = 2.6 + k * .75
            p = (round(math.cos(a) * r), round(1 + noise(i, 3) * 3 - k * .9 + .02 * k * k), round(.5 + math.sin(a) * r))
            v.setdefault(p, mul(fur if noise(i, 4) < .72 else rgb(0x5A5060), .8 + .5 * k / l))
    for y in range(-30, -3):
        for x in range(-2, 3):
            for z in range(-1, 3):
                if abs(x) == 2 and z in (-1, 2):
                    continue
                band = (y + (x if z > 0 else -x)) % 6
                v[x, y, z] = mul(wrap if band < 4 else rgb(0x4A2A30), .88 + .16 * noise(x, y, z) - (.12 if band == 3 else 0))
    for y in range(-33, -30):
        for x in range(-2, 3):
            for z in range(-1, 3):
                v[x, y, z] = mul(rgb(0x6A5A3A), 1.05)
    d = {
        'thirdperson_righthand': {'rotation': [0, -90, 10], 'translation': [0, 7.5, .8], 'scale': [.95, .95, .85]},
        'thirdperson_lefthand': {'rotation': [0, 90, -10], 'translation': [0, 7.5, .8], 'scale': [.95, .95, .85]},
        'firstperson_righthand': {'rotation': [0, -90, -20], 'translation': [1.13, 6.2, 1.13], 'scale': [.75, .75, .75]},
        'firstperson_lefthand': {'rotation': [0, 90, 20], 'translation': [1.13, 6.2, 1.13], 'scale': [.75, .75, .75]},
        'ground': {'rotation': [0, 0, 45], 'translation': [0, 2, 0], 'scale': [.5] * 3}, 'fixed': {'rotation': [0, 180, 45], 'translation': [-1.5, -1.5, 0], 'scale': [.72] * 3},
        'head': {'translation': [0, 13, 0]},
    }
    model('katana_alma_partida', v, .3, (8, 2.5, 8), d, (0, 0, -45, 32, 30))


def verme():
    """Verme de Armazenamento: a maldição enrolada em si mesma, gorda e clara, com a boca aberta."""
    v = {}
    skin, belly, dark = rgb(0xC9A6CF), rgb(0xF2DEE4), rgb(0x6E4A86)
    path = []
    # an S on the ground, and the front of it raised
    for i in range(520):
        t = i / 520
        path.append((17 * math.sin(t * math.pi * 2.1 + .5) * (1 - .25 * t), 5, -22 + 30 * t, 1.6 + 3.4 * min(1, t * 2.2), i))
    x, y, z, r, n = path[-1]
    for i in range(190):
        t = i / 190
        path.append((x * (1 - t), y + 17 * t ** 1.3, z + 7 * math.sin(t * 2.6), 5 + 1.9 * t, n + i))
    for px, py, pz, rr, i in path[::2]:
        ring = i % 26 > 7
        q = rr * (1 if ring else .8)
        for dx in range(-8, 9):
            for dy in range(-8, 9):
                for dz in range(-8, 9):
                    d = math.sqrt(dx * dx + dy * dy + dz * dz)
                    if d > q:
                        continue
                    k = (round(px) + dx, round(py) + dy, round(pz) + dz)
                    c = mix(skin, belly, max(0, min(1, (-dy / q + .1) * 1.1)))
                    if not ring:
                        c = mix(c, dark, .75)
                    elif dy / q > .5 and noise(k[0] // 2, k[1], k[2] // 2) < .3:
                        c = mix(c, dark, .4)
                    v[k] = mul(c, (1.02 if ring else .84) * (.94 + .12 * noise(*k)))
    hx, hy, hz = path[-1][:3]
    # the mouth and the two little eyes
    for dx in range(-7, 8):
        for dy in range(-7, 8):
            for dz in range(1, 9):
                k = (round(hx) + dx, round(hy) + dy, round(hz) + dz)
                e = math.hypot(dx / 5.0, (dy + 1.5) / 3.6)
                if k in v and e < 1:
                    if dz > 3:
                        del v[k]
                    else:
                        v[k] = rgb(0x2A0E22)
                elif k in v and e < 1.28:
                    v[k] = rgb(0xC26A8C)
    for i in range(12):
        a = i / 12 * math.pi * 2
        x, y = round(hx + 4.6 * math.cos(a)), round(hy - 1.5 + 3.3 * math.sin(a))
        for d in range(4, 7):
            v[x, y, round(hz) + d] = rgb(0xF4EEDC)
    for s in (-1, 1):
        for dx in range(-1, 2):
            for dy in range(-1, 2):
                for dz in range(-1, 2):
                    v[round(hx) + 4 * s + dx, round(hy) + 4 + dy, round(hz) + 4 + dz] = rgb(0xF6E04A) if not (dx == 0 and dy == 0 and dz == 1) else rgb(0x1A1020)
    lo = min(p[1] for p in v)
    icon = Draw()
    rim = rgb(0x2A1634)
    def body(t, k, n=8.):
        if (t * n) % 1 < .2:
            return dark
        return mul(belly, 1.02) if k > .45 else skin if k > -.3 else mul(skin, .76)
    icon.tube([(16 - 11 * math.cos(t / 299 * math.pi * 1.5), 25.5 - 3.5 * math.sin(t / 299 * math.pi * 3) * (1 if t > 100 else 1) - 1) for t in range(200)], lambda t: 1.4 + 2.8 * min(1, t * 1.8), body, rim)
    icon.tube([(26 - 11 * t / 99, 24 - 12 * (t / 99) ** .8) for t in range(100)], lambda t: 4.2 + 1.2 * t, lambda t, k: body(t, k, 4), rim)
    icon.tube([(13.5, 10.5)], lambda t: 7.6, lambda t, k: mul(belly, 1.02) if k > .3 else skin if k > -.55 else mul(skin, .8), rim)
    for y in range(9, 17):
        for x in range(7, 20):
            e = math.hypot((x + .5 - 12.8) / 4.9, (y + .5 - 12.6) / 3.5)
            if e < 1:
                icon.put(x, y, rgb(0x2A0E22) if e < .74 else rgb(0xFFF6E0) if (x + y) % 2 == 0 else rgb(0xC26A8C))
    for x in (8, 15):
        for a, b, c in ((0, 0, 0xF6E04A), (1, 0, 0xF6E04A), (0, 1, 0xF6E04A), (1, 1, 0x1A1020), (2, 0, 0xB08A1E), (2, 1, 0xB08A1E), (0, -1, 0x6E4A86), (1, -1, 0x6E4A86), (2, -1, 0x6E4A86)):
            icon.put(x + a, 6 + b, rgb(c))
    model('verme_armazenamento', v, .32, (8, 1 - lo * .32, 9), HAND, icon.im, 256)


def eye(px, cx, cy, rx, ry, iris, lid, turn=0):
    """Um olho num desenho: pálpebra, branco com veias, íris e pupila."""
    for y in range(int(cy - ry - 2), int(cy + ry + 3)):
        for x in range(int(cx - rx - 2), int(cx + rx + 3)):
            dx, dy = (x + .5 - cx), (y + .5 - cy)
            a = abs(dx) / rx
            top = ry * (1 - a * a) if a < 1 else -1
            if abs(dy) < top:
                d = math.hypot(dx - turn, dy)
                c = rgb(0xF2E9DC)
                if noise(x, y, 7) < .14 and a > .45:
                    c = rgb(0xC9555A)
                if d < ry * .78:
                    c = mul(iris, 1.25 - .5 * d / ry)
                if d < ry * .36:
                    c = rgb(0x120A12)
                if math.hypot(dx - turn + ry * .3, dy + ry * .32) < .8:
                    c = (255, 255, 255)
                px(x, y, mul(c, .78) if dy < -top + 1.3 else c)
            elif a < 1.15 and abs(dy) < max(0, ry * (1.3 - a * a)) + .9:
                px(x, y, lid if dy < 0 else mul(lid, .82))


def prisao():
    """Reino da Prisão: o cubo de carne costurada, um olho em cada lado."""
    v = {}
    n = 24
    base, seam, lid = rgb(0xC79F78), rgb(0x6E3F34), rgb(0x8F5B48)
    def face(seed, turn):
        g = [[mul(base, .9 + .14 * noise(i // 2, j // 2, seed) - (.14 if min(i, j, n - 1 - i, n - 1 - j) == 0 else 0)) for i in range(n)] for j in range(n)]
        for k in range(n):
            a, b = 3 + round(1.2 * math.sin(k * .6 + seed)), n - 4 + round(1.1 * math.sin(k * .5 + seed * 2))
            g[a][k] = seam
            g[b][k] = seam
            if k % 3 == 0:
                for d in (-1, 1):
                    g[a + d][k] = mul(seam, .75)
                    g[b + d][k] = mul(seam, .75)
        def px(x, y, c):
            if 0 <= x < n and 0 <= y < n:
                g[y][x] = c
        eye(px, n / 2, n / 2, 8.5, 5, rgb(0xB0722A), lid, turn)
        for s in range(5):
            x = 4 + s * 4
            px(x, 6, seam)
            px(x, n - 7, seam)
        return g
    f = [face(i, t) for i, t in enumerate((0, 2, -2, 1, 0, 0))]
    for a in range(n):
        for b in range(n):
            v[a, n - 1 - b, n - 1] = f[0][b][a]
            v[n - 1 - a, n - 1 - b, 0] = f[1][b][a]
            v[n - 1, n - 1 - b, n - 1 - a] = f[2][b][a]
            v[0, n - 1 - b, a] = f[3][b][a]
            v[a, n - 1, b] = f[4][b][a]
            v[a, 0, n - 1 - b] = f[5][b][a]
    for x in range(1, n - 1):
        for y in range(1, n - 1):
            for z in range(1, n - 1):
                v[x, y, z] = base
    model('reino_prisao', v, .42, (8 - n * .21, 3, 8 - n * .21), HAND, (-32, 26, 0))
    # the same skin, for the walls that close round who it catches: two sides, the lid and the floor, and the red inside
    im = Image.new('RGBA', (128, 32), (0, 0, 0, 255))
    for t in range(4):
        m = 32
        def put(x, y, c, t=t):
            if 0 <= x < m and 0 <= y < m:
                im.putpixel((t * m + x, y), c + (255,))
        for y in range(m):
            for x in range(m):
                e = min(x, y, m - 1 - x, m - 1 - y)
                c = mul(rgb(0x8E2E34), .7 + .5 * noise(x // 2, y // 3)) if t == 3 else mul(base, .88 + .16 * noise(x // 2, y // 2, t) - (.2 if e == 0 else 0))
                put(x, y, c)
        for k in range(m):
            a, b = 4 + round(1.5 * math.sin(k * .5 + t)), m - 5 + round(1.4 * math.sin(k * .4 + t * 2))
            for q in (a, b):
                put(k, q, seam if t != 3 else rgb(0x3E0E16))
                if k % 4 == 0:
                    put(k, q - 1, mul(seam, .7))
                    put(k, q + 1, mul(seam, .7))
        if t < 3:
            eye(put, 16, 16, 11.5, 6.5, rgb(0xB0722A), lid, (2, -3, 0)[t])
            for cx, cy in (((6, 9), (26, 23)), ((25, 9), (7, 23)), ((16, 7), (16, 25)))[t]:
                eye(put, cx, cy, 3.6, 2.1, rgb(0xB0722A), lid)
    save(im, 'textures/entity/jj/reino_prisao.png')


# ------------------------------------------------------------------ what they leave in the world, and the targets

def barreira():
    """O véu da barreira: escuro e transparente, com as linhas do selo em anéis e os sinais entre elas. Repete de lado."""
    n = 256
    im = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    line, glow, veil = rgb(0xD8ECFF), rgb(0x5C9CFF), rgb(0x18284E)
    for y in range(n):
        for x in range(n):
            k = .5 + .5 * math.sin(x / n * math.pi * 4 + 2.2 * math.sin(y / n * math.pi * 2)) * math.sin(y / n * math.pi * 6 + x / n * math.pi * 2)
            im.putpixel((x, y), mix(veil, glow, k * .35) + (int(70 + 46 * k),))
    def px(x, y, c, a):
        x %= n
        if 0 <= y < n and im.getpixel((x, y))[3] < a:
            im.putpixel((x, y), c + (a,))
    def ring(y, w):
        for x in range(n):
            for d in range(-3, 4):
                px(x, y + d, line if abs(d) < w else glow, 240 if abs(d) < w else 150 - abs(d) * 20)
    for y, w in ((6, 2), (86, 1), (92, 1), (170, 2), (249, 2)):
        ring(y, w)
    # signs: strokes of a brush, no two the same
    for row, (y0, h, step) in enumerate(((16, 60, 64), (102, 58, 128 / 3 * 1.5), (182, 56, 64))):
        for i in range(round(n / step)):
            cx = i * step + step / 2
            r = random.Random(row * 100 + i)
            strokes = [((r.uniform(-.5, .5), r.uniform(-.5, .5)), (r.uniform(-.5, .5), r.uniform(-.5, .5))) for _ in range(3)]
            strokes += [((-.5, yy), (.5, yy + r.uniform(-.08, .08))) for yy in (r.uniform(-.45, -.1), r.uniform(.05, .45))] + [((r.uniform(-.2, .2), -.5), (r.uniform(-.2, .2), .5))]
            for (ax, ay), (bx, by) in strokes:
                for s in range(90):
                    t = s / 89
                    x, y = cx + (ax + (bx - ax) * t) * step * .55, y0 + h / 2 + (ay + (by - ay) * t) * h * .8
                    w = 2.3 * (1 - t * .6)
                    for dx in range(-4, 5):
                        for dy in range(-4, 5):
                            d = math.hypot(dx, dy)
                            if d < w + 1.5:
                                px(round(x + dx), round(y + dy), line if d < w else glow, 235 if d < w else 130)
    save(im, 'textures/entity/jj/barreira.png')
    im = Image.new('RGBA', (32, 16))
    for y in range(16):
        for x in range(32):
            s = (x + y * 2) % 8
            im.putpixel((x, y), mul(rgb(0x6A5A9A) if s == 0 else rgb(0x3A3248) if s < 4 else rgb(0x1C1826), .8 + .4 * noise(x, y)) + (255,))
    save(im, 'textures/entity/jj/corda_negra.png')


class Skin:
    """Textura de modelo: pinta cada lado de uma caixa com uma função (lado, i, j, largura, altura) -> cor ou None."""
    def __init__(self, n):
        self.im, self.light = Image.new('RGBA', (n, n), (0, 0, 0, 0)), Image.new('RGBA', (n, n), (0, 0, 0, 255))

    def box(self, u, v, w, h, d, f):
        w, h, d = (int(math.ceil(k)) for k in (w, h, d))
        # the model is drawn with y up, so what Minecraft calls down is on top and its south is the front
        for name, x, y, a, b, flip in (('bottom', u + d, v, w, d, False), ('top', u + d + w, v, w, d, False), ('left', u, v + d, d, h, True), ('back', u + d, v + d, w, h, True),
                                       ('right', u + d + w, v + d, d, h, True), ('front', u + 2 * d + w, v + d, w, h, True)):
            for j in range(b):
                for i in range(a):
                    c = f(name, i, b - 1 - j if flip else j, a, b)
                    if c and x + i < self.im.width and y + j < self.im.height:
                        glow = len(c) > 3
                        self.im.putpixel((x + i, y + j), c[:3] + (255,))
                        self.light.putpixel((x + i, y + j), (c[:3] if glow else (0, 0, 0)) + (255,))

    def save(self, name):
        save(self.im, 'textures/entity/jj/' + name + '.png')
        save(self.light, 'textures/entity/jj/' + name + '_luz.png')


def cabeca():
    s = Skin(128)
    skin, dark, flesh, tooth = rgb(0x5E4A7A), rgb(0x2C2040), rgb(0x8A2F4A), rgb(0xE8DDBE)
    def fur(name, i, j, a, b, k=1.):
        c = mix(skin, dark, .25 + .45 * noise(i, j // 2, len(name)) * (1 if name != 'top' else .8))
        if noise(i // 2, j // 2, 5, len(name)) < .13:
            c = mix(c, rgb(0x8E74B4), .5)
        return mul(c, (.75 + .35 * (1 - j / max(1, b - 1)) if name not in ('top', 'bottom') else 1) * k)
    eyes = {}
    def px(x, y, c):
        eyes[x, y] = c
    eye(px, 8, 4.5, 4.6, 3.1, rgb(0xE8A21E), rgb(0x1E1430))
    eye(px, 2.2, 8, 1.9, 1.3, rgb(0xE8A21E), rgb(0x1E1430))
    eye(px, 13.8, 8.4, 1.9, 1.3, rgb(0xE8A21E), rgb(0x1E1430))
    eye(px, 13, 1.6, 1.5, 1.2, rgb(0xE8A21E), rgb(0x1E1430))
    def head(name, i, j, a, b):
        if name == 'front':
            if (i, j) in eyes:
                c = eyes[i, j]
                return c + (1,) if c[0] > 150 and c[2] < 120 else c
            if j >= b - 2:
                return mix(flesh, dark, .2 * (i % 2))
        if name == 'bottom':
            return mul(rgb(0x4A1226), .6 + .5 * noise(i, j))
        return fur(name, i, j, a, b)
    s.box(0, 0, 16, 12, 15, head)
    s.box(0, 27, 14, 2, 13, lambda *q: fur(*q, k=1.08))
    def teeth(up):
        def f(name, i, j, a, b):
            k = i % 3
            if j > (1, 2, 0)[k] if up else j < (1, 0, 2)[k]:
                return None
            return mul(tooth, (1, .9, .78)[k] * (1.05 - .1 * j))
        return f
    s.box(62, 0, 14, 3, 1, teeth(True))
    s.box(62, 4, 13, 3, 1, teeth(False))
    def jaw(name, i, j, a, b):
        if name == 'top':
            return rgb(0xB5476A) if 4 < i < a - 5 and j > 2 and abs(i - a / 2) > .6 else mul(rgb(0x4A1226), .7 + .4 * noise(i, j))
        if name == 'front' and j == 0:
            return flesh
        return fur(name, i, j, a, b, .9)
    s.box(0, 42, 15, 5, 14, jaw)
    for u in (0, 18):
        s.box(u, 62, 1, 6, 8, lambda name, i, j, a, b: mix(flesh, skin, .5 * noise(i, j)))
    s.box(64, 62, 12, 12, 12, lambda *q: fur(*q, k=.72))
    horn = lambda name, i, j, a, b: mul(rgb(0xCDBB96), .62 + .5 * (1 - j / max(1, b)) + .1 * noise(i, j))
    s.box(100, 40, 3, 5, 3, horn)
    s.box(112, 40, 2, 3, 2, lambda *q: mul(horn(*q), 1.12))
    s.save('alvo_cabeca')


def olho():
    s = Skin(128)
    white, vein, flesh = rgb(0xEDE2D2), rgb(0xB5343E), rgb(0x7A2C40)
    def ball(name, i, j, a, b):
        x, y = i + .5 - a / 2, j + .5 - b / 2
        d = math.hypot(x, y)
        if name == 'front' and a == 10 and b == 10:
            if d < 1.7:
                return rgb(0x0E0610)
            if d < 3.9:
                c = mul(rgb(0x9A3CE0), 1.35 - d * .2) if (round(math.atan2(y, x) * 4) % 2) else mul(rgb(0x6A1FB0), 1.3 - d * .12)
                return (255, 255, 255) if abs(x + 1.5) < .6 and abs(y + 1.5) < .6 else c + (1,)
            if d < 4.5:
                return rgb(0x2A0A3C)
        c = mul(white, 1 - .035 * d)
        n = abs(math.sin(i * .9 + j * .55 + 2 * math.sin(j * .7))) < .2
        return mix(c, vein, .65) if n and d > 3 else c
    s.box(0, 0, 10, 10, 12, ball)
    s.box(0, 22, 12, 10, 10, ball)
    s.box(0, 42, 10, 12, 10, ball)
    def meat(name, i, j, a, b):
        k = noise(i // 2, j // 2, a)
        c = mul(mix(flesh, rgb(0x3E1426), k), .8 + .4 * noise(i, j, b))
        return mix(c, rgb(0xC46A7A), .5) if (i + j * 2 + a) % 7 == 0 else c
    for u, v, w, h, d in ((44, 0, 16, 16, 4), (44, 20, 19, 6, 3), (44, 29, 6, 20, 3), (62, 29, 5, 6, 2), (76, 29, 5, 6, 2), (90, 29, 4, 3, 2), (90, 34, 5, 3, 2)):
        s.box(u, v, w, h, d, meat)
    def lid(edge):
        def f(name, i, j, a, b):
            c = mul(mix(rgb(0x8E4A58), flesh, noise(i // 2, j)), .85 + .2 * noise(i, j))
            if name == 'front' and (j >= b - 1 if edge else j == 0):
                return rgb(0x2A0E1A)
            return mul(c, .8) if j % 3 == 0 else c
        return f
    s.box(0, 64, 14, 7, 10, lid(True))
    s.box(0, 82, 14, 7, 10, lid(False))
    s.save('alvo_olho')


if __name__ == '__main__':
    selo()
    corda()
    katana()
    verme()
    prisao()
    barreira()
    cabeca()
    olho()
