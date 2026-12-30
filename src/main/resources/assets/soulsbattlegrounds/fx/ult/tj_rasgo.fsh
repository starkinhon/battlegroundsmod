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
uniform float uFio; uniform vec4 uK; uniform float uSem; in vec3 vQ,vN,vW; in float vI; out vec4 o; void main(){ float s=vQ.x, v=vQ.y, L=uK.y; float a=clamp(vI,0.,1.); float x=s*L; float n=gn(vec3(x*.13+uSem,v*3.6,uSem*3.+uT*.6))*1.0+gn(vec3(x*.26+4.,v*9.,uSem+uT*.9))*.55+gn(vec3(x*.6,v*23.,uSem+2.))*.24; float k=1.02+n*.95-v*1.20-a*2.05-.55*pot(s,3.); if(k<0.) discard;
 float ac=uK.x*ss(uK.z,uK.z*.35,s+n*.05*uK.z)*ss(.62,.30,v+n*.14); float gl=gn(vec3(x*.10+uSem,v*13.,3.))*.95+gn(vec3(x*.25,v*34.,9.))*.42; float br=ss(.05,.55,gl+.35*ss(.3,.0,abs(v-.17)-.03)); vec3 aco=mix(vec3(.33,.36,.42),vec3(1.12,1.14,1.17),br); if(gl<-.42) aco=vec3(.15,.17,.21);
 float fio=ss(.05,.0,v)*(1.-a)*uFio; vec3 V=normalize(uCam-vW); float f=1.-abs(dot(normalize(vN),V)); vec3 ar=vapor(.52+n*.42+.2*vN.y); float al=ss(0.,.55,k)*(.30+.34*f+.30*ss(.1,.8,n))*uK.w*(1.-.35*a); vec3 c=mix(ar,vec3(1.08,1.09,1.1),fio); al=max(al,fio*.85); c=mix(c,aco,ac); al=mix(al,.94,ac*ss(.0,.2,k)); c*=mix(vec3(1.),mix(vec3(.62,.66,.74),vec3(.30,.35,.5),(1.-uDia)),max(uDark*.5,(1.-uDia))); al*=ss(.4,1.8,length(uCam-vW)); o=vec4(c*al,al); }
