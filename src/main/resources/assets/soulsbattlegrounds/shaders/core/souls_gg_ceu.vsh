#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit, 77porta.js): the seal in the sky.
in vec3 Position;
// one instance: its matrix (camera-relative) and its numbers
in vec4 iM0, iM1, iM2, iM3, iA, iB, iC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
flat out vec4 fA, fB, fC;
out vec2 vUv;
void main() {
    fA = iA; fB = iB; fC = iC;
    vUv = Position.xy * .5 + .5;
    gl_Position = ProjMat * ModelViewMat * mat4(iM0, iM1, iM2, iM3) * vec4(Position, 1.);
}
