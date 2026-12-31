#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The auras, first pass, on a small picture: where along each line of sight the flame is deepest, behind and in front of the body (from forja/auras-novas by mod/extrair-auras.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform vec3 uPe,uLim,uBX,uBY,uBZ; uniform float uTam; out vec3 vP; void main(){ vec3 p=position; p.xz*=uLim.x*2.; p.y=mix(uLim.y,uLim.z,p.y+.5); vP=uPe+(uBX*p.x+uBY*p.y+uBZ*p.z)*uTam; gl_Position=projectionMatrix*viewMatrix*vec4(vP,1.); }
