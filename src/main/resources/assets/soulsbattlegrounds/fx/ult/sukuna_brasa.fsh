#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uK; in vec3 vW; in float vI_; out vec4 o; void main(){ bool ouro=vI_<0.; float ag=uK-abs(vI_); if(ag<0.) discard; ag*=1.; float q=h1(floor(vW+.001)+7.), v=texture(uN3,floor(vW*4.+.01)/4.*.085).g, veio=pot(1.-abs(v-.5)*2.,9.); float k=.9*exp(-ag*(1.1+.7*q)); float a=k*(.3+.35*q); vec3 c=mix(vec3(.05,.05,.06),vec3(1.,1.,1.04),k)*a+vec3(.62,.62,.65)*veio*k*1.2+vec3(1.,1.,1.04)*exp(-ag*9.)*.3; if(ouro) c=mix(vec3(.05,.03,.02),mix(vec3(.95,.34,.04),vec3(1.12,.84,.36),k),k)*a+vec3(1.,.55,.12)*veio*k*1.3+vec3(1.1,.95,.6)*exp(-ag*9.)*.3; o=vec4(c,clamp(a+k*.25*veio,0.,1.)); if(a<.01) discard; }
