#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Ice crystals, six crooked sides (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
in vec4 aA,aB; in vec4 aC; uniform float uK,uGiro,uForca; uniform vec3 uAlvo; out vec3 vW,vL; flat out float vS; void main(){ float s=aA.w, q=uK-aC.y, k=clamp(q/.16,0.,1.), ke=k-1., g=q<=0.?0.:1.+ke*ke*(2.4*ke+1.4); g*=1.-ss(0.,.14,uK-aC.z); g*=ss(0.,.35,uForca*1.35-s*.95); vS=s; vec3 c=position; float id=floor(c.y*20.+.5); c.xz*=1.+(h1(vec3(floor(c.x*3.+.5),floor(c.z*3.+.5),s*50.+id))-.5)*.34*step(.02,c.y); c.y*=1.+.10*(h1(vec3(c.x*4.,c.z*4.,s*9.))-.5); vec3 d=normalize(aB.xyz), x=normalize(cross(abs(d.y)>.95?vec3(1.,0.,0.):vec3(0.,1.,0.),d)), y=cross(d,x); float a=s*6.28; vec3 X=x*cos(a)+y*sin(a), Y=cross(d,X); float gr=min(1.,g*1.2); vec3 p=aA.xyz+(X*c.x+Y*c.z)*aC.x*gr+d*c.y*aB.w*g; float w=uGiro; p.xz=mat2(cos(w),-sin(w),sin(w),cos(w))*p.xz; p.y+=aC.w*sin(uK*1.7+s*40.); vL=c; vW=uAlvo+p; gl_Position=g<.004?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(vW,1.); }
