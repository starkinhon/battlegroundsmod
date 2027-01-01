#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

in vec2 vQ;
in vec4 vI;
in float vA;
uniform vec3 uEsc, uCla, uLuz;
out vec4 fragColor;
float h3(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float vn(vec3 p){ vec3 i=floor(p), f=fract(p); f=f*f*(3.-2.*f); return mix(mix(mix(h3(i),h3(i+vec3(1,0,0)),f.x),mix(h3(i+vec3(0,1,0)),h3(i+vec3(1,1,0)),f.x),f.y),
 mix(mix(h3(i+vec3(0,0,1)),h3(i+vec3(1,0,1)),f.x),mix(h3(i+vec3(0,1,1)),h3(i+vec3(1,1,1)),f.x),f.y),f.z); }
float hf(float n){ return fract(sin(n*91.7+3.1)*4375.5); }

float ss(float a,float b,float x){ return smoothstep(a,b,x); }
void main(){
 float r=dot(vQ,vQ); if(r>1.) discard; float zz=sqrt(1.-r), u=vI.r, k3=vI.b*2.;
 vec3 N=vec3(vQ,zz), np=vec3(vQ*3.2,vI.g*37.)+vec3(0.,-u*.6,u*.5);
 float n=vn(np)*.55+vn(np*2.3+4.)*.30+vn(np*5.1+7.)*.15;
 float k=ss(0.,.42,(1.-r)*1.05+(n-.52)*2.1-.28-u*.55); if(k<.01) discard;
 float luz=clamp(.44+.5*dot(normalize(N+vec3((n-.5)*2.4,(n-.5)*1.7,0.)),normalize(vec3(.55,.62,.35))),0.,1.);
 float a=k*.86*ss(0.,.05,u)*(1.-ss(.62,1.,u))*vA; vec3 c; float som=1.;
 if(k3>.5&&k3<1.5){ float h=clamp((1.-r)*.9+(n-.5)*1.8-u*.9+.25,0.,1.3); c=mix(vec3(.16,.05,.03),vec3(.95,.20,.03),ss(.05,.4,h)); c=mix(c,vec3(1.25,.62,.12),ss(.35,.75,h));
  c=mix(c,vec3(1.7,1.35,.8),ss(.75,1.15,h)); som=mix(1.,.55,ss(.2,.9,h)); }
 else { c=mix(uEsc,uCla,luz); if(k3>1.5) c*=.34; c+=uLuz*luz*.3; }
 fragColor=vec4(c*a,a*som);
}
