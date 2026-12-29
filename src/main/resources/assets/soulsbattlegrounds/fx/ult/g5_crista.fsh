#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// One bank of cloud: uCr = seed, height, detail, speed; uC1..3 = its tones and its lit edge; uAp = how far it has come out;
// uPu = where something shoves through it, and how much; uAb = how far it tore open in the middle, and the light through it.
uniform float uT; uniform sampler3D uN3; in vec2 vP; out vec4 o;
float ss(float a,float b,float x){ return smoothstep(a,b,x); } float qd(float x){ return x*x; }
uniform vec4 uCr; uniform vec3 uPu,uAb,uC1,uC2,uC3; uniform float uAp;
void main(){
 float dx=vP.x+.12, ad=abs(dx), g=uAb.x, fo=ad-g, vx=vP.x-sign(dx)*min(ad,g*exp(-max(fo,0.)*.45)), rg=ss(0.,.25,g); float e=uCr.z, x=vx*e+uT*uCr.w; vec2 q=vec2(x,vP.y*e);
 float a=texture(uN3,vec3(x*.16,.1,uCr.x)).r-.5, b=texture(uN3,vec3(q*.34+.2,uCr.x+uT*.004)).g-.5, c=texture(uN3,vec3(q*.95+.5,uCr.x+.4)).b-.5;
 float mo=.5+.5*sin(x*2.1+uCr.x*23.)*cos(x*.9+uCr.x*7.), ap=clamp(uAp*1.45-.45*mo,0.,1.), top=uCr.y-(1.-ap)*1.3+(a*1.15+.10*abs(vP.x))/e, d=(top-vP.y)*e+b*.85+c*.24;
 d+=(rg*.34*exp(-qd((fo-.40)/.30))*(.85+b*.2)-rg*4.2*(1.-ss(-.45,.95,fo+b*.30)))*e; d+=uPu.y*exp(-qd((vP.x-uPu.x)/.24))*(.6+b)*e; float w=fwidth(d)+.004, k=ss(0.,w,d); if(k<=0.) discard;
 // the moon catches its upper edge, more so near the middle
 float lu=exp(-dot(vP*vec2(.75,.9),vP*vec2(.75,.9))*.75); vec3 col=mix(uC2,uC1,ss(.40,.42,d+c*.5)); col=mix(col,uC3,(1.-ss(.09,.105,d))*(.25+.75*lu)); col*=mix(.55,1.,lu); col+=uC3*uAb.y*exp(-max(fo,0.)*1.6)*(.05+.80*(1.-ss(.0,.34,d+c*.4)));
 float al=k*ss(0.,.12,uAp)*ss(-2.6,-1.5,vP.y)*(1.-ss(3.,4.4,abs(vP.x))); o=vec4(col*al,al); }
