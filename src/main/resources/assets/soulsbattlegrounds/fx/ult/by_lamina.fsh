#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }

// rosa dele: sombra de vinho, cerejeira, claro, branco que acende
vec3 sak(float h){ vec3 k=mix(vec3(.30,.03,.13),vec3(.96,.30,.55),ss(0.,.36,h)); k=mix(k,vec3(1.16,.70,.88),ss(.32,.66,h)); return mix(k,vec3(1.75,1.58,1.68),ss(.66,1.05,h)); }
// o kido: azul fundo, azul gelo, branco
vec3 kid(float h){ vec3 k=mix(vec3(.03,.09,.36),vec3(.30,.56,1.15),ss(0.,.4,h)); return mix(k,vec3(1.70,1.80,1.95),ss(.4,1.,h)); }
const vec3 SOL=vec3(-.654,.654,-.369);
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
float quad(float x){ return x*x; }
uniform vec4 uL; flat in float vCh; in vec3 vN,vW; in vec4 vQ; out vec4 o; void main(){ float u=vQ.x, x=vQ.y, sd=vQ.z*40.; float n1=gn(vec3(u*13.+sd,x*2.4,sd))*.6+gn(vec3(u*34.,x*6.,sd))*.4; float fr=1.12-uL.y*1.42+n1*.22, de=fr-u; if(uL.y>.001&&de<0.) discard; vec3 n=normalize(vN), V=normalize(uCam-vW); if(dot(n,V)<0.) n=-n; vec3 r=reflect(-V,n); float ry=r.y+.10*gn(vec3(u*7.,sd,x*2.));
 vec3 am=mix(vec3(.20,.21,.24),vec3(.66,.74,.90),ss(-.25,.35,ry)); am=mix(am,vec3(1.02,1.0,1.04),ss(.35,.8,ry)); float hm=.27+.035*sin(u*70.+sd+2.4*sin(u*23.+sd))+.03*sin(u*31.+sd*2.)+.03*n1; vec3 aco=mix(am*vec3(.93,.92,.98),mix(am,vec3(.98,.95,.98),.55),ss(hm+.05,hm-.05,x)); aco*=mix(1.,.72,ss(.60,.66,x)); aco*=mix(vec3(1.),vec3(.30,.32,.46),(1.-uDia)); aco+=vec3(1.35,1.2,1.3)*(pot(max(dot(r,SOL),0.),20.)*.9+ss(.10,.0,x)*.32);
 float y=vW.y-vCh; float su=exp(-abs(y-uL.z*8.)*.9)*ss(0.,.15,uL.z)*ss(1.15,.8,uL.z); float pe=exp(-max(y,0.)*2.2); vec3 c=aco+sak(.45)*(pe*.42*uL.w+su*.75)*(.55+.6*ss(.75,.2,x)); if(uL.y>.001){ float b=ss(.16,0.,de); c=mix(c,sak(.55+.5*ss(.05,0.,de)),b); } o=vec4(c,1.); }
