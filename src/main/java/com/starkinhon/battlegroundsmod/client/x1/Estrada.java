// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.Diario.tr;
import static com.starkinhon.battlegroundsmod.client.x1.Folha.APAG;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.VERM;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.vai;

import java.util.List;

import com.starkinhon.battlegroundsmod.client.PathClient;
import com.starkinhon.battlegroundsmod.client.QuestHud;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.client.livro.Tela;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

// The Caminho (preview caminho.js, approved by Stark 2026-12-31): each path is a road to its boss. Every step is a stop with
// whoever waits for the player there; the boss is a shadow on the horizon that grows with each step done, and shows itself
// near the end. Os mais fortes: the three last ones, chained until each path is finished.
final class Estrada {
    private static final String[] SIGLA = {"db", "nr", "jj"}, CHEFE = {"freeza", "madara", "sukuna"}, MESTRE = {"npc_mestre_kame", "npc_kakashi", "npc_yaga"};
    // the place of each step
    private static final String[][] FUNDO = {{"mar", "mar", "terras", "terras2", "deserto", "terras", "namek"}, {"floresta2", "floresta2", "terras", "myoboku", "floresta", "myoboku2", "madara"},
            {"kyoto2", "kyoto2", "terras", "floresta", "kyoto2", "kyoto", "madara"}};
    // who waits at a step when it is not who the corner of the screen shows
    private static final java.util.Map<String, String> QUEM = java.util.Map.of("db2", "kuririn", "db5", "goku", "nr5", "naruto");
    private static final String[] FORTES = {"freeza_total", "hashirama", "toji"};
    private static final float[][] PAR = {{44, 274, 9.2f}, {124, 256, 8.4f}, {200, 262, 7.8f}, {270, 238, 7}, {332, 242, 6.4f}, {388, 218, 5.8f}, {438, 214, 5.4f}};
    private static final int N = PathClient.STEPS;
    // how far each path was when it was last seen here: a step done since then is celebrated
    private static final int[] VISTO = {-1, -1, -1};

    private final Diario d;
    private final X1Arte a;
    private final Pincel p;
    private final Cena c;
    // the path on the screen (3 = the last ones) and the stop picked on it
    private int u, sel;
    private String fundo = "mar", antes;
    private float troca, anda, cresce, festa = -1;
    private int parte;
    private Tela chao;
    private String chaoK = "";

    Estrada(Diario d) {
        this.d = d;
        a = d.a;
        p = d.p;
        c = d.c;
    }

    void abre() {
        antes = null;
        int at = PathClient.UNIS.indexOf(PathClient.active);
        muda(at < 0 ? PathClient.last() > 0 ? 3 : 0 : at);
    }

    void fecha() {
        if (chao != null) {
            chao.fecha();
            chao = null;
            chaoK = "";
        }
    }

    private void muda(int n) {
        u = n;
        antes = d.tab > 0 ? fundo : null;
        troca = 0;
        festa = -1;
        if (n == 3) {
            fundo = "madara";
            return;
        }
        int q = PathClient.step(n);
        sel = Math.min(N - 1, q);
        parte = Math.max(0, q - 1);
        anda = 0;
        cresce = Math.max(0, q - 1.5f);
        fundo = FUNDO[n][sel];
        if (VISTO[n] >= 0 && VISTO[n] < q) {
            festa = 0;
            anda = -250;
            cresce = VISTO[n];
            a.toca(q >= N ? "forcadv" : "forca", -6);
            d.treme = q >= N ? 14 : 7;
            d.avisa(tr(q >= N ? "caminho.fechou" : "caminho.cumprido"));
        }
        VISTO[n] = q;
    }

    private void escolhe(int i) {
        if (i == sel) {
            return;
        }
        sel = i;
        String b = FUNDO[u][i];
        if (!b.equals(fundo)) {
            antes = fundo;
            fundo = b;
            troca = 0;
        }
        a.toca("passa", -9);
    }

    void passo(float dt) {
        troca += dt;
        anda += dt;
        if (festa >= 0) {
            festa += dt;
        }
        cresce += ((u == 3 ? 0 : PathClient.step(u)) - cresce) * Math.min(1, dt * .0022f);
    }

