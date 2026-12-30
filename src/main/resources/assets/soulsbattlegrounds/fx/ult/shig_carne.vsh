#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// His own skin closing over the flesh: the arm down to where it is back, and the wounds of the body (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform mat4 modelMatrix;
in vec3 normal; in vec2 uv;
out vec2 vUv; out vec3 vW,vN,vO; void main(){ vUv=uv; vO=position; vec4 w=modelMatrix*vec4(position,1.); vW=w.xyz; vN=normalize(mat3(modelMatrix)*normal); gl_Position=projectionMatrix*viewMatrix*w; }
