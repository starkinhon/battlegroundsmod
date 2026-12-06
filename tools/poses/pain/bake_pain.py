# Pain's skill poses, transcribed key by key from the approved preview (forja/pain-kit/skills.js, v8) and written as the
# mod's keyframe JSONs: python3 tools/poses/pain/bake_pain.py
# Preview axes are three.js (arm forward = x negative, body leans forward = x positive); the JSON flips x and z into the
# editor's axes (KeyframeAnimation: xRot -= x, zRot += z). The preview's "body" (the whole rig at the hips) goes on the
# Corpo bone (lean forward = x negative there). The head is left to "segueMira" (it follows the aim).
import json, os

REST = {'body': [0, 0, 0], 'armR': [-4, 0, -6], 'armL': [-4, 0, 6], 'legR': [0, 0, -2], 'legL': [0, 0, 2]}


def P(**o):
    r = {k: list(v) for k, v in REST.items()}
    for k, v in o.items():
        if k in r:
            r[k] = list(v)
    return r


def L(p, **o):
    r = {k: list(v) for k, v in p.items()}
    for k, v in o.items():
        r[k] = list(v)
    return r


R0 = P()
POSES = {}

# Z, Shinra Tensei: the palm out, the push at tick 10
POSES['pain.shinra'] = [(0, R0), (3, P(armR=[-62, 0, -18], body=[-2, 0, 0])), (9, P(armR=[-66, 0, -18], body=[-3, 0, 0])),
                        (10, P(armR=[-92, 0, -8], armL=[-6, 0, 16], body=[-7, 0, 0], legR=[6, 0, -6], legL=[-6, 0, 6])),
                        (12, P(armR=[-86, 0, -10], armL=[-5, 0, 12], body=[-5, 0, 0], legR=[5, 0, -5], legL=[-5, 0, 5])),
                        (30, P(armR=[-86, 0, -10], armL=[-5, 0, 12], body=[-5, 0, 0], legR=[5, 0, -5], legL=[-5, 0, 5])), (36, R0)]
_push = [(0, P(armR=[-90, 0, -4], body=[-4, 0, 0])), (2, P(armR=[-70, 0, -4], body=[2, 0, 0])),
         (3, P(armR=[-100, 0, -4], body=[-9, 0, 0], legR=[10, 0, -6], legL=[-10, 0, 6])),
         (5, P(armR=[-94, 0, -4], body=[-6, 0, 0], legR=[9, 0, -6], legL=[-9, 0, 6]))]
# Z during the Bansho: the held target thrown through the houses
POSES['pain.shinra_combo'] = _push + [(30, _push[-1][1]), (36, R0)]
# X again: the repel
POSES['pain.bansho_repele'] = _push + [(20, _push[-1][1]), (26, R0)]
# X, Bansho Ten'in: aim, the pull, the hand held out
_aim = P(armR=[-92, 0, -4], body=[-2, 0, 0])
_back = P(armR=[-74, 0, -4], body=[3, 0, 0], legR=[8, 0, -4], legL=[-8, 0, 4])
POSES['pain.bansho'] = [(0, R0), (3, _aim), (8, _aim), (9, _back), (15, _back),
                        (16, P(armR=[-96, 0, -4], body=[-6, 0, 0], legR=[8, 0, -4], legL=[-8, 0, 4])),
                        (18, P(armR=[-90, 0, -4], body=[-4, 0, 0], legR=[8, 0, -4], legL=[-8, 0, 4])),
                        (40, P(armR=[-90, 0, -4], body=[-4, 0, 0])), (46, R0)]
# C, the 3 rods (ticks 8, 12, 17)
_pull = P(armR=[-40, 0, 38], body=[2, 0, 0])
_up = P(armR=[-165, 0, -12], body=[-3, 0, 0], legR=[10, 0, -4], legL=[-10, 0, 4])
_thr = P(armR=[-72, 0, -6], body=[-7, 0, 0], legR=[10, 0, -4], legL=[-10, 0, 4])
_thr2 = P(armR=[-80, 0, -6], body=[-5, 0, 0], legR=[10, 0, -4], legL=[-10, 0, 4])
_k = [(0, R0), (2, _pull), (4, _pull)]
for k in (8, 12, 17):
    _k += [(k - 2, _up), (k, _thr), (k + 1, _thr2)]
POSES['pain.hastes'] = _k + [(26, _thr2), (32, R0)]
# B held: the arm up to the sky, the core rises
_sky = P(armR=[-150, 0, -12], body=[-3, 0, 0])
POSES['pain.chibaku'] = [(0, R0), (3, _sky), (17, _sky), (18, P(armR=[-178, 0, -4], body=[-6, 0, 0], legR=[6, 0, -5], legL=[-6, 0, 5])),
                         (20, P(armR=[-172, 0, -6], body=[-5, 0, 0], legR=[6, 0, -5], legL=[-6, 0, 5])),
                         (50, P(armR=[-172, 0, -6], body=[-5, 0, 0], legR=[6, 0, -5], legL=[-6, 0, 5])), (56, P(armR=[-20, 0, -14]))]
