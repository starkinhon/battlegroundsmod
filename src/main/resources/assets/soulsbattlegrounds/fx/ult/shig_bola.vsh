#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The ball of fire he throws (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
in vec4 iO,iD,iS; uniform float uFora; out vec3 vW; flat out vec4 vO,vS; void main(){ vO=iO; vS=iS; vW=iO.xyz+position*iO.w*uFora; gl_Position=iO.w<.001?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(vW,1.); }
