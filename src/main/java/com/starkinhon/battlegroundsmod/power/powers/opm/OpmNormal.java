// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.opm;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stamina;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

// Saitama's normal mode, remade 2026-11-25 (forja/saitama-jogavel, "os socos normais estão aprovadíssimos"): a bored face,
// but the blows of a divine soul. Every move steps up to the one in front (6 blocks), and each has its own air (the client):
// Z Socos Consecutivos: 30 punches in 1.35 s, every arm that shows lands (a hit every second punch: the Escudo de tier takes a
// flat part off each blow, so they come in pairs of 8), the air of the punches goes on 8 blocks past the target and takes
// whoever is behind it; the last throws the target 25+ blocks. X Gancho: a spiral column of air 26 high, a crater of 6 and the
// target 30 up, cutting whatever it was charging (whoever is within 4 goes up too). C Chute: a flat crescent of air runs 16
// blocks over the ground cutting a groove, the target dragged along, guard broken. B Counter: the blow caught with one hand
// ("ok."), a flick that opens a crater of 8 where they land. Shift+Z Soco Normal: a fist of wind that flies 25 blocks.
// Shift+C Pulo + Soco no Chao: a jump of up to 24 blocks, the punch in the ground, cracks running 15 out and the cracked
// ground blowing up. Numbers from the approved card: ~120 / 50 / 45 / 80, 40, 55; stuns never under 25 ticks.
public final class OpmNormal {
    private static final double REACH = 4.4, CONE = 0.3, STEP_MAX = 6.0;

    private OpmNormal() {
    }

    // The one in front: the aimed target, or the nearest in a cone ahead.
    static LivingEntity front(LivingEntity caster, double range) {
        LivingEntity aimed = SubCommon.aimed(caster, range + 1);
        if (aimed != null) {
            return aimed;
        }
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        Vec3 eye = caster.getEyePosition(), look = caster.getLookAngle();
        for (LivingEntity e : Combat.inRadius((ServerLevel) caster.level(), eye, range + 1, caster)) {
            Vec3 to = Combat.center(e).subtract(eye);
            double d = to.length();
            if (d < bestD && to.normalize().dot(look) > CONE) {
                best = e;
                bestD = d;
            }
        }
        return best;
    }

    private static Vec3 flatFrom(LivingEntity caster, LivingEntity target) {
        Vec3 d = target.position().subtract(caster.position());
        d = new Vec3(d.x, 0, d.z);
        return d.lengthSqr() < 1.0E-4 ? SubCommon.flat(caster.getLookAngle()) : d.normalize();
    }

    // A quick step toward the one in front, flat, up to STEP_MAX blocks (only when there is room to close).
    static void step(LivingEntity caster, LivingEntity target) {
        if (target == null || !com.starkinhon.battlegroundsmod.power.powers.DomainSpace.grounded(caster)) {
            return;
        }
        Vec3 d = target.position().subtract(caster.position());
        d = new Vec3(d.x, 0, d.z);
        double gap = d.length() - (caster.getBbWidth() + target.getBbWidth()) * 0.5 - 0.9;
        if (gap <= 0.2) {
            return;
        }
        // (the ground's friction leaves about 2.2x the speed as distance)
        double v = Math.min(2.6, Math.min(STEP_MAX, gap) * 0.46);
        caster.setDeltaMovement(d.normalize().scale(v).add(0, caster.getDeltaMovement().y, 0));
        caster.hurtMarked = true;
    }

    // ---------- the scenery ----------

    // What his normal blows go through: leaves, glass, wood and plants (stone and the rest stay).
    static boolean soft(BlockState st) {
        return st.is(BlockTags.LEAVES) || st.is(Tags.Blocks.GLASS_BLOCKS) || st.is(Tags.Blocks.GLASS_PANES) || st.is(BlockTags.PLANKS)
                || st.is(BlockTags.WOODEN_SLABS) || st.is(BlockTags.WOODEN_STAIRS) || st.is(BlockTags.WOODEN_FENCES) || st.is(BlockTags.WOODEN_DOORS)
                || st.is(BlockTags.WOODEN_TRAPDOORS) || st.is(BlockTags.FLOWERS) || st.is(BlockTags.REPLACEABLE)
                || st.getBlock() instanceof net.minecraft.world.level.block.BushBlock || st.is(Blocks.SUGAR_CANE);
    }

