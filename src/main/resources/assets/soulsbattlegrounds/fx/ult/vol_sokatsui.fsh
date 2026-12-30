#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Sokatsui: blue fire with a body, from the palm to whoever it catches (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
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
uniform float uEsq,uCal; uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.10,.15,h)); k=mix(k,c,ss(.29,.34,h)); k=mix(k,d,ss(.52,.58,h)); return mix(k,e,ss(.80,.88,h)); }
vec3 tinta(int q,float h){ if(q==1) return cinco(vec3(.01,.03,.20),vec3(.02,.14,.62),vec3(.05,.42,1.),vec3(.45,.84,1.06),vec3(1.05,1.12,1.16),h); if(q==2) return cinco(vec3(.42,.16,.01),vec3(.92,.48,.02),vec3(1.04,.78,.14),vec3(1.08,.97,.52),vec3(1.16,1.14,.98),h); if(q==3) return cinco(vec3(.10,.016,.012),vec3(.50,.07,.012),vec3(.98,.33,.02),vec3(1.06,.72,.15),vec3(1.16,1.08,.78),h); if(q==4) return cinco(vec3(.05,.02,.28),vec3(.12,.10,.82),vec3(.70,.08,.80),vec3(1.02,.38,.92),vec3(1.14,.98,1.14),h); if(q==5) return cinco(vec3(.42,.34,.70),vec3(.66,.62,.94),vec3(.84,.88,1.02),vec3(.97,.96,1.04),vec3(1.10,1.08,1.12),h); if(q==6) return cinco(vec3(.03,.08,.34),vec3(.10,.26,.70),vec3(.30,.60,1.),vec3(.66,.88,1.06),vec3(1.08,1.13,1.16),h); return cinco(vec3(.030,.008,.065),vec3(.15,.035,.34),vec3(.42,.15,.84),vec3(.78,.54,1.02),vec3(1.09,1.0,1.14),h); }
vec3 pinta(float h){ return tinta(uPal,h); }
mat2 gi(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); } float une(float a,float b,float k){ float q=clamp(.5+.5*(b-a)/k,0.,1.); return mix(b,a,q)-k*q*(1.-q); }
uniform vec3 uMao,uCh; uniform vec4 uB1,uB2; float map(vec3 p,out vec2 m){ vec3 v=p-uMao; float L=uCh.z-uMao.z, s=v.z/L, ra=uB2.x; vec3 ax=mix(vec3(0.),uCh-uMao,clamp(s,0.,1.)); float sobe=uB2.y; vec2 q=v.xy-ax.xy; q.y-=sobe*(.5+1.4*clamp(s,0.,1.)); float zz=clamp(v.z,uB1.x,max(uB1.y,uB1.x)); float rj=(.13+1.18*pot(clamp(s,0.,1.),.85))*(1.-.30*ss(uB1.x+2.5,uB1.x,v.z)*step(.05,uB1.x))*uB1.w; float d=length(vec3(q,(v.z-zz)*.7))-rj;
 vec3 w=p-uCh-vec3(0.,sobe*1.9+uB1.z*.25,0.); float re=uB1.z, so=ss(.0,1.,sobe); w.xz*=1.+so*(.28*w.y/max(re,.1)+.06); w.xz+=vec2(gn(vec3(w.y*.55-uB2.z*.35,1.,3.)),gn(vec3(w.y*.55-uB2.z*.35,8.,3.)))*so*(.5+.5*w.y/max(re,.1)); float est=length(w*vec3(1.,mix(1.08,.74,so),1.))-re; float cor=clamp((d-est)/1.6+.5,0.,1.); d=re>.02?une(d,est,.9):d;
 // línguas: no jato correm pra frente, no estouro abrem e sobem
 vec3 g=vec3(q*1.05,v.z*.50-uB2.z), h=w*vec3(.66,mix(.62,.40,so),.66)+vec3(0.,-uB2.z*.40,0.)-normalize(w+1e-3)*uB2.w; float a=gn(g*.6+3.)*.6, b=gn(h*.6+7.)*.6; float n1=mix(abs(gn(g+a)),abs(gn(h+b)),cor)*2.5, n2=mix(abs(gn(g*2.5+a)),abs(gn(h*2.4+b)),cor)*2.4, gr=mix(rj,re,cor); m=vec2(n1,n2); float n3=mix(gn(g*.55+11.),gn(h*.5+5.),cor);
 d-=((n1-.40)*.34+(n2-.36)*.12+n3*(.62+.95*ra))*min(gr,1.7)*(.35+.65*ss(.0,.2,s)); d+=ra*gr*1.35*(1.1-.55*min(n1,1.2)-.28*min(n2,1.2)*(1.-ra))+ra*ra*ra*gr*1.15; return d*.58; }
vec4 cor(vec3 p,vec3 n,vec3 rd,vec2 m){ float fc=max(dot(n,-rd),0.), ra=uB2.x; float h=.09+(1.05-min(m.x,1.1))*.74+m.y*.13+.14*ss(.3,.95,fc)-.16*ss(.45,.05,fc)+uCal-.20*ra; vec3 k=pinta(clamp(h,.03,1.1)); return vec4(k,1.); }
void main(){ vec3 rd; float cena=raio(rd); o=vec4(0.); vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, hh=b*b-c; if(hh<0.) return; hh=sqrt(hh); float t=max(-b-hh,0.), t1=min(-b+hh,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(t1<=t) return; vec2 m; float r=uEsq, d=1.; bool ac=false; float lado=map(uCam,m)<.02?-1.:1.; if(lado<0.) t=.5; t+=grao()*.012*r; for(int i=0;i<84;i++){ d=map(uCam+rd*t,m)*lado; if(d<.0032*r){ ac=true; break; } t+=max(d,.006*r); if(t>t1) break; } if(!ac) return; for(int i=0;i<3;i++) t+=map(uCam+rd*t,m)*lado*.7; vec3 p=uCam+rd*t; vec2 k; vec2 e=vec2(.017*r,0.); float d0=map(p,m); vec3 n=normalize(vec3(map(p+e.xyy,k)-d0,map(p+e.yxy,k)-d0,map(p+e.yyx,k)-d0)+1e-6)*lado; vec4 q=cor(p,n,rd,m); sai(q.rgb*q.a,1.-q.a); }
