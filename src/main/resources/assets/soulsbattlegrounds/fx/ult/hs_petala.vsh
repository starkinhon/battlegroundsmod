#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The petals of the sleeping flowers, opening one by one (from forja/hashirama-remake by mod/extrair-hashirama.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 vapor(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.50,.57,.67),vec3(.80,.86,.92),ss(.05,.5,s)),vec3(1.03,1.03,1.01),ss(.5,.95,s)); }
vec3 terra(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.33,.27,.21),vec3(.68,.59,.47),ss(.05,.5,s)),vec3(.98,.93,.82),ss(.5,1.,s)); }
in vec2 uv; in vec4 aH,aP,aV,iC; uniform float uK,uMurcha; out vec3 vW,vN; out vec2 vU; flat out vec4 vD; vec3 gira(vec4 q, vec3 v){ return v+2.*cross(q.xyz,cross(q.xyz,v)+q.w*v); }
vec3 forma(vec2 u, float k){ float v=u.y, L=aV.z, cam=aV.y, fi=step(2.5,cam); float W=mix(L*.34,L*.034,fi)*pot(max(sin(3.1416*pot(clamp(v,.001,.999),mix(.60,.45,fi))),0.),mix(.72,.35,fi))+mix(.05,.012,fi)*(1.-v); float rc=mix(L*.40*(1.-.11*cam)*pot(max(sin(3.1416*pot(v,.70)),0.),.80)+.10,.12*L,fi), hc=mix(L*1.02*v,L*.5*v,fi);
 float a0=mix(.55-.10*cam,.12,fi), a1=mix(2.15-.42*cam,1.25,fi)+aV.w*.35-uMurcha*-.9, dA=a1-a0, x=a0+dA*pot(v,1.15); float ro=L*(cos(a0)-cos(x))/dA*1.02+.12, ho=L*(sin(x)-sin(a0))/dA; float kk=clamp(k,0.,1.15); float r=mix(rc,ro,kk), h=mix(hc,ho,kk); float l=u.x*W, rr=mix(max(r,.25),W*(2.4-1.3*uMurcha)+.05,clamp(kk,0.,1.)); float an=l/rr; vec3 p=vec3((r-rr)+rr*cos(an),h,rr*sin(an)); p.y+=sin(u.x*2.6+v*9.+aV.w*7.)*.03*L*v*kk*(1.-fi); p.x+=.05*L*sin(v*3.1416)*abs(u.x)*kk; float c=cos(aV.x),s=sin(aV.x); return vec3(p.x*c-p.z*s,p.y,p.x*s+p.z*c); }
void main(){ float q=uK-aH.w, g=q<=0.?0.:1.-exp(-q*4.5)*cos(q*7.)*exp(-q); float k=uK-iC.x; k=k<=0.?0.:1.-exp(-k*3.4)*cos(k*4.2); k*=1.+.02*sin(uT*1.3+aV.w*9.); float ab=mix(.03+.02*sin(uT*2.+aV.w*6.),1.,k); vec2 u=vec2(position.x,uv.y); float vis=step(2.5,aV.y)*(1.-step(.05,k)); vec3 a=forma(u,ab), b=forma(u+vec2(.04,0.),ab), c=forma(u+vec2(0.,.02),ab); vec3 n=normalize(cross(c-a,b-a)+1e-6); vec3 w=aH.xyz+gira(aP,a*g+vec3(0.,-.0,0.)); vW=w; vN=gira(aP,n); vU=vec2(position.x,uv.y); vD=vec4(aV.y,aV.w,k,aV.z); gl_Position=g<.01||vis>.5?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(w,1.); }
