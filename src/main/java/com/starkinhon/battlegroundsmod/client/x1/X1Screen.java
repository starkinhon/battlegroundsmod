// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.CINZA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.JOG;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.JOGL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.OURO;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.VERDE;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.corte;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.entra;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.tr;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.vai;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.starkinhon.battlegroundsmod.challenge.X1;
import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.x1.X1Arte.Ficha;
import com.starkinhon.battlegroundsmod.client.x1.X1Arte.Modo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

// The menu of the Modo X1 (preview x1.js, approved by Stark 2026-12-28 with one side at a time: "Escolha P1", "Confirmar P1",
// then P2, blue and red on every screen): the souls, the arenas, the VS and the result. Against a bot everything is picked here
// and sent at once; against a friend each side picks its own and the server (challenge/X1) says what the other one has.
public final class X1Screen extends Screen {
    // JOGO = nothing of ours: the game (or the menu it was opened from) shows
    // (MODOS and the ones with a T are painted by X1Time: the choice of the mode, and the 2v2 and 3v3)
    enum Tela {
        JOGO, ESCOLHA, ARENA, VS, FIM, MODOS, TIMES, ARENA_T, VS_T, FIM_T
    }

    static final int ALE = -1;
    private static final int ALTO = -10;
    // the VS: where it waits for the arena, and where it is gone
    private static final float ESPERA = 2450, VSF = 3300;

    private record Area(String id, float x, float y, float w, float h) {
    }

    private record Hit(String id, int x, int y, int w, int h) {
    }

    private record Casa(int i, float x, float y, float w, int r) {
    }

    private final Screen atras;
    private X1Arte a;
    private final List<Area> areas = new ArrayList<>();
    // the same in the game's own grid (the test scripts read it)
    private final List<Hit> hits = new ArrayList<>();
    private final List<Casa> grade = new ArrayList<>();
    private int divs;

    Tela tela = Tela.JOGO;
    private final X1Time time = new X1Time(this);
    // ms on this screen, and since the turn to pick changed
    float te;
    private float vt = 9999;
    private boolean bot = true;
    private int eu, vez;
    private final int[] sel = new int[2];
    private final boolean[] ok = new boolean[2];
    // the soul leaving each side, and for how long
    private final int[] troca = {-1, -1};
    private final float[] trocaT = new float[2];
    private int arena;
    // against the bot: whether the moves break the arena (kept from one fight to the next)
    private static boolean quebra = true;
    // whom a random soul comes from: all of them, only the divine ones or only the SubAlmas (Stark 2026-12-28)
    private static int filtro;
    // the roulette: where it stops, for whom (2 = the arena), and where it is
    private int rolFim = -2, rolN, rolEm = -2;
    private float rolT;
    // the friend called and not here yet
    private String chamado = "";
    private boolean lista;
    private String aviso = "";
    private float avisoT = 9999;
    private float prontos = -1;
    String hov;
    private float mx = -1, my = -1;
    // the ink: ms, the screen behind it, and what happens when it covers
    private float rasgo = -1;
    private Tela rasgoTela;
    private Runnable rasgoFaz;
    private boolean rasgoOk;
    // the ink stays closed until the player is home
    private boolean segura;
    private int seguraN;
    private boolean bateuVs, sagrou;

    X1Screen(Screen atras) {
        super(Component.translatable("screen.soulsbattlegrounds.x1"));
        this.atras = atras;
        sel[0] = X1Arte.indice("gojo");
        sel[1] = X1Arte.indice("sukuna");
        arena = X1Arte.indice("madara");
    }

    // Covers the whole window by itself.
    boolean cobre() {
        return segura || !(rasgo >= 0 && rasgoOk && rasgoTela == Tela.JOGO) && (tela != Tela.JOGO || rasgo >= 0 && rasgoOk);
    }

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
    protected void init() {
        boolean nova = a == null;
        if (nova) {
            a = new X1Arte();
        }
        X1Client.ultima = this;
        a.mede();
        monta();
        if (atras != null) {
            atras.resize(minecraft, width, height);
        }
        if (nova && tela == Tela.JOGO && rasgo < 0 && atras != null) {
            troca(Tela.MODOS, null);
        }
    }

    // On a screen of the teams.
    private boolean emTime() {
        return tela == Tela.TIMES || tela == Tela.ARENA_T || tela == Tela.VS_T || tela == Tela.FIM_T;
    }

    boolean rasgando() {
        return rasgo >= 0;
    }

    // Where the ink is taking us, while it closes.
    Tela alvoDoRasgo() {
        return rasgo >= 0 && !rasgoOk ? rasgoTela : null;
    }

    // Leaving the arena: the ink stays closed until the player is home.
    void segura() {
        segura = true;
        seguraN = 0;
        troca(Tela.JOGO, null);
    }

    // The arenas in bricks, 7-8-6-8-7, with the random one (two wide) in the middle.
    private void monta() {
        List<Ficha> f = X1Arte.fichas();
        divs = (int) f.stream().filter(Ficha::divina).count();
        List<Integer> l = new ArrayList<>();
        int s = divs, d = 0;
        int[] quem = {7, 0, 8, 1, 2, 0, 1, 1, 1, 2, 1, 1, 2, 0, 8, 1, 99, 0, 99, 1};
        for (int k = 0; k < quem.length; k += 2) {
            for (int n = 0; n < quem[k]; n++) {
                if (quem[k + 1] == 2) {
                    l.add(ALE);
                } else if (quem[k + 1] == 0 && d < divs) {
                    l.add(d++);
                } else if (quem[k + 1] == 1 && s < f.size()) {
                    l.add(s++);
                }
            }
        }
        grade.clear();
        int k = 0;
        int[] filas = {7, 8, 6, 8, 7};
        for (int r = 0; r < filas.length; r++) {
            float x = 322 + (filas[r] == 8 ? 0 : 19);
            for (int j = 0; j < filas[r] && k < l.size(); j++) {
                int i = l.get(k++);
                float w = i == ALE ? 76 : 38;
                grade.add(new Casa(i, x, 62 + r * 42, w, r));
                x += w;
            }
        }
    }

    @Override
    public void removed() {
        if (a != null) {
            a.fecha();
            a = null;
        }
    }

    // ---------------------------------------------------------------- what happens

    private Ficha f(int i) {
        return X1Arte.ficha(i);
    }

    void troca(Tela para, Runnable faz) {
        if (rasgo >= 0 && !rasgoOk) {
            // two in a row (the server was quicker): the last one stays
            Runnable antes = rasgoFaz;
            rasgoTela = para;
            rasgoFaz = () -> {
                if (antes != null) {
                    antes.run();
                }
                if (faz != null) {
                    faz.run();
                }
            };
            return;
        }
        rasgo = 0;
        rasgoOk = false;
        rasgoTela = para;
        rasgoFaz = faz;
        if (a != null) {
            a.toca("leque", -7, .95f);
        }
    }

    private void escolheu(int n, int i) {
        if (sel[n] == i) {
            return;
        }
        troca[n] = sel[n];
        trocaT[n] = 0;
        sel[n] = i;
        a.toca(f(i).divina() ? "forca" : "clica", f(i).divina() ? -13 : -8);
    }

    // Side 1 has nobody yet: P1 is still picking, or the friend was only called.
    private boolean vazio(int n) {
        return bot && n == 1 && (!chamado.isEmpty() || vez == 0);
    }

    private void passo(int n) {
        vez = n;
        vt = 0;
        hov = null;
    }

