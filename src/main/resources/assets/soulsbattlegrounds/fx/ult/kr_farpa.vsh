#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Splinters of the very block the edge lifts (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
in vec4 aA,aB,aC; uniform float uK;
flat out vec3 vC; vec3 cor(float c){ return vec3(floor(c/65536.),mod(floor(c/256.),256.),mod(c,256.))/255.; }
 out vec3 vQ,vW; flat out vec2 vI; void main(){ vC=cor(aC.w); float q=uK-aA.w, k=q/aC.x, s=aC.z; vI=vec2(k,s); vQ=vW=vec3(0.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 d=normalize(aB.xyz),x,y; eixos(d,x,y); float u=position.x, f=position.y+s*7.; float sai=1.-exp(-k*9.); float b=ss(.25,1.,k); float a=mix(b,1.,u)*sai; float w=aC.y*(1.-u)*(1.-.8*b)*(.75+.5*step(.5,fract(position.y/6.2832*2.5+s))); vec3 p=aA.xyz+d*(aB.w*a+b*aB.w*.35)+vec3(0.,-3.2*b*b*aC.x*aB.w*.25,0.)+(x*cos(f)*w+y*sin(f)*w*.55); vQ=vec3(u,cos(f),sin(f)); vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
