#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit, 77porta.js): one piece of a lightning bolt.
in vec3 Position;
// one instance: only its three groups of numbers are used
in vec4 iA, iB, iC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
flat out vec4 fA, fB, fC;
out float vS;
void main() {
    fA = iA; fB = iB; fC = iC;
    vS = Position.x;
    vec3 p = mix(iA.xyz, iB.xyz, Position.y), s = normalize(cross(iB.xyz - iA.xyz, iA.xyz));
    gl_Position = ProjMat * ModelViewMat * vec4(p + s * Position.x * iA.w, 1.);
}
