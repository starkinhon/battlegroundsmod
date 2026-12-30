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
uniform int uPal; vec3 rampa(vec3 a,vec3 b,vec3 c,vec3 d,float h){ vec3 k=mix(a,b,ss(.02,.30,h)); k=mix(k,c,ss(.30,.58,h)); return mix(k,d,ss(.62,.96,h)); }
vec3 ki(float h){ if(uPal==1) return rampa(vec3(.10,.02,.24),vec3(.34,.09,.80),vec3(.72,.42,1.06),vec3(1.12,1.02,1.2),h); if(uPal==2) return rampa(vec3(.30,.045,.0),vec3(.70,.17,.0),vec3(.96,.50,.0),vec3(1.0,.86,.20),h); return rampa(vec3(.20,.015,.26),vec3(.72,.05,.60),vec3(1.04,.32,.82),vec3(1.24,1.10,1.18),h); }
vec3 h3(vec3 p){ return vec3(h1(p),h1(p+17.3),h1(p+41.7)); }
// grãos: distância até a beirada da célula (0 = na beirada) e o número da célula
vec2 grao3(vec3 p){ vec3 b=floor(p-.5), f=p-b; float a=9., c=9., id=0.; for(int k=0;k<8;k++){ vec3 g=vec3(float(k&1),float((k>>1)&1),float((k>>2)&1)); vec3 o=.5+(h3(b+g)-.5)*.78; float d=length(g+o-f); if(d<a){ c=a; a=d; id=h1(b+g+3.3); } else if(d<c) c=d; } return vec2(c-a,id); }
void eixos(vec3 d, out vec3 x, out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
const vec4 FORA=vec4(2.,2.,2.,1.);
uniform float uF,uDen; in vec3 vO,vW,vN; out vec4 o; void main(){ if(gl_FrontFacing==(uDen<-.5)) discard; if(uDen>-.5){ if(uDen<.01) discard; float a=abs(gn(vO*4.2+2.))+.35*abs(gn(vO*11.)), w=.02+.42*uDen*uDen; float k=ss(w,w*.35,a), g=ss(w*3.5+.08,w,a)*uDen; if(k+g<.03) discard; o=vec4(ki(.55+.6*k)*max(k,g*.8),max(k,g*.8)); return; } float n=gn(vW*vec3(3.4,2.,3.4)+vec3(0.,-uT*3.4,0.))*.9+gn(vW*7.5+vec3(uT,-uT*5.,0.))*.5; float a=ss(-.25,.12,n+uF*.62-.42)*uF; if(a<.03) discard; o=vec4(ki(.46+.55*n)*a,a); }
