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
uniform vec4 uPc; uniform vec4 uPx; in vec3 vW; out vec4 o; void main(){ vec2 q=(floor(vW.xz*16.)+.5)/16.-uPc.xy; float r=length(q)/uPc.z, an=atan(q.y,q.x); float n=gn(vec3(q*(1.1/uPc.z)*2.,uPx.x*9.))*.42+gn(vec3(q*2.6,uPx.x*5.+3.))*.16; float be=uPc.w*(1.02+n)-r*(1.+.0*an); if(be<0.) discard; vec3 c;
 if(uPx.y<.5){ float k=h1(vec3(floor(vW.xz*16.),uPx.x)); c=mix(vec3(.40,.010,.022),vec3(.58,.022,.032),step(.55,gn(vec3(q*2.4,2.))+.5+.2*(k-.5))); c=mix(c,vec3(.70,.05,.055),step(.93,k)*.7); c*=mix(1.,.72,ss(.07,.0,be)); c=ilumina(c,vW,vec3(0.,1.,0.),1.,1.,2.); vec3 V=normalize(uCam-vW), H=normalize(SOL+V); c+=vec3(.9,.7,.66)*pot(max(H.y+.05*(k-.5),0.),60.)*.35*(1.-uNoite*.8); }
 else { float rr=r*uPc.z+n*.5; float f=fract(rr*1.35+uPx.z), an2=ss(.16,.0,abs(f-.5)-.02); c=vec3(.010,.006,.009); vec3 an3=mix(vec3(.34,.012,.022),vec3(.92,.62,.16),uPx.w); c=mix(c,an3,an2*ss(.02,.22,be)*(.30+.55*uPx.w)*(.6+.5*gn(vec3(q*4.,uT*.4)))); c=mix(c,vec3(.44,.016,.028),ss(.10,.0,be)); }
 o=vec4(c,1.); }
