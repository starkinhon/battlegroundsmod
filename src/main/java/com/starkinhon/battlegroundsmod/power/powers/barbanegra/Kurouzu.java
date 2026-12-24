// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.barbanegra;

import java.util.HashMap;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Z, Kurouzu (preview SCENES.kurouzu, v4). 0.45 s: the darkness climbs the arm. Then the hand opens into a drain and a
// darkness beam 17 long comes out of it ALONG THE AIM (Stark 2026-12-05): turning the camera with Z on sweeps it, to fix a
// miss or pull what he wants. Everything in its way is swallowed: the ground (into the bag), and the projectiles. The
// first one the beam touches (up to 1.2 s) is pulled to his neck in 0.75 s (eased in, a little arc, the ground under the
// way torn and swallowed), covered in darkness, held up to 1.5 s and without powers 3 s (touching him cancels a Devil
// Fruit). Z again while holding: the seismic punch point-blank, its tremor born on the target's body; it flies 30 blocks
// through the houses. Not blockable (the pull); the punch is. Cooldown 14 s.
public final class Kurouzu {
    static final double RANGE = 17;
    static final int RAISE = 9, BEAM_END = 23, PULL = 15, HOLD = 41, PUNCH_AFTER = 16, SEAL = 60, COOLDOWN = 280;

    private static final class Held {
        LivingEntity target;
        Runnable release;
        long grabbed;
        boolean punched;
    }

    private static final Map<Integer, Held> HELD = new HashMap<>();

    private Kurouzu() {
    }

    static void resetStatics() {
        HELD.clear();
    }

    public static boolean holding(LivingEntity caster) {
        Held h = HELD.get(caster.getId());
        return h != null && h.target.isAlive() && !h.punched;
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        Held h = HELD.get(caster.getId());
        if (h != null && h.target.isAlive() && !h.punched) {
            // Z again while holding: the punch (from the end of the pull on)
            if (level.getGameTime() >= h.grabbed + PULL) {
                punch(caster, level, h);
                return true;
            }
            return false;
        }
        if (SubCommon.hasState(caster, "bn_kurouzu_cd")) {
            showCooldown(caster);
            return BarbaNegra.no(caster, "kurouzu_recarga", BarbaNegra.secs(SubCommon.remaining(caster, "bn_kurouzu_cd")));
        }
        SubCommon.setState(caster, "bn_kurouzu_cd", COOLDOWN);
        PowerData data = caster.getData(ModAttachments.POWER);
        int interrupts = data.interrupts;
        SubCommon.busy(caster, RAISE + 6);
        SubCommon.pose(caster, "barbanegra.kurouzu");
        MoveSound.own(level, caster.position(), ModSounds.BARBANEGRA_KUROUZU_BRACO);
        boolean[] caught = {false};
        Tasks.add(age -> {
            if (!caster.isAlive() || data.interrupts != interrupts) {
                beam(level, caster, false);
                return true;
            }
            Vec3 hand = BarbaNegra.hand(caster);
            if (age < RAISE) {
                // the darkness climbs the arm
                BarbaNegra.ink(level, hand, new Vec3(0, 1.4, 0), 2, 0.25, 0.7);
                return false;
            }
            if (age == RAISE) {
                SubNet.send(level, BnNet.CORE, caster.getId(), hand, Vec3.ZERO, 0.45f, 0, 0);
                MoveSound.own(level, hand, ModSounds.BARBANEGRA_KUROUZU_RALO);
                BarbaNegra.screen(level, hand, 0, 0.25, 0);
            }
            Vec3 fw = Combat.flatLook(caster);
            Vec3 end = hand.add(fw.scale(RANGE)).add(0, -RANGE * 0.04, 0);
            beam(level, caster, true);
            SubNet.send(level, BnNet.BEAM, caster.getId(), hand, end, 1, 0, 0);
            // the ground torn along the beam, swallowed into the hand
            if (SubCommon.RANDOM.nextFloat() < 0.8f) {
                double L = BarbaNegra.rr(3, 15);
                int x = Mth.floor(hand.x + fw.x * L + BarbaNegra.rr(-1, 1)), z = Mth.floor(hand.z + fw.z * L + BarbaNegra.rr(-1, 1));
                BlockPos top = BarbaNegra.top(level, x, z, caster.getY());
                if (top != null && top.getY() >= caster.getY() - 3) {
                    BarbaNegra.eat(level, caster, top, 0, caster.getId(), Vec3.ZERO, BarbaNegra.rr(-10, 10), 4, true);
                }
            }
            swallowProjectiles(level, caster, hand, fw);
            if (!caught[0] && age <= BEAM_END) {
                LivingEntity t = inBeam(level, caster, hand, fw);
                if (t != null) {
                    caught[0] = true;
                    grab(caster, level, t);
                }
            }
            if (caught[0] || age >= BEAM_END + 4) {
                if (!caught[0]) {
                    showCooldown(caster);
                }
                beam(level, caster, false);
                SubNet.send(level, BnNet.BEAM, caster.getId(), hand, end, 0, 0, 0);
                if (!caught[0]) {
                    SubNet.send(level, BnNet.CORE, caster.getId(), hand, Vec3.ZERO, 0, 0, 0);
                }
                return true;
            }
            return false;
        });
        return true;
    }

