#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Flat cartoon ink: ribbons that always face whoever looks.
uniform mat4 projectionMatrix,viewMatrix; in vec3 position; void main(){ gl_Position=projectionMatrix*viewMatrix*vec4(position,1.); }
