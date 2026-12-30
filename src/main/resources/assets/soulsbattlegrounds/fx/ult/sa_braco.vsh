#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// One punch of the barrage: the smear of the arm, in the colours of the skin of whoever throws it (from forja/saitama-remake by mod/extrair-saitama.js: change the page, not this file).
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
in vec4 iC,iD,iN; in vec2 iA; uniform float uK; out vec3 vQ,vN,vW; flat out vec2 vS; vec3 bz(float q){ return mix(mix(iC.xyz,iD.xyz,q),mix(iD.xyz,iN.xyz,q),q); }
void main(){ float k=(uK-iD.w)/iN.w, u=position.x, an=position.y; vS=vec2(iC.w,k); vQ=vec3(u,an,0.); vN=vec3(0.); vW=vN; if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float vai=1.-pot(1.-min(k*2.3,1.),2.2), rab=ss(.28,1.,k)*.94, uu=min(u*1.06,1.), q=mix(rab*vai,vai,uu); vec3 p=bz(q), t=normalize(bz(min(q+.02,1.))-bz(min(q+.02,1.)-.02)+1e-5); vec3 x=normalize(cross(vec3(0.,1.,0.),t)), y=cross(t,x); float c=cos(an), s=sin(an), r=pot(pot(abs(c),7.)+pot(abs(s),7.),-1./7.); float w=iA.x*(.10+.90*pot(uu,.85))*(1.-.5*ss(.6,1.,k)); if(u>.945) w*=u>.985?0.:.93; vec3 d=(x*c+y*s)*r; float de=(gn(vec3(an*1.3,q*3.,iC.w*40.)))*.35*(1.-uu); p+=d*w*(1.+de); vN=normalize(x*sign(c)*step(abs(s),abs(c))+y*sign(s)*step(abs(c),abs(s))+t*step(.95,u)*3.); vW=p; vQ.z=q; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
