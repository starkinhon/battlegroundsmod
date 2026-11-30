# Lê as animações atuais (espada.lua_forma_N.json, eixos do jogo) e amostra a pose inteira num instante, igual KeyframeAnimation.
import json, os
D = os.path.dirname(os.path.abspath(__file__))
BONES = ['Body', 'Head', 'Right Arm', 'Left Arm', 'Right Leg', 'Left Leg', 'Item']
def cr(u, a, b, c, d): return 0.5*(2*b+(c-a)*u+(2*a-5*b+4*c-d)*u*u+(3*b-a-3*c+d)*u*u*u)
def samp(keys, t):
    if t <= keys[0][0]: return list(keys[0][1])
    L = len(keys)-1
    if t >= keys[L][0]: return list(keys[L][1])
    i = 0
    while i < L-1 and keys[i+1][0] <= t: i += 1
    a, b = keys[i], keys[i+1]; u = (t-a[0])/max(1e-4, b[0]-a[0])
    if b[2]:
        p, q = keys[max(0, i-1)][1], keys[min(L, i+2)][1]
        return [cr(u, p[c], a[1][c], b[1][c], q[c]) for c in range(3)]
    return [a[1][c]+(b[1][c]-a[1][c])*u for c in range(3)]
def load(form):
    d = json.load(open(f'{D}/espada.lua_forma_{form}.json'))  # as fluidas guardadas nesta pasta
    tr = {}
    for ch in d['animations']:
        ks = sorted((k['timestamp'], k['target'], k['interpolation'] == 'catmullrom') for k in ch['keyframes'])
        tr.setdefault(ch['bone'], {})[ch['target']] = ks
    return d['length'], tr
def pose(tr, t):
    out = {}
    for b in BONES:
        c = tr.get(b, {})
        out[b] = {'r': samp(c['rotation'], t) if 'rotation' in c else [0, 0, 0],
                  'p': samp(c['position'], t) if 'position' in c else [0, 0, 0],
                  's': samp(c['scale'], t) if 'scale' in c else [1, 1, 1]}
    return out
if __name__ == '__main__':
    import sys
    f = int(sys.argv[1]); L, tr = load(f)
    for t in map(float, sys.argv[2:]):
        P = pose(tr, t); print('t=%.3f' % t, ' '.join('%s r%s p%s' % (b[:5], [round(v) for v in P[b]['r']], [round(v, 1) for v in P[b]['p']]) for b in BONES))
