"""The cemetery of the last fight against Makima, after the manga (chapters 91 to 96; Stark 2026-12-30: every arena is the
real place of the story, very close to it, only larger, with things to break in the middle and room to move between them):
white crosses in straight rows on trampled grass, thousands more climbing the hills all round, a summer sky with big clouds.
The first arena was the roof of the Public Safety building: one layer of floor over hollow storeys."""
import math
import numpy as np
from grid import Grid, fbm

R, FLAT, DEEP, EXT = 110, 119, 42, 212
WHITE = [('smooth_quartz', 5), ('calcite', 2), ('white_concrete', 2)]

def cross(g, x, y, z, h, arm, w, dark=False):
    """A cross standing at (x, y, z), facing north and south: w blocks thick, h tall, arms of `arm` blocks each side."""
    a = y + h - max(2, round(h * .32)); b = 'smooth_quartz'
    g.box(x, y - 2, z, x + w - 1, y + h - 1, z + w - 1, b); g.box(x - arm, a, z, x + w - 1 + arm, a + w - 1, z + w - 1, b)

def cemiterio():
    g = Grid((-EXT, -DEEP - 1, -EXT), (EXT, 150, EXT), 9100); I = g.id; rng = g.rng; oy = DEEP + 1
    xs = zs = np.arange(-EXT, EXT + 1) + .5; X, Z = np.meshgrid(xs, zs, indexing='ij'); r = np.hypot(X, Z); a = np.arctan2(Z, X)
    N = lambda s, o, k: fbm(xs, np.array([0.]), zs, s, o, k)[:, 0, :]
    n1, n2, n3 = N(70, 3, 1), N(16, 3, 2), N(6, 2, 3)
    # ---- the ground: flat where the fight is, then hills rising to the horizon, the highest one behind Makima
    t = np.clip((r - FLAT) / 66, 0, 1); t = t * t * (3 - 2 * t)
    peak = 25 + 15 * np.exp(-((np.abs(np.angle(np.exp(1j * (a + math.pi * .36))))) / .8) ** 2) + n1 * 15
    h = np.floor(t * peak - np.clip(r - 190, 0, None) * 1.1).astype(int)
    land = r < 200
    fl = np.arange(g.lo[1], 60)[None, :, None]; H = h[:, None, :]; rr = r[:, None, :]
    lay = np.array([I(b) for b in ['dirt'] * 4 + ['coarse_dirt'] * 3 + ['packed_mud'] * 3 + ['dirt'] * 4 + ['stone'] * 7 + ['andesite'] * 6 + ['tuff'] * 6 + ['deepslate'] * 9])
    m = (fl <= H) & (fl >= np.where(rr <= FLAT + 3, -DEEP, H - 5)) & land[:, None, :]
    dep = np.clip(H - fl, 0, len(lay) - 1); ids = lay[np.maximum(dep - 1, 0)]
    worn = n2 + n3 * .5
    top = np.where(worn > .56, I('coarse_dirt'), np.where(worn > .48, I('rooted_dirt'), np.where(worn < -.52, I('moss_block'), I('grass_block'))))
    hill = np.where(n3 + n2 * .6 > .34, I('green_terracotta'), np.where(n3 - n2 * .4 > .42, I('moss_block'), I('lime_terracotta')))   # on a slope the brown sides of the grass would show
    top = np.where((h > 0) & (worn < .5), hill, top)
    ids = np.where(fl == H, top[:, None, :], ids); ids = np.where((fl == -DEEP) & (rr <= FLAT + 3), I('bedrock'), ids)
    g.a[:, :fl.size, :] = np.where(m, ids, 0).astype(np.uint16)
    at = lambda x, z: int(h[x + EXT, z + EXT])
    # ---- tufts of grass, thin inside the fight
    q = rng.random(r.shape); tuft = land & (top == I('grass_block')) & (q < np.where(r < R, .05, .16)) & (r < 192)
    ix, iz = np.nonzero(tuft); g.a[ix, h[ix, iz] + 1 + oy, iz] = I('short_grass')
    # ---- the crosses of the fight: tall ones, 28 apart one way and 24 the other, the middle aisle clear
    for i in range(-5, 5):
        for k in range(-5, 6):
            x, z = 28 * i + 14, 24 * k + 12
            if math.hypot(x, z) < R - 7: cross(g, x, 1, z, 14, 4, 2)
    # ---- and the rest of the dead, row behind row, smaller towards the horizon
    for x in range(-196, 197, 12):
        for z in range(-196, 197, 10):
            if R + 6 < math.hypot(x, z) < 146: cross(g, x, at(x, z) + 1, z, 8, 2, 1)
    for x in range(-196, 197, 6):
        for z in range(-196, 197, 6):
            if 146 <= math.hypot(x, z) < 191: cross(g, x, at(x, z) + 1, z, 5, 1, 1)
    # ---- the clouds: great summer heaps standing behind the hills
    def heap(an, dist, y, s):
        cx, cz = math.cos(an) * dist, math.sin(an) * dist; tx, tz = -math.sin(an), math.cos(an); balls = []
        for _ in range(150):                                          # a heap: round shoulders, small curls along the edge, no holes
            u = rng.uniform(-1, 1); roof = (1 - abs(u) ** 2.2) * (.66 + .34 * math.sin(u * 6.3 + s) * math.cos(u * 3.1)); up = math.sqrt(rng.random()) * roof
            balls.append((cx + tx * u * s * 1.8, y + up * s * 1.05, cz + tz * u * s * 1.8, s * rng.uniform(.13, .30) * (1.15 - .45 * up)))
        B = np.array(balls); lo = (B[:, :3] - B[:, 3:]).min(0) - 1; hi = (B[:, :3] + B[:, 3:]).max(0) + 1; lo[1] = y - 6
        def f(P, Y, Q):
            d = np.full(np.broadcast_shapes(P.shape, Y.shape, Q.shape), 1e6, np.float32)
            for bx, by, bz, br in balls: d = np.minimum(d, np.sqrt((P - bx) ** 2 + (Y - by) ** 2 + (Q - bz) ** 2) - br)
            return (d <= 0) & ((d > -3) | (np.hypot(P, Q) < 186)) & (np.hypot(P, Q) < EXT - 1) & (np.hypot(P, Q) > 183)
        g.fill(lo, hi, f, 'snow_block')
    for an, y, s in ((-2.1, 26, 46), (-1.35, 34, 58), (-.62, 30, 38), (.05, 24, 50), (.75, 24, 36), (1.35, 26, 54), (2.15, 24, 40), (2.85, 24, 56), (3.6, 24, 38)): heap(an, 196, y, s)
    v = g.to_vox()
    meta = dict(universo='chainsawman', personagem='Makima', lugar='Cemitério', nome='Cemitério das Cruzes',
                canon='O cemitério da última luta contra a Makima: cruzes brancas em fileiras até o horizonte, subindo as colinas, debaixo de um céu de verão.',
                R=R, raioFixo=True, altura=90, ceu=['#5f9fe6', '#cfe4f5'], neblina=[170, 460], fundo=True, aberto=True, queda=-48,
                tints=dict(grass=(150, 164, 92), foliage=(120, 150, 70), water=(63, 118, 228)),
                jogador=[0, 1, 28], desafiante=[0, 1, -28], camLado=[84, 44, 92], camCima=[.5, 130, 96], flutua=[(-300, 45, -300, 300, 300, 300)])
    return v, meta
