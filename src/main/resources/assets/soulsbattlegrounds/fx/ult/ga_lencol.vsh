#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Thrown sand: a sheet that flies, falls and tears into grains (from forja/gaara-remake by mod/extrair-gaara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam; uniform float uDia; uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec4 FORA=vec4(2.,2.,2.,1.); const vec3 SOL=vec3(-.52,.74,-.42);
uniform float uK; out vec3 vW,vN,vM; out vec4 vX; out vec2 vQ; vec3 fora; in vec4 iA,iB,iC,iD; uniform float uVeu; vec3 tau(float u,float a){ float q=uK-iA.w, s=iD.y, w=a*2.-1.; float an=iB.x+w*iB.y; vec2 c=vec2(sin(an),cos(an)); bool roda=iB.y>3.1; vec3 no=roda?vec3(c*1.5,s):vec3(w*iB.y*1.9,s,2.); float n=gn(no)*.8, f=gn(no*3.1+7.)*.9; float ti=mix(max(q-iC.y,0.),q,u); float V=iB.z*(.74+.42*n+.34*f*ss(0.,.5,u))*(1.+uVeu*.10), el=iB.w*(1.+.30*gn(no*1.6+11.))+uVeu*.05; if(!roda) V*=1.-.45*pot(abs(w),3.); float r=iD.x+V*cos(el)*(1.-exp(-ti*1.5))/1.5, y=V*sin(el)*ti-.5*iC.x*ti*ti; fora=vec3(c.x*sin(el),cos(el),c.y*sin(el)); return iA.xyz+vec3(c.x*r,max(y,.02),c.y*r); }
 vec3 pos(float u,float a){ return tau(u,a); }
 vec3 dados(float u,float a,vec3 p){ float q=uK-iA.w, k=q/iC.z, w=a*2.-1., ti=mix(max(q-iC.y,0.),q,u), an=iB.x+w*iB.y; vM=vec3(sin(an)*(1.2+iD.x),iB.z*.30*(ti-q),cos(an)*(1.2+iD.x))*1.25+iD.y; float bo=iB.y>3.1?0.:ss(.72,1.,abs(w)), ch=ss(.5,.06,p.y-iA.y)*ss(.12,.3,ti); if(uVeu>.5) return vec3(.62-1.15*k-.35*u-bo*.9-ch*.8,.5*u,.7+.3*u); return vec3(-.12+.55*u*ss(.0,.15,k)+1.15*k+bo*.8+ch*.7,.25+.7*ss(.1,.6,k),.55+.45*ss(0.,.7,u)); }
void main(){ if(uK<=iA.w||uK>=iA.w+iC.z){ vX=vec4(9.); vW=vN=vM=vec3(0.); vQ=vec2(0.); gl_Position=FORA; return; } float u=position.x, a=position.y; vQ=vec2(u,a); vX=vec4(0.,0.,1.,0.); vM=vec3(0.); fora=vec3(0.,1.,0.); const float e=.006; float d=u<1.&&fract(u*2.)<.5?e:-e; vec3 px=pos(u+d,a), py=pos(u,a+e), p=pos(u,a); px=(px-p)*sign(d); py-=p; vec3 n=cross(px,py); float L=length(n); n=L>1e-9?n/L:fora; if(dot(n,fora)<0.) n=-n; vN=n; vW=p; vX.xyz=dados(u,a,p); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
