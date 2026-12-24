#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): Enuma Elish, the vortex in three layers turning against each other (iA = head, tail, spin, flow; iB = seed, fade, mode, heat; iC.x = the blade).
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
uniform sampler2D DepthSampler;
uniform vec2 ScreenSize;
uniform mat4 InverseProj;
uniform float DepthOn;
// how far the scene is along this pixel's ray
float sceneDist(){ if (DepthOn < .5) return 1e6; vec2 u = gl_FragCoord.xy / ScreenSize; float z = texture(DepthSampler, u).r; if (z >= 1.) return 1e6; vec4 v = InverseProj * vec4(vec3(u, z) * 2. - 1., 1.); return length(v.xyz / v.w); }
flat in vec3 fX, fY, fZ, fO; flat in float fL, fR;
#define uHead fA.x
#define uTail fA.y
#define uSpin fA.z
#define uFlow fA.w
#define uSeed fB.x
#define uFade fB.y
#define uMode fB.z
#define uHeat fB.w
#define uBl fC.x
#define uX fX
#define uY fY
#define uZ fZ
#define uO fO
#define uL fL
#define uR fR
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
in vec3 vW;
mat2 rot(float a){ float c = cos(a), s = sin(a); return mat2(c, -s, s, c); }
float rad(float z){ float hug = mix(.27, .21, clamp(z / uBl, 0., 1.)) + .04 * sin(z * 9. - uFlow * 9.) * step(z, uBl);  // na lâmina: colado nela
  if (uMode < .5) { float k = clamp((z - uBl * .5) / (uL - uBl * .5), 0., 1.); return hug + uR * (.34 * pow(k, 1.05) + .66 * pow(k, 3.4)); }       // redemoinho: fino embaixo, abre em boca de nuvem
  float hd = 1. - smoothstep(uHead - uR * 1.1, uHead, z); return hug * smoothstep(uTail - .5, uTail + 1.5, z + .5) + uR * (1. - exp(-max(z - uBl * .55, 0.) * .075)) * (.02 + .98 * sqrt(max(hd, 0.))) * (1. + .10 * sin(z * .16 - uFlow * 1.1)) * smoothstep(uTail - 1., uTail + 14., z + 2.); }
