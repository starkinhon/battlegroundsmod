#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The butterfly wings, feather by feather (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
in vec3 aP; in vec2 aD; uniform vec4 uA; uniform float uPis; uniform vec3 uPe; out vec3 vP,vW,vN; flat out vec2 vL; mat3 ry(float a){ float c=cos(a), s=sin(a); return mat3(c,0.,-s,0.,1.,0.,s,0.,c); } mat3 rz(float a){ float c=cos(a), s=sin(a); return mat3(c,s,0.,-s,c,0.,0.,0.,1.); }
vec3 asa(vec2 q,float k){ float a0=k<.5?1.36:k<1.5?.40:-.42, a1=k<.5?.50:k<1.5?-.34:-1.22, L=k<.5?3.75:2.75, N=k<.5?11.:7.; float ab=uA.x, am=ss(.0,1.,clamp(ab*1.5-.25*k,0.,1.)); float f=q.x*N, pe=fract(f), id=floor(f); float s=q.x; float fo=k<.5?pot(sin(3.1416*pot(clamp(s*.80+.16,0.,1.),.85)),.62):k<1.5?.80+.20*sin(3.1416*s):.72+.32*sin(3.1416*pot(s,1.3)); float ta=1.-.17*pot(abs(pe-.42)*1.72,2.2)-.10*h1(vec3(id*3.1,k,5.)); float l=L*fo*mix(1.,ta,ss(.45,1.,q.y)); float a=mix((a0+a1)*.5,mix(a0,a1,s),mix(.10,1.,am)); float v=q.y*mix(.12,1.,ss(0.,1.,clamp(ab*1.7-.2*k-.35*q.y,0.,1.))); float r=l*v; vec3 p=vec3(cos(a)*r,sin(a)*r,0.); p.z=.42*sin(3.1416*v*.62)-.10*v*v+ (1.-am)*.35*sin(v*16.+s*9.)*v*(1.-am)+.055*v*cos(f*6.2832); return p; }
void main(){ float k=aD.x, sg=aD.y; vP=aP; vL=aD; vec2 q=aP.xy; vec3 p=asa(q,k), px=asa(q+vec2(.004,0.),k), py=asa(q+vec2(0.,.01),k); vec3 n=normalize(cross(px-p,py-p)+1e-6); float ph=uA.y-k*.55; ph+=.35*sin(ph); float be=sin(ph); be=sign(be)*pot(abs(be),.75); float fl=(k<.5?.34:k<1.5?.29:.24)*be*uA.x, pon=q.y*q.y; mat3 M=ry(-(mix(1.35,.36+.10*k,ss(0.,1.,uA.x))+fl*(.6+.6*pon)))*rz(.08*cos(ph)*uA.x); p=M*p; n=M*n; p.x*=sg; n.x*=sg; p.z*=-1.; n.z*=-1.; p*=.80; p.x+=sg*.07; vec3 w=uPe+vec3(0.,1.38,-.17)+p; w.y=max(w.y,uPis+.05); vW=w; vN=n; gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }
