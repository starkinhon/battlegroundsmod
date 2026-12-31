#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Hakuteiken's feathers of light (from forja/byakuya-remake by mod/extrair-byakuya.js: change the page, not this file).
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

// rosa dele: sombra de vinho, cerejeira, claro, branco que acende
vec3 sak(float h){ vec3 k=mix(vec3(.30,.03,.13),vec3(.96,.30,.55),ss(0.,.36,h)); k=mix(k,vec3(1.16,.70,.88),ss(.32,.66,h)); return mix(k,vec3(1.75,1.58,1.68),ss(.66,1.05,h)); }
// o kido: azul fundo, azul gelo, branco
vec3 kid(float h){ vec3 k=mix(vec3(.03,.09,.36),vec3(.30,.56,1.15),ss(0.,.4,h)); return mix(k,vec3(1.70,1.80,1.95),ss(.4,1.,h)); }
const vec3 SOL=vec3(-.654,.654,-.369);
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
float quad(float x){ return x*x; }
in vec4 iA,iB; uniform mat4 uM; uniform vec4 uA4; uniform float uK; out vec3 vQ,vW,vN; flat out vec2 vI; void main(){ float sd=iB.z, ab=ss(iB.w*.35,iB.w*.35+.65,uA4.x), u=position.x, y=position.y; float th=mix(-1.75,iA.z,ab)+uA4.y*(.25+.55*abs(iA.x)*.3)+.045*sin(uK*3.1+iA.x*2.+iB.w*5.)*ab, L=iA.w*(.35+.65*ab); vec2 ro=vec2(iA.x,iA.y)*vec2(mix(.25,1.,ab),mix(.55,1.,ab)); ro.y+=uA4.y*abs(iA.x)*.42; float cu=iB.x; float a=th-cu*u*u; vec2 d=vec2(cos(th-cu*u*u*.5),sin(th-cu*u*u*.5)), t=vec2(cos(a),sin(a)), n=vec2(-t.y,t.x); float w=iB.y*pot(max(sin(3.14159*pot(mix(.06,1.,u),.72)),0.),.62); vec2 p=ro+d*u*L+n*y*w; float z=-.10-.16*abs(p.x)+.05*y*w-.05*iB.w-.12*u*u*L*(.4+uA4.y); vec4 q=uM*vec4(p.x*sd,p.y,z,1.); vQ=vec3(u,y,L); vI=vec2(iB.w,abs(iA.x)); vN=normalize(mat3(uM)*vec3(-.2*sd,.1,1.)); vW=q.xyz; gl_Position=projectionMatrix*viewMatrix*q; if(uA4.x<=.001) gl_Position=vec4(2.,2.,2.,1.); }
