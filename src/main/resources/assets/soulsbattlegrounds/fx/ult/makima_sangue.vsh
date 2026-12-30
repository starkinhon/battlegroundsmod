#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Pixel blood: square drops that fly, land and stay as stains on the 16 px grid (from forja/makima-remake by extrair-makima.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uPor; in vec3 normal;
uniform sampler3D uN3; uniform float uT,uNoite,uLuz,uAlc; uniform vec3 uCam,uAmb,uBola,uCorL; const float uDark=0.; const vec3 LUAR=vec3(.25,.31,.50);
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){ float br=dot(base,vec3(.3,.55,.15)); base=mix(base,vec3(br),.35*uNoite); vec3 c=base*face*ao*uAmb;
 if(uLuz>.003){ vec3 L=uBola-wp; float d=max(length(L),.5), nl=dot(n,normalize(L)), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6); f/=1.+f*.8; c+=mix(base,vec3(br),.74)*uCorL*f*(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*.95*ao; } return c; }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec3 SOL=vec3(-.6566,.6566,-.3707);
uniform float uK,uG,uSeca; in vec4 iA,iB,iC,iD; out vec3 vN,vW,vC; void main(){ float q=uK-iA.w, s=iD.w; vec3 p; vec3 z=vec3(iC.w); float cai=0.; if(q<iB.w){ p=iA.xyz+iB.xyz*q-vec3(0.,.5*uG*q*q,0.); z*=ss(0.,.03,q); } else { cai=1.; p=iC.xyz; p.xz=(floor(p.xz*16.)+.5)/16.; float ab=ss(0.,.06,q-iB.w); z=vec3(iC.w*mix(1.,1.9+1.2*s,ab)); z.xz=max(floor(z.xz*16.+.5),1.)/16.; z.y=.018+.014*s; p.y+=z.y*.5; } z*=1.-ss(uSeca,uSeca+.7+.6*s,uPor>.5?q:uK); if(q<0.) z=vec3(0.); vC=iD.rgb*mix(1.,.82,cai); vN=normal; vW=p+position*z; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
