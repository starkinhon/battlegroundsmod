#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The storm he hides in: a floor of cloud that gathers turning, lights up inside and opens with the stomp.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso; uniform int uPassos; in vec2 vT; out vec4 o;
vec4 nz(vec3 p){ return texture(uN3,p); }
uniform vec4 uTe,uG,uMi; uniform vec4 uRl[3]; uniform vec3 uFu; uniform float uBo; uniform vec3 uNuvem0;
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); p=(p-uNuvem0)*.5; vec3 cam=(uCam-uNuvem0)*.5; vec2 q=p.xz; float r=length(q); float a=uTe.y*exp(-r/46.); q=mat2(cos(a),-sin(a),sin(a),cos(a))*q; vec3 w=vec3(q.x,p.y*1.25,q.y)*1.3;
 float n=nz(w*.0105+vec3(uT*.006,0.,.2)).r*.55+nz(w*.031+vec3(0.,-uT*.02,uT*.012)).g*.30+nz(w*.083+vec3(uT*.03,.3,0.)).b*.15;
 float b=41.+(nz(vec3(q*.016,.7)).b-.5)*22.; float fc=length(p.xz-uFu.xy); b-=uBo*exp(-pot(max(fc-uFu.z*.9,0.)/15.,2.)); float h=ss(b,b+9.,p.y)*ss(92.,60.,p.y+(n-.5)*30.);
 float lim=mix(.86,.42,uTe.x)+max(0.,r-40.)*.0022*(1.6-uTe.x); D=ss(lim,lim+.13,n)*h;
 // ele fura o teto na subida; o pisão abre tudo
 float fu=length(p.xz-uFu.xy)+(n-.5)*8.; D*=ss(uFu.z*.55,uFu.z+.5,fu); float ab=r+(n-.5)*26.; D*=ss(uTe.z-3.,uTe.z+9.,ab); float beira=exp(-pot((ab-uTe.z-7.)/9.,2.))*step(.5,uTe.z);
 if(D<.002) return;
 vec3 di=normalize(uG.xyz-cam), v=p-uG.xyz; float f=dot(v,di), ra=length(v-f*di); float na=ss(40.,16.,ra)*uG.w, tr=ss(-1.,7.,f); D*=mix(1.,mix(.05,1.,tr),na);
 if(uMi.w>.01){ vec3 m=normalize(uMi.xyz*.5-cam); vec3 k=p-cam; float e=dot(k,m); D*=1.-uMi.w*ss(.30,.13,length(k-e*m)/max(e,1.)); }
 float cl=.5+.5*clamp((nz((w+vec3(-5.,9.,-4.))*.031+vec3(0.,-uT*.02,uT*.012)).g-nz(w*.031+vec3(0.,-uT*.02,uT*.012)).g)*-5.,-1.,1.); cl=mix(floor(cl*4.+.5)/4.,cl,.5); float al=ss(40.,80.,p.y);
 C=mix(vec3(.040,.045,.10),vec3(.17,.19,.34),cl*.65+al*.35); C+=vec3(1.,.86,.62)*uTe.w*(.25+.6*cl)+vec3(1.,.95,.84)*beira*.5*(.4+.6*cl);
 float ri=abs(nz(w*.019+vec3(.1,0.,.6)).a-.5+(nz(w*.07).r-.5)*.22); float racha=ss(.055,.015,ri)*ss(.38,.58,nz(w*.008+.3).b)*.9;
 for(int i=0;i<3;i++){ vec3 L=p-uRl[i].xyz; float d=length(L*vec3(1.,1.25,1.)); vec3 g=mix(vec3(.08,.34,1.15),vec3(.16,.80,1.05),exp(-d/22.)); C+=g*uRl[i].w*exp(-d/25.)*(.22+.70*cl)*mix(1.,mix(.04,1.,tr),na); C+=vec3(.55,.95,1.2)*racha*max(uRl[i].w-.3,0.)*exp(-d/62.)*mix(1.,mix(.0,1.,tr),na); }
 D*=.13; }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
