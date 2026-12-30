#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The blades of light round the edge of the disc, each with its own length and hook (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uC,uN,uX,uY; uniform float uTam,uGi,uFo,uVo,uAl,uSe; vec3 roda(float a){ return uX*cos(a)+uY*sin(a); }
in vec4 aA,aB; out vec3 vQ; flat out float vS; void main(){ float u=position.x, f=position.y, s=aB.w; vS=s; float ab=uFo>.995?1.:ss(aA.x/6.2832*.82,aA.x/6.2832*.82+.18,uFo); float len=aA.y*ab*(.72+.28*uVo)*(1.-.75*(1.-uAl)); float a=aA.x+uGi*(1.+.0*s)+(u-.5)*len+(1.-uAl)*s*1.4;
 float w=aA.w*pot(u,.75)*(1.-ss(.80,1.,u))*(1.-.25*sin(u*9.+s*20.)*u)*ab; float r=1.0+aA.z*(u*u*.55+.75*ss(.66,1.,u))*(.8+.35*uVo)+(1.-uAl)*(.5+s)*.9; vec3 d=roda(a); vec3 p=uC+d*uTam*(r+cos(f)*w)+uN*uTam*(aB.x*u+sin(f)*w*.38); vQ=vec3(u,cos(f),sin(f)); gl_Position=uTam<.002||ab<.01||uAl<.02?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
