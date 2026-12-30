#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The ground's energy turning its way up to his hand (from forja/goku-remake by mod/extrair-goku.js: change the page, not this file).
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
uniform int uPal; vec3 tons(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.08,.20,h)); k=mix(k,c,ss(.27,.39,h)); k=mix(k,d,ss(.50,.62,h)); return mix(k,e,ss(.76,.90,h)); }
vec3 ki(float h){ if(uPal==1) return tons(vec3(.27,.008,.02),vec3(.70,.035,.035),vec3(1.0,.19,.10),vec3(1.06,.60,.40),vec3(1.16,1.07,.99),h); if(uPal==2) return tons(vec3(.08,.30,.70),vec3(.20,.56,.96),vec3(.46,.82,1.04),vec3(.78,.96,1.07),vec3(1.12,1.14,1.14),h); return tons(vec3(.015,.09,.42),vec3(.03,.29,.88),vec3(.12,.62,1.02),vec3(.52,.90,1.06),vec3(1.12,1.13,1.14),h); }
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
const vec4 FORA=vec4(2.,2.,2.,1.);
in vec4 aA,aB; uniform float uK; uniform vec3 uC,uAlvo; out vec3 vQ; flat out vec2 vI; vec3 ca(float q){ float a=aA.x+q*aA.z*6.28318, r=aA.y*pot(1.-q,.95)*(1.-.25*q); vec3 b=mix(uC,uAlvo,q*q*(3.-2.*q)); b.y=mix(uC.y+aB.w,uAlvo.y,pot(q,1.25)); return b+vec3(cos(a)*r,0.,sin(a)*r); } void main(){ float k=(uK-aB.x)/aB.y, s=aA.w; vI=vec2(k,s); vQ=vec3(0.); if(k<=0.||k>=1.){ gl_Position=FORA; return; } float u=position.x, a=position.y, hd=k*1.42, q=clamp(hd-.42*(1.-u),0.,1.); vec3 p=ca(q), t=normalize(ca(min(q+.01,1.))-ca(max(q-.01,0.))+1e-5), x=lado(t), y=cross(t,x); float w=aB.z*pot(sin(3.14159*pot(u,1.7)),.8)*(1.+.5*gn(vec3(u*4.-uK*3.,s*9.,1.)))*(1.-.55*q); if(hd-.42*(1.-u)<0.||hd-.42*(1.-u)>1.) w=0.; vec2 c=vec2(cos(a),sin(a)); p+=(x*c.x+y*c.y*.5)*w; vQ=vec3(u,c); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
