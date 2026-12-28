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
uniform float uCol2;
uniform float uRp,uTb,uNv; void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); vec3 v=p-uImp; float L=length(v), r=L/uRp; if(r>1.25||p.y<-21.) return; vec3 di=v/max(L,.1); vec3 u=v*.0115-di*uTb*.17*(1.-uNv*.6); u+=(nz(u*.5+.3).rgb-.5)*.3; float n=nz(u).r*.55+nz(u*2.2+.4).g*.3+nz(u*4.9+.7).b*.15; float veia=1.-abs(nz(u*1.5+.15).a-.5)*3.;
 float fo=mix(.7,.45,uNv); float s=ss(fo-.16,fo+.12,r+(n-.5)*.75)*ss(1.04,.9,r+(n-.5)*.42); float fio=ss(.62,.82,n+veia*.1)*ss(.12,.35,r)*(1.-r)*.5; float d=(s+fio)*mix(.11,.05,uNv);
 // coluna subindo da cratera
 float ho=length(v.xz), w=(9.+uRp*.05)*(1.+.35*exp(-max(v.y,0.)*.07)+.3*ss(40.,95.,v.y)); vec3 cu=vec3(v.x*.03,v.y*.016-uTb*.75,v.z*.03); float cn=nz(cu).r*.6+nz(cu*2.4+.4).g*.4; float cg=1.-ho/w+(cn-.5)*1.5; float cd=ss(0.,.3,cg)*ss(uRp*1.02,uRp*.7,v.y)*uCol2*.2;
 float dt=d+cd; if(dt<.0005) return; float cal=clamp((1.15-uTb*.42)+(n-.5)*1.6-r*.35+veia*.12,0.,1.4);
 vec3 c=mix(vec3(.36,.03,.34),vec3(.88,.17,.68),ss(.05,.4,cal)); c=mix(c,vec3(1.05,.5,.5),ss(.45,.75,cal)); c=mix(c,vec3(1.25,1.,.95),ss(.95,1.2,cal)); vec3 nb=mix(vec3(.5,.24,.5),vec3(1.,.78,.7),clamp((n-.34)*2.6+p.y*.004,0.,1.)); c=mix(c,nb,uNv);
 vec3 cc=mix(vec3(.95,.25,.62),vec3(1.4,1.12,1.),ss(.15,.75,cg+(cn-.5)*.5)); cc=mix(cc,vec3(.9,.5,.55),uNv); C=(c*d+cc*cd)/dt; D=dt*ss(3.,20.,t); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
