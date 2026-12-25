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
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// Shift+X, Adagas Soltas (preview 99soltas.js): both daggers leave his hands, grow and fly where he aims, through whoever is there, while
// he fights with his fists. While he is punching they hunt on their own, whoever he punches first and then the ones around
// (Stark 2026-12-25). The same key calls them back, cutting on the way.
public final class Soltas {
    static final int SLOT = 9;
    static final int LEAVE = 0, FLY = 1, BACK = 2, CAUGHT = 3;
    private static final double RANGE = 22;
    private static final int MOST = 200, HUNT = 24;
    private static final Map<UUID, Soltas> OUT = new HashMap<>();

    private final LivingEntity caster;
    private final ServerLevel level;
    private Vec3 c, v = Vec3.ZERO, from;
    private double am, ph, back = .3;
    private int stage = LEAVE, t, punched = -99, passes;
    private boolean called;
    private LivingEntity punch, prey;
    private final int[] n = new int[2];
    private final Set<LivingEntity> cut = new HashSet<>();

    private Soltas(LivingEntity caster, ServerLevel level) {
        this.caster = caster;
        this.level = level;
        Vec3 d = Combat.flatLook(caster);
        c = caster.position().add(d.x * 1.4, 1.4, d.z * 1.4);
    }

    // The daggers are out of his hands right now (the next Shift+X calls them back).
    public static boolean loose(LivingEntity caster) {
        return OUT.containsKey(caster.getUUID());
    }

    static void resetStatics() {
        OUT.clear();
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        if (call(caster)) {
            return true;
        }
        if (caster instanceof Player && !Adagas.held(caster)) {
            return Jinwoo.no(caster, "sem_adagas");
        }
        Soltas s = new Soltas(caster, level);
        OUT.put(caster.getUUID(), s);
        s.send();
        MoveSound.loose(level, caster.position(), ModSounds.JINWOO_SOLTAS_VAI);
        JwNet.dust(level, caster.position(), 14, .5, 6, 1.1);
        Tasks.add(age -> s.tick(), s::over);
        return true;
    }

    static boolean call(LivingEntity caster) {
        Soltas s = OUT.get(caster.getUUID());
        if (s == null) {
            return false;
        }
        s.called = true;
        return true;
    }

    // He threw a punch at someone (or at nobody): they stop looking at his aim.
    public static void punched(LivingEntity caster, LivingEntity target) {
        Soltas s = OUT.get(caster.getUUID());
        if (s != null) {
            s.punched = caster.tickCount;
            if (target != null) {
                s.punch = target;
            }
        }
    }

    private void over() {
        if (OUT.remove(caster.getUUID(), this)) {
            stage = CAUGHT;
            send();
            Jinwoo.cooldown(caster, SLOT, 200);
        }
    }

    private void send() {
        JwNet.send(level, JwNet.BLADES, caster.getId(), c, stage, t / 20.0, am, ph, back);
    }

    private boolean good(LivingEntity e, double reach) {
        return e != null && e.level() == level && Cena.ok(caster).test(e) && e.distanceTo(caster) < reach;
    }

    // Who they are after when nobody is steering them.
    private LivingEntity hunt() {
        if (!good(prey, RANGE + 4) || passes >= 4) {
            LivingEntity was = prey;
            passes = 0;
            prey = null;
            if (good(punch, RANGE) && was != punch) {
                prey = punch;
            } else {
                double best = Double.MAX_VALUE;
                for (LivingEntity e : Combat.inRadius(level, caster.position(), 12, caster)) {
                    double d = e.distanceToSqr(c.x, c.y, c.z);
                    if (e != was && e != punch && d < best && good(e, 13) && caster.hasLineOfSight(e)) {
                        best = d;
                        prey = e;
                    }
                }
                if (prey == null && good(was, RANGE + 4)) {
                    prey = was;
                }
            }
        }
        return prey;
    }

