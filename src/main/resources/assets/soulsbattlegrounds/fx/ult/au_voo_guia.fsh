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
uniform float uForca;
float campo(vec3 p,bool fino){ float y=p.y, yp=max(y,0.); p.xz-=centro(y); p.xz+=vec2(.8,.6)*.13*gn(vec3(y*.9-uK*4.,1.7,uSem))*ss(0.,2.5,yp); float r=length(p.xz), W=.80*(1.+.35*uEst), Lt=(2.2+3.4*uForca)*(1.+.3*uEst), y0=-1.42, h=(y-y0)/(Lt-y0), hh=clamp(h,0.,1.); vec2 d=p.xz/max(r,1e-3);
 float ws=W*(hh<.2?sqrt(max(1.-pot(1.-hh/.2,2.),0.)):pot(1.-(hh-.2)/.8,.85)), vl=(r-ws)*.9+max(y0-y,0.)+max(y-Lt,0.); if(vl>.9) return -9.; float u=y-1.6*max(vl,-.3)+.5*gn(vec3(d*1.5,uSem));
 float an=atan(p.z,p.x)/6.2831853+.5, w=an*11.+.45*gn(vec3(y*.5-uK*2.4,d+uSem)), i=floor(w), f=w-i, k=mod(i,11.), m=.3+.4*fract(sin(k*37.1)*91.7); f=f<m?f/m:(1.-f)/(1.-m); float li=max(sorte(k,vec2(1.,2.),61.),.05)*pot(f,1.4); vec2 e=d*2.1;
 float al=(.36*dente(u,1.25,6.5,e,1.,1.15)+.17*dente(u+.31,3.1,13.,e*1.5,5.,1.05))*(.45+1.1*li)+.50*li*ss(.05,.2,h)*(1.-ss(.3,.75,h)); if(fino) al+=.08*dente(u,8.,27.,e*2.,9.,1.); else al+=.02; al*=ss(.02,.22,h)*(1.-.45*hh)*(.75+.35*uForca)*(1.+.7*uEst);
 float ras=ss(.30,1.,h)*(.30+.34*gn(vec3(p.x*3.4,y*.42-uK*3.4,p.z*3.4+uSem))+.22*gn(vec3(p.x*8.,y*.8-uK*6.5,p.z*8.)))*.62; return al-vl-ras*ss(0.,.3,.55-r); }
uniform float uTras; void corta(vec3 ro,vec3 rd,inout float ta){ ta=max(ta,1.9/uTam); }
void reta(out vec3 ro,out vec3 rd){ vec3 w=normalize(vP-uCam), c=(uCam-uPe)/uTam; ro=vec3(dot(c,uBX),dot(c,uBY),dot(c,uBZ)); rd=vec3(dot(w,uBX),dot(w,uBY),dot(w,uBZ)); }
float meio(vec3 ro,vec3 rd,float yc){ float A=max(dot(rd.xz,rd.xz),1e-5), k=.02*(ro.y-yc)*rd.y, q=A+.02*rd.y*rd.y, tm=-(dot(ro.xz,rd.xz)+k)/q; vec2 ce=centro(ro.y+rd.y*tm); return -(dot(ro.xz-ce,rd.xz)+k)/q; }
uniform float uYc; vec2 metade(vec3 ro,vec3 rd,float tm,float fim){ float L=fim-tm, bt=tm, bd=-9., ant=0., pas=.03; for(int i=0;i<=uPas;i++){ float u=pot(float(i)/float(uPas),1.5), t=tm+L*u, d=campo(ro+rd*t,false); if(d>bd){ bd=d; bt=t; pas=max(u-ant,.03); } ant=u; if(bd>.62) break; }
 if(bd>-.75&&bd<.62){ float e=pas*L*.5; for(int i=0;i<3;i++){ float a=campo(ro+rd*(bt+e),false), b=campo(ro+rd*(bt-e),false); if(a>bd&&a>=b){ bd=a; bt+=e; } else if(b>bd){ bd=b; bt-=e; } e*=.5; } } return vec2(bd,bt); }
void main(){ vec3 ro,rd; reta(ro,rd); float R=uLim.x, A=max(dot(rd.xz,rd.xz),1e-5), B=dot(ro.xz,rd.xz), q=B*B-A*(dot(ro.xz,ro.xz)-R*R); o=vec4(-9.,1.,-9.,1.); if(q<0.) return; q=sqrt(q); float iy=1./(abs(rd.y)<1e-4?1e-4:rd.y), y1=(uLim.y-ro.y)*iy, y2=(uLim.z-ro.y)*iy, ta=max(max((-B-q)/A,min(y1,y2)),.3), tb=min((-B+q)/A,max(y1,y2)); corta(ro,rd,ta); if(tb<=ta) return;
 float tm=clamp(meio(ro,rd,uYc),ta,tb); o=vec4(metade(ro,rd,tm,tb),metade(ro,rd,tm,ta)); }
