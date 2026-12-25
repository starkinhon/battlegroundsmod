// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Charge;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.skill.ComboSpec;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Glide;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.SwordArts;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

// The two daggers of slot 1 (Stark 2026-12-25): always in his hands there, no item, and they fight like a sword: the click combo,
// the dash, the strong and the barrage. On any other slot they are smoke.
public final class Adagas {
    public static final int SLOT = 0;
    // ticks until each cut of the combo lands, and until the next one may come
    private static final int[] LAND = {3, 3, 3, 3, 4}, NEXT = {6, 6, 7, 9, 20};
    private static final double[][] LINE = {{1, .15}, {-1, .35}, {.55, 1}, {1, -.1}, {0, 0}};
    private static final double REACH = 3.9;
    private static final float DAMAGE = 1.2f;
    private static final Map<UUID, Integer> TOLD = new HashMap<>();
    // the boss: the last tick he had somebody to fight, and how long he keeps them out after it
    private static final Map<UUID, Integer> FOUGHT = new HashMap<>();
    private static final int PUT_AWAY = 60;

    private Adagas() {
    }

    // He has them in his hands (loose ones are not in his hands: then he punches).
    public static boolean held(LivingEntity e) {
        return Jinwoo.is(e) && on(e) && !Soltas.loose(e) && !resting(e);
    }

    // The boss only draws them to fight (Stark 2026-12-25: "sem isso, ele fica só normal, sem armas").
    private static boolean resting(LivingEntity e) {
        if (!(e instanceof net.minecraft.world.entity.Mob m)) {
            return false;
        }
        if (m.getTarget() != null && m.getTarget().isAlive()) {
            FOUGHT.put(e.getUUID(), e.tickCount);
            return false;
        }
        Integer last = FOUGHT.get(e.getUUID());
        return last == null || e.tickCount - last > PUT_AWAY || e.tickCount < last;
    }

    private static boolean on(LivingEntity e) {
        return !(e instanceof Player p) || p.getInventory().selected == SLOT && p.getInventory().getItem(SLOT).isEmpty();
    }

    // Every tick of whoever has the soul: what is in slot 1 makes room for them, and everyone around knows where they are.
    public static void tick(LivingEntity e) {
        if (!(e.level() instanceof ServerLevel level)) {
            return;
        }
        if (Jinwoo.is(e) && !Soltas.loose(e) && resting(e)) {
            gone(e);
            return;
        }
        if (!Jinwoo.is(e)) {
            if (!TOLD.isEmpty()) {
                gone(e);
            }
            return;
        }
        if (e instanceof ServerPlayer p && p.getInventory().selected == SLOT && !p.getInventory().getItem(SLOT).isEmpty() && p.containerMenu == p.inventoryMenu) {
            Inventory inv = p.getInventory();
            for (int i = Inventory.getSelectionSize(); i < inv.items.size() + Inventory.getSelectionSize(); i++) {
                int k = i % inv.items.size();
                if (k != SLOT && inv.getItem(k).isEmpty()) {
                    inv.setItem(k, inv.getItem(SLOT));
                    inv.setItem(SLOT, net.minecraft.world.item.ItemStack.EMPTY);
                    break;
                }
            }
        }
        int now = Soltas.loose(e) ? JwNet.LOOSE : on(e) ? JwNet.IN_HAND : JwNet.SMOKE;
        Integer was = TOLD.get(e.getUUID());
        if (was == null || was != now || (e.tickCount + e.getId()) % 40 == 0) {
            TOLD.put(e.getUUID(), now);
            JwNet.send(level, JwNet.DAGGERS, e.getId(), e.position(), now);
        }
    }

    // The soul left him: they go with it.
    public static void gone(LivingEntity e) {
        if (TOLD.remove(e.getUUID()) != null && e.level() instanceof ServerLevel level) {
            JwNet.send(level, JwNet.DAGGERS, e.getId(), e.position(), JwNet.SMOKE);
        }
    }

    static void resetStatics() {
        TOLD.clear();
        FOUGHT.clear();
    }

    private static Vec3 line(Vec3 dir, double x, double y) {
        return new Vec3(-dir.z * x + dir.x * x * .6, y, dir.x * x + dir.z * x * .6);
    }

    static void neon(ServerLevel level, LivingEntity on, Vec3 dir, double x, double y, double length, double width, boolean red, double delay) {
        Vec3 d = line(dir, x, y);
        JwNet.send(level, JwNet.CUT, on.getId(), Combat.center(on).add(0, Jinwoo.rr(-.1, .2), 0), d.x, d.y, d.z, length, width, red ? 1 : 0, delay);
    }

