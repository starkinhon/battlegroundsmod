#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The flower of light of a hit (from forja/byakuya-remake by mod/extrair-byakuya.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec4 uPo;  out vec2 vP; void main(){ vP=position.xy; vec3 uEx=vec3(viewMatrix[0][0],viewMatrix[1][0],viewMatrix[2][0]), uEy=vec3(viewMatrix[0][1],viewMatrix[1][1],viewMatrix[2][1]); vec3 w=uPo.xyz+(uEx*position.x+uEy*position.y)*uPo.w; gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }
