#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The aura's light on the body: the edges of each part light up, pixel by pixel (from forja/auras-novas by mod/extrair-auras.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform mat4 modelMatrix; in vec3 normal; in vec2 uv; in vec4 aC; out vec4 vB; out vec2 vUv; out vec3 vW,vN; void main(){ vB=aC; vUv=uv; vec4 w=modelMatrix*vec4(position,1.); vW=w.xyz; vN=normalize(mat3(modelMatrix)*normal); vec4 p=projectionMatrix*viewMatrix*w; vec4 q=projectionMatrix*viewMatrix*vec4(mix(w.xyz,uCam,.004),1.); p.z=q.z/q.w*p.w; gl_Position=p; }
