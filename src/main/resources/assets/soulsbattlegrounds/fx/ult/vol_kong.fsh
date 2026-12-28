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
uniform vec2 uRumo; uniform vec3 uPe; vec3 deita(vec3 p){ p-=uPe; return vec3(dot(p.xz,vec2(uRumo.y,-uRumo.x)),p.y,dot(p.xz,uRumo)); } uniform float uTd,uJz; void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); p=deita(p); vec3 v=p-vec3(0.,1.2,uJz); float z=v.z, L=78.*(1.-exp(-uTd*2.7)); if(z<-9.||z>L+8.) return; float r=length(v.xy), h=max(p.y,0.); float R=3.6+max(z,0.)*.3+uTd*2.6; vec3 q=vec3(v.xy*.06,z*.017-uTd*.42); q+=(nz(q*.7+.2).rgb-.5)*.3; float n=nz(q).r*.55+nz(q*2.3+.4).g*.3+nz(q*4.8+.7).b*.15; float oc=ss(0.,.5,uTd-.06)*.3; float g=1.-abs(r-R*oc)/(R*(.62-.25*oc))-ss(L*.7,L+6.,z)*1.3-ss(4.,-8.,z)*1.2-h*.012+(n-.5)*3.1+.1-1.9*ss(.6,3.6,uTd); float de=ss(0.,.3,g)*.2; if(de<.0008) return;
 float lu=clamp((n-.36)*2.6+h*.02,0.,1.); lu=mix(floor(lu*4.+.5)/4.,lu,.35); vec3 c=mix(vec3(.46,.37,.28),vec3(.96,.9,.8),lu); float hk=ss(.62,.42,n+.12*r/R)*exp(-uTd*2.6); c=mix(c,mix(vec3(.02,0.,.01),vec3(.9,.09,.06),ss(.52,.6,n)),hk); C=c; D=de*ss(1.5,7.,t); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
