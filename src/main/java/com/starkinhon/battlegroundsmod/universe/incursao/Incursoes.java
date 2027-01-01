// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.boss.BossFalas;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.boss.WorldBossLeash;
import com.starkinhon.battlegroundsmod.challenge.ArenaParty;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.universe.DbQuests;
import com.starkinhon.battlegroundsmod.universe.GuidedPath;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The story's incursions other than Namek's (Stark, 2026-12-31: "quero as incursoes no mesmo estilo dessa primeira"): the sky cracks over a
// real place, somebody of another world comes through and the fight turns into something else. What is the same in all of them is here:
// - The group of the Livro dos Desafios (up to 4) sees the same cutscene, each with his own character; skipped only when all vote.
// - Who falls watches until the end; all fallen = try again. It counts for whoever is at that point of the story, the others help.
// - Nobody from outside touches the fight, and every block it changed comes back (Conserto).
// One at a time in each place; each chapter (Capitulo) has its own fight.
public final class Incursoes {
    public enum Fase {
        NADA, CENA, LUTA, FIM
    }

    public static final List<Capitulo> TODAS = List.of(new MedoTemNome(), new UltimaEstacao(), new SinalNoCeu(), new CemPontos(), new FreezaSobreFolha(), new CincoDias(), new DoisReis(), new PonteNaNevoa(), new ChuvaQueEnxerga(), new OrgulhoDoPrincipe());

    private static final double ENTRA = 60, TURMA = 90;
    private static final int FIM_TICKS = 150;
    private static final String MODO = "souls_incursoes_modo", LONGE_TAG = "souls_incursoes_longe", FEITA = "souls_incursoes_feitas", DE_ONDE = "souls_incursoes_de_onde";

    // Until Stark has seen them they only start with /soul incursao <nome>; /soul incursao natural turns the story's own start on.
    private static boolean natural;

    static final class Membro {
        boolean conta, caiu, pulou, avisado;
        Runnable solta;
    }

    // Who fights: lado 0 with the players, 1 and 2 against them (and against each other).
    public static final class Lutador {
        final String nome;
        final SoulBoss b;
        int lado;
        // held for the story: neither hits nor is hit
        boolean parado;
        // how much of his attention the players get when there is an ally to hit too
        double nosJogadores = .65;
        boolean foi;
        long troca, some;
        ServerBossEvent barra;

        Lutador(String nome, SoulBoss b, int lado) {
            this.nome = nome;
            this.b = b;
            this.lado = lado;
        }
    }

    public static final class Sessao {
        final Capitulo cap;
        final ServerLevel level;
        final Palco palco;
        final Map<UUID, Membro> gente = new LinkedHashMap<>();
        final Map<String, Lutador> lutadores = new LinkedHashMap<>();
        // the small ones that come along with them
        final List<Mob> bando = new ArrayList<>();
        final Set<Entity> levados = new LinkedHashSet<>();
        // who only stands by: a teacher of the mod, not a fighter
        final Map<String, Entity> figurantes = new LinkedHashMap<>();
        final Map<String, Double> conta = new HashMap<>();
        Fase fase = Fase.CENA;
        int parte, tier, maior;
        long cena, desde;
        double medidor;
        ServerBossEvent barra;

        Sessao(Capitulo cap, ServerLevel level, Palco palco) {
            this.cap = cap;
            this.level = level;
            this.palco = palco;
        }

        // ---- for the chapters

        double vida() {
            return Tiers.playerHealth(tier);
        }

        double porGente(double cada) {
            return 1 + cada * (maior - 1);
        }

        long agora() {
            return level.getGameTime();
        }

        boolean dentro(BlockPos p) {
            return Math.abs(p.getX() - palco.o.getX()) <= cap.raio() && Math.abs(p.getZ() - palco.o.getZ()) <= cap.raio();
        }

        Lutador nasce(String nome, EntityType<? extends SoulBoss> tipo, Vec3 at, String ficha, double vida, int lado) {
            SoulBoss b = tipo.create(level);
            b.moveTo(at.x, at.y, at.z, 0, 0);
            level.addFreshEntity(b);
            b.missionFight(ficha, tier, vida);
            b.introFloor = lado == 0 ? .25f : .02f;
            WorldBossLeash.watch(b);
            Lutador l = new Lutador(nome, b, lado);
            lutadores.put(nome, l);
            return l;
        }

        // Shown at the top for the whole group.
        void comBarra(Lutador l, BossEvent.BossBarColor cor) {
            l.barra = new ServerBossEvent(l.b.getType().getDescription(), cor, BossEvent.BossBarOverlay.PROGRESS);
        }

        void medidor(String chave, BossEvent.BossBarColor cor) {
            if (barra != null) {
                barra.removeAllPlayers();
            }
            barra = chave == null ? null : new ServerBossEvent(Component.translatable(texto(chave)), cor, BossEvent.BossBarOverlay.NOTCHED_10);
            medidor = 0;
        }

        // A small enemy of the mod, with so much life, that only goes for the group.
        Mob capanga(EntityType<? extends Mob> tipo, Vec3 at, double vida) {
            Mob b = tipo.create(level);
            b.moveTo(at.x, at.y, at.z, level.random.nextFloat() * 360, 0);
            var v = b.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
            if (v != null) {
                v.setBaseValue(vida);
            }
            b.setHealth((float) vida);
            b.setPersistenceRequired();
            level.addFreshEntity(b);
            bando.add(b);
            return b;
        }

        Entity figura(String nome, EntityType<? extends Mob> tipo, Vec3 at, Vec3 olha) {
            Mob b = tipo.create(level);
            float yaw = (float) Math.toDegrees(Math.atan2(olha.z - at.z, olha.x - at.x)) - 90;
            b.moveTo(at.x, at.y, at.z, yaw, 0);
            b.yBodyRot = b.yHeadRot = yaw;
            b.setNoAi(true);
            b.setInvulnerable(true);
            b.setPersistenceRequired();
            level.addFreshEntity(b);
            figurantes.put(nome, b);
            return b;
        }

        void falaDe(String nome, String chave, int cor) {
            if (figurantes.get(nome) instanceof LivingEntity e) {
                BossFalas.line(e, texto(chave), new int[] {cor, 0xFFFFFF});
            }
        }

        Lutador l(String nome) {
            return lutadores.get(nome);
        }

        String texto(String chave) {
            return "incursao.soulsbattlegrounds." + cap.id + "." + chave;
        }

        void parte(int nova) {
            parte = nova;
            desde = agora();
            muda(this);
        }

        // Out of the fight for a while (the story): lets go of what he was doing and stands.
        void para(Lutador l, int ticks) {
            PowerLogic.interrupt(l.b);
            Freeze.freeAll(l.b);
            l.parado = true;
            l.b.introHold = true;
            l.b.missionTarget(null);
            Intangible.shield(l.b, ticks);
        }

        void volta(Lutador l) {
            l.parado = false;
            l.b.introHold = false;
            l.b.introFace = null;
            l.troca = 0;
        }

        // Another fighter in the same body: more life, another side, other moves.
        void refaz(Lutador l, String ficha, double vida, int lado) {
            l.lado = lado;
            l.b.introFloor = lado == 0 ? .25f : .02f;
            l.b.missionFight(ficha, tier, vida);
            l.b.setHealth(l.b.getMaxHealth());
            volta(l);
        }

        // Gone at once: it was never there.
        void tira(Lutador l) {
            if (l.barra != null) {
                l.barra.removeAllPlayers();
            }
            lutadores.remove(l.nome);
            PowerLogic.interrupt(l.b);
            l.b.discard();
        }

        void fala(Lutador l, String chave) {
            BossFalas.line(l.b, texto(chave), BossFalas.colors(l.b.powerData().power));
        }

        // Back through the crack, without dying.
        void recua(Lutador l) {
            if (l.foi) {
                return;
            }
            int ticks = 90;
            l.foi = true;
            para(l, ticks + 20);
            if (l.barra != null) {
                l.barra.removeAllPlayers();
                l.barra = null;
            }
            Vec3 de = l.b.position(), ate = cap.rasgo(palco);
            l.b.setNoGravity(true);
            Freeze.holdDriven(l.b, ticks, age -> {
                double u = Math.max(0, Math.min(1, (age - 20) / 62.0)), k = u * u;
                return new Vec3(de.x + (ate.x - de.x) * k, de.y + Math.min(age, 20) * .09 + (ate.y - de.y) * k, de.z + (ate.z - de.z) * k);
            }, 0);
            l.some = agora() + 84;
        }

        List<ServerPlayer> todos() {
            List<ServerPlayer> out = new ArrayList<>();
            for (UUID id : gente.keySet()) {
                ServerPlayer p = level.getServer().getPlayerList().getPlayer(id);
                if (p != null && p.level() == level) {
                    out.add(p);
                }
            }
            return out;
        }

        List<ServerPlayer> dePe() {
            List<ServerPlayer> out = todos();
            out.removeIf(p -> gente.get(p.getUUID()).caiu || !p.isAlive() || p.isSpectator());
            return out;
        }

        ServerPlayer maisPerto(Entity de) {
            ServerPlayer best = null;
            for (ServerPlayer p : dePe()) {
                if (best == null || p.distanceToSqr(de) < best.distanceToSqr(de)) {
                    best = p;
                }
            }
            return best;
        }

        void titulo(String chave, int cor) {
            for (ServerPlayer p : todos()) {
                mostra(p, texto(chave), cor, 50);
            }
        }

        void venceu() {
            if (fase != Fase.LUTA) {
                return;
            }
            fase = Fase.FIM;
            desde = agora();
            if (barra != null) {
                barra.removeAllPlayers();
            }
            for (Lutador l : lutadores.values()) {
                if (l.barra != null) {
                    l.barra.removeAllPlayers();
                }
                if (!l.foi) {
                    para(l, FIM_TICKS);
                }
            }
            for (ServerPlayer p : todos()) {
                if (gente.get(p.getUUID()).conta) {
                    marca(p, cap.id);
                }
            }
            titulo("venceu", 0xFFD84A);
            muda(this);
        }
    }

    private static final List<Sessao> SESSOES = new ArrayList<>();
    // the command's: who is waiting for which place to be built
    private static final Map<UUID, Espera> ESPERA = new HashMap<>();

    private record Espera(Capitulo cap, BlockPos onde, long ate) {
    }

