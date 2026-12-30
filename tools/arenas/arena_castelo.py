"""Kokushibo's room in the Infinity Castle, after the manga (chapters 164 to 178; Stark 2026-12-29: "recriar a arena do
kokushibo no castelo infinito, so q bem grande", no moon symbol): a wooden floor laid in diamonds, black lacquered columns on
golden lotus feet in straight rows, lattice doors under heavy black beams, a ceiling of pale paper. The fight is one flat
solid floor of radius 110; inside it the rows open up to twelve columns far apart (Stark 2026-12-30: things to break in the
middle are good, as long as there is room to move between them)."""
import math
import numpy as np
from grid import Grid, fbm

R, FLAT, DEEP = 110, 116, 42                          # the fight, the solid ground under it
WALL, EXT = 178, 196                                  # where the rooms of the castle start and end
BOT, TOP = 0, 130                                     # floor and ceiling
D0 = 12                                               # facade depth index of the wall plane (0..D0 stands out into the hall)
LAMP, PAPER = 'ochre_froglight[axis=y]', 'smooth_sandstone'
DARK = 'dark_oak_planks'

class Face:
    """One wall of the canyon, drawn flat: u along it, y up, d outwards (0 = the wall plane, negative = into the hall)."""
    def __init__(self, g, seed):
        self.g = g; self.w = np.zeros((2 * EXT + 1, TOP - BOT + 1, D0 + EXT - WALL + 1), np.uint16); self.rng = np.random.default_rng(seed)

    def box(self, u0, y0, d0, u1, y1, d1, b):
        u0, u1 = sorted((int(u0), int(u1))); y0, y1 = sorted((int(y0), int(y1))); d0, d1 = sorted((int(d0), int(d1)))
        self.w[max(0, u0 + EXT):max(0, u1 + EXT + 1), max(0, y0 - BOT):max(0, y1 - BOT + 1), max(0, d0 + D0):max(0, d1 + D0 + 1)] = self.g.id(b)

    def paper(self, u0, y0, u1, y1, d, lit=True, pw=4, ph=4):
        """A shoji: dark lattice, paper, and a lamp behind one square in the middle of every panel."""
        for u in range(u0, u1 + 1):
            for y in range(y0, y1 + 1):
                a, b = (u - u0) % pw, (y1 - y) % ph
                f = a == 0 or b == 0 or u == u1 or y == y0
                lamp = lit and a == pw // 2 and b == ph // 2 and ((u - u0) // pw * 2 + (y1 - y) // ph) % 5 == 0
                self.box(u, y, d, u, y, d, DARK if f else LAMP if lamp else PAPER)

    def frame(self, u0, y0, u1, y1, d=-1):
        self.box(u0, y0, d, u1, y0, 0, 'dark_oak_log[axis=U]'); self.box(u0, y1, d, u1, y1, 0, 'dark_oak_log[axis=U]')
        self.box(u0, y0, d, u0, y1, 0, 'dark_oak_log[axis=y]'); self.box(u1, y0, d, u1, y1, 0, 'dark_oak_log[axis=y]')

    def eave(self, u0, u1, y, out=5):
        """A tiled roof over a storey, coming out into the hall."""
        for k in range(out + 1):
            yy = y + (out - k) * .5; top = int(math.floor(yy)); half = yy - top >= .5
            for u in range(u0 - 1, u1 + 2):
                b = 'cyan_terracotta' if u % 3 == 0 else 'deepslate_tiles'
                if k == out: b = 'gold_block' if (u - u0 + 1) % (u1 - u0 + 2) == 0 else 'polished_blackstone'
                self.box(u, top, -k, u, top, -k, b)
                if half: self.box(u, top + 1, -k, u, top + 1, -k, 'deepslate_tile_slab[type=bottom]')
        self.box(u0, y - 1, -out + 2, u1, y - 1, 0, DARK)

    def room(self, u0, y0, u1, y1, dep, way):
        """An open room. way: 0 as it should be, 1 upside down, 2 and 3 lying on a side."""
        self.box(u0, y0, 0, u1, y1, dep + 1, DARK); self.box(u0 + 1, y0 + 1, -1, u1 - 1, y1 - 1, dep, None)
        W, H = (u1 - u0 - 1, y1 - y0 - 1) if way < 2 else (y1 - y0 - 1, u1 - u0 - 1)
        def b(a0, h0, d0, a1, h1, d1, s):                             # room coordinates: a across, h over its floor
            if way == 0: self.box(u0 + 1 + a0, y0 + h0, d0, u0 + 1 + a1, y0 + h1, d1, s)
            elif way == 1: self.box(u0 + 1 + a0, y1 - h0, d0, u0 + 1 + a1, y1 - h1, d1, s)
            elif way == 2: self.box(u0 + h0, y0 + 1 + a0, d0, u0 + h1, y0 + 1 + a1, d1, s)
            else: self.box(u1 - h0, y0 + 1 + a0, d0, u1 - h1, y0 + 1 + a1, d1, s)
        up = 'y' if way < 2 else 'U'
        for a in range(W):
            for d in range(dep + 1): b(a, 0, d, a, 0, d, DARK if a % 8 == 0 or d % 4 == 0 else 'bamboo_mosaic')
        # the back: sliding doors, some papers golden
        gold = self.rng.random() < .5
        for a in range(W):
            for h in range(1, H + 1):
                f = a % 5 == 0 or a == W - 1 or h == 1 or h == H or h == H - 3
                lamp = a % 10 == 7 and h == 4
                b(a, h, dep, a, h, dep, DARK if f else LAMP if lamp else 'gold_block' if gold and h < H - 3 and (a * 7 + h * 3 + a // 5 * 5) % 11 < 2 else 'orange_terracotta' if gold and h < H - 3 else PAPER)
        for a in (0, W - 1):
            for d in range(0, dep, 4): b(a, 1, d, a, H, d, 'stripped_dark_oak_log[axis=%s]' % up)
        for d in range(2, dep, 4): b(0, H, d, W - 1, H, d, 'stripped_dark_oak_log[axis=%s]' % ('U' if way < 2 else 'y'))
        for a in range(4, W - 2, 8):
            b(a, H - 1, dep // 2, a, H - 1, dep // 2, 'shroomlight'); b(a, H - 1, 1, a, H - 1, 1, 'shroomlight'); b(a, H - 2, dep // 2, a, H - 2, dep // 2, 'dark_oak_planks')
        k = self.rng.random()
        if W >= 9 and k < .5:                                         # low table and cushions
            c = W // 2; b(c - 1, 1, dep // 2 - 1, c + 1, 1, dep // 2, 'stripped_mangrove_wood[axis=y]')
            for s in (-3, 3): b(c + s, 1, dep // 2, c + s, 1, dep // 2, 'red_wool')
        elif W >= 9 and k < .8:                                       # a folding screen
            for a in range(2, 8): b(a, 1, dep - 2 - a % 2, a, 4, dep - 2 - a % 2, 'gold_block' if a % 3 else 'red_terracotta')
        if way == 0:
            self.box(u0 + 1, y0 + 1, -1, u1 - 1, y0 + 1, -1, 'mangrove_fence'); self.box(u0, y0, -2, u1, y0, 0, DARK)

    def corridor(self, u0, y0, u1, y1):
        """A corridor running away from the hall, frame after frame."""
        dep = 15; self.box(u0, y0, 0, u1, y1, dep + 1, DARK); self.box(u0 + 1, y0 + 1, -1, u1 - 1, y1 - 1, dep, None)
        for d in range(0, dep + 1):
            k = d // 5
            self.box(u0 + 1, y0 + 1, d, u0 + 1 + k, y1 - 1, d, DARK); self.box(u1 - 1 - k, y0 + 1, d, u1 - 1, y1 - 1, d, DARK)
            self.box(u0 + 1, y1 - 1 - k, d, u1 - 1, y1 - 1, d, DARK)
            self.box(u0 + 2 + k, y0, d, u1 - 2 - k, y0, d, 'bamboo_mosaic' if d % 5 else DARK)
            if d % 5 == 2:
                for u in (u0 + 1 + k, u1 - 1 - k): self.box(u, y0 + 3, d, u, y0 + 4, d, 'shroomlight')
        self.paper(u0 + 5, y0 + 1, u1 - 5, y1 - 5, dep)

    def timber(self, u0, y0, u1, y1):
        """Plaster between posts, a window here and there."""
        self.box(u0, y0, 0, u1, y1, 0, 'white_terracotta')
        for u in range(u0, u1 + 1, 6): self.box(u, y0, -1, u, y1, 0, 'dark_oak_log[axis=y]')
        for y in range(y0 + 5, y1 - 1, 6): self.box(u0, y, -1, u1, y, 0, 'dark_oak_log[axis=U]')
        for u in range(u0 + 1, u1 - 5, 6):
            for y in range(y0 + 1, y1 - 4, 6):
                if self.rng.random() < .55: self.paper(u, y, u + 4, y + 3, 0, True, 2, 3)

    def pod(self, u0, y0, u1, y1, out):
        """A room that sticks out of the wall under its own roof."""
        self.box(u0 + 1, y0 + 1, -out, u1 - 1, y1 - 3, 0, DARK)
        self.paper(u0 + 2, y0 + 3, u1 - 2, y1 - 4, -out)
        for u in (u0 + 1, u1 - 1): self.box(u, y0 + 1, -out, u, y1 - 3, -out, 'dark_oak_log[axis=y]')
        for s in (u0 + 1, u1 - 1):                                    # the lit sides
            for d in range(-out + 1, 0):
                for y in range(y0 + 3, y1 - 3): self.box(s, y, d, s, y, d, DARK if d % 3 == 0 or (y - y0) % 4 == 2 else LAMP if d % 3 == 1 and (y - y0) % 4 == 0 else PAPER)
        for k in range(3): self.box(u0 + 2 + k, y0 - k, -out + 2 + k * 2, u1 - 2 - k, y0 - k, 0, 'dark_oak_wood[axis=y]')
        for k in range(4):
            self.box(u0 - 1 + k, y1 - 2 + k, -min(D0, out + 2 - k), u1 + 1 - k, y1 - 2 + k, 0, 'deepslate_tiles' if k else 'polished_blackstone')

    def stairs(self, u, y, way, n, d=-6):
        """A long flight along the wall, three wide, with its handrail."""
        for k in range(n):
            a = u + way * k
            self.box(a, y + k // 2 - 2, d, a, y + k // 2 - 1, d + 2, DARK)
            self.box(a, y + k // 2, d, a, y + k // 2, d + 2, 'dark_oak_slab[type=bottom]' if k % 2 == 0 else 'spruce_planks')
            self.box(a, y + k // 2 + (1 if k % 2 else 1), d, a, y + k // 2 + 1, d, 'mangrove_planks' if k % 6 == 0 else 'mangrove_fence')
            if k % 12 == 6: self.box(a, y + k // 2 + 1, d, a, y + k // 2 + 2, d, 'mangrove_planks'); self.box(a, y + k // 2 + 3, d, a, y + k // 2 + 3, d, 'shroomlight')

    def build(self, keep):
        rng = self.rng; self.box(-EXT, BOT, 0, EXT, TOP, 1, DARK); cells = []
        def cut(u0, y0, u1, y1):
            w, h = u1 - u0, y1 - y0
            if (w > 34 or h > 20 or (w > 24 or h > 15) and rng.random() < .5) and (w >= 20 or h >= 18):
                if w >= 20 and (w / 30 > h / 20 or h < 18):
                    c = u0 + int(rng.uniform(.36, .64) * w); cut(u0, y0, c, y1); cut(c, y0, u1, y1)
                else:
                    c = y0 + int(rng.uniform(.38, .62) * h); cut(u0, y0, u1, c); cut(u0, c, u1, y1)
            else: cells.append((u0, y0, u1, y1))
        cut(-WALL, BOT, WALL, TOP); pods = []
        for u0, y0, u1, y1 in cells:
            if keep and u0 < keep[2] and u1 > keep[0] and y0 < keep[3] and y1 > keep[1]: continue
            k = rng.random(); w, h = u1 - u0, y1 - y0
            dep = lambda a, b: int(rng.integers(a, b))
            if k < .10: self.paper(u0, y0, u1, y1, 0, True, dep(4, 7), dep(4, 6))
            elif k < .16: self.box(u0, y0, 0, u1, y1, 1, 'stripped_spruce_log[axis=y]'); self.paper(u0 + 2, y0 + 3, u1 - 2, y1 - 3, 0, True, 3, 3)
            elif k < .42: self.room(u0, y0, u1, y1, dep(8, 14), 0)
            elif k < .54: self.room(u0, y0, u1, y1, dep(7, 12), 1)
            elif k < .67: self.room(u0, y0, u1, y1, dep(7, 12), dep(2, 4))
            elif k < .74 and w >= 14 and h >= 11: self.corridor(u0, y0, u1, y1)
            elif k < .90: self.timber(u0, y0, u1, y1); self.eave(u0, u1, y1, 5)
            elif w >= 12 and h >= 11: self.timber(u0, y0, u1, y1); pods.append((u0, y0, u1, y1, dep(5, 10)))
            else: self.room(u0, y0, u1, y1, dep(7, 12), 0)
            self.frame(u0, y0, u1, y1)
        for p in pods: self.pod(*p)
        for _ in range(7):
            u, y = rng.uniform(-90, 90), rng.uniform(BOT + 10, TOP - 40); way = 1 if u < 0 else -1; n = int(rng.integers(30, 58))
            if keep and max(u, u + way * n) > keep[0] - 4 and min(u, u + way * n) < keep[2] + 4 and y < keep[3] + 4 and y + n // 2 > keep[1] - 4: continue
            self.stairs(int(u), int(y), way, n)

    def put(self, side):
        """Onto the grid: 0 north (z = -WALL), 1 south, 2 west, 3 east."""
        g = self.g; nx = side < 2; axis = 'x' if nx else 'z'; m = np.arange(len(g.pal), dtype=np.uint16)
        for i, b in enumerate(list(g.pal)):
            if b and 'axis=U' in b: m = np.append(m, np.arange(len(m), len(g.pal), dtype=np.uint16)); m[i] = g.id(b.replace('axis=U', 'axis=' + axis))
        w = m[self.w]; u0 = -EXT - g.lo[0]; y0 = BOT - g.lo[1]; n = w.shape[2]
        for d in range(n):
            q = WALL + d - D0; p = (-q if side in (0, 2) else q) - g.lo[0]
            t = g.a[u0:u0 + w.shape[0], y0:y0 + w.shape[1], p] if nx else g.a[p, y0:y0 + w.shape[1], u0:u0 + w.shape[0]]
            s = w[:, :, d] if nx else w[:, :, d].T
            U = np.abs(np.arange(-EXT, EXT + 1)) <= max(WALL, q)
            ok = (s != 0) & (U[:, None] if nx else U[None, :])
            t[ok] = s[ok]

PITCH = 22                                            # the columns stand in straight rows

def parquet(g, X, Z):
    """The floor of the manga: wood laid in big diamonds, plank inside plank, a dark joint round every diamond."""
    I = g.id; x, z = np.floor(X).astype(int), np.floor(Z).astype(int); S = 32
    u, w = x + z, x - z; a, b = (u + S // 2) % S - S // 2, (w + S // 2) % S - S // 2; k = np.maximum(np.abs(a), np.abs(b))
    cu, cw = (u + S // 2) // S, (w + S // 2) // S; side = np.abs(a) > np.abs(b)
    f = np.where(k % 5 == 0, I('oak_planks'), np.where((side + cu + cw) % 2 == 0, I('stripped_oak_wood[axis=x]'), I('stripped_oak_wood[axis=z]')))
    f = np.where(np.abs(np.abs(a) - np.abs(b)) < 1, I('oak_planks'), f)      # the corners where the planks meet
    return np.where(k >= S // 2 - 1, I('spruce_planks'), f)

def column(g, x, z, r):
    """Black lacquer up to the ceiling, a grey shine down its sides, a golden lotus foot (and the same at the top)."""
    def h(Y): y = np.floor(Y); return np.minimum(y, TOP - y)
    def tip(X, Z): return np.abs(((np.arctan2(Z - z - .5, X - x - .5) / math.pi * 4) % 1) - .5) * 2      # 0 on a petal, 1 between two
    def inside(X, Y, Z): return np.hypot(X - x - .5, Z - z - .5) < r + .5 + 1.0 * (h(Y) <= 8 - np.floor(3.5 * tip(X, Z))) + .8 * (h(Y) <= 2)
    def ids(X, Y, Z, ax):
        y = h(Y); an = (np.arctan2(Z - z - .5, X - x - .5) / math.pi * 4) % 2; foot = np.hypot(X - x - .5, Z - z - .5) >= r + .5
        gold = np.where(y == 3, g.id('polished_blackstone'), np.where((y > 3) & (y < 7) & (tip(X, Z) > .62), g.id('raw_gold_block'), g.id('gold_block')))
        body = np.where((an > .82) & (an < 1.18), g.id('gray_concrete'), g.id('black_concrete'))
        return np.where(foot, gold, body)
    g.fill((x - r - 3, 1, z - r - 3), (x + r + 3, TOP - 1, z + r + 3), inside, ids)

def doors(g, x, z, along, n, H=17):
    """n blocks of tall lattice doors from (x, z): solid foot, close slats over pale paper, a heavy black beam on top."""
    def b(t, y, w, s): g.set(*((x + t, y, z + w) if along else (x + w, y, z + t)), s.replace('axis=U', 'axis=x' if along else 'axis=z'))
    for t in range(n + 1):
        u = t % 9; post = u == 0 or t == n
        for y in range(1, H + 1):
            rail = y in (1, 6, 14, H)
            s = 'stripped_spruce_log[axis=y]' if post else 'stripped_spruce_log[axis=U]' if rail else 'spruce_planks' if y < 6 else 'stripped_spruce_wood[axis=y]' if u % 2 else 'smooth_sandstone'
            b(t, y, 0, s)
            if post or rail: b(t, y, 1, s); b(t, y, -1, s)
        for y in range(H + 1, H + 4):
            for w in (-1, 0, 1): b(t, y, w, 'black_concrete' if y > H + 1 else 'polished_blackstone')

def castelo():
    g = Grid((-EXT, -DEEP - 1, -EXT), (EXT, TOP + 2, EXT), 4402); I = g.id; rng = g.rng; oy = DEEP + 1
    xs = zs = np.arange(-EXT, EXT + 1) + .5; X, Z = np.meshgrid(xs, zs, indexing='ij'); r = np.hypot(X, Z)
    for side in range(4):                                             # the castle on the four walls, over the doors
        f = Face(g, 910 + side * 7); f.build(None); f.put(side)
    ins = np.maximum(np.abs(X), np.abs(Z)) < WALL + 1; every = np.maximum(np.abs(X), np.abs(Z)) <= EXT
    # ---- the floor, and the solid ground under the fight
    F = parquet(g, X, Z); g.a[:, oy, :][ins] = F[ins]
    for k in (1, 2): g.a[:, oy - k, :][ins] = I('spruce_planks')
    lay = [('dark_oak_planks', 2), ('stone', 3), ('andesite', 4), ('stripped_dark_oak_wood[axis=y]', 1), ('tuff', 4), ('dark_oak_planks', 1), ('deepslate', 4)]
    seq = [b for b, n in lay for _ in range(n)]
    for k in range(1, DEEP + 1): g.a[:, oy - k, :][r <= FLAT] = I('bedrock') if k == DEEP else I(seq[(k - 1) % len(seq)])
    # ---- the columns, row after row, outside the clearing
    line = [PITCH // 2 + PITCH * k for k in range(-8, 8)]; cols = [(x, z) for x in line for z in line if math.hypot(x, z) > R + 9]
    mid = [(x, z) for x in (-77, -33, 33, 77) for z in (-77, -33, 33, 77) if math.hypot(x, z) < R - 9]   # twelve of them stand in the fight, 44 and 66 apart: something to break, room to move
    for x, z in cols + mid: column(g, x, z, 3)
    # ---- the lattice doors: here and there from column to column, and all along the walls
    has = set(cols)
    for x, z in cols:
        for along in (True, False):
            q = (x + PITCH, z) if along else (x, z + PITCH); m = (x + PITCH / 2, z) if along else (x, z + PITCH / 2)
            if q in has and math.hypot(*m) > R + 14 and rng.random() < .5: doors(g, *((x + 4, z) if along else (x, z + 4)), along, PITCH - 8)
    for s in (-1, 1):
        doors(g, -WALL + 1, s * (WALL - 13), True, 2 * WALL - 2, 26); doors(g, s * (WALL - 13), -WALL + 1, False, 2 * WALL - 2, 26)
    # ---- the ceiling: one great grid of pale paper, lit from behind
    fx, fz = np.floor(X).astype(int), np.floor(Z).astype(int); a, c = fx % 11, fz % 11
    beam = (a == 0) | (c == 0); lit = np.isin(a, (3, 8)) & np.isin(c, (3, 8))
    q = np.where(beam, I(DARK), np.where(lit, I('pearlescent_froglight[axis=y]'), I('smooth_quartz'))).astype(np.uint16)
    g.a[:, oy + TOP + 1, :][every] = I(DARK); g.a[:, oy + TOP, :][ins] = q[ins]
    big = (fx % 22 == 11) | (fz % 22 == 11)
    for d in (1, 2): t = g.a[:, oy + TOP - d, :]; e = ins & (big if d == 2 else beam) & (t == 0); t[e] = I('dark_oak_log[axis=x]')
    # ---- the light: a low even layer over the fight, a sparser one above it, a few between the columns (clear of the invisible wall)
    lamp = I('light[level=14]'); free = lambda x, y, z: g.a[x + EXT, y + oy, z + EXT] == 0
    def lights(step, y, ok):
        for i, x in enumerate(range(-WALL + 4, WALL - 3, step)):
            for z in range(-WALL + 4 + (i % 2) * step // 2, WALL - 3, step):
                q = math.hypot(x, z)
                if abs(q - R - .5) > 3 and ok(q) and free(x, y, z): g.a[x + EXT, y + oy, z + EXT] = lamp
    lights(6, 2, lambda q: q < 118)
    lights(7, 5, lambda q: q > 117); lights(9, 15, lambda q: q > 117)
    for i, y in enumerate(range(12, 100, 11)): lights(12, y, lambda q: q < 116)
    for y in range(27, TOP - 6, 15): lights(13, y, lambda q: q > 116)
    v = g.to_vox()
    meta = dict(universo='demonslayer', personagem='Kokushibo', lugar='Castelo Infinito', nome='Castelo Infinito',
                canon='O salão do Kokushibo no Castelo Infinito: piso de madeira em losangos, fileiras de pilares pretos com base dourada e portas de treliça.',
                R=R, raioFixo=True, altura=100, ceu=['#6f74a3', '#a9acd0'], neblina=[120, 420], skyLight=0, clara=True, luz=[1, .97, .95], luzAlvo=(0, 14),
                fundo=True, aberto=True, queda=-48, camLado=[84, 44, 92], camCima=[.5, 122, 74], jogador=[0, 1, 28], desafiante=[0, 1, -28],
                flutua=[(-300, -300, -300, 300, 300, 300)])
    return v, meta
