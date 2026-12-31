// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.db;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModEffects;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Sight;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

// Shared bits of the Dragon Ball SubAlmas (Goku, Vegeta, Freeza, Piccolo, Kuririn, Mestre Kame): where the hands are,
// the ki beam that hurts along its length, the buffs that change the base fighting (Kaioken, Max Power) and the
// defenses checked on every hit (Suiken's dodges, the Taiyoken's stun broken by a hit from the front).
public final class DbCommon {
    public static final String KAIOKEN = "db_kaioken";
    public static final String MAX_POWER = "db_max_power";
    public static final String SUIKEN = "db_suiken";
    public static final String BLIND = "db_blind";
    private static final Map<Integer, Long> LAST_COUNTER = new HashMap<>();

    private DbCommon() {
    }

    // Where a beam goes: at whoever the combat flight is locked on (the look of a flying player reaches the server a tick
    // late and the beam went off to the side in the 2026-11-13 test), else along the look.
    public static Vec3 aim(LivingEntity caster) {
        LivingEntity locked = com.starkinhon.battlegroundsmod.combat.AirFight.target(caster);
        // Its beam already out at someone in the air fight: straight where it was fired (Stark 2026-12-02: the beams
        // followed the target every tick and the dodge was useless). The lock only helps the aim when it fires.
        // The first ticks of the beam still follow the target (the launch, LAUNCH ticks). It locked on the very first
        // tick, on the spot where a Vegeta in his Sumico was hidden or on one right on top of the caster, and the
        // Kamehameha went off sideways or into the ground (Stark's videos 2026-12-02).
        BeamLock held = BEAM_LOCK.get(caster.getUUID());
        long now = caster.level().getGameTime();
        if (held != null && held.until() >= now && locked != null && com.starkinhon.battlegroundsmod.combat.AirFight.straightAt(locked)
                && (now - held.since() >= LAUNCH || locked.isInvisible())) {
            // gone in a Sumico: it holds still instead of chasing where it hid (the launch starts over when it shows up)
            return held.dir();
        }
        if (locked != null && locked.isAlive() && locked.distanceTo(caster) <= 48) {
            Vec3 d = com.starkinhon.battlegroundsmod.combat.Combat.center(locked).subtract(caster.getEyePosition());
            if (d.lengthSqr() > 1.0E-4) {
                return d.normalize();
            }
        }
        return caster.getLookAngle();
    }

    // Both hands brought together in front of the chest (Kamehameha, Final Flash).
    public static Vec3 hands(LivingEntity caster) {
        Vec3 look = aim(caster);
        return caster.position().add(0, caster.getBbHeight() * 0.58, 0).add(look.scale(0.55));
    }

    // A point of the body in pixels of the model (16 to its 0.9375 blocks), as on the pose sheets of tools/poses/subalmas:
    // to his right, up from the feet and ahead.
    private static Vec3 bodyPoint(LivingEntity caster, double right, double up, double ahead) {
        Vec3 flat = SubCommon.flat(caster.getLookAngle());
        double px = 0.9375 / 16 * caster.getBbHeight() / 1.8;
        return caster.position().add(0, up * px, 0).add(flat.cross(new Vec3(0, 1, 0)).scale(right * px)).add(flat.scale(ahead * px));
    }

    // Where the hands hold the ball while a beam charges: they meet in front and go back to his side (the poses CONCHA of
    // the Kamehameha, on the right hip, and LADO of the Galick Gun, at the left of the chest).
    public static Vec3 cupped(LivingEntity caster, int age, boolean galick) {
        Vec3 side = galick ? bodyPoint(caster, -8, 18, 1.4) : bodyPoint(caster, 8.8, 12.6, -1.6);
        return hands(caster).lerp(side, SubCommon.smooth((age - 3) / 5f));
    }

    // The right hand held out.
    public static Vec3 hand(LivingEntity caster) {
        Vec3 look = caster.getLookAngle();
        Vec3 right = SubCommon.flat(look).cross(new Vec3(0, 1, 0));
        return caster.position().add(0, caster.getBbHeight() * 0.62, 0).add(right.scale(0.38)).add(look.scale(0.45));
    }