    // The step's own name in the game's texts; the step the player is on can be at its second half ("cam_db4b").
    private String passoId(int i) {
        String k = "cam_" + SIGLA[u] + (i + 1), q = QuestHud.caminho();
        return i == PathClient.step(u) && q.startsWith(k) ? q : k;
    }

    private static String texto(String k) {
        return I18n.get("quest.soulsbattlegrounds." + k);
    }

    private Dono quem(int i) {
        String q = QUEM.get(SIGLA[u] + (i + 1)), k = "quest.soulsbattlegrounds.cam_" + SIGLA[u] + (i + 1) + ".rosto";
        return Elenco.de(q != null ? q : I18n.get(k));
    }

    private static boolean foraDaTela() {
        return PathClient.hidden || FxConfig.questHudHidden();
    }

    private static float[] curva(float[] a, float[] b, float q) {
        return new float[] {mix(a[0], b[0], q), mix(a[1], b[1], vai(q)), mix(a[2], b[2], q)};
    }

    // ---------------------------------------------------------------- the ground

    private int cx, cy, cw, ch;

    private void pinta(Tela t, int rgb, float x, float y, float w, float h) {
        int X = Math.round(x) - cx, Y = Math.round(y) - cy, W = Math.round(w), H = Math.round(h);
        for (int j = Math.max(0, Y); j < Math.min(ch, Y + H); j++) {
            for (int i = Math.max(0, X); i < Math.min(cw, X + W); i++) {
                t.p(i, j, rgb, 255);
            }
        }
    }

    // The hills and the road on them, one picture for each step of each path: light ground up to where the player got, broken
    // ink from there on.
    private void chao(int q, int[] r) {
        String k = u + "|" + q + "|" + a.x0 + "|" + a.y0 + "|" + a.x1;
        if (!k.equals(chaoK)) {
            fecha();
            chaoK = k;
            cx = a.x0;
            cy = a.y0;
            cw = a.x1 - a.x0;
            ch = a.y1 - a.y0;
            p.solta();
            Tela t = new Tela("estrada", cw, ch);
            float[][] P = new float[N + 4][];
            P[0] = new float[] {Math.min(-60, a.x0 - 30), 294, 10.4f};
            P[1] = new float[] {-40, 290, 10};
            System.arraycopy(PAR, 0, P, 2, N);
            P[N + 2] = new float[] {700, 206, 4.4f};
            P[N + 3] = new float[] {Math.max(720, a.x1 + 30), 204, 4.3f};
            int ux = -9999;
            for (int s = 0; s < P.length - 1; s++) {
                for (float f = 0; f <= 1; f += .004f) {
                    float[] v = curva(P[s], P[s + 1], f);
                    int x = Mth.floor(v[0]) & ~1;
                    if (x == ux) {
                        continue;
                    }
                    ux = x;
                    for (float y = v[1]; y < a.y1; y += 2) {
                        float w = lim((y - v[1]) / 70), h = Palco.hash(x >> 1, (int) y >> 1, 5);
                        pinta(t, h > .86f - w * .2f ? mist(r[2], r[1], w) : mist(r[1], r[0], lim(w + h * .3f)), x, y, 2, 2);
                    }
                    if (Palco.hash(x, 3) > .6f) {
                        pinta(t, r[2], x, v[1] - 7 - Palco.hash(x, 4) * 5, 2, 9);
                    }
                }
            }
            for (int fase = 0; fase < 2; fase++) {
                for (int s = 0; s < P.length - 1; s++) {
                    boolean feito = s - 1 <= q;
                    for (float f = 0; f <= 1; f += .012f) {
                        float[] v = curva(P[s], P[s + 1], f);
                        float w = v[2] * 1.9f + dente(Mth.floor(v[0]), 3) * .5f, h = v[2] * .62f;
                        if (fase == 0) {
                            pinta(t, TINTA, v[0] - w - 2, v[1] - h - 1, w * 2 + 4, h * 2 + 4);
                        } else {
                            pinta(t, feito ? mist(r[4], PAPEL, .25f) : r[1], v[0] - w, v[1] - h, w * 2, h * 2);
                        }
                    }
                }
            }
            for (int s = 0; s < P.length - 1; s++) {
                for (float f = 0; f <= 1; f += .004f) {
                    float[] v = curva(P[s], P[s + 1], f);
                    int x = Mth.floor(v[0]);
                    if (s - 1 <= q) {
                        if (Palco.hash(x, s, 4) > .72f) {
                            pinta(t, r[5], v[0] + (Palco.hash(x, 1) - .5f) * v[2] * 3, v[1] + (Palco.hash(x, 2) - .5f) * v[2], 2, 1);
                        }
                    } else if ((int) (f * 14) % 2 == 1) {
                        pinta(t, r[3], v[0], v[1] - .5f, 1, 1);
                    }
                }
            }
            t.sobe();
            chao = t;
        }
        p.imagem(chao.id, a.x0, a.y0, cw, ch, 1);
    }

