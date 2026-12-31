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
uniform vec4 uFoc,uTt,uAle; uniform vec4 uSo[8]; uniform vec4 uCa; uniform float uDom;
vec3 luzRing(vec3 w,vec3 n){ float q=max(abs(w.x),abs(w.z)); float up=.52+.48*max(n.y,0.); float la=.62+.38*abs(n.z)+.10*n.x; float d=mix(la*.72,1.,max(n.y,0.));
 vec3 c=vec3(.030,.034,.052); float f=ss(uFoc.z,uFoc.z*.62,length(w.xz-uFoc.xy)); c+=vec3(1.05,.99,.88)*f*uFoc.w*d;
 float s=0.; vec2 L[4]=vec2[4](vec2(-7.,-7.),vec2(7.,-7.),vec2(-7.,7.),vec2(7.,7.)); for(int i=0;i<4;i++){ float l=length(w.xz-L[i]); s+=uTt[i]*(.42*ss(21.,3.,l)); } s*=mix(1.,.45,ss(17.2,21.,q))*ss(34.,15.,q); c+=vec3(1.,.965,.90)*min(s,1.05)*d*(w.y<-.3?.40:1.);
 float bz=ss(15.,2.,length(w.xz+14.)), vr=ss(15.,2.,length(w.xz-14.)), to=dot(uTt,vec4(.25)); c+=(vec3(.08,.26,1.)*bz+vec3(1.,.10,.09)*vr)*.50*to*d;
 { vec2 K[4]=vec2[4](vec2(-1.,-1.),vec2(1.,-1.),vec2(-1.,1.),vec2(1.,1.)); for(int i=0;i<4;i++){ float l=length(vec3(w.x-K[i].x*12.4,(w.y-2.)*.7,w.z-K[i].y*12.4)); c+=(i==0?vec3(.35,.55,1.25):i==3?vec3(1.3,.42,.36):vec3(1.,.98,.92))*uCa[i]*1.1/(1.+l*l*.10)*ss(11.,3.,l)*(.6+.4*max(n.y,0.)); } }
 c=mix(c,c*vec3(.80,.11,.12)+vec3(.08,.0,.0),uAle.x); vec3 b=uBola-w; float k=1./(1.+dot(b,b)/(uAlc*uAlc)*4.); c+=uCorL*uLuz*k*(.35+.65*max(dot(n,normalize(b)),0.)); return c; }
float somb(vec3 w,vec3 p){ return exp(-pot(length(w.xz-p.xz)/(.52+.12*p.y),2.))*.62*exp(-max(p.y,0.)*.55); }
vec3 tom(vec3 c){ float m=max(c.r,max(c.g,c.b)); if(m>.82){ float n=.82+.18*(1.-exp(-(m-.82)/.42)); c=mix(c*n/m,vec3(n),ss(1.,2.6,m)*.75); } return c; }
in vec3 vD; out vec4 o; void main(){ vec3 d=normalize(vD), s; s=vec3(.005,.006,.011); float az=atan(d.z,d.x), el=d.y; float fi=ss(-.10,.0,el)*ss(.46,.22,el); float li=fract(el*26.); s+=vec3(.030,.034,.052)*fi*ss(.0,.12,li)*ss(.34,.2,li)*uAle.y; for(int k=0;k<2;k++){ vec2 g=vec2(az*(24.+7.*float(k)),el*26.+float(k)*.5), ce=floor(g), f=fract(g)-.5; float h=h1(vec3(ce,float(k)*9.+3.)), q=uT*(.55+.5*h)+h*37.; float liga=step(1.-uAle.z,h1(vec3(ce,floor(q)+float(k)*5.)))*exp(-fract(q)*16.); f-=(vec2(h,fract(h*17.))-.5)*.5; f.x*=.9; float e=exp(-dot(f,f)*160.)+.5*exp(-abs(f.x)*60.)*exp(-abs(f.y)*7.)+.5*exp(-abs(f.y)*60.)*exp(-abs(f.x)*7.); s+=vec3(.92,.96,1.1)*e*liga*fi*1.5; }  o=vec4(s,1.); }
