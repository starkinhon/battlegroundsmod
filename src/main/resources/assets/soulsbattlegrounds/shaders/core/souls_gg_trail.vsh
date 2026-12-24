#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): the golden air behind a flying weapon.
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
out vec3 vC; out vec3 vT, vN, vV; out float vK; out vec3 vO; void main() {
    fA = iA; fB = iB; fC = iC;
     vC = iB.xyz; vT = iA.xyz; vK = -Position.y; vO = Position; vec4 mv = ModelViewMat * iM * vec4(Position, 1.); vN = mat3(ModelViewMat) * mat3(iM) * Normal; vV = -mv.xyz; gl_Position = ProjMat * mv; }
