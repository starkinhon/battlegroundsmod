#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The narrow column of frozen air of the Bankai (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
uniform vec3 uP;uniform vec4 uF;
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 forma(float u,float a,float c,bool li,out float h){ float R=(c<.5?.62:1.05)*(1.+1.0*pot(u,1.6))+.8*exp(-u*24.); float n=gn(vec3(cos(a)*1.4,sin(a)*1.4,u*5.-uT*1.5+c*4.)); h=n; R*=1.+.34*n; float an=a+u*2.6*(c<.5?1.:-.7)+uF.z; return uP+vec3(cos(an)*R+.5*sin(u*4.+uT*.7)*u,u*uF.x,sin(an)*R+.4*cos(u*3.3+uT*.6)*u); }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.00833,1.),a,c,true,z)-forma(max(u-0.00833,0.),a,c,true,z), pa=forma(u,a+0.05236,c,true,z)-forma(u,a-0.05236,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
