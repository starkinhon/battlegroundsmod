#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit, 77porta.js): a weapon seen from afar, its
// picture (tools/gilgamesh/port/atlas.js: red = edges, green = body) on two crossed planes. iA = point, length; iB = way, roll;
// iC = which, half width, how much is still inside the portal, strength.
flat in vec4 fA, fB, fC;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
uniform sampler2D Atlas;
#define uT GameT
#define uTx Atlas
#define vK fC
in vec3 vU; void main0(){ if (vU.z < vK.z) discard; vec4 t = texture(uTx, vU.xy), g = texture(uTx, vU.xy, 3.6); float a = smoothstep(.25, .6, t.a); vec3 c = mix(vec3(1., .50, .05) * t.g, vec3(1.3, 1.12, .72), t.r / max(t.a, .2) * .85); c += vec3(1.1, .8, .35) * pow(.5 + .5 * sin(vU.z * 7. - uT * 9. + vK.x), 8.) * .4; vec3 h = vec3(1., .46, .05) * g.a * .55; float f = vK.w; if (a + g.a < .02) discard; fragColor = vec4((c * a + h * (1. - a)) * f, a * f * .95); }
void main() {
    main0();
    // the bloom layer keeps only what is bright enough to glow
    if (Bloom > 0.) { float l = dot(fragColor.rgb, vec3(.299, .587, .114)); fragColor.rgb *= smoothstep(.62, .88, l) * Bloom; }
}
