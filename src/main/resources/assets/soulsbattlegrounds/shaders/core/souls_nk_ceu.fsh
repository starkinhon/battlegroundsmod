#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// uR: its size (1: 66 to 106 blocks), uTom: the colour of the other side.
// uA: the middle of the tear, uK: how open, uK2: how far the cracks run, uB: lightning, how dark the sky, the light inside.
in vec3 vD;
uniform vec3 uCam, uA, uB, uTom;
uniform float uK, uK2, uT, uR;
out vec4 fragColor;
float h3(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float vn(vec3 p){ vec3 i=floor(p), f=fract(p); f=f*f*(3.-2.*f); return mix(mix(mix(h3(i),h3(i+vec3(1,0,0)),f.x),mix(h3(i+vec3(0,1,0)),h3(i+vec3(1,1,0)),f.x),f.y),
 mix(mix(h3(i+vec3(0,0,1)),h3(i+vec3(1,0,1)),f.x),mix(h3(i+vec3(0,1,1)),h3(i+vec3(1,1,1)),f.x),f.y),f.z); }
float hf(float n){ return fract(sin(n*91.7+3.1)*4375.5); }

void main(){
 vec3 d=normalize(vD); vec3 c=vec3(.02,.03,.05)*uB.y; float al=.54*uB.y;
 if(uK2>.002&&d.y>.04){
  vec2 p=uCam.xz+d.xz*((uA.y-uCam.y)/d.y)-uA.xz; p/=uR; float r=length(p), a=atan(p.y,p.x);
  float s=(a/6.28318+.5)*17., i=floor(s), f=s-i, j=mix(hf(i),hf(mod(i+1.,17.)),f), R=uK*(66.+40.*j), e=R-r;
  vec3 g=vec3(0.);
  for(int k=0;k<11;k++){ float q=float(k), b=q*.5712+hf(q)*.4, L=uK2*(95.+120.*hf(q+20.)); if(r>L) continue;
   float w=.10*(vn(vec3(r*.09,q*7.,1.))-.5)*4.*min(r*.02,1.)+.05*(abs(fract(r*.035+hf(q))-.5)-.25)*4.;
   float da=a-b-w; da=abs(mod(da+3.14159,6.28318)-3.14159); if(da>1.) continue;
   float x=da*r, h=1.9*(1.-r/L)*(.5+hf(q+4.));
   g+=vec3(1.5,1.4,1.75)*mix(vec3(1.),uTom,.35)*smoothstep(h,h*.35,x)+vec3(.42,.30,.75)*uTom*exp(-x/(h*3.+.4))*.8*(1.-r/L); }
  if(uK>.004){
   vec2 u=p*.012; float z=uT*.05;
   float n=vn(vec3(u*4.6+vec2(z,-z*.6)*3.,z*3.))*.5+vn(vec3(u*10.7-z*3.,z*4.+4.))*.3+vn(vec3(u*23.1+z*3.,9.))*.2;
   vec3 m=mix(vec3(.035,.05,.085),vec3(.30,.36,.46),smoothstep(.32,.78,n)); m+=vec3(.55,.62,.85)*uB.x*smoothstep(.35,.8,n);
   m+=vec3(.50,.58,.74)*exp(-dot(p,p)/760.)*uB.z*(.7+.6*n);
   m*=uTom; float ins=smoothstep(-.6,.6,e); c=mix(c+g,m,ins); al=mix(al,1.,ins);
   c+=vec3(1.7,1.6,2.1)*mix(vec3(1.),uTom,.35)*exp(-abs(e)*.55)+vec3(.45,.32,.85)*uTom*exp(-abs(e)*.11)*.65;
  } else c+=g;
 }
 fragColor=vec4(c,clamp(al,0.,1.));
}
