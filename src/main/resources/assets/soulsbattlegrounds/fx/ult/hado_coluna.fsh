#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uA,uTc,uH; in vec2 vP; in vec3 vW,vN; out vec4 o; void main(){ float h=vP.y*uH, nv=abs(dot(normalize(vN),normalize(vec3(uCam.x-vW.x,0.,uCam.z-vW.z)))); float a=vP.x+h*.05-uTc*5.; vec3 q=vec3(cos(a)*.34,h*.018-uTc*1.7,sin(a)*.34); float n=texture(uN3,q).r*.6+texture(uN3,q*2.4+.3).g*.4; float m=nv*1.25+(n-.5)*1.7; float co=ss(.36,.42,m), me=ss(.62,.68,m), mi=ss(.9,.98,m); vec3 c=mix(mix(vec3(.42,.12,.86),vec3(.93,.42,1.),me),vec3(1.12,1.,1.1),mi); float al=co*uA*ss(1.,.7,vP.y); o=vec4(c*al,al*.92); }
