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

// azul dela: fundo, água, claro, branco que acende
vec3 ag(float h){ vec3 k=mix(vec3(.02,.12,.42),vec3(.12,.50,1.02),ss(0.,.36,h)); k=mix(k,vec3(.50,.98,1.30),ss(.32,.68,h)); return mix(k,vec3(1.55,1.80,1.95),ss(.70,1.05,h)); }
float meio(vec3 n, vec3 w, vec3 e){ vec3 rd=normalize(w-uCam), q=rd-e*dot(rd,e), m=normalize(n-e*dot(n,e)+1e-5); return abs(dot(m,q/max(length(q),1e-4))); }
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
uniform vec4 uTa,uTb; uniform float uK; in vec3 vQ,vW; out vec4 o; void main(){ float s=vQ.x, y=vQ.y, w=vQ.z, H=uTb.x, m=uTb.y; if(s>H||w<0.) discard; float L=s*uTa.y*uTa.x, sd=uTb.z; float fw=max(fwidth(y),1e-4); float n1=gn(vec3(L*.42,y*7.+sd,sd))*.72+gn(vec3(L*.9+3.,y*19.,sd+4.))*.5, n2=gn(vec3(L*1.6,y*2.,sd+8.));
 float tr=(H-s)*uTa.y*uTa.x; float ve=1.-ss(0.,1.,m*1.5-.30*ss(0.,1.,s/max(H,.01))+n2*.28-.05); if(ve<=0.) discard;
 float fio=ss(max(.055,fw*1.6),0.,y)*(1.-m*.25), co=pot(1.-y,1.25)*(.22+1.15*ss(-.12,.62,n1))*ve; float cab=exp(-tr*1.1)*(1.-ss(0.,.2,m)); vec3 c=ag(1.05)*fio*ve*1.05+ag(.34+.42*(1.-y)*ss(.1,.8,n1)+.25*cab)*co*(1.15+.7*cab); float al=max(fio*ve*.95,co*.42); o=vec4(c,al); }
