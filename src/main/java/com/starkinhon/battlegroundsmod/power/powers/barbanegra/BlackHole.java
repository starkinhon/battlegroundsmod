// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.barbanegra;

import java.util.HashMap;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// C, Black Hole (preview SCENES.blackhole / blackHole(), v4). He touches the ground; at 0.4 s a smoky near-black pool opens
// and grows to 28 in 1.8 s (eased out 1.8) while the world round darkens and loses its color (Stark: "o ambiente ao redor
// ficar escuro, negro"). The houses and trees it reaches sink tumbling into it (their blocks kept for the Liberacao); whoever
// stands in it sinks to the chest and is held up to 2.5 s, 3% a second, without techniques while sunk (darkness cancels).
// At 3.6 s it swallows: the ground left lowered, the pool runs back into his body by 4.4 s. Not blockable; outrunning the
// edge works (it grows in 1.8 s). Cooldown 22 s.
public final class BlackHole {
    static final int OPEN = 8, GROW = 36, SWALLOW = 72, END = 88;
    static final double R = 28;

    private BlackHole() {
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        return cast(caster, level, R, 1.0, "barbanegra.black_hole");
    }

    // sc stretches the timeline (the C + V combo of the preview runs it at 0.55), R the pool's last radius.
    static boolean cast(LivingEntity caster, ServerLevel level, double radius, double sc, String pose) {
        PowerData data = caster.getData(ModAttachments.POWER);
        int interrupts = data.interrupts;
        int open = (int) Math.round(OPEN * sc), grow = (int) Math.round(GROW * sc), swallow = (int) Math.round(SWALLOW * sc),
                end = (int) Math.round(END * sc);
        SubCommon.busy(caster, end);
        SubCommon.pose(caster, pose);
        MoveSound.own(level, caster.position(), ModSounds.BARBANEGRA_BURACO_TOCA);
        Vec3 o = caster.position();
        int g0 = BarbaNegra.groundNatural(level, Mth.floor(o.x), Mth.floor(o.z));
        Vec3 center = new Vec3(o.x, g0 + 1, o.z);
        double[] Rcur = {0};
        double[] last = {0};
        Map<Integer, Runnable> sunk = new HashMap<>();
        Map<Integer, Integer> sunkAt = new HashMap<>();
        int[] eaten = {0};
        Tasks.add(age -> {
            boolean cut = !caster.isAlive() || data.interrupts != interrupts;
            if (age < open && !cut) {
                BarbaNegra.ink(level, BarbaNegra.hand(caster), new Vec3(0, 1, 0), 2, 0.3, 0.8);
                return false;
            }
            if (age == open && !cut) {
                BarbaNegra.grade(level, center, 0.6, 0.36, 18);
                BarbaNegra.hitstop(caster, 2);
                BarbaNegra.darkHit(level, center.add(Combat.flatLook(caster).scale(1.5)).add(0, 0.3, 0), true);
                MoveSound.own(level, center, ModSounds.BARBANEGRA_BURACO_ABRE);
            }
            if (age < swallow && !cut) {
                double kk = Math.min(1, (age - open) / (double) grow);
                Rcur[0] = radius * (1 - Math.pow(1 - kk, 1.8));
                SubNet.send(level, BnNet.POOL, caster.getId(), center, Vec3.ZERO, (float) Rcur[0], 1, 0);
                // houses and trees sink when the darkness reaches them (the near side first)
                if (BlockRules.canBreak(level) && Rcur[0] - last[0] >= 0.5) {
                    eaten[0] += sinkRing(level, caster, center, g0, last[0], Rcur[0], sc, eaten[0]);
                    last[0] = Rcur[0];
                }
                for (LivingEntity t : Combat.inRadius(level, center, Rcur[0] + 2, caster)) {
                    double d = Math.hypot(t.getX() - center.x, t.getZ() - center.z);
                    if (d > Rcur[0] || sunk.containsKey(t.getId()) || t.getY() > g0 + 3) {
                        continue;
                    }
                    double y0 = t.getY(), x0 = t.getX(), z0 = t.getZ();
                    int born = age;
                    sunkAt.put(t.getId(), age);
                    // held down until the swallow lets go (never freed while still under the ground)
                    int hold = Math.max(50, swallow - age + 2);
                    sunk.put(t.getId(), Freeze.hold(t, hold, a -> new Vec3(x0, y0 - 1.15 * (1 - Math.pow(1 - Math.min(1, a / 28.0), 2)), z0)));
                    PowerLogic.seal(t, hold);
                    SubCommon.setState(t, "bn_sunk", hold + 20);
                    if (MoveSound.paced(level, caster, "afunda", 3)) {
                        MoveSound.loose(level, t.position(), ModSounds.BARBANEGRA_AFUNDA, 1, MoveSound.vary());
                    }
                }
                sunkAt.forEach((id, born) -> {
                    if ((age - born) % 20 == 19 && level.getEntity(id) instanceof LivingEntity t && t.isAlive()) {
                        Combat.hurt(caster, t, BarbaNegra.frac(0.04));
                    }
                });
                return false;
            }
            if (age == swallow || cut && Rcur[0] > 0 && age < swallow) {
                BarbaNegra.grade(level, center, 0, 0, 16);
                sunk.values().forEach(Runnable::run);
                sunkAt.keySet().forEach(id -> {
                    if (level.getEntity(id) instanceof LivingEntity t) {
                        Stun.apply(t, 20);
                        // the darkness lets go: back up on the ground (they were held down to the chest; left there they
                        // stayed inside the blocks and died buried, Stark 5/12)
                        BlockPos fp = t.blockPosition();
                        if (level.getBlockState(fp).isSuffocating(level, fp)) {
                            int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, fp.getX(), fp.getZ());
                            if (y - t.getY() < 4) {
                                t.teleportTo(t.getX(), y, t.getZ());
                            }
                        }
                    }
                });
                sunk.clear();
                if (!cut) {
                    Ruin.bowl(level, center.x, center.z, Rcur[0] * 0.95, 3, (int) Math.round(16 * sc), 0, Ruin.opts().rim(0));
                }
                MoveSound.loose(level, center, ModSounds.BARBANEGRA_BURACO_ENGOLE);
                if (cut) {
                    SubNet.send(level, BnNet.POOL, caster.getId(), center, Vec3.ZERO, 0, 0, 0);
                    return true;
                }
            }
            // the pool runs back into his body
            double k = Math.min(1, (age - swallow) / (double) Math.max(1, end - swallow));
            double g = 1 - Math.pow(k, 1.6);
            double r = Rcur[0] * g;
            SubNet.send(level, BnNet.POOL, caster.getId(), center, Vec3.ZERO, k >= 1 ? 0 : (float) r, 0, 0);
            for (int i = 0; i < 3; i++) {
                double a = SubCommon.RANDOM.nextDouble() * Math.PI * 2;
                BarbaNegra.inkStream(level, caster.getId(), new Vec3(center.x + Math.cos(a) * r, g0, center.z + Math.sin(a) * r), Vec3.ZERO, 2, 0.4,
                        30 + 20 * k);
            }
            if (k >= 1) {
                BarbaNegra.darkHit(level, BarbaNegra.chest(caster), false);
                BarbaNegra.screen(level, center, 0, 0.4, 0);
                return true;
            }
            return false;
        });
        return true;
    }

    // The blocks over the ground between radius r0 and r1 sink into the pool (kept for the Liberacao). A budget: 260 a
    // tick, 1500 a cast (more is just taken by the darkness, not drawn one by one).
    private static int sinkRing(ServerLevel level, LivingEntity caster, Vec3 c, int g0, double r0, double r1, double sc, int already) {
        int R = Mth.ceil(r1), n = 0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -R; dx <= R; dx++) {
            for (int dz = -R; dz <= R; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d <= r0 || d > r1) {
                    continue;
                }
                int x = Mth.floor(c.x) + dx, z = Mth.floor(c.z) + dz;
                if (!level.hasChunk(x >> 4, z >> 4)) {
                    continue;
                }
                int g = BarbaNegra.groundNatural(level, x, z);
                for (int y = Math.max(g + 1, g0 - 2); y <= g0 + 24; y++) {
                    p.set(x, y, z);
                    BlockState s = level.getBlockState(p);
                    if (s.isAir()) {
                        continue;
                    }
                    if (n < 260 && already + n < BarbaNegra.BAG_MAX) {
                        if (BarbaNegra.eat(level, caster, p.immutable(), 1, 0, new Vec3(0, g0 - 0.2, 0), 0, 6 / sc, true)) {
                            n++;
                        }
                    } else if (!BlockRules.keeps(s) && s.getDestroySpeed(level, p) >= 0 && s.getFluidState().isEmpty()) {
                        level.setBlock(p.immutable(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
                    }
                }
            }
        }
        return n;
    }
}
