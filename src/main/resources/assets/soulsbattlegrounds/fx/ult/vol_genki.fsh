#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Genki Dama going off, raymarched.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform float uTb,uRd,uEro,uQuente,uSobe,uPo,uPoR,uPoA; uniform int uPassos; in vec2 vT; out vec4 o;
vec4 nz(vec3 p){ return texture(uN3,p); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 float RM=uR*2.35; vec3 oc=uCam-uImp; float b=dot(oc,rd), c=dot(oc,oc)-RM*RM, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.){ t1=min(t1,(uCam.y-(uImp.y-uR*.5))/-rd.y); } if(t1<=t0) return;
 float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 for(int i=0;i<96;i++){ if(i>=uPassos||T<.03) break; vec3 p=(uCam+rd*t-uImp)/uR; t+=dt; float rho=length(p.xz);
  // fogo
  float D=0.; vec3 C=vec3(0.); vec3 q=p; q.y-=uSobe*(.25+.5*max(p.y,0.)); float lar=1.-.16*uSobe*max(p.y,0.); float corpo=uRd-length(vec3(q.x/lar,q.y*.92,q.z/lar));
  if(corpo>-.62&&uEro<1.3){ vec3 w=vec3(p.x,p.y*.62-uTb*.13,p.z); vec4 g=nz(w*.105+vec3(.63,.41,.08)); vec3 k=w+(g.rgb-.5)*.6; float n=nz(k*.17).r*.52+nz(k*.41+.3).g*.31+nz(k*.95).b*.17; float amp=(.95+.75*clamp(p.y,0.,1.))*(1.+.9*ss(.35,1.2,uEro)); float f=corpo+(n-.5)*amp-uEro*(.5+.9*(n<.5?1.:.55)); D=ss(0.,.13,f);
   if(D>.002){ float cal=clamp(f*.95+(n-.5)*.9+uQuente,0.,1.4); float ve=pot(1.-abs(nz(k*.23+.6).b-.5)*2.,16.); C=mix(vec3(.045,.19,.66),vec3(.1,.42,1.),ss(.1,.26,cal)); C=mix(C,vec3(.24,.66,1.),ss(.36,.5,cal)); C=mix(C,vec3(.66,.95,1.),ss(.68,.8,cal)); C=mix(C,vec3(1.25,1.4,1.45),ss(.98,1.15,cal)); C+=vec3(.4,.85,1.)*ve*.75*(1.-ss(.9,1.4,uEro)); C=mix(C,C*.55+vec3(.3,.55,.78),ss(.45,1.15,uEro)*.8); C*=1.-.35*ss(.2,-.35,p.y)*(1.-uQuente); D*=mix(5.5,3.2,ss(.3,1.1,uEro)); } }
  // poeira
  if(uPoA>.004&&p.y<.7){ float n=nz(vec3(p.x,p.y*1.2-uTb*.03,p.z)*.21+vec3(p.xz*-uPoR*.02,0.).xzy).g*.6+nz(p*.55+.4).r*.4; float cx=length(vec2((rho-uPoR)*(rho>uPoR?1.25:.62),max(p.y,0.)*1.75)); float f=uPo-cx+(n-.5)*.5-(1.-uPoA)*.36; float e=ss(0.,.14,f)*uPoA*5.*ss(1.,11.,t); if(e>.003){ float al=ss(.0,.42,p.y+(n-.5)*.5); vec3 pc=mix(vec3(.36,.33,.31),vec3(.74,.7,.64),floor(al*3.+.5)/3.); pc*=mix(vec3(1.),vec3(.26,.38,.66),uDark); pc+=uCorL*uLuz*.2*exp(-max(rho-uRd,0.)*1.8); C=(C*D+pc*e)/(D+e); D+=e; } }
  if(D>.002){ float al=1.-exp(-D*dt/uR*2.6); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); }
