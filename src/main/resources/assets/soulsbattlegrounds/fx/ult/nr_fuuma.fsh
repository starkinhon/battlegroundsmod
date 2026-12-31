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
uniform int uPal; vec3 cMi(){ return uPal==1?vec3(1.42,1.52,1.52):uPal==2?vec3(1.55,1.38,.85):uPal==3?vec3(.98,.92,.82):vec3(1.36,1.52,1.62); } vec3 cCo(){ return uPal==1?vec3(.55,.90,1.02):uPal==2?vec3(1.0,.56,.10):uPal==3?vec3(.80,.70,.57):vec3(.22,.68,1.04); } vec3 cFu(){ return uPal==1?vec3(.16,.50,.82):uPal==2?vec3(.62,.24,.02):uPal==3?vec3(.50,.41,.32):vec3(.03,.30,.92); }
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
float cr(float n,float k,float e){ return pot(clamp(1.-abs(n)*k,0.,1.),e); }
float noi(){ return uPal==3?mix(1.,.42,(1.-uDia)):1.; }
uniform vec3 uLm; in vec3 vC,vN,vW; vec3 luz(vec3 p,vec3 n){ vec3 l=uBola-p; return uCorL*uLuz*(.3+.7*max(dot(n,normalize(l)),0.))/(1.+dot(l,l)/(uAlc*uAlc)*2.6); } out vec4 o; void main(){ vec3 n=normalize(vN), vi=normalize(uCam-vW); if(dot(n,vi)<0.) n=-n; float s=pot(max(dot(reflect(-vi,n),normalize(vec3(-.5,.75,-.4))),0.),18.); o=vec4(vC*uLm*(.70+.34*n.y)+luz(vW,n)*(vC*.8+.05)+s*.8*uLm,1.); }
