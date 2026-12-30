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
uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.10,.15,h)); k=mix(k,c,ss(.29,.34,h)); k=mix(k,d,ss(.52,.58,h)); return mix(k,e,ss(.80,.88,h)); }
vec3 pinta(float h){ if(uPal==1) return cinco(vec3(.66,.13,.03),vec3(.98,.36,.02),vec3(1.05,.66,.08),vec3(1.09,.92,.40),vec3(1.16,1.11,.96),h); if(uPal==2) return cinco(vec3(.80,.58,.06),vec3(1.,.82,.16),vec3(1.06,.98,.40),vec3(1.10,1.07,.74),vec3(1.15,1.14,1.06),h); if(uPal==3) return cinco(vec3(.24,.03,.50),vec3(.50,.08,.84),vec3(.80,.24,1.),vec3(1.02,.62,1.04),vec3(1.13,1.02,1.13),h); if(uPal==4) return cinco(vec3(.58,.62,.71),vec3(.75,.79,.87),vec3(.89,.92,.97),vec3(1.,1.02,1.05),vec3(1.1,1.1,1.1),h); if(uPal==5) return cinco(vec3(.05,.14,.86),vec3(.12,.36,1.06),vec3(.34,.68,1.12),vec3(.68,.92,1.14),vec3(1.12,1.14,1.16),h); return cinco(vec3(.88,.42,.01),vec3(1.,.67,.04),vec3(1.06,.89,.20),vec3(1.10,1.03,.56),vec3(1.16,1.14,1.02),h); }
// terra em três tons, clareada pela luz do golpe
vec3 terra(float l,vec3 w){ vec3 c=l<.34?vec3(.40,.33,.26):l<.68?vec3(.62,.53,.42):vec3(.84,.76,.63); c*=mix(vec3(1.),vec3(.30,.36,.54),(1.-uDia)); vec3 q=uBola-w; float d2=dot(q,q); return c+c*uCorL*min(uLuz,1.2)*.55/(1.+d2/(uAlc*uAlc)*3.); }
void base(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
uniform vec3 uA,uB; uniform float uRa,uQ,uSo,uFora; in vec3 vQ,vN,vW; out vec4 o; void main(){ vec3 n=normalize(vN); float z=abs(dot(n,normalize(uCam-vW))); float su=gn(vec3(vQ.yz*2.1,vQ.x*.42-uQ*10.)), fi=gn(vec3(vQ.yz*5.2,vQ.x*.8-uQ*17.)); if(uFora>1.01){ float k=su*.75+fi*.6; if(k<.26+uSo*1.2) discard; o=vec4(pinta(.05+.55*(k-.26)),1.); return; } if(uSo>.02&&su*.6+fi*.4+.75<uSo*1.7) discard; float h=.10+.50*pot(z,1.4)+su*.30+fi*.14-uSo*.5; vec3 co=pinta(clamp(h-.10,.02,.33));
 vec3 e=uB-uA, w0=uCam-uA, rd=normalize(vW-uCam); float L=max(length(e),.01); vec3 d=e/L; float b=dot(rd,d), q=dot(rd,w0), g=dot(d,w0), t=clamp((g-b*q)/max(1.-b*b,.0004),0.,max(L-.55*uRa,.01)); vec3 c=uA+d*t; float s=max(dot(c-uCam,rd),0.); t=clamp(dot(uCam+rd*s-uA,d),0.,max(L-.55*uRa,.01)); c=uA+d*t; float D=length(uCam+rd*s-c)/uRa;
 float bo=mix(.42,1.,ss(0.,2.6,t)), pul=pot(.5+.5*sin(t*2.3-uQ*46.+.8*gn(vec3(t*.5,uQ*3.,1.))),3.), rc=(.43+.07*pul+.05*gn(vec3(t*1.3-uQ*20.,uQ*5.,3.)))*bo*(1.+.45*exp(-pot((L-t-.9*uRa)/(.8*uRa),2.)));
 float vi=1.-uSo, den=ss(rc,rc*.86,D)*vi, au=exp(-max(D-rc,0.)*6.5)*vi; co=mix(co,vec3(1.16,.86,.20),au*.60); float ri=D/rc; vec3 luzC=mix(vec3(1.42,1.40,1.26),vec3(1.24,1.12,.62),ss(.35,1.,ri+.22*fi)); luzC*=1.+.22*pul; co=mix(co,luzC,den); o=vec4(co,1.); }
