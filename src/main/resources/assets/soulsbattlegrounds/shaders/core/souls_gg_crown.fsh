#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): Ouro Liquido, the crown of molten gold (iA = radius, height, life, seed; iB = layer, detail, palette).
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
const vec3 PC[18] = vec3[18](vec3(.50, .20, .02), vec3(1.0, .60, .11), vec3(1.45, 1.22, .74), vec3(.05, .0, .012), vec3(1.05, .035, .07), vec3(1.7, 1.0, .9), vec3(.03, .11, .42), vec3(.24, .58, 1.15), vec3(1.15, 1.38, 1.6),
    vec3(.74, .42, .10), vec3(.98, .68, .24), vec3(1.4, 1.28, 1.), vec3(.03, 0., .008), vec3(.62, .012, .035), vec3(1.7, 1., .9), vec3(.03, .11, .42), vec3(.24, .58, 1.15), vec3(1.15, 1.38, 1.6));
#define uC0 PC[int(fB.z) * 3 + 0]
#define uC1 PC[int(fB.z) * 3 + 1]
#define uC2 PC[int(fB.z) * 3 + 2]
#define uLife fA.z
#define uSeed fA.w
#define uDt fB.y
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
vec3 liq(vec3 N, vec3 V, vec3 q){ vec3 R = reflect(-V, N); float s = R.y * .5 + .5; float band = gn(vec3(R * 2.4) + q * .35) * .5 + .5; vec3 c = mix(uC0 * .8, uC1, smoothstep(.12, .62, s * .7 + band * .4)); c = mix(c, uC2, smoothstep(.62, .92, s * .75 + band * .35) * .85); float sp = pow(max(dot(R, normalize(vec3(.45, .6, .35))), 0.), 40.); float f = pow(1. - max(dot(N, V), 0.), 3.); return c + uC2 * sp * 1.6 + uC1 * f * .55; }
 in vec3 vP, vNw; in vec2 vU; void main0(){ vec3 V = normalize(vec3(0.) - vP), N = normalize(vNw); if (dot(N, V) < 0.) N = -N; float a = vU.x * 6.28318; vec3 q = vec3(vec2(cos(a), sin(a)) * 2.4 * uDt, vU.y * 3. * sqrt(uDt) - uLife * 2.6) + uSeed;
  N = normalize(N + .16 * vec3(gn(q * 1.7), gn(q * 1.7 + 9.), gn(q * 1.7 + 19.))); float n = gn(q * 1.25) * .6 + gn(q * 2.9) * .4; float hole = smoothstep(.10, .95, uLife) * 1.25 + vU.y * .55 - .62 + (uDt - 1.) * .30 * vU.y * vU.y; if (n * .9 + .28 < hole || vU.y > .97 + n * .06) discard;
  float rim = 1. - smoothstep(0., .10, n * .9 + .28 - hole); vec3 c = liq(N, V, vP) + uC2 * rim * .55; fragColor = vec4(c, 1.); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
