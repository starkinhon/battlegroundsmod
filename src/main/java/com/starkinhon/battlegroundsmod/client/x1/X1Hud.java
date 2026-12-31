// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.OURO;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.VERM;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.tr;

import java.util.Set;

import com.starkinhon.battlegroundsmod.challenge.X1;
import com.starkinhon.battlegroundsmod.client.x1.X1Arte.Ficha;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

// The bars of the Modo X1 over the fight (Stark 2026-12-28: "manter o timer e o rounds, a barra de vida ali"): the two lives,
// the 99 s, the rounds won, the combo, "Round 1", "Lutem!", K.O. and the ink between rounds.
public final class X1Hud {
    private static final Set<net.minecraft.resources.ResourceLocation> FORA = Set.of(VanillaGuiLayers.BOSS_OVERLAY, VanillaGuiLayers.EFFECTS);
    // the first round comes in under the VS screen opening (X1Screen.VSF less where it opens)
    static final float ABRE = 850;
    private static X1Arte arte;
    private static int somFase, somRound, som;
    private static float bateu;
    private static final float[] ANTES = {1, 1, 1, 1, 1, 1};

    private X1Hud() {
    }

    // The boss bar and the effects' icons are where the lives go.
    public static void onRenderLayer(RenderGuiLayerEvent.Pre event) {
        boolean xp = event.getName().equals(VanillaGuiLayers.EXPERIENCE_BAR) || event.getName().equals(VanillaGuiLayers.EXPERIENCE_LEVEL);
        if (X1Client.barras() && FORA.contains(event.getName()) || xp && X1Client.assistindo()) {
            event.setCanceled(true);
        }
    }

    // Nothing of another mod over the lives (Stark 2026-12-28: "nada fique acima da barra d vida"). What other mods draw, in a
    // layer of theirs or after every layer, is cut at the strip where the lives are; the rest of the screen is still theirs.
    // ToroHealth's box, which is only there, is not drawn at all (mixin/ToroHealthMixin).
    private static boolean corta;

    private static void corta(GuiGraphics g) {
        solta(g);
        if (!X1Client.lutando() || arte == null || Minecraft.getInstance().options.hideGui) {
            return;
        }
        g.flush();
        g.enableScissor(0, (int) Math.ceil(altura() * arte.k()), g.guiWidth(), g.guiHeight());
        corta = true;
    }

    // How far down the bars go, in units of the page. They stand on the top of the window, also in a tall one.
    private static float altura() {
        return arte.OY + arte.y0 + arte.fora + 68 + (X1Client.tam - 1) * 24;
    }

    // The same, in the game's own grid.
    static int fim() {
        return arte == null ? 0 : (int) Math.ceil(altura() * arte.k());
    }

    // The same, in the units of what stays in the corner (QuestHud, FirstTips).
    public static int embaixo() {
        return arte == null ? 10 : (int) Math.ceil(altura() * arte.k() * Minecraft.getInstance().getWindow().getGuiScale() / X1Arte.canto());
    }

    private static void solta(GuiGraphics g) {
        if (corta) {
            corta = false;
            g.flush();
            g.disableScissor();
        }
    }

    public static void antesDaCamada(RenderGuiLayerEvent.Pre event) {
        String de = event.getName().getNamespace();
        if (de.startsWith("xaero") && X1Client.barras()) {
            // the minimap stands in the corner of the bars and would be left with half of it: it steps aside whole, as the boss bar
            event.setCanceled(true);
            return;
        }
        if (!de.equals("minecraft") && !de.equals("neoforge") && !de.equals(com.starkinhon.battlegroundsmod.BattlegroundsMod.MODID)) {
            corta(event.getGuiGraphics());
        }
    }

    public static void depoisDaCamada(RenderGuiLayerEvent.Post event) {
        solta(event.getGuiGraphics());
    }

    public static void antesDosOutros(net.neoforged.neoforge.client.event.RenderGuiEvent.Post event) {
        corta(event.getGuiGraphics());
    }

    public static void depoisDosOutros(net.neoforged.neoforge.client.event.RenderGuiEvent.Post event) {
        solta(event.getGuiGraphics());
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        boolean toast = X1Menu.chamando() && mc.screen == null, luta = X1Client.lutando() && !(mc.screen instanceof X1Screen x && x.cobre());
        if (mc.player == null || !toast && !luta || mc.options.hideGui && !luta) {
            return;
        }
        if (arte == null) {
            arte = new X1Arte();
        }
        X1Arte a = arte;
        a.mede();
        float d = a.anda();
        a.comeca(g);
        try {
            if (luta) {
                placar(a, d, mc.options.hideGui || com.starkinhon.battlegroundsmod.client.CutsceneHud.hidden());
            }
            if (toast) {
                X1Menu.chamada(a, false);
            }
        } finally {
            a.termina(g);
        }
    }

