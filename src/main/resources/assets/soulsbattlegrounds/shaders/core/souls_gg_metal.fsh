#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): plain metal for the chains and the mirror's frame (iB = tint; iC = light of the place).
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
in vec3 vN, vV, vCo, vLo; flat in float vKd; in float vCl;
void main0(){ vec3 N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N; mat3 inv = transpose(mat3(ModelViewMat)); vec3 R = inv * reflect(-V, N), W = inv * N; float s = R.y * .5 + .5;
  vec3 env = mix(vec3(.20, .12, .08), vec3(.62, .50, .42), smoothstep(.25, .55, s)); env = mix(env, vec3(.42, .46, .66), smoothstep(.6, 1., s)); env += vec3(2.2, 1.8, 1.2) * pow(max(dot(R, normalize(vec3(-.5, .6, .6))), 0.), 22.) + vec3(.9, .85, .95) * pow(max(dot(R, normalize(vec3(.8, .35, -.4))), 0.), 14.);
  float f = pow(1. - max(dot(N, V), 0.), 3.); vec3 c = vCo * fB.xyz * (env * 1.25 + .22 + .25 * max(W.y, 0.)) + f * .25 * vCo; if (vKd == 6.) c = vCo * fB.xyz * (.55 + 1.2 * pow(max(dot(N, V), 0.), 3.)) + .4 * pow(max(dot(R, normalize(vec3(-.5, .6, .6))), 0.), 30.);
  fragColor = vec4(c * mix(1., fA.x, .55), 1.); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