    // ---------------------------------------------------------------- the screen

    void pagina() {
        float q = d.te, e = sai(d.tempo(0, 380)), bt = lim(troca / 420);
        int[] r = Cena.rampa(u == 3 ? "fim" : PathClient.UNIS.get(u));
        if (antes != null && bt < 1) {
            c.fundo(antes, 1, 0, 1);
            c.cortina(fundo, bt);
        } else {
            c.fundo(fundo, 1, 0, 1);
        }
        c.grad(a.y0, 120, r[0], .86f, .1f);
        c.grad(120, 300, r[0], .12f, .62f);
        if (u == 3) {
            fim(r, e, q);
        } else {
            caminho(r, e, q);
        }
        universos();
        d.aviso(r[5]);
    }

    private void caminho(int[] r, float e, float q) {
        boolean liga = PathClient.on();
        String uni = PathClient.UNIS.get(u);
        int n = Math.min(N, PathClient.step(u));
        boolean at = uni.equals(PathClient.active), fe = n >= N;
        float cr = lim(cresce / N);
        // the boss: a shadow on the horizon with its eyes lit; near the end it shows itself
        Dono b = Elenco.de(CHEFE[u]);
        float esc = 14 + cr * 10, bx = 556 - cr * 8 + (1 - e) * 200, by = 304 + cr * 18, vis = fe ? 1 : lim((cr - .8f) / .2f);
        d.luz(bx, by - esc * 7, 90 + cr * 90, b.r()[4], .3f + cr * .4f);
        var kj = Traco.kanji(p, b, b.r()[4]);
        if (kj != null) {
            p.imagem(kj, bx - 105, 150 - cr * 40, 210, 210, .32f + cr * .4f);
        }
        Poses.P K = Poses.tem(b.id()) ? Poses.poseDe(b.id(), a.t, 900, 0) : Cena.calmo(new float[] {-4, -10, 0}, new float[] {-6, 8, 0});
        X1Arte.Modo m = Cena.modo(1, mist(b.r()[3], b.r()[5], cr)).tinta((1 - vis) * .97f);
        m.cor = 0x08050A;
        m.coisa = m.rosto = 1;
        c.gente(b, bx, by, esc / 3, -14, K, m);
        if (vis < 1) {
            float hx = bx - esc * .35f, hy = by - esc * 8.95f, z = Math.max(1, esc * .2f), br = (.7f + .3f * sen(q / 500)) * (1 - vis) * e;
            for (int l = -1; l < 2; l += 2) {
                p.caixa(b.r()[6], hx + l * esc * .62f - z, hy, z * 2, z, br);
                p.caixa(BRANCO, hx + l * esc * .62f - z / 2, hy, z, Math.max(1, z * .6f), br);
            }
        }
        chao(n, r);
        for (int i = N - 1; i >= 0; i--) {
            parada(i, n, liga, fe, r, q);
        }
        Dono eu = Dono.eu();
        // the player, walking from the last stop to this one
        if (festa >= 0 && festa < 700) {
            float[] v = PAR[Math.max(0, n - 1)];
            Traco.estalo(p, v[0], v[1] - 30, festa / 700, r, 1.6f);
        }
        if (!fe) {
            float an = lim(anda / 1500);
            float[] v = curva(PAR[parte], PAR[Math.min(N - 1, n)], vai(an));
            boolean para = an >= 1;
            float x = v[0] - 15 * vai(an), y = v[1], z = v[2];
            Traco.fogo(p::caixa, x, y, z * 1.7f, z * 9, eu.r(), a.t, .55f);
            c.gente(eu, x, y + 4, z * 1.04f / 3, para ? 38 : 62, para ? Cena.calmo(new float[] {2, -8, 0}, new float[] {-2 + sen(q / 900) * 2, -4, 0}) : Cena.andando(a.t), Cena.modo(1, PAPEL));
            String l = tr("voce");
            float w = p.larg(l) + 10, yy = y - z * 11 - 12;
            p.caixa(PAPEL, x - w / 2, yy, w, 11);
            for (int k = 0; k < 4; k++) {
                p.caixa(PAPEL, x - 3 + k, yy + 11 + k, 7 - k * 2, 1);
            }
            a.esc(l, x, yy + 2.4f, TINTA, 3, 0, 1, false, -1);
        }
        baixo(uni, n, liga, at, fe, r, e, q);
    }

