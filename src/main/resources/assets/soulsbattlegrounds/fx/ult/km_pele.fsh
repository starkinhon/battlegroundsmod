#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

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
uniform vec4 uJ;uniform float uB;uniform float ZB; const float ZA=0.95;
#define uDi ((ZB+.42)/6.92)
in vec3 vQ,vN,vW; in float vH; out vec4 o; vec3 W; vec4 pinta(float u,float a,float h,float rim,vec3 n){ float w=gn(vec3(cos(a)*1.9,sin(a)*1.9,W.z*.75-uT*3.4)), w2=gn(vec3(cos(a)*6.5,sin(a)*6.5,W.z*1.1-uT*5.2)); float b=rim*.66+h*.95+w*.16+w2*.12;
   vec3 c=mix(vec3(.33,.52,.13),vec3(.56,.74,.22),ss(-.30,-.20,w+w2*.6)); c=mix(c,vec3(.80,.93,.42),ss(.10,.20,w+w2*.7)); c=mix(c,vec3(1.02,1.08,.80),ss(.42,.50,w+w2*.7)); c=mix(c,vec3(.98,1.02,.44),ss(.52,.58,b)); c=mix(c,vec3(1.05,.82,.12),ss(.72,.78,b)); c=mix(c,vec3(1.02,.60,.05),ss(1.12,1.2,b));
   c=mix(c,vec3(1.25,1.25,1.08),uB*ss(1.2,.2,b)); float al=mix(.42,1.,ss(.40,.62,b)); al=max(al,ss(ZB-1.1,ZB-2.6,W.z)*.93); float f=gn(vec3(W*1.5))*.8+gn(vec3(W*3.7))*.4; if(uJ.w>0.){ float s=.75-uJ.w*1.9+f*.7+.25*b; if(s<0.) discard; al*=ss(0.,.08,s); } return vec4(c,al); }void main(){ W=vW; vec3 n=normalize(vN), d=normalize(uCam-vW); float f=dot(n,d); if(f<0.) n=-n; float rim=1.-abs(f); vec4 c=pinta(vQ.x,vQ.y,vH,rim,n); c.a*=ss(.25,1.1,length(uCam-vW)); if(c.a<.01) discard; o=vec4(c.rgb*c.a,c.a*1.00); }
