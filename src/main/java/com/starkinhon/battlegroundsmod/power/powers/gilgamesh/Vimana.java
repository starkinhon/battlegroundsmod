// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Sight;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.DomainSpace;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineDomain;

import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

// B, Vimana: the ship of gold and emerald (preview v16, src/75nave.js; Stark 2026-12-23: "o sistema de voar e dar tiro eu
// gostei", "faz a vimana ser possivel destruir aonde ela bate"). It follows the rider's look, W and S speed it up and slow it
// down, the click opens the eight portals under the wings and shoots, B again throws the ship at the aim and he jumps off,
// Shift gets off and the ship goes back to the Treasury. It is a body of its own: what people built that it touches flies
// off and costs it speed and life, the ground scrapes and slams it, whoever is in the way is run over, what is left without
// support falls down. 100 of life: at 0 it falls and explodes. The server flies it; client/fx/gg/GgShip draws it.
public final class Vimana extends Entity {
    public static final int FLYING = 0, THROWN = 1, MELTING = 2;
    public static final int MELT = 26;
    // how high over the floor of an expansion it flies at most, and what each of the Santuário's Clivar cuts takes from it
    private static final double CEILING = 24, CARVE = 10;
    // its body in its own space (x the side, z the bow): the hull, and the wings with their rise
    private static final AABB[] BODY = {new AABB(-1.9, -1.5, -4.4, 1.9, 2.8, 5.8), new AABB(-5, -1.1, -3.6, 5, 2.6, 1.4)};
    private static final int COOLDOWN = 900, MOUNT = 12;
    private static final double RATE = 14, SHOT_SPEED = 95;
    // how much of its life a whole life of damage on the rider takes, and what still reaches the rider
    private static final float TOUGH = 160, THROUGH = .35f;
    private static final EntityDataAccessor<Float> HP = SynchedEntityData.defineId(Vimana.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Vimana.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LOST = SynchedEntityData.defineId(Vimana.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FIRE = SynchedEntityData.defineId(Vimana.class, EntityDataSerializers.BOOLEAN);
    // yaw (0 = +z, toward +x), pitch (up is more), bank, in radians
    private static final EntityDataAccessor<Vector3f> TURN = SynchedEntityData.defineId(Vimana.class, EntityDataSerializers.VECTOR3);
    // who jumped off it: the next fall does nothing (entity id, until when)
    private static final Map<Integer, Long> SAFE = new HashMap<>();

    // the eight portals under the wings, in the ship's space (4 a side)
    public static Vec3 mount(int i) {
        int k = i % 4;
        double[] x = {2.5, 3.8, 5.1, 6.4};
        return new Vec3((i < 4 ? -1 : 1) * x[k], -1 + k * .16, 1 - k * .5);
    }

    private LivingEntity owner;
    private float yaw, pit, bank, turnX;
    private double sp = 22, shots;
    private Vec3 knock = Vec3.ZERO, target;
    private final Vec3[] spring = {Vec3.ZERO, Vec3.ZERO};
    private int age, mounted = -1, thrownAt, melt, holding, ram, slam, broke, sinceShown;
    private boolean lost, gone;
    // The floor of the expansion it was called in (DomainSpace: up there there is no block under it), NaN out in the world.
    private double home = Double.NaN;
    private final int[] busy = new int[8];
    private final Map<Integer, Integer> hitAt = new HashMap<>();
    private Map<Integer, Float> volley = new HashMap<>();
    // the client's smoothing
    private Vec3 to;
    private int steps;
    private final Vector3f turn = new Vector3f(), turnOld = new Vector3f();
    private boolean seen;

    public Vimana(EntityType<? extends Vimana> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(HP, 100f).define(STATE, FLYING).define(LOST, 0).define(FIRE, false).define(TURN, new Vector3f());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    // ---------- what the client reads ----------

    public float hp() {
        return entityData.get(HP);
    }

    public int state() {
        return entityData.get(STATE);
    }

    public int lostFeathers() {
        return entityData.get(LOST);
    }

    public boolean firing() {
        return entityData.get(FIRE);
    }

    public Vector3f turn(float partial) {
        return new Vector3f(turnOld.x + Mth.wrapDegrees((turn.x - turnOld.x) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * partial, Mth.lerp(partial, turnOld.y, turn.y),
                turnOld.z + (turn.z - turnOld.z) * partial);
    }

    public static Quaternionf rotation(Vector3f t) {
        return new Quaternionf().rotationYXZ(t.x, -t.y, t.z);
    }

    private static Vec3 rotate(Quaternionf q, Vec3 v) {
        Vector3f o = q.transform(new Vector3f((float) v.x, (float) v.y, (float) v.z));
        return new Vec3(o.x, o.y, o.z);
    }

    // The camera of whoever flies it: behind and above, looking where they look (the server aims from the same place).
    public static Vec3 camera(Vec3 ship, Vec3 look, double back) {
        Vec3 side = new Vec3(-look.z, 0, look.x);
        side = side.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : side.normalize();
        return ship.add(0, 2.2, 0).subtract(look.scale(back)).add(side.cross(look).scale(4.2));
    }

    public static final double BACK = 14;

    // ---------- the move ----------

    static boolean use(LivingEntity caster, ServerLevel level) {
        if (caster.getVehicle() instanceof Vimana ship) {
            if (ship.owner != caster || ship.mounted < 0 || ship.age - ship.mounted < 10) {
                return false;
            }
            ship.toss(level, false);
            return true;
        }
        if (caster.isPassenger() || SubCommon.hasState(caster, "gg_vimana")) {
            return false;
        }
        Vec3 fw = Combat.flatLook(caster), o = caster.position().add(fw.scale(-5)).add(0, 4.6, 0);
        // it needs open sky over him
        if (roofed(level, caster.position())) {
            return Gilgamesh.no(caster, "sem_espaco");
        }
        SubCommon.setState(caster, "gg_vimana", 40);
        SubCommon.busy(caster, 28);
        SubCommon.pose(caster, "gilgamesh.vimana");
        int g = Arsenal.gateId();
        GgNet.send(level, GgNet.GATES, caster.getId(), o, Arsenal.gate(g, o, o, fw, 7.2, .1, .45));
        GgNet.send(level, GgNet.CLOSE, caster.getId(), o, g, 1.7, .7);
        // the ship coming out at 12 ticks is in it; its engine is the client's (GgShip)
        Gilgamesh.sound(level, o, ModSounds.GILGAMESH_B_CHAMADA, 1);
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vimana[] ship = {null};
        Tasks.add(age -> {
            if (guard.broken() || !caster.isAlive()) {
                if (ship[0] != null) {
                    ship[0].meltAway();
                } else {
                    GgNet.send(level, GgNet.CANCEL, caster.getId(), o);
                }
                return true;
            }
            if (age == 12) {
                Vimana v = new Vimana(ModEntities.VIMANA.get(), level);
                v.owner = caster;
                v.home = DomainSpace.floorY(caster);
                v.yaw = (float) Math.atan2(fw.x, fw.z);
                v.turn.set(v.yaw, 0, 0);
                v.entityData.set(TURN, new Vector3f(v.turn));
                Vec3 p = o.add(fw.scale(-7));
                v.setPos(p.x, p.y, p.z);
                level.addFreshEntity(v);
                ship[0] = v;
            }
            if (age == 12 + MOUNT - 7) {
                // he jumps to the throne as it passes over him
                if (caster instanceof ServerPlayer player) {
                    Combat.launchSelf(player, fw.scale(.25).add(0, .95, 0));
                } else {
                    caster.setDeltaMovement(fw.x * .25, .95, fw.z * .25);
                }
            }
            if (age >= 12 + MOUNT) {
                if (ship[0].isRemoved() || !caster.startRiding(ship[0], true)) {
                    ship[0].meltAway();
                    return true;
                }
                ship[0].mounted = ship[0].age;
                SubCommon.clearState(caster, "gg_vimana");
                return true;
            }
            return false;
        });
        return true;
    }

    private static boolean roofed(ServerLevel level, Vec3 p) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int y = 2; y < 12; y++) {
            at.set(Mth.floor(p.x), Mth.floor(p.y) + y, Mth.floor(p.z));
            BlockState s = level.getBlockState(at);
            if (!s.getCollisionShape(level, at).isEmpty() && (Gilgamesh.natural(s) || !BlockRules.canBreak(level))) {
                return true;
            }
        }
        return false;
    }

    // The click of whoever flies it (ModPayloads.Punch): the portals keep shooting for a moment after each one.
    public boolean trigger(LivingEntity rider) {
        if (rider != owner || state() != FLYING) {
            return false;
        }
        holding = 8;
        return true;
    }

    // ---------- each tick ----------

    @Override
    public void tick() {
        super.tick();
        age++;
        if (level().isClientSide()) {
            clientTick();
            return;
        }
        ServerLevel level = (ServerLevel) level();
        turnOld.set(turn);
        if (gone) {
            return;
        }
        if (!Double.isNaN(home) && state() != MELTING && (owner == null || !DomainSpace.inside(owner))) {
            // the expansion it was called in is over: nothing stays flying up there
            meltAway();
            return;
        }
        if (state() == MELTING) {
            Vec3 p = position().add(forward().scale(sp * .05));
            setPos(p.x, p.y, p.z);
            sp *= .94;
            if (++melt > MELT) {
                end();
            }
            return;
        }
        if (mounted < 0) {
            // out of the portal, over him
            Vec3 p = position().add(forward().scale(sp * .05));
            setPos(p.x, p.y, p.z);
            if (age > 60) {
                meltAway();
            }
            return;
        }
        if (state() == FLYING && (owner == null || !owner.isAlive() || owner.getVehicle() != this)) {
            if (owner != null && !owner.isAlive()) {
                toss(level, true);
            } else {
                if (owner != null) {
                    safe(owner);
                }
                meltAway();
                return;
            }
        }
        fly(level);
    }

    private Vec3 forward() {
        return new Vec3(Math.sin(yaw) * Math.cos(pit), Math.sin(pit), Math.cos(yaw) * Math.cos(pit));
    }

    private void fly(ServerLevel level) {
        double dt = .05;
        Vec3 pos = position(), fd = forward();
        if (state() == FLYING) {
            float wantYaw, look;
            float gas = 0;
            if (owner instanceof Mob mob) {
                LivingEntity t = mob.getTarget();
                if (t == null || !t.isAlive() || age > 400) {
                    toss(level, false);
                    return;
                }
                Vec3 d = t.position().subtract(pos);
                double far = d.horizontalDistance();
                // passes over the target shooting, goes on and comes back
                wantYaw = far > 9 && (far > 34 || d.normalize().dot(fd) > .2) ? (float) Math.atan2(d.x, d.z) : yaw;
                look = pos.y - t.getY() > 14 ? -.3f : pos.y - t.getY() < 8 ? .3f : 0;
                if (far < 40 && d.normalize().dot(fd) > .1) {
                    holding = 3;
                }
                if (age - mounted > 220 && far < 34 && d.normalize().dot(fd) > .4) {
                    toss(level, false);
                    return;
                }
            } else {
                wantYaw = -owner.getYRot() * Mth.DEG_TO_RAD;
                look = -owner.getXRot() * Mth.DEG_TO_RAD;
                gas = owner.zza;
            }
            float off = Mth.wrapDegrees((wantYaw - yaw) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
            turnX += (Mth.clamp(-off / .6f, -1, 1) - turnX) * Math.min(1, dt * 5);
            yaw -= turnX * 1.35 * dt;
            // looking a little down is aiming; looking well down is a dive
            float down = -look, dive = Mth.clamp((down - .5f) / .35f, 0, 1);
            double want = look > 0 ? Math.min(.9, look * .85) : -Mth.lerp(dive, down * .3f, Math.min(1.05f, down));
            double ground = floor(level, pos.x, pos.y + 1, pos.z, 12);
            if (dive < .2 && pos.y < ground + 6) {
                want = Math.max(want, (ground + 6 - pos.y) * .09);
            }
            // (an expansion's space is above the build height: there the ceiling goes by its own floor)
            if (pos.y > (Double.isNaN(home) ? level.getMaxBuildHeight() + 24 : home + CEILING)) {
                want = Math.min(want, -.12);
            }
            pit += (want - pit) * Math.min(1, dt * 3);
            bank += (turnX * .62f - bank) * Math.min(1, dt * 3.4);
            double run = (gas > .1f ? 36 : gas < -.1f ? 9 : 20) - fd.y * 14;
            sp += (run - sp) * Math.min(1, dt * 1.5);
        } else {
            // thrown: straight at the target, faster and faster, rolling; past it or with nobody left, it falls
            sp += (46 - sp) * Math.min(1, dt * 2.2);
            Vec3 q = target.subtract(pos);
            if (lost || q.dot(fd) < 1) {
                q = new Vec3(fd.x, fd.y - 1.2 * dt * 20, fd.z);
            }
            q = q.normalize();
            float r = (float) Math.min(1, dt * 7);
            yaw += Mth.wrapDegrees(((float) Math.atan2(q.x, q.z) - yaw) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * r;
            pit += (Math.asin(Mth.clamp(q.y, -1, 1)) - pit) * r;
            bank += dt * (lost ? 9 : 3.2);
        }
        // the shudder of a hit: a spring that comes back by itself
        spring[1] = spring[1].add(spring[0].scale(-60 * dt)).scale(Math.exp(-5 * dt));
        spring[0] = spring[0].add(spring[1].scale(dt));
        knock = knock.scale(Math.exp(-2.6 * dt));
        fd = forward();
        Vec3 was = pos;
        pos = pos.add(fd.scale(sp * dt)).add(knock.scale(dt));
        if (!Double.isNaN(home) && state() == FLYING) {
            // the Santuário's barrier holds the ship like it holds whoever is in it: it slides along the inside
            Vec3 in = ShrineDomain.within(owner, pos, 6);
            if (in != pos) {
                pos = in;
                sp = Math.max(6, sp * .9);
            }
        }
        // (where nothing ticks it would hang there for ever, with him on it)
        if (!level.isPositionEntityTicking(BlockPos.containing(pos))) {
            meltAway();
            return;
        }
        if (BlockRules.canBreak(level)) {
            smash(level, pos, fd);
        }
        people(level, pos, fd);
        pos = ground(level, was, pos, fd);
        if (gone) {
            return;
        }
        if (state() == THROWN && (broke > 230 || age - thrownAt > 80)) {
            explode(level, pos);
            return;
        }
        setPos(pos.x, pos.y, pos.z);
        turn.set(yaw + (float) spring[0].y, pit - (float) spring[0].x, bank + (float) spring[0].z);
        entityData.set(TURN, new Vector3f(turn));
        if (state() == FLYING) {
            shoot(level);
            if (++sinceShown >= 20) {
                show();
            }
        }
    }

    private void show() {
        sinceShown = 0;
        if (owner instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.gilgamesh.vimana_vida", Mth.ceil(hp())), true);
        }
    }

    private void damage(ServerLevel level, double d) {
        if (state() == MELTING || gone || d <= 0) {
            return;
        }
        float hp = Math.max(0, hp() - (float) d);
        entityData.set(HP, hp);
        // a feather comes off every 14 points
        int mask = lostFeathers(), off = Integer.bitCount(mask), want = (int) ((100 - hp) / 14);
        if (off < want && 12 - off > 4) {
            int i;
            do {
                i = SubCommon.RANDOM.nextInt(12);
            } while ((mask >> i & 1) != 0);
            entityData.set(LOST, mask | 1 << i);
            Vec3 v = forward().scale(sp);
            GgNet.send(level, GgNet.FEATHER, getId(), position(), i, v.x, v.y, v.z);
        }
        if (hp <= 0 && state() == FLYING) {
            toss(level, true);
        }
    }

    private void kick(double side, double k) {
        spring[1] = spring[1].add(Gilgamesh.rr(.2, .5) * k, -side * k * .5, side * k);
    }

    // ---------- what it hits ----------

    // Everything built that the hull and the wings touch flies off the way it was going; each block costs speed and life.
    private void smash(ServerLevel level, Vec3 pos, Vec3 fd) {
        Vec3 rt = new Vec3(fd.z, 0, -fd.x).normalize(), up = fd.cross(rt).normalize(), c = pos.add(fd);
        int n = 0;
        double sd = 0;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int bx = Mth.floor(c.x - 7); bx <= c.x + 7; bx++) {
            for (int bz = Mth.floor(c.z - 7); bz <= c.z + 7; bz++) {
                for (int by = Mth.floor(c.y - 6); by <= c.y + 6; by++) {
                    double x = bx + .5 - pos.x, y = by + .5 - pos.y, z = bz + .5 - pos.z;
                    double f = x * fd.x + y * fd.y + z * fd.z, s = x * rt.x + z * rt.z, u = x * up.x + y * up.y + z * up.z, a = Math.abs(s);
                    boolean hull = f > -4.4 && f < 5.8 && a < 1.9 && u > -1.5 && u < 2.8, wing = f > -3.6 && f < 1.4 && a < 5 && Math.abs(u - a * .3) < 1.1;
                    if (!hull && !wing) {
                        continue;
                    }
                    BlockState st = level.getBlockState(at.set(bx, by, bz));
                    if (st.isAir() || Gilgamesh.natural(st) || !Gilgamesh.breaks(level, at, st)) {
                        continue;
                    }
                    if (!st.getCollisionShape(level, at).isEmpty()) {
                        n++;
                        sd += Math.signum(s) * (wing ? 1.4 : .4);
                    }
                    double q = sp * Gilgamesh.rr(.45, 1.05);
                    Gilgamesh.throwBlock(level, at, st, new Vec3(fd.x * q + rt.x * s * 2.4 + Gilgamesh.rr(-3, 3), fd.y * q * .5 + Gilgamesh.rr(2, 9),
                            fd.z * q + rt.z * s * 2.4 + Gilgamesh.rr(-3, 3)), n > 60 ? .3 : .75);
                }
            }
        }
        if (n == 0) {
            return;
        }
        boolean thrown = state() == THROWN;
        sp = Math.max(thrown ? 12 : 6, sp * Math.max(.7, 1 - n * (thrown ? .0022 : .005)));
        broke += n;
        damage(level, n * .10);
        if (age < ram) {
            return;
        }
        ram = age + 6;
        double q = Mth.clamp(sp / 34, .3, 1.3);
        damage(level, 3 * q);
        kick(Mth.clamp(-sd / n, -1, 1), 2.4 * q);
        Vec3 p = pos.add(fd.scale(4));
        GgNet.flash(level, p, 2, 0xFFE2A0, .2, .8 + 1.1 * q);
        GgNet.blast(level, p, 1.8 + 1.6 * q, GgNet.LUZ, GgNet.OURO, true, .8);
        GgNet.dust(level, p, GgNet.BALL, 14, GgNet.LIGHT, 9, 2.4, 1.5, .5, 0, .4);
        if (owner != null) {
            Gilgamesh.hitstop(owner, 1);
        }
        Gilgamesh.loose(level, p, ModSounds.GILGAMESH_B_BATIDA, (float) Math.min(1, .55 + .4 * q), Gilgamesh.about(1));
        Tasks.later(2, () -> collapse(level, pos, 13, fd));
        Tasks.later(10, () -> collapse(level, pos.add(fd.scale(6)), 13, fd));
    }

    private void people(ServerLevel level, Vec3 pos, Vec3 fd) {
        Vec3 rt = new Vec3(fd.z, 0, -fd.x).normalize(), up = fd.cross(rt).normalize();
        for (LivingEntity t : Combat.inRadius(level, pos, 7.5, owner)) {
            if (t.getVehicle() == this || hitAt.getOrDefault(t.getId(), -99) > age - 14) {
                continue;
            }
            Vec3 q = Combat.center(t).subtract(pos);
            double f = q.dot(fd), u = q.dot(up), s = q.dot(rt), w = t.getBbWidth() / 2;
            if (f < -4 - w || f > 6 + w || Math.abs(u) > 2 + t.getBbHeight() / 2 || Math.abs(s) > (f < 1.5 ? 4.6 : 1.9) + w) {
                continue;
            }
            hitAt.put(t.getId(), age);
            Vec3 c = Combat.center(t);
            Gilgamesh.hitFx(level, c, true);
            Gilgamesh.hitstop(t, 2);
            GgNet.blast(level, c, 1.4, GgNet.LUZ, GgNet.OURO, true, .6);
            if (Combat.hurt(owner, t, Gilgamesh.frac(.07 * Mth.clamp(sp / 30, .4, 1.4)))) {
                Combat.push(t, fd.scale(sp).add(rt.scale(s * 3)), Math.min(2.6, sp * .06), .55);
            }
            Gilgamesh.loose(level, c, ModSounds.GILGAMESH_B_ATROPELA, 1, Gilgamesh.about(1));
            damage(level, 1);
        }
    }

    // The top of the ground under a point: what is natural holds, what was built doesn't (unless nothing can be broken here).
    private double floor(ServerLevel level, double x, double y, double z, int down) {
        boolean soft = BlockRules.canBreak(level);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int i = 0; i <= down; i++) {
            at.set(Mth.floor(x), Mth.floor(y) - i, Mth.floor(z));
            BlockState s = level.getBlockState(at);
            if (s.isAir() || soft && !Gilgamesh.natural(s) && Gilgamesh.breaks(level, at, s) || s.getCollisionShape(level, at).isEmpty() && s.getFluidState().isEmpty()) {
                continue;
            }
            return at.getY() + 1;
        }
        return !Double.isNaN(home) && home >= y - down ? home : -1e9;
    }

    // The ground: a scrape when it comes along it, a slam when it comes down on it, a wall when it comes at a cliff.
    private Vec3 ground(ServerLevel level, Vec3 was, Vec3 pos, Vec3 fd) {
        double gap = 1e9;
        boolean wall = false;
        for (double f : new double[] {3.2, 0, -3}) {
            double y = pos.y + fd.y * f - .95, g = floor(level, pos.x + fd.x * f, y + 3, pos.z + fd.z * f, 6);
            gap = Math.min(gap, y - g);
            wall |= y - g < -2;
        }
        if (gap >= 0) {
            return pos;
        }
        if (state() == THROWN) {
            explode(level, wall ? was : pos);
            return pos;
        }
        double vn = wall ? sp : Math.max(0, -(fd.y * sp + knock.y));
        Vec3 out = wall ? was : pos.add(0, -gap, 0);
        if (vn > 6 && age > slam) {
            slam = age + 7;
            double k = Mth.clamp(vn / 24, .25, 1);
            Vec3 c = out.add(fd.scale(2.5)), at = wall ? c : new Vec3(c.x, floor(level, c.x, c.y + 3, c.z, 8), c.z);
            if (at.y < -1e8) {
                at = c;
            }
            Gilgamesh.hitFx(level, at, k > .4);
            GgNet.blast(level, at, 2.4 + 2.6 * k, GgNet.LUZ, GgNet.OURO, wall, 1);
            RuinNet.quake(level, at, (float) (.3 + .5 * k), false, 0);
            Arsenal.crater(level, at.x, at.z, at.y, 3 + 5.5 * k, 1.4 + 2.4 * k, 3, 13 + 9 * k, .4, 14, 0);
            Gilgamesh.loose(level, at, ModSounds.GILGAMESH_B_BATIDA, (float) (.6 + .4 * k), Gilgamesh.about(.9f));
            knock = wall ? fd.scale(-vn * .75).add(0, 7, 0) : new Vec3(knock.x, vn * .75 + 4, knock.z);
            pit = .22f;
            sp *= 1 - (wall ? .75 : .4) * k;
            kick(SubCommon.RANDOM.nextBoolean() ? -1 : 1, 2.6 * k);
            damage(level, vn * 1.15);
        } else {
            pit = Math.max(pit, wall ? .3f : .02f);
            sp *= Math.exp(-.55 * .05);
            damage(level, .05 * sp * .32);
            if (age % 2 == 0) {
                Arsenal.crater(level, out.x, out.z, out.y - .95, 2.1, 1.3, 1, sp * .5, .3, 10, 0);
                GgNet.dust(level, out.add(0, -.6, 0), GgNet.BALL, 4, GgNet.EARTH, 4, 1.6, 1.4, .5, 0, .4);
                GgNet.dust(level, out.add(0, -.8, 0), GgNet.SPRAY, 4, GgNet.GOLD_WHITE, 6, .18, .5, 1, .8, -9);
                GgNet.flash(level, out.add(0, -.9, 0), .8, 0xFFE2A0, .12, .55);
            }
            if (Gilgamesh.paced(level, this, "raspa", 6)) {
                Gilgamesh.loose(level, out, ModSounds.GILGAMESH_B_RASPA, .8f, Gilgamesh.about(1));
            }
        }
        return out;
    }

    // What was left without support falls: finds what still holds on to the ground (or to what is outside the search) and
    // drops the rest, from the bottom up.
    static void collapse(ServerLevel level, Vec3 p, int R, Vec3 d) {
        if (!BlockRules.canBreak(level)) {
            return;
        }
        int x0 = Mth.floor(p.x) - R, z0 = Mth.floor(p.z) - R, y0 = Math.max(level.getMinBuildHeight(), Mth.floor(p.y) - 14), w = R * 2 + 1;
        int h = Math.min(level.getMaxBuildHeight(), Mth.floor(p.y) + 34) - y0;
        if (h <= 2) {
            return;
        }
        // 0 nothing, 1 built, 2 built and held, 3 the ground
        byte[] kind = new byte[w * w * h];
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        IntArrayFIFOQueue open = new IntArrayFIFOQueue();
        for (int x = 0; x < w; x++) {
            for (int z = 0; z < w; z++) {
                if (!level.hasChunk(x0 + x >> 4, z0 + z >> 4)) {
                    return;
                }
                LevelChunk chunk = level.getChunk(x0 + x >> 4, z0 + z >> 4);
                for (int y = 0; y < h; y++) {
                    if (chunk.getSection(chunk.getSectionIndex(y0 + y)).hasOnlyAir()) {
                        y += 15 - (y0 + y & 15);
                        continue;
                    }
                    BlockState s = level.getBlockState(at.set(x0 + x, y0 + y, z0 + z));
                    if (s.isAir() || s.getCollisionShape(level, at).isEmpty()) {
                        continue;
                    }
                    int i = (y * w + z) * w + x;
                    boolean hard = Gilgamesh.natural(s) || !Gilgamesh.breaks(level, at, s);
                    kind[i] = (byte) (hard ? 3 : 1);
                    if (hard || x == 0 || z == 0 || x == w - 1 || z == w - 1 || y == 0 || y == h - 1) {
                        kind[i] = (byte) (hard ? 3 : 2);
                        open.enqueue(i);
                    }
                }
            }
        }
        while (!open.isEmpty()) {
            int i = open.dequeueInt(), x = i % w, z = i / w % w, y = i / w / w;
            for (Direction q : Direction.values()) {
                int a = x + q.getStepX(), b = y + q.getStepY(), c = z + q.getStepZ();
                if (a < 0 || b < 0 || c < 0 || a >= w || b >= h || c >= w) {
                    continue;
                }
                int j = (b * w + c) * w + a;
                if (kind[j] == 1) {
                    kind[j] = 2;
                    open.enqueue(j);
                }
            }
        }
        List<BlockPos> fall = new ArrayList<>();
        for (int i = 0; i < kind.length; i++) {
            if (kind[i] == 1) {
                fall.add(new BlockPos(x0 + i % w, y0 + i / w / w, z0 + i / w % w));
            }
        }
        if (fall.isEmpty()) {
            return;
        }
        int n = fall.size();
        double share = Math.min(.8, 160.0 / n);
        int each = Math.max(60, n / 10);
        Tasks.add(age -> {
            for (int i = age * each; i < Math.min(n, (age + 1) * each); i++) {
                BlockPos b = fall.get(i);
                BlockState s = level.getBlockState(b);
                if (s.isAir() || !Gilgamesh.breaks(level, b, s)) {
                    continue;
                }
                double q = Mth.clamp((b.getY() - p.y) * .35, 0, 6);
                Gilgamesh.throwBlock(level, b, s, new Vec3(d.x * q + Gilgamesh.rr(-1, 1), Gilgamesh.rr(-1, .6), d.z * q + Gilgamesh.rr(-1, 1)), share);
            }
            return (age + 1) * each >= n;
        });
        if (n > 25) {
            Vec3 g = new Vec3(p.x, y0 + 14, p.z);
            RuinNet.tremor(level, g, (float) Math.min(1, .3 + n / 400.0), 20, 30);
            GgNet.dust(level, g, GgNet.RING, Math.min(26, n / 8), GgNet.LIGHT, 5, 3, 2.2, .5, 5, .4);
            GgNet.dust(level, g, GgNet.BALL, Math.min(16, n / 12), GgNet.EARTH, 5, 3.4, 2.4, .5, 0, .4);
            if (Gilgamesh.paced(level, null, "desaba", 30)) {
                Gilgamesh.loose(level, g, ModSounds.GILGAMESH_B_DESABA, (float) Math.min(1, .5 + n / 300.0), Gilgamesh.about(1));
            }
        }
    }

    // ---------- the shots ----------

    private Vec3 aim(ServerLevel level) {
        if (owner instanceof Mob mob && mob.getTarget() != null) {
            return mob.getTarget().position();
        }
        Vec3 look = owner.getLookAngle(), from = camera(position(), look, BACK).add(look.scale(BACK + 3)), end = from.add(look.scale(110));
        Vec3 at = Sight.clip(level, new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this)).getLocation();
        // inside a building what it sees is right at the bow: straight on, not up at the ceiling
        return at.subtract(position()).dot(look) < 12 ? end : at;
    }

    private void shoot(ServerLevel level) {
        boolean on = holding > 0;
        entityData.set(FIRE, on);
        if (!on) {
            shots = 0;
            return;
        }
        holding--;
        if (age % 20 == 0) {
            // a second of shots takes at most this from one body
            volley = new HashMap<>();
        }
        shots += RATE / 20;
        Quaternionf q = rotation(turn);
        Vec3 origin = position();
        for (; shots >= 1; shots--) {
            int free = -1;
            for (int tries = 0; tries < 12 && free < 0; tries++) {
                int i = SubCommon.RANDOM.nextInt(8);
                free = busy[i] <= age ? i : -1;
            }
            if (free < 0) {
                continue;
            }
            int m = free;
            busy[m] = age + 9;
            Vec3 at = origin.add(rotate(q, mount(m))), aim = aim(level);
            Arsenal.Arm a = new Arsenal.Arm(m, SubCommon.RANDOM.nextInt(20), at, aim.subtract(at));
            a.emerge = .2;
            a.speed = SHOT_SPEED;
            a.big = 1.25;
            a.damage = Gilgamesh.frac(.016);
            a.volley = volley;
            a.most = Gilgamesh.frac(.07);
            Arsenal.show(level, getId(), origin, List.of(a));
            Tasks.later(5, () -> {
                if (isRemoved() || state() == MELTING || owner == null) {
                    return;
                }
                a.p = position().add(rotate(rotation(turn), mount(m)));
                Vec3 to = (state() == FLYING ? aim(level) : aim).add(Gilgamesh.rr(-3.2, 3.2), 0, Gilgamesh.rr(-3.2, 3.2));
                Arsenal.fire(level, owner, getId(), position(), List.of(a), List.of(to));
                Gilgamesh.shotSound(level, a.p, .7f);
            });
        }
    }

    // ---------- against Sukuna ----------

    // The Santuário's cuts on the ship of someone caught in it, each time Clivar snaps (ShrineDomain.inside): the hull itself
    // is cut, whatever the cuts on the rider already cost it. About three seconds of them bring it down.
    public static void carved(LivingEntity rider) {
        if (rider.getVehicle() instanceof Vimana ship && ship.state() == FLYING && !ship.gone && ship.level() instanceof ServerLevel level) {
            Vec3 at = ship.position().add(rotate(rotation(ship.turn), new Vec3(Gilgamesh.rr(-4, 4), Gilgamesh.rr(-.3, 1), Gilgamesh.rr(-3, 4))));
            GgNet.flash(level, at, 1.2, 0xFF4A30, .15, .8);
            GgNet.dust(level, at, GgNet.SPRAY, 10, GgNet.GOLD_WHITE, 9, .22, .7, .95, 1, -9);
            ship.kick(SubCommon.RANDOM.nextBoolean() ? -1 : 1, 1.2);
            ship.damage(level, CARVE);
        }
    }

    // Brought down whatever life it had, whoever flies it thrown off: nobody left to fly it (paralyzed by an expansion, or
    // taken up into its space, where the ship doesn't go), or a blow no ship takes (the Fuga's arrow on the hull).
    public static void bringDown(LivingEntity rider) {
        if (rider.getVehicle() instanceof Vimana ship) {
            ship.bringDown();
        }
    }

    public void bringDown() {
        if (level() instanceof ServerLevel level && state() == FLYING && !gone) {
            entityData.set(HP, 0f);
            toss(level, true);
        }
    }

    // The expansion he flew it in is over: it goes back to the Treasury and he is let go, to be put back in the world.
    public static void letGo(LivingEntity rider) {
        if (rider.getVehicle() instanceof Vimana ship) {
            safe(rider);
            ship.meltAway();
        }
    }

    // The first ship someone else flies whose body the way from one point to the other goes through, or null.
    public static Vimana onLine(ServerLevel level, Vec3 from, Vec3 to, double radius, LivingEntity shooter) {
        Vimana best = null;
        for (Vimana ship : level.getEntitiesOfClass(Vimana.class, new AABB(from, to).inflate(7 + radius))) {
            if (ship.state() == FLYING && !ship.gone && ship.owner != null && Combat.isTarget(ship.owner, shooter)
                    && ship.crossed(from, to, radius) != null
                    && (best == null || ship.distanceToSqr(from) < best.distanceToSqr(from))) {
                best = ship;
            }
        }
        return best;
    }

    // Where the way from one point to the other goes into the hull or the wings (the same body smash uses), or null.
    public Vec3 crossed(Vec3 from, Vec3 to, double radius) {
        Quaternionf back = rotation(turn).conjugate();
        Vec3 a = rotate(back, from.subtract(position())), b = rotate(back, to.subtract(position()));
        Vec3 best = null;
        for (AABB part : BODY) {
            AABB box = part.inflate(radius);
            Vec3 hit = box.contains(a) ? a : box.clip(a, b).orElse(null);
            if (hit != null && (best == null || hit.distanceToSqr(a) < best.distanceToSqr(a))) {
                best = hit;
            }
        }
        return best == null ? null : position().add(rotate(rotation(turn), best));
    }

    // ---------- the end of it ----------

    // B again (or no life left): he jumps back and the ship becomes a projectile.
    private void toss(ServerLevel level, boolean fell) {
        if (state() != FLYING || gone) {
            return;
        }
        Vec3 pos = position(), fd = forward(), flat = new Vec3(fd.x, 0, fd.z).normalize();
        target = fell || owner == null ? pos.add(flat.scale(20)).add(0, -30, 0) : aim(level);
        Vec3 d = new Vec3(target.x - pos.x, 0, target.z - pos.z);
        if (d.dot(flat) < 6) {
            Vec3 q = pos.add(flat.scale(14));
            target = new Vec3(q.x, Math.min(target.y, pos.y - 6), q.z);
        }
        lost = fell;
        thrownAt = age;
        broke = 0;
        entityData.set(STATE, THROWN);
        entityData.set(FIRE, false);
        LivingEntity who = owner;
        if (who != null && who.getVehicle() == this) {
            who.stopRiding();
            safe(who);
            SubCommon.pose(who, "gilgamesh.vimana_salto");
            Tasks.later(1, () -> {
                Vec3 v = flat.scale(-.45).add(0, 1.05, 0);
                if (who instanceof ServerPlayer player) {
                    Combat.launchSelf(player, v);
                } else {
                    who.setDeltaMovement(v);
                }
            });
            GgNet.dust(level, who.position(), GgNet.BALL, 10, GgNet.GOLD_WHITE, 7, .4, .8, .9, 0, 0);
        }
        Gilgamesh.loose(level, pos, fell ? ModSounds.GILGAMESH_B_CAI : ModSounds.GILGAMESH_B_ARREMESSA, 1);
    }

    private void explode(ServerLevel level, Vec3 pos) {
        if (gone) {
            return;
        }
        gone = true;
        Vec3 fd = forward();
        double k = Mth.clamp(sp / 46, .35, 1), R = 9 + 6 * k, g = floor(level, pos.x, pos.y + 2, pos.z, 40), high = pos.y - g;
        boolean air = high >= 6;
        Vec3 p = air ? pos : new Vec3(pos.x, g + .3, pos.z);
        GgNet.send(level, GgNet.WRECK, getId(), pos, fd.x * sp * .6, fd.y * sp * .6, fd.z * sp * .6);
        Gilgamesh.hitFx(level, p, true);
        GgNet.flash(level, p, 4, 0xFFE2A0, .3, 3);
        RuinNet.quake(level, p, 1, false, 0);
        GgNet.blast(level, p, R, GgNet.MIX, GgNet.OURO, air, 2.3);
        GgNet.send(level, GgNet.BLAST, 0, p, R * .55, GgNet.LUZ, GgNet.OURO, 1, 1.3, .16);
        RuinNet.ring(level, p, (float) (R * 3), 2.4f, false, 34, 0xC9BBA5);
        GgNet.dust(level, p.add(0, 1, 0), GgNet.SPRAY, 23, GgNet.GREEN, 17, .34, 1.6, .95, 1, 0);
        GgNet.dust(level, p.add(0, 1, 0), GgNet.SPRAY, 23, GgNet.GOLD_WHITE, 17, .34, 1.6, .95, 1, 0);
        GgNet.dust(level, p, GgNet.BALL, 30, GgNet.SMOKE, 11, 4.5, 2.6, .5, 0, .4);
        GgNet.dust(level, p, GgNet.BALL, 26, GgNet.LIGHT, 15, 3.6, 2, .5, 0, .4);
        Gilgamesh.loose(level, p, ModSounds.GILGAMESH_B_EXPLODE, 1);
        if (BlockRules.canBreak(level)) {
            blowHouses(level, p, R * .85);
            if (high < R * .8) {
                Arsenal.crater(level, p.x, p.z, g, R, R * .40, 6, 27, .3, 20, 0);
            }
            Tasks.later(8, () -> collapse(level, p, 24, new Vec3(fd.x, 0, fd.z).normalize()));
            Tasks.later(20, () -> collapse(level, p, 24, new Vec3(fd.x, 0, fd.z).normalize()));
        }
        for (LivingEntity t : Combat.inRadius(level, p, R + 4, owner)) {
            double far = Math.min(1, t.position().distanceTo(p) / (R + 4));
            Gilgamesh.hitstop(t, 3);
            Combat.hurt(owner, t, Gilgamesh.frac((.26 - .16 * far) * (.55 + .45 * k)));
            Combat.pushFrom(t, p, 2.4 - 1.2 * far, .85);
            Stun.apply(t, 25);
        }
        end();
    }

    private static void blowHouses(ServerLevel level, Vec3 p, double R) {
        int r = Mth.ceil(R);
        BlockPos c = BlockPos.containing(p);
        List<BlockPos> all = new ArrayList<>();
        for (BlockPos b : BlockPos.betweenClosed(c.offset(-r, -r, -r), c.offset(r, r, r))) {
            BlockState s = level.getBlockState(b);
            if (!s.isAir() && !Gilgamesh.natural(s) && Gilgamesh.breaks(level, b, s) && Vec3.atCenterOf(b).distanceTo(p) < R) {
                all.add(b.immutable());
            }
        }
        double share = Math.min(.6, 260.0 / Math.max(1, all.size()));
        for (BlockPos b : all) {
            Vec3 d = Vec3.atCenterOf(b).subtract(p), q = d.normalize();
            double pow = Gilgamesh.rr(.5, 1) * 26 * (1 - .5 * d.length() / R);
            Gilgamesh.throwBlock(level, b, level.getBlockState(b), new Vec3(q.x * pow, Math.abs(q.y) * pow * .6 + Gilgamesh.rr(3, 11), q.z * pow), share);
        }
    }

    // Back to the Treasury: it turns to gold dust.
    private void meltAway() {
        if (gone || state() == MELTING) {
            return;
        }
        entityData.set(STATE, MELTING);
        entityData.set(FIRE, false);
        ejectPassengers();
        Gilgamesh.loose((ServerLevel) level(), position(), ModSounds.GILGAMESH_PORTAL_FECHA, 1);
    }

    private void end() {
        gone = true;
        if (owner != null && owner.isAlive()) {
            Gilgamesh.cooldown(owner, 4, COOLDOWN);
        }
        discard();
    }

    // ---------- the rider ----------

    @Override
    public LivingEntity getControllingPassenger() {
        return null;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty() && (level().isClientSide() || passenger == owner);
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        if (!hasPassenger(passenger)) {
            return;
        }
        Vec3 p = position().add(rotate(rotation(turn), SEAT));
        move.accept(passenger, p.x, p.y, p.z);
        if (passenger instanceof LivingEntity l) {
            l.yBodyRot = -turn.x * Mth.RAD_TO_DEG;
        }
    }

    public static final Vec3 SEAT = new Vec3(0, .5, -1.72);

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return passenger.position();
    }

