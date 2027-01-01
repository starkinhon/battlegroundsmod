const L={titulo:'Torre do Exame',busca:'Prévia 3D em blocos da Floresta da Morte nova do mod Souls: as árvores gigantes retorcidas, a torre do exame com a clareira da luta, o salão da última fase, o rio e a cerca com os portões. A pessoa escolhe a câmera e a hora do dia.',
horas:{dia:{n:'Dia',luz:[.82,.92,.78],fog:[.44,.56,.44],a:[.30,.50,.56],b:[.62,.72,.58],c:[.86,.92,.86],s:[.52,.60,.54],est:0,noite:.15,fr:[46,260],m1:[.34,.46,.36],m2:[.24,.36,.27],chao:[.16,.24,.16]},tarde:{n:'Fim de tarde',luz:[.92,.70,.50],fog:[.60,.46,.28],a:[.40,.34,.40],b:[.92,.66,.34],c:[1,.82,.58],s:[.62,.48,.38],est:0,noite:.5,fr:[46,260],m1:[.46,.36,.26],m2:[.32,.27,.20],chao:[.20,.18,.12]},noite:{n:'Noite',luz:[.19,.26,.32],fog:[.07,.12,.13],a:[.02,.05,.08],b:[.08,.14,.17],c:[.14,.20,.24],s:[.05,.08,.10],est:.6,noite:1,fr:[36,220],m1:[.06,.10,.11],m2:[.04,.07,.08],chao:[.03,.06,.06]}},
nuvens:.5,grama:[.42,.62,.30],folha:[.34,.54,.28],agua:[.95,.62,.34],clima:[{n:260,cor:[.66,.95,.42],vel:[.25,.12,.2],tam:.05,danca:1.8,alfa:.9,brilha:1},{n:120,cor:[.56,.50,.24],vel:[.7,-1.1,.4],tam:.13,danca:1.6,alfa:.9}],
horizonte:'a1=.05+.02*abs(sin(an*41.))+.02*abs(sin(an*17.+1.));a2=.02+.022*abs(sin(an*57.+2.))+.012*abs(sin(an*23.));',
cams:[['Altar dos pergaminhos',[.5,5.6,-95],[0,6,-114],'Um altar pra cada pergaminho. Com o do Céu e o da Terra, a parede vermelha some.',1],
['Salão',[12,10.2,-79],[-5,3,-110],'O chão da última onda de ninjas do Som, com arquibancada dos dois lados.',1],
['Câmara selada',[3.6,5,-116.5],[-2.5,4.6,-127],'Os dois baús do prêmio. Só abre quando a parede some.',1],
['Torre do Exame',[7,5,31],[0,18,-50],'A mesma torre do lugar novo da Floresta da Morte. Só existe uma.'],
['Porta',[3.5,2.8,-20],[0,10,-46],'A entrada. O salão fica logo atrás da torre.',1],
['Do alto',[46,66,14],[-4,8,-76],'Torre, salão e câmara no meio das árvores gigantes.']],
monta(){this.q=[...Array(16).keys()].map(i=>[R()*300-150,18+R()*40,R()*300-150,R()*6.28]);},
move(T){for(const [x,y,z,a] of this.q){const w=T*.3+a,r=9+4*Math.sin(a*5);peca(x+Math.cos(w)*r,y+Math.sin(T*.7+a)*2,z+Math.sin(w)*r,-w,passaro(Math.sin(T*7+a)));}
const B=Math.sin(T*3);for(let i=0;i<12;i++){const a=i*2.1,x=Math.cos(a)*(14+i)+Math.sin(T*.5+i)*2,z=Math.sin(a)*(14+i)+Math.cos(T*.4+i)*2,f=.5+.5*Math.sin(T*9+i);peca(x,1.8+Math.sin(T+i)*.7,z,T*.4+i,[[.22*f+.04,.03,.2,-.1,.03,0,hx(i%3?0x58a8d8:0xe8c050)],[.22*f+.04,.03,.2,.1,.03,0,hx(i%3?0x58a8d8:0xe8c050)]]);}}};
