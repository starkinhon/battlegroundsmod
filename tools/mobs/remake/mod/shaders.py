# Passa os shaders dos efeitos da prévia (previa/efeitos.js) pros arquivos do mod. Mudou lá, rodar de novo.
import re, json, os
AQUI = os.path.dirname(os.path.abspath(__file__))
FORA = os.path.join(AQUI, '../../../../src/main/resources/assets/soulsbattlegrounds/shaders/core')
js = open(os.path.join(AQUI, '../previa/efeitos.js'), encoding='utf8').read()
CAB = '''#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The remade mobs' blows (client/luta/LutaFx), written from the approved preview by tools/mobs/remake/mod/shaders.py.

'''
def pega(nome):
    return re.search(r"const %s = (?:'[^']*' \+ RUIDO \+ )?`(.*?)`;" % nome, js, re.S).group(1)
ruido = re.search(r"const RUIDO = '(.*?)';", js).group(1)
# one place to break the long lines at
def quebra(s):
    return re.sub(r';(?=(?:float|vec[234]|if|else|for|gl_|o=|A=|m=|q=)\b)', ';\n    ', s)
def comum(s):
    s = s.replace('cameraPosition-', '-').replace('(cameraPosition', '(vec3(0.)')
    s = s.replace('projectionMatrix*viewMatrix', 'ProjMat*ModelViewMat').replace('viewMatrix', 'ModelViewMat')
    return s
INST = 'in vec3 Position, iX, iY, iZ, iO;\n'
MAT = 'uniform mat4 ModelViewMat, ProjMat;\nvec3 im(vec4 v) { return iX * v.x + iY * v.y + iZ * v.z + iO * v.w; }\n'
v = comum(pega('FOLHAVS'))
v = v.replace('attribute vec4 A,B,C1,C2;varying vec2 U;varying vec4 a,b,c,d;varying float fr;', INST + 'in vec4 A, B, C1, C2;\nout vec2 U;\nout vec4 a, b, c, d;\nout float fr;\n' + MAT)
v = v.replace('void main(){U=uv;', 'void main() {\n    vec3 position = Position;\n    vec2 uv = Position.xy * .5 + .5;\n    U=uv;')
v = v.replace('length(instanceMatrix[0].xyz)', 'length(iX)').replace('length(instanceMatrix[1].xyz)', 'length(iY)')
v = re.sub(r'\(instanceMatrix\*vec4\(((?:[^()]|\([^()]*\))*)\)\)\.xyz', r'im(vec4(\1))', v)
v = re.sub(r'w=instanceMatrix\*vec4\(((?:[^()]|\([^()]*\))*)\);', r'w=vec4(im(vec4(\1)),1.);', v)
assert 'instanceMatrix' not in v, v
f = comum(pega('FOLHAFS'))
def frag(s, entra):
    s = s.replace('void main(){', 'void main() {\n    ', 1).replace('gl_FragColor', 'fragColor')
    return entra + 'out vec4 fragColor;\n' + re.sub(r'\}float ', '}\nfloat ', ruido) + '\n' + s.strip() + '\n'
open(f'{FORA}/souls_mob_folha.vsh', 'w').write(CAB + quebra(v).strip() + '\n')
open(f'{FORA}/souls_mob_folha.fsh', 'w').write(CAB + quebra(frag(f, 'in vec2 U;\nin vec4 a, b, c, d;\nin float fr;\n')))
v = comum(pega('PUFVS')).replace('attribute vec4 dado;varying vec2 p;varying vec4 D;varying vec3 c;void main(){', 'in vec3 Position;\nin vec4 iP, dado;\nin vec3 iC;\nuniform mat4 ModelViewMat, ProjMat;\nout vec2 p;\nout vec4 D;\nout vec3 c;\nvoid main() {\n    vec3 position = Position;\n    ')
v = v.replace('instanceColor', 'iC').replace('(instanceMatrix*vec4(0,0,0,1)).xyz', 'iP.xyz').replace('length(instanceMatrix[0].xyz)', 'iP.w')
assert 'instanceMatrix' not in v
open(f'{FORA}/souls_mob_puf.vsh', 'w').write(CAB + quebra(v).strip() + '\n')
open(f'{FORA}/souls_mob_puf.fsh', 'w').write(CAB + quebra(frag(comum(pega('PUFFS')), 'in vec2 p;\nin vec4 D;\nin vec3 c;\n')))
# loose pieces (stones, bullets, balls): the preview's block shader, lit by the world
open(f'{FORA}/souls_mob_caixa.vsh', 'w').write(CAB + INST + '''in vec3 iN;
in vec4 iC, iL;
uniform mat4 ModelViewMat, ProjMat;
uniform sampler2D Sampler2;
out vec3 vP, vN, vE;
flat out vec4 vC;
flat out vec3 vL;

void main() {
    vec3 w = iX * Position.x + iY * Position.y + iZ * Position.z + iO;
    vE = vec3(length(iX), length(iY), length(iZ));
    vP = (Position + .5) * vE;
    vN = normalize(iX * iN.x / max(vE.x * vE.x, 1e-6) + iY * iN.y / max(vE.y * vE.y, 1e-6) + iZ * iN.z / max(vE.z * vE.z, 1e-6));
    vE = iN;
    vC = iC;
    // iL: block light, sky light, a light of its own, white flash
    vL = iL.z > .5 ? vec3(-1.) : texture(Sampler2, clamp((iL.xy + .5) / 16., .5 / 16., 15.5 / 16.)).rgb;
    vL = iL.w > .5 ? vec3(2.) : vL;
    gl_Position = ProjMat * ModelViewMat * vec4(w, 1.);
}
''')
open(f'{FORA}/souls_mob_caixa.fsh', 'w').write(CAB + '''in vec3 vP, vN, vE;
flat in vec4 vC;
flat in vec3 vL;
out vec4 fragColor;
float h2(vec3 p) { return fract(sin(dot(p, vec3(12.9898, 78.233, 37.719))) * 43758.5453); }

void main() {
    if (vL.x < 0.) {
        fragColor = vC;
        return;
    }
    vec3 q = floor((vP - vE * .01) * 16. + .001), c = vC.rgb * (.90 + .14 * h2(q) + .08 * h2(floor(q / 3.)));
    float l = vN.y > .5 ? 1. : vN.y < -.5 ? .5 : abs(vN.x) > .5 ? .70 : .84;
    c *= l;
    c = mix(c * vec3(.82, .86, 1.02), c, step(.6, l));
    fragColor = vec4(vL.x > 1.5 ? vec3(1.) : c * vL, vC.a);
}
''')
U = [{"name": n, "type": "matrix4x4", "count": 16, "values": [1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1]} for n in ("ModelViewMat", "ProjMat")]
for n in ('folha', 'puf', 'caixa'):
    json.dump({"vertex": f"soulsbattlegrounds:souls_mob_{n}", "fragment": f"soulsbattlegrounds:souls_mob_{n}", "samplers": [{"name": "Sampler2"}] if n == 'caixa' else [], "uniforms": U}, open(f'{FORA}/souls_mob_{n}.json', 'w'), indent=4)
