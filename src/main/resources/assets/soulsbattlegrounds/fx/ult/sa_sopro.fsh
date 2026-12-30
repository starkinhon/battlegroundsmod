#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 vapor(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.50,.57,.67),vec3(.80,.86,.92),ss(.05,.5,s)),vec3(1.03,1.03,1.01),ss(.5,.95,s)); }
vec3 terra(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.33,.27,.21),vec3(.68,.59,.47),ss(.05,.5,s)),vec3(.98,.93,.82),ss(.5,1.,s)); }
uniform float uForca; in vec3 vQ,vN,vW; flat in vec3 vS; out vec4 o; void main(){ float u=vQ.x,k=vS.y,s=vS.x*60.; float n=gn(vec3(u*2.2-uT*1.5,vQ.y*4.5+s,s))*.8+gn(vec3(u*5.-uT*2.4,vQ.y*13.+s,s+5.))*.75; float cor=n+.40-.9*pot(1.-u,2.)-ss(.4,1.,k)*1.1-.5*pot(abs(vQ.y),2.)-.35*ss(.75,1.,u); if(cor<0.) discard; float l=.52+.36*n+.34*vN.y+.25*u; vec3 c=vS.z<.5?vapor(l):terra(l); c*=mix(vec3(1.),mix(vec3(.62,.66,.74),vec3(.30,.35,.5),(1.-uDia)),max(uDark*.5,(1.-uDia))); float a=ss(0.,.55,cor)*uForca*ss(.4,1.6,length(uCam-vW)); o=vec4(c*a,a); }
