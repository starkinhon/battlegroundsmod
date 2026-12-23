"""Arenas of the two villains made playable on 2026-12-23: Pain (the Leaf Village he flattened) and Barba Negra
(Marineford, the plaza of the war)."""
import math
import numpy as np
from arenas_all import arena
from lib import Vox, Noise, Pick, terrain, tree, konoha_house, _name
from arena_novos import _np_sculpt, _seg

FIRE = 'fire[age=0,east=false,north=false,south=false,up=false,west=false]'

def place(v, src, at, yaw=0.0, pitch=0.0, roll=0.0, cut=None, over=True):
    """Stamps the small Vox `src` (its origin at `at`) turned by yaw (around y), pitch (around z) and roll (around x):
    every target cell looks up the source cell it comes from, so a tilted house has no holes. cut(x, y, z) -> True
    leaves that cell out (broken off)."""
    ks = list(src.b)
    if not ks:
        return
    cy, sy = math.cos(yaw), math.sin(yaw); cp, sp = math.cos(pitch), math.sin(pitch); cr, sr = math.cos(roll), math.sin(roll)
    Ry = np.array([[cy, 0, -sy], [0, 1, 0], [sy, 0, cy]]); Rz = np.array([[cp, -sp, 0], [sp, cp, 0], [0, 0, 1]])
    Rx = np.array([[1, 0, 0], [0, cr, -sr], [0, sr, cr]])
    M = Ry @ Rz @ Rx
    lo = np.min(ks, axis=0); hi = np.max(ks, axis=0) + 1
    corners = np.array([[(lo, hi)[i & 1][0], (lo, hi)[i >> 1 & 1][1], (lo, hi)[i >> 2 & 1][2]] for i in range(8)]) @ M.T
    a = np.floor(corners.min(axis=0)).astype(int) - 1; b = np.ceil(corners.max(axis=0)).astype(int) + 1
    g = np.stack(np.meshgrid(*[np.arange(a[i], b[i] + 1) for i in range(3)], indexing='ij'), -1).reshape(-1, 3)
    s = np.floor((g + 0.5) @ M).astype(int)
    for (x, y, z), k in zip(g.tolist(), map(tuple, s.tolist())):
        bl = src.b.get(k)
        if bl is None or bl.endswith(':air'):
            continue
        p = (int(at[0]) + x, int(at[1]) + y, int(at[2]) + z)
        if cut and cut(*p):
            continue
        if not over and v.get(*p) is not None:
            continue
        v.set(*p, bl)

ROOFS = ['orange_terracotta', 'red_terracotta', 'red_terracotta', 'brown_terracotta', 'cyan_terracotta', 'green_terracotta',
         'orange_terracotta', 'cyan_terracotta']