    // One stop and who waits at it.
    private void parada(int i, int n, boolean liga, boolean fe, int[] r, float q) {
        float x = PAR[i][0], y = PAR[i][1], z = PAR[i][2], v = d.on("p_" + i), k = passa(d.tempo(120 + i * 60, 340), 1.3f), t = lim(k);
        boolean ok = i < n, ag = liga && i == n && !fe, sl = i == sel;
        float raio = z * 2.5f + (sl ? 2 : 0), h = raio * .42f;
        for (int j = -Mth.ceil(h); j <= h; j++) {
            float f = j / (h + .5f), l = Mth.sqrt(Math.max(0, 1 - f * f)) * raio;
            p.caixa(TINTA, x - l - 2, y + j + 2, l * 2 + 4, 2);
            p.caixa(sl ? PAPEL : ok || ag ? r[5] : r[2], x - l, y + j, l * 2, 1);
        }
        if (ag) {
            float w = q / 1100 % 1;
            for (int g = 0; g < 40; g++) {
                float an = g / 40f * Mth.TWO_PI;
                p.caixa(r[6], x + Mth.cos(an) * raio * (1 + w * .9f), y + sen(an) * h * (1 + w * .9f), 2, 1, 1 - w);
            }
        }
        if (i < N - 1 || ok || fe) {
            Dono g = quem(i);
            float yy = y + 2 + (1 - k) * 30;
            if (!ag && v < .02f) {
                X1Arte.Modo m = Cena.modo(1, sl ? PAPEL : TINTA);
                if (!ok) {
                    m.tinta(1).cor = r[1];
                }
                c.foto((sl ? "s" : "n") + (ok ? "o" : "f") + r[1], g, x, yy, z / 3, -12 + i * 2, () -> Poses.CALMO, m, t, 1);
            } else {
                X1Arte.Modo m = Cena.modo(1, sl || v > .5f ? PAPEL : TINTA).a(t);
                if (!ok && !ag) {
                    m.tinta(1).cor = r[1];
                }
                c.gente(g, x + (ag ? 15 : 0), yy - v * 3, z * (1 + v * .07f) / 3, ag ? -34 : -12 + i * 2, ag ? Cena.falando(a.t, .7f) : Poses.CALMO, m);
            }
        } else {
            // the last stop: a mark on the road, not who it is
            float yy = y - 34 + sen(q / 420) * 2;
            for (int g = -9; g <= 9; g++) {
                p.caixa(TINTA, x + g - 3, yy + g - 3, 7, 7);
                p.caixa(TINTA, x - g - 3, yy + g - 3, 7, 7);
            }
            for (int g = -9; g <= 9; g++) {
                p.caixa(VERM, x + g - 1, yy + g - 2, 4, 4);
                p.caixa(VERM, x - g - 1, yy + g - 2, 4, 4);
            }
        }
        if (ok) {
            float yy = y - z * 10.6f - 10 - v * 4;
            p.caixa(TINTA, x - 8, yy - 3, 18, 14, t);
            c.visto(x - 5, yy - 1, r[5]);
        } else if (!ag && i < N - 1) {
            a.esc("?", x, y - z * 10.6f - 13 - v * 4, PAPEL, 5, 0, t, true, -1);
        }
        d.bota("p_" + i, x - z * 4, y - z * 10.6f - 6, z * 8, z * 12 + 8, () -> escolhe(i));
    }

