#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform vec3 uLum; vec3 ilumina(vec3 b,vec3 p,vec3 n,float f,float ao,float s){ return b*f*ao*uLum; } vec3 neblina(vec3 c,vec3 p){ return c; }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 cimento(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.36,.37,.41),vec3(.66,.645,.62),ss(.05,.5,s)),vec3(.95,.93,.885),ss(.5,1.,s)); }
uniform sampler2D uSkin; uniform vec4 uV; uniform float uVs; in vec2 vUv; in vec3 vW,vN,vO; out vec4 o; void main(){ vec4 t=texture(uSkin,vUv); if(t.a<.3) discard; float k=uV.w; float a=dot(vW,normalize(uV.xyz+1e-4)); vec3 q=vec3(vW.y*7.,a*1.1,vO.x*.2+uVs); float n=gn(q)*.6+gn(q*vec3(2.7,1.6,1.)+4.)*.45; if(n+1.02-k*2.0<0.) discard; vec3 c=ilumina(t.rgb,vW,normalize(vN),.72+.28*vN.y,1.,2.); float g=dot(c,vec3(.3,.55,.15)); vec3 p=cimento(.30+g*.6+n*.3)*mix(vec3(1.),vec3(.26,.30,.44),(1.-uDia)); c=mix(c*.72,p,ss(.04,.5,k)); float al=(.92-.35*k)*ss(0.,.10,n+1.02-k*2.0); o=vec4(neblina(c,vW)*al,al); }
