// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Glide;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// X, Mao do Governante. Held: the hand comes out of the ground round whoever he aims at and goes where he looks with them inside;
// brought down fast it slams them, let go it throws them (preview 83maoctl.js, the same springs). Tapped: the whole gesture at
// once, on the one he aims at (the recording x_mao).
final class Mao {
    static final int SLOT = 1;
    // how long it holds, by how many tiers below him they are (Stark 2026-12-24)
    private static final double[] HOLDS = {4.5, 7, 11, 16, 23, 30};
    private static final double NEAR = 9, FAR = 48, START = 23;
    private static final int TAP = 4;
    static final int BORN = 0, FREE = 1, WIND = 2, GONE = 3;
    private static final Map<UUID, Mao> OPEN = new HashMap<>();

    private final LivingEntity caster;
    private final ServerLevel level;
    private final SubCommon.Guard guard;
    private final int bossTicks;
    private Vec3 g, v = Vec3.ZERO, wound, dir = Vec3.ZERO;
    private double R = START, want = START, th = -.08, hy, ro, fall, y0 = -10, scraped;
    private double most = HOLDS[0], budget = Jinwoo.frac(.20);
    private int stage = BORN, t, slammed = -99, still = -99, hot = -99, wall = -99;
    private LivingEntity held;
    private Vec3 heldAt;
    private Runnable release = () -> {
    };
    private final Set<LivingEntity> struck = new HashSet<>();

    private Mao(LivingEntity caster, ServerLevel level, int bossTicks) {
        this.caster = caster;
        this.level = level;
        this.bossTicks = bossTicks;
        guard = SubCommon.guard(caster);
    }

    static void resetStatics() {
        OPEN.clear();
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        if (OPEN.containsKey(caster.getUUID())) {
            return false;
        }
        LivingEntity first = target(caster);
        if (first == null && !(caster instanceof net.minecraft.world.entity.player.Player)) {
            return false;
        }
        int boss = SubCommon.RANDOM.nextFloat() < .55f ? 40 + SubCommon.RANDOM.nextInt(30) : 0;
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubCommon.busy(caster, TAP + 2);
        Tasks.add(age -> {
            if (guard.broken()) {
                return true;
            }
            LivingEntity now = target(caster);
            if (!SubCommon.held(caster, age, boss)) {
                tap(caster, level, now != null ? now : first);
                return true;
            }
            if (age >= TAP) {
                new Mao(caster, level, boss).born(now != null ? now : first);
                return true;
            }
            return false;
        });
        return true;
    }

    private static LivingEntity target(LivingEntity caster) {
        return SubCommon.aimedLoose(caster, 32, .94, Cena.ok(caster));
    }

    private static void tap(LivingEntity caster, ServerLevel level, LivingEntity target) {
        Cena c = new Cena(caster, level, "x_mao").to(target);
        c.foes = target == null ? List.of() : List.of(target);
        c.damage = Jinwoo.frac(.30);
        c.last = .6f;
        c.sounds = false;
        c.stun = 45;
        c.free = 4.9;
        c.start();
        java.util.function.Supplier<Vec3> there = () -> target == null ? c.ground(0, 11) : target.position();
        c.hear(0, ModSounds.JINWOO_MAO_INVOCA);
        c.hear(.5, ModSounds.JINWOO_MAO_SAI, there);
        c.hear(.86, ModSounds.JINWOO_MAO_PEGA, there);
        c.hear(1.86, ModSounds.JINWOO_MAO_APERTA, there);
        c.hear(2.28, ModSounds.JINWOO_MAO_DESCE, there);
        c.hear(2.53, ModSounds.JINWOO_MAO_ESMAGA, there);
        c.hear(3, ModSounds.JINWOO_MAO_ARRASTA, there);
        c.hear(3.86, ModSounds.JINWOO_MAO_FECHA, there);
        c.hear(4.42, ModSounds.JINWOO_MAO_PUNHO, there);
        Jinwoo.cooldown(caster, SLOT, 340);
    }

    // The wheel brings the hand closer or takes it further.
    static void scroll(LivingEntity caster, double n) {
        Mao m = OPEN.get(caster.getUUID());
        if (m != null) {
            m.want = Mth.clamp(m.want * Math.pow(.86, -Mth.clamp(n, -3, 3)), NEAR, FAR);
        }
    }

    static boolean open(LivingEntity caster) {
        return OPEN.containsKey(caster.getUUID());
    }

    private double ground(Vec3 p) {
        double f = Terreno.floor(level, p.x, p.y, p.z);
        return Double.isNaN(f) ? -1e9 : f;
    }

