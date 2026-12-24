// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.barbanegra;

import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// V, Liberacao (preview liberation(), v4). The belly full: 0.75 s of a dark core growing at his chest, the darkness pulled
// in; then the burst and everything he swallowed comes out in a fan (140 degrees, up to 50 blocks): every block flies as a
// real hit (the server follows each one: it breaks the house it meets, the clients draw it), the foes in the fan thrown.
// Damage 4 to 14% by how many blocks were kept (up to 1500). Cooldown 16 s. With nothing kept it spits 600 house blocks
// (the preview's "cheio").
public final class Liberacao {
    static final int CHARGE = 15, SPIT_END = 48;
    private static int nextId = 1;
    private static final BlockState[] DEFAULT = {Blocks.WHITE_TERRACOTTA.defaultBlockState(), Blocks.WHITE_TERRACOTTA.defaultBlockState(),
            Blocks.OAK_PLANKS.defaultBlockState(), Blocks.BRICKS.defaultBlockState(), Blocks.BRICKS.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(),
            Blocks.OAK_LOG.defaultBlockState(), Blocks.GLASS.defaultBlockState(), Blocks.OAK_LEAVES.defaultBlockState()};

    private static final class Shot {
        int id;
        Vec3 p, v;
        BlockState s;
        int age;
    }

    private Liberacao() {
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        PowerData data = caster.getData(ModAttachments.POWER);
        int interrupts = data.interrupts;
        Deque<BlockState> bag = BarbaNegra.bag(caster);
        if (bag.isEmpty()) {
            for (int i = 0; i < 600; i++) {
                bag.push(DEFAULT[i % DEFAULT.length]);
            }
        }
        int total = bag.size();
        float damage = BarbaNegra.frac(0.06 + 0.14 * Math.min(1, total / 1500.0));
        SubCommon.busy(caster, SPIT_END + 8);
        SubCommon.pose(caster, "barbanegra.liberacao");
        MoveSound.own(level, caster.position(), ModSounds.BARBANEGRA_LIBERACAO_INCHA);
        List<Shot> shots = new ArrayList<>();
        Set<Integer> hitFoes = new HashSet<>();
        int[] sent = {0};
        Tasks.add(age -> {
            boolean cut = !caster.isAlive() || data.interrupts != interrupts;
            Vec3 fw = Combat.flatLook(caster), rt = BarbaNegra.right(fw);
            Vec3 c = BarbaNegra.chest(caster);
            if (age < CHARGE && !cut) {
                double k = age / (double) CHARGE;
                SubNet.send(level, BnNet.CORE, caster.getId(), c.add(fw.scale(0.9)), Vec3.ZERO, (float) ((0.3 + 0.45 * (1 - Math.pow(1 - k, 3)))), 1, 0);
                BarbaNegra.ink(level, c, new Vec3(0, 1.2, 0), 3, 1.3, 1.1);
                BarbaNegra.inkStream(level, 0, c.add(BarbaNegra.rr(-3, 3), BarbaNegra.rr(-1, 2), BarbaNegra.rr(-3, 3)), c.add(fw.scale(0.9)), 2, 0.5, 10);
                if (age % 4 == 0) {
                    BarbaNegra.screen(level, c, 0, 0.1 + 0.2 * k, 0);
                }
                return false;
            }
            if (age == CHARGE && !cut) {
                SubNet.send(level, BnNet.CORE, caster.getId(), c.add(fw.scale(0.9)), Vec3.ZERO, -1, 1, 0);
                BarbaNegra.screen(level, c, 2, 1.4, 0);
                BarbaNegra.hitstop(caster, 2);
                BarbaNegra.darkHit(level, c, true);
                SubNet.send(level, BnNet.INK, 0, c, Vec3.ZERO, 60, 1.8f, 1.8f);
                MoveSound.loose(level, c, ModSounds.BARBANEGRA_LIBERACAO_COSPE);
            }
            if (age <= SPIT_END && !cut) {
                double k = (age - CHARGE) / (double) (SPIT_END - CHARGE);
                int want = (int) Math.floor(total * Math.min(1, 1 - Math.pow(1 - k, 1.4)));
                while (sent[0] < want && !bag.isEmpty()) {
                    BlockState s = bag.pop();
                    sent[0]++;
                    double yaw = BarbaNegra.rr(-1.25, 1.25) * (SubCommon.RANDOM.nextFloat() < 0.15f ? 2.4 : 1), pitch = BarbaNegra.rr(0.05, 0.85),
                            sp = BarbaNegra.rr(26, 50);
                    double fx = fw.x * Math.cos(yaw) + rt.x * Math.sin(yaw), fz = fw.z * Math.cos(yaw) + rt.z * Math.sin(yaw);
                    Vec3 d = new Vec3(fx * Math.cos(pitch), Math.sin(pitch), fz * Math.cos(pitch));
                    Shot sh = new Shot();
                    sh.id = nextId++;
                    sh.p = c.add(d.scale(1.6)).add(BarbaNegra.rr(-0.5, 0.5), BarbaNegra.rr(-0.5, 0.5), BarbaNegra.rr(-0.5, 0.5));
                    sh.v = new Vec3(d.x * sp, d.y * sp + 3, d.z * sp);
                    sh.s = s;
                    shots.add(sh);
                    SubNet.send(level, BnNet.SPIT, sh.id, sh.p, sh.v, Block.getId(s), 0, 0);
                }
                if (SubCommon.RANDOM.nextFloat() < 0.8f) {
                    BarbaNegra.ink(level, c.add(fw.scale(1.2)), new Vec3(0, 1.5, 0), 2, 0.8, 1.4);
                }
                // the foes in the fan as it opens (140 degrees, 40 blocks a second)
                double reach = (age - CHARGE) / 20.0 * 40;
                for (LivingEntity t : Combat.inRadius(level, caster.position(), Math.min(50, reach), caster)) {
                    Vec3 to = t.position().subtract(caster.position());
                    double L = Math.sqrt(to.x * to.x + to.z * to.z);
                    double ang = Math.acos(Mth.clamp((to.x * fw.x + to.z * fw.z) / Math.max(1e-4, L), -1, 1));
                    if (ang < 1.4 && hitFoes.add(t.getId())) {
                        Combat.hurt(caster, t, damage);
                        Combat.push(t, BarbaNegra.flat(to), 1.3, 0.6);
                        Stun.apply(t, 25);
                        BarbaNegra.darkHit(level, Combat.center(t), false);
                    }
                }
            }
            fly(level, caster, shots);
            return (age > SPIT_END || cut) && shots.isEmpty();
        });
        return true;
    }

