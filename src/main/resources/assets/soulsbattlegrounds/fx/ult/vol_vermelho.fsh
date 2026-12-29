#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Gojo's Red, raymarched: the torn shell of the front, the wall of the tunnel boiling, the ring at the mouth and the dust thrown aside (forja/gojo-remake).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso; uniform int uPassos; in vec2 vT; out vec4 o;
vec4 nz(vec3 p){ return texture(uN3,p); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform vec4 uTi,uTb; // x frente, y raio cheio, z depois do fim, w semente | x tempo desde o tiro, y força, z velocidade
uniform float uPi[9],uAlcT;
void recorta(vec3 rd, inout float t0, inout float t1){ vec3 v=uCam-uImp, d=rd-uEixo*dot(rd,uEixo), m=v-uEixo*dot(v,uEixo); float Rb=uTi.y*2.05+1.6, a=dot(d,d), b=dot(m,d), c=dot(m,m)-Rb*Rb, h=b*b-a*c; if(a<1e-6) return; if(h<0.){ t1=t0-1.; return; } h=sqrt(h); t0=max(t0,(-b-h)/a); t1=min(t1,(-b+h)/a); }
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); vec3 v=p-uImp; float a=dot(v,uEixo), at=uTi.x; if(a<-3.||a>at+4.) return; vec3 pe=v-uEixo*a; float q=length(pe), Rm=uTi.y, R=min(Rm,.45+max(a,0.)*.55), tr=max(at-a,0.)/uTb.z+uTi.z, F=uTb.y; vec3 dr=pe/max(q,.01);
 // casca da frente: pressão, em arco, mais grossa no meio
 float viv=ss(.16,0.,uTi.z); float f=a+q*q/(R*1.25)-at, T=.5+R*.42; if(viv>.01&&q<R*1.25&&f<.12*T&&f>-2.4*T){ float n=gn(vec3(dr.xy*2.6+dr.z,q*2.2/Rm-uT*9.))*.8+gn(p*1.5/max(Rm*.45,.5)-uEixo*uT*22.)*.5; float s=ss(-T*(1.5+n),-T*.1,f)*ss(.12*T,-.06*T,f); float d=s*ss(-.28,.12,n+.3-(1.-s)*.7)*ss(1.25,.95,q/R)*viv; if(d>.004){ float k=s*.75+n*.5; vec3 c=mix(vec3(.45,0.,.04),vec3(1.,.07,.12),ss(.15,.4,k)); c=mix(c,vec3(1.15,.5,.52),ss(.62,.74,k)); c=mix(c,vec3(1.35,1.1,1.1),ss(.9,1.05,k)); D=d*2.6/R; C=c; } }
 // parede do túnel: o ar rasgado, some rápido em línguas
 float ti=tr/(.16+.2*F), w0=.16+.13*R; if(ti<1.&&a>.2&&abs(q-R*(1.+.22*ti))<.12*R+w0*2.){ float w=w0; vec3 z=vec3(dr.xy*3.2+dr.z*1.7,a*.34/max(Rm*.4,.6)); float n=gn(z*1.1-vec3(0.,0.,uT*5.))*.85+gn(z*2.7+3.)*.5; float e=(q-R*(1.+.22*ti+.1*n))/w; float d=exp(-e*e)*ss(ti*1.25-.38,ti*1.25-.16,n); if(d>.004){ float k=1.-ti+n*.4; vec3 c=mix(vec3(.38,0.,.03),vec3(.98,.06,.1),ss(.25,.5,k)); c=mix(c,vec3(1.1,.45,.46),ss(.95,1.1,k)); d*=1.7/max(R,.8); C=(C*D+c*d)/(D+d); D+=d; } }
 // estouro na boca: anel de pressão em volta do eixo
 float tb=uTb.x/(.26+.12*F); float e0=1.-pot(1.-tb,3.), rb=(1.1+3.4*F)*e0+.1; if(tb<1.&&abs(a)<2.5&&abs(q-rb)<rb*.18+.9*F+.4){ float e=e0, w=(.16+.3*F)*(1.-.5*tb); float n=gn(vec3(dr.xy*3.+dr.z,uTi.w+tb))*.9+gn(dr*8.+2.)*.45; vec2 g=vec2(q-rb*(1.+.14*n),(a-.7*e*F)*1.5)/w; float d=exp(-dot(g,g))*ss(tb*1.2-.45,tb*1.2-.2,n); if(d>.004){ float k=1.05-tb*.9+n*.35; vec3 c=mix(vec3(.45,0.,.04),vec3(1.,.08,.13),ss(.2,.45,k)); c=mix(c,vec3(1.2,.75,.75),ss(.85,1.,k)); d*=2.4/(.4+F); C=(C*D+c*d)/(D+d); D+=d; } }
 // poeira empurrada pra fora, rente ao chão, subindo devagar
 float k=ss(0.,.1,tr)*ss(1.5+1.2*F,.35,tr)*step(.6,a); float ip=clamp(a/uAlcT*8.,0.,7.999); int ii=int(ip); float pA=uPi[ii], pB=uPi[ii+1], pi_=mix(pA,pB,fract(ip)); if(k>.01&&min(pA,pB)>-900.){ float la=abs(dot(pe,vec3(uEixo.z,0.,-uEixo.x))), ab=R*(1.02+.75*(1.-exp(-tr*3.2))); float bx=length(vec2(la-ab,(p.y-pi_-R*.22-tr*1.1)*.85)); float al=(.35+.32*R)*(.6+.9*tr); if(bx<al+.7*(.55+.42*R)){ float es=max(Rm*.2,.42); float m=gn(p*.42/es+vec3(0.,-uT*.35,0.))*.7+gn(p*1.05/es+4.)*.45; float g=al-bx+m*(.55+.42*R); float d=ss(0.,.22+.12*R,g)*k; if(d>.004){ float s=floor(ss(-.35,.55,m+(p.y-pi_)*.12/max(R*.3,.5))*3.+.5)/3.; vec3 c=mix(vec3(.3,.25,.22),vec3(.74,.66,.58),s); c=mix(c,c*vec3(.75,.5,.52),uDark)+vec3(.8,.05,.06)*exp(-tr*11.)*.8; d*=1.15/max(R*.45,.7); C=(C*D+c*d)/(D+d); D+=d; } } }
 D*=ss(.5,2.2,t)*2.1*(1.-uTb.w); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 recorta(rd,t0,t1); if(t1<=t0) return; float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 float gz=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))), Lz=t1-t0; for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float sz=(float(i)+gz)/float(uPassos); t=t0+Lz*pot(sz,1.7); dt=Lz*1.7*pot(sz,.7)/float(uPassos); float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
