// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.barbanegra;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// X, Kaishin (preview SCENES.kaishin 'ar'/'ar2'/'ar3', v4). Held, the tremor gathers in the fist: the light bubble grows,
// the ground round him trembles more. Let go (or at the top), the punch in the air: the air cracks like glass in front of
// the fist and a shock fan runs, a furrow opening and the front of the houses torn. Levels by how long it was held:
// tap = a fan of 38; 0.6 s = 52 and wider; 1.2 s = 70 and the air ALL ROUND him cracks. Damage 9/12/16% near, 5/7/9% at
// the end. Blockable (a physical blow with an area). Cooldown 12 s.
// Shift+X (ground): a jump and a punch to the ground (preview 'chao'): the tremor lies FLAT on the ground (Stark: a cracked
// plate and a light disk), a crater of 9 and nine fissures of 26; what stands on a fissure flies up. 7%. Cooldown 14 s.
public final class Kaishin {
    // ticks of the charge by level (the preview's tc 0.7 / 1.3 / 1.9 s), the hold time that reaches the level
    static final int[] TC = {0, 14, 26, 38};
    private static final Map<Integer, Integer> PLAN = new HashMap<>();

    private Kaishin() {
    }

    static void resetStatics() {
        PLAN.clear();
    }

    // The entity's AI picks the level before using it (a player picks it holding the key).
    public static void plan(LivingEntity caster, int level) {
        PLAN.put(caster.getId(), Mth.clamp(level, 1, 3));
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        int planned = PLAN.getOrDefault(caster.getId(), 1 + SubCommon.RANDOM.nextInt(3));
        PLAN.remove(caster.getId());
        PowerData data = caster.getData(ModAttachments.POWER);
        int interrupts = data.interrupts;
        SubCommon.busy(caster, TC[3] + 12);
        SubCommon.pose(caster, "barbanegra.kaishin");
        MoveSound.own(level, caster.position(), ModSounds.BARBANEGRA_KAISHIN_FECHA);
        int bossTicks = TC[planned];
        Tasks.add(age -> {
            if (!caster.isAlive() || data.interrupts != interrupts) {
                BarbaNegra.bubble(level, caster.getId(), caster.position(), 0, 0, 1);
                return true;
            }
            int held = age - 2;
            // past, not at, the mark: a tap goes off at exactly held 12 (TC[1]) and has to be level 1
            int lv = held > 24 ? 3 : held > 12 ? 2 : 1;
            boolean still = age < TC[1] || (SubCommon.held(caster, age, bossTicks) && age < TC[3]);
            Vec3 hand = BarbaNegra.hand(caster);
            if (still) {
                double k = Math.min(1, Math.max(0, held) / 36.0);
                double r = 0.35 + 1.25 * (1 - Math.pow(1 - k, 1.6)) + 0.04 * lv * Math.sin(age * 2.0);
                BarbaNegra.bubble(level, caster.getId(), hand, r, (1 + 0.25 * lv) * Math.min(1, held / 8.0), 1);
                if (age % 3 == 0) {
                    SubNet.send(level, BnNet.TREMOR, caster.getId(), caster.position(), Vec3.ZERO, 4 + 3 * lv, 0.35f + 0.25f * lv, 0);
                }
                if (held > 10 && SubCommon.RANDOM.nextFloat() < 0.12f * lv) {
                    Vec3 fw = Combat.flatLook(caster);
                    BarbaNegra.crack(level, hand.add(fw.scale(0.2)).add(BarbaNegra.rr(-0.3, 0.3) * lv, BarbaNegra.rr(-0.3, 0.3) * lv, 0), fw, 0.6 + 0.4 * lv, 6);
                }
                if (age > 0 && age % 10 == 0) {
                    MoveSound.own(level, hand, lv == 3 ? ModSounds.BARBANEGRA_KAISHIN_PULSO3
                            : lv == 2 ? ModSounds.BARBANEGRA_KAISHIN_PULSO2 : ModSounds.BARBANEGRA_KAISHIN_PULSO1);
                }
                return false;
            }
            punch(caster, level, lv);
            return true;
        });
        return true;
    }

