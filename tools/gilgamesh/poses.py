# Poses do Gilgamesh chefe entre os golpes (client/StancePoses), 24/12:
#   gilgamesh        testando ou irritado: bracos cruzados, de lado, peso numa perna; anda sem descruzar
#   gilgamesh_cruel  perdeu a paciencia: bracos soltos e abertos, pernas afastadas, tronco a frente
# Rodar na raiz do repo: python3 tools/gilgamesh/poses.py   Graus e pixels, como em pose.madara.*.json (cabeca fica livre).
import json, math, os
OUT = 'src/main/resources/assets/soulsbattlegrounds/animations'
N = 24
S = lambda k, f=0: math.sin(2 * math.pi * (k + f))


def corpo(yaw, pitch, breath=0, bob=0):
    """rotacao do tronco e onde vao os ombros quando ele gira"""
    a = math.radians(yaw)
    x, z = 5 * (1 - math.cos(a)), -5 * math.sin(a)
    return [pitch, yaw, 0], [0, bob, .2], [x, bob + breath, z + .2], [-x, bob + breath, -z + .2]


def cruzado(yaw):
    # os bracos ja nascem virados com o tronco
    return [25, -9 + (yaw + 7), -68], [6, 9 + (yaw + 7), 58]


def parado(k):
    b = .25 * (S(k) + 1) / 2
    yaw = -14
    rot, pos, rp, lp = corpo(yaw, 1, b, 0)
    r, l = cruzado(yaw)
    return dict(body=(rot, pos), r=(r, rp), l=(l, lp), rl=([-7, 0, 7], [0, 0, 0]), ll=([9, -8, -5], [0, 0, 0]))


def anda(k, passo=26):
    yaw = -6 * math.cos(2 * math.pi * k)
    bob = .3 - .8 * abs(math.cos(2 * math.pi * k))
    rot, pos, rp, lp = corpo(yaw, -1, 0, bob)
    r, l = cruzado(yaw - 7)
    c = math.cos(2 * math.pi * k)
    return dict(body=(rot, pos), r=(r, rp), l=(l, lp), rl=([passo * c, 0, 2], [0, bob, 0]), ll=([-passo * c, 0, -2], [0, bob, 0]))


def parado_c(k):
    b = .35 * (S(k) + 1) / 2
    rot, pos, rp, lp = corpo(6, 4, b, 0)
    d = 2 * S(k)
    return dict(body=(rot, pos), r=([10, 0, 24 + d], rp), l=([-6, 0, -24 - d], lp), rl=([10, 6, 9], [0, 0, 0]), ll=([-10, -6, -9], [0, 0, 0]))


def anda_c(k, passo=30, braco=18):
    c = math.cos(2 * math.pi * k)
    bob = .3 - .8 * abs(c)
    rot, pos, rp, lp = corpo(5 * c, 6, 0, bob)
    return dict(body=(rot, pos), r=([-braco * c, 0, 20], rp), l=([braco * c, 0, -20], lp), rl=([passo * c, 0, 3], [0, bob, 0]),
                ll=([-passo * c, 0, -3], [0, bob, 0]))


def grava(nome, seg, f):
    bones = {'body': 'Body', 'r': 'Right Arm', 'l': 'Left Arm', 'rl': 'Right Leg', 'll': 'Left Leg'}
    q = [f(i / N) for i in range(N + 1)]
    anims = []
    for b, bone in bones.items():
        for j, alvo in enumerate(('rotation', 'position')):
            anims.append(dict(bone=bone, target=alvo, keyframes=[dict(timestamp=round(seg * i / N, 4), target=[round(v, 3) for v in p[b][j]],
                                                                      interpolation='linear') for i, p in enumerate(q)]))
    with open(os.path.join(OUT, f'pose.{nome}.json'), 'w') as o:
        json.dump(dict(length=seg, animations=anims), o, separators=(',', ':'))


def dur(estado):
    return json.load(open(os.path.join(OUT, f'pose.madara.{estado}.json')))['length']


grava('gilgamesh.parado', 3.5, parado)
grava('gilgamesh.andar', dur('andar'), anda)
grava('gilgamesh.correr', dur('correr'), lambda k: anda(k, 36))
grava('gilgamesh_cruel.parado', 2.6, parado_c)
grava('gilgamesh_cruel.andar', dur('andar'), anda_c)
grava('gilgamesh_cruel.correr', dur('correr'), lambda k: anda_c(k, 42, 30))
