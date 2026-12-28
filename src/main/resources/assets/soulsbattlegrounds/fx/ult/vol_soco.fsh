#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The raymarched volume of this attack (half size, then laid over the picture).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso; uniform int uPassos; in vec2 vT; out vec4 o;
vec4 nz(vec3 p){ return texture(uN3,p); }
uniform vec2 uRumo; uniform vec3 uPe; vec3 deita(vec3 p){ p-=uPe; return vec3(dot(p.xz,vec2(uRumo.y,-uRumo.x)),p.y,dot(p.xz,uRumo)); } uniform float uTp; void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); p=deita(p); float z=p.z; if(z<1.||z>199.) return; float ag=uTp-1.4*(1.-pot(max(1.-z/200.,0.),.4)); if(ag<0.) return; float rd=max(.4,min(1.+.13*z,20.)), yy=1.4+.05*z; float g0=max(.75*rd,sqrt(max(rd*rd-yy*yy,0.)))*1.2; float s=p.x<0.?-1.:1., ax=abs(p.x), fo=1.-exp(-ag*1.6); float base=g0*1.02+fo*(3.+g0*.75);
 vec3 q=vec3(p.x*.045-s*uTp*.05,p.y*.05-uTp*.13,z*.036-uTp*.1+s*.21); q+=(nz(q*.6+.2).rgb-.5)*.34; float n=nz(q).r*.55+nz(q*2.2+.4).g*.3+nz(q*4.7+.7).b*.15; float cr=nz(vec3(z*.021,s*.3,.4)).g; float H=(4.5+g0*(.85+.75*ss(.35,.7,cr)))*fo*(1.-.35*ss(2.,6.,ag)); float h=max(p.y,0.), incl=base+h*.35*fo; float g=1.-abs(ax-incl)/(2.2+g0*.34*fo+h*.1)-h/max(H,.5)*.95+(n-.5)*2.3+.06-1.9*ss(2.2,6.4,ag); float de=ss(0.,.32,g)*.23; if(de<.0008) return;
 float lu=clamp((n-.36)*2.5+h/max(H,1.)*.45,0.,1.); lu=mix(floor(lu*4.+.5)/4.,lu,.35); C=mix(vec3(.4,.35,.29),vec3(.93,.88,.79),lu)*mix(1.,.82,uDark); D=de*ss(1.5,7.,t); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
