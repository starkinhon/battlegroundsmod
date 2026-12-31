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

// rosa dele: sombra de vinho, cerejeira, claro, branco que acende
vec3 sak(float h){ vec3 k=mix(vec3(.30,.03,.13),vec3(.96,.30,.55),ss(0.,.36,h)); k=mix(k,vec3(1.16,.70,.88),ss(.32,.66,h)); return mix(k,vec3(1.75,1.58,1.68),ss(.66,1.05,h)); }
// o kido: azul fundo, azul gelo, branco
vec3 kid(float h){ vec3 k=mix(vec3(.03,.09,.36),vec3(.30,.56,1.15),ss(0.,.4,h)); return mix(k,vec3(1.70,1.80,1.95),ss(.4,1.,h)); }
const vec3 SOL=vec3(-.654,.654,-.369);
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
float quad(float x){ return x*x; }
uniform vec4 uA4; uniform float uK; in vec3 vQ,vW,vN; flat in vec2 vI; out vec4 o; void main(){ float u=vQ.x,y=vQ.y,L=vQ.z,s=vI.x*30.; float ba=gn(vec3(u*L*2.2-abs(y)*1.6,y*2.,s))*.5+gn(vec3(u*L*7.-abs(y)*4.5,y*3.,s+3.))*.5; float fen=ss(.10,.0,abs(fract(u*L*1.7-abs(y)*.55+s)-.5)-.02)*step(.62,h1(vec3(floor(u*L*1.7-abs(y)*.55+s),s,1.)))*ss(.35,.9,abs(y)); float k=1.-abs(y)*.95+ba*.22-fen*.9-.5*ss(.90,1.,u); k-=max(uA4.z*2.1-(1.-u)*.7-.3*ba,0.); if(k<0.) discard; float ra=ss(.085,.0,abs(y)); float l=.30+.16*ss(.0,.6,k)+.34*ba+.42*ra*(1.-u*.5)+.24*u*u; l+=.07; vec3 c=mix(vec3(.70,.50,.72),vec3(.97,.90,.99),ss(.12,.46,l)); c=mix(c,vec3(1.45,1.38,1.46),ss(.55,1.02,l)); c=mix(c,vec3(.90,.55,.76),ss(.5,1.,abs(y))*.42); float a=ss(0.,.12,k)*(.74-.16*u)*uA4.w; o=vec4(c*a,a*.92); }
