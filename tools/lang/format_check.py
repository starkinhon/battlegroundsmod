#!/usr/bin/env python3
"""Verificador de "Format error" nos arquivos de lingua.

O Minecraft passa todo texto traduzido por um formatador (I18n.get usa String.format,
Component.translatable usa o proprio parser). Um "%" solto, como em "50% do poder",
quebra o formatador e o jogo mostra "Format error: <texto>" no lugar da frase.
Porcentagem no texto tem que ser escrita "%%". Os unicos marcadores aceitos sao
%s, %1$s (com numero) e %%.

Tambem confere que en_us e pt_br de cada chave pedem os mesmos argumentos.
"""
import glob
import json
import re
import sys

VALID = re.compile(r'%%|%(\d+)\$s|%s')


def scan(value):
    """Devolve (argumentos, problemas) de um texto."""
    args, bad, pos = [], [], 0
    for m in VALID.finditer(value):
        if '%' in value[pos:m.start()]:
            bad.append(value[pos:m.start()])
        tok = m.group(0)
        if tok == '%s':
            args.append(None)
        elif tok != '%%':
            args.append(int(m.group(1)))
        pos = m.end()
    if '%' in value[pos:]:
        bad.append(value[pos:])
    return args, bad


def main():
    fails = 0
    for d in sorted(set(p.rsplit('/', 1)[0] for p in glob.glob('src/*/resources/assets/*/lang/*.json'))):
        files = {}
        for path in sorted(glob.glob(d + '/*.json')):
            with open(path, encoding='utf-8') as f:
                files[path] = json.load(f)
            for key, value in files[path].items():
                _, bad = scan(value)
                if bad:
                    fails += 1
                    print(f'{path}: "{key}" tem "%" solto (escreva %% pra porcentagem): {value[:120]!r}')
        en, pt = d + '/en_us.json', d + '/pt_br.json'
        if en in files and pt in files:
            for key, value in files[en].items():
                if key not in files[pt]:
                    continue
                a, _ = scan(value)
                b, _ = scan(files[pt][key])
                if len(a) != len(b) or sorted(x for x in a if x) != sorted(x for x in b if x):
                    fails += 1
                    print(f'{d}: "{key}" pede argumentos diferentes em en_us e pt_br')
    if fails:
        print(f'{fails} problema(s) de formato nos arquivos de lingua.')
        sys.exit(1)
    print('Arquivos de lingua sem erro de formato.')


if __name__ == '__main__':
    main()
