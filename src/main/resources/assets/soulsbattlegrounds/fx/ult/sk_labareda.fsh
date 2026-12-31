#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme,uPele;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 fogo(float h){ vec3 c=mix(vec3(.30,.025,.005),vec3(.92,.17,.01),ss(.02,.28,h)); c=mix(c,vec3(1.05,.40,.02),ss(.24,.48,h)); c=mix(c,vec3(1.10,.74,.10),ss(.46,.74,h)); c=mix(c,vec3(1.16,1.0,.46),ss(.72,.98,h)); return mix(c,vec3(1.5,1.42,1.10),ss(.98,1.28,h)); }
in vec3 vD,vN,vW; flat in vec4 vS; in float vA; uniform float uK; out vec4 o; void main(){ if(!gl_FrontFacing) discard; float k=vS.x, nv=abs(dot(normalize(vN),normalize(vW-uCam))); vec3 g=vec3(vD.x,vD.y*.6-uK*1.5,vD.z); float n=gn(g*2.1+vS.y)*.8+gn(g*5.+vS.y*2.)*.45; float h=vS.z*(.94-.92*pot(k,.62))+.44*n+.34*(nv-.55)-.36*ss(-.2,1.,vA); float al=ss(-.02,.34,nv*.9+n*.55-.20-ss(.35,1.,k)*.75-.12*max(vA,0.)); if(al<.01) discard; vec3 c=fogo(h); o=vec4(c*al,al*mix(.80,.96,ss(.6,0.,h))); }
