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
vec3 cMi(int p){ return p==1?vec3(1.5,.42,.40):p==2?vec3(1.5,1.62,1.66):p==3?vec3(1.,1.,1.):p==5?vec3(1.5,.62,.42):vec3(1.38,1.60,1.76); }
vec3 cCo(int p){ return p==1?vec3(1.,.03,.07):p==2?vec3(.52,.74,1.):p==3?vec3(.80,.86,.95):p==4?vec3(.42,.66,1.):p==5?vec3(.86,.05,.03):vec3(.07,.40,1.); }
vec3 cFu(int p){ return p==1?vec3(.70,.0,.03):p==2?vec3(.30,.36,.95):p==3?vec3(.62,.68,.80):p==4?vec3(.14,.26,.85):p==5?vec3(.5,.01,.01):vec3(.03,.09,.86); }
vec4 luz(float e,float fio,int p){ float mi=exp(-pot(e/.42,2.)), co=exp(-pot(e/.92,2.)), hb=pot(max(1.-e/2.9,0.),2.8); if(p==3) return vec4(cCo(p)*(mi*.5+co*.25),mi*.42+co*.16); vec3 c=cMi(p)*mi*1.35+cCo(p)*co*(.55+1.0*fio)*(1.-.5*mi)+cMi(p)*fio*fio*co*.45+mix(cFu(p),cCo(p),.35)*hb*.55; return vec4(c,clamp(mi*.95+co*(.46+.28*fio)+hb*.20,0.,1.)); }
uniform vec3 uTe,uTc; vec3 terra(float l,vec3 w){ vec3 c=mix(uTe,uTc,ss(.12,.95,l)); c*=mix(vec3(1.),vec3(.30,.36,.54),(1.-uDia)); vec3 q=uBola-w; float d2=dot(q,q); return c+c*uCorL*min(uLuz,1.2)*.55/(1.+d2/(uAlc*uAlc)*3.); }
void base(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
uniform sampler2D uSkin; uniform float uK,uFo,uMi; in vec2 vUv; in vec3 vN,vW; out vec4 o; void main(){ vec4 t=texture(uSkin,vUv); if(t.a<.3) discard; vec3 n=normalize(vN), e=normalize(uCam-vW); float z=abs(dot(n,e)), f=pot(1.-z,1.6), l=dot(t.rgb,vec3(.3,.55,.15)); float c1=gn(vW*2.4-vec3(0.,uK*2.6,0.)), fi=pot(clamp(1.-abs(c1)*2.5,0.,1.),2.5); vec3 c=mix(vec3(.34,.52,1.02),vec3(.84,.98,1.18),clamp(l*1.35+.2*fi,0.,1.))*uMi+vec3(.42,.66,1.2)*f*1.1+vec3(.75,.95,1.2)*fi*.42; float a=clamp(uMi*(.62+.2*l)+f*.55+fi*.2,0.,.96)*uFo; a*=ss(-.62,-.2,c1+uFo*.6); if(a<.01) discard; c*=mix(1.,.62,(1.-uDia)); o=vec4(c*a,a); }
