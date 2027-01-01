const L={titulo:'Mar da Névoa do zero',busca:'Prévia 3D em blocos do Mar da Névoa novo do mod Souls: a ponte longa da luta sobre o mar fundo, a vila de pescadores, as torres redondas da Vila da Névoa, o farol e as pedras com pinheiros. A pessoa escolhe a câmera e a hora do dia.',
horas:{dia:{n:'Manhã de névoa',luz:[.92,.97,1.0],fog:[.76,.82,.86],a:[.50,.62,.72],b:[.76,.82,.86],c:[.90,.94,.96],s:[.62,.70,.76],est:0,noite:.12,fr:[34,235],m1:[.68,.75,.80],m2:[.60,.68,.74],chao:[.62,.71,.77]},tarde:{n:'Fim de tarde',luz:[.94,.76,.64],fog:[.90,.70,.56],a:[.50,.46,.58],b:[.96,.74,.54],c:[1,.86,.70],s:[.72,.56,.54],est:0,noite:.55,fr:[40,260],m1:[.76,.58,.52],m2:[.62,.48,.48],chao:[.66,.52,.48]},noite:{n:'Noite',luz:[.24,.29,.42],fog:[.12,.16,.24],a:[.03,.05,.11],b:[.12,.16,.25],c:[.20,.25,.36],s:[.07,.09,.16],est:.35,noite:1,fr:[45,290],m1:[.10,.13,.20],m2:[.08,.10,.17],chao:[.07,.10,.16]}},
nuvens:.45,grama:[.62,.82,.58],folha:[.52,.72,.52],agua:[1.15,.66,.50],clima:[{n:620,cor:[.90,.94,.97],vel:[1.6,.02,.5],tam:4.2,danca:1.2,alfa:.06,redondo:1,caixa:[110,26,110]},{n:300,cor:[.95,.97,1],vel:[1.2,-.1,.5],tam:.05,danca:1.4,alfa:.35}],
horizonte:'a1=.02+.05*pow(max(0.,sin(an*3.+1.)),2.)+.03*smoothstep(.72,.8,sin(an*19.))+.05*smoothstep(.85,.92,sin(an*31.+2.));a2=.008+.05*pow(max(0.,sin(an*5.+3.)),3.)+.03*smoothstep(.8,.88,sin(an*27.+1.));',
cams:[['Do alto',[-70,78,120],[0,-6,0],'A ponte liga a vila dos pescadores à Vila da Névoa por cima do mar fundo.'],
['Ponte da luta',[-34,4.5,0.5],[30,2,0.5],'156 blocos de ponte, com 13 livres de largura e água funda dos dois lados.',1],
['Do lado da ponte',[10,3,44],[0,-4,0],'Aqui um navio consegue encostar. Não tem pedra nenhuma perto.'],
['Debaixo da ponte',[-2,-7,-22],[20,-5,10],'Os arcos e os pilares até o fundo do mar.'],
['Vila das Ondas',[-80,24,40],[-114,2,10],'As casas descem o morro até o porto.'],
['Rua da vila',[-99,3,4],[-106,-1,30],'A rua desce da ponte até o porto.',1],
['Porto',[-60.5,-4.6,52.5],[-96,-5,56],'Passarelas de madeira e casas em cima da água.',1],
['Vila da Névoa',[90,17,0.5],[158,12,0],'Torres redondas com jardim no telhado e a montanha atrás.'],
['Praça da Névoa',[121,6,2],[158,14,0],'A casa do líder, com três torres ligadas.',1],
['Farol',[18,14,66],[46,14,92],'Dá pra subir por dentro até a luz.'],
['Naufrágio',[-24,-2,66],[-48,-5,90],'O que o recife deixou de um navio.'],
['Pedras no mar',[20,10,-58],[40,4,-130],'Pedras altas com pinheiros tortos.']],
monta(){this.b1=volta(arco(58,0,6.28).map(p=>[p[0]*1.05,p[1]]));this.gv=[...Array(14).keys()].map(i=>[R()*6.28,30+R()*90,14+R()*22,R()*2-1]);},
move(T){const on=(x,z)=>.10*Math.sin(T*1.1+x*.2)+.07*Math.sin(T*.8+z*.3);
for(const [x,z,w,c] of [[-58,57.5,.1],[-54.5,50,1.4,0xb8452e],[-69,40,0],[-78.5,58,1.6],[-69.5,76,.1,0x3c6a8c],[-70,86.5,1.5],[-104.5,94.5,1.5],[-92,102,.2,0xd8c9a0],[-113,106,1.5],[-144.5,84,0],[-136,101,1.5],[56,84,.7],[88,24,.6,0x54708a],[86,-22,-.5]])peca(x,-9.05+on(x,z),z,w+.05*Math.sin(T*.5+x),BARCO(c));
for(let i=0;i<4;i++){const a=i*1.57+T*.018,r=96-8*(i%2),x=Math.cos(a)*r*.55,z=(Math.sin(a)>0?1:-1)*(58+30*Math.abs(Math.sin(a)));if(i<2)peca(-20+30*Math.sin(T*.05+i*3),-9.05+on(i*20,0),i?-62:60,1.57+(Math.cos(T*.05+i*3)>0?0:3.14),BARCO(i?0xb8452e:0xe8e0cc));}
for(const [a,r,y,c] of this.gv){const w=T*.16*(c>0?1:-1)*(1.2-Math.abs(c)*.4)+a;peca(Math.cos(w)*r,y+Math.sin(T*.5+a)*2,Math.sin(w)*r*.8,-w+(c>0?0:3.14),passaro(Math.sin(T*(5+c)+a)*(Math.sin(T*.4+a)>-.2?1:.15)));}}};
