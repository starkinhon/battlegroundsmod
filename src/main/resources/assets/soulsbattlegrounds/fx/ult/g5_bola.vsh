#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The blow the ground swallowed: a ball of it that boils.
uniform mat4 projectionMatrix,viewMatrix,modelMatrix; in vec3 position; uniform sampler3D uN3; uniform float uT,uS; out vec3 vN,vW;
void main(){ vec3 p=position*(1.+.35*(texture(uN3,position*.3+vec3(uS,uT*1.4,0.)).r-.5)); vec4 w=modelMatrix*vec4(p,1.); vW=w.xyz; vN=normalize(mat3(modelMatrix)*position); gl_Position=projectionMatrix*viewMatrix*w; }
