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
in vec3 vD,vW; in float vE; flat in vec4 vI; out vec4 o; void main(){ if(uCapa==2&&gl_FrontFacing) discard; vec3 d=normalize(vD), rd=normalize(vW-uCam); float nv=abs(dot(d,rd)), q=vI.x, mo=vI.y, s=vI.z, p=vI.w;
if(uCapa==2){
 float k=pot(nv,3.2)*(1.-mo)*(1.-mo)*(.40+.45*exp(-q*16.)); o=vec4(en(.08+.40*nv*nv,p)*k,k*.38);
} else if(uCapa==1){
 float n=gn(d*5.+s)*.7+gn(d*11.+s*2.)*.45; float f=n+.80*(1.-nv)+.20*vE-.44-mo*.85; if(f<0.) discard; float al=ss(0.,.10,f)*.94*(1.-ss(.75,1.,mo)); o=vec4(mix(tin(p),en(.52,p),ss(.12,.02,f)*.85)*al,al);
} else {
 float n=gn(d*3.+s-vec3(0.,q*2.,0.))*.7+gn(d*7.+s)*.4; float c=n+.80-mo*1.7; if(c<0.) discard; float h=.30+.30*nv+.36*n+.40*exp(-q*16.)-.22*mo+.35*ss(.22,.02,c); o=vec4(en(max(h,.05),p),1.)*mix(.8,1.,nv);
}
 }
