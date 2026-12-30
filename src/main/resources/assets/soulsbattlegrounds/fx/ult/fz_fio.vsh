#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Freeza Poder Total's threads of ki: each with its own path, turn, thickness and moment (from forja/freeza-boss-remake by mod/extrair-freeza.js: change the page, not this file).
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
uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.10,.15,h)); k=mix(k,c,ss(.29,.34,h)); k=mix(k,d,ss(.52,.58,h)); return mix(k,e,ss(.80,.88,h)); }
vec3 pinta(float h){ if(uPal==1) return cinco(vec3(.085,.008,.13),vec3(.33,.03,.52),vec3(.62,.10,.86),vec3(.90,.44,1.02),vec3(1.12,.98,1.14),h); if(uPal==2) return cinco(vec3(.60,.11,.01),vec3(.95,.31,.015),vec3(1.02,.57,.04),vec3(1.06,.83,.22),vec3(1.16,1.08,.82),h); if(uPal==3) return cinco(vec3(.26,.01,.17),vec3(.80,.06,.52),vec3(1.02,.26,.80),vec3(1.06,.68,.97),vec3(1.14,1.05,1.12),h); if(uPal==5) return cinco(vec3(.34,.00,.20),vec3(.80,.02,.42),vec3(1.03,.22,.66),vec3(1.06,.66,.93),vec3(1.15,1.05,1.12),h); if(uPal==6) return cinco(vec3(.045,.004,.085),vec3(.15,.015,.27),vec3(.62,.03,.52),vec3(1.06,.34,.82),vec3(1.16,.98,1.10),h); if(uPal==7) return cinco(vec3(.24,.012,.02),vec3(.68,.05,.015),vec3(1.02,.27,.015),vec3(1.08,.64,.10),vec3(1.18,1.04,.66),h);
if(uPal==4) return cinco(vec3(.50,.46,.62),vec3(.68,.65,.80),vec3(.83,.81,.93),vec3(.95,.94,1.02),vec3(1.06,1.05,1.10),h); return cinco(vec3(.11,.02,.32),vec3(.27,.06,.72),vec3(.50,.22,1.),vec3(.78,.60,1.04),vec3(1.10,1.05,1.14),h); }
uniform vec3 uLug; uniform float uLim;
in vec4 aA,aB,aC; uniform float uK,uPresa; uniform vec3 uAlvo; out vec3 vQ; flat out float vS; flat out float vK;
vec3 cam_(float q){ vec3 b=aB.xyz+uAlvo*uPresa, d=b-aA.xyz; float L=length(d)+1e-4; d/=L; vec3 x=normalize(cross(abs(d.y)>.9?vec3(1.,0.,0.):vec3(0.,1.,0.),d)), y=cross(d,x); float s=aA.w, e=q*q*(1.6-.6*q); float a=s*6.28+q*aB.w, r=L*.24*sin(3.14159*pot(q,.8))*step(.01,abs(aB.w)); vec3 p=mix(aA.xyz,b,mix(q,e,uPresa))+(x*cos(a)+y*sin(a))*r; p+=(vec3(gn(vec3(q*2.2,s*37.,uK*.5)),gn(vec3(q*2.2+9.,s*37.,uK*.5)),gn(vec3(q*2.2+17.,s*37.,uK*.5))))*L*.10*(1.-q*uPresa); return p; }
void main(){ float k=(uK-aC.x)/aC.y, s=aA.w, u=position.x; vK=k; vS=s; if(k<=0.||k>=1.||aC.x>uLim){ gl_Position=vec4(2.,2.,2.,0.); vQ=vec3(0.); return; } float q=clamp(k*(1.+aC.z)-aC.z*(1.-u),0.,1.), q2=clamp(k*(1.+aC.z)-aC.z*(1.-u)+.02,0.,1.); if(q2<=q) q=q2-.02; vec3 p=cam_(q), t=normalize(cam_(q2)-p+1e-5);
 float g=s*21.+u*3.5+uK*2.; vec3 x=normalize(cross(abs(t.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),t)), y=cross(t,x); vec3 X=x*cos(g)+y*sin(g), Y=cross(t,X); float w=aC.w*pot(max(sin(3.14159*pot(u,1.5)),0.),.7)*(.62+.75*gn(vec3(u*5.+s*40.,uK*1.4,s*9.))+.45*gn(vec3(u*13.,uK*2.4,s*31.)));
 float vis=ss(0.,.1,k)*ss(1.,.72,k); float real=k*(1.+aC.z)-aC.z*(1.-u); if(real<0.||real>1.) vis=0.; w*=vis; float a=position.y; p+=X*cos(a)*w+Y*sin(a)*w*.42; vQ=vec3(u,cos(a),sin(a)); gl_Position=projectionMatrix*viewMatrix*vec4(p+uLug,1.); }
