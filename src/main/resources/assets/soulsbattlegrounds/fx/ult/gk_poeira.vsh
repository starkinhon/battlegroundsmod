#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Puffs of dust that swell and tear, lit by the ki near them (from forja/goku-remake by mod/extrair-goku.js: change the page, not this file).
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
const vec4 FORA=vec4(2.,2.,2.,1.);
in vec4 aA,aB; in vec4 aC; uniform float uK,uSobe,uFreio; out vec3 vN,vW,vO; flat out vec2 vI; void main(){ float q=uK-aA.w, k=q/aB.w, s=aC.y*17.; vI=vec2(k,s); vO=vN=vW=vec3(0.); if(k<=0.||k>=1.){ gl_Position=FORA; return; } vec3 n=normalize(position); vO=n; float g=gn(n*1.35+s+vec3(0.,-k*.9,0.))*.62+gn(n*2.9+s*1.7+k)*.26; vec3 e=vec3(.16,0.,0.); vec3 gr=vec3(gn((n+e.xyy)*1.35+s),gn((n+e.yxy)*1.35+s),gn((n+e.yyx)*1.35+s))-gn(n*1.35+s); vN=normalize(n-gr*2.6); float R=aC.x*(.30+.70*(1.-exp(-k*5.)))*(1.+aC.z*k)*ss(1.,.62,k); vec3 st=vec3(1.+.35*sin(s),1.-.18*sin(s*2.),1.+.3*cos(s*1.3)); vec3 p=aA.xyz+aB.xyz*(1.-exp(-q*uFreio))/uFreio+vec3(0.,uSobe*q*(.6+.4*sin(s)),0.)+n*(1.+g)*R*st; p.y=max(p.y,aC.w+.03*sin(s)); vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
