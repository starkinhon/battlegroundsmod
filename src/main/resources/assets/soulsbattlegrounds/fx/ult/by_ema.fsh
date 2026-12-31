#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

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
uniform vec4 uCe,uE; uniform float uK; in vec3 vN,vW; out vec4 o; void main(){ vec3 n=normalize(vN), V=normalize(uCam-vW); float f=abs(dot(n,V)), k=0., m=0.; for(int i=0;i<3;i++){ float q=float(i); vec3 ax=normalize(vec3(sin(q*2.1+.5),cos(q*3.7)+.2,sin(q*5.3+1.))), x,z; eixos(ax,x,z); float a=uK*(1.1+.5*q)*(i==1?-1.:1.)*(1.+uE.y); vec3 p=vec3(dot(n,x)*cos(a)+dot(n,z)*sin(a),dot(n,ax),-dot(n,x)*sin(a)+dot(n,z)*cos(a)); float g=gn(vec3(p.x*1.1,p.y*6.5,p.z*1.1)+q*4.)*.8+gn(vec3(p.x*2.3,p.y*15.,p.z*2.3)+q*7.)*.5; k+=pot(max(1.-abs(g)*2.5,0.),4.); m+=ss(0.,.8,g); } float ap=uE.w*(.40+.55*uE.y)+uE.z*.35; float bo=.45+.8*pot(1.-f,1.5); float l=(k*.42+m*.10*uE.y)*bo*ap; if(l<.004) discard; o=vec4(sak(.34+.30*k+.3*uE.z)*l,min(l*.45,.8)); }
