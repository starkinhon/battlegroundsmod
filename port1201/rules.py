# Souls: Battlegrounds - regras de conversão NeoForge 1.21.1 -> Forge 1.20.1 usadas pelo convert.py.
# Cada regra é texto -> texto e tem que poder rodar de novo em código novo da main sem quebrar nada.
import json
import re

P = 'com.starkinhon.battlegroundsmod.port'

# Arquivos da main que ficam de fora do port (caminho relativo a src/main/java).
SKIP_JAVA = set()

# ---------------------------------------------------------------- recursos

DATA_PLURAL = {
    'advancement': 'advancements',
    'recipe': 'recipes',
    'loot_table': 'loot_tables',
    'structure': 'structures',
    'function': 'functions',
    'predicate': 'predicates',
    'item_modifier': 'item_modifiers',
}
TAG_PLURAL = {
    'block': 'blocks',
    'item': 'items',
    'entity_type': 'entity_types',
    'fluid': 'fluids',
    'game_event': 'game_events',
}


def access_transformer(*texts):
    """Junta os ATs (nomes oficiais) e troca campos/métodos pelos nomes SRG do 1.20.1."""
    import json
    srg = json.load(open(_os.path.join(_os.path.dirname(_os.path.abspath(__file__)), 'at-srg.json')))
    out = ['# GERADO pelo port1201/convert.py (nao editar): accesstransformer.cfg da main + accesstransformer-port.cfg, em SRG.']
    missing = []
    for text in texts:
        for raw in text.splitlines():
            line = raw.split('#')[0].strip()
            if not line:
                continue
            p = line.split()
            if len(p) >= 3 and not p[2].startswith('<init>'):
                key = p[1] + ' ' + p[2]
                if key not in srg:
                    missing.append(line)
                    continue
                out.append(p[0] + ' ' + p[1] + ' ' + srg[key] + ' # ' + p[2])
            else:
                out.append(line)
    return '\n'.join(out) + '\n', missing


def resource_path(rel):
    """Novo caminho do recurso no 1.20.1, ou None pra deixar de fora."""
    if rel in ('META-INF/accesstransformer.cfg',):
        return None
    if rel.startswith('data/soulsbattlegrounds/neoforge/biome_modifier/'):
        return None  # fase só mobs (Stark 9/12): sem maldições nascendo sozinhas no mundo normal
    if rel.startswith('data/minecraft/tags/worldgen/world_preset/'):
        return None  # fase só mobs (PortFlags): tipo de mundo Souls fora da lista  # o do port (nomes SRG) fica em port1201/resources
    parts = rel.split('/')
    if parts[0] == 'assets' and len(parts) > 3 and parts[1] == 'soulsbattlegrounds' and parts[2] == 'animations':
        parts[2] = 'souls_animations'  # fora da pasta que o GeckoLib varre (KeyframeAnimation em PORT_EDITS)
        return '/'.join(parts)
    if parts[0] == 'data' and len(parts) > 3:
        ns = parts[1]
        if ns == 'neoforge':
            parts[1] = 'forge'
        kind = parts[2]
        if kind in DATA_PLURAL:
            parts[2] = DATA_PLURAL[kind]
        elif kind == 'tags' and parts[3] in TAG_PLURAL:
            parts[3] = TAG_PLURAL[parts[3]]
        elif kind == 'neoforge':
            parts[2] = 'forge'
    return '/'.join(parts)


def _item_stack_json(obj):
    """1.21 {"id": x, "count": n} -> 1.20.1 {"item": x, "count": n} nos resultados de receita e ícones."""
    if isinstance(obj, dict):
        if 'id' in obj and isinstance(obj['id'], str) and set(obj) <= {'id', 'count', 'components'}:
            new = {'item': obj['id']}
            if 'count' in obj:
                new['count'] = obj['count']
            return new
        return {k: _item_stack_json(v) for k, v in obj.items()}
    if isinstance(obj, list):
        return [_item_stack_json(v) for v in obj]
    return obj


def _predicates_1201(obj):
    """Predicados 1.21 -> 1.20.1: items string/tag, biomes/structures singulares."""
    if isinstance(obj, list):
        return [_predicates_1201(v) for v in obj]
    if not isinstance(obj, dict):
        return obj
    out = {}
    for k, v in obj.items():
        v = _predicates_1201(v)
        if k == 'items' and isinstance(v, str):
            if v.startswith('#'):
                out['tag'] = v[1:]
            else:
                out['items'] = [v]
        elif k == 'biomes' and isinstance(v, str) and not v.startswith('#'):
            out['biome'] = v
        elif k == 'structures' and isinstance(v, str) and not v.startswith('#'):
            out['structure'] = v
        else:
            out[k] = v
    return out


# Ids que mudaram de nome depois da 1.20.1 (1.21 -> 1.20.1).
ID_BACK = {
    'minecraft:short_grass': 'minecraft:grass',
    'minecraft:turtle_scute': 'minecraft:scute',
}
DATA_VERSION_1201 = 3465


def _nbt_1201(data):
    """Estrutura .nbt: ids renomeados (string NBT = u16 + bytes) e DataVersion da 1.20.1."""
    import gzip
    import struct
    raw = gzip.decompress(data)
    for new, old in ID_BACK.items():
        a, b = new.encode(), old.encode()
        raw = raw.replace(struct.pack('>H', len(a)) + a, struct.pack('>H', len(b)) + b)
    key = b'\x03' + struct.pack('>H', 11) + b'DataVersion'
    i = raw.find(key)
    if i >= 0:
        j = i + len(key)
        raw = raw[:j] + struct.pack('>i', DATA_VERSION_1201) + raw[j + 4:]
    return gzip.compress(raw, mtime=0)


_PROVIDERS_WRAPPED = {'minecraft:uniform', 'uniform', 'minecraft:biased_to_bottom', 'biased_to_bottom',
                      'minecraft:clamped', 'clamped', 'minecraft:clamped_normal', 'clamped_normal',
                      'minecraft:trapezoid', 'trapezoid'}
_GONE_FEATURES = {'minecraft:ore_diamond_medium'}  # placed features que só existem depois da 1.20.1


def _num(v):
    return isinstance(v, (int, float)) and not isinstance(v, bool)


def _worldgen_1201(obj):
    """IntProvider/FloatProvider da 1.20.1 têm os campos dentro de "value" ({"type": "uniform", "value": {...}})."""
    if isinstance(obj, list):
        return [_worldgen_1201(v) for v in obj if not (isinstance(v, str) and v in _GONE_FEATURES)]
    if not isinstance(obj, dict):
        return obj
    obj = {k: _worldgen_1201(v) for k, v in obj.items()}
    if obj.get('type') in _PROVIDERS_WRAPPED and 'value' not in obj:
        rest = {k: v for k, v in obj.items() if k != 'type'}
        numeric = [k for k in ('min_inclusive', 'max_inclusive', 'max_exclusive', 'mean', 'min', 'max') if k in rest]
        if numeric and all(_num(rest[k]) for k in numeric):
            return {'type': obj['type'], 'value': rest}
    return obj


# Port 1.20.1: nossos personagens mais rápidos e combativos, proporcional a cada um (Stark 2026-12-09: o nosso Sukuna
# vinha andando devagarinho enquanto o do JujutsuCraft dava TP, dash e corria). Só sobe velocidade e só baixa recarga,
# nunca o contrário. Sukuna e Gojo deixam o estilo "deus" (andar calmo, sem investida nem esquiva): viram lutadores.
# Bills continua deus. Quem não está aqui (Kame, Nanami, Piccolo, Gaara, Shikamaru...) fica como é.
_AG_FAST = dict(v=0.46, andar=1.1, correr=1.8, calmo=1.05, rapido=1.85, inv=40, inv_rapido=30, ps=45, ps_chance=0.4,
                dec=4, tec=0.8, aggr=0.15, fugir=0.15)
_AG_QUICK = dict(v=0.41, andar=1.0, correr=1.55, calmo=0.95, rapido=1.6, inv=55, inv_rapido=45, ps=65, ps_chance=0.32,
                 dec=5, tec=0.9, aggr=0.08)
BOSS_AGILITY = {
    'sukuna': dict(_AG_FAST, ninja=True), 'gojo': dict(_AG_FAST, ninja=True), 'saitama': _AG_FAST, 'joy_boy': _AG_FAST,
    'toji': _AG_FAST,
    'kokushibo': _AG_QUICK, 'madara': _AG_QUICK, 'shigaraki': _AG_QUICK, 'aizen': _AG_QUICK, 'hashirama': _AG_QUICK,
    'freeza_total': _AG_QUICK, 'freeza_divino': _AG_QUICK, 'pain': _AG_QUICK, 'barbanegra': _AG_QUICK,
    'toji_divino': _AG_QUICK, 'goku': _AG_QUICK, 'vegeta': _AG_QUICK, 'sasuke': _AG_QUICK, 'naruto': _AG_QUICK,
    'itadori': _AG_QUICK, 'todo': _AG_QUICK, 'byakuya': _AG_QUICK, 'kakashi': _AG_QUICK,
    # Makima anda calma (é dela), mas decide mais rápido e parte mais pra cima
    'makima': dict(v=0.33, correr=1.15, rapido=1.15, dec=5, tec=0.85, aggr=0.15),
}


def _agility(obj, a):
    def up(sec, key, val):
        if val is not None and isinstance(obj.get(sec), dict) and key in obj[sec]:
            obj[sec][key] = max(obj[sec][key], val)

    def down(sec, key, val):
        if val is not None and isinstance(obj.get(sec), dict) and key in obj[sec]:
            obj[sec][key] = min(obj[sec][key], val)

    if a.get('ninja') and obj.get('estilo') == 'deus':
        del obj['estilo']
        inv = obj.setdefault('investida', {})
        inv.update(recargaTicks=a['inv'], distanciaMin=6, forca=max(inv.get('forca', 0), 1.6), altura=0.2)
        obj['puloDuplo'] = {'alturaMin': 2.5, 'distanciaMax': 6}
    up('atributos', 'velocidade', a.get('v'))
    up('movimento', 'velocidadeAndar', a.get('andar'))
    up('movimento', 'velocidadeCorrer', a.get('correr'))
    up('ritmo', 'velocidadeCalmo', a.get('calmo'))
    up('ritmo', 'velocidadeRapido', a.get('rapido'))
    down('ritmo', 'recargaInvestidaRapido', a.get('inv_rapido'))
    down('investida', 'recargaTicks', a.get('inv'))
    down('passoSombra', 'recargaTicks', a.get('ps'))
    up('passoSombra', 'chance', a.get('ps_chance'))
    down('percepcao', 'intervaloDecisaoTicks', a.get('dec'))
    down('reacoes', 'chanceFugirAoApanhar', a.get('fugir'))
    per = obj.get('percepcao')
    if a.get('tec') and isinstance(per, dict) and per.get('intervaloTecnicasTicks'):
        per['intervaloTecnicasTicks'] = max(20, int(per['intervaloTecnicasTicks'] * a['tec']))
    for fase in obj.get('fases', []):
        if a.get('aggr') and 'agressividade' in fase:
            fase['agressividade'] = round(min(0.95, fase['agressividade'] + a['aggr']), 3)
    return obj



