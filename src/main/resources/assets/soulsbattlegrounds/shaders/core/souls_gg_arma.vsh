#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit, 77porta.js): a weapon seen from afar.
in vec3 Position;
// one instance: only its three groups of numbers are used
in vec4 iA, iB, iC;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
flat out vec4 fA, fB, fC;
out vec3 vU;
void main() {
    fA = iA; fB = iB; fC = iC;
    vec3 d = iB.xyz, a = normalize(cross(abs(d.y) > .98 ? vec3(1., 0., 0.) : vec3(0., 1., 0.), d)), b = cross(d, a);
    float c = cos(iB.w), s = sin(iB.w);
    vec3 e = Position.z < .5 ? a * c + b * s : b * c - a * s;
    float y = mix(-.06, 1.06, Position.y);
    vU = vec3((iC.x + (Position.x * .5 + .5) * .98 + .01) / 20., (Position.y * .996 + .002 + step(.5, Position.z)) * .5, y);
    gl_Position = ProjMat * ModelViewMat * vec4(iA.xyz + d * (y - 1.) * iA.w + e * Position.x * iC.y, 1.);
}
