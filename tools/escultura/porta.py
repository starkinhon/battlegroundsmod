"""leva um modelo esculpido pro jogo: python3 porta.py arquivo.esc nome [Uniforme,Vetor:3] [peças que o jogo não usa]
- models/mesh/esc_<nome>.bin: a malha com as peças de mesmo material e mesmos ossos juntas (menos desenhos por quadro), no formato leve de leve.py
- shaders/core/souls_esc_<nome>.fsh e .json: o mesmo GLSL da prévia (previa/comum.glsl + previa/<nome>.glsl), com um passe por função"""
import sys, os, re, gzip, struct, json
import numpy as np
import leve
A = os.path.dirname(os.path.abspath(__file__)); R = A + '/../../src/main/resources/assets/soulsbattlegrounds/'; esc, nome = sys.argv[1:3]; PULA = sys.argv[4].split(',') if len(sys.argv) > 4 else []; extra = [u for u in (sys.argv[3] if len(sys.argv) > 3 else '').split(',') if u]
b = gzip.decompress(open(esc, 'rb').read()); o = 4
def I():
    global o; o += 4; return struct.unpack_from('>i', b, o - 4)[0]
def S():
    global o; n = struct.unpack_from('>H', b, o)[0]; o += 2 + n; return b[o - n:o].decode()
def F3():
    global o; o += 12; return struct.unpack_from('>3f', b, o - 12)
T = np.dtype([('p', '>f4', 3), ('n', 'i1', 3), ('c', 'u1', 6)]); ossos = [(S(), I(), F3()) for _ in range(I())]; g = {}
for _ in range(I()):
    n, m, x, y, c = S(), I(), I(), I(), F3(); nv = I(); a = np.frombuffer(b, T, nv, o); o += nv * T.itemsize; ni = I(); t = np.frombuffer(b, '>i4', ni, o); o += ni * 4
    if n in PULA: continue
    q = g.setdefault((m, x, y), [n, [], [], 0]); q[1].append(a); q[2].append(t + q[3]); q[3] += nv
os.makedirs(R + 'models/mesh', exist_ok=True); L = [(n, m, x, y, np.concatenate(vs).astype(T), np.concatenate(ts)) for (m, x, y), (n, vs, ts, nv) in g.items()]; tt = sum(len(q[5]) for q in L) // 3; leve.grava(R + f'models/mesh/esc_{nome}.bin', ossos, L)
src = open(f'{A}/previa/{nome}.glsl').read(); com = open(f'{A}/previa/comum.glsl').read(); fs = re.findall(r'^vec4 (\w+)\(\)', src, re.M)
TIPO = {1: 'float', 3: 'vec3', 4: 'vec4'}; un = [(u.split(':')[0], int((u + ':1').split(':')[1])) for u in ['Mat', 'Pass', 'GlowPass', 'Time', 'A'] + extra]
open(R + f'shaders/core/souls_esc_{nome}.fsh', 'w').write(f"""#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GERADO por tools/escultura/porta.py a partir de previa/comum.glsl + previa/{nome}.glsl: mudar lá, não aqui.
{''.join(f'uniform {TIPO[c]} {u};' + chr(10) for u, c in un)}
in vec3 vN;
in vec3 vV;
in vec3 vO;
in vec4 vC;
in vec2 vF;

out vec4 fragColor;

{com}
{src}
void main() {{
    int p = int(Pass + .5);
    vec4 c = {' : '.join(f'p == {i} ? {f}()' for i, f in enumerate(fs[:-1]))}{' : ' if len(fs) > 1 else ''}{fs[-1]}();
    bool soma = c.a <= 0.;
    vec3 k = soma ? c.rgb : c.rgb * c.a;
    if (GlowPass > .5) {{   // só o que é claro de verdade vaza luz, como no brilho da prévia
        float b = smoothstep(.72, 1.25, max(k.r, max(k.g, k.b)));
        if (b < .003) discard;
        fragColor = vec4(k * b * .5, 0.);
        return;
    }}
    fragColor = vec4(k, soma ? 0. : c.a);
}}
""")
ident = [1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1]
J = {'vertex': 'soulsbattlegrounds:souls_esc', 'fragment': f'soulsbattlegrounds:souls_esc_{nome}', 'samplers': [], 'uniforms': [{'name': n, 'type': 'matrix4x4', 'count': 16, 'values': ident} for n in ('ModelViewMat', 'ProjMat', 'Model', 'BoneA', 'BoneB')] + [{'name': 'Eye', 'type': 'float', 'count': 3, 'values': [0., 0., 0.]}, {'name': 'Fat', 'type': 'float', 'count': 1, 'values': [0.]}, {'name': 'FatFar', 'type': 'float', 'count': 1, 'values': [0.]}] + [{'name': u, 'type': 'float', 'count': c, 'values': [0.] * c} for u, c in un]}
open(R + f'shaders/core/souls_esc_{nome}.json', 'w').write(json.dumps(J, indent=1))
print(nome, tt, 'tris', len(g), 'peças, passes:', {f: i for i, f in enumerate(fs)})
