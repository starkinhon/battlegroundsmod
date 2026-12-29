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
uniform float uBorda,uSem,uCal,uSome,uK; uniform float uFreq; in vec3 vQ,vN,vW; out vec4 o;
void main(){ float s=vQ.x,u=vQ.y,b=max(1.-s*s,0.);
 // cerdas: riscos que correm pra trás, cada um com um comprimento; a casca branca passa um pouco da tinta
 float f=gn(vec3(s*17.*uFreq+uSem,u*1.1-uK*1.5,uSem))*.62+gn(vec3(s*41.*uFreq,u*1.6-uK*2.5,uSem+3.))*.42; float co=.2+.62*f+.16*sin(s*5.+uSem); co*=ss(0.,.25,b); if(u<co-(uBorda>0.?.045:0.)) discard;
 float n=gn(vec3(s*4.5+uSem,u*1.8,vQ.z*.3))*.75+gn(vec3(s*13.,u*4.,uSem+7.))*.4+.5; n=n*.8+.2*(1.-abs(s)); float q=uSome*1.35-.12; if(n<q) discard; float queima=uSome>.001?ss(q+.13,q+.02,n):0.;
 if(uBorda>0.){ o=vec4(vec3(1.02),1.); return; }
 // tinta: preto fundo, com riscos claros de cerda correndo no sentido da lâmina e um fio de luz perto do corte
 float r1=gn(vec3(s*2.1-uK*2.6,u*13.+vQ.z*4.,uSem)), r2=gn(vec3(s*4.3-uK*4.,u*31.+vQ.z*9.,uSem+2.)); float ris=ss(.42,.5,r1+r2*.35)*ss(.12,.45,b); float br=ss(.3,.42,r1*.7+r2*.6)*.16;
 vec3 v=normalize(uCam-vW); float lu=max(dot(vN,normalize(vec3(-.5,.75,-.3))),0.); vec3 c=vec3(.012,.01,.016)+vec3(.1,.1,.115)*(lu*lu*.8+br*1.3); c=mix(c,vec3(.93,.94,.97),ris*.85); bool den=dot(vN,v)<0.; if(den) c=vec3(.012,.01,.016); float corte=den?0.:ss(.945,.985,u); c=mix(c,vec3(1.05),corte);
 float q0=gn(vec3(s*8.+uSem,u*5.,uSem+uK*2.))*.6+.5, br0=ss(-.05,.05,uCal*1.25-.12-q0); c=mix(c,vec3(1.25),max(br0,queima)); o=vec4(c,1.); }
