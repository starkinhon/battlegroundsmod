#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Sand running under the ground: a ridge that rises at its tip and settles behind (from forja/gaara-remake by mod/extrair-gaara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam; uniform float uDia; uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec4 FORA=vec4(2.,2.,2.,1.); const vec3 SOL=vec3(-.52,.74,-.42);
uniform float uK; out vec3 vW,vN,vM; out vec4 vX; out vec2 vQ; vec3 fora; uniform vec3 uA,uB; uniform float uHs[16]; uniform vec4 uF,uG;
 float hs(float u){ float x=clamp(u,0.,1.)*14.999; int i=int(x); return mix(uHs[i],uHs[i+1],ss(0.,1.,x-float(i))); }
 vec3 pos(float u,float a){ vec3 e=uB-uA; float L=length(e), z=u*L; vec3 d=e/L, s=normalize(vec3(-d.z,0.,d.x)); float x=uF.x-z, tr=max(x,0.), q=x<0.?exp(-x*x*9.):(.30+.70*exp(-tr*.75)); float la=a*2.-1., w=uF.w*(.62+.38*q)*(1.+.30*gn(vec3(z*1.1,uG.y,3.))); float ba=sin(u*3.1416)*uG.x*sin(u*5.2+uG.y); float pe=pot(max(1.-la*la,0.),.85), su=gn(vec3(la*w*2.2,z*1.3-uK*1.4,uG.y))*.34+gn(vec3(la*w*5.,z*3.1-uK*2.2,uG.y+4.))*.16; float h=uF.z*q*pe*(1.+su*1.5)*(1.-uF.y)*ss(0.,.6,z+.2); return uA+d*z+s*(ba+la*w)+vec3(0.,h+hs(u)+.015*pe-.02,0.); }
 vec3 dados(float u,float a,vec3 p){ float L=length(uB-uA), z=u*L, la=a*2.-1., x=uF.x-z; vM=vec3(la*uF.w,z*1.0-uK*.9,p.y*1.4+uG.y); float c=ss(.55,1.02,abs(la))*.8+ss(.12,-.35,x)*1.4+uF.y*1.05; return vec3(c,.25*exp(-abs(x)*2.),mix(.62,.95,uF.y)+.38*(1.-uF.y)*ss(0.,uF.z*.7,p.y-uA.y-hs(u))); }
void main(){ float u=position.x, a=position.y; vQ=vec2(u,a); vX=vec4(0.,0.,1.,0.); vM=vec3(0.); fora=vec3(0.,1.,0.); const float e=.006; float d=u<1.&&fract(u*2.)<.5?e:-e; vec3 px=pos(u+d,a), py=pos(u,a+e), p=pos(u,a); px=(px-p)*sign(d); py-=p; vec3 n=cross(px,py); float L=length(n); n=L>1e-9?n/L:fora; if(dot(n,fora)<0.) n=-n; vN=n; vW=p; vX.xyz=dados(u,a,p); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