    private void confirma() {
        if (rolando() || rasgo >= 0 || ok[vez] || vazio(vez)) {
            return;
        }
        ok[vez] = true;
        a.toca("aco", -10);
        if (!bot) {
            X1Client.manda(X1.CONFIRM, f(sel[eu]).id());
        } else if (vez == 0 && chamado.isEmpty()) {
            passo(1);
        } else if (ok[0] && ok[1]) {
            prontos = 0;
        }
    }

    void botDeNovo() {
        bot = true;
        eu = 0;
        chamado = "";
        lista = false;
        ok[0] = ok[1] = false;
        passo(0);
    }

    private void clicaAlma(int i) {
        if (rolando() || ok[vez] || vazio(vez)) {
            return;
        }
        if (i == ALE) {
            int q;
            do {
                q = deQuem() + ThreadLocalRandom.current().nextInt(quantos());
            } while (q == sel[vez]);
            roleta(q, vez);
            return;
        }
        escolheu(vez, i);
        if (!bot) {
            X1Client.manda(X1.PICK, f(i).id());
        }
    }

    // The souls a random one comes from: the first one and how many (the divine ones come first).
    int deQuem() {
        return filtro == 2 ? divs : 0;
    }

    int quantos() {
        return filtro == 0 ? X1Arte.fichas().size() : filtro == 1 ? divs : X1Arte.fichas().size() - divs;
    }

    private boolean rolando() {
        return rolFim >= 0;
    }

    private void roleta(int fim, int n) {
        rolFim = fim;
        rolN = n;
        rolT = 0;
        rolEm = -2;
    }

    private boolean escolheArena() {
        return bot || eu == 0;
    }

    private void apontaArena(int i) {
        if (arena != i) {
            arena = i;
            a.toca("clica", -9);
            if (!bot) {
                X1Client.manda(X1.ARENA_AT, f(i).id());
            }
        }
    }

    // "" = any
    private void vaiArena(String onde) {
        if (rolando() || rasgo >= 0 || !escolheArena()) {
            return;
        }
        a.toca("aco", -8);
        if (!bot) {
            X1Client.manda(X1.ARENA_GO, onde);
        } else if (minecraft.level == null) {
            X1Client.arcade(f(sel[0]).id(), f(sel[1]).id(), quebra ? onde : onde + X1.WHOLE);
        } else {
            X1Client.manda(X1.BOT, f(sel[0]).id(), f(sel[1]).id(), quebra ? onde : onde + X1.WHOLE);
        }
    }

    // The fight asked for from the title menu: the VS is up before the server answers.
    void espera(String p1, String p2) {
        sel[0] = X1Arte.indice(p1);
        sel[1] = X1Arte.indice(p2);
        ok[0] = ok[1] = true;
        vaiVs();
    }

    // The teams asked for from the title menu: the modes stay up until the server answers.
    void esperaTime() {
        tela = Tela.MODOS;
        te = 9000;
    }

    private void vaiVs() {
        troca(Tela.VS, () -> bateuVs = false);
    }

    void aviso(String qual, String quem) {
        if (qual.equals("enviado")) {
            chamado = quem;
            return;
        }
        chamado = "";
        if (qual.isEmpty()) {
            return;
        }
        aviso = tr("aviso_" + qual, quem);
        avisoT = 0;
        if (bot && ok[0] && !ok[1] && tela == Tela.ESCOLHA) {
            passo(1);
        }
        if (a != null) {
            a.toca("fecha", -9);
        }
    }

    // The server said how the X1 stands (X1Client.sync); antes = the step before.
    void sync(int antes) {
        if (a == null) {
            a = new X1Arte();
        }
        int fase = X1Client.fase;
        if (fase == 0) {
            if (segura || antes == 0) {
                return;     // (update() opens the ink once home)
            }
            if (emTime()) {
                if (alvoDoRasgo() != Tela.MODOS) {
                    troca(Tela.JOGO, null);
                }
                return;
            }
            if (!bot || tela == Tela.VS || tela == Tela.FIM) {
                troca(Tela.JOGO, null);
            }
            return;
        }
        if (X1Client.tam > 1) {
            time.sync(antes, a);
            return;
        }
        boolean entrou = bot && !X1Client.bot && fase == X1.SOULS;
        int antiga = sel[0];
        boolean confirmei = ok[0];
        bot = X1Client.bot;
        eu = X1Client.eu;
        for (int n = 0; n < 2; n++) {
            int i = X1Arte.indice(X1Client.alma[n]);
            if (!bot && n == eu && !entrou && fase == X1.SOULS && !X1Client.ok[n]) {
                continue;       // my own side is ahead of the server
            }
            if (tela == Tela.ESCOLHA && !entrou) {
                escolheu(n, i);
            } else {
                sel[n] = i;
            }
        }
        switch (fase) {
            case X1.SOULS -> {
                chamado = "";
                lista = false;
                if (entrou) {
                    vez = eu;
                    vt = 0;
                    a.toca("liga", -6);
                    if (eu == 0 && tela == Tela.ESCOLHA) {
                        // what I had already picked, waiting for them
                        sel[0] = antiga;
                        X1Client.manda(confirmei ? X1.CONFIRM : X1.PICK, f(antiga).id());
                    }
                }
                for (int n = 0; n < 2; n++) {
                    if (X1Client.ok[n] && !ok[n] && n != eu) {
                        a.toca("aco", -12);
                    }
                    ok[n] = X1Client.ok[n] || entrou && n == 0 && eu == 0 && confirmei && tela == Tela.ESCOLHA;
                }
                if (tela != Tela.ESCOLHA) {
                    troca(Tela.ESCOLHA, () -> passo(eu));
                }
            }
            case X1.ARENA -> {
                ok[0] = ok[1] = true;
                if (tela == Tela.ESCOLHA && antes == X1.SOULS) {
                    prontos = 0;
                } else if (tela != Tela.ARENA && prontos < 0) {
                    troca(Tela.ARENA, null);
                } else if (eu != 0) {
                    arena = X1Arte.indice(X1Client.arena);
                }
            }
            case X1.LOAD -> {
                if (antes == X1.LOAD && (tela == Tela.VS || rolando() || rasgo >= 0)) {
                    return;
                }
                int i = X1Arte.indice(X1Client.arena);
                if (X1Client.sorteio && tela == Tela.ARENA && rasgo < 0) {
                    roleta(i, 2);
                } else {
                    arena = i;
                    if (tela != Tela.VS && (rasgo < 0 || rasgoTela != Tela.VS)) {
                        vaiVs();
                    }
                }
            }
            case X1.CHANGE -> {
                // a rematch: straight to the VS while the arena mends
                if (tela == Tela.FIM) {
                    vaiVs();
                }
            }
            case X1.END -> {
                arena = X1Arte.indice(X1Client.arena);
                if (tela != Tela.FIM && (rasgo < 0 || rasgoTela != Tela.FIM)) {
                    if (antes != X1.END) {
                        troca(Tela.FIM, () -> sagrou = false);
                    } else if (tela == Tela.JOGO) {
                        tela = Tela.FIM;
                        te = 9000;
                    }
                }
            }
            case X1.LEAVING -> {
                if (X1Client.emprestado) {
                    segura = true;
                    seguraN = 0;
                    troca(Tela.JOGO, null);
                }
            }
            default -> {
                if (tela != Tela.VS && rasgo < 0) {
                    troca(Tela.JOGO, null);
                }
            }
        }
    }

    // ---------------------------------------------------------------- clock

    private float tempo(float de, float dura) {
        return (te - de) / dura;
    }

    @Override
    public void tick() {
        if (segura && rasgoOk && X1Client.fase == 0) {
            seguraN++;
            if (X1Client.emArcade() || X1Client.chegou(seguraN)) {
                segura = false;
                if (X1Client.emArcade()) {
                    X1Client.sairArcade();
                }
            }
        }
    }

