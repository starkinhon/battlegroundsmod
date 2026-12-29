#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The air painted behind the blade (from forja/sukuna-remake by extrair-mod.js: change the page, not this file).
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
uniform vec3 uM,uA,uD,uN; uniform float uS,uSem,uEsp,uAb,uK,uLarg,uReto,uFreq;
float corpo(float s){ return max(1.-s*s,0.); }
float fio(float s){ return 1.28+.022*sin(s*9.+uSem)+.012*sin(s*23.+uSem*3.); }
float largo(float s){ float b=corpo(s); return (.035*pot(b,.4)+.43*pot(b,.9)*(1.+.12*sin(s*4.+uSem*2.)))*uLarg; }
vec3 mundo(vec3 q){ return uM+(uA*q.x+uD*q.y+uN*q.z)*uS; }
vec3 lam(float s, float u, float z){ if(uReto>.5) return vec3(s,-largo(s)*(1.-u)*.7,z); float r=fio(s)-largo(s)*(1.-u); return vec3(sin(s)*r,-.72+cos(s)*r,z); }
uniform float uLen; out vec3 vQ; out vec3 vW; void main(){ float s=position.x*.985, v=position.y, b=corpo(s), at=v*uLen*(.25+.75*b); vec3 q=lam(s,.42,0.); float a=v*(1.-.2*v); q.y-=at; q.z+=position.z*(.05+.13*a)*b*uLarg+(gn(vec3(s*2.+uSem,at*.5-uK*1.4,uSem))*.42+gn(vec3(s*6.,at*.9-uK*2.,uSem+5.))*.16)*a*uLarg; q.x*=1.-.06*a; vec3 w=mundo(q); vQ=vec3(s,v,at); vW=w; gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }
