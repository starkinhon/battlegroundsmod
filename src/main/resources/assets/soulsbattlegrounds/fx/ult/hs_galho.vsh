#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Hashirama's living wood: the tip runs along its path and the body fattens behind it. uFuro = holes that blows tore out of it (from forja/hashirama-remake by mod/extrair-hashirama.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 vapor(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.50,.57,.67),vec3(.80,.86,.92),ss(.05,.5,s)),vec3(1.03,1.03,1.01),ss(.5,.95,s)); }
vec3 terra(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.33,.27,.21),vec3(.68,.59,.47),ss(.05,.5,s)),vec3(.98,.93,.82),ss(.5,1.,s)); }
in vec4 aV,iC; in vec3 normal; in vec3 aB; in vec4 iD; uniform float uK,uSai; uniform vec3 uSeg; out vec3 vL,vN,vW; out vec4 vI; out float vF;
void main(){ float k=(uK-iC.x)/iC.y, L=iC.z, s=aV.w; float e=k<=0.?-1.:k>=1.?1.:1.-pot(1.-k,1.55); float fr=L*e+(k>=1.?iD.x:0.)-uSai*(L+iD.x+4.); float pt=iD.x; float cr=clamp((fr-s)/pt,0.,1.); float sc=pot(cr,.62); float id=max(uK-iC.x-s/L*iC.y*.7,0.); sc*=mix(.58,1.,1.-exp(-id*4.5))*(1.+.10*exp(-id*5.)*sin(id*24.)*step(.001,id));
 float tr=exp(-id*3.2)*iD.y; vec3 c=aV.xyz+vec3(sin(uK*61.+s*.7+iC.w*9.),0.,cos(uK*53.+s*.6+iC.w*7.))*tr*.12; vec3 w=c+position*sc+uSeg; vN=normal; vW=w; vL=aB; vI=vec4(s,iC.w,iD.z,L); vF=k>=1.?99.:fr-s; if(k<=0.) w=vec3(0.,-500.,0.); gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }
