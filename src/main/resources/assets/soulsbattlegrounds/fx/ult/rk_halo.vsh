#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The soft light round each bar (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float hs(float n){ return fract(sin(n*127.1+311.7)*43758.5453); }
uniform vec3 uP;uniform vec4 uF;
const vec3 SOLD=vec3(-.669,.669,-.322);
void barra(float c,out vec3 R,out vec3 S,out vec3 N){ float A=c*1.0472+.5236+(hs(c*3.)-.5)*.10, el=(mod(c,2.)<.5?1.:-1.)*(.20+.16*hs(c*5.)); R=vec3(cos(A)*cos(el),sin(el),sin(A)*cos(el)); S=normalize(cross(vec3(0.,1.,0.),R)); N=cross(R,S); }vec3 forma(float u,float a,float c,bool li,out float h){ vec3 R,S,N; barra(c,R,S,N); float de=ss(c*.05,c*.05+.70,uF.x); float r0=mix(4.6,.24,de*de), L=2.25*ss(0.,.35,uF.x+.05); float ca=cos(a), sa=sin(a); float q=pot(pot(abs(ca),6.)+pot(abs(sa),6.),-1./6.); float fe=pot(max(1.-pot(abs(u*2.-1.),14.),0.),.5); h=ca*q; return uP+R*(r0-.2+(L+.4)*u)+(S*ca*.52+N*sa*.36)*pot(q,.0)*pot(max(sin(3.14159*u),0.),.35); }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.02083,1.),a,c,true,z)-forma(max(u-0.02083,0.),a,c,true,z), pa=forma(u,a+0.17453,c,true,z)-forma(u,a-0.17453,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
