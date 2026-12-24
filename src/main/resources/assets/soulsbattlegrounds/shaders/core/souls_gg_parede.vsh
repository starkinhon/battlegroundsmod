#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit, 77porta.js): one portal of the wall of 2000.
in vec3 Position;
// one instance: only its three groups of numbers are used
in vec4 iA, iB, iC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
flat out vec4 fA, fB, fC;
out vec2 vP;
void main() {
    fA = iA; fB = iB; fC = iC;
    vP = Position.xy * 1.75;
    vec3 n = iC.xyz, u = normalize(cross(vec3(0., 1., .001), n)), v = cross(n, u);
    gl_Position = ProjMat * ModelViewMat * vec4(iB.xyz + (u * vP.x + v * vP.y) * iA.w, 1.);
}
