#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The ground pulled up like a sheet: the real blocks of the place.
uniform mat4 projectionMatrix,viewMatrix; in vec3 position; in vec3 normal; in vec2 uv;
in vec4 aC; in vec2 aL; out vec2 vUv,vL; out vec3 vW,vN,vC; void main(){ vUv=uv; vL=aL; vC=aC.rgb; vW=position; vN=normal; gl_Position=projectionMatrix*viewMatrix*vec4(position,1.); }
