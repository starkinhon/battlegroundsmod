// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sukuna;

import java.util.HashSet;
import java.util.Set;

import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Fx;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// The World Cutting Slash (Stark, 2026-11-09; the 3D preview forja/sukuna-corte-mundo): the fourth stage of the chant,
// with the Modelo bar full. The highest damage and the most destruction in a straight line of the mod; it ignores every
// defense (Combat.hurtPiercing).
//   - Standing: one crescent, enormous but thin (a giant knife thrown), standing up: it cuts everything in its plane and
//     opens a thin slit through the blocks far ahead (gamerule soulsBlockDestruction), down a few blocks into the ground.
//   - Crouched (the waffle, Kashimo's): a grid of lines (the Shift+Z's), giant but with a shorter reach: every line cuts
//     its own slit.
// The cutting is spread over the ticks of the flight, a bounded number of blocks each tick.
public final class WorldSlash {
    // Standing: tip to tip, speed (blocks a tick), reach, how deep under his feet it cuts, damage, stun.
    private static final double SPAN = 160, SPEED = 26, REACH = 400, DEPTH = 8;
    private static final float DAMAGE = 350;
    private static final int STUN = 30;
    // The waffle: the grid's side, speed, reach, damage.
    private static final double W_SIZE = 64, W_SPEED = 20, W_REACH = 200;
    private static final float W_DAMAGE = 260;
    // How close along a line the cut samples the blocks, and how many it may change in one tick.
    private static final double STEP = 0.7;
    private static final int BUDGET = 6000;
    // How thick the standing and the lying slits are (Stark 2026-12-03: "aumenta em 2x o raio a espessura"): the plane is
    // sampled at these offsets across it, two blocks through instead of one. The hit reaches the same half a block further.
    private static final double[] THICK = {-0.5, 0, 0.5};
    private static final double HIT_SIDE = 1.3;
    // The groove on the ground is drawn only for a standing cut near level (the old aim's limits, about -15 to +29 degrees):
    // aimed steeper, the cut dives into the ground or leaves it, and the slit itself is the mark.
    private static final double GROOVE_MIN_Y = Math.sin(-0.26), GROOVE_MAX_Y = Math.sin(0.5);

    private WorldSlash() {
    }

    // origin: the hand when it leaves; dir: the way it flies, any way in 3D (Stark 2026-12-04: "mirável pra todas as
    // direções, tipo cima, baixo, lados"): the crescent, its slit and its hits all turn with it.
    public static void standing(LivingEntity caster, Vec3 origin, Vec3 dir) {
        normal(caster, origin, dir, false);
    }

    // Lying (Stark 2026-11-09: standing when he aims right at whom he fights, lying when he doesn't): the same crescent
    // turned flat, its span across to his sides, cutting everything at its height (the preview's three mountains).
    public static void lying(LivingEntity caster, Vec3 origin, Vec3 dir) {
        normal(caster, origin, dir, true);
    }

