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

// luz da mente: roxo fundo, lilás, branco estourado (passa de 1 de propósito, é o que brilha)
vec3 men(float h){ vec3 k=mix(vec3(.34,.12,1.02),vec3(.86,.44,1.52),ss(.05,.40,h)); k=mix(k,vec3(1.45,1.08,1.86),ss(.40,.70,h)); return mix(k,vec3(2.35,2.20,2.65),ss(.70,1.05,h))*mix(1.,.86,(1.-uDia)); }
mat2 gi2(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
vec3 girar(vec3 p, vec3 e, float a){ float c=cos(a), s=sin(a); return p*c+cross(e,p)*s+e*dot(e,p)*(1.-c); }
uniform float uFe,uQ; in vec3 vN,vW,vB; flat in vec3 vH; flat in float vL; out vec4 o; void main(){ vec3 n=normalize(vN), vi=normalize(uCam-vW); if(dot(n,vi)<0.) n=-n; float f=dot(n,vi), be=min(vB.x,min(vB.y,vB.z)), li=ss(.075,.02,be); vec3 r=reflect(-vi,n); float g1=pot(max(dot(r,normalize(vec3(-.5,.7,.3))),0.),26.), g2=pot(max(dot(r,normalize(vec3(.7,.2,-.5))),0.),14.); float ap=1.-vL*vL; float a=(.10+.42*pot(1.-f,2.)+li*.62+g1*.9+g2*.35+.10*vH.x)*ap; vec3 c=men(.16+.30*vH.y+.40*li+.7*g1+.3*g2+(uQ<0.?.25*uFe:.35*exp(-vL*7.))); c=mix(c,c*vec3(1.25,.72,.98),step(.68,vH.z)*.8); a=clamp(a+(uQ<0.?0.:.25*exp(-vL*9.)),0.,.96); o=vec4(c*a,a*.72); }
