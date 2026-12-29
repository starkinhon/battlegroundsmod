#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform float uSem,uK,uFa,uFreq,uPerto; in vec3 vQ,vW; out vec4 o; void main(){ float s=vQ.x,v=vQ.y,at=vQ.z,b=max(1.-s*s,0.);
 float l=s*1.28*uFreq; float n=gn(vec3(l*7.+uSem,at*.55-uK*2.2,uSem))*.6+gn(vec3(l*19.,at*.9-uK*3.6,uSem+3.))*.42+gn(vec3(l*47.,at*1.3-uK*5.,uSem+6.))*.22; float k=n+.52-v*.95-uFa*1.1; if(k<0.) discard;
 float tin=ss(.16,.2,k), be=1.-ss(.02,.075,k); vec3 c=mix(vec3(.93,.95,.99),vec3(.02,.018,.026),tin); float a=mix(.62,.94,tin)*ss(0.,.02,k); a=max(a,be*.8*ss(0.,.015,k)); a*=ss(1.,.72,v)*ss(0.,.05,b)*ss(1.2,5.,distance(vW,uCam)/uPerto); o=vec4(c*a,a); }
