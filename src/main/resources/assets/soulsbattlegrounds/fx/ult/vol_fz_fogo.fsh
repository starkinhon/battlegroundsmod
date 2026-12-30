#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The explosion of the Death Ball and of the Dois Dedos: a skin of fire, its smoke born from inside it (from forja/freeza-boss-remake by mod/extrair-freeza.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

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
uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.10,.15,h)); k=mix(k,c,ss(.29,.34,h)); k=mix(k,d,ss(.52,.58,h)); return mix(k,e,ss(.80,.88,h)); }
vec3 pinta(float h){ if(uPal==1) return cinco(vec3(.085,.008,.13),vec3(.33,.03,.52),vec3(.62,.10,.86),vec3(.90,.44,1.02),vec3(1.12,.98,1.14),h); if(uPal==2) return cinco(vec3(.60,.11,.01),vec3(.95,.31,.015),vec3(1.02,.57,.04),vec3(1.06,.83,.22),vec3(1.16,1.08,.82),h); if(uPal==3) return cinco(vec3(.26,.01,.17),vec3(.80,.06,.52),vec3(1.02,.26,.80),vec3(1.06,.68,.97),vec3(1.14,1.05,1.12),h); if(uPal==5) return cinco(vec3(.34,.00,.20),vec3(.80,.02,.42),vec3(1.03,.22,.66),vec3(1.06,.66,.93),vec3(1.15,1.05,1.12),h); if(uPal==6) return cinco(vec3(.045,.004,.085),vec3(.15,.015,.27),vec3(.62,.03,.52),vec3(1.06,.34,.82),vec3(1.16,.98,1.10),h); if(uPal==7) return cinco(vec3(.24,.012,.02),vec3(.68,.05,.015),vec3(1.02,.27,.015),vec3(1.08,.64,.10),vec3(1.18,1.04,.66),h);
if(uPal==4) return cinco(vec3(.50,.46,.62),vec3(.68,.65,.80),vec3(.83,.81,.93),vec3(.95,.94,1.02),vec3(1.06,1.05,1.10),h); return cinco(vec3(.11,.02,.32),vec3(.27,.06,.72),vec3(.50,.22,1.),vec3(.78,.60,1.04),vec3(1.10,1.05,1.14),h); }
uniform vec4 uCe,uKe,uDo,uMo; uniform vec3 uFum; uniform float uTeto; float gE; vec3 gV;
mat2 gi(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); }
float une(float a,float b,float k){ float q=clamp(.5+.5*(b-a)/k,0.,1.); return mix(b,a,q)-k*q*(1.-q); }
float map(vec3 p, bool cor, out float n1, out float n2){ float R=uCe.w, e=uKe.x, ra=uKe.y, fq=uKe.w; vec3 v=(p-uCe.xyz)/R; gV=v; gE=e; float rh=length(v.xz)+1e-4; vec2 dr=v.xz/rh; float ab=1.-exp(-e*4.2), mu=ss(uDo.z,uDo.z+2.4,e), d=9.;
 float a=uDo.x*ab*(1.-.55*mu)+.01, b=uDo.y*(1.-exp(-e*5.5))*(1.-.35*mu)+.01; d=(length(v/vec3(a,b,a))-1.)*min(a,b)*.92;
 if(uDo.w>.001){ float sa=length(vec2(rh-a*.96,v.y-.03)*vec2(1.,1.3))-uDo.w*ab*(1.-mu); d=une(d,sa,.10); }
 float me=0.; vec3 g=vec3(v.x,v.y-e*.42,v.z)*3.1*fq, g1=g; float q=e-uMo.w;
 if(uMo.x>.001&&q>0.){ float so=1.-exp(-q*.95), H=uMo.x*so, ca=uMo.y*ss(0.,1.1,q)*(.72+.28*so)+.005, tr=uMo.z*(1.+.55*ss(.55,.0,v.y)+.35*ss(H-ca*.9,H,v.y))*ss(0.,.7,q)*(1.+.12*sin(v.y*9./max(uMo.x,.3)-e*2.4)); float co=max(rh-tr,v.y-H); float ch=(length((v-vec3(0.,H,0.))/vec3(ca,ca*.66,ca))-1.)*ca*.60; float to=une(co,ch,.12); d=une(d,to,.14);
  vec2 m=vec2(rh-ca*.62,v.y-H); m=gi(-e*.7*ss(.2,1.,q))*m; g1=vec3(dr*(ca*1.45+m.x*.8),m.y)*3.1*fq; me=ss(H-ca*.95,H-ca*.45,v.y)*ss(ca*.10,ca*.42,rh); }
 n1=n2=0.; if(!cor&&d>.36) return (d-.27)*R*.60; if(me<.99){ float w=gn(g*.6+7.); g+=w*.55; n1=abs(gn(g))*2.6; n2=abs(gn(g*2.4+w))*2.4; } if(me>.01){ float w=gn(g1*.6+3.); g1+=w*.55; n1=mix(n1,abs(gn(g1))*2.6,me); n2=mix(n2,abs(gn(g1*2.4+w))*2.4,me); } float n3=abs(gn(vec3(dr*2.6,v.y*1.3-e*.3)+uCe.x*.3))*2.4, sa3=ss(.12,.4,rh)*ss(.7,.1,v.y)*ab;
 d-=((n1-.42)*.12+(n2-.35)*.045)/fq+(n3-.40)*.12*sa3; n1=mix(n1,min(n1,n3*1.1),.35*sa3); d+=ra*1.05*(1.15-.62*min(n1,1.2)-.3*min(n2,1.2)*(1.-ra))+ra*ra*ra*.9; if(cor) n2+=abs(gn(mix(g,g1,step(.5,me))*5.3+n1))*.9-.28; return d*R*.60; }
