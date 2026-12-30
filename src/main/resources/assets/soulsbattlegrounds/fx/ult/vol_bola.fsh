#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Great Fireball: a sun of flames, then the low roll of fire it bursts into (from forja/madara-remake by extrair-madara.js: change the page, not this file).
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
vec3 pinta(float h){ vec3 c=vec3(.50,.022,.012); c=mix(c,vec3(.84,.085,.012),ss(.09,.13,h)); c=mix(c,vec3(.95,.31,.015),ss(.29,.33,h)); c=mix(c,vec3(1.,.60,.02),ss(.46,.50,h)); c=mix(c,vec3(1.03,.80,.07),ss(.62,.66,h)); return mix(c,vec3(1.10,.98,.46),ss(.90,.94,h)); }
uniform vec4 uCe,uCt,uKb; uniform vec3 uAnd;
mat2 gi(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); }
float bola(vec3 p, bool cor, out float h){ float r=uCe.w; vec3 q=(p-uCe.xyz)/r, T=uCt.xyz; float t=dot(q,T), tt=t>0.?t/uCt.w:t; vec3 e=q+T*(tt-t), g=e; float vo=ss(1.3,2.2,uCt.w); e+=(e-T*tt)*(.95*max(tt,0.)*vo); float L=length(e); if(!cor&&L-1.>.62+.3*max(uCt.w-1.,0.)){ h=0.; return (L-1.52-.3*max(uCt.w-1.,0.))*r*.6; } g.xz=gi(uKb.x*1.1+min(L,1.)*1.7*(1.-.35*vo))*g.xz; g.xy=gi(.5)*g.xy; g=g*1.75-uAnd; float w=gn(g*.7+4.); g+=w*.7;
 float n1=abs(gn(g))*2.6, n2=abs(gn(g*2.35+w))*2.4, ta=ss(.1,1.,tt)*(uCt.w-.8); float d=L-1.-(n1-.42)*(.17+.16*ta)-(n2-.35)*.06+ta*(.52-n1)*.55; d+=uKb.z*(1.2-n1);
 h=-.10+min(n1,1.05)*.58+n2*.30; if(cor) h+=(gn(g*4.6+n1*1.4)*.36+gn(g*10.+n2)*.09)*(1.-.6*min(ta,1.)); h-=.25*ta; return d*r*(.62-.24*min(ta,1.)); }
float rolo(vec3 p, bool cor, out float h){ float R=uCe.w, ra=uKb.z; vec3 v=(p-uCe.xyz)/R; v.y-=.26*ra*ra; float rh=length(v.xz)+1e-4; vec2 dr=v.xz/rh, m=vec2(rh-.66,v.y-.26); if(!cor){ float lo=length(v*vec3(1.,1.1,1.))-1.75; if(lo>.1){ h=0.; return lo*R*.62; } } float tm=uKb.x; vec2 mr=gi(-tm*2.3)*m; vec3 g=vec3(dr*(.66+mr.x),mr.y)*3.1; float w=gn(g*.6+9.); g+=w*.6; float n1=abs(gn(g))*2.6, n2=abs(gn(g*2.4+w))*2.4, me=ss(.52,.20,rh);
 vec3 c=vec3(v.x,v.y-tm*.55,v.z)*3.; if(me>.01){ n1=mix(n1,abs(gn(c+w))*2.6,me); n2=mix(n2,abs(gn(c*2.4))*2.4,me); }
 float a=length(m*vec2(1.,1.08))-.33, b=(length(v*vec3(1.35,1./(.66+.25*tm),1.35)-vec3(0.,.12,0.))-1.)*.7; float k=.16, q=clamp(.5+.5*(b-a)/k,0.,1.); float d=mix(b,a,q)-k*q*(1.-q); d-=(n1-.42)*.17+(n2-.35)*.06; d+=ra*(1.20-(.95*min(n1,1.1)+.35*min(n2,1.1))*(1.-ra*ra))+max(0.,length(v)-.98)*1.6;
 h=-.08+min(n1,1.05)*.58+n2*.30; if(cor) h+=mix(gn(g*4.8+n1*1.3),gn(c*4.8+n1),me)*(.34-.16*ra)+gn(c*9.+n2)*(.16-.12*ra); h+=.30*ss(.7,.1,rh)*(1.-ra)-.50*ra*ss(1.2,.2,n1*(1.-ra)); return d*R*(.60-.22*ra); }
float map(vec3 p, bool cor, out float h){ return uKb.y>.5?rolo(p,cor,h):bola(p,cor,h); }
void main(){ vec3 rd; float cena=raio(rd); o=vec4(0.); vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, hh=b*b-c; if(hh<0.) return; hh=sqrt(hh); float t=max(-b-hh,0.), t1=min(-b+hh,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(t1<=t) return;
 float h,d=1.,r=uCe.w; bool ac=false; float lado=map(uCam,false,h)<.02?-1.:1.; if(lado<0.) t=.5; t+=grao()*.02*r; for(int i=0;i<104;i++){ d=map(uCam+rd*t,false,h)*lado; if(d<.006*r){ ac=true; break; } t+=max(d*.7,.009*r); if(t>t1) break; } if(!ac) return; for(int i=0;i<4;i++) t+=map(uCam+rd*t,false,h)*lado*.7;
 vec3 p=uCam+rd*t; float x; vec2 e=vec2(.03*r,0.); float d0=map(p,true,h); vec3 n=normalize(vec3(map(p+e.xyy,false,x)-d0,map(p+e.yxy,false,x)-d0,map(p+e.yyx,false,x)-d0)); float fc=max(dot(n*lado,-rd),0.);
 h+=uKb.w-.36*ss(.42,.03,fc)-.14*ss(.1,-.9,n.y); if(uKb.y<.5) h+=.34*ss(.45,.98,dot(normalize(p-uCe.xyz),-rd)); if(lado<0.) h-=.2; sai(pinta(clamp(h,0.,1.3)),0.); }
