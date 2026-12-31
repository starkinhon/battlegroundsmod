#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Dust of the ground in soft balls that open low (from forja/choso-remake by mod/extrair-choso.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
in vec4 aA,aB; in vec2 aC; uniform float uK; out vec3 vW,vN,vO; flat out vec2 vS; void main(){ float q=uK-aB.w,k=q/aC.x; vS=vec2(aA.w,k); vO=position; vN=position; vW=vec3(0.); if(q<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float e=1.-exp(-q*4.5); vec3 p=aA.xyz+aB.xyz*e/4.5; float n=gn(position*1.7+vec3(aA.w*30.,q*.8,0.)); float g=aC.y*(.35+.85*e+.35*k)*(1.+.38*n); p+=position*g*vec3(1.,.62,1.); vW=p; vN=normalize(position-.35*vec3(gn(position*2.+aA.w*30.+vec3(.4,0.,0.))-n,gn(position*2.+aA.w*30.+vec3(0.,.4,0.))-n,gn(position*2.+aA.w*30.+vec3(0.,0.,.4))-n)*2.5); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