    // "up" is the crescent's span (the way its tips point): upright, or flat across for the lying one.
    private static void normal(LivingEntity caster, Vec3 origin, Vec3 dir, boolean flat) {
        ServerLevel level = Combat.level(caster);
        Vec3 way = dir.normalize();
        Vec3 upright = upright(caster, way);
        Vec3 up = flat ? upright.cross(way).normalize() : upright;
        Vec3 face = up.cross(way).normalize();
        boolean groove = !flat && way.y >= GROOVE_MIN_Y && way.y <= GROOVE_MAX_Y;
        double unit = SPAN / 2 / SukunaCuts.TIP;
        int seed = caster.getRandom().nextInt(0xFFFF);
        double feet = caster.getY();
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.SukunaSlash(origin, way, up, (float) unit, (float) SPEED,
                (float) REACH, seed, SukunaCuts.WORLD | (groove ? SukunaCuts.GROOVE : 0), (float) feet));
        sounds(level, origin);
        boolean cut = BlockRules.canBreak(level);
        Set<Integer> hit = new HashSet<>();
        LongOpenHashSet done = new LongOpenHashSet();
        double grow = 0.306 * unit;
        // how far along the slit is cut: it trails the crescent when a tick's share of blocks runs out, and catches up
        // on the next ticks (no gaps left in a mountain)
        double[] carved = {0.6};
        Tasks.add(age -> {
            if (!caster.isAlive() && age > 0) {
                return true;
            }
            double from = age == 0 ? -1.5 : SPEED * age, upTo = Math.min(REACH, SPEED * (age + 1));
            double top = height(upTo, grow, unit);
            // standing it goes a few blocks into the ground under him; flat it spans the same both ways
            double below = flat ? top : Math.min(top, (origin.y - feet) + DEPTH);
            // whoever is in its plane (the box holds the crescent however it is turned; the exact test is below)
            Vec3 a = origin.add(way.scale(from)), b = origin.add(way.scale(upTo));
            AABB box = new AABB(a, b).inflate(Math.max(top, below) + 2);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != caster && e.isAlive() && !e.isSpectator())) {
                if (hit.contains(e.getId()) || e instanceof net.minecraft.world.entity.decoration.ArmorStand) {
                    continue;
                }
                Vec3 rel = Combat.center(e).subtract(origin);
                double along = rel.dot(way), off = Math.abs(rel.dot(face)), h = rel.dot(up);
                double half = e.getBbWidth() / 2 + HIT_SIDE;
                if (along < from - half || along > upTo + half || off > half || h > top + e.getBbHeight() / 2 || h < -below - e.getBbHeight() / 2) {
                    continue;
                }
                hit.add(e.getId());
                strike(caster, e, DAMAGE, way, unit / 1.75 * 0.42 * 2.2);
            }
            // the slit through the blocks, in its plane, two blocks thick (THICK)
            if (cut) {
                int[] budget = {flat ? BUDGET * 3 / 2 : BUDGET};
                double s = carved[0];
                while (s < upTo && budget[0] > 0) {
                    double t = height(s, grow, unit);
                    double bot = flat ? t : Math.min(t, (origin.y - feet) + DEPTH);
                    Vec3 p = origin.add(way.scale(s));
                    for (double hh = -bot; hh <= t && budget[0] > 0; hh += STEP) {
                        Vec3 q = p.add(up.scale(hh));
                        for (double d : THICK) {
                            carve(level, q.add(face.scale(d)), done, budget, caster);
                        }
                    }
                    if (budget[0] <= 0) {
                        // this column again next tick (what is cut already is skipped)
                        break;
                    }
                    s += STEP;
                }
                carved[0] = s;
                return upTo >= REACH && carved[0] >= REACH;
            }
            return upTo >= REACH;
        });
    }

    // "Up" across the way it flies, in the plane of world up: for a level cut, straight up; tilted with the aim. Aimed
    // straight up or down, world up gives nothing, so it is his facing (ahead of him when it goes down, behind when it
    // goes up, the way the tilt leans just short of vertical).
    static Vec3 upright(LivingEntity caster, Vec3 way) {
        Vec3 u = new Vec3(0, 1, 0).subtract(way.scale(way.y));
        if (u.lengthSqr() < 1.0E-4) {
            u = Combat.flatLook(caster).scale(way.y < 0 ? 1 : -1);
        }
        u = u.subtract(way.scale(u.dot(way)));
        return u.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : u.normalize();
    }

    // How tall the standing crescent is at distance s from the hand (it grows out of it over its first blocks).
    private static double height(double s, double grow, double unit) {
        return SukunaCuts.TIP * unit * Math.min(1, Math.pow(Math.max(s, 0.05) / grow, 0.75));
    }

    // The waffle: origin is the hand, above: its height over his feet. It flies the way he aims too (Stark 2026-12-04):
    // the grid stands across the way it goes, its bottom line at his feet, tilted up or down with it.
    public static void waffle(LivingEntity caster, Vec3 origin, Vec3 dir) {
        ServerLevel level = Combat.level(caster);
        Vec3 way = dir.lengthSqr() < 1.0E-6 ? Combat.flatLook(caster) : dir.normalize();
        Vec3 up = upright(caster, way);
        Vec3 right = way.cross(up).normalize();
        double above = origin.y - caster.getY();
        int seed = caster.getRandom().nextInt(0xFFFF);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.SukunaWaffle(origin, way, up, (float) W_SIZE, (float) above,
                (float) W_SPEED, (float) W_REACH, seed));
        sounds(level, origin);
        // the lines, as the renderer lays them out (grid units of 110, bottom line just over the ground)
        double sc = W_SIZE / 110;
        float fs = seed / 6553.6f;
        double[] vx = new double[9], va = new double[9], hy = new double[9], ha = new double[9];
        for (int k = 0; k < 9; k++) {
            double u = (k + 0.5) / 9 - 0.5;
            vx[k] = (u * 110 + (hash(k * 3.1 + fs) - 0.5) * 3.2) * sc;
            va[k] = (hash(k * 5.7 + fs) - 0.5) * 0.05;
            hy[k] = (56 + u * 110 + (hash(k * 4.3 + 1 + fs) - 0.5) * 3.2) * sc;
            ha[k] = (hash(k * 6.1 + 2 + fs) - 0.5) * 0.05;
        }
        hy[0] = Math.max(hy[0], 1.2 * sc);
        // the grid's foot: down from the hand along its own up (straight down to his feet for a level waffle)
        Vec3 base = origin.subtract(up.scale(above));
        double half = W_SIZE / 2 + 12 * sc, height = W_SIZE + 12 * sc;
        double grow = 34 * sc;
        boolean cut = BlockRules.canBreak(level);
        Set<Integer> hit = new HashSet<>();
        LongOpenHashSet done = new LongOpenHashSet();
        Tasks.add(age -> {
            if (!caster.isAlive() && age > 0) {
                return true;
            }
            double from = age == 0 ? -1.5 : W_SPEED * age, upTo = Math.min(W_REACH, W_SPEED * (age + 1));
            Vec3 a = base.add(way.scale(from)), b = base.add(way.scale(upTo));
            AABB box = new AABB(a, b).inflate(Math.max(half, height) + 2);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != caster && e.isAlive() && !e.isSpectator())) {
                if (hit.contains(e.getId()) || e instanceof net.minecraft.world.entity.decoration.ArmorStand) {
                    continue;
                }
                Vec3 rel = Combat.center(e).subtract(base);
                double along = rel.dot(way), x = rel.dot(right), y = rel.dot(up);
                double w = e.getBbWidth() / 2 + 1, hh = e.getBbHeight() / 2 + 1;
                if (along < from - w || along > upTo + w || Math.abs(x) > half + w || y < -hh || y > height + hh) {
                    continue;
                }
                boolean onLine = false;
                for (int k = 0; k < 9 && !onLine; k++) {
                    onLine = Math.abs(x - (vx[k] + va[k] * (y - 56 * sc))) < w || Math.abs(y - (hy[k] + ha[k] * x)) < hh;
                }
                if (!onLine) {
                    continue;
                }
                hit.add(e.getId());
                strike(caster, e, W_DAMAGE, way, 2.2);
            }
            if (cut && upTo > grow) {
                int[] budget = {BUDGET};
                for (double s = Math.max(grow, from); s < upTo && budget[0] > 0; s += STEP) {
                    Vec3 p = base.add(way.scale(s));
                    for (int k = 0; k < 9 && budget[0] > 0; k++) {
                        // an upright line: its plane from the ground up; a lying one: across the whole width
                        for (double y = -2; y <= height && budget[0] > 0; y += STEP) {
                            carve(level, p.add(right.scale(vx[k] + va[k] * (y - 56 * sc))).add(up.scale(y)), done, budget, caster);
                        }
                        for (double x = -half; x <= half && budget[0] > 0; x += STEP) {
                            carve(level, p.add(right.scale(x)).add(up.scale(hy[k] + ha[k] * x)), done, budget, caster);
                        }
                    }
                }
            }
            return upTo >= W_REACH;
        });
    }

    private static void strike(LivingEntity caster, LivingEntity target, float damage, Vec3 way, double starSize) {
        ServerLevel level = Combat.level(caster);
        if (Combat.hurtPiercing(caster, target, damage)) {
            com.starkinhon.battlegroundsmod.combat.Blood.mark(target, com.starkinhon.battlegroundsmod.combat.Blood.CLEAVE, 1.3f, way, Vec3.ZERO);
            Combat.push(target, way, 0.6, 0.25);
            Stun.apply(target, STUN);
        }
        Vec3 c = Combat.center(target);
        SukunaCuts.star(caster, c.subtract(way.scale(0.4)), (float) Math.max(2.2, Math.min(starSize, 9)));
        Fx.sound(level, c, SoundEvents.PLAYER_ATTACK_CRIT, 1.4f, 0.6f);
    }

    // One block of the slit, loaded and not air. It cuts everything but bedrock (Stark 2026-12-03: "faz cortar tudo, tudo
    // mesmo, tudo mesmo, exceto bedrock"): obsidian, water and lava, waterlogged blocks, chests and other block entities
    // (a chest's items fall out, as when it breaks), barriers and the other unbreakable blocks. Also left: the
    // Kubikiribocho stuck in its grave, which the mission takes out and puts back (cutting it would lose the sword), and
    // an arena's barriers and bedrock (ChallengeArenas.protectedBlock refuses the change by itself).
    private static void carve(ServerLevel level, Vec3 p, LongOpenHashSet done, int[] budget, LivingEntity caster) {
        BlockPos pos = BlockPos.containing(p);
        if (SukunaCarve.underFeet(caster, pos)) {
            return;
        }
        if (!done.add(pos.asLong()) || !level.isLoaded(pos) || level.isOutsideBuildHeight(pos)) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.is(Blocks.BEDROCK) || state.getBlock() instanceof com.starkinhon.battlegroundsmod.world.StuckSwordBlock) {
            return;
        }
        budget[0]--;
        // water and lava taken out quietly, as everywhere (BlockRules.dissolve); anything else erased, a liquid in it too
        if (!com.starkinhon.battlegroundsmod.combat.BlockRules.dissolve(level, pos, state)) {
            com.starkinhon.battlegroundsmod.combat.BlockBreakFx.erase(level, pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static void sounds(ServerLevel level, Vec3 at) {
        Fx.sound(level, at, SoundEvents.TRIDENT_THUNDER.value(), 3f, 0.5f);
        Fx.sound(level, at, SoundEvents.PLAYER_ATTACK_SWEEP, 3f, 0.45f);
        Fx.sound(level, at, SoundEvents.WARDEN_SONIC_BOOM, 2f, 0.7f);
    }

    private static double hash(double n) {
        double s = Math.sin(n * 127.1 + 311.7) * 43758.5453;
        return s - Math.floor(s);
    }
}
