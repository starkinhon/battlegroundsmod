#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Snow: flat flakes that blink when they turn to the sun (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float hs(float n){ return fract(sin(n*127.1+311.7)*43758.5453); }
in vec4 aA,aB; in vec4 aC; uniform float uK,uCai; out vec2 vP; out float vL; flat out float vF; void main(){ float q=uK-aB.w,k=q/aC.x,s=aA.w; vF=k; vP=position.xy; vL=0.; if(q<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 p=aA.xyz+aB.xyz*(1.-exp(-q*2.2))/2.2; p.y-=uCai*q*(.6+.8*s); p+=aC.z*vec3(sin(q*1.7+s*40.),.35*sin(q*2.3+s*70.),cos(q*1.4+s*55.))*ss(0.,.6,q)*.35; p.y=max(p.y,aC.w+.03); float a=s*40.+q*(2.+5.*hs(s*9.)), b=s*77.+q*(2.+4.*hs(s*5.)); vec3 X=vec3(cos(a),sin(a)*cos(b),sin(a)*sin(b)), Y=normalize(cross(X,vec3(sin(b),.3,cos(b)))), N=cross(X,Y); vec3 d=normalize(uCam-p); vL=.55+.45*abs(dot(N,d))+1.4*pot(abs(dot(normalize(d+vec3(-.669,.669,-.322)),N)),14.); float z=aC.y*ss(0.,.12,k)*ss(1.,.65,k)*ss(.4,1.6,length(uCam-p)); p+=(X*position.x+Y*position.y)*z; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
