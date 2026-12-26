# Tres acoes no esqueleto, em poses-chave: parado (asas fechadas), ruge (abre tudo) e voo (batida em ciclo). Depois assa pro formato do mod.
import bpy, math, json, struct
import numpy as np
from mathutils import Matrix, Quaternion, Euler, Vector
from bpy_extras.anim_utils import action_get_channelbag_for_slot
D = 'S:/Souls/kaisel-3d-demo/'; bpy.ops.wm.open_mainfile(filepath=D + 'saida/kaisel_novo.blend')
J = json.load(open(D + 'saida/novo.json')); BN = J['BN']; POS = {k: np.array(v) for k, v in J['pos'].items()}; PAI = J['pai']; FPS = 30
for _a in list(bpy.data.actions): bpy.data.actions.remove(_a)
for _o in [o for o in bpy.data.objects if o.type == 'EMPTY']: bpy.data.objects.remove(_o)
S = bpy.context.scene; S.render.fps = FPS; oa = bpy.data.objects['Kaisel']; ob = oa.data.bones; pb = oa.pose.bones
C = Matrix(((1, 0, 0), (0, 0, -1), (0, 1, 0))); Ci = C.transposed()  # mod -> blender
rad = math.radians; sin = math.sin; cos = math.cos; pi = math.pi
def ss(a, b, x): t = min(1, max(0, (x - a) / (b - a))); return t * t * (3 - 2 * t)
def R(x=0, y=0, z=0): return Euler((rad(x), rad(y), rad(z)), 'YXZ').to_matrix() if False else Matrix.Rotation(rad(y), 3, 'Y') @ Matrix.Rotation(rad(x), 3, 'X') @ Matrix.Rotation(rad(z), 3, 'Z')
for b in pb: b.rotation_mode = 'QUATERNION'
def lado(p, n, e, dir=1):  # par espelhado
    x, y, z = e[:3]
    if len(e) > 3:  # asa fechada: dobra no plano da asa e so depois tomba pro lado do corpo
        for l, s in (('E', 1), ('D', -1)): p[n + l] = Matrix.Rotation(rad(s * z), 3, 'Z') @ Matrix.Rotation(rad(s * y), 3, 'Y') @ Matrix.Rotation(rad(x), 3, 'X')
        return
    p[n + 'E'] = R(x, y, z); p[n + 'D'] = R(x, -y, -z)
def fk(p, desl):
    G = {}
    for n in BN:
        q = PAI[n]; r = p.get(n, Matrix.Identity(3))
        if q is None: G[n] = (r, POS[n] + desl)
        else: A, o = G[q]; G[n] = (A @ r, np.array(A @ Vector(POS[n] - POS[q])) + o)
    return G
def perna(p, desl, alvo, l, pef):  # duas juntas no plano de lado, tornozelo num ponto fixo
    A, o = fk({k: v for k, v in p.items() if k[:3] not in ('cox', 'can', 'tar') and k not in ('peE', 'peD')}, desl)['pelve']; h = np.array(A @ Vector(POS['cox' + l] - POS['pelve'])) + o
    a, b = (POS['can' + l] - POS['cox' + l])[1:], (POS['tar' + l] - POS['can' + l])[1:]; L1, L2 = np.hypot(*a), np.hypot(*b); d = (alvo - h)[1:]; L = min(max(np.hypot(*d), .3), L1 + L2 - .02)
    base = math.atan2(d[1], d[0]); k1 = math.acos((L1 ** 2 + L * L - L2 ** 2) / (2 * L1 * L)); ang = base - k1; q = np.array([cos(ang), sin(ang)]) * L1
    # joelho pra frente (+z)
    ang2 = base + k1; q2 = np.array([cos(ang2), sin(ang2)]) * L1; k = q if q[1] > q2[1] else q2
    t1 = math.atan2(k[1], k[0]) - math.atan2(a[1], a[0]); e = d / np.hypot(*d) * L - k; t2 = math.atan2(e[1], e[0]) - math.atan2(b[1], b[0])
    X = lambda t: Matrix.Rotation(t, 3, 'X'); p['cox' + l] = A.transposed() @ X(t1); p['can' + l] = X(t2 - t1); p['tar' + l] = X(-t2); p['pe' + l] = X(0)
