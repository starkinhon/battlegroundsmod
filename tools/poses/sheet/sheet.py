# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
# Animation sheet: cada animacao do mod quadro a quadro (t0, t2, t4...), o boneco em duas vistas (lado e frente),
# sem abrir o jogo. Quadros com problema ficam com borda vermelha e o motivo embaixo.
#
#   python3 tools/poses/sheet/sheet.py                      -> uma sheet por personagem em build/animation-sheets/
#   python3 tools/poses/sheet/sheet.py bills opm db          -> so esses grupos (prefixo antes do primeiro ponto)
#   python3 tools/poses/sheet/sheet.py --anim opm.soco_serio -> so uma animacao
#   python3 tools/poses/sheet/sheet.py --out pasta --passo 1 -> outra pasta, um quadro por tick
#
# Precisa de Pillow (pip install pillow). Tambem escreve indice.md: todas as animacoes da pior pra melhor.
#
# O boneco e montado do jeito que o jogo monta (SkillAnimations.standStill + KeyframeAnimation.apply):
#  - pose de pe (pivos do HumanoidModel), depois cada canal soma: rotacao (-x, -y, +z) graus, posicao (-x, -y, +z) px,
#    escala direta. Ou seja, o arquivo usa os eixos do Blockbench (x e y invertidos, erro do #110) e aqui desinverte
#    igual ao Java;
#  - rotacao na ordem do ModelPart (rotationZYX: X primeiro, depois Y, depois Z), pivo, escala;
#  - interpolacao linear ou catmullrom (Mth.catmullrom) igual ao Java; antes da 1a chave segura a 1a, depois da ultima
#    segura a ultima;
#  - bone Corpo gira o boneco inteiro no quadril (CorpoPose);
#  - no jogo o braco NAO vem junto quando o tronco gira (as partes sao irmas). A sheet desenha exatamente isso, por isso
#    ombro solto aparece aqui igual aparece no jogo.
# "soltar" (skill segurada) e mostrado como se a tecla fosse solta na hora; "segueMira" fica com a mira reta.
import argparse
import json
import math
import os
import sys
from collections import OrderedDict

from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..', '..'))
ANIMS = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'soulsbattlegrounds', 'animations')

# Animacoes que o Stark posou ele mesmo (Blockbench / editor dele). Marcadas na sheet; nunca mexer nelas.
STARK = {'madara.katon', 'gojo.dominio', 'opm.soco_serio'}

# Grupos: prefixo do arquivo -> nome na sheet. "pose.bills.andar" entra no grupo do bills.
GRUPOS = OrderedDict([
    ('aizen', 'Aizen'), ('bills', 'Bills'), ('db', 'Dragon Ball (Goku, Vegeta, Kame...)'), ('voo', 'Voo (Dragon Ball)'),
    ('espada', 'Espada (Kokushibo e espadas)'), ('gojo', 'Gojo'), ('jj', 'Jujutsu (Itadori, Todo, Nanami...)'),
    ('luffy', 'Luffy'), ('madara', 'Madara'), ('makima', 'Makima'), ('nr', 'Naruto'), ('nuvem', 'Nuvem Brincalhona'),
    ('opm', 'Saitama'), ('shig', 'Shigaraki'), ('soco', 'Combate base (soco)'), ('sub', 'Subalmas'), ('sukuna', 'Sukuna'),
])

BONES = ['head', 'body', 'rightarm', 'leftarm', 'rightleg', 'leftleg']
# Pivo de pe (SkillAnimations.standStill) e caixa (x0, y0, z0, largura, altura, fundo) do jogador (braco largo).
QUADRIL = (0.0, 12.0, 0.0)  # pivo do Corpo
PIVO = {'head': (0, 0, 0), 'body': (0, 0, 0), 'rightarm': (-5, 2, 0), 'leftarm': (5, 2, 0),
        'rightleg': (-1.9, 12, 0), 'leftleg': (1.9, 12, 0)}
CAIXA = {'head': (-4, -8, -4, 8, 8, 8), 'body': (-4, 0, -2, 8, 12, 4), 'rightarm': (-3, -2, -2, 4, 12, 4),
         'leftarm': (-1, -2, -2, 4, 12, 4), 'rightleg': (-2, 0, -2, 4, 12, 4), 'leftleg': (-2, 0, -2, 4, 12, 4)}
