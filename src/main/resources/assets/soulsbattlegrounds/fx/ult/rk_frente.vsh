#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The crest of fine snow that runs with absolute zero (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
uniform vec3 uP;uniform vec4 uF;
const vec3 SOLD=vec3(-.669,.669,-.322);
uniform float uAl[48]; float solo(float a){ float q=fract(a/6.2831853)*48.; int i=int(q); return mix(uAl[i],uAl[(i+1)%48],q-float(i)); }
vec3 forma(float u,float a,float c,bool li,out float h){ float n=gn(vec3(cos(a)*3.2,sin(a)*3.2,uT*1.1)), n2=gn(vec3(cos(a)*9.,sin(a)*9.,uT*2.6+u*1.5)); float H=uF.y*(.85+.8*n+.35*n2); h=n2; float R=uF.x*(1.+.035*n)-.9*(1.-u)*(1.-u)+.55*u*u*H+.12*n2; return uP+vec3(cos(a)*R,sin(u*2.2)*H+solo(a),sin(a)*R); }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.02273,1.),a,c,true,z)-forma(max(u-0.02273,0.),a,c,true,z), pa=forma(u,a+0.01653,c,true,z)-forma(u,a-0.01653,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
