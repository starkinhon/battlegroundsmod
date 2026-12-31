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
const vec3 TINTA=vec3(.035,.032,.040), PAPEL=vec3(.96,.945,.90);
// luz da técnica: miolo branco, corpo dourado, beirada âmbar. l = 0 (beirada) a 1 (miolo)
vec3 ouro(float l){ return mix(mix(vec3(.86,.44,.08),vec3(1.22,.86,.30),ss(.0,.45,l)),vec3(1.62,1.52,1.22),ss(.5,1.,l)); }
in vec2 vP; flat in vec4 vI; in vec3 vW; out vec4 o; void main(){ float sd=vI.z*31.,g=gn(vec3(vP.x*1.6,vP.y*3.,sd)),fi=gn(vec3(vP.x*1.1,vP.y*14.,sd+4.)); float x=vP.x,y=vP.y; float d=max(abs(y+g*.10)-.17-.07*g,abs(x+.25*y*sin(sd))-.86-.16*fi); float tx=.62*sin(sd*1.7); d=min(d,max(abs(x-tx+y*.12)-.10-.03*g,abs(y-.06)-.72-.1*fi)); float px=fwidth(d)+1e-4,t=ss(px,-px,d),pa=ss(px,-px,d-.10)*(1.-t); vec3 c; float a; if(vI.x>.5){ c=ouro(.45+.55*ss(0.,-.12,d)); a=t; vec3 h=ouro(.2)*exp(-max(d,0.)*5.)*.4*(1.-a)*ss(1.1,.8,max(abs(x),abs(y))); if(a+h.r<.01) discard; o=vec4(c*a+h,a); } else { a=max(t,pa*.9); if(a<.02) discard; c=mix(PAPEL,TINTA*(1.+fi),t/a); o=vec4(c*a*mix(1.,.8,(1.-uDia)),a); } }
