#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Their tails with a drop at the tip (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
in vec3 aP; in vec2 aD; uniform vec4 uA; uniform float uPis; uniform vec3 uPe; out vec3 vN,vW; out float vU; vec3 cu(float u,float i,float sg){ float ab=ss(.35,1.,uA.x); float a=i<.5?-.30:i<1.5?-.72:-1.12, L=i<.5?2.55:i<1.5?2.5:2.35, c=i<.5?1.15:i<1.5?.95:.8; vec3 b=vec3(cos(a),sin(a),0.)*L*.58; float w=u*c*1.5*ab; float g=a-.25+w*1.45+.12*sin(uA.y*.6+i*2.+u*3.); vec2 d=vec2(0.); float s=0.; for(int j=0;j<6;j++){ float t=u*(float(j)+.5)/6.; float q=a-.55+t*1.9+.14*sin(uA.y*.5-t*3.+i*2.); d+=vec2(cos(q),sin(q))*u/6.*c; } vec3 p=b*ab+vec3(d*ab,0.); p.z=.30+.18*sin(u*3.+i+uA.y*.4)*u; float ph=uA.y-(i<.5?.55:1.1)-.5*u; float fl=.24*sin(ph)*uA.x; float r=mix(1.35,i<.5?.46:.56,ss(0.,1.,uA.x))+fl; float C=cos(r), S=sin(r); p=vec3(p.x*C-p.z*S*.0,p.y,p.z+p.x*S); p.z*=-1.; p.x=p.x*sg+sg*.07; return p; }
void main(){ float u=aP.x, i=aD.x, sg=aD.y; vec3 p=cu(u,i,sg), t=normalize(cu(u+.02,i,sg)-cu(u-.02,i,sg)+1e-5); vec3 x=normalize(cross(vec3(.1,.2,1.),t)), y=cross(t,x); float go=ss(.86,.95,u)*sqrt(max(1.-pot((u-.945)/.055,2.),0.)); float w=(.05*(1.-.62*u)*(1.-ss(.90,.93,u))+.085*go)*ss(.2,.8,uA.x)*(1.-ss(.0,.9,uA.z)); vec3 n=x*cos(aP.y)+y*sin(aP.y); vN=n; vU=u; vec3 q=uPe+vec3(0.,1.38,-.17)+p+n*w; q.y=max(q.y,uPis+.05); vW=q; gl_Position=projectionMatrix*viewMatrix*vec4(q,1.); }
