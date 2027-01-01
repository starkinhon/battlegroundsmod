#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The remade mobs' blows (client/luta/LutaFx), written from the approved preview by tools/mobs/remake/mod/shaders.py.

in vec2 U;
in vec4 a, b, c, d;
in float fr;
out vec4 fragColor;
float hh(vec2 p){p=fract(p*vec2(123.34,345.45));p+=dot(p,p+34.345);return fract(p.x*p.y);}
float n2(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(hh(i),hh(i+vec2(1,0)),f.x),mix(hh(i+vec2(0,1)),hh(i+1.),f.x),f.y);}
float fb(vec2 p){return n2(p)*.53+n2(p*2.13+7.7)*.29+n2(p*4.3+3.1)*.18;}
vec3 vor(vec2 p){vec2 i=floor(p),f=fract(p);
    float A=9.,B=9.,I=0.;
    for(int y=-1;y<2;y++)for(int x=-1;x<2;x++){vec2 g=vec2(float(x),float(y)),k=i+g,o=vec2(hh(k),hh(k+31.7));
    float l=length(g+o-f);
    if(l<A){B=A;
    A=l;I=hh(k+5.5);}else if(l<B)B=l;}return vec3(A,B,I);}
void main() {
    float E=floor(a.x+.5),f=a.y,s=a.z,F=a.w,K=floor(d.w+.5),m=0.;
    vec2 p=U*2.-1.,q=p*1.6;
    float r=length(p),ra=r;
if(F<1.5){float an=atan(p.y,p.x);
if(K<.5){m=1.-r;}
else if(K<1.5){float R=.12+.78*(1.-(1.-f)*(1.-f)),w=b.y*(1.-.55*f)+.02;m=(1.-abs(r-R)/w)*step(r,1.);
    q=p*3.-normalize(p+1e-4)*f*2.4;}
else if(K<2.5){float N=b.y<1.?11.:b.y,k=(an/6.28318+.5)*N,i=floor(k),h=hh(vec2(i,s*91.)),x=abs(fract(k)-.5-(h-.5)*.4)*6.28318/N*r,L=(.35+.62*h)*(.5+.5*min(1.,f*4.)),w=(.035+.05*hh(vec2(i,s*37.)))*(1.-f*.6)*max(0.,1.-r/L);
    m=w>.001?clamp(1.-x/w,0.,1.)*smoothstep(f*.8-.1,f*.8+.15,r+.05):0.;
    m=max(m,clamp(.30-r,0.,1.)*2.4*(1.-f)*(1.-f));}
else if(K<3.5){for(int j=-1;j<2;j++){float x=p.x-float(j)*.44-.26*p.y*p.y+.10,w=.17*(1.-p.y*p.y),z=1.-abs(x)/max(w,.01);
    m=max(m,z*smoothstep(1.06-f*5.,.9-f*5.,-p.y));}m*=step(abs(p.y),1.);
    q=vec2(p.x*1.4,p.y*.8);}
else if(K<4.5){float y0=mix(.95,.02,min(1.,f*3.6)),t=abs(fract(p.x*3.+.5)*2.-1.),y=abs(p.y),L=1.-p.x*p.x*.95;
    m=smoothstep(y0+t*.34*L-.05,y0+t*.34*L+.06,y)*smoothstep(y0+.62*L+.05,y0+.34*L,y)*step(.05,L)*1.1;}
else if(K<5.5){float z=max(1.-abs(r-.9)/.05,1.-abs(r-.62)/.035);
    float k=(an/6.28318+.5)*16.+f*.8,g=step(.35,hh(vec2(floor(k),s*7.)))*step(abs(fract(k)-.5),.30)*step(abs(r-.76),.09);
    float l=max(1.-abs(abs(p.x)+abs(p.y)-.56)/.045,0.);
    m=max(max(z,g*.9),l)*step(f*-1.+.02,min(1.,f*5.)-abs(an)/3.15);}
else if(K<6.5){m=(1.-abs(p.x)/(.42*(1.-p.y*p.y)+.001))*step(abs(p.y),1.);}
else if(K<7.5){vec3 v=vor(p*3.1+s*13.);
    float l=v.y-v.x;
    m=smoothstep(.15*(1.-r),.0,l)*smoothstep(1.,.25,r)*step(r,f*6.);}
else{float x=p.x,h=(.35+.65*n2(vec2(x*5.+s*31.,s)))*(1.-x*x)*sin(min(1.,f*1.25+.12)*3.14159),y=U.y;
    m=clamp((h-y)*3.,0.,1.)*step(abs(x),1.)*smoothstep(0.,.3,y+.06);
    q=vec2(x*2.,y*1.4+f);}}
else if(F<2.5){float u=U.x,v=U.y,H=f*2.2+.28,t=smoothstep(H-.95,H-.05,u)*smoothstep(H,H-.03,u);
    m=t*smoothstep(0.,.8,v)*smoothstep(1.,.93,v)*smoothstep(0.,.10,u)*smoothstep(1.,.97,u);
    float l=sin(min(1.,u)*3.14159);m*=smoothstep(1.-.95*l-.06,1.-.55*l,v+.02);
    q=vec2(u*4.-f*2.,v*1.8);ra=v;}
else if(F<3.5){m=(1.-abs(p.x))*smoothstep(0.,.10,U.y)*smoothstep(1.,1.-.3*min(1.,b.w*9.),U.y);
    q=vec2(p.x*1.1,U.y*b.z-f*5.);ra=U.y*b.z*.3;}
else if(F<4.5){m=smoothstep(0.,.35,U.y)*smoothstep(1.,.78,U.y)*(.45+.55*(1.-fr));
    q=vec2(abs(U.x*2.-1.)*5.,U.y*b.z-f*3.);ra=U.y;}
else{m=(.30+.85*(1.-fr*fr));
    q=vec2(abs(U.x*2.-1.)*4.,U.y*3.-f);}
if(m<=.004)discard;
float n=fb(q*2.1+s*17.),A=0.,ad=0.,k=1.-smoothstep(.6,1.,f);
    vec3 o=c.rgb,c1=c.rgb,c2=d.rgb;
if(E<.5){float l=n2(vec2(q.x*.7+s*9.,(F<2.5&&F>1.5?U.y*9.:q.y*5.+q.x*3.)));
    A=smoothstep(.08+.45*f,.62,m*.8+l*.34);
    o=mix(c2,c1,smoothstep(.35,.95,m+l*.3));ad=.25*m;}
else if(E<1.5){float h=m*1.35+n*.95-.62-f*.85;
    A=smoothstep(0.,.15,h);
    o=mix(c2*.42,c2,smoothstep(.02,.2,h));
    o=mix(o,c1,smoothstep(.18,.46,h));
    o=mix(o,vec3(1.,.97,.86),smoothstep(.52,.9,h)*.8);ad=.4*smoothstep(.15,.6,h);}
else if(E<2.5){float h=m*1.2+n*.8-.58-f*.55,g=n2(vec2(q.x*9.+s*5.,q.y*3.-f*4.));
    A=smoothstep(0.,.05,h)*.94;
    o=mix(c1,c2,smoothstep(.05,.17,h));
    o=mix(o,c1,smoothstep(.68,.80,g)*.6);o*=.9+.25*n;}
else if(E<3.5){vec3 v=vor(q*2.6+s*13.);
    float h=m*1.1+v.z*.55-.42-f*.75;
    A=smoothstep(0.,.03,h);
    o=mix(c2,c1,v.z*.8+.1)*(.86+.25*v.x);
    o=mix(o,vec3(1.),smoothstep(.09,.03,v.y-v.x)*.75);ad=.08;}
else if(E<4.5){float l=n2(vec2(q.x*1.1+s*7.,q.y*6.))*.6+n*.4;
    A=m*.72*smoothstep(.40+.2*f,.70,l);
    o=mix(c2,c1,l);ad=.12;}
else if(E<5.5){float g=hh(floor(q*26.)+s),h=m*1.25+n*.95-.72-f*.6;
    A=smoothstep(0.,.3,h)*(.62+.38*g);
    o=mix(c2,c1,n*.7+g*.45-.1);}
else if(E<6.5){float l=1.-abs(2.*fb(q*1.7+vec2(s*9.,-f*3.))-1.),z=smoothstep(.72,.98,l);
    A=clamp(m*m*.95+z*m*.75,0.,1.);
    o=mix(c2,c1,smoothstep(.28,.85,m+z*.22));
    o=mix(o,vec3(1.),smoothstep(.80,1.1,m+z*.12)*.85);ad=.42;}
else if(E<7.5){float h=m*1.3+n*1.05-.78-f*.7;
    A=smoothstep(0.,.07,h);
    o=mix(c1,c2,smoothstep(.05,.24,h));
    o=mix(o,c1,smoothstep(.70,.80,n)*.55);ad=.35*(1.-smoothstep(.05,.24,h));}
else if(E<8.5){float h=m*1.15+n*.95-.78-f*.42,h2=m*1.15+fb(q*2.1+s*17.+vec2(.09,.13))*.95-.78-f*.42;
    A=smoothstep(0.,.035,h);
    o=mix(c2*.62,c2,smoothstep(.0,.25,h));
    o=mix(o,c1,smoothstep(.055,.13,h-h2)*.9);}
else if(E<9.5){float j=floor(f*13.)*5.3,l=1.-abs(2.*fb(q*1.25+s*11.+j)-1.),z=smoothstep(.86,.975,l)*smoothstep(0.,.25,m);
    A=clamp(z+m*m*.22,0.,1.);
    o=mix(c2,c1,z);
    o=mix(o,vec3(1.),z*z*.7);ad=.62;}
else if(E<10.5){float t=sin(ra*34.-f*34.+(n-.5)*3.4);
    A=m*.78*smoothstep(-.05,.55,t);
    o=mix(c2,c1,smoothstep(.2,.9,t));ad=.18;}
else if(E<11.5){float h=m*1.2+n*1.15-.9-f*.4;
    A=smoothstep(0.,.025,h);
    o=mix(c1,c2,smoothstep(.035,.075,h));}
else if(E<12.5){vec3 v=vor(q*2.1+s*13.);
    float h=m*1.2+n*.75-.6-f*.6,l=smoothstep(.20+.1*n,.03,v.y-v.x);
    A=smoothstep(0.,.05,h);
    o=mix(c2*(.7+.6*v.z),c1,l);
    o=mix(o,vec3(1.,.95,.7),l*l*.55);
    o=mix(o,c1,smoothstep(.12,.0,h));ad=.35*l;}
else if(E<15.5){float G=E<13.5?3.4:E<14.5?3.:2.8;
    vec2 z=q*G+vec2(s*17.,s*5.-f*1.4),i=floor(z);
    float h=hh(i+s),h3=hh(i+9.1);
    vec2 g=fract(z)-.5-(vec2(hh(i+3.),hh(i+4.))-.5)*.3;
    float w=h*6.28+f*5.*(h3-.5),cs=cos(w),sn=sin(w);g=vec2(g.x*cs-g.y*sn,g.x*sn+g.y*cs);
    float y=g.y/.44,l=E<13.5?.21*(1.-y*y)*(1.-.35*y)-abs(g.x):E<14.5?min(.16-abs(g.x),.26-abs(g.y)):.11*(1.-y*y)*(.8+.3*sin(y*26.))-abs(g.x);
    A=smoothstep(0.,.03,l)*smoothstep(h3*.9-.05,h3*.9+.05,m*1.35-f*.35);
    o=mix(c2,c1,h)*(g.x>0.?1.08:.84);
    if(E>13.5&&E<14.5)o=mix(o,c2,smoothstep(.03,.015,abs(g.x))*step(abs(g.y),.16)*step(.5,h3));}
else if(E<16.5){float h=m*1.1+(n-.5)*1.25-f*.55,z=fb(q*2.1+s*17.+vec2(-.22,-.34));
    A=smoothstep(.02,.62,h)*.86;
    o=mix(c2,c1,clamp(.5+(n-z)*2.1+p.y*.22*step(F,.5),0.,1.));}
else{vec3 v=vor(q*3.2+vec2(s*13.,-f));
    float R=.24+.18*v.z,e=smoothstep(.05,.02,abs(v.x-R));A=(e+.20*step(v.x,R)+.7*smoothstep(.09,.05,length(vec2(v.x-R*.5,0.)))*step(.6,v.z))*smoothstep(v.z*.8,v.z*.8+.1,m*1.4-f*.5);
    o=mix(c2,c1,e);}
A*=k*b.w;
    if(E>12.5&&E<15.5)A=min(A*1.2,1.);
    if(A<.006)discard;o*=1.+c.w;fragColor=vec4(o*A,A*(1.-ad));
}
