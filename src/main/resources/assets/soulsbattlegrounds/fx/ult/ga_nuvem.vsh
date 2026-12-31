#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The platform: a cushion of sand that turns inside and stretches as it runs (from forja/gaara-remake by mod/extrair-gaara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam; uniform float uDia; uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec4 FORA=vec4(2.,2.,2.,1.); const vec3 SOL=vec3(-.52,.74,-.42);
uniform float uK; out vec3 vW,vN,vM; out vec4 vX; out vec2 vQ; vec3 fora; uniform mat4 uB; uniform vec3 uC; uniform vec4 uF;
 vec3 fo(float u,float a){ float th=u*3.14159, st=sin(th); vec3 d=vec3(st*cos(a),cos(th),st*sin(a)); float g=uF.w; vec2 r2=mat2(cos(g),-sin(g),sin(g),cos(g))*d.xz; float n=gn(vec3(r2.x*1.7,d.y*1.2,r2.y*1.7)+uK*.12), n2=gn(vec3(r2.x*4.2,d.y*2.4+uK*1.5,r2.y*4.2)); vec3 p; float b=1.22*(1.+.20*n+.06*n2); p.xz=d.xz*b; float ro=length(d.xz); p.y=d.y>0.?.16*pot(d.y,.7)-.11*ss(.75,.2,ro)+.10*n2*ss(.3,.9,ro)+.10*n*ro:-pot(-d.y,.85)*(.50+.34*max(n2,-.4)+.22*n)-.02; p.y-=.05; float tr=ss(.0,1.,-d.z)*uF.y; p.z-=tr*(1.35+.9*max(n2+.2,0.)); p.x*=1.-.42*tr; p.y+=tr*(.22*n-.10)-uF.y*.05*d.z; return p*uF.x; }
 vec3 pos(float u,float a){ vec3 p=fo(u,a); float th=u*3.14159; fora=mat3(uB)*vec3(sin(th)*cos(a),cos(th)*1.6,sin(th)*sin(a)); return uC+mat3(uB)*p; }
 vec3 dados(float u,float a,vec3 p){ vec3 q=fo(u,a); float g=uF.w; vec2 r2=mat2(cos(g),-sin(g),sin(g),cos(g))*q.xz; float y=q.y; vM=vec3(r2.x,y*1.2+(u>.5?uK*1.1:0.),r2.y)*1.3; return vec3(uF.z*1.05+ss(.4,1.7,-q.z-.6)*uF.y*.55,.35*ss(.5,1.6,-q.z)*uF.y,mix(.42,1.,ss(-.42,.02,y))); }
void main(){ float u=position.x, a=position.y; vQ=vec2(u,a); vX=vec4(0.,0.,1.,0.); vM=vec3(0.); fora=vec3(0.,1.,0.); const float e=.006; float d=u<1.&&fract(u*2.)<.5?e:-e; vec3 px=pos(u+d,a), py=pos(u,a+e), p=pos(u,a); px=(px-p)*sign(d); py-=p; vec3 n=cross(px,py); float L=length(n); n=L>1e-9?n/L:fora; if(dot(n,fora)<0.) n=-n; vN=n; vW=p; vX.xyz=dados(u,a,p); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
