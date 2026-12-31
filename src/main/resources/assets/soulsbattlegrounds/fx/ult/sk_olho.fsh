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
uniform float uAbre,uGiro,uBri; in vec2 vQ; in vec3 vW; out vec4 o; void main(){ vec2 p=(floor(vQ*vec2(8.,16.))+.5)/vec2(8.,16.); if(p.y<.5-.5*uAbre||p.y>.5+.5*uAbre) discard; vec2 q=(p-.5)*vec2(1.,2.); float r=length(q); vec3 c=mix(vec3(1.25,.06,.05),vec3(.55,.0,.02),ss(.25,.62,r)); if(r<.15) c=vec3(.03,.0,.01); for(int i=0;i<3;i++){ float a=uGiro+float(i)*2.0944; vec2 e=vec2(cos(a),sin(a))*.36; if(length(q-e)<.13) c=vec3(.03,.0,.01); } c+=vec3(1.3,.12,.08)*uBri*(1.-.5*r); if(p.x<.36&&p.y>.74) c+=.7; o=vec4(c,1.); }
