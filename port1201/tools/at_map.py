# Gera port1201/at-srg.json: nome oficial (Mojang) -> nome SRG dos membros citados nos access transformers.
# Precisa dos mapeamentos (fora do repo): client_mappings.txt do 1.20.1 (Mojang) e mcp_mappings.tsrg (ForgeGradle).
# Uso: python3 -I port1201/tools/at_map.py client_mappings.txt mcp_mappings.tsrg cfg1 [cfg2 ...]
import json
import os
import re
import sys

PRIM = {'int': 'I', 'long': 'J', 'float': 'F', 'double': 'D', 'boolean': 'Z', 'byte': 'B', 'char': 'C', 'short': 'S', 'void': 'V'}


def jtype(t):
    dims = t.count('[]')
    t = t.replace('[]', '')
    d = PRIM.get(t) or 'L' + t.replace('.', '/') + ';'
    return '[' * dims + d


def load_mojang(path):
    classes, fields, methods = {}, {}, {}
    cur = None
    for line in open(path, encoding='utf-8'):
        if line.startswith('#'):
            continue
        if not line.startswith(' '):
            m = re.match(r'(\S+) -> (\S+):', line)
            cur = m.group(1)
            classes[cur] = m.group(2)
            continue
        line = line.strip()
        m = re.match(r'(?:\d+:\d+:)?(\S+) (\S+)\((.*)\)(?::\d+:\d+)? -> (\S+)', line)
        if m:
            ret, name, args, obf = m.groups()
            desc = '(' + ''.join(jtype(a) for a in args.split(',') if a) + ')' + jtype(ret)
            methods[(cur, name, desc)] = obf
            continue
        m = re.match(r'(\S+) (\S+) -> (\S+)', line)
        if m:
            fields[(cur, m.group(2))] = m.group(3)
    return classes, fields, methods


def load_tsrg(path):
    out = {}
    cur = None
    for line in open(path, encoding='utf-8'):
        if line.startswith('tsrg2'):
            continue
        if not line.startswith('\t'):
            cur = line.split()[0]
            out[cur] = {}
            continue
        if line.startswith('\t\t'):
            continue
        p = line.split()
        if len(p) == 3:
            out[cur][p[0]] = p[1]
        elif len(p) == 4:
            out[cur][p[0] + p[1]] = p[2]
    return out


def main():
    classes, fields, methods = load_mojang(sys.argv[1])
    srg = load_tsrg(sys.argv[2])

    def obf_desc(desc):
        return re.sub(r'L([^;]+);', lambda m: 'L' + classes.get(m.group(1).replace('/', '.'), m.group(1).replace('.', '/')).replace('.', '/') + ';', desc)

    result = {}
    for cfg in sys.argv[3:]:
        for line in open(cfg, encoding='utf-8'):
            line = line.split('#')[0].strip()
            p = line.split()
            if len(p) < 3:
                continue
            cls, member = p[1], p[2]
            if member.startswith('<init>'):
                continue
            ocls = classes[cls]
            if '(' in member:
                name, desc = member[:member.index('(')], member[member.index('('):]
                obf = methods[(cls, name, desc)]
                result[cls + ' ' + member] = srg[ocls][obf + obf_desc(desc)] + desc
            else:
                obf = fields[(cls, member)]
                result[cls + ' ' + member] = srg[ocls][obf]
    out = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), 'at-srg.json')
    with open(out, 'w') as f:
        json.dump(dict(sorted(result.items())), f, indent=1)
        f.write('\n')
    print(out, len(result))


if __name__ == '__main__':
    main()
