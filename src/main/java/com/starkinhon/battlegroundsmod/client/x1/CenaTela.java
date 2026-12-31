// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.challenge.Gauntlet;
import com.starkinhon.battlegroundsmod.challenge.X1;
import com.starkinhon.battlegroundsmod.client.cena.Filme;
import com.starkinhon.battlegroundsmod.client.livro.Sons;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

// The Gauntlet's cutscenes in the game (approved by Stark 2026-12-31): the villain's arrival before the fight, and what he does
// to the place when he wins. The film is made ready behind the screen that comes before it; everyone in the fight sees it
// together and any of them can ask to skip it.
public final class CenaTela extends Screen {
    // longest a slow computer holds the others, in ms
    private static final long ESPERA = 25_000;
    // the hero of each page's film: where the team begins among its people (from the end when negative)
    private static final int TIME = 4;
    private static Filme filme;
    private static long pedidoAt;
    private static boolean escalado;

    private final X1Arte a = new X1Arte();
    private final Sons sons = new Sons("gauntlet");
    private final List<Sons.Som> tocando = new ArrayList<>();
    private final String id;
    private boolean[] tocou;
    // seconds of the film, and the clock it follows
    private float t = -1;
    private long antes;

    CenaTela() {
        super(Component.translatable("screen.soulsbattlegrounds.gauntlet"));
        id = nome(X1Client.cenaFinal);
    }

    private static String nome(boolean fim) {
        return X1Client.alma[X1Client.tam] + (fim ? "_final" : "_inicio");
    }

    // ---- getting it ready

    private static void quer(boolean fim) {
        String n = nome(fim);
        if (filme != null && filme.id().equals(n)) {
            return;
        }
        larga();
        filme = Filme.abre(n);
        pedidoAt = Util.getMillis();
        escalado = false;
    }

    static void larga() {
        if (filme != null) {
            filme.apaga();
            filme = null;
        }
    }

    // Whether this computer can begin (or will never have it: then it shows the words and no film).
    static boolean pronto() {
        return filme != null && (filme.pronto() || filme.falhou() || Util.getMillis() - pedidoAt > ESPERA);
    }

    // Each frame: a little more of the film goes to the card.
    static void quadro() {
        if (!X1Client.gauntlet || X1Client.fase < X1.LOAD) {
            larga();
            return;
        }
        if (X1Client.fase == X1.LOAD) {
            quer(false);
        } else if (X1Client.fase == X1.KO && X1Client.vencedor == 1) {
            quer(true);
        } else if (X1Client.fase != X1.SCENE && X1Client.fase != X1.KO) {
            larga();
        }
        if (filme == null) {
            return;
        }
        if (filme.lido() && !escalado) {
            escalado = true;
            escala();
        }
        filme.prepara(X1Client.fase == X1.KO ? 5_000_000 : 14_000_000);
    }

    // The heroes of this fight are the ones who come in the film. Whoever is in both stays in their own place.
    private static void escala() {
        List<String> gente = filme.gente();
        int de = filme.id().equals("pain_inicio") ? 1 : gente.size() - TIME;
        List<Integer> livres = new ArrayList<>();
        if (X1Client.eu < X1Client.tam) {
            livres.add(X1Client.eu);
        }
        for (int k = 0; k < X1Client.tam; k++) {
            if (k != X1Client.eu) {
                livres.add(k);
            }
        }
        while (livres.size() > TIME) {
            livres.remove(livres.size() - 1);
        }
        boolean[] feito = new boolean[TIME];
        for (int i = 0; i < TIME; i++) {
            String g = gente.get(de + i);
            for (int k : livres) {
                if (X1Client.alma[k].equals(g)) {
                    livres.remove((Integer) k);
                    feito[i] = true;
                    break;
                }
            }
        }
        for (int i = 0; i < TIME; i++) {
            if (feito[i]) {
                continue;
            }
            if (livres.isEmpty()) {
                filme.elenco(de + i, null);
            } else {
                X1Arte.Ficha f = X1Arte.ficha(X1Arte.indice(X1Client.alma[livres.remove(0)]));
                filme.elenco(de + i, new String[] {f.pele().toString(), f.slim() ? "slim" : ""});
            }
        }
    }

