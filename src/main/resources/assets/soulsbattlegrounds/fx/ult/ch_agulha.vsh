#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The needles that shoot out of the urchins (from forja/choso-remake by mod/extrair-choso.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
in vec4 aA,aB,aC; uniform float uK; out vec3 vW,vN; out float vU; void main(){ float q=uK-aB.w, k=q/aC.y; vU=position.x; vN=vec3(0.,1.,0.); vW=vec3(0.); if(q<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 d=aB.xyz,x,y; eixos(d,x,y); float e=1.-exp(-q*17.), L=aC.x, ca=L*e, de=max(L*.98*ss(.30,1.,k)*.9,0.), u=position.x, s=mix(de,ca,u); float w=aC.z*pot(max(1.-u,0.),.7)*ss(0.,.06,u+.02)*(1.+.35*gn(vec3(u*6.,aA.w*30.,q*5.)))*(1.-.7*k)*ss(.4,1.8,length(aA.xyz+d*s-uCam)); vec3 p=aA.xyz+d*s+(x*cos(position.y)+y*sin(position.y))*w-vec3(0.,3.*q*q*s/L,0.); vN=x*cos(position.y)+y*sin(position.y); vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
