#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
float hs(float n){ return fract(sin(n*127.1+311.7)*43758.5453); }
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
uniform float uK,uQ; in vec3 vO,vN,vW; out vec4 o; void main(){ vec3 q=floor(vO*2.+.001)/2.+.25; float s; if(uQ<.5){ float Y=q.y, X=abs(q.x); if(vO.z<3.9||X>4.||Y>4.4||Y<0.) discard; float n=hs(floor(q.x*2.)*3.7+11.); float barra=step(abs(Y-1.5),.5)*step(X,3.1*ss(0.,.35,uK)+.01); float olho=step(abs(X-2.25),.3)*step(abs(Y-1.8),2.7*ss(.25,.9,uK)); float bo=step(abs(X-(3.4-.5*Y+n*.3)),.26)*step(Y,1.6)*step(.6,uK)+step(X,.3)*step(1.5,Y)*step(Y,1.5+2.2*ss(.4,1.,uK)*n*1.6); s=max(max(barra,olho),bo)-.5; } else { float al=(q.y+10.)/12.; float ve=1.-abs(gn(vec3(q.x*.30+q.z*.24,q.y*.17,q.z*.28+uQ)))*8.5; s=ve-step(uK*1.15,al)*3.-ss(.75,1.,al)*.4; } if(s<0.) discard; o=vec4(sangue(vW,normalize(vN),.22,.1,0.),1.); }
