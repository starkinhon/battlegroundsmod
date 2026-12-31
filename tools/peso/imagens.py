# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Deixa as imagens do mod menores. Pode rodar quantas vezes quiser: só troca um arquivo quando o novo é menor.

  python3 tools/peso/imagens.py sem-perda [arquivo.png ...]   todos os PNG (ou só os citados), pixel por pixel iguais
  python3 tools/peso/imagens.py ilhas                          textures/gui/ilhas: apaga da metade de trás (_a) o que a da
                                                               frente (_f) sempre cobre, e aperta sem perda
  python3 tools/peso/imagens.py panoramas                      souls_panorama: cada face vira .jpg (4:4:4) quando a medida
                                                               deixa e compensa; o jogo lê os dois (client/SoulsPanorama)
  python3 tools/peso/imagens.py confere <assets de antes>      compara os PNG com uma cópia antiga da pasta assets

Imagem nova: ponha o PNG no lugar e rode `sem-perda` com o caminho dele. Todas de uma vez levam mais de uma hora.
Precisa de: pip install pillow numpy scipy; cargo install oxipng; e, para `panoramas`, cjpegli e ssimulacra2 (libjxl
0.11, pacote jxl-linux-x86_64-static do GitHub) no PATH ou na pasta da variável JXL.

- O RGB embaixo do alfa 0 fica como está (há shader e código que leem). Só `ilhas` mexe em pixel, e só nos escondidos.
- O aviso de direitos dentro dos PNG (Copyright, Author, Disclaimer) fica; o resto dos metadados sai.
- fx/jw/tex é lido com ImageIO, que clareia PNG cinza: esses nunca viram cinza.
"""
import io
import os
import shutil
import struct
import subprocess
import sys
import tempfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import numpy as np
from PIL import Image

ASSETS = Path(__file__).resolve().parents[2] / "src/main/resources/assets"
GUI = ASSETS / "soulsbattlegrounds/textures/gui"
AVISO = (b"Copyright", b"Author", b"Disclaimer")
# panoramas: a nota mínima do SSIMULACRA2 contra o PNG (acima de 80 já não se vê a 100%) e quanto tem que ganhar
NOTA, GANHO, MINIMO = 84, .9, 10_000


def rgba(p):
    return np.asarray(Image.open(p).convert("RGBA"))


def pedacos(b):
    i = 8
    while i < len(b):
        n = struct.unpack(">I", b[i:i + 4])[0]
        yield b[i + 4:i + 8], b[i:i + 12 + n]
        i += 12 + n


def aviso(b):
    return b"".join(c for t, c in pedacos(b) if t == b"tEXt" and c[8:].split(b"\0")[0] in AVISO)


def com_aviso(b, texto):
    # logo depois do IHDR
    return b[:33] + texto + b[33:]


def oxipng(p, *mais):
    with tempfile.TemporaryDirectory() as d:
        q = Path(d) / "a.png"
        shutil.copy(p, q)
        ng = ["--ng"] if "fx/jw/tex" in Path(p).as_posix() else []
        subprocess.run(["oxipng", "-q", "-o", "max", "--strip", "all", "-t", "1", *ng, *mais, str(q)], check=True)
        return q.read_bytes()


def grava(p, novos):
    """Fica com o menor dos candidatos (sem metadados) se for menor que o arquivo e igual em todo pixel."""
    velho = Path(p).read_bytes()
    novo = com_aviso(min(novos, key=len), aviso(velho))
    if len(novo) >= len(velho):
        return 0
    if not np.array_equal(rgba(p), rgba(io.BytesIO(novo))):
        raise SystemExit(f"pixel diferente: {p}")
    Path(p).write_bytes(novo)
    return len(velho) - len(novo)


def aperta(p):
    return grava(p, [oxipng(p), oxipng(p, "-z", "--ziwi", "5")])


def sem_perda(ps):
    with ThreadPoolExecutor(os.cpu_count()) as e:
        ganho = list(e.map(aperta, ps))
    print(f"{len(ps)} PNG, {sum(g > 0 for g in ganho)} menores, {sum(ganho) / 1e6:.2f} MB a menos")


def ilhas():
    # O Livro e o X1 pintam sempre as duas metades juntas, no mesmo lugar e opacas (livro/Ilhas.le, X1Arte.ilha). Um
    # pixel de folga em volta: a borda da frente continua com o que tinha atrás.
    from scipy.ndimage import minimum_filter
    mudou = []
    for a in sorted((GUI / "ilhas").glob("*_a.png")):
        tras, frente = rgba(a).copy(), rgba(a.with_name(a.name[:-6] + "_f.png"))
        some = (minimum_filter(frente[..., 3], 3) == 255) & (tras[..., 3] > 0)
        if some.any():
            im = Image.open(a)
            # continua nas mesmas cores da paleta, com o índice que já era o vazio
            ix = np.asarray(im).copy()
            assert im.mode == "P", a
            vazio = np.flatnonzero(np.asarray(im.convert("RGBA"))[..., 3].ravel() == 0)
            ix[some] = ix.ravel()[vazio[0]]
            novo = Image.fromarray(ix, "P")
            novo.putpalette(im.getpalette())
            novo.save(a, transparency=im.info["transparency"])
            tras[some] = rgba(a)[some]
            assert (tras[some][:, 3] == 0).all() and np.array_equal(tras, rgba(a)), a
            mudou.append(a)
    sem_perda(mudou)


def jxl(nome):
    return str(Path(os.environ["JXL"]) / nome) if "JXL" in os.environ else nome


def face(p):
    velho = p.stat().st_size
    with tempfile.TemporaryDirectory() as d:
        a, j, b = (os.path.join(d, n) for n in ("a.png", "a.jpg", "b.png"))
        Image.open(p).convert("RGB").save(a)
        # -p 0: sem varredura progressiva, que o jogo leva o dobro do tempo pra ler. Abaixo de 90 o céu começa a ter faixa.
        for q in range(90, 97):
            subprocess.run([jxl("cjpegli"), a, j, "-q", str(q), "--chroma_subsampling=444", "-p", "0"], check=True, capture_output=True)
            if os.path.getsize(j) > min(velho * GANHO, velho - MINIMO):
                break
            Image.open(j).save(b)
            nota = float(subprocess.run([jxl("ssimulacra2"), a, b], check=True, capture_output=True, text=True).stdout)
            if nota >= NOTA:
                n = os.path.getsize(j)
                shutil.copy(j, p.with_suffix(".jpg"))
                p.unlink()
                return f"{p.parent.name}/{p.stem}: {velho} -> {n} (jpg {q}, nota {nota:.1f})", velho - n
    return f"{p.parent.name}/{p.stem}: {velho}, fica PNG", 0


def panoramas():
    with ThreadPoolExecutor(os.cpu_count()) as e:
        r = list(e.map(face, sorted((GUI / "title/souls_panorama").glob("*/panorama_?.png"))))
    print(*(x[0] for x in r), f"{sum(x[1] for x in r) / 1e6:.2f} MB a menos", sep="\n")


def confere(antes):
    ps = sorted(Path(antes).rglob("*.png"))
    dif = [p for p in ps if not (q := ASSETS / p.relative_to(antes)).exists() or not np.array_equal(rgba(p), rgba(q))]
    print(f"{len(ps)} PNG, {len(dif)} faltando ou com pixel diferente", *dif, sep="\n")


if __name__ == "__main__":
    o, resto = (sys.argv[1:2] or [""])[0], sys.argv[2:]
    if o == "sem-perda":
        sem_perda([Path(p) for p in resto] or sorted(ASSETS.rglob("*.png")))
    elif o == "ilhas":
        ilhas()
    elif o == "panoramas":
        panoramas()
    elif o == "confere" and resto:
        confere(resto[0])
    else:
        raise SystemExit(__doc__)
