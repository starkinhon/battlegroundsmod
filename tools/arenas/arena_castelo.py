"""Kokushibo's room in the Infinity Castle (Stark 2026-12-29: "recriar a arena do kokushibo no castelo infinito, so q bem
grande", and no moon symbol). A huge dark hall: grey stone floor, a forest of columns that runs out of sight, small golden
lamps on them, low lattice lamps glowing orange between them, cold light from the ceiling, and the lit rooms of the castle on
the walls far behind. The fight stands in a clearing of that forest: one flat solid floor of radius 110 with nothing on it
(the first arena was a 88 wide square inside a circle of 80: more than half of the fight was a 95 block drop)."""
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

def slabs(g, X, Z, xs, zs):
    """The paving: big grey slabs, each of one stone, a worn joint between them, a lighter way through the middle."""
    I = g.id; x, z = np.floor(X).astype(int), np.floor(Z).astype(int)
    cz = np.floor_divide(z + 5, 10); off = (cz % 2) * 7; cx = np.floor_divide(x + 7 + off, 14)
    tone = np.sin(cx * 12.9898 + cz * 78.233) * 43758.5453; tone = tone - np.floor(tone)
    f = np.where(tone < .40, I('polished_andesite'), np.where(tone < .68, I('smooth_stone'), np.where(tone < .86, I('stone'), I('andesite'))))
    f = np.where(((x + 7 + off) % 14 == 0) | ((z + 5) % 10 == 0), I('stone_bricks'), f)
    way = np.abs(x) <= 6
    f = np.where(way, np.where((z % 8 == 0) | (np.abs(x) == 6), I('polished_deepslate'), I('smooth_stone')), f)
    return f

def column(g, x, z, r, rng):
    """One column up to the ceiling: thin ones 3 wide, thick ones round. Small golden lamps hang on it at odd heights."""
    if r == 1:
        wood = rng.random() < .3
        g.box(x - 1, 1, z - 1, x + 1, TOP - 1, z + 1, 'dark_oak_log[axis=y]' if wood else 'basalt[axis=y]'); s = 'stripped_dark_oak_log[axis=y]' if wood else 'polished_basalt[axis=y]'
        g.box(x, 1, z - 1, x, TOP - 1, z + 1, s); g.box(x - 1, 1, z, x + 1, TOP - 1, z, s)
        g.box(x - 2, 1, z - 2, x + 2, 1, z + 2, 'polished_blackstone')
        for y in sorted(rng.choice(np.arange(12, TOP - 16), 2, False)):
            g.box(x - 1, y + 3, z - 1, x + 1, y + 3, z + 1, 'gold_block')
            for dx, dz in ((2, 0), (-2, 0), (0, 2), (0, -2)) if y % 3 else ((2, 0), (-2, 0)):
                g.box(x + dx, y + 1, z + dz, x + dx, y + 2, z + dz, 'shroomlight'); g.set(x + dx, y + 3, z + dz, 'gold_block')
        return
    def ids(X, Y, Z, ax):
        an = np.arctan2(Z - z - .5, X - x - .5); y = np.floor(Y)
        v = np.where(np.floor(an / math.pi * 8) % 2 == 0, g.id('basalt[axis=y]'), g.id('polished_basalt[axis=y]'))
        v = np.where((y % 40 == 13) & (np.floor(an / math.pi * 4 + .5) % 2 == 0), g.id('shroomlight'), v)
        return np.where((y % 40 == 12) | (y % 40 == 14), g.id('gold_block'), np.where(y < 4, g.id('polished_blackstone'), v))
    g.fill((x - r - 2, 1, z - r - 2), (x + r + 2, TOP - 1, z + r + 2), lambda X, Y, Z: np.hypot(X - x - .5, Z - z - .5) < r + .6 + .9 * ((np.floor(Y) < 4) | (np.abs(np.floor(Y) % 40 - 13) < 2)), ids)

