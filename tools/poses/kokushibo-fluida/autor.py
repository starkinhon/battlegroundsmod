# Kokushibo: animações novas no estilo pose-chave (regras em /mnt/project-files/skillanimation.md).
# As POSES vêm das animações atuais (Gemini, aprovadas 21/11): cada pose-chave é a pose inteira da atual num instante.
# O que muda é o TEMPO: preparo já no tick 0, estalo de 1 tick no tick do corte (MoonForms), passa do ponto e assenta,
# segura o impacto, volta em 6 ticks linear. Mais o canal Corpo (peso) e o smear de 1 tick no braço da espada.
# Gera src/main/resources/assets/soulsbattlegrounds/animations/espada.lua_forma_N.json (lendo as fluidas desta pasta).
import json, math, os
import fonte
D = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.normpath(f'{D}/../../../src/main/resources/assets/soulsbattlegrounds/animations')
BONES = fonte.BONES  # Body Head Right Arm Left Arm Right Leg Left Leg Item

def alt_file(r):   # outra solução ZYX da mesma rotação, nos eixos do arquivo (jogo aplica -x,-y,z)
    return [r[0] - 180, -180 - r[1], r[2] + 180]
def alt_raw(r):    # Item: graus crus, Z Y X
    return [r[0] + 180, 180 - r[1], r[2] + 180]
def near(v, ref): return v + 360 * round((ref - v) / 360)
def closest(r, ref, item):
    best, bd = None, 1e9
    for s in (r, alt_raw(r) if item else alt_file(r)):
        u = [near(s[i], ref[i]) for i in range(3)]
        d = sum(abs(u[i] - ref[i]) for i in range(3))
        if d < bd: best, bd = u, d
    return best

def copy(P): return {b: {k: list(v) for k, v in P[b].items()} for b in P}

def over(prev, snap, deg=8):
    # passa do ponto: continua o caminho do estalo uns graus (o maior giro do braço da espada vira 'deg')
    m = max(max(abs(snap[b]['r'][i] - prev[b]['r'][i]) for i in range(3)) for b in ('Right Arm', 'Body', 'Left Arm'))
    f = deg / m if m > 1e-3 else 0
    out = copy(snap)
    for b in snap:
        for k in ('r', 'p'):
            out[b][k] = [snap[b][k][i] + (snap[b][k][i] - prev[b][k][i]) * f for i in range(3)]
    return out

def arcos(keys, L):
    # Entre duas poses da animação atual, o caminho segue o arco original (amostrado de novo, comprimido no tempo novo):
    # sem isso a interpolação linear de ângulos pode levar a espada por outro caminho (por cima da cabeça) no estalo.
    # Estalo de 1 tick ganha 4 sub-chaves; transições mais longas, 1 por tick.
    out = []
    for i, (tick, src, op) in enumerate(keys):
        if i:
            t0, s0, o0 = keys[i - 1]
            a = L if s0 == 'fim' else s0
            b = L if src == 'fim' else src
            if isinstance(a, (int, float)) and isinstance(b, (int, float)) and b - a > 1e-6:  # só pra frente no tempo da atual (voltar no tempo passaria por outras poses)
                n = 4 if tick - t0 == 1 else tick - t0
                c0, c1 = (o0 or {}).get('corpo', [0, 0, 0]), (op or {}).get('corpo', [0, 0, 0])
                for k in range(1, n):
                    u = k / n
                    out.append((t0 + (tick - t0) * u, a + (b - a) * u, {'corpo': [c0[j] + (c1[j] - c0[j]) * u for j in range(3)], 'sub': True}))
        out.append((tick, src, op))
    return out

