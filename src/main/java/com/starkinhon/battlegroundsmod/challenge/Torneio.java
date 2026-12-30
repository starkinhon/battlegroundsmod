// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.challenge;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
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
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The tournament (Stark 2026-12-29: "tem uma chave que vem aleatoria, vc escolhe o tamanho dela, e ai, cada personagem vai
// avançando junto com vc, ai vc ve se chega ate a final"), alone or with up to 3 friends in the same bracket. The server holds
// the bracket (Chave); the players' fights are X1s (X1.fight), each in its own arena, and the ones between two bots are decided
// when the players' are over, so nothing of a round leaks before it.
public final class Torneio {
    // What the screens send (ModPayloads.TorneioAct): SALA opens the picking (or goes back to it), ALMA = my soul, picked for good
    // when tamanho is 1, SORTEAR draws the bracket, LUTAR = ready for my fight, SEGUIR = the next round with every player out.
    public static final int SORTEAR = 0, LUTAR = 1, SEGUIR = 2, SAIR = 3, SALA = 4, ALMA = 5, CHAMAR = 6, ACEITAR = 7, RECUSAR = 8, TIRAR = 9;
    // How each player stands (ModPayloads.TorneioSync "passo"): their fight waiting for them, in it, out, all over, still picking,
    // and done with this round (or ready) while another player is not.
    public static final int CHAVE = 1, LUTA = 2, FORA = 3, FIM = 4, NA_SALA = 5, ESPERA = 6;
    // Whom the others are drawn from.
    public static final int TODAS = 0, DIVINAS = 1, SUBALMAS = 2;
    public static final int GENTE = 4;

    private static final int MENOR = 4, MAIOR = 32, CONVITE = 20 * 30;
    // a friend ready for the fight waits this long for the other one
    private static final int PRONTO = 20 * 45;
    // Kuririn's: the ring of the Torneio de Artes Marciais, always kept for the final.
    private static final String ARENA_FINAL = "kuririn";

    private static final Map<UUID, Copa> COPAS = new HashMap<>();
    private static final Map<UUID, Convite> CONVITES = new HashMap<>();
    private static final Random DADO = new Random();
    private static int serie;

    private Torneio() {
    }

    private record Convite(UUID de, long ate) {
    }

    private static final class Jog {
        final UUID id;
        final String nome;
        String alma = "";
        // in the picking: the soul is chosen; in the bracket: ready for the fight, since when
        boolean pronto;
        long prontoEm;
        boolean lutando, acabou, fora;
        // the X1 they are in is one against a friend
        boolean amigo;
        // rounds that were left when they fell
        int saiu;

        Jog(ServerPlayer p) {
            id = p.getUUID();
            nome = p.getGameProfile().getName();
        }
    }

    private static final float INTRUSO = 0.1f;
    // for the test scripts: "intruso" (always comes; with a name, that one; "rival" = against who opened it), "juntos" (two friends start against each other), "makima" (a bot Makima wins every fight up to the final)
    private static final String TESTE = System.getProperty("soulsdev.torneio", "");

    private static final class Copa {
        // the first one is whoever opened it
        final List<Jog> gente = new ArrayList<>();
        boolean quebra = true;
        int rounds = 2;
        Chave chave;
        int numero, fase;
        // one of the final bosses breaks in before the semifinals (vem): who, on which seat, and who was there
        boolean vem;
        String intruso = "", caiu = "";
        int casa;
        final Set<String> vistas = new HashSet<>();
        // where each fight with a player in it is
        final Map<Integer, String> arenas = new HashMap<>();
        // a fight ended in this tick: the round may be over
        boolean mexeu;

        Jog de(UUID id) {
            for (Jog j : gente) {
                if (j.id.equals(id)) {
                    return j;
                }
            }
            return null;
        }

        Jog com(String alma) {
            for (Jog j : gente) {
                if (j.alma.equals(alma)) {
                    return j;
                }
            }
            return null;
        }

        int lugar(Jog j) {
            return chave.onde(fase, j.alma);
        }

        String rival(Jog j) {
            return chave.alma(fase, lugar(j) ^ 1);
        }

        boolean dono(Jog j) {
            return gente.getFirst() == j;
        }

        // Past the final, not only the final won: the last round has to go on too, or the screens never get the champion.
        boolean fim() {
            return chave != null && fase == chave.rodadas();
        }

        // Somebody still has fights to play.
        boolean vivos() {
            return gente.stream().anyMatch(j -> !j.fora);
        }

        int passo(Jog j) {
            return chave == null ? NA_SALA : fim() ? FIM : j.lutando ? LUTA : j.acabou || j.pronto ? ESPERA : j.fora ? FORA : CHAVE;
        }

        String resumo() {
            if (chave == null) {
                return "sala de " + gente.stream().map(j -> j.nome + " (" + j.alma + (j.pronto ? ", pronto)" : ")")).toList();
            }
            StringBuilder b = new StringBuilder("fase " + fase + ":");
            for (int i = 0; i < 1 << chave.rodadas() - fase; i++) {
                b.append(' ').append(chave.alma(fase, i));
            }
            b.append(" |");
            gente.forEach(j -> b.append(' ').append(j.nome).append(" passo ").append(passo(j)).append(chave == null || j.fora || fim() ? "" : " em " + arenas.get(lugar(j) / 2)));
            return b.toString();
        }
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(Torneio::tick);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) {
                CONVITES.remove(p.getUUID());
                sair(p, false);
            }
        });
    }

    public static void resetStatics() {
        COPAS.clear();
        CONVITES.clear();
    }

    private static ServerPlayer jogador(MinecraftServer s, Jog j) {
        return s.getPlayerList().getPlayer(j.id);
    }

    // ---- before the bracket: who plays, with which soul

    private static Copa sala(ServerPlayer p) {
        Copa c = COPAS.get(p.getUUID());
        if (c == null) {
            if (X1.busy(p)) {
                return null;
            }
            c = new Copa();
            c.gente.add(new Jog(p));
            COPAS.put(p.getUUID(), c);
        } else if (c.chave != null) {
            // another tournament with the same people: only whoever opened it, and only once nobody has a fight left
            if (!c.dono(c.de(p.getUUID())) || !c.fim() && c.vivos()) {
                return null;
            }
            c.chave = null;
            c.arenas.clear();
            c.gente.forEach(j -> j.pronto = j.lutando = j.acabou = j.fora = false);
        }
        return c;
    }

    private static boolean abre(ServerPlayer p) {
        Copa c = sala(p);
        if (c != null) {
            manda(p.server, c);
        }
        return c != null;
    }

    private static boolean alma(ServerPlayer p, String alma, boolean pronto) {
        Copa c = COPAS.get(p.getUUID());
        if (c == null || c.chave != null || !X1.souls().contains(alma)) {
            return false;
        }
        Jog j = c.de(p.getUUID()), outro = c.com(alma);
        if (outro != null && outro != j) {
            return false;       // no soul twice in a bracket
        }
        j.alma = alma;
        j.pronto = pronto;
        manda(p.server, c);
        return true;
    }

    private static boolean livre(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && !X1.busy(p) && !COPAS.containsKey(p.getUUID()) && !ChallengeArenas.inFight(p)
                && !ChallengeArenas.isArena(p.level().dimension());
    }

    private static boolean chamar(ServerPlayer p, String nome) {
        Copa c = sala(p);
        ServerPlayer q = p.server.getPlayerList().getPlayerByName(nome);
        if (c == null || q == null || q == p || !c.dono(c.de(p.getUUID())) || c.gente.size() >= GENTE) {
            return false;
        }
        if (!livre(q) || CONVITES.containsKey(q.getUUID())) {
            aviso(p, "ocupado", nome);
            return true;
        }
        CONVITES.put(q.getUUID(), new Convite(p.getUUID(), p.server.getTickCount() + CONVITE));
        convite(q, p.getGameProfile().getName());
        aviso(p, "enviado", nome);
        return true;
    }

    private static void responde(ServerPlayer q, boolean sim) {
        Convite v = CONVITES.remove(q.getUUID());
        if (v == null) {
            return;
        }
        convite(q, "");
        ServerPlayer p = q.server.getPlayerList().getPlayer(v.de);
        Copa c = COPAS.get(v.de);
        String nome = q.getGameProfile().getName();
        if (!sim) {
            if (p != null) {
                aviso(p, "recusou", nome);
            }
        } else if (p == null || c == null || c.chave != null || c.gente.size() >= GENTE || !livre(q)) {
            aviso(q, "acabou", p == null ? "" : p.getGameProfile().getName());
        } else {
            Jog j = new Jog(q);
            c.gente.add(j);
            COPAS.put(q.getUUID(), c);
            aviso(p, "entrou", nome);
            manda(q.server, c);
        }
    }

    private static boolean tirar(ServerPlayer p, String nome) {
        Copa c = COPAS.get(p.getUUID());
        if (c == null || c.chave != null || !c.dono(c.de(p.getUUID()))) {
            return false;
        }
        for (Jog j : List.copyOf(c.gente)) {
            if (j.nome.equals(nome) && !c.dono(j)) {
                c.gente.remove(j);
                COPAS.remove(j.id);
                ServerPlayer q = jogador(p.server, j);
                if (q != null) {
                    X1.quit(q);
                    manda(q);
                }
            }
        }
        manda(p.server, c);
        return true;
    }

    // ---- the bracket

    // The souls the others come from.
    public static List<String> almas(int filtro) {
        List<String> l = X1.souls();
        l.removeIf(id -> filtro != TODAS && Powers.divine().contains(X1.powerOf(id)) != (filtro == DIVINAS));
        return l;
    }

    private static boolean sortear(ServerPlayer p, String alma, int tamanho, int filtro, boolean quebra, int rounds) {
        Copa c = sala(p);
        if (c == null || tamanho < MENOR || tamanho > MAIOR || Integer.bitCount(tamanho) != 1 || !X1.souls().contains(alma)) {
            return false;
        }
        Jog eu = c.de(p.getUUID()), dela = c.com(alma);
        if (!c.dono(eu) || dela != null && dela != eu || c.gente.stream().anyMatch(j -> j != eu && !j.pronto)) {
            return false;
        }
        eu.alma = alma;
        Chave chave = Chave.sorteia(c.gente.stream().map(j -> j.alma).toList(), almas(filtro), tamanho, DADO);
        for (int k = 0; k < 500 && chave != null && TESTE.contains("juntos") && c.gente.size() > 1
                && chave.onde(0, c.gente.get(1).alma) != (chave.onde(0, alma) ^ 1); k++) {
            chave = Chave.sorteia(c.gente.stream().map(j -> j.alma).toList(), almas(filtro), tamanho, DADO);
        }
        for (int k = 0; k < 500 && chave != null && TESTE.contains("makima") && !alma.equals(Chave.MAKIMA)
                && (chave.onde(0, Chave.MAKIMA) < 0 || chave.onde(0, Chave.MAKIMA) * 2 / tamanho == chave.onde(0, alma) * 2 / tamanho); k++) {
            chave = Chave.sorteia(c.gente.stream().map(j -> j.alma).toList(), almas(filtro), tamanho, DADO);
        }
        if (chave == null) {
            return false;
        }
        c.chave = chave;
        c.quebra = quebra;
        c.rounds = Math.clamp(rounds, 1, 2);
        c.numero = ++serie;
        // a small chance, and never among SubAlmas only (Stark 2026-12-29)
        c.vem = tamanho >= 8 && filtro != SUBALMAS && (DADO.nextFloat() < INTRUSO || TESTE.contains("intruso"));
        c.intruso = c.caiu = "";
        c.fase = 0;
        c.vistas.clear();
        c.gente.forEach(j -> j.pronto = j.lutando = j.acabou = j.fora = false);
        arenas(c);
        BattlegroundsMod.LOGGER.info("[torneio] {} ({}) numa chave de {}", p.getGameProfile().getName(), alma, tamanho);
        manda(p.server, c);
        return true;
    }

    // Where the players' next fights are: never the same twice, and the final always on the tournament's own ring.
    private static void arenas(Copa c) {
        c.arenas.clear();
        for (Jog j : c.gente) {
            if (!j.fora) {
                c.arenas.computeIfAbsent(c.lugar(j) / 2, k -> c.fase == c.chave.rodadas() - 1 ? ARENA_FINAL : arena(c));
            }
        }
    }

    private static String arena(Copa c) {
        List<String> l = X1.arenas(1);
        l.remove(ARENA_FINAL);
        List<String> novas = new ArrayList<>(l);
        novas.removeAll(c.vistas);
        List<String> livres = new ArrayList<>(novas);
        livres.removeIf(ChallengeArenas::arenaTaken);
        List<String> de = !livres.isEmpty() ? livres : !novas.isEmpty() ? novas : l;
        String a = de.get(DADO.nextInt(de.size()));
        c.vistas.add(a);
        return a;
    }

    private static boolean lutar(ServerPlayer p) {
        Copa c = COPAS.get(p.getUUID());
        Jog j = c == null ? null : c.de(p.getUUID());
        if (j == null || c.passo(j) != CHAVE) {
            return false;
        }
        Jog outro = c.com(c.rival(j));
        j.pronto = true;
        j.prontoEm = p.server.getTickCount();
        if (outro == null || outro.pronto) {
            return comeca(p.server, c, j, outro);
        }
        manda(p.server, c);
        return true;
    }

    private static boolean comeca(MinecraftServer s, Copa c, Jog a, Jog b) {
        int k = c.lugar(a) / 2, fase = c.fase, numero = c.numero;
        // two friends: the one on the left of the bracket is P1
        Jog um = b != null && c.lugar(b) < c.lugar(a) ? b : a, dois = um == a ? b : a;
        ServerPlayer p = jogador(s, um), q = dois == null ? null : jogador(s, dois);
        // somebody else took that arena meanwhile: any free one then
        String onde = ChallengeArenas.arenaTaken(c.arenas.get(k)) ? "" : c.arenas.get(k);
        a.pronto = false;
        a.lutando = true;
        a.amigo = b != null;
        if (b != null) {
            b.pronto = false;
            b.lutando = b.amigo = true;
        }
        int lado1 = c.lugar(um) % 2;
        boolean foi = p != null && (dois == null || q != null) && X1.fight(p, um.alma, q, c.rival(um), onde, c.quebra, c.rounds, c.chave.venceu(fase, Chave.MAKIMA), lado -> {
            if (c.numero == numero && c.fase == fase && c.chave != null && !c.chave.decidida(fase, k)) {
                acabou(c, k, lado == 0 ? lado1 : 1 - lado1);
            }
        });
        if (!foi) {
            a.lutando = false;
            if (b != null) {
                b.lutando = false;
            }
            for (ServerPlayer x : new ServerPlayer[] {p, q}) {
                if (x != null) {
                    x.displayClientMessage(Component.translatable("message.soulsbattlegrounds.x1.voce_ocupado"), true);
                }
            }
        }
        manda(s, c);
        return foi;
    }

    // A fight with a player in it has a winner; the tick after goes on from there, with the X1 done.
    private static void acabou(Copa c, int k, int lado) {
        for (Jog j : c.gente) {
            int l = j.fora ? -1 : c.lugar(j);
            if (l >= 0 && l / 2 == k) {
                j.lutando = j.pronto = false;
                j.acabou = true;
                if (l % 2 != lado) {
                    j.fora = true;
                    j.saiu = c.chave.rodadas() - c.fase;
                }
            }
        }
        c.chave.vence(c.fase, k, lado);
        c.mexeu = true;
    }

    private static void segue(MinecraftServer s, Copa c) {
        c.mexeu = false;
        if (c.chave != null && !c.fim() && c.gente.stream().allMatch(j -> j.fora || j.acabou)) {
            resto(c);
        }
        for (Jog j : c.gente) {
            ServerPlayer p = jogador(s, j);
            // the next fight only follows the last one in the same X1 when both are against a bot
            if (p != null && X1.busy(p) && !j.lutando && c.chave != null && !c.fim() && (j.amigo || !j.fora && c.com(c.rival(j)) != null)) {
                X1.over(p);
                j.amigo = false;
            }
        }
        manda(s, c);
    }

    // Every fight of this round nobody plays, and on to the next round.
    private static void resto(Copa c) {
        for (int j = 0; j < c.chave.lutas(c.fase); j++) {
            int dela = TESTE.contains("makima") ? c.chave.onde(c.fase, Chave.MAKIMA) : -1;
            if (dela >= 0 && dela / 2 == j && !c.chave.decidida(c.fase, j)) {
                c.chave.vence(c.fase, j, dela % 2);
            }
            if (!c.chave.decidida(c.fase, j)) {
                c.chave.decide(c.fase, j, DADO);
            }
        }
        c.fase++;
        c.gente.forEach(j -> j.acabou = j.pronto = false);
        if (c.fim()) {
            BattlegroundsMod.LOGGER.info("[torneio] campeao: {}", c.chave.campeao());
        } else {
            if (c.vem && c.chave.rodadas() - c.fase == 2) {
                invade(c);
            }
            arenas(c);
        }
    }

    // The intruder takes the seat of a bot, never a player's.
    private static void invade(Copa c) {
        c.vem = false;
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (c.com(c.chave.alma(c.fase, i)) == null) {
                l.add(i);
            }
        }
        if (l.isEmpty()) {
            return;
        }
        c.casa = l.get(DADO.nextInt(l.size()));
        int eu = c.gente.getFirst().fora ? -1 : c.lugar(c.gente.getFirst()) ^ 1;
        if (TESTE.contains("rival") && l.contains(eu)) {
            c.casa = eu;
        }
        c.caiu = c.chave.alma(c.fase, c.casa);
        c.intruso = X1.INTRUDERS.get(DADO.nextInt(X1.INTRUDERS.size()));
        for (String s : X1.INTRUDERS) {
            if (TESTE.contains(s)) {
                c.intruso = s;
            }
        }
        c.chave.derruba(c.fase, c.casa, c.intruso);
        BattlegroundsMod.LOGGER.info("[torneio] intruso: {} no lugar de {}", c.intruso, c.caiu);
    }

    // Nobody who plays is left, and they stay to see who wins: one round at a time (fase = the one on their screen).
    private static boolean seguir(ServerPlayer p, int fase) {
        Copa c = COPAS.get(p.getUUID());
        if (c == null || c.chave == null || c.fim() || c.vivos()) {
            return false;
        }
        if (fase == c.fase) {
            resto(c);
            manda(p.server, c);
        }
        return true;
    }

    // Out of the tournament. A bot goes on with that soul; the fight they were in is lost.
    public static void sair(ServerPlayer p, boolean x1) {
        Copa c = COPAS.remove(p.getUUID());
        if (c == null) {
            return;
        }
        Jog j = c.de(p.getUUID());
        boolean dono = c.dono(j);
        if (c.chave != null && j.lutando) {
            int l = c.lugar(j);
            acabou(c, l / 2, 1 - l % 2);
        }
        c.gente.remove(j);
        if (x1) {
            X1.quit(p);
        }
        manda(p);
        if (c.chave == null && dono) {
            for (Jog o : c.gente) {
                COPAS.remove(o.id);
                ServerPlayer q = jogador(p.server, o);
                if (q != null) {
                    X1.quit(q);
                    aviso(q, "acabou", j.nome);
                    manda(q);
                }
            }
        } else if (!c.gente.isEmpty()) {
            c.mexeu = true;
        }
    }

    // The X1 was given up from the pause menu: in the tournament that is leaving it.
    public static boolean desiste(ServerPlayer p) {
        if (!COPAS.containsKey(p.getUUID())) {
            return false;
        }
        sair(p, true);
        return true;
    }

    private static void tick(ServerTickEvent.Post e) {
        MinecraftServer s = e.getServer();
        long agora = s.getTickCount();
        if (!CONVITES.isEmpty()) {
            CONVITES.entrySet().removeIf(v -> {
                if (agora < v.getValue().ate) {
                    return false;
                }
                ServerPlayer q = s.getPlayerList().getPlayer(v.getKey()), p = s.getPlayerList().getPlayer(v.getValue().de);
                if (q != null) {
                    convite(q, "");
                    if (p != null) {
                        aviso(p, "passou", q.getGameProfile().getName());
                    }
                }
                return true;
            });
        }
        if (COPAS.isEmpty()) {
            return;
        }
        for (Copa c : new HashSet<>(COPAS.values())) {
            if (c.mexeu) {
                segue(s, c);
            }
            if (c.chave == null) {
                continue;
            }
            for (Jog j : List.copyOf(c.gente)) {
                ServerPlayer p = jogador(s, j);
                Jog outro = j.fora || c.fim() ? null : c.com(c.rival(j));
                if (p == null) {
                    continue;
                }
                if (j.lutando && !X1.busy(p)) {
                    // the fight stopped with no winner: with a friend it is fought again, with a bot the tournament goes with it
                    if (outro == null) {
                        sair(p, false);
                    } else {
                        j.lutando = outro.lutando = false;
                        c.mexeu = true;
                    }
                } else if (j.pronto && (outro == null || agora - j.prontoEm > PRONTO && !outro.lutando) && !X1.busy(p)) {
                    // the friend left, or takes too long
                    j.pronto = false;
                    if (outro == null || jogador(s, outro) != null && !X1.busy(jogador(s, outro))) {
                        comeca(s, c, j, outro);
                    }
                }
            }
        }
    }

    // ---- the client

    public static void act(ServerPlayer p, int act, String alma, int tamanho, int filtro, boolean quebra, int rounds) {
        boolean ok = switch (act) {
            case SORTEAR -> sortear(p, alma, tamanho, filtro, quebra, rounds);
            case LUTAR -> lutar(p);
            case SEGUIR -> seguir(p, tamanho);
            case SALA -> abre(p);
            case ALMA -> alma(p, alma, tamanho == 1);
            case CHAMAR -> chamar(p, alma);
            case TIRAR -> tirar(p, alma);
            case ACEITAR, RECUSAR -> {
                responde(p, act == ACEITAR);
                yield true;
            }
            case SAIR -> {
                sair(p, true);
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
        PacketDistributor.sendToPlayer(p, new ModPayloads.TorneioSync(tag));
    }

    private static void aviso(ServerPlayer p, String qual, String quem) {
        CompoundTag tag = new CompoundTag();
        tag.putString("aviso", qual);
        tag.putString("quem", quem);
        PacketDistributor.sendToPlayer(p, new ModPayloads.TorneioSync(tag));
    }

    private static void manda(MinecraftServer s, Copa c) {
        BattlegroundsMod.LOGGER.info("[torneio] {}", c.resumo());
        for (Jog j : c.gente) {
            ServerPlayer p = jogador(s, j);
            if (p != null) {
                manda(p);
            }
        }
    }

    private static void manda(ServerPlayer p) {
        Copa c = COPAS.get(p.getUUID());
        CompoundTag tag = new CompoundTag();
        Jog eu = c == null ? null : c.de(p.getUUID());
        tag.putInt("passo", c == null ? 0 : c.passo(eu));
        if (c == null) {
            BattlegroundsMod.LOGGER.info("[torneio] {} fora", p.getGameProfile().getName());
        } else {
            tag.putInt("eu", c.gente.indexOf(eu));
            ListTag gente = new ListTag();
            for (Jog j : c.gente) {
                CompoundTag t = new CompoundTag();
                t.putString("nome", j.nome);
                t.putString("alma", j.alma);
                t.putBoolean("pronto", j.pronto);
                t.putBoolean("fora", j.fora);
                t.putBoolean("acabou", j.acabou);
                t.putInt("saiu", j.saiu);
                gente.add(t);
            }
            tag.put("gente", gente);
        }
        if (c != null && c.chave != null) {
            tag.putInt("numero", c.numero);
            tag.putInt("fase", c.fase);
            tag.putString("arena", eu.fora || c.fim() ? "" : c.arenas.getOrDefault(c.lugar(eu) / 2, ""));
            tag.putBoolean("quebra", c.quebra);
            tag.putInt("rounds", c.rounds);
            tag.putString("intruso", c.intruso);
            tag.putString("caiu", c.caiu);
            tag.putInt("casa", c.casa);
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
                                TODAS, true, 2) ? 1 : 0))))
                .then(Commands.literal("lutar").executes(c -> lutar(c.getSource().getPlayerOrException()) ? 1 : 0))
                .then(Commands.literal("seguir").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    Copa t = COPAS.get(p.getUUID());
                    return t != null && seguir(p, t.fase) ? 1 : 0;
                }))
                .then(Commands.literal("sair").executes(c -> {
                    sair(c.getSource().getPlayerOrException(), true);
                    return 1;
                }));
    }
}
