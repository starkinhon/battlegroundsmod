#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The jet: twisted cords of blood under pressure (from forja/choso-remake by mod/extrair-choso.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
uniform vec3 uA;uniform vec3 uD;uniform vec4 uF;uniform vec4 uQ;uniform float uTo;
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
vec3 forma(float u,float a,float c,bool li,out float h){ vec3 x,y; eixos(uD,x,y); float s=mix(uF.w,uF.z,u), fl=uQ.x; float tw=a*uQ.w+s*uTo-fl*uTo*.9; float co=pot(abs(cos(tw*.5)),.75); float ca=gn(vec3(s*.55-fl*.42,2.,.5)), c2=gn(vec3(s*1.7-fl*1.3,5.,.5)); float r=uF.y*(.70+.34*co+.30*ca+.16*c2)*(1.+uQ.z*exp(-max(s,0.)*1.5)); h=co+ca*.6;
   float R=uF.y; r*=ss(uF.z,uF.z-R*7.-.3,s)*.93+.07*step(s,uF.z-.001); r*=ss(uF.w-.001,uF.w+R*2.,s);
   float ct=sin(s*(5.2/ (R*5.+.35))-fl*.9+3.*ca)*.5+.5; r*=mix(1.,max(ct*1.35-.28,0.)*(1.-uQ.y*.75),ss(0.,.45,uQ.y)); float w=ss(0.,3.,s)*R; float qx=gn(vec3(s*.30-fl*.22,8.,.5))*w*1.5, qy=gn(vec3(s*.30-fl*.22,13.,.5))*w*1.5; float de=uQ.y*uQ.y; return uA+uD*s+x*(cos(a)*r+qx)+y*(sin(a)*r+qy)-vec3(0.,de*(.5+.6*ca)*1.1,0.); }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.00217,1.),a,c,true,z)-forma(max(u-0.00217,0.),a,c,true,z), pa=forma(u,a+0.17453,c,true,z)-forma(u,a-0.17453,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
