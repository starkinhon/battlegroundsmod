#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): Selo Cuneiforme, shells of writing in light (iA = life, seed, layer, in the air; iB = seconds, palette).
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
const vec3 PC[18] = vec3[18](vec3(.50, .20, .02), vec3(1.0, .60, .11), vec3(1.45, 1.22, .74), vec3(.05, .0, .012), vec3(1.05, .035, .07), vec3(1.7, 1.0, .9), vec3(.03, .11, .42), vec3(.24, .58, 1.15), vec3(1.15, 1.38, 1.6),
    vec3(.74, .42, .10), vec3(.98, .68, .24), vec3(1.4, 1.28, 1.), vec3(.03, 0., .008), vec3(.62, .012, .035), vec3(1.7, 1., .9), vec3(.03, .11, .42), vec3(.24, .58, 1.15), vec3(1.15, 1.38, 1.6));
#define uC0 PC[int(fB.y) * 3 + 0]
#define uC1 PC[int(fB.y) * 3 + 1]
#define uC2 PC[int(fB.y) * 3 + 2]
#define uLife fA.x
#define uSeed fA.y
#define uLay fA.z
#define uAir fA.w
#define uT fB.x
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
in vec3 vO, vN, vV;
float h1(vec2 p){ return fract(sin(dot(p, vec2(127.1, 311.7)) + uSeed) * 43758.5); }
float wedge(vec2 p, float an){ float c = cos(an), s = sin(an); p = mat2(c, -s, s, c) * p; float hd = max(abs(p.x) * 1.15 + (p.y - .30) * -.9 - .20, p.y - .36); hd = 1. - smoothstep(-.03, .03, max(hd, -(p.y - .10))); float tl = 1. - smoothstep(-.02, .025, abs(p.x) - .075 * smoothstep(-.42, .2, p.y)); tl *= step(-.40, p.y) * step(p.y, .2); return max(hd, tl); }
void main0(){ vec3 d = normalize(vO); float lat = asin(clamp(d.y, -1., 1.)) / 1.5708, lon = atan(d.z, d.x) / 6.28318 + .5; float rows = 7. + uLay * 2.; float ry = lat * rows, row = floor(ry); float cl = max(5., floor(26. * cos((row + .5) / rows * 1.5708))); float dirn = mod(row, 2.) < .5 ? 1. : -1.; float cx = fract(lon + dirn * uT * .035 * (1. + uLay) + h1(vec2(row, 3.)) ) * cl; vec2 id = vec2(floor(cx), row), f = vec2(fract(cx), fract(ry)) - .5;
  float h = h1(id), hh = h1(id + 7.); float g = 0.; if (h < .3) { g = wedge((f - vec2(-.2, 0.)) * 1.25, 0.); g = max(g, wedge((f - vec2(.2, 0.)) * 1.25, 0.)); } else if (h < .55) { g = wedge((f - vec2(-.05, .16)) * 1.4, 1.5708); g = max(g, wedge((f - vec2(-.05, -.20)) * 1.4, 1.5708)); } else if (h < .8) { g = wedge((f - vec2(-.17, .02)) * 1.3, 0.); g = max(g, wedge((f - vec2(.18, .12)) * 1.7, 1.1)); g = max(g, wedge((f - vec2(.18, -.18)) * 1.7, 1.9)); } else { g = wedge(f * 1.1, -.75); g = max(g, wedge((f - vec2(.18, -.05)) * 1.6, .6)); }
  float line = 1. - smoothstep(.015, .05, abs(abs(f.y) - .485)); float k = uLife; float gone = smoothstep(.32, 1., k) * 1.15; float dy = hh * .8 + lat * .25 * (1. - uAir); float on = step(gone, dy); float fl = smoothstep(.16, 0., dy - gone) * step(.32, k) * on; float fr = pow(1. - abs(dot(normalize(vN), normalize(vV))), 2.2); float n = gn(d * 3. + uSeed + uT * .4) * .5 + .5;
  float a = on * (g * (.95 + fl) + line * .28 * n) + fr * (.22 + .25 * n) * (1. - k) ; a *= smoothstep(0., .04, k); if (a < .01) discard; vec3 c = mix(uC1, uC2, clamp(g * .55 + fl + .25 * (1. - k * 2.), 0., 1.)); fragColor = vec4(c * a * 1.15, a * .92); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
