#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The moon night of the Gear 5 (forja/luffy-g5-kit, golpes/lua.js): the world and the sky in one pass over the finished picture.
// uLu = how far the moon is out, how far the night has closed, its size, its glow; uLd = where it is; uClr = its blaze;
// uVulto = a ball in the world where whatever stands is only a shape against the moon, uVultoT = how much;
// uCri = the banks of cloud round the horizon; uPeso = how much of all this shows.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt; uniform float uAltY;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uCena,uProf; uniform mat4 uIP,uIV; uniform vec4 uAltR,uCorpo[8]; uniform vec2 uLonge; uniform float uDia,uGanho,uNuvem; uniform int uCorpos; vec3 gCena;

// luz da bola: cai com a distância, respeita a face do bloco e é tapada pelo que estiver no caminho (mapa de alturas)
// (what is turned away from the moon or in a shadow still takes some of the blue)
float tapa(vec3 p, vec3 b){ vec3 d=b-p; float L=length(d); d/=L; float s=1., t=.55, raio=max(uBr,.6)/L, fim=min(L-uBr*.5,(uAltR.w-p.y)/max(d.y,.015)); for(int i=0;i<26;i++){ if(t>fim||s<.02) break; vec3 q=p+d*t; vec2 m=(q.xz-uAltR.xy)/uAltR.z; if(m.x<0.||m.y<0.||m.x>1.||m.y>1.) break; float h=(texture(uAlt,m).r+uAltY); s=min(s,smoothstep(-1.,1.,(q.y-h)/(t*raio+.05))); t+=.42+t*.085; } return s; }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){
  vec3 amb=mix(vec3(1.),uAmb,uDark*uDia); base=mix(base,vec3(dot(base,vec3(.3,.55,.15))),uDes*uDark);
  if(uSombF>.003){ vec3 v=wp-uSomb.xyz; float a=dot(v,uSombD); float q=length(v-uSombD*a); amb*=mix(vec3(1.),vec3(.2,.17,.22),uSombF*step(0.,a)*(1.-ss(uSomb.w*.6,uSomb.w*(1.05+a*.004),q))); }
  vec3 c=base*face*ao*amb;
  if(uLuz>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola-p; float d=max(length(L)-uBr*.7,.5); float nl=dot(n,normalize(L)); float f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5?tapa(p+n*.12,uBola):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); if(sombra>.5){ c=mix(c,dot(c,vec3(.3,.55,.15))*vec3(.60,1.10,1.12),.62*uDark*(1.-ss(.1,.5,w))); w=max(w,.30); } vec3 e=uCorL*f*w; base*=uGanho; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  if(uLuz2>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola2-p; float d=max(length(L)-.4,.5); float nl=dot(n,normalize(L)); float f=uLuz2/(1.+d*d/(uAlc2*uAlc2)*2.6)*ss(uAlc2*4.2,uAlc2*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5?tapa(p+n*.12,uBola2):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL2*f*w; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  return c; }

in vec2 vT; out vec4 o;
uniform vec4 uLu; uniform vec3 uLd; uniform float uClr,uCri,uPeso,uVultoT,uAgua; uniform vec4 uVulto;
float nuv(vec3 d, float s){ vec3 q=d*vec3(1.5,2.6,1.5)+vec3(uT*.006,s,0.); return texture(uN3,q*.42).r*.58+texture(uN3,q*1.1+.3).g*.29+texture(uN3,q*2.9+.6).b*.13; }
// one bank of cloud, all the way round: k = seed, height, detail, speed (heights and widths in moons, from the moon)
vec4 banco(vec2 h, vec2 p, vec4 k, vec3 c1, vec3 c2, vec3 c3){ float e=k.z, sob=clamp(uCri*1.45-.45*(.5+.5*sin(p.x*1.3+k.x*23.)),0.,1.); vec2 C=h/uLu.z*e+uT*k.w*vec2(.8,.6); float y=p.y*e;
 float a=texture(uN3,vec3(C*.16,k.x)).r-.5, b=texture(uN3,vec3(C.x*.34,y*.34+k.x+uT*.004,C.y*.34)).g-.5, c=texture(uN3,vec3(C.x*.95,y*.95+k.x+.4,C.y*.95)).b-.5;
 float top=k.y-(1.-sob)*1.5+(a*1.15)/e-.95*ss(2.2,9.,p.x), d=(top-p.y)*e+b*.85+c*.24, w=fwidth(p.y)*e*1.5+.004, m=ss(0.,w,d); if(m<=0.) return vec4(0.);
 float lu=exp(-(p.x*p.x*.42+p.y*p.y*.6)); vec3 col=mix(c2,c1,ss(.40,.42,d+c*.5)); col=mix(col,c3,ss(.105,.09,d)*(.18+.82*lu)); col*=mix(.42,1.,lu)*mix(.5,1.,uLu.w); return vec4(col,m*ss(0.,.12,sob)*ss(-3.4,-1.7,p.y)); }
// (from under water there is no sky to see, only the water itself, which gets as dark as the night)
vec3 ceu(vec3 d){ if(uAgua>.5) return gCena*mix(vec3(1.),vec3(.16,.24,.42),uLu.y*uPeso); float an=acos(clamp(dot(d,uLd),-1.,1.)), hal=exp(-max(an-uLu.z,0.)/.045), lar=exp(-max(an-uLu.z,0.)/.42);
 vec3 no=mix(vec3(.006,.016,.070),vec3(.012,.060,.23),ss(-.1,.9,d.y));
 no=mix(no,vec3(.0,.24,.66),lar*.85*uLu.w); no=mix(no,vec3(.02,.60,.98),hal*.9*uLu.w);
 { vec3 g=d*70.; vec3 c=floor(g); float h=h1(c+3.); vec3 e=vec3(h1(c+11.),h1(c+23.),h1(c+37.))*.6+.2; float r=length(fract(g)-e); no+=vec3(.75,.9,1.)*step(.86,h)*ss(.10+.10*h1(c+51.),.02,r)*(.55+.45*sin(uT*(1.+3.*h1(c+61.))+h*90.))*(1.-hal); }
 float disco=ss(uLu.z+.0035,uLu.z-.0035,an);
 float abre=uLu.x*.34*exp(-pot(an/(uLu.z*(1.12+1.5*uClr)),10.)), n=nuv(d,.2), m=ss(.47,.50,n-abre), t2=ss(.53,.545,n-abre), t3=ss(.59,.605,n-abre);
 vec3 nv=mix(vec3(.008,.05,.20),vec3(.0,.22,.72),lar*uLu.w); nv=mix(nv,mix(vec3(.012,.085,.30),vec3(.02,.42,1.),lar*uLu.w),t2*.8); nv=mix(nv,mix(vec3(.02,.12,.40),vec3(.10,.58,1.15),lar*uLu.w),t3*.8);
 nv+=vec3(.25,.75,1.)*ss(.05,.0,n-abre-.485)*hal*uLu.w*.9;
 no+=vec3(.08,.34,.52)*exp(-max(an-uLu.z,0.)/.018)*uLu.w*(1.+.8*uClr); no=mix(no,mix(vec3(.10,.42,.95),vec3(1.32,1.38,1.43),ss(.1,.9,uLu.w))*(1.+.60*uClr),disco*ss(.05,.55,uLu.w)); no=mix(no,nv,m*.94*ss(-.02,.10,d.y));
 if(uCri>.003){ vec2 h=normalize(d.xz+vec2(1e-5,0.)); vec2 p=vec2(acos(clamp(dot(h,normalize(uLd.xz)),-1.,1.)),asin(clamp(d.y,-1.,1.))-asin(uLd.y))/uLu.z; vec4 q;
  q=banco(h,p,vec4(.13,-.62,1.5,.010),vec3(.02,.30,.80),vec3(.05,.44,1.02),vec3(.62,1.0,1.2)); no=mix(no,q.rgb,q.a);
  q=banco(h,p,vec4(.47,-.84,1.05,.018),vec3(.01,.17,.55),vec3(.02,.27,.76),vec3(.34,.82,1.15)); no=mix(no,q.rgb,q.a);
  q=banco(h,p,vec4(.81,-1.12,.72,.030),vec3(.003,.035,.15),vec3(.006,.07,.27),vec3(.06,.36,.80)); no=mix(no,q.rgb,q.a); }
 // the night comes from the moon's side and closes over whoever is looking
 float fr=ss(0.,1.7,uLu.y*4.6-an*.75-.35-(texture(uN3,d*.8).r-.5)*.7); return mix(gCena,mix(gCena*mix(vec3(1.),vec3(.30,.36,.62),ss(0.,.45,uLu.y)),no,fr),uPeso); }
vec3 lugar(ivec2 p, float z){ vec4 a=uIP*vec4((vec2(p)+.5)/vec2(textureSize(uProf,0))*2.-1.,z*2.-1.,1.); return (uIV*vec4(a.xyz/a.w,1.)).xyz; }
// the face's direction, from the neighbours on the same surface (the closest in depth on each side), so the edges stay clean
vec3 face(ivec2 p, vec3 w, float z){ ivec2 T=textureSize(uProf,0)-1; float a=texelFetch(uProf,max(p-ivec2(1,0),ivec2(0)),0).r, b=texelFetch(uProf,min(p+ivec2(1,0),T),0).r, c=texelFetch(uProf,max(p-ivec2(0,1),ivec2(0)),0).r, d=texelFetch(uProf,min(p+ivec2(0,1),T),0).r;
 vec3 x=abs(a-z)<abs(b-z)?w-lugar(p-ivec2(1,0),a):lugar(p+ivec2(1,0),b)-w; vec3 y=abs(c-z)<abs(d-z)?w-lugar(p-ivec2(0,1),c):lugar(p+ivec2(0,1),d)-w; vec3 n=normalize(cross(x,y)); if(dot(n,w-uCam)>0.) n=-n; vec3 q=abs(n); if(q.x>.96) n=vec3(sign(n.x),0.,0.); else if(q.y>.96) n=vec3(0.,sign(n.y),0.); else if(q.z>.96) n=vec3(0.,0.,sign(n.z)); return n; }
void main(){ ivec2 px=ivec2(gl_FragCoord.xy); gCena=texelFetch(uCena,px,0).rgb; float z=texelFetch(uProf,px,0).r; vec3 longe=lugar(px,1.); vec3 d=normalize(longe-uCam); vec3 vW=z<1.?lugar(px,z):uCam+d*1e4; float dist=length(vW-uCam);
 if(z<1.&&uVulto.w>0.&&uVultoT>.99&&length(vW-uVulto.xyz)<uVulto.w){ o=vec4(mix(gCena,vec3(.004,.005,.014),uPeso),1.); return; }
 bool vazio=z>=1.; float fo=.05+dist*dist*8e-6; if(!vazio&&vW.y>uNuvem-fo&&vW.y<uNuvem+4.6+fo){ vec2 m=(vW.xz-uAltR.xy)/uAltR.z; vazio=m.x<0.||m.y<0.||m.x>1.||m.y>1.||(texture(uAlt,m).r+uAltY)<vW.y-1.5; }
 if(vazio){ vec3 s=ceu(d); s=mix(s,vec3(dot(s,vec3(.3,.55,.15)))*vec3(.95,.94,1.),uCinza); o=vec4(s,1.); return; }
 vec3 vN=face(px,vW,z); float corpo=0.; for(int i=0;i<uCorpos;i++){ vec3 q=vW-uCorpo[i].xyz; if(q.y>-.02&&q.y<uCorpo[i].w+.45&&length(q.xz)<.95&&!(q.y<.06&&vN.y>.9)) corpo=1.; }
 vec3 bl=floor(vW-vN*.5)+.5; vec3 c=ilumina(gCena,vW+vN*.01,vN,1.,1.,corpo>.5?.25:1.);
 float dw=length(vW.xz-uImp.xz); if(uOndaF>.003&&corpo<.5){ float k=dw-uOnda; float a=exp(-abs(k)*(k>0.?1.6:.34))*uOndaF; a*=.55+.9*texture(uN3,vec3(vW.xz*.09,uT*.2)).r; c+=uOndaC*a*1.3+vec3(1.)*a*a*.5; }

 float f=ss(uLonge.x,uLonge.y,length(vW.xz-uCam.xz)); vec3 fg=uFogE; vec3 v=normalize(vW-uCam); fg+=uCorL*.16*uLuz*pot(max(dot(v,uLd),0.),6.); c=mix(c,fg,f*uDark); c=mix(c,ceu(normalize(vec3(d.x,max(d.y,.015),d.z))),ss(.5,1.,f)*(1.-corpo));
 c=mix(c,vec3(dot(c,vec3(.3,.55,.15)))*vec3(.95,.94,1.),uCinza*(corpo>.5?.25:1.));
 if(uVulto.w>0.&&length(vW-uVulto.xyz)<uVulto.w) c=mix(c,vec3(.004,.005,.014),uVultoT);
 o=vec4(max(c,vec3(0.)),1.); }
