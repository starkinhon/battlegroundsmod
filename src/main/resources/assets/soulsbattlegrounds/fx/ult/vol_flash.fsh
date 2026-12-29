#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Gojo's Blue into Black Flash: the dust ring the waves push out, the strip the throw tears and the puff where it ends (forja/gojo-remake).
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
uniform vec4 uAn,uFa,uPl; uniform vec3 uOr,uCai; uniform vec2 uAr; // uAn: tempo do soco, raio, altura, força | uFa: frente z, tempo do arremesso, tempo do baque, z do baque
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); vec3 w0=p; p-=uOr; p=vec3(dot(p.xz,uPl.xy),p.y,dot(p.xz,uPl.zw)); vec3 ce=vec3(0.0,0.,2.4);
 vec3 v=p-ce; float q=length(v.xz); if(uAn.w>.01){ float al=uAn.z, e=(q-uAn.y)/(.7+uAn.y*.3); if(abs(e)<1.7&&p.y<al*2.2&&p.y>-3.){ vec3 dr=vec3(v.x,0.,v.z)/max(q,.01); float n=gn(dr*(2.2+uAn.y*.18)+vec3(0.,p.y*.35-uAn.x*.9,uAn.x*.3))*.8+gn(p*.9-vec3(0.,uAn.x*2.,0.)+dr*uAn.x*2.)*.45; float yy=(p.y-al*.35)/(al*.75); float g=1.-e*e-yy*yy*max(sign(yy),.25)+n*.95; float d=ss(.1,.55,g)*uAn.w*(.22+.78*ss(-3.5,1.5,v.z)); if(d>.004){ float s=floor(ss(-.4,.6,n+yy*.35)*3.+.5)/3.; vec3 c=mix(vec3(.24,.19,.18),vec3(.66,.57,.51),s); c+=uCorL*uLuz*.34*exp(-q*.22)*ss(1.4,-.4,e); D=d*1.05/(.6+uAn.y*.16); C=c; } } }
 if(uFa.x>0.&&p.z>4.&&p.z<uFa.x+1.){ float tr=max(uFa.y-(-log(max(1.-(p.z-uAr.x)/uAr.y,.05))/.0943)*.05,0.); float k=ss(0.,.08,tr)*ss(1.7,.5,tr)*ss(4.,8.,p.z); float la=abs(p.x), ab=.8+1.5*(1.-exp(-tr*3.)); float n=gn(vec3(p.x*.5,p.y*.5-tr*.8,p.z*.32))*.75+gn(p*1.1+3.)*.4; float g=1.05-length(vec2((la-ab)/(.7+.8*tr),(p.y-.3-tr*.9)/(.55+.8*tr)))+n*.9; float d=ss(0.,.45,g)*k; if(d>.004){ float s=floor(ss(-.4,.6,n)*3.+.5)/3.; vec3 c=mix(vec3(.33,.28,.24),vec3(.76,.69,.61),s); D=max(D,d*.85); C=mix(C,c,.8); } }
 if(uFa.z>0.){ vec3 b=w0-uCai; float R=1.2+3.2*(1.-exp(-uFa.z*3.5)), r=length(b*vec3(1.,1.4,.8)); if(r<R*1.6){ float n=gn(b*.8/max(R*.4,.5)-vec3(0.,uFa.z*.7,0.))*.8+gn(b*1.7)*.4; float g=1.-r/R+n*.55, d=ss(.02,.4,g)*ss(1.6,.3,uFa.z); if(d>.004){ float s=floor(ss(-.4,.6,n+b.y*.15)*3.+.5)/3.; C=mix(vec3(.33,.28,.24),vec3(.78,.7,.62),s); D=max(D,d*1.1); } } } }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
  float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
  for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break;  float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
