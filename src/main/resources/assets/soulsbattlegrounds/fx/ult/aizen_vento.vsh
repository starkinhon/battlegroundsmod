#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The air it opens on both sides, torn into locks (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform float uK; out vec4 vQ; out vec3 vN,vW; flat out float vI;
const vec4 FA[6]=vec4[6](vec4(1.,3.1,.0,1.),vec4(-1.,2.6,.03,1.),vec4(1.,1.5,.07,1.),vec4(-1.,1.85,.055,1.),vec4(1.,1.05,.01,-1.),vec4(-1.,.85,.03,-1.));
vec3 ar(float u,float v,int i,out float a,out float s){ vec4 f=FA[i]; float tras=f.w<0.?1.:0., I=float(i), L=mix(37.,23.,tras); s=u*L; a=uK-f.z-s/mix(72.0,50.,tras); float q=max(a,0.), g=1.-exp(-q*5.5), pt=ss(0.,3.5,s)*ss(L,L*.70,s); float R=f.y*(.25+.95*g)*pt*(1.+.38*gn(vec3(s*.17,I*3.7,q*.6))); float th=v*(1.5+1.25*g+.35*gn(vec3(s*.23,I*5.1+2.,q))); float x0=mix(.7,.45,tras)+(1.6+f.y*1.1)*(1.-exp(-q*2.6));
 vec3 p=vec3(f.x*(x0+R*(1.-cos(th))),.15+R*1.15*sin(th*.86)+q*.5*v,s-3.4*v*g-5.*q*v*v); p.y=max(p.y,.06+.1*v); p+=vec3(gn(vec3(s*.30-q*4.,v*2.,I*7.)),gn(vec3(s*.30-q*4.,v*2.,I*7.+4.)),0.)*.42*v*R; p.z*=-f.w; p.x+=tras*(-2.6-.05*s); return p+vec3(0.,0.,1.62); }
void main(){ int i=int(position.z+.5); float a,s,b,c; vec3 p=ar(position.x,position.y,i,a,s), px=ar(position.x+.01,position.y,i,b,c)-p, pv=ar(position.x,position.y+.03,i,b,c)-p; vN=normalize(cross(px,pv)+1e-5); vQ=vec4(s,position.y,a,0.); vI=position.z; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); if(a<=0.) gl_Position=vec4(2.,2.,2.,1.); }
