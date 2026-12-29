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
uniform vec3 uC1,uC2; in vec2 vP; in vec4 vD; in float vR,vT; out vec4 o;
void main(){ float v=clamp(vP.x,0.,1.), x=v*vD.w, y=vP.y+.5*(gn(vec3(x*3.4,2.1,vD.x+3.))-.1), ay=abs(y); float fio=gn(vec3(x*2.4+4.,y*3.6,vD.x+9.)), gr=gn(vec3(x*7.,y*9.,vD.x)); float d=pot(max(1.-ay*ay,0.),1.3)*(.55+.55*ss(-.35,.4,fio)+.35*gr)-vR*1.4; float a=clamp(d,0.,1.)*ss(0.,.3,v)*ss(1.,.86,v)*vT; float br=ss(.45,.9,d)*.5+.5; a*=.3*br; if(a<.006) discard; o=vec4(mix(uC1,uC2,br)*a,a*.8); }
