#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform vec4 uO; uniform vec3 uNo; uniform float uGi,uQu,uGr,uAp,uEs; in vec3 vW; out vec4 o;
vec4 braco(vec2 q, float cam){ float ro=length(q); if(ro<.55||ro>13.5) return vec4(0.); float an=atan(q.y,q.x), lr=log(ro), ph=an+1.55*lr*(.8+.2*cam)-uGi*(1.+.06*cam)+cam*1.9; const float N=5.; float a=ph*N/6.28318, id=floor(a), f=a-id-.5; id=mod(id,N); float h=h1(vec3(id,cam+2.,7.)), h2=h1(vec3(id+9.,cam,3.)); f+=(h2-.5)*.4;
 float L=mix(5.,12.5,h)*uGr, s=(ro-.7)/max(L,.01); if(s>1.05) return vec4(0.); vec2 z=vec2(cos(ph),sin(ph))*2.2; float n=gn(vec3(z*1.2+id*3.,lr*2.6-uQu))*.8+gn(vec3(z*3.1,lr*6.-uQu*1.7+cam))*.5+gn(vec3(z*6.5,lr*13.-uQu*2.4))*.22;
 float w=mix(1.25,.03,pot(clamp(s,0.,1.),.65))*(.75+.6*h2)*(.4+.6*uGr); float di=abs(f)*ro*6.28318/N; float e=(w-di)/w+n*(.5+1.1*s); float c=ss(.0,.14,e)*ss(1.04,.75,s+n*.2); if(c<.004) return vec4(0.);
 float q2=e-.55*s; vec3 k=mix(vec3(.12,0.,.02),vec3(.62,.01,.05),ss(.04,.22,q2)); k=mix(k,vec3(1.,.07,.12),ss(.26,.4,q2)); k=mix(k,vec3(1.15,.52,.55),ss(.66,.8,q2)); k=mix(k,vec3(1.4,1.15,1.15),ss(1.02,1.16,q2)); return vec4(k,c); }
void main(){ float R=uO.w; vec3 rd=normalize(vW-uCam), ro=(uCam-uO.xyz)/R; vec3 N=normalize(uNo), X=normalize(cross(N,vec3(.13,.2,1.))), Y=cross(N,X); float b=dot(ro,rd), dc=length(ro-rd*b), h=1.-dc*dc; vec4 A=vec4(0.); float tE=h>0.?-b-sqrt(h):1e9; float dn=dot(rd,N), sg=dn>0.?1.:-1.; bool esf=false;
 for(int i=0;i<4;i++){ float al=(float(i)-1.)*.55*sg, tp=(al-dot(ro,N))/(abs(dn)<.04?.04*sg:dn); if(!esf&&(i==3||tE<tp)){ esf=true; if(h>0.){ vec3 p=ro+rd*tE; float g=uGi*1.3; vec3 q=p; q.xz=mat2(cos(g),-sin(g),sin(g),cos(g))*q.xz; float n=gn(q*2.2+uQu*.3)+gn(q*5.)*.45; float fr=1.-sqrt(h); float t=1.12-fr*1.1+n*.3; vec3 c=mix(vec3(.5,.0,.04),vec3(1.,.08,.13),ss(.1,.3,t)); c=mix(c,vec3(1.1,.55,.57),ss(.44,.58,t)); c=mix(c,vec3(1.6,1.4,1.4),ss(.7,.85,t)); float a=ss(0.,.12,h); A.rgb+=(1.-A.a)*a*c; A.a+=(1.-A.a)*a; } }
  if(i<3&&uGr>.01){ vec3 p=ro+rd*tp; vec4 k=braco(vec2(dot(p,X),dot(p,Y)),float(i)); k.a*=ss(.03,.12,abs(dn))*(i==1?1.:.8); A.rgb+=(1.-A.a)*k.a*k.rgb; A.a+=(1.-A.a)*k.a; } }
 float ha=exp(-dc*.9)*.75+exp(-dc*(.42-.16*uGr))*.3*(.4+.6*uGr); A.rgb+=(1.-A.a)*vec3(1.,.05,.1)*ha*ss((13.5),(13.5)*.55,dc); A*=uAp; if(A.a+A.r<.004) discard; o=A; }
