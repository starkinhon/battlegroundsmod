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
uniform vec4 uX; in vec2 vP; out vec4 o; void main(){ float r=length(vP), a=atan(vP.y,vP.x); float ab=uX.x, n=gn(vec3(vP*4.,uX.y))*.03; float aro=exp(-quad((r-.46+n)*46.))+.5*exp(-quad((r-.55-n)*70.)); float i=floor(a*3.5+.5), h=h1(vec3(i,2.,5.)), da=abs(a*3.5-i); float ra=ss(.16,.0,da*(.7+r))*ss(.47,.50,r)*ss(.60+.38*h,.52,r); float l=(aro+ra*.75)*ss(ab*1.1,ab*1.1-.1,abs(a)/3.1416)*uX.z+exp(-r*5.)*.10*uX.z*ab; if(l<.004) discard; o=vec4(mix(vec3(.95,.66,.88),vec3(1.7,1.62,1.66),min(l,1.))*l,l*.35); }
