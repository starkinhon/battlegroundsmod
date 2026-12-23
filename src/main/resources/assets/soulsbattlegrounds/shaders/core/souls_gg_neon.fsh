#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): a weapon made of light, golden neon (iA = cut at the portal, dissolve, heat, seed; iB = color; iC = cutting plane).
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
#define vFx fA
in vec3 vN, vV, vCo, vLo; flat in float vKd; in float vCl;
float hq(vec2 p){ return fract(sin(dot(p, vec2(12.98, 78.23))) * 43758.5); } float nq(vec2 p){ vec2 i = floor(p), f = fract(p); f = f * f * (3. - 2. * f); return mix(mix(hq(i), hq(i + vec2(1, 0)), f.x), mix(hq(i + vec2(0, 1)), hq(i + vec2(1, 1)), f.x), f.y); }
float hh3(vec3 p){ return fract(sin(dot(p, vec3(127.1, 311.7, 74.7))) * 43758.5453); }
vec3 neon(vec3 N, vec3 V, vec3 vc, float kd, vec3 vPx){ vec3 col = fB.xyz; float mx = max(vc.r, max(vc.g, vc.b)), mn = min(vc.r, min(vc.g, vc.b)); if ((kd == 6. || kd == 7. || kd == 11.)) col = mix(pow(vc / max(mx, .001), vec3(.6)), col, .1);   // no dourado, as joias guardam a cor
  float f = abs(dot(N, V)), rim = pow(1. - f, 2.), cr = smoothstep(.06, .5, length(fwidth(N))) * (1. - .8 * smoothstep(.5, 1.4, length(fwidth(vPx)))); float line = clamp(rim * .8 + cr, 0., 1.);
  float tone = kd == 1. || kd == 2. || kd == 8. || kd == 10. ? .62 : kd == 5. ? .78 : kd == 6. ? 1.1 : 1.02;   // cabo e aço escuro ficam mais fundos, lâmina e joia mais acesas
  float fl = pow(.5 + .5 * sin(vPx.y * .34 - GameT * 11. + sin(vPx.x * .8 + vPx.z) * .7), 6.);   // energia correndo do cabo pra ponta
  vec3 hot = mix(col, vec3(1.), .72); vec3 c = col * (tone * (.62 + .30 * f * f) + .40 * fl * tone); c = mix(c, hot * 1.12, line * (.6 + .4 * tone)); c += hot * fl * .16 * tone; if (kd == 0. && mx < .06) c = hot * 1.1; return c; }
void main0(){ if (vLo.y < vFx.x || vCl < 0.) discard; float dn = hh3(floor(vLo / .041) + floor(vFx.w * 97.)) * .75 + .25 * smoothstep(0., 3.6, vLo.y); if (dn < vFx.y) discard;
  vec3 N = normalize(vN), V = normalize(vV); vec3 c = neon(N, V, vCo, vKd, vLo / .082);
  c += vec3(1., .68, .2) * (exp(-max(vLo.y - vFx.x, 0.) * 3.2) * step(-50., vFx.x) * 1.3 + step(.001, vFx.y) * smoothstep(.16, 0., dn - vFx.y) * 2.2 + vFx.z); fragColor = vec4(c, 1.); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
