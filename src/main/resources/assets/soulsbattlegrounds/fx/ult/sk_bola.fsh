#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme,uPele;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 fogo(float h){ vec3 c=mix(vec3(.30,.025,.005),vec3(.92,.17,.01),ss(.02,.28,h)); c=mix(c,vec3(1.05,.40,.02),ss(.24,.48,h)); c=mix(c,vec3(1.10,.74,.10),ss(.46,.74,h)); c=mix(c,vec3(1.16,1.0,.46),ss(.72,.98,h)); return mix(c,vec3(1.5,1.42,1.10),ss(.98,1.28,h)); }
uniform vec4 uF; uniform vec3 uDi; uniform float uCapa; in vec3 vN,vW,vQ; in float vZ; out vec4 o; void main(){ vec3 rd=normalize(vW-uCam); float nv=abs(dot(normalize(vN),rd)), z=vQ.z, tr=ss(.5,-uF.y*.95,vZ), n=gn(vec3(vQ.xy*1.9,z*1.05+2.))*.75+gn(vec3(vQ.xy*4.6,z*2.+5.))*.42+gn(vec3(vQ.xy*9.,z*3.6))*.2; float h, al; if(uCapa<.5){ h=.42+.52*nv*nv+.95*n-.40*tr; al=ss(0.,.4,nv+.3*n-.35*tr); } else if(uCapa<1.5){ h=.46+.10*nv+.74*n-.36*tr; al=ss(.05,.5,.40+.95*n-.42*tr-.20*nv)*ss(0.,.22,nv)*.88; } else { h=.20+.18*nv+.50*n-.28*tr; al=ss(.02,.42,.14+.95*n-.20*tr+.15*(1.-nv))*ss(0.,.3,nv)*.8; } al*=1.-uF.w; if(al<.01) discard; o=vec4(fogo(h)*al,al*mix(.76,.93,ss(.8,.1,h))); }
