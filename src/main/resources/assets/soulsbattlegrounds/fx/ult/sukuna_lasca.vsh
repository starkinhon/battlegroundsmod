#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The chips the blade falls apart into (from forja/sukuna-remake by extrair-mod.js: change the page, not this file).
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
in vec4 aA; in vec4 aB; in vec2 aC; uniform float uIda,uForca,uLinha; uniform vec3 uVe; out vec2 vC; out float vF; void main(){ float t0=aA.z*.16, q=uIda-t0, vi=.35+.55*aB.x; vC=aC; vF=clamp(q/vi,0.,1.); float s=aA.x, sz=(q>0.&&q<vi?1.:0.)*(.05+.13*aB.y*aB.y)*pot(1.-vF,.6);
 vec3 p=uLinha>0.?uM+uA*s*uLinha:mundo(lam(s,aA.y,0.)); vec3 ra=uLinha>0.?normalize(uN*(aB.z>.5?1.:-1.)+uA*s*.8+uD*(aB.w-.2)):uA*sin(s)+uD*cos(s)*.4+uN*(aB.z-.5)*1.3; float e=1.-exp(-max(q,0.)*(4.+4.*aB.w)); p+=ra*uForca*(.25+aB.w)*e+uVe*e*(.5+.6*aA.w); p.y-=max(q,0.)*max(q,0.)*(1.2+2.6*aB.z);
 float g=aA.w*6.28+q*(aB.x-.5)*17., g2=aB.y*6.28+q*(aB.z-.5)*13.; vec3 X=normalize(vec3(cos(g),sin(g)*cos(g2),sin(g)*sin(g2))), Y=normalize(cross(X,vec3(sin(g2),.3,cos(g2)))); p+=(X*position.x*(1.+1.6*aB.w)+Y*position.y)*sz; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
