# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
# Folha de contato dos panoramas, pra escolher quais vão pro menu sem abrir 6 imagens por pasta.
#   python tools/panorama/folhas.py <pasta_com_panoramas> [<outra> ...] <saida>
# Cada subpasta (panorama_0..5.png) vira <saida>/<subpasta>.jpg: as 4 faces do lado numa faixa + céu e chão menores.
import sys
from pathlib import Path

from PIL import Image

F = 200


def main(args):
    out = Path(args[-1])
    out.mkdir(parents=True, exist_ok=True)
    for raiz in map(Path, args[:-1]):
        for pasta in sorted(p for p in raiz.iterdir() if (p / "panorama_5.png").exists()):
            folha = Image.new("RGB", (F * 4, F + F // 2), (20, 20, 20))
            for i in range(4):
                folha.paste(Image.open(pasta / f"panorama_{i}.png").convert("RGB").resize((F, F)), (i * F, 0))
            for j, i in enumerate((4, 5)):
                folha.paste(Image.open(pasta / f"panorama_{i}.png").convert("RGB").resize((F // 2, F // 2)), (j * F // 2, F))
            folha.save(out / f"{raiz.name}__{pasta.name}.jpg", quality=80)
            print(pasta.name)


if __name__ == "__main__":
    main(sys.argv[1:])