COR = {'olho': (30, 30, 30), 'head': (196, 160, 122), 'body': (52, 92, 196), 'rightarm': (200, 52, 56), 'leftarm': (222, 142, 40),
       'rightleg': (128, 26, 34), 'leftleg': (182, 112, 30), 'item': (150, 156, 166)}

FUNDO = (235, 235, 229)
FUNDO_STARK = (226, 236, 222)
VERMELHO = (220, 30, 30)
TICK_PX = 1 / 20


# ---------------------------------------------------------------- leitura, igual KeyframeAnimation.load / sample

def load(path):
    root = json.load(open(path, encoding='utf-8'))
    channels = []
    wrist = None
    end = 0.0
    for anim in root['animations']:
        bone = anim['bone'].lower().replace(' ', '').replace('_', '')
        target = {'position': 1, 'scale': 2}.get(anim['target'], 0)
        keys = []
        for k in anim['keyframes']:
            v = k['target']
            keys.append((float(k['timestamp']), float(v[0]), float(v[1]), float(v[2]),
                         k.get('interpolation', 'linear') == 'catmullrom'))
        keys.sort(key=lambda k: k[0])
        if not keys:
            continue
        end = max(end, keys[-1][0])
        if bone == 'item':
            # muita animacao assada tem o canal Item todo em zero: ai nao tem arma girando, nao desenha
            if any(abs(c) > 1e-3 for k in keys for c in k[1:4]):
                wrist = keys
        else:
            channels.append((bone, target, keys))
    length = float(root['length']) if 'length' in root else end
    return {'channels': channels, 'wrist': wrist, 'length': length, 'soltar': root.get('soltar'),
            'segueMira': bool(root.get('segueMira')), 'loop': bool(root.get('loop'))}


def catmullrom(u, a, b, c, d):
    return 0.5 * (2 * b + (c - a) * u + (2 * a - 5 * b + 4 * c - d) * u * u + (3 * b - a - 3 * c + d) * u * u * u)


def sample(keys, t):
    if t <= keys[0][0]:
        return keys[0][1:4]
    last = len(keys) - 1
    if t >= keys[last][0]:
        return keys[last][1:4]
    i = 0
    while i < last - 1 and keys[i + 1][0] <= t:
        i += 1
    a, b = keys[i], keys[i + 1]
    u = (t - a[0]) / max(1e-4, b[0] - a[0])
    if b[4]:
        k0 = keys[max(0, i - 1)]
        k3 = keys[min(last, i + 2)]
        return tuple(catmullrom(u, k0[c], a[c], b[c], k3[c]) for c in (1, 2, 3))
    return tuple(a[c] + (b[c] - a[c]) * u for c in (1, 2, 3))


# ---------------------------------------------------------------- pose e geometria

def pose(anim, seconds):
    parts = {b: {'pos': list(PIVO[b]), 'rot': [0.0, 0.0, 0.0], 'sc': [1.0, 1.0, 1.0]} for b in BONES}
    d = math.pi / 180
    for bone, target, keys in anim['channels']:
        p = parts.get(bone)
        if p is None:
            continue
        v = sample(keys, seconds)
        if target == 2:
            p['sc'] = [v[0], v[1], v[2]]
        elif target == 1:
            p['pos'][0] -= v[0]
            p['pos'][1] -= v[1]
            p['pos'][2] += v[2]
        else:
            p['rot'][0] -= v[0] * d
            p['rot'][1] -= v[1] * d
            p['rot'][2] += v[2] * d
    # Corpo: o boneco inteiro gira/anda em volta do quadril (CorpoPose no Java), mesmos eixos das outras partes
    giro = [0.0, 0.0, 0.0]
    anda = [0.0, 0.0, 0.0]
    tem = False
    for bone, target, keys in anim['channels']:
        if bone != 'corpo' or target == 2:
            continue
        tem = True
        v = sample(keys, seconds)
        if target == 1:
            anda = [-v[0], -v[1], v[2]]
        else:
            giro = [-v[0] * d, -v[1] * d, v[2] * d]
    if tem:
        B = mul(rz(giro[2]), mul(ry(giro[1]), rx(giro[0])))
        for p in parts.values():
            p['M'] = mul(B, rot_of(p))
            w = apply(B, [p['pos'][i] - QUADRIL[i] for i in range(3)])
            p['pos'] = [QUADRIL[i] + w[i] + anda[i] for i in range(3)]
    wrist = None
    if anim['wrist'] is not None:
        w = sample(anim['wrist'], seconds)
        wrist = (w[0] * d, w[1] * d, w[2] * d)
    return parts, wrist


