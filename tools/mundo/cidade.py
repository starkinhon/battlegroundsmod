"""The mod's own cities for the preview: compiles the generators (they need nothing of the game), runs them and names their blocks as the
features do, so that what the page shows is what the world builds. cidade.pecas('shibuya' | 'colonia', seed, half) -> xyz, names (None = carved)"""
import os, re, subprocess, tempfile
import numpy as np
A = os.path.dirname(os.path.abspath(__file__)); J = os.path.join(A, '../../src/main/java/com/starkinhon/battlegroundsmod/'); S = 'soulsbattlegrounds:'
def _nomes(qual):
    gen = {'shibuya': 'Shibuya', 'colonia': 'Colonia'}[qual]; g = open(J + 'world/%sGen.java' % gen).read(); f = open(J + 'world/%sFeature.java' % gen).read(); b = open(J + 'JujutsuBlocks.java').read() + open(J + 'ModBlocks.java').read()
    num = {}
    for d in re.findall(r'static final (?:int|byte) ([^;]*);', g):
        for n, v in re.findall(r'(\w+) = (-?\d+)', d): num[n] = int(v)
    ids = {n: S + v for n, v in re.findall(r'(\w+) =\s*(?:\w+\()?[^;]*?"(\w+)"', b)}; lst = {n: [ids[q.strip()] for q in v.split(',')] for n, v in re.findall(r'List<DeferredBlock<Block>> (\w+) = List\.of\(([^)]*)\)', b)}; out = {}
    for ks, v in re.findall(r'case ([^:;]*?) -> ([^;]*);', f[f.index('static BlockState block(int'):]):
        m = re.search(r'(Blocks|JujutsuBlocks|ModBlocks)\.(\w+)', v); n = 'minecraft:' + m[2].lower() if m[1] == 'Blocks' else ids[m[2]]
        for k in ks.split(','): k = k.strip().split('.')[-1]; k in num and out.__setitem__(num[k], n)
    if qual == 'shibuya':
        for a, l in (('WALL0', 'FACADES'), ('GLASS0', 'TOWER_GLASSES'), ('AWNING0', 'AWNINGS'), ('SIGN0', 'SIGNS'), ('VEND0', 'VENDINGS')):
            for i, n in enumerate(lst[l]): out[num[a] + i] = n
        d = ('north', 'east', 'south', 'west')
        for i in range(4): out[num['SIGNAL'] + i] = S + 'caixa_de_semaforo[facing=%s]' % d[i]; out[num['LAMP_HEAD'] + i] = S + 'luminaria_de_rua[facing=%s]' % d[i]
        for i in range(16): out[num['ARM'] + i] = S + 'poste_de_rua'
    return out, num

def pecas(qual, seed, half):
    out, num = _nomes(qual); t = tempfile.mkdtemp(); W = [J + 'world/%s.java' % n for n in ('DesertGen', 'JjkGen', 'NarutoStructGen', 'LeafTreeGen', 'TemploGen', 'CrownGen', 'ShibuyaGen', 'ColoniaGen')]; env = {k: v for k, v in os.environ.items() if k != 'JAVA_TOOL_OPTIONS'}
    subprocess.run(['javac', '-nowarn', '-d', t, A + '/cidade/Cidade.java', *W], check=True, env=env); subprocess.run(['java', '-cp', t, 'com.starkinhon.battlegroundsmod.world.Cidade', qual, str(seed), str(half), t + '/o'], check=True, env=env)
    p = np.fromfile(t + '/o', '>i4').reshape(-1, 4); q = p[:, 3]
    def nome(v):
        if v in (num.get('CARVE', 100 if qual == 'colonia' else -1), 0): return None
        if qual == 'shibuya':
            if v & num['LIT']: return S + ('janela_acesa_fria' if v & num['COOL'] else 'janela_acesa_quente')
            v &= 255
        return out.get(v, 'minecraft:stone')
    return p[:, :3], {int(v): nome(int(v)) for v in np.unique(q)}, q