    // The strip at the bottom: what the picked step asks for, where it is, and the button that follows the path.
    private void baixo(String uni, int n, boolean liga, boolean at, boolean fe, int[] r, float e, float q) {
        float hy = 294 - a.fora + (1 - e) * 70;
        for (int x = a.x0 & ~1; x < a.x1; x += 2) {
            float y = hy + dente(x, 5) * 1.1f;
            p.caixa(r[5], x, y - 3, 2, 3);
            p.caixa(TINTA, x, y, 2, a.y1 - y + 70);
        }
        if (!liga) {
            a.esc(tr("caminho.vazio"), GW / 2f, hy + 26, PAPEL, 5, 0, 1, false, -1);
            return;
        }
        boolean ok = sel < n, ag = sel == n, fut = sel > n;
        String num = String.valueOf(sel + 1), t = fut ? "???" : texto(passoId(sel) + ".titulo"), passo = tr("caminho.passo", num, N);
        a.titulo(num, 30, hy + 33, 13, fut ? r[3] : r[5], fut ? r[4] : r[6], -1, 1);
        a.esc(t, 58, hy + 8, PAPEL, 6, -1, 1, true, -1);
        float lw = p.larg(t, 6, true);
        if (ok) {
            c.visto(66 + lw, hy + 10, r[5]);
            a.esc(tr("caminho.feito"), 82 + lw, hy + 12, r[5]);
        } else if (fut) {
            a.esc(passo, 68 + lw, hy + 12, APAG);
        }
        int[] rumo = ag && at ? QuestHud.rumo() : null;
        d.linhas(fut ? tr("caminho.descobre") : texto(passoId(sel)), 58, hy + 27, rumo != null ? 292 : 390, fut ? APAG : 0xE2D8DE, 4, -1, 13, 1);
        if (rumo != null) {
            c.seta(366, hy + 22, rumo[1], r[5], 1.4f);
            a.esc(rumo[0] + " m", 380, hy + 14, PAPEL, 5, -1, 1, false, -1);
            a.esc(Cena.direcao(rumo[1]), 380, hy + 28, APAG);
        }
        boolean fora = foraDaTela(), aceso = !at && !fe, vis = at && !fe && !fora;
        float x = 470, y = hy + 10, w = 150, h = 26, v = d.on("seguir");
        a.placa(x + 3, y + 3, w, h, 0);
        a.placa(x, y, w, h, aceso ? mist(r[4], r[6], v) : mist(0x34282E, PAPEL, v));
        String l = tr(fe ? "caminho.completo" : !at ? "caminho.seguir" : fora ? "caminho.mostrar_missao" : v > .5f ? "caminho.ocultar_missao" : "caminho.seguindo");
        boolean marca = vis && v <= .5f;
        if (marca) {
            c.visto(x + 26, y + 9, r[5]);
        }
        a.esc(l, x + w / 2 + 4 + (marca ? 6 : 0), y + 9, aceso || v > .5f ? TINTA : PAPEL, 4, 0, 1, false, -1);
        if (!fe) {
            d.bota("seguir", x, y, w + 8, h, () -> segue(uni, at));
        }
        a.esc(tr(fe ? "caminho.fim_pode" : !at ? "caminho.seguir_dica" : fora ? "caminho.volta_canto" : v > .5f ? "caminho.conta" : "caminho.sai_canto"), x + w / 2, y + 35, APAG, 3, 0, 1, false, -1);
    }

    private void segue(String uni, boolean at) {
        if (!at) {
            PacketDistributor.sendToServer(new ModPayloads.PathPick(uni));
            PathClient.active = uni;
            PathClient.hidden = false;
            a.toca("forca", -8);
            d.treme = 5;
            return;
        }
        if (foraDaTela()) {
            // brings the corner back whichever way it went off: this button, or holding J
            if (PathClient.hidden) {
                PacketDistributor.sendToServer(new ModPayloads.PathTrack(true));
                PathClient.hidden = false;
            }
            if (FxConfig.questHudHidden()) {
                FxConfig.set(FxConfig.QUEST_HUD_HIDDEN, false);
            }
        } else {
            PacketDistributor.sendToServer(new ModPayloads.PathTrack(false));
            PathClient.hidden = true;
        }
        a.toca("clica", -8);
    }