def resource(rel, data):
    if rel.endswith('.nbt'):
        return _nbt_1201(data)
    if rel == 'soulsbattlegrounds.mixins.json':
        cfg = json.loads(data.decode('utf-8'))
        cfg['compatibilityLevel'] = 'JAVA_17'
        cfg['refmap'] = 'soulsbattlegrounds.refmap.json'
        for side in ('client', 'mixins', 'server'):
            if side in cfg:
                cfg[side] = [m for m in cfg[side] if m not in MIXINS_OFF]
        return json.dumps(cfg, indent=2).encode('utf-8')
    if rel.endswith(('.vsh', '.fsh', '.glsl')):
        # fog.glsl da 1.20.1: fog_distance(mat4 modelViewMat, vec3 pos, int shape)
        text = data.decode('utf-8')
        text = re.sub(r'\bfog_distance\((?!\s*ModelViewMat)', 'fog_distance(ModelViewMat, ', text)
        return text.encode('utf-8')
    if not rel.endswith('.json'):
        return data
    text = data.decode('utf-8')
    if rel.startswith('assets/') and '/shaders/core/' in rel:
        # ShaderInstance 1.20.1 só liga os atributos do formato aos nomes do shader (glBindAttribLocation) quando o
        # JSON tem "attributes"; sem isso o driver numera sozinho e, num shader que não usa todos (UV1/UV2 sem uso),
        # Normal/Color caíam no lugar errado (decay do Shigaraki preto). A 1.21 sempre liga. A lista pode ser vazia.
        try:
            obj = json.loads(text)
        except ValueError:
            obj = None
        if isinstance(obj, dict) and 'vertex' in obj and 'attributes' not in obj:
            obj['attributes'] = []
            text = json.dumps(obj, indent=4, ensure_ascii=False)
    if rel.startswith('assets/') and '/models/' in rel:
        text = text.replace('"neoforge:', '"forge:')  # loaders de modelo (obj, separate_transforms)
    _m = re.match(r'data/soulsbattlegrounds/souls_bosses/(\w+)\.json$', rel)
    if _m and _m.group(1) in BOSS_AGILITY:
        text = json.dumps(_agility(json.loads(text), BOSS_AGILITY[_m.group(1)]), indent=2, ensure_ascii=False)
    if rel.startswith('data/'):
        text = text.replace('"neoforge:', '"forge:')
        for new, old in ID_BACK.items():
            text = text.replace('"%s"' % new, '"%s"' % old)
        if '/worldgen/' in rel or '/dimension_type/' in rel or '/dimension/' in rel:
            try:
                obj = json.loads(text)
            except ValueError:
                return text.encode('utf-8')
            new = _worldgen_1201(obj)
            if new != obj:
                text = json.dumps(new, indent=2, ensure_ascii=False)
        if '/recipes/' in rel or '/advancements/' in rel or '/loot_tables/' in rel:
            try:
                obj = json.loads(text)
            except ValueError:
                return text.encode('utf-8')
            if '/recipes/' in rel and isinstance(obj.get('result'), dict):
                obj['result'] = _item_stack_json(obj['result'])
            if '/advancements/' in rel or '/loot_tables/' in rel:
                obj = _predicates_1201(obj)
            if '/advancements/' in rel:
                disp = obj.get('display')
                if isinstance(disp, dict) and isinstance(disp.get('icon'), dict):
                    disp['icon'] = _item_stack_json(disp['icon'])
            text = json.dumps(obj, indent=2, ensure_ascii=False)
    return text.encode('utf-8')


# Mixins que não entram no port (alvo não existe no 1.20.1 ou são refeitos em port1201/overrides).
MIXINS_OFF = {'ChunkMapUnloadMixin'}

# ---------------------------------------------------------------- Java

# Classes vanilla 1.21 que não existem no 1.20.1 e moram num pacote que JÁ existe no 1.20.1: vão pro pacote do port.
CLASS_MOVES = {
    'net.minecraft.client.DeltaTracker': P + '.DeltaTracker',
    'net.minecraft.network.RegistryFriendlyByteBuf': 'net.minecraft.network.FriendlyByteBuf',
    'net.minecraft.core.particles.ColorParticleOption': P + '.ColorParticleOption',
    'net.minecraft.client.gui.LayeredDraw': P + '.LayeredDraw',
    'net.minecraft.world.item.component.ItemAttributeModifiers': P + '.ItemAttributeModifiers',
    'net.minecraft.world.item.component.CustomData': P + '.CustomData',
    'net.minecraft.core.component.DataComponents': P + '.DataComponents',
    'net.minecraft.core.component.DataComponentType': P + '.DataComponentType',
    'org.joml.Matrix4fStack': P + '.Matrix4fStack',
    'net.minecraft.world.entity.EquipmentSlotGroup': P + '.EquipmentSlotGroup',
    'net.minecraft.client.resources.PlayerSkin': P + '.PlayerSkin',
    'net.minecraft.world.level.chunk.status.ChunkStatus': 'net.minecraft.world.level.chunk.ChunkStatus',
    'net.minecraft.world.level.pathfinder.PathType': 'net.minecraft.world.level.pathfinder.BlockPathTypes',
    'net.minecraft.world.item.MaceItem': P + '.MaceItem',
    'net.minecraft.world.item.component.Unbreakable': P + '.DataComponents.Unbreakable',
    'net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent': 'net.minecraftforge.event.entity.living.MobSpawnEvent',
}

SIMPLE = [
    # ResourceLocation 1.21 -> construtores do 1.20.1
    (r'\b((?:net\.minecraft\.resources\.)?)ResourceLocation\.(?:fromNamespaceAndPath|withDefaultNamespace|parse)\(', r'new \1ResourceLocation('),
    (r'ResourceLocation\.tryParse\(', 'ResourceLocation.tryParse('),
]


import os as _os

_COMPAT = _os.path.join(_os.path.dirname(_os.path.abspath(__file__)), 'compat/java')
SHIMS = set()
for _d, _, _fs in _os.walk(_COMPAT):
    for _f in _fs:
        if _f.endswith('.java'):
            SHIMS.add(_os.path.relpath(_os.path.join(_d, _f[:-5]), _COMPAT).replace(_os.sep, '.'))

# Pacotes da NeoForge que no Forge 1.20.1 têm o mesmo nome em outro lugar (quando não há shim nosso).
PREFIXES = [
    ('net.neoforged.neoforge.', 'net.minecraftforge.'),
    ('net.neoforged.fml.', 'net.minecraftforge.fml.'),
    ('net.neoforged.bus.api.', 'net.minecraftforge.eventbus.api.'),
    ('net.neoforged.api.distmarker.', 'net.minecraftforge.api.distmarker.'),
]
_NEO = re.compile(r'\bnet\.neoforged\.[a-z0-9_.]*?\.([A-Z]\w*)')


def _neo(text):
    def rep(m):
        fqn = m.group(0)
        if fqn in SHIMS:
            return fqn
        for a, b in PREFIXES:
            if fqn.startswith(a):
                return b + fqn[len(a):]
        return fqn
    return _NEO.sub(rep, text)


_DATA = re.compile(r'\.(getData|setData|hasData|removeData)\(\s*(?=(?:com\.starkinhon\.battlegroundsmod\.)?ModAttachments\.)')
_ATT_FN = {'getData': 'get', 'setData': 'set', 'hasData': 'has', 'removeData': 'remove'}


def _back_ws(text, i):
    """Volta sobre espaços; pára (devolve -1) se cruzar uma linha que termina em comentário //."""
    while i >= 0 and text[i] in ' \t\r\n':
        if text[i] == '\n':
            line_start = text.rfind('\n', 0, i) + 1
            if '//' in text[line_start:i]:
                return -1
        i -= 1
    return i


def _receiver_start_raw(text, end):
    """Início da expressão que termina em text[end-1] (o que vem antes de '.getData(')."""
    i = end - 1
    while True:
        while i >= 0 and text[i] in ' \t\r\n':
            i -= 1
        if i < 0:
            return 0
        c = text[i]
        if c == ')' or c == ']':
            close, open_ = c, '(' if c == ')' else '['
            depth = 0
            while i >= 0:
                if text[i] == close:
                    depth += 1
                elif text[i] == open_:
                    depth -= 1
                    if depth == 0:
                        break
                i -= 1
            i -= 1
            # chamada de método: o nome antes do '('
            j = i
            while j >= 0 and (text[j].isalnum() or text[j] in '_$'):
                j -= 1
            if j < i:
                i = j
            k = _back_ws(text, i)
            if k >= 0 and text[k] == '.':
                i = k - 1
                continue
            return i + 1
        if c.isalnum() or c in '_$':
            j = i
            while j >= 0 and (text[j].isalnum() or text[j] in '_$'):
                j -= 1
            k = _back_ws(text, j)
            if k >= 0 and text[k] == '.':
                i = k - 1
                continue
            return j + 1
        return i + 1


def _receiver_start(text, end):
    i = _receiver_start_raw(text, end)
    m = re.search(r'\bnew\s+$', text[max(0, i - 20):i])
    return i - len(m.group(0)) if m else i


def _attachments(text):
    out = []
    pos = 0
    for m in _DATA.finditer(text):
        start = _receiver_start(text, m.start())
        if start < pos:
            continue
        recv = text[start:m.start()]
        out.append(text[pos:start])
        out.append(P + '.Att.' + _ATT_FN[m.group(1)] + '(' + recv.strip() + ', ')
        pos = m.end()
    out.append(text[pos:])
    return ''.join(out)


def _close_paren(text, i):
    """text[i] == '(' -> índice logo depois do ')' que fecha (pula strings e chars)."""
    depth = 0
    n = len(text)
    while i < n:
        c = text[i]
        if c == '"' or c == "'":
            q = c
            i += 1
            while i < n and text[i] != q:
                if text[i] == '\\':
                    i += 1
                i += 1
        elif c == '(':
            depth += 1
        elif c == ')':
            depth -= 1
            if depth == 0:
                return i + 1
        i += 1
    return n


_CHAIN = re.compile(r'(?:\s|//[^\n]*\n|/\*.*?\*/)*\.\s*([A-Za-z_]\w*)\s*\(', re.S)
_ADDV = re.compile(r'\.\s*addVertex\s*\(')
VX = P + '.VX'


def _vertices(text):
    out = []
    pos = 0
    for m in _ADDV.finditer(text):
        if m.start() < pos:
            continue
        start = _receiver_start(text, m.start())
        recv = text[start:m.start()].strip()
        if not recv or recv in ('this', 'super'):
            continue
        open_i = m.end() - 1
        end = _close_paren(text, open_i)
        args = text[open_i + 1:end - 1]
        # cadeia .setColor(...).setUv(...)...
        j = end
        while True:
            c = _CHAIN.match(text, j)
            if not c:
                break
            j = _close_paren(text, c.end() - 1)
        out.append(text[pos:start])
        tail = text[end:j]
        out.append(VX + '.v(' + recv + ', ' + args + ')' + tail + ('.endVertex()' if tail.strip() else '.pending()'))
        pos = j
    out.append(text[pos:])
    return ''.join(out)


_SETTERS = r'(setColor|setUv|setUv1|setUv2|setOverlay|setLight|setNormal|setWhiteAlpha)'


def _loose_setters(text):
    """x.setColor(...); solto (x é VertexConsumer/BufferBuilder) -> VX.last(x).setColor(...);"""
    names = set(re.findall(r'\b(?:VertexConsumer|BufferBuilder)\s+(\w+)\s*[;,)=]', text)) - {'this', 'super'}
    if not names:
        return text
    alt = '|'.join(sorted(names))
    text = re.sub(r'\breturn\s+(' + alt + r')\s*\.\s*' + _SETTERS + r'\(([^;]*)\);',
                  lambda m: VX + '.last(' + m.group(1) + ').' + m.group(2) + '(' + m.group(3) + '); return this;', text)
    text = re.sub(r'(?<![\w.)\]])(' + alt + r')\s*\.\s*' + _SETTERS + r'\(', VX + r'.last(\1).\2(', text)
    return text


