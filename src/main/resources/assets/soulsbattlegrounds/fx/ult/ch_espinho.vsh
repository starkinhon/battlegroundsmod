#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Blood that hardens as it comes out of the ground: twisted claws (from forja/choso-remake by mod/extrair-choso.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
in vec4 aA,aB,aC; uniform float uK; out vec3 vW,vN,vQ; vec3 eixo(float u,float g){ float h=aB.y*g, q=u*u; float b=aC.x*(q*.9+.25*sin(u*5.)*u), l=aC.x*.5*sin(aA.w*40.)*q*u; vec3 f=vec3(cos(aB.x),0.,sin(aB.x)), s=vec3(-f.z,0.,f.x); return aA.xyz+vec3(0.,h*(u-.30*aC.x*q*u)-.12,0.)+f*b*h*.75+s*l*h; }
vec3 pt(float u,float a,float g,float m){ vec3 d=normalize(eixo(u+.01,g)-eixo(u-.01,g)+1e-5),x,y; x=normalize(cross(d,vec3(-sin(aB.x),0.,cos(aB.x)))); y=cross(d,x); float w=aB.z*(pot(max(1.-u,0.),.85)*(1.+.26*cos(a*3.+u*9.+aA.w*20.))+1.5*exp(-u*9.)*(1.+.3*gn(vec3(cos(a),sin(a),aA.w*30.))))*(.35+.65*g)*(1.+.7*m*(1.-u)); w*=1.+.18*gn(vec3(u*7.,cos(a)*1.5,aA.w*50.)); return eixo(u,g)+(x*cos(a)+y*sin(a))*w; }
void main(){ float q=uK-aB.w, k=q/aC.y; vQ=vec3(position.xy,k); vN=vec3(0.,1.,0.); vW=vec3(0.); if(q<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float e=1.-exp(-q*20.); float m=ss(.68,1.,k), g=(e+.13*sin(min(q*24.,3.1416)))*(1.-m*m); float u=position.x,a=position.y; vec3 p=pt(u,a,g,m); vN=normalize(cross(pt(u,a+.2,g,m)-pt(u,a-.2,g,m),pt(min(u+.03,1.),a,g,m)-pt(max(u-.03,0.),a,g,m))+1e-6); vec3 ce=eixo(u,g); if(dot(vN,p-ce)<0.) vN=-vN; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
