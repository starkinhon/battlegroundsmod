#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The whirl, the beam and the blast of Ea, raymarched.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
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
uniform float uBl,uL,uRv,uHead,uTail,uSpin,uFlow,uFade,uMode,uHeat,uVt,uKx,uRx; uniform vec3 uO,uX,uY,uZ,uE; uniform float uPoe; const float uSeed=3.3;
mat2 rot(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); }
float rad(float z){ float hug=mix(.27,.21,clamp(z/uBl,0.,1.))+.04*sin(z*9.-uFlow*9.)*step(z,uBl); if(uMode<.5){ float k=clamp((z-uBl*.5)/(uL-uBl*.5),0.,1.); return hug+uRv*(.34*pot(k,1.05)+.66*pot(k,3.4)); }
 float hd=1.-ss(uHead-uRv*1.1,uHead,z); return hug*ss(uTail-.5,uTail+1.5,z+.5)+uRv*(1.-exp(-max(z-uBl*.55,0.)*.075))*(.02+.98*sqrt(max(hd,0.)))*(1.+.10*sin(z*.16-uFlow*1.1))*ss(uTail-1.,uTail+14.,z+2.); }
vec2 axis(float z,float R){ if(uMode<.5){ float a=ss(uBl,30.,z)*ss(8.,40.,uL); return a*vec2(sin(z*.085-uFlow*.55)*2.6+sin(z*.21-uFlow*.9)*.7,cos(z*.07-uFlow*.45)*2.4); } float wb=min(max(z-uBl,0.)*.06,1.)*R*.13; return vec2(sin(z*.33-uFlow*1.9),cos(z*.27-uFlow*1.6))*wb; }
float field(vec3 q,out vec3 e){ e=vec3(0.); float z=q.z; if(z<0.||z>uL) return 0.; if(uMode>.5&&(z>uHead||z<uTail)) return 0.; float R=rad(z); q.xy+=axis(z,R); float r=length(q.xy), k=r/max(R,.05); if(k>1.35) return 0.;
 float tw=uMode<.5?6.5*log(1.+z*.85):z*.17+3.2*log(1.+z); float lay=k<.34?0.:k<.72?1.:2.; float dir=lay==1.?-1.:1.; float sp=lay==0.?1.6:lay==1.?1.2:.8;
 vec2 xy=rot(dir*(uSpin*sp-tw*(1.3-.25*lay)))*q.xy; float s=1./max(R,.1); vec3 np=vec3(xy*s*2.3,(uMode<.5?5.*log(1.+z*.22):z*.085+.9*log(1.+z))-uFlow*(.5+.35*(2.-lay))+lay*7.3+uSeed);
 float n=fbm3(np); float rg=1.-abs(gn(np*vec3(2.3,2.3,2.6)+3.1))*2.; rg=pot(clamp(rg,0.,1.),4.);
 float shell=lay==0.?1.-ss(.10,.33,k):lay==1.?ss(.34,.44,k)*(1.-ss(.62,.72,k)):ss(.72,.82,k)*(1.-ss(.95,1.3,k+n*.25));
 float d=shell*(lay==0.?.35+1.5*ss(-.35,.3,n):1.9*ss(-.16,.30,n+rg*.24)); float hf=uMode>.5?exp(-pot((uHead-z)/(uRv*.9),2.)):0.;
 if(lay==0.) e=mix(vec3(1.5,.22,.2),vec3(2.6,1.9,1.6),ss(.22,.02,k))*(1.+.5*n)*uHeat; else if(lay==1.) e=mix(vec3(.14,.0,.012),vec3(1.9,.09,.12),clamp(rg*1.1+ss(.08,.6,n)*.38,0.,1.))*uHeat; else e=mix(vec3(.02,.006,.012),vec3(1.5,.06,.10),clamp(rg*1.05-.12,0.,1.))*uHeat+vec3(.05,.02,.025);
 e+=vec3(1.6,.5,.4)*hf*(.4+rg); d*=1.+hf; d*=ss(0.,uBl*.45,z+n*uBl*.25);
 if(uMode<.5){ float k2=z/uL, er=ss(.70,1.,k2+(k-.5)*.10*k2); float bn=gn(vec3(xy*s*1.5,z*.12-uFlow*.4))*.5+.5; d=max(0.,d*(1.-er*.2)+er*(1.-er)*1.3*bn-er*er*(1.1*bn+1.2)); e=mix(e,vec3(.20,.018,.03)*(.5+1.5*bn)+e*.35,er*.75); }
 return d*uFade; }
