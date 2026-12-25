// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// One of Jinwoo's shadows in the field: the eight with a name, a soldier or a mage. It really fights: it runs at whoever its lord
// fights, hits, takes damage, and beaten it goes back to him, it never dies (Stark 2026-12-25). What it looks like is all in
// client/fx/jw/JwSombras (the preview's own bodies).
public class SombraEntity extends PathfinderMob implements OwnableEntity {
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(SombraEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LORD = SynchedEntityData.defineId(SombraEntity.class, EntityDataSerializers.INT);
    // what a soldier or a mage is doing with its arms: the move and a number that goes up with each
    private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(SombraEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RISE = SynchedEntityData.defineId(SombraEntity.class, EntityDataSerializers.INT);
    public static final int DOWN = 1, ACROSS = 2, STAB = 3, LEAP = 4, CAST = 5;

    // The eight in Sombras.NAMED's order, then the soldier and the mage.
    public enum Kind {
        IGRIS(1.0f, 3.0f, .50, .42, 5), BERU(1.1f, 3.0f, .50, .50, 5), TANK(2.2f, 3.0f, .90, .40, 5), IRON(1.6f, 3.4f, .80, .34, 5), TUSK(1.6f, 3.4f, .55, .32, 5),
        KAISEL(2.6f, 3.0f, .55, .48, 5), GREED(1.3f, 3.0f, .60, .42, 5), BELLION(1.3f, 3.6f, .80, .46, 5), SOLDADO(.6f, 1.9f, .08, .36, 1), MAGO(.6f, 1.95f, .06, .30, 1);

        public final EntityDimensions size;
        final double life, speed;
        public final int cost;

        Kind(float w, float h, double life, double speed, int cost) {
            size = EntityDimensions.scalable(w, h).withEyeHeight(h * .88f);
            this.life = life;
            this.speed = speed;
            this.cost = cost;
        }

        public String id() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        public boolean named() {
            return ordinal() < 8;
        }

        boolean flies() {
            return this == KAISEL || this == BELLION || this == BERU;
        }
    }

    private LivingEntity lord;
    private Cena scene;
    private int step, rest, big = 60, stuck, slot;
    private long busyUntil;

    public SombraEntity(EntityType<? extends SombraEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, .36).add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.KNOCKBACK_RESISTANCE, .5).add(Attributes.STEP_HEIGHT, 1.25).add(Attributes.SAFE_FALL_DISTANCE, 512);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(KIND, 0);
        builder.define(LORD, -1);
        builder.define(MOVE, 0);
        builder.define(RISE, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new Fight());
    }

