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
uniform vec3 uO;uniform vec3 uFr;uniform vec3 uCb;uniform float uCr;uniform float uSo;
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 noite(vec3 c){ return c*mix(vec3(1.),vec3(.40,.52,.80),(1.-uDia)*.85); }
vec3 pano(vec3 n,vec3 q,float dob){ float l=clamp(.54+.46*dot(n,SOLD)+dob*.42,0.,1.); vec3 c=mix(vec3(.42,.58,.84),vec3(.97,.985,1.),ss(.10,.80,l)); c=mix(c,vec3(.80,.90,1.),.35*ss(.3,-.2,dob)); return noite(c); }
bool desfaz(vec3 w,float so){ return so>0.&&gn(w*6.)*.5+gn(w*15.)*.35+.5<so*1.15; }
in vec3 vQ,vN,vW; in float vH; out vec4 o; vec3 W; vec4 pinta(float u,float a,float h,float rim,vec3 n){ if(uCr<.02) discard; if(desfaz(W,uSo)) discard; float c=vQ.z; vec3 k=pano(n,W,.25*sin(u*18.+h*2.)*(c<1.5?1.:.4)); k=mix(k,noite(vec3(.62,.82,1.)),c<4.5&&c>3.5?.42:ss(.74,.80,abs(h))*.5); return vec4(k,1.); }void main(){ W=vW; vec3 n=normalize(vN), d=normalize(uCam-vW); float f=dot(n,d); if(f<0.) n=-n; float rim=1.-abs(f); vec4 c=pinta(vQ.x,vQ.y,vH,rim,n); c.a*=ss(.25,1.1,length(uCam-vW)); if(c.a<.5) discard; o=vec4(c.rgb,1.); }
