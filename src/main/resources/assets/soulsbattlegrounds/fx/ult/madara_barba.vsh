#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The thin flames the breath throws back on both sides of the face (from forja/madara-remake by extrair-madara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 pinta(float h){ vec3 c=vec3(.50,.022,.012); c=mix(c,vec3(.84,.085,.012),ss(.09,.13,h)); c=mix(c,vec3(.95,.31,.015),ss(.29,.33,h)); c=mix(c,vec3(1.,.60,.02),ss(.46,.50,h)); c=mix(c,vec3(1.03,.80,.07),ss(.62,.66,h)); return mix(c,vec3(1.10,.98,.46),ss(.90,.94,h)); }
in vec4 aL,aM; uniform vec3 uCe,uHx,uHy,uHz,uBa; out vec3 vQ; flat out float vS; vec3 cam(float u){ float s=aM.y, T=uBa.x, th=.10+min(u*1.9,1.)*2.05, c=cos(th), n=sin(th); float r=.31/pot(pot(abs(c)+1e-4,3.)+pot(abs(n)+1e-4,3.),.3333)+.02+.05*u; float tr=max(0.,u-.26)/.74, on=ss(.05,.8,u); vec3 p=uCe+uHx*aL.x*n*r+uHz*c*r+uHy*(aL.y*(.35+.65*ss(0.,.4,u))-.02); float ba=gn(vec3(u*2.1-T*2.6,s*31.,T*.7)), bb=gn(vec3(u*2.4-T*2.9,s*47.+5.,T*.8)); p+=(-uHz)*tr*tr*aL.z*(.55+.45*uBa.y)*(1.+.25*sin(T*aM.z+s*9.)); p+=uHx*aL.x*(tr*.16+on*.13*ba)+vec3(0.,1.,0.)*(tr*tr*.34*aL.z*.6+on*.17*bb); return p; }
void main(){ float u=position.x*(.15+.85*uBa.y), a=position.y; vec3 p=cam(u), t=normalize(cam(u+.012)-p+1e-6), x=normalize(cross(vec3(0.,1.,0.),t)+1e-5), y=cross(t,x); float g=aM.x*pot(max(0.,sin(3.14159*pot(position.x*.93+.05,.62))),.8)*(1.+.7*gn(vec3(u*5.-uBa.x*4.,aM.y*20.,3.)))*uBa.y; p+=(x*cos(a)*.55+y*sin(a)*1.25)*g; vQ=vec3(position.x,cos(a),sin(a)); vS=aM.y; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
