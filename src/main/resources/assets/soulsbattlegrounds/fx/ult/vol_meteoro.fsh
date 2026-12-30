#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The meteors: the trail of light, the smoke left in the sky, tongues of fire, then the blast's column and its dust (from forja/madara-remake by extrair-madara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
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
vec3 pinta(float h){ vec3 c=vec3(.50,.022,.012); c=mix(c,vec3(.84,.085,.012),ss(.09,.13,h)); c=mix(c,vec3(.95,.31,.015),ss(.29,.33,h)); c=mix(c,vec3(1.,.60,.02),ss(.46,.50,h)); c=mix(c,vec3(1.03,.80,.07),ss(.62,.66,h)); return mix(c,vec3(1.10,.98,.46),ss(.90,.94,h)); }
uniform vec4 uM[2],uE[2]; uniform vec3 uMd; uniform vec2 uCa,uTb,uRE,uFl,uFu,uDi;
mat2 gi(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); }
// línguas de fogo que lambem só os lados da rocha, soltas umas das outras: as costas da pedra ficam à mostra
float cauda(vec3 p, vec4 m, float f, float an, bool cor, out float h){ h=0.; float r=m.w; vec3 v=(p-m.xyz)/r; float a=dot(v,-uMd); vec3 pe=v+uMd*a; float q=length(pe); float L=4.6*f; float lon=length(vec2(max(q-1.5,0.),a-clamp(a,.0,L))); if(lon>.8) return (lon-.35)*r;
 vec3 g=pe*1.5-uMd*(a*.40-an); float w=gn(g*.62+3.); g+=w*.6; float n1=abs(gn(g))*2.6, n2=abs(gn(g*2.35+w))*2.4; float u=clamp(a/(L+.01),0.,1.); float lado=gn(pe/(q+.01)*1.35+4.+m.w)*1.5; // só alguns lados pegam fogo
 float d=abs(q-mix(1.07,1.20,u))-.10*(1.-.4*u); d-=(n1-.50)*(.20+.16*u)+(n2-.36)*.09; d+=max(.44-lado,0.)*.70+pot(u,1.6)*.62+(1.-f)*1.2; d=max(d,(.42-a)-(n1-.5)*.5);
 h=.47-.40*u+(n1-.5)*.42+(n2-.4)*.20; if(cor) h+=gn(g*4.4+n1)*.24+gn(g*9.5)*.10; return d*r*.5; }
// fumaça que ela larga: novelos presos no MUNDO (a rocha vai embora, eles ficam), em volta do rabo de luz, abrindo e rasgando
float fumo(vec3 p, vec4 m, float f, float di, out float h){ h=0.; float r=m.w; vec3 v=(p-m.xyz)/r; float a=dot(v,-uMd); vec3 pe=v+uMd*a; float L=min(13.,di+1.5); vec3 lx=normalize(cross(uMd,vec3(.31,1.,.17))), ly=cross(uMd,lx); float q0=length(pe); float lon=length(vec2(max(q0-3.3,0.),a-clamp(a,1.2,L))); if(lon>1.2) return (lon-.5)*r;
 vec3 W=p/r; float s0=dot(W,uMd), u=clamp((a-1.2)/(L-1.2),0.,1.); pe-=(lx*sin(s0*.83+1.)+ly*sin(s0*.57+m.w))*.42*ss(1.5,5.,a); float q=length(pe); vec3 g=W*1.02+vec3(0.,-uT*.10,0.); float w=gn(g*.55+7.); g+=w*.75; float n1=abs(gn(g))*2.6, n2=abs(gn(g*2.3+w))*2.4;
 float d=abs(q-(.92+.145*a))-(.20+.060*a); d+=max(.20-gn(pe/(q+.01)*1.1+vec3(s0*.16)),0.)*1.1; d+=(.62-n1)*(.62+.05*a)+(.42-n2)*.24; d+=ss(4.6,2.2,a)*.9+pot(u,2.2)*1.35+(1.-f)*2.6; h=u; return d*r*.5; }
