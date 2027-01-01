"""Lista os assets e dados do mod que nada usa mais (Stark 2026-12-31: diminuir o peso do mod).

python3 tools/peso/sobras.py [pasta do checkout] [--apagar [--sem-java]] [--iguais]

Sem opção só lista: SOBRA = nada cita o arquivo; DUVIDA = parece sobra, mas algum pedaço de nome montado no código
pode formar esse nome, olhar à mão. --apagar tira as SOBRAS (as dúvidas nunca) e repete até não achar mais nada; de um
som ele tira o evento do sounds.json, a legenda das duas línguas, os .ogg que mais ninguém toca e a linha do ModSounds
(com --sem-java os sons que têm linha no ModSounds ficam, para não mexer em código).
--iguais lista também os arquivos de conteúdo idêntico.

Como decide: junta todo texto entre aspas do Java (src/main e src/dev, sem os comentários), inclusive os montados com +
("textures/entity/" + nome vira um molde com curinga), e todo texto dos json. Um arquivo é usado se o nome dele aparece
nesses textos ou se cai numa das regras de nome montado de cada família (cada função abaixo diz onde o código monta).
É de propósito cauteloso: um nome igual em outro assunto já segura o arquivo. O que o jogo carrega sozinho pela pasta
(conquistas, receitas, tags, worldgen, dimensões, loot modifiers) fica de fora.
"""
import collections, glob, hashlib, json, os, re, sys, zlib

args = [a for a in sys.argv[1:] if not a.startswith('--')]
ROOT = os.path.abspath(args[0] if args else os.path.join(os.path.dirname(__file__), '..', '..'))
SEM_JAVA = '--sem-java' in sys.argv
MODID = 'soulsbattlegrounds'
S = os.path.join(ROOT, 'src', 'main', 'resources')
A = os.path.join(S, 'assets', MODID)
D = os.path.join(S, 'data', MODID)

# Ficam mesmo sem ninguém citar pelo nome (caminho dentro de assets/<id> ou data/<id>; o * vale qualquer coisa).
FICAM = [
    # Modo Gauntlet: outra thread está tirando e guardando inteiro; não é sobra
    'cenas/gauntlet/*', 'sounds/gauntlet/*', 'souls_arenas/vila.bin',
    # a cor da alma "inata" no inventário sai desta imagem (CrystalInventory.readHue: "textures/item/soul_" + alma)
    'textures/item/soul_inata.png',
    # o menu sorteia entre as pastas que existirem (SoulsPanorama lista a pasta)
    'textures/gui/title/souls_panorama/*',
    # licenças das fontes: têm que ir junto com elas
    'font/*-ofl.txt',
]
# Sons tocados com o nome montado: começo do nome -> onde. O resto do nome tem que ser um texto do código.
SONS_MONTADOS = {
    'bioma.': 'client/fx/BiomeAmbience.event',
    'livro_': 'client/livro/Sons (livro + "_" + nome)',
    'desafios_': 'client/livro/Sons, no ChallengeScreen ("chefe_" + chefe)',
    'clash_': 'client/fx/ClashFx.som ("nivel" + n)',
    'sukuna_aberta_': 'client/fx/ShrineOpenSound.id',
}
# Sons com nome igual a outra coisa do código, conferidos à mão: não são tocados.
SONS_CONFERIDOS = {
    'hakaizinho',  # "hakaizinho" no AtoHakaizinho e no BillsTactics é o golpe; o som é o tec_bills_hakaizinho_*
}
# Chaves de língua que outro código monta (o NeoForge, o Minecraft).
LANG_FICAM = re.compile(r'(%s\.configuration\.|gamerule\.|death\.|key\.|itemGroup\.|generator\.|biome\.)' % MODID)

# ---------- os textos do código ----------
TOK = re.compile(r'//[^\n]*|/\*.*?\*/|"""(?:\\.|[^\\])*?"""|"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])*\'|[A-Za-z_$][\w$]*|\d[\w.]*|\s+|.', re.S)
CURINGA = '\1'


def texto(t):
    return t[3:-3] if t.startswith('"""') else t[1:-1]


