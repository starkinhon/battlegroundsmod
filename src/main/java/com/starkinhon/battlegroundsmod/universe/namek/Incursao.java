// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.namek;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.boss.BossFalas;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.boss.WorldBossLeash;
import com.starkinhon.battlegroundsmod.challenge.ArenaParty;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Fx;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.universe.GuidedPath;
import com.starkinhon.battlegroundsmod.world.MapPlaces;
import com.starkinhon.battlegroundsmod.world.NamekWorld;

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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The end of the Dragon Ball path (Stark, 2026-12-31): Freeza has the seven balls in Namek, the sky cracks and Pain comes down from the
// Vila da Chuva for them. The player and Freeza hold him off until the crack closes, then Freeza betrays them: that is the real fight.
// - Always at the same spot, in front of Freeza's ship (Ponto). One at a time in the world.
// - The group of the Livro dos Desafios comes along (up to 4). It counts for whoever is on that step of the path; the others help.
// - Who falls watches until the end; all fallen = try again. The ground is put back at the end (Reparo) and one tower of the Rain stays.
public final class Incursao {
    public enum Fase {
        NADA, CENA, SEGURA, TRAI, FREEZA, FIM
    }

    private static final double PERTO = 28, TURMA = 96, ENTRA = 60, LONGE = 105;
    // Freeza's soldiers come 24 to 48 blocks from each player: none that near to anyone of the fight
    private static final double CERCA = 130;
    // the crack closes by itself in this long; all of Pain's life in damage takes SHARE of it off
    private static final double FECHA_TICKS = 20 * 88, SHARE = .55;
    private static final int TRAI_TICKS = Ponto.SAIDA_TICKS, PAIN_PASSA = 100, TRAI_FALA = 166, FIM_TICKS = 150;
    private static final String MODO = "souls_incursao_modo", LONGE_TAG = "souls_incursao_longe";

    private static final class Membro {
        boolean conta, caiu, pulou, avisado;
        Runnable solta;
    }

    private static final class Luta {
        ServerLevel level;
        final Map<UUID, Membro> gente = new LinkedHashMap<>();
        Fase fase = Fase.CENA;
        long cena, desde;
        int tier, maior;
        SoulBoss pain, freeza;
        double racha;
        float vidaPain;
        List<BlockPos> nave;
        int naveVez;
        long troca;
        final ServerBossEvent barraRacha = new ServerBossEvent(Component.translatable("incursao.soulsbattlegrounds.racha"), BossEvent.BossBarColor.PURPLE,
                BossEvent.BossBarOverlay.NOTCHED_10);
        final ServerBossEvent barraFreeza = new ServerBossEvent(Component.translatable("incursao.soulsbattlegrounds.aliado"), BossEvent.BossBarColor.WHITE,
                BossEvent.BossBarOverlay.PROGRESS);
    }

    private static Luta luta;
    // after a win the tower is put up once the ground is back
    private static boolean poeTorre;

