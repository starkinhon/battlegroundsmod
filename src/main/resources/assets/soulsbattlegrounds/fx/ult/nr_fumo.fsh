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
uniform int uPal; vec3 cMi(){ return uPal==1?vec3(1.42,1.52,1.52):uPal==2?vec3(1.55,1.38,.85):uPal==3?vec3(.98,.92,.82):vec3(1.36,1.52,1.62); } vec3 cCo(){ return uPal==1?vec3(.55,.90,1.02):uPal==2?vec3(1.0,.56,.10):uPal==3?vec3(.80,.70,.57):vec3(.22,.68,1.04); } vec3 cFu(){ return uPal==1?vec3(.16,.50,.82):uPal==2?vec3(.62,.24,.02):uPal==3?vec3(.50,.41,.32):vec3(.03,.30,.92); }
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
float cr(float n,float k,float e){ return pot(clamp(1.-abs(n)*k,0.,1.),e); }
float noi(){ return uPal==3?mix(1.,.42,(1.-uDia)):1.; }
in vec3 vN,vW,vO; flat in vec3 vI; out vec4 o; void main(){ if(!gl_FrontFacing) discard; float k=vI.x, s=vI.y; vec3 n=normalize(vN), vi=normalize(uCam-vW); float d=length(uCam-vW); if(d<.9) discard; float nz=gn(vec3(vO.x*2.,vO.y*1.3-k*1.6,vO.z*2.)+s*1.7)*.8+gn(vO*4.6+s-vec3(0.,k*2.,0.))*.35; float co=ss(.30,1.,k)*1.75-.92; float e=nz-co; if(e<0.) discard; float bo=abs(dot(n,vi)); float l=dot(n,normalize(vec3(-.42,.82,-.38)))*.5+.5+nz*.08; vec3 c=mix(vec3(.66,.71,.80),vec3(.86,.895,.94),ss(.22,.50,l)); c=mix(c,vec3(1.,1.005,1.01),ss(.52,.80,l)); c=mix(c,vec3(1.03),ss(.5,.0,bo)*.55); c*=mix(vec3(1.),vec3(.30,.36,.54),(1.-uDia)); vec3 lb=uBola-vW; c+=uCorL*uLuz*max(dot(n,normalize(lb)),0.)/(1.+dot(lb,lb)/(uAlc*uAlc)*4.)*.5; o=vec4(c,1.); }
