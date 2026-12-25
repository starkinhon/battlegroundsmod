// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.barbanegra;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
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
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

// Shift+C, Kaikyo (preview SCENES.kaikyo, v4): the Gura Gura of Marineford. He reaches out, grabs the air with both hands
// (the air cracks at the fists) and pulls it aside: the ground of 46 round him TILTS in a stair of blocks (real blocks:
// each column of the ground moves up or down), the houses ride with it and then slide off it, the foes roll down the ramp
// (6%, stunned 30 ticks, ~20 blocks). The ground stays tilted until 5.2 s and comes back trembling by 6.4 s. Not
// blockable (it is the ground). Cooldown 40 s.
// The preview slid everything toward -RT; here -RT is the LOW side, so the ramp and the slide agree (Stark's note: "rolam
// ladeira abaixo").
public final class Kaikyo {
    static final int R = 46;
    static final double ANGLE = 0.4;
    // the preview's seconds x 20
    static final int GRAB = 12, PULL = 21, RAMP_END = 42, ROLL = 28, SLIDE = 34, BACK = 104, BACK_END = 128;
    // block writes a tick (a column moved by d costs its height + d)
    static final int BUDGET = 5000;
    // a column taller than this (a tree, a tower) moves only its lower part
    static final int STACK = 24;
    // The most a column ever moves: the far edge at the steepest angle (46 x tan 0.4 = 19.5), plus one.
    static final int MAX_SHIFT = (int) Math.ceil(R * Math.tan(ANGLE)) + 1;

    private Kaikyo() {
    }

    // One column of the ground inside the circle.
    private static final class Col {
        final int x, z;
        final double s, fall;
        int g, top, applied;

