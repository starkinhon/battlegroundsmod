#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Gojo's Blue, raymarched: the orb painted as in the anime, the dust it lifts and the shell it bursts into (forja/gojo-remake).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso; uniform int uPassos; in vec2 vT; out vec4 o;

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float raio(out vec3 rd){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; if(z>=1.) return 1e4; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); return length((uIV*vec4(v.xyz/v.w,1.)).xyz-uCam); }
float grao(){ return fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); }
void sai(vec3 acc, float T){ o=vec4(mix(acc,vec3(dot(acc,vec3(.3,.55,.15))),uCinza),1.-T); }
uniform vec4 uO,uBu; uniform vec3 uNo; uniform float uGi,uQu,uCa,uPo,uSo,uMa; uniform vec3 uPe;
void faixa(float k, out vec3 c){ c=mix(vec3(.1,.38,.96),vec3(.12,.46,1.),ss(.04,.2,k)); c=mix(c,vec3(.38,.88,1.),ss(.26,.46,k)); c=mix(c,vec3(1.08,1.12,1.14),ss(.56,.9,k)); }
// o orbe da referência: miolo branco estourado, pinceladas em arco girando na borda, ciano vivo e azul fundo por fora, sem contorno
vec4 orbe(vec3 rd, float cena, out float te){ float R=max(uO.w,.001); vec3 c0=uO.xyz-uCam; float tc=dot(c0,rd); vec3 v=(rd*tc-c0)/R; float r=length(v); te=1e9; if(r>2.3||uSo<.01||tc<-R) return vec4(0.);
 te=tc-R*sqrt(max(1.-r*r,0.)); float vis=ss(-.12-.85*ss(.75,1.05,r),.1,(cena-te)/R); if(vis<=0.) return vec4(0.); te=max(te,0.);
 vec3 z=normalize(c0), X=normalize(cross(z,vec3(.02,1.,.03))), Y=cross(X,z); vec2 u=vec2(dot(v,X),dot(v,Y))/max(r,.001);
 float g=uGi*.9, a1=g+1.3*r, a2=g*.62-1.1*r; vec2 p1=mat2(cos(a1),-sin(a1),sin(a1),cos(a1))*u, p2=mat2(cos(a2),-sin(a2),sin(a2),cos(a2))*u;
 float n1=gn(vec3(p1*1.5,r*1.3-uQu*.22)), n2=gn(vec3(p2*2.3,r*2.9+4.+uQu*.17)), n3=gn(vec3(p1*1.2+3.,r*7.5+uQu*.1));
 float q=r*(1.+(.24-.1*ss(.95,1.4,r))*n1*ss(.2,.8,r))+n2*.12*ss(.5,.85,r)*ss(1.7,1.,r)+n3*.09*ss(.45,.8,r)*ss(1.5,1.,r);
 vec3 col=mix(vec3(1.6,1.62,1.63),vec3(.82,1.02,1.04),ss(.64,.76,q)); col=mix(col,vec3(.46,.93,1.),ss(.76,.96,q)); col=mix(col,vec3(.03,.76,1.),ss(.94,1.14,q)); col=mix(col,vec3(.02,.42,.95),ss(1.2,1.5,q)); col=mix(col,vec3(.02,.2,.78),ss(1.42,1.85,q));
 col=mix(col,vec3(.8,1.02,1.05),ss(.02,.28,n3)*ss(.62,.76,r)*ss(1.16,.94,r)*.75); float tr=ss(.055,.0,abs(n3-.12))*ss(.0,.3,n2)*ss(.58,.74,r)*ss(1.08,.9,r); col=mix(col,vec3(.34,.8,.95),tr*.7); // risco fino de pincel
 col=mix(col,mix(vec3(1.25,1.4,1.5),mix(vec3(.05,.55,1.05),vec3(.0,.11,.95),ss(.62,1.2,q)),ss(.16,.55,q)),uMa*.92);
 float al=ss(2.25,1.1,q); al=mix(al,al*al,.5)*ss(2.3,1.8,r); return vec4(col,al*vis*min(uSo*1.5,1.)); }
