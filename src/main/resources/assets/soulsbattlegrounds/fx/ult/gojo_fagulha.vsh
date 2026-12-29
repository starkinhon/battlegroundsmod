#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Sparks: leaking out of the Red, sucked in by the Blue, or a burst.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec4 aA; in vec4 aB; uniform vec4 uO; uniform float uT,uModo,uIda,uQt,uAlcF,uTamF; uniform vec3 uNo; out vec2 vP; out float vL,vH;
float h(float a){ return fract(sin(a*91.7+3.1)*4317.3); }
vec3 em(float s, float c){ float a=aA.x*6.283+h(c+aA.y*17.)*6.283, z=h(c*1.7+aA.z*9.)*2.-1.; vec3 N=normalize(uNo+vec3(z,h(c+aA.w)-.5,h(c*2.3+aA.y)-.5)*.55); vec3 X=normalize(cross(N,vec3(.13,.2,1.))), Y=cross(N,X); float R=uO.w;
 if(uModo<.5){ float w=a-(1.2+1.8*aB.x)*s+.35*sin(s*(5.+6.*aB.y)+a*3.); return uO.xyz+(X*cos(w)+Y*sin(w))*R*(.9+uAlcF*(.35+.65*aB.z)*s)+N*z*R*2.2*s; }
 if(uModo<1.5){ float q=1.-s, w=a+(2.+1.6*aB.x)*s*s; return uO.xyz+(X*cos(w)+Y*sin(w))*R*(.75+uAlcF*(.4+.6*aB.z)*q*q)+N*z*R*1.4*q; }
 vec3 dir=normalize(X*cos(a)+Y*sin(a)+N*z*1.6); float e=1.-exp(-uIda*(3.+3.*aB.y)); return uO.xyz+dir*uAlcF*(.25+.75*aB.z)*e*(1.-.0)+vec3(0.,-3.*uIda*uIda*aB.x,0.); }
void main(){ vP=position.xy; float vi=.35+.75*aB.w, ph=uT/vi+aA.w, c=floor(ph), s=fract(ph); float lig=step(aB.y*.999,uQt); vH=aA.y; vec3 p,q; if(uModo>1.5){ s=clamp(uIda/(.35+.6*aB.w),0.,1.); p=em(0.,0.); float e=1.-exp(-max(uIda-.03,0.)*(3.+3.*aB.y)); q=mix(uO.xyz,p,.86+.1*s); vL=(1.-s)*lig; } else { p=em(s,c); q=em(max(s-.07,0.),c); vL=sin(s*3.1416)*lig; }
 vec4 A=viewMatrix*vec4(p,1.), B=viewMatrix*vec4(q,1.); vec2 al=A.xy-B.xy; float L=length(al); al=L>1e-5?al/L:vec2(1.,0.); vec2 la=vec2(-al.y,al.x); float w=uTamF*(.35+.9*aA.z)*(vL>0.?1.:0.); vec4 M=mix(B,A,position.x*.5+.5); M.xy+=al*position.x*w+la*position.y*w; gl_Position=projectionMatrix*M; }
