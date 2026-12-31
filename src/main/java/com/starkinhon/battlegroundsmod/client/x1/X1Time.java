// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.JOG;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.JOGL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.OURO;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.VERDE;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.VERM;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.corte;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.entra;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.tr;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

import com.starkinhon.battlegroundsmod.challenge.X1;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.x1.X1Arte.Ficha;
import com.starkinhon.battlegroundsmod.client.x1.X1Arte.Modo;
import com.starkinhon.battlegroundsmod.client.x1.X1Screen.Tela;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import org.lwjgl.glfw.GLFW;

// The 2v2 and the 3v3 of the Modo X1 (preview modo-equipes, Stark 2026-12-29): the choice of the mode, the picking of the two
// teams, the big arenas, the VS, the result and the bars of the fight. It lives inside X1Screen, which keeps the clock, the ink
// and the mouse. The server (challenge/X1) holds the teams from the first screen on; what is touched here shows at once.
final class X1Time {
    static final float ESPERA = 2650, VSF = 3500;
    private static final int ALE = X1Screen.ALE, ALTO = -10;

    private final X1Screen x;
    private X1Arte a;

    X1Time(X1Screen x) {
        this.x = x;
    }

    // ---------------------------------------------------------------- who is who

    static int tam() {
        return X1Client.tam;
    }

    static int lado(int k) {
        return k / X1Client.tam;
    }

    private static int vagas() {
        return X1Client.gauntlet ? X1Client.gente : X1Client.tam * 2;
    }

    private static boolean dono() {
        return X1Client.eu == 0;
    }

    private static boolean chamou(int k) {
        return X1Client.robo[k] && !X1Client.chamado[k].isEmpty();
    }

    // Whether this player picks for that spot: their own and, for whoever started it, the bots'.
    private static boolean minha(int k) {
        return k == X1Client.eu || dono() && X1Client.robo[k] && !chamou(k);
    }

    private static Ficha f(int i) {
        return X1Arte.ficha(i);
    }

    private static Ficha alma(int k) {
        return f(X1Arte.indice(X1Client.alma[k]));
    }

    private static String quem(int k) {
        return k == X1Client.eu ? tr("voce") : X1Client.robo[k] ? tr("bot") : X1Client.nome[k];
    }

    // A bot goes by the name of its soul.
    private static String nome(int k) {
        return X1Client.robo[k] && k != X1Client.eu ? alma(k).curto() : quem(k);
    }

    private static int[] time(int n) {
        return IntStream.range(n * tam(), (n + 1) * tam()).toArray();
    }

    // The same with this player first: the big bar of their side is their own.
    private static int[] fila(int n) {
        int[] t = time(n);
        for (int j = 1; j < t.length; j++) {
            if (t[j] == X1Client.eu) {
                for (int q = j; q > 0; q--) {
                    t[q] = t[q - 1];
                }
                t[0] = X1Client.eu;
            }
        }
        return t;
    }

    // ---------------------------------------------------------------- the state of the picking

    private int foco, divs;
    private float vt = 9999;
    // per spot: the soul shown, the one leaving and for how long, when this player last picked it, and where the figure is
    private final int[] sel = new int[X1Client.VAGAS], de = new int[X1Client.VAGAS];
    private final float[] deT = new float[X1Client.VAGAS];
    private final long[] mexi = new long[X1Client.VAGAS];
    private final float[][] em = new float[X1Client.VAGAS][];
    private final boolean[] ok = new boolean[X1Client.VAGAS];
    // the soul behind each team's field, and the one leaving it
    private final int[] fundo = {0, 0}, fundoDe = {-1, -1};
    private final float[] fundoT = new float[2];
    // the spot whose friend is being chosen
    private int lista = -1;
    private float prontos = -1;
    private int arena;
    // the roulette: through which ones, where it stops, for which spot (-1 = the arena)
    private List<Integer> rol;
    private int rolFim, rolK, rolEm = -2;
    private float rolT;
    // the bots drawn one after the other
    private final List<Integer> sorteio = new ArrayList<>();
    private float sorteioT;
    private boolean bateu, sagrou;

    private record Casa(int i, float x, float y, float w, int r) {
    }

    private final List<Casa> grade = new ArrayList<>();
    private static final List<String> ORDEM = List.of("pain", "gilgamesh", "barbanegra", "jinwoo", "gojo", "sukuna", "madara", "kokushibo", "bills", "shigaraki", "saitama", "joy_boy",
            "vegeta", "piccolo", "freeza", "aizen");

    private boolean rolando() {
        return rol != null;
    }

    private boolean todos() {
        for (int k = 0; k < vagas(); k++) {
            if (!ok[k]) {
                return false;
            }
        }
        return true;
    }

    private void toca(String s, float db) {
        a.toca(s, db);
    }

    private void toca(String s, float db, float tom) {
        a.toca(s, db, tom);
    }

    private void olha() {
        int n = lado(foco);
        if (fundo[n] != sel[foco]) {
            fundoDe[n] = fundo[n];
            fundoT[n] = 0;
            fundo[n] = sel[foco];
        }
    }

    private void foca(int k) {
        if (rolando() || k == foco) {
            return;
        }
        foco = k;
        vt = 0;
        olha();
    }

    // On to the next one this player has to pick.
    private void proximo() {
        for (int j = 1; j <= vagas(); j++) {
            int k = (foco + j) % vagas();
            if (!ok[k] && minha(k)) {
                foca(k);
                return;
            }
        }
    }

    private void escolheu(int k, int i) {
        if (sel[k] == i) {
            return;
        }
        de[k] = sel[k];
        deT[k] = 0;
        sel[k] = i;
        toca(f(i).divina() ? "forca" : "clica", f(i).divina() ? -13 : -8);
        if (k == foco) {
            olha();
        }
    }

    private void pega(int k, int i) {
        escolheu(k, i);
        ok[k] = false;
        mexi[k] = Util.getMillis();
        X1Client.manda(X1.PICK, f(i).id(), "" + k, "");
    }

    private void confirma() {
        if (rolando() || x.rasgando() || !minha(foco) || ok[foco]) {
            return;
        }
        ok[foco] = true;
        mexi[foco] = Util.getMillis();
        toca("aco", -10);
        X1Client.manda(X1.CONFIRM, f(sel[foco]).id(), "" + foco, "");
        proximo();
    }

    private void clicaAlma(int i) {
        if (rolando() || !minha(foco) || !sorteio.isEmpty()) {
            return;
        }
        if (i == ALE) {
            List<Integer> l = new ArrayList<>();
            for (int k = x.deQuem(); k < x.deQuem() + x.quantos(); k++) {
                l.add(k);
            }
            int fim;
            do {
                fim = l.get(ThreadLocalRandom.current().nextInt(l.size()));
            } while (fim == sel[foco]);
            roleta(l, fim, foco);
            return;
        }
        pega(foco, i);
    }

    private void roleta(List<Integer> l, int fim, int k) {
        rol = l;
        rolFim = fim;
        rolK = k;
        rolT = 0;
        rolEm = -2;
    }

    private void sorteiaBots() {
        for (int k = 0; k < vagas(); k++) {
            if (!ok[k] && k != X1Client.eu && minha(k)) {
                sorteio.add(k);
            }
        }
        sorteioT = 90;
    }

    private void sorteiaUm() {
        int k = sorteio.removeFirst();
        if (!minha(k) || ok[k]) {
            return;
        }
        Set<Integer> usadas = new java.util.HashSet<>();
        for (int o = 0; o < vagas(); o++) {
            if (o != k && ok[o]) {
                usadas.add(sel[o]);
            }
        }
        List<Integer> l = IntStream.range(x.deQuem(), x.deQuem() + x.quantos()).filter(i -> !usadas.contains(i)).boxed().toList();
        int i = l.get(ThreadLocalRandom.current().nextInt(l.size()));
        escolheu(k, i);
        ok[k] = true;
        mexi[k] = Util.getMillis();
        toca("aco", -14, 1.1f);
        X1Client.manda(X1.CONFIRM, f(i).id(), "" + k, "");
        if (sorteio.isEmpty()) {
            proximo();
        }
    }

    // ---------------------------------------------------------------- what the server says

