#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform float uCob;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 vapor(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.50,.57,.67),vec3(.80,.86,.92),ss(.05,.5,s)),vec3(1.03,1.03,1.01),ss(.5,.95,s)); }
vec3 terra(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.33,.27,.21),vec3(.68,.59,.47),ss(.05,.5,s)),vec3(.98,.93,.82),ss(.5,1.,s)); }

float hs(float n){ return fract(sin(n*127.1+311.7)*43758.5453); }
vec3 sombra(vec3 c){ return c*mix(vec3(1.),vec3(.30,.36,.52),(1.-uDia)); }
// espinhos soltos numa grade torta (q.y dá a volta em Nv casas): cada um com altura, lugar e hora dele. Devolve 0 a 1
float espinhos(vec2 q,float Nv,float sem,float vel){ vec2 c=floor(q), f=q-c; float m=0.; for(int i=-1;i<=1;i++) for(int j=-1;j<=1;j++){ vec2 g=c+vec2(i,j); float w=mod(g.y,Nv), id=g.x*17.3+w*41.7+sem; float ph=uT*vel*(.7+.6*hs(id+3.))+hs(id), k=fract(ph), n=floor(ph); float a=hs(id+n*7.1), b=hs(id+n*3.7+9.), h=(.25+.75*hs(id+n*5.3+2.))*sin(3.14159*pot(k,.6)); vec2 o=vec2(i,j)+vec2(.15+.7*a,.15+.7*b)-f; float d=length(o*vec2(.8,1.)); m=max(m,h*pot(max(1.-d*1.12,0.),1.35)); } return m; }
uniform vec4 uJ;uniform vec4 uRa;const vec3 MA=vec3(0.,1.62,1.25);in vec3 vQ,vN,vW; in float vH; out vec4 o; vec3 W; vec4 pinta(float u,float a,float h,float rim,vec3 n){ float q=1.-rim; if(uRa.z>1.5) return vec4(vec3(.02,.42,.95),pot(q,2.4)*.26*uRa.y);
   vec3 g=vec3(W.z*.20-uT*6.,cos(a)*2.1,sin(a)*2.1), g2=vec3(W.z*.38-uT*11.,cos(a)*4.6,sin(a)*4.6); float f=gn(g), f2=gn(g2+f), ve=pot(max(1.-abs(f)*3.4,0.),2.2)*.75+pot(max(1.-abs(f2)*3.,0.),3.)*.65; float pu=.90+.14*sin(W.z*1.1-uT*38.)*sin(W.z*.37-uT*19.);
   if(uRa.z<.5) return vec4(mix(vec3(.24,1.0,1.32),vec3(1.24,1.40,1.45),ss(.25,.85,q+f*.18+ve*.12))*pu,ss(.0,.85,q+f*.12)*.74*uRa.y);
   vec3 c=mix(vec3(.01,.26,.92),vec3(.03,.63,1.0),ss(.1,.75,q+f*.3)); c=mix(c,vec3(.66,1.24,1.38),clamp(ve,0.,1.)*ss(.05,.35,q)); return vec4(c*pu,(ss(0.,.50,q)*(.44+.22*f)+ve*.40*ss(.02,.3,q))*uRa.y); }void main(){ W=vW; vec3 n=normalize(vN), d=normalize(uCam-vW); float f=dot(n,d); if(f<0.) n=-n; float rim=1.-abs(f); vec4 c=pinta(vQ.x,vQ.y,vH,rim,n); c.a*=ss(.25,1.1,length(uCam-vW)); if(c.a<.01) discard; o=vec4(c.rgb*c.a,c.a*uCob); }
