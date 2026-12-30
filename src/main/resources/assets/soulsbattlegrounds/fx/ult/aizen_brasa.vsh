#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Embers and splinters of light (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
in vec4 aA,aB; in vec3 aC; uniform float uK,uSobe; out float vF; flat out float vS; out vec3 vN; void main(){ float q=uK-aB.w, k=q/aC.x, s=aA.w; vF=clamp(k,0.,1.); vS=s; vec3 p=aA.xyz+aB.xyz*(1.-exp(-q*1.8))/1.8; p.y+=uSobe*q*(.4+s); p+=vec3(gn(vec3(q*.7,s*50.,1.)),gn(vec3(q*.7,s*50.,8.))*.6,gn(vec3(q*.7,s*50.,15.)))*aC.z*min(q,2.);
 float z=(k>0.&&k<1.?1.:0.)*aC.y*ss(0.,.08,k)*(1.-vF*vF); float a=s*40.+q*(3.+5.*s), b=s*77.+q*(2.+3.*fract(s*9.)); vec3 X=vec3(cos(a),sin(a)*cos(b),sin(a)*sin(b)), Y=normalize(cross(X,vec3(sin(b),.3,cos(b)))), Z=cross(X,Y); vN=position; gl_Position=projectionMatrix*viewMatrix*vec4(p+(X*position.x*(1.2+1.4*fract(s*5.))+Y*position.y+Z*position.z*.45)*z,1.); }
