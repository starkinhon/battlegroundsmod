#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform int uPal; vec3 cMi(){ return uPal==1?vec3(1.62,1.12,.88):vec3(1.42,1.62,1.70); } vec3 cCo(){ return uPal==1?vec3(.92,.085,.04):uPal==2?vec3(.24,.70,.98):vec3(.03,.60,.98); } vec3 cFu(){ return uPal==1?vec3(.72,.015,.015):vec3(.01,.20,.90); }
vec4 luz(float e,float fo,float fio){ float mi=exp(-pot(e/.50,3.)), co=exp(-pot(e/.98,2.6)), ha=pot(max(1.-e/fo,0.),2.6); float ve=uPal==1?1.:0.; mi=mix(mi,exp(-pot(e/.40,2.6)),ve); vec3 c=cMi()*mi*1.5+cCo()*co*(.62+.95*fio)*(1.-.55*mi)+cMi()*fio*fio*co*mix(.55,.22,ve)+mix(cFu(),cCo(),.45)*ha*.60; return vec4(c,clamp(mi*.95+co*(mix(.50,.88,ve)+.25*fio)+ha*mix(.26,.52,ve),0.,1.)); }
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
uniform mat4 projectionMatrix,viewMatrix; uniform vec3 uA,uB; uniform vec4 uF; uniform float uH,uK,uFo,uTr; in vec3 vW; out vec4 o; void main(){ if(!gl_FrontFacing) discard; vec3 d=normalize(uB-uA), rd=normalize(vW-uCam), a=uA+d*uF.y, w=uCam-a; float L=uF.z-uF.y, r=uF.x, b=dot(rd,d), q=dot(rd,w), e=dot(d,w), de=max(1.-b*b,1e-4); float s=clamp((e-b*q)/de,0.,L), t=max(dot(a+d*s-uCam,rd),0.); s=clamp(dot(uCam+rd*t-a,d),0.,L); t=max(dot(a+d*s-uCam,rd),0.); vec3 of=(uCam+rd*t-a-d*s)/r; float p=length(of); if(p>uH) discard;
 float z=s+uF.y; vec3 n=normalize(of-rd*sqrt(max(1.-p*p,.02))), X=lado(d), Y=cross(d,X); float tw=z*(uTr>.5?.75:.42)-uK*(uTr>.5?7.:3.4); vec2 c=mat2(cos(tw),-sin(tw),sin(tw),cos(tw))*vec2(dot(n,X),dot(n,Y));
 float rr=mix(uF.w,1.,ss(0.,.8+r*2.,z)); rr*=1.+.07*sin(z*1.15-uK*26.)+.16*gn(vec3(z*.30-uK*9.,2.,5.)); float n1=gn(vec3(c*1.5,z*.42-uK*11.)), n2=gn(vec3(c*3.3+4.,z*.85-uK*17.)), n3=gn(vec3(of.x*1.6,z*.55-uK*13.,of.z*1.6+of.y));
 float f1=pot(clamp(1.-abs(n1)*2.7,0.,1.),2.4), f2=pot(clamp(1.-abs(n2)*2.8,0.,1.),3.); float ee=p/max(rr*(1.+.22*n1*ss(.3,1.,p)),.05); vec4 k=luz(ee,uH/max(rr,.6)*.86,f1*.8+f2*.55);
 float fi=pot(clamp(1.-abs(n3)*3.2,0.,1.),4.)*ss(.7,1.05,ee)*ss(2.1,1.15,ee); k.rgb+=cCo()*fi*.9+cMi()*fi*fi*.4; k.a=max(k.a,fi*.4); k*=ss(uH,uH*.72,p)*uFo; if(k.a<.003) discard; vec4 cp=projectionMatrix*viewMatrix*vec4(uCam+rd*max(t-r*.9,.1),1.); gl_FragDepth=clamp(cp.z/cp.w*.5+.5,0.,1.); o=k; }
