#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Death Saucer: a thin blade with hooked teeth, the ki turning inside (from forja/freeza-sub-remake by mod/extrair-freeza-sub.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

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
uniform mat4 modelMatrix;
uniform float uGi; out vec3 vL,vW,vN; void main(){ float r=position.x, a=position.y, l=position.z; float N=18., q=a/6.28318*N, i=mod(floor(q),N), f=fract(q); float den=(.10+.10*h1(vec3(i,3.,7.)))*pot(f,1.7)*(1.-ss(.86,1.,f)); float R=r*(1.+den*ss(.72,1.,r)); float esp=l*.085*pot(max(1.-r*r,0.),.55)*(1.+.12*gn(vec3(r*4.,a*2.,uGi*.1))); float b=a-uGi+.30*den*ss(.8,1.,r); vec3 p=vec3(cos(b)*R,esp,sin(b)*R); vL=vec3(r,a,l); vec4 w=modelMatrix*vec4(p,1.); vW=w.xyz; vN=normalize(mat3(modelMatrix)*vec3(cos(b)*r*.5,l,sin(b)*r*.5)); gl_Position=projectionMatrix*viewMatrix*w; }
