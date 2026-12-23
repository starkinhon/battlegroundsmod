#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): the light version of the burst, one card facing the camera.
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
out vec3 vQ, vC0; out vec4 vP; void main() {
    fA = iA; fB = iB; fC = iC;
     vec4 c = ModelViewMat * vec4(iA.xyz, 1.); vec3 cr = vec3(ModelViewMat[0][0], ModelViewMat[1][0], ModelViewMat[2][0]), cu = vec3(ModelViewMat[0][1], ModelViewMat[1][1], ModelViewMat[2][1]); vec2 q = Position.xy * 1.2; vQ = cr * q.x + cu * q.y; vP = iB;  c.xy += q * iA.w; c.z += iA.w * .35; gl_Position = ProjMat * c; }
