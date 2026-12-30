#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The skies of the arenas (client/fx/ArenaSky): a dome round the camera, pushed to the far plane.
in vec3 Position;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
out vec3 vD;
void main() {
    vD = Position;
    gl_Position = (ProjMat * ModelViewMat * vec4(Position, 1.0)).xyww;
}
