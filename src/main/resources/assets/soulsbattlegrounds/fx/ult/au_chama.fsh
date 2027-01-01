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
uniform float uH,uL,uVel,uDen,uAbre,uTopo,uLing,uDens,uFino,uIncl,uVale,uCupu,uCob,uAr; uniform vec2 uPt; uniform vec4 uLg[30]; uniform int uModo;
float largura(float h){ if(uModo==1) return mix(.46,1.,ss(-.06,.20,h))+(uAbre*max(h,0.)*(uAbre<0.?1.+max(h,0.):1.)-(1.-pot(clamp((h+.27)/.42,0.,1.),.6))*.46*uAr); return mix(mix(.38,1.,ss(-.06,.34,h)),pot(clamp((h+.27)/.60,0.,1.),.62)*(1.-.10*ss(.0,.33,h)),uAr)*(1.-pot(max(h,0.)/.84,2.5)); }
// uma língua inteira: um fuso 3D com lugar, altura, grossura, balanço e pulso próprios. Tudo que é dela no quadro vem pronto do processador (linguas)
float lingua(int i,vec3 p){ vec4 a=uLg[i*2], b=uLg[i*2+1]; float q=clamp(p.y/b.x,0.,1.), s=p.y*b.w-b.z; vec2 c=a.xy*(a.z+a.w*p.y)+vec2(-a.y,a.x)*(.16*sin(s)+.07*sin(p.y*4.3-b.z*2.1))*q*(uIncl>0.?.3:1.); return b.y*pot(1.-q,uFino)-length(p.xz-c)-max(p.y-b.x,0.)-max(.2-p.y,0.); }
float campo(vec3 p,bool fino){ float y=p.y, h=y/uH; p.xz-=centro(y); p.x+=.07*gn(vec3(y*.8-uK*2.2*uVel,1.7,uSem))*h; float r=length(p.xz); vec2 d=p.xz/max(r,1e-3);
 float w=largura(h)*uL*(1.+.05*uPul+.16*uEst), vv0=(r-w)*.86; if(vv0>1.3&&h<.6) return -9.; float inc=mix(.85,2.1,ss(.1,.85,h)), u=y-inc*max(vv0,-.35)+.35*gn(vec3(d*1.4,uSem)), forca=uDen*(1.+.35*uPul+.75*uEst)*mix(ss(-.03,.14,h),ss(-.2,.06,h),uAr);
 vec2 e=d*2.1; float alt=.50*dente(u,1.9,4.6*uVel,e,1.,uModo==1?uFino:1.1)+.21*dente(u+.31,4.6,9.*uVel,e*1.5,5.,1.05); if(fino) alt+=.085*dente(u,12.,19.*uVel,e*2.5,9.,1.); else alt+=.02; alt*=forca*ss(0.,.26,r); float D;
 if(uModo==0){ float s1=uPt.x, s2=uPt.y, pt=y-uH*.74, cr=(.63+.34*s1+.4*uEst)-pt, cm=.63+.34*s1+.4*uEst; vec2 c=p.xz-vec2(.8,.6)*(.10*(s2-.5)+.12*pt*(s1-.5)); float lg=.30*pot(max(cr,0.)/cm,1.2)+(h>.45?.07*uDen*dente(y-r*1.2,3.6,11.*uVel,e,12.,1.)*ss(0.,.25,cr):.03*uDen);
  float dC=(lg-length(c))-max(-.7-pt,0.)*.6-max(-1.3-pt,0.)*2.*uAr; D=max(alt-vv0,min(dC,.3)-max(-cr,0.)); if(uAr>.5) D=min(D,(h+.27)*uH*.8); }
 else { float L=-9.; if(uIncl<0.) for(int i=0;i<8;i++) L=max(L,lingua(i,p)); else { float k=floor((atan(p.z,p.x)/6.2831853+.5)*uVale); for(int i=-1;i<2;i++) L=max(L,lingua(int(mod(k+float(i),uVale)),p)); }
  float baixo=min(alt-vv0,(uH*uCupu*(1.+.25*uPul)+.6*alt-y)*.6); D=max(baixo,L+alt*.30*ss(.1,.6,uH-y)); D+=.05*exp(-abs(baixo-L)*5.); }
 return D; }
