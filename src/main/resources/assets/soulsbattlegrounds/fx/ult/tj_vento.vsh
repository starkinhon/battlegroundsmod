#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The wind that takes the place of smoke: sheets of air that open out of the blow, curl at the crest and tear into wisps (from forja/toji-remake by mod/extrair-toji.js: change the page, not this file).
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
in vec4 iA,iB,iC,iD; uniform float uK,uGi; out vec4 vQ; out vec3 vN,vW; flat out vec2 vI;
vec3 ar(float u,float v,float q,out float s,out float a){ float tp=iB.x,R=iB.y,H=iB.z,sd=iC.z,k=q/iB.w; vec3 p; a=k; float w0=gn(vec3(u*3.+sd,v*1.7,sd+q*1.4)),w1=gn(vec3(u*3.4-q*2.,v*2.+sd,sd+7.)); float pt=pot(max(sin(3.14159*u),0.),.6);
 if(tp<.5){ float g=1.-exp(-k*4.2), th=iC.x+(u-.5)*iC.y*(.75+.25*g)+iC.w*(.10*k+.22*v*g), h=H*(.30+.85*g)*pt*(1.+.35*w0), e=v*(1.35+1.35*g+.3*w1); float r=R*(.10+.84*g)+h*(1.-cos(e))*.95+w1*.10*h; p=vec3(cos(th)*r,.10+h*1.12*sin(e*.86)+w0*.14*h*v,sin(th)*r); s=u*iC.y*R*.8; }
 else if(tp<1.5){ float g=1.-exp(-k*2.6), y=u*H*g, th=iC.x+iC.w*(u*iC.y+k*1.5+v*.30), r=R*(.16+.55*pot(u,1.7)*g+.05*w0)+v*R*.42*pt; p=vec3(cos(th)*r,y-v*H*.10*pt+w1*H*.02,sin(th)*r); s=u*H; }
 else if(tp<2.5){ s=u*iD.z; float qq=q-s/iD.w; a=qq/iB.w; float z=max(a,0.), g=1.-exp(-z*4.2), bo=ss(0.,3.,s)*ss(iD.z,iD.z*.75,s), h=H*(.28+.85*g)*bo*(1.+.45*gn(vec3(s*.16,sd,z))), e=v*(1.4+1.3*g+.35*gn(vec3(s*.2,sd+3.,z))), x=R*.35+R*1.1*(1.-exp(-z*2.))+h*(1.-cos(e)); float al=s-h*.9*v*g+gn(vec3(s*.25-q*3.,v*2.,sd))*.2*v*h; p=vec3(iD.x*al-iD.y*x*iC.w,.12+h*1.12*sin(e*.86)+.12*h*v*w1,iD.y*al+iD.x*x*iC.w); }
 else { float hh=iC.x, r=R*(.34+.70*hh+.05*w0)*ss(0.,.22,k), th=iC.y*u+sd*6.+uGi*(1.25-.45*hh)*2.; p=vec3(cos(th)*r,H*hh*ss(0.,.3,k)+(.5-v)*H*.27*pt+w1*H*.02,sin(th)*r); s=u*iC.y*R*.6; }
 p.y=max(p.y,.05+.08*v); return p+iA.xyz; }
void main(){ float q=uK-iA.w,a,s,b,c; vec3 p=ar(position.x,position.y,q,s,a),px=ar(position.x+.012,position.y,q,b,c)-p,pv=ar(position.x,position.y+.03,q,b,c)-p; vN=normalize(cross(px,pv)+1e-5); vQ=vec4(s,position.y,a,position.x); vI=vec2(iC.z,iB.x+max(iB.z,1.)*10.); vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); if(q<=0.||a<=-.02||a>=1.) gl_Position=vec4(2.,2.,2.,1.); }
