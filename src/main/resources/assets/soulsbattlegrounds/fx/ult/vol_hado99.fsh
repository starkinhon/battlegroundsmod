#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Hado 99: the twisted column of the five (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
 uniform vec3 uCam;  uniform sampler3D uN3;
   uniform float uCinza;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso;  in vec2 vT; out vec4 o;
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float raio(out vec3 rd){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; if(z>=1.) return 1e4; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); return length((uIV*vec4(v.xyz/v.w,1.)).xyz-uCam); }
float grao(){ return fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); }
void sai(vec3 acc, float T){ o=vec4(mix(acc,vec3(dot(acc,vec3(.3,.55,.15))),uCinza),1.-T); }
uniform float uEsq; uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.10,.15,h)); k=mix(k,c,ss(.29,.34,h)); k=mix(k,d,ss(.52,.58,h)); return mix(k,e,ss(.80,.88,h)); }
vec3 tinta(int q,float h){ if(q==1) return cinco(vec3(.01,.03,.20),vec3(.02,.14,.62),vec3(.05,.42,1.),vec3(.45,.84,1.06),vec3(1.05,1.12,1.16),h); if(q==2) return cinco(vec3(.42,.16,.01),vec3(.92,.48,.02),vec3(1.04,.78,.14),vec3(1.08,.97,.52),vec3(1.16,1.14,.98),h); if(q==3) return cinco(vec3(.10,.016,.012),vec3(.50,.07,.012),vec3(.98,.33,.02),vec3(1.06,.72,.15),vec3(1.16,1.08,.78),h); if(q==4) return cinco(vec3(.05,.02,.28),vec3(.12,.10,.82),vec3(.70,.08,.80),vec3(1.02,.38,.92),vec3(1.14,.98,1.14),h); if(q==5) return cinco(vec3(.42,.34,.70),vec3(.66,.62,.94),vec3(.84,.88,1.02),vec3(.97,.96,1.04),vec3(1.10,1.08,1.12),h); if(q==6) return cinco(vec3(.03,.08,.34),vec3(.10,.26,.70),vec3(.30,.60,1.),vec3(.66,.88,1.06),vec3(1.08,1.13,1.16),h); return cinco(vec3(.030,.008,.065),vec3(.15,.035,.34),vec3(.42,.15,.84),vec3(.78,.54,1.02),vec3(1.09,1.0,1.14),h); }
vec3 pinta(float h){ return tinta(uPal,h); }
mat2 gi(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); } float une(float a,float b,float k){ float q=clamp(.5+.5*(b-a)/k,0.,1.); return mix(b,a,q)-k*q*(1.-q); }
uniform vec4 uO,uK; float su_(float x){ x=clamp(x,0.,1.); return x*x*(3.-2.*x); } float map(vec3 p,out vec2 m){ vec3 v=p-uO.xyz; float R=uO.w, e=uK.x, ra=uK.y, rh=length(v.xz)+1e-4, an=atan(v.z,v.x), y=v.y; vec2 dr=v.xz/rh; float ab=1.-exp(-e*5.), so=ss(.3,3.,e);
 // coluna torcida: cinco cordas que sobem girando e abrem no alto
 float A=118.*(1.-exp(-e*5.5)), rc=(10.5-3.2*su_(y/60.)+7.*pot(clamp(y/118.,0.,1.),2.5))*ss(0.,.16,e)*(1.-.38*so), to=an-y*.055+uK.z*1.15, ro=abs(sin(to*2.5)); float co=rh-rc*(.70+.42*ro); co=max(co,(y-A)*.6)*.72;
 // pé: a onda do chão enrola pra fora
 float rw=R*(.30+.78*(1.-exp(-e*2.1))), al=R*.17*ss(0.,.3,e)*(1.-.25*so); float an_=length(vec2(rh-rw,y-al*.35)*vec2(.62,1.))-al; float bo=length(vec3(v.x,y*1.35,v.z))-R*.62*ab*exp(-e*.55); float k=clamp(.5+.5*(an_-bo)/7.,0.,1.); float pe=mix(an_,bo,k)-7.*k*(1.-k); float ch=ss(-5.,5.,pe-co); float d=une(co,pe,6.);
 vec3 g1=vec3(dr*1.2+vec2(ro*.9),y*.085-uK.z*1.05+to*.35), g2=vec3(dr*4.6*(.45+rh/R),y*.17-e*.9+rh*.03); vec3 g=mix(g2,g1,ch); float w=gn(g*.7+3.); g+=w*.5; float n1=abs(gn(g))*2.5, n2=abs(gn(g*2.4+w))*2.4, n3=abs(gn(g*5.3+n1))*2.; m=vec2(n1*.8+n2*.2+(n3-.35)*.12-ch*.35*(ro-.5),ch); float am=mix(3.7,2.1,ch)*ab; d-=(n1-.42)*am+(n2-.35)*am*.42+(n3-.35)*am*.13; float rr=mix(ra,min(1.,ra*1.55),ch); d+=rr*mix(15.,10.5,ch)*(1.15-.62*min(n1,1.2)-.32*min(n2,1.2)*(1.-rr))+rr*rr*rr*9.; return d*.52; }
vec4 cor(vec3 p,vec3 n,vec3 rd,vec2 m){ float fc=max(dot(n,-rd),0.), id=uK.x, fo=1.-min(m.x,1.1), ch=m.y; float h=mix(.30+fo*.52+.22*exp(-id*1.2),.40+fo*.60,ch)+.9*exp(-id*6.)-.34*ss(.46,.05,fc)+.20*ch*ss(.6,1.,fc)-.30*uK.y; vec3 c=pinta(clamp(h,.03,1.1)); float lu=dot(n,normalize(vec3(-.5,.75,-.35)))*.5+.5, s=lu*.68+m.x*.24-.03; vec3 po=mix(vec3(.13,.085,.17),vec3(.27,.19,.31),ss(.36,.41,s)); po=mix(po,vec3(.45,.35,.47),ss(.58,.63,s)); po=mix(po,vec3(.66,.55,.64),ss(.80,.85,s)); po+=tinta(4,.6)*.35*exp(-max(id-1.,0.)*.9)*ss(26.,4.,length(p.xz-uO.xz))*(1.-lu*.5); po*=mix(vec3(1.),vec3(.42,.44,.58),(1.-uDia)*.7); float fu=(1.-ch)*ss(0.,.18,ss(.45,2.3,id)*1.45-.15-.45*fo); return vec4(mix(c,po,fu),1.); }
void main(){ vec3 rd; float cena=raio(rd); o=vec4(0.); vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, hh=b*b-c; if(hh<0.) return; hh=sqrt(hh); float t=max(-b-hh,0.), t1=min(-b+hh,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(t1<=t) return; vec2 m; float r=uEsq, d=1.; bool ac=false; float lado=map(uCam,m)<.02?-1.:1.; if(lado<0.) t=.5; t+=grao()*.012*r; for(int i=0;i<96;i++){ d=map(uCam+rd*t,m)*lado; if(d<.0032*r){ ac=true; break; } t+=max(d,.006*r); if(t>t1) break; } if(!ac) return; for(int i=0;i<3;i++) t+=map(uCam+rd*t,m)*lado*.7; vec3 p=uCam+rd*t; vec2 k; vec2 e=vec2(.017*r,0.); float d0=map(p,m); vec3 n=normalize(vec3(map(p+e.xyy,k)-d0,map(p+e.yxy,k)-d0,map(p+e.yyx,k)-d0)+1e-6)*lado; vec4 q=cor(p,n,rd,m); sai(q.rgb*q.a,1.-q.a); }
