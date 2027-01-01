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
uniform float uYc; vec2 metade(vec3 ro,vec3 rd,float tm,float fim){ float L=fim-tm, bt=tm, bd=-9., ant=0., pas=.03; for(int i=0;i<=uPas;i++){ float u=pot(float(i)/float(uPas),1.5), t=tm+L*u, d=campo(ro+rd*t,false); if(d>bd){ bd=d; bt=t; pas=max(u-ant,.03); } ant=u; if(bd>.62) break; }
 if(bd>-.75&&bd<.62){ float e=pas*L*.5; for(int i=0;i<3;i++){ float a=campo(ro+rd*(bt+e),false), b=campo(ro+rd*(bt-e),false); if(a>bd&&a>=b){ bd=a; bt+=e; } else if(b>bd){ bd=b; bt-=e; } e*=.5; } } return vec2(bd,bt); }
void main(){ vec3 ro,rd; reta(ro,rd); float R=uLim.x, A=max(dot(rd.xz,rd.xz),1e-5), B=dot(ro.xz,rd.xz), q=B*B-A*(dot(ro.xz,ro.xz)-R*R); o=vec4(-9.,1.,-9.,1.); if(q<0.) return; q=sqrt(q); float iy=1./(abs(rd.y)<1e-4?1e-4:rd.y), y1=(uLim.y-ro.y)*iy, y2=(uLim.z-ro.y)*iy, ta=max(max((-B-q)/A,min(y1,y2)),.3), tb=min((-B+q)/A,max(y1,y2)); corta(ro,rd,ta); if(tb<=ta) return;
 float tm=clamp(meio(ro,rd,uYc),ta,tb); o=vec4(metade(ro,rd,tm,tb),metade(ro,rd,tm,ta)); }
