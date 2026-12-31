#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Senkei's whole swords of light (from forja/byakuya-remake by mod/extrair-byakuya.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position,normal;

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
in vec2 aQ; in vec4 iA,iB; uniform vec4 uCe,uT4; uniform float uK; out vec3 vN,vW; out vec4 vQ; flat out vec2 vI; void main(){ float a=iA.x+uT4.x*(iB.z>.5?1.:-.7), ap=ss(0.,.16,uK-iB.x), q=clamp((uK-iB.y)/uT4.y,0.,1.), fi=uT4.z; vec3 e=vec3(cos(a),0.,sin(a)); vec3 c0=uCe.xyz+e*iA.z+vec3(0.,iA.y-uCe.w+.10*sin(uK*2.+iB.z*20.),0.); vec3 mi=uCe.xyz+vec3(0.,(iA.y-uCe.w)*.22,0.); vec3 d1=normalize(mi-c0), d0=normalize(vec3(-e.x*.10,-1.,-e.z*.10)); float vi=ss(0.,.55,(uK-iB.y+.22)/.22); vec3 d=normalize(mix(d0,d1,vi)+1e-4); float re=.45*sin(3.14159*clamp((uK-iB.y+.16)/.16,0.,1.))*(1.-step(iB.y,uK)); vec3 pon=mix(c0+d*iA.w*.5-d1*re,mi+d1*(iB.w),q*q); vec3 x=normalize(cross(d,abs(d.y)>.97?vec3(-e.z,0.,e.x):vec3(0.,1.,0.))), z=cross(x,d); float an=iB.z*20.; vec3 X=x*cos(an)+z*sin(an), Z=cross(X,d); float L=iA.w; vec3 p=pon-d*(1.-position.y)*L+(X*position.x+Z*position.z)*L*1.5; vN=X*normal.x+d*normal.y+Z*normal.z; vW=p; vQ=vec4(position.y,aQ.x,aQ.y,ap); vI=vec2(iB.z,q); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); if(ap<=0.||fi>=1.) gl_Position=vec4(2.,2.,2.,1.); }
