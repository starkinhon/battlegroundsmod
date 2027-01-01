"""Where the passers-by of Shibuya walk and stand, worked out from the city's own blocks (exporta.py calls it): circuits that nobody leaves and where
everybody goes at the same pace, so nobody walks through anybody; the places of the scramble's corners; those who wait for the trains."""
import math, random
import numpy as np
LIVRE = ('light', 'pressure_plate', 'carpet', 'piso_tatil_raso')
def faz(v, pal, ruas, R, Y0):
    rnd = random.Random(11); N = v.shape[0]; H = v.shape[2]
    livre = np.array([i == 0 or any(k in s for k in LIVRE) for i, s in enumerate(pal)]); chao = np.array([not any(k in s for k in ('stairs', 'slab', 'fence', 'bars', 'pane', 'lantern[', 'mesa_', 'banqueta', 'cadeira_', 'sofa_', 'banco_de_praca', 'prateleira', 'fliperama', 'cabideiro', 'computador', 'pia_de', 'mastro', 'ar_condicionado', 'parabolica', 'antena', 'alambrado')) for s in pal]) & ~livre
    def cabe(x, y, z, r=.32):
        for a in (-r, r):
            for b in (-r, r):
                X, Z, Y = int(math.floor(x + a)) + R, int(math.floor(z + b)) + R, y - Y0
                if not (0 <= X < N and 0 <= Z < N): return False
                if not chao[v[X, Z, Y - 1]] or not livre[v[X, Z, Y]] or not livre[v[X, Z, Y + 1]]: return False
        return True
    voltas, parados = [], []
    def volta(pts, y, passo, vel=None, margem=1.2):  # pts: corners of a closed way; resampled each half block and checked whole
        q = []
        for (a, b), (c, d) in zip(pts, pts[1:] + pts[:1]):
            n = max(1, int(round(math.hypot(c - a, d - b) / .5))); q += [(a + (c - a) * i / n, b + (d - b) * i / n) for i in range(n)]
        if not all(cabe(x, y, z) for x, z in q): return 0
        L = sum(math.dist(p, r) for p, r in zip(q, q[1:] + q[:1])); n = int(L / passo + rnd.random())
        if n < 1: return 0
        n = min(n, int(L / margem)); fol = L / n - margem
        voltas.append({'y': y, 'v': round(vel or 1.15 + rnd.random() * .5, 3), 'p': [round(k, 2) for a in pts for k in a], 's': [round(L / n * i + rnd.random() * fol * .9, 2) for i in range(n)]}); return n
    S = [(a, b, (c - a) / math.hypot(c - a, d - b), (d - b) / math.hypot(c - a, d - b), math.hypot(c - a, d - b), road, tot, k) for a, b, c, d, road, tot, k in ruas]
    def corredor(s, lat, larg, y, base, lim=325, fora=None):
        ox, oz, ex, ez, l = s; at = lambda t, o: (ox + ex * t - ez * o + .5, oz + ez * t + ex * o + .5); k = 0
        while .42 + .84 * k <= larg + .05:
            o = .42 + .84 * k; k += 1; ini = None; t = 2.
            while t <= l + .5:
                bom = t < l - 1 and all(max(abs(x), abs(z)) < lim and (fora is None or fora(x, z)) and cabe(x, y, z) for x, z in (at(t, lat + o), at(t, lat - o), at(t, lat)))
                if bom and ini is None: ini = t
                if not bom and ini is not None:
                    a, b = ini + .3 + .84 * (k - 1) * 0, t - .8
                    if b - a > 9:
                        c = at((a + b) / 2, lat); volta([at(a, lat + o), at(b, lat + o), at(b, lat - o), at(a, lat - o)], y, base * (1 + math.hypot(*c) / 130))
                    ini = None
                t += .5
    for i, (x, z, ex, ez, l, road, tot, k) in enumerate(S):
        def fora(px, pz, i=i):
            if math.hypot(px, pz) < 35: return False
            for j, q in enumerate(S):
                if j != i and q[5] > 0:
                    t = (px - q[0]) * q[2] + (pz - q[1]) * q[3]; d = abs((px - q[0]) * q[3] - (pz - q[1]) * q[2])
                    if 0 < t < q[4] and d < q[5] + 1.2: return False
            return True
        if k == 2:
            for o in (-tot * .45, tot * .45): corredor((x, z, ex, ez, l), o, max(.45, tot * .38), 1, 4.2, fora=fora)
        else:
            for o in (-1, 1): corredor((x, z, ex, ez, l), o * (road + tot + 1.6) / 2, max(.45, (tot - road - 2.4) / 2), 1, 6.5 if k == 0 else 15, fora=fora)
    for x, z0, z1 in ((30, -97, -55), (37, -97, -56)): corredor((x, z0, 0, 1, z1 - z0), 0, .5, 1, 4.5)
    ruas_n = sum(len(q['s']) for q in voltas)
    # ---- the hall and the island below, the platforms of the viaduct, the park on the roof
    for x0, z0, x1, z1 in ((-11.5, 21.5, 11.5, 29.5), (-11.5, -29.5, 11.5, -21.5), (-30, -11, -26.5, 6), (-12, -10.6, 12, -7), (-11.5, 3, 11.5, 10.5), (15.8, 14.5, 30, 28), (-30, 18, -14, 29), (-18.5, -12, -16.5, 12)):
        volta([(x0, z0), (x1, z0), (x1, z1), (x0, z1)], -7, 3.4)
    for z in (3.4,):
        volta([(-62, -z), (62, -z), (62, z), (-62, z)], -16, 5.5)
    via = lambda z: 46 + 5 * math.sin(z * .013)
    for z0, z1 in ((-92, -56), (-92, -56)):
        for d in (.5, 1.4): volta([(70 - d * 2, z0 + d), (70 + d * 2, z0 + d), (70 + d * 2, z1 - d), (70 - d * 2, z1 - d)], 16, 7)
    def para(x, y, z, yaw):
        if cabe(x, y, z) and all(abs(q[1] - y) > 1 or math.hypot(q[0] - x, q[2] - z) > .85 for q in parados): parados.append([round(x, 2), y, round(z, 2), round(yaw, 3)])
    for _ in range(90): z = rnd.choice((-5.1, -4.4, 4.4, 5.1)); para((rnd.random() - .5) * 124, -16, z, 0 if z > 0 else math.pi)
    for _ in range(60): z = 26 + rnd.random() * 82; s = rnd.choice((-1, 1)); para(round(via(z)) + .5 + s * 7.6, 12, z, -s * math.pi / 2)
    # ---- the five corners of the scramble: places in rows, the first ones by the curb
    ang = sorted(math.atan2(q[3], q[2]) for q in S[:5]); cantos = []
    for i, a in enumerate(ang):
        b = ang[i + 1] if i < 4 else ang[0] + 2 * math.pi; q = []; r = 25.6
        while r < 32.5:
            n = int((b - a) * r / 1.0)
            for j in range(n):
                t = a + (b - a) * (j + .5 + (rnd.random() - .5) * .15) / n; rr = r + (rnd.random() - .5) * .12; x, z = math.cos(t) * rr + .5, math.sin(t) * rr + .5
                if cabe(x, 1, z) and v[int(math.floor(x)) + R, int(math.floor(z)) + R, -Y0] is not None: q.append([round(x, 2), round(z, 2)])
            r += .98
        cantos.append(q)
    # not on the road itself: the corner's floor is a walk (the block under it tells)
    est = {i for i, s in enumerate(pal) if any(k in s for k in ('asfalto', 'faixa_', 'linha_', 'white_concrete', 'yellow_concrete'))}
    cantos = [[p for p in q if v[int(math.floor(p[0])) + R, int(math.floor(p[1])) + R, -Y0] not in est] for q in cantos]
    print('gente:', len(voltas), 'voltas,', ruas_n, 'nas ruas,', sum(len(q['s']) for q in voltas) - ruas_n, 'andando dentro,', len(parados), 'parados, cantos', [len(q) for q in cantos])
    return {'voltas': voltas, 'parados': parados, 'cantos': cantos}
