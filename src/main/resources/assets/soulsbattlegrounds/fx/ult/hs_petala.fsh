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
vec3 vapor(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.50,.57,.67),vec3(.80,.86,.92),ss(.05,.5,s)),vec3(1.03,1.03,1.01),ss(.5,.95,s)); }
vec3 terra(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.33,.27,.21),vec3(.68,.59,.47),ss(.05,.5,s)),vec3(.98,.93,.82),ss(.5,1.,s)); }

vec3 ilumina(vec3 b, vec3 wp, vec3 n, float face, float ao, float s){ vec3 amb=mix(mix(vec3(1.),vec3(.25,.31,.50)*1.15,(1.-uDia)),uAmb*mix(1.,.55,(1.-uDia)),uDark); b=mix(b,vec3(dot(b,vec3(.3,.55,.15))),max(uDes*uDark,.35*(1.-uDia))); vec3 c=b*face*ao*amb;
 if(uLuz>.003){ vec3 L=uBola-wp; float d=max(length(L)-uBr*.7,.5), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); c+=(mix(b,vec3(dot(b,vec3(.3,.55,.15))),.5)*2.1+.055)*uCorL*f*(max(dot(n,normalize(L)),0.)*.85+.15); } return c; }
vec3 neblina(vec3 c, vec3 w){ float f=ss(uFog.x,uFog.y,length((w-uCam).xz)); return mix(c,mix(uFogD*mix(1.,.10,(1.-uDia)),uFogE*mix(1.,.4,(1.-uDia)),uDark),f); }
uniform float uMurcha,uAc; in vec3 vW,vN; in vec2 vU; flat in vec4 vD; out vec4 o; void main(){ vec3 N=normalize(vN), V=normalize(uCam-vW); bool den=dot(N,V)<0.; if(den) N=-N; float v=vU.y, x=abs(vU.x), sd=vD.y*37.; if(uMurcha>0.){ float n=gn(vW*1.6)*.5+.5+gn(vW*4.)*.2; if(n<uMurcha*1.4-.25-.25*(1.-v)) discard; }
 vec3 k; if(vD.x>2.5){ k=mix(vec3(.93,.70,.22),vec3(1.,.90,.44),v); k=mix(k,vec3(.80,.42,.10),ss(.86,.92,v)); } else { float ve=abs(sin((vU.x*(5.5-2.*v)+gn(vec3(vU.x*2.,v*3.,sd))*.5)*3.1416)); float veia=ss(.22,.02,ve)*(1.-ss(.85,1.,v)), man=gn(vec3(vU.x*2.4,v*2.2,sd))*.5; float g=v+man*.16;
  vec3 de=mix(vec3(1.,.90,.66),vec3(.99,.60,.46),ss(.05,.38,g)); de=mix(de,vec3(.93,.30,.25),ss(.42,.98,g)); vec3 fo=mix(vec3(.40,.28,.10),vec3(.70,.10,.11),ss(.0,.26,g)); fo=mix(fo,vec3(.90,.24,.18),ss(.5,1.05,g)); k=den?de:fo; k*=1.-.22*veia; k=mix(k,k*vec3(.80,.62,.72),ss(.72,1.,x)*.55); }
 float h=.56+.40*dot(N,normalize(vec3(-.4,.8,-.35)))+(vD.x<2.5?gn(vec3(vU.x*3.,v*5.,sd+3.))*.10:0.); h=mix(floor(clamp(h,0.,1.)*4.+.5)/4.,h,.45); k*=mix(vec3(.50,.40,.52),vec3(1.14,1.10,1.02),clamp(h,0.,1.)); float tr=pot(max(dot(-V,normalize(vec3(-.4,.5,.6))),0.),2.)*.35; k+=vec3(1.,.45,.22)*tr*(.3+.7*v)*step(vD.x,2.5); k=mix(k,vec3(.36,.24,.14),uMurcha*.8);
 vec3 r=ilumina(k,vW,N,.90,1.,1.); r+=k*uAc*(1.-v)*.9*step(.3,vD.z); o=vec4(neblina(r,vW),1.); }