// rabo de luz: não é casca, é claridade somada ao longo do olhar. Fino e branco no meio, laranja e vermelho na beira, com fios que correm
vec3 rabo(vec3 rd, float ate, vec4 m, float f, float an, float di){ float r=m.w, L=min(15.,di+1.); vec3 ce=m.xyz-uMd*r*L*.5, oc=uCam-ce; float R=r*(L*.5+1.6), b=dot(oc,rd), hh=b*b-dot(oc,oc)+R*R; if(hh<0.) return vec3(0.);
 // corta o olhar num cilindro em volta do rabo, pra gastar as amostras só ali
 vec3 oa=uCam-m.xyz; float ka=dot(rd,uMd), kb=dot(oa,uMd); vec3 dp=rd-uMd*ka, op=oa-uMd*kb; float A=dot(dp,dp)+1e-5, B=dot(op,dp), C=dot(op,op)-pot(1.75*r,2.), D=B*B-A*C; if(D<0.) return vec3(0.); D=sqrt(D); hh=sqrt(hh); float t0=max(max((-B-D)/A,-b-hh),0.), t1=min(min((-B+D)/A,-b+hh),ate); if(t1<=t0) return vec3(0.);
 vec3 s=vec3(0.); float dt=(t1-t0)/14., t=t0+dt*grao(); for(int i=0;i<14;i++){ vec3 v=(uCam+rd*t-m.xyz)/r; float a=dot(v,-uMd); vec3 pe=v+uMd*a; float q=length(pe), u=clamp(a/L,0.,1.), la=mix(.92,.26,pot(u,.7)); float fi=gn(pe*3.4+uMd*(a*.16-an*.55))*.8+gn(pe*7.+uMd*(a*.24-an*.9))*.4; float k=exp(-q*q/(la*la*.42)), be=exp(-q*q/(la*la*1.25)); float e=ss(.35,1.5,a)*pot(1.-u,1.25)*max(.62+fi*1.3,0.);
  s+=(vec3(1.25,1.02,.72)*k*.80+vec3(1.15,.46,.10)*be*.60+vec3(.75,.10,.03)*be*be*.10)*e; t+=dt; } return s*dt/r*1.7*f; }
// explosão: domo que incha, vira tronco e copa que rola por cima; fogo por dentro, fumaça chapada por fora
float copa(vec3 w, vec3 b, float tb, float R, bool cor, out float h, out float fum){ h=0.; fum=0.; vec3 v=(w-b)/R; float ve=1.-exp(-tb*.62), ab=1.-exp(-tb*9.), rh=length(v.xz)+1e-4; float topo=.30+1.75*ve; float lon=max(rh-1.55,max(v.y-topo-1.05,-v.y-.6)); if(lon>.45) return (lon-.25)*R;
 vec2 dr=v.xz/rh; float cp=(.62+.42*ve)*ab; vec2 m=vec2(rh-.46*cp,v.y-topo); float ro=1.7*tb/(1.+.45*tb); vec2 mr=gi(-ro)*m; float na=ss(-.62,.05,v.y-topo+.25); vec3 gc=vec3(dr*(1.25+mr.x*.8),mr.y)*2.3, gt=vec3(v.x,v.y-tb*.75/(1.+.3*tb),v.z)*2.7; vec3 g=mix(gt,gc,na); float w0=gn(g*.6+9.); g+=w0*.65; float n1=abs(gn(g))*2.6, n2=abs(gn(g*2.4+w0))*2.4;
 float dc=length(m*vec2(1.,1.10))-.52*cp; dc=min(dc,length(vec3(v.x,(v.y-topo)*1.25,v.z))-.74*cp); float tr=max(rh-(.33+.34*ss(.75,-.1,v.y)-.07*ve)*ab,v.y-topo); float an=min(.55+.75*ve,34./R)*ab; float bs=length(vec2(rh-an,(v.y-.10)*1.25))-.30*ab*(1.-.35*ve); float do_=length(v*vec3(1.,.95,1.))-1.02*ab*(1.-.5*ss(.35,1.3,tb));
 float k=.22, q=clamp(.5+.5*(tr-dc)/k,0.,1.), d=mix(tr,dc,q)-k*q*(1.-q); q=clamp(.5+.5*(d-bs)/k,0.,1.); d=mix(d,bs,q)-k*q*(1.-q); q=clamp(.5+.5*(d-do_)/k,0.,1.); d=mix(d,do_,q)-k*q*(1.-q);
 float ra=pot(clamp((tb-2.5)/3.7,0.,1.),1.15); d-=(n1-.44)*.24+(n2-.36)*.09; d+=ra*(1.45-(.95*min(n1,1.1)+.35*min(n2,1.1))*(1.-ra*ra));
 float ve2=ss(.35,1.7,tb); float qu=.80*exp(-tb*.36)-.10*max(v.y,0.)*ve2; h=qu+mix((n1-.5)*1.05+(n2-.4)*.55,(.44-n1)*1.15+(.4-n2)*.35,ve2); h+=.42*ss(.8,-.05,v.y)*exp(-tb*.35)*ss(.62,.1,rh); if(cor) h+=gn(g*4.6+n1)*.20+gn(g*10.)*.08; fum=1.; return d*R*.55; }
