// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.animal.jjmob;

import com.starkinhon.battlegroundsmod.combat.Fx;
import com.starkinhon.battlegroundsmod.universe.JujutsuActivities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// What is hit, not fought, in the missions of the Jujutsu structures (universe/JujutsuMissoes): a cursed head that comes out of a
// hole of the burrow under the Yasohachi bridge and goes back in, or an eye stuck to the wall of a cell of the Detention Centre. One
// blow of a player, whatever it is, bursts it; it never moves from its spot and is never saved.
public class JjAlvo extends Mob {
    public static final int HEAD = 0, EYE = 1;
    public static final int OUT = 0, HIT = 1, LEAVING = 2;
    // ticks it takes to come out, to burst and to go back in
    public static final int RISE = 7, BURST = 6, LEAVE = 8;
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(JjAlvo.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(JjAlvo.class, EntityDataSerializers.INT);
    private Vec3 spot;
    private int life = -1, left;
    // on the client: how long it has been out and in its state
    public int since, sinceO;

    public JjAlvo(EntityType<? extends JjAlvo> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
        setSilent(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(KIND, HEAD);
        builder.define(STATE, OUT);
    }

    // life: ticks it stays out, or under 0 for ever.
    public void place(Vec3 at, float yaw, int kind, int life) {
        spot = at;
        this.life = life;
        entityData.set(KIND, kind);
        moveTo(at.x, at.y, at.z, yaw, 0);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
        yBodyRotO = yHeadRotO = yaw;
    }

    public int kind() {
        return entityData.get(KIND);
    }

    public int state() {
        return entityData.get(STATE);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (STATE.equals(key)) {
            since = sinceO = 0;
        }
    }

    @Override
    protected void registerGoals() {
    }

    @Override
    public void tick() {
        baseTick();
        sinceO = since++;
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        setDeltaMovement(Vec3.ZERO);
        if (spot != null && position().distanceToSqr(spot) > 1e-4) {
            setPos(spot.x, spot.y, spot.z);
        }
        int state = state();
        if (state == OUT) {
            if (tickCount == 1) {
                dirt(level, 18);
                level.playSound(null, blockPosition(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1f, 0.7f);
            }
            if (life > 0 && --life == 0) {
                entityData.set(STATE, LEAVING);
                left = LEAVE;
                JujutsuActivities.missed(this);
            }
        } else if (--left <= 0) {
            if (state == LEAVING) {
                dirt(level, 10);
            }
            discard();
        }
    }

    // The ground it comes out of.
    private void dirt(ServerLevel level, int n) {
        if (kind() != HEAD) {
            return;
        }
        BlockState s = net.minecraft.world.level.block.Blocks.COARSE_DIRT.defaultBlockState();
        level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, s), getX(), getY() + 0.3, getZ(), n, 0.45, 0.25, 0.45, 0.1);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(level() instanceof ServerLevel level) || isRemoved()) {
            return false;
        }
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            discard();
            return true;
        }
        Entity by = source.getEntity();
        if (state() != OUT || amount <= 0 || !(by instanceof ServerPlayer player) || !JujutsuActivities.hit(this, player)) {
            return false;
        }
        entityData.set(STATE, HIT);
        left = BURST;
        double y = getY() + getBbHeight() * 0.5;
        level.sendParticles(Fx.dust(0x8A2BE2, 1.6f), getX(), y, getZ(), 26, 0.35, 0.35, 0.35, 0);
        level.sendParticles(Fx.dust(kind() == EYE ? 0xB01030 : 0x3A1450, 1.8f), getX(), y, getZ(), 20, 0.4, 0.4, 0.4, 0);
        level.sendParticles(ParticleTypes.SQUID_INK, getX(), y, getZ(), 12, 0.2, 0.2, 0.2, 0.12);
        level.playSound(null, blockPosition(), SoundEvents.SLIME_BLOCK_BREAK, SoundSource.HOSTILE, 1.2f, 0.7f);
        level.playSound(null, blockPosition(), SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 1f, 1.3f);
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public void knockback(double strength, double x, double z) {
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        return effect.is(net.minecraft.world.effect.MobEffects.GLOWING);
    }

    @Override
    public boolean isInWall() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }
}
