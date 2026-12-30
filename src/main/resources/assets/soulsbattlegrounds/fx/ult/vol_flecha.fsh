#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The burst: an egg of fire standing up, painted with the same bands (from forja/sukuna-remake by extrair-mod.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso; uniform int uPassos; in vec2 vT; out vec4 o;

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float raio(out vec3 rd){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; if(z>=1.) return 1e4; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); return length((uIV*vec4(v.xyz/v.w,1.)).xyz-uCam); }
float grao(){ return fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); }
void sai(vec3 acc, float T){ o=vec4(mix(acc,vec3(dot(acc,vec3(.3,.55,.15))),uCinza),1.-T); }
vec3 pinta(float h){ vec3 c=vec3(.27,.014,.016); c=mix(c,vec3(.80,.085,.018),ss(.09,.13,h)); c=mix(c,vec3(.98,.36,.03),ss(.29,.33,h)); c=mix(c,vec3(1.04,.70,.12),ss(.52,.56,h)); return mix(c,vec3(1.16,1.04,.70),ss(.80,.84,h)); }
uniform vec4 uOv,uOt;
float ovo(vec3 p, out float n1, out float n2){ vec3 q=p-uOv.xyz; float R=uOt.x,H=uOt.y,y=q.y/H, tk=uOv.w; float af=1.+.34*max(y-.25,0.)+.10*max(.2-y,0.); vec3 e=vec3(q.x*af/R,(q.y-H*.40)/(H*.60),q.z*af/R); float L=length(e); { float ra_=uOt.z, bo=.36+.4*ra_; if(L-1.>bo+.15){ n1=n2=0.; return L-1.-bo; } } vec3 g=q/R; vec3 f=vec3(g.x*1.9,g.y*.85-tk*1.15,g.z*1.9); n1=gn(f)*.66+gn(f*2.1+3.)*.36; f=vec3(g.x*5.2,g.y*1.7-tk*2.5,g.z*5.2); n2=gn(f+n1*1.1)*.75+gn(f*2.1+n1*1.6+5.)*.42; float ra=uOt.z; float d=L-1.-n1*(.20+.25*ra)-n2*(.09+.17*ra)*(.5+.7*clamp(y,0.,1.)); d+=ra*(.35+1.5*ra)*(.55-.35*y*(1.-.6*ra)+n1*(.9+1.6*ra)+n2*ra)+ra*ra*.5*max(0.,.6-y); float fi=clamp(ra*2.-1.,0.,1.); return mix(d+ra*ra*(.75*max(0.,1.-L)+1.3*ra*ra)+fi*fi*1.6,1.6,ss(.8,1.,ra))/(1.+2.6*ra*ra); }
void main(){ vec3 rd; float cena=raio(rd); o=vec4(0.); vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; if(h<0.) return; h=sqrt(h); float t=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(t1<=t) return; float mr=min(uOt.x,uOt.y*.6), n1,n2,d=1.; bool ac=false; t+=grao()*mr*.02;
 float lado=ovo(uCam,n1,n2)<.012?-1.:1.; if(lado<0.) t=0.; for(int i=0;i<52;i++){ d=ovo(uCam+rd*t,n1,n2)*lado; if(d<(lado<0.?-.012:.012)){ ac=true; break; } t+=max(d*mr*.62,mr*.012); if(t>t1) break; } if(!ac) return;
 vec3 p=uCam+rd*t; float a1,a2; vec2 e=vec2(mr*.03,0.); float d0=ovo(p,n1,n2); vec3 n=normalize(vec3(ovo(p+e.xyy,a1,a2)-d0,ovo(p+e.yxy,a1,a2)-d0,ovo(p+e.yyx,a1,a2)-d0)); float fr=1.-max(dot(n*lado,-rd),0.); float y=(p.y-uOv.y)/uOt.y;
 float f3=gn(vec3((p-uOv.xyz)/uOt.x*vec3(2.6,1.5,2.6)-vec3(0.,uOv.w*1.7,0.)+7.)); float k=uOt.w+n1*.62+n2*.62-.16*y; k-=.42*ss(.55,.92,fr); k=mix(k,min(k,.22+.2*n2),ss(.24,.34,f3)*.9); k=max(k,ss(.35,.8,uOt.z)*(.14+.52*(1.-fr)+.34*n2-.30*ss(.55,1.,uOt.z))); if(lado<0.) k-=.16; sai(pinta(clamp(k,.02,1.2)),0.); }
