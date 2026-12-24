#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): a portal, liquid gold with waves (iA = open, seed, seconds, kick).
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
in vec2 vUv; in vec4 vG; in vec3 vW2;
float wav(vec2 p, float t, float sd, float kick){ float r = length(p); float n = gn(vec3(p * 2.2, t * .35 + sd * 9.)) * .10 + gn(vec3(p * 5., t * .6 + sd * 5.)) * .03; float q = r + n;
  float w = sin(q * 25. - t * 5.2 + sd * 6.) * (.32 + .5 * exp(-q * 2.2)); w += sin(q * 13. - t * 3.4) * .3; w += kick * 1.9 * sin((q - (1. - kick) * 1.15) * 34.) * exp(-pow((q - (1. - kick) * 1.15) * 5., 2.)); return w; }
void main0(){ vec2 p = vUv * 2. - 1.; float op = vG.x, sd = vG.y, t = vG.z, kick = vG.w; float r = length(p); if (r > 1.) discard;
  float n = gn(vec3(p * 1.9, t * .3 + sd * 11.)) * .16 + gn(vec3(p * 5.5, t * .5 + sd * 3.)) * .05;
  float R = r + n; float e = .012; float h = wav(p, t, sd, kick), hx = wav(p + vec2(e, 0.), t, sd, kick), hy = wav(p + vec2(0., e), t, sd, kick);
  vec3 N = normalize(vec3((h - hx) * .036 / e, (h - hy) * .036 / e, 1.));
  float lit = dot(N, normalize(vec3(-.45, .65, .55))); float spec = pow(max(dot(reflect(vec3(0., 0., -1.), N), normalize(vec3(-.3, .55, .8))), 0.), 22.);
  vec3 c = mix(vec3(.55, .26, .03), vec3(.98, .60, .10), smoothstep(-.1, .75, lit)); c = mix(c, vec3(1.25, .98, .46), smoothstep(.62, 1., lit) * .8); c += vec3(1.5, 1.25, .75) * spec;
  c += vec3(1.7, 1.25, .55) * exp(-R * R * 26.) * (.75 + kick);                       // miolo claro de onde sai a arma
  c = mix(c, vec3(.30, .10, .01), smoothstep(.15, .5, R) * .28);
  float edge = .93 * op; float body = 1. - smoothstep(edge * .52, edge, R); float ringA = smoothstep(.25, 1., h * .5 + .5) * (1. - smoothstep(edge * .72, edge * 1.06, R));   // fora do miolo sobram só os anéis
  float a = clamp(body * .93 + ringA * .55, 0., 1.) * smoothstep(0., .12, op); if (a < .004) discard; fragColor = vec4(c * a, a * .96); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
