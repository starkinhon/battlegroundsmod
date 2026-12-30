#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
 uniform vec3 uCam;  uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.10,.15,h)); k=mix(k,c,ss(.29,.34,h)); k=mix(k,d,ss(.52,.58,h)); return mix(k,e,ss(.80,.88,h)); }
vec3 tinta(int q,float h){ if(q==1) return cinco(vec3(.01,.03,.20),vec3(.02,.14,.62),vec3(.05,.42,1.),vec3(.45,.84,1.06),vec3(1.05,1.12,1.16),h); if(q==2) return cinco(vec3(.42,.16,.01),vec3(.92,.48,.02),vec3(1.04,.78,.14),vec3(1.08,.97,.52),vec3(1.16,1.14,.98),h); if(q==3) return cinco(vec3(.10,.016,.012),vec3(.50,.07,.012),vec3(.98,.33,.02),vec3(1.06,.72,.15),vec3(1.16,1.08,.78),h); if(q==4) return cinco(vec3(.05,.02,.28),vec3(.12,.10,.82),vec3(.70,.08,.80),vec3(1.02,.38,.92),vec3(1.14,.98,1.14),h); if(q==5) return cinco(vec3(.42,.34,.70),vec3(.66,.62,.94),vec3(.84,.88,1.02),vec3(.97,.96,1.04),vec3(1.10,1.08,1.12),h); if(q==6) return cinco(vec3(.03,.08,.34),vec3(.10,.26,.70),vec3(.30,.60,1.),vec3(.66,.88,1.06),vec3(1.08,1.13,1.16),h); return cinco(vec3(.030,.008,.065),vec3(.15,.035,.34),vec3(.42,.15,.84),vec3(.78,.54,1.02),vec3(1.09,1.0,1.14),h); }
vec3 pinta(float h){ return tinta(uPal,h); }
uniform float uHa; in vec4 vQ; in vec3 vN,vW,vD; flat in float vI; out vec4 o; void main(){ int i=int(vI+.5); float v=vD.z, e=vQ.z, mo=vQ.w; vec2 dr=vD.xy; float K=i==0?1.7:i==1?2.7:i==2?5.4:5.2, y=i==3?vQ.y*.17:vQ.x*(i==0?.36:i==1?.075:.062), ve=i==0?2.6:i==1?1.9:i==2?1.6:1.3; float w=gn(vec3(dr*K*.5,y*1.4-e*ve*.7+vI*3.))*.55; vec3 g=vec3(dr*K+w*.6,y-e*ve+w*.3+vI*11.);
 float n=gn(g)*.95; if(uHa<.5) n+=gn(vec3(g.xy*2.3+3.,g.z*1.7))*.55+gn(vec3(g.xy*5.1+7.,g.z*2.6))*.24; float lim=(i==0?-.30:i==1?-.52:i==2?-.20:-.12)+1.75*pot(ss(.12,1.,v),1.4)+(i==3?.6*ss(.22,0.,v):.42*ss(.14,0.,v))+1.75*mo*(1.1-.45*v); { vec2 cd=normalize(uCam.xz+1e-4); float fr=ss(.35,.85,dot(normalize(vW.xz),cd)); if(i==1||i==2) lim+=2.4*fr*ss(8.,4.5,vQ.x); if(i==3) lim+=1.3*fr; } float d=n-lim;
 if(uHa>.5){ if(i==3||i==0) discard; float q=ss(-.9,.35,d)*ss(1.,.35,v)*ss(0.,.08,v), f2=abs(dot(normalize(vN),normalize(uCam-vW))); o=vec4(pinta(.40+.34*ss(-.5,.3,d)),q*(.13+.40*pot(1.-f2,1.5))*(1.-mo)*ss(3.,9.,distance(uCam,vW))); o.rgb*=o.a; return; } if(d<=0.) discard;
 vec3 N=normalize(vN), V=normalize(uCam-vW); float fc=abs(dot(N,V)), px=fwidth(d)+1e-4; float h=.27-.24*ss(.10,.60,d)+.16*gn(g*1.7+5.)+.55*ss(.22,.0,d)+.22*ss(.40,.08,fc)+.9*exp(-e*6.)+(i==0?.26:0.)+.10*v; o=vec4(pinta(clamp(h,.03,1.08)),ss(0.,px*1.4,d)*ss(1.6,4.,distance(uCam,vW))*(i==0?.80:.94));  o.rgb*=o.a; }