void main(){ vec3 rd; float cena=raio(rd); o=vec4(0.); vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, hh=b*b-c; if(hh<0.) return; hh=sqrt(hh); float t=max(-b-hh,0.), t1=min(-b+hh,cena); if(rd.y<0.){ t1=min(t1,(uCam.y-uPiso)/-rd.y); if(uCam.y>uTeto) t=max(t,(uCam.y-uTeto)/-rd.y); } else if(uCam.y<uTeto) t1=min(t1,(uTeto-uCam.y)/max(rd.y,1e-4)); else return; if(t1<=t) return;
 float n1,n2,d=1.,r=uCe.w; bool ac=false; float lado=map(uCam,false,n1,n2)<.02?-1.:1.; if(lado<0.) t=.4; t+=grao()*.015*r; for(int i=0;i<84;i++){ d=map(uCam+rd*t,false,n1,n2)*lado; if(d<.0035*r){ ac=true; break; } t+=max(d,.006*r); if(t>t1) break; } if(!ac) return; for(int i=0;i<3;i++) t+=map(uCam+rd*t,false,n1,n2)*lado*.7;
 vec3 p=uCam+rd*t; float x,y,h1_,h2_; vec2 e=vec2(.018*r,0.); float d0=map(p,true,h1_,h2_); float id=gE; vec3 v=gV; vec3 n=normalize(vec3(map(p+e.xyy,false,x,y)-d0,map(p+e.yxy,false,x,y)-d0,map(p+e.yyx,false,x,y)-d0))*lado; float fc=max(dot(n,-rd),0.);
 float h=.08+(1.-min(h1_,1.15))*.50+h2_*.20+uKe.z-.12*ss(.45,.05,fc)+.12*ss(.7,.0,length(v)); h+=1.05*exp(-id*4.6);
 // esfria de fora pra dentro: a casca vira fumaça e o fogo fica só no fundo das dobras
 float ve=id*.62; float fr=ss(.7,2.9,ve)*1.32+.12*ss(.6,1.4,v.y)*ss(.6,1.7,ve)-.16; float fu=ss(.0,.16,fr-.55+.62*min(h1_,1.05)-.22*h2_+.25*ss(.35,.0,fc)*fr); vec3 luz=normalize(vec3(-.5,.75,-.35)); float l=dot(n,luz)*.5+.5; float s=l*.72+h1_*.20+.10*h2_-.06; vec3 fz=mix(vec3(.20,.155,.16),vec3(.36,.285,.28),ss(.38,.43,s)); fz=mix(fz,vec3(.55,.455,.44),ss(.62,.67,s)); fz=mix(fz,vec3(.73,.635,.62),ss(.84,.89,s)); fz*=uFum; fz+=pinta(.42)*.55*ss(-.1,-.9,n.y)*exp(-max(ve-.7,0.)*.9); fz*=mix(vec3(1.),vec3(.34,.38,.52),(1.-uDia)*.75);
 h=mix(h,.26+.28*(1.-h1_),ss(1.2,3.,ve)); sai(mix(pinta(clamp(h,.0,1.3)),fz,fu),0.); }
