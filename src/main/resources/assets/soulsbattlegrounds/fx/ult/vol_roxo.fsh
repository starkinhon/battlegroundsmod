#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The raymarched volume of this attack (half size, then laid over the picture).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso; uniform int uPassos; in vec2 vT; out vec4 o;
vec4 nz(vec3 p){ return texture(uN3,p); }
uniform vec4 uB; uniform float uVoo,uFimV;
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); vec3 v=p-uImp; float a=dot(v,uEixo), at=dot(uB.xyz-uImp,uEixo); vec3 pe=v-uEixo*a; float q=length(pe); float tr=(at-a)/52.+uFimV; if(a<-1.||a>at+3.) return; vec3 fl=p-uEixo*uT*9.;
 float n=nz(p*.09-uEixo*uT*.9).r*.6+nz(fl*.23+.3).g*.4, n2=nz(fl*.55).b; float w=uB.w*(.75+1.5*(1.-exp(-tr*5.)))+.9*tr; float som=exp(-tr*2.4)*uVoo;
 float g=1.-q/w+(n-.5)*1.5+(n2-.5)*.5; float d=ss(.1,.4,g)*som*ss(at+1.,at-1.5,a); if(d>.002){ vec3 c=mix(vec3(.4,.1,.68),vec3(.72,.26,1.),ss(.12,.4,g)); c=mix(c,vec3(.95,.62,1.),ss(.62,.8,g)); c=mix(c,vec3(1.3,1.1,1.35),ss(.95,1.15,g)); float e=d*.2; C=c; D=e; }
 float R=min(uR,2.+max(a,0.)*.9), k=ss(0.,.12,tr)*ss(3.6,.9,tr)*step(1.,a); if(k>.01){ float bx=length(vec2(abs(dot(pe,vec3(uEixo.z,0.,-uEixo.x)))-R*(1.+.24*(1.-exp(-tr*1.6))),(p.y-1.-tr*3.2)*.8)); float m=nz(p*.045-vec3(0.,uT*.05,0.)).g*.6+nz(p*.12+.4).r*.4; float g2=(2.4+3.6*tr)*(.4+.6*ss(0.,14.,R))-bx+(m-.5)*7.; float e=ss(0.,1.6,g2)*k*.13; if(e>.0006){ vec3 c=mix(vec3(.27,.24,.3),vec3(.72,.66,.7),floor(ss(.3,.7,m+(p.y*.02))*3.+.5)/3.); c=mix(c,c*vec3(.8,.62,1.05),uDark); c+=vec3(.6,.2,.95)*exp(-tr*4.)*.8; C=(C*D+c*e)/(D+e); D+=e; } }
 D*=ss(1.2,5.,t); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
