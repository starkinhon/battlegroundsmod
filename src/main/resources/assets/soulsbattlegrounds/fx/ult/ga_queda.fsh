#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam; uniform float uDia; uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec4 FORA=vec4(2.,2.,2.,1.); const vec3 SOL=vec3(-.52,.74,-.42);
uniform float uLm; vec3 noite(){ return uLm*mix(vec3(1.),vec3(.34,.41,.62),(1.-uDia)); }
vec3 rampa(float x){ x=clamp(x,0.,1.); vec3 a=vec3(.200,.112,.060),b=vec3(.490,.318,.165),c=vec3(.875,.675,.395),d=vec3(1.04,.915,.665); return x<.34?mix(a,b,ss(0.,.34,x)):x<.70?mix(b,c,ss(.34,.70,x)):mix(c,d,ss(.70,1.,x)); }
vec3 areia(vec3 m, vec3 N, vec3 vi, float occ, float fino, float be, float perto){
 float g=h1(floor(m*66.)+.5), s=gn(vec3(m.x*2.3,m.y*.62,m.z*2.3)), s2=gn(vec3(m.x*6.,m.y*1.5,m.z*6.)+4.); float cq=length(fwidth(m)), mi=ss(.16,.08,cq); vec3 b=mi>0.?vec3(gn(m*7.),gn(m*7.+9.),gn(m*7.+17.))*.30*mi:vec3(0.); b+=vec3(s2,-.3*s2,s)*.22+(vec3(g,fract(g*7.3),fract(g*13.7))-.5)*.55*perto;
 vec3 n=normalize(N+b); float d=dot(n,SOL)*.5+.5, x=d*.98+s*.12+s2*.07-.02; x*=mix(.36,1.,occ); vec3 c=rampa(x);
 c=mix(c,c*vec3(.72,.62,.50),ss(.25,.75,s2)*.42); c*=1.-step(g,.07)*.30*perto; c=mix(c,vec3(1.03,.94,.74),step(.955,g)*.40*perto*occ);
 float tr=fino*(.45+.55*max(dot(-vi,SOL),0.)); c*=mix(.50,1.,ss(.02,.42,abs(dot(N,vi)))); c+=vec3(.62,.34,.10)*tr*(.6+.4*s); c=mix(c,vec3(1.04,.90,.62),ss(.16,.0,be)*.38*occ);
 if(cq<.10){ vec3 q=floor(m*24.); float h=h1(q+31.); if(h>.972){ vec3 r=normalize(vec3(h1(q+3.),h1(q+5.),h1(q+7.))*2.-1.+N*.8); float e=pot(max(dot(r,normalize(vi+SOL)),0.),26.); vec3 f=fract(m*24.)-.5; c+=vec3(1.5,1.18,.62)*e*2.2*ss(.42,.12,length(f))*occ*ss(.10,.02,cq); } }
 return c*noite(); }
in vec3 vW,vN,vM; in vec4 vX; in vec2 vQ; out vec4 o;
uniform float uAl; void main(){ vec3 fw=fwidth(vM); float cp=fw.x+fw.y+fw.z, perto=ss(.30,.02,cp), le=exp2(-floor(log2(max(cp*20.,.12)))); float n=gn(vec3(vM.x*1.7,vM.y*.42,vM.z*1.7))*.95+gn(vec3(vM.x*5.2,vM.y*.95,vM.z*5.2)+3.)*.62; float d=vX.x+n*.62; if(d<.01) discard; float g=h1(floor(vM*vec3(30.,17.,30.)*le)); float a=ss(0.,.85,d); a=mix(a*.82,step(1.-a*.92,g),perto*.72); if(a<.01) discard; vec3 c=rampa(.60+.26*n+.22*(g-.4)*perto+.18*vX.y)*vec3(1.02,.98,.92); c=mix(c*.72,c,vX.z)*noite(); a*=uAl*ss(.25,1.2,length(uCam-vW)); o=vec4(c*a,a); }
