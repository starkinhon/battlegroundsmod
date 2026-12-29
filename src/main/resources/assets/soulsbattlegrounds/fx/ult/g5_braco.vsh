#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The rubber arm: a tube along any path, in the skin's own sleeve and hand; uHk = from where on it is black with haki.
uniform mat4 projectionMatrix,viewMatrix; in vec3 position; in vec3 normal; in vec2 uv;
in float aU; out vec2 vUv; out vec3 vW,vN,vO; out float vU; void main(){ vUv=uv; vU=aU; vO=position; vW=position; vN=normal; gl_Position=projectionMatrix*viewMatrix*vec4(position,1.); }
