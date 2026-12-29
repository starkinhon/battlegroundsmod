#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uInk,uBri; in vec3 vW,vL; out vec4 o; void main(){ if(uInk>.5){ o=vec4(mix(vec3(.10,.05,.16),vec3(.75,.42,.05),uBri*.35),1.); return; } vec3 n=normalize(cross(dFdx(vW),dFdy(vW))); if(dot(n,uCam-vW)<0.) n=-n; float l=clamp(.5+.5*dot(n,normalize(vec3(-.35,.8,.25))),0.,1.); float f=texture(uN3,vec3(vL.x*.35-uT*1.3,vL.y*.4,uT*.5)).r; float cre=1.-abs(vL.y); vec3 c=mix(vec3(1.,.66,.12),vec3(1.,.89,.36),step(.42,l)); c=mix(c,vec3(1.12,1.08,.84),step(.70,l+.24*(f-.5)*2.)); c=mix(c,vec3(1.35,1.32,1.18),ss(.55,.95,cre)*.75); c*=1.+(uBri+vL.z)*.55; o=vec4(c,1.); }
