#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The new Shibuya's signs and screens, all in one draw (client/fx/cidade): as the approved preview (tools/mundo/shibuya/pagina.html).

in vec3 Position;
in vec2 iQ;
in vec4 iA;
in float iOn;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 Origem;

out vec2 q;
out vec3 P;
out float D;
flat out vec4 A;

void main() {
    q = iQ;
    A = iA;
    P = Position;
    vec4 v = ModelViewMat * vec4(Position + Origem, 1.0);
    D = length(v.xyz);
    // a sign whose wall is gone, or whose chunk is not here: nothing
    gl_Position = iOn < 0.5 ? vec4(2.0, 2.0, 2.0, 1.0) : ProjMat * v;
}
