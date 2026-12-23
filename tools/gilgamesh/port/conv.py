import re,os,json
OUT=__import__('os').path.dirname(__import__('os').path.abspath(__file__))+'/../../../src/main/resources/assets/soulsbattlegrounds/shaders/core/'
LIC='// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.\n// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.\n'
rd=lambda n:open('sh/'+n).read()
g=rd('gate.f'); NZ=g[:g.index('varying vec2 vUv')].strip()+'\n'
VH='''in vec3 Position;
in vec3 Normal;
in vec4 Color;
in vec3 Smooth;
in vec2 UV0;
// one instance: its matrix (camera-relative) and three numbers of its own
in vec4 iM0, iM1, iM2, iM3, iA, iB, iC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
#define iM mat4(iM0, iM1, iM2, iM3)
flat out vec4 fA, fB, fC;
'''
FH='''flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
'''
DEPTH='''uniform sampler2D DepthSampler;
uniform vec2 ScreenSize;
uniform mat4 InverseProj;
uniform float DepthOn;
// how far the scene is along this pixel's ray
float sceneDist(){ if (DepthOn < .5) return 1e6; vec2 u = gl_FragCoord.xy / ScreenSize; float z = texture(DepthSampler, u).r; if (z >= 1.) return 1e6; vec4 v = InverseProj * vec4(vec3(u, z) * 2. - 1., 1.); return length(v.xyz / v.w); }
'''
PAL='''const vec3 PC[18] = vec3[18](vec3(.50, .20, .02), vec3(1.0, .60, .11), vec3(1.45, 1.22, .74), vec3(.05, .0, .012), vec3(1.05, .035, .07), vec3(1.7, 1.0, .9), vec3(.03, .11, .42), vec3(.24, .58, 1.15), vec3(1.15, 1.38, 1.6),
    vec3(.74, .42, .10), vec3(.98, .68, .24), vec3(1.4, 1.28, 1.), vec3(.03, 0., .008), vec3(.62, .012, .035), vec3(1.7, 1., .9), vec3(.03, .11, .42), vec3(.24, .58, 1.15), vec3(1.15, 1.38, 1.6));
'''
def pal(off,sel): return f'#define uC0 PC[int({sel}) * 3 + {off}]\n#define uC1 PC[int({sel}) * 3 + {off+1}]\n#define uC2 PC[int({sel}) * 3 + {off+2}]\n'
def body(s): # strip noise, fog, palette uniforms
    i=s.find('float fbm4(')
    if i>=0: s=s[s.index('\n',i)+1:]
    j=s.find('vec3 applyFog(')
    if j>=0:
        k=s.index('* 0.92); }',j)+len('* 0.92); }'); s=s[:s.index('uniform vec3 uFogC')]+s[k:]
    s=s.replace('uniform vec3 uC0, uC1, uC2;','')
    s=re.sub(r'applyFog\((\w+), \w+\)',r'\1',s); s=s.replace('applyFog(liq(normalize(vNw), normalize(cameraPosition - vP), vP), vP)','liq(normalize(vNw), normalize(cameraPosition - vP), vP)')
    s=re.sub(r'\buniform (float|vec2|vec3|vec4|sampler2D) [^;]+;','',s); s=re.sub(r'#include <[^>]+>','',s)
    return s
def fix(s,vert):
    s=re.sub(r'\bvarying\b','out' if vert else 'in',s); s=re.sub(r'\battribute [^;]+;','',s) if vert else s
    s=s.replace('gl_FragColor','fragColor').replace('texture2D(','texture(').replace('cameraPosition','vec3(0.)')
    s=s.replace('modelViewMatrix * instanceMatrix','ModelViewMat * iM').replace('modelViewMatrix','ModelViewMat * iM').replace('modelMatrix * instanceMatrix','iM').replace('modelMatrix','iM').replace('instanceMatrix[1]','iM1').replace('mat3(instanceMatrix)','mat3(iM)').replace('instanceMatrix','iM')
    s=s.replace('normalMatrix * mat3(iM)','mat3(ModelViewMat) * mat3(iM)').replace('normalMatrix','mat3(ModelViewMat) * mat3(iM)').replace('projectionMatrix','ProjMat').replace('viewMatrix','ModelViewMat')
    if vert:
        s=re.sub(r'\bposition\b','Position',s); s=re.sub(r'\bnormal\b','Normal',s); s=re.sub(r'\buv\b','UV0',s)
        s=re.sub(r'void main\(\)\s*\{','void main() {\n    fA = iA; fB = iB; fC = iC;\n    ',s)
    else:
        s=s.replace('void main(){','void main0(){',1).replace('void main() {','void main0(){',1)
        s+='\nvoid main() {\n    main0();\n    // the bloom layer keeps only what is bright enough to glow\n    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }\n}\n'
    return s
U=[('ModelViewMat','matrix4x4',16),('ProjMat','matrix4x4',16)]
def emit(name,desc,v,f,vd='',fd='',noise=True,vnoise=False,depth=False,extra=[]):
    vs='#version 150\n'+LIC+'\n// '+desc+'\n'+VH+('uniform float GameT;\n' if 'GameT' in v+vd else '')+vd+(NZ if vnoise else '')+fix(v,True).strip()+'\n'
    fs='#version 150\n'+LIC+'\n// '+desc+'\n'+FH+(DEPTH if depth else '')+fd+(NZ if noise else '')+fix(f,False).strip()+'\n'
    open(OUT+name+'.vsh','w').write(vs); open(OUT+name+'.fsh','w').write(fs)
    I=[1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1]
    us=[dict(name=n,type='matrix4x4',count=16,values=I) for n in ['ModelViewMat','ProjMat']+(['InverseProj'] if depth else [])]
    us+=[dict(name=n,type='float',count=1,values=[0.0]) for n in ['GameT','Bloom']+(['DepthOn'] if depth else [])]
    if depth: us.append(dict(name='ScreenSize',type='float',count=2,values=[1.0,1.0]))
    json.dump(dict(vertex='soulsbattlegrounds:'+name,fragment='soulsbattlegrounds:'+name,samplers=[dict(name='DepthSampler')] if depth else [],uniforms=us),open(OUT+name+'.json','w'),indent=2)
    print(name,len(fs))
