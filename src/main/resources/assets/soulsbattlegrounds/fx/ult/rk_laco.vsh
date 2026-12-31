#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Its bow, the ribbons, the sash and the ribbon of the hilt (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
uniform vec3 uO;uniform vec3 uFr;uniform vec3 uCb;uniform float uCr;uniform float uSo;
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 forma(float u,float a,float c,bool li,out float h){ vec3 f=normalize(uFr), s=normalize(vec3(f.z,0.,-f.x)), Y=vec3(0.,1.,0.); float b=a/3.14159-1.; float lado=mod(c,2.)<.5?-1.:1.; h=b; float g=ss(0.,1.,uCr); vec3 O=uO+Y*.12-f*.20;
 if(c<1.5){ float t=u*6.28319; float lr=(1.-cos(t))*.5, w=.15*(.35+.65*lr); vec3 p=O+s*lado*(lr*.50*(1.+.0*b))+Y*(sin(t)*.10*lr+lr*.16-.04+b*w)-f*(.05+.07*lr+sin(t)*.09); return mix(O,p,g); }
 if(c<3.5){ float k=u*g; float w=.085*(1.+.5*k); vec3 p=O+s*lado*(.10+.42*k+.10*sin(k*5.-uT*1.6+c))-f*(.08+1.15*k*(.8+.2*lado)+.05*sin(k*7.-uT*2.))+Y*(.02-.26*k+.34*k*k*(1.+.35*lado)+.10*sin(k*6.-uT*1.9+c*2.)*k); float r=.5*sin(k*4.-uT*1.3+c); return p+(Y*cos(r)+s*sin(r))*b*w; }
 if(c<4.5){ float t=u*6.28319; return uO+Y*(.07+b*.085)+(s*sin(t)*.262+f*cos(t)*.150)*(.6+.4*g); }
 float k=u*g; float w=.028; vec3 p=uCb-f*(.05+.75*k)+s*(.12*sin(k*6.-uT*2.1))+Y*(-.55*k*k+.09*sin(k*7.-uT*2.4)); return p+(Y*.8+s*.6)*b*w; }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.01136,1.),a,c,true,z)-forma(max(u-0.01136,0.),a,c,true,z), pa=forma(u,a+0.31416,c,true,z)-forma(u,a-0.31416,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
