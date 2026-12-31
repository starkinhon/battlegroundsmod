// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.x1.GauntletScreen.tr;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.OURO;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.VERDE;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.VERM;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.entra;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;

import com.starkinhon.battlegroundsmod.challenge.GauntletLuta;
import com.starkinhon.battlegroundsmod.challenge.X1;
import com.starkinhon.battlegroundsmod.client.x1.GauntletClient.Heroi;
import com.starkinhon.battlegroundsmod.client.x1.GauntletClient.Luta;
import com.starkinhon.battlegroundsmod.client.x1.X1Arte.Ficha;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

// What stands over the Gauntlet's fight (preview modo-gauntlet): the villain's life on the top, the clock of the story, what has
// to be done now, the team on the left, and the words. Nothing goes over the lives (Stark 2026-12-28).
final class GauntletHud {
    // the band that tells what the fight is about, in ms (GauntletLuta.BAND)
    private static final float FAIXA = 3900;
    private static GauntletArte arte;
    private static X1Arte de;
    private static int somFase, som, somDito;

    private GauntletHud() {
    }

    static void clear() {
        somFase = somDito = 0;
    }

    private static Ficha alma(int k) {
        return X1Arte.ficha(X1Arte.indice(X1Client.alma[k]));
    }

    private static String quem(int k) {
        return k == X1Client.eu ? X1Arte.tr("voce") : X1Client.robo[k] ? alma(k).curto() : X1Client.nome[k];
    }

    // The color of a spot: the same one that player had on the wheel.
    private static int cor(int k) {
        for (int i = 0; i < GauntletClient.gente.size(); i++) {
            if (GauntletClient.gente.get(i).vaga() == k && !GauntletClient.gente.get(i).bot()) {
                return GauntletArte.cor(false, i);
            }
        }
        return X1Client.robo[k] ? 0xBEB0A6 : 0x4096FF;
    }

    static void pinta(X1Arte a, float d, boolean cena) {
        if (de != a) {
            de = a;
            arte = new GauntletArte(a);
        }
        int fase = X1Client.fase, V = X1Client.tam;
        float t = X1Client.desde(X1Client.faseAt);
        String vilao = X1Client.alma[V];
        GauntletLuta.Ev ev = GauntletLuta.EV.get(vilao);
        if (ev == null) {
            return;
        }
        Luta l = GauntletClient.luta();
        sons(a, fase, t, l);
        for (int n = 0; n <= V; n++) {
            X1Client.FANTASMA[n] = Math.max(X1Client.VIDA[n], X1Client.FANTASMA[n] + (X1Client.VIDA[n] - X1Client.FANTASMA[n]) * Math.min(1, d / 260));
        }
        if (fase == X1.SCENE) {
            return;
        }
        boolean souV = X1Client.eu == V;
        if (!cena) {
            float e = fase == X1.ROUND ? sai((t - 3300) / 400) : 1;
            if (e > 0) {
                vilao(a, ev, V, e);
                if (l != null) {
                    relogio(a, ev, l, e);
                    objetivo(a, ev, l, souV, fase == X1.FIGHT ? sai(t / 260) : 0);
                }
            }
            time(a, l, V, e);
        }
        if (fase == X1.ROUND) {
            faixa(a, ev, alma(V).r(), souV, t);
        } else if (fase == X1.FIGHT && t < 1100) {
            titulo(a, tr(vilao + ".grito"), 176, t, 1100, OURO, 0xFFF0AA, 10);
        } else if (fase == X1.FIGHT && l != null && l.ditoN() > 0) {
            dito(a, l);
        } else if (fase == X1.KO) {
            fim(a, vilao, t);
        }
        if (fase == X1.FIGHT) {
            assiste(a);
        }
    }

    private static void titulo(X1Arte a, String s, float y, float t, float dura, int c, int luz, float k) {
        float al = lim(Math.min(t / 70, (dura - t) / 200));
        if (al > 0) {
            k = a.cabe(s, 600, k, 5);
            a.titulo(s, 320, y + a.fora, Math.round(mix(k * 1.9f, k, sai(t / 170))), c, luz, PAPEL, al);
        }
    }

    // ---- the villain and the clock

