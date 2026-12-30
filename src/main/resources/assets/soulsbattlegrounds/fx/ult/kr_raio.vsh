#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Taiyoken: rays scratched out of his head (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
in vec4 aA,aB; uniform vec3 uC; uniform float uK; out vec3 vN,vW; out float vU; flat out float vI; void main(){ float q=uK-aB.z, k=q/aB.w; vI=k; vN=vW=vec3(0.); vU=0.; if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 d=normalize(aA.xyz),x,y; eixos(d,x,y); float u=position.x, f=position.y; float sai=1.-exp(-k*16.), de=aB.x+aA.w*pot(k,1.4)*.92, ate=aB.x+aA.w*sai; de=min(de,ate); float w=aB.y*pot(sin(3.14159*pot(u,.62)),1.1)*(1.-.6*k)*(.35+.65*sai); vec3 n=x*cos(f)+y*sin(f); vec3 p=uC+d*mix(de,ate,u)+n*w; vN=n; vW=p; vU=u; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
