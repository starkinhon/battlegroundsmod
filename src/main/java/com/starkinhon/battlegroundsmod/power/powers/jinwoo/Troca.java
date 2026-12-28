// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.DomainSpace;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

// Shift+Z, Troca de Sombras (preview 99troca.js): he and one of his shadows change places, and he comes out of it already hitting. Not while he is
// being hit, nor for a second after (Stark 2026-12-25): it is for attacking and placing himself, not for escaping a combo.
public final class Troca {
    static final int SLOT = 8;
    private static final double RANGE = 40;
    private static final int COOLDOWN = 120, AGAIN = 40;
    // how far round the shadow he looks for a free place, and how many shadows he tries
    private static final int ROUND = 3, TRIES = 5;
    // the second one in a row is free, until when
    private static final Map<UUID, Long> FREE = new HashMap<>();
    private static final Map<UUID, Cena> LAST = new HashMap<>();
    private static final Map<UUID, Long> HIT = new HashMap<>();

    private Troca() {
    }

    // The shadow the swap would take him to right now: the one closest to his aim (a mob: closest to its target).
    // Null when the swap is not allowed (being hit, no shadow within 40 blocks with room for him).
    public static LivingEntity destination(LivingEntity caster) {
        if (beaten(caster)) {
            return null;
        }
        LivingEntity prey = caster instanceof Mob m ? m.getTarget() : null;
        Vec3 eye = caster.getEyePosition(), look = caster.getLookAngle();
        return Sombras.all(caster).stream()
                .filter(s -> s.isAlive() && s.level() == caster.level() && s.distanceTo(caster) <= RANGE)
                .sorted(java.util.Comparator.comparingDouble(s -> prey != null ? s.distanceToSqr(prey) : -Combat.center(s).subtract(eye).normalize().dot(look)))
                .limit(TRIES)
                .filter(s -> spot(caster, s.position()) != null)
                .findFirst().orElse(null);
    }

    // Where someone comes out at a place: right there or, when that is inside blocks (a shadow walks through walls, he
    // doesn't), the closest place round it where they fit, on the ground or not (Kaisel flies). Null: nowhere.
    private static Vec3 spot(LivingEntity e, Vec3 at) {
        if (fits(e, at)) {
            return at;
        }
        Vec3 best = null;
        double low = Double.MAX_VALUE;
        double x = Math.floor(at.x) + .5, y = Math.floor(at.y + .01), z = Math.floor(at.z) + .5;
        for (int dx = -ROUND; dx <= ROUND; dx++) {
            for (int dz = -ROUND; dz <= ROUND; dz++) {
                for (int dy = -1; dy <= ROUND + 1; dy++) {
                    Vec3 p = new Vec3(x + dx, y + dy, z + dz);
                    double d = p.distanceToSqr(at);
                    if (d < low && fits(e, p)) {
                        low = d;
                        best = p;
                    }
                }
            }
        }
        return best;
    }

    private static boolean fits(LivingEntity e, Vec3 at) {
        return e.level().noCollision(e, e.getBoundingBox().move(at.subtract(e.position())).deflate(.01)) && DomainSpace.keepsInside(e, at);
    }

    static boolean beaten(LivingEntity e) {
        Long at = HIT.get(e.getUUID());
        return Stun.real(e) || at != null && e.level().getGameTime() - at < 20;
    }

    // Every blow someone lands on him (power/powers/jinwoo/Jinwoo.register).
    static void hit(LivingEntity e) {
        HIT.put(e.getUUID(), e.level().getGameTime());
    }

    // The second press, while the first one's blows are still coming out.
    static boolean again(ServerPlayer p) {
        Long until = FREE.get(p.getUUID());
        if (until == null || p.level().getGameTime() > until) {
            return false;
        }
        LivingEntity s = destination(p);
        if (s == null) {
            return false;
        }
        FREE.remove(p.getUUID());
        swap(p, p.serverLevel(), s);
        return true;
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        if (beaten(caster)) {
            return Jinwoo.no(caster, "apanhando");
        }
        LivingEntity s = destination(caster);
        if (s == null) {
            return Jinwoo.no(caster, "sem_sombra");
        }
        FREE.put(caster.getUUID(), level.getGameTime() + AGAIN);
        swap(caster, level, s);
        Jinwoo.cooldown(caster, SLOT, COOLDOWN);
        return true;
    }