    // The three paths and the last one, along the top.
    private void universos() {
        float x = 196;
        int fechados = 0;
        for (int i = 0; i < 3; i++) {
            fechados += PathClient.step(i) >= N ? 1 : 0;
        }
        for (int i = 0; i < 4; i++) {
            boolean o = u == i, fi = i == 3, ab = !fi || PathClient.last() > 0;
            String uni = fi ? "fim" : PathClient.UNIS.get(i), id = "u_" + i;
            int[] r = Cena.rampa(uni);
            float v = d.on(id), w = fi ? 112 : 102, y = 7 + a.fora - (1 - sai(d.tempo(80 + i * 50, 260))) * 50 + (o ? 3 : 0);
            int feitos = fi ? fechados : PathClient.step(i), total = fi ? 3 : N;
            a.placa(x, y, w, 30, o ? r[5] : TINTA, o ? 1 : .92f, .2f);
            a.placa(x + 2, y + 2, w - 4, 26, o ? mist(r[2], r[3], .5f) : mist(TINTA, r[2], v), 1, .2f);
            if (ab) {
                a.cabeca(Elenco.de(fi ? "hashirama" : MESTRE[i]).pele(), x + 9, y + 5 - v * 2, 20, 1);
            } else {
                p.caixa(0x1E161A, x + 9, y + 5, 20, 20);
                c.cadeado(x + 19, y + 15, PAPEL);
            }
            a.esc(fi ? texto("cam_fim.titulo") : tr("caminho." + uni), x + 34, y + 6, o ? BRANCO : PAPEL);
            float bw = fi ? 20 : 8;
            for (int k = 0; k < total; k++) {
                p.caixa(TINTA, x + 33 + k * (bw + 1), y + 17, bw, 6);
                p.caixa(k < feitos ? r[5] : !fi && k == feitos && sen(k + d.te / 220) > 0 ? PAPEL : mist(TINTA, PAPEL, .22f), x + 34 + k * (bw + 1), y + 18, bw - 2, 4);
            }
            if (uni.equals(PathClient.active)) {
                p.caixa(VERM, x + w - 9, y + 3, 5, 5);
                p.caixa(BRANCO, x + w - 8, y + 4, 2, 2);
            }
            int n = i;
            d.bota(id, x, y - 4, w + 3, 36, () -> {
                if (u != n) {
                    muda(n);
                    a.toca("leque", -11);
                }
            });
            x += w + 5;
        }
    }

    // ---------------------------------------------------------------- os mais fortes

    private static final int[] ORDEM = {1, 0, 2};

