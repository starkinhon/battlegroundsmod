#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Makima's chains: every link forged on its own (size, thickness, twist, dents), hot from inside (from forja/makima-remake by extrair-makima.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT,uNoite,uLuz,uAlc; uniform vec3 uCam,uAmb,uBola,uCorL; const float uDark=0.; const vec3 LUAR=vec3(.25,.31,.50);
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){ float br=dot(base,vec3(.3,.55,.15)); base=mix(base,vec3(br),.35*uNoite); vec3 c=base*face*ao*uAmb;
 if(uLuz>.003){ vec3 L=uBola-wp; float d=max(length(L),.5), nl=dot(n,normalize(L)), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6); f/=1.+f*.8; c+=mix(base,vec3(br),.74)*uCorL*f*(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*.95*ao; } return c; }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec3 SOL=vec3(-.6566,.6566,-.3707);
void base3(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
in vec4 iP,iT,iN,iQ; out vec3 vW,vN,vO; flat out vec2 vS; out float vC,vI; void main(){ float a=iQ.x, R=iQ.y, s=iQ.w, rt=iQ.z, per=4.*a+6.28318*R, x=position.x*per, an=position.y*6.28318, fz=1.; vec2 c0,o;
 if(x<2.*a){ c0=vec2(-a+x,R); o=vec2(0.,1.); } else if(x<2.*a+3.14159*R){ float t=1.5708-(x-2.*a)/R; o=vec2(cos(t),sin(t)); c0=vec2(a,0.)+o*R; } else if(x<4.*a+3.14159*R){ c0=vec2(a-(x-2.*a-3.14159*R),-R); o=vec2(0.,-1.); } else { float t=-1.5708-(x-4.*a-3.14159*R)/R; o=vec2(cos(t),sin(t)); c0=vec2(-a,0.)+o*R; }
 float me=abs(c0.x)<a?1.-c0.x*c0.x/(a*a):0.; c0.y+=sign(c0.y)*(fract(s*37.)-.5)*.034*me+(fract(s*53.)-.5)*.030*(c0.x/(a+R));
 float u=position.x*6.28318, k=1.+.09*sin(u*(1.+floor(4.*fract(s*11.)))+s*40.)+.07*sin(u*3.+an+s*90.)+.16*pot(abs(c0.x)/(a+R),4.); float mo=ss(.05,.0,abs(fract(position.x-s*7.+.5)-.5))*step(.55,fract(s*19.)); k*=1.-.34*mo*(.5+.5*cos(an));
 float ca=cos(an), sa=sin(an), q=1./pot(pot(abs(ca),3.)+pot(abs(sa),3.),.3333); vec3 p=vec3(c0+o*ca*q*rt*k,sa*q*rt*k*(.86+.3*fract(s*23.))); vec3 n=normalize(vec3(o*sign(ca)*ca*ca,sign(sa)*sa*sa));
 float tw=(fract(s*71.)-.5)*.8*(c0.x/(a+R)), ct=cos(tw), st=sin(tw); p.yz=mat2(ct,st,-st,ct)*p.yz; n.yz=mat2(ct,st,-st,ct)*n.yz;
 vec3 t=iT.xyz, N=iN.xyz, B=cross(t,N); float cr=cos(iT.w), sr=sin(iT.w); vec3 Y=N*cr+B*sr, Z=cross(t,Y); vec3 w=iP.xyz+(t*p.x+Y*p.y+Z*p.z)*iP.w; vW=w; vN=t*n.x+Y*n.y+Z*n.z; vO=p; vS=vec2(s,iN.w); vC=pot(abs(ca*sa)*2.,3.)*max(ca,0.)*1.2; vI=max(0.,-ca); gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }
