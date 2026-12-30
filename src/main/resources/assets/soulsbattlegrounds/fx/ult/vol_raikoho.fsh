#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Raikoho: the bunch of golden balls that ends in brown dust (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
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
uniform float uEsq; uniform vec2 uK2; uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.10,.15,h)); k=mix(k,c,ss(.29,.34,h)); k=mix(k,d,ss(.52,.58,h)); return mix(k,e,ss(.80,.88,h)); }
vec3 tinta(int q,float h){ if(q==1) return cinco(vec3(.01,.03,.20),vec3(.02,.14,.62),vec3(.05,.42,1.),vec3(.45,.84,1.06),vec3(1.05,1.12,1.16),h); if(q==2) return cinco(vec3(.42,.16,.01),vec3(.92,.48,.02),vec3(1.04,.78,.14),vec3(1.08,.97,.52),vec3(1.16,1.14,.98),h); if(q==3) return cinco(vec3(.10,.016,.012),vec3(.50,.07,.012),vec3(.98,.33,.02),vec3(1.06,.72,.15),vec3(1.16,1.08,.78),h); if(q==4) return cinco(vec3(.05,.02,.28),vec3(.12,.10,.82),vec3(.70,.08,.80),vec3(1.02,.38,.92),vec3(1.14,.98,1.14),h); if(q==5) return cinco(vec3(.42,.34,.70),vec3(.66,.62,.94),vec3(.84,.88,1.02),vec3(.97,.96,1.04),vec3(1.10,1.08,1.12),h); if(q==6) return cinco(vec3(.03,.08,.34),vec3(.10,.26,.70),vec3(.30,.60,1.),vec3(.66,.88,1.06),vec3(1.08,1.13,1.16),h); return cinco(vec3(.030,.008,.065),vec3(.15,.035,.34),vec3(.42,.15,.84),vec3(.78,.54,1.02),vec3(1.09,1.0,1.14),h); }
vec3 pinta(float h){ return tinta(uPal,h); }
mat2 gi(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); } float une(float a,float b,float k){ float q=clamp(.5+.5*(b-a)/k,0.,1.); return mix(b,a,q)-k*q*(1.-q); }
uniform vec4 uBl[15],uK1; uniform float uBt[15]; float map(vec3 p,out vec2 m){ vec3 v=p-uK1.xyz; float d=1e3,id=0.,q=uK1.w; for(int i=0;i<15;i++){ float e=q-uBt[i]; if(e<=0.) continue; float a=1.-exp(-e*7.), r=uBl[i].w*a*(1.+.10*e); vec3 c=uBl[i].xyz*(.55+.45*a)*(1.+.055*e)+vec3(0.,e*.35*uBl[i].w*.3,0.); float x=length(v-c)-r; if(x<d) id=e; d=une(d,x,1.1); }
 float so=ss(.5,2.6,q), baixo=length(vec2(length(v.xz)-10.0*(.45+.62*(1.-exp(-q*1.7))),(v.y-.6)*1.25))-1.9*ss(.12,1.,q)*(1.+.25*so); if(q>.12) d=une(d,baixo,1.4);
 vec3 g=v*.235+vec3(0.,-q*.30,0.); float w=gn(g*.6+7.)*.8; g+=w*.28; float n1=abs(gn(g))*2.5, n2=abs(gn(g*2.4+w))*2.4, n3=gn(v*.13+vec3(3.,-q*.12,0.)); m=vec2(n1*.75+n2*.3,id); float ru=ss(.12,1.0,q); d-=((.62-n1)*-1.15+.2+(n2-.36)*.42)*(.12+.88*ru)+n3*2.2*ru; float ra=uK2.x; d+=ra*4.8*(1.15-.6*min(n1,1.2)-.3*min(n2,1.2)*(1.-ra))+pot(ra,3.)*5.2; return d*.60; }
vec4 cor(vec3 p,vec3 n,vec3 rd,vec2 m){ float fc=max(dot(n,-rd),0.), e=m.y, q=uK1.w; vec3 v=p-uK1.xyz; float ho=exp(-max(e-.28,0.)*1.25); float h=.10+1.02*pot(fc,1.7)*mix(1.,.55,ss(.1,.8,e))+(.45-m.x)*.45*ss(.05,.5,e)+.4*exp(-e*9.)-.55*(1.-ho); vec3 fo=pinta(clamp(h,.02,1.1));
 float fu=ss(.0,.22,.62*(1.-ho)*1.5-.50+.42*m.x-.10*ss(.0,8.,v.y)+.20*ss(9.,14.,length(v.xz))); vec3 luz=normalize(vec3(-.5,.75,-.35)); float s=(dot(n,luz)*.5+.5)*.80+m.x*.20-.04; vec3 po=mix(vec3(.34,.27,.20),vec3(.52,.43,.32),ss(.36,.41,s)); po=mix(po,vec3(.70,.60,.46),ss(.58,.63,s)); po=mix(po,vec3(.88,.79,.63),ss(.80,.85,s)); po+=vec3(.75,.42,.06)*exp(-max(q-.5,0.)*1.6)*ss(.55,.1,m.x)*.7; po*=mix(vec3(1.),vec3(.34,.38,.52),(1.-uDia)*.75); return vec4(mix(fo,po,fu),1.); }
void main(){ vec3 rd; float cena=raio(rd); o=vec4(0.); vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, hh=b*b-c; if(hh<0.) return; hh=sqrt(hh); float t=max(-b-hh,0.), t1=min(-b+hh,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(t1<=t) return; vec2 m; float r=uEsq, d=1.; bool ac=false; float lado=map(uCam,m)<.02?-1.:1.; if(lado<0.) t=.5; t+=grao()*.012*r; for(int i=0;i<78;i++){ d=map(uCam+rd*t,m)*lado; if(d<.0032*r){ ac=true; break; } t+=max(d,.006*r); if(t>t1) break; } if(!ac) return; for(int i=0;i<3;i++) t+=map(uCam+rd*t,m)*lado*.7; vec3 p=uCam+rd*t; vec2 k; vec2 e=vec2(.017*r,0.); float d0=map(p,m); vec3 n=normalize(vec3(map(p+e.xyy,k)-d0,map(p+e.yxy,k)-d0,map(p+e.yyx,k)-d0)+1e-6)*lado; vec4 q=cor(p,n,rd,m); sai(q.rgb*q.a,1.-q.a); }
