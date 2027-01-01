"""python3 palco.py <vox.bin of tools/mundo/lugar> <name> [radius]: a place of the 3D preview packed for the incursions' test stage
(src/main/resources/data/soulsbattlegrounds/palcos/<name>.gz, read by universe/incursao/PalcoDeTeste). It is only there until the place
itself is in the mod. Big endian: radius, y0, y1, palette, then runs (count, block) over x, z, y."""
import gzip, os, struct, sys
import numpy as np
RAIZ = os.path.dirname(os.path.abspath(__file__)) + '/../../src/main/resources/'
# blocks that only the preview has: the nearest one of the game
TROCA = {'agua_caindo': 'minecraft:water[level=8]', 'vidro_aceso_quente': 'minecraft:ochre_froglight', 'vidro_aceso_frio': 'minecraft:sea_lantern', 'vidro_aceso_rosa': 'minecraft:pearlescent_froglight',
         'lanterna_vermelha': 'minecraft:redstone_lamp[lit=true]', 'vitrine_acesa': 'minecraft:glowstone', 'guarda_corpo_de_metal': 'minecraft:iron_bars', 'guarda_corpo_de_madeira': 'minecraft:spruce_fence', 'mastro_de_metal': 'minecraft:chain[axis=y]', 'poste_de_madeira': 'minecraft:stripped_spruce_log[axis=y]',
         'poste_de_madeira_escura': 'minecraft:stripped_dark_oak_log[axis=y]', 'luminaria_de_poste': 'minecraft:lantern', 'globo_de_rua': 'minecraft:sea_lantern', 'toro_de_pedra': 'minecraft:mossy_cobblestone_wall', 'caixote': 'minecraft:barrel'}
COR = {'azul': 'blue', 'laranja': 'orange', 'verde': 'green', 'vermelho': 'red'}
def le(arq):
    f = open(arq, 'rb'); r, y0, y1, n = struct.unpack('>4i', f.read(16)); pal = [f.read(struct.unpack('>H', f.read(2))[0]).decode() for _ in range(n)]
    N = 2 * r + 1; return r, y0, y1, pal, np.frombuffer(f.read(N * N * (y1 - y0 + 1) * 2), '>i2').reshape(N, N, y1 - y0 + 1)
if __name__ == '__main__':
    r, y0, y1, pal, v = le(sys.argv[1]); nome = sys.argv[2]; q = int(sys.argv[3]) if len(sys.argv) > 3 else r; v = v[r - q:r + q + 1, r - q:r + q + 1]
    tem = {f[:-5] for f in os.listdir(RAIZ + 'assets/soulsbattlegrounds/blockstates')}; novos = []
    def bloco(s):
        s = s if ':' in s else 'minecraft:' + s
        if s.startswith('soulsbattlegrounds:'):
            n = s.split(':')[1].split('[')[0]
            if n not in tem: novos.append(n); return TROCA.get(n, 'minecraft:' + ('%s_wool' % COR[n.split('_')[-1]] if n.split('_')[0] in ('lona', 'toldo') else 'air'))
        return s
    usados = np.unique(v); usa = [bloco(pal[i]) for i in usados]; d = np.searchsorted(usados, v).astype(np.int16).ravel()
    c = np.flatnonzero(np.diff(d)) + 1; ini = np.concatenate(([0], c)); tam = np.diff(np.concatenate((ini, [d.size]))); corr = np.stack((tam.astype('>i4'), d[ini].astype('>i4')), 1)
    b = struct.pack('>4i', q, y0, y1, len(usa)) + b''.join(struct.pack('>H', len(s)) + s.encode() for s in usa) + struct.pack('>i', len(corr)) + corr[:, 0].astype(">i4").tobytes() + corr[:, 1].astype('>i2').tobytes()
    os.makedirs(RAIZ + 'data/soulsbattlegrounds/palcos', exist_ok=True); s = RAIZ + 'data/soulsbattlegrounds/palcos/%s.gz' % nome
    with open(s, 'wb') as o: o.write(gzip.compress(b, 9, mtime=0))
    print(nome, 'raio', q, 'y', y0, y1, int((d != np.searchsorted(usados, 0)).sum()), 'blocos', os.path.getsize(s) // 1024, 'KB; so na previa:', sorted(set(novos)))