    // The left hand held out.
    public static Vec3 handLeft(LivingEntity caster) {
        Vec3 look = caster.getLookAngle();
        Vec3 right = SubCommon.flat(look).cross(new Vec3(0, 1, 0));
        return caster.position().add(0, caster.getBbHeight() * 0.62, 0).add(right.scale(-0.38)).add(look.scale(0.45));
    }

    // A finger raised over the head (Death Ball, Kienzan, Death Saucer).
    public static Vec3 raised(LivingEntity caster) {
        Vec3 right = SubCommon.flat(caster.getLookAngle()).cross(new Vec3(0, 1, 0));
        return caster.position().add(0, caster.getBbHeight() * 1.2, 0).add(right.scale(0.35));
    }

    // Two fingers on the forehead (Instant Transmission, Makankosappo).
    public static Vec3 forehead(LivingEntity caster) {
        Vec3 look = caster.getLookAngle();
        return caster.getEyePosition().add(look.scale(0.3)).add(0, 0.12, 0);
    }

    public static double groundY(ServerLevel level, Vec3 at) {
        return SubCommon.ground(level, at).y;
    }

    // since: the tick its beam came out (or its target showed up again); until: kept alive by every tick it is out
    private record BeamLock(Vec3 dir, long until, long since) {
    }

    // the ticks a beam still turns after its target when it comes out (see aim)
    private static final int LAUNCH = 4;

    // whose beam is out right now, and the direction it left in (see aim)
    private static final java.util.Map<java.util.UUID, BeamLock> BEAM_LOCK = new java.util.concurrent.ConcurrentHashMap<>();

    // Where a beam from `from` along `dir` stops: the first block, or the first one hit (pierce = goes through everyone).
    // With soulsBlockDestruction on it bores through the blocks on its way first (combat/BeamBore).
    public static Vec3 beamEnd(LivingEntity caster, ServerLevel level, Vec3 from, Vec3 dir, double range, double radius, boolean pierce) {
        return beamEnd(caster, level, from, dir, range, radius, pierce, true);
    }

    // bore false: it stops on the first block even with soulsBlockDestruction on (a jet made to rake the ground).
    public static Vec3 beamEnd(LivingEntity caster, ServerLevel level, Vec3 from, Vec3 dir, double range, double radius, boolean pierce, boolean bore) {
        long now = level.getGameTime();
        BeamLock was = BEAM_LOCK.get(caster.getUUID());
        // The direction it goes this tick (aim: after the launch it is the one it left in); each tick it is still out
        // keeps it alive a moment longer. A target hidden in its Sumico starts the launch again when it shows up.
        boolean going = was != null && was.until() >= now - 1;
        LivingEntity at = com.starkinhon.battlegroundsmod.combat.AirFight.target(caster);
        long since = !going || at != null && at.isInvisible() ? now : was.since();
        BEAM_LOCK.put(caster.getUUID(), new BeamLock(dir, now + 2, since));
        if (BEAM_LOCK.size() > 64) {
            BEAM_LOCK.values().removeIf(b -> b.until() < now - 20);
        }
        // a soul fighting in the air stops turning after the target while its beam is out (AirCombat.beamFired)
        if (caster instanceof com.starkinhon.battlegroundsmod.boss.SoulBoss soul && soul.air() != null) {
            soul.air().beamFired();
        }
        // the blocks on its way torn out before it finds where it stops (Stark 2026-12-03)
        if (bore) {
            com.starkinhon.battlegroundsmod.combat.BeamBore.bore(caster, level, from, dir, range, radius);
        }
        Vec3 far = from.add(dir.scale(range));
        var hit = Sight.clip(level, new net.minecraft.world.level.ClipContext(from, far, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, caster));
        Vec3 end = hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? far : hit.getLocation();
        if (!pierce) {
            double best = from.distanceTo(end);
            for (LivingEntity t : Combat.alongLine(level, from, end, radius, caster)) {
                double d = Combat.center(t).distanceTo(from);
                if (d < best) {
                    best = d;
                }
            }
            end = from.add(dir.scale(best));
        }
        return end;
    }