    // A player's Z shows what is left of the 14 s once the hand is empty (while holding, Z is the punch).
    private static void showCooldown(LivingEntity caster) {
        BarbaNegra.showCooldown(caster, 0, SubCommon.remaining(caster, "bn_kurouzu_cd"));
    }

    private static void beam(ServerLevel level, LivingEntity caster, boolean on) {
        if (on) {
            SubCommon.busy(caster, 3);
        }
    }

    // The first target in the beam: in front, closer than 17, off the line less than 1.4 + 8% of the distance.
    private static LivingEntity inBeam(ServerLevel level, LivingEntity caster, Vec3 hand, Vec3 fw) {
        LivingEntity best = null;
        double bestAx = 1e9;
        for (LivingEntity e : Combat.inRadius(level, hand, RANGE + 1, caster)) {
            Vec3 to = Combat.center(e).subtract(hand);
            double ax = to.x * fw.x + to.z * fw.z, lat = Math.abs(-to.x * fw.z + to.z * fw.x);
            if (ax > 0.3 && ax < RANGE && lat < 1.4 + ax * 0.08 + e.getBbWidth() * 0.5 && Math.abs(to.y) < 4 && ax < bestAx) {
                best = e;
                bestAx = ax;
            }
        }
        return best;
    }

    // Projectiles in the beam's way vanish into the hand.
    private static void swallowProjectiles(ServerLevel level, LivingEntity caster, Vec3 hand, Vec3 fw) {
        AABB box = new AABB(hand, hand.add(fw.scale(RANGE))).inflate(2.5);
        for (Projectile p : level.getEntitiesOfClass(Projectile.class, box, p -> p.getOwner() != caster && p.isAlive())) {
            Vec3 to = p.position().subtract(hand);
            double ax = to.x * fw.x + to.z * fw.z, lat = Math.abs(-to.x * fw.z + to.z * fw.x);
            if (ax > 0 && ax < RANGE + 1 && lat < 1.4 + ax * 0.08 + 0.5) {
                SubNet.send(level, BnNet.INK_STREAM, caster.getId(), p.position(), Vec3.ZERO, 8, 0.4f, 22);
                BarbaNegra.darkHit(level, hand, false);
                if (MoveSound.paced(level, caster, "come", 3)) {
                    MoveSound.loose(level, hand, ModSounds.BARBANEGRA_COME, 1, MoveSound.vary());
                }
                p.discard();
            }
        }
    }

    private static void grab(LivingEntity caster, ServerLevel level, LivingEntity target) {
        Held h = new Held();
        h.target = target;
        h.grabbed = level.getGameTime();
        Vec3 start = target.position();
        SubCommon.busy(caster, PULL + 8);
        MoveSound.own(level, target.position(), ModSounds.BARBANEGRA_KUROUZU_PUXA);
        h.release = Freeze.holdLookFree(target, PULL + HOLD + 2, a -> spot(caster, start, Math.min(1, a / (double) PULL)));
        HELD.put(caster.getId(), h);
        boolean auto = !(caster instanceof Player) && SubCommon.RANDOM.nextFloat() < 0.75f;
        PowerData data = caster.getData(ModAttachments.POWER);
        int interrupts = data.interrupts;
        Combat.hurt(caster, target, BarbaNegra.frac(0.03));
        Tasks.add(age -> {
            if (HELD.get(caster.getId()) != h || h.punched) {
                return true;
            }
            if (!caster.isAlive() || data.interrupts != interrupts || !target.isAlive()) {
                let(caster, level, h);
                return true;
            }
            Vec3 c = Combat.center(target);
            // covered in darkness
            BarbaNegra.ink(level, c, new Vec3(0, 0.3, 0), age < PULL ? 2 + age / 4 : 5, 0.6, 0.75);
            SubNet.send(level, BnNet.CORE, caster.getId(), BarbaNegra.hand(caster), Vec3.ZERO, 0.45f, 0, 0);
            if (age < PULL && SubCommon.RANDOM.nextFloat() < 0.85f) {
                // the ground under the way is torn and swallowed
                int x = Mth.floor(target.getX() + BarbaNegra.rr(-1.5, 1.5)), z = Mth.floor(target.getZ() + BarbaNegra.rr(-1.5, 1.5));
                if (Math.hypot(x - caster.getX(), z - caster.getZ()) > 3) {
                    BlockPos top = BarbaNegra.top(level, x, z, target.getY());
                    if (top != null) {
                        BarbaNegra.eat(level, caster, top, 0, caster.getId(), Vec3.ZERO, BarbaNegra.rr(-10, 10), 4, true);
                    }
                }
            }
            if (age == PULL) {
                BarbaNegra.darkHit(level, c, false);
                MoveSound.own(level, c, ModSounds.BARBANEGRA_KUROUZU_SEGURA);
                PowerLogic.seal(target, SEAL);
                Stun.apply(target, HOLD);
            }
            if (auto && age == PULL + PUNCH_AFTER) {
                punch(caster, level, h);
                return true;
            }
            if (age >= PULL + HOLD) {
                let(caster, level, h);
                return true;
            }
            return false;
        });
    }