def le_java(src):
    """(textos, moldes) de um arquivo: molde = textos somados, com CURINGA no lugar do que não é texto."""
    toks = [t for t in TOK.findall(src) if not t.isspace() and not t.startswith(('//', '/*'))]
    lits, moldes, feitos = set(), set(), set()
    n = len(toks)
    for i, t in enumerate(toks):
        if t[0] != '"':
            continue
        s = texto(t)
        lits.add(s)
        if '%' in s:
            moldes.add(re.sub(r'%[-0-9.,]*[sdfx]', CURINGA, s))
        antes = i > 0 and toks[i - 1] == '+'
        if i in feitos or not (antes or i + 1 < n and toks[i + 1] == '+'):
            continue
        s = (CURINGA if antes else '') + s
        j = i + 1
        while j < n and toks[j] == '+':
            j += 1
            ini, fundo = j, 0
            while j < n:
                u = toks[j]
                if u in '([{':
                    fundo += 1
                elif u in ')]}':
                    if fundo == 0:
                        break
                    fundo -= 1
                elif fundo == 0 and u in '+,;:?=&|':
                    break
                j += 1
            um = toks[ini] if j == ini + 1 else ''
            if um[:1] == '"':
                s += texto(um)
                feitos.add(ini)
            elif um[:1] == "'":
                s += um[1:-1]
            else:
                s += CURINGA
        (moldes if CURINGA in s else lits).add(s)
    return lits, moldes


def strings(o):
    if isinstance(o, str):
        yield o
    elif isinstance(o, dict):
        for k, v in o.items():
            yield k
            yield from strings(v)
    elif isinstance(o, list):
        for v in o:
            yield from strings(v)


def nomes(pasta, ext, base=A):
    d = os.path.join(base, pasta)
    return sorted(os.path.relpath(f, d)[:-len(ext)].replace(os.sep, '/') for f in glob.glob(os.path.join(d, '**', '*' + ext), recursive=True))


def le_json(p):
    with open(p, encoding='utf-8') as f:
        return json.load(f)


def sem_num(n):
    return re.sub(r'_?\d+$', '', n)


class Mod:
    def __init__(self):
        self.java = {}
        for b in ('src/main/java', 'src/dev/java'):
            for f in glob.glob(os.path.join(ROOT, b, '**', '*.java'), recursive=True):
                with open(f, encoding='utf-8') as h:
                    self.java[f] = h.read()
        self.modsounds = next(f for f in self.java if f.endswith('ModSounds.java'))
        self.lits, self.moldes = set(), set()
        for f, src in self.java.items():
            if f == self.modsounds:
                continue
            l, m = le_java(src)
            self.lits |= l
            self.moldes |= m
        # cada json com os textos dele (as línguas e o sounds.json à parte: citam tudo)
        self.jsons = {}
        for f in glob.glob(os.path.join(S, '**', '*.json'), recursive=True):
            if not f.endswith('sounds.json') and os.sep + 'lang' + os.sep not in f:
                self.jsons[f] = set(strings(le_json(f)))
        self.conta = collections.Counter(s for v in self.jsons.values() for s in v)
        # os pedaços de cada texto do código: "a:b/c.png" também vale a, b/c, c
        self.t = set()
        for s in self.lits:
            self.t.add(s)
            for corte in (r'[^\w./-]+', r'[^\w.-]+', r'[^\w-]+'):
                self.t.update(re.split(corte, s))
            self.t.add(re.sub(r'\.\w+$', '', s.split('/')[-1]))
        self.rx = [(m, re.compile('.+'.join(map(re.escape, m.split(CURINGA))))) for m in self.moldes
                   if len(re.sub(r'[^A-Za-z]', '', m.replace(MODID, ''))) > 2 and not re.fullmatch(CURINGA + r'?[a-z/]*' + CURINGA + r'\.\w+', m)]
        self.sobras, self.duvidas = [], []  # (família, caminho ou nome, bytes no jar, por quê, ação)

    def molde(self, *formas):
        """O primeiro molde do código que forma um destes nomes."""
        for m, q in self.rx:
            if any(q.fullmatch(f) for f in formas):
                return m.replace(CURINGA, '*')
        return None

    def citado(self, nome, fora=None):
        """O nome está num texto do código, ou num json que não seja o próprio arquivo."""
        if nome in self.t:
            return True
        proprio = self.jsons.get(fora, ())
        return any(self.conta[k] - (k in proprio) > 0 for k in (nome, MODID + ':' + nome))

    def acha(self, familia, caminho, porque='', duvida=None, apaga=True, extra=0):
        rel = os.path.relpath(caminho, S).replace(os.sep, '/')
        dentro = '/'.join(rel.split('/')[2:])
        if any(re.fullmatch(re.escape(p).replace(r'\*', '.*'), dentro) for p in FICAM):
            return
        with open(caminho, 'rb') as f:
            b = f.read()
        kb = min(len(b), len(zlib.compress(b, 9))) + extra
        (self.duvidas if duvida else self.sobras).append((familia, rel, kb, duvida or porque, (lambda: os.remove(caminho)) if apaga else None))


