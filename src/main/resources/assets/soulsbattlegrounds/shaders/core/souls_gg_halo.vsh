#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): the halo of a weapon of light: its silhouette blown up (iC.x), pushed back in depth.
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
#define uG iC.x
out vec3 vN2, vV, vNe, vLo; out vec4 vFx; void main() {
    fA = iA; fB = iB; fC = iC;
     vFx = iA; vNe = iB.xyz; vLo = Position; vec4 mv = ModelViewMat * iM * vec4(Position + Smooth * uG, 1.); vN2 = mat3(ModelViewMat) * mat3(iM) * Smooth; vV = -mv.xyz; gl_Position = ProjMat * mv; vec4 q = ProjMat * (mv + vec4(0., 0., -.55 * length(iM1.xyz), 0.)); gl_Position.z = q.z / q.w * gl_Position.w; }