void corta(vec3 ro,vec3 rd,inout float ta){}
void reta(out vec3 ro,out vec3 rd){ vec3 w=normalize(vP-uCam), c=(uCam-uPe)/uTam; ro=vec3(dot(c,uBX),dot(c,uBY),dot(c,uBZ)); rd=vec3(dot(w,uBX),dot(w,uBY),dot(w,uBZ)); }
float meio(vec3 ro,vec3 rd,float yc){ float A=max(dot(rd.xz,rd.xz),1e-5), k=.02*(ro.y-yc)*rd.y, q=A+.02*rd.y*rd.y, tm=-(dot(ro.xz,rd.xz)+k)/q; vec2 ce=centro(ro.y+rd.y*tm); return -(dot(ro.xz-ce,rd.xz)+k)/q; }
uniform sampler2D uE; uniform vec4 uGu; void raio(float yc,out vec3 ro,out vec3 rd,out vec3 h,out float D,out float lat,out float tt){ ivec2 g=ivec2(floor(gl_FragCoord.xy*uGu.xw-.5)), mx=ivec2(uGu.yz)-1; vec2 m=vec2(-9.,1.), k[4]; float t0=1e9, t1=-1e9; for(int i=0;i<4;i++){ vec4 e=texelFetch(uE,clamp(g+ivec2(i&1,i>>1),ivec2(0),mx),0); k[i]=uFr<.5?e.xy:e.zw; if(k[i].x>m.x) m=k[i]; if(k[i].x>-.6){ t0=min(t0,k[i].y); t1=max(t1,k[i].y); } } if(m.x<-.48) discard;
 reta(ro,rd); float tm=max(meio(ro,rd,yc),.3); lat=length(ro.xz+rd.xz*tm-centro(ro.y+rd.y*tm)); if(uFr>.5&&m.x>.4&&lat*uTam<.37) discard; float ta=.3; corta(ro,rd,ta); tt=uFr<.5?max(m.y,tm):min(m.y,tm); if(tt<ta-.15) discard; h=ro+rd*tt; D=campo(h,true);
 if(t1-t0>.12&&D<.5){ for(int i=0;i<4;i++){ if(k[i].x<-.35||abs(k[i].y-m.y)<.04) continue; float t=uFr<.5?max(k[i].y,tm):min(k[i].y,tm), d=campo(ro+rd*t,true); if(d>D){ D=d; tt=t; } } float e=min(.25*(t1-t0),.3); for(int i=0;i<2;i++){ float a=campo(ro+rd*(tt+e),true), b=campo(ro+rd*(tt-e),true); if(a>D&&a>=b){ D=a; tt+=e; } else if(b>D){ D=b; tt-=e; } e*=.5; } h=ro+rd*tt; } }
void fundo(vec3 h,vec3 rd){ vec2 f=rd.xz/max(length(rd.xz),1e-3); vec3 k=h; if(uFr<.5) k.xz+=f*.42/uTam; vec3 P=uPe+(uBX*k.x+uBY*k.y+uBZ*k.z)*uTam+vec3(0.,.03,0.); vec4 c=projectionMatrix*viewMatrix*vec4(P,1.); gl_FragDepth=clamp(c.z/c.w*.5+.5,0.,.99999); }
void main(){ vec3 ro,rd,p; float D,lat,tt; raio(1.,ro,rd,p,D,lat,tt); float y=p.y, h=y/uH; vec2 d=p.xz/max(length(p.xz),1e-3);
 float fib=gn(vec3(d.x*4.+p.x*3.,y*1.5-uK*6.5*uVel,d.y*4.+p.z*3.+uSem)), fib2=gn(vec3(d.x*9.+p.x*8.,y*2.4-uK*9.*uVel,d.y*9.+p.z*8.)), aa=clamp(fwidth(D),.002,.045)+.004, dentro=ss(0.,aa*1.6,D), e=D*(1.+.55*fib+.25*fib2)/(1.+.5*uPul+1.5*uEst), mio=exp(-pot(max(e,0.)/.13,1.6)), faixa=exp(-max(e,0.)*2.9);
 float a=dentro*clamp(.80*mio+.88*faixa,0.,1.), hq=clamp(mio*1.1+.25*fib-.1,0.,1.); vec3 c=mix(cC,cB,ss(.12,.55,faixa)); c=mix(c,cA,ss(.45,.95,hq)*.9); a=max(a,dentro*.06); float fora=exp(-max(-D,0.)*7.)*(1.-dentro)*.26*ss(-.4,0.,D); c=mix(cC,c,dentro); a+=fora;
 if(uFr>.5) a*=.62*mix(.10,1.,ss(.38,.85,lat*uTam)); a*=ss(.9,2.2,tt*uTam)*mix(ss(-.16,.10,y),1.,uAr)*ss(0.,.35,uG); if(a<.004) discard; fundo(p,rd); c=teto(c*(1.+.25*uEst+.12*uPul)); o=vec4(c*a,a*uCob); }
