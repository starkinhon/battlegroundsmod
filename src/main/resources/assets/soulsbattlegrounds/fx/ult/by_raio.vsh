#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Byakurai: a straight thin lance with lightning wound round it (from forja/byakuya-remake by mod/extrair-byakuya.js: change the page, not this file).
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
in vec4 iA,iB; uniform vec3 uA,uB; uniform vec4 uR4; uniform float uK; out vec3 vN,vW,vE; out vec2 vU; flat out vec2 vI; float ser(float x, float s){ float i=floor(x), f=x-i; return mix(h1(vec3(i,s,1.)),h1(vec3(i+1.,s,1.)),f)-.5; } vec3 onde(float u, vec3 d, float L, vec3 X, vec3 Z, float q){ float g=mix(iB.x,iB.y,u), s=g*L, am=iA.y*sin(3.14159*pot(u,.8)); float a=s*iA.z+iA.w*20.+q; vec3 p=uA+d*s+(X*(ser(s*2.6,q+iA.w*9.)+.5*ser(s*7.,q+3.+iA.w*9.))+Z*(ser(s*2.6,q+7.+iA.w*9.)+.5*ser(s*7.,q+11.+iA.w*9.)))*am*1.6+(X*cos(a)+Z*sin(a))*am*.7; float b=iA.w*39.; p+=(X*cos(b)+Z*sin(b))*iB.z*u*u*L*.1; return p; }
void main(){ vec3 d=uB-uA; float L=length(d); d/=L; vec3 X,Z; eixos(d,X,Z); float u=position.x,a=position.y,q=floor(uK*22.)*step(.001,iA.y); vec3 p=onde(u,d,L,X,Z,q), p2=onde(min(u+.012,1.),d,L,X,Z,q), p0=onde(max(u-.012,0.),d,L,X,Z,q); vec3 e=normalize(p2-p0+1e-5),x,z; eixos(e,x,z); float r=iA.x*uR4.w*(iB.w>.5?pot(1.-u,.7):sqrt(ss(0.,.05,u))*ss(1.,.96,u)); vN=x*cos(a)+z*sin(a); vE=e; vU=vec2(mix(iB.x,iB.y,u),u); vI=vec2(iA.w,iA.y); vW=p+vN*r; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
