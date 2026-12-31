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
uniform sampler2D uSkin; uniform vec3 uCe,uEixoC,uTom; uniform float uAl,uDi,uPe; in vec2 vUv; in vec3 vW,vN,vO; out vec4 o; void main(){ vec4 t=texture(uSkin,vUv); if(t.a<.3) discard; vec3 n=normalize(vN); vec3 vi=normalize(uCam-vW); float s=dot(vW-uCe,uEixoC); vec3 q=vW*1.7-uEixoC*uT*2.6; float n1=gn(q)*.5+.5, n2=gn(q*2.3+4.)*.5+.5; float pe=mix(1.,ss(-1.05,-.25,s+(n1-.5)*.7),uPe); float r=pe*1.3-uDi*1.7+(n2-.5)*.7; if(r<.12) discard; float be=ss(.32,.12,r);
 float lu=dot(t.rgb,vec3(.33)), f=abs(dot(n,vi)), rim=pot(1.-f,1.4); float fio=pot(clamp(1.-abs(gn(vec3(vW.xz*3.2,vW.y*1.3-uT*2.4)))*2.8,0.,1.),4.); vec3 c=mix(vec3(.40,.20,1.00),mix(vec3(1.25,1.02,1.62),t.rgb*1.5,.34),ss(.08,.80,lu)); c=mix(vec3(.26,.12,.72),mix(vec3(.86,.62,1.30),t.rgb*1.25,.45),ss(.05,.85,lu)); c*=.62+.34*n.y+.20*n1; c+=men(.42)*rim*.62+men(.75)*fio*.22+men(.85)*be*.8; c*=uTom*mix(1.,.55,(1.-uDia)); float a=clamp(.66+.28*rim+.15*fio+.15*lu,0.,.94)*ss(.10,.22,r)*uAl; if(a<.01) discard; o=vec4(c*a,a*.90); }
