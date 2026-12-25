"""Big sculpted arenas: a dense numpy block grid, noise and signed distance shapes evaluated on whole boxes at once.
lib.Sculpt walks block by block, which is too slow for statues 90 blocks tall and caves 240 wide. to_vox() gives the
same Vox the rest of the pipeline (build.py, mesher.py, modexport.py) works on."""
import math
import numpy as np
from lib import Vox

# ---- noise ----------------------------------------------------------------------------------------------------------
def _axis(c, scale, n=64):
    q = np.asarray(c, float) / scale; i = np.floor(q).astype(int); f = q - i
    return i % n, (i + 1) % n, (f * f * (3 - 2 * f)).astype(np.float32)

def fbm(xs, ys, zs, scale, octaves=3, seed=0):
    """Value noise in -1..1 on the box spanned by three coordinate axes (separable, so whole caves take a second)."""
    out = 0; amp = 1.0; tot = 0.0
    for o in range(octaves):
        a = np.random.default_rng(seed * 131 + o).random((64, 64, 64), np.float32) * 2 - 1
        for ax, c in enumerate((xs, ys, zs)):
            i, j, f = _axis(c, scale / 2 ** o)
            sh = [1, 1, 1]; sh[ax] = -1; f = f.reshape(sh)
            a = np.take(a, i, ax) * (1 - f) + np.take(a, j, ax) * f
        out = out + a * amp; tot += amp; amp *= .5
    return out / tot

# ---- signed distances (P = (x, y, z) arrays) --------------------------------------------------------------------------
def ell(P, c, r):
    q = [(P[i] - c[i]) / r[i] for i in range(3)]
    return (np.sqrt(q[0] ** 2 + q[1] ** 2 + q[2] ** 2) - 1) * min(r)

def cap(P, a, b, ra, rb=None):
    rb = ra if rb is None else rb
    ba = [b[i] - a[i] for i in range(3)]; L = max(1e-9, sum(t * t for t in ba))
    h = np.clip(sum((P[i] - a[i]) * ba[i] for i in range(3)) / L, 0, 1)
    return np.sqrt(sum((P[i] - a[i] - ba[i] * h) ** 2 for i in range(3))) - (ra + (rb - ra) * h)

def box(P, c, h, r=0.0):
    q = [np.abs(P[i] - c[i]) - h[i] + r for i in range(3)]
    o = np.sqrt(sum(np.maximum(t, 0) ** 2 for t in q))
    return o + np.minimum(np.maximum(np.maximum(q[0], q[1]), q[2]), 0) - r

def smin(a, b, k):
    h = np.maximum(k - np.abs(a - b), 0) / k
    return np.minimum(a, b) - h * h * k * .25

def blur(m, r):
    """Share of filled cells in the cube of radius r around every cell."""
    m = m.astype(np.float32)
    for ax in range(3):
        c = np.cumsum(np.pad(m, [(r + 1, r) if i == ax else (0, 0) for i in range(3)], mode='edge'), ax)
        n = m.shape[ax]
        m = (np.take(c, np.arange(2 * r + 1, 2 * r + 1 + n), ax) - np.take(c, np.arange(0, n), ax)) / (2 * r + 1)
    return m

def bent(pts, n=14):
    """Points of a smooth curve through the control points (Bezier)."""
    pts = [np.array(p, float) for p in pts]; out = []
    for t in np.linspace(0, 1, n):
        q = pts
        while len(q) > 1:
            q = [a * (1 - t) + b * t for a, b in zip(q, q[1:])]
        out.append(q[0])
    return out

