#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The kunai and the paper tied to it, with our own seal painted on it (from forja/shikamaru-remake by mod/extrair-shika.js: change the page, not this file).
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
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
const vec4 FORA=vec4(2.,2.,2.,1.);

float hs(float n){ return fract(sin(n*127.1+311.7)*43758.5453); }
float tri(float x){ return abs(fract(x)-.5)*4.-1.; }
// serrote: pontas que apontam pra frente, cada uma com tamanho e lugar dela
float dentes(float s,float cel,float sem){ float x=s/cel; x+=.33*sin(x*1.7+sem)+.21*sin(x*.73+sem*2.); float i=floor(x), f=x-i; return pot(f,1.9)*(.2+.8*hs(i*3.1+sem*7.3))*step(.2,hs(i*7.7+sem*5.1)); }
// estrela de pontas em volta de um ponto (r negativo por dentro)
float estrela(vec2 p,float R,float n,float sem,float gira){ float a=atan(p.y,p.x)+gira, x=a/6.28318*n; x+=.30*sin(a*2.+sem)+.18*sin(a*5.+sem*3.); float i=mod(floor(x),n), f=abs(fract(x)-.5)*2.; return R*(.50+.62*pot(1.-f,1.8)*(.25+.75*hs(i*5.3+sem)))-length(p); }
// d = distância até a beirada (positivo dentro), q = lugar pro fiapo correr, br = força da beirada, esp = largura da penumbra.
// Sombra de verdade: não acende nada, só escurece o chão. Miolo quase preto, penumbra curta em volta e um fiapo cinza bem fraco correndo
vec4 tinta(float d,vec2 q,float br,float al,float esp){ float a=ss(-.014,.014,d); float n=gn(vec3(q.x*.8,q.y*3.6,2.)), n2=gn(vec3(q.x*1.7,q.y*8.,7.)); float fi=pot(1.-min(abs(n*1.7+n2*.5),1.),7.); float ln=exp(-abs(d-.016)/(.016*esp)); vec3 c=vec3(.006)+vec3(.040)*fi*ss(.02,.20,d)+vec3(.052)*ln*min(br,2.)*mix(.35,1.,(1.-uDia));
 float som=exp(min(d,0.)/(.15*esp))*.52*ss(-.42,-.25,d); float A=max(a*.95,som); return vec4(c*a,A)*al; }
in vec4 iA,iB,iC,iD; in vec3 normal; uniform float uPapel; out vec3 vN,vW,vO; flat out vec4 vC,vD; void main(){ vC=iC; vD=iD; vO=position; float E=iA.w; vec3 t=normalize(iB.xyz), x=lado(t), y=cross(t,x); vec3 p; if(uPapel<.5){ p=iA.xyz+(x*position.x+y*position.z-t*position.y)*E; vN=x*normal.x+y*normal.z-t*normal.y; }
 else { vec3 H=normalize(iC.xyz), F=vec3(sin(iB.w),0.,cos(iB.w)), X=normalize(cross(H,F)), Z=cross(X,H); float q=position.y, s=iD.y*17., on=.10*sin(q*5.-uT*(7.+3.*hs(s))+s)*q*(.6+.9*iD.w)+.05*sin(q*9.+position.x*3.-uT*11.+s)*q, cu=.16*(hs(s+2.)-.3)*position.x*position.x*4.; vec3 ar=iA.xyz-t*.60*E; p=ar+(X*position.x*.40+H*(q*.80+.03)+Z*(on+cu*.4*q))*E; vN=normalize(Z-H*cos(q*5.-uT*8.+s)*.45*q+X*cu*position.x*3.); }
 vW=p; gl_Position=E<.01?FORA:projectionMatrix*viewMatrix*vec4(p,1.); }
