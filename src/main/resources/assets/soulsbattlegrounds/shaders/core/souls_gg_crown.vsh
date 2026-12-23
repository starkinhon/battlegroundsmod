#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): Ouro Liquido, the crown of molten gold (iA = radius, height, life, seed; iB = layer, detail, palette).
in vec3 Position;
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
#define uR iA.x
#define uH iA.y
#define uLife iA.z
#define uSeed iA.w
#define uLay iB.x
#define uDt iB.y
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
out vec3 vP, vNw; out vec2 vU;
vec3 sf(vec2 u){ float a = u.x * 6.28318; vec3 c = vec3(cos(a), sin(a), 0.); float f = gn(vec3(c.xy * 1.5 * uDt, uSeed)) * .7 + gn(vec3(c.xy * 3.1 * uDt, uSeed + 4.)) * .6; f = .30 + .95 * smoothstep(-.25, .55, f); f *= 1. + min(uDt - 1., 1.) * (.55 * gn(vec3(c.xy * 3.7 * uDt, uSeed + 8.)) + .25 * gn(vec3(c.xy * 1.2, uSeed + 2.)));
  float up = 1. - pow(1. - min(1., uLife * 3.2), 2.6), dn = smoothstep(.30, 1., uLife); float h = uH * u.y * f * up * (1. - dn * .92) * (1. - .16 * u.y * u.y);
  float r = uR * (.30 + .24 * up + (.10 + .42 * up + .22 * dn) * pow(u.y, 1.7) * (.7 + .5 * f)) * (1. - .22 * uLay); r *= 1. + .07 * gn(vec3(c.xy * 3., u.y * 3. - uLife * 5. + uSeed)) ; a += .10 * gn(vec3(c.xy * 2., u.y * 2. + uSeed)); return vec3(cos(a) * r, h, sin(a) * r); }
void main() {
    fA = iA; fB = iB; fC = iC;
     vec2 u = UV0; vec3 p = sf(u), px = sf(u + vec2(.004, 0.)), py = sf(u + vec2(0., .02)); vNw = normalize(cross(py - p, px - p)); vU = u; vec4 w = iM * vec4(p, 1.); vNw = normalize(mat3(iM) * vNw); vP = w.xyz; gl_Position = ProjMat * ModelViewMat * w; }
