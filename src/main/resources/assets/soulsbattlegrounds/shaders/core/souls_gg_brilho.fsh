#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): the light version of the burst, one card facing the camera.
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
const vec3 PC[18] = vec3[18](vec3(.50, .20, .02), vec3(1.0, .60, .11), vec3(1.45, 1.22, .74), vec3(.05, .0, .012), vec3(1.05, .035, .07), vec3(1.7, 1.0, .9), vec3(.03, .11, .42), vec3(.24, .58, 1.15), vec3(1.15, 1.38, 1.6),
    vec3(.74, .42, .10), vec3(.98, .68, .24), vec3(1.4, 1.28, 1.), vec3(.03, 0., .008), vec3(.62, .012, .035), vec3(1.7, 1., .9), vec3(.03, .11, .42), vec3(.24, .58, 1.15), vec3(1.15, 1.38, 1.6));
#define uC0 PC[int(fC.x) * 3 + 9]
#define uC1 PC[int(fC.x) * 3 + 10]
#define uC2 PC[int(fC.x) * 3 + 11]
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
in vec3 vQ; in vec4 vP; void main0(){ float k = vP.x, r = length(vQ); if (r > 1.2 || (vP.w < .5 && vQ.y < -.10)) discard; vec3 d = vQ / max(r, .001); float front = 1. - pow(1. - min(1., k * 1.7), 3.2); float big = gn(d * 2.6 + vP.y), fin = gn(d * 7.5 + vP.y * 1.7 + k * .5); float sh = smoothstep(.0, .4, big * .75 + fin * .42 + .06); float len = front * (.42 + .72 * clamp(big * 1.3 + .45 + fin * .3, 0., 1.)); float w = gn(vec3(d * 4.2) + vec3(0., 0., r * 3.4 - k * 5.) + vP.y) * .5 + .5;
    float beam = sh * (1. - smoothstep(len * .5, len, r)) * smoothstep(k * .95 - .14, k * .95 + .16, r) * (.35 + .9 * w) * vP.z; float cr = .34 * (1. - smoothstep(.12, .52, k)) + .001; float core = 1. - smoothstep(cr * .35, cr, r + .05 * fin); float a = clamp(beam * pow(max(0., 1. - k), .7) + core, 0., 1.); if (a < .01) discard; float hot = clamp(core + (1. - r / max(len, .05)) * .75 * (1. - k * .8), 0., 1.); vec3 c = mix(mix(uC0, uC1, smoothstep(0., .42, hot + w * .35)), uC2, smoothstep(.45, 1., hot)); fragColor = vec4(c * a, a * .82); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
