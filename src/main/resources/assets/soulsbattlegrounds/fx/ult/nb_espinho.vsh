#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Hairpin's needles of light and the Resonance's barbed black thorns (from forja/nobara-remake by mod/extrair-nobara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc; uniform vec3 uCam,uBola,uCorL; uniform sampler3D uN3; uniform int uCapa;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
vec3 en(float h,float p){ vec3 a=mix(vec3(.01,.12,.62),vec3(.42,.0,.02),p), b=mix(vec3(.02,.55,1.15),vec3(1.05,.015,.035),p), c=mix(vec3(.12,1.02,1.38),vec3(1.50,.09,.07),p), d=mix(vec3(1.25,1.75,1.85),vec3(1.85,.92,.66),p); vec3 k=mix(a,b,ss(0.,.34,h)); k=mix(k,c,ss(.30,.62,h)); return mix(k,d,ss(.68,1.05,h)); }
vec3 tin(float p){ return mix(vec3(.004,.010,.030),vec3(.026,.002,.006),p); }
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
float fim(vec3 w, vec3 e){ return 1.-smoothstep(.55,.95,abs(dot(normalize(w-uCam),normalize(e)))); } // olhado de ponta o clarão vira um disco: some
float meio(vec3 n, vec3 w, vec3 e){ vec3 rd=normalize(w-uCam), q=rd-e*dot(rd,e), m=normalize(n-e*dot(n,e)+1e-5); return abs(dot(m,q/max(length(q),1e-4))); }
in vec4 iA,iB,iC,iD; uniform float uK; uniform vec3 uO; out vec3 vN,vW,vE; out vec2 vU; flat out vec4 vI; flat out vec2 vJ;
void main(){ float q=uK-iA.w, k=q/iC.z, u=position.x, a=position.y; vJ=iD.xy; vI=vec4(q,ss(.26,1.,k),iC.y*37.,k); vU=vec2(u,a); vN=vW=vE=vec3(0.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float gr=1.-exp(-q/iD.z*4.), L=iB.w*(gr+.10*sin(min(q/iD.z*2.2,3.14159))*exp(-q*9.)), R=iC.x, mo=vI.y, s=vI.z; vec3 X,Z; eixos(iB.xyz,X,Z); float jt=iD.x, cu=iC.w;
 vec3 c=iB.xyz*(u*L)+X*(cu*u*u*L)+(X*gn(vec3(u*2.6,s,1.))+Z*gn(vec3(u*2.6,s,5.)))*L*mix(.025,.075,jt)*u; c+=(X*gn(vec3(u*7.,s,9.))+Z*gn(vec3(u*7.,s,13.)))*L*.02*jt*u; vec3 e=normalize(iB.xyz+X*(2.*cu*u));
 float pf=jt<.5?pot(max(sin(3.14159*pot(u,.40)),0.),1.25)*(1.-.35*u)+.05*(1.-u):pot(1.-u,.85)*(.75+.45*exp(-u*7.)); float r=R*pf*mix(1.,.45,mo);
 vec2 cs=vec2(cos(a),sin(a));
if(uCapa==0){
 if(jt>.5){ float se=floor(a/2.0944+s), f=fract(u*(4.+3.*h1(vec3(se,s,1.)))+h1(vec3(se,s,2.))), ca=abs(fract(a/2.0944+s)-.5)*2.; r*=1.+1.5*pot(f,5.)*ss(.75,.15,ca)*ss(1.,.7,u)*ss(.03,.12,u); r*=1.+.22*gn(vec3(cs*2.2,u*8.+s)); } else r*=.62*(1.+.25*gn(vec3(cs*1.6,u*6.-q*3.+s)));
} else if(uCapa==1){
 r=r*(jt>.5?1.35:1.55)*(1.+.55*max(gn(vec3(cs*2.6,u*3.+s)),-.3))+.006;
} else {
 r=r*3.4+R*.5*(1.-u);
}
 X=normalize(cross(abs(e.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),e)); Z=cross(X,e); vN=X*cs.x+Z*cs.y; vE=e; vW=iA.xyz+uO+c+vN*r; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
