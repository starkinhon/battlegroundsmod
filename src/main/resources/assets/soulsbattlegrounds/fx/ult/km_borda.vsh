#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The light round his body in the Mafuba (from forja/kame-remake by mod/extrair-kame.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform mat4 modelMatrix; in vec3 normal; uniform float uG; void main(){ vec4 w=modelMatrix*vec4(position,1.); w.xyz+=normalize(normal)*uG; gl_Position=projectionMatrix*viewMatrix*w; }
