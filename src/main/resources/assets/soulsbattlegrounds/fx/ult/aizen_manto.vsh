#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The deep blue flame round each dragon (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform vec4 uL[34]; uniform vec4 uD; out vec3 vQ; out float vR; vec3 pt(float u){ float f=clamp(u,0.,1.)*33.; int i=int(min(floor(f),32.)); float k=f-float(i); return mix(uL[i].xyz,uL[i+1].xyz,k*k*(3.-2.*k)*.4+k*.6); } void main(){ float u=position.x, a=position.y; vec3 p=pt(u), t=normalize(pt(u-.03)-pt(u+.03)+1e-4); vec3 x=normalize(cross(abs(t.y)>.94?vec3(1.,0.,0.):vec3(0.,1.,0.),t)), y=cross(t,x); vec3 g=vec3(cos(a)*1.3,sin(a)*1.3,u*13.+uD.y*3.6+uD.x*9.); float n=gn(g), n2=gn(g*2.2+n); float w=uL[0].w*(.62+.42*ss(.0,.22,u))*pot(max(1.-u,0.),.55)*(1.05+.75*n+.45*n2)*ss(.0,.03,u); vR=n+n2*.6; vec3 q=p+(x*cos(a)+y*sin(a))*w-t*w*.7*max(n2,0.); vQ=vec3(u,a,n2); gl_Position=projectionMatrix*viewMatrix*vec4(q,1.); }