def _render(text):
    if 'addVertex' in text:
        text = _vertices(text)
    if re.search(r'\.\s*' + _SETTERS + r'\(', text):
        text = _loose_setters(text)
    text = re.sub(r'(?:com\.mojang\.blaze3d\.vertex\.)?Tesselator\.getInstance\(\)\s*\.begin\(', VX + '.begin(', text)
    text = re.sub(r'\.buildOrThrow\(\)', '.end()', text)
    text = re.sub(r'(?m)^import com\.mojang\.blaze3d\.vertex\.MeshData;\n', '', text)
    text = re.sub(r'\bMeshData\b', 'com.mojang.blaze3d.vertex.BufferBuilder.RenderedBuffer', text)
    for nm in set(re.findall(r'\bBufferBuilder(?:\[\])?\s+(\w+)\s*[;,)=]', text)):
        text = re.sub(r'(?<![\w.])((?:[\w]+\.)*' + nm + r'(?:\[[^\]]*\])?)\s*\.\s*build\(\)', VX + r'.build(\1)', text)
    text = re.sub(r'\bcom\.mojang\.blaze3d\.vertex\.ByteBufferBuilder\b', P + '.ByteBufferBuilder', text)
    text = re.sub(r'new\s+(?:com\.mojang\.blaze3d\.vertex\.)?BufferBuilder\(\s*([^,()]+(?:\[[^\]]*\])?)\s*,\s*(?=(?:[\w.]*VertexFormat\.)?Mode\.)', VX + r'.begin(\1, ', text)
    if 'immediateWithBuffers' in text:
        text = re.sub(r'<RenderType,\s*ByteBufferBuilder>', '<RenderType, com.mojang.blaze3d.vertex.BufferBuilder>', text)
    for nm in set(re.findall(r'\b(?:RenderedBuffer|MeshData)\s+(\w+)\s*[;=)]', text)):
        text = re.sub(r'(?<![\w.])' + nm + r'\.close\(\)', VX + '.close(' + nm + ')', text)
    text = re.sub(r'MultiBufferSource\.immediate\(new ByteBufferBuilder\(', 'MultiBufferSource.immediate(new com.mojang.blaze3d.vertex.BufferBuilder(', text)
    text = re.sub(r'(class \w+(?:<[^>{]*>)?) implements VertexConsumer\s*\{', r'\1 extends ' + P + r'.VertexConsumer121 {', text)
    text = re.sub(r'new VertexConsumer\(\)\s*\{', 'new ' + P + '.VertexConsumer121() {', text)
    return text


def _moves(text):
    for old, new in CLASS_MOVES.items():
        if old in text:
            text = text.replace(old, new)
    return text


# 1.20.1: MobEffects/Attributes são objetos simples; SoundEvents só tem estes Holder.
SOUND_HOLDERS = set("""AMBIENT_CAVE AMBIENT_BASALT_DELTAS_ADDITIONS AMBIENT_BASALT_DELTAS_LOOP AMBIENT_BASALT_DELTAS_MOOD AMBIENT_CRIMSON_FOREST_ADDITIONS AMBIENT_CRIMSON_FOREST_LOOP AMBIENT_CRIMSON_FOREST_MOOD AMBIENT_NETHER_WASTES_ADDITIONS AMBIENT_NETHER_WASTES_LOOP AMBIENT_NETHER_WASTES_MOOD AMBIENT_SOUL_SAND_VALLEY_ADDITIONS AMBIENT_SOUL_SAND_VALLEY_LOOP AMBIENT_SOUL_SAND_VALLEY_MOOD AMBIENT_WARPED_FOREST_ADDITIONS AMBIENT_WARPED_FOREST_LOOP AMBIENT_WARPED_FOREST_MOOD GOAT_HORN_SOUND_VARIANTS MUSIC_CREATIVE MUSIC_CREDITS MUSIC_DRAGON MUSIC_END MUSIC_GAME MUSIC_MENU MUSIC_BIOME_BASALT_DELTAS MUSIC_BIOME_CRIMSON_FOREST MUSIC_BIOME_DEEP_DARK MUSIC_BIOME_DRIPSTONE_CAVES MUSIC_BIOME_GROVE MUSIC_BIOME_JAGGED_PEAKS MUSIC_BIOME_LUSH_CAVES MUSIC_BIOME_SWAMP MUSIC_BIOME_FOREST MUSIC_BIOME_OLD_GROWTH_TAIGA MUSIC_BIOME_MEADOW MUSIC_BIOME_CHERRY_GROVE MUSIC_BIOME_NETHER_WASTES MUSIC_BIOME_FROZEN_PEAKS MUSIC_BIOME_SNOWY_SLOPES MUSIC_BIOME_SOUL_SAND_VALLEY MUSIC_BIOME_STONY_PEAKS MUSIC_BIOME_WARPED_FOREST MUSIC_BIOME_FLOWER_FOREST MUSIC_BIOME_DESERT MUSIC_BIOME_BADLANDS MUSIC_BIOME_JUNGLE MUSIC_BIOME_SPARSE_JUNGLE MUSIC_BIOME_BAMBOO_JUNGLE MUSIC_UNDER_WATER NOTE_BLOCK_BASEDRUM NOTE_BLOCK_BASS NOTE_BLOCK_BELL NOTE_BLOCK_CHIME NOTE_BLOCK_FLUTE NOTE_BLOCK_GUITAR NOTE_BLOCK_HARP NOTE_BLOCK_HAT NOTE_BLOCK_PLING NOTE_BLOCK_SNARE NOTE_BLOCK_XYLOPHONE NOTE_BLOCK_IRON_XYLOPHONE NOTE_BLOCK_COW_BELL NOTE_BLOCK_DIDGERIDOO NOTE_BLOCK_BIT NOTE_BLOCK_BANJO NOTE_BLOCK_IMITATE_ZOMBIE NOTE_BLOCK_IMITATE_SKELETON NOTE_BLOCK_IMITATE_CREEPER NOTE_BLOCK_IMITATE_ENDER_DRAGON NOTE_BLOCK_IMITATE_WITHER_SKELETON NOTE_BLOCK_IMITATE_PIGLIN RAID_HORN RESPAWN_ANCHOR_DEPLETE UI_BUTTON_CLICK""".split())
_VALUE = re.compile(r'\b(SoundEvents|MobEffects|Attributes)\.([A-Z0-9_]+)\s*\.\s*value\(\)')


def _holders(text):
    text = _VALUE.sub(lambda m: m.group(0) if m.group(1) == 'SoundEvents' and m.group(2) in SOUND_HOLDERS
                      else m.group(1) + '.' + m.group(2), text)
    text = re.sub(r'\b(?:net\.minecraft\.core\.)?Holder<((?:[\w]+\.)*(?:MobEffect|Attribute|SoundEvent))>', r'\1', text)
    text = re.sub(r'\bModEffects\.(?!MOB_EFFECTS\b)([A-Z0-9_]+)\b(?!\s*\.\s*(?:get|value)\(\))', r'ModEffects.\1.get()', text)
    text = re.sub(r'\bModEffects\.([A-Z0-9_]+)\.value\(\)', r'ModEffects.\1.get()', text)
    text = re.sub(r'\.getEffect\(\)\s*\.\s*value\(\)', '.getEffect()', text)
    return text


_EYE_CHAIN = re.compile(r'(EntityType\.Builder\.(?:<[^>]*>)?of\((?:(?!EntityType\.Builder).)*?)\.\s*eyeHeight\(\s*([^()]+?)\s*\)((?:(?!EntityType\.Builder).)*?\.\s*build\([^()]*\))', re.S)


def _misc(text):
    # eyeHeight(h * 0.85f) já é o padrão do 1.20.1.
    text = re.sub(r'\.\s*eyeHeight\(\s*\w+\s*\*\s*0\.85f\s*\)', '', text)
    # Builder.eyeHeight -> Eyes.put(tipo, altura) (aplicado no EntityEvent.Size).
    while True:
        n = _EYE_CHAIN.sub(lambda m: P + '.Eyes.put(' + m.group(1) + m.group(3) + ', ' + m.group(2) + ')', text)
        if n == text:
            break
        text = n
    # Minecraft.getTimer() devolve o DeltaTracker na 1.21.
    text = re.sub(r'\b[\w.]+(?:\(\))?\s*\.\s*getTimer\(\)', P + '.DeltaTracker.now()', text)
    text = re.sub(r'\b(?:[\w.]+\.)?RenderSystem\.getModelViewStack\(\)', P + '.Matrix4fStack.modelView()', text)
    return text


_ADV_DISPLAY = re.compile(r'\.\s*display\(\)')


def _nullable_or(text, method):
    """X.method().orElse(Y) -> Objects.requireNonNullElse(X.method(), Y) (Optional da 1.21 que é nulável no 1.20.1)."""
    pat = re.compile(r'\.\s*' + method + r'\(\)\s*\.\s*orElse\(')
    while True:
        m = pat.search(text)
        if not m:
            return text
        start = _receiver_start(text, m.start())
        open_ = m.end() - 1
        end = _close_paren(text, open_)
        recv = text[start:m.start()]
        arg = text[open_ + 1:end - 1]
        text = text[:start] + 'java.util.Objects.requireNonNullElse(' + recv + '.' + method + '(), ' + arg + ')' + text[end:]


def _advancements(text):
    """1.21 AdvancementHolder/AdvancementNode/AdvancementTree -> Advancement/AdvancementList do 1.20.1."""
    text = re.sub(r'import net\.minecraft\.advancements\.(AdvancementHolder|AdvancementNode);',
                  'import net.minecraft.advancements.Advancement;', text)
    text = re.sub(r'\bAdvancementHolder\b|\bAdvancementNode\b', 'Advancement', text)
    text = re.sub(r'\bAdvancementTree\b', 'AdvancementList', text)
    text = re.sub(r'\bAdvancementType\b', 'FrameType', text)
    text = re.sub(r'(?m)^(import net\.minecraft\.advancements\.Advancement;\n)(?:import net\.minecraft\.advancements\.Advancement;\n)+', r'\1', text)
    text = re.sub(r'\.\s*holder\(\)\s*\.\s*value\(\)', '', text)
    text = re.sub(r'\.\s*holder\(\)', '', text)
    text = re.sub(r'\.\s*value\(\)(?=\s*\.\s*(?:display|criteria|requirements|rewards|parent|name)\(\))', '', text)
    out, last = [], 0
    for m in _ADV_DISPLAY.finditer(text):
        start = _receiver_start(text, m.start())
        if start < last:
            continue
        out.append(text[last:start])
        out.append('java.util.Optional.ofNullable(' + text[start:m.start()] + '.getDisplay())')
        last = m.end()
    out.append(text[last:])
    text = ''.join(out)
    for a, b in (('id', 'getId'), ('children', 'getChildren'), ('parent', 'getParent'), ('root', 'getRoot'),
                 ('getTree', 'getAdvancements'), ('roots', 'getRoots'), ('criteria', 'getCriteria'),
                 ('requirements', 'getRequirements'), ('rewards', 'getRewards')):
        text = re.sub(r'\.\s*' + a + r'\(\)', '.' + b + '()', text)
    text = re.sub(r'\b(server|getServer\(\))\s*\.\s*getAdvancements\(\)\s*\.\s*get\(', r'\1.getAdvancements().getAdvancement(', text)
    text = _nullable_or(text, 'getBackground')
    text = re.sub(r'\.\s*getType\(\)', '.getFrame()', text) if 'DisplayInfo' in text else text
    return text


