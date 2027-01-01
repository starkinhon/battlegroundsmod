// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.entra;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.vai;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Poses;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

// What comes over the game while it is played (previews rastreio.js, despertar.js and intro.js, approved by Stark 2026-12-31):
// the torn strips of the missions in the corner, a place reached, a mission done, a soul's new level, a new soul, a skill
// just awake, and the introduction's own. Only paints: QuestHud, DespertarHud, IntroHud and FirstTips say what and when.
public final class Beira {
    private static final int FALTA = 0x3E343A;
    // the corner follows the size the player picked for the interface; the big moments fill the window as the menus do
    private static Cena canto, meio;

    private Beira() {
    }

    public static int[] rampa(String uni) {
        return Cena.rampa(uni);
    }

    public static int[] rampaDe(String id) {
        return Elenco.de(id).r();
    }

    private static void com(GuiGraphics g, boolean borda, Consumer<Cena> faz) {
        Cena c = borda ? canto : meio;
        if (c == null) {
            c = new Cena(new X1Arte());
            if (borda) {
                canto = c;
            } else {
                meio = c;
            }
        }
        X1Arte a = c.a;
        if (borda) {
            a.medeCanto();
        } else {
            a.mede();
        }
        a.anda();
        a.t %= 3_600_000;
        g.flush();
        if (a.fotos.size() > 12) {
            a.largaFotos();
        }
        a.comeca(g);
        try {
            faz.accept(c);
        } finally {
            a.termina(g);
        }
    }

    // ---------------------------------------------------------------- the strips in the corner

    // pele = whose face, t1 = where or who, t2 = what to do, m > 1 = a count of n in m, dir = {meters, eighth of a turn},
    // x = where it starts (0 = in place), pronto = the check of a goal reached (0..1), nota = words where the arrow would be.
    public record Tira(String pele, String t1, String t2, int[] r, int n, int m, int[] dir, String nota, float x, float w, float pronto) {
    }

    // Answers where the last one ends, in the corner's own units.
    // The list of the souls behind the faces here, read now and not in the middle of a fight's first frame.
    public static void prepara() {
        X1Arte.fichas();
    }

    // Where the widest of the missions in the corner ends, in the screen's own units.
    public static float direita(List<Tira> l) {
        float w = 0;
        for (Tira q : l) {
            w = Math.max(w, q.x + q.w + 20);
        }
        return canto == null ? 0 : w * canto.a.k();
    }

    public static float tiras(GuiGraphics g, List<Tira> l, float y0, String dica, float alfa) {
        float[] fim = {y0};
        com(g, true, c -> {
            float y = y0;
            for (Tira q : l) {
                y += tira(c, q, y) + 7;
            }
            if (!dica.isEmpty()) {
                c.a.esc(dica, 12, y + 1, PAPEL, 3, -1, alfa, false, TINTA);
                y += 12;
            }
            fim[0] = y;
        });
        return fim[0];
    }

    private static void papel(Pincel p, int[] r, float x, float y, float w, int h) {
        for (int j = 0; j < h; j++) {
            float f = (h - j) * .22f + dente(j + 40, 3) * .9f;
            p.caixa(r[5], x - 12, y + j, w + 14 + f, 1);
            p.caixa(TINTA, x - 12, y + j, w + 10 + f, 1);
        }
        for (int j = 0; j < h; j++) {
            p.caixa(mist(r[4], r[2], j / (float) h), x - 12, y + j, 46 + (h - j) * .22f + dente(j + 11, 6) * .6f, 1);
        }
        for (int j = 3; j < h; j += 4) {
            for (int k = 0; k < 34; k += 4) {
                double d = Math.hypot(k - 17, j - h / 2f);
                if (d > 15) {
                    int z = d > 22 ? 2 : 1;
                    p.caixa(r[5], x + k + (j % 8 > 3 ? 2 : 0), y + j, z, z);
                }
            }
        }
    }

