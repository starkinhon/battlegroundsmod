#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
uniform vec3 uB;uniform vec3 uD;uniform vec4 uF;uniform vec4 uH;
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 noite(vec3 c){ return c*mix(vec3(1.),vec3(.40,.52,.80),(1.-uDia)*.85); }
vec3 nevec(vec3 n,float s){ float l=clamp(.5+.55*dot(n,SOLD)+s,0.,1.); return noite(mix(vec3(.60,.76,.94),vec3(1.,1.,1.),ss(.10,.72,l))); }
in vec3 vQ,vN,vW; in float vH; out vec4 o; vec3 W; vec4 pinta(float u,float a,float h,float rim,vec3 n){ float s=mix(uF.y,uF.x,u); float f=gn(vec3(s*.8,h*2.6,vQ.z*9.))+.6*gn(vec3(s*1.6,h*7.,vQ.z*3.)); float be=1.-abs(h); float al=ss(.02,.45,be*.8+f*.75)*ss(0.,.05,u)*ss(1.,.93,u)*uH.w; vec3 c=nevec(n,.15+f*.4)+vec3(.12,.30,.42)*ss(.35,.0,be)*.8; return vec4(c,al*(.62+.35*ss(.2,.7,be))); }void main(){ W=vW; vec3 n=normalize(vN), d=normalize(uCam-vW); float f=dot(n,d); if(f<0.) n=-n; float rim=1.-abs(f); vec4 c=pinta(vQ.x,vQ.y,vH,rim,n); c.a*=ss(.25,1.1,length(uCam-vW)); if(c.a<.01) discard; o=vec4(c.rgb*c.a,c.a*1.00); }