    // Let go: dropped in front of him, still without powers (the seal runs its 3 s).
    private static void let(LivingEntity caster, ServerLevel level, Held h) {
        showCooldown(caster);
        if (HELD.remove(caster.getId()) == h) {
            h.release.run();
            MoveSound.loose(level, Combat.center(h.target), ModSounds.BARBANEGRA_KUROUZU_SOLTA);
            Combat.push(h.target, Combat.flatLook(caster), 0.15, 0.1);
            SubNet.send(level, BnNet.CORE, caster.getId(), BarbaNegra.hand(caster), Vec3.ZERO, 0, 0, 0);
        }
    }

    // Where the target is at share k of the pull: eased in (power 2.2) to the spot under his hand, a little arc up.
    private static Vec3 spot(LivingEntity caster, Vec3 from, double k) {
        Vec3 fw = Combat.flatLook(caster);
        Vec3 hand = BarbaNegra.hand(caster);
        Vec3 dest = new Vec3(hand.x + fw.x * 0.35, hand.y - 1.25, hand.z + fw.z * 0.35);
        double kk = Math.pow(k, 2.2);
        return from.lerp(dest, kk).add(0, Math.sin(k * Math.PI) * 1.4, 0);
    }

    // The seismic punch point-blank: the tremor born on the target's body and going with it (a small bubble 0.35 s), the
    // target thrown 30 blocks through the houses, a small crater in front.
    private static void punch(LivingEntity caster, ServerLevel level, Held h) {
        h.punched = true;
        HELD.remove(caster.getId());
        showCooldown(caster);
        h.release.run();
        LivingEntity t = h.target;
        Vec3 fw = Combat.flatLook(caster);
        SubCommon.pose(caster, "barbanegra.kurouzu_soco");
        SubCommon.busy(caster, 20);
        Vec3 c = Combat.center(t).add(fw.scale(0.5));
        BarbaNegra.quake(level, c, fw, true, 4);
        BarbaNegra.hitstop(caster, 2);
        SubNet.send(level, BnNet.CORE, caster.getId(), BarbaNegra.hand(caster), Vec3.ZERO, 0, 0, 0);
        SubNet.send(level, BnNet.INK, 0, c, Vec3.ZERO, 26, 0.6f, 1.2f);
        MoveSound.loose(level, c, ModSounds.BARBANEGRA_KUROUZU_SOCO);
        Combat.hurt(caster, t, BarbaNegra.frac(0.12));
        Combat.push(t, fw, 2.0, 0.3);
        Stun.apply(t, 30);
        int id = t.getId();
        Tasks.add(age -> {
            double k = Math.min(1, (age + 1) / 7.0);
            double r = 0.3 + 1.4 * (1 - Math.pow(1 - k, 2.2));
            BarbaNegra.bubble(level, -id, Combat.center(t), k >= 1 ? 0 : r, 0.9 * (1 - Math.pow(k, 1.5)), 1);
            return k >= 1;
        });
        Vec3 f = caster.position().add(fw.scale(2.5));
        Ruin.bowl(level, f.x, f.z, 4.5, 2, 4, 0, Ruin.opts());
        BlocosVoando.crater(level, f, 4.5, 16, 30);
    }
}
