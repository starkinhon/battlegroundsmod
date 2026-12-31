// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.pain;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

// Pain (Naruto), the Deva Path, made for the villains' tournament video (Stark 2026-12-05) as an entity of a divine soul
// (boss/PainEntity); a divine soul a player wears since Stark 2026-12-23 ("adapta totalmente pra player"). Ported from the
// approved preview (forja/pain-kit, https://claude.ai/artifact/C2A8tcKC2xjrWUMifbtZcz, v7): the game repeats its timeline
// (seconds x 20), its numbers and its look (client/fx/pain).
//   Z Shinra Tensei (Shinra): a sphere round him throws everything away, a crater with a pillar under him.
//   X Bansho Ten'in (Bansho): pulls the aimed target to his hand and holds it 1 s; Z then is the combo (through a house).
//   C Hastes de Chakra (Hastes): three black rods; stuck, held in place and drained of stamina. Blockable.
//   B Chibaku Tensei (Chibaku): held (a player: still held after 0.3 s), the core goes 60 blocks up and pulls ONLY blocks into a moon that grows until B
//     again drops it on the aim (2x what it pulled); tapped, the core flies at the target, a dome of blocks closes round
//     it and bursts.
//   V Shinra Tensei over the village (ShinraVila): he goes 40 blocks up, the world greys, a crater of 80.
//   Shift+Z Preta (Preta): a barrier on the whole body drinks energy techniques into life; too much and it bursts (stone
//     3 s, how Naruto beat him). Touching drains stamina.
//   Shift+X Humano (Humano): his body glows 0.7 s (the warning), then he grabs the head and pulls the soul out: 10 s with
//     no techniques. A guard stops it and stuns him 1.5 s.
//   Shift+C Asura (Asura): two mechanical arms, eight curving missiles with a mark on the ground.
//   Shift+V Tempestade (Tempestade): ground, walls and foes pulled into an orbit round him, then let go as shrapnel.
// Cooldowns (Stark 2026-12-05): Z 20 s (also while being beaten, like Kokushibo's X and B), X 20 s (inside: the second press
// pushes), C 40 s, B moon 90 s and tap 30 s (inside Chibaku), V 200 s, Shift+Z 25, Shift+X 40, Shift+C 18, Shift+V 70.
// The manga's rule: after a gravity technique (Z, X, B, V, Shift+V) the others are locked 5 s (the Deva Path's gap).
public final class Pain {
    public static final String ID = "pain";
    public static final int COLOR = 0x9D8BD6;
    // Damages are on the mod's scale: a value of 85 is 10% of a life at the same tier (Tiers: 850 = a whole life).
    static final float LIFE = 850f;
    static final String GRAVITY = "pain_gravity";
    static final int GRAVITY_LOCK = 100;

    private Pain() {
    }

    public static Power create() {
        return new Power(ID, COLOR, 1.3f, List.of(
                new Ability(400, 0, Shinra::use).asBeatenCounter(),
                new Ability(0, 0, Bansho::use),
                new Ability(800, 0, Hastes::use),
                new Ability(4000, 0, ShinraVila::use),
                new Ability(0, 0, Chibaku::use)),
                Arrays.asList(new Ability(500, 0, Preta::use), new Ability(800, 0, Humano::use), new Ability(360, 0, Asura::use),
                        new Ability(1400, 0, Tempestade::use), null));
    }

    // ---------- the gravity lock ----------

    static boolean gravityLocked(LivingEntity caster) {
        return SubCommon.hasState(caster, GRAVITY);
    }

    // A move that can't go off says why on the action bar (a player; Stark's rule 2026-11-07, never fail in silence).
    // Always false, so the key spends nothing.
    static boolean no(LivingEntity caster, String key, Object... args) {
        SubCommon.warn(caster, "pain." + key, args);
        return false;
    }

    static boolean gravityNo(LivingEntity caster) {
        return no(caster, "gravidade", secs(SubCommon.remaining(caster, GRAVITY)));
    }

    // Whole seconds, rounded up, for the messages.
    static int secs(int ticks) {
        return Math.max(1, (ticks + 19) / 20);
    }

    // A key's cooldown shown on the HUD for a move that keeps its own clock (Bansho, Chibaku): only a player's, on the key
    // that runs it (SkillSwap: Montar Kit and the Roleta put it on other keys), never lowering one already longer.
    static void showCooldown(LivingEntity caster, int slot, int ticks) {
        if (ticks > 0 && caster instanceof net.minecraft.server.level.ServerPlayer player) {
            com.starkinhon.battlegroundsmod.power.SkillSwap.raiseCooldown(caster, ID, slot, ticks);
            com.starkinhon.battlegroundsmod.power.PowerLogic.sync(player);
        }
    }

    static void lockGravity(LivingEntity caster, int afterTicks) {
        SubCommon.setState(caster, GRAVITY, afterTicks + GRAVITY_LOCK);
    }

    // ---------- shared look ----------

    static void hit(ServerLevel level, Vec3 at, boolean big) {
        SubNet.send(level, PnNet.HIT, 0, at, Vec3.ZERO, big ? 1 : 0, 0, 0);
    }

    static void eyes(ServerLevel level, LivingEntity caster, float strength, int ticks) {
        SubNet.send(level, PnNet.EYES, caster.getId(), caster.getEyePosition(), Vec3.ZERO, strength, ticks, 0);
    }

    static void grey(ServerLevel level, Vec3 at, float amount, int ticks) {
        SubNet.send(level, PnNet.GREY, 0, at, Vec3.ZERO, amount, ticks, 0);
    }