    private static float tira(Cena c, Tira q, float y) {
        X1Arte a = c.a;
        Pincel p = c.p;
        List<String> l = p.quebra(q.t2, q.w - 58, 3, false);
        l = l.subList(0, Math.min(2, l.size()));
        boolean conta = q.m > 1, rumo = q.dir != null || !q.nota.isEmpty();
        int h = Math.round(22 + l.size() * 10.5f + (conta || rumo ? 11 : 3) + (conta && rumo ? 10 : 0));
        List<String> linhas = l;
        String chave = "tira" + q.pele + q.t1 + "|" + q.t2 + q.w + q.r[4] + h;
        int tw = Math.round(q.w + 44), th = h + 10;
        Pincel.Alvo o = a.fotos.get(chave);
        if (o == null) {
            // still while nothing changes: painted once
            Pincel.Alvo n = p.novo(tw, th);
            p.pinta(n, () -> {
                papel(p, q.r, 14, 8, q.w, h);
                p.corta(0, 0, 14 + 46, 8 + h);
                X1Arte.Modo m = Cena.modo(.67f, PAPEL);
                c.gente(Elenco.de(q.pele), 14 + 18, 8 + 82, 2.6f, 14, Poses.CALMO, m);
                p.livre();
                a.esc(p.cabeLinha(q.t1, q.w - 56, 3, true), 14 + 49, 8 + 6, q.r[6], 3, -1, 1, true, -1);
                for (int k = 0; k < linhas.size(); k++) {
                    a.esc(linhas.get(k), 14 + 49, 8 + 18 + k * 10.5f, PAPEL);
                }
            });
            a.fotos.put(chave, n);
            o = n;
        }
        float x = Math.round((4 + q.x) * p.S) / (float) p.S, yy = y + 19 + l.size() * 10.5f;
        p.alvo(o, 0, 0, tw, th, x - 14, y - 8, tw, th, BRANCO, 1);
        if (conta) {
            String s = q.n + "/" + q.m;
            float w = q.w - 58 - p.larg(s), f = lim(q.n / (float) q.m);
            p.caixa(FALTA, x + 49, yy + 1, w, 5);
            p.caixa(q.r[5], x + 49, yy + 1, w * f, 5);
            for (int k = 1; k < q.m && q.m <= 10; k++) {
                p.caixa(TINTA, x + 49 + w * k / q.m, yy + 1, 1, 5);
            }
            a.esc(s, x + 49 + w + 6, yy, PAPEL);
            yy += 10;
        }
        if (q.dir != null) {
            c.seta(x + 54, yy + 3, q.dir[1], q.r[5], .8f);
            String s = q.dir[0] + " m";
            a.esc(s, x + 64, yy - .4f, BRANCO, 3, -1, 1, true, -1);
            a.esc(p.cabeLinha(Cena.direcao(q.dir[1]), q.w - 72 - p.larg(s, 3, true), 3, false), x + 70 + p.larg(s, 3, true), yy - .4f, Folha.APAG);
        } else if (!q.nota.isEmpty()) {
            a.esc(q.nota, x + 49, yy - .4f, Folha.APAG);
        }
        if (q.pronto > 0) {
            float z = 1 - q.pronto;
            Traco.estalo(p, x + q.w - 6, y + 14, q.pronto * .99f, q.r, 1);
            c.visto(x + q.w - 12 - z * 6, y + 8 - z * 6, BRANCO);
        }
        return h;
    }

    // A tip of the first time (client/FirstTips), under the missions: the same strip with a star, the keys on their plates and
    // the time it still has.
    public static void dica(GuiGraphics g, float matiz, String titulo, String texto, List<String> teclas, float y, float vida, float dura, float sai) {
        com(g, true, c -> {
            X1Arte a = c.a;
            Pincel p = c.p;
            int[] r = Alma.rampa(matiz, .7f);
            float w = 206, x = 4 + sai - (1 - sai(lim(vida / 350)) + entra(lim((vida - dura) / 400))) * 250;
            List<String> l = p.quebra(texto, w - 60, 3, false);
            float kw = 0;
            for (String t : teclas) {
                kw += Math.max(11, p.larg(t) + 7) + 5;
            }
            boolean baixo = !teclas.isEmpty() && p.larg(l.get(l.size() - 1)) + kw > w - 62;
            int h = Math.round(24 + l.size() * 10.5f + (baixo ? 13 : 0) + 4);
            papel(p, r, x, y, w, h);
            float cx = x + 17, cy = y + h / 2f, z = 13 + sen(a.t / 260) * 1.2f;
            for (int d = 0; d < 2; d++) {
                for (int k = (int) -z; k <= z; k++) {
                    float f = Math.max(1, (z - Math.abs(k)) * (z - Math.abs(k)) / z * .55f) - d * 2;
                    if (f > 0) {
                        int cor = d == 0 ? r[6] : BRANCO;
                        p.caixa(cor, cx - f, cy + k, f * 2 + 1, 1);
                        p.caixa(cor, cx + k, cy - f, 1, f * 2 + 1);
                    }
                }
            }
            Traco.estalo(p, cx, cy, vida / 700, r, .8f);
            a.esc(titulo, x + 49, y + 6, r[6], 3, -1, 1, true, -1);
            for (int k = 0; k < l.size(); k++) {
                a.esc(l.get(k), x + 49, y + 18 + k * 10.5f, PAPEL);
            }
            float kx = baixo ? x + 50 : x + 54 + p.larg(l.get(l.size() - 1)), ky = y + 16 + (l.size() - 1) * 10.5f + (baixo ? 13 : 0);
            for (String t : teclas) {
                float k = Math.max(11, p.larg(t) + 7);
                p.caixa(r[6], kx, ky, k, 11);
                a.esc(t, kx + k / 2 + .2f, ky + 2, TINTA, 3, 0, 1, false, -1);
                kx += k + 5;
            }
            p.caixa(r[5], x + 49, y + h - 4, (w - 64) * lim(1 - vida / dura), 2);
        });
    }