def andon(g, x, z, along, n):
    """A long low lattice lamp standing on the floor: the orange glow at the feet of the columns."""
    def b(t, y, w, s): g.set(*((x + t, y, z + w) if along else (x + w, y, z + t)), s.replace('axis=U', 'axis=x' if along else 'axis=z'))
    for t in range(-n, n + 1):
        for w in (-1, 0, 1):
            b(t, 1, w, 'polished_blackstone'); b(t, 8, w, 'dark_oak_log[axis=U]')
            for y in range(2, 8):
                f = (t + n) % 4 == 0 or y in (2, 7) or abs(t) == n
                b(t, y, w, DARK if f else 'shroomlight' if (t + n) % 4 == 2 or y == 4 else 'orange_terracotta')

def stand(g, x, z, along):
    """A golden candle stand with three arms."""
    g.box(x - 1, 1, z - 1, x + 1, 1, z + 1, 'gold_block'); g.box(x, 2, z, x, 7, z, 'gold_block'); g.set(x, 4, z, 'polished_blackstone')
    for t in (-2, -1, 0, 1, 2): g.set(*((x + t, 7, z) if along else (x, 7, z + t)), 'gold_block')
    for t in (-2, 0, 2):
        p = (x + t, z) if along else (x, z + t); h = 9 if t == 0 else 8
        g.set(p[0], 8, p[1], 'gold_block'); g.set(p[0], h, p[1], 'gold_block'); g.set(p[0], h + 1, p[1], 'shroomlight')