        Col(int x, int z, double s, double fall, int g, int top) {
            this.x = x;
            this.z = z;
            this.s = s;
            this.fall = fall;
            this.g = g;
            this.top = top;
        }
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        PowerData data = caster.getData(ModAttachments.POWER);
        int interrupts = data.interrupts;
        Vec3 o = caster.position();
        Vec3 fw = Combat.flatLook(caster);
        Vec3 rt = BarbaNegra.right(fw);
        int hA = caster.getId(), hB = caster.getId() + 1_000_000;
        SubCommon.busy(caster, 34);
        SubCommon.pose(caster, "barbanegra.kaikyo");
        MoveSound.own(level, o, ModSounds.BARBANEGRA_KAIKYO_AGARRA);
        List<Col> cols = BlockRules.canBreak(level) ? columns(level, o, rt) : List.of();
        Set<Integer> rolled = new HashSet<>();
        int[] cursor = {0};
        Tasks.add(age -> {
            boolean alive = caster.isAlive() && data.interrupts == interrupts;
            Vec3 c = BarbaNegra.chest(caster);
            Vec3 hr = c.add(fw.scale(0.75)).add(rt.scale(0.34));
            Vec3 hl = c.add(fw.scale(0.75)).subtract(rt.scale(0.34));
            // the tremor in both fists (0.15 to 1.05 s)
            if (age >= 3 && age <= PULL) {
                double k = (age - 3) / 18.0;
                double rad = 0.3 + 0.35 * (1 - Math.pow(1 - k, 2)) + 0.03 * Math.sin(age * 2.0);
                double a = 1.4 * Mth.clamp(k * 2, 0, 1);
                boolean on = alive && age < PULL;
                BarbaNegra.bubble(level, hA, hr, on ? rad : 0, a, 1);
                BarbaNegra.bubble(level, hB, hl, on ? rad : 0, a, 1);
                if (on) {
                    BarbaNegra.screen(level, c, 0, 0.08 + 0.12 * k, 0);
                }
            }
            if (!alive && age < PULL) {
                return true;
            }
            if (age == GRAB) {
                BarbaNegra.screen(level, c, 1, 0.7, 0);
                BarbaNegra.hitstop(caster, 2);
                BarbaNegra.crack(level, hr.add(fw.scale(0.3)), fw, 2.2, 24);
                BarbaNegra.crack(level, hl.add(fw.scale(0.3)), fw, 2.2, 24);
                BarbaNegra.halo(level, hr.add(hl).scale(0.5), 2, 9, 9);
            }
            if (age > GRAB && age < PULL && SubCommon.RANDOM.nextFloat() < 0.6f) {
                Vec3 h = SubCommon.RANDOM.nextBoolean() ? hr : hl;
                BarbaNegra.crack(level, h.add(fw.scale(0.4)).add(rt.scale(BarbaNegra.rr(-0.8, 0.8))).add(0, BarbaNegra.rr(-0.8, 0.8), 0), fw, BarbaNegra.rr(1, 2), 12);
            }
            if (age == PULL) {
                Vec3 p = hr.add(hl).scale(0.5).add(fw.scale(0.6));
                BarbaNegra.quake(level, p, fw, true, 9);
                Tasks.add(a2 -> {
                    double k = Math.min(1, (a2 + 1) / 6.0);
                    BarbaNegra.bubble(level, hA, p, k >= 1 ? 0 : 0.4 + 3.6 * (1 - Math.pow(1 - k, 2.2)), 1 - k, 0.3);
                    return k >= 1;
                });
                BarbaNegra.screen(level, p, 3, 1.6, 0.25);
                BarbaNegra.hitstop(caster, 3);
                BarbaNegra.grade(level, o, 0.35, 0, 10);
                BarbaNegra.disk(level, o, R, 24);
                MoveSound.loose(level, p, ModSounds.BARBANEGRA_KAIKYO_VIRA);
            }
            if (age < PULL) {
                return false;
            }
            // the angle: up to 0.4 rad by 2.1 s (eOut 2.2), back down 5.2 to 6.4 s (smooth)
            double ang;
            if (age <= RAMP_END) {
                double k = (age - PULL) / (double) (RAMP_END - PULL);
                ang = ANGLE * (1 - Math.pow(1 - k, 2.2));
                BarbaNegra.screen(level, o, 0, 0.5 * (1 - k) + 0.2, 0);
            } else if (age < BACK) {
                ang = ANGLE;
            } else {
                double k = Math.min(1, (age - BACK) / (double) (BACK_END - BACK));
                ang = ANGLE * (1 - k * k * (3 - 2 * k));
                BarbaNegra.screen(level, o, 0, 0.35, 0);
                if (age == BACK) {
                    MoveSound.loose(level, o, ModSounds.BARBANEGRA_KAIKYO_VOLTA);
                }
            }
            SubNet.send(level, BnNet.TILT, caster.getId(), o, rt.scale(-1), (float) ang, R, 0);
            move(level, cols, ang, cursor);
            if (age >= SLIDE && age < BACK) {
                slide(level, caster, cols, rt.scale(-1), (age - SLIDE) == 0);
            }
            // whoever stands on a column that rose is lifted with it
            for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(R, 24, R))) {
                BlockPos fp = t.blockPosition();
                if (!level.getBlockState(fp).isAir() && level.getBlockState(fp).isSuffocating(level, fp)) {
                    int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, fp.getX(), fp.getZ());
                    if (y - t.getY() < 6) {
                        t.teleportTo(t.getX(), y, t.getZ());
                    }
                }
            }
            // the foes roll down the ramp (from 1.4 s)
            if (age >= ROLL && age < BACK) {
                for (LivingEntity t : Combat.inRadius(level, o, R, caster)) {
                    if (!rolled.add(t.getId())) {
                        continue;
                    }
                    double sp = BarbaNegra.rr(14, 20);
                    Vec3 v = rt.scale(-sp).add(BarbaNegra.rr(-2, 2), 0, BarbaNegra.rr(-2, 2));
                    Combat.hurt(caster, t, BarbaNegra.frac(0.09));
                    Combat.push(t, BarbaNegra.flat(v), sp * 0.05, BarbaNegra.rr(4, 7) * 0.05);
                    Stun.apply(t, 30);
                }
            }
            if (age >= BACK_END) {
                BarbaNegra.grade(level, o, 0, 0, 10);
                move(level, cols, 0, cursor);
                return cursorDone(cols);
            }
            return false;
        });
        return true;
    }

    private static boolean cursorDone(List<Col> cols) {
        for (Col c : cols) {
            if (c.applied != 0) {
                return false;
            }
        }
        return true;
    }

    // The columns of natural ground inside the circle (water, chests and unbreakable blocks are left as they are).
    private static List<Col> columns(ServerLevel level, Vec3 o, Vec3 rt) {
        List<Col> out = new ArrayList<>();
        int ox = Mth.floor(o.x), oz = Mth.floor(o.z);
        for (int dx = -R; dx <= R; dx++) {
            for (int dz = -R; dz <= R; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > R) {
                    continue;
                }
                int x = ox + dx, z = oz + dz;
                if (!level.hasChunk(x >> 4, z >> 4)) {
                    continue;
                }
                int g = BarbaNegra.groundNatural(level, x, z);
                BlockState gs = level.getBlockState(new BlockPos(x, g, z));
                if (!gs.getFluidState().isEmpty() || gs.isAir()) {
                    continue;
                }
                int top = Math.min(level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1, g + STACK);
                // the grass and flowers on it ride along (the heightmap does not see them)
                top = Math.min(Ruin.cover(level, x, Math.max(g, top), z), g + STACK);
                // the column moves up to MAX_SHIFT blocks up or down: what it would be written over (a chest just above the
                // top or a basement under the ground) counts too, so a block with contents is never overwritten (Stark
                // 2026-12-23, playable: Kaikyo in someone's base)
                if (!movable(level, x, z, g - 1, top) || holdsContents(level, x, z, g - 1 - MAX_SHIFT, g - 2)
                        || holdsContents(level, x, z, top + 1, top + MAX_SHIFT)) {
                    continue;
                }
                double u = Mth.clamp((d - R * 0.72) / (R * 0.28), 0, 1);
                double fall = 1 - u * u * (3 - 2 * u);
                out.add(new Col(x, z, (x + 0.5 - o.x) * rt.x + (z + 0.5 - o.z) * rt.z, fall, g, Math.max(g, top)));
            }
        }
        return out;
    }

    // A block with contents (a chest, a furnace, a spawner) between y0 and y1. Only those: the ground under a column may
    // be bedrock or an aquifer, which the shift may write over (a flat world's 4 blocks would refuse every column).
    private static boolean holdsContents(ServerLevel level, int x, int z, int y0, int y1) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = Math.max(y0, level.getMinBuildHeight()); y <= Math.min(y1, level.getMaxBuildHeight() - 1); y++) {
            if (level.getBlockState(p.set(x, y, z)).hasBlockEntity()) {
                return true;
            }
        }
        return false;
    }

    private static boolean movable(ServerLevel level, int x, int z, int y0, int y1) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = y0; y <= y1; y++) {
            p.set(x, y, z);
            BlockState s = level.getBlockState(p);
            if (s.isAir()) {
                continue;
            }
            if (s.hasBlockEntity() || BlockRules.keeps(s) || s.getDestroySpeed(level, p) < 0 || !s.getFluidState().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    // Moves every column toward its height for the angle (the preview's tiltBump, the low side -RT), BUDGET writes a tick;
    // what is left waits for the next tick (a column far off lags a tick at most).
    private static void move(ServerLevel level, List<Col> cols, double ang, int[] cursor) {
        if (cols.isEmpty()) {
            return;
        }
        double tan = Math.tan(ang);
        int spent = 0;
        int n = cols.size();
        for (int i = 0; i < n && spent < BUDGET; i++) {
            Col c = cols.get((cursor[0] + i) % n);
            int want = (int) Math.round(c.s * tan * c.fall);
            // never below the world's floor (a flat world is 4 blocks deep): the column stops one above the bottom row
            want = Math.max(want, level.getMinBuildHeight() + 1 - (c.g - c.applied));
            int d = want - c.applied;
            if (d == 0) {
                continue;
            }
            spent += shift(level, c, d);
            c.applied = want;
            if (spent >= BUDGET) {
                cursor[0] = (cursor[0] + i + 1) % n;
            }
        }
    }

    // Moves the stack of a column (from its natural ground up to its top) by d blocks: up, the ground below is filled with
    // what was under it; down, the stack sinks into it.
    private static int shift(ServerLevel level, Col c, int d) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        int flags = 2 | 16;
        int ops = 0;
        if (d > 0) {
            BlockState fill = level.getBlockState(p.set(c.x, c.g - 1, c.z));
            if (fill.isAir() || !fill.getFluidState().isEmpty() || fill.hasBlockEntity()) {
                fill = Blocks.DIRT.defaultBlockState();
            }
            for (int y = c.top; y >= c.g; y--) {
                BlockState s = level.getBlockState(p.set(c.x, y, c.z));
                level.setBlock(q.set(c.x, y + d, c.z), s, flags);
                ops++;
            }
            for (int y = c.g; y < c.g + d; y++) {
                level.setBlock(p.set(c.x, y, c.z), fill, flags);
                ops++;
            }
        } else {
            int e = -d;
            for (int y = c.g; y <= c.top; y++) {
                BlockState s = level.getBlockState(p.set(c.x, y, c.z));
                level.setBlock(q.set(c.x, y - e, c.z), s, flags);
                ops++;
            }
            for (int y = Math.max(c.g, c.top - e + 1); y <= c.top; y++) {
                level.setBlock(p.set(c.x, y, c.z), Blocks.AIR.defaultBlockState(), flags);
                ops++;
            }
        }
        c.g += d;
        c.top += d;
        return ops;
    }

    // The houses (whatever is not ground over a column) come off and slide down the ramp: real flying blocks while there is
    // room, the rest thrown as the clients' copies (EAT mode 2). The preview strips them within half a second.
    private static void slide(ServerLevel level, LivingEntity caster, List<Col> cols, Vec3 low, boolean first) {
        int budget = 420;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int start = SubCommon.RANDOM.nextInt(Math.max(1, cols.size()));
        for (int i = 0; i < cols.size() && budget > 0; i++) {
            Col c = cols.get((start + i) % cols.size());
            if (c.top <= c.g) {
                continue;
            }
            if (SubCommon.RANDOM.nextFloat() > 0.35f) {
                continue;
            }
            for (int y = c.top; y > c.g && budget > 0; y--) {
                p.set(c.x, y, c.z);
                BlockState s = level.getBlockState(p);
                if (s.isAir() || BarbaNegra.natural(s)) {
                    continue;
                }
                double sp = BarbaNegra.rr(6, 14);
                Vec3 v = low.scale(sp).add(BarbaNegra.rr(-1, 1), BarbaNegra.rr(1, 4), BarbaNegra.rr(-1, 1));
                BlockPos at = p.immutable();
                if (SubCommon.RANDOM.nextFloat() > 0.3f || !BlocosVoando.tear(level, at, s, new Vec3(v.x * 0.07, v.y * 0.04, v.z * 0.07))) {
                    BarbaNegra.eat(level, caster, at, 2, 0, v, 0, BarbaNegra.rr(2, 3.5), false);
                }
                budget--;
            }
            // the stack is ground only now
            int y = c.top;
            while (y > c.g && level.getBlockState(p.set(c.x, y, c.z)).isAir()) {
                y--;
            }
            c.top = y;
        }
    }
}