    // Many lines at once over someone, turning from red to blue.
    static void fan(ServerLevel level, LivingEntity on, Vec3 dir, int n, double length) {
        for (int i = 0; i < n; i++) {
            double a = (i + .5) / n * Math.PI + Jinwoo.rr(-.14, .14);
            neon(level, on, dir, Math.cos(a), Math.sin(a), length * Jinwoo.rr(.85, 1.15), 1.1, i % 2 == 1, i * .018);
        }
    }

    // The combo's cut starts: [ticks until it lands, until the next].
    public static int[] swing(LivingEntity e, int step) {
        int i = Math.floorMod(step, 5);
        ServerLevel level = Combat.level(e);
        JwNet.play(level, e, "lam_c" + (i + 1), e.position(), JwNet.yaw(Combat.flatLook(e)), 0, 0, JwNet.BODY | JwNet.FOLLOW, 0, (NEXT[i] + 4) / 20.0, List.of());
        SubCommon.sound(level, e.getEyePosition(), ModSounds.COMBATE_ESPADA_AR.get(), 1, i == 4 ? .85f : (float) Jinwoo.rr(1.05, 1.2));
        return new int[] {LAND[i], NEXT[i]};
    }

    // It lands. True when it met anyone.
    public static boolean cut(LivingEntity e, LivingEntity target, int step, ComboSpec.Golpe golpe, float mult) {
        if (!e.isAlive() || !Stun.canAttack(e) || Freeze.isFrozen(e)) {
            return false;
        }
        int i = Math.floorMod(step, 5);
        ServerLevel level = Combat.level(e);
        double wide = i == 3 ? 180 : i == 4 ? 50 : 80;
        List<LivingEntity> hit = SwordArts.slashed(e, REACH, -wide, wide);
        if (target != null && !hit.contains(target) && Combat.isTarget(target, e) && e.distanceTo(target) <= REACH + 1.2) {
            hit.add(target);
        }
        float damage = (float) golpe.dano() * mult * DAMAGE;
        Vec3 dir = Combat.flatLook(e);
        boolean any = false;
        for (LivingEntity t : hit) {
            if (i == 4) {
                any |= tear(e, t, level, damage, dir, golpe);
                continue;
            }
            if (!SwordArts.land(e, t, i == 3 ? damage * .6f : damage, golpe.stunTicks(), 1, .16f, dir, golpe.empurrao(), golpe.subida(), golpe.momento())) {
                continue;
            }
            any = true;
            SwordArts.mark(e, t);
            neon(level, t, dir, LINE[i][0], LINE[i][1], i < 2 ? 3.8 : 2.9, 1, i == 0 || i == 3, 0);
            if (i == 2) {
                neon(level, t, dir, -.55, .9, 2.9, 1, true, 0);
            }
            if (i == 3) {
                Tasks.later(3, () -> {
                    if (t.isAlive() && t.distanceTo(e) < REACH + 2 && SwordArts.land(e, t, damage * .6f, golpe.stunTicks(), 1, .16f, dir, .2, .05, golpe.momento())) {
                        neon(level, t, dir, -1, .3, 3.2, 1, false, 0);
                    }
                });
            }
        }
        if (any) {
            JwNet.boom(level, e.position().add(dir.scale(1.6)).add(0, 1.1, 0), 3.2, .28, i == 0, 0, 5);
            SubCommon.sound(level, e.getEyePosition(), ModSounds.COMBATE_ESPADA_HIT.get(), 1, (float) Jinwoo.rr(.98, 1.12));
        }
        return any;
    }

    // The fifth: both go in, and then rip out to the sides.
    private static boolean tear(LivingEntity e, LivingEntity t, ServerLevel level, float damage, Vec3 dir, ComboSpec.Golpe golpe) {
        if (!Combat.hurtBase(e, t, damage * .35f)) {
            return false;
        }
        if (Defense.blockedThisTick(t)) {
            return true;
        }
        SwordArts.mark(e, t);
        Stun.apply(t, 25);
        Runnable stuck = Freeze.hold(t, 5);
        int interrupts = e.getData(ModAttachments.POWER).interrupts;
        Tasks.later(4, () -> {
            if (!t.isAlive() || !e.isAlive() || e.getData(ModAttachments.POWER).interrupts != interrupts || t.distanceTo(e) > REACH + 2) {
                return;
            }
            stuck.run();
            if (SwordArts.land(e, t, damage * .75f, Math.max(25, golpe.stunTicks()), 2, .5f, dir, 1.35, .42, "final")) {
                neon(level, t, dir, 1, .75, 4.4, 1.5, false, 0);
                neon(level, t, dir, -1, .75, 4.4, 1.5, true, 0);
                Vec3 c = Combat.center(t);
                JwNet.boom(level, c, 6, .5, false, .5, 16);
                JwNet.send(level, JwNet.RING, 0, e.position().add(dir.scale(1.2)).add(0, .2, 0), 7, .45, 1.1, 0);
                JwNet.dust(level, e.position().add(dir), 20, 1, 9, 1.3);
                SubCommon.sound(level, c, ModSounds.COMBATE_ESPADA_HIT.get(), 1.5f, .8f);
            }
        });
        return true;
    }