    private Incursoes() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(Incursoes::onTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, LivingDeathEvent.class, Incursoes::onDeath);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) {
                sai(p, false);
                ESPERA.remove(p.getUUID());
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) {
                volta(p, null);                     // the game closed while he watched
                manda(p);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) {
                Sessao s = de(p);
                if (s != null && p.level() != s.level) {
                    sai(p, true);
                }
                manda(p);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.Clone e) -> {
            if (e.getOriginal().getPersistentData().contains(FEITA)) {
                e.getEntity().getPersistentData().put(FEITA, e.getOriginal().getPersistentData().getCompound(FEITA));
            }
        });
        NeoForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> trava(e, e.getPos()));
        NeoForge.EVENT_BUS.addListener((BlockEvent.EntityPlaceEvent e) -> trava(e, e.getPos()));
        // nobody walks by under the street while it lasts
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> {
            if (!SESSOES.isEmpty() && e.getLevel() instanceof ServerLevel level && e.getEntity().getType() == com.starkinhon.battlegroundsmod.ModEntities.PEDESTRE.get()
                    && gravando(level, e.getEntity().blockPosition())) {
                e.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((FinalizeSpawnEvent e) -> {
            if (!SESSOES.isEmpty() && e.getEntity() instanceof Enemy && solto(e.getSpawnType()) && cerca(e.getLevel().getLevel(), e.getX(), e.getZ())) {
                e.setSpawnCancelled(true);
                e.setCanceled(true);
            }
        });
    }

    // Nobody mines or builds there meanwhile: what they took or placed would double when the ground is put back.
    private static void trava(BlockEvent e, BlockPos pos) {
        if (e.getLevel() instanceof ServerLevel level && gravando(level, pos)) {
            ((ICancellableEvent) e).setCanceled(true);
        }
    }

    public static void resetStatics() {
        SESSOES.clear();
        RESTOS.clear();
        ESPERA.clear();
        natural = false;
    }

    // Just over: what was in the air still lands there, and has to go too.
    private record Resto(ServerLevel level, BlockPos o, int raio, long ate) {
    }

    private static final List<Resto> RESTOS = new ArrayList<>();

    static boolean vazia() {
        return SESSOES.isEmpty() && RESTOS.isEmpty();
    }

    // A change here belongs to a fight, or to one that has just ended.
    static boolean anota(ServerLevel level, BlockPos pos) {
        if (gravando(level, pos)) {
            return true;
        }
        for (Resto r : RESTOS) {
            if (r.level == level && Math.abs(pos.getX() - r.o.getX()) <= r.raio && Math.abs(pos.getZ() - r.o.getZ()) <= r.raio) {
                return true;
            }
        }
        return false;
    }

    // The chapter itself is changing what it holds (the ship leaving, the bridge falling).
    private static boolean mexendo;

    static void mexe(Runnable r) {
        mexendo = true;
        try {
            r.run();
        } finally {
            mexendo = false;
        }
    }

    // Before any block of a level changes: a technique does not take the floor of a fight that needs it.
    public static boolean firme(net.minecraft.world.level.Level level, BlockPos pos) {
        if (mexendo || SESSOES.isEmpty() || level.isClientSide()) {
            return false;
        }
        for (Sessao s : SESSOES) {
            if (s.level == level && s.fase == Fase.LUTA && s.dentro(pos) && s.cap.firme(s, pos)) {
                return !level.getBlockState(pos).isAir();
            }
        }
        return false;
    }

    // A fight is using this block now.
    static boolean gravando(ServerLevel level, BlockPos pos) {
        for (Sessao s : SESSOES) {
            if (s.level == level && s.dentro(pos)) {
                return true;
            }
        }
        return false;
    }

    // How far past the ground of the fight the beasts are kept away: the longest of their shots.
    private static final int CERCA = 24;

    private static boolean cerca(ServerLevel level, double x, double z) {
        for (Sessao s : SESSOES) {
            int r = s.cap.raio() + CERCA;
            if (s.level == level && Math.abs(x - s.palco.o.getX()) <= r && Math.abs(z - s.palco.o.getZ()) <= r) {
                return true;
            }
        }
        return false;
    }

    // Comes by itself (the world's own spawns and the mod's, which are EVENT), not called by a player, a power or a command.
    public static boolean solto(MobSpawnType tipo) {
        return tipo == MobSpawnType.NATURAL || tipo == MobSpawnType.EVENT || tipo == MobSpawnType.CHUNK_GENERATION
                || tipo == MobSpawnType.SPAWNER || tipo == MobSpawnType.PATROL || tipo == MobSpawnType.REINFORCEMENT || tipo == MobSpawnType.JOCKEY;
    }

    // The place's own beasts that walked in from outside: they go, so nobody of the group is attacked by who is not in the story.
    // Whoever a mission put there (it stays in the world for good) is left alone. todos: whoever called them too (the scene: their shots would burst on the bodies of the group).
    public static void enxota(ServerLevel level, AABB onde, boolean todos, java.util.function.Predicate<Entity> daqui) {
        for (Mob mob : level.getEntitiesOfClass(Mob.class, onde, e -> e instanceof Enemy && (todos || solto(e.getSpawnType())) && !e.hasCustomName() && !e.isPersistenceRequired()
                && !daqui.test(e) && ArenaParty.controller(e) == e)) {
            mob.discard();
        }
    }

    private static Sessao de(Entity e) {
        for (Sessao s : SESSOES) {
            if (s.gente.containsKey(e.getUUID())) {
                return s;
            }
        }
        return null;
    }

    public static boolean dentro(Entity e) {
        return de(e) != null;
    }

    public static boolean feita(ServerPlayer p, String cap) {
        return p.getPersistentData().getCompound(FEITA).getBoolean(cap);
    }

    private static void marca(ServerPlayer p, String cap) {
        var t = p.getPersistentData().getCompound(FEITA);
        t.putBoolean(cap, true);
        p.getPersistentData().put(FEITA, t);
    }

    // The corner's line.
    public static GuidedPath.Hud hud(ServerPlayer player) {
        Sessao s = SESSOES.isEmpty() ? null : de(player);
        return s == null ? null : s.fase != Fase.LUTA ? new GuidedPath.Hud("", 0, 0, 0, 0, false)
                : new GuidedPath.Hud("incursao_" + s.cap.id + s.parte, s.barra == null ? 0 : (int) (s.medidor * 100), s.barra == null ? 0 : 100, 0, 0, false);
    }

    // ---------------------------------------------------------------- who hits whom

    private static int lado(Sessao s, Entity e) {
        for (Lutador l : s.lutadores.values()) {
            if (l.b == e) {
                return l.parado ? 9 : l.lado;
            }
        }
        return s.bando.contains(e) ? 1 : -1;
    }

    // True when nothing from attacker may touch victim: the same side, who is held by the story, and whoever is not in the fight.
    public static boolean poupa(Entity attacker, Entity victim) {
        if (SESSOES.isEmpty() || attacker == null || victim == null) {
            return false;
        }
        Entity de = ArenaParty.controller(attacker);
        if (de == victim) {
            return false;
        }
        for (Sessao s : SESSOES) {
            if (attacker.level() != s.level) {
                continue;
            }
            int a = lado(s, de), v = lado(s, victim);
            if (a < 0 && v < 0) {
                continue;
            }
            if (a == 9 || v == 9 || s.fase != Fase.LUTA) {
                return true;
            }
            a = a < 0 ? jogador(s, de) : a;
            v = v < 0 ? jogador(s, victim) : v;
            // -1: someone from outside (a player, or anything he leads); -2: a beast that happened to be there
            return a == v || a == -1 || v == -1;
        }
        return false;
    }

    private static int jogador(Sessao s, Entity e) {
        if (!(e instanceof ServerPlayer p)) {
            return -2;
        }
        Membro m = s.gente.get(p.getUUID());
        return m == null || m.caiu ? -1 : 0;
    }

    // ---------------------------------------------------------------- start

    private static boolean livre(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && !p.isCreative() && !Intangible.is(p) && !Freeze.isFrozen(p)
                && !com.starkinhon.battlegroundsmod.intro.Intro.active(p) && de(p) == null && !com.starkinhon.battlegroundsmod.universe.namek.Incursao.dentro(p);
    }

    private static void procura(ServerLevel level) {
        for (ServerPlayer p : List.copyOf(level.players())) {
            if (!livre(p)) {
                continue;
            }
            boolean longe = true;
            for (Capitulo c : TODAS) {
                if (c.mundo != level.dimension() || feita(p, c.id) || !c.aberto(p)) {
                    continue;
                }
                Palco palco = c.palco(level, p.blockPosition(), 90);
                double d = palco == null ? 1e9 : palco.longe(p.getX(), p.getZ());
                longe &= d > c.perto() + 10;
                if (d < c.perto() && Math.abs(p.getY() - palco.o.getY()) < c.altura() && p.getPersistentData().getBoolean(LONGE_TAG)) {
                    comeca(p, c, palco);
                    return;
                }
            }
            if (longe) {
                p.getPersistentData().putBoolean(LONGE_TAG, true);
            }
        }
    }

    private static final List<String> FICHAS = List.of(
            "aizen_incursao", "barbanegra_incursao", "byakuya_incursao", "dabura_preso", "freeza_folha", "freeza_ilusao", "gaara_aliado",
            "gilgamesh_furia", "gilgamesh_rei", "gojo_aliado", "kakashi_aliado", "madara_jogo", "makima_incursao", "pain_chuva", "piccolo_aliado",
            "shigaraki_incursao", "sukuna_rei", "vegeta_aliado", "vegeta_preso");

    // Read from the jar while the cutscene plays: all at once in the fight's first tick the server stopped for a moment.
    private static void prepara(Capitulo cap) {
        java.util.concurrent.CompletableFuture.runAsync(() -> {
            FICHAS.forEach(com.starkinhon.battlegroundsmod.boss.BossSpec::get);
            if (cap instanceof FreezaSobreFolha) {
                Nave.lista();
            }
        }, net.minecraft.Util.backgroundExecutor());
    }

    // Starts it with whoever of the player's group is around.
    public static boolean comeca(ServerPlayer player, Capitulo cap, Palco palco) {
        ServerLevel level = player.serverLevel();
        if (palco == null || !player.isAlive() || de(player) != null) {
            return false;
        }
        for (Sessao s : SESSOES) {
            if (s.level == level && s.palco.o.distManhattan(palco.o) < 300) {
                return false;
            }
        }
        if (Conserto.falta(level, palco.o, cap.raio())) {
            return false;
        }
        Sessao s = new Sessao(cap, level, palco);
        List<ServerPlayer> turma = new ArrayList<>(List.of(player));
        for (ServerPlayer mate : ArenaParty.others(player)) {
            if (mate.level() == level && livre(mate) && palco.longe(mate.getX(), mate.getZ()) < TURMA && turma.size() < ArenaParty.MAX) {
                turma.add(mate);
            }
        }
        prepara(cap);
        SESSOES.add(s);
        s.cena = s.desde = level.getGameTime();
        s.tier = Tiers.DEUS;
        boolean alguem = false;
        for (ServerPlayer p : turma) {
            Membro m = entra(s, p);
            // the strength is the one of who is living the chapter (the weakest of them); the others only help
            if (m.conta) {
                s.tier = alguem ? Math.max(s.tier, Tiers.of(p)) : Tiers.of(p);
                alguem = true;
            }
        }
        if (!alguem) {
            s.tier = Tiers.of(player);
        }
        int i = 0;
        double[] alvo = cap.olha();
        for (ServerPlayer p : turma) {
            double[] l = cap.lugares()[i++ % cap.lugares().length];
            Vec3 at = palco.pe(level, l[0], l[1]), v = palco.em(alvo[0], at.y, alvo[1]);
            PowerLogic.interrupt(p);
            p.stopRiding();
            p.closeContainer();
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
            p.setDeltaMovement(Vec3.ZERO);
            p.connection.teleport(at.x, at.y, at.z, (float) (Math.toDegrees(Math.atan2(v.z - at.z, v.x - at.x)) - 90), 0);
            Runnable a = Freeze.hold(p, cap.ticks() + 40, age -> at), b = Intangible.shield(p, cap.ticks() + 40);
            s.gente.get(p.getUUID()).solta = () -> {
                a.run();
                b.run();
            };
        }
        // nobody else in the scene
        int r = cap.raio();
        for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(palco.o).inflate(r, 60, r), e -> (e instanceof Enemy || cap.coberto() && e.getType() == com.starkinhon.battlegroundsmod.ModEntities.PEDESTRE.get()) && !e.hasCustomName()
                && ArenaParty.controller(e) == e)) {
            mob.discard();
        }
        cap.cena(s, 0, false);
        muda(s);
        BattlegroundsMod.LOGGER.info("Incursão {}: começou com {} (tier {}) em {}", cap.id, turma.size(), s.tier, palco.o.toShortString());
        return true;
    }

    private static Membro entra(Sessao s, ServerPlayer p) {
        Membro m = new Membro();
        m.conta = !feita(p, s.cap.id) && s.cap.aberto(p);
        s.gente.put(p.getUUID(), m);
        s.maior = Math.max(s.maior, s.gente.size());
        DbQuests.sync(p);
        return m;
    }

    // ---------------------------------------------------------------- every tick

    private static void onTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        int now = server.getTickCount();
        RESTOS.removeIf(r -> r.level.getGameTime() > r.ate);
        for (Sessao s : List.copyOf(SESSOES)) {
            tick(s);
        }
        if (now % 2 == 0) {
            for (ServerLevel level : server.getAllLevels()) {
                if (level.players().isEmpty() || now % 40 != 0 && !CONSERTANDO.contains(level)) {
                    continue;
                }
                if (Conserto.pendente(level)) {
                    if (Conserto.passo(level)) {
                        CONSERTANDO.remove(level);
                    } else {
                        CONSERTANDO.add(level);
                    }
                }
            }
        }
        if (now % 10 == 0) {
            if (natural) {
                server.getAllLevels().forEach(Incursoes::procura);
            }
            espera(server);
        }
    }

    private static final Set<ServerLevel> CONSERTANDO = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    private static void tick(Sessao s) {
        long t = s.agora() - s.desde;
        if (s.todos().isEmpty()) {
            acaba(s, false);
            return;
        }
        for (Lutador l : s.lutadores.values()) {
            if (l.foi && l.some > 0 && s.agora() >= l.some) {
                l.some = 0;
                l.b.discard();
            }
        }
        if (t % 10 == 0) {
            int r = s.cap.raio() + CERCA;
            enxota(s.level, new AABB(s.palco.o).inflate(r, 90, r), s.fase == Fase.CENA, e -> lado(s, e) >= 0 || s.figurantes.containsValue(e));
        }
        switch (s.fase) {
            case CENA -> {
                for (ServerPlayer p : s.todos()) {
                    p.setAirSupply(p.getMaxAirSupply());
                    p.clearFire();
                }
                s.cap.cena(s, t, false);
                if (t >= s.cap.ticks()) {
                    comecaLuta(s);
                }
            }
            case LUTA -> luta(s, t);
            case FIM -> {
                if (t >= FIM_TICKS) {
                    acaba(s, true);
                }
            }
            default -> {
            }
        }
    }

    // The client asks to skip: only when everyone wants to.
    public static void pula(ServerPlayer player) {
        Sessao s = de(player);
        Membro m = s == null ? null : s.gente.get(player.getUUID());
        if (m == null || s.fase != Fase.CENA || m.pulou) {
            return;
        }
        m.pulou = true;
        if (s.todos().stream().allMatch(p -> s.gente.get(p.getUUID()).pulou)) {
            s.cap.cena(s, s.cap.ticks(), true);
            comecaLuta(s);
        } else {
            espalha(s);
        }
    }

    private static void comecaLuta(Sessao s) {
        for (Membro m : s.gente.values()) {
            if (m.solta != null) {
                m.solta.run();
                m.solta = null;
            }
        }
        s.fase = Fase.LUTA;
        s.desde = s.agora();
        s.cap.luta(s);
        muda(s);
    }

    private static void luta(Sessao s, long t) {
        for (Lutador l : s.lutadores.values()) {
            if (!l.foi && l.b.isRemoved()) {
                acaba(s, false);
                return;
            }
        }
        s.bando.removeIf(m -> !m.isAlive() || m.isRemoved());
        chegaGente(s);
        if (!vigia(s)) {
            return;
        }
        for (Lutador l : List.copyOf(s.lutadores.values())) {
            if (!l.foi && !l.parado) {
                alvo(s, l);
                // never far from the spot
                if (s.palco.longe(l.b.getX(), l.b.getZ()) > s.cap.arena() || l.b.getY() < s.palco.o.getY() - 45) {
                    Vec3 at = s.palco.pe(s.level, .5, .5);
                    l.b.teleportTo(at.x, topo(s, at.x, at.z).y, at.z);
                }
                if (l.lado == 0 && l.b.getHealth() < l.b.getMaxHealth()) {
                    l.b.setHealth(l.b.getHealth() + l.b.getMaxHealth() * .0004f);
                }
                if (l.lado != 0 && l.b.getHealth() <= l.b.getMaxHealth() * .025f) {
                    s.cap.caiu(s, l);
                    if (s.fase != Fase.LUTA) {
                        return;
                    }
                }
            }
            if (l.barra != null) {
                l.barra.setProgress(Math.max(0, Math.min(1, (l.b.getHealth() / l.b.getMaxHealth() - .02f) / .98f)));
            }
        }
        s.cap.tick(s, t);
        if (s.barra != null) {
            s.barra.setProgress((float) Math.max(0, Math.min(1, s.medidor)));
        }
        if (s.agora() % 20 == 0 && SESSOES.contains(s)) {
            espalha(s);
            s.todos().forEach(DbQuests::sync);
        }
    }

    private static void alvo(Sessao s, Lutador l) {
        LivingEntity alvo = l.b.getTarget();
        long now = s.agora();
        List<LivingEntity> gente = new ArrayList<>(l.lado == 0 ? List.of() : s.dePe()), outros = new ArrayList<>();
        for (Lutador o : s.lutadores.values()) {
            if (o != l && !o.parado && !o.foi && o.lado != l.lado) {
                outros.add(o.b);
            }
        }
        if (l.lado == 0) {
            s.bando.stream().filter(LivingEntity::isAlive).forEach(outros::add);
        }
        boolean vale = alvo != null && alvo.isAlive() && (gente.contains(alvo) || outros.contains(alvo));
        if (vale && (now < l.troca || Freeze.isFrozen(l.b))) {
            return;
        }
        var q = l.b.getRandom();
        List<LivingEntity> de = outros.isEmpty() || !gente.isEmpty() && q.nextDouble() < l.nosJogadores ? gente : outros;
        if (de.size() > 1) {
            de.remove(alvo);
        }
        l.b.missionTarget(de.isEmpty() ? null : de.get(q.nextInt(de.size())));
        l.troca = now + 140 + q.nextInt(100);
    }

    // Whoever walks away is warned and then left out. False when it all ended.
    private static boolean vigia(Sessao s) {
        double longe = s.cap.arena() + 40;
        for (ServerPlayer p : s.todos()) {
            Membro m = s.gente.get(p.getUUID());
            if (s.barra != null) {
                s.barra.addPlayer(p);
            }
            for (Lutador l : s.lutadores.values()) {
                if (l.barra != null) {
                    l.barra.addPlayer(p);
                }
            }
            double d = s.palco.longe(p.getX(), p.getZ());
            if (m.caiu) {
                if (d > s.cap.arena() + 15) {
                    Vec3 at = topo(s, s.palco.o.getX() + .5, s.palco.o.getZ() + .5);
                    p.teleportTo(at.x, at.y + 8, at.z);
                }
            } else if (d > longe + 25) {
                sai(p, true);
            } else if (d > longe && !m.avisado) {
                m.avisado = true;
                p.displayClientMessage(Component.translatable("incursao.soulsbattlegrounds.longe").withStyle(ChatFormatting.RED), true);
            } else if (d < longe - 10) {
                m.avisado = false;
            }
        }
        if (!SESSOES.contains(s)) {
            return false;
        }
        if (s.dePe().isEmpty()) {
            acaba(s, false);
            return false;
        }
        return true;
    }

    private static void chegaGente(Sessao s) {
        if (s.agora() % 20 != 0 || s.gente.size() >= ArenaParty.MAX) {
            return;
        }
        Set<ServerPlayer> novos = new LinkedHashSet<>();
        for (ServerPlayer p : s.todos()) {
            for (ServerPlayer mate : ArenaParty.others(p)) {
                if (mate.level() == s.level && livre(mate) && s.palco.longe(mate.getX(), mate.getZ()) < ENTRA) {
                    novos.add(mate);
                }
            }
        }
        for (ServerPlayer p : novos) {
            if (s.gente.size() < ArenaParty.MAX) {
                entra(s, p);
                espalha(s);
            }
        }
    }

    // ---------------------------------------------------------------- falling

    private static void onDeath(LivingDeathEvent event) {
        if (SESSOES.isEmpty()) {
            return;
        }
        LivingEntity who = event.getEntity();
        for (Sessao s : SESSOES) {
            for (Lutador l : s.lutadores.values()) {
                if (l.b == who) {
                    // not even what erases everything takes them before their time
                    event.setCanceled(true);
                    who.setHealth(l.lado == 0 || l.parado || l.foi ? who.getMaxHealth() * .5f : who.getMaxHealth() * .02f);
                    return;
                }
            }
        }
        Sessao s = who instanceof ServerPlayer ? de(who) : null;
        if (s == null || s.gente.get(who.getUUID()).caiu) {
            return;
        }
        ServerPlayer p = (ServerPlayer) who;
        event.setCanceled(true);
        s.gente.get(p.getUUID()).caiu = true;
        PowerLogic.interrupt(p);
        Freeze.freeAll(p);
        p.setHealth(p.getMaxHealth());
        p.removeAllEffects();
        p.clearFire();
        p.getPersistentData().putInt(MODO, p.gameMode.getGameModeForPlayer().getId());
        p.setGameMode(GameType.SPECTATOR);
        s.level.sendParticles(ParticleTypes.POOF, p.getX(), p.getY() + .6, p.getZ(), 24, .4, .5, .4, .03);
        if (!s.dePe().isEmpty()) {
            p.displayClientMessage(Component.translatable("incursao.soulsbattlegrounds.caiu").withStyle(ChatFormatting.GRAY), true);
        }
    }

    // A fighter again.
    private static void volta(ServerPlayer p, Sessao s) {
        if (!p.getPersistentData().contains(MODO)) {
            return;
        }
        GameType modo = GameType.byId(p.getPersistentData().getInt(MODO));
        p.getPersistentData().remove(MODO);
        p.setCamera(p);
        p.setGameMode(modo);
        p.setHealth(p.getMaxHealth());
        if (s != null && p.level() == s.level) {
            Vec3 at = s.palco.pe(s.level, s.cap.lugares()[0][0], s.cap.lugares()[0][1]);
            p.teleportTo(at.x, topo(s, at.x, at.z).y, at.z);
        } else {
            BlockPos at = p.serverLevel().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.blockPosition());
            p.teleportTo(p.getX(), at.getY(), p.getZ());
        }
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance = 0;
    }

    private static void sai(ServerPlayer p, boolean avisa) {
        Sessao s = de(p);
        if (s == null) {
            return;
        }
        Membro m = s.gente.remove(p.getUUID());
        if (m.solta != null) {
            m.solta.run();
        }
        tiraBarras(s, p);
        volta(p, s);
        p.getPersistentData().putBoolean(LONGE_TAG, false);
        if (avisa) {
            p.displayClientMessage(Component.translatable("incursao.soulsbattlegrounds.saiu_geral").withStyle(ChatFormatting.GRAY), false);
            manda(p);
            DbQuests.sync(p);
        }
    }

    private static void tiraBarras(Sessao s, ServerPlayer p) {
        if (s.barra != null) {
            s.barra.removePlayer(p);
        }
        for (Lutador l : s.lutadores.values()) {
            if (l.barra != null) {
                l.barra.removePlayer(p);
            }
        }
    }

    // ---------------------------------------------------------------- the end

    private static void acaba(Sessao s, boolean venceu) {
        SESSOES.remove(s);
        s.cap.acaba(s, venceu);
        s.lutadores.values().forEach(l -> l.b.discard());
        s.bando.forEach(Entity::discard);
        s.figurantes.values().forEach(Entity::discard);
        for (UUID id : s.gente.keySet()) {
            Membro m = s.gente.get(id);
            if (m.solta != null) {
                m.solta.run();
            }
            ServerPlayer p = s.level.getServer().getPlayerList().getPlayer(id);
            if (p == null) {
                continue;
            }
            tiraBarras(s, p);
            volta(p, s);
            p.getPersistentData().putBoolean(LONGE_TAG, !venceu);
            if (!venceu && p.level() == s.level) {
                // out of the spot: walking back is what starts it again
                Vec3 dele = s.cap.fora(s), fora = dele != null ? dele : fora(s);
                p.teleportTo(fora.x, fora.y, fora.z);
                mostra(p, "incursao.soulsbattlegrounds.perdeu_geral", 0xD8352A, 60);
            }
            casa(p);
            DbQuests.sync(p);
        }
        RESTOS.add(new Resto(s.level, s.palco.o, s.cap.raio(), s.agora() + 300));
        CONSERTANDO.add(s.level);
        for (ServerPlayer p : s.level.players()) {
            manda(p);
        }
        BattlegroundsMod.LOGGER.info("Incursão {}: {}", s.cap.id, venceu ? "vencida" : "perdida");
    }

    // From the test stage back to where he was.
    private static void casa(ServerPlayer p) {
        if (p.level().dimension() != com.starkinhon.battlegroundsmod.world.PalcoDeTeste.MUNDO || !p.getPersistentData().contains(DE_ONDE)) {
            return;
        }
        var v = p.getPersistentData().getCompound(DE_ONDE);
        ServerLevel level = p.server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse(v.getString("mundo"))));
        if (level != null) {
            p.getPersistentData().remove(DE_ONDE);
            p.teleportTo(level, v.getDouble("x"), v.getDouble("y"), v.getDouble("z"), p.getYRot(), 0);
        }
    }

    private static Vec3 fora(Sessao s) {
        double r = s.cap.perto() + 16;
        Vec3 best = null;
        for (int i = 0; i < 32; i++) {
            double a = i * Math.PI / 16;
            Vec3 at = topo(s, s.palco.o.getX() + .5 + Math.cos(a) * r, s.palco.o.getZ() + .5 + Math.sin(a) * r);
            if (s.level.getFluidState(BlockPos.containing(at.x, at.y - .5, at.z)).isEmpty()
                    && (best == null || Math.abs(at.y - s.palco.o.getY()) < Math.abs(best.y - s.palco.o.getY()))) {
                best = at;
            }
        }
        return best != null ? best : topo(s, s.palco.o.getX() + .5 + r, s.palco.o.getZ() + .5);
    }

    static Vec3 topo(Sessao s, double x, double z) {
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
        s.level.getChunk(bx >> 4, bz >> 4);
        if (s.cap.coberto()) {
            return new Vec3(x, s.palco.chao(s.level, x, z), z);
        }
        return new Vec3(x, Math.max(s.palco.o.getY() - 30, s.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz)), z);
    }

    private static void mostra(ServerPlayer p, String chave, int cor, int ticks) {
        p.connection.send(new ClientboundSetTitlesAnimationPacket(8, ticks, 14));
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable(chave + ".sub")));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(chave).withStyle(st -> st.withColor(cor).withBold(true))));
    }

    // ---------------------------------------------------------------- to the clients

    private static final ModPayloads.IncursoesState VAZIO = new ModPayloads.IncursoesState(-1, BlockPos.ZERO, 0, 0, 0, 0, 0, List.of(), List.of(), 0, 0);

    private static ModPayloads.IncursoesState estado(Sessao s) {
        List<Integer> ids = new ArrayList<>(s.lutadores.values().stream().map(l -> l.foi && l.some == 0 ? -1 : l.b.getId()).toList());
        s.figurantes.values().forEach(e -> ids.add(e.getId()));
        return new ModPayloads.IncursoesState(TODAS.indexOf(s.cap), s.palco.o, s.palco.rot, s.fase.ordinal(), s.parte, s.cena, s.desde,
                List.copyOf(s.gente.keySet()), ids, (float) s.medidor, (int) s.gente.values().stream().filter(m -> m.pulou).count());
    }

    private static void muda(Sessao s) {
        espalha(s);
        s.todos().forEach(DbQuests::sync);
    }

    private static void espalha(Sessao s) {
        ModPayloads.IncursoesState e = estado(s);
        for (ServerPlayer p : s.level.players()) {
            if (s.gente.containsKey(p.getUUID()) || de(p) == null && s.palco.longe(p.getX(), p.getZ()) < 320) {
                PacketDistributor.sendToPlayer(p, e);
            }
        }
    }

    private static void manda(ServerPlayer p) {
        Sessao s = de(p);
        for (Sessao o : SESSOES) {
            s = s == null && o.level == p.level() && o.palco.longe(p.getX(), p.getZ()) < 320 ? o : s;
        }
        PacketDistributor.sendToPlayer(p, s == null ? VAZIO : estado(s));
    }

    // ---------------------------------------------------------------- /soul incursao <nome> | luta | parte | fim | parar | natural (ops, to test)

    // The spot's ground is all there: looked at before that, the server would stop until it is made.
    private static boolean pronto(ServerLevel level, Palco palco) {
        for (int x = -48; x <= 48; x += 16) {
            for (int z = -48; z <= 48; z += 16) {
                if (!com.starkinhon.battlegroundsmod.world.Loaded.at(level, palco.o.offset(x, 0, z))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void espera(MinecraftServer server) {
        ESPERA.entrySet().removeIf(e -> {
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            Espera w = e.getValue();
            if (p == null || p.level().dimension() != w.cap.mundo || server.getTickCount() > w.ate) {
                return true;
            }
            p.resetFallDistance();
            Palco palco = w.cap.palco(p.serverLevel(), w.onde, 60);
            return palco != null && pronto(p.serverLevel(), palco) && comeca(p, w.cap, palco);
        });
    }

    private static void leva(ServerPlayer p, Capitulo c, ServerLevel level, BlockPos at) {
        if (c.mundo == com.starkinhon.battlegroundsmod.world.PalcoDeTeste.MUNDO && p.level() != level) {
            var v = new net.minecraft.nbt.CompoundTag();
            v.putString("mundo", p.level().dimension().location().toString());
            v.putDouble("x", p.getX());
            v.putDouble("y", p.getY());
            v.putDouble("z", p.getZ());
            p.getPersistentData().put(DE_ONDE, v);
        }
        if (p.level() != level || Math.hypot(at.getX() - p.getX(), at.getZ() - p.getZ()) > 60) {
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 400, 0, false, false));
            p.teleportTo(level, at.getX() + 20.5, Math.max(at.getY() + 30, 150), at.getZ() + 20.5, 135, 30);
        }
    }

    public static void comandos(LiteralArgumentBuilder<CommandSourceStack> base) {
        for (Capitulo c : TODAS) {
            base.then(Commands.literal(c.id).executes(x -> {
                ServerPlayer p = x.getSource().getPlayerOrException();
                ServerLevel level = p.server.getLevel(c.mundo);
                BlockPos at = level == null ? null : c.procura(level, p.level() == level ? p.blockPosition() : BlockPos.ZERO);
                if (at == null) {
                    return 0;
                }
                // the group comes along
                for (ServerPlayer mate : ArenaParty.others(p)) {
                    if (livre(mate)) {
                        leva(mate, c, level, at);
                    }
                }
                leva(p, c, level, at);
                ESPERA.put(p.getUUID(), new Espera(c, at, p.server.getTickCount() + 20 * 90));
                return 1;
            }));
        }
        base.then(Commands.literal("luta").executes(x -> daqui(x.getSource(), Fase.CENA, s -> {
            s.cap.cena(s, s.cap.ticks(), true);
            comecaLuta(s);
        })));
        // what is left of the enemies' life goes: to the next part
        base.then(Commands.literal("parte").executes(x -> daqui(x.getSource(), Fase.LUTA, s -> {
            List.copyOf(s.bando).forEach(m -> m.hurt(s.level.damageSources().genericKill(), 1e6f));
            s.lutadores.values().stream().filter(l -> l.lado != 0 && !l.foi && !l.parado).forEach(l -> l.b.setHealth(l.b.getMaxHealth() * .02f));
        })));
        base.then(Commands.literal("certo").executes(x -> daqui(x.getSource(), Fase.LUTA, s -> {
            Lutador l = s.l("certo");
            if (l != null) {
                l.b.setHealth(l.b.getMaxHealth() * .02f);
            }
        })));
        base.then(Commands.literal("terco").executes(x -> daqui(x.getSource(), Fase.LUTA, s -> s.lutadores.values().stream().filter(l -> l.lado != 0 && !l.foi)
                .forEach(l -> l.b.setHealth(Math.max(l.b.getMaxHealth() * .04f, l.b.getHealth() - l.b.getMaxHealth() * .34f))))));
        base.then(Commands.literal("vencer").executes(x -> daqui(x.getSource(), Fase.LUTA, Sessao::venceu)));
        base.then(Commands.literal("desistir").executes(x -> daqui(x.getSource(), null, s -> acaba(s, false))));
        base.then(Commands.literal("confere").executes(x -> {
            ServerPlayer p = x.getSource().getPlayerOrException();
            Conserto.confere(p.serverLevel(), p.blockPosition());
            return 1;
        }));
        base.then(Commands.literal("natural").executes(x -> {
            natural = !natural;
            x.getSource().sendSuccess(() -> Component.literal("Incursões pelo caminho da história: " + (natural ? "ligadas" : "desligadas")), false);
            return 1;
        }));
    }

    private static int daqui(CommandSourceStack source, Fase fase, java.util.function.Consumer<Sessao> o) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Sessao s = de(source.getPlayerOrException());
        if (s == null || fase != null && s.fase != fase) {
            return 0;
        }
        o.accept(s);
        return 1;
    }
}
