#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): the glow round a portal: tongues of light in its plane (iB.y 0) and a round halo (1).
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
#define uR iB.x
#define uB iB.y
#define uGl iB.z
out vec2 vP; out vec4 vG; out float vE; void main() {
    fA = iA; fB = iB; fC = iC;
     vG = iA; vP = Position.xy * uR; mat4 M = mat4(iM0, iM1, iM2, iM3); float sz = length(iM0.xyz); vec4 c = ModelViewMat * vec4(iM3.xyz, 1.); vE = abs(dot(normalize((ModelViewMat * vec4(iM2.xyz, 0.)).xyz), normalize(c.xyz))); vec4 v = uB > .5 ? c + vec4(vP * sz, 0., 0.) : ModelViewMat * M * vec4(vP, 0., 1.); if (uB < .5) v.xyz *= 1.004; gl_Position = ProjMat * v; }
