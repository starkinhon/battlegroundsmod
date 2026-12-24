#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): Vimana, a feather of emerald (iA = seconds, damage, dissolve).
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
#define uTime fA.x
#define uLuz 1.
#define uDmg fA.y
#define uDis fA.z
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
in vec2 vUv; in vec3 vN, vV; void main0(){ vec3 N = normalize(vN), V = normalize(vV); float f = abs(dot(N, V)), u = vUv.x, v = vUv.y; float L = step(.5, uLuz);
      float q = u * 5.5 + (v < .42 ? v * .5 : .21 + (v - .42) * 2.6), ce = fract(q), id = floor(q); float cut = smoothstep(.05, .0, min(ce, 1. - ce)); float face = fract(sin(id * 12.98 + step(.42, v) * 4.1) * 437.5);   // facetas em diagonal, como lâmina lapidada
      float rg = smoothstep(.035, 0., abs(v - .42)), ed = smoothstep(.10, 0., min(v, 1. - v)) + smoothstep(.95, 1., u); float en = pow(.5 + .5 * sin(u * 9. - uTime * 6. + v * 4.), 5.); float n = gn(vec3(u * 5. - uTime * .7, v * 3., 2.)) * .5 + .5; float sp = pow(max(0., dot(reflect(-V, N), normalize(vec3(-.4, .8, .45)))), 18.);
      vec3 m = mix(vec3(.01, .24, .13), vec3(.08, .80, .42), face * .55 + n * .35) + vec3(.35, 1., .65) * (cut * .28 + rg * .4 + ed * .45 + en * .12) + sp * .8 + pow(1. - f, 3.) * vec3(.2, .7, .5);
      vec3 l = vec3(.02, .72, .34) * (.42 + face * .30 + n * .25) + vec3(.16, 1., .52) * en * .5 + vec3(.72, 1., .84) * (cut * .30 + rg * .75 + ed * .8);
      float a = mix(.84, .74, L); vec3 c = mix(m, l, L); c *= 1. - uDmg * (.25 + .35 * step(.55, fract(sin(floor(uTime * 14.)) * 91.7)) * step(.6, uDmg)); float dn = gn(vec3(u * 9., v * 6., 5.)) * .5 + .5; if (uDis > .001) { if (dn < uDis * 1.05) discard; c += vec3(.7, 1., .8) * smoothstep(.1, 0., dn - uDis * 1.05); } fragColor = vec4(c * a, a); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
