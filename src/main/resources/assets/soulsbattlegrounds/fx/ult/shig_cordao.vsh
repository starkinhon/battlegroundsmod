#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The stolen power running from chest to hand (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
in vec4 aA; uniform float uK,uAbre,uFecha,uDuro; uniform vec3 uIn,uFi; out vec3 vQ; flat out float vS; vec3 cen(float u){ float w=uK*9., m=sin(3.1416*u), a=aA.x+u*11.-w, R=aA.y*pot(m,.6); vec3 d=normalize(uFi-uIn), x=normalize(cross(vec3(0.,1.,0.),d)), y=cross(d,x); vec3 p=mix(uIn,uFi,u)+vec3(0.,.22*m,0.)+x*(sin(u*9.42+uK*6.)*.13*m); float st=floor(uK*12.); vec3 j=(vec3(h1(vec3(floor(u*13.),st,aA.w*9.)),h1(vec3(floor(u*13.),st,aA.w*9.+3.)),0.)-.5)*.34*m*uDuro; return p+x*(cos(a)*R+j.x)+y*(sin(a)*R+j.y); }
void main(){ float u=mix(uFecha,uAbre,position.x), a=position.y; vS=aA.w; vec3 p=cen(u), t=normalize(cen(u+.015)-p+1e-5), x=normalize(cross(abs(t.y)>.95?vec3(1.,0.,0.):vec3(0.,1.,0.),t)), y=cross(t,x); float w=aA.z*(1.+.75*gn(vec3(u*7.-uK*9.,aA.w*30.,2.)))*ss(0.,.05,position.x)*ss(1.,.93,position.x)*step(.005,uAbre-uFecha); w*=.7+.6*u; p+=(x*cos(a)+y*sin(a))*w; vQ=vec3(u,cos(a),sin(a)); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
