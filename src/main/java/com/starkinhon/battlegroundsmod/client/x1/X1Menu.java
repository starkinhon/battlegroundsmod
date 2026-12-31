// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.challenge.X1;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

// Where the Modo X1 is found (Stark 2026-12-27: "alguma coisa mais visível ainda"): a wide band in the pause menu, under
// "Voltar ao jogo", and in the title menu, under "Multijogador". And the call of a friend, in the corner of whatever is open.
final class X1Menu {
    private static X1Arte arte;
    private static final List<float[]> BOTOES = new ArrayList<>();

    private X1Menu() {
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOW, X1Menu::init);
        Pausa.register();
        BolsaArte.register();
        Titulo.register();
        NeoForge.EVENT_BUS.addListener(X1Menu::depois);
        NeoForge.EVENT_BUS.addListener(X1Menu::clique);
    }

    private static X1Arte arte() {
        if (arte == null) {
            arte = new X1Arte();
        }
        return arte;
    }

    private static final class Faixa extends AbstractButton {
        private final Runnable faz;

        Faixa(int x, int y, int w, int h, Runnable faz) {
            super(x, y, w, h, Component.translatable("screen.soulsbattlegrounds.x1"));
            this.faz = faz;
        }

        @Override
        public void onPress() {
            faz.run();
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            X1Arte a = arte();
            a.anda();
            // on the menu's own grid, not on the page of the X1's screens
            a.p.S = Math.max(1, (int) Minecraft.getInstance().getWindow().getGuiScale());
            a.p.comeca(g, a.p.S);
            try {
                a.faixa(getX() + 2, getY() + 2, getWidth() - 4, getHeight() - 4, isHoveredOrFocused());
            } finally {
                a.p.termina();
            }
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    private static boolean chave(AbstractWidget w, String... chaves) {
        return w.getMessage().getContents() instanceof TranslatableContents t && List.of(chaves).contains(t.getKey());
    }

    private static void init(ScreenEvent.Init.Post event) {
        Screen s = event.getScreen();
        boolean pausa = s instanceof PauseScreen p && p.showsPauseMenu();
        if (!pausa && !(s instanceof TitleScreen)) {
            return;
        }
        // the middle column (other mods keep to the corners), and the button this one goes under
        int mid = s.width / 2;
        AbstractWidget cima = null;
        List<AbstractWidget> coluna = new ArrayList<>();
        for (GuiEventListener l : event.getListenersList()) {
            if (l instanceof AbstractWidget w && w.visible && !(w instanceof StringWidget) && w.getX() >= mid - 128 && w.getX() + w.getWidth() <= mid + 128) {
                coluna.add(w);
                if (chave(w, pausa ? new String[] {"menu.returnToGame"} : new String[] {"menu.multiplayer", "menu.online"})
                        && (cima == null || !chave(cima, "menu.multiplayer"))) {
                    cima = w;
                }
            }
        }
        if (cima == null) {
            return;
        }
        boolean lutando = pausa && X1Client.fase >= X1.LOAD;
        int fundo = 0, topo = cima.getY(), em = cima.getY() + cima.getHeight();
        for (AbstractWidget w : coluna) {
            fundo = Math.max(fundo, w.getY() + w.getHeight());
            topo = Math.min(topo, w.getY());
        }
        // as tall as there is room for; in a small window the whole column goes up a little too
        int teto = pausa ? 52 : 80, base = s.height - (pausa ? 4 : 12), livre = base - fundo + Math.max(0, topo - teto), h = lutando ? 20 : Math.clamp(livre - 4, 20, 52);
        int sobe = Math.clamp(fundo + h + 4 - base, 0, Math.max(0, topo - teto));
        // the pause menu makes room upwards, below its title, so that the buttons under the band stay where they were
        // (Stark 2026-12-28: "pode subir isso? tá mais pra baixo")
        if (pausa) {
            sobe = Math.max(sobe, Math.clamp(topo - 60, 0, h + 4));
        }
        for (AbstractWidget w : coluna) {
            w.setY(w.getY() - sobe + (w.getY() >= em ? h + 4 : 0));
        }
        int y = em - sobe + 4;
        if (lutando) {
            event.addListener(Button.builder(Component.translatable("screen.soulsbattlegrounds.x1.desistir").withStyle(net.minecraft.ChatFormatting.RED), b -> {
                Minecraft mc = Minecraft.getInstance();
                if (TorneioClient.passo == 0) {
                    X1Client.manda(X1.QUIT);
                    mc.setScreen(null);
                    return;
                }
                // in a tournament the whole bracket goes with the fight
                mc.setScreen(new net.minecraft.client.gui.screens.ConfirmScreen(sim -> {
                    if (sim) {
                        X1Client.manda(X1.QUIT);
                    }
                    mc.setScreen(sim ? null : s);
                }, Component.translatable("screen.soulsbattlegrounds.torneio.confirma"), Component.translatable("screen.soulsbattlegrounds.torneio.confirma_perde"),
                        Component.translatable("screen.soulsbattlegrounds.x1.sair"), Component.translatable("screen.soulsbattlegrounds.torneio.confirma_fica")));
            }).bounds(mid - 102, y, 204, 20).build());
        } else {
            event.addListener(new Faixa(mid - 102, y, 204, h, () -> Minecraft.getInstance().setScreen(new X1Screen(s))));
        }
    }

    // ---------------------------------------------------------------- the call

    static boolean chamando() {
        return !X1Client.convite.isEmpty();
    }

    static ResourceLocation pele(String nome) {
        var c = Minecraft.getInstance().getConnection();
        var i = c == null ? null : c.getPlayerInfo(nome);
        return i == null ? DefaultPlayerSkin.getDefaultTexture() : i.getSkin().texture();
    }

    static boolean fina(String nome) {
        var c = Minecraft.getInstance().getConnection();
        var i = c == null ? null : c.getPlayerInfo(nome);
        return i != null && i.getSkin().model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM;
    }

    // Top right corner. mouse = there is a cursor to answer with; else it says where to.
    static void chamada(X1Arte a, boolean mouse) {
        BOTOES.clear();
        String de = X1Client.convite;
        String um = X1Arte.tr("chamou", de), dois = X1Arte.tr(X1Client.conviteTam == X1Client.TORNEIO ? "chamou2_torneio" : X1Client.conviteTam == X1Client.GAUNTLET ? "chamou2_gauntlet" : X1Client.conviteTam > 1 ? "chamou2_" + X1Client.conviteTam : "chamou2");
        float w = Math.max(202, a.p.larg(um) + 72), e = X1Arte.passa(X1Client.desde(X1Client.conviteAt) / 320, 1.4f), x = a.x1 - (w + 12 + a.lado) * e, y = a.y0 + 12 + a.fora;
        int[] r = X1Arte.fichas().get(X1Arte.indice("madara")).r();
        a.p.caixa(X1Arte.TINTA, x - 3, y - 3, w + 6, 60);
        a.p.caixa(r[3], x, y, w, 54);
        for (int j = 0; j < 54; j++) {
            a.p.caixa(r[4], x, y + j, 70 + (54 - j) * .4f, 1);
        }
        a.cabeca(pele(de), x + 12, y + 9, 36, 1);
        a.esc(um, x + 62, y + 7, BRANCO, 3, -1, 1, false, r[1]);
        a.esc(dois, x + 62, y + 18, BRANCO, 3, -1, 1, false, r[1]);
        int s = Math.max(0, (int) ((X1Client.conviteAte - net.minecraft.Util.getMillis() + 999) / 1000));
        if (!mouse) {
            a.esc(X1Arte.tr("responder", s), x + 62, y + 35, 0xFFE6A0, 3, -1, 1, false, r[1]);
            return;
        }
        float mx = a.mouseX(), my = a.mouseY(), X = x + 60;
        for (int k = 0; k < 2; k++) {
            String t = k == 0 ? X1Arte.tr("aceitar") : X1Arte.tr("recusar", s);
            float bw = a.p.larg(t) + 16;
            boolean hv = mx >= X && mx < X + bw && my >= y + 32 && my < y + 50;
            a.p.caixa(X1Arte.TINTA, X - 1, y + 32, bw + 2, 17);
            a.p.caixa(hv ? X1Arte.PAPEL : k == 0 ? X1Arte.VERDE : X1Arte.CINZA, X, y + 33, bw, 15);
            a.esc(t, X + bw / 2, y + 37, hv || k == 0 ? X1Arte.TINTA : BRANCO, 3, 0, 1, false, -1);
            BOTOES.add(new float[] {X, y + 32, bw, 18, k});
            X += bw + 6;
        }
    }

    private static void depois(ScreenEvent.Render.Post event) {
        if (!chamando() || event.getScreen() instanceof TitleScreen) {
            BOTOES.clear();
            return;
        }
        X1Arte a = arte();
        a.mede();
        event.getGuiGraphics().pose().pushPose();
        event.getGuiGraphics().pose().translate(0, 0, 500);
        a.comeca(event.getGuiGraphics());
        try {
            chamada(a, true);
        } finally {
            a.termina(event.getGuiGraphics());
            event.getGuiGraphics().pose().popPose();
        }
    }

    private static void clique(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!chamando() || event.getButton() != 0) {
            return;
        }
        X1Arte a = arte();
        float x = a.mouseX(), y = a.mouseY();
        for (float[] b : BOTOES) {
            if (x >= b[0] && x < b[0] + b[2] && y >= b[1] && y < b[1] + b[3]) {
                a.toca(b[4] == 0 ? "liga" : "fecha", -7);
                if (X1Client.conviteTam == X1Client.GAUNTLET) {
                    GauntletClient.manda(b[4] == 0 ? com.starkinhon.battlegroundsmod.challenge.Gauntlet.ACEITAR : com.starkinhon.battlegroundsmod.challenge.Gauntlet.RECUSAR);
                } else if (X1Client.conviteTam == X1Client.TORNEIO) {
                    TorneioClient.manda(b[4] == 0 ? com.starkinhon.battlegroundsmod.challenge.Torneio.ACEITAR : com.starkinhon.battlegroundsmod.challenge.Torneio.RECUSAR);
                } else {
                    X1Client.manda(b[4] == 0 ? X1.ACCEPT : X1.DECLINE, X1Client.convite);
                }
                X1Client.convite = "";
                event.setCanceled(true);
                return;
            }
        }
    }
}
