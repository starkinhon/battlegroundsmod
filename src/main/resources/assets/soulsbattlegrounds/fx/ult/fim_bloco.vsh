#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The copy of a block that falls apart in the Decadencia (client/fx/ult/FimBlocos): turned, shrunk and sunk as DecayBlocks.render
// does it, lit as the game lights the blocks it draws by themselves (rendertype_entity_solid).
uniform mat4 projectionMatrix, viewMatrix;
uniform vec3 uO, uL0, uL1, uTinta;
uniform float uAgora, uForma;
uniform sampler2D uLuzes;
in vec3 position;
in vec3 normal;
in vec2 uv;
in vec4 aA;
in vec4 iC;
in vec4 iD;
out vec2 vT;
out vec4 vC, vL;
out float vD;

vec3 gira(vec3 p, vec3 e, float a) {
    float c = cos(a), s = sin(a);
    return p * c + cross(e, p) * s + e * dot(e, p) * (1. - c);
}

void main() {
    float age = uAgora - iC.w, rn = iD.x, k = min(1., (age - .5) / (.8 + rn * .7));
    vec3 e = normalize(vec3(rn - .5, .35, fract(rn * 7.3) - .5));
    float a = k * (1.5 + rn * 2.);
    vec3 p = gira((position - .5) * (1. - k * k), e, a) + iC.xyz + uO, n = gira(normal, e, a);
    p.y -= k * k * .7;
    float d = min(1., (max(0., dot(uL0, n)) + max(0., dot(uL1, n))) * .6 + .4);
    vC = vec4(mix(vec3(1.), uTinta, aA.x) * d, 1.);
    vL = texelFetch(uLuzes, ivec2(max(iD.yz, aA.yz)) / 16, 0);
    vT = uv;
    vD = uForma < .5 ? length(p) : max(length(p.xz), abs(p.y));
    gl_Position = age < .5 || k >= 1. ? vec4(2., 2., 2., 1.) : projectionMatrix * viewMatrix * vec4(p, 1.);
}
