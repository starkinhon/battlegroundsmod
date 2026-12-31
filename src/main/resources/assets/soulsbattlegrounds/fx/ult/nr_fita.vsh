#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Ribbons of chakra, wind, nature or dust wound round an axis (from forja/naruto-remake by mod/extrair-naruto.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform int uPal; vec3 cMi(){ return uPal==1?vec3(1.42,1.52,1.52):uPal==2?vec3(1.55,1.38,.85):uPal==3?vec3(.98,.92,.82):vec3(1.36,1.52,1.62); } vec3 cCo(){ return uPal==1?vec3(.55,.90,1.02):uPal==2?vec3(1.0,.56,.10):uPal==3?vec3(.80,.70,.57):vec3(.22,.68,1.04); } vec3 cFu(){ return uPal==1?vec3(.16,.50,.82):uPal==2?vec3(.62,.24,.02):uPal==3?vec3(.50,.41,.32):vec3(.03,.30,.92); }
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
float cr(float n,float k,float e){ return pot(clamp(1.-abs(n)*k,0.,1.),e); }
float noi(){ return uPal==3?mix(1.,.42,(1.-uDia)):1.; }
in vec4 iA,iB,iC; uniform float uK,uLa,uFeS,uAl; uniform vec3 uC,uE; out vec2 vQ; flat out vec3 vI; out float vPe; vec3 ca(float q){ vec3 e=normalize(uE),a=lado(e),b=cross(e,a); float r=mix(iA.y,iA.z,q)*uFeS, an=iA.x+iA.w*6.28318*q; return uC+(a*cos(an)+b*sin(an))*r+e*mix(iC.x,iC.y,q)*uFeS; }
void main(){ float k=(uK-iB.x)/iB.y, n=floor(k); if(uLa>.5) k=fract(k); vPe=1.; vI=vec3(k,iC.w*40.+(uLa>.5?mod(n,37.)*3.7:0.),iB.z); vQ=vec2(position.x,position.z); if(k<=0.||k>=1.||uAl<.01){ gl_Position=vec4(2.,2.,2.,1.); return; } float u=position.x, he=(1.-pot(1.-k,1.7))*(1.+iB.w), q=he-iB.w*(1.-u), qq=clamp(q,0.,1.); vec3 p=ca(qq); vPe=ss(.9,2.6,length(uCam-p)); vec3 t=normalize(ca(min(qq+.01,1.))-ca(max(qq-.01,0.))+1e-5), s=normalize(cross(t,uCam-p)); float w=iB.z*uFeS*pot(max(sin(3.14159*pot(clamp(u,0.,1.),1.5)),0.),.8)*(1.+.45*gn(vec3(u*3.-uK*2.,iC.w*30.,2.)))*ss(1.,.55,k)*(q<0.||q>1.?0.:1.); gl_Position=projectionMatrix*viewMatrix*vec4(p+s*w*1.7*position.z,1.); }
