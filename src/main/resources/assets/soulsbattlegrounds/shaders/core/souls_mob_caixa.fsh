#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The remade mobs' blows (client/luta/LutaFx), written from the approved preview by tools/mobs/remake/mod/shaders.py.

in vec3 vP, vN, vE;
flat in vec4 vC;
flat in vec3 vL;
out vec4 fragColor;
float h2(vec3 p) { return fract(sin(dot(p, vec3(12.9898, 78.233, 37.719))) * 43758.5453); }

void main() {
    if (vL.x < 0.) {
        fragColor = vC;
        return;
    }
    vec3 q = floor((vP - vE * .01) * 16. + .001), c = vC.rgb * (.90 + .14 * h2(q) + .08 * h2(floor(q / 3.)));
    float l = vN.y > .5 ? 1. : vN.y < -.5 ? .5 : abs(vN.x) > .5 ? .70 : .84;
    c *= l;
    c = mix(c * vec3(.82, .86, 1.02), c, step(.6, l));
    fragColor = vec4(vL.x > 1.5 ? vec3(1.) : c * vL, vC.a);
}
