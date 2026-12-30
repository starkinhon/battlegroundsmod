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
in vec3 vN,vW; uniform float uAn,uOp; out vec4 o; void main(){ vec3 V=normalize(uCam-vW), n=normalize(vN); float f=max(dot(n,V),0.); vec3 q=n-V*f; float r=length(q); vec3 R=normalize(cross(V,vec3(0.,1.,0.))), U2=cross(R,V); float a=atan(dot(q,U2),dot(q,R)); float sp=a+uAn*2.+3.2*log(r+.12); float m=gn(vec3(cos(sp)*1.8,sin(sp)*1.8,r*3.-uAn))*.9+gn(vec3(cos(sp*2.)*2.4,sin(sp*2.)*2.4,r*6.-uAn*2.))*.6; float nu=ss(.42,.12,r); float br=ss(.05,.7,m+.5*ss(.25,.75,r)-.2); vec3 c=mix(vec3(.004,.010,.07),vec3(.03,.16,.78),br*ss(1.05,.35,r)); c=mix(c,vec3(.25,.62,1.08),ss(.72,1.05,m+.45*ss(.75,.15,r))*.85); c=mix(c,vec3(.90,1.0,1.08),nu*nu); float al=ss(1.,.80,r+m*.10)*uOp; if(al<.01) discard; o=vec4(c*al,al*.97); }
