#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The white kimono's sleeves (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
uniform vec3 uA0;uniform vec3 uB0;uniform vec3 uA1;uniform vec3 uB1;uniform float uCr;uniform float uSo;
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 forma(float u,float a,float c,bool li,out float h){ vec3 A=c<.5?uA0:uA1, B=c<.5?uB0:uB1, d=normalize(B-A), e=vec3(0.,-1.,0.); e=normalize(e-d*dot(e,d)+vec3(0.,0.,1e-3)); vec3 s=cross(d,e); float k=u; float ba=ss(-.2,1.,cos(a)); float q=.155+.02*k+ba*.52*pot(k,1.6); float do_=sin(a*5.+k*3.+c*2.)*.014*(.4+k); h=do_*30.; vec3 p=mix(A,B,mix(-.06,.94,k))+e*cos(a)*(q+do_)+s*sin(a)*(.150+.02*k+do_)*(1.-.45*ba*k); p.y-=ba*k*k*.10; p+=s*.03*sin(uT*1.4+k*2.+c)*ba*k; return p; }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.02273,1.),a,c,true,z)-forma(max(u-0.02273,0.),a,c,true,z), pa=forma(u,a+0.07854,c,true,z)-forma(u,a-0.07854,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