    // ---------------------------------------------------------------- a place reached, a mission done

    private static float cabe(Pincel p, String s, float w, float k) {
        while (k > 3 && p.larg(s, k, true) > w) {
            k--;
        }
        return k;
    }

    // topo = small words over the name ("" = none); t = ms since it began, dura = how long it stays.
    public static void chegada(GuiGraphics g, String pele, String topo, String nome, String l1, String l2, int[] r, float t, float dura) {
        com(g, false, c -> {
            X1Arte a = c.a;
            Pincel p = c.p;
            float ab = passa(t / 420, .9f) * (1 - entra((t - dura + 350) / 350)), y0 = 66, w = (a.x1 - a.x0 + 60) * lim(ab * 1.02f), x0 = GW / 2f - w / 2;
            int h = l2.isEmpty() ? 70 : 76;
            if (w < 4) {
                return;
            }
            for (int j = 0; j < h; j++) {
                float f = dente(j + 9, 5) * 1.6f, k = (h / 2f - j) * .5f;
                p.caixa(r[5], x0 - 6 + f + k, y0 + j, w + 12, 1);
                if (j > 1 && j < h - 2) {
                    p.caixa(TINTA, x0 + f + k, y0 + j, w, 1);
                }
            }
            float b = lim((t - 160) / 260) * lim((dura - t - 200) / 200);
            if (b <= 0) {
                return;
            }
            p.corta(a.x0, a.y0, GW / 2f, y0 + h - 2);
            c.gente(Elenco.de(pele), 112 - (1 - sai((t - 120) / 400)) * 80, y0 + h + 27, 13 / 3f, 20, Poses.GUARDA, Cena.modo(1.34f, PAPEL).a(b));
            p.livre();
            float x = 350 + (1 - sai((t - 100) / 420)) * 60, y = topo.isEmpty() ? y0 + 26 : y0 + 30;
            if (!topo.isEmpty()) {
                a.esc(topo, x, y0 + 8, r[6], 3, 0, b, true, -1);
            }
            a.titulo(nome, x, y, cabe(p, nome, 370, 8), PAPEL, BRANCO, -1, b);
            float k = p.larg(l1, 4, false) > 380 ? 3 : 4;
            a.esc(p.cabeLinha(l1, 390, k, false), 350, y0 + (l2.isEmpty() ? 47 : 45) + (topo.isEmpty() ? 0 : 2), r[6], k, 0, b, false, -1);
            if (!l2.isEmpty()) {
                a.esc(p.cabeLinha(l2, 390, 3, false), 350, y0 + 60, PAPEL, 3, 0, b, false, -1);
            }
        });
    }

    public record Premio(String id, ItemStack item, int n, String nome) {
    }

