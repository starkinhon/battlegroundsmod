#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Dust that rolls out along the ground, thin (from forja/inumaki-remake by mod/extrair-inumaki.js: change the page, not this file).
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
vec3 voz(float h,float p){ vec3 a,b,c; if(p<.5){ a=vec3(.055,.012,.17); b=vec3(.40,.10,1.12); c=vec3(1.02,.62,1.55); } else if(p<1.5){ a=vec3(.17,.15,.42); b=vec3(.52,.44,1.10); c=vec3(1.12,1.0,1.46); } else { a=vec3(.13,.004,.018); b=vec3(1.02,.05,.10); c=vec3(1.62,.52,.40); } vec3 k=mix(a,b,ss(0.,.45,h)); k=mix(k,c,ss(.42,.85,h)); return mix(k,vec3(1.75,1.62,1.85),ss(.88,1.25,h)); }
in vec4 aP; in vec3 aC; uniform vec4 uPo; out vec4 vQ; out vec3 vW,vN; void main(){ float q=uPo.x-aP.w,k=q/uPo.y,v=position.y,u=aC.z; vQ=vec4(u,v,k,0.); if(q<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float g=1.-exp(-k*4.),n0=gn(vec3(u*.35,v*1.3,q*1.1)),n1=gn(vec3(u*.9,v*2.1+q,3.)); float h=uPo.z*(.25+.85*g)*(.75+.7*n0); float e=v*(1.35+.5*g+.35*n1); vec2 d=aC.xy; vec3 p=aP.xyz+vec3(d.x,0.,d.y)*(uPo.w*g+h*(1.-cos(e))*.8+n1*.25*h); p.y+=.06+h*sin(e*.85)+n0*.15*h*v; vW=p; vN=normalize(vec3(-d.x*cos(e*.85),sin(e)+.15,-d.y*cos(e*.85))); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
