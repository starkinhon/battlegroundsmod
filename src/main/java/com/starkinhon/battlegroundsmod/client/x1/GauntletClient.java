// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.challenge.Gauntlet;
import com.starkinhon.battlegroundsmod.challenge.X1;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

// The Gauntlet as this client knows it: what is around the fight (challenge/Gauntlet.manda) and what goes on in it
// (challenge/GauntletLuta.send).
public final class GauntletClient {
    // vaga: their spot in the fight.
    record Gente(String nome, boolean bot, boolean quer, float fatia, String alma, boolean pronto, int ko, int dano, int vaga) {
    }

    static int passo, eu, herois = 4, quem = -1, tempo, quedas, partidas;
    static boolean quebra = true, trocou, venceu;
    static float giro;
    static String vilao = "";
    static List<Gente> gente = List.of();
    static List<String> chamados = List.of();
    // when this step began here (Util.getMillis)
    static long passoAt;

    // One of the heroes in the fight: volta = how far they are from coming back (-1: up), sonho = from waking (-1: awake).
    public record Heroi(boolean fora, float volta, float sonho, Vec3 onde) {
    }

    // The fight, on its last word (at) from the server; ticks count on from there.
    public record Luta(String vilao, int idade, int resta, int total, int perto, String dito, int ditoN, int ditoQuem, boolean ruim, int fraco,
                       int golpe, int golpeT, int golpeD, int bateu, int falta, boolean abriu, Vec3 golpeOnde,
                       Vec3 meteoro, int meteoroN, int meteoroT, int meteoroD, float segurou, int embaixo, int meteoroFim, Vec3 meio, List<Heroi> herois) {
    }

    private static Luta luta;
    private static long lutaAt, ditoAt, golpeAt, meteoroFimAt;

    static GauntletScreen tela;
    private static boolean pendente;

    private GauntletClient() {
    }