    // The prizes show under the band and fall into the hotbar, one after the other.
    public static void feito(GuiGraphics g, String titulo, String nome, List<Premio> l, float t, float dura) {
        com(g, false, c -> {
            X1Arte a = c.a;
            Pincel p = c.p;
            int[] r = Folha.DOURADO;
            float o = 1 - entra((t - dura + 300) / 300), ab = passa(t / 300, 1.4f), y = 92;
            for (int j = 0; j < 50; j++) {
                float w = (230 + dente(j, 3) * 3 + (25 - Math.abs(j - 25)) * 1.6f) * Math.min(1.05f, ab) * o;
                p.caixa(j < 2 || j > 47 ? r[5] : TINTA, GW / 2f - w, y + j, w * 2, 1, .97f);
            }
            if (o <= 0) {
                return;
            }
            float z = 1 + Math.max(0, 1 - t / 240) * .9f;
            a.titulo(titulo, GW / 2f, y + 20, Math.round(cabe(p, titulo, 420, 9) * z), r[5], r[6], -1, o);
            a.esc(p.cabeLinha(nome, 430, 4, false), GW / 2f, y + 35, PAPEL, 4, 0, o, false, -1);
            Traco.estalo(p, GW / 2f, y + 20, t / 600, r, 4);
            float gk = 1 / a.k(), cada = Math.min(76, 420f / Math.max(1, l.size()));
            for (int k = 0; k < l.size(); k++) {
                Premio q = l.get(k);
                float d = t - 700 - k * 220, u = lim((d - 1100) / 620);
                if (d < 0 || u >= 1) {
                    continue;
                }
                float s = passa(d / 260, 2), x = mix(GW / 2f + (k - (l.size() - 1) / 2f) * cada, GW / 2f + (-80 + 20 * (k % 9)) * gk, vai(u)),
                        yy = mix(164, a.y1 - a.fora - 12 * gk, entra(u)) - sen(u * Math.PI) * 36, tm = mix(26, 16, u) * s;
                p.caixa(TINTA, x - tm / 2 - 3, yy - tm / 2 - 3, tm + 6, tm + 6, 1 - u);
                c.premio(q.id, q.item, q.n, x - tm / 2, yy - tm / 2, tm, r);
                if (u <= 0) {
                    List<String> nl = p.quebra(q.nome, cada - 6, 3, false);
                    for (int i = 0; i < Math.min(2, nl.size()); i++) {
                        a.esc(nl.get(i), x, yy + 18 + i * 10, PAPEL, 3, 0, 1, false, TINTA);
                    }
                }
            }
        });
    }

    // ---------------------------------------------------------------- the soul grows (DespertarHud)

    // A level of the Sincronia (max of them fill the row, then it starts again), its points, and the key of the book.
    public static void nivel(GuiGraphics g, String id, String linha, int n, int max, String pontos, String tecla, float t) {
        com(g, false, c -> {
            X1Arte a = c.a;
            Pincel p = c.p;
            Dono d = Elenco.de(id);
            int[] r = d.r();
            int h = 44;
            float o = 1 - entra((t - 3000) / 300), ab = passa(t / 260, 1.6f), w = Math.max(210, p.larg(linha, 4, false) + 122), y = a.fora + 10 - (1 - ab) * 50 - (1 - o) * 60, x = GW / 2f - w / 2;
            if (o <= 0) {
                return;
            }
            for (int j = 0; j < h; j++) {
                float f = (h / 2f - j) * .3f + dente(j, 4) * .8f;
                p.caixa(r[5], x - 4 + f, y + j, w + 8, 1);
                p.caixa(TINTA, x + f, y + j, w, 1);
                p.caixa(mist(r[4], r[2], j / (float) h), x + f, y + j, 46, 1);
            }
            p.corta(x - 10, y - 10, x + 52, y + h);
            c.gente(d, x + 23, y + 101, 3.2f, 16, Poses.CALMO, Cena.modo(1.34f, PAPEL));
            p.livre();
            a.esc(linha, x + 54, y + 7, PAPEL, 4, -1, 1, false, -1);
            float cada = (w - 122) / max;
            int cheias = (n - 1) % max;
            for (int k = 0; k < max; k++) {
                float f = k < cheias ? 1 : k == cheias ? lim((t - 500) / 400) : 0;
                p.caixa(FALTA, x + 53 + k * cada, y + 24, cada - 2, 9);
                p.caixa(k == cheias ? mist(r[6], BRANCO, Math.max(0, 1 - Math.max(0, t - 900) / 500)) : r[5], x + 53 + k * cada, y + 24, (cada - 2) * f, 9);
            }
            float z = 1 + Math.max(0, 1 - Math.abs(t - 900) / 160) * .5f;
            a.titulo(String.valueOf(t < 900 ? n - 1 : n), x + w - 34, y + 23, Math.round(11 * z), r[5], r[6], -1, 1);
            Traco.estalo(p, x + w - 34, y + 23, (t - 900) / 500, r, 1.4f);
            float b = lim((t - 1200) / 240) * o;
            if (b > 0 && !pontos.isEmpty()) {
                float tk = Math.max(11, p.larg(tecla) + 6), k = p.larg(pontos, 4, false) + 39 + tk, X = GW / 2f - k / 2, Y = y + h + 3 - (1 - b) * 8;
                a.placa(X, Y, k, 17, TINTA, b, .3f);
                p.caixa(sen(a.t / 160) > 0 ? r[6] : PAPEL, X + 13, Y + 3, tk, 11, b);
                a.esc(tecla, X + 13 + tk / 2 + .2f, Y + 5, TINTA, 3, 0, b, false, -1);
                a.esc(pontos, X + 20 + tk, Y + 4.4f, r[6], 4, -1, b, false, -1);
            }
        });
    }

