// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lwjgl.glfw.GLFW;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.challenge.Dungeon;
import com.starkinhon.battlegroundsmod.client.SkillIcons;
import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.client.livro.Tela;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.SkillSwap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

// The Dungeon's screens (challenge/Dungeon), preview dung.js, approved by Stark 2026-12-31. The descent runs along the foot of
// all of them: a step for each fight, the faces of who fell, the player on the step of now. Normal is gold, Caos purple; the
// pictures of the choices are Stark's own (textures/gui/dungeon).
//   MODE   on arriving in the first arena: the page torn in two, Normal or Caos (the countdown waits).
//   SOUL   after a win: the beaten one kneeling, its skills, Absorver or Recusar.
//   CARDS  the cards of the player's mode (Dungeon.NORMAL / Dungeon.CHAOS).
//   STEAL  Roubar Tecnica: which of the boss's Z, X, C (it goes on the same key, over the player's own).
//   PICK   Alma Escolhida: which soul of the ones beaten.
//   KIT    Montar Kit: one skill of the boss, then the key of the player's kit it goes on (an ult only on V and Shift+V).
// It can't be closed with Esc (the run waits for the answer); Esc only goes back from STEAL/PICK/KIT. Keys 1-9 pick too.
public final class DungeonChoiceScreen extends Folha {
    private enum Step { MODE, SOUL, CARDS, STEAL, PICK, KIT, WAIT }

    private static final int[] KIT_ROW = {0, 1, 2, PowerData.SLOT_EXTRA, PowerData.SLOT_ULT};
    private static final Map<String, Integer> CARTA = Map.ofEntries(Map.entry("senzu", 0x7AD24A), Map.entry("acaso", 0x5EC8FF),
            Map.entry("escolhida", 0x7FB2FF), Map.entry("vida", 0xE0362C), Map.entry("manter", 0x9C93B4), Map.entry("roubar", 0xD8352A),
            Map.entry("roleta", 0xFF8A2A), Map.entry("ginyu", 0xB04CFF), Map.entry("edo", 0x8FE3FF), Map.entry("aposta", 0xFFD23A),
            Map.entry("tita", 0xFF6A3A), Map.entry("kit", 0x4CE0B0));
    // who fell, on one knee of will; and the same one looking up when the soul is about to be taken
    private static final Poses.P CAIU = Poses.pose("sobe 0 -.8 0, t 14 6 0, c 20 -6 5, bd -7.6 12.2 3, be 7.4 12.2 3, pd -3.2 0 1.6, pe 3.2 0 -1.6"),
            ERGUE = Poses.pose("t 14 6 0, c -2 -6 5, bd -7.6 12.2 3, be 7.4 12.2 3, pd -3.2 0 1.6, pe 3.2 0 -1.6");

    // pending mode screen while the terrain loads after the teleport (opened when the loading screen goes)
    private static ModPayloads.DungeonModeAsk pendingMode;

    private Step step;
    private ModPayloads.DungeonModeAsk ask;
    private ModPayloads.DungeonChoices choices;
    private int chosen = -1;
    // Montar Kit: the boss's skill picked (its slot), -1 while none
    private int kitFrom = -1;
    // when this step began, and which side of the tear is bigger
    private float ta, lado;
    private Dono eu = Dono.eu();
    private final Map<String, Tela> telas = new HashMap<>();

    private DungeonChoiceScreen() {
        super(Component.translatable("screen.soulsbattlegrounds.dungeon.titulo"));
    }

    // A line of this screen in the game's language (Stark 2026-11-28: it was all in Portuguese with the game in English).
    private static String tr(String key, Object... args) {
        return I18n.get("screen.soulsbattlegrounds.dungeon." + key, args);
    }

    // ---------------------------------------------------------------- from the server

