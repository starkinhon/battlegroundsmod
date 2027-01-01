// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.animal.jjmob.JjAlvo;
import com.starkinhon.battlegroundsmod.universe.JujutsuActivities.Run;
import com.starkinhon.battlegroundsmod.universe.JujutsuActivities.Site;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// The six missions of the Jujutsu structures (JujutsuActivities). Every spot here is in the place's own blocks, from its middle and
// its y 0, as its preview drew it (tools/mundo/lugar: Tumbas, Portas, Zenin, Yasohachi, Detencao, Escola).
final class JujutsuMissoes {
    private JujutsuMissoes() {
    }

    // ================================================================ Tumbas do Corredor Estelar

    static final class Tumbas extends Run {
        private static final int BOTTOM = -79;
        private UUID toji;
        private boolean left;

        Tumbas(Site site) {
            super(site);
        }

        @Override
        boolean starts(ServerPlayer p) {
            Vec3 in = site.in(p);
            return in.y < 14 && Math.hypot(in.x, in.z) < 97;
        }

        @Override
        void enter(ServerLevel level) {
            if (stage == 1) {
                ServerPlayer p = anyone(level);
                Entity e = p == null ? null : curse(level, p, JjTrilha.stand(level, site.at(0, BOTTOM, 14)), "toji");
                if (e != null) {
                    toji = e.getUUID();
                    JujutsuActivities.fair(e, p);
                    e.setCustomNameVisible(false);
                }
            }
        }

        @Override
        void tick(ServerLevel level) {
            switch (stage) {
                case 0 -> {
                    for (ServerPlayer p : players(level)) {
                        Vec3 in = site.in(p);
                        if (in.y < BOTTOM + 6 && Math.hypot(in.x, in.z) < 40) {
                            go(level, 1);
                            return;
                        }
                    }
                }
                case 1 -> {
                    // he is gone: beaten, or lost in some way that is not the player's fault
                    if (age > 20 && alive(level) == 0) {
                        go(level, 2);
                    }
                }
                default -> {
                    gleam(level, 0, BOTTOM + 1, -2);
                    for (ServerPlayer p : players(level)) {
                        if (near(p, 0, BOTTOM, -2, 2.6)) {
                            touch(level, 0, BOTTOM, -2);
                            win(level);
                            return;
                        }
                    }
                }
            }
        }

        // He never dies here: when he has had enough he goes.
        @Override
        boolean blow(ServerLevel level, LivingEntity victim, float amount) {
            if (!victim.getUUID().equals(toji)) {
                return false;
            }
            if (left) {
                return true;
            }
            if (victim.getHealth() - amount > victim.getMaxHealth() * 0.35f) {
                return false;
            }
            left = true;
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, victim.getX(), victim.getY(0.5), victim.getZ(), 30, 0.4, 0.7, 0.4, 0.02);
            sound(level, victim.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.2f, 0.6f);
            level.getServer().execute(victim::discard);
            return true;
        }

        @Override
        String step() {
            return stage == 0 ? "descer" : stage == 1 ? "luta" : "arvore";
        }

        @Override
        BlockPos way() {
            return stage == 2 ? site.at(0, BOTTOM, -2) : null;
        }

        @Override
        BlockPos aim() {
            return stage == 0 ? site.at(0, BOTTOM, 24) : way();
        }

        @Override
        int[] steps() {
            return new int[] {stage > 0 ? 1 : 0, stage > 1 ? 1 : 0, 0};
        }

