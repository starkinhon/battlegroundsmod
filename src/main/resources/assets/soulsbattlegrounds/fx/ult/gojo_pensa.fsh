#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
in vec2 vS; in vec4 vC; in float vT,vK; out vec4 o;
// fio de pensamento: nasce de uma ponta à outra e fica com pulsos de luz correndo por dentro
vec4 pensa(){ float y=abs(vS.y), nas=ss(vT,vT-.12,vS.x); float w=.3+.12*sin(vS.x*17.+vC.y); float li=ss(w,w*.3,y)*.55, p=fract(vT*.16-vS.x*.5+vC.y*.37), pu=exp(-p*13.)*ss(0.,.02,p); li+=pu*(exp(-y*y*5.)*1.3)+exp(-abs(vT-vS.x)*22.)*exp(-y*y*4.); vec3 c=mix(vec3(.45,.75,1.),vec3(.78,.6,1.),vC.x); float a=li*nas*vC.a; return vec4(mix(c,vec3(1.1),clamp(pu*1.2,0.,1.))*a,a*.4); }
vec4 estrela(){ float r=length(vS); vec3 c=mix(vec3(.45,.75,1.),vec3(.78,.6,1.),vC.x); float ci=.8+.2*sin(uT*(1.5+2.*vC.y)+vC.y*40.); float n=exp(-r*r*70.)*1.6, h=pot(max(1.-r,0.),3.)*.32, k=exp(-abs(vS.x*vS.y)*160.)*pot(max(1.-r,0.),2.)*.5; float a=(n+h+k)*ci*vC.a; return vec4(mix(c,vec3(1.1),clamp(n,0.,1.))*a,a*.3); }
void main(){ if(vK>2.5){ o=vK<5.5?pensa():estrela(); if(o.a<.003) discard; return; } float y=abs(vS.y); if(vK>.5&&vK<1.5){ float b=vS.y*.5+.5; vec3 q=vec3(vS.x*1.15+vT,b*.42-uT*.012,vT*.37); float n=texture(uN3,q).r*.6+texture(uN3,q*vec3(2.4,1.7,1.)+vec3(uT*.02,0.,.3)).g*.42; float a=ss(.36,.74,n+.2*(1.-b)-.06)*ss(0.,.2,vS.x)*ss(1.,.8,vS.x)*ss(1.,.35,b)*ss(0.,.05,b)*vC.a; if(a<.004) discard; o=vec4(mix(vC.rgb*.55,vC.rgb,ss(.5,.75,n))*a,a*.7); return; }
 float w=pot(max(1.-vS.x,0.),.75)*ss(0.,.05,vS.x+.012), m=ss(w*.36,w*.05,y), h=ss(1.,0.,y/max(w,.01)); float a=(m+h*h*.22)*w*vC.a; if(a<.004) discard; o=vec4(mix(vC.rgb,vec3(1.15),m*.7)*a,a*.35); }
