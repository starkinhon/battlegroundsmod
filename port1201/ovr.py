# Cria (ou renova) um override a partir da saída convertida atual, pra editar à mão depois.
# Uso: python3 -I port1201/ovr.py <saida_do_convert> java/com/.../Arquivo.java [--vazio]
import hashlib
import json
import os
import shutil
import sys

PORT = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(PORT)
INDEX = os.path.join(PORT, 'overrides/overrides.json')


def main():
    out, rel = sys.argv[1], sys.argv[2]
    empty = '--vazio' in sys.argv
    kind, path = rel.split('/', 1)
    src = os.path.join(ROOT, 'src/main', kind, path)
    dst = os.path.join(PORT, 'overrides', rel)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    if empty:
        open(dst, 'w').close()
    else:
        shutil.copyfile(os.path.join(out, rel), dst)
    index = json.load(open(INDEX)) if os.path.exists(INDEX) else {}
    with open(src, 'rb') as f:
        index[rel] = hashlib.sha1(f.read()).hexdigest()
    with open(INDEX, 'w') as f:
        json.dump(dict(sorted(index.items())), f, indent=1)
        f.write('\n')
    print(dst)


if __name__ == '__main__':
    main()
