#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The faces a cut has just opened in the blocks: hot, cooling (from forja/kokushibo-remake by extrair-lua.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uK; in vec3 aF; in vec2 aD; out vec3 vW; out float vI_; flat out float vC_; void main(){ vW=position; vI_=aD.x; vC_=aD.y; vec4 v=viewMatrix*vec4(position+aF*.004,1.); v.xyz*=.9995; gl_Position=uK-aD.x>(aD.y<.5||aD.y>2.5?3.6:2.)?vec4(2.,2.,2.,1.):projectionMatrix*v; }