def chave(ac, f, p, desl):
    pb['pelve'].location = (ob['pelve'].matrix_local.to_3x3().transposed() @ (C @ Vector(desl))); pb['pelve'].keyframe_insert('location', frame=f)
    for n in BN:
        r0 = ob[n].matrix_local.to_3x3(); m = C @ p.get(n, Matrix.Identity(3)) @ Ci; q = (r0.transposed() @ m @ r0).to_quaternion(); u = ULT.get(n)
        if u and u.dot(q) < 0: q.negate()
        ULT[n] = q; pb[n].rotation_quaternion = q; pb[n].keyframe_insert('rotation_quaternion', frame=f)
ULT = {}
def acao(nome, n, passo, fn, loop):
    global ULT; ULT = {}; ac = bpy.data.actions.new(nome); ac.use_fake_user = True; oa.animation_data_create(); oa.animation_data.action = ac
    fs = list(range(-passo if loop else 0, n + (passo if loop else 0) + 1, passo))
    for f in fs: p, d = fn(f / FPS); chave(ac, f, p, d)
    ac.use_frame_range = True; ac.frame_start = 0; ac.frame_end = n; ac.use_cyclic = loop; ac['loop'] = loop
    for fc in action_get_channelbag_for_slot(ac, oa.animation_data.action_slot).fcurves:
        for k in fc.keyframe_points: k.interpolation = 'BEZIER'; k.handle_left_type = k.handle_right_type = 'AUTO'
    return ac
TOR = {l: POS['tar' + l].copy() for l in 'ED'}
def mistura(a, b, k): return {n: a.get(n, Matrix.Identity(3)).to_quaternion().slerp(b.get(n, Matrix.Identity(3)).to_quaternion(), k).to_matrix() for n in BN}
FECHA = {'ala': (0, 66, -66, 1), 'alb': (0, -104, 6), 'alc': (0, 26, 0), 'da': (0, 62, 0), 'db': (0, 34, 3), 'dc': (0, 58, 0)}
# ---- parado: respira, a cabeca olha em volta, o rabo anda devagar; asa fechada ajeita uma vez por ciclo
TP = 4.0
def parado(t, peso=1):
    w = 2 * pi * t / TP; p = {}; br = sin(2 * w); p['pelve'] = R(-13 + .6 * sin(2 * w - .4)); p['barr'] = R(-4 - .8 * br); p['peito'] = R(-3 - 1.4 * br)
    nk = [10, 6, 2, 2, 6, 8]
    for i in range(6): p[f'pes{i+1}'] = R(nk[i] + 1.8 * sin(2 * w - .5 - i * .35), 4.6 * sin(w - i * .30), 1.2 * sin(w - i * .3))
    p['cab'] = R(-13 - 1.5 * sin(2 * w - 2.4), 7 * sin(w - 1.9), 3 * sin(w - 2.1)); p['boca'] = R(5 + 2.5 * sin(2 * w - 1.2))
    for i in range(8): p[f'cau{i+1}'] = R([9, 5, 2, -1, -3, -5, -6, -7][i] + 1.3 * sin(2 * w - i * .5), 6.5 * sin(w - .5 - i * .55))
    aj = math.exp(-((t - 2.6) / .34) ** 2)  # o ajeito
    for n, e in FECHA.items():
        x, y, z = e[:3]; k = {'ala': (0, -6, 12), 'alb': (0, 10, 3), 'alc': (0, -4, 0), 'da': (0, -9, 0), 'db': (0, -5, 0), 'dc': (0, -8, 0)}[n]; b = {'ala': 1.6, 'alb': .8}.get(n, 0) * sin(2 * w - .3); lado(p, n, (x + k[0] * aj, y + k[1] * aj, z + k[2] * aj + b) + tuple(e[3:]))
    d = np.array([0, .10 + .03 * br, .1])
    for l in 'ED': perna(p, d, TOR[l], l, 0)
    return p, d