def rx(a):
    c, s = math.cos(a), math.sin(a)
    return ((1, 0, 0), (0, c, -s), (0, s, c))


def ry(a):
    c, s = math.cos(a), math.sin(a)
    return ((c, 0, s), (0, 1, 0), (-s, 0, c))


def rz(a):
    c, s = math.cos(a), math.sin(a)
    return ((c, -s, 0), (s, c, 0), (0, 0, 1))


def mul(a, b):
    return tuple(tuple(sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)) for i in range(3))


def apply(m, v):
    return (m[0][0] * v[0] + m[0][1] * v[1] + m[0][2] * v[2],
            m[1][0] * v[0] + m[1][1] * v[1] + m[1][2] * v[2],
            m[2][0] * v[0] + m[2][1] * v[1] + m[2][2] * v[2])


def transpose(m):
    return tuple(tuple(m[j][i] for j in range(3)) for i in range(3))


def rot_of(p):
    if 'M' in p:  # ja inclui o giro do Corpo
        return p['M']
    # JOML rotationZYX(z, y, x) = Rz * Ry * Rx
    return mul(rz(p['rot'][2]), mul(ry(p['rot'][1]), rx(p['rot'][0])))


def to_world(p, local, r=None):
    r = r or rot_of(p)
    s = p['sc']
    v = apply(r, (local[0] * s[0], local[1] * s[1], local[2] * s[2]))
    return (p['pos'][0] + v[0], p['pos'][1] + v[1], p['pos'][2] + v[2])


def box_corners(bone, p):
    x0, y0, z0, w, h, dd = CAIXA[bone]
    r = rot_of(p)
    return [to_world(p, (x0 + w * i, y0 + h * j, z0 + dd * k), r) for i in (0, 1) for j in (0, 1) for k in (0, 1)]


# faces: indices dos cantos (i, j, k) -> 4*i + 2*j + k
FACES = [(0, 1, 3, 2), (4, 6, 7, 5), (0, 4, 5, 1), (2, 3, 7, 6), (0, 2, 6, 4), (1, 5, 7, 3)]

# Item na mao direita (so quando a animacao gira o item): ItemInHandLayer -> mao, X -90, Y 180, (1, 2, -10)/16; o giro
# do pulso (Item, ZYX) vem por cima. A lamina e um palito de 18 px: aproximado, so pra ver pra onde a arma aponta.
HAND_FIX = mul(rx(-math.pi / 2), ry(math.pi))


def item_box(parts, wrist):
    arm = parts['rightarm']
    hand = mul(rot_of(arm), HAND_FIX)
    turn = mul(rz(wrist[2]), mul(ry(wrist[1]), rx(wrist[0])))
    # parado com o braco solto, a lamina aponta pra frente e um pouco pra cima (como o jogador segura espada)
    rest = apply(transpose(HAND_FIX), (0, -0.5, -0.866))
    d = apply(mul(hand, turn), rest)
    o = to_world(arm, (-1, 10, 0))
    # base ortonormal com o comprimento ao longo de d
    up = (0, 1, 0) if abs(d[1]) < 0.9 else (1, 0, 0)
    a = (d[1] * up[2] - d[2] * up[1], d[2] * up[0] - d[0] * up[2], d[0] * up[1] - d[1] * up[0])
    la = math.sqrt(sum(c * c for c in a))
    a = tuple(c / la for c in a)
    b = (d[1] * a[2] - d[2] * a[1], d[2] * a[0] - d[0] * a[2], d[0] * a[1] - d[1] * a[0])
    corners = []
    for i in (0, 1):
        for j in (0, 1):
            for k in (0, 1):
                L = -3 + 21 * j
                u = -0.6 + 1.2 * i
                w = -0.6 + 1.2 * k
                corners.append(tuple(o[c] + d[c] * L + a[c] * u + b[c] * w for c in range(3)))
    return corners


