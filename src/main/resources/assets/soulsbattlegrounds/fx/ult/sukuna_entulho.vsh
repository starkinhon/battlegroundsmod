#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Pieces of buildings thrown by the burst, hot on the side of the fire (from forja/sukuna-remake by extrair-mod.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec3 normal;
in vec4 aA,aB,aC; in vec3 iD; uniform float uK; out vec3 vO,vN,vW; flat out vec3 vS; flat out float vI; float ss(float a,float b,float x){ x=clamp((x-a)/(b-a),0.,1.); return x*x*(3.-2.*x); }
void main(){ float t=uK-aB.w; vI=t/aC.w; if(t<=0.||vI>=1.){ gl_Position=vec4(0.,0.,-9.,1.); return; } vec3 ax=normalize(aC.xyz); float a=aA.w+t*length(aC.xyz), c=cos(a), s=sin(a); vec3 v=position*iD*(1.-ss(.7,1.,vI)), n=normal; vO=position*iD; vS=iD; vN=n*c+cross(ax,n)*s+ax*dot(ax,n)*(1.-c); v=v*c+cross(ax,v)*s+ax*dot(ax,v)*(1.-c); float k=(1.-exp(-t*.55))/.55; vW=aA.xyz+aB.xyz*k-vec3(0.,17.*t*t,0.)+v; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
