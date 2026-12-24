#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): Ea, a cylinder of the blade (iA = heat, seconds, which; iB = the plane of the portal it comes out of).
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
out vec2 vUv; out vec3 vN, vV, vP2; 

out float vCl; void main() {
    fA = iA; fB = iB; fC = iC;
     vUv = UV0; vP2 = Position; vec4 mv = ModelViewMat * iM * vec4(Position, 1.); vN = mat3(ModelViewMat) * mat3(iM) * Normal; vV = -mv.xyz; gl_Position = ProjMat * mv; vCl = dot(iB.xyz, (iM * vec4(Position, 1.)).xyz) + iB.w;

 }
