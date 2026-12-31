#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The shadow clones' white smoke: solid lumps that melt into one cloud and are eaten from inside (from forja/naruto-remake by mod/extrair-naruto.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform int uPal; vec3 cMi(){ return uPal==1?vec3(1.42,1.52,1.52):uPal==2?vec3(1.55,1.38,.85):uPal==3?vec3(.98,.92,.82):vec3(1.36,1.52,1.62); } vec3 cCo(){ return uPal==1?vec3(.55,.90,1.02):uPal==2?vec3(1.0,.56,.10):uPal==3?vec3(.80,.70,.57):vec3(.22,.68,1.04); } vec3 cFu(){ return uPal==1?vec3(.16,.50,.82):uPal==2?vec3(.62,.24,.02):uPal==3?vec3(.50,.41,.32):vec3(.03,.30,.92); }
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
float cr(float n,float k,float e){ return pot(clamp(1.-abs(n)*k,0.,1.),e); }
float noi(){ return uPal==3?mix(1.,.42,(1.-uDia)):1.; }
in vec4 iA,iB,iC; in vec3 iD; uniform float uK; out vec3 vN,vW,vO; flat out vec3 vI; float gomo(vec3 n,float s,float k){ vec3 q=n*1.45+s-vec3(0.,k*.7,0.); float w=gn(q)*.5; return w*.5+(.40-abs(gn(n*1.9+s*1.3+w*.6)))*.52+(.30-abs(gn(n*4.1-s+w)))*.09; } void main(){ float q=uK-iA.w, k=q/iB.w, s=iC.y*19.; vI=vec3(k,s,iA.y); vO=vN=vW=vec3(0.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 n=normalize(position); vO=n; vec3 a=lado(n), b=cross(n,a); float g=gomo(n,s,k), e=.10; float ga=gomo(normalize(n+a*e),s,k)-g, gb=gomo(normalize(n+b*e),s,k)-g; vN=normalize(n-(a*ga+b*gb)/e*.80); float R=iC.x*(1.-exp(-q*22.))*(1.+.45*k)*(1.-.35*ss(.55,1.,k)); vec3 d=iA.xyz-iD; float an=iC.z*(1.-exp(-q*3.)), c=cos(an), sn=sin(an); d.xz=mat2(c,-sn,sn,c)*d.xz; vec3 p=iD+d+iB.xyz*(1.-exp(-q*6.))/6.+vec3(0.,.55*q*q+.25*q,0.)+n*(.86+g)*R; p.y=max(p.y,iC.w+.03); vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
