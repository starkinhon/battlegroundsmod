#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The little dust that runs along the ground when the lightning bursts.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso; uniform int uPassos; in vec2 vT; out vec4 o;
vec4 nz(vec3 p){ return texture(uN3,p); }
float eoo(float x){ x=1.-clamp(x,0.,1.); return 1.-x*x*x; }
uniform float uTb; uniform vec3 uImp0;
void ponto(vec3 w, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); float tb=uTb; vec3 p=w-uImp0; if(p.y<-4.||p.y>16.) return; float rho=length(p.xz);
 float fr=9.+50.*eoo(tb/1.4), pa=ss(.12,.4,tb)*(1.-ss(.8,2.1,tb)); if(pa<.01||abs(rho-fr)>17.) return; vec3 k=vec3(p.x,p.y-tb*2.4,p.z)*.0125; k+=(nz(k*.7+.2).rgb-.5)*.34; float a=nz(k).r, b=nz(k*2.2+.3).g, e=nz(k*4.9+.6).b; float bo=1.-(abs(a-.5)*1.3+abs(b-.5)*.95+abs(e-.5)*.45)*1.5;
 float x=(rho-fr)/(rho>fr?3.:11.), h=(p.y-3.)/(3.2+2.*b), g=1.-length(vec2(x,max(h,0.)))+(bo-.62)*1.3-(1.-pa)*.9, q=ss(0.,.2,g)*.17*pa; if(q<.002) return;
 C=mix(vec3(.45,.36,.38),vec3(.96,.88,.76),floor(clamp(.4+(bo-.5)*1.3+h*.3,0.,1.)*3.+.5)/3.)+vec3(.9,.7,.25)*exp(-tb*2.6); D=q*ss(1.5,8.,t); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