        @Override
        int[] needs() {
            return stage == 0 ? new int[] {-96, -82, -96, 96, 4, 96} : new int[] {-38, -82, -38, 38, -72, 38};
        }
    }

    // ================================================================ Depósito das Mil Portas

    static final class Portas extends Run {
        private static final int W = 34, NB = -24, A = 6, GOAL = 3;
        // the doors with a room behind them: wall, place along it, storey
        private static final int[][] ROOMS = {{0, -20, 4}, {1, 12, 4}, {3, -8, 4}, {0, 14, 2}, {1, -22, 1}, {3, 18, 2}, {2, 22, 6}, {1, 4, 6}, {3, 20, 5}, {2, -20, 3}};
        private final List<Integer> order = new ArrayList<>();
        private final Set<BlockPos> wrong = new HashSet<>();
        private JjTrilha trail;
        private int found;

        Portas(Site site) {
            super(site);
            for (int i = 0; i < ROOMS.length; i++) {
                order.add(i);
            }
        }

        // along wall d: o to its right, k out from the middle
        private BlockPos at(int d, int o, int y, int k) {
            int dx = d == 1 ? k : d == 3 ? -k : d == 0 ? -o : o, dz = d == 0 ? -k : d == 2 ? k : d == 1 ? -o : o;
            return site.at(dx, y, dz);
        }

        private BlockPos room(int i, int k) {
            int[] r = ROOMS[i];
            return at(r[0], r[1], NB + r[2] * A + 1, k);
        }

        @Override
        boolean starts(ServerPlayer p) {
            Vec3 in = site.in(p);
            return Math.abs(in.x) < W && Math.abs(in.z) < W && in.y < 8 && in.y > NB - 1;
        }

        @Override
        void begin(ServerLevel level) {
            Collections.shuffle(order, new java.util.Random(level.random.nextLong()));
            super.begin(level);
            for (int i = 0; i < ROOMS.length; i++) {
                JujutsuActivities.door(level, room(i, W), false);
            }
            JujutsuActivities.door(level, site.at(0, NB + 1, -W), false);
        }

        private BlockPos target() {
            return found < GOAL ? room(order.get(found), W + 4) : site.at(0, NB + 1, -W - 11);
        }

        @Override
        void tick(ServerLevel level) {
            List<ServerPlayer> all = players(level);
            if (stage < 2) {
                // the way is looked for again now and then: someone may have broken or built something on it
                if (trail == null || age % 600 == 0) {
                    trail = JjTrilha.from(level, target(), 82, 30000);
                }
                if (age % 4 == 0) {
                    for (ServerPlayer p : all) {
                        show(level, p);
                    }
                }
                for (ServerPlayer p : all) {
                    Vec3 in = site.in(p);
                    if (stage == 0 && p.position().distanceToSqr(Vec3.atBottomCenterOf(target())) < 3.6 * 3.6) {
                        sound(level, target(), SoundEvents.AMETHYST_BLOCK_RESONATE, 1.4f, 0.8f + 0.2f * found);
                        level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY(1), p.getZ(), 24, 0.6, 0.8, 0.6, 0.03);
                        found++;
                        trail = null;
                        go(level, found < GOAL ? 0 : 1);
                        if (stage == 1) {
                            JujutsuActivities.door(level, site.at(0, NB + 1, -W), true);
                        }
                        return;
                    }
                    if (stage == 1 && in.z < -W - 8 && Math.abs(in.x) < 15 && in.y < NB + 12) {
                        go(level, 2);
                        return;
                    }
                }
                return;
            }
            if (stage == 2) {
                if (age > 20 && alive(level) == 0) {
                    go(level, 3);
                }
                return;
            }
            gleam(level, 0, NB + 3, -61);
            for (ServerPlayer p : all) {
                if (near(p, 0, NB + 1, -61, 2.6)) {
                    touch(level, 0, NB + 2, -61);
                    win(level);
                    return;
                }
            }
        }

        // The residue someone left: it runs along the floor from his feet to the door.
        private void show(ServerLevel level, ServerPlayer p) {
            BlockPos from = trail.left(p.blockPosition()) >= 0 ? p.blockPosition() : JjTrilha.stand(level, p.blockPosition());
            if (from == null) {
                return;
            }
            List<BlockPos> way = trail.way(from, 44);
            for (int i = 2; i < way.size(); i++) {
                if ((i - age / 4) % 5 == 0) {
                    BlockPos b = way.get(i);
                    level.sendParticles(p, JujutsuActivities.CURSE, true, b.getX() + 0.5, b.getY() + 0.25, b.getZ() + 0.5, 3, 0.16, 0.08, 0.16, 0);
                }
            }
        }

        @Override
        void enter(ServerLevel level) {
            if (stage == 2) {
                int n = crowd(1);
                for (int i = 0; i < n; i++) {
                    put(level, i * 4 - (n - 1) * 2, -54, "jj_portador", "jj_sino");
                }
                for (int i = 0; i < crowd(3); i++) {
                    put(level, (i % 2 == 0 ? 1 : -1) * (5 + i), -50, "jj_boneco");
                }
            }
        }

        private void put(ServerLevel level, int dx, int dz, String... ids) {
            ServerPlayer p = anyone(level);
            BlockPos at = JjTrilha.stand(level, site.at(Mth.clamp(dx, -12, 12), NB + 1, dz));
            if (p != null) {
                curse(level, p, at == null ? spot(level, p, 4, 10) : at, ids);
            }
        }

        @Override
        boolean click(ServerLevel level, ServerPlayer player, BlockPos pos) {
            BlockState s = level.getBlockState(pos);
            if (!(s.getBlock() instanceof DoorBlock) || stage > 1) {
                return false;
            }
            BlockPos low = s.getValue(DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER ? pos.below() : pos;
            Vec3 in = Vec3.atBottomCenterOf(low).subtract(site.x(), site.y(), site.z());
            if (Math.max(Math.abs(in.x), Math.abs(in.z)) < W - 1 || low.equals(site.at(0, NB + 1, -W)) && stage == 1 || found < GOAL && low.equals(room(order.get(found), W))) {
                return false;
            }
            if (low.equals(site.at(0, NB + 1, -W))) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.jj_porta_trancada"), true);
                sound(level, low, SoundEvents.CHAIN_PLACE, 1f, 0.6f);
                return true;
            }
            // the entrance's own, on the ground storey in the middle of the south wall
            if (in.z > W - 1 && Math.abs(in.x) < 5 && Math.abs(in.y) < 4) {
                return false;
            }
            for (int i = 0; i < found; i++) {
                if (low.equals(room(order.get(i), W))) {
                    return false;
                }
            }
            if (wrong.add(low) && alive(level) < 4) {
                curse(level, player, spot(level, player, 1, 4), "jj_transfigurado", "jj_boneco");
                level.sendParticles(ParticleTypes.SQUID_INK, low.getX() + 0.5, low.getY() + 1, low.getZ() + 0.5, 20, 0.3, 0.6, 0.3, 0.05);
            }
            return false;
        }

        @Override
        void end(ServerLevel level) {
            for (int i = 0; i < ROOMS.length; i++) {
                JujutsuActivities.door(level, room(i, W), true);
            }
            JujutsuActivities.door(level, site.at(0, NB + 1, -W), true);
        }

        @Override
        String step() {
            return stage == 0 ? "rastro" : stage == 1 ? "fundo" : stage == 2 ? "guardas" : "pergaminho";
        }

        @Override
        int count() {
            return stage == 0 ? found : 0;
        }

        @Override
        int goal() {
            return stage == 0 ? GOAL : 0;
        }

        @Override
        BlockPos way() {
            return stage == 1 ? site.at(0, NB + 1, -W - 11) : stage == 3 ? site.at(0, NB + 1, -61) : null;
        }

        @Override
        BlockPos aim() {
            return stage < 2 ? target() : way();
        }

        @Override
        int[] steps() {
            return new int[] {found, stage > 2 ? 1 : 0, 0};
        }

        @Override
        int[] needs() {
            return stage < 2 ? new int[] {-W - 8, NB - 1, -W - 8, W + 8, 24, W + 8} : new int[] {-15, NB - 1, -63, 15, NB + 11, -35};
        }
    }

    // ================================================================ Casa do Clã Zenin

    static final class Zenin extends Run {
        private static final int PZ = -40, PB = -30, PG = -15;
        static final int SECONDS = 80;
        private final Map<UUID, Integer> away = new HashMap<>();

        Zenin(Site site) {
            super(site);
        }

        // The bars over the way out of the pit, there or not.
        static void bars(ServerLevel level, Site site, boolean shut) {
            for (int y = PB + 1; y <= PB + 4; y++) {
                for (int z = -41; z <= -39; z++) {
                    BlockPos p = site.at(-13, y, z);
                    BlockState s = level.getBlockState(p);
                    if (shut && !s.is(Blocks.IRON_BARS)) {
                        level.setBlock(p, Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true), 2 | 16);
                    } else if (!shut && s.is(Blocks.IRON_BARS)) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
                    }
                }
            }
        }

        private boolean under(Vec3 in) {
            return in.y < -3 && in.y > PB - 2 && Math.abs(in.x) < 38 && in.z > -64 && in.z < -14;
        }

        // The pit with the open cells round its bottom.
        private boolean pit(Vec3 in) {
            return in.y < PG - 3 && Math.hypot(in.x - 0.5, in.z - PZ - 0.5) < (in.y < PB + 6 ? 20 : 12.4);
        }

        @Override
        boolean starts(ServerPlayer p) {
            Vec3 in = site.in(p);
            return under(in) || in.x > 29 && in.x < 46 && in.z > -48 && in.z < -32 && in.y < 12;
        }

        // Jumping down the hole is how one gets in: it does not hurt.
        @Override
        boolean soft(ServerPlayer p) {
            return pit(site.in(p));
        }

        @Override
        void tick(ServerLevel level) {
            if (stage == 0) {
                for (ServerPlayer p : players(level)) {
                    Vec3 in = site.in(p);
                    if (pit(in) && in.y < PB + 4 && Math.hypot(in.x, in.z - PZ) < 10.5) {
                        go(level, 1);
                        return;
                    }
                }
                return;
            }
            if (stage == 1) {
                int second = age / 20;
                if (age % 20 == 1) {
                    bars(level, site, true);
                    for (ServerPlayer p : players(level)) {
                        boolean out = !pit(site.in(p));
                        int n = out ? away.merge(p.getUUID(), 1, Integer::sum) : 0;
                        if (!out) {
                            away.remove(p.getUUID());
                        } else if (n > 5) {
                            members.remove(p.getUUID());
                            away.remove(p.getUUID());
                            p.displayClientMessage(Component.translatable("message.soulsbattlegrounds.jj_poco_saiu"), false);
                            DbQuests.sync(p);
                        } else {
                            p.displayClientMessage(Component.translatable("message.soulsbattlegrounds.jj_poco_volte", 6 - n), true);
                        }
                    }
                }
                if (age % 200 == 40 && second < SECONDS - 8 && alive(level) < 6) {
                    int n = crowd(2 + second / 30);
                    for (int i = 0; i < n && alive(level) < 7; i++) {
                        ServerPlayer p = anyone(level);
                        if (p == null) {
                            return;
                        }
                        double a = level.random.nextDouble() * Math.PI * 2;
                        BlockPos at = JjTrilha.stand(level, site.at((int) Math.round(Math.cos(a) * 9), PB + 1, PZ + (int) Math.round(Math.sin(a) * 9)));
                        boolean big = second >= 50 && i == 0;
                        curse(level, p, at == null ? spot(level, p, 3, 10) : at, big ? new String[] {"jj_solta", "jj_oni"} : i % 2 == 0
                                ? new String[] {"jj_transfigurado"} : new String[] {"jj_verme"});
                    }
                }
                if (second >= SECONDS) {
                    for (UUID u : List.copyOf(mobs)) {
                        if (level.getEntity(u) instanceof Entity e) {
                            level.sendParticles(ParticleTypes.LARGE_SMOKE, e.getX(), e.getY(0.5), e.getZ(), 20, 0.5, 0.6, 0.5, 0.03);
                            e.discard();
                        }
                    }
                    mobs.clear();
                    bars(level, site, false);
                    sound(level, site.at(-13, PB + 2, -40), SoundEvents.IRON_DOOR_OPEN, 2f, 0.6f);
                    go(level, 2);
                }
                return;
            }
            gleam(level, 0, PG + 2, -58);
            for (ServerPlayer p : players(level)) {
                if (near(p, 0, PG + 1, -58, 2.8)) {
                    touch(level, 0, PG + 2, -58);
                    win(level);
                    return;
                }
            }
        }

        @Override
        void end(ServerLevel level) {
            bars(level, site, false);
        }

        @Override
        String step() {
            return stage == 0 ? "descer" : stage == 1 ? "aguentar" : "altar";
        }

        @Override
        int count() {
            return stage == 1 ? Math.min(SECONDS, age / 20) : 0;
        }

        @Override
        int goal() {
            return stage == 1 ? SECONDS : 0;
        }

        @Override
        BlockPos way() {
            return stage == 2 ? site.at(0, PG + 1, -58) : null;
        }

        @Override
        BlockPos aim() {
            return stage == 0 ? site.at(0, PG + 1, PZ + 14) : way();
        }

        @Override
        int[] steps() {
            return new int[] {stage > 0 ? 1 : 0, stage > 1 ? SECONDS : stage == 1 ? count() : 0, 0};
        }

        @Override
        int[] needs() {
            return new int[] {-36, PB - 1, -64, 46, 2, -16};
        }
    }

    // ================================================================ Ponte Yasohachi

    static final class Yasohachi extends Run {
        private static final int TX = -45, TZ = 14, TR = 14, FU = -42, GOAL = 12;
        private final List<Vec3> holes = new ArrayList<>();
        private int hits, lost, next = 30;

        Yasohachi(Site site) {
            super(site);
            // the ones low enough to hit from the floor (the same sum as tools/mundo/lugar/Yasohachi.toca)
            for (int i = 1; i <= 6; i++) {
                double a = Math.toRadians(i * 137.5), h = 1.6 + i * 0.46, q = Math.sqrt(Math.max(9, TR * TR - h * h));
                holes.add(new Vec3(TX + 0.5 + Math.cos(a) * (q - 0.7), FU + 1 + h - 0.35, TZ + 0.5 + Math.sin(a) * (q - 0.7)));
            }
        }

        private boolean burrow(Vec3 in) {
            return in.y < FU + 16 && in.y > FU - 2 && Math.hypot(in.x - TX, in.z - TZ) < TR;
        }

        @Override
        boolean starts(ServerPlayer p) {
            Vec3 in = site.in(p);
            return Math.max(Math.abs(in.x), Math.abs(in.z)) < 74;
        }

        @Override
        void tick(ServerLevel level) {
            List<ServerPlayer> inside = new ArrayList<>();
            for (ServerPlayer p : players(level)) {
                if (burrow(site.in(p))) {
                    inside.add(p);
                }
            }
            if (stage == 0) {
                if (!inside.isEmpty()) {
                    go(level, 1);
                }
                return;
            }
            if (stage == 1) {
                // nobody in there: they wait
                if (!inside.isEmpty() && --next <= 0) {
                    int most = Math.min(3, 1 + hits / 4) + members.size() - 1;
                    if (standing(level) < most) {
                        pop(level, inside.get(level.random.nextInt(inside.size())));
                    }
                    next = 14 + level.random.nextInt(12);
                }
                return;
            }
            if (age > 20 && alive(level) == 0) {
                win(level);
            }
        }

        private void pop(ServerLevel level, ServerPlayer p) {
            // slower the more of them got away, so anyone gets there
            int life = Math.min(150, 55 + lost * 9);
            Vec3 at = null;
            for (int k = 0; k < 12 && at == null; k++) {
                Vec3 v;
                if (level.random.nextInt(3) > 0) {
                    v = holes.get(level.random.nextInt(holes.size()));
                } else {
                    double a = level.random.nextDouble() * Math.PI * 2, r = 2 + level.random.nextDouble() * 7;
                    BlockPos b = site.at(TX + (int) Math.round(Math.cos(a) * r), FU + 1, TZ + (int) Math.round(Math.sin(a) * r));
                    if (!JjTrilha.stands(level, b)) {
                        continue;
                    }
                    v = new Vec3(b.getX() - site.x() + 0.5, FU + 1, b.getZ() - site.z() + 0.5);
                }
                Vec3 w = v.add(site.x(), site.y(), site.z());
                boolean taken = w.distanceToSqr(p.position()) < 2.2 * 2.2;
                for (UUID u : targets) {
                    taken |= level.getEntity(u) instanceof JjAlvo a && a.position().distanceToSqr(w) < 2 * 2;
                }
                at = taken ? null : w;
            }
            if (at != null) {
                Vec3 look = at.y > site.y() + FU + 1.2 ? new Vec3(site.x() + TX + 0.5, 0, site.z() + TZ + 0.5) : p.position();
                target(level, at, (float) Math.toDegrees(Math.atan2(-(look.x - at.x), look.z - at.z)), JjAlvo.HEAD, life);
            }
        }

        @Override
        void hit(ServerLevel level, JjAlvo target, ServerPlayer player) {
            hits++;
            player.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, net.minecraft.sounds.SoundSource.PLAYERS, 0.8f, 0.7f + hits * 0.05f);
            for (ServerPlayer p : players(level)) {
                DbQuests.sync(p);
            }
            if (hits >= GOAL && stage == 1) {
                for (UUID u : targets) {
                    if (level.getEntity(u) instanceof Entity e) {
                        e.discard();
                    }
                }
                targets.clear();
                for (UUID u : mobs) {
                    if (level.getEntity(u) instanceof Entity e) {
                        e.discard();
                    }
                }
                mobs.clear();
                go(level, 2);
            }
        }

        @Override
        void missed(ServerLevel level, JjAlvo target) {
            lost++;
            ServerPlayer p = nearest(level, target);
            if (p != null && stage == 1 && lost % 2 == 0 && alive(level) < 4) {
                curse(level, p, spot(level, p, 3, 9), "jj_verme");
            }
        }

        @Override
        void enter(ServerLevel level) {
            if (stage == 2) {
                wave(level, crowd(1), 5, 11, "jj_olhos");
                wave(level, crowd(2), 4, 11, "jj_verme");
            }
        }

        @Override
        String step() {
            return stage == 0 ? "toca" : stage == 1 ? "cabecas" : "luta";
        }

        @Override
        int count() {
            return stage == 1 ? hits : 0;
        }

        @Override
        int goal() {
            return stage == 1 ? GOAL : 0;
        }

        @Override
        BlockPos way() {
            return stage == 0 ? site.at(TX, FU + 1, TZ) : null;
        }

        @Override
        BlockPos aim() {
            return stage == 1 ? site.at(TX, FU + 1, TZ) : way();
        }

        @Override
        int[] steps() {
            return new int[] {stage > 0 ? 1 : 0, Math.min(GOAL, hits), 0};
        }

        @Override
        int[] needs() {
            return stage == 0 ? new int[] {-62, FU - 1, -16, 16, 2, 32} : new int[] {TX - 16, FU - 1, TZ - 16, TX + 16, FU + 1, TZ + 16};
        }
    }

    // ================================================================ Centro de Detenção

    static final class Detencao extends Run {
        private static final int X0 = -36, Z0 = -34, A = 6, FU = -24, LIMIT = 24;
        private final UUID[] eye = new UUID[4];
        private final BlockPos[] spots = new BlockPos[4];
        private final Map<UUID, Double> last = new HashMap<>();
        private int found, wave;

        Detencao(Site site) {
            super(site);
        }

        @Override
        boolean starts(ServerPlayer p) {
            Vec3 in = site.in(p);
            return Math.abs(in.x) < 37 && in.z > Z0 && in.z < -13 && in.y > -2 && in.y < 26;
        }

        @Override
        void enter(ServerLevel level) {
            if (stage == 0) {
                for (int f = 1; f < 4; f++) {
                    hide(level, f);
                }
            } else if (stage == 2) {
                wave = 1;
                ServerPlayer p = anyone(level);
                if (p != null) {
                    BlockPos at = JjTrilha.stand(level, site.at(0, FU + 1, 24));
                    curse(level, p, at == null ? spot(level, p, 5, 12) : at, "jj_utero");
                    wave(level, members.size() - 1, 5, 12, "jj_boneco");
                }
            }
        }

        // In a cell of this floor one can walk into, on its back wall.
        private void hide(ServerLevel level, int f) {
            List<int[]> cells = new ArrayList<>();
            for (int c = 2; c < 10; c++) {
                for (int l = 0; l < 2; l++) {
                    int x = X0 + c * 6 + 3, front = l == 0 ? Z0 + 6 : Z0 + 14;
                    BlockState door = site.lugar().block(x, f * A + 1, front);
                    if (Math.abs(x) < LIMIT - 1 && door != null && door.getBlock() instanceof DoorBlock && door.getValue(DoorBlock.OPEN)) {
                        cells.add(new int[] {x, l});
                    }
                }
            }
            Collections.shuffle(cells, new java.util.Random(level.random.nextLong()));
            int[] cell = cells.isEmpty() ? new int[] {3, 0} : cells.get(0);
            for (int[] c : cells) {
                // from the landing of the stairs, at the east end
                BlockPos in = site.at(c[0], f * A + 1, c[1] == 0 ? Z0 + 3 : Z0 + 17);
                if (JjTrilha.from(level, in, 60, 2500).left(site.at(24, f * A + 1, Z0 + 7)) >= 0) {
                    cell = c;
                    break;
                }
            }
            boolean north = cell[1] == 0;
            JjAlvo a = target(level, new Vec3(site.x() + cell[0] + 0.5, site.y() + f * A + 1.9, site.z() + (north ? Z0 + 1.36 : Z0 + 19.64)), north ? 0 : 180, JjAlvo.EYE, -1);
            eye[f] = a == null ? null : a.getUUID();
            spots[f] = site.at(cell[0], f * A + 1, north ? Z0 + 3 : Z0 + 17);
        }

        private boolean watched(ServerLevel level, int f) {
            return f > 0 && f < 4 && eye[f] != null && targets.contains(eye[f]);
        }

        @Override
        void tick(ServerLevel level) {
            List<ServerPlayer> all = players(level);
            if (stage == 0) {
                for (ServerPlayer p : all) {
                    Vec3 in = site.in(p);
                    int f = Mth.floor((in.y + 0.3) / A);
                    boolean hall = in.z > Z0 + 6 && in.z < Z0 + 15 && in.y > 5;
                    Double was = last.put(p.getUUID(), in.x);
                    // walking out of the corridor leads back into its other end
                    if (hall && was != null && watched(level, f) && Math.abs(in.x) >= LIMIT && Math.abs(was) < LIMIT) {
                        double to = -Math.signum(in.x) * (2 * LIMIT - 1);
                        JujutsuActivities.shift(p, to, 0, 0);
                        last.put(p.getUUID(), in.x + to);
                        p.playNotifySound(SoundEvents.SCULK_CLICKING, net.minecraft.sounds.SoundSource.AMBIENT, 0.5f, 0.5f);
                    }
                }
                for (int f = 1; f < 4; f++) {
                    if (watched(level, f) && level.getEntity(eye[f]) instanceof JjAlvo a) {
                        // one more help the longer it takes: its whisper, then its glow through the walls
                        if (age % 60 == f * 15) {
                            sound(level, a.blockPosition(), SoundEvents.SCULK_CATALYST_BLOOM, 0.7f, 0.6f);
                        }
                        if (age > 20 * 100 && age % 20 == 0) {
                            a.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false));
                        }
                    } else if (eye[f] != null && !targets.contains(eye[f])) {
                        eye[f] = null;
                    } else if (eye[f] != null && age % 40 == 0 && level.getEntity(eye[f]) == null && near(level, f)) {
                        // gone with no one hitting it (a command, another mod): it does not hold the mission
                        targets.remove(eye[f]);
                        count(level, f);
                        return;
                    }
                }
                return;
            }
            if (stage == 1) {
                for (ServerPlayer p : all) {
                    Vec3 in = site.in(p);
                    if (in.y < FU + 6 && in.z > -12 && Math.hypot(in.x, in.z - 17) < 27) {
                        go(level, 2);
                        return;
                    }
                }
                return;
            }
            if (age > 20 && alive(level) == 0) {
                if (wave == 1) {
                    wave = 2;
                    age = 1;
                    wave(level, crowd(1), 6, 13, "jj_portador", "jj_solta");
                    wave(level, 2, 5, 12, "jj_transfigurado");
                } else {
                    win(level);
                }
            }
        }

        private BlockPos cell() {
            for (int f = 1; f < 4; f++) {
                if (spots[f] != null && eye[f] != null) {
                    return spots[f];
                }
            }
            return null;
        }

        private boolean near(ServerLevel level, int f) {
            return players(level).stream().anyMatch(p -> Math.abs(site.in(p).y - f * A) < 8);
        }

        private void count(ServerLevel level, int f) {
            eye[f] = null;
            found++;
            if (found >= 3) {
                go(level, 1);
                return;
            }
            for (ServerPlayer p : players(level)) {
                DbQuests.sync(p);
            }
        }

        @Override
        void hit(ServerLevel level, JjAlvo target, ServerPlayer player) {
            for (int f = 1; f < 4; f++) {
                if (target.getUUID().equals(eye[f])) {
                    level.playSound(null, target.blockPosition(), SoundEvents.WARDEN_HURT, net.minecraft.sounds.SoundSource.HOSTILE, 0.8f, 1.5f);
                    if (found < 2) {
                        curse(level, player, spot(level, player, 4, 10), "jj_transfigurado");
                    }
                    count(level, f);
                    return;
                }
            }
        }

        @Override
        String step() {
            return stage == 0 ? "celas" : stage == 1 ? "porao" : "luta";
        }

        @Override
        int count() {
            return stage == 0 ? found : 0;
        }

        @Override
        int goal() {
            return stage == 0 ? 3 : 0;
        }

        @Override
        BlockPos way() {
            return stage == 1 ? site.at(30, 1, -18) : null;
        }

        @Override
        BlockPos aim() {
            return stage == 0 ? cell() : stage == 1 ? site.at(0, FU + 1, 14) : null;
        }

        @Override
        int[] steps() {
            return new int[] {Math.min(3, found), stage > 1 ? 1 : 0, 0};
        }

        @Override
        int[] needs() {
            return stage == 0 ? new int[] {-36, 0, Z0, 36, 24, -12} : new int[] {-36, FU - 1, Z0, 36, 1, 40};
        }
    }

    // ================================================================ Escola Abandonada

    static final class Escola extends Run {
        private static final int BX = 23, BZ = 5;
        static final BlockPos ROOF = new BlockPos(12, 19, -18);
        private int sent;

        Escola(Site site) {
            super(site);
        }

        @Override
        boolean starts(ServerPlayer p) {
            Vec3 in = site.in(p);
            return Math.max(Math.abs(in.x), Math.abs(in.z)) < 64;
        }

        @Override
        boolean click(ServerLevel level, ServerPlayer player, BlockPos pos) {
            BlockPos in = pos.subtract(site.at(0, 0, 0));
            if (stage != 0 || Math.abs(in.getX() - BX) > 2 || Math.abs(in.getZ() - BZ) > 2 || in.getY() < 1 || in.getY() > 5) {
                return false;
            }
            take(level);
            return true;
        }

        private void take(ServerLevel level) {
            sound(level, site.at(BX, 3, BZ), SoundEvents.WARDEN_HEARTBEAT, 2f, 0.7f);
            level.sendParticles(ParticleTypes.SQUID_INK, site.x() + BX + 0.5, site.y() + 3.5, site.z() + BZ + 0.5, 30, 0.8, 0.6, 0.8, 0.05);
            go(level, 1);
        }

        @Override
        void tick(ServerLevel level) {
            List<ServerPlayer> all = players(level);
            if (stage == 0) {
                gleam(level, BX, 3, BZ + 2);
                // the box itself was broken: being there is enough
                if (age % 20 == 0 && level.getBlockState(site.at(BX, 3, BZ + 1)).isAir()) {
                    for (ServerPlayer p : all) {
                        if (near(p, BX, 1, BZ, 4)) {
                            take(level);
                            return;
                        }
                    }
                }
                return;
            }
            if (stage == 1) {
                if (age % 160 == 50 && alive(level) < 4 + members.size()) {
                    ServerPlayer p = anyone(level);
                    if (p != null) {
                        String[] ids = switch (sent++ % 4) {
                            case 1 -> new String[] {"jj_mosca"};
                            case 3 -> new String[] {"jj_kuchisake"};
                            default -> new String[] {"jj_espantalho"};
                        };
                        curse(level, p, spot(level, p, 7, 16), ids);
                    }
                }
                for (ServerPlayer p : all) {
                    Vec3 in = site.in(p);
                    if (in.y > 17.5 && in.y < 26 && in.x > -37 && in.x < 37 && in.z > -33 && in.z < -11) {
                        go(level, 2);
                        return;
                    }
                }
                return;
            }
            if (age > 20 && alive(level) == 0) {
                win(level);
            }
        }

        @Override
        void enter(ServerLevel level) {
            if (stage == 2) {
                wave(level, crowd(1), 5, 11, "jj_kuchisake");
                wave(level, crowd(2), 4, 11, "jj_espantalho");
            }
        }

        @Override
        String step() {
            return stage == 0 ? "caixa" : stage == 1 ? "telhado" : "luta";
        }

        @Override
        BlockPos way() {
            return stage == 0 ? site.at(BX, 1, BZ + 3) : stage == 1 ? site.at(ROOF.getX(), ROOF.getY(), ROOF.getZ()) : null;
        }

        @Override
        int[] steps() {
            return new int[] {stage > 0 ? 1 : 0, stage > 1 ? 1 : 0, 0};
        }

        @Override
        int[] needs() {
            return stage == 0 ? new int[] {BX - 2, 0, BZ - 2, BX + 2, 5, BZ + 2} : new int[] {-37, 0, -34, 37, 23, -10};
        }
    }
}