    void sync(int antes, X1Arte arte) {
        a = arte;
        monta();
        int fase = X1Client.fase;
        boolean nova = x.tela != Tela.TIMES && x.tela != Tela.ARENA_T && antes < X1.SOULS;
        long agora = Util.getMillis();
        for (int k = 0; k < vagas(); k++) {
            int i = X1Arte.indice(X1Client.alma[k]);
            // what was just touched here is ahead of the server
            boolean adiante = !nova && fase == X1.SOULS && minha(k) && agora - mexi[k] < 1200;
            if (nova || x.tela != Tela.TIMES) {
                sel[k] = i;
                de[k] = -1;
            } else if (!adiante) {
                escolheu(k, i);
            }
            if (!adiante) {
                if (!nova && X1Client.ok[k] && !ok[k] && x.tela == Tela.TIMES) {
                    toca("aco", -12);
                }
                ok[k] = X1Client.ok[k];
            }
        }
        if (lista >= 0 && (!X1Client.robo[lista] || chamou(lista))) {
            lista = -1;
        }
        if (nova) {
            Arrays.fill(em, null);
            Arrays.fill(mexi, 0);
            sorteio.clear();
            rol = null;
        }
        switch (fase) {
            case X1.SOULS -> {
                prontos = -1;
                if (x.tela != Tela.TIMES && x.alvoDoRasgo() != Tela.TIMES) {
                    x.troca(Tela.TIMES, () -> {
                        foco = X1Client.eu;
                        vt = 0;
                        lista = -1;
                        fundo[0] = sel[lado(foco) == 0 ? foco : 0];
                        fundo[1] = sel[lado(foco) == 1 ? foco : tam()];
                        fundoDe[0] = fundoDe[1] = -1;
                    });
                }
            }
            case X1.ARENA -> {
                sorteio.clear();
                Arrays.fill(ok, true);
                if (x.tela == Tela.TIMES && antes == X1.SOULS) {
                    prontos = 0;
                } else if (x.tela != Tela.ARENA_T && prontos < 0 && x.alvoDoRasgo() != Tela.ARENA_T) {
                    arena = X1Arte.indice(X1Client.arena);
                    x.troca(Tela.ARENA_T, null);
                } else if (!dono()) {
                    arena = X1Arte.indice(X1Client.arena);
                }
                if (prontos >= 0) {
                    arena = X1Arte.indice(X1Client.arena);
                }
            }
            case X1.LOAD -> {
                if (antes == X1.LOAD && (x.tela == Tela.VS_T || rolando() || x.rasgando())) {
                    return;
                }
                int i = X1Arte.indice(X1Client.arena);
                if (X1Client.sorteio && x.tela == Tela.ARENA_T && !x.rasgando()) {
                    roleta(grade.stream().map(Casa::i).filter(q -> q != ALE).toList(), i, -1);
                } else {
                    arena = i;
                    if (x.tela != Tela.VS_T && x.alvoDoRasgo() != Tela.VS_T) {
                        vaiVs();
                    }
                }
            }
            case X1.CHANGE -> {
                if (x.tela == Tela.FIM_T) {
                    vaiVs();
                }
            }
            case X1.END -> {
                if (x.tela != Tela.FIM_T && x.alvoDoRasgo() != Tela.FIM_T) {
                    if (antes != X1.END) {
                        x.troca(Tela.FIM_T, () -> sagrou = false);
                    } else if (x.tela == Tela.JOGO) {
                        x.tela = Tela.FIM_T;
                        x.te = 9000;
                    }
                }
            }
            case X1.LEAVING -> {
                if (X1Client.emprestado) {
                    x.segura();
                }
            }
            default -> {
                if (x.tela != Tela.VS_T && !x.rasgando()) {
                    x.troca(Tela.JOGO, null);
                }
            }
        }
    }

    private void vaiVs() {
        x.troca(Tela.VS_T, () -> bateu = false);
    }

    // The big arenas in three rows, the random one in the middle.
    private void monta() {
        divs = (int) X1Arte.fichas().stream().filter(Ficha::divina).count();
        if (!grade.isEmpty()) {
            return;
        }
        List<String> l = new ArrayList<>(X1.arenas(2));
        l.sort(Comparator.comparingInt(s -> ORDEM.contains(s) ? ORDEM.indexOf(s) : 99));
        List<Integer> q = new ArrayList<>(l.stream().map(X1Arte::indice).toList());
        q.add(q.size() / 2, ALE);
        int ponta = q.size() / 3, k = 0;
        for (int r = 0; r < 3; r++) {
            int n = r == 1 ? q.size() - ponta * 2 : ponta;
            float w = Math.min(r == 1 ? 44 : 52, 308f / Math.max(1, n)), X = (r == 1 ? 474 : 476) - n * w / 2;
            for (int j = 0; j < n; j++) {
                grade.add(new Casa(q.get(k++), X + j * w, 66 + r * 62, w, r));
            }
        }
    }

    // ---------------------------------------------------------------- clock

    void anda(float d, X1Arte arte) {
        a = arte;
        vt += d;
        for (int k = 0; k < X1Client.VAGAS; k++) {
            if (de[k] >= 0 && (deT[k] += d) > 430) {
                de[k] = -1;
            }
        }
        for (int n = 0; n < 2; n++) {
            if (fundoDe[n] >= 0 && (fundoT[n] += d) > 430) {
                fundoDe[n] = -1;
            }
        }
        if (!sorteio.isEmpty() && (sorteioT += d) > 90) {
            sorteioT = 0;
            sorteiaUm();
        }
        if (prontos >= 0 && (prontos += d) > 650) {
            prontos = -1;
            if (X1Client.fase == X1.ARENA && x.tela == Tela.TIMES) {
                x.troca(Tela.ARENA_T, null);
            }
        }
        if (rolando()) {
            rolT += d;
            int n = rol.size(), v = (int) (sai(rolT / 1500) * n * (n < 20 ? 3 : 2) + .001f), agora = rol.get(Math.floorMod(rol.indexOf(rolFim) - n + v, n));
            if (rolT >= 1500) {
                agora = rolFim;
            }
            if (agora != rolEm) {
                rolEm = agora;
                toca("passa", -16, 1 + lim(rolT / 1500) * .3f);
            }
            if (rolT > 1750) {
                rol = null;
                if (rolK < 0) {
                    arena = rolFim;
                    vaiVs();
                } else {
                    pega(rolK, rolFim);
                }
            }
        }
        if (x.tela == Tela.VS_T) {
            boolean solto = X1Client.fase >= X1.ROUND && X1Client.fase <= X1.KO;
            if (x.te > ESPERA && !solto) {
                x.te = ESPERA;
            }
            if (x.te > 760 && !bateu) {
                bateu = true;
                toca("forcadv", -4);
                toca("aco", -8, .9f);
            }
        }
        if (x.tela == Tela.FIM_T && !sagrou) {
            sagrou = true;
            toca("sagrado", -6);
        }
    }

    private float tempo(float de, float dura) {
        return (x.te - de) / dura;
    }

    void pinta(X1Arte arte) {
        a = arte;
        switch (x.tela) {
            case MODOS -> modos();
            case TIMES -> times();
            case ARENA_T -> arenas();
            case VS_T -> vs();
            case FIM_T -> fim();
            default -> {
            }
        }
    }

    // ---------------------------------------------------------------- the choice of the mode

    private record Fatia(String id, String letras, String alma, String[] gente) {
    }

    // The tournament comes in here once it exists: who opens it.
    static Runnable torneio;
    static Runnable gauntlet;
    private final float[] larguras = {1, 1, 1, 1, 1};

    private static List<Fatia> fatias() {
        List<Fatia> l = new ArrayList<>(List.of(new Fatia("m1", "1V1", "saitama", new String[] {"saitama"}), new Fatia("m2", "2V2", "gojo", new String[] {"gojo", "itadori"}),
                new Fatia("m3", "3V3", "sukuna", new String[] {"sukuna", "bills", "pain"})));
        if (torneio != null) {
            l.add(new Fatia("m4", "", "gilgamesh", new String[] {"gilgamesh"}));
        }
        if (gauntlet != null) {
            l.add(new Fatia("m5", "", "madara", new String[] {"madara", "naruto", "goku", "itadori", "sasuke", "vegeta"}));
        }
        return l;
    }

