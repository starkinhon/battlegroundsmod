#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uT; uniform vec3 uCam;  uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.10,.15,h)); k=mix(k,c,ss(.29,.34,h)); k=mix(k,d,ss(.52,.58,h)); return mix(k,e,ss(.80,.88,h)); }
vec3 tinta(int q,float h){ if(q==1) return cinco(vec3(.01,.03,.20),vec3(.02,.14,.62),vec3(.05,.42,1.),vec3(.45,.84,1.06),vec3(1.05,1.12,1.16),h); if(q==2) return cinco(vec3(.42,.16,.01),vec3(.92,.48,.02),vec3(1.04,.78,.14),vec3(1.08,.97,.52),vec3(1.16,1.14,.98),h); if(q==3) return cinco(vec3(.10,.016,.012),vec3(.50,.07,.012),vec3(.98,.33,.02),vec3(1.06,.72,.15),vec3(1.16,1.08,.78),h); if(q==4) return cinco(vec3(.05,.02,.28),vec3(.12,.10,.82),vec3(.70,.08,.80),vec3(1.02,.38,.92),vec3(1.14,.98,1.14),h); if(q==5) return cinco(vec3(.42,.34,.70),vec3(.66,.62,.94),vec3(.84,.88,1.02),vec3(.97,.96,1.04),vec3(1.10,1.08,1.12),h); if(q==6) return cinco(vec3(.03,.08,.34),vec3(.10,.26,.70),vec3(.30,.60,1.),vec3(.66,.88,1.06),vec3(1.08,1.13,1.16),h); return cinco(vec3(.030,.008,.065),vec3(.15,.035,.34),vec3(.42,.15,.84),vec3(.78,.54,1.02),vec3(1.09,1.0,1.14),h); }
vec3 pinta(float h){ return tinta(uPal,h); }
uniform float uQb,uSo,uHi,uEst; in vec3 vL,vW,vN; flat in float vS; in float vB; out vec4 o;
void main(){ float Y=vL.y/4.4+.5, bo=min(1.70-abs(vL.x),2.20-abs(vL.y)); float fr=uSo*1.25-.1+.08*gn(vec3(vL.x*4.,uT*2.,1.)); if(Y>fr) discard; vec3 N=normalize(vN), V=normalize(uCam-vW); if(dot(N,V)<0.) N=-N;
 // corpo de luz: véus na vertical andando devagar
 float a=gn(vec3(vL.x*1.5,vL.y*.35-uT*.5,uT*.25)), b=gn(vec3(vL.x*4.2+a*2.,vL.y*.5-uT*.9,uT*.3+7.)); float h=.44+a*.34+b*.22+.16*ss(1.4,.1,bo); vec3 c=pinta(clamp(h,.2,.74)); float al=.36+.20*ss(-.2,.5,a)+.16*ss(.5,.0,bo);
 float ar=ss(.075,.035,bo); c=mix(c,pinta(1.),ar); al=mix(al,.96,ar); float fe=ss(.10,.0,fr-Y)*step(uSo,.99); c=mix(c,pinta(1.),fe); al=mix(al,1.,fe);
 // a flor: oito pétalas escuras, compridas e curtas, com veio claro
 vec2 q=vL.xy-vec2(-0.25,-0.55); float r=length(q)+1e-4, t=atan(q.y,q.x)+.2; float ka=floor((t+3.14159)/.785398+.5), da=(t+3.14159-ka*.785398); float se=h1(vec3(mod(ka,8.)*3.1,2.,4.)), par=mod(ka,2.), L=(par<.5?1.55:1.02)*(.82+.4*se)*uEst; float u=r/max(L,.01), wi=(.30+.10*se)*pot(max(sin(3.14159*pot(clamp(u,0.,1.),.62)),0.),.9)*L*.55; float pd=abs(sin(da)*r)-wi; float pet=(1.-ss(0.,.03,pd))*step(u,1.)*step(.01,uEst); float mi=1.-ss(.10,.14,r/max(uEst,.01)); vec3 es=mix(pinta(.05),pinta(.24),ss(.6,.0,u)*.5+.5*ss(-.25,.35,gn(vec3(q*5.,2.)))); es=mix(es,pinta(.62),ss(.022,.008,abs(sin(da)*r))*ss(.9,.3,u)*.8); float rm=ss(.07,.0,abs(pd-.02))*step(u,1.04)*step(.02,uEst); c=mix(c,pinta(.90),rm*.85*(1.-pet)); al=mix(al,.95,rm*(1.-pet)); c=mix(c,es,pet); al=mix(al,.93,pet); c=mix(c,pinta(1.),mi*step(.02,uEst)); al=mix(al,1.,mi*step(.02,uEst));
 // trinca pelas bordas dos cacos, saindo do golpe
 float px=fwidth(vB), tr=ss(uHi,uHi-.35,r+.35*h1(vec3(vS*7.,1.,1.))); float ln=vB>1.5?1.:ss(1.-max(px*1.1,.016),1.-px*.3,vB); c=mix(c,pinta(1.),ln*tr); al=mix(al,1.,ln*tr);
 float so=ss(0.,.05,uQb); vec3 re=reflect(-V,N); float sol=pot(max(dot(re,normalize(vec3(-.45,.75,-.3))),0.),20.); c+=pinta(1.)*sol*.6*so; float fa=.5+.5*N.y; c*=mix(1.,.75+.4*fa,so); al=mix(al,.80,so*(1.-pet)*.7); al*=1.-ss(.9,1.8,uQb)*.4; o=vec4(c,al);  o.rgb*=o.a; }
