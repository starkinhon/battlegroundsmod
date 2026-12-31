#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Rings of light on the ground, as on a lake (from forja/byakuya-remake by mod/extrair-byakuya.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec4 iA; in vec3 iB; uniform float uK; out vec2 vP; out vec3 vW; flat out vec3 vI; void main(){ float q=(uK-iA.w)/iB.x; vI=vec3(q,iB.y,iA.z); vP=position.xz; vW=vec3(iA.x+position.x*iA.z,iB.z+.05+iB.y*.012,iA.y+position.z*iA.z); gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); if(q<=0.||q>=1.) gl_Position=vec4(2.,2.,2.,1.); }
