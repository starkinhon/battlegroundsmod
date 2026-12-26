# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
# Junta as poses desenhadas em folha.png e nas miniaturas da página.
import json, os
os.makedirs('site/poses', exist_ok=True)
from PIL import Image,ImageDraw,ImageFont
P=json.load(open('poses.json'));f=lambda n,b=1:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),n)
W,H,T=720,600,70;im=Image.new('RGB',(4*W+50,3*(H+T)+110),'#16202b');d=ImageDraw.Draw(im)
d.text((22,24),f'{len(P)} poses-chave',font=f(44),fill='white')
for i,p in enumerate(P):
    x=10+(i%4)*(W+10);y=100+(i//4)*(H+T);c=Image.open('cel/%02d.png'%(i+1)).convert('RGB');im.paste(c,(x,y))
    d.text((x+6,y+H+10),f"{i+1}. {p['nome']}",font=f(30),fill='#ffd166' if p.get('hit') else 'white');s=f"{p['t']/20:.2f} s".replace('.',',');d.text((x+W-d.textlength(s,font=f(26,0))-8,y+H+13),s,font=f(26,0),fill='#a9b8c6')
    c.resize((360,300),Image.LANCZOS).save('site/poses/%02d.jpg'%(i+1),quality=86)
im.save('folha.png')
