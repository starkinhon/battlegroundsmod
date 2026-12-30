"""Arenas of the bosses that came after the first 26 (Stark 2026-11-12: "esqueceu dos mobs novos"): Shigaraki (My Hero
Academia), Makima (Chainsaw Man) and Saitama (One Punch Man). Same rules as the others: the
canon place of the fight, everything procedural, nothing copied twice."""
import math
import numpy as np
from arenas_all import arena
from lib import Vox, Noise, Pick, terrain, seal_fluids

# ---- Joy Boy ----------------------------------------------------------------------------------------------------------
def _np_sculpt(v, box, sdf, block, shell=2.5):
    """Voxelize a numpy SDF (vectorised over the whole box) as a shell, for the very large shapes."""
    (x0, y0, z0), (x1, y1, z1) = box
    xs = np.arange(x0, x1 + 1) + 0.5; ys = np.arange(y0, y1 + 1) + 0.5; zs = np.arange(z0, z1 + 1) + 0.5
    X, Y, Z = np.meshgrid(xs, ys, zs, indexing='ij')
    d = sdf(X, Y, Z)
    m = (d <= 0) & (d > -shell)
    for ix, iy, iz in zip(*np.nonzero(m)):
        x, y, z = int(xs[ix] - 0.5), int(ys[iy] - 0.5), int(zs[iz] - 0.5)
        if v.get(x, y, z) is None:
            v.set(x, y, z, block(x, y, z) if callable(block) else block)


def _seg(X, Y, Z, a, b, ra, rb):
    pa = np.stack([X - a[0], Y - a[1], Z - a[2]]); ba = np.array(b, float) - np.array(a, float)
    h = np.clip((pa[0] * ba[0] + pa[1] * ba[1] + pa[2] * ba[2]) / (ba @ ba), 0, 1)
    d = np.sqrt((pa[0] - ba[0] * h) ** 2 + (pa[1] - ba[1] * h) ** 2 + (pa[2] - ba[2] * h) ** 2)
    return d - (ra + (rb - ra) * h)


