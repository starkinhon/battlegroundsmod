#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The light that runs in threads inside the river (from forja/byakuya-remake by mod/extrair-byakuya.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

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
uniform vec4 uP[40]; uniform vec3 uF[40]; uniform vec4 uC,uG; void cam(float s, out vec3 p, out vec3 t, out vec3 x, out vec3 y, out float r){ float f=clamp(s/uC.x,0.,.9999)*39.0; int i=int(f); float k=f-float(i); vec4 a=uP[i],b=uP[i+1]; p=mix(a.xyz,b.xyz,k); r=mix(a.w,b.w,k); vec3 t0=i>0?b.xyz-uP[i-1].xyz:b.xyz-a.xyz, t1=i<38?uP[i+2].xyz-a.xyz:b.xyz-a.xyz; t=normalize(mix(normalize(t0+1e-5),normalize(t1+1e-5),k)); x=mix(uF[i],uF[i+1],k); x=normalize(x-t*dot(x,t)); y=cross(t,x); }
uniform float uVr; out vec3 vN,vW; out vec4 vQ; void main(){ float s=mix(uC.y,uC.z,position.x), a=position.y; vec3 p,t,x,y; float r; cam(s,p,t,x,y,r); vec3 e=x*cos(a)+y*sin(a); float w=r*uVr*(.62+.75*gn(vec3(s*.45-uG.x*.12,cos(a)*.8,sin(a)*.8)))*sqrt(ss(0.,.7,s-uC.y)*ss(0.,.9,uC.z-s)); vN=e; vW=p+e*w; vQ=vec4(s,cos(a+s*uG.z*.8),sin(a+s*uG.z*.8),w); gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
