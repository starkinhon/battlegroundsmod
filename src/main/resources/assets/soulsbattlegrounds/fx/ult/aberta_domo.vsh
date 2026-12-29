#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GENERATED from the approved preview by forja/sukuna-aberta-v2/mod/extrair-aberta.js: change it there, not here.
// The black closing in on everything.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uR; out vec3 vD; void main(){ vD=position; vec3 p=position*uR*mix(.46,1.,smoothstep(5.,32.,uR))*(1.+.1*sin(position.x*9.+position.y*7.)*sin(position.z*8.-position.y*5.)*(1.-smoothstep(5.,32.,uR)))+vec3(0.,1.2,0.); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
