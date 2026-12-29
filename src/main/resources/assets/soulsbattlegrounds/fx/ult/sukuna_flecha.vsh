#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Sukuna's fire: ball, column, shaft and spear head in one continuous shape, painted in bands (from forja/sukuna-remake by extrair-mod.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform mat4 uMat; uniform vec3 uB0,uB1; out vec3 vW; void main(){ vec4 w=uMat*vec4(mix(uB0,uB1,position+.5),1.); vW=w.xyz; gl_Position=projectionMatrix*viewMatrix*w; }
