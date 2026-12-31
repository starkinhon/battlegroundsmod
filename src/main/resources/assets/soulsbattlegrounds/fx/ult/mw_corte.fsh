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
uniform vec4 uW,uX; uniform float uK; in vec2 vQ; in vec3 vW; out vec4 o; void main(){ float x=vQ.x, y=abs(vQ.y), ch=ss(uX.x*2.-1.+.02,uX.x*2.-1.-.02,x); float u=1.-x*x; float pw=max(fwidth(vQ.y),.001); float W=(uW.x*.115*pot(max(1.-abs(x*1.9),0.),.75)*(1.+.25*gn(vec3(x*5.,uW.w,2.))))*(1.-uW.y); float fio=ss(pw*1.5+.0045*u,0.,y)*pot(max(u,0.),1.6)*(1.-uW.y)*ch*(.75+uW.z); float de=ss(W+pw,W-pw,y)*step(.004,W); float ha=exp(-max(y-W,0.)*mix(30.,11.,uW.z))*pot(max(u,0.),2.)*(1.-uW.y)*ch; float n=gn(vec3(x*3.,y*5.-uK*1.6,uW.w))*.5; vec3 c=ag(1.0)*fio+ag(.95+n*.3)*de*1.1+ag(.38)*ha*(.22+.75*uW.z+.35*step(.004,W)); float al=max(max(fio*.9,de),ha*.12); if(al<.003) discard; o=vec4(c,al); }
