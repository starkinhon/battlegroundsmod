#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Its burst: tongues of blue fire that chase each other round and climb (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
uniform vec3 uP;uniform vec4 uF;
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 forma(float u,float a,float c,bool li,out float h){ float v_=a/6.28319, b=mod(c,2.), k=floor(c/2.); float R=3.0*uF.x*(.10+.90*u)*(k<.5?1.:.62); float A=uF.w*(k<.5?1.:1.35)-u*(3.0-.5*k)+b*3.14159+k*1.1; float n=gn(vec3(u*3.2-uT*1.9,v_*1.3-uT*1.7,c*7.)), n2=gn(vec3(u*8.-uT*3.,v_*2.6-uT*3.4,c*3.)); float H=uF.y*(k<.5?mix(4.6,1.7,u):mix(6.2,3.0,u))*pot(max(sin(3.14159*min(u*.96+.03,1.)),0.),.38)*(1.+.55*n+.25*n2); float y=H*v_; float in_=v_*v_*(.75*(1.-u*.3)); float rr=R*(1.-.42*in_)+.22*n*v_; float AA=A-.55*v_*v_+.16*n2*v_; h=n; return uP+vec3(cos(AA)*rr,y,sin(AA)*rr); }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.00595,1.),a,c,true,z)-forma(max(u-0.00595,0.),a,c,true,z), pa=forma(u,a+0.07854,c,true,z)-forma(u,a-0.07854,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
