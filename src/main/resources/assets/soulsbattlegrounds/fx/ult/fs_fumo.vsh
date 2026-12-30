#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Smoke in three tones, lit from inside while the burst is young (from forja/freeza-sub-remake by mod/extrair-freeza-sub.js: change the page, not this file).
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
uniform int uPal; vec3 rampa(vec3 a,vec3 b,vec3 c,vec3 d,float h){ vec3 k=mix(a,b,ss(.02,.30,h)); k=mix(k,c,ss(.30,.58,h)); return mix(k,d,ss(.62,.96,h)); }
vec3 ki(float h){ if(uPal==1) return rampa(vec3(.10,.02,.24),vec3(.34,.09,.80),vec3(.72,.42,1.06),vec3(1.12,1.02,1.2),h); if(uPal==2) return rampa(vec3(.30,.045,.0),vec3(.70,.17,.0),vec3(.96,.50,.0),vec3(1.0,.86,.20),h); return rampa(vec3(.20,.015,.26),vec3(.72,.05,.60),vec3(1.04,.32,.82),vec3(1.24,1.10,1.18),h); }
vec3 h3(vec3 p){ return vec3(h1(p),h1(p+17.3),h1(p+41.7)); }
// grãos: distância até a beirada da célula (0 = na beirada) e o número da célula
vec2 grao3(vec3 p){ vec3 b=floor(p-.5), f=p-b; float a=9., c=9., id=0.; for(int k=0;k<8;k++){ vec3 g=vec3(float(k&1),float((k>>1)&1),float((k>>2)&1)); vec3 o=.5+(h3(b+g)-.5)*.78; float d=length(g+o-f); if(d<a){ c=a; a=d; id=h1(b+g+3.3); } else if(d<c) c=d; } return vec2(c-a,id); }
void eixos(vec3 d, out vec3 x, out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
const vec4 FORA=vec4(2.,2.,2.,1.);
in vec4 aA,aB,aC; uniform float uK,uSobe,uFreio; out vec3 vN,vW,vO; flat out vec3 vI; void main(){ float q=uK-aA.w, k=q/aB.w, s=aC.y*17.; vI=vec3(k,s,q); vO=vN=vW=vec3(0.); if(k<=0.||k>=1.){ gl_Position=FORA; return; } vec3 n=normalize(position); vO=n; vec3 z=n*1.25+s+vec3(0.,-k*.8,0.); float g=gn(z)*.7+gn(n*2.7+s*1.7+k)*.28, e=.17; vec3 gr=vec3(gn(z+vec3(e,0.,0.)),gn(z+vec3(0.,e,0.)),gn(z+vec3(0.,0.,e)))-gn(z); vN=normalize(n-gr*2.7); float R=aC.x*(.35+.65*(1.-exp(-k*6.)))*(1.+aC.z*k)*ss(1.,.6,k); vec3 p=aA.xyz+aB.xyz*(1.-exp(-q*uFreio))/uFreio+vec3(0.,uSobe*q*(.6+.4*sin(s)),0.)+n*(1.+g)*R*vec3(1.+.3*sin(s),1.-.16*sin(s*2.),1.+.28*cos(s*1.3)); p.y=max(p.y,aC.w+.03*sin(s)); vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