    // Slanted slices; the one under the mouse opens.
    private void modos() {
        List<Fatia> l = fatias();
        int m = l.size();
        boolean alguma = false;
        for (Fatia q : l) {
            alguma |= x.hv(q.id);
        }
        float tot = 0, ac = 0, u;
        for (int j = 0; j < m; j++) {
            larguras[j] += ((j == 0 || j == m - 1 ? m > 4 ? 1.5f : 1.3f : 1) + (x.hv(l.get(j).id) ? .45f : 0) - larguras[j]) * .16f;
            tot += larguras[j];
        }
        u = (GW + 86) / tot;
        float[] X = new float[m + 1];
        for (int j = 0; j < m; j++) {
            X[j + 1] = ac += larguras[j] * u;
        }
        a.cobre(TINTA, 1);
        for (int j = 0; j < m; j++) {
            Fatia q = l.get(j);
            float e = sai(tempo(60 + j * 70, 380)), dy = (1 - e) * (j % 2 == 1 ? -GH : GH);
            if (e <= 0) {
                continue;
            }
            int J = j, i = X1Arte.indice(q.alma);
            boolean hv = x.hv(q.id);
            int[] r = f(i).r();
            java.util.function.IntToDoubleFunction b0 = y -> J == 0 ? a.x0 : Math.round(X[J] - y / (float) GH * 86 + dente(y, J + 20) * .6f),
                    b1 = y -> J == m - 1 ? a.x1 : Math.round(X[J + 1] - y / (float) GH * 86 + dente(y, J + 21) * .6f);
            float cx = meio(b0, b1, 170);
            a.fatia(i, cx, dy, b0, b1);
            for (int y = a.y0; y < a.y1; y++) {
                int Y = Math.round(y + dy);
                float c = (float) b0.applyAsDouble(y), d = (float) b1.applyAsDouble(y);
                if (!hv) {
                    a.p.caixa(TINTA, c, Y, d - c, 1, alguma ? .42f : .12f);
                }
                if (j > 0) {
                    a.p.caixa(TINTA, c - 3, Y, 7, 1);
                }
                if (hv) {
                    a.p.caixa(PAPEL, c + 3, Y, 3, 1);
                    a.p.caixa(PAPEL, d - 6, Y, 3, 1);
                }
            }
            float up = -a.fora;
            a.entre(j == 0 ? -100 : X[j], j == 0 ? -100 : X[j] - 86, j == m - 1 ? GW + 100 : X[j + 1], j == m - 1 ? GW + 100 : X[j + 1] - 86, () -> {
                if (q.id.equals("m5")) {
                    contra(q.gente, meio(b0, b1, 232), dy + up, hv);
                    return;
                }
                if (q.letras.isEmpty()) {
                    // the bracket is 160 wide: it shrinks to its slice when there are five of them
                    float mc = meio(b0, b1, 200), ck = Math.min(1, (float) (b1.applyAsDouble(200) - b0.applyAsDouble(200) - 10) / 166);
                    a.p.solta();
                    a.p.ps.pushPose();
                    a.p.ps.translate(mc, 238 + dy + up, 0);
                    a.p.ps.scale(ck, ck, 1);
                    a.p.ps.translate(-mc, -238 - dy - up, 0);
                    chave(mc, dy + up, r, hv);
                    a.p.solta();
                    a.p.ps.popPose();
                    return;
                }
                float z = hv ? 1.07f : 1;
                for (int k = q.gente.length - 1; k >= 0; k--) {
                    int s = k == 0 ? 0 : k == 1 ? -1 : 1;
                    float px = cx + 4 + s * (q.gente.length == 2 ? 34 : 44) + (q.gente.length == 2 ? 14 : 0);
                    a.parado(X1Arte.indice(q.gente[k]), 0, px, (k > 0 ? 232 : 262) + dy + up, (k > 0 ? 4.3f : 5.4f) * z, 18 - s * 12, new Modo().semFx());
                }
            });
            // the name of the mode
            float my = 274 + dy + up, mx = meio(b0, b1, 290) - 3;
            String t = tr("modo_" + q.id), desc = tr("modo_" + q.id + "_d");
            float cabe = (float) (Math.min(GW, b1.applyAsDouble(290)) - Math.max(0, b0.applyAsDouble(290))) - 12;
            if (q.letras.isEmpty()) {
                a.titulo(t, mx + 4, my + 14, a.cabe(t, Math.min(150, cabe - 6), hv ? 11 : 10, 4), OURO, 0xFFF0AA, PAPEL, 1);
            } else {
                float k = hv ? .84f : .68f;
                // side by side by how wide each one is: the 1 is narrower than the others
                float larg = -8;
                for (int n = 0; n < 3; n++) {
                    larg += (q.letras.charAt(n) == '1' ? 37 : 50) + 8;
                }
                k = Math.min(k, cabe / larg);
                float lx = mx + 4 - larg * k / 2;
                for (int n = 0; n < 3; n++) {
                    a.letrao(q.letras.charAt(n), lx + 26 * k, my + 14, k, mist(PAPEL, OURO, .5f), BRANCO, TINTA, 1);
                    lx += ((q.letras.charAt(n) == '1' ? 37 : 50) + 8) * k;
                }
                int tt = a.p.larg(t, 4, true) + 18 > cabe + 6 ? 3 : 4;
                float w = a.p.larg(t, tt, true) + 18;
                a.placa(mx - w / 2 + 2, my + 42, w, 17, TINTA);
                a.esc(t, mx + 4, my + 46.5f + (4 - tt), PAPEL, tt, 0, 1, true, -1);
            }
            if (hv) {
                a.esc(desc, mx - 1, my + 66, BRANCO, 3, 0, 1, false, TINTA);
            }
            for (int y = 0; y < GH; y += 30) {
                float c = (float) b0.applyAsDouble(y + 15);
                x.alvo(q.id, c, y, (float) b1.applyAsDouble(y + 15) - c, 30);
            }
        }
        float e = sai(tempo(420, 260));
        String t = tr("modo");
        float w = a.p.larg(t, 6, true) + 30, y = 10 + a.fora - (1 - e) * 60;
        a.placa(320 - w / 2, y, w, 24, TINTA);
        a.esc(t, 324, y + 6, PAPEL, 6, 0, 1, true, -1);
        x.voltarB(8);
    }

    private float meio(java.util.function.IntToDoubleFunction b0, java.util.function.IntToDoubleFunction b1, int y) {
        return (float) (Math.max(0, b0.applyAsDouble(y)) + Math.min(GW, b1.applyAsDouble(y))) / 2;
    }

    // The Gauntlet's slice: the villain, enormous, and the small ones who came for him.
    private void contra(String[] l, float cx, float dy, boolean hv) {
        a.parado(X1Arte.indice(l[0]), 1, cx + 6, 262 + dy, hv ? 7.2f : 6.8f, -14, new Modo().semFx());
        for (int k = 1; k < l.length; k++) {
            a.parado(X1Arte.indice(l[k]), 0, cx + (k - 3) * 27 - (k - 3) * 3, 268 + dy + k % 2 * 5, hv ? 1.9f : 1.75f, 150, new Modo().semFx());
        }
    }

    // The bracket of the tournament's slice.
    private void chave(float cx, float dy, int[] r, boolean hv) {
        String[] l = {"gilgamesh", "jinwoo", "kokushibo", "vegeta", "makima", "naruto", "aizen", "freeza"};
        int w = 20, P = 30, x0 = Math.round(cx - w * 4 + 2), c = hv ? PAPEL : r[5];
        float yb = 226 + dy;
        List<float[]> riscos = new ArrayList<>();
        List<Integer> cores = new ArrayList<>();
        for (int n = 0; n < 3; n++) {
            for (int k = 0; k < 8 >> n; k += 2) {
                int d = w * (1 << n), q = Math.round(x0 + 8 + (k + .5f) * d - w / 2f), h = n > 0 ? P : 16;
                float y = yb - 16 - n * P;
                riscos.add(new float[] {q, y, d + 2, 2});
                cores.add(c);
                riscos.add(new float[] {q + d, y, 2, h});
                cores.add(c);
                riscos.add(new float[] {q, y, 2, h});
                cores.add(k == 0 ? OURO : c);
                if (k == 0) {
                    riscos.add(new float[] {q, y, d / 2f + 2, 2});
                    cores.add(OURO);
                }
            }
        }
        int xm = Math.round(x0 + 8 + 3.5f * w);
        riscos.add(new float[] {xm, yb - 16 - 2 * P - 14, 2, 14});
        cores.add(OURO);
        for (float[] q : riscos) {
            a.p.caixa(TINTA, q[0] - 1, q[1] - 1, q[2] + 2, q[3] + 2);
        }
        for (int k = 0; k < riscos.size(); k++) {
            float[] q = riscos.get(k);
            a.p.caixa(cores.get(k), q[0], q[1], q[2], q[3]);
        }
        for (int k = 0; k < 8; k++) {
            a.p.caixa(TINTA, x0 + k * w - 1, yb - 2, 20, 20);
            a.p.caixa(k > 0 ? r[4] : PAPEL, x0 + k * w, yb - 1, 18, 18);
            a.cabeca(f(X1Arte.indice(l[k])).pele(), x0 + k * w + 2, yb + 1, 14, 1);
        }
        float ty = yb - 16 - 2 * P - 14 - 38;
        a.p.caixa(TINTA, xm - 20, ty - 2, 42, 42);
        a.p.caixa(OURO, xm - 18, ty, 38, 38);
        a.p.caixa(r[2], xm - 15, ty + 3, 32, 32);
        a.cabeca(f(X1Arte.indice(l[0])).pele(), xm - 12, ty + 6, 26, 1);
        a.p.caixa(TINTA, xm - 11, ty - 12, 24, 11);
        a.p.caixa(OURO, xm - 10, ty - 6, 22, 5);
        for (int q = 0; q < 19; q += 9) {
            a.p.caixa(OURO, xm - 10 + q, ty - 11, 4, 6);
        }
    }

    // ---------------------------------------------------------------- the teams

    // Whoever is being picked comes to the front, bigger.
    private void lugares() {
        for (int n = 0; n < 2; n++) {
            int frente = lado(foco) == n ? foco : n * tam(), atras = 0;
            for (int k : time(n)) {
                float[] b;
                if (k == frente) {
                    b = new float[] {n == 1 ? 436 : 204, 236, 4.4f};
                } else if (tam() == 2) {
                    b = new float[] {n == 1 ? 368 : 272, 212, 3.5f};
                } else {
                    b = new float[] {(n == 1 ? new int[] {494, 374} : new int[] {146, 266})[atras], 210, 3.35f};
                    atras++;
                }
                if (em[k] == null) {
                    em[k] = b;
                } else {
                    for (int q = 0; q < 3; q++) {
                        em[k][q] += (b[q] - em[k][q]) * .16f;
                    }
                }
            }
        }
    }

    // Pain floats: a little lower here.
    private static float desce(int i, float z) {
        return f(i).id().equals("pain") ? 4.6f * z : 0;
    }

