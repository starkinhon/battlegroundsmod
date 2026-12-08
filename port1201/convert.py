# Souls: Battlegrounds - gera o código Forge 1.20.1 a partir de src/main (NeoForge 1.21.1).
# Uso: python3 -I port1201/convert.py <raiz do repo> <pasta de saída>
# Saída: <saída>/java e <saída>/resources. Ver port1201/README.md.
import hashlib
import json
import os
import re
import shutil
import sys

ROOT = os.path.abspath(sys.argv[1])
OUT = os.path.abspath(sys.argv[2])
SRC_JAVA = os.path.join(ROOT, 'src/main/java')
SRC_RES = os.path.join(ROOT, 'src/main/resources')
PORT = os.path.join(ROOT, 'port1201')
OVR_JAVA = os.path.join(PORT, 'overrides/java')
OVR_RES = os.path.join(PORT, 'overrides/resources')
OVR_INDEX = os.path.join(PORT, 'overrides/overrides.json')

sys.path.insert(0, PORT)
import rules  # noqa: E402  (port1201/rules.py: as trocas de texto)


def sha(path):
    with open(path, 'rb') as f:
        return hashlib.sha1(f.read()).hexdigest()


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    mode = 'wb' if isinstance(data, bytes) else 'w'
    if isinstance(data, bytes):
        with open(path, mode) as f:
            f.write(data)
    else:
        with open(path, mode, encoding='utf-8', newline='\n') as f:
            f.write(data)


def load_overrides():
    if os.path.exists(OVR_INDEX):
        with open(OVR_INDEX, encoding='utf-8') as f:
            return json.load(f)
    return {}


def main():
    if os.path.isdir(OUT):
        shutil.rmtree(OUT)
    index = load_overrides()
    stale = []

    # Java
    out_java = os.path.join(OUT, 'java')
    count = 0
    for d, _, files in os.walk(SRC_JAVA):
        for name in files:
            if not name.endswith('.java'):
                continue
            src = os.path.join(d, name)
            rel = os.path.relpath(src, SRC_JAVA).replace(os.sep, '/')
            if rel in rules.SKIP_JAVA:
                continue
            ovr = os.path.join(OVR_JAVA, rel)
            if os.path.exists(ovr):
                key = 'java/' + rel
                if index.get(key) and index[key] != sha(src):
                    stale.append(key)
                if os.path.getsize(ovr) == 0:
                    continue  # override vazio = arquivo fica de fora do port
                with open(ovr, encoding='utf-8') as f:
                    write(os.path.join(out_java, rel), f.read())
                count += 1
                continue
            with open(src, encoding='utf-8') as f:
                text = f.read()
            text = rules.java(rel, text)
            write(os.path.join(out_java, rel), text)
            count += 1

    # Recursos
    out_res = os.path.join(OUT, 'resources')
    rcount = 0
    for d, _, files in os.walk(SRC_RES):
        for name in files:
            src = os.path.join(d, name)
            rel = os.path.relpath(src, SRC_RES).replace(os.sep, '/')
            new_rel = rules.resource_path(rel)
            if new_rel is None:
                continue
            ovr = os.path.join(OVR_RES, rel)
            if os.path.exists(ovr):
                key = 'resources/' + rel
                if index.get(key) and index[key] != sha(src):
                    stale.append(key)
                if os.path.getsize(ovr) == 0:
                    continue
                src = ovr
            with open(src, 'rb') as f:
                data = f.read()
            data = rules.resource(new_rel, data)
            write(os.path.join(out_res, new_rel), data)
            rcount += 1

    # Access transformer: o da main + o do port, com os membros em nomes SRG (at-srg.json, gerado por tools/at_map.py).
    at_lines, missing = rules.access_transformer(
        open(os.path.join(SRC_RES, 'META-INF/accesstransformer.cfg'), encoding='utf-8').read(),
        open(os.path.join(PORT, 'accesstransformer-port.cfg'), encoding='utf-8').read())
    write(os.path.join(PORT, 'resources/META-INF/accesstransformer.cfg'), at_lines)
    if missing:
        print('ATENCAO: linhas de access transformer sem nome SRG (rodar port1201/tools/at_map.py):')
        for m in missing:
            print('  ' + m)
        if os.environ.get('PORT_STRICT') == '1':
            sys.exit(1)

    print(f'convert.py: {count} arquivos Java, {rcount} recursos em {OUT}')
    if stale:
        print('ATENCAO: a main mudou arquivos que tem override (refazer o override com a mudanca):')
        for s in stale:
            print('  ' + s)
        if os.environ.get('PORT_STRICT') == '1':
            sys.exit(1)


if __name__ == '__main__':
    main()