    private void born(LivingEntity target) {
        OPEN.put(caster.getUUID(), this);
        Vec3 q = target != null ? Combat.center(target) : aim(), j = caster.position();
        if (target != null) {
            R = want = Mth.clamp(target.distanceTo(caster), START, FAR);
        }
        double f = ground(q);
        g = f > -1e8 ? new Vec3(q.x, Math.max(f + 1.1, target != null && target.getY() - f > 2 ? q.y : f + 1.1), q.z) : q;
        hy = Math.atan2(g.x - j.x, g.z - j.z) + 1.05;
        Vec3 c = g.add(-Math.sin(hy) * 2.2, 0, -Math.cos(hy) * 2.2);
        Cena.crater(level, c.add(0, -1.1, 0), 2.8, 2, 14);
        JwNet.dust(level, c.add(0, -1, 0), 26, 2.6, 9, 2.2);
        JwNet.boom(level, c, 5, .5, false, .5, 10);
        MoveSound.loose(level, c, ModSounds.JINWOO_MAO_SAI);
        Tasks.add(age -> {
            if (guard.broken()) {
                over();
                return true;
            }
            return tick(target);
        }, this::over);
    }

    private void over() {
        OPEN.remove(caster.getUUID(), this);
        release.run();
        if (stage != GONE) {
            stage = GONE;
            t = 0;
            send();
        }
        Jinwoo.cooldown(caster, SLOT, 320);
    }

    private void to(int s) {
        stage = s;
        t = 0;
    }

    // Where he points: a sphere round him, cut by what stands there.
    private Vec3 aim() {
        Vec3 eye = caster.getEyePosition(), look = caster.getLookAngle(), end = eye.add(look.scale(R));
        BlockHitResult hit = level.clip(new ClipContext(eye.add(look.scale(1.5)), end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        Vec3 o = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();
        boolean down = hit.getType() != HitResult.Type.MISS && hit.getDirection() == net.minecraft.core.Direction.UP;
        double h = Math.hypot(o.x - eye.x, o.z - eye.z);
        if (h < 7) {
            Vec3 d = Combat.flatLook(caster);
            o = new Vec3(eye.x + d.x * 7, o.y, eye.z + d.z * 7);
        }
        double f = ground(o.add(0, .2, 0));
        o = new Vec3(o.x, Mth.clamp(o.y, Math.max(f + 1.1, eye.y - 60), eye.y + 18), o.z);
        return down ? o.add(0, -2.2, 0) : o;
    }

    private void grab(LivingEntity e) {
        if (!Cena.ok(caster).test(e) || Freeze.isFrozen(caster) || Freeze.isFrozen(e) && Freeze.holder(e) != caster && Freeze.holder(e) != null) {
            return;
        }
        if (Defense.blockGrab(e, caster)) {
            to(GONE);
            return;
        }
        held = e;
        heldAt = e.position();
        most = HOLDS[Mth.clamp(Tiers.of(e) - Tiers.of(caster), 0, 5)];
        Maos.let(e, null);
        Stun.apply(e, 40);
        Vec3 from = e.position();
        release = Freeze.hold(e, 20 * 34, age -> {
            Vec3 to = g.add(0, -.95 * Math.cos(th) - (e.getBbHeight() - 1.8) * .4, 0);
            Vec3 p = age < 4 ? from.lerp(to, (age + 1) / 5.0) : to;
            AABB box = e.getBoundingBox().move(p.subtract(e.position())).deflate(.12);
            if (!level.noCollision(e, box.setMinY(Math.min(box.maxY - .2, box.minY + .9)))) {
                p = heldAt;
            }
            return heldAt = p;
        });
        hurt(e, Jinwoo.frac(.04), false);
        Vec3 c = Combat.center(e);
        hot = caster.tickCount;
        JwNet.boom(level, c, 5, .5, false, .55, 14);
        JwNet.send(level, JwNet.RING, 0, c, 8, .45, 1, 0);
        MoveSound.loose(level, c, ModSounds.JINWOO_MAO_PEGA);
    }

    private void hurt(LivingEntity e, float d, boolean fromBudget) {
        if (fromBudget) {
            d = (float) Math.min(d, budget);
            budget -= d;
        }
        if (d > 0) {
            Combat.hurt(caster, e, d);
        }
    }

    private boolean tick(LivingEntity first) {
        t++;
        if (Freeze.isFrozen(caster)) {
            // somebody is carrying him: two grabs pulling each other never end
            over();
            return true;
        }
        SubCommon.busy(caster, 3);
        if (held != null && (!held.isAlive() || held.level() != level)) {
            release.run();
            held = null;
        }
        if (held != null && t % 15 == 0) {
            Stun.apply(held, 40);
        }
        double sec = t / 20.0;
        double nh = hy, nt = th;
        if (stage == BORN) {
            double k = Math.min(1, sec / .22);
            y0 = -10 * Math.pow(1 - k, 2.6);
            if (t == 6 && first != null && first.isAlive() && Combat.center(first).distanceTo(g) < 4.5) {
                grab(first);
            }
            if (t >= 8 && stage == BORN) {
                to(FREE);
            }
        } else if (stage != GONE) {
            y0 = 0;
            R += (want - R) * .4;
            Vec3 o;
            double w = 9.5;
            if (stage == FREE) {
                o = caster.tickCount < still ? g : aim();
                if (held == null && t > 60 || held != null && sec > most || !SubCommon.held(caster, t + 8, bossTicks)) {
                    throwIt();
                    o = g;
                }
            } else {
                o = wound.add(dir.scale(t < 3 ? -3.4 : 9));
                w = t < 3 ? 22 : 30;
            }
            for (int i = 0; i < 4; i++) {
                v = v.add(o.subtract(g).scale(w * w / 80).add(v.scale(-2 * w * .86 / 80)));
                if (v.length() > 85) {
                    v = v.normalize().scale(85);
                }
                fall = Math.max(fall * Math.exp(-6 / 80.0), -v.y);
                g = g.add(v.scale(1 / 80.0));
                double f = ground(g.add(0, .5, 0)) + 1.1;
                if (g.y < f && f - g.y < 5) {
                    g = new Vec3(g.x, f, g.z);
                    if (fall > 19 && stage == FREE && caster.tickCount - slammed > 14) {
                        slam(fall);
                        fall = 0;
                    }
                    v = new Vec3(v.x, 0, v.z);
                }
            }
            smash();
            Vec3 j = caster.position();
            double up = g.y - Math.max(ground(g), g.y - 14) - .6;
            nh = Math.atan2(g.x - j.x, g.z - j.z) + 1.05;
            nt = Mth.clamp(Math.atan2(7, Math.max(.2, up)), .05, 1.5) + (stage == WIND ? t < 3 ? -.5 : .4 : 0);
            if (stage == WIND && t >= 5) {
                letGo();
            }
        }
        hy += Math.IEEEremainder(nh - hy, Math.PI * 2) * .48;
        th += (nt - th) * .48;
        double lat = v.x * Math.cos(hy) - v.z * Math.sin(hy);
        ro += (Mth.clamp(-lat * .022, -.65, .65) - ro) * .36;
        send();
        if (stage == GONE && t > 2) {
            over();
            return true;
        }
        return false;
    }

    private void send() {
        JwNet.send(level, JwNet.HAND, caster.getId(), g, th, hy, ro, stage, t / 20.0, held == null ? -1 : held.getId(), caster.tickCount - hot < 3 ? 1.3 : 0, y0);
    }

    private void slam(double speed) {
        double k = Mth.clamp((speed - 14) / 26, 0, 1);
        Vec3 c = g.add(0, -1.1, 0);
        slammed = hot = caster.tickCount;
        still = caster.tickCount + 5;
        Cena.crater(level, c, 5 + 3 * k, 3 + k, 19);
        JwNet.send(level, JwNet.RING, 0, c.add(0, .3, 0), 26 + 10 * k, 1, 2.4, 0);
        JwNet.dust(level, c, 40, 5, 18, 2.8);
        JwNet.boom(level, g, 9, .8, false, 1.1 + .5 * k, 22);
        MoveSound.loose(level, c, ModSounds.JINWOO_MAO_ESMAGA, (float) (.7 + .3 * k), (float) (1.08 - .1 * k));
        if (held != null) {
            hurt(held, Jinwoo.frac(.07 + .03 * k), true);
        }
        for (LivingEntity e : Combat.inRadius(level, c, 6 + 2 * k, caster)) {
            if (e != held && Cena.ok(caster).test(e)) {
                hurt(e, Jinwoo.frac(.07), false);
                Stun.apply(e, 25);
                Combat.pushFrom(e, c, 1.1, .7);
            }
        }
    }

    // Whatever stands where the hand goes: walls turn to rubble its way, people fly, and close to the ground it opens a furrow.
    private void smash() {
        double sp = v.length();
        Vec3 d = v.scale(1 / Math.max(sp, .01));
        int n = 0;
        if (BlockRules.canBreak(level)) {
            BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos();
            int x0 = Mth.floor(g.x), y1 = Mth.floor(g.y), z0 = Mth.floor(g.z);
            for (int x = -3; x <= 3; x++) {
                for (int y = -1; y <= 3; y++) {
                    for (int z = -3; z <= 3; z++) {
                        if (x * x + y * y + z * z > 10) {
                            continue;
                        }
                        b.set(x0 + x, y1 + y, z0 + z);
                        BlockState s = level.getBlockState(b);
                        if (s.isAir() || s.getDestroySpeed(level, b) < 0 || BlockRules.keeps(s) || !s.getFluidState().isEmpty()) {
                            continue;
                        }
                        n++;
                        if (SubCommon.RANDOM.nextFloat() > .5f || !BlocosVoando.tear(level, b.immutable(), s, new Vec3(d.x * sp * .03 + Jinwoo.rr(-.25, .25),
                                Math.max(0, d.y) * sp * .02 + Jinwoo.rr(.1, .5), d.z * sp * .03 + Jinwoo.rr(-.25, .25)))) {
                            level.setBlock(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
                        }
                    }
                }
            }
            double f = ground(g);
            if (g.y < f + 1.9 && sp > 9) {
                scraped += sp / 20;
                if (scraped > .9) {
                    scraped = 0;
                    for (double s : new double[] {-1.7, 0, 1.7}) {
                        Cena.crater(level, new Vec3(g.x + d.z * s, f, g.z - d.x * s), .95, 1.5, 10);
                    }
                    JwNet.dust(level, new Vec3(g.x, f, g.z), 3, .6, 5, 2);
                }
            }
        }
        if (n > 3) {
            v = v.scale(Math.max(.72, 1 - n * .006));
            if (caster.tickCount - wall > 6) {
                wall = hot = caster.tickCount;
                JwNet.boom(level, g, 5, .35, false, .5, 8);
                JwNet.dust(level, g, 8, 1, 7, 2);
                MoveSound.loose(level, g, ModSounds.JINWOO_MAO_PAREDE, .9f, MoveSound.vary());
                if (held != null) {
                    hurt(held, Jinwoo.frac(.02), true);
                }
            }
        }
        for (LivingEntity e : Combat.inRadius(level, g, 2.9, caster)) {
            if (e == held || !Cena.ok(caster).test(e)) {
                continue;
            }
            if (held == null && stage == FREE) {
                grab(e);
                if (stage == GONE) {
                    return;
                }
            } else if (sp > 6 && struck.add(e)) {
                hurt(e, Jinwoo.frac(.06), false);
                Stun.apply(e, 25);
                Glide.push(e, new Vec3(d.x * sp * .035, .6, d.z * sp * .035));
                JwNet.boom(level, Combat.center(e), 3, .3, false, .3, 8);
                Tasks.later(12, () -> struck.remove(e));
            }
        }
    }

    private void throwIt() {
        Vec3 d = caster.getLookAngle();
        dir = new Vec3(d.x, Mth.clamp(d.y + .06, -.5, .42), d.z).normalize();
        wound = g;
        hot = caster.tickCount;
        to(WIND);
        MoveSound.own(level, g, ModSounds.JINWOO_MAO_ARMA);
    }

    private void letGo() {
        to(GONE);
        LivingEntity e = held;
        held = null;
        release.run();
        if (e == null || !e.isAlive()) {
            return;
        }
        hurt(e, Jinwoo.frac(.12), false);
        Stun.apply(e, 45);
        Glide.push(e, dir.scale(3.1));
        JwNet.send(level, JwNet.RING, 0, g, 13, .6, 1.6, 0);
        JwNet.boom(level, g, 8, .8, false, .9, 20);
        MoveSound.loose(level, g, ModSounds.JINWOO_MAO_LANCA);
        // the ground opens where they come down
        LivingEntity by = caster;
        Tasks.add(age -> {
            if (age > 60 || !e.isAlive()) {
                return true;
            }
            if (age > 3 && (e.onGround() || e.horizontalCollision && age > 5)) {
                Vec3 p = e.position();
                Cena.crater(level, p, 5, 3, 17);
                JwNet.send(level, JwNet.RING, 0, p.add(0, .3, 0), 20, .8, 2, 0);
                JwNet.boom(level, p.add(0, 1, 0), 6, .6, false, .7, 12);
                JwNet.dust(level, p, 26, 3, 14, 2.2);
                MoveSound.loose(level, p, ModSounds.JINWOO_MAO_CHAO);
                Combat.hurt(by, e, Jinwoo.frac(.07));
                return true;
            }
            return false;
        });
    }
}