    // The three last ones side by side, chained and in the dark until their path is finished.
    private void fim(int[] r, float e, float q) {
        int n = 0, last = PathClient.last();
        for (int k = 0; k < 3; k++) {
            int w = ORDEM[k];
            Dono b = Elenco.de(FORTES[w]);
            int[] t = b.r();
            boolean ok = PathClient.step(w) >= N;
            n += ok ? 1 : 0;
            float x = 116 + k * 204, v = d.on("f_" + k), y = 306 - a.fora + (1 - passa(d.tempo(120 + k * 110, 420), 1)) * 120;
            d.luz(x, 180, 150, t[4], (ok ? .6f : .42f) + v * .2f);
            if (ok) {
                Traco.fogo(p::caixa, x, 300 - a.fora, 58, 180 + v * 30, t, a.t + k * 400, .5f);
            }
            Poses.P ps = k == 0 ? Poses.GUARDA : k == 1 ? braco(new float[] {-4, 0, 0}, new float[] {-6, 0, 0}) : Cena.calmo(new float[] {6, 14, 0}, new float[] {4, -10, 0});
            X1Arte.Modo m = Cena.modo(2, ok ? PAPEL : mist(t[3], t[5], v)).tinta(ok ? 0 : .94f);
            m.cor = 0x08050A;
            m.rosto = 1;
            c.gente(b, x, y, (19 + v * .8f) / 3, 14 - k * 14, ps, m);
            if (!ok) {
                corrente(x, t[3], v);
            }
            d.bota("f_" + k, x - 90, 60, 180, 200, () -> {
                a.toca(ok ? "forca" : "tranca", -9);
                if (!ok) {
                    muda(w);
                }
            });
        }
        float hy = 276 - a.fora;
        for (int x = a.x0 & ~1; x < a.x1; x += 2) {
            float y = hy + dente(x, 5) * 1.1f + (1 - e) * 90;
            p.caixa(r[5], x, y - 3, 2, 3);
            p.caixa(TINTA, x, y, 2, a.y1 - y + 90);
        }
        for (int k = 0; k < 3; k++) {
            int w = ORDEM[k];
            Dono b = Elenco.de(FORTES[w]);
            boolean ok = PathClient.step(w) >= N;
            float x = 116 + k * 204;
            String uni = PathClient.UNIS.get(w), nm = ok ? b.nome() : "???";
            a.esc(nm, x, hy + 8, ok ? b.r()[6] : PAPEL, d.cabe(nm, 196, 5, true), 0, 1, true, -1);
            if (ok) {
                d.linhas(tr("caminho.fim_onde." + FORTES[w]), x, hy + 25, 180, 0xE2D8DE, 3, 0, 11, 1);
            } else {
                a.esc(tr("caminho.fim_falta", tr("caminho." + uni)), x, hy + 25, APAG, 3, 0, 1, false, -1);
                for (int i = 0; i < N; i++) {
                    p.caixa(i < PathClient.step(w) ? Cena.rampa(uni)[5] : 0x40343A, x - 34 + i * 10, hy + 38, 8, 4);
                }
            }
        }
        String s = last == 2 ? tr("caminho.completo") : last == 1 ? QuestHud.caminho().equals("cam_fim_tier") ? texto("cam_fim_tier") : tr("caminho.fim_todos") : tr("caminho.fim_conta", n);
        a.esc(s, GW / 2f, hy + 60, last > 0 ? r[6] : PAPEL, d.cabe(s, 600, 4, false), 0, 1, false, -1);
    }

    // The arms hanging away from the body.
    private static Poses.P braco(float[] tronco, float[] cabeca) {
        float[][] v = Cena.calmo(tronco, cabeca).v().clone();
        v[4] = new float[] {-10, 14, -1};
        v[5] = new float[] {10, 14, -1};
        return new Poses.P(v);
    }

    private void corrente(float x, int cor, float v) {
        for (int l = 1; l > -2; l -= 2) {
            for (int j = 0; j <= 20; j++) {
                float X = x - 88 * l + j * 8.8f * l, y = 250 - j * 6.2f + sen(j * .5f) * 2;
                int o = j % 2;
                p.caixa(TINTA, X - 6, y - 5 + o, 13, o == 1 ? 8 : 11);
                p.caixa(mist(0x968C94, cor, v * .5f), X - 5, y - 4 + o, 11, o == 1 ? 6 : 9);
                p.caixa(0xCDC6CC, X - 5, y - 4 + o, 11, 1);
                p.caixa(TINTA, X - 2, y - 1 + (o == 1 ? 0 : -1), 5, o == 1 ? 2 : 4);
            }
        }
        p.caixa(TINTA, x - 12, 176, 25, 25);
        p.caixa(0xA09498, x - 10, 178, 21, 21);
        p.caixa(TINTA, x - 7, 181, 15, 15);
        c.cadeado(x + .5f, 189, PAPEL);
    }

    // Where the first-time light shines, as {x, y, rx, ry}: 0 the tabs, 1 the universes, 2 the current stop, 3 the button,
    // 4 Os mais fortes.
    float[] luz(int i) {
        float t = a.fora;
        return switch (i) {
            case 0 -> new float[] {92 + a.lado, 20 + t, 100, 26};
            case 1 -> new float[] {358, 22 + t, 176, 30};
            case 2 -> {
                float[] v = PAR[Math.min(N - 1, u == 3 ? 0 : PathClient.step(u))];
                yield new float[] {v[0], v[1] - v[2] * 5, 46, v[2] * 7 + 12};
            }
            case 3 -> new float[] {550, 325 - t, 100, 34};
            default -> new float[] {576, 22 + t, 74, 30};
        };
    }
}
