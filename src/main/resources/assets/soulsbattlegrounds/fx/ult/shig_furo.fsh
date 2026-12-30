#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform sampler2D uLuzes; uniform vec2 uLugar; uniform vec3 uBola,uCorL; uniform float uBr,uLuz,uAlc;
vec3 doGolpe(vec3 base, vec3 wp, vec3 n, float ao, float duro){ if(uLuz<.003) return vec3(0.); vec3 p=(floor(wp*16.+n*.5)+.5)/16., L=uBola-p; float d=max(length(L)-uBr*.7,.5), nl=dot(n,normalize(L)), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(duro<.5) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float w=max(nl,0.)*.85+.15*ss(-.6,.4,nl); vec3 e=uCorL*f*w; float br=dot(base,vec3(.3,.55,.15)); return mix(base,vec3(br),.74)*e*(duro<.5?.95:2.1)*ao+e*.055*ao; }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){ return base*face*ao*texture(uLuzes,uLugar).rgb+doGolpe(base,wp,n,ao,sombra>.5?1.:0.); }
in vec2 vP; in vec3 vW; flat in float vS; out vec4 o; void main(){ vec2 w=(floor(vW.xz*16.)+.5)/16.; float an=atan(vP.y,vP.x), r=length(vP)+gn(vec3(w*2.6,vS*30.))*.42+.10*sin(an*5.+vS*20.); if(r>1.) discard; vec3 c=mix(vec3(.155,.105,.085),vec3(.43,.31,.21)*(.8+.4*h1(vec3(w*16.,2.))),ss(.52,.80,r)); o=vec4(ilumina(c,vW,vec3(0.,1.,0.),1.,1.,1.),1.); }