    private void times() {
        float ab = 1 - sai(tempo(0, 420));
        int vez = lado(foco), J = JOG[vez];
        lugares();
        a.cobre(TINTA, 1);
        a.times = true;
        a.campos(fundo, fundoDe, new float[] {sai(fundoT[0] / 330), sai(fundoT[1] / 330)}, ab, 0);
        a.times = false;
        if (ab < .02f) {
            a.apaga(1 - vez, .3f);
        }
        for (int n = 0; n < 2; n++) {
            int N = n, l = n == 1 ? 1 : -1;
            Integer[] t = Arrays.stream(time(n)).boxed().sorted(Comparator.comparingDouble(k -> em[k][2])).toArray(Integer[]::new);
            a.lado(n, () -> {
                for (int k : t) {
                    float p = passa(tempo(140 + k % tam() * 70, 380), 1.2f), X = em[k][0] + l * (1 - p) * 230, y = em[k][1] + ALTO - a.fora, z = em[k][2] * (1 - a.fora / 165f), yaw = N == 1 ? -22 : 22;
                    if (chamou(k)) {
                        a.ninguem(X1Menu.pele(X1Client.chamado[k]), X1Menu.fina(X1Client.chamado[k]), N, X, y, z, yaw);
                        continue;
                    }
                    float escuro = ok[k] || k == foco ? 0 : .34f, tt = deT[k];
                    boolean muda = de[k] >= 0;
                    if (muda && tt < 150) {
                        a.parado(de[k], N, X + l * sai(tt / 150) * 40, y + desce(de[k], z), z, yaw, new Modo().a(1 - tt / 150).tinta(.6f).semFx());
                    }
                    if (!muda || tt > 70) {
                        float e = muda ? passa((tt - 70) / 280, 1.6f) : 1;
                        a.parado(sel[k], N, X + l * (1 - e) * 80, y + desce(sel[k], z), z, yaw, new Modo().tinta(muda ? Math.max(escuro, 1 - (tt - 70) / 200) : escuro).semFx());
                    }
                }
            });
        }
        dica = null;
        for (int n = 0; n < 2; n++) {
            fichas(n);
        }
        boolean tudo = todos();
        // whose turn it is
        String t = tudo ? tr("times_prontos") : !minha(foco) ? chamou(foco) ? X1Client.chamado[foco] : quem(foco) : ok[foco] ? tr("quase") : foco == X1Client.eu ? tr("sua_alma")
                : vez != lado(X1Client.eu) ? tr("inimigo", foco % tam() + 1) : tam() == 2 ? tr("aliado") : tr("aliado_n", foco % tam());
        float q = passa((vt - 40) / 240, 2), k = Math.round(a.cabe(t, 330, 7, 5) * Mth.clamp(q, 0, 1.25f));
        if (vt > 40 && k > 1 && ab < .5f) {
            a.titulo(t, 320, 44 + a.fora, k, tudo ? OURO : J, tudo ? 0xFFF0AA : JOGL[vez], PAPEL, 1);
        }
        // the name of the one in front
        if (!chamou(foco)) {
            Ficha s = f(sel[foco]);
            int l = vez == 1 ? 1 : -1;
            float c = a.cabe(s.nome(), 196, 5, 4), W = a.p.larg(s.nome(), c, true) + 22, h = c * 3 + 5, X = (vez == 1 ? GW + 2 - W : -6) + l * (1 - sai(vt / 240)) * 90, Y = 226 + ALTO - a.fora;
            a.placa(X + l * 3, Y + 2, W, h, s.r()[4]);
            a.placa(X, Y, W, h, TINTA);
            a.esc(s.nome(), X + (vez == 1 ? 11 : 16), Y + h / 2 - c * 1.3f, PAPEL, c, -1, 1, true, -1);
        }
        elenco(vez, tudo);
        if (lista >= 0) {
            gente();
        } else {
            dica();
        }
        x.voltarB(296);
    }

    // The header of a team and the cards of its fighters.
    private void fichas(int n) {
        int l = n == 1 ? 1 : -1;
        String nm = tr("time" + n);
        float w = a.p.larg(nm, 5, true) + 24, X = n == 1 ? GW - w - 2 - a.lado : -4 + a.lado, cima = a.fora;
        a.placa(X, 8 + cima, w, 20, JOG[n]);
        a.esc(nm, X + 13, 12.6f + cima, BRANCO, 5, -1, 1, true, TINTA);
        for (int k : time(n)) {
            int j = k % tam();
            float e = sai(tempo(260 + j * 60, 240)), W = 116, H = 32, px = (n == 1 ? GW - W - 6 - a.lado : 6 + a.lado) + l * (1 - e) * 130, y = 34 + cima + j * 37;
            if (e <= 0) {
                continue;
            }
            boolean at = k == foco, hv = x.hv("vaga:" + k), cv = chamou(k);
            Ficha s = f(sel[k]);
            int cor = cv ? 0x463A3E : s.r()[3];
            a.p.caixa(at ? PAPEL : TINTA, px - 2, y - 2, W + 4, H + 4);
            a.p.caixa(hv && !at ? 0x3A2E30 : 0x221A1C, px, y, W, H);
            a.p.caixa(cor, n == 1 ? px + W - 34 : px, y, 34, H);
            for (int q = 0; q < H; q++) {
                a.p.caixa(cor, n == 1 ? px + W - 34 - q * .25f : px + 34, y + H - 1 - q, q * .25f, 1);
            }
            if (cv) {
                a.esc("?", (n == 1 ? px + W - 17 : px + 17) + .5f, y + 9, 0x968288, 6, 0, 1, true, -1);
            } else {
                a.cabeca(s.pele(), n == 1 ? px + W - 29 : px + 5, y + 4, 24, 1);
            }
            boolean botao = dono() && k != X1Client.eu;
            float tx = n == 1 ? px + (botao ? 22 : 8) : px + 45, cabe = botao ? 55 : 66;
            String um = cv ? tr("esperando_so") : s.curto(), dois = cv ? X1Client.chamado[k] : quem(k);
            a.esc(a.p.cabeLinha(um, cabe, 3, false), tx, y + 6, PAPEL, 3, -1, 1, false, -1);
            a.esc(a.p.cabeLinha(dois, cabe, 3, false), tx, y + 18, X1Client.robo[k] && !cv ? 0xBEAC9E : JOGL[n]);
            if (ok[k]) {
                float bx = n == 1 ? px + W - 10 : px + 24;
                a.p.caixa(TINTA, bx - 1, y + 20, 13, 13);
                a.p.caixa(VERDE, bx, y + 21, 11, 11);
                int[] v = {2, 5, 3, 6, 4, 7, 5, 6, 6, 5, 7, 4, 8, 3};
                for (int q = 0; q < v.length; q += 2) {
                    a.p.caixa(TINTA, bx + v[q], y + 20 + v[q + 1], 1, 3);
                }
            }
            x.alvo("vaga:" + k, px - 2, y - 2, W + 4, H + 4);
            if (!botao) {
                continue;
            }
            boolean mais = X1Client.robo[k] && !cv, hb = x.hv("quem:" + k);
            float bx = n == 1 ? px + 4 : px + W - 18;
            a.p.caixa(TINTA, bx - 1, y + 8, 16, 16);
            a.p.caixa(hb ? PAPEL : mais ? mist(VERDE, BRANCO, Math.max(0, sen(a.t / 300 + k)) * .2f) : 0x6C585C, bx, y + 9, 14, 14);
            if (mais) {
                a.p.caixa(TINTA, bx + 3, y + 15, 8, 2);
                a.p.caixa(TINTA, bx + 6, y + 12, 2, 8);
            } else {
                for (int q = 0; q < 7; q++) {
                    a.p.caixa(hb ? TINTA : PAPEL, bx + 3 + q, y + 12 + q, 2, 1);
                    a.p.caixa(hb ? TINTA : PAPEL, bx + 9 - q, y + 12 + q, 2, 1);
                }
            }
            x.alvo("quem:" + k, bx - 3, y + 4, 20, 24);
            if (hb) {
                dica = tr(mais ? "chamar_amigo" : "volta_bot");
                dicaX = n == 1 ? px - a.p.larg(dica) - 22 : px + W + 4;
                dicaY = y + 8;
            }
        }
    }

    // What the small button does, over everything else.
    private String dica;
    private float dicaX, dicaY;

    private void dica() {
        if (dica != null) {
            float q = a.p.larg(dica) + 16;
            a.placa(dicaX, dicaY, q, 15, PAPEL);
            a.esc(dica, dicaX + q / 2 + 2, dicaY + 4, TINTA, 3, 0, 1, false, -1);
        }
    }

