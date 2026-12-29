#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Strokes of ink with a body, each with its own curve, width, bristles and moment (from forja/sukuna-remake by extrair-mod.js: change the page, not this file).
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
in vec3 iC,iD,iN; in vec4 iA,iB; uniform float uK; out vec3 vQ; flat out vec4 vI; flat out float vCl;
float viv(out float q,out float g,out float sa){ q=uK-iA.z; g=1.-pot(1.-clamp(q/.055,0.,1.),3.); sa=clamp((q-iB.y)/.3,0.,1.); return step(0.,q)*step(sa,.999); }
vec3 eixo(float s){ return iC+iD*(s*iA.x*.5)+iN*(iB.x*iA.x*(1.-s*s)); }
float perfil(float s){ float k=s-.35*sin(iA.w*7.); return pot(max(1.-s*s,0.),.75)*(.75+.35*sin(k*5.+iA.w*3.)*cos(k*2.3+iA.w)); }
uniform float uBorda; void main(){ float q,g,sa; float v=viv(q,g,sa); float s=mix(-1.,2.*g-1.,position.x*.5+.5), c=position.y; float r=iA.y*perfil(s)*(1.-.35*sa); vec3 lado=iN, alt=normalize(cross(iD,iN)); float cc=cos(c), sc=sin(c); vec3 no=normalize(lado*cc*.5+alt*sc);
 vec3 p=eixo(s)+lado*(cc*r)+alt*(sc*r*.42); p+=lado*sign(cc+.001)*sa*iA.y*.55*(1.-s*s); p.y-=sa*sa*.12;
 if(uBorda>0.){ float e=iA.y*uBorda*(.5+.5*pot(max(1.-s*s,0.),.3))*(1.+.6*gn(vec3(s*iA.x*2.3+iA.w,c,iA.w))); e=max(e,distance(p,uCam)*.0017); p+=no*e+iD*sign(s)*e*3.*ss(.9,1.,abs(s)); }
 vQ=vec3(s,cc,c); vI=vec4(q,sa,iA.w,iB.z); float cl_=uK-iB.w; vCl=iB.w<=0.||cl_<0.?0.:cl_<.075?1.:exp(-(cl_-.075)*12.); vec4 w=vec4(p,1.); gl_Position=v>.5?projectionMatrix*viewMatrix*w:vec4(2.,2.,2.,0.); }
