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
uniform float uQs,uRg,uTd,uPo; void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); vec3 v=(p-uImp)*uQs; float r=length(v.xz), h=max(v.y,0.); if(h>92.||r>uRg*1.9) return; float a=atan(v.z,v.x); vec3 q=vec3(v.x*.022,v.y*.026-uTd*.16,v.z*.022); q+=(nz(q*.6+.2).rgb-.5)*.34; vec4 w=nz(q); float n=w.r*.55+nz(q*2.3+.4).g*.3+nz(q*4.9+.7).b*.15;
 float su=min(1.,uTd/2.6), H=88.*(1.-pot(1.-su,2.)); float gi=a*5.+h*.11-uTd*1.5+(w.g-.5)*5.; float fio=pot(.5+.5*cos(gi),1.6); float ra=7.+uRg*.22*(1.-exp(-h*.03))+uTd*.5; float co=1.2-abs(r-ra)/(3.8+h*.04)-(1.-fio)*1.9-3.*ss(H*.72,H,h);
 float sa=1.-max(0.,abs(r-uRg*.86)-uRg*.2)/(uRg*.2)-h/(3.+8.*w.b+uTd*.8); float g=max(co*1.15,sa)+(n-.5)*2.1-.12-uPo; float d=ss(0.,.34,g)*mix(.15,.09,ss(20.,60.,h)); if(d<.0008) return; float lu=clamp((n-.36)*2.4+h*.006+.1,0.,1.); lu=mix(floor(lu*4.+.5)/4.,lu,.35);
 vec3 c=mix(mix(vec3(.24,.1,.32),vec3(.97,.68,.82),lu),mix(vec3(.3,.23,.24),vec3(.9,.8,.74),lu),ss(1.2,4.,uTd)); c+=uCorL*uLuz*.3*ss(uRg,0.,r); C=c; D=d*uQs*ss(1.5,7.,t); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
