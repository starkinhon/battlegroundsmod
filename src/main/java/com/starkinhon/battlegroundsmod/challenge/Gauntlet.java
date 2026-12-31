// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.challenge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The Gauntlet (Stark 2026-12-31: a lobby, and a roulette that draws one villain against the heroes, with friends or bots). The
// roulette turns twice: who is the villain, and which one. The heroes only have souls of the villain's own story. The fight is an
// X1 of one against the team (X1.gauntlet) with the rules of GauntletLuta; everything before and after it is here.
public final class Gauntlet {
    // What the screens send (ModPayloads.GauntletAct): SALA opens the lobby (or goes back to it), QUERO = I want to be the villain,
    // FICA / OUTRO = the villain's answer to the roulette, ALMA = my soul (n = 1: that is it), PULA = skip the scene.
    public static final int SALA = 0, SAIR = 1, TAMANHO = 2, QUEBRA = 3, QUERO = 4, CHAMAR = 5, ACEITAR = 6, RECUSAR = 7, TIRAR = 8,
            GIRAR = 9, FICA = 10, OUTRO = 11, ALMA = 12, PULA = 13;
    // Where it stands (ModPayloads.GauntletSync "passo").
    public static final int NA_SALA = 1, RODA_QUEM = 2, RODA_VILAO = 3, REVELA = 4, HEROIS = 5, LUTA = 6, FIM = 7;

    public static final int AMIGOS = 3, MIN = 3, MAX = 5;
    // The roulette, in ticks: the first turn with who it stopped on, the second with the villain coming up.
    public static final int GIRO = 108, PAROU = 60, GIRO2 = 108, PAROU2 = 20, MOSTRA = 84;
    private static final int DECIDE = 20 * 20;
    public static final int ESCOLHE = 20 * 20;
    private static final int CONVITE = 20 * 30;

    private static final Map<UUID, Sala> SALAS = new HashMap<>();
    private static final Map<UUID, Convite> CONVITES = new HashMap<>();
    private static final Random DADO = new Random();
    // for the test scripts: "vilao=pain", "eu" (whoever opened it is the villain), "heroi" (never them)
    private static final String TESTE = System.getProperty("soulsdev.gauntlet", "");

    private Gauntlet() {
    }

    private record Convite(UUID de, long ate) {
    }

    // Someone in the lobby: a player (id) or a bot.
    private static final class Gente {
        final UUID id;
        final String nome;
        boolean quer;
        // games in a row as a hero: each one makes their slice wider
        int bonus;
        String alma = "";
        boolean pronto;
        int escolheEm;

        Gente(UUID id, String nome) {
            this.id = id;
            this.nome = nome;
        }

        float fatia() {
            return (quer ? 2 : 1) + bonus * 0.5f;
        }
    }

    private static final class Sala {
        // the first one is whoever opened it; bots after the players
        final List<Gente> gente = new ArrayList<>();
        int herois = 4;
        boolean quebra = true;
        int passo = NA_SALA;
        // ticks in this step
        int t;
        int quem = -1;
        String vilao = "", antes = "";
        boolean trocou;
        // where the wheel stopped inside the slice, 0 to 1
        float giro;
        // the last fight
        boolean venceu;
        int tempo, quedas;
        int[] kos = {}, dano = {};
        // spot of the fight -> who, in gente
        int[] vaga = {};
        int partidas;

        Gente de(UUID id) {
            for (Gente g : gente) {
                if (id.equals(g.id)) {
                    return g;
                }
            }
            return null;
        }

        boolean dono(ServerPlayer p) {
            return p.getUUID().equals(gente.getFirst().id);
        }

        int jogadores() {
            return (int) gente.stream().filter(g -> g.id != null).count();
        }

        void passo(int novo) {
            passo = novo;
            t = 0;
        }

        // As many as the fight takes: bots fill it, and leave for a friend.
        void completa() {
            int bot = 1;
            while (gente.size() > herois + 1) {
                Gente ultimo = gente.getLast();
                if (ultimo.id != null) {
                    break;
                }
                gente.removeLast();
            }
            while (gente.size() < herois + 1) {
                String nome;
                do {
                    nome = "Bot " + bot++;
                } while (tem(nome));
                gente.add(new Gente(null, nome));
            }
        }

