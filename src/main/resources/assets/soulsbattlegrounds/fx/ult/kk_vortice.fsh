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
vec3 el(float h){ vec3 k=mix(vec3(.04,.17,.85),vec3(.14,.48,1.35),ss(0.,.34,h)); k=mix(k,vec3(.52,.95,1.70),ss(.30,.62,h)); return mix(k,vec3(1.75,1.85,1.95),ss(.62,.95,h)); }
uniform vec4 uO; in vec2 vP; out vec4 o; void main(){ float r=length(vP); if(r>1.) discard; float a=atan(vP.y,vP.x), lg=log(r+.04); vec2 q=vec2(cos(a+lg*2.6-uO.y),sin(a+lg*2.6-uO.y)); float n=gn(vec3(q*2.1,lg*1.3+uO.y*.35))*.8+gn(vec3(q*5.2,lg*2.6+uO.y*.6))*.5; float f=pot(clamp(n*1.25+.12,0.,1.),1.6), be=ss(1.,.45,r)*ss(.16,.30,r); float an=exp(-pot((r-.245-.02*n)*17.,2.)); float k=min(f*be*1.25+an*1.15,1.)*uO.x; float vz=ss(.255,.215,r+.012*n)*uO.x; vec3 c=el(clamp(.30+.75*f*be+.75*an,0.,1.05)); o=vec4(c*k*(1.-vz),max(k*.55*(1.-vz),vz)); }
