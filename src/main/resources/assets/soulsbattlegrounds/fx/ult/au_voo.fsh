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
uniform sampler2D uE; uniform vec4 uGu; void raio(float yc,out vec3 ro,out vec3 rd,out vec3 h,out float D,out float lat,out float tt){ ivec2 g=ivec2(floor(gl_FragCoord.xy*uGu.xw-.5)), mx=ivec2(uGu.yz)-1; vec2 m=vec2(-9.,1.), k[4]; float t0=1e9, t1=-1e9; for(int i=0;i<4;i++){ vec4 e=texelFetch(uE,clamp(g+ivec2(i&1,i>>1),ivec2(0),mx),0); k[i]=uFr<.5?e.xy:e.zw; if(k[i].x>m.x) m=k[i]; if(k[i].x>-.6){ t0=min(t0,k[i].y); t1=max(t1,k[i].y); } } if(m.x<-.48) discard;
 reta(ro,rd); float tm=max(meio(ro,rd,yc),.3); lat=length(ro.xz+rd.xz*tm-centro(ro.y+rd.y*tm)); if(uFr>.5&&m.x>.4&&lat*uTam<.37) discard; float ta=.3; corta(ro,rd,ta); tt=uFr<.5?max(m.y,tm):min(m.y,tm); if(tt<ta-.15) discard; h=ro+rd*tt; D=campo(h,true);
 if(t1-t0>.12&&D<.5){ for(int i=0;i<4;i++){ if(k[i].x<-.35||abs(k[i].y-m.y)<.04) continue; float t=uFr<.5?max(k[i].y,tm):min(k[i].y,tm), d=campo(ro+rd*t,true); if(d>D){ D=d; tt=t; } } float e=min(.25*(t1-t0),.3); for(int i=0;i<2;i++){ float a=campo(ro+rd*(tt+e),true), b=campo(ro+rd*(tt-e),true); if(a>D&&a>=b){ D=a; tt+=e; } else if(b>D){ D=b; tt-=e; } e*=.5; } h=ro+rd*tt; } }
void fundo(vec3 h,vec3 rd){ vec2 f=rd.xz/max(length(rd.xz),1e-3); vec3 k=h; if(uFr<.5) k.xz+=f*.42/uTam; vec3 P=uPe+(uBX*k.x+uBY*k.y+uBZ*k.z)*uTam+vec3(0.,.03,0.); vec4 c=projectionMatrix*viewMatrix*vec4(P,1.); gl_FragDepth=clamp(c.z/c.w*.5+.5,0.,.99999); }
void main(){ if(uTras>.98) discard; vec3 ro,rd,p; float D,lat,tt; raio(.4,ro,rd,p,D,lat,tt); float y=p.y, Lt=(2.2+3.4*uForca)*(1.+.3*uEst), h=(y+1.42)/(Lt+1.42), k=ss(.25,.75,length(rd.xz)); vec2 d=p.xz/max(length(p.xz),1e-3);
 float fib=gn(vec3(d.x*3.+p.x*4.,y*.75-uK*8.,d.y*3.+p.z*4.+uSem)), fib2=gn(vec3(d.x*8.+p.x*9.,y*1.3-uK*13.,d.y*8.+p.z*9.)), aa=clamp(fwidth(D),.002,.045)+.004, dentro=ss(0.,aa*1.6,D), e=D*(1.+.5*fib+.25*fib2)/(1.+1.5*uEst), mio=exp(-pot(max(e,0.)/.12,1.6)), faixa=exp(-max(e,0.)*3.1), a=dentro*clamp(.80*mio+.85*faixa,0.,1.);
 float cauda=k*ss(.24,.60,h)*dentro*(.30+.5*ss(-.1,.5,fib)); a=max(a,cauda); float hq=clamp(mio*1.1+.25*fib-.1,0.,1.); vec3 c=mix(cC,cB,ss(.12,.55,max(faixa,cauda))); c=mix(c,cA,max(ss(.45,.95,hq)*.9,k*ss(.35,.65,fib)*ss(.25,.6,h)*(1.-ss(.7,1.,h)))); a=max(a,dentro*.05*k); float fora=exp(-max(-D,0.)*7.)*(1.-dentro)*.24*ss(-.4,0.,D); c=mix(cC,c,dentro); a+=fora; a*=1.-.55*ss(.75,1.05,h);
 if(uFr>.5) a*=.62*mix(.12,1.,ss(.32,.75,lat*uTam)); a*=1.-uTras; a*=ss(1.9,3.7,tt*uTam)*uG; if(a<.004) discard; fundo(p,rd); c=teto(c*(1.+.25*uEst)); o=vec4(c*a,a*.62); }