    // Everybody, the divine ones on top; under them, Confirm on the side of whoever is being picked.
    private void elenco(int vez, boolean tudo) {
        float e = sai(tempo(220, 360)), yb = 256 + ALTO - a.fora + (1 - e) * 120;
        x.pano(yb);
        a.esc(tr("divinas"), 10, yb + 19, OURO);
        a.esc(tr("subalmas"), 10, yb + 53, PAPEL);
        for (int j = 0; j < divs; j++) {
            cela(j, 66 + j * 36, yb + 12, 28, j);
        }
        cela(ALE, 66 + divs * 36 + 6, yb + 26, 36, divs);
        for (int j = 0; j < X1Arte.fichas().size() - divs; j++) {
            cela(divs + j, 66 + j * 24, yb + 52, 18, j * .7f);
        }
        x.filtro(66 + divs * 36 + 24, yb + 71, e);
        float cx = vez == 1 ? 456 : 184, ox = vez == 1 ? 184 : 456;
        if (minha(foco) && !ok[foco]) {
            float p = passa(Math.min(tempo(520, 260), (vt - 80) / 220), 2.2f);
            String t = tr("confirmar_so");
            boolean on = x.hv("pronto"), rola = rolando();
            float w = (a.p.larg(t, 7, true) + 36) * Mth.clamp(p, 0, 1.1f), X = cx - w / 2 - 4, y = yb + 78, pu = rola ? 0 : Math.max(0, sen(a.t / 280)) * .3f;
            if (p > 0) {
                a.placa(X - 2, y + 3, w, 26, PAPEL);
                a.placa(X - (on ? 2 : 0), y - (on ? 1 : 0), w, 26, rola ? X1Arte.CINZA : on ? PAPEL : mist(JOG[vez], BRANCO, pu));
                if (p > .7f) {
                    a.esc(t, cx + 1 - (on ? 2 : 0), y + 7 - (on ? 1 : 0), on ? TINTA : BRANCO, 7, 0, 1, true, on ? -1 : TINTA);
                }
                if (!rola) {
                    x.alvo("pronto", X - 3, y - 3, w + 14, 32);
                }
            }
        } else if (!tudo) {
            List<String> g = new ArrayList<>();
            for (int k = 0; k < vagas(); k++) {
                String s = chamou(k) ? X1Client.chamado[k] : X1Client.robo[k] ? X1Client.nome[0] : X1Client.nome[k];
                if (!ok[k] && !minha(k) && !g.contains(s)) {
                    g.add(s);
                }
            }
            if (!g.isEmpty()) {
                a.esc(a.p.cabeLinha(tr("esperando", String.join(", ", g)), 260, 4, false), cx, yb + 86, PAPEL, 4, 0, 1, false, -1);
            }
        }
        String h = x.hov != null && x.hov.startsWith("alma:") ? x.hov.substring(5) : null;
        boolean bots = false;
        for (int k = 0; k < vagas(); k++) {
            bots |= k != X1Client.eu && !ok[k] && minha(k);
        }
        if (h != null) {
            a.esc(h.isEmpty() ? tr("sortear") : f(X1Arte.indice(h)).nome(), ox, yb + 85, PAPEL, 4, 0, e, false, -1);
        } else if (ok[X1Client.eu] && bots && !rolando() && sorteio.isEmpty()) {
            String t = tr("sorteia_bots");
            boolean on = x.hv("sorteia");
            float w = a.p.larg(t, 5, true) + 28, X = ox - w / 2 - 3;
            a.placa(X, yb + 82, w, 20, on ? PAPEL : OURO);
            a.esc(t, ox + 1, yb + 87, TINTA, 5, 0, 1, true, -1);
            x.alvo("sorteia", X - 2, yb + 79, w + 10, 26);
        }
    }

    private void cela(int i, float X, float y, float s, float j) {
        float al = lim(tempo(320 + j * 12, 200) * 3);
        if (al <= 0) {
            return;
        }
        String id = i == ALE ? "alma:" : "alma:" + f(i).id();
        boolean on = x.hv(id) || rolando() && rolK >= 0 && rolEm == i, meu = i != ALE && sel[foco] == i && minha(foco);
        float up = (meu ? 4 : 0) + (on ? 2 : 0), Y = y - up + (1 - passa(tempo(320 + j * 12, 240), 2)) * 26;
        if (i == ALE) {
            a.p.caixa(on ? PAPEL : OURO, X - 1, Y - 1, s + 2, s + 2);
            a.esc("?", X + s / 2 + .6f, Y + s / 2 - 7, TINTA, 6, 0, 1, true, -1);
            x.alvo(id, X - 3, y - 6, s + 6, s + 10);
            return;
        }
        List<Integer> outros = new ArrayList<>();
        for (int k = 0; k < vagas(); k++) {
            if (k != foco && sel[k] == i && !chamou(k) && (ok[k] || !minha(k))) {
                outros.add(k);
            }
        }
        if (meu || on) {
            a.p.caixa(on ? PAPEL : JOG[lado(foco)], X - 3, Y - 3, s + 6, s + 6 + up);
        } else if (!outros.isEmpty()) {
            a.p.caixa(JOG[lado(outros.getFirst())], X - 2, Y - 2, s + 4, s + 4);
        } else {
            a.p.caixa(f(i).r()[2], X - 1, Y - 1, s + 2, s + 2);
        }
        a.cabeca(f(i).pele(), X, Y, s, al);
        for (int k = 0; k < outros.size(); k++) {
            float q = X + s / 2 - outros.size() * 3 + k * 6;
            a.p.caixa(TINTA, q - 1, Y - 5, 7, 7);
            a.p.caixa(JOG[lado(outros.get(k))], q, Y - 4, 5, 5);
        }
        x.alvo(id, X - 3, y - 6, s + 6, s + 10);
    }

    // Who is in this world and not in the fight yet.
    private List<String> livres() {
        List<String> l = new ArrayList<>(x.mundo());
        for (int k = 0; k < vagas(); k++) {
            l.remove(X1Client.nome[k]);
            l.remove(X1Client.chamado[k]);
        }
        return l;
    }

    private void gente() {
        List<String> l = livres();
        int n = lado(lista);
        float W = 160, h = 22, X = n == 1 ? GW - W - 130 - a.lado : 130 + a.lado, Y = 34 + a.fora + lista % tam() * 37;
        if (l.isEmpty()) {
            List<String> t = a.p.quebra(tr(x.mundo().isEmpty() ? "ninguem" : "todos_na_luta"), W - 20, 3, false);
            a.p.caixa(TINTA, X - 3, Y - 3, W + 6, t.size() * 11 + 18);
            a.p.caixa(PAPEL, X, Y, W, t.size() * 11 + 12);
            for (int i = 0; i < t.size(); i++) {
                a.esc(t.get(i), X + 10, Y + 7 + i * 11, TINTA);
            }
            return;
        }
        a.p.caixa(TINTA, X - 3, Y - 3, W + 6, l.size() * h + 22);
        a.p.caixa(PAPEL, X, Y, W, l.size() * h + 16);
        a.esc(tr("no_mundo"), X + 8, Y + 5, 0x78645C);
        for (int i = 0; i < l.size(); i++) {
            String s = l.get(i), id = "gente:" + s, c = tr("chamar");
            float y = Y + 15 + i * h;
            boolean on = x.hv(id);
            if (on) {
                a.p.caixa(VERDE, X, y, W, h - 1);
            }
            a.cabeca(X1Menu.pele(s), X + 8, y + 2.5f, 16, 1);
            a.esc(a.p.cabeLinha(s, 112 - a.p.larg(c), 4, false), X + 32, y + 6, TINTA, 4, -1, 1, false, -1);
            a.esc(c, X + W - 8, y + 7, on ? TINTA : 0x78645C, 3, 1, 1, false, -1);
            x.alvo(id, X, y, W, h);
        }
    }

    // ---------------------------------------------------------------- the arenas

    private void arenas() {
        boolean rola = rolando();
        int at = rola && rolEm >= 0 ? rolEm : arena;
        Ficha s = f(at);
        float e = sai(tempo(80, 460)), y0 = 206 + sen(a.t / 900) * 3 + (1 - e) * 160 - a.fora / 2f;
        a.ceu(at, -127);
        a.p.caixa(s.r()[1], GW - 128, a.y0, a.x1 - GW + 129, a.y1 - a.y0);
        a.ilha(at, 154, y0, .42f, false);
        a.ilha(at, 154, y0, .42f, true);
        if (!rola) {
            for (int j = tam() - 1; j >= 0; j--) {
                for (int n = 0; n < 2; n++) {
                    a.parado(sel[n * tam() + j], n, 154 + (n == 1 ? 1 : -1) * (20 + j * 17), y0 - new int[] {0, 7, -6}[j], 1.02f, n == 1 ? -52 : 52, new Modo().semFx());
                }
            }
        }
        for (int y = a.y0; y < a.y1; y++) {
            float X = Math.round(306 + dente(y, 5) + (180 - y) * .03f + (1 - e) * 340);
            a.p.caixa(TINTA, X, y, a.x1 - X, 1);
        }
        float k = a.cabe(s.lugar(), 270, 6, 4), w = a.p.larg(s.lugar(), k, true) + 26, h = k * 3 + 6;
        a.placa(-5, 34 + a.fora, w, h, s.r()[4]);
        a.placa(-8, 32 + a.fora, w, h, TINTA);
        a.esc(s.lugar(), 9 + a.lado, 32 + a.fora + h / 2 - k * 1.3f, PAPEL, k, -1, 1, true, -1);
        a.esc(dono() ? tr("arena") : tr("arena_dele", X1Client.nome[0]), 474, 18 + a.fora, PAPEL, 5, 0, e, true, -1);
        a.esc(tr("grandes"), 474, 38 + a.fora, 0xC8B8AA, 3, 0, e, false, -1);
        String sob = "";
        for (int j = 0; j < grade.size(); j++) {
            Casa c = grade.get(j);
            float q = tempo(200 + (c.r * 3 + j % 7) * 14, 260);
            if (q <= 0) {
                continue;
            }
            String id = c.i == ALE ? "arena:" : "arena:" + f(c.i).id();
            boolean hv = x.hv(id), on = hv || rola && rolEm == c.i || c.i == arena && !rola;
            float y = c.y + a.fora / 2f + (1 - passa(q, 1.6f)) * 50;
            if (hv) {
                sob = c.i == ALE ? tr("deixa") : f(c.i).lugar();
            }
            if (c.i == ALE) {
                int cor = hv ? PAPEL : OURO;
                a.p.caixa(cor, c.x + 1, y + 2, c.w - 2, 54);
                a.p.caixa(TINTA, c.x + 3, y + 4, c.w - 6, 50);
                a.p.caixa(cor, c.x + 5, y + 6, c.w - 10, 46);
                a.esc("?", c.x + c.w / 2 + .6f, y + 11, TINTA, 8, 0, 1, true, -1);
                a.esc(tr("sortear_so"), c.x + c.w / 2, y + 38, TINTA, a.p.larg(tr("sortear_so")) > c.w - 10 ? 2 : 3, 0, 1, false, -1);
            } else {
                int[] r = f(c.i).r();
                a.p.caixa(on ? PAPEL : r[3], c.x + 1, y + 1, c.w - 2, 56);
                a.p.caixa(on ? r[4] : r[2], c.x + 3, y + 3, c.w - 6, 52);
                float z = (on ? 1.14f : 1) * c.w / 52;
                a.mini(c.i, c.x + c.w / 2, y + 31 - (on ? 2 : 0), 54 * z, 48 * z);
            }
            if (dono()) {
                x.alvo(id, c.x, y, c.w, 60);
            }
        }
        a.esc(sob, 474, 252 + a.fora / 6f, PAPEL, 4, 0, 1, false, -1);
        quebra();
        if (!rola && dono()) {
            boolean on = x.hv("lutar");
            String t = tr("lutar_aqui");
            float p = passa(tempo(620, 260), 2), W = Math.max(184, a.p.larg(t, 7, true) + 40), X = 470 - W / 2, y = 308 - a.fora, q = W * Mth.clamp(p, 0, 1.05f);
            a.placa(X - 2, y + 4, q, 30, s.r()[3]);
            a.placa(X - (on ? 3 : 0), y - (on ? 2 : 0), q, 30, on ? s.r()[5] : PAPEL);
            if (p > .7f) {
                a.esc(t, X + W / 2 + 5 - (on ? 3 : 0), y + 9 - (on ? 2 : 0), TINTA, 7, 0, 1, true, -1);
            }
            x.alvo("lutar", X - 3, y - 3, W + 16, 36);
        }
        if (!rola) {
            x.voltarB(8);
        }
    }

