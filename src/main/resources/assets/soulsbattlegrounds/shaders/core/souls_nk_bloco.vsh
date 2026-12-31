#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

in vec3 Position;
in vec2 UV0;
in vec4 Color;
in vec3 Normal;
uniform mat4 ModelViewMat, ProjMat, ModelMat;
out vec3 vW, vN;
out vec2 vU;
out vec4 vK;
void main(){ vec4 w=ModelMat*vec4(Position,1.); vW=w.xyz; vN=mat3(ModelMat)*Normal; vU=UV0; vK=Color; gl_Position=ProjMat*ModelViewMat*w; }
