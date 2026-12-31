#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The wave of the Hakuren: one sheet that climbs, curls over and freezes in the air (from forja/rukia-remake by mod/extrair-rukia.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
uniform vec4 uF;uniform float uZ0;
const vec3 SOLD=vec3(-.669,.669,-.322);
uniform float uAl[24]; float solo(float z){ float q=clamp(z,0.,22.99); int i=int(q); return mix(uAl[i],uAl[i+1],q-float(i)); }
vec3 forma(float u,float a,float c,bool li,out float h){ float b=a/3.14159-1.; float F=uF.x-uZ0, C=max(F,.6), ab=abs(b); float nb=gn(vec3(b*2.6,1.7,3.)), nc=gn(vec3(b*7.,4.,8.)); float H=(.9+2.5*ss(1.,13.,F))*uF.w, z,y,wz; float B=max(C-1.9*H,.05), e=ss(.80,1.,ab);
 float gx=b*16.+nb*9.; float ga=pot(max(.5+.5*sin(gx),0.),1.8)*(.75+1.1*nc+.15*sin(b*5.+2.)); ga=max(ga,0.);
 if(u<.45){ float k=u/.45; float s=k*B; z=s; float mor=gn(vec3(s*.42,b*1.5,2.))+.6*gn(vec3(s*.95,b*3.1,7.)); float lh=pot(max(1.-b*b,0.),.45); y=(H*(.34+.10*k)+H*.18*pot(k,4.)+H*.34*mor*(1.-pot(k,5.)))*lh*ss(0.,.10,k); wz=z; h=0.; }
 else { vec2 Q[11]; Q[0]=mix(vec2(-2.3,.56),vec2(-1.9,-.3),e); Q[1]=mix(vec2(-1.9,.62),vec2(-1.7,0.),e); Q[2]=mix(vec2(-1.30,.90),vec2(-1.62,.45),e); Q[3]=mix(vec2(-.62,1.13),vec2(-1.05,.95),e); Q[4]=vec2(.0,1.02)-vec2(.25,.12)*e; Q[5]=vec2(.24,.76)+vec2(.20,-.34)*ga-vec2(.22,.05)*e; Q[6]=mix(vec2(-.06,.84),vec2(-.35,.86),e); Q[7]=mix(vec2(-.58,.84),vec2(-1.02,.88),e); Q[8]=mix(vec2(-1.0,.46),vec2(-1.58,.42),e); Q[9]=mix(vec2(-.74,.10),vec2(-1.68,.06),e); Q[10]=mix(vec2(-.30,-.03),vec2(-1.7,-.03),e);
  float k=(u-.45)/.55*9.; int i=int(min(floor(k),8.)); float f=k-float(i); vec2 p0=Q[i],p1=Q[i+1],p2=i<9?Q[min(i+2,10)]:Q[10],pm=Q[min(i+1,10)]; p0=Q[i]; vec2 A=Q[max(i,0)], D=Q[min(i+3,10)]; vec2 P=.5*(2.*p1+(p2-A)*f+(2.*A-5.*p1+4.*p2-D)*f*f+(3.*p1-A-3.*p2+D)*f*f*f);
  float fr=ss(.8,3.2,k)*ss(6.6,4.4,k); float su_=sin(gx)*.045*ss(1.,3.,k)*ss(8.,5.5,k); P+=vec2(.3,.8)*su_; P.y*=1.+.16*nb*ss(.0,.3,P.y); z=max(C,1.)+P.x*H; z=max(z,k<1.?0.:.05); y=P.y*H; wz=C-1.2*H; h=ga*fr; wz=clamp(wz,0.,18.); if(k<3.) wz=mix(B,wz,k/3.); }
 float wd=1.2+2.6*clamp(wz/16.,0.,1.); float x=b*wd*(1.+.09*gn(vec3(z*.5,b*2.,5.))); return vec3(x,max(y,-.04)+solo(uZ0+z),uZ0+z); }out vec3 vQ,vN,vW; out float vH; void main(){ float u=position.x,a=position.y,c=position.z,h,z; vec3 p=forma(u,a,c,false,h), pu=forma(min(u+0.00294,1.),a,c,true,z)-forma(max(u-0.00294,0.),a,c,true,z), pa=forma(u,a+0.02454,c,true,z)-forma(u,a-0.02454,c,true,z); vec3 n=cross(pa,pu); vN=n/max(length(n),1e-6); vQ=vec3(u,a,c); vH=h; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