    private static void placar(X1Arte a, float d, boolean cena) {
        int fase = X1Client.fase, round = X1Client.round;
        float t = X1Client.desde(X1Client.faseAt), t0 = fase == X1.ROUND && round == 1 ? t - ABRE : t;
        sons(a, fase, round, t0);
        boolean equipe = X1Client.tam > 1;
        for (int n = 0; n < X1Client.tam * 2; n++) {
            boolean parado = !equipe && X1Client.COMBO[1 - n] > 0 && X1Client.desde(X1Client.COMBO_AT[1 - n]) < 500;
            X1Client.FANTASMA[n] = Math.max(X1Client.VIDA[n], parado ? X1Client.FANTASMA[n] : X1Client.FANTASMA[n] + (X1Client.VIDA[n] - X1Client.FANTASMA[n]) * Math.min(1, d / 260));
            if (X1Client.VIDA[n] < ANTES[n] - .001f) {
                bateu = n == 0 ? 200 : -200;
            }
            ANTES[n] = X1Client.VIDA[n];
        }
        bateu = Math.abs(bateu) < d ? 0 : bateu - Math.signum(bateu) * d;
        // the ultimates' own scenes hide every bar; the words of the round still show
        if (!cena) {
            float e = fase == X1.ROUND && round == 1 ? sai(t0 / 420) : 1;
            if (e > 0) {
                a.p.ps.pushPose();
                a.p.ps.translate(0, a.y0, 0);
                if (equipe) {
                    X1Time.barras(a, e);
                } else {
                    for (int n = 0; n < 2; n++) {
                        lado(a, n, e);
                    }
                }
                relogio(a, e);
                a.p.ps.popPose();
            }
        }
        palavras(a, fase, round, t0);
        if (equipe) {
            X1Time.avisos(a);
        }
        if (fase == X1.CHANGE) {
            a.rasgo(Math.min(.5f, t / 520));
        } else if (fase == X1.ROUND && round > 1 && t < 260) {
            a.rasgo(.5f + t / 520);
        }
    }

    private static void lado(X1Arte a, int n, float e) {
        Ficha s = X1Arte.ficha(X1Arte.indice(X1Client.alma[n]));
        int[] r = s.r();
        int W = 236 - a.lado, l = n == 1 ? -1 : 1;
        float x0 = n == 1 ? X1Arte.GW - 52 - W - a.lado : 52 + a.lado, y = 16 + a.fora - (1 - e) * 90, hp = X1Client.VIDA[n], hx = n == 1 ? X1Arte.GW - 48 - a.lado : 8 + a.lado;
        boolean apanha = n == 0 ? bateu > 0 : bateu < 0;
        a.p.caixa(TINTA, hx - 2, y - 6, 44, 44);
        a.p.caixa(r[4], hx, y - 4, 40, 40);
        a.cabeca(s.pele(), hx + 4 + (apanha ? sen(a.t / 16) * 2 : 0), y, 32, 1);
        for (int j = 0; j < 16; j++) {
            a.p.caixa(TINTA, x0 - 3 + l * j * .4f, y + j - 1, W + 6, 1);
        }
        boolean baixo = hp < .28f;
        for (int j = 0; j < 12; j++) {
            float k = l * (j + 1) * .4f;
            int c = baixo ? sen(a.t / 70) > 0 ? VERM : 0xFF785A : j < 4 ? r[5] : j < 9 ? r[4] : r[3];
            // it empties from the outside to the middle
            for (int q = 0; q < 3; q++) {
                float v = q == 0 ? 1 : q == 1 ? X1Client.FANTASMA[n] : hp, w = W * v;
                if (v > 0) {
                    a.p.solto(q == 0 ? 0x46282C : q == 1 ? PAPEL : c, (n == 1 ? x0 : x0 + W - w) + Math.round(k), Math.round(y) + 1 + j, w, 1, 1);
                }
            }
        }
        String nm = a.p.cabeLinha(s.nome(), W - 62, 4, false);
        float w = a.p.larg(nm, 4, false);
        a.placa(n == 1 ? x0 + W - w - 14 : x0 - 2, y + 17, w + 16, 14, TINTA, 1, -.3f);
        a.esc(nm, n == 1 ? x0 + W - 6 : x0 + 4, y + 20, PAPEL, 4, -l, 1, false, -1);
        for (int j = 0; j < X1Client.meta; j++) {
            ponto(a, n == 1 ? x0 + 8 + j * 16 : x0 + W - 18 - j * 16, y + 18, X1Client.vence[n] > j);
        }
        int c = X1Client.COMBO[n];
        if (c > 1 && X1Client.fase >= X1.FIGHT) {
            String txt = tr("golpes", c);
            float q = 1 + Math.max(0, 1 - X1Client.desde(X1Client.COMBO_AT[n]) / 150) * .4f, k = Math.round(5 * q), lw = a.p.larg(txt, k, true) / 2;
            a.titulo(txt, n == 1 ? X1Arte.GW - 16 - lw : 16 + lw, 78 + a.fora, k, r[5], BRANCO, -1, 1);
        }
        a.esc("P" + (n + 1) + " " + (n == 1 && X1Client.bot ? tr("bot") : n == X1Client.eu ? tr("voce") : X1Client.nome[n]), n == 1 ? hx + 42 : hx - 2, y + 41, X1Arte.JOGL[n], 3, -l, 1,
                false, TINTA);
    }

