// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.nr;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// Naruto's shadow clone (Kage Bunshin): a copy of whoever made it (their skin, NarutoCloneRenderer) with 1 point of
// life. It runs at its owner's enemy and punches; any hit makes it vanish in a puff of smoke. A puppet clone (the Rendan's)
// has no mind of its own: the move moves it. Never saved.
// Stark 2026-11-29 ("ficam me seguindo ao inves de ir pra cima do meu alvo e tentar distrair ele"): the clones go for
// the owner's fight on their own (aimed at the cast, last hit by the owner with any move, who hit the owner, or the
// closest monster coming at the owner), spread round it, and a mob or boss they punch turns on them. Never the owner,
// a mate of the group, a pet or summoned ally of the owner.
public class NarutoClone extends PathfinderMob {
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(NarutoClone.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> OWNER_ID = SynchedEntityData.defineId(NarutoClone.class, EntityDataSerializers.INT);
    private int life = 400;
    private int punchCooldown;
    // Whoever the owner aimed at when the clones came out (Naruto.kageBunshin), until it is gone.
    private LivingEntity castFoe;
    // Where round the target this clone stands (radians), so three clones close in from three sides.
    private float slot = (float) (Math.random() * Math.PI * 2);
    private int bossHits;

    // Whoever each player last hit with a move of the mod (Combat.hurtBase/hurtMagic): the vanilla "last hurt mob" only
    // counts the vanilla punch, so a Rasengan left the clones without a target.
    private static final Map<UUID, Foe> LAST_FOE = new HashMap<>();

    private record Foe(UUID id, long time) {
    }

    public static void noteHit(LivingEntity attacker, LivingEntity target) {
        if (attacker instanceof Player && target != attacker && !(target instanceof NarutoClone) && !attacker.level().isClientSide) {
            LAST_FOE.put(attacker.getUUID(), new Foe(target.getUUID(), attacker.level().getGameTime()));
        }
    }

    public NarutoClone(EntityType<? extends NarutoClone> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER, Optional.empty());
        builder.define(OWNER_ID, -1);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FightGoal());
    }

    public void aimAt(LivingEntity foe) {
        castFoe = foe;
    }

    public void slot(float angle) {
        slot = angle;
    }

    public void copy(LivingEntity owner, int ticks, boolean puppet) {
        entityData.set(OWNER, Optional.of(owner.getUUID()));
        entityData.set(OWNER_ID, owner.getId());
        setCustomName(owner.getName());
        setCustomNameVisible(false);
        setYHeadRot(owner.getYHeadRot());
        yBodyRot = owner.yBodyRot;
        for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            setItemSlot(slot, owner.getItemBySlot(slot).copy());
            setDropChance(slot, 0);
        }
        life = ticks;
        if (puppet) {
            setNoAi(true);
        }
    }

    public Optional<UUID> owner() {
        return entityData.get(OWNER);
    }

    public int ownerId() {
        return entityData.get(OWNER_ID);
    }

    public LivingEntity ownerEntity() {
        if (level() instanceof ServerLevel server) {
            Entity e = owner().map(server::getEntity).orElse(null);
            return e instanceof LivingEntity living ? living : null;
        }
        return level().getEntity(ownerId()) instanceof LivingEntity living ? living : null;
    }

    // Gone in a puff of white smoke.
    public void poof() {
        if (level() instanceof ServerLevel server && !isRemoved()) {
            LivingEntity who = ownerEntity() != null ? ownerEntity() : this;
            NarutoNet.fumaca(server, who, position().add(0, 0.95, 0), 1, isNoAi() ? 0.87f : 1, 1);
            // Several go out on the same tick when a move ends: one puff is enough.
            if (MoveSound.paced(server, who, "naruto_poof", 1)) {
                MoveSound.loose(server, position(), ModSounds.NARUTO_FUMACA, 0.8f, MoveSound.vary());
            }
            discard();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isInvulnerableTo(source)) {
            return false;
        }
        Entity by = source.getEntity();
        if (by != null && owner().map(by.getUUID()::equals).orElse(false)) {
            return false;
        }
        poof();
        return true;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        LivingEntity owner = ownerEntity();
        if (punchCooldown > 0 || !(target instanceof LivingEntity living)) {
            return false;
        }
        punchCooldown = 12;
        swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        // The clone's punch counts as its owner's (their tier, their kill).
        boolean hit = Combat.hurt(owner != null ? owner : this, living, 3);
        if (hit) {
            distract(living);
            Combat.push(living, living.position().subtract(position()), 0.25, 0.1);
            if (level() instanceof ServerLevel server) {
                SubNet.send(server, SubNet.HIT, 0, Combat.center(living), Vec3.ZERO, 0.5f, 10, random.nextInt(50));
            }
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (punchCooldown > 0) {
            punchCooldown--;
        }
        LivingEntity owner = ownerEntity();
        if (--life <= 0 || owner == null || !owner.isAlive() || distanceTo(owner) > 64) {
            poof();
            return;
        }
        if (isNoAi()) {
            return;
        }
        // Fight the owner's fight. Looked over 4 times a second, not every tick (three clones, searches round the owner).
        if ((tickCount + getId()) % 5 != 0) {
            return;
        }
        LivingEntity want = pick(owner);
        LivingEntity current = getTarget();
        if (want != null) {
            if (want != current) {
                setTarget(want);
            }
        } else if (current != null && !(foe(owner, current) && current.distanceTo(owner) < 32)) {
            setTarget(null);
        }
        if (getTarget() == null && distanceTo(owner) > 4) {
            // Nothing to fight: stay close to the owner.
            getNavigation().moveTo(owner, 1.2);
        }
    }

    // Who the clone should be hitting now, or null to keep its current target (or follow the owner without one).
    private LivingEntity pick(LivingEntity owner) {
        if (owner instanceof Mob mob) {
            LivingEntity t = mob.getTarget();
            return t != null && foe(owner, t) ? t : null;
        }
        // What the owner is fighting right now wins: last hit by them (any move), then whoever hit them.
        Foe last = LAST_FOE.get(owner.getUUID());
        if (last != null && level().getGameTime() - last.time() < 200 && level() instanceof ServerLevel server
                && server.getEntity(last.id()) instanceof LivingEntity t && foe(owner, t) && t.distanceTo(owner) < 32) {
            return t;
        }
        LivingEntity hitByOwner = owner.getLastHurtMob();
        if (hitByOwner != null && owner.tickCount - owner.getLastHurtMobTimestamp() < 200 && foe(owner, hitByOwner)
                && hitByOwner.distanceTo(owner) < 32) {
            return hitByOwner;
        }
        LivingEntity hitOwner = owner.getLastHurtByMob();
        if (hitOwner != null && foe(owner, hitOwner) && hitOwner.distanceTo(owner) < 32) {
            return hitOwner;
        }
        if (castFoe != null) {
            if (foe(owner, castFoe) && castFoe.distanceTo(owner) < 40) {
                return castFoe;
            }
            castFoe = null;
        }
        LivingEntity current = getTarget();
        if (current != null && foe(owner, current) && current.distanceTo(owner) < 32) {
            return null;
        }
        // No fight yet: the closest monster near the owner (or anything already coming at them or their clones).
        Mob best = null;
        double bestD = Double.MAX_VALUE;
        for (Mob m : level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(16), m -> threat(owner, m))) {
            double d = m.distanceToSqr(owner);
            if (d < bestD) {
                bestD = d;
                best = m;
            }
        }
        return best;
    }

    // Someone the clone may punch: never the owner, another clone, a mate of the owner's group, a pet or ally they own,
    // a player in creative/spectator or a Shibuya pedestrian.
    private boolean foe(LivingEntity owner, LivingEntity t) {
        if (t == null || t == owner || t == this || !t.isAlive() || t.isRemoved() || t.level() != level()
                || t instanceof NarutoClone || !Combat.isTarget(t, owner) || !Combat.lockable(t)) {
            return false;
        }
        if (t instanceof Player p && (p.isCreative() || p.isSpectator())) {
            return false;
        }
        if (com.starkinhon.battlegroundsmod.challenge.ArenaParty.friendly(owner, t)) {
            return false;
        }
        if (t instanceof OwnableEntity pet && pet.getOwner() == owner) {
            return false;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.makima.Puppets.ownerOf(t) == owner) {
            return false;
        }
        return !com.starkinhon.battlegroundsmod.universe.NarutoActivities.isAllyOf(t, owner);
    }

    // A mob worth going for on the clones' own: coming at the owner or a clone of theirs, or a monster (never a boss or
    // book character that has not picked a fight: they are neutral until hit).
    private boolean threat(LivingEntity owner, Mob m) {
        if (!foe(owner, m)) {
            return false;
        }
        LivingEntity t = m.getTarget();
        if (t == owner || t instanceof NarutoClone c && c.owner().map(owner.getUUID()::equals).orElse(false)) {
            return true;
        }
        return m instanceof Enemy && !(m instanceof com.starkinhon.battlegroundsmod.boss.SoulBoss);
    }

    // A mob the clone punches turns on the clone (the punch counts as the owner's for kill and loot, so the vanilla
    // revenge goal would pick the owner). A boss keeps its head: one punch in three.
    private void distract(LivingEntity hit) {
        if (!(hit instanceof Mob mob) || !hit.isAlive()) {
            return;
        }
        if (mob instanceof com.starkinhon.battlegroundsmod.boss.SoulBoss && bossHits++ % 3 != 0) {
            return;
        }
        mob.setLastHurtByMob(this);
        mob.setTarget(this);
    }

    // Runs at the target and punches, each clone closing in from its own side (they no longer pile up in one line).
    private final class FightGoal extends Goal {
        private int repath;

        FightGoal() {
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            repath = 0;
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null) {
                return;
            }
            getLookControl().setLookAt(t, 30, 30);
            double gap = distanceTo(t) - t.getBbWidth() / 2;
            if (--repath <= 0) {
                repath = 5 + getRandom().nextInt(4);
                if (gap > 6) {
                    getNavigation().moveTo(t, 1.4);
                } else {
                    // Its own side of the target, drifting slowly round it so the target cannot face all three.
                    slot += 0.18f;
                    double r = t.getBbWidth() / 2 + 1.1;
                    Vec3 at = t.position().add(Math.cos(slot) * r, 0, Math.sin(slot) * r);
                    if (!getNavigation().moveTo(at.x, at.y, at.z, 1.35)) {
                        getNavigation().moveTo(t, 1.35);
                    }
                }
            }
            if ((isWithinMeleeAttackRange(t) || gap < 1.6) && hasLineOfSight(t)) {
                doHurtTarget(t);
            }
        }
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
