#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): the tear in space, the starry void inside (iA = open, seed, seconds).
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
#define uOpen iA.x
#define uSeed iA.y
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
out vec3 vW, vN, vO; void main() {
    fA = iA; fB = iB; fC = iC;
     vec3 p = Position; vO = p; float t = p.z; float j = gn(vec3(t * 5., uSeed, 1.)) * .32 + gn(vec3(t * 13., uSeed, 4.)) * .16 + gn(vec3(t * 29., uSeed, 9.)) * .07; float up = abs(p.y); p.y *= 1. + j + .12 * gn(vec3(t * 41., 2., uSeed)); p.y += .16 * gn(vec3(t * 3.2, 5., uSeed)); p.x *= (1. + .35 * gn(vec3(t * 9., p.y * 4., uSeed))); p.x += .5 * gn(vec3(t * 2.4, p.y * 1.2, uSeed + 3.)); p.xy *= uOpen;
  vec4 w = iM * vec4(p, 1.); vW = w.xyz; vN = normalize(mat3(iM) * (Normal / vec3(1.))); gl_Position = ProjMat * ModelViewMat * w; }
