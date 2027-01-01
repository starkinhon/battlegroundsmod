#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// A beam that hits the other one and opens like water on a wall (from forja/clash-v2 by mod/extrair-clash.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform int uPal; uniform vec3 uCo,uFu;  vec3 cMi(){ return uPal==9?min(vec3(1.45)+uCo*.28,vec3(1.75)):uPal==1?vec3(1.62,1.12,.88):uPal==3?vec3(1.72,1.45,1.80):uPal==4?vec3(1.75,1.62,1.05):uPal==5?vec3(1.70,1.20,.62):vec3(1.42,1.62,1.70); } vec3 cCo(){ return uPal==9?uCo:uPal==1?vec3(.92,.085,.04):uPal==3?vec3(.66,.12,1.05):uPal==4?vec3(1.05,.70,.04):uPal==5?vec3(1.02,.28,.03):uPal==2?vec3(.24,.70,.98):vec3(.03,.60,.98); } vec3 cFu(){ return uPal==9?uFu:uPal==1?vec3(.72,.015,.015):uPal==3?vec3(.34,.01,.86):uPal==4?vec3(.95,.42,.0):uPal==5?vec3(.80,.06,.01):vec3(.01,.20,.90); }
vec4 luz(float e,float fo,float fio){ float mi=exp(-pot(e/.50,3.)), co=exp(-pot(e/.98,2.6)), ha=pot(max(1.-e/fo,0.),2.6); float ve=uPal==1?1.:uPal==9?.5:uPal>=3?.62:0.; mi=mix(mi,exp(-pot(e/.40,2.6)),ve); vec3 c=cMi()*mi*1.5+cCo()*co*(.62+.95*fio)*(1.-.55*mi)+cMi()*fio*fio*co*mix(.55,.22,ve)+mix(cFu(),cCo(),.45)*ha*.60; return vec4(c,clamp(mi*.95+co*(mix(.50,.88,ve)+.25*fio)+ha*mix(.26,.52,ve),0.,1.)); }
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
uniform vec3 uC,uD; uniform vec4 uL; uniform float uK,uSe; out vec3 vQ,vW,vN2; void main(){ float u=position.x, a=position.y*6.28318; vec2 c=vec2(cos(a),sin(a)); vec3 X=lado(uD), Y=cross(uD,X);
 float n=gn(vec3(c*1.35+uSe,uK*1.7)), n2=gn(vec3(c*3.4+uSe*2.,uK*3.1)), L=uL.x*(1.+.62*n+.42*n2);
 float r=uL.y*(.35+.65*ss(0.,.12,u))+L*u, z=.10*uL.y+uL.z*L*pot(u,1.7)*(1.+.5*n2); r*=1.+.05*gn(vec3(c*5.,u*3.-uK*6.));
 vec3 p=uC+uD*z+(X*c.x+Y*c.y)*r; float ch=.06+.05*sin(a*7.+uK*9.); if(p.y<ch){ float f=ch-p.y; p.y=ch+.10*f; p+=normalize(vec3(p.x-uC.x,0.,p.z-uC.z)+1e-3)*f*.35; } vQ=vec3(u,c); vW=p; vN2=normalize(uD*r+(X*c.x+Y*c.y)*z); gl_Position=uL.w<.01?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