# ---------------------------------------------------------------- checagens (o que marca o quadro de vermelho)

def inside(pt, box, margem):
    x0, y0, z0, w, h, d = box
    return (x0 + margem < pt[0] < x0 + w - margem and y0 + margem < pt[1] < y0 + h - margem
            and z0 + margem < pt[2] < z0 + d - margem)


def to_local(p, world):
    r = rot_of(p)
    v = (world[0] - p['pos'][0], world[1] - p['pos'][1], world[2] - p['pos'][2])
    v = apply(transpose(r), v)
    s = p['sc']
    return (v[0] / s[0], v[1] / s[1], v[2] / s[2])


def angle_between(r1, r2):
    m = mul(transpose(r1), r2)
    tr = max(-1.0, min(3.0, m[0][0] + m[1][1] + m[2][2]))
    return math.degrees(math.acos(max(-1.0, min(1.0, (tr - 1) / 2))))


MOTIVO = {'volta': 'volta de 360 entre chaves', 'solto': 'parte solta do tronco', 'atravessa': 'braco dentro do tronco', 'chao': 'pe entrando no chao',
          'giro': 'giro > %d gr/tick'}
NOMES = {'head': 'cabeca', 'rightarm': 'br.dir', 'leftarm': 'br.esq', 'rightleg': 'pn.dir', 'leftleg': 'pn.esq',
         'body': 'tronco'}
SOLTO = 4.5       # px entre o pivo da parte e onde ela encaixa no tronco
ATRAVESSA = 1.5   # px de folga dentro do tronco
GIRO = 150.0      # graus por tick numa parte so (golpe de proposito tambem cai aqui: olhar o quadro)
MOTIVO['giro'] = MOTIVO['giro'] % GIRO
CHAO = 3.5        # px do pe abaixo do chao (y 24)


def problems(parts, prev):
    out = []
    body = parts['body']
    rb = rot_of(body)
    for bone in ('head', 'rightarm', 'leftarm', 'rightleg', 'leftleg'):
        anchor = to_world(body, PIVO[bone], rb)
        p = parts[bone]['pos']
        dist = math.dist(anchor, p)
        # so conta quando a parte ficou parada no lugar de pe e o tronco saiu (esqueceu de levar junto). Braco que a
        # animacao move de proposito (canal de posicao, ex.: mao na frente do rosto na Expansao do Gojo) nao conta.
        proprio = math.dist(p, PIVO[bone])
        if dist > SOLTO and proprio < 1.0:
            out.append(('solto', bone, '%s solto %.0fpx' % (NOMES[bone], dist)))
    for bone in ('rightarm', 'leftarm'):
        p = parts[bone]
        x0, y0, z0, w, h, d = CAIXA[bone]
        cx, cz = x0 + w / 2, z0 + d / 2
        for y in (5, 7, 9):
            if inside(to_local(body, to_world(p, (cx, y, cz))), CAIXA['body'], ATRAVESSA):
                out.append(('atravessa', bone, '%s no tronco' % NOMES[bone]))
                break
    low = max(c[1] for b in ('rightleg', 'leftleg') for c in box_corners(b, parts[b]))
    if low > 24 + CHAO:
        out.append(('chao', 'leg', 'pe %.0fpx no chao' % (low - 24)))
    if prev is not None:
        for bone in BONES:
            a = angle_between(rot_of(prev[bone]), rot_of(parts[bone]))
            if a > GIRO:
                out.append(('giro', bone, '%s %.0f gr/tick' % (NOMES[bone], a)))
    return out


# ---------------------------------------------------------------- desenho

VISTAS = (('lado', math.radians(72), math.radians(10)), ('frente', math.radians(18), math.radians(10)))
LUZ = (-0.45, 0.75, 0.5)


