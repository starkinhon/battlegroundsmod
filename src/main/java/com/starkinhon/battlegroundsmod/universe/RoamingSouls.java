// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.boss.BossSpec;
import com.starkinhon.battlegroundsmod.boss.WorldBossLeash;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.boss.SoulCeremony;
import com.starkinhon.battlegroundsmod.power.powers.aizen.AizenIllusion;
import com.starkinhon.battlegroundsmod.power.powers.makima.Puppets;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoClone;
import com.starkinhon.battlegroundsmod.challenge.ChallengeArenas;
import com.starkinhon.battlegroundsmod.power.Progression;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.skill.ChallengeSpec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// The SubAlmas out in the normal world (Stark 2026-11-11): any of them can turn up anywhere, in any biome, rare, and
// never more than two tiers above the player (a Tier 10 meets up to Tier 8), so the world grows with them. Sometimes
// two of different universes turn up already fighting each other (Shikamaru against Goku): walk in, finish both, take
// both souls. Nobody strong in the first minutes of a new player (the "Raditz in the face" of the first test).
public final class RoamingSouls {
    // /gamerule soulsSpawnTodasAlmas true (Stark 2026-12-24; also in the "Mundo" tab): every SubAlma and divine soul of the
    // challenge books can turn up in the normal world, beaten in its challenge or not and whatever the player's tier, also
    // with the progression off (arena mode, flat world, free world). How often stays the same: the draw, the divine ones'
    // DIVINE_CHANCE, MAX_AROUND and the rest after a kill. false (default): as described above.
    public static final GameRules.Key<GameRules.BooleanValue> ALL_SOULS =
            GameRules.register("soulsSpawnTodasAlmas", GameRules.Category.SPAWNING, GameRules.BooleanValue.create(false));

    // More of them (Stark 2026-12-04: "quero que aumente o spawn delas", the world was mostly the old common enemies and
    // the well made SubAlmas were rare): a draw every 30 s (was 75), 60% (was 40%), up to two around the player (was
    // one). The ones left behind go away (ROAM_TAG), so walking the world does not fill it with them.
    private static final int INTERVAL = 20 * 30;
    private static final double CHANCE = 0.6;
    private static final int MAX_AROUND = 2;
    private static final double FAR = 128;
    private static final String ROAM_TAG = "souls_roaming";
    // A divine soul the player already beat in its challenge, now and then out in the world too (Stark 2026-12-04:
    // "uma chance baixa de spawnar alma divina depois q vc derrota ela"): DIVINE_CHANCE of the draws that pass CHANCE,
    // about one every half hour of play; alone, one at a time, kept away DIVINE_AWAY after being beaten again.
    private static final double DIVINE_CHANCE = 0.03;
    private static final double DIVINE_NEARBY = 160;
    private static final int DIVINE_AWAY = 20 * 60 * 30;
    private static final double PAIR_CHANCE = 0.3;
    private static final int GRACE_TICKS = 20 * 60 * 5;
    private static final double NEARBY = 96;
    private static final int MIN_DIST = 40;
    private static final int MAX_DIST = 72;

    // After a SubAlma out in the world is beaten (Stark 2026-11-20: "as subalmas tao spawnando dps d derrotar?"): with
    // a draw every 75 s and the home biome picking its own 75% of the time, Goku in the Montanhas Paozu or Gaara in the
    // Deserto do Vento came back a minute or two after the kill, and it looked like the same one respawning. Now the
    // players who were there get a rest (QUIET, no roaming SubAlma for them) and that same one keeps away from them for
    // longer (SAME_AWAY). Kept on the player (persistent data, copied on death) and counted in the player's own play
    // time (2026-12-04): in singleplayer saving and quitting stopped the server and cleared the rest, so the same one
    // could come back right after loading the world.
    // Shorter since 2026-12-04 (was 5 and 20 min), with the faster draws above.
    private static final int QUIET = 20 * 60 * 2;
    private static final int SAME_AWAY = 20 * 60 * 10;
    private static final String QUIET_KEY = "souls_roam_quiet";
    private static final String AWAY_KEY = "souls_roam_away";