def _split_args(inner):
    """Separa argumentos/parâmetros no nível 0 (respeita (), <>, [], {} e strings)."""
    out, depth, cur, i = [], 0, [], 0
    while i < len(inner):
        c = inner[i]
        if c in '"\'':
            j = i + 1
            while j < len(inner) and inner[j] != c:
                j += 2 if inner[j] == '\\' else 1
            cur.append(inner[i:j + 1])
            i = j + 1
            continue
        if c in '([{<':
            depth += 1
        elif c in ')]}>':
            depth -= 1
        if c == ',' and depth == 0:
            out.append(''.join(cur))
            cur = []
        else:
            cur.append(c)
        i += 1
    if ''.join(cur).strip():
        out.append(''.join(cur))
    return out


def _edit_methods(text, name, decl=None, call=None, rename=None):
    """Para cada NAME(...): decl(params) -> (params, código no início do corpo) | None em declarações;
    call(args) -> args | None em chamadas. rename troca o nome nas declarações mexidas."""
    pat = re.compile(r'\b' + name + r'\s*\(')
    pos = 0
    while True:
        m = pat.search(text, pos)
        if not m:
            return text
        open_ = m.end() - 1
        end = _close_paren(text, open_)
        args = _split_args(text[open_ + 1:end - 1])
        k = end
        while k < len(text) and text[k] in ' \t\r\n':
            k += 1
        before = text[:m.start()].rstrip()
        is_decl = (text.startswith('{', k) or text.startswith('throws', k)) and not before.endswith('.') \
            and not before.endswith('new')
        new = None
        if is_decl and decl:
            r = decl([a.strip() for a in args])
            if r is not None:
                params, inject = r
                brace = text.index('{', k)
                nm = rename or name
                text = text[:m.start()] + nm + '(' + ', '.join(params) + ')' + text[end:brace + 1] + \
                    (('\n        ' + inject) if inject else '') + text[brace + 1:]
                pos = m.start() + 1
                continue
        elif not is_decl and call:
            new = call([a.strip() for a in args])
            if new is not None:
                text = text[:open_ + 1] + ', '.join(new) + text[end - 1:]
        pos = m.start() + 1


REGS = P + '.Regs.get()'


def _drop_provider(params):
    if params and re.match(r'(?:final\s+)?(?:net\.minecraft\.core\.)?HolderLookup\.Provider\s+\w+$', params[-1]):
        var = params[-1].split()[-1]
        return params[:-1], 'net.minecraft.core.HolderLookup.Provider ' + var + ' = ' + REGS + ';'
    return None


def _signatures(text):
    for nm in ('saveAdditional', 'getUpdateTag', 'save', 'load', 'saveCustomOnly', 'saveWithoutMetadata'):
        text = _edit_methods(text, nm, decl=_drop_provider)
    text = _edit_methods(text, 'loadAdditional', decl=_drop_provider, rename='load')
    text = re.sub(r'\bsuper\.loadAdditional\((\w+)\s*,\s*\w+\)', r'super.load(\1)', text)
    text = re.sub(r'\bsuper\.(saveAdditional|getUpdateTag)\(((?:\w+\s*)?),?\s*\w+\)',
                  lambda m: 'super.' + m.group(1) + '(' + m.group(2).strip() + ')', text)
    # SavedData.Factory(ctor, load, tipo) + computeIfAbsent(factory, nome) -> computeIfAbsent(load, ctor, nome)
    text = re.sub(r'computeIfAbsent\(\s*new\s+(?:SavedData\.)?Factory<[^>]*>\(\s*([\w:.]+)\s*,\s*([\w:.]+)\s*,\s*[\w.]+\s*\)\s*,',
                  r'computeIfAbsent(\2, \1,', text)

    # Telas: renderBackground(g, mx, my, pt) e mouseScrolled(x, y, sx, sy) do 1.20.1 têm menos argumentos.
    def bg_decl(p):
        if len(p) == 4:
            names = [x.split()[-1] for x in p[1:]]
            return [p[0]], 'int %s = 0; int %s = 0; float %s = 0f;' % tuple(names)
        return None
    text = _edit_methods(text, 'renderBackground', decl=bg_decl, call=lambda a: a[:1] if len(a) == 4 else None)

    def scroll_decl(p):
        if len(p) == 4:
            return [p[0], p[1], p[3]], 'double %s = 0;' % p[2].split()[-1]
        return None
    text = _edit_methods(text, 'mouseScrolled', decl=scroll_decl, call=lambda a: [a[0], a[1], a[3]] if len(a) == 4 else None)

    # defineSynchedData(SynchedEntityData.Builder b) -> defineSynchedData() + this.entityData.define
    m = re.search(r'defineSynchedData\(\s*(?:net\.minecraft\.network\.syncher\.)?SynchedEntityData\.Builder\s+(\w+)\s*\)', text)
    if m:
        var = m.group(1)
        text = text[:m.start()] + 'defineSynchedData()' + text[m.end():]
        text = re.sub(r'\bsuper\.defineSynchedData\(\s*' + var + r'\s*\)', 'super.defineSynchedData()', text)
        text = re.sub(r'\b' + var + r'\s*\.\s*define\(', 'this.entityData.define(', text)
    return text


def _recv_static(text, method, target, guard=None, nargs=None):
    """RECV.method(args) -> target(RECV, args), se o 1º argumento casa com guard (regex) e/ou nargs bate."""
    pat = re.compile(r'\.\s*' + method + r'\s*\(')
    pos = 0
    while True:
        m = pat.search(text, pos)
        if not m:
            return text
        open_ = m.end() - 1
        end = _close_paren(text, open_)
        args = _split_args(text[open_ + 1:end - 1])
        ok = (guard is None or (args and re.match(guard, args[0].strip()))) and (nargs is None or len(args) == nargs)
        if not ok:
            pos = m.end()
            continue
        start = _receiver_start(text, m.start())
        recv = text[start:m.start()]
        inner = text[open_ + 1:end - 1]
        rep = target + '(' + recv + (', ' + inner if inner.strip() else '') + ')'
        text = text[:start] + rep + text[end:]
        pos = start + len(rep) - (end - open_ - 1)


def _modifiers(text):
    M = P + '.Mods'
    text = re.sub(r'\bOperation\.ADD_VALUE\b', 'Operation.ADDITION', text)
    text = re.sub(r'\bOperation\.ADD_MULTIPLIED_BASE\b', 'Operation.MULTIPLY_BASE', text)
    text = re.sub(r'\bOperation\.ADD_MULTIPLIED_TOTAL\b', 'Operation.MULTIPLY_TOTAL', text)
    # new AttributeModifier(id, valor, op) -> Mods.of(...)
    pat = re.compile(r'\bnew\s+(?:net\.minecraft\.world\.entity\.ai\.attributes\.)?AttributeModifier\s*\(')
    pos = 0
    while True:
        m = pat.search(text, pos)
        if not m:
            break
        open_ = m.end() - 1
        end = _close_paren(text, open_)
        if len(_split_args(text[open_ + 1:end - 1])) == 3:
            text = text[:m.start()] + M + '.of' + text[open_:]
        pos = m.start() + 1
    for meth, tgt in (('removeModifier', 'remove'), ('hasModifier', 'has'), ('getModifier', 'get'),
                      ('addOrUpdateTransientModifier', 'putTransient'), ('addOrReplacePermanentModifier', 'putPermanent')):
        text = _recv_static(text, meth, M + '.' + tgt, nargs=1)

    # MobEffect.addAttributeModifier(attr, id, valor, op): o 1.20.1 quer o UUID em texto.
    pat = re.compile(r'\.\s*addAttributeModifier\s*\(')
    pos = 0
    while True:
        m = pat.search(text, pos)
        if not m:
            break
        open_ = m.end() - 1
        end = _close_paren(text, open_)
        a = _split_args(text[open_ + 1:end - 1])
        if len(a) == 4 and 'uuid(' not in a[1]:
            a[1] = ' ' + M + '.uuid(' + a[1].strip() + ').toString()'
            text = text[:open_ + 1] + ','.join(a) + text[end - 1:]
        pos = m.end()
    return text


def _components(text):
    D = P + '.DataComponents'
    g = r'(?:[\w]+\.)*DataComponents\.'
    for meth in ('get', 'has', 'remove', 'set', 'getOrDefault'):
        text = _recv_static(text, meth, D + '.' + meth, guard=g)
    text = re.sub(r'\bnet\.minecraft\.core\.component\.DataComponents\b', D, text)
    text = re.sub(r'\bnet\.minecraft\.world\.item\.component\.CustomData\b', P + '.CustomData', text)
    # Item.Properties.component(UNBREAKABLE, ...) -> Props.unbreakable(props)
    text = _recv_static(text, 'component', P + '.Props.unbreakable', guard=g + 'UNBREAKABLE')
    text = re.sub(r'(' + re.escape(P) + r'\.Props\.unbreakable\([^;]*?),\s*' + g + r'UNBREAKABLE\s*,\s*new\s+(?:[\w.]+\.)?Unbreakable\(\s*\w+\s*\)\)',
                  r'\1)', text)
    return text


