#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 noite(vec3 c){ return c*mix(vec3(1.),vec3(.40,.52,.80),(1.-uDia)*.85); }
float fh(float n){ return fract(sin(n*91.7+13.3)*4375.85); }
float floco(vec2 p,float s){ float r=length(p); if(r>1.02) return r-1.; float a=atan(p.y,p.x); a=abs(mod(a+.5235988,1.0471976)-.5235988); vec2 q=r*vec2(cos(a),sin(a)); float d=max(q.y-.017*(1.25-q.x),q.x-1.); float e=.098; float b0=floor(q.x/e);
 for(int i=-3;i<=0;i++){ float k=b0+float(i), x=k*e; if(k<1.5||x>.97) continue; float L=min((.10+.34*x*(1.-x)*2.4)*(.62+.6*fh(k+s)),x*.80); vec2 v=vec2(q.x-x,q.y); float al=dot(v,vec2(.5,.866)), pe=abs(dot(v,vec2(.866,-.5))); d=min(d,max(pe-.0105*(1.3-al/L),al-L)); float yk=max(floor(q.y/.034+.5),1.)*.034, tl=.060*(1.-yk/(L*.866))*(.5+.8*fh(k*3.+yk*91.+s)); if(yk<L*.80){ float xx=v.x-yk*.577; d=min(d,max(abs(q.y-yk)-.0052,abs(xx)-tl)); } }
 float hx=dot(q,vec2(.866,.5)); d=min(d,abs(hx-.105)-.010); d=min(d,abs(hx-.168)-.006); d=min(d,hx-.045); return d; }
uniform vec4 uGeA[8],uGeB[8],uGeC[8];
float geaM(vec2 p,int i){ vec4 A=uGeA[i],B=uGeB[i]; if(A.w<.003) return 0.; vec2 v=p-A.xy; float d; if(B.z>.01){ float s=dot(v,B.xy), l=abs(v.x*B.y-v.y*B.x); d=max(l-1.0-2.7*clamp(s/B.z,0.,1.),max(s-A.z,-s-.3)); } else d=length(v)-A.z; if(d>3.) return 0.; float n=(texture(uN3,vec3(p*.085,.2)).r-.5)*2.6+(texture(uN3,vec3(p*.31,.6)).g-.5)*1.5+(texture(uN3,vec3(p*1.1,.8)).b-.5)*.8; return ss(.10,-.16,d+n*ss(.3,4.,A.z))*A.w; }
uniform sampler2D uCena,uProf; uniform mat4 uIP,uIV; uniform vec4 uCorpo[8]; uniform vec2 uLonge; uniform int uCorpos; uniform float uQts; uniform vec4 uOnde,uRis; uniform vec2 uRisF; out vec4 o;
vec3 lugar(ivec2 p, float z){ vec4 a=uIP*vec4((vec2(p)+.5)/vec2(textureSize(uProf,0))*2.-1.,z*2.-1.,1.); return (uIV*vec4(a.xyz/a.w,1.)).xyz; }
vec3 face(ivec2 p, vec3 w, float z){ ivec2 T=textureSize(uProf,0)-1; float a=texelFetch(uProf,max(p-ivec2(1,0),ivec2(0)),0).r, b=texelFetch(uProf,min(p+ivec2(1,0),T),0).r, c=texelFetch(uProf,max(p-ivec2(0,1),ivec2(0)),0).r, d=texelFetch(uProf,min(p+ivec2(0,1),T),0).r;
 vec3 x=abs(a-z)<abs(b-z)?w-lugar(p-ivec2(1,0),a):lugar(p+ivec2(1,0),b)-w; vec3 y=abs(c-z)<abs(d-z)?w-lugar(p-ivec2(0,1),c):lugar(p+ivec2(0,1),d)-w; vec3 n=normalize(cross(x,y)); if(dot(n,w-uCam)>0.) n=-n; vec3 q=abs(n); if(q.x>.96) n=vec3(sign(n.x),0.,0.); else if(q.y>.96) n=vec3(0.,sign(n.y),0.); else if(q.z>.96) n=vec3(0.,0.,sign(n.z)); return n; }