    private RoamingSouls() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(RoamingSouls::onServerTick);
        // LOWEST and not when cancelled: a death another listener takes back (a revive) is no kill
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, LivingDeathEvent.class, RoamingSouls::onDeath);
        // Not forgotten on logout (2026-11-27) nor on save and quit (2026-12-04); persistent data is not copied on death
        // by itself.
        NeoForge.EVENT_BUS.addListener((PlayerEvent.Clone event) -> {
            CompoundTag from = event.getOriginal().getPersistentData(), to = event.getEntity().getPersistentData();
            for (String key : new String[] {QUIET_KEY, AWAY_KEY}) {
                if (from.contains(key) && !to.contains(key)) {
                    to.put(key, from.get(key).copy());
                }
            }
        });
    }

    // A SubAlma of the world killed by a player: the rest for every player near it (the party that fought it too). A
    // divine soul counts only when it came here as a roaming one (ROAM_TAG), not Shenlong's or a final boss.
    private static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof SoulBoss boss) || boss.level().isClientSide
                || (boss.isBoss() && !boss.getTags().contains(ROAM_TAG))
                || boss.puppetOwner() != null || boss.dungeonFight() || boss.level().dimension() != Level.OVERWORLD
                || killer(event.getSource(), boss) == null) {
            return;
        }
        ChallengeSpec spec = ChallengeSpec.get();
        String id = boss.bossId();
        boolean divine = ChallengeArenas.isBoss(id);
        if (spec == null || spec.universeOf(id) == null || (divine && !boss.getTags().contains(ROAM_TAG))) {
            return;
        }
        ServerLevel level = (ServerLevel) boss.level();
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, boss.getBoundingBox().inflate(NEARBY))) {
            int now = playTime(player);
            CompoundTag data = player.getPersistentData();
            data.putInt(QUIET_KEY, now + QUIET);
            CompoundTag away = data.getCompound(AWAY_KEY);
            away.putInt(id, now + (divine ? DIVINE_AWAY : SAME_AWAY));
            data.put(AWAY_KEY, away);
        }
    }

    // The player behind the kill: the one of the blow or the one the game credits, or else the owner of what landed it
    // (2026-12-04: a Kage Bunshin, an Aizen illusion, a Makima puppet or a pet finishing it gave no rest). Null if none.
    private static ServerPlayer killer(DamageSource source, SoulBoss boss) {
        ServerPlayer player = SoulCeremony.credited(source, boss);
        if (player != null) {
            return player;
        }
        Entity by = source.getEntity() != null ? source.getEntity() : boss.getKillCredit();
        Entity owner = null;
        if (by instanceof NarutoClone clone) {
            owner = clone.ownerEntity();
        } else if (by instanceof AizenIllusion illusion) {
            owner = illusion.owner().map(((ServerLevel) boss.level())::getEntity).orElse(null);
        } else if (by instanceof SoulBoss puppet && puppet.puppetOwner() != null) {
            owner = puppet.puppetOwner();
        } else if (by instanceof LivingEntity living && Puppets.ownerOf(living) != null) {
            owner = Puppets.ownerOf(living);
        } else if (by instanceof OwnableEntity pet) {
            owner = pet.getOwner();
        }
        return owner instanceof ServerPlayer p && !p.isSpectator() ? p : null;
    }

    // The grace counts the player's whole time in this world (Stark 2026-11-27: "mundo ta vazio de subalma"): it used
    // tickCount, which starts over at every death and every login, so in a mod where you die a lot the first five
    // minutes never ended and nobody turned up.
    private static int playTime(ServerPlayer player) {
        return player.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.PLAY_TIME));
    }

    // Whether /gamerule soulsSpawnTodasAlmas is on.
    public static boolean allSouls(Level level) {
        return level.getGameRules().getBoolean(ALL_SOULS);
    }

    // True while that player rests after a kill.
    public static boolean resting(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(QUIET_KEY)) {
            return false;
        }
        if (playTime(player) >= data.getInt(QUIET_KEY)) {
            data.remove(QUIET_KEY);
            return false;
        }
        return true;
    }

    // The pool without the ones that player beat out in the world a short while ago.
    private static List<String> withoutRecent(ServerPlayer player, List<String> pool) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(AWAY_KEY)) {
            return pool;
        }
        CompoundTag away = data.getCompound(AWAY_KEY);
        int now = playTime(player);
        for (String id : new ArrayList<>(away.getAllKeys())) {
            if (now >= away.getInt(id)) {
                away.remove(id);
            }
        }
        if (away.isEmpty()) {
            data.remove(AWAY_KEY);
            return pool;
        }
        List<String> out = new ArrayList<>();
        for (String id : pool) {
            if (!away.contains(id)) {
                out.add(id);
            }
        }
        return out;
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % INTERVAL != 37) {
            return;
        }
        boolean everyone = allSouls(event.getServer().overworld());
        if (!everyone && !Progression.on(event.getServer())) {
            return;
        }
        cleanup(event.getServer().overworld());
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            ServerLevel level = player.serverLevel();
            // not in the introduction (Stark 2026-12-04, second audit: its last act is in the real Shibuya, past the five
            // minutes, and a SubAlma came down a roof at the Itadori with no skills)
            if (player.isSpectator() || !player.isAlive() || level.dimension() != Level.OVERWORLD
                    || com.starkinhon.battlegroundsmod.intro.Intro.busy(player)
                    || playTime(player) < GRACE_TICKS || level.getDifficulty() == Difficulty.PEACEFUL
                    || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) || resting(player)) {
                continue;
            }
            RandomSource random = level.getRandom();
            List<String> all = pool(Tiers.of(player), everyone);
            List<String> pool = withoutRecent(player, all);
            // the same everywhere (Stark 2026-11-27): the home biomes (more of them, and their own ones) left the other
            // biomes emptier and some SubAlmas turned up much less than others
            if (random.nextDouble() >= CHANCE) {
                continue;
            }
            if (random.nextDouble() < DIVINE_CHANCE && divine(level, player, random, everyone)) {
                continue;
            }
            boolean full = level.getEntitiesOfClass(SoulBoss.class, player.getBoundingBox().inflate(NEARBY),
                    boss -> all.contains(boss.bossId())).size() >= MAX_AROUND;
            if (pool.isEmpty() || full) {
                continue;
            }
            BlockPos at = spot(level, player, random);
            if (at == null) {
                continue;
            }
            String first = pick(player, pool, random, everyone);
            if (first == null) {
                continue;
            }
            Entity a = spawn(level, first, at);
            if (a == null || random.nextDouble() >= PAIR_CHANCE) {
                continue;
            }
            // The fight: a second one from another universe, a few blocks away, at each other's throat.
            ChallengeSpec spec = ChallengeSpec.get();
            ChallengeSpec.Universe firstUniverse = spec.universeOf(first);
            List<String> rivals = new ArrayList<>();
            for (String id : pool) {
                ChallengeSpec.Universe u = spec.universeOf(id);
                if (!id.equals(first) && (firstUniverse == null || u == null || !u.id().equals(firstUniverse.id()))) {
                    rivals.add(id);
                }
            }
            if (rivals.isEmpty()) {
                continue;
            }
            String second = pick(player, rivals, random, everyone);
            if (second == null) {
                continue;
            }
            Entity b = spawn(level, second, ground(level, at.getX() + 6, at.getZ() + 3));
            if (a instanceof SoulBoss ba && b instanceof SoulBoss bb) {
                ba.setTarget(bb);
                bb.setTarget(ba);
                ba.setLastHurtByMob(bb);
                bb.setLastHurtByMob(ba);
            }
        }
    }

    // A SubAlma not yet beaten in its challenge comes much less (Stark 2026-11-12): the way to meet Kuririn is his
    // challenge, and after it he turns up more in the world. A draw that lands on one not beaten only goes through
    // NOT_BEATEN of the times, else nobody comes this time; null then.
    private static final double NOT_BEATEN = 0.25;

    // A draw that misses one not beaten goes to one the player has beaten, if any (Stark 2026-11-27: the world was
    // empty; with few challenges done, three draws in four ended with nobody).
    private static String pick(ServerPlayer player, List<String> from, RandomSource random, boolean everyone) {
        if (from.isEmpty()) {
            return null;
        }
        String id = from.get(random.nextInt(from.size()));
        List<String> wins = ChallengeArenas.wins(player);
        if (everyone || wins.contains(id) || random.nextDouble() < NOT_BEATEN) {
            return id;
        }
        List<String> beaten = new ArrayList<>();
        for (String other : from) {
            if (wins.contains(other)) {
                beaten.add(other);
            }
        }
        return beaten.isEmpty() ? null : beaten.get(random.nextInt(beaten.size()));
    }

    // The SubAlmas of every challenge book whose tier is at most two above the player's (everyone: of any tier).
    private static List<String> pool(int playerTier, boolean everyone) {
        List<String> ids = new ArrayList<>();
        ChallengeSpec spec = ChallengeSpec.get();
        if (spec == null || spec.universos() == null) {
            return ids;
        }
        for (ChallengeSpec.Universe universe : spec.universos()) {
            if (universe.desafios() == null) {
                continue;
            }
            for (ChallengeSpec.Challenge challenge : universe.desafios()) {
                if (ChallengeArenas.isBoss(challenge.id())) {
                    continue;
                }
                Integer tier = null;
                try {
                    tier = BossSpec.get(challenge.id()).tier();
                } catch (RuntimeException ignored) {
                }
                if (tier != null && (everyone || tier >= playerTier - 2)) {
                    ids.add(challenge.id());
                }
            }
        }
        return ids;
    }

    private static Entity spawn(ServerLevel level, String id, BlockPos at) {
        if (at == null) {
            return null;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, id));
        if (type == EntityType.PIG) {
            return null;
        }
        Entity e = type.spawn(level, at, MobSpawnType.EVENT);
        if (e != null) {
            e.addTag(ROAM_TAG);
        }
        return e;
    }

    // A divine soul the player beat in its challenge (everyone: any of them), at 40-72 blocks, not when one is already around; false when none
    // came (then the SubAlma draw goes on as usual). Neutral like most roaming ones: the player goes after it.
    private static boolean divine(ServerLevel level, ServerPlayer player, RandomSource random, boolean everyone) {
        if (!level.getEntitiesOfClass(SoulBoss.class, player.getBoundingBox().inflate(DIVINE_NEARBY), SoulBoss::isBoss)
                .isEmpty()) {
            return false;
        }
        List<String> wins = ChallengeArenas.wins(player);
        List<String> gods = new ArrayList<>();
        ChallengeSpec spec = ChallengeSpec.get();
        if (spec == null || spec.universos() == null) {
            return false;
        }
        for (ChallengeSpec.Universe universe : spec.universos()) {
            if (universe.desafios() == null) {
                continue;
            }
            for (ChallengeSpec.Challenge challenge : universe.desafios()) {
                if (ChallengeArenas.isBoss(challenge.id()) && (everyone || wins.contains(challenge.id()))) {
                    gods.add(challenge.id());
                }
            }
        }
        gods = withoutRecent(player, gods);
        if (gods.isEmpty()) {
            return false;
        }
        BlockPos at = spot(level, player, random);
        // (a divine one stays out of the cities)
        if (at != null && UniverseSpawns.inStructure(level, at.getX(), at.getZ())) {
            return false;
        }
        Entity god = spawn(level, gods.get(random.nextInt(gods.size())), at);
        if (god == null) {
            return false;
        }
        WorldBossLeash.watch(god);
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(Vec3.atBottomCenterOf(at));
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.roaming.divina", god.getDisplayName())
                .withStyle(s -> s.withColor(0xFFD24A).withBold(true)), false);
        return true;
    }

    // A roaming SubAlma with no player within FAR goes away (SoulBoss never despawns by itself): with more of them
    // turning up, the ones left behind on a long walk would pile up in the world. A Makima puppet is hers and stays.
    private static void cleanup(ServerLevel level) {
        List<SoulBoss> gone = new ArrayList<>();
        for (SoulBoss boss : level.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(SoulBoss.class),
                b -> b.getTags().contains(ROAM_TAG) && b.puppetOwner() == null)) {
            if (level.getNearestPlayer(boss, FAR) == null) {
                gone.add(boss);
            }
        }
        for (SoulBoss boss : gone) {
            boss.discard();
        }
    }

    private static BlockPos spot(ServerLevel level, ServerPlayer player, RandomSource random) {
        // (a city is mostly houses: more tries than the 6 the open land needs)
        for (int i = 0; i < 24; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int dist = MIN_DIST + random.nextInt(MAX_DIST - MIN_DIST + 1);
            BlockPos pos = ground(level, player.getBlockX() + (int) Math.round(Math.cos(angle) * dist),
                    player.getBlockZ() + (int) Math.round(Math.sin(angle) * dist));
            if (pos != null) {
                return pos;
            }
        }
        return null;
    }

    // Dry, solid ground with room to stand, in a loaded chunk; or null. The same test as the universe mobs (Stark
    // 2026-11-12: no SubAlma ever seen): its old copy asked for pure air, so grass, flowers and snow failed the spot.
    private static BlockPos ground(ServerLevel level, int x, int z) {
        return UniverseSpawns.soulGround(level, x, z);
    }
}
