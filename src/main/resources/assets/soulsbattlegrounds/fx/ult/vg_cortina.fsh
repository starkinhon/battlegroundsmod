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
uniform vec4 uC,uJ; uniform float uK; uniform vec3 uCla,uEscu; in vec3 vP,vW,vN; in float vL; out vec4 o; void main(){ float u=vP.z, s=uJ.z; float n=gn(vec3(vP.xy*20.,u*2.2-uK*.8+s))*.6+gn(vec3(vP.xy*52.,u*4.5-uK*1.3+s))*.4+gn(vec3(vP.xy*120.,u*7.-uK*1.5))*.18, c=1.-u+n*1.0*ss(.05,.5,u); if(c<.16+uJ.y*1.15) discard; bool fora=dot(vW-uCam,vec3(vN.x,0.,vN.z))<0.; float l=u*1.05+n*.85-.18; vec3 k=mix(uEscu*.55,uEscu,ss(.10,.16,l)); k=mix(k,mix(uEscu,uCla,.55),ss(.38,.44,l)); k=mix(k,uCla,ss(.72,.78,l)); float lu=1.-uJ.y; k*=mix(1.,.62,(1.-uDia)); if(!fora) k=mix(k,mix(vec3(.95,.52,.08),vec3(1.12,.92,.32),ss(.1,.6,l)),.85*lu); else k=mix(k,vec3(1.12,.88,.34),ss(.30,.14,c-uJ.y*1.15)*.8*lu); o=vec4(k,1.); }