    private Incursao() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(Incursao::onTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, LivingDeathEvent.class, Incursao::onDeath);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) {
                sai(p, false);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) {
                volta(p);                           // the game closed while they watched
                manda(p);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) {
                if (luta != null && luta.gente.containsKey(p.getUUID()) && p.level() != luta.level) {
                    sai(p, true);
                }
                manda(p);
            }
        });
        NeoForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> trava(e, e.getPos()));
        NeoForge.EVENT_BUS.addListener((BlockEvent.EntityPlaceEvent e) -> trava(e, e.getPos()));
        NeoForge.EVENT_BUS.addListener((FinalizeSpawnEvent e) -> {
            if (luta != null && e.getLevel().getLevel() == luta.level && e.getEntity() instanceof Enemy && Incursoes.solto(e.getSpawnType())
                    && Math.abs(e.getX() - Ponto.PX) <= CERCA && Math.abs(e.getZ() - Ponto.PZ) <= CERCA) {
                e.setSpawnCancelled(true);
                e.setCanceled(true);
            }
        });
    }

    // Nobody mines or builds there meanwhile: what they took or placed would double when the ground is put back.
    private static void trava(BlockEvent e, BlockPos pos) {
        if (e.getLevel() instanceof ServerLevel level && level.dimension() == NamekWorld.LEVEL && Reparo.dentro(pos) && (luta != null || Reparo.pendente(level))) {
            ((net.neoforged.bus.api.ICancellableEvent) e).setCanceled(true);
        }
    }

    public static void resetStatics() {
        luta = null;
        poeTorre = false;
        Reparo.zera();
    }

    // ---------------------------------------------------------------- for the path and the corner

    // Namek of a world from before its new land keeps the old way (the Livro dos Desafios).
    public static boolean existe(MinecraftServer server) {
        ServerLevel namek = server.getLevel(NamekWorld.LEVEL);
        return namek != null && !MapPlaces.built(namek, "nave_freeza");
    }

    private static boolean noPasso(ServerPlayer player) {
        return GuidedPath.started(player) && GuidedPath.step(player, "dragonball") == GuidedPath.STEPS - 1;
    }

    // The corner's line while in Namek.
    public static GuidedPath.Hud hud(ServerPlayer player) {
        if (player.level().dimension() != NamekWorld.LEVEL) {
            return null;
        }
        Luta l = luta;
        if (l != null && l.gente.containsKey(player.getUUID())) {
            return switch (l.fase) {
                case SEGURA -> new GuidedPath.Hud("incursao_segura", (int) (l.racha * 100), 100, 0, 0, false);
                case FREEZA -> new GuidedPath.Hud("incursao_freeza", 0, 0, 0, 0, false);
                default -> new GuidedPath.Hud("", 0, 0, 0, 0, false);
            };
        }
        if (!noPasso(player) || GuidedPath.hidden(player) || !existe(player.server)) {
            return null;
        }
        return new GuidedPath.Hud("incursao_vai", 0, 0, (int) Ponto.HX, (int) Ponto.HZ, true);
    }

    public static boolean dentro(Entity e) {
        return luta != null && luta.gente.containsKey(e.getUUID());
    }

    // ---------------------------------------------------------------- who hits whom

    // True when nothing from attacker may touch victim: the ally of now, Pain against his own, whoever is not in the fight.
    public static boolean poupa(Entity attacker, Entity victim) {
        Luta l = luta;
        if (l == null || attacker == null || victim == null || attacker.level() != l.level) {
            return false;
        }
        Entity de = ArenaParty.controller(attacker);
        boolean chefeV = victim == l.pain || victim == l.freeza, chefeA = de == l.pain || de == l.freeza;
        if (!chefeV && !chefeA) {
            return false;
        }
        if (de == victim) {
            return false;
        }
        Entity outro = chefeV ? de : victim;
        if (outro == l.pain || outro == l.freeza) {
            return l.fase != Fase.SEGURA;
        }
        if (!(outro instanceof ServerPlayer p)) {
            return false;
        }
        Membro m = l.gente.get(p.getUUID());
        if (m == null || m.caiu) {
            return true;
        }
        boolean freeza = victim == l.freeza || de == l.freeza;
        return freeza ? l.fase != Fase.FREEZA : l.fase != Fase.SEGURA;
    }

    // ---------------------------------------------------------------- start

    private static double plano(Entity e, double x, double z) {
        return Math.hypot(e.getX() - x, e.getZ() - z);
    }

    private static boolean livre(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && !p.isCreative() && !Intangible.is(p) && !Freeze.isFrozen(p)
                && !com.starkinhon.battlegroundsmod.intro.Intro.active(p);
    }

    private static boolean procura(ServerLevel level) {
        for (ServerPlayer p : level.players()) {
            double d = plano(p, Ponto.PX, Ponto.PZ);
            if (d > PERTO + 10) {
                p.getPersistentData().putBoolean(LONGE_TAG, true);
            } else if (d < PERTO && Math.abs(p.getY() - Ponto.chao(Ponto.PX, Ponto.PZ)) < 40 && p.getPersistentData().getBoolean(LONGE_TAG)
                    && livre(p) && noPasso(p) && existe(p.server)) {
                comeca(p);
                return true;
            }
        }
        return false;
    }

    // Starts it with whoever of the player's group is around.
    public static boolean comeca(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        if (luta != null || !player.isAlive() || level.dimension() != NamekWorld.LEVEL || Reparo.pendente(level)) {
            return false;
        }
        Luta l = new Luta();
        l.level = level;
        List<ServerPlayer> turma = new ArrayList<>(List.of(player));
        for (ServerPlayer mate : ArenaParty.others(player)) {
            if (mate.level() == level && livre(mate) && plano(mate, Ponto.PX, Ponto.PZ) < TURMA && turma.size() < ArenaParty.MAX) {
                turma.add(mate);
            }
        }
        luta = l;
        Reparo.tiraTorre(level);
        poeTorre = false;
        Reparo.gravando = true;
        prepara(level);
        l.cena = l.desde = level.getGameTime();
        l.tier = Tiers.DEUS;
        boolean alguem = false;
        for (ServerPlayer p : turma) {
            Membro m = entra(l, p);
            // the strength is the one of who is living the step (the weakest of them); the others only help
            if (m.conta) {
                l.tier = alguem ? Math.max(l.tier, Tiers.of(p)) : Tiers.of(p);
                alguem = true;
            }
        }
        if (!alguem) {
            l.tier = Tiers.of(player);
        }
        l.maior = turma.size();
        int i = 0;
        for (ServerPlayer p : turma) {
            Vec3 at = Ponto.lugar(i++);
            float yaw = (float) (Math.toDegrees(Math.atan2(Ponto.PZ - at.z, Ponto.PX - at.x)) - 90);
            PowerLogic.interrupt(p);
            p.stopRiding();
            p.closeContainer();
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
            p.setDeltaMovement(Vec3.ZERO);
            p.connection.teleport(at.x, at.y, at.z, yaw, 0);
            Runnable a = Freeze.hold(p, Ponto.FIM_TICKS + 40, age -> at), b = Intangible.shield(p, Ponto.FIM_TICKS + 40);
            l.gente.get(p.getUUID()).solta = () -> {
                a.run();
                b.run();
            };
        }
        // nobody else in the scene
        for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(Ponto.PX, 0, Ponto.PZ, Ponto.PX, 320, Ponto.PZ).inflate(70, 0, 70),
                e -> e instanceof Enemy && !e.hasCustomName() && ArenaParty.controller(e) == e)) {
            mob.discard();
        }
        espalha();
        BattlegroundsMod.LOGGER.info("Incursão em Namek: começou com {} (tier {})", turma.size(), l.tier);
        return true;
    }

    private static Membro entra(Luta l, ServerPlayer p) {
        Membro m = new Membro();
        m.conta = noPasso(p);
        l.gente.put(p.getUUID(), m);
        l.maior = Math.max(l.maior, l.gente.size());
        com.starkinhon.battlegroundsmod.universe.DbQuests.sync(p);
        return m;
    }

    // Solid ground under everyone's feet even if somebody dug there before, and the rocks to hide behind.
    private static void prepara(ServerLevel level) {
        List<Vec3> pes = new ArrayList<>(List.of(Ponto.pain(), Ponto.freeza(), new Vec3(Ponto.FX, 0, Ponto.FZ)));
        for (int i = 0; i < ArenaParty.MAX; i++) {
            pes.add(Ponto.lugar(i));
        }
        for (Vec3 v : pes) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int x = (int) Math.floor(v.x) + dx, z = (int) Math.floor(v.z) + dz, y = (int) Ponto.chao(x, z);
                    BlockPos p = new BlockPos(x, y - 1, z);
                    if (!level.getBlockState(p).isSolid()) {
                        level.setBlock(p, com.starkinhon.battlegroundsmod.ModBlocks.NAMEK_GRASS.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                    for (int up = 0; up < 3; up++) {
                        BlockPos q = p.above(up + 1);
                        if (!level.getBlockState(q).isAir()) {
                            level.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
        for (BlockPos p : Ponto.pedras()) {
            level.setBlock(p, com.starkinhon.battlegroundsmod.ModBlocks.NAMEK_ROCK.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    // ---------------------------------------------------------------- every tick

    private static List<ServerPlayer> todos(Luta l) {
        List<ServerPlayer> out = new ArrayList<>();
        for (UUID id : l.gente.keySet()) {
            ServerPlayer p = l.level.getServer().getPlayerList().getPlayer(id);
            if (p != null && p.level() == l.level) {
                out.add(p);
            }
        }
        return out;
    }

    private static List<ServerPlayer> dePe(Luta l) {
        List<ServerPlayer> out = todos(l);
        out.removeIf(p -> l.gente.get(p.getUUID()).caiu || !p.isAlive() || p.isSpectator());
        return out;
    }

    private static void onTick(ServerTickEvent.Post event) {
        ServerLevel level = event.getServer().getLevel(NamekWorld.LEVEL);
        if (level == null) {
            return;
        }
        int now = event.getServer().getTickCount();
        if (luta == null) {
            if (Reparo.pendente(level)) {
                if ((!level.players().isEmpty() && (now % 40 == 0 || consertando))) {
                    consertando = !Reparo.passo(level);
                    com.starkinhon.battlegroundsmod.universe.incursao.Conserto.livra(level);
                    desenterra(level);
                }
                return;
            }
            if (poeTorre) {
                poeTorre = false;
                Reparo.poeTorre(level, true);
                desenterra(level);
                espalha(level);
            }
            if (now % 10 == 0) {
                procura(level);
            }
            return;
        }
        Luta l = luta;
        long t = level.getGameTime() - l.desde;
        if (todos(l).isEmpty()) {
            acaba(l, false);
            return;
        }
        if (t % 10 == 0) {
            Incursoes.enxota(l.level, new AABB(Ponto.PX, 0, Ponto.PZ, Ponto.PX, 320, Ponto.PZ).inflate(CERCA, 0, CERCA), l.fase == Fase.CENA, e -> e == l.pain || e == l.freeza);
        }
        switch (l.fase) {
            case CENA -> cena(l, t);
            case SEGURA -> segura(l, t);
            case TRAI -> trai(l, t);
            case FREEZA -> freeza(l, t);
            case FIM -> {
                if (t >= FIM_TICKS) {
                    acaba(l, true);
                }
            }
            default -> {
            }
        }
    }

    private static boolean consertando;

    private static void vai(Luta l, Fase fase) {
        l.fase = fase;
        l.desde = l.level.getGameTime();
        espalha();
        for (ServerPlayer p : todos(l)) {
            com.starkinhon.battlegroundsmod.universe.DbQuests.sync(p);
        }
    }

    // ---- the cutscene

    private static void cena(Luta l, long t) {
        ServerLevel level = l.level;
        for (ServerPlayer p : todos(l)) {
            p.setAirSupply(p.getMaxAirSupply());
            p.clearFire();
        }
        if (t == 20) {
            l.nave = Ponto.nave(level);
            l.nave.sort(java.util.Comparator.comparingDouble(p -> Math.hypot(p.getX() - Ponto.PX, p.getZ() - Ponto.PZ)));
        }
        if (t >= Ponto.SHINRA_TICKS + 1) {
            derruba(l, l.nave == null ? 0 : l.nave.size() / 10 + 1);
        }
        if (t == (long) (Ponto.TORRE_CAI * 20)) {
            Reparo.poeTorre(level, false);
        }
        if (t >= Ponto.FIM_TICKS) {
            comecaLuta(l);
        }
    }

    private static final int SEM_AVISO = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    private static void derruba(Luta l, int quantos) {
        if (l.nave == null) {
            l.nave = Ponto.nave(l.level);
        }
        if (l.naveVez == 0) {
            for (BlockPos p : Ponto.pedras()) {
                l.level.setBlock(p, Blocks.AIR.defaultBlockState(), SEM_AVISO);
            }
        }
        for (int i = 0; i < quantos && l.naveVez < l.nave.size(); i++) {
            l.level.setBlock(l.nave.get(l.naveVez++), Blocks.AIR.defaultBlockState(), SEM_AVISO);
        }
    }

    // The client asks to skip: only when everyone wants to.
    public static void pula(ServerPlayer player) {
        Luta l = luta;
        Membro m = l == null ? null : l.gente.get(player.getUUID());
        if (m == null || l.fase != Fase.CENA && l.fase != Fase.TRAI || m.pulou) {
            return;
        }
        m.pulou = true;
        if (todos(l).stream().allMatch(p -> l.gente.get(p.getUUID()).pulou)) {
            if (l.fase == Fase.TRAI) {
                fimTraicao(l);
            } else {
                comecaLuta(l);
            }
        } else {
            espalha();
        }
    }

    // ---- holding Pain

    private static double porGente(Luta l, double cada) {
        return 1 + cada * (l.maior - 1);
    }

    private static SoulBoss nasce(Luta l, EntityType<? extends SoulBoss> tipo, Vec3 at, String ficha, double vida) {
        SoulBoss b = tipo.create(l.level);
        b.moveTo(at.x, at.y, at.z, 0, 0);
        l.level.addFreshEntity(b);
        b.missionFight(ficha, l.tier, vida);
        WorldBossLeash.watch(b);
        return b;
    }

    private static void comecaLuta(Luta l) {
        derruba(l, Integer.MAX_VALUE);
        if (l.level.getGameTime() - l.desde < (long) (Ponto.TORRE_CAI * 20)) {
            Reparo.poeTorre(l.level, false);
        }
        for (Membro m : l.gente.values()) {
            if (m.solta != null) {
                m.solta.run();
                m.solta = null;
            }
        }
        double base = Tiers.playerHealth(l.tier);
        l.pain = nasce(l, ModEntities.PAIN.get(), Ponto.pain(), "pain_incursao", base * 3.2 * porGente(l, .8));
        l.pain.introFloor = .1f;
        l.vidaPain = l.pain.getHealth();
        l.freeza = nasce(l, ModEntities.FREEZA.get(), Ponto.freeza(), "freeza_aliado", base * 2.5);
        l.freeza.introFloor = .25f;
        olha(l.pain, Ponto.freeza());
        olha(l.freeza, Ponto.pain());
        l.pain.missionTarget(l.freeza);
        l.freeza.missionTarget(l.pain);
        l.troca = l.level.getGameTime() + 80;
        vai(l, Fase.SEGURA);
        titulo(l, "segura", 0xC7B8E6);
    }

    private static void olha(Mob mob, Vec3 at) {
        float yaw = (float) (Math.toDegrees(Math.atan2(at.z - mob.getZ(), at.x - mob.getX())) - 90);
        mob.setYRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setYHeadRot(yaw);
    }

    private static void segura(Luta l, long t) {
        if (some(l.pain) || some(l.freeza)) {
            acaba(l, false);
            return;
        }
        chegaGente(l);
        if (!vigia(l)) {
            return;
        }
        // what they take off him closes the crack sooner; he himself never falls here
        float vida = l.pain.getHealth();
        l.racha += 1 / FECHA_TICKS + Math.max(0, l.vidaPain - vida) / l.pain.getMaxHealth() * SHARE;
        if (vida < l.pain.getMaxHealth() * .45f) {
            l.pain.setHealth(l.pain.getMaxHealth());
        }
        l.vidaPain = l.pain.getHealth();
        if (l.freeza.getHealth() < l.freeza.getMaxHealth()) {
            l.freeza.setHealth(l.freeza.getHealth() + l.freeza.getMaxHealth() * .0004f);
        }
        long now = l.level.getGameTime();
        LivingEntity alvo = l.pain.getTarget();
        if (now >= l.troca && !Freeze.isFrozen(l.pain) || alvo == null || !alvo.isAlive()) {
            // two turns on the players for each one on Freeza
            List<ServerPlayer> up = dePe(l);
            up.remove(alvo);
            boolean noFreeza = alvo != l.freeza && l.pain.getRandom().nextFloat() < .45f || up.isEmpty();
            l.pain.missionTarget(noFreeza ? l.freeza : up.get(l.pain.getRandom().nextInt(up.size())));
            l.troca = now + 160 + l.pain.getRandom().nextInt(80);
        }
        if (l.freeza.getTarget() != l.pain) {
            l.freeza.missionTarget(l.pain);
        }
        // never far from the spot
        for (SoulBoss b : List.of(l.pain, l.freeza)) {
            if (plano(b, Ponto.PX, Ponto.PZ) > 62 || b.getY() < l.level.getMinBuildHeight()) {
                Vec3 at = topo(l.level, Ponto.PX + (b == l.pain ? 0 : 5), Ponto.PZ);
                b.teleportTo(at.x, at.y, at.z);
            }
        }
        l.barraRacha.setProgress((float) Math.max(0, 1 - l.racha));
        l.barraFreeza.setProgress(l.freeza.getHealth() / l.freeza.getMaxHealth());
        if (t % 20 == 0) {
            espalha();
            for (ServerPlayer p : todos(l)) {
                com.starkinhon.battlegroundsmod.universe.DbQuests.sync(p);
            }
        }
        if (l.racha >= 1) {
            l.racha = 1;
            comecaTraicao(l);
        }
    }

    private static boolean some(Entity e) {
        return e == null || e.isRemoved();
    }

    // ---- the crack closes, Freeza turns

    private static void comecaTraicao(Luta l) {
        for (SoulBoss b : List.of(l.pain, l.freeza)) {
            PowerLogic.interrupt(b);
            Freeze.freeAll(b);
            b.introHold = true;
            b.missionTarget(null);
            Intangible.shield(b, TRAI_TICKS + 20);
        }
        l.barraRacha.removeAllPlayers();
        Reparo.arruma(l.level, 120_000_000L);       // one long tick, hidden by the cut to the scene
        // the scene (client/fx/nk/Saida) draws them all; the real ones wait where it leaves them
        Vec3 de = topo(l.level, Ponto.PX, Ponto.PZ), ate = Ponto.rasgo().add(0, 6, 0), la = topo(l.level, Ponto.VX, Ponto.VZ);
        l.pain.setNoGravity(true);
        l.pain.teleportTo(de.x, de.y, de.z);
        Freeze.holdDriven(l.pain, TRAI_TICKS, age -> {
            double u = Math.max(0, Math.min(1, (age - 60) / 40.0)), k = u * u * u;
            return new Vec3(de.x + (ate.x - de.x) * k, de.y + (ate.y - de.y) * k, de.z + (ate.z - de.z) * k);
        }, 0);
        l.freeza.teleportTo(la.x, la.y, la.z);
        l.freeza.setDeltaMovement(Vec3.ZERO);
        int i = 0;
        for (ServerPlayer p : dePe(l)) {
            double x = Ponto.lugar(i).x, z = Ponto.lugar(i).z;
            i++;
            Vec3 at = topo(l.level, x, z);
            PowerLogic.interrupt(p);
            p.stopRiding();
            p.closeContainer();
            p.setDeltaMovement(Vec3.ZERO);
            p.connection.teleport(at.x, at.y, at.z, (float) (Math.toDegrees(Math.atan2(la.z - at.z, la.x - at.x)) - 90), 0);
            Runnable a = Freeze.hold(p, TRAI_TICKS + 20, age -> topo(l.level, x, z)), b = Intangible.shield(p, TRAI_TICKS + 20);
            l.gente.get(p.getUUID()).solta = () -> {
                a.run();
                b.run();
            };
        }
        olha(l.freeza, Ponto.lugar(0));
        l.gente.values().forEach(m -> m.pulou = false);
        cura(l);
        vai(l, Fase.TRAI);
    }

    // Whoever is still standing starts the last fight whole (Stark 2027-01-01).
    private static void cura(Luta l) {
        for (ServerPlayer p : dePe(l)) {
            p.setHealth(p.getMaxHealth());
            p.clearFire();
        }
    }

    private static void trai(Luta l, long t) {
        if (some(l.freeza)) {
            acaba(l, false);
            return;
        }
        if (!vigia(l)) {
            return;
        }
        if (t % 5 == 0 && t < TRAI_FALA - 10) {
            Reparo.arruma(l.level, 5_000_000L);     // what the first pass had no time for
        }
        if (t == PAIN_PASSA) {
            l.pain.discard();
        }
        if (t == TRAI_FALA) {
            l.freeza.introFace = maisPerto(l);
            l.barraFreeza.setColor(BossEvent.BossBarColor.RED);
        }
        if (t > TRAI_FALA) {
            l.barraFreeza.setProgress(Math.min(1, l.barraFreeza.getProgress() + 1f / (TRAI_TICKS - TRAI_FALA)));
        }
        if (t >= TRAI_TICKS) {
            fimTraicao(l);
        }
    }

    private static void fimTraicao(Luta l) {
        SoulBoss f = l.freeza;
        Vec3 la = topo(l.level, Ponto.VX, Ponto.VZ);
        f.teleportTo(la.x, la.y, la.z);
        if (!some(l.pain)) {
            l.pain.discard();
        }
        for (Membro m : l.gente.values()) {
            if (m.solta != null) {
                m.solta.run();
                m.solta = null;
            }
        }
        l.barraFreeza.setColor(BossEvent.BossBarColor.RED);
        l.barraFreeza.setName(Component.translatable("entity.soulsbattlegrounds.freeza"));
        f.introFace = null;
        f.introHold = false;
        f.introFloor = -1;
        f.missionFight("freeza_incursao", l.tier, Tiers.playerHealth(l.tier) * 2.2 * porGente(l, .75));
        f.setHealth(f.getMaxHealth());
        if (l.gente.values().stream().anyMatch(m -> m.conta)) {
            f.wishFight();                      // his soul is the prize of the path's end
        }
        Fx.burst(l.level, ParticleTypes.END_ROD, f.position().add(0, 1, 0), 60, .6, .25);
        f.missionTarget(maisPerto(l));
        l.troca = l.level.getGameTime() + 160;
        cura(l);
        vai(l, Fase.FREEZA);
        titulo(l, "freeza", 0xE24AA0);
    }

    private static ServerPlayer maisPerto(Luta l) {
        ServerPlayer best = null;
        for (ServerPlayer p : dePe(l)) {
            if (best == null || p.distanceToSqr(l.freeza) < best.distanceToSqr(l.freeza)) {
                best = p;
            }
        }
        return best;
    }

    // ---- the last fight

    private static void freeza(Luta l, long t) {
        if (some(l.freeza)) {
            acaba(l, false);
            return;
        }
        chegaGente(l);
        if (!vigia(l)) {
            return;
        }
        long now = l.level.getGameTime();
        LivingEntity alvo = l.freeza.getTarget();
        List<ServerPlayer> up = dePe(l);
        if (alvo == null || !up.contains(alvo) || now >= l.troca && !Freeze.isFrozen(l.freeza)) {
            if (up.size() > 1) {
                up.remove(alvo);
            }
            l.freeza.missionTarget(up.get(l.freeza.getRandom().nextInt(up.size())));
            l.troca = now + 140 + l.freeza.getRandom().nextInt(100);
        }
        if (plano(l.freeza, Ponto.PX, Ponto.PZ) > 72) {
            Vec3 at = topo(l.level, Ponto.PX, Ponto.PZ);
            l.freeza.teleportTo(at.x, at.y, at.z);
        }
        l.barraFreeza.setProgress(Math.max(0, l.freeza.getHealth() / l.freeza.getMaxHealth()));
    }

    // Whoever of the group shows up later comes in; whoever walks away is warned and then left out. False when it all ended.
    private static boolean vigia(Luta l) {
        for (ServerPlayer p : todos(l)) {
            Membro m = l.gente.get(p.getUUID());
            for (ServerBossEvent b : List.of(l.barraRacha, l.barraFreeza)) {
                if (b == l.barraFreeza || l.fase == Fase.SEGURA) {
                    b.addPlayer(p);
                }
            }
            double d = plano(p, Ponto.PX, Ponto.PZ);
            if (m.caiu) {
                if (d > 60) {
                    Vec3 at = topo(l.level, Ponto.PX, Ponto.PZ);
                    p.teleportTo(at.x, at.y + 8, at.z);
                }
            } else if (d > LONGE + 25) {
                sai(p, true);
            } else if (d > LONGE && !m.avisado) {
                m.avisado = true;
                p.displayClientMessage(Component.translatable("incursao.soulsbattlegrounds.longe").withStyle(ChatFormatting.RED), true);
            } else if (d < LONGE - 10) {
                m.avisado = false;
            }
        }
        if (luta != l) {
            return false;
        }
        if (dePe(l).isEmpty()) {
            acaba(l, false);
            return false;
        }
        return true;
    }

    private static void chegaGente(Luta l) {
        if (l.level.getGameTime() % 20 != 0 || l.gente.size() >= ArenaParty.MAX) {
            return;
        }
        Set<ServerPlayer> novos = new HashSet<>();
        for (ServerPlayer p : todos(l)) {
            for (ServerPlayer mate : ArenaParty.others(p)) {
                if (mate.level() == l.level && !l.gente.containsKey(mate.getUUID()) && livre(mate) && plano(mate, Ponto.PX, Ponto.PZ) < ENTRA) {
                    novos.add(mate);
                }
            }
        }
        for (ServerPlayer p : novos) {
            if (l.gente.size() < ArenaParty.MAX) {
                entra(l, p);
                espalha();
            }
        }
    }

    // ---------------------------------------------------------------- falling

    private static void onDeath(LivingDeathEvent event) {
        Luta l = luta;
        if (l == null) {
            return;
        }
        LivingEntity who = event.getEntity();
        if (who == l.freeza && l.fase == Fase.FREEZA) {
            venceu(l);
            return;
        }
        if (who == l.pain || who == l.freeza && l.fase != Fase.FIM) {
            // not even what erases everything takes them before their time
            event.setCanceled(true);
            who.setHealth(who.getMaxHealth() * .5f);
            return;
        }
        if (who instanceof ServerPlayer p && l.gente.containsKey(p.getUUID()) && !l.gente.get(p.getUUID()).caiu) {
            event.setCanceled(true);
            Membro m = l.gente.get(p.getUUID());
            m.caiu = true;
            PowerLogic.interrupt(p);
            Freeze.freeAll(p);
            p.setHealth(p.getMaxHealth());
            p.removeAllEffects();
            p.clearFire();
            p.getPersistentData().putInt(MODO, p.gameMode.getGameModeForPlayer().getId());
            p.setGameMode(GameType.SPECTATOR);
            l.level.sendParticles(ParticleTypes.POOF, p.getX(), p.getY() + .6, p.getZ(), 24, .4, .5, .4, .03);
            if (!dePe(l).isEmpty()) {
                p.displayClientMessage(Component.translatable("incursao.soulsbattlegrounds.caiu").withStyle(ChatFormatting.GRAY), true);
            }
        }
    }

    // A fighter again.
    private static void volta(ServerPlayer p) {
        if (!p.getPersistentData().contains(MODO)) {
            return;
        }
        GameType modo = GameType.byId(p.getPersistentData().getInt(MODO));
        p.getPersistentData().remove(MODO);
        p.setCamera(p);
        p.setGameMode(modo);
        p.setHealth(p.getMaxHealth());
        if (p.level().dimension() == NamekWorld.LEVEL) {
            Vec3 at = topo(p.serverLevel(), Ponto.HX, Ponto.HZ);
            p.teleportTo(at.x, at.y, at.z);
        }
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance = 0;
    }

    private static void sai(ServerPlayer p, boolean avisa) {
        Luta l = luta;
        Membro m = l == null ? null : l.gente.remove(p.getUUID());
        if (m == null) {
            return;
        }
        if (m.solta != null) {
            m.solta.run();
        }
        l.barraRacha.removePlayer(p);
        l.barraFreeza.removePlayer(p);
        volta(p);
        p.getPersistentData().putBoolean(LONGE_TAG, false);
        if (avisa) {
            p.displayClientMessage(Component.translatable("incursao.soulsbattlegrounds.saiu").withStyle(ChatFormatting.GRAY), false);
            manda(p);
            com.starkinhon.battlegroundsmod.universe.DbQuests.sync(p);
        }
    }

    // ---------------------------------------------------------------- the end

    private static void venceu(Luta l) {
        l.barraFreeza.setProgress(0);
        vai(l, Fase.FIM);
        for (ServerPlayer p : todos(l)) {
            if (l.gente.get(p.getUUID()).conta) {
                GuidedPath.namek(p);
            }
        }
        titulo(l, "venceu", 0xFFD84A);
    }

    private static void acaba(Luta l, boolean venceu) {
        luta = null;
        l.barraRacha.removeAllPlayers();
        l.barraFreeza.removeAllPlayers();
        if (l.pain != null) {
            l.pain.discard();
        }
        if (l.freeza != null && l.freeza.isAlive()) {
            l.freeza.discard();
        }
        for (UUID id : l.gente.keySet()) {
            Membro m = l.gente.get(id);
            if (m.solta != null) {
                m.solta.run();
            }
            ServerPlayer p = l.level.getServer().getPlayerList().getPlayer(id);
            if (p == null) {
                continue;
            }
            volta(p);
            p.getPersistentData().putBoolean(LONGE_TAG, !venceu);
            if (!venceu && p.level() == l.level) {
                // out of the spot: walking back to the ship is what starts it again
                Vec3 fora = fora(l.level);
                p.teleportTo(fora.x, fora.y, fora.z);
                p.connection.send(new ClientboundSetTitlesAnimationPacket(5, 60, 15));
                p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("incursao.soulsbattlegrounds.perdeu.sub")));
                p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("incursao.soulsbattlegrounds.perdeu").withStyle(s -> s.withColor(0xD8352A))));
            }
            com.starkinhon.battlegroundsmod.universe.DbQuests.sync(p);
        }
        Reparo.gravando = false;
        consertando = true;
        poeTorre = venceu;
        espalha(l.level);
        BattlegroundsMod.LOGGER.info("Incursão em Namek: {}", venceu ? "vencida" : "perdida");
    }

    // Open ground some 50 blocks from the spot.
    private static Vec3 fora(ServerLevel level) {
        for (int i = 0; i < 24; i++) {
            double a = Math.PI / 4 + (i % 2 == 0 ? 1 : -1) * (i / 2) * .12, x = Ponto.PX + Math.sin(a) * 50, z = Ponto.PZ + Math.cos(a) * 50;
            Vec3 at = topo(level, x, z);
            if (Math.abs(at.y - Ponto.chao(x, z)) < .6) {
                return at;
            }
        }
        return topo(level, Ponto.HX, Ponto.HZ);
    }

    private static Vec3 topo(ServerLevel level, double x, double z) {
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
        level.getChunk(bx >> 4, bz >> 4);
        return new Vec3(x, Math.max(Ponto.chao(x, z) - 30, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz)), z);
    }

    // The ground coming back over someone (or over what fell): up to the top.
    private static void desenterra(ServerLevel level) {
        AABB area = new AABB(Ponto.X0, level.getMinBuildHeight(), Ponto.Z0, Ponto.X1, level.getMaxBuildHeight(), Ponto.Z1);
        for (Entity e : level.getEntities((Entity) null, area, e -> (e instanceof LivingEntity || e instanceof ItemEntity) && !e.isSpectator())) {
            BlockPos p = BlockPos.containing(e.getX(), e.getY() + Math.min(.6, e.getBbHeight() * .5), e.getZ());
            if (level.getBlockState(p).isSuffocating(level, p)) {
                BlockPos.MutableBlockPos q = p.mutable();
                while (q.getY() < level.getMaxBuildHeight() && (level.getBlockState(q).isSuffocating(level, q) || level.getBlockState(q.above()).isSuffocating(level, q.above()))) {
                    q.move(0, 1, 0);
                }
                e.teleportTo(e.getX(), q.getY(), e.getZ());
                e.setDeltaMovement(Vec3.ZERO);
            }
        }
    }

    private static void titulo(Luta l, String key, int cor) {
        for (ServerPlayer p : todos(l)) {
            p.connection.send(new ClientboundSetTitlesAnimationPacket(8, 50, 14));
            p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("incursao.soulsbattlegrounds." + key + ".sub")));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("incursao.soulsbattlegrounds." + key).withStyle(s -> s.withColor(cor).withBold(true))));
        }
    }

    // ---------------------------------------------------------------- to the clients

    private static ModPayloads.IncursaoState estado(ServerLevel level) {
        Luta l = luta;
        boolean torre = Reparo.torre(level);
        if (l == null) {
            return new ModPayloads.IncursaoState(0, 0, 0, List.of(), -1, -1, 0, 0, torre);
        }
        int votos = (int) l.gente.values().stream().filter(m -> m.pulou).count();
        return new ModPayloads.IncursaoState(l.fase.ordinal(), l.cena, l.desde, List.copyOf(l.gente.keySet()), l.pain == null ? -1 : l.pain.getId(),
                l.freeza == null ? -1 : l.freeza.getId(), (float) l.racha, votos, torre);
    }

    private static void espalha() {
        if (luta != null) {
            espalha(luta.level);
        }
    }

    private static void espalha(ServerLevel level) {
        ModPayloads.IncursaoState s = estado(level);
        for (ServerPlayer p : level.players()) {
            PacketDistributor.sendToPlayer(p, s);
        }
    }

    private static void manda(ServerPlayer p) {
        ServerLevel level = p.server.getLevel(NamekWorld.LEVEL);
        if (p.level() == level && level != null) {
            PacketDistributor.sendToPlayer(p, estado(level));
        }
    }

    // /soul incursao [passo|segura|trai|freeza|fim|parar] (ops), to test: from anywhere, whatever the step.
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        LiteralArgumentBuilder<CommandSourceStack> base = Commands.literal("incursao").requires(s -> s.hasPermission(2))
                .executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    ServerLevel namek = p.server.getLevel(NamekWorld.LEVEL);
                    if (p.level() != namek) {
                        Vec3 at = Ponto.lugar(0);
                        p.teleportTo(namek, at.x, at.y, at.z, 150, 0);
                    }
                    return comeca(p) ? 1 : 0;
                })
                .then(Commands.literal("passo").executes(c -> {
                    GuidedPath.testaNamek(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("segura").executes(c -> luta == null || luta.fase != Fase.CENA ? 0 : pulaTeste(() -> comecaLuta(luta))))
                .then(Commands.literal("trai").executes(c -> luta == null || luta.fase != Fase.SEGURA ? 0 : pulaTeste(() -> luta.racha = 1)))
                .then(Commands.literal("fim").executes(c -> luta == null || luta.fase != Fase.FREEZA ? 0
                        : pulaTeste(() -> luta.freeza.hurt(luta.level.damageSources().playerAttack(todos(luta).get(0)), 1e6f))))
                .then(Commands.literal("parar").executes(c -> luta == null ? 0 : pulaTeste(() -> acaba(luta, false))));
        com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.comandos(base);
        return base;
    }

    private static int pulaTeste(Runnable r) {
        r.run();
        return 1;
    }
}
