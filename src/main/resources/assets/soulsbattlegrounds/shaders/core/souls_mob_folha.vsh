#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The remade mobs' blows (client/luta/LutaFx), written from the approved preview by tools/mobs/remake/mod/shaders.py.

in vec3 Position, iX, iY, iZ, iO;
in vec4 A, B, C1, C2;
out vec2 U;
out vec4 a, b, c, d;
out float fr;
uniform mat4 ModelViewMat, ProjMat;
vec3 im(vec4 v) { return iX * v.x + iY * v.y + iZ * v.z + iO * v.w; }

void main() {
    vec3 position = Position;
    vec2 uv = Position.xy * .5 + .5;
    U=uv;a=A;b=B;c=C1;d=C2;fr=0.;
    vec4 w;
    float F=A.w;
if(F<.5){vec3 o=im(vec4(0,0,0,1));
    float sx=length(iX),sy=length(iY);
    vec3 R=vec3(ModelViewMat[0][0],ModelViewMat[1][0],ModelViewMat[2][0]),V=vec3(ModelViewMat[0][1],ModelViewMat[1][1],ModelViewMat[2][1]);
    float q=B.x,k=cos(q),s=sin(q);
    vec2 p=vec2(position.x*sx,position.y*sy);p=vec2(p.x*k-p.y*s,p.x*s+p.y*k);
    vec3 z=-o;
    float l=length(z),e=min(1.,l*.34/max(sx,sy));w=vec4(o+(R*p.x+V*p.y)*e+z/l*min(.35,l*.2),1.);}
else if(F<1.5)w=vec4(im(vec4(position.xy,0.,1.)),1.);
else if(F<2.5){float an=mix(B.x,B.y,uv.x),r=mix(B.z,1.,uv.y);w=vec4(im(vec4(sin(an)*r,0.,cos(an)*r,1.)),1.);}
else if(F<3.5){vec3 p0=im(vec4(0,0,0,1)),p1=im(vec4(0,0,1,1)),m=mix(p0,p1,uv.y),s=normalize(cross(p1-p0,-m)+1e-5);w=vec4(m+s*(uv.x*2.-1.)*B.x*mix(1.,B.y,uv.y),1.);}
else if(F<4.5){float an=uv.x*6.28318,r=mix(B.x,B.y,uv.y);w=vec4(im(vec4(cos(an)*r,sin(an)*r,uv.y,1.)),1.);
    vec3 n=normalize(im(vec4(cos(an),sin(an),0.,0.)));fr=abs(dot(n,normalize(-w.xyz)));}
else{float an=uv.x*6.28318,t=uv.y*3.14159;
    vec3 n=vec3(sin(t)*cos(an),cos(t),sin(t)*sin(an));w=vec4(im(vec4(n,1.)),1.);fr=abs(dot(normalize(im(vec4(n,0.))),normalize(-w.xyz)));}
gl_Position=ProjMat*ModelViewMat*w;}
