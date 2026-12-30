#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Torn air: the shell of the blast, open in shreds (from forja/makima-remake by extrair-makima.js: change the page, not this file).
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
uniform float uK; in vec4 iP,iA,iQ,iB; out vec3 vN,vW; out vec2 vU; flat out vec4 vA; void main(){ float q=uK-iP.w, k=q/iQ.z; vU=position.xy; vA=vec4(k,iQ.w+(iQ.y>2.6?2.:0.),iB.z,iB.w); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 d=iA.xyz, x, y; base3(d,x,y); float a=position.x*6.28318, th=mix(iQ.x,iQ.y,position.y), R=iA.w*(1.-exp(-k*5.5))*(1.+.12*k); float n=gn(vec3(cos(a)*1.6,sin(a)*1.6,iQ.w*30.+position.y*1.2)); float lg=step(2.6,iQ.y); n+=lg*.8*gn(vec3(vec3(cos(a),sin(a),0.)*sin(th)+vec3(0.,0.,cos(th)))*2.7+iQ.w*9.); R*=1.+mix(.20,.62,lg)*n; vec3 rd=x*cos(a)+y*sin(a); vec3 p=iP.xyz+d*(cos(th)*R*iB.x+iB.y*(1.-exp(-q*4.)))+rd*sin(th)*R; vN=normalize(d*cos(th)+rd*sin(th)); vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
