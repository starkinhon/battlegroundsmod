// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.item;

import java.util.HashSet;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.challenge.ArenaParty;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Fx;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// What the items of the Jujutsu structures leave in the world for a moment (JujutsuLootItems): the dome of the Selo da Barreira, the
// cube of the Reino da Prisão round who it caught, and the Corda Negra from the hand to who it hit. Never saved.
public class JjItemFx extends Entity {
    public static final int DOME = 0, CUBE = 1, ROPE = 2;
    public static final double RADIUS = 4.5;
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(JjItemFx.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(JjItemFx.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(JjItemFx.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TARGET = SynchedEntityData.defineId(JjItemFx.class, EntityDataSerializers.INT);
    private static final Set<JjItemFx> ON = new HashSet<>();

    public JjItemFx(EntityType<? extends JjItemFx> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static JjItemFx put(ServerLevel level, int kind, Vec3 at, LivingEntity owner, LivingEntity target, int life) {
        JjItemFx fx = ModEntities.JJ_ITEM_FX.get().create(level);
        if (fx == null) {
            return null;
        }
        fx.setPos(at);
        fx.entityData.set(KIND, kind);
        fx.entityData.set(LIFE, life);
        fx.entityData.set(OWNER, owner.getId());
        fx.entityData.set(TARGET, target == null ? -1 : target.getId());
        level.addFreshEntity(fx);
        ON.add(fx);
        return fx;
    }

    public static void resetStatics() {
        ON.clear();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, DOME);
        builder.define(LIFE, 20);
        builder.define(OWNER, -1);
        builder.define(TARGET, -1);
    }

    public int kind() {
        return entityData.get(KIND);
    }

    public int life() {
        return entityData.get(LIFE);
    }

    public Entity owner() {
        return level().getEntity(entityData.get(OWNER));
    }

    public Entity target() {
        return level().getEntity(entityData.get(TARGET));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        Entity owner = owner(), target = target();
        if (tickCount > life() || owner == null || !owner.isAlive() || kind() != DOME && (target == null || !target.isAlive())) {
            if (kind() == CUBE && target != null) {
                level.sendParticles(Fx.dust(0xC9A37A, 1.5f), target.getX(), target.getY(0.5), target.getZ(), 40, 0.6, 0.8, 0.6, 0);
                level.playSound(null, blockPosition(), SoundEvents.DECORATED_POT_SHATTER, SoundSource.PLAYERS, 1f, 0.7f);
            } else if (kind() == DOME) {
                level.playSound(null, blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1f, 0.7f);
            }
            discard();
            return;
        }
        if (kind() == DOME) {
            dome(level, owner);
        }
    }

    // Enemies are put out of it and what they throw stops on it.
    private void dome(ServerLevel level, Entity owner) {
        for (Entity e : level.getEntities(this, new AABB(position(), position()).inflate(RADIUS + 1))) {
            Vec3 off = e.position().subtract(position());
            if (e instanceof Projectile p) {
                if (off.length() < RADIUS && p.getOwner() != owner && (p.getOwner() == null || !ArenaParty.friendly(owner, p.getOwner()))) {
                    level.sendParticles(ParticleTypes.ENCHANTED_HIT, e.getX(), e.getY(), e.getZ(), 10, 0.1, 0.1, 0.1, 0.2);
                    e.discard();
                }
            } else if (Combat.isTarget(e, owner) && off.length() < RADIUS) {
                Vec3 flat = new Vec3(off.x, 0, off.z);
                Vec3 dir = flat.lengthSqr() < 0.01 ? owner.getLookAngle().multiply(1, 0, 1).normalize() : flat.normalize();
                e.setDeltaMovement(dir.scale(0.7).add(0, 0.12, 0));
                e.hurtMarked = true;
            }
        }
    }

    // Whether something from outside a barrier is kept from who is in it.
    static boolean shielded(LivingEntity victim, Entity attacker) {
        ON.removeIf(Entity::isRemoved);
        for (JjItemFx fx : ON) {
            Entity owner = fx.owner();
            if (fx.kind() == DOME && owner != null && fx.level() == victim.level() && (victim == owner || ArenaParty.friendly(owner, victim))
                    && victim.position().distanceTo(fx.position()) < RADIUS && attacker.position().distanceTo(fx.position()) >= RADIUS - 0.6) {
                return true;
            }
        }
        return false;
    }

    static boolean caught(LivingEntity victim) {
        ON.removeIf(Entity::isRemoved);
        return ON.stream().anyMatch(fx -> fx.kind() == CUBE && fx.target() == victim);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 96 * 96;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(kind() == ROPE ? 24 : RADIUS + 1);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
