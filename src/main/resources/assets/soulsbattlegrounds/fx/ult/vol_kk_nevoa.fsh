#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Charged mist close to the ground, lit from inside by the lightning, raymarched (from forja/kakashi-remake by mod/extrair-kakashi.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso; uniform int uPassos; in vec2 vT; out vec4 o;
vec4 nz(vec3 p){ return texture(uN3,p); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform float uDia; uniform vec3 uPe; uniform vec2 uRumo; vec3 pagina(vec3 p){ p-=uPe; return vec3(p.x*uRumo.y-p.z*uRumo.x,p.y,p.x*uRumo.x+p.z*uRumo.y); }
vec3 el(float h){ vec3 k=mix(vec3(.04,.17,.85),vec3(.14,.48,1.35),ss(0.,.34,h)); k=mix(k,vec3(.52,.95,1.70),ss(.30,.62,h)); return mix(k,vec3(1.75,1.85,1.95),ss(.62,.95,h)); }
uniform vec4 uNa,uNb,uNc; void recorta(vec3 rd, inout float t0, inout float t1){ float H=uNc.x*1.5, d=abs(rd.y)<1e-5?1e-5:rd.y, a=(uPe.y-.8-uCam.y)/d, b=(uPe.y+H-uCam.y)/d; t0=max(t0,min(a,b)); t1=min(t1,max(a,b)); }
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); vec3 w0=p; p=pagina(p); float H=uNc.x; vec2 v=p.xz-uNa.xy; float r=length(v), f=uNa.w*ss(uNa.z,uNa.z*.45,r)*ss(.25,.9,r/max(uNa.z*.35,.4)+.3), al=H*(.5+.5*ss(uNa.z,0.,r));
 if(uNb.y>uNb.x&&p.z<uNb.y+.2&&p.z>uNb.x-1.5){ float id=uNc.w-uNb.z-(p.z-uNb.x)/uNb.w, w=.7+2.3*(1.-exp(-id*2.6)), q=abs(p.x-uNc.y)/w; float g=ss(1.,.15,q)*ss(0.,.10,id)*ss(.95,.12,id)*uNc.z; if(g>f){ f=g; al=H*(.55+.65*(1.-exp(-id*3.)))*(1.1-.5*q); } }
 if(f<.01||p.y>al*1.35) return; vec3 g=vec3(p.x,p.y*1.5-uT*.35,p.z)*.95/max(H,.3)*.8; g+=vec3(gn(g*.6+uT*.25),0.,gn(g*.6+5.-uT*.2))*.9; float n=gn(g*1.25)*.75+gn(g*2.9-uT*.3)*.42; float d=ss(.05,.5,f*(1.15-.75*p.y/max(al,.05))+n*1.05-.40); if(d<.01) return; D=d*1.45/H*ss(-.75,.05,p.y); vec3 q=uBola-w0; float l=uLuz/(1.+dot(q,q)*.62); float s=ss(-.45,.55,n+p.y/H*.5), ve=pot(clamp(1.-abs(gn(g*.9+vec3(uT*.7,0.,3.)))*3.2,0.,1.),4.); C=mix(vec3(.36,.50,.74),vec3(.86,.94,1.03),s)*mix(1.,.45,(1.-uDia))+vec3(.06,.36,1.20)*l*(.55+1.5*ve)+vec3(.30,.38,.35)*l*l*ve; }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 recorta(rd,t0,t1); if(t1<=t0) return; float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 float gz=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))), Lz=t1-t0; for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float sz=(float(i)+gz)/float(uPassos); t=t0+Lz*pot(sz,1.7); dt=Lz*1.7*pot(sz,.7)/float(uPassos); float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
