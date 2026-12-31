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
uniform float uFr,uK,uAl; in vec3 vQ,vW; flat in float vS; out vec4 o; void main(){ float u=vQ.x, w=vQ.y, k=vQ.z; float n=gn(vec3(w*3.2+vS,k*9.-uK*2.,vS)), m=gn(vec3(w*8.,k*14.-uK*5.,vS+4.)); float fio=pot(clamp(1.-abs(n+.25*m)*2.4,0.,1.),2.6); float be=ss(.90,.985,w), bh=exp(-(1.-w)*7.); float fr=exp(-(1.-u)*1.1); float a=(be*.95+bh*.42+fio*.50*pot(w,.8)+.15)*(.18+.82*fr)*ss(0.,.05,u)*uAl; a*=ss(.0,.25,w)*ss(-.1,.2,uAl*1.3-.3+n*.6+w*.25)*ss(.3,1.6,length(uCam-vW)); if(a<.004) discard; vec3 c=men(clamp(be*.62+bh*.25+fio*.40+.30*fr,0.,1.05)); c=mix(c,c*vec3(1.18,.70,.92),step(1.,vS)*.8); o=vec4(c*a,a*mix(.38,.85,be)); }