P='Gilgamesh, port of the approved preview (forja/gilgamesh-kit): '
D=lambda **k:''.join(f'#define {a} {b}\n' for a,b in k.items())
b=lambda n:body(rd(n))
emit('souls_gg_gate',P+'a portal, liquid gold with waves (iA = open, seed, seconds, kick).',b('gate.v').replace('vG = aG','vG = iA').replace('mat4(aM0, aM1, aM2, aM3)','modelMatrix'),b('gate.f'))
emit('souls_gg_glow',P+'the glow round a portal: tongues of light in its plane (iB.y 0) and a round halo (1).',re.sub(r'\baM([0-3])\b',r'iM\1',b('glow.v').replace('vG = aG','vG = iA')),b('glow.f'),D(uR='iB.x',uB='iB.y',uGl='iB.z'),D(uR='fB.x',uB='fB.y',uGl='fB.z'))
emit('souls_gg_trail',P+'the golden air behind a flying weapon.',b('trail.v').replace('vC = aC','vC = iB.xyz').replace('vT = aT','vT = iA.xyz'),b('trail.f'))
emit('souls_gg_halo',P+'the halo of a weapon of light: its silhouette blown up (iC.x), pushed back in depth.',re.sub(r'\baS\b','Smooth',b('halo.v').replace('aFx','iA').replace('aN;','iB.xyz;')),b('halo.f').replace('uLuz > 1.5','true'),D(uG='iC.x'),D(uG='fC.x',uLT='GameT',uDis='fC.y'),noise=False)
emit('souls_gg_luz',P+'Luz do Tesouro, a burst of light raymarched in its box (iA = center, radius; iB = life, seed, beams, in the air; iC.x = palette).',b('luz.v'),b('luz.f').replace('float zb = texture2D(uDepth, gl_FragCoord.xy / uRes).x; if (zb < 1.) t1 = min(t1, uNear * uFar / (uFar - zb * (uFar - uNear)) / max(dot(rd, uCamF), 1e-3));','t1 = min(t1, sceneDist());'),'',PAL+pal(9,'fC.x')+D(uE='fA.xyz',uR='fA.w',uLife='fB.x',uSeed='fB.y',uBeam='fB.z',uAir='fB.w',uBmin='(fA.xyz - vec3(fA.w * 1.22, fB.w > .5 ? fA.w * 1.22 : fA.w * .06, fA.w * 1.22))',uBmax='(fA.xyz + vec3(fA.w * 1.22))'),depth=True)
emit('souls_gg_brilho',P+'the light version of the burst, one card facing the camera.',b('brilho.v').replace('aO','iA').replace('aP','iB').replace('vC0 = aC0.rgb; vC1 = aC1.rgb; vC2 = aC2.rgb;','').replace('out vec3 vQ','out vec3 vQ').replace('vC0, vC1, vC2','vC0'),b('brilho.f').replace('varying vec3 vQ, vC0, vC1, vC2;','varying vec3 vQ;').replace('vC0','uC0').replace('vC1','uC1').replace('vC2','uC2'),'',PAL+pal(9,'fC.x'))
emit('souls_gg_crown',P+'Ouro Liquido, the crown of molten gold (iA = radius, height, life, seed; iB = layer, detail, palette).',b('crown.v'),b('crown.f'),D(uR='iA.x',uH='iA.y',uLife='iA.z',uSeed='iA.w',uLay='iB.x',uDt='iB.y'),PAL+pal(0,'fB.z')+D(uLife='fA.z',uSeed='fA.w',uDt='fB.y'),vnoise=True)
emit('souls_gg_drop',P+'a drop of the molten gold (iA = seed, palette).',b('drop.v').replace('aC.x','iA.x'),b('drop.f'),'',PAL+pal(0,'fA.y'),vnoise=True)
emit('souls_gg_ghost',P+'Coroa de Laminas, a weapon made of light opening out of a hit (iA = life, palette, seed; iB.x = its length).',b('ghost.v').replace('vB = aB','vB = iA').replace('min(color, vec3(1.))','min(Color.rgb, vec3(1.))'),b('ghost.f'),'',D(uL='fB.x'))
emit('souls_gg_selo',P+'Selo Cuneiforme, shells of writing in light (iA = life, seed, layer, in the air; iB = seconds, palette).',b('selo.v'),b('selo.f'),'',PAL+pal(0,'fB.y')+D(uLife='fA.x',uSeed='fA.y',uLay='fA.z',uAir='fA.w',uT='fB.x'))
emit('souls_gg_onda',P+'Onda do Rei, the shell of the shockwave (iA = life, seconds, seed).',b('onda.v'),b('onda.f'),'',D(uK='fA.x',uT='fA.y',uS='fA.z'))
emit('souls_gg_flash',P+'a flash on a hit (iA = strength, seed; iB = color).',b('flash.v'),b('flash.f'),'',D(uA='fA.x',uSeed='fA.y',uColor='fB.xyz'))
vf=b('vortex.f'); vf=vf.replace('float zb = texture2D(uDepth, gl_FragCoord.xy / uRes).x; if (zb < 1.) t1 = min(t1, uNear * uFar / (uFar - zb * (uFar - uNear)) / max(dot(rw, uCamF), 1e-3));','t1 = min(t1, sceneDist());'); i=vf.index('float fk = smoothstep'); vf=vf[:i]+'gl_FragColor = vec4(acc, al); }'
emit('souls_gg_vortex',P+'Enuma Elish, the vortex in three layers turning against each other (iA = head, tail, spin, flow; iB = seed, fade, mode, heat; iC.x = the blade).',b('vortex.v').replace('void main(){','flat out vec3 fX, fY, fZ, fO; flat out float fL, fR; void main(){ fX = normalize(iM0.xyz); fY = normalize(iM1.xyz); fZ = normalize(iM2.xyz); fL = length(iM2.xyz); fR = length(iM0.xyz) / 2.8; fO = iM3.xyz - iM2.xyz * .5;'),vf,'','flat in vec3 fX, fY, fZ, fO; flat in float fL, fR;\n'+D(uHead='fA.x',uTail='fA.y',uSpin='fA.z',uFlow='fA.w',uSeed='fB.x',uFade='fB.y',uMode='fB.z',uHeat='fB.w',uBl='fC.x',uX='fX',uY='fY',uZ='fZ',uO='fO',uL='fL',uR='fR'),depth=True)
emit('souls_gg_tear',P+'the tear in space, the starry void inside (iA = open, seed, seconds).',b('tear.v'),b('tear.f'),D(uOpen='iA.x',uSeed='iA.y'),D(uSeed='fA.y',uTime='fA.z'),vnoise=True)
emit('souls_gg_glass',P+'Espelho do Rei, the glass (iA = seconds, hit).',b('glass.v'),b('glass.f'),'',D(uTime='fA.x',uHit='fA.y'))
emit('souls_gg_ea',P+'Ea, a cylinder of the blade (iA = heat, seconds, which; iB = the plane of the portal it comes out of).',b('eacyl.v').replace('vec4 mvPosition = mv;','vCl = dot(iB.xyz, (modelMatrix * vec4(position, 1.)).xyz) + iB.w;').replace('void main(){','varying float vCl; void main(){'),b('eacyl.f').replace('void main(){','varying float vCl; void main(){ if (vCl < 0.) discard;'),'',D(uHot='fA.x',uTime='fA.y',uK='fA.z'))
emit('souls_gg_leaf',P+'Vimana, a feather of emerald (iA = seconds, damage, dissolve).',b('leaf.v'),b('leaf.f').replace('gl_FragColor','gl_FragColor'),'',D(uTime='fA.x',uLuz='1.',uDmg='fA.y',uDis='fA.z'))
emit('souls_gg_leafglow',P+'Vimana, the green light round a feather.',b('leafg.v'),b('leafg.f'),'',D(uLuz='1.'),noise=False)
emit('souls_gg_jet',P+'Vimana, the engines\' jet (iA.x = seconds).',b('jet.v'),b('jet.f'),'',D(uTime='fA.x'))
# neon: weapons, the hilt, the ship
NE=open('/root/gil/src/4arsenal.js').read(); i=NE.index('vec3 neon('); neon=NE[i:NE.index('return c; }',i)+len('return c; }')]
neon=neon.replace('uLuz > 1.5 ? vNe : vec3(1., .47, .03)','fB.xyz').replace('uLuz < 1.5 && ','').replace('uLT','GameT')
S5=open('/root/gil/src/5ea.js').read(); i=S5.index('shipM.userData.out = `')+len('shipM.userData.out = `'); ship=S5[i:S5.index('`',i)]
ship=ship.replace('if (uLuz > .5) {','{',1).replace('vM.y > .3','false').replace('vM.x < .1','isRed').replace('vColor','vCo').replace('uLT','GameT').replace('normalize(normal)','N').replace('normalize(vViewPosition)','V')
HQ='float hq(vec2 p){ return fract(sin(dot(p, vec2(12.98, 78.23))) * 43758.5); } float nq(vec2 p){ vec2 i = floor(p), f = fract(p); f = f * f * (3. - 2. * f); return mix(mix(hq(i), hq(i + vec2(1, 0)), f.x), mix(hq(i + vec2(0, 1)), hq(i + vec2(1, 1)), f.x), f.y); }\nfloat hh3(vec3 p){ return fract(sin(dot(p, vec3(127.1, 311.7, 74.7))) * 43758.5453); }\n'
V='varying vec3 vN, vV, vCo, vLo; flat varying float vKd; varying float vCl;\nvoid main(){ vLo = position; vCo = Color.rgb; vKd = floor(Color.a * 25.5 + .5); vec4 w = modelMatrix * vec4(position, 1.); vCl = dot(iC.xyz, w.xyz) + iC.w; vec4 mv = viewMatrix * w; vN = normalMatrix * normal; vV = -mv.xyz; gl_Position = projectionMatrix * mv; }'
Fi='varying vec3 vN, vV, vCo, vLo; flat varying float vKd; varying float vCl;\n'
emit('souls_gg_neon',P+'a weapon made of light, golden neon (iA = cut at the portal, dissolve, heat, seed; iB = color; iC = cutting plane).',V,Fi+HQ+neon+'''
void main(){ if (vLo.y < vFx.x || vCl < 0.) discard; float dn = hh3(floor(vLo / .041) + floor(vFx.w * 97.)) * .75 + .25 * smoothstep(0., 3.6, vLo.y); if (dn < vFx.y) discard;
  vec3 N = normalize(vN), V = normalize(vV); vec3 c = neon(N, V, vCo, vKd, vLo / .082);
  c += vec3(1., .68, .2) * (exp(-max(vLo.y - vFx.x, 0.) * 3.2) * step(-50., vFx.x) * 1.3 + step(.001, vFx.y) * smoothstep(.16, 0., dn - vFx.y) * 2.2 + vFx.z); gl_FragColor = vec4(c, 1.); }''','',D(vFx='fA'),noise=False)