def castelo():
    g = Grid((-EXT, -DEEP - 1, -EXT), (EXT, TOP + 2, EXT), 4402); I = g.id; rng = g.rng; oy = DEEP + 1
    xs = zs = np.arange(-EXT, EXT + 1) + .5; X, Z = np.meshgrid(xs, zs, indexing='ij'); r = np.hypot(X, Z)
    # ---- the castle on the four walls, far behind the columns
    for side in range(4):
        f = Face(g, 910 + side * 7); f.build((-30, 0, 30, 60) if side == 0 else None); f.put(side)
    ins = np.maximum(np.abs(X), np.abs(Z)) < WALL + 1; every = np.maximum(np.abs(X), np.abs(Z)) <= EXT
    # ---- the floor, and the solid ground under the fight
    F = slabs(g, X, Z, xs, zs); g.a[:, oy, :][ins] = F[ins]
    for k in (1, 2): g.a[:, oy - k, :][ins] = I('polished_deepslate')
    lay = [('stone', 3), ('dark_oak_planks', 1), ('andesite', 4), ('stripped_dark_oak_wood[axis=y]', 1), ('tuff', 4), ('dark_oak_planks', 1), ('deepslate', 4)]
    seq = [b for b, n in lay for _ in range(n)]
    for k in range(1, DEEP + 1): g.a[:, oy - k, :][r <= FLAT] = I('bedrock') if k == DEEP else I(seq[(k - 1) % len(seq)])
    # ---- the columns: sixteen thick ones round the clearing, the forest behind them
    thick = []
    for k in range(16):
        an = (k + .5) / 16 * 2 * math.pi; x, z = int(round(math.cos(an) * 122)), int(round(math.sin(an) * 122)); thick.append((x, z)); column(g, x, z, 4, rng)
    thin = []
    for i in range(-10, 11):
        for k in range(-10, 11):
            x = int(i * 17 + (k % 2) * 7 + rng.integers(-3, 4)); z = int(k * 17 + rng.integers(-3, 4)); q = math.hypot(x, z)
            if q < 126 or max(abs(x), abs(z)) > WALL - 14 or abs(x) < 15 and abs(z) > 100: continue
            if any(math.hypot(x - a, z - b) < 10 for a, b in thick): continue
            thin.append((x, z)); column(g, x, z, 1, rng)
    # ---- the lamps on the floor between them
    busy = lambda x, z, d: any(max(abs(x - a), abs(z - b)) < d for a, b in thick + thin)
    for ring, n, ln in ((131, 26, 6), (152, 32, 5)):
        for k in range(n):
            an = (k + .5) / n * 2 * math.pi; x, z = int(math.cos(an) * ring), int(math.sin(an) * ring); al = abs(math.sin(an)) > abs(math.cos(an))
            if abs(x) < 17 and abs(z) > 100 or max(abs(x), abs(z)) > WALL - 12: continue
            for t in range(9):                                        # slide it until it stands clear of the columns
                d = (t + 1) // 2 * (1 if t % 2 else -1); px, pz = (x + d, z) if al else (x, z + d)
                if all(abs(px - a) > (ln + 3 if al else 4) or abs(pz - b) > (4 if al else ln + 3) for a, b in thin) and all(max(abs(px - a), abs(pz - b)) > ln + 6 for a, b in thick): andon(g, px, pz, al, ln); break
    for k in range(16):
        an = k / 16 * 2 * math.pi; x, z = int(round(math.cos(an) * 119)), int(round(math.sin(an) * 119))
        if abs(x) > 12: stand(g, x, z, abs(math.sin(an)) > abs(math.cos(an)))
        else:
            for sx in (-13, 13): stand(g, sx, z, True)
    # ---- the head of the hall: a stage before great sliding doors
    N = -WALL
    g.box(-30, 0, N - 2, 30, 60, N + 1, DARK)
    for i in range(4):                                                # four leaves of paper in a tight lattice, lit from behind
        u0 = -28 + i * 14
        for x in range(u0, u0 + 15):
            for y in range(8, 50):
                fr = x in (u0, u0 + 14) or y in (8, 49, 20); u, w = x - u0, y - 20
                b = 'stripped_dark_oak_log[axis=y]' if fr else 'orange_terracotta' if y < 20 else DARK if u % 7 == 0 or w % 6 == 0 else LAMP if u % 7 in (3, 4) and w % 6 == 3 else PAPER
                g.set(x, y, N + 2, b)
    for y in (51, 59): g.box(-31, y, N + 2, 31, y + 1, N + 4, 'dark_oak_log[axis=x]')
    for x in range(-28, 29):                                          # openwork over the doors
        for y in range(53, 59): g.set(x, y, N + 2, DARK if x % 4 == 0 or y % 3 == 2 else 'shroomlight' if x % 4 == 2 and y % 3 == 0 else 'orange_terracotta')
    for sx in (-1, 1): g.fill((sx * 33 - 4, 1, N), (sx * 33 + 4, 66, N + 9), lambda X_, Y, Z_: np.hypot(X_ - sx * 33 - .5, Z_ - N - 4) < 3.6, 'stripped_mangrove_log[axis=y]')
    for k in range(4): g.box(-30 + k, 1 + k, N + 3, 30 - k, 1 + k, N + 26 - k * 2, DARK if k < 3 else 'spruce_planks')
    for x in range(-24, 25, 12):
        if x: g.box(x, 5, N + 18, x, 6, N + 18, 'gold_block'); g.set(x, 7, N + 18, 'shroomlight')
    # ---- the ceiling: dark coffers, and over the clearing a great lattice of cold paper, the light of the hall
    fx, fz = np.floor(X).astype(int), np.floor(Z).astype(int); a, c = (fx + 1) % 18, (fz + 1) % 18
    beam = (a < 3) | (c < 3); m = np.maximum(np.abs(X), np.abs(Z)); sky = m < 54
    lat = (a % 5 == 2) | (c % 5 == 2); cold = (a % 5 == 0) & (c % 5 == 0) & ~beam
    q = np.where(sky, np.where(beam | lat, I(DARK), np.where(cold, I('sea_lantern'), I('light_blue_terracotta'))), np.where(beam, I('dark_oak_log[axis=x]'), np.where(lat, I(DARK), I('spruce_planks')))).astype(np.uint16)
    g.a[:, oy + TOP + 1, :][every] = I(DARK); g.a[:, oy + TOP, :][ins] = q[ins]
    for d in (1, 2, 3): t = g.a[:, oy + TOP - d, :]; e = ins & beam & (t == 0); t[e] = I('dark_oak_log[axis=x]')
    # ---- the castle comes through that ceiling: rooms hanging upside down among the columns
    for x, z in ((-92, -132), (96, -128), (134, 88), (-134, 74), (128, -40), (-128, -48), (72, 138), (-66, 140)):
        w, d, h = int(rng.integers(8, 12)), int(rng.integers(7, 10)), int(rng.integers(9, 13)); y1 = TOP - 3; y0 = y1 - h - int(rng.integers(6, 26))
        g.box(x - 1, y0 + h, z - 1, x + 1, y1, z + 1, 'dark_oak_log[axis=y]')
        for X0 in range(x - w, x + w + 1):
            for Z0 in range(z - d, z + d + 1):
                ed = X0 in (x - w, x + w) or Z0 in (z - d, z + d); al = X0 - x if Z0 in (z - d, z + d) else Z0 - z
                g.set(X0, y0 + h, Z0, DARK); g.set(X0, y0, Z0, 'dark_oak_log[axis=x]')
                if ed:
                    for y in range(y0 + 1, y0 + h):
                        fr = al % 4 == 0 or (y - y0) % 4 == 0 or abs(X0 - x) == w and abs(Z0 - z) == d
                        g.set(X0, y, Z0, DARK if fr else LAMP if al % 4 == 2 and (y - y0) % 4 == 2 and (al // 4 + (y - y0) // 4) % 2 else PAPER)
        for k in range(1, 6):                                         # its roof points down
            g.box(x - w - 3 + k * 2, y0 - k, z - d - 3 + k * 2, x + w + 3 - k * 2, y0 - k, z + d + 3 - k * 2, 'deepslate_tiles' if k > 1 else 'polished_blackstone')
    # ---- the light: a low even layer over the fight, a sparser one above it, a few between the columns (clear of the invisible wall)
    lamp = I('light[level=14]'); free = lambda x, y, z: g.a[x + EXT, y + oy, z + EXT] == 0
    def lights(step, y, ok):
        for i, x in enumerate(range(-WALL + 4, WALL - 3, step)):
            for z in range(-WALL + 4 + (i % 2) * step // 2, WALL - 3, step):
                q = math.hypot(x, z)
                if abs(q - R - .5) > 3 and ok(q) and free(x, y, z): g.a[x + EXT, y + oy, z + EXT] = lamp
    lights(6, 2, lambda q: q < 118)
    for i, y in enumerate(range(12, 100, 11)): lights(12, y, lambda q: q < 116)
    for y in range(4, TOP - 6, 15): lights(13, y, lambda q: q > 116)
    for i, (x, z) in enumerate(thick):                                # the side of the thick columns that faces the fight
        an = (i + .5) / 16 * 2 * math.pi
        for y in range(6, TOP - 6, 11):
            for da in (-.055, 0, .055): x, z = int(math.cos(an + da) * 115), int(math.sin(an + da) * 115); g.a[x + EXT, y + oy, z + EXT] = lamp if free(x, y, z) else g.a[x + EXT, y + oy, z + EXT]
    v = g.to_vox()
    meta = dict(universo='demonslayer', personagem='Kokushibo', lugar='Castelo Infinito', nome='Castelo Infinito',
                canon='O salão do Kokushibo no Castelo Infinito: chão de pedra, uma floresta de pilares que some de vista e as salas acesas do castelo ao fundo.',
                R=R, raioFixo=True, altura=100, ceu=['#070b16', '#0c1424'], neblina=[170, 430], skyLight=0, clara=True, luz=[.74, .86, 1], luzAlvo=(0, 14),
                fundo=True, aberto=True, queda=-48, camLado=[84, 44, 92], camCima=[.5, 122, 74], jogador=[0, 1, 28], desafiante=[0, 1, -28],
                flutua=[(-300, -300, -300, 300, 300, 300)])
    return v, meta
