// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.challenge.Torneio;
import com.starkinhon.battlegroundsmod.challenge.X1;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

// The tournament as this client knows it (challenge/Torneio.manda), and what its screen remembers from one fight to the next.
public final class TorneioClient {
    // Someone who plays: saiu = rounds that were left when they fell.
    record Jog(String nome, String alma, boolean pronto, boolean fora, boolean acabou, int saiu) {
    }

    static int passo, fase, numero, eu;
    static String arena = "";
    static List<Jog> gente = List.of();
    // the rounds that already have their souls, from the first one up
    static List<List<String>> fases = List.of();
    // the final boss that broke in at the semifinals ("" = none), whom they took out and from which seat; already seen here
    static String intruso = "", caiu = "";
    static int casa;
    static boolean invadiu;

    // what was already shown: the bracket drawn, and up to which round
    static int visto, desenhado;
    // out, and watching until the end; the fights' time in seconds
    static boolean segue;
    static int tempo;
    // what this player likes, kept while the game is open
    static String minha = "gojo";
    static int tam = 8, filtro, rounds = 2;
    static boolean quebra = true;

    // the screen in use, whose pictures go when nothing shows it any more
    static TorneioScreen tela;
    // asked for from the title menu: the bracket is drawn once the world is there
    private static boolean pendente;

    private TorneioClient() {
    }

    static void register() {
        X1Time.torneio = TorneioClient::abre;
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> clear());
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> tick());
    }

    static void clear() {
        passo = fase = eu = 0;
        arena = "";
        gente = List.of();
        fases = List.of();
        visto = desenhado = 0;
        intruso = caiu = "";
        invadiu = false;
        segue = false;
        tempo = 0;
    }

    static void manda(int act, String alma, int tamanho) {
        if (Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(new ModPayloads.TorneioAct(act, alma, tamanho, filtro, quebra, rounds));
        }
    }

    static void manda(int act) {
        manda(act, "", 0);
    }

    // Straight from the pause menu.
    static void menu() {
        if (passo == 0) {
            clear();
        }
        Minecraft.getInstance().setScreen(new TorneioScreen(true));
    }

    // The tournament's slice in the choice of the mode: that screen's ink closes, and this one is under it.
    private static void abre() {
        X1Screen x = X1Client.ultima;
        if (x == null) {
            return;
        }
        if (passo == 0) {
            clear();
        }
        x.troca(X1Screen.Tela.ESCOLHA, () -> Minecraft.getInstance().setScreen(new TorneioScreen(true)));
    }

    // From the title menu there is no world yet: the X1's own one, and the bracket as soon as it is open.
    static void sorteia() {
        if (Minecraft.getInstance().level == null) {
            pendente = true;
            X1Client.arcade(new String[0]);
        } else {
            manda(Torneio.SORTEAR, minha, tam);
        }
    }

    // That world is open (X1Client.tick).
    static void mundo() {
        if (pendente) {
            pendente = false;
            TorneioScreen s = new TorneioScreen(true);
            s.espera();
            Minecraft.getInstance().setScreen(s);
            manda(Torneio.SORTEAR, minha, tam);
        }
    }

    static void naoAbriu() {
        pendente = false;
    }

    static Jog mim() {
        return eu < gente.size() ? gente.get(eu) : null;
    }

    static boolean dono() {
        return eu == 0;
    }

    static int rodadas() {
        return fases.isEmpty() ? 0 : Integer.numberOfTrailingZeros(fases.getFirst().size());
    }

    static boolean vivos() {
        return gente.stream().anyMatch(j -> !j.fora);
    }

    public static void sync(CompoundTag tag) {
        Minecraft mc = Minecraft.getInstance();
        if (tag.contains("convite")) {
            X1Client.conviteTorneio(tag.getString("convite"), tag.getInt("ticks"), X1Client.TORNEIO);
            return;
        }
        if (tag.contains("aviso")) {
            if (tela != null) {
                tela.aviso(tag.getString("aviso"), tag.getString("quem"));
            }
            return;
        }
        int antes = passo, f = fase;
        passo = tag.getInt("passo");
        if (passo == 0) {
            boolean convidado = eu != 0;
            // (a bracket on the screen stays there until the ink covers it)
            if (tela == null || mc.screen != tela || !tela.naChave()) {
                clear();
            }
            if (tela != null && mc.screen == tela) {
                tela.sync(convidado ? -1 : antes);
            }
            return;
        }
        List<Jog> g = new ArrayList<>();
        for (Tag t : tag.getList("gente", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            g.add(new Jog(c.getString("nome"), c.getString("alma"), c.getBoolean("pronto"), c.getBoolean("fora"), c.getBoolean("acabou"), c.getInt("saiu")));
        }
        gente = g;
        eu = tag.getInt("eu");
        if (passo != Torneio.NA_SALA) {
            if (numero != tag.getInt("numero")) {
                visto = 0;
                invadiu = false;
                desenhado = 0;
                segue = false;
                tempo = 0;
            }
            numero = tag.getInt("numero");
            fase = tag.getInt("fase");
            arena = tag.getString("arena");
            intruso = tag.getString("intruso");
            caiu = tag.getString("caiu");
            casa = tag.getInt("casa");
            List<List<String>> l = new ArrayList<>();
            for (Tag t : tag.getList("fases", Tag.TAG_LIST)) {
                List<String> r = new ArrayList<>();
                ((ListTag) t).forEach(s -> r.add(s.getAsString()));
                l.add(r);
            }
            fases = l;
            if (antes == Torneio.LUTA && passo != Torneio.LUTA && X1Client.fase == X1.END) {
                tempo += X1Client.lutou;
            }
        }
        if (mc.screen instanceof TorneioScreen s) {
            s.sync(antes);
        } else {
            mostra(antes == 0 && passo == Torneio.NA_SALA);
        }
    }

    // The bracket's turn: no fight going on, and the X1 done with the screen.
    private static void mostra(boolean entrou) {
        Minecraft mc = Minecraft.getInstance();
        Screen s = mc.screen;
        if (passo == 0 || passo == Torneio.LUTA || mc.player == null || X1Client.fase != 0 && X1Client.fase != X1.END) {
            return;
        }
        // an X1 that never came (the arena was taken) leaves its VS up
        boolean x1 = s instanceof X1Screen x && (X1Client.fase == X1.END || x.tela == X1Screen.Tela.VS || x.alvoDoRasgo() == X1Screen.Tela.VS);
        if (s == null || x1 || entrou || s instanceof PauseScreen) {
            mc.setScreen(new TorneioScreen(false));
        }
    }

    private static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.screen instanceof TorneioScreen)) {
            mostra(false);
        }
        // behind the X1's ink until it closes, and gone after
        if (tela != null && mc.screen != tela && !(mc.screen instanceof X1Screen x && x.tela == X1Screen.Tela.JOGO)) {
            tela.fecha();
            tela = null;
        }
    }

    static float desde(long at) {
        return Util.getMillis() - at;
    }
}
