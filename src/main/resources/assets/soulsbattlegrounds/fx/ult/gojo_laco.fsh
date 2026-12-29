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
uniform float uK; in vec2 vP; in vec4 vD; in vec2 vE; out vec4 o;
void main(){ float v=vP.x, x=v*vD.y, ab=vD.z, y=vP.y, c=1.-y*y; float n=gn(vec3(x*.8-uK*(3.+7.*ab),y*2.6+vD.x,vD.x)), f=gn(vec3(x*1.5-uK*(5.+9.*ab),y*(5.+3.*ab),vD.x+7.));
 float corpo=pot(max(c,0.),mix(1.7,1.1,ab)), fib=mix(1.,.62+.75*f+.55*n,mix(.45,1.,ab)); fib*=mix(1.,ss(-.42,.3,n*.9+f*.55+.42-abs(y)*.75-v*.25),ab); float li=gn(vec3(x*.55-uK*4.5,y*1.7,vD.x+3.)); float corre=.72+.5*pot(.5+.5*sin(x*2.2/(1.+ab*2.)-uK*7.+vD.x),3.);
 float a=corpo*max(fib,0.)*corre*(1.+ab*(li*.9-.12))*ss(0.,.03,v)*mix(ss(1.,.72,v),ss(1.,.25,v),ab)*vE.y*mix(1.,.95,ab); a=mix(a,max(a,pot(max(c,0.),5.)*.8*ss(1.,.8,v)*vE.y),vD.w); if(a<.008) discard;
 float q=a*(1.+.5*ss(.3,.0,v)); vec3 k=mix(vec3(.95,.03,.06),vec3(1.15,.34,.13),ss(.08,.38,q)); k=mix(k,vec3(1.35,.86,.48),ss(.34,.72,q)); k=mix(k,vec3(1.5,1.36,1.18),ss(.7,1.05,q)); a=min(a*1.25,1.); o=vec4(k*a,a*.8); }
