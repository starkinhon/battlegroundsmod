#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme,uPele;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float atra(vec3 n, vec3 w, vec3 e, float ponta){ vec3 rd=normalize(w-uCam), q=rd-e*dot(rd,e), m=normalize(n-e*dot(n,e)+1e-5); float a=abs(dot(m,q/max(length(q),1e-4))); return mix(a,max(a*.6,abs(dot(normalize(n),rd))),ponta); }
// distância entre a linha do olhar e o eixo A-B do corpo (x) e onde no eixo (y): o clarão sai dela, então some macio de qualquer lado, sem beirada
vec2 eixoLonge(vec3 w, vec3 A, vec3 B){ vec3 rd=normalize(w-uCam), u=B-A, q=uCam-A; float a=dot(u,u), b=dot(u,rd), d=dot(u,q), e=dot(rd,q), D=max(a-b*b,1e-5), s=clamp((d-b*e)/D,0.,1.); float t=max(b*s-e,0.); return vec2(length(q+rd*t-u*s),s); }
uniform vec4 uP,uF; uniform float uK; in vec3 vW; out vec4 o; void main(){ if(gl_FrontFacing) discard; vec2 q=eixoLonge(vW,vec3(uP.x,uP.y,uF.x),vec3(uP.x,uP.z,uF.x)); float x=max(1.-q.x/(uP.w*2.2),0.), y=q.y*(uP.z-uP.y), n=gn(vec3(uK*1.7,y*.22,2.))*.5+.75; float k=(x*x*.38+pot(x,7.)*.9)*uF.y*n*ss(0.,.06,1.-q.y); o=vec4(mix(vec3(.12,.46,1.35),vec3(1.5,1.75,1.95),pot(x,5.))*k,k*.5); }
