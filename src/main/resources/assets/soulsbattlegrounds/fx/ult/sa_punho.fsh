#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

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
uniform mat4 projectionMatrix,viewMatrix; uniform vec4 uPu; in vec3 vW; out vec4 o; float N;
float cx(vec3 p, vec3 b, float r){ vec3 q=abs(p)-b+r; return length(max(q,0.))+min(max(q.x,max(q.y,q.z)),0.)-r; }
float sm(float a,float b,float k){ float h=max(k-abs(a-b),0.)/k; return min(a,b)-h*h*k*.25; }
float forma(vec3 q){ if(q.z>1.3) return q.z-.95; float d=cx(q-vec3(0.,.04,-.38),vec3(.76,.60,.50),.20); float fx=clamp(floor(q.x/.385)+.5,-1.5,1.5)*.385; float ab=.06*cos(fx*2.4); d=sm(d,cx(q-vec3(fx,.36+ab,.22),vec3(.182,.26,.42),.11),.05); d=sm(d,cx(q-vec3(fx,-.12+ab,.30),vec3(.176,.24,.36),.11),.04); vec3 r=q-vec3(-.16,-.50,.36); r.xy=mat2(.95,.31,-.31,.95)*r.xy; d=sm(d,cx(r,vec3(.50,.16,.28),.13),.04);
 float w=max(-q.z-.55,0.); float gi=w*.95-uT*5., ca=cos(gi), sa=sin(gi); vec2 g=mat2(ca,-sa,sa,ca)*q.xy; float R=.62+.20*sin(min(w*.9,1.57))-.135*w; float l=length(g); vec2 u=g/max(l,.02); float an=gn(vec3(u*2.1,w*.42-uT*2.2))*.55+gn(vec3(u*5.2,w*.7-uT*3.6))*.30; float ca2=max(l-R-an*(.16+.07*w),q.z+.45); d=sm(d,ca2*.7,.22);
 N=gn(vec3(q.xy*3.6,q.z*.7-uT*4.))*.6+gn(vec3(q.xy*8.5,q.z*1.3-uT*7.))*.4; float ru=gn(vec3(q.xy*2.6,q.z*1.1-uT*2.))*.6+gn(vec3(q.xy*6.,q.z*2.))*.4; float cor=ru+.75-uPu.z*1.9-ss(1.6,3.6,w)*1.4-.16*w; return d+N*(.035+.03*w)+max(.05-cor,0.)*.7; }
void main(){ float R=uPu.y, de=uPu.z; vec3 c=vec3(0.,1.45+.22*R,uPu.x), rd=normalize(vW-uCam), ro=(uCam-c)/R; vec3 iv=1./(rd+vec3(1e-6)), lo=vec3(-1.35,-1.35,max(-4.6,(.95-c.z)/R)), hi=vec3(1.35,1.35,1.36); vec3 a=(lo-ro)*iv, b=(hi-ro)*iv; float t0=max(max(max(min(a.x,b.x),min(a.y,b.y)),min(a.z,b.z)),.3/R), t1=min(min(max(a.x,b.x),max(a.y,b.y)),max(a.z,b.z)); float t=t0, d=1.; bool ok=false; for(int i=0;i<56;i++){ if(t>t1) break; d=forma(ro+rd*t); if(d<.006){ ok=true; break; } t+=max(d*.62,.014); } if(!ok) discard;
 vec3 q=ro+rd*t; float n0=N; vec2 e=vec2(.03,0.); vec3 n=normalize(vec3(forma(q+e.xyy)-forma(q-e.xyy),forma(q+e.yxy)-forma(q-e.yxy),forma(q+e.yyx)-forma(q-e.yyx))); float so=forma(q+normalize(vec3(-.45,.75,.35))*.16)/.16; float l=.50+.36*dot(n,normalize(vec3(-.5,.8,.35)))+.22*clamp(so,0.,1.)-.10+n0*.42; float f=1.-abs(dot(n,rd)); l+=.30*pot(f,3.); vec3 k=vapor(l); k*=mix(vec3(1.),vec3(.36,.42,.58),(1.-uDia)); float w=max(-q.z-.55,0.), al=mix(.94,.80,ss(.2,3.,w))*(1.-.5*ss(.5,1.,de))*ss(.5,2.2,t*R); vec4 cp=projectionMatrix*viewMatrix*vec4(uCam+rd*t*R,1.); gl_FragDepth=clamp(cp.z/cp.w*.5+.5,0.,1.); o=vec4(k*al,al); }
