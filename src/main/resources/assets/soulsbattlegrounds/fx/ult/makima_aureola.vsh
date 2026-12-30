#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The gut halo that comes out of her head (manga: the fight with the Gun Devil) (from forja/makima-remake by extrair-makima.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT,uNoite,uLuz,uAlc; uniform vec3 uCam,uAmb,uBola,uCorL; const float uDark=0.; const vec3 LUAR=vec3(.25,.31,.50);
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){ float br=dot(base,vec3(.3,.55,.15)); base=mix(base,vec3(br),.35*uNoite); vec3 c=base*face*ao*uAmb;
 if(uLuz>.003){ vec3 L=uBola-wp; float d=max(length(L),.5), nl=dot(n,normalize(L)), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6); f/=1.+f*.8; c+=mix(base,vec3(br),.74)*uCorL*f*(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*.95*ao; } return c; }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec3 SOL=vec3(-.6566,.6566,-.3707);
uniform mat4 uH; uniform float uSai,uGira,uRo,uAl; out vec3 vN,vW; out vec4 vG; const float LS=.62;
vec3 fio(float d,float s){ float x=clamp(d/LS,0.,1.), k=ss(.12,1.,x), a=6.28318*d+uGira; float r=uRo*k*(1.+.045*gn(vec3(cos(6.28318*s)*1.3,sin(6.28318*s)*1.3,3.))); float y=mix(-.16,uAl,ss(0.,.8,x))+.020*gn(vec3(cos(6.28318*s)*1.7,sin(6.28318*s)*1.7,9.))*k; return vec3(cos(a)*r,y,sin(a)*r); }
vec3 pele(float s,float an,out float pr){ float d=uSai*(1.+LS)-(1.-s); vec3 c=fio(d,s), t=normalize(fio(d+.004,s+.004)-fio(d-.004,s-.004)+1e-6); vec3 n=normalize(cross(t,vec3(.02,1.,.01))), b=cross(n,t); float w=6.28318*s; vec2 q=vec2(cos(w),sin(w));
 float g=gn(vec3(q*1.6,5.)), f=15.*s+.9*g, pi_=abs(sin(3.14159*f)); pr=1.-ss(.0,.34,pi_); float gr=.045*(1.+.30*gn(vec3(q*2.6,1.)))*(1.-.24*pr)*(1.+.10*sin(an*2.+s*31.)+.09*gn(vec3(q*9.,an*.8)))*(1.+.09*sin(w*3.-uT*4.));
 float ab=1.-ss(.90,1.,uSai), po=min(s,1.-s); gr*=mix(1.,sqrt(clamp(po/.035,0.,1.)),ab); gr*=1.+.35*(1.-ab)*exp(-po*po*2600.); return c+(n*cos(an)+b*sin(an))*gr; }
void main(){ float s=position.x, an=position.y*6.28318, pr,l; vec3 p=pele(s,an,pr), u=pele(s+.0025,an,l)-pele(s-.0025,an,l), w=pele(s,an+.12,l)-pele(s,an-.12,l); vec3 n=normalize(cross(w,u)+1e-7); vG=vec4(s,an,pr,0.); vN=normalize(mat3(uH)*n); vec4 q=uH*vec4(p,1.); vW=q.xyz; gl_Position=projectionMatrix*viewMatrix*q; }
