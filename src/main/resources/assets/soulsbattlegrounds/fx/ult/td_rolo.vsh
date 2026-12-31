#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// One roll of earth that turns inside and tears (from forja/todo-remake by mod/extrair-todo.js: change the page, not this file).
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

uniform float uPal;
// energia do Todo: azul fundo na beirada, ciano, e branco que passa de 1 no miolo (é o que brilha). uPal 1 = Black Flash: preto por dentro, vermelho na beirada
vec3 azulao(float h){ vec3 k=mix(vec3(.02,.20,.52),vec3(.05,.62,.98),ss(.06,.34,h)); k=mix(k,vec3(.62,1.45,1.75),ss(.34,.62,h)); return mix(k,vec3(2.5,2.7,2.8),ss(.62,.98,h)); }
vec3 negro(float h){ vec3 k=mix(vec3(.42,0.,.02),vec3(1.55,.05,.10),ss(.04,.24,h)); k=mix(k,vec3(2.2,.75,.80),ss(.26,.36,h)); return mix(k,vec3(.02,0.,.008),ss(.38,.50,h)); }
vec3 en(float h){ return uPal>.5?negro(h):azulao(h); }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
in vec4 aA,aB; in vec2 iP; uniform float uK; out vec3 vN,vW,vD; flat out vec2 vI; float inch(float a,float f,float k,float s){ vec3 q=vec3(cos(a),sin(a),0.)*2.6; float ro=f+k*5.; vec3 z=q+vec3(cos(ro),sin(ro),cos(ro*1.)*.7)*.95+vec3(0.,0.,s); return .5*gn(z*1.2)+.34*gn(z*2.7+3.); }
void main(){ float k=(uK-aA.w)/iP.x, s=iP.y*23.; vI=vec2(k,s); vN=vW=vD=vec3(0.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float a=position.x*6.28318, f=position.y; float sai=1.-exp(-k*4.2); vec3 d=vec3(cos(a),0.,sin(a)); float lar=gn(vec3(d.xz*1.4,s)), R=mix(aB.x,aB.y,sai)*(1.+.20*lar), h=aB.z*(.30+.70*(1.-exp(-k*6.)))*(1.+.75*gn(vec3(d.xz*2.3,s+4.)))*(1.+.35*k); float i=inch(a,f,k,s); float e=.12; float ia=inch(a+e*.6,f,k,s)-i, jf=inch(a,f+e,k,s)-i; vec3 n=d*cos(f)+vec3(0.,sin(f),0.), tf=-d*sin(f)+vec3(0.,cos(f),0.), ta=vec3(-d.z,0.,d.x); vN=normalize(n*.8-tf*jf/e*1.5-ta*ia/e*1.0); vec3 p=aA.xyz+d*R+n*h*(.62+i*1.05)*vec3(1.25,1.,1.25)+vec3(0.,h*.32,0.); p.y=max(p.y,aA.y-.9); vD=vec3(d.xz*2.6,f+k*5.); vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
