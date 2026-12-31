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
const vec3 TINTA=vec3(.035,.032,.040), PAPEL=vec3(.96,.945,.90);
// luz da técnica: miolo branco, corpo dourado, beirada âmbar. l = 0 (beirada) a 1 (miolo)
vec3 ouro(float l){ return mix(mix(vec3(.86,.44,.08),vec3(1.22,.86,.30),ss(.0,.45,l)),vec3(1.62,1.52,1.22),ss(.5,1.,l)); }
uniform vec3 uLm; vec3 luz(vec3 p,vec3 n){ vec3 l=uBola-p; return uCorL*uLuz*(.3+.7*max(dot(n,normalize(l)),0.))/(1.+dot(l,l)/(uAlc*uAlc)*2.6); }
uniform vec4 uTe; uniform vec3 uTc,uTp; in vec3 vW,vN; in vec2 vT; out vec4 o; void main(){ float s=vT.x,v=vT.y,w=uTe.x,L=uTe.y; vec2 q=vec2(s,(v-.5)*w); float fr=gn(vec3(s*9.,v*3.,1.))*.5+gn(vec3(s*26.,v*8.,2.))*.4; float be=min(min(v,1.-v)*w,min(s,L-s))+fr*w*.10-w*.03; if(be<0.) discard; vec2 c=floor(q/uTe.z); vec2 of=vec2(h1(vec3(c,1.)),h1(vec3(c,5.)))-.5; float ra=.16+.26*h1(vec3(c,9.)); vec2 e=(q/uTe.z-c-.5-of*.5); e.x*=.8+.7*h1(vec3(c,4.)); float pi=ss(ra+.05,ra-.05,length(e))*step(uTe.w,h1(vec3(c,3.))); vec3 b=mix(uTc,uTp,pi); b*=.94+.06*sin(q.x*170.)*sin(q.y*170.); b*=mix(.72,1.,ss(0.,w*.10,be)); vec3 n=normalize(vN); if(!gl_FrontFacing) n=-n; o=vec4(b*uLm*(.70+.26*n.y+.10*n.x)+luz(vW,n)*(b*.8+.04),1.); }
