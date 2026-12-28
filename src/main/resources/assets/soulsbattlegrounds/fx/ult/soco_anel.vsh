#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// A ring of steam where the front broke through the air.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
uniform mat4 projectionMatrix,viewMatrix,modelMatrix,modelViewMatrix; in vec3 position; in vec3 normal; in vec2 uv;
uniform float uZ,uK,uR0; out vec3 vP,vW; void main(){ float a=uv.x*6.28318, v=uv.y, R0=max(.4,min(1.+.13*uZ,20.)); float ab=1.-pot(1.-uK,3.); float r=R0*(1.05+ab*(.5+uR0*v)); float z=uZ-v*v*R0*(.5+.7*ab)+ab*R0*.9; vec3 w=vec3(cos(a)*r,1.4+.05*uZ+sin(a)*r,z); vP=vec3(a,v,r); vec4 q=modelMatrix*vec4(w,1.); vW=q.xyz; gl_Position=projectionMatrix*viewMatrix*q; }
