"""The Leaf Village still standing, where the Gauntlet fights Pain (challenge/GauntletLuta, id "vila"): the crater of Pain's own arena
filled and built over by vila.js, as in the approved cutscenes. Not in the preview's list: run `python3 tools/arenas/arena_vila.py`
(needs node) and it writes the .bin, the line in arenas.json and the biome."""
import gzip, json, os, struct, subprocess
import modexport
HERE = os.path.dirname(os.path.abspath(__file__)); RES = os.path.join(HERE, '../../src/main/resources')
FLOOR = 17      # the village's streets, in the crater's heights
LOW = -26       # nothing of the crater's deep stone is ever reached

def read(aid):
    d = gzip.open(f'{RES}/data/soulsbattlegrounds/souls_arenas/{aid}.bin').read(); o = 4; pal = []; out = []
    n, = struct.unpack_from('>i', d, o); o += 4
    for _ in range(n):
        k, = struct.unpack_from('>H', d, o); pal.append(d[o + 2:o + 2 + k].decode()); o += 2 + k
    n, = struct.unpack_from('>i', d, o); o += 4
    for _ in range(n):
        x, z, r = struct.unpack_from('>hhh', d, o); o += 6
        for _ in range(r):
            y, q, p = struct.unpack_from('>hhh', d, o); o += 6
            out += [(x, y + i, z, pal[p]) for i in range(q)]
    return out

STATE = {'grass_block': '[snowy=false]', 'oak_log': '[axis=y]', 'spruce_log': '[axis=y]', 'stripped_oak_log': '[axis=y]'}
class V: pass
if __name__ == '__main__':
    base = [b for b in read('pain') if 'fire[' not in b[3]]
    js = subprocess.run(['node', HERE + '/arena_vila.js'], input=json.dumps(base), capture_output=True, text=True, check=True).stdout
    v = V(); v.b = {}
    for x, y, z, s in json.loads(js):
        y -= FLOOR
        if y < LOW: continue
        if '[' not in s:
            n = s.split(':')[1]; s += '[persistent=true]' if n.startswith('folhas') else STATE.get(n, '')
        v.b[x, y, z] = s
    # a floor of bedrock where the deep stone was cut
    for (x, y, z) in [k for k in v.b if k[1] == LOW]: v.b[x, y, z] = 'minecraft:bedrock'
    modexport.export(RES, 'vila', v, dict(R=110, altura=90, jogador=[0, 0, 24], desafiante=[0, 0, -20], neblina=[170, 460], ceu=['#6fb4ec', '#cfe6f4'],
        tints=dict(grass=[122, 178, 78], foliage=[104, 160, 62], water=[63, 118, 228]), nome='Vila da Folha'))
    print(len(v.b), 'blocks', min(k[1] for k in v.b), max(k[1] for k in v.b), os.path.getsize(f'{RES}/data/soulsbattlegrounds/souls_arenas/vila.bin') // 1024, 'KB')
    t = {}
    for (x, y, z) in v.b: t[x, z] = max(t.get((x, z), -99), y)
    r = [(x, z) for x in range(-99, 100) for z in range(-99, 100) if x * x + z * z < 9800]
    print('free floor %.0f%%' % (100 * sum(t.get(c, 0) <= 0 for c in r) / len(r)))
