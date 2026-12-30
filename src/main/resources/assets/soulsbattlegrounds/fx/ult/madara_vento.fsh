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
in vec3 vQ,vW,vN; out vec4 o; uniform vec4 uVe; void main(){ float u=vQ.x; vec2 c=vec2(cos(vQ.y),sin(vQ.y)); float z=vQ.z*.11; float n=gn(vec3(c*3.4,z))*.7+gn(vec3(c*8.5+4.,z*1.7+3.))*.55+gn(vec3(c*19.,z*2.4))*.25; float k=n-.20-.30*u-uVe.z*1.1; if(k<0.) discard; float b=ss(.0,.10,k); vec3 V=normalize(uCam-vW); float f=1.-abs(dot(vN,V)); float al=(.30+.55*b)*ss(0.,.06,u)*ss(1.,.72,u)*(.45+.55*f); vec3 co=mix(vec3(.62,.60,.60),vec3(1.,.985,.95),b); o=vec4(co*al,al); }