def build(form, keys, extra=None):
    """keys: lista de (tick, fonte, opções). fonte = segundos da animação atual, ou 'over' (passa do ponto do estalo
    anterior), ou 'fim' (pose final da atual). opções: corpo=[x,y,z], smear=True, mexe={osso: [dx,dy,dz]}."""
    L, tr = fonte.load(form)
    keys = arcos(keys, L)
    poses = []
    for i, (tick, src, op) in enumerate(keys):
        op = op or {}
        if src == 'over':
            P = over(poses[-2][1], poses[-1][1], op.get('deg', 8))  # poses[-2] é a última sub-chave do arco: segue a direção do golpe
        else:
            P = fonte.pose(tr, L if src == 'fim' else src)
        P = copy(P)
        for b, d in op.get('mexe', {}).items():
            P[b]['r'] = [P[b]['r'][j] + d[j] for j in range(3)]
        P['Corpo'] = {'r': list(op.get('corpo', [0, 0, 0])), 'p': list(op.get('corpoPos', [0, 0, 0])), 's': [1, 1, 1]}
        if op.get('smear'):
            P['Right Arm']['s'] = [1, op['smear'] if op['smear'] is not True else 1.2, 1]
        for b in P:
            P[b]['r'] = [round(v, 2) for v in P[b]['r']]
        poses.append((tick, P))
    # cada chave escolhe a rotação equivalente mais perto da anterior (a volta não dá cambalhota)
    for i in range(1, len(poses)):
        for b in poses[i][1]:
            poses[i][1][b]['r'] = [round(v, 2) for v in closest(poses[i][1][b]['r'], poses[i - 1][1][b]['r'], b == 'Item')]
    length = poses[-1][0] / 20
    anims = []
    for b in ['Corpo'] + BONES:
        chans = [('rotation', 'r')] if b == 'Item' else [('rotation', 'r'), ('position', 'p')]
        if b == 'Right Arm' or b == 'Corpo':
            chans.append(('scale', 's'))
        for name, k in chans:
            kf = [{'timestamp': round(t / 20, 4), 'target': [round(v, 3) for v in P[b][k]], 'interpolation': 'linear'} for t, P in poses]
            if name == 'scale' and all(x['target'] == [1, 1, 1] for x in kf): continue
            if name == 'position' and b == 'Corpo' and all(x['target'] == [0, 0, 0] for x in kf): continue
            anims.append({'bone': b, 'target': name, 'keyframes': kf})
    out = {'length': length, 'animations': anims}
    if extra: out.update(extra)
    json.dump(out, open(f'{OUT}/espada.lua_forma_{form}.json', 'w'), separators=(',', ':'))
    return out

FWD = [-4, 0, 0]   # corpo vai pra frente no corte
F = {}

# 1ª Yoru no Miya (Z): saque. Corte acerta no tick 4 (YoruNoMiya.HIT_DELAY).
F[1] = [(0, .13, {}), (3, .13, {'corpo': [2, 0, 0]}),
        (4, .24, {'smear': True, 'corpo': [-5, 0, 0]}), (5, 'over', {'corpo': [-6, 0, 0]}), (7, .24, {'corpo': [-4, 0, 0]}),
        (13, .24, {'corpo': [-4, 0, 0]}), (16, .68, {}), (19, .9, {}), (20, 'fim', {})]
# 2ª (X): pula (vy 0,62) e corta 3 vezes no ar: cortes nascem 0,14 / 0,27 / 0,40 s -> ticks 3, 6, 8. Pousa ~t16.
F[2] = [(0, 0, {}), (2, 0, {'corpo': [3, 0, 0]}),
        (3, .16, {'smear': True}), (5, .16, {}), (6, .28, {'smear': True}), (7, .28, {}),
        (8, .42, {'smear': True, 'corpo': [-4, 0, 0]}), (9, 'over', {'corpo': [-5, 0, 0]}), (11, .42, {'corpo': [-3, 0, 0]}),
        (12, .58, {}), (15, .64, {}), (16, .82, {'corpo': [-6, 0, 0]}), (18, .82, {'corpo': [-2, 0, 0]}), (21, 'fim', {})]
# 3ª (C): dois cortes gigantes. Corte 1 nasce 0,12 s (t3), corte 2 nasce 0,40 s (t8).
F[3] = [(0, 0, {}), (2, .07, {'corpo': [2, 0, 0]}),
        (3, .16, {'smear': True, 'corpo': FWD}), (4, 'over', {'corpo': [-5, 0, 0]}), (5, .16, {'corpo': [-3, 0, 0]}),
        (7, .24, {'corpo': [1, 0, 0]}),
        (8, .34, {'smear': True, 'corpo': [-5, 0, 0]}), (9, 'over', {'corpo': [-6, 0, 0]}), (11, .34, {'corpo': [-4, 0, 0]}),
        (17, .34, {'corpo': [-4, 0, 0]}), (23, 'fim', {})]
# 5ª (B): não balança a espada. Lâmina parada na frente enquanto as 7 espirais nascem (0,10 a 2,75 s).
F[5] = [(0, 0, {}), (2, .14, {'corpo': [3, 0, 0]}), (3, 'over', {'corpo': [4, 0, 0], 'deg': 5}), (5, .14, {'corpo': [3, 0, 0]}),
        (48, .14, {'corpo': [3, 0, 0]}), (54, 'fim', {})]
# 6ª (V): 6 cortes curvos sem parar (0,06 a 0,56 s): uma pose por tick, ida e volta.
SEQ6 = [.09, .13, .17, .21, .25, .29, .33, .37, .415, .46, .51, .56]
F[6] = [(0, 0, {})] + [(1 + i, s, {'smear': True} if i % 2 else {}) for i, s in enumerate(SEQ6)] + \
       [(13, 'over', {'corpo': [-4, 0, 0]}), (15, .56, {'corpo': [-2, 0, 0]}), (22, .56, {'corpo': [-2, 0, 0]}), (28, 'fim', {})]
