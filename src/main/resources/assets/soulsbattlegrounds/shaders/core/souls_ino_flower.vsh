#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Ino's flower beds in one instanced draw (client/fx/InoFlowers). The same as souls_ki kind 68 (a lit solid piece),
// line by line, with Model and Color per instance instead of per draw.

in vec3 Position;
in vec4 iM0;
in vec4 iM1;
in vec4 iM2;
in vec4 iM3;
in vec3 iCol;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec3 vN;
flat out vec3 vCol;

void main() {
    mat4 Model = mat4(iM0, iM1, iM2, iM3);
    vec3 n = normalize(Position);
    vN = transpose(inverse(mat3(Model))) * n;                          // squashed petals keep their normals
    vCol = iCol;
    gl_Position = ProjMat * ModelViewMat * (Model * vec4(Position, 1.0));
}
