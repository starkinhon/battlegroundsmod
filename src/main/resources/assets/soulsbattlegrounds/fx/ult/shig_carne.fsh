#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform vec3 uCam;
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uLuzes; uniform vec2 uLugar; uniform vec3 uBola,uCorL; uniform float uBr,uLuz,uAlc;
vec3 doGolpe(vec3 base, vec3 wp, vec3 n, float ao, float duro){ if(uLuz<.003) return vec3(0.); vec3 p=(floor(wp*16.+n*.5)+.5)/16., L=uBola-p; float d=max(length(L)-uBr*.7,.5), nl=dot(n,normalize(L)), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(duro<.5) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float w=max(nl,0.)*.85+.15*ss(-.6,.4,nl); vec3 e=uCorL*f*w; float br=dot(base,vec3(.3,.55,.15)); return mix(base,vec3(br),.74)*e*(duro<.5?.95:2.1)*ao+e*.055*ao; }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){ return base*face*ao*texture(uLuzes,uLugar).rgb+doGolpe(base,wp,n,ao,sombra>.5?1.:0.); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform float uPele,uParte,uHB; uniform vec4 uFe[3]; uniform sampler2D uSkin; uniform vec3 uTinta; uniform float uVida,uCheio,uRim; in vec2 vUv; in vec3 vW,vN,vO; out vec4 o;
void main(){ vec4 t=texture(uSkin,vUv); if(t.a<.3) discard; vec3 n=normalize(vN); if(!gl_FrontFacing) n=-n; float face=.72+.28*n.y+.06*abs(n.z);
 float tem=0.; vec3 br=vec3(0.); if(uParte>.5&&uParte<1.5){ float a=gn(vec3(vO.xz*.55,3.))*1.6+gn(vec3(vO.xz*1.6,7.))*.7, y=vO.y-uPele-a; if(y<0.) discard; float k=ss(1.5,.0,y)*step(-9.6,uPele); t.rgb=mix(t.rgb,mix(vec3(.62,.12,.11),vec3(.90,.55,.46),ss(.3,1.3,y)),k); if(dot(vN,uCam-vW)<0.) t.rgb=vec3(.42,.05,.06); }
 if(uParte>1.5) for(int i=0;i<3;i++){ vec4 f=uFe[i]; if((i==2)!=(vO.z<0.)||f.z<.01||abs(vO.z)<1.9) continue; vec2 q=(vO.xy-f.xy)/vec2(2.3,2.5); float r=length(q), an=atan(q.y,q.x+1e-5), e=f.z*(.80+.30*gn(vec3(cos(an)*1.8,sin(an)*1.8,f.w))+.16*gn(vec3(cos(an)*6.,sin(an)*6.,f.w+3.))); if(r>e*1.22) continue; tem=1.; float k=r/max(e,.01); vec3 w=mix(vec3(.10,.0,.012),vec3(.46,.035,.05),ss(.15,.70,k+.25*gn(vec3(q*4.,f.w)))); w=mix(w,vec3(.86,.42,.38),ss(.74,.90,k)); w=mix(w,t.rgb*.62,ss(.98,1.04,k)); t.rgb=w; br+=vec3(.5,.02,.03)*uHB*(1.-ss(.2,1.,k))*.8; } if(uParte>1.5&&tem<.5) discard; vec3 c=br+ilumina(t.rgb*uTinta,vW,n,face,1.,uCheio>.5?.25:2.);
 if(uVida>.003){ vec3 p=floor(vO*2.)/2.; float a=h1(p+3.); if(a<uVida*1.15-.15) discard; float k=ss(0.,.35,uVida); c=mix(c,vec3(.7,.66,.6)*(dot(c,vec3(.3,.55,.15))*1.2+.2),k); }
 o=vec4(c,1.); }
