#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uDia; vec3 ilumina(vec3 b, vec3 w, vec3 n, float f, float a, float s){ return b*f*mix(.38,1.,uDia)+uCorL*uLuz*.06; } vec3 neblina(vec3 c, vec3 w){ return mix(c,vec3(dot(c,vec3(.3,.55,.15))),uCinza*.25); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float seg3(vec2 p, out float a){ a=atan(p.y,p.x); float k=6.28318/3.; a=mod(a,k)-k*.5; return length(p); }
float mang(vec2 p, float g){ float c=cos(g), s=sin(g); p=mat2(c,-s,s,c)*p; float w=fwidth(p.x)+fwidth(p.y)+.004, a, r=seg3(p,a); vec2 q=vec2(cos(a),sin(a))*r; float cb=length(q-vec2(.615,0.));
 float d=max(max(.23-r,r-.50-.03*cos(a*3.+1.)),.215-cb); d=min(d,cb-.128); d=min(d,max(abs(r-.835-.03*a)-.105*max(1.-pot(abs(a+.06)/.74,2.6),-.2),.21-cb));
 return smoothstep(w,-w,d); }
uniform vec4 uOl; uniform sampler2D uSkin; flat in vec3 vC; in vec2 vP; vec3 tx(float c, float r){ return texelFetch(uSkin,ivec2((vec2(8.+c,8.+r)+.5)*vC.z),0).rgb; } in vec3 vW,vN; out vec4 o; vec3 pele(vec3 b){ return ilumina(b,vW,normalize(vN),.78,1.,2.); }
void main(){ vec2 p=vP; float ac=uOl.x, px=fwidth(p.y), ab=clamp(uOl.z/.74,0.,1.), lid=1.-2.*(1.-ab);
 if(p.y>lid){ vec3 c=mix(tx(vC.x+(p.x>0.?1.:0.),vC.y-1.),vec3(.045,.045,.05),ss(lid+.30+px,lid+.30-px,p.y)); o=vec4(neblina(pele(c),vW),1.); return; }
 vec3 sk=tx(vC.x+(p.x>0.?1.:0.),vC.y+(p.y>0.?0.:1.)); float vai=ss(.0,.22,ac); if(vai<=0.) discard;
 vec2 q=(p-vec2(uOl.w*.36,-.06))/.86; float r=length(q), w=fwidth(r)+.01; float an=atan(q.y,q.x), fi=gn(vec3(cos(an)*5.,sin(an)*5.,r*1.2))*.6+gn(vec3(cos(an)*13.,sin(an)*13.,r*2.))*.4; float som=mix(.42,1.,ss(.95,.05,p.y));
 vec3 br=pele(mix(vec3(1.12,1.12,1.14),vec3(.40,.38,.50),ss(.30,.95,p.y))); br=mix(br,vec3(dot(br,vec3(.3,.55,.15))),.45)+vec3(.05); br*=mix(vec3(1.),vec3(.72,.40,.42),ss(1.35,1.,r)*.8); br*=mix(1.,.25,ss(.86,1.,p.y));
 vec3 ir=mix(vec3(.34,.0,.012),vec3(.95,.05,.035),ss(1.,.30,r)+fi*.35); ir+=vec3(.9,.28,.12)*ac*ss(.6,.1,abs(r-.38)*3.)*(.35+.4*fi); float m=mang(q*1.06,uOl.y); vec3 c=mix(vec3(.018,.0,.004),ir*(.55+.6*ac)*mix(som,1.,.45*ac),m); c=mix(br,c,ss(1.+w,1.-w,r)); c+=ss(.15+px,.15-px,length(q-vec2(-.36,.40)))*vec3(.9)*(.4+.6*ac);
 o=vec4(neblina(mix(pele(sk),c,vai),vW),1.); }
