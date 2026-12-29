# Gilgamesh's skill poses, key by key from the approved preview (forja/gilgamesh-kit, v16: src/55time.js and src/7skills.js),
# written as the mod's keyframe JSONs: python3 tools/poses/gilgamesh/bake_gilgamesh.py
# The axes are the ones tools/poses/pain/bake_pain.py explains. The preview's "torso" turns the arms with it: added to body.
import json, os

REST = {'body': [0, 0, 0], 'armR': [-4, 0, -5], 'armL': [-4, 0, 5], 'legR': [0, 0, -3], 'legL': [2, 0, 4]}


def P(torso=(0, 0, 0), **o):
    r = {k: list(v) for k, v in REST.items()}
    for k, v in o.items():
        r[k] = list(v)
    r['body'] = [a + b for a, b in zip(r['body'], torso)]
    return r


R0 = P()
CROSS = P(armR=[-66, 0, 40], armL=[-54, 0, -42], body=[-3, 0, 0], legR=[-2, 0, -5], legL=[3, 0, 6])
POINT = P(armR=[-92, 8, -4], armL=[-6, 0, 9], body=[0, 4, 0], legR=[-6, 0, -4], legL=[9, 0, 5])
RAISE = P(armR=[-172, 0, -10], armL=[-8, 0, 12], body=[-4, 0, 0], legR=[-4, 0, -5], legL=[7, 0, 6])
SWEEP = P(armR=[-84, 0, -62], armL=[-10, 0, 14], body=[4, -14, 0], torso=[0, -10, 0], legR=[-8, 0, -6], legL=[12, 0, 6])
PULL = P(armR=[-120, 0, -18], armL=[-10, 0, 12], body=[-6, 6, 0], legR=[-8, 0, -5], legL=[12, 0, 6])
SLAM = P(armR=[-34, 0, -10], armL=[-20, 0, 16], body=[14, -6, 0], legR=[-16, 0, -5], legL=[18, 0, 6])
DROP = P(armR=[-58, 0, -14], armL=[-12, 0, 14], body=[8, 0, 0], legR=[-12, 0, -5], legL=[14, 0, 6])
POSES = {}

# Z tapped: the hand out, three shots at .55 s
POSES['gilgamesh.portao_toque'] = [(0, R0), (6, POINT), (22, POINT), (34, R0)]
# Z held: the arms crossed while the wall of portals opens and fires
POSES['gilgamesh.portao'] = [(0, R0), (9, P(armR=[-40, 0, 10], armL=[-34, 0, -10])), (18, CROSS), (140, CROSS), (154, R0)]
# X: points, the fist pulls (tight at 20) and comes down, he is free; X again, the slam (lands at 5)
POSES['gilgamesh.enkidu'] = [(0, R0), (6, POINT), (15, POINT), (21, PULL), (32, PULL), (44, R0)]
POSES['gilgamesh.enkidu_chao'] = [(0, PULL), (5, SLAM), (20, SLAM), (34, R0)]
# C: the hand up while the sky fills, lowered at 3.35 s
POSES['gilgamesh.chuva'] = [(0, R0), (10, RAISE), (62, RAISE), (67, DROP), (100, DROP), (114, R0)]
# V: Ea out of the portal, raised with a jerk at 3.0 s, the cut at 6.38 s
REACH = P(armR=[-78, 0, -34], armL=[-6, 0, 10], body=[0, -14, 0], torso=[0, -10, 0])
HOLD = P(armR=[-68, 0, -30], armL=[-10, 0, 12], body=[0, 10, 0], legR=[-6, 0, -5], legL=[9, 0, 6])
UP = P(armR=[-176, 0, -4], armL=[-14, 0, 26], body=[-7, 0, 0], legR=[-12, 0, -8], legL=[15, 0, 9])
DIP = P(armR=[-34, 0, -22], armL=[16, 0, 20], body=[15, 16, 0], torso=[4, 10, 0], legR=[-24, 0, -7], legL=[22, 0, 8])
SNAP = P(armR=[-190, 0, -2], armL=[26, 0, 40], body=[-15, -8, 0], torso=[-3, -4, 0], legR=[-18, 0, -11], legL=[20, 0, 12])
BACK = P(armR=[-196, 0, -10], armL=[-30, 0, 34], body=[-14, -10, 0], torso=[0, -8, 0], legR=[10, 0, -9], legL=[-14, 0, 10])
CUT = P(armR=[-86, 0, 4], armL=[24, 0, 26], body=[17, 10, 0], torso=[2, 8, 0], legR=[-30, 0, -7], legL=[28, 0, 8])
CUT2 = P(armR=[-82, 0, 4], armL=[20, 0, 24], body=[15, 9, 0], torso=[2, 8, 0], legR=[-30, 0, -7], legL=[28, 0, 8])
LOW = P(armR=[-24, 0, -8])
POSES['gilgamesh.enuma'] = [(0, R0), (11, REACH), (24, REACH), (33, HOLD), (50, HOLD), (55, DIP), (58, DIP), (60, SNAP), (63, SNAP), (68, UP), (112, UP),
                            (120, BACK), (124, BACK), (128, CUT), (186, CUT2), (196, CUT2), (222, LOW), (282, LOW), (296, R0)]
