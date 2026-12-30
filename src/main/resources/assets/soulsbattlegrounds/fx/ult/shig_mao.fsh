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
vec3 h3(vec3 p){ return vec3(h1(p),h1(p+17.3),h1(p+41.9)); }
void placa(vec3 p, out float ed, out float id){ vec3 i=floor(p), f=p-i; float a=9.,b=9.; id=0.; for(int x=-1;x<2;x++) for(int y=-1;y<2;y++) for(int z=-1;z<2;z++){ vec3 g=vec3(x,y,z), r=g+h3(i+g)*.92-f; float d=dot(r,r); if(d<a){ b=a; a=d; id=h1(i+g+5.); } else if(d<b) b=d; } ed=sqrt(b)-sqrt(a); }
uniform float uDis; in vec3 vN,vW,vP; in vec4 vQ; in float vAO; flat in float vS; out vec4 o;
float risco(float x,float w){ float f=fwidth(x)+1e-5; return (1.-ss(w,w+f,abs(x)))*ss(w*7.,w*2.,f); }
void main(){ float ed=1.,id=.5; if(uDis>.002){ placa((floor(vP*20.)+.5)/20.*3.4+vS*9.,ed,id); if(uDis*1.35>.35+.98*id) discard; }
 vec3 n=normalize(vN); if(!gl_FrontFacing) n=-n; float u=vQ.x, tm=.94+.12*fract(vS*13.7); vec3 hi=vec3(.800,.735,.640)*tm, me=vec3(.600,.525,.465)*tm, so=vec3(.375,.310,.305)*tm; float m=gn(vP*4.6+vS*40.); float d=dot(n,normalize(vec3(-.45,.80,-.28)))+m*.10; vec3 c=mix(so,me,ss(-.46,-.38,d)); c=mix(c,hi,ss(.05,.12,d)); c*=mix(vec3(1.),vec3(.90,.83,.93),ss(.08,.42,gn(vP*2.7+vS*70.)));
 float ink=0.; if(vQ.w>.5){ for(int j=0;j<2;j++){ float z=u-(j==0?.45:.76); float a=ss(.085,.03,abs(z))*ss(-.05,.4,vQ.y); ink=max(ink,a*risco(fract(z*30.+.5+.25*gn(vec3(vQ.z*2.,u*3.,vS*50.)))-.5,.07)); } ink=max(ink,.55*risco(gn(vec3(vQ.z*2.4,vQ.y*2.4,u*1.3+vS*30.)),.022)*ss(.9,.6,u));
  vec2 q=vec2((u-.905)/.095,vQ.z/.66); float e=length(q), nl=step(.05,vQ.y)*ss(1.05,.92,e); c=mix(c,mix(vec3(.86,.76,.72),vec3(.95,.90,.84),ss(.35,.75,q.x))*(.72+.28*ss(-.1,.2,d)),nl); ink=max(ink*(1.-nl),step(.05,vQ.y)*risco(e-1.,.07)*.8); }
 else { ink=.75*risco(gn(vec3(vQ.z*2.1,vQ.y*2.1,u*1.5+vS*30.)),.026)*ss(-.9,.2,vQ.y+.4); ink=max(ink,.5*risco(gn(vP*vec3(5.,5.,9.)+vS*11.),.018)); }
 c*=1.-.58*ink; c=mix(vec3(.17,.125,.135),c,ss(.02,.85,vAO)); if(vQ.w<-.5) c=vec3(.15,.11,.12);
 if(uDis>.002){ float k=ss(0.,.3,uDis+.3*(id-.5)); c=mix(c,vec3(.70,.67,.65)*(.45+dot(c,vec3(.33))*.7),k*.85); c=mix(c,vec3(.13,.10,.12),ss(.11,.04,ed)*k); }
 o=vec4(ilumina(c,vW,n,1.,1.,.25),1.); }
