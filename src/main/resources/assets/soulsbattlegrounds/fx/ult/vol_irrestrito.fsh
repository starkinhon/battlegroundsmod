#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Unlimited Purple, painted by ray: the two forces winding into each other, the Purple boiling, the blast that tears as it opens (forja/gojo-remake).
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
uniform vec4 uO,uIm,uRx,uBl,uGo; uniform float uGi,uQu,uSo,uMa,uVo; uniform vec3 uC;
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

void base(out vec3 X, out vec3 Y){ vec3 z=normalize(uC-uCam); X=normalize(cross(z,vec3(.02,1.,.03))); Y=cross(X,z); }
vec3 verm(vec3 c){ float m=max(c.r,max(c.g,c.b)), w=min(c.r,min(c.g,c.b)); return mix(vec3(1.05,.05,.1)*m,vec3(m,m*.95,m*.94),ss(.35,1.05,w)); }
// as duas forças se enrolando: dois bracos rasgados, um de cada cor, fechando no meio
vec4 bracos(vec3 rd, float cena, out float te){ vec3 c0=uC-uCam; float tc=dot(c0,rd); vec3 v=rd*tc-c0; float r=length(v), S=uIm.y; te=tc; if(tc<0.||r>S*1.25||uIm.z<.01) return vec4(0.); vec3 X,Y; base(X,Y); vec2 p=vec2(dot(v,X),dot(v,Y)); float q=r/S, lr=log(q+.03), ph=atan(p.y,p.x)+2.3*lr-uGi*1.7; vec2 z=vec2(cos(ph),sin(ph));
 float n=gn(vec3(z*1.5,lr*1.9+uQu*1.5))*.75+gn(vec3(z*3.3,lr*4.6+uQu*2.6))*.45+gn(vec3(z*7.,lr*10.+uQu*3.5))*.22; float e=abs(z.x)-.5+n*.62-.45*ss(.35,1.1,q)+.5*ss(.4,.08,q); float d=ss(0.,.22,e)*ss(1.12,.72,q+n*.16)*uIm.z*ss(-.8,1.2,cena-tc); if(d<.004) return vec4(0.);
 float k=e+.35*ss(.7,.1,q), s=ss(-.12,.12,z.x+n*.1); vec3 a=mix(vec3(.01,.1,.7),vec3(.03,.5,1.05),ss(.1,.3,k)); a=mix(a,vec3(.55,1.,1.15),ss(.5,.72,k)); a=mix(a,vec3(1.25),ss(.86,1.05,k)); vec3 b=mix(vec3(.4,0.,.04),vec3(1.05,.06,.11),ss(.1,.3,k)); b=mix(b,vec3(1.25,.55,.5),ss(.5,.72,k)); b=mix(b,vec3(1.4,1.2,1.15),ss(.86,1.05,k)); vec3 c=mix(a,b,s); c=mix(c,vec3(.62,.12,1.15),(1.-abs(s*2.-1.))*.8+.55*ss(.5,.1,q)*uIm.x); return vec4(c,d*.94); }
// o Roxo: superfície fervendo, borda de línguas em vez de contorno, e o brilho saindo dela
vec4 roxa(vec3 rd, float cena, out float te){ float R=uRx.x; te=1e9; if(R<.05) return vec4(0.); vec3 oc=(uCam-uC)/R; float b=dot(oc,rd), cc=dot(oc,oc), h=b*b-cc+1.; vec3 v=oc-rd*b; float r=length(v); bool den=cc<1.; if(!den&&(r>2.4||b>0.)) return vec4(0.); float g=uGi*.35; mat2 m=mat2(cos(g),-sin(g),sin(g),cos(g)); float hh=sqrt(max(h,0.)); te=den?.3:-b*R-hh*R; float vis=ss(-.1,.12,(cena-te)/R); if(vis<=0.) return vec4(0.);
 vec3 p=oc+rd*(den?-b+hh:-b-hh); if(h<0.) p=v/r; p.xz=m*p.xz; vec3 wq=vec3(gn(p*1.6+uQu*.35),gn(p*1.6+7.-uQu*.3),gn(p*1.6+13.)); float n=gn(p*2.1+wq*.8+vec3(0.,-uQu*.5,0.))*.75+gn(p*4.6+wq*1.1-uQu*.6)*.42+gn(p*10.5+wq*1.6)*.24; float mu=den?.5:hh;
 float t=.04+.8*pot(mu,3.2)+n*(.5-.12*mu)+uRx.y; vec3 c=mix(vec3(.13,.015,.34),vec3(.36,.05,.86),ss(.12,.3,t)); c=mix(c,vec3(.68,.2,1.12),ss(.44,.6,t)); c=mix(c,vec3(.86,.42,1.25),ss(.74,.9,t)); c=mix(c,vec3(1.2,.95,1.4),ss(1.02,1.2,t));
 float vv=pot(max(1.-abs(gn(p*2.3+wq*.9+uQu*.25))*2.4,0.),7.)*(.4+.6*ss(-.1,.4,wq.x)); c=mix(c,vec3(1.35,1.1,1.5),vv*.6);
 float ed=.97+n*.1*uRx.z+.03*gn(vec3(p.xy*7.,uQu*2.)), a=den?.93:ss(ed+.012,ed-.05,r); float fo=max(r-ed,0.); float ha=(exp(-fo*3.4)*.8+exp(-fo*11.)*.2)*ss(2.1,1.15,r)*(den?0.:1.); vec4 o1=vec4(mix(mix(vec3(.3,.03,.85),vec3(.7,.25,1.2),exp(-fo*9.)),c,a),a+(1.-a)*ha); o1.a*=vis; return o1; }
