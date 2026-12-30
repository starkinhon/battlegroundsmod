#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The iron collar and cuffs: two halves on a hinge (from forja/makima-remake by extrair-makima.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT,uNoite,uLuz,uAlc; uniform vec3 uCam,uAmb,uBola,uCorL; const float uDark=0.; const vec3 LUAR=vec3(.25,.31,.50);
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){ float br=dot(base,vec3(.3,.55,.15)); base=mix(base,vec3(br),.35*uNoite); vec3 c=base*face*ao*uAmb;
 if(uLuz>.003){ vec3 L=uBola-wp; float d=max(length(L),.5), nl=dot(n,normalize(L)), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6); f/=1.+f*.8; c+=mix(base,vec3(br),.74)*uCorL*f*(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*.95*ao; } return c; }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec3 SOL=vec3(-.6566,.6566,-.3707);
in vec4 iC,iD; in mat4 instanceMatrix; out vec3 vW,vO; flat out vec2 vS; void main(){ float la=position.z, th=position.x*3.14159, c=cos(th), s=sin(th), k=1./pot(pot(abs(c),5.)+pot(abs(s),5.),.2); int q=int(position.y+.5); float fe=ss(.30,.18,th)*.95, tk=.62*(1.+fe*1.1), h=iC.z*(1.+fe*.28); vec2 e=vec2(q==0||q==3?0.:tk,q<2?-h*.5:h*.5); e.y*=1.+.05*sin(th*9.+iD.y*30.); vec2 d=normalize(vec2(c,s)); vec3 p=vec3(c*k*iC.x+d.x*e.x,e.y,(s*k*iC.y+d.y*e.x)); float a=iC.w*1.15, ca=cos(a), sa=sin(a); p.x+=iC.x; p.xz=mat2(ca,sa,-sa,ca)*p.xz; p.x-=iC.x; p.z*=la; vO=p*.05; vec4 w=instanceMatrix*vec4(p,1.); vW=w.xyz; vS=iD.xy; gl_Position=projectionMatrix*viewMatrix*w; }
