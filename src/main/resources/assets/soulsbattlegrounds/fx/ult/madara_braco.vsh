#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Madara's Susanoo arm: deep indigo, chakra running inside, the light line on its edges (from forja/madara-remake by extrair-madara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec3 normal; uniform vec3 uCam; uniform mat4 uM[14]; uniform vec3 uOm; uniform float uInf; in float aB; in vec3 aE; out vec3 vW,vN,vL,vE; out float vF,vB; void main(){ int b=int(aB+.5); mat4 m=uM[b]; vec4 w=m*vec4(position,1.); vN=normalize(mat3(m)*normal+1e-9); w.xyz+=vN*uInf; vW=w.xyz; vL=position+vec3(aB*1.7,0.,aB*.6); vE=aE; vB=aB; vF=distance(vW,uOm); gl_Position=projectionMatrix*viewMatrix*w; }
