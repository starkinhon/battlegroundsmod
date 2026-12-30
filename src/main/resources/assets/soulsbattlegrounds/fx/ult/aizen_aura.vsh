#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The aura he lets go: four mantles, each its own shape (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform vec4 uA; uniform float uAy; out vec4 vQ; out vec3 vN,vW,vD; flat out float vI; float tigela(float r){ return 9.*pot(clamp(r/22.,0.,1.15),2.4)*uA.w; }
vec3 ar(float u,float v,int i){ float e=uA.x, I=float(i), g=uA.y, a=u*6.28318; vec2 d=vec2(cos(a),sin(a)); float sub=uA.z*uA.z; vec3 p; if(i==3){ float li=.86+.20*gn(vec3(d*2.1,e*.5)), r=mix(1.8,24.5*li,pot(v,.85))*g; float ln=.55+.75*abs(gn(vec3(d*5.3,e*1.1+4.)))*1.6; float cr=ss(.62,1.,v); p=vec3(0.,tigela(r)+.25+.5*sin(v*3.1)+cr*cr*7.5*ln*g+sub*3.*v,0.); float k=a+.30*v+.10*gn(vec3(d*3.,v*2.-e)); r-=cr*cr*1.8; p.xz=vec2(cos(k),sin(k))*r; return p; }
 float R=i==0?1.15:i==1?4.3:9., H=i==0?6.2:i==1?38.:22.; float lg=.52+.62*abs(gn(vec3(d*(i==1?1.9:2.7),e*.9+I*7.)))*1.7+.12*sin(e*11.+I*2.); H*=lg*g*(1.+.25*sub); float y=v*H; float pf=.70+.75*exp(-v*9.)+.38*sin(3.14159*min(v*1.35,1.)); pf*=mix(1.,.58,ss(.45,1.,v)); float r=R*pf*(.35+.65*g); r*=1.+.34*gn(vec3(d*1.5,y*.13-e*2.0+I*5.))+.15*gn(vec3(d*3.3,y*.30-e*3.2+I*3.)); float k=a+(i==1?.55:-.4)*v+.22*gn(vec3(d*1.3,y*.10-e*1.3+I)); p=vec3(cos(k)*r,y+tigela(r)+.05+sub*(i==0?1.5:7.)*(.3+v),sin(k)*r); p.xz+=vec2(gn(vec3(1.,I*3.,y*.07-e*.8)),gn(vec3(8.,I*3.,y*.07-e*.8)))*v*R*.55; return p; }
void main(){ int i=int(position.z+.5); vec3 p=ar(position.x,position.y,i), a=ar(position.x+.004,position.y,i)-p, b=ar(position.x,min(position.y+.02,1.),i)-p; if(position.y>.985) b=p-ar(position.x,position.y-.02,i); vN=normalize(cross(b,a)+1e-6); float an=position.x*6.28318; vD=vec3(cos(an),sin(an),position.y); vI=position.z; vQ=vec4(p.y,length(p.xz),uA.x,uA.z); p.y+=uAy; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
