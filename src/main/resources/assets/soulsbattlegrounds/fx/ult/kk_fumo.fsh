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
vec3 el(float h){ vec3 k=mix(vec3(.04,.17,.85),vec3(.14,.48,1.35),ss(0.,.34,h)); k=mix(k,vec3(.52,.95,1.70),ss(.30,.62,h)); return mix(k,vec3(1.75,1.85,1.95),ss(.62,.95,h)); }
uniform vec3 uCla,uTer; in vec3 vN,vW,vO; flat in vec4 vI; out vec4 o; void main(){ if(!gl_FrontFacing) discard; float k=vI.x, s=vI.y; vec3 rd=normalize(vW-uCam); float nv=abs(dot(normalize(vN),rd)); float n=gn(vO*2.3+s+vec3(0.,-k*2.,0.))*.75+gn(vO*5.6+s+k*1.5)*.42; float a=ss(.12,.80,nv+n*.42-.10)*ss(1.05,.25,k+.35-n*.55-nv*.3)*ss(0.,.05,k); a*=mix(.62,.92,vI.z)*ss(.4,1.6,length(uCam-vW)); if(a<.01) discard; float l=ss(-.75,.85,vN.y*.75-vN.x*.35+n*.7); vec3 c=mix(uTer,uCla,l)*mix(1.,.40,(1.-uDia)); vec3 q=uBola-vW; float f=uLuz/(1.+dot(q,q)/(uAlc*uAlc)*3.); c+=uCorL*f*(.30+.40*max(dot(normalize(vN),normalize(q)),0.)); o=vec4(c*a,a); }
