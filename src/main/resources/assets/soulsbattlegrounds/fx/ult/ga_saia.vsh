#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The sand climbing the legs of whoever sinks (from forja/gaara-remake by mod/extrair-gaara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam; uniform float uDia; uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec4 FORA=vec4(2.,2.,2.,1.); const vec3 SOL=vec3(-.52,.74,-.42);
uniform float uK; out vec3 vW,vN,vM; out vec4 vX; out vec2 vQ; vec3 fora; uniform vec3 uC; uniform vec4 uF;
 vec3 pos(float u,float a){ vec2 c=vec2(cos(a),sin(a)); float n=gn(vec3(c*1.5,u*1.6-uK*1.1)), fa=a*2.+u*6.-uK*5.+n; float r=mix(uF.x,uF.y,pot(u,.42))*(1.+.13*sin(fa)+.12*n); fora=vec3(c.x,.5,c.y); return uC+vec3(c.x*r,u*uF.z*(1.+.22*gn(vec3(c*1.3,uK*.9))),c.y*r); }
 vec3 dados(float u,float a,vec3 p){ float g=a+u*2.2-uK*2.5; vM=vec3(cos(g)*.8,u*uF.z*1.3-uK*.8,sin(g)*.8)*1.2; return vec3(ss(.72,1.05,u)*.75+uF.w*1.05,.5*ss(.5,1.,u),.60+.40*u+.12*sin(a*2.+u*6.-uK*5.)); }
void main(){ float u=position.x, a=position.y; vQ=vec2(u,a); vX=vec4(0.,0.,1.,0.); vM=vec3(0.); fora=vec3(0.,1.,0.); const float e=.006; float d=u<1.&&fract(u*2.)<.5?e:-e; vec3 px=pos(u+d,a), py=pos(u,a+e), p=pos(u,a); px=(px-p)*sign(d); py-=p; vec3 n=cross(px,py); float L=length(n); n=L>1e-9?n/L:fora; if(dot(n,fora)<0.) n=-n; vN=n; vW=p; vX.xyz=dados(u,a,p); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