    // ---- the screen

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int x, int y, float partial) {
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        long agora = Util.getMillis();
        float dt = antes == 0 ? 0 : Math.min(250, agora - antes);
        antes = agora;
        if (minecraft.isPaused()) {
            dt = 0;
        }
        boolean tem = filme != null && filme.id().equals(id) && filme.pronto() && !filme.falhou();
        float fim = tem ? filme.fim() : 0, certo = fim - X1Client.cenaResta();
        if (tem) {
            // the server's clock is the one that counts; small differences would only make it jump
            t = t < 0 || Math.abs(certo - t) > .6f ? Math.max(0, certo) : t + dt / 1000;
        }
        g.flush();
        boolean pintou = tem && X1Client.cenaComecou && filme.pinta(t);
        a.mede();
        a.anda();
        a.comeca(g);
        try {
            if (!pintou) {
                a.cobre(TINTA, 1);
            } else {
                texto();
                som(dt);
            }
            pula();
        } finally {
            a.termina(g);
        }
    }

    private void texto() {
        List<float[]> f = filme.falas();
        for (int i = 0; i < f.size(); i++) {
            float[] q = f.get(i);
            if (t >= q[0] && t <= q[1]) {
                String s = I18n.get("cena.soulsbattlegrounds." + id + "." + i);
                float al = Math.min(sai((t - q[0]) / .3f), sai((q[1] - t) / .3f)), k = a.p.larg(s, 6, false) > 600 ? 5 : 6;
                a.esc(s, 320, 298 - a.fora * .8f, PAPEL, k, 0, al, false, TINTA);
            }
        }
    }

    private void pula() {
        if (t < 1) {
            return;
        }
        int gente = 0, sim = 0;
        for (int k = 0; k <= X1Client.tam; k++) {
            if (!X1Client.robo[k]) {
                gente++;
                sim += X1Client.voto[k] ? 1 : 0;
            }
        }
        String s = gente > 1 && sim > 0 ? GauntletScreen.tr("pular_n", sim, gente) : GauntletScreen.tr("pular");
        a.esc(s, 632 - a.lado, 344 - a.fora, PAPEL, 3, 1, .75f * lim(t - 1), false, TINTA);
    }

    private void som(float dt) {
        List<Filme.Som> l = filme.som();
        if (tocou == null) {
            tocou = new boolean[l.size()];
            for (int i = 0; i < l.size(); i++) {
                tocando.add(null);
                tocou[i] = l.get(i).em() < t - 1;       // came late: what already went by is not played over what is on now
            }
        }
        for (int i = 0; i < l.size(); i++) {
            Filme.Som s = l.get(i);
            if (!tocou[i] && t >= s.em()) {
                tocou[i] = true;
                tocando.set(i, sons.toca(s.nome(), 20 * (float) Math.log10(s.volume() / 1.4f)));
            }
            if (s.ate() > 0 && t >= s.ate() && tocando.get(i) != null) {
                tocando.get(i).corta(400);
                tocando.set(i, null);
            }
        }
        sons.passo(dt);
    }

    private boolean pede() {
        if (t > .4f && !X1Client.voto[X1Client.eu]) {
            GauntletClient.manda(Gauntlet.PULA);
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return pede();
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 32 || key == 256 || key == 257) {
            return pede();
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void removed() {
        for (Sons.Som s : tocando) {
            if (s != null) {
                s.corta(1);
            }
        }
        sons.passo(1);
        sons.fecha();
        a.fecha();
    }

    // Nothing of the world is seen behind it, so nothing of it is drawn (mixin/GameRendererMixin).
    public static boolean cobre() {
        return Minecraft.getInstance().screen instanceof CenaTela;
    }
}
