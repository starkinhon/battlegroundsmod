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

uniform float uPal;
// energia do Todo: azul fundo na beirada, ciano, e branco que passa de 1 no miolo (é o que brilha). uPal 1 = Black Flash: preto por dentro, vermelho na beirada
vec3 azulao(float h){ vec3 k=mix(vec3(.02,.20,.52),vec3(.05,.62,.98),ss(.06,.34,h)); k=mix(k,vec3(.62,1.45,1.75),ss(.34,.62,h)); return mix(k,vec3(2.5,2.7,2.8),ss(.62,.98,h)); }
vec3 negro(float h){ vec3 k=mix(vec3(.42,0.,.02),vec3(1.55,.05,.10),ss(.04,.24,h)); k=mix(k,vec3(2.2,.75,.80),ss(.26,.36,h)); return mix(k,vec3(.02,0.,.008),ss(.38,.50,h)); }
vec3 en(float h){ return uPal>.5?negro(h):azulao(h); }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
uniform vec3 uA,uB,uC; uniform float uQ,uSe,uMo,uFo,uHa; uniform vec3 uPuxa;
in vec3 vN,vW,vO; in float vS; out vec4 o; void main(){ float f=abs(dot(normalize(vN),normalize(uCam-vW))), n=gn(vec3(vO.x*5.,vO.y*1.3-uT*7.,vO.z*5.)+uSe), m=gn(vO*3.2+uSe+vec3(0.,uT*2.,0.)); float a,h;
 if(uMo<.5){ h=.30+.42*f*f+.50*n+.15*m; if(uHa>.5){ a=pot(f,1.7)*.55*ss(1.,.7,uQ); h=.18+.25*f; } a=ss(.0,.42,f+.25*n+.10)*ss(1.,.80,uQ+.10*n); }
 else if(uMo<1.5){ float r=1.-f; a=(ss(.42,.86,r)*.95+.13)*ss(-.1,.18,m+.62-uQ*1.25); h=.16+.62*r+.25*n; }
 else { float st=gn(vec3(vO.xy*4.6,uSe+dot(vW,vec3(.13))-uT*3.)); h=.86-.72*vS+.45*st; a=ss(.02,.35,vS)*ss(1.05,.35,vS+.45*st)*(.35+.65*f); }
 a*=uFo; if(a<.01) discard; a*=ss(.2,.9,length(uCam-vW)); o=vec4(en(h)*a,a*.84); }