def project(v, yaw, pitch):
    # modelo (y pra baixo, -z pra frente) -> tela: x pra direita, y pra cima, z pra quem olha
    x, y, z = v[0], -v[1], -v[2]
    # gira em volta do eixo vertical (yaw) e inclina a camera (pitch)
    c, s = math.cos(yaw), math.sin(yaw)
    x, z = c * x + s * z, -s * x + c * z
    c, s = math.cos(pitch), math.sin(pitch)
    y, z = c * y - s * z, s * y + c * z
    return x, y, z


def draw_figure(img, parts, wrist, cx, cy, escala, yaw, pitch):
    dr = ImageDraw.Draw(img)
    polys = []
    boxes = [(b, box_corners(b, parts[b])) for b in BONES]
    if wrist is not None:
        boxes.append(('item', item_box(parts, wrist)))
    ln = math.sqrt(sum(c * c for c in LUZ))
    luz = tuple(c / ln for c in LUZ)
    for bone, corners in boxes:
        pc = [project(c, yaw, pitch) for c in corners]
        for f in FACES:
            q = [pc[i] for i in f]
            # normal pela regra da mao direita na tela
            ax, ay, az = (q[1][0] - q[0][0], q[1][1] - q[0][1], q[1][2] - q[0][2])
            bx, by, bz = (q[3][0] - q[0][0], q[3][1] - q[0][1], q[3][2] - q[0][2])
            n = (ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx)
            nl = math.sqrt(sum(c * c for c in n)) or 1
            n = (n[0] / nl, n[1] / nl, n[2] / nl)
            depth = sum(p[2] for p in q) / 4
            polys.append((depth, bone, q, n, f is FACES[4] and depth > sum(p[2] for p in pc) / 8))
    polys.sort(key=lambda p: p[0])
    head = parts['head']
    rh = rot_of(head)
    olhos = [[project(to_world(head, (ex + dx, -5 + dy, -4), rh), yaw, pitch) for dx, dy in ((0, 0), (2, 0), (2, 1.6), (0, 1.6))]
             for ex in (-3, 1)]
    for depth, bone, q, n, frente in polys:
        if abs(n[2]) < 1e-6:
            continue
        nz = n if n[2] > 0 else (-n[0], -n[1], -n[2])
        k = 0.5 + 0.5 * max(0.0, nz[0] * luz[0] + nz[1] * luz[1] + nz[2] * luz[2])
        cor = tuple(int(c * k) for c in COR[bone])
        pts = [(cx + p[0] * escala, cy - p[1] * escala) for p in q]
        dr.polygon(pts, fill=cor, outline=(40, 40, 40), width=max(1, int(escala / 3)))
        if bone == 'head' and frente:
            # olhos na face da frente (-z) da cabeca, desenhados junto com ela: mostram pra onde o boneco olha
            for o in olhos:
                dr.polygon([(cx + p[0] * escala, cy - p[1] * escala) for p in o], fill=(30, 30, 30))