# B: the hand calls the ship, he crouches and jumps to it; and the jump off it, thrown
POSES['gilgamesh.vimana'] = [(0, R0), (6, RAISE), (13, RAISE), (16, P(body=[16, 0, 0], legR=[-50, 0, -5], legL=[-40, 0, 5], armR=[20, 0, -20], armL=[20, 0, 20])),
                             (19, P(body=[-6, 0, 0], legR=[-30, 0, -8], legL=[10, 0, 8], armR=[-130, 0, -20], armL=[-60, 0, 30])), (26, R0)]
_off = P(body=[6, 0, 0], legR=[-50, 0, -8], legL=[14, 0, 8], armR=[-40, 0, -40], armL=[-30, 0, 40])
POSES['gilgamesh.vimana_salto'] = [(0, P(body=[-6, 0, 0], legR=[-30, 0, -8], legL=[10, 0, 8], armR=[-130, 0, -20], armL=[-60, 0, 30])), (8, _off), (22, _off),
                                   (30, CROSS), (44, CROSS), (54, R0)]
# Shift+Z: he doesn't even uncross his arms
POSES['gilgamesh.espelho'] = [(0, R0), (5, CROSS), (30, CROSS), (42, R0)]
# Shift+X: the hand low, thrown up at .55 s with the spear, lowered at the target up there
_low = P(armR=[-50, 0, -20], body=[4, 0, 0])
_aim = P(armR=[-96, 0, -4], body=[6, 0, 0])
POSES['gilgamesh.lanca'] = [(0, R0), (6, _low), (11, _low), (15, P(armR=[-165, 0, -14], body=[-8, 0, 0], armL=[-6, 0, 14])),
                            (34, P(armR=[-160, 0, -14], body=[-6, 0, 0], armL=[-6, 0, 14])), (38, _aim), (52, _aim), (64, R0)]
# Shift+C: gathers for 3 ticks and opens everything
POSES['gilgamesh.onda'] = [(0, R0), (3, P(armR=[-52, 0, 34], armL=[-52, 0, -34], body=[16, 0, 0], legR=[-14, 0, -7], legL=[12, 0, 7])),
                           (5, P(armR=[-30, 0, -84], armL=[-30, 0, 84], body=[-9, 0, 0], legR=[-4, 0, -12], legL=[4, 0, 12])),
                           (18, P(armR=[-26, 0, -78], armL=[-26, 0, 78], body=[-7, 0, 0], legR=[-4, 0, -12], legL=[4, 0, 12])),
                           (28, P(armR=[-8, 0, -14], armL=[-8, 0, 14])), (34, R0)]
# Shift+C with the bar full, Porta dos Deuses (77porta.js): he rises, opens the arms to the wall of portals, aims, closes the
# hand, brings the sword down and ends with the arms crossed on its pommel
_hang = P(armR=[-10, 0, -70], armL=[-10, 0, 70], body=[-4, 0, 0], legR=[6, 0, -3], legL=[-10, 0, 3])
_open = P(armR=[-20, 0, -88], armL=[-20, 0, 88], body=[-7, 0, 0], legR=[4, 0, -4], legL=[-8, 0, 4])
_aim = P(armR=[-96, 0, -4], armL=[-12, 0, 30], body=[6, 12, 0], torso=[0, -4, 0], legR=[-10, 0, -4], legL=[14, 0, 5])
_grip = P(armR=[-176, 0, -14], armL=[-14, 0, 24], body=[-8, 0, 0], legR=[4, 0, -5], legL=[-10, 0, 5])
_drop = P(armR=[-40, 0, -12], armL=[10, 0, 22], body=[16, 0, 0], legR=[-16, 0, -6], legL=[18, 0, 7])
POSES['gilgamesh.porta'] = [(0, R0), (8, P(body=[8, 0, 0], armR=[10, 0, -14], armL=[10, 0, 14], legR=[-14, 0, -5], legL=[10, 0, 5])), (16, _hang), (30, _hang),
                            (35, _open), (92, _open), (98, _hang), (110, _hang), (113, P(armR=[-150, 0, -40], armL=[-12, 0, 30], body=[-8, -12, 0])), (118, _aim),
                            (200, _aim), (206, _grip), (264, _grip), (270, _drop), (340, _drop), (358, CROSS), (416, CROSS), (426, R0)]
# Shift+V: a hand to the side, as if opening the world
POSES['gilgamesh.visao'] = [(0, R0), (5, SWEEP), (14, SWEEP), (24, R0)]

BONES = [('armR', 'Right Arm'), ('armL', 'Left Arm'), ('legR', 'Right Leg'), ('legL', 'Left Leg'), ('body', 'Corpo')]


def bake(keys):
    anims = []
    for k, bone in BONES:
        frames = [{'timestamp': round(t / 20, 4), 'target': [round(-p[k][0], 2), round(p[k][1], 2), round(-p[k][2], 2)], 'interpolation': 'linear'} for t, p in keys]
        anims.append({'bone': bone, 'target': 'rotation', 'keyframes': frames})
    return {'length': round(keys[-1][0] / 20, 4), 'segueMira': True, 'animations': anims}


out = os.path.join(os.path.dirname(__file__), '../../../src/main/resources/assets/soulsbattlegrounds/animations')
for name, keys in POSES.items():
    with open(os.path.join(out, name + '.json'), 'w') as f:
        json.dump(bake(keys), f, separators=(',', ':'))
    print(name, keys[-1][0] / 20)