    private static void punch(LivingEntity caster, ServerLevel level, int L) {
        SubCommon.pose(caster, "barbanegra.kaishin_soco");
        SubCommon.busy(caster, 18);
        Vec3 fw = Combat.flatLook(caster);
        Vec3 h = BarbaNegra.hand(caster).add(fw.scale(0.6));
        BarbaNegra.bubble(level, caster.getId(), h, 0, 0, 1);
        BarbaNegra.hitstop(caster, L == 3 ? 3 : 2);
        BarbaNegra.crack(level, BarbaNegra.hand(caster).add(fw.scale(0.4)), fw, 1.2 + 0.4 * L, 9);
        BarbaNegra.quake(level, h, fw, true, 6 + 2 * L);
        double r1 = new double[] {0, 3.5, 5, 7}[L];
        int bt = 5 + L;
        Tasks.add(age -> {
            double k = Math.min(1, (age + 1) / (double) bt);
            BarbaNegra.bubble(level, -caster.getId(), h, k >= 1 ? 0 : 0.4 + (r1 - 0.4) * (1 - Math.pow(1 - k, 2.2)), 0.9 * (1 - Math.pow(k, 1.5)), 1);
            return k >= 1;
        });
        MoveSound.loose(level, h, L == 3 ? ModSounds.BARBANEGRA_KAISHIN_SOCO3 : L == 2 ? ModSounds.BARBANEGRA_KAISHIN_SOCO2 : ModSounds.BARBANEGRA_KAISHIN_SOCO1);
        double len = new double[] {0, 38, 52, 70}[L], w0 = new double[] {0, 2.2, 3, 4}[L], spread = new double[] {0, 0.32, 0.38, 0.45}[L];
        double pow = new double[] {0, 30, 38, 48}[L];
        float near = BarbaNegra.frac(new double[] {0, 0.14, 0.19, 0.25}[L]), far = BarbaNegra.frac(new double[] {0, 0.08, 0.11, 0.15}[L]);
        shockFan(caster, level, caster.position(), fw, len, w0, spread, pow, (int) Math.round((0.65 + 0.1 * L) * 20), near, far);
        if (L == 3) {
            BarbaNegra.screen(level, h, 3, 1.8, 0.4);
            // the air all round him cracks
            Vec3 o = caster.position();
            for (int i = 0; i < 9; i++) {
                double a = i / 9.0 * Math.PI * 2 + BarbaNegra.rr(-0.2, 0.2), r = BarbaNegra.rr(3, 5.5);
                Vec3 p = new Vec3(o.x + Math.cos(a) * r, o.y + BarbaNegra.rr(1, 3.5), o.z + Math.sin(a) * r);
                Vec3 n = new Vec3(Math.cos(a), 0, Math.sin(a));
                Tasks.later(i / 2, () -> BarbaNegra.crack(level, p, n, BarbaNegra.rr(3, 5), 22));
            }
            BarbaNegra.disk(level, o, 18, 16);
            BarbaNegra.halo(level, o.add(0, 2, 0), 4, 22, 10);
        }
    }

