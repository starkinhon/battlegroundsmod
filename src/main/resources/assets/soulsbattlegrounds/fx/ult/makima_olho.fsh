#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform sampler3D uN3; uniform float uT,uNoite,uLuz,uAlc; uniform vec3 uCam,uAmb,uBola,uCorL; const float uDark=0.; const vec3 LUAR=vec3(.25,.31,.50);
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){ float br=dot(base,vec3(.3,.55,.15)); base=mix(base,vec3(br),.35*uNoite); vec3 c=base*face*ao*uAmb;
 if(uLuz>.003){ vec3 L=uBola-wp; float d=max(length(L),.5), nl=dot(n,normalize(L)), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6); f/=1.+f*.8; c+=mix(base,vec3(br),.74)*uCorL*f*(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*.95*ao; } return c; }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec3 SOL=vec3(-.6566,.6566,-.3707);
vec4 iris(vec2 p,float ab,float ap,float s){ float px=max(fwidth(p.x),.004), c1=1.-p.x*p.x; if(c1<=0.) return vec4(0.); float ci=ab*.66*pot(c1,.72), ba=ab*.50*pot(c1,.95), e=p.y>0.?ci-p.y:ba+p.y; float m=ss(-px,px,e); if(m<.003) return vec4(0.); vec3 es=vec3(.10,.028,.014);
 vec3 br=mix(vec3(.90,.87,.80),vec3(.60,.42,.36),ss(.45,1.,abs(p.x))); br*=.55+.45*ss(0.,.34,e); vec2 u=p/.57; float r=length(u), an=atan(u.y,u.x); float n=gn(vec3(u*2.3,s*9.))*.040+gn(vec3(cos(an)*6.,sin(an)*6.,r*1.5+s*5.))*.026; float x=min(r+n+ap*(1.-r),1.3), w=.018+px;
 float st=.80+.36*gn(vec3(cos(an)*9.,sin(an)*9.,r*1.2+s)); vec3 ou=vec3(1.05,.77,.24)*st, am=vec3(.90,.47,.08)*st; vec3 c=ou; c=mix(c,es,ss(w+.030,.022,abs(x-.70))); c=mix(c,am,ss(.67+w,.67-w,x)); c=mix(c,es,ss(w+.028,.020,abs(x-.46))); c=mix(c,ou*1.05,ss(.43+w,.43-w,x)); c=mix(c,es,ss(w+.026,.018,abs(x-.25))); c=mix(c,am*1.1,ss(.22+w,.22-w,x)); c=mix(c,es*.5,ss(.105+w,.105-w,x)); c=mix(c,es,ss(.88-w,.88+w,x)); c=mix(c,br,ss(1.-w,1.+w,r)); c*=mix(.55,1.,ss(.0,.22,e+(p.y<0.?.2:0.)));
 float ci2=p.y>0.?.085*(.6+.7*abs(p.x)):.030; c=mix(es*.6,c,ss(ci2*ab-px,ci2*ab+px,e)); return vec4(c,1.)*m; }
in vec2 vQ; flat in vec4 vA; out vec4 o; void main(){ o=iris(vQ,vA.x,vA.y,vA.z)*vA.w; if(o.a<.004) discard; }
