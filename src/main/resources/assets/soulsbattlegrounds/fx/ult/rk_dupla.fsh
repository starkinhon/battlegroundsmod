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
uniform vec3 uA;uniform vec3 uD;uniform vec4 uF;
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 azulf(float q){ q=clamp(q,0.,1.); vec3 c=mix(vec3(.02,.09,.50),vec3(.06,.34,1.05),ss(.0,.35,q)); c=mix(c,vec3(.20,.68,1.18),ss(.34,.80,q)); return mix(c,vec3(1.0,1.2,1.32),ss(.80,1.05,q)*.9); }
in vec3 vQ,vN,vW; in float vH; out vec4 o; vec3 W; vec4 pinta(float u,float a,float h,float rim,vec3 n){ float s=mix(uF.y,uF.x,u); float f=gn(vec3(cos(a)*1.7,sin(a)*1.7,s*1.1-uT*8.+vQ.z*4.))+.55*gn(vec3(cos(a)*4.,sin(a)*4.,s*2.6-uT*13.)); float q=.22+.60*pot(1.-rim,1.2)+f*.70-(1.-u)*.42; if(q<.10) discard; return vec4(azulf(q*1.02+.06),ss(.10,.38,q)*(.50+.42*ss(.3,.9,q))); }void main(){ W=vW; vec3 n=normalize(vN), d=normalize(uCam-vW); float f=dot(n,d); if(f<0.) n=-n; float rim=1.-abs(f); vec4 c=pinta(vQ.x,vQ.y,vH,rim,n); c.a*=ss(.25,1.1,length(uCam-vW)); if(c.a<.01) discard; o=vec4(c.rgb*c.a,c.a*0.80); }