# Campos/métodos da 1.21 que no 1.20.1 têm outro nome (ou não existem: o mais parecido).
RENAMES = [
    (r'\b\w+\.getSaveSyncFuture\(\)\.isDone\(\)', 'true'),
    (r'getRarity\(\)\.color\(\)', 'getRarity().color'),
    (r'\b(\w+)\.registerConfig\(', 'net.minecraftforge.fml.ModLoadingContext.get().registerConfig('),
    (r'(?m)^\s*\w+\.registerExtensionPoint\(IConfigScreenFactory\.class[^;]*;\n', ''),
    (r'(?m)^import net\.(?:minecraftforge|neoforged\.neoforge)\.client\.gui\.(?:ConfigurationScreen|IConfigScreenFactory);\n', ''),
    (r'addListener\(\s*((?:[\w.]*\.)?EventPriority\.\w+)\s*,\s*([\w.]+\.class)', r'addListener(\1, false, \2'),
    (r'\bevent\.getRenderer\(\s*type\s*\)', 'event.getRenderer((net.minecraft.world.entity.EntityType) type)'),
    (r'new\s+(?:com\.mojang\.blaze3d\.vertex\.)?BufferBuilder\(\s*(\w+)\s*,\s*([^,;]+?)\s*,\s*([^,;]+?\(\))\s*\)', VX + r'.begin(\1, \2, \3)'),
    (r'\b(\w+)::addVertex\b', r'(x$, y$, z$) -> ' + VX + r'.v(\1, x$, y$, z$).pending()'),
    (r'(?m)^import net\.minecraft\.world\.RandomizableContainer;\n', ''),
    (r'new\s+(?:net\.minecraft\.world\.level\.block\.)?ColoredFallingBlock\(\s*new\s+(?:net\.minecraft\.util\.)?ColorRGBA\(([^()]*)\)\s*,', r'new net.minecraft.world.level.block.SandBlock(\1,'),
    (r'\b(?:net\.minecraft\.world\.level\.block\.)?ColoredFallingBlock\b', 'net.minecraft.world.level.block.SandBlock'),
    (r'\.getLatestStatus\(\)', '.getLastAvailableStatus()'),
    (r'\b\w+\.getGenerationRefCount\(\)', '0'),
    (r'(?<![\w.])BASE_ATTACK_(DAMAGE|SPEED)_ID\b', P + r'.ItemAttributeModifiers.BASE_ATTACK_\1_ID'),
    (r'\b(?:SwordItem|Item)\.createAttributes\(', P + '.ItemAttributeModifiers.sword('),
    (r'protected\s+double\s+getDefaultGravity\(\)\s*\{\s*return\s+([^;]+);\s*\}', r'protected float getGravity() {\n        return (float) (\1);\n    }'),
    (r'\.withEyeHeight\([^()]*\)', ''),
    (r'getExplosion\(\)\.center\(\)', 'getExplosion().getPosition()'),
    (r'\b(\w+)\.getDebugOverlay\(\)\.showDebugScreen\(\)', r'\1.options.renderDebug'),
    (r'\.isSectionCompiled\(', '.isChunkCompiled('),
    (r'\.hasRenderedAllSections\(\)', '.hasRenderedAllChunks()'),
    (r'\.showsPauseMenu\(\)', '.showPauseMenu'),
    (r'\bInventoryScreen\.renderEntityInInventoryFollowsMouse\(', P + '.Inv.followsMouse('),
    (r'(?m)^\s*\w+\.options\.narratorHotkey\(\)\.set\([^;]*\);\n', ''),
    (r'\.defineListAllowEmpty\(\s*("[^"]*")\s*,\s*([^,]+?)\s*,\s*\(\)\s*->\s*""\s*,', r'.defineListAllowEmpty(java.util.List.of(\1), () -> \2,'),
    (r'\.renderLevel\(\s*(?:[\w.]*\.)?DeltaTracker\.ONE\s*\)', '.renderLevel(1.0f, net.minecraft.Util.getNanos(), new com.mojang.blaze3d.vertex.PoseStack())'),
    (r'\.getScrollDeltaY\(\)', '.getScrollDelta()'),
    (r'\b(\w+)\.gui\.(left|right)Height\b', r'((net.minecraftforge.client.gui.overlay.ForgeGui) \1.gui).\2Height'),
    (r'\.mulPose\(earthAt\(', '.mulPoseMatrix(earthAt('),
    (r'for \((?:[\w.]*\.)?PlayerSkin\.Model (\w+) : (\w+)\.getSkins\(\)\)', r'for (String \1 : \2.getSkins())'),
    (r'\b(\w+)\.getEntityTypes\(\)', 'net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE'),
    (r'\.setRuleCategory\(\s*SurfaceRuleManager\.RuleCategory\.(\w+)\s*\)', r'.setRegionType(terrablender.api.RegionType.\1)'),
    (r'\bNbtIo\.readCompressed\(([^,;]+?),\s*NbtAccounter\.unlimitedHeap\(\)\)', r'NbtIo.readCompressed(\1)'),
    (r'\bNbtAccounter\.unlimitedHeap\(\)', 'NbtAccounter.UNLIMITED'),
    (r'\b(\w+)\.isInLiquid\(\)', r'(\1.isInWater() || \1.isInLava())'),
    (r'\.getSpawnAABB\(', '.getAABB('),
    (r'\.usingConvertsTo\([^()]*\)', ''),
    (r'\bResourceKey<LootTable>', 'ResourceLocation'),
    (r'\bResourceKey\.create\(\s*Registries\.LOOT_TABLE\s*,\s*', 'java.util.Objects.requireNonNull('),
    (r'(?m)^\s*(?:public\s+)?(?:static\s+)?final\s+MapCodec<\w+>\s+CODEC\s*=\s*simpleCodec\(\w+::new\);\n', ''),
    (r'\b(?:[a-z][\w]*\.)*RegisterSpawnPlacementsEvent\b', 'net.minecraftforge.event.entity.SpawnPlacementRegisterEvent'),
    (r'\b(?:net\.minecraft\.world\.entity\.)?SpawnPlacementTypes\.', 'net.minecraft.world.entity.SpawnPlacements.Type.'),
    (r'\bFinalizeSpawnEvent\b(?!;)', 'MobSpawnEvent.FinalizeSpawn'),
    (r'\bPathType\b', 'BlockPathTypes'),
    (r'\.\s*alwaysEdible\(\)', '.alwaysEat()'),
    (r'\.\s*setNewAboutToBeSetTarget\(', '.setNewTarget('),
    (r'\bResourceLocation\.STREAM_CODEC\b', 'net.minecraft.network.codec.ByteBufCodecs.RESOURCE_LOCATION'),
    (r'\bItemStack\.OPTIONAL_CODEC\b', 'ItemStack.CODEC'),
    (r'\bisSameItemSameComponents\(', 'isSameItemSameTags('),
    (r'\.connection\.latency\(\)', '.latency'),
    (r'\.\s*consume\(\s*(\w+)\s*,\s*(\w+)\s*\)', r'.shrink(\2 != null && \2.getAbilities().instabuild ? 0 : \1)'),
    (r'\bsaveCustomOnly\(\s*\w+\s*\)', 'saveWithoutMetadata()'),
    (r'\bprotected void load\(CompoundTag', 'public void load(CompoundTag'),
    (r'\bRandomizableContainer\.setBlockEntityLootTable\(', 'net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity.setLootTable('),
    # sons novos da 1.21 -> parecidos do 1.20.1
    (r'\bSoundEvents\.BREEZE_CHARGE\b', 'SoundEvents.PHANTOM_FLAP'),
    (r'\bSoundEvents\.BREEZE_INHALE\b', 'SoundEvents.PHANTOM_SWOOP'),
    (r'\bSoundEvents\.BREEZE_SHOOT\b', 'SoundEvents.BLAZE_SHOOT'),
    (r'\bSoundEvents\.(?:BREEZE_)?WIND_CHARGE_BURST\b', 'SoundEvents.ENDER_DRAGON_FLAP'),
    (r'\bSoundEvents\.ARMADILLO_HURT\b', 'SoundEvents.TURTLE_HURT'),
    (r'\bSoundEvents\.ARMADILLO_DEATH\b', 'SoundEvents.TURTLE_DEATH'),
    (r'\bSoundEvents\.ARMADILLO_SCUTE_DROP\b', 'SoundEvents.TURTLE_EGG_CRACK'),
    (r'\bSoundEvents\.MACE_SMASH_GROUND(?:_HEAVY)?\b', 'SoundEvents.ANVIL_LAND'),
    (r'\bSoundEvents\.MACE_SMASH_AIR\b', 'SoundEvents.PLAYER_ATTACK_STRONG'),
    (r'\bSoundEvents\.COBWEB_PLACE\b', 'SoundEvents.WOOL_PLACE'),
    (r'\bSoundEvents\.DECORATED_POT_INSERT\b', 'SoundEvents.DECORATED_POT_HIT'),
    (r'\bBlocks\.SHORT_GRASS\b', 'Blocks.GRASS'),
    (r'\bItems\.SHORT_GRASS\b', 'Items.GRASS'),
    (r'\bBlocks\.POLISHED_TUFF\b', 'Blocks.TUFF'),
    (r'\bItems\.(?:ARMADILLO|TURTLE)_SCUTE\b', 'Items.SCUTE'),
    (r'\bParticleTypes\.(?:SMALL_)?GUST\b', 'ParticleTypes.CLOUD'),
    (r'\bTags\.Blocks\.GLASS_BLOCKS\b', 'Tags.Blocks.GLASS'),
    (r'\bAttributes\.GRAVITY\b', 'net.minecraftforge.common.ForgeMod.ENTITY_GRAVITY.get()'),
    (r'\bAttributes\.ENTITY_INTERACTION_RANGE\b', 'net.minecraftforge.common.ForgeMod.ENTITY_REACH.get()'),
    (r'\bAttributes\.BLOCK_INTERACTION_RANGE\b', 'net.minecraftforge.common.ForgeMod.BLOCK_REACH.get()'),
    (r'\bAttributes\.SCALE\b', P + '.Attrs.SCALE'),
    (r'\.\s*igniteForSeconds\(', '.setSecondsOnFire('),
    (r'\bProperties\.ofFullCopy\(', 'Properties.copy('),
    (r'\bProperties\.ofLegacyCopy\(', 'Properties.copy('),
    (r'\.\s*saturationModifier\(', '.saturationMod('),
    (r'\.\s*getNewAboutToBeSetTarget\(\)', '.getNewTarget()'),
    (r'\bDefaultPlayerSkin::get\b', P + '.PlayerSkin::byDefault'),
    (r'\bDefaultPlayerSkin\.get\(', P + '.PlayerSkin.byDefault('),
    (r'\b(?:Item\.)?TooltipContext\s+(\w+)', r'net.minecraft.world.level.Level \1'),
]


# Métodos do BlockBehaviour que são protected na 1.21 e public no 1.20.1.
BLOCK_PUBLIC = ('getShape', 'getCollisionShape', 'getVisualShape', 'getInteractionShape', 'getOcclusionShape', 'getBlockSupportShape',
                'rotate', 'mirror', 'updateShape', 'onPlace', 'onRemove', 'tick', 'randomTick', 'neighborChanged', 'getRenderShape',
                'canSurvive', 'isPathfindable', 'entityInside', 'attack', 'getDestroyProgress', 'skipRendering', 'propagatesSkylightDown',
                'getLightBlock', 'getShadeBrightness', 'triggerEvent', 'getMenuProvider', 'getDrops', 'spawnAfterBreak', 'getFluidState',
                'useShapeForLightOcclusion', 'isSignalSource', 'getSignal', 'getDirectSignal', 'hasAnalogOutputSignal',
                'getAnalogOutputSignal', 'getSeed', 'onProjectileHit', 'isRandomlyTicking', 'canBeReplaced', 'getCloneItemStack')