// poeira que a onda levanta: um rolo de terra correndo rente ao chão
float poeira(vec3 w, vec3 b, float tb, float R, out float h){ h=0.; float k=clamp(tb/3.6,0.,1.), ra=3.+min(R*1.75,44.)*(1.-exp(-tb*1.2)); vec2 v=w.xz-b.xz; float rh=length(v)+1e-3, al=min(R,26.)*(.09+.10*ss(0.,1.4,tb)); float lon=max(abs(rh-ra+al*.7)-al*2.,w.y-al*2.); if(lon>al) return lon-al*.5; vec2 dr=v/rh; vec2 m=vec2(rh-ra+al*.5,w.y-al*.55); vec2 mr=gi(-tb*2.6)*m; vec3 g=vec3(dr*(ra*.55+mr.x),mr.y)/al*.95; float n1=abs(gn(g))*2.6, n2=abs(gn(g*2.4+.7))*2.4; float d=length(m*vec2(m.x<0.?.55:1.,1.12))/al-.86; d-=(n1-.45)*.62+(n2-.38)*.30; d+=k*(1.0-n1*.3)+k*k*1.0+ss(.10,0.,tb); h=n1*.5+n2*.25; return max(d*al*.6,18.-length(w-uCam)); }
float map(vec3 p, bool cor, out float h, out int id){ float d=1e4, x, f; h=0.; id=0; for(int i=0;i<2;i++){ if(uCa[i]>.01){ float q=cauda(p,uM[i],uCa[i],uFl[i],cor,x); if(q<d){ d=q; h=x; id=1; } } if(uFu[i]>.01){ float q=fumo(p,uM[i],uFu[i],uDi[i],x); if(q<d){ d=q; h=x; id=4; } } if(uTb[i]>0.&&uTb[i]<6.25){ float q=copa(p,uE[i].xyz,uTb[i],uRE[i],cor,x,f); if(q<d){ d=q; h=x; id=2; } if(uTb[i]<3.6){ q=poeira(p,uE[i].xyz+vec3(0.,uE[i].w,0.),uTb[i],uRE[i],x); if(q<d){ d=q; h=x; id=3; } } } } return max(d,(uCam.y<9.?9.:5.)-length(p-uCam)); }
void main(){ vec3 rd; float cena=raio(rd); o=vec4(0.); vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, hh=b*b-c; if(hh<0.) return; hh=sqrt(hh); float t=max(-b-hh,.4), t1=min(-b+hh,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(t1<=t) return; float ti=t1;
 float h,d=1.; int id; bool ac=false; float esc=.02+.0011*t; t+=grao()*.3; for(int i=0;i<96;i++){ d=map(uCam+rd*t,false,h,id); esc=.03+.0012*t; if(d<esc){ ac=true; break; } t+=max(d,esc*1.6); if(t>t1) break; } vec3 lz=vec3(0.); for(int i=0;i<2;i++) if(uCa[i]>.01) lz+=rabo(rd,ac?t:min(cena,1e4),uM[i],uCa[i],uFl[i],uDi[i]); if(!ac){ float k=max(lz.r,max(lz.g,lz.b)); if(k<.004) return; sai(lz,1.-min(k*.62,.94)); return; }
 vec3 p=uCam+rd*t; float x; int j; vec2 e=vec2(.25+.002*t,0.); float d0=map(p,true,h,id); vec3 n=normalize(vec3(map(p+e.xyy,false,x,j)-d0,map(p+e.yxy,false,x,j)-d0,map(p+e.yyx,false,x,j)-d0)+1e-5); float fc=max(dot(n,-rd),0.); vec3 sol=normalize(vec3(-.55,.70,-.35));
 float l=dot(n,sol)*.5+.5, fx=ss(.34,.40,l)*.45+ss(.62,.68,l)*.55; vec3 noi=mix(vec3(1.),vec3(.34,.36,.50),(1.-uDia)); vec3 cor;
 if(id==3){ cor=mix(vec3(.33,.225,.165),vec3(.66,.49,.36),fx)*(.66+.50*h)*mix(vec3(1.),vec3(1.,.74,.60),uDark)*noi; vec3 lg=normalize(uBola-p); cor+=vec3(.95,.36,.07)*uLuz*.16*ss(.0,.8,dot(n,lg)); }
 else if(id==4){ vec4 M=(uFu.y>.01&&length(p-uM[1].xyz)/uM[1].w<length(p-uM[0].xyz)/uM[0].w)||uFu.x<=.01?uM[1]:uM[0]; vec3 v=(p-M.xyz)/M.w; vec3 ei=v+uMd*dot(v,-uMd); cor=mix(vec3(.105,.080,.088),mix(vec3(.30,.235,.235),vec3(.46,.38,.36),h),fx)*mix(vec3(1.),vec3(1.,.76,.68),uDark)*noi; float q=length(ei), de=ss(-.15,.95,dot(n,-ei/(q+.01))), vi=max(uCa.x,uCa.y); cor+=(vec3(.98,.33,.05)*ss(.45,.55,de)*.55+vec3(.70,.16,.03)*ss(.12,.22,de)*.30)*vi*(1.-ss(.25,.85,h)); }
 else if(id==1){ h-=.30*ss(.45,.04,fc); cor=h>-.10?pinta(max(h,.02)):mix(vec3(.10,.055,.06),vec3(.26,.13,.11),fx); }
 else { h-=.26*ss(.42,.04,fc); vec3 fu=mix(vec3(.125,.090,.092),vec3(.46,.36,.33),fx)*mix(vec3(1.),vec3(1.,.80,.70),uDark)*noi; fu+=vec3(.75,.16,.02)*ss(-.5,.03,h)*.55; cor=mix(fu,pinta(max(h,.02)),ss(.0,.03,h)); }
 sai(cor+lz*(id==1?.18:id==4?.8:.6),0.); }
