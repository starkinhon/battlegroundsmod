#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uIm; uniform float uTem,uSo,uLm; uniform vec3 uQual; in vec2 vU; in vec3 vN,vW; out vec4 o; void main(){ if(h1(vec3(gl_FragCoord.xy,1.))<uSo) discard; vec3 n=normalize(vN); if(!gl_FrontFacing) n=-n; vec3 b=uTem>.5?texture(uIm,vU).rgb:uQual; float f=.70+.18*n.y+.16*max(dot(n,normalize(vec3(-.6,.3,-.6))),0.); vec3 r=reflect(normalize(vW-uCam),n); vec3 c=b*f*uLm+vec3(.20)*pot(max(dot(r,normalize(vec3(-.62,.62,-.35))),0.),24.)*(1.-(1.-uDia)); vec3 L=uBola-vW; float d=max(length(L)-uBr*.7,.5); c+=b*uCorL*uLuz*.9/(1.+d*d/(uAlc*uAlc)*2.6)*(.35+.65*max(dot(n,normalize(L)),0.)); o=vec4(c,1.); }
