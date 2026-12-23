#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): Ea, a cylinder of the blade (iA = heat, seconds, which; iB = the plane of the portal it comes out of).
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
#define uHot fA.x
#define uTime fA.y
#define uK fA.z
vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
in vec2 vUv; in vec3 vN, vV, vP2; 
float gl(vec2 g, float s){ vec2 i = floor(g), f = fract(g); float h = fract(sin(dot(i, vec2(12.9, 78.2)) + s) * 43758.5); float a = step(.41, f.x) * step(f.x, .59), b = step(.41, f.y) * step(f.y, .59); float o = h < .3 ? a : h < .55 ? b : h < .75 ? max(a * step(.5, f.y), b * step(f.x, .64)) : h < .88 ? max(b, a * step(f.y, .5)) : 0.; return o; }
in float vCl; void main0(){ if (vCl < 0.) discard;

 vec3 N = normalize(vN), V = normalize(vV); float f = max(dot(N, V), 0.); vec2 uv = vec2(vUv.x * 12., vUv.y * uK * 1.5);
  vec2 px2 = floor(vUv * vec2(70., uK * 5.)); float gr = fract(sin(dot(px2, vec2(9.1, 47.7))) * 4373.5);
  vec3 c = mix(vec3(.05, .045, .06), vec3(.16, .15, .19), gr * .5 + .5 * pow(max(dot(N, normalize(vec3(.4, .7, .6))), 0.), 2.)); c += vec3(.5, .5, .6) * pow(max(dot(reflect(-V, N), normalize(vec3(-.4, .7, .5))), 0.), 18.);
  float g = gl(uv, uK); float pulse = .55 + .45 * sin(uTime * 6. - vUv.y * 9. + floor(uv.x)); vec3 red = mix(vec3(.55, .02, .05), vec3(1.35, .05, .08), uHot); c = mix(c, red * (.55 + uHot * .8 * pulse), g);
  float rim = step(vUv.y, .06) + step(.94, vUv.y); c = mix(c, vec3(.85, .6, .2) * (.5 + .7 * f), clamp(rim, 0., 1.)); c += vec3(1., .1, .12) * pow(1. - f, 3.) * uHot * .8; fragColor = vec4(c, 1.); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
