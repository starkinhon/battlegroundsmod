const SE=(()=>{const V=hx(0x1a212c),P=hx(0x17171c),F=hx(0x8f8c80),T=hx(0x5a1a1c),rodas=(w,l)=>[-1,1].flatMap(a=>[-1,1].map(b=>[.35,.75,.75,a*w/2,.38,b*l*.32,P])),luzes=(w,l,y)=>[-1,1].flatMap(a=>[[.42,.26,.08,a*w*.34,y,l/2,F],[.4,.26,.08,a*w*.36,y,-l/2,T]]);
const sedan=(c,t)=>[[2,.75,4.6,0,.8,0,hx(c)],[1.8,.7,2.5,0,1.5,-.2,V],[1.84,.1,2.3,0,1.88,-.2,hx(c)],[.12,.7,2.4,.86,1.5,-.2,hx(c)],[.12,.7,2.4,-.86,1.5,-.2,hx(c)],...rodas(2,4.6),...luzes(2,4.6,.85),...(t?[[.8,.26,.36,0,2.06,-.1,hx(0xb09a50)]]:[])],kei=c=>[[1.8,1,3.4,0,.95,0,hx(c)],[1.66,.75,2.9,0,1.8,-.1,V],[1.72,.12,2.9,0,2.2,-.1,hx(c)],[.1,.75,.3,.84,1.8,-.2,hx(c)],[.1,.75,.3,-.84,1.8,-.2,hx(c)],...rodas(1.8,3.4),...luzes(1.8,3.4,1)];
return [sedan(0x1c1f26,1),sedan(0xc4c6c6),sedan(0x7f8890),sedan(0x8a2a30),sedan(0x2c4262),sedan(0x2a5a46,1),kei(0xc8b4b8),kei(0xa4bcb4),kei(0xc6c0a8),sedan(0xd2d2cc),kei(0xbebec0),sedan(0x4a4e54),sedan(0x94805a),kei(0x6a8aa8),sedan(0x202428),sedan(0xb8bcc0)];})();
const L={titulo:'Colônia do Jogo do Abate do zero',busca:'Prévia 3D em blocos da Colônia do Jogo do Abate nova do mod Souls: a cratera da luta no meio da cidade, prédios abertos, o prédio tombado na avenida, o viaduto quebrado, o estádio, o teatro e a barreira no céu. A pessoa escolhe a câmera e a hora do dia.',
horas:{dia:{n:'Manhã na barreira',luz:[1.0,1.0,1.02],fog:[.62,.78,.80],a:[.05,.20,.62],b:[.74,.90,.72],c:[.46,.66,.86],s:[.10,.34,.70],est:0,noite:0,fr:[150,620],m1:[.14,.32,.48],m2:[.06,.18,.34],chao:[.34,.42,.46]},tarde:{n:'Céu vermelho',luz:[.98,.60,.54],fog:[.60,.24,.24],a:[.34,.06,.10],b:[.90,.44,.36],c:[.72,.34,.34],s:[.42,.12,.16],est:0,noite:.4,fr:[120,560],m1:[.40,.14,.18],m2:[.26,.07,.11],chao:[.30,.10,.12]},noite:{n:'Noite',luz:[.26,.30,.46],fog:[.07,.10,.19],a:[.01,.03,.10],b:[.08,.14,.26],c:[.14,.20,.34],s:[.04,.07,.16],est:.9,noite:1,fr:[110,520],m1:[.04,.07,.14],m2:[.02,.04,.09],chao:[.04,.05,.09]}},
nuvens:.46,grama:[.72,.88,.42],folha:[.56,.76,.38],agua:[.9,1,1],clima:[{n:360,cor:[.62,.60,.58],vel:[.8,-.5,.4],tam:.05,danca:1.4,alfa:.55}],
horizonte:'float k=floor(an*58.),f=fract(an*58.),h=fract(sin(k*12.99)*43758.5),w=.25+.22*fract(h*7.);a1=.022+step(abs(f-.5),w)*(.02+.07*h*h);float k2=floor(an*37.+.3),f2=fract(an*37.+.3),h2=fract(sin(k2*7.17)*43758.5);a2=.012+step(abs(f2-.5),.2+.24*fract(h2*5.))*(.012+.075*h2*h2)+step(abs(f2-.5),.04)*step(.7,h2)*.09;',
ceu:'if(d.y>-.02){float A=atan(d.z,d.x);for(int i=0;i<3;i++){float o=i==0?-1.95:i==1?.55:2.55,q=i==0?1.:i==1?.72:.8;float w=mod(A-o+3.14159,6.28318)-3.14159;vec2 u=vec2(w*(i==1?-1.:1.),d.y)/q;float x=u.x/.085,y=u.y/.16;vec2 l=y<1.2?vec2(0.,2.):y<1.9?vec2(-1.6,2.):y<2.5?vec2(-1.6,.6):y<3.1?vec2(-1.6,2.6):y<4.?vec2(.6,2.6):vec2(9.,9.);float t=step(l.x,x)*step(x,l.y),b=min(x-l.x,l.y-x);c=mix(c,mix(B,vec3(1.),.25)*(noite>.9?1.7:1.)*(.92+.08*sin(Time*.5+float(i))),t*(.34+.30*smoothstep(.10,.0,b)));}}',
cams:[['Do alto',[-112,112,128],[0,0,-6],'A cratera da luta no meio, com a cidade quebrada em volta.'],
['Cratera da luta',[2,9,34],[0,10,-30],'Chão plano de 30 blocos de raio, aberto pro céu, seis blocos abaixo da rua.'],
['No fundo',[14,2.8,14],[-26,12,-22],'Os prédios cortados e as placas de asfalto levantadas.',1],
['Prédio inclinado',[57,9,6],[56,40,-41],'Uma torre caiu em cima da outra e ficou apoiada nela.'],
['Prédio tombado',[-46,10,7],[-84,12,-4],'A torre de vidro atravessada na avenida. Dá pra passar por dentro.',1],
['Viaduto quebrado',[0.5,13,-54],[-24,14,-86],'Um pedaço caiu e virou rampa. Dá pra subir a pé.'],
['Em cima do viaduto',[-62,23.5,-84],[0,16,-86],'A pista parou no ar.',1],
['Tiro que atravessou',[27,17,28],[120,27,32],'Um golpe só, que furou os prédios em linha até o fim da cidade.'],
['Estádio',[62,48,62],[114,6,116],'Campo plano de 25 blocos de raio, com a arquibancada quebrada num canto.'],
['No gramado',[112,8.6,136],[112,18,84],'Serve de segundo lugar de luta.',1],
['Teatro',[24,11.5,78.5],[49,11,78.5],'O palco do julgamento, com as poltronas vermelhas.',1],
['Piscina',[-19,9,92],[-40,6,74],'O clube com o teto de vidro furado.',1],
['Pátio de contêineres',[-54,26,118],[-112,12,84],'Pilhas de contêiner e o guindaste.'],
['Avenida',[0.5,12,104],[0,13,40],'Carros largados, fios caídos e placas apagadas.',1],
['Rua',[57,9,-100],[56,14,-30],'Uma rua de trás, com poste e fio de verdade.',1],
['Telhado',[46,52,58],[0,10,-10],'Dá pra subir pelas escadas até o telhado dos prédios.']],
monta(){},
move(T){for(const [x,y,z,a,k] of D.batidos)peca(x,y,z,a,SE[k]);
for(const [x,y,z,a] of D.farol){const s=Math.sin(a),c=Math.cos(a);peca(x,y-.55,z,a,[[1.9,.62,.34,0,0,0,hx(0x22262c)],[.44,.44,.1,-.6,0,.2,hx(0x3a1414)],[.44,.44,.1,0,0,.2,Math.sin(T*3)>0?hx(0xffb030,1):hx(0x4a3410)],[.44,.44,.1,.6,0,.2,hx(0x123420)]]);}
D.fumo.slice(0,9).forEach(([x,y,z,q],n)=>{for(let i=0;i<26;i++){const k=(T*.03+i/26+n*.31)%1,s=q*(.6+k*4.2)*Math.min(1,k*8)*Math.min(1,(1-k)*5),c=.20+k*.22;peca(x+k*k*6+Math.sin(i*4+T*.2)*k*1.2,y+k*24,z+k*k*3+Math.cos(i*5)*k*1.2,i+T*.05,[[s,s*.8,s,0,0,0,[c,c,c*1.07,0]],[s*.7,s*.7,s*.8,s*.4,s*.3,.2,[c*1.15,c*1.15,c*1.22,0]]]);}});
D.kogane.forEach(([x,y,z],n)=>{const b=Math.sin(T*1.6+n)*.15,f=.35+.25*Math.sin(T*22+n);peca(x,y+b,z,T*.3+n*2,[[.62,.56,.56,0,0,0,hx(0xe9e4d6)],[.18,.2,.06,-.15,.05,.29,hx(0x15151a)],[.18,.2,.06,.15,.05,.29,hx(0x15151a)],[.3,.08,.06,0,-.17,.29,hx(0x15151a)],[.12,.34,.12,0,-.42,-.05,hx(0xcfc8b4)],[.7,.05,.3,-.62,.15+f*.3,-.1,hx(0xbfd6e4)],[.7,.05,.3,.62,.15+f*.3,-.1,hx(0xbfd6e4)],[1.5,.9,.03,0,1.05,0,hx(0x8fd8ff,1)],[1.2,.08,.05,0,1.28,0,hx(0x1a4a78)],[1.2,.08,.05,0,1.08,0,hx(0x1a4a78)],[.8,.08,.05,-.2,.88,0,hx(0x1a4a78)]]);});
for(let b=0;b<5;b++){const a=T*.09+b*1.3,r=40+b*17;peca(Math.cos(a)*r,62+b*8+Math.sin(T*.4+b)*2,Math.sin(a)*r,-a,URUBU(Math.sin(T*4+b)));}}};
