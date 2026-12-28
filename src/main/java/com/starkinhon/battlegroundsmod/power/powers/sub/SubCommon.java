// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Stamina;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// Shared bits of the SubAlmas' skills: timed states (a Bankai, a mask), holding a key, poses, the ground under a point.
public final class SubCommon {
    public static final RandomSource RANDOM = RandomSource.createThreadSafe();
    // Timed states by entity: name -> the game tick it ends.
    private static final Map<UUID, Map<String, Long>> STATES = new HashMap<>();

    private SubCommon() {
    }

    public static void setState(LivingEntity entity, String name, int ticks) {
        STATES.computeIfAbsent(entity.getUUID(), k -> new HashMap<>()).put(name, entity.level().getGameTime() + ticks);
    }

    // Ticks left on a timed state (0 when it is off).
    public static int remaining(LivingEntity entity, String name) {
        Map<String, Long> map = STATES.get(entity.getUUID());
        Long end = map == null ? null : map.get(name);
        return end == null ? 0 : (int) Math.max(0, end - entity.level().getGameTime());
    }

    // A skill that can't go off right now says why on the action bar, never fails in silence (Stark's rule, 2026-11-07).
    // Mobs just skip it.
    public static void warn(LivingEntity caster, String key, Object... args) {
        if (caster instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds." + key, args).withStyle(ChatFormatting.YELLOW), true);
        }
    }

    public static void clearState(LivingEntity entity, String name) {
        Map<String, Long> map = STATES.get(entity.getUUID());
        if (map != null) {
            map.remove(name);
        }
    }

    public static boolean hasState(LivingEntity entity, String name) {
        Map<String, Long> map = STATES.get(entity.getUUID());
        Long end = map == null ? null : map.get(name);
        return end != null && entity.level().getGameTime() < end;
    }

    // A running skill stops when its caster dies, changes power or is interrupted (stunned out of it).
    public static Guard guard(LivingEntity caster) {
        PowerData data = caster.getData(ModAttachments.POWER);
        return new Guard(caster, data.power, data.interrupts);
    }

    public record Guard(LivingEntity caster, String power, int interrupts) {
        public boolean broken() {
            PowerData now = caster.getData(ModAttachments.POWER);
            return !caster.isAlive() || caster.isRemoved() || !power.equals(now.power) || now.interrupts != interrupts;
        }
    }

    // Players hold the key; bosses hold for the ticks they picked.
    public static boolean held(LivingEntity caster, int age, int bossTicks) {
        return caster instanceof Player ? Stamina.holding(caster) : age < bossTicks;
    }

    public static void busy(LivingEntity caster, int ticks) {
        PowerData data = caster.getData(ModAttachments.POWER);
        data.busyTicks = Math.max(data.busyTicks, ticks);
    }

    public static void pose(LivingEntity caster, String skill) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), skill, false));
    }

    // Lets go of the animation waiting at its "soltar" mark (the arms come down), if it is still that one.
    public static void letGo(LivingEntity caster, String skill) {
        pose(caster, ModPayloads.PlaySkillAnimation.RELEASE + skill);
    }

    // The move was cut off: its animation (any whose name starts like this) fades from where it is.
    public static void cutPose(LivingEntity caster, String skill) {
        pose(caster, ModPayloads.PlaySkillAnimation.STOP + skill);
    }

    public static void sound(ServerLevel level, Vec3 pos, SoundEvent sound, float volume, float pitch) {
        com.starkinhon.battlegroundsmod.combat.Fx.sound(level, pos, sound, volume, pitch);
    }

    // The target in the aim, or null.
    public static LivingEntity aimed(LivingEntity caster, double range) {
        return Combat.raycastTarget(caster, range);
    }

    // A looser aim (Stark 2026-11-26: from afar the exact aim misses, worse on someone thrown in the air): whoever is under
    // the crosshair, or else whoever passing the filter is closest to the crosshair line within the cone (minDot), in
    // sight. A plain search, not Combat.inCone (that one probes Freeza Poder Total's island as if hit).
    public static LivingEntity aimedLoose(LivingEntity caster, double range, double minDot, java.util.function.Predicate<LivingEntity> filter) {
        LivingEntity target = aimed(caster, range);
        if (target != null && filter.test(target)) {
            return target;
        }
        Vec3 eye = caster.getEyePosition();
        Vec3 look = caster.getLookAngle();
        double best = 0;
        LivingEntity found = null;
        for (LivingEntity e : caster.level().getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(range))) {
            Vec3 to = Combat.center(e).subtract(eye);
            if (e == caster || !Combat.isTarget(e, caster) || !Combat.lockable(e) || to.length() > range || !filter.test(e)
                    || !caster.hasLineOfSight(e)) {
                continue;
            }
            double dot = to.normalize().dot(look);
            if (dot >= minDot && dot > best) {
                best = dot;
                found = e;
            }
        }
        return found != null ? found : target;
    }

    // Where the aim lands: the entity aimed at (its feet) or the block hit, up to range.
    public static Vec3 aimPoint(LivingEntity caster, double range) {
        LivingEntity target = aimed(caster, range);
        if (target != null) {
            return target.position();
        }
        return Combat.raycastPoint(caster, range);
    }

    // The ground under a point (a few blocks down at most), or the point itself.
    public static Vec3 ground(ServerLevel level, Vec3 at) {
        Vec3 from = at.add(0, 1.5, 0);
        HitResult hit = level.clip(new ClipContext(from, from.add(0, -8, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                net.minecraft.world.phys.shapes.CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS ? at : hit.getLocation();
    }

    // How high it stands over the ground below it (looking up to `max` blocks down; nothing there = max). The combat
    // flight's rule for the moves that run along the ground (shadows, sand, traps): they reach whoever is low enough
    // for its shadow to be on the ground under it.
    public static double aboveGround(ServerLevel level, Vec3 at, double max) {
        Vec3 from = at.add(0, 0.2, 0);
        HitResult hit = level.clip(new ClipContext(from, from.add(0, -max, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY,
                net.minecraft.world.phys.shapes.CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS ? max : at.y - hit.getLocation().y;
    }

    // The highest a shadow on the ground still catches someone flying over it.
    public static final double SHADOW_REACH_UP = 12;

    public static boolean solid(ServerLevel level, Vec3 at) {
        BlockPos pos = BlockPos.containing(at);
        return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    public static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0, v.z);
        return f.lengthSqr() < 1.0E-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    public static float smooth(float x) {
        x = Math.max(0, Math.min(1, x));
        return x * x * (3 - 2 * x);
    }

    public static float easeOutCubic(float x) {
        x = Math.max(0, Math.min(1, x));
        float u = 1 - x;
        return 1 - u * u * u;
    }

    // The world closed (ServerReset): nothing of it is kept for the next one (old entities, old game times).
    public static void resetStatics() {
        STATES.clear();
        MoveSound.resetStatics();
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        STATES.remove(caster.getUUID());
    }
}
