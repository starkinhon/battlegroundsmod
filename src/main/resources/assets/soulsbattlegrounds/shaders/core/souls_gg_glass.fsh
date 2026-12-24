#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): Espelho do Rei, the glass (iA = seconds, hit).
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
#define uTime fA.x
#define uHit fA.y
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
in vec2 vP; in vec3 vW, vN; void main0(){ float r = length(vP); float k = uHit; float w = sin((r - (1. - k) * 1.6) * 24.) * exp(-pow((r - (1. - k) * 1.6) * 4., 2.)) * k; vec3 N = normalize(vN + vec3(vP, 0.) * w * .9 + .03 * gn(vec3(vP * 3., uTime))); vec3 R = reflect(normalize(vW - vec3(0.)), N); vec3 c = R.y > 0. ? mix(vec3(.95, .68, .5), vec3(.30, .38, .62), pow(R.y, .5)) : mix(vec3(.5, .36, .3), vec3(.16, .12, .12), pow(-R.y, .5)); float bev = smoothstep(1.02, 1.08, r) * (1. - smoothstep(1.12, 1.18, r)); c = c * .85 + .15 + bev * .4; c += pow(max(0., 1. - abs(vP.x + vP.y * .6 - .25) * 3.2), 3.) * .35 + pow(max(0., 1. - abs(vP.x + vP.y * .6 + .35) * 7.), 3.) * .2; c = mix(c, vec3(1.6, 1.4, 1.), clamp(k * exp(-r * 1.3), 0., 1.)); fragColor = vec4(c, 1.); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