    private void anda(float d) {
        if (rasgo < 0 || rasgoOk) {
            vt += d;
            te += d;
        }
        avisoT += d;
        if (rasgo >= 0) {
            rasgo += d;
            if (!rasgoOk && rasgo >= 260) {
                rasgoOk = true;
                if (rasgoFaz != null) {
                    rasgoFaz.run();
                }
                tela = rasgoTela;
                te = 0;
                hov = null;
                mx = -1;
            }
            if (segura && rasgoOk) {
                rasgo = 260;
            }
            if (rasgo >= 520) {
                rasgo = -1;
                if (tela == Tela.JOGO) {
                    X1Client.ultima = null;
                    if (X1Client.emArcade() && X1Client.fase == 0) {
                        X1Client.sairArcade();
                        return;
                    }
                    minecraft.setScreen(minecraft.level == null ? atras : null);
                    return;
                }
            }
        }
        for (int n = 0; n < 2; n++) {
            if (troca[n] >= 0 && (trocaT[n] += d) > 430) {
                troca[n] = -1;
            }
        }
        if (prontos >= 0 && (prontos += d) > 600) {
            prontos = -1;
            if (ok[0] && ok[1] && tela == Tela.ESCOLHA) {
                troca(Tela.ARENA, null);
            }
        }
        if (rolando()) {
            rolT += d;
            // only through the souls it can stop at (an arena: all), more turns when they are few
            int de = rolN == 2 ? 0 : deQuem(), n = rolN == 2 ? X1Arte.fichas().size() : quantos();
            int v = (int) (sai(rolT / 1600) * n * (n < 20 ? 4 : 2) + .001f), em = de + Math.floorMod(rolFim - de + v, n);
            if (em != rolEm) {
                rolEm = em;
                a.toca("passa", -16, 1 + lim(rolT / 1600) * .3f);
            }
            if (rolT > 1900) {
                int fim = rolFim, quem = rolN;
                rolFim = -2;
                if (quem == 2) {
                    arena = fim;
                    vaiVs();
                } else {
                    escolheu(quem, fim);
                    if (!bot) {
                        X1Client.manda(X1.PICK, f(fim).id());
                    }
                }
            }
        }
        if (emTime() || tela == Tela.MODOS) {
            time.anda(d, a);
            if (tela == Tela.VS_T && te >= X1Time.VSF && rasgo < 0) {
                X1Client.ultima = null;
                minecraft.setScreen(null);
                return;
            }
        }
        if (tela == Tela.VS) {
            boolean solto = X1Client.fase >= X1.ROUND && X1Client.fase <= X1.KO;
            if (te > ESPERA && !solto) {
                te = ESPERA;
                vt = Math.max(0, vt);
            }
            if (te > 560 && !bateuVs) {
                bateuVs = true;
                a.toca("forcadv", -4);
                a.toca("aco", -8, .9f);
            }
            if (te >= VSF && rasgo < 0) {
                X1Client.ultima = null;
                minecraft.setScreen(null);
                return;
            }
        }
        if (tela == Tela.FIM && !sagrou) {
            sagrou = true;
            a.toca("sagrado", -6);
        }
    }