    // Everyone along a line from `from` to `to`, hurt by damage each, once per `every` ticks (hitAt keeps track). Every
    // beam that hurts this way also scars the ground under it.
    public static void hurtAlong(LivingEntity caster, ServerLevel level, Vec3 from, Vec3 to, double radius, float damage, int age, int every,
            Map<Integer, Integer> hitAt, Vec3 push) {
        // The beam's body tears the ground it runs over, not only its blast (DbScar).
        DbScar.along(caster, level, from, to, radius);
        for (LivingEntity t : Combat.alongLine(level, from, to, radius, caster)) {
            Integer last = hitAt.get(t.getId());
            if (last != null && age - last < every) {
                continue;
            }
            hitAt.put(t.getId(), age);
            Combat.hurtMagic(caster, t, damage);
            if (push != null) {
                t.setDeltaMovement(t.getDeltaMovement().scale(0.3).add(push));
                t.hurtMarked = true;
            }
        }
    }

    public static void hurtRadius(LivingEntity caster, ServerLevel level, Vec3 at, double radius, float damage, double push, double up) {
        for (LivingEntity t : Combat.inRadius(level, at, radius, caster)) {
            double k = 1 - 0.5 * Math.min(1, Combat.center(t).distanceTo(at) / Math.max(0.1, radius));
            Combat.hurtMagic(caster, t, (float) (damage * k));
            if (push > 0) {
                Combat.pushFrom(t, at, push * k, up);
            }
        }
    }

    // The same blast with a sound of its own (null: the move already plays it).
    public static void boom(ServerLevel level, Vec3 at, float radius, int color, int seed, java.util.function.Supplier<net.minecraft.sounds.SoundEvent> sound) {
        SubNet.send(level, SubNet.KI_BOOM, 0, at, new Vec3(groundY(level, at), 0, 0), radius, color, seed);
        if (sound != null) {
            MoveSound.loose(level, at, sound);
        }
    }

    public static void boom(ServerLevel level, Vec3 at, float radius, int color, int seed) {
        boom(level, at, radius, color, seed, null);
        SubCommon.sound(level, at, SoundEvents.GENERIC_EXPLODE.value(), 1f + radius * 0.2f, 1.2f - Math.min(0.5f, radius * 0.08f));
    }

