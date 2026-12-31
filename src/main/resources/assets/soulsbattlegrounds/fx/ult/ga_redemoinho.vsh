#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The quicksand: spiral arms going down to the middle (from forja/gaara-remake by mod/extrair-gaara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam; uniform float uDia; uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec4 FORA=vec4(2.,2.,2.,1.); const vec3 SOL=vec3(-.52,.74,-.42);
uniform float uK; out vec3 vW,vN,vM; out vec4 vX; out vec2 vQ; vec3 fora; uniform vec3 uC; uniform vec4 uF,uG;
 vec3 pos(float u,float a){ vec2 c=vec2(cos(a),sin(a)); float r=u*uF.x, n=gn(vec3(c*1.6,u*2.-uF.w*.1)), n2=gn(vec3(c*u*uF.x*1.1,uF.w*.12)); float fa=a*uG.z+log(u+.10)*4.6+uF.w+n*.8, cr=pot(.5+.5*sin(fa),1.6); float bo=exp(-pot((u-.74+.05*n)/.15,2.)); float h=uG.x*(.35+.65*uF.z)*(cr*.75+.3*n2)*ss(.02,.25,u)*ss(1.,.72,u)+uG.y*uF.z*bo*(1.+.55*n+.35*n2); return uC+vec3(c.x*r,.025+h*uF.y,c.y*r); }
 vec3 dados(float u,float a,vec3 p){ vec2 c=vec2(cos(a),sin(a)); float n=gn(vec3(c*2.,3.)), fa=a*uG.z+log(u+.10)*4.6+uF.w+gn(vec3(c*1.6,u*2.-uF.w*.1))*.8, cr=.5+.5*sin(fa); float g=a+log(u+.10)*1.5+uF.w/uG.z; vM=vec3(cos(g)*u*uF.x,cr*.35,sin(g)*u*uF.x)*1.15; return vec3(ss(.70,1.,u+.09*n)*1.25+(1.-uF.y)*1.05,.2*cr*uF.z,mix(.40,1.,cr)*mix(1.,.45,ss(.3,.0,u)*uF.z)); }
void main(){ float u=position.x, a=position.y; vQ=vec2(u,a); vX=vec4(0.,0.,1.,0.); vM=vec3(0.); fora=vec3(0.,1.,0.); const float e=.006; float d=u<1.&&fract(u*2.)<.5?e:-e; vec3 px=pos(u+d,a), py=pos(u,a+e), p=pos(u,a); px=(px-p)*sign(d); py-=p; vec3 n=cross(px,py); float L=length(n); n=L>1e-9?n/L:fora; if(dot(n,fora)<0.) n=-n; vN=n; vW=p; vX.xyz=dados(u,a,p); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
