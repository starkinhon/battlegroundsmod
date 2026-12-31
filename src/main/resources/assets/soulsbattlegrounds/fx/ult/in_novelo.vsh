#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// A tangled thought rolling over a head (from forja/ino-remake by mod/extrair-ino.js: change the page, not this file).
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

// luz da mente: roxo fundo, lilás, branco estourado (passa de 1 de propósito, é o que brilha)
vec3 men(float h){ vec3 k=mix(vec3(.34,.12,1.02),vec3(.86,.44,1.52),ss(.05,.40,h)); k=mix(k,vec3(1.45,1.08,1.86),ss(.40,.70,h)); return mix(k,vec3(2.35,2.20,2.65),ss(.70,1.05,h))*mix(1.,.86,(1.-uDia)); }
mat2 gi2(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
vec3 girar(vec3 p, vec3 e, float a){ float c=cos(a), s=sin(a); return p*c+cross(e,p)*s+e*dot(e,p)*(1.-c); }
uniform vec3 uC; uniform float uTam,uK,uSe,uCas,uAp; out vec3 vN,vW; out float vU; vec3 no(float s){ float a=s*6.28318; vec3 p=vec3(.8*sin(a*3.+uSe)+.62*sin(a*8.+1.3)+.45*sin(a*13.+uSe),.8*cos(a*5.+.7)+.55*sin(a*11.+uSe)+.35*sin(a*2.),.8*cos(a*4.+1.9)+.62*cos(a*7.+uSe*2.)+.45*cos(a*12.)); p+=.35*vec3(gn(vec3(s*23.,uSe,1.)),gn(vec3(s*19.,uSe,5.)),gn(vec3(s*21.,uSe,9.))); p*=.30*(1.+.18*gn(vec3(p.xy*.8,uK*1.4+uSe))); p.y*=.72; float g=uK*1.9+uSe; p.xz=gi2(g)*p.xz; p.xy=gi2(sin(uK*1.3+uSe)*.5)*p.xy; return p; } void main(){ float s=position.x*uAp, f=position.y; vec3 c=no(s), d=normalize(no(s+.002)-no(s-.002)), a,b; eixos(d,a,b); float w=.017*(1.+.9*gn(vec3(s*24.,uSe,uK*1.5)))*mix(1.,5.,uCas); w*=ss(0.,.02,position.x)*ss(1.,.98,position.x); vec3 n=a*cos(f)+b*sin(f); vN=n; vec3 p=uC+(c+n*w)*uTam; vW=p; vU=s; gl_Position=uTam<.01?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
