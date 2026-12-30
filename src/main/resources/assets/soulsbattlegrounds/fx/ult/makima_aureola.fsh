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
in vec3 vN,vW; in vec4 vG; out vec4 o; void main(){ vec3 V=normalize(uCam-vW), n=normalize(vN); if(dot(n,V)<0.) n=-n; float w=vG.x*6.28318; vec3 q=vec3(cos(w),sin(w),0.); float m=gn(q*4.+vec3(0.,0.,vG.y*.6)), f=gn(q*17.+vec3(0.,0.,cos(vG.y)*2.)), ve=abs(gn(q*6.5+vec3(cos(vG.y),sin(vG.y),2.)*1.1));
 vec3 c=mix(vec3(.60,.20,.21),vec3(.93,.52,.50),ss(-.45,.45,m+.4*f)); c=mix(c,vec3(.98,.76,.62),ss(.30,.62,f+.3*m)*.45); c=mix(c,vec3(.44,.035,.06),(1.-ss(.0,.055,ve))*.55); c=mix(c,vec3(.36,.02,.035),vG.z*.72); float r=1.-max(dot(n,V),0.);
 vec3 b=ilumina(c,vW,n,.70+.30*n.y,1.,2.); b+=c*vec3(.55,.09,.08)*r*r*mix(.8,.35,uNoite); vec3 H=normalize(SOL+V); float mo=.6+.6*f; float sp=pot(max(dot(n,H),0.),58.)*1.5+pot(max(dot(n,normalize(vec3(.2,1.,.1)+V)),0.),26.)*.38; b+=mix(vec3(1.,.95,.92),LUAR*1.6,uNoite)*sp*mo*(1.-.6*vG.z)*mix(1.,.6,uDark); o=vec4(b,1.); }