def _renames(text):
    for a, b in RENAMES:
        text = re.sub(a, b, text)
    if 'RandomizableContainerBlockEntity' in text:
        text = re.sub(r'\.getLootTable\(\)\.location\(\)', '.lootTable', text)
        text = re.sub(r'\.getLootTable\(\)', '.lootTable', text)
    if re.search(r'extends\s+[\w.]*Block\b', text):
        text = re.sub(r'\bprotected(\s+[\w.<>?,\s]+\s+(?:' + '|'.join(BLOCK_PUBLIC) + r')\s*\()', r'public\1', text)
    # .add(Attributes.STEP_HEIGHT, v): no Forge é um acréscimo sobre os 0,6 do Mob.
    text = re.sub(r'\.add\(\s*Attributes\.STEP_HEIGHT\s*,\s*([^;]+?)\)(?=\s*(?:\.|;))',
                  r'.add(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), (\1) - 0.6)', text)
    text = _recv_static(text, 'getSkin', P + '.PlayerSkin.of', nargs=0) if 'getSkin()' in text else text
    text = _recv_static(text, 'blitSprite', P + '.Sprites.blit', nargs=5) if 'blitSprite(' in text else text
    text = _recv_static(text, 'renderToBuffer', P + '.Models.renderToBuffer', nargs=5) if 'renderToBuffer(' in text else text
    if re.search(r'\.render\(', text) and 'ModelPart' in text or 'part.render(' in text or 'p.render(' in text:
        text = _recv_static(text, 'render', P + '.Models.render', guard=r'(?:pose|poseStack|ps|matrices|stack)\b', nargs=5)
    text = _recv_static(text, 'withColor', P + '.Texts.withColor', nargs=1) if 'withColor(' in text else text
    if 'BufferBuilder>' in text:
        text = re.sub(r'\b(\w+)\.getValue\(\)\.build\(\)', VX + r'.build(\1.getValue())', text)
    m = re.search(r'NbtIo\.(?:read|write)Compressed\(', text)
    if m:
        for nm in set(re.findall(r'\bPath\s+(\w+)\s*[;,)=]', text)):
            text = re.sub(r'(NbtIo\.readCompressed\(\s*)' + nm + r'\s*\)', r'\1' + nm + '.toFile())', text)
            text = re.sub(r'(NbtIo\.writeCompressed\([^;]*?,\s*)' + nm + r'\s*\)', r'\1' + nm + '.toFile())', text)
    # fillFromNoise da 1.21 não tem o Executor
    text = _edit_methods(text, 'fillFromNoise', decl=lambda p: (['java.util.concurrent.Executor executor$'] + p, '') if len(p) == 4 and 'Blender' in p[0] else None)
    # VertexFormat.builder().add("Nome", VertexFormatElement.X)...build()
    def vf(m):
        els = re.findall(r'\.add\(\s*("[^"]*")\s*,\s*VertexFormatElement\.(\w+)\s*\)', m.group(0))
        put = ''.join('.put(%s, com.mojang.blaze3d.vertex.DefaultVertexFormat.ELEMENT_%s)' % (n, e) for n, e in els)
        return 'new VertexFormat(com.google.common.collect.ImmutableMap.<String, com.mojang.blaze3d.vertex.VertexFormatElement>builder()' + put + '.build())'
    text = re.sub(r'VertexFormat\.builder\(\)(?:\s*\.add\([^()]*\))+\s*\.build\(\)', vf, text)
    # record que era VertexConsumer -> classe (record não estende)
    def rec(m):
        name, params = m.group(1), _split_args(m.group(2))
        fields = ''.join('\n        final %s;' % p.strip() for p in params)
        args = ', '.join(p.strip() for p in params)
        assign = ''.join('\n            this.%s = %s;' % (p.split()[-1], p.split()[-1]) for p in params)
        acc = ''.join('\n\n        %s %s() {\n            return %s;\n        }' % (' '.join(p.split()[:-1]), p.split()[-1], p.split()[-1]) for p in params)
        return 'static final class %s extends %s.VertexConsumer121 {%s\n\n        %s(%s) {%s\n        }%s\n' % (name, P, fields, name, args, assign, acc)
    text = re.sub(r'\brecord\s+(\w+)\(([^)]*)\)\s+implements\s+VertexConsumer\s*\{', rec, text)
    text = _recv_static(text, 'setDefaultUniforms', P + '.Shaders.setDefaultUniforms', nargs=4) if 'setDefaultUniforms(' in text else text
    text = _recv_static(text, 'attributes', P + '.Props.attributes', guard=r'.*(?:ItemAttributeModifiers|createAttributes|\.sword\()', nargs=1)
    if 'EntityDimensions' in text:
        for nm in set(re.findall(r'\bEntityDimensions\s+(\w+)\s*[;,)=]', text)):
            text = re.sub(r'(?<![\w.])' + nm + r'\.(width|height)\(\)', nm + r'.\1', text)
    if 'AttributeModifier' in text:
        text = re.sub(r'\.amount\(\)', '.getAmount()', text)
        text = re.sub(r'\.operation\(\)', '.getOperation()', text)
    # protected na 1.21 / public no 1.20.1 (também em blocos anônimos)
    text = re.sub(r'\bprotected(\s+(?:[\w.]+\.)?(?:VoxelShape|BlockState|RenderShape)\s+(?:' + '|'.join(BLOCK_PUBLIC) + r')\s*\()', r'public\1', text)
    return text


def _java17(text):
    """Java 21 -> 17: padrão de instanceof do mesmo tipo da expressão é erro no 17 (cast pra Object resolve);
    SequencedMap; List.getFirst/getLast."""
    out, last = [], 0
    for m in re.finditer(r'\s+instanceof\s+(?:final\s+)?[\w.]+(?:<[^>]*>)?\s+\w+\b', text):
        start = _receiver_start(text, m.start())
        if start < last or start >= m.start():
            continue
        expr = text[start:m.start()].strip()
        if not expr or expr.startswith('(Object)'):
            continue
        out.append(text[last:start])
        out.append('((Object) ' + expr + ')')
        last = m.start()
    out.append(text[last:])
    text = ''.join(out)
    text = re.sub(r'\bjava\.util\.SequencedMap\b', 'java.util.LinkedHashMap', text)
    text = re.sub(r'\bSequencedMap\b', 'LinkedHashMap', text)
    return text


def _items(text):
    # SwordItem(tier, props.attributes(SwordItem.createAttributes(tier, dano, vel))) -> SwordItem(tier, dano, vel, props)
    text = re.sub(r'super\(\s*([\w.]+)\s*,\s*(\w+)\.attributes\(\s*(?:[\w]+\.)*(?:createAttributes|sword)\(\s*[\w.]+\s*,\s*([^,()]+?)\s*,\s*([^,()]+?)\s*\)\s*\)\s*\)',
                  r'super(\1, \3, \4, \2)', text)
    # ClipContext(..., Fluid, CollisionContext.empty()) -> entidade nula (o 1.20.1 usa o contexto vazio)
    text = re.sub(r'(Fluid\.\w+\s*,\s*)(?:[\w.]*\.)?CollisionContext\.empty\(\)', r'\1(net.minecraft.world.entity.Entity) null', text)
    return text


def _remove_method(text, name, cond=None):
    """Apaga a declaração NAME(...) {...} (com anotações e modificadores) se cond(params) ou sem cond."""
    pat = re.compile(r'(?m)^([ \t]*(?:@\w+(?:\([^)]*\))?\s*)*(?:(?:public|protected|private|static|final|synchronized)\s+)*[\w<>\[\]?,. ]+\s+)' + name + r'\s*\(')
    pos = 0
    while True:
        m = pat.search(text, pos)
        if not m:
            return text
        open_ = m.end() - 1
        end = _close_paren(text, open_)
        k = end
        while k < len(text) and text[k] in ' \t\r\n':
            k += 1
        if not text.startswith('{', k) or (cond and not cond([a.strip() for a in _split_args(text[open_ + 1:end - 1])])):
            pos = m.end()
            continue
        depth, i = 0, k
        while i < len(text):
            if text[i] == '{':
                depth += 1
            elif text[i] == '}':
                depth -= 1
                if depth == 0:
                    break
            i += 1
        j = i + 1
        if text.startswith('\n', j):
            j += 1
        text = text[:m.start()] + text[j:]
        pos = m.start()


def _entities(text):
    # Bloco não tem codec() no 1.20.1; BiomeSource/ChunkGenerator/LootModifier usam Codec (não MapCodec).
    if re.search(r'extends\s+\w*(BiomeSource|ChunkGenerator|LootModifier)\b', text):
        text = re.sub(r'\bMapCodec<', 'Codec<', text)
        text = re.sub(r'\bRecordCodecBuilder\.mapCodec\(', 'RecordCodecBuilder.create(', text)
        if 'import com.mojang.serialization.Codec;' not in text:
            text = re.sub(r'(?m)^(package [\w.]+;\n)', r'\1\nimport com.mojang.serialization.Codec;\n', text, 1)
    elif re.search(r'extends\s+\w*Block\b', text):
        text = _remove_method(text, 'codec', lambda p: not p)
    # MobEffect.fillEffectCures vazio (nada cura) -> getCurativeItems vazio
    text = re.sub(r'public\s+void\s+fillEffectCures\([^)]*\)\s*\{\s*\}',
                  'public java.util.List<net.minecraft.world.item.ItemStack> getCurativeItems() {\n            return new java.util.ArrayList<>();\n        }', text)
    text = _edit_methods(text, 'getUseDuration', decl=lambda p: (p[:1], 'net.minecraft.world.entity.LivingEntity ' + p[1].split()[-1] + ' = null;') if len(p) == 2 else None,
                         call=lambda a: a[:1] if len(a) == 2 else None)
    text = _edit_methods(text, 'finalizeSpawn', decl=lambda p: (p + ['@javax.annotation.Nullable net.minecraft.nbt.CompoundTag dataTag'], '') if len(p) == 4 else None,
                         call=lambda a: a + ['null'] if len(a) == 4 else None)
    text = re.sub(r'super\.finalizeSpawn\(([^;]*?),\s*null\)', r'super.finalizeSpawn(\1, dataTag)', text)

    def loot_decl(p):
        if len(p) == 3 and 'ServerLevel' in p[0]:
            return [p[1], 'int looting', p[2]], 'net.minecraft.server.level.ServerLevel ' + p[0].split()[-1] + ' = (net.minecraft.server.level.ServerLevel) this.level();'
        return None
    text = _edit_methods(text, 'dropCustomDeathLoot', decl=loot_decl,
                         call=lambda a: [a[1], 'looting', a[2]] if len(a) == 3 else None)
    text = re.sub(r'\bgetDefaultDimensions\(', 'getDimensions(', text)
    text = _edit_methods(text, 'setupRotations', decl=lambda p: (p[:5], 'float ' + p[5].split()[-1] + ' = 1.0f;') if len(p) == 6 else None,
                         call=lambda a: a[:5] if len(a) == 6 else None)
    # Particle.getRenderBoundingBox(float) é da NeoForge: fica, mas sem @Override
    text = re.sub(r'@Override\s*\n(\s*public AABB getRenderBoundingBox\(float)', r'\1', text)
    return text


_REG = r'[\w.()]*?(?:registryAccess\(\)|registries\(\)|\bregistries|\bprovider|\blookup)'


def _registries(text):
    """Chamadas que na 1.21 levam o HolderLookup.Provider e no 1.20.1 não."""
    text = re.sub(r'\bRegistryFriendlyByteBuf\b', 'FriendlyByteBuf', text)
    text = re.sub(r'\.save\(\s*' + _REG + r'\s*\)', '.save(new net.minecraft.nbt.CompoundTag())', text)
    text = re.sub(r'\.(saveWithFullMetadata|saveWithoutMetadata|saveWithId|saveCustomOnly)\(\s*' + _REG + r'\s*\)', r'.\1()', text)
    text = re.sub(r'\.(getUpdateTag)\(\s*' + _REG + r'\s*\)', r'.\1()', text)
    text = re.sub(r'\.loadWithComponents\(([^;]*?),\s*' + _REG + r'\s*\)', r'.load(\1)', text)
    text = re.sub(r'\bItemStack\.parseOptional\(\s*' + _REG + r'\s*,', 'ItemStack.of(', text)
    text = re.sub(r'\bItemStack\.parse\(\s*' + _REG + r'\s*,([^;]*?)\)\.ifPresent\(', r'java.util.Optional.of(net.minecraft.world.item.ItemStack.of(\1)).filter(st -> !st.isEmpty()).ifPresent(', text)
    text = re.sub(r'\bSerializer\.(toJson|fromJson)\(([^;]*?),\s*' + _REG + r'\s*\)', r'Serializer.\1(\2)', text)
    # Entity.registryAccess() não existe no 1.20.1
    text = re.sub(r'\b(player|entity|mob|target|caster|owner|living|self|p|e)\.registryAccess\(\)', r'\1.level().registryAccess()', text)
    text = re.sub(r'(?<![\w.])registryAccess\(\)', 'level().registryAccess()', text) if re.search(r'extends\s+\w*(Entity|Mob|Monster|Animal|PathfinderMob)\b', text) else text
    return text


# Blocos-entidade cujo renderer (1.21) dá a caixa de desenho: achados uma vez lendo os renderers da main.
_SRC_JAVA = _os.path.join(_os.path.dirname(_os.path.dirname(_os.path.abspath(__file__))), 'src/main/java')
BE_BOXED = set()
for _d, _, _fs in _os.walk(_SRC_JAVA):
    for _f in _fs:
        if _f.endswith('Renderer.java'):
            with open(_os.path.join(_d, _f), encoding='utf-8') as _h:
                BE_BOXED.update(re.findall(r'public\s+AABB\s+getRenderBoundingBox\(\s*(\w+)\s+\w+\s*\)', _h.read()))


