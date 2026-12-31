#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The rim of the circle burning low and white (from forja/miwa-remake by mod/extrair-miwa.js: change the page, not this file).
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

// azul dela: fundo, água, claro, branco que acende
vec3 ag(float h){ vec3 k=mix(vec3(.02,.12,.42),vec3(.12,.50,1.02),ss(0.,.36,h)); k=mix(k,vec3(.50,.98,1.30),ss(.32,.68,h)); return mix(k,vec3(1.55,1.80,1.95),ss(.70,1.05,h)); }
float meio(vec3 n, vec3 w, vec3 e){ vec3 rd=normalize(w-uCam), q=rd-e*dot(rd,e), m=normalize(n-e*dot(n,e)+1e-5); return abs(dot(m,q/max(length(q),1e-4))); }
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
uniform vec4 uC,uH; uniform float uK,uS; out vec3 vQ,vW; void main(){ float a=position.x*6.283185, y=position.y; vec2 di=vec2(cos(a),sin(a)); float R=uC.w; vec3 q=vec3(di*R*.62,uK*uH.y+uS); float n=gn(q)*.75+gn(vec3(di*R*1.7,uK*uH.y*1.7+uS+5.))*.45; float h=uH.x*(.24+1.35*pot(max(n+.24,0.),1.4)); float le=y*y*h*(1.1+.9*n)/max(R,.3); a+=le*1.15; di=vec2(cos(a),sin(a)); float fi=min(R*.25,1.); float w=(gn(vec3(di*2.1,uK*.55+uS))*.60+gn(vec3(di*R*1.25/max(fi,.35),uK*1.1+uS))*.45)*.16*fi; float rr=R-w-.10*h*sin(y*2.6)+.16*h*y*n; vQ=vec3(a*R,y,h); vW=vec3(uC.x+di.x*rr,uC.y+.02+h*y,uC.z+di.y*rr); gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); if(R<.05||uH.x<.004){ gl_Position=vec4(2.,2.,2.,1.); } }