# ---- the grid ---------------------------------------------------------------------------------------------------------
class Grid:
    def __init__(self, lo, hi, seed=1):
        self.lo = np.array(lo); self.hi = np.array(hi); self.seed = seed
        self.a = np.zeros(tuple(self.hi - self.lo + 1), np.uint16)
        self.pal = [None]; self.ix = {}
        self.rng = np.random.default_rng(seed)

    def id(self, b):
        if b is None:
            return 0
        if b not in self.ix:
            self.ix[b] = len(self.pal); self.pal.append(b)
        return self.ix[b]

    def region(self, lo, hi):
        lo = np.maximum(np.floor(lo).astype(int), self.lo); hi = np.minimum(np.ceil(hi).astype(int), self.hi)
        if (hi < lo).any():
            return None
        ax = [np.arange(lo[i], hi[i] + 1) + .5 for i in range(3)]
        return tuple(slice(lo[i] - self.lo[i], hi[i] - self.lo[i] + 1) for i in range(3)), ax

    def pick(self, mat, ax, shape):
        """Block ids of a material: one block, or [(block, weight)...] laid out in organic patches."""
        if mat is None or isinstance(mat, str):
            return self.id(mat)
        tot = sum(w for _, w in mat); acc = 0; cut = []; ids = []
        for b, w in mat:
            acc += w / tot; cut.append(acc); ids.append(self.id(b))
        n = fbm(ax[0], ax[1], ax[2], 5, 2, self.seed + 7)
        n = np.clip(n * .95 + .5 + (self.rng.random(n.shape, np.float32) - .5) * .3, 0, .999)
        return np.array(ids, np.uint16)[np.searchsorted(np.array(cut[:-1]), n)]

    def fill(self, lo, hi, fn, mat, where=None):
        """Paints mat where fn(x, y, z) is true. where: 'air' only empty cells, 'solid' only over blocks."""
        r = self.region(lo, hi)
        if r is None:
            return
        sl, ax = r; X, Y, Z = np.ix_(*ax)
        sub = self.a[sl]
        m = np.broadcast_to(fn(X, Y, Z), sub.shape)
        if where == 'air':
            m = m & (sub == 0)
        elif where == 'solid':
            m = m & (sub != 0)
        if callable(mat):
            v = mat(X, Y, Z, ax)
        else:
            v = self.pick(mat, ax, sub.shape)
        sub[m] = np.broadcast_to(v, sub.shape)[m]

    def box(self, x0, y0, z0, x1, y1, z1, mat, where=None):
        self.fill((x0, y0, z0), (x1, y1, z1), lambda X, Y, Z: np.True_, mat, where)

    def set(self, x, y, z, b):
        p = np.array((int(x), int(y), int(z))) - self.lo
        if (p >= 0).all() and (p < self.a.shape).all():
            self.a[tuple(p)] = self.id(b)

    def get(self, x, y, z):
        p = np.array((int(x), int(y), int(z))) - self.lo
        return self.pal[self.a[tuple(p)]] if (p >= 0).all() and (p < self.a.shape).all() else None

    def top(self, x, z, y0, y1=-99):
        """Highest block of a column at or below y0."""
        for y in range(int(y0), int(y1) - 1, -1):
            if self.get(x, y, z):
                return y
        return None

    def figure(self, at, yaw, s, parts, half, height, below=0, where=None, noise=0.0, shade=2):
        """A figure made of parts [(sdf(P) in its own units, material or None to carve, smooth)], P = (side, up, front).
        yaw 0 looks along +z. half = half width of its box, in its units."""
        cx, cy, cz = at; h = half * s * 1.0
        r = self.region((cx - h, cy - below * s, cz - h), (cx + h, cy + height * s, cz + h))
        if r is None:
            return
        sl, ax = r; X, Y, Z = np.meshgrid(*[q.astype(np.float32) for q in ax], indexing='ij')
        c, sn = math.cos(yaw), math.sin(yaw); dx, dz = X - cx, Z - cz
        P = ((dx * c - dz * sn) / s, (Y - cy) / s, (dx * sn + dz * c) / s)
        d = np.full(X.shape, 1e6, np.float32); mat = np.full(X.shape, -1, np.int16); mats = []
        for fn, m, k in parts:
            q = fn(P)
            if m is None:
                d = np.maximum(d, -q); continue
            if m == 'paint' or isinstance(m, tuple):              # recolours what is already there
                mats.append(m[1]); mat[(q <= 0) & (d <= 0)] = len(mats) - 1; continue
            mats.append(m)
            n = smin(d, q, k) if k else np.minimum(d, q)
            mat[(q <= 0) | (n <= 0) & (d > 0)] = len(mats) - 1
            d = n
        if noise:
            d = d + fbm(*ax, 4, 2, 91) * noise / s
        sub = self.a[sl]; on = d <= 0
        if where == 'air':
            on &= sub == 0
        occ = None
        for i, m in enumerate(mats):
            q = on & (mat == i)
            if not q.any():
                continue
            if isinstance(m, dict):                                 # carved stone: light on the ridges, dark in the folds
                if occ is None:
                    occ = blur(on, max(1, int(round(shade)))) + fbm(*ax, 7, 2, 17) * .05
                t = m['tons']; cut = np.linspace(.60, .40, len(t) - 1)
                k = sum((occ < c).astype(np.int8) for c in cut)
                sub[q] = np.array([self.id(b) for b in t], np.uint16)[k][q]
            else:
                sub[q] = np.broadcast_to(self.pick(m, ax, sub.shape), sub.shape)[q]

    def to_vox(self):
        v = Vox(); names = [None if b is None else (b if ':' in b else 'minecraft:' + b) for b in self.pal]
        I = np.nonzero(self.a); vals = self.a[I].tolist(); o = self.lo.tolist()
        v.b = {(x + o[0], y + o[1], z + o[2]): names[i] for x, y, z, i in zip(I[0].tolist(), I[1].tolist(), I[2].tolist(), vals)}
        return v