    public static void mode(ModPayloads.DungeonModeAsk ask) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ReceivingLevelScreen) {
            pendingMode = ask;
            return;
        }
        DungeonChoiceScreen screen = new DungeonChoiceScreen();
        screen.ask = ask;
        screen.step = Step.MODE;
        mc.setScreen(screen);
    }

    public static void choices(ModPayloads.DungeonChoices choices) {
        Minecraft mc = Minecraft.getInstance();
        DungeonChoiceScreen screen = mc.screen instanceof DungeonChoiceScreen open ? open : new DungeonChoiceScreen();
        if (mc.screen == screen && screen.step == Step.CARDS && choices.offer().isEmpty()) {
            // the same cards back after "Desativar Roleta": no new entrance
            screen.choices = choices;
            return;
        }
        screen.choices = choices;
        screen.go(choices.offer().isEmpty() ? Step.CARDS : Step.SOUL);
        if (mc.screen != screen) {
            mc.setScreen(screen);
        }
    }

    // Client tick: the mode screen waits for the terrain screen after the teleport.
    public static void clientTick() {
        Minecraft mc = Minecraft.getInstance();
        if (pendingMode != null && mc.player != null && !(mc.screen instanceof ReceivingLevelScreen)) {
            ModPayloads.DungeonModeAsk ask = pendingMode;
            pendingMode = null;
            mode(ask);
        }
    }

    public static void register() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.client.event.ClientTickEvent.Post e) -> clientTick());
    }

    private void go(Step next) {
        if (step != null && next != Step.WAIT) {
            a.toca("leque", -11);
        }
        step = next;
        ta = te;
        chosen = -1;
        limpa();
    }

    // ---------------------------------------------------------------- answers

    private void pickMode(boolean chaos) {
        a.toca("forca", -5);
        PacketDistributor.sendToServer(new ModPayloads.DungeonMode(chaos));
        onClose();
    }

    private void answerSoul(boolean take) {
        a.toca(take ? "forcadv" : "fecha", take ? -6 : -7);
        PacketDistributor.sendToServer(new ModPayloads.DungeonSoul(take));
        go(Step.WAIT);
        treme = take ? 12 : 0;
    }

    private void pickCard(int index) {
        Step abre = switch (choices.ids().get(index)) {
            case "roubar" -> Step.STEAL;
            case "escolhida" -> Step.PICK;
            case "kit" -> Step.KIT;
            default -> null;
        };
        if (abre == null) {
            send(index, -1);
            return;
        }
        go(abre);
        chosen = index;
        kitFrom = -1;
    }

    private void send(int index, int arg) {
        a.toca("aco", -6);
        PacketDistributor.sendToServer(new ModPayloads.DungeonPick(index, arg));
        if (choices.bonus()) {
            go(Step.WAIT);
        } else {
            onClose();
        }
    }

    // Esc and "Voltar": first the skill of Montar Kit is let go, then back to the cards.
    private void volta() {
        if (step == Step.KIT && kitFrom >= 0) {
            a.toca("solta", -10);
            kitFrom = -1;
        } else {
            go(Step.CARDS);
        }
    }

    @Override
    public boolean keyPressed(int k, int scan, int mods) {
        if (k == GLFW.GLFW_KEY_ESCAPE && (step == Step.STEAL || step == Step.PICK || step == Step.KIT)) {
            volta();
            return true;
        }
        if (k >= GLFW.GLFW_KEY_1 && k <= GLFW.GLFW_KEY_9 && te - ta > 250) {
            int i = k - GLFW.GLFW_KEY_1;
            String id = switch (step) {
                case MODE -> i == 0 ? "m:normal" : i == 1 ? "m:caos" : "";
                case SOUL -> i == 0 ? "v:sim" : i == 1 ? "v:nao" : "";
                case CARDS -> "c:" + i;
                case STEAL -> "r:" + i;
                case PICK -> "a:" + i;
                default -> "";
            };
            Area r = area(id);
            if (r != null) {
                r.faz().run();
            }
            return true;
        }
        return super.keyPressed(k, scan, mods);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void removed() {
        super.removed();
        telas.values().forEach(Tela::fecha);
        telas.clear();
    }

    // ---------------------------------------------------------------- the page

    @Override
    protected void passo(float d) {
        lado += ((em.equals("m:normal") ? 1 : em.equals("m:caos") ? -1 : 0) - lado) * Math.min(1, d * .009f);
        eu = Dono.eu();
    }

    @Override
    protected void pagina() {
        if (step == Step.MODE) {
            modo();
            return;
        }
        int[] R = choices.chaos() ? ROXO : DOURADO;
        ceu(R);
        Power boss = Powers.get(choices.boss());
        if (step == Step.STEAL && boss == null || step == Step.KIT && (boss == null || minecraft.player == null) || step == Step.PICK && choices.beaten().isEmpty()) {
            go(Step.CARDS);
        }
        if (step != Step.SOUL) {
            degraus(R);
        }
        switch (step) {
            case SOUL -> vitoria(R);
            case CARDS -> cartas(R);
            case STEAL -> rouba(boss, R);
            case PICK -> alma(R);
            case KIT -> kit(boss, R);
            default -> a.esc("...", GW / 2f, GH / 2f - 10, R[6], 9, 0, .5f + .5f * sen(te / 170), true, -1);
        }
        caras(R);
        aviso(R[5]);
    }

    // From 0 on, in parts of d ms, a ms after the step began; each i comes p ms after the one before.
    private float td(float a, float d, int i, float p) {
        return (te - ta - a - i * p) / d;
    }

    private Tela fundo(int[] r) {
        return telas.computeIfAbsent("fundo" + r[4], k -> gravura("dungeon/fundo", r));
    }

    // Rows of the picture from the column e to d of each one, moved dx: it covers the window whatever its shape.
    private interface Borda {
        float x(int y);
    }

    private void gravada(int[] r, Borda e, Borda d, float dx) {
        List<Pincel.Ponta> l = new ArrayList<>();
        float w = a.x1 - a.x0, h = a.y1 - a.y0, k = Math.max(w / 320, h / 180), cx = (a.x0 + a.x1) / 2f, cy = (a.y0 + a.y1) / 2f;
        for (int y = a.y0; y < a.y1; y += 2) {
            float x0 = e.x(y), x1 = d.x(y), u0 = .5f + (x0 - cx) / k / 320, u1 = .5f + (x1 - cx) / k / 320, v0 = .5f + (y + .02f - cy) / k / 180,
                    v1 = .5f + (y + 1.98f - cy) / k / 180;
            l.add(new Pincel.Ponta(x0 + dx, y, u0, v0, -1));
            l.add(new Pincel.Ponta(x0 + dx, y + 2, u0, v1, -1));
            l.add(new Pincel.Ponta(x1 + dx, y + 2, u1, v1, -1));
            l.add(new Pincel.Ponta(x1 + dx, y, u1, v0, -1));
        }
        p.imagens(fundo(r).id, l);
    }

    private void ceu(int[] R) {
        gravada(R, y -> a.x0, y -> a.x1, 0);
        a.cobre(TINTA, .42f);
        for (int i = 0; i < 46; i++) {
            float s = sen(te / 700 * (.5f + Palco.hash(i, 3)) + i * 2);
            if (s > 0) {
                float q = s > .8f ? 2 : 1;
                p.caixa(R[6], Mth.floor(a.x0 + Palco.hash(i, 1, 9) * (a.x1 - a.x0)), Mth.floor(a.y0 + Palco.hash(i, 2, 9) * 220), q, q, s * .8f);
            }
        }
    }

    // ---------------------------------------------------------------- the descent

    private float pe() {
        return 346 - a.fora;
    }

    private float degrau(int i) {
        return 70 + i * 500f / Math.max(1, choices.total() - 1);
    }

    private void degraus(int[] R) {
        int n = choices.total(), feitas = choices.won();
        float y = pe();
        p.caixa(TINTA, a.x0, y - 12, a.x1 - a.x0, a.y1 - y + 12, .9f);
        p.caixa(R[2], 70, y, 500, 2);
        for (int i = 0; i < n; i++) {
            boolean fim = i == n - 1;
            p.caixa(i < feitas ? R[5] : fim ? PAPEL : R[3], degrau(i) - 1, y - 2, fim ? 4 : 3, fim ? 6 : 5);
        }
    }

    // The faces of who fell, on the last steps done, and the player on the one of now.
    private void caras(int[] R) {
        List<String> b = choices.beaten();
        int n = choices.total(), feitas = Math.min(choices.won(), n - 1);
        float y = pe(), X = degrau(feitas), pulo = Math.abs(sen(te / 300)) * 2;
        for (int i = 0; i < b.size(); i++) {
            X1Arte.Ficha f = ficha(b.get(i));
            int d = feitas - b.size() + i;
            if (f != null && d >= 0) {
                a.cabeca(Traco.cinza(p, f.pele()), degrau(d) - 5, y - 7, 10, 1);
            }
        }
        p.caixa(R[6], X - 8, y - 10 - pulo, 17, 17);
        a.cabeca(eu.pele(), X - 7, y - 9 - pulo, 15, 1);
        a.esc(choices.won() + "/" + n, 62, y - 3, R[6], 3, 1, 1, false, -1);
        a.esc(tr("chefe_final"), 578, y - 3, APAG);
    }

    // ---------------------------------------------------------------- pieces

    private static X1Arte.Ficha ficha(String power) {
        for (X1Arte.Ficha f : X1Arte.fichas()) {
            if (f.alma().power().id().equals(power)) {
                return f;
            }
        }
        return null;
    }

    private static int[] cores(String power) {
        X1Arte.Ficha f = ficha(power);
        return f == null ? DOURADO : f.r();
    }

    private static String nome(String power) {
        Power w = Powers.get(power);
        return w == null ? power : w.name().getString();
    }

    private static String tecnica(Power w, int slot) {
        return Alma.limpa(w.abilityName(slot).getString());
    }

    private void vidas(int n, float x, float y) {
        if (n > 6) {
            coracoes(1, x + 38, y, 11);
            a.esc("x" + n, x + 53, y + 2, PAPEL);
        } else {
            coracoes(n, x + 72 - n * 12, y, 11);
        }
    }

    private void topo(String t, String sub, int[] R) {
        float w = p.larg(t, 7, true) + 34, e = sai(td(0, 280, 0, 0)), x = -(1 - e) * w + a.lado, y = a.fora;
        a.placa(a.x0 - 12 + x, y + 11, w - a.x0, 28, R[4]);
        a.placa(a.x0 - 15 + x, y + 8, w - a.x0, 28, TINTA);
        a.esc(t, 11 + x, y + 13.4f, PAPEL, 7, -1, 1, true, -1);
        if (sub != null) {
            etiqueta(sub, x - 6, y + 41, 15, R[6], TINTA);
        }
        String m = tr(choices.chaos() ? "caos" : "normal");
        etiqueta(m, GW - 26 - p.larg(m) - a.lado, y + 10, 15, TINTA, R[5]);
        vidas(choices.lives(), GW - 40 - p.larg(m) - a.lado - 72, y + 12);
    }

    // A skill's picture; apagado = one that is not for now.
    private void icone(Power w, int slot, float x, float y, float t, float al, boolean apagado) {
        ResourceLocation im = SkillIcons.icon(w, slot);
        if (im == null) {
            p.caixa(0x221A1E, x, y, t, t, al);
        } else {
            p.imagem(apagado ? Traco.cinza(p, im) : im, x, y, t, t, al);
        }
    }

    private static ResourceLocation carta(String id) {
        return ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/dungeon/" + id + ".png");
    }

    private void botaVolta() {
        float v = on("volta"), y = 300 - a.fora * .6f, x = a.lado;
        a.placa(a.x0 - 10, y, 82 - a.x0 + x, 20, mist(TINTA, PAPEL, v));
        float w = tecla("Esc", 8 + x, y + 4.5f, v > .5f ? TINTA : PAPEL, v > .5f ? PAPEL : TINTA);
        a.esc(tr("voltar"), 13 + w + x, y + 6.6f, v > .5f ? TINTA : PAPEL);
        bota("volta", x, y - 2, 84, 24, this::volta);
    }

    private static final String[] TECLA = {"Z", "X", "C"};

    // "Z" or "⇧Z"
    private static String letra(int slot) {
        return Dungeon.keyLabel(slot).replace("Shift+", "⇧");
    }

    // What a key of the player's runs now; null when nothing.
    private SkillSwap.Ref meu(int slot) {
        SkillSwap.Ref ref = minecraft.player == null ? null : SkillSwap.ref(minecraft.player, slot);
        if (ref != null) {
            return ref;
        }
        Power w = Powers.get(choices.soul());
        return w == null || PowerLogic.ability(w, slot) == null ? null : new SkillSwap.Ref(w, slot);
    }

    // ---------------------------------------------------------------- MODE

    private void modo() {
        float e = sai(te / 420);
        Borda meio = y -> Math.round(320 + lado * 46 + (180 - y) * .42f + dente(y, 6) * 1.5f);
        gravada(DOURADO, y -> a.x0, meio, -(1 - e) * 330);
        gravada(ROXO, meio, y -> a.x1, (1 - e) * 330);
        a.cobre(TINTA, .3f);
        for (int y = a.y0; y < a.y1; y += 2) {
            p.caixa(TINTA, meio.x(y) - 6, y, 12, 2, e);
            p.caixa(PAPEL, meio.x(y) - 1, y, 2, 2, e);
        }
        for (int i = 0; i < 2; i++) {
            boolean caos = i == 1;
            String n = caos ? "caos" : "normal", id = "m:" + n;
            int[] Q = caos ? ROXO : DOURADO;
            float v = on(id), x = caos ? 480 : 160, X = x + lado * 18 + (1 - passa((te - 160) / 380, 1.1f)) * (caos ? 260 : -260), Y = 70 - v * 5, t = 150, w = 236;
            luz(X, Y + t / 2, 120, Q[5], v * .5f);
            float q = t / 2 * (.92f + v * .08f), g = caos ? Math.round(sen(te / 1600) * 3) * Mth.PI / 60 : 0, c = Mth.cos(g) * q, s = Mth.sin(g) * q;
            float cy = Y + t / 2;
            p.imagens(carta(n), List.of(new Pincel.Ponta(X - c + s, cy - s - c, 0, 0, -1), new Pincel.Ponta(X - c - s, cy - s + c, 0, 1, -1),
                    new Pincel.Ponta(X + c - s, cy + s + c, 1, 1, -1), new Pincel.Ponta(X + c + s, cy + s - c, 1, 0, -1)));
            a.placa(X - w / 2 - 6, 226, w, 98, TINTA, .94f, .12f);
            a.placa(X - w / 2 - 6, 226, w, 3, mist(Q[4], Q[6], v), 1, .12f);
            a.titulo(tr(n), X, 241, 11, Q[5], Q[6], -1, 1);
            linhas(tr(n + "_desc"), X, 263, 206, PAPEL, 3, 0, 12.5f, 1);
            bota(id, caos ? 330 : 0, 48, 310, 282, () -> pickMode(caos));
        }
        String t = tr("escolha_modo"), l = tr("lutas", ask.total());
        float w = p.larg(t, 6, true) + 40, y = a.fora;
        a.placa(320 - w / 2 - 4, y + 8, w, 26, TINTA);
        a.esc(t, 320, y + 13.6f, PAPEL, 6, 0, 1, true, -1);
        float lw = p.larg(l) + 24, tudo = lw + Math.min(6, ask.lives()) * 12;
        etiqueta(l, 320 - tudo / 2, y + 37, 15, TINTA, PAPEL);
        vidas(ask.lives(), 320 + tudo / 2 - 72, y + 39);
        if (ask.group() > 1) {
            String s = tr("cada_jogador");
            float g = p.larg(s) + 24, b = 339 - a.fora;
            a.placa(320 - g / 2 - 4, b, g, 15, TINTA, .92f, .3f);
            a.esc(s, 320, b + 4, APAG, 3, 0, 1, false, -1);
        }
    }

    // ---------------------------------------------------------------- SOUL

    private void vitoria(int[] R) {
        X1Arte.Ficha f = ficha(choices.offer());
        Power w = Powers.get(choices.offer());
        int[] c = cores(choices.offer());
        float e = sai(td(0, 320, 0, 0)), v = on("v:sim"), fim = pe() - 12;
        for (int y = a.y0; y < fim; y++) {
            float m = GW - 306 * e + (170 - y) * .3f + dente(y, 3) * 1.4f;
            p.caixa(c[5], m - 4, y, 5, 1);
            p.caixa(c[2], m, y, a.x1 - m, 1);
        }
        if (f != null) {
            var kj = Traco.kanji(p, new Dono(f.alma().i(), f.id(), f.nome(), c, f.pele(), f.slim()), c[3]);
            if (kj != null) {
                p.imagem(kj, 372, 34, 260, 260, .8f * e);
            }
        }
        degraus(R);
        if (f != null) {
            float x = 500 + (1 - passa(td(60, 380, 0, 0), 1.1f)) * 220;
            if (v > .05f) {
                Traco.fogo(p::caixa, x, pe() - 6, 40, 150 * v, c, a.t, .7f);
            }
            X1Arte.Modo m = new X1Arte.Modo();
            m.contorno = 1;
            m.fio = 2;
            m.corContorno = v > .5f ? PAPEL : TINTA;
            m.tinta = v * .25f;
            m.cor = c[6];
            a.lutador(f.pele(), f.slim(), f.id(), "", c, 0, x, pe() + 6, 19 / 3f, -16, Poses.mistura(CAIU, ERGUE, v), m);
        }
        topo(tr("vitoria"), tr("alma_de") + " " + nome(choices.offer()), R);
        float y0 = 70 + a.fora * .4f;
        for (int j = 0, l = 0; j < KIT_ROW.length && w != null; j++) {
            int s = KIT_ROW[j], sh = SkillSwap.shiftOf(s);
            boolean tem = PowerLogic.ability(w, s) != null, temSh = PowerLogic.ability(w, sh) != null;
            if (!tem && !temSh) {
                continue;
            }
            float X = 22 + a.lado - (1 - sai(td(140, 260, l, 45))) * 260, y = y0 + l++ * 31;
            float n = skill(w, tem ? s : sh, X, y, c, 1);
            // the one on Shift, a small one at its side: its name comes under the mouse
            if (tem && temSh) {
                String id = "s:" + j;
                float u = on(id), x = X + n + 10;
                p.caixa(TINTA, x - 2, y + 1, 24, 24);
                p.caixa(mist(c[3], PAPEL, u), x - 1, y + 2, 22, 22);
                icone(w, sh, x, y + 3, 20, 1, false);
                if (u > .05f) {
                    String t = tecnica(w, sh);
                    a.placa(x + 23, y + 5, p.larg(t, 4, false) + 40, 17, TINTA, u, .3f);
                    float k = p.larg("⇧Z") + 7;
                    tecla(letra(sh), x + 31, y + 8, c[5]);
                    a.esc(t, x + 37 + k, y + 9.6f, PAPEL, 4, -1, u, false, -1);
                }
                bota(id, x - 2, y, 26, 26, () -> {
                });
            }
        }
        float X = 14 + a.lado, Y = 238;
        a.placa(X + 1, Y - 2, 194, 38, v > .3f ? PAPEL : TINTA);
        a.placa(X, Y, 190, 34, mist(c[4], c[6], v));
        a.esc(tr("absorver"), X + 100, Y + 8, TINTA, cabe(tr("absorver"), 170, 7, true), 0, 1, true, -1);
        bota("v:sim", X, Y - 3, 202, 40, () -> answerSoul(true));
        float u = on("v:nao");
        a.placa(X + 204, Y + 6, 96, 26, mist(0x34282E, PAPEL, u));
        a.esc(tr("recusar"), X + 256, Y + 13, u > .5f ? TINTA : PAPEL, cabe(tr("recusar"), 86, 5, false), 0, 1, false, -1);
        bota("v:nao", X + 204, Y + 4, 104, 30, () -> answerSoul(false));
        float b = 280 - a.fora * .5f;
        a.placa(16 + a.lado, b, 300, 40, TINTA, .9f, .12f);
        a.esc(choices.soul().isEmpty() ? tr("sem_alma_punho") : tr("sua_alma", nome(choices.soul())), 30 + a.lado, b + 6, R[6]);
        linhas(tr("absorver_desc"), 29 + a.lado, b + 19, 276, PAPEL);
    }

    // A skill in a row: picture, key and name; answers how wide it was.
    private float skill(Power w, int slot, float X, float y, int[] c, float al) {
        String t = tecnica(w, slot);
        p.caixa(TINTA, X - 2, y - 2, 30, 30);
        p.caixa(c[4], X - 1, y - 1, 28, 28);
        icone(w, slot, X, y, 26, al, false);
        float k = Math.max(11, p.larg(letra(slot)) + 7), n = p.larg(t, 4, false) + k + 23;
        a.placa(X + 30, y + 5, n, 17, TINTA, .92f, .3f);
        tecla(letra(slot), X + 39, y + 8, c[5]);
        a.esc(t, X + 45 + k, y + 9.6f, PAPEL, 4, -1, al, false, -1);
        return 30 + n;
    }

    // ---------------------------------------------------------------- CARDS

    private void cartas(int[] R) {
        List<String> ids = choices.ids();
        int n = ids.size(), g = 16, w = Math.min(130, (620 - (n - 1) * g) / Math.max(1, n)), h = 232;
        topo(tr(choices.bonus() ? "escolha_carta_bonus" : "escolha_carta"), choices.soul().isEmpty() ? tr("sem_alma") : tr("alma", nome(choices.soul())), R);
        float x0 = 320 - (n * w + (n - 1) * g) / 2f;
        for (int i = 0; i < n; i++) {
            String id = ids.get(i), nome = tr("carta." + (CARTA.containsKey(id) ? id : "desconhecida")), desc = CARTA.containsKey(id) ? tr("carta." + id + ".desc", nome(choices.boss())) : "";
            int c = CARTA.getOrDefault(id, APAG), q = i;
            float v = on("c:" + i), X = Math.round(x0 + i * (w + g)), Y = Math.round(78 + (i % 2 == 1 ? 6 : 0) - v * 12 + (1 - passa(td(90, 380, i, 80), 1.1f)) * 300);
            for (int y = -3; y < h + 3; y++) {
                float a0 = dente(y + q * 37, 4) * .7f, a1 = dente(y + q * 53, 9) * .7f;
                p.caixa(mist(c, PAPEL, v), X - 3 + a0, Y + y, w + 6 - a0 + a1, 1);
            }
            p.imagem(papel(c, i, w, h).id, X - 4, Y, w + 8, h, 1);
            luz(X + w / 2f, Y + 62, 62, c, v * .35f);
            if (CARTA.containsKey(id)) {
                p.imagem(carta(id), X + w / 2f - 50, Y + 12 - v * 3, 100, 100, 1);
            }
            boolean gr = p.larg(nome, 4, true) < w - 10;
            a.esc(nome, X + w / 2f, Y + 136, mist(c, 0xFFFFFF, .35f), gr || p.larg(nome, 4, false) < w - 10 ? 4 : 3, 0, 1, gr, -1);
            linhas(desc, X + w / 2f, Y + 153, w - 14, PAPEL, 3, 0, 11.5f, 1);
            tecla(String.valueOf(i + 1), X + w / 2f - 6, Y + h - 7, mist(c, PAPEL, v));
            bota("c:" + i, X - 6, Y - 4, w + 12, h + 12, () -> pickCard(q));
        }
        if (choices.chaos() && choices.roulette()) {
            // Caos with the Roleta on (Stark 2026-11-30): a small button that turns it off. The pick stays.
            String s = tr("desativar_roleta");
            float u = on("roleta"), lw = p.larg(s) + 19, x = GW - lw - 10 - a.lado, y = a.fora + 34;
            etiqueta(s, x, y, 15, u > .5f ? TINTA : 0xFFAA6E, mist(TINTA, 0xFFAA6E, u));
            bota("roleta", x - 2, y - 2, lw + 6, 19, () -> {
                a.toca("tranca", -8);
                PacketDistributor.sendToServer(new ModPayloads.DungeonPick(Dungeon.STOP_ROULETTE, -1));
            });
        }
    }

    // A card's torn paper, the picture's field in dots above and ink below (4 cells of air on each side).
    private Tela papel(int c, int i, int w, int h) {
        return telas.computeIfAbsent("carta" + c + "," + i + "," + w, k -> {
            p.solta();
            Tela t = new Tela("carta", w + 8, h);
            int esc = mist(c, TINTA, .62f), pt = mist(c, TINTA, .42f);
            for (int y = 0; y < h; y++) {
                int e = Math.round(dente(y + i * 37, 4) * .7f), d = w + Math.round(dente(y + i * 53, 9) * .7f);
                for (int x = Math.max(-4, e); x < Math.min(w + 4, d); x++) {
                    t.p(x + 4, y, y < 128 ? esc : TINTA, 255);
                }
            }
            for (int y = 4; y < 126; y += 5) {
                for (int x = 6; x < w - 6; x += 5) {
                    double q = Math.hypot(x - w / 2f, y - 62);
                    for (int j = 0; q > 40 && j < (q > 66 ? 4 : 1); j++) {
                        t.p(x + y % 2 * 2 + 4 + j % 2, y + j / 2, pt, 255);
                    }
                }
            }
            t.sobe();
            return t;
        });
    }

    // ---------------------------------------------------------------- STEAL

    private void rouba(Power boss, int[] R) {
        int[] c = cores(choices.boss());
        topo(tr("carta.roubar"), tr("mesma_tecla"), R);
        for (int j = 0; j < SkillSwap.KEYS; j++) {
            if (PowerLogic.ability(boss, j) == null) {
                continue;
            }
            int slot = j;
            String nome = tecnica(boss, j);
            SkillSwap.Ref m = meu(j);
            float v = on("r:" + j), X = 122 + j * 200, Y = 74 + (1 - passa(td(90, 340, j, 80), 1.1f)) * 280;
            for (int y = 0; y < 230; y++) {
                p.caixa(TINTA, X - 86 + dente(y + j * 31, 2) * .7f, Y + y, 172, 1, .93f);
            }
            p.caixa(mist(c[3], c[6], v), X - 86, Y, 172, 3);
            tecla(TECLA[j], X - 80, Y + 9, c[5]);
            p.caixa(mist(c[4], PAPEL, v), X - 41, Y + 14 - v * 4, 82, 82);
            icone(boss, j, X - 39, Y + 16 - v * 4, 78, 1, false);
            a.esc(nome, X, Y + 104, 0xFFFFFF, cabe(nome, 164, 5, false), 0, 1, false, -1);
            a.esc(tr("de_alma", nome(choices.boss())), X, Y + 121, c[6], 3, 0, 1, false, -1);
            if (m != null) {
                for (int g = 0; g < 5; g++) {
                    p.caixa(R[5], X - g, Y + 148 - g, g * 2 + 1, 1);
                }
                p.caixa(R[5], X - 1, Y + 138, 3, 6);
                icone(m.power(), m.slot(), X - 19, Y + 158, 38, 1, v > .5f);
                for (int g = 0; g < 38 * v; g++) {
                    p.caixa(VERM, X - 19 + g, Y + 158 + g, 3, 2);
                    p.caixa(VERM, X + 17 - g, Y + 158 + g, 3, 2);
                }
                String s = p.cabeLinha(tr("sai", tecnica(m.power(), m.slot())), 164, 3, false);
                a.esc(s, X, Y + 204, v > .5f ? RUIM : APAG, 3, 0, 1, false, -1);
            }
            bota("r:" + j, X - 88, Y - 2, 176, 234, () -> send(chosen, slot));
        }
        botaVolta();
    }

    // ---------------------------------------------------------------- PICK

    // Up to nine stand side by side; more than that are faces in rows, with whoever is under the mouse standing over them.
    private void alma(int[] R) {
        List<String> l = choices.beaten();
        int n = l.size();
        topo(tr("qual_alma"), tr("almas_vencidas"), R);
        boolean fila = n <= 9;
        int perto = -1;
        for (int i = 0; i < n; i++) {
            if (perto < 0 || on("a:" + i) > on("a:" + perto)) {
                perto = i;
            }
        }
        float px = 320;
        if (fila) {
            float q = Math.min(92, 540f / n);
            for (int k = 0; k <= n; k++) {
                // the one lit goes over the others
                int i = k == n ? perto : k;
                if (k < n && i == perto) {
                    continue;
                }
                X1Arte.Ficha f = ficha(l.get(i));
                float v = on("a:" + i), X = 320 + (i - (n - 1) / 2f) * q, Y = 274 - a.fora * .5f + v * 14 + (1 - passa(td(80, 360, i, 50), 1.1f)) * 160 + i % 2 * 8;
                if (f != null) {
                    figura(f, X, Y, 9 + v * 4, -10 + i * 3, v);
                }
                if (i == perto) {
                    px = X;
                }
            }
            for (int i = 0; i < n; i++) {
                int s = i;
                bota("a:" + i, 320 + (i - (n - 1) / 2f) * q - q / 2, 90, q, 206, () -> send(chosen, s));
            }
        } else {
            int col = Math.min(12, (n + 1) / 2), t = 28, g = 38;
            float y0 = 296 - a.fora * .5f - (n + col - 1) / col * g;
            X1Arte.Ficha f = ficha(l.get(perto));
            float v = on("a:" + perto);
            if (f != null && v > .02f) {
                figura(f, 320, y0 - 12, 9.6f, -14, v);
            }
            for (int i = 0; i < n; i++) {
                int s = i, fil = i / col, nf = Math.min(col, n - fil * col);
                float u = on("a:" + i), ap = passa(td(80, 300, i, 18), 1.1f), X = 320 + (i % col - (nf - 1) / 2f) * g - t / 2f, Y = y0 + fil * g - u * 3 + (1 - ap) * 120;
                X1Arte.Ficha k = ficha(l.get(i));
                int[] c = k == null ? DOURADO : k.r();
                p.caixa(TINTA, X - 3, Y - 3, t + 6, t + 6);
                p.caixa(mist(c[4], PAPEL, u), X - 2, Y - 2, t + 4, t + 4);
                if (k != null) {
                    a.cabeca(k.pele(), X, Y, t, 1);
                }
                bota("a:" + i, 320 + (i % col - (nf - 1) / 2f) * g - g / 2f, y0 + fil * g - 5, g, g, () -> send(chosen, s));
            }
        }
        float v = on("a:" + perto);
        if (v > .4f) {
            String s = nome(l.get(perto));
            int[] c = cores(l.get(perto));
            float w = p.larg(s, 5, false) + 24, x = Mth.clamp(px - w / 2, 8 + a.lado, GW - w - 14 - a.lado), y = 300 - a.fora * .6f;
            a.placa(x, y, w, 20, TINTA);
            a.placa(x, y, w, 2, c[5]);
            a.esc(s, x + 14, y + 4.6f, c[6], 5, -1, 1, false, -1);
        }
        botaVolta();
    }

    private void figura(X1Arte.Ficha f, float X, float Y, float z, float yaw, float v) {
        int[] c = f.r();
        for (int k = -3; k <= 3; k++) {
            float L = (24 + v * 8) * Mth.sqrt(1 - k * k / 12.96f);
            p.caixa(v > .4f ? c[5] : 0, X - L, Y + k, L * 2, 1, .6f);
        }
        if (v > .05f) {
            Traco.fogo(p::caixa, X, Y, 26, 110 * v, c, a.t, .6f);
        }
        boolean dela = v > .5f && Poses.tem(f.id()) && !f.id().equals("bills");
        X1Arte.Modo m = new X1Arte.Modo();
        m.contorno = 1;
        m.tinta = (1 - v) * .35f;
        m.cor = c[1];
        m.coisa = m.rosto = v > .5f ? 1 : 0;
        a.lutador(f.pele(), f.slim(), f.id(), "", c, 0, X, Y, z / 3, yaw, dela ? Poses.poseDe(f.id(), a.t, 900, 0) : Poses.CALMO, m);
    }

    // ---------------------------------------------------------------- KIT

    private void tira(float y, String t, int c, String dir, int cd) {
        for (int q = 0; q < 112; q++) {
            p.caixa(TINTA, 48 + dente((int) (q + y), 3), y + q, 544, 1, .93f);
        }
        p.caixa(c, 48, y, 544, 2);
        a.esc(t, 62, y + 8, c, 4, -1, 1, false, -1);
        if (dir != null) {
            a.esc(dir, 582, y + 8, cd, cabe(dir, 540 - p.larg(t, 4, false), 4, false), 1, 1, false, -1);
        }
    }

    private void kit(Power boss, int[] R) {
        int[] c = cores(choices.boss()), M = choices.soul().isEmpty() ? R : cores(choices.soul());
        topo(tr("montar_kit"), null, R);
        List<Integer> fontes = new ArrayList<>(), alvos = new ArrayList<>();
        for (int s : KIT_ROW) {
            alvos.add(s);
            if (Dungeon.kitSource(boss, s)) {
                fontes.add(s);
            }
        }
        for (int s : KIT_ROW) {
            int sh = SkillSwap.shiftOf(s);
            alvos.add(sh);
            if (Dungeon.kitSource(boss, sh)) {
                fontes.add(sh);
            }
        }
        // with more than six on a row the names only fit at its corner, for the one under the mouse
        int perto = em.startsWith("k:") ? Integer.parseInt(em.substring(2)) : kitFrom, alvo = em.startsWith("q:") ? Integer.parseInt(em.substring(2)) : -1;
        SkillSwap.Ref la = alvo < 0 ? null : meu(alvo);
        float y1 = 52 + a.fora * .4f, y2 = 202 - a.fora * .3f, pf = Math.min(104, 524f / fontes.size());
        boolean pega = kitFrom >= 0;
        tira(y1, tr("kit_passo1", nome(choices.boss())), pega ? c[3] : c[6], pf < 80 && perto >= 0 ? tecnica(boss, perto) : null, 0xFFFFFF);
        tira(y2, tr("kit_passo2"), pega ? M[6] : M[3], alvo < 0 ? tr("kit_sai") : la == null ? tr("vazio") : tr("sai", tecnica(la.power(), la.slot())),
                alvo < 0 ? APAG : la == null || !pega ? PAPEL : RUIM);
        float[] de = null, ate = null;
        for (int j = 0; j < fontes.size(); j++) {
            int s = fontes.get(j);
            boolean z = kitFrom == s;
            float v = on("k:" + s), X = 320 + (j - (fontes.size() - 1) / 2f) * pf, t = Math.min(48, pf - 14), Y = y1 + 26 - v * 3 + (z ? 4 : 0) + (pf < 80 ? 8 : 0), al = lim(td(80, 220, j, 40));
            p.caixa(z ? PAPEL : mist(c[4], PAPEL, v), X - t / 2 - 2, Y - 2, t + 4, t + 4);
            icone(boss, s, X - t / 2, Y, t, al, pega && !z && v < .5f);
            tecla(letra(s), X - t / 2 - (pf < 80 ? 4 : 17), Y - (pf < 80 ? 6 : 1), c[5]);
            if (pf >= 80) {
                linhas(tecnica(boss, s), X, y1 + 83, pf - 6, z || v > .5f ? 0xFFFFFF : APAG, 3, 0, 11, 1);
            }
            if (z) {
                de = new float[] {X, Y + t + 2};
            }
            bota("k:" + s, X - pf / 2, y1 + 20, pf, 90, () -> {
                a.toca("skill", -9);
                kitFrom = z ? -1 : s;
            });
        }
        float pa = 524f / alvos.size();
        for (int j = 0; j < alvos.size(); j++) {
            int s = alvos.get(j);
            // the ult keys take only an ult, the others never one
            boolean pode = pega && PowerData.isUlt(s) == PowerData.isUlt(kitFrom);
            SkillSwap.Ref m = meu(s);
            float u = on("q:" + s) * (pode || !pega ? 1 : 0), X = 320 + (j - (alvos.size() - 1) / 2f) * pa, t = 38, Y = y2 + 36 - u * 3, al = lim(td(120, 220, j, 40));
            float pisca = pode ? .5f + .5f * sen(te / 200) : 0;
            p.caixa(mist(mist(M[3], M[5], pisca), PAPEL, u), X - t / 2 - 2, Y - 2, t + 4, t + 4, pega && !pode ? .4f : 1);
            if (m != null) {
                icone(m.power(), m.slot(), X - t / 2, Y, t, al * (pega && !pode ? .5f : 1), !pode);
            } else {
                p.caixa(0x221A1E, X - t / 2, Y, t, t, al);
            }
            tecla(letra(s), X - t / 2 - 4, Y - 6, pega && !pode ? M[3] : M[5]);
            if (pode && u > .3f) {
                ate = new float[] {X, Y - 4};
            }
            bota("q:" + s, X - pa / 2, y2 + 22, pa, 84, () -> {
                if (!pega) {
                    a.toca("tranca", -10);
                    avisa(tr("kit_primeiro"));
                } else if (pode) {
                    send(chosen, kitFrom << 4 | s);
                } else {
                    a.toca("tranca", -10);
                    avisa(tr(PowerData.isUlt(kitFrom) ? "kit_so_ult" : "kit_sem_ult"));
                }
            });
        }
        // the constellation line from the skill to the key
        if (de != null) {
            float[] t = ate != null ? ate : new float[] {Mth.clamp(a.mouseX(), 60, 580), Mth.clamp(a.mouseY(), 160, 300)};
            for (int q = 0; q <= 26; q++) {
                float u = q / 26f, x = mix(de[0], t[0], vai(u)), y = mix(de[1], t[1], u);
                int g = q % 4 == 0 ? 4 : 2;
                p.caixa(q % 4 == 0 ? 0xFFFFFF : R[5], x - 1, y - 1, g, g, .6f + .4f * sen(te / 90 - q));
            }
        }
        botaVolta();
    }
}