# ---- ruge: encolhe, abre as asas em pe como no anime, ruge, fecha
ABRE = {'ala': (-66, -4, 12), 'alb': (0, 8, 4), 'alc': (-4, -4, 0), 'da': (0, -8, 5), 'db': (0, -4, 2), 'dc': (0, 0, 0)}
def pose_ruge(k):
    p = {}; e = {'arma': (4, 5, 7, [17, 12, 7, 2, -4, -6], -4, 6), 'abre': (-30, -9, -11, [6, -2, -5, -3, 5, 12], 15, 14), 'ruge': (-24, -6, -8, [20, 9, 3, 2, 10, 12], -16, 40)}[k]
    p['pelve'], p['barr'], p['peito'] = R(e[0]), R(e[1]), R(e[2])
    for i in range(6): p[f'pes{i+1}'] = R(e[3][i])
    p['cab'], p['boca'] = R(e[4]), R(e[5])
    for i in range(8): p[f'cau{i+1}'] = R([14, 8, 3, 0, -3, -6, -8, -8][i] * (.3 if k == 'arma' else 1.35), 0)
    for n in FECHA: a, b = FECHA[n], ABRE[n]; lado(p, n, a if k == 'arma' else b)
    if k == 'arma': lado(p, 'ala', (0, 72, -74, 1)); lado(p, 'da', (0, 66, 0))
    return p
def atraso(n):  # quem puxa vai na frente, as pontas chegam depois
    m = n.rstrip('ED') if n[:2] in ('al', 'da', 'db', 'dc') else n
    if n.startswith('pes'): return .025 * int(n[3])
    if n.startswith('cau'): return .045 * int(n[3])
    return {'ala': 0, 'alb': .05, 'alc': .09, 'dc': .10, 'db': .13, 'da': .16, 'cab': .16, 'boca': .10}.get(m, 0)
TR = 4.4
def ruge(t):
    p0, d0 = parado(t % TP) ; pq = {n: pose_ruge(n) for n in ('arma', 'abre', 'ruge')}; p = {}
    for n in BN:
        u = t - atraso(n); q = p0.get(n, Matrix.Identity(3)).to_quaternion()
        for nm, a, b in (('arma', .10, .62), ('abre', .74, 1.12), ('ruge', 1.35, 1.66)):
            q = q.slerp(pq[nm].get(n, Matrix.Identity(3)).to_quaternion(), ss(a, b, u))
        z = u - 1.12  # passa do ponto e volta
        if z > 0 and n[:2] in ('al', 'da', 'db', 'dc'): q = q @ Quaternion((0, 0, 1), rad(9 * math.exp(-z * 5) * sin(z * 15)) * (1 if n[-1] == 'E' else -1))
        f1 = ss(2.95, 3.9, t - atraso(n) * .6); q = q.slerp(parado((t - TR) % TP)[0].get(n, Matrix.Identity(3)).to_quaternion(), f1); p[n] = q.to_matrix()
    tr = ss(1.5, 1.7, t) * (1 - ss(2.6, 3.0, t))  # tremor do rugido
    p['cab'] = p['cab'] @ R(2.2 * sin(t * 47) * tr, 1.6 * sin(t * 39) * tr); p['boca'] = p['boca'] @ R(3 * sin(t * 53) * tr); p['peito'] = p['peito'] @ R(1.0 * sin(t * 31) * tr)
    for l, s in (('E', 1), ('D', -1)):
        for n, a in (('da', 3.5), ('db', 2.6), ('ala', 1.2)): p[n + l] = p[n + l] @ R(0, 0, s * a * sin(t * 21 - {'ala': 0, 'db': .8, 'da': 1.3}[n]) * tr)
    a, b, c = ss(.1, .62, t), ss(.74, 1.12, t), ss(2.95, 3.9, t); y = (.10 * (1 - a) - .62 * a) * (1 - b) + .22 * b; y = y * (1 - c) + .10 * c; d = np.array([0, y + d0[1] - .10, .1 + .12 * a * (1 - b)])
    for l in 'ED': perna(p, d, TOR[l], l, 0)
    return p, d
