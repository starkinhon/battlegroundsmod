#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Clods of dust (from forja/itadori-remake by mod/extrair-itadori.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 cMi(int p){ return p==1?vec3(1.5,.42,.40):p==2?vec3(1.5,1.62,1.66):p==3?vec3(1.,1.,1.):p==5?vec3(1.5,.62,.42):vec3(1.38,1.60,1.76); }
vec3 cCo(int p){ return p==1?vec3(1.,.03,.07):p==2?vec3(.52,.74,1.):p==3?vec3(.80,.86,.95):p==4?vec3(.42,.66,1.):p==5?vec3(.86,.05,.03):vec3(.07,.40,1.); }
vec3 cFu(int p){ return p==1?vec3(.70,.0,.03):p==2?vec3(.30,.36,.95):p==3?vec3(.62,.68,.80):p==4?vec3(.14,.26,.85):p==5?vec3(.5,.01,.01):vec3(.03,.09,.86); }
vec4 luz(float e,float fio,int p){ float mi=exp(-pot(e/.42,2.)), co=exp(-pot(e/.92,2.)), hb=pot(max(1.-e/2.9,0.),2.8); if(p==3) return vec4(cCo(p)*(mi*.5+co*.25),mi*.42+co*.16); vec3 c=cMi(p)*mi*1.35+cCo(p)*co*(.55+1.0*fio)*(1.-.5*mi)+cMi(p)*fio*fio*co*.45+mix(cFu(p),cCo(p),.35)*hb*.55; return vec4(c,clamp(mi*.95+co*(.46+.28*fio)+hb*.20,0.,1.)); }
uniform vec3 uTe,uTc; vec3 terra(float l,vec3 w){ vec3 c=mix(uTe,uTc,ss(.12,.95,l)); c*=mix(vec3(1.),vec3(.30,.36,.54),(1.-uDia)); vec3 q=uBola-w; float d2=dot(q,q); return c+c*uCorL*min(uLuz,1.2)*.55/(1.+d2/(uAlc*uAlc)*3.); }
void base(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
in vec4 aA,aB; in vec3 aC; uniform float uK,uSobe; out vec3 vN,vW,vO; flat out vec2 vI; void main(){ float q=uK-aA.w, k=q/aB.w, s=aC.y*23.; vI=vec2(k,s); vN=vW=vO=vec3(0.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 n=normalize(position); vO=n; vec3 m=n*1.4+s-vec3(0.,k*1.1,0.); float g=gn(m)*.55+gn(n*3.+s*1.7+k)*.24; vec3 gr=vec3(gn(m+vec3(.2,0.,0.)),gn(m+vec3(0.,.2,0.)),gn(m+vec3(0.,0.,.2)))-gn(m); vN=normalize(n-gr*1.9); float R=aC.x*(.25+.75*(1.-exp(-k*6.)))*(1.+.7*k)*ss(1.,.42,k); vec3 p=aA.xyz+aB.xyz*(1.-exp(-q*2.6))/2.6+vec3(0.,uSobe*q*(.6+.4*sin(s)),0.)+n*(1.+g)*R*vec3(1.2+.3*sin(s),.9,1.2+.3*cos(s*1.3)); p.y=max(p.y,aC.z+.03); vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
