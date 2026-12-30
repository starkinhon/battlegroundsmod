#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 vapor(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.50,.57,.67),vec3(.80,.86,.92),ss(.05,.5,s)),vec3(1.03,1.03,1.01),ss(.5,.95,s)); }
vec3 terra(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.33,.27,.21),vec3(.68,.59,.47),ss(.05,.5,s)),vec3(.98,.93,.82),ss(.5,1.,s)); }
uniform sampler2D uSkin; uniform float uFino;
// the player's own right arm and its sleeve, stretched along the smear: the shoulder at its tail, the fist at its head
vec3 pele(float u,float an){ float L=uFino>.5?14.:16., f=fract(an/6.28318+1.)*L, y=u<.42?20.5+8.*u/.42:min(28.5+3.4*(u-.42)/.5,31.5); vec3 c=vec3(0.); for(int i=0;i<3;i++){ vec2 q=vec2(40.+mod(f+float(i)*1.4,L),y); vec4 m=texture(uSkin,(q+vec2(0.,16.))/64.); c+=mix(texture(uSkin,q/64.).rgb,m.rgb,step(.3,m.a)); } return c/3.; }
in vec3 vQ,vN,vW; flat in vec2 vS; out vec4 o; void main(){ float u=vQ.x, k=vS.y, s=vS.x*50.; vec2 c=vec2(cos(vQ.y),sin(vQ.y)); float n=gn(vec3(c*4.2+s,u*1.6))*.8+gn(vec3(c*11.+s,u*3.))*.5; float corta=n+.35+u*1.6-ss(.15,1.,k)*1.5; if(u<.9&&corta<.42) discard; float l=.50+.34*vN.y+.12*vN.x+.50*n*(1.-.65*ss(.8,1.,u))-.22*(1.-ss(.35,.8,h1(vec3(vS.x,3.,1.)))); vec3 pe=pele(u,vQ.y); vec3 b=pe*mix(.45,1.02,ss(.25,.5,l)); b=mix(b,pe*1.12+.14,ss(.66,.78,l)); float br=ss(.30,.48,n)*ss(.2,.55,u)*ss(.97,.84,u); b=mix(b,vec3(1.12,1.04,.96),br*.9); if(u>.94){ vec2 q=c; float de=ss(.10,.02,abs(fract(q.x*2.)-.5)*.9)*step(q.y,.75); b=mix(pe*.62,pe*1.1+.06,ss(-.5,.8,q.y))*(1.-.45*de); } b=mix(b,vec3(1.1,1.02,.92),.8*ss(.12,0.,u)); b*=mix(1.,.5,(1.-uDia)); float al=mix(.94,.5,ss(.3,1.,k))*ss(.5,1.3,length(uCam-vW)); o=vec4(b*al,al); }
