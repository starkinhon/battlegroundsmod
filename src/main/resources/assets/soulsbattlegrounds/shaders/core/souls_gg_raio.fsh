#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit, 77porta.js): one piece of a lightning bolt
// (iA = from, half width; iB = to, strength).
flat in vec4 fA, fB, fC;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
#define uA fB.w
in float vS; void main0(){ float a = pow(1. - abs(vS), 1.6) * uA; fragColor = vec4(mix(vec3(1., .72, .30), vec3(1.6, 1.5, 1.25), a) * a, a * .3); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > 0.) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
