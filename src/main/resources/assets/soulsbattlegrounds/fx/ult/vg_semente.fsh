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
uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.12,.16,h)); k=mix(k,c,ss(.32,.36,h)); k=mix(k,d,ss(.55,.60,h)); return mix(k,e,ss(.80,.86,h)); }
vec3 pinta(float h){ if(uPal==1) return cinco(vec3(.06,.32,1.0),vec3(.14,.52,1.12),vec3(.22,.72,1.22),vec3(.50,.96,1.34),vec3(1.45,1.62,1.70),h*.92); if(uPal==2) return cinco(vec3(.24,.02,.42),vec3(.48,.07,.80),vec3(.74,.22,1.03),vec3(.96,.58,1.09),vec3(1.12,1.03,1.15),h); return cinco(vec3(.80,.36,.01),vec3(1.0,.60,.03),vec3(1.05,.82,.10),vec3(1.10,1.0,.44),vec3(1.15,1.13,.92),h); }
vec3 en(float h){ vec3 a,b,c; if(uPal==1){ a=vec3(.08,.38,1.10); b=vec3(.16,.62,1.20); c=vec3(.42,.92,1.32); h*=.92; } else if(uPal==2){ a=vec3(.38,.0,.92); b=vec3(.68,.06,1.25); c=vec3(1.0,.40,1.42); } else { a=vec3(1.0,.50,.0); b=vec3(1.10,.80,.0); c=vec3(1.16,1.02,.12); } vec3 k=mix(a,b,ss(0.,.38,h)); k=mix(k,c,ss(.32,.66,h)); return mix(k,uPal==0?vec3(1.50,1.44,.88):uPal==1?vec3(1.60,1.75,1.80):vec3(1.75,1.75,1.70),ss(.74,1.06,h)); }
float atra(vec3 n, vec3 w, vec3 e, float ponta){ vec3 rd=normalize(w-uCam), q=rd-e*dot(rd,e), m=normalize(n-e*dot(n,e)+1e-5); float a=abs(dot(m,q/max(length(q),1e-4))); return mix(a,max(a*.6,abs(dot(normalize(n),rd))),ponta); }
// distância entre a linha do olhar e o eixo A-B do corpo (x) e onde no eixo (y): o clarão sai dela, então some macio de qualquer lado, sem beirada
vec2 eixoLonge(vec3 w, vec3 A, vec3 B){ vec3 rd=normalize(w-uCam), u=B-A, q=uCam-A; float a=dot(u,u), b=dot(u,rd), d=dot(u,q), e=dot(rd,q), D=max(a-b*b,1e-5), s=clamp((d-b*e)/D,0.,1.); float t=max(b*s-e,0.); return vec2(length(q+rd*t-u*s),s); }
in vec3 vQ,vN,vW; flat in float vS; flat in vec3 vEi; flat in vec4 vP; uniform float uHa; out vec4 o; void main(){ if(uHa>.5&&!gl_FrontFacing) discard; float nv=atra(vN,vW,vEi,ss(.3,0.,vQ.z)), n=gn(vec3(vQ.xy*1.8,vQ.z*4.-uT*9.+vS*30.)); if(uHa>.5){ vec2 q=eixoLonge(vW,vP.xyz-vEi*vP.w*2.6,vP.xyz); float x=max(1.-q.x/(vP.w*(1.3+1.4*q.y)),0.), k=(x*x*.55+pot(x,5.)*.5)*(.35+.65*q.y); o=vec4(en(.08+.45*x*x)*k,k*.4); return; } if(n+1.05<vQ.z*1.25) discard; float al=mix(1.,.55,vQ.z); o=vec4(en(.26+.46*nv+.42*pot(nv,4.)-.55*vQ.z+n*.35),1.)*al; }
