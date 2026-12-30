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
vec3 pinta(float h){ vec3 c=vec3(.27,.014,.016); c=mix(c,vec3(.80,.085,.018),ss(.09,.13,h)); c=mix(c,vec3(.98,.36,.03),ss(.29,.33,h)); c=mix(c,vec3(1.04,.70,.12),ss(.52,.56,h)); return mix(c,vec3(1.16,1.04,.70),ss(.80,.84,h)); }
uniform mat4 uInv,uVP; uniform float uE,uRc,uRb,uG,uAb,uSol,uSem,uApaga,uEs; uniform vec3 uB0,uB1; in vec3 vW; out vec4 o;
const float CP=1.35;
float cabeca(vec3 p, out float yn){ float d=CP-p.z, w=.70*pot(max(d,.0001),.82)*uAb; float cau=max(-p.z-.02,0.); w+=cau*.30;
 { float sl=uSol+ss(.0,1.0,cau)*1.1, ay=abs(p.y), ax=abs(p.x), qy=ay/max(w,.05), w2=w*.52, qx=ax/max(w2,.05); float r0=min(max((ay-w)*.78,ax-(.155*sqrt(max(1.-qy*qy,0.))*min(1.,d*1.6)+.012)),max((ax-w2)*.85,ay-(.12*sqrt(max(1.-qx*qx,0.))*min(1.,d*1.6)+.012))); r0=max(r0,-d*.7); if(r0>.30+.26*sl){ yn=0.; return r0-(.14+.14*sl); } } w-=.70*max(w-1.02*uAb,0.);
 float aberto=ss(.0,1.0,cau); vec3 q=vec3(p.y/max(w,.05),p.z,p.x); float m=gn(vec3(q.x*2.3+uSem,p.z*.75+uT*2.6,p.x*1.5))*.62+gn(vec3(q.x*5.2,p.z*1.7+uT*4.4,p.x*3.+uSem))*.30;
 float ay=abs(p.y), ax=abs(p.x), qy=ay/max(w,.05), w2=w*.52, qx=ax/max(w2,.05); float solta=uSol+aberto*1.1;
 float N=m*(.05+.10*ss(.15,1.1,d)+.16*solta)*min(1.,d*1.4); float a=max((ay-w-N*1.2+max(ax-.02,0.)*1.9)*.60, ax-(.170*pot(max(1.-qy,0.),.62)*min(1.,d*1.6)+.012)-N*.42*(1.-.7*ss(.3,1.,qy))); float b=max((ax-w2-N*1.2+max(ay-.02,0.)*1.7)*.62, ay-(.135*pot(max(1.-qx,0.),.62)*min(1.,d*1.6)+.012)-N*.42*(1.-.7*ss(.3,1.,qx)));
 float r=min(a,b); yn=a<b?p.y/max(w,.05):p.x/max(w2,.05);
 // atrás ele se abre em línguas: a borda recua e avança com a mecha
 r=max(r,(cau-.10-1.05*max(0.,m+.34+.12*uSol))*.6); r=max(r,-d*.7);
 // os dois vãos perto do punho
 vec2 f=vec2((ay-.33*uAb)/.115,(p.z-.13)/.27); float fu=ss(.45,.95,uAb); r=max(r,(fu-length(f))*.10); return r; }
float mapa(vec3 p, out float qual, out float yn){ float r=1e3; qual=0.; yn=0.;
 if(uRc>.002){ float z=clamp(p.z,-uE,.02), k=(z+uE)/max(uE,.01), af=.55+.45*sin(3.1416*clamp(k*.9+.05,0.,1.)); float zz=z*min(1.,.11/max(uRc,.01)); float ex=length(vec3(p.xy,p.z-z)); if((ex-uRc*2.3)*.6>.15) r=(ex-uRc*2.3)*.6; else { float g=zz*7.5-uT*9.; vec2 v=p.xy-uRc*.34*vec2(cos(g),sin(g)); float an=atan(v.y,v.x); float rr=uRc*af*(1.+.30*sin(an*3.+zz*10.-uT*12.)+.45*gn(vec3(cos(an),sin(an),zz*2.2-uT*3.2))); r=(length(vec3(v,p.z-z))-rr)*.6; } yn=.55; }
 if(uRb>.002){ vec3 q=p+vec3(0.,0.,uE*.5); q.z/=uEs; float L=length(q); if((L-uRb*1.4)*.6<r+.12){ float g=uT*3.4+L*4./uRb*.35; vec2 s=mat2(cos(g),-sin(g),sin(g),cos(g))*q.yz; vec3 h=vec3(q.x,s)/uRb; float n=gn(h*1.7+vec3(0.,-uT*.9,uSem))*.8+gn(h*3.9+uT*.7)*.36; float b=(L-uRb*(1.+.30*n))*.6; float k=clamp(.5+.5*(r-b)/.12,0.,1.); r=mix(r,b,k)-.12*k*(1.-k); if(k>.5){ qual=1.; yn=n; } } else if(r>1e2) r=(L-uRb*1.4)*.6; }
 if(uG>.01){ float y2; float c=cabeca(p/uG,y2)*uG*.62; if(c<r){ r=c; qual=2.; yn=y2; } } return r; }
