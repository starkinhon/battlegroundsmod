#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Shigaraki's scream: walls of squeezed air one behind the other, dragging the dust, raymarched (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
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
uniform float uGr,uPe; uniform vec3 uSobe; void fatia(float o,float d,float a,float b,inout float t0,inout float t1){ d=abs(d)<1e-5?1e-5:d; float u=(a-o)/d, v=(b-o)/d; t0=max(t0,min(u,v)); t1=min(t1,max(u,v)); }
void recorta(vec3 rd, inout float t0, inout float t1){ float l=min(uGr*34.+2.,48.); fatia(uCam.y,rd.y,1.4-l*.55,1.8+l*.55,t0,t1); fatia(uCam.z,rd.z,.4,l,t0,t1); fatia(uCam.x,rd.x,-1.-l*.55,1.+l*.55,t0,t1); }
// cada frente é uma parede de ar espremido: dura na cara, esfiapada atrás; a primeira arrasta a poeira do chão
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); vec3 v=p-vec3(0.,1.62,.32); float r=length(v); vec3 d=v/r; vec2 ph=normalize(d.xy+1e-5); float an=acos(clamp(d.z,-1.,1.)); if(an>.62) return; float bo=gn(vec3(d.xy*7.,uGr*1.6)); float a=ss(.56,.40,an+bo*.07); if(a<.01) return; float som=0., cl=0.;
 for(int i=0;i<6;i++){ float fi=float(i), R=34.*(uGr-fi*.215-.03*mod(fi*fi,3.)); if(R<=.2||R>47.||(i>0&&fi*.215>1.25)) continue; float th=.17+R*.032, u=(r-R)/th; if(u>1.2||u<-3.2) continue; float f=u>0.?exp(-u*u*12.):exp(-u*u*1.3); float n=gn(vec3(ph*(2.6+fi*.4)+fi*3.7,an*3.4-uGr*2.6+fi*5.))*.72+gn(vec3(ph*7.5+fi*9.,an*5.-uGr*4.))*.55; float k=ss(-.12,.40,n+.42*exp(-u*u*3.)-.14*max(-u,0.)); float w=f*k*(1.-R/47.)*(i==0?1.:.62)/th; som+=w; cl+=w*(.5+n); }
 float yy=0., R0=34.*uGr, al=.5+R0*.055, u=(r-R0)/(1.+R0*.09); if(R0<47.&&u<1.&&u>-3.&&(yy=dot(p-vec3(0.,1.62,.32),uSobe)+uPe)<al*1.6&&yy>-1.5){ float n=gn(vec3(p.xz*.55,p.y*.8-uGr*2.))*.8+gn(p*1.5)*.4; float g=(u>0.?exp(-u*u*6.):exp(-u*u*.5))*ss(al,al*.2,yy-n*al*.5)*ss(-.35,.3,n)*(1.-R0/47.)*1.3*ss(1.,5.,r); if(g>.003){ float s=floor(ss(-.4,.6,n+.3*yy/al)*3.+.5)/3.; vec3 q=mix(vec3(.56,.50,.44),vec3(.86,.80,.72),s); float A=som*1.5; C=(mix(vec3(.66,.74,.82),vec3(1.02,1.03,1.05),ss(.35,.8,cl/max(som,.001)))*A+q*g)/(A+g); D=(A+g)*a*ss(.4,2.5,t); return; } }
 D=som*1.5*a*ss(.4,2.5,t); C=mix(vec3(.66,.74,.82),vec3(1.02,1.03,1.05),ss(.35,.8,cl/max(som,.001))); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 recorta(rd,t0,t1); if(t1<=t0) return; float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 float gz=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))), Lz=t1-t0; for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float sz=(float(i)+gz)/float(uPassos); t=t0+Lz*pot(sz,1.7); dt=Lz*1.7*pot(sz,.7)/float(uPassos); float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
