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
uniform vec4 uA; uniform float uAlf; in vec3 vP,vW,vN; flat in vec2 vL; out vec4 o; void main(){ float k=vL.x, N=k<.5?11.:7., f=vP.x*N, pe=fract(f), id=floor(f), v=vP.y; vec3 n=normalize(vN), V=normalize(uCam-vW); if(dot(n,V)<0.) n=-n; float s=h1(vec3(id*2.3,k*5.,vL.y+3.));
 float mo=uA.z; float ru=gn(vec3(vP.x*9.,v*4.-uT*.4,k*7.+vL.y))*.5+.5; if(mo>0.&&ru*.7+.5*(1.-v)<mo*1.25) discard;
 // penas: nervura clara, barbas finas em diagonal, vão escuro entre uma e outra
 float ner=ss(.055,.015,abs(pe-.42)), vao=ss(.09,.0,min(pe,1.-pe)), ba=gn(vec3((abs(pe-.42)*3.+v*7.)*2.6+s*9.,id,k))*.6+gn(vec3((abs(pe-.42)*3.+v*7.)*6.+s*9.,id+3.,k))*.4; float lu=.5+.5*dot(n,normalize(vec3(-.45,.75,-.35))); float h=.60+.24*lu+.18*ba-.36*vao*ss(.1,.4,v)-.22*ss(.3,.0,v); h=max(h,.92*ner); h=mix(h,.98,ss(.93,.985,v)); vec3 c=pinta(clamp(h,.0,1.));
 float ir=dot(n,V)*1.7+v*.75+s*.16+ba*.12; vec3 iri=.5+.5*cos(6.2832*(ir+vec3(.05,.36,.60))); vec3 az=mix(vec3(.62,.52,1.05),vec3(.52,.80,1.10),iri.y); az=mix(az,vec3(1.02,.78,1.04),iri.x*.55); c=mix(c,c*az*1.12,(.06+.50*ss(.35,.95,v)*(1.-ss(.93,.98,v)))*(1.-ner*.7)); c+=tinta(0,.8)*.20*ss(.22,.0,v)*uA.w; c*=mix(vec3(1.),vec3(.58,.60,.86),(1.-uDia)*.5); o=vec4(c,uAlf*(1.-ss(.0,.08,mo-ru)*0.));  o.rgb*=o.a; }
