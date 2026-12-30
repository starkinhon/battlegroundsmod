#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Thin arcs with a body: the cut of a disc, the way of the tail and of the heel, the ki round the island (from forja/freeza-boss-remake by mod/extrair-freeza.js: change the page, not this file).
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
uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.10,.15,h)); k=mix(k,c,ss(.29,.34,h)); k=mix(k,d,ss(.52,.58,h)); return mix(k,e,ss(.80,.88,h)); }
vec3 pinta(float h){ if(uPal==1) return cinco(vec3(.085,.008,.13),vec3(.33,.03,.52),vec3(.62,.10,.86),vec3(.90,.44,1.02),vec3(1.12,.98,1.14),h); if(uPal==2) return cinco(vec3(.60,.11,.01),vec3(.95,.31,.015),vec3(1.02,.57,.04),vec3(1.06,.83,.22),vec3(1.16,1.08,.82),h); if(uPal==3) return cinco(vec3(.26,.01,.17),vec3(.80,.06,.52),vec3(1.02,.26,.80),vec3(1.06,.68,.97),vec3(1.14,1.05,1.12),h); if(uPal==5) return cinco(vec3(.34,.00,.20),vec3(.80,.02,.42),vec3(1.03,.22,.66),vec3(1.06,.66,.93),vec3(1.15,1.05,1.12),h); if(uPal==6) return cinco(vec3(.045,.004,.085),vec3(.15,.015,.27),vec3(.62,.03,.52),vec3(1.06,.34,.82),vec3(1.16,.98,1.10),h); if(uPal==7) return cinco(vec3(.24,.012,.02),vec3(.68,.05,.015),vec3(1.02,.27,.015),vec3(1.08,.64,.10),vec3(1.18,1.04,.66),h);
if(uPal==4) return cinco(vec3(.50,.46,.62),vec3(.68,.65,.80),vec3(.83,.81,.93),vec3(.95,.94,1.02),vec3(1.06,1.05,1.10),h); return cinco(vec3(.11,.02,.32),vec3(.27,.06,.72),vec3(.50,.22,1.),vec3(.78,.60,1.04),vec3(1.10,1.05,1.14),h); }
in vec4 aA,aB; in vec2 aC; uniform vec3 uCe; uniform float uAbre,uGiro,uK,uTam; out vec3 vQ; flat out float vS; void main(){ float u=position.x, v=position.y, k=ss(aC.x,aC.x+.16,uAbre)*ss(1.,.0,uK*1.35-aC.x*.35); vS=aC.x; vec3 n=normalize(aA.xyz), x=normalize(cross(abs(n.y)>.9?vec3(1.,0.,0.):vec3(0.,1.,0.),n)), y=cross(n,x); float a=aC.y+(u-.5)*aB.z*min(k*1.3,1.)+uGiro*aB.w, w=pot(sin(3.14159*u),.62)*k; float R=aA.w*(.35+.65*k)*(1.+.9*uK)*uTam; vec3 d=x*cos(a)+y*sin(a); vec3 p=uCe+d*(R+cos(v)*aB.x*w*uTam)+n*sin(v)*aB.y*w*uTam; vQ=vec3(u,cos(v),sin(v)); gl_Position=k<.004?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
