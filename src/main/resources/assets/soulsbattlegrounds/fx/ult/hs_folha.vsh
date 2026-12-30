#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Loose leaves and petals: they brake in the air, sway down and land (from forja/hashirama-remake by mod/extrair-hashirama.js: change the page, not this file).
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
in vec4 aA,iC,aV; in vec3 aH; uniform float uK; out vec3 vW,vN,vC; out vec2 vU; flat out float vP; void main(){ float q=uK-iC.w, s=aA.w, k=q/aV.w; vC=aV.rgb; vU=position.xy; vP=aH.z; vec3 p=aA.xyz+iC.xyz*(1.-exp(-q*1.7))/1.7; float ca=(1.1+1.1*s)*max(q-.25,0.); p.y-=ca; float ba=q*(1.6+1.3*fract(s*7.))+s*40.; p.x+=sin(ba)*1.1*min(q,1.)+q*.5; p.z+=cos(ba*.8)*.9*min(q,1.); float po=step(p.y,aH.y+.06); p.y=max(p.y,aH.y+.06); float z=q<=0.||k>=1.?0.:aH.x*ss(0.,.1,q)*(1.-ss(.8,1.,k))*ss(1.6,4.,length(uCam-p)); float a=ba*(1.-po)*1.2+s*9., b=(sin(ba)*.9+q*2.*fract(s*3.))*(1.-po); vec3 X=vec3(cos(a),0.,sin(a)), Y=vec3(-sin(a)*cos(b),sin(b),cos(a)*cos(b)), Z=cross(X,Y); float cu=(position.x*position.x*.5+position.y*position.y*.22)*(1.-.7*po); vec3 w=p+(X*position.x*(aH.z>.5?.8:.52)+Y*position.y+Z*cu)*z; vW=w; vN=normalize(Z-X*position.x*.8); gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }
