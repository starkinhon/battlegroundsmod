#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uT;   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.10,.15,h)); k=mix(k,c,ss(.29,.34,h)); k=mix(k,d,ss(.52,.58,h)); return mix(k,e,ss(.80,.88,h)); }
vec3 tinta(int q,float h){ if(q==1) return cinco(vec3(.01,.03,.20),vec3(.02,.14,.62),vec3(.05,.42,1.),vec3(.45,.84,1.06),vec3(1.05,1.12,1.16),h); if(q==2) return cinco(vec3(.42,.16,.01),vec3(.92,.48,.02),vec3(1.04,.78,.14),vec3(1.08,.97,.52),vec3(1.16,1.14,.98),h); if(q==3) return cinco(vec3(.10,.016,.012),vec3(.50,.07,.012),vec3(.98,.33,.02),vec3(1.06,.72,.15),vec3(1.16,1.08,.78),h); if(q==4) return cinco(vec3(.05,.02,.28),vec3(.12,.10,.82),vec3(.70,.08,.80),vec3(1.02,.38,.92),vec3(1.14,.98,1.14),h); if(q==5) return cinco(vec3(.42,.34,.70),vec3(.66,.62,.94),vec3(.84,.88,1.02),vec3(.97,.96,1.04),vec3(1.10,1.08,1.12),h); if(q==6) return cinco(vec3(.03,.08,.34),vec3(.10,.26,.70),vec3(.30,.60,1.),vec3(.66,.88,1.06),vec3(1.08,1.13,1.16),h); return cinco(vec3(.030,.008,.065),vec3(.15,.035,.34),vec3(.42,.15,.84),vec3(.78,.54,1.02),vec3(1.09,1.0,1.14),h); }
vec3 pinta(float h){ return tinta(uPal,h); }
uniform vec4 uB,uLa[9]; uniform float uQb,uSob,uTam,uCal; in vec3 vL,vW,vN; flat in vec3 vS; flat in float vF; out vec4 o;
void main(){ float H=uB.y, w=uB.w; bool ta=vF>3.5; vec2 u=ta?vL.xz:vec2(vF<1.5?vL.x:vL.z,vL.y); float lado=w-abs(u.x);
 // as paredes sobem com o topo rasgado em labareda; a tampa fecha das beiradas pro meio
 float n0=gn(vec3(u.x*1.9,uT*1.6,vF*7.))*.7+gn(vec3(u.x*5.,uT*2.6,vF*7.+3.))*.35, topo=uSob*(H+1.)-(ta?0.:u.y)+n0*.9*(1.-uSob*.6)-.4; if(!ta&&uSob<1.&&topo<0.) discard; if(ta){ float d=max(abs(u.x),abs(u.y)), a=w*(1.-uTam)+gn(vec3(u*1.7,uT*2.))*.35*w*(1.-uTam); if(d<a) discard; topo=(d-a)*1.2; lado=w-d; }
 // corpo: breu com correntes de reiatsu subindo por dentro
 vec3 g=vec3(u*vec2(.95,.40)/max(w*.6,.5),vF*3.+uT*.12); g.y-=uT*.42; float w1=gn(g*1.3)*.8; float c1=abs(gn(g*2.2+w1))*2.4, c2=abs(gn(g*5.1-w1+4.))*2.4; float h=.02+.15*(gn(g*1.1+9.)+.5); h+=.46*ss(.20,.03,c1)*ss(-.35,.45,gn(g*.8+2.)); h+=.16*ss(.16,.03,c2)*ss(.55,.1,c1);
 // quinas acesas, grossura que respira
 float gr=.055+.05*(gn(vec3(u.y*1.1-uT*1.3,vF,uT*.4))+.4)+.02*w; float e=ta?lado:min(lado,uSob<1.?topo*.5:H-u.y); h=max(h,.95*ss(gr,gr*.35,e)); h=max(h,.46*ss(gr*3.2,gr*.8,e));
 // onde a lança entrou a parede racha em luz
 for(int i=0;i<9;i++){ float q=uLa[i].w; if(q<=0.) continue; vec3 d=vL-uLa[i].xyz; float r=length(d); vec3 a=d/max(r,.01); float ra=gn(a*3.1+float(i)*5.)*.8+gn(a*7.3+float(i))*.5; float li=abs(ra)*r*1.1; h=max(h,(1.-.45*ss(.0,1.2,q))*ss(.09,.015,li)*ss(1.5*min(q*9.,1.)*w,.2,r)); h=max(h,ss(.34,.12,r+ra*.12)*exp(-q*2.)); }
 h+=uCal; if(uQb>0.){ float bq=ss(.0,.5,uQb), b=gn(vL*2.1+vS.x*20.)+.5; float co=uQb*(.55+.4*vS.x)-.05; if(b<co) discard; h=max(h,ss(.16,.02,b-co)*.92*(1.-ss(.8,1.8,uQb))); if(vS.y>1.5) h=max(h,.66*(1.-bq)); }
 if(!gl_FrontFacing&&uQb<=0.) h=h*.7+.05; o=vec4(pinta(clamp(h,.0,1.1)),1.); }
