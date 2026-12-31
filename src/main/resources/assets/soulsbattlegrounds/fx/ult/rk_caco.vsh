#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Pieces of ice: each with a cut of its own, falls, bounces once and lies there (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float hs(float n){ return fract(sin(n*127.1+311.7)*43758.5453); }
in vec4 aA,aB,aC; uniform float uK,uG,uAch; out vec3 vW,vQ; flat out vec3 vS; vec3 rot(vec3 p,vec3 k,float a){ float c=cos(a),s=sin(a); return p*c+cross(k,p)*s+k*dot(k,p)*(1.-c); }
void main(){ float q=uK-aB.w,k=q/aC.z,s=aA.w; vS=vec3(s,k,0.); vW=vQ=vec3(0.); if(q<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float ch=aC.y+aC.x*.22, tq=(aB.y+sqrt(max(aB.y*aB.y+2.*uG*max(aA.y-ch,0.),0.)))/uG, a1=min(q,tq); vec3 p=aA.xyz; p.xz+=aB.xz*(1.-exp(-a1*.7))/.7; p.y+=aB.y*a1-.5*uG*a1*a1; float b=q-tq, vb=min((uG*tq-aB.y)*.28,2.6), tb=2.*vb/uG, a2=clamp(b,0.,tb); if(b>0.){ p.y=ch+vb*a2-.5*uG*a2*a2; p.xz+=aB.xz*exp(-tq*.7)*.45*a2; }
 vec3 e=position; vec3 hv=vec3(hs(dot(floor(position*7.+.5),vec3(3.1,7.7,13.3))+s*91.),hs(dot(floor(position*7.+.5),vec3(9.1,2.7,5.3))+s*37.),0.); e*=.55+.75*hv.x; e.x*=.45+.5*hs(s*17.); e.y*=aC.w*(.8+.7*hv.y); e.z*=(.6+.5*hs(s*29.))*uAch;
 vec3 ax=normalize(vec3(hs(s*3.)-.5,hs(s*5.)-.5,hs(s*7.)-.5)+1e-3); float gi=hs(s*11.)*6.283+min(q,tq)*(3.+9.*hs(s*13.))+a2*3.; e=rot(e,ax,gi); vQ=position*aC.x*2.+s*40.; float z=aC.x*ss(0.,.03,q)*(1.-ss(.62,1.,k)); vW=p+e*z; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
