#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The tip of the lance left in the ground, with the plates of crystal that grew round it (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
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
vec3 forma(float u,float a,float c,bool li,out float h){ float s=hs(c*3.7+1.), s2=hs(c*9.1+4.); float L=c<.5?2.45:(.55+1.15*s*s)*(1.-.04*c), inc=c<.5?-.10:.34+.42*s2, A=c*2.39996+.7*s, w=c<.5?.23:.12+.10*s; float cr=ss(c*.07,c*.07+.45,uF.x); L*=cr; vec3 R=vec3(cos(A),0.,sin(A)); if(c<.5) R=vec3(0.,0.,1.); vec3 D=normalize(vec3(0.,1.,0.)+R*inc), S=normalize(cross(D,R)), N=cross(S,D); float ta=pot(max(1.-u,0.),.75)*(1.+.5*u); float bi=1.; float q=1./(abs(cos(a))+abs(sin(a))); h=cos(a); vec3 p=uP+R*(c<.5?0.:.16+.16*s)+D*L*u+S*cos(a)*q*w*ta*cr*(c<.5?1.25:1.)+N*sin(a)*q*w*.42*ta*cr; p.y-=.06; return p; }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.01923,1.),a,c,true,z)-forma(max(u-0.01923,0.),a,c,true,z), pa=forma(u,a+0.31416,c,true,z)-forma(u,a-0.31416,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
