#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The inside of Gojo's domain, one sum per pixel: the tunnel, then the void of episode 7 with its water; and the same void seen through the Shift + V's shapes (forja/gojo-remake).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform vec4 uTu,uVa; uniform vec3 uH; uniform vec2 uTin,uPe[4]; uniform vec3 uEixoT; uniform vec2 uRub;
// what is past the front of the red (uRub.x, blocks down the tunnel; uRub.y how far it has come) is the Santuario's already
vec3 rub(vec3 c, float z){ float l=dot(c,vec3(.45,.35,.2)); return mix(c,vec3(l*2.1,l*l*.75+l*.1,l*l*.7+l*.12),ss(uRub.x-14.,uRub.x+14.,z)); }
float F(vec3 p){ return texture(uN3,p).r*.55+texture(uN3,p*2.1+.3).g*.3+texture(uN3,p*4.3+.6).b*.15; }
mat2 rot(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); }
// ---- céu do vazio ----
vec3 pontos(vec3 d, float N, float lim, float dur){ vec3 p=d*N, i=floor(p); float h=h1(i+3.); if(h<lim) return vec3(0.); vec3 c=vec3(h1(i+11.1),h1(i+22.3),h1(i+35.7))*.6+.2; float r=length(p-i-c), g=h1(i+51.); float b=exp(-r*r*dur*(1.+3.*g)); return mix(vec3(.5,.72,1.),mix(vec3(1.),vec3(.86,.72,1.),step(.8,g)),.5+.5*g)*b*(.55+.45*sin(uT*(1.+3.*g)+h*900.)); }
// o céu do anime: tudo em volta do disco preto, visto de frente. r = distância em raios do disco, a = ângulo
vec3 cosmos(vec3 d){ vec3 X=normalize(cross(uH,vec3(0.,1.,0.))), Y=cross(X,uH); vec3 l=vec3(dot(d,X),dot(d,Y),dot(d,uH)); const float RB=.152; float gr=max(uVa.y,.05), ang=acos(clamp(l.z,-1.,1.)), r=ang/(RB*gr), a=atan(l.y,l.x); vec2 e=vec2(cos(a),sin(a)); float lon=atan(l.x,l.z)/(RB*gr), lat=asin(clamp(l.y,-1.,1.))/(RB*gr), lx=abs(lon);
 if(r<.97&&uTin.x<.02) return vec3(0.); vec3 c=vec3(.006,.009,.017); if(r>2.) c+=pontos(d,70.,.955,34.)*.8;
 // a faixa de nuvem que atravessa o buraco de lado a lado: leitosa perto do anel, quebrada em flocos azuis longe
 float cu=lat-.16*sin(lon*.32+.4)-4.4*ss(4.5,19.,lx); float w=.62+1.75*exp(-max(lx-1.7,0.)*.85)+.95*ss(6.,16.,lx); float pe=exp(-cu*cu/(w*w)), fo=ss(1.75,2.2,r); if(fo>0.&&pe>.0001){ vec3 q=d*vec3(.95,1.5,.95); vec4 n1=texture(uN3,q*.62+vec3(uT*.0016,.2,0.)), n2=vec4(.5), n3=n2; if(pe>.03){ n2=texture(uN3,q*1.9+(n1.gbr-.5)*.35); n3=texture(uN3,q*5.2+.4); } float nu=n1.r*.5+n2.r*.36+n3.g*.2; float k=nu+.34*pe-.3; float le=exp(-max(lx-2.2,0.)*.42)*(lon>0.?1.:.8);
 float de=ss(.28,.62,k)*pe; vec3 fl=mix(vec3(.035,.06,.12),vec3(.2,.3,.46),ss(.3,.5,k)); fl=mix(fl,vec3(.38,.72,.86),ss(.5,.62,k+.1*(n2.b-.5))); fl=mix(fl,vec3(.95,1.,1.),ss(.6,.74,k)); fl=mix(fl,mix(vec3(.42,.45,.66),vec3(1.05),ss(.3,.56,k)),le); c+=fl*de*fo*(.6+.6*le); c+=vec3(.05,.085,.15)*exp(-cu*cu/(w*w*7.))*(.45+n1.g)*fo; }
 if(r<7.){ float lr=log(max(r,.2)), s1=a+.9*lr+uT*.07; vec4 m1=vec4(.5), m2=m1; if(r<2.13){ m1=texture(uN3,vec3(cos(s1)*.2,lr*.34+.1,sin(s1)*.2)); m2=texture(uN3,vec3(cos(s1+.4)*.5,lr*.85+uT*.004,sin(s1+.4)*.5)); } float n=m1.r*.62+m2.g*.42; float f1=.5, f2=.5; if(r>1.7&&r<4.){ f1=texture(uN3,vec3(e*.42,r*2.1+.2)).r; f2=texture(uN3,vec3(e*.95,r*5.5+.6)).g; }
  // névoa branca encostada no disco e as sombras cinza entre ela e o anel
  float dn=1.-ss(1.96,2.12,r); float kk=n+.42*exp(-max(r-1.,0.)*4.6)+.2*exp(-(2.05-r)*(2.05-r)*26.)+.13*(abs(e.x)-.5); vec3 mi=mix(vec3(.012,.014,.026),vec3(.13,.145,.21),ss(.34,.5,kk)); mi=mix(mi,vec3(.42,.46,.6),ss(.47,.62,kk)); mi=mix(mi,vec3(.93,.95,1.),ss(.6,.8,kk)); c=mix(c,mi,dn*.96);
  // o anel: linha branca, por dentro leitosa, por fora furta-cor (dourado, verde, azul)
  float R=2.08+.035*sin(a*2.+.8)+.03*(f1-.5), x=r-R; float fo2=.5+.5*sin(a*1.+.9)*sin(a*1.+.9)+.35*(f1-.5); float li=exp(-x*x*(x<0.?260.:900.)); vec3 iri=mix(vec3(1.15,.74,.32),vec3(.5,.9,.68),ss(.1,.24,x)); iri=mix(iri,vec3(.22,.55,.92),ss(.22,.44,x)); iri=mix(iri,vec3(.1,.22,.5),ss(.4,.95,x)); float ouro=ss(-.2,.9,e.y*.8+e.x*.45); iri=mix(iri,iri*vec3(.75,.95,1.12),1.-ouro);
  float ar=ss(.36,.66,f1*.62+f2*.45); c+=iri*exp(-max(x,0.)*3.1)*ss(-.03,.03,x)*(.2+.95*ar)*(.45+.6*fo2)*.8; c+=vec3(1.05,1.03,1.)*li*(.6+.75*fo2); c+=vec3(.16,.22,.34)*exp(-max(r-1.9,0.)*1.15)*ss(1.8,2.1,r)*.45;
  // o disco: preto puro, borda limpa
  float bd=fwidth(r)*1.2+.004; c+=vec3(.8,.86,1.)*exp(-max(r-1.,0.)*16.)*.35; c=mix(vec3(.0),c,ss(1.-bd,1.+bd,r)); }
 // tinta branca tomando o céu, com buracos pretos, como quando o vazio engole o Jogo
 if(uTin.x>.02){ vec4 b1=texture(uN3,d*.44+uTin.y), b2=texture(uN3,d*1.55+uTin.y*2.+(b1.gbr-.5)*.25), b3=texture(uN3,d*4.6+.7); float g=b1.b*.56+b2.b*.36+b3.r*.2+.1*ss(2.,7.,r)-.32*ss(3.2,1.1,r); float t=mix(1.05,.6,uTin.x); float bw=fwidth(g)+.004; float m=ss(t-bw,t+bw,g); c=mix(c,vec3(.0),ss(t-.03,t-.012,g)*.75*(1.-m)); c=mix(c,vec3(.86,.88,.92)*(.86+.3*b2.r),m); }
 return c; }
