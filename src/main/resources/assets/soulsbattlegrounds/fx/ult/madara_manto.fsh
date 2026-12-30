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
vec3 gelo(float h){ vec3 c=vec3(.030,.030,.150); c=mix(c,vec3(.050,.085,.36),ss(.12,.16,h)); c=mix(c,vec3(.075,.22,.72),ss(.32,.36,h)); c=mix(c,vec3(.16,.50,1.),ss(.54,.58,h)); c=mix(c,vec3(.52,.86,1.),ss(.74,.78,h)); return mix(c,vec3(1.02,1.08,1.12),ss(.92,.96,h)); }
uniform vec4 uMa; in vec3 vQ,vW; in float vF; out vec4 o; void main(){ float n=gn(vec3(vW.x*1.1,vW.y*.55-uT*1.7,vW.z*1.1))*.62+gn(vec3(vW.x*2.7,vW.y*1.2-uT*2.9,vW.z*2.7))*.45; float k=n+.18-vQ.y*.62-ss(-.4,.3,vF-uMa.y)*1.4-(1.-uMa.z)*1.2+uMa.w*.4; if(k<0.) discard; float h=.30+.95*k*(1.-.35*vQ.y)+uMa.w*.3; float b=ss(.10,.05,k); vec3 c=mix(gelo(clamp(h,.1,.80)),vec3(.62,.92,1.05),b*.8); float al=mix(.34,.95,max(b,ss(.55,.8,h)))*ss(0.,.03,k); o=vec4(c*al,al*.85); }
