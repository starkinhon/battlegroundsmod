#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Loose chips (earth, leaf, dark glass), each its own cut and turn (from forja/kakashi-remake by mod/extrair-kakashi.js: change the page, not this file).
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
vec3 el(float h){ vec3 k=mix(vec3(.04,.17,.85),vec3(.14,.48,1.35),ss(0.,.34,h)); k=mix(k,vec3(.52,.95,1.70),ss(.30,.62,h)); return mix(k,vec3(1.75,1.85,1.95),ss(.62,.95,h)); }
in vec3 normal; in vec4 iP,iQ; in vec3 iN; out vec3 vN,vW,vC; void main(){ vec3 e=normalize(iQ.xyz-.5+1e-3); float a=iQ.w, c=cos(a), s=sin(a); vec3 q=position*(.6+.9*iQ.zxy); q.x+=q.y*(iQ.x-.5); vec3 p=q*c+cross(e,q)*s+e*dot(e,q)*(1.-c), n=normal*c+cross(e,normal)*s+e*dot(e,normal)*(1.-c); vN=n; vC=iN; vW=iP.xyz+p*iP.w; gl_Position=iP.w<.002?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(vW,1.); }