emit('souls_gg_ship',P+'Vimana, the hull and the gold of the feathers in neon (iA = damage, dissolve).',V,Fi+HQ+neon+'''
void main(){ vec3 N = normalize(vN), V = normalize(vV), vPx = vLo / .082; float kd = vKd; bool isRed = kd == 9.; vec4 vFx = vec4(0.);
'''+ship+'\n fragColor.a = 1.; }','',D(uDmg='fA.x',uDis='fA.y'),noise=False)
emit('souls_gg_metal',P+'plain metal for the chains and the mirror\'s frame (iB = tint; iC = light of the place).',V,Fi+'''void main(){ vec3 N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N; mat3 inv = transpose(mat3(ModelViewMat)); vec3 R = inv * reflect(-V, N), W = inv * N; float s = R.y * .5 + .5;
  vec3 env = mix(vec3(.20, .12, .08), vec3(.62, .50, .42), smoothstep(.25, .55, s)); env = mix(env, vec3(.42, .46, .66), smoothstep(.6, 1., s)); env += vec3(2.2, 1.8, 1.2) * pow(max(dot(R, normalize(vec3(-.5, .6, .6))), 0.), 22.) + vec3(.9, .85, .95) * pow(max(dot(R, normalize(vec3(.8, .35, -.4))), 0.), 14.);
  float f = pow(1. - max(dot(N, V), 0.), 3.); vec3 c = vCo * fB.xyz * (env * 1.25 + .22 + .25 * max(W.y, 0.)) + f * .25 * vCo; if (vKd == 6.) c = vCo * fB.xyz * (.55 + 1.2 * pow(max(dot(N, V), 0.), 3.)) + .4 * pow(max(dot(R, normalize(vec3(-.5, .6, .6))), 0.), 30.);
  gl_FragColor = vec4(c * mix(1., fC.w, .55), 1.); }'''.replace('fC.w','fA.x'),'','',noise=False)
