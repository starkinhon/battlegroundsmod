#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
const vec3 TINTA=vec3(.035,.032,.040), PAPEL=vec3(.96,.945,.90);
// luz da técnica: miolo branco, corpo dourado, beirada âmbar. l = 0 (beirada) a 1 (miolo)
vec3 ouro(float l){ return mix(mix(vec3(.86,.44,.08),vec3(1.22,.86,.30),ss(.0,.45,l)),vec3(1.62,1.52,1.22),ss(.5,1.,l)); }
float pixel(vec2 q){ ivec2 i=ivec2(floor(q)); if(i.y<0||i.y>6||i.x<0||i.x>12) return 0.; int r=6-i.y,b=0; if(i.x<5){ int a[7]=int[7](31,1,2,4,4,4,4); b=(a[r]>>(4-i.x))&1; } else if(i.x==6){ b=(r==1||r==5)?1:0; } else if(i.x>7){ int a[7]=int[7](14,17,1,6,1,17,14); b=(a[r]>>(12-i.x))&1; } return float(b); }
uniform vec4 uRg,uE,uJ; in vec2 vP; in vec3 vW; out vec4 o;
void main(){ float L=uRg.x,e=uRg.y,h=uRg.z,x=vP.x+L*.5,y=vP.y,u=x/L,ab=uE.x*1.06; float sd=uJ.z; vec2 q=vP/e;
 float g=gn(vec3(q.x*.10,q.y*.5,sd)),g2=gn(vec3(q.x*.36,q.y*1.4,sd+4.)),fi=gn(vec3(q.x*.05,q.y*5.5,sd+9.));
 float d=abs(y+g*e*.30)-e*(.50+.16*g+.10*g2); d=max(d,max(-x,x-min(ab,1.)*L));
 float seco=ss(.10,0.,ab-u)*step(ab,1.05); d+=e*seco*(.35+fi*.7);
 for(int k=0;k<=10;k++){ float fk=float(k)*.1; if(ab<fk+.001) break; float po=min((ab-fk)*14.,1.); po*=1.+.55*sin(3.14159*po)*(1.-po); float H=h*(k==0||k==10?1.:k==7?.86:k==5?.62:.44)*po, w=e*(k==0||k==10?.62:k==7?.66:.36); vec2 b=vec2(x-fk*L+y*.05*sin(float(k)*2.7+sd),y-H*.06*sin(float(k)*5.1+sd)); d=min(d,max(abs(b.x)-w*(.72+.34*g2+.2*(1.-abs(b.y)/H)),abs(b.y)-H*(1.+.07*fi))); }
 float s7=.7*L; vec2 c=vec2(x-s7,y); float r=length(c), an=atan(c.y,c.x), tr=uE.z;
 // borrão no ponto: dedos de tinta desiguais e respingos soltos
 float bo=max(tr*1.25-max(tr-.75,0.),0.); float dedo=gn(vec3(cos(an)*2.3,sin(an)*2.3,sd))*.9+.8*pot(max(gn(vec3(cos(an)*5.2,sin(an)*5.2,sd+2.)),0.),1.6); float db=r-h*(.34+.42*dedo)*bo; vec2 cg=floor(c/(h*.21)); vec2 of=vec2(h1(vec3(cg,sd)),h1(vec3(cg,sd+3.)))-.5; if(r<h*1.05*bo&&h1(vec3(cg,sd+5.))>.42) db=min(db,length(c-(cg+.5+of*.6)*h*.21)-h*.06*h1(vec3(cg,sd+7.))*bo); if(tr>.01) d=min(d,db);
 // a parte dos três: acende do ponto pra fora
 float luz=tr*ss(0.,.03,u-.7)*ss(.7+.36*tr,.68+.36*tr,u); float px=max(fwidth(y),fwidth(x))*.8+1e-4;
 float t=ss(px,-px,d), pap=ss(px,-px,d-e*.42)*(1.-t), ha=exp(-max(d,0.)/(h*.34));
 vec3 col=TINTA*(1.+1.2*fi*fi); float a=t; vec3 cp=PAPEL; a=max(a,pap*.92*(1.-luz)); col=mix(cp,col,t/max(a,.001));
 float mi=ss(0.,-e*.42,d); vec3 lz=ouro(.35+.65*mi); col=mix(col,lz,luz); vec3 som=ouro(.25)*ha*ha*.55*max(luz,.0);
 // o ponto: miolo aceso dentro do borrão
 float po=exp(-r*r/(h*h*.030))*tr; col=mix(col,ouro(1.),ss(.35,.75,po)); a=max(a,ss(.2,.6,po)); som+=ouro(.4)*exp(-r/(h*.42))*.55*tr;
 // cursor: aro de luz que corre a régua medindo
 float cu=length(vec2(x-uE.y*L,y))-e*1.25, an2=ss(px,-px,abs(cu)-e*.34)*step(.06,ab)*(1.-tr); if(uE.y>=0.){ col=mix(col,ouro(.9),an2); a=max(a,an2); som+=ouro(.3)*exp(-abs(cu)/(e*1.3))*.5*(1.-tr)*step(.06,ab); }
 // o "7:3"
 if(uJ.w>.001){ float z=uJ.w*(.6+.4*tr)*(1.+.5*sin(3.14159*tr)*(1.-tr)); vec2 f=c-vec2(0.,uJ.x*(uRg.z+uJ.w*5.)); float ca=cos(uRg.w),sa=sin(uRg.w); f=mat2(ca,sa,-sa,ca)*f; if(!gl_FrontFacing) f.x=-f.x; f=(f-vec2(0.,h*1.32*(1.-uJ.x)-uJ.x*z*3.5))/z+vec2(6.5,0.); float n=pixel(f)*step(.02,tr), bd=0.; for(int i=-1;i<=1;i++) for(int j=-1;j<=1;j++) bd=max(bd,pixel(f+vec2(i,j))); bd*=step(.02,tr); vec3 cn=f.x>7.?ouro(.62):PAPEL; col=mix(col,mix(TINTA,cn,n),bd); a=max(a,bd); som*=1.-bd; }
 float lim=ss(uE.w*1.3-.3,uE.w*1.3,gn(vec3(q*.22,sd+3.))*.5+.5+.001); if(uE.w<=0.) lim=1.; a*=lim; som*=1.-uE.w; if(a+som.r<.004) discard; col*=mix(1.,.86,(1.-uDia)); o=vec4(col*a+som,a); }