    // ---------------------------------------------------------------- frame

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        if (a == null) {
            return;
        }
        a.mede();
        float d = a.anda();
        anda(d);
        if (minecraft.screen != this || a == null) {
            return;
        }
        if (tela == Tela.JOGO && atras != null) {
            atras.render(g, -1, -1, partial);
        }
        float nx = a.mouseX(), ny = a.mouseY();
        if (nx != mx || ny != my) {
            mx = nx;
            my = ny;
            String h = acha(nx, ny);
            if (h != null && !h.equals(hov) && !h.startsWith("tec")) {
                a.toca("passa", -17);
            }
            hov = h;
        }
        areas.clear();
        a.comeca(g);
        try {
            if (minecraft.level == null && tela == Tela.VS) {
                a.cobre(TINTA, 1);
            }
            switch (tela) {
                case ESCOLHA -> escolha();
                case ARENA -> arenas();
                case VS -> vs();
                case FIM -> fim();
                case MODOS, TIMES, ARENA_T, VS_T, FIM_T -> time.pinta(a);
                default -> {
                }
            }
            if (avisoT < 3600 && !aviso.isEmpty() && (tela == Tela.ESCOLHA || tela == Tela.ARENA || tela == Tela.TIMES || tela == Tela.ARENA_T || tela == Tela.MODOS)) {
                float e = passa(avisoT / 260, 1.6f) * lim((3600 - avisoT) / 200), w = a.p.larg(aviso, 4, false) + 28;
                a.placa(320 - w / 2 - 4, 26 - (1 - e) * 60, w, 18, PAPEL);
                a.esc(aviso, 320, 31 - (1 - e) * 60, TINTA, 4, 0, 1, false, -1);
            }
            if (rasgo >= 0) {
                a.rasgo(rasgo / 520);
            }
        } finally {
            a.termina(g);
        }
        float k = (float) (a.p.S / minecraft.getWindow().getGuiScale());
        hits.clear();
        for (Area q : areas) {
            hits.add(new Hit(q.id, Math.round((q.x + a.OX) * k), Math.round((q.y + a.OY) * k), Math.round(q.w * k), Math.round(q.h * k)));
        }
    }

    void alvo(String id, float x, float y, float w, float h) {
        areas.add(new Area(id, x, y, w, h));
    }

    private String acha(float x, float y) {
        for (int i = areas.size() - 1; i >= 0; i--) {
            Area q = areas.get(i);
            if (x >= q.x && x < q.x + q.w && y >= q.y && y < q.y + q.h) {
                return q.id;
            }
        }
        return null;
    }

    boolean hv(String id) {
        return id.equals(hov);
    }

    private String nomeDe(int n) {
        return n == eu ? tr("voce") : bot ? tr("bot") : X1Client.nome[n];
    }

    // "..." that counts
    String pontos(String s) {
        return s + ".".repeat(1 + (int) (a.t / 380) % 3);
    }

    // ---------------------------------------------------------------- the souls

    private void escolha() {
        float ab = 1 - sai(tempo(0, 420)), vq = vai(vt / 260);
        int[] de = {troca[0], troca[1]};
        float[] fr = {sai(trocaT[0] / 330), sai(trocaT[1] / 330)};
        a.cobre(TINTA, 1);
        a.campos(sel, de, fr, ab, 0);
        // only the side that is picking stays lit
        if (ab < .02f) {
            for (int n = 0; n < 2; n++) {
                float alvo = vazio(n) ? .93f : bot && n != vez ? .42f : 0, era = bot && n == vez && vt < 260 ? n == 1 ? .93f : .42f : 0;
                a.apaga(n, mix(era, alvo, vq));
            }
        }
        for (int n = 0; n < 2; n++) {
            int l = n == 1 ? 1 : -1, i = sel[n], lado = n;
            float p = passa(tempo(140, 380), 1.2f), z = 4.7f * (1 - a.fora / 165f), y = 244 + ALTO - a.fora, x = (n == 1 ? 456 : 184) + l * (1 - p) * 230, yaw = n == 1 ? -24 : 24, tt = trocaT[n];
            if (vazio(n)) {
                a.ninguem(X1Menu.pele(chamado), X1Menu.fina(chamado), n, x, y, z, yaw);
                continue;
            }
            int velho = troca[n];
            float bt = velho >= 0 ? tt - 80 : bot && n == 1 ? vt : 9999;
            a.lado(n, () -> {
                if (velho >= 0 && tt < 170) {
                    a.parado(velho, lado, x + l * sai(tt / 170) * 50, y + desce(velho, z), z, yaw, new Modo().a(1 - tt / 170).tinta(.6f));
                }
                if (velho < 0 || tt > 80) {
                    float e = velho >= 0 ? passa((tt - 80) / 300, 1.6f) : 1;
                    a.parado(i, lado, x + l * (1 - e) * 110, y + desce(i, z), z, yaw, new Modo().tinta(velho >= 0 ? Math.max(0, 1 - (tt - 80) / 220) : 0).bt(bt));
                }
            });
        }
        for (int n = 0; n < 2; n++) {
            cabecalho(n, ab);
        }
        convidar();
        elenco();
        if (lista) {
            gente();
        }
        voltarB(296);
    }

    // Pain floats, and his head went under "Escolha P1": here he floats lower.
    private float desce(int i, float z) {
        return f(i).id().equals("pain") ? 4.6f * z : 0;
    }

    private void cabecalho(int n, float ab) {
        int l = n == 1 ? 1 : -1, J = JOG[n];
        boolean nada = vazio(n), dela = n == vez && !ok[n] && !nada;
        Ficha s = f(sel[n]);
        float cx = n == 1 ? 456 : 184, tt = trocaT[n];
        boolean tr = troca[n] >= 0;
        String quem = n == 1 && !chamado.isEmpty() ? chamado : nomeDe(n), pn = "P" + (n + 1);
        float hx = n == 1 ? GW - 8 - a.lado : 8 + a.lado, cima = 3 + a.fora, lp = a.p.larg(pn, 6, true), w = lp + a.p.larg(quem, 4, false) + 26, px = n == 1 ? hx - w - 6 : hx - 4;
        a.placa(px, cima, w, 22, nada ? 0x463A3E : J);
        a.esc(pn, px + 11, cima + 4, BRANCO, 6, -1, 1, true, TINTA);
        a.esc(quem, px + 17 + lp, cima + 6, BRANCO, 4, -1, 1, false, TINTA);
        // the step, over the fighter
        if (dela) {
            float k = Math.round(7 * Mth.clamp(passa((vt - 60) / 260, 2), 0, 1.25f));
            if (vt > 60 && k > 1 && ab < .5f) {
                a.titulo(tr("escolha", n + 1), cx, cima + 36, k, J, JOGL[n], PAPEL, 1);
            }
        } else if (nada) {
            a.titulo("?", cx, 140 - a.fora / 2f, 16, 0x78646A, 0xA08C92, -1, 1);
            String base = chamado.isEmpty() ? tr("primeiro") : tr("esperando", chamado);
            a.esc(chamado.isEmpty() ? base : pontos(base), cx - a.p.larg(base + (chamado.isEmpty() ? "" : "..."), 5, false) / 2, 196 - a.fora / 2f, 0xD6C4BE, 5, -1, 1, false, TINTA);
        }
        if (nada) {
            return;
        }
        // the techniques
        int j = 0;
        for (Alma.Skill k : s.alma().skills()) {
            if (k.n() >= 5 || j >= 5) {
                continue;
            }
            float e = tr ? sai((tt - 90 - j * 30) / 200) : sai(tempo(260 + j * 34, 220));
            if (e > 0) {
                float x = (n == 1 ? GW - 38 - a.lado : 12 + a.lado) + l * (1 - e) * 60, y = 36 + a.fora + j * (31 - a.fora / 4f);
                String id = "tec:" + n + "_" + j, tecla = "ZXCVB".substring(k.n(), k.n() + 1);
                boolean h = hv(id);
                a.p.caixa(h ? PAPEL : TINTA, x - 2, y - 1, 30, 28);
                a.p.caixa(h ? PAPEL : TINTA, x - 1, y - 2, 28, 30);
                if (k.icone() != null) {
                    a.p.imagem(k.icone(), x, y, 26, 26, 1);
                } else {
                    // no icon of its own yet: the key, on the soul's color
                    a.p.caixa(s.r()[3], x, y, 26, 26);
                    a.esc(tecla, x + 13.5f, y + 7, s.r()[5], 5, 0, 1, true, TINTA);
                }
                float tx = n == 1 ? x - 7 : x + 24;
                if (k.icone() != null) {
                    a.p.caixa(TINTA, tx, y + 16, 9, 11);
                    a.esc(tecla, tx + 2, y + 18, PAPEL);
                }
                alvo(id, x - 2, y - 2, 30, 30);
                if (h) {
                    float W = a.p.larg(k.nome(), 4, false) + 18, X = n == 1 ? x - 14 - W : x + 40;
                    a.placa(X, y + 4, W, 18, PAPEL);
                    a.esc(k.nome(), X + 11, y + 8.6f, TINTA, 4, -1, 1, false, -1);
                }
            }
            j++;
        }
        // the name
        float e = tr ? sai((tt - 60) / 240) : sai(tempo(300, 260)), k = a.cabe(s.nome(), 214, 6, 4), W = a.p.larg(s.nome(), k, true) + 24, h = k * 3 + 5;
        float x = (n == 1 ? GW + 2 - W : -6) + l * (1 - e) * (W + 12), y = 226 + ALTO - a.fora;
        a.placa(x + l * 3, y + 2, W, h, s.r()[4]);
        a.placa(x, y, W, h, TINTA);
        a.esc(s.nome(), x + (n == 1 ? 12 : 17), y + h / 2 - k * 1.3f, PAPEL, k, -1, 1, true, -1);
        if (ok[n]) {
            String t = tr("pronto");
            float q = a.p.larg(t, 7, true) + 24, x2 = n == 1 ? GW - q - 18 : 10;
            a.placa(x2 - 2, y - 26, q + 3, 26, TINTA);
            a.placa(x2, y - 28, q, 25, OURO);
            a.esc(t, x2 + 14, y - 25, TINTA, 7, -1, 1, true, -1);
        } else if (!dela) {
            String t = tr("escolhendo");
            float q = a.p.larg(t + "...", 4, false) + 18, x2 = n == 1 ? GW - q - 10 : 10;
            a.placa(x2, y - 20, q, 16, TINTA);
            a.esc(pontos(t), x2 + 10, y - 16, PAPEL, 4, -1, 1, false, -1);
        }
    }

    // P2: the bot, or a friend called from here.
    private void convidar() {
        if (minecraft.level == null || !bot || ok[0] && ok[1] || X1Client.emprestado) {
            return;
        }
        if (!chamado.isEmpty()) {
            String t = tr("cancelar");
            float w = a.p.larg(t) + 22;
            a.placa(424, 220, w, 17, hv("cancela") ? PAPEL : CINZA);
            a.esc(t, 427 + w / 2, 225, hv("cancela") ? TINTA : PAPEL, 3, 0, 1, false, -1);
            alvo("cancela", 424, 220, w + 6, 17);
            return;
        }
        String t = tr("convidar");
        float w = a.p.larg(t, 4, false) + 40, x = GW - 10 - w - a.p.larg("P2", 6, true) - a.p.larg(nomeDe(1), 4, false) - 44 - a.lado, y = 3 + a.fora;
        a.placa(x + 2, y + 2, w, 22, TINTA);
        a.placa(x, y, w, 22, hv("convidar") ? PAPEL : mist(VERDE, BRANCO, Math.max(0, sen(a.t / 300)) * .25f));
        a.p.caixa(TINTA, x + 16, y + 10, 10, 3);
        a.p.caixa(TINTA, x + 20, y + 6, 3, 10);
        a.esc(t, x + 31, y + 6, TINTA, 4, -1, 1, false, -1);
        alvo("convidar", x, y, w + 6, 22);
    }

    List<String> mundo() {
        var c = minecraft.getConnection();
        if (c == null || minecraft.player == null) {
            return List.of();
        }
        String meu = minecraft.player.getGameProfile().getName();
        return c.getOnlinePlayers().stream().map(i -> i.getProfile().getName()).filter(n -> !n.equals(meu)).sorted(String.CASE_INSENSITIVE_ORDER).limit(9).toList();
    }

    private void gente() {
        List<String> l = mundo();
        float x = 404, y = 31 + a.fora, h = 22;
        if (l.isEmpty()) {
            List<String> t = a.p.quebra(tr("ninguem"), 180, 3, false);
            a.p.caixa(TINTA, x - 23, y - 3, 206, t.size() * 11 + 18);
            a.p.caixa(PAPEL, x - 20, y, 200, t.size() * 11 + 12);
            for (int i = 0; i < t.size(); i++) {
                a.esc(t.get(i), x - 10, y + 7 + i * 11, TINTA);
            }
            return;
        }
        a.p.caixa(TINTA, x - 3, y - 3, 166, l.size() * h + 22);
        a.p.caixa(PAPEL, x, y, 160, l.size() * h + 16);
        a.esc(tr("no_mundo"), x + 8, y + 5, 0x78645C);
        for (int i = 0; i < l.size(); i++) {
            String n = l.get(i), id = "gente:" + n;
            float Y = y + 15 + i * h;
            boolean on = hv(id);
            if (on) {
                a.p.caixa(VERDE, x, Y, 160, h - 1);
            }
            a.cabeca(X1Menu.pele(n), x + 8, Y + 2.5f, 16, 1);
            String c = tr("chamar");
            a.esc(a.p.cabeLinha(n, 112 - a.p.larg(c), 4, false), x + 32, Y + 6, TINTA, 4, -1, 1, false, -1);
            a.esc(c, x + 152, Y + 7, on ? TINTA : 0x78645C, 3, 1, 1, false, -1);
            alvo(id, x, Y, 160, h);
        }
    }

    // Everybody: the divine ones on top and bigger, the SubAlmas under, all on the screen.
    private void elenco() {
        float e = sai(tempo(220, 360)), yb = 256 + ALTO - a.fora + (1 - e) * 120;
        pano(yb);
        a.esc(tr("divinas"), 10, yb + 19, OURO);
        a.esc(tr("subalmas"), 10, yb + 53, PAPEL);
        for (int j = 0; j < divs; j++) {
            cela(j, 66 + j * 36, yb + 12, 28, j);
        }
        cela(ALE, 66 + divs * 36 + 6, yb + 26, 36, divs);
        for (int j = 0; j < X1Arte.fichas().size() - divs; j++) {
            cela(divs + j, 66 + j * 24, yb + 52, 18, j * .7f);
        }
        filtro(66 + divs * 36 + 24, yb + 71, e);
        // Confirm: under them, on the side and in the color of whoever is picking
        float cx = vez == 1 ? 456 : 184, ox = vez == 1 ? 184 : 456;
        String h = hov != null && hov.startsWith("alma:") ? hov.substring(5) : null;
        if (h != null && !ok[vez]) {
            a.esc(h.isEmpty() ? tr("sortear") : f(X1Arte.indice(h)).nome(), ox, yb + 85, PAPEL, 4, 0, e, false, -1);
        } else {
            a.esc(tr("tier"), ox, yb + 86, 0xBEAC9E, 3, 0, e, false, -1);
        }
        if (!ok[vez] && !vazio(vez)) {
            float p = passa(Math.min(tempo(520, 260), (vt - 120) / 260), 2.2f), k = 7;
            String t = tr("confirmar", vez + 1);
            boolean on = hv("pronto"), rola = rolando();
            float w = (a.p.larg(t, k, true) + 36) * Mth.clamp(p, 0, 1.1f), x = cx - w / 2 - 4, y = yb + 78, pu = rola ? 0 : Math.max(0, sen(a.t / 280)) * .3f;
            if (p > 0) {
                a.placa(x - 2, y + 3, w, 26, PAPEL);
                a.placa(x - (on ? 2 : 0), y - (on ? 1 : 0), w, 26, rola ? CINZA : on ? PAPEL : mist(JOG[vez], BRANCO, pu));
                if (p > .7f) {
                    a.esc(t, cx + 1 - (on ? 2 : 0), y + 7 - (on ? 1 : 0), on ? TINTA : BRANCO, k, 0, 1, true, on ? -1 : TINTA);
                }
                if (!rola) {
                    alvo("pronto", x - 3, y - 3, w + 14, 32);
                }
            }
        } else if (ok[eu] && !bot && !ok[1 - eu]) {
            a.esc(tr("esperando", nomeDe(1 - eu)), cx, yb + 85, PAPEL, 4, 0, 1, false, -1);
        }
    }

    // The ink the souls stand on.
    void pano(float yb) {
        for (int y = 0; y < a.y1 - yb; y++) {
            int d = Math.round(Palco.hash(y >> 1, 3, 3) * 5 + (y < 4 ? (4 - y) * 3 : 0));
            a.p.caixa(TINTA, a.x0 < 0 ? a.x0 : d, yb + y, a.x0 < 0 ? a.x1 - a.x0 : GW - d * 2, 1);
        }
    }

    // The small button under the random soul: from everybody, only the divine ones, only the SubAlmas.
    void filtro(float cx, float y, float e) {
        if (e < .9f) {
            return;
        }
        String t = tr(filtro == 0 ? "filtro_todas" : filtro == 1 ? "filtro_divinas" : "filtro_subalmas");
        boolean on = hv("filtro");
        float w = a.p.larg(t) + 14, x = Math.min(cx - w / 2, GW - a.lado - w - 6);
        a.placa(x, y, w, 12, on ? PAPEL : filtro == 0 ? CINZA : OURO);
        a.esc(t, x + w / 2 + 2, y + 2.5f, on || filtro != 0 ? TINTA : PAPEL, 3, 0, 1, false, -1);
        alvo("filtro", x, y - 2, w + 5, 16);
    }

    private void cela(int i, float x, float y, float s, float j) {
        float al = lim(tempo(320 + j * 12, 200) * 3);
        if (al <= 0) {
            return;
        }
        boolean m0 = i != ALE && sel[0] == i && !vazio(0), m1 = i != ALE && sel[1] == i && !vazio(1);
        String id = i == ALE ? "alma:" : "alma:" + f(i).id();
        boolean on = hv(id) || rolando() && rolEm == i && rolN != 2;
        float up = (m0 || m1 ? 4 : 0) + (on ? 2 : 0), Y = y - up + (1 - passa(tempo(320 + j * 12, 240), 2)) * 26;
        if (i == ALE) {
            a.p.caixa(on ? PAPEL : OURO, x - 1, Y - 1, s + 2, s + 2);
            a.esc("?", x + s / 2 + .6f, Y + s / 2 - 7, TINTA, 6, 0, 1, true, -1);
            alvo(id, x - 3, y - 6, s + 6, s + 10);
            return;
        }
        Ficha q = f(i);
        if (m0 || m1 || on) {
            int n = (vez == 0 ? m0 : m1) ? vez : m0 ? 0 : 1;
            a.p.caixa(on ? PAPEL : JOG[n], x - 3, Y - 3, s + 6, s + 6 + up);
        } else {
            a.p.caixa(q.r()[2], x - 1, Y - 1, s + 2, s + 2);
        }
        a.cabeca(q.pele(), x, Y, s, al);
        for (int n = 0; n < 2; n++) {
            if (n == 0 ? m0 : m1) {
                float w = 15, X = m0 && m1 ? n == 1 ? x + s - w + 5 : x - 5 : x + s / 2 - w / 2;
                a.p.caixa(TINTA, X - 1, Y - 14, w + 2, 12);
                a.p.caixa(JOG[n], X, Y - 13, w, 10);
                a.esc("P" + (n + 1), X + 2.6f, Y - 11.4f, BRANCO);
            }
        }
        alvo(id, x - 3, y - 6, s + 6, s + 10);
    }

    void voltarB(float x) {
        String t = tr("voltar");
        float w = Math.max(56, a.p.larg(t) + 24);
        boolean on = hv("voltar");
        float X = x == 296 ? 324 - w / 2 : x + a.lado, y = 3 + a.fora;
        a.placa(X - 2, y, w, 16, on ? PAPEL : TINTA);
        a.esc(t, X + w / 2, y + 4.5f, on ? TINTA : PAPEL, 3, 0, 1, false, -1);
        alvo("voltar", X - 2, y, w + 4, 16);
    }

    // ---------------------------------------------------------------- the arenas

    private void arenas() {
        boolean rola = rolando();
        int at = rola && rolEm >= 0 ? rolEm : arena;
        Ficha s = f(at);
        float e = sai(tempo(80, 460)), fl = sen(a.t / 900) * 3, y0 = 196 + fl + (1 - e) * 160;
        a.ceu(at, -127);
        a.p.caixa(s.r()[1], GW - 128, a.y0, a.x1 - GW + 129, a.y1 - a.y0);
        a.ilha(at, 158, y0, .4f, false);
        a.ilha(at, 158, y0, .4f, true);
        if (!rola) {
            for (int n = 0; n < 2; n++) {
                a.parado(sel[n], n, 158 + (n == 1 ? 22 : -22), y0, 1.15f, n == 1 ? -52 : 52, new Modo().semFx());
            }
        }
        for (int y = a.y0; y < a.y1; y++) {
            float x = Math.round(306 + dente(y, 5) + (180 - y) * .03f + (1 - e) * 340);
            a.p.caixa(TINTA, x, y, a.x1 - x, 1);
        }
        float k = a.cabe(s.lugar(), 270, 6, 4), w = a.p.larg(s.lugar(), k, true) + 26, h = k * 3 + 6;
        a.placa(-5, 30 + a.fora, w, h, s.r()[4]);
        a.placa(-8, 28 + a.fora, w, h, TINTA);
        a.esc(s.lugar(), 9 + a.lado, 28 + a.fora + h / 2 - k * 1.3f, PAPEL, k, -1, 1, true, -1);
        a.esc(escolheArena() ? tr("arena") : tr("arena_dele", nomeDe(0)), 474, 20 + a.fora / 2f, PAPEL, 5, 0, e, true, -1);
        Casa sob = null;
        for (int j = 0; j < grade.size(); j++) {
            Casa c = grade.get(j);
            float q = tempo(200 + (c.r * 3 + j % 8) * 14, 260);
            if (q <= 0) {
                continue;
            }
            String id = c.i == ALE ? "arena:" : "arena:" + f(c.i).id();
            boolean on = hv(id) || rola && rolEm == c.i, sel = c.i == arena && !rola;
            float y = c.y + (1 - passa(q, 1.6f)) * 50;
            if (hv(id)) {
                sob = c;
            }
            if (c.i == ALE) {
                int cor = hv(id) ? PAPEL : OURO;
                a.p.caixa(cor, c.x + 2, y + 2, 72, 36);
                a.p.caixa(TINTA, c.x + 4, y + 4, 68, 32);
                a.p.caixa(cor, c.x + 6, y + 6, 64, 28);
                a.esc("?", c.x + 38, y + 8 + sen(a.t / 260) * .6f, TINTA, 5, 0, 1, true, -1);
                a.esc(tr("aleatoria"), c.x + 38, y + 24, TINTA, 3, 0, 1, false, -1);
            } else {
                int[] r = f(c.i).r();
                boolean viva = on || sel;
                a.p.caixa(viva ? PAPEL : r[3], c.x + 1, y + 1, 36, 38);
                a.p.caixa(viva ? r[4] : r[2], c.x + 3, y + 3, 32, 34);
                float z = viva ? 1.16f : 1;
                a.mini(c.i, c.x + 19, y + 21 - (viva ? 2 : 0), 36 * z, 32 * z);
            }
            if (escolheArena()) {
                alvo(id, c.x, c.y, c.w, 42);
            }
        }
        if (sob != null) {
            a.esc(sob.i == ALE ? tr("deixa") : f(sob.i).lugar(), 474, 282, PAPEL, 4, 0, 1, false, -1);
        }
        if (!rola && escolheArena()) {
            boolean on = hv("lutar");
            String t = tr("lutar");
            float p = passa(tempo(620, 260), 2), W = Math.max(184, a.p.larg(t, 7, true) + 40), x = 470 - W / 2, y = 304, q = W * Mth.clamp(p, 0, 1.05f);
            a.placa(x - 2, y + 4, q, 30, s.r()[3]);
            a.placa(x - (on ? 3 : 0), y - (on ? 2 : 0), q, 30, on ? s.r()[5] : PAPEL);
            if (p > .7f) {
                a.esc(t, x + W / 2 + 5 - (on ? 3 : 0), y + 9 - (on ? 2 : 0), TINTA, 7, 0, 1, true, -1);
            }
            alvo("lutar", x - 3, y - 3, W + 16, 36);
        }
        if (!rola) {
            destruicao(e);
            voltarB(8);
        }
    }

    private boolean quebra() {
        return bot ? quebra : X1Client.quebra;
    }

    // Under the island: the moves break this arena, or leave it whole. Whoever picks the arena turns it; the friend sees it.
    private void destruicao(float e) {
        boolean liga = quebra(), dono = escolheArena(), on = dono && hv("quebra");
        String t = tr("destruicao"), v = tr(liga ? "ligada" : "desligada");
        float wt = a.p.larg(t, 4, false), wv = Math.max(a.p.larg(tr("ligada"), 4, false), a.p.larg(tr("desligada"), 4, false)) + 16, w = wt + wv + 30, x = 158 - w / 2 + a.lado / 2f,
                y = 318 - a.fora + (1 - e) * 60;
        a.placa(x - 2, y + 3, w, 18, f(arena).r()[3]);
        a.placa(x - (on ? 2 : 0), y - (on ? 1 : 0), w, 18, TINTA);
        a.esc(t, x + 12, y + 5, PAPEL, 4, -1, 1, false, -1);
        a.placa(x + wt + 20, y + 3, wv, 12, liga ? OURO : 0x6A6470);
        a.esc(v, x + wt + 21 + wv / 2, y + 5, liga ? TINTA : PAPEL, 4, 0, 1, false, -1);
        if (dono) {
            alvo("quebra", x - 3, y - 2, w + 8, 24);
        }
    }

    // ---------------------------------------------------------------- the VS

    private void vs() {
        float v = te, abre = entra((v - ESPERA) / 520), recua = sai((v - 140) / 280) * (1 - entra((v - 430) / 130)), corre = entra((v - 430) / 150) + .05f * lim((v - 580) / 1700),
                bate = lim((v - 560) / 110), luz = v > 570 ? (float) Math.exp(-(v - 570) / 90) : 0, tr = v > 570 && v < 820 ? (1 - (v - 570) / 250) * 3 : 0;
        a.p.ps.pushPose();
        a.p.ps.translate(Math.round(sen(a.t * .09) * tr), Math.round(sen(a.t * .12 + 1.5) * tr * .6f), 0);
        a.campos(sel, new int[] {-1, -1}, new float[2], abre, -recua * 8 + luz * 7);
        float larg = a.x1 - 210;
        for (int n = 0; n < 2; n++) {
            int l = n == 1 ? 1 : -1, lado = n;
            float x = (n == 1 ? 456 : 184) + l * (recua * 18 - Math.min(1.05f, corre) * 18 + abre * larg), q = vai((v - 410) / 170);
            if (abre >= 1) {
                continue;
            }
            Runnable f = () -> a.parado(sel[lado], lado, x, 250 + corre * 84, 5.1f * (1 + corre * .5f), mix(lado == 1 ? -24 : 24, lado == 1 ? -40 : 40, q), new Modo().golpe(q));
            if (q < .5f) {
                a.lado(n, f);
            } else {
                f.run();
            }
        }
        float nm = sai((v - 660) / 260) * (1 - entra((v - ESPERA) / 260));
        if (nm > 0) {
            for (int n = 0; n < 2; n++) {
                Ficha s = f(sel[n]);
                int l = n == 1 ? 1 : -1;
                float k = a.cabe(s.nome(), 300, 9, 5), w = a.p.larg(s.nome(), k, true) + 38, h = k * 3 + 9, x = (n == 1 ? GW + 8 - w : -16) + l * (1 - nm) * (w + 20), y = n == 1 ? 14 + a.fora : 300 - a.fora;
                a.placa(x + l * 4, y + 4, w, h, s.r()[4]);
                a.placa(x, y, w, h, TINTA);
                a.esc(s.nome(), x + (n == 1 ? 15 : 26), y + h / 2 - k * 1.3f, PAPEL, k, -1, 1, true, -1);
                String q = "P" + (n + 1) + " " + nomeDe(n);
                float W = a.p.larg(q, 4, false) + 16, X = n == 1 ? GW - W - 10 + (1 - nm) * 90 : 12 - (1 - nm) * 90, Y = n == 1 ? y + h + 5 : y - 20;
                a.placa(X, Y, W, 15, JOG[n]);
                a.esc(q, X + 10, Y + 4, BRANCO, 4, -1, 1, false, TINTA);
            }
        }
        if (bate > 0 && abre < 1) {
            float k = mix(2.9f, 1.45f, entra(bate)), al = lim(bate * 2) * (1 - abre);
            int[] A = f(sel[0]).r(), B = f(sel[1]).r();
            a.letrao('V', 294 - abre * 200, 166, k, A[4], A[5], PAPEL, al);
            a.letrao('S', 356 + abre * 200, 190, k, B[4], B[5], PAPEL, al);
            estalo((v - 670) / 420, 324, 176);
        }
        a.p.ps.popPose();
        if (luz > .04f) {
            a.cobre(PAPEL, luz * .5f);
        }
        // a slow computer, or an arena still being built
        if (v >= ESPERA && v < ESPERA + 20) {
            preparando();
        }
    }

    void preparando() {
        if (X1Client.desde(X1Client.faseAt) > 4200) {
            String t = tr("preparando");
            float w = a.p.larg(t + "...", 4, false) + 24;
            a.placa(318 - w / 2, 256, w, 17, TINTA);
            a.esc(pontos(t), 320 - w / 2 + 14, 260.5f, PAPEL, 4, -1, 1, false, -1);
        }
    }

    // The sparks as the V and the S land; q from 0 to 1.
    void estalo(float q, float x, float y) {
        if (q <= 0 || q >= 1) {
            return;
        }
        for (int j = 0; j < 38; j++) {
            float an = j / 38f * Mth.TWO_PI + Palco.hash(j, 1) * .2f, d = 76 + sai(q) * (120 + Palco.hash(j, 2) * 140), L = (1 - q) * (18 + Palco.hash(j, 3) * 32);
            for (float z = 0; z < L; z += 2) {
                float w = 4 * (1 - z / L) + 1;
                a.p.caixa(j % 3 != 0 ? PAPEL : TINTA, x + Mth.cos(an) * (d + z), y + Mth.sin(an) * (d + z) * .8f, w, w);
            }
        }
    }

    // ---------------------------------------------------------------- the end

    private void fim() {
        int n = Math.max(0, X1Client.vencedor);
        Ficha s = f(sel[n]);
        a.campoInteiro(sel[n]);
        float e = passa(tempo(80, 420), 1.2f);
        a.parado(sel[n], 0, 196 - (1 - e) * 260, 338, 8.2f, 22, new Modo().bt(te));
        for (int y = a.y0; y < a.y1; y++) {
            float x = Math.round(392 + dente(y, 4) + (180 - y) * .22f + (1 - sai(tempo(120, 380))) * 300);
            a.p.caixa(TINTA, x, y, a.x1 - x, 1);
            a.p.caixa(s.r()[4], x - 5, y, 3, 1);
        }
        boolean venci = n == eu;
        a.titulo(venci ? tr("vitoria") : tr("derrota"), 520, 46, Math.round(mix(20, 10, sai(tempo(420, 200)))), OURO, 0xFFF0AA, -1, lim(tempo(420, 120)));
        List<String> nm = a.p.quebra(s.nome(), 210, 5, true);
        for (int k = 0; k < nm.size() && k < 2; k++) {
            a.esc(nm.get(k), 520, 74 + k * 18, PAPEL, 5, 0, lim(tempo(520, 200)), true, -1);
        }
        float y = 116, al = lim(tempo(600, 200));
        a.cabeca(f(sel[0]).pele(), 440, y, 28, al);
        a.cabeca(f(sel[1]).pele(), 572, y, 28, al);
        a.titulo(X1Client.vence[0] + " x " + X1Client.vence[1], 520, y + 15, 8, PAPEL, BRANCO, -1, 1);
        int g = X1Client.lutou;
        a.esc(tr("tempo_luta", g / 60 + ":" + (g % 60 < 10 ? "0" : "") + g % 60), 520, y + 38, 0xC8B8AA, 3, 0, 1, false, -1);
        a.esc(tr("sessao", X1Client.placar[0], X1Client.placar[1]), 520, y + 50, 0xC8B8AA, 3, 0, 1, false, -1);
        boolean votei = !bot && X1Client.voto[eu], quer = !bot && X1Client.voto[1 - eu];
        if (votei || quer) {
            a.esc(votei ? pontos(tr("esperando", nomeDe(1 - eu))) : tr("quer", nomeDe(1 - eu)), 520, 182, votei ? PAPEL : OURO, 3, 0, 1, false, -1);
        }
        String[] ids = {"revanche", "almas", "arenas", "sair"}, ts = {tr("revanche"), tr("trocar_almas"), tr("trocar_arena"), tr("sair")};
        for (int j = 0; j < 4; j++) {
            float q = tempo(700 + j * 60, 240);
            if (q <= 0) {
                continue;
            }
            boolean m = j == 0, on = hv(ids[j]) && !(m && votei);
            float w = Math.max(m ? 178 : 150, a.p.larg(ts[j], m ? 6 : 4, m) + 26), h = m ? 30 : 22, x = 520 - w / 2 - 4 + (1 - passa(q, 1.6f)) * 160, Y = 196 + (m ? 0 : 14 + j * 27);
            if (m) {
                a.placa(x - 2, Y + 4, w, h, s.r()[3]);
            }
            a.placa(x - (on ? 3 : 0), Y, w, h, on ? s.r()[5] : m ? votei ? CINZA : quer ? mist(PAPEL, OURO, .5f + .5f * sen(a.t / 200)) : PAPEL : 0x3A2E30);
            a.esc(ts[j], x + w / 2 + 4 - (on ? 3 : 0), Y + h / 2 - (m ? 8 : 5.4f), on || m ? TINTA : PAPEL, m ? 6 : 4, 0, 1, m, -1);
            alvo(ids[j], x, Y, w + 8, h);
        }
    }

    // ---------------------------------------------------------------- mouse and keys

    void aperta(String k) {
        if (rasgo >= 0) {
            return;
        }
        if ((emTime() || tela == Tela.MODOS) && time.aperta(k)) {
            return;
        }
        if (lista && (k == null || !k.startsWith("gente:") && !k.equals("convidar"))) {
            lista = false;
            return;
        }
        if (k == null) {
            return;
        }
        if (k.startsWith("alma:")) {
            clicaAlma(k.length() == 5 ? ALE : X1Arte.indice(k.substring(5)));
        } else if (k.startsWith("gente:")) {
            lista = false;
            chamado = k.substring(6);
            a.toca("sobe", -9);
            X1Client.manda(X1.INVITE, chamado);
        } else if (k.startsWith("arena:")) {
            if (k.length() == 6) {
                vaiArena("");
            } else if (f(arena).id().equals(k.substring(6))) {
                vaiArena(k.substring(6));
            } else if (!rolando()) {
                apontaArena(X1Arte.indice(k.substring(6)));
            }
        } else {
            switch (k) {
                case "pronto" -> confirma();
                case "convidar" -> {
                    lista = !lista;
                    a.toca("clica", -10);
                }
                case "cancela" -> {
                    X1Client.manda(X1.CANCEL_INVITE);
                    chamado = "";
                    a.toca("fecha", -9);
                    if (ok[0]) {
                        passo(1);
                    }
                }
                case "lutar" -> vaiArena(f(arena).id());
                case "filtro" -> {
                    if (!rolando()) {
                        filtro = (filtro + 1) % 3;
                        a.toca("clica", -9);
                    }
                }
                case "quebra" -> {
                    a.toca(quebra() ? "fecha" : "clica", -9);
                    if (bot) {
                        quebra = !quebra;
                    } else {
                        X1Client.manda(X1.BREAKS, X1Client.quebra ? "nao" : "sim");
                    }
                }
                case "voltar" -> volta();
                case "revanche" -> {
                    a.toca("aco", -8);
                    X1Client.manda(X1.REMATCH);
                }
                case "almas" -> {
                    if (bot) {
                        troca(Tela.ESCOLHA, this::botDeNovo);
                    } else {
                        X1Client.manda(X1.NEW_SOULS);
                    }
                }
                case "arenas" -> {
                    if (bot) {
                        troca(Tela.ARENA, null);
                    } else {
                        X1Client.manda(X1.NEW_ARENA);
                    }
                }
                case "sair" -> sair();
                default -> {
                }
            }
        }
    }

    void sair() {
        a.toca("fecha", -8);
        if (X1Client.fase != 0) {
            X1Client.manda(X1.QUIT);        // (the server takes it from there)
            return;
        }
        if (!chamado.isEmpty()) {
            X1Client.manda(X1.CANCEL_INVITE);
        }
        troca(Tela.JOGO, null);
    }

    // One step back.
    private void volta() {
        if (rolando() || rasgo >= 0) {
            return;
        }
        if (emTime()) {
            time.volta();
        } else if (tela == Tela.MODOS) {
            sair();
        } else if (tela == Tela.ESCOLHA && bot && X1Client.fase == 0 && !(chamado.isEmpty() && vez == 1 && !ok[1])) {
            // back to the modes
            if (!chamado.isEmpty()) {
                X1Client.manda(X1.CANCEL_INVITE);
                chamado = "";
            }
            troca(Tela.MODOS, null);
        } else if (tela == Tela.ARENA) {
            if (!bot) {
                X1Client.manda(X1.UNDO);
            } else {
                troca(Tela.ESCOLHA, this::botDeNovo);
            }
        } else if (tela == Tela.ESCOLHA && !bot && ok[eu]) {
            ok[eu] = false;
            a.toca("fecha", -9);
            X1Client.manda(X1.UNDO);
        } else if (tela == Tela.ESCOLHA && bot && chamado.isEmpty() && vez == 1 && !ok[1]) {
            ok[0] = false;
            passo(0);
            a.toca("fecha", -9);
        } else if (tela == Tela.ESCOLHA || tela == Tela.FIM || tela == Tela.VS && X1Client.fase == X1.LOAD && te >= ESPERA && X1Client.desde(X1Client.faseAt) > (TorneioClient.passo != 0 ? 30_000 : 10_000)) {
            sair();
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int b) {
        if (b == 0 && a != null) {
            String k = acha(a.mouseX(), a.mouseY());
            hov = k;
            aperta(k);
        }
        return true;
    }

    private void anda(int dx, int dy) {
        if (rolando() || rasgo >= 0) {
            return;
        }
        if (emTime() || tela == Tela.MODOS) {
            time.anda(dx, dy);
            return;
        }
        if (tela == Tela.ARENA && escolheArena()) {
            int k = -1;
            for (int j = 0; j < grade.size(); j++) {
                int i = grade.get(j).i;
                if (hv(i == ALE ? "arena:" : "arena:" + f(i).id()) || k < 0 && i == arena && (hov == null || !hov.startsWith("arena:"))) {
                    k = j;
                }
            }
            if (k < 0) {
                return;
            }
            Casa c = grade.get(k), m = null;
            float md = 1e9f;
            for (Casa o : grade) {
                float X = o.x + o.w / 2 - c.x - c.w / 2, Y = o.r - c.r;
                if (o != c && (dx != 0 ? Y == 0 && X * dx > 0 : Y * dy > 0)) {
                    float q = Math.abs(X) + Math.abs(Y) * 400;
                    if (q < md) {
                        md = q;
                        m = o;
                    }
                }
            }
            if (m != null) {
                hov = m.i == ALE ? "arena:" : "arena:" + f(m.i).id();
                if (m.i != ALE) {
                    apontaArena(m.i);
                } else {
                    a.toca("passa", -14);
                }
            }
        } else if (tela == Tela.ESCOLHA && !ok[vez] && !vazio(vez)) {
            int i = sel[vez], subs = X1Arte.fichas().size() - divs, k;
            boolean em = i < divs;
            if (dy != 0) {
                k = em && dy > 0 ? divs + Math.min(subs - 1, Math.round((i * 36 + 14) / 24f)) : !em && dy < 0 ? Math.min(divs - 1, Math.round((i - divs) * 24 / 36f)) : i;
            } else {
                k = em ? Math.floorMod(i + dx, divs) : divs + Math.floorMod(i - divs + dx, subs);
            }
            hov = null;
            clicaAlma(k);
        }
    }

    @Override
    public boolean keyPressed(int k, int scan, int mods) {
        if (a == null) {
            return true;
        }
        if ((emTime() || tela == Tela.MODOS) && k != GLFW.GLFW_KEY_ESCAPE && time.tecla(k)) {
            return true;
        }
        switch (k) {
            case GLFW.GLFW_KEY_ESCAPE -> {
                if (lista) {
                    lista = false;
                } else {
                    volta();
                }
            }
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A -> anda(-1, 0);
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D -> anda(1, 0);
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_W -> anda(0, -1);
            case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_S -> anda(0, 1);
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE ->
                aperta(tela == Tela.ESCOLHA ? "pronto" : tela == Tela.ARENA ? hv("arena:") ? "arena:" : "lutar" : tela == Tela.FIM && te > 900 ? "revanche" : null);
            case GLFW.GLFW_KEY_R -> {
                if (tela == Tela.ESCOLHA) {
                    clicaAlma(ALE);
                }
            }
            default -> {
                return super.keyPressed(k, scan, mods);
            }
        }
        return true;
    }
}
