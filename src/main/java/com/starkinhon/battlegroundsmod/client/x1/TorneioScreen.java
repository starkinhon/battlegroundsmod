// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Palco.hash;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.TorneioArte.BRASA;
import static com.starkinhon.battlegroundsmod.client.x1.TorneioArte.CEUS;
import static com.starkinhon.battlegroundsmod.client.x1.TorneioArte.geo;
import static com.starkinhon.battlegroundsmod.client.x1.TorneioArte.periodo;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.OURO;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.VERDE;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.entra;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.vai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import com.starkinhon.battlegroundsmod.challenge.Torneio;
import com.starkinhon.battlegroundsmod.challenge.X1;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.client.x1.TorneioArte.Canal;
import com.starkinhon.battlegroundsmod.client.x1.TorneioArte.Geo;
import com.starkinhon.battlegroundsmod.client.x1.TorneioArte.Trecho;
import com.starkinhon.battlegroundsmod.client.x1.TorneioClient.Jog;
import com.starkinhon.battlegroundsmod.client.x1.X1Arte.Ficha;
import com.starkinhon.battlegroundsmod.client.x1.X1Arte.Modo;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

// The tournament's screens (preview modo-torneio, loved by Stark 2026-12-29): the soul, the size of the bracket, the bracket
// itself (a stone pyramid where the souls run up the channels) and the champion on its top. Everything moves by the clock alone.
final class TorneioScreen extends Screen {
    enum Tela { JOGO, ALMA, TAMANHO, CHAVE, CAMPEAO }

    // What the bracket is doing: drawing the souls, waiting for this player's fight, showing the results of a round, waiting for
    // a friend, this player out, and the champion.
    private enum Fase { SORTEIO, PRONTO, RESOLVE, INTRUSO, ESPERA, FORA, GLORIA }

    private record Area(String id, float x, float y, float w, float h) {
    }

    private record Hit(String id, int x, int y, int w, int h) {
    }

    // One fight of the round being shown: its place, when it starts, how long they push, who wins.
    private record Luta(int j, float ini, float dura, int v) {
        float fim() {
            return ini + CORRE + dura;
        }
    }

    private static final float CORRE = 360, SOBE = 380;
    // the intruder: when they land, and the end of it
    private static final float BAT = 1900, FIMI = 5200;
    private static final int[] COR = {0x4096FF, 0x5CD05C, 0xFFCE48, 0xFF78D2};
    private static final int RIVAL = 0xFF5242, FERRO = 0xE04030, BASE = 264, CLARO = 0xBEAC9E;
    private static final int[] TAMANHOS = {4, 8, 16, 32};

    private X1Arte a;
    private TorneioArte arte;
    private final List<Area> areas = new ArrayList<>();
    private final List<Hit> hits = new ArrayList<>();
    // sparks and corners, over everything: color, x, y, w, h, alpha
    private final List<float[]> brilho = new ArrayList<>();

    Tela tela = Tela.JOGO;
    private Fase modo = Fase.PRONTO;
    // ms on this screen, on this step of the bracket, and since the pyramid began to rise
    private float te, ct, nasce;
    private float cx = 430, treme;
    private boolean pressa;
    private String hov;
    private float mx = -1, my = -1;
    // the soul leaving the first screen
    private int deAlma = -1;
    private float deT;
    // the sky that is going away
    private int ceuDe = -1;
    private float ceuT;
    private String slam = "";
    private float slamT = 9999, slamY = 150;
    // the ink: ms, where it takes us and what happens when it covers
    private float rasgo = -1;
    private Tela rasgoTela;
    private Runnable rasgoFaz;
    private boolean rasgoOk;
    // the draw: when each square opens
    private float[] cai = {};
    private List<Luta> lutas = List.of();
    private float fimLutas;
    // the souls' faces going round while the draw is on
    private String chamado = "", aviso = "";
    private float avisoT = 9999;
    private boolean lista, saindo, esperando;
    // asking whether to leave the bracket for good (the bracket stands still meanwhile), and for how long
    private boolean confirma;
    private float confirmaT;

    // comeco: opened by the player, from the choice of the mode, under its ink; else over the arena, after a fight.
    TorneioScreen(boolean comeco) {
        super(Component.translatable("screen.soulsbattlegrounds.torneio"));
        if (comeco) {
            tela = Tela.ALMA;
            rasgo = 260;
            rasgoOk = true;
            rasgoTela = Tela.ALMA;
        }
    }

    boolean naChave() {
        return tela == Tela.CHAVE || tela == Tela.CAMPEAO;
    }

    // Asked for from the title menu: the size stays up until the server draws.
    void espera() {
        tela = Tela.TAMANHO;
        rasgo = -1;
        te = nasce = 9000;
        cx = 320;
        esperando = true;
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
        if (a == null) {
            a = new X1Arte();
            arte = new TorneioArte(a.p);
        }
        if (TorneioClient.tela != null && TorneioClient.tela != this) {
            TorneioClient.tela.fecha();
        }
        TorneioClient.tela = this;
        confirma = false;
        a.mede();
        TorneioArte.adianta(n());
        if (tela == Tela.JOGO && rasgo < 0 && TorneioClient.passo != 0) {
            sync(0);
        }
    }

    void fecha() {
        if (a != null) {
            arte.fecha();
            a.fecha();
            a = null;
            arte = null;
        }
    }

    // ---------------------------------------------------------------- who is who

    static String tr(String k, Object... v) {
        return I18n.get("screen.soulsbattlegrounds.torneio." + k, v);
    }

    private static Ficha f(String id) {
        return X1Arte.ficha(X1Arte.indice(id));
    }

    private int n() {
        return tela == Tela.CHAVE || tela == Tela.CAMPEAO ? TorneioClient.fases.isEmpty() ? 8 : TorneioClient.fases.getFirst().size() : TorneioClient.tam;
    }

    // Which player has that soul, -1 = a bot.
    private static int dono(String alma) {
        for (int k = 0; k < TorneioClient.gente.size(); k++) {
            if (TorneioClient.gente.get(k).alma().equals(alma)) {
                return k;
            }
        }
        return -1;
    }

    // Who is on a square, as far as it was shown.
    private static String quem(int r, int i) {
        return r <= TorneioClient.visto && r < TorneioClient.fases.size() ? sabe(r, i) : null;
    }

    private static String sabe(int r, int i) {
        return TorneioClient.invadiu ? TorneioClient.fases.get(r).get(i) : antes(r, i);
    }

    // The seat an intruder takes, before they did.
    private static String antes(int r, int i) {
        return invadida(r, i) ? TorneioClient.caiu : TorneioClient.fases.get(r).get(i);
    }

    private static boolean invadida(int r, int i) {
        return !TorneioClient.intruso.isEmpty() && r == TorneioClient.rodadas() - 2 && i == TorneioClient.casa;
    }

    private static boolean intruso(String alma) {
        return !alma.isEmpty() && alma.equals(TorneioClient.intruso);
    }

    // The side that won a fight already shown, -1 = not yet.
    private static int venceu(int r, int j) {
        return r < TorneioClient.visto ? lado(r, j) : -1;
    }

    private static int lado(int r, int j) {
        return sabe(r, j * 2).equals(antes(r + 1, j)) ? 0 : 1;
    }

    private static int faltam() {
        return TorneioClient.rodadas() - TorneioClient.visto;
    }

    private static int lugar(int r, String alma) {
        return r < TorneioClient.fases.size() ? TorneioClient.fases.get(r).indexOf(alma) : -1;
    }

    // This player still in, in the round on the screen.
    private static boolean vivo() {
        Jog eu = TorneioClient.mim();
        return eu != null && (!eu.fora() || eu.saiu() < faltam() || eu.saiu() == faltam() && TorneioClient.fase == TorneioClient.visto);
    }

    private static String minha() {
        Jog eu = TorneioClient.mim();
        return eu == null ? "" : eu.alma();
    }

    private static String rival(int r) {
        int l = lugar(r, minha());
        return l < 0 ? "" : sabe(r, l ^ 1);
    }

    private static String nomeJog(int k) {
        return k == TorneioClient.eu ? X1Arte.tr("voce") : TorneioClient.gente.get(k).nome();
    }

    private static String selo(String alma) {
        int q = dono(alma);
        return q < 0 ? intruso(alma) ? tr("intruso") : X1Arte.tr("bot") : "P" + (q + 1) + " " + nomeJog(q);
    }

    // ---------------------------------------------------------------- what the server says

    // antes = the step before, -1 = a friend whose tournament is over.
    void sync(int antes) {
        if (a == null) {
            return;
        }
        esperando = false;
        int passo = TorneioClient.passo;
        if (passo == 0) {
            if (!saindo && (tela != Tela.ALMA && tela != Tela.TAMANHO || antes < 0)) {
                troca(Tela.JOGO, null);
            }
            return;
        }
        if (passo == Torneio.NA_SALA) {
            Tela vai = rasgo >= 0 && !rasgoOk ? rasgoTela : tela;
            if (vai == Tela.CHAVE || vai == Tela.CAMPEAO || vai == Tela.JOGO) {
                troca(TorneioClient.dono() ? Tela.TAMANHO : Tela.ALMA, () -> nasce = 0);
                if (!TorneioClient.dono()) {
                    livra();
                }
            }
            if (lista && TorneioClient.gente.size() >= Torneio.GENTE) {
                lista = false;
            }
            return;
        }
        if (TorneioClient.desenhado != TorneioClient.numero) {
            TorneioClient.desenhado = TorneioClient.numero;
            lista = false;
            chamado = "";
            if (tela == Tela.TAMANHO && rasgo < 0) {
                tela = Tela.CHAVE;
                te = 0;
                sorteio();
            } else {
                troca(Tela.CHAVE, this::sorteio);
            }
            return;
        }
        if (tela == Tela.CHAVE) {
            if (modo == Fase.PRONTO || modo == Fase.ESPERA || modo == Fase.FORA) {
                proximo(false);
            }
        } else if (tela != Tela.CAMPEAO && !(rasgo >= 0 && !rasgoOk && rasgoTela == Tela.CHAVE)) {
            troca(Tela.CHAVE, () -> proximo(false));
        }
    }

    // Where the bracket goes from here: the results nobody saw yet, or what this player has to do.
    private void proximo(boolean chegou) {
        if (!TorneioClient.intruso.isEmpty() && !TorneioClient.invadiu && faltam() == 2) {
            modo = Fase.INTRUSO;
            ct = 0;
            pressa = false;
            a.toca("grave", -4, .6f);
            return;
        }
        if (TorneioClient.visto < TorneioClient.fase) {
            resolve();
            return;
        }
        Fase nova = switch (TorneioClient.passo) {
            case Torneio.FIM -> Fase.GLORIA;
            case Torneio.FORA -> Fase.FORA;
            case Torneio.ESPERA -> Fase.ESPERA;
            default -> Fase.PRONTO;
        };
        if (nova == Fase.FORA && TorneioClient.segue && !TorneioClient.vivos()) {
            // watching to the end: the next round by itself
            nova = Fase.ESPERA;
            TorneioClient.manda(Torneio.SEGUIR, "", TorneioClient.fase);
            if (chegou) {
                bate(tr("fase" + Math.max(1, faltam())), -99);
            }
        } else if (chegou && nova != Fase.GLORIA && nova != Fase.FORA) {
            bate(tr("fase" + Math.max(1, faltam())), -6);
        }
        if (nova != modo || chegou) {
            modo = nova;
            ct = 0;
            pressa = false;
            if (nova == Fase.GLORIA) {
                a.toca("forcadv", -2);
                a.toca("sagrado", -5);
            }
        }
    }

