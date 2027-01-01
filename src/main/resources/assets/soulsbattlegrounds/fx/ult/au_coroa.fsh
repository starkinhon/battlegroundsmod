#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform float uK,uSem,uRit,uTam,uG,uEst,uPul,uFr; uniform int uPas; uniform vec3 uPe,uLim,uBX,uBY,uBZ,uLeva,cA,cB,cC; uniform mat4 projectionMatrix,viewMatrix; in vec3 vP; out vec4 o;
float sorte(float i,vec2 d,float r){ float k=uK*uRit+i*.37, a=floor(k)+ss(.35,1.,k-floor(k)); return gn(vec3(i*2.31+uSem,d*1.1+r)+vec3(0.,a*1.7,a*.9))*.8+.5; }
float dente(float u,float fr,float vel,vec2 d,float r,float af){ float x=u*fr-uK*vel, i=floor(x), f=x-i; f=f<.62?f/.62:(1.-f)/.38; return max(sorte(i,d,r),.12)*(.35+.9*fract(sin(i*12.99+r*7.7+uSem)*437.5))*pot(f,af); }
vec3 teto(vec3 c){ float m=max(c.r,max(c.g,c.b)); return m>1.?mix(c/m,vec3(1.),min(.6,m-1.)):c; }
vec2 centro(float y){ float b=max(y,0.); return vec2(dot(uLeva,uBX),dot(uLeva,uBZ))*b*b; }
void reta(out vec3 ro,out vec3 rd){ vec3 w=normalize(vP-uCam), c=(uCam-uPe)/uTam; ro=vec3(dot(c,uBX),dot(c,uBY),dot(c,uBZ)); rd=vec3(dot(w,uBX),dot(w,uBY),dot(w,uBZ)); }
float meio(vec3 ro,vec3 rd,float yc){ float A=max(dot(rd.xz,rd.xz),1e-5), k=.02*(ro.y-yc)*rd.y, q=A+.02*rd.y*rd.y, tm=-(dot(ro.xz,rd.xz)+k)/q; vec2 ce=centro(ro.y+rd.y*tm); return -(dot(ro.xz-ce,rd.xz)+k)/q; }
uniform float uForca,uTras;
void main(){ if(uTras<.02) discard; vec3 ro,rd; reta(ro,rd); vec3 C=vec3(0.); float AA=0., Z=1e9; vec3 pz=vec3(0.); float abre=1.+.35*uEst;
 for(int k=0;k<3;k++){ float fk=float(k), y0=-.62+.36*fk, s=(1.04-.22*fk)*abre, r0=.40+.07*fk, N=15.-2.*fk, le=(.66+.24*fk)*(.75+.35*uForca)*(1.+.6*uEst);
  for(int lado=0;lado<2;lado++){ vec2 ce=vec2(0.); float t=-1.; vec3 p=vec3(0.); bool ok=false;
   for(int v=0;v<2;v++){ vec2 q=ro.xz-ce; float h=r0+s*(ro.y-y0), A=dot(rd.xz,rd.xz)-s*s*rd.y*rd.y, B=dot(q,rd.xz)-s*rd.y*h, c=dot(q,q)-h*h, d=B*B-A*c; if(d<0.||abs(A)<1e-5){ ok=false; break; } d=sqrt(d); t=(-B+(lado==0?-d:d))/A; p=ro+rd*t; ok=true; ce=centro(p.y); }
   if(!ok||t*uTam<1.2) continue; float u=p.y-y0; if(u<0.||r0+s*u<0.||u>2.6) continue;
   vec2 q=p.xz-ce, dir=q/max(length(q),1e-3); float R=max(length(q),.2), L=u*sqrt(1.+s*s), an=atan(q.y,q.x)/6.2831853+.5;
   float w=an*N+fk*.37+.30*gn(vec3(dir*1.7,L*1.1-uK*3.2+fk*5.)), i=floor(w), f=w-i; i=mod(i,N); float m=.34+.32*fract(sin(i*37.1+fk*9.)*91.7); f=f<m?f/m:(1.-f)/(1.-m);
   float gr=clamp(.95+1.1*gn(vec3(dir*.9,uK*1.7+fk*3.)),.45,1.3), al=le*gr*(.22+.34*fract(sin(i*12.99+fk*7.7)*437.5)+1.05*max(sorte(i,vec2(fk,2.),61.+fk*7.),.05)); al=1.30*(1.-exp(-al/1.15)); float dd=al*(.34+.66*pot(f,1.35))+.05*gn(vec3(dir*6.,L*2.5-uK*9.))-L, inc=.66*al*N/(3.14159*R), D=dd/sqrt(1.+inc*inc)*1.35;
   float fib=gn(vec3(dir*5.+fk,L*.9-uK*7.)), fib2=gn(vec3(dir*13.,L*1.3-uK*11.+fk)), aa=.006+.0035*t*uTam, den=ss(0.,aa,D), e=max(D,0.)*(1.+.5*fib+.25*fib2)/(1.+1.5*uEst), mio=exp(-pot(e/.055,1.5)), faixa=exp(-e*5.);
   float a=den*clamp(.85*mio+.60*faixa+.10*ss(-.1,.6,fib),0.,1.), fora=exp(-max(-D,0.)*13.)*(1.-den)*.26*ss(-.32,0.,D); vec3 c=mix(cC,cB,ss(.12,.55,faixa)); c=mix(c,cA,ss(.45,.95,clamp(mio*1.1+.25*fib-.1,0.,1.))*.9); c=mix(cC,c,den);
   a=(a+fora)*ss(0.,.62,L)*ss(1.6,3.1,t*uTam)*(.95-.12*fk)*(.55+.45*ss(-.2,.5,abs(dot(normalize(vec3(dir.x,-s,dir.y)),rd))));
   C=C*(1.-a*.62)+c*a; AA=AA*(1.-a*.62)+a*.62; if(a>.02&&t<Z){ Z=t; pz=p; } } }
 float G=uG*uTras; if(AA*G<.004) discard; vec3 P=uPe+(uBX*pz.x+uBY*pz.y+uBZ*pz.z)*uTam; vec4 c=projectionMatrix*viewMatrix*vec4(P,1.); gl_FragDepth=clamp(c.z/c.w*.5+.5,0.,.99999); o=vec4(teto(C*(1.+.25*uEst))*G,AA*G); }