    private static void vilao(X1Arte a, GauntletLuta.Ev ev, int V, float e) {
        Ficha s = alma(V);
        int[] r = s.r();
        float W = 300, x = 178, y = 16 + a.fora - (1 - e) * 90, hp = X1Client.VIDA[V], fan = X1Client.FANTASMA[V], sac = fan > hp + .004f ? sen(a.t / 16) * 1.5f : 0;
        a.p.caixa(TINTA, x - 42, y - 8, 38, 38);
        a.p.caixa(r[4], x - 40, y - 6, 34, 34);
        a.cabeca(s.pele(), x - 37 + sac, y - 3, 28, 1);
        for (int j = -2; j < 14; j++) {
            a.p.caixa(TINTA, x - 4 + (12 - j) * .4f, y + j, W + 6, 1);
        }
        for (int j = 0; j < 12; j++) {
            float k = Math.round((12 - j) * .4f), p = j / 12f;
            a.p.caixa(0x46282C, x + k, y + j, W - 1, 1);
            a.p.solto(PAPEL, x + k, Math.round(y) + j, (W - 1) * fan, 1, 1);
            a.p.solto(hp < .25f ? sen(a.t / 70) > 0 ? VERM : 0xFF785A : p < .3f ? r[5] : p < .75f ? r[4] : r[3], x + k, Math.round(y) + j, (W - 1) * hp, 1, 1);
        }
        String nm = s.nome(), h = tr(ev.vilao() + ".nome");
        a.placa(x - 6, y + 16, a.p.larg(nm, 4, false) + 18, 14, TINTA, 1, -.3f);
        a.esc(nm, x + 2, y + 18.6f, PAPEL, 4, -1, 1, false, -1);
        if (a.p.larg(nm, 4, false) + a.p.larg(h) < W - 30) {
            float X = x + W - 2, w = a.p.larg(h);
            a.placa(X - w - 16, y + 16, w + 18, 14, r[2], 1, -.3f);
            a.esc(h, X - 7, y + 19, r[5], 3, 1, 1, false, TINTA);
        }
    }

    private static void relogio(X1Arte a, GauntletLuta.Ev ev, Luta l, float e) {
        if (ev.segundos() == 0) {
            return;
        }
        String s = tr(ev.vilao() + ".relogio");
        int seg = Mth.ceil(Math.max(0, l.resta() - GauntletClient.mais()) / 20);
        float y = 50 + a.fora - (1 - e) * 90, w = a.p.larg(s) + 66, x = 320 - w / 2;
        boolean pouco = seg < 30;
        a.placa(x - 2, y, w, 18, pouco && sen(a.t / 120) > 0 ? 0x78181C : TINTA, 1, .2f);
        a.esc(s, x + 8, y + 5.5f, 0xCCBEB2);
        a.esc(GauntletScreen.relogio(seg), x + w - 8, y + 4, pouco ? 0xFF826E : PAPEL, 5, 1, 1, false, -1);
    }

    // What to do now, under the clock: how it goes, and in one line what is asked.
    private static void objetivo(X1Arte a, GauntletLuta.Ev ev, Luta l, boolean souV, float e) {
        if (e <= 0) {
            return;
        }
        String v = ev.vilao(), p = v + (souV ? ".v" : ".h"), conta, linha;
        boolean ruim = false, golpe = l.golpe() != GauntletLuta.NONE && !l.abriu();
        String parte = l.total() == 0 ? "" : Math.round((1 - (l.resta() - GauntletClient.mais()) / l.total()) * 100) + "%";
        switch (v) {
            case "sukuna" -> {
                conta = tr("perto", l.perto());
                ruim = l.perto() > 2 || golpe;
                linha = tr(golpe ? souV ? "santuario_v" : "santuario_h" : p + "2");
            }
            case "bills" -> {
                ruim = golpe;
                conta = golpe ? tr("de", Math.min(l.bateu(), l.falta()), l.falta()) : parte;
                linha = tr(golpe ? souV ? "dedo_v" : "dedo_h" : p + "1");
            }
            case "madara" -> {
                boolean cai = l.meteoro() != null && l.meteoroFim() == 0;
                ruim = cai && l.embaixo() < 2;
                conta = cai ? tr("embaixo", l.embaixo()) : parte;
                linha = tr(cai ? souV ? "meteoro_v" : "meteoro_h" : p + "1");
            }
            default -> {
                ruim = golpe;
                conta = l.fraco() > 0 ? tr("sem_poder_") : golpe ? tr("shinra_") : parte;
                linha = tr(l.fraco() > 0 ? souV ? "fraco_v" : "fraco_h" : golpe ? souV ? "shinra_v" : "shinra_h" : p + "1");
            }
        }
        float w0 = a.p.larg(conta, 4, false), w1 = a.p.larg(linha), w = w0 + w1 + 46, x = 320 - w / 2, y = (ev.segundos() == 0 ? 50 : 71) + a.fora - (1 - e) * 30;
        a.placa(x - 4, y, w, 17, TINTA, e, .3f);
        a.placa(x - 4, y, w0 + 20, 17, ruim ? VERM : OURO, e, .3f);
        a.esc(conta, x + 8, y + 4, ruim ? BRANCO : TINTA, 4, -1, e, false, -1);
        a.esc(linha, x + w0 + 28, y + 5, PAPEL, 3, -1, e, false, -1);
    }