    // Low, then through them: the cuts only show when he is already past.
    public static boolean dash(LivingEntity e, ServerLevel level, float mult) {
        LivingEntity t = SubCommon.aimedLoose(e, 11, .8, x -> true);
        if (t == null || !e.hasLineOfSight(t)) {
            return false;
        }
        Cena c = new Cena(e, level, "lam_dash").to(t);
        c.skip = .62;
        c.free = 2.15;
        c.basic = true;
        c.foes = List.of(t);
        c.damage = 11 * mult * DAMAGE;
        c.stun = 25;
        c.push = 1;
        c.start();
        SubCommon.sound(level, e.position(), ModSounds.COMBATE_ESPADA_AR.get(), 1.3f, .8f);
        PowerData data = e.getData(ModAttachments.POWER);
        data.comboStep = 1;
        data.comboResetTicks = 50;
        return true;
    }

    // The barrage: sixteen cuts, faster and faster, and both blades up at the end.
    public static boolean barrage(LivingEntity e, ServerLevel level, float mult) {
        LivingEntity t = SubCommon.aimedLoose(e, 5, .6, x -> true);
        Cena c = new Cena(e, level, "lam_barragem").to(t);
        c.skip = .5;
        c.free = 2.75;
        c.basic = true;
        c.foes = t == null ? List.of() : List.of(t);
        c.damage = 34 * mult * DAMAGE;
        c.last = .3f;
        c.stun = 25;
        c.start();
        return true;
    }

    // Held, the blades light up; let go, two crescents leave him, close in on whoever is ahead and go on ripping the ground.
    public static boolean strong(LivingEntity e, ServerLevel level, float mult) {
        PowerData data = e.getData(ModAttachments.POWER);
        int interrupts = data.interrupts, most = 24, least = 6;
        data.busyTicks = 10;
        JwNet.play(level, e, "lam_forte", e.position(), JwNet.yaw(Combat.flatLook(e)), 0, 0, JwNet.BODY | JwNet.FOLLOW, 0, 1.3, List.of());
        Tasks.add(age -> {
            if (!e.isAlive() || data.interrupts != interrupts || Stun.real(e)) {
                JwNet.stop(level, e, .2);
                return true;
            }
            if (age < least || age < most && data.attackHeld) {
                data.busyTicks = 3;
                Charge.report(e, Math.min(1, age / (float) most));
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3, 2, false, false));
                return false;
            }
            wave(e, level, mult, Math.min(1, age / (float) most));
            return true;
        });
        return true;
    }

    private static void wave(LivingEntity e, ServerLevel level, float mult, float charge) {
        JwNet.stop(level, e, .1);
        Cena c = new Cena(e, level, "lam_forte").to(null);
        c.skip = 1.17;
        c.free = 1.85;
        c.start();
        SubCommon.sound(level, e.position(), ModSounds.COMBATE_ESPADA_AR.get(), 1.8f, .6f);
        Vec3 d = Combat.flatLook(e), from = e.getEyePosition().add(0, -.4, 0);
        java.util.Set<LivingEntity> done = new java.util.HashSet<>();
        Tasks.add(age -> {
            double a = 1.2 + age * 1.8, b = a + 2.4;
            Vec3 p = from.add(d.scale(b));
            for (LivingEntity t : Combat.alongLine(level, from.add(d.scale(Math.max(0, a - 1.8))), p, 2.2, e)) {
                if (!done.add(t) || !Combat.isTarget(t, e)) {
                    continue;
                }
                Defense.breakGuard(t, e);
                if (SwordArts.land(e, t, 26 * mult * (.55f + .75f * charge), 25, 3, .7f, d, 1.9 + .9 * charge, .5 + .15 * charge, "final")) {
                    fan(level, t, d, 5, 3.8);
                    JwNet.boom(level, Combat.center(t), 6, .5, false, .4, 14);
                    SubCommon.sound(level, Combat.center(t), ModSounds.COMBATE_ESPADA_HIT.get(), 1.5f, .75f);
                }
            }
            return b > 27;
        });
    }

    static void push(LivingEntity e, Vec3 v) {
        Glide.push(e, v);
    }
}
