// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.jj;

import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// One of the stones Todo's X (Quebra-Chao) tears out of the ground (preview forja/todo-kit/shinjuku-todo.js v9, Stark
// 2026-11-27: "do lixo pro bglh foda"). Real physics: it flies, falls, bounces two or three times losing strength and
// settles on a face; then it stays on the ground as one of Todo's stones, and every skill of his can use it: the Z swaps
// with it like with a person, the V throws it up for the Black Flash, the B kicks it like a bullet. A body thrown hard
// through a stone on the ground breaks it on the way. Not saved: after a reload (or 40 s) it crumbles.
public class TodoStone extends Entity {
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(TodoStone.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(TodoStone.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RESTING = SynchedEntityData.defineId(TodoStone.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BULLET = SynchedEntityData.defineId(TodoStone.class, EntityDataSerializers.BOOLEAN);
    // The preview's gravity: 22 blocks/s^2 (0.055 a tick); the kicked stone (the B) only 3 (it flies straight).
    public static final double GRAVITY = 0.055;
    private static final double BULLET_GRAVITY = 0.0075;
    private static final int LIFE = 800;

    private UUID owner;
    private int life;
    // Client only: the tumble while it flies, snapping to a face when it rests.
    public float rotX, rotZ, rotXO, rotZO;
    private float spinX, spinZ;
    // Client only: how lit its cracks are (client/fx/TodoPedras): bright while it moves, an ember once it lies still.
    public float veia = 1.15f, veiaO = 1.15f;

    public TodoStone(EntityType<? extends TodoStone> type, Level level) {
        super(type, level);
        float seed = (getId() * 0.6180339f) % 1f;
        spinX = (seed - 0.5f) * 0.9f;
        spinZ = (((getId() * 0.381966f) % 1f) - 0.5f) * 0.9f;
    }

    public static TodoStone create(ServerLevel level, LivingEntity owner, Vec3 pos, float size, BlockState state) {
        TodoStone s = new TodoStone(ModEntities.TODO_STONE.get(), level);
        s.owner = owner.getUUID();
        s.entityData.set(SIZE, size);
        s.entityData.set(STATE, Block.getId(state));
        s.refreshDimensions();
        s.moveTo(pos.x, pos.y, pos.z, owner.getRandom().nextFloat() * 360f, 0);
        return s;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SIZE, 1f);
        builder.define(STATE, Block.getId(Blocks.DIRT.defaultBlockState()));
        builder.define(RESTING, false);
        builder.define(BULLET, false);
    }

    public float size() {
        return entityData.get(SIZE);
    }

    public BlockState blockState() {
        return Block.stateById(entityData.get(STATE));
    }

    public boolean resting() {
        return entityData.get(RESTING);
    }

    public boolean ownedBy(Entity e) {
        return owner != null && e != null && owner.equals(e.getUUID());
    }

    // Who its sounds are spaced by.
    private Entity thrower(ServerLevel level) {
        Entity who = owner == null ? null : level.getEntity(owner);
        return who == null ? this : who;
    }

    public UUID owner() {
        return owner;
    }

    // Launched (or kicked): off the ground and flying.
    public void launch(Vec3 velocity, boolean bullet) {
        entityData.set(RESTING, false);
        entityData.set(BULLET, bullet);
        setDeltaMovement(velocity);
        hurtMarked = true;
    }

    // Put somewhere (a swap): still, falling from there if there is nothing under it.
    public void placeAt(Vec3 pos) {
        entityData.set(BULLET, false);
        entityData.set(RESTING, false);
        setDeltaMovement(Vec3.ZERO);
        teleportTo(pos.x, pos.y, pos.z);
        hurtMarked = true;
    }

    public Vec3 center() {
        return position().add(0, size() * 0.45, 0);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        float s = Math.max(0.2f, size() * 0.9f);
        return EntityDimensions.fixed(s, s);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SIZE.equals(key)) {
            refreshDimensions();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            life++;
            if (owner == null || life > LIFE) {
                crumble();
                return;
            }
        }
        rotXO = rotX;
        rotZO = rotZ;
        veiaO = veia;
        veia += ((resting() ? .38f : 1.1f) - veia) * (resting() ? .07f : .3f);
        boolean bullet = entityData.get(BULLET);
        if (!resting()) {
            Vec3 v = getDeltaMovement().add(0, bullet ? -BULLET_GRAVITY : -GRAVITY, 0);
            double vy = v.y;
            // the gravity goes into the motion first: move() only zeroes the axes it hits, so reading the motion back
            // without this kept the launch speed for ever (Stark 27/11: "os blocos sobem infinitamente")
            setDeltaMovement(v);
            move(MoverType.SELF, v);
            Vec3 after = getDeltaMovement();
            if (horizontalCollision) {
                after = new Vec3(-v.x * 0.3, after.y, -v.z * 0.3);
                if (bullet) {
                    entityData.set(BULLET, false);
                }
            } else {
                after = new Vec3(v.x, after.y, v.z);
            }
            if (onGround() && vy < 0) {
                double hard = -vy * 20;
                if (!level().isClientSide && hard > 6) {
                    land(hard);
                }
                if (hard > 3.5) {
                    after = new Vec3(after.x * 0.5, hard * 0.3 / 20, after.z * 0.5);
                    spinX *= 0.45f;
                    spinZ *= 0.45f;
                } else {
                    after = Vec3.ZERO;
                    if (!level().isClientSide) {
                        entityData.set(RESTING, true);
                        entityData.set(BULLET, false);
                    }
                }
            }
            setDeltaMovement(after);
            if (level().isClientSide && !resting()) {
                rotX += spinX;
                rotZ += spinZ;
            }
        } else {
            setDeltaMovement(Vec3.ZERO);
            if (!level().isClientSide && level().noCollision(this, getBoundingBox().move(0, -0.06, 0))) {
                // the ground went away under it: it falls again
                entityData.set(RESTING, false);
            }
        }
        if (level().isClientSide && resting()) {
            float q = (float) (Math.PI / 2);
            rotX += (Math.round(rotX / q) * q - rotX) * 0.5f;
            rotZ += (Math.round(rotZ / q) * q - rotZ) * 0.5f;
        }
        if (!level().isClientSide && resting()) {
            smashedThrough();
        }
    }

    // A hard landing: dust of its own block and a thud.
    private void land(double hard) {
        if (level() instanceof ServerLevel level) {
            int n = (int) Math.min(18, 4 + hard * 0.6);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState()), getX(), getY() + 0.05, getZ(), n,
                    size() * 0.4, 0.05, size() * 0.4, 0.15);
            float vol = (float) Math.min(1.2, 0.2 + hard * 0.05) * Math.max(0.4f, size());
            // a dozen landing together are only noise, and louder than the punch that threw them
            if (MoveSound.paced(level, thrower(level), "todo_pedra", 2)) {
                MoveSound.loose(level, position(), ModSounds.TODO_PEDRA_CAI, 0.6f * Math.min(1, vol), 1.15f - 0.2f * Math.min(1.5f, size()));
            }
            // a big one coming down hard: a small dust shock and a little shake (the pebbles only thud)
            if (hard > 9 && size() > 0.9f) {
                GokuNet.velho(() -> SubNet.send(level, TodoNet.SHOCK, 0, position(), Vec3.ZERO, (float) Math.min(0.5, hard * 0.03), 0xD9CDB8, 0.25f));
            }
        }
    }

    // Someone thrown hard into it (the swapped target sent flying back, a Black Flash): it breaks on the way and they
    // lose some of the push.
    private void smashedThrough() {
        AABB box = getBoundingBox().inflate(0.15);
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && !ownedBy(e))) {
            Vec3 v = e.getDeltaMovement();
            if (v.length() > 0.7) {
                e.setDeltaMovement(v.x * 0.35, Math.max(v.y, 0.18), v.z * 0.35);
                e.hurtMarked = true;
                if (level() instanceof ServerLevel level) {
                    // the preview: the stone smashed on the body, hs 0.08, shake 0.9, a dust shock 0.45
                    GokuNet.velho(() -> SubNet.send(level, TodoNet.SHOCK, 0, center(), Vec3.ZERO, 0.45f, 0xD9CDB8, 0.9f));
                    GokuNet.cena(level, thrower(level) instanceof LivingEntity who ? who : e, TodoNet.STONE, 0, center(), v, size(), Block.getId(blockState()));
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(e, new ModPayloads.Hitstop(e.getId(), 2));
                }
                crumble();
                return;
            }
        }
    }

    // It breaks into dust of its own block.
    public void crumble() {
        if (isRemoved()) {
            return;
        }
        if (level() instanceof ServerLevel level) {
            Vec3 c = center();
            int n = (int) (10 + 22 * size());
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState()), c.x, c.y, c.z, n,
                    size() * 0.35, size() * 0.35, size() * 0.35, 0.2);
            if (MoveSound.paced(level, thrower(level), "todo_quebra", 1)) {
                MoveSound.loose(level, c, ModSounds.TODO_PEDRA_QUEBRA, Math.min(1, 0.5f + 0.4f * size()), 1.15f - 0.15f * Math.min(1.5f, size()));
            }
        }
        discard();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 96 * 96;
    }

    // Not kept across a reload: no owner then, and it crumbles on its first tick.
    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    // How far a living body is from a stone, for the aim helpers.
    static double hitDistance(TodoStone s, Vec3 from, Vec3 to) {
        return s.getBoundingBox().inflate(0.3).clip(from, to).map(p -> p.distanceTo(from)).orElse(Double.MAX_VALUE);
    }

    static Vec3 centerOf(Entity e) {
        return e instanceof TodoStone s ? s.center() : Combat.center((LivingEntity) e);
    }
}