    private static void swap(LivingEntity caster, ServerLevel level, LivingEntity s) {
        Cena was = LAST.remove(caster.getUUID());
        if (was != null) {
            was.cut();
        }
        Vec3 a = caster.position(), out = spot(caster, s.position()), b = out != null ? out : s.position();
        SubCommon.busy(caster, 4);
        JwNet.send(level, JwNet.SWAP, caster.getId(), a, b.x - a.x, b.y - a.y, b.z - a.z, s.getBbHeight(), s.getId());
        MoveSound.loose(level, a, ModSounds.JINWOO_QUEIMA_SOME);
        MoveSound.loose(level, b, ModSounds.JINWOO_TROCA);
        Tasks.later(2, () -> {
            if (!caster.isAlive() || !s.isAlive() || s.level() != level) {
                return;
            }
            move(caster, b);
            Cena.unstick(caster);
            Vec3 room = spot(s, a);
            move(s, room != null ? room : a);
            LivingEntity t = near(caster, level, b);
            if (t == null) {
                return;
            }
            Vec3 d = t.position().subtract(b).multiply(1, 0, 1);
            d = d.lengthSqr() < .05 ? Combat.flatLook(caster) : d.normalize();
            // the recording's first arrival, 7.4 blocks ahead of its origin; only his body and the blades' trails out of it
            Cena c = new Cena(caster, level, "troca").on(b.subtract(d.scale(7.4)), JwNet.yaw(d));
            c.flags |= JwNet.POSE;
            c.skip = 1.38;
            c.until = 2.62;
            c.free = 2.62;
            c.foes = List.of(t);
            c.damage = Jinwoo.frac(.13);
            c.last = .4f;
            c.stun = 30;
            Vec3 dir = d;
            int[] n = {0};
            c.hit = e -> {
                int i = n[0]++;
                Adagas.neon(level, e, dir, i % 2 == 0 ? .7 : -.7, i == 0 ? 1 : .35, 4, 1.1, i % 2 == 1, 0);
                if (i == 0) {
                    Adagas.neon(level, e, dir, -.7, 1, 4, 1.1, true, 0);
                    JwNet.dust(level, caster.position(), 18, .5, 9, 1.3);
                }
                JwNet.boom(level, Combat.center(e), 4.5, .32, i % 2 == 1, i == 0 ? .5 : .25, 10);
            };
            c.done = () -> {
                if (t.isAlive() && c.caught(0) && n[0] > 3) {
                    com.starkinhon.battlegroundsmod.combat.Glide.push(t, dir.scale(1.1).add(0, .4, 0));
                }
            };
            c.start();
            LAST.put(caster.getUUID(), c);
        });
    }

    private static void move(LivingEntity e, Vec3 to) {
        e.stopRiding();
        if (e instanceof ServerPlayer p) {
            p.connection.teleport(to.x, to.y, to.z, p.getYRot(), p.getXRot());
        } else {
            e.teleportTo(to.x, to.y, to.z);
        }
        e.setDeltaMovement(Vec3.ZERO);
        e.resetFallDistance();
    }

    private static LivingEntity near(LivingEntity caster, ServerLevel level, Vec3 at) {
        LivingEntity best = null;
        double low = 6.5;
        for (LivingEntity e : Combat.inRadius(level, at.add(0, 1, 0), 6.5, caster)) {
            double d = e.position().distanceTo(at) - (caster instanceof Mob m && m.getTarget() == e ? 3 : 0);
            if (d < low && Cena.ok(caster).test(e) && Math.abs(e.getY() - at.y) < 3) {
                low = d;
                best = e;
            }
        }
        return best;
    }

    static void resetStatics() {
        FREE.clear();
        LAST.clear();
        HIT.clear();
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        FREE.remove(caster.getUUID());
        LAST.remove(caster.getUUID());
        HIT.remove(caster.getUUID());
    }
}
