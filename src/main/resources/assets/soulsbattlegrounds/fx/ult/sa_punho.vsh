#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The fist of air: a closed hand carved in steam dragging a twisted tail (from forja/saitama-remake by mod/extrair-saitama.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec4 uPu; out vec3 vW; void main(){ vec3 c=vec3(0.,1.45+.22*uPu.y,uPu.x); vW=c+vec3(position.xy*2.7,(position.z-.5)*7.4+1.35)*uPu.y; vW.z=max(vW.z,.75); gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
