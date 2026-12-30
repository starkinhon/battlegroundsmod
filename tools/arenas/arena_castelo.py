"""The Infinity Castle, second version (Stark 2026-12-29: the first one needed no explanation of why it was bad). The old
hall was a 88 wide square inside a circle of radius 80: 60% of the fight was a 95 block drop, with six columns in the
middle. Now the whole circle is one flat tatami floor, the top of a solid tower of rooms, and the castle is what one sees
round it: a canyon of lit rooms, some upside down and some on their side, that goes on up and down."""
import math
import numpy as np
from grid import Grid, fbm
from arena_onigashima import torre

R, HALF, CUT, WALL, DEEP = 80, 88, 122, 121, 42       # HALF/CUT: the octagon of the floor; WALL: where the rooms start
BOT, TOP, EXT = -84, 112, 139
D0 = 12                                               # facade depth index of the wall plane (0..D0 stands out into the hall)
LAMP, PAPER = 'ochre_froglight[axis=y]', 'smooth_sandstone'
DARK, BEAM = 'dark_oak_planks', 'stripped_dark_oak_log[axis=y]'

def octa(X, Z):
    return np.maximum(np.maximum(np.abs(X), np.abs(Z)) - HALF, (np.abs(X) + np.abs(Z) - CUT) * .7071)

def tatami(g, X, Z):
    """Ids of a floor of 16 x 8 mats with a dark border, laid in pairs that turn: light, and no two spots alike."""
    I = g.id; x, z = np.floor(X).astype(int), np.floor(Z).astype(int)
    cx, cz = np.floor_divide(x + 8, 16), np.floor_divide(z + 8, 16); turn = (cx + cz) % 2 == 0
    u, w = (np.where(turn, x, z) + 8) % 16, (np.where(turn, z, x) + 8) % 16
    tone = np.sin(cx * 12.9 + cz * 78.2 + (w // 8) * 37.7) * 43758.5; tone = tone - np.floor(tone)
    f = np.where(tone < .55, I('bamboo_mosaic'), np.where(turn, I('stripped_bamboo_block[axis=x]'), I('stripped_bamboo_block[axis=z]')))
    return np.where((w % 8 == 0) | (u == 0), I('spruce_planks'), f)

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

def tower(g, at, tiers, turn, over=5, rise=5):
    """A castle tower whose foot is glued to the ceiling (turn 'down') or to a wall ('x+', 'x-': pointing that way)."""
    q = Grid((-60, -2, -60), (60, 90, 60), 3); torre(q, 0, 0, 0, tiers, over, rise)
    I = np.argwhere(q.a > 0); sw = {'dark_prismarine': 'deepslate_tiles', 'cyan_terracotta': 'polished_blackstone', 'white_concrete': 'smooth_quartz'}
    for (i, j, k), n in zip(I.tolist(), q.a[tuple(I.T)].tolist()):
        b = q.pal[n]; x, y, z = i - 60, j - 2, k - 60
        if 'slab' in b:
            if turn != 'down': continue
            b = 'deepslate_tile_slab[type=top]'
        b = sw.get(b, b)
        if turn == 'down': g.set(at[0] + x, at[1] - y, at[2] + z, b)
        else: s = 1 if turn == 'x+' else -1; g.set(at[0] + s * y, at[1] + x, at[2] + z, b)

def castelo():
    g = Grid((-EXT, BOT, -EXT), (EXT, TOP + 2, EXT), 4402); I = g.id
    xs = zs = np.arange(-EXT, EXT + 1) + .5; X, Z = np.meshgrid(xs, zs, indexing='ij'); O = octa(X, Z); r = np.hypot(X, Z)
    # ---- the canyon of rooms; the north wall keeps a place for the round window
    keep = (-36, 8, 36, 88)
    for side in range(4):
        f = Face(g, 910 + side * 7); f.build(keep if side == 0 else None); f.put(side)
    # ---- the round window behind the challenger: a paper moon in its lattice
    cy = 48; W = -WALL - 1
    g.box(-37, 8, W - 2, 37, 88, W + 1, 'white_terracotta')
    def moon(X_, Y, Z_, ax):
        x, y = np.floor(X_), np.floor(Y) - cy; q = np.hypot(x, y); inner = np.hypot(x - 10, y - 9)
        lat = (np.abs(x) % 8 == 0) | (np.abs(y) % 8 == 0); cres = (q < 26) & (inner > 21)
        lamp = ((np.abs(x) % 8 == 4) & (np.abs(y) % 8 == 4))
        v = np.where(cres, np.where(((x % 4 == 0) & (y % 4 == 0)), I(LAMP), I('smooth_sandstone')), np.where(lat, I(DARK), np.where(lamp, I(LAMP), np.where((x * 7 + y * 13) % 29 == 0, I('pearlescent_froglight[axis=y]'), I('purple_terracotta')))))
        v = np.where(q >= 29, I('gold_block'), v)
        return np.where((q >= 31), I('polished_blackstone'), v).astype(np.uint16) + 0 * Z_.astype(np.uint16)
    g.fill((-34, cy - 34, W), (34, cy + 34, W + 3), lambda x, y, z: (np.hypot(np.floor(x), np.floor(y) - cy) < 33) & ((z < W + 1.9 + 0) | (np.hypot(np.floor(x), np.floor(y) - cy) >= 29)), moon)
    for x in (-33, -27, 27, 33):
        for y in (16, 80): g.box(x - 1, y - 1, W + 2, x + 1, y + 1, W + 3, 'dark_oak_planks'); g.box(x, y, W + 4, x, y, W + 4, 'shroomlight')
    for x in range(-36, 37, 6):                                       # plaster and posts round it
        for y in range(8, 89):
            if math.hypot(x, y - cy) > 33: g.box(x, y, W + 2, x, y, W + 2, 'dark_oak_log[axis=y]')
    for y in (8, 88): g.box(-37, y, W + 1, 37, y, W + 3, 'dark_oak_log[axis=x]')
    # ---- the stage under it, with golden screens
    g.box(-26, 4, -121, 26, 5, -104, DARK); g.box(-25, 6, -121, 25, 6, -105, 'bamboo_mosaic'); g.box(-26, 6, -104, 26, 6, -104, 'stripped_mangrove_log[axis=x]')
    for x in range(-24, 25, 8):
        for y in range(-20, 4): g.set(x, y, -105, 'dark_oak_log[axis=y]')
        g.box(x, y, -120, x, 3, -105, 'dark_oak_log[axis=z]')
    for x in range(-22, 23):
        if abs(x) > 6: g.box(x, 7, -116 - x % 2, x, 12, -116 - x % 2, 'red_terracotta' if x % 5 == 0 else 'gold_block')
    for x in range(-26, 27, 4):
        if abs(x) > 5: g.box(x, 7, -104, x, 8, -104, 'mangrove_planks'); g.set(x, 9, -104, 'shroomlight')
    # ---- the hall: a solid tower of storeys, its top one flat floor
    fl = g.a[:, 0 - BOT, :]; inn = O <= 0; T = tatami(g, X, Z)
    band = (np.abs(r - 40) < .8) | (np.abs(r - 78.6) < 1.5)
    F = np.where(band, np.where(r > 60, I('red_terracotta'), I('stripped_dark_oak_wood[axis=y]')), T)
    F = np.where(O > -3, I('stripped_dark_oak_wood[axis=y]'), F)
    lay = [('stripped_spruce_wood[axis=y]', 3), ('dark_oak_planks', 1), ('packed_mud', 4), ('stripped_oak_wood[axis=y]', 1), ('white_terracotta', 3), ('dark_oak_planks', 1)]
    seq = [b for b, n in lay for _ in range(n)]
    for k in range(1, DEEP + 1):
        b = I('bedrock') if k == DEEP else I(seq[(k - 1) % len(seq)])
        L = np.full(X.shape, b, np.uint16)
        if k < DEEP and seq[(k - 1) % len(seq)] in ('white_terracotta', 'packed_mud'):    # posts inside the storeys
            L[(np.floor(X) % 9 == 0) & (np.floor(Z) % 9 == 0)] = I('dark_oak_log[axis=y]')
        g.a[:, -k - BOT, :] = np.where(inn, L, g.a[:, -k - BOT, :])
    fl[inn] = F[inn]
    # its outside, all the way down: windows storey by storey under tiled eaves
    A = np.where(np.abs(np.abs(X) - np.abs(Z)) < CUT - 2 * (CUT - HALF) + 2, (X - Z) if True else 0, np.where(np.abs(X) > np.abs(Z), Z, X))
    corner = (np.abs(X) + np.abs(Z) - CUT) * .7071 >= np.maximum(np.abs(X), np.abs(Z)) - HALF
    U = np.floor(np.where(corner, np.where(X * Z > 0, X - Z, X + Z) / 2, np.where(np.abs(X) > np.abs(Z), Z, X))).astype(int)
    for y in range(BOT, 0):
        s = -y % 13; g_ = g.a[:, y - BOT, :]; shell = (O > -1.2) & (O <= 0) if y < -DEEP else (O > -1.01) & (O <= 0)
        k = U % 6
        if s in (3, 4): b = np.full(X.shape, I(DARK), np.uint16)
        elif s in (5, 9, 12) or s < 3: b = np.where(k == 0, I('dark_oak_log[axis=y]'), I(DARK))
        else: b = np.where(k == 0, I('dark_oak_log[axis=y]'), np.where((s == 7) & (k == 3), I(LAMP), np.where(k == 3, I(DARK) if s != 7 else I(LAMP), I(PAPER))))
        if y != -DEEP: g_[shell] = np.broadcast_to(b, X.shape)[shell]
        out = {1: 1.5, 2: 3.0, 3: 4.6}.get(s)
        if out and y > BOT + 4 and y < -2:
            e = (O > 0) & (O <= out) & (g_ == 0); g_[e] = np.where(U % 3 == 0, I('cyan_terracotta'), I('deepslate_tiles'))[e]
            if s == 3: e = (O > 3.6) & (O <= 4.6); g_[e] = I('polished_blackstone')
        if y < -DEEP: pass
    rail = (O > -1.2) & (O <= 0); gate = ((np.abs(X) < 6) | (np.abs(Z) < 6))
    y1 = g.a[:, 1 - BOT, :]; y1[rail & ~gate] = np.where(U % 6 == 0, I('mangrove_planks'), I('mangrove_fence'))[rail & ~gate]
    post = rail & ~gate & (U % 12 == 0); g.a[:, 2 - BOT, :][post] = I('mangrove_planks'); g.a[:, 3 - BOT, :][post] = I('shroomlight'); g.a[:, 4 - BOT, :][post] = I('polished_blackstone_slab[type=bottom]')
    # ---- four bridges from the hall to the walls
    for ax in range(4):
        for t in range(HALF, WALL + 1):
            y = int(round((t - HALF) / 16 * 6 * min(1, 1))) if ax == 0 else int(round(5 * math.sin((t - HALF) / (WALL - HALF) * math.pi)))
            y = min(y, 6) if ax == 0 else y
            if ax == 0 and t > 104: continue
            for w in range(-6, 7):
                p = {0: (w, -t - 1), 1: (w, t), 2: (-t - 1, w), 3: (t, w)}[ax]; e = abs(w) == 6
                g.set(p[0], y, p[1], 'stripped_mangrove_wood[axis=y]' if e else 'spruce_planks'); g.set(p[0], y - 1, p[1], DARK)
                if abs(w) in (3, 5): g.set(p[0], y - 2, p[1], DARK)
                if e:
                    g.set(p[0], y + 1, p[1], 'mangrove_fence' if t % 6 else 'mangrove_planks')
                    if t % 12 == 6: g.set(p[0], y + 2, p[1], 'mangrove_planks'); g.set(p[0], y + 3, p[1], 'shroomlight')
    # ---- the pillars that run out of sight
    for x, z in [(sx * a, sz * b) for sx in (-1, 1) for sz in (-1, 1) for a, b in ((103, 103), (105, 46), (46, 105))]:
        if z == -105: x = int(math.copysign(58, x))
        def ids(X_, Y, Z_, ax_):
            an = np.arctan2(Z_ - z - .5, X_ - x - .5); y = np.floor(Y)
            v = np.where(np.floor(an / math.pi * 6) % 2 == 0, I('stripped_mangrove_log[axis=y]'), I('mangrove_planks'))
            return np.where((y % 32 == 5) & (np.floor(an / math.pi * 4 + .5) % 2 == 0), I('shroomlight'), np.where(y % 32 < 2, I('gold_block'), np.where((y % 32 == 2) | (y % 32 == 31), I('polished_blackstone'), v)))
        g.fill((x - 5, BOT, z - 5), (x + 5, TOP, z + 5), lambda X_, Y, Z_: np.hypot(X_ - x - .5, Z_ - z - .5) < 3.6 + .8 * (np.floor(Y) % 32 < 3), ids)
    # ---- covered corridors across the canyon, over and under the hall
    for ax, at, y in (('x', 100, 34), ('x', 110, 74), ('x', -108, -34), ('x', -100, 96), ('z', -102, 58), ('z', 100, 46), ('z', 108, 88), ('z', -104, -26), ('x', 101, -30), ('z', 102, -58)):
        def b(t, dy, w, s): g.set(*((t, y + dy, at + w) if ax == 'x' else (at + w, y + dy, t)), s.replace('axis=U', 'axis=' + ax))
        for t in range(-WALL, WALL + 1):
            for w in range(-4, 5):
                b(t, 0, w, 'dark_oak_log[axis=U]' if abs(w) == 4 else DARK); b(t, 9, w, DARK); b(t, -1, w, DARK) if abs(w) < 4 and t % 6 < 2 else None
                b(t, 10, w, 'cyan_terracotta' if t % 3 == 0 else 'deepslate_tiles')
                if abs(w) < 3: b(t, 11, w, 'cyan_terracotta' if t % 3 == 0 else 'deepslate_tiles')
                if w == 0: b(t, 12, w, 'polished_blackstone')
            for w in (-5, 5): b(t, 9, w, 'polished_blackstone' if t % 9 else 'gold_block')
            for w in (-4, 4):
                for dy in range(1, 9):
                    k = t % 6
                    b(t, dy, w, 'dark_oak_log[axis=y]' if k == 0 else DARK if dy in (1, 2, 8) or k == 3 and dy != 5 else LAMP if k == 3 else PAPER)
    # ---- the castle hangs upside down from the ceiling, and grows sideways out of two walls
    tower(g, (0, TOP - 3, 0), [(17, 14, 8), (11, 9, 6)], 'down', 5, 4)
    for sx, sz in ((-1, -1), (1, 1), (-1, 1), (1, -1)):
        tower(g, (sx * 62, TOP - 3, sz * 62), [(10, 10, 9), (7, 7, 7), (5, 5, 6)] if sx * sz > 0 else [(8, 8, 7), (5, 5, 6)], 'down', 4, 4)
    tower(g, (-WALL, 26, -66), [(10, 11, 8), (7, 7, 6)], 'x+', 4, 3); tower(g, (WALL, 62, 24), [(11, 11, 8), (7, 7, 6)], 'x-', 4, 3); tower(g, (WALL, -40, -44), [(12, 10, 8), (8, 7, 6)], 'x-', 4, 3); tower(g, (-WALL, 74, 58), [(10, 10, 8), (7, 6, 6)], 'x+', 4, 3)
    # ---- ceiling and bottom: the same courts, one of them the wrong way up
    fx, fz = np.floor(X).astype(int), np.floor(Z).astype(int); a, c = fx % 16, fz % 16
    beam = (a < 2) | (c < 2); lat = (a % 5 == 4) | (c % 5 == 4); lamp = (a % 5 == 1) & (c % 5 == 1) & ~beam
    ins = np.maximum(np.abs(X), np.abs(Z)) < WALL + 1; q = np.where(beam | lat, I(DARK), np.where(lamp, I(LAMP), I(PAPER))).astype(np.uint16)
    for y, l in ((TOP + 1, np.full(X.shape, I(DARK), np.uint16)), (TOP, q)): g.a[:, y - BOT, :][ins] = l[ins]
    for y in (TOP - 1, TOP - 2): t = g.a[:, y - BOT, :]; e = ins & beam & (t == 0); t[e] = I('dark_oak_log[axis=x]')
    t = g.a[:, 0, :]; e = ins & (t == 0) | ins & (O > 0); t[e] = np.where(lamp & ((fx // 16 + fz // 16) % 3 == 0), I(LAMP), T)[e]
    v = g.to_vox()
    meta = dict(universo='demonslayer', personagem='Kokushibo', lugar='Castelo Infinito', nome='Castelo Infinito',
                canon='A fortaleza do Muzan: um salão de tatame no meio de um cânion sem fim de salas acesas, algumas de lado e outras de cabeça para baixo.',
                R=R, raioFixo=True, altura=70, ceu=['#1c0d08', '#3a1c0f'], neblina=[150, 420], skyLight=0, clara=True, luzAlvo=(10, 15), luzFora=8,
                fundo=True, aberto=True, queda=-48, luz=[1, .88, .70], camLado=[78, 38, 80], jogador=[0, 1, 26], desafiante=[0, 1, -26],
                flutua=[(-300, -300, -300, 300, 300, 300)])     # the castle's rooms hang in the void: that is the place
    return v, meta
