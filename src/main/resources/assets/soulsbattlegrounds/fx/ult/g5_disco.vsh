#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Whoever the cymbal flattened: their skin painted on a disc that wobbles.
uniform mat4 projectionMatrix,viewMatrix,modelMatrix; in vec3 position; in vec2 uv;
in float aS; uniform vec4 uMo; out vec2 vU; out vec3 vW; out float vS,vR; void main(){ vU=uv; vS=aS; vec3 p=position; float r=length(p.xy), a=atan(p.y,p.x); vR=r; p.z+=uMo.x*r*r*sin(2.*a+uMo.y)+uMo.z*p.x*p.x; vec4 w=modelMatrix*vec4(p,1.); vW=w.xyz; gl_Position=projectionMatrix*viewMatrix*w; }