    private void bate(String s, float db) {
        slam = s;
        slamY = 150;
        slamT = 0;
        if (db > -90) {
            a.toca("grave", db);
        }
    }

    private void sorteio() {
        int n = n();
        cai = new float[n];
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (sabe(0, i).equals(minha())) {
                cai[i] = 2350;
            } else {
                l.add(i);
            }
        }
        Collections.shuffle(l);
        for (int k = 0; k < l.size(); k++) {
            cai[l.get(k)] = 300 + k / (float) (n - 1) * 1500;
        }
        modo = Fase.SORTEIO;
        ct = 0;
        pressa = false;
        a.toca("leque", -9);
    }

    // This player's fight first, the others after, and last the one that says who they fight next.
    private void resolve() {
        int r = TorneioClient.visto, m = sabe(r, 0) == null ? 0 : TorneioClient.fases.get(r).size() / 2;
        ThreadLocalRandom d = ThreadLocalRandom.current();
        List<Luta> l = new ArrayList<>();
        int eu = lugar(r, minha()), mj = eu < 0 ? -1 : eu / 2, riv = mj >= 0 && lado(r, mj) == eu % 2 && m > 1 ? mj ^ 1 : -1;
        float t = 500;
        if (mj >= 0) {
            l.add(new Luta(mj, t, 850, lado(r, mj)));
            t += 1750;
        }
        List<Integer> outras = new ArrayList<>();
        for (int j = 0; j < m; j++) {
            if (j != mj && j != riv) {
                outras.add(j);
            }
        }
        Collections.shuffle(outras);
        for (int j : outras) {
            l.add(new Luta(j, t, m == 1 ? 1500 : 420 + d.nextFloat() * 320, lado(r, j)));
            t += m > 4 ? 150 : 360;
        }
        if (!outras.isEmpty()) {
            t += 1000;
        }
        if (riv >= 0) {
            l.add(new Luta(riv, t, 1300, lado(r, riv)));
        }
        lutas = l;
        fimLutas = 0;
        for (Luta q : l) {
            fimLutas = Math.max(fimLutas, q.fim() + SOBE + 350);
        }
        modo = Fase.RESOLVE;
        ct = 0;
        pressa = false;
    }

    void aviso(String qual, String quem) {
        if (qual.equals("enviado")) {
            chamado = quem;
            return;
        }
        if (quem.equals(chamado)) {
            chamado = "";
        }
        if (a != null) {
            a.toca(qual.equals("entrou") ? "liga" : "fecha", -8);
        }
        aviso = tr("aviso_" + qual, quem);
        avisoT = 0;
    }

    // A soul somebody else has is not free: this player moves to one that is.
    private void livra() {
        int q = dono(TorneioClient.minha);
        if (q >= 0 && q != TorneioClient.eu) {
            List<Ficha> l = new ArrayList<>(X1Arte.fichas());
            l.removeIf(f -> dono(f.id()) >= 0);
            TorneioClient.minha = l.get(ThreadLocalRandom.current().nextInt(l.size())).id();
        }
    }

    // ---------------------------------------------------------------- clock

    private void troca(Tela para, Runnable faz) {
        if (rasgo >= 0 && !rasgoOk) {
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
        a.toca("leque", -7, .95f);
    }

    private float tempo(float de, float dura) {
        return (te - de) / dura;
    }

    private void anda(float d) {
        if (rasgo < 0 || rasgoOk) {
            te += d;
        }
        nasce += d;
        avisoT += d;
        slamT += d;
        if (deAlma >= 0 && (deT += d) > 430) {
            deAlma = -1;
        }
        if (ceuDe >= 0 && (ceuT += d) > 900) {
            ceuDe = -1;
        }
        float alvo = tela == Tela.ALMA ? 430 : 320;
        cx = Math.abs(alvo - cx) < .6f ? alvo : cx + (alvo - cx) * Math.min(1, d / 110);
        if (rasgo >= 0) {
            rasgo += d;
            if (!rasgoOk && rasgo >= 260) {
                rasgoOk = true;
                tela = rasgoTela;
                confirma = false;
                te = 0;
                hov = null;
                mx = -1;
                if (tela == Tela.CHAVE) {
                    cx = 320;
                }
                if (rasgoFaz != null) {
                    rasgoFaz.run();
                }
            }
            if (rasgo >= 520) {
                rasgo = -1;
                if (tela == Tela.JOGO) {
                    X1Client.ultima = null;
                    if (X1Client.emArcade() && X1Client.fase == 0) {
                        X1Client.sairArcade();
                        return;
                    }
                    minecraft.setScreen(minecraft.level == null ? new TitleScreen() : null);
                    return;
                }
            }
        }
        confirmaT += d;
        if (tela != Tela.CHAVE || confirma || rasgo >= 0 && !rasgoOk) {
            return;
        }
        float antes = ct;
        ct += d * (pressa ? 4 : 1);
        if (modo == Fase.SORTEIO) {
            for (int i = 0; i < cai.length; i++) {
                if (antes < cai[i] && ct >= cai[i]) {
                    if (sabe(0, i).equals(minha())) {
                        a.toca("forcadv", -6);
                        a.toca("aco", -10);
                    } else {
                        a.toca("passa", -12, .8f + i / (float) cai.length * .6f);
                    }
                }
            }
            if (ct > 3300) {
                proximo(true);
            }
        } else if (modo == Fase.RESOLVE) {
            for (Luta q : lutas) {
                if (passou(antes, q.ini)) {
                    a.toca("passa", -13);
                }
                if (passou(antes, q.ini + CORRE)) {
                    a.toca("clica", -12);
                }
                if (passou(antes, q.fim())) {
                    a.toca("forca", lutas.size() > 5 ? -13 : -8);
                }
                if (passou(antes, q.fim() + SOBE)) {
                    a.toca("sobe", -13);
                }
            }
            if (ct > fimLutas) {
                TorneioClient.visto++;
                lutas = List.of();
                if (faltam() > 0 && periodo(faltam()) != periodo(faltam() + 1)) {
                    ceuDe = periodo(faltam() + 1);
                    ceuT = 0;
                }
                proximo(true);
            }
        } else if (modo == Fase.INTRUSO) {
            if (passou(antes, BAT - 650)) {
                a.toca("forca", -6, .7f);
            }
            if (passou(antes, BAT)) {
                a.toca("forcadv", 1, .75f);
                a.toca("aco", -4, .6f);
                bate(tr("intruso_"), 0);
                slamY = 96;
            }
            if (passou(antes, BAT + 300)) {
                a.toca("skill", -8, .7f);
            }
            if (ct > FIMI) {
                TorneioClient.invadiu = true;
                proximo(true);
            }
        } else if (modo == Fase.GLORIA && ct > 2700 && rasgo < 0) {
            troca(Tela.CAMPEAO, null);
        }
    }

    private boolean passou(float antes, float em) {
        return antes < em && ct >= em;
    }

    // ---------------------------------------------------------------- frame

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        if (a == null) {
            return;
        }
        a.mede();
        anda(a.anda());
        boolean atras = minecraft.screen != this;       // under the X1's ink
        if (a == null || atras && !(minecraft.screen instanceof X1Screen)) {
            return;
        }
        float nx = a.mouseX(), ny = a.mouseY();
        if (nx != mx || ny != my) {
            mx = nx;
            my = ny;
            String h = acha(nx, ny);
            if (h != null && !h.equals(hov) && !h.startsWith("casa:")) {
                a.toca("passa", -17);
            }
            hov = h;
        }
        if (atras) {
            hov = null;
        }
        areas.clear();
        brilho.clear();
        treme = 0;
        a.comeca(g);
        try {
            switch (tela) {
                case ALMA -> telaAlma();
                case TAMANHO -> telaTamanho();
                case CHAVE -> telaChave();
                case CAMPEAO -> telaCampeao();
                default -> {
                }
            }
            if (avisoT < 3600 && tela != Tela.JOGO) {
                float e = passa(avisoT / 260, 1.6f) * lim((3600 - avisoT) / 200), w = a.p.larg(aviso, 4, false) + 28;
                a.placa(374 - w / 2 - 4, 26 + a.fora - (1 - e) * 60, w, 18, PAPEL);
                a.esc(aviso, 374, 31 + a.fora - (1 - e) * 60, TINTA, 4, 0, 1, false, -1);
            }
            if (rasgo >= 0) {
                a.rasgo(rasgo / 520);
            }
        } finally {
            a.termina(g);
        }
        float k = a.k();
        hits.clear();
        for (Area q : areas) {
            hits.add(new Hit(q.id, Math.round((q.x + a.OX) * k), Math.round((q.y + a.OY) * k), Math.round(q.w * k), Math.round(q.h * k)));
        }
    }

    private void alvo(String id, float x, float y, float w, float h) {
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

    private boolean hv(String id) {
        return id.equals(hov);
    }

    private void c(int cor, float x, float y, float w, float h, float al) {
        a.p.caixa(cor, x, y, w, h, al);
    }

    private void c(int cor, float x, float y, float w, float h) {
        a.p.caixa(cor, x, y, w, h, 1);
    }

    private void luz(int cor, float x, float y, float w, float h, float al) {
        brilho.add(new float[] {cor, x, y, w, h, al});
    }

    // Everything but the plates and the letters shakes. The page goes up in a window a little shorter than it, so that what is at
    // the bottom is never cut.
    private void treme(Runnable r) {
        float x = treme > .3f ? sen(a.t * .09) * treme / 3 : 0, y = treme > .3f ? Mth.cos(a.t * .12f) * treme * .2f : 0;
        a.p.ps.pushPose();
        a.p.ps.translate(x, y - a.fora, 0);
        r.run();
        a.p.solta();
        a.p.ps.popPose();
    }

    private void parado(Runnable r) {
        a.p.solta();
        a.p.ps.pushPose();
        a.p.ps.translate(0, -a.fora, 0);
        r.run();
        a.p.solta();
        a.p.ps.popPose();
    }

    private void acende() {
        for (float[] q : brilho) {
            c((int) q[0], q[1], q[2], q[3], q[4], q[5]);
        }
        brilho.clear();
    }

    // the last row of the page that shows, in a frame that was moved up
    private float fundo() {
        return a.y1 + a.fora;
    }

    // ---------------------------------------------------------------- the sky

    private void cenario(int q, float al) {
        float dx = (cx - 320) * .25f, k = Math.max(1, Math.max((a.x1 - a.x0) / (float) GW, (a.y1 - a.y0 + a.fora * 2) / (float) GH)), w = (GW + 60) * k, h = GH * k;
        a.p.imagem(arte.ceu(q), 320 - w / 2 + dx, 180 - h / 2, w, h, al);
        float[][] v = {{.004f, 146}, {.008f, 170}, {.015f, 196}};
        for (int f = 0; f < 3; f++) {
            float x = (a.t * v[f][0] + f * 210 + dx * (1 + f)) % GW;
            for (int s = -1; s <= 1; s++) {
                a.p.imagem(arte.nuvem(q, f), Math.round(x * a.p.S) / (float) a.p.S + s * GW, v[f][1], GW, 150, al);
            }
        }
    }

    private int ceuAgora() {
        return tela == Tela.CHAVE ? modo == Fase.GLORIA ? 0 : periodo(faltam()) : periodo(Integer.numberOfTrailingZeros(TorneioClient.tam));
    }

    private void ceu() {
        a.cobre(CEUS[ceuAgora()].c()[1], 1);
        treme(() -> {
            cenario(ceuAgora(), 1);
            if (ceuDe >= 0) {
                cenario(ceuDe, 1 - vai(ceuT / 900));
            }
        });
    }

    // Fire w wide to each side and h tall, its foot at (x, y).
    private void fogo(float x, float y, int w, int h, int[] r, float t) {
        int z = h > 120 ? 4 : 2;
        for (int j = 0; j < h; j += z) {
            float v = j / (float) h, on = sen(v * 6 - t / 130) * .22f * v + sen(v * 13 - t / 80 + 1) * .09f * v;
            for (int i = -w; i < w; i += z) {
                float W = (v < .16f ? .62f + v * 2.4f : 1.1f - (v - .16f) * 1.16f)
                        + (z > 2 ? (sen(j * .09 - t / 90 + (i > 0 ? 2 : 0)) * .16f + sen(j * .21 - t / 60 + (i > 0 ? 0 : 3)) * .1f) * (.35f + v)
                                : (hash(i >> 1, (int) (j - t / 22) >> 2, 3) - .5f) * .42f * v);
                if (W <= 0) {
                    continue;
                }
                float d = Math.abs(i / (float) w - on) / W;
                if (d <= 1) {
                    float q = d + v * .55f;
                    c(q < .34f ? BRANCO : q < .62f ? r[6] : q < .9f ? r[5] : q < 1.18f ? r[4] : r[3], x + i, y - j - z, z, z);
                }
            }
        }
        for (int k = 0; k < (z > 2 ? 22 : 7); k++) {
            float u = t / 900 + hash(k, 5), q = u - Mth.floor(u);
            c(r[5], x + (hash(k, Mth.floor(u), 6) - .5f) * w * 2.2f, y - q * h * 1.5f - 4, 2, 2, 1 - q);
        }
    }

    // ---------------------------------------------------------------- the pyramid

    private void corre(Geo g, int r, int i, float u0, float u1, int[] R) {
        if (u1 <= u0) {
            return;
        }
        int e = g.e, h = e >> 1;
        float q = a.t / 26;
        for (Trecho t : g.trechos(r, i, u0, u1)) {
            for (int k = 0; k <= t.l(); k++) {
                int d = Mth.floor(t.d0() + k - q), X = Math.round(t.x0() + t.dx() * k + cx), Y = Math.round(t.y0() + t.dy() * k);
                int miolo = Math.floorMod(d, 22) < 4 ? BRANCO : R[hash(d >> 1, i, r) > .6f ? 6 : 5];
                if (t.dx() != 0) {
                    c(R[3], X, Y - h, 1, e);
                    c(miolo, X, Y - h + 1, 1, e - 2);
                } else {
                    c(R[3], X - h, Y, e, 1);
                    c(miolo, X - h + 1, Y, e - 2, 1);
                }
            }
        }
    }

    private void apagado(Geo g, int r, int i, float u1, int[] R) {
        for (Trecho t : g.trechos(r, i, 0, u1)) {
            c(mist(R[2], 0x322E38, .45f), Math.min(t.x0(), t.x1()) + cx, Math.min(t.y0(), t.y1()), Math.abs(t.x1() - t.x0()) + 1, Math.abs(t.y1() - t.y0()) + 1, .8f);
        }
    }

    private void estalo(float x, float y, float q, int[] R, float f) {
        if (q <= 0 || q >= 1) {
            return;
        }
        for (int j = 0; j < 14 * f; j++) {
            float an = j / (14 * f) * Mth.TWO_PI + hash(j, 3) * .5f, d = (5 + sai(q) * (16 + hash(j, 4) * 16)) * f;
            luz(j % 3 != 0 ? R[5] : BRANCO, x + Mth.cos(an) * d - 1, y + Mth.sin(an) * d - 1, q < .5f ? 3 : 2, q < .5f ? 3 : 2, 1 - q * .6f);
        }
    }

    // A square of the bracket: pop = how much bigger it is now, morto = out, br = how white, tag = the player's number over it.
    private void casa(Geo g, int r, int i, String k, float pop, boolean morto, float br, boolean tag, boolean duvida) {
        int h = Math.round(g.h[r] * pop), b = g.n == 32 && r < 2 ? 1 : 2, ceu = ceuAgora();
        float x = cx + g.x(r, i), y = g.Y[r];
        int X = Math.round(x - h / 2f), Y = Math.round(y - h / 2f);
        if (h < 3) {
            return;
        }
        if (k == null) {
            c(TINTA, X - b, Y - b, h + b * 2, h + b * 2);
            c(CEUS[ceu].p()[1], X, Y, h, h, .55f);
            if (duvida && h > 12) {
                a.esc("?", x + .6f, y - (h > 20 ? 7 : 4), CEUS[ceu].p()[3], h > 20 ? 6 : 3, 0, 1, h > 20, -1);
            }
            return;
        }
        Ficha f = f(k);
        int q = dono(k), R = f.r()[4];
        c(TINTA, X - b - 1, Y - b - 1, h + b * 2 + 2, h + b * 2 + 2);
        c(q >= 0 ? COR[q] : morto ? 0x46404A : intruso(k) ? mist(RIVAL, BRANCO, .25f + .25f * sen(a.t / 160)) : br > 0 ? mist(R, BRANCO, br) : R, X - b, Y - b, h + b * 2, h + b * 2);
        c(morto ? 0x2C2830 : f.r()[2], X, Y, h, h);
        a.cabeca(morto ? arte.cinza(f.pele()) : f.pele(), X, Y, h, 1);
        if (tag && q >= 0) {
            float yy = Y - (r == g.R ? 13 : 12);
            c(TINTA, x - 8.5f, yy - 1, 17, 12);
            c(COR[q], x - 7.5f, yy, 15, 10);
            a.esc("P" + (q + 1), x + .5f, yy + 1.6f, BRANCO, 3, 0, 1, false, -1);
        }
    }

    // sobe = ms since this size was picked: the steps come up from below.
    private void piramide(float sobe) {
        int n = n();
        Geo g = geo(n);
        int ceu = ceuAgora();
        boolean chave = tela == Tela.CHAVE;
        a.p.solta();
        for (int r = g.R; r >= 0; r--) {
            float q = passa((sobe - r * 70) / 420, 1.1f);
            float y = Math.round((1 - q) * (GH - g.topo[r]));
            a.p.imagem(arte.pedra(n, r, ceu), Math.round(cx) - TorneioArte.PEDRA / 2f, y, TorneioArte.PEDRA, GH, 1);
        }
        if (ceuDe >= 0) {
            for (int r = g.R; r >= 0; r--) {
                a.p.imagem(arte.pedra(n, r, ceuDe), Math.round(cx) - TorneioArte.PEDRA / 2f, 0, TorneioArte.PEDRA, GH, 1 - vai(ceuT / 900));
            }
        }
        if (sobe <= 420 + g.R * 70) {
            return;
        }
        // the bowl on the top and its fire, bigger at each round
        float yb = g.topo[g.R], fz = chave ? modo == Fase.GLORIA ? 1.6f + vai(ct / 500) * 1.5f : .75f + TorneioClient.visto * .22f : .7f;
        int[] P = CEUS[ceu].p();
        fogo(cx, yb - 5, Math.round(11 * Math.min(fz, 2.4f)), Math.round(27 * fz), chave && modo == Fase.GLORIA ? f(campeao()).r() : BRASA, a.t);
        int[][] bacia = {{17, -8, 4}, {16, -7, 3}, {14, -6, 2}, {14, -5, 2}, {11, -4, 1}, {8, -3, 1}, {8, -2, 2}, {10, -1, 3}};
        for (int[] q : bacia) {
            c(P[q[2]], cx - q[0], yb + q[1], q[0] * 2, 1);
        }
        // torches at the ends of the steps, lit once their round is over
        for (int r = 0; r < g.R; r++) {
            for (int l = -1; l <= 1; l += 2) {
                float X = cx + l * (g.hw[r] - 6), y = g.topo[r];
                if (X < 6 || X > GW - 6) {
                    continue;
                }
                c(P[0], X - 3, y - 5, 7, 5);
                c(P[3], X - 3, y - 5, 7, 1);
                c(P[2], X - 2, y - 4, 5, 3);
                if (chave && (TorneioClient.visto > r || modo == Fase.GLORIA)) {
                    fogo(X + .5f, y - 4, 4, 12, BRASA, a.t + r * 333 + l * 90 + 500);
                }
            }
        }
        if (!chave) {
            for (int r = 0; r <= g.R; r++) {
                for (int i = 0; i < n >> r; i++) {
                    casa(g, r, i, null, passa((sobe - 420 - g.R * 70 - r * 60) / 200, 1.6f), false, 0, false, r == 0);
                }
            }
            return;
        }
        Map<Integer, Luta> an = new HashMap<>();
        lutas.forEach(q -> an.put(q.j, q));
        for (int r = 0; r < g.R; r++) {
            for (int j = 0; j < n >> r + 1; j++) {
                canais(g, r, j, r == TorneioClient.visto ? an.get(j) : null);
            }
        }
        if (modo == Fase.INTRUSO) {
            rachadura(g);
        }
        casas(g, an);
        if (modo == Fase.INTRUSO) {
            chegada(g);
        }
    }

    private void canais(Geo g, int r, int j, Luta q) {
        String k0 = quem(r, j * 2), k1 = quem(r, j * 2 + 1);
        if (k0 == null || k1 == null || modo == Fase.SORTEIO) {
            return;
        }
        int[][] R = {f(k0).r(), f(k1).r()};
        Canal cn = g.canal(r, j * 2);
        float meio = cn.meio();
        int v = venceu(r, j);
        if (v >= 0) {
            apagado(g, r, j * 2 + 1 - v, meio, R[1 - v]);
            corre(g, r, j * 2 + v, 0, 1, R[v]);
            return;
        }
        if (q != null && ct > q.ini) {
            float t = ct - q.ini, go = vai(t / CORRE) * meio, lt = t - CORRE;
            if (lt < q.dura) {
                // the two souls push each other in the middle of the channel
                float am = cn.lb() / cn.comp() * .34f, d = lt > 0 ? (sen(lt / 95) * .6f + sen(lt / 41) * .4f) * am * lim(lt / 200) + (q.v == 1 ? -1 : 1) * am * 1.2f * entra((lt - q.dura + 260) / 260) : 0;
                corre(g, r, j * 2, 0, go + Math.min(0, d), R[0]);
                corre(g, r, j * 2 + 1, 0, go - Math.max(0, d), R[1]);
                if (d > 0) {
                    corre(g, r, j * 2 + 1, meio - d, meio, R[0]);
                } else if (d < 0) {
                    corre(g, r, j * 2, meio + d, meio, R[1]);
                }
                if (lt > 0) {
                    ThreadLocalRandom w = ThreadLocalRandom.current();
                    int z = g.n == 32 ? 3 : 5;
                    for (int s = 0; s < z; s++) {
                        float an = w.nextFloat() * Mth.TWO_PI, D = w.nextFloat() * (z + 4);
                        luz(s % 2 == 1 ? BRANCO : R[s & 1][5], cx + cn.b() + d * cn.comp() + Mth.cos(an) * D - 1, cn.m() + Mth.sin(an) * D - 1, 2, 2, 1);
                    }
                }
            } else {
                float s = vai((lt - q.dura) / SOBE);
                apagado(g, r, j * 2 + 1 - q.v, meio, R[1 - q.v]);
                corre(g, r, j * 2 + q.v, 0, mix(meio, 1, s), R[q.v]);
                estalo(cx + cn.b(), cn.m(), (lt - q.dura) / 300, R[q.v], g.n == 32 ? .7f : 1.1f);
            }
            return;
        }
        if (r == TorneioClient.visto && modo == Fase.PRONTO && minhaLuta(r, j)) {
            for (int s = 0; s < 2; s++) {
                corre(g, r, j * 2 + s, 0, meio * (.62f + .3f * sen(a.t / 260 + s)), R[s]);
            }
        }
    }

    private static boolean minhaLuta(int r, int j) {
        int l = lugar(r, minha());
        return l >= 0 && l / 2 == j;
    }

    private void casas(Geo g, Map<Integer, Luta> an) {
        int visto = TorneioClient.visto;
        for (int r = 0; r <= g.R; r++) {
            for (int i = 0; i < g.n >> r; i++) {
                String k = quem(r, i);
                float x = cx + g.x(r, i), pop = 1, br = 0;
                if (r == 0 && modo == Fase.SORTEIO) {
                    float t = ct - cai[i];
                    if (t < 0) {
                        List<Ficha> l = X1Arte.fichas();
                        boolean gira = ct > 60;
                        casa(g, 0, i, gira ? l.get((int) (hash(i, (int) (ct / 70), 9) * .999f * l.size())).id() : null, 1, false, 0, false, false);
                        if (gira) {
                            c(TINTA, x - g.h[0] / 2f - 2, g.Y[0] - g.h[0] / 2f - 2, g.h[0] + 4, g.h[0] + 4, .35f);
                        }
                        continue;
                    }
                    estalo(x, g.Y[0], t / 420, f(k).r(), dono(k) >= 0 ? 1.6f : .6f);
                    casa(g, r, i, k, 1 + .45f * (1 - sai(t / 260)), false, 1 - lim(t / 300), true, false);
                    continue;
                }
                if (k == null && r == visto + 1 && an.containsKey(i)) {
                    Luta q = an.get(i);
                    float t = ct - q.fim() - SOBE;
                    if (t > 0) {
                        k = quem(r - 1, i * 2 + q.v);
                        pop = 1 + .5f * (1 - sai(t / 260));
                        br = 1 - lim(t / 320);
                        estalo(x, g.Y[r], t / 420, f(k).r(), 1.2f);
                    }
                }
                if (modo == Fase.INTRUSO && invadida(r, i) && ct >= BAT) {
                    k = TorneioClient.intruso;
                    pop = 1 + 1.6f * (1 - sai((ct - BAT) / 300));
                    br = 1 - lim((ct - BAT) / 500);
                }
                boolean morto = false, tag = false;
                if (k != null) {
                    int v = r < g.R ? venceu(r, i >> 1) : -1;
                    Luta q = r == visto ? an.get(i >> 1) : null;
                    boolean subiu = v >= 0;
                    if (v < 0 && q != null && ct > q.fim()) {
                        v = q.v;
                        subiu = ct > q.fim() + SOBE;
                    }
                    morto = v >= 0 && v != (i & 1);
                    tag = !subiu || morto;
                    if (modo == Fase.PRONTO && r == visto && minhaLuta(r, i >> 1)) {
                        br += .35f + .35f * sen(a.t / 200);
                        if (!k.equals(minha())) {
                            float h = g.h[r] / 2f + 5;
                            for (int s = -1; s <= 1; s += 2) {
                                for (int b = -1; b <= 1; b += 2) {
                                    luz(RIVAL, x + s * h - (s > 0 ? 5 : 0), g.Y[r] + b * h - (b > 0 ? 2 : 0), 5, 2, 1);
                                    luz(RIVAL, x + s * h - (s > 0 ? 2 : 0), g.Y[r] + b * h - (b > 0 ? 5 : 0), 2, 5, 1);
                                }
                            }
                        }
                    }
                    alvo("casa:" + r + "_" + i, x - g.h[r] / 2f - 1, g.Y[r] - g.h[r] / 2f - 1 - a.fora, g.h[r] + 2, g.h[r] + 2);
                }
                casa(g, r, i, k, pop, morto, br, tag, false);
            }
        }
    }

    // ---------------------------------------------------------------- the intruder: a final boss takes a bot's seat

    private float escuro() {
        return tela != Tela.CHAVE || modo != Fase.INTRUSO ? 0 : vai(ct / 900) * (1 - vai((ct - FIMI + 500) / 500));
    }

    private void raio(int[] R, float x0, float y0, float x1, float y1, int s, float al) {
        float x = x0, y = y0;
        for (int j = 0; y < y1; j++) {
            float Y = Math.min(y1, y + 5 + hash(j, s, 1) * 9), q = (Y - y0) / (y1 - y0), X = mix(x0, x1, q) + (Y < y1 ? (hash(j, s, 2) - .5f) * 34 * (1 - q * .5f) : 0);
            for (float k = y; k < Y; k++) {
                float z = mix(x, X, (k - y) / (Y - y));
                luz(R[5], z - 3, k, 6, 1, al * .5f);
                luz(BRANCO, z - 1, k, 2.5f, 1, al);
            }
            x = X;
            y = Y;
        }
    }

    // Their shape, huge, behind the pyramid, on the side away from the seat about to fall.
    private void vulto() {
        float t = ct, q = vai((t - 500) / 1300), f = 1 - vai((t - FIMI + 700) / 600);
        if (q <= 0 || f <= 0) {
            return;
        }
        Ficha s = f(TorneioClient.intruso);
        int[] R = s.r();
        int l = TorneioClient.casa < 2 ? 1 : -1;
        float X = 320 + l * 222, Y = 428 + (1 - q) * 170;
        for (int j = 0; j < 7; j++) {
            int w = 150 - j * 19;
            for (int i = 0; i < w; i += 4) {
                c(R[j > 4 ? 3 : 2], X - w / 2f + i, Y - 392 - j * 5 + sen(i * .16 + t / 170 + j) * 9, 4, 330, q * f * .13f);
            }
        }
        Modo m = new Modo().a(f).tinta(t < BAT ? 1 : 1 - sai((t - BAT) / 500) * .62f);
        m.cor = t < BAT ? mist(R[0], 0, .4f) : R[0];
        a.lutador(s.pele(), s.slim(), s.id(), s.alma().pose(), R, 0, X, Y, 11, l < 0 ? 26 : -26, Poses.CALMO, m);
    }

    // The stone cracks around the seat.
    private void rachadura(Geo g) {
        if (ct < BAT - 650) {
            return;
        }
        int r = TorneioClient.rodadas() - 2;
        int[] R = f(TorneioClient.intruso).r();
        float x = cx + g.x(r, TorneioClient.casa), y = g.Y[r], h = g.h[r], q = sai((ct - BAT + 650) / 500), n = ct > BAT ? 1.7f : 1;
        for (int j = 0; j < 9; j++) {
            float an = j / 9f * Mth.TWO_PI + hash(j, 41) * .6f, L = (16 + hash(j, 42) * 26) * q * n;
            for (float d = h / 2 - 2; d < h / 2 + L; d += 1.5f) {
                float w = sen(d * .7 + j * 3) * 2.2f, X = x + Mth.cos(an) * d - Mth.sin(an) * w, Y = y + Mth.sin(an) * d * .8f + Mth.cos(an) * w;
                c(0, X, Y, d < h / 2 + L * .5f ? 3 : 2, 2, .9f);
                if (ct > BAT) {
                    c(R[5], X + .5f, Y, 1, 1, .9f);
                }
            }
        }
    }

    // The lightning, the blow, and whoever was there flying away.
    private void chegada(Geo g) {
        int r = TorneioClient.rodadas() - 2, l = TorneioClient.casa < 2 ? -1 : 1;
        int[] R = f(TorneioClient.intruso).r();
        float t = ct - BAT, x = cx + g.x(r, TorneioClient.casa), y = g.Y[r], h = g.h[r];
        float[][] raios = {{-650, 3}, {-60, 9}, {240, 17}};
        for (float[] q : raios) {
            if (t > q[0] && t < q[0] + 220) {
                raio(R, x + (hash((int) q[1], 1) - .5f) * 120, -4, x, y - h / 2, (int) (q[1] + (t - q[0]) / 70), 1 - (t - q[0]) / 220);
            }
        }
        if (t <= 0) {
            treme = Math.max(treme, lim(ct / 1200) * 2.6f);
            return;
        }
        float q = t / 900;
        if (q < 1) {
            a.p.solta();
            a.p.ps.pushPose();
            a.p.ps.translate(x + l * q * 170, y - q * 150 + q * q * 330, 0);
            a.p.ps.mulPose(com.mojang.math.Axis.ZP.rotation(l * q * 9));
            a.cabeca(arte.cinza(f(TorneioClient.caiu).pele()), -h / 2, -h / 2, h, 1);
            a.p.solta();
            a.p.ps.popPose();
        }
        for (int k = 0; k < 3; k++) {
            estalo(x, y, (t - k * 130) / 620, R, 2.2f + k * .8f);
        }
        for (int j = 0; j < 16; j++) {
            float an = hash(j, 51) * Mth.TWO_PI, v = 40 + hash(j, 52) * 90, u = t / 800;
            if (u < 1) {
                luz(CEUS[ceuAgora()].p()[j % 2 == 1 ? 1 : 2], x + Mth.cos(an) * v * u, y + Mth.sin(an) * v * u * .6f - 60 * u + 190 * u * u, 4 + hash(j, 53) * 5, 4 + hash(j, 54) * 4, 1);
            }
        }
        treme = Math.max(treme, (1 - lim(t / 800)) * 16);
    }

    private void invasao() {
        painel(BASE);
        if (ct < BAT) {
            String s = tr("chegando");
            a.esc(pontos(s), 320 - a.p.larg(s + "...", 6, true) / 2 + sen(ct / 60) * 1.5f, BASE + 36, PAPEL, 6, -1, 1, true, -1);
            return;
        }
        float q = passa((ct - BAT - 250) / 320, 1.4f), x = (1 - q) * -220;
        if (ct < BAT + 250) {
            return;
        }
        Ficha s = f(TorneioClient.intruso);
        c(RIVAL, 150 + x, BASE + 18, 56, 56);
        c(s.r()[2], 152 + x, BASE + 20, 52, 52);
        a.cabeca(s.pele(), 154 + x, BASE + 22, 48, 1);
        a.esc(s.nome(), 222 + x, BASE + 24, PAPEL, a.cabe(s.nome(), 330, 7, 4), -1, 1, true, RIVAL);
        a.esc(tr("derrubou", f(TorneioClient.caiu).nome()), 222 + x, BASE + 48, 0xD6C4BE, 4, -1, 1, false, -1);
        a.esc(tr("tomou"), 222 + x, BASE + 61, 0xD6C4BE, 4, -1, 1, false, -1);
    }

    // The name of the soul under the mouse.
    private void dica() {
        if (hov == null || !hov.startsWith("casa:")) {
            return;
        }
        int m = hov.indexOf('_'), r = Integer.parseInt(hov.substring(5, m)), i = Integer.parseInt(hov.substring(m + 1));
        String k = r <= TorneioClient.rodadas() && modo != Fase.SORTEIO ? quem(r, i) : null;
        if (k == null) {
            return;
        }
        Geo g = geo(n());
        int q = dono(k);
        String t = f(k).nome() + (q >= 0 ? " (" + nomeJog(q) + ")" : intruso(k) ? " (" + tr("intruso") + ")" : "");
        float w = a.p.larg(t, 4, false) + 20, x = Mth.clamp(cx + g.x(r, i) - w / 2, 4 + a.lado, GW - w - 10 - a.lado), y = g.Y[r] - g.h[r] / 2f - (q >= 0 ? 33 : 22);
        a.placa(x, y, w, 17, TINTA);
        a.esc(t, x + 12, y + 4.6f, PAPEL, 4, -1, 1, false, -1);
    }

    // ---------------------------------------------------------------- the panel, the header and the buttons

    private static int rasgado(int x) {
        return Math.round(hash(x >> 2, 3, 8) * 3 + sen(x * .05) * 1.5f);
    }

    private void painel(float y) {
        for (int x = Math.floorDiv(a.x0, 2) * 2; x < a.x1; x += 2) {
            c(TINTA, x, y + rasgado(x), 2, fundo() - y + 8);
        }
    }

    // Where the buttons are drawn from: inside parado() the page is moved up, and so are they.
    private float acima;

    private void botao(String t, float x, float y, float w, float h, String id, int cor, int som, float k, boolean n, int tinta, boolean off) {
        boolean hv = hv(id) && !off;
        float s = hv ? 2 : 0;
        a.placa(x - 2, y + 3, w, h, off ? TINTA : som);
        a.placa(x - s, y - s / 2, w, h, off ? 0x342A2C : hv ? mist(cor, BRANCO, .6f) : cor);
        k = cabe(t, w - 8, k, 2, n);
        a.esc(t, x + w / 2 + h * .15f - s, y + h / 2 - k * 1.3f - s / 2, off ? 0x786868 : hv ? TINTA : tinta, k, 0, 1, n, !hv && !off && tinta != TINTA ? TINTA : -1);
        if (!off) {
            alvo(id, x - 2, y - 2 - acima, w + h * .3f + 4, h + 6);
        }
    }

    private void escuro(String t, float x, float y, float w, float h, String id, float k) {
        botao(t, x, y, w, h, id, 0x3A2E30, TINTA, k, false, PAPEL, false);
    }

    private float cabe(String s, float w, float k, float min, boolean n) {
        while (k > min && a.p.larg(s, k, n) > w) {
            k--;
        }
        return k;
    }

    private int pulsa(int cor) {
        return mist(cor, BRANCO, Math.max(0, sen(a.t / 280)) * .25f);
    }

    private void cabecalho(String t, String sub) {
        float e = sai(tempo(60, 300)), w = a.p.larg(t, 7, true) + 30, y = a.fora, x = a.lado;
        a.placa(x - 10 - (1 - e) * w, y + 10, w, 28, FERRO);
        a.placa(x - 13 - (1 - e) * w, y + 8, w, 28, TINTA);
        if (a.x0 < 0) {
            c(TINTA, a.x0, y + 8, -a.x0 + x, 28);
        }
        a.esc(t, x + 10 - (1 - e) * w, y + 13, PAPEL, 7, -1, 1, true, -1);
        if (!sub.isEmpty()) {
            float W = a.p.larg(sub, 4, false) + 26;
            if (a.x0 < 0) {
                // one strip from the edge of a wide window
                for (int j = 0; j < 16; j++) {
                    c(TINTA, a.x0, y + 40 + j, Math.max(0, x - 10 - (1 - e) * W + (16 - j) * .3f + W - a.x0), 1, .85f);
                }
            } else {
                a.placa(x - 10 - (1 - e) * W, y + 40, W, 16, TINTA, .85f, .3f);
            }
            a.esc(sub, x + 10 - (1 - e) * W, y + 44, OURO, 4, -1, 1, false, -1);
        }
    }

    // ---------------------------------------------------------------- 1: the soul

    private static boolean minhaAlmaPronta() {
        Jog eu = TorneioClient.mim();
        return TorneioClient.passo == Torneio.NA_SALA && !TorneioClient.dono() && eu != null && eu.pronto();
    }

    private void telaAlma() {
        Ficha s = f(TorneioClient.minha);
        float e = sai(tempo(0, 360));
        ceu();
        treme(() -> piramide(nasce));
        parado(() -> {
            if (deAlma >= 0 && deT < 170) {
                a.parado(deAlma, 0, 126 - sai(deT / 170) * 40, 258, 5.6f, 24, new Modo().a(1 - deT / 170).tinta(.6f));
            }
            if (deAlma < 0 || deT > 80) {
                float q = deAlma >= 0 ? passa((deT - 80) / 300, 1.6f) : passa(tempo(80, 360), 1.2f);
                a.parado(X1Arte.indice(s.id()), 0, 126 - (1 - q) * 140, 258, 5.6f, 24, new Modo().tinta(deAlma >= 0 ? 1 - (deT - 80) / 220 : 0).bt(deAlma >= 0 ? deT - 80 : 9999));
            }
            acima = a.fora;
            painel(254);
            float k = cabe(s.nome(), 250, 6, 4, true), w = a.p.larg(s.nome(), k, true) + 26, h = k * 3 + 5, q = deAlma >= 0 ? sai((deT - 60) / 240) : e;
            a.placa(-3 - (1 - q) * w, 232, w, h, s.r()[4]);
            a.placa(-6 - (1 - q) * w, 230, w, h, TINTA);
            a.esc(s.nome(), 12 - (1 - q) * w, 230 + h / 2 - k * 1.3f, PAPEL, k, -1, 1, true, -1);
            boolean pronto = minhaAlmaPronta();
            if (pronto) {
                espera(X1Arte.tr("esperando", TorneioClient.gente.getFirst().nome()));
                return;
            }
            a.esc(X1Arte.tr("divinas"), 10, 277, OURO);
            a.esc(X1Arte.tr("subalmas"), 10, 311, PAPEL);
            List<Ficha> l = X1Arte.fichas();
            int divs = (int) l.stream().filter(Ficha::divina).count();
            for (int i = 0; i < l.size(); i++) {
                boolean d = i < divs;
                cela(l.get(i), d ? 66 + i * 36 : 66 + (i - divs) * 24, d ? 270 : 310, d ? 28 : 18);
            }
            float X = 66 + divs * 36 + 6, Y = 284 - (hv("alma:") ? 2 : 0);
            c(hv("alma:") ? PAPEL : OURO, X - 1, Y - 1, 38, 38);
            a.esc("?", X + 18.6f, Y + 11, TINTA, 6, 0, 1, true, -1);
            alvo("alma:", X - 3, 279 - a.fora, 42, 45);
            boolean outra = hov != null && hov.length() > 5 && hov.startsWith("alma:") && !hov.equals("alma:" + s.id());
            int q2 = outra ? dono(hov.substring(5)) : -1;
            a.esc(outra ? f(hov.substring(5)).nome() + (q2 >= 0 && q2 != TorneioClient.eu ? " (" + nomeJog(q2) + ")" : "") : tr("tier"), 360, 342, outra ? PAPEL : CLARO, outra ? 4 : 3, 0, 1, false, -1);
            int q3 = dono(s.id());
            botao(tr("entrar"), 96, 334, 150, 22, "ok", pulsa(COR[Math.max(0, TorneioClient.eu)]), PAPEL, 7, true, BRANCO, q3 >= 0 && q3 != TorneioClient.eu);
        });
        acima = 0;
        cabecalho(tr("titulo"), X1Arte.tr("sua_alma"));
        botaoCanto(X1Arte.tr("voltar"), "sair");
    }

    private void cela(Ficha f, float x, float y, float t) {
        String id = "alma:" + f.id();
        int q = dono(f.id());
        boolean dela = q >= 0 && q != TorneioClient.eu, meu = TorneioClient.minha.equals(f.id()), h = hv(id) && !dela;
        float up = (meu ? 3 : 0) + (h ? 2 : 0), Y = y - up;
        if (dela) {
            c(COR[q], x - 2, Y - 2, t + 4, t + 4);
        } else if (meu || h) {
            c(h && !meu ? PAPEL : COR[TorneioClient.eu], x - 3, Y - 3, t + 6, t + 6 + up);
        } else {
            c(f.r()[2], x - 1, Y - 1, t + 2, t + 2);
        }
        a.cabeca(dela ? arte.cinza(f.pele()) : f.pele(), x, Y, t, 1);
        alvo(id, x - 3, y - 5 - a.fora, t + 6, t + 9);
    }

    // Everybody's souls, while somebody else has the word.
    private void espera(String s) {
        List<Jog> g = TorneioClient.gente;
        float w = 118, x = 320 - g.size() * w / 2;
        for (int k = 0; k < g.size(); k++) {
            Jog j = g.get(k);
            float X = x + k * w;
            c(COR[k], X, 274, 40, 40);
            boolean tem = !j.alma().isEmpty() && (j.pronto() || k == 0);
            if (tem) {
                Ficha f = f(j.alma());
                c(f.r()[2], X + 2, 276, 36, 36);
                a.cabeca(f.pele(), X + 2, 276, 36, 1);
            } else {
                c(0x2A2022, X + 2, 276, 36, 36);
                a.esc("?", X + 20.6f, 286, COR[k], 6, 0, 1, true, -1);
            }
            a.esc(a.p.cabeLinha(k == TorneioClient.eu ? X1Arte.tr("voce") : j.nome(), 70, 4, false), X + 46, 280, PAPEL, 4, -1, 1, false, -1);
            a.esc(j.pronto() || k == 0 && tem ? X1Arte.tr("pronto") : X1Arte.tr("escolhendo"), X + 46, 296, j.pronto() ? VERDE : CLARO);
        }
        a.esc(pontos(s), 320 - a.p.larg(s + "...", 5, true) / 2, 328, PAPEL, 5, -1, 1, true, -1);
        escuro(X1Arte.tr("voltar"), 540, 328, 76, 20, "muda", 3);
    }

    private String pontos(String s) {
        return s + ".".repeat(1 + (int) (a.t / 300) % 3);
    }

    private void botaoCanto(String t, String id) {
        float w = Math.max(44, a.p.larg(t) + 16);
        botao(t, GW - w - 12 - a.lado, 10 + a.fora, w, 16, id, TINTA, TINTA, 3, false, PAPEL, false);
    }

    // ---------------------------------------------------------------- 2: the size

    private int almas() {
        return switch (TorneioClient.filtro) {
            case Torneio.DIVINAS -> (int) X1Arte.fichas().stream().filter(Ficha::divina).count();
            case Torneio.SUBALMAS -> (int) X1Arte.fichas().stream().filter(f -> !f.divina()).count();
            default -> X1Arte.fichas().size();
        };
    }

    private boolean cabeChave(int n) {
        return almas() >= n;
    }

    // The friends whose soul is not chosen yet.
    private static String falta() {
        for (int k = 1; k < TorneioClient.gente.size(); k++) {
            if (!TorneioClient.gente.get(k).pronto()) {
                return TorneioClient.gente.get(k).nome();
            }
        }
        return "";
    }

    private void telaTamanho() {
        ceu();
        treme(() -> piramide(nasce));
        parado(() -> {
            acima = a.fora;
            float y0 = BASE + (1 - sai(tempo(60, 320))) * 110;
            painel(y0);
            for (int j = 0; j < 4; j++) {
                tamanho(TAMANHOS[j], 12 + j * 68, y0 + 12);
            }
            boolean todas = cabeChave(32);
            String quantas = todas ? tr("vitorias", Integer.numberOfTrailingZeros(TorneioClient.tam)) : tr(TorneioClient.filtro == Torneio.DIVINAS ? "so_divinas" : "so_subalmas", almas());
            a.esc(quantas, 12, y0 + 83, 0xC8B8AA);
            String[][] op = {{tr("almas"), tr("filtro" + TorneioClient.filtro), "filtro"}, {tr("rounds"), tr(TorneioClient.rounds > 1 ? "melhor3" : "um_so"), "rounds"},
                    {tr("destruicao"), X1Arte.tr(TorneioClient.quebra ? "ligada" : "desligada"), "quebra"}};
            for (int j = 0; j < 3; j++) {
                float y = y0 + 11 + j * 22;
                boolean h = hv(op[j][2]);
                a.placa(292, y, 150, 18, h ? PAPEL : 0x3A2E30);
                a.esc(op[j][0], 302, y + 5.5f, h ? TINTA : CLARO);
                a.esc(op[j][1], 438, y + 5.5f, h ? TINTA : PAPEL, 3, 1, 1, false, -1);
                alvo(op[j][2], 290, y - 2 - a.fora, 160, 21);
            }
            jogadores(y0);
            String f = falta();
            botao(esperando ? "..." : tr("sortear"), 468, y0 + 50, 150, 28, "sortear", pulsa(OURO), FERRO, 7, true, TINTA, esperando || !f.isEmpty());
        });
        acima = 0;
        cabecalho(tr("titulo"), tr("tamanho"));
        botaoCanto(X1Arte.tr("voltar"), "voltar");
    }

    private void tamanho(int n, float x, float y) {
        boolean on = TorneioClient.tam == n, ok = cabeChave(n), h = hv("tam:" + n) && ok;
        c(on ? PAPEL : h ? 0xC8B8AA : 0x46383A, x - 2, y - 2, 66, 66);
        c(on ? FERRO : 0x261C1E, x, y, 62, 62);
        // the little bracket
        int R = Integer.numberOfTrailingZeros(n), cor = on ? 0xFFB08C : ok ? 0x685658 : 0x3E3234;
        for (int r = 0; r < R; r++) {
            int q = n >> r;
            float gp = 54f / q, yy = y + 56 - r * 5;
            for (int i = 0; i < q; i++) {
                c(cor, x + 4 + gp * (i + .5f) - .5f, yy - 3, 1, 4);
                if (i % 2 == 0) {
                    c(cor, x + 4 + gp * (i + .5f) - .5f, yy - 3, gp + 1, 1);
                }
            }
        }
        a.esc("" + n, x + 31.5f, y + 6, ok ? on ? BRANCO : PAPEL : 0x5C4C4E, 8, 0, 1, true, TINTA);
        if (ok) {
            alvo("tam:" + n, x - 2, y - 2 - a.fora, 66, 66);
        }
    }

    private void jogadores(float y0) {
        a.esc(tr("jogadores"), 476, y0 + 10, CLARO);
        List<Jog> g = TorneioClient.gente;
        int n = Math.max(1, g.size());
        String dica = "";
        for (int k = 0; k < n; k++) {
            float x = 476 + k * 27;
            c(COR[k], x - 2, y0 + 20, 22, 22);
            if (k == 0) {
                a.cabeca(f(TorneioClient.minha).pele(), x, y0 + 22, 18, 1);
            } else {
                Jog j = g.get(k);
                a.cabeca(j.pronto() ? f(j.alma()).pele() : X1Menu.pele(j.nome()), x, y0 + 22, 18, 1);
                String id = "tira:" + j.nome();
                alvo(id, x - 2, y0 + 20 - a.fora, 22, 22);
                if (hv(id)) {
                    dica = tr("tirar", j.nome());
                }
            }
        }
        if (minecraft.level != null && n < Torneio.GENTE) {
            float x = 476 + n * 27;
            if (!chamado.isEmpty()) {
                c(CLARO, x - 2, y0 + 20, 22, 22, .5f + .4f * sen(a.t / 200));
                a.cabeca(X1Menu.pele(chamado), x, y0 + 22, 18, .6f);
                dica = dica.isEmpty() ? X1Arte.tr("esperando", chamado) : dica;
            } else {
                c(hv("mais") || lista ? PAPEL : VERDE, x - 2, y0 + 20, 22, 22);
                c(TINTA, x + 3.5f, y0 + 29.5f, 11, 3);
                c(TINTA, x + 7.5f, y0 + 25.5f, 3, 11);
                alvo("mais", x - 2, y0 + 20 - a.fora, 22, 22);
                if (hv("mais")) {
                    dica = X1Arte.tr("convidar");
                }
            }
        }
        String f = falta();
        if (dica.isEmpty() && !f.isEmpty()) {
            dica = tr("escolhe", f);
        }
        if (!dica.isEmpty()) {
            a.esc(dica, 634, y0 + 10, PAPEL, 3, 1, 1, false, -1);
        }
        if (lista) {
            mundo(y0);
        }
    }

    // Who else is in this world.
    private List<String> outros() {
        var con = minecraft.getConnection();
        if (con == null || minecraft.player == null) {
            return List.of();
        }
        Set<String> ja = new HashSet<>();
        ja.add(minecraft.player.getGameProfile().getName());
        TorneioClient.gente.forEach(j -> ja.add(j.nome()));
        return con.getOnlinePlayers().stream().map(i -> i.getProfile().getName()).filter(q -> !ja.contains(q)).sorted(String.CASE_INSENSITIVE_ORDER).limit(8).toList();
    }

    private void mundo(float y0) {
        List<String> l = outros();
        float x = 456, w = 170;
        if (l.isEmpty()) {
            List<String> t = a.p.quebra(X1Arte.tr("ninguem"), w - 18, 3, false);
            float h = t.size() * 11 + 12, y = y0 - h - 6;
            c(TINTA, x - 3, y - 3, w + 6, h + 6);
            c(PAPEL, x, y, w, h);
            for (int i = 0; i < t.size(); i++) {
                a.esc(t.get(i), x + 9, y + 7 + i * 11, TINTA);
            }
            return;
        }
        float h = l.size() * 22 + 18, y = y0 - h - 6;
        c(TINTA, x - 3, y - 3, w + 6, h + 6);
        c(PAPEL, x, y, w, h);
        a.esc(X1Arte.tr("no_mundo"), x + 8, y + 5, 0x78645C);
        for (int i = 0; i < l.size(); i++) {
            String id = "gente:" + l.get(i);
            float Y = y + 16 + i * 22;
            if (hv(id)) {
                c(OURO, x + 2, Y, w - 4, 21);
            }
            a.cabeca(X1Menu.pele(l.get(i)), x + 7, Y + 2, 16, 1);
            a.esc(a.p.cabeLinha(l.get(i), w - 40, 4, false), x + 30, Y + 6, TINTA, 4, -1, 1, false, -1);
            alvo(id, x + 2, Y - a.fora, w - 4, 21);
        }
    }

    // ---------------------------------------------------------------- 3: the bracket

    private static String campeao() {
        return TorneioClient.fases.getLast().getFirst();
    }

    private void telaChave() {
        int f = Math.max(1, faltam());
        if (slamT > 120 && slamT < 260) {
            treme = 6 * (1 - (slamT - 120) / 140);
        }
        if (modo == Fase.GLORIA) {
            treme = Math.max(0, 1 - ct / 700) * 12;
        }
        ceu();
        float ilha = modo == Fase.PRONTO && !TorneioClient.arena.isEmpty() ? sai((ct - 200) / 500) : 0;
        if (ilha > 0) {
            // the arena of the next fight, up in the sky
            treme(() -> {
                int i = X1Arte.indice(TorneioClient.arena);
                float y = 78 + sen(a.t / 900) * 2.5f + (1 - ilha) * 20;
                a.ilha(i, 556, y, .17f, false);
                a.ilha(i, 556, y, .17f, true);
            });
        }
        if (modo == Fase.INTRUSO) {
            a.cobre(0x06020E, escuro() * .78f);
            treme(this::vulto);
        }
        treme(() -> piramide(9999));
        parado(() -> {
            acima = a.fora;
            switch (modo) {
                case PRONTO -> cartaz();
                case SORTEIO -> {
                    painel(BASE);
                    String s = tr("sorteando");
                    a.esc(pontos(s), 320 - a.p.larg(s + "...", 6, true) / 2, BASE + 30, PAPEL, 6, -1, 1, true, -1);
                    a.esc(tr("acelerar"), 320, BASE + 62, CLARO, 3, 0, 1, false, -1);
                }
                case RESOLVE -> resultado();
                case INTRUSO -> invasao();
                case ESPERA -> {
                    painel(BASE);
                    if (!TorneioClient.segue || TorneioClient.vivos()) {
                        esperaAmigo();
                    }
                }
                case FORA -> fora();
                case GLORIA -> {
                    painel(BASE);
                    Ficha q = f(campeao());
                    a.titulo(q.nome(), 320, BASE + 46, a.cabe(q.nome(), 560, 12, 5), q.r()[4], q.r()[5], PAPEL, 1);
                }
            }
        });
        acima = 0;
        if (modo == Fase.GLORIA) {
            Geo g = geo(n());
            for (int k = 0; k < 3; k++) {
                estalo(cx, g.Y[g.R], (ct - k * 260) / 900, f(campeao()).r(), 4 + k);
            }
            if (ct < 160) {
                a.cobre(BRANCO, (1 - ct / 160) * .8f);
            }
        }
        if (modo == Fase.INTRUSO && ct > BAT && ct < BAT + 130) {
            a.cobre(BRANCO, (1 - (ct - BAT) / 130) * .85f);
        }
        boolean vivo = vivo();
        Jog eu = TorneioClient.mim();
        cabecalho(modo == Fase.GLORIA ? tr("campeao") : modo == Fase.INTRUSO && ct > BAT ? tr("intruso_") : tr("fase" + f),
                modo == Fase.GLORIA || modo == Fase.INTRUSO ? "" : modo == Fase.SORTEIO ? tr("sorteando") : !vivo && eu != null ? tr("caiu" + eu.saiu()) : f > 1 ? tr("faltam", f) : tr("titulo_vale"));
        if (modo != Fase.GLORIA) {
            botaoCanto(X1Arte.tr("sair"), "sair");
        }
        treme(this::acende);
        parado(this::dica);
        if (slamT < 1250) {
            float al = Math.min(slamT / 80, (1250 - slamT) / 200);
            a.titulo(slam, 320, slamY, Math.round(mix(22, 12, sai(slamT / 170))), OURO, 0xFFEEAA, PAPEL, lim(al));
        }
        if (confirma) {
            pergunta();
        }
    }

    // The next fight: each side in its soul's color.
    private void cartaz() {
        String eu = minha(), ele = rival(TorneioClient.visto);
        if (ele.isEmpty()) {
            return;
        }
        Ficha A = f(eu), B = f(ele);
        int o = Math.round((1 - passa(Math.min(ct, te - 120) / 360, 1.1f)) * 120);
        for (int y = BASE - 3; y + o < fundo(); y++) {
            float m0 = 226 + (GH - y) * .3f, m1 = 414 + (GH - y) * .3f, t = (y - BASE) / 96f;
            faixa(A.r(), a.x0, m0, y, o, t, a.x0, m0 - 110 - t * 30);
            faixa(B.r(), m1, a.x1, y, o, t, m1 + 110 + t * 30, a.x1);
            c(TINTA, m0 - 3, y + o, m1 - m0 + 6, 1);
        }
        for (int x = Math.floorDiv(a.x0, 2) * 2; x < a.x1; x += 2) {
            c(TINTA, x, BASE - 5 + rasgado(x) + o, 2, 4);
        }
        a.lutador(A.pele(), A.slim(), A.id(), A.alma().pose(), A.r(), 0, 50, BASE + 206 + o, 6.2f, 26, Poses.CALMO, new Modo());
        a.lutador(B.pele(), B.slim(), B.id(), B.alma().pose(), B.r(), 1, 590, BASE + 206 + o, 6.2f, -26, Poses.CALMO, new Modo());
        for (int n = 0; n < 2; n++) {
            Ficha s = n == 0 ? A : B;
            int x = n == 0 ? 104 : 536, al = n == 0 ? -1 : 1, q = dono(s.id());
            List<String> l = a.p.quebra(s.nome(), 118, 5, true);
            for (int k = 0; k < l.size(); k++) {
                a.esc(l.get(k), x, BASE + 27 + k * 18 + o, BRANCO, 5, al, 1, true, TINTA);
            }
            String t = selo(s.id());
            float w = a.p.larg(t) + 12, y = BASE + 9 + o;
            c(TINTA, n == 1 ? x - w : x, y, w, 13);
            c(q >= 0 ? COR[q] : 0x78686C, n == 1 ? x - w + 1 : x + 1, y + 1, w - 2, 11);
            a.esc(t, n == 1 ? x - 6 : x + 6, y + 3, BRANCO, 3, al, 1, false, TINTA);
        }
        a.esc(tr("arena"), 328, BASE + 10 + o, OURO, 3, 0, 1, false, -1);
        List<String> l = a.p.quebra(I18n.get("arena.soulsbattlegrounds." + TorneioClient.arena), 166, 4, false);
        for (int k = 0; k < l.size(); k++) {
            a.esc(l.get(k), 326, BASE + 21 + k * 13 + o, PAPEL, 4, 0, 1, false, -1);
        }
        botao(tr("lutar"), 252, BASE + 55 + o, 136, 30, "lutar", pulsa(PAPEL), FERRO, 8, true, TINTA, false);
    }

    private void faixa(int[] r, float x0, float x1, int y, int o, float t, float m0, float m1) {
        c(r[3], x0, y + o, x1 - x0, 1);
        c(r[4], m0, y + o, m1 - m0, 1);
        if (y % 4 == 0) {
            int z = t > .45f ? 2 : 1;
            for (int x = Mth.ceil(x0 / 6) * 6 + (y % 8 != 0 ? 3 : 0); x < x1 - 2; x += 6) {
                c(r[2], x, y + o, z, z);
            }
        }
    }

    private void resultado() {
        painel(BASE);
        int feitas = 0;
        Luta ag = null;
        for (Luta q : lutas) {
            if (ct > q.fim()) {
                feitas++;
            }
            if (ag == null && ct > q.ini && ct < q.fim() + SOBE + 200) {
                ag = q;
            }
        }
        if (lutas.isEmpty()) {
            return;
        }
        ag = ag == null ? lutas.getFirst() : ag;
        boolean ok = ct > ag.fim();
        for (int s = 0; s < 2; s++) {
            int l = s == 0 ? -1 : 1;
            Ficha k = f(quem(TorneioClient.visto, ag.j * 2 + s));
            boolean mt = ok && ag.v != s;
            float x = 320 + l * 34 - (s == 0 ? 40 : 0), X = x + (s == 0 ? -12 : 52);
            c(mt ? 0x3C3438 : k.r()[4], x - 2, BASE + 20, 44, 44);
            c(mt ? 0x2C2830 : k.r()[2], x, BASE + 22, 40, 40);
            a.cabeca(mt ? arte.cinza(k.pele()) : k.pele(), x, BASE + 22, 40, 1);
            a.esc(k.nome(), X, BASE + 30, mt ? 0x78686C : PAPEL, a.cabe(k.nome(), 226, 5, 3), -l, 1, true, -1);
            if (ok) {
                a.esc(tr(mt ? "fora" : "avanca"), X, BASE + 48, mt ? 0x965A5A : VERDE, 4, -l, 1, false, -1);
            }
        }
        a.esc("x", 321, BASE + 33, OURO, 7, 0, 1, true, -1);
        a.esc(tr("luta_de", Math.min(feitas + 1, lutas.size()), lutas.size()), 320, BASE + 74, CLARO, 3, 0, 1, false, -1);
    }

    // Done with this round, or ready for a fight against a friend.
    private void esperaAmigo() {
        List<Jog> g = TorneioClient.gente;
        Jog eu = TorneioClient.mim();
        Jog ele = null;
        if (eu != null && eu.pronto()) {
            int q = dono(rival(TorneioClient.visto));
            ele = q < 0 ? null : g.get(q);
        }
        for (int k = 0; k < g.size() && ele == null; k++) {
            if (k != TorneioClient.eu && !g.get(k).fora() && !g.get(k).acabou()) {
                ele = g.get(k);
            }
        }
        if (ele == null) {
            return;
        }
        Ficha s = f(ele.alma());
        String t = X1Arte.tr("esperando", ele.nome());
        float w = a.p.larg(t + "...", 6, true) + 62, x = 320 - w / 2;
        c(COR[g.indexOf(ele)], x, BASE + 22, 48, 48);
        c(s.r()[2], x + 2, BASE + 24, 44, 44);
        a.cabeca(s.pele(), x + 2, BASE + 24, 44, 1);
        a.esc(pontos(t), x + 62, BASE + 30, PAPEL, 6, -1, 1, true, -1);
        a.esc(tr(eu != null && eu.pronto() ? "vai_lutar" : "ainda_luta"), x + 62, BASE + 54, CLARO, 4, -1, 1, false, -1);
    }

    private void fora() {
        painel(BASE);
        Jog eu = TorneioClient.mim();
        if (eu == null) {
            return;
        }
        int r = TorneioClient.rodadas() - eu.saiu();
        String ele = rival(r);
        if (ele.isEmpty()) {
            return;
        }
        Ficha s = f(ele);
        c(s.r()[4], 28, BASE + 20, 52, 52);
        c(s.r()[2], 30, BASE + 22, 48, 48);
        a.cabeca(s.pele(), 30, BASE + 22, 48, 1);
        String t = tr("caiu" + eu.saiu());
        a.esc(t, 96, BASE + 20, PAPEL, a.cabe(t, 320, 7, 5), -1, 1, true, -1);
        a.esc(tr("levou", s.nome()), 96, BASE + 46, 0xD6C4BE, cabe(tr("levou", s.nome()), 324, 4, 3, false), -1, 1, false, -1);
        a.esc(tr("continua"), 96, BASE + 60, 0xAA9892);
        boolean vivos = TorneioClient.vivos();
        if (vivos) {
            Jog j = TorneioClient.gente.stream().filter(q -> !q.fora()).findFirst().orElse(eu);
            String e = X1Arte.tr("esperando", j.nome());
            a.esc(pontos(e), 524 - a.p.larg(e + "...", 5, true) / 2, BASE + 24, PAPEL, 5, -1, 1, true, -1);
        } else {
            botao(tr("ver"), 430, BASE + 14, 180, 28, "segue", pulsa(PAPEL), FERRO, 5, true, TINTA, false);
        }
        if (!vivos && TorneioClient.dono()) {
            escuro(tr("outro"), 430, BASE + 52, 104, 22, "novo", 3);
        }
        escuro(X1Arte.tr("sair"), 548, BASE + 52, 58, 22, "sair", 3);
    }

    // ---------------------------------------------------------------- 4: the champion

    // Whom the champion beat, in order; an intruder came late and starts with the one they took out.
    private static List<String> levou(String id) {
        List<String> l = new ArrayList<>();
        if (intruso(id)) {
            l.add(TorneioClient.caiu);
        }
        for (int r = 0; r < TorneioClient.rodadas(); r++) {
            int i = TorneioClient.fases.get(r).indexOf(id);
            if (i >= 0) {
                l.add(sabe(r, i ^ 1));
            }
        }
        return l;
    }

    private void telaCampeao() {
        String id = campeao();
        Ficha s = f(id);
        int[] R = s.r();
        int q = dono(id), rod = levou(id).size();
        a.cobre(CEUS[0].c()[1], 1);
        parado(() -> {
            // the moon behind them
            float k = Math.max(1.2f, Math.max((a.x1 - a.x0) / (float) GW, (a.y1 - a.y0 + a.fora * 2) / (float) GH) * 1.1f);
            a.p.imagem(arte.ceu(0), Math.min(-44.7f, a.x0), Math.min(-3.3f, a.y0), GW * k, GH * k, 1);
            float[][] v = {{.004f, 196}, {.008f, 222}};
            for (int f = 0; f < 2; f++) {
                float x = (a.t * v[f][0] + f * 210) % GW;
                for (int j = -1; j <= 1; j++) {
                    a.p.imagem(arte.nuvem(0, f), Math.round(x * a.p.S) / (float) a.p.S + j * GW, v[f][1], GW, 150, 1);
                }
            }
            float e = passa(tempo(60, 420), 1.1f);
            fogo(186, 322, 104, Math.round(300 * Mth.clamp(e, 0, 1.1f)), R, a.t * .8f);
            a.p.imagem(arte.muro(X1Arte.indice(id), R), Math.min(0, a.x0), 314, 392 - Math.min(0, a.x0), 70, 1);
            a.parado(X1Arte.indice(id), 0, 186, 318 - (1 - e) * 200, 7.4f, 20, new Modo().semAtras().semFx());
            for (int y = a.y0; y < fundo(); y++) {
                float x = Math.round(372 + X1Arte.dente(y, 4) + (180 - y) * .18f + (1 - sai(tempo(120, 380))) * 300);
                c(TINTA, x, y, a.x1 - x, 1);
                c(R[4], x - 5, y, 3, 1);
            }
        });
        parado(() -> {
            acima = a.fora;
            float al = lim(tempo(420, 120)), y0 = a.fora * .8f;
            a.titulo(tr("campeao"), 508, 44 + y0, a.cabe(tr("campeao"), 240, Math.round(mix(20, 11, sai(tempo(420, 200)))), 11), OURO, 0xFFF0AA, -1, al);
            List<String> l = a.p.quebra(s.nome(), 224, 6, true);
            for (int j = 0; j < l.size(); j++) {
                a.esc(l.get(j), 508, 70 + y0 + j * 20, PAPEL, 6, 0, al, true, -1);
            }
            float yy = 76 + y0 + l.size() * 20;
            String t = selo(id);
            float w = a.p.larg(t, 4, false) + 16;
            a.placa(508 - w / 2 - 3, yy, w, 16, q >= 0 ? COR[q] : 0x5C5054, al, .3f);
            a.esc(t, 508, yy + 4, BRANCO, 4, 0, al, false, TINTA);
            // whom the champion took on the way
            List<String> levou = levou(id);
            a.esc(tr("levadas"), 508, yy + 28, CLARO, 3, 0, lim(tempo(600, 200)), false, -1);
            for (int r = 0; r < rod; r++) {
                String o = levou.get(r);
                float b = tempo(700 + r * 130, 240), h = 30 * passa(b, 1.8f), x = 508 - rod * 19 + r * 38 + 19;
                if (b <= 0) {
                    continue;
                }
                int d = dono(o);
                boolean fim = r == rod - 1;
                c(d >= 0 ? COR[d] : fim ? OURO : f(o).r()[4], x - h / 2 - 2, yy + 59 - h / 2 - 2, h + 4, h + 4);
                c(f(o).r()[2], x - h / 2, yy + 59 - h / 2, h, h);
                a.cabeca(f(o).pele(), x - h / 2, yy + 59 - h / 2, h, 1);
                if (fim) {
                    a.esc(tr("final"), x, yy + 80, OURO, 3, 0, 1, false, -1);
                }
            }
            Jog eu = TorneioClient.mim();
            if (q != TorneioClient.eu) {
                a.esc(eu == null ? "" : tr("caiu" + eu.saiu()), 508, yy + 94, 0xD6968C, 3, 0, al, false, -1);
            } else {
                int sg = TorneioClient.tempo;
                a.esc(sg > 0 ? tr("vitorias_em", rod, sg / 60 + ":" + (sg % 60 < 10 ? "0" : "") + sg % 60) : tr("seguidas", rod), 508, yy + 94, 0xC8B8AA, 3, 0, al, false, -1);
            }
            if (te > 1300) {
                if (TorneioClient.dono()) {
                    botao(tr("outro"), 418, 280, 176, 30, "novo", pulsa(PAPEL), R[3], 6, true, TINTA, false);
                    escuro(tr("trocar"), 404, 322, 104, 22, "almas", 4);
                    escuro(X1Arte.tr("sair"), 524, 322, 70, 22, "sair", 4);
                } else {
                    String e = X1Arte.tr("esperando", TorneioClient.gente.getFirst().nome());
                    a.esc(pontos(e), 508 - a.p.larg(e + "...", 4, false) / 2, 290, PAPEL, 4, -1, 1, false, -1);
                    escuro(X1Arte.tr("sair"), 468, 322, 80, 22, "sair", 4);
                }
            }
        });
        acima = 0;
    }

    // ---------------------------------------------------------------- mouse and keys

    private void escolhe(String id) {
        if (id.equals(TorneioClient.minha)) {
            return;
        }
        int q = dono(id);
        if (q >= 0 && q != TorneioClient.eu) {
            a.toca("fecha", -14);
            return;
        }
        deAlma = X1Arte.indice(TorneioClient.minha);
        deT = 0;
        TorneioClient.minha = id;
        a.toca(f(id).divina() ? "forca" : "clica", f(id).divina() ? -13 : -8);
    }

    private void muda(int n) {
        if (!cabeChave(n) || n == TorneioClient.tam) {
            return;
        }
        TorneioClient.tam = n;
        TorneioArte.adianta(n);
        nasce = 0;
        a.toca("grave", -9);
    }

    private void mostra(Tela t) {
        tela = t;
        te = 0;
        hov = null;
        mx = -1;
        lista = false;
    }

    private void aperta(String k) {
        if (rasgo >= 0 || a == null || esperando) {
            return;
        }
        if (confirma) {
            if ("sim".equals(k)) {
                confirma = false;
                sair();
            } else if ("fica".equals(k)) {
                confirma = false;
                a.toca("clica", -9);
            }
            return;
        }
        if (tela == Tela.CHAVE && (modo == Fase.SORTEIO || modo == Fase.RESOLVE || modo == Fase.INTRUSO) && !"sair".equals(k)) {
            pressa = true;
            return;
        }
        if (lista && (k == null || !k.startsWith("gente:"))) {
            lista = false;
            return;
        }
        if (k == null) {
            return;
        }
        if (k.startsWith("alma:")) {
            if (k.length() > 5) {
                escolhe(k.substring(5));
            } else {
                List<Ficha> l = new ArrayList<>(X1Arte.fichas());
                l.removeIf(f -> f.id().equals(TorneioClient.minha) || dono(f.id()) >= 0 && dono(f.id()) != TorneioClient.eu);
                escolhe(l.get(ThreadLocalRandom.current().nextInt(l.size())).id());
            }
        } else if (k.startsWith("tam:")) {
            muda(Integer.parseInt(k.substring(4)));
        } else if (k.startsWith("gente:")) {
            lista = false;
            a.toca("sobe", -9);
            TorneioClient.manda(Torneio.ALMA, TorneioClient.minha, 1);
            TorneioClient.manda(Torneio.CHAMAR, k.substring(6), 0);
        } else if (k.startsWith("tira:")) {
            a.toca("fecha", -9);
            TorneioClient.manda(Torneio.TIRAR, k.substring(5), 0);
        } else {
            tecla(k);
        }
    }

    private void tecla(String k) {
        switch (k) {
            case "ok" -> {
                int q = dono(TorneioClient.minha);
                if (q >= 0 && q != TorneioClient.eu) {
                    return;
                }
                a.toca("aco", -10);
                if (TorneioClient.passo == Torneio.NA_SALA) {
                    TorneioClient.manda(Torneio.ALMA, TorneioClient.minha, 1);
                }
                if (TorneioClient.dono()) {
                    mostra(Tela.TAMANHO);
                }
            }
            case "muda" -> {
                a.toca("fecha", -9);
                TorneioClient.manda(Torneio.ALMA, TorneioClient.minha, 0);
            }
            case "voltar" -> {
                a.toca("fecha", -9);
                mostra(Tela.ALMA);
            }
            case "filtro" -> {
                TorneioClient.filtro = (TorneioClient.filtro + 1) % 3;
                a.toca("clica", -9);
                if (!cabeChave(TorneioClient.tam)) {
                    muda(cabeChave(16) ? 16 : 8);
                }
            }
            case "rounds" -> {
                TorneioClient.rounds = 3 - TorneioClient.rounds;
                a.toca("clica", -9);
            }
            case "quebra" -> {
                TorneioClient.quebra = !TorneioClient.quebra;
                a.toca(TorneioClient.quebra ? "clica" : "fecha", -9);
            }
            case "mais" -> {
                lista = true;
                a.toca("clica", -10);
            }
            case "sortear" -> {
                if (falta().isEmpty()) {
                    a.toca("aco", -8);
                    if (minecraft.level == null) {
                        esperando = true;
                    }
                    TorneioClient.sorteia();
                }
            }
            case "lutar" -> {
                if (modo != Fase.PRONTO || TorneioClient.passo != Torneio.CHAVE) {
                    return;
                }
                a.toca("aco", -8);
                String ele = rival(TorneioClient.visto);
                if (dono(ele) < 0) {
                    // the X1's ink closes over the bracket, and its VS waits for the arena
                    X1Screen x = new X1Screen(this);
                    x.espera(minha(), ele);
                    minecraft.setScreen(x);
                }
                TorneioClient.manda(Torneio.LUTAR);
            }
            case "segue" -> {
                TorneioClient.segue = true;
                a.toca("aco", -9);
                TorneioClient.manda(Torneio.SEGUIR, "", TorneioClient.fase);
            }
            case "novo", "almas" -> {
                a.toca("clica", -9);
                TorneioClient.manda(Torneio.SALA);
                troca(k.equals("novo") ? Tela.TAMANHO : Tela.ALMA, () -> nasce = 0);
            }
            case "sair" -> {
                if (tela == Tela.CHAVE && vivo()) {
                    confirma = true;
                    confirmaT = 0;
                    a.toca("fecha", -9);
                } else {
                    sair();
                }
            }
            default -> {
            }
        }
    }

    // Leaving the bracket throws it away: asked first (Stark 2026-12-30: an ESC by mistake lost him a whole tournament). Whoever
    // is already out has nothing left to lose.
    private void pergunta() {
        areas.clear();
        hov = hv("fica") || hv("sim") ? hov : null;
        a.p.solta();
        a.cobre(TINTA, .72f * lim(confirmaT / 120));
        float w = 340, h = 122, x = 320 - w / 2, y = 180 - h / 2 - (1 - passa(confirmaT / 200, 1.4f)) * 24;
        c(TINTA, x - 4, y - 4, w + 8, h + 8);
        c(FERRO, x - 2, y - 2, w + 4, h + 4);
        c(0x2A2024, x, y, w, h);
        String t = tr("confirma"), s = tr("confirma_perde");
        a.esc(t, 320, y + 14, PAPEL, cabe(t, w - 24, 8, 4, true), 0, 1, true, TINTA);
        a.esc(s, 320, y + 44, 0xD6C4BE, cabe(s, w - 24, 4, 3, false), 0, 1, false, -1);
        botao(tr("confirma_fica"), x + 16, y + 74, 186, 30, "fica", pulsa(PAPEL), FERRO, 6, true, TINTA, false);
        escuro(X1Arte.tr("sair"), x + 224, y + 78, 88, 22, "sim", 4);
    }

    private void sair() {
        if (saindo) {
            return;
        }
        saindo = true;
        a.toca("fecha", -8);
        boolean x1 = X1Client.fase != 0;
        if (TorneioClient.passo != 0) {
            TorneioClient.manda(Torneio.SAIR);
        }
        if (!x1) {
            troca(Tela.JOGO, null);     // (else the X1's own ink takes the player home)
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int b) {
        if (b == 0 && a != null) {
            hov = acha(a.mouseX(), a.mouseY());
            aperta(hov);
        }
        return true;
    }

    private void anda(int dx, int dy) {
        if (rasgo >= 0 || esperando) {
            return;
        }
        if (tela == Tela.ALMA && !minhaAlmaPronta()) {
            List<Ficha> l = X1Arte.fichas();
            int divs = (int) l.stream().filter(Ficha::divina).count(), subs = l.size() - divs, i = X1Arte.indice(TorneioClient.minha), k = i;
            boolean em = i < divs;
            if (dy != 0) {
                k = em && dy > 0 ? divs + Math.min(subs - 1, Math.round((i * 36 + 14) / 24f)) : !em && dy < 0 ? Math.min(divs - 1, Math.round((i - divs) * 24 / 36f)) : i;
            }
            for (int n = 0; n < l.size() && dx != 0; n++) {
                k = em ? Math.floorMod(k + dx, divs) : divs + Math.floorMod(k - divs + dx, subs);
                if (dono(l.get(k).id()) < 0 || dono(l.get(k).id()) == TorneioClient.eu) {
                    break;
                }
            }
            hov = null;
            escolhe(l.get(k).id());
        } else if (tela == Tela.TAMANHO && dx != 0) {
            int i = Integer.numberOfTrailingZeros(TorneioClient.tam) - 2 + dx;
            if (i >= 0 && i < 4) {
                muda(TAMANHOS[i]);
            }
        }
    }

    @Override
    public boolean keyPressed(int k, int scan, int mods) {
        if (a == null) {
            return true;
        }
        switch (k) {
            case GLFW.GLFW_KEY_ESCAPE -> {
                if (confirma) {
                    aperta("fica");
                } else if (lista) {
                    lista = false;
                } else if (tela == Tela.TAMANHO) {
                    aperta("voltar");
                } else if (minhaAlmaPronta() && tela == Tela.ALMA) {
                    aperta("muda");
                } else if (rasgo < 0 && modo != Fase.GLORIA || tela != Tela.CHAVE) {
                    aperta("sair");
                }
            }
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A -> anda(-1, 0);
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D -> anda(1, 0);
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_W -> anda(0, -1);
            case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_S -> anda(0, 1);
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE -> aperta(confirma ? "fica" : switch (tela) {
                case ALMA -> minhaAlmaPronta() ? null : "ok";
                case TAMANHO -> "sortear";
                case CAMPEAO -> te > 1300 && TorneioClient.dono() ? "novo" : null;
                default -> modo == Fase.PRONTO ? "lutar" : modo == Fase.FORA && !TorneioClient.vivos() ? "segue" : null;
            });
            case GLFW.GLFW_KEY_R -> {
                if (tela == Tela.ALMA && !minhaAlmaPronta()) {
                    aperta("alma:");
                }
            }
            default -> {
                return super.keyPressed(k, scan, mods);
            }
        }
        return true;
    }
}
