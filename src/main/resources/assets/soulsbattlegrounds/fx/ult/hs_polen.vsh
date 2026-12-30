#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The pollen that puts people to sleep (from forja/hashirama-remake by mod/extrair-hashirama.js: change the page, not this file).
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
in vec4 aA,aV; uniform float uK,uFim; out vec2 vU; out float vA,vS; void main(){ float ciclo=4.2+2.6*aV.w, q=uK-aA.w, m=mod(q,ciclo), ini=floor(q/ciclo)*ciclo+aA.w; float k=m/ciclo; bool on=q>0.&&ini<uFim; float s=fract(aV.w*17.3+floor(q/ciclo)*.37); vec3 al=vec3(cos(s*6.283+aV.x*3.),0.,sin(s*6.283+aV.x*3.)); float e=1.-exp(-m*1.1); vec3 p=aA.xyz+al*(1.2+4.6*aV.y)*e+vec3(0.,(1.6+1.8*aV.z)*(1.-exp(-m*1.6))-m*m*.11,0.); vec3 so=vec3(sin(m*1.3+s*20.),sin(m*1.7+s*11.)*.5,cos(m*1.1+s*15.))*.55*min(m,1.); p+=so; p.y=max(p.y,.12); vec4 v=viewMatrix*vec4(p,1.); float z=(.035+.075*aV.y*aV.y)*(.7+.3*sin(uT*5.+s*30.)); v.xy+=position.xy*z; vU=position.xy; vS=s; vA=on?ss(0.,.08,k)*ss(1.,.72,k)*ss(.4,1.6,-v.z):0.; gl_Position=vA<.004?vec4(2.,2.,2.,1.):projectionMatrix*v; }
