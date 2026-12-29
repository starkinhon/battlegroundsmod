#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Fist and palm, block by block with rounded edges.
uniform mat4 projectionMatrix,viewMatrix,modelMatrix; in vec3 position; in vec3 normal;
uniform vec3 uAma; out vec3 vW,vN,vO; void main(){ vO=position; vec3 p=position; p*=mix(vec3(1.),vec3(1.+uAma.x*.35*(1.-p.z*p.z)),1.); p.x+=uAma.y*p.y*p.y*.3; p.z+=uAma.z*max(p.y,0.)*max(p.y,0.)*.35; vec4 w=modelMatrix*vec4(p,1.); vW=w.xyz; vN=normalize(mat3(modelMatrix)*normal); gl_Position=projectionMatrix*viewMatrix*w; }
