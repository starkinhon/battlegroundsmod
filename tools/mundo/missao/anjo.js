const L={titulo:'Torre do Anjo e canos da Chuva',busca:'Prévia 3D em blocos da Vila da Chuva nova do mod Souls: as torres de ferro no meio do lago, a torre do Pain, a praça da luta e os telhados ligados por passarelas. A pessoa escolhe a câmera e a hora do dia.',
horas:{dia:{n:'Dia de chuva',luz:[.60,.66,.78],fog:[.50,.55,.66],a:[.30,.34,.44],b:[.50,.55,.66],c:[.62,.66,.76],s:[.34,.37,.48],est:0,noite:.55,fr:[60,330],m1:[.46,.50,.61],m2:[.40,.44,.55],chao:[.33,.40,.50]},tarde:{n:'Anoitecer',luz:[.36,.38,.54],fog:[.25,.27,.40],a:[.12,.13,.24],b:[.28,.28,.42],c:[.36,.36,.50],s:[.15,.16,.27],est:0,noite:.85,fr:[55,310],m1:[.22,.24,.36],m2:[.18,.19,.31],chao:[.12,.14,.24]},noite:{n:'Noite',luz:[.17,.20,.33],fog:[.09,.11,.20],a:[.03,.04,.10],b:[.10,.12,.22],c:[.16,.18,.30],s:[.05,.06,.13],est:0,noite:1,fr:[50,300],m1:[.08,.09,.17],m2:[.06,.07,.14],chao:[.04,.05,.10]}},
nuvens:.30,grama:[.5,.62,.5],folha:[.45,.58,.48],agua:[1.0,.62,.58],clima:[{n:5200,cor:[.78,.84,.96],vel:[2.2,-30,1],tam:.035,risco:1.5,alfa:.42},{n:500,cor:[.80,.85,.95],vel:[1.5,-.3,.8],tam:.5,danca:1.5,alfa:.05,redondo:1}],
horizonte:'float k=floor(an*44.),f=fract(an*44.),h=fract(sin(k*12.99)*43758.5),w=.18+.25*fract(h*7.);a1=.012+step(abs(f-.5),w)*(.03+.15*h*h)+step(abs(f-.5),w*.3)*(.05+.17*h*h);float k2=floor(an*27.+.3),f2=fract(an*27.+.3),h2=fract(sin(k2*7.17)*43758.5);a2=.006+step(abs(f2-.5),.16+.2*fract(h2*5.))*(.02+.11*h2)+step(abs(f2-.5),.05)*(.03+.16*h2);',
cams:[['Asas de papel',[20,92,-36],[0,91,-80],'As asas de papel da Konan abertas na sacada da torre do Pain.'],
['Flor de papel',[5,88.2,-59.5],[0,86.4,-68],'A flor fica no meio do lótus. Tocar nela chama as garças de papel e começa a fuga.',1],
['Da praça',[10,3,20],[0,70,-88],'Como a torre aparece pra quem está lá embaixo.',1],
['Sala da torre',[-5.5,86.7,-87.5],[-6,85.4,-98],'Atrás da sacada fica a sala com o baú.',1],
['Fosso dos canos',[-15,12,-25],[-33,-10,-47],'O fosso da salamandra, no pé da torre. A escada desce pela parede.'],
['Fundo do fosso',[-27,-19.5,-41],[-38,-15,-52],'O gás fica no fundo e a salamandra acorda quando tu chega.',1],
['Descendo',[-33.5,-5,-37],[-33,-16,-54],'Os canos despejam lá dentro.',1],
['Do alto',[-70,118,24],[-6,40,-66],'A torre e o fosso, lado a lado.']],
monta(){this.r1=volta(arco(PO+40.5,0,6.27));this.r2=volta(arco(73,0,6.27));this.pap=[...Array(70).keys()].map(i=>[R()*6.28,R()*6.28,R()]);},
move(T){for(let i=0;i<5;i++){const o=onde(this.r2,i*92+T*1.6);peca(o[0],-1.9+.05*Math.sin(T+i),o[1],o[2],BARCO(0x3a3f4a));}
for(const [a,b,c] of this.pap){const w=a+T*.25*(.6+c),r=9+c*9+2*Math.sin(T*.7+b),y=90+14*Math.sin(b+T*.12*(1+c)),f=Math.sin(T*9+b*9);peca(Math.cos(w)*r,y+Math.sin(T+b)*.6,-80+Math.sin(w)*r,-w,[[.36,.03,.3,-.17,f*.12,0,hx(0xf2f4fa)],[.36,.03,.3,.17,f*.12,0,hx(0xe2e6f0)]]);}
for(let b=0;b<4;b++){const a=T*.11+b*1.7,r=40+b*16;peca(Math.cos(a)*r,58+b*9+Math.sin(T*.4+b)*2,-50+Math.sin(a)*r,-a,URUBU(Math.sin(T*4+b)));}}};
