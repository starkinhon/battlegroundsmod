"""The mod's own furniture for the places of the Souls world (Stark 2026-12-31: no more stairs as chairs and slabs as
tables). `python3 moveis.py` writes the chair's models; chair() and table() have the same call as the ones in furni.py.
A piece standing on a rug turns the floor under it into wool of the same colour, so the rug goes on under its legs."""
import json, os

from ruido import S
import furni

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/soulsbattlegrounds/')
MADEIRAS = {'cadeira_de_carvalho': ('stripped_oak_log', 'oak_planks'), 'cadeira_de_cerejeira': ('stripped_cherry_log', 'cherry_planks'), 'cadeira_de_metal': ('polished_blackstone', 'purple_concrete')}
# (from, to, texture), the sitter looking north: four legs, the seat, the two posts and the two rails of the back
PARTES = [((3, 0, 3), (5, 7, 5), 'perna'), ((11, 0, 3), (13, 7, 5), 'perna'), ((3, 0, 12), (5, 21, 14), 'perna'), ((11, 0, 12), (13, 21, 14), 'perna'),
          ((2.5, 7, 2.5), (13.5, 9, 13.5), 'tabua'), ((5, 16, 12.5), (11, 20, 13.5), 'tabua'), ((5, 11, 12.5), (11, 14, 13.5), 'tabua')]


def modelo(perna, tabua):
    es = []
    for (x0, y0, z0), (x1, y1, z1), t in PARTES:
        a = min(y1 - y0, 16); uv = {'north': [x0, 0, x1, a], 'south': [x0, 0, x1, a], 'west': [z0, 0, z1, a], 'east': [z0, 0, z1, a], 'up': [x0, z0, x1, z1], 'down': [x0, z0, x1, z1]}
        es.append({'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': {f: {'uv': u, 'texture': '#' + t, **({'cullface': 'down'} if f == 'down' and y0 == 0 else {})} for f, u in uv.items()}})
    return {'parent': 'minecraft:block/block', 'textures': {'perna': 'minecraft:block/' + perna, 'tabua': 'minecraft:block/' + tabua, 'particle': 'minecraft:block/' + tabua}, 'elements': es}


def base(v, x, y, z):
    s = (v.get(x, y, z) or '').split(':')[-1]
    if s.endswith('_carpet'): v.set(x, y - 1, z, s.replace('_carpet', '_wool'))


def chair(v, x, y, z, facing, tipo='cadeira_de_carvalho'):
    base(v, x, y, z); v.set(x, y, z, S + '%s[facing=%s]' % (tipo, facing))


def table(v, x0, z0, x1, z1, y, tipo='mesa_de_carvalho'):
    cs = [(x, z) for x in range(x0, x1 + 1) for z in range(z0, z1 + 1)]
    for x, z in cs: base(v, x, y, z)
    furni.table_row(v, cs, y, S + tipo)


if __name__ == '__main__':
    for n, t in MADEIRAS.items():
        json.dump(modelo(*t), open(A + 'models/block/%s.json' % n, 'w'), indent=1); json.dump({'parent': 'soulsbattlegrounds:block/' + n}, open(A + 'models/item/%s.json' % n, 'w'), indent=1)
        json.dump({'variants': {'facing=' + f: {'model': 'soulsbattlegrounds:block/' + n, **({'y': r} if r else {})} for f, r in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}}, open(A + 'blockstates/%s.json' % n, 'w'), indent=1)
