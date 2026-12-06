# Barba Negra's skill poses, transcribed key by key from the approved preview (forja/barba-negra-kit/skills.js, v4.1) and
# written as the mod's keyframe JSONs: python3 tools/poses/barbanegra/bake_barbanegra.py
# The preview moves between keys with a monotone cubic (rig.js poseAt: no jerk, a repeated key holds still); the game's
# keyframes are linear or catmull-rom, so the curve is SAMPLED every tick here (same function as the preview) and written
# as linear keys a tick apart: the game plays the very same curve.
# Preview axes are three.js (arm forward = x negative, body leans forward = x positive); the JSON flips x and z into the
# editor's axes. The preview's "body" (the rig at the hips) and its torso's turn (torso y) go on the Corpo bone (the arms
# turn with it, as in the preview's torso). The head is left to "segueMira" (it follows the aim).
import json, os

REST = {'body': [-3, 0, 0], 'torso': [0, 0, 0], 'head': [-4, 0, 0], 'armR': [-6, 0, -16], 'armL': [-6, 0, 16], 'legR': [0, 0, -5], 'legL': [0, 0, 5]}


def P(**o):
    r = {k: list(v) for k, v in REST.items()}
    for k, v in o.items():
        r[k] = list(v)
    return r


def pose_at(keys, tick):
    if tick <= keys[0][0]:
        return keys[0][1]
    if tick >= keys[-1][0]:
        return keys[-1][1]
    i = 0
    while keys[i + 1][0] < tick:
        i += 1
    (ta, pa), (tb, pb) = keys[i], keys[i + 1]
    h = max(1e-6, tb - ta)
    s = (tick - ta) / h
    s2, s3 = s * s, s * s * s
    h00, h10, h01, h11 = 2 * s3 - 3 * s2 + 1, s3 - 2 * s2 + s, -2 * s3 + 3 * s2, s3 - s2
    pk = keys[i - 1] if i > 0 else None
    nk = keys[i + 2] if i + 2 < len(keys) else None
    out = {}
    for n in pa:
        vals = []
        for j in range(3):
            v0, v1 = pa[n][j], pb[n][j]
            d = (v1 - v0) / h
            m0 = m1 = 0
            if pk:
                dp = (v0 - pk[1][n][j]) / max(1e-6, ta - pk[0])
                m0 = 2 * dp * d / (dp + d) if dp * d > 0 else 0
            if nk:
                dn = (nk[1][n][j] - v1) / max(1e-6, nk[0] - tb)
                m1 = 2 * dn * d / (dn + d) if dn * d > 0 else 0
            vals.append(h00 * v0 + h10 * h * m0 + h01 * v1 + h11 * h * m1)
        out[n] = vals
    return out


R0 = P()
POSES = {}

# Z, Kurouzu: the wind-up, the arm raised (the beam from 0.45 s), held while the target is pulled in and held
antic = P(armR=[28, 0, -30], torso=[0, -18, 0], body=[-7, 0, 0], legR=[4, 0, -7], legL=[-4, 0, 7])
aim = P(armR=[-94, 0, -6], torso=[0, 16, 0], body=[3, 0, 0], legR=[9, 0, -8], legL=[-9, 0, 8])
aimO = P(armR=[-101, 0, -6], torso=[0, 20, 0], body=[5, 0, 0], legR=[9, 0, -8], legL=[-9, 0, 8])
grab = P(armR=[-74, 0, -4], torso=[0, 10, 0], body=[-3, 0, 0], legR=[9, 0, -8], legL=[-9, 0, 8], head=[-8, 0, 0])
POSES['barbanegra.kurouzu'] = [(0, R0), (5, antic), (9, aimO), (12, aim), (25, aim), (28, grab), (66, grab),
                               (70, P(armR=[-60, 0, -10], head=[-6, 0, 0])), (80, R0)]
