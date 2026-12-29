#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Conqueror's haki bolts and the white streaks of wind.
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec3 aL; in vec3 aC; out vec3 vL,vC; void main(){ vL=aL; vC=aC; gl_Position=projectionMatrix*viewMatrix*vec4(position,1.); }
