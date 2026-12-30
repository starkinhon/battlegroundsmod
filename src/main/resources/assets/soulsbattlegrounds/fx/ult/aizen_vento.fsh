#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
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
in vec4 vQ; in vec3 vN,vW; flat in float vI; out vec4 o; void main(){ float s=vQ.x, v=vQ.y, a=vQ.z, w=gn(vec3(s*.11-a*1.2,v*1.6,vI*9.)); float x=s*.085+a*2.6+v*.5, y=v*5.5+w*1.5;
 float n=gn(vec3(x,y,vI*13.))*.95+gn(vec3(x*2.3+4.,y*2.6,vI*13.+5.))*.55+gn(vec3(x*4.1,y*6.3,vI*13.+9.))*.22; float vida=ss(.05,1.15,a), lim=-.18+.95*vida*vida+.75*ss(.62,1.,v)+.55*ss(.16,0.,v)-.35*ss(.12,.0,a); float d=n-lim; if(d<=0.) discard; float px=fwidth(d)+1e-4;
 vec3 N=normalize(vN), V=normalize(uCam-vW); if(dot(N,V)<0.) N=-N; float lu=.5+.5*dot(N,normalize(vec3(-.4,.8,-.3))); float h=.30+.42*lu+.55*ss(.0,.5,d)*.5-.30*ss(.10,.0,d)+.35*exp(-a*9.); vec3 c=pinta(clamp(h,.16,1.1)); c*=mix(vec3(1.),vec3(.46,.50,.70),(1.-uDia)*.7); float al=ss(0.,px*1.5,d)*mix(.42,.92,ss(.02,.42,d))*mix(ss(2.,5.,distance(uCam,vW)),ss(8.,14.,distance(uCam,vW)),step(3.5,vI))*ss(1.25,.8,a); o=vec4(c,al);  o.rgb*=o.a; }
