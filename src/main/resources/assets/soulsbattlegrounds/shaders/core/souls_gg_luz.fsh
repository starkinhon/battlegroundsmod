#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): Luz do Tesouro, a burst of light raymarched in its box (iA = center, radius; iB = life, seed, beams, in the air; iC.x = palette).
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
const vec3 PC[18] = vec3[18](vec3(.50, .20, .02), vec3(1.0, .60, .11), vec3(1.45, 1.22, .74), vec3(.05, .0, .012), vec3(1.05, .035, .07), vec3(1.7, 1.0, .9), vec3(.03, .11, .42), vec3(.24, .58, 1.15), vec3(1.15, 1.38, 1.6),
    vec3(.74, .42, .10), vec3(.98, .68, .24), vec3(1.4, 1.28, 1.), vec3(.03, 0., .008), vec3(.62, .012, .035), vec3(1.7, 1., .9), vec3(.03, .11, .42), vec3(.24, .58, 1.15), vec3(1.15, 1.38, 1.6));
#define uC0 PC[int(fC.x) * 3 + 9]
#define uC1 PC[int(fC.x) * 3 + 10]
#define uC2 PC[int(fC.x) * 3 + 11]
#define uE fA.xyz
#define uR fA.w
#define uLife fB.x
#define uSeed fB.y
#define uBeam fB.z
#define uAir fB.w
#define uBmin (fA.xyz - vec3(fA.w * 1.22, fB.w > .5 ? fA.w * 1.22 : fA.w * .06, fA.w * 1.22))
#define uBmax (fA.xyz + vec3(fA.w * 1.22))
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
in vec3 vW;
void main0(){ vec3 ro = vec3(0.), rd = normalize(vW - ro); vec3 inv = 1. / rd, a0 = (uBmin - ro) * inv, b0 = (uBmax - ro) * inv, mn = min(a0, b0), mx = max(a0, b0);
  float t0 = max(max(max(mn.x, mn.y), mn.z), 0.), t1 = min(min(mx.x, mx.y), mx.z); t1 = min(t1, sceneDist()); if (t1 <= t0) discard;
  const int S = 52; float dt = (t1 - t0) / float(S), t = t0 + dt * fract(sin(dot(gl_FragCoord.xy, vec2(12.9898, 78.233))) * 43758.5453); vec3 acc = vec3(0.); float Tr = 1.;
  float k = uLife, front = 1. - pow(1. - min(1., k * 1.7), 3.2);
  for (int i = 0; i < S; i++) { vec3 q = (ro + rd * t - uE) / uR; float r = length(q); vec3 d = q / max(r, 1e-3);
    if (r < 1.25 && (uAir > .5 || q.y > -.06)) {
      float big = gn(d * 2.6 + uSeed), fin = gn(d * 7.5 + uSeed * 1.7 + k * .5); float sh = smoothstep(.02, .42, big * .75 + fin * .42);                      // onde tem feixe
      float len = front * (.42 + .72 * clamp(big * 1.3 + .45 + fin * .3, 0., 1.)); float wisp = gn(vec3(d * 4.2) + vec3(0., 0., r * 3.4 - k * 5.) + uSeed) * .5 + .5;
      float beam = sh * (1. - smoothstep(len * .55, len, r)) * smoothstep(k * .95 - .12, k * .95 + .16, r) * (.35 + .9 * wisp) * uBeam;
      float mist = smoothstep(.40 + k * .34, .86, wisp + (1. - r / max(front, .05)) * .22) * (1. - smoothstep(front * .62, front * .95, r)) * smoothstep(k * .75 - .1, k * .75 + .2, r) * .5;
      float cr = .34 * (1. - smoothstep(.12, .52, k)) + .001; float core = (1. - smoothstep(cr * .35, cr, r + .05 * fin)) * 3.;
      float den = (beam * 1.5 + mist) * pow(max(0., 1. - k), .7) + core; if (den > .004) { float hot = clamp(core + (1. - r / max(len, .05)) * .75 * (1. - k * .8), 0., 1.);
        vec3 c = mix(mix(uC0, uC1, smoothstep(0., .42, hot + wisp * .35)), uC2, smoothstep(.45, 1., hot)) * (1.05 + .5 * beam); float al = 1. - exp(-den * dt / uR * 5.2); acc += Tr * al * c; Tr *= 1. - al * .82; if (Tr < .02) break; } }
    t += dt; }
  float al = 1. - Tr; if (al < .004) discard; fragColor = vec4(acc, al); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
