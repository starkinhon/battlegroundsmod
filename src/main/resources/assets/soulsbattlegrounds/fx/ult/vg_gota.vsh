#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Drops of ki, thrown or drawn in (from forja/vegeta-remake by mod/extrair-vegeta.js: change the page, not this file).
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
uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.12,.16,h)); k=mix(k,c,ss(.32,.36,h)); k=mix(k,d,ss(.55,.60,h)); return mix(k,e,ss(.80,.86,h)); }
vec3 pinta(float h){ if(uPal==1) return cinco(vec3(.06,.32,1.0),vec3(.14,.52,1.12),vec3(.22,.72,1.22),vec3(.50,.96,1.34),vec3(1.45,1.62,1.70),h*.92); if(uPal==2) return cinco(vec3(.24,.02,.42),vec3(.48,.07,.80),vec3(.74,.22,1.03),vec3(.96,.58,1.09),vec3(1.12,1.03,1.15),h); return cinco(vec3(.80,.36,.01),vec3(1.0,.60,.03),vec3(1.05,.82,.10),vec3(1.10,1.0,.44),vec3(1.15,1.13,.92),h); }
vec3 en(float h){ vec3 a,b,c; if(uPal==1){ a=vec3(.08,.38,1.10); b=vec3(.16,.62,1.20); c=vec3(.42,.92,1.32); h*=.92; } else if(uPal==2){ a=vec3(.38,.0,.92); b=vec3(.68,.06,1.25); c=vec3(1.0,.40,1.42); } else { a=vec3(1.0,.50,.0); b=vec3(1.10,.80,.0); c=vec3(1.16,1.02,.12); } vec3 k=mix(a,b,ss(0.,.38,h)); k=mix(k,c,ss(.32,.66,h)); return mix(k,uPal==0?vec3(1.50,1.44,.88):uPal==1?vec3(1.60,1.75,1.80):vec3(1.75,1.75,1.70),ss(.74,1.06,h)); }
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
in vec4 iA,iB,iC; uniform float uK,uCai,uSuga; uniform vec3 uAlvo; out vec3 vQ; flat out vec2 vS;
vec3 onde(float q,float k){ if(uSuga>.5){ vec3 d=iA.xyz; float e=k*k*(1.7-.7*k), a=iB.x*(1.-e)*(1.-e)*-1.+iB.x; float ca=cos(a), sa=sin(a); vec3 n=normalize(iB.yzw*1e-3+vec3(gn(d*9.),1.,gn(d*9.+4.))); d=d*ca+cross(n,d)*sa+n*dot(n,d)*(1.-ca); return uAlvo+d*(1.-e); } float f=1.-exp(-q*1.6); return iA.xyz+iB.xyz*f/1.6+vec3(0.,-uCai*q*q*.5,0.); }
void main(){ float q=uK-iC.x, k=q/iC.y, s=h1(iA.xyz+iC.xyx*7.); vS=vec2(k,s); vQ=vec3(0.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 p=onde(q,k), t=onde(q+.012,min(k+.012/iC.y,1.))-p; float ve=length(t)/.012; t=ve>.02?normalize(t):vec3(0.,1.,0.); vec3 x,z; eixos(t,x,z); float u=position.x, a=position.y; float g=iC.z*(uSuga>.5?ss(0.,.25,k)*ss(1.,.82,k):ss(0.,.05,k)*(1.-k*k)); float L=g*(1.6+min(ve*iC.w,9.)); float r=g*sqrt(max(sin(3.14159*pot(u,.42)),0.))*(1.-.45*u); r*=1.+.35*gn(vec3(cos(a),sin(a),u*3.)+s*30.); p+=(x*cos(a)+z*sin(a))*r-t*L*(u-.12); vQ=vec3(u,cos(a),sin(a)); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
