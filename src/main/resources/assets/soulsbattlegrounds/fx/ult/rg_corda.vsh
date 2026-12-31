#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Its ropes: they shake, and give in where someone leans on them (from forja/itadori-ringue by mod/extrair-ringue.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix,modelMatrix; in vec3 position;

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
uniform vec4 uEmp[4],uVib; uniform float uCr,uK; in vec4 aS; in vec3 aC; out vec3 vW,vN,vC; out float vU; vec3 lado(float s,float u,float o,float y){ return s<.5?vec3(u,y,-14.0-o):s<1.5?vec3(14.0+o,y,u):s<2.5?vec3(-u,y,14.0+o):vec3(-14.0-o,y,-u); }
float fora(float s,float u,float y,out float dy){ float L=13.3; float viv=uVib[int(s+.5)]; float o=viv*cos(u/L*1.5708)*sin(uK*58.+y*2.)*.34+viv*sin(u/L*6.283)*sin(uK*91.+y)*.12; dy=-.05*cos(u/L*1.5708)+viv*cos(u/L*4.712)*cos(uK*74.+y*3.)*.12; vec4 E=uEmp[int(s+.5)]; if(E.z>.001){ float c=s>1.5?-E.y:E.y, d=u<c?(u+L)/(c+L):(L-u)/(L-c); d=clamp(d,0.,1.); float al=mix(.42,1.,exp(-pot((y-E.w)/1.35,2.))); d=d-.10*exp(-pot((u-c)/.8,2.)); o+=E.z*al*d*mix(d,1.,.65); dy+=(E.w-y)*.16*min(E.z,1.)*exp(-pot((u-c)/1.6,2.)); } return o; }
void main(){ float L=13.3, s=aS.x, y=aS.y; float g=clamp(uCr*1.25-.07*aS.z,0.,1.); float u=mix(-L,L,position.x*g); float d1,d2; float o=fora(s,u,y,d1), o2=fora(s,u+.1,y,d2); vec3 c=lado(s,u,o,y+d1), t=normalize(lado(s,u+.1,o2,y+d2)-c); vec3 b=normalize(cross(vec3(0.,1.,0.),t)), a=cross(t,b); float an=position.y*6.28318+.785; vec3 n=b*cos(an)+a*sin(an); float r=.135*(1.+.0*u); vec3 p=c+n*r*1.2; vW=p; vN=n; vC=aC; vU=u; if(g<=0.){ gl_Position=vec4(2.,2.,2.,1.); return; } gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
