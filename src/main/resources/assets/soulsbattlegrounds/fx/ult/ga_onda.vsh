#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// A wall of sand that rises, curls and falls (the shield, the great burial, its column) (from forja/gaara-remake by mod/extrair-gaara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam; uniform float uDia; uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec4 FORA=vec4(2.,2.,2.,1.); const vec3 SOL=vec3(-.52,.74,-.42);
uniform float uK; out vec3 vW,vN,vM; out vec4 vX; out vec2 vQ; vec3 fora; uniform vec3 uC; uniform float uRa; uniform vec4 uF,uG,uD;
 float an_(float a){ return uG.x+(a*2.-1.)*uG.y; }
 void curva(float s,float a,out vec2 p,out float an,out float n){ vec2 c=vec2(cos(an_(a)),sin(an_(a))); float R=uF.x, w=abs(a*2.-1.); n=gn(vec3(c*(.8+R*.12),uK*.30)); float n2=gn(vec3(c*(1.6+R*.42),uK*.55+4.)); float E=uF.y*(1.+.20*n+.13*n2), ph=uF.z*(1.+.30*n); if(uG.y<3.1) E*=1.-.40*pot(w,4.); vec2 q=vec2(R,0.); for(int i=0;i<9;i++){ float a2=ph*pot((float(i)+.5)/9.*s,1.35); q+=vec2(-sin(a2),cos(a2))*E*s/9.; } p=q; an=ph*pot(s,1.35); }
vec3 pos(float u,float a){ float la=u<.5?1.:-1., s=u<.5?u*2.:2.-u*2.; vec2 c=vec2(cos(an_(a)),sin(an_(a))), p; float an,n; curva(s,a,p,an,n); float fr=uG.z*.9, su=1.-abs(gn(vec3(c*uF.x*.62/fr,s*uF.y*.16/fr-uK*.55)))*2.; float th=uG.z*((uG.y<3.1?.35:1.15)*pot(1.-s,1.6)+.34*(1.-s)+.16)*(1.+.42*su+.16*sin(s*8.+n*4.)); vec2 e=vec2(cos(an),sin(an))*la; p+=e*th*.5; fora=vec3(c.x*e.x,e.y,c.y*e.x); vec3 w=uC+vec3(c.x*max(p.x,.05),max(p.y*uF.w,-.15),c.y*max(p.x,.05)); if(uD.w>.001){ float d=length(w-uD.xyz); w-=vec3(c.x,0.,c.y)*uD.w*(.42*exp(-d*d*9.)-.10*sin(d*13.-uD.w*9.)*exp(-d*2.4)); } return w; }
 vec3 dados(float u,float a,vec3 p){ float la=u<.5?1.:-1., s=u<.5?u*2.:2.-u*2., w=abs(a*2.-1.); vec2 c=vec2(cos(an_(a)),sin(an_(a))); float fr=uG.z*.9, su=1.-abs(gn(vec3(c*uF.x*.62/fr,s*uF.y*.16/fr-uK*.55)))*2.; float es=clamp(1.15/sqrt(uG.z),.75,1.7); vM=vec3(c.x*uF.x,s*uF.y-uK*(.6+uG.z*1.5),c.y*uF.x)*es; float co=ss(uRa,1.02,s)*(uRa<.6?1.05:.62)+uG.w*1.08; if(uG.y<3.1) co+=ss(.82,1.,w)*.9; float oc=la>0.?mix(.55,1.,ss(0.,.25,s)):mix(.30,.80,ss(.15,.9,s)); return vec3(co,ss(.62,1.,s)*.9,oc*mix(.52,1.,ss(-.5,.6,su))); }
void main(){ float u=position.x, a=position.y; vQ=vec2(u,a); vX=vec4(0.,0.,1.,0.); vM=vec3(0.); fora=vec3(0.,1.,0.); const float e=.006; float d=u<1.&&fract(u*2.)<.5?e:-e; vec3 px=pos(u+d,a), py=pos(u,a+e), p=pos(u,a); px=(px-p)*sign(d); py-=p; vec3 n=cross(px,py); float L=length(n); n=L>1e-9?n/L:fora; if(dot(n,fora)<0.) n=-n; vN=n; vW=p; vX.xyz=dados(u,a,p); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