    // A skill just awake: its name comes out of its own place in the column (LutaArte.lugar).
    public static void tecnica(GuiGraphics g, String id, int slot, String linha, float t) {
        LutaArte.Lugar q = LutaArte.lugar(slot);
        float ab = passa((t - 700) / 320, 1.2f), o = 1 - entra((t - 2700) / 300);
        if (q == null || t < 700 || o <= 0) {
            return;
        }
        com(g, true, c -> {
            X1Arte a = c.a;
            Pincel p = c.p;
            int[] r = Elenco.de(id).r();
            float gk = 1 / a.k(), fim = q.x() * gk - 22, w = Math.max(p.larg(q.nome(), 6, true), p.larg(linha)) + 86, k = 6;
            if (w > fim - 20) {
                k = 4;
                w = Math.max(p.larg(q.nome(), 4, true), p.larg(linha)) + 86;
            }
            float x = fim + 10 - w * Math.min(1.04f, ab) * o, y = (q.y() + q.t() / 2) * gk - 18;
            p.corta(0, 0, fim, a.y1);
            for (int j = 0; j < 36; j++) {
                float f = j * .3f + dente(j, 3) * .8f;
                p.caixa(r[5], x - 4 + f, y + j, w, 1);
                p.caixa(TINTA, x + f, y + j, w, 1);
            }
            if (q.icone() != null) {
                p.imagem(q.icone(), x + 18, y + 4, 28, 28, 1);
            }
            a.esc(linha, x + 54, y + 6, r[6]);
            a.esc(q.nome(), x + 54, y + 18, BRANCO, k, -1, 1, true, -1);
            p.livre();
            Traco.estalo(p, (q.x() + q.t() / 2) * gk, y + 18, (t - 950) / 500, r, 1.2f);
        });
    }

    // Where the band of a new soul begins and ends over x (0..1 of the window).
    private static float[] rasgo(float u, int x) {
        float h = 92 * (.62f + .38f * sen(u * Math.PI)) + dente(x, 5) * 1.8f, k = (u - .5f) * -26;
        return new float[] {112 - h + k, 112 + h * .86f + k};
    }