# ---- shared city pieces -----------------------------------------------------------------------------------------------
def tower(v, x0, z0, w, d, y0, h, rng, n, wall, trim, glass, roof, storey=4, lit=0.0, cut=None, backing='black_concrete'):
    """A city building: facade with a window grid (glass with a dark room behind, some rooms lit), corner trim, slab
    lines, flat roof with a parapet. cut(x, y, z) -> True removes a block (ruin, decay, impact holes)."""
    x1, z1 = x0 + w - 1, z0 + d - 1
    top = y0 + h
    lit_rooms = {}
    def keep(x, y, z):
        return cut is None or not cut(x, y, z)
    for y in range(y0, top + 1):
        fy = (y - y0) % storey
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge = x in (x0, x1) or z in (z0, z1)
                if not edge:
                    if y == top or (fy == 0 and y > y0):
                        if keep(x, y, z):
                            v.set(x, y, z, roof if y == top else wall)
                    continue
                if not keep(x, y, z):
                    continue
                corner = x in (x0, x1) and z in (z0, z1)
                along = z if x in (x0, x1) else x
                if corner:
                    v.set(x, y, z, trim)
                elif y == top or fy == 0 or y == y0:
                    v.set(x, y, z, trim if y == top else wall)
                elif along % 3 != 0 and fy in (1, 2) and y > y0 + 1:
                    v.set(x, y, z, glass)
                    # the room behind the window: dark, or lit (offices with the light on)
                    ix = x + (1 if x == x0 else -1 if x == x1 else 0)
                    iz = z + (1 if z == z0 else -1 if z == z1 else 0)
                    key = (along // 6, y // storey, x in (x0, x1))
                    if key not in lit_rooms:
                        lit_rooms[key] = rng.random() < lit
                    if (ix, iz) != (x, z) and keep(ix, y, iz) and v.get(ix, y, iz) is None:
                        v.set(ix, y, iz, 'ochre_froglight[axis=y]' if lit_rooms[key] else backing)
                else:
                    v.set(x, y, z, wall)
    # parapet
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if (x in (x0, x1) or z in (z0, z1)) and keep(x, top + 1, z):
                v.set(x, top + 1, z, trim)
    return top

def lots(rng, ext, spacing, street, skip):
    """City blocks between streets: yields (x0, z0, w, d) footprints, one or two buildings per block."""
    out = []
    g = int(ext // spacing) + 1
    for gx in range(-g, g):
        for gz in range(-g, g):
            bx0 = gx * spacing + street // 2 + 1
            bz0 = gz * spacing + street // 2 + 1
            inner = spacing - street - 2
            if rng.random() < 0.5:
                parts = [(bx0, bz0, inner, inner)]
            else:
                cut = int(rng.integers(inner // 3, inner * 2 // 3))
                if rng.random() < 0.5:
                    parts = [(bx0, bz0, cut - 1, inner), (bx0 + cut + 1, bz0, inner - cut - 1, inner)]
                else:
                    parts = [(bx0, bz0, inner, cut - 1), (bx0, bz0 + cut + 1, inner, inner - cut - 1)]
            for (x0, z0, w, d) in parts:
                # shrink a little so neighbours never share a wall
                sw, sd = int(rng.integers(0, 3)), int(rng.integers(0, 3))
                x0 += sw; z0 += sd; w -= sw + int(rng.integers(0, 2)); d -= sd + int(rng.integers(0, 2))
                if w < 5 or d < 5:
                    continue
                cx, cz = x0 + w / 2, z0 + d / 2
                if math.hypot(cx, cz) > ext or skip(x0, z0, w, d):
                    continue
                out.append((x0, z0, w, d))
    return out

def overlaps_disc(x0, z0, w, d, r):
    nx = min(max(0, x0), x0 + w - 1); nz = min(max(0, z0), z0 + d - 1)
    return nx * nx + nz * nz < r * r

WALLS = [('light_gray_concrete', 'gray_concrete'), ('white_terracotta', 'light_gray_terracotta'),
         ('smooth_sandstone', 'cut_sandstone'), ('polished_diorite', 'stone_bricks'), ('quartz_bricks', 'smooth_quartz'),
         ('packed_mud', 'mud_bricks'), ('polished_andesite', 'andesite'), ('bricks', 'stone_bricks'),
         ('light_blue_terracotta', 'light_gray_concrete'), ('terracotta', 'brown_terracotta')]
GLASS = ['light_blue_stained_glass', 'gray_stained_glass', 'light_gray_stained_glass', 'cyan_stained_glass', 'glass']

# ---- Shigaraki -------------------------------------------------------------------------------------------------------
@arena('shigaraki')
def cidade_jaku():
    """Jaku City after Shigaraki's Decay: from where his hand touched the ground everything turned to dust, the streets
    gone, cracks running out of the middle; the buildings get taller and more whole the farther they are, and the ones
    in between are melting into piles of dust."""
    v = Vox(); n = Noise(9101); rng = np.random.default_rng(9101)
    R, EXT = 36, 150
    dust = Pick(n, [('light_gray_concrete_powder', 4), ('gravel', 3), ('tuff', 2), ('gray_concrete_powder', 2),
                    ('andesite', 1), ('dead_brain_coral_block', 1)], 7)
    SP, ST = 34, 10
    def street(x, z):
        mx, mz = (x + ST // 2) % SP, (z + ST // 2) % SP
        return mx < ST or mz < ST
    def hmap(x, z):
        r = math.hypot(x, z)
        if r > EXT:
            return None
        bowl = 3.2 * math.exp(-(r / 22) ** 2)
        return int(round(n.f2(x, z, 38, 3) * 1.6 - bowl + 0.4 * n.f2(x, z, 6, 2)))
    def top(x, y, z, h):
        r = math.hypot(x, z)
        k = min(1.0, max(0.0, (r - 70) / 60))
        if street(x, z) and n.f2(x, z, 9, 3) + k * 0.9 > 0.35:
            mx = (x + ST // 2) % SP; mz = (z + ST // 2) % SP
            if (mx == ST // 2 or mz == ST // 2) and (x + z) % 5 < 3 and n.f2(x, z, 4) > -0.1:
                return 'white_concrete'
            return 'gray_concrete' if n.f2(x, z, 3) > -0.3 else 'cracked_stone_bricks'
        if not street(x, z) and k > 0.4 and n.f2(x, z, 5) > 0.1:
            return 'polished_andesite'
        return dust.at(x, y, z)
    H = terrain(v, hmap, -EXT, EXT, -EXT, EXT, top, lambda x, y, z, h: dust.at(x, y, z, 0.4), 'stone', min_depth=3)

    # the cracks the Decay left running out from the middle
    for i in range(11):
        a = i / 11 * 2 * math.pi + rng.uniform(-0.2, 0.2)
        x, z = rng.uniform(-3, 3), rng.uniform(-3, 3)
        L = rng.uniform(50, 120); w = 1.6
        for s in range(int(L)):
            a += rng.normal(0, 0.18)
            x += math.cos(a); z += math.sin(a)
            ww = w * (1 - s / L) + 0.4
            for dx in range(-2, 3):
                for dz in range(-2, 3):
                    if dx * dx + dz * dz <= ww * ww:
                        cx, cz = int(round(x)) + dx, int(round(z)) + dz
                        h = H.get((cx, cz))
                        if h is None:
                            continue
                        depth = 2 if ww > 1.0 else 1
                        for y in range(h - depth + 1, h + 1):
                            v.b.pop((cx, y, cz), None)
                        v.set(cx, h - depth, cz, 'blackstone' if (cx + cz) % 3 else 'black_concrete_powder')
            if rng.random() < 0.06:
                a += rng.choice([-0.9, 0.9])

    # buildings: dust in the middle, stumps melting into dust piles, whole towers far away
    def skip(x0, z0, w, d):
        return overlaps_disc(x0, z0, w, d, R + 14)
    for (x0, z0, w, d) in lots(rng, EXT - 6, SP, ST, skip):
        cx, cz = x0 + w / 2, z0 + d / 2
        r = math.hypot(cx, cz)
        k = min(1.0, max(0.0, (r - 50) / 85)) ** 1.3          # 0 = all dust, 1 = whole
        if k < 0.05:
            continue
        h = int(rng.integers(14, 52))
        y0 = max(H.get((int(cx), int(cz))) or 0, 0)
        wall, trim = WALLS[int(rng.integers(len(WALLS)))]
        glass = GLASS[int(rng.integers(len(GLASS)))]
        seed = int(rng.integers(1 << 20))
        def cut(x, y, z, k=k, h=h, y0=y0, seed=seed):
            # the side facing the centre goes first, the top crumbles in ragged steps
            facing = ((x * cx + z * cz) / max(1.0, r) - (r - w / 2)) / max(1.0, w)   # 0 near side .. 1 far side
            cap = y0 + h * min(1.0, k * 1.25 + facing * 0.35) + n.f2(x + seed, z, 5, 3) * 9 * (1 - k)
            if y > cap:
                return True
            hole = n.f3(x + seed, y, z, 6, 2)
            return hole > 0.2 + k * 0.6
        tower(v, x0, z0, w, d, y0, h, rng, n, wall, trim, glass, wall, cut=cut)
        # dust piled against the building, deeper on the side the wave came from
        if k < 0.92:
            pile = (1 - k) * 7
            for x in range(x0 - 6, x0 + w + 6):
                for z in range(z0 - 6, z0 + d + 6):
                    if x0 <= x < x0 + w and z0 <= z < z0 + d:
                        continue
                    dd = max(x0 - x, x - (x0 + w - 1), z0 - z, z - (z0 + d - 1))
                    towards = ((cx - x) * cx + (cz - z) * cz) / max(1.0, r * r) * 3
                    hh = int(pile * (1 - dd / 6.5) * (0.5 + max(0, towards)) + n.f2(x, z, 3) * 1.2)
                    g = H.get((x, z))
                    if g is None:
                        continue
                    for y in range(g + 1, g + hh + 1):
                        v.set(x, y, z, dust.at(x, y, z, 0.5))

    # inside the fight: what's left of a few walls and some mounds of dust to hide behind
    for i in range(7):
        a = rng.uniform(0, 2 * math.pi); r = rng.uniform(12, R - 6)
        x0, z0 = int(math.cos(a) * r), int(math.sin(a) * r)
        if math.hypot(x0, z0 - 22) < 8 or math.hypot(x0, z0 + 20) < 8:
            continue
        g = H.get((x0, z0), 0)
        if i % 2:
            L = int(rng.integers(5, 10)); ax = rng.random() < 0.5
            wall = WALLS[int(rng.integers(len(WALLS)))][0]
            for s in range(L):
                hh = int(1 + (1 - abs(s - L / 2) / (L / 2)) * rng.uniform(2, 5))
                for y in range(1, hh + 1):
                    x, z = (x0 + s, z0) if ax else (x0, z0 + s)
                    if n.f3(x, y, z, 3) < 0.35:
                        v.set(x, H.get((x, z), g) + y, z, wall)
                if rng.random() < 0.3:
                    x, z = (x0 + s, z0) if ax else (x0, z0 + s)
                    v.set(x, H.get((x, z), g) + hh + 1, z, 'iron_bars')
        else:
            rr = rng.uniform(2.5, 4.5)
            for dx in range(-5, 6):
                for dz in range(-5, 6):
                    d = math.hypot(dx, dz)
                    hh = int((rr - d) * 0.8 + n.f2(x0 + dx, z0 + dz, 2) * 0.8)
                    gg = H.get((x0 + dx, z0 + dz))
                    if gg is None:
                        continue
                    for y in range(1, hh + 1):
                        v.set(x0 + dx, gg + y, z0 + dz, dust.at(x0 + dx, y, z0 + dz, 0.4))
    # bent lamp posts and a couple of half-eaten cars
    for i in range(22):
        a = rng.uniform(0, 2 * math.pi); r = rng.uniform(R + 3, 110)
        x, z = int(math.cos(a) * r), int(math.sin(a) * r)
        g = H.get((x, z))
        if g is None or v.get(x, g + 1, z):
            continue
        if i % 3:
            hh = int(rng.integers(2, 7)); lean = rng.choice([(1, 0), (-1, 0), (0, 1), (0, -1)])
            for y in range(1, hh + 1):
                o = (y * y) // 12
                v.set(x + lean[0] * o, g + y, z + lean[1] * o, 'andesite_wall')
        else:
            col = ['red_concrete', 'white_concrete', 'blue_concrete', 'black_concrete'][i % 4]
            for dx in range(0, 4):
                for dz in range(0, 2):
                    if n.f3(x + dx, 0, z + dz, 2) < 0.3:
                        v.set(x + dx, g + 1, z + dz, col)
                    if 0 < dx < 3 and n.f3(x + dx, 1, z + dz, 2) < 0.1:
                        v.set(x + dx, g + 2, z + dz, 'gray_stained_glass' if dz == 0 else col)
    meta = dict(universo='mha', personagem='Shigaraki', lugar='Cidade Jaku', nome='Cidade Jaku em pó',
                canon='Cidade Jaku depois da Decadência: onde a mão do Shigaraki tocou o chão tudo virou pó, as rachaduras correm do meio pra fora e os prédios vão desmanchando até ficarem inteiros lá longe.',
                R=R, altura=40, ceu=['#3f6ab0', '#ada08f'], neblina=[170, 420],
                jogador=[0, 1, 22], desafiante=[0, 1, -20], camLado=[40, 30, 58], alvoY=0)
    return v, meta
