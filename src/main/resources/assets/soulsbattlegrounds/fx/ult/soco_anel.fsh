#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uK,uSe; in vec3 vP,vW; out vec4 o; void main(){ vec2 c=vec2(cos(vP.x),sin(vP.x)); float n=texture(uN3,vec3(c*.62,vP.y*.24-uK*.3+uSe)).r*.6+texture(uN3,vec3(c*1.9,vP.y*.5-uK*.5+uSe)).g*.4; float m=n+.34*(1.-abs(vP.y-.42)*2.1)-uK*.5; float l=ss(.44,.5,m), l2=ss(.6,.64,m); float al=(l*.42+l2*.4)*ss(0.,.06,uK)*ss(0.,.12,vP.y)*ss(1.,.75,vP.y)*ss(2.,9.,length(uCam-vW)); vec3 col=mix(vec3(.74,.83,.93),vec3(1.),l2); o=vec4(col*al,al*.85); }
