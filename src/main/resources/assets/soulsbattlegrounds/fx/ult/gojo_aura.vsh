#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The glow round a ball of energy: one card that faces the eye.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec4 uO; uniform float uR; out vec2 vP; void main(){ vP=position.xy; vec4 c=viewMatrix*vec4(uO.xyz,1.); c.xyz+=normalize(-c.xyz)*uR*1.02; c.xy+=position.xy*uO.w; gl_Position=projectionMatrix*c; }
