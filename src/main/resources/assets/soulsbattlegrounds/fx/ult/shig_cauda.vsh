#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// and its tail (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform vec2 uCau; in vec4 iO,iD,iS; out vec3 vQ; flat out vec4 vS; void main(){ vS=iS; float L=iD.w, u=position.x, a=position.y; vec3 t=normalize(iD.xyz+vec3(1e-4)); vec3 x=normalize(cross(abs(t.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),t)), y=cross(t,x); float sq=iS.y*2.; vec3 dd=x*cos(a)+y*sin(a); float w=iO.w*(uCau.y*pot(1.-u,.8)*(1.+.22*gn(vec3(cos(a)*1.4,sin(a)*1.4,u*5.-sq)+iS.x*9.))); vec3 p=iO.xyz-t*(iO.w*uCau.x+L*u)+dd*w; p+=(x*gn(vec3(u*2.2-sq*.4,iS.x*20.,1.))+y*gn(vec3(u*2.2-sq*.4,iS.x*20.,7.)))*iO.w*1.1*u; vQ=vec3(u,cos(a),sin(a)); gl_Position=(iO.w<.001||L<.01)?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