# ---------- as famílias ----------
def sons(m):
    p = os.path.join(A, 'sounds.json')
    sj = le_json(p)
    arq = lambda s: (s if isinstance(s, str) else s['name']).split(':')[-1]
    donos = collections.defaultdict(set)
    for ev, d in sj.items():
        for s in d['sounds']:
            donos[arq(s)].add(ev)
    for o in nomes('sounds', '.ogg'):
        if o not in donos:
            m.acha('som', os.path.join(A, 'sounds', o + '.ogg'), 'fora do sounds.json')
    # ModSounds: a linha de cada constante (uma lista registra vários de uma vez)
    linhas = {}
    for l in m.java[m.modsounds].splitlines():
        c = re.match(r'\s*public static final [^=]*?(\w+)\s*=', l)
        for ev in re.findall(r'register\(\s*"([^"]+)"', l):
            linhas[ev] = (c.group(1) if c else None, l)
    usadas = set()
    for f, src in m.java.items():
        if f == m.modsounds:
            continue
        limpo = re.sub(r'(?m)^\s*//.*$|\s//\s.*$', '', src)
        usadas.update(re.findall(r'ModSounds\s*\.\s*([A-Z]\w*)', limpo))
        if 'import static' in limpo and 'ModSounds' in limpo:
            usadas.update(re.findall(r'\b[A-Z][A-Z0-9_]+\b', limpo))
    sombras = [s for s in ('igris', 'beru', 'tank', 'iron', 'tusk', 'kaisel', 'greed', 'bellion', 'soldado', 'mago') if s in m.t]
    mortos = {}
    for ev in sj:
        const = linhas.get(ev, (None, ''))[0]
        if const in usadas or MODID + ':' + ev in m.lits or m.conta[MODID + ':' + ev]:
            continue
        if const is None and ev in m.lits:
            continue
        if ev.startswith('gauntlet_'):
            continue  # o filme do Gauntlet diz os nomes dentro do .bin dele (ver FICAM)
        pre = next((q for q in SONS_MONTADOS if ev.startswith(q)), None)
        resto = ev[len(pre or ''):]
        if pre and (any(x in m.t for x in (resto, sem_num(resto), re.sub(r'\d+$', '', resto), '_' + ev.split('_')[-1]))
                or resto.startswith('chefe_') and resto[6:] in m.t and m.molde(resto)):
            continue
        # os oito do Jinwoo: "jinwoo_" + sombra + "_" + o quê (SombraEntity.voice)
        q = re.fullmatch(r'jinwoo_([a-z]+)_(\w+)', ev)
        if q and q.group(1) in sombras and q.group(2) in m.t:
            continue
        duvida = None
        if ev not in SONS_CONFERIDOS:
            mo = m.molde(ev)
            if pre or ev in m.lits or mo and not mo.startswith('*'):
                duvida = 'o nome aparece no código' if ev in m.lits else 'molde %s' % (mo or pre)
        mortos[ev] = duvida
    fora = {ev for ev, d in mortos.items() if d is None}
    for ev, duvida in mortos.items():
        orf = [arq(s) for s in sj[ev]['sounds'] if donos[arq(s)] <= (fora if duvida is None else fora | {ev})]
        kb = sum(os.path.getsize(os.path.join(A, 'sounds', o + '.ogg')) for o in set(orf))
        c = linhas.get(ev)
        tira = None if c and SEM_JAVA else lambda ev=ev, orf=orf, c=c: tira_som(m, ev, orf, c)
        item = ('evento de som', ev, kb, duvida or ('ModSounds.%s sem uso' % c[0] if c else 'ninguém toca'), tira)
        (m.duvidas if duvida else m.sobras).append(item)


