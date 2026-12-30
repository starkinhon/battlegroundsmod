#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The air the disc has cut, a sheet that wanes behind it (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec2 aQ; out vec2 vQ; out vec3 vW; void main(){ vQ=aQ; vW=position; gl_Position=projectionMatrix*viewMatrix*vec4(position,1.); }
