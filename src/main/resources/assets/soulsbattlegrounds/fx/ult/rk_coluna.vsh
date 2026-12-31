#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The column of the Tsukishiro: a whirl of water that froze halfway round (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
uniform vec3 uP;uniform vec4 uF;
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 forma(float u,float a,float c,bool li,out float h){ float y=u, tw=a+y*3.4-.6*y*y; float e=fract(tw/6.28319); float gol=ss(0.,.10,e)*(1.-.62*e); float topo=uF.x*(.60+.42*gol); float Y=pot(y,.94)*topo*uF.y; float yy=y; float R=1.80+1.12*pot(1.-yy,3.6)+.52*ss(.55,1.,yy); float f=abs(fract(tw*5./6.28319+.12*sin(tw*2.))-.5)*2.; float f2=abs(fract(tw*13./6.28319+.2*sin(tw*3.+y*4.))-.5)*2.; float n=gn(vec3(cos(tw)*1.6,y*2.2,sin(tw)*1.6)); R*=.93+.13*pot(1.-f,1.6)+.030*(1.-f2)+.11*n; R+=.30*gol*ss(.3,1.,yy)-.10; h=f; float fe=1.-ss(.90,1.,yy)*.72; R*=fe; return uP+vec3(cos(a)*R,Y-.05,sin(a)*R); }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.00455,1.),a,c,true,z)-forma(max(u-0.00455,0.),a,c,true,z), pa=forma(u,a+0.02380,c,true,z)-forma(u,a-0.02380,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