    private static void safe(LivingEntity e) {
        SAFE.put(e.getId(), e.level().getGameTime() + 300);
        e.fallDistance = 0;
    }

    static void registerEvents() {
        NeoForge.EVENT_BUS.addListener(Vimana::onFall);
        NeoForge.EVENT_BUS.addListener(Vimana::onHurt);
    }

    static void resetStatics() {
        SAFE.clear();
    }

    private static void onFall(LivingFallEvent event) {
        Long until = event.getEntity().level().isClientSide() ? null : SAFE.remove(event.getEntity().getId());
        if (until == null || event.getEntity().level().getGameTime() > until) {
            return;
        }
        event.setCanceled(true);
        if (event.getDistance() > 4 && event.getEntity().level() instanceof ServerLevel level) {
            Vec3 p = event.getEntity().position();
            GgNet.dust(level, p, GgNet.BALL, 14, GgNet.LIGHT, 7, 1.6, 1.1, .5, 0, .4);
            GgNet.flash(level, p, .8, 0xFFE2A0, .15, 1);
            Arsenal.crater(level, p.x, p.z, p.y, 2.6, 1, 2, 8, .4, 8, 0);
            Gilgamesh.loose(level, p, ModSounds.GILGAMESH_POUSO, 1);
        }
    }

    // The ship takes most of what hits whoever flies it.
    private static void onHurt(LivingIncomingDamageEvent event) {
        LivingEntity who = event.getEntity();
        if (!(who.getVehicle() instanceof Vimana ship) || !(who.level() instanceof ServerLevel level)) {
            return;
        }
        if (event.getSource().is(DamageTypes.IN_WALL) || event.getSource().is(DamageTypes.FALL) || event.getSource().is(DamageTypes.FLY_INTO_WALL)) {
            event.setCanceled(true);
            return;
        }
        if (event.getSource().getEntity() == who || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        ship.struck(level, event.getAmount() / Math.max(20, who.getMaxHealth()));
        event.setAmount(event.getAmount() * THROUGH);
    }

    private void struck(ServerLevel level, float share) {
        GgNet.flash(level, position().add(0, .5, 0), 1.4, 0xFF4A30, .2, .9);
        GgNet.dust(level, position(), GgNet.BALL, 8, GgNet.SMOKE, 5, 1.1, .9, .5, 0, .4);
        kick(SubCommon.RANDOM.nextBoolean() ? -1 : 1, 1.7);
        damage(level, share * TOUGH);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide() || gone || state() == MELTING || source.getEntity() == owner || amount <= 0) {
            return false;
        }
        struck((ServerLevel) level(), amount / Gilgamesh.LIFE);
        return true;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved() && state() != MELTING;
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 256 * 256;
    }

    // ---------- the client's side ----------

    private void clientTick() {
        turnOld.set(turn);
        Vector3f now = entityData.get(TURN);
        if (!seen) {
            seen = true;
            turn.set(now);
            turnOld.set(now);
        } else {
            turn.set(turn.x + Mth.wrapDegrees((now.x - turn.x) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * .5f, turn.y + (now.y - turn.y) * .5f, turn.z + (now.z - turn.z) * .5f);
        }
        if (steps > 0 && to != null) {
            Vec3 p = position().add(to.subtract(position()).scale(1.0 / steps--));
            setPos(p.x, p.y, p.z);
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int count) {
        to = new Vec3(x, y, z);
        steps = 3;
    }
}
