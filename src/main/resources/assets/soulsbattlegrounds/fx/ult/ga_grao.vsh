#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Grains, each with a size, a colour and a fall of its own (from forja/gaara-remake by mod/extrair-gaara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam; uniform float uDia; uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec4 FORA=vec4(2.,2.,2.,1.); const vec3 SOL=vec3(-.52,.74,-.42);
in vec4 iA,iB,iC; in vec3 normal; uniform float uK; out vec3 vN,vW; flat out vec3 vC; void main(){ float q=uK-iA.w, k=q/iB.w; vC=vec3(0.); vN=vW=vec3(0.); if(k<=0.||k>=1.){ gl_Position=FORA; return; } float s=iC.w, g=iC.y; float tl=(iB.y+sqrt(max(iB.y*iB.y+2.*g*max(iA.y-iC.z,0.),0.)))/g, w=min(q,tl), f=(1.-exp(-w*1.3))/1.3; vec3 p=iA.xyz+vec3(iB.x*f,iB.y*w-.5*g*w*w,iB.z*f); vec3 ve=q<tl?vec3(iB.x*exp(-w*1.3),iB.y-g*w,iB.z*exp(-w*1.3)):vec3(0.,.01,0.); float V=length(ve); vec3 d=normalize(ve+1e-4), x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)), y=cross(d,x); float an=s*40.+q*(4.+s*9.)*step(q,tl); vec2 cs=vec2(cos(an),sin(an)); vec3 l=position; l*=vec3(.7+.6*fract(s*7.1),.6+.7*fract(s*13.7),.8+.4*fract(s*3.3)); l.xy=mat2(cs.x,cs.y,-cs.y,cs.x)*l.xy; l.yz=mat2(cs.y,cs.x,-cs.x,cs.y)*l.yz; vec3 m=normal; m.xy=mat2(cs.x,cs.y,-cs.y,cs.x)*m.xy; m.yz=mat2(cs.y,cs.x,-cs.x,cs.y)*m.yz; float es=1.+min(V*.07,.9), ta=iC.x*ss(1.,.72,k)*ss(0.,.04,k)/sqrt(es); p+=(x*l.x+y*l.y+d*l.z*es)*ta; vN=normalize(x*m.x+y*m.y+d*m.z); vW=p; vC=vec3(s,k,fract(s*31.7)); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