    // A big crater (the charged Genki Dama, tens of blocks wide): from the middle out over ticks so the server never
    // breaks it all at once (like Bills' Destruction Touch), deep in the middle and shallow at the rim, with what stands
    // over it (trees, houses) gone too. No drops, no neighbor updates; some blocks on the way are thrown out instead,
    // the ones nearer the middle higher. Only with soulsBlockDestruction (and mobGriefing).
    public static void bigCrater(ServerLevel level, Vec3 center, double radius, double depth, int ticks) {
        if (radius <= 0 || !BlockRules.canBreak(level)) {
            return;
        }
        int r = (int) Math.ceil(radius);
        int up = (int) Math.ceil(Math.min(radius * 0.5, 24));
        BlockPos mid = BlockPos.containing(center);
        int[] flown = {0};
        int flyMax = (int) Math.min(60, 8 + radius);
        // the columns from the middle out (dx, dz, distance x 64)
        java.util.List<int[]> list = new java.util.ArrayList<>();
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double flat = Math.sqrt(dx * dx + dz * dz);
                if (flat <= radius) {
                    list.add(new int[] {dx, dz, (int) Math.round(flat * 64)});
                }
            }
        }
        list.sort((a, b) -> Integer.compare(a[2], b[2]));
        int[][] cols = list.toArray(new int[0][]);
        int[] next = {0};
        int span = Math.max(1, ticks);
        // The front still reaches the rim in about `ticks` ticks, but never more than CRATER_BUDGET block changes a pulse,
        // every big crater together, and only on every CRATER_PULSE-th tick (Stark 2026-11-30, a LAN friend: "na
        // genkidama meu jogo só congelou"). The full Genki Dama's crater is ~100k blocks: a ring a tick took up to ~15k
        // blocks out in one tick, and the friend's client re-meshed every touched chunk section every tick.
        Tasks.add(age -> {
            if (age % CRATER_PULSE != 0) {
                return false;
            }
            double front = radius * Math.min(1, (age + CRATER_PULSE) / (double) span) * 64;
            while (next[0] < cols.length && (cols[next[0]][2] <= front || age >= span) && craterRoom(level)) {
                int[] col = cols[next[0]++];
                int dx = col[0], dz = col[1];
                double k = col[2] / 64.0 / radius;
                // A ragged rim: each column a little deeper or shallower than its neighbors.
                double rough = 0.85 + 0.3 * SubCommon.RANDOM.nextDouble();
                int bottom = -(int) Math.round(depth * Math.sqrt(Math.max(0, 1 - k * k)) * rough);
                int top = (int) Math.round(up * (1 - k * 0.5));
                for (int dy = top; dy >= bottom; dy--) {
                    BlockPos block = mid.offset(dx, dy, dz);
                    if (!level.isLoaded(block)) {
                        continue;
                    }
                    BlockState state = level.getBlockState(block);
                    // water and lava go too (BlockRules.dissolve)
                    if (com.starkinhon.battlegroundsmod.combat.BlockRules.dissolve(level, block, state)) {
                        craterSpent++;
                        continue;
                    }
                    if (state.isAir() || !state.getFluidState().isEmpty() || com.starkinhon.battlegroundsmod.combat.BlockRules.keeps(state) || state.getDestroySpeed(level, block) < 0) {
                        continue;
                    }
                    craterSpent++;
                    if (dy <= 1 && dy >= bottom - 1 && flown[0] < flyMax && SubCommon.RANDOM.nextInt(40) == 0 && com.starkinhon.battlegroundsmod.combat.BlocosVoando.solid(state)) {
                        flown[0]++;
                        FallingBlockEntity thrown = FallingBlockEntity.fall(level, block, state);
                        thrown.dropItem = false;
                        Vec3 out = new Vec3(dx, 0, dz);
                        out = out.lengthSqr() < 1.0E-4 ? Vec3.ZERO : out.normalize();
                        thrown.setDeltaMovement(out.scale(0.5 + 0.8 * SubCommon.RANDOM.nextDouble()).add(0, 0.6 + 1.0 * (1 - k) * SubCommon.RANDOM.nextDouble(), 0));
                        thrown.hurtMarked = true;
                    } else {
                        com.starkinhon.battlegroundsmod.combat.BlockBreakFx.erase(level, block, state, Block.UPDATE_CLIENTS);
                    }
                }
            }
            return next[0] >= cols.length;
        });
    }

    // Block changes a pulse for every bigCrater together, and the pulse (ticks): see bigCrater.
    private static final int CRATER_BUDGET = 6000;
    private static final int CRATER_PULSE = 2;
    private static long craterTick = Long.MIN_VALUE;
    private static int craterSpent;

    private static boolean craterRoom(ServerLevel level) {
        long now = level.getGameTime();
        if (now != craterTick) {
            craterTick = now;
            craterSpent = 0;
        }
        return craterSpent < CRATER_BUDGET;
    }

    public static void screen(ServerLevel level, Vec3 at, int preset) {
        SubNet.send(level, SubNet.SCREEN, 0, at, Vec3.ZERO, preset, 0, 0);
    }

    public static void hit(ServerLevel level, Vec3 at, float size, int color) {
        SubNet.send(level, SubNet.HIT, 0, at, Vec3.ZERO, size, color, SubCommon.RANDOM.nextInt(50));
    }

    // A move that waits for its key to be pressed again: the cooldown is set by hand when it ends (the first press
    // returns false so the key stays free).
    public static void cooldown(LivingEntity caster, int slot, int ticks) {
        PowerData data = caster.getData(ModAttachments.POWER);
        if (!data.noCooldown && !(caster instanceof Player p && p.isCreative())) {
            // slot is the move's key in its own kit: on a swapped key (Roleta, Roubar Tecnica) the key it really sits on
            com.starkinhon.battlegroundsmod.power.SkillSwap.raiseCooldown(caster, null, slot, ticks);
        }
        if (caster instanceof net.minecraft.server.level.ServerPlayer player) {
            com.starkinhon.battlegroundsmod.power.PowerLogic.sync(player);
        }
    }

    // ---------- the base fighting under a buff ----------

    // Damage of the base punches: Kaioken +50% (its levels up to +90%), Max Power +40%.
    public static float meleeMultiplier(LivingEntity attacker) {
        float k = 1;
        if (SubCommon.hasState(attacker, KAIOKEN)) {
            // B's levels (Senhor Kaioh): x3 1.6, x10 1.75, x20 1.9
            k *= new float[] {1.5f, 1.6f, 1.75f, 1.9f}[Goku.kaiokenLevel(attacker)];
        }
        if (SubCommon.hasState(attacker, MAX_POWER)) {
            k *= 1.4f;
        }
        return k;
    }

    // How much faster the punches come (Kaioken 1.5x, its levels up to 1.8x).
    public static float punchSpeed(LivingEntity attacker) {
        return SubCommon.hasState(attacker, KAIOKEN) ? 1.5f + 0.1f * Goku.kaiokenLevel(attacker) : 1;
    }

    // Every hit: Suiken lets most punches slip past (and slaps back), a frontal hit wakes whoever the Taiyoken blinded.
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        Vegeta.onIncomingDamage(event);
        LivingEntity target = event.getEntity();
        Entity attacker = event.getSource().getEntity();
        Entity direct = event.getSource().getDirectEntity();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        boolean melee = attacker != null && attacker == direct && attacker != target && attacker.distanceTo(target) < 5;
        if (melee && SubCommon.hasState(target, SUIKEN) && SubCommon.RANDOM.nextFloat() < 0.6f) {
            event.setCanceled(true);
            Vec3 side = SubCommon.flat(target.position().subtract(attacker.position())).cross(new Vec3(0, 1, 0));
            Vec3 c = Combat.center(target);
            GokuNet.velho(() -> SubNet.send(level, SubNet.STREAK, 0, c.add(side.scale(0.5)).add(target.position().subtract(attacker.position()).normalize().scale(-1)),
                    target.position().subtract(attacker.position()).normalize().scale(1.4), 0.25f, Db.WHITE, 6));
            // Both see it was a dodge (test with friends, 2026-11-25: the 60% was invisible, the blow just "did nothing").
            MoveSound.loose(level, c, ModSounds.KAME_ESQUIVA, 1, MoveSound.vary());
            SubCommon.warn(target, "kame.suiken_dodge");
            if (attacker instanceof net.minecraft.server.level.ServerPlayer p) {
                p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.soulsbattlegrounds.kame.suiken_dodged")
                        .withStyle(net.minecraft.ChatFormatting.YELLOW), true);
            }
            Long last = LAST_COUNTER.get(target.getId());
            long now = level.getGameTime();
            if (attacker instanceof LivingEntity enemy && (last == null || now - last >= 10)) {
                LAST_COUNTER.put(target.getId(), now);
                Kame.palm(target, level, enemy, true);
            } else if (attacker instanceof LivingEntity enemy) {
                Kame.palmaCena(target, level, enemy, true, false);
            }
            return;
        }
        if (attacker != null && attacker != target && SubCommon.hasState(target, BLIND)) {
            Vec3 toAttacker = SubCommon.flat(attacker.position().subtract(target.position()));
            if (toAttacker.dot(SubCommon.flat(target.getLookAngle())) > 0.2) {
                // The fright of a hit from the front wakes them on the spot (from behind it doesn't).
                wake(level, target);
            }
        }
    }

    public static void wake(ServerLevel level, LivingEntity target) {
        SubCommon.clearState(target, BLIND);
        target.removeEffect(ModEffects.ATORDOADO);
        target.removeEffect(MobEffects.BLINDNESS);
        SubNet.send(level, SubNet.DIZZY, target.getId(), target.position(), Vec3.ZERO, 0, 0, 0);
        screen(level, Combat.center(target), 17);
    }

    // Lose the target (mobs and bosses blinded by the Taiyoken).
    public static void loseTarget(LivingEntity target) {
        if (target instanceof Mob mob) {
            mob.setTarget(null);
        }
    }

    // A one-time set of who was hit (a disc that cuts each one once on the way).
    public static Set<Integer> once() {
        return new HashSet<>();
    }

    public static void later(int ticks, Runnable r) {
        Tasks.later(ticks, r);
    }

    // The world closed (ServerReset): nothing of it is kept for the next one (old entities, old game times).
    public static void resetStatics() {
        LAST_COUNTER.clear();
        Vegeta.resetStatics();
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        BEAM_LOCK.remove(caster.getUUID());
        LAST_COUNTER.remove(caster.getId());
    }
}
