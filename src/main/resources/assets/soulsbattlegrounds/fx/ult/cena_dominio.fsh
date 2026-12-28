#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The world and the sky of this attack in one pass over the finished picture, ported from the approved preview (forja/ults-camera).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt; uniform float uAltY;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uCena,uProf; uniform mat4 uIP,uIV; uniform vec4 uAltR,uCorpo[8]; uniform vec2 uLonge; uniform float uDia,uGanho,uNuvem; uniform int uCorpos; vec3 gCena;
uniform vec2 uRumo;
vec3 gira(vec3 v){ return vec3(dot(v.xz,vec2(uRumo.y,-uRumo.x)),v.y,dot(v.xz,uRumo)); }
uniform float uSobe,uErgue,uAcende;
uniform vec3 uPoca;
vec3 azul(vec3 d){ return gCena; } float bloco(vec2 c){ return 0.; } float solQ(vec3 d){ return 0.; }

// luz da bola: cai com a distância, respeita a face do bloco e é tapada pelo que estiver no caminho (mapa de alturas)
float tapa(vec3 p, vec3 b){ vec3 d=b-p; float L=length(d); d/=L; float s=1., t=.55, raio=max(uBr,.6)/L, fim=min(L-uBr*.5,(uAltR.w-p.y)/max(d.y,.015)); for(int i=0;i<26;i++){ if(t>fim||s<.02) break; vec3 q=p+d*t; vec2 m=(q.xz-uAltR.xy)/uAltR.z; if(m.x<0.||m.y<0.||m.x>1.||m.y>1.) break; float h=(texture(uAlt,m).r+uAltY); s=min(s,smoothstep(-1.,1.,(q.y-h)/(t*raio+.05))); t+=.42+t*.085; } return s; }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){
  vec3 amb=mix(vec3(1.),uAmb,uDark*uDia); base=mix(base,vec3(dot(base,vec3(.3,.55,.15))),uDes*uDark);
  if(uSombF>.003){ vec3 v=wp-uSomb.xyz; float a=dot(v,uSombD); float q=length(v-uSombD*a); amb*=mix(vec3(1.),vec3(.2,.17,.22),uSombF*step(0.,a)*(1.-ss(uSomb.w*.6,uSomb.w*(1.05+a*.004),q))); }
  vec3 c=base*face*ao*amb;
  if(uLuz>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola-p; float d=max(length(L)-uBr*.7,.5); float nl=dot(n,normalize(L)); float f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5?tapa(p+n*.12,uBola):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL*f*w; base*=uGanho; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  if(uLuz2>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola2-p; float d=max(length(L)-.4,.5); float nl=dot(n,normalize(L)); float f=uLuz2/(1.+d*d/(uAlc2*uAlc2)*2.6)*ss(uAlc2*4.2,uAlc2*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5?tapa(p+n*.12,uBola2):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL2*f*w; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  return c; }

in vec2 vT; out vec4 o;
vec2 plano(vec3 d, float h){ return uCam.xz+d.xz*((h-uCam.y)/max(d.y,.012)); }
vec2 planoR(vec3 d, float h){ return gira(uCam).xz+d.xz*((h-uCam.y)/max(d.y,.012)); }
float some(vec3 d, float h){ return ss(560.,150.,(h-uCam.y)/max(d.y,.012))*ss(.02,.1,d.y); }
float fb(vec3 p){ return texture(uN3,p).r*.55+texture(uN3,p*2.1+.3).g*.3+texture(uN3,p*4.3+.6).b*.15; }
vec3 brilho(vec3 d){ float g=max(dot(d,normalize(uBola-uCam)),0.), k=max(dot(d,normalize(uBola2-uCam)),0.); return uCorL*uLuz*(.1+.25*uDark)*(pot(g,7.)*.42+pot(g,60.)*.5)+uCorL2*uLuz2*(.1+.25*uDark)*(pot(k,7.)*.42+pot(k,60.)*.5); }
// the golpe's sky, laid over the real one (gCena) as it reacts
vec3 ceu(vec3 d){ vec3 s; vec3 d0=d, cR=gira(uCam), iR=gira(uImp); d=gira(d0);
 float y=max(d.y,0.), hz=length(d.xz), el=atan(d.y,hz), az=atan(d.x,d.z); vec3 dia=azul(d); vec2 c0=planoR(d,104.); dia=mix(dia,vec3(.97,.985,1.),max(bloco(c0),0.)*some(d,78.)); dia=mix(dia,vec3(1.,.99,.86),solQ(d));
 // a sombra sobe do horizonte pro alto, com a beirada rasgada e acesa
 vec3 e0=vec3(d.xz*.55,el*.42-uT*.018); float n=fb(e0), n2=fb(vec3(d.xz*1.7,el*1.3-uT*.05)); float be=el-uSobe*2.3+.25+(n-.5)*.9+(n2-.5)*.35; float k=ss(.03,-.03,be), gl=exp(-abs(be)*13.)*step(.002,uSobe)*ss(1.,.9,uSobe);
 vec3 f=mix(vec3(.07,.27,.56),vec3(.003,.009,.034),ss(.05,.85,el)); float lab=1.-abs(fb(vec3(d.xz*1.05,el*.34-uT*.035))-.5)*5.; f+=vec3(.02,.13,.36)*ss(.1,1.,lab)*ss(1.4,.4,el)*.3*ss(.4,.65,n2)+vec3(.1,.5,1.)*pot(max(lab,0.),9.)*ss(1.3,.5,el)*.1*ss(.45,.6,n);
 // três fileiras de soldados gigantes, da mais longe pra mais perto; cada um com elmo, arma e altura próprios
 for(int i=0;i<3;i++){ float fi=float(i), N=i==0?20.:i==1?30.:44., w=6.28318/N, u=w/3.5, a=az/w+fi*.37; float id=floor(a), h=h1(vec3(mod(id,N),fi,3.)), h2=h1(vec3(mod(id,N),fi,7.)); vec2 p=vec2((fract(a)-.5)*3.5+(h-.5)*.5,(el+.03)/u); float su=clamp(uErgue*1.35-h2*.35,0.,1.); su=su*su*(3.-2.*su); p.y+=7.6*(1.-su)+(h-.5)*1.1; p+=(vec2(n2,n)-.5)*vec2(.55,.7); vec2 q=vec2(abs(p.x),p.y);
  float dd=length(max(abs(p-vec2(0.,6.5))-vec2(.3,.42),0.))-.22; if(h<.33) dd=min(dd,max(abs(p.x)*1.9+(p.y-8.1),6.6-p.y)*.5); else if(h<.66) dd=min(dd,max(length(q-vec2(.95,7.2))-.62,.5-length(q-vec2(1.12,7.42)))); else dd=min(dd,length(max(abs(p-vec2(-.05,7.35))-vec2(.05,.55),0.))-.1*(1.+p.x));
  dd=min(dd,length(q-vec2(1.18,5.2))-.5); dd=min(dd,max(q.x-1.2-(5.6-p.y)*.13,p.y-5.72+q.x*.25)); dd=min(dd,max(q.x-.34,abs(p.y-5.85)-.45)); if(h2>.35) dd=min(dd,max(abs(p.x-1.72+h2*.2)-.055-max(0.,.2-abs(p.y-8.7+h)*.32),p.y-9.4+h)); dd*=u;
  float bo=ss(.004,-.004,dd)*step(.002,uErgue); vec3 co=mix(vec3(.022,.08,.19),vec3(.003,.008,.024),fi*.5); co=mix(co,vec3(.045,.17,.38),ss(.3,.02,el)*(.6-.2*fi)); co+=vec3(.08,.42,.95)*exp(-abs(dd)*(130.+40.*fi))*(.35+.65*ss(.45,.7,n2))*.7; f=mix(f,co,bo); f+=vec3(.02,.12,.32)*exp(-max(dd,0.)*26.)*(1.-bo)*.35*step(.002,uErgue);
  float at=uAcende*5.2-abs(az)-fi*.35-h*.3, ac=ss(0.,.25,at)*(1.+2.2*exp(-max(at,0.)*3.)); vec2 o=q-vec2(.22,6.42+q.x*.25); f+=bo*ac*(vec3(.55,.95,1.25)*ss(.13,.05,length(o*vec2(.62,1.5)))+vec3(.05,.42,1.)*exp(-length(o)*4.6)*.75); }
 s=mix(dia,f,k*uDark); s+=vec3(.16,.62,1.25)*gl*uDark; s=mix(s,s*.72,ss(.45,0.,be)*(1.-k)*uSobe); s+=brilho(d0)*k; return max(s,vec3(0.)); }
vec3 lugar(ivec2 p, float z){ vec4 a=uIP*vec4((vec2(p)+.5)/vec2(textureSize(uProf,0))*2.-1.,z*2.-1.,1.); return (uIV*vec4(a.xyz/a.w,1.)).xyz; }
// the face's direction, from the neighbours on the same surface (the closest in depth on each side), so the edges stay clean
vec3 face(ivec2 p, vec3 w, float z){ ivec2 T=textureSize(uProf,0)-1; float a=texelFetch(uProf,max(p-ivec2(1,0),ivec2(0)),0).r, b=texelFetch(uProf,min(p+ivec2(1,0),T),0).r, c=texelFetch(uProf,max(p-ivec2(0,1),ivec2(0)),0).r, d=texelFetch(uProf,min(p+ivec2(0,1),T),0).r;
 vec3 x=abs(a-z)<abs(b-z)?w-lugar(p-ivec2(1,0),a):lugar(p+ivec2(1,0),b)-w; vec3 y=abs(c-z)<abs(d-z)?w-lugar(p-ivec2(0,1),c):lugar(p+ivec2(0,1),d)-w; vec3 n=normalize(cross(x,y)); if(dot(n,w-uCam)>0.) n=-n; vec3 q=abs(n); if(q.x>.96) n=vec3(sign(n.x),0.,0.); else if(q.y>.96) n=vec3(0.,sign(n.y),0.); else if(q.z>.96) n=vec3(0.,0.,sign(n.z)); return n; }
void main(){ ivec2 px=ivec2(gl_FragCoord.xy); gCena=texelFetch(uCena,px,0).rgb; float z=texelFetch(uProf,px,0).r; vec3 longe=lugar(px,1.); vec3 d=normalize(longe-uCam); vec3 vW=z<1.?lugar(px,z):uCam+d*1e4; float dist=length(vW-uCam);
 bool vazio=z>=1.; float fo=.05+dist*dist*8e-6; if(!vazio&&vW.y>uNuvem-fo&&vW.y<uNuvem+4.6+fo){ vec2 m=(vW.xz-uAltR.xy)/uAltR.z; vazio=m.x<0.||m.y<0.||m.x>1.||m.y>1.||(texture(uAlt,m).r+uAltY)<vW.y-1.5; }
 if(vazio){ vec3 s=ceu(d); s=mix(s,vec3(dot(s,vec3(.3,.55,.15)))*vec3(.95,.94,1.),uCinza); o=vec4(s,1.); return; }
 vec3 vN=face(px,vW,z); float corpo=0.; for(int i=0;i<uCorpos;i++){ vec3 q=vW-uCorpo[i].xyz; if(q.y>-.02&&q.y<uCorpo[i].w+.45&&length(q.xz)<.95&&!(q.y<.06&&vN.y>.9)) corpo=1.; }
 vec3 bl=floor(vW-vN*.5)+.5; vec3 c=ilumina(gCena,vW+vN*.01,vN,1.,1.,corpo>.5?.25:1.);
 float dw=length(vW.xz-uImp.xz); if(uOndaF>.003&&corpo<.5){ float k=dw-uOnda; float a=exp(-abs(k)*(k>0.?1.6:.34))*uOndaF; a*=.55+.9*texture(uN3,vec3(vW.xz*.09,uT*.2)).r; c+=uOndaC*a*1.3+vec3(1.)*a*a*.5; }
 if(uPoca.z>.003&&corpo<.5){ vec2 v=(floor(vW.xz*16.-vN.xz*.5)+.5)/16.-uImp.xz; float r=length(v); if(r<uPoca.x+14.){ float gi=uT*(.1+.55*uPoca.y)+9./(1.+r*.22), cg=cos(gi), sg=sin(gi); vec2 g=mat2(cg,-sg,sg,cg)*v; float n1=texture(uN3,vec3(g*.045,uT*.012)).r-.5, n2=texture(uN3,vec3(g*.14+n1*.4,uT*.03+.5)).g-.5; float be=r-uPoca.x+(n1*7.+n2*3.)*(.12+1.1*uPoca.y); float k=ss(0.,-1.1,be), alt=mix(1.,ss(5.5,.8,vW.y-uImp.y+n1*6.),1.-abs(vN.y)), z=uPoca.z*alt; float ve=pot(clamp(1.-abs(n1*2.+n2*.6)*4.4,0.,1.),6.), gl=exp(-pot((be+.35)/(.3+1.1*uPoca.y),2.)); vec3 q=vec3(.004,.008,.02)+vec3(.03,.32,1.)*ve*(.2+.8*uPoca.y)+vec3(.004,.02,.07)*ss(-.1,.25,n1); c=mix(c,q,k*z*.94); c+=vec3(.12,.55,1.15)*gl*z*(.5+.35*uPoca.y)*mix(.3,1.,uDark)+vec3(.01,.1,.32)*exp(-max(be,0.)*.5)*(1.-k)*z; } }

 float f=ss(uLonge.x,uLonge.y,length(vW.xz-uCam.xz)); vec3 fg=uFogE; vec3 v=normalize(vW-uCam); fg+=uCorL*.16*uLuz*pot(max(dot(v,normalize(uBola-uCam)),0.),6.); c=mix(c,fg,f*uDark); c=mix(c,ceu(normalize(vec3(d.x,max(d.y,.015),d.z))),ss(.5,1.,f)*(1.-corpo));
 c=mix(c,vec3(dot(c,vec3(.3,.55,.15)))*vec3(.95,.94,1.),uCinza*(corpo>.5?.25:1.));
 o=vec4(max(c,vec3(0.)),1.); }