    private void quebra() {
        boolean on = dono() && x.hv("quebra"), liga = X1Client.quebra;
        String t = tr("destruicao"), v = tr(liga ? "ligada" : "desligada");
        float wv = Math.max(a.p.larg(tr("ligada")), a.p.larg(tr("desligada"))) + 10, w = a.p.larg(t) + wv + 18, X = 474 - w / 2, y = 272 - a.fora / 4f;
        a.p.caixa(on ? PAPEL : 0x3A2E30, X, y, w, 17);
        a.esc(t, X + 8, y + 5, on ? TINTA : PAPEL);
        a.p.caixa(liga ? VERDE : 0x786064, X + w - wv - 2, y + 2, wv, 13);
        a.esc(v, X + w - 2 - wv / 2, y + 5, liga ? TINTA : PAPEL, 3, 0, 1, false, -1);
        if (dono()) {
            x.alvo("quebra", X, y - 2, w, 20);
        }
    }

    // ---------------------------------------------------------------- the VS: the teams come in one after the other

    private void vs() {
        float v = x.te, abre = entra((v - ESPERA) / 520), bate = lim((v - 760) / 110), luz = v > 770 ? (float) Math.exp(-(v - 770) / 90) : 0, treme = v > 770 && v < 1020 ? (1 - (v - 770) / 250) * 3 : 0;
        a.p.ps.pushPose();
        a.p.ps.translate(Math.round(sen(a.t * .09) * treme), Math.round(sen(a.t * .12 + 1.5) * treme * .6f), 0);
        a.times = true;
        a.campos(new int[] {sel[0], sel[tam()]}, new int[] {-1, -1}, new float[2], abre, luz * 7);
        a.times = false;
        float larg = a.x1 - 220;
        float[][] onde = tam() == 2 ? new float[][] {{150, 316, 5.2f}, {258, 286, 4.3f}} : new float[][] {{158, 326, 5}, {72, 292, 4.1f}, {258, 288, 4.1f}};
        for (int n = 0; n < 2 && abre < 1; n++) {
            int N = n, l = n == 1 ? 1 : -1;
            a.lado(n, () -> {
                for (int j = tam() - 1; j >= 0; j--) {
                    float t0 = 120 + j * 150, p = passa((v - t0) / 300, 1.3f);
                    if (v > t0) {
                        a.parado(sel[N * tam() + j], N, (N == 1 ? GW - onde[j][0] : onde[j][0]) + l * ((1 - p) * 300 + abre * larg) + l * luz * 6, onde[j][1] + 18, onde[j][2], N == 1 ? -26 : 26,
                                new Modo().tinta(lim(1 - (v - t0) / 260)).semFx());
                    }
                }
            });
        }
        float e = sai((v - 620) / 240) * (1 - entra((v - ESPERA + 50) / 240));
        for (int k = 0; k < vagas() && e > 0; k++) {
            int n = lado(k), j = k % tam(), l = n == 1 ? 1 : -1;
            String nm = f(sel[k]).nome(), q = quem(k);
            float c = a.cabe(nm, 170, j > 0 ? 4 : 5, 3), wq = a.p.larg(q) + 18, w = a.p.larg(nm, c, true) + wq + 24, X = (n == 1 ? GW - w - 2 - a.lado : -6 + a.lado) + l * (1 - e) * (w + 20 + j * 30),
                    y = (n == 1 ? 12 + a.fora : 352 - a.fora - tam() * 21) + j * 21;
            a.placa(X, y, w, 17, TINTA);
            a.placa(n == 1 ? X + w - wq : X, y, wq, 17, JOG[n]);
            a.esc(q, n == 1 ? X + w - wq + 11 : X + 10, y + 5.4f, BRANCO, 3, -1, 1, false, TINTA);
            a.esc(nm, n == 1 ? X + 12 : X + wq + 9, y + 8.5f - c * 1.3f, PAPEL, c, -1, 1, true, -1);
        }
        if (bate > 0 && abre < 1) {
            float k = mix(2.8f, 1.35f, entra(bate)), al = lim(bate * 2) * (1 - abre);
            a.letrao('V', 296 - abre * 200, 152, k, JOG[0], JOGL[0], PAPEL, al);
            a.letrao('S', 352 + abre * 200, 176, k, JOG[1], JOGL[1], PAPEL, al);
            x.estalo((v - 870) / 420, 324, 164);
        }
        a.p.ps.popPose();
        if (luz > .04f) {
            a.cobre(PAPEL, luz * .5f);
        }
        if (v >= ESPERA && v < ESPERA + 20) {
            x.preparando();
        }
    }

    // ---------------------------------------------------------------- the result: the team that won, and what each one did

