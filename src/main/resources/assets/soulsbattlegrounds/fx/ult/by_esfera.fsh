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
uniform float uBri,uBra; in vec2 vP; in vec3 vN,vW; flat in vec4 vS; flat in float vL; out vec4 o; void main(){ float u=vP.x*.5+.5, y=vP.y+(vS.x-.5)*.35*u*u; float w=.94*pot(max(sin(3.14159*pot(u,.55+.35*vS.y)*.93),0.),.75), t=1.-(.10+.20*vS.w)*exp(-quad(y*(3.6+3.*vS.z))); float d=min(w-abs(y),(t-u)*1.6); if(d<0.) discard;
 vec3 n=normalize(vN), V=normalize(uCam-vW); if(dot(n,V)<0.) n=-n; float di=dot(n,SOL)*.5+.5, fo=1.-ss(6.,26.,length(uCam-vW)); vec3 c=mix(vec3(.86,.26,.47),vec3(1.,.74,.86),clamp(u*.75+.35*vS.x+.10,0.,1.)); c=mix(c,vec3(.95,.92,.99)*(.8+.2*u),uBra); c*=.56+.50*di; c=mix(c,vec3(.62,.12,.32)*(.6+.5*di),clamp(-vL,0.,.85)*(1.-uBra)); c=mix(c,c*vec3(.66,.42,.62),ss(.55,.0,u)*.55);
 c*=mix(vec3(1.),vec3(.50,.46,.66),(1.-uDia)); vec3 r=reflect(-V,n); float g=pot(max(dot(r,SOL),0.),26.)+.5*pot(max(dot(r,normalize(vec3(.5,.75,.42))),0.),40.); g*=1.+min(vL,0.); float fio=ss(.17,.03,d)*ss(.03,.4,u);
 c+=vec3(1.75,1.45,1.6)*g*(1.+.5*uBri)+vec3(.95,.72,.84)*fio*(.34*fo+.03)*(1.+min(vL,0.)*.8)+sak(.55)*(max(vL,0.)+uBri*.07); o=vec4(c,1.); }
