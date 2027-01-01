// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.animal.jjmob.JjAlvo;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.Fx;
import com.starkinhon.battlegroundsmod.power.Progression;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.world.Loaded;
import com.starkinhon.battlegroundsmod.world.Lugar;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// What to do at each Jujutsu structure (Stark 2027-01-01, the six he picked from the previews; "ve se faz essas missao direito, n vai
// fazer coisa bugada ou q é impossigvel de completar"). They stand aside from their biome's great place (world/Lugar, side()):
// - Tumbas do Corredor Estelar: down the well to the tree, with Toji in the way.
// - Depósito das Mil Portas: a trail leads to the right doors, a wrong one lets a curse out; then the vault.
// - Casa do Clã Zenin: the pit under the storehouse, and hold on in it until its door opens.
// - Ponte Yasohachi: the heads that come out of the burrow's holes, hit before they go back in.
// - Centro de Detenção: the floors of cells whose corridor never ends while something watches it, and what is under them.
// - Escola Abandonada: what is in the white box of the yard, taken to the roof.
// One at a time in each place, for everyone there together. What keeps it from ever getting stuck:
// - only winning spends the day: who dies, leaves, logs out or changes dimension is out of it and starts again when he comes back;
// - the blocks it needs (stairs, doors, floors) come back at its start and at each new step (mend), whatever the techniques broke;
// - its curses only show up where the players can walk to (JjTrilha), and one that got lost or stuck comes back beside them;
// - nothing of it is saved: a world closed in the middle comes back with the place open and no curse left over.
public final class JujutsuActivities {
    static final String TAG = "souls_jj_missao";
    private static final Map<String, Run> RUNS = new LinkedHashMap<>();