def _block_entities(text):
    # renderer: o método fica (o BeBoxes chama), mas não sobrescreve nada no 1.20.1
    text = re.sub(r'@Override\s*\n(\s*public\s+AABB\s+getRenderBoundingBox\(\s*\w+\s+\w+\s*\))', r'\1', text)
    m = re.search(r'public\s+class\s+(\w+)\s+extends\s+BlockEntity\b', text)
    if m and m.group(1) in BE_BOXED and 'getRenderBoundingBox()' not in text:
        i = text.rstrip().rfind('}')
        text = text[:i] + """
    // Port 1.20.1: a caixa de desenho vem do renderer (como na 1.21).
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()
                ? """ + P + """.BeBoxes.box(this, super.getRenderBoundingBox()) : super.getRenderBoundingBox();
    }
""" + text[i:]
    # getPassengerAttachmentPoint (1.21) -> positionRider (1.20.1)
    m = re.search(r'@Override\s*\n(\s*)protected\s+Vec3\s+getPassengerAttachmentPoint\(\s*Entity\s+(\w+)\s*,\s*(?:[\w.]+\.)?EntityDimensions\s+(\w+)\s*,\s*float\s+(\w+)\s*\)', text)
    if m:
        ind = m.group(1)
        text = text[:m.start()] + ind.lstrip('\n') + 'protected Vec3 attachPoint121(Entity %s, net.minecraft.world.entity.EntityDimensions %s, float %s)' % (m.group(2), m.group(3), m.group(4)) + text[m.end():]
        text = re.sub(r'super\.getPassengerAttachmentPoint\(\s*\w+\s*,\s*(\w+)\s*,\s*\w+\s*\)', r'new Vec3(0, \1.height * 0.75, 0)', text)
        own = re.search(r'void\s+positionRider\(', text) is not None
        if own:
            text = re.sub(r'\bsuper\.positionRider\(', 'positionRider121(', text)
        i = text.rstrip().rfind('}')
        text = text[:i] + """
    // Port 1.20.1: onde o passageiro senta (a 1.21 usa getPassengerAttachmentPoint, girado pelo corpo).
""" + ('    private void positionRider121(' if own else '    @Override\n    protected void positionRider(') + """Entity passenger, Entity.MoveFunction move) {
        if (!hasPassenger(passenger)) {
            return;
        }
        Vec3 at = attachPoint121(passenger, getDimensions(getPose()), 1.0f).yRot(-yBodyRot * ((float) Math.PI / 180f));
        move.accept(passenger, getX() + at.x, getY() + at.y + passenger.getMyRidingOffset(), getZ() + at.z);
    }
""" + text[i:]
    return text


# Edições pontuais por arquivo (fase "só mobs", PortFlags). Padrão que não casa = erro: a main mudou e a regra precisa
# ser revista.
PF = 'com.starkinhon.battlegroundsmod.port.PortFlags.MOBS_ONLY'
PORT_EDITS = {
    'com/starkinhon/battlegroundsmod/BattlegroundsMod.java': [
        (r'(\n(\s*)event\.enqueueWork\(com\.starkinhon\.battlegroundsmod\.world\.DragonRegion::register\);)',
         r'\n\2if (!' + PF + r') {\1'),
        (r'(event\.enqueueWork\(com\.starkinhon\.battlegroundsmod\.world\.JujutsuRegion::register\);)',
         r'\1\n        }'),
    ],
    'com/starkinhon/battlegroundsmod/power/WorldOrigin.java': [
        (r'(public static boolean free\(MinecraftServer server\) \{)', r'\1\n        if (' + PF + r') {\n            return true;\n        }'),
    ],
    # TerraBlender opcional na fase só mobs: o único código que toca nele fora das regiões (já desligadas).
    'com/starkinhon/battlegroundsmod/world/SoulsWorld.java': [
        (r'(private static void onServerAboutToStart\(ServerAboutToStartEvent event\) \{)',
         r'\1\n        if (!net.minecraftforge.fml.ModList.get().isLoaded("terrablender")) {\n            return;\n        }'),
    ],
    # GeckoLib (vem com outros mods) lê toda pasta assets/*/animations/ como animação dele e crasha no nosso formato.
    'com/starkinhon/battlegroundsmod/client/KeyframeAnimation.java': [
        (r'"animations/" \+ skill \+ ".json"', '"souls_animations/" + skill + ".json"'),
    ],
    # Nossos personagens caçam os mobs fortes de outros mods (port/ForeignFight, /gamerule soulsLutarOutrosMods).
    'com/starkinhon/battlegroundsmod/boss/SoulBoss.java': [
        (r'(\n(\s*)targetSelector\.addGoal\(3, new NearestAttackableTargetGoal<>\(this, Player\.class, 10, true, false, player -> !neutral\(\)\)\);)',
         r'\1\n\2targetSelector.addGoal(3, com.starkinhon.battlegroundsmod.port.ForeignFight.huntGoal(this, () -> false));'),
        # Mob nasce canhoto 5% das vezes (Mob.finalizeSpawn): o Kokushibo lutava com a espada na mão esquerda (Stark
        # 2026-12-09). Nossos personagens são sempre destros.
        (r'\n(\s*)return super\.finalizeSpawn\(level, difficulty, type, data\);',
         r'\n\1net.minecraft.world.entity.SpawnGroupData spawned = super.finalizeSpawn(level, difficulty, type, data);'
         r'\n\1setLeftHanded(false);\n\1return spawned;'),
    ],
    # Expansão do Gojo, parte branca: as pessoas redesenhadas por cima da luz batiam na profundidade do próprio desenho
    # anterior (a 1.20.1 transforma o corpo na CPU com a rotação da câmera, o redesenho na GPU) e saíam pontilhadas.
    # Um polygon offset faz o redesenho ganhar do próprio corpo, ainda atrás das paredes.
    'com/starkinhon/battlegroundsmod/client/fx/DomainScene.java': [
        (r'(buffers, 0xF000F0\);\n            \}\n)(            buffers\.endBatch\(\);\n)',
         r'\1            com.mojang.blaze3d.systems.RenderSystem.enablePolygonOffset();\n'
         r'            com.mojang.blaze3d.systems.RenderSystem.polygonOffset(-1.0F, -10.0F);\n'
         r'\2'
         r'            com.mojang.blaze3d.systems.RenderSystem.polygonOffset(0.0F, 0.0F);\n'
         r'            com.mojang.blaze3d.systems.RenderSystem.disablePolygonOffset();\n'),
    ],
    'com/starkinhon/battlegroundsmod/intro/Intro.java': [
        (r'if \(!done\(player\) && !com\.starkinhon\.battlegroundsmod\.power\.Progression\.flatWorld\(player\.server\)\)',
         'if (!' + PF + ' && !done(player) && !com.starkinhon.battlegroundsmod.power.Progression.flatWorld(player.server))'),
    ],
}


# Port 1.20.1: a pose dos corpos vem com a rotação da câmera (ver port/PortView). Onde o código lê a pose de um corpo pra
# pôr algo no mundo ou numa fila desenhada depois (olhos, rastro da espada, regeneração, malhas), tira a rotação.
PV = 'com.starkinhon.battlegroundsmod.port.PortView'


def _lit(a, b):
    return (re.escape(a), b.replace('\\', '\\\\'))


def _queue_strip(sig):
    return [_lit(sig, sig + '\n        model = ' + PV + '.unrotated(model);')]


PORT_EDITS.update({
    'com/starkinhon/battlegroundsmod/client/fx/SwordFx.java': [
        _lit('Vector3f offset = event.getPoseStack().last().pose().getTranslation(new Vector3f());',
             'Vector3f offset = ' + PV + '.unrotate(event.getPoseStack().last().pose().getTranslation(new Vector3f()));'),
        _lit('m.transformPosition(base);\n            m.transformPosition(tip);',
             PV + '.unrotate(m.transformPosition(base));\n            ' + PV + '.unrotate(m.transformPosition(tip));'),
    ],
    'com/starkinhon/battlegroundsmod/client/fx/Aura.java': [
        _lit('Vector3f right = m.transformPosition(new Vector3f((float) eyes.x() / 16, (float) eyes.y() / 16, (float) eyes.z() / 16));',
             'Vector3f right = m.transformPosition(new Vector3f((float) eyes.x() / 16, (float) eyes.y() / 16, (float) eyes.z() / 16));\n'
             '        ' + PV + '.unrotate(left);\n        ' + PV + '.unrotate(right);'),
    ],
    'com/starkinhon/battlegroundsmod/client/fx/NrFx.java': [
        _lit('Vector3f r = m.transformPosition(new Vector3f(-EYE_X / 16, EYE_Y / 16, EYE_Z / 16));',
             'Vector3f r = m.transformPosition(new Vector3f(-EYE_X / 16, EYE_Y / 16, EYE_Z / 16));\n'
             '        ' + PV + '.unrotate(l);\n        ' + PV + '.unrotate(r);'),
    ],
    'com/starkinhon/battlegroundsmod/client/fx/shig/RegenFx.java': [
        _lit('r.arm = new Matrix4f(ps.last().pose());', 'r.arm = ' + PV + '.unrotate(new Matrix4f(ps.last().pose()));'),
        _lit('r.body = new Matrix4f(ps.last().pose());', 'r.body = ' + PV + '.unrotate(new Matrix4f(ps.last().pose()));'),
    ],
    'com/starkinhon/battlegroundsmod/client/fx/NichirinBurn.java': [
        _lit('        m.transformPosition(p);\n        Matrix3f nm = pose.normal();\n        NRM.set(f.nx, f.ny, f.nz);\n        nm.transform(NRM);\n',
             '        ' + PV + '.unrotate(m.transformPosition(p));\n        Matrix3f nm = pose.normal();\n        NRM.set(f.nx, f.ny, f.nz);\n'
             '        ' + PV + '.unrotateNormal(nm.transform(NRM));\n'),
    ],
    'com/starkinhon/battlegroundsmod/client/fx/LuffyFx.java': [
        _lit('Vector3f L = pose.last().pose().transformDirection(new Vector3f(PAGE_LIGHT)).normalize();',
             'Vector3f L = ' + PV + '.unrotate(pose.last().pose().transformDirection(new Vector3f(PAGE_LIGHT))).normalize();'),
        _lit('Vector3f v = pose.last().pose().transformPosition(x, y, z, new Vector3f());',
             'Vector3f v = ' + PV + '.unrotate(pose.last().pose().transformPosition(x, y, z, new Vector3f()));'),
        _lit('Vector3f v = pose.last().pose().transformPosition(x, y, z, new Vector3f());',
             'Vector3f v = ' + PV + '.unrotate(pose.last().pose().transformPosition(x, y, z, new Vector3f()));'),
        _lit('Vector3f v = pose.last().pose().transformDirection(x, y, z, new Vector3f()).normalize();',
             'Vector3f v = ' + PV + '.unrotate(pose.last().pose().transformDirection(x, y, z, new Vector3f())).normalize();'),
    ],
    'com/starkinhon/battlegroundsmod/client/fx/HakiFx.java': [
        _lit('Vector3f v = m.transformPosition(x, y, z, new Vector3f());\n        return camera.add(',
             'Vector3f v = ' + PV + '.unrotate(m.transformPosition(x, y, z, new Vector3f()));\n        return camera.add('),
    ],
    'com/starkinhon/battlegroundsmod/client/outfit/FleshSheathe.java': [
        _lit('Matrix4f toCamera = pose.pose();', 'Matrix4f toCamera = ' + PV + '.unrotate(new Matrix4f(pose.pose()));'),
    ],
    'com/starkinhon/battlegroundsmod/client/fx/WorldBlocks.java': [
        _lit('new Noted(state, new Matrix4f(last.pose()), new Matrix3f(last.normal()),',
             'new Noted(state, ' + PV + '.unrotate(new Matrix4f(last.pose())), ' + PV + '.unrotate(new Matrix3f(last.normal())),'),
    ],
    'com/starkinhon/battlegroundsmod/client/fx/KiMesh.java': _queue_strip('public static void queue(Mesh mesh, Matrix4f model, P p, int sides, int order) {'),
    'com/starkinhon/battlegroundsmod/client/fx/LuffyMesh.java': _queue_strip('public static void queue(Mesh mesh, Matrix4f model, P p, int sides, int order) {'),
    'com/starkinhon/battlegroundsmod/client/fx/OpmMesh.java': _queue_strip('public static void queue(Mesh mesh, Matrix4f model, P p, int sides, int order) {'),
    'com/starkinhon/battlegroundsmod/client/fx/AizenMesh.java': _queue_strip('public static void queue(Geo geo, Matrix4f model, Piece p) {'),
    'com/starkinhon/battlegroundsmod/client/fx/BleachMesh.java': _queue_strip('public static void queue(Mesh mesh, Matrix4f model, Piece p) {'),
    'com/starkinhon/battlegroundsmod/client/fx/hs/HsWood.java': _queue_strip('public static void draw(WoodGeo.Geo g, Mat m, Matrix4f model, float grow, float dis, float bright) {'),
})


