#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The five orbs of the Supernova, that turn into urchins as they burst (from forja/choso-remake by mod/extrair-choso.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
float hs(float n){ return fract(sin(n*127.1+311.7)*43758.5453); }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
uniform vec4 uV;uniform float uV5;uniform float uAn;uniform vec3 uH;uniform float uZ;uniform float uY;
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
float vida(float c){ return c<.5?uV.x:c<1.5?uV.y:c<2.5?uV.z:c<3.5?uV.w:uV5; } float ourico(vec3 d,float c){ float m=0.; int i0=int(floor((1.-d.y)*17.-.5)); for(int i=max(i0-4,0);i<=min(i0+5,33);i++){ float y=1.-2.*(float(i)+.5)/34., q=sqrt(1.-y*y), a=float(i)*2.39996+c*1.7; vec3 e=vec3(cos(a)*q,y,sin(a)*q); float k=max(dot(d,e),0.); m=max(m,pot(k,230.)*(.5+.9*hs(float(i)*3.1+c*9.))); } return m; }vec3 forma(float u,float a,float c,bool li,out float h){ float vi=vida(c), t=u*3.14159, A=uAn+c*1.256637; vec3 d=vec3(sin(t)*cos(a),cos(t),sin(t)*sin(a)); vec3 ce=vec3(cos(A)*1.3,uY+.07*sin(uT*3.1+c*2.),sin(A)*1.3); ce=mix(uH,ce,ss(0.,1.,vi)); vec3 tg=vec3(-sin(A),0.,cos(A)); float n=gn(d*1.5+vec3(c*7.,uT*1.6,0.)), n2=gn(d*3.8+vec3(uT*2.4,c*5.,0.)); h=n; float r=.30*(.25+.75*ss(0.,.8,vi))*step(.001,vi)*(1.+.24*n+.07*n2); float rb=pot(max(dot(d,-tg),0.),3.2)*(1.-uZ)*(1.+.5*gn(vec3(uT*2.6+c*3.,d.y*3.,1.))); vec3 p=d*r; float L=rb*.46*ss(.5,1.,vi); p-=tg*L; vec3 ra=vec3(cos(A),0.,sin(A)); p-=ra*L*L*.42; p*=1.; vec3 lat=p+tg*dot(p,-tg); p-=lat*min(rb,1.)*.45; float s=uZ>0.?ourico(d,c):0.; h+=s*uZ; p=mix(p,d*(r*(1.-.72*uZ)+s*1.45*uZ),ss(0.,.25,uZ)); return ce+p; }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.00893,1.),a,c,true,z)-forma(max(u-0.00893,0.),a,c,true,z), pa=forma(u,a+0.04363,c,true,z)-forma(u,a-0.04363,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
