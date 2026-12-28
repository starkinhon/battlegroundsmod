#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The ash of the blocks that crumbled.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
uniform mat4 projectionMatrix,viewMatrix,modelMatrix,modelViewMatrix; in vec3 position; in vec3 normal; in vec2 uv;
in vec4 aP; in vec4 aV; out vec3 vC; uniform float uTr;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
void main(){ float q=uTr-aP.w, k=q/(1.6+aV.w*2.4); float s=q>0.&&k<1.?(.1+.3*fract(aV.w*7.))*(1.-k*k):0.; float f=1.-exp(-q*1.3); vec3 w=aP.xyz+aV.xyz*f*2.2+vec3(sin(uT*2.+aV.w*40.)*.5,q*(1.1+aV.w)-q*q*.12,cos(uT*1.7+aV.w*31.)*.5); float a=q*(2.+aV.w*6.)+aV.w*30.; vec3 p=position*s; p.xy=mat2(cos(a),-sin(a),sin(a),cos(a))*p.xy; p.yz=mat2(cos(a*.7),-sin(a*.7),sin(a*.7),cos(a*.7))*p.yz; vC=mix(vec3(.3,.28,.26),vec3(.78,.73,.66),fract(aV.w*13.))*(.8+.3*position.y); gl_Position=projectionMatrix*viewMatrix*vec4(w+p,1.); }
