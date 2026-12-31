#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The burst an aura is born with (from forja/auras-novas by mod/extrair-auras.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform mat4 modelMatrix; uniform float uK; out vec3 vN,vV; out float vK; void main(){ vec3 p=normalize(position); float k=gn(p*2.6+4.1+uK*3.)*.5+gn(p*6.1-4.1)*.2; vK=k; vec4 w=modelMatrix*vec4(p*vec3(1.,1.15,1.)*(1.+.22*k),1.); vN=p; vV=uCam-w.xyz; gl_Position=projectionMatrix*viewMatrix*w; }