    // One of the rounds it takes to win.
    static void ponto(X1Arte a, float x, float y, boolean on) {
        a.p.caixa(TINTA, x - 1, y, 13, 11);
        a.p.caixa(TINTA, x, y - 1, 11, 13);
        a.p.caixa(on ? OURO : 0x4A3E40, x + 1, y + 1, 9, 9);
        if (on) {
            a.p.caixa(BRANCO, x + 3, y + 2, 4, 2);
        }
    }

    private static void relogio(X1Arte a, float e) {
        float y = 8 + a.fora - (1 - e) * 80;
        int s = (X1Client.relogio + 19) / 20;
        float w = Math.max(38, a.p.larg("" + s, 6, true) + 12);
        a.placa(318 - w / 2, y, w, 34, TINTA, 1, .1f);
        boolean pouco = s < 10;
        a.titulo(s < 10 ? "0" + s : "" + s, 320.5f, y + 17, 6, pouco ? VERM : PAPEL, pouco ? 0xFF8C78 : BRANCO, -1, 1);
    }

    private static void centro(X1Arte a, String s, float k, int c, int l, float al, float y) {
        while (k > 5 && a.p.larg(s, k, true) > 600) {
            k--;
        }
        a.titulo(s, 320, y, k, c, l, PAPEL, lim(al));
    }

    private static void palavras(X1Arte a, int fase, int round, float t) {
        if (fase == X1.ROUND) {
            if (t > 250 && t < 1050) {
                centro(a, X1Client.vence[0] == X1Client.meta - 1 && X1Client.vence[1] == X1Client.meta - 1 ? tr("round_final") : tr("round", round), Math.round(mix(26, 13, sai((t - 250) / 160))), OURO, 0xFFECA0,
                        Math.min((t - 250) / 90, (1050 - t) / 100), 116);
            } else if (t > 1080) {
                centro(a, tr("lutem"), Math.round(mix(28, 16, sai((t - 1080) / 140))), VERM, 0xFF8C6E, (t - 1080) / 80, 116);
            }
        } else if (fase == X1.FIGHT && t < 320) {
            centro(a, tr("lutem"), 16, VERM, 0xFF8C6E, 1 - t / 320, 116);
        } else if (fase == X1.KO) {
            boolean tempo = X1Client.como.equals("tempo");
            if (t < 1500) {
                float al = lim(Math.min(t / 60 + .2f, (1500 - t) / 200));
                if (tempo) {
                    centro(a, tr("tempo"), 16, VERM, 0xFF966E, al, 116);
                } else {
                    float k = mix(1.9f, 1.15f, sai(t / 150));
                    char[] q = {'K', '.', 'O', '.'};
                    float[] x = {-66, -26, 12, 52};
                    for (int i = 0; i < 4; i++) {
                        a.letrao(q[i], 322 + x[i] * k, 112, k * 1.05f, VERM, 0xFF966E, PAPEL, al);
                    }
                }
            } else if (X1Client.vencedor < 0) {
                centro(a, tr("empate"), 12, PAPEL, BRANCO, (t - 1500) / 150, 116);
            } else if (X1Client.tam > 1) {
                int v = X1Client.vencedor;
                centro(a, tr("time_venceu" + v), 11, X1Arte.JOG[v], X1Arte.JOGL[v], (t - 1500) / 150, 116);
                if (X1Client.como.equals("perfeito")) {
                    centro(a, tr("ninguem_caiu"), 8, OURO, 0xFFF0AA, (t - 1750) / 150, 152);
                }
            } else {
                Ficha s = X1Arte.ficha(X1Arte.indice(X1Client.alma[X1Client.vencedor]));
                centro(a, tr("venceu", s.curto()), 12, s.r()[4], s.r()[5], (t - 1500) / 150, 116);
                if (X1Client.como.equals("perfeito")) {
                    centro(a, tr("perfeito"), 9, OURO, 0xFFF0AA, (t - 1750) / 150, 152);
                }
            }
        }
    }

    private static void sons(X1Arte a, int fase, int round, float t) {
        if (fase != somFase || round != somRound) {
            somFase = fase;
            somRound = round;
            som = 0;
        }
        if (fase == X1.ROUND && som == 0 && t > 250) {
            som = 1;
            a.toca("liga", -7);
        } else if (fase == X1.ROUND && som == 1 && t > 1080) {
            som = 2;
            a.toca("forcadv", -8, 1.1f);
        } else if (fase == X1.KO && som == 0) {
            som = 1;
            a.toca("grave", -3);
            a.toca("forcadv", -4);
        } else if (fase == X1.CHANGE && som == 0) {
            som = 1;
            a.toca("leque", -7, .95f);
        }
    }

    public static void clear() {
        somFase = 0;
    }
}
