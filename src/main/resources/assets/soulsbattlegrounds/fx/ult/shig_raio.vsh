#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Lightning: broken lines made again twelve times a second, always turned to the eye (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec3 aAnt,aSeg; in vec3 aX; out float vV,vU; void main(){ vec4 a=viewMatrix*vec4(aAnt,1.), p=viewMatrix*vec4(position,1.), b=viewMatrix*vec4(aSeg,1.); vec3 t=normalize(b.xyz-a.xyz+vec3(1e-5)); vec3 l=normalize(cross(t,normalize(p.xyz))+vec3(1e-5)); p.xyz+=l*aX.x*aX.y; vV=aX.x; vU=aX.z; gl_Position=projectionMatrix*p; }
