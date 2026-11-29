#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The body Todo swapped away (TodoAfter, preview todo-shinjuku.html AFTER_V): the entity's own model drawn where it
// stood. Positions come in relative to the camera, world axes; the normal is in the same space, so the view direction
// is just -Position.
in vec3 Position;
in vec4 Color;
in vec2 UV0;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec3 vN;
out vec3 vV;
out float vY;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    vN = Normal;
    vV = -Position;
    vY = Position.y;
}
