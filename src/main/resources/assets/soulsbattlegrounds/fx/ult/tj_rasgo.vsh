#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The tear the steel leaves: the blurred tip, the clear edge, and the air behind it coming apart the way it went (from forja/toji-remake by mod/extrair-toji.js: change the page, not this file).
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
uniform vec4 uP[40],uD[40]; uniform float uGr; out vec3 vQ,vN,vW; out float vI; void main(){ float f=position.x*39.0, v=position.y, l=position.z; int i=int(min(floor(f),38.0)); float c=f-float(i); vec4 a=uP[i],b=uP[i+1],d0=uD[i],d1=uD[i+1]; vec4 p=mix(a,b,c), d=mix(d0,d1,c); vec3 T=a.xyz-b.xyz; T=dot(T,T)<1e-8?vec3(0.,0.,1.):normalize(T); vec3 D=normalize(d.xyz-T*dot(d.xyz,T)*.0+1e-5), N=normalize(cross(T,D)+1e-5); float w=p.w; float g=sin(3.14159*pot(clamp(v,0.,1.),.6))*w*uGr*l; float o=gn(vec3(position.x*7.,v*2.,uT*2.))*w*.12*v*ss(0.,.3,d.w); vec3 q=p.xyz+D*w*v+N*(g+o); vQ=vec3(position.x,v,l); vI=d.w; vN=normalize(N*l+D*(v-.5)*.8); vW=q; gl_Position=projectionMatrix*viewMatrix*vec4(q,1.); }
