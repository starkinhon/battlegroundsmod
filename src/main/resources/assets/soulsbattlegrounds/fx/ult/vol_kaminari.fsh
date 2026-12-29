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
uniform vec4 uAn; uniform vec4 uLz; uniform vec4 uRl[3]; uniform vec3 uNuvem0;
float forma(vec3 p, out float n){ vec3 v=p-vec3(0.,55.,0.); float r=length(v.xz); float g=uAn.z*(1.5-r*.012); float c=cos(g), s=sin(g); vec3 q=vec3(c*v.x-s*v.z,v.y,s*v.x+c*v.z)*.0165; q+=(nz(q*.8+.15).rgb-.5)*.3; float a=nz(q).r, b=nz(q*2.1+.35).g, e=nz(q*4.6+.7).b; n=1.-(abs(a-.5)*1.25+abs(b-.5)*.85+abs(e-.5)*.42)*1.45;
 float an=atan(v.z,v.x); float R=uAn.x*(1.+.13*sin(an*2.+1.+g)+.07*sin(an*5.-g*2.)); float h=7.6+2.2*sin(an*3.-.6+g*1.4); float sob=v.y>0.?1.1:1.42; float d=1.-length(vec2((r-R)/(9.4+3.*(a-.5)*4.),v.y*sob/h));
 // fiapos caindo pra dentro do olho, puxados pelo raio
 float fi=1.-length(vec2((r-R*.52)/6.,(v.y+3.)/3.4)); d=max(d,fi*.8-.35+(b-.5)*1.5); return d+(n-.62)*1.05-uAn.w; }
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); p-=uNuvem0; if(uAn.y<.01||abs(p.y-55.)>17.) return; float n; float f=forma(p,n); float d=ss(0.,.27,f); if(d<.004) return; float n2; float f2=forma(p+normalize(vec3(-p.x*.6,9.,-p.z*.6))*3.4,n2);
 float lu=clamp(.52-f2*.75+(p.y-55.)*.022+(n-.6)*.4,0.,1.); lu=mix(floor(lu*4.+.5)/4.,lu,.3); vec3 c=mix(vec3(.07,.055,.15),vec3(.68,.62,.88),lu*lu*(3.-2.*lu)*.92);
 vec3 l=uLz.xyz-p; float dl=dot(l,l); vec3 lm=vec3(0.,clamp(p.y,uLz.y,uLz.y+40.),0.)-p; dl=min(dl,dot(lm,lm)); c+=vec3(1.,.83,.4)*uLz.w*(.16+.95*lu)/(1.+dl*.009);
 for(int i=0;i<3;i++){ vec3 z=uRl[i].xyz-p; c+=vec3(.86,.78,1.)*uRl[i].w*exp(-dot(z,z)*.010)*(.25+.8*n)*.8; }
 C=c; D=d*uAn.y*.75*ss(1.2,7.,t); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
