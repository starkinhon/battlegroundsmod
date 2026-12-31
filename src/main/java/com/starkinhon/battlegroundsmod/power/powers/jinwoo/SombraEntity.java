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
import com.starkinhon.battlegroundsmod.combat.Sight;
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
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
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
    // held by a real stun (its own effects are only known to the server)
    private static final EntityDataAccessor<Boolean> DAZED = SynchedEntityData.defineId(SombraEntity.class, EntityDataSerializers.BOOLEAN);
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

    // A player's army is weaker than a mob's: a whole one had the life of eleven players and beat a divine soul by itself in one or two
    // minutes. As many of them as before, but a strong blow sweeps the troop (Stark 2026-12-29). The legion of the V too.
    private static final double NAMED_LIFE = .5, TROOP_LIFE = .25;
    private static final float TROOP_BLOW = .5f;

    private LivingEntity lord;
    private Cena scene;
    private int step, rest, big = 60, stuck, slot;
    private long busyUntil;
    // how long it still stands in front of its lord
    private int holds;
    // one of the legion of the domain: where it stands and which way it looks
    private Vec3 post, rank;
    private float postYaw;
    // on its way to its place behind him, or how long until it notices he left
    private boolean along;
    private int notice = 20;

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
        builder.define(DAZED, false);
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
        double part = !(lord instanceof Player) ? 1 : kind.named() ? NAMED_LIFE : TROOP_LIFE;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.max(12, Math.min(Tiers.health(Tiers.of(lord)) * kind.life, 1024) * part));
        if (kind.named()) {
            getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(.85);
        }
        getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).tier = Tiers.of(lord);
        setHealth(getMaxHealth());
        big = 20 + random.nextInt(60);
        refreshDimensions();
    }

    // One of the legion: it keeps this place (Dominio tells it when to fight).
    void guards(Vec3 at, Vec3 rank, float yRot) {
        post = at;
        this.rank = rank;
        postYaw = yRot;
    }

    // Whom it goes after now (null: nobody).
    void after(LivingEntity t) {
        if (t != getTarget()) {
            setTarget(t);
            setAggressive(t != null);
        }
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

    public boolean dazed() {
        return entityData.get(DAZED);
    }

    // For its client: the blows it has taken so far, and whether the last one came from behind.
    private int hits;
    private boolean behind;

    public int hits() {
        return hits;
    }

    public boolean behind() {
        return behind;
    }

    @Override
    public void handleDamageEvent(DamageSource source) {
        super.handleDamageEvent(source);
        hits++;
        Vec3 from = source.getSourcePosition();
        behind = from != null && from.subtract(position()).multiply(1, 0, 1).normalize().dot(Vec3.directionFromRotation(0, yBodyRot)) < -.3;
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

    // ---------- ridden: Kaisel flies, Tank runs (Stark 2026-12-25) ----------

    // where the camera of whoever rides it is (client/VimanaView), so that its fire goes to the crosshair
    public static Vec3 camera(Vec3 base, Vec3 look, Kind k) {
        Vec3 side = new Vec3(-look.z, 0, look.x);
        side = side.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : side.normalize();
        return base.add(0, height(k), 0).subtract(look.scale(back(k))).add(side.cross(look).scale(k == Kind.KAISEL ? 3.4 : 2.2));
    }

    public static double back(Kind k) {
        return k == Kind.KAISEL ? 13 : 8.5;
    }

    public static double height(Kind k) {
        return k == Kind.KAISEL ? 4.6 : 3;
    }

    public boolean mount() {
        return kind() == Kind.KAISEL || kind() == Kind.TANK;
    }

    // their bodies are wider than their boxes: the click that mounts them reaches a little further
    @Override
    public float getPickRadius() {
        return mount() ? .7f : 0;
    }

    // its seat goes up and down with it as it takes off and lands; how far into its run Tank is
    private float seat = 3.6f, pace;
    private Vec3 was;

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !mount() || rising() || isVehicle() || lordId() != player.getId() || player.isSecondaryUseActive()) {
            return super.mobInteract(player, hand);
        }
        if (!level().isClientSide) {
            if (busy() || player.isPassenger() || Stun.real(player) || Freeze.isFrozen(player)) {
                return InteractionResult.CONSUME;
            }
            after(null);
            getNavigation().stop();
            was = null;
            player.setYRot(getYRot());
            player.startRiding(this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return mount() && getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return mount() && getPassengers().isEmpty() && e.getId() == lordId();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        return new Vec3(0, seat, kind() == Kind.KAISEL ? -.7 : .75).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        super.positionRider(passenger, move);
        if (passenger instanceof LivingEntity l) {
            l.yBodyRot = yBodyRot;
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!level().isClientSide) {
            Sombras.lands(passenger);
        }
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return level().noCollision(passenger, passenger.getBoundingBox()) ? passenger.position() : position().add(0, .1, 0);
    }

    @Override
    protected void tickRidden(Player player, Vec3 input) {
        super.tickRidden(player, input);
        // it swings round after whoever rides it, not at once
        float off = Mth.wrapDegrees(player.getYRot() - getYRot()), most = kind() == Kind.KAISEL ? 7 : 10;
        setRot(getYRot() + Mth.clamp(off * .24f, -most, most), 0);
        yBodyRot = yHeadRot = getYRot();
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 input) {
        return new Vec3(player.xxa * .35, 0, player.zza > 0 ? player.zza : player.zza * .3);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return .36f * (.35f + .65f * pace);
    }

    @Override
    public void travel(Vec3 input) {
        if (!(getControllingPassenger() instanceof Player p) || !isControlledByLocalInstance()) {
            super.travel(input);
            return;
        }
        pace += ((input.z > .1 ? 1 : 0) - pace) * .07f;
        if (kind() == Kind.TANK) {
            setNoGravity(false);
            if (p.jumping && onGround()) {
                Vec3 v = getDeltaMovement();
                setDeltaMovement(v.x * 1.15, .82, v.z * 1.15);
                hasImpulse = true;
            }
            super.travel(input);
            return;
        }
        // where he looks is where it goes; looking a little down is only looking at the ground
        setNoGravity(true);
        float x = p.getXRot() * Mth.DEG_TO_RAD, yaw = getYRot() * Mth.DEG_TO_RAD;
        x = x > 0 ? Math.max(0, x - .22f) * 1.15f : x;
        double run = 1.45 * (.45 + .55 * pace) * input.z, flat = Math.cos(x) * run, side = input.x * 1.3;
        double up = (input.z > 0 ? -Math.sin(x) * run : 0) + (p.jumping ? .6 : 0);
        if (onGround() && input.z > .1) {
            up = Math.max(up, .5);
        }
        Vec3 want = new Vec3(-Math.sin(yaw) * flat + Math.cos(yaw) * side, up, Math.cos(yaw) * flat + Math.sin(yaw) * side);
        Vec3 v = getDeltaMovement();
        setDeltaMovement(v.add(want.subtract(v).scale(.12)));
        move(MoverType.SELF, getDeltaMovement());
        calculateEntityAnimation(false);
        resetFallDistance();
    }

    // The server's side of it: thrown off by a real stun, and whoever Tank runs over.
    private void ridden(Player rider) {
        rider.fallDistance = 0;
        if (Stun.real(rider) || Freeze.isFrozen(rider) || !Jinwoo.is(rider)) {
            rider.stopRiding();
            return;
        }
        if (kind() == Kind.KAISEL) {
            setNoGravity(true);
            return;
        }
        Vec3 now = position(), d = was == null ? Vec3.ZERO : now.subtract(was).multiply(1, 0, 1);
        was = now;
        if (d.length() < .3 || d.length() > 3 || tickCount % 2 != 0) {
            return;
        }
        Vec3 fw = d.normalize();
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(.7).move(fw.scale(1.4)), e -> e != rider && Sombras.foe(rider, e, 99) && Sombras.enemy(rider, e))) {
            if (Sombras.trampled(e, 14) && Combat.hurt(rider, e, Jinwoo.frac(.03) * Sombras.might(rider))) {
                Combat.push(e, fw, 1.5, .55);
                Stun.apply(e, 25);
                JwNet.boom((ServerLevel) level(), rider, Combat.center(e), 2.6, .3, 5);
                MoveSound.loose((ServerLevel) level(), Combat.center(e), voice(Kind.TANK, "bate"), 1, MoveSound.vary());
            }
        }
    }

    // The click of whoever rides Kaisel: a ball of its flame where the crosshair is.
    public boolean trigger(Player rider) {
        if (getControllingPassenger() != rider || !(level() instanceof ServerLevel level)) {
            return false;
        }
        if (kind() != Kind.KAISEL || rest > 0) {
            return true;
        }
        rest = 13;
        Vec3 look = rider.getLookAngle(), eye = camera(position(), look, Kind.KAISEL), end = eye.add(look.scale(80));
        Vec3 hit = Sight.clip(level, new ClipContext(eye.add(look.scale(back(Kind.KAISEL))), end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, rider)).getLocation();
        double best = 2.6, far = hit.distanceTo(eye) + 2;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(eye, hit).inflate(3), e -> e != rider && Sombras.foe(rider, e, 99))) {
            Vec3 c = Combat.center(e), to = c.subtract(eye);
            double along = to.dot(look), off = to.subtract(look.scale(along)).length();
            if (along > back(Kind.KAISEL) && along < far && off < best) {
                best = off;
                hit = c.add(e.getDeltaMovement().multiply(4, 0, 4));
            }
        }
        Vec3 b = hit, a = position().add(Vec3.directionFromRotation(0, getYRot()).scale(3.4)).add(0, 5.2, 0), d = b.subtract(a);
        double time = .18 + d.length() / 90;
        JwNet.send(level, JwNet.BALL, getId(), a, d.x, d.y, d.z, time, 1);
        MoveSound.loose(level, a, voice(Kind.KAISEL, "bate"), .8f, .85f);
        Tasks.later((int) Math.round(time * 20), () -> {
            MoveSound.loose(level, b, voice(Kind.TUSK, "bate"), 1, MoveSound.vary());
            for (LivingEntity e : Combat.inRadius(level, b, 3.4, rider)) {
                if (Cena.ok(rider).test(e)) {
                    Combat.hurtBarrage(rider, e, Jinwoo.frac(.022) * Sombras.might(rider));
                }
            }
            Cena.crater(level, b.add(0, -.8, 0), 1.5, 1.2, 7);
        });
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        float to = kind() == Kind.TANK ? 2.75f : onGround() ? 3.6f : 5.3f;
        seat += (to - seat) * .25f;
        if (level().isClientSide) {
            return;
        }
        if (lord == null || Sombras.ownerOf(this) == null) {
            discard();
            return;
        }
        entityData.set(DAZED, Stun.real(this));
        big--;
        rest--;
        holds--;
        if (getControllingPassenger() instanceof Player rider) {
            ridden(rider);
            return;
        }
        if (post == null && tickCount % 5 == getId() % 5 && !busy()) {
            LivingEntity t = rising() ? null : kind().named() ? Cerco.pick(lord, this) : Sombras.pick(lord, this);
            after(t);
            if (!isNoAi() && getControllingPassenger() == null && distanceTo(lord) > (t == null && Sombras.follows(lord) ? 30 : 64)) {
                home();
            }
        }
    }

    // Too far: it goes through the shadow and comes out by him.
    void home() {
        if (isVehicle()) {
            return;
        }
        Vec3 p = post == null ? Sombras.place(lord, slot, kind()) : lord.position().add(rank);
        double g = post == null ? p.y : Terreno.floor(level(), p.x, p.y, p.z);
        if (Double.isNaN(g)) {
            return;
        }
        if (post == null) {
            JwNet.send((ServerLevel) level(), JwNet.GOING, getId(), position(), lord.getId(), getBbHeight());
        } else {
            JwNet.send((ServerLevel) level(), JwNet.GOING, getId(), position(), lord.getId(), getBbHeight(), 1);
            post = new Vec3(p.x, g, p.z);
        }
        teleportTo(p.x, g, p.z);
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
                c.damage = Jinwoo.frac(.085) * Sombras.alone(lord);
                c.others = .7f;
                c.push = .8;
                c.lift = .7;
                c.stun = 25;
                // the whole attack is one sound, made over the recording
                c.sounds = false;
                play(c, r);
                Cerco.struck(lord, this, true, (int) (r.body * 20));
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
        c.damage = Jinwoo.frac(.014) * Sombras.alone(lord);
        c.blow = c.lastBlow = voice(k, "bate");
        // eight of them can be at it at once, and their lord has to be heard over them
        c.loud = .65f;
        play(c, r);
        Cerco.struck(lord, this, false, (int) (r.body * 20));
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

    // Out of the shadow and in front of its lord, facing who struck; then it hits back (Cerco.guard).
    void shield(LivingEntity by, Vec3 at) {
        ServerLevel level = (ServerLevel) level();
        JwNet.send(level, JwNet.GOING, getId(), position(), lord.getId(), getBbHeight());
        teleportTo(at.x, at.y, at.z);
        getNavigation().stop();
        setNoGravity(false);
        setDeltaMovement(Vec3.ZERO);
        face(by);
        rest = 0;
        holds = 26;
        after(by);
        JwNet.boom(level, lord, at.add(0, 1.6, 0), 2.6, .3, 5);
    }

    private void face(LivingEntity t) {
        float yaw = (float) (Mth.atan2(t.getZ() - getZ(), t.getX() - getX()) * Mth.RAD_TO_DEG) - 90;
        setYRot(yaw);
        yBodyRot = yHeadRot = yaw;
    }

    private static float troop(LivingEntity lord) {
        return lord instanceof Player ? TROOP_BLOW : 1;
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
                if (Combat.hurtBarrage(by, t, Jinwoo.frac(m == LEAP ? .010 : .005) * troop(by) * (post != null ? Dominio.might(by) * .3f : Sombras.might(by)))) {
                    Sombras.distract(this, t);
                    if (MoveSound.paced(level, by, "jwtropa", 2)) {
                        MoveSound.loose(level, Combat.center(t), post != null ? ModSounds.JINWOO_LEGIAO_CORTE : ModSounds.JINWOO_TROPA_CORTE, m == LEAP ? .75f : .5f, MoveSound.vary());
                    }
                    if (m == LEAP) {
                        JwNet.boom(level, by, Combat.center(t), 2.6, .3, 5);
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
                    if (Cena.ok(by).test(e) && Combat.hurtBarrage(by, e, Jinwoo.frac(strong ? .012 : .007) * troop(by) * Sombras.might(by))) {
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

        // Nobody to fight: it stands where it is. Told to follow, it lets him get some way off and then walks after him, no faster than
        // he goes himself (Stark 2026-12-25).
        private void calm(Kind k) {
            if (post != null && !Dominio.stands(lord)) {
                march(k);
                return;
            }
            if (post != null) {
                if (position().subtract(post).horizontalDistanceSqr() > 1) {
                    getMoveControl().setWantedPosition(post.x, post.y, post.z, Sombras.speedFor(.16) / k.speed);
                } else {
                    setYRot(Mth.approachDegrees(getYRot(), postYaw, 8));
                    yBodyRot = yHeadRot = getYRot();
                }
                return;
            }
            if (!Sombras.follows(lord)) {
                along = false;
                getNavigation().stop();
                return;
            }
            Vec3 p = Sombras.behind(lord, slot, k);
            double d = p.distanceTo(position()), far = p.distanceTo(lord.position()), off = distanceTo(lord);
            if (!along) {
                getNavigation().stop();
                if (off < far + 4) {
                    notice = 6 + random.nextInt(22);
                } else if (--notice <= 0) {
                    along = true;
                    repath = 0;
                }
                return;
            }
            if (d < 1.6 || !Sombras.walking(lord) && off < far + 1.5) {
                along = false;
                notice = 6 + random.nextInt(22);
                getNavigation().stop();
            } else if (--repath <= 0) {
                repath = 8;
                getNavigation().moveTo(p.x, p.y, p.z, 1);
            }
            getNavigation().setSpeedModifier(Sombras.speedFor(Sombras.pace(lord)) / k.speed);
        }

        // Another one's turn, or his: it walks round them with its eyes on whoever it is.
        private void round(LivingEntity t, Kind k) {
            setNoGravity(false);
            Vec3 p = Cerco.round(lord, SombraEntity.this, t);
            double d = p == null ? 0 : Math.hypot(p.x - getX(), p.z - getZ());
            if (p == null || d < 1 || !along && d < 3) {
                along = false;
                getNavigation().stop();
                setYRot(Mth.approachDegrees(getYRot(), (float) (Mth.atan2(t.getZ() - getZ(), t.getX() - getX()) * Mth.RAD_TO_DEG) - 90, 9));
                yBodyRot = yHeadRot = getYRot();
                return;
            }
            if (!along || --repath <= 0) {
                along = true;
                repath = 10 + random.nextInt(5);
                getNavigation().moveTo(p.x, p.y, p.z, 1);
            }
            getNavigation().setSpeedModifier(d > 6 ? 1.25 : Sombras.speedFor(.15) / k.speed);
        }

        // The legion with its circle gone: it stays where it is, or walks with him, each one in its place of the ranks.
        private void march(Kind k) {
            if (!Sombras.follows(lord)) {
                along = false;
                return;
            }
            Vec3 p = lord.position().add(rank);
            double d = Math.hypot(p.x - getX(), p.z - getZ());
            if (d > 40) {
                // stuck behind something: through the shadow
                if (random.nextInt(12) == 0) {
                    home();
                }
                return;
            }
            if (!along) {
                if (d < 5) {
                    notice = 4 + random.nextInt(20);
                } else if (--notice <= 0) {
                    along = true;
                }
                return;
            }
            if (d < .8 || !Sombras.walking(lord) && d < 2) {
                along = false;
                notice = 4 + random.nextInt(20);
                return;
            }
            if (horizontalCollision && onGround()) {
                getJumpControl().jump();
            }
            getMoveControl().setWantedPosition(p.x, getY(), p.z, Sombras.speedFor(Math.max(.16, Sombras.pace(lord) * (d > 7 ? 1.05 : 1))) / k.speed);
        }

        Fight() {
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return lord != null && !rising() && getControllingPassenger() == null;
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
                calm(k);
                return;
            }
            getLookControl().setLookAt(t, 40, 40);
            double gap = Math.hypot(t.getX() - getX(), t.getZ() - getZ()) - t.getBbWidth() / 2, dy = t.getY() - getY();
            if (holds > 0) {
                getNavigation().stop();
                face(t);
                if (holds < 20 && attack(t, Math.abs(dy) > 5 ? 99 : gap)) {
                    holds = 0;
                }
                return;
            }
            if (k.named() && Cerco.waits(lord, SombraEntity.this)) {
                round(t, k);
                return;
            }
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
            if (post != null) {
                // on open ground, straight at them, round whoever it is
                double a = getId() * 2.4;
                Vec3 at = gap > 4 ? t.position() : t.position().add(Math.cos(a) * 1.2, 0, Math.sin(a) * 1.2);
                getMoveControl().setWantedPosition(at.x, at.y, at.z, 1.35);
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
    protected void pushEntities() {
        // hundreds of them side by side don't need to shove each other
        if (post == null || getTarget() != null && tickCount % 4 == 0) {
            super.pushEntities();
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