# Z again: the left fist's seismic punch point-blank (the server hits on the pose's first tick)
anticL = P(armR=[-74, 0, -4], armL=[34, 0, 34], torso=[0, 30, 0], body=[-6, 0, 0], legR=[11, 0, -9], legL=[-11, 0, 9], head=[-8, 0, 0])
punch = P(armR=[-40, 0, -24], armL=[-100, 0, 6], torso=[0, -28, 0], body=[9, 0, 0], legR=[12, 0, -9], legL=[-12, 0, 9], head=[-2, 0, 0])
punchO = P(armR=[-36, 0, -26], armL=[-106, 0, 6], torso=[0, -33, 0], body=[12, 0, 0], legR=[12, 0, -9], legL=[-12, 0, 9], head=[-2, 0, 0])
POSES['barbanegra.kurouzu_soco'] = [(0, anticL), (1, punchO), (4, punch), (19, punch), (29, R0)]
# X, Kaishin: the fist wound back while the tremor gathers (held up to 1.9 s)
wind = P(armR=[42, 0, -36], torso=[0, -36, 0], body=[-9, 0, 0], legR=[12, 0, -10], legL=[-12, 0, 10], armL=[-40, 0, 30])
windH = P(armR=[46, 0, -38], torso=[0, -39, 0], body=[-10, 0, 0], legR=[12, 0, -10], legL=[-12, 0, 10], armL=[-44, 0, 32])
POSES['barbanegra.kaishin'] = [(0, R0), (6, wind), (38, windH), (60, windH)]
# X let go: the punch in the air
hit = P(armR=[-96, 0, -2], torso=[0, 30, 0], body=[10, 0, 0], legR=[14, 0, -10], legL=[-14, 0, 10], armL=[10, 0, 34])
hitO = P(armR=[-101, 0, -2], torso=[0, 35, 0], body=[13, 0, 0], legR=[14, 0, -10], legL=[-14, 0, 10], armL=[14, 0, 36])
POSES['barbanegra.kaishin_soco'] = [(0, windH), (1, hit), (2, hitO), (5, hit), (23, hit), (33, R0)]
# Shift+X: the jump with the arm up, the punch to the ground at 12
up = P(armR=[-176, 0, -8], armL=[-24, 0, 34], body=[-9, 0, 0], head=[-10, 0, 0], legR=[10, 0, -8], legL=[-10, 0, 8])
slam = P(armR=[-58, 0, -4], armL=[-10, 0, 40], body=[30, 0, 0], head=[6, 0, 0], legR=[-26, 0, -10], legL=[22, 0, 10])
slamO = P(armR=[-52, 0, -4], armL=[-6, 0, 44], body=[35, 0, 0], head=[8, 0, 0], legR=[-28, 0, -10], legL=[24, 0, 10])
POSES['barbanegra.kaishin_chao'] = [(0, R0), (5, up), (10, up), (12, slam), (13, slamO), (16, slam), (34, slam), (44, R0)]
# C, Black Hole: the hand to the ground (the pool opens at 8), the arms spread while it swallows, the belly
crouch = P(body=[34, 0, 0], armR=[-58, 0, -8], armL=[-12, 0, 44], head=[10, 0, 0], legR=[-30, 0, -8], legL=[22, 0, 8], torso=[0, 8, 0])
crouchO = P(body=[37, 0, 0], armR=[-54, 0, -8], armL=[-10, 0, 46], head=[12, 0, 0], legR=[-32, 0, -8], legL=[24, 0, 8], torso=[0, 8, 0])
spread = P(armR=[-30, 0, -46], armL=[-30, 0, 46], head=[-10, 0, 0], body=[-6, 0, 0], legR=[0, 0, -8], legL=[0, 0, 8])
belly = P(armR=[-38, 0, 26], armL=[-38, 0, -26], body=[-12, 0, 0], head=[-16, 0, 0])
POSES['barbanegra.black_hole'] = [(0, R0), (7, crouchO), (9, crouch), (36, crouch), (46, spread), (72, spread),
                                  (84, P(armR=[-24, 0, -30], armL=[-24, 0, 30], head=[-8, 0, 0])), (90, belly), (120, belly), (130, R0)]
# V, Liberacao: hands on the belly, the charge, the arms thrown open at 15
charge = P(armR=[-68, 0, 52], armL=[-68, 0, -52], body=[-11, 0, 0], head=[8, 0, 0], legR=[8, 0, -9], legL=[-8, 0, 9])
opn = P(armR=[-34, 0, -104], armL=[-34, 0, 104], body=[8, 0, 0], head=[-12, 0, 0], legR=[12, 0, -10], legL=[-12, 0, 10])
opnO = P(armR=[-38, 0, -112], armL=[-38, 0, 112], body=[11, 0, 0], head=[-15, 0, 0], legR=[12, 0, -10], legL=[-12, 0, 10])
POSES['barbanegra.liberacao'] = [(0, P(armR=[-38, 0, 26], armL=[-38, 0, -26], body=[-6, 0, 0])), (5, charge), (14, charge), (15, opnO),
                                 (18, opn), (50, opn), (62, R0)]
