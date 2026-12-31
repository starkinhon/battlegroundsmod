#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The hand of the rope: three prongs that close round somebody (from forja/choso-remake by mod/extrair-choso.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform float uCh;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
uniform vec3 uB;uniform vec3 uD;uniform vec3 uP;uniform vec3 uK;uniform float uC;
uniform vec3 uSold; uniform float uLm;
vec3 sangue(vec3 w,vec3 n,float fino,float fl,float seco){ vec3 d=normalize(uCam-w); float nd=clamp(dot(n,d),0.,1.), nl=dot(n,uSold);
 float di=ss(-.45,1.,nl); vec3 c=mix(vec3(.085,.003,.010),vec3(.44,.010,.020),di*(.80+.7*fl));
 float atr=fino*(.55+.45*ss(-1.,.6,-nl)); c+=vec3(.42,.030,.022)*atr; c*=mix(.62,1.,ss(0.,.55,nd));
 vec3 r=reflect(-d,n); vec3 ceu=mix(vec3(.70,.80,.93),vec3(.42,.58,.90),ss(0.,.7,r.y)); vec3 amb=mix(vec3(.17,.15,.16),ceu,ss(-.12,.16,r.y)); amb=mix(amb,mix(vec3(.05,.04,.06),vec3(.10,.13,.24),ss(-.1,.4,r.y)),(1.-uDia));
 float fr=.035+.80*pot(1.-nd,4.2); c=mix(c,amb,fr*(1.-.85*seco)*.62);
 float s=max(dot(r,uSold),0.); float e=pot(s,150.)*1.25+pot(s,26.)*.20; c+=mix(vec3(1.,.93,.90),vec3(.55,.62,.85),(1.-uDia))*e*(1.-.92*seco);
 // janela de luz: o brilho comprido e macio de coisa molhada, do lado do céu
 c+=vec3(.50,.20,.20)*ss(.62,.80,r.y)*ss(1.,.84,r.y)*.30*(1.-seco)*(1.-.7*(1.-uDia));
 return c*mix(vec3(1.),vec3(.34,.38,.52),(1.-uDia)*.85)*uLm; }
vec3 onda(vec3 q){ return vec3(gn(q),gn(q+vec3(17.3,3.1,5.7)),gn(q+vec3(4.9,29.2,11.4))); }
vec3 ei(float u,float c){ vec3 x,y; eixos(uD,x,y); float an=c*2.0944+uC*2.2; float ab=sin(2.25*u)*.55; vec3 f=uB+uD*(u*.95-.12+.10*sin(uC*9.+c*2.)*u)+(x*cos(an+u*1.3)+y*sin(an+u*1.3))*ab; float s=c<.5?1.:c<1.5?-1.:1.; float w=-1.5708+s*(u*8.2)+c*.4; vec2 g=vec2(cos(w),sin(w)); g=sign(g)*pot(abs(g),vec2(.62)); vec3 v=uP+vec3(g.x*(.565-.02*uK.x),(.74+.24*c+.13*sin(w*.5+c*2.)*(1.-u*.4))*uK.z,g.y*.225); return mix(f,v,ss(0.,1.,clamp(uK.x*1.6-(1.-u)*.6*0.-u*.6,0.,1.))); }
 vec3 forma(float u,float a,float c,bool li,out float h){ vec3 d=normalize(ei(min(u+.012,1.),c)-ei(max(u-.012,0.),c)+1e-5),x,y; x=normalize(cross(d,vec3(.13,1.,.07))); y=cross(d,x); float r=mix(.088,.068,uK.x)*pot(max(1.-pot(u,5.),0.),.6)*(1.+.22*cos(a*2.+u*40.)+.18*gn(vec3(u*12.-uC*2.,c*3.,1.))); float ct=sin(u*46.+c*2.)*.5+.5; r*=mix(1.,max(ct*1.5-.35,0.),ss(0.,.5,uK.y)); h=ct; vec3 p=ei(u,c); p.y-=uK.y*uK.y*(.6+.5*ct); p.y=max(p.y,uCh+.03); return p+(x*cos(a)+y*sin(a))*r; }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.00543,1.),a,c,true,z)-forma(max(u-0.00543,0.),a,c,true,z), pa=forma(u,a+0.26180,c,true,z)-forma(u,a-0.26180,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
