#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme,uPele;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform vec4 uL1,uL2; uniform float uMorre; in vec3 vD,vN,vW; flat in vec2 vS; out vec4 o; void main(){ if(!gl_FrontFacing) discard; float n=abs(gn(vD*1.9+vS.x))*2.+abs(gn(vD*4.4+vS.x))*.5; if(n<(1.-vS.y)*1.5-.05) discard; vec3 nn=normalize(vN); float l=dot(nn,normalize(vec3(-.55,.75,-.3)))*.5+.5+gn(vD*5.+vS.x)*.14; vec3 c=mix(vec3(.10,.11,.16),vec3(.20,.22,.29),ss(.34,.40,l)); c=mix(c,vec3(.36,.39,.48),ss(.62,.68,l)); c=mix(c,vec3(.54,.58,.68),ss(.86,.92,l)); c*=mix(1.,.40,(1.-uDia)); for(int i=0;i<2;i++){ vec4 L=i==0?uL1:uL2; vec3 q=L.xyz-vW; float d=length(q), f=L.w/(1.+d*d*.10)*(.55+.45*dot(nn,q/max(d,.01))); f*=.75+.7*gn(vW*.55+vS.x); c+=vec3(.30,.62,1.25)*max(f,0.)+vec3(.7,.75,.6)*pot(max(f,0.),3.)*.35; } o=vec4(c,1.); }