// chão: água parada. Só entorta o raio e olha o mesmo céu, então o espelho sai de graça
vec3 vazio(vec3 d){ float som=1.; vec3 mais=vec3(0.); if(d.y<0.){ float t=uCam.y/max(-d.y,.0008); vec2 P=uCam.xz+d.xz*t; vec2 n=vec2(0.); float lj=ss(120.,4.,t);
  for(int k=0;k<4;k++){ vec2 q=P-uPe[k]; if(dot(q,q)>40.) continue; float L=length(q)+.001; float id=mod(uT+float(k)*.85,2.), ra=5.2*(1.-pot(1.-id*.5,2.)), am=(1.-id*.5)*(1.-id*.5); float x=(L-ra)*4.; float o=exp(-x*x*.35)*am; n+=q/L*sin(x*2.2)*o*.13; mais+=vec3(.75,.85,1.)*exp(-x*x*2.2)*am*.34; }
  vec2 w=P*.09; n+=(vec2(texture(uN3,vec3(w,uT*.02)).r,texture(uN3,vec3(w+.37,uT*.02)).r)-.5)*.055*lj; n+=(vec2(texture(uN3,vec3(w*5.,uT*.05)).g,texture(uN3,vec3(w*5.+.6,uT*.05)).g)-.5)*.022*lj;
  float fr=pot(1.-min(abs(d.y),1.),4.); som=.2+.62*fr; mais+=vec3(.006,.01,.022)*(1.-fr); d=normalize(vec3(d.x+n.x,-d.y+abs(n.x)*.2,d.z+n.y)); }
 return cosmos(d)*som+mais; }
