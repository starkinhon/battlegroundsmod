#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 pinta(float h){ vec3 c=vec3(.50,.022,.012); c=mix(c,vec3(.84,.085,.012),ss(.09,.13,h)); c=mix(c,vec3(.95,.31,.015),ss(.29,.33,h)); c=mix(c,vec3(1.,.60,.02),ss(.46,.50,h)); c=mix(c,vec3(1.03,.80,.07),ss(.62,.66,h)); return mix(c,vec3(1.10,.98,.46),ss(.90,.94,h)); }
uniform vec3 uBa; in vec3 vQ; flat in float vS; out vec4 o; void main(){ float u=vQ.x, T=uBa.x; float n=gn(vec3(u*6.-T*6.,vQ.z*1.2,vS*40.))*.7+gn(vec3(u*15.-T*9.,vQ.z*2.4,vS*40.+5.))*.4; if(n+.80<pot(u,1.5)*1.25+uBa.z*1.7) discard; float h=.98-u*.72+n*.42-.30*pot(abs(vQ.z),3.); o=vec4(pinta(clamp(h,.04,1.2)),1.); }
