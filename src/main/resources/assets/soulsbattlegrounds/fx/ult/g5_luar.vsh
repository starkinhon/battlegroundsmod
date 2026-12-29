#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The light that comes out round the moon.
uniform mat4 projectionMatrix,viewMatrix,modelMatrix; in vec3 position; out vec2 vP; void main(){ vP=position.xy; gl_Position=projectionMatrix*viewMatrix*modelMatrix*vec4(position,1.); }
