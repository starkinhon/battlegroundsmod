#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit, 77porta.js): the streak behind each weapon of
// the rain (iA = its head, length; iB = way, 1 + seed).
flat in vec4 fA, fB, fC;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
#define vS fB.w
in vec2 vQ; void main0(){ float e = 1. - abs(vQ.x), n = gn(vec3(vQ.x * 1.2, vQ.y * 5., vS * 50.)) * .5 + .5; float a = e * e * pow(1. - vQ.y, 1.3) * smoothstep(vQ.y * .8 - .2, vQ.y * .8 + .25, n) * smoothstep(0., .05, vQ.y); vec3 c = mix(vec3(1.2, .95, .5), vec3(1., .46, .06), vQ.y); fragColor = vec4(c * a * .8, a * .2); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > 0.) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
