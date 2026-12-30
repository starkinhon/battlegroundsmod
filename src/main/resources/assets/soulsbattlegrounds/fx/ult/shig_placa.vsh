#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Loose plates: what the Decadencia breaks off, earth thrown up, glass, ice, drops (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
in vec4 aA,aB; in vec3 aC; uniform float uK; out vec3 vW; out float vF; flat out float vS; void main(){ float q=uK-aB.w, k=q/aC.x, s=aA.w; vS=s; vF=clamp(k,0.,1.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 c=position; c+=(vec3(h1(position*3.+s*91.),h1(position*5.+s*57.),h1(position*7.+s*33.))-.5)*vec3(.95,.25,.95); c.y*=.16+.22*fract(s*13.); c.x*=.7+.8*fract(s*29.);
 float z=(k>0.&&k<1.?1.:0.)*aC.y*ss(0.,.05,k)*(1.-pot(vF,3.)); float a=s*40.+q*(1.2+3.5*s), b=s*77.+q*(1.+3.*fract(s*9.)); vec3 X=vec3(cos(a),sin(a)*cos(b),sin(a)*sin(b)), Y=normalize(cross(X,vec3(sin(b),.3,cos(b)))), Z=cross(X,Y); vec3 p=aA.xyz+aB.xyz*(1.-exp(-q*1.7))/1.7; p.y-=aC.z*q*q*.5; p+=vec3(gn(vec3(q*.6,s*50.,1.)),0.,gn(vec3(q*.6,s*50.,15.)))*.5*min(q,2.); vW=p+(X*c.x+Y*c.y+Z*c.z)*z; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
