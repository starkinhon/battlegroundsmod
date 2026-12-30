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
uniform vec4 uC; uniform float uK,uMo; in vec3 vD,vW; out vec4 o; void main(){ vec3 d=normalize(vD), rd=normalize(vW-uCam); float nv=abs(dot(d,rd)); bool dentro=length(uCam-uC.xyz)<uC.w; if(!dentro&&!gl_FrontFacing) discard; float a=1.;
 float m=gn(vec3(d.xz*2.6,d.y*1.3-uK*.25))*.6+gn(vec3(d.xz*7.,d.y*3.-uK*.6))*.3; if(uMo>0.){ float c=m*.55+.5-d.y*.22; a=ss(uMo*1.5-.42,uMo*1.5-.02,c); if(a<.01) discard; }
 vec3 c; if(dentro){ float f=gn(vec3(d.xz*5.,d.y*1.6-uK*1.5))*.6+gn(vec3(d.xz*13.,d.y*3.5-uK*3.))*.4; c=mix(vec3(1.02,.74,.13),vec3(1.12,1.02,.52),ss(-.35,.45,f+.35*d.y)); a*=.90; } else { c=mix(vec3(1.10,.62,.03),vec3(1.12,.92,.16),ss(.02,.20,nv)); c=mix(c,vec3(1.17,1.10,.55),ss(.14,.52,nv)); c=mix(c,vec3(1.20,1.17,.80),ss(.50,.98,nv+.10*m)); c*=1.-.05*ss(.1,.5,m); }
 c=mix(c,vec3(1.15,.66,.05),uMo*.6*(1.-ss(.3,1.,a))); o=vec4(c*a,a); }
