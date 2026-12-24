#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit, 77porta.js): the streak behind each weapon of the rain.
in vec3 Position;
// one instance: only its three groups of numbers are used
in vec4 iA, iB, iC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
flat out vec4 fA, fB, fC;
out vec2 vQ;
void main() {
    fA = iA; fB = iB; fC = iC;
    vQ = Position.xy;
    vec3 d = iB.xyz, c = iA.xyz - d * iA.w * Position.y, s = normalize(cross(d, c));
    float w = (.05 + .30 * fract(iB.w)) * mix(1., .15, Position.y) + .0011 * length(c);
    gl_Position = ProjMat * ModelViewMat * vec4(c + s * Position.x * w, 1.);
}