    private Vec3 aim() {
        if (!(caster instanceof Player)) {
            LivingEntity t = caster instanceof net.minecraft.world.entity.Mob m ? m.getTarget() : null;
            if (good(t, RANGE)) {
                return Combat.center(t);
            }
        } else if (caster.tickCount - punched < HUNT) {
            LivingEntity e = hunt();
            if (e != null) {
                return Combat.center(e);
            }
        }
        LivingEntity seen = SubCommon.aimedLoose(caster, RANGE, .985, Cena.ok(caster));
        if (seen != null) {
            return Combat.center(seen);
        }
        Vec3 eye = caster.getEyePosition(), look = caster.getLookAngle();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        return hit.getType() == HitResult.Type.MISS ? hit.getLocation() : hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(hit.getDirection() == Direction.UP ? 1 : .1));
    }

    private boolean tick() {
        if (!caster.isAlive() || caster.level() != level || !Jinwoo.is(caster) || OUT.get(caster.getUUID()) != this) {
            over();
            return true;
        }
        t++;
        if (stage == LEAVE) {
            c = caster.position().add(Combat.flatLook(caster).scale(1.4)).add(0, 1.4, 0);
            if (t >= 8) {
                stage = FLY;
                t = 0;
            }
        } else if (stage == FLY) {
            fly();
            if (t > MOST || called || c.distanceTo(caster.position()) > RANGE + 14) {
                stage = BACK;
                t = 0;
                from = c;
                back = Mth.clamp(c.distanceTo(caster.position()) / 46, .24, .42);
                cut.clear();
            }
        } else {
            Vec3 a = c;
            double k = Math.min(1, t / 20.0 / back);
            c = from.lerp(caster.position().add(0, 1.1, 0), Math.pow(k, 1.5));
            for (LivingEntity e : Combat.alongLine(level, a, c, 1.7, caster)) {
                if (cut.add(e) && Cena.ok(caster).test(e)) {
                    hit(e, c.subtract(a), cut.size() % 2, true);
                }
            }
            if (k >= 1) {
                MoveSound.loose(level, caster.position(), ModSounds.JINWOO_SOLTAS_VOLTA);
                over();
                return true;
            }
        }
        send();
        return false;
    }

    private void fly() {
        Vec3 m = aim();
        for (int i = 0; i < 4; i++) {
            v = v.add(m.subtract(c).scale(15 * 15 / 80.0)).add(v.scale(-2 * 15 * .9 / 80));
            if (v.length() > 48) {
                v = v.normalize().scale(48);
            }
            c = c.add(v.scale(1 / 80.0));
        }
        LivingEntity on = null;
        double best = 1.7;
        for (LivingEntity e : Combat.inRadius(level, c, 4, caster)) {
            double d = Math.max(0, Combat.center(e).distanceTo(c) - Math.max(0, e.getBbWidth() - .6) * .5);
            if (d < best && Cena.ok(caster).test(e)) {
                best = d;
                on = e;
            }
        }
        am += ((on != null ? 3.1 : 1.35) - am) * .45;
        ph += (on != null ? 11.5 : 15) / 20;
        for (int i = 0; i < 2; i++) {
            double f = ph + i * Math.PI / 2;
            int k = Mth.floor((f + Math.PI / 2) / Math.PI);
            Vec3 d = way(i, f);
            if (k != n[i]) {
                n[i] = k;
                if (on != null && t > 3) {
                    passes++;
                    hit(on, d.scale(Math.sin(f) > 0 ? -1 : 1), i, k % 6 == 0);
                }
            }
            chop(c.add(d.scale(am * Math.cos(f))), d);
        }
    }

    // The line one of them goes back and forth on (client/fx/jw/JwSoltas has the same).
    public static Vec3 way(int i, double f) {
        double th = f * .31 + i * 1.3, el = .42 * Math.sin(f * .37 + i * 2);
        return new Vec3(Math.sin(th) * Math.cos(el), Math.sin(el), Math.cos(th) * Math.cos(el));
    }

    private void hit(LivingEntity e, Vec3 d, int i, boolean big) {
        if (!Combat.hurtBarrage(caster, e, Jinwoo.frac(big ? .012 : .006))) {
            return;
        }
        d = d.normalize();
        JwNet.send(level, JwNet.CUT, e.getId(), Combat.center(e).add(0, Jinwoo.rr(-.35, .35), 0), d.x, d.y, d.z, big ? 4.2 : 3.2, big ? 1.2 : .9, i, 0);
        JwNet.boom(level, Combat.center(e), 3, .26, i == 1, big ? .2 : 0, 5);
        MoveSound.loose(level, Combat.center(e), ModSounds.JINWOO_CORTE, big ? .9f : .55f, (float) Jinwoo.rr(1.02, 1.18));
    }

    // What stands in the way is cut: walls and trunks, not the floor.
    private void chop(Vec3 p, Vec3 d) {
        if (!BlockRules.canBreak(level)) {
            return;
        }
        int cut = 0;
        for (BlockPos b : List.of(BlockPos.containing(p), BlockPos.containing(p.add(d.scale(.8))), BlockPos.containing(p.subtract(d.scale(.8))))) {
            BlockState s = level.getBlockState(b);
            if (s.isAir() || !s.getFluidState().isEmpty() || s.getDestroySpeed(level, b) < 0 || s.getDestroySpeed(level, b) > 30 || BlockRules.keeps(s)) {
                continue;
            }
            boolean side = false;
            for (Direction q : Direction.Plane.HORIZONTAL) {
                side |= level.getBlockState(b.relative(q)).getCollisionShape(level, b.relative(q)).isEmpty();
            }
            if (side && !BlocosVoando.tear(level, b, s, d.scale(.25).add(Jinwoo.rr(-.15, .15), .3, Jinwoo.rr(-.15, .15)))) {
                level.setBlock(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
            }
            cut += side ? 1 : 0;
        }
        if (cut > 0) {
            JwNet.boom(level, p, 1.5, .2, false, .08, 5);
        }
    }
}
