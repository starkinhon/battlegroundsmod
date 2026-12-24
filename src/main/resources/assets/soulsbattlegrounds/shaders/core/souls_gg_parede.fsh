#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit, 77porta.js): one portal of the wall of 2000,
// lighter than souls_gg_gate (iA = open, kick, seed, size; iB = where, seen from the camera; iC = where it looks).
flat in vec4 fA, fB, fC;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
#define uT GameT
#define vI fA
in vec2 vP; void main0(){ float r = length(vP), op = vI.x, kick = vI.y, sd = vI.z; if (r > 1.75) discard; float n = gn(vec3(vP * 1.5, uT * .4 + sd * 40.)) * .07; float R = (r + n) / max(op, .05); float sp = 8. + 9. * fract(sd * 7.3);
  float w = pow(.5 + .5 * sin(R * sp * 1.7 - uT * (4. + 3. * fract(sd * 3.1)) + sd * 60.), 3.5); float in1 = smoothstep(1.02, .86, R); float rim = exp(-pow((R - .90) * 13., 2.)) * (.45 + .55 * fract(sd * 13.7)) * (.6 + .4 * gn(vec3(vP * 2.6, uT + sd * 9.))); float core = exp(-R * R * (3.2 + 9. * fract(sd * 5.9) - 2.4 * kick));
  vec3 c = mix(vec3(.34, .15, .025), vec3(1., .62, .18), w * (1. - .55 * R)) * in1; c += vec3(1.05, .72, .24) * rim; c += vec3(1.5, 1.25, .78) * core * (.75 + 1.4 * kick); float hal = exp(-max(R - .9, 0.) * 4.2) * smoothstep(1.75, 1.1, r) * step(.9, R); c += vec3(1., .5, .08) * hal * .5 * (1. + kick);
  float a = clamp(in1 * .86 + hal * .10, 0., 1.); float s = smoothstep(0., .15, op); fragColor = vec4(c * s * (1. + .5 * kick), a * s); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > 0.) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