    private void fim() {
        int v = Math.max(0, X1Client.vencedor), melhor = v * tam();
        for (int k : time(v)) {
            if (X1Client.ko[k] > X1Client.ko[melhor] || X1Client.ko[k] == X1Client.ko[melhor] && X1Client.dano[k] > X1Client.dano[melhor]) {
                melhor = k;
            }
        }
        Ficha s = f(sel[melhor]);
        int[] r = s.r();
        a.campoInteiro(sel[melhor]);
        float[][] onde = tam() == 2 ? new float[][] {{190, 340, 6.6f}, {82, 312, 5}} : new float[][] {{186, 342, 6.4f}, {84, 312, 4.8f}, {288, 310, 4.8f}};
        List<Integer> ordem = new ArrayList<>(List.of(melhor));
        for (int k : time(v)) {
            if (k != melhor) {
                ordem.add(k);
            }
        }
        if (tempo(80, 420) > 0) {
            a.atras(sel[melhor], onde[0][0] - (1 - passa(tempo(80, 420), 1.2f)) * 260, onde[0][1], onde[0][2], x.te);
        }
        // (what Blackbeard holds is as wide as a head: there the mates stand in front of it)
        boolean segura = s.id().equals("barbanegra");
        for (int o = ordem.size() - 1; o >= 0; o--) {
            int j = segura ? ordem.size() - 1 - o : o;
            float q = tempo(80 + j * 110, 420);
            if (q > 0) {
                Modo m = new Modo().bt(x.te);
                a.parado(sel[ordem.get(j)], 0, onde[j][0] - (1 - passa(q, 1.2f)) * 260, onde[j][1], onde[j][2], 22 - j * 4, j > 0 ? m.semFx() : m.semAtras());
            }
        }
        for (int y = a.y0; y < a.y1; y++) {
            float X = Math.round(366 + dente(y, 4) + (180 - y) * .18f + (1 - sai(tempo(120, 380))) * 320);
            a.p.caixa(TINTA, X, y, a.x1 - X, 1);
            a.p.caixa(JOG[v], X - 5, y, 3, 1);
        }
        float cima = a.fora;
        a.titulo(tr(v == lado(X1Client.eu) ? "vitoria" : "derrota"), 512, 34 + cima, Math.round(mix(20, 10, sai(tempo(420, 200)))), OURO, 0xFFF0AA, -1, lim(tempo(420, 120)));
        a.titulo(X1Client.vence[0] + " x " + X1Client.vence[1], 512, 68 + cima, 7, PAPEL, BRANCO, -1, 1);
        a.esc(tr("ko"), 568, 88 + cima, 0xC8B8AA, 3, 0, 1, false, -1);
        a.esc(tr("dano"), 630 - a.lado, 88 + cima, 0xC8B8AA, 3, 1, 1, false, -1);
        float y = 99 + cima, H = tam() == 3 ? 19 : 24;
        for (int n : new int[] {v, 1 - v}) {
            for (int k : time(n)) {
                float al = lim(tempo(560 + k * 50, 160)), X = 404 - (y - 99) * .1f;
                a.p.caixa(n == 0 ? 0x1E3052 : 0x522222, X, y, a.x1 - X, H - 2, al);
                a.cabeca(alma(k).pele(), X + 4, y + (H - 2) / 2 - 7, 14, al);
                String q = a.p.cabeLinha(nome(k), 82, 3, false);
                a.esc(q, X + 24, y + H / 2 - 5, k == X1Client.eu ? OURO : PAPEL, 3, -1, al, false, -1);
                String d = tr("destaque");
                float px = X + 30 + a.p.larg(q), wd = a.p.larg(d) + 12;
                if (k == melhor && px + wd < 562) {
                    a.placa(px, y + 2, wd, H - 6, OURO, al, .3f);
                    a.esc(d, px + wd / 2 + 2, y + H / 2 - 5, TINTA, 3, 0, al, false, -1);
                }
                a.esc("" + X1Client.ko[k], 568, y + H / 2 - 5, PAPEL, 3, 0, al, false, -1);
                a.esc(String.format(Minecraft.getInstance().getLanguageManager().getJavaLocale(), "%,d", X1Client.dano[k]), 630 - a.lado, y + H / 2 - 5, PAPEL, 3, 1, al, false, -1);
                y += H;
            }
            y += 5;
        }
        // whoever is not ready for another one yet
        boolean votei = X1Client.voto[X1Client.eu];
        String quer = null, falta = null;
        for (int k = 0; k < vagas(); k++) {
            if (!X1Client.robo[k] && k != X1Client.eu) {
                if (X1Client.voto[k]) {
                    quer = X1Client.nome[k];
                } else if (falta == null) {
                    falta = X1Client.nome[k];
                }
            }
        }
        if (votei && falta != null || quer != null) {
            a.esc(votei ? x.pontos(tr("esperando", falta == null ? "" : falta)) : tr("quer", quer), 512, 227 - a.fora / 3f, votei ? PAPEL : OURO, 3, 0, 1, false, -1);
        }
        String[] ids = dono() ? new String[] {"revanche", "almas", "arenas", "sair"} : new String[] {"revanche", "sair"};
        for (int j = 0; j < ids.length; j++) {
            float q = tempo(700 + j * 60, 240);
            if (q <= 0) {
                continue;
            }
            String t = tr(switch (ids[j]) {
                case "almas" -> "trocar_almas";
                case "arenas" -> "trocar_arena";
                default -> ids[j];
            });
            boolean m = j == 0, on = x.hv(ids[j]) && !(m && votei);
            float w = Math.max(m ? 170 : 140, a.p.larg(t, m ? 6 : 4, m) + 26), h = m ? 28 : 19, X = 508 - w / 2 + (1 - passa(q, 1.6f)) * 160, Y = 238 - a.fora + (m ? 0 : 15 + j * 23);
            if (m) {
                a.placa(X - 2, Y + 4, w, h, r[3]);
            }
            a.placa(X - (on ? 3 : 0), Y, w, h, on ? r[5] : m ? votei ? X1Arte.CINZA : PAPEL : 0x3A2E30);
            a.esc(t, X + w / 2 + 4 - (on ? 3 : 0), Y + h / 2 - (m ? 8 : 5.4f), on || m ? TINTA : PAPEL, m ? 6 : 4, 0, 1, m, -1);
            x.alvo(ids[j], X, Y, w + 8, h);
        }
    }

    // ---------------------------------------------------------------- mouse and keys

    // True: it was for the teams.
    boolean aperta(String k) {
        if (x.tela == Tela.MODOS) {
            if (k != null) {
                switch (k) {
                    case "m1" -> x.troca(Tela.ESCOLHA, x::botDeNovo);
                    case "m2", "m3" -> {
                        toca("aco", -9);
                        String n = k.substring(1);
                        if (Minecraft.getInstance().level == null) {
                            X1Client.arcade(new String[] {n});
                        } else {
                            X1Client.manda(X1.TEAM, n);
                        }
                    }
                    case "m4" -> torneio.run();
                    case "m5" -> gauntlet.run();
                    case "voltar" -> x.sair();
                    default -> {
                    }
                }
            }
            return true;
        }
        if (x.tela == Tela.VS_T || x.tela == Tela.FIM_T && k == null) {
            return true;
        }
        if (lista >= 0 && (k == null || !k.startsWith("gente:") && !k.startsWith("quem:"))) {
            lista = -1;
            return true;
        }
        if (k == null) {
            return true;
        }
        if (k.startsWith("vaga:")) {
            foca(Integer.parseInt(k.substring(5)));
        } else if (k.startsWith("quem:")) {
            int n = Integer.parseInt(k.substring(5));
            if (X1Client.robo[n] && !chamou(n)) {
                lista = lista == n ? -1 : n;
                toca("clica", -10);
            } else {
                lista = -1;
                toca("fecha", -9);
                X1Client.manda(X1.KICK, "", "" + n, "");
            }
        } else if (k.startsWith("gente:")) {
            toca("sobe", -9);
            X1Client.manda(X1.CALL, k.substring(6), "" + lista, "");
            int n = lista;
            lista = -1;
            ok[n] = false;
            if (n == foco) {
                X1Client.chamado[n] = k.substring(6);
                proximo();
            }
        } else if (k.startsWith("alma:")) {
            clicaAlma(k.length() == 5 ? ALE : X1Arte.indice(k.substring(5)));
        } else if (k.startsWith("arena:")) {
            if (rolando() || !dono()) {
                return true;
            }
            int i = k.length() == 6 ? ALE : X1Arte.indice(k.substring(6));
            if (i == ALE || i == arena) {
                vai(k.substring(6));
            } else {
                aponta(i);
            }
        } else {
            switch (k) {
                case "pronto" -> confirma();
                case "sorteia" -> sorteiaBots();
                case "lutar" -> vai(f(arena).id());
                case "quebra" -> {
                    toca(X1Client.quebra ? "fecha" : "clica", -9);
                    X1Client.manda(X1.BREAKS, X1Client.quebra ? "nao" : "sim");
                }
                case "voltar" -> volta();
                case "revanche" -> {
                    toca("aco", -8);
                    X1Client.manda(X1.REMATCH);
                }
                case "almas" -> X1Client.manda(X1.NEW_SOULS);
                case "arenas" -> X1Client.manda(X1.NEW_ARENA);
                case "sair" -> x.sair();
                default -> {
                    return false;       // (the filter, the same of the one against one)
                }
            }
        }
        return true;
    }

    private void aponta(int i) {
        if (arena != i) {
            arena = i;
            toca("clica", -9);
            X1Client.manda(X1.ARENA_AT, f(i).id());
        }
    }

    private void vai(String onde) {
        if (!rolando() && !x.rasgando() && dono()) {
            toca("aco", -8);
            X1Client.manda(X1.ARENA_GO, onde);
        }
    }

    void volta() {
        if (rolando() || x.rasgando()) {
            return;
        }
        if (lista >= 0) {
            lista = -1;
        } else if (x.tela == Tela.ARENA_T && dono()) {
            X1Client.manda(X1.UNDO, "", "0", "");
        } else if (x.tela == Tela.TIMES && dono() && !X1Client.emprestado) {
            // back to the modes; the teams are undone
            x.troca(Tela.MODOS, null);
            X1Client.manda(X1.QUIT);
        } else if (x.tela != Tela.VS_T || X1Client.fase == X1.LOAD && x.te >= ESPERA && X1Client.desde(X1Client.faseAt) > 10_000) {
            x.sair();
        }
    }

    void anda(int dx, int dy) {
        if (rolando() || x.rasgando()) {
            return;
        }
        if (x.tela == Tela.MODOS) {
            List<Fatia> l = fatias();
            int j = dx > 0 ? -1 : l.size();
            for (int k = 0; k < l.size(); k++) {
                if (x.hv(l.get(k).id)) {
                    j = k;
                }
            }
            x.hov = l.get(Math.floorMod(j + dx, l.size())).id;
            toca("passa", -14);
        } else if (x.tela == Tela.ARENA_T && dono()) {
            Casa c = null, m = null;
            for (Casa o : grade) {
                if (x.hv(o.i == ALE ? "arena:" : "arena:" + f(o.i).id())) {
                    c = o;
                }
            }
            for (Casa o : grade) {
                if (c == null && o.i == arena) {
                    c = o;
                }
            }
            float md = 1e9f;
            for (Casa o : grade) {
                float X = c == null ? 0 : o.x + o.w / 2 - c.x - c.w / 2, Y = c == null ? 0 : o.r - c.r;
                if (o != c && (dx != 0 ? Y == 0 && X * dx > 0 : Y * dy > 0) && Math.abs(X) + Math.abs(Y) * 400 < md) {
                    md = Math.abs(X) + Math.abs(Y) * 400;
                    m = o;
                }
            }
            if (m != null) {
                x.hov = m.i == ALE ? "arena:" : "arena:" + f(m.i).id();
                if (m.i != ALE) {
                    aponta(m.i);
                } else {
                    toca("passa", -14);
                }
            }
        } else if (x.tela == Tela.TIMES && minha(foco)) {
            int i = sel[foco], subs = X1Arte.fichas().size() - divs;
            boolean em = i < divs;
            x.hov = null;
            clicaAlma(dy != 0 ? em && dy > 0 ? divs + Math.min(subs - 1, Math.round((i * 36 + 14) / 24f)) : !em && dy < 0 ? Math.min(divs - 1, Math.round((i - divs) * 24 / 36f)) : i
                    : em ? Math.floorMod(i + dx, divs) : divs + Math.floorMod(i - divs + dx, subs));
        }
    }

