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
uniform vec4 uO; uniform float uEx; in vec3 vW; in vec4 vD; out vec4 o;
void main(){ vec3 n=normalize(cross(dFdx(vW),dFdy(vW))), q=vW-uO.xyz, vi=normalize(vW-uCam); if(dot(n,vi)>0.) n=-n; float R=uO.w, r=length(q)/R; vec3 oc=uO.xyz-uCam; float rc=length(oc-vi*dot(oc,vi))/R, k=max(dot(n,-normalize(q)),0.), ch=max(dot(n,normalize(vec3(.35,.85,-.4))),0.);
 float m=gn(vW*(2.2/R)+vD.x*30.)*.22, b=1.12-rc*.5+(vD.x-.5)*.95+k*.35+(ch-.35)*.55+m; vec3 c=vec3(.01,.05,.42); c=mix(c,vec3(.01,.13,.92),ss(.14,.17,b)); c=mix(c,vec3(.03,.42,1.),ss(.4,.43,b)); c=mix(c,vec3(.36,.84,1.),ss(.64,.67,b)); c=mix(c,vec3(1.08,1.16,1.2),ss(.9,.93,b));
 float lz=step(.45,ch+m)*.5+step(.75,ch+m)*.5; vec3 pe=mix(vec3(.25,.28,.4),vec3(.74,.77,.84),lz)*(.7+.5*vD.y); pe=mix(pe,vec3(.05,.34,1.),ss(.15,.75,k+.25)*ss(3.4,1.2,r)*.8); float lo=ss(1.45,2.3,r); if(uEx>=0.) lo=max(lo,ss(.05,.5,uEx)); o=vec4(mix(c,pe,lo),1.); }
