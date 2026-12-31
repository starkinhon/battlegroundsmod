// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Palco.hash;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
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
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.vai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntToDoubleFunction;

import com.mojang.math.Axis;
import com.starkinhon.battlegroundsmod.challenge.Gauntlet;
import com.starkinhon.battlegroundsmod.challenge.GauntletLuta;
import com.starkinhon.battlegroundsmod.challenge.X1;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.client.x1.GauntletArte.Fatia;
import com.starkinhon.battlegroundsmod.client.x1.GauntletClient.Gente;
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

// The Gauntlet's screens (preview modo-gauntlet, 2026-12-31): the lobby, where everyone has a slice of the wheel as wide as their
// chance of being the villain; the wheel turning twice, for who and for which villain; the heroes picking their SubAlma; the page
// of manga before the fight; and how it ended. Where it stands is the server's (GauntletClient.passo).
final class GauntletScreen extends Screen {
    private enum Tela { JOGO, LOBBY, RODA, HEROIS, VS, FIM }

    private record Area(String id, float x, float y, float w, float h) {
    }

    private record Hit(String id, int x, int y, int w, int h) {
    }

    private static final int FERRO = 0xE04030, CLARO = 0xBEAC9E, FUNDO = 0x3A2E30, AZUL = 0x4096FF;
    private static final List<String> VILOES = List.copyOf(GauntletLuta.EV.keySet());
    // the opening of the page before the fight, and how long it takes to open
    private static final float VSF = 3100, ABRE = 520;
    // the lens: middle of the wheel and its radius, in the lobby, turning and near
    private static final float[] LOBBY = {462, 172, 118}, LONGE = {320, 218, 152}, PERTO = {320, 470, 372};
    private static final Poses.P CAIDO = Poses.pose("raiz -78 0 0, sobe 0 3 -6, t 6 0 0, c 10 20 0, bd -9 12 2, be 9 15 -3, pd -4 0 1, pe 4 1 -2");

    private X1Arte a;
    private GauntletArte arte;
    private final List<Area> areas = new ArrayList<>();
    // the same in the game's own GUI units (the dev tools' mouse)
    private final List<Hit> hits = new ArrayList<>();
    private Tela tela = Tela.JOGO;
    // ms on this screen
    private float te, treme;
    private String hov;
    private float mx = -1, my = -1;
    private float rasgo = -1;
    private Tela rasgoTela;
    private boolean rasgoOk, saindo, esperando, lista;
    private int listaDe;
    private String aviso = "";
    private float avisoT = 9999;

    // the wheel: how it is turned, where it is, and the slice under the claw
    private float rot = .4f, rx = LOBBY[0], ry = LOBBY[1], rr = LOBBY[2], de, pino;
    private int ultima = -1, somPasso, som;
    private final List<Float> larguras = new ArrayList<>();
    // the soul this player is looking at, and when each hero's came
    private String minha = "";
    private static String costume = "";
    private final float[] chegou = new float[8];
    private final String[] eram = new String[8];
    private float vida;
    // the VS opening over the fight
    private float abre = -1;

