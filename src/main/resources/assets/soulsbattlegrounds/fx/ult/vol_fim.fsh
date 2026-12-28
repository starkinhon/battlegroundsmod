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
uniform float uMuA,uAmbF;
uniform vec3 uMu; uniform float uTw; float dens(vec3 p, out float n){ float r=length(p.xz-uImp.xz), u=(uMu.x-r)/uMu.y; n=0.; if(u<-.35||u>1.5||p.y<-3.) return 0.; vec3 q=p*.0215+vec3(0.,-uTw*.13,uTw*.03); q+=(nz(q*.6+.2).rgb-.5)*.24; n=(nz(q).r-.5)*1.15+(nz(q*2.2+.4).g-.5)*.65+(nz(q*4.7+.7).b-.5)*.34; float un=u+n*.22; float ft=ss(-.1,.1,un)*(1.-ss(.5,1.15,un)); float h=uMu.z*(.35+.65*ss(0.,.5,un))*(.85+.95*n); return ft*ss(h,h*.5,p.y)*clamp(.5+1.7*n,0.,1.5); }
void ponto(vec3 p, float t, out float D, out vec3 C){ float n, m; float d=dens(p,n); D=0.; C=vec3(0.); float r=length(p.xz-uImp.xz); float ba=ss(uMu.x,uMu.x-20.,r)*ss(7.,0.,p.y)*ss(.46,.7,nz(p*.018+vec3(0.,-uTw*.03,uTw*.02)).r)*.02*uTw/(uTw+1.)*uAmbF; if(d<.004&&ba<.0004) return; float sh=dens(p+vec3(1.6,3.6,-1.4),m)+dens(p+vec3(3.2,7.6,-2.6),m)*.6; float lt=exp(-sh*1.25); float b=mix(.5,.78,ss(.28,.38,lt)); b=mix(b,1.,ss(.6,.72,lt)); vec3 c=mix(vec3(.36,.33,.30),vec3(.80,.75,.67),b); c=mix(c,vec3(.6,.55,.48),ba/(d*.4+ba)*.8); D=(d*.55*uMuA+ba)*ss(1.5,7.,t); C=c; }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
