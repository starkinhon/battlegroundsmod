#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The hole a hand opens in the ground (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
in vec4 aA; in vec3 aB; uniform float uK; out vec2 vP; flat out float vS; out vec3 vW; void main(){ float q=uK-aA.w, k=clamp(q/.10,0.,1.)*ss(aB.y,aB.y-.35,q); vS=aB.z; vP=position.xz*1.5; vW=vec3(aA.x,.012+.004*fract(aB.z*9.),aA.z)+vec3(position.x,0.,position.z)*aB.x*k*1.5; gl_Position=k<.01?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(vW,1.); }
