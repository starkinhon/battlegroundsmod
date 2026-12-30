#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The spears that run the box through (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
in vec4 aA,aB; uniform float uK,uBum; out vec3 vQ; flat out vec2 vI; void main(){ float u=position.x, a=position.y, q=uK-aA.w; vI=vec2(q,aB.w); vec3 d=normalize(aB.xyz), x=normalize(cross(abs(d.y)>.9?vec3(1.,0.,0.):vec3(0.,1.,0.),d)), y=cross(d,x); float L=7.5+3.5*fract(aB.w*7.), k=min(q/.10,1.); float en=mix(13.,-1.9-1.1*fract(aB.w*3.),1.-pot(1.-k,2.)); float r=u<.20?.62*sin(1.5708*min(u/.13,1.))*(1.-.72*ss(.13,.20,u)):.17+.12*sin(3.14*ss(.20,.30,u))+.05*(1.-u); r*=1.-ss(.72,1.,u); r*=(1.+.25*fract(aB.w*11.)); float tw=u*5.*(fract(aB.w*5.)-.5)+aB.w*6.; float some=ss(.0,.5,uK-uBum); r*=1.-some; vec3 b=x*cos(tw)+y*sin(tw), c=cross(d,b); float ca=cos(a), sa=sin(a); vec3 p=aA.xyz-d*(en+L*u)+b*ca*r+c*sa*r*(u<.2?.34:.8); vQ=vec3(u,ca,sa); gl_Position=q<0.||some>=1.?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
