#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uLuzes; uniform vec2 uLugar; uniform vec3 uBola,uCorL; uniform float uBr,uLuz,uAlc;
vec3 doGolpe(vec3 base, vec3 wp, vec3 n, float ao, float duro){ if(uLuz<.003) return vec3(0.); vec3 p=(floor(wp*16.+n*.5)+.5)/16., L=uBola-p; float d=max(length(L)-uBr*.7,.5), nl=dot(n,normalize(L)), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(duro<.5) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float w=max(nl,0.)*.85+.15*ss(-.6,.4,nl); vec3 e=uCorL*f*w; float br=dot(base,vec3(.3,.55,.15)); return mix(base,vec3(br),.74)*e*(duro<.5?.95:2.1)*ao+e*.055*ao; }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){ return base*face*ao*texture(uLuzes,uLugar).rgb+doGolpe(base,wp,n,ao,sombra>.5?1.:0.); }
vec3 h3(vec3 p){ return vec3(h1(p),h1(p+17.3),h1(p+41.9)); }
void placa(vec3 p, out float ed, out float id){ vec3 i=floor(p), f=p-i; float a=9.,b=9.; id=0.; for(int x=-1;x<2;x++) for(int y=-1;y<2;y++) for(int z=-1;z<2;z++){ vec3 g=vec3(x,y,z), r=g+h3(i+g)*.92-f; float d=dot(r,r); if(d<a){ b=a; a=d; id=h1(i+g+5.); } else if(d<b) b=d; } ed=sqrt(b)-sqrt(a); }
uniform sampler2D uAtlas; uniform float uK; uniform vec3 uPlaca,uFase; in vec2 vT; in vec4 vC; in vec3 vL,vW,vN; out vec4 o;
void main(){ float ag=uK-vC.w; if(ag<-.5||ag>1.05&&vL.z>.5) discard; vec4 tx=texture(uAtlas,vT); if(tx.a<.3) discard; vec3 t=tx.rgb*vC.rgb/max(max(vC.r,max(vC.g,vC.b)),.001); float face=max(vC.r,max(vC.g,vC.b));
 vec3 q=(floor(vW*16.-vN*.5)+.5)/16.+uFase; float ed,id; placa(q*1.25+(texture(uN3,q*.21).rgb-.5)*1.1,ed,id); float some=.26+.62*id, volta=vL.z>.5?1.:ss(6.,4.4,ag); if(vL.z>.5){ if(ag>some) discard; } else if(ag>6.) discard;
 float k=ss(-.5,.12,ag+.18*(id-.5))*volta, w=max(.001,(.03+.15*ss(0.,.5,ag))*ss(-.35,-.05,ag)*volta), cr=ss(w,w*.45,ed)*step(.004,w), qt=ss(.02,.30,ag)*(vL.z>.5?1.:ss(2.4,1.,ag)); float lu=dot(t,vec3(.3,.55,.15)); vec3 seco=vec3(.74,.705,.68)*(lu*1.15+.30)*(.9+.2*id); if(vL.z>.5) seco*=mix(1.,.62,ss(some-.26,some,ag)); t=mix(t,seco,k*.94); t=mix(t,vec3(.085,.065,.075),cr*(1.-.5*qt)); vec3 vaza=uPlaca*(cr*qt*.92+exp(-ed*12.)*qt*.15);
 o=vec4(t*face*texture(uLuzes,vL.xy).rgb+doGolpe(t,vW,vN,1.,1.)+vaza,1.); }
