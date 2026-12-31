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
uniform float uAb,uAl,uK; in vec2 vQ; out vec4 o; void main(){ vec2 p=vQ; p.x*=1.32; float an=atan(p.y,p.x), n=gn(vec3(p*2.2,uK*.7)), n2=gn(vec3(p*7.,uK*1.3+3.)); float d=abs(p.x)+abs(p.y);
 float fecha=ss(uAb*1.25,uAb*1.25-.18,fract(an/6.28318+.62)); float w=.030+.034*pot(.5+.5*sin(an*2.+uK*2.6+.9),2.)+.014*n; float l=ss(w,w*.35,abs(d-.92+.02*n2))*fecha; float w2=.013+.016*pot(.5+.5*sin(an-uK*4.),3.); float d2=d+.05*sin(an*4.+uK*3.); float l2=ss(w2,w2*.3,abs(d2-.66))*ss(uAb*1.1,uAb*1.1-.2,fract(-an/6.28318+.2));
 float ha=exp(-abs(d-.92)*7.)*.42*fecha+exp(-abs(d-.66)*9.)*.2; float dentro=ss(.92,.55,d); float iris=pot(clamp(1.-abs(gn(vec3(an*2.2,uK*1.7,d*1.5)))*2.4,0.,1.),2.)*ss(.05,.5,d)*dentro*.34*uAb; float h=max(l*1.05,l2*.8); float a=clamp(l+l2*.8+ha+iris+dentro*.07*uAb,0.,1.)*uAl; if(a<.004) discard; vec3 c=men(clamp(h+ha*.45+iris*.8,0.,1.1)); o=vec4(c*a,a*mix(.42,.9,max(l,l2))); }