    // Breaks the soft blocks in a box round c (half sizes h, v), with the break's own particles and sound, no drops.
    static int smash(ServerLevel level, Vec3 c, double h, double v, int budget) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int n = 0;
        for (int x = Mth.floor(c.x - h); x <= Mth.floor(c.x + h) && n < budget; x++) {
            for (int y = Mth.floor(c.y - v); y <= Mth.floor(c.y + v) && n < budget; y++) {
                for (int z = Mth.floor(c.z - h); z <= Mth.floor(c.z + h) && n < budget; z++) {
                    p.set(x, y, z);
                    BlockState st = level.getBlockState(p);
                    if (!st.isAir() && soft(st) && st.getFluidState().isEmpty() && !BlockRules.keeps(st)) {
                        level.destroyBlock(p, false);
                        n++;
                    }
                }
            }
        }
        return n;
    }

    // The air of a blow goes on behind the target, through what is soft, about len blocks.
    static void punchThrough(ServerLevel level, Vec3 from, Vec3 dir, int len) {
        if (!BlockRules.canBreak(level)) {
            return;
        }
        int budget = 90;
        for (int i = 1; i <= len && budget > 0; i++) {
            budget -= smash(level, from.add(dir.scale(i)), 1.0 + i * 0.08, 1.0 + i * 0.05, budget);
        }
    }

    // A small bowl in the ground where the air of a blow dug (only near the ground, never under someone flying).
    static void dent(ServerLevel level, Vec3 at, double rr, double deep) {
        int x = Mth.floor(at.x), z = Mth.floor(at.z);
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (Math.abs(top - at.y) > 3) {
            return;
        }
        OpmSerious.dent(level, new Vec3(at.x, top, at.z), rr, deep);
    }

    // While a launched target flies: the soft blocks in its way go (a wooden roof, the treetops), for some ticks.
    static void plow(ServerLevel level, LivingEntity target, int ticks, boolean groove) {
        if (!BlockRules.canBreak(level)) {
            return;
        }
        Tasks.add(age -> {
            if (!target.isAlive() || target.isRemoved() || age > ticks) {
                return true;
            }
            Vec3 v = target.getDeltaMovement();
            Vec3 c = target.position().add(0, target.getBbHeight() * 0.5, 0).add(v.scale(1.2));
            smash(level, c, target.getBbWidth() * 0.5 + 0.6, target.getBbHeight() * 0.5 + 0.6, 24);
            if (groove && target.onGround() && v.horizontalDistanceSqr() > 0.09) {
                // C: the heels cut the ground (the top block under the feet, only earth, sand and gravel)
                BlockPos under = target.blockPosition().below();
                BlockState st = level.getBlockState(under);
                if ((st.is(BlockTags.DIRT) || st.is(BlockTags.SAND) || st.is(Blocks.GRAVEL) || st.is(Blocks.SNOW_BLOCK)) && !BlockRules.keeps(st)) {
                    level.destroyBlock(under, false);
                }
            }
            return false;
        });
    }

    static void launch(ServerLevel level, LivingEntity caster, LivingEntity target, Vec3 velocity) {
        target.setDeltaMovement(velocity);
        target.hurtMarked = true;
        // (again next tick: the first can be eaten by the hit's own knockback)
        Tasks.later(1, () -> {
            if (target.isAlive()) {
                target.setDeltaMovement(velocity);
                target.hurtMarked = true;
            }
        });
        SubNet.send(level, SubNet.OPM_LAUNCH, target.getId(), caster.position(), velocity, 0, 0, 0);
    }

    private static boolean boss(LivingEntity e) {
        return e instanceof SoulBoss b && b.isBoss();
    }

    // ---------- Z: Socos Consecutivos ----------

    // The page's numbers: the first punch 0.3 s in, one every 0.045 s, 30 of them (the client draws the same clock).
    public static final double NS0 = 0.3, NSD = 0.045;
    public static final int NSN = 30;
    private static final float SOCO_DMG = 8f, SOCO_LAST = 14f;

    static boolean socos(LivingEntity caster, ServerLevel level) {
        Opm.track(caster);
        SubCommon.Guard guard = SubCommon.guard(caster);
        LivingEntity first = front(caster, REACH + STEP_MAX);
        step(caster, first);
        SubCommon.pose(caster, "opm.socos");
        int end = (int) Math.ceil((NS0 + NSN * NSD) * 20) + 6;
        SubCommon.busy(caster, end);
        SubNet.send(level, SubNet.OPM_SOCOS, caster.getId(), caster.position(), caster.getLookAngle(), first == null ? -1 : first.getId(), 0, 0);
        // where the barrage happens (he steps up to 6 blocks to the target and is carried a few more), not where he started:
        // there the mix faded away as he went (Stark 2026-12-02)
        Vec3 socosAt = first != null ? caster.position().lerp(first.position(), 0.6)
                : caster.position().add(SubCommon.flat(caster.getLookAngle()).scale(3));
        SubCommon.sound(level, socosAt, com.starkinhon.battlegroundsmod.ModSounds.SAITAMA_Z_SOCOS.get(), 3.0f, 1.0f);
        Tasks.add(age -> {
            if (guard.broken()) {
                return true;
            }
            caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3, 2, false, false));
            double t0 = (age - 1) / 20.0, t1 = age / 20.0;
            Vec3 dir = SubCommon.flat(caster.getLookAngle());
            for (int i = 0; i < NSN; i++) {
                double hitT = NS0 + i * NSD + NSD * 0.4;
                if (hitT <= t0 || hitT > t1) {
                    continue;
                }
                boolean last = i == NSN - 1, lands = last || i % 2 == 1;
                Vec3 eye = caster.getEyePosition();
                // the one in front, and the air of the punches 8 blocks past it
                Set<LivingEntity> hit = new LinkedHashSet<>(Combat.inCone(caster, REACH, 0.35));
                hit.addAll(Combat.alongLine(level, eye, eye.add(dir.scale(REACH + 8)), last ? 3.2 : 2.6, caster));
                for (LivingEntity target : hit) {
                    if (lands) {
                        Combat.hurt(caster, target, last ? SOCO_LAST : SOCO_DMG);
                    }
                    if (last) {
                        launch(level, caster, target, flatFrom(caster, target).scale(boss(target) ? 0.7 : 1.6).add(0, 0.4, 0));
                        SubNet.send(level, SubNet.OPM_FLASH, target.getId(), Combat.center(target), Vec3.ZERO, 1.1f, 1, 0);
                        Stun.apply(target, 25);
                        plow(level, target, 24, false);
                    } else {
                        // held in front of the fists, pushed back a little each punch (they don't fall out of the barrage)
                        target.setDeltaMovement(dir.x * 0.12, Math.min(0, target.getDeltaMovement().y), dir.z * 0.12);
                        target.hurtMarked = true;
                        Stun.apply(target, 12);
                    }
                }
                if (!last) {
                    // he keeps up with the one he pushes
                    caster.setDeltaMovement(dir.x * 0.12, caster.getDeltaMovement().y, dir.z * 0.12);
                    caster.hurtMarked = true;
                    if (i % 3 == 0 && BlockRules.canBreak(level)) {
                        Vec3 at = caster.position().add(dir.scale(3 + SubCommon.RANDOM.nextDouble() * 5))
                                .add(new Vec3(dir.z, 0, -dir.x).scale((SubCommon.RANDOM.nextDouble() - 0.5) * 2.4));
                        dent(level, at, 0.9, 1);
                    }
                } else {
                    // the air of the last punch goes on past the target: soft blocks, a line of holes in the ground
                    punchThrough(level, eye.add(dir.scale(REACH * 0.6)), dir, 12);
                    if (BlockRules.canBreak(level)) {
                        for (int j = 0; j < 6; j++) {
                            dent(level, caster.position().add(dir.scale(3 + j * 2)), 1.2, 1);
                        }
                    }
                    SubNet.send(level, SubNet.OPM_RING, 0, caster.position().add(dir.scale(3)), Vec3.ZERO, 7, 0.9f, 0);
                }
            }
            return t1 > NS0 + NSN * NSD + 0.1;
        });
        return true;
    }

    // ---------- X: Gancho ----------

    static boolean gancho(LivingEntity caster, ServerLevel level) {
        Opm.track(caster);
        SubCommon.Guard guard = SubCommon.guard(caster);
        step(caster, front(caster, REACH + STEP_MAX));
        SubCommon.pose(caster, "opm.gancho");
        SubCommon.busy(caster, 12);
        Tasks.add(age -> {
            if (guard.broken()) {
                return true;
            }
            if (age < 7) {
                return false;
            }
            LivingEntity target = front(caster, REACH + 0.6);
            // Stark 2026-12-04: his mix plays HERE (on the hit), never on the key press (moving it to the press broke it).
            SubCommon.sound(level, caster.position(), com.starkinhon.battlegroundsmod.ModSounds.SAITAMA_X_GANCHO.get(), 3.0f, 1.0f);
            if (target == null) {
                return true;
            }
            // The hook cuts whatever the target was charging (Stark's rule).
            PowerData data = target.hasData(ModAttachments.POWER) ? target.getData(ModAttachments.POWER) : null;
            if (data != null && (data.busyTicks > 0 || Stamina.holding(target))) {
                PowerLogic.interrupt(target);
            }
            Vec3 c = target.position();
            Combat.hurt(caster, target, 50f);
            Stun.apply(target, 30);
            // a crater of 6 under it and up about 30 blocks, through leaves and wooden ceilings on the way
            if (target.onGround() && BlockRules.canBreak(level)) {
                dent(level, c, 3.2, 2);
            }
            launch(level, caster, target, flatFrom(caster, target).scale(0.03).add(0, boss(target) ? 1.2 : 2.2, 0));
            plow(level, target, 30, false);
            // whoever is within 4 of it goes up too
            for (LivingEntity e : Combat.inRadius(level, c, 4, caster)) {
                if (e != target) {
                    Combat.hurt(caster, e, 25f);
                    Stun.apply(e, 25);
                    Vec3 out = SubCommon.flat(e.position().subtract(c));
                    launch(level, caster, e, out.scale(0.25).add(0, 1.7, 0));
                }
            }
            Vec3 p = c.add(0, 1.6, 0).subtract(flatFrom(caster, target).scale(0.35));
            SubNet.send(level, SubNet.OPM_NORMAL, caster.getId(), c, flatFrom(caster, target), 1, target.getId(), 0);
            SubNet.send(level, SubNet.OPM_FLASH, target.getId(), p, Vec3.ZERO, 1.0f, 1, 0);
            SubNet.send(level, SubNet.OPM_RING, 0, c, Vec3.ZERO, 9, 1.0f, 0);
            return true;
        });
        return true;
    }

    // ---------- C: Chute ----------

    static boolean chute(LivingEntity caster, ServerLevel level) {
        Opm.track(caster);
        SubCommon.Guard guard = SubCommon.guard(caster);
        step(caster, front(caster, REACH + STEP_MAX));
        SubCommon.pose(caster, "opm.chute");
        SubCommon.busy(caster, 10);
        Tasks.add(age -> {
            if (guard.broken()) {
                return true;
            }
            if (age < 6) {
                return false;
            }
            LivingEntity target = front(caster, REACH + 1.2);
            Vec3 dir = target != null ? flatFrom(caster, target) : SubCommon.flat(caster.getLookAngle());
            // Stark 2026-12-04: his mix plays HERE (on the hit), never on the key press (moving it to the press broke it).
            SubCommon.sound(level, caster.position(), com.starkinhon.battlegroundsmod.ModSounds.SAITAMA_C_CHUTE.get(), 3.0f, 1.0f);
            SubNet.send(level, SubNet.OPM_NORMAL, caster.getId(), caster.position(), dir, 2, target == null ? -1 : target.getId(), 0);
            if (target != null) {
                Defense.breakGuard(target, caster);
                Combat.hurt(caster, target, 45f);
                Stun.apply(target, 30);
                launch(level, caster, target, dir.scale(boss(target) ? 0.8 : 1.9).add(0, 0.25, 0));
                plow(level, target, 26, true);
                Vec3 c = target.position().add(0, 1.0, 0).subtract(dir.scale(0.45));
                SubNet.send(level, SubNet.OPM_FLASH, target.getId(), c, dir, 1.0f, 1, 0);
            }
            // the crescent of air runs 16 blocks over the ground: a groove, and whoever is in the line is taken along
            groove(level, caster, caster.position().add(dir.scale(1.5)), dir, target);
            return true;
        });
        return true;
    }

    private static void groove(ServerLevel level, LivingEntity caster, Vec3 from, Vec3 dir, LivingEntity target) {
        Set<LivingEntity> done = new HashSet<>();
        if (target != null) {
            done.add(target);
        }
        int[] dug = {0};
        Tasks.add(age -> {
            int front = (int) Math.round(16 * OpmShape.smooth(age / 8.0));
            for (; dug[0] < front; dug[0]++) {
                Vec3 at = from.add(dir.scale(dug[0]));
                if (BlockRules.canBreak(level)) {
                    dent(level, at, 0.85, 1);
                }
                for (LivingEntity e : Combat.inRadius(level, at.add(0, 0.8, 0), 2.2, caster)) {
                    if (done.add(e)) {
                        Combat.hurt(caster, e, 22f);
                        Stun.apply(e, 25);
                        launch(level, caster, e, dir.scale(1.4).add(0, 0.3, 0));
                    }
                }
            }
            return age >= 8;
        });
    }

    // ---------- B: Counter ----------

    static final int COUNTER_WINDOW = 16;

    static boolean counter(LivingEntity caster, ServerLevel level) {
        Opm.track(caster);
        SubCommon.setState(caster, Opm.COUNTER, COUNTER_WINDOW);
        SubCommon.pose(caster, "opm.counter_espera");
        SubCommon.busy(caster, COUNTER_WINDOW);
        return true;
    }

    // The blow came: he holds the fist ("ok."), then flicks the forehead.
    static void caught(LivingEntity caster, ServerLevel level, LivingEntity enemy) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubCommon.pose(caster, "opm.counter");
        SubCommon.busy(caster, 22);
        Freeze.hold(enemy, 20);
        Vec3 dir = flatFrom(caster, enemy);
        Vec3 fist = caster.position().add(0, 1.45, 0).add(dir.scale(0.95)).add(new Vec3(dir.z, 0, -dir.x).scale(-0.32));
        SubNet.send(level, SubNet.OPM_FLASH, caster.getId(), fist, Vec3.ZERO, 0.4f, 0, 0);
        SubNet.send(level, SubNet.OPM_NORMAL, caster.getId(), fist, dir, 3, enemy.getId(), 0);
        SubNet.send(level, SubNet.OPM_SAY, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 0);
        PowerData data = caster.getData(ModAttachments.POWER);
        data.ult = Math.min(PowerData.MAX_ULT, data.ult + Opm.COUNTER_FILL);
        Tasks.add(age -> {
            if (guard.broken() || !enemy.isAlive()) {
                return true;
            }
            if (age < 19) {
                return false;
            }
            Vec3 head = enemy.position().add(0, enemy.getBbHeight() * 0.92, 0).subtract(dir.scale(0.3));
            Combat.hurt(caster, enemy, 80f);
            // Stark's counter sound plays on the flick itself, not when the blow is caught (his test 2026-12-03).
            SubCommon.sound(level, head, com.starkinhon.battlegroundsmod.ModSounds.SAITAMA_B_COUNTER.get(), 3.0f, 1.0f);
            // Against a boss the flick only pushes (and a real stun).
            launch(level, caster, enemy, boss(enemy) ? dir.scale(0.6).add(0, 0.2, 0) : dir.scale(1.9).add(0, 0.5, 0));
            Stun.apply(enemy, 50);
            landing(level, caster, enemy);
            SubNet.send(level, SubNet.OPM_NORMAL, caster.getId(), head, dir, 4, enemy.getId(), 0);
            SubNet.send(level, SubNet.OPM_FLASH, enemy.getId(), head, dir, 1.0f, 2, 0);
            return true;
        });
    }

    // B: where the flicked one comes down, a crater of 8 opens and whoever is near flies.
    static void landing(ServerLevel level, LivingEntity caster, LivingEntity enemy) {
        plow(level, enemy, 30, false);
        Tasks.add(age -> {
            if (!enemy.isAlive() || enemy.isRemoved() || age > 60) {
                return true;
            }
            if (age < 4 || !enemy.onGround()) {
                return false;
            }
            Vec3 at = enemy.position();
            if (BlockRules.canBreak(level)) {
                OpmSerious.dent(level, at, 4.2, 2.6);
                OpmSerious.crack(level, at.add(0, -1, 0), 6);
            }
            for (LivingEntity e : Combat.inRadius(level, at, 8, caster)) {
                if (e != enemy) {
                    Combat.hurt(caster, e, 20f);
                    Stun.apply(e, 25);
                    Vec3 out = SubCommon.flat(e.position().subtract(at));
                    launch(level, caster, e, out.scale(1.1).add(0, 0.6, 0));
                }
            }
            SubNet.send(level, SubNet.OPM_RING, 0, at, Vec3.ZERO, 12, 1.1f, 0);
            SubNet.send(level, SubNet.OPM_FLASH, enemy.getId(), at.add(0, 0.5, 0), Vec3.ZERO, 1.2f, 1, 0);
            SubCommon.sound(level, at, SoundEvents.GENERIC_EXPLODE.value(), 1f, 1.1f);
            return true;
        });
    }

    // ---------- Shift+Z: Soco Normal (the fist of wind) ----------

    // The punch 0.24 s in; the fist of wind flies 40 blocks a second (2 a tick) for 25 blocks.
    public static final int SN_PUNCH = 5;
    public static final double SN_LEN = 25, SN_SPEED = 2.0;

    static boolean socoNormal(LivingEntity caster, ServerLevel level) {
        Opm.track(caster);
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubCommon.pose(caster, "opm.soco_normal");
        SubCommon.busy(caster, SN_PUNCH + 6);
        MoveSound.own(level, Combat.center(caster), ModSounds.SAITAMA_NORMAL_ARMA);
        Set<LivingEntity> done = new HashSet<>();
        Vec3[] start = {null}, dir = {null};
        double[] dug = {0};
        Tasks.add(age -> {
            if (start[0] == null && guard.broken()) {
                return true;
            }
            if (age < SN_PUNCH) {
                return false;
            }
            if (start[0] == null) {
                // where it goes: the one aimed at (up to 30), else the crosshair, pitch included (it reaches whoever flies)
                LivingEntity aimed = SubCommon.aimed(caster, 30);
                Vec3 eye = caster.getEyePosition().add(0, -0.25, 0);
                dir[0] = aimed != null ? Combat.center(aimed).subtract(eye).normalize() : caster.getLookAngle();
                start[0] = eye.add(dir[0].scale(1.0));
                SubNet.send(level, SubNet.OPM_NORMAL, caster.getId(), start[0], dir[0], 5, 0, 0);
                MoveSound.loose(level, start[0], ModSounds.SAITAMA_NORMAL_SOLTA);
            }
            double front = Math.min(SN_LEN, (age - SN_PUNCH + 1) * SN_SPEED);
            Vec3 a = start[0].add(dir[0].scale(Math.max(0, front - SN_SPEED))), b = start[0].add(dir[0].scale(front));
            for (LivingEntity e : Combat.alongLine(level, a, b, 2.2, caster)) {
                if (done.add(e)) {
                    Combat.hurt(caster, e, 40f);
                    Stun.apply(e, 25);
                    Vec3 push = SubCommon.flat(dir[0]);
                    launch(level, caster, e, push.scale(boss(e) ? 0.6 : 1.4).add(0, 0.3, 0));
                    if (MoveSound.paced(level, caster, "saitama_normal", 3)) {
                        MoveSound.loose(level, Combat.center(e), ModSounds.SAITAMA_NORMAL_ACERTA, 1, MoveSound.vary());
                    }
                    SubNet.send(level, SubNet.OPM_FLASH, e.getId(), Combat.center(e), dir[0], 0.9f, 1, 0);
                }
            }
            // the ground under it torn up (only where it runs low)
            if (BlockRules.canBreak(level)) {
                for (; dug[0] < front; dug[0] += 3) {
                    dent(level, start[0].add(dir[0].scale(dug[0] + 1.5)).add(0, -1.1, 0), 0.75, 1);
                }
                smash(level, b, 1.6, 1.6, 20);
            }
            return front >= SN_LEN;
        });
        return true;
    }

    // ---------- Shift+C: Pulo + Soco no Chao ----------

    // Remade 2026-11-30 (Stark: "ele só pula pra cima e volta, era pro pulo dele ser tal como o do Todo, só que mais forte, e
    // sem deixar blocos sobrando"). Before, aiming at someone the distance came out of a dot with a unit vector (never over
    // 1 block), so he went straight up and down where he stood. Now it is the Todo's Shift+X leap, bigger: a long leap to
    // the ground he aims at (4 to 34 blocks; the one aimed at: right in front of them), low and fast, a wall on the way
    // brings him down there. The fist lands: a crater 4.5 wide and 3 deep, hitstop, and a shock wave runs out through the
    // ground to PJ_R cracking it open and hitting whoever it passes (stun 25, so the blow-up 0.55 s later catches them).
    // Then the cracked ground blows up (the ring sunk). No real blocks are thrown off by this move (no Todo stones, nothing
    // left lying about): the pieces in the air are the clients' copies, which sink away.
    public static final int PJ_UP = 5, PJ_LAND = 26, PJ_BLOW_AFTER = 11;
    public static final double PJ_MIN = 4, PJ_DIST = 34, PJ_R = 18;
    private static final int PJ_STOP = 3, PJ_WAVE_T = 8;
    // opm.pulo_bate: the tick of the clip the fist touches the ground.
    private static final int PJ_FIST = 2;
    private static final double PJ_CRATER_R = 4.5, PJ_CRATER_D = 3;

    static boolean pulo(LivingEntity caster, ServerLevel level) {
        Opm.track(caster);
        Vec3 from = caster.position();
        Vec3 look = caster.getLookAngle();
        Vec3 fwd = SubCommon.flat(look);
        // where: the one aimed at (land just in front of them), else the ground under the crosshair, else as far as it goes
        LivingEntity aimed = SubCommon.aimed(caster, PJ_DIST + 4);
        Vec3 aim;
        if (aimed != null) {
            Vec3 to = aimed.position().subtract(from);
            double l = Math.hypot(to.x, to.z);
            aim = l < 1.0E-3 ? aimed.position() : aimed.position().subtract(new Vec3(to.x / l, 0, to.z / l).scale(1.1 + aimed.getBbWidth() * 0.5));
        } else {
            aim = Combat.raycastPoint(caster, PJ_DIST + 6);
        }
        Vec3 off = aim.subtract(from);
        double flatOff = Math.hypot(off.x, off.z);
        Vec3 dir = flatOff < 0.5 ? fwd : new Vec3(off.x / flatOff, 0, off.z / flatOff);
        double d = Mth.clamp(flatOff, PJ_MIN, PJ_DIST);
        Vec3 goal = from.add(dir.scale(d));
        double floor = com.starkinhon.battlegroundsmod.power.powers.DomainSpace.floorY(caster);
        double landY;
        if (!Double.isNaN(floor)) {
            // inside an expansion: its floor has no blocks
            landY = floor;
        } else {
            landY = floorBelow(level, new Vec3(goal.x, Math.max(from.y, aim.y) + 3, goal.z));
            if (landY < from.y - 24) {
                // a drop too deep (the sea, a ravine): he lands at the height he left from
                landY = from.y;
            }
        }
        Vec3 land0 = new Vec3(goal.x, landY, goal.z);
        int fly = (int) Math.round(Mth.clamp(8 + 0.4 * d, 10, PJ_LAND - PJ_UP));
        double h = Math.min(7.5, 1.6 + 0.2 * d) + Math.max(0, land0.y - from.y) * 0.5;
        int landAt = PJ_UP + fly;
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3[] at = {from};
        Vec3[] land = {land0};
        int[] down = {-1};
        boolean[] struck = {false};
        com.starkinhon.battlegroundsmod.power.powers.sub.nr.NrCommon.teleport(caster, from,
                com.starkinhon.battlegroundsmod.power.powers.sub.nr.NrCommon.yawTo(from, goal));
        SubCommon.pose(caster, "opm.pulo");
        SubCommon.busy(caster, landAt + PJ_BLOW_AFTER + 4);
        caster.getData(ModAttachments.POWER).noFallTicks = Math.max(caster.getData(ModAttachments.POWER).noFallTicks, landAt + 30);
        Runnable release = Freeze.hold(caster, landAt + PJ_STOP + 2, x -> at[0]);
        SubNet.send(level, SubNet.OPM_NORMAL, caster.getId(), land0, land0.subtract(from), 6, landAt, 0);
        MoveSound.own(level, Combat.center(caster), ModSounds.SAITAMA_PULO_ARMA);
        // the leap and the wind of it: dies away when he comes down
        int[] wind = {0};
        Tasks.add(age -> {
            caster.fallDistance = 0;
            if (guard.broken() && down[0] < 0) {
                release.run();
                MoveSound.release(level, wind[0]);
                return true;
            }
            if (age < PJ_UP) {
                return false;
            }
            if (age == PJ_UP) {
                // the push off: a small dent where he stood and a puff of dust
                if (BlockRules.canBreak(level)) {
                    dentClean(level, from, 1.6, 1);
                }
                wind[0] = MoveSound.held(level, from, ModSounds.SAITAMA_PULO_SALTA, 1);
            }
            if (down[0] < 0) {
                if (age == landAt - 1 - PJ_FIST) {
                    // the flight's length changes with the distance: the blow is its own clip, so the fist lands with the damage
                    SubCommon.pose(caster, "opm.pulo_bate");
                    struck[0] = true;
                }
                double k = (age - PJ_UP + 1) / (double) fly;
                Vec3 next = from.lerp(land[0], k).add(0, h * Math.sin(Math.PI * k), 0);
                // a wall on the way: he comes down where he is
                boolean wall = SubCommon.solid(level, next.add(0, 0.4, 0)) || SubCommon.solid(level, next.add(0, caster.getBbHeight() - 0.2, 0));
                if (wall) {
                    land[0] = SubCommon.ground(level, at[0]);
                    next = land[0];
                }
                at[0] = next;
                if (age < landAt - 1 && !wall) {
                    return false;
                }
                at[0] = land[0];
                down[0] = age;
                MoveSound.release(level, wind[0]);
                if (!struck[0]) {
                    // a wall cut the flight short
                    SubCommon.pose(caster, "opm.pulo_bate");
                }
                landing(caster, level, land[0], dir);
                return false;
            }
            if (age - down[0] == PJ_STOP) {
                release.run();
            }
            if (age - down[0] == PJ_BLOW_AFTER) {
                blowUp(caster, level, land[0].add(dir.scale(1.1)), dir);
                return true;
            }
            return false;
        });
        return true;
    }

    // The fist in the ground: crater, hitstop, the shock wave running out.
    private static void landing(LivingEntity caster, ServerLevel level, Vec3 land, Vec3 dir) {
        Vec3 c = land.add(dir.scale(1.1));
        SubNet.send(level, SubNet.OPM_NORMAL, caster.getId(), c, dir, 7, 0, 0);
        // the fist, and the wave cracking the ground out to PJ_R
        MoveSound.loose(level, c, ModSounds.SAITAMA_PULO_CAI);
        boolean breaks = BlockRules.canBreak(level);
        if (breaks) {
            dentClean(level, c, PJ_CRATER_R, PJ_CRATER_D);
        }
        hitstop(caster, PJ_STOP);
        Set<LivingEntity> hit = new HashSet<>();
        // right under the fist
        for (LivingEntity e : Combat.inRadius(level, c, 3.5, caster)) {
            if (Math.abs(e.getY() - c.y) > 4 || !hit.add(e)) {
                continue;
            }
            Combat.hurt(caster, e, 14f);
            Stun.apply(e, 25);
            hitstop(e, PJ_STOP);
        }
        // the shock wave through the ground: 2 to PJ_R blocks in PJ_WAVE_T ticks
        Tasks.add(age -> {
            double r0 = 2 + (PJ_R - 2) * age / (double) PJ_WAVE_T;
            double r1 = 2 + (PJ_R - 2) * Math.min(1, (age + 1) / (double) PJ_WAVE_T);
            if (breaks && (age % 2 == 0 || age == PJ_WAVE_T)) {
                OpmSerious.crack(level, c, r1 + 1);
                if (age == PJ_WAVE_T) {
                    clearLoose(level, c, PJ_R + 1);
                }
            }
            for (LivingEntity e : Combat.inRadius(level, c.add(0, 0.5, 0), r1 + 0.8, caster)) {
                double dd = Math.hypot(e.getX() - c.x, e.getZ() - c.z);
                if (dd < r0 - 1.5 || Math.abs(e.getY() - c.y) > 4 || !hit.add(e)) {
                    continue;
                }
                float k = (float) (1 - 0.5 * dd / PJ_R);
                Combat.hurt(caster, e, 10f * k);
                Stun.apply(e, 25);
                Combat.pushFrom(e, c, 0.35 * k, 0.45);
                hitstop(e, 2);
            }
            return age >= PJ_WAVE_T;
        });
    }

    // The cracked ground blows up: the ring sunk, everyone inside thrown up and out.
    private static void blowUp(LivingEntity caster, ServerLevel level, Vec3 c, Vec3 dir) {
        SubNet.send(level, SubNet.OPM_NORMAL, caster.getId(), c, dir, 8, 0, 0);
        MoveSound.loose(level, c, ModSounds.SAITAMA_PULO_ESTOURA);
        if (BlockRules.canBreak(level)) {
            OpmSerious.sink(level, c, new double[] {PJ_R, 2.2}, false);
        }
        for (LivingEntity e : Combat.inRadius(level, c, PJ_R, caster)) {
            if (Math.abs(e.getY() - c.y) > 6) {
                continue;
            }
            double dd = Math.hypot(e.getX() - c.x, e.getZ() - c.z);
            Combat.hurt(caster, e, 55f);
            Stun.apply(e, 25);
            hitstop(e, 3);
            Vec3 out = SubCommon.flat(e.position().subtract(c));
            launch(level, caster, e, out.scale(0.15 + 0.3 * dd / PJ_R).add(0, boss(e) ? 0.5 : 1.0, 0));
        }
    }

    // A bowl like OpmSerious.dent, but nothing torn off flies as a real block (nothing left lying about), and the plants
    // that stood on the dug columns go too (no grass floating in the air).
    static void dentClean(ServerLevel level, Vec3 at, double rr, double deep) {
        OpmSerious.dent(level, at, rr, deep, false);
        clearLoose(level, at, rr + 0.5);
    }

    // What stands loose over the ground round at out to r: a plant, a flower, snow left over a column that lost its top
    // (the cracks and dents take blocks out quietly, so nothing pops these off by itself).
    static void clearLoose(ServerLevel level, Vec3 at, double r) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int y0 = Mth.floor(at.y) - 4, y1 = Mth.floor(at.y) + 2;
        for (int x = Mth.floor(at.x - r); x <= Mth.floor(at.x + r); x++) {
            for (int z = Mth.floor(at.z - r); z <= Mth.floor(at.z + r); z++) {
                if ((x + 0.5 - at.x) * (x + 0.5 - at.x) + (z + 0.5 - at.z) * (z + 0.5 - at.z) > r * r) {
                    continue;
                }
                for (int y = y1; y >= y0; y--) {
                    p.set(x, y, z);
                    BlockState st = level.getBlockState(p);
                    if (st.isAir() || !st.getFluidState().isEmpty() || BlockRules.keeps(st)) {
                        continue;
                    }
                    if (!st.canSurvive(level, p)) {
                        BlockRules.air(level, p);
                    }
                }
            }
        }
    }

    private static void hitstop(LivingEntity e, int ticks) {
        if (e != null) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(e,
                    new com.starkinhon.battlegroundsmod.network.ModPayloads.Hitstop(e.getId(), ticks));
        }
    }

    // The ground under a spot: the first collider straight down from at (96 blocks), else the heightmap.
    private static double floorBelow(ServerLevel level, Vec3 at) {
        Vec3 f = at.add(0, 1.5, 0);
        net.minecraft.world.phys.HitResult hit = level.clip(new net.minecraft.world.level.ClipContext(f, f.add(0, -96, 0),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE,
                net.minecraft.world.phys.shapes.CollisionContext.empty()));
        if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
            return hit.getLocation().y;
        }
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(at.x), Mth.floor(at.z));
    }
}
