#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform sampler3D uN3; uniform float uT,uNoite,uLuz,uAlc; uniform vec3 uCam,uAmb,uBola,uCorL; const float uDark=0.; const vec3 LUAR=vec3(.25,.31,.50);
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){ float br=dot(base,vec3(.3,.55,.15)); base=mix(base,vec3(br),.35*uNoite); vec3 c=base*face*ao*uAmb;
 if(uLuz>.003){ vec3 L=uBola-wp; float d=max(length(L),.5), nl=dot(n,normalize(L)), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6); f/=1.+f*.8; c+=mix(base,vec3(br),.74)*uCorL*f*(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*.95*ao; } return c; }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec3 SOL=vec3(-.6566,.6566,-.3707);
in vec3 vN,vW; in vec2 vU; flat in vec4 vA; out vec4 o; void main(){ float k=vA.x, a=vU.x*6.28318; vec2 c=vec2(cos(a),sin(a)); float n=gn(vec3(c*2.6,vU.y*1.3-k*1.4+vA.y*31.))*.75+gn(vec3(c*8.5,vU.y*1.7-k*2.+vA.y*17.))*.55; float bo=min(ss(0.,.30,vU.y),ss(1.,.55,vU.y)); bool lg=vA.y>1.5; if(lg){ vec3 e=normalize(vN); n=gn(e*3.1+vA.y*7.-k*.8)*.9+gn(e*8.3+vA.y*3.)*.6; bo=.55; } float m=n+.42*bo-(-.10+.95*k)-.35*(1.-bo)-(lg?.10+.35*k:0.); float al=ss(0.,.10,m); if(al<.01) discard; vec3 V=normalize(uCam-vW); float f=1.-abs(dot(normalize(vN),V)); al*=(lg?.45+.4*f:.18+.72*f*f)*vA.w*(1.-ss(.55,1.,k)); vec3 q=mix(mix(vec3(.72,.73,.76),vec3(1.02),ss(.05,.35,m)),mix(vec3(.30,.008,.02),vec3(.74,.04,.045),ss(.05,.4,m)),vA.z); q*=mix(vec3(1.),vec3(.34,.38,.52),uNoite); al=clamp(al,0.,.92); o=vec4(q*al,al); }
