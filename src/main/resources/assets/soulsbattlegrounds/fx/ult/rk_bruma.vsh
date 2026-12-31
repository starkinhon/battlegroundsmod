#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Frozen air: low soft rolls along the ground (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
in vec4 aA,aB; in vec3 aC; uniform float uK,uAlto; out vec3 vW,vO; flat out vec3 vS; void main(){ float q=uK-aB.w,k=q/aC.x; vS=vec3(aA.w,k,aC.z); vO=position; vW=vec3(0.); if(q<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float e=1.-exp(-q*2.6); vec3 p=aA.xyz+aB.xyz*(e/2.6+q*.10); float n=gn(position*1.5+vec3(aA.w*30.,q*.45,0.)); float g=aC.y*(.35+.75*e+.55*k)*(1.+.42*n); p+=position*g*vec3(1.25,uAlto,1.25); vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