# ---- voo: desce aberta e com forca, sobe recolhida; ombro puxa, cotovelo, punho e dedos vem atras
NV = 36; TV = NV / FPS
def voo(t):
    f = 2 * pi * t / TV; f = f - .32 * sin(f); p = {}; g = lambda a: sin(f - a); sobe = lambda a: max(0, cos(f - a)) ** 1.4; desce = lambda a: max(0, -cos(f - a))
    lado(p, 'ala', (-7 * cos(f) - 5 * desce(0), 13 * sobe(.1) - 7 * desce(.1), 40 * g(0) + 8)); lado(p, 'alb', (0, -34 * sobe(.35) + 4 * desce(.4), 17 * g(.65) - 20 * sobe(.3)))
    lado(p, 'alc', (0, 14 * sobe(.5), 15 * g(1.05) - 14 * sobe(.45))); lado(p, 'da', (3 * cos(f - .9), 30 * sobe(.6) - 6 * desce(.7), 15 * g(1.5) - 6 * sobe(.8)))
    lado(p, 'db', (0, 15 * sobe(.6) - 3 * desce(.7), 11 * g(1.4) - 4 * sobe(.8))); lado(p, 'dc', (0, 20 * sobe(.45) - 2 * desce(.6), 9 * g(1.1)))
    p['pelve'] = R(4 - 3.5 * g(1.2)); p['barr'] = R(1 + 3 * g(1.0)); p['peito'] = R(-2 + 2.5 * g(.7)); nk = [20, 14, 8, 0, -12, -16]
    for i in range(6): p[f'pes{i+1}'] = R(nk[i] + (3.2 - i * .3) * g(1.3 + i * .42), 1.2 * sin(2 * pi * t / TV - i * .5))
    p['cab'] = R(-34 - 5 * g(3.0)); p['boca'] = R(6 + 3 * g(2)); 
    for i in range(8): p[f'cau{i+1}'] = R([-3, -1, 0, 1, 1, 1, 0, 0][i] + (3.2 + .75 * i) * g(1.4 + i * .52), 2.2 * sin(2 * pi * t / TV - i * .6))
    lado(p, 'cox', (88 + 4 * g(1.6), 0, 5)); lado(p, 'can', (14 + 5 * g(2.0), 0, 0)); lado(p, 'tar', (-24 + 4 * g(2.3), 0, 0)); lado(p, 'pe', (52 + 7 * g(2.7), 0, 0))
    return p, np.array([0, -.62 * g(.75), .10 * cos(f)])
ACS = [('parado', int(TP * FPS), 5, parado, True), ('ruge', int(TR * FPS), 2, ruge, False), ('voo', NV, 3, voo, True)]
for a in ACS: acao(*a)
S.frame_start = 0; S.frame_end = 120
# tomadas: assento do Jinwoo, boca e olhos, presos no osso
for n, o, p in (('SOCKET_seat_driver', 'peito', (0, 7.02, -.15)), ('SOCKET_mouth', 'cab', (0, 9.75, 6.4))):
    e = bpy.data.objects.new(n, None); e.empty_display_type = 'ARROWS'; e.empty_display_size = .5; S.collection.objects.link(e); e.parent = oa; e.parent_type = 'BONE'; e.parent_bone = o; bpy.context.view_layer.update(); e.matrix_world = Matrix.Translation(C @ Vector(p))
# assa: matriz de pele por osso e quadro, 3x4, nas coordenadas do mod
C4, Ci4 = C.to_4x4(), Ci.to_4x4(); inv = {n: ob[n].matrix_local.inverted() for n in BN}; out = {}; pes = {}
for nome, n, *_ in ACS:
    ac = bpy.data.actions[nome]; oa.animation_data.action = ac; oa.animation_data.action_slot = ac.slots[0]; L = []; Y = []
    for f in range(n + 1):
        S.frame_set(f)
        for b in BN: m = Ci4 @ pb[b].matrix @ inv[b] @ C4; L.append([m[i][j] for j in range(4) for i in range(3)])
        Y.append([tuple(Ci @ pb['pe' + l].head) for l in 'ED'])
    out[nome] = np.array(L, '<f4').reshape(n + 1, len(BN), 12); Y = np.array(Y); pes[nome] = (Y.max(0) - Y.min(0)).max()
    print('ACAO', nome, 'quadros', n, 'fecha', round(float(np.abs(out[nome][0] - out[nome][-1]).max()), 4), 'pe anda', round(float(pes[nome]), 4))
with open(D + 'saida/novo_anim.bin', 'wb') as fo:
    cab = {}; off = 0; bl = []
    for k, a in out.items(): cab[k] = [off, int(a.shape[0])]; b = a.tobytes(); off += len(b); bl.append(b)
    j = json.dumps(cab).encode(); j += b' ' * (-len(j) % 4); fo.write(struct.pack('<I', len(j)) + j + b''.join(bl))
oa.animation_data.action = bpy.data.actions['parado']; oa.animation_data.action_slot = bpy.data.actions['parado'].slots[0]; S.frame_set(0)
bpy.ops.wm.save_as_mainfile(filepath=D + 'saida/kaisel_novo.blend')
