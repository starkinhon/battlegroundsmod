// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.PAPEL;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.TINTA;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.cor;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.client.convidado.Elenco;
import com.starkinhon.battlegroundsmod.client.fx.DespertarFx;
import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.client.livro.Janela;
import com.starkinhon.battlegroundsmod.client.livro.Boneco;
import com.starkinhon.battlegroundsmod.client.livro.Cristal;
import com.starkinhon.battlegroundsmod.client.livro.Descoberta;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Sons;
import com.starkinhon.battlegroundsmod.client.livro.Turma;
import com.starkinhon.battlegroundsmod.client.outfit.Outfits;
import com.starkinhon.battlegroundsmod.convidado.Convidados;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.Progression;
import com.starkinhon.battlegroundsmod.power.SoulSync;
import com.starkinhon.battlegroundsmod.skill.ChallengeSpec;
import com.starkinhon.battlegroundsmod.skill.ProgressionSpec;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

// Livro das Almas, made again from zero (web preview approved by Stark 2026-12-27, "que coisa mais linda"). A real open
// book: the soul's figure stands on the left page, its name, skills, Sincronia and the hold-to-absorb button are on the
// right one. The other souls of the chapter are tabs on the side, the chapters (Almas Divinas and one per anime) are tabs
// on top, and the ribbon marks the soul worn. "Ver prévia" folds the figure and glues the recorded videos of the skills on
// the left page. A Divine Soul's page is dark with lit letters, fire and a light of its own; a SubAlma's is plain paper.
// The last chapter, "Suas almas", has everyone the player has (livro/Turma), and a soul just won is discovered the first
// time the book opens (livro/Descoberta).
// Everything is drawn in units of 640 x 360 (the interface at size 3 in 1920 x 1080) whatever the GUI scale is
// (livro/Pincel), and every pose comes from the clock, so closing halfway goes back from where it was.
public class PowerSelectScreen extends Screen {
    private static final String K = "screen.soulsbattlegrounds.soul_book.";
    private static final ResourceLocation POEIRA = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "livro_poeira");
    private static final float TAU = Mth.TWO_PI;
    // the book: middle, page width, top and height; tab width, margin, skill size and step
    private static final int CX = 320, PW = 272, PY = 36, PH = 296, AW = 22, M = 18, CEL = 39, PAS = 42, LT = PW - M * 2, BOTY = 250, BOTH = 29;
    // the clock, in ms: when the figure starts to stand, when the opening ends, how long it takes to stand, a sheet, the
    // absorb and the one-use book turning to dust
    private static final float CENA = 1010, FIM = 1870, CENAFIM = 720, DUR = 430, ABS = 1750, PO = 1900;
    // order of the keys in the grid (Z X C B V) and the pose the figure makes for each number % 5
    private static final int[] CHAVE = {0, 1, 2, 4, 3};
    private static final String[] TECLA = {"Z", "X", "C", "V", "B"}, POSES = {"palma", "golpe", "aberto", "aberto", "sinal"};
    // Each Divine Soul weighs half a SubAlma in the one-use book's random pick (Stark 2026-12-01: "leve chance reduzida
    // pra vir divina").
    private static final float RANDOM_DIVINE_WEIGHT = 0.5f;

    private record Capitulo(String nome, List<Integer> ids) {
    }

    // What the mouse can hit: here in the book's units, and in GUI units for the dev scripts (soulsdev TelaMouse).
    private record Area(String id, float x, float y, float w, float h) {
    }

    private record Hit(String id, int x, int y, int w, int h) {
    }

    private static final class Folha {
        final int de, alvo, d;
        float t;
        boolean som;

        Folha(int de, int alvo, int d, float t) {
            this.de = de;
            this.alvo = alvo;
            this.d = d;
            this.t = t;
        }
    }

    // A sheet in the air this frame: p = 0 lying on the right, 1 on the left.
    private record Voo(int frente, int verso, float p, int k) {
    }

    private record Grade(boolean shift, List<Integer> cols, float x0, float y1) {
        float x(int n) {
            return x0 + cols.indexOf(n % 5) * PAS;
        }

        float y(int n) {
            return n > 4 ? y1 + PAS + 1 : y1;
        }
    }

    private record Nome(List<String> linhas, int k, float h) {
    }

    private final Pincel p = new Pincel();
    private final Cristal cristal = new Cristal(p);
    private final Descoberta descoberta = new Descoberta(p);
    private final Turma turma = new Turma(p);
    private final Sons som = new Sons("livro");
    private Palco palco;
    private Pincel.Alvo corpo, vulto, cena;
    private final Map<String, Pincel.Alvo> fotos = new LinkedHashMap<>(16, .75f, true);
    private final List<Area> areas = new ArrayList<>();
    private final List<Hit> hits = new ArrayList<>();
    private final Map<Integer, Nome> nomes = new HashMap<>();

    private List<Alma> almas = List.of();
    private final List<Capitulo> caps = new ArrayList<>();
    private final Map<Integer, Elenco.Personagem> convidados = new HashMap<>();
    private int S = 3;
    private float OX, OY;

    // clock and state
    private long antes = -1;
    private float t = 0, T = 0;
    private boolean fechando = false;
    private int vestida = -1, sel = 0, base = 0, pend = -1, cenaI = 0;
    private float cenaT = 0;
    private final List<Folha> folhas = new ArrayList<>();
    private float hold = 0, abs = -1, solta = -1, fita = 1, po = -1, barra = 0, trocaPele = 999, imp = 999, fogoT = 0, clar = 0;
    private float teima = 0;
    private int impI = -1;
    // holding: 0 no, 1 mouse, 2 key, 3 by itself (the random pick)
    private int seg = 0;
    private boolean auto = false;
    private boolean arrasta = false;
    private float arrX, arrG, giro = 0, mx, my, sx, sy;
    private String hov = null;
    private int nota = -1, acordaN = -1;
    private float notaA = 0, acordaT = 0;
    private float[] pose, abaS;
    private int poseDe = -1, capA = -1;
    private float capV = 3;
    private final Map<Integer, Integer> ultima = new HashMap<>();
    private final float[][] tons = new float[7][];
    private int[] c = new int[7];
    // the page "Suas almas": its place in the book, and the soul its color comes from
    private int todas = -1, corTodas = -1;
    // the page being discovered and for how long, and the figure as it stands in this frame (middle, feet, stretch)
    private int desI = -1;
    private float des = 0, passada = 0;
    private float[] emPe;
    // a key held down repeats: only the first press counts
    private boolean presa = false;

    // "Ver prévia" (Stark 2026-12-27): the recorded videos of the soul's skills (Previas) glued on the left page. While it
    // is open, a click on a skill plays that skill instead of awakening it, and a click on the video makes it big.
    private boolean filme = false, grande = false;
    private float filmeT = 0, grandeT = 0;
    private int clip = 0;
    private PreviaVideo video;
    private Previas.Clip tocando;

    private DynamicTexture poeira;
    private float[] limiar;

    // "Trocar de alma" (power/SoulSwapHint, Stark 2026-11-21): the server said to show the card; it waits until the book is
    // open, then stays on top of it until "Entendi" (or Space, Enter, Esc).
    private static boolean swapHintPending = false;
    private long swapHintAt = -1;

    public static void showSwapHint() {
        // "Balões de dica" off (Experiência do jogador): the card is not shown (the server already marked it seen)
        swapHintPending = com.starkinhon.battlegroundsmod.client.fx.FxConfig.hints();
    }

    public static void clearSwapHint() {
        swapHintPending = false;
    }

    // Opened by the one-use Livro das Almas (item/SoulBookOnceItem): every soul can be picked, once; the pick goes to
    // the server as SoulBookPick (the book is used up there). The player's own kit is not offered, the soul worn is not
    // picked again and nothing is released from here.
    private final boolean once;
    // the one pick of that book was made: nothing else is picked, and the book turns to dust after the absorb
    private boolean spent = false;

    public PowerSelectScreen() {
        this(false);
    }

    private PowerSelectScreen(boolean once) {
        super(Component.translatable("screen.soulsbattlegrounds.select_power"));
        this.once = once;
    }

    // U opens the book, wherever the player is.
    public static void open() {
        open(false);
    }

    // The one-use Livro das Almas: the same book, every soul open.
    public static void openOnce() {
        open(true);
    }

    private static void open(boolean once) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        SkillIcons.reload();
        com.starkinhon.battlegroundsmod.client.x1.Traco.esquece();
        mc.setScreen(new PowerSelectScreen(once));
        // Singleplayer (not open to LAN): the world freezes while the book is open (isPauseScreen), so freeze
        // the world sounds too, like the ESC menu does. Closing the screen resumes them (Minecraft.setScreen(null)).
        if (pausesWorld(mc)) {
            mc.getSoundManager().pause();
        }
        // the server answers only when the "Trocar de alma" card is due (once per player)
        if (mc.getConnection() != null) {
            PacketDistributor.sendToServer(new ModPayloads.SoulSwapHint());
        }
    }

    // ---------------------------------------------------------------- what the player has

    private String current() {
        if (minecraft == null || minecraft.player == null) {
            return "";
        }
        String guest = Convidados.de(minecraft.player);
        return guest.isEmpty() ? minecraft.player.getData(ModAttachments.POWER).power : Convidados.PREFIXO + guest;
    }

    private int indice(String id) {
        for (Alma a : almas) {
            if (a.power().id().equals(id)) {
                return a.i();
            }
        }
        return -1;
    }

    private static String uniId(Power p) {
        ProgressionSpec spec = ProgressionSpec.get();
        String id = spec == null || spec.universos() == null ? null : spec.universos().get(p.id());
        return id == null ? "" : id;
    }

    private static String uniName(Power p) {
        String id = uniId(p);
        ChallengeSpec spec = ChallengeSpec.get();
        if (spec != null) {
            for (ChallengeSpec.Universe u : spec.universos()) {
                if (u.id().equals(id)) {
                    return u.nome();
                }
            }
        }
        return switch (p.id()) {
            case "rubber_boy", "barbanegra" -> "One Piece";
            case "one_punch" -> "One Punch Man";
            case "makima" -> "Chainsaw Man";
            case "shigaraki" -> "My Hero Academia";
            case "pain" -> "Naruto";
            case "gilgamesh" -> "Fate";
            case "jinwoo" -> "Solo Leveling";
            default -> "";
        };
    }

    // The soul can be put on from here: outside progression all are free; with it, souls already worn (or creative).
    private boolean tem(int i) {
        Power p = almas.get(i).power();
        if (convidado(i) != null) {
            return true;
        }
        if (p == Powers.INATA) {
            return SoulSync.innateAny(minecraft.player) || p.id().equals(current());
        }
        return once || !Progression.clientOn || minecraft.player.isCreative() || SoulSync.known(minecraft.player, p.id()) || p.id().equals(current());
    }

    // The one-use book is for a soul not yet had (Stark 2026-12-04): one already won (or worn) stays in the normal book,
    // so the book is never spent on nothing new.
    private boolean jaTeve(int i) {
        String id = almas.get(i).power().id();
        return id.equals(current()) || SoulSync.known(minecraft.player, id);
    }

    // Won and not yet seen in the book: its pages stay covered until the discovery ends.
    private boolean coberta(int i) {
        return i != todas && convidado(i) == null && !once && Progression.clientOn && !minecraft.player.isCreative() && !inata(i) && tem(i)
                && minecraft.player.getData(ModAttachments.UNSEEN_SOULS).contains(almas.get(i).power().id());
    }

    private int proximaCoberta() {
        return almas.stream().mapToInt(Alma::i).filter(this::coberta).findFirst().orElse(-1);
    }

    private boolean descobrindo() {
        return desI >= 0 && desI == sel && coberta(sel);
    }

    private void descobriu() {
        String id = almas.get(sel).power().id();
        SoulSync.seen(minecraft.player, id);
        PacketDistributor.sendToServer(new ModPayloads.SoulSeen(id));
        desI = -1;
        barra = 0;
    }

    // A click during the discovery: first to the hit, then to the end.
    private boolean pula() {
        if (!descobrindo()) {
            return false;
        }
        float b = Descoberta.bate(divina(sel));
        des = des < b ? b - 1 : Math.max(des, Descoberta.fim(divina(sel)) - 1);
        return true;
    }

    private boolean desperta(int i, Alma.Skill k) {
        Power p = almas.get(i).power();
        if (convidado(i) != null) {
            return true;
        }
        if (p == Powers.INATA) {
            return SoulSync.taughtKnown(minecraft.player, p, k.slot());
        }
        if (!tem(i)) {
            return false;
        }
        if (!Progression.clientOn) {
            return true;
        }
        if (SoulSync.formSlots(p).contains(k.slot())) {
            return SoulSync.awake(minecraft.player, p, k.slot());
        }
        return SoulSync.taught(p, k.slot()) ? SoulSync.knowsTaught(minecraft.player) : k.slot() == 0 || SoulSync.get(minecraft.player, p.id()).has(k.slot());
    }

    private boolean podeDespertar(int i, Alma.Skill k) {
        Power p = almas.get(i).power();
        return Progression.clientOn && !once && convidado(i) == null && p != Powers.INATA && p.id().equals(current()) && !desperta(i, k)
                && SoulSync.canAwaken(minecraft.player, p, k.slot());
    }

    // The main button: 'v' absorb, 's' let go, 'n' not yours, 'j' already yours (one-use book).
    private char botao(int i) {
        if (i == todas) {
            return 'n';
        }
        if (once && (spent && abs < 0 || i != vestida && jaTeve(i) && abs < 0 || i == vestida)) {
            return 'j';
        }
        return !tem(i) ? 'n' : i == vestida ? 's' : 'v';
    }

    private boolean inata(int i) {
        return almas.get(i).power() == Powers.INATA;
    }

    // The guest behind this page (another mod's character, convidado/Convidados), or null.
    private Elenco.Personagem convidado(int i) {
        return convidados.get(i);
    }

    private boolean divina(int i) {
        return almas.get(i).divina();
    }

    private String keyLabel(Power p, int slot) {
        String k = TECLA[SkillIcons.index(slot) % 5];
        try {
            k = Keybinds.forSlot(p, slot).getTranslatedKeyMessage().getString();
        } catch (RuntimeException ignored) {
        }
        return k.length() > 3 ? k.substring(0, 3) : k;
    }

    // The slot of a skill's number (the other way of SkillIcons.index).
    private static int slotOf(int n) {
        return n == 4 ? PowerData.SLOT_EXTRA : n == 9 ? PowerData.SLOT_SHIFT_EXTRA : n >= 5 ? PowerData.SLOT_SHIFT + n - 5 : n;
    }

    private static String tr(String key, Object... args) {
        return I18n.get(K + key, args);
    }

    private record Pele(ResourceLocation tex, boolean slim) {
    }

    // The soul's skin; the player's own for the innate kit and for the worn soul with "Aparência da Alma" off.
    private Pele pele(int i) {
        String id = almas.get(i).power().id();
        if (convidado(i) != null) {
            return new Pele(convidado(i).pele(), convidado(i).fino());
        }
        if (!inata(i) && SoulSkins.exists(id) && (i != vestida || once || abs >= 0 || SoulSkins.selfOn())) {
            return new Pele(SoulSkins.texture(id), SoulSkins.slim(id));
        }
        PlayerSkin s = minecraft.getSkinManager().getInsecureSkin(minecraft.player.getGameProfile());
        return new Pele(s.texture(), s.model() == PlayerSkin.Model.SLIM);
    }

    // ---------------------------------------------------------------- setup

    private Janela janela;

    @Override
    protected void init() {
        if (almas.isEmpty()) {
            monta();
        }
        nomes.clear();
        janela = Janela.pagina();
        int s = janela.S();
        if (s != S || palco == null) {
            S = s;
            soltaAlvos();
            p.S = S;
            corpo = new Pincel.Alvo(300, 320, S);
            vulto = new Pincel.Alvo(300, 320, S);
            if (palco == null) {
                palco = new Palco(p);
            }
        }
        OX = Mth.floor((janela.w() - 640 * S) / 2f) / (float) S;
        OY = Mth.floor((janela.h() - 360 * S) / 2f) / (float) S;
        if (cena != null) {
            cena.apaga();
            cena = null;
        }
    }

    private void monta() {
        List<Alma> l = new ArrayList<>();
        List<Integer> ids = new ArrayList<>();
        if (!once) {
            // The player's own kit with every technique a master taught (Kamehameha, Rasengan), to go back to it.
            for (Power q : Powers.innate()) {
                if (SoulSync.innateAny(minecraft.player) || q.id().equals(current())) {
                    ids.add(l.size());
                    l.add(Alma.de(l.size(), 0, q, ""));
                }
            }
        }
        for (Power q : Powers.divine()) {
            ids.add(l.size());
            l.add(Alma.de(l.size(), 0, q, uniName(q)));
        }
        caps.add(new Capitulo(I18n.get("screen.soulsbattlegrounds.select_power.divine"), List.copyOf(ids)));
        // one chapter per anime, in the order of the challenges' universes
        Map<String, List<Power>> por = new LinkedHashMap<>();
        ChallengeSpec spec = ChallengeSpec.get();
        if (spec != null) {
            spec.universos().forEach(u -> por.put(u.nome(), new ArrayList<>()));
        }
        for (Power q : Powers.sub()) {
            String u = uniName(q);
            por.computeIfAbsent(u.isEmpty() ? I18n.get("screen.soulsbattlegrounds.select_power.sub") : u, x -> new ArrayList<>()).add(q);
        }
        por.forEach((nome, qs) -> {
            if (qs.isEmpty()) {
                return;
            }
            List<Integer> n = new ArrayList<>();
            for (Power q : qs) {
                n.add(l.size());
                l.add(Alma.de(l.size(), caps.size(), q, nome));
            }
            caps.add(new Capitulo(nome, List.copyOf(n)));
        });
        // another mod's characters, free for everyone (the one-use book is for souls, so they are not in it)
        if (!once && Convidados.mod() != null) {
            List<Integer> n = new ArrayList<>();
            for (Elenco.Personagem q : Elenco.todos()) {
                n.add(l.size());
                convidados.put(l.size(), q);
                l.add(Alma.convidado(l.size(), caps.size(), q));
            }
            if (!n.isEmpty()) {
                caps.add(new Capitulo(Elenco.nome(), List.copyOf(n)));
            }
        }
        almas = l;
        todas = l.size();
        vestida = indice(current());
        l.add(null);
        pintaTodas();
        caps.add(new Capitulo(tr("all"), List.of(todas)));
        abaS = new float[almas.size()];
        java.util.Arrays.fill(abaS, 1);
        int nova = proximaCoberta();
        sel = nova >= 0 ? nova : vestida >= 0 ? vestida : inata(0) && almas.size() > 1 ? 1 : 0;
        base = cenaI = sel;
        cenaT = CENAFIM;
        for (int i = 0; i < 7; i++) {
            int v = almas.get(sel).r()[i];
            tons[i] = new float[] {v >> 16 & 255, v >> 8 & 255, v & 255};
        }
        clar = divina(sel) ? tem(sel) ? 1 : .45f : 0;
    }

    // "Suas almas" is written in the color of the soul worn.
    private void pintaTodas() {
        corTodas = vestida;
        almas.set(todas, new Alma(todas, almas.get(todas - 1).cap() + 1, new Power("todas", 0, 1, List.of()), false,
                almas.get(Math.max(0, vestida)).r(), tr("all"), "", "", "guarda", null, List.of()));
    }

    private void soltaAlvos() {
        cristal.fecha();
        descoberta.soltaAlvo();
        turma.fecha();
        fotos.values().forEach(Pincel.Alvo::apaga);
        fotos.clear();
        for (Pincel.Alvo a : new Pincel.Alvo[] {corpo, vulto, cena}) {
            if (a != null) {
                a.apaga();
            }
        }
        corpo = vulto = cena = null;
    }

    // ---------------------------------------------------------------- arithmetic

    private static float lim(float v) {
        return Mth.clamp(v, 0, 1);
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

    private static float hash(int x, int y) {
        return Palco.hash(x, y);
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

    // ---------------------------------------------------------------- turning pages

    private void vaiPra(int i) {
        if (i == sel || i < 0 || i >= almas.size() || abs >= 0 || po >= 0 || fechando || auto) {
            return;
        }
        if (descobrindo()) {
            descobriu();
        }
        hold = 0;
        seg = 0;
        sel = i;
        ultima.put(almas.get(i).cap(), i);
        nota = -1;
        clip = 0;
        grande = false;
        if (Previas.of(almas.get(i).power().id()).isEmpty()) {
            filme = false;
        }
        folheia(i);
    }

    private void folheia(int i) {
        int atual = folhas.isEmpty() ? base : folhas.get(folhas.size() - 1).alvo;
        if (atual == i) {
            pend = -1;
            return;
        }
        int d = i > atual ? 1 : -1;
        if (!folhas.isEmpty() && folhas.get(0).d != d || folhas.size() > 5) {
            pend = i;
            return;
        }
        pend = -1;
        int n = Math.min(3, Math.abs(i - atual)), de = atual;
        boolean voando = !folhas.isEmpty();
        for (int k = 1; k <= n; k++) {
            int a = k == n ? i : Math.round(Mth.lerp(k / (float) n, atual, i));
            if (a == de) {
                continue;
            }
            float u = folhas.isEmpty() ? Float.MAX_VALUE : folhas.get(folhas.size() - 1).t - 85;
            folhas.add(new Folha(de, a, d, Math.min(voando ? 0 : -110, u)));
            de = a;
        }
    }

    // While the random pick flips, only the page already turned counts, so the result is not given away.
    private int avista() {
        if (!auto || folhas.isEmpty()) {
            return sel;
        }
        int i = folhas.get(0).de;
        for (Folha f : folhas) {
            if (f.t > DUR * .5f) {
                i = f.alvo;
            }
        }
        return i;
    }

    private void capitulo(int n) {
        n = Math.floorMod(n, caps.size());
        if (n == almas.get(sel).cap()) {
            return;
        }
        Integer u = ultima.get(n);
        List<Integer> ids = caps.get(n).ids;
        vaiPra(u != null ? u : vestida >= 0 && almas.get(vestida).cap() == n ? vestida : ids.get(n == 0 && inata(0) && ids.size() > 1 ? 1 : 0));
    }

    // "Aleatório" of the one-use book: flips fast, stops at a soul not had yet and absorbs it by itself.
    private void sorteia() {
        if (!once || spent || auto || !folhas.isEmpty() || abs >= 0 || po >= 0 || fechando) {
            return;
        }
        List<Alma> pool = almas.stream().filter(s -> s.i() != todas && s.i() != vestida && !jaTeve(s.i())).toList();
        if (pool.isEmpty()) {
            return;
        }
        double total = pool.stream().mapToDouble(s -> s.divina() ? RANDOM_DIVINE_WEIGHT : 1).sum(), r = Math.random() * total;
        int i = pool.get(pool.size() - 1).i();
        for (Alma s : pool) {
            r -= s.divina() ? RANDOM_DIVINE_WEIGHT : 1;
            if (r < 0) {
                i = s.i();
                break;
            }
        }
        filme = grande = false;
        hold = 0;
        nota = -1;
        int[] quando = {0, 130, 265, 410, 570, 755, 980, 1270};
        int de = sel;
        for (int k = 0; k < 8; k++) {
            int a = i;
            for (int j = 0; k < 7 && j < 20 && (j == 0 || a == de || a == i); j++) {
                a = (int) (Math.random() * todas);
            }
            folhas.add(new Folha(de, a, 1, -60 - quando[k]));
            de = a;
        }
        sel = i;
        ultima.put(almas.get(i).cap(), i);
        auto = true;
    }

    // ---------------------------------------------------------------- the clock

    private void passo(float d) {
        t += d;
        T = Mth.clamp(T + d * (fechando ? -1.9f : 1), 0, fechando ? FIM : FIM + 400);
        if (corTodas != vestida) {
            pintaTodas();
        }
        int av = avista();
        int[] al = almas.get(av).r();
        float k = 1 - exp(-d / 130);
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 3; j++) {
                tons[i][j] += ((al[i] >> 16 - j * 8 & 255) - tons[i][j]) * k;
            }
            c[i] = Math.round(tons[i][0]) << 16 | Math.round(tons[i][1]) << 8 | Math.round(tons[i][2]);
        }
        clar += ((!divina(av) ? 0 : coberta(av) && !(descobrindo() && av == sel && des > Descoberta.bate(true)) ? .15f : tem(av) ? 1 : .45f) - clar) * (1 - exp(-d / 220));
        sx += (Mth.clamp(mx / 320 - 1, -1, 1) - sx) * (1 - exp(-d / 140));
        sy += (Mth.clamp(my / 180 - 1, -1, 1) - sy) * (1 - exp(-d / 140));
        if (!arrasta) {
            giro *= exp(-d / 420);
        }
        // sheets
        if (!folhas.isEmpty()) {
            float v = pend >= 0 || folhas.size() > 3 && !auto ? 2.4f : 1;
            boolean fim = true;
            for (Folha f : folhas) {
                f.t += d * v;
                if (f.t > 0 && !f.som) {
                    f.som = true;
                    // many at once come out lower
                    if (t - folhaEm > 55) {
                        folhaEm = t;
                        som.folha(folhas.size() > 3 ? -3 : 0);
                    }
                }
                fim &= f.t >= DUR;
            }
            if (fim) {
                base = folhas.get(folhas.size() - 1).alvo;
                folhas.clear();
                if (pend >= 0) {
                    int q = pend;
                    pend = -1;
                    folheia(q);
                }
            }
        }
        // the figure folds before the page turns (or the film comes) and stands up when the page lands
        boolean foto = filme && !fechando;
        if (cenaI == sel && folhas.isEmpty() && !foto && filmeT <= 0) {
            if (cenaT == 0) {
                barra = 0;
            }
            cenaT = Math.min(CENAFIM, cenaT + d);
        } else if (filmeT <= 0 || !folhas.isEmpty()) {
            cenaT = Math.max(0, Math.min(cenaT, 560) - d * 4.6f);
            if (cenaT <= 0 && folhas.isEmpty()) {
                cenaI = sel;
            }
        }
        filmeT = foto && folhas.isEmpty() && cenaT <= 0 ? Math.min(400, filmeT + d) : foto && folhas.isEmpty() ? filmeT : Math.max(0, filmeT - d * 4);
        grandeT = Mth.clamp(grandeT + (grande && filmeT > 0 ? d : -d) / 220, 0, 1);
        if (filmeT <= 0 && !foto) {
            fechaVideo();
        }
        barra = Math.min(1, barra + d / 600);
        // a Divine Soul that is yours lands with a hit when its figure finishes standing up
        imp += d;
        float te = Math.min(cenaT, T - CENA);
        if (T < CENA) {
            impI = -1;
        } else if (te > 330 && impI != cenaI && !fechando) {
            impI = cenaI;
            if (divina(cenaI) && tem(cenaI) && !coberta(cenaI) && abs < 0) {
                imp = 0;
            }
        }
        // the tabs run with the sheet
        int cp = almas.get(sel).cap();
        if (capA != cp) {
            capV = capA < 0 ? 3 : 0;
            capA = cp;
        }
        if (auto && !folhas.isEmpty()) {
            capV = 0;
        }
        capV = Math.min(3, capV + d / 400);
        for (int i : caps.get(cp).ids) {
            float v = i < sel ? 0 : 1;
            for (Folha f : folhas) {
                if (i >= Math.min(f.de, f.alvo) && i < Math.max(f.de, f.alvo)) {
                    float e = vai(f.t / DUR);
                    v = f.d > 0 ? 1 - e : e;
                }
            }
            abaS[i] = v;
        }
        // the figure makes the pose of the skill under the mouse
        float[] parada = convidado(cenaI) != null ? convidado(cenaI).pose() : Boneco.pose(almas.get(cenaI).pose());
        if (poseDe != cenaI) {
            poseDe = cenaI;
            pose = parada;
        }
        int sk = skillDoMouse();
        float[] al2 = parada;
        if (sk >= 0) {
            al2 = Boneco.pose(POSES[sk % 5]);
            if (al2 == parada) {
                al2 = Boneco.pose("golpe");
            }
        }
        pose = Boneco.mistura(pose, al2, 1 - exp(-d / 75));
        trocaPele += d;
        descobre(d);
        segura(d);
        if (acordaN >= 0 && (acordaT += d) > 520) {
            acordaN = -1;
        }
        if (sk >= 0) {
            nota = sk;
            notaA = Math.min(1, notaA + d / 130);
        } else {
            notaA = Math.max(0, notaA - d / 130);
        }
    }

    // A soul just won: when its page lands the discovery starts by itself, and then goes on to the next one.
    private void descobre(float d) {
        if (fechando) {
            desI = -1;
            return;
        }
        if (!coberta(sel) || !folhas.isEmpty() || cenaI != sel || cenaT < 460 || T <= CENA + 460 || swapHintAt >= 0) {
            return;
        }
        if (desI != sel) {
            desI = sel;
            des = 0;
        }
        boolean dv = divina(sel);
        float antes = des;
        des += d;
        if (antes < Descoberta.bate(dv) && des >= Descoberta.bate(dv)) {
            trocaPele = 0;
            if (dv) {
                imp = 0;
            }
        }
        if (des >= Descoberta.fim(dv)) {
            descobriu();
            vaiPra(proximaCoberta());
        }
    }

    private int skillDoMouse() {
        return hov != null && hov.startsWith("skill:") ? Integer.parseInt(hov.substring(6)) : -1;
    }

    // Holding the button, the absorb, letting go and the one-use book turning to dust.
    private void segura(float d) {
        if (auto && folhas.isEmpty() && cenaI == sel && cenaT >= CENAFIM && abs < 0) {
            auto = false;
            seg = 3;
        }
        if (po >= 0 && (po += d) >= PO) {
            super.onClose();
            return;
        }
        char b = botao(sel);
        boolean pode = (b == 'v' || b == 's') && !coberta(sel) && po < 0 && abs < 0 && solta < 0 && folhas.isEmpty() && !fechando && T > CENA && swapHintAt < 0;
        if (seg != 0 && pode) {
            hold = Math.min(1, hold + d / 800);
            if (hold >= 1) {
                seg = 0;
                if (b == 's') {
                    // the soul worn: let it go and fight with the base moves only (Stark 2026-11-19)
                    solta = 1;
                    hold = 0;
                    PacketDistributor.sendToServer(new ModPayloads.SelectPower(""));
                } else {
                    abs = 0;
                    filme = grande = false;
                    spent = once;
                    String id = almas.get(sel).power().id();
                    PacketDistributor.sendToServer(once ? new ModPayloads.SoulBookPick(id) : new ModPayloads.SelectPower(id));
                }
            }
        } else if (abs < 0) {
            hold = Math.max(0, hold - d / 260);
        }
        if (solta >= 0) {
            fita = solta = Math.max(0, solta - d / 260);
            if (solta <= 0) {
                vestida = -1;
                solta = -1;
                teima = 2000;
            }
        }
        if (abs >= 0) {
            float antesAbs = abs;
            abs += d;
            if (abs >= 520 && antesAbs < 520) {
                vestida = sel;
                fita = 0;
                hold = 0;
            }
            if (abs > ABS) {
                abs = -1;
                teima = 2000;
                if (once) {
                    po = 0;
                }
            }
        }
        if (abs > 700 || abs < 0 && solta < 0) {
            fita = Math.min(1, fita + d / 360);
        }
        // what the server says is worn; right after a change here it gets a moment to answer
        int agora = indice(current());
        if (abs < 0 && solta < 0 && agora != vestida) {
            teima -= d;
            if (teima <= 0) {
                vestida = agora;
                fita = 0;
            }
        } else if (agora == vestida) {
            teima = 0;
        }
    }

    // ---------------------------------------------------------------- pages

    private void txt(String s, float x, float y, int rgb) {
        p.texto(s, x, y, rgb);
    }

    // A tab cut by hand: one folded corner, no frame.
    private void papelzinho(int rgb, float x, float y, float w, int h, int d) {
        x = Math.round(x);
        y = Math.round(y);
        w = Math.round(w);
        for (int j = 0; j < Math.min(d, h); j++) {
            p.caixa(rgb, x, y + j, w - (d - j), 1);
        }
        p.caixa(rgb, x, y + d, w, h - d);
        for (int j = 0; j < Math.min(d, h); j++) {
            p.caixa(mist(rgb, TINTA, .35f), x + w - d, y + j, j + 1, 1);
        }
    }

    private void cadeado(float x, float y, int c, int f, float a) {
        int[][] q = {{-1, -1, 11, 12, 1}, {2, 0, 5, 1, 0}, {1, 1, 1, 4, 0}, {7, 1, 1, 4, 0}, {0, 4, 9, 6, 0}, {4, 6, 1, 2, 1}};
        for (int[] b : q) {
            p.solto(b[4] == 1 ? f : c, x + b[0], y + b[1], b[2], b[3], a);
        }
    }

    private void lombada(float x, float y, boolean esquerda) {
        float[][] l = {{16, .05f}, {10, .07f}, {6, .1f}, {3, .16f}};
        for (float[] q : l) {
            p.caixa(TINTA, esquerda ? x + PW - q[0] : x, y, q[0], PH, q[1]);
        }
    }

    private static int papelClaro(int[] r) {
        return mist(r[6], BRANCO, .25f);
    }

    private int papel(int i) {
        int[] r = almas.get(i).r();
        return divina(i) ? mist(r[1], r[0], .25f) : papelClaro(r);
    }

    // The left page: the soul's background (textures/gui/livro), darker to its foot so the figure stands out; the player's
    // own kit has only the color.
    private void paginaE(float x, float y, int i, boolean vivo) {
        if (i == todas) {
            paginaTodas(x, y, true, vivo);
            return;
        }
        int[] r = almas.get(i).r();
        boolean d = divina(i);
        if (!inata(i)) {
            String id = almas.get(i).power().id();
            boolean bills = id.equals("destruction_god");
            p.imagem(convidado(i) != null ? convidado(i).fundo() : ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/livro/" + id + ".png"), x, y, PW, PH, 1);
            int escuro = bills ? mist(r[0], r[1], .6f) : mist(r[0], TINTA, .5f);
            for (int k = 0; k < PH; k += 8) {
                float q = k / (float) PH;
                p.caixa(escuro, x, y + k, PW, 8, bills ? .3f + .22f * (float) Math.pow(q, 1.5) : .13f + .3f * q * q);
            }
            lombada(x, y, true);
            return;
        }
        int b = d ? 2 : 4;
        p.caixa(r[b], x, y, PW, PH);
        for (int k = 0; k < (d ? 90 : 190); k++) {
            float xx = hash(k, 1) * PW, yy = hash(k, 2) * PH;
            p.caixa(k % 3 != 0 ? r[b - 1] : r[b + 1], x + xx, y + yy, Math.min(PW - xx, 2 + hash(k, 3) * 7), 1, d ? .22f : .3f);
        }
        p.caixa(r[b - 1], x, y + PH - 40, PW, 40);
        for (int k = 0; k < PW; k += 4) {
            p.caixa(r[b - 1], x + k, y + PH - 40 - hash(k >> 2, 8) * 4, 4, 5);
        }
        lombada(x, y, true);
    }

    // "Suas almas": Divine Souls on the left page, SubAlmas on the right one.
    private void paginaTodas(float x, float y, boolean esquerda, boolean vivo) {
        arrumaTurma();
        int[] r = almas.get(todas).r();
        int risco = esquerda ? r[2] : r[5], letra = esquerda ? r[6] : r[2];
        p.caixa(esquerda ? mist(r[1], r[0], .25f) : papelClaro(r), x, y, PW, PH);
        for (int k = 0; k < 150; k++) {
            float xx = hash(k, 11) * PW;
            p.caixa(risco, x + xx, y + hash(k, 12) * PH, Math.min(PW - xx, 1 + hash(k, 13) * 5), 1, .28f);
        }
        Turma.Pagina g = turma.pagina(esquerda);
        turma.chao(x, y, esquerda, risco);
        lombada(x, y, esquerda);
        if (esquerda) {
            p.titulo(tr("divines"), x + M, y + 12, 8, r[5], r[6], r[3], -1, 1);
        } else {
            p.texto(tr("subs"), x + M, y + 11, r[1], 7, -1, 1, true);
        }
        long total = almas.stream().filter(s -> s.i() != todas && !inata(s.i()) && convidado(s.i()) == null && s.divina() == esquerda).count();
        p.texto(tr("count", g.lugares().size(), total), x + PW - M, y + 16, letra, 4, 1, 1, false);
        if (g.lugares().isEmpty()) {
            p.texto(tr("none_1"), x + PW / 2f, y + PH / 2f - 8, letra, 4, 0, 1, false);
            p.texto(tr("none_2"), x + PW / 2f, y + PH / 2f + 5, letra, 4, 0, 1, false);
        }
        for (Turma.Lugar l : g.lugares()) {
            String id = "turma:" + almas.get(l.i()).power().id();
            Pele pl = pele(l.i());
            turma.desenha(almas.get(l.i()), l, x, y, pl.tex, pl.slim, esquerda, vivo, vivo && id.equals(hov), passada);
            if (l.i() == vestida) {
                int f = fitaCor(r), ty = Math.round(y + l.y() - g.esc() * 34.5f - 11 - (vivo ? 1 + sin(t / 300) : 1));
                for (int j = 0; j < 7; j++) {
                    p.caixa(j == 0 ? mist(f, BRANCO, .35f) : f, x + l.x() - 7 + j, ty + j, (7 - j) * 2, 1);
                }
            }
            if (vivo) {
                areas.add(new Area(id, x + l.x() - l.larg() / 2, y + l.y() - g.esc() * 34, l.larg(), g.esc() * 36));
            }
        }
    }

    private void arrumaTurma() {
        List<Integer> d = new ArrayList<>(), s = new ArrayList<>();
        for (Alma a : almas) {
            if (a.i() != todas && !inata(a.i()) && convidado(a.i()) == null && (once ? jaTeve(a.i()) : tem(a.i()))) {
                (a.divina() ? d : s).add(a.i());
            }
        }
        turma.quem(d, s, vestida + "|" + SoulSkins.selfOn());
    }

    // The note over a soul of "Suas almas".
    private void nomeTurma(int i) {
        boolean dv = divina(i);
        Turma.Pagina g = turma.pagina(dv);
        Turma.Lugar l = g.de(i);
        if (l == null) {
            return;
        }
        Alma s = almas.get(i);
        SoulSync.Entry e = SoulSync.get(minecraft.player, s.power().id());
        String l2 = !Progression.clientOn || minecraft.player.isCreative() ? s.uni()
                : tr("sync_level", e.level()) + (e.points() > 0 ? ", " + tr(e.points() > 1 ? "points_spend" : "point_spend", e.points()) : "");
        String l3 = i == vestida ? tr("in_use") : "";
        float w = Math.max(p.larg(s.nome(), 4, true), Math.max(p.larg(l2), p.larg(l3))) + 14, h = l3.isEmpty() ? 29 : 39;
        float X = Mth.clamp((dv ? CX - PW : CX) + l.x() - w / 2, CX - PW + 3, CX + PW - w - 3), alto = PY + l.y() - g.esc() * 36 - h - 3;
        float Y = alto > PY + 2 ? alto : PY + l.y() + 3;
        p.solto(TINTA, X + 2, Y + 2, w, h, .35f);
        p.solto(s.r()[1], X, Y, w, h, 1);
        p.texto(s.nome(), X + 7, Y + 5, s.r()[6], 4, -1, 1, true);
        txt(l2, X + 7, Y + 17, s.r()[5]);
        txt(l3, X + 7, Y + 27, s.r()[6]);
    }

    private static int fitaCor(int[] r) {
        // red, or pale gold on a red soul
        int R = r[4] >> 16 & 255, G = r[4] >> 8 & 255, B = r[4] & 255;
        return R > 150 && G < R * .62f && B < R * .62f ? 0xFFECB4 : 0xCC2230;
    }

    private void fita(float x, float y, int i, float q) {
        if (q <= 0) {
            return;
        }
        int c = fitaCor(almas.get(i).r()), L = Math.round(74 * q);
        p.caixa(TINTA, x + 22, y - 3, 13, L + 1, .3f);
        p.caixa(c, x + 19, y - 4, 13, L - 6);
        for (int j = Math.max(0, L - 6); j < L; j++) {
            float w = 6.5f - (7 - (L - j)) * .9f;
            p.caixa(c, x + 19, y - 4 + j, w, 1);
            p.caixa(c, x + 32 - Math.round(w), y - 4 + j, w, 1);
        }
        p.caixa(mist(c, BRANCO, .35f), x + 19, y - 4, 2, L - 7);
        p.caixa(mist(c, TINTA, .35f), x + 30, y - 4, 2, L - 7);
    }

    private Grade grade(int i) {
        Alma s = almas.get(i);
        boolean sh = s.skills().stream().anyMatch(k -> k.n() > 4);
        List<Integer> cols = new ArrayList<>();
        for (int q : CHAVE) {
            if (s.skills().stream().anyMatch(k -> k.n() % 5 == q)) {
                cols.add(q);
            }
        }
        float w = cols.size() * PAS - 3;
        return new Grade(sh, cols, Math.round(sh ? PW - M - w + 3 : (PW - w) / 2), sh ? 131 : 150);
    }

    // The name as big as fits: one line, or two smaller ones.
    private Nome nome(int i) {
        return nomes.computeIfAbsent(i, q -> {
            String n = almas.get(i).nome();
            int max = divina(i) ? 10 : 8, k = max;
            while (k > 7 && p.larg(n, k, true) > LT) {
                k--;
            }
            List<String> l = List.of(n);
            if (p.larg(n, k, true) > LT) {
                k = Math.min(8, max);
                while (k > 5) {
                    int kk = k;
                    l = p.quebra(n, LT, k, true);
                    if (l.size() < 3 && l.stream().allMatch(s -> p.larg(s, kk, true) <= LT)) {
                        break;
                    }
                    k--;
                }
            }
            return new Nome(l, k, l.size() * k * 3.1f + 1);
        });
    }

    // The right page. vivo = the page at rest, with the mouse and what moves; else the picture for a sheet in the air.
    private void paginaD(float x, float y, int i, boolean vivo) {
        if (i == todas) {
            paginaTodas(x, y, false, vivo);
            return;
        }
        Alma s = almas.get(i);
        int[] r = s.r();
        boolean dv = divina(i), ele = i == vestida;
        // SubAlma: light paper and dark ink. Divine Soul: a dark page where the letters are the light
        int pap = papel(i), t1 = dv ? r[6] : r[1], t2 = dv ? mist(r[6], r[5], .45f) : r[2], t3 = dv ? r[4] : r[3], aro = dv ? r[4] : r[1],
                poco = dv ? r[0] : r[2], risco = dv ? r[2] : r[5];
        p.caixa(pap, x, y, PW, PH);
        for (int k = 0; k < 150; k++) {
            float xx = hash(k, 11) * PW;
            p.caixa(risco, x + xx, y + hash(k, 12) * PH, Math.min(PW - xx, 1 + hash(k, 13) * 5), 1, .28f);
        }
        for (int k = 0; k < PH; k += 3) {
            if (hash(k, 14) > .62f) {
                p.caixa(risco, x + PW - 1 - (int) (hash(k, 15) * 2), y + k, 1 + (int) (hash(k, 15) * 2), Math.min(3, PH - k), .8f);
            }
        }
        lombada(x, y, false);

        Nome nm = nome(i);
        float passoN = nm.k * 3.1f;
        if (dv) {
            p.texto(convidado(i) != null ? Elenco.nome().toUpperCase(java.util.Locale.ROOT) : tr("divine"), x + M, y + 11, r[5], 4, -1, 1, true);
            for (int j = 0; j < nm.linhas.size(); j++) {
                p.titulo(nm.linhas.get(j), x + M, y + 27 + j * passoN, nm.k, r[5], r[6], r[3], -1, 1);
            }
        } else {
            txt(tr(inata(i) ? "kind_inata" : "kind_sub"), x + M, y + 12, t3);
            for (int j = 0; j < nm.linhas.size(); j++) {
                p.texto(nm.linhas.get(j), x + M, y + 26 + j * passoN, t1, nm.k, -1, 1, true);
            }
        }
        p.texto(s.uni(), x + PW - M, y + 12, t3, 3, 1, 1, false);
        Grade g = grade(i);
        float yd = 31 + nm.h, yk = g.y1 - 12;
        List<String> desc = p.cabe(s.desc(), LT, (int) ((yk - 3 - yd) / 10));
        for (int j = 0; j < desc.size(); j++) {
            txt(desc.get(j), x + M, y + yd + j * 10, t2);
        }
        for (int q : g.cols) {
            p.texto(keyLabel(s.power(), slotOf(q)), x + g.x(q) + CEL / 2f + .5f, y + yk, t2, 4, 0, 1, false);
        }
        if (g.shift) {
            txt("Shift", x + M - 6, y + g.y1 + PAS + 17, t2);
        }
        int toca = vivo && filme && tocando != null ? tocando.n() : -1;
        // the boxes of every skill first, then the icons, then what goes over them: fewer draw calls
        float[] ergue = new float[10];
        for (Alma.Skill k : s.skills()) {
            boolean hv = vivo && ("skill:" + k.n()).equals(hov), pode = vivo && podeDespertar(i, k);
            float ac = vivo && acordaN == k.n() ? acordaT / 520 : -1, e = ac >= 0 ? sin(lim(ac) * Math.PI) * 4 : hv ? 2 : 0;
            ergue[k.n()] = e;
            float X = x + g.x(k.n()), Y = y + g.y(k.n());
            p.caixa(TINTA, X + 1, Y + 2, CEL, CEL, .28f);
            if (pode) {
                float q = .5f + .5f * sin(t / 170);
                p.caixa(mist(r[4], BRANCO, q * .55f), X - 2 - q, Y - 2 - q - e, CEL + 4 + q * 2, CEL + 4 + q * 2);
            }
            if (toca == k.n()) {
                p.caixa(dv ? BRANCO : r[3], X - 3, Y - 3 - e, CEL + 6, CEL + 6);
                p.caixa(pap, X - 2, Y - 2 - e, CEL + 4, CEL + 4);
            }
            p.caixa(hv ? r[dv ? 6 : 4] : aro, X - 1, Y - 1 - e, CEL + 2, CEL + 2);
            p.caixa(poco, X, Y - e, CEL, CEL);
        }
        for (Alma.Skill k : s.skills()) {
            float X = x + g.x(k.n()), Y = Math.round(y + g.y(k.n()) - ergue[k.n()]), a = desperta(i, k) ? 1 : .2f;
            if (k.icone() != null) {
                p.imagem(k.icone(), X, Y, CEL, CEL, a);
            } else {
                p.imagem(s.cristal(), X + 6, Y + 6, 27, 27, a);
            }
        }
        for (Alma.Skill k : s.skills()) {
            float X = x + g.x(k.n()), Y = Math.round(y + g.y(k.n()) - ergue[k.n()]);
            if (!desperta(i, k)) {
                if (vivo && podeDespertar(i, k)) {
                    p.texto("+", X + CEL / 2f + 1.5f, Y + 9, TINTA, 9, 0, 1, false);
                    p.texto("+", X + CEL / 2f + .5f, Y + 8, BRANCO, 9, 0, 1, false);
                } else {
                    cadeado(X + 15, Y + 14, dv ? r[6] : pap, dv ? r[0] : r[1], 1);
                }
            }
            if (vivo && acordaN == k.n()) {
                p.caixa(BRANCO, X, Y, CEL, CEL, 1 - lim(acordaT / 520));
            }
            if (vivo) {
                areas.add(new Area("skill:" + k.n(), X - 2, y + g.y(k.n()) - 2, CEL + 4, CEL + 4));
            }
        }
        sincronia(x, y + 223, i, vivo, r, dv, t1, t2, t3);
        botaoGrande(x + M - 3, y + BOTY, i, vivo, r, dv, pap, t1);
        if (vivo && notaA > 0 && nota >= 0 && s.skill(nota) != null) {
            bilhete(x, y, i, s.skill(nota), yk - 7, r, dv);
        }
    }

    private void sincronia(float x, float ys, int i, boolean vivo, int[] r, boolean dv, int t1, int t2, int t3) {
        SoulSync.Entry e = SoulSync.get(minecraft.player, almas.get(i).power().id());
        String linha = convidado(i) != null ? tr("line_guest") : inata(i) ? tr("line_inata") : once ? spent ? "" : tr("once") : !Progression.clientOn ? tr("line_free") : !tem(i) ? tr("line_beat") : null;
        if (linha != null) {
            p.texto(p.cabeLinha(linha, LT, 3, false), x + PW / 2f, ys + 5, t2, 3, 0, 1, false);
            return;
        }
        boolean ele = i == vestida;
        txt(tr("sync_level", e.level()), x + M, ys, t1);
        float q = vivo ? .5f + .5f * sin(t / 170) : .5f;
        if (e.points() > 0) {
            p.texto(tr((e.points() > 1 ? "points" : "point") + (ele ? "_spend" : "_short"), e.points()), x + PW - M, ys, mist(t2, dv ? BRANCO : 0xC41E3C, q), 3, 1, 1, false);
        } else {
            p.texto(tr(ele ? "line_fight" : "line_wear"), x + PW - M, ys, t3, 3, 1, 1, false);
        }
        int fundo = dv ? r[0] : r[1];
        p.caixa(fundo, x + M, ys + 11, LT, 8);
        float f = (LT - 2) * lim(e.xp()) * (vivo ? sai(barra) : 1);
        p.caixa(r[dv ? 5 : 4], x + M + 1, ys + 12, f, 6);
        p.caixa(r[dv ? 6 : 5], x + M + 1, ys + 12, f, 1);
        for (int k = 1; k < 8; k++) {
            p.caixa(fundo, x + M + k * LT / 8f, ys + 12, 1, 6, .6f);
        }
    }

    private void botaoGrande(float bx, float by, int i, boolean vivo, int[] r, boolean dv, int pap, int t1) {
        char b = botao(i);
        float w = LT + 6, h = BOTH, H = vivo ? hold : 0;
        boolean hv = vivo && "botao".equals(hov) && (b == 'v' || b == 's');
        if (b == 'n' || b == 'j') {
            p.caixa(dv ? r[2] : r[5], bx, by + 1, w, h - 2);
            if (b == 'n') {
                cadeado(bx + 16, by + 9, dv ? r[5] : r[3], dv ? r[2] : r[5], 1);
            }
            p.texto(tr(b == 'j' ? spent && i != vestida ? "once_spent" : "once_current" : "not_owned_short"), bx + w / 2 + (b == 'n' ? 7 : 0), by + 9, dv ? r[5] : r[2], 5, 0, 1, false);
        } else {
            boolean cheio = b == 'v';
            float af = H > 0 ? 1 : hv ? -1 : 0;
            p.caixa(TINTA, bx + 2, by + 3, w, h, .3f);
            if (cheio) {
                p.caixa(dv ? hv ? r[6] : r[5] : hv ? r[2] : r[1], bx, by + af, w, h);
            } else {
                p.caixa(dv ? r[4] : r[2], bx, by + af, w, h);
                p.caixa(pap, bx + 1, by + 1 + af, w - 2, h - 2);
            }
            if (H > 0) {
                int c1 = dv ? cheio ? BRANCO : r[3] : cheio ? r[4] : r[5], c2 = dv ? r[4] : cheio ? r[6] : r[3];
                for (int j = 0; j < h; j++) {
                    float f = H * w + sin(j * .55 + t / 70) * 3 * (1 - H);
                    p.caixa(c1, bx, by + af + j, Mth.clamp(f, 0, w), 1);
                    if (f < w) {
                        p.caixa(c2, bx + Math.max(0, f - 2), by + af + j, 2, 1);
                    }
                }
            }
            String s = tr(cheio ? H > 0 ? "absorbing_now" : "hold" : H > 0 ? "releasing" : "let_go");
            float k = 5;
            while (k > 3 && p.larg(s, k, cheio) > w - 10) {
                k -= .5f;
            }
            p.texto(s, bx + w / 2 + .5f, by + 9 + (5 - k) + af, cheio ? H > .5f && !dv ? TINTA : dv ? r[0] : pap : t1, k, 0, 1, cheio);
        }
        if (vivo) {
            areas.add(new Area("botao", bx - 2, by - 2, w + 4, h + 5));
        }
    }

    // A skill's note, over the name and the description: name, tags, cooldown, what it does and what is missing.
    private void bilhete(float x, float y, int i, Alma.Skill k, float h, int[] r, boolean dv) {
        float a = sai(notaA), lt = PW - 34, ny = y + 4 - (1 - a) * 6, X = x + 16;
        int fb = dv ? r[5] : r[1], f1 = dv ? r[0] : r[5], f2 = dv ? r[0] : papelClaro(r), f3 = dv ? r[2] : r[4];
        Power q = almas.get(i).power();
        boolean ok = desperta(i, k), mestre = SoulSync.taught(q, k.slot());
        boolean temClip = clipDe(q, k.n()) >= 0;
        String st = inata(i) ? tr((ok ? "taught_inata." : "locked_inata.") + k.slot()) : mestre && (!ok || i == vestida) ? tr(ok ? "taught_kaioh" : "locked_kaioh")
                : podeDespertar(i, k) && !filme ? tr("click_awaken_short") : filme ? "" : ok || !tem(i) || once ? temClip ? tr("click_preview") : ""
                : i != vestida ? tr("locked_wear") : SoulSync.formSlots(q).contains(k.slot()) ? tr("locked_form") : tr(PowerData.isUlt(k.slot()) ? "locked_ult" : "locked_sync");
        p.solto(TINTA, x + 8, ny + 3, PW - 14, h, .28f * a);
        p.solto(fb, x + 6, ny, PW - 14, h, a);
        List<String> ns = p.quebra(k.nome(), lt, 5, false), ts = st.isEmpty() ? List.of() : p.quebra(st, lt, 3, false);
        for (int j = 0; j < ns.size(); j++) {
            p.texto(ns.get(j), X, ny + 8 + j * 15, f1, 5, -1, a, false);
        }
        float yy = ny + 10 + ns.size() * 15;
        String cd = convidado(i) != null ? recarga(convidado(i).golpes().stream().filter(g -> g.slot() == k.slot()).mapToInt(Elenco.Golpe::recarga).findFirst().orElse(0)) : recarga(q, k.slot());
        float wc = p.larg(cd);
        if (!cd.isEmpty() || !k.tags().isEmpty()) {
            p.texto(p.cabeLinha(k.tags(), lt - wc - 8, 3, false), X, yy, f3, 3, -1, a, false);
            p.texto(cd, X + lt, yy, f3, 3, 1, a, false);
            yy += 12;
        }
        for (String l : p.cabe(k.desc(), lt, (int) ((h - 3 - (yy - ny) - ts.size() * 10) / 10))) {
            p.texto(l, X, yy, f2, 3, -1, a, false);
            yy += 10;
        }
        for (int j = 0; j < ts.size(); j++) {
            p.texto(ts.get(j), X, ny + h - 3 - (ts.size() - j) * 10, dv ? r[1] : mist(r[5], 0xFFDE78, .6f), 3, -1, a, false);
        }
    }

    private static String recarga(Power q, int slot) {
        Ability ab = PowerLogic.ability(q, slot);
        return ab == null ? "" : recarga(ab.cooldown());
    }

    private static String recarga(int ticks) {
        if (ticks <= 0) {
            return "";
        }
        if (ticks >= PowerData.SPENT / 2) {
            return I18n.get("screen.soulsbattlegrounds.skills.once");
        }
        float s = ticks / 20f;
        return I18n.get("screen.soulsbattlegrounds.skills.cooldown", s == Math.floor(s) ? String.valueOf((int) s) : String.format("%.1f", s));
    }

    // ---------------------------------------------------------------- the sheet that turns

    private Pincel.Alvo foto(int i, boolean direita) {
        SoulSync.Entry e = SoulSync.get(minecraft.player, almas.get(i).power().id());
        boolean cob = coberta(i);
        if (i == todas) {
            arrumaTurma();
        }
        String k = (direita ? "D" : "E") + i + (cob ? "?" : i == todas ? turma.chave() : direita ? "|" + (i == vestida) + spent + tem(i) + Progression.clientOn + e : "|" + filme);
        Pincel.Alvo o = fotos.get(k);
        if (o == null) {
            if (fotos.size() >= 18) {
                String velha = fotos.keySet().iterator().next();
                p.apaga(fotos.remove(velha));
            }
            o = p.novo(PW, PH);
            p.pinta(o, () -> {
                if (cob) {
                    descoberta.pagina(almas.get(i), 0, 0, direita);
                } else if (direita) {
                    paginaD(0, 0, i, false);
                } else {
                    paginaE(0, 0, i, false);
                    placaPrevia(0, 0, i, false);
                }
            });
            fotos.put(k, o);
        }
        return o;
    }

    // Curved: the edge goes first and the spine follows. q = 0 lying on the right, 1 on the left.
    private void folha(Pincel.Alvo frente, Pincel.Alvo verso, float q, float oy) {
        int N = 40;
        float w = PW / (float) N, x = CX, z = 0, cy = PY + PH / 2f + oy;
        float[][] tiras = new float[N][];
        float min = CX, max = CX;
        for (int k = 0; k < N; k++) {
            float u = (k + .5f) / N, a = Mth.PI * vai(q * 1.4f - .4f * (1 - u)), x2 = x + cos(a) * w;
            z += sin(a) * w;
            tiras[k] = new float[] {x, x2, z, a};
            x = x2;
            min = Math.min(min, x2);
            max = Math.max(max, x2);
        }
        // the shade it throws on the pages
        float sb = sin(Mth.PI * lim(q));
        if (sb > .02f) {
            float a = Math.max(CX - PW, min - 10 * sb), b = Math.min(CX + PW, max + 10 * sb);
            p.solto(TINTA, a, PY + oy, b - a, PH, .2f * sb);
        }
        List<Pincel.Ponta> l = new ArrayList<>();
        List<float[]> luz = new ArrayList<>();
        boolean lado = true;
        for (int k = 0; k <= N; k++) {
            boolean f = k < N && cos(tiras[k][3]) > 0;
            if (k == N || f != lado) {
                p.pedacos(lado ? frente : verso, l);
                l.clear();
                for (float[] b : luz) {
                    p.solto(BRANCO, b[0], b[1], b[2], b[3], b[4]);
                }
                luz.clear();
                lado = f;
            }
            if (k == N) {
                break;
            }
            float[] q4 = tiras[k];
            float h = PH * (1 + q4[2] * .00085f), a = q4[3];
            float X0 = Math.round(Math.min(q4[0], q4[1]) * S) / (float) S, X1 = Math.round(Math.max(q4[0], q4[1]) * S) / (float) S;
            if (X1 <= X0) {
                continue;
            }
            float Y0 = Math.round((cy - h / 2 - q4[2] * .05f) * S) / (float) S, Y1 = Y0 + h;
            float u0 = f ? k / (float) N : 1 - (k + 1) / (float) N, u1 = u0 + 1f / N;
            int c = cor(mist(BRANCO, TINTA, (f ? .42f : .3f) * sin(a)), 1);
            l.add(new Pincel.Ponta(X0, Y0, u0, 0, c));
            l.add(new Pincel.Ponta(X0, Y1, u0, 1, c));
            l.add(new Pincel.Ponta(X1, Y1, u1, 1, c));
            l.add(new Pincel.Ponta(X1, Y0, u1, 0, c));
            float br = Math.max(0, sin(a * 2 - .6)) * .16f;
            if (f && br > .01f) {
                luz.add(new float[] {X0, Y0, X1 - X0, h, br});
            }
        }
    }

    // How far the edge of a sheet reaches: 1 on the right, -1 on the left.
    private static float ponta(float q) {
        float x = 0;
        for (int k = 0; k < 20; k++) {
            x += cos(Mth.PI * vai(q * 1.4f - .4f * (1 - (k + .5f) / 20))) / 20;
        }
        return x;
    }

    // ---------------------------------------------------------------- book, tabs

    private void livro(float oy) {
        float x0 = CX - PW, w = PW * 2;
        p.caixa(TINTA, x0 - 1, PY - 3 + oy + 7, w + 8, PH + 9, .35f);
        abas(oy, true);
        capitulos(oy);
        // the cover behind and the edges of the pages
        p.caixa(c[1], x0 - 4, PY - 3 + oy, w + 8, PH + 8);
        p.caixa(c[2], x0 - 4, PY - 3 + oy, w + 8, 1);
        p.caixa(c[0], x0 - 4, PY + PH + 4 + oy, w + 8, 1);
        for (int k = 0; k < 4; k++) {
            p.caixa(k % 2 == 1 ? c[5] : c[4], x0 - (3 - k * .75f), PY + PH + oy + 3 - k, w + 6 - k * 1.5f, 1);
        }
        for (int k = 0; k < 3; k++) {
            p.caixa(k % 2 == 1 ? c[4] : c[5], x0 - 3 + k, PY + oy, 1, PH + 2);
            p.caixa(k % 2 == 1 ? c[4] : c[5], CX + PW + 2 - k, PY + oy, 1, PH + 2);
        }
    }

    private float tempo(float t0, float dur, float passo, int i) {
        return (T - t0 - passo * i) / dur;
    }

    // Souls of the chapter: pages already turned hang on the left, the ones ahead on the right.
    private void abas(float oy, boolean atras) {
        if (auto && !folhas.isEmpty()) {
            return;
        }
        List<Integer> ids = caps.get(almas.get(sel).cap()).ids;
        float passo = Math.min(21, (PH - 4) / (float) ids.size());
        Map<ResourceLocation, List<Pincel.Ponta>> caras = new LinkedHashMap<>();
        for (int j = 0; j < ids.size(); j++) {
            int i = ids.get(j);
            float e = Math.min(tempo(560, 240, 16, j), (capV * 400 - j * 14) / 200), v = abaS[i];
            if (i == todas || e <= 0 || (v > .02f && v < .98f) == atras) {
                continue;
            }
            int[] r = almas.get(i).r();
            boolean on = i == sel, hv = ("alma:" + almas.get(i).power().id()).equals(hov), meu = tem(i);
            float k = ponta(1 - v), L = (AW + (on ? 8 : hv ? 4 : 0)) * passa(e, 1.6f), y = PY + 3 + j * passo + oy, h = passo - 1.5f;
            float xb = CX + k * (PW + 3) * (atras ? 1 : 1.03f), w = L * Math.max(.25f, Math.abs(k)), X = k >= 0 ? xb : xb - w;
            int cr = on ? r[4] : meu ? mist(r[3], r[2], hv ? 0 : .35f) : mist(r[1], r[2], hv ? .6f : .25f);
            if (atras) {
                p.caixa(TINTA, X + (k >= 0 ? 1 : -1), y + 2, w, h, .35f);
                p.caixa(cr, X, y, w, h);
                p.caixa(mist(cr, BRANCO, .3f), X, y, w, 1);
                if (i == vestida) {
                    p.caixa(fitaCor(r), k >= 0 ? X + w - 3 : X, y, 3, h);
                }
                areas.add(new Area("alma:" + almas.get(i).power().id(), Math.min(X, k >= 0 ? X : X - 4), y - .5f, w + 4, passo));
            } else {
                p.solto(cr, X, y, w, h, 1);
            }
            if (w < 18 && atras) {
                continue;
            }
            float hx = k >= 0 ? xb + w - (i == vestida ? 4 : 1.5f) - 16.5f : xb - w + (i == vestida ? 4 : 1.5f) + .5f, hw = 16 * Math.max(.3f, Math.abs(k));
            hx = Math.round(hx * S) / (float) S;
            float hy = Math.round((y + (h - 16) / 2) * S) / (float) S;
            if (coberta(i)) {
                p.texto("?", hx + 8, y + (h - 16) / 2 + 3.5f, r[6], 5, 0, 1, true);
                continue;
            }
            List<Pincel.Ponta> l = caras.computeIfAbsent(pele(i).tex, q -> new ArrayList<>());
            int a = cor(BRANCO, meu ? 1 : .28f);
            quadrado(l, hx, hy, hw, 16, 8, a);
            quadrado(l, hx - .33f, hy - .33f, hw + .67f, 16.67f, 40, a);
        }
        caras.forEach(p::imagens);
    }

    private static void quadrado(List<Pincel.Ponta> l, float x, float y, float w, float h, int u, int a) {
        float u0 = u / 64f, u1 = (u + 8) / 64f;
        l.add(new Pincel.Ponta(x, y, u0, .125f, a));
        l.add(new Pincel.Ponta(x, y + h, u0, .25f, a));
        l.add(new Pincel.Ponta(x + w, y + h, u1, .25f, a));
        l.add(new Pincel.Ponta(x + w, y, u1, .125f, a));
    }

    private void capitulos(float oy) {
        int av = avista(), ca = almas.get(av).cap();
        float x = CX - PW + 8;
        // the tab that hangs on the right end has its place kept: with long names the others get less paper around them
        String direita = once ? tr("random") : vestida >= 0 && vestida != sel ? tr("mine") : "";
        float sobra = CX + PW - (direita.isEmpty() ? 2 : p.larg(direita) + 21) - x - 3 * caps.size();
        for (int n = 0; n < caps.size(); n++) {
            sobra -= p.larg(caps.get(n).nome, n == 0 ? 4 : 3, n == 0);
        }
        float papel = Mth.clamp((float) Math.floor(sobra / caps.size()), 7, 17);
        for (int n = 0; n < caps.size(); n++) {
            String nome = caps.get(n).nome;
            float e = tempo(560, 240, 16, n * 2);
            boolean dv = n == 0, on = n == ca, hv = ("cap:" + n).equals(hov), dp = on && divina(av);
            int k = dv ? 4 : 3;
            float w = p.larg(nome, k, dv) + papel + (dv && papel >= 17 ? 3 : 0);
            if (e > 0) {
                float h = ((on ? 20 : hv ? 18 : 15) + (dv ? 4 : 0)) * passa(e, 1.6f), y = PY - 2 - h + oy;
                p.caixa(TINTA, x + 2, y + 2, w, h, .3f);
                // the tab of the Divine Souls is always the most lit one when you are in another chapter
                papelzinho(dp ? papel(av) : on ? papelClaro(c) : dv ? mist(c[5], BRANCO, hv ? .5f : 0) : hv ? c[4] : divina(av) ? c[2] : mist(c[3], c[4], .35f),
                        x, y, w, Math.round(h) + 1, 4);
                p.texto(nome, x + Math.round(papel * .47f) + (dv && papel >= 17 ? 1 : 0), y + (dv ? 5.5f : on ? 6 : 4), dp ? c[6] : on || dv || hv ? c[1] : c[6], k, -1, lim(e * 2 - 1), dv);
                areas.add(new Area("cap:" + n, x, y, w, h));
            }
            x += w + 3;
        }
        etiquetas(oy);
        float e = tempo(560, 240, 16, 9);
        if (e <= 0) {
            return;
        }
        if (once) {
            if (!spent && !auto && seg != 3 && abs < 0) {
                etiqueta("sorte", tr("random"), 15, "sorte".equals(hov) ? 0xFFEC96 : 0xFFCE46, 0x4A2800, "sorte".equals(hov) ? 18 : 15, e, oy);
            }
        } else if (vestida >= 0 && vestida != sel) {
            int f = fitaCor(almas.get(sel).r());
            etiqueta("minha", tr("mine"), 13, "minha".equals(hov) ? mist(f, BRANCO, .25f) : f, (f >> 8 & 255) > 200 ? TINTA : PAPEL, 15, e, oy);
        }
    }

    private void etiqueta(String id, String t, int folga, int fundo, int letra, float alto, float e, float oy) {
        float w = p.larg(t) + folga, h = alto * passa(e, 1.6f), y = PY - 2 - h + oy, x = CX + PW - w - 2;
        p.caixa(TINTA, x + 2, y + 2, w, h, .3f);
        papelzinho(fundo, x, y, w, Math.round(h) + 1, 4);
        p.texto(t, x + 6, y + 4, letra, 3, -1, lim(e * 2 - 1), false);
        areas.add(new Area(id, x, y, w, h));
    }

    // Bookmarks hanging under the worn soul: long when on, short when off.
    private void etiquetas(float oy) {
        if (vestida != sel || once || !folhas.isEmpty() || inata(sel) || convidado(sel) != null || coberta(sel)) {
            return;
        }
        String id = almas.get(sel).power().id();
        float x = CX - PW + 10;
        int[] r = almas.get(sel).r();
        String[][] l = {SoulSkins.exists(id) ? new String[] {"pele", SoulSkins.selfOn() ? "skills.soul_skin_on" : "skills.soul_skin_off"} : null,
                Outfits.exists(id) ? new String[] {"roupa", Outfits.selfOn() ? "skills.outfit_on" : "skills.outfit_off"} : null};
        for (String[] q : l) {
            float e = Math.min(tempo(560, 240, 16, 14), Math.max(cenaT, filmeT) / 400);
            if (q == null || e <= 0) {
                continue;
            }
            boolean on = q[1].endsWith("_on"), hv = q[0].equals(hov);
            String t = I18n.get("screen.soulsbattlegrounds." + q[1]);
            float w = p.larg(t) + 13, y = PY + PH + 3 + oy;
            int h = Math.max(0, Math.round((on ? 17 : 14) + (hv ? 1 : 0) * passa(e, 1.6f))), c = on ? papelClaro(r) : hv ? r[5] : r[4];
            h = Math.round(h * lim(e));
            p.caixa(TINTA, x + 2, y, w, h + 1, .3f);
            for (int j = 0; j < h; j++) {
                p.caixa(c, x, y + j, w - Math.max(0, 4 - (h - 1 - j)), 1);
            }
            if (e > .7f) {
                p.texto(t, x + 6, y + h - (on ? 12.5f : 11.5f), r[1], 3, -1, lim((e - .7f) / .3f), false);
            }
            areas.add(new Area(q[0], x, y, w, h + 2));
            x += w + 4;
        }
    }

    // ---------------------------------------------------------------- figure

    private float branco() {
        return abs < 0 ? 0 : abs < 520 ? entra(abs / 460) : Math.max(0, 1 - (abs - 520) / 260);
    }

    private float treme() {
        return abs > 500 && abs < 820 ? 1 - (abs - 500) / 320 : 0;
    }

    private void figura(float oy, float d) {
        int i = cenaI;
        float te = Math.min(cenaT, T - CENA), x = CX - PW, y = PY + oy;
        emPe = null;
        if (te <= 0 || i == todas) {
            palco.apaga();
            return;
        }
        Alma s = almas.get(i);
        int[] r = s.r();
        boolean dv = divina(i), nt = !tem(i);
        float px = sx * 2.6f, mx = x + PW / 2f + px, esc = dv ? 7.92f : 7.56f, pe = dv ? PH - 17 + sin(t / 760) * 2 : PH - 14, eb = (te - 90) / 340;
        if (dv) {
            palco.veu(s, x, y, t, lim(te / 320));
        }
        if (eb <= 0) {
            return;
        }
        // the shadow on the floor (Freeza's background is space)
        boolean chao = !dv && !s.power().id().equals("freeza");
        for (float[] q : chao ? new float[][] {{60, 9}, {47, 6.5f}, {33, 4}} : new float[0][]) {
            float w = q[0] * lim(eb);
            for (int j = (int) -q[1]; j <= q[1]; j++) {
                float m = w * Mth.sqrt(Math.max(0, 1 - j * j / (q[1] * q[1])));
                p.caixa(TINTA, mx - m, y + PH - 15 + j, m * 2, 1, inata(i) ? .14f : .24f);
            }
        }
        float resp = .5f + .5f * sin(t / 620), yaw = 24 + giro + sx * 5;
        Pele pl = pele(i);
        if (dv) {
            fogoT += d;
            if (fogoT > 42) {
                boolean[] m = eb > .7f ? Boneco.mascara(Boneco.faces(pl.slim, PW / 2f + px, pe, esc, yaw, pose, resp), PW / 2, PH / 2) : null;
                for (int n = Math.min(3, (int) (fogoT / 42)); n > 0; n--) {
                    palco.queima(m, nt ? .62f : abs >= 0 || hold > 0 || imp < 300 ? 1.35f : 1);
                }
                fogoT %= 42;
            }
            palco.pintaFogo(r, x, y, nt ? .55f : 1);
        }
        float W = 300, H = 320, B = H - 27;
        List<Boneco.Face> faces = Boneco.faces(pl.slim, W / 2, B, esc, yaw, pose, resp);
        p.pinta(corpo, () -> Boneco.desenha(p, pl.tex, faces));
        p.pinta(vulto, () -> {
            Boneco.desenha(p, pl.tex, faces);
            p.chapa(BRANCO, W, H);
        });
        boolean orbe = !inata(i) && !coberta(i);
        float ent = sai((te - 260) / 700), ocy = y + pe + sy - esc * 15.5f;
        cristal.anda(d, abs >= 0 ? 1 : botao(sel) == 'v' ? hold : 0, abs >= 0);
        if (orbe) {
            cristal.orbita(s, mx, ocy, ent, false, !nt, t);
        }
        float k = passa(eb, 1.7f), pul = abs >= 520 ? 1 + .1f * exp(-(abs - 520) / 160) : dv ? 1 + .07f * exp(-imp / 110) : 1;
        emPe = new float[] {Math.round(mx * S) / (float) S, y + pe + sy, pul, k * pul};
        p.ps.pushPose();
        p.ps.translate(emPe[0], emPe[1], 0);
        p.ps.scale(emPe[2], emPe[3], 1);
        if (!dv) {
            p.alvo(vulto, 0, 0, W, H, -W / 2 + 4.67f, -B + 2.67f, W, H, TINTA, .3f);
        }
        int borda = nt ? r[5] : dv ? BRANCO : PAPEL;
        for (int a = 0; a < 12; a++) {
            p.alvo(vulto, 0, 0, W, H, -W / 2 + cos(a / 12f * TAU) * 2, -B + sin(a / 12f * TAU) * 2, W, H, borda, 1);
        }
        if (nt) {
            p.alvo(vulto, 0, 0, W, H, -W / 2, -B, W, H, dv ? r[0] : r[1], 1);
        } else {
            p.alvo(corpo, 0, 0, W, H, -W / 2, -B, W, H, BRANCO, 1);
        }
        float br = Math.max(branco(), Math.max(trocaPele < 420 ? 1 - trocaPele / 420 : 0, dv ? 1 - imp / 260 : 0));
        if (br > 0) {
            p.alvo(vulto, 0, 0, W, H, -W / 2, -B, W, H, BRANCO, lim(br));
        }
        p.ps.popPose();
        if (orbe) {
            cristal.orbita(s, mx, ocy, ent, true, !nt, t);
        }
        if (nt && eb > 1) {
            p.ps.pushPose();
            p.ps.translate(Math.round(mx - 18), Math.round(y + pe - esc * 18 - 20), 0);
            p.ps.scale(4, 4, 1);
            cadeado(0, 0, r[6], dv ? r[0] : r[1], 1);
            p.ps.popPose();
        }
        areas.add(new Area("boneco", mx - 60, y + pe - esc * 33, 120, esc * 33));
    }

    // The pages of a soul not yet seen: covered, with the figure's shape, until the wave of the discovery opens them.
    private void capa(float y, int ie, int id) {
        if (!coberta(sel)) {
            return;
        }
        Alma s = almas.get(sel);
        boolean dv = s.divina(), vendo = descobrindo();
        float f = vendo ? Descoberta.onda(des, dv) : -1;
        if (f >= 1.1f) {
            return;
        }
        Runnable tudo = () -> {
            if (id == sel) {
                descoberta.pagina(s, CX, y, true);
            }
            if (ie != sel) {
                return;
            }
            descoberta.pagina(s, CX - PW, y, false);
            if (cenaI != sel || emPe == null) {
                return;
            }
            float u = vendo ? lim(des / Descoberta.bate(dv)) : 0, W = 300, H = 320, B = H - 27, o = (2 + u * 5) / 3;
            p.ps.pushPose();
            p.ps.translate(emPe[0] + sin(t * .11) * u * u * 1.7f, emPe[1], 0);
            p.ps.scale(emPe[2], emPe[3], 1);
            for (int a = 0; a < 8; a++) {
                p.alvo(vulto, 0, 0, W, H, -W / 2 + cos(a / 8f * TAU) * o, -B + sin(a / 8f * TAU) * o, W, H, mist(s.r()[dv ? 4 : 3], BRANCO, u * u * .9f), 1);
            }
            // no light through the hair's breadth between the body and the legs
            float esc = dv ? 7.92f : 7.56f;
            int dentro = mist(s.r()[0], BRANCO, entra((u - .8f) / .2f));
            p.solto(dentro, -esc * 1.5f, -esc * 13.5f, esc * 3, esc * 2.2f, 1);
            p.alvo(vulto, 0, 0, W, H, -W / 2, -B, W, H, dentro, 1);
            p.ps.popPose();
        };
        if (f <= -1) {
            tudo.run();
        } else {
            descoberta.abre(s, f, tudo);
        }
    }

    // ---------------------------------------------------------------- "Ver prévia"

    private static int clipDe(Power q, int n) {
        List<Previas.Clip> l = Previas.of(q.id());
        for (int i = 0; i < l.size(); i++) {
            if (l.get(i).n() == n) {
                return i;
            }
        }
        return -1;
    }

    private void fechaVideo() {
        if (video != null) {
            video.close();
            video = null;
        }
        tocando = null;
    }

    private void toca(int i) {
        List<Previas.Clip> l = Previas.of(almas.get(sel).power().id());
        if (i < 0 || i >= l.size()) {
            return;
        }
        clip = i;
        filme = true;
        if (Previas.get(l.get(i)).state == Previas.State.FAILED) {
            Previas.retry(l.get(i));
        }
    }

    // The tab on the corner of the left page: "Ver prévia" on the figure's page, "Voltar" on the film's.
    private void placaPrevia(float x, float y, int i, boolean vivo) {
        if (Previas.of(almas.get(i).power().id()).isEmpty()) {
            return;
        }
        int[] r = almas.get(i).r();
        boolean dv = divina(i), hv = vivo && "previa".equals(hov);
        String s = tr(filme ? "back_page" : "preview");
        float w = p.larg(s) + (filme ? 14 : 24), px = x + PW - 10 - w, py = y + 8;
        int f = dv ? hv ? BRANCO : r[5] : hv ? BRANCO : papelClaro(r), l = dv ? r[0] : r[1];
        p.caixa(TINTA, px + 1, py + 2, w, 15, .3f);
        papelzinho(f, px, py, w, 15, 4);
        if (!filme) {
            for (int j = 0; j < 7; j++) {
                p.caixa(l, px + 7, py + 4 + j, 1 + Math.min(j, 6 - j) * 1.7f, 1);
            }
        }
        txt(s, px + (filme ? 6 : 17), py + 4, l);
        if (vivo) {
            areas.add(new Area("previa", px - 2, py - 2, w + 4, 19));
        }
    }

    // The film page: the video like a photo glued on the paper, the variations of the skill hanging from it, how to use it,
    // and the two downloads at the foot.
    private void paginaFilme(float x, float y, boolean vivo) {
        Alma s = almas.get(sel);
        List<Previas.Clip> l = Previas.of(s.power().id());
        if (l.isEmpty() || filmeT <= 0) {
            return;
        }
        clip = Mth.clamp(clip, 0, l.size() - 1);
        Previas.Clip q = l.get(clip);
        if (filme && tocando != q) {
            fechaVideo();
            tocando = q;
        }
        Previas.Status st = Previas.get(q);
        if (filme && video == null && st.state == Previas.State.READY) {
            video = new PreviaVideo(st.path);
        }
        int[] r = s.r();
        boolean dv = divina(sel);
        float a = sai(filmeT / 300), cai = (1 - a) * -14;
        int tinta = dv ? r[6] : r[0], claro = papelClaro(r);
        Alma.Skill sk = s.skill(q.n());
        String nome = sk != null ? sk.nome() : s.power().abilityName(slotOf(q.n())).getString();
        float w0 = p.larg(tr("back_page")) + 14;
        p.texto(p.cabeLinha(nome, PW - 34 - w0, 4, true), x + 12, y + 11, tinta, 4, -1, a, true);

        // variations: they hang from the photo, so they go under it
        List<Integer> mesmos = new ArrayList<>();
        for (int i = 0; i < l.size(); i++) {
            if (l.get(i).n() == q.n()) {
                mesmos.add(i);
            }
        }
        float tx = x + 10, ty = y + 182 + cai;
        int fila = 0;
        List<float[]> onde = new ArrayList<>();
        for (int i : mesmos) {
            float w = p.larg(l.get(i).label()) + 11;
            if (tx + w > x + PW - 8 && tx > x + 10) {
                tx = x + 10;
                fila++;
            }
            onde.add(new float[] {i, tx, ty + fila * 17, w});
            tx += w + 3;
        }
        for (int j = mesmos.size() > 1 ? onde.size() - 1 : -1; j >= 0; j--) {
            float[] o = onde.get(j);
            int i = (int) o[0];
            boolean on = i == clip, hv = vivo && ("clipe:" + i).equals(hov);
            float h = (on ? 17 : hv ? 15 : 13) * a;
            int f = on ? dv ? r[5] : r[1] : hv ? claro : dv ? r[3] : r[3];
            p.caixa(TINTA, o[1] + 1, o[2] + 1, o[3], h, .3f * a);
            p.caixa(f, o[1], o[2] - 3, o[3], h + 3, a);
            p.texto(l.get(i).label(), o[1] + 5.5f, o[2] + h - 11, on ? dv ? r[0] : r[6] : hv ? r[1] : r[6], 3, -1, a, false);
            if (vivo) {
                areas.add(new Area("clipe:" + i, o[1], o[2], o[3], h));
            }
        }
        // the photo
        float fx = x + 4, fy = y + 30 + cai;
        p.caixa(TINTA, fx + 2, fy + 3, 264, 152, .35f * a);
        p.caixa(claro, fx, fy, 264, 152, a);
        quadroVideo(fx + 4, fy + 4, 256, 144, q, st, r, a);
        for (int j = 0; j < 2; j++) {
            p.caixa(mist(0xFFE9A8, r[5], .25f), fx + (j == 0 ? 18 : 214), fy - 4, 32, 9, .8f * a);
        }
        if (vivo && grandeT <= 0) {
            areas.add(new Area("video", fx, fy + 6, 264, 146));
        }
        String how = q.how();
        for (int i = 0; i < TECLA.length; i++) {
            how = how.replace("{" + TECLA[i] + "}", keyLabel(s.power(), slotOf(i)));
        }
        float hy = mesmos.size() > 1 ? ty + fila * 17 + 23 : ty + 10;
        List<String> hs = p.cabe(how, PW - 24, fila > 1 ? 1 : 2);
        for (int j = 0; j < hs.size(); j++) {
            p.texto(hs.get(j), x + 12, hy + j * 10, tinta, 3, -1, a, false);
        }
        baixa("baixaAlma", s.power().id(), x + 12, y + 247, a, vivo, r, dv);
        baixa("baixaTudo", null, x + 12, y + 267, a, vivo, r, dv);
    }

    private void quadroVideo(float x, float y, float w, float h, Previas.Clip q, Previas.Status st, int[] r, float a) {
        p.solto(0x08060E, x, y, w, h, a);
        if (video != null && video.update()) {
            minecraft.getTextureManager().getTexture(PreviaVideo.TEX).setFilter(true, false);
            p.imagem(PreviaVideo.TEX, x, y, w, h, a);
            return;
        }
        boolean ruim = st.state == Previas.State.FAILED || video != null && video.failed();
        List<String> l = p.quebra(tr(ruim ? "preview_failed" : "preview_loading"), w - 20, 3, false);
        for (int j = 0; j < l.size(); j++) {
            p.texto(l.get(j), x + w / 2, y + h / 2 - 8 + j * 10, ruim ? 0xFF7A70 : r[6], 3, 0, a, false);
        }
        if (!ruim) {
            p.solto(r[2], x + w / 4, y + h / 2 + 6, w / 2, 3, a);
            p.solto(r[5], x + w / 4, y + h / 2 + 6, w / 2 * lim(st.done / (float) q.bytes()), 3, a);
        }
    }

    // Downloads every video of this soul or of all of them (null). While it runs it fills up, and a click stops it.
    private void baixa(String id, String power, float x, float y, float a, boolean vivo, int[] r, boolean dv) {
        Previas.Batch b = Previas.batch();
        boolean mine = b != null && Objects.equals(b.power, power), run = mine && b.running;
        long left = Previas.missingBytes(power);
        String key = "preview_get_" + (power == null ? "all" : "soul"), mb = String.format(java.util.Locale.ROOT, "%.0f", Math.max(1, left / 1e6));
        String t = run ? tr("preview_get_run", b.done, b.total) : left == 0 ? tr(key + "_done") : mine && b.failed ? tr("preview_get_failed", mb) : tr(key, mb);
        boolean pode = run || left > 0, hv = vivo && pode && id.equals(hov);
        float w = PW - 24;
        if (pode) {
            p.caixa(TINTA, x + 1, y + 2, w, 16, .3f * a);
            p.caixa(hv ? r[dv ? 2 : 3] : r[dv ? 0 : 1], x, y, w, 16, a);
            if (run) {
                p.caixa(r[3], x, y, w * b.done / Math.max(1, b.total), 16, a);
            }
        }
        p.texto(p.cabeLinha(t, w - 8, 3, false), x + w / 2, y + 4.5f, pode ? r[6] : dv ? r[5] : r[1], 3, 0, a, false);
        if (vivo && pode) {
            areas.add(new Area(id, x, y, w, 16));
        }
    }

    // The video big, over both pages.
    private void videoGrande(float y0) {
        if (grandeT <= 0 || tocando == null) {
            return;
        }
        float k = vai(grandeT), w = Mth.lerp(k, 256, 512), h = w * 9 / 16, x = Mth.lerp(k, CX - PW + 8, CX - 256), y = Mth.lerp(k, y0 + 34, y0 + PH / 2f - 144);
        p.solto(TINTA, CX - PW - 4, y0 - 3, PW * 2 + 8, PH + 8, .55f * k);
        p.solto(papelClaro(c), x - 4, y - 4, w + 8, h + 8, 1);
        quadroVideo(x, y, w, h, tocando, Previas.get(tocando), c, 1);
        areas.add(new Area("video", x - 4, y - 4, w + 8, h + 8));
    }

    // ---------------------------------------------------------------- light and sparks over the book

    private void brilho(float oy, boolean quieto) {
        float x = CX - PW, y = PY + oy, cx = x + PW / 2f, a0 = lim((T - CENA) / 500);
        // a few soul sparks for a SubAlma, a rain going up for a Divine Soul
        int n = 40 + Math.round(clar * 110);
        for (int k = 0; k < n; k++) {
            float v = (.010f + hash(k, 1) * .018f) * (1 + clar * .9f), Y = 366 - (t * v + hash(k, 2) * 400) % 390, X = hash(k, 3) * 640 + sin(t / 1100 + k) * 6;
            if (X > CX - 2 && X < CX + PW && Y > PY && Y < PY + PH || filmeT > 0 && X > x && X < CX && Y > PY && Y < PY + PH) {
                continue;
            }
            int z = 1 + (hash(k, 4) > .7f ? 1 : 0) + (k > 70 && k % 4 == 0 ? 1 : 0);
            p.caixa(k % 3 != 0 ? c[5] : c[6], X, Y, z, z, a0 * lim(Y / 60) * (k < 40 ? .8f : clar * .9f));
        }
        if (imp < 640) {
            float u = imp / 640, cy = y + PH - 22;
            for (int k = 0; k < 70; k++) {
                float a = -Mth.PI * hash(k, 21), R = sai(u) * (50 + hash(k, 22) * 170);
                int z = Mth.ceil((1 - u) * 3.4f);
                p.caixa(k % 3 != 0 ? c[6] : PAPEL, cx + cos(a) * R, cy + sin(a) * R * .9f + u * u * 60, z, z);
            }
            anel(cx, cy, sai(u * 1.25f), 230, 52, 5, 3, 260);
        }
        // energy pulled to the chest and then thrown out
        float my2 = y + 150;
        if (hold > 0 && botao(sel) == 'v' || abs >= 0 && abs < 520) {
            float f = abs >= 0 ? 1 : hold;
            for (int k = 0; k < 70 * f; k++) {
                float u = (t / (520 - hash(k, 5) * 180) + hash(k, 6)) % 1, a = hash(k, 7) * TAU + u * 1.6f, R = (1 - u * u) * (90 + hash(k, 8) * 110);
                int z = u > .5f ? 2 : 3;
                p.caixa(k % 3 != 0 ? PAPEL : c[5], cx + cos(a) * R, my2 + sin(a) * R * .85f, z, z, lim(u * 4));
            }
        }
        if (abs >= 500 && abs < 1120) {
            float u = (abs - 500) / 620;
            for (int k = 0; k < 90; k++) {
                float a = hash(k, 9) * TAU, R = sai(u) * (60 + hash(k, 10) * 300);
                int z = Mth.ceil((1 - u) * 4);
                p.caixa(k % 3 != 0 ? c[6] : PAPEL, cx + cos(a) * R, my2 + sin(a) * R * .8f + u * u * 30, z, z);
            }
            anel(cx, my2, sai(u / .8f), 330, 264, 7, 7, 240);
            anel(cx, my2, sai((u - .12f) / .8f), 330, 264, 4, 4, 240);
        }
        // a glint crossing the button
        if (quieto && hold == 0 && botao(sel) == 'v' && T > CENA + 400) {
            float q = t % 2800 / 2800 * 6, bx = CX + M - 3, w = LT + 6;
            if (q < 1) {
                for (int j = 0; j < BOTH; j++) {
                    float X = bx + q * (w + 24) - 12 + (20 - j) * .5f, X0 = Math.max(bx, X), X1 = Math.min(bx + w, X + 8);
                    p.caixa(divina(sel) ? BRANCO : c[5], X0, y + BOTY + j, X1 - X0, 1, divina(sel) ? .5f : .3f);
                }
            }
        }
        float luz = abs > 500 ? exp(-(abs - 500) / 130) : 0;
        if (luz > .02f) {
            p.solto(PAPEL, x, y, PW, PH, luz * .75f);
        }
        float at = abs > 540 ? sai((abs - 540) / 170) * (1 - entra((abs - 1400) / 300)) : 0;
        if (at > 0) {
            float k = divina(sel) ? 10 : 9, z = Mth.lerp(sai((abs - 540) / 170), 1.7f, 1);
            String s = tr("absorbed");
            p.ps.pushPose();
            p.ps.translate(cx, y + 228, 0);
            p.ps.scale(z, z, 1);
            p.titulo(s, -p.larg(s, k, true) / 2, -3.5f * p.passo(k), k, c[4], c[5], c[0], PAPEL, at);
            p.ps.popPose();
        }
        if (po >= 0) {
            po(x);
        }
        if (hov != null && hov.startsWith("turma:") && quieto) {
            nomeTurma(indice(hov.substring(6)));
        }
        // the name of the tab under the mouse
        if (hov != null && hov.startsWith("alma:") && (quieto || coberta(sel))) {
            int i = indice(hov.substring(5));
            Area a = areas.stream().filter(q -> q.id.equals(hov)).findFirst().orElse(null);
            if (i >= 0 && i != sel && a != null) {
                int[] r = almas.get(i).r();
                String s = coberta(i) ? tr("new_soul") : tem(i) ? almas.get(i).nome() : tr("not_yours", almas.get(i).nome());
                float w = p.larg(s) + 12, X = a.x > CX ? a.x - w - 3 : a.x + a.w + 3, Y = a.y + .5f;
                p.solto(TINTA, X + 1, Y + 2, w, 14, .3f);
                p.solto(r[1], X, Y, w, 14, 1);
                txt(s, X + 6.5f, Y + 3.4f, r[6]);
            }
        }
    }

    private void anel(float cx, float cy, float u, float rx, float ry, float w, float h, int n) {
        if (u <= 0 || u >= 1) {
            return;
        }
        for (int k = 0; k < n; k++) {
            float a = k / (float) n * TAU;
            p.caixa(PAPEL, cx + cos(a) * u * rx, cy + sin(a) * u * ry, w * (1 - u) + 1, h * (1 - u) + 1, 1 - u);
        }
    }

    // ---------------------------------------------------------------- the one-use book turns to dust

    // When each point of the book goes: from the right edge to the left, in patches.
    private float quando(float x, float y) {
        return Mth.clamp((1 - (x - CX + PW + 10) / (PW * 2 + 20)) * .42f + (Palco.manchas(x, y) - .3f) * .45f, 0, .64f);
    }

    private void esfarela() {
        if (poeira == null) {
            poeira = new DynamicTexture(320, 180, false);
            minecraft.getTextureManager().register(POEIRA, poeira);
            limiar = new float[320 * 180];
            for (int i = 0; i < limiar.length; i++) {
                limiar[i] = quando(i % 320 * 2, i / 320 * 2);
            }
        }
        NativeImage im = poeira.getPixels();
        for (int i = 0; i < limiar.length; i++) {
            im.setPixelRGBA(i % 320, i / 320, po / PO > limiar[i] ? 0x01FFFFFF : 0xFFFFFFFF);
        }
        poeira.upload();
        p.recorta(POEIRA, 640, 360);
    }

    private void po(float x) {
        float u = po / PO;
        for (int k = 0; k < 1500; k++) {
            float X = x - 10 + hash(k, 31) * (PW * 2 + 20), Y = PY - 16 + hash(k, 32) * (PH + 36), a = (u - quando(X, Y)) / .34f;
            if (a < 0 || a > 1) {
                continue;
            }
            float z = (hash(k, 33) > .6f ? 3 : 2) * (1 - a * .6f);
            p.solto(k % 4 != 0 ? c[5] : PAPEL, X + a * (20 + hash(k, 34) * 50) + sin(a * 6 + k) * 5, Y - a * (12 + hash(k, 35) * 54), z, z, 1 - a * a);
        }
        float a = lim((u - .3f) / .12f) * (1 - entra((u - .86f) / .14f));
        if (a > 0) {
            String s = I18n.get("message.soulsbattlegrounds.soul_book_once.used");
            p.texto(s, CX + 2, PY + PH / 2f - 6, c[0], 7, 0, a, true);
            p.texto(s, CX, PY + PH / 2f - 8, PAPEL, 7, 0, a, true);
        }
    }

    // ---------------------------------------------------------------- frame

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        if (minecraft.player == null || corpo == null) {
            return;
        }
        long agora = Util.getMillis();
        float d = antes < 0 ? 0 : Math.min(100, agora - antes);
        antes = agora;
        mx = janela.mouseX() - OX;
        my = janela.mouseY() - OY;
        if (arrasta) {
            giro = arrG + (mx - arrX) * 2.2f;
        }
        hov = fechando || arrasta || swapHintAt >= 0 && Util.getMillis() - swapHintAt >= 0 && !"swap".equals(acha(mx, my)) ? null : acha(mx, my);
        if (seg == 1 && !"botao".equals(hov)) {
            seg = 0;
        }
        passada = d;
        passo(d);
        if (minecraft.screen != this) {
            return;
        }
        ouve(d);
        if (fechando && T <= 0) {
            super.onClose();
            return;
        }
        float k = janela.k();
        areas.clear();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        g.pose().translate(OX, OY, 0);
        p.comeca(g, janela);
        try {
            fundo(janela.w() / (float) S, janela.h() / (float) S);
            float tr = Math.max(treme() * (divina(sel) ? 5 : 2.3f), imp < 230 ? (1 - imp / 230) * 2.3f : 0), b = Descoberta.bate(divina(sel));
            if (descobrindo() && des > b) {
                tr = Math.max(tr, lim(1 - (des - b) / (divina(sel) ? 620 : 320)) * (divina(sel) ? 6 : 2.7f));
            }
            p.ps.pushPose();
            p.ps.translate(Math.round(sin(t * .09) * tr * S) / (float) S, Math.round(cos(t * .13) * tr * .6f * S) / (float) S, 0);
            if (po >= 0) {
                if (cena == null) {
                    cena = p.novo(640, 360);
                }
                p.pinta(cena, () -> {
                    quadro(d);
                    esfarela();
                });
                p.alvo(cena, 0, 0, 640, 360, 0, 0, 640, 360, BRANCO, 1);
                brilho(0, false);
            } else {
                quadro(d);
            }
            p.ps.popPose();
            if (swapHintAt < 0 && swapHintPending && T >= FIM && abs < 0 && po < 0 && folhas.isEmpty() && proximaCoberta() < 0) {
                swapHintPending = false;
                swapHintAt = agora;
                seg = 0;
                hold = 0;
            }
            if (swapHintAt >= 0) {
                dica(agora);
            }
        } finally {
            p.termina();
            g.pose().popPose();
        }
        hits.clear();
        for (Area a : areas) {
            hits.add(new Hit(a.id, Math.round((a.x + OX) * k), Math.round((a.y + OY) * k), Math.round(a.w * k), Math.round(a.h * k)));
        }
    }

    // Behind the book: the soul's color. With a Divine Soul open, the book is the light of the screen.
    private void fundo(float w, float h) {
        float a = lim(T / 260);
        int alto = cor(mist(mist(c[3], c[2], .4f), c[2], clar), a), baixo = cor(mist(mist(c[2], c[1], .4f), c[1], clar), a);
        float x0 = -OX - 1, y0 = -OY - 1, x1 = x0 + w + 2, y1 = y0 + h + 2;
        p.quatro(new float[] {x0, y0, x0, y1, x1, y1, x1, y0}, alto, baixo, baixo, alto);
        if (clar <= .01f) {
            return;
        }
        float pulso = clar * a * (.88f + .12f * sin(t / 480)), cy = PY + PH / 2f;
        float[] raio = {0, 90, 222, 330};
        int[] tom = {cor(c[4], .95f * pulso), cor(c[4], .95f * pulso), cor(c[3], .6f * pulso), cor(c[2], 0)};
        for (int k = 0; k < 3; k++) {
            for (int j = 0; j < 48; j++) {
                float a0 = j / 48f * TAU, a1 = (j + 1) / 48f * TAU, r0 = raio[k], r1 = raio[k + 1];
                p.quatro(new float[] {CX + cos(a0) * r0 * 1.18f, cy + sin(a0) * r0 * .74f, CX + cos(a0) * r1 * 1.18f, cy + sin(a0) * r1 * .74f,
                        CX + cos(a1) * r1 * 1.18f, cy + sin(a1) * r1 * .74f, CX + cos(a1) * r0 * 1.18f, cy + sin(a1) * r0 * .74f}, tom[k], tom[k + 1], tom[k + 1], tom[k]);
            }
        }
    }

    private void quadro(float dt) {
        // what the opening does now: the book comes up and six leaves run to the page
        float oy = (1 - passa(T / 320, 1.1f)) * 330;
        List<Voo> voo = new ArrayList<>();
        int ie, id;
        boolean abrindo = T < 190 + 5 * 95 + 460;
        if (abrindo) {
            int n = todas;
            int[] ids = new int[7];
            for (int k = 0; k < 7; k++) {
                ids[k] = k == 6 ? sel : Math.floorMod(sel - (6 - k) * 2, n);
            }
            for (int k = 0; k < 6; k++) {
                voo.add(new Voo(ids[k], ids[k + 1], lim((T - 190 - k * 95) / 460), k));
            }
            ie = ids[0];
            id = sel;
        } else {
            boolean ida = folhas.isEmpty() || folhas.get(0).d > 0;
            int ult = folhas.isEmpty() ? base : folhas.get(folhas.size() - 1).alvo;
            ie = ida ? base : ult;
            id = ida ? ult : base;
            for (int k = 0; k < folhas.size(); k++) {
                Folha f = folhas.get(k);
                float e = vai(f.t / DUR);
                // coming back, the first one is over the others on the left
                voo.add(ida ? new Voo(f.de, f.alvo, e, k) : new Voo(f.alvo, f.de, 1 - e, -k));
            }
        }
        boolean quieto = !coberta(sel) && folhas.isEmpty() && !abrindo && abs < 0 && po < 0 && T >= CENA && !fechando;
        livro(oy);
        float x = CX - PW, y = PY + oy;
        paginaE(x, y, ie, quieto);
        paginaD(CX, y, id, folhas.isEmpty() && !abrindo);
        figura(oy, dt);
        if (!quieto) {
            boolean cob = coberta(sel);
            areas.removeIf(a -> a.id.startsWith("skill:") || a.id.startsWith("turma:") || a.id.equals("botao") || cob && a.id.equals("boneco"));
        }
        if (folhas.isEmpty() && !abrindo) {
            placaPrevia(x, y, ie, quieto);
        }
        if (vestida >= 0 && ie == vestida && cenaI == ie && filmeT <= 0) {
            fita(x, y, ie, Math.min(passa(fita, 1.4f), Math.min(passa((T - CENA - 300) / 300, 1.4f), cenaT / 200)));
        }
        if (filmeT > 0) {
            paginaFilme(x, y, quieto);
        }
        capa(y, ie, id);
        voo.stream().filter(f -> f.p < .5f).sorted((a, b) -> b.k - a.k).forEach(f -> folha(foto(f.frente, true), foto(f.verso, false), f.p, oy));
        voo.stream().filter(f -> f.p >= .5f).sorted((a, b) -> a.k - b.k).forEach(f -> folha(foto(f.frente, true), foto(f.verso, false), f.p, oy));
        abas(oy, false);
        videoGrande(y);
        if (po < 0) {
            brilho(oy, quieto && grandeT <= 0);
        }
        if (descobrindo()) {
            descoberta.brilho(almas.get(sel), cristal, des, t, y, tr(divina(sel) ? "new_divine" : "new_sub"));
        }
    }

    // The teaching card "Trocar de alma": a loose paper over the book, one line and the button.
    private void dica(long agora) {
        float a = sai((agora - swapHintAt) / 250f), w = 230, x = CX - w / 2;
        List<String> l = p.quebra(tr("swap_hint.text"), w - 28, 3, false);
        float h = 60 + l.size() * 10, y = Math.round(180 - h / 2 + (1 - a) * 12);
        p.solto(TINTA, -OX - 1, -OY - 1, 642 + OX * 2, 362 + OY * 2, .55f * a);
        p.solto(TINTA, x + 3, y + 4, w, h, .4f * a);
        p.solto(PAPEL, x, y, w, h, a);
        p.texto(tr("swap_hint"), CX, y + 12, c[1], 5, 0, a, true);
        for (int j = 0; j < l.size(); j++) {
            p.texto(l.get(j), CX, y + 29 + j * 10, c[1], 3, 0, a, false);
        }
        String s = I18n.get("intro.soulsbattlegrounds.card.entendi");
        float bw = p.larg(s, 4, true) + 36, bx = CX - bw / 2, by = y + h - 25;
        p.solto("swap".equals(hov) ? c[2] : c[1], bx, by, bw, 17, a);
        p.texto(s, CX, by + 4, c[6], 4, 0, a, true);
        areas.add(new Area("swap", bx, by, bw, 17));
    }

    // ---------------------------------------------------------------- input

    private String acha(float x, float y) {
        for (int i = areas.size() - 1; i >= 0; i--) {
            Area a = areas.get(i);
            if (x >= a.x && x < a.x + a.w && y >= a.y && y < a.y + a.h) {
                return a.id;
            }
        }
        return null;
    }

    private void click() {
        som.toca("clica", -11);
    }

    private void tranca() {
        som.junto("tranca", -9, 1, .04f, 250);
    }

    // ---------------------------------------------------------------- sounds

    // the last frame, to hear what changed
    private float aT = 0, aHold = 0, aAbs = -1, aDes = 0, aImp = 999, aPo = -1, aSolta = -1, folhaEm = -999, impEm = -999;
    private int aDesI = -1, aAcorda = -1;
    private String aHov;
    private boolean aFechando = false;
    private Sons.Som puxa, sobe, nevoa;

    private boolean chegou(float v) {
        return !fechando && aT < v && T >= v;
    }

    private static Sons.Som corta(Sons.Som s, float ms) {
        if (s != null) {
            s.corta(ms);
        }
        return null;
    }

    private void ouve(float d) {
        som.passo(d);
        // opening and closing
        if (chegou(30)) {
            som.toca("abre", -9, .92f);
        }
        if (chegou(215)) {
            som.toca("leque", -6, .95f);
        }
        if (chegou(560)) {
            som.folha(-2);
        }
        if (chegou(980)) {
            som.folha(1);
            som.toca("clica", -17, .7f);
        }
        if (fechando && !aFechando) {
            som.toca("leque", -9, 1.1f);
        }
        if (fechando && aT >= 560 && T < 560) {
            som.toca("fecha", -5, .9f);
        }
        if (hov != null && !hov.equals(aHov) && !hov.equals("boneco") && !hov.equals("video")) {
            som.junto("passa", -15, 1, .05f, 40);
        }
        // holding pulls, and it fades when let go before the end
        boolean absorve = botao(sel) == 'v', dv = divina(sel);
        if (hold > 0 && aHold == 0 && abs < 0 && seg != 0) {
            puxa = corta(puxa, 40);
            puxa = som.toca("puxa", absorve ? -7 : -13, absorve ? 1 : .8f);
        }
        if (hold == 0 && abs < 0) {
            puxa = corta(puxa, 120);
        }
        if (abs >= 520 && aAbs >= 0 && aAbs < 520) {
            puxa = corta(puxa, 50);
            som.toca(dv ? "forcadv" : "forca", dv ? -1 : -4);
            som.toca("aco", dv ? -7 : -10, dv ? .9f : 1.08f);
            if (dv) {
                som.toca("grave", -6);
            }
            som.toca("brilha", -15, 1, 0, 140);
        }
        if (solta >= 0 && aSolta < 0) {
            som.toca("solta", -8, .95f);
        }
        if (acordaN >= 0 && aAcorda < 0) {
            som.toca("skill", -5);
            som.toca("faisca", -13, 1, 0, 120);
        }
        // a Divine Soul landing on its page
        if (imp < aImp && imp < 100 && !descobrindo() && t - impEm > 500) {
            impEm = t;
            som.toca("grave", -13, 1.1f);
        }
        // the discovery: the rise ends exactly on the hit
        if (descobrindo()) {
            float b = Descoberta.bate(dv);
            if (aDesI != desI) {
                sobe = som.toca(dv ? "sobedv" : "sobe", dv ? -5 : -7);
                nevoa = som.toca("nevoa", -17, .9f);
            } else if (aDes < b && des >= b) {
                sobe = corta(sobe, 30);
                som.toca(dv ? "forcadv" : "forca", dv ? 0 : -3);
                if (dv) {
                    som.toca("grave", -4);
                    som.toca("sagrado", -9, 1, 0, 90);
                } else {
                    som.toca("aco", -10, 1.05f);
                    som.toca("brilha", -9, 1, 0, 160);
                }
                som.toca("faisca", -11, 1, 0, 230);
            }
        } else if (aDesI >= 0) {
            sobe = corta(sobe, 100);
            nevoa = corta(nevoa, 500);
        }
        // the one-use book turning to dust
        if (po >= 0 && aPo < 0) {
            som.toca("solta", -7, .7f);
            som.toca("nevoa", -9);
            som.toca("brilha", -15, .8f, 0, 250);
        }
        aT = T;
        aHov = hov;
        aHold = hold;
        aAbs = abs;
        aDes = des;
        aDesI = descobrindo() ? desI : -1;
        aImp = imp;
        aPo = po;
        aSolta = solta;
        aAcorda = acordaN;
        aFechando = fechando;
    }

    private void fechaDica() {
        if (Util.getMillis() - swapHintAt > 300) {
            swapHintAt = -1;
            click();
        }
    }

    @Override
    public boolean mouseClicked(double gx, double gy, int button) {
        float k = 1 / janela.k(), x = (float) gx * k - OX, y = (float) gy * k - OY;
        String a = acha(x, y);
        if (swapHintAt >= 0) {
            if (button == 0 && "swap".equals(a)) {
                fechaDica();
            }
            return true;
        }
        if (button != 0 || fechando) {
            return super.mouseClicked(gx, gy, button);
        }
        if (T < CENA) {
            // a click skips the opening
            T = CENA;
            return true;
        }
        if (pula()) {
            return true;
        }
        if (grande) {
            // the enlarged photo: any click puts it back
            grande = false;
            click();
            return true;
        }
        if (a == null || abs >= 0 || po >= 0 || auto) {
            return false;
        }
        String valor = a.substring(a.indexOf(':') + 1);
        switch (a.contains(":") ? a.substring(0, a.indexOf(':')) : a) {
            case "alma", "turma" -> vaiPra(indice(valor));
            case "cap" -> {
                click();
                capitulo(Integer.parseInt(valor));
            }
            case "minha" -> {
                click();
                vaiPra(vestida);
            }
            case "sorte" -> {
                click();
                sorteia();
            }
            case "botao" -> {
                char b = botao(sel);
                if (b == 'n' || b == 'j') {
                    tranca();
                }
                seg = 1;
            }
            case "boneco" -> {
                arrasta = true;
                arrX = x;
                arrG = giro;
            }
            case "pele" -> {
                trocaPele = 0;
                SoulSkins.toggleSelf(almas.get(sel).power().id());
                som.toca("liga", -10, SoulSkins.selfOn() ? 1.1f : .85f);
            }
            case "roupa" -> {
                Outfits.toggleSelf(almas.get(sel).power().id());
                som.toca("liga", -10, Outfits.selfOn() ? 1.1f : .85f);
            }
            case "previa" -> previa();
            case "clipe" -> {
                click();
                toca(Integer.parseInt(valor));
            }
            case "video" -> {
                click();
                grande = true;
            }
            case "baixaAlma", "baixaTudo" -> {
                click();
                String power = a.equals("baixaTudo") ? null : almas.get(sel).power().id();
                Previas.Batch b = Previas.batch();
                if (b != null && b.running && Objects.equals(b.power, power)) {
                    Previas.stopBatch();
                } else {
                    Previas.downloadAll(power);
                }
            }
            case "skill" -> skill(almas.get(sel).skill(Integer.parseInt(valor)));
            default -> {
            }
        }
        return true;
    }

    private void previa() {
        if (Previas.of(almas.get(sel).power().id()).isEmpty() || abs >= 0 || po >= 0 || auto || seg == 3 || coberta(sel)) {
            return;
        }
        filme = !filme;
        grande = false;
        som.folha(0);
    }

    private void skill(Alma.Skill k) {
        if (k == null) {
            return;
        }
        if (!filme && podeDespertar(sel, k)) {
            if (acordaN >= 0) {
                return;
            }
            acordaN = k.n();
            acordaT = 0;
            PacketDistributor.sendToServer(new ModPayloads.AwakenSkill(almas.get(sel).power().id(), k.slot()));
            // the book stays open so more can be awakened, and the moment shows once when it closes
            // (DespertarFx.expect/bookClosed, Stark 2026-12-03)
            DespertarFx.expect();
            return;
        }
        int q = clipDe(almas.get(sel).power(), k.n());
        if (q >= 0) {
            click();
            toca(q);
        } else if (!desperta(sel, k)) {
            tranca();
        }
    }

    @Override
    public boolean mouseReleased(double gx, double gy, int button) {
        if (seg == 1) {
            seg = 0;
        }
        arrasta = false;
        return super.mouseReleased(gx, gy, button);
    }

    @Override
    public boolean mouseScrolled(double gx, double gy, double dx, double dy) {
        if (dy != 0 && T >= CENA && swapHintAt < 0 && !grande) {
            vaiPra(sel + (dy < 0 ? 1 : -1));
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        boolean segurar = key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
        if (swapHintAt >= 0) {
            if (segurar || key == GLFW.GLFW_KEY_ESCAPE) {
                fechaDica();
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            if (grande) {
                grande = false;
            } else if (filme && !fechando) {
                previa();
            } else {
                onClose();
            }
            return true;
        }
        if (fechando) {
            return true;
        }
        if (segurar) {
            if (!presa && !pula() && seg == 0) {
                seg = 2;
            }
            presa = true;
            return true;
        }
        switch (key) {
            case GLFW.GLFW_KEY_LEFT -> vaiPra(sel - 1);
            case GLFW.GLFW_KEY_RIGHT -> vaiPra(sel + 1);
            case GLFW.GLFW_KEY_UP -> capitulo(almas.get(sel).cap() - 1);
            case GLFW.GLFW_KEY_DOWN -> capitulo(almas.get(sel).cap() + 1);
            case GLFW.GLFW_KEY_P -> previa();
            default -> {
                return super.keyPressed(key, scan, mods);
            }
        }
        return true;
    }

    @Override
    public boolean keyReleased(int key, int scan, int mods) {
        presa = false;
        if (seg == 2) {
            seg = 0;
        }
        return super.keyReleased(key, scan, mods);
    }

    // Esc closes the book the way it came (a second Esc closes at once); not in the middle of an absorb.
    @Override
    public void onClose() {
        if (fechando || T < 200) {
            super.onClose();
        } else if (abs < 0 && po < 0 && seg != 3) {
            fechando = true;
            auto = false;
            seg = 0;
            grande = false;
            T = Math.min(T, FIM);
        }
    }

    @Override
    public void removed() {
        fechaVideo();
        som.fecha();
        DespertarFx.bookClosed();
        soltaAlvos();
        descoberta.fecha();
        if (palco != null) {
            palco.fecha();
            palco = null;
        }
        if (poeira != null) {
            minecraft.getTextureManager().release(POEIRA);
            poeira = null;
        }
        p.fecha();
        super.removed();
    }

    // Pauses the game in singleplayer so nothing can attack the player while the book is open.
    // Minecraft itself ignores this in multiplayer and on a LAN world, where the book keeps the world running.
    @Override
    public boolean isPauseScreen() {
        return true;
    }

    // Same rule as the ESC menu: only an integrated server that is not published to LAN pauses.
    private static boolean pausesWorld(Minecraft mc) {
        return mc.hasSingleplayerServer() && mc.getSingleplayerServer() != null
                && !mc.getSingleplayerServer().isPublished();
    }
}
