#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Loose sand following a path (from forja/gaara-remake by mod/extrair-gaara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam; uniform float uDia; uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec4 FORA=vec4(2.,2.,2.,1.); const vec3 SOL=vec3(-.52,.74,-.42);
uniform float uK; out vec3 vW,vN,vM; out vec4 vX; out vec2 vQ; vec3 fora; uniform vec3 uP[14]; uniform vec4 uF;
 vec3 li(float x){ x=clamp(x,0.,1.)*12.999; int i=int(x); float f=x-float(i); vec3 a=uP[max(i-1,0)],b=uP[i],c=uP[i+1],d=uP[min(i+2,13)]; return .5*(2.*b+(c-a)*f+(2.*a-5.*b+4.*c-d)*f*f+(3.*b-a-3.*c+d)*f*f*f); }
 vec3 pos(float u,float a){ vec3 p=li(u), t=normalize(li(u+.02)-li(u-.02)+vec3(1e-5)), x=normalize(cross(vec3(0.,1.,0.),t)+vec3(1e-5)), y=cross(t,x); vec2 c=vec2(cos(a),sin(a)); float w=uF.x*(.35+.65*ss(0.,.18,u))*(1.+.9*u)*(1.+.35*gn(vec3(c*1.3,u*5.-uK*uF.z))); fora=x*c.x+y*c.y; return p+x*c.x*w+y*c.y*w*uF.w; }
 vec3 dados(float u,float a,vec3 p){ vM=vec3(cos(a)*uF.x*1.1,u*7.-uK*uF.z,sin(a)*uF.x*1.1); return vec3((.72-1.2*u-.4*ss(.08,.0,u))*uF.y-(1.-uF.y)*.9,.3,.75+.25*sin(a)); }
void main(){ float u=position.x, a=position.y; vQ=vec2(u,a); vX=vec4(0.,0.,1.,0.); vM=vec3(0.); fora=vec3(0.,1.,0.); const float e=.006; float d=u<1.&&fract(u*2.)<.5?e:-e; vec3 px=pos(u+d,a), py=pos(u,a+e), p=pos(u,a); px=(px-p)*sign(d); py-=p; vec3 n=cross(px,py); float L=length(n); n=L>1e-9?n/L:fora; if(dot(n,fora)<0.) n=-n; vN=n; vW=p; vX.xyz=dados(u,a,p); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