void main(){ vec3 rd; float cena=raio(rd); vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), h=b*b-dot(oc,oc)+uVS.w*uVS.w; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(t1<=t0) return;
 float R=max(uO.w,.001); float te; vec4 orb=orbe(rd,cena,te); bool falta=orb.a>0.; float T=1.; vec3 acc=vec3(0.); float t=t0, gr=grao(); bool pri=true;
 if(uPo>.01||uBu.x>=0.) for(int i=0;i<96;i++){ if(falta&&t>=te){ acc+=T*orb.a*orb.rgb; T*=1.-orb.a; falta=false; } if(i>=uPassos||T<.03||t>=t1) break; vec3 w=uCam+rd*t, p=(w-uO.xyz)/R; float r=length(p);
  float passo=.3; if(uBu.x>=0.) passo=.13; float al=uO.y-uPe.y, u=(w.y-uPe.y)/max(al,.1), rh=length(w.xz-uO.xz), Rf=mix(5.4,R*.5,pot(clamp(u,0.,1.),.42)); bool po=uPo>.01&&u>-.05&&u<.72&&abs(rh-Rf*.92)<2.6; if(po) passo=min(passo,.26); else if(uBu.x<0.) passo=.6; passo*=R; if(pri){ passo*=gr; pri=false; } float D=0.; vec3 C=vec3(0.);
  // chão sendo puxado: poeira que sobe torcida até a bola
  { if(po){ vec2 q=w.xz-uO.xz; float an=atan(q.y,q.x)+1.5*log(rh+.3)-uGi*.8; vec3 z=vec3(cos(an)*2.4,w.y*.42-uQu*1.6,sin(an)*2.4); float n=gn(z)*.7+gn(z*2.3+2.)*.45; float e=abs(rh-Rf*(.88+.12*sin(an*2.)))/(.5+1.1*(1.-u)); float d=ss(.0,.3,n+.38-e*.42)*ss(1.15,.4,e)*uPo*ss(.72,.4,u)*ss(-.05,.06,u); if(d>.003){ float lu=exp(-length(w-uO.xyz)*.17); vec3 c=mix(vec3(.36,.31,.27),vec3(.66,.6,.53),floor(ss(-.1,.7,n)*3.+.5)/3.); c=mix(c,c*vec3(.6,.82,1.1),.6*uDark+.2)+vec3(.08,.36,.8)*lu*.7; d*=2.6/R; C=(C*D+c*d)/(D+d); D+=d; } } }
  // estouro do fim: uma casca que abre e rasga
  if(uBu.x>=0.&&abs(r*R-uBu.y)<uBu.y*.24+uBu.z*2.4){ float q=length(w-uO.xyz), e=uBu.y, li=uBu.x; vec3 dr=(w-uO.xyz)/max(q,.01); vec3 zz=dr*(5.2-li*1.6)+dr*q*.05; float n=gn(zz+uBu.w)*.85+gn(zz*2.6+uBu.w*2.)*.55+gn(zz*6.1)*.25; float s=(q-e*(1.+.3*n))/uBu.z; float d=exp(-s*s*(s>0.?5.:.4))*ss(li*1.15-.42,li*1.15-.24,n+.08); if(d>.004){ float ca=.46-li*.8+n*.62+.3*exp(-s*s*8.); vec3 c; faixa(ca,c); d*=1.9/R*(1.-li*.5); C=(C*D+c*1.15*d)/(D+d); D+=d; } }
  if(D>.002){ float a=1.-exp(-D*passo/R*2.1); acc+=T*a*C; T*=1.-a; } t+=passo; }
 if(falta){ acc+=T*orb.a*orb.rgb; T*=1.-orb.a; }
 o=vec4(acc,1.-T); o.rgb=mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza); }
