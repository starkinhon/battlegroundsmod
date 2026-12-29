#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// What the strokes throw off (from forja/sukuna-remake by extrair-mod.js: change the page, not this file).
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
in vec3 iC,iD,iN; in vec4 iA,iB; uniform float uK; out vec3 vQ; flat out vec4 vI;
float viv(out float q,out float g,out float sa){ q=uK-iA.z; g=1.-pot(1.-clamp(q/.055,0.,1.),3.); sa=clamp((q-iB.y)/.3,0.,1.); return step(0.,q)*step(sa,.999); }
vec3 eixo(float s){ return iC+iD*(s*iA.x*.5)+iN*(iB.x*iA.x*(1.-s*s)); }
float perfil(float s){ float k=s-.35*sin(iA.w*7.); return pot(max(1.-s*s,0.),.75)*(.75+.35*sin(k*5.+iA.w*3.)*cos(k*2.3+iA.w)); }
in vec4 aA; in vec2 aC; out vec2 vC; out float vF; void main(){ float q,g,sa; viv(q,g,sa); vec4 h=fract(aA*vec4(1.,7.3,3.7,5.1)+iA.w*vec4(.731,1.37,2.11,.417)); float s=h.x*1.8-.9, t0=.02+.05*h.y, d=.22+.3*h.z, k=(q-t0)/d; vC=aC; vF=clamp(k,0.,1.); float sz=(k>0.&&k<1.?1.:0.)*iA.y*(.18+.42*h.w*h.w)*(1.-vF*vF)+0.; sz=min(sz,.16); vec3 alt=normalize(cross(iD,iN)); float e=1.-exp(-max(q-t0,0.)*6.); vec3 p=eixo(s)+(iN*(h.y-.4)*1.6+alt*(h.z-.5)*1.4+iD*(h.w-.5)*1.8)*e*(.35+iA.x*.12); p.y-=max(q-t0,0.)*max(q-t0,0.)*3.*h.x;
 float a=h.x*6.28+q*(h.y-.5)*18., b=h.z*6.28+q*(h.w-.5)*14.; vec3 X=normalize(vec3(cos(a),sin(a)*cos(b),sin(a)*sin(b))), Y=normalize(cross(X,vec3(sin(b),.3,cos(b)))); p+=(X*position.x*(1.+1.5*h.w)+Y*position.y)*sz; vQ=vec3(0.); vI=vec4(0.); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
