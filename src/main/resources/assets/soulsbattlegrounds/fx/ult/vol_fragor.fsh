#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Fragor: the golden sphere that turns into the mushroom (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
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
uniform vec4 uO,uK; float map(vec3 p,out vec2 m){ vec3 v=(p-uO.xyz)/uO.w; float e=uK.x, ra=uK.y, rh=length(v.xz)+1e-4; vec2 dr=v.xz/rh; float ab=1.-exp(-e*6.5), so=ss(.32,2.5,e), H=.10+.98*so; float d,fogo,nuv;
 // esfera, que sobe e vira a coroa
 float rc=mix(.98,.50,ss(.30,1.5,e))*ab; vec3 q=v-vec3(0.,mix(.05,H+.05,ss(.3,1.6,e)),0.); float es=(length(q*vec3(1.,1.+.35*so,1.))-rc)*.92; float y=clamp(v.y/max(H,.1),-.2,1.); float tr=(.165+.42*exp(-max(v.y,0.)*7.5)+.28*pot(max(y,0.),4.))*mix(.2,1.,ss(.3,1.,e)); float co=max(rh-tr,v.y-H-.02)*.82; fogo=une(es,mix(9.,co,ss(.30,.55,e)),.12);
 float r1=ss(.42,1.9,e), r2=ss(.60,2.5,e); float w1=.05*gn(vec3(dr*1.7,2.)), w2=.06*gn(vec3(dr*1.5,7.)); float t1=length(vec2(rh-(.40+.62*r1),v.y-H*.86-w1)*vec2(.80,1.))-.135*r1; float t2=length(vec2(rh-(.22+.46*r2),v.y-H*.46-w2)*vec2(.8,1.25))-.070*r2; float sa=length(vec2(rh-(.45+.62*(1.-exp(-e*1.3))),v.y-.05)*vec2(.75,1.))-.135*ss(.15,.9,e); nuv=e<.2?9.:min(min(t1+.02*(1.-r1)+(1.-ss(.0,.1,r1))*2.,t2+(1.-ss(.0,.1,r2))*2.),sa+(1.-ss(.0,.1,ss(.15,.9,e)))*2.);
 float ma=nuv<fogo?1.:0.; vec3 g; if(ma>.5){ float rol=e*1.1; g=vec3(dr*3.2*(.5+rh),v.y*2.6+sin(atan(v.y-H,rh-.9)+rol)*.35-e*.18)*1.35; } else g=vec3(q.x*2.6,v.y*1.9-e*1.5,q.z*2.6); float w=gn(g*.7+3.); g+=w*.55; float n1=abs(gn(g))*2.5, n2=abs(gn(g*2.4+w))*2.4, n3=abs(gn(g*5.2+n1))*2.; float vivo=ss(.12,.8,e); m=vec2(n1*.8+n2*.2+(n3-.35)*.12,ma); d=mix(fogo,nuv,ma); float amp=mix(mix(.012,.12,vivo),.105,ma); d-=(n1-.42)*amp+(n2-.35)*amp*.42+(n3-.35)*amp*.13; d+=ra*(ma>.5?.62:1.0)*(1.15-.62*min(n1,1.2)-.32*min(n2,1.2)*(1.-ra))+pot(ra,3.)*.34; return d*uO.w*.55; }
vec4 cor(vec3 p,vec3 n,vec3 rd,vec2 m){ float fc=max(dot(n,-rd),0.), id=uK.x; vec3 v=(p-uO.xyz)/uO.w; float H=.10+.98*ss(.32,2.5,id), fo=1.-min(m.x,1.1); vec3 c; float lu=dot(n,normalize(vec3(-.5,.75,-.35)))*.5+.5;
 if(m.y<.5){ float nas=exp(-id*5.); float h=.34+fo*.50+.30*ss(H-.35,H+.25,v.y)+.42*nas-.30*ss(.45,.05,fc)*(1.-nas); h=mix(h,.98-.86*pot(1.-fc,2.2)+.08*fo,ss(.5,.1,id)); h-=.62*uK.y+.22*ss(2.4,4.8,id); c=pinta(clamp(h,.04,1.1)); float fu=ss(.0,.16,uK.y*1.5-.35-.5*fo); vec3 fz=mix(vec3(.17,.10,.075),vec3(.46,.33,.25),lu); c=mix(c,fz,fu); }
 else { float s=lu*.62+m.x*.26-.03; c=mix(vec3(.085,.030,.020),vec3(.19,.075,.045),ss(.34,.39,s)); c=mix(c,vec3(.36,.17,.095),ss(.56,.61,s)); c=mix(c,vec3(.58,.33,.19),ss(.80,.85,s)); // a coroa acende a nuvem por dentro e por baixo
  float per=ss(1.05,.30,length(v.xz)); float ac=clamp(-n.y*.75+.35-dot(normalize(v.xz+1e-4),n.xz)*.75,0.,1.)*exp(-max(id-1.8,0.)*.42); float k=ac*(.72+.62*per)+fo*.12*exp(-id*.6); c=mix(c,pinta(.42),ss(.38,.44,k)); c=mix(c,pinta(.66),ss(.62,.68,k)); vec3 fri=mix(vec3(.26,.21,.19),vec3(.66,.57,.50),ss(.25,.85,s)); c=mix(c,fri,ss(2.2,4.6,id)*.75); }
 c*=mix(1.,.80,(1.-uDia)*step(.5,m.y)); return vec4(c,1.); }
void main(){ vec3 rd; float cena=raio(rd); o=vec4(0.); vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, hh=b*b-c; if(hh<0.) return; hh=sqrt(hh); float t=max(-b-hh,0.), t1=min(-b+hh,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(t1<=t) return; vec2 m; float r=uEsq, d=1.; bool ac=false; float lado=map(uCam,m)<.02?-1.:1.; if(lado<0.) t=.5; t+=grao()*.012*r; for(int i=0;i<92;i++){ d=map(uCam+rd*t,m)*lado; if(d<.0032*r){ ac=true; break; } t+=max(d,.006*r); if(t>t1) break; } if(!ac) return; for(int i=0;i<3;i++) t+=map(uCam+rd*t,m)*lado*.7; vec3 p=uCam+rd*t; vec2 k; vec2 e=vec2(.017*r,0.); float d0=map(p,m); vec3 n=normalize(vec3(map(p+e.xyy,k)-d0,map(p+e.yxy,k)-d0,map(p+e.yyx,k)-d0)+1e-6)*lado; vec4 q=cor(p,n,rd,m); sai(q.rgb*q.a,1.-q.a); }
