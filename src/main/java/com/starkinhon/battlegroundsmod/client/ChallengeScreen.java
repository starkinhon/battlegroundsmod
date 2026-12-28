// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.challenge.ArenaParty;
import com.starkinhon.battlegroundsmod.challenge.ChallengeArenas;
import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.client.livro.Boneco;
import com.starkinhon.battlegroundsmod.client.livro.Ceu;
import com.starkinhon.battlegroundsmod.client.livro.Chefe;
import com.starkinhon.battlegroundsmod.client.livro.Correntes;
import com.starkinhon.battlegroundsmod.client.livro.Ilhas;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Pincel.Ponta;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.client.livro.Sons;
import com.starkinhon.battlegroundsmod.client.ui.BookData;
import com.starkinhon.battlegroundsmod.client.ui.BookData.Ch;
import com.starkinhon.battlegroundsmod.client.ui.BookData.Uni;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.Tiers;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

// The Livro dos Desafios (item/ChallengeBookItem), as in the web preview approved by Stark on 2026-12-27: every challenge is a
// flying island in miniature, made of its own arena's blocks, with the challenger standing on it. Universes on the left, the
// trail of islands of the open one at the bottom, and on the right a wall of earth in the challenger's color with who it is,
// its moves, what beating it gives, the best times and Lutar, held down. Holding it plays the VS, which stays on while the
// arena loads. A boss is only a shadow in chains until its SubAlmas are beaten; the first time the book opens after that, the
// chains break in front of the player. The last universe is the Modo Dungeons, a tower of arenas.
// Drawn in units of one pixel at interface size 3 whatever the GUI scale is (livro/Pincel), and every pose comes from the
// clock t, in ms.
public class ChallengeScreen extends Screen {
    private static final String K = "screen.soulsbattlegrounds.desafios.";
    private static final float TAU = Mth.TWO_PI;
    private static final int BRANCO = Pincel.BRANCO, TINTA = 0x0C0A12, VERM = 0xE82C2C, OURO = 0xFFCE4A;
    private static final String[] TECLAS = {"Z", "X", "C", "V", "B"};
    private static final int[] CINZA = Correntes.CINZA, NOITE = Alma.rampa(356, .62f);
    // width of the card on the right, and the opening: start, length and step between pieces of each part, in ms
    private static final int TW = 155;
    private static final float[] MONTA = {80, 620, 560}, BON = {1040, 360, 0}, PAR = {420, 520, 0}, TEX = {820, 300, 70}, UNI = {620, 240, 28}, TRI = {900, 260, 45};
    private static final float CRISTAL = 1380, FIM = 1750;
    // the VS: when the server is asked for the arena, where the clock waits for it, when the screen is all white, the end
    private static final float PEDE = 1600, ESPERA = 1840, CHEIO = 2560, LUTA = 3000;
    // where each player of the group lands, beside the challenger
    private static final float[][] LUG = {{30, -1}, {58, -13}, {66, 0}, {88, -7}};
    private static final String[] TORRE = {"kuririn", "shikamaru", "nanami", "gaara", "itadori", "madara", "gilgamesh"};
    private static final int[] DEGRAU = {0, 3, 1, 6, 4, 7, 2, 5, 1, 4, 6, 2, 0, 3, 5, 1, 4, 2, 6, 3, 1, 5};

    // A challenger as the screen shows it. i = its number in the whole book, u and pos = its universe and place in it.
    private record Des(int i, int u, int pos, Ch c, String nome, int[] r, String pose, ResourceLocation pele, boolean slim, ResourceLocation cristal, List<Golpe> golpes) {
        String id() {
            return c.id();
        }

        boolean chefe() {
            return c.boss();
        }
    }

    private record Golpe(String tecla, String nome, String desc, ResourceLocation icone) {
    }

    private record Premio(String nome, String desc, ResourceLocation cristal, ItemStack item, boolean ja) {
    }

    private record Nome(List<String> linhas, int k, float h) {
    }

    // What the mouse can hit: here in units, and in GUI units for the dev scripts (soulsdev TelaMouse).
    private record Area(String id, float x, float y, float w, float h) {
    }

    private record Hit(String id, int x, int y, int w, int h) {
    }

    // Where an island of the row is and how much the distance hides it.
    private record Lugar(float x, float y, float s, float h) {
    }

    // What the VS does to the picture right now.
    private record Forca(float abre, float zoom, float branco, float treme, float luz, float meio, float txt) {
    }

    private static final Forca PARADO = new Forca(0, 1, 0, 0, 0, 0, 0);

    // the challenger the player last chose, to open the book on it again
    private static String ultimo = "";

    private final String universeId;
    private final Pincel p = new Pincel();
    private final Ilhas ilhas = new Ilhas();
    private Ceu ceu;
    private Chefe chefe;
    private Correntes correntes;
    private Poses poses;
    private Pincel.Alvo corpo, vulto, mundo;
    private final List<Des> todos = new ArrayList<>();
    private final List<Uni> unis = new ArrayList<>();
    private final Map<String, Nome> nomes = new HashMap<>();
    private final List<Area> areas = new ArrayList<>();
    private final List<Hit> hits = new ArrayList<>();
    // drawn over everything else at the end of the frame: what the mouse is on
    private final List<Runnable> depois = new ArrayList<>();
    private String lingua = "";

    // the layout: the screen in units, the middle of the island and its feet, its size, the gap between universes
    private int S = 3, GW = 640, GH = 360, CX, PE, VU;
    private float Z, LX;
    // the card: how far each part goes down
    private int dT, dG, dR, dB, PX0, TX;
    private int[] FA = new int[5];

    // clock and state
    private long antes = -1;
    private float t, T;
    private boolean fechando;
    private int u, sel, NU;
    private int[] guarda;
    private float cu;
    private float[] cp;
    private float hold, giro, mx, my, sx, sy, nota, pousa, txt = 1, arrX, arrG;
    private int txS;
    // holding: 0 no, 1 mouse, 2 key
    private int seg;
    private boolean presa, arrasta, lista;
    private int rola;
    private String hov;
    private String[] notaS;
    private final float[][] tons = new float[7][];
    private int[] c = new int[7];
    // the last challenger the boss's presence was for
    private int cq = -9;
    // bosses just opened whose scene still has to play, who is on it, and who is kept locked until the chains break
    private final List<Integer> fila = new ArrayList<>();
    private int desI = -1, trava = -1;
    private float espera;
    // scenes played since the book opened: the 10th SubAlma opens many at once, and from the third on they go faster
    private int cenas;
    // invited just now: name -> when
    private final Map<String, Float> chama = new HashMap<>();

    // the VS (-1 = none); vs = the challenger, null in the Modo Dungeons
    private float luta = -1;
    private Ch vs;
    private boolean vsSent;
    // The arena is ready (the player is in it) or was refused (ChallengeArenas.start). Stark 2026-11-13: the VS stays on
    // while the arena loads and opens straight onto it, instead of closing into the world with "Arena carregando".
    private int vsReady;
    private long vsStart, vsReadyFirst = -1;
    private boolean vsWhite;

    public ChallengeScreen(String universe) {
        super(Component.translatable("screen.soulsbattlegrounds.challenges"));
        this.universeId = universe;
    }

    private static String tr(String key, Object... args) {
        return I18n.get(K + key, args);
    }

    private boolean inArena() {
        return minecraft.player != null && ChallengeArenas.isArena(minecraft.player.level().dimension());
    }

    // ---------------------------------------------------------------- arithmetic

    private static float lim(float v) {
        return Mth.clamp(v, 0, 1);
    }

    private static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float sai(float t) {
        t = 1 - lim(t);
        return 1 - t * t * t;
    }

    private static float entra(float t) {
        t = lim(t);
        return t * t * t;
    }

    private static float vai(float t) {
        t = lim(t);
        return t * t * (3 - 2 * t);
    }

    private static float passa(float t, float k) {
        t = lim(t) - 1;
        return 1 + (k + 1) * t * t * t + k * t * t;
    }

    private static float sin(double v) {
        return (float) Math.sin(v);
    }

    private static float cos(double v) {
        return (float) Math.cos(v);
    }

    private static float exp(float v) {
        return (float) Math.exp(v);
    }

    private static float hash(int x, int y) {
        return Palco.hash(x, y);
    }

    private static int mist(int a, int b, float t) {
        return Pincel.mist(a, b, t);
    }

    private float tempo(float[] par, int i) {
        return (T - par[0] - par[2] * i) / par[1];
    }

