#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The ice lotus, petal by petal (uN of them) (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform float uN;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float hs(float n){ return fract(sin(n*127.1+311.7)*43758.5453); }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
uniform vec3 uP;uniform vec3 uUp;uniform vec4 uF;
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 forma(float u,float a,float c,bool li,out float h){ vec3 x,y; vec3 N=normalize(uUp); eixos(N,x,y); float s1=hs(c*3.1+uF.w), s2=hs(c*7.7+uF.w*2.), n=uN; float ri=c<n*.25?0.:c<n*.58?1.:2.; float qt=ri<.5?n*.25:ri<1.5?n*.33:n*.42, i0=ri<.5?0.:ri<1.5?n*.25:n*.58; float A=(c-i0)/qt*6.28319+ri*.5+(s1-.5)*.34; float ab=ss(ri*.10+s2*.14,.62+ri*.10+s2*.16,uF.y); float cres=ss(0.,.42,uF.y+.02-(2.-ri)*.03);
 float L=uF.x*(ri<.5?.62:ri<1.5?.86:1.)*(.86+.26*s2)*cres; float t0=mix(1.5,ri<.5?1.16:ri<1.5?.78:.30,ab)+(s1-.5)*.16, cu=mix(-.55,ri<.5?.42:.62,ab)+(s2-.5)*.2; float b=(a/3.14159-1.); float w=L*.27*(1.+.2*s1)*pot(max(sin(3.14159*pot(clamp(u*.985+.008,0.,1.),1.12)),0.),.62)*mix(.75,1.,ab); float th=t0-cu*u; float r=uF.x*.07+L*u*cos(t0-cu*u*.5), z=L*u*sin(t0-cu*u*.5); h=b; float ond=.035*L*sin(u*7.+s1*20.)*b*u; float cp=b*b*w*.42*(1.-.5*u);
 vec3 R=x*cos(A)+y*sin(A), S=-x*sin(A)+y*cos(A); vec3 nu=N*cos(th)-R*sin(th); return uP+R*r+N*(z+.02)+S*b*w+nu*(cp+ond); }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.02778,1.),a,c,true,z)-forma(max(u-0.02778,0.),a,c,true,z), pa=forma(u,a+0.26180,c,true,z)-forma(u,a-0.26180,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
