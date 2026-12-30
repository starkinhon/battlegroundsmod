#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// A piece of a building torn off whole: it breaks up block by block once it is down (from forja/toji-remake by mod/extrair-toji.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position; in vec2 uv;
in vec4 aP; in vec3 aV,aH; out vec2 vT,vL; out vec3 vC,vB,vW; uniform mat4 uM; void main(){ vT=uv; vC=aP.rgb; vL=aV.xy; vB=aH; vec4 w=uM*vec4(position,1.); vW=w.xyz; gl_Position=projectionMatrix*viewMatrix*w; }
