#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uT,uBr,uLuz,uAlc; uniform vec3 uCam,uBola,uCorL; uniform sampler3D uN3; uniform int uCapa;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
vec3 en(float h,float p){ vec3 a=mix(vec3(.01,.12,.62),vec3(.42,.0,.02),p), b=mix(vec3(.02,.55,1.15),vec3(1.05,.015,.035),p), c=mix(vec3(.12,1.02,1.38),vec3(1.50,.09,.07),p), d=mix(vec3(1.25,1.75,1.85),vec3(1.85,.92,.66),p); vec3 k=mix(a,b,ss(0.,.34,h)); k=mix(k,c,ss(.30,.62,h)); return mix(k,d,ss(.68,1.05,h)); }
vec3 tin(float p){ return mix(vec3(.004,.010,.030),vec3(.026,.002,.006),p); }
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
float fim(vec3 w, vec3 e){ return 1.-smoothstep(.55,.95,abs(dot(normalize(w-uCam),normalize(e)))); } // olhado de ponta o clarão vira um disco: some
float meio(vec3 n, vec3 w, vec3 e){ vec3 rd=normalize(w-uCam), q=rd-e*dot(rd,e), m=normalize(n-e*dot(n,e)+1e-5); return abs(dot(m,q/max(length(q),1e-4))); }
in vec3 vN,vW,vE; in vec2 vU; flat in vec4 vI; flat in vec2 vJ; out vec4 o; void main(){ if(uCapa==2&&gl_FrontFacing) discard; float q=vI.x, mo=vI.y, s=vI.z, u=vU.x, nv=meio(vN,vW,normalize(vE)); vec2 c=vec2(cos(vU.y),sin(vU.y)); float so=vJ.x;
if(uCapa==2){
 float k=pot(nv,3.)*(1.-mo)*(1.-mo)*mix(.50*(1.-.5*u),.42*(1.-u)*(1.-.6*u)+.10,so)*(1.+1.2*exp(-q*14.))*ss(0.,.13,u)*fim(vW,vE); o=vec4(en(.12+.38*nv*nv,vJ.y)*k,k*.35); return;
} else {
 float n=gn(vec3(c*1.7,u*5.+s))*.65+gn(vec3(c*4.6,u*13.+s*1.7))*.40; float cor=n*.75+.72-mo*1.65-u*mo*.35; if(cor<0.) discard; float bd=ss(.16,.0,cor)*ss(.0,.12,mo);
if(uCapa==1){
 float f=gn(vec3(c*3.4,u*2.4+s*2.))*.8+gn(vec3(c*9.,u*6.+s))*.5+(1.-nv)*.62-.34+.30*so*0.; if(so>.5) discard; if(f<0.) discard; float al=ss(0.,.10,f)*.95; float fi=ss(.09,.015,f); o=vec4(mix(tin(vJ.y),en(.50,vJ.y)*.9,fi*.8)*al,al);
} else {
 if(so<.5){ float h=.26+.52*nv*nv+n*.30+.40*exp(-q*14.)-.34*mo+.10*(1.-u); float al=mix(.75,1.,nv); o=vec4(en(max(h,.05),vJ.y)*al,al); return; }
 float ve=abs(gn(vec3(c*1.15,u*3.4+s))+.35*gn(vec3(c*3.6,u*9.+s))), v2=abs(gn(vec3(c*2.6,u*6.+s*2.3))); float pu=.55+.45*sin(u*16.-q*26.+s), ac=ss(1.,.45,u)*(1.-.75*mo)*(1.+1.6*exp(-q*7.)); float f1=min(fwidth(ve),.2), f2=min(fwidth(v2),.2); float w=ss(.085+f1,.0,ve)*min(1.,.05/f1)*ac*(.65+.55*pu)+ss(.05+f2,.0,v2)*min(1.,.03/f2)*.55*ac; float ba=ss(.22,.0,u)*(1.-mo)*.75; float l=dot(vN,normalize(vec3(-.55,.75,-.3)))*.5+.5; vec3 k=tin(vJ.y)*(1.+2.2*l); k+=mix(vec3(.05,.10,.17),vec3(.17,.03,.04),vJ.y)*ss(.55,.95,l); k=mix(k,en(.30+.75*min(w,1.),vJ.y),clamp(w*1.15,0.,1.)); k+=en(.35,vJ.y)*pot(1.-nv,2.6)*.75*(1.-.6*mo); k=mix(k,en(.62+.4*nv,vJ.y),clamp(ba+n*.3*ss(.0,.2,ba),0.,1.)); k=mix(k,en(.75,vJ.y),bd); o=vec4(k,1.);
}
}
 }
