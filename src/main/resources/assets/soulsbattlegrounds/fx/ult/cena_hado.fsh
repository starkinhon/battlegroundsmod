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
uniform vec4 uNuv; uniform float uAbre;
uniform vec2 uEscama;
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
 float y=max(d.y,0.); vec3 dia=azul(d); vec2 c0=planoR(d,96.); dia=mix(dia,vec3(.97,.985,1.),max(bloco(c0),0.)*some(d,78.)); dia=mix(dia,vec3(1.,.99,.86),solQ(d));
 float n0=fb(vec3(d.xz*.6,.4)); vec3 f=mix(vec3(.98,.5,.46),vec3(.6,.2,.44),ss(0.,.2,y)); f=mix(f,vec3(.2,.075,.3),ss(.14,.48,y)); f=mix(f,vec3(.055,.03,.14),ss(.42,.9,y)); f+=(n0-.5)*.05;
 { vec3 e=floor(d*92.); float q=h1(e); f+=vec3(1.,.82,.5)*step(.9965,q)*ss(.3,.6,y)*(.5+.5*sin(uT*3.+q*900.)); }
 // cinco andares de nuvem de pintura: pontas redondas, beirada de ouro e sombra chapada por dentro; cada andar anda num passo
 float az=atan(d.x,d.z), el=asin(clamp(d.y,0.,1.)); float bo=dot(normalize(vec3(iR.x,iR.y,iR.z)-vec3(cR.x,0.,cR.z)),vec3(1.)); vec2 im=normalize(iR.xz-cR.xz); float fr=dot(normalize(d.xz+1e-4),im); float aI=acos(clamp(fr,-1.,1.))*cos(el);
 for(int k=0;k<5;k++){ float K=float(k), h=.05-.0052*K, y0=1.02-.2*K+.012*K*K, dir=mod(K,2.)<.5?1.:-1.; float ne=uNuv.x*1.7-.14*K; float u=az+dir*(uT*.012+uNuv.y*.05)+K*2.3+dir*(1.-ss(0.,1.,ne))*1.6; float dm=9., in2=9.;
  for(int j=0;j<3;j++){ float J=float(j), W=1.0472; float c=u+J*.29+h1(vec3(K,J,3.))*.2, id=floor(c/W), r1=h1(vec3(mod(id,6.),K,J+2.)), r2=h1(vec3(mod(id,6.),K+7.,J)); if(r1<.42) continue; float ce=max(cos(y0),.45); vec2 p=vec2((c-(id+.5)*W)*ce,el-y0-(J-1.)*h*1.3); float me=(.08+.33*(r1-.42)*1.7)*ce; p.x=abs(p.x)-me; float q=length(vec2(max(p.x,0.),p.y))-h; dm=min(dm,q); }
  // o vento dos dragões e a coluna empurram as nuvens pra fora do meio
  dm+=ss(.5*uNuv.z,.0,length(vec2(aI,(el-.55)*.6*step(.55,el))))*uNuv.z*1.4; dm+=(texture(uN3,vec3(u*.9,el*2.2,K*.2+uT*.01)).r-.5)*.022; float viv=ss(0.,.25,ne)*uNuv.w; float dn=ss(.004,-.004,dm); vec3 co=mix(vec3(.99,.66,.6),vec3(.42,.17,.46),y0); co=mix(co,co*.72+vec3(.02,.0,.05),step(-.45*h,dm+(el-y0)*.7)); co+=vec3(1.,.7,.35)*exp(-abs(dm+.004)*70.)*.25; float ou=ss(.0075,.0035,abs(dm+.0055))+ss(.004,.0018,abs(dm+.02))*.65; co=mix(co,vec3(1.,.83,.42)*1.12,clamp(ou,0.,1.)*dn); f=mix(f,co,max(dn,ou*.0)*viv); }
 f+=vec3(1.,.72,1.)*uNuv.z*exp(-aI*aI*14.)*.16;
 // o dia volta de dentro pra fora, pelo buraco que a coluna abriu
 float ab=ss(uAbre,uAbre-.35,length(vec2(aI,max(0.,1.1-el)))+(n0-.5)*.7); s=mix(dia,f,uDark*(1.-ab)); s+=brilho(d0)*(1.-ab)*.6; return max(s,vec3(0.)); }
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
 if(uEscama.y>.003&&corpo<.5&&vN.y>.5){ vec2 v=(floor(vW.xz*8.-vN.xz*.5)+.5)/8.-uImp.xz; float r=length(v), n=texture(uN3,vec3(v*.03,.6)).r-.5, vv=ss(uEscama.x,uEscama.x-6.,r+n*7.)*ss(52.,34.,r)*uEscama.y; if(vv>.002){ vec2 q=v+(texture(uN3,vec3(v*.045,.2)).rg-.5)*2.6; q/=3.4; float d=9., f0=floor(q.y*2.); for(int k=2;k>=0;k--){ float f=f0-float(k); vec2 e=vec2(q.x-.5*mod(f,2.),q.y-f*.5); e.x-=floor(e.x+.5); float L=length(e); if(L<1.&&e.y>=0.){ d=abs(L-.96)*3.4; break; } } float l=ss(.17,.05,d), fr=exp(-abs(uEscama.x-r-n*7.)*.22), pul=.7+.3*sin(uT*5.-r*.4); c=mix(c,vec3(1.,.74,.3)*(1.+fr*.8),l*vv*(.55+.45*fr)*pul); c+=vec3(1.,.55,.22)*exp(-d*2.2)*vv*(.12+.4*fr); } }
 if(uBrasa>.003&&corpo<.5&&bl.y<uImp.y+1.&&vW.y>uImp.y-uR){ float q=h1(bl+7.); float m=ss(uR*1.02,uR*.2,dw)*ss(uImp.y+1.2,uImp.y-.6,vW.y); float v=texture(uN3,floor(vW*4.)/4.*.085).g; float veio=pot(1.-abs(v-.5)*2.,10.); float a=ss(q*.75+.02,q*.75+.24,uBrasa*(.45+.75*m))*m; c=mix(c,mix(uQ1,uQ2,uBrasa*.8),a*(.42+.4*q)); c+=mix(uQ1,uQ2,.75)*veio*m*uBrasa*1.1; }

 float f=ss(uLonge.x,uLonge.y,length(vW.xz-uCam.xz)); vec3 fg=uFogE; vec3 v=normalize(vW-uCam); fg+=uCorL*.16*uLuz*pot(max(dot(v,normalize(uBola-uCam)),0.),6.); c=mix(c,fg,f*uDark); c=mix(c,ceu(normalize(vec3(d.x,max(d.y,.015),d.z))),ss(.5,1.,f)*(1.-corpo));
 c=mix(c,vec3(dot(c,vec3(.3,.55,.15)))*vec3(.95,.94,1.),uCinza*(corpo>.5?.25:1.));
 o=vec4(max(c,vec3(0.)),1.); }