    void be(Kind kind, LivingEntity lord, int rise, int slot) {
        this.lord = lord;
        this.slot = slot;
        entityData.set(KIND, kind.ordinal());
        entityData.set(LORD, lord.getId());
        entityData.set(RISE, rise);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(kind.speed);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(Mth.clamp(Tiers.health(Tiers.of(lord)) * kind.life, 12, 1024));
        if (kind.named()) {
            getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(.85);
        }
        getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).tier = Tiers.of(lord);
        setHealth(getMaxHealth());
        big = 20 + random.nextInt(60);
        refreshDimensions();
    }

    public Kind kind() {
        return Kind.values()[Mth.clamp(entityData.get(KIND), 0, Kind.values().length - 1)];
    }

    public int lordId() {
        return entityData.get(LORD);
    }

    public int move() {
        return entityData.get(MOVE);
    }

    // Ticks it takes to come out of the ground.
    public int rise() {
        return entityData.get(RISE);
    }

    public boolean rising() {
        return tickCount < rise();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (KIND.equals(key)) {
            refreshDimensions();
        }
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return kind().size;
    }

    @Override
    public UUID getOwnerUUID() {
        LivingEntity o = getOwner();
        return o == null ? null : o.getUUID();
    }

    @Override
    public LivingEntity getOwner() {
        return level().isClientSide ? level().getEntity(lordId()) instanceof LivingEntity l ? l : null : lord;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || rising() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    // Beaten: back to him.
    @Override
    public void die(DamageSource source) {
        if (level() instanceof ServerLevel && !isRemoved()) {
            Sombras.beaten(this);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (lord == null || Sombras.ownerOf(this) == null) {
            discard();
            return;
        }
        big--;
        rest--;
        if (tickCount % 5 == getId() % 5 && !busy()) {
            LivingEntity t = rising() ? null : Sombras.pick(lord, this);
            if (t != getTarget()) {
                setTarget(t);
            }
            if (!isNoAi() && distanceTo(lord) > (t == null ? 30 : 64)) {
                home();
            }
        }
    }

    // Too far: it goes through the shadow and comes out by him.
    private void home() {
        Vec3 p = Sombras.place(lord, slot, kind());
        JwNet.send((ServerLevel) level(), JwNet.GOING, getId(), position(), lord.getId(), getBbHeight());
        teleportTo(p.x, p.y, p.z);
        getNavigation().stop();
        setNoGravity(false);
    }

    boolean busy() {
        return scene != null && !scene.over() && level().getGameTime() < busyUntil || level().getGameTime() < busyUntil && !kind().named();
    }

    private void move(int m) {
        entityData.set(MOVE, (entityData.get(MOVE) >> 3) + 1 << 3 | m);
    }

    // ---------- the fight ----------

    private boolean attack(LivingEntity t, double gap) {
        Kind k = kind();
        if (!(level() instanceof ServerLevel level) || !Stun.canAttack(this) || Freeze.isFrozen(this)) {
            return false;
        }
        if (!k.named()) {
            return k == Kind.MAGO ? ball(level, t, gap) : sword(level, t, gap);
        }
        if (big <= 0 && gap < 22 && hasLineOfSight(t)) {
            String clip = k.id() + (random.nextBoolean() ? "_a1" : "_a2");
            Roteiro r = Roteiro.get(clip);
            double want = r == null ? 99 : Cena.reach(r, k.name());
            if (r != null && gap > want * .35 && gap < want + 9 && Sombras.mayStrike(lord)) {
                big = 170 + random.nextInt(120);
                Cena c = new Cena(lord, level, clip).shadow(this, k.name(), t, true);
                c.foes = c.cast(Sombras.around(lord, level, t, 9, 5), 5);
                c.damage = Jinwoo.frac(.085) * Sombras.might(lord);
                c.others = .7f;
                c.push = .8;
                c.lift = .7;
                c.stun = 25;
                // the whole attack is one sound, made over the recording
                c.sounds = false;
                play(c, r);
                MoveSound.loose(level, position(), voice(k, clip.endsWith("1") ? "a1" : "a2"));
                return true;
            }
        }
        if (rest > 0) {
            return false;
        }
        String clip = k.id() + "_b" + (step % 3 + 1);
        Roteiro r = Roteiro.get(clip);
        if (r == null || gap > Cena.reach(r, k.name()) + 1.6) {
            return false;
        }
        step++;
        Cena c = new Cena(lord, level, clip).shadow(this, k.name(), t, false);
        int main = Cena.first(r);
        c.foes = new java.util.ArrayList<>(java.util.Collections.nCopies(main + 1, null));
        c.foes.set(main, t);
        c.grip = false;
        c.others = 1;
        c.damage = Jinwoo.frac(.014) * Sombras.might(lord);
        c.blow = c.lastBlow = voice(k, "bate");
        // eight of them can be at it at once, and their lord has to be heard over them
        c.loud = .65f;
        play(c, r);
        rest = (int) (r.body * 20) + (step % 3 == 0 ? 14 : 3);
        return true;
    }

    // One of the eight's own sounds: surge, a1, a2, bate.
    static Supplier<SoundEvent> voice(Kind k, String what) {
        return () -> BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "jinwoo_" + k.id() + "_" + what));
    }

    private void play(Cena c, Roteiro r) {
        scene = c;
        busyUntil = level().getGameTime() + (long) (r.body * 20) + 1;
        setNoGravity(false);
        getNavigation().stop();
        c.start();
    }

    private void face(LivingEntity t) {
        float yaw = (float) (Mth.atan2(t.getZ() - getZ(), t.getX() - getX()) * Mth.RAD_TO_DEG) - 90;
        setYRot(yaw);
        yBodyRot = yHeadRot = yaw;
    }

    private boolean sword(ServerLevel level, LivingEntity t, double gap) {
        if (rest > 0 || gap > 1.9 || Math.abs(t.getY() - getY()) > 2.2) {
            return false;
        }
        int m = ++step % 4 == 0 ? LEAP : 1 + random.nextInt(3);
        move(m);
        face(t);
        int land = m == LEAP ? 9 : 4;
        rest = m == LEAP ? 26 : 9 + random.nextInt(4);
        busyUntil = level.getGameTime() + land + 2;
        if (m == LEAP) {
            setDeltaMovement(0, .42, 0);
        }
        LivingEntity by = lord;
        Tasks.later(land, () -> {
            if (isAlive() && t.isAlive() && distanceTo(t) < 3.6 + t.getBbWidth() / 2 && Stun.canAttack(this)) {
                if (Combat.hurtBarrage(by, t, Jinwoo.frac(m == LEAP ? .010 : .005) * Sombras.might(by))) {
                    Sombras.distract(this, t);
                    if (MoveSound.paced(level, by, "jwtropa", 2)) {
                        MoveSound.loose(level, Combat.center(t), ModSounds.JINWOO_TROPA_CORTE, m == LEAP ? .75f : .5f, MoveSound.vary());
                    }
                    if (m == LEAP) {
                        JwNet.boom(level, Combat.center(t), 2.6, .3, false, .12, 5);
                    }
                }
            }
        });
        return true;
    }

    private boolean ball(ServerLevel level, LivingEntity t, double gap) {
        if (rest > 0 || gap > 24 || !hasLineOfSight(t)) {
            return false;
        }
        boolean strong = ++step % 3 == 0;
        move(CAST);
        face(t);
        rest = 34 + random.nextInt(16);
        busyUntil = level.getGameTime() + 14;
        LivingEntity by = lord;
        if (MoveSound.paced(level, by, "jwmago", 4)) {
            MoveSound.loose(level, position(), ModSounds.JINWOO_MAGO_CARREGA, .8f, MoveSound.vary());
        }
        Tasks.later(11, () -> {
            if (!isAlive() || !t.isAlive() || Stun.real(this)) {
                return;
            }
            Vec3 a = position().add(getLookAngle().multiply(.6, 0, .6)).add(0, 1.5, 0);
            Vec3 b = Combat.center(t).add(t.getDeltaMovement().multiply(4, 0, 4)), d = b.subtract(a);
            JwNet.send(level, JwNet.BALL, getId(), a, d.x, d.y, d.z, .5, strong ? 1 : 0);
            Tasks.later(10, () -> {
                double R = strong ? 3 : 2.1;
                MoveSound.loose(level, b, ModSounds.JINWOO_MAGO_ESTOURA, strong ? 1 : .7f, strong ? .9f : MoveSound.vary());
                for (LivingEntity e : Combat.inRadius(level, b, R + .4, by)) {
                    if (Cena.ok(by).test(e) && Combat.hurtBarrage(by, e, Jinwoo.frac(strong ? .012 : .007) * Sombras.might(by))) {
                        Sombras.distract(this, e);
                    }
                }
                if (strong) {
                    Cena.crater(level, b.add(0, -.8, 0), 1.5, 1.2, 7);
                }
            });
        });
        return true;
    }

    private final class Fight extends Goal {
        private int repath;

        Fight() {
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return lord != null && !rising();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            Kind k = kind();
            if (busy()) {
                getNavigation().stop();
                return;
            }
            if (t == null || !t.isAlive()) {
                setNoGravity(false);
                Vec3 p = Sombras.place(lord, slot, k);
                double d = p.distanceTo(position());
                if (d < 1.6) {
                    getNavigation().stop();
                    float to = lord.getYRot();
                    setYRot(Mth.approachDegrees(getYRot(), to, 12));
                    yBodyRot = yHeadRot = getYRot();
                } else if (--repath <= 0) {
                    repath = 8;
                    getNavigation().moveTo(p.x, p.y, p.z, d > 10 ? 1.35 : .9);
                }
                return;
            }
            getLookControl().setLookAt(t, 40, 40);
            double gap = Math.hypot(t.getX() - getX(), t.getZ() - getZ()) - t.getBbWidth() / 2, dy = t.getY() - getY();
            if (attack(t, Math.max(gap, Math.abs(dy) > 5 ? 99 : 0))) {
                return;
            }
            if (k == Kind.MAGO && gap > 8 && gap < 16 && hasLineOfSight(t)) {
                getNavigation().stop();
                return;
            }
            // the ones with wings go up after them; the others jump
            if (k.flies() && (dy > 2.5 || !onGround() && dy > .5)) {
                getNavigation().stop();
                setNoGravity(true);
                Vec3 to = t.position().subtract(position());
                setDeltaMovement(to.normalize().scale(Math.min(.95, to.length() * .25)));
                face(t);
                return;
            }
            if (isNoGravity()) {
                setNoGravity(false);
            }
            if (dy > 2.5 && gap < 5 && onGround() && k != Kind.MAGO && random.nextInt(8) == 0) {
                Vec3 to = t.position().subtract(position());
                setDeltaMovement(to.x * .12, Math.min(1.3, .35 + dy * .13), to.z * .12);
                return;
            }
            if (--repath <= 0) {
                repath = 5 + random.nextInt(4);
                double a = slot * 2.4 + tickCount * .012, r = k == Kind.MAGO ? 10 : t.getBbWidth() / 2 + (k.named() ? 2.6 : 1.1);
                Vec3 at = gap > 7 ? t.position() : t.position().add(Math.cos(a) * r, 0, Math.sin(a) * r);
                Vec3 was = position();
                if (!getNavigation().moveTo(at.x, at.y, at.z, k.named() && gap > 8 ? 1.7 : 1.3) && !getNavigation().moveTo(t, 1.3) && ++stuck > 6) {
                    // no way there: out of the shadow of whoever it hunts
                    stuck = 0;
                    Vec3 p = SubCommon.ground((ServerLevel) level(), t.position().add(Math.cos(a) * 2.5, .5, Math.sin(a) * 2.5));
                    if (level().noCollision(SombraEntity.this, getBoundingBox().move(p.subtract(was)))) {
                        JwNet.send((ServerLevel) level(), JwNet.GOING, getId(), was, getId(), getBbHeight());
                        teleportTo(p.x, p.y, p.z);
                    }
                }
            }
        }
    }

    // ---------- not a mob like the others ----------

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

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    protected void doPush(Entity e) {
        if (!Sombras.ours(this, e)) {
            super.doPush(e);
        }
    }

    @Override
    public boolean isPushable() {
        return super.isPushable() && !rising();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.JINWOO_SOMBRA_DOR.get();
    }

    @Override
    protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        if (kind().named()) {
            super.playStepSound(pos, state);
        }
    }

    static List<Kind> kinds(int mask) {
        List<Kind> out = new java.util.ArrayList<>();
        for (int i = 0; i < 8; i++) {
            if ((mask >> i & 1) != 0) {
                out.add(Kind.values()[i]);
            }
        }
        return out;
    }
}