void main(){ vec3 ro=(uInv*vec4(uCam,1.)).xyz, rd=normalize(mat3(uInv)*(vW-uCam)); vec3 iv=1./(rd+vec3(1e-6)); vec3 a=(uB0-ro)*iv,b=(uB1-ro)*iv; vec3 mi=min(a,b),ma=max(a,b); float t=max(max(mi.x,mi.y),max(mi.z,0.)), t1=min(ma.x,min(ma.y,ma.z)); if(t1<=t) discard;
 float q,yn,d=1.; bool ac=false; float eps=.004*max(uG,.6), tp=t; for(int i=0;i<56;i++){ d=mapa(ro+rd*t,q,yn); if(d<eps){ ac=true; break; } tp=t; t+=max(d,eps); if(t>t1) break; } if(!ac) discard; if(d<0.){ float ta=tp, tb=t; for(int i=0;i<5;i++){ t=(ta+tb)*.5; if(mapa(ro+rd*t,q,yn)<eps) tb=t; else ta=t; } t=tb; d=mapa(ro+rd*t,q,yn); }
 vec3 p=ro+rd*t; float x1,x2; vec2 e=vec2(.012*max(uG,.5),0.); float d0=mapa(p,x1,x2); vec3 n=normalize(vec3(mapa(p+e.xyy,x1,x2)-d0,mapa(p+e.yxy,x1,x2)-d0,mapa(p+e.yyx,x1,x2)-d0)); float fr=1.-abs(dot(n,rd)); float h;
 if(q>1.5){ vec3 g=p/uG; float tr=ss(.80,.975,abs(rd.z)), gx=g.x*3.4*tr, gz=mix(g.z,-.55-.5*abs(yn),tr); /* de trás o raio corre rente à asa: a pintura vai pelo corte dela, não pela fundura */ float ay=abs(yn), dd=CP-gz; float me=gn(vec3(yn*3.1+uSem,gz*.8+uT*3.,1.3+gx))*.7+gn(vec3(yn*7.5,gz*1.5+uT*4.8,4.7+gx*1.6))*.45; h=.86-.50*pot(ay,1.4)-.30*ss(.7,2.0,dd)+me*.62; h-=.30*ss(.10,.34,gn(vec3(yn*9.+uSem,gz*.9+uT*3.6,8.+gx))); h-=.55*(1.-tr)*ss(.62,.98,fr)*ss(.1,.5,dd); float vao=length(vec2((abs(g.y)-.33*uAb)/.115,(gz-.13)/.27)); h=min(h,mix(.05,1.,ss(ss(.45,.95,uAb)*1.05-.02,ss(.45,.95,uAb)*1.5,vao))); h=min(h,mix(.12,1.2,ss(1.0,.80,ay))); h+=.42*mix(ss(.2,.9,abs(n.z)),.55,tr)*ss(.0,-.5,gz)*ss(.9,.3,ay); }
 else if(q>.5) h=.56+yn*.85-.62*ss(.45,.95,fr); else { float an=atan(p.y,p.x), zz=p.z*min(1.,.11/max(uRc,.01)); h=.62+.55*sin(an*2.+zz*8.-uT*11.)*gn(vec3(zz*3.-uT*4.,an,2.))-.7*ss(.5,.95,fr); }
 h-=uApaga; if(h<-.08) discard; vec4 c=uVP*vec4(uCam+normalize(vW-uCam)*t,1.); gl_FragDepth=c.z/c.w*.5+.5; o=vec4(pinta(h),1.); }
