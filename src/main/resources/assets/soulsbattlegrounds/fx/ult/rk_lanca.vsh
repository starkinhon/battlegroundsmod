#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The lance of the Shirafune: a long blade, a little curved, white inside (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
uniform vec3 uA;uniform vec3 uD;uniform vec4 uF;
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 forma(float u,float a,float c,bool li,out float h){ vec3 D=normalize(uD), S=normalize(cross(vec3(0.,1.,0.),D)+vec3(1e-4,0.,0.)), Y=cross(D,S); float L=max(uF.x,.02), s=u*L; float pt=ss(0.,1.5,L-s); float w=uF.z*(.55+.45*ss(0.,1.,s))*pot(pt,.8)*(1.+.10*gn(vec3(s*1.7,2.,1.))); float ca=cos(a), sa=sin(a); float q=pot(abs(ca)+abs(sa),-1.); vec3 e=S*ca*q*w*.62+Y*sa*q*w*1.9; h=sa; float cv=.16*sin(3.14159*clamp(s/uF.y,0.,1.)); return uA+D*s+Y*(cv+w*.7*(1.-pt))+e; }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.00385,1.),a,c,true,z)-forma(max(u-0.00385,0.),a,c,true,z), pa=forma(u,a+0.15708,c,true,z)-forma(u,a-0.15708,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
