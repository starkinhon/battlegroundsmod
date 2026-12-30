#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Blocks the Decadencia reaches: dry, cracked in plates, light leaking, the plates going one by one (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec3 normal; in vec2 uv; in vec4 aA; in vec3 aB; out vec2 vT; out vec4 vC; out vec3 vL,vW,vN; void main(){ vT=uv; vC=aA; vL=aB; vW=position; vN=normal; gl_Position=projectionMatrix*viewMatrix*vec4(position,1.); }