def tira_som(m, ev, orf, const):
    p = os.path.join(A, 'sounds.json')
    sj = le_json(p)
    leg = sj.pop(ev).get('subtitle')
    # só o bloco do evento sai: o resto do arquivo fica como estava
    with open(p, encoding='utf-8') as f:
        src = f.read()
    novo = re.sub(r'(?ms)^  %s: \{.*?^  \},?\n' % re.escape(json.dumps(ev)), '', src, count=1)
    novo = re.sub(r',(\s*\}\s*)$', r'\1', novo)
    if json.loads(novo) != sj:
        raise SystemExit('sounds.json: não consegui tirar ' + ev)
    with open(p, 'w', encoding='utf-8', newline='') as f:
        f.write(novo)
    if leg and not any(d.get('subtitle') == leg for d in sj.values()):
        tira_chaves([leg])
    for o in set(orf):
        f = os.path.join(A, 'sounds', o + '.ogg')
        if os.path.exists(f):
            os.remove(f)
    if const:
        with open(m.modsounds, encoding='utf-8') as f:
            src = f.read()
        with open(m.modsounds, 'w', encoding='utf-8', newline='') as f:
            f.write(src.replace(const[1] + '\n', '', 1))


def tira_chaves(ks):
    # linha a linha: o resto do arquivo fica como estava
    for p in glob.glob(os.path.join(A, 'lang', '*.json')):
        with open(p, encoding='utf-8') as f:
            src = f.read()
        for k in ks:
            src = re.sub(r'(?m)^[ \t]*%s[ \t]*:[ \t]*"(?:[^"\\]|\\.)*",?[ \t]*\n' % re.escape(json.dumps(k)), '', src)
        src = re.sub(r',(\s*\}\s*)$', r'\1', src)
        json.loads(src)
        with open(p, 'w', encoding='utf-8', newline='') as f:
            f.write(src)


def golpes(m):
    """souls_skills/<nome>.json e animations/<nome>.json: SkillSpecs.get(nome), SubCommon.pose(quem, nome). As poses numeradas
    ("espada.lua_forma_" + n, poses[key] + (gear + 1), "pose." + quem + "." + estado) caem nos moldes ou no nome sem o número."""
    for fam, d in (('golpe', os.path.join(D, 'souls_skills')), ('animação', os.path.join(A, 'animations'))):
        for f in sorted(glob.glob(os.path.join(d, '*.json'))):
            n = os.path.basename(f)[:-5]
            # o arquivo do golpe diz o próprio nome dentro ("skill"), e a animação tem o mesmo nome do golpe: não contam
            par = os.path.join(D, 'souls_skills', n + '.json')
            if m.citado(n, par) or re.sub(r'\d+$', '', n) in m.t:
                continue
            mo = m.molde(n)
            if mo and mo.count('*') < len(mo) - 3:
                continue
            m.acha(fam, f, 'ninguém pede pelo nome')


