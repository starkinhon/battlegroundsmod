#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// For an instant of the Taiyoken the bodies are blue scratched silhouettes, white on the side of the light (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
uniform mat4 projectionMatrix,viewMatrix; in vec3 position,normal; in vec2 uv; uniform vec3 uC;
out vec2 vUv; out vec3 vW,vN,vO; void main(){ vUv=uv; vO=position*16.; vW=position+uC; vN=normal; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
