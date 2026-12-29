#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The charged Red's tails: jets of light opening out of it.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec4 aA; in vec4 aB; uniform vec4 uO; uniform vec3 uDi; uniform float uK,uG,uAb,uSo,uTam,uRaio; out vec2 vP; out vec4 vD; out vec2 vE;
vec3 gira(vec3 v, vec3 k, float a){ return v*cos(a)+cross(k,v)*sin(a)+k*dot(k,v)*(1.-cos(a)); }
vec3 em(float s, float ka, vec3 T, vec3 N, vec3 B){ float a=ka*s; return T*(ka>1e-3?sin(a)/ka:s)+N*(ka>1e-3?(1.-cos(a))/ka:0.)+B*s*(.1+.12*aB.y); }
void main(){ float v=position.x, y=position.y, fio=step(.5,aB.x); vec3 X=normalize(cross(uDi,vec3(.02,1.,.03))), Y=cross(X,uDi);
 float g=clamp(uG*1.5-aA.y*.5,0.,1.); g=1.-pot(1.-g,2.); float ab=clamp(uAb*1.35-aA.y*.35,0.,1.); ab=ab*ab*(3.-2.*ab);
 float an=aA.x*6.2832+uK*.16*(aA.w>.5?1.:-1.); vec3 T=normalize(X*cos(an)+Y*sin(an)-uDi*(.12+.45*aA.z)), N=normalize(cross(uDi,T)*(aA.w>.5?1.:-1.)-uDi*(aB.y-.35)*.8); N=normalize(N-T*dot(N,T)); vec3 B=cross(T,N);
 float r=uRaio*mix(.12,.62+.6*aB.z,g)*(1.+.05*sin(uK*3.+aA.x*20.))*(fio>.5?.86+.2*aB.w:1.), ka=mix(.09+.08*aA.z,1./r,pot(1.-ab,2.2)); float comp=mix(r*(1.+4.6*g),uRaio*(4.5+3.5*aB.w)*(fio>.5?.7:1.)*(1.+uSo*3.)*mix(.03,1.,g),ab), s=v*comp;
 vec3 p=uO.xyz+em(s,ka,T,N,B), p2=uO.xyz+em(s+.03,ka,T,N,B); vec3 tg=normalize(p2-p), vi=normalize(uCam-p), W=cross(tg,vi); float lw=length(W); W/=max(lw,1e-4);
 float la=mix((.3+.7*pot(max(sin(3.1416*min(v*1.02,1.)),0.),.8))*1.15,.3+(6.5+3.*aB.y)*pot(v,.8)*(1.+.22*sin(v*7.-uK*9.+aA.x*30.)),ab)*uTam*(.55+.7*aB.z)*(fio>.5?.2:1.)*mix(.35,1.,lw); p+=(N*sin(s*1.1-uK*6.+aA.x*9.)+B*cos(s*.9-uK*5.))*.07*ab*s*.35; la*=smoothstep(0.,.08,g)*mix(1.,.35+.65*g,ab)*smoothstep(.5,2.2,distance(uCam,p)); if(la>0.) la=max(la,distance(uCam,p)*.0016);
 vP=vec2(v,y); vD=vec4(aA.x*37.,comp,ab,fio); vE=vec2(g,clamp(1.-uSo/(.28+.2*aA.z),0.,1.)); gl_Position=projectionMatrix*viewMatrix*vec4(p+W*y*la,1.); }
