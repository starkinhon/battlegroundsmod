// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.client;

import com.starkinhon.battlegroundsmod.client.cena.Filme;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// Uma cutscene do Gauntlet parada em cada tempo pedido, com print: /devc cena sukuna_inicio 1 4.5 12
final class CenaDev extends Screen {
    private final Filme filme;
    private final String[] tempos;
    private final long abriu = Util.getMillis();
    private int i, quadros;
    private long soma;

    CenaDev(String id, String[] tempos) {
        super(Component.empty());
        filme = Filme.abre(id);
        this.tempos = tempos;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int x, int y, float p) {
    }

    @Override
    public void render(GuiGraphics g, int x, int y, float p) {
        if (filme.falhou() || i >= tempos.length) {
            System.out.println("[cena] " + filme.id() + (filme.falhou() ? " FALHOU" : " fim, ms por quadro " + soma / Math.max(1, quadros)));
            onClose();
            return;
        }
        if (!filme.pronto()) {
            filme.prepara(200_000_000);
            g.fill(0, 0, width, height, 0xFF000000);
            if (filme.pronto()) {
                System.out.println("[cena] " + filme.id() + " pronto em " + (Util.getMillis() - abriu) + " ms");
            }
            return;
        }
        g.flush();
        long t = Util.getMillis();
        filme.pinta(Float.parseFloat(tempos[i]));
        org.lwjgl.opengl.GL11.glFinish();
        soma += Util.getMillis() - t;
        // o print pega a tela como ela está no fim do quadro anterior
        if (++quadros % 3 == 0) {
            i++;
        } else if (quadros % 3 == 2) {
            Gravador.print("cena/" + filme.id() + "-" + tempos[i]);
        }
    }

    @Override
    public void removed() {
        filme.apaga();
    }
}
