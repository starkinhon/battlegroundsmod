#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The remade mobs' blows (client/luta/LutaFx), written from the approved preview by tools/mobs/remake/mod/shaders.py.

in vec3 Position;
in vec4 iP, dado;
in vec3 iC;
uniform mat4 ModelViewMat, ProjMat;
out vec2 p;
out vec4 D;
out vec3 c;
void main() {
    vec3 position = Position;
    p=position.xy;D=dado;c=iC;
    vec3 o=iP.xyz;
    float s=iP.w;
    vec3 R=vec3(ModelViewMat[0][0],ModelViewMat[1][0],ModelViewMat[2][0]),V=vec3(ModelViewMat[0][1],ModelViewMat[1][1],ModelViewMat[2][1]);gl_Position=ProjMat*ModelViewMat*vec4(o+(R*p.x+V*p.y)*s*(D.z>.5?1.:1.28),1.);}