// ---- túnel ---- uTu = (corrida, velocidade 0..1, abertura do branco, luz)
vec3 fios(float ph, float ct, float s, float R, float Na, float sd, float ve){ float di=R/s, z=R*ct/s+uTu.x*ve; float a=ph*Na/6.2832+sd*3.7, ca=floor(a); vec3 c=vec3(0.); float u=uTu.y; float idc=mod(ca,Na); float h=h1(vec3(idc,sd,7.)), Lc=mix(34.,95.,h); float q=z/Lc+h*41., cz=floor(q), f=q-cz; vec3 id=vec3(idc,cz,sd); float o=h1(id+1.7); if(o<mix(.35,.12,u)) return c; float len=mix(.12,.94,u)*(.45+.55*h1(id+9.)); if(f>len) return c; float x=f/len; float j=.5+(h1(id+4.)-.5)*.7; float w=(.018+.085*pot(h1(id+13.),2.))*(1.+R*.05), px=di*.0016; float dx=abs(a-ca-j)*6.2832*R/Na; float ww=max(w,px); float pr=ss(0.,.05,x)*(1.-x*x); float li=exp(-dx*dx/(ww*ww))*w/ww, ha=exp(-dx/(ww*4.5))*.2; float e=h1(id+21.);
 vec3 co=e<.3?vec3(1.,.07,.28):e<.5?vec3(.52,.16,1.):e<.68?vec3(.2,.3,1.):e<.86?vec3(1.,.6,.95):vec3(1.,.16,.8); c=(mix(co,vec3(1.25),ss(.35,.95,li)*.85)*li*1.5+co*ha)*pr*exp(-di*.0055)*ss(2.6,6.,di+3.*float(R>4.)); if(uRub.y>0.) c=rub(c,z-uTu.x*ve); return c; }
vec3 tunel(vec3 d, vec3 A){ vec3 X=normalize(cross(A,vec3(0.,1.,0.))), Y=cross(X,A); float ct=dot(d,A); vec2 q=vec2(dot(d,X),dot(d,Y)); float s=max(length(q),.0015), th=atan(s,ct), u=uTu.y; float z0=ct/s; float ph=atan(q.y,q.x);
 // o tubo serpenteia de leve e torce: a curva cresce com a distância, então perto da pessoa nada escorrega
 ph+=.0022*clamp(z0*14.,-200.,200.)*1.3;
 vec3 c=vec3(.012,.002,.03); float R=30., z=R*z0, di=R/s; float al=mix(.0085,.0032,u); vec3 p=vec3(cos(ph)*.34,sin(ph)*.34,(z+uTu.x*.8)*al); float pt=exp(-di*.0125); vec4 a1=texture(uN3,p), a2=texture(uN3,p*vec3(2.2,2.2,1.6)+.31), a3=texture(uN3,p*vec3(5.5,5.5,2.4)+.2); float n2=mix(.5,a2.g,pt), k=mix(.47,a1.r*.62+a2.r*.33+a3.g*.16,.25+.75*pt); float lo=exp(-di*.0048);
 vec3 w=mix(vec3(.02,.004,.06),vec3(.11,.018,.26),ss(.36,.47,k)); w=mix(w,vec3(.33,.05,.6),ss(.5,.6,k)); w=mix(w,vec3(.85,.16,.72),ss(.6,.7,k)); w=mix(w,vec3(1.,.62,.95),ss(.71,.8,k)); w=mix(w,w*vec3(.5,.6,1.7),ss(.5,.62,n2)*.7); c+=w*lo*uTu.w; if(uRub.y>0.){ c=rub(c,z); c+=vec3(1.,.1,.16)*exp(-abs(z-uRub.x)*.045)*(.35+.5*uRub.y); }
 // véu mais perto, com furos: é ele que dá a profundidade
 R=13.; z=R*z0; di=R/s; p=vec3(cos(ph+1.)*.27,sin(ph+1.)*.27,(z+uTu.x)*al*1.25+.4); float v=texture(uN3,p).b*.62+texture(uN3,p*2.3+.3).r*.38; float m=ss(.56,.6,v)*exp(-di*.011)*ss(3.,20.,di); vec3 ve=mix(vec3(.05,.006,.13),vec3(.46,.06,.62),ss(.63,.67,v)); ve=mix(ve,vec3(1.,.42,.8),ss(.565,.555,v)*0.+ss(.72,.75,v)); if(uRub.y>0.) ve=rub(ve,z); c=mix(c,ve,m*.82);
 c+=fios(ph,ct,s,3.4,26.,1.,1.)*1.1+fios(ph,ct,s,7.5,44.,2.,1.)+fios(ph,ct,s,15.,70.,3.,.96)+fios(ph,ct,s,27.,104.,4.,.9)*.9;
 // o ponto escuro no fim: a luz do túnel se junta em volta dele
 float hb=uVa.z; float ro=th/hb; if(ro<4.) ro+=(F(vec3(cos(ph)*.3,sin(ph)*.3,uT*.09))-.5)*.35; c+=vec3(.55,.12,.75)*exp(-th*mix(7.,3.6,u))*.55*uTu.w; c+=mix(mix(vec3(.75,.35,1.),vec3(.8,.9,1.),ss(.07,.16,hb)),vec3(1.1),ss(.35,0.,abs(ro-1.12)))*exp(-pot((ro-1.12)*4.2,2.))*.95; c*=ss(.93,1.06,ro); return c; }