void main(){ ivec2 px=ivec2(gl_FragCoord.xy); float z=texelFetch(uProf,px,0).r; if(z>=1.) discard; vec3 vW=lugar(px,z); if(length(vW.xz-uOnde.xy)>uOnde.z||abs(vW.y-uOnde.w)>14.) discard;
 vec3 vN=face(px,vW,z), an=abs(vN); for(int i=0;i<uCorpos;i++){ vec3 q=vW-uCorpo[i].xyz; if(q.y>-.02&&q.y<uCorpo[i].w+.45&&length(q.xz)<.95&&!(q.y<.06&&vN.y>.9)) discard; }
 bool bloco=max(an.x,max(an.y,an.z))>.97; float gea=0., gel=0., gpx=length(vW-uCam)*2.*uIP[1][1]/float(textureSize(uProf,0).y)/max(abs(dot(normalize(vW-uCam),vN)),.12); vec3 gp=bloco?(floor((vW+vN*.004)*16.-vN*.5)+.5)/16.:vW;
 for(int i=0;i<int(uQts+.5);i++){ vec4 C=uGeC[i]; float m=ss(C.w+2.2,C.w+1.1,vW.y)*ss(C.z-1.6,C.z-.8,vW.y); if(m<.004) continue; m*=geaM(gp.xz,i); if(m<.004) continue; gea=max(gea,m); float R=uGeB[i].w; if(R>.01&&vN.y>.97){ vec2 v=(vW.xz-uGeA[i].xy)/R; float p=gpx/R; if(length(v)<1.){ float f=floco(v,C.x); gel=max(gel,ss(p*.8,-p*.8,f-.002)*m*ss(1.02,.98,length(v)*R/max(uGeA[i].z,.01))*C.y*(R>5.?mix(.25,1.,ss(.12,.42,length(v))):1.)); } } }
 float ri=0., rl=0.; if(uRisF.x>.003&&vN.y>.5){ vec2 v=vW.xz-uRis.xy; float r=length(v); if(abs(r-uRis.z)<.9&&abs(vW.y-uOnde.w)<3.){ float k=fract(atan(v.x,-v.y)/6.2831853), w=(r-uRis.z)/.31+gn(vec3(v/uRis.z*7.,1.))*.22; rl=ss(.26,.10,abs(w)); ri=ss(uRis.w,uRis.w-.015,k)*(rl+exp(-abs(w)*4.2)*.55*(.5+exp(-max(uRis.w-k,0.)*14.)*step(uRis.w,.999)))*uRisF.x*ss(.9,.6,abs(r-uRis.z)); } }
 if(gea<.004&&ri<.004) discard; vec3 cen=texelFetch(uCena,px,0).rgb; float luz=mix(.22,1.,uDia), face=vN.y>.5?1.:an.z>.5?.8:.64, k=0.; vec3 c=vec3(0.);
 if(gea>.004){ vec3 t=clamp(cen/luz,0.,1.); float n1=texture(uN3,gp*.21+.1).g-.5, n2=texture(uN3,gp*.55+.4).r-.5, n3=texture(uN3,gp*.95+.7).b-.5; float sa=ss(.055,.0,abs(n1+n2*.35))+ss(.05,.0,abs(n2+n3*.4))*.6; float lu=dot(t,vec3(.3,.55,.15)); vec3 f=mix(vec3(.24,.42,.62),vec3(.44,.61,.78),clamp(.45+n1*1.6+n3*.9+lu*.5,0.,1.)); f=mix(f,vec3(.66,.80,.92),clamp(sa,0.,1.)*.55); f=mix(f,vec3(1.),gel); k=gea*mix(vN.y>.5?.90:.62+.6*n2,1.,gel); if(!bloco){ f=vec3(.52,.72,.90)*(.50+.75*lu); face=1.; k=gea*.9; }
  c=noite(f*face); if(uLuz>.003){ vec3 L=uBola-gp; float d=max(length(L)-uBr*.7,.5), nl=dot(vN,normalize(L)), q=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(q>.8) q=.8+.4*(1.-exp(-(q-.8)/.4)); q*=max(nl,0.)*.85+.15*ss(-.6,.4,nl); c+=mix(f,vec3(dot(f,vec3(.3,.55,.15))),.74)*uCorL*q*2.1*luz+uCorL*q*.055; }
  if(bloco&&gea>.1){ vec3 g=floor(vW*16.-vN*.5); float h=h1(g+11.); if(h>.972) c+=vec3(.75,.92,1.)*pot(max(sin(h*7000.+dot(normalize(vW-uCam),vec3(31.,17.,23.))+uT*1.7),0.),10.)*gea*.9; c+=vec3(.05,.12,.17)*gel*(1.-uDia); } }
 k=clamp(k,0.,1.)*ss(uLonge.y,uLonge.x,length(vW.xz-uCam.xz)); vec3 l=mix(vec3(.45,.80,1.05),vec3(1.05,1.12,1.18),rl); ri=min(ri,1.); o=vec4(mix(c*k,l,ri),max(k,ri)); gl_FragDepth=z-1e-6; }
