"""python3 tools/mundo/exporta.py [kame goku namek dragao karin deserto]: the approved places as structure files of the mod (data/.../structure/dragonball).
kame_island and goku_home stand anywhere (WorldSites pours the ground under them); the Namek ones are what planeta.py adds to the land
NamekTerrain.java makes, so they fit it block for block (NamekWorld). Origin = the place's middle, y 0 = the first block over its ground."""
import math, os, sys
from multiprocessing import Process
import numpy as np
from ruido import S
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '../structures'))
from vox import Vox
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/data/soulsbattlegrounds/structure/dragonball')
AR = 'minecraft:air'; vazio = lambda s: s is None or s == AR

def fecha(b):
    """Leaves never rot, and nothing of the preview's own (miolo) goes out."""
    v = Vox()
    for k, s in b.items():
        n = s.split('[')[0]
        if 'folhas_da_folha' in n or n.endswith('_leaves'): s = n + '[distance=7,persistent=true,waterlogged=false]'
        v.b[k] = s if ':' in s else 'minecraft:' + s
    return v

def salva(nome, v):
    size, o = v.save_nbt(os.path.join(OUT, nome + '.nbt')); print(nome, len(v.b), 'blocks', size, 'origin', o, os.path.getsize(os.path.join(OUT, nome + '.nbt')) >> 10, 'KB', flush=True)

def kame():
    import kame as K
    from ruido import Terra
    v, _ = K.mar(80); L = Terra(80, 2, 2); E, r = K.ilha(L); d = r - E; b = {}
    for i, k in zip(*np.nonzero(d < 16)):
        x, z = int(i) - 80, int(k) - 80; e = float(d[i, k]); fundo = None
        if e > 5: fundo = -2 - round(1 + 15 * ((e - 5) / 11) ** 1.4)                       # the shelf goes down to the floor of any sea
        for y in range(-20, 60):
            s = v.b.get((x, y, z)); m = s is not None and s.endswith('miolo')
            if fundo is not None and y < 0:
                if y == fundo or fundo - 3 < y < fundo: b[x, y, z] = 'minecraft:sand'
                continue
            if y < -8: continue                                                             # WorldSites.kame pours the rest
            if m: s = 'minecraft:sandstone'
            if vazio(s):
                if y < 0 and e < 0: b[x, y, z] = AR                                         # the secret basement
                continue
            if y < 0 and s.startswith('minecraft:water') or s == 'minecraft:seagrass': continue
            b[x, y, z] = s
    for (x, y, z), s in v.b.items():                                                        # palm fronds past the beach
        if y > 0 and not vazio(s) and math.hypot(x, z) < 56 and (x, y, z) not in b: b[x, y, z] = s
    salva('kame_island', fecha({(x, y - 1, z): s for (x, y, z), s in b.items()}))

QUINTAL = (-41, -29, 31, 24)                                                                # WorldSites.GOKU_YARD
def goku():
    import paozu as P
    v, _ = P.monte(80); x0, z0, x1, z1 = QUINTAL; b = {}
    for (x, y, z), s in v.b.items():
        if x0 <= x <= x1 and z0 <= z <= z1 and y >= 7 and not vazio(s) and not s.endswith('miolo'): b[x, y - 8, z] = s
    # a tree goes whole or not at all: a canopy belongs to its nearest trunk, and stays only when that trunk stands in the yard
    tr = sorted({(x, z) for (x, y, z), s in v.b.items() if s and 'oak_log[axis=y]' in s and 'dark' not in s and 'stripped' not in s and max(abs(x), abs(z)) < 60})
    dentro = lambda x, z: x0 <= x <= x1 and z0 <= z <= z1
    for (x, y, z), s in v.b.items():
        if s and 'folhas_da_folha' in s and y > 9 and max(abs(x), abs(z)) < 56:
            t = min(tr, key=lambda t: (t[0] - x) ** 2 + (t[1] - z) ** 2)
            if dentro(*t) and math.dist(t, (x, z)) < 9: b[x, y - 8, z] = s
            else: b.pop((x, y - 8, z), None)
    salva('goku_home', fecha(b))

def namek():
    import planeta as N
    a, _ = N.planeta(); t, _ = N.planeta(casas=False); a, t = a.b, t.b; dif = {}
    lug = dict(namek_ship=(*N.NAVE, 44), namek_goku_ship=(*N.CAPSULA, 6), namek_vila=(*N.VILA, 9), namek_guru=(*N.GURU, 56)); partes = {k: {} for k in lug}
    for k in a.keys() | t.keys():
        p, q = a.get(k), t.get(k); p = None if vazio(p) else p; q = None if vazio(q) else q
        if p == q or (p or '').endswith('miolo'): continue
        n = min(lug, key=lambda n: math.hypot(k[0] - lug[n][0], k[2] - lug[n][1])); x, z, y = lug[n]; assert math.hypot(k[0] - x, k[2] - z) < 62, (n, k); partes[n][k[0] - x, k[1] - y - 1, k[2] - z] = p or AR
    for n, b in partes.items(): salva(n, fecha(b))

