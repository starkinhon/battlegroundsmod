#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The coffin: the shape of a person in sand, only the face out (from forja/gaara-remake by mod/extrair-gaara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam; uniform float uDia; uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec4 FORA=vec4(2.,2.,2.,1.); const vec3 SOL=vec3(-.52,.74,-.42);
uniform float uK; out vec3 vW,vN,vM; out vec4 vX; out vec2 vQ; vec3 fora; uniform vec3 uC; uniform vec4 uF,uJ;
 float lim(vec2 c,float a){ return uF.y*2.75-.22+.30*sin(a+uF.y*7.)*ss(1.,.75,uF.y)+.16*gn(vec3(c*2.2,uK*1.4)); }
 vec3 pos(float u,float a){ float y=u*2.30, ap=uF.z; vec2 c=vec2(cos(a),sin(a)); float r=mix(.70,.50,ss(1.18,1.52,y))+.05*sin(y*2.4)*ss(1.4,1.,y)+.42*exp(-y*3.6); r*=y>1.72?sqrt(max(1.-pot((y-1.72)/.59,2.),0.)):1.; float n=gn(vec3(c*1.4,y*1.1-uK*.5)), fa=a*1.5+y*1.15+n*1.5+ap*2.4*y, cr=pot(abs(sin(fa)),.7), c2=pot(.5+.5*sin(a*2.-y*2.9+n*2.+1.),3.); r*=1.+.15*cr+.06*c2+.09*n-.09+.03*gn(vec3(c*4.,y*3.-uK*1.1)); r*=1.-ap*(.26+.22*sin(a*3.+y*4.+1.)*ss(0.,.5,y)); float tw=ap*(1.5*u); float s=sin(tw), k=cos(tw); fora=vec3(c.x*k-c.y*s,.25,c.x*s+c.y*k); return uC+vec3((c.x*k-c.y*s)*r,y*(1.-.10*ap),(c.x*s+c.y*k)*r)*vec3(uF.x,uJ.w,uF.x); }
 vec3 dados(float u,float a,vec3 p){ float y=u*2.30, ap=uF.z; vec2 c=vec2(cos(a),sin(a)); float n=gn(vec3(c*1.4,y*1.1-uK*.5)), fa=a*1.5+y*1.15+n*1.5+ap*2.4*y, cr=abs(sin(fa)); float g=a+y*.55-uK*.16; vM=vec3(cos(g)*.72,y*1.1-uK*(.55+1.6*ss(1.,.8,uF.y)),sin(g)*.72)*1.15; float l=ss(lim(c,a)-.16,lim(c,a)+.20,y)*1.5; vec2 f=uJ.xy; float de=acos(clamp(dot(c,f),-1.,1.)); float bu=length(vec2(de*.66/.27,(y-1.65)/.19)); l+=ss(1.12,.72,bu)*1.5*uJ.z; return vec3(l+uF.w*1.05,.4*ss(.35,.0,lim(c,a)-y)*step(uF.y,.99),(.16+.84*ss(.0,.62,cr))*mix(1.,.62,ap)*(1.-.55*ss(1.6,1.05,bu)*uJ.z)*mix(.75,1.,ss(0.,.4,y))); }
void main(){ float u=position.x, a=position.y; vQ=vec2(u,a); vX=vec4(0.,0.,1.,0.); vM=vec3(0.); fora=vec3(0.,1.,0.); const float e=.006; float d=u<1.&&fract(u*2.)<.5?e:-e; vec3 px=pos(u+d,a), py=pos(u,a+e), p=pos(u,a); px=(px-p)*sign(d); py-=p; vec3 n=cross(px,py); float L=length(n); n=L>1e-9?n/L:fora; if(dot(n,fora)<0.) n=-n; vN=n; vW=p; vX.xyz=dados(u,a,p); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