// o eixo serpenteia, mas nasce firme na espada
vec2 axis(float z, float R){ if (uMode < .5) { float a = smoothstep(uBl, 30., z) * smoothstep(8., 40., uL); return a * vec2(sin(z * .085 - uFlow * .55) * 2.6 + sin(z * .21 - uFlow * .9) * .7, cos(z * .07 - uFlow * .45) * 2.4); } float wb = min(max(z - uBl, 0.) * .06, 1.) * R * .13; return vec2(sin(z * .33 - uFlow * 1.9), cos(z * .27 - uFlow * 1.6)) * wb; }
float field(vec3 q, out vec3 e){ e = vec3(0.); float z = q.z; if (z < 0. || z > uL) return 0.; if (uMode > .5 && (z > uHead || z < uTail)) return 0.; float R = rad(z); q.xy += axis(z, R); float r = length(q.xy); float k = r / max(R, .05); if (k > 1.35) return 0.;
  float tw = uMode < .5 ? 6.5 * log(1. + z * .85) : z * .17 + 3.2 * log(1. + z); float lay = k < .34 ? 0. : k < .72 ? 1. : 2.; float dir = lay == 1. ? -1. : 1.; float sp = lay == 0. ? 1.6 : lay == 1. ? 1.2 : .8;
  vec2 xy = rot(dir * (uSpin * sp - tw * (1.3 - .25 * lay))) * q.xy; float s = 1. / max(R, .1);
  vec3 np = vec3(xy * s * 2.3, (uMode < .5 ? 5. * log(1. + z * .22) : z * .085 + .9 * log(1. + z)) - uFlow * (.5 + .35 * (2. - lay)) + lay * 7.3 + uSeed);
  float n = fbm3(np); float rg = 1. - abs(gn(np * vec3(2.3, 2.3, 2.6) + 3.1)) * 2.; rg = pow(clamp(rg, 0., 1.), 4.);
  float shell = lay == 0. ? 1. - smoothstep(.10, .33, k) : lay == 1. ? smoothstep(.34, .44, k) * (1. - smoothstep(.62, .72, k)) : smoothstep(.72, .82, k) * (1. - smoothstep(.95, 1.3, k + n * .25));
  float d = shell * (lay == 0. ? .35 + 1.5 * smoothstep(-.35, .3, n) : (lay == 1. ? 1.9 : 1.9) * smoothstep(-.16, .30, n + rg * .24)); float hf = uMode > .5 ? exp(-pow((uHead - z) / (uR * .9), 2.)) : 0.;
  if (lay == 0.) e = mix(vec3(1.5, .22, .2), vec3(2.6, 1.9, 1.6), smoothstep(.22, .02, k)) * (1. + .5 * n) * uHeat;
  else if (lay == 1.) e = mix(vec3(.14, .0, .012), vec3(1.9, .09, .12), clamp(rg * 1.1 + smoothstep(.08, .6, n) * .38, 0., 1.)) * uHeat;
  else e = mix(vec3(.02, .006, .012), vec3(1.5, .06, .10), clamp(rg * 1.05 - .12, 0., 1.)) * uHeat + vec3(.05, .02, .025);
  e += vec3(1.6, .5, .4) * hf * (.4 + rg); d *= 1. + hf;
  d *= smoothstep(0., uBl * .45, z + n * uBl * .25);                                                                  // começo: brota da guarda, sem borda reta
  if (uMode < .5) { float k2 = z / uL, er = smoothstep(.70, 1., k2 + (k - .5) * .10 * k2); float bn = gn(vec3(xy * s * 1.5, z * .12 - uFlow * .4)) * .5 + .5; d = max(0., d * (1. - er * .2) + er * (1. - er) * 1.3 * bn - er * er * (1.1 * bn + 1.2)); e = mix(e, vec3(.20, .018, .03) * (.5 + 1.5 * bn) + e * .35, er * .75); }  // fim: esgarça e vira nuvem
  return d * uFade; }
void main0(){ vec3 rw = normalize(vW - vec3(0.)), wo = vec3(0.) - uO; vec3 ro = vec3(dot(wo, uX), dot(wo, uY), dot(wo, uZ)), rd = vec3(dot(rw, uX), dot(rw, uY), dot(rw, uZ)); float M = uR * 1.4;
  vec3 inv = 1. / rd, a = (vec3(-M, -M, 0.) - ro) * inv, b = (vec3(M, M, uL) - ro) * inv; vec3 mn = min(a, b), mx = max(a, b); float t0 = max(max(max(mn.x, mn.y), mn.z), 0.), t1 = min(min(mx.x, mx.y), mx.z);
  t1 = min(t1, sceneDist()); if (t1 <= t0) discard;
  const int S = 118; float t = t0, jt = fract(sin(dot(gl_FragCoord.xy, vec2(12.9898, 78.233))) * 43758.5453); vec3 acc = vec3(0.); float Tr = 1.; bool was = false;
  // passo se adapta: anda rápido fora do redemoinho e bem miúdo onde ele é fino, senão a base vira grão
  for (int i = 0; i < S; i++) { if (t >= t1) break; vec3 p = ro + rd * t, e; float R = rad(p.z), o = length(p.xy + axis(p.z, R)) - R * 1.36; if (o > 0.) { t += max(o * .55, .02 + R * .03); was = false; continue; } float st = max(R * (uMode > .5 ? .058 : .085), .012 + t * .0011); if (!was) { was = true; t += st * jt; continue; }
    float d = field(p, e); if (d > .003) { float al = 1. - exp(-d * st * 3.4 / max(R * 1.02, .05)); acc += Tr * al * e; Tr *= 1. - al; if (Tr < .02) break; } t += st; }
  float al = 1. - Tr; if (al < .004) discard; fragColor = vec4(acc, al); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
