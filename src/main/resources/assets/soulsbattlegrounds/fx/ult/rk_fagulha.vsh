#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Slivers of light of her Kido (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
in vec4 aA,aB; in vec3 aC; uniform float uK; out float vF; void main(){ float q=uK-aB.w,k=q/aC.x; vF=k; if(q<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 p=aA.xyz+aB.xyz*(1.-exp(-q*3.))/3.; p.y+=aC.z*q*.35; float a=aA.w*40.+q*6.; float z=aC.y*ss(0.,.1,k)*(1.-k)*ss(.4,1.4,length(uCam-p)); vec3 e=position; e=vec3(e.x*cos(a)-e.z*sin(a),e.y*1.5,e.x*sin(a)+e.z*cos(a)); gl_Position=projectionMatrix*viewMatrix*vec4(p+e*z,1.); }
