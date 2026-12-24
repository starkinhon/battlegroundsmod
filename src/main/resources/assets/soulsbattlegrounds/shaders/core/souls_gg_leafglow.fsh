#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): Vimana, the green light round a feather.
flat in vec4 fA, fB, fC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
#define uLuz 1.
in vec2 vUv; void main0(){ if (uLuz < .5) discard; vec2 p = vUv; float d = length(vec2(max(max(-p.x, p.x - 1.), 0.) * 4., max(max(-p.y, p.y - 1.), 0.))); float a = pow(max(0., 1. - d / .55), 2.6) * .34; fragColor = vec4(vec3(.06, 1., .46) * a, 0.); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > .5) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
