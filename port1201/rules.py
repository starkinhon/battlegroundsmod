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


def resource_path(rel):
    """Novo caminho do recurso no 1.20.1, ou None pra deixar de fora."""
    if rel in ('META-INF/accesstransformer.cfg',):
        return None  # o do port (nomes SRG) fica em port1201/resources
    parts = rel.split('/')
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


def resource(rel, data):
    if rel == 'soulsbattlegrounds.mixins.json':
        cfg = json.loads(data.decode('utf-8'))
        cfg['compatibilityLevel'] = 'JAVA_17'
        cfg['refmap'] = 'soulsbattlegrounds.refmap.json'
        for side in ('client', 'mixins', 'server'):
            if side in cfg:
                cfg[side] = [m for m in cfg[side] if m not in MIXINS_OFF]
        return json.dumps(cfg, indent=2).encode('utf-8')
    if not rel.endswith('.json'):
        return data
    text = data.decode('utf-8')
    if rel.startswith('data/'):
        text = text.replace('"neoforge:', '"forge:')
        if '/recipes/' in rel or '/advancements/' in rel:
            try:
                obj = json.loads(text)
            except ValueError:
                return text.encode('utf-8')
            if '/recipes/' in rel and isinstance(obj.get('result'), dict):
                obj['result'] = _item_stack_json(obj['result'])
            if '/advancements/' in rel:
                disp = obj.get('display')
                if isinstance(disp, dict) and isinstance(disp.get('icon'), dict):
                    disp['icon'] = _item_stack_json(disp['icon'])
            text = json.dumps(obj, indent=2, ensure_ascii=False)
    return text.encode('utf-8')


# Mixins que não entram no port (alvo não existe no 1.20.1 ou são refeitos em port1201/overrides).
MIXINS_OFF = set()

# ---------------------------------------------------------------- Java

# Classes vanilla 1.21 que não existem no 1.20.1 e moram num pacote que JÁ existe no 1.20.1: vão pro pacote do port.
CLASS_MOVES = {
    'net.minecraft.client.DeltaTracker': P + '.DeltaTracker',
    'net.minecraft.network.RegistryFriendlyByteBuf': P + '.RegistryFriendlyByteBuf',
    'net.minecraft.core.particles.ColorParticleOption': P + '.ColorParticleOption',
    'net.minecraft.client.gui.LayeredDraw': P + '.LayeredDraw',
    'net.minecraft.world.item.component.ItemAttributeModifiers': P + '.ItemAttributeModifiers',
    'net.minecraft.world.item.component.CustomData': P + '.CustomData',
    'net.minecraft.core.component.DataComponents': P + '.DataComponents',
    'net.minecraft.core.component.DataComponentType': P + '.DataComponentType',
    'org.joml.Matrix4fStack': P + '.Matrix4fStack',
}

SIMPLE = [
    # ResourceLocation 1.21 -> construtores do 1.20.1
    (r'ResourceLocation\.fromNamespaceAndPath\(', 'new ResourceLocation('),
    (r'ResourceLocation\.withDefaultNamespace\(', 'new ResourceLocation('),
    (r'ResourceLocation\.parse\(', 'new ResourceLocation('),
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


def _receiver_start(text, end):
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
        out.append(VX + '.v(' + recv + ', ' + args + ')' + text[end:j] + '.endVertex()')
        pos = j
    out.append(text[pos:])
    return ''.join(out)


def _render(text):
    if 'addVertex' in text:
        text = _vertices(text)
    text = re.sub(r'(?:com\.mojang\.blaze3d\.vertex\.)?Tesselator\.getInstance\(\)\s*\.begin\(', VX + '.begin(', text)
    text = re.sub(r'\.buildOrThrow\(\)', '.end()', text)
    text = re.sub(r'(?m)^import com\.mojang\.blaze3d\.vertex\.MeshData;\n', '', text)
    text = re.sub(r'\bMeshData\b', 'com.mojang.blaze3d.vertex.BufferBuilder.RenderedBuffer', text)
    text = re.sub(r'\b(b|buf|builder|buffer|bb)\.build\(\)', VX + r'.build(\1)', text)
    text = re.sub(r'(?m)^import com\.mojang\.blaze3d\.vertex\.ByteBufferBuilder;\n', '', text)
    text = re.sub(r'MultiBufferSource\.immediate\(new ByteBufferBuilder\(', 'MultiBufferSource.immediate(new com.mojang.blaze3d.vertex.BufferBuilder(', text)
    text = re.sub(r'(class \w+(?:<[^>{]*>)?) implements VertexConsumer\s*\{', r'\1 extends ' + P + r'.VertexConsumer121 {', text)
    text = re.sub(r'new VertexConsumer\(\)\s*\{', 'new ' + P + '.VertexConsumer121() {', text)
    return text


def _moves(text):
    for old, new in CLASS_MOVES.items():
        if old in text:
            text = text.replace(old, new)
    return text


def java(rel, text):
    text = _moves(text)
    text = _neo(text)
    if 'Data(' in text:
        text = _attachments(text)
    text = _render(text)
    # Forge não tem addListener(Class, Consumer).
    text = re.sub(r'\baddListener\(\s*((?:[\w.]+)\.class)\s*,', r'addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, \1,', text)
    # A entrada do mod no Forge é port.SoulsForge.
    if rel in ('com/starkinhon/battlegroundsmod/BattlegroundsMod.java', 'com/starkinhon/battlegroundsmod/BattlegroundsModClient.java'):
        text = re.sub(r'(?m)^@Mod\(.*\)\s*$', '', text)
    text = text.replace('ModConfigSpec', 'ForgeConfigSpec').replace('net.minecraftforge.common.ForgeConfigSpec', 'net.minecraftforge.common.ForgeConfigSpec')
    for pat, rep in SIMPLE:
        text = re.sub(pat, rep, text)
    return text