def font(size):
    for f in ('DejaVuSans.ttf', '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 'arial.ttf'):
        try:
            return ImageFont.truetype(f, size)
        except OSError:
            continue
    return ImageFont.load_default()


SS = 2            # supersample
CELL_W = 92
CELL_H = 270
POR_LINHA = 20


def ticks_of(anim):
    return max(1, int(math.ceil(anim['length'] * 20 - 1e-6)))


def analisa(anim):
    """Problemas por tick e notas gerais da animacao."""
    n = ticks_of(anim)
    porTick = {}
    prev = None
    pico = 0.0
    total = 0.0
    for t in range(n + 1):
        parts, _ = pose(anim, t / 20)
        porTick[t] = problems(parts, prev)
        if prev is not None:
            for b in ('rightarm', 'leftarm', 'rightleg', 'leftleg', 'body'):
                a = angle_between(rot_of(prev[b]), rot_of(parts[b]))
                pico = max(pico, a)
                total += a
        prev = parts
    return porTick, pico, total


def voltas(anim):
    """Duas chaves seguidas com mais de 180 graus de diferenca num eixo: o jogo interpola o numero, entao a parte da
    uma volta inteira no caminho (ex.: 170 -> -170 gira 340 graus em vez de 20). Quase sempre e erro."""
    out = []
    for bone, target, keys in anim['channels']:
        if target != 0 or bone not in NOMES:
            continue
        for a, b in zip(keys, keys[1:]):
            for c in (1, 2, 3):
                if abs(b[c] - a[c]) > 180:
                    out.append((int(round(b[0] * 20)), ('volta', bone, '%s volta %.0f gr' % (NOMES[bone], b[c] - a[c]))))
                    break
    return out


def render_anim(name, anim, passo, f_small, f_name):
    n = ticks_of(anim)
    frames = list(range(0, n + 1, passo))
    if frames[-1] != n:
        frames.append(n)
    porTick, pico, total = analisa(anim)
    for t, pr in voltas(anim):
        porTick.setdefault(min(t, n), []).append(pr)
    # problema de qualquer tick cai no quadro mostrado logo antes (ou nele)
    marca = {}
    tipos = set()
    for t, probs in porTick.items():
        if not probs:
            continue
        f = max(x for x in frames if x <= t)
        for pr in probs:
            marca.setdefault(f, OrderedDict())[pr[0] + pr[1]] = pr
            tipos.add(pr[0])
    linhas = (len(frames) + POR_LINHA - 1) // POR_LINHA
    cols = min(len(frames), POR_LINHA)
    header = 22
    w = cols * CELL_W
    h = header + linhas * CELL_H
    stark = name in STARK
    img = Image.new('RGB', (w * SS, h * SS), FUNDO_STARK if stark else FUNDO)
    dr = ImageDraw.Draw(img)
    escala = 2.6 * SS
    for i, t in enumerate(frames):
        col, lin = i % POR_LINHA, i // POR_LINHA
        x0 = col * CELL_W * SS
        y0 = (header + lin * CELL_H) * SS
        parts, wrist = pose(anim, t / 20)
        ruim = t in marca
        dr.text((x0 + 3 * SS, y0 + 1 * SS), 't%d' % t, fill=VERMELHO if ruim else (60, 60, 60), font=f_small)
        for v, (nome, yaw, pitch) in enumerate(VISTAS):
            # cada vista num quadrinho proprio: pose deitada ou braco longe nao invade o quadro do lado
            vista = Image.new('RGB', ((CELL_W - 2) * SS, 108 * SS), FUNDO_STARK if stark else FUNDO)
            cy = 96 * SS
            cx = vista.width / 2
            ImageDraw.Draw(vista).line([(5 * SS, cy), (vista.width - 5 * SS, cy)], fill=(120, 120, 120), width=SS)
            draw_figure(vista, parts, wrist, cx, cy - 24 * escala * math.cos(pitch), escala, yaw, pitch)
            img.paste(vista, (x0 + SS, y0 + (16 + v * 110) * SS))
        if ruim:
            dr.rectangle([x0 + SS, y0 + 12 * SS, x0 + (CELL_W - 1) * SS, y0 + (CELL_H - 2) * SS], outline=VERMELHO, width=2 * SS)
            ty = y0 + (CELL_H - 26) * SS
            for txt in [pr[2] for pr in marca[t].values()][:2]:
                dr.text((x0 + 3 * SS, ty), txt, fill=VERMELHO, font=f_small)
                ty += 11 * SS
    info = '%s   len=%.2fs (%d ticks)' % (name, anim['length'], n)
    if anim['soltar'] is not None:
        info += '   soltar=%.2fs' % anim['soltar']
    if anim['segueMira']:
        info += '   segueMira'
    info += '   pico=%.0f graus/tick' % pico
    if stark:
        info += '   [POSE DO STARK - nao mexer]'
    dr.text((4 * SS, 3 * SS), info, fill=(20, 40, 140) if not stark else (20, 110, 30), font=f_name)
    img = img.resize((w, h), Image.LANCZOS)
    quadros_ruins = len(marca)
    return img, {'nome': name, 'len': anim['length'], 'ticks': n, 'ruins': quadros_ruins, 'quadros': len(frames),
                 'pico': pico, 'total': total, 'stark': stark, 'loop': anim['loop'],
                 'motivos': sorted(MOTIVO[x] for x in tipos)}


def grupo_de(name):
    parts = name.split('.')
    if parts[0] == 'pose' and len(parts) > 1:
        return parts[1]
    return parts[0]


def nota(r):
    """0-10: cai com quadro marcado e com golpe sem estalo (pico de giro baixo). Pose parada/andar (pose.*) e
    animacao em loop nao perdem por estalo."""
    if r['stark']:
        return None
    n = 10.0
    n -= min(5.0, 10.0 * r['ruins'] / max(1, r['quadros']))
    if not r['nome'].startswith('pose.') and not r['loop']:
        if r['pico'] < 20:
            n -= 3
            r['motivos'].append('sem estalo (pico < 20 gr/tick)')
        elif r['pico'] < 40:
            n -= 1.5
            r['motivos'].append('estalo fraco (pico < 40 gr/tick)')
    return round(max(0.0, n), 1)


def main():
    ap = argparse.ArgumentParser(description='Gera animation sheets das animacoes do mod.')
    ap.add_argument('grupos', nargs='*', help='prefixos (bills, opm, db...). Vazio = todos')
    ap.add_argument('--anim', action='append', default=[], help='so essa animacao (nome sem .json)')
    ap.add_argument('--out', default=os.path.join(ROOT, 'build', 'animation-sheets'))
    ap.add_argument('--passo', type=int, default=2, help='ticks entre quadros (padrao 2)')
    a = ap.parse_args()

    nomes = sorted(f[:-5] for f in os.listdir(ANIMS) if f.endswith('.json'))
    if a.anim:
        nomes = [n for n in nomes if n in a.anim]
    elif a.grupos:
        nomes = [n for n in nomes if grupo_de(n) in a.grupos]
    if not nomes:
        sys.exit('nenhuma animacao encontrada')
    os.makedirs(a.out, exist_ok=True)
    f_small = font(9 * SS)
    f_name = font(12 * SS)
    por_grupo = OrderedDict()
    for n in nomes:
        por_grupo.setdefault(grupo_de(n), []).append(n)
    resumo = []
    for g, lista in por_grupo.items():
        imgs = []
        for n in lista:
            img, r = render_anim(n, load(os.path.join(ANIMS, n + '.json')), a.passo, f_small, f_name)
            r['grupo'] = g
            resumo.append(r)
            imgs.append(img)
        titulo = 34
        w = max(i.width for i in imgs)
        h = titulo + sum(i.height + 6 for i in imgs)
        sheet = Image.new('RGB', (w, h), (255, 255, 255))
        ImageDraw.Draw(sheet).text((6, 6), '%s - %d animacoes' % (GRUPOS.get(g, g), len(lista)), fill=(0, 0, 0), font=font(20))
        y = titulo
        for i in imgs:
            sheet.paste(i, (0, y))
            y += i.height + 6
        path = os.path.join(a.out, g + '.png')
        # cores chapadas: 256 cores na paleta deixam o arquivo bem menor sem perder nada visivel
        sheet.quantize(256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE).save(path, optimize=True)
        print(path, sheet.size)
    for r in resumo:
        r['nota'] = nota(r)
    resumo.sort(key=lambda r: (r['nota'] is None, r['nota'] if r['nota'] is not None else 0, -r['ruins']))
    with open(os.path.join(a.out, 'indice.md'), 'w', encoding='utf-8') as fp:
        fp.write('# Animacoes, da pior pra melhor\n\n')
        fp.write('Nota 0-10: perde ponto por quadro marcado (ombro/perna solta, braco dentro do tronco, pe no chao, '
                 'giro > %d graus/tick) e por golpe sem estalo (pico de giro baixo). Pose do Stark nao leva nota.\n\n' % GIRO)
        fp.write('| nota | animacao | sheet | duracao | quadros marcados | pico (graus/tick) | motivos |\n|---|---|---|---|---|---|---|\n')
        for r in resumo:
            fp.write('| %s | %s | %s.png | %.2fs | %d/%d | %.0f | %s |\n' % (
                'Stark' if r['nota'] is None else r['nota'], r['nome'], r['grupo'], r['len'], r['ruins'], r['quadros'],
                r['pico'], ', '.join(r['motivos'])))
    print(os.path.join(a.out, 'indice.md'))


if __name__ == '__main__':
    main()
