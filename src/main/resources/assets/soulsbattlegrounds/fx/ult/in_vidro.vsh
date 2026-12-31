#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// A mind of glass: it closes, cracks and bursts (from forja/ino-remake by mod/extrair-ino.js: change the page, not this file).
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
in vec3 aM,aH,aP; uniform vec3 uC; uniform float uTam,uFe,uQ,uVe,uSe; out vec3 vN,vW,vB; flat out vec3 vH; flat out float vL; void main(){ vec3 hh=fract(aH+uSe*vec3(.37,.61,.83)); float en=ss(hh.x*.7,hh.x*.7+.3,uFe); vH=hh; vB=aP; vec3 m=normalize(aM), p=position-aM; float q=max(uQ,0.); float vi=.55+.75*hh.y, k=uQ<0.?0.:q/vi; vL=k; vN=vW=vec3(0.); if(en<=0.||k>=1.||uTam<.01){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 e=normalize(hh-.5+.001); float g=q*(4.+9.*hh.z)+(1.-en)*3.; p=girar(p,e,g); vec3 n=girar(m,e,g); float ab=.90-.10*uFe*ss(.6,1.,uFe); p*=ab*en*(1.-k*k*.7)*(uQ<0.?1.:1.2); vec3 c=aM*(1.+(1.-en)*1.1); c+=m*uVe*(.35+1.1*hh.x*hh.x)*(1.-exp(-q*4.))/4./uTam; vec3 w=uC+(c+p)*uTam; w.y-=2.6*q*q*(.4+hh.z); vN=n; vW=w; gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }
