#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): the halo of a weapon of light: its silhouette blown up (iC.x), pushed back in depth.
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
#define uG fC.x
#define uLT GameT
#define uDis fC.y
in vec3 vN2, vV, vNe, vLo; in vec4 vFx; void main0(){ if (vLo.y < vFx.x || vFx.y > .02) discard; vec3 col = true ? vNe : vec3(1., .47, .03); float f = abs(dot(normalize(vN2), normalize(vV))); float a = pow(f, 1.7) * (.046 / (uG + .02)) * (1. + .12 * sin(uLT * 23. + vFx.w * 40.)); fragColor = vec4(col * a, 0.); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