# Reflexão por nome em membro do Minecraft: nome SRG no jogo de verdade (port/Srg).
SRG = 'com.starkinhon.battlegroundsmod.port.Srg.n'
PORT_EDITS.update({
    'com/starkinhon/battlegroundsmod/client/fx/FxRenderTypes.java': [
        _lit('field(type, "state")', 'field(type, ' + SRG + '("state", "f_110511_"))'),
        _lit('field(state, "textureState")', 'field(state, ' + SRG + '("textureState", "f_110576_"))'),
        _lit('method(texture.getClass(), "cutoutTexture")', 'method(texture.getClass(), ' + SRG + '("cutoutTexture", "m_142706_"))'),
    ],
    'com/starkinhon/battlegroundsmod/challenge/ChallengeArenas.java': [
        _lit('getDeclaredMethod("getUpdatingChunkIfPresent", long.class)',
             'getDeclaredMethod(' + SRG + '("getUpdatingChunkIfPresent", "m_140174_"), long.class)'),
    ],
})
PORT_EDITS['com/starkinhon/battlegroundsmod/client/fx/LuffyFx.java'].append(
    _lit('getDeclaredField("layers")', 'getDeclaredField(' + SRG + '("layers", "f_115291_"))'))

# Luz do boneco desenhado na GUI (livro dos desafios): a 1.21 mudou a luz de inventário de (0.2, -1, -1) pra
# (0.2, -1, 1). Com a do 1.20.1 o nosso boneco (pose do jeito da 1.21) ficava com metade do corpo escura (Stark 2026-12-09).
PORT_EDITS['com/starkinhon/battlegroundsmod/client/ui/SkinDraw.java'] = [
    # Normal como na 1.21 (escala (s, s, -s) só inverte o z da normal): a do 1.20.1 passa por fastInvCubeRoot de um
    # número negativo e, conforme o mod de render instalado, o boneco ainda saía meio escuro (Stark 2026-12-09).
    _lit('        ps.scale(s, s, -s);\n',
         '        org.joml.Matrix3f soulsNormal = new org.joml.Matrix3f(ps.last().normal());\n'
         '        ps.scale(s, s, -s);\n        ps.last().normal().set(soulsNormal).scale(1f, 1f, -1f);\n'),
    _lit('        Lighting.setupForEntityInInventory();\n',
         '        RenderSystem.setShaderLights(new org.joml.Vector3f(0.2f, -1.0f, 1.0f).normalize(), new org.joml.Vector3f(-0.2f, -1.0f, 0.0f).normalize());\n'),
]

# Progressão ligada no port (Stark 2026-12-09, port/PortProgress): matar mob não pacífico de qualquer mod dá Poder e
# Sincronia. Progression.on ignora o "mundo livre"; o que depende dos lugares do mundo Souls usa PortProgress.world
# (desligado na fase só mobs). Mob de outro mod conta pela vida (PortProgress.foreignTier).
PP = 'com.starkinhon.battlegroundsmod.port.PortProgress'
PORT_EDITS['com/starkinhon/battlegroundsmod/power/Progression.java'] = [
    _lit('&& !flatWorld(server) && !WorldOrigin.free(server);', '&& !flatWorld(server) && (' + PF + ' || !WorldOrigin.free(server));'),
    _lit('        if (!(victim instanceof Enemy)) {\n            return null;\n        }',
         '        if (' + PF + ' && ' + 'com.starkinhon.battlegroundsmod.port.ForeignFight.foreign(victim)) {\n'
         '            if (!' + PP + '.hostile(victim)) {\n                return null;\n            }\n'
         '            Integer big = ' + PP + '.foreignTier(victim);\n'
         '            if (big != null) {\n                return big;\n            }\n'
         '        } else if (!(victim instanceof Enemy)) {\n            return null;\n        }'),
]
_WORLD = {
    'challenge/Universes.java': 2, 'world/TimeChamber.java': 1, 'universe/DbActivities.java': 1,
    'world/NarutoSites.java': 1, 'universe/GuidedPath.java': 1, 'world/WorldSites.java': 1,
    'universe/MasterTraining.java': 1, 'universe/shenlong/ShenlongServer.java': 1, 'universe/StructureMissions.java': 2,
    'universe/UniverseSpawns.java': 3, 'universe/shenlong/Wishes.java': 1, 'universe/MajinMark.java': 1,
    'universe/DbQuests.java': 2, 'power/powers/toji/TojiHunt.java': 1, 'power/powers/freezaboss/FzShip.java': 1,
    'power/SoulSwapHint.java': 1, 'power/PowerEvents.java': 1, 'item/SoulBookOnceItem.java': 1, 'power/PowerLogic.java': 1,
}
for _f, _n in _WORLD.items():
    PORT_EDITS.setdefault('com/starkinhon/battlegroundsmod/' + _f, []).extend(
        [(r'(?:com\.starkinhon\.battlegroundsmod\.power\.)?Progression\.on\(', PP + '.world(')] * _n)
# o livro das almas fica livre no cliente também (o servidor não trava: PowerLogic acima)
PORT_EDITS.setdefault('com/starkinhon/battlegroundsmod/client/PowerSelectScreen.java', []).append(
    _lit('return once || !Progression.clientOn ||', 'return once || ' + PF + ' || !Progression.clientOn ||'))


# Técnicas de carga longa (Fuga, Roxo) não abrem a luta e quebram se ele apanhar carregando (port/PortCharge,
# Stark 2026-12-09).
PCH = 'com.starkinhon.battlegroundsmod.port.PortCharge'
PORT_EDITS.setdefault('com/starkinhon/battlegroundsmod/boss/SoulBossAI.java', []).extend([
    _lit('        boolean stunned = targetStunned();\n',
         '        boolean stunned = targetStunned();\n'
         '        if (!' + PCH + '.allowed(boss, name, target, distance, stunned)) {\n            return 0;\n        }\n'),
    _lit('                if (combo == null || combo.passos().isEmpty()) {\n                    continue;\n                }\n',
         '                if (combo == null || combo.passos().isEmpty()\n'
         '                        || ' + PCH + '.comboBlocked(boss, combo.passos(), target, distance, targetStunned())) {\n'
         '                    continue;\n                }\n'),
    _lit('        if (skill == null || !off(spec, name)) {\n            return false;\n        }\n        move = name;\n',
         '        if (skill == null || !off(spec, name) || target != null && !' + PCH + '.allowed(boss, name, target,'
         ' boss.distanceTo(target), targetStunned())) {\n            return false;\n        }\n        move = name;\n'
         '        ' + PCH + '.started(boss, name);\n'),
])

# Port 1.20.1: todos os chefes nascem Tier 0 por padrão (Stark 2026-12-09, vídeos contra mobs de outros mods).
# /gamerule allbossestier0 false volta ao tier de cada um.
PORT_EDITS.setdefault('com/starkinhon/battlegroundsmod/boss/BossRules.java', []).append(
    _lit('GameRules.register("allbossestier0", GameRules.Category.MOBS, GameRules.BooleanValue.create(false))',
         'GameRules.register("allbossestier0", GameRules.Category.MOBS, GameRules.BooleanValue.create(true))'))

# /soul ajuda no port só mostra o que funciona na fase só mobs: sem tipo de mundo Souls nem introdução (Stark 2026-12-09).
PORT_EDITS['com/starkinhon/battlegroundsmod/command/SoulCommand.java'] = [
    (r'(private static boolean allowed\(LiteralArgumentBuilder<CommandSourceStack> sub\) \{\n)',
     r'\1        if (' + PF + r' && ("mundo".equals(sub.getLiteral()) || "intro".equals(sub.getLiteral()))) {\n'
     r'            return false;\n        }\n'),
]

def _port_edits(rel, text):
    key = rel.replace('\\', '/')
    for k, edits in PORT_EDITS.items():
        if key.endswith(k):
            for pat, rep in edits:
                text, n = re.subn(pat, rep, text, count=1)
                if n != 1:
                    raise SystemExit('PORT_EDITS: padrão não achado em %s: %s' % (k, pat))
    return text


def java(rel, text):
    text = _port_edits(rel, text)
    text = _moves(text)
    text = _neo(text)
    if 'Data(' in text:
        text = re.sub(r'(?<![\w.])(getData|setData|hasData|removeData)\(\s*(?=(?:com\.starkinhon\.battlegroundsmod\.)?ModAttachments\.)', r'this.\1(', text)
        text = _attachments(text)
    text = _render(text)
    if re.search(r'\bAdvancement(Holder|Node|Tree)\b', text):
        text = _advancements(text)
    text = _holders(text)
    text = _misc(text)
    text = _signatures(text)
    text = _items(text)
    text = _renames(text)
    text = _entities(text)
    text = _block_entities(text)
    text = _registries(text)
    if 'new ParticleRenderType()' in text:
        text = re.sub(r'new\s+ParticleRenderType\(\)\s*\{', 'new ' + P + '.ParticleRenderType121() {', text)
        text = re.sub(r'public\s+BufferBuilder\s+begin\(\s*Tesselator\s+(\w+)\s*,', r'public BufferBuilder begin121(BufferBuilder \1,', text)
        text = re.sub(r'return\s+(tesselator|tess|t)\.begin\(([^;]*)\);', r'\1.begin(\2);\n                return \1;', text)
    if 'ParticleType<>(' in text:
        text = re.sub(r'new\s+ParticleType<>\((\w+)\)\s*\{', 'new ' + P + r'.ParticleType121<>(\1) {', text)
        text = re.sub(r'public\s+MapCodec<(\w+)>\s+codec\(\)', r'public MapCodec<\1> mapCodec()', text)
    text = re.sub(r'(record \w+\([^)]*\)\s+implements\s+)ParticleOptions\b', r'\1' + P + '.ParticleOptions121', text)
    text = _java17(text)
    if 'Modifier' in text or 'Operation.' in text:
        text = _modifiers(text)
    if 'DataComponents' in text or 'CustomData' in text:
        text = _components(text)
    # Forge não tem addListener(Class, Consumer).
    text = re.sub(r'\baddListener\(\s*((?:[\w.]+)\.class)\s*,', r'addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, \1,', text)
    # A entrada do mod no Forge é port.SoulsForge.
    if rel in ('com/starkinhon/battlegroundsmod/BattlegroundsMod.java', 'com/starkinhon/battlegroundsmod/BattlegroundsModClient.java'):
        text = re.sub(r'(?m)^@Mod\(.*\)\s*$', '', text)
    text = text.replace('ModConfigSpec', 'ForgeConfigSpec').replace('net.minecraftforge.common.ForgeConfigSpec', 'net.minecraftforge.common.ForgeConfigSpec')
    for pat, rep in SIMPLE:
        text = re.sub(pat, rep, text)
    return text
