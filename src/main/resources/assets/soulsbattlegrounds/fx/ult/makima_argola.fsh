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
vec3 ferro(vec3 ob, vec3 wp, vec3 n, float canto, float g, float s){ float r1=gn(ob*21.+s*70.), r2=gn(ob*63.+s*30.);
 vec3 b=mix(vec3(.090,.086,.098),vec3(.205,.195,.215),ss(-.5,.6,r2)); b=mix(b,vec3(.30,.120,.050),ss(.12,.62,r1+.3*(s-.5))*.8); b=mix(b,vec3(.56,.54,.56),canto*(.5+.5*r2));
 vec3 c=ilumina(b*1.3,wp,n,.62+.38*n.y,1.,2.); vec3 V=normalize(uCam-wp), H=normalize(SOL+V); float sp=pot(max(dot(n,H),0.),34.)*1.1+pot(max(reflect(-V,n).y,0.),5.)*.20; c+=mix(vec3(.96,.92,.86),LUAR*1.4,uNoite)*sp*(1.-ss(.1,.6,r1)*.75)*mix(1.,.6,uDark);
 vec3 q=mix(vec3(.26,.0,.012),vec3(.82,.030,.026),ss(.08,.42,g)); q=mix(q,vec3(1.08,.30,.13),ss(.55,.95,g)); q=mix(q,vec3(1.18,.84,.62),ss(1.05,1.5,g)); return mix(c,q*(.82+.18*n.y+.12*r2),clamp(g*1.3,0.,1.)); }
in vec3 vW,vO; flat in vec2 vS; out vec4 o; void main(){ vec3 n=normalize(cross(dFdx(vW),dFdy(vW))); if(dot(n,uCam-vW)<0.) n=-n; o=vec4(ferro(vO,vW,n,.30+.35*gn(vO*30.),max(vS.x*.75-.16,0.),vS.y),1.); }
