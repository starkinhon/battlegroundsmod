"""Noise and bones of the Souls world's preview pieces. Everything that shapes the ground of a biome comes from hashes of the block's
own position (integers, 32 bits, no state), so the game's generator can give block for block the same land."""
import os, sys
import numpy as np
AQUI = os.path.dirname(os.path.abspath(__file__))
for p in ('../arenas', '../structures'): sys.path.insert(0, os.path.join(AQUI, p))
from grid import Grid
S = "soulsbattlegrounds:"

def h32(x, z, s):
    """0..1 from two whole numbers and a seed."""
    a = (np.asarray(x, np.int64) * 374761393 + np.asarray(z, np.int64) * 668265263 + s * 1274126177) & 0xffffffff
    a = ((a ^ (a >> 13)) * 1274126177) & 0xffffffff; return ((a ^ (a >> 16)) & 0xffffff) / 16777216.0

def val(x, z, s):
    """Smooth value noise, -1..1, one cell per unit."""
    i, k = np.floor(x), np.floor(z); u, w = x - i, z - k; u, w = u * u * u * (u * (u * 6 - 15) + 10), w * w * w * (w * (w * 6 - 15) + 10); i, k = i.astype(np.int64), k.astype(np.int64)
    a, b, c, d = h32(i, k, s), h32(i + 1, k, s), h32(i, k + 1, s), h32(i + 1, k + 1, s)
    return ((a + (b - a) * u) * (1 - w) + (c + (d - c) * u) * w) * 2 - 1

def onda(x, z, tam, oit, s):
    """Octaves of val: tam = blocks of the widest wave."""
    t = 0.; a = 1.; n = 0.; f = 1. / tam
    for o in range(oit): t = t + a * val(x * f + o * 17.3, z * f - o * 9.7, s + o * 101); n += a; a *= .5; f *= 2.03
    return t / n

def suave(a, b, x): t = np.clip((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t)

class Terra:
    """A square of land: h(x, z), one top block per column, the beds below, water up to y = 0 (the sea's surface is block -1)."""
    def __init__(self, raio, alto, fundo=24, seed=1):
        self.R = raio; self.g = Grid((-raio, -fundo, -raio), (raio, alto, raio), seed); self.xs = np.arange(-raio, raio + 1); self.X, self.Z = np.meshgrid(self.xs, self.xs, indexing='ij'); self.r = np.hypot(self.X, self.Z)
    def ids(self, base, *pares):
        out = np.full(self.X.shape, self.g.id(base), np.uint16)
        for m, b in pares: out = np.where(m, b if isinstance(b, np.ndarray) else self.g.id(b), out)
        return out
    def poe(self, h, topo, meio, casca=9, agua='water[level=0]', nivel=-1):
        """meio: ids per column (or list of [block, thickness] beds). Only a crust is written: what nobody sees stays empty."""
        g = self.g; self.h = h = h.astype(int); q = np.pad(h, 1, mode='edge'); low = np.minimum.reduce([q[:-2, 1:-1], q[2:, 1:-1], q[1:-1, :-2], q[1:-1, 2:], h]) - 2
        y = np.arange(g.lo[1], int(max(h.max(), nivel)) + 1)[None, :, None]; H = h[:, None, :]; L = np.minimum(low, h - 2)[:, None, :]
        if isinstance(meio, list):
            col = np.array([g.id(b) for b, n in meio for _ in range(n)]); v = col[np.clip(H - y - 1, 0, len(col) - 1)]
        else: v = np.broadcast_to(meio[:, None, :], np.broadcast_shapes(H.shape, y.shape))
        a = np.where((y <= H) & (y >= L), np.where(y == H, topo[:, None, :], v), 0)
        a = np.where((y < L) & (y >= L - 12), g.id('miolo'), a)                                 # what lies under the crust: rock nobody sees (previa.py)
        a = np.where((y > H) & (y <= nivel), g.id(agua), a); g.a[:, :y.size, :] = a.astype(np.uint16)
    def em(self, x, z): return int(self.h[int(np.clip(x + self.R, 0, 2 * self.R)), int(np.clip(z + self.R, 0, 2 * self.R))])
    at = em
    def planta(self, mask, chance, bloco, s=5):
        i, k = np.nonzero(mask & (h32(self.X, self.Z, s) < chance)); y = self.h[i, k] + 1 - self.g.lo[1]; ok = (y < self.g.a.shape[1]) & (y > 0); i, k, y = i[ok], k[ok], y[ok]; ok = self.g.a[i, y, k] == 0
        self.g.a[i[ok], y[ok], k[ok]] = self.g.id(bloco)

def junta(v, w, x, y, z):
    """Puts the building w (a Vox) into v at x, y, z; its air clears what is there."""
    for (a, b, c), s in w.b.items():
        k = (a + x, b + y, c + z)
        if s == 'minecraft:air': v.b.pop(k, None)
        else: v.b[k] = s
