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
uniform float uBebe,uSuga,uTrinca,uQueda,uBrV;
uniform vec2 uFis,uFisA[10];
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
 float y=max(d.y,0.); vec3 dia=azul(d); vec2 c0=planoR(d,104.); dia=mix(dia,vec3(.97,.985,1.),max(bloco(c0),0.)*some(d,78.)); dia=mix(dia,vec3(1.,.99,.86),solQ(d));
 // a luz escorre pro buraco: filetes que correm retos pra dentro, cada vez mais finos
 vec2 v=c0-iR.xz; float L=length(v)+1.; vec2 u=v/L; float lr=log(L); vec3 e=vec3(u*1.15,lr*.42+uBebe); float n=fb(e), n2=fb(vec3(u*3.4,lr*.8+uBebe*1.7)); float fio=pot(clamp(1.-abs(n2-.5)*3.6,0.,1.),3.);
 vec3 f=mix(vec3(.15,.075,.21),vec3(.018,.008,.035),ss(0.,.42,y)); f+=vec3(.3,.15,.42)*exp(-y*9.); vec3 nuv=mix(vec3(.02,.008,.035),vec3(.27,.13,.4),ss(.42,.74,n)); f=mix(f,nuv,some(d,104.)*.9); f+=vec3(.55,.3,.85)*fio*ss(.45,.7,n)*some(d,104.)*.55; f*=mix(1.,ss(6.,85.,L),some(d,104.)*uSuga);
 // vidro: células tortas em volta do soco; a trinca corre de dentro pra fora e depois cada caco cai na hora dele
 float cai=0.; if(uTrinca>.002){ vec3 C=normalize(vec3(.12,.52,1.)), X=normalize(cross(C,vec3(0.,1.,0.))), Y=cross(X,C); vec2 pl=vec2(dot(d,X),dot(d,Y)); float rr=length(pl)/(1.15+dot(d,C)); vec2 p=vec2(atan(pl.y,pl.x)*1.7507+(texture(uN3,vec3(pl*.9,.2)).r-.5)*.5,log(rr+.03)*2.1); vec2 ip=floor(p), fp=fract(p); float m1=9., m2=9.; vec2 id=ip; for(int j=-1;j<2;j++) for(int i=-1;i<2;i++){ vec2 g=vec2(i,j), k=ip+g; k.x=mod(k.x,11.); vec2 o2=vec2(h1(vec3(k,1.)),h1(vec3(k,2.))); float q=length(g+o2*.86-fp); if(q<m1){ m2=m1; m1=q; id=k; } else if(q<m2) m2=q; }
  float bo=m2-m1, h=h1(vec3(id,5.)), D=clamp(rr*.8,0.,1.); float vivo=ss(uTrinca*1.6,uTrinca*1.6-.14,rr+(h-.5)*.12); float li=ss(.034,.006,bo)*vivo; float ti=clamp((uQueda*1.75-D*.75-h*.45)/.5,0.,1.); cai=step(.001,ti)*step(bo,ti*1.1);
  f=mix(f,f*(.75+.7*h)+vec3(.05,.045,.08)*h,vivo*.8); f+=vec3(.86,.95,1.)*(li*1.25+exp(-bo*17.)*.32*vivo)*uBrV; f+=vec3(.9,.97,1.)*step(.001,ti)*(1.-cai)*exp(-abs(bo-ti*1.05)*26.)*1.1; }
 s=mix(dia,f,uDark*(1.-cai)); s+=brilho(d0)*(1.-cai); return max(s,vec3(0.)); }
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
 if(uFis.y>.003&&corpo<.5){ vec2 v=(floor(vW.xz*8.-vN.xz*.5)+.5)/8.-uImp.xz; float r=length(v), an=atan(v.y,v.x), q=99.; for(int i=0;i<10;i++){ float a=an-uFisA[i].x-.08*sin(r*.35+uFisA[i].y)-.04*sin(r*1.3+uFisA[i].y*2.); a=abs(mod(a+3.14159,6.28318)-3.14159); q=min(q,a*r); } float w=1.2*(1.-r/153.)+.4, vv=ss(uFis.x,uFis.x-5.,r)*ss(4.,7.,r)*uFis.y; float n=texture(uN3,vec3(v*.13,.4)).g-.5; float m=ss(w+2.4,w+.2,q+n*2.6)*vv, k=ss(w+.25,w-.15,q)*vv; float pul=exp(-abs(q-w)*3.)*ss(uFis.x-34.,uFis.x,r)*vv; c=mix(c,c*vec3(.16,.1,.2),m*.85); c=mix(c,vec3(.012,.004,.02),k); c+=vec3(.42,.12,.75)*pul*.9; }

 float f=ss(uLonge.x,uLonge.y,length(vW.xz-uCam.xz)); vec3 fg=uFogE; vec3 v=normalize(vW-uCam); fg+=uCorL*.16*uLuz*pot(max(dot(v,normalize(uBola-uCam)),0.),6.); c=mix(c,fg,f*uDark); c=mix(c,ceu(normalize(vec3(d.x,max(d.y,.015),d.z))),ss(.5,1.,f)*(1.-corpo));
 c=mix(c,vec3(dot(c,vec3(.3,.55,.15)))*vec3(.95,.94,1.),uCinza*(corpo>.5?.25:1.));
 o=vec4(max(c,vec3(0.)),1.); }
