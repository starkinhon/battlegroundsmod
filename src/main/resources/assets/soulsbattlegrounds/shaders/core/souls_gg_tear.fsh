#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): the tear in space, the starry void inside (iA = open, seed, seconds).
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
#define uSeed fA.y
#define uTime fA.z
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
in vec3 vW, vN, vO;
void main0(){ vec3 d = normalize(vW - vec3(0.)); vec3 dx = dFdx(vW), dy = dFdy(vW); vec3 N = normalize(cross(dx, dy)); float f = abs(dot(N, d));
  float n = fbm4(d * 3.2 + uSeed), m = fbm3(d * 7. - uSeed + n); vec3 c = vec3(.008, .004, .02) + vec3(.34, .04, .12) * smoothstep(.02, .6, n) + vec3(.10, .08, .34) * smoothstep(.05, .7, -n + m * .4) + vec3(1., .5, .35) * pow(clamp(n + m * .35, 0., 1.), 3.) * .8;
  for (int i = 0; i < 3; i++) { float s = 90. + 70. * float(i); vec3 q = d * s, id = floor(q); float h = fract(sin(dot(id, vec3(12.98, 78.23, 37.7))) * 43758.5); vec3 o = fract(q) - .5; c += mix(vec3(1., .75, .7), vec3(.8, .88, 1.), fract(h * 91.)) * step(.965, h) * smoothstep(.42, .05, length(o)) * (.7 + .6 * sin(uTime * 3. + h * 90.)); }
  float r = length(vec2(vO.x, vO.y)); float rag = gn(vec3(vO.z * 26., vO.y * 9., uTime * 1.4)) * .16 + gn(vec3(vO.z * 60., vO.y * 20., uTime * 2.)) * .08; float e = smoothstep(.42 + rag, .02, f); c = mix(c, vec3(1.7, .16, .16), e * .85); c += vec3(2., 1.5, 1.2) * smoothstep(.16 + rag, .0, f);
  fragColor = vec4(c, 1.); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