def entidades(m):
    """textures/entity: na raiz, o nome inteiro (SoulBossRenderer, NpcRenderer, SoulSkins, Elenco, X1Arte) ou namekiano_<n>
    (BlockyRenderer). Nas pastas db, jj e naruto, <mob>_<n> e <mob>_<n>_low, um por variante que existir (NarutoMobRenderer).
    blocky: os mesmos nomes, mais <mob>.anim e <mob>_low.anim."""
    pastas = ('db', 'jj', 'naruto')
    with open(next(f for f in m.java if f.endswith('Elenco.java')), encoding='utf-8') as f:
        rostos = le_java(f.read())[0]
    for l in glob.glob(os.path.join(A, 'ui', 'missoes*.json')):
        rostos |= m.jsons[l]
    lin = os.path.join(A, 'lang', 'pt_br.json')
    rostos |= set(le_json(lin).values())
    for fam, d, ext in (('textura de entidade', 'textures/entity', '.png'), ('modelo blocky', 'blocky', '.json')):
        for n in nomes(d, ext):
            f = os.path.join(A, d, n + ext)
            t = n.split('/')
            base = re.sub(r'(_\d+)?(_low)?(\.anim)?$', '', t[-1])
            if len(t) > 1:
                if base in m.t or base.replace('jj_', '', 1) in m.t:
                    continue
            elif t[0].startswith('namekiano_') and t[0][10:].isdigit():
                continue
            elif t[0] in m.t or t[0] in rostos:
                # o mob que ganhou modelo em blocos (pasta própria) não usa mais o da raiz, a não ser como rosto na interface
                novo = any(os.path.exists(os.path.join(A, d, q, t[0] + '_0' + ext)) for q in pastas)
                if not novo or ext == '.png' and t[0] in rostos:
                    continue
            m.acha(fam, f, 'mob antigo' if len(t) == 1 else 'mob que não existe')


def interface(m):
    """textures/gui: skills/<poder>/<n>[_mundo|_serio|_g5|_gigante|_despert|_porta] (SkillIcons), livro/<poder> (PowerSelectScreen),
    ilhas/<chefe>_a e _f (Ilhas, Poses), jinwoo/[corpo/]<sombra> (Arsenal), cena, dungeon e mapa_<universo> pelo nome."""
    for n in nomes('textures/gui', '.png'):
        t = n.split('/')
        u = re.sub(r'^mapa_|_[af]$', '', t[-1])
        if t[-1] in m.t or u in m.t or t[0] == 'skills' and t[1] in m.t:
            continue
        m.acha('interface', os.path.join(A, 'textures/gui', n + '.png'), 'nenhuma tela cita')


def soltos(m):
    """Texturas avulsas, malhas (models/mesh/esc_<nome>: EscModel), clipes do Jinwoo (<sombra>_<gesto>, JwSombras) e fontes."""
    for d in ('fx', 'models', 'outfit', 'environment'):
        for n in nomes('textures/' + d, '.png'):
            # textures/fx/gojo_ink/1..12 (DomainScene)
            if n.split('/')[-1] not in m.t and not re.fullmatch(r'gojo_ink/\d+', n):
                m.acha('textura solta', os.path.join(A, 'textures', d, n + '.png'), 'nenhum código cita')
    # os efeitos de poção pelo id registrado
    for n in nomes('textures/mob_effect', '.png'):
        if n not in m.t:
            m.acha('textura solta', os.path.join(A, 'textures/mob_effect', n + '.png'), 'efeito que não existe')
    for n in nomes('models/mesh', '.bin'):
        if n not in m.t and n.replace('esc_', '', 1) not in m.t:
            m.acha('malha', os.path.join(A, 'models/mesh', n + '.bin'), 'nenhum código cita')
    for n in nomes('fx/jw/clipes', '.jwc'):
        a, _, b = n.partition('_')
        if n in m.t or a in m.t and (b in m.t or '_' + b in m.t or re.sub(r'\d$', '', '_' + b) in m.t):
            continue
        m.acha('clipe do Jinwoo', os.path.join(A, 'fx/jw/clipes', n + '.jwc'), 'nenhum código cita')
    fontes = set()
    for n in nomes('font', '.json'):
        p = os.path.join(A, 'font', n + '.json')
        fontes |= {s.split(':')[-1] for s in m.jsons[p]}
        if n not in m.t:
            m.acha('fonte', p, 'nenhum estilo usa')
    for n in nomes('font', '.ttf'):
        if n + '.ttf' not in fontes:
            m.acha('fonte', os.path.join(A, 'font', n + '.ttf'), 'fora dos json de fonte')


