#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The new Shibuya's cars, trains and traffic lights: one mesh drawn many times (client/fx/cidade).

in vec3 Position;
in vec3 iN;
in vec4 iC;
in vec4 iO;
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
    vec3 p = iO.xyz + vec3(Position.x * a + Position.z * b, Position.y, -Position.x * b + Position.z * a);
    N = vec3(iN.x * a + iN.z * b, iN.y, -iN.x * b + iN.z * a);
    C = iC;
    L = texture(Sampler2, clamp((iL + 0.5) / 16.0, 0.5 / 16.0, 15.5 / 16.0)).rgb;
    vec4 v = ModelViewMat * vec4(p + Origem, 1.0);
    D = length(v.xyz);
    gl_Position = ProjMat * v;
}