def chao_e_partes(v, cx, cz, y0, dentro, fora=(), relva=('grass_block', 'red_sand'), sem=()):
    """What stands on a piece of the preview's land: every loose thing (a tree, a lamp, a building) goes whole or not at all, with the
    paths and bare earth of its ground (y -1). dentro(x, z): the piece; fora: names left out; sem: spots (x, z, r) kept free."""
    from scipy import ndimage
    R = 80; b = {}; vol = np.zeros((2 * R + 1, 120, 2 * R + 1), bool); plantas = ('grass', 'fern', 'dandelion', 'daisy', 'poppy', 'dead_bush')
    for (x, y, z), s in v.b.items():
        i, j, k = x - cx, y - y0, z - cz
        if not (abs(i) <= R and abs(k) <= R and -1 <= j < 119) or vazio(s) or s.endswith('miolo') or ':light[' in s: continue
        n = s.split('[')[0].split(':')[-1]
        if j == -1:
            if dentro(i, k) and n not in relva and not any(q in n for q in fora): b[i, -1, k] = s
        elif j == 0 and any(q in n for q in plantas) and n != 'grass_block':
            if dentro(i, k) and 'plantas' not in fora and not any(math.hypot(i - a, k - c) < r for a, c, r in sem): b[i, 0, k] = s
        else: vol[i + R, j, k + R] = True
    lab, n = ndimage.label(vol, np.ones((3, 3, 3))); ruim = set()
    for i, j, k in zip(*np.nonzero(lab)):
        if not dentro(i - R, k - R) or any(math.hypot(i - R - a, k - R - c) < r for a, c, r in sem): ruim.add(lab[i, j, k])
    for i, j, k in zip(*np.nonzero(lab)):
        if lab[i, j, k] not in ruim: b[int(i - R), int(j), int(k - R)] = v.b[i - R + cx, j + y0, k - R + cz]
    return b

def soma(b, v, corte=0):
    """The building itself over its grounds: its air only below corte, where WorldSites does not open the room."""
    for (x, y, z), s in v.b.items():
        if s.endswith('miolo'): continue
        if vazio(s):
            if y < corte: b[x, y, z] = AR
            else: b.pop((x, y, z), None)
        else: b[x, y, z] = s
    return b

def dragao():
    import terras as T
    v, _ = T.terras(); y = T.G0 + 1
    b = chao_e_partes(v, *T.CAPS, y, lambda x, z: math.hypot(x, z) < 46, sem=((0, 43, 5),)); b = soma(b, T.capsula())
    for q in range(2): b.pop((4, q, 28), None)
    for x, z in ((-7, -5), (7, -5), (-7, 6), (7, 6), (0, -9)): b[x, 5, z] = 'minecraft:light[level=11,waterlogged=false]' if (x, 5, z) not in b else b[x, 5, z]   # unseen: the hall as bright as the preview's
    salva('capsule_grounds', fecha(b))
    b = chao_e_partes(v, *T.CELL, y, lambda x, z: max(abs(x), abs(z)) < 34, fora=('plantas', 'granite')); b = {k: s for k, s in b.items() if k[1] < 0}
    salva('cell_ring', fecha(soma(b, T.ringue())))
    b = chao_e_partes(v, *T.BUU, y, lambda x, z: -18 <= x <= 44 and -14 <= z <= 18, sem=((5, 14, 2),)); salva('buu_home', fecha(soma(b, T.boo())))

def karin():
    import karin as K
    v, _ = K.terra(); b = soma(chao_e_partes(v, 0, 0, 7, lambda x, z: math.hypot(x, z) < 30), K.torre())
    B = lambda x0, z0, x1, z1, y, s: [b.__setitem__((x, y, z), s) for x in range(x0, x1 + 1) for z in range(z0, z1 + 1)]
    B(-1, 9, 1, 11, 122, 'gold_block'); b[0, 122, 10] = 'sea_lantern'                          # up to Kami (WorldSites.KORIN_PAD)
    for (x, y, z), q in list(b.items()):                                                     # the shade of his house falls on the shaft, and the dome's on the balcony
        if ':light[' in q and y < 108: b.setdefault((x, y + 4, z), q)
    for x, z in ((-6, -6), (6, -6), (-6, 6), (6, 6)): b.setdefault((x, 129, z), 'minecraft:light[level=12,waterlogged=false]')
    salva('karin_tower', fecha(b))
    b = soma({}, K.palacio(), 0); B(-1, 34, 1, 36, -1, 'gold_block'); b[0, -1, 35] = 'sea_lantern'         # back to Karin
    for x in (0, 1): b[x, 2, -27] = 'sea_lantern'                                            # before the Time Chamber's door (WorldSites.doorPad)
    salva('kami_palace', fecha(b))

def deserto():
    import deserto as D
    salva('babidi_spaceship', fecha(soma({}, D.nave(), -12)))
    p = D.pod(); p.b = {k: s for k, s in p.b.items() if 'chest' not in s}; salva('saiyan_pod', fecha(soma({}, p, 9)))   # WorldSites.podChest puts the chest
    salva('capsule_ship_fallen', fecha(soma({}, D.caida(), 14)))

if __name__ == '__main__':
    ps = [Process(target=f) for n, f in dict(kame=kame, goku=goku, namek=namek, dragao=dragao, karin=karin, deserto=deserto).items() if n in (sys.argv[1:] or n)]; [p.start() for p in ps]; [p.join() for p in ps]
