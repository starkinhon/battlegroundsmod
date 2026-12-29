// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.challenge;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Powers;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The tournament (Stark 2026-12-29: "tem uma chave que vem aleatoria, vc escolhe o tamanho dela, e ai, cada personagem vai
// avançando junto com vc, ai vc ve se chega ate a final"). The server holds the bracket (Chave); the player's own fights are
// X1s (X1.fight), and the ones between two bots are decided when the player's is over, so nothing of a round leaks before it.
public final class Torneio {
    // What the screens send (ModPayloads.TorneioAct).
    public static final int SORTEAR = 0, LUTAR = 1, SEGUIR = 2, SAIR = 3;
    // The steps (ModPayloads.TorneioSync "passo"): the bracket waiting for the player, a fight on, the player out, all over.
    public static final int CHAVE = 1, LUTA = 2, FORA = 3, FIM = 4;
    // Whom the others are drawn from.
    public static final int TODAS = 0, DIVINAS = 1, SUBALMAS = 2;

    private static final int MENOR = 4, MAIOR = 32;
    // Kuririn's: the ring of the Torneio de Artes Marciais, always kept for the final.
    private static final String ARENA_FINAL = "kuririn";

    private static final Map<UUID, Copa> COPAS = new HashMap<>();
    private static final Random DADO = new Random();

    private Torneio() {
    }

    private static final class Copa {
        final String alma;
        final boolean quebra;
        final Chave chave;
        final List<String> vistas = new ArrayList<>();
        int fase;
        int passo = CHAVE;
        String arena = "";

        Copa(String alma, boolean quebra, Chave chave) {
            this.alma = alma;
            this.quebra = quebra;
            this.chave = chave;
        }

        int lugar() {
            return chave.onde(fase, alma);
        }

        String rival() {
            return chave.alma(fase, lugar() ^ 1);
        }

