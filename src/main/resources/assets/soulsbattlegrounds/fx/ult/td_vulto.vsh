#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// A body of light: hollow (the fake clap) or smeared behind him (the dash) (from forja/todo-remake by mod/extrair-todo.js: change the page, not this file).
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
uniform vec3 uA,uB,uC; uniform float uQ,uSe,uMo,uFo,uHa; uniform vec3 uPuxa;
in vec3 aN; in float aH; out vec3 vN,vW,vO; out float vS; void main(){ vec3 rel=position+aN*uHa*.15, p; vO=position; float s=0.;
 if(uMo<.5){ float h=clamp(aH,0.,1.); s=clamp(uQ*1.42-(1.-h)*.42,0.,1.); s=mix(s,s*s*(3.-2.*s),.6); float e=sin(3.14159*s); vec3 q=uA*(1.-s)*(1.-s)+uC*2.*s*(1.-s)+uB*s*s; rel.xz*=mix(1.,.80,e); rel.y=mix(rel.y,1.05+(rel.y-.95)*.62,e); p=q+rel+vec3(gn(vec3(aH*3.,uSe,uQ*2.)),gn(vec3(aH*3.,uSe+5.,uQ*2.)),gn(vec3(aH*3.,uSe+9.,uQ*2.)))*.30*e; }
 else { p=uA+rel; if(uMo>1.5){ float at=ss(-.15,.85,-dot(aN,normalize(uPuxa+vec3(0.,1e-4,0.)))); p-=uPuxa*at*(.45+.75*(gn(vec3(rel.xy*3.1,uSe+uT*6.))+.5))*uQ; s=at; } else p.y+=uQ*.35; }
 vS=s; vN=aN; vW=p; gl_Position=uFo<.004?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
