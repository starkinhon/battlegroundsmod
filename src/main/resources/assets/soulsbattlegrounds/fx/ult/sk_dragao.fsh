#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme,uPele;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform float Mat,Time,A,Op,Sem,uPasse; in vec3 vN,vV,vO,vW; in vec4 vC; out vec4 o;
float risco(vec3 p, float e) { float a = gn(p), b = gn(p * 1.9 + 7.3); return ss(e, 0., abs(a + b * .45)); }
// telhas do corpo em (volta, comprimento): devolve (sulco 0..1, altura 0..1, barriga); K = fileiras por unidade
vec3 escama() {
    float a = atan(vO.x, vO.y), e = vO.z / .235, f0 = floor(e), h = 0., b = ss(2.00, 2.18, abs(a)), r = length(vO.xy), dorso = ss(.34, .20, abs(a));
    for (int k = 0; k < 2; k++) { float f = f0 + float(k), u = a / 6.2831853 * 14. + .5 * mod(f, 2.); u = abs(u - floor(u + .5)) * 2.; float v = (e - f + 1.) * .5; h = max(h, (1.30 - length(vec2(u * 1.02, (1. - v) * 1.25))) * (.45 + .55 * (1. - v)) * step(0., 1.30 - length(vec2(u * 1.02, (1. - v) * 1.25)) - .22)); }
    float pl = abs(fract(vO.z / .26) - .5) * 2., t = mix(h / .62, 1. - .85 * ss(.72, .98, pl), b); float lon = ss(.012, .004, fwidth(e) * .1);
    return vec3(mix(ss(.62, .30, h) * (1. - b) + b * ss(.80, .98, pl), .25, 1. - lon) * (1. - dorso * .8), clamp(t, 0., 1.), b);
}

// o corpo é luz: pele azul que deixa ver através, e quem desenha o dragão são os fios brancos (beirada, telhas e veios que pulam)
vec4 raio() {
    int m = int(Mat + .5); vec3 N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N;
    float ao = vC.x, qu = vC.y * 2. - 1., nv = clamp(dot(N, V), 0., 1.), t = floor(Time * 18.);
    vec3 q = vec3(vO.xy * 1.35, vO.z * .60 + Time * 2.2) + Sem * .37; float n = fbm4(q + fbm3(q * .8) * 1.1);
    vec3 r1 = vec3(vO.xy * 1.5, vO.z * .8 + Time * 3.) + vec3(t * .37, t * .11, 0.); float ra = risco(r1 * .8, .030) * ss(-.05, .30, fbm3(q * .5 + t * .7));
    float beira = ss(.40, .06, nv), telha = 0.; if (m == 1) { vec3 es = escama(); telha = es.x * .55 * (1. - es.z * .5); }
    float luz = beira * .95 + ra * .80 + ss(.15, .8, qu) * .55 + telha * .42 + max(n, 0.) * .10;
    if (m == 3) luz = max(luz, .80); if (m == 5) luz = 1.5; if (m == 6 || m == 2) luz += .12; if (m == 4) luz = .12 + .5 * max(n, 0.);
    vec3 c = mix(vec3(.012, .085, .40), vec3(.06, .36, 1.05), ss(-.35, .55, n + (nv - .5) * .4)); c *= mix(.30, 1., ao);
    c = mix(c, vec3(.26, .74, 1.35), ss(.22, .60, luz)); c = mix(c, vec3(1.12, 1.35, 1.50), ss(.62, 1.05, luz));
    float pisca = .86 + .26 * fract(sin(t * 12.9898 + Sem) * 43758.5453), rabo = ss(-13.2, -10.2, vO.z + n * 2.4), al = mix(.70, 1., ss(.1, .6, luz)) * rabo;
    return vec4(c * pisca, al * Op * A);
}
vec4 halo() { vec3 N = normalize(vN), V = normalize(vV); float nv = abs(dot(N, V)), k = nv * nv * ss(-13.2, -10.5, vO.z); return vec4(vec3(.07, .34, 1.15) * k * .16 * Op * A, 0.); }
vec4 fios() { vec3 N = normalize(vN), V = normalize(vV); float t = floor(Time * 20.), rim = 1. - abs(dot(N, V)); vec3 p = vec3(vO.xy * 1.05, vO.z * .62 + Time * 4.) + vec3(t * .61, -t * .23, t * .17); float f = max(risco(p * .7, .026), 0.); return vec4(vec3(.75, 1.15, 1.6) * f * rim * .55 * Op * A * ss(-13.2, -10.5, vO.z), 0.); }
void main(){ if(uPasse>.5&&!gl_FrontFacing) discard; if(uPasse<-.5) o=vec4(0.); else if(uPasse>1.5) o=fios(); else if(uPasse>.5) o=halo(); else { vec4 c=raio(); o=vec4(c.rgb*c.a,c.a); } }
