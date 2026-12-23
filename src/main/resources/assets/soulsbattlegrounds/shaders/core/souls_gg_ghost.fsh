#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): Coroa de Laminas, a weapon made of light opening out of a hit (iA = life, palette, seed; iB.x = its length).
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
#define uL fB.x
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
in float vL; in vec4 vB; in vec3 vN, vV, vO; void main0(){ float k = vB.x, y = clamp(vO.y / uL, 0., 1.); float n = gn(vO * 3.4 + vB.z * 17.) * .5 + .5; float cut = smoothstep(.42, 1., k) * 1.35; float q = n * .55 + y * .6; if (q < cut) discard; float f = 1. - abs(dot(normalize(vN), normalize(vV)));
      vec3 c0, c1, c2; if (vB.y < .5) { c0 = vec3(.55, .24, .03); c1 = vec3(1., .62, .13); c2 = vec3(1.4, 1.2, .74); } else if (vB.y < 1.5) { c0 = vec3(.10, .0, .015); c1 = vec3(1.05, .04, .08); c2 = vec3(1.7, .9, .8); } else { c0 = vec3(.05, .16, .5); c1 = vec3(.26, .6, 1.15); c2 = vec3(1.15, 1.4, 1.6); }
      float lit = .5 + .5 * dot(normalize(vN), normalize(vec3(-.3, .75, .6))); float sh = clamp(sqrt(vL) * .75 + lit * .55 - .28, 0., 1.); vec3 c = mix(c0 * .9, c1, smoothstep(.05, .5, sh)); c = mix(c, c2, smoothstep(.5, 1., sh) * .85); c = mix(c, c2, (1. - smoothstep(0., .38, y + k * .5)) * .9); c += c2 * f * .4 + c2 * (1. - smoothstep(0., .10, q - cut)) * step(.35, k); float a = mix(.98, .86, y) * smoothstep(0., .05, k); fragColor = vec4(c * a, a); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