    static float frac(double share) {
        return (float) (LIFE * share);
    }

    // ---------- the Shinra Tensei ----------

    static final class Shell {
        float damageIn = frac(0.12), damageOut = frac(0.05);
        double foePow = 2.2, foeUp = 0.7, blockPow = 1.5, keep = 0.15;
        int stun = 25, style;
        boolean blocks = true;
        // flatR > 0: the damage falls with the distance on the ground (to flatR), not from the shell's middle (the village's
        // Shinra, cast from 40 blocks up, still hurts most right under him)
        double flatR, ease = 3;
        Set<Integer> skip = new HashSet<>();
    }

    // A shell growing from o to Rmax in dur ticks (the preview's shinra(): eased out, cube 3): whoever it touches is hurt
    // and thrown out, the blocks above the ground in its way fly (real flying blocks, as many as the budget allows; the
    // rest of what is close turns to air, the far ones stay, keep makes holes in what it tears).
    static void shinra(LivingEntity caster, ServerLevel level, Vec3 o, double Rmax, int dur, Shell opt) {
        SubNet.send(level, PnNet.SHELL, caster.getId(), o, Vec3.ZERO, (float) Rmax, dur, opt.style);
        boolean blocks = opt.blocks && BlockRules.canBreak(level) && Rmax <= 32;
        int ground = Ruin.ground(level, Mth.floor(o.x), Mth.floor(o.z));
        double[] last = {0};
        Tasks.add(age -> {
            double k = Math.min(1, (age + 1) / (double) dur);
            double R = 0.4 + Rmax * (1 - Math.pow(1 - k, opt.ease));
            for (LivingEntity t : Combat.inRadius(level, o, R, caster)) {
                if (!opt.skip.add(t.getId())) {
                    continue;
                }
                Vec3 to = Combat.center(t).subtract(o);
                double u = opt.flatR > 0 ? Math.min(1, Math.sqrt(to.x * to.x + to.z * to.z) / opt.flatR) : Math.min(1, to.length() / Rmax);
                Combat.hurt(caster, t, Mth.lerp((float) u, opt.damageIn, opt.damageOut));
                double pw = opt.foePow * (1 - u * 0.6);
                Combat.push(t, new Vec3(to.x, 0, to.z), pw, opt.foeUp + Math.max(0, to.y) * 0.02);
                Stun.apply(t, opt.stun);
            }
            if (blocks && R - last[0] >= 0.8) {
                blow(level, o, last[0], R, Rmax, ground, opt);
                last[0] = R;
            }
            return k >= 1;
        });
    }

    // Only the blocks of a small shell, at once (a missile breaking a wall).
    static void shinraBlocks(ServerLevel level, Vec3 o, double R, Shell opt) {
        if (BlockRules.canBreak(level)) {
            blow(level, o, 0, R, R, Ruin.ground(level, Mth.floor(o.x), Mth.floor(o.z)), opt);
        }
    }

    // The blocks above the ground (houses, trees, walls) between radius r0 and r1 of o fly away from it.
    private static void blow(ServerLevel level, Vec3 o, double r0, double r1, double Rmax, int ground, Shell opt) {
        int R = Mth.ceil(r1);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int ox = Mth.floor(o.x), oy = Mth.floor(o.y), oz = Mth.floor(o.z);
        for (int dx = -R; dx <= R; dx++) {
            for (int dz = -R; dz <= R; dz++) {
                // only the shell of this column: what is between r0 and r1, and not the air above
                double h = dx * dx + dz * dz;
                if (h > r1 * r1 || !level.hasChunk(ox + dx >> 4, oz + dz >> 4)) {
                    continue;
                }
                int alto = Mth.ceil(Math.sqrt(r1 * r1 - h)), oco = h < r0 * r0 ? Mth.floor(Math.sqrt(r0 * r0 - h)) - 1 : -1;
                LevelChunk chunk = level.getChunk(ox + dx >> 4, oz + dz >> 4);
                for (int dy = Math.max(-Math.min(R, alto), ground + 1 - oy); dy <= Math.min(R, alto); dy++) {
                    if (Math.abs(dy) <= oco) {
                        dy = oco + 1;
                    }
                    int section = chunk.getSectionIndex(oy + dy);
                    if (section < 0 || section >= chunk.getSectionsCount() || chunk.getSection(section).hasOnlyAir()) {
                        dy += 15 - (oy + dy & 15);
                        continue;
                    }
                    double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (d <= r0 || d > r1) {
                        continue;
                    }
                    p.set(ox + dx, oy + dy, oz + dz);
                    BlockState s = level.getBlockState(p);
                    if (s.isAir() || BlockRules.dissolve(level, p, s) || BlockRules.keeps(s) || s.getDestroySpeed(level, p) < 0) {
                        continue;
                    }
                    // grass and flowers never stay, however far (they do not fly, so the far ones were always left)
                    if (s.canBeReplaced() || s.getCollisionShape(level, p).isEmpty()) {
                        BlockRules.air(level, p);
                        continue;
                    }
                    if (SubCommon.RANDOM.nextDouble() < opt.keep * d / Rmax) {
                        continue;
                    }
                    double u = d / Rmax;
                    double pw = opt.blockPow * (1 - u * 0.8) + 0.3;
                    Vec3 v = new Vec3(dx / d * pw, dy / d * pw * 0.5 + 0.35 + SubCommon.RANDOM.nextDouble() * 0.3, dz / d * pw);
                    if (!BlocosVoando.tear(level, p.immutable(), s, v) && u < 0.55) {
                        BlockRules.air(level, p);
                    }
                }
            }
        }
    }
}
