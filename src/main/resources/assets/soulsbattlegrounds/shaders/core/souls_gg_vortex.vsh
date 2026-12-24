#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): Enuma Elish, the vortex in three layers turning against each other (iA = head, tail, spin, flow; iB = seed, fade, mode, heat; iC.x = the blade).
in vec3 Position;
in vec3 Normal;
in vec4 Color;
in vec3 Smooth;
in vec2 UV0;
// one instance: its matrix (camera-relative) and three numbers of its own
in vec4 iM0, iM1, iM2, iM3, iA, iB, iC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
#define iM mat4(iM0, iM1, iM2, iM3)
flat out vec4 fA, fB, fC;
out vec3 vW; flat out vec3 fX, fY, fZ, fO; flat out float fL, fR; void main() {
    fA = iA; fB = iB; fC = iC;
     fX = normalize(iM0.xyz); fY = normalize(iM1.xyz); fZ = normalize(iM2.xyz); fL = length(iM2.xyz); fR = length(iM0.xyz) / 2.8; fO = iM3.xyz - iM2.xyz * .5; vec4 w = iM * vec4(Position, 1.); vW = w.xyz; gl_Position = ProjMat * ModelViewMat * w; }