// a explosão: cascas que rasgam enquanto abrem, e embaixo a parede de poeira. O Gojo e quem está na sombra dele não são tocados
void explode(vec3 rd, float cena, inout vec3 acc, inout float T){ float b=uBl.x, li=uBl.y, fo=uBl.z; vec3 oc=uCam-uC; float bb=dot(oc,rd), cc=dot(oc,oc), hb=bb*bb-cc+b*b; vec3 gd=normalize(uGo.xyz-uC); float dg=length(uGo.xyz-uC);
 float L=0.; if(hb>0.){ float s=sqrt(hb); L=max(min(-bb+s,cena)-max(-bb-s,0.),0.); }
 for(int i=0;i<6;i++){ int k=i<3?i:5-i; float Rk=b*(1.-.075*float(k)), h=bb*bb-cc+Rk*Rk; if(i==3&&L>0.){ float a=(1.-exp(-L*uBl.w))*.8; acc+=T*a*mix(vec3(.36,.1,.72),vec3(.8,.45,1.1),exp(-li*3.)); T*=1.-a; } if(h<0.) continue; float t=-bb+(i<3?-1.:1.)*sqrt(h); if(t<.2||t>cena) continue; vec3 p=uCam+rd*t, dr=(p-uC)/Rk; float sm=float(k)*3.7;
  float n=gn(dr*5.+sm-vec3(0.,li*2.2,0.))*.7+gn(dr*12.+sm*2.-li)*.45+gn(dr*27.+sm)*.3+gn(p*.42)*.2; float y=p.y+n*7.; float po=ss(17.,3.,y)*ss(.02,.22,li); float ra=ss(li*1.35-.62,li*1.35-.3,n+.12*float(k==0)), e=1.-li*1.25+n*.55;
  vec3 c=mix(vec3(.13,.02,.32),vec3(.38,.06,.88),ss(.05,.3,e)); c=mix(c,vec3(.72,.24,1.15),ss(.5,.68,e)); c=mix(c,vec3(1.05,.75,1.3),ss(.84,1.,e)); c=mix(c,vec3(1.5,1.4,1.55),ss(1.12,1.3,e)); float lz=floor(ss(-.6,.7,n+(p.y-4.)*.03)*3.+.5)/3.; vec3 d=mix(vec3(.24,.19,.27),vec3(.72,.63,.68),lz)+vec3(.45,.12,.8)*exp(-li*3.5)*.7; c=mix(c,d,po);
  float a=mix(ra*(k==0?.8:.5)*(1.-ss(.55,1.,li)),ss(-.55,.1,n+.45-y*.022)*.85,po)*fo; a*=clamp(.62/max(abs(dot(rd,dr)),.3),.6,1.5)*ss(.6,7.,t); if(Rk>dg-1.5&&dot(dr,gd)>0.) a*=ss(.055,.12,length(cross(dr,gd))+n*.012); a=clamp(a,0.,1.); acc+=T*a*c; T*=1.-a; }
 // o Infinito dele: a energia escorre em volta sem encostar
 if(uGo.w>.01){ vec3 o2=uCam-uGo.xyz; float R=2.1, b2=dot(o2,rd), h2=b2*b2-dot(o2,o2)+R*R; if(h2>0.){ float s=sqrt(h2), t=-b2+s; if(t>0.&&t<cena+1.5){ vec3 q=(o2+rd*t)/R; float fr=1.-s/R, la=dot(q,gd), an=atan(q.y,q.x); float n=gn(vec3(cos(an)*3.,sin(an)*3.,la*1.4-uT*7.)), a=ss(.5,1.,fr+n*.34)*uGo.w*.42*ss(R*1.1,R*2.2,length(o2)); acc+=T*a*vec3(.9,.72,1.25); T*=1.-a*.6; } } } }
void main(){ vec3 rd; float cena=raio(rd), T=1.; vec3 acc=vec3(0.); float tA=1e9, tB=1e9; vec4 A=vec4(0.), B=vec4(0.);
 if(uBl.x>0.){ explode(rd,cena,acc,T); sai(acc,T); return; }
 if(uSo>.01){ A=orbe(rd,cena,tA); if(A.a>0.&&uIm.x>0.){ vec3 X,Y; base(X,Y); vec3 c0=uC-uCam, v=rd*dot(c0,rd)-c0; float r=length(v)/max(uO.w,.01), a=atan(dot(v,Y),dot(v,X))+1.2*r-uGi*1.7; float s=cos(a)+gn(vec3(cos(a)*2.,sin(a)*2.,r*2.-uQu))*.35; float m=ss(-.15,.15,s-1.2+1.2*ss(0.,.18,uIm.x)); A.rgb=mix(A.rgb,verm(A.rgb),m); A.rgb=mix(A.rgb,vec3(.75,.25,1.2)*max(A.g,.6),(1.-abs(m*2.-1.))*.7*ss(.1,.2,uIm.x)); A.rgb=mix(A.rgb,vec3(1.5,1.4,1.55),ss(.75,1.,uIm.x)*ss(1.6,.6,r)); } }
 if(uIm.z>.01) B=bracos(rd,cena,tB); if(uRx.x>.05) A=roxa(rd,cena,tA);
 acc+=T*B.a*B.rgb*ss(.9,.2,A.a*uIm.w); T*=1.-B.a*ss(.9,.2,A.a*uIm.w); acc+=T*A.a*A.rgb; T*=1.-A.a; sai(acc,T); }
