#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// What moves in the places made from zero (client/fx/cidade/CityThings): one box drawn many times, each with its own size and colour.

in vec3 Position;
in vec3 iN;
in vec4 iO;
in vec3 iS;
in vec4 iC;
in vec2 iL;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 Origem;
uniform sampler2D Sampler2;

out vec3 N;
out float D;
flat out vec4 C;
flat out vec3 L;

void main() {
    float a = cos(iO.w), b = sin(iO.w);
    vec3 q = Position * iS, p = iO.xyz + vec3(q.x * a + q.z * b, q.y, -q.x * b + q.z * a);
    N = vec3(iN.x * a + iN.z * b, iN.y, -iN.x * b + iN.z * a);
    C = iC;
    L = texture(Sampler2, clamp((iL + 0.5) / 16.0, 0.5 / 16.0, 15.5 / 16.0)).rgb;
    vec4 v = ModelViewMat * vec4(p + Origem, 1.0);
    D = length(v.xyz);
    gl_Position = ProjMat * v;
}
