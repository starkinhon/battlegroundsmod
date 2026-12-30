#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Chips of wood and bark: they spin, fall and lie on the ground (from forja/hashirama-remake by mod/extrair-hashirama.js: change the page, not this file).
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
in vec4 aA,aV; in vec4 iA; in vec2 aH; uniform float uK,uGr; out vec3 vW,vN,vC; in vec3 normal; void main(){ float q=uK-aV.w, s=aA.w; vec3 p=aA.xyz+aV.xyz*(1.-exp(-q*.35))/.35; p.y-=.5*uGr*q*q; float ch=aH.y, bate=step(p.y,ch); float dis=aV.y+sqrt(max(aV.y*aV.y+2.*uGr*(aA.y-ch),0.)), tq=dis/uGr, qq=min(q,tq); p.xz=aA.xz+aV.xz*(1.-exp(-qq*.35))/.35; p.y=max(p.y,ch+aH.x*.25); float k=q/iA.w; float z=q<=0.||k>=1.?0.:aH.x*smoothstep(0.,.04,q)*(1.-smoothstep(.75,1.,k)); z*=smoothstep(1.,7.,length(p-uCam)); float a=s*40.+qq*(4.+9.*s), b=s*77.+qq*(3.+8.*fract(s*9.)); vec3 X=vec3(cos(a),sin(a)*cos(b),sin(a)*sin(b)), Y=normalize(cross(X,vec3(sin(b),.3,cos(b)))), Z=cross(X,Y); vec3 e=position*vec3(1.,.55+.5*fract(s*13.),.7+.6*fract(s*5.))*z; vec3 w=p+X*e.x+Y*e.y+Z*e.z; vW=w; vN=X*normal.x+Y*normal.y+Z*normal.z; vC=iA.rgb; gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }
