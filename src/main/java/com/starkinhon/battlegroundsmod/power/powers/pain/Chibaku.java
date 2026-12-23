// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.pain;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

// B, Chibaku Tensei (preview SCENES.chibaku, v8; Stark 2026-12-05). Two ways:
// - MOON (B held): the black core goes straight up 60 blocks over him and stays there as a passive, pulling ONLY blocks
//   (whoever fights him stays free, Stark: otherwise the moon would hold them for good): the ground and the houses round
//   the spot under it are torn up slowly (radius 3 to 30 in 18 s) and build a moon up to radius 12. It only falls when B
//   is used again (DROP): it flies to the aim in 1.5 s and the impact digs twice what it pulled (crater max(18, 1.26 R),
//   a Shinra of 1.5x that). Falls on its own after 45 s.
// - TAP (B tapped): the core flies straight at the target (blockable, it comes to you) and hits without stopping: it
//   carries the target the same way about 24 blocks in 2.2 s, slowing down like a car after a crash, tearing the ground
//   and the houses on the way into a dome round them; stopped, 0.7 s later the dome bursts. In flight the ball already
//   pulls what is round it, like Gojo's Blue (Stark). Cooldowns: moon 90 s, tap 30 s.
// The boss picks the way with plan() right before the move (BossTactics.order); a player by tapping or holding B (decide).
public final class Chibaku {
    public static final int TAP = 0, MOON = 1;
    static final double MOON_UP = 60, MOON_PULL = 30, MOON_DEPTH = 10;
    static final int FORM = 18, RISE = 24, PULL_TICKS = 360, LIFE = 900, DROP = 30, MOON_COOLDOWN = 1800, TAP_COOLDOWN = 600;
    static final double TAP_RANGE = 30, TAP_SPEED = 2.6, CARRY = 24;
    static final int TAP_FORM = 10, CARRY_TICKS = 45, CLOSED = 14;

    private static final class Moon {
        Vec3 core;
        double R;
        int taken;
        long born;
        boolean dropping;
    }

    private static final Map<Integer, Moon> MOONS = new HashMap<>();
    private static final Map<Integer, Integer> PLAN = new HashMap<>();

    private Chibaku() {
    }

    public static void resetStatics() {
        MOONS.clear();
        PLAN.clear();
        PICKING.clear();
    }

    // The way the next B goes (TAP or MOON). With a moon up, B always drops it.
    public static void plan(LivingEntity caster, int way) {
        PLAN.put(caster.getId(), way);
    }

    public static boolean moonUp(LivingEntity caster) {
        Moon m = MOONS.get(caster.getId());
        return m != null && !m.dropping;
    }

    // Shift+B: the moon straight away (B again, or Shift+B again, drops it).
    public static boolean useMoon(LivingEntity caster, ServerLevel level) {
        plan(caster, MOON);
        return use(caster, level);
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        Moon m = MOONS.get(caster.getId());
        if (m != null) {
            return !m.dropping && drop(caster, level, m);
        }
        if (caster instanceof Player && !PLAN.containsKey(caster.getId())) {
            // a player picks the way with the key: tapped, the dome; held, the moon (Stark 2026-12-05)
            return decide(caster, level);
        }
        int way = PLAN.getOrDefault(caster.getId(), TAP);
        PLAN.remove(caster.getId());
        if (Pain.gravityLocked(caster)) {
            return false;
        }
        return way == MOON ? moon(caster, level) : tap(caster, level);
    }

    // The player's B (Stark 2026-12-23, playable Pain): let go before HOLD_PICK ticks is the tap (the dome), still held
    // then is the moon. Each way keeps its own clock (tap 30 s, moon 90 s): the one ready goes, the other says when it
    // comes back. Nothing else starts while the way is being picked.
    static final int HOLD_PICK = 6;
    private static final Set<Integer> PICKING = new HashSet<>();

    private static boolean decide(LivingEntity caster, ServerLevel level) {
        int id = caster.getId();
        if (PICKING.contains(id)) {
            return false;
        }
        if (Pain.gravityLocked(caster)) {
            return Pain.gravityNo(caster);
        }
        PICKING.add(id);
        PowerData data = caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER);
        int interrupts = data.interrupts;
        Tasks.add(age -> {
            if (!caster.isAlive() || data.interrupts != interrupts) {
                PICKING.remove(id);
                return true;
            }
            boolean held = data.abilityHeld;
            if (held && age < HOLD_PICK) {
                return false;
            }
            PICKING.remove(id);
            if (MOONS.containsKey(id)) {
                return true;
            }
            if (Pain.gravityLocked(caster)) {
                Pain.gravityNo(caster);
                return true;
            }
            int moonLeft = SubCommon.remaining(caster, "pain_moon_cd"), tapLeft = SubCommon.remaining(caster, "pain_tap_cd");
            if (held) {
                if (moonLeft <= 0) {
                    moon(caster, level);
                } else {
                    Pain.no(caster, "lua_recarga", Pain.secs(moonLeft));
                }
            } else if (tapLeft <= 0) {
                tap(caster, level);
            } else {
                Pain.no(caster, "redoma_recarga", Pain.secs(tapLeft));
            }
            return true;
        });
        return true;
    }

    // The B key's cooldown on the HUD (a player's): only while BOTH ways wait, the shorter of the two (with one ready the
    // key must stay free). Raised when the moon falls or the tap goes, never while a moon is up (B drops it).
    static void showCooldown(LivingEntity caster) {
        int left = Math.min(SubCommon.remaining(caster, "pain_moon_cd"), SubCommon.remaining(caster, "pain_tap_cd"));
        Pain.showCooldown(caster, com.starkinhon.battlegroundsmod.power.PowerData.SLOT_EXTRA, left);
    }

    // ---------------- the moon ----------------

    private static boolean moon(LivingEntity caster, ServerLevel level) {
        if (SubCommon.hasState(caster, "pain_moon_cd")) {
            return false;
        }
        PowerData data = caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER);
        int interrupts = data.interrupts;
        SubCommon.busy(caster, FORM + RISE);
        SubCommon.pose(caster, "pain.chibaku");
        Pain.eyes(level, caster, 1f, FORM + RISE + 30);
        SubCommon.sound(level, caster.position(), SoundEvents.BEACON_ACTIVATE, 1.6f, 0.45f);
        Moon m = new Moon();
        Vec3 feet = caster.position();
        int gx = Mth.floor(feet.x), gz = Mth.floor(feet.z);
        int ground = Ruin.ground(level, gx, gz);
        m.core = new Vec3(feet.x, ground + 1 + MOON_UP, feet.z);
        Vec3[] from = new Vec3[1];
        int id = caster.getId();
        Tasks.add(age -> {
            // m.dropping: drop() runs its own fall; this loop kept sending the core at the sky spot (CORE phase 2 moves the
            // client's moon) every tick, so the moon jumped back up and burst in the air (test 2026-12-05)
            boolean dropped = MOONS.get(id) != m || m.dropping;
            if (age < FORM + RISE && (!caster.isAlive() || data.interrupts != interrupts)) {
                SubNet.send(level, PnNet.CORE, id, Combat.handPos(caster), Vec3.ZERO, 0, 0, 1);
                return true;
            }
            if (age < FORM) {
                Vec3 h = Combat.handPos(caster).add(0, 0.55, 0);
                SubNet.send(level, PnNet.CORE, id, h, Vec3.ZERO, (float) (0.32 * (1 - Math.pow(1 - age / (double) FORM, 3))), 0, 0);
                return false;
            }
            if (age < FORM + RISE) {
                if (from[0] == null) {
                    from[0] = Combat.handPos(caster).add(0, 0.55, 0);
                    SubCommon.sound(level, from[0], SoundEvents.ENDER_DRAGON_FLAP, 1.2f, 0.5f);
                }
                double k = (age - FORM) / (double) RISE;
                Vec3 p = from[0].lerp(m.core, 1 - Math.pow(1 - k, 2));
                SubNet.send(level, PnNet.CORE, id, p, Vec3.ZERO, 0.32f, 1, 0);
                return false;
            }
            if (age == FORM + RISE) {
                MOONS.put(id, m);
                m.born = level.getGameTime();
                Pain.hit(level, m.core, true);
                SubNet.send(level, PnNet.SHELL, id, m.core, Vec3.ZERO, 35, 14, 2);
                Pain.grey(level, m.core, 0.32f, LIFE);
                SubCommon.sound(level, m.core, SoundEvents.WARDEN_SONIC_BOOM, 4f, 0.4f);
                SubCommon.sound(level, feet, SoundEvents.WITHER_SPAWN, 2f, 0.5f);
                // the slow pull: the ground under it goes up into the moon
                PnCarve.bowl(level, feet.x, feet.z, MOON_PULL, MOON_DEPTH, PULL_TICKS, 3, 2.2, 1.3, ground, (pos, s, u) -> m.taken++);
                return false;
            }
            if (dropped) {
                return true;
            }
            int t = age - FORM - RISE;
            m.R = 3 + (MOON_PULL - 3) * (1 - Math.pow(1 - Math.min(1, t / (double) PULL_TICKS), 1.3));
            double lead = PnCarve.front(MOON_PULL, PULL_TICKS, 1.3, t + 6);
            SubNet.send(level, PnNet.CORE, id, m.core, Vec3.ZERO, (float) Mth.lerp(Math.min(1, t / 30.0), 0.32, 1.8), 2, 0);
            if (t % 2 == 0) {
                SubNet.send(level, PnNet.PULL, id, new Vec3(feet.x, ground, feet.z), m.core, (float) lead, (float) MOON_DEPTH, 0);
            }
            if (t % 40 == 0) {
                SubCommon.sound(level, feet.add(0, 2, 0), SoundEvents.GRAVEL_BREAK, 2f, 0.5f);
            }
            if (t >= LIFE) {
                drop(caster, level, m);
                return true;
            }
            return !caster.isAlive() && drop(caster, level, m);
        });
        return true;
    }

    private static boolean drop(LivingEntity caster, ServerLevel level, Moon m) {
        m.dropping = true;
        int id = caster.getId();
        SubCommon.pose(caster, "pain.chibaku_cai");
        Pain.eyes(level, caster, 1.2f, 50);
        Vec3 aim = caster.isAlive() ? SubCommon.aimPoint(caster, 140) : m.core.add(0, -MOON_UP, 0);
        int gy = Ruin.ground(level, Mth.floor(aim.x), Mth.floor(aim.z));
        Vec3 target = new Vec3(aim.x, gy + 1, aim.z);
        Vec3 from = m.core;
        double R = m.R, Rc = Math.max(18, R * 1.26), dep = MOON_DEPTH * 1.26;
        // the impact grows with the moon: 12% to 30% of a life in the middle
        float damage = Pain.frac(0.12 + 0.18 * Math.min(1, R / MOON_PULL));
        SubCommon.sound(level, from, SoundEvents.WARDEN_SONIC_BOOM, 4f, 0.35f);
        Pain.grey(level, from, 0.45f, DROP + 6);
        SubCommon.setState(caster, "pain_moon_cd", MOON_COOLDOWN);
        showCooldown(caster);
        Pain.lockGravity(caster, DROP);
        Tasks.add(age -> {
            double k = Math.min(1, (age + 1) / (double) DROP);
            // ends half sunk in the ground, so it is seen hitting before it bursts
            Vec3 p = from.lerp(target.add(0, Math.max(3, R * 0.4), 0), Math.pow(k, 2.4));
            SubNet.send(level, PnNet.MOON_AT, id, p, target, (float) k, 0, 0);
            // the core comes down inside the moon (it stayed up in the sky)
            SubNet.send(level, PnNet.CORE, id, p, Vec3.ZERO, 1.8f, 2, k < 1 ? 0 : 1);
            if (age % 8 == 0) {
                SubCommon.sound(level, p, SoundEvents.ELYTRA_FLYING, 3f, 0.4f);
            }
            if (k < 1) {
                return false;
            }
            MOONS.remove(id);
            Pain.hit(level, target.add(0, 2, 0), true);
            SubNet.send(level, PnNet.BURST, id, target.add(0, 2, 0), Vec3.ZERO, 1.6f, 0, 0);
            SubCommon.sound(level, target, SoundEvents.GENERIC_EXPLODE.value(), 6f, 0.4f);
            SubCommon.sound(level, target, SoundEvents.DRAGON_FIREBALL_EXPLODE, 5f, 0.5f);
            Pain.Shell opt = new Pain.Shell();
            opt.damageIn = damage;
            opt.damageOut = damage * 0.35f;
            opt.foePow = 2.6;
            opt.foeUp = 0.9;
            opt.keep = 0.2;
            opt.style = 2;
            opt.blocks = false;
            Pain.shinra(caster, level, target.add(0, 2, 0), Rc * 1.5, 20, opt);
            PnCarve.bowl(level, target.x, target.z, Rc, dep, 10, 0, 0, (pos, s, u) -> fling(level, pos, s, target, 1.6, 0.18f));
            return true;
        });
        return true;
    }

    // A block of a crater thrown out from o (a share of them: the rest just goes).
    static void fling(ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState s, Vec3 o, double pow,
            float share) {
        if (SubCommon.RANDOM.nextFloat() >= share) {
            return;
        }
        double dx = pos.getX() + 0.5 - o.x, dz = pos.getZ() + 0.5 - o.z, L = Math.max(0.5, Math.sqrt(dx * dx + dz * dz));
        double pw = pow * (0.6 + SubCommon.RANDOM.nextDouble() * 0.6);
        BlocosVoando.launch(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, s,
                new Vec3(dx / L * pw, 0.4 + SubCommon.RANDOM.nextDouble() * 0.6, dz / L * pw));
    }

    // ---------------- the tap ----------------

    private static boolean tap(LivingEntity caster, ServerLevel level) {
        if (SubCommon.hasState(caster, "pain_tap_cd")) {
            return false;
        }
        SubCommon.setState(caster, "pain_tap_cd", TAP_COOLDOWN);
        showCooldown(caster);
        LivingEntity aimed = SubCommon.aimedLoose(caster, TAP_RANGE, 0.9, e -> true);
        PowerData data = caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER);
        int interrupts = data.interrupts;
        int id = caster.getId();
        SubCommon.busy(caster, TAP_FORM + 10);
        SubCommon.pose(caster, "pain.chibaku_toque");
        Pain.eyes(level, caster, 1f, 40);
        SubCommon.sound(level, caster.position(), SoundEvents.BEACON_ACTIVATE, 1.4f, 0.7f);
        Pain.lockGravity(caster, TAP_FORM + CARRY_TICKS + CLOSED);
        Vec3[] ball = new Vec3[1];
        Vec3[] dir = new Vec3[1];
        Tasks.add(age -> {
            if (age < TAP_FORM) {
                if (!caster.isAlive() || data.interrupts != interrupts) {
                    SubNet.send(level, PnNet.CORE, id, Combat.handPos(caster), Vec3.ZERO, 0, 0, 1);
                    return true;
                }
                Vec3 h = Combat.handPos(caster).add(Combat.flatLook(caster).scale(0.35));
                SubNet.send(level, PnNet.CORE, id, h, Vec3.ZERO, (float) (0.22 * (1 - Math.pow(1 - age / (double) TAP_FORM, 3))), 0, 0);
                return false;
            }
            if (ball[0] == null) {
                ball[0] = Combat.handPos(caster).add(Combat.flatLook(caster).scale(0.35));
                Vec3 to = aimed != null && aimed.isAlive() ? Combat.center(aimed) : ball[0].add(caster.getLookAngle().scale(TAP_RANGE));
                dir[0] = to.subtract(ball[0]).normalize();
                SubCommon.sound(level, ball[0], SoundEvents.ENDER_DRAGON_SHOOT, 1.4f, 0.6f);
            }
            Vec3 a = ball[0], b = a.add(dir[0].scale(TAP_SPEED));
            attract(caster, level, a, aimed);
            for (LivingEntity t : Combat.alongLine(level, a, b, 0.9, caster)) {
                if (Defense.check(t, caster) != Defense.Result.NONE) {
                    SubCommon.sound(level, Combat.center(t), SoundEvents.SHIELD_BLOCK, 1.5f, 0.6f);
                    SubNet.send(level, PnNet.BURST, id, Combat.center(t), Vec3.ZERO, 0.4f, 0, 0);
                    SubNet.send(level, PnNet.CORE, id, Combat.center(t), Vec3.ZERO, 0, 0, 1);
                    return true;
                }
                carry(caster, level, t, Combat.center(t), new Vec3(dir[0].x, 0, dir[0].z).normalize());
                return true;
            }
            var clip = level.clip(new net.minecraft.world.level.ClipContext(a, b, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                    net.minecraft.world.level.ClipContext.Fluid.NONE, caster));
            boolean wall = clip.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK;
            ball[0] = wall ? clip.getLocation() : b;
            SubNet.send(level, PnNet.CORE, id, ball[0], dir[0], 0.22f, 1, 0);
            if (wall || ball[0].distanceTo(Combat.handPos(caster)) > TAP_RANGE) {
                // nobody: a small burst where it stopped
                SubNet.send(level, PnNet.CORE, id, ball[0], Vec3.ZERO, 0, 0, 1);
                SubNet.send(level, PnNet.SHELL, id, ball[0], Vec3.ZERO, 5, 6, 4);
                SubCommon.sound(level, ball[0], SoundEvents.GENERIC_EXPLODE.value(), 1.5f, 0.9f);
                return true;
            }
            return false;
        });
        return true;
    }

    // In flight the ball pulls what is round it (Stark 2026-12-05: "atraia tudo ao redor, tipo um azul do Gojo"): bodies
    // within 6 blocks drift in (never caught: only the hit carries), the ground under it within 2 is torn up into it when
    // it flies low (the first blocks of the dome).
    private static void attract(LivingEntity caster, ServerLevel level, Vec3 at, LivingEntity aimed) {
        for (LivingEntity e : Combat.inRadius(level, at, 6, caster)) {
            Vec3 to = at.subtract(Combat.center(e));
            double d = to.length();
            if (d < 0.8) {
                continue;
            }
            Vec3 v = e.getDeltaMovement().add(to.normalize().scale(0.22 * (1 - d / 6)));
            e.setDeltaMovement(v);
            e.hurtMarked = true;
        }
        int ground = Ruin.ground(level, Mth.floor(at.x), Mth.floor(at.z));
        if (at.y - ground < 4.5) {
            SubNet.send(level, PnNet.PULL, caster.getId(), new Vec3(at.x, ground, at.z), at, 2f, 1, 1);
            PnCarve.bowl(level, at.x, at.z, 2, 1, 1, 2, 0, 2.4, ground, null);
        }
    }

    // Hit: the target is carried the ball's way, slowing down, the ground on the way closing into a dome round it.
    private static void carry(LivingEntity caster, ServerLevel level, LivingEntity target, Vec3 hitAt, Vec3 dir) {
        int id = caster.getId();
        Pain.hit(level, hitAt, true);
        SubCommon.sound(level, hitAt, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2f, 0.6f);
        SubCommon.sound(level, hitAt, SoundEvents.WARDEN_ATTACK_IMPACT, 2f, 0.7f);
        Combat.hurt(caster, target, Pain.frac(0.04));
        int ground = Ruin.ground(level, Mth.floor(hitAt.x), Mth.floor(hitAt.z));
        double h0 = Math.max(hitAt.y, ground + 1 + 1.6);
        Vec3 p0 = new Vec3(hitAt.x, h0, hitAt.z);
        Vec3[] at = {p0};
        Runnable release = Freeze.holdLookFree(target, CARRY_TICKS + CLOSED, a -> at[0].add(0, -1.0, 0));
        Vec3[] last = {p0};
        Tasks.add(age -> {
            double k = Math.min(1, age / (double) CARRY_TICKS);
            double kk = 1 - Math.pow(1 - k, 2.2);
            Vec3 c = p0.add(dir.scale(CARRY * kk)).add(0, Math.sin(k * Math.PI) * 0.8, 0);
            // stops at a wall it cannot tear (the dome forms there)
            at[0] = c;
            SubNet.send(level, PnNet.CORE, id, c, dir, 0.42f, 3, 0);
            SubNet.send(level, PnNet.MOON_AT, id, c, dir, (float) k, 1, 0);
            if (c.distanceTo(last[0]) >= 0.6 || age == 0) {
                last[0] = c;
                double R = 2.5 + 3.5 * k;
                SubNet.send(level, PnNet.PULL, id, new Vec3(c.x, ground, c.z), c, (float) R, 2, 1);
                PnCarve.bowl(level, c.x, c.z, R, 2, 1, 2, 0, 2.4, ground, null);
                if (age % 6 == 0) {
                    SubCommon.sound(level, c, SoundEvents.GRAVEL_BREAK, 1.8f, 0.6f);
                }
            }
            if (!target.isAlive()) {
                release.run();
                burst(caster, level, c, target, dir);
                return true;
            }
            if (age < CARRY_TICKS + CLOSED) {
                if (age == CARRY_TICKS) {
                    SubCommon.sound(level, c, SoundEvents.ANVIL_LAND, 1.4f, 0.5f);
                }
                return false;
            }
            release.run();
            burst(caster, level, c, target, dir);
            return true;
        });
    }

    private static void burst(LivingEntity caster, ServerLevel level, Vec3 c, LivingEntity target, Vec3 dir) {
        int id = caster.getId();
        Pain.hit(level, c, true);
        SubNet.send(level, PnNet.CORE, id, c, Vec3.ZERO, 0, 0, 1);
        SubNet.send(level, PnNet.BURST, id, c, Vec3.ZERO, 1.2f, 0, 0);
        SubNet.send(level, PnNet.SHELL, id, c, Vec3.ZERO, 15, 12, 4);
        SubCommon.sound(level, c, SoundEvents.GENERIC_EXPLODE.value(), 4f, 0.6f);
        if (target.isAlive()) {
            Combat.hurt(caster, target, Pain.frac(0.12));
            Combat.push(target, dir, 1.1, 0.7);
            Stun.apply(target, 25);
        }
        for (LivingEntity e : Combat.inRadius(level, c, 6, caster)) {
            if (e != target) {
                Combat.hurt(caster, e, Pain.frac(0.05));
                Combat.pushFrom(e, c, 1.2, 0.6);
            }
        }
        PnCarve.bowl(level, c.x, c.z, 8, 4, 7, 0, 0, (pos, s, u) -> fling(level, pos, s, c, 1.3, 0.3f));
    }
}