    // Each spat block flies as the preview's debris (gravity 30, drag 0.15 a second): it stops in the first solid block,
    // breaking the house it hits (the blocks round it torn and thrown on), or in the ground.
    private static void fly(ServerLevel level, LivingEntity caster, List<Shot> shots) {
        boolean blocks = BlockRules.canBreak(level);
        for (int i = shots.size() - 1; i >= 0; i--) {
            Shot sh = shots.get(i);
            sh.age++;
            Vec3 prev = sh.p;
            sh.v = sh.v.add(0, -30 / 20.0, 0).scale(1 - 0.15 / 20);
            sh.p = sh.p.add(sh.v.scale(1 / 20.0));
            BlockPos hit = null;
            int steps = Math.max(1, (int) Math.ceil(sh.v.length() / 20 / 0.5));
            for (int st = 1; st <= steps; st++) {
                Vec3 q = prev.lerp(sh.p, st / (double) steps);
                BlockPos bp = BlockPos.containing(q);
                if (!level.hasChunk(bp.getX() >> 4, bp.getZ() >> 4)) {
                    break;
                }
                BlockState s = level.getBlockState(bp);
                if (!s.isAir() && s.getFluidState().isEmpty() && !s.canBeReplaced()) {
                    hit = bp;
                    sh.p = q;
                    break;
                }
            }
            if (hit != null || sh.age > 120) {
                SubNet.send(level, BnNet.SPIT, sh.id, sh.p, Vec3.ZERO, Block.getId(sh.s), 1, 0);
                if (hit != null && MoveSound.paced(level, caster, "liberacao_bate", 3)) {
                    MoveSound.loose(level, sh.p, ModSounds.BARBANEGRA_LIBERACAO_BATE, 1, MoveSound.vary());
                }
                if (hit != null && blocks) {
                    int gy = BarbaNegra.groundNatural(level, hit.getX(), hit.getZ());
                    if (hit.getY() > gy) {
                        // a house: the blocks round the hit torn and thrown on with it
                        Vec3 on = sh.v.scale(0.03);
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dy = -1; dy <= 1; dy++) {
                                for (int dz = -1; dz <= 1; dz++) {
                                    BlockPos p = hit.offset(dx, dy, dz);
                                    BlockState s = level.getBlockState(p);
                                    if (p.getY() <= gy || s.isAir() || BlockRules.keeps(s) || s.getDestroySpeed(level, p) < 0 || SubCommon.RANDOM.nextFloat() < 0.35f) {
                                        continue;
                                    }
                                    if (!BlocosVoando.tear(level, p, s, on.add(BarbaNegra.rr(-0.15, 0.15), BarbaNegra.rr(0, 0.3), BarbaNegra.rr(-0.15, 0.15)))) {
                                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
                                    }
                                }
                            }
                        }
                    }
                }
                shots.remove(i);
            }
        }
    }
}
