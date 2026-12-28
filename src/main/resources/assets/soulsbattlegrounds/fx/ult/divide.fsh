#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Two ults at once: whose sky and ground each pixel is, and the clouds that roll into each other where they meet.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
uniform sampler2D uA,uB,uProf; uniform mat4 uIP,uIV; uniform float uNuvem; uniform vec3 uCam,uPA,uPB,uCor1,uCor2; uniform float uT,uDiv,uChoque; uniform sampler3D uN3; in vec2 vT; out vec4 o;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float nuvem(vec3 q){ float x=texture(uN3,q*.62).r*.58+texture(uN3,q*1.37+.31).g*.28+texture(uN3,q*2.9+.62).b*.14; return x; }
// whose side: more than zero is A's. A straight line between the two when they are even, a curve closing round the one who is losing
float lado(vec2 p, out float r){ vec2 m=(uPA.xz+uPB.xz)*.5, e=uPB.xz-uPA.xz; float D=length(e); e=D>.01?e/D:vec2(0.,1.); float L=max(D*.5,40.); r=length(p-m); return (length(p-m-e*L)-length(p-m+e*L)+uDiv*2.6*L)*sqrt(r*r+L*L)/(2.*L); }
void main(){ float z=texelFetch(uProf,ivec2(gl_FragCoord.xy),0).r; vec4 q=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 w=(uIV*vec4(q.xyz/q.w,1.)).xyz, v=w-uCam; float dist=length(v); vec3 d=v/dist; vec3 a=texture(uA,vT).rgb, b=texture(uB,vT).rgb; float r;
 // far away the ground goes with the sky behind it
 float ceu=z>=1.||w.y>uNuvem-.6&&w.y<uNuvem+5.&&dist>90.?1.:0.; vec3 c;
 if(ceu<.5){ vec2 p=(floor(w.xz*8.)+.5)/8.; float s=lado(p,r); float n=texture(uN3,vec3(p*.021,uT*.05)).r-.5, n2=texture(uN3,vec3(p*.09,uT*.13+.4)).g-.5; s+=(n*13.+n2*4.)*(1.+r*.01); float m=ss(-1.2,1.2,s), k=uChoque*(.55+.9*texture(uN3,vec3(p*.05,uT*.6)).b);
  c=mix(b,a,m); float be=exp(-abs(s)*.55); c*=1.-.45*be*uChoque; c+=(uCor1*exp(-max(s,0.)*.42)*m+uCor2*exp(-max(-s,0.)*.42)*(1.-m))*k*.42; }
 else { float h=max(uCam.y+70.,112.); float y=max(d.y,.012); vec2 p=uCam.xz+d.xz*((h-uCam.y)/y); float R=length(p-uCam.xz); p=uCam.xz+(p-uCam.xz)*(R>900.?900./R:1.); float s0=lado(p,r); float esc=1./(70.+R*.42), am=(34.+R*.34);
  // two walls of cloud rolling into each other: big round heads, a lit side and a dark side, slow
  vec3 e=vec3(d.xz*1.05/(d.y+.6),d.y*.55), t3=vec3(0.,0.,uT*.03); vec3 g=e+(texture(uN3,e*.45+t3).rgb-.5)*.34;
  float n=nuvem(g+t3), n3=texture(uN3,g*5.3+.2).r-.5; float s=s0/am+(n-.5)*2.5+n3*.16; float m=ss(-.03,.03,s);
  vec2 me=(uPA.xz+uPB.xz)*.5-uCam.xz, ei=normalize(uPB.xz-uPA.xz); vec3 pra=vec3(ei*.075*(s>0.?1.:-1.),-.03); float re=clamp((nuvem(g+t3+pra*1.7)-n)*-2.7+.40,0.,1.); float tom=mix(floor(re*4.+.5)/4.,re,.35);
  float fx=exp(-pot(abs(s0/am)*1.05,2.4))*uChoque; c=mix(b,a,m); vec3 lu=mix(uCor2,uCor1,m); vec3 nu=mix(lu*.05+vec3(.012,.008,.02),lu*.62+.05,tom*tom); float corpo=ss(1.25,.35,abs(s))*fx; c=mix(c,nu,corpo*.93);
  // the edge where they touch burns in the colour of each side
  c+=(uCor1*m+uCor2*(1.-m))*(exp(-abs(s)*13.)*1.1+exp(-abs(s)*3.4)*.3)*fx;
  // lightning jumping across, never the same twice
  float pa=floor(uT*7.), f=fract(uT*7.); vec3 j=vec3(fract(sin(pa*12.9)*437.5),fract(sin(pa*78.2)*437.5),fract(sin(pa*3.7)*437.5)); float ra=abs(texture(uN3,g*1.05+j).b-.5+(texture(uN3,g*3.7+j.yzx).r-.5)*.33); float vi=ss(.52,.62,texture(uN3,e*.5+j.zxy).g); float fi=ss(.016,.004,ra)*vi*exp(-abs(s)*1.7)*fx*(1.-f*.75); c+=mix(lu,vec3(1.),.65)*fi*2.2+lu*exp(-ra*34.)*vi*.7*exp(-abs(s)*2.2)*fx*(1.-f)*.55; }
 o=vec4(max(c,vec3(0.)),1.); }