    private JujutsuActivities() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(JujutsuActivities::onServerTick);
        NeoForge.EVENT_BUS.addListener(JujutsuActivities::onClick);
        NeoForge.EVENT_BUS.addListener(JujutsuActivities::onDeath);
        NeoForge.EVENT_BUS.addListener(JujutsuActivities::onIncoming);
        NeoForge.EVENT_BUS.addListener(JujutsuActivities::onFall);
        NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent e) -> {
            // one of a mission that never ended (the world closed in the middle): it does not come back
            if (e.loadedFromDisk() && !e.getLevel().isClientSide() && e.getEntity().getTags().contains(TAG)) {
                e.setCanceled(true);
            }
        });
    }

    public static void resetStatics() {
        RUNS.clear();
        com.starkinhon.battlegroundsmod.item.JjItemFx.resetStatics();
    }

    // ================================================================ the places

    // One of the structures in the world: which, and the block of its own (0, 0, 0).
    public record Site(Lugar lugar, int x, int y, int z) {
        String key() {
            return lugar.name + "@" + x + "," + z;
        }

        BlockPos at(int dx, int dy, int dz) {
            return new BlockPos(x + dx, y + dy, z + dz);
        }

        Vec3 in(Entity e) {
            return e.position().subtract(x, y, z);
        }
    }

    // The structure a spot is in (only its own ground, not the woods round it), or null.
    public static Site site(ServerLevel level, BlockPos p) {
        if (level.dimension() != Level.OVERWORLD) {
            return null;
        }
        Lugar l = Lugar.at(level, p.getX(), p.getZ());
        if (l == null || !l.side() || !MissionJournal.JUJUTSU.contains(l.name)) {
            return null;
        }
        int[] m = l.middle(level, p.getX(), p.getZ());
        return m == null || Math.max(Math.abs(p.getX() - m[0]), Math.abs(p.getZ() - m[2])) > l.radius - 8 ? null : new Site(l, m[0], m[1], m[2]);
    }

    // ---- what the corner and the Diário ask

    private static String dayTag(String place) {
        return "souls_jj_" + place + "_dia";
    }

    private static String wonTag(String place) {
        return "souls_jj_" + place + "_venceu";
    }

    // What dying must not undo (StructureMissions.KEEP).
    static List<String> kept() {
        List<String> out = new ArrayList<>();
        for (String s : MissionJournal.JUJUTSU) {
            out.add(dayTag(s));
            out.add(wonTag(s));
        }
        return out;
    }

    static boolean free(ServerPlayer player, String place) {
        return player.getPersistentData().getLong(dayTag(place)) != player.level().getDayTime() / 24000L + 1;
    }

    static Run run(ServerPlayer player) {
        for (Run r : RUNS.values()) {
            if (r.members.contains(player.getUUID())) {
                return r;
            }
        }
        return null;
    }

    // How much each step of it asks for.
    static int[] goals(String place) {
        return switch (place) {
            case "portas", "detencao" -> new int[] {3, 1, 1};
            case "zenin" -> new int[] {1, JujutsuMissoes.Zenin.SECONDS, 1};
            case "yasohachi" -> new int[] {1, 12, 1};
            default -> new int[] {1, 1, 1};
        };
    }

    // The steps of a place's mission as the Diário counts them, and whether it is going on.
    static int[] steps(ServerPlayer player, String place) {
        Run r = run(player);
        return r != null && r.site.lugar().name.equals(place) ? r.steps() : null;
    }

    // The corner's line while one runs: its text, its count and the way.
    static DbActivities.Hud hud(ServerPlayer player) {
        Run r = run(player);
        if (r == null) {
            return null;
        }
        BlockPos to = r.way();
        return new DbActivities.Hud("est_" + r.site.lugar().name + "_" + r.step(), r.count(), r.goal(), to == null ? 0 : to.getX(), to == null ? 0 : to.getZ(), to != null);
    }

    // What whoever plays it looks at (the test that plays them from the start to the end, soulsdev): where the next thing to do is and
    // what is there to hit. Null when he is in none.
    public record View(String place, String step, int count, BlockPos aim, List<Entity> foes) {
    }

    public static View view(ServerPlayer player) {
        Run r = run(player);
        if (r == null) {
            return null;
        }
        List<Entity> foes = new ArrayList<>();
        for (List<UUID> l : List.of(r.targets, r.mobs)) {
            for (UUID u : l) {
                if (player.serverLevel().getEntity(u) instanceof Entity e && e.isAlive()) {
                    foes.add(e);
                }
            }
        }
        return new View(r.site.lugar().name, r.step(), r.count(), r.aim(), foes);
    }

    // ================================================================ every tick

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        int t = server.getTickCount();
        for (Iterator<Run> it = RUNS.values().iterator(); it.hasNext();) {
            Run r = it.next();
            try {
                r.beat(level);
            } catch (RuntimeException e) {
                com.starkinhon.battlegroundsmod.BattlegroundsMod.LOGGER.error("Mission of {} stopped", r.site.key(), e);
                r.over = true;
            }
            if (r.over) {
                r.clear(level);
                it.remove();
            }
        }
        if (t % 10 != 3) {
            return;
        }
        for (ServerPlayer player : List.copyOf(level.players())) {
            if (!player.isAlive() || player.isSpectator() || run(player) != null) {
                continue;
            }
            Site site = site(level, player.blockPosition());
            if (site == null) {
                continue;
            }
            Run going = RUNS.get(site.key());
            if (going == null) {
                // no one is on it: nothing of it may be left shut
                if (t % 100 == 3) {
                    open(level, site);
                }
                if (free(player, site.lugar().name) && Progression.on(player)) {
                    Run r = make(site);
                    if (r.starts(player)) {
                        RUNS.put(site.key(), r);
                        r.members.add(player.getUUID());
                        r.begin(level);
                        DbQuests.sync(player);
                    }
                }
            } else if (free(player, site.lugar().name) && going.joins(player)) {
                going.members.add(player.getUUID());
                DbQuests.sync(player);
            }
        }
    }

    private static Run make(Site site) {
        return switch (site.lugar().name) {
            case "tumbas" -> new JujutsuMissoes.Tumbas(site);
            case "portas" -> new JujutsuMissoes.Portas(site);
            case "zenin" -> new JujutsuMissoes.Zenin(site);
            case "yasohachi" -> new JujutsuMissoes.Yasohachi(site);
            case "detencao" -> new JujutsuMissoes.Detencao(site);
            default -> new JujutsuMissoes.Escola(site);
        };
    }

    private static void open(ServerLevel level, Site site) {
        if (site.lugar().name.equals("zenin")) {
            JujutsuMissoes.Zenin.bars(level, site, false);
        }
    }

    // ================================================================ one going on

    abstract static class Run {
        final Site site;
        final Set<UUID> members = new LinkedHashSet<>();
        final List<UUID> mobs = new ArrayList<>();
        // since when each one has been away from everybody, or did not take or give a blow
        private final Map<UUID, int[]> idle = new HashMap<>();
        final List<UUID> targets = new ArrayList<>();
        int stage, age;
        boolean over;

        Run(Site site) {
            this.site = site;
        }

        // ---- what each one says

        abstract boolean starts(ServerPlayer player);

        abstract void tick(ServerLevel level);

        // the corner's line (quest.soulsbattlegrounds.est_<place>_<step>), its count, and where its arrow points (null: nowhere)
        abstract String step();

        int count() {
            return 0;
        }

        int goal() {
            return 0;
        }

        BlockPos way() {
            return null;
        }

        // where the next thing to do is, also when the corner does not point there
        BlockPos aim() {
            return way();
        }

        abstract int[] steps();

        // the corners of the part it can't do without, from the place's middle
        abstract int[] needs();

        void enter(ServerLevel level) {
        }

        boolean click(ServerLevel level, ServerPlayer player, BlockPos pos) {
            return false;
        }

        // one of its heads or eyes was hit, or went back in without that
        void hit(ServerLevel level, JjAlvo target, ServerPlayer player) {
        }

        void missed(ServerLevel level, JjAlvo target) {
        }

        // a blow on one of its own: true when it must not land
        boolean blow(ServerLevel level, LivingEntity victim, float amount) {
            return false;
        }

        void end(ServerLevel level) {
        }

        boolean soft(ServerPlayer player) {
            return false;
        }

        boolean joins(ServerPlayer player) {
            return starts(player) || members.stream().anyMatch(u -> player.level().getPlayerByUUID(u) instanceof ServerPlayer p && p.distanceToSqr(player) < 24 * 24);
        }

        // ---- the same for all

        void begin(ServerLevel level) {
            mend(level);
            enter(level);
        }

        void go(ServerLevel level, int stage) {
            this.stage = stage;
            age = 0;
            mend(level);
            enter(level);
            for (ServerPlayer p : players(level)) {
                p.playNotifySound(SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.7f, 0.8f);
                DbQuests.sync(p);
                MissionJournal.send(p);
            }
        }

        List<ServerPlayer> players(ServerLevel level) {
            List<ServerPlayer> out = new ArrayList<>();
            for (UUID u : members) {
                if (level.getPlayerByUUID(u) instanceof ServerPlayer p) {
                    out.add(p);
                }
            }
            return out;
        }

        void beat(ServerLevel level) {
            age++;
            // who died, left the world or the place is out of it
            for (Iterator<UUID> it = members.iterator(); it.hasNext();) {
                UUID u = it.next();
                ServerPlayer p = level.getServer().getPlayerList().getPlayer(u);
                if (p == null) {
                    it.remove();
                    continue;
                }
                Vec3 in = site.in(p);
                boolean out = p.level() != level || p.isSpectator() || Math.max(Math.abs(in.x), Math.abs(in.z)) > site.lugar().radius + 12;
                if (out || !p.isAlive()) {
                    it.remove();
                    p.displayClientMessage(Component.translatable("message.soulsbattlegrounds.jj_missao_saiu"), true);
                    DbQuests.sync(p);
                    MissionJournal.send(p);
                }
            }
            if (members.isEmpty()) {
                over = true;
                return;
            }
            if (age % 20 == 0) {
                watch(level);
            }
            if (mending >= 0) {
                mendSome(level);
            }
            tick(level);
        }

        // Everyone in it gets the prize: MISSÃO CONCLUÍDA, the place's own item the first time (and again if he no longer has it).
        void win(ServerLevel level) {
            over = true;
            String place = site.lugar().name;
            for (ServerPlayer p : players(level)) {
                var tag = p.getPersistentData();
                tag.putLong(dayTag(place), level.getDayTime() / 24000L + 1);
                ItemStack prize = prize(place);
                boolean first = !tag.getBoolean(wonTag(place));
                tag.putBoolean(wonTag(place), true);
                if (!first && !place.equals("escola") && p.getInventory().hasAnyMatching(s -> s.is(prize.getItem()))) {
                    DbActivities.reward(p, place, 0.35, new ItemStack(ModItems.STRAW_DOLL.get(), 2));
                } else {
                    DbActivities.reward(p, place, first ? 0.6 : 0.35, prize);
                }
                DbQuests.sync(p);
            }
        }

        void clear(ServerLevel level) {
            for (UUID u : mobs) {
                gone(level, level.getEntity(u));
            }
            for (UUID u : targets) {
                gone(level, level.getEntity(u));
            }
            mobs.clear();
            targets.clear();
            end(level);
        }

        private static void gone(ServerLevel level, Entity e) {
            if (e != null && e.isAlive()) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, e.getX(), e.getY(0.5), e.getZ(), 14, 0.4, 0.5, 0.4, 0.02);
                e.discard();
            }
        }

        ServerPlayer anyone(ServerLevel level) {
            List<ServerPlayer> l = players(level);
            return l.isEmpty() ? null : l.get(level.random.nextInt(l.size()));
        }

        ServerPlayer nearest(ServerLevel level, Entity e) {
            ServerPlayer best = null;
            for (ServerPlayer p : players(level)) {
                if (best == null || e.distanceToSqr(p) < e.distanceToSqr(best)) {
                    best = p;
                }
            }
            return best;
        }

        // ---- its curses

        // A spot the player can walk to, so far from him.
        BlockPos spot(ServerLevel level, ServerPlayer p, int min, int max) {
            List<BlockPos> all = JjTrilha.from(level, p.blockPosition(), max, 900).spots(), good = new ArrayList<>();
            for (BlockPos b : all) {
                double d = Math.sqrt(b.distToCenterSqr(p.position()));
                if (d >= min && d <= max && level.getBlockState(b).getFluidState().isEmpty() && level.getBlockState(b.above(2)).getCollisionShape(level, b.above(2)).isEmpty()) {
                    good.add(b);
                }
            }
            if (!good.isEmpty()) {
                return good.get(level.random.nextInt(good.size()));
            }
            return all.isEmpty() ? p.blockPosition() : all.get(all.size() - 1);
        }

        private final int grupo = (int) (System.nanoTime() & 0x3FFFFFFF) + 1;

        private void join(Mob mob) {
            mob.addTag(TAG);
            MissionMobs.mark(mob);
            mob.setPersistenceRequired();
            mobs.add(mob.getUUID());
        }

        // The first of the kinds that exists.
        Mob curse(ServerLevel level, ServerPlayer target, BlockPos at, String... ids) {
            for (String id : ids) {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.fromNamespaceAndPath("soulsbattlegrounds", id)).orElse(null);
                if (type == null || !(type.spawn(level, at, MobSpawnType.EVENT) instanceof Mob mob)) {
                    continue;
                }
                join(mob);
                if (mob instanceof com.starkinhon.battlegroundsmod.animal.db.DbCreature c && c.novo()) {
                    // those of one stage fight as one band (animal/luta)
                    c.grupo(grupo + stage);
                }
                mob.setTarget(target);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY(0.5), mob.getZ(), 24, 0.5, 0.7, 0.5, 0.03);
                level.sendParticles(CURSE, mob.getX(), mob.getY(0.5), mob.getZ(), 24, 0.5, 0.7, 0.5, 0);
                level.playSound(null, at, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 0.5f, 1.5f);
                return mob;
            }
            return null;
        }

        // So many more with each friend along.
        int crowd(int n) {
            return n + members.size() - 1;
        }

        void wave(ServerLevel level, int n, int min, int max, String... ids) {
            for (int i = 0; i < n; i++) {
                ServerPlayer p = anyone(level);
                if (p != null) {
                    curse(level, p, spot(level, p, min, max), ids);
                }
            }
        }

        int alive(ServerLevel level) {
            mobs.removeIf(u -> !(level.getEntity(u) instanceof LivingEntity e) || !e.isAlive());
            return mobs.size();
        }

        // Every second: each one after the nearest player; whoever is far, on another floor or did nothing for too long comes back near him.
        private void watch(ServerLevel level) {
            alive(level);
            for (UUID u : List.copyOf(mobs)) {
                if (!(level.getEntity(u) instanceof Mob mob)) {
                    continue;
                }
                ServerPlayer p = nearest(level, mob);
                if (p == null) {
                    continue;
                }
                if (mob.getTarget() == null || !mob.getTarget().isAlive() || !members.contains(mob.getTarget().getUUID())) {
                    mob.setTarget(p);
                }
                int[] k = idle.computeIfAbsent(u, v -> new int[3]);
                boolean away = mob.distanceTo(p) > 26 || Math.abs(mob.getY() - p.getY()) > 7;
                boolean still = Math.round(mob.getHealth()) == k[2] && mob.distanceTo(p) > 5;
                k[0] = away ? k[0] + 1 : 0;
                k[1] = still ? k[1] + 1 : 0;
                k[2] = Math.round(mob.getHealth());
                if (k[0] > 6 || k[1] > 20) {
                    BlockPos b = spot(level, p, 4, 9);
                    level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY(0.5), mob.getZ(), 16, 0.4, 0.6, 0.4, 0.02);
                    mob.teleportTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
                    mob.fallDistance = 0;
                    mob.getNavigation().stop();
                    level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY(0.5), mob.getZ(), 16, 0.4, 0.6, 0.4, 0.02);
                    k[0] = k[1] = 0;
                }
                if (age > 20 * 60) {
                    mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false));
                }
            }
        }

        JjAlvo target(ServerLevel level, Vec3 at, float yaw, int kind, int life) {
            JjAlvo a = ModEntities.JJ_ALVO.get().create(level);
            if (a == null) {
                return null;
            }
            a.addTag(TAG);
            a.place(at, yaw, kind, life);
            level.addFreshEntity(a);
            targets.add(a.getUUID());
            return a;
        }

        int standing(ServerLevel level) {
            targets.removeIf(u -> !(level.getEntity(u) instanceof JjAlvo a) || !a.isAlive());
            return targets.size();
        }

        // ---- its blocks

        // Puts back what is missing of the part it needs, a few columns a tick: only where there is nothing now, never over what a
        // player or a technique built. The first step of a mission starts with all of it in place.
        void mend(ServerLevel level) {
            mending = 0;
        }

        private int mending = -1;

        private void mendSome(ServerLevel level) {
            int[] n = needs();
            int w = n[3] - n[0] + 1, all = w * (n[5] - n[2] + 1);
            List<AABB> bodies = new ArrayList<>();
            for (ServerPlayer q : players(level)) {
                bodies.add(q.getBoundingBox());
            }
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int k = 0; k < 700 && mending < all; k++, mending++) {
                int dx = n[0] + mending % w, dz = n[2] + mending / w;
                if (!Loaded.at(level, site.x + dx, site.z + dz)) {
                    continue;
                }
                site.lugar().column(dx, dz, (y, length, plan) -> {
                    if (plan.isAir() || !plan.getFluidState().isEmpty() || plan.hasBlockEntity()) {
                        return;
                    }
                    for (int dy = Math.max(y, n[1]); dy < y + length && dy <= n[4]; dy++) {
                        p.set(site.x + dx, site.y + dy, site.z + dz);
                        BlockState now = level.getBlockState(p);
                        if (!(now.isAir() || now.is(Blocks.FIRE) || now.getBlock() instanceof LiquidBlock)) {
                            continue;
                        }
                        AABB box = new AABB(p);
                        if (bodies.stream().noneMatch(box::intersects)) {
                            level.setBlock(p, plan, 2 | 16);
                        }
                    }
                });
            }
            if (mending >= all) {
                mending = -1;
            }
        }

        void sound(ServerLevel level, BlockPos at, SoundEvent s, float volume, float pitch) {
            level.playSound(null, at, s, SoundSource.HOSTILE, volume, pitch);
        }

        void say(ServerLevel level, String key) {
            for (ServerPlayer p : players(level)) {
                p.displayClientMessage(Component.translatable("message.soulsbattlegrounds." + key), true);
            }
        }

        boolean near(ServerPlayer p, int dx, int dy, int dz, double r) {
            return p.position().distanceToSqr(site.x + dx + 0.5, site.y + dy, site.z + dz + 0.5) < r * r;
        }

        // What he came for is taken.
        void touch(ServerLevel level, int dx, int dy, int dz) {
            BlockPos p = site.at(dx, dy, dz);
            level.sendParticles(ParticleTypes.END_ROD, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, 50, 0.5, 0.6, 0.5, 0.08);
            level.sendParticles(CURSE, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, 40, 0.6, 0.6, 0.6, 0);
            sound(level, p, SoundEvents.BEACON_ACTIVATE, 1f, 1.3f);
        }

        // A faint gleam on what is to be touched.
        void gleam(ServerLevel level, int dx, int dy, int dz) {
            if (age % 10 == 0) {
                level.sendParticles(ParticleTypes.END_ROD, site.x + dx + 0.5, site.y + dy + 0.6, site.z + dz + 0.5, 1, 0.25, 0.3, 0.25, 0.01);
            }
        }
    }

    static final DustParticleOptions CURSE = Fx.dust(0x6A3CC8, 1.4f);

    static ItemStack prize(String place) {
        return new ItemStack(switch (place) {
            case "tumbas" -> ModItems.BARRIER_SEAL.get();
            case "portas" -> ModItems.BLACK_ROPE.get();
            case "zenin" -> ModItems.SPLIT_SOUL_KATANA.get();
            case "yasohachi" -> ModItems.STORAGE_WORM.get();
            case "detencao" -> ModItems.PRISON_REALM.get();
            default -> ModItems.SUKUNA_FINGER.get();
        });
    }

    // ================================================================ what happens around

    private static void onClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Run r = run(player);
        if (r != null && r.click(player.serverLevel(), player, event.getPos())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    // One of the heads or eyes (animal/jjmob/JjAlvo) was hit by a player: whether it counts.
    public static boolean hit(JjAlvo target, ServerPlayer player) {
        Run r = run(player);
        if (r == null || !r.targets.remove(target.getUUID())) {
            return false;
        }
        r.hit(player.serverLevel(), target, player);
        return true;
    }

    public static void missed(JjAlvo target) {
        for (Run r : RUNS.values()) {
            if (target.level() instanceof ServerLevel level && r.targets.remove(target.getUUID())) {
                r.missed(level, target);
            }
        }
    }

    // A creature of a mission brought another into the fight (the worm's two halves, what hatches from the womb): that one counts too.
    public static void born(Mob parent, Mob child) {
        for (Run r : RUNS.values()) {
            if (r.mobs.contains(parent.getUUID())) {
                r.join(child);
                return;
            }
        }
    }

    private static void onIncoming(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level() instanceof ServerLevel level && victim.getTags().contains(TAG)) {
            for (Run r : RUNS.values()) {
                if (r.mobs.contains(victim.getUUID()) && r.blow(level, victim, event.getAmount())) {
                    event.setCanceled(true);
                    return;
                }
            }
        }
    }

    private static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Run r = run(player);
            if (r != null && r.soft(player)) {
                event.setCanceled(true);
            }
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && run(player) != null) {
            Run r = run(player);
            r.members.remove(player.getUUID());
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.jj_missao_saiu"), false);
        }
    }

    // A door open or shut, both halves.
    static void door(ServerLevel level, BlockPos low, boolean open) {
        BlockState s = level.getBlockState(low);
        if (s.getBlock() instanceof DoorBlock d && s.getValue(DoorBlock.OPEN) != open) {
            d.setOpen(null, level, s, low, open);
        }
    }

    // As strong as makes a fair fight for this player: one tier under him.
    static void fair(Entity e, ServerPlayer player) {
        if (e instanceof SoulBoss boss) {
            boss.dungeonTier(Tiers.clamp(Tiers.of(player) + 1));
        }
    }

    // Carries a player some blocks away without a jolt: the speed and the look stay.
    static void shift(ServerPlayer p, double dx, double dy, double dz) {
        p.connection.teleport(p.getX() + dx, p.getY() + dy, p.getZ() + dz, p.getYRot(), p.getXRot(), Set.copyOf(List.of(RelativeMovement.values())));
    }

}
