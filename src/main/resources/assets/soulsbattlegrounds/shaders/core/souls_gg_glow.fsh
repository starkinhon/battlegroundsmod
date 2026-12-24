#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): the glow round a portal: tongues of light in its plane (iB.y 0) and a round halo (1).
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
#define uR fB.x
#define uB fB.y
#define uGl fB.z
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
in vec2 vP; in vec4 vG; in float vE; void main0(){ float r = length(vP), op = clamp(vG.x, 0., 1.15), sd = vG.y, t = vG.z, kick = vG.w; if (r > uR || op < .01) discard; vec2 d = vP / max(r, 1e-3); float q = r / max(op, .05), end = smoothstep(uR, uR * .45, r); float pul = 1. + .14 * sin(t * 3.1 + sd * 40.); float a; vec3 c;
    if (uB < .5) { float n = gn(vec3(d * 1.9, t * .55 - q * .9 + sd * 17.)) * .5 + .5, m = gn(vec3(d * 4.6, t * .9 - q * 1.8 + sd * 31.)) * .5 + .5; float ray = smoothstep(.32, .85, n * .65 + m * .45); float out1 = exp(-max(q - .72, 0.) * (3.3 - 1.5 * ray)); a = out1 * (.30 + .85 * ray) * smoothstep(.30, .85, q); a += .9 * exp(-pow((q - .80) * 7., 2.)) * (.45 + .55 * m);   // aro aceso onde a luz nasce
      c = mix(vec3(1., .40, .03), vec3(1., .74, .26), clamp(out1 * 1.1 - .1, 0., 1.)); }
    else { a = .34 * exp(-q * q * 1.15) + .10 * exp(-q * 1.5); a *= mix(1.25, .8, vE); c = vec3(1., .52, .08); }
    a *= end * pul * smoothstep(0., .5, op) * (1. + kick * 1.3) * uGl; if (a < .003) discard; fragColor = vec4(c * a, a * .12); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