def shaders(m):
    """shaders/core/<nome>.json: FxShaders, ShigShaders, GgGl ("souls_gg_" + nome), "souls_ceu_" + arena, "souls_esc_" + malha; os
    .vsh e .fsh são os que os json citam. fx/ult/<nome>.vsh e .fsh: UltGl (as listas dele, "vol_" + e "cena_" + nome, "rk_" + peça)."""
    v, f = set(), set()
    for n in nomes('shaders/core', '.json'):
        p = os.path.join(A, 'shaders/core', n + '.json')
        partes = n.split('_')
        rabos = ['_'.join(partes[i:]) for i in range(1, len(partes))]
        if n not in m.t and not (m.molde(n) and any(r in m.t for r in rabos)):
            m.acha('shader', p, 'ninguém registra')
            continue
        j = le_json(p)
        v.add(j['vertex'].split(':')[-1])
        f.add(j['fragment'].split(':')[-1])
    for ext, us in (('.vsh', v), ('.fsh', f)):
        for n in nomes('shaders/core', ext):
            if n not in us:
                m.acha('shader', os.path.join(A, 'shaders/core', n + ext), 'nenhum json de shader cita')
    for ext in ('.vsh', '.fsh'):
        for n in nomes('fx/ult', ext):
            if n not in m.t and not (n.split('_')[0] in ('vol', 'cena', 'rk') and n.split('_', 1)[1] in m.t):
                m.acha('shader', os.path.join(A, 'fx/ult', n + ext), 'ninguém desenha')


def modelos(m):
    """blockstates e models/item pelo id registrado (com _spawn_egg, soul_<poder>, esfera_dragao_<n>, livro_desafios_<universo> montados), os
    modelos que eles citam, e as texturas de block, item e particle que sobram sem nenhum modelo."""
    models = {n: le_json(os.path.join(A, 'models', n + '.json')) for n in nomes('models', '.json')}
    ns = MODID + ':'
    fila, us = [], set()
    for b in nomes('blockstates', '.json'):
        p = os.path.join(A, 'blockstates', b + '.json')
        if b not in m.t:
            m.acha('blockstate', p, 'bloco que não existe')
            continue
        fila += [s[len(ns):] for s in m.jsons[p] if s.startswith(ns)]
    for n in models:
        i = n.split('/')[-1]
        if n in m.t or n.startswith('item/') and (i in m.t or i.endswith('_spawn_egg') and i[:-10] in m.t
                or re.sub(r'^(soul_|livro_desafios_|esfera_dragao_(?=\d))', '', i) in m.t or re.fullmatch(r'esfera_dragao_\d', i)):
            fila.append(n)
    while fila:
        n = fila.pop()
        if n in us or n not in models:
            continue
        us.add(n)
        fila += [s[len(ns):] for k, v in models[n].items() if k != 'textures' for s in strings(v) if s.startswith(ns)]
    tex = set()
    for n in models:
        if n not in us:
            m.acha('modelo', os.path.join(A, 'models', n + '.json'), 'nenhum bloco, item ou modelo cita')
            continue
        tex |= {v[len(ns):] for v in (models[n].get('textures') or {}).values() if isinstance(v, str) and v.startswith(ns)}
    for f in glob.glob(os.path.join(A, 'models', '**', '*.mtl'), recursive=True):
        with open(f, encoding='utf-8') as h:
            tex |= {x.split(':')[-1] for x in re.findall(r'map_Kd\s+(\S+)', h.read())}
    for p in glob.glob(os.path.join(A, 'particles', '*.json')):
        if os.path.basename(p)[:-5] not in m.t:
            m.acha('partícula', p, 'partícula que não existe')
            continue
        tex |= {'particle/' + s.split(':')[-1] for s in le_json(p).get('textures', [])}
    for d in ('block', 'item', 'particle'):
        for n in nomes('textures/' + d, '.png'):
            k = d + '/' + n
            # um texto do código só segura quando é o caminho: o id do bloco ou item é igual ao nome da textura quase sempre
            if k not in tex and k not in m.t and 'textures/' + k + '.png' not in m.lits:
                p = os.path.join(A, 'textures', k + '.png')
                m.acha('textura', p, 'nenhum modelo cita', 'molde %s' % m.molde('textures/' + k + '.png') if m.molde('textures/' + k + '.png') else None)
                if os.path.exists(p + '.mcmeta'):
                    m.acha('textura', p + '.mcmeta', 'a textura sobrou')
    for b in nomes('loot_table/blocks', '.json', D):
        if not os.path.exists(os.path.join(A, 'blockstates', b + '.json')):
            m.acha('loot', os.path.join(D, 'loot_table/blocks', b + '.json'), 'bloco que não existe')