# B again: the moon brought down on the aim
POSES['pain.chibaku_cai'] = [(0, P(armR=[-172, 0, -6])), (3, P(armR=[-178, 0, -2], body=[-4, 0, 0])), (6, P(armR=[-178, 0, -2], body=[-4, 0, 0])),
                             (7, P(armR=[-62, 0, -6], body=[9, 0, 0], legR=[10, 0, -6], legL=[-10, 0, 6])),
                             (9, P(armR=[-70, 0, -6], body=[6, 0, 0], legR=[9, 0, -6], legL=[-9, 0, 6])),
                             (40, P(armR=[-70, 0, -6], body=[6, 0, 0], legR=[9, 0, -6], legL=[-9, 0, 6])), (46, R0)]
# B tapped: the ball formed in the hand and sent at the target
_taim = P(armR=[-88, 0, -6], body=[4, 0, 0], legR=[6, 0, -4], legL=[-6, 0, 4])
POSES['pain.chibaku_toque'] = [(0, R0), (4, P(armR=[-96, 0, -10])), (10, P(armR=[-96, 0, -10])), (11, _taim), (40, _taim), (48, R0)]
# V, Shinra Tensei on the village: floats up, aims, the release at 2.9 s
_fl = P(armR=[-8, 0, -14], armL=[-8, 0, 14], legR=[8, 0, -3], legL=[-4, 0, 3])
_va = P(armR=[-58, 0, -14], armL=[-8, 0, 14], legR=[8, 0, -3], legL=[-4, 0, 3], body=[6, 0, 0])
_imp = P(armR=[-66, 0, -26], armL=[-14, 0, 30], legR=[14, 0, -8], legL=[-10, 0, 8], body=[2, 0, 0])
_imp2 = L(_imp, armR=[-62, 0, -22], armL=[-12, 0, 26])
POSES['pain.vila'] = [(0, R0), (4, _fl), (40, _fl), (43, _va), (57, _va), (58, _imp), (60, _imp2), (118, _imp2), (128, _fl), (140, R0)]
# Shift+Z, Preta: the hand out, the barrier for 3 s
_pr = P(armR=[-95, 0, -2], body=[-3, 0, 0], legR=[8, 0, -5], legL=[-8, 0, 5])
POSES['pain.preta'] = [(0, R0), (2, _pr), (58, _pr), (60, P(armR=[-84, 0, -2], body=[2, 0, 0])), (66, R0)]
# Shift+X, Humano: the crouch (the warning), the dash, the grab, the soul pulled out
_grab = P(armR=[-118, 0, -4], body=[8, 0, 0], legR=[-14, 0, -4], legL=[16, 0, 4])
_hp = P(armR=[-70, 0, -4], body=[-10, 0, 0], legR=[12, 0, -6], legL=[-12, 0, 6])
POSES['pain.humano'] = [(0, R0), (14, P(armR=[-40, 0, -6], body=[10, 0, 0], legR=[-30, 0, -4], legL=[30, 0, 4])), (19, _grab),
                        (21, L(_grab, armR=[-112, 0, -4])), (34, L(_grab, armR=[-112, 0, -4])), (46, _hp),
                        (47, L(_hp, armR=[-60, 0, -10], body=[-13, 0, 0])), (60, P(armL=[-70, 0, 6])), (70, R0)]
# Shift+C, Asura: open stance while the arms and missiles fire
_as = P(body=[-6, 0, 0], armR=[-20, 0, -30], armL=[-20, 0, 30], legR=[8, 0, -6], legL=[-8, 0, 6])
POSES['pain.asura'] = [(0, R0), (4, _as), (62, _as), (70, R0)]
# Shift+V, the Bansho storm: both arms up while the blocks orbit, flung out at 2.6 s
_tu = P(armR=[-150, 0, -40], armL=[-150, 0, 40], body=[-4, 0, 0], legR=[6, 0, -6], legL=[-6, 0, 6])
_to = P(armR=[-90, 0, -80], armL=[-90, 0, 80], body=[-8, 0, 0], legR=[12, 0, -10], legL=[-12, 0, 10])
_to2 = L(_to, armR=[-90, 0, -74], armL=[-90, 0, 74], body=[-6, 0, 0])
POSES['pain.tempestade'] = [(0, R0), (4, _tu), (49, _tu), (50, L(_tu, armR=[-60, 0, -10], armL=[-60, 0, 10], body=[6, 0, 0])), (52, _to),
                            (54, _to2), (82, _to2), (90, R0)]

BONES = [('armR', 'Right Arm'), ('armL', 'Left Arm'), ('legR', 'Right Leg'), ('legL', 'Left Leg'), ('body', 'Corpo')]


def bake(keys):
    anims = []
    for k, bone in BONES:
        frames = []
        for t, p in keys:
            x, y, z = p[k]
            frames.append({'timestamp': round(t / 20, 4), 'target': [round(-x, 2), round(y, 2), round(-z, 2)], 'interpolation': 'linear'})
        anims.append({'bone': bone, 'target': 'rotation', 'keyframes': frames})
    return {'length': round(keys[-1][0] / 20, 4), 'segueMira': True, 'animations': anims}


out = os.path.join(os.path.dirname(__file__), '../../../src/main/resources/assets/soulsbattlegrounds/animations')
for name, keys in POSES.items():
    with open(os.path.join(out, name + '.json'), 'w') as f:
        json.dump(bake(keys), f, separators=(',', ':'))
    print(name, keys[-1][0] / 20)
