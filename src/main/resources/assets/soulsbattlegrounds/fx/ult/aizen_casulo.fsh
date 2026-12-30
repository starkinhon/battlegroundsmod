#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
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
uniform float uQb,uFe,uTr; in vec3 vR,vW,vN; flat in vec2 vS; in float vB; out vec4 o; void main(){ vec3 N=normalize(vN), V=normalize(uCam-vW); bool dentro=dot(N,V)<0.; if(dentro) N=-N; float a=vR.x, y=vR.y/1.50;
 // tiras enroladas: vão subindo e dando a volta
 float he=y*5.+a/3.14159+.16*gn(vec3(sin(a)*1.3,y*3.,cos(a)*1.3)), fi=fract(he), ti=floor(he), ord=(y*5.+.45*sin(a)+5.7)/11.4; if(ord>uFe*1.08-.04) discard; float fio=gn(vec3(sin(a)*3.,fi*11.+cos(a)*3.,mod(ti,2.)*3.+y*5.)), lu=.5+.5*dot(N,normalize(vec3(-.45,.75,.25)));
 float h=.30+.52*lu+.20*fio-.55*ss(.16,.0,fi)*(1.-ss(.0,.03,fi)*.0)+.18*ss(.80,.97,fi); h+=-.16*ss(.35,.0,dot(N,V)); vec3 c=pinta(clamp(h,.0,1.)); if(dentro) c=mix(pinta(.05),tinta(0,.6),.35);
 float ir=dot(N,V)*2.1+sin(a)*.25+y*.8; vec3 iri=.5+.5*cos(6.2832*(ir+vec3(0.,.33,.62))); c*=mix(vec3(1.),.84+.28*iri,.5);
 // luz roxa por dentro: primeiro pulsa nas dobras, depois vaza nas trincas
 float pu=uTr*(.75+.25*sin(uT*17.)); c=mix(c,tinta(0,.62),ss(.13,.0,fi)*pu*.8); float px=fwidth(vB), d=length(vec2(sin(a)*0.86,vR.y+.1)), tr=ss(uTr*3.4-.35,uTr*3.4-1.,d); float w=mix(.03,.16,uTr); float ln=vB>1.5?1.:ss(1.-max(px*1.4,w),1.-px*.3,vB); if(uQb<=0.){ c=mix(c,tinta(0,.46),ss(1.-w*4.2,1.-w*1.5,vB)*tr*.95); c=mix(c,tinta(0,1.),ln*tr); } else { float es=ss(.0,.5,uQb); c=mix(c,tinta(0,mix(1.,.6,es)),ss(.90,.98,vB)*(1.-es*.7)); }
 c*=mix(vec3(1.),vec3(.62,.64,.86),(1.-uDia)*.55); o=vec4(c,1.); }
