#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Flowers of frost and blades of ice that come up behind the white front (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float hs(float n){ return fract(sin(n*127.1+311.7)*43758.5453); }
in vec4 aA,aB; uniform float uK,uFim; out vec3 vW,vQ,vN; flat out float vS; void main(){ float q=uK-aB.w, s=aA.w; vS=s; vW=vQ=vN=vec3(0.); float cr=ss(0.,.5,q); cr*=1.+.18*sin(min(q,.8)*9.)*exp(-q*4.); float mo=ss(0.,.5,uK-uFim-s*.5); cr*=1.-mo; if(q<=0.||cr<.01){ gl_Position=vec4(2.,2.,2.,1.); return; } float pe=position.z,u=position.x,b=position.y; float g=aB.x*cr; float gi=s*40.; vec3 p; float tilt=(hs(s*7.)-.5)*.5; vec3 up=normalize(vec3(tilt,1.,(hs(s*13.)-.5)*.5)); float alt=g*(.5+.7*hs(s*17.));
 if(aB.y<.5){ if(pe>5.5){ p=up*alt*u+vec3(b*.035*g*(1.2-u),0.,0.); vN=vec3(0.,.6,.6); } else { float A=pe*1.0472+gi+(hs(s*9.+pe)-.5)*.35; float L=g*.62*(.75+.5*hs(s*31.+pe*3.)); float ab=ss(.25,1.,q); float t0=mix(1.45,.42+.4*hs(s*3.),ab); float w=L*.34*pot(max(sin(3.14159*pot(u*.98+.01,1.1)),0.),.7); vec3 R=vec3(cos(A),0.,sin(A)), S=vec3(-R.z,0.,R.x); p=up*alt+R*L*u*cos(t0-.35*u)+vec3(0.,1.,0.)*L*u*sin(t0-.35*u)+S*b*w+vec3(0.,b*b*w*.3,0.); vN=normalize(vec3(0.,1.,0.)*cos(t0)-R*sin(t0)+.001); } }
 else { float A=gi+pe*1.9, L=g*(.55+1.0*hs(s*5.+pe*2.)); float in_=.12+.35*hs(s*3.+pe); vec3 R=vec3(cos(A),0.,sin(A)),S=vec3(-R.z,0.,R.x); p=R*(.06*g+L*u*in_+L*.25*u*u*in_)+vec3(0.,L*u,0.)+S*b*.055*g*(1.-pot(u,2.2)); vN=normalize(R+vec3(0.,.35,0.)); }
 vQ=vec3(u,b,s*30.+pe); vW=aA.xyz+p; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
