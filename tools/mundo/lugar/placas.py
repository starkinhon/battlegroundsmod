"""python3 placas.py <place> <out dir>: the place's signs, 16 pixels a block on one sheet; placas.txt: id, width, height, light, kind, x, y, name. A name is ASCII; what is painted may be Japanese."""
import sys
from PIL import Image, ImageDraw, ImageFont
lugar, out = sys.argv[1:3]; F = '/usr/share/fonts/opentype/ipafont-gothic/ipag.ttf'; S = []
def placa(nome, t, w, h, fundo, tinta, luz=(235, 200, 150), tam=None, borda=True, k='h', grosso=1):
    W, H = w * 16, h * 16; im = Image.new('RGB', (W, H), fundo); d = ImageDraw.Draw(im); d.fontmode = '1'; n = len(t); em_pe = h > w
    tam = tam or (min(W - 4, (H - 6) // n) if em_pe else min(H - 6, (W - 6) // max(1, n if ord(t[0]) > 255 else n * .5))); f = ImageFont.truetype(F, int(tam))
    for i, c in enumerate(t if em_pe else [t]):
        a = d.textbbox((0, 0), c, font=f); x = (W - a[2] - a[0]) / 2; y = (H - n * tam) / 2 + i * tam if em_pe else (H - a[3] - a[1]) / 2
        for g in range(grosso + 1): d.text((x + g, y), c, font=f, fill=tinta)
    if borda: d.rectangle((1, 1, W - 2, H - 2), outline=tinta)
    S.append((im, w, h, luz, k, nome))
MAD, TIN = (92, 62, 40), (246, 232, 200)
def deserto(): placa('YAMCHA', '千錘百煉', 4, 16, (206, 212, 226), (168, 40, 34), borda=False, grosso=3); placa('POSTO', '給水所', 5, 2, (236, 220, 184), (40, 96, 150)); placa('OFICINA', '修理', 4, 2, (60, 66, 78), (255, 200, 50)); placa('POUSADA', '宿', 2, 2, (150, 46, 40), TIN); placa('COMIDA', '飯', 2, 2, (236, 220, 184), (190, 40, 34)); placa('ARMAZEM', '雑貨', 4, 2, (226, 176, 70), (70, 40, 24))
def chuva():
    N = [('ROSA', (255, 90, 170)), ('CIANO', (80, 220, 255)), ('AMBAR', (255, 190, 70)), ('VERDE', (110, 240, 150)), ('VERM', (255, 80, 70))]
    for i, (t, w, h) in enumerate([('雨隠', 2, 5), ('鉄工', 2, 5), ('酒場', 2, 5), ('薬', 2, 2), ('宿', 2, 2), ('食堂', 2, 5), ('質屋', 2, 5), ('傘', 2, 2), ('茶', 2, 2), ('電気街', 2, 7)]): placa('N%d' % i, t, w, h, (20, 22, 32), N[i % 5][1], N[i % 5][1], k='n', grosso=1)
    for n, t in (('LAMEN', 'らーめん'), ('FERRO', '金物店'), ('ARMAS', '武器'), ('GUARDA', '傘屋')): placa(n, t, 4, 2, (34, 38, 50), (236, 214, 170), grosso=1)
    placa('AME', '雨', 5, 5, (46, 50, 62), (190, 60, 60), borda=True, grosso=3)
def nevoa():
    placa('PONTE', 'なると大橋', 2, 8, (70, 74, 80), (226, 230, 232), luz=(90, 95, 100)); placa('MAR', '波の国', 2, 8, (70, 74, 80), (226, 230, 232), luz=(90, 95, 100)); placa('KIRI', '霧', 5, 5, (58, 84, 104), (226, 236, 240), luz=(120, 160, 190), grosso=3)
    for n, t, w, c in (('PEIXE', '魚', 2, (30, 60, 110)), ('LAMEN', 'らーめん', 4, (150, 46, 40)), ('CHA', '茶', 2, (52, 92, 60)), ('BARCOS', '船大工', 4, MAD), ('SAQUE', '酒', 2, (120, 40, 36)), ('ISCA', '釣具', 3, MAD)): placa(n, t, w, 2, c, TIN, grosso=1)
    for n, t, w in (('ESPADAS', '刀鍛冶', 4), ('AGUA', '忍具', 3), ('HOSPEDARIA', '宿屋', 3), ('CACA', '霧酒場', 4)): placa(n, t, w, 2, (52, 66, 78), (214, 232, 240), luz=(150, 200, 230), grosso=1)
def jogo():
    for n, t, w, c in (('YU', 'ゆ', 2, (36, 62, 120)), ('LAMEN', 'らーめん', 4, (150, 46, 40)), ('CHA', '茶', 2, (52, 92, 60)), ('OVO', '温泉卵', 3, (196, 132, 50)), ('TOALHA', '手拭', 3, (40, 84, 120)), ('SAQUE', '酒', 2, (120, 40, 36)), ('DANGO', '団子', 3, (170, 84, 110)), ('FERRO', '鍛冶', 3, (52, 50, 58)), ('RYOKAN', '火山温泉', 6, MAD)): placa(n, t, w, 2, c, TIN, grosso=1)
def morte():
    placa('CEU', '天', 4, 4, (236, 228, 206), (40, 44, 60), grosso=2); placa('TERRA', '地', 4, 4, (52, 44, 40), (236, 228, 206), grosso=2); placa('PORTAO', '第四十四演習場', 9, 2, (92, 62, 40), TIN, grosso=1); placa('PERIGO', '立入禁止', 5, 2, (206, 176, 60), (30, 28, 30), grosso=1); placa('PROVA', '試験受付', 5, 2, (40, 74, 60), TIN, grosso=1); placa('CHA', '茶', 2, 2, (52, 92, 60), TIN)
    for i in (6, 12, 16, 20, 27, 38): placa('G%d' % i, str(i), 2, 2, (150, 146, 136), (40, 40, 44), grosso=1)
def folha():
    placa('A', 'あ', 4, 4, (54, 104, 70), (196, 44, 40), grosso=3, borda=False); placa('AN', 'ん', 4, 4, (54, 104, 70), (196, 44, 40), grosso=3, borda=False); placa('SHINOBI', '忍', 8, 4, (236, 228, 206), (40, 44, 60), tam=56, grosso=3); placa('FOLHA', '木ノ葉', 7, 3, (236, 228, 206), (40, 90, 60), grosso=2); placa('FOGO', '火', 4, 4, (236, 228, 206), (190, 40, 36), grosso=3); placa('FOGO6', '火', 6, 6, (236, 228, 206), (190, 40, 36), grosso=4)
    for n, t, w, c in (('LAMEN', '一楽', 3, (150, 46, 40)), ('FLORES', '花屋', 3, (190, 84, 120)), ('DANGO', '甘味処', 3, (170, 104, 60)), ('KUNAI', '忍具', 3, (52, 56, 68)), ('LIVROS', '本屋', 3, (46, 84, 120)), ('CHA', '茶', 2, (52, 92, 60)), ('CARNE', '焼肉', 3, (120, 40, 36)), ('ROUPA', '呉服', 3, (96, 60, 110)), ('REMEDIO', '薬', 2, (60, 110, 100)), ('DOCES', '菓子', 3, (196, 132, 50))): placa(n, t, w, 2, c, TIN, grosso=1)
def colonia():
    for i, (t, f, k) in enumerate([('焼肉酒場', (168, 40, 34), (250, 236, 200)), ('英会話', (236, 236, 230), (40, 80, 160)), ('歯科医院', (226, 236, 240), (40, 120, 110)), ('個室居酒屋', (40, 38, 44), (240, 190, 70)), ('漫画喫茶', (230, 190, 50), (40, 40, 44)), ('法律事務所', (70, 84, 110), (236, 236, 230)), ('整体', (90, 140, 90), (246, 246, 236)), ('麻雀', (52, 90, 64), (240, 220, 120))]): placa('V%d' % i, t, 2, len(t) * 2 + 1, tuple(int(c * .8) for c in f), tuple(int(c * .85) for c in k), luz=(60, 56, 50), grosso=1)
    for i, (t, w, f, k) in enumerate([('カラオケ', 8, (150, 40, 90), (240, 226, 200)), ('ホテル', 6, (60, 64, 90), (226, 200, 140)), ('ドラッグ', 8, (200, 170, 50), (150, 40, 40)), ('銀行', 4, (52, 96, 80), (230, 230, 220)), ('不動産', 6, (226, 226, 220), (40, 70, 130)), ('ラーメン', 8, (140, 40, 36), (246, 226, 170))]): placa('H%d' % i, t, w, 2, tuple(int(c * .8) for c in f), tuple(int(c * .85) for c in k), luz=(60, 56, 50), grosso=1)
    placa('TEATRO', '劇場', 8, 4, (60, 34, 30), (236, 200, 120), grosso=3); placa('FAIXA', '本日の公演は中止', 14, 2, (236, 230, 214), (40, 36, 40), luz=(230, 200, 140), grosso=1); placa('PISCINA', 'スポーツ', 8, 2, (40, 96, 150), (236, 240, 244), grosso=1)
def vale(): placa('PAZ', '和', 3, 3, (120, 122, 118), (50, 52, 52), luz=(140, 120, 80), grosso=2); placa('CHA', '茶', 2, 2, (52, 92, 60), TIN)
def vento():
    placa('VENTO', '風', 6, 6, (206, 184, 138), (150, 52, 36), luz=(190, 150, 90), grosso=3)
    for n, t, w, c in (('RAMEN', 'らーめん', 4, (150, 60, 40)), ('BONECOS', '傀儡', 3, (84, 60, 48)), ('AGUA', '水屋', 3, (50, 96, 130)), ('TECIDO', '布', 2, (160, 90, 40)), ('CHA', '茶', 2, (92, 104, 60)), ('ESPECIARIA', '香辛料', 3, (170, 100, 40)), ('POTES', '陶器', 3, (130, 74, 50)), ('REMEDIO', '薬草', 3, (70, 100, 64))): placa(n, t, w, 2, c, TIN, grosso=1)
def templos():
    placa('ROLO', '呪', 3, 3, (232, 222, 196), (30, 26, 28), grosso=2)
    placa('ESCOLA', '呪術高等専門学校', 13, 2, (58, 40, 28), (226, 190, 104), luz=(170, 140, 90), grosso=2)
    for n, t, w, c in (('AULA', '教室', 4, (58, 40, 28)), ('DOJO', '道場', 4, (58, 40, 28)), ('HONDO', '本堂', 4, (58, 40, 28)), ('ESTRELA', '薨星宮', 5, (40, 36, 52)), ('CHA', '茶', 2, (92, 104, 60)), ('AMULETO', 'お守り', 3, (150, 50, 44)), ('DANGO', '団子', 3, (120, 74, 44))): placa(n, t, w, 2, c, (230, 200, 130), grosso=1)
def zenin(): placa('ROLO', '禪', 3, 3, (232, 222, 196), (30, 26, 28), grosso=2); placa('ZENIN', '禪院', 4, 2, (58, 40, 28), (226, 190, 104), luz=(170, 140, 90), grosso=2); placa('DOJO', '道場', 4, 2, (58, 40, 28), (230, 200, 130), grosso=1)
def portas(): placa('ROLO', '蔵', 3, 3, (232, 222, 196), (30, 26, 28), grosso=2); placa('KURA', '忌庫', 4, 2, (40, 30, 30), (226, 190, 104), luz=(170, 140, 90), grosso=2)
def yasohachi(): placa('PONTE', '八十八橋', 6, 2, (54, 92, 70), (236, 238, 230), luz=(120, 130, 120), grosso=1); placa('ONIBUS', 'バス停', 3, 2, (226, 220, 200), (40, 70, 120), grosso=1); placa('ROLO', '封', 3, 3, (190, 180, 150), (130, 24, 28), grosso=2)
def detencao():
    placa('NOME', '英集少年院', 7, 2, (150, 148, 140), (34, 34, 36), luz=(120, 120, 116), grosso=1); placa('VISITA', '面会室', 3, 1, (226, 226, 220), (40, 60, 90), grosso=0); placa('CELAS', '第二宿舎', 4, 2, (60, 66, 70), (226, 226, 216), grosso=1); placa('REFEITORIO', '食堂', 3, 2, (60, 66, 70), (226, 226, 216), grosso=1); placa('GUARDA', '監視室', 3, 1, (226, 226, 220), (120, 40, 36), grosso=0)
def escola():
    placa('NOME', '杉沢第三小学校', 9, 2, (110, 104, 92), (36, 32, 30), luz=(110, 104, 92), grosso=1); placa('GINASIO', '体育館', 5, 2, (110, 104, 92), (36, 32, 30), grosso=1); placa('LOUSA', '三月十日', 7, 3, (34, 66, 54), (206, 212, 200), luz=(110, 130, 120), borda=False, tam=22); placa('LOUSA2', '自習', 7, 3, (34, 66, 54), (206, 212, 200), luz=(110, 130, 120), borda=False, tam=30)
    for i, t in enumerate(('1-1', '1-2', '2-1', '2-2', '3-1', '3-2')): placa('S%d' % i, t, 2, 1, (226, 222, 206), (40, 40, 44), grosso=0)
    placa('CIENCIA', '理科室', 3, 1, (226, 222, 206), (40, 40, 44), grosso=0); placa('MUSICA', '音楽室', 3, 1, (226, 222, 206), (40, 40, 44), grosso=0); placa('BIBLIOTECA', '図書室', 3, 1, (226, 222, 206), (40, 40, 44), grosso=0)
def negra(): placa('ROLO', '封', 3, 3, (190, 180, 150), (130, 24, 28), grosso=2)
def norte():
    placa('RR', 'RR', 4, 3, (176, 30, 34), (244, 240, 232), grosso=3)
    for n, t, w, c in (('JINGLE', 'ジングル村', 5, (70, 50, 36)), ('SOPA', 'スープ', 3, (120, 60, 40)), ('LENHA', '薪', 2, (60, 76, 60))): placa(n, t, w, 2, c, (244, 232, 204), grosso=1)
def kyoto():
    placa('ROLO', '秋', 3, 3, (232, 222, 196), (170, 50, 30), grosso=2)
    for n, t, w, c in (('CHA', '茶', 2, (92, 104, 60)), ('DOCES', '和菓子', 3, (170, 90, 100)), ('LEQUES', '扇子', 2, (60, 76, 120)), ('QUIMONO', '着物', 2, (120, 50, 90)), ('SOBA', 'そば', 2, (70, 54, 44)), ('INCENSO', '香', 2, (90, 70, 110)), ('CERAMICA', '清水焼', 3, (50, 90, 120)), ('MOMIJI', '紅葉', 2, (180, 60, 36)), ('SAQUE', '酒', 2, (44, 50, 66)), ('TOFU', '豆腐', 2, (120, 110, 80))): placa(n, t, w, 2, c, (240, 226, 190), grosso=1)
PED = (70, 76, 92)
def treino(): placa('HEROIS', '慰霊', 1, 5, (46, 52, 66), (196, 204, 220), luz=(40, 44, 60), tam=15, borda=False, grosso=0); placa('CAMPO3', '第三演習場', 8, 2, MAD, TIN, luz=(150, 120, 80))
def torre(): morte(); placa('HITO', '人', 8, 8, (150, 30, 28), (240, 196, 84), luz=(160, 110, 50), grosso=6); placa('ROLO', '忍', 3, 3, (232, 222, 196), (30, 26, 28), grosso=2)
def anjo(): chuva(); placa('PERIGO', '危険', 3, 2, (206, 176, 60), (30, 28, 30), grosso=1)
def selos(): vale(); placa('SENJU', '千手', 2, 4, (118, 120, 116), (44, 46, 46), luz=(70, 120, 70), borda=False, grosso=1); placa('UCHIHA', '団扇', 2, 4, (118, 120, 116), (150, 30, 28), luz=(140, 50, 40), borda=False, grosso=1)
def covil(): placa('X', 'X', 1, 1, MAD, TIN)
def oficina(): placa('KIN', '禁', 4, 4, (236, 226, 196), (160, 30, 28), luz=(160, 130, 80), grosso=4); placa('ROLO', '傀儡', 2, 4, (232, 222, 196), (120, 30, 30), grosso=1); placa('SASORI', '赤砂', 2, 4, (120, 34, 30), (236, 214, 170), grosso=1)
def tumulo(): placa('ZABUZA', '再不斬', 1, 3, (92, 72, 52), (30, 24, 20), luz=(60, 60, 60), borda=False, grosso=0); placa('HAKU', '白', 1, 2, (92, 72, 52), (30, 24, 20), luz=(60, 60, 60), borda=False, grosso=0)
def fonte(): placa('ABURA', '油', 3, 3, (118, 120, 110), (176, 40, 34), luz=(150, 100, 50), grosso=3); placa('ROLO', '蝦蟇', 2, 4, (232, 222, 196), (30, 26, 28), grosso=1)
def pico(): placa('ABURA', '油', 3, 3, (118, 120, 110), (176, 40, 34), luz=(150, 100, 50), grosso=3)
dict(treino=treino, torre=torre, anjo=anjo, selos=selos, covil=covil, oficina=oficina, tumulo=tumulo, fonte=fonte, pico=pico, kyoto=kyoto, picos=negra, karin=negra, sul=negra, norte=norte, paozu=negra, namek=negra, hanami=negra, dagon=negra, aldeia=negra, negra=negra, templos=templos, tumbas=templos, portas=portas, zenin=zenin, yasohachi=yasohachi, detencao=detencao, escola=escola, vento=vento, vale=vale, colonia=colonia, folha=folha, morte=morte, jogo=jogo, deserto=deserto, chuva=chuva, nevoa=nevoa).get(lugar, lambda: placa('X', 'X', 1, 1, MAD, TIN))()
W = 512; x = y = al = 0; P = []
for s in S:
    if x + s[0].width > W: x = 0; y += al; al = 0
    P.append((x, y)); x += s[0].width; al = max(al, s[0].height)
im = Image.new('RGB', (W, y + al)); [im.paste(s[0], p) for s, p in zip(S, P)]; im.save(out + '/placas.png', optimize=True)
open(out + '/placas.txt', 'w').writelines('%d %d %d %d %d %d %s %d %d %s\n' % (i, s[1], s[2], *s[3], s[4], *P[i], s[5]) for i, s in enumerate(S))
