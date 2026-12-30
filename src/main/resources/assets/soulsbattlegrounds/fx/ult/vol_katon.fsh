#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Katon: a wall of painted fire in lobes, one shape (from forja/madara-remake by extrair-madara.js: change the page, not this file).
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
vec3 pinta(float h){ vec3 c=vec3(.50,.022,.012); c=mix(c,vec3(.84,.085,.012),ss(.09,.13,h)); c=mix(c,vec3(.95,.31,.015),ss(.29,.33,h)); c=mix(c,vec3(1.,.60,.02),ss(.46,.50,h)); c=mix(c,vec3(1.03,.80,.07),ss(.62,.66,h)); return mix(c,vec3(1.10,.98,.46),ss(.90,.94,h)); }
uniform vec4 uKa; uniform vec3 uBo,uDi,uDx,uDy; uniform float uKf;
float mar(vec3 p, bool cor, out float h, out float R){ h=0.; float ap=uKa.w; vec3 v=p-uBo; v.y-=3.4*ap*ap; R=length(v)+.001; float s=dot(v,uDi); float sp=max(s,0.); float r=.13+.05*min(sp,3.)+20.*pot(sp/37.5,1.18); vec2 a=vec2(dot(v,uDx),dot(v,uDy)); float L=length(a*vec2(1.,1.12)); vec2 u=a/r; float lu=length(u); u/=max(1.,lu*.8);
 { float lo=max(L-r*1.62,R-uKa.y*1.36-.4); if(!cor&&lo>.5+.12*r) return lo; }
 float l=log(1.+R*.34)*2.5-uKa.x*3.1; vec3 g=vec3(u*(1.7+.7*ss(8.,30.,sp)),l*.95); float w=gn(g*.6+3.)*.9; g+=w*vec3(.5,.35,.3); float n1=abs(gn(g))*2.6, n2=abs(gn(g*2.3+vec3(w,0.,5.)))*2.4, n3=cor?gn(vec3(u*8.5,l*3.1)+n1*1.3)+.5*ss(4.,16.,sp)*gn(vec3(u*19.,l*6.5)+n2):0.;
 float gr=ss(.3,5.,sp); float dis=((n1-.42)*.40+(n2-.35)*.15)*gr; float d=L-r*(.90+dis);
 float F=uKa.y*(1.+.20*(n1-.5)*ss(2.,14.,uKa.y)+.05*(n2-.4)); float k=r*.35; float f=R-F; float q=clamp(.5+.5*(f-d)/k,0.,1.); d=mix(d,f,q)+k*q*(1.-q);
 d=max(d,(uKa.z-R)*.8+(.5-n1)*r*.7*ss(0.,2.,uKa.z)); d+=ap*r*(1.85-(1.05*min(n1,1.1)+.40*min(n2,1.1))*(1.-ap*ap)); d=max(d,-s-.02);
 h=-.10+min(n1,1.05)*.60+n2*.30+n3*.36; h=mix(.98+n3*.3-.5*ss(.4,1.05,lu),h,ss(1.5,8.,sp)); h-=.50*ap*ss(1.2,.2,n1*(1.-ap)); return d; }
void main(){ vec3 rd; float cena=raio(rd); o=vec4(0.); vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, hh=b*b-c; if(hh<0.) return; hh=sqrt(hh); float t=max(-b-hh,0.), t1=min(-b+hh,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(t1<=t) return;
 float h,R,d=1.; bool ac=false; float dentro=mar(uCam,false,h,R)<.02?-1.:1.; if(dentro<0.) t=.6; t+=grao()*.05; float e=.02;
 for(int i=0;i<72;i++){ d=mar(uCam+rd*t,false,h,R)*dentro; e=.008+.0016*t+.002*R; if(d<e){ ac=true; break; } t+=max(d*.56,e*1.4); if(t>t1) break; } if(!ac) return;
 vec3 p=uCam+rd*t; float a1,a2; float ep=.03+.012*R; float d0=mar(p,true,h,R); vec3 n=normalize(vec3(mar(p+vec3(ep,0.,0.),false,a1,a2)-d0,mar(p+vec3(0.,ep,0.),false,a1,a2)-d0,mar(p+vec3(0.,0.,ep),false,a1,a2)-d0)); float fr=1.-max(dot(n*dentro,-rd),0.);
 float s=ss(1.5,8.,R); h-=s*(.34*ss(.60,.97,fr)+.16*ss(.0,-.9,n.y)); h+=uKf-.10*ss(14.,34.,R); if(dentro<0.) h-=.12; sai(pinta(clamp(h,.0,1.3)),0.); }