    // comeco: opened by the player from the choice of the mode, under its ink.
    GauntletScreen(boolean comeco) {
        super(Component.translatable("screen.soulsbattlegrounds.gauntlet"));
        if (comeco) {
            tela = Tela.LOBBY;
            rasgo = 260;
            rasgoOk = true;
            rasgoTela = Tela.LOBBY;
            esperando = GauntletClient.passo == 0;
        }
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
            arte = new GauntletArte(a);
            GauntletArte.adianta(GauntletArte.CEU);
        }
        if (GauntletClient.tela != null && GauntletClient.tela != this) {
            GauntletClient.tela.fecha();
        }
        GauntletClient.tela = this;
        a.mede();
        if (rasgo < 0 && tela == Tela.JOGO) {
            tela = alvo();
            te = 0;
        }
    }

    // Nothing of the world shows behind it.
    boolean cobre() {
        return a != null && abre < 0 && tela != Tela.JOGO;
    }

    void fecha() {
        if (a != null) {
            arte.fecha();
            a.fecha();
            a = null;
            arte = null;
        }
    }

    static String tr(String k, Object... v) {
        return I18n.get("screen.soulsbattlegrounds.gauntlet." + k, v);
    }

    private static Ficha f(String id) {
        return X1Arte.ficha(X1Arte.indice(id));
    }

    // ---------------------------------------------------------------- where it stands

    // Which screen what the server said asks for.
    private static Tela alvo() {
        if (X1Client.gauntlet && X1Client.fase == X1.LOAD) {
            return Tela.VS;
        }
        return switch (GauntletClient.passo) {
            case Gauntlet.NA_SALA -> Tela.LOBBY;
            case Gauntlet.RODA_QUEM, Gauntlet.RODA_VILAO, Gauntlet.REVELA -> Tela.RODA;
            case Gauntlet.HEROIS -> Tela.HEROIS;
            case Gauntlet.LUTA -> Tela.VS;
            case Gauntlet.FIM -> Tela.FIM;
            default -> Tela.JOGO;
        };
    }

    void sync(int antes) {
        if (a == null) {
            return;
        }
        esperando = false;
        if (GauntletClient.passo == 0 && saindo) {
            return;
        }
        vaiPara(alvo());
    }

    private void vaiPara(Tela t) {
        Tela agora = rasgo >= 0 && !rasgoOk ? rasgoTela : tela;
        if (t == agora) {
            return;
        }
        if (t == Tela.RODA && agora == Tela.LOBBY && rasgo < 0) {
            // the same wheel: it only comes to the middle
            tela = t;
            te = 0;
            hov = null;
            lista = false;
            return;
        }
        troca(t);
    }

    // The X1 under it moved on.
    void x1(int antes) {
        if (a == null) {
            return;
        }
        if (GauntletClient.cobre()) {
            vaiPara(alvo());
        } else if (abre < 0 && (tela == Tela.VS || rasgo >= 0 && rasgoTela == Tela.VS)) {
            abre = 0;
        } else if (tela != Tela.VS) {
            onClose();
        }
    }

    private void troca(Tela t) {
        if (rasgo >= 0 && !rasgoOk) {
            rasgoTela = t;
            return;
        }
        rasgo = 0;
        rasgoOk = false;
        rasgoTela = t;
        a.toca("leque", -7, .95f);
    }

    void aviso(String qual, String quem) {
        if (a != null) {
            a.toca(qual.equals("entrou") || qual.equals("enviado") ? "liga" : "fecha", -8);
        }
        aviso = tr("aviso_" + qual, quem);
        avisoT = 0;
    }

    // ---------------------------------------------------------------- who is who

    private static List<Gente> gente() {
        return GauntletClient.gente;
    }

    // A place in the lobby as a color: the players' own ones, the bots' stones.
    private static int cor(int k) {
        int bots = 0;
        for (int i = 0; i < k; i++) {
            if (gente().get(i).bot()) {
                bots++;
            }
        }
        return GauntletArte.cor(gente().get(k).bot(), gente().get(k).bot() ? bots : k);
    }

    private static String nome(int k) {
        Gente g = gente().get(k);
        return k == GauntletClient.eu ? X1Arte.tr("voce") : g.bot() ? nomeBot(g.nome()) : g.nome();
    }

    static String nomeBot(String n) {
        return n.startsWith("Bot ") ? X1Arte.tr("bot") + n.substring(3) : n;
    }

    private void rosto(int k, float x, float y, float t) {
        Gente g = gente().get(k);
        a.cabeca(g.bot() ? arte.bot(g.nome()) : X1Menu.pele(g.nome()), x, y, t, 1);
    }

    private static List<Integer> herois() {
        List<Integer> l = new ArrayList<>();
        for (int k = 0; k < gente().size(); k++) {
            if (k != GauntletClient.quem) {
                l.add(k);
            }
        }
        return l;
    }

    private static boolean souV() {
        return GauntletClient.quem == GauntletClient.eu;
    }

    private static List<String> almas() {
        GauntletLuta.Ev e = GauntletLuta.EV.get(GauntletClient.vilao);
        return e == null ? List.of() : e.herois();
    }

    private static int dono(String alma) {
        for (int k : herois()) {
            if (gente().get(k).pronto() && gente().get(k).alma().equals(alma)) {
                return k;
            }
        }
        return -1;
    }

    static String relogio(int s) {
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    // ---------------------------------------------------------------- the clock

    private float tempo(float de, float dura) {
        return (te - de) / dura;
    }

    private void anda(float d) {
        if (rasgo < 0 || rasgoOk) {
            te += d;
        }
        avisoT += d;
        treme *= (float) Math.exp(-d / 110);
        if (rasgo >= 0) {
            rasgo += d;
            if (!rasgoOk && rasgo >= 260) {
                rasgoOk = true;
                tela = rasgoTela;
                te = 0;
                hov = null;
                mx = -1;
                lista = false;
                treme = 0;
                if (tela == Tela.HEROIS) {
                    vida = .7f * (gente().size() - 1);
                    minha = "";
                }
                if (tela == Tela.LOBBY) {
                    larguras.clear();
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
        if (abre >= 0 && tela == Tela.VS && te > VSF - 700 && (abre += d) > ABRE) {
            minecraft.setScreen(null);
            return;
        }
        roda(d);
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
        boolean atras = minecraft.screen != this;       // under the X1's ink
        if (a == null || atras && !(minecraft.screen instanceof X1Screen)) {
            return;
        }
        float nx = a.mouseX(), ny = a.mouseY();
        if (nx != mx || ny != my) {
            mx = nx;
            my = ny;
            String h = acha(nx, ny);
            if (h != null && !h.equals(hov)) {
                a.toca("passa", -17);
            }
            hov = h;
        }
        areas.clear();
        a.comeca(g);
        try {
            if (tela != Tela.JOGO) {
                a.p.ps.pushPose();
                a.p.ps.translate(treme > .3f ? sen(a.t * .09) * treme / 3 : 0, treme > .3f ? Mth.cos(a.t * .12f) * treme * .2f : 0, 0);
                switch (tela) {
                    case LOBBY -> telaLobby(d);
                    case RODA -> telaRoda(d);
                    case HEROIS -> telaHerois(d);
                    case VS -> telaVS();
                    case FIM -> telaFim();
                    default -> {
                    }
                }
                a.p.solta();
                a.p.ps.popPose();
                if (avisoT < 3600) {
                    float e = passa(avisoT / 260, 1.6f) * lim((3600 - avisoT) / 200), w = a.p.larg(aviso, 4, false) + 28;
                    a.placa(320 - w / 2 - 4, 44 + a.fora - (1 - e) * 80, w, 18, PAPEL);
                    a.esc(aviso, 320, 49 + a.fora - (1 - e) * 80, TINTA, 4, 0, 1, false, -1);
                }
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

    // What stands at the foot of the page goes up in a window a little shorter than it.
    private float pe() {
        return -a.fora;
    }

    private void botao(String t, float x, float y, float w, float h, String id, int cor, int som, float k, boolean n, int tinta, boolean off) {
        boolean hv = hv(id) && !off;
        float s = hv ? 2 : 0;
        a.placa(x - 2, y + 3, w, h, off ? TINTA : som);
        a.placa(x - s, y - s / 2, w, h, off ? 0x342A2C : hv ? mist(cor, BRANCO, .6f) : cor);
        while (k > 2 && a.p.larg(t, k, n) > w - 8) {
            k--;
        }
        a.esc(t, x + w / 2 + h * .15f - s, y + h / 2 - k * 1.3f - s / 2, off ? 0x786868 : hv ? TINTA : tinta, k, 0, 1, n, !hv && !off && tinta != TINTA ? TINTA : -1);
        if (!off) {
            alvo(id, x - 2, y - 2, w + h * .3f + 4, h + 6);
        }
    }

    private int pulsa(int cor) {
        return mist(cor, BRANCO, Math.max(0, sen(a.t / 280)) * .25f);
    }

    private void canto(String t, String id) {
        float w = Math.max(44, a.p.larg(t) + 16);
        botao(t, GW - w - 12 - a.lado, 10 + a.fora, w, 16, id, TINTA, TINTA, 3, false, PAPEL, false);
    }

    private static float rasgado(float x) {
        return Math.round(hash((int) x >> 2, 3, 8) * 3 + sen(x * .05) * 1.5f);
    }

    private void painel(int cor, float y) {
        for (int x = Math.floorDiv(a.x0, 2) * 2; x < a.x1; x += 2) {
            c(cor, x, y + rasgado(x), 2, a.y1 - y + 8);
        }
    }

    private void cabecalho(String t, String sub, int cor) {
        float e = sai(tempo(60, 300)), k = 7;
        while (k > 5 && a.p.larg(t, k, true) > 330) {
            k--;
        }
        float w = a.p.larg(t, k, true) + 30, y = a.fora, x = a.lado;
        a.placa(x - 10 - (1 - e) * w, y + 10, w, 28, cor);
        a.placa(x - 13 - (1 - e) * w, y + 8, w, 28, TINTA);
        if (a.x0 < 0) {
            c(TINTA, a.x0, y + 8, -a.x0 + x, 28);
        }
        a.esc(t, x + 10 - (1 - e) * w, y + 22 - k * 1.3f, PAPEL, k, -1, 1, true, -1);
        if (!sub.isEmpty()) {
            float W = a.p.larg(sub, 4, false) + 26;
            a.placa(x - 10 - (1 - e) * W, y + 40, W, 16, TINTA, .85f, .3f);
            if (a.x0 < 0) {
                c(TINTA, a.x0, y + 40, x - 10 - a.x0, 16, .85f);
            }
            a.esc(sub, x + 10 - (1 - e) * W, y + 44, OURO, 4, -1, 1, false, -1);
        }
    }

    private void slam(String s, float y, float t, int c, int l, float k) {
        float al = lim(t / 70);
        if (al <= 0) {
            return;
        }
        k = a.cabe(s, 600, k, 5);
        a.titulo(s, 320, y, Math.round(mix(k * 1.9f, k, sai(t / 170))), c, l, PAPEL, al);
    }

    private void riscos(float q, int cor, float cy) {
        if (q <= 0 || q >= 1) {
            return;
        }
        for (int j = 0; j < 46; j++) {
            float an = j / 46f * Mth.TWO_PI + hash(j, 1) * .12f, d = 120 + sai(q) * (150 + hash(j, 2) * 150), L = (1 - q) * (30 + hash(j, 3) * 50);
            for (int z = 0; z < L; z += 2) {
                float w = 4 * (1 - z / L) + 1;
                a.p.solto(j % 3 != 0 ? PAPEL : cor, 320 + Mth.cos(an) * (d + z) * 1.3f, cy + Mth.sin(an) * (d + z) * .8f, w, w, 1);
            }
        }
    }

    // ---------------------------------------------------------------- the wheel

    private boolean doVilao() {
        return tela == Tela.RODA && (GauntletClient.passo == Gauntlet.RODA_VILAO && noPasso() >= 0 || GauntletClient.passo == Gauntlet.REVELA);
    }

    private static float noPasso() {
        return GauntletClient.noPasso();
    }

    private List<Fatia> fatias(boolean viloes) {
        List<Fatia> l = new ArrayList<>();
        float x = 0;
        if (viloes) {
            for (String v : VILOES) {
                l.add(new Fatia(x, x += Mth.TWO_PI / VILOES.size(), f(v).r()));
            }
            return l;
        }
        float t = 0;
        for (float q : larguras) {
            t += q;
        }
        for (int k = 0; k < larguras.size() && k < gente().size(); k++) {
            l.add(new Fatia(x, x += Mth.TWO_PI * larguras.get(k) / Math.max(.001f, t), GauntletArte.tom(cor(k))));
        }
        return l;
    }

    private int naPonta(List<Fatia> l) {
        float an = GauntletArte.mod(-rot);
        for (int k = 0; k < l.size(); k++) {
            if (an < l.get(k).a1()) {
                return k;
            }
        }
        return 0;
    }

    // The slices going to their width, the wheel turning and the lens.
    private void roda(float d) {
        if (tela != Tela.LOBBY && tela != Tela.RODA) {
            return;
        }
        boolean novo = larguras.isEmpty();
        float tudo = 0;
        for (Gente g : gente()) {
            tudo += g.fatia();
        }
        while (larguras.size() > gente().size()) {
            larguras.removeLast();
        }
        while (larguras.size() < gente().size()) {
            larguras.add(0f);
        }
        for (int k = 0; k < larguras.size(); k++) {
            float q = gente().get(k).fatia() / tudo;
            larguras.set(k, novo || tela == Tela.RODA || Math.abs(q - larguras.get(k)) < .0008f ? q : larguras.get(k) + (q - larguras.get(k)) * Math.min(1, d / 110));
        }
        pino *= (float) Math.exp(-d / 70);
        float[] c = LOBBY;
        float t = noPasso();
        int passo = GauntletClient.passo;
        if (passo != somPasso) {
            somPasso = passo;
            som = 0;
        }
        if (tela == Tela.LOBBY || passo < Gauntlet.RODA_QUEM || passo > Gauntlet.REVELA) {
            rot = GauntletArte.mod(rot + d * .00016f);
        } else if (passo == Gauntlet.REVELA) {
            float cai = entra(t / 520);
            c = new float[] {320, 470 + cai * 330, 372};
        } else {
            boolean v = passo == Gauntlet.RODA_VILAO;
            List<Fatia> l = fatias(v);
            int certa = v ? VILOES.indexOf(GauntletClient.vilao) : GauntletClient.quem;
            float dura = (v ? Gauntlet.GIRO2 : Gauntlet.GIRO) * 50f, q = lim(t / dura);
            if (som == 0) {
                som = 1;
                de = GauntletArte.mod(rot);
                ultima = -1;
                a.toca("leque", -6);
            }
            if (certa >= 0 && certa < l.size() && q < 1) {
                Fatia s = l.get(certa);
                float para = Mth.TWO_PI * (v ? 5 : 6) - (s.a0() + (s.a1() - s.a0()) * GauntletClient.giro);
                rot = mix(de, para, 1 - (float) Math.pow(1 - q, 3.3));
                c = new float[3];
                for (int k = 0; k < 3; k++) {
                    c[k] = mix(LONGE[k], PERTO[k], vai((q - .3f) / .42f));
                }
                int n = naPonta(l);
                if (n != ultima) {
                    ultima = n;
                    pino = 1;
                    a.toca("clica", -13, .85f + .5f * (1 - q));
                }
            } else if (certa >= 0 && certa < l.size()) {
                Fatia s = l.get(certa);
                rot = GauntletArte.mod(-(s.a0() + (s.a1() - s.a0()) * GauntletClient.giro));
                float parou = t - dura;
                c = !v && parou > 2100 ? LONGE : PERTO;
                if (som == 1) {
                    som = 2;
                    pino = 1;
                    treme = 10;
                    a.toca("grave", -3);
                    a.toca("forcadv", -5);
                } else if (!v && som == 2 && parou > 2100) {
                    som = 3;
                    a.toca("leque", -6, .8f);
                }
            }
        }
        float k = Math.min(1, d / (passo == Gauntlet.RODA_QUEM || passo == Gauntlet.RODA_VILAO ? 90 : 150));
        rx += (c[0] - rx) * k;
        ry += (c[1] - ry) * k;
        rr += (c[2] - rr) * k;
    }

    private void pintaRoda() {
        if (ry - rr - 16 > a.y1) {
            return;
        }
        boolean v = doVilao();
        float virando = GauntletClient.passo == Gauntlet.RODA_QUEM && tela == Tela.RODA ? (noPasso() - Gauntlet.GIRO * 50 - 2100) / 700 : 0;
        List<Fatia> l = fatias(v), outra = virando > 0 ? fatias(true) : null;
        if (l.isEmpty()) {
            return;
        }
        arte.aro(rx, ry, rr, rot);
        a.p.solta();
        a.p.ps.pushPose();
        a.p.ps.translate(rx, ry, 0);
        a.p.ps.mulPose(Axis.ZP.rotation(rot));
        a.p.imagem(arte.disco(l, outra, vai(virando), rot), -rr, -rr, rr * 2, rr * 2, 1);
        for (int n = 0; n < (outra == null ? 1 : 2); n++) {
            List<Fatia> q = n == 0 ? l : outra;
            boolean deV = v || n == 1;
            for (int k = 0; k < q.size(); k++) {
                Fatia s = q.get(k);
                float m = (s.a0() + s.a1()) / 2, lg = s.a1() - s.a0(), an = GauntletArte.mod(m + rot);
                if (outra != null && an < vai(virando) * Mth.TWO_PI != (n == 1)) {
                    continue;
                }
                float dd = rr * .67f, t = Math.min(rr * .33f, 2 * dd * Mth.sin(Math.min(lg, 2) / 2) * .8f);
                if (t < 4) {
                    continue;
                }
                a.p.solta();
                a.p.ps.pushPose();
                a.p.ps.mulPose(Axis.ZP.rotation(m));
                a.p.ps.translate(0, -dd, 0);
                float b = t / 2 + 1.5f;
                a.p.solto(TINTA, -b, -b, b * 2, b * 2, 1);
                if (deV) {
                    a.cabeca(f(VILOES.get(k)).pele(), -t / 2, -t / 2, t, 1);
                } else {
                    rosto(k, -t / 2, -t / 2, t);
                }
                a.p.solta();
                a.p.ps.popPose();
            }
        }
        a.p.solta();
        a.p.ps.popPose();
        arte.garra(rx, ry - rr - 15, pino);
    }

    // ---------------------------------------------------------------- 1: the lobby

    private void telaLobby(float d) {
        arte.fundo(GauntletArte.CEU, 1, 0);
        arte.cavalete(rx, ry, rr);
        pintaRoda();
        cabecalho(tr("titulo"), tr("fatia"), FERRO);
        List<Gente> l = gente();
        float tudo = 0;
        for (Gente g : l) {
            tudo += g.fatia();
        }
        boolean meu = GauntletClient.dono();
        int n = l.size(), H = n > 5 ? 28 : 31;
        float x = 10 + a.lado, y0 = 66 + a.fora;
        for (int k = 0; k < n; k++) {
            Gente g = l.get(k);
            float e = sai(tempo(120 + k * 50, 280)), X = x - (1 - e) * 260, y = y0 + k * H, w = 222, h = H - 4;
            boolean convite = g.bot() && botAntes(k) < GauntletClient.chamados.size();
            int[] r = GauntletArte.tom(cor(k));
            c(TINTA, X - 2, y - 2, w + 4, h + 4);
            c(k == GauntletClient.eu ? 0x3C3032 : 0x2C2426, X, y, w, h);
            for (int j = 0; j < h; j++) {
                c(convite ? 0x54484A : r[4], X, y + j, 40 - j * .3f, 1);
                c(convite ? 0x54484A : r[3], X, y + j, 4, 1);
            }
            if (!convite) {
                rosto(k, X + 9, y + (h - 20) / 2, 20);
            }
            String nm = convite ? GauntletClient.chamados.get(botAntes(k)) : nome(k);
            a.esc(a.p.cabeLinha(nm, g.quer() ? 64 : 100, 4, false), X + 50, y + h / 2 - 5, convite ? 0x968682 : g.bot() ? 0xCCBEB2 : PAPEL, 4, -1, 1, false, -1);
            if (convite) {
                a.esc(tr("convidando"), X + w - 34, y + h / 2 - 4, 0xAA9A92, 3, 1, 1, false, -1);
            } else {
                if (g.quer()) {
                    a.esc(tr("quer_ser"), X + 118, y + h / 2 - 4, OURO);
                }
                a.esc(Math.round(g.fatia() / tudo * 100) + "%", X + w - 32, y + h / 2 - 5, mist(r[5], BRANCO, .3f), 4, 1, 1, false, -1);
            }
            if (k > 0 && meu) {
                boolean mais = g.bot() && !convite, ok = !mais || minecraft.level != null && jogadores() + GauntletClient.chamados.size() <= Gauntlet.AMIGOS;
                String id = "q" + k;
                float bx = X + w - 22, by = y + h / 2 - 8;
                if (ok) {
                    boolean hb = hv(id);
                    c(TINTA, bx - 1, by - 1, 18, 18);
                    c(hb ? PAPEL : mais ? VERDE : 0x6C585C, bx, by, 16, 16);
                    int q = hb || mais ? TINTA : PAPEL;
                    if (mais) {
                        c(q, bx + 3, by + 7, 10, 2);
                        c(q, bx + 7, by + 3, 2, 10);
                    } else {
                        for (int z = 0; z < 8; z++) {
                            c(q, bx + 4 + z, by + 4 + z, 2, 1);
                            c(q, bx + 11 - z, by + 4 + z, 2, 1);
                        }
                    }
                    alvo(id, bx - 3, by - 3, 22, 22);
                    if (hb) {
                        String t = tr(mais ? "chamar_amigo" : "tirar");
                        float W = a.p.larg(t) + 16;
                        a.placa(X + w + 6, y + h / 2 - 7, W, 15, PAPEL);
                        a.esc(t, X + w + 8 + W / 2, y + h / 2 - 3, TINTA, 3, 0, 1, false, -1);
                    }
                }
            }
        }
        // the choices
        float yb = 258 + pe();
        a.esc(tr("herois"), x + 2, yb + 6, PAPEL, 3, -1, 1, false, TINTA);
        for (int v = Gauntlet.MIN; v <= Gauntlet.MAX; v++) {
            boolean on = GauntletClient.herois == v, pode = meu && v >= jogadores() - 1;
            float X = x + 56 + (v - Gauntlet.MIN) * 28;
            c(TINTA, X - 2, yb - 2, 26, 22);
            c(on ? PAPEL : hv("h" + v) ? 0x96847C : FUNDO, X, yb, 22, 18);
            a.esc("" + v, X + 11.6f, yb + 4.5f, on ? TINTA : pode ? PAPEL : 0x786868, 4, 0, 1, true, -1);
            if (pode) {
                alvo("h" + v, X - 2, yb - 2, 26, 22);
            }
        }
        {
            boolean hv = hv("quebra");
            float X = x + 144, W = 80;
            c(TINTA, X - 2, yb - 2, W + 4, 22);
            c(hv ? PAPEL : FUNDO, X, yb, W, 18);
            a.esc(tr("destruicao"), X + 5, yb + 5.5f, hv ? TINTA : PAPEL);
            c(GauntletClient.quebra ? VERDE : 0x6E5A5E, X + W - 14, yb + 4, 10, 10);
            if (!GauntletClient.quebra) {
                for (int q = 0; q < 6; q++) {
                    c(PAPEL, X + W - 12 + q, yb + 6 + q, 1, 1);
                    c(PAPEL, X + W - 7 - q, yb + 6 + q, 1, 1);
                }
            }
            if (meu) {
                alvo("quebra", X - 2, yb - 2, W + 4, 22);
            }
        }
        {
            boolean on = !l.isEmpty() && l.get(Math.min(GauntletClient.eu, n - 1)).quer(), hv = hv("quer");
            float y = 284 + pe(), w = 222;
            c(TINTA, x, y - 2, w + 4, 24);
            c(hv ? PAPEL : FUNDO, x + 2, y, w, 20);
            a.esc(tr("quero"), x + 10, y + 5.5f, hv ? TINTA : PAPEL, 4, -1, 1, false, -1);
            c(TINTA, x + w - 36, y + 3, 34, 14);
            c(on ? VERDE : 0x6E5A5E, x + w - 35, y + 4, 32, 12);
            c(on ? BRANCO : 0xBEAEA6, on ? x + w - 17 : x + w - 34, y + 5, 13, 10);
            alvo("quer", x, y - 2, w + 4, 24);
        }
        if (meu) {
            botao(tr("girar"), 338, 318 + pe(), 240, 30, "girar", pulsa(OURO), FERRO, 7, true, TINTA, esperando || !GauntletClient.chamados.isEmpty());
        } else if (!l.isEmpty()) {
            String t = tr("espera_girar", l.getFirst().nome());
            Traco.rotulo(a, t, 458, 324 + pe(), 4, 0, PAPEL, TINTA);
        }
        canto(X1Arte.tr(meu ? "voltar" : "sair"), "sair");
        if (lista) {
            mundo(x + 186, y0 + listaDe * H);
        }
    }

    private static int botAntes(int k) {
        int n = 0;
        for (int i = 0; i < k; i++) {
            if (gente().get(i).bot()) {
                n++;
            }
        }
        return n;
    }

    private static int jogadores() {
        return (int) gente().stream().filter(g -> !g.bot()).count();
    }

    // Who else is in this world.
    private List<String> outros() {
        var con = minecraft.getConnection();
        if (con == null || minecraft.player == null) {
            return List.of();
        }
        Set<String> ja = new HashSet<>(GauntletClient.chamados);
        ja.add(minecraft.player.getGameProfile().getName());
        gente().forEach(j -> ja.add(j.nome()));
        return con.getOnlinePlayers().stream().map(i -> i.getProfile().getName()).filter(q -> !ja.contains(q)).sorted(String.CASE_INSENSITIVE_ORDER).limit(8).toList();
    }

    private void mundo(float x, float y) {
        List<String> l = outros();
        float w = 160;
        List<String> t = l.isEmpty() ? a.p.quebra(X1Arte.tr("ninguem"), w - 18, 3, false) : List.of();
        float h = l.isEmpty() ? t.size() * 11 + 12 : l.size() * 23 + 18;
        y = Math.min(y, GH - h - 12 - a.fora);
        c(TINTA, x - 3, y - 3, w + 6, h + 6);
        c(PAPEL, x, y, w, h);
        for (int i = 0; i < t.size(); i++) {
            a.esc(t.get(i), x + 9, y + 7 + i * 11, TINTA);
        }
        if (!l.isEmpty()) {
            a.esc(X1Arte.tr("no_mundo"), x + 8, y + 5, 0x78645C);
        }
        for (int i = 0; i < l.size(); i++) {
            String id = "gente:" + l.get(i);
            float Y = y + 15 + i * 23;
            if (hv(id)) {
                c(VERDE, x, Y, w, 22);
            }
            a.cabeca(X1Menu.pele(l.get(i)), x + 8, Y + 3, 16, 1);
            a.esc(a.p.cabeLinha(l.get(i), w - 40, 4, false), x + 32, Y + 6, TINTA, 4, -1, 1, false, -1);
            alvo(id, x, Y, w, 23);
        }
    }

    // ---------------------------------------------------------------- 2: the wheel turns

    private void telaRoda(float d) {
        int passo = GauntletClient.passo;
        float t = noPasso();
        boolean v = passo == Gauntlet.RODA_VILAO, revela = passo == Gauntlet.REVELA;
        arte.fundo(GauntletArte.CEU, 1, 0);
        if (ry < 330) {
            arte.cavalete(rx, ry, rr);
        }
        if (revela) {
            revela(t);
            return;
        }
        pintaRoda();
        float dura = (v ? Gauntlet.GIRO2 : Gauntlet.GIRO) * 50f;
        List<Fatia> l = fatias(v);
        int certa = v ? VILOES.indexOf(GauntletClient.vilao) : GauntletClient.quem, n = t < dura ? naPonta(l) : certa;
        if (n < 0 || n >= l.size()) {
            return;
        }
        if (t < dura) {
            String s = tr(v ? "qual" : "quem");
            float w = a.p.larg(s, 6, true) + 34, y = 14 + a.fora;
            a.placa(314 - w / 2, y, w, 25, TINTA);
            a.esc(s, 320, y + 6, PAPEL, 6, 0, 1, true, -1);
            float q = lim((t - 1900) / 500);
            if (q > 0) {
                String nm = v ? f(VILOES.get(n)).nome() : nome(n);
                float W = a.p.larg(nm, 6, true) + 40, Y = 324 + pe() + (1 - q) * 60;
                a.placa(320 - W / 2 - 6, Y + 2, W, 26, l.get(n).r()[4]);
                a.placa(320 - W / 2 - 9, Y, W, 26, TINTA);
                a.esc(nm, 320, Y + 6.5f, PAPEL, 6, 0, 1, true, -1);
            }
            return;
        }
        float q = t - dura;
        riscos(q / 360, l.get(n).r()[5], 230);
        if (q < 130) {
            a.cobre(BRANCO, (1 - q / 130) * .8f);
        }
        if (!v && q < 2100) {
            slam(souV() ? tr("voce_vilao") : tr("e_vilao", nome(n)), 300 + pe(), q, VERM, 0xFF966E, 13);
            if (q > 500) {
                String s = tr(souV() ? "todos_contra" : "voce_heroi");
                float w = a.p.larg(s, 4, false) + 30, al = lim((q - 500) / 120);
                a.placa(316 - w / 2, 330 + pe(), w, 18, TINTA, al, .3f);
                a.esc(s, 321, 335 + pe(), PAPEL, 4, 0, al, false, -1);
            }
        }
    }

    // The villain comes up from behind the wheel.
    private void revela(float t) {
        Ficha s = f(GauntletClient.vilao);
        int[] r = s.r();
        GauntletArte.adianta(r);
        float q = vai((t - 120) / 600);
        if (q > 0) {
            arte.fundo(r, q, 0);
        }
        ResourceLocation k = Traco.kanji(a.p, new Dono(s.alma().i(), s.id(), s.nome(), r, s.pele(), s.slim()), r[5]);
        if (k != null && t > 500) {
            a.p.imagem(k, 155, -34, 330, 330, lim((t - 500) / 400) * .5f);
        }
        if (t > 200) {
            float sobe = passa((t - 250) / 900, 1.1f);
            Modo m = new Modo().bt(Math.max(0, t - 900)).tinta(t < 1000 ? 1 : 1 - lim((t - 1000) / 320));
            m.cor = r[0];
            a.parado(X1Arte.indice(s.id()), 1, 320, 376 + (1 - sobe) * 330, 9.6f, -14, m);
        }
        pintaRoda();
        riscos((t - 1000) / 420, r[5], 170);
        if (t > 1000 && t < 1100) {
            a.cobre(BRANCO, (1 - (t - 1000) / 100) * .7f);
        }
        if (t < 1000) {
            treme = lim(t / 900) * 3;
        } else if (som < 9) {
            som = 9;
            treme = 11;
            a.toca("forcadv", 1, .8f);
            a.toca("aco", -5, .7f);
        }
        float e = sai((t - 1150) / 260);
        if (e <= 0) {
            return;
        }
        float dy = (1 - e) * 90 + pe();
        for (int x = Math.floorDiv(a.x0, 2) * 2; x < a.x1; x += 2) {
            c(TINTA, x, 284 + rasgado(x) + dy, 2, 90 + a.fora * 2);
        }
        a.titulo(s.nome(), 320, 286 + dy, a.cabe(s.nome(), 560, 11, 5), r[4], r[5], PAPEL, 1);
        a.esc(tr(s.id() + ".nome"), 320, 308 + dy, OURO, 5, 0, 1, false, -1);
        if (souV()) {
            boolean pode = !GauntletClient.trocou;
            botao(tr("fica"), pode ? 186 : 240, 326 + dy, 150, 26, "fica", pulsa(PAPEL), r[4], 5, true, TINTA, false);
            if (pode) {
                botao(tr("outra"), 358, 328 + dy, 122, 22, "outra", 0x46383A, TINTA, 4, false, PAPEL, false);
            }
            float falta = 1 - lim(t / 20000);
            c(mist(r[4], BRANCO, .2f), 320 - 150 * falta, 357 + dy, 300 * falta, 2);
        } else if (GauntletClient.quem >= 0) {
            String n = tr("vilao", nome(GauntletClient.quem));
            float w = a.p.larg(n, 4, false) + 26;
            a.placa(316 - w / 2, 330 + dy, w, 17, GauntletArte.tom(cor(GauntletClient.quem))[3]);
            a.esc(n, 321, 334.6f + dy, BRANCO, 4, 0, 1, false, TINTA);
        }
    }

    // ---------------------------------------------------------------- 3: the heroes

    private boolean souPronto() {
        return GauntletClient.eu >= 0 && GauntletClient.eu < gente().size() && gente().get(GauntletClient.eu).pronto();
    }

    private void telaHerois(float d) {
        Ficha s = f(GauntletClient.vilao);
        int[] r = s.r();
        List<Integer> h = herois();
        List<String> l = almas();
        if (minha.isEmpty() || !souPronto() && dono(minha) >= 0) {
            minha = l.contains(costume) && dono(costume) < 0 ? costume : l.stream().filter(q -> dono(q) < 0).findFirst().orElse(l.isEmpty() ? "" : l.getFirst());
        }
        float e = sai(tempo(0, 400));
        arte.fundo(r, 1, -40);
        a.parado(X1Arte.indice(s.id()), 1, 506, 392 + (1 - e) * 60, 9.2f, -20, new Modo());
        int n = h.size(), sp = n > 4 ? 62 : n > 3 ? 74 : 90;
        for (int i = 0; i < n; i++) {
            int k = h.get(i);
            Gente g = gente().get(k);
            boolean eu = k == GauntletClient.eu;
            float q = tempo(120 + i * 70, 340);
            if (q <= 0) {
                continue;
            }
            float X = 46 + i * sp + (eu ? 0 : 4) - (1 - passa(q, 1.2f)) * 200, y = eu ? 243 : 234, esc = eu ? 4.4f : 3.7f;
            String alma = g.pronto() ? g.alma() : eu ? minha : "";
            String antes = eram[i] == null ? "" : eram[i];
            if (!alma.equals(antes)) {
                eram[i] = alma;
                chegou[i] = te;
            }
            if (alma.isEmpty()) {
                Modo m = new Modo().tinta(1);
                m.cor = mist(r[1], 0, .35f);
                m.contorno = 0;
                a.lutador(g.bot() ? arte.bot(g.nome()) : X1Menu.pele(g.nome()), false, "", "", null, 0, X, y, esc, 22, Poses.CALMO, m);
            } else {
                float z = te - chegou[i];
                a.parado(X1Arte.indice(alma), 0, X - (1 - passa(z / 280, 1.6f)) * 40, y, esc, 22, new Modo().semFx().tinta(1 - lim(z / 220)));
            }
        }
        for (int i = 0; i < n; i++) {
            int k = h.get(i);
            Gente g = gente().get(k);
            String nm = nome(k);
            float X = 46 + i * sp, w = a.p.larg(nm) + (g.pronto() ? 26 : 16), y = 62 + i % 2 * 17 + a.fora;
            X = Math.max(X, w / 2 + 4);
            a.placa(X - w / 2 - 2, y, w, 14, g.bot() ? 0x5C504C : GauntletArte.tom(cor(k))[3]);
            a.esc(nm, X + 2 - (g.pronto() ? 5 : 0), y + 3.6f, BRANCO, 3, 0, 1, false, TINTA);
            if (g.pronto()) {
                float bx = X + w / 2 - 9;
                int[][] v = {{0, 4}, {1, 5}, {2, 6}, {3, 5}, {4, 4}, {5, 3}, {6, 2}};
                for (int[] q : v) {
                    c(0xAAFF96, bx + q[0], y + q[1], 1, 3);
                }
            }
        }
        cabecalho(tr(souV() ? "se_juntam" : "escolha"), tr(s.id() + ".nome"), r[3]);
        int seg = Mth.ceil(Math.max(0, Gauntlet.ESCOLHE / 20f - noPasso() / 1000));
        a.placa(346, 8 + a.fora, 38, 32, TINTA, 1, .1f);
        a.titulo("" + seg, 366, 24 + a.fora, 6, seg < 6 ? VERM : PAPEL, seg < 6 ? 0xFF8C78 : BRANCO, -1, 1);
        float dy = pe(), yb = 250 + dy;
        painel(TINTA, yb);
        vida += (.7f * n - vida) * Math.min(1, d / 200);
        {
            float x = 250, y = yb + 20, W = 374;
            a.esc(tr("vida"), x, y, PAPEL);
            a.esc("x" + String.format(java.util.Locale.ROOT, "%.1f", vida).replace('.', I18n.get("screen.soulsbattlegrounds.gauntlet.virgula").charAt(0)), x + W, y - 3, r[5], 5, 1, 1, true, -1);
            c(TINTA, x - 1, y + 12, W + 2, 10);
            c(0x463236, x, y + 13, W, 8);
            c(r[4], x, y + 13, W * lim(vida / 3.5f), 8);
            c(r[5], x, y + 13, W * lim(vida / 3.5f), 3);
            a.esc(tr("vida_cresce"), x, y + 26, CLARO, 3, -1, 1, false, -1);
        }
        a.esc(tr("subalmas", tr(s.id() + ".obra")), 14, yb + 22, OURO);
        boolean escolho = !souV() && !souPronto();
        float w = l.size() > 6 ? 31 : 36, t = l.size() > 6 ? 26 : 30;
        for (int j = 0; j < l.size(); j++) {
            String id = l.get(j);
            int de = dono(id);
            boolean meu = !souV() && id.equals(minha), hv = hv("r:" + id) && de < 0 && escolho;
            float up = (meu ? 3 : 0) + (hv ? 2 : 0), X = 14 + j * w, Y = yb + 40 - up;
            Ficha q = f(id);
            if (meu || hv) {
                c(hv && !meu ? PAPEL : AZUL, X - 3, Y - 3, t + 6, t + 6 + up);
            } else {
                float b = de >= 0 ? 2 : 1;
                c(de >= 0 ? cor(de) : q.r()[2], X - b, Y - b, t + b * 2, t + b * 2);
            }
            a.cabeca(de >= 0 && !meu ? arte.cinza(q.pele()) : q.pele(), X, Y, t, souV() ? .6f : 1);
            if (escolho) {
                alvo("r:" + id, X - 3, Y - 5, t + 6, t + 9);
            }
        }
        boolean todos = h.stream().allMatch(k -> gente().get(k).pronto());
        if (escolho) {
            String q = hov != null && hov.startsWith("r:") ? hov.substring(2) : minha;
            a.esc(q.isEmpty() ? "" : f(q).nome(), 16, yb + 91, PAPEL, 4, -1, 1, false, -1);
            botao(tr("confirmar"), 238, yb + 84, 166, 22, "pronto", pulsa(AZUL), PAPEL, 6, true, BRANCO, false);
        } else {
            String q = todos ? tr(souV() ? "eles_prontos" : "time_pronto") : souV() ? tr("espere") : tr("esperando",
                    String.join(", ", h.stream().filter(k -> !gente().get(k).pronto()).map(GauntletScreen::nome).toList()));
            a.esc(a.p.cabeLinha(q, 600, 4, false), 320, yb + 92, PAPEL, 4, 0, 1, false, -1);
        }
        canto(X1Arte.tr("sair"), "sair");
    }

    // ---------------------------------------------------------------- 4: a page of manga, each hero in their strip and the villain in the rest

    private void telaVS() {
        float v = te, ab = abre >= 0 && te > VSF - 700 ? entra(abre / ABRE) : 0, bate = lim((v - 1150) / 110), luz = v > 1160 ? (float) Math.exp(-(v - 1160) / 90) : 0;
        // the souls by their spots in the fight, once it is there
        List<Integer> h = herois();
        if (gente().isEmpty() || GauntletClient.quem < 0 || GauntletClient.quem >= gente().size() && !X1Client.gauntlet) {
            a.cobre(TINTA, 1);
            return;
        }
        int n = h.size();
        String vil = GauntletClient.vilao.isEmpty() ? "sukuna" : GauntletClient.vilao;
        int[] R = f(vil).r();
        if (v > 1160 && som != 20) {
            som = 20;
            treme = 10;
            a.toca("forcadv", -3);
            a.toca("aco", -8, .9f);
        }
        if (ab <= 0) {
            a.cobre(TINTA, 1);
        }
        IntToDoubleFunction meio = y -> 348 + (150 - y) * .24;
        float e = 1 - sai((v - 620) / 300), dx = (ab + e) * 480;
        int iv = X1Arte.indice(vil);
        a.fatia(iv, 464, 0, y -> Math.round(meio.applyAsDouble(y) + dente(y, 3) + 4 + dx), y -> a.x1);
        for (int y = a.y0; y < a.y1; y++) {
            float x = Math.round((float) meio.applyAsDouble(y) + dente(y, 3) + dx);
            c(TINTA, x - 1, y, 7, 1);
        }
        if (v > 620 && ab < 1) {
            float DX = dx, L = luz;
            a.entre((float) meio.applyAsDouble(0) + 4 + dx, (float) meio.applyAsDouble(GH) + 4 + dx, GW + 100, GW + 100,
                    () -> a.parado(iv, 1, 500 + DX + L * 6, 376, 8.8f, -24, new Modo().bt(v - 620).tinta(lim(1 - (v - 900) / 260))));
        }
        for (int j = 0; j < n; j++) {
            int J = j;
            Gente g = gente().get(h.get(j));
            float t0 = 80 + j * 110, q = 1 - sai((v - t0) / 260), dy = (q + ab) * (j % 2 == 1 ? GH + 40 : -GH - 40);
            if (q >= 1 || g.alma().isEmpty()) {
                continue;
            }
            int i = X1Arte.indice(g.alma());
            float passo = 326f / n;
            IntToDoubleFunction b0 = y -> J == 0 ? a.x0 : Math.round(J * passo + (150 - y) * .24 + dente(y, J + 9) * .5), b1 = y -> J == n - 1 ? Math.round(meio.applyAsDouble(y) + dente(y, 3) - 4)
                    : Math.round((J + 1) * passo + (150 - y) * .24 + dente(y, J + 10) * .5);
            float cx = (float) (Math.max(0, b0.applyAsDouble(210)) + b1.applyAsDouble(210)) / 2 + (j == 0 ? 6 : 0), esc = n > 4 ? 4.3f : n > 3 ? 4.8f : 5.6f;
            a.fatia(i, cx, dy, b0, b1);
            for (int y = a.y0; y < a.y1; y++) {
                c(TINTA, (float) b1.applyAsDouble(y) - 3, y + Math.round(dy), 6, 1);
            }
            float DY = dy, lado = 86.4f, x0 = j == 0 ? -100 : j * passo + 36, x1 = j == n - 1 ? 384 - 4 : (j + 1) * passo + 36, corre = dy * .24f;
            a.entre(j == 0 ? -100 : x0 + corre, j == 0 ? -100 : x0 - lado + corre, x1 + corre, x1 - lado + corre,
                    () -> a.parado(i, 0, cx, 286 + DY + J % 2 * 16, esc, 20, new Modo().semFx().tinta(lim(1 - (v - t0 - 120) / 240))));
            if (v > t0 + 260 && ab < .1f) {
                String nm = nome(h.get(j));
                float w = a.p.larg(nm) + 14, y = 314 + j % 2 * 18 + pe(), x = Math.max(w / 2 + 5, (float) (Math.max(0, b0.applyAsDouble(322)) + b1.applyAsDouble(322)) / 2);
                c(TINTA, x - w / 2 - 1, y, w + 2, 15);
                c(GauntletArte.tom(cor(h.get(j)))[3], x - w / 2, y + 1, w, 13);
                a.esc(nm, x, y + 4, BRANCO, 3, 0, 1, false, TINTA);
            }
        }
        float q = sai((v - 1300) / 260) * (1 - lim(ab * 4));
        if (q > 0) {
            String nm = f(vil).nome();
            float k = a.cabe(nm, 270, 8, 4), w = a.p.larg(nm, k, true) + 34, H = k * 3 + 10, x = GW - a.lado, y = 14 + a.fora;
            a.placa(x + 8 - w + (1 - q) * (w + 20), y + 4, w + 40, H, R[4]);
            a.placa(x + 12 - w + (1 - q) * (w + 20), y, w + 40, H, TINTA);
            a.esc(nm, x - 10 + (1 - q) * (w + 20), y + H / 2 - k * 1.3f, PAPEL, k, 1, 1, true, -1);
            int vk = Math.min(GauntletClient.quem, gente().size() - 1);
            String t = nome(vk);
            float W = a.p.larg(t, 4, false) + 22;
            a.placa(x - W - 2 + (1 - q) * 140, y + 6 + H, W + 40, 16, GauntletArte.tom(cor(vk))[3]);
            a.esc(t, x - 10 + (1 - q) * 140, y + 10.4f + H, BRANCO, 4, 1, 1, false, TINTA);
        }
        if (bate > 0 && ab < 1) {
            float k = mix(3, 1.35f, entra(bate)), al = lim(bate * 2) * (1 - ab);
            a.letrao('1', 368 + ab * 200, 150, k, R[4], R[5], PAPEL, al);
            a.letrao('V', 312, 176, k * .6f, VERM, 0xFF966E, PAPEL, al);
            a.letrao((char) ('0' + n), 258 - ab * 200, 204, k, AZUL, 0x96CEFF, PAPEL, al);
            riscos((v - 1260) / 420, R[5], 176);
        }
        if (luz > .04f) {
            a.cobre(PAPEL, luz * .5f);
        }
        if (v > VSF + 1200 && abre < 0) {
            String t = X1Arte.tr("preparando");
            float w = a.p.larg(t + "...", 4, false) + 24;
            a.placa(318 - w / 2, 256, w, 17, TINTA);
            a.esc(t + ".".repeat(1 + (int) (a.t / 300) % 3), 320 - w / 2 + 14, 260.5f, PAPEL, 4, -1, 1, false, -1);
        }
    }

    // ---------------------------------------------------------------- 5: how it ended

    private void telaFim() {
        List<Gente> l = gente();
        int quem = GauntletClient.quem;
        if (quem < 0 || quem >= l.size() || GauntletClient.vilao.isEmpty()) {
            a.cobre(TINTA, 1);
            canto(X1Arte.tr("sair"), "sair");
            return;
        }
        boolean V = GauntletClient.venceu, ganhei = souV() == V;
        Ficha s = f(GauntletClient.vilao);
        int[] r = s.r();
        List<Integer> h = herois(), mv = new ArrayList<>(h);
        mv.sort(Comparator.comparingInt((Integer k) -> l.get(k).dano()).reversed());
        int n = h.size();
        if (V) {
            arte.fundo(r, 1, -30);
            ResourceLocation k = Traco.kanji(a.p, new Dono(s.alma().i(), s.id(), s.nome(), r, s.pele(), s.slim()), r[5]);
            if (k != null) {
                a.p.imagem(k, 20, -24, 330, 330, .4f);
            }
            a.parado(X1Arte.indice(s.id()), 0, 184, 352 + (1 - passa(tempo(80, 420), 1.1f)) * 200, 8.2f, 16, new Modo().bt(te - 300));
            for (int i = 0; i < n; i++) {
                float q = tempo(500 + i * 110, 300);
                if (q <= 0) {
                    continue;
                }
                float an = -Mth.PI * (.08f + .84f * i / Math.max(1, n - 1)), x = 184 + Mth.cos(an) * 142, y = 196 + Mth.sin(an) * 140 + sen(a.t / 500 + i * 1.3) * 5;
                arte.apagado(f(l.get(h.get(i)).alma()).pele(), x, y, 28 * passa(q, 1.6f), r, a.t + i * 200);
            }
        } else {
            arte.fundo(GauntletArte.OUROR, 1, -30);
            ResourceLocation c = arte.chao(0);
            if (c != null) {
                a.p.imagem(c, 0, 300, GW, 60 + a.y1 - GH, 1);
                if (a.x0 < 0) {
                    a.p.imagem(c, -GW, 300, GW, 60 + a.y1 - GH, 1);
                }
            }
            float[][] pos = {{184, 322, 6.2f}, {92, 298, 4.7f}, {276, 298, 4.7f}, {34, 276, 3.9f}, {334, 276, 3.9f}};
            for (int i = n - 1; i >= 0; i--) {
                float q = tempo(80 + i * 100, 420);
                if (q > 0 && !l.get(mv.get(i)).alma().isEmpty()) {
                    a.parado(X1Arte.indice(l.get(mv.get(i)).alma()), 0, pos[i][0] - (1 - passa(q, 1.2f)) * 260, pos[i][1], pos[i][2], 20 - i * 2, new Modo().semFx());
                }
            }
            if (tempo(700, 200) > 0) {
                Modo m = new Modo().tinta(.25f).a(lim(tempo(700, 200)));
                m.contorno = 1;
                a.lutador(s.pele(), s.slim(), "", "", r, 1, 190, 356, 3.4f, -70, CAIDO, m);
            }
        }
        for (int y = a.y0; y < a.y1; y++) {
            float x = Math.round(378 + dente(y, 4) + (180 - y) * .12f + (1 - sai(tempo(120, 380))) * 320);
            c(TINTA, x, y, a.x1 - x + 1, 1);
            c(V ? r[4] : OURO, x - 5, y, 3, 1);
        }
        float c = 514, up = a.fora, e = lim(tempo(420, 120));
        a.titulo(tr(ganhei ? "vitoria" : "derrota"), c, 32 + up, Math.round(mix(20, 10, sai(tempo(420, 200)))), ganhei ? OURO : 0xD67868, ganhei ? 0xFFF0AA : 0xFFBEAA, -1, e);
        // the clock ran out with somebody still up
        boolean tempo = V && GauntletLuta.EV.get(s.id()).segundos() > 0 && GauntletClient.tempo >= GauntletLuta.EV.get(s.id()).segundos() - 1;
        a.esc(tr(V ? tempo ? "tempo_acabou" : "time_caiu" : s.id() + ".caiu"), c, 54 + up, PAPEL, 4, 0, lim(tempo(480, 160)), false, -1);
        String[][] q = {{tr("tempo"), relogio(GauntletClient.tempo)}, {tr("quedas"), "" + GauntletClient.quedas}, {tr("quem_bateu"), mv.isEmpty() ? "" : nome(mv.getFirst())}};
        for (int k = 0; k < 3; k++) {
            float al = lim(tempo(560 + k * 90, 160)), y = 72 + k * 17 + up;
            c(V ? 0x803C38 : OURO, 402, y + 2, 4, 11, al);
            a.esc(q[k][0], 412, y + 3.4f, 0xCCBEB2, 3, -1, al, false, -1);
            a.esc(q[k][1], 630, y + 3.4f, PAPEL, 3, 1, al, false, -1);
        }
        float y = 136 + up, H = n > 4 ? 19 : 21;
        a.esc(tr("ko"), 574, y - 10, CLARO, 3, 0, 1, false, -1);
        a.esc(tr("dano"), 630, y - 10, CLARO, 3, 1, 1, false, -1);
        List<Integer> ordem = new ArrayList<>(List.of(quem));
        ordem.addAll(h);
        for (int k = 0; k < ordem.size(); k++) {
            int i = ordem.get(k);
            Gente g = l.get(i);
            float al = lim(tempo(760 + k * 50, 160)), x = 397 - (y - 136 - up) * .12f;
            c(k == 0 ? mist(r[2], TINTA, .3f) : 0x2E2628, x, y, a.x1 - x, H - 2, al);
            c(cor(i), x, y, 3, H - 2, al);
            if (!g.alma().isEmpty()) {
                a.cabeca(f(g.alma()).pele(), x + 7, y + (H - 2) / 2 - 7, 14, al);
            }
            String nm = a.p.cabeLinha(nome(i), k == 0 ? 90 : 130, 3, false);
            a.esc(nm, x + 27, y + H / 2 - 5, i == GauntletClient.eu ? OURO : PAPEL, 3, -1, al, false, -1);
            if (k == 0) {
                a.esc(tr("vilao_"), x + 35 + a.p.larg(nm), y + H / 2 - 4, r[5], 3, -1, al, false, -1);
            }
            a.esc("" + g.ko(), 574, y + H / 2 - 5, PAPEL, 3, 0, al, false, -1);
            a.esc("" + g.dano(), 630, y + H / 2 - 5, PAPEL, 3, 1, al, false, -1);
            y += H + (k == 0 ? 4 : 0);
        }
        if (te > 1000) {
            float dy = pe();
            if (GauntletClient.dono()) {
                botao(tr("de_novo"), 424, 284 + dy, 176, 30, "girar", pulsa(OURO), FERRO, 6, true, TINTA, false);
                botao(tr("mudar"), 424, 326 + dy, 92, 20, "lobby", 0x46383A, TINTA, 4, false, PAPEL, false);
                botao(X1Arte.tr("sair"), 530, 326 + dy, 70, 20, "sair", 0x46383A, TINTA, 4, false, PAPEL, false);
            } else {
                a.esc(a.p.cabeLinha(tr("espera_girar", l.getFirst().nome()), 230, 3, false), 514, 296 + dy, CLARO, 3, 0, 1, false, -1);
                botao(X1Arte.tr("sair"), 474, 322 + dy, 80, 22, "sair", 0x46383A, TINTA, 4, false, PAPEL, false);
            }
        }
    }

    // ---------------------------------------------------------------- mouse and keys

    private void aperta(String k) {
        if (rasgo >= 0 || a == null) {
            return;
        }
        if (lista && (k == null || !k.startsWith("gente:"))) {
            lista = false;
            return;
        }
        if (k == null) {
            return;
        }
        if (k.startsWith("gente:")) {
            lista = false;
            a.toca("sobe", -9);
            GauntletClient.manda(Gauntlet.CHAMAR, k.substring(6), 0);
        } else if (k.startsWith("r:")) {
            if (dono(k.substring(2)) < 0) {
                minha = k.substring(2);
                a.toca("clica", -8);
            }
        } else if (k.startsWith("q")  && k.length() == 2) {
            int i = k.charAt(1) - '0';
            if (i >= gente().size()) {
                return;
            }
            if (!gente().get(i).bot()) {
                a.toca("fecha", -9);
                GauntletClient.manda(Gauntlet.TIRAR, gente().get(i).nome(), 0);
            } else if (botAntes(i) < GauntletClient.chamados.size()) {
                a.toca("fecha", -9);
                GauntletClient.manda(Gauntlet.TIRAR, GauntletClient.chamados.get(botAntes(i)), 0);
            } else {
                a.toca("clica", -10);
                lista = true;
                listaDe = i;
            }
        } else if (k.startsWith("h") && k.length() == 2) {
            a.toca("clica", -9);
            GauntletClient.manda(Gauntlet.TAMANHO, "", k.charAt(1) - '0');
        } else {
            switch (k) {
                case "quebra" -> {
                    a.toca(GauntletClient.quebra ? "fecha" : "clica", -9);
                    GauntletClient.manda(Gauntlet.QUEBRA, "", GauntletClient.quebra ? 0 : 1);
                }
                case "quer" -> {
                    if (GauntletClient.eu >= 0 && GauntletClient.eu < gente().size()) {
                        boolean q = !gente().get(GauntletClient.eu).quer();
                        a.toca(q ? "liga" : "fecha", -9);
                        GauntletClient.manda(Gauntlet.QUERO, "", q ? 1 : 0);
                    }
                }
                case "girar" -> {
                    a.toca("aco", -8);
                    GauntletClient.manda(Gauntlet.GIRAR);
                }
                case "fica" -> {
                    a.toca("aco", -8);
                    GauntletClient.manda(Gauntlet.FICA);
                }
                case "outra" -> {
                    a.toca("clica", -8);
                    GauntletClient.manda(Gauntlet.OUTRO);
                }
                case "pronto" -> {
                    a.toca("aco", -8);
                    costume = minha;
                    GauntletClient.manda(Gauntlet.ALMA, minha, 1);
                }
                case "lobby" -> {
                    a.toca("clica", -9);
                    GauntletClient.manda(Gauntlet.SALA);
                }
                case "sair" -> sair();
                default -> {
                }
            }
        }
    }

    private void sair() {
        if (saindo) {
            return;
        }
        saindo = true;
        a.toca("fecha", -8);
        GauntletClient.manda(Gauntlet.SAIR);
        troca(Tela.JOGO);
    }

    @Override
    public boolean mouseClicked(double x, double y, int b) {
        if (b == 0 && a != null) {
            hov = acha(a.mouseX(), a.mouseY());
            aperta(hov);
        }
        return true;
    }

    private void anda(int dx) {
        if (rasgo >= 0) {
            return;
        }
        if (tela == Tela.HEROIS && !souV() && !souPronto()) {
            List<String> l = almas();
            int i = l.indexOf(minha);
            for (int n = 0; n < l.size(); n++) {
                i = Math.floorMod(i + dx, l.size());
                if (dono(l.get(i)) < 0) {
                    break;
                }
            }
            hov = null;
            aperta("r:" + l.get(i));
        } else if (tela == Tela.LOBBY && GauntletClient.dono()) {
            int v = GauntletClient.herois + dx;
            if (v >= Gauntlet.MIN && v <= Gauntlet.MAX && v >= jogadores() - 1) {
                aperta("h" + v);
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
                if (lista) {
                    lista = false;
                } else if (tela == Tela.LOBBY || tela == Tela.HEROIS || tela == Tela.FIM) {
                    aperta("sair");
                }
            }
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A -> anda(-1);
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D -> anda(1);
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE -> aperta(switch (tela) {
                case LOBBY -> GauntletClient.dono() && GauntletClient.chamados.isEmpty() && !esperando ? "girar" : null;
                case RODA -> GauntletClient.passo == Gauntlet.REVELA && souV() && noPasso() > 1400 ? "fica" : null;
                case HEROIS -> !souV() && !souPronto() ? "pronto" : null;
                case FIM -> te > 1300 && GauntletClient.dono() ? "girar" : null;
                default -> null;
            });
            default -> {
                return super.keyPressed(k, scan, mods);
            }
        }
        return true;
    }
}