        String resumo() {
            StringBuilder b = new StringBuilder("passo " + passo + " fase " + fase + " em " + arena + ":");
            for (int i = 0; i < 1 << chave.rodadas() - fase; i++) {
                b.append(' ').append(chave.alma(fase, i));
            }
            return b.toString();
        }
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(Torneio::tick);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> COPAS.remove(e.getEntity().getUUID()));
    }

    public static void resetStatics() {
        COPAS.clear();
    }

    // ---- the bracket

    // The souls the others come from.
    public static List<String> almas(int filtro) {
        List<String> l = X1.souls();
        l.removeIf(id -> filtro != TODAS && Powers.divine().contains(X1.powerOf(id)) != (filtro == DIVINAS));
        return l;
    }

    private static boolean sortear(ServerPlayer p, String alma, int tamanho, int filtro, boolean quebra) {
        Copa velha = COPAS.get(p.getUUID());
        if (tamanho < MENOR || tamanho > MAIOR || Integer.bitCount(tamanho) != 1 || !X1.souls().contains(alma)
                || velha != null && velha.passo == LUTA || velha == null && X1.busy(p)) {
            return false;
        }
        Chave chave = Chave.sorteia(List.of(alma), almas(filtro), tamanho, DADO);
        if (chave == null) {
            return false;
        }
        Copa c = new Copa(alma, quebra, chave);
        COPAS.put(p.getUUID(), c);
        arena(c);
        manda(p);
        BattlegroundsMod.LOGGER.info("[torneio] {} ({}) numa chave de {}", p.getGameProfile().getName(), alma, tamanho);
        return true;
    }

    // Where the next fight is: never the same twice, and the final always on the tournament's own ring.
    private static void arena(Copa c) {
        if (c.fase == c.chave.rodadas() - 1) {
            c.arena = ARENA_FINAL;
            return;
        }
        List<String> l = X1.arenas(1);
        l.remove(ARENA_FINAL);
        l.removeAll(c.vistas);
        List<String> livres = new ArrayList<>(l);
        livres.removeIf(ChallengeArenas::arenaTaken);
        List<String> de = livres.isEmpty() ? l : livres;
        c.arena = de.get(DADO.nextInt(de.size()));
        c.vistas.add(c.arena);
    }

    private static boolean lutar(ServerPlayer p) {
        Copa c = COPAS.get(p.getUUID());
        if (c == null || c.passo != CHAVE) {
            return false;
        }
        c.passo = LUTA;
        // somebody else took that arena meanwhile: any free one then
        String onde = ChallengeArenas.arenaTaken(c.arena) ? "" : c.arena;
        if (!X1.fight(p, c.alma, c.rival(), onde, c.quebra, lado -> acabou(p.server.getPlayerList().getPlayer(p.getUUID()), c, lado == 0))) {
            c.passo = CHAVE;
            manda(p);
            return false;
        }
        manda(p);
        return true;
    }

    private static void acabou(ServerPlayer p, Copa c, boolean ganhou) {
        if (p == null || COPAS.get(p.getUUID()) != c || c.passo != LUTA) {
            return;
        }
        int eu = c.lugar();
        c.chave.vence(c.fase, eu / 2, ganhou ? eu % 2 : 1 - eu % 2);
        resto(c);
        if (!ganhou) {
            c.passo = FORA;
        } else if (c.chave.campeao() != null) {
            c.passo = FIM;
        } else {
            c.passo = CHAVE;
            arena(c);
        }
        fim(c);
        manda(p);
    }

    // Every fight of this round nobody plays, and on to the next round.
    private static void resto(Copa c) {
        for (int j = 0; j < c.chave.lutas(c.fase); j++) {
            if (!c.chave.decidida(c.fase, j)) {
                c.chave.decide(c.fase, j, DADO);
            }
        }
        c.fase++;
    }

    // The player is out and stays to see who wins: one round at a time.
    private static boolean seguir(ServerPlayer p) {
        Copa c = COPAS.get(p.getUUID());
        if (c == null || c.passo != FORA) {
            return false;
        }
        if (c.chave.campeao() == null) {
            resto(c);
        }
        fim(c);
        manda(p);
        return true;
    }

    private static void fim(Copa c) {
        if (c.chave.campeao() != null) {
            c.passo = FIM;
            BattlegroundsMod.LOGGER.info("[torneio] campeao: {}", c.chave.campeao());
        }
    }

    private static void sair(ServerPlayer p) {
        if (COPAS.remove(p.getUUID()) != null) {
            X1.quit(p);
        }
        manda(p);
    }

    // The fight stopped with no winner (gave up in the pause menu, the arena is gone...): the tournament goes with it.
    private static void tick(ServerTickEvent.Post e) {
        if (COPAS.isEmpty()) {
            return;
        }
        List<ServerPlayer> largou = new ArrayList<>();
        COPAS.forEach((id, c) -> {
            ServerPlayer p = e.getServer().getPlayerList().getPlayer(id);
            if (p != null && c.passo == LUTA && !X1.busy(p)) {
                largou.add(p);
            }
        });
        for (ServerPlayer p : largou) {
            COPAS.remove(p.getUUID());
            manda(p);
        }
    }

    // ---- the client

    public static void act(ServerPlayer p, int act, String alma, int tamanho, int filtro, boolean quebra) {
        boolean ok = switch (act) {
            case SORTEAR -> sortear(p, alma, tamanho, filtro, quebra);
            case LUTAR -> lutar(p);
            case SEGUIR -> seguir(p);
            case SAIR -> {
                sair(p);
                yield true;
            }
            default -> true;
        };
        if (!ok) {
            manda(p);       // the screen goes back to how things stand here
        }
    }

    private static void manda(ServerPlayer p) {
        Copa c = COPAS.get(p.getUUID());
        BattlegroundsMod.LOGGER.info("[torneio] {}", c == null ? "fora" : c.resumo());
        CompoundTag tag = new CompoundTag();
        tag.putInt("passo", c == null ? 0 : c.passo);
        if (c != null) {
            tag.putString("alma", c.alma);
            tag.putInt("fase", c.fase);
            tag.putString("arena", c.arena);
            tag.putBoolean("quebra", c.quebra);
            ListTag fases = new ListTag();
            for (int r = 0; r <= c.fase; r++) {
                ListTag l = new ListTag();
                for (int i = 0; i < 1 << c.chave.rodadas() - r; i++) {
                    l.add(StringTag.valueOf(c.chave.alma(r, i)));
                }
                fases.add(l);
            }
            tag.put("fases", fases);
        }
        PacketDistributor.sendToPlayer(p, new ModPayloads.TorneioSync(tag));
    }

    // ---- /soul torneio

    // sortear <alma> <tamanho>, lutar, seguir, sair: the same the screens do.
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("torneio")
                .then(Commands.literal("sortear").then(Commands.argument("alma", StringArgumentType.word()).suggests((c, b) -> {
                    X1.souls().stream().filter(s -> s.startsWith(b.getRemaining())).forEach(b::suggest);
                    return b.buildFuture();
                }).then(Commands.argument("tamanho", IntegerArgumentType.integer(MENOR, MAIOR)).executes(c ->
                        sortear(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "alma"), IntegerArgumentType.getInteger(c, "tamanho"),
                                TODAS, true) ? 1 : 0))))
                .then(Commands.literal("lutar").executes(c -> lutar(c.getSource().getPlayerOrException()) ? 1 : 0))
                .then(Commands.literal("seguir").executes(c -> seguir(c.getSource().getPlayerOrException()) ? 1 : 0))
                .then(Commands.literal("sair").executes(c -> {
                    sair(c.getSource().getPlayerOrException());
                    return 1;
                }));
    }
}
