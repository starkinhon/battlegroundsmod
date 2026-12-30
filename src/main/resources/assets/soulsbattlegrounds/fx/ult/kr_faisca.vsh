#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Sparks: needles drawn out the way they go (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
in vec4 aA,aB; in vec3 aC; uniform float uK,uGrav; out vec3 vQ; flat out float vI; void main(){ float q=uK-aA.w, k=q/aB.w; vI=k; vQ=vec3(0.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float fr=aC.z; vec3 ve=aB.xyz*exp(-q*fr)+vec3(0.,-uGrav*q,0.), p=aA.xyz+aB.xyz*(1.-exp(-q*fr))/fr+vec3(0.,-.5*uGrav*q*q,0.); float L=length(ve); vec3 d=ve/max(L,.01),x,y; eixos(d,x,y); float u=position.x, f=position.y, w=aC.x*pot(sin(3.14159*pot(u,.7)),.8)*(1.-k*k); p+=d*(u-1.)*min(L*.045,.9)*aC.y*ss(0.,.12,k+.04)+(x*cos(f)+y*sin(f))*w; vQ=vec3(u,cos(f),sin(f)); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
