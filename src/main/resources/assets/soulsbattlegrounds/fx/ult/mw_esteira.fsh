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
uniform vec3 uA,uB; uniform vec4 uE; uniform float uK; in vec2 vQ; in vec3 vW; out vec4 o; void main(){ float L=length(uB-uA), s=vQ.x, y=abs(vQ.y), sg=sign(vQ.y); float q=uK-uE.x-max(s,0.)/uE.y; if(q<0.) discard; float k=q/uE.z; vec3 c=vec3(0.); float al=0.; float bo=ss(-.5,.7,s)*ss(L+.55,L-.4,s);
 if(k<1.){ float X=.10+1.75*(1.-exp(-q*4.2))+.10*gn(vec3(s*1.1,sg*3.,q*2.)), d=y-X; float w=.030+.10*k; float n=gn(vec3(s*2.4,y*3.,q*3.))*.5+gn(vec3(s*6.,y*7.,2.))*.3; float cr=exp(-d*d/(w*w))*ss(-.35,.35,n+.45-k*.9); float rs=pot(max(1.-abs(gn(vec3(s*.7-q*2.,y*4.2+sg*5.,q)))*1.35,0.),7.)*ss(X,X-.7,y)*ss(0.,.5,y+.2)*(1.-k); float v2=(1.-k)*(1.-k)*bo; c+=(ag(.74-.3*k)*cr*.95+ag(.34)*rs*.42+ag(.30)*exp(-max(d,0.)*5.)*ss(0.,.1,d+.1)*.16)*v2; al=max(cr*.35,ss(X,X-.25,y)*.30)*v2; }
 // o corte que fica no chão: fresta em agulha, funda no meio, com luz só nas bordas
 if(uE.w>.01){ float u=clamp(s/L,0.,1.), t=uK-uE.x, ab=ss(0.,.12,q), fe=ss(1.7,2.6,t); float W=.085*pot(max(sin(3.14159*u),0.),.6)*ab*(1.-fe*.9)*(1.+.35*gn(vec3(s*1.7,sg*2.,4.)))*step(0.,s)*step(s,L), pw=max(fwidth(y),.004); float de=ss(W+pw,W-pw,y)*step(.002,W); float bd=exp(-abs(y-W)*mix(26.,60.,ss(.3,1.5,q)))*step(.002,W), ca=exp(-q*1.7)*(1.-fe); c=mix(c,vec3(.006,.016,.035)+ag(.40)*(.40*exp(-q*2.2)+.05)*(1.-y/max(W,.003)),de); al=max(al,de*(1.-fe)); c+=ag(.60+.5*ca)*bd*(.16+1.0*ca)*(1.-fe)*bo; }
 if(al+c.b<.004) discard; o=vec4(c,al); }