        private boolean tem(String nome) {
            return gente.stream().anyMatch(g -> g.nome.equals(nome));
        }
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(Gauntlet::tick);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) {
                CONVITES.remove(p.getUUID());
                sair(p, false);
            }
        });
    }

    public static void resetStatics() {
        SALAS.clear();
        CONVITES.clear();
    }

    public static boolean dentro(ServerPlayer p) {
        return SALAS.containsKey(p.getUUID());
    }

    private static ServerPlayer jogador(MinecraftServer s, Gente g) {
        return g.id == null ? null : s.getPlayerList().getPlayer(g.id);
    }

    // ---- the lobby

    private static boolean abre(ServerPlayer p) {
        Sala s = SALAS.get(p.getUUID());
        if (s == null) {
            if (X1.busy(p) || !livre(p)) {
                p.displayClientMessage(Component.translatable("message.soulsbattlegrounds.x1.voce_ocupado"), true);
                return false;
            }
            s = new Sala();
            s.gente.add(new Gente(p.getUUID(), p.getGameProfile().getName()));
            s.completa();
            SALAS.put(p.getUUID(), s);
        } else if (s.passo == FIM && s.dono(p)) {
            s.passo(NA_SALA);
        } else if (s.passo != NA_SALA) {
            return false;
        }
        manda(p.server, s);
        return true;
    }

    private static boolean livre(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && !X1.busy(p) && !SALAS.containsKey(p.getUUID()) && !ChallengeArenas.inFight(p)
                && !ChallengeArenas.isArena(p.level().dimension());
    }

    // The lobby of this player, if they own it and it is still open to changes.
    private static Sala minha(ServerPlayer p) {
        Sala s = SALAS.get(p.getUUID());
        return s != null && s.passo == NA_SALA && s.dono(p) ? s : null;
    }

    private static boolean chamar(ServerPlayer p, String nome) {
        Sala s = minha(p);
        ServerPlayer q = p.server.getPlayerList().getPlayerByName(nome);
        if (s == null || q == null || q == p || s.jogadores() > AMIGOS) {
            return false;
        }
        if (!livre(q) || CONVITES.containsKey(q.getUUID())) {
            aviso(p, "ocupado", nome);
            return true;
        }
        CONVITES.put(q.getUUID(), new Convite(p.getUUID(), p.server.getTickCount() + CONVITE));
        convite(q, p.getGameProfile().getName());
        aviso(p, "enviado", nome);
        manda(p.server, s);
        return true;
    }

    private static void responde(ServerPlayer q, boolean sim) {
        Convite v = CONVITES.remove(q.getUUID());
        if (v == null) {
            return;
        }
        convite(q, "");
        ServerPlayer p = q.server.getPlayerList().getPlayer(v.de);
        Sala s = SALAS.get(v.de);
        String nome = q.getGameProfile().getName();
        if (!sim) {
            if (p != null) {
                aviso(p, "recusou", nome);
            }
        } else if (p == null || s == null || s.passo != NA_SALA || s.jogadores() > AMIGOS || !livre(q)) {
            aviso(q, "acabou", p == null ? "" : p.getGameProfile().getName());
        } else {
            s.gente.add(s.jogadores(), new Gente(q.getUUID(), nome));
            if (s.herois < s.jogadores() - 1) {
                s.herois = s.jogadores() - 1;
            }
            s.completa();
            SALAS.put(q.getUUID(), s);
            aviso(p, "entrou", nome);
        }
        if (s != null) {
            manda(q.server, s);
        }
    }

    private static boolean tirar(ServerPlayer p, String nome) {
        Sala s = minha(p);
        if (s == null) {
            return false;
        }
        for (Gente g : List.copyOf(s.gente)) {
            if (g.id != null && g.nome.equals(nome) && !s.gente.getFirst().equals(g)) {
                ServerPlayer q = jogador(p.server, g);
                if (q != null) {
                    aviso(q, "tirado", p.getGameProfile().getName());
                    sair(q, true);
                }
            }
        }
        for (Map.Entry<UUID, Convite> e : List.copyOf(CONVITES.entrySet())) {
            ServerPlayer q = p.server.getPlayerList().getPlayer(e.getKey());
            if (e.getValue().de.equals(p.getUUID()) && (q == null || q.getGameProfile().getName().equals(nome))) {
                CONVITES.remove(e.getKey());
                if (q != null) {
                    convite(q, "");
                }
            }
        }
        manda(p.server, s);
        return true;
    }

    // ---- the roulette

    private static boolean girar(ServerPlayer p) {
        Sala s = SALAS.get(p.getUUID());
        if (s == null || !s.dono(p) || s.passo != NA_SALA && s.passo != FIM) {
            return false;
        }
        for (Map.Entry<UUID, Convite> e : List.copyOf(CONVITES.entrySet())) {
            if (e.getValue().de.equals(p.getUUID())) {
                CONVITES.remove(e.getKey());
                ServerPlayer q = p.server.getPlayerList().getPlayer(e.getKey());
                if (q != null) {
                    convite(q, "");
                }
            }
        }
        s.completa();
        float tudo = 0;
        for (Gente g : s.gente) {
            tudo += g.fatia();
        }
        float onde = DADO.nextFloat() * tudo;
        s.quem = 0;
        while (s.quem < s.gente.size() - 1 && onde >= s.gente.get(s.quem).fatia()) {
            onde -= s.gente.get(s.quem++).fatia();
        }
        if (TESTE.contains("eu")) {
            s.quem = 0;
        } else if (TESTE.contains("heroi") && s.quem == 0) {
            s.quem = 1;
        }
        s.giro = 0.15f + DADO.nextFloat() * 0.7f;
        s.trocou = false;
        s.passo(RODA_QUEM);
        BattlegroundsMod.LOGGER.info("[gauntlet] roleta: {}", s.gente.get(s.quem).nome);
        manda(p.server, s);
        return true;
    }

    private static void rodaVilao(MinecraftServer server, Sala s) {
        List<String> l = new ArrayList<>(GauntletLuta.EV.keySet());
        l.remove(s.trocou ? s.vilao : s.antes);     // not the one they just had
        s.vilao = l.get(DADO.nextInt(l.size()));
        for (String v : GauntletLuta.EV.keySet()) {
            if (TESTE.contains("vilao=" + v)) {
                s.vilao = v;
            }
        }
        s.giro = 0.15f + DADO.nextFloat() * 0.7f;
        s.passo(RODA_VILAO);
        BattlegroundsMod.LOGGER.info("[gauntlet] vilao: {}", s.vilao);
        manda(server, s);
    }

    private static boolean decide(ServerPlayer p, boolean fica) {
        Sala s = SALAS.get(p.getUUID());
        if (s == null || s.passo != REVELA || s.gente.get(s.quem) != s.de(p.getUUID()) || !fica && s.trocou) {
            return false;
        }
        if (fica) {
            herois(p.server, s);
        } else {
            s.trocou = true;
            rodaVilao(p.server, s);
        }
        return true;
    }

    private static void herois(MinecraftServer server, Sala s) {
        s.antes = s.vilao;
        for (Gente g : s.gente) {
            g.alma = "";
            g.pronto = false;
            g.escolheEm = 30 + DADO.nextInt(120);
        }
        Gente v = s.gente.get(s.quem);
        v.alma = s.vilao;
        v.pronto = true;
        s.passo(HEROIS);
        manda(server, s);
    }

    private static List<String> livres(Sala s) {
        List<String> l = new ArrayList<>(GauntletLuta.EV.get(s.vilao).herois());
        l.retainAll(X1.souls());
        for (Gente g : s.gente) {
            l.remove(g.alma);
        }
        return l;
    }

    private static boolean alma(ServerPlayer p, String alma, boolean pronto) {
        Sala s = SALAS.get(p.getUUID());
        Gente g = s == null ? null : s.de(p.getUUID());
        if (g == null || s.passo != HEROIS || s.gente.get(s.quem) == g || g.pronto && pronto) {
            return false;
        }
        if (!alma.equals(g.alma) && !livres(s).contains(alma)) {
            return false;       // one of each
        }
        g.alma = alma;
        g.pronto = pronto;
        manda(p.server, s);
        return true;
    }

    // ---- the fight

    private static void luta(MinecraftServer server, Sala s) {
        // the villain on the last spot, the players before the bots
        List<Integer> ordem = new ArrayList<>();
        for (int i = 0; i < s.gente.size(); i++) {
            if (i != s.quem) {
                ordem.add(i);
            }
        }
        ordem.add(s.quem);
        int n = ordem.size();
        UUID[] ids = new UUID[n];
        String[] nomes = new String[n], almas = new String[n];
        s.vaga = new int[n];
        for (int k = 0; k < n; k++) {
            Gente g = s.gente.get(ordem.get(k));
            ids[k] = g.id;
            nomes[k] = g.id == null ? "" : g.nome;
            almas[k] = g.alma;
            s.vaga[k] = ordem.get(k);
        }
        GauntletLuta regras = new GauntletLuta(GauntletLuta.EV.get(s.vilao), false);
        s.passo(LUTA);
        manda(server, s);
        if (!X1.gauntlet(server, ids, nomes, almas, s.quebra, regras, lado -> acabou(server, s, regras, lado))) {
            for (Gente g : s.gente) {
                ServerPlayer p = jogador(server, g);
                if (p != null) {
                    p.displayClientMessage(Component.translatable("message.soulsbattlegrounds.x1.arena_ocupada"), true);
                }
            }
            s.passo(NA_SALA);
            manda(server, s);
        }
    }

    private static void acabou(MinecraftServer server, Sala s, GauntletLuta regras, int lado) {
        s.venceu = lado == 1;
        s.tempo = regras.age / 20;
        s.quedas = regras.falls;
        s.kos = new int[s.gente.size()];
        s.dano = new int[s.gente.size()];
        for (int k = 0; k < s.vaga.length; k++) {
            if (s.vaga[k] < s.gente.size()) {
                s.kos[s.vaga[k]] = regras.m.kos[k];
                s.dano[s.vaga[k]] = Math.round(regras.m.damage[k]);
            }
        }
        for (int i = 0; i < s.gente.size(); i++) {
            Gente g = s.gente.get(i);
            g.bonus = i == s.quem ? 0 : Math.min(4, g.bonus + 1);
        }
        s.partidas++;
        s.passo(FIM);
        BattlegroundsMod.LOGGER.info("[gauntlet] fim: {} {} em {} s, {} quedas", s.vilao, s.venceu ? "venceu" : "caiu", s.tempo, s.quedas);
        manda(server, s);
    }

    // Out of it. In the lobby their place is a bot's; in the fight a bot goes on with their soul.
    public static void sair(ServerPlayer p, boolean x1) {
        Sala s = SALAS.remove(p.getUUID());
        if (s == null) {
            return;
        }
        for (Map.Entry<UUID, Convite> e : List.copyOf(CONVITES.entrySet())) {
            if (e.getValue().de.equals(p.getUUID())) {
                CONVITES.remove(e.getKey());
                ServerPlayer q = p.server.getPlayerList().getPlayer(e.getKey());
                if (q != null) {
                    convite(q, "");
                }
            }
        }
        Gente g = s.de(p.getUUID());
        int onde = s.gente.indexOf(g);
        if (x1) {
            X1.quit(p);
        }
        manda(p);
        if (s.jogadores() <= 1) {
            s.gente.clear();
            return;
        }
        if (s.passo == NA_SALA || s.passo == FIM) {
            s.gente.remove(g);
            s.kos = tira(s.kos, onde);
            s.dano = tira(s.dano, onde);
            if (s.quem == onde) {
                s.quem = -1;
            } else if (s.quem > onde) {
                s.quem--;
            }
            if (s.passo == NA_SALA) {
                s.completa();
            }
        } else {
            // in the middle of something: a bot with their name off, in the same place
            String nome;
            int k = 1;
            do {
                nome = "Bot " + k++;
            } while (s.tem(nome));
            Gente bot = new Gente(null, nome);
            bot.alma = g.alma;
            bot.pronto = g.pronto;
            bot.escolheEm = s.t + 20;
            s.gente.set(onde, bot);
            // the lobby belongs to a player
            if (onde == 0) {
                for (int i = 1; i < s.gente.size(); i++) {
                    if (s.gente.get(i).id != null) {
                        Collections.swap(s.gente, 0, i);
                        s.quem = s.quem == 0 ? i : s.quem == i ? 0 : s.quem;
                        for (int v = 0; v < s.vaga.length; v++) {
                            s.vaga[v] = s.vaga[v] == 0 ? i : s.vaga[v] == i ? 0 : s.vaga[v];
                        }
                        break;
                    }
                }
            }
        }
        manda(p.server, s);
    }

    private static int[] tira(int[] l, int onde) {
        if (onde >= l.length) {
            return l;
        }
        int[] r = new int[l.length - 1];
        for (int i = 0; i < r.length; i++) {
            r[i] = l[i < onde ? i : i + 1];
        }
        return r;
    }

    // The X1 was given up from the pause menu: in the Gauntlet that is leaving it.
    public static boolean desiste(ServerPlayer p) {
        if (!SALAS.containsKey(p.getUUID())) {
            return false;
        }
        sair(p, true);
        return true;
    }

    private static void tick(ServerTickEvent.Post e) {
        MinecraftServer server = e.getServer();
        long agora = server.getTickCount();
        if (!CONVITES.isEmpty()) {
            for (Map.Entry<UUID, Convite> v : List.copyOf(CONVITES.entrySet())) {
                if (agora < v.getValue().ate) {
                    continue;
                }
                CONVITES.remove(v.getKey());
                ServerPlayer q = server.getPlayerList().getPlayer(v.getKey()), p = server.getPlayerList().getPlayer(v.getValue().de);
                if (q != null) {
                    convite(q, "");
                }
                if (p != null) {
                    aviso(p, "passou", q == null ? "" : q.getGameProfile().getName());
                    if (SALAS.get(p.getUUID()) != null) {
                        manda(server, SALAS.get(p.getUUID()));
                    }
                }
            }
        }
        if (depois != null && agora % 20 == 0 && server.getPlayerList().getPlayers().stream().noneMatch(X1::busy)) {
            Runnable d = depois;
            depois = null;
            d.run();
        }
        for (Sala s : new HashSet<>(SALAS.values())) {
            s.t++;
            switch (s.passo) {
                case RODA_QUEM -> {
                    if (s.t >= GIRO + PAROU) {
                        rodaVilao(server, s);
                    }
                }
                case RODA_VILAO -> {
                    if (s.t >= GIRO2 + PAROU2) {
                        s.passo(REVELA);
                        manda(server, s);
                    }
                }
                case REVELA -> {
                    boolean humano = s.quem >= 0 && s.gente.get(s.quem).id != null;
                    if (s.t >= (humano ? DECIDE : MOSTRA)) {
                        herois(server, s);
                    }
                }
                case HEROIS -> escolhem(server, s);
                case LUTA -> {
                    // the fight stopped with no winner (its arena went away)
                    if (s.t > 40 && s.gente.stream().noneMatch(g -> g.id != null && jogador(server, g) != null && X1.busy(jogador(server, g)))) {
                        s.passo(NA_SALA);
                        manda(server, s);
                    }
                }
                default -> {
                }
            }
        }
    }

    private static void escolhem(MinecraftServer server, Sala s) {
        boolean mudou = false, todos = true, fim = s.t >= ESCOLHE;
        for (Gente g : s.gente) {
            if (!g.pronto && (g.id == null && s.t >= g.escolheEm || fim)) {
                List<String> l = livres(s);
                if (g.alma.isEmpty()) {
                    g.alma = l.get(DADO.nextInt(l.size()));
                }
                g.pronto = mudou = true;
            }
            todos &= g.pronto;
        }
        if (mudou) {
            manda(server, s);
        }
        if (todos) {
            luta(server, s);
        }
    }

    // ---- the client

    public static void act(ServerPlayer p, int act, String a, int n) {
        Sala s = SALAS.get(p.getUUID());
        boolean ok = switch (act) {
            case SALA -> abre(p);
            case SAIR -> {
                sair(p, true);
                yield true;
            }
            case TAMANHO -> {
                boolean pode = minha(p) != null && n >= Math.max(MIN, s.jogadores() - 1) && n <= MAX;
                if (pode) {
                    s.herois = n;
                    s.completa();
                    manda(p.server, s);
                }
                yield pode;
            }
            case QUEBRA -> {
                if (minha(p) != null) {
                    s.quebra = n == 1;
                    manda(p.server, s);
                }
                yield minha(p) != null;
            }
            case QUERO -> {
                if (s != null && s.passo == NA_SALA) {
                    s.de(p.getUUID()).quer = n == 1;
                    manda(p.server, s);
                }
                yield s != null;
            }
            case CHAMAR -> chamar(p, a);
            case TIRAR -> tirar(p, a);
            case ACEITAR, RECUSAR -> {
                responde(p, act == ACEITAR);
                yield true;
            }
            case GIRAR -> girar(p);
            case FICA, OUTRO -> decide(p, act == FICA);
            case ALMA -> alma(p, a, n == 1);
            case PULA -> {
                X1.skip(p);
                yield true;
            }
            default -> true;
        };
        if (!ok) {
            manda(p);       // the screen goes back to how things stand here
        }
    }

    private static void convite(ServerPlayer p, String de) {
        CompoundTag tag = new CompoundTag();
        tag.putString("convite", de);
        tag.putInt("ticks", CONVITE);
        PacketDistributor.sendToPlayer(p, new ModPayloads.GauntletSync(tag));
    }

    private static void aviso(ServerPlayer p, String qual, String quem) {
        CompoundTag tag = new CompoundTag();
        tag.putString("aviso", qual);
        tag.putString("quem", quem);
        PacketDistributor.sendToPlayer(p, new ModPayloads.GauntletSync(tag));
    }

    private static void manda(MinecraftServer server, Sala s) {
        for (Gente g : s.gente) {
            ServerPlayer p = jogador(server, g);
            if (p != null) {
                manda(p);
            }
        }
    }

    private static void manda(ServerPlayer p) {
        Sala s = SALAS.get(p.getUUID());
        CompoundTag tag = new CompoundTag();
        tag.putInt("passo", s == null ? 0 : s.passo);
        if (s != null) {
            tag.putInt("t", s.t);
            tag.putInt("eu", s.gente.indexOf(s.de(p.getUUID())));
            tag.putInt("herois", s.herois);
            tag.putBoolean("quebra", s.quebra);
            tag.putInt("quem", s.quem);
            tag.putString("vilao", s.vilao);
            tag.putBoolean("trocou", s.trocou);
            tag.putFloat("giro", s.giro);
            tag.putBoolean("venceu", s.venceu);
            tag.putInt("tempo", s.tempo);
            tag.putInt("quedas", s.quedas);
            tag.putInt("partidas", s.partidas);
            ListTag gente = new ListTag();
            for (int i = 0; i < s.gente.size(); i++) {
                Gente g = s.gente.get(i);
                CompoundTag t = new CompoundTag();
                t.putString("nome", g.nome);
                t.putBoolean("bot", g.id == null);
                t.putBoolean("quer", g.quer);
                t.putFloat("fatia", g.fatia());
                t.putString("alma", g.alma);
                t.putBoolean("pronto", g.pronto);
                t.putInt("ko", i < s.kos.length ? s.kos[i] : 0);
                t.putInt("dano", i < s.dano.length ? s.dano[i] : 0);
                for (int k = 0; k < s.vaga.length; k++) {
                    if (s.vaga[k] == i) {
                        t.putInt("vaga", k);
                    }
                }
                gente.add(t);
            }
            tag.put("gente", gente);
            ListTag chamados = new ListTag();
            for (Map.Entry<UUID, Convite> e : CONVITES.entrySet()) {
                ServerPlayer q = p.server.getPlayerList().getPlayer(e.getKey());
                if (q != null && e.getValue().de.equals(s.gente.getFirst().id)) {
                    chamados.add(net.minecraft.nbt.StringTag.valueOf(q.getGameProfile().getName()));
                }
            }
            tag.put("chamados", chamados);
        }
        PacketDistributor.sendToPlayer(p, new ModPayloads.GauntletSync(tag));
    }

    // ---- /soul gauntlet

    // abrir, girar, sair: the same the screens do. lutar <vilao> [herois]: straight to the fight, as a hero; ver: only watching,
    // everyone a bot (what the balance is measured with); vilao: as the villain.
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("gauntlet")
                .then(Commands.literal("abrir").executes(c -> abre(c.getSource().getPlayerOrException()) ? 1 : 0))
                .then(Commands.literal("girar").executes(c -> girar(c.getSource().getPlayerOrException()) ? 1 : 0))
                .then(Commands.literal("sair").executes(c -> {
                    sair(c.getSource().getPlayerOrException(), true);
                    return 1;
                }))
                .then(Commands.literal("lutar").requires(s -> s.hasPermission(2)).then(vilao().then(quantos().executes(c -> direto(c, 0)))))
                .then(Commands.literal("ver").requires(s -> s.hasPermission(2)).then(vilao().then(quantos().executes(c -> direto(c, 1))
                        .then(Commands.argument("vezes", IntegerArgumentType.integer(1, 100)).executes(c -> {
                            vezes = IntegerArgumentType.getInteger(c, "vezes");
                            return direto(c, 1);
                        })))))
                .then(Commands.literal("vilao").requires(s -> s.hasPermission(2)).then(vilao().then(quantos().executes(c -> direto(c, 2)))));
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> vilao() {
        return Commands.argument("vilao", StringArgumentType.word()).suggests((c, b) -> {
            GauntletLuta.EV.keySet().stream().filter(s -> s.startsWith(b.getRemaining())).forEach(b::suggest);
            return b.buildFuture();
        });
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, Integer> quantos() {
        return Commands.argument("herois", IntegerArgumentType.integer(MIN, MAX));
    }

    private static int direto(com.mojang.brigadier.context.CommandContext<CommandSourceStack> c, int como)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        GauntletLuta.Ev ev = GauntletLuta.EV.get(StringArgumentType.getString(c, "vilao"));
        return ev != null && !SALAS.containsKey(p.getUUID()) && direto(p, ev, IntegerArgumentType.getInteger(c, "herois"), como) ? 1 : 0;
    }

    // Fights still to be watched one after the other, and the next one, once everyone is home.
    private static int vezes;
    private static Runnable depois;

    private static boolean direto(ServerPlayer p, GauntletLuta.Ev ev, int herois, int como) {
        int n = herois + (como == 1 ? 2 : 1);
        UUID[] ids = new UUID[n];
        String[] nomes = new String[n], almas = new String[n];
        java.util.Arrays.fill(nomes, "");
        List<String> l = new ArrayList<>(ev.herois());
        Collections.shuffle(l, DADO);
        for (int k = 0; k < n; k++) {
            almas[k] = k == n - 1 ? ev.vilao() : l.get(k % l.size());
        }
        int eu = como == 2 ? n - 1 : 0;
        if (como == 1) {
            almas[0] = "goku";
            for (int k = 1; k <= herois; k++) {
                almas[k] = l.get(k - 1);
            }
        }
        ids[eu] = p.getUUID();
        nomes[eu] = p.getGameProfile().getName();
        GauntletLuta regras = new GauntletLuta(ev, como == 1);
        return X1.gauntlet(p.server, ids, nomes, almas, true, regras, lado -> {
            BattlegroundsMod.LOGGER.info("[gauntlet] resultado {} {} com {}: {} em {} s, {} quedas, vida do vilao {}", ev.vilao(), lado == 1 ? "vilao" : "herois", herois,
                    String.join(" ", almas), regras.age / 20, regras.falls, X1.life(regras.m, regras.villain()));
            X1.over(p);
            if (como == 1 && --vezes > 0) {
                depois = () -> direto(p, ev, herois, como);
            }
        });
    }
}
