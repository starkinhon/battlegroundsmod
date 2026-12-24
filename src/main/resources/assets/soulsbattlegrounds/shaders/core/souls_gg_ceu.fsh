#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit, 77porta.js): the seal over the city, star of
// Ishtar, cuneiform, gates and stepped merlons, all drawn here (iA = how much of it is drawn, turn, strength, seconds).
flat in vec4 fA, fB, fC;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }

#define uK fA.x
#define uS fA.y
#define uA fA.z
#define uT fA.w
in vec2 vUv; const float TAU = 6.2831853;
float h1(float n){ return fract(sin(n * 91.345) * 47453.5453); }
float px; float ln(float d, float w){ return smoothstep(w + px, w - px, abs(d)); } float fil(float d){ return smoothstep(px, -px, d); }
float wedge(vec2 q, float a){ float c = cos(a), s = sin(a); q = mat2(c, -s, s, c) * q; float t = (q.x + .72) / 1.44; float w = t < .3 ? mix(.02, .34, t / .3) : mix(.13, .03, (t - .3) / .7); return max(abs(q.y) - w, abs(t - .5) - .5); }
float glyph(vec2 q, float id){ float d = 9.; for (int i = 0; i < 3; i++) { float f = float(i), r = h1(id * 3.1 + f * 7.7), a = r < .45 ? 0. : r < .8 ? 1.5708 : .72; vec2 o = vec2(h1(id + f * 2.3) - .5, h1(id * 1.7 + f) - .5) * .95; d = min(d, wedge((q - o) * 1.25, a)); } return d; }
float ringG(vec2 p, float r, float a, float r0, float r1, float n, float sp, float sd){ float k = (r - r0) / (r1 - r0); if (k < 0. || k > 1.) return 0.; float x = (a / TAU + sp * uS) * n; float id = mod(floor(x), n); vec2 q = vec2(fract(x) * 2. - 1., k * 2. - 1.) * 1.08; float o = px; px = px * 2.2 / (r1 - r0); float v = fil(glyph(q, id + sd)); px = o; return v; }
void main0(){ vec2 p = vUv * 2. - 1.; float r = length(p), a = atan(p.y, p.x); if (r > 1.02) discard; px = max(fwidth(r), .0006); float v = 0., w = .0022;
  // miolo: estrela de oito pontas com raios ondulados no meio
  { float A = a + uS * .5; float s = abs(mod(A, TAU / 8.) - TAU / 16.) / (TAU / 16.); float R = mix(.045, .15, pow(s, 1.25)); v += ln(r - R, w * 1.1) * step(r, .16); v += fil(r - R * .62) * .55; float s2 = abs(mod(A + TAU / 16., TAU / 8.) - TAU / 16.); v += ln(s2 - .035 * sin(r * 150. - uT * 5.), .012) * step(.07, r) * step(r, .15) * .8; v += ln(r - .032, w) + fil(r - .014) + ln(r - .165, w * 1.4) + ln(r - .176, w * .7); }
  v += ringG(p, r, a, .185, .235, 36., 1., 3.); v += ln(r - .245, w);
  { float n = 28., x = fract((a / TAU - uS * .7) * n) * 2. - 1.; float y = (r - .25) / .07; if (y > 0. && y < 1.) { float ar = length(vec2(x * .8, max(y - .35, 0.) * 1.45)); float q = px; px *= 9.; v += ln(ar - .72, .05) * .9 + ln(ar - .42, .04) * .8; px = q; } }   // arcos: portões da cidade
  v += ln(r - .325, w * 1.4); v += ringG(p, r, a, .345, .425, 40., -.55, 91.); v += ln(r - .438, w) + ln(r - .447, w * .6);
  { float n = 12., x = (a / TAU + uS * .3) * n; float th = (fract(x) - .5) * TAU / n; vec2 q = vec2(sin(th) * r, cos(th) * r - .52); float d = length(q); v += ln(d - .056, w) + ln(d - .044, w * .7) + fil(d - .012); float A = atan(q.y, q.x) + uS * 4.; v += ln(d - mix(.018, .036, pow(abs(fract(A / TAU * 8.) * 2. - 1.), 1.4)), w * .7); float e = abs(abs(th) - TAU / n * .5) * r; v += ln(e, w * .8) * step(.447, r) * step(r, .595); v += ln(e - .008, w * .5) * step(.447, r) * step(r, .595); }
  v += ln(r - .595, w * 1.4) + ln(r - .607, w * .6);
  { float k = (r - .615) / .05; if (k > 0. && k < 1.) { float x = fract((a / TAU - uS * .42) * 72.); float q = px; px *= 16.; v += ln(abs(x - .5) * 2. + abs(k * 2. - 1.) - .82, .07) + fil(abs(x - .5) * 2. + abs(k * 2. - 1.) - .32); px = q; } }
  v += ln(r - .672, w); v += ringG(p, r, a, .69, .79, 58., .34, 211.); v += ln(r - .806, w * 1.6) + ln(r - .82, w * .7);
  v += ringG(p, r, a, .835, .885, 120., -.25, 333.); v += ln(r - .9, w);
  { float x = abs(fract((a / TAU + uS * .2) * 64.) * 2. - 1.); float st = floor(x * 4.) / 4.; float top = .925 + .05 * st; v += ln(r - top, w * 1.1) + ln(abs(fract(x * 4.) - .5) - .5, .06) * step(.925 + .05 * (st - .25), r) * step(r, top) * step(.01, st) * .8; v += fil(r - top) * step(.905, r) * .16; }
  // aparece riscando do centro pra fora, cada faixa correndo num sentido
  float band = floor(r * 9.); float sw = fract(a / TAU * (mod(band, 2.) < .5 ? 1. : -1.) + h1(band) + .5); float rv = smoothstep(0., .12, uK * 1.75 - r * .85 - sw * .55); float hot = exp(-pow((uK * 1.75 - r * .85 - sw * .55 - .05) * 9., 2.)) * step(uK, .995);
  float fl = .82 + .18 * gn(vec3(p * 5., uT * .8)); float gl = exp(-abs(r - .806) * 26.) * .10 + exp(-r * 7.) * .28 + exp(-abs(r - .438) * 24.) * .06 + .022;
  vec3 c = mix(vec3(1., .60, .13), vec3(1.25, 1.05, .62), clamp(hot + exp(-r * 6.) * .8, 0., 1.)) * min(v, 1.3) * (1. + hot * 2.2) * fl; c += vec3(1., .47, .07) * gl; c *= rv * uA; if (c.r < .003) discard; fragColor = vec4(c, min(c.r, 1.) * .5); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > 0.) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