    // The preview's shockCone: a wall of light runs out along dir to len in dur ticks (eased out 1.6); behind it a furrow
    // widens (width0 + distance * spread), the blocks thrown forward, the houses in the band torn, the foes in it launched.
    static void shockFan(LivingEntity caster, ServerLevel level, Vec3 o, Vec3 dir, double len, double width0, double spread, double pow, int dur,
            float near, float far) {
        SubNet.send(level, BnNet.FAN, caster.getId(), o, dir, (float) len, dur, (float) (Math.round(width0 * 10) + Math.min(0.99, spread)));
        boolean blocks = BlockRules.canBreak(level);
        Set<Integer> hit = new HashSet<>();
        double[] prev = {1.5};
        int ground = BarbaNegra.groundNatural(level, Mth.floor(o.x), Mth.floor(o.z));
        Tasks.add(age -> {
            double k = Math.min(1, (age + 1) / (double) dur);
            double f = 2 + len * (1 - Math.pow(1 - k, 1.6));
            if (blocks) {
                for (double a = prev[0]; a <= f; a += 0.5) {
                    double hw = width0 * 0.6 + a * spread * 0.55;
                    for (double l = -hw; l <= hw; l += 0.7) {
                        int x = Mth.floor(o.x + dir.x * a - dir.z * l), z = Mth.floor(o.z + dir.z * a + dir.x * l);
                        if (!level.hasChunk(x >> 4, z >> 4)) {
                            continue;
                        }
                        int top = Ruin.ground(level, x, z);
                        int dep = (int) Math.round((2.6 - a / 20) * (1 - Math.abs(l) / (hw + 0.5)) + (SubCommon.RANDOM.nextDouble() - 0.5) * 1.2);
                        int floor = Math.min(top, ground) - Math.max(0, dep);
                        for (int y = top; y > floor; y--) {
                            BlockPos p = new BlockPos(x, y, z);
                            BlockState s = level.getBlockState(p);
                            if (s.isAir() || BlockRules.keeps(s) || s.getDestroySpeed(level, p) < 0) {
                                continue;
                            }
                            Vec3 v = new Vec3(dir.x * BarbaNegra.rr(10, 24) - dir.z * l * BarbaNegra.rr(1, 3), BarbaNegra.rr(5, 13),
                                    dir.z * BarbaNegra.rr(10, 24) + dir.x * l * BarbaNegra.rr(1, 3)).scale(0.05);
                            if (SubCommon.RANDOM.nextFloat() > 0.55f || !BlocosVoando.tear(level, p, s, v)) {
                                level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
                            }
                        }
                    }
                }
                // the houses and trees in the new stretch of the band (up to 9 blocks over the ground)
                double hw2 = width0 + f * spread * 1.1;
                for (double a = prev[0]; a <= f; a += 1) {
                    for (double l = -hw2; l <= hw2; l += 1) {
                        int x = Mth.floor(o.x + dir.x * a - dir.z * l), z = Mth.floor(o.z + dir.z * a + dir.x * l);
                        if (!level.hasChunk(x >> 4, z >> 4)) {
                            continue;
                        }
                        int g = BarbaNegra.groundNatural(level, x, z);
                        for (int y = g + 1; y <= ground + 9 + f * 0.1; y++) {
                            BlockPos p = new BlockPos(x, y, z);
                            BlockState s = level.getBlockState(p);
                            if (s.isAir() || !s.getFluidState().isEmpty() || BlockRules.keeps(s) || s.getDestroySpeed(level, p) < 0) {
                                continue;
                            }
                            double pw = (pow * (1 - a / (len * 1.4)) + 8) * 0.05;
                            Vec3 v = new Vec3(dir.x * pw * BarbaNegra.rr(0.7, 1.2) - dir.z * BarbaNegra.rr(-1, 1) * 0.2, BarbaNegra.rr(0.2, 0.6),
                                    dir.z * pw * BarbaNegra.rr(0.7, 1.2) + dir.x * BarbaNegra.rr(-1, 1) * 0.2);
                            if (!BlocosVoando.tear(level, p, s, v)) {
                                level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
                            }
                        }
                    }
                }
            }
            double hw2 = width0 + f * spread * 1.1;
            for (LivingEntity t : Combat.inRadius(level, o.add(dir.scale(f / 2)), f / 2 + hw2 + 2, caster)) {
                Vec3 to = t.position().subtract(o);
                double ax = to.x * dir.x + to.z * dir.z, lat = Math.abs(-to.x * dir.z + to.z * dir.x);
                if (ax > 0 && ax < f && lat < hw2 && hit.add(t.getId())) {
                    double u = Math.min(1, ax / len);
                    Combat.hurt(caster, t, Mth.lerp((float) u, near, far));
                    Combat.push(t, dir.add(-dir.z * BarbaNegra.rr(-0.15, 0.15), 0, dir.x * BarbaNegra.rr(-0.15, 0.15)), (pow + 10) * 0.05, 0.55);
                    Stun.apply(t, 25);
                    BarbaNegra.quake(level, Combat.center(t), dir, false, 0);
                }
            }
            prev[0] = f;
            return k >= 1;
        });
    }

    // The earth goes on shaking after the punch (Stark 2026-12-23: tremors on Shift+X, for more impact): four aftershocks,
    // each wider and weaker than the last. The ground hops, dust runs out of it, whoever stands on it is jolted (no damage).
    private static final int[] SHOCK_AT = {9, 19, 30, 42};
    private static final double[] SHOCK = {1.9, 1.5, 1.1, 0.7}, SHOCK_R = {13, 19, 25, 28};

