#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// What hits the Danku runs over it to the sides (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform vec4 uO; uniform vec2 uQ; out vec3 vN,vW; out float vR; void main(){ vec3 n=normalize(position); float z=max(n.z,0.), rr=length(n.xy); vec3 g=vec3(n.xy*1.6/(z+.45),uQ.x*1.6); float a=gn(g)*.9, b=abs(gn(g*2.3+a))*.9; vR=a+b; float ra=uO.w*(.80+.42*a+.22*b)*(1.-uQ.y*.2); vec3 p=vec3(n.xy/max(rr,.001)*pot(rr,.8)*ra,z*uO.w*.42*(1.+.5*a)-ss(.75,1.,rr)*uO.w*.28*(1.+a)); p.y+=uQ.y*1.4*(.3+z); vec3 q=uO.xyz+p; vN=n; vW=q; gl_Position=projectionMatrix*viewMatrix*vec4(q,1.); }