    // A new soul: the world is torn from side to side and it runs in and stops in its own pose.
    public static void almaNova(GuiGraphics g, String id, String linha, String dica, float t) {
        float dura = 4300;
        com(g, false, c -> {
            X1Arte a = c.a;
            Pincel p = c.p;
            Dono d = Elenco.de(id);
            int[] r = d.r();
            float ab = passa((t - 120) / 360, .8f) * (1 - entra((t - dura + 320) / 320)), cy = 150;
            int L = a.x1 - a.x0, n = (L + 1) / 2;
            if (t < 240) {
                p.caixa(BRANCO, a.x0, cy - 1, L * lim(t / 120), 2 + t / 60);
            }
            if (t < 120 || ab <= 0 || t > dura) {
                return;
            }
            String chave = "rasgo" + id + L;
            Pincel.Alvo o = a.fotos.get(chave);
            if (o == null) {
                Pincel.Alvo q = p.novo(L, 224);
                p.pinta(q, () -> {
                    for (int i = 0; i < n; i++) {
                        float u = i / (float) n, m = sen(u * Math.PI);
                        float[] b = rasgo(u, i * 2);
                        p.caixa(PAPEL, i * 2, b[0] - 4, 2, b[1] - b[0] + 8);
                        p.caixa(TINTA, i * 2, b[0] - 1, 2, b[1] - b[0] + 2);
                        p.caixa(mist(r[3], r[4], m), i * 2, b[0] + 1, 2, b[1] - b[0] - 2);
                    }
                    for (int y = 12; y < 212; y += 6) {
                        for (int x = 0; x < L; x += 6) {
                            float[] b = rasgo((x >> 1) / (float) n, x & ~1);
                            double s = Math.hypot((x + a.x0 - 250) * .7, y - 112);
                            if (y > b[0] + 3 && y < b[1] - 5 && s > 60) {
                                int z = s > 150 ? 4 : s > 100 ? 3 : 2;
                                p.caixa(r[5], x + (y % 12 != 0 ? 3 : 0), y, z, z, .55f);
                            }
                        }
                    }
                });
                a.fotos.put(chave, q);
                o = q;
            }
            float h = Math.min(1.05f, ab);
            p.alvo(o, 0, 0, L, 224, a.x0, cy - 112 * h, L, 224 * h, BRANCO, 1);
            float al = lim((t - 300) / 200) * lim((dura - t - 200) / 160);
            if (h > .5f) {
                for (int k = 0; k < 26; k++) {
                    float v = .6f + Palco.hash(k, 1) * 1.2f, x = Mth.positiveModulo(Palco.hash(k, 2) * L - t * v * .9f, L + 80) - 60, y = 42 + Palco.hash(k, 3) * 140;
                    float[] b = rasgo(lim(x / L), (int) Math.max(0, x) & ~1);
                    if (y > b[0] + 6 && y < b[1] - 6) {
                        p.caixa(r[6], a.x0 + x, cy + (y - 112) * h, 18 + Palco.hash(k, 4) * 40, 1, .8f);
                    }
                }
            }
            ResourceLocation kj = Traco.kanji(p, d, r[2]);
            if (kj != null) {
                p.imagem(kj, 30, cy - 88, 170, 170, .75f * al);
            }
            // it is cut by the lower edge of the band and comes a little out of the upper one
            if (al > 0) {
                Pincel.Alvo f = a.fotos.get("alma");
                if (f == null) {
                    f = p.novo(340, 300);
                    a.fotos.put("alma", f);
                }
                float en = passa((t - 260) / 420, 1.1f), bx = 170 - (1 - en) * 260, esc = (23 + (t > 600 ? Math.max(0, 1 - (t - 600) / 200) * 2 : 0)) / 3;
                Poses.P q = Poses.tem(d.id()) ? Poses.poseDe(d.id(), a.t, t - 520, 0) : t > 520 ? Poses.GUARDA : Poses.CALMO;
                X1Arte.Modo m = Cena.modo(2, t < 700 ? BRANCO : TINTA).tinta(lim(1 - (t - 480) / 260) * .9f);
                m.cor = BRANCO;
                m.coisa = t > 520 ? 1 : 0;
                m.rosto = 1;
                m.bt = t - 520;
                p.pinta(f, () -> c.gente(d, bx + 10, cy + 118 + 20, esc, -18, q, m));
                List<Pincel.Ponta> l = new ArrayList<>();
                int cor = Pincel.clara(BRANCO, al);
                for (int x = 0; x < 340; x += 4) {
                    int X = x - 10 - a.x0;
                    float fim = Math.min(300, cy + (rasgo(lim(X / (float) L), Math.max(0, X) & ~1)[1] - 112) * h + 19), u0 = x / 340f, u1 = (x + 4) / 340f;
                    l.add(new Pincel.Ponta(x - 10, -20, u0, 0, cor));
                    l.add(new Pincel.Ponta(x - 10, fim - 20, u0, fim / 300, cor));
                    l.add(new Pincel.Ponta(x - 6, fim - 20, u1, fim / 300, cor));
                    l.add(new Pincel.Ponta(x - 6, -20, u1, 0, cor));
                }
                p.pedacos(f, l);
            }
            if (t > 640 && al > 0) {
                String nm = d.nome();
                a.titulo(nm, 430, cy - 4, Math.round(cabe(p, nm, 350, 14) * (1 + Math.max(0, 1 - (t - 640) / 180) * .7f)), PAPEL, BRANCO, -1, al);
                a.esc(linha.toUpperCase(Locale.ROOT), 430, cy - 38, r[6], 6, 0, lim((t - 820) / 200) * al, true, -1);
                float b = lim((t - 1100) / 200) * al, w = p.larg(dica, 4, false) + 26;
                if (b > 0) {
                    a.placa(430 - w / 2, cy + 24, w, 17, TINTA, b, .3f);
                    a.esc(dica, 432, cy + 28.6f, PAPEL, 4, 0, b, false, -1);
                }
            }
        });
    }

