#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform vec3 uCr; uniform float uLm; in vec3 vW,vN,vO; flat in vec2 vS; out vec4 o; void main(){ vec3 d=normalize(uCam-vW),n=normalize(vN); float nd=max(dot(normalize(vO),d),0.); float f=gn(vO*2.3+vS.x*30.-vec3(0.,vS.y*1.5,0.))+.5*gn(vO*5.1+vS.x*9.); float a=ss(.18,1.,nd+f*.35)*(1.-vS.y)*ss(1.05,.2,vS.y-f*.3)*.55; a*=ss(.3,1.5,length(uCam-vW)); if(a<.01) discard; float l=.62+.5*max(dot(n,vec3(-.62,.62,-.35)),-.4); o=vec4(uCr*uLm*l*mix(vec3(1.),vec3(.26,.30,.44),(1.-uDia))*a,a); }
