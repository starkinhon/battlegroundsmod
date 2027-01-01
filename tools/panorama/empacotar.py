# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
# Empacota panoramas do /souls panorama pro menu do mod (SoulsPanorama sorteia um por abertura do jogo).
#   python3 tools/panorama/empacotar.py <pasta_do_panorama> [<outra> ...] [--nome nome_final]
# Cada pasta (panorama_0..5.png) vira src/main/resources/assets/soulsbattlegrounds/textures/gui/title/souls_panorama/<nome>/
# com as 6 faces em 256 cores (pontilhado): ~1,9 MB por panorama em vez de ~9 MB, sem diferença visível no menu
# (o jar vai pro CurseForge, cada panorama pesa no download). Depois rode tools/peso/imagens.py panoramas, que passa pra
# .jpg as faces em que isso vale a pena, e sem-perda nas que ficarem .png. Sem --nome: nome da pasta sem a data, e _2, _3... se repetir.
import re
import sys
from pathlib import Path

from PIL import Image

DEST = Path(__file__).resolve().parents[2] / "src/main/resources/assets/soulsbattlegrounds/textures/gui/title/souls_panorama"


def main(args):
    nome = None
    if "--nome" in args:
        i = args.index("--nome")
        nome = args[i + 1]
        args = args[:i] + args[i + 2:]
    for pasta in map(Path, args):
        base = nome or re.sub(r"_\d{4}-\d{2}-\d{2}_\d{2}-\d{2}-\d{2}(_\d+)?$", "", pasta.name).lower()
        final = base
        n = 2
        while (DEST / final).exists():
            final = f"{base}_{n}"
            n += 1
        (DEST / final).mkdir(parents=True)
        for f in range(6):
            im = Image.open(pasta / f"panorama_{f}.png").convert("RGB")
            q = im.quantize(256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.FLOYDSTEINBERG)
            q.save(DEST / final / f"panorama_{f}.png", optimize=True)
        print(final)


if __name__ == "__main__":
    main(sys.argv[1:])
