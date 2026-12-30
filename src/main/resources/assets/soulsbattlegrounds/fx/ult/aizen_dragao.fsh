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
uniform vec4 uD; in vec3 vN,vW,vO; in vec4 vM; flat in float vT; out vec4 o; void main(){ vec3 N=normalize(vN), V=normalize(uCam-vW); if(dot(N,V)<0.) N=-N; float ao=vM.x, qu=vM.y*2.-1., nv=clamp(dot(N,V),0.,1.), d=dot(N,normalize(vec3(-.45,.75,-.35)))*.5+.5; vec3 q=vec3(vO.xy*1.5,vO.z*.5+uD.y*2.3)+uD.x*7.3; float w=gn(q*.7)*.8, n=gn(q+w), ve=1.-abs(gn(vec3(vO.xy*1.7,vO.z*.6+uD.y*3.4)+w+uD.x*5.)); if(uD.w>0.&&n*.5+.5<uD.w*1.2) discard;
 float h=.30+.34*d*mix(.6,1.,ao)+n*.13+.24*max(qu,0.)-.22*max(-qu,0.)-.34*ss(.50,.12,nv)-.14*(1.-ao); if(vT>.5&&vT<1.5){ float a=atan(vO.x,vO.y), e=vO.z/.30, f=floor(e), u=a*2.2+.5*mod(f,2.); vec2 c=vec2(fract(u)-.5,fract(e)-.35); float es=length(c*vec2(1.,.8)); h+=.13*ss(.50,.16,es)-.20*ss(.40,.56,es)*ss(2.6,2.,abs(a)); } h+=.55*ss(.90,.985,ve)*ss(.3,.7,ao)*step(abs(vT-3.5),20.)*(vT<2.5||vT>5.5?1.:0.); if(vT>1.5&&vT<2.5) h+=.20; vec3 c=pinta(clamp(h,.02,1.08)); if(vT>2.5&&vT<3.5) c=mix(vec3(.62,.44,.86),vec3(1.05,1.0,1.08),ss(.3,.6,d*ao+.1)); if(vT>3.5&&vT<4.5) c=mix(tinta(4,.4),tinta(4,.98),ss(.3,.9,uD.z+n*.4)); if(vT>4.5&&vT<5.5) c=vec3(1.25,1.2,1.3); c+=tinta(4,.7)*.25*uD.z*ss(-1.5,1.,vO.z); o=vec4(c,1.); }
