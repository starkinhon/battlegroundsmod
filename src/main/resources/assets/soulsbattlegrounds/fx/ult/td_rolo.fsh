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

uniform float uPal;
// energia do Todo: azul fundo na beirada, ciano, e branco que passa de 1 no miolo (é o que brilha). uPal 1 = Black Flash: preto por dentro, vermelho na beirada
vec3 azulao(float h){ vec3 k=mix(vec3(.02,.20,.52),vec3(.05,.62,.98),ss(.06,.34,h)); k=mix(k,vec3(.62,1.45,1.75),ss(.34,.62,h)); return mix(k,vec3(2.5,2.7,2.8),ss(.62,.98,h)); }
vec3 negro(float h){ vec3 k=mix(vec3(.42,0.,.02),vec3(1.55,.05,.10),ss(.04,.24,h)); k=mix(k,vec3(2.2,.75,.80),ss(.26,.36,h)); return mix(k,vec3(.02,0.,.008),ss(.38,.50,h)); }
vec3 en(float h){ return uPal>.5?negro(h):azulao(h); }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
uniform vec3 uCl,uEs; in vec3 vN,vW,vD; flat in vec2 vI; out vec4 o; void main(){ float k=vI.x; vec3 z=vec3(vD.xy,0.)+vec3(cos(vD.z),sin(vD.z),cos(vD.z)*.7)*.95+vI.y; float n=gn(z*1.5)*.7+gn(z*3.6)*.42+gn(z*7.7)*.2; float vivo=n+.95-1.75*pot(k,.85); if(vivo<0.) discard; vec3 N=normalize(vN); float l=dot(N,normalize(vec3(-.62,.62,-.40)))*.5+.42+n*.30; l=mix(ss(.40,.50,l)*.42+ss(.62,.72,l)*.36+ss(.84,.92,l)*.22,l,.25); vec3 c=mix(uEs,uCl,l)*mix(vec3(1.),vec3(.32,.38,.56),(1.-uDia)); c=mix(c,uCl*mix(1.05,.45,(1.-uDia)),ss(.10,.0,vivo)*.8); float a=ss(0.,.05,vivo)*.94*ss(1.2,4.2,length(uCam-vW))*ss(1.,.72,k); c=mix(c,vec3(dot(c,vec3(.3,.55,.15))),uCinza*.9); o=vec4(c*a,a); }