    private static void aftershocks(LivingEntity caster, ServerLevel level, Vec3 at) {
        for (int i = 0; i < SHOCK_AT.length; i++) {
            double pow = SHOCK[i], r = SHOCK_R[i];
            Tasks.later(SHOCK_AT[i], () -> {
                BarbaNegra.screen(level, at, 0, pow, 0);
                SubNet.send(level, BnNet.TREMOR, caster.getId(), at, Vec3.ZERO, (float) r, (float) pow, 1);
                BlocosVoando.crater(level, at, r, 8 + 4 * pow, (int) (45 * pow));
                MoveSound.loose(level, at, ModSounds.BARBANEGRA_REPLICA, (float) Math.min(1, 0.3 + 0.37 * pow), MoveSound.vary());
                for (LivingEntity t : Combat.inRadius(level, at, r, caster)) {
                    if (t.onGround()) {
                        Combat.push(t, Vec3.ZERO, 0, 0.14 + 0.1 * pow);
                    }
                }
            });
        }
    }

    // Shift+X: the punch to the ground.
    public static boolean ground(LivingEntity caster, ServerLevel level) {
        PowerData data = caster.getData(ModAttachments.POWER);
        int interrupts = data.interrupts;
        SubCommon.busy(caster, 36);
        SubCommon.pose(caster, "barbanegra.kaishin_chao");
        caster.setDeltaMovement(caster.getDeltaMovement().x * 0.3, 0.55, caster.getDeltaMovement().z * 0.3);
        caster.hurtMarked = true;
        MoveSound.own(level, caster.position(), ModSounds.BARBANEGRA_CHAO_PULA);
        Tasks.add(age -> {
            if (!caster.isAlive() || data.interrupts != interrupts) {
                return true;
            }
            if (age == 9) {
                caster.setDeltaMovement(caster.getDeltaMovement().x * 0.3, -1.4, caster.getDeltaMovement().z * 0.3);
                caster.hurtMarked = true;
            }
            if (age < 12) {
                return false;
            }
            Vec3 fw = Combat.flatLook(caster);
            Vec3 gp = caster.position().add(fw.scale(1.8));
            int gy = Ruin.ground(level, Mth.floor(gp.x), Mth.floor(gp.z));
            gp = new Vec3(gp.x, gy + 1, gp.z);
            Vec3 up = new Vec3(0, 1, 0);
            BarbaNegra.quake(level, gp.add(0, 0.25, 0), up, true, 0);
            BarbaNegra.crack(level, gp.add(0, 0.2, 0), up, 11, 30);
            BarbaNegra.screen(level, gp, 3, 2.6, 0.3);
            BarbaNegra.hitstop(caster, 2);
            Vec3 g = gp;
            aftershocks(caster, level, g);
            Tasks.add(a2 -> {
                double k = Math.min(1, (a2 + 1) / 8.0);
                BarbaNegra.bubble(level, -caster.getId(), g, k >= 1 ? 0 : 0.5 + 11.5 * (1 - Math.pow(1 - k, 2.2)), 1.2 * (1 - Math.pow(k, 1.5)), 0.22);
                return k >= 1;
            });
            BarbaNegra.disk(level, gp, 16, 16);
            MoveSound.loose(level, gp, ModSounds.BARBANEGRA_CHAO_SOCO);
            Ruin.bowl(level, gp.x, gp.z, 9, 4, 6, 0, Ruin.opts());
            BlocosVoando.crater(level, gp, 9, 14, 90);
            Ruin.fissures(level, gp.x, gp.z, 2, 26, 26 / 11.0, 1, 4, Ruin.opts());
            for (LivingEntity t : Combat.inRadius(level, gp, 28, caster)) {
                Vec3 d = t.position().subtract(gp);
                double L = Math.sqrt(d.x * d.x + d.z * d.z);
                Tasks.later((int) Math.round(L / 50 * 20), () -> {
                    if (t.isAlive()) {
                        Combat.hurt(caster, t, BarbaNegra.frac(0.10 * (1 - L / 40)));
                        Combat.push(t, BarbaNegra.flat(d), 0.5, (16 + 10 * (1 - L / 28)) * 0.05);
                        Stun.apply(t, 25);
                    }
                });
            }
            return true;
        });
        return true;
    }
}
