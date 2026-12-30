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
vec3 vapor(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.50,.57,.67),vec3(.80,.86,.92),ss(.05,.5,s)),vec3(1.03,1.03,1.01),ss(.5,.95,s)); }
vec3 terra(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.33,.27,.21),vec3(.68,.59,.47),ss(.05,.5,s)),vec3(.98,.93,.82),ss(.5,1.,s)); }
in vec4 vQ; in vec3 vN,vW; flat in vec2 vI; out vec4 o; void main(){ float tp=mod(vI.y,10.),H=floor(vI.y/10.),f=pot(max(H/4.,.5),-.55),s=vQ.x,v=vQ.y,a=clamp(vQ.z,0.,1.),sd=vI.x; float w=gn(vec3(s*.11*f-a*1.2,v*1.6,sd)); float x=s*.095*f+a*2.2+v*.5,y=v*(5.6+2.6*ss(4.,12.,H))+w*1.5; if(tp>.5&&tp<1.5) x=s*.07*f-a*2.4; if(tp>2.5) x=s*.06*f-uT*.5;
 float n=gn(vec3(x,y,sd))*.95+gn(vec3(x*2.3+4.,y*2.6,sd+5.))*.55+gn(vec3(x*4.1,y*6.3,sd+9.))*.24; float vida=tp>2.5?.25+.85*ss(.80,1.,a):ss(.10,1.,a), lim=-.26+1.9*vida*vida*vida+.75*ss(.62,1.,v)+.50*ss(.16,0.,v)+.5*(ss(.12,0.,vQ.w)+ss(.88,1.,vQ.w)); float d=n-lim; if(d<=0.) discard; float px=fwidth(d)+1e-4;
 vec3 N=normalize(vN),V=normalize(uCam-vW); if(dot(N,V)<0.) N=-N; float h=.34+.40*(.5+.5*dot(N,normalize(vec3(-.4,.8,-.3))))+.28*ss(.0,.5,d)-.28*ss(.10,.0,d)+.25*exp(-a*8.); vec3 c=vapor(h); c*=mix(vec3(1.),mix(vec3(.62,.66,.74),vec3(.30,.35,.5),(1.-uDia)),max(uDark*.5,(1.-uDia)));
 float al=ss(0.,px*1.5,d)*mix(.22,tp>2.5?.60:mix(.74,.50,ss(4.,12.,H)),ss(.02,.45,d))*ss(1.5,mix(7.,24.,ss(4.,12.,H)),length(uCam-vW))*ss(1.,.82,a); o=vec4(c*al,al); }