    private static String relogio(int s) {
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    // ---------------------------------------------------------------- setup

    @Override
    protected void init() {
        String l = minecraft.getLanguageManager().getSelected();
        if (todos.isEmpty() || !lingua.equals(l)) {
            lingua = l;
            monta();
        }
        nomes.clear();
        com.mojang.blaze3d.platform.Window w = minecraft.getWindow();
        int s = Math.max(1, Math.min(w.getWidth() / 620, w.getHeight() / 336));
        if (s != S || corpo == null) {
            S = s;
            p.S = S;
            soltaAlvos();
            corpo = new Pincel.Alvo(300, 300, S);
            vulto = new Pincel.Alvo(300, 300, S);
        }
        if (mundo != null) {
            mundo.apaga();
            mundo = null;
        }
        if (ceu == null) {
            ceu = new Ceu(p);
            chefe = new Chefe(p);
            correntes = new Correntes(p, chefe);
            poses = new Poses(p);
        }
        mede(Mth.ceil(w.getWidth() / (float) S), Mth.ceil(w.getHeight() / (float) S));
    }

    // The preview's 640 x 360, stretched or tightened to this window: pieces keep their size, the space between them changes.
    private void mede(int w, int h) {
        GW = w;
        GH = h;
        CX = GW / 2 - 84;
        PE = 212 + (GH - 360) / 2;
        float z = Mth.clamp(Math.min(GW / 640f, GH / 360f), .93f, 1.7f);
        Z = 1.22f * z;
        LX = 214 * z;
        VU = Math.max(440, Math.round(GH * 1.23f));
        PX0 = GW - 176;
        TX = GW - 163;
        int e = Mth.clamp(GH - 360, -24, 60), m = Math.max(0, GH - 420) / 2;
        dT = Math.round(8 + e * .2f) + m;
        dG = Math.round(35 + e * .45f) + m;
        dR = Math.round(55 + e * .7f) + m;
        dB = 83 + e + m;
        FA = new int[] {0, 115 + dG, 152 + dR, 201 + dB, GH};
    }

    private static String primeira(String s) {
        return Alma.limpa(s.split(" \\(| / ")[0]);
    }

    private void monta() {
        String antigo = todos.isEmpty() ? "" : sel >= 0 && sel < todos.size() ? todos.get(sel).id() : "";
        todos.clear();
        unis.clear();
        unis.addAll(BookData.unis());
        NU = unis.size();
        for (int k = 0; k < NU; k++) {
            List<Ch> cs = unis.get(k).desafios;
            for (int q = 0; q < cs.size(); q++) {
                Ch ch = cs.get(q);
                Power pw = Powers.get(ch.power());
                List<Golpe> gs = new ArrayList<>();
                for (BookData.Skill sk : ch.skills().stream().sorted(java.util.Comparator.comparingInt(BookData.Skill::key)).toList()) {
                    if (!sk.name().equals("???") && gs.size() < 5) {
                        gs.add(new Golpe(TECLAS[sk.key()], primeira(sk.name()), Alma.limpa(sk.desc().split("\n\n")[0]), pw == null ? null : SkillIcons.icon(pw, sk.slot())));
                    }
                }
                boolean tem = SoulSkins.exists(ch.power());
                todos.add(new Des(todos.size(), k, q, ch, Alma.limpa(ch.nome()), Alma.cores(ch.power()), Alma.pose(ch.power()),
                        tem ? SoulSkins.texture(ch.power()) : DefaultPlayerSkin.getDefaultTexture(), tem && SoulSkins.slim(ch.power()),
                        ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/item/soul_" + ch.power() + ".png"), gs));
            }
        }
        if (todos.isEmpty()) {
            return;
        }
        if (guarda != null) {
            // only the language changed: stay where it was
            todos.stream().filter(d -> d.id().equals(antigo)).findFirst().ifPresent(d -> sel = d.i);
            return;
        }
        guarda = new int[NU];
        cp = new float[NU];
        for (int k = 0; k < NU; k++) {
            int f = 0;
            List<Ch> cs = unis.get(k).desafios;
            for (int q = cs.size() - 1; q >= 0; q--) {
                if (!BookData.won(cs.get(q).id()) && !BookData.locked(cs.get(q))) {
                    f = q;
                }
            }
            guarda[k] = f;
        }
        for (String id : ChallengeArenas.clientOpened) {
            todos.stream().filter(d -> d.id().equals(id) && !BookData.locked(d.c)).findFirst().ifPresent(d -> fila.add(d.i));
        }
        espera = 350;
        int comeca = -1;
        for (Des d : todos) {
            if (d.id().equals(ultimo) || comeca < 0 && d.c.uni().id.equals(universeId) && d.pos == guarda[d.u]) {
                comeca = d.i;
            }
        }
        if (!fila.isEmpty()) {
            comeca = fila.get(0);
        }
        Des d = todos.get(comeca < 0 ? unis.get(0).desafios.isEmpty() ? 0 : guarda[0] : comeca);
        u = d.u;
        cu = u;
        guarda[u] = d.pos;
        sel = txS = d.i;
        for (int k = 0; k < NU; k++) {
            cp[k] = guarda[k];
        }
        int[] a = cores(alma());
        for (int i = 0; i < 7; i++) {
            tons[i] = new float[] {a[i] >> 16 & 255, a[i] >> 8 & 255, a[i] & 255};
        }
    }

    private void soltaAlvos() {
        for (Pincel.Alvo a : new Pincel.Alvo[] {corpo, vulto, mundo}) {
            if (a != null) {
                a.apaga();
            }
        }
        corpo = vulto = mundo = null;
    }

    @Override
    public void removed() {
        soltaAlvos();
        aura = corta(aura, 1);
        som.fecha();
        ilhas.fecha();
        if (ceu != null) {
            ceu.fecha();
            chefe.fecha();
            poses.fecha();
            ceu = null;
        }
        super.removed();
    }

    // ---------------------------------------------------------------- what the player did

    // The challenger open, or -1 in the Modo Dungeons.
    private int alma() {
        return u == NU ? -1 : sel;
    }

    private static boolean venceu(Des d) {
        return BookData.won(d.id());
    }

    private boolean preso(Des d) {
        return trava == d.i || fila.contains(d.i) || BookData.locked(d.c);
    }

    private int[] cores(int i) {
        return i < 0 ? NOITE : preso(todos.get(i)) ? CINZA : todos.get(i).r;
    }

    private boolean ehChefe(int i) {
        return i >= 0 && todos.get(i).chefe();
    }

    // Modo Difícil: the challenger comes at the player's tier when it was weaker (ChallengeArenas.fightTier).
    private int tier(Des d) {
        int meu = minecraft.player == null ? Tiers.HUMANO : Tiers.of(minecraft.player);
        return ChallengeArenas.clientHard ? Math.min(d.c.tier(), meu) : d.c.tier();
    }

    private boolean cena(Des d) {
        return correntes.des >= 0 && desI == d.i;
    }

    private boolean livre() {
        return correntes.des < 0 && luta < 0 && !fechando;
    }

    // ---------------------------------------------------------------- the clock

    private void passo(float d) {
        t += d;
        T = Mth.clamp(T + d * (fechando ? -2.4f : 1), 0, fechando ? FIM : FIM + 500);
        int a = alma();
        int[] al = cores(a);
        float k = 1 - exp(-d / 170);
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 3; j++) {
                tons[i][j] += ((al[i] >> 16 - j * 8 & 255) - tons[i][j]) * k;
            }
            c[i] = Math.round(tons[i][0]) << 16 | Math.round(tons[i][1]) << 8 | Math.round(tons[i][2]);
        }
        passoChefe(d, a);
        passoCena(d);
        sx += (Mth.clamp(mx / GW * 2 - 1, -1, 1) - sx) * (1 - exp(-d / 140));
        sy += (Mth.clamp(my / GH * 2 - 1, -1, 1) - sy) * (1 - exp(-d / 140));
        if (!arrasta) {
            giro *= exp(-d / 500);
        }
        correntes.nega = Math.max(0, correntes.nega - d / 420);
        cu = segue(cu, u, d, 190);
        for (int i = 0; i < NU; i++) {
            cp[i] = segue(cp[i], guarda[i], d, 170);
        }
        pousa += d;
        if (txS != a) {
            txt -= d / 110;
            if (txt <= 0) {
                txt = 0;
                txS = a;
            }
        } else {
            txt = Math.min(1, txt + d / 300);
        }
        boolean pode = livre() && T > TEX[0] && (a < 0 ? !inArena() : !preso(todos.get(a)));
        if (seg > 0 && pode) {
            hold = Math.min(1, hold + d / 800);
            if (hold >= 1) {
                comecaLuta(a);
            }
        } else if (luta < 0) {
            hold = Math.max(0, hold - d / 260);
        }
        if (luta >= 0) {
            passoLuta(d);
        }
        String[] n = dica();
        if (n != null) {
            notaS = n;
            nota = Math.min(1, nota + d / 110);
        } else {
            nota = Math.max(0, nota - d / 110);
        }
        chama.values().removeIf(q -> t - q > 20000);
        // the neighbours are read before they are needed
        if (u < NU) {
            for (int q : new int[] {0, 1, -1, 2, -2}) {
                int i = guarda[u] + q;
                if (i >= 0 && i < unis.get(u).desafios.size()) {
                    pega(de(u, i));
                }
            }
        }
    }

    private static float segue(float a, float b, float d, float v) {
        return Math.abs(b - a) < .0006f ? b : a + (b - a) * (1 - exp(-d / v));
    }

    // What the card tells about the move, the reward or the mode under the mouse: {over the title, title, text}.
    private String[] dica() {
        int a = alma();
        if (hov == null || a < 0) {
            return null;
        }
        Des d = todos.get(a);
        if (hov.equals("d:1")) {
            return new String[] {tr("modo_dificil"), tr("dificil_nome"), tr("dificil_desc")};
        }
        int n = hov.length() == 3 && Character.isDigit(hov.charAt(2)) ? hov.charAt(2) - '0' : -1;
        if (n < 0 || preso(d)) {
            return null;
        }
        if (hov.charAt(0) == 's' && n < d.golpes.size()) {
            Golpe g = d.golpes.get(n);
            return new String[] {tr("golpe", g.tecla), g.nome, g.desc};
        }
        List<Premio> ps = premios(d);
        return hov.charAt(0) == 'r' && n < ps.size() ? new String[] {tr("recompensa"), ps.get(n).nome, ps.get(n).desc} : null;
    }

    private List<Premio> premios(Des d) {
        boolean v = venceu(d);
        List<Premio> l = new ArrayList<>();
        l.add(new Premio(tr("alma_de", d.nome), tr(v ? "alma_sua" : "alma_derrote"), d.cristal, null, v));
        l.add(new Premio(tr("poder"), tr("poder_sub"), null, null, false));
        for (ItemStack i : d.c.itens()) {
            String n = primeira(i.getHoverName().getString());
            l.add(new Premio(i.getCount() > 1 ? n + " x" + i.getCount() : n, tr(v ? "item_ja" : "item_primeira"), null, i, v));
        }
        return l;
    }

    private void passoChefe(float d, int a) {
        chefe.t = correntes.t = t;
        chefe.c = c;
        if (cq != a) {
            cq = a;
            chefe.bt = -1;
        }
        boolean ok = ehChefe(a) && !fechando && T >= BON[0] + BON[1] && Math.abs(cu - u) < .04f && Math.abs(cp[u] - guarda[u]) < .05f;
        if (chefe.bt >= 0) {
            chefe.bt += d;
        } else if (ok) {
            chefe.bt = 0;
        }
        float alvo = chefe.bt >= 0 && !fechando ? preso(todos.get(a)) ? .5f : 1 : 0;
        chefe.cf += (alvo - chefe.cf) * (1 - exp(-d / (alvo > chefe.cf ? 120 : 70)));
        if (Math.abs(alvo - chefe.cf) < .004f) {
            chefe.cf = alvo;
        }
    }

    // A boss just opened: the camera goes to it, the chains pull, break, and only then it stops being a shadow.
    private void passoCena(float d) {
        if (correntes.des < 0) {
            if (!fila.isEmpty() && livre() && T > CRISTAL && (espera -= d) <= 0) {
                int i = fila.remove(0);
                espera = 500;
                cenas++;
                trava = i;
                desI = i;
                correntes.c = todos.get(i).r;
                escolhe(todos.get(i));
                lista = false;
                hov = null;
                seg = 0;
                hold = 0;
                cq = -9;
                txt = 0;
                correntes.des = 0;
            }
            return;
        }
        if (correntes.des < Correntes.QUEBRA && !(Math.abs(cu - u) < .03f && Math.abs(cp[u] - guarda[u]) < .04f)) {
            return;
        }
        float a = correntes.des;
        correntes.des += cenas > 2 ? d * 1.8f : d;
        if (a < Correntes.QUEBRA && correntes.des >= Correntes.QUEBRA) {
            trava = -1;
            chefe.bt = 0;
            txt = 0;
            String id = todos.get(desI).id();
            ChallengeArenas.clientOpened = ChallengeArenas.clientOpened.stream().filter(s -> !s.equals(id)).toList();
            PacketDistributor.sendToServer(new ModPayloads.OpenedBossSeen(id));
        }
        if (correntes.des > Correntes.FIM) {
            correntes.des = -1;
        }
    }

    // ---------------------------------------------------------------- sounds

    // Each boss's arrival: how loud the hit all of them share and its own sound are, in dB. Bills sleeps, and Saitama makes
    // no show of it.
    private static final Map<String, float[]> CHEGA = Map.of("bills", new float[] {-15, -6}, "saitama", new float[] {-9, -3},
            "makima", new float[] {-6, -3}, "aizen", new float[] {-5, -3});
    private static final float[] CHEGA_COMUM = {-4, -4};
    // Bills snores again after this long
    private static final float SONECA = 8168;

    private final Sons som = new Sons("desafios");
    private Sons.Som voz, aura, puxa, golpe, tensao, festa;
    private float sono;
    private int pes;
    // how everything was on the last frame: a sound plays when something changed
    private boolean aAberto, aFechando, aDuro, aLista, aSeg;
    private int aU = -1, aSel = -1, aGrupo, aChama;
    private float aBt = -1, aDes = -1, aLuta = -1, aNega;
    private String aHov;

    private static Sons.Som corta(Sons.Som s, float ms) {
        if (s != null) {
            s.corta(ms);
        }
        return null;
    }

    private void sons(float d) {
        som.passo(d);
        int a = alma(), chamados = chama.size(), grupo = ArenaParty.clientParty.size();
        Des q = a < 0 ? null : todos.get(a);
        boolean pr = q != null && preso(q), hard = ChallengeArenas.clientHard, puxando = seg > 0 && hold > 0 && luta < 0;
        float des = correntes.des, bt = chefe.bt;
        if (!aAberto) {
            aAberto = true;
            som.toca("abre_blocos", -5);
            aDuro = hard;
            aGrupo = grupo;
        } else if (fechando && !aFechando) {
            voz = corta(voz, 180);
            som.toca("fecha", -7);
        } else if (!fechando && (u != aU || sel != aSel)) {
            // from island to island, from universe to universe
            voz = corta(voz, 180);
            if (u == NU) {
                som.toca("torre", -6);
            } else if (u != aU) {
                som.toca("universo", -8, u > aU ? .94f : 1.08f, .02f, 0);
            } else {
                som.toca("ilha", -10, 1, .06f, 0);
            }
        }
        // a boss in front: the hit, its own sound, and the low presence while it stays
        boolean quebrou = des >= Correntes.QUEBRA && aDes >= 0 && aDes < Correntes.QUEBRA;
        if (q != null && bt >= 0 && (aBt < 0 || quebrou)) {
            if (!pr) {
                float[] v = CHEGA.getOrDefault(q.id(), CHEGA_COMUM);
                if (des < 0) {
                    som.toca("chefe", v[0]);
                }
                voz = som.toca("chefe_" + q.id(), v[1], 1, 0, des >= 0 ? 420 : 90);
                sono = t + SONECA;
            } else if (des < 0) {
                voz = som.toca("trancado", -6);
            }
        }
        boolean bills = q != null && q.id().equals("bills");
        if (bills && !pr && bt > 0 && luta < 0 && !fechando && hold == 0 && t > sono) {
            voz = som.toca("chefe_bills", -13);
            sono = t + SONECA;
        }
        float solto = ehChefe(a) && !pr && !bills ? chefe.cf : 0;
        if (solto > .02f && aura == null) {
            aura = som.volta("aura");
        }
        if (aura != null) {
            if (solto <= .02f) {
                aura = corta(aura, 200);
            } else {
                aura.volume(.14f * solto * (luta < 0 ? 1 : .4f));
            }
        }
        if (hov != null && !hov.equals(aHov) && !hov.equals("boneco")) {
            som.junto("passa", "srm".indexOf(hov.charAt(0)) >= 0 && hov.charAt(1) == ':' ? -20 : -17, 1, .05f, 40);
        }
        if (hard != aDuro) {
            som.toca(hard ? "duro" : "normal", hard ? -6 : -10);
        }
        if (lista != aLista && luta < 0 && !fechando) {
            som.toca("lista", -12, lista ? 1 : .85f);
        }
        if (chamados > aChama) {
            som.toca("chama", -14);
        }
        if (grupo != aGrupo) {
            som.toca(grupo > aGrupo ? "entrou" : "saiu", grupo > aGrupo ? -11 : -13);
        }
        if (correntes.nega > aNega) {
            som.junto("nega", -7, 1, .05f, 200);
        }
        // holding Lutar pulls the island; letting go gives it back; full, the VS starts. The clock of the VS waits for the
        // arena, so its sound is in two parts.
        if (luta >= 0 && aLuta < 0) {
            puxa = corta(puxa, 30);
            voz = corta(voz, 300);
            golpe = som.toca("luta", 0);
            pes = 0;
        } else if (puxando && !aSeg) {
            puxa = corta(puxa, 30);
            puxa = som.toca("segura", -6);
        } else if (!puxando && aSeg) {
            puxa = corta(puxa, 80);
            if (hold > .12f) {
                som.toca("solta", -9);
            }
        }
        if (luta > ESPERA && aLuta <= ESPERA && aLuta >= 0) {
            som.toca("luta_fim", 0);
        }
        while (luta >= 0 && vs != null && pes <= Math.min(grupo, LUG.length - 1) && luta >= 470 + pes * 110) {
            som.toca("pisa", -5 - pes, 1 + pes * .07f);
            pes++;
        }
        if (luta < 0 && aLuta >= 0 && aLuta < LUTA - 100) {
            golpe = corta(golpe, 200);
        }
        // a boss set free: the tension stops short in silence, and it bursts
        if (des > 0 && aDes <= 0 && des < Correntes.QUEBRA) {
            tensao = som.toca("destranca", -4, cenas > 2 ? 1.8f : 1);
        }
        if (quebrou) {
            tensao = corta(tensao, 20);
            festa = som.toca("estoura", -1);
        }
        if (des < 0 && aDes >= 0 && aDes < Correntes.FIM - 200) {
            tensao = corta(tensao, 50);
            festa = corta(festa, 300);
        }
        aFechando = fechando;
        aDuro = hard;
        aLista = lista;
        aSeg = puxando;
        aU = u;
        aSel = sel;
        aGrupo = grupo;
        aChama = chamados;
        aBt = bt;
        aDes = des;
        aLuta = luta;
        aNega = correntes.nega;
        aHov = hov;
    }

    // ---------------------------------------------------------------- the VS and the arena behind it

    private void comecaLuta(int a) {
        seg = 0;
        luta = 0;
        lista = false;
        hov = null;
        vs = a < 0 ? null : todos.get(a).c;
        vsSent = false;
        vsReady = 0;
        vsReadyFirst = -1;
        vsStart = Util.getMillis();
    }

    private void passoLuta(float d) {
        hold = Math.max(0, hold - d / 300);
        float antes = luta;
        luta += d;
        if (vs == null) {
            // the Modo Dungeons: the server is asked at the white, the same as /dungeons (challenge/Dungeon.start); the group
            // comes along and Normal or Caos is picked at the first arena
            if (luta >= 2340) {
                PacketDistributor.sendToServer(new ModPayloads.DungeonStart());
                some();
            }
            return;
        }
        if (luta >= PEDE && !vsSent) {
            vsSent = true;
            PacketDistributor.sendToServer(new ModPayloads.ChallengeStart(vs.id()));
        }
        if (luta > ESPERA && antes <= ESPERA && !(vsReady == 1 && arenaShown())) {
            luta = ESPERA;
            if (Util.getMillis() - vsStart > 45000) {
                // the server never answered (the arena failed to build): back to the world
                finishVS();
            }
        } else if (luta > LUTA) {
            finishVS();
        }
    }

    // The arena around the player is drawn (its chunks compiled), or 3 s passed since it said it was ready.
    private boolean arenaShown() {
        if (vsReadyFirst < 0) {
            vsReadyFirst = Util.getMillis();
        }
        return Util.getMillis() - vsReadyFirst > 3000
                || minecraft.player != null && minecraft.level != null && minecraft.levelRenderer.isSectionCompiled(minecraft.player.blockPosition());
    }

    public static void status(boolean ok) {
        ChallengeScreen screen = Minecraft.getInstance().screen instanceof ChallengeScreen open ? open : holding;
        if (screen != null && screen.vs != null) {
            if (ok) {
                screen.vsReady = 1;
            } else {
                screen.finishVS();
            }
        }
    }

    // Changing dimension opens the game's "loading terrain" screen over this one: the VS is drawn over it while it is up,
    // and comes back after it if the arena is not ready yet.
    private static ChallengeScreen holding;

    public static void register() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ScreenEvent.Opening e) -> {
            if (e.getNewScreen() instanceof net.minecraft.client.gui.screens.ReceivingLevelScreen
                    && e.getCurrentScreen() instanceof ChallengeScreen cs && cs.vs != null) {
                // the VS stays on instead of the terrain screen (the level's loading is ticked by the connection, not by
                // that screen); the flash waits for the chunks under the player
                e.setCanceled(true);
            }
        });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ScreenEvent.Render.Post e) -> {
            if (holding != null && e.getScreen() instanceof net.minecraft.client.gui.screens.ReceivingLevelScreen) {
                holding.render(e.getGuiGraphics(), e.getMouseX(), e.getMouseY(), e.getPartialTick());
            }
        });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ScreenEvent.Closing e) -> {
            if (holding != null && e.getScreen() instanceof net.minecraft.client.gui.screens.ReceivingLevelScreen) {
                ChallengeScreen h = holding;
                holding = null;
                h.vsWhite = false;
                if (h.vs != null) {
                    Minecraft mc = Minecraft.getInstance();
                    mc.tell(() -> {
                        if (mc.screen == null && h.vs != null) {
                            mc.setScreen(h);
                        }
                    });
                }
            }
        });
    }

    private void finishVS() {
        vs = null;
        luta = -1;
        if (Minecraft.getInstance().screen == this) {
            some();
        } else if (holding == this) {
            // the terrain screen is still up: stay white over it until it goes (no flash of the dirt screen)
            vsWhite = true;
        }
    }

    // Gone now, without the closing.
    private void some() {
        super.onClose();
    }

    private Forca forcas() {
        float q = luta;
        if (q < 0) {
            return PARADO;
        }
        if (q > CHEIO) {
            return new Forca(0, 1, 1 - sai((q - 2650) / 350), 0, 0, 0, 0);
        }
        return new Forca(sai(q / 420), 1 + .16f * sai((q - 420) / 900) + entra((q - 1850) / 520) * 5, entra((q - 2080) / 260),
                q > 470 && q < 760 ? 1 - (q - 470) / 290 : 0, q > 470 ? exp(-(q - 470) / 110) : 0, sai(q / 420), q > 560 ? sai((q - 560) / 200) : 0);
    }

    // ---------------------------------------------------------------- the frame

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // the book draws its own background
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (minecraft == null) {
            minecraft = Minecraft.getInstance();
        }
        if (vsWhite) {
            g.fill(0, 0, width, height, 0xFFFFFFFF);
            return;
        }
        if (todos.isEmpty() || corpo == null || minecraft.player == null) {
            return;
        }
        long agora = Util.getMillis();
        float d = antes < 0 ? 0 : Math.min(50, agora - antes);
        antes = agora;
        com.mojang.blaze3d.platform.Window w = minecraft.getWindow();
        mx = (float) (minecraft.mouseHandler.xpos() * w.getWidth() / w.getScreenWidth() / S);
        my = (float) (minecraft.mouseHandler.ypos() * w.getHeight() / w.getScreenHeight() / S);
        if (arrasta) {
            giro = arrG + (mx - arrX) * 2.2f;
        }
        hov = !livre() || arrasta ? null : acha(mx, my);
        if (seg == 1 && !"botao".equals(hov)) {
            seg = 0;
        }
        passo(d);
        if (minecraft.screen != this && holding != this) {
            return;
        }
        sons(d);
        if (fechando && T <= 0) {
            some();
            return;
        }
        areas.clear();
        depois.clear();
        float k = (float) (S / w.getGuiScale());
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        p.comeca(g, S);
        try {
            quadro(g);
        } finally {
            p.termina();
            g.pose().popPose();
        }
        if (fechando || luta >= 0 || correntes.des >= 0 || T < TEX[0]) {
            areas.clear();
        }
        hits.clear();
        for (Area a : areas) {
            hits.add(new Hit(a.id, Math.round(a.x * k), Math.round(a.y * k), Math.round(a.w * k), Math.round(a.h * k)));
        }
    }

    private void quadro(GuiGraphics g) {
        Forca F = forcas();
        if (luta > CHEIO) {
            // the arena is already behind: only the white is left, going away
            p.solto(BRANCO, 0, 0, GW, GH, F.branco);
            return;
        }
        // the world comes from the game's and goes back to it
        float a = fechando ? lim(T / 500) : lim(T / 160);
        if (a >= 1) {
            pintaMundo(F);
        } else {
            if (mundo == null) {
                mundo = p.novo(GW, GH);
            }
            p.pinta(mundo, () -> pintaMundo(F));
            p.alvo(mundo, 0, 0, GW, GH, 0, 0, GW, GH, BRANCO, a);
        }
        p.ps.pushPose();
        p.ps.translate(treme(F, .09f), treme(F, .13f) * .7f, 0);
        float ep = (fechando ? vai(tempo(PAR, 0)) : passa(tempo(PAR, 0), .7f)) * (1 - F.abre);
        universos(F);
        parede(ep);
        ficha(g, ep);
        trilha(F);
        brilho(F);
        depois.forEach(Runnable::run);
        luta(F);
        avisoCena();
        convite();
        p.ps.popPose();
    }

    private float treme(Forca F, float v) {
        return F.treme <= 0 ? 0 : Math.round(sin(t * v) * F.treme * 3.3f * S) / (float) S;
    }

    private void escreve(String s, float x, float y, int cor, float k, int al, float a, boolean n, boolean som) {
        if (a <= 0) {
            return;
        }
        if (som) {
            p.texto(s, x + k / 3, y + k / 3, TINTA, k, al, a, n);
        }
        p.texto(s, x, y, cor, k, al, a, n);
    }

    private void escreve(String s, float x, float y, int cor, int al, float a) {
        p.texto(s, x, y, cor, 3, al, a, false);
    }

    // The big title with (X, Y) in its middle.
    private void titulo(String s, float X, float Y, float k, int cor, int luz, int fora, float a) {
        p.titulo(s, X - p.larg(s, k, true) / 2, Y - 3.5f * k / 3, k, cor, luz, fora, -1, a);
    }

    private void alvo(String id, float x, float y, float w, float h) {
        areas.add(new Area(id, x, y, w, h));
    }

    private String acha(float x, float y) {
        for (int i = areas.size() - 1; i >= 0; i--) {
            Area a = areas.get(i);
            if (x >= a.x && x < a.x + a.w && y >= a.y && y < a.y + a.h) {
                return a.id;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- the islands

    private Des de(int uni, int pos) {
        Ch ch = unis.get(uni).desafios.get(pos);
        for (Des d : todos) {
            if (d.c == ch) {
                return d;
            }
        }
        return todos.get(0);
    }

    private Ilhas.Ilha pega(Des d) {
        return ilhas.pega(d.id(), d.i, d.chefe());
    }

    // d = how far it is in the row (0 = in front): the others are small, far behind. dy = how many universes away.
    private Lugar lugar(float d, float dy) {
        float a = Math.abs(d), q = 1 - 1 / (1 + 2.8f * a);
        return new Lugar(CX + Math.signum(d) * LX * q, PE - 92 * Z * q + dy * VU, .88f * Z / (1 + 2 * a), .8f * (1 - 1 / (1 + 1.8f * a)));
    }

    private void pintaMundo(Forca F) {
        int[] cc = c;
        ceu.pinta(cc, GW, GH, CX - 2, PE - 37, chefe.cf);
        float cy = cu * VU, ox = cp[Math.min(u, NU - 1)];
        ceu.nuvens(cc, GW, GH, false, t, ox, cy, sx, VU);
        p.ps.pushPose();
        p.ps.translate(treme(F, .09f), treme(F, .13f) * .7f, 0);
        float monta = tempo(new float[] {0, MONTA[0] + MONTA[1] + MONTA[2], 0}, 0);
        List<Object[]> frente = new ArrayList<>(), longe = new ArrayList<>();
        for (int k = Math.max(0, Mth.floor(cu - .99f)); k <= Math.min(NU, Mth.ceil(cu + .99f)); k++) {
            float dy = k - cu;
            if (k == NU) {
                torre(dy, F);
                continue;
            }
            for (int q = 0; q < unis.get(k).desafios.size(); q++) {
                float d = q - cp[k];
                if (Math.abs(d) < 3.6f) {
                    (Math.abs(d) < .5f ? frente : longe).add(new Object[] {de(k, q), d, lugar(d, dy)});
                }
            }
        }
        longe.sort((x, y) -> Float.compare(((Lugar) x[2]).s, ((Lugar) y[2]).s));
        for (Object[] o : longe) {
            longe((Des) o[0], (Lugar) o[2], lim((monta - .55f) * 3) * (1 - F.abre));
        }
        for (Object[] o : frente) {
            Des d = (Des) o[0];
            Lugar q = (Lugar) o[2];
            boolean eu = d.i == alma();
            if (q.y > -90 && q.y < GH + 120 && (eu || F.abre < .01f)) {
                principal(d, (float) o[1], q, eu ? F : PARADO, monta, eu);
            }
        }
        ceu.nuvens(cc, GW, GH, true, t, ox, cy, sx, VU);
        p.ps.popPose();
    }

    // The island in one piece, its feet at (x, y). A locked one is only its shape; veu = how much the distance covers it.
    private void ilha(Ilhas.Ilha I, float x, float y, float s, boolean preso, int cor, float veu, float a) {
        float w = Ilhas.W * s / 3, h = Ilhas.H * s / 3, X = x - Ilhas.FX * s / 3, Y = y - Ilhas.FY * s / 3;
        p.feita(I.cor(), X, Y, w, h, 0, 0, 1, 1, BRANCO, a);
        if (preso) {
            p.feita(I.forma(), X, Y, w, h, 0, 0, 1, 1, CINZA[1], a * .965f);
        }
        p.feita(I.forma(), X, Y, w, h, 0, 0, 1, 1, cor, a * veu);
    }

    private void longe(Des d, Lugar q, float a) {
        if (q.x < -140 || q.x > GW + 80 || q.y < -150 || q.y > GH + 130 || a <= 0) {
            return;
        }
        Ilhas.Ilha I = pega(d);
        if (I == null) {
            return;
        }
        int veu = mist(c[3], c[4], .4f);
        boolean pr = preso(d);
        ilha(I, q.x, q.y, q.s, pr, veu, q.h, a);
        if (q.s <= .13f) {
            return;
        }
        float e = 3.15f * q.s / .88f;
        p.pinta(corpo, () -> parado(d, 150, 260, e, 20, pr));
        p.pinta(vulto, () -> {
            parado(d, 150, 260, e, 20, pr);
            p.chapa(pr ? mist(CINZA[0], veu, q.h) : veu, 300, 300);
        });
        if (!pr) {
            p.alvo(corpo, 0, 0, 300, 300, q.x - 150, q.y - 260, 300, 300, BRANCO, a);
        }
        p.alvo(vulto, 0, 0, 300, 300, q.x - 150, q.y - 260, 300, 300, BRANCO, a * (pr ? 1 : q.h));
    }

    // The challenger standing still. Locked, every one has the same pose, or the shadow would tell who it is.
    private void parado(Des d, float x, float y, float esc, float yaw, boolean preso) {
        if (!preso && Poses.tem(d.id())) {
            Poses.boneco(p, d.id(), d.pele, d.slim, x, y, esc, yaw, Poses.corpo(d.id()), 1, 1);
        } else {
            Boneco.desenha(p, d.pele, Boneco.faces(d.slim, x, y, esc, yaw, Boneco.pose(preso ? "guarda" : d.pose), .5f));
        }
    }

    // The ring of light around the feet.
    private void anel(float x, float y, float s, float a) {
        int cor = mist(c[5], BRANCO, .35f);
        float g = t / 900;
        for (int k = 0; k < 2; k++) {
            float R = (21 + k * 7 + sin(g * 2 + k) * 1.2f) * s / .88f;
            int n = Math.round(R * 3.4f), v = (int) (g * 6) * (k == 1 ? 1 : -1);
            for (int j = 0; j < n; j++) {
                if ((j + v & 7) < (k == 1 ? 2 : 6)) {
                    float an = j / (float) n * TAU;
                    p.caixa(cor, x + cos(an) * R, y + sin(an) * R * .46f, 1, 1, a * (k == 1 ? .6f : .95f));
                }
            }
        }
    }

    // The island comes in pieces, from the middle out.
    private void pecas(Ilhas.Ilha I, float x, float y, float s, boolean preso) {
        int B = 30;
        List<Ponta> cor = new ArrayList<>(), forma = new ArrayList<>();
        for (int v = 0; v < Ilhas.H; v += B) {
            for (int q = 0; q < Ilhas.W; q += B) {
                float d = (float) Math.hypot((q + 15 - Ilhas.FX) / 390f, (v + 15 - Ilhas.FY) / 300f), h = Palco.hash(q, v, 3);
                float e = lim((T - MONTA[0] - (d * .75f + h * .25f) * MONTA[2]) / MONTA[1] * 1.25f);
                if (e <= 0) {
                    continue;
                }
                float k = passa(e, 1.1f), a = lim(e * 4), w = B * s / 3 + .2f;
                float X = x + (q - Ilhas.FX) * s / 3 + (1 - k) * (q - Ilhas.FX) * .3f;
                float Y = y + (v - Ilhas.FY) * s / 3 + (1 - k) * (170 + h * 160) * (v < Ilhas.FY - 60 ? -.6f : .6f);
                pedaco(cor, X, Y, w, q, v, B, Pincel.clara(BRANCO, a));
                if (preso) {
                    pedaco(forma, X, Y, w, q, v, B, Pincel.clara(CINZA[1], a * .965f));
                }
            }
        }
        p.feitas(I.cor(), cor);
        p.feitas(I.forma(), forma);
    }

    private static void pedaco(List<Ponta> l, float x, float y, float w, int u, int v, int B, int cor) {
        float u0 = u / (float) Ilhas.W, v0 = v / (float) Ilhas.H, u1 = (u + B) / (float) Ilhas.W, v1 = (v + B) / (float) Ilhas.H;
        l.add(new Ponta(x, y, u0, v0, cor));
        l.add(new Ponta(x, y + w, u0, v1, cor));
        l.add(new Ponta(x + w, y + w, u1, v1, cor));
        l.add(new Ponta(x + w, y, u1, v0, cor));
    }

    // The island in front, with everything on it. eu = it is the one chosen (while the camera walks two can be in front).
    private void principal(Des d, float dist, Lugar q, Forca F, float monta, boolean eu) {
        Ilhas.Ilha I = pega(d);
        if (I == null) {
            return;
        }
        boolean pr = preso(d), ce = cena(d);
        float cf = eu ? chefe.cf * lim(1 - Math.abs(dist) * 3) : 0, s = q.s * (1 + (eu ? hold * .05f : 0)) * F.zoom, k0 = s / .88f;
        float tr = (eu && hold > 0 && luta < 0 ? hold * 1.1f : 0) + (cf > 0 && !pr ? chefe.estouro() * 3.2f + (luta < 0 ? .18f : 0) : 0)
                + (ce || eu && pr ? correntes.tensao() * 1.3f : 0);
        float tx = sin(t * .11) * tr, ty = cos(t * .143) * tr;
        float x = mix(q.x, GW / 2f, F.meio), y = mix(q.y, PE + 28, F.meio) + sin(t / 1300) * 1.3f + (F.zoom - 1) * 10;
        float ix = x - sx * 1.4f + tx, iy = y - sy * .9f + ty;
        if (cf > 0 && !pr) {
            chefe.pedacos(I, x + tx, y + ty, k0, cf, false, luta >= 0);
            chefe.contorno(d.id(), I, ix, iy, k0, cf);
        }
        if (monta < 1 && !fechando) {
            pecas(I, ix, iy, s, pr);
        } else {
            ilha(I, ix, iy, s, pr, mist(c[3], c[4], .4f), Math.abs(dist) > .03f ? q.h : 0, 1);
        }
        if (ce) {
            correntes.casca(I, ix, iy, s);
        }
        float eb = eu ? tempo(BON, 0) : 2;
        if (eb <= 0) {
            return;
        }
        float cai = eb < 1 ? (1 - entra(eb)) * -190 : 0, am = eb >= 1 && eb < 1.5f ? sin((eb - 1) * TAU) * .1f : 0;
        float ax = F.meio * 30 * k0, ay = F.meio * -9 * k0;
        anel(x + ax - sx * 1.4f, y + ay - sy * .9f, s, (1 - F.abre * .4f) * lim(eb * 2 - 1));
        if (cf > 0 && !pr) {
            chefe.chegada(x + ax, y + ay, k0);
        }
        figura(d, null, ix + ax, iy + ay + cai - (pr ? 0 : cf * (3 + sin(t / 520) * 1.5f) * k0), 3.15f * k0 * (1 + (pr ? 0 : .1f * cf)),
                mix(22 + giro, -34, F.meio) + sx * 5, pr, am, F, cf);
        if (luta >= 0 && F.meio > 0) {
            List<PlayerSkin> quem = grupo();
            int[] ordem = {1, 3, 0, 2};
            for (int g : ordem) {
                if (g >= quem.size()) {
                    continue;
                }
                float e = (luta - 190 - g * 110) / 280;
                if (e > 0) {
                    figura(null, quem.get(g), x - LUG[g][0] * k0, y + LUG[g][1] * k0 + (e < 1 ? (1 - entra(e)) * -230 : 0), 3.15f * k0, 36, false,
                            e >= 1 && e < 1.5f ? sin((e - 1) * TAU) * .14f : 0, F, 0);
                }
            }
        }
        if (cf > 0 && !pr) {
            chefe.pedacos(I, x + tx, y + ty, k0, cf, true, luta >= 0);
            if (F.zoom < 1.5f) {
                chefe.raios(x + ax, y + ay, k0, cf);
            }
        }
        if (eu && F.abre < .05f && eb >= 1) {
            alvo("boneco", x - 34 * Z, y - 116 * Z, 68 * Z, 118 * Z);
        }
        if (pr && eb >= 1) {
            float X = x + ax - sx * 1.4f + tx, Y = y - 54 * k0 + ty;
            if (ce) {
                correntes.fendas(X, Y, k0);
                correntes.sugada(X, Y, k0);
            }
            correntes.pinta(X, Y, k0, ce);
        } else if (ce) {
            correntes.pinta(x, y - 54 * k0, k0, true);
        } else if (!pr && eu && eb >= 1 && luta < 0 && T > CRISTAL && !d.chefe()) {
            // the soul to take, over its head
            boolean v = venceu(d);
            float e = passa((T - CRISTAL) / 260, 2), Y = y - 114 * k0 + sin(t / 620) * 2, z = (v ? 14 : 18) * e;
            for (int j = 0; j < 5 && !v; j++) {
                float an = t / 700 + j * TAU / 5;
                p.caixa(mist(c[6], BRANCO, .5f), x + cos(an) * 15, Y + sin(an) * 5, 1, 1, .9f);
            }
            p.imagem(d.cristal, x - z / 2, Y - z / 2, z, z, v ? .5f : 1);
        }
    }

    // The player and the ones who come along, each with their own skin.
    private List<PlayerSkin> grupo() {
        List<PlayerSkin> l = new ArrayList<>();
        l.add(minecraft.player.getSkin());
        for (String n : ArenaParty.clientParty) {
            PlayerInfo i = minecraft.getConnection() == null ? null : minecraft.getConnection().getPlayerInfo(n);
            if (i != null && l.size() < LUG.length) {
                l.add(i.getSkin());
            }
        }
        return l;
    }

    // A figure on (X, Y), esc units per pixel of its skin, with a light outline so it does not get lost among the buildings.
    // d = the challenger, or gente = a player's skin.
    private void figura(Des d, PlayerSkin gente, float X, float Y, float esc, float yaw, boolean pr, float am, Forca F, float cf) {
        float W = 300, B = 260, k = Math.min(esc, 20 / 3f), z = esc / k, bt = chefe.bt < 0 ? 0 : lim(chefe.bt / 500) * (1 - F.meio), resp = .5f + .5f * sin(t / 620 + (d == null ? 7 : d.i));
        boolean pose = d != null && !pr && Poses.tem(d.id());
        float[] maos = new float[4];
        Chefe.Corpo quem;
        if (pose) {
            String id = d.id();
            poses.atras(id, c, X, Y, esc, bt, t);
            Poses.P P = Poses.poseDe(id, t, cf > 0 ? chefe.bt : -1, F.meio);
            float coisa = "gojo sukuna shigaraki bills".contains(id) ? sai(bt * 1.6f) : cf > 0 ? 1 : 0, rosto = id.equals("jinwoo") ? cf > 0 ? 1 : 0 : bt;
            quem = (x, y, e) -> {
                float[] m = Poses.boneco(p, id, d.pele, d.slim, x, y, e, yaw, P, coisa, rosto);
                System.arraycopy(m, 0, maos, 0, 4);
            };
        } else {
            ResourceLocation pele = d == null ? gente.texture() : d.pele;
            boolean slim = d == null ? gente.model() == PlayerSkin.Model.SLIM : d.slim;
            float[] q = Boneco.pose(d == null || pr ? "guarda" : d.pose);
            quem = (x, y, e) -> Boneco.desenha(p, pele, Boneco.faces(slim, x, y, e, yaw, q, resp));
        }
        if (cf > .01f) {
            chefe.aura(d.id(), quem, X, Y, esc, cf, pr);
        }
        p.pinta(corpo, () -> quem.pinta(W / 2, B, k));
        float mx0 = maos[0], my0 = maos[1], mx1 = maos[2], my1 = maos[3];
        p.pinta(vulto, () -> {
            quem.pinta(W / 2, B, k);
            p.chapa(BRANCO, W, W);
        });
        for (int j = -3; j <= 3; j++) {
            float w = Mth.sqrt(1 - j * j / 12.96f) * 13 * esc / 3.15f;
            p.caixa(0, X - w, Math.round(Y) + j, w * 2, 1, .42f);
        }
        p.ps.pushPose();
        p.ps.translate(X, Y, 0);
        p.ps.scale(z * (1 + am), z * (1 - am), 1);
        float bz = d != null && pr && cena(d) ? correntes.brasa() : 0, gr = (4 + bz * (5 + sin(t * .05) * 2)) / 3;
        int borda = pr ? correntes.quente(CINZA[4], bz) : mist(c[6], BRANCO, .45f);
        for (int a = 0; a < 8; a++) {
            p.alvo(vulto, 0, 0, W, W, cos(a / 8f * TAU) * gr - W / 2, sin(a / 8f * TAU) * gr - B, W, W, borda, 1);
        }
        if (pr) {
            p.alvo(vulto, 0, 0, W, W, -W / 2, -B, W, W, CINZA[0], 1);
        } else {
            p.alvo(corpo, 0, 0, W, W, -W / 2, -B, W, W, BRANCO, 1);
        }
        float br = luta < 0 ? hold * .35f : F.luz * .8f;
        if (cf > 0 && chefe.bt >= 0 && !pr) {
            br += exp(-chefe.bt / 90) * .9f;
        }
        if (br > .01f && !pr) {
            p.alvo(vulto, 0, 0, W, W, -W / 2, -B, W, W, BRANCO, lim(br));
        }
        p.ps.popPose();
        if (pose) {
            float r = esc / k;
            poses.frente(d.id(), c, X, Y, esc, bt, new float[] {X + (mx0 - W / 2) * r, Y + (my0 - B) * r, X + (mx1 - W / 2) * r, Y + (my1 - B) * r}, t);
        }
    }

    // The Modo Dungeons: a tower of arenas turning slowly, from the weakest to the strongest.
    private void torre(float dy, Forca F) {
        List<Object[]> l = new ArrayList<>();
        for (int k = 0; k < TORRE.length; k++) {
            float an = k * 1.15f + t / 9000;
            for (Des d : todos) {
                if (d.id().equals(TORRE[k])) {
                    l.add(new Object[] {d, k, sin(an), cos(an)});
                }
            }
        }
        l.sort((a, b) -> Float.compare((float) a[3], (float) b[3]));
        float e = lim(T / 600);
        for (Object[] o : l) {
            Des d = (Des) o[0];
            int k = (int) o[1];
            float z = (float) o[3], s = (.36f - .015f * k) * Z;
            Ilhas.Ilha I = pega(d);
            if (I == null) {
                continue;
            }
            float x = mix(CX, GW / 2f, F.meio) + (float) o[2] * (66 - k * 3) * Z;
            float y = GH - 48 * Z - k * 29 * Z + dy * VU + z * 9 + (1 - sai(e * 1.6f - k * .09f)) * 160 + sin(t / 900 + k) * 1.5f - (hold * .6f + F.zoom - 1) * 8;
            float a = lim(e * 3), g = s * F.zoom;
            boolean pr = preso(d);
            // the middle of the picture, not the feet, is what turns
            ilha(I, x, y + (Ilhas.FY - Ilhas.H * .58f) * g / 3, g, pr, NOITE[2], .22f + .2f * (1 - z) / 2, a);
            if (pr) {
                p.caixa(CINZA[0], x - 5, y - 14, 10, 10, a);
                escreve("?", x + .5f, y - 12.5f, CINZA[5], 0, a);
            } else {
                cabeca(d.pele, x - 5, y - 14, 10, a);
            }
        }
    }

    private void cabeca(ResourceLocation pele, float x, float y, float w, float a) {
        float o = 1 / 3f, e = 1 / 8f;
        p.imagem(pele, x, y, w, w, e, e, 2 * e, 2 * e, BRANCO, a);
        p.imagem(pele, x - o, y - o, w + 2 * o, w + 2 * o, 5 * e, e, 6 * e, 2 * e, BRANCO, a);
    }

    // ---------------------------------------------------------------- the card on the right

    // A cut of earth in the soul's color; each layer of it holds a part of the card.
    private void parede(float e) {
        if (e <= 0) {
            return;
        }
        int ox = Math.round((1 - e) * 200);
        int[] C = {c[1], mist(c[1], c[2], .55f), mist(c[1], c[0], .45f), mist(c[1], c[2], .75f)};
        for (int j = 0; j < GH / 6f; j++) {
            int y = j * 6, x = PX0 + DEGRAU[j % 22] * 2 - 4 + ox, ant = PX0 + DEGRAU[j > 0 ? (j - 1) % 22 : 0] * 2 - 4 + ox;
            p.caixa(TINTA, x - 4, y + 3, 8, 6, .35f);
            for (int f = 0; f < 4; f++) {
                int a = Math.max(y, FA[f]), b = Math.min(y + 6, FA[f + 1]);
                if (b > a) {
                    p.caixa(C[f], x, a, GW - x, b - a);
                }
            }
            p.caixa(c[3], x, y, 1, 6);
            p.caixa(c[3], x, y, Math.max(0, ant - x), 1);
        }
        // little stones, and the jagged edge between the layers
        for (int k = 0; k < GH / 2; k++) {
            int x = PX0 + 10 + (int) (Palco.hash(k, 1, 5) * (GW - PX0 - 10)), y = (int) (Palco.hash(k, 2, 5) * GH);
            p.caixa(k % 3 != 0 ? c[0] : c[3], x + ox, y, 2 + (int) (Palco.hash(k, 3, 5) * 3), k % 2 + 1, k % 3 != 0 ? .35f : .3f);
        }
        for (int f = 1; f < 4; f++) {
            for (int x = PX0 + 8; x < GW; x += 6) {
                int h = (int) (Palco.hash(x - PX0, f, 9) * 4);
                p.caixa(f % 2 == 1 ? c[1] : mist(c[1], c[2], .55f), x + ox, FA[f], 6, h);
                p.caixa(c[3], x + ox, FA[f] + h, 6, 1, .55f);
            }
        }
    }

    // How much of the k-th group of lines already showed, and the line itself: it comes from the right.
    private float et(int k) {
        return lim(tempo(TEX, k)) * lim(txt * 3 - k * .35f);
    }

    private void wr(String s, float x, float y, int cor, int k, int al, float a) {
        float e = sai(et(k));
        escreve(s, x + fx + (1 - e) * 10, y, cor, al, e * a);
    }

    private void wrG(String s, float x, float y, int cor, float g, float a) {
        float e = sai(et(0));
        escreve(s, x + fx + (1 - e) * 10, y, cor, g, -1, e * a, true, true);
    }

    // how far the card still is from its place
    private float fx;

    private Nome mede(String n) {
        return nomes.computeIfAbsent(n, s -> {
            int k = 7;
            while (k > 5 && p.larg(s, k, true) > TW) {
                k--;
            }
            List<String> l = p.larg(s, k, true) > TW ? p.quebra(s, TW, k, true) : List.of(s);
            return new Nome(l, k, l.size() * k * 3.1f);
        });
    }

    private void ficha(GuiGraphics g, float e) {
        if (e <= 0) {
            return;
        }
        fx = (1 - e) * 200;
        int[] r = c;
        int claro = mist(r[6], BRANCO, .4f), macio = mist(r[6], BRANCO, .25f);
        if (txS < 0) {
            fichaTorre(claro, macio);
            return;
        }
        Des d = todos.get(txS);
        boolean pr = preso(d), won = venceu(d), hard = ChallengeArenas.clientHard;
        int tier = tier(d);
        Nome nm = mede(pr ? "???" : d.nome);
        float n = nota > 0 && notaS != null ? sai(nota) : 0, q = 1 - n;
        wr(d.c.uni().nome, TX, 10 + dT, r[5], 0, -1, q);
        if (d.chefe()) {
            String s = tr("chefe");
            float a = sai(et(0)) * q, w = p.larg(s) + 18, x = TX + TW - w + fx, y = 7 + dT;
            p.caixa(r[5], x, y, w, 13, a);
            p.caixa(mist(r[6], BRANCO, .5f), x, y, w, 1, a);
            Chefe.coroa(p, x + 4, y + 4, r[0], a);
            escreve(s, x + 14, y + 3, r[0], -1, a);
        } else {
            wr(tr("subalma"), TX + TW, 10 + dT, r[5], 0, 1, q);
        }
        for (int j = 0; j < nm.linhas.size(); j++) {
            wrG(nm.linhas.get(j), TX, 21 + dT + j * nm.k * 3.1f, claro, nm.k, q);
        }
        float y = 26 + dT + nm.h;
        wr(tr("tier", tier, BookData.tierName(tier)), TX, y, hard && tier < d.c.tier() && !pr ? mist(VERM, BRANCO, .35f) : r[6], 1, -1, q);
        y += 10.5f;
        float a1 = et(1) * q;
        for (int[] b : new int[][] {{1, 0, 3, 1}, {0, 1, 5, 3}, {1, 4, 3, 1}, {2, 5, 1, 2}}) {
            p.caixa(r[5], TX + fx + b[0], y + b[1], b[2], b[3], a1);
        }
        p.caixa(r[1], TX + fx + 2, y + 2, 1, 1, a1);
        wr(p.cabeLinha(pr ? tr("arena_escondida") : d.c.lugar().isEmpty() ? tr("arena") : d.c.lugar(), TW - 9, 3, false), TX + 9, y, r[5], 1, -1, q);
        y += 13;
        List<String> foco = p.cabe(pr ? tr("chefe_espera") : d.c.foco(), TW, (int) ((FA[1] - 4 - y) / 9.3f));
        for (int j = 0; j < foco.size(); j++) {
            wr(foco.get(j), TX, y + j * 9.3f, macio, 2, -1, q);
        }
        if (n > 0) {
            float x = TX + fx;
            escreve(notaS[0], x, 10 + dT, r[5], -1, n);
            List<String> l = p.quebra(notaS[1], TW, 5, false);
            for (int j = 0; j < l.size(); j++) {
                escreve(l.get(j), x, 22 + dT + j * 15, claro, 5, -1, n, false, true);
            }
            float yy = 28 + dT + l.size() * 15;
            List<String> t = p.cabe(notaS[2], TW, (int) ((FA[1] - 5 - yy) / 9.3f));
            for (int j = 0; j < t.size(); j++) {
                escreve(t.get(j), x, yy + j * 9.3f, macio, -1, n);
            }
        }
        if (pr) {
            // how many SubAlmas are still missing; in the scene the last one fills up
            boolean ce = cena(d) || fila.contains(d.i);
            int b = BookData.subsNeeded(d.c.uni()), a = Math.min(b, BookData.subsBeaten(d.c.uni()));
            float des = cena(d) ? correntes.des : -1;
            if (ce) {
                a = des < 430 ? b - 1 : b;
            }
            wr(tr("subs", a, b), TX, 131 + dG, claro, 3, -1, 1);
            float w = (TW - (b - 1) * 3f) / b;
            for (int k = 0; k < b; k++) {
                float X = TX + fx + k * (w + 3), en = ce && k == b - 1 ? sai((des - 130) / 330) : k < a ? 1 : 0;
                p.caixa(r[0], X, 143 + dG, w, 9);
                if (en > 0) {
                    p.caixa(ce && k == b - 1 ? d.r[5] : r[5], X + 1, 144 + dG, (w - 2) * en, 7);
                }
            }
            wr(tr(BookData.opensByAll(d.c.uni()) ? "de_qualquer" : "so_deste"), TX, 174 + dR, r[6], 4, -1, 1);
        } else {
            golpes(d, claro);
            premios(g, d, won);
            tempos(d, hard, claro);
        }
        rodape(claro, tr(pr ? "trancado" : won ? "lutar_de_novo" : "lutar"), !pr);
    }

    private void golpes(Des d, int claro) {
        if (et(3) <= 0) {
            return;
        }
        for (int j = 0; j < d.golpes.size(); j++) {
            Golpe g = d.golpes.get(j);
            boolean hv = ("s:" + j).equals(hov);
            float x = TX + j * 32 + fx, yy = 134 + dG, y = Math.round(yy + (1 - passa(et(3), 1.3f)) * 10 - (hv ? 2 : 0));
            p.caixa(c[0], x - 1, y - 1, 28, 28);
            p.caixa(hv ? claro : c[4], x - 1, y - 1, 28, 28, hv ? 1 : .55f);
            if (g.icone != null) {
                p.imagem(g.icone, Math.round(x), y, 26, 26, 1);
            } else {
                p.caixa(c[2], x, y, 26, 26);
                p.imagem(d.cristal, Math.round(x) + 5, y + 5, 16, 16, 1);
            }
            p.caixa(c[0], x - 2, y - 4, 9, 10);
            p.caixa(claro, x - 1, y - 3, 7, 8);
            escreve(g.tecla, x + 2.8f, y - 2.3f, c[0], 0, 1);
            alvo("s:" + j, x - 3, yy - 5, 32, 33);
        }
    }

    private void premios(GuiGraphics g, Des d, boolean won) {
        wr(tr("recompensa"), TX, 173 + dR, c[5], 4, -1, 1);
        float a = et(4);
        if (a <= 0) {
            return;
        }
        List<Premio> l = premios(d);
        for (int j = 0; j < l.size(); j++) {
            Premio q = l.get(j);
            boolean hv = ("r:" + j).equals(hov);
            int x = Math.round(TX + j * 23 + fx), y = 184 + dR - (hv ? 1 : 0);
            p.caixa(c[0], x, y, 20, 20);
            p.caixa(hv ? c[4] : c[2], x + 1, y + 1, 18, 18);
            if (q.cristal != null) {
                p.imagem(q.cristal, x + 2, y + 2, 16, 16, a * (q.ja ? .45f : 1));
            } else if (q.item == null) {
                int[][] orbe = {{4, 2, 8, 12, 0x46AA28}, {2, 4, 12, 8, 0x46AA28}, {5, 4, 6, 8, 0x96E846}, {4, 5, 8, 5, 0x96E846}, {6, 5, 2, 2, 0xFAFFDC}};
                for (int[] b : orbe) {
                    p.caixa(b[4], x + 2 + b[0], y + 2 + b[1], b[2], b[3], a);
                }
            } else {
                // the real item: many of the mod's are 3D
                p.solta();
                RenderSystem.enableDepthTest();
                g.pose().pushPose();
                g.pose().translate(x + 2, y + 2, 0);
                g.renderItem(q.item, 0, 0);
                g.pose().popPose();
                g.flush();
                RenderSystem.disableDepthTest();
                if (q.ja) {
                    p.caixa(hv ? c[4] : c[2], x + 1, y + 1, 18, 18, .5f);
                }
                if (q.item.getCount() > 1 && !q.ja) {
                    escreve("" + q.item.getCount(), x + 19, y + 12, BRANCO, 3, 1, a, false, true);
                }
            }
            if (q.ja) {
                for (int[] b : new int[][] {{13, 15}, {14, 16}, {16, 14}, {17, 12}}) {
                    p.caixa(0x3CBE5A, x + b[0], y + b[1], 2, 2, a);
                }
            }
            alvo("r:" + j, x - 1, y - 1, 22, 22);
        }
    }

    // The times that win each medal, on Difícil only: gold, silver, bronze.
    private static int[] medalhas(Des d) {
        int g = 40 + (10 - d.c.tier()) * 9;
        return new int[] {g, Math.round(g * 1.6f), Math.round(g * 2.4f)};
    }

    private void tempos(Des d, boolean hard, int claro) {
        int[] rec = BookData.record(d.id()), med = medalhas(d);
        float xr = TX + TW;
        wr(tr("melhor_tempo"), xr, 173 + dR, c[5], 4, 1, 1);
        for (int k = 0; k < 2; k++) {
            boolean on = hard == (k == 1);
            int s = rec == null || rec.length < 3 ? 0 : rec[k + 1];
            float y = 183.5f + dR + k * 9.5f;
            wr(s > 0 ? relogio(s) : "--:--", xr, y, on ? claro : s > 0 ? c[5] : c[4], 4, 1, 1);
            wr(tr(k == 0 ? "normal" : "dificil"), xr - 30, y, on ? claro : c[4], 4, 1, 1);
        }
        int melhor = rec == null || rec.length < 3 ? 0 : rec[2];
        int[] cor = {OURO, 0xCED8E6, 0xD0844A};
        float a = et(4);
        for (int j = 0; j < 3 && a > 0; j++) {
            float x = xr - 30 + j * 11 + fx, y = 202.5f + dR;
            boolean on = melhor > 0 && melhor <= med[j];
            int f = on ? mist(cor[j], 0, .35f) : c[3], m = on ? cor[j] : c[0];
            p.caixa(f, x + 1, y, 5, 7, a);
            p.caixa(f, x, y + 1, 7, 5, a);
            p.caixa(m, x + 2, y + 1, 3, 5, a);
            p.caixa(m, x + 1, y + 2, 5, 3, a);
            if (on) {
                p.caixa(BRANCO, x + 2, y + 1, 1, 1, a);
            }
            alvo("m:" + j, x - 2, 200 + dR, 11, 12);
            if (("m:" + j).equals(hov)) {
                String s = tr("medalha", tr(j == 0 ? "ouro" : j == 1 ? "prata" : "bronze"), relogio(med[j])) + (on ? " " + tr("sua") : "");
                depois.add(() -> {
                    float w = p.larg(s) + 12;
                    p.caixa(c[0], GW - 8 - w, 157 + dR, w, 14);
                    escreve(s, GW - 1.5f - w, 160.5f + dR, mist(c[6], BRANCO, .4f), -1, 1);
                });
            }
        }
    }

    // Normal or Difícil, the group and the button.
    private void rodape(int claro, String txt, boolean pode) {
        float a = lim(tempo(TEX, 5));
        if (a <= 0) {
            return;
        }
        float Y = Math.round(215 + dB + (1 - sai(a)) * 20), X = TX + fx, usado = 0;
        boolean dungeon = txS < 0;
        if (!dungeon) {
            for (int k = 0; k < 2; k++) {
                String n = tr(k == 0 ? "normal" : "dificil");
                float w = p.larg(n) + 10, x = X + usado;
                boolean on = ChallengeArenas.clientHard == (k == 1), hv = ("d:" + k).equals(hov);
                p.caixa(on ? k == 1 ? 0xBE2428 : c[5] : hv ? c[3] : c[0], x, Y, w, 13);
                escreve(n, x + w / 2 + .5f, Y + 3, on ? k == 1 ? BRANCO : c[0] : c[5], 0, 1);
                alvo("d:" + k, x, Y - 2, w, 16);
                usado += w;
            }
        }
        botaoGrupo(X, Y, TW - usado - 4, claro);
        boolean hv = "botao".equals(hov) && pode;
        float y = Y + 17, h = 31, w = TW + 4, x = X - 2, af = hold > 0 && seg > 0 ? 1 : 0;
        if (!pode) {
            alvo("preso", x - 1, y - 1, w + 3, h + 4);
            p.caixa(c[0], x, y + 1, w, h - 2);
            escreve(txt, x + w / 2, y + 11, c[4], 4, 0, 1, false, false);
        } else {
            if (chefe.cf > .01f && ehChefe(alma())) {
                float b = chefe.batida();
                for (int j = 0; j < w; j++) {
                    int f = Math.round(lim((Chefe.ruido(j / 5f, b / 150) * .6f + Chefe.ruido(j / 2f, b / 90 + 7) * .4f - .3f) * 1.7f) * 6 * chefe.cf);
                    if (f > 0) {
                        p.caixa(c[4], x + j, y - f, 1, f);
                        p.caixa(c[6], x + j, y - f + 2, 1, f - 2);
                    }
                }
            }
            float pul = .5f + .5f * sin(t / 420);
            p.caixa(TINTA, x + 2, y + 3, w, h, .4f);
            p.caixa(mist(c[5], BRANCO, hv ? .55f : .12f + .14f * pul), x, y + af, w, h);
            p.caixa(mist(c[6], BRANCO, .6f), x, y + af, w, 1);
            p.caixa(c[3], x, y + af + h - 2, w, 2);
            if (hold > 0) {
                for (int j = 0; j < h; j++) {
                    float f = lim(hold + sin(j * .5 + t / 60) * .02f * (1 - hold)) * w;
                    p.caixa(c[1], x, y + af + j, f, 1);
                    p.caixa(BRANCO, x + Math.max(0, f - 2), y + af + j, Math.min(2, f), 1);
                }
            }
            escreve(txt, x + w / 2 + .5f, y + 5 + af, hold > .5f ? BRANCO : c[0], 5, 0, 1, true, false);
            escreve(tr("segure"), x + w / 2, y + 20.5f + af, hold > .5f ? c[6] : c[2], 0, 1);
            alvo("botao", x - 1, y - 1, w + 3, h + 4);
        }
        if (lista) {
            lista(X, Y, claro);
        }
    }

    // Outside the arenas the group (challenge/ArenaParty): with people in it only their faces, and whoever does not fit
    // becomes +N, so the button never goes over Normal and Difícil. Inside one, the way back.
    private void botaoGrupo(float X, float Y, float livre, int claro) {
        boolean arena = inArena();
        List<PlayerSkin> gente = arena ? List.of() : grupo().subList(1, Math.max(1, grupo().size()));
        int n = gente.size(), cb = n;
        String[] ts = arena ? new String[] {tr("voltar_casa"), tr("voltar")} : n > 0 ? new String[] {tr("convidar"), tr("grupo"), "+"} : new String[] {tr("convidar")};
        String s = ts[ts.length - 1];
        for (int i = ts.length - 1; i >= 0; i--) {
            if (p.larg(ts[i]) + 10 + cb * 11 <= livre) {
                s = ts[i];
            }
        }
        while (cb > 1 && p.larg(s) + 10 + cb * 11 > livre) {
            cb--;
            s = "+" + (n - cb);
        }
        float w = p.larg(s) + 10 + cb * 11, x = X + TW - w;
        boolean hv = "grupo".equals(hov);
        p.caixa(hv ? c[4] : c[3], x, Y, w, 13);
        escreve(s, x + 5, Y + 3, hv ? c[0] : claro, -1, 1);
        for (int k = 0; k < cb; k++) {
            cabeca(gente.get(k).texture(), x + w - 11 * (cb - k) - 1, Y + 1.5f, 10, 1);
        }
        alvo("grupo", x, Y - 2, w, 16);
    }

    private List<PlayerInfo> jogadores() {
        List<PlayerInfo> l = new ArrayList<>();
        if (minecraft.getConnection() != null) {
            for (PlayerInfo i : minecraft.getConnection().getOnlinePlayers()) {
                if (!i.getProfile().getId().equals(minecraft.player.getUUID())) {
                    l.add(i);
                }
            }
        }
        l.sort((a, b) -> a.getProfile().getName().compareToIgnoreCase(b.getProfile().getName()));
        return l;
    }

    private static final int LINHAS = 6;

    // Who can come along: the world's players, over the button.
    private void lista(float X, float Y, int claro) {
        List<PlayerInfo> l = jogadores();
        List<String> grupo = ArenaParty.clientParty, vazio = l.isEmpty() ? p.quebra(tr("so_voce"), 141, 3, false) : List.of();
        rola = Mth.clamp(rola, 0, Math.max(0, l.size() - LINHAS));
        int n = Math.min(LINHAS, l.size());
        float w = TW, h = 19 + n * 15 + vazio.size() * 9.3f + (grupo.isEmpty() ? 0 : 15) + (vazio.isEmpty() ? 0 : 4), x = X, y = Y - h - 4;
        // nothing under the list can be hit
        areas.removeIf(a -> a.x + a.w > x && a.y < Y - 2 && a.y + a.h > y && !a.id.equals("boneco"));
        p.caixa(TINTA, x + 2, y + 3, w, h, .4f);
        p.caixa(c[0], x, y, w, h);
        p.caixa(c[4], x, y + h - 1, w, 1);
        escreve(tr("quem_vai"), x + 7, y + 6, c[5], -1, 1);
        if (l.size() > LINHAS) {
            float bh = n * 15 * n / (float) l.size();
            p.caixa(c[2], x + w - 2, y + 17, 1, n * 15);
            p.caixa(c[5], x + w - 2, y + 17 + (n * 15 - bh) * rola / (l.size() - LINHAS), 1, bh);
        }
        float yy = y + 17;
        for (String s : vazio) {
            escreve(s, x + 7, yy + 2, claro, -1, 1);
            yy += 9.3f;
        }
        for (int k = 0; k < n; k++, yy += 15) {
            PlayerInfo i = l.get(k + rola);
            String nome = i.getProfile().getName(), id = "g:" + nome;
            boolean on = grupo.contains(nome), ch = chama.containsKey(nome) && !on, hv = id.equals(hov) && !on && !ch;
            if (hv) {
                p.caixa(c[2], x + 2, yy - 1, w - 4, 14);
            }
            String e = tr(on ? "no_grupo" : ch ? "chamando" : "convida");
            float we = p.larg(e);
            cabeca(i.getSkin().texture(), x + 7, yy + 1, 10, 1);
            escreve(p.cabeLinha(nome, w - 31 - we, 3, false), x + 21, yy + 2.5f, claro, -1, 1);
            escreve(e, x + w - 6, yy + 2.5f, on ? 0x78E28C : ch ? c[4] : c[5], 1, 1);
            alvo(id, x + 2, yy - 1, w - 4, 15);
        }
        if (!grupo.isEmpty()) {
            boolean hv = "sai".equals(hov);
            if (hv) {
                p.caixa(c[2], x + 2, yy - 1, w - 4, 14);
            }
            escreve(tr("sair"), x + 7, yy + 2.5f, hv ? 0xFF8C82 : 0xE0645C, -1, 1);
            alvo("sai", x + 2, yy - 1, w - 4, 15);
        }
    }

    // An invite received: over the island, with its two buttons.
    private void convite() {
        String de = ArenaParty.clientInvite;
        if (de.isEmpty() || luta >= 0 || correntes.des >= 0 || fechando || inArena() || T < TEX[0]) {
            return;
        }
        String s = tr("convite", de), sim = tr("aceitar"), nao = tr("recusar");
        float ws = p.larg(sim) + 12, wn = p.larg(nao) + 12, w = Math.max(p.larg(s) + 16, ws + wn + 20), x = Math.round(CX - w / 2), y = 26;
        p.caixa(TINTA, x + 2, y + 3, w, 36, .4f);
        p.caixa(c[0], x, y, w, 36);
        p.caixa(c[5], x, y, w, 1);
        escreve(s, CX, y + 6, mist(c[6], BRANCO, .4f), 0, 1);
        float bx = Math.round(CX - (ws + wn + 4) / 2);
        boolean hs = "aceita".equals(hov), hn = "recusa".equals(hov);
        p.caixa(hs ? 0x5FD87C : 0x34A552, bx, y + 18, ws, 13);
        escreve(sim, bx + ws / 2 + .5f, y + 21, BRANCO, 0, 1);
        p.caixa(hn ? 0xE05A54 : 0xA8302E, bx + ws + 4, y + 18, wn, 13);
        escreve(nao, bx + ws + 4 + wn / 2 + .5f, y + 21, BRANCO, 0, 1);
        alvo("aceita", bx, y + 17, ws, 15);
        alvo("recusa", bx + ws + 4, y + 17, wn, 15);
    }

    private void fichaTorre(int claro, int macio) {
        wr(tr("todos_universos"), TX, 10 + dT, c[5], 0, -1, 1);
        wrG(tr("modo_1"), TX, 21 + dT, claro, 7, 1);
        wrG(tr("modo_2"), TX, 42 + dT, claro, 7, 1);
        List<String> l = p.quebra(tr("dungeon_dica"), TW, 3, false);
        for (int j = 0; j < l.size(); j++) {
            wr(l.get(j), TX, 72 + dT + j * 9.3f, macio, 1, -1, 1);
        }
        wr(tr("dungeon_party"), TX, 131 + dG, claro, 3, -1, 1);
        wr(tr("dungeon_quem"), TX, 142 + dG, c[5], 3, -1, 1);
        wr(tr("dungeon_caos"), TX, 175 + dR, claro, 4, -1, 1);
        wr(tr("dungeon_escolhe"), TX, 186 + dR, c[5], 4, -1, 1);
        rodape(claro, tr("entrar"), !inArena());
    }

    // ---------------------------------------------------------------- the universes on the left, the trail at the bottom

    private void balao(String s, float x, float y, float w, float h) {
        depois.add(() -> {
            p.caixa(c[0], x, y, w, h);
            escreve(s, x + w / 2 + .5f, y + h / 2 - 3.5f, mist(c[6], BRANCO, .4f), 0, 1);
        });
    }

    private void universos(Forca F) {
        float some = -F.abre * 70, a = sai(tempo(UNI, 0)) * (1 - F.abre);
        if (a > 0) {
            String s = tr("titulo");
            float w = p.larg(s, 6, true);
            p.titulo(s, 11, 11, 6, c[5], mist(c[6], BRANCO, .5f), c[0], -1, a);
            long n = todos.stream().filter(ChallengeScreen::venceu).count();
            String q = tr("almas", n, todos.size());
            for (int[] o : new int[][] {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {1, 1}}) {
                escreve(q, 21 + w + o[0], 14.5f + o[1], c[0], -1, a);
            }
            escreve(q, 21 + w, 14.5f, mist(c[6], BRANCO, .5f), -1, a);
        }
        float passo = Math.min(24, (GH - 64) / (float) (NU + 1)), topo = Math.max(46, (GH - passo * (NU + 1)) / 2 + 12);
        topo = Math.min(topo, 46 + (GH - 360) / 4f < 46 ? 46 - Math.min(6, (360 - GH) / 4f) : topo);
        for (int k = 0; k <= NU; k++) {
            float e = tempo(UNI, k + 1);
            if (e <= 0) {
                continue;
            }
            boolean on = u == k, hv = ("u:" + k).equals(hov);
            float y = Math.round(topo + k * passo), w = Math.round((on ? 28 : hv ? 25 : 21) * passa(e, 1.6f) + some);
            p.caixa(TINTA, 0, y + 2, w + 2, 16, .35f);
            p.caixa(on ? c[5] : hv ? c[3] : c[1], 0, y, w, 16);
            p.caixa(on ? mist(c[6], BRANCO, .5f) : c[3], 0, y, w, 1);
            String nome;
            if (k < NU) {
                List<Ch> cs = unis.get(k).desafios;
                int n = 0, rosto = cs.size() - 1;
                for (int q = cs.size() - 1; q >= 0; q--) {
                    n += BookData.won(cs.get(q).id()) ? 1 : 0;
                    rosto = cs.get(q).boss() ? q : rosto;
                }
                Des d = de(k, rosto);
                if (preso(d)) {
                    p.caixa(c[0], w - 15, y + 1.5f, 13, 13);
                    escreve("?", w - 8, y + 3, c[5], 4, 0, 1, false, false);
                } else {
                    cabeca(d.pele, w - 14.5f, y + 2, 12, 1);
                }
                if (F.abre < .05f) {
                    for (int q = 0; q < cs.size() && on && cs.size() > 1; q++) {
                        p.caixa(BookData.won(cs.get(q).id()) ? c[1] : c[4], 2 + q % 2 * 3, y + 2 + q / 2 * 3, 2, 2);
                    }
                    if (n == cs.size()) {
                        p.caixa(0x5AD26E, 0, y, 2, 16);
                    }
                }
                nome = unis.get(k).nome + "  " + n + "/" + cs.size();
            } else {
                int cor = on ? c[0] : c[5];
                p.caixa(cor, w - 12, y + 2, 8, 1);
                p.caixa(cor, w - 13, y + 3, 2, 11);
                p.caixa(cor, w - 5, y + 3, 2, 11);
                p.caixa(0xC82832, w - 10, y + 5, 4, 9);
                nome = tr("modo_dungeons");
            }
            alvo("u:" + k, 0, y - 1, w + 3, 18);
            if (hv && !on) {
                balao(nome, w + 4, y, p.larg(nome) + 12, 16);
            }
        }
    }

    private void trilha(Forca F) {
        if (u == NU) {
            return;
        }
        List<Ch> cs = unis.get(u).desafios;
        Ilhas.Ilha mini = ilhas.mini();
        int n = cs.size();
        if (n < 2 || mini == null) {
            return;
        }
        float z = Z / 1.22f, ps = Math.min(42 * z, (PX0 - 74) / (float) n), x0 = CX + 3 - (n - 1) * ps / 2, Y = GH - 20 * Z + F.abre * 50;
        for (int k = 0; k < n; k++) {
            float e = Math.min(tempo(TRI, k), (pousa - k * 35) / 220);
            if (e <= 0) {
                continue;
            }
            Des d = de(u, k);
            boolean on = d.i == sel, hv = ("i:" + d.id()).equals(hov), pr = preso(d), v = venceu(d);
            float x = x0 + k * ps, w = (on ? 36 : hv ? 31 : 27) * Z * passa(e, 1.6f), y = Y + (k % 2 == 1 ? 3 : -2) - (on ? 3 : 0), h = w * Ilhas.MH / Ilhas.MW;
            if (k < n - 1) {
                // the bridge to the next one: stones, or a chain when it is locked
                float y2 = Y + ((k + 1) % 2 == 1 ? 3 : -2);
                boolean fechado = preso(de(u, k + 1));
                for (int q = 0; q < 5; q++) {
                    float g = .3f + q * .1f, X = x + ps * g, yy = mix(y, y2, g) + sin(g * Math.PI) * 3;
                    if (fechado) {
                        p.caixa(TINTA, X - 1, yy - 1, 4, 4);
                        p.caixa(q % 2 == 1 ? CINZA[4] : CINZA[5], X, yy, 2, 2);
                    } else {
                        p.caixa(TINTA, X, yy + 1, 3, 2, .5f);
                        p.caixa(v ? c[6] : c[3], X, yy, 3, 2);
                    }
                }
            }
            float X = x - w / 2, YY = y - h * Ilhas.FY / Ilhas.H;
            if (on) {
                for (int a = 0; a < 8; a++) {
                    mini(mini.forma(), mini, d.i, X + cos(a / 8f * TAU) * 1.33f, YY + sin(a / 8f * TAU) * 1.33f, w, h, BRANCO);
                }
            }
            mini(pr ? mini.forma() : mini.cor(), mini, d.i, X, YY, w, h, pr ? CINZA[1] : BRANCO);
            if (pr) {
                int o = 0xD6AA4E;
                p.caixa(TINTA, x - 5, y - 9, 10, 11);
                p.caixa(o, x - 2, y - 8, 4, 1);
                p.caixa(o, x - 3, y - 7, 1, 3);
                p.caixa(o, x + 2, y - 7, 1, 3);
                p.caixa(o, x - 4, y - 4, 8, 5);
                p.caixa(TINTA, x - 1, y - 3, 1, 2);
            } else {
                float g = on ? 11 : 9, pula = on ? sin(t / 260) : 0, hx = Math.round(x - g / 2), hy = Math.round(y - g + pula);
                p.caixa(TINTA, hx - 1, hy - 1, g + 2, g + 2);
                cabeca(d.pele, hx, hy, g, 1);
                if (d.chefe()) {
                    float cx = Math.round(x - 3.5f), cy = hy - 8;
                    for (int[] o : new int[][] {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
                        Chefe.coroa(p, cx + o[0], cy + o[1], TINTA, 1);
                    }
                    Chefe.coroa(p, cx, cy, OURO, 1);
                }
                if (v) {
                    p.caixa(TINTA, hx, hy, g, g, .45f);
                    for (int q = 0; q < 5; q++) {
                        p.caixa(VERM, hx + g - 3 + q, hy - 2 + q, 2, 1);
                        p.caixa(VERM, hx + g + 1 - q, hy - 2 + q, 2, 1);
                    }
                }
            }
            alvo("i:" + d.id(), x - ps / 2, y - 17, ps, 34);
            if (hv && !on) {
                String s = pr ? "???" : d.nome;
                float wl = p.larg(s) + 10;
                balao(s, Mth.clamp(x - wl / 2, 30, PX0 - 4 - wl), y - 32, wl, 13);
            }
        }
    }

    private void mini(ResourceLocation im, Ilhas.Ilha folha, int i, float x, float y, float w, float h, int cor) {
        float W = folha.cores()[0], H = folha.cores()[1], u0 = i % Ilhas.COLUNAS * Ilhas.MW, v0 = i / Ilhas.COLUNAS * Ilhas.MH;
        p.feita(im, x, y, w, h, u0 / W, v0 / H, (u0 + Ilhas.MW) / W, (v0 + Ilhas.MH) / H, cor, 1);
    }

    // ---------------------------------------------------------------- sparks, dust, the VS

    private void brilho(Forca F) {
        for (int k = 0; k < 26; k++) {
            float Y = GH - (t * (.007f + hash(k, 1) * .014f) + hash(k, 2) * (GH + 30)) % (GH + 20), X = hash(k, 3) * PX0 + sin(t / 1200 + k) * 7;
            int w = hash(k, 4) > .75f ? 2 : 1;
            p.caixa(mist(c[6], BRANCO, .3f), X, Y, w, w, .65f * lim(Y / 50) * (1 - F.abre) * lim(T / 400));
        }
        float e = (tempo(BON, 0) - 1) * 1.1f;
        if (e > 0 && e < 1 && u != NU && !fechando) {
            poeira(CX, PE + 3, e);
        }
        if (hold > 0 && luta < 0) {
            for (int k = 0; k < 50 * hold; k++) {
                float q = (t / (620 - hash(k, 5) * 250) + hash(k, 6)) % 1, a = hash(k, 7) * TAU, R = (30 + hash(k, 8) * 62) * Z;
                p.caixa(k % 3 != 0 ? BRANCO : c[6], CX + cos(a) * R, PE + sin(a) * R * .42f - q * q * 70, k % 4 != 0 ? 1 : 2, k % 4 != 0 ? 2 : 2, (1 - q) * lim(hold * 2));
            }
        }
    }

    private void poeira(float x, float y, float e) {
        for (int k = 0; k < 44; k++) {
            float a = k / 44f * TAU + hash(k, 1) * .2f, R = (12 + sai(e) * (58 + hash(k, 2) * 40)) * Z, z = 3 * (1 - e) + 1;
            p.caixa(k % 2 == 1 ? mist(c[6], BRANCO, .5f) : c[4], x + cos(a) * R, y + sin(a) * R * .42f - sin(e * Math.PI) * hash(k, 3) * 12, z, z, 1 - e);
        }
    }

    // A name of the VS, in one or two lines so it stays on its side.
    private void placa(String s, float x, float y, int al, float vem, float atraso, float a) {
        if (luta < 560 + atraso) {
            return;
        }
        float e = passa((luta - 560 - atraso) / 240, 1.2f), M = GW / 2f - 34 * Z;
        List<String> l = List.of(s);
        int k = 8;
        while (k > 6 && p.larg(s, k, true) > M) {
            k--;
        }
        if (p.larg(s, k, true) > M && s.contains(" ")) {
            l = List.of(s.split(" ", 2));
            float menor = Float.MAX_VALUE;
            for (int i = s.indexOf(' '); i > 0; i = s.indexOf(' ', i + 1)) {
                float w = Math.max(p.larg(s.substring(0, i)), p.larg(s.substring(i + 1)));
                if (w < menor) {
                    menor = w;
                    l = List.of(s.substring(0, i), s.substring(i + 1));
                }
            }
            while (k > 4 && Math.max(p.larg(l.get(0), k, true), p.larg(l.get(1), k, true)) > M) {
                k--;
            }
        }
        for (int j = 0; j < l.size(); j++) {
            titulo(l.get(j), x + (1 - e) * vem - al * p.larg(l.get(j), k, true) / 2, y + (j - (l.size() - 1) / 2f) * 13 * k / 3, k, c[5], mist(c[6], BRANCO, .6f), c[0], a);
        }
    }

    private void luta(Forca F) {
        float q = luta;
        if (q < 0) {
            return;
        }
        p.solto(BRANCO, -20, -20, GW + 40, GH + 40, F.luz * .55f);
        if (q > 470 && q < 1000) {
            float e = (q - 470) / 530;
            poeira(GW / 2f, PE + 32, e);
            poeira(GW / 2f, PE + 32, e * .6f);
        }
        if (F.txt > 0 && q < 2500) {
            float a = 1 - entra((q - 2050) / 250), y = 22 * Z;
            if (vs == null) {
                placa(tr("modo_dungeons"), GW / 2f, y, 0, 0, 0, a);
            } else {
                Des d = todos.get(sel);
                placa(tr(ArenaParty.clientParty.isEmpty() ? "voce" : "voces"), GW / 2f - 24 * Z, y, 1, -240, 0, a);
                placa(d.nome, GW / 2f + 24 * Z, y, -1, 240, 60, a);
                float av = a * lim((q - 800) / 120);
                if (av > 0) {
                    float z = mix(2.4f, 1, sai((q - 800) / 160));
                    p.ps.pushPose();
                    p.ps.translate(GW / 2f, y, 0);
                    p.ps.scale(z, z, 1);
                    for (int j = -1; j <= 1; j++) {
                        for (int i = -1; i <= 1; i++) {
                            escreve("VS", i * 2.67f + 1.33f, j * 2.67f - 9.33f, TINTA, 8, 0, av, false, false);
                        }
                    }
                    escreve("VS", 1.33f, -9.33f, 0xFF423A, 8, 0, av, false, false);
                    p.ps.popPose();
                }
                float e = sai((q - 900) / 260) * a;
                String s = d.c.lugar();
                if (e > 0) {
                    if (!s.isEmpty()) {
                        float w = (p.larg(s, 5, false) + 26) * e;
                        p.caixa(c[0], GW / 2f - w / 2, GH - 32, w, 20, .92f * a);
                        escreve(s, GW / 2f, GH - 28, mist(c[6], BRANCO, .6f), 5, 0, lim(e * 3 - 2), false, false);
                    }
                    if (ChallengeArenas.clientHard) {
                        escreve(tr("modo_dificil"), GW / 2f, GH - 43, 0xFF8C82, 3, 0, e, false, true);
                    }
                }
                if (q >= ESPERA && F.branco <= 0) {
                    // still loading: a quiet line, the VS stays on
                    escreve(tr("arena_carregando") + ".".repeat(1 + (int) (t / 330) % 3), GW / 2f, GH - 10, mist(c[6], BRANCO, .3f), 3, 0, .9f, false, true);
                }
            }
        }
        p.solto(BRANCO, -20, -20, GW + 40, GH + 40, F.branco);
    }

    // The flash when the chains break, and the words.
    private void avisoCena() {
        float q = correntes.des - Correntes.QUEBRA;
        if (correntes.des < 0 || q < 0) {
            return;
        }
        if (q < 260) {
            float a = 1 - q / 260;
            p.solto(BRANCO, 0, 0, GW, GH, .5f * a * a);
        }
        float e = lim((q - 260) / 170), a = lim((Correntes.FIM - Correntes.QUEBRA - q) / 220);
        if (e <= 0 || a <= 0) {
            return;
        }
        float z = mix(1.9f, 1, sai(e));
        p.ps.pushPose();
        p.ps.translate(CX, PE + 62 * Z, 0);
        p.ps.scale(z, z, 1);
        titulo(tr("liberado"), 0, 0, 8, c[5], mist(c[6], BRANCO, .6f), c[0], a * lim(e * 3));
        p.ps.popPose();
    }

    // ---------------------------------------------------------------- choices

    private void escolhe(Des d) {
        if (u == d.u && sel == d.i) {
            return;
        }
        if (d.u != u) {
            pousa = 0;
        }
        u = d.u;
        guarda[u] = d.pos;
        sel = d.i;
        ultimo = d.id();
        hold = 0;
        seg = 0;
        giro = 0;
    }

    private void universo(int k) {
        k = Math.floorMod(k, NU + 1);
        if (!livre() || k == u) {
            return;
        }
        if (k == NU) {
            u = NU;
            hold = 0;
            seg = 0;
            lista = false;
        } else {
            pousa = 0;
            sel = -1;
            escolhe(de(k, guarda[k]));
        }
    }

    private void anda(int d) {
        if (u < NU && livre()) {
            int q = guarda[u] + d;
            if (q >= 0 && q < unis.get(u).desafios.size()) {
                escolhe(de(u, q));
            }
        }
    }

    private void partyAction(int action, String name) {
        PacketDistributor.sendToServer(new ModPayloads.ArenaPartyAction(action, name));
        if (action != 0) {
            ArenaParty.clientInvite = "";
        }
        if (action == 2) {
            som.toca("lista", -12, .85f);
        }
    }

    // A click during the scene: first to the break, then to the end.
    private void pulaCena() {
        correntes.des = correntes.des < Correntes.QUEBRA ? Correntes.QUEBRA - 1 : Correntes.FIM;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (luta >= 0 || button != 0 || fechando || todos.isEmpty()) {
            return true;
        }
        if (correntes.des >= 0) {
            pulaCena();
            return true;
        }
        float k = (float) (minecraft.getWindow().getGuiScale() / S);
        mx = (float) mouseX * k;
        my = (float) mouseY * k;
        String a = hov = acha(mx, my);
        if (lista && (a == null || !a.startsWith("g:") && !a.equals("grupo") && !a.equals("sai"))) {
            lista = false;
            return true;
        }
        if (a == null) {
            return true;
        }
        switch (a) {
            case "preso" -> correntes.nega = 1;
            case "botao" -> seg = 1;
            case "boneco" -> {
                arrasta = true;
                arrX = mx;
                arrG = giro;
            }
            case "grupo" -> {
                if (inArena()) {
                    PacketDistributor.sendToServer(new ModPayloads.ChallengeLeave());
                    som.toca("fecha", -7);
                    some();
                } else {
                    lista = !lista;
                    rola = 0;
                }
            }
            case "sai" -> partyAction(3, "");
            case "aceita" -> partyAction(1, ArenaParty.clientInvite);
            case "recusa" -> partyAction(2, ArenaParty.clientInvite);
            case "d:0", "d:1" -> {
                boolean hard = a.equals("d:1");
                if (ChallengeArenas.clientHard != hard) {
                    ChallengeArenas.clientHard = hard;
                    PacketDistributor.sendToServer(new ModPayloads.ArenaHard(hard));
                }
            }
            default -> {
                String r = a.substring(2);
                if (a.startsWith("g:") && !ArenaParty.clientParty.contains(r) && !chama.containsKey(r)) {
                    chama.put(r, t);
                    partyAction(0, r);
                } else if (a.startsWith("u:")) {
                    universo(Integer.parseInt(r));
                } else if (a.startsWith("i:")) {
                    todos.stream().filter(d -> d.id().equals(r) && d.i != sel).findFirst().ifPresent(d -> {
                        escolhe(d);
                    });
                }
            }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            arrasta = false;
            if (seg == 1) {
                seg = 0;
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int d = scrollY < 0 ? 1 : -1;
        if (scrollY == 0 || !livre()) {
            return true;
        }
        if (lista) {
            rola += d;
        } else if (mx < 40) {
            universo(u + d);
        } else {
            anda(d);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (luta >= 0 || fechando && key != GLFW.GLFW_KEY_ESCAPE) {
            return true;
        }
        switch (key) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE -> {
                if (presa) {
                    return true;
                }
                presa = true;
                int a = alma();
                if (correntes.des >= 0) {
                    pulaCena();
                } else if (a < 0 ? inArena() : preso(todos.get(a))) {
                    correntes.nega = 1;
                } else {
                    seg = 2;
                }
            }
            case GLFW.GLFW_KEY_LEFT -> anda(-1);
            case GLFW.GLFW_KEY_RIGHT -> anda(1);
            case GLFW.GLFW_KEY_UP -> universo(u - 1);
            case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_TAB -> universo(u + 1);
            default -> {
                return super.keyPressed(key, scanCode, modifiers);
            }
        }
        return true;
    }

    @Override
    public boolean keyReleased(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_SPACE) {
            presa = false;
            if (seg == 2) {
                seg = 0;
            }
        }
        return super.keyReleased(key, scanCode, modifiers);
    }

    // Esc: the island goes away first; a second one closes it at once.
    @Override
    public void onClose() {
        if (fechando || todos.isEmpty()) {
            some();
            return;
        }
        fechando = true;
        T = Math.min(T, FIM);
        lista = false;
        seg = 0;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return luta < 0;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
