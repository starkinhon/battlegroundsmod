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
in vec4 vQ; in vec3 vN,vW; flat in vec3 vI; out vec4 o; void main(){ vec3 V=normalize(uCam-vW); float f=abs(dot(normalize(vN),V)),s=vQ.x,k=vI.y; if(vI.z>.5){ float a=pot(f,2.6)*(1.-abs(s))*pot(1.-k,1.5); o=vec4(ouro(.18+.3*step(0.,s))*a*.62,0.); return; } float n=gn(vec3(s*vQ.w*1.3+vI.x,vQ.y*1.4,k*3.))*.7+gn(vec3(s*vQ.w*3.4,vQ.y*3.,vI.x+5.))*.4; float nu=ss(.30,.72,f+n*.22+k*.25), li=f+n*.34-.10-k*.5; if(li<0.) discard; vec3 c=ouro(s>0.?.40+.6*nu:.72+.28*nu); float ti=(1.-nu)*ss(.06,-.02,s+n*.05)*ss(.75,.2,k); c=mix(c,TINTA,ti*.94); float a=ss(0.,.10,li)*ss(1.,.7,k); o=vec4(c*a,a*mix(.55,1.,max(ti,nu))); }
