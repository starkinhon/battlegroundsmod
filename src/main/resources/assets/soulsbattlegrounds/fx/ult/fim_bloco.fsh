#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// rendertype_entity_cutout, for the copies FimBlocos draws.
uniform sampler2D uAtlas;
uniform vec4 uNevoa;
uniform vec2 uNevoaD;
in vec2 vT;
in vec4 vC, vL;
in float vD;
out vec4 fragColor;

void main() {
    vec4 c = texture(uAtlas, vT);
    if (c.a < .1) discard;
    c *= vC * vL;
    float f = vD <= uNevoaD.x ? 0. : vD < uNevoaD.y ? smoothstep(uNevoaD.x, uNevoaD.y, vD) : 1.;
    fragColor = vec4(mix(c.rgb, uNevoa.rgb, f * uNevoa.a), c.a);
}