def leaf_tower(v, x, y, z, w, floors, rng, roof):
    """The Leaf's tall round-cornered buildings: plaster storeys with a coloured eave between them, a tank on top."""
    wall = ['white_terracotta', 'smooth_sandstone', 'light_gray_concrete', 'white_concrete', 'cut_sandstone'][int(rng.integers(5))]
    yy = y
    for f in range(floors):
        ww = w - (f * 2) // 3
        for dx in range(-ww, ww + 1):
            for dz in range(-ww, ww + 1):
                if abs(dx) == ww and abs(dz) == ww:
                    continue
                edge = abs(dx) == ww or abs(dz) == ww or abs(dx) == ww - 1 and abs(dz) == ww - 1
                v.set(x + dx, yy, z + dz, 'spruce_planks')
                if edge:
                    for dy in range(1, 5):
                        k = dx if abs(dz) >= ww - 1 else dz
                        v.set(x + dx, yy + dy, z + dz, 'glass_pane' if dy in (2, 3) and k % 4 in (1, 2) else 'stripped_spruce_log[axis=y]' if k % 4 == 0 and f == 0 else wall)
        for dx in range(-ww - 2, ww + 3):
            for dz in range(-ww - 2, ww + 3):
                m = max(abs(dx), abs(dz))
                if m >= ww - 1 and not (abs(dx) == ww + 2 and abs(dz) == ww + 2):
                    v.set(x + dx, yy + 5 - (m > ww), z + dz, roof)
        yy += 5
    ww = w - ((floors - 1) * 2) // 3
    for j in range(ww + 2):
        for dx in range(-ww - 1 + j, ww + 2 - j):
            for dz in range(-ww - 1 + j, ww + 2 - j):
                v.set(x + dx, yy + (j + 1) // 2, z + dz, roof)
    t = yy + (ww + 2) // 2
    for dy in range(1, 4):
        for dx in range(-1, 2):
            for dz in range(-1, 2):
                v.set(x + dx, t + dy, z + dz, 'stripped_oak_log[axis=y]' if dy < 3 else 'spruce_planks')

@arena('pain')
def vila_da_folha_devastada():
    """The Hidden Leaf right after the giant Shinra Tensei: one enormous bowl where the village was, everything thrown
    outwards from its centre, the houses of the rim torn open on the side of the blast, the Hokage mountain looking down
    on it and, up in the sky, the rock ball of the Chibaku Tensei with pieces of the village stuck in it."""
    v = Vox(); n = Noise(8701); rng = np.random.default_rng(8701)
    R, EXT, WALL = 66, 166, 150
    FLOOR, RIM, UP = 66, 104, 17
    def cliff_front(x):
        return -(116 + 7 * math.cos(x / 52.0) + n.f2(x, 0, 24, 3) * 4)
    def hmap(x, z):
        r = math.hypot(x, z)
        if r > EXT:
            return None
        a = math.atan2(z, x)
        # grooves the blast scraped, running out from the centre
        ray = n.f2(math.cos(a) * 34, math.sin(a) * 34, 3.2, 2)
        e = r + ray * 5 * min(1, r / 60)
        if e < FLOOR:
            h = n.f2(x, z, 13, 3) * 1.7 + ray * 1.1 * min(1, r / 30) - 1.6 * max(0, 1 - r / 26)
        elif e < RIM:
            t = (e - FLOOR) / (RIM - FLOOR)
            s = t * t * (3 - 2 * t) * UP
            step = 4.0
            h = math.floor(s / step) * step + min(step, (s % step) * 2.4) + n.f2(x, z, 6, 2) * 0.9
        elif e < RIM + 7:
            h = UP + 2.4 * (1 - abs(e - RIM - 2.5) / 5) + n.f2(x, z, 6, 2) * 0.7
        else:
            h = UP
        cz = cliff_front(x)
        if z < cz:
            d = cz - z
            top = 58 + n.f2(x, z, 26, 3) * 6 - max(0, abs(x) - 78) * 0.9
            h = max(h, min(top, UP + d * 7 + n.f2(x, z, 7, 2) * 3))
        return int(round(h))
    soil = Pick(n, [('coarse_dirt', 5), ('dirt', 3), ('packed_mud', 4), ('rooted_dirt', 2), ('tuff', 1)], 8)
    bare = Pick(n, [('tuff', 3), ('gravel', 2), ('stone', 3), ('andesite', 2), ('packed_mud', 1)], 6)
    rubble = Pick(n, [('gravel', 2), ('cobblestone', 2), ('andesite', 2), ('packed_mud', 2), ('white_terracotta', 1), ('red_terracotta', 1)], 3)
    earth = Pick(n, [('dirt', 4), ('packed_mud', 3), ('brown_terracotta', 3), ('coarse_dirt', 2)], 7)
    cliff = Pick(n, [('sandstone', 6), ('smooth_sandstone', 4), ('packed_mud', 2)], 12)
    def on_cliff(x, z):
        return z < cliff_front(x)
    def top(x, y, z, h):
        r = math.hypot(x, z)
        if on_cliff(x, z):
            return 'grass_block[snowy=false]' if h > 50 and n.f2(x, z, 7) > -0.4 else cliff.at(x, y, z)
        if r < RIM + 6:
            a = math.atan2(z, x)
            ray = n.f2(math.cos(a) * 60, math.sin(a) * 60, 2.2, 2)
            if ray > 0.42 and r > 14:
                return 'gravel' if n.f2(x, z, 3) > 0 else 'tuff'
            if ray < -0.45 and r > 14:
                return 'packed_mud'
            # bare rock in the middle, more earth the further out
            return bare.at(x, y, z) if n.f2(x, z, 11, 3) * 34 + 30 > r else soil.at(x, y, z)
        s = n.f2(x, z, 9, 2)
        return 'dirt_path' if s > 0.25 else 'coarse_dirt' if s > -0.05 else 'grass_block[snowy=false]'
    def deep(x, y, z, h):
        if on_cliff(x, z):
            k = (y + n.f2(x, z, 22, 2) * 4) % 11
            return 'packed_mud' if k < 1.6 else cliff.at(x, y, z)
        # strata showing on the crater's wall
        k = (y + n.f2(x, z, 20, 2) * 2) % 7
        return 'stone' if k < 1.6 else 'packed_mud' if k < 2.6 else earth.at(x, y, z)
    H = terrain(v, hmap, -EXT, EXT, -EXT, EXT, top, deep, deep, min_depth=4)

    # ---- the Hokage mountain: five faces ----
    def head(cx, cz, s, hair, seed):
        cy = UP + 24
        def f(X, Y, Z):
            x, y, z = (X - cx) / s, (Y - cy) / s, (Z - cz) / s         # face looks to +z
            ax = np.abs(x)
            jaw = np.where(y < 0, 1 - 0.18 * np.clip(-y, 0, 1.2) ** 1.5, 1.0)
            d = np.sqrt((x / (0.90 * jaw)) ** 2 + (y / 1.06) ** 2 + (z / 0.80) ** 2) - 1
            sock = np.sqrt(((ax - 0.36) / 0.25) ** 2 + ((y - 0.08) / 0.12) ** 2 + ((z - 0.80) / 0.24) ** 2) - 1
            d = np.maximum(d, -sock * 0.25)
            mouth = np.maximum(np.abs(y + 0.56) - 0.045, np.maximum(ax - 0.30, 0.55 - z))
            d = np.maximum(d, -mouth)
            d = np.minimum(d, np.sqrt((ax - 0.36) ** 2 + ((y - 0.27) * 1.6) ** 2 + ((z - 0.70) * 1.2) ** 2) - 0.17)   # brows
            nose = np.sqrt((x * 1.5) ** 2 + ((z - 0.80 - 0.18 * np.clip(0.15 - y, 0, 0.5)) * 1.2) ** 2 + (np.clip(np.abs(y + 0.08) - 0.20, 0, 9)) ** 2) - 0.14
            d = np.minimum(d, nose)
            lip = np.sqrt((np.clip(ax - 0.17, 0, 9)) ** 2 + ((y + 0.66) * 1.4) ** 2 + (z - 0.66) ** 2) - 0.10
            d = np.minimum(d, lip)
            d = np.minimum(d, np.sqrt(((ax - 0.86) * 2.4) ** 2 + ((y - 0.02) * 1.2) ** 2 + ((z - 0.05) * 1.6) ** 2) - 0.25)          # ears
            # the headband plate
            band = np.maximum(np.sqrt((x / 0.93) ** 2 + (z / 0.87) ** 2) - 1, np.abs(y - 0.52) - 0.09)
            if hair in ('short', 'spiky'):
                d = np.minimum(d, band)
            cap = np.sqrt((x / 1.0) ** 2 + ((y - 0.35) / 1.12) ** 2 + ((z + 0.12) / 0.92) ** 2) - 1
            cap = cap + 0.055 * (np.sin(x * 21) > 0.35)          # strands: grooves cut into the hair
            hairline = {'long': 0.62, 'spiky': 0.66, 'short': 0.70, 'bald': 0.8, 'fringe': 0.60}[hair]
            d = np.minimum(d, np.maximum(cap, hairline - y - 0.5 * np.clip(0.25 - z, 0, 1)))
            if hair in ('long', 'fringe'):
                side = np.sqrt(((ax - 0.90 + 0.10 * np.clip(-y, 0, 1.2)) / 0.17) ** 2 + ((z - 0.12) / 0.36) ** 2) - 1 + 0.3 * (np.sin(z * 24) > 0.3)
                d = np.minimum(d, np.maximum(side * 0.2, np.maximum(y - 0.7, -1.18 - y)))
            if hair == 'fringe':
                for sg in (-1, 1):
                    d = np.minimum(d, _seg(x, y, z, (sg * 0.10, 0.95, 0.66), (sg * 0.58, 0.25, 0.78), 0.16, 0.05))
            if hair == 'spiky':
                g = np.random.default_rng(seed)
                for i in range(15):
                    t = -1.5 + 3.0 * i / 14 + g.uniform(-.08, .08); L = g.uniform(1.45, 1.75)
                    d = np.minimum(d, _seg(x, y, z, (math.sin(t) * 0.72, 0.35 + math.cos(t) * 0.78, 0.12), (math.sin(t) * L * 0.86, 0.30 + math.cos(t) * L, 0.25), 0.24, 0.03))
            if hair == 'bald':     # the old one: a small beard and a flat hat rim
                d = np.minimum(d, _seg(x, y, z, (0, -0.95, 0.52), (0, -1.42, 0.62), 0.22, 0.05))
                d = np.minimum(d, np.maximum(np.sqrt(x ** 2 + z ** 2) - 1.22 + np.clip(y - 0.62, 0, 1) * 1.7, 0.58 - y))
            return d * s
        def blk(x, y, z):
            ly = (y + 0.5 - cy) / s; lx = (x + 0.5 - cx) / s; lz = (z + 0.5 - cz) / s
            if abs(abs(lx) - 0.36) < 0.24 and abs(ly - 0.07) < 0.13 and lz > 0.42:
                return 'smooth_sandstone' if abs(ly - 0.07) < 0.055 and abs(abs(lx) - 0.36) > 0.07 else 'packed_mud'
            if abs(ly + 0.56) < 0.06 and abs(lx) < 0.32 and lz > 0.4:
                return 'packed_mud'
            if hair in ('short', 'spiky') and abs(ly - 0.52) < 0.10 and lz > 0.1:
                return 'cut_sandstone' if abs(lx) < 0.42 else 'packed_mud'
            if ly > 0.62 or abs(lx) > 0.86:
                return 'sandstone'
            return 'smooth_sandstone' if n.f3(x, y, z, 6) > -0.35 else 'sandstone'
        q = int(s * 1.9)
        box = ((int(cx - q), int(cy - q), int(cz - s)), (int(cx + q), int(cy + q), int(cz + s * 1.4)))
        _np_sculpt(v, box, f, blk, shell=99)
    for i, (x, s, hair) in enumerate(((-62, 14.5, 'long'), (-31, 14.5, 'short'), (0, 15, 'bald'), (31, 14.5, 'spiky'), (62, 14.5, 'fringe'))):
        head(x, cliff_front(x) - 3, s, hair, 40 + i)
    # the blast cracked the mountain between two of them
    for t in range(60):
        y = UP + t; x = 46.5 + n.f2(t, 5, 7, 3) * 5
        for w in range(-1, 1 + (t > 25)):
            for z in range(int(cliff_front(46)) - 6, int(cliff_front(46)) + 5):
                if v.get(int(x) + w, y, z):
                    v.set(int(x) + w, y, z, 'brown_terracotta' if z < cliff_front(46) - 4 else None)

    # ---- the houses of the rim, opened on the side of the blast ----
    spots = []
    def ok(x, z, w):
        return all(math.hypot(x - a, z - b) > w + c + 2 for a, b, c in spots)
    def ruin(x, z, w, hgt, seed):
        """How much of a house is left: the nearer to the crater the lower the broken line, slanting up away from it."""
        r0 = math.hypot(x, z); ux, uz = x / r0, z / r0
        keep = max(0.0, min(1.0, (r0 - RIM - 4) / 30.0))
        def cut(px, py, pz):
            along = (px - x) * ux + (pz - z) * uz
            line = UP + 1 + hgt * (0.25 + 1.1 * keep) + along * 1.1 + n.f3(px, seed, pz, 4, 2) * 4
            return py > line
        return cut if keep < 0.95 else None
    tries = 0
    while tries < 2600 and len(spots) < 125:
        tries += 1
        a = rng.uniform(0, 2 * math.pi); r = rng.uniform(RIM + 9, WALL - 9)
        x, z = int(math.cos(a) * r), int(math.sin(a) * r)
        if z < cliff_front(x) + 22 or abs(x) < 7 and z > 0:
            continue                                   # the mountain's foot and the main street to the gate stay open
        tall = rng.random() < 0.30
        w = int(rng.integers(5, 8)) if tall else int(rng.integers(4, 7))
        if not ok(x, z, w):
            continue
        spots.append((x, z, w))
        src = Vox(); roof = ROOFS[int(rng.integers(len(ROOFS)))]
        if tall:
            fl = int(rng.integers(3, 6)); leaf_tower(src, 0, 0, 0, w, fl, rng, roof); hgt = fl * 5 + 4
        else:
            hh = int(rng.integers(5, 9)); konoha_house(src, 0, 1, 0, w, int(rng.integers(3, w + 1)), hh, rng, roof=roof); hgt = hh + 4
        g = H.get((x, z), UP)
        yaw = -math.atan2(z, x) if r < RIM + 22 else rng.integers(0, 4) * math.pi / 2 + rng.uniform(-.12, .12)
        lean = -0.16 * max(0, 1 - (r - RIM - 9) / 16.0)
        place(v, src, (x, g, z), yaw=-yaw if r < RIM + 22 else yaw, pitch=lean, cut=ruin(x, z, w, hgt, len(spots) * 13))
        # what fell out of it lies on the outer side
        for k in range(int(14 * max(0.15, 1 - (r - RIM) / 40.0))):
            rr = r + rng.uniform(-2, w + 9); aa = a + rng.normal(0, 0.05)
            px, pz = int(math.cos(aa) * rr), int(math.sin(aa) * rr); gg = H.get((px, pz))
            if gg is not None and v.get(px, gg + 1, pz) is None:
                v.set(px, gg + 1, pz, [roof, 'cobblestone', 'spruce_planks', 'white_terracotta', 'andesite'][int(rng.integers(5))])

    # ---- inside the bowl: whole houses thrown, tipped over and half buried ----
    inner = []
    def clear(x, z, w):
        return all(math.hypot(x - a, z - b) > w + c + 5 for a, b, c in inner)
    tries = 0
    while len(inner) < 21 and tries < 900:
        tries += 1
        a = rng.uniform(0, 2 * math.pi); r = 27 + (RIM - 8 - 27) * rng.random() ** 0.8
        x, z = int(math.cos(a) * r), int(math.sin(a) * r)
        w = int(rng.integers(4, 7))
        if not clear(x, z, w) or abs(x) < 9:
            continue
        inner.append((x, z, w))
        src = Vox(); roof = ROOFS[int(rng.integers(len(ROOFS)))]
        if rng.random() < 0.45:
            leaf_tower(src, 0, 0, 0, w, int(rng.integers(2, 5)), rng, roof)
        else:
            konoha_house(src, 0, 1, 0, w, int(rng.integers(3, w + 1)), int(rng.integers(5, 8)), rng, roof=roof)
        # leaning away from the centre
        pitch = -rng.uniform(0.28, 0.85); seed = rng.integers(1 << 20)
        g = H.get((x, z), 0)
        sink = rng.uniform(1.5, 4.0)
        def cut(px, py, pz, seed=seed, g=g):
            return n.f3(px, py + seed % 997, pz, 5, 2) > 0.34 and py > g + 2
        place(v, src, (x, g - sink, z), yaw=a, pitch=pitch, roll=rng.uniform(-.2, .2), cut=cut, over=False)
    # mounds of rubble piled in rays
    for i in range(60):
        a = rng.uniform(0, 2 * math.pi); r = rng.uniform(18, RIM - 4)
        L = rng.uniform(4, 11); w = rng.uniform(1.2, 2.8); hh = rng.uniform(1.2, 3.4)
        for x in range(int(math.cos(a) * r - L - 2), int(math.cos(a) * r + L + 3)):
            for z in range(int(math.sin(a) * r - L - 2), int(math.sin(a) * r + L + 3)):
                u = (x - math.cos(a) * r) * math.cos(a) + (z - math.sin(a) * r) * math.sin(a)
                q = -(x - math.cos(a) * r) * math.sin(a) + (z - math.sin(a) * r) * math.cos(a)
                k = 1 - (u / L) ** 2 - (q / w) ** 2 + n.f2(x, z, 3, 2) * 0.4
                if k > 0 and H.get((x, z)) is not None:
                    for y in range(1, 1 + int(round(hh * k))):
                        if v.get(x, H[(x, z)] + y, z) is None:
                            v.set(x, H[(x, z)] + y, z, rubble.at(x, y, z))
    # beams and posts driven into the ground, pointing outwards
    for i in range(110):
        a = rng.uniform(0, 2 * math.pi); r = rng.uniform(15, RIM + 5)
        L = int(rng.integers(3, 9)); up = rng.uniform(0.1, 1.0); b = ['spruce', 'stripped_spruce', 'dark_oak', 'oak'][int(rng.integers(4))]
        x0, z0 = math.cos(a) * r, math.sin(a) * r; g = H.get((int(x0), int(z0)), 0)
        a += rng.normal(0, 0.25)
        ax = 'y' if up > 0.8 else 'x' if abs(math.cos(a)) > 0.7 else 'z'
        px = py = pz = None
        for k in range(-2, L * 2):
            x, y, z = int(round(x0 + math.cos(a) * k * .5)), int(round(g + 1 + up * k * .5)), int(round(z0 + math.sin(a) * k * .5))
            if v.get(x, y, z) is None:
                v.set(x, y, z, b + '_log[axis=%s]' % ax)
    # small fires still burning
    for i in range(46):
        a = rng.uniform(0, 2 * math.pi); r = rng.uniform(34, WALL - 12)
        x, z = int(math.cos(a) * r), int(math.sin(a) * r); g = H.get((x, z))
        if g is not None and g <= UP + 3 and v.get(x, g + 1, z) is None and v.get(x, g + 2, z) is None:
            v.set(x, g, z, 'netherrack'); v.set(x, g + 1, z, FIRE)

    # ---- the village wall, the gate and the forest behind ----
    for x in range(-EXT, EXT + 1):
        for z in range(-EXT, EXT + 1):
            r = math.hypot(x, z)
            if not (WALL <= r < WALL + 4) or z < cliff_front(x) + 2:
                continue
            g = H[(x, z)]
            gate = abs(x) < 9 and z > 0
            for y in range(1, 15):
                if gate and y < 13:
                    continue
                v.set(x, g + y, z, 'dark_oak_planks' if y == 14 else 'red_terracotta' if y == 13 else 'spruce_planks' if y in (1, 12) else 'smooth_sandstone' if n.f3(x, y, z, 5) > -0.3 else 'white_terracotta')
    gz = WALL + 1
    for sx in (-1, 1):
        for y in range(1, 21):
            for dx in range(3):
                for dz in range(-1, 4):
                    v.set(sx * (9 + dx), UP + y, gz + dz, 'red_terracotta' if y < 19 else 'dark_oak_planks')
        for k in range(8):                              # the two green doors, wide open towards the village
            for y in range(1, 13):
                v.set(sx * 9 + sx * 0, UP + y, gz - 2 - k, 'green_terracotta' if y % 6 else 'gold_block' if k in (3, 4) else 'dark_oak_planks')
    for x in range(-15, 16):
        for dz in range(-3, 6):
            h = 21 + max(0, 3 - abs(dz - 1)) + (1 if abs(x) > 12 else 0)
            v.set(x, UP + h, gz + dz, 'green_terracotta')
            if abs(dz - 1) < 2:
                v.set(x, UP + 20, gz + dz, 'dark_oak_planks')
    for i in range(520):
        a = rng.uniform(0, 2 * math.pi); r = rng.uniform(WALL + 6, EXT - 2)
        x, z = int(math.cos(a) * r), int(math.sin(a) * r); g = H.get((x, z))
        if g is None or v.get(x, g + 1, z) or abs(x) < 6 and z > 0:
            continue
        tree(v, x, g + 1, z, rng, kind='oak' if rng.random() < .7 else 'dark_oak', height=int(rng.integers(8, 14)))
    for i in range(130):                                # the woods on top of the mountain
        x = int(rng.uniform(-88, 88)); z = int(rng.uniform(-EXT, cliff_front(x) - 12)); g = H.get((x, z))
        if g is not None and g > 40 and v.get(x, g + 1, z) is None:
            tree(v, x, g + 1, z, rng, kind='oak' if rng.random() < .7 else 'spruce')

    # ---- the Chibaku Tensei left in the sky ----
    mx, my, mz, mr = 118, 118, -34, 23
    stone = Pick(n, [('stone', 4), ('andesite', 3), ('packed_mud', 3), ('coarse_dirt', 3), ('tuff', 2)], 5)
    def ball(X, Y, Z):
        d = np.sqrt((X - mx) ** 2 + (Y - my) ** 2 + (Z - mz) ** 2) - mr
        w = np.sin(X * .55 + Y * .31) * 1.4 + np.sin(Y * .62 - Z * .47) * 1.4 + np.sin(Z * .73 + X * .21) * 1.2
        return d + w
    _np_sculpt(v, ((mx - 28, my - 28, mz - 28), (mx + 28, my + 28, mz + 28)), ball, lambda x, y, z: stone.at(x, y, z), shell=7)
    for i in range(9):
        d = rng.normal(0, 1, 3); d /= np.linalg.norm(d)
        src = Vox(); konoha_house(src, 0, 0, 0, int(rng.integers(3, 6)), 3, 6, rng, roof=ROOFS[int(rng.integers(len(ROOFS)))])
        c = np.array([mx, my, mz]) + d * (mr - 1)
        place(v, src, c, yaw=math.atan2(d[2], d[0]), pitch=math.asin(d[1]) - math.pi / 2, over=False)
    for i in range(16):
        d = rng.normal(0, 1, 3); d /= np.linalg.norm(d); rr = rng.uniform(1.2, 3.4)
        c = np.array([mx, my, mz]) + d * rng.uniform(mr + 7, mr + 14)
        for x in range(-4, 5):
            for y in range(-4, 5):
                for z in range(-4, 5):
                    if x * x + y * y * 1.3 + z * z < rr * rr + n.f3(x + i * 9, y, z, 2, 1) * 2:
                        v.set(int(c[0]) + x, int(c[1]) + y, int(c[2]) + z, stone.at(x + i * 7, y, z))
    F = mr + 22
    meta = dict(universo='naruto', personagem='Pain', lugar='Vila da Folha devastada', nome='Vila da Folha devastada',
                canon='A Vila da Folha logo depois do Shinra Tensei gigante: uma cratera enorme onde ficava a vila, casas arremessadas e meio enterradas apontando pra fora, a borda com os prédios rasgados, o monte dos Hokages olhando tudo e a bola de pedra do Chibaku Tensei no céu.',
                R=R, altura=90, ceu=['#7fa6cf', '#d9cdb8'], neblina=[170, 430],
                jogador=[0, 1, 26], desafiante=[0, 1, -22], camLado=[96, 74, 132], alvoY=12, aberto=True,
                tints=dict(grass=(122, 158, 74), foliage=(96, 142, 62)),
                flutua=[(mx - F, my - F, mz - F, mx + F, my + F, mz + F)])
    return v, meta

FONT = {'M': ('10001', '11011', '10101', '10101', '10001', '10001', '10001'), 'A': ('01110', '10001', '10001', '11111', '10001', '10001', '10001'),
        'R': ('11110', '10001', '10001', '11110', '10100', '10010', '10001'), 'I': ('111', '010', '010', '010', '010', '010', '111'),
        'N': ('10001', '11001', '10101', '10101', '10011', '10001', '10001'), 'E': ('11111', '10000', '10000', '11110', '10000', '10000', '11111')}
GULL = ('1100000000000000011', '1111000000000001111', '0111110001000111110', '0011111011101111100', '0000111111111110000',
        '0000001111111000000', '0000000111110000000', '0000000011100000000', '0000000001000000000')

def ship(L, B, D, hull, trim, sail, whale=False, broken=0.0, seed=1):
    """A sailing ship along +x (its bow), keel at y = 0, deck at y = D."""
    s = Vox(); n = Noise(seed); hl = L // 2
    def wid(x, y):
        t = x / hl
        w = B / 2 * (1 - max(0, t) ** 2.6) ** 0.75 * (1 - 0.35 * max(0, -t) ** 4)
        return w * (0.42 + 0.58 * min(1, (y + 1) / (D * 0.7)) ** 0.6)
    for x in range(-hl, hl + 1):
        rise = int(round(5 * max(0, abs(x) / hl - 0.55) ** 1.2 * 2.2))
        for y in range(0, D + 3 + rise):
            w = wid(x, min(y, D))
            for z in range(-int(w), int(w) + 1):
                edge = abs(z) > int(w) - 1 or y == 0 or abs(x) >= hl - 1 or wid(x + 1, min(y, D)) < abs(z)
                if edge:
                    port = y == D - 3 and x % 5 == 0 and abs(x) < hl * .7
                    s.set(x, y, z, 'black_concrete' if port else trim if y in (D, D + 2 + rise) or y == D - 5 else hull)
                elif y == D + (rise if abs(x) > hl * .55 else 0) or y == D - 6:
                    s.set(x, y, z, 'spruce_planks' if x % 6 else 'dark_oak_planks')
    # the stern castle
    for x in range(-hl + 2, -hl + 2 + L // 6):
        w = int(wid(x, D)) - 1
        for z in range(-w, w + 1):
            for y in range(D, D + 10):
                if abs(z) == w or x in (-hl + 2, -hl + 1 + L // 6) or y in (D + 9,):
                    s.set(x, y, z, 'orange_stained_glass' if y in (D + 5, D + 6) and (x + z) % 3 == 0 else trim if y == D + 9 else hull)
    if whale:
        for x in range(hl - 9, hl + 12):
            for y in range(D - 9, D + 12):
                for z in range(-9, 10):
                    d = math.sqrt(((x - hl - 1) / 10.5) ** 2 + ((y - D - 1) / 9.0) ** 2 + (z / 7.6) ** 2)
                    if d <= 1:
                        eye = abs(abs(z) - 6) < 2 and abs(x - hl - 3) < 1.2 and abs(y - D - 3) < 1.2
                        mouth = y == D - 3 and x > hl + 1
                        s.set(x, y, z, 'black_concrete' if eye or mouth else 'light_gray_concrete' if y < D - 4 and z % 2 else 'white_concrete')
    for k, fx in enumerate((-0.42, 0.02, 0.44)):
        mx = int(fx * hl); H = int(L * (0.62, 0.78, 0.6)[k])
        if broken and k == 1:
            H = int(H * .45)
        for y in range(D - 5, D + H):
            for dx, dz in ((0, 0), (1, 0), (0, 1), (1, 1)) if y < D + H * .6 else ((0, 0),):
                s.set(mx + dx, y, dz, 'dark_oak_log[axis=y]')
        for (y0, sh, sw) in ((0.16, 0.34, 0.62), (0.56, 0.28, 0.48)):
            a, b = int(D + H * y0), int(D + H * (y0 + sh)); half = int(B * sw)
            if broken and k == 1 and y0 > .3:
                continue
            for z in range(-half - 1, half + 2):
                s.set(mx, b + 1, z, 'dark_oak_log[axis=z]'); 
            for y in range(a, b + 1):
                v_ = (y - a) / max(1, b - a)
                for z in range(-half, half + 1):
                    if n.f2(y + k * 40, z, 5, 2) > 0.52 - broken * .5:
                        continue
                    bulge = 1 + int(round(3.2 * math.sin(math.pi * v_) * math.cos(z / half * 1.4)))
                    gx, gy = z + 9, int((b - 1 - y))
                    mark = k == 1 and not whale and 0 <= gy < 9 and 0 <= gx < 19 and GULL[gy][gx] == '1'
                    s.set(mx + bulge, y, z, 'blue_wool' if mark else sail)
                    if v_ > .9:
                        for q in range(0, bulge):
                            s.set(mx + q, y, z, sail)
    return s

@arena('barbanegra')
def marineford():
    """Marineford at the end of the war: the stone plaza under the execution scaffold and the white fortress of the
    Marines, the crescent bay frozen solid with the ships caught in it, the two frozen waves, the siege wall torn, the
    island split by the Gura Gura and, on the plaza, the first pool of the Yami Yami."""
    v = Vox(); n = Noise(8801); rng = np.random.default_rng(8801)
    R, EXT, T, SEA = 66, 166, 13, -5
    BZ, BR = 132, 92
    def bay(x, z):
        return BR - math.hypot(x, z - BZ) + n.f2(x, z, 14, 2) * 1.2          # > 0 inside the bay
    def crack_x(z):
        return 27 + n.f2(z, 3, 26, 2) * 15 + n.f2(z, 9, 6, 2) * 3.5
    def crack_w(z):
        return 2.4 + 1.6 * (n.f2(z, 40, 10, 2) + .4) + max(0, z) * 0.035
    def stairs(x):
        return abs(x) <= 24
    craters = [(-30, 12, 9, 3), (8, -20, 6, 2), (-12, 34, 5, 2), (46, -8, 7, 3), (-52, -28, 8, 3), (-44, 44, 6, 2)]
    pool = (-14, -34, 12)
    def base_h(x, z):
        if bay(x, z) > 0:
            return SEA + (1 if n.f2(x, z, 9, 3) > 0.32 else 0) + (1 if n.f2(x, z, 5, 2) > 0.55 else 0)
        if z < -72:
            if stairs(x):
                return min(T, int((-72 - z) // 1.5) + 1)
            return T if z < -78 + 0 else 0
        h = 0
        for cx, cz, cr, cd in craters:
            d = math.hypot(x - cx, z - cz) / cr
            if d < 1:
                h = min(h, -cd * (1 - d * d))
            elif d < 1.3 and h == 0:
                h = 0.8 if n.f2(x, z, 2) > 0 else 0
        return int(round(h))
    def hmap(x, z):
        r = math.hypot(x, z)
        if r > EXT:
            return None
        if r > 154 and bay(x, z) <= 0:
            return SEA - 4
        h = base_h(x, z)
        cx, cw = crack_x(z), crack_w(z)
        if abs(x - cx) < cw and z > -104:
            return min(h, SEA - 9 + int(abs(x - cx) * 2) - (T == h) * 0)
        if math.hypot(x - pool[0], z - pool[1]) < pool[2] + n.f2(x, z, 5, 2) * 4 and h == 0:
            return -1
        return h
    stone = Pick(n, [('stone_bricks', 5), ('stone', 2), ('andesite', 2), ('cracked_stone_bricks', 3)], 7)
    ice = Pick(n, [('snow_block', 7), ('packed_ice', 2), ('light_blue_concrete', 0.4)], 8)
    ice_far = Pick(n, [('snow_block', 4), ('packed_ice', 5), ('blue_ice', 2)], 8)
    rub = Pick(n, [('cobblestone', 3), ('stone', 2), ('andesite', 2), ('gravel', 2)], 3)
    dark = Pick(n, [('black_concrete', 6), ('coal_block', 3), ('obsidian', 1)], 4)
    def top(x, y, z, h):
        r = math.hypot(x, z)
        if abs(x - crack_x(z)) < crack_w(z) and z > -104:
            return 'magma_block' if n.f2(x, z, 4) > 0.35 else 'deepslate'
        if bay(x, z) > 0:
            return ice.at(x, y, z) if r < 104 else ice_far.at(x, y, z)
        if r > 154:
            return 'sand' if n.f2(x, z, 6) > 0 else 'gravel'
        if h == -1 and math.hypot(x - pool[0], z - pool[1]) < 20:
            return dark.at(x, y, z)
        for cx, cz, cr, cd in craters:
            if math.hypot(x - cx, z - cz) < cr * 1.25:
                return rub.at(x, y, z)
        if abs(x - crack_x(z)) < crack_w(z) + 2.5 and n.f2(x, z, 3) > -0.1:
            return rub.at(x, y, z)
        # plaza: rings round the centre, spokes, and big slabs between them
        if r < 62:
            a = (math.atan2(z, x) / (2 * math.pi) * 16) % 1
            if abs(r - 60) < 1.2 or abs(r - 38) < 0.8 or abs(r - 16) < 0.8:
                return 'polished_andesite'
            if abs(a - .5) * 2 * math.pi / 16 * r < 0.55 and r > 16:
                return 'polished_andesite'
            if r < 8:
                return 'blue_concrete' if int(r) % 3 == 1 else 'smooth_stone'
        if n.f2(x, z, 8, 3) > 0.40:
            return 'cracked_stone_bricks'
        return 'smooth_stone' if (x // 9 + z // 9) % 2 and n.f2(x, z, 5) > -0.4 else 'polished_andesite' if x % 9 and z % 9 else 'stone_bricks'
    def deep(x, y, z, h):
        if bay(x, z) > 0:
            return 'packed_ice' if y > SEA - 3 else 'blue_ice'
        k = (y + n.f2(x, z, 18, 2) * 2) % 6
        return 'deepslate' if y < SEA - 3 else 'andesite' if k < 1.5 else stone.at(x, y, z)
    H = terrain(v, hmap, -EXT, EXT, -EXT, EXT, top, deep, deep, min_depth=5)
    for (x, z), h in H.items():                     # the open sea behind the island
        if h == SEA - 4 and math.hypot(x, z) > 154:
            for y in range(h + 1, SEA + 1):
                if v.get(x, y, z) is None:
                    v.set(x, y, z, 'water')
    # steps of the big stairs and the edge of the terrace
    for x in range(-24, 25):
        for z in range(-93, -72):
            h = H[(x, z)]
            if v.get(x, h, z) and h < T and H[(x, z - 1)] > h and abs(x - crack_x(z)) > crack_w(z) + 1:
                v.set(x, h + 1, z, 'stone_brick_stairs[facing=north,half=bottom,shape=straight]')
    for x in range(-150, 151):
        z = -79
        if H.get((x, z)) != T or stairs(x):
            continue
        for y in (1, 2):
            v.set(x, T + y, z, 'white_concrete' if y == 1 or x % 4 < 2 else None)
    for sx in (-1, 1):                               # lamp pillars by the stairs
        for z in (-71, -95):
            g = H[(sx * 27, z)]
            for y in range(1, 9):
                v.set(sx * 27, g + y, z, 'white_concrete' if y < 8 else 'sea_lantern')

    # ---- the fortress ----
    cz = -124
    def crack(x, y, z):
        w = 1.3 + max(0, 40 - y) * 0.055
        return abs(x - 24 - n.f2(y, 71, 9, 3) * 9 - (y - 13) * 0.10) < w and z > cz + 4
    tiers = [(56, 29, T, 21), (46, 24, T + 25, 17), (35, 19, T + 46, 15), (24, 14, T + 65, 13), (13, 9, T + 82, 11)]
    roofs = Pick(n, [('dark_prismarine', 8), ('prismarine_bricks', 1)], 5)
    for i, (hw, hd, y0, h) in enumerate(tiers):
        for x in range(-hw, hw + 1):
            for z in range(-hd, hd + 1):
                edge = abs(x) == hw or abs(z) == hd
                along = x if abs(z) == hd else z
                inner = min(hw - abs(x), hd - abs(z))
                for y in range(1, h + 1):
                    p = (x, y0 + y, cz + z)
                    if crack(*p):
                        continue
                    if edge:
                        pil = along % 9 == 0
                        win = not pil and along % 9 in (3, 4, 5, 6) and y % 7 in (3, 4, 5) and i != 1
                        b = 'polished_andesite' if pil else 'light_blue_stained_glass' if win else 'blue_concrete' if y == h else 'polished_andesite' if y <= 2 else 'white_concrete'
                        v.set(*p, b)
                    elif y == h or y % 7 == 0 and inner < 9:
                        v.set(*p, 'smooth_stone')
                    elif i == 0 and x % 14 == 0 and z % 14 == 0:
                        v.set(*p, 'light_gray_concrete')
        # curved tiled eave all round
        out = 7 if i < 4 else 5
        inx, inz = (tiers[i + 1][0], tiers[i + 1][1]) if i < 4 else (0, 0)
        for x in range(-hw - out, hw + out + 1):
            for z in range(-hd - out, hd + out + 1):
                ex, ez = abs(x) - inx, abs(z) - inz
                d = max(ex, ez)
                if d < 0:
                    continue
                full = max(hw + out - inx, 1) if ex >= ez else max(hd + out - inz, 1)
                t = d / full
                corner = min(abs(x) / (hw + out), abs(z) / (hd + out)) ** 8
                rise = 4 if i < 4 else 8
                y = y0 + h + int(round(rise * (1 - t) ** 1.5 - 1.2 * t + corner * 3.2))
                for yy in (y, y + 1):
                    if not crack(x, yy, cz + z):
                        v.set(x, yy, cz + z, 'gold_block' if corner > .72 and yy == y + 1 else roofs.at(x, yy, z) if (x if ez >= ex else z) % 4 else 'prismarine_bricks')
    top_y = T + 82 + 11 + 8
    for y in range(top_y, top_y + 22):
        v.set(0, y, cz, 'light_gray_concrete')
    for z in range(1, 15):
        for y in range(top_y + 11, top_y + 21):
            v.set(int(round(math.sin(z / 2.6) * 1.3)), y, cz + z, 'blue_wool' if (y - top_y - 11, z) in {(k, 3 + abs(6 - 2 * k) // 2) for k in range(2, 7)} else 'white_wool')
    # the great door
    for x in range(-9, 10):
        for y in range(1, 17):
            if abs(x) <= 9 and y <= 11 + math.sqrt(max(0, 81 - x * x)) * .55:
                v.set(x, T + y, cz + 29, 'blue_concrete' if abs(x) > 7 or y > 14 else 'gold_block' if x in (-1, 1) and y == 6 else 'dark_oak_planks' if x else 'spruce_planks')
    # MARINE, two blocks to the pixel, on the second storey; the gull above it
    word = 'MARINE'; width = sum(len(FONT[c][0]) + 1 for c in word) - 1
    px = -width
    for c in word:
        for ry, row in enumerate(FONT[c]):
            for rx, on in enumerate(row):
                if on == '1':
                    for a in (0, 1):
                        for b in (0, 1):
                            p = (px + rx * 2 + a, T + 25 + 16 - ry * 2 - b, cz + 25)
                            if not crack(*p):
                                v.set(*p, 'blue_concrete')
        px += (len(FONT[c][0]) + 1) * 2
    for ry, row in enumerate(GULL):
        for rx, on in enumerate(row):
            if on == '1':
                v.set(rx - 9, T + 46 + 13 - ry, cz + 20, 'blue_concrete')
    # round towers either side
    for sx in (-1, 1):
        tx, tz = sx * 78, -104
        for x in range(-13, 14):
            for z in range(-13, 14):
                d = math.hypot(x, z)
                for y in range(1, 47):
                    if 8.4 < d <= 10:
                        a = int((math.atan2(z, x) + math.pi) * 10)
                        v.set(tx + x, T + y, tz + z, 'light_blue_stained_glass' if y % 12 in (6, 7, 8) and a % 8 < 2 else 'blue_concrete' if y % 23 == 0 else 'white_concrete')
                    elif d <= 8.4 and y % 12 == 0:
                        v.set(tx + x, T + y, tz + z, 'smooth_stone')
                if d <= 13:
                    for k in (0, 1):
                        v.set(tx + x, T + 46 + k + int((13 - d) * 1.35), tz + z, 'dark_prismarine')

    # ---- the execution scaffold ----
    sy, sz = 25, -52
    for x in range(-9, 10):
        for z in range(-6, 7):
            if abs(x) in (8, 9) and abs(z) in (5, 6):
                for y in range(1, sy):
                    v.set(x, y, sz + z, 'stripped_dark_oak_log[axis=y]')
            v.set(x, sy, sz + z, 'spruce_planks' if x % 3 else 'dark_oak_planks')
            if abs(x) == 9 or abs(z) == 6:
                v.set(x, sy - 1, sz + z, 'dark_oak_planks')
                if (x + z) % 3 == 0 and not (z == 6 and abs(x) < 6):
                    v.set(x, sy + 1, sz + z, 'spruce_fence')
    for z in (-6, 6):
        for lv in (0, 1, 2):
            for t in range(17):
                y = 1 + lv * 8 + t // 2
                v.set(-8 + t, y, sz + z, 'spruce_log[axis=x]'); v.set(8 - t, y, sz + z, 'spruce_log[axis=x]')
            for x in range(-8, 9):
                v.set(x, 8 + lv * 8, sz + z, 'dark_oak_log[axis=x]')
    for x in (-9, 9):
        for lv in (0, 1, 2):
            for t in range(12):
                v.set(x, 1 + lv * 8 + int(t * .7), sz - 6 + t, 'spruce_log[axis=z]')
                v.set(x, 1 + lv * 8 + int(t * .7), sz + 6 - t, 'spruce_log[axis=z]')
    for x in range(-3, 4):                            # the block he knelt on
        v.set(x, sy + 1, sz + 2, 'smooth_stone')
    for sx in (-3, 3):
        for y in range(sy + 2, sy + 6):
            v.set(sx, y, sz + 2, 'light_gray_concrete')

    # ---- the siege wall along the quay: steel plates, some down ----
    for k in range(-26, 27):
        a = -math.pi / 2 + k * 0.0555
        ox, oz = math.cos(a) * (BR + 3), BZ + math.sin(a) * (BR + 3)
        if abs(ox) < 13 or abs(ox - crack_x(oz)) < 7 or (k * 7) % 11 in (3, 9):
            continue
        far = math.hypot(ox, oz) > 100
        s = Vox(); hh = 15 if far else int(rng.integers(7, 14))
        for x in range(0, 2):
            for y in range(0, hh + 1):
                for z in range(-2, 3):
                    s.set(x, y, z, 'black_concrete' if y == 8 and z == 0 else 'polished_deepslate' if y in (0, hh) or abs(z) == 2 else 'polished_andesite' if n.f3(k * 9, y, z, 3) > -.2 else 'gray_concrete')
        fall = 0 if far else [0, 0, -0.25, -0.5, 0.2][int(rng.integers(5))]
        place(v, s, (ox, 0, oz), yaw=a, pitch=fall)
    # ---- the town on the two horns of the crescent and its outer wall ----
    spots = []; tries = 0
    while tries < 1500 and len(spots) < 62:
        tries += 1
        a = rng.uniform(0, 2 * math.pi); r = rng.uniform(103, 143); x, z = int(math.cos(a) * r), int(math.sin(a) * r)
        w = int(rng.integers(4, 7))
        if bay(x, z) > -w - 5 or z < -60 or any(math.hypot(x - p, z - q) < w + c + 2 for p, q, c in spots):
            continue
        spots.append((x, z, w)); src = Vox(); roof = ['deepslate_tiles', 'cyan_terracotta', 'dark_prismarine', 'dark_prismarine', 'red_terracotta'][int(rng.integers(5))]
        if rng.random() < .35:
            leaf_tower(src, 0, 0, 0, w, int(rng.integers(3, 5)), rng, roof)
        else:
            konoha_house(src, 0, 1, 0, w, int(rng.integers(3, w + 1)), int(rng.integers(6, 11)), rng, roof=roof)
        place(v, src, (x, H.get((x, z), 0), z), yaw=round(rng.uniform(0, 3)) * math.pi / 2)
    for x in range(-EXT, EXT + 1):
        for z in range(-EXT, EXT + 1):
            r = math.hypot(x, z)
            if 148 <= r < 152 and bay(x, z) < 0:
                g = H[(x, z)]
                an = int((math.atan2(z, x) + math.pi) * r)
                for y in range(g + 1, T + 9):
                    if y == T + 8 and an % 6 < 3:
                        continue
                    v.set(x, y, z, 'blue_concrete' if y == T + 5 else 'white_concrete' if y > T else 'stone_bricks')

    # ---- the frozen waves ----
    def wave(a0, a1, rad, top_h, lean, seed):
        """A breaking wave frozen along an arc of the bay (angles seen from its centre), curling away from it."""
        m = 420
        for i in range(m + 1):
            s = i / m; a = a0 + (a1 - a0) * s
            hh = top_h * math.sin(math.pi * s) ** 0.7 * (0.86 + 0.2 * n.f2(s * 60, seed, 6, 2))
            for y in range(0, int(hh) + 1):
                t = y / max(1.0, hh)
                off = lean * t ** 2.3 + n.f2(s * 90, y * .6 + seed, 7, 2) * 1.6
                w = 8.5 * (1 - t) ** 1.15 + 1.6
                for u in np.arange(-w, w + .01, 0.7):
                    q = rad + off + u
                    x, z = int(math.floor(math.cos(a) * q)), int(math.floor(BZ + math.sin(a) * q))
                    if math.hypot(x, z) < EXT - 1:
                        v.set(x, SEA + 1 + y, z, 'snow_block' if t > .93 or u > w - 1.4 and n.f3(x, y, z, 4) > .1 else 'blue_ice' if n.f3(x, y * .5, z, 5) > .18 else 'packed_ice')
            # the lip: it falls over in claws
            if hh > 10:
                claw = 3 + int(7 * max(0, n.f2(s * 140, seed + 5, 4, 2) + .35))
                for k in range(claw):
                    q = rad + lean + 1 + 3.2 * math.sin(k / claw * 1.5)
                    for u in (0, .7, 1.4):
                        x, z = int(math.floor(math.cos(a) * (q + u))), int(math.floor(BZ + math.sin(a) * (q + u)))
                        v.set(x, SEA + 1 + int(hh) - k, z, 'snow_block' if k < 2 else 'packed_ice')
    wave(math.radians(-158), math.radians(-112), 68, 44, 17, 3)
    wave(math.radians(-66), math.radians(-24), 66, 50, 18, 11)
    # ---- the ships caught in the ice ----
    place(v, ship(62, 21, 15, 'dark_oak_planks', 'white_concrete', 'white_wool', whale=True, seed=5), (3, SEA - 5, 112), yaw=-math.pi / 2, pitch=0.05, roll=0.05)
    place(v, ship(48, 16, 12, 'polished_andesite', 'blue_concrete', 'white_wool', broken=.35, seed=6), (-38, SEA - 5, 132), yaw=-math.pi / 2 - .5, pitch=0.12, roll=-0.16)
    place(v, ship(48, 16, 12, 'polished_andesite', 'blue_concrete', 'white_wool', broken=.2, seed=7), (44, SEA - 6, 134), yaw=-math.pi / 2 + .45, pitch=-0.08, roll=0.18)
    # blocks of ice pushed up round the hulls and along the quay
    for i in range(130):
        a = rng.uniform(-math.pi, 0) if rng.random() < .6 else rng.uniform(0, 2 * math.pi); q = rng.uniform(20, BR - 3)
        x0, z0 = int(math.cos(a) * q), int(BZ + math.sin(a) * q)
        if math.hypot(x0, z0) > EXT - 4:
            continue
        g = H.get((x0, z0), SEA); h = int(rng.integers(2, 7)); d = rng.normal(0, .5, 2)
        for y in range(h):
            w = (h - y) * .5
            for x in range(-3, 4):
                for z in range(-3, 4):
                    if abs(x) + abs(z) <= w:
                        p = (int(x0 + x + d[0] * y), g + 1 + y, int(z0 + z + d[1] * y))
                        if v.get(*p) is None:
                            v.set(*p, 'packed_ice' if (x + y + z) % 3 else 'blue_ice')
    # ---- what the war left on the plaza ----
    for i in range(34):
        a = rng.uniform(0, 2 * math.pi); r = rng.uniform(14, 94); x0, z0 = int(math.cos(a) * r), int(math.sin(a) * r)
        if H.get((x0, z0), 9) not in (0, 1) or abs(x0) < 7:
            continue
        rr = rng.uniform(1.4, 3.6)
        for x in range(-4, 5):
            for z in range(-4, 5):
                hh = int(rr * (1 - (x * x + z * z) / (rr * rr * 1.7)) + n.f2(x0 + x, z0 + z, 2) * 1.4)
                g = H.get((x0 + x, z0 + z), -9)
                if g >= 0:
                    for y in range(1, hh + 1):
                        if v.get(x0 + x, g + y, z0 + z) is None:
                            v.set(x0 + x, g + y, z0 + z, ['stone_bricks', 'cobblestone', 'white_concrete', 'stone'][int(rng.integers(4))])
    for i in range(16):                               # cannonballs and flag poles
        a = rng.uniform(0, 2 * math.pi); r = rng.uniform(30, 92); x0, z0 = int(math.cos(a) * r), int(math.sin(a) * r)
        g = H.get((x0, z0), -9)
        if g not in (0, 1) or v.get(x0, g + 1, z0):
            continue
        if i % 2:
            for x in range(-1, 2):
                for y in range(0, 3):
                    for z in range(-1, 2):
                        if abs(x) + abs(y - 1) + abs(z) < 3:
                            v.set(x0 + x, g + y, z0 + z, 'black_concrete' if (x, y, z) != (1, 2, 0) else 'gray_concrete')
        else:
            for y in range(1, 13):
                v.set(x0, g + y, z0, 'dark_oak_fence' if y < 12 else 'dark_oak_planks')
            for x in range(1, 7):
                for y in range(8, 12):
                    if not (x > 3 and n.f2(x0 + x, y, 2) > .25):
                        v.set(x0 + x, g + y, z0, 'blue_wool' if x in (2, 3) and y in (9, 10) else 'white_wool')
    for i in range(30):
        a = rng.uniform(0, 2 * math.pi); r = rng.uniform(28, 140); x, z = int(math.cos(a) * r), int(math.sin(a) * r); g = H.get((x, z))
        if g is not None and g in (0, T) and v.get(x, g + 1, z) is None and v.get(x, g + 2, z) is None:
            v.set(x, g, z, 'netherrack'); v.set(x, g + 1, z, FIRE)
    meta = dict(universo='onepiece', personagem='Barba Negra', lugar='Marineford', nome='Marineford',
                canon='A praça de Marineford no fim da guerra: o palanque da execução na frente da fortaleza da Marinha, a baía em meia-lua congelada com os navios presos, as duas ondas congeladas, o muro de cerco rasgado, a ilha rachada pela Gura Gura e a primeira poça da Yami Yami no chão.',
                R=R, altura=70, ceu=['#5d86b3', '#c9d3da'], neblina=[180, 440],
                jogador=[0, 1, 28], desafiante=[0, 1, -26], camLado=[104, 70, 118], alvoY=14, aberto=True)
    return v, meta
