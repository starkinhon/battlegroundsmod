#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uT,uBr,uLuz,uAlc; uniform vec3 uCam,uBola,uCorL; uniform sampler3D uN3; uniform int uCapa;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
vec3 en(float h,float p){ vec3 a=mix(vec3(.01,.12,.62),vec3(.42,.0,.02),p), b=mix(vec3(.02,.55,1.15),vec3(1.05,.015,.035),p), c=mix(vec3(.12,1.02,1.38),vec3(1.50,.09,.07),p), d=mix(vec3(1.25,1.75,1.85),vec3(1.85,.92,.66),p); vec3 k=mix(a,b,ss(0.,.34,h)); k=mix(k,c,ss(.30,.62,h)); return mix(k,d,ss(.68,1.05,h)); }
vec3 tin(float p){ return mix(vec3(.004,.010,.030),vec3(.026,.002,.006),p); }
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
float fim(vec3 w, vec3 e){ return 1.-smoothstep(.55,.95,abs(dot(normalize(w-uCam),normalize(e)))); } // olhado de ponta o clarão vira um disco: some
float meio(vec3 n, vec3 w, vec3 e){ vec3 rd=normalize(w-uCam), q=rd-e*dot(rd,e), m=normalize(n-e*dot(n,e)+1e-5); return abs(dot(m,q/max(length(q),1e-4))); }
vec3 acende(vec3 b, vec3 p, vec3 n, float f, float lm){ vec3 L=uBola-p; float d=max(length(L)-uBr*.7,.5), k=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d), nl=dot(n,normalize(L)); k/=1.+k*.8; return b*f*lm+mix(b,vec3(dot(b,vec3(.3,.55,.15))),.74)*uCorL*k*(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*.95; }
flat in vec4 vQ; in vec3 vW,vN,vO; out vec4 o; void main(){ vec3 n=normalize(vN), V=normalize(uCam-vW); float m=gn(vO*40.+vQ.z)*.10+gn(vec3(vO.x*90.,vO.y*9.,vO.z*90.))*.06; vec3 b=vec3(.50,.53,.58)*(.85+m*1.4); if(vO.y<-.362) b*=.82; vec3 c=acende(b,vW,n,.66+.34*n.y,vQ.w); vec3 r=reflect(-V,n); c+=vec3(.95,.97,1.)*(pot(max(dot(r,normalize(vec3(-.62,.62,-.35))),0.),14.)*.7+.16*ss(.1,.9,r.y))*vQ.w; float ve=ss(.16,.0,abs(gn(vec3(vO.x*22.,vO.y*11.-uT*2.5,vO.z*22.)+vQ.z))); c=mix(c,en(.45+.5*vQ.x,vQ.y),clamp(ve*vQ.x*1.2+ss(.7,1.6,vQ.x)*.9,0.,1.)); c+=en(.35,vQ.y)*pot(1.-abs(dot(n,V)),2.)*vQ.x*.9; o=vec4(c,1.); }
