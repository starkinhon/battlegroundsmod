"""Cola o tronco nas pernas (e os braços nos ombros) de animações JSON do mod.

No jogo as partes do boneco são soltas: o tronco gira no pescoço e os braços giram no próprio ombro sem seguir o
tronco. Quando a animação inclina o tronco, a base dele sai de cima das pernas (buraco) e o braço fica longe do ombro.

Pra cada instante com chave (tronco, pernas, braços):
  - move o tronco até a base dele (pivô + R*(0,12,0)) assentar no meio das pernas; cabeça anda o mesmo tanto;
  - com --bracos, põe o pivô de cada braço no ombro do tronco girado (pivô + R*(+-5,2,0)); sem, os braços só
    andam junto com o tronco.

uso: python3 tools/poses/colar/colar.py nuvem.dash nuvem.combo3 ... [--bracos] [--dir pasta]
"""
import argparse, json, math, os

ANIMS = os.path.join(os.path.dirname(__file__), '..', '..', '..', 'src/main/resources/assets/soulsbattlegrounds/animations')
PIVO = {'Right Arm': (-5, 2, 0), 'Left Arm': (5, 2, 0), 'Right Leg': (-1.9, 12, 0), 'Left Leg': (1.9, 12, 0)}


def gira(r, v):
    """Rotação do jogo (-x, -y, +z em ordem ZYX) aplicada em v, no espaço do modelo."""
    x, y, z = [math.radians(a) for a in (-r[0], -r[1], r[2])]
    a = (v[0], v[1] * math.cos(x) - v[2] * math.sin(x), v[1] * math.sin(x) + v[2] * math.cos(x))
    a = (a[0] * math.cos(y) + a[2] * math.sin(y), a[1], -a[0] * math.sin(y) + a[2] * math.cos(y))
    return (a[0] * math.cos(z) - a[1] * math.sin(z), a[0] * math.sin(z) + a[1] * math.cos(z), a[2])


def amostra(ks, t):
    if not ks:
        return [0, 0, 0]
    if t <= ks[0]['timestamp']:
        return list(ks[0]['target'])
    for a, b in zip(ks, ks[1:]):
        if t <= b['timestamp']:
            u = (t - a['timestamp']) / (b['timestamp'] - a['timestamp']) if b['timestamp'] > a['timestamp'] else 1
            return [p + (q - p) * u for p, q in zip(a['target'], b['target'])]
    return list(ks[-1]['target'])


def modelo(b, p):  # posição do arquivo -> pivô no modelo
    q = PIVO.get(b, (0, 0, 0))
    return (q[0] - p[0], q[1] - p[1], q[2] + p[2])


def arquivo(b, m):  # pivô no modelo -> posição do arquivo
    q = PIVO.get(b, (0, 0, 0))
    return [round(q[0] - m[0], 3), round(q[1] - m[1], 3), round(m[2] - q[2], 3)]


def colar(d, bracos):
    ch = {(a['bone'], a['target']): a for a in d['animations']}
    ks = lambda b, t: ch[(b, t)]['keyframes'] if (b, t) in ch else []
    usa = ('Body', 'Right Leg', 'Left Leg') + (('Right Arm', 'Left Arm') if bracos else ())
    ts = sorted({round(k['timestamp'], 4) for b in usa for t in ('rotation', 'position') for k in ks(b, t)})
    novo = {b: [] for b in ('Body', 'Head', 'Right Arm', 'Left Arm')}
    for t in ts:
        r = amostra(ks('Body', 'rotation'), t)
        tp = modelo('Body', amostra(ks('Body', 'position'), t))
        base = gira(r, (0, 12, 0))
        pr, pl = modelo('Right Leg', amostra(ks('Right Leg', 'position'), t)), modelo('Left Leg', amostra(ks('Left Leg', 'position'), t))
        meio = [(pr[i] + pl[i]) / 2 for i in range(3)]
        dm = [meio[i] - (tp[i] + base[i]) for i in range(3)]
        nt = [tp[i] + dm[i] for i in range(3)]
        for b in novo:
            if bracos and b in ('Right Arm', 'Left Arm'):
                o = gira(r, PIVO[b])
                m = [nt[i] + o[i] for i in range(3)]
            else:
                m0 = modelo(b, amostra(ks(b, 'position'), t))
                m = [m0[i] + dm[i] for i in range(3)]
            novo[b].append({'timestamp': t, 'target': arquivo(b, m), 'interpolation': 'linear'})
    for b, k in novo.items():
        if (b, 'position') in ch:
            ch[(b, 'position')]['keyframes'] = k
        else:
            d['animations'].append({'bone': b, 'target': 'position', 'keyframes': k})
    return d


if __name__ == '__main__':
    ap = argparse.ArgumentParser()
    ap.add_argument('anims', nargs='+')
    ap.add_argument('--bracos', action='store_true')
    ap.add_argument('--dir', default=ANIMS)
    a = ap.parse_args()
    for n in a.anims:
        f = os.path.join(a.dir, n + '.json')
        d = colar(json.load(open(f)), a.bracos)
        json.dump(d, open(f, 'w'), separators=(',', ':'))
        print('colado', n)
