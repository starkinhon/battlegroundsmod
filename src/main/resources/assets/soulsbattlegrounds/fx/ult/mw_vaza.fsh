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

// azul dela: fundo, água, claro, branco que acende
vec3 ag(float h){ vec3 k=mix(vec3(.02,.12,.42),vec3(.12,.50,1.02),ss(0.,.36,h)); k=mix(k,vec3(.50,.98,1.30),ss(.32,.68,h)); return mix(k,vec3(1.55,1.80,1.95),ss(.70,1.05,h)); }
float meio(vec3 n, vec3 w, vec3 e){ vec3 rd=normalize(w-uCam), q=rd-e*dot(rd,e), m=normalize(n-e*dot(n,e)+1e-5); return abs(dot(m,q/max(length(q),1e-4))); }
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
uniform vec4 uW,uX; uniform float uK; in vec2 vQ; in vec3 vW; out vec4 o; void main(){ float x=vQ.x*1.12, y=vQ.y; float al=uX.y; if(al<.01) discard; float n=gn(vec3(x*3.4+uW.w,y*.45-uK*.7,3.))*.75+gn(vec3(x*9.+uW.w,y*.8-uK*1.3,8.))*.5+gn(vec3(x*21.,y*.9,uW.w))*.25; float bo=pot(max(1.-x*x,0.),1.4), q=max(1.-y,0.); float f=bo*ss(-.35,.75,n+.25-y*.75)*q*q*al*min(y*9.,1.); f+=bo*bo*exp(-y*9.)*al*.8; o=vec4(ag(.30+.75*q*q*ss(-.2,.8,n)+.2*uW.z)*f*1.15,f*.10); }