vec4 vortice(vec3 rw,float cena,out float perto){ perto=1e4; vec3 wo=uCam-uO, ro=vec3(dot(wo,uX),dot(wo,uY),dot(wo,uZ)), rd=vec3(dot(rw,uX),dot(rw,uY),dot(rw,uZ)); float M=uRv*1.4; vec3 inv=1./rd, a=(vec3(-M,-M,0.)-ro)*inv, b=(vec3(M,M,uL)-ro)*inv; vec3 mn=min(a,b), mx=max(a,b); float t0=max(max(max(mn.x,mn.y),mn.z),0.), t1=min(min(min(mx.x,mx.y),mx.z),cena); if(t1<=t0) return vec4(0.,0.,0.,1.);
 float t=t0, jt=grao(); vec3 acc=vec3(0.); float Tr=1.; bool was=false; for(int i=0;i<118;i++){ if(t>=t1) break; vec3 p=ro+rd*t, e; float R=rad(p.z), of=length(p.xy+axis(p.z,R))-R*1.36; if(of>0.){ t+=max(of*.55,.02+R*.03); was=false; continue; } float st=max(R*(uMode>.5?.058:.085),.012+t*.0011); if(!was){ was=true; t+=st*jt; continue; } float d=field(p,e); if(d>.003){ perto=min(perto,t); float al=1.-exp(-d*st*3.4/max(R*1.02,.05)); acc+=Tr*al*e*mix(.38,1.,ss(2.,20.,t)); Tr*=1.-al; if(Tr<.02) break; } t+=st; }
 return vec4(acc,Tr); }
// feixes largos que abrem do miolo e viram pó, com a terra levantada em anel embaixo
vec4 estouro(vec3 rd,float cena,out float perto){ perto=1e4; vec3 oc=uCam-uE; float Rb=uRx*1.22+40., b=dot(oc,rd), c=dot(oc,oc)-Rb*Rb, h=b*b-c; if(h<0.) return vec4(0.,0.,0.,1.); h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y+26.)/-rd.y); if(t1<=t0) return vec4(0.,0.,0.,1.);
 float dt=(t1-t0)/64., t=t0+dt*grao(); vec3 acc=vec3(0.); float Tr=1., k=uKx, front=1.-pot(1.-min(1.,k*1.7),3.2);
 for(int i=0;i<64;i++){ vec3 w=uCam+rd*t-uE, q=w/uRx; float r=length(q); vec3 d=q/max(r,1e-3);
  if(k<1.&&r<1.25&&q.y>-.06){ float big=gn(d*2.6+4.7), fin=gn(d*7.5+8.+k*.5); float sh=ss(.02,.42,big*.75+fin*.42); float len=front*(.42+.72*clamp(big*1.3+.45+fin*.3,0.,1.)); float wisp=gn(vec3(d*4.2)+vec3(0.,0.,r*3.4-k*5.)+4.7)*.5+.5;
   float beam=sh*(1.-ss(len*.55,len,r))*ss(k*.95-.12,k*.95+.16,r)*(.35+.9*wisp)*.8; float mist=ss(.40+k*.34,.86,wisp+(1.-r/max(front,.05))*.22)*(1.-ss(front*.62,front*.95,r))*ss(k*.75-.1,k*.75+.2,r)*.5; float cr=.34*(1.-ss(.12,.52,k))+.001; float core=(1.-ss(cr*.35,cr,r+.05*fin))*3.; float den=(beam*1.5+mist)*pot(max(0.,1.-k),.7)+core;
   if(den>.004){ perto=min(perto,t); float hot=clamp(core+(1.-r/max(len,.05))*.75*(1.-k*.8),0.,1.); vec3 cc=mix(mix(vec3(.03,0.,.008),vec3(.62,.012,.035),ss(0.,.42,hot+wisp*.35)),vec3(1.7,1.,.9),ss(.45,1.,hot))*(1.05+.5*beam); float al=1.-exp(-den*dt/uRx*5.2); acc+=Tr*al*cc*mix(.3,1.,ss(4.,30.,t)); Tr*=1.-al*.82; } }
  if(uPoe>.003){ float rh=length(w.xz), an=30.+62.*(1.-exp(-uVt*.75)), al=9.+uVt*2.2, yy=max(w.y+4.,0.); float f=1.-length(vec2((rh-an)/(rh>an?9.:26.),yy/al)); if(f>-.4){ vec3 u=vec3(w.x,w.y-uVt*1.5,w.z)*.05-d*uVt*.12; float n=gn(u*2.)*.6+gn(u*4.7+3.)*.3+gn(u*9.+7.)*.15; float de=ss(.0,.5,f+n*1.1-(1.-uPoe)*.8)*.085*uPoe; if(de>.001){ perto=min(perto,t); float lu=clamp(.45+n*1.1+yy/al*.35,0.,1.); vec3 cc=mix(vec3(.20,.12,.10),vec3(.62,.46,.38),floor(lu*4.+.5)/4.)*mix(vec3(1.),vec3(.8,.42,.42),uDark)+vec3(.5,.05,.05)*exp(-uVt*1.2); float al2=1.-exp(-de*dt); acc+=Tr*al2*cc; Tr*=1.-al2; } } }
  if(Tr<.02) break; t+=dt; }
 return vec4(acc,Tr); }
void main(){ vec3 rd; float cena=raio(rd), pa=1e4, pb=1e4; vec4 a=uFade>.003?vortice(rd,cena,pa):vec4(0.,0.,0.,1.), b=uVt>0.?estouro(rd,cena,pb):vec4(0.,0.,0.,1.); vec3 c=pa<pb?a.rgb+a.a*b.rgb:b.rgb+b.a*a.rgb; sai(c,a.a*b.a); }
