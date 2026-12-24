#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): the sky closing over the Enuma Elish, red clouds turning
// round an eye above him (iA = how closed, spin, seconds; iB.xy = where the eye is). Only over the sky: it sits at the far end.
in vec3 Position;
in vec3 Normal;
in vec4 Color;
in vec3 Smooth;
in vec2 UV0;
in vec4 iM0, iM1, iM2, iM3, iA, iB, iC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
flat out vec4 fA, fB;
out vec3 vP;
void main() {
    fA = iA;
    fB = iB;
    vP = Position;
    gl_Position = ProjMat * ModelViewMat * vec4(Position * 50., 1.);
    gl_Position.z = gl_Position.w * .9999999;
}