# B, Terremoto das Trevas: both arms up under the black hole, the dark punch (left) at 44, the light punch (right) at 51
raise_ = P(armR=[-166, 0, -26], armL=[-166, 0, 26], head=[-16, 0, 0], body=[-7, 0, 0], legR=[4, 0, -9], legL=[-4, 0, 9])
raiseO = P(armR=[-172, 0, -22], armL=[-172, 0, 22], head=[-18, 0, 0], body=[-9, 0, 0], legR=[4, 0, -9], legL=[-4, 0, 9])
back = P(armR=[-200, 0, -40], armL=[-200, 0, 40], head=[-20, 0, 0], body=[-14, 0, 0], legR=[8, 0, -10], legL=[-8, 0, 10])
slamL = P(armR=[-200, 0, -40], armL=[-62, 0, 14], head=[10, 0, 0], body=[28, 0, 0], torso=[0, 22, 0], legR=[-24, 0, -12], legL=[22, 0, 12])
slamLO = P(armR=[-204, 0, -42], armL=[-56, 0, 14], head=[12, 0, 0], body=[32, 0, 0], torso=[0, 26, 0], legR=[-26, 0, -12], legL=[24, 0, 12])
backR = P(armR=[-214, 0, -36], armL=[-40, 0, 24], head=[6, 0, 0], body=[20, 0, 0], torso=[0, -18, 0], legR=[-24, 0, -12], legL=[22, 0, 12])
slamR = P(armR=[-64, 0, -12], armL=[-30, 0, 30], head=[12, 0, 0], body=[38, 0, 0], torso=[0, -26, 0], legR=[-28, 0, -12], legL=[24, 0, 12])
slamRO = P(armR=[-58, 0, -12], armL=[-26, 0, 32], head=[14, 0, 0], body=[42, 0, 0], torso=[0, -30, 0], legR=[-30, 0, -12], legL=[26, 0, 12])
POSES['barbanegra.terremoto'] = [(0, R0), (6, raiseO), (9, raise_), (37, raise_), (42, back), (44, slamL), (45, slamLO), (48, slamL),
                                 (50, backR), (51, slamR), (52, slamRO), (56, slamR), (140, slamR), (160, R0)]
# Shift+C, Kaikyo: reach out, grab the air at 12, pull it aside at 21, held while the ground is tilted
reach = P(armR=[-92, 0, -24], armL=[-92, 0, 24], body=[4, 0, 0], legR=[12, 0, -10], legL=[-12, 0, 10], head=[-4, 0, 0])
grb = P(armR=[-98, 0, -14], armL=[-98, 0, 14], body=[6, 0, 0], legR=[14, 0, -10], legL=[-14, 0, 10], head=[-2, 0, 0])
pull = P(armR=[-70, 0, 40], armL=[-86, 0, 62], torso=[0, -48, 0], body=[-6, 0, 10], legR=[18, 0, -14], legL=[-16, 0, 6], head=[-6, 0, 0])
pullO = P(armR=[-64, 0, 46], armL=[-80, 0, 68], torso=[0, -54, 0], body=[-8, 0, 12], legR=[18, 0, -14], legL=[-16, 0, 6], head=[-6, 0, 0])
POSES['barbanegra.kaikyo'] = [(0, R0), (9, reach), (12, grb), (19, grb), (21, pull), (22, pullO), (26, pull), (90, pull), (110, R0)]

BONES = [('armR', 'Right Arm'), ('armL', 'Left Arm'), ('legR', 'Right Leg'), ('legL', 'Left Leg'), ('corpo', 'Corpo')]


def bake(keys):
    end = keys[-1][0]
    frames = {b: [] for _, b in BONES}
    for t in range(0, end + 1):
        p = dict(pose_at(keys, t))
        p['corpo'] = [p['body'][0], p['torso'][1], p['body'][2]]
        for k, bone in BONES:
            x, y, z = p[k]
            frames[bone].append({'timestamp': round(t / 20, 4), 'target': [round(-x, 2), round(y, 2), round(-z, 2)], 'interpolation': 'linear'})
    anims = [{'bone': b, 'target': 'rotation', 'keyframes': frames[b]} for _, b in BONES]
    return {'length': round(end / 20, 4), 'segueMira': True, 'animations': anims}


out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../../src/main/resources/assets/soulsbattlegrounds/animations')
for name, keys in POSES.items():
    with open(os.path.join(out, name + '.json'), 'w') as f:
        json.dump(bake(keys), f, separators=(',', ':'))
    print(name, keys[-1][0] / 20)
