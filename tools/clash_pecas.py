# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
# As peças do clash que não vêm prontas da prévia: os jatos e o clarão do Goku com as cores de todos os golpes (cl_jato, cl_luz),
# o corpo que vira cinza (cl_corpo), as lascas dele (cl_lasca) e o sol atrás (cl_sol).
# Uso: python3 tools/clash_pecas.py (na raiz do repositório, depois de extrair cl_nucleo da prévia)
import re
D = 'src/main/resources/assets/soulsbattlegrounds/fx/ult/'
le = lambda n: open(D + n, encoding='utf-8').read()
nu = le('cl_nucleo.vsh').split('\n')
cor = next(l for l in nu if l.startswith('uniform int uPal'))
luz = next(l for l in nu if l.startswith('vec4 luz('))
for de, para in (('gk_jato', 'cl_jato'), ('gk_luz', 'cl_luz')):
    for e in ('.vsh', '.fsh'):
        L = le(de + e).split('\n')
        i = next(k for k, l in enumerate(L) if l.startswith('uniform int uPal'))
        j = next(k for k, l in enumerate(L) if l.startswith('vec4 luz('))
        L[i], L[j] = cor, luz
        open(D + para + e, 'w', encoding='utf-8').write('\n'.join(L))
i = next(k for k, l in enumerate(nu) if l.startswith('uniform int uPal'))
nota = [k for k, l in enumerate(nu) if 'extrair-clash' in l][0]
def topo(texto):
    c = nu[:i]
    c[nota] = '// ' + texto + ' (tools/clash_pecas.py).'
    return '\n'.join(c) + '\n'
sem = lambda s: '\n'.join(l for l in s.split('\n') if not l.startswith('uniform mat4 projectionMatrix'))
def grava(n, texto, v, f):
    t = topo(texto)
    open(D + n + '.vsh', 'w', encoding='utf-8').write(t + v + '\n')
    open(D + n + '.fsh', 'w', encoding='utf-8').write(sem(t) + f + '\n')
grava('cl_sol', 'The light behind who is being erased, facing the eye',
 'uniform vec4 uO; out vec2 vP; out float vY; void main(){ vP=position.xy*2.; vec3 r=vec3(viewMatrix[0][0],viewMatrix[1][0],viewMatrix[2][0]), u=vec3(viewMatrix[0][1],viewMatrix[1][1],viewMatrix[2][1]); vec3 w=uO.xyz+(r*vP.x+u*vP.y)*uO.w; vY=w.y; gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }',
 'uniform vec3 uCor; uniform float uPiso; in vec2 vP; in float vY; out vec4 o; void main(){ float r=length(vP), a=smoothstep(1.,.42,r); a*=a*smoothstep(.02,1.5,vY-uPiso); if(a<.003) discard; o=vec4(mix(vec3(1.35),uCor,smoothstep(.12,.85,r))*a,a); }')
grava('cl_corpo', 'Who is being erased: dark against the light, coming apart in bits',
 'uniform mat4 modelMatrix; in vec2 uv; in vec3 normal; out vec2 vUv; out vec3 vN; void main(){ vUv=uv; vN=normal; gl_Position=projectionMatrix*viewMatrix*modelMatrix*vec4(position,1.); }',
 'uniform sampler2D uSkin; uniform float uVida,uTinta; in vec2 vUv; in vec3 vN; out vec4 o; void main(){ vec4 t=texture(uSkin,vUv); if(t.a<.3) discard; vec3 p=vec3(floor(vUv*128.),0.); float k=h1(p+3.)-(uVida*1.15-.15); if(uVida>0.&&k<0.) discard; vec3 c=t.rgb*uTinta*(.8+.2*vN.y); if(uVida>0.) c+=vec3(1.5,1.35,1.15)*ss(.05,.0,k)*.8; o=vec4(c,1.); }')
grava('cl_lasca', 'The bits of who is being erased',
 'in vec4 aA,aB; void main(){ vec3 a=aB.xyz; vec3 c=cos(a), s=sin(a); vec3 p=position*aA.w; p=vec3(p.x,c.x*p.y-s.x*p.z,s.x*p.y+c.x*p.z); p=vec3(c.y*p.x+s.y*p.z,p.y,c.y*p.z-s.y*p.x); p=vec3(c.z*p.x-s.z*p.y,s.z*p.x+c.z*p.y,p.z); gl_Position=projectionMatrix*viewMatrix*vec4(aA.xyz+p,1.); }',
 'out vec4 o; void main(){ o=vec4(.051,.039,.063,1.); }')