    // True: the key was for the teams.
    boolean tecla(int k) {
        switch (k) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE ->
                x.aperta(switch (x.tela) {
                    case MODOS -> x.hov;
                    case TIMES -> "pronto";
                    case ARENA_T -> x.hv("arena:") ? "arena:" : "lutar";
                    case FIM_T -> x.te > 900 ? "revanche" : null;
                    default -> null;
                });
            case GLFW.GLFW_KEY_R -> {
                if (x.tela == Tela.TIMES) {
                    clicaAlma(ALE);
                }
            }
            case GLFW.GLFW_KEY_TAB -> {
                if (x.tela == Tela.TIMES) {
                    foca((foco + 1) % vagas());
                    toca("passa", -14);
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    // ---------------------------------------------------------------- the fight itself

    static void register() {
        // out of the round: a click goes on to the next mate
        NeoForge.EVENT_BUS.addListener((InputEvent.MouseButton.Pre e) -> {
            if (e.getAction() == GLFW.GLFW_PRESS && e.getButton() == 0 && Minecraft.getInstance().screen == null && X1Client.assistindo()) {
                e.setCanceled(true);
                X1Client.manda(X1.WATCH);
            }
        });
        // who is a mate and who is not, over everyone's head
        NeoForge.EVENT_BUS.addListener((RenderNameTagEvent e) -> {
            if (X1Client.tam < 2 || !X1Client.barras()) {
                return;
            }
            for (int k = 0; k < vagas(); k++) {
                if (X1Client.id[k] == e.getEntity().getId() && k != X1Client.eu) {
                    e.setCanRender(X1Client.caiu[k] ? TriState.FALSE : TriState.TRUE);
                    e.setContent(Component.literal(nome(k)).withColor(JOG[lado(k)]));
                }
            }
        });
    }

    // The bars: this player's (or the first one's) big on top, the others' smaller underneath; whoever is out goes dark.
    static void barras(X1Arte a, float e) {
        for (int n = 0; n < 2; n++) {
            int[] t = fila(n);
            int l = n == 1 ? -1 : 1;
            for (int j = 0; j < t.length; j++) {
                int k = t[j];
                Ficha s = alma(k);
                boolean fora = X1Client.caiu[k] || X1Client.VIDA[k] <= 0;
                float pe = X1Client.FANTASMA[k] > X1Client.VIDA[k] + .004f && !fora ? sen(a.t / 16) * 1.5f : 0;
                if (j == 0) {
                    float W = 236 - a.lado, x0 = n == 1 ? GW - 52 - W - a.lado : 52 + a.lado, y = 16 + a.fora - (1 - e) * 90, hx = n == 1 ? GW - 48 - a.lado : 8 + a.lado;
                    a.p.caixa(TINTA, hx - 2, y - 6, 44, 44);
                    a.p.caixa(fora ? 0x3C3236 : s.r()[4], hx, y - 4, 40, 40);
                    a.cabeca(s.pele(), hx + 4 + pe, y, 32, fora ? .35f : 1);
                    barra(a, n, x0, W, y, 12, k, s.r());
                    String nm = a.p.cabeLinha(s.nome(), W - 62, 4, false);
                    float w = a.p.larg(nm, 4, false) + 16;
                    a.placa(n == 1 ? x0 + W - w + 2 : x0 - 2, y + 17, w, 14, TINTA, 1, -.3f);
                    a.esc(nm, n == 1 ? x0 + W - 6 : x0 + 4, y + 20, fora ? 0x827074 : PAPEL, 4, -l, 1, false, -1);
                    if (fora) {
                        xis(a, hx + 20, y + 16, 13);
                    }
                    a.esc(quem(k), n == 1 ? hx + 42 : hx - 2, y + 41, X1Client.robo[k] ? PAPEL : JOGL[n], 3, -l, 1, false, TINTA);
                } else {
                    float W = 128, y = 68 + a.fora + (j - 1) * 24 - (1 - e) * 150, hx = n == 1 ? GW - 27 - a.lado : 8 + a.lado, x0 = n == 1 ? GW - 32 - W - a.lado : 32 + a.lado;
                    a.p.caixa(TINTA, hx - 1, y - 1, 21, 21);
                    a.p.caixa(fora ? 0x3C3236 : s.r()[4], hx, y, 19, 19);
                    a.cabeca(s.pele(), hx + 2 + pe, y + 2, 15, fora ? .35f : 1);
                    barra(a, n, x0, W, y + 11, 5, k, s.r());
                    a.esc(nome(k), n == 1 ? x0 + W - 1 : x0 + 1, y, fora ? 0x968286 : X1Client.robo[k] ? PAPEL : JOGL[n], 3, -l, 1, false, TINTA);
                    if (fora) {
                        xis(a, hx + 9.5f, y + 9.5f, 6);
                    }
                }
            }
            for (int j = 0; j < X1Client.meta; j++) {
                X1Hud.ponto(a, n == 1 ? 352 + j * 16 : 277 - j * 16, 34 + a.fora - (1 - e) * 90, X1Client.vence[n] > j);
            }
        }
        int c = X1Client.COMBO[X1Client.eu];
        if (c > 1 && X1Client.fase >= X1.FIGHT) {
            String txt = tr("golpes", c);
            float q = 1 + Math.max(0, 1 - X1Client.desde(X1Client.COMBO_AT[X1Client.eu]) / 150) * .4f, k = Math.round(5 * q), w = a.p.larg(txt, k, true) / 2;
            boolean dir = lado(X1Client.eu) == 1;
            a.titulo(txt, dir ? GW - 16 - w - a.lado : 16 + w + a.lado, 78 + a.fora + (tam() - 1) * 24, k, alma(X1Client.eu).r()[5], BRANCO, -1, 1);
        }
    }

    private static void barra(X1Arte a, int n, float x0, float W, float y, int h, int k, int[] r) {
        int l = n == 1 ? -1 : 1;
        for (int j = -2; j < h + 2; j++) {
            a.p.caixa(TINTA, x0 - 3 + l * j * .4f, y + j, W + 6, 1);
        }
        float hp = X1Client.caiu[k] ? 0 : X1Client.VIDA[k];
        for (int j = 0; j < h; j++) {
            float d = Math.round(l * j * .4f), p = j / (float) h;
            int c = hp < .28f ? sen(a.t / 70) > 0 ? VERM : 0xFF785A : p < .3f ? r[5] : p < .75f ? r[4] : r[3];
            for (int q = 0; q < 3; q++) {
                float w = W * (q == 0 ? 1 : q == 1 ? X1Client.FANTASMA[k] : hp);
                a.p.solto(q == 0 ? hp > 0 ? 0x46282C : 0x2C2426 : q == 1 ? PAPEL : c, (n == 1 ? x0 : x0 + W - w) + d, Math.round(y) + j, w, 1, 1);
            }
        }
    }

    private static void xis(X1Arte a, float x, float y, int r) {
        for (int c = 0; c < 2; c++) {
            for (int q = -r; q <= r; q++) {
                for (int d = -1; d < 2; d += 2) {
                    if (c == 0) {
                        a.p.caixa(TINTA, x + q - 2, y + q * d - 1, 4, 3);
                    } else {
                        a.p.caixa(VERM, x + q - 1, y + q * d, 2, 1);
                    }
                }
            }
        }
    }

    // Who just fell, and whom this player is watching.
    static void avisos(X1Arte a) {
        if (X1Client.fase != X1.FIGHT) {
            return;
        }
        int ult = -1;
        for (int k = 0; k < vagas(); k++) {
            if (X1Client.caiu[k] && (ult < 0 || X1Client.CAIU_AT[k] > X1Client.CAIU_AT[ult])) {
                ult = k;
            }
        }
        if (ult >= 0) {
            float t = X1Client.desde(X1Client.CAIU_AT[ult]), al = Math.min(t / 90, (1500 - t) / 220);
            if (al > 0) {
                String s = ult == X1Client.eu ? tr("voce_caiu") : tr("caiu", nome(ult));
                a.titulo(s, 320, 128, a.cabe(s, 560, Math.round(mix(12, 7, sai(t / 140))), 5), JOG[lado(ult)], JOGL[lado(ult)], PAPEL, lim(al));
            }
        }
        if (!X1Client.assistindo()) {
            return;
        }
        var cam = Minecraft.getInstance().getCameraEntity();
        int vivos = 0, em = -1;
        for (int k : time(lado(X1Client.eu))) {
            if (!X1Client.caiu[k]) {
                vivos++;
                if (cam != null && cam.getId() == X1Client.id[k]) {
                    em = k;
                }
            }
        }
        if (em < 0) {
            return;
        }
        String t = tr("assistindo", nome(em));
        float w = a.p.larg(t, 4, false) + 44, y = 326 - a.fora;
        a.placa(318 - w / 2, y, w, 20, TINTA);
        a.cabeca(alma(em).pele(), 328 - w / 2, y + 3, 14, 1);
        a.esc(t, 350 - w / 2, y + 6, JOGL[lado(em)], 4, -1, 1, false, -1);
        if (vivos > 1) {
            a.esc(tr("clique_troca"), 320, y + 23, PAPEL, 3, 0, 1, false, TINTA);
        }
    }
}
