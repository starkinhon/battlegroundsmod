#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The two blue flames of the Soren Sokatsui, braided (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
uniform vec3 uA;uniform vec3 uD;uniform vec4 uF;
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 forma(float u,float a,float c,bool li,out float h){ vec3 D=normalize(uD),x,y; eixos(D,x,y); float s=mix(uF.y,uF.x,u); float t=s*.62-uF.w+c*3.14159; float R=.34*ss(0.,2.5,s+.4)*(1.+.12*c); vec3 ce=uA+D*s+(x*cos(t)+y*sin(t))*R; float cab=1.-u; float n=gn(vec3(cos(a)*1.3,sin(a)*1.3,s*.9-uT*7.+c*9.)), n2=gn(vec3(cos(a)*3.,sin(a)*3.,s*2.2-uT*12.+c*5.)); h=n; float w=uF.z*pot(ss(0.,.10,cab),.6)*(.30+.85*pot(u,1.4))*(1.+.62*n*(1.2-u*.5)+.32*n2); return ce+(x*cos(a)+y*sin(a))*w-D*(.55*n+.3*n2)*(1.-u*.6); }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.00417,1.),a,c,true,z)-forma(max(u-0.00417,0.),a,c,true,z), pa=forma(u,a+0.09240,c,true,z)-forma(u,a-0.09240,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