uniform vec2 uTela,uCen,uAng; uniform vec4 uM,uL; uniform mat4 uIP,uIV; in vec2 vT; out vec4 o;
// uM.x: 0 the domain itself; 1 the black blot, 2 the whole screen, 3 the X (Shift+V). uM.yz blot size, arm half width. uL.xy the light running out of the ring
void main(){ vec2 q=vT*uTela-uCen;
 if(uM.x>.5&&uM.x<1.5){ float an=atan(q.y,q.x), s=1.-abs(fract(an/6.2831853*15.+.3*sin(an*3.))*2.-1.); if(length(q)>uM.y*(.62+.55*pot(s,2.5)*(.7+.3*sin(an*5.+1.)))) discard; o=vec4(0.,0.,0.,1.); return; }
 if(uM.x>2.5){ float a=abs(dot(q,vec2(-sin(uAng.x),cos(uAng.x)))), b=abs(dot(q,vec2(-sin(uAng.y),cos(uAng.y)))); if(min(a,b)>uM.z) discard; }
 vec4 a4=uIP*vec4(vT*2.-1.,1.,1.); vec3 d=normalize(mat3(uIV)*(a4.xyz/a4.w)), s;
 if(uM.x>1.5){ if(uL.x<=.001){ o=vec4(0.,0.,0.,1.); return; }
  float th=acos(clamp(dot(d,uH),-1.,1.)), f=1., b=0.; if(uL.x<3.4){ vec3 z=d*1.1; float n=texture(uN3,z*.6).r*.7+texture(uN3,z*2.2+.3).g*.3; float e=uL.x-th-(n-.5)*.9*min(1.,uL.x*2.); f=ss(0.,.05,e); b=ss(-.01,.03,e)*exp(-max(e,0.)*20.)*uL.y*ss(.150,.156,th/uVa.y); }
  s=f>.001?vazio(d)*f:vec3(0.); s+=vec3(.9,.95,1.05)*b; }
 else if(uVa.w>9.) s=vazio(d);
 else { vec3 A=uEixoT; float th=acos(clamp(dot(d,A),-1.,1.)); vec3 X=normalize(cross(A,vec3(0.,1.,0.))), Y=cross(X,A); vec2 g2=vec2(dot(d,X),dot(d,Y)); g2/=max(length(g2),.001); s=uTu.z<-.5?vec3(0.):tunel(d,A);
  // the white that covered everything tears from the tunnel's end, its edge stained with ink
  if(uTu.z<4.){ float n=F(vec3(g2*.42,th*.3+uT*.03)), n2=F(vec3(g2*1.1,th*.8)); float g=th+(n-.5)*2.+(n2-.5)*.7, e=g-uTu.z; vec3 br=vec3(.95,.96,1.)-vec3(.16,.13,.05)*ss(.62,.4,n2)*ss(.5,-.3,e-.4); float bo=ss(0.,.012,e); s=mix(s+vec3(1.,.5,.95)*exp(e*9.)*step(e,0.)*.8,mix(vec3(.05,.0,.1),br,ss(.05,.075,e+.05*(n-.5))),bo); } }
 o=vec4(s,1.); }
