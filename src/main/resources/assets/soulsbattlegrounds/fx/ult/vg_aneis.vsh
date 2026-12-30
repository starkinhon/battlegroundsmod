#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Big Bang Attack's blast: seven rings turning against each other that part, rise and thin out (from forja/vegeta-remake by mod/extrair-vegeta.js: change the page, not this file).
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
uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.12,.16,h)); k=mix(k,c,ss(.32,.36,h)); k=mix(k,d,ss(.55,.60,h)); return mix(k,e,ss(.80,.86,h)); }
vec3 pinta(float h){ if(uPal==1) return cinco(vec3(.06,.32,1.0),vec3(.14,.52,1.12),vec3(.22,.72,1.22),vec3(.50,.96,1.34),vec3(1.45,1.62,1.70),h*.92); if(uPal==2) return cinco(vec3(.24,.02,.42),vec3(.48,.07,.80),vec3(.74,.22,1.03),vec3(.96,.58,1.09),vec3(1.12,1.03,1.15),h); return cinco(vec3(.80,.36,.01),vec3(1.0,.60,.03),vec3(1.05,.82,.10),vec3(1.10,1.0,.44),vec3(1.15,1.13,.92),h); }
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
in vec4 iP,iQ,iE; uniform float uK; out vec3 vL,vN,vW; flat out vec4 vI; out float vX;
void main(){ float q=uK-iP.w, k=q/iQ.y, s=iQ.z*37., R=iQ.x, u=position.x, a=position.y; vI=vec4(q,ss(iQ.w,1.,k),s,R); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float mo=vI.y, ca=cos(a), sa=sin(a), v=6.2832*u*0.; vec3 p, n; vX=0.; float th=3.14159*u; vec3 d=vec3(sin(th)*ca,cos(th),sin(th)*sa);
 float ab=1.-exp(-q*11.), b=floor(u*7.), f=fract(u*7.); if(u>=1.){ b=6.; f=1.; } float hb=h1(vec3(b,s,3.)), so=mo*(1.4-.4*mo); float gi=(mod(b,2.)*2.-1.)*q*1.5; vec3 g=vec3(cos(a+gi)*sin(th),d.y,sin(a+gi)*sin(th)); float w=gn(g*2.+s)*.07+gn(g*5.+s)*.03; float r=(1.+w+.075*sin(3.14159*f))*(1.+so*(.10+.42*hb)); p=d*r; p.y=p.y*mix(1.,.55,so)+so*(.08+.12*b*.6*hb); p*=R*ab; n=d; vL=g; vX=f;
 vec3 X,Z; eixos(iE.xyz,X,Z); vec3 w3=iP.xyz+X*p.x+iE.xyz*p.y+Z*p.z; vN=X*n.x+iE.xyz*n.y+Z*n.z; vW=w3; gl_Position=projectionMatrix*viewMatrix*vec4(w3,1.); }