    // ---- the team

    private static void time(X1Arte a, Luta l, int V, float e) {
        boolean antes = X1Client.fase == X1.ROUND && X1Client.desde(X1Client.faseAt) < 3700, sukuna = X1Client.alma[V].equals("sukuna");
        for (int k = 0; k < V; k++) {
            Heroi h = l != null && k < l.herois().size() ? l.herois().get(k) : null;
            if (antes && k > 0 || h != null && h.fora() && X1Client.fase == X1.FIGHT && X1Client.nome[k].isEmpty() && !X1Client.robo[k]) {
                continue;
            }
            float x = 8 + a.lado - (1 - e) * 130, y = 62 + a.fora + k * 27, X = x + 25, W = 84;
            boolean fora = X1Client.caiu[k];
            Ficha s = alma(k);
            a.p.caixa(TINTA, x - 2, y - 2, 24, 24);
            a.p.caixa(fora ? 0x463C3E : cor(k), x, y, 20, 20);
            a.cabeca(fora ? arte.cinza(s.pele()) : s.pele(), x + 2, y + 2, 16, 1);
            float hp = fora ? 0 : X1Client.VIDA[k];
            a.p.caixa(TINTA, X - 1, y + 10, W + 2, 8);
            a.p.caixa(fora ? 0x2C2426 : 0x46282C, X, y + 11, W, 6);
            if (!fora) {
                a.p.solto(PAPEL, X, Math.round(y + 11), W * X1Client.FANTASMA[k], 6, 1);
                a.p.solto(hp < .3f ? VERM : s.r()[4], X, Math.round(y + 11), W * hp, 6, 1);
                a.p.solto(hp < .3f ? 0xFF826E : s.r()[5], X, Math.round(y + 11), W * hp, 2, 1);
            }
            a.esc(a.p.cabeLinha(quem(k), h != null && h.sonho() >= 0 ? W - 48 : W - 26, 3, false), X, y, X1Client.robo[k] ? PAPEL : cor(k), 3, -1, 1, false, TINTA);
            if (h == null || X1Client.fase != X1.FIGHT) {
                continue;
            }
            if (fora) {
                xis(a, x + 10, y + 10);
                // how long until they are back, filling up
                if (h.fora()) {
                    a.esc(tr("fora"), X + W, y, PAPEL, 3, 1, 1, false, TINTA);
                } else if (h.volta() >= 0) {
                    a.p.solto(cor(k), X, Math.round(y + 11), W * h.volta(), 6, .8f);
                    a.esc(Mth.ceil((1 - h.volta()) * 15) + "", X + W, y, PAPEL, 3, 1, 1, false, TINTA);
                }
            } else if (h.sonho() >= 0) {
                a.esc(tr("sonhando"), X + W, y, 0xFF826E, 3, 1, 1, false, TINTA);
            } else if (sukuna) {
                // the way back they still have
                int c = h.volta() < -1.5f ? 0x6E5E60 : VERDE;
                a.p.caixa(TINTA, X + W + 4, y + 9, 10, 10);
                a.p.caixa(c, X + W + 8, y + 10, 2, 8);
                a.p.caixa(c, X + W + 5, y + 13, 8, 2);
            }
        }
    }

    private static void xis(X1Arte a, float x, float y) {
        for (int c = 0; c < 2; c++) {
            for (int q = -6; q <= 6; q++) {
                for (int d = -1; d <= 1; d += 2) {
                    a.p.caixa(c == 0 ? TINTA : VERM, x + q - (c == 0 ? 2 : 1), y + q * d - (c == 0 ? 1 : 0), c == 0 ? 4 : 2, c == 0 ? 3 : 1);
                }
            }
        }
    }

    // ---- words

    private static void dito(X1Arte a, Luta l) {
        String q = l.dito();
        float t = GauntletClient.ditoMs(), dura = q.equals("caiu") || q.equals("voltou") || q.equals("puxou") ? 1400 : 1900;
        if (t >= dura) {
            return;
        }
        int k = l.ditoQuem();
        boolean eu = k == X1Client.eu;
        String s = k < 0 ? tr("dito_" + q) : eu ? tr("dito_" + q + "_eu") : tr("dito_" + q, quem(k));
        boolean ruim = l.ruim() == (X1Client.eu != X1Client.tam);
        float grande = k < 0 || eu ? 9 : 7;
        titulo(a, s, 118, t, dura, ruim ? VERM : OURO, ruim ? 0xFF966E : 0xFFF0AA, grande);
    }