def dados(m):
    """Arenas, estruturas, mapas, chefes, auras, cenas e baús: o código pede cada um pelo nome."""
    for d in ('souls_arenas', 'structure', 'worldmaps', 'souls_bosses', 'souls_auras', 'souls_cutscenes', 'loot_table/estruturas', 'loot_table/chests', 'loot_table/entities'):
        for f in sorted(glob.glob(os.path.join(D, d, '**', '*.*'), recursive=True)):
            n = os.path.basename(f).split('.')
            n = '.'.join(n[:-1])
            if n not in m.t and not m.citado(d.split('/')[-1] + '/' + n, f) and n != 'arenas':
                m.acha('dado', f, 'ninguém pede pelo nome')


def lingua(m):
    """Chaves: o texto inteiro, um json, um molde ("npc.x." + quem + ".gift") ou um começo guardado (KEY + nome, pick(começo, n))."""
    en = le_json(os.path.join(A, 'lang', 'en_us.json'))
    legendas = {d.get('subtitle') for d in le_json(os.path.join(A, 'sounds.json')).values()}
    comecos = tuple(s for s in m.lits if len(s) > 7 and '.' in s and not s.endswith(MODID + '.'))
    soltas = []
    abertos = [q for mo, q in ((mo, re.compile('.+'.join(map(re.escape, mo.split(CURINGA))) + r'(\..*)?')) for mo in m.moldes)
               if len(re.sub(r'[^A-Za-z]', '', mo.replace(MODID, ''))) > 2]
    for k in en:
        if k in m.t or k in m.conta or k in legendas or LANG_FICAM.match(k) or k.startswith(comecos):
            continue
        q = re.fullmatch(r'(block|item|entity|effect)\.%s\.(\w+)(\..*)?' % MODID, k)
        if q:
            i, onde = q.group(2), {'block': 'blockstates', 'item': 'models/item'}.get(q.group(1))
            if os.path.exists(os.path.join(A, onde, i + '.json')) if onde else i in m.t:
                continue
        elif any(x.fullmatch(k) for x in abertos):
            continue
        soltas.append(k)
    for k in soltas:
        m.sobras.append(('chave de língua', k, 0, repr(en[k][:50]), None))
    if soltas:
        m.sobras.append(('chave de língua', '(%d chaves, nas duas línguas)' % len(soltas), 0, '', lambda: tira_chaves(soltas)))


def iguais():
    h = collections.defaultdict(list)
    for f in glob.glob(os.path.join(S, '**', '*'), recursive=True):
        if os.path.isfile(f):
            with open(f, 'rb') as a:
                b = a.read()
            h[hashlib.sha1(b).digest()].append((len(zlib.compress(b, 9)), os.path.relpath(f, S)))
    for v in sorted((v for v in h.values() if len(v) > 1), key=lambda v: -v[0][0] * (len(v) - 1)):
        print('IGUAIS  %7.1f KB a mais  %s' % (v[0][0] * (len(v) - 1) / 1000, '  '.join(sorted(x[1] for x in v))))


FAMILIAS = (sons, golpes, entidades, interface, soltos, shaders, modelos, dados, lingua)


def roda():
    m = Mod()
    for f in FAMILIAS:
        f(m)
    return m


m = roda()
for titulo, l in (('SOBRA', m.sobras), ('DUVIDA', m.duvidas)):
    for fam, n, kb, porque, _ in l:
        print('%-6s  %7.1f KB  %-20s %s  (%s)' % (titulo, kb / 1000, fam, n, porque))
    print('%s: %d, %.1f KB' % (titulo, len(l), sum(x[2] for x in l) / 1000))
if '--iguais' in sys.argv:
    iguais()
if '--apagar' in sys.argv:
    volta = 0
    while any(x[4] for x in m.sobras) and volta < 6:
        for x in m.sobras:
            if x[4]:
                x[4]()
        volta += 1
        m = roda()
    print('apagado em %d volta(s); ainda sobram %d' % (volta, len(m.sobras)))