    static void register() {
        X1Time.gauntlet = GauntletClient::abre;
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> clear());
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> tick());
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderFrameEvent.Pre e) -> CenaTela.quadro());
    }

    static void clear() {
        passo = 0;
        quem = -1;
        gente = List.of();
        chamados = List.of();
        luta = null;
    }

    static void manda(int act, String a, int n) {
        if (Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(new ModPayloads.GauntletAct(act, a, n));
        }
    }

    static void manda(int act) {
        manda(act, "", 0);
    }

    static float desde(long at) {
        return Util.getMillis() - at;
    }

    // ms in this step
    static float noPasso() {
        return desde(passoAt);
    }

    static boolean dono() {
        return eu == 0;
    }

    static boolean souVilao() {
        return X1Client.gauntlet ? X1Client.eu == X1Client.tam : quem == eu;
    }

    // ---- the fight

    // What is going on in the Gauntlet's fight, or null when there is none.
    public static Luta luta() {
        return X1Client.gauntlet && X1Client.fase >= X1.ROUND && X1Client.fase <= X1.KO ? luta : null;
    }

    // Ticks since the server's last word (0 while the fight stands still).
    public static float mais() {
        return X1Client.fase == X1.FIGHT ? Math.min(20, desde(lutaAt) / 50) : 0;
    }

    // The body on a spot of the fight (0 to the heroes' count, the villain on the last), or null when it isn't here.
    public static net.minecraft.world.entity.Entity corpo(int vaga) {
        var level = Minecraft.getInstance().level;
        return level == null || vaga < 0 || vaga > X1Client.tam || X1Client.id[vaga] == 0 ? null : level.getEntity(X1Client.id[vaga]);
    }

    public static net.minecraft.world.entity.Entity vilao() {
        return corpo(X1Client.tam);
    }

    static float ditoMs() {
        return desde(ditoAt);
    }

    static float meteoroFimMs() {
        return desde(meteoroFimAt);
    }

    public static void fight(CompoundTag tag) {
        Luta antes = luta;
        List<Heroi> h = new ArrayList<>();
        for (Tag t : tag.getList("herois", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            h.add(new Heroi(c.getBoolean("fora"), c.getFloat("volta"), c.getFloat("sonho"), c.contains("x") ? onde(c) : null));
        }
        CompoundTag m = tag.getCompound("meteoro");
        boolean tem = tag.contains("meteoro");
        luta = new Luta(tag.getString("vilao"), tag.getInt("idade"), tag.getInt("resta"), tag.getInt("total"), tag.getInt("perto"), tag.getString("dito"), tag.getInt("ditoN"),
                tag.getInt("ditoQuem"), tag.getBoolean("ruim"), tag.getInt("fraco"), tag.getInt("golpe"), tag.getInt("golpeT"), tag.getInt("golpeD"), tag.getInt("bateu"),
                tag.getInt("falta"), tag.getBoolean("abriu"), onde(tag), tem ? onde(m) : null, m.getInt("n"), m.getInt("t"), m.getInt("d"), m.getFloat("p"), m.getInt("q"),
                m.getInt("fim"), onde(tag.getCompound("meio")), h);
        lutaAt = Util.getMillis();
        if (antes == null || antes.ditoN != luta.ditoN) {
            ditoAt = lutaAt;
        }
        if (luta.meteoroFim != 0 && (antes == null || antes.meteoroFim == 0)) {
            meteoroFimAt = lutaAt;
        }
        com.starkinhon.battlegroundsmod.client.fx.GauntletFx.sync(antes, luta);
    }

    private static Vec3 onde(CompoundTag t) {
        return new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z"));
    }

    // The X1 under it moved on (X1Client.sync).
    static void x1(int antes) {
        if (X1Client.fase == X1.LOAD && antes != X1.LOAD) {
            luta = null;
        }
        if (X1Client.fase == X1.SCENE) {
            Minecraft.getInstance().setScreen(cena());
            return;
        }
        mostra(false);
        if (Minecraft.getInstance().screen instanceof CenaTela) {
            Minecraft.getInstance().setScreen(null);
        }
        if (tela != null && Minecraft.getInstance().screen == tela) {
            tela.x1(antes);
        }
    }

    // ---- around it

    // The Gauntlet's slice in the choice of the mode: that screen's ink closes, and this one is under it.
    private static void abre() {
        X1Screen x = X1Client.ultima;
        if (x != null) {
            x.troca(X1Screen.Tela.ESCOLHA, GauntletClient::entra);
        }
    }

    static void entra() {
        Minecraft mc = Minecraft.getInstance();
        GauntletScreen s = new GauntletScreen(true);
        mc.setScreen(s);
        if (mc.level == null) {
            // from the title menu there is no world yet: the X1's own one
            pendente = true;
            X1Client.arcade(new String[0]);
        } else {
            manda(Gauntlet.SALA);
        }
    }

    // That world is open (X1Client.tick).
    static void mundo() {
        if (pendente) {
            pendente = false;
            Minecraft.getInstance().setScreen(new GauntletScreen(true));
            manda(Gauntlet.SALA);
        }
    }

    static void naoAbriu() {
        pendente = false;
    }

    public static void sync(CompoundTag tag) {
        if (tag.contains("convite")) {
            X1Client.conviteTorneio(tag.getString("convite"), tag.getInt("ticks"), X1Client.GAUNTLET);
            return;
        }
        if (tag.contains("aviso")) {
            if (tela != null) {
                tela.aviso(tag.getString("aviso"), tag.getString("quem"));
            }
            return;
        }
        int antes = passo;
        passo = tag.getInt("passo");
        if (passo == 0) {
            clear();
            if (tela != null && Minecraft.getInstance().screen == tela) {
                tela.sync(antes);
            }
            return;
        }
        eu = tag.getInt("eu");
        herois = tag.getInt("herois");
        quebra = tag.getBoolean("quebra");
        quem = tag.getInt("quem");
        vilao = tag.getString("vilao");
        trocou = tag.getBoolean("trocou");
        giro = tag.getFloat("giro");
        venceu = tag.getBoolean("venceu");
        tempo = tag.getInt("tempo");
        quedas = tag.getInt("quedas");
        partidas = tag.getInt("partidas");
        List<Gente> l = new ArrayList<>();
        for (Tag t : tag.getList("gente", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            l.add(new Gente(c.getString("nome"), c.getBoolean("bot"), c.getBoolean("quer"), c.getFloat("fatia"), c.getString("alma"), c.getBoolean("pronto"),
                    c.getInt("ko"), c.getInt("dano"), c.getInt("vaga")));
        }
        gente = l;
        List<String> ch = new ArrayList<>();
        tag.getList("chamados", Tag.TAG_STRING).forEach(s -> ch.add(s.getAsString()));
        chamados = ch;
        if (passo != antes || passo == Gauntlet.RODA_VILAO && tag.getInt("t") == 0) {
            passoAt = Util.getMillis() - tag.getInt("t") * 50L;
        }
        mostra(antes == 0);
        if (tela != null && Minecraft.getInstance().screen == tela) {
            tela.sync(antes);
        }
    }

    private static Screen cena() {
        return Minecraft.getInstance().screen instanceof CenaTela c ? c : new CenaTela();
    }

    // Whether the Gauntlet has the screen now: everything but the fight itself.
    static boolean cobre() {
        if (X1Client.gauntlet && X1Client.fase >= X1.LOAD) {
            return X1Client.fase == X1.LOAD || X1Client.fase == X1.END && passo != 0;
        }
        return passo != 0 && passo != Gauntlet.LUTA;
    }

    private static void mostra(boolean entrou) {
        Minecraft mc = Minecraft.getInstance();
        Screen s = mc.screen;
        if (!cobre() || mc.player == null || s instanceof GauntletScreen) {
            return;
        }
        if (s == null || entrou || s instanceof PauseScreen || s instanceof CenaTela || s instanceof ReceivingLevelScreen || X1Client.fase == X1.LOAD) {
            mc.setScreen(new GauntletScreen(false));
        }
    }

    private static void tick() {
        Minecraft mc = Minecraft.getInstance();
        mostra(false);
        if (X1Client.gauntlet && X1Client.fase == X1.SCENE && mc.screen == null) {
            mc.setScreen(new CenaTela());
        } else if (mc.screen instanceof CenaTela && (!X1Client.gauntlet || X1Client.fase != X1.SCENE)) {
            mc.setScreen(null);
        }
        if (tela != null && mc.screen != tela) {
            tela.fecha();
            tela = null;
        }
    }
}
