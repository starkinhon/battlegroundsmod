#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Pain's look (client/fx/pain/PnFx), the preview's SHELL_V: camera-relative positions, world normals; UV0.x carries the
// latitude round the shell's axis (the Rinnegan's rings), UV0 the disk's uv.
in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 vUv;
out vec3 vW;
out vec3 vN;
out vec4 vC;

void main() {
    vUv = UV0;
    vW = Position;
    vN = Normal;
    vC = Color;
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
}
