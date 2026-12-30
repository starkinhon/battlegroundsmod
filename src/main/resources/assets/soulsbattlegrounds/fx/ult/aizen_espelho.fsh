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
uniform sampler2D uIm; uniform mat4 uFoto; uniform float uQb,uRa; in vec3 vR,vW,vN; flat in vec3 vS; in float vB; flat in vec2 vP; out vec4 o;
void main(){ float px=fwidth(vB), d=length(vP-vec2(0.,.35)); float ch=ss(uRa*2.6,uRa*2.6-.5,d); if(uQb<=0.&&ch<.01) discard; vec3 N=normalize(vN), V=normalize(uCam-vW); if(dot(N,V)<0.) N=-N; vec4 r=uFoto*vec4(vR,1.); vec2 u=r.xy/r.w*.5+.5;
 // cada caco entorta a imagem do jeito dele
 vec2 t=vec2(h1(vec3(vS.x*13.,2.,5.)),h1(vec3(vS.x*29.,8.,1.)))-.5; u+=t*(.012*ch+.05*ss(0.,.5,uQb)); vec3 im=texture(uIm,clamp(u,.001,.999)).rgb; vec3 re=reflect(-V,N); vec3 ceu=mix(mix(vec3(.30,.34,.30),vec3(.80,.90,1.02),ss(-.1,.15,re.y)),vec3(.42,.60,.98),ss(.2,.9,re.y)); ceu=mix(ceu,ceu*.16,(1.-uDia)); float fr=pot(1.-abs(dot(N,V)),3.);
 vec3 c=mix(im,ceu,clamp(fr*.8+.30*ss(.1,.8,uQb)+.1,0.,.72)); float sol=pot(max(dot(re,normalize(vec3(-.45,.75,-.3))),0.),26.); c+=vec3(1.,.97,1.05)*sol*.75*ss(0.,.05,uQb); c+=vec3(.75,.68,1.)*(1.-ss(.0,.16,abs(fract(vB*.0+dot(vR,vec3(.6,.9,.3))*1.1+vS.x)-.5)))*.16*ss(0.,.1,uQb);
 float bo=vS.y>1.5?1.:ss(1.-max(px*1.5,.014),1.-px*.3,vB)*(.30+.70*ss(-.2,.75,dot(normalize(vR.xz+vec2(.01)),vec2(cos(vS.x*40.),sin(vS.x*40.)))+.2*sin(vR.y*9.+vS.x*20.))); c=mix(c,vec3(1.08,1.04,1.16),bo*(uQb>0.?.8:.9)*ch); c=mix(c,vec3(.26,.20,.42),ss(.93,.96,vB)*(1.-bo)*.5*ch*(1.-ss(0.,.2,uQb))); o=vec4(c,1.); }