    private static void fim(X1Arte a, String vilao, float t) {
        boolean v = X1Client.vencedor == 1;
        int[] r = alma(X1Client.tam).r();
        if (t < 150) {
            a.cobre(BRANCO, (1 - t / 150) * .8f);
        }
        if (t > 700) {
            titulo(a, tr(v ? X1Client.como.equals("tempo") ? "tempo_acabou_" : "time_caiu_" : "vilao_caiu_"), 128, t - 700, 99999, v ? r[4] : OURO, v ? r[5] : 0xFFF0AA, 14);
        }
        if (!v && t > 1100) {
            String s = tr(vilao + ".caiu");
            float w = a.p.larg(s, 5, false) + 30, al = lim((t - 1100) / 200);
            a.placa(316 - w / 2, 168 + a.fora, w, 20, TINTA, al, .3f);
            a.esc(s, 321, 173.6f + a.fora, PAPEL, 5, 0, al, false, -1);
        }
    }

    private static void faixa(X1Arte a, GauntletLuta.Ev ev, int[] r, boolean souV, float t) {
        float q = sai(t / 300) * (1 - entra((t - FAIXA + 300) / 300)), y0 = 112;
        int H = 130;
        for (int y = 0; y < H; y++) {
            a.p.caixa(TINTA, a.x0 - 20, y0 + y, (a.x1 - a.x0 + 60) * q + (y - H / 2) * .5f + dente(y, 5) * 2, 1);
        }
        a.p.caixa(r[4], a.x0, y0 - 4, (a.x1 - a.x0) * q, 3);
        a.p.caixa(r[4], a.x0, y0 + H + 1, (a.x1 - a.x0) * q, 3);
        float al = lim((t - 260) / 160) * (1 - entra((t - FAIXA + 300) / 160));
        if (q < .7f || al <= 0) {
            return;
        }
        String s = tr(ev.vilao() + ".nome"), p = ev.vilao() + (souV ? ".v" : ".h");
        a.titulo(s, 320, y0 + 36, a.cabe(s, 590, 11, 5), OURO, 0xFFF0AA, -1, al);
        String l1 = tr(p + "1"), l2 = tr(p + "2");
        a.esc(l1, 320, y0 + 74, PAPEL, menor(a, l1, 5), 0, al * lim((t - 520) / 200), false, -1);
        a.esc(l2, 320, y0 + 97, 0xCCBEB2, menor(a, l2, 4), 0, al * lim((t - 820) / 200), false, -1);
    }

    private static float menor(X1Arte a, String s, float k) {
        while (k > 3 && a.p.larg(s, k, false) > 610) {
            k--;
        }
        return k;
    }

    // Whoever is down watches a friend.
    private static void assiste(X1Arte a) {
        var cam = Minecraft.getInstance().getCameraEntity();
        if (!X1Client.assistindo() || cam == null) {
            return;
        }
        for (int k = 0; k <= X1Client.tam; k++) {
            if (!X1Client.caiu[k] && cam.getId() == X1Client.id[k]) {
                String t = X1Arte.tr("assistindo", quem(k));
                float w = a.p.larg(t, 4, false) + 44, y = 326 - a.fora;
                a.placa(318 - w / 2, y, w, 20, TINTA);
                a.cabeca(alma(k).pele(), 328 - w / 2, y + 3, 14, 1);
                a.esc(t, 350 - w / 2, y + 6, PAPEL, 4, -1, 1, false, -1);
                a.esc(X1Arte.tr("clique_troca"), 320, y + 23, PAPEL, 3, 0, 1, false, TINTA);
                return;
            }
        }
    }

    private static void sons(X1Arte a, int fase, float t, Luta l) {
        if (fase != somFase) {
            somFase = fase;
            som = 0;
        }
        if (fase == X1.ROUND && som == 0) {
            som = 1;
            somDito = 0;
            a.toca("grave", -4);
        } else if (fase == X1.FIGHT && som == 0) {
            som = 1;
            a.toca("forcadv", -8, 1.1f);
        } else if (fase == X1.KO && som == 0) {
            som = 1;
            a.toca("grave", -3);
            a.toca("forcadv", -4);
        }
        if (l != null && fase == X1.FIGHT && l.ditoN() != somDito) {
            somDito = l.ditoN();
            switch (l.dito()) {
                case "voltou", "acordou" -> a.toca("liga", -9);
                case "encolheu", "meteoro_parado", "sem_poder" -> a.toca("aco", -6);
                case "caiu" -> a.toca("grave", -8);
                case "puxou" -> a.toca("passa", -8, .6f);
                default -> a.toca("skill", -6, .7f);
            }
        }
    }
}