    // ---------------------------------------------------------------- the introduction (IntroHud)

    // The place of an act: who you are there, on a band from side to side; sobra = ms until it is over.
    public static void lugar(GuiGraphics g, String id, String nome, String sub, float t, float sobra) {
        com(g, false, c -> {
            X1Arte a = c.a;
            Pincel p = c.p;
            Dono d = Elenco.de(id);
            int[] r = d.r();
            float o = lim(sobra / 300), fb = lim(t / 500) * o, L = a.x1 - a.x0 + 80, w = L * lim(passa((t - 200) / 420, .8f) * o * 1.04f);
            p.caixa(0, a.x0, a.y0 + a.fora - 34 * (1 - fb), a.x1 - a.x0, 34);
            p.caixa(0, a.x0, a.y1 - a.fora - 34 * fb, a.x1 - a.x0, 34 + a.fora);
            if (t < 200 || w < 3) {
                return;
            }
            for (int j = 0; j < 96; j++) {
                float f = (48 - j) * .5f + dente(j, 5) * 2;
                p.caixa(r[5], a.x0 - 34 + f, 128 + j, w, 1);
                p.caixa(TINTA, a.x0 - 40 + f, 128 + j, w, 1);
            }
            float b = lim((t - 420) / 220) * o;
            if (b <= 0) {
                return;
            }
            p.corta(a.x0, a.y0, a.x1, 223);
            X1Arte.Modo m = Cena.modo(1.34f, PAPEL).a(b);
            m.rosto = 1;
            c.gente(d, 118 - (1 - sai((t - 380) / 360)) * 120, 272, 22 / 3f, 18, Poses.tem(id) ? Poses.poseDe(id, a.t, t - 500, 0) : Poses.GUARDA, m);
            p.livre();
            a.titulo(nome, 400, 168, Math.round(cabe(p, nome, 380, 13) * (1 + Math.max(0, 1 - (t - 420) / 200) * .6f)), PAPEL, BRANCO, -1, b);
            a.esc(sub, 400, 192, r[6], p.larg(sub, 5, false) > 390 ? 4 : 5, 0, b, false, -1);
        });
    }

    // Somebody of the act speaks, over the hotbar; teto = the top of what is already down there, in the game's own grid.
    public static void fala(GuiGraphics g, String id, String quem, String s, float t, float sobra, float teto) {
        com(g, false, c -> {
            X1Arte a = c.a;
            Pincel p = c.p;
            Dono d = Elenco.de(id);
            int[] r = d.r();
            float e = sai(t / 260) * lim(sobra / 300);
            if (e < .02f) {
                return;
            }
            List<String> l = p.quebra(s, 330, 5, false);
            float w = p.larg(quem, 4, true);
            for (String q : l) {
                w = Math.max(w, p.larg(q, 5, false));
            }
            w += 102;
            int h = Math.max(43, 26 + l.size() * 17), n = Math.round(t / 26);
            float gk = 1 / a.k(), x = GW / 2f - w / 2, y = Math.min(250 - h / 2f, teto * gk - a.OY - h - 8) + (1 - e) * 30;
            for (int j = 0; j < h; j++) {
                float f = (h / 2f - j) * .26f + dente(j, 6) * .9f;
                p.caixa(r[5], x - 4 + f, y + j, w + 8, 1, e);
                p.caixa(TINTA, x + f, y + j, w, 1, e);
            }
            p.corta(a.x0, a.y0, a.x1, y + h);
            X1Arte.Modo m = Cena.modo(1.34f, PAPEL).a(e);
            m.rosto = 1;
            c.gente(d, x + 32, y + h + 38, 11.6f / 3, 16, Cena.falando(a.t, n < s.length() ? 1.4f : .4f), m);
            p.livre();
            a.esc(quem, x + 82, y + 6, r[6], 4, -1, e, true, -1);
            for (int k = 0; k < l.size(); k++) {
                String q = l.get(k);
                a.esc(q.substring(0, Mth.clamp(n, 0, q.length())), x + 82, y + 20 + k * 17, PAPEL, 5, -1, e, false, -1);
                n -= q.length() + 1;
            }
        });
    }
}
