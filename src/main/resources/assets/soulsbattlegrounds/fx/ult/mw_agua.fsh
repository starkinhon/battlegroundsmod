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

// azul dela: fundo, água, claro, branco que acende
vec3 ag(float h){ vec3 k=mix(vec3(.02,.12,.42),vec3(.12,.50,1.02),ss(0.,.36,h)); k=mix(k,vec3(.50,.98,1.30),ss(.32,.68,h)); return mix(k,vec3(1.55,1.80,1.95),ss(.70,1.05,h)); }
float meio(vec3 n, vec3 w, vec3 e){ vec3 rd=normalize(w-uCam), q=rd-e*dot(rd,e), m=normalize(n-e*dot(n,e)+1e-5); return abs(dot(m,q/max(length(q),1e-4))); }
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
uniform vec4 uC,uM,uL,uO[6]; uniform vec2 uLd; uniform float uK,uS; in vec3 vW; out vec4 o;
float crat(vec2 e, float k){ float d=length(e)/k; if(d>1.7) return 0.; vec2 n=e/max(length(e),1e-4); float l=dot(n,vec2(-.62,.78)); return -l*ss(.45,.95,d)*ss(1.08,.98,d)*.62+l*ss(.98,1.05,d)*ss(1.55,1.05,d)*.34-ss(.95,.4,d)*.07; }
float cels(vec2 p, float e){ vec2 g=floor(p*e), f=p*e-g; float r=0.; for(int i=0;i<4;i++){ vec2 c=g+vec2(float(i&1),float(i>>1))-step(f,vec2(.5)); float a=h1(vec3(c,e)), b=h1(vec3(c.yx,e+3.)); if(a>.45) r+=crat(p*e-c-.5-(vec2(a,b)-.5)*.35,.10+.22*b*b); } return r; }
float lua(vec2 q, out float b){ float R=uL.x, l=length(q)/R; b=0.; if(l>1.05) return 0.; vec2 p=q/R; float m=gn(vec3(p*1.35+3.,uS))*.72+gn(vec3(p*3.1,uS+4.))*.34+gn(vec3(p*7.,uS+8.))*.15; float mar=ss(-.02,.26,m); float cr=0.; for(int i=0;i<5;i++){ float f=float(i); vec2 c=vec2(h1(vec3(f,1.,7.))-.5,h1(vec3(f,2.,9.))-.5)*1.5; float k=.07+.10*h1(vec3(f,4.,3.)); vec2 e=p-c; cr+=crat(e,k); float d=length(e)/k, a=atan(e.y,e.x); cr+=ss(4.2,1.,d)*ss(.9,1.1,d)*pot(max(gn(vec3(cos(a)*4.,sin(a)*4.,f*3.)),0.),1.5)*.35; } cr+=cels(p,5.)*.75+cels(p+3.1,11.)*.5; b=(.86-.40*mar+cr*(1.-.35*mar)+.09*gn(vec3(p*24.,uS))+.06*gn(vec3(p*60.,uS)))*(1.-.30*l*l*l); return ss(1.,1.-.05/max(R*.3,1.),l); }
void main(){ vec2 v=vW.xz-uC.xz; float r=length(v), R=uC.w; if(R<.05) discard; vec2 di=v/max(r,.001); float fi=min(R*.25,1.);
 float w=(gn(vec3(di*2.1,uK*.55+uS))*.60+gn(vec3(v*1.25/max(fi,.35),uK*1.1+uS))*.45)*.16*fi, d=r-R+w;
 float dentro=ss(.02,-.03,d)*uM.x, viva=1.-uM.z;
 // relevo da água: duas camadas de onda lenta mais as ondinhas de quem pisou
 vec2 g=vec2(gn(vec3(v*.55,uK*.22+uS)),gn(vec3(v.yx*.55+7.,uK*.22)))*.55+vec2(gn(vec3(v*1.6+3.,uK*.5)),gn(vec3(v.yx*1.6+11.,uK*.5)))*.28; float cri=0.;
 for(int i=0;i<6;i++){ vec4 q=uO[i]; if(q.w<.01||q.z<0.) continue; vec2 e=vW.xz-q.xy; float l=length(e), x=l-q.z*(2.6+.6*q.w); float a=exp(-x*x*9.)*q.w*exp(-q.z*1.5); cri+=a+.45*q.w*exp(-pot(x+.42,2.)*16.)*exp(-q.z*2.4); g+=e/max(l,.1)*sin(x*7.)*a*1.3; }
 float ca=1.-abs(gn(vec3(v*.62+g*.55,uK*.20+uS*2.))); ca=pot(ca,6.); float ca2=pot(1.-abs(gn(vec3(v*1.45+g*.7+5.,uK*.33))),12.);
 vec3 V=normalize(uCam-vW), N=normalize(vec3(g.x*.35,1.,g.y*.35)); float fr=pot(1.-max(dot(N,V),0.),3.); float es=pot(max(dot(reflect(-V,N),normalize(vec3(-.35,.75,.55))),0.),60.);
 float pb=exp(min(d,0.)*(1.5/max(fi*fi,.10)));
 vec3 c=vec3(.020,.075,.17)*.62; float al=.80; c+=ag(.22)*(ca*.22+ca2*.10)*(.55+.6*pb)+ag(.30)*pb*.34+vec3(.20,.42,.62)*fr*.55+vec3(.8,.95,1.)*es*.22+ag(.62)*cri*.55;
 if(uL.y>.003){ vec2 n=vec2(-uLd.y,uLd.x), q=v+g*.16*(1.+cri*2.); float s=dot(q,n), sg=s<0.?-1.:1.; vec2 z=q-n*sg*uL.w+uLd*sg*uL.z; float b,m=lua(z,b); float va=uL.w>.001?ss(uL.w+.05,uL.w-.02,abs(s)):0.; m*=1.-va; vec3 lc=mix(vec3(.30,.52,.86),vec3(.93,1.02,1.10),ss(.25,.85,b))*b; lc*=.84+.30*ss(-.5,.6,g.x+g.y)+.0*fr; lc+=vec3(.25,.5,.8)*(fr*.35+cri*.5); c=mix(c,lc,m*uL.y*.93); al=mix(al,.96,m*uL.y); c+=ag(.35)*exp(-max(length(z)/uL.x-1.,0.)*7.)*(1.-m)*uL.y*.34; float t=dot(q,uLd)/uL.x; if(uL.w>.001&&abs(t)<1.25){ float f=ss(1.25,.85,abs(t)); float li=exp(-abs(abs(s)-uL.w)*26.)+.05*step(abs(s),uL.w); c+=ag(.9)*li*f*uL.y*.9; } }
 // beirada: fio branco, halo azul que escorre pra dentro; por fora o chão escurece um pouco pra luz aparecer
 float gr=.055*mix(.45,1.,fi)*(1.+.7*gn(vec3(di*5.,uK*1.7))); float fio=exp(-d*d/(gr*gr)), ha=exp(-abs(d)*(d>0.?4.2:2.6)/max(fi,.45)); float bf=uM.y*viva*(.86+.14*gn(vec3(di*1.4,uK*2.4)));
 vec3 s=ag(1.02)*fio*1.05+ag(.40)*ha*.62; float so=ss(0.,.05,d)*exp(-max(d,0.)*1.15)*uM.w*viva;
 float qm=gn(vec3(v*1.1/max(fi,.4),uS+3.))*.5+.5, vz=ss(0.,.22,qm-uM.z*1.25+.24); dentro*=vz; float A=dentro*al; vec3 C=c*mix(1.,.62,(1.-uDia)*.5)*dentro+s*bf; A=max(A,so*.50*(1.-dentro)); A=max(A,min(fio*bf,1.)*.85); o=vec4(C,min(A,1.)); if(max(C.r,max(C.g,C.b))+A<.004) discard; }
