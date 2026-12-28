#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The black hole over him: a true black disk, its thin ring of caught light and the ink it drinks.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
uniform mat4 projectionMatrix,viewMatrix,modelMatrix,modelViewMatrix; in vec3 position; in vec3 normal; in vec2 uv;
out vec2 vP; uniform vec3 uP; uniform float uS; void main(){ vP=position.xy; vec4 v=viewMatrix*vec4(uP,1.); v.xy+=position.xy*uS; gl_Position=projectionMatrix*v; }
