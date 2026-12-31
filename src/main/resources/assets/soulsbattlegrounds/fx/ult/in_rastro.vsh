#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The veil of light round the spirit and torn behind it (from forja/ino-remake by mod/extrair-ino.js: change the page, not this file).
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
uniform vec3 uP[16]; vec3 cur(float s){ float k=clamp(s,0.,1.)*15., i=min(floor(k),14.), u=k-i; int j=int(i); vec3 a=uP[max(j-1,0)], b=uP[j], c=uP[j+1], d=uP[min(j+2,15)]; return .5*(2.*b+(c-a)*u+(2.*a-5.*b+4.*c-d)*u*u+(3.*b-a-3.*c+d)*u*u*u); }
uniform float uGro,uCas,uK; out vec3 vN,vW; out vec2 vQ; out float vX; void main(){ vX=1.-.92*pot(abs(dot(normalize(uP[1]-uP[7]+1e-4),normalize(uCam-uP[4]))),5.); float u=pot(position.x,1.25), f=position.y; vec3 c=cur(u), d=cur(min(u+.012,1.))-cur(max(u-.012,0.)); d=length(d)<1e-4?vec3(0.,0.,1.):normalize(d); vec3 a,b; eixos(d,a,b); float w=u<.16?sqrt(max(1.-pot(1.-u/.16,2.),0.)):pot(max(1.-(u-.16)/.84,0.),1.15); w*=1.+.30*gn(vec3(u*7.-uK*2.6,cos(f)*.8,sin(f)*.8))*ss(.08,.4,u); w*=mix(1.,1.55,uCas); vec3 n=a*cos(f)+b*sin(f); vN=n; vec3 p=c+n*uGro*w; p+=b*.10*gn(vec3(u*5.-uK*2.,1.,3.))*ss(.2,.7,u); vW=p; vQ=vec2(u,f); gl_Position=uGro<.01?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
