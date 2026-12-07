# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
# Gera o QR do Pix (LivePix) da tela "Apoiar o mod" (client/ApoiarScreen).
# Uso: python tools/apoiar/gerar_qr.py https://livepix.gg/seulink
# Precisa de: pip install qrcode pillow
# Saida: src/main/resources/assets/soulsbattlegrounds/textures/gui/apoiar/pix_qr.png (preto no branco, 1 px por modulo,
# sem borda: a tela desenha a moldura branca e amplia sem borrar).
import sys
import qrcode

if len(sys.argv) != 2:
    sys.exit("uso: gerar_qr.py <link do LivePix>")
qr = qrcode.QRCode(border=0, box_size=1, error_correction=qrcode.constants.ERROR_CORRECT_M)
qr.add_data(sys.argv[1])
qr.make(fit=True)
qr.make_image(fill_color="black", back_color="white").convert("RGB").save(
    "src/main/resources/assets/soulsbattlegrounds/textures/gui/apoiar/pix_qr.png")
print("ok")