# 7ª (Z desperta): um golpe só, anel nasce 0,10 s (t2) e as 15 ondas correm o chão por 2 s.
F[7] = [(0, .07, {}), (1, .07, {'corpo': [2, 0, 0]}),
        (2, .20, {'smear': True, 'corpo': [-5, 0, 0]}), (3, 'over', {'corpo': [-6, 0, 0]}), (5, .20, {'corpo': [-4, 0, 0]}),
        (20, .20, {'corpo': [-4, 0, 0]}), (26, 'fim', {})]
# 8ª (X desperta): varredura de 300 graus, nasce 0,10 s e corre 0,5 s (rápida no começo).
F[8] = [(0, .10, {}), (2, .10, {'corpo': [2, 0, 0]}),
        (3, .21, {'smear': True, 'corpo': [-3, 0, 0]}), (5, .35, {'corpo': [-5, 0, 0]}), (6, 'over', {'corpo': [-6, 0, 0]}),
        (8, .35, {'corpo': [-4, 0, 0]}), (20, .35, {'corpo': [-4, 0, 0]}), (26, 'fim', {})]
# 9ª (C desperta): chuva de 26 garras do t2 ao t28. Cinco cortes de cima pra baixo, um a cada 5 ticks.
UP9, DN9 = [.14, .34, .56, .34, .56], [.24, .46, .68, .46, .68]
k9 = [(0, .14, {})]
for i in range(5):
    c = 3 + i * 5
    if i: k9.append((c - 1, UP9[i], {'corpo': [2, 0, 0]}))
    k9 += [(c, DN9[i], {'smear': True, 'corpo': [-5, 0, 0]}), (c + 1, 'over', {'corpo': [-6, 0, 0], 'deg': 6}), (c + 2, DN9[i], {'corpo': [-4, 0, 0]})]
k9 += [(30, .68, {'corpo': [-4, 0, 0]}), (36, 'fim', {})]
F[9] = k9
# 10ª (B desperta): círculo na frente lançando as 3 serras (nascem 0,08 / 0,15 / 0,22 s: t2, t3, t4).
F[10] = [(0, 0, {}), (1, 0, {'corpo': [2, 0, 0]}), (2, .11, {'corpo': [-2, 0, 0]}), (3, .22, {'corpo': [-3, 0, 0]}),
         (4, .34, {'smear': True, 'corpo': [-5, 0, 0]}), (5, 'over', {'corpo': [-6, 0, 0]}), (7, .34, {'corpo': [-4, 0, 0]}),
         (20, .34, {'corpo': [-4, 0, 0]}), (26, 'fim', {})]
# 14ª (V desperta): abre a espada no t2 e segura; 6 ondas nascem 0,10 + 0,30k s (t2, 8, 14, 20, 26, 32): firma a pose em cada.
k14 = [(0, 0, {}), (1, 0, {'corpo': [-2, 0, 0]}), (2, .34, {'smear': True, 'corpo': [4, 0, 0]}), (3, 'over', {'corpo': [5, 0, 0]}),
       (5, .34, {'corpo': [3, 0, 0]})]
for w in (8, 14, 20, 26, 32):
    k14 += [(w - 1, .34, {'corpo': [3, 0, 0]}), (w, .34, {'corpo': [5, 0, 0], 'mexe': {'Right Arm': [0, 0, 4], 'Left Arm': [0, 0, -4]}}),
            (w + 2, .34, {'corpo': [3, 0, 0]})]
k14 += [(38, .34, {'corpo': [3, 0, 0]}), (44, 'fim', {})]
F[14] = k14
# 16ª (Shift+V desperta): espada lá em cima, um golpe só pra frente; os 6 arcos nascem 0,16 a 0,40 s (t3 a t8) e caem.
F[16] = [(0, .12, {}), (2, .12, {'corpo': [4, 0, 0]}),
         (3, .29, {'smear': 1.25, 'corpo': [-6, 0, 0]}), (4, 'over', {'corpo': [-7, 0, 0], 'deg': 10}), (6, .29, {'corpo': [-5, 0, 0]}),
         (30, .29, {'corpo': [-5, 0, 0]}), (36, 'fim', {})]

EVENTOS = {1: [4], 2: [3, 6, 8], 3: [3, 8], 5: [2], 6: list(range(1, 12)), 7: [2], 8: [2], 9: [3, 8, 13, 18, 23], 10: [2, 3, 4],
           14: [2, 8, 14, 20, 26, 32], 16: [3]}

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    for f, ks in F.items():
        o = build(f, ks)
        print(f, 'len', o['length'], 'poses', len(ks), 'chaves com sub', len(o['animations'][0]['keyframes']))
