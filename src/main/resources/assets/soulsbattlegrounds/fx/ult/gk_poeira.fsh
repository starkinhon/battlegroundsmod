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
uniform vec3 uCl,uEs; uniform float uAl,uAce; in vec3 vN,vW,vO; flat in vec2 vI; out vec4 o; void main(){ if(!gl_FrontFacing) discard; float k=vI.x, s=vI.y; vec3 n=normalize(vN), vi=normalize(uCam-vW); float nz=gn(vO*2.1+s*2.+vec3(0.,-k,0.))*.8+gn(vO*4.8+s)*.4; float a=ss(-.10,.30,nz+.78-1.75*pot(k,1.5))*ss(.02,.50,abs(dot(normalize(vO),vi))+.10*nz); if(a<.02) discard; float l=ss(-.5,.7,dot(n,normalize(vec3(-.4,.85,-.3)))+nz*.24); l=mix(l,ss(.25,.72,l),.45); vec3 c=mix(uEs,uCl,l)*mix(vec3(1.),vec3(.34,.40,.58),(1.-uDia)); vec3 lb=uBola-vW; c+=uCorL*uLuz*uAce*max(dot(n,normalize(lb)),0.)/(1.+dot(lb,lb)/(uAlc*uAlc)*4.)*.7; a*=uAl*ss(0.,.08,k)*ss(1.,.7,k)*ss(.3,1.4,length(uCam-vW)); o=vec4(c*a,a); }
