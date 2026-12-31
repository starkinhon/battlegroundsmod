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

// rosa dele: sombra de vinho, cerejeira, claro, branco que acende
vec3 sak(float h){ vec3 k=mix(vec3(.30,.03,.13),vec3(.96,.30,.55),ss(0.,.36,h)); k=mix(k,vec3(1.16,.70,.88),ss(.32,.66,h)); return mix(k,vec3(1.75,1.58,1.68),ss(.66,1.05,h)); }
// o kido: azul fundo, azul gelo, branco
vec3 kid(float h){ vec3 k=mix(vec3(.03,.09,.36),vec3(.30,.56,1.15),ss(0.,.4,h)); return mix(k,vec3(1.70,1.80,1.95),ss(.4,1.,h)); }
const vec3 SOL=vec3(-.654,.654,-.369);
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
float quad(float x){ return x*x; }
uniform vec4 uT4; uniform float uK; in vec3 vN,vW; in vec4 vQ; flat in vec2 vI; out vec4 o; void main(){ float u=vQ.x; float n1=gn(vec3(u*9.,vI.x*50.,vQ.y*3.))*.7+gn(vec3(u*24.,vI.x*50.,vQ.y*6.))*.35; float ab=vQ.w*1.45-.3; if(u<1.-ab*1.3-.05) discard; if(uT4.z>.001&&n1+1.-uT4.z*1.9<0.) discard; vec3 n=normalize(vN), V=normalize(uCam-vW); if(dot(n,V)<0.) n=-n; float f=dot(n,V); vec3 r=reflect(-V,n); vec3 c; if(vQ.z<.5){ float fio=ss(.30,.0,vQ.y), co=.38+.30*fio+.22*pot(1.-f,2.)+.10*n1; c=sak(co)*(.80+.25*f)+vec3(1.5,1.35,1.45)*(fio*.45+pot(max(dot(r,SOL),0.),14.)*.7); c+=sak(.7)*ss(.10,0.,u-(1.-ab*1.3))*.8; } else if(vQ.z<1.5) c=sak(.62)*(.7+.4*f); else { float lo=ss(.32,.12,abs(fract(vQ.x*26.+(fract(vQ.y)*2.-1.)*.5)-.5)); c=mix(vec3(.26,.05,.15),vec3(1.05,.62,.80),lo*.75)*(.65+.45*f); } c*=mix(1.,.86,(1.-uDia)); c+=sak(.7)*vI.y*.25+sak(.9)*ss(.0,.6,uT4.z)*.6; o=vec4(c,1.); }
