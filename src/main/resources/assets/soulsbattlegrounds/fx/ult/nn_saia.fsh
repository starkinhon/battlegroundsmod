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
const vec3 TINTA=vec3(.035,.032,.040), PAPEL=vec3(.96,.945,.90);
// luz da técnica: miolo branco, corpo dourado, beirada âmbar. l = 0 (beirada) a 1 (miolo)
vec3 ouro(float l){ return mix(mix(vec3(.86,.44,.08),vec3(1.22,.86,.30),ss(.0,.45,l)),vec3(1.62,1.52,1.22),ss(.5,1.,l)); }
uniform vec3 uCp; in vec4 vQ; in vec3 vW,vN; out vec4 o; void main(){ float u=vQ.x,v=vQ.y,k=vQ.z; float n=gn(vec3(u*.55,v*3.2-k*1.4,1.))*.8+gn(vec3(u*1.4,v*7.,k*2.+4.))*.5+gn(vec3(u*3.2,v*15.,8.))*.25; float x=.22+n*1.25-1.2*k*k-.55*ss(.5,1.,v)-.4*ss(.10,0.,v)+.4*gn(vec3(u*.28,k,20.)); if(x<0.) discard; float l=clamp(.45+.35*vN.y+.35*n,0.,1.); vec3 c=mix(vec3(.40,.385,.38),vec3(.93,.90,.84),l); c*=mix(vec3(1.),vec3(.28,.32,.48),(1.-uDia)); c+=uCp*exp(-k*7.)*(1.-v)*.55; float a=ss(0.,.6,x)*.50*ss(.10,.60,abs(dot(normalize(vN),normalize(uCam-vW))))*ss(1.,.65,k)*ss(.6,2.4,length(uCam-vW)); o=vec4(c*a,a); }
