#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// What is left of the dome.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
uniform mat4 projectionMatrix,viewMatrix,modelMatrix,modelViewMatrix; in vec3 position; in vec3 normal; in vec2 uv;
in vec4 aP; in vec4 aV; in vec3 aR; out vec3 vN2,vW; out float vK; uniform float uTc; uniform vec3 uImp; mat3 rx(float a){ float c=cos(a),s=sin(a); return mat3(1.,0.,0.,0.,c,-s,0.,s,c); } mat3 ry(float a){ float c=cos(a),s=sin(a); return mat3(c,0.,s,0.,1.,0.,-s,0.,c); } void main(){ float q=max(uTc,0.), k=clamp(1.-q/aV.w,0.,1.); mat3 m=ry(aR.x+q*aR.y)*rx(aR.z+q*aR.y*1.3); vec3 w=uImp+aP.xyz+aV.xyz*(1.-exp(-q*1.5))/1.5+vec3(0.,-6.5*q*q,0.)+m*(position*aP.w*min(k*4.,1.)); vN2=m*vec3(0.,0.,1.); vW=w; vK=k; gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }
