#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The white kimono's skirt, with its train (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
uniform vec3 uO;uniform vec3 uFr;uniform float uCr;uniform float uSo;
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 forma(float u,float a,float c,bool li,out float h){ vec3 f=normalize(vec3(uFr.x,0.,uFr.z)), s=vec3(f.z,0.,-f.x); float cz=cos(a),sx=sin(a), tras=ss(.1,-1.,cz); float al=uO.y+.03; float k=u; float r=mix(.205,.43,pot(k,1.5)); float do_=sin(a*9.+sin(a*2.)*1.6+gn(vec3(a*1.2,k,1.))*3.)*(.012+.045*k)+gn(vec3(cos(a)*2.,sin(a)*2.,k*1.5+uT*.25))*.06*k; h=do_*14.; float rr=r+do_; float cau=pot(k,2.6)*tras*1.55; float y=al*(1.-pot(k,.92)); y=max(y,.035+.03*tras*abs(do_)*8.); vec3 p=vec3(uO.x,0.,uO.z)+s*sx*rr*(1.+.35*k*tras)+f*(cz*rr*.80-cau)+vec3(0.,y,0.); p+=s*.05*sin(uT*1.1+k*3.)*k*tras; return p; }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.01250,1.),a,c,true,z)-forma(max(u-0.01250,0.),a,c,true,z), pa=forma(u,a+0.03272,c,true,z)-forma(u,a-0.03272,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
