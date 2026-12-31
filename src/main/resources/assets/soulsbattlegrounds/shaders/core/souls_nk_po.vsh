#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// One puff per quad: UV0 is its corner (-1 to 1), Color its age, its seed and its kind, Normal.x how thick it is.
in vec3 Position;
in vec2 UV0;
in vec4 Color;
in vec3 Normal;
uniform mat4 ModelViewMat, ProjMat;
out vec2 vQ;
out vec4 vI;
out float vA;
void main(){ vQ=UV0; vI=Color; vA=Normal.x; gl_Position=ProjMat*ModelViewMat*vec4(Position,1.); }