emit('souls_gg_dust',P+'dust, gold motes and smoke (iA = place, size; iB = color, strength).','varying vec2 vQ; void main(){ vQ = position.xy; vec4 c = viewMatrix * vec4(iA.xyz, 1.); c.xy += position.xy * iA.w * .5; gl_Position = projectionMatrix * c; }','varying vec2 vQ; void main(){ float d = length(vQ); if (d > 1.) discard; float a = (1. - d * d) * fB.w; float lit = .82 + .125 * vQ.y; gl_FragColor = vec4(fB.rgb * lit * a, a * fC.x); }',noise=False)
emit('souls_gg_silhueta',P+'Sha Naqba Imuru, the golden silhouette that goes ahead (iA = seconds, strength).','varying vec3 vN, vV, vO; void main(){ vec4 w = modelMatrix * vec4(position, 1.); vO = position; vec4 mv = viewMatrix * w; vN = normalMatrix * normal; vV = -mv.xyz; gl_Position = projectionMatrix * mv; }','varying vec3 vN, vV, vO; void main(){ float f = 1. - abs(dot(normalize(vN), normalize(vV))); float n = gn(vO * 3. + fB.xyz + vec3(0., -fA.x * 2., 0.)) * .5 + .5; float a = (.22 + .5 * smoothstep(.35, .8, n) + f * .5) * fA.y; gl_FragColor = vec4(mix(vec3(1., .6, .15), vec3(1., .92, .6), n) * a, a * .3); }')
# lamps pass
LN=28; N4=7
lu=f'''#version 150
{LIC}
// Gilgamesh: at night everything of his that is light lights the world like a yellow lantern (preview src/47luz.js).
// Each pixel's place comes back from the depth; up to {LN} lamps, four to a matrix (Lp = place and radius, Lc = color).
uniform sampler2D DiffuseSampler;
uniform sampler2D DepthSampler;
uniform mat4 InverseProj;
uniform mat4 ViewToWorld;
uniform vec2 Texel;
uniform float Count;
uniform float Amount;
{chr(10).join(f'uniform mat4 Lp{i};' for i in range(N4))}
{chr(10).join(f'uniform mat4 Lc{i};' for i in range(N4))}
in vec2 uv;
out vec4 fragColor;
vec3 at(vec2 u) {{ vec4 v = InverseProj * vec4(vec3(u, texture(DepthSampler, u).r) * 2. - 1., 1.); return (ViewToWorld * vec4(v.xyz / v.w, 1.)).xyz; }}
vec3 lamp(vec4 lp, vec3 lc, vec3 P, vec3 N, vec3 V) {{ vec3 L = lp.xyz - P; float d = length(L), k = max(0., 1. - d / max(lp.w, .01)); if (k <= 0.) return vec3(0.); L /= max(d, .01); float df = max(0., (dot(N, L) + .18) / 1.18); float sp = pow(max(dot(N, normalize(L + V)), 0.), 24.) * .35; return lc * k * k * (df + sp); }}
vec3 four(mat4 p, mat4 c, vec3 P, vec3 N, vec3 V) {{ return lamp(p[0], c[0].rgb, P, N, V) + lamp(p[1], c[1].rgb, P, N, V) + lamp(p[2], c[2].rgb, P, N, V) + lamp(p[3], c[3].rgb, P, N, V); }}
void main() {{
    vec3 c = texture(DiffuseSampler, uv).rgb;
    fragColor = vec4(c, 1.);
    if (texture(DepthSampler, uv).r >= .99999) return;
    vec3 P = at(uv), dx0 = at(uv + vec2(Texel.x, 0.)) - P, dx1 = P - at(uv - vec2(Texel.x, 0.)), dy0 = at(uv + vec2(0., Texel.y)) - P, dy1 = P - at(uv - vec2(0., Texel.y));
    vec3 dx = dot(dx0, dx0) < dot(dx1, dx1) ? dx0 : dx1, dy = dot(dy0, dy0) < dot(dy1, dy1) ? dy0 : dy1, N = normalize(cross(dx, dy)), V = normalize(-P);
    if (dot(N, V) < 0.) N = -N;
    vec3 sum = four(Lp0, Lc0, P, N, V);
{chr(10).join(f'    if (Count > {i*4}.5) sum += four(Lp{i}, Lc{i}, P, N, V);' for i in range(1,N4))}
    float lu = dot(c, vec3(.3, .59, .11));
    // the night of the game is darker than the preview's: the color of the block comes from what is left of it, lifted
    vec3 alb = clamp(c / max(lu, .02) * clamp(lu * 2.6 + .16, 0., .62), 0., 1.);
    float own = 1. - smoothstep(.60, .92, lu);
    sum *= Amount * .55;
    float m = max(sum.r, max(sum.g, sum.b));
    sum *= (1. - exp(-m)) / max(m, 1e-3);
    fragColor = vec4(c + alb * sum * 1.05 * own, 1.);
}}
'''
open(OUT+'souls_gg_lamps.fsh','w').write(lu)
ki=json.load(open(OUT+'fx_ki_light.json')); I=[1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1]
us=[u for u in ki['uniforms'] if u['name'] in('InverseProj','ViewToWorld','ModelViewMat','ProjMat')]+[dict(name='Texel',type='float',count=2,values=[0.0,0.0])]+[dict(name=n,type='float',count=1,values=[0.0]) for n in('Count','Amount')]+[dict(name=f'{a}{i}',type='matrix4x4',count=16,values=I) for a in('Lp','Lc') for i in range(N4)]
json.dump(dict(vertex=ki['vertex'],fragment='soulsbattlegrounds:souls_gg_lamps',samplers=ki['samplers'],uniforms=us),open(OUT+'souls_gg_lamps.json','w'),indent=2)
