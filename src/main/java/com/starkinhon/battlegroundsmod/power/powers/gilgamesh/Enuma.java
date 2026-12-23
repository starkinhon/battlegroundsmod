// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.HashSet;
import java.util.Set;

import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// V, Enuma Elish (preview SCENES.enuma), the ult. Ea comes out of a portal hilt first, he raises it and the whirl is born; it
// is sucked back into the sword and at 6.38 s he cuts: the beam runs 104 blocks opening a canyon 44 wide, the end of it blows
// a crater of 40, and the space tears over it all, pulls and closes. 42% of a life on the line, up to 20% more in the crater,
// 4% for whoever is under the tear. Rooted until the cut and the cut's way is where he looks then: 6 s to get out of it.
public final class Enuma {
    private static final int RISE = 60, SUCK = 122, CUT = 128, ARRIVE = 145, TEAR = 180, CLOSE = 259, FREE = 196;
    private static final double LONG = 104, END = 82;

    private Enuma() {
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        Vec3 foot = SubCommon.ground(level, caster.position());
        if (caster.getY() - foot.y > 3) {
            return Gilgamesh.no(caster, "no_chao");
        }
        int me = caster.getId();
        SubCommon.busy(caster, FREE);
        SubCommon.pose(caster, "gilgamesh.enuma");
        GgNet.send(level, GgNet.EA_CALL, me, foot, caster.getYRot());
        Gilgamesh.portalSound(level, foot, 2f);
        Runnable free = Freeze.holdLookFree(caster, FREE);
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3[] way = {null, null};
        Ruin.Cutter[] cut = {null};
        int[] dug = {4};
        Set<Integer> hit = new HashSet<>();
        Tasks.add(age -> {
            if (age < CUT && (guard.broken() || !caster.isAlive())) {
                GgNet.send(level, GgNet.CANCEL, me, foot);
                free.run();
                return true;
            }
            if (age == 25) {
                SubCommon.sound(level, foot, SoundEvents.TRIDENT_RETURN, 2f, .5f);
            }
            if (age >= 34 && age < CUT && age % 8 == 2) {
                SubCommon.sound(level, foot, SoundEvents.BEACON_AMBIENT, 2.5f, .5f + age * .008f);
            }
            if (age == RISE) {
                rise(level, foot, caster);
            }
            if (age > RISE && age < 110) {
                whirl(level, foot, age);
            }
            if (age == SUCK) {
                SubCommon.sound(level, foot, SoundEvents.WARDEN_SONIC_CHARGE, 5f, 1.3f);
            }
            if (age == CUT) {
                way[0] = Combat.flatLook(caster);
                way[1] = foot;
                cut(level, foot, way[0], caster);
                cut[0] = Ruin.cutter(level);
            }
            if (age >= CUT && age < CUT + 26) {
                double head = LONG * 1.12 * (1 - Math.pow(1 - Math.min(1, (age - CUT + 1) / 23.0), 2));
                while (dug[0] < Math.min(LONG, head)) {
                    slice(level, caster, foot, way[0], ++dug[0], cut[0], hit);
                }
                if (dug[0] >= LONG) {
                    cut[0].close();
                }
                if (age % 3 == 0) {
                    Vec3 e = Gilgamesh.w(foot, way[0], Math.min(head, LONG) * .8, 0, 2);
                    SubCommon.sound(level, e, SoundEvents.GENERIC_EXPLODE.value(), 5f, .5f);
                }
            }
            if (age == FREE - 6) {
                free.run();
            }
            Vec3 mid = way[0] == null ? null : Gilgamesh.w(foot, way[0], 58, 0, 13);
            if (age == ARRIVE) {
                arrive(level, caster, foot, way[0]);
            }
            if (age == TEAR) {
                GgNet.send(level, GgNet.TEAR, me, mid, way[0].x, way[0].z, 54);
                GgNet.send(level, GgNet.IMPACT, me, mid, 4);
                Vec3 g = new Vec3(mid.x, foot.y + 1, mid.z);
                RuinNet.ring(level, g, 95, 6, false, 34, 0xC9A08A);
                RuinNet.ring(level, mid, 66, 2.4f, true, 20, 0xFF4030);
                RuinNet.tremor(level, mid, 1, 20, 80);
                SubCommon.sound(level, mid, SoundEvents.WARDEN_SONIC_BOOM, 8f, .4f);
                SubCommon.sound(level, mid, SoundEvents.GLASS_BREAK, 6f, .4f);
            }
            if (age >= TEAR + 10 && age < TEAR + 66) {
                pull(level, caster, mid, way[0], age);
            }
            if (age == CLOSE) {
                GgNet.send(level, GgNet.IMPACT, me, mid, 5);
                Vec3 g = new Vec3(mid.x, foot.y + 1, mid.z);
                GgNet.flash(level, mid, 4.5, 0xFF7A68, .3, 1.8);
                RuinNet.ring(level, g, 105, 7, false, 48, 0xC9A08A);
                RuinNet.ring(level, mid, 80, 3, true, 30, 0xFF6A50);
                RuinNet.dust(level, new Vec3(mid.x, foot.y - 9, mid.z), 30, 18, 90, 24, 0xB88A6C);
                RuinNet.tremor(level, mid, 1.2f, 20, 100);
                SubCommon.sound(level, mid, SoundEvents.LIGHTNING_BOLT_THUNDER, 8f, .5f);
                return true;
            }
            return false;
        });
        return true;
    }

    // The arm bursts up and the whirl is born round him.
    private static void rise(ServerLevel level, Vec3 foot, LivingEntity caster) {
        Vec3 tip = foot.add(0, 4, 0);
        GgNet.send(level, GgNet.IMPACT, caster.getId(), tip, 1);
        RuinNet.ring(level, foot, 30, 2.6f, false, 24, 0xC9A08A);
        RuinNet.ring(level, tip.add(0, 3, 0), 20, 1.6f, true, 16, 0xFF4030);
        GgNet.dust(level, foot, GgNet.RING, 40, GgNet.EARTH, 12, 2.6, 1.6, .5, 3, .4);
        RuinNet.tremor(level, foot, .8f, 24, 30);
        SubCommon.sound(level, foot, SoundEvents.WARDEN_SONIC_BOOM, 6f, .5f);
        SubCommon.sound(level, foot, SoundEvents.LIGHTNING_BOLT_THUNDER, 6f, .7f);
        for (int i = 0; i < 34; i++) {
            double a = Gilgamesh.rr(0, Math.PI * 2), r = Gilgamesh.rr(3, 9);
            lift(level, foot.x + Math.cos(a) * r, foot.z + Math.sin(a) * r,
                    new Vec3(Math.cos(a) * Gilgamesh.rr(4, 11), Gilgamesh.rr(8, 19), Math.sin(a) * Gilgamesh.rr(4, 11)));
        }
        for (LivingEntity t : Combat.inRadius(level, foot, 9, caster)) {
            Combat.hurt(caster, t, Gilgamesh.frac(.03));
            Combat.pushFrom(t, foot, 1.8, .7);
        }
    }

    // The top block of a column, thrown (only looked at, the ground isn't dug by it).
    private static void lift(ServerLevel level, double x, double z, Vec3 v) {
        int bx = Mth.floor(x), bz = Mth.floor(z);
        if (!BlockRules.canBreak(level) || !level.hasChunk(bx >> 4, bz >> 4)) {
            return;
        }
        int y = Ruin.ground(level, bx, bz);
        BlockState s = level.getBlockState(new BlockPos(bx, y, bz));
        if (!s.isAir() && s.getFluidState().isEmpty()) {
            BlocosVoando.launch(level, bx + .5, y + 1.2, bz + .5, s, v.scale(.05));
        }
    }

    // What the whirl picks up goes round it and up.
    private static void whirl(ServerLevel level, Vec3 foot, int age) {
        double a = Gilgamesh.rr(0, Math.PI * 2), r = Gilgamesh.rr(4, 13);
        Vec3 in = new Vec3(-Math.cos(a), 0, -Math.sin(a)), round = new Vec3(-Math.sin(a), 0, Math.cos(a));
        lift(level, foot.x + Math.cos(a) * r, foot.z + Math.sin(a) * r, round.scale(Gilgamesh.rr(7, 12)).add(in.scale(4)).add(0, Gilgamesh.rr(14, 24), 0));
        if (age % 10 == 0) {
            SubCommon.sound(level, foot, SoundEvents.ELYTRA_FLYING, 2f, .5f);
            RuinNet.tremor(level, foot, .3f, 12, 24);
        }
    }

    private static void cut(ServerLevel level, Vec3 foot, Vec3 fw, LivingEntity caster) {
        Vec3 from = Gilgamesh.w(foot, fw, 2.4, 0, 2.7);
        GgNet.send(level, GgNet.EA_CUT, caster.getId(), from, fw.x, .03, fw.z, LONG);
        GgNet.send(level, GgNet.IMPACT, caster.getId(), from, 2);
        RuinNet.dust(level, foot.subtract(fw), 7, 2.2f, 40, 6, 0xB07A64);
        RuinNet.ring(level, foot, 34, 3, false, 30, 0xC9A08A);
        RuinNet.tremor(level, foot, 1, 26, 60);
        SubCommon.sound(level, foot, SoundEvents.WARDEN_SONIC_BOOM, 10f, .35f);
        SubCommon.sound(level, foot, SoundEvents.GENERIC_EXPLODE.value(), 10f, .4f);
        SubCommon.sound(level, foot, SoundEvents.ENDER_DRAGON_GROWL, 4f, .4f);
    }

    // One block of the canyon's length: the ground goes down, what was built flies, whoever is there is hit.
    private static void slice(ServerLevel level, LivingEntity caster, Vec3 foot, Vec3 fw, int f, Ruin.Cutter cut, Set<Integer> hit) {
        double half = Math.min(22, 2 + f * .7) + 1.4 * Math.sin(f * .4) + 1.1 * Math.sin(f * 1.3), deep = Math.min(17, 1.5 + f * .6) + 1.5 * Math.sin(f * .33);
        Vec3 rt = Gilgamesh.right(fw), q = Gilgamesh.w(foot, fw, f, 0, 0);
        boolean breaks = BlockRules.canBreak(level);
        for (double s = -half; breaks && s <= half; s += .5) {
            int x = Mth.floor(q.x + rt.x * s), z = Mth.floor(q.z + rt.z * s);
            if (!level.hasChunk(x >> 4, z >> 4)) {
                continue;
            }
            double u = Math.abs(s) / half;
            int top = Ruin.ground(level, x, z);
            int to = (int) Math.round(Math.min(top, foot.y + 26) - deep * Math.pow(Math.max(0, 1 - u * u), .6) + (Ruin.noise(x * .9, 0, z * .9, 7) - .5) * 1.3);
            if (to < top) {
                if (SubCommon.RANDOM.nextFloat() < .05f) {
                    lift(level, x, z, new Vec3(rt.x * s * Gilgamesh.rr(.9, 2) + fw.x * Gilgamesh.rr(8, 30), Gilgamesh.rr(9, 26),
                            rt.z * s * Gilgamesh.rr(.9, 2) + fw.z * Gilgamesh.rr(6, 26)));
                }
                cut.add(x, z, to);
            }
        }
        for (LivingEntity t : Combat.inRadius(level, q.add(0, 4, 0), half + 12, caster)) {
            Vec3 d = t.position().subtract(q);
            if (Math.abs(d.x * rt.x + d.z * rt.z) > half + 1 || Math.abs(d.x * fw.x + d.z * fw.z) > 1.2 || d.y > 22 || d.y < -22 || !hit.add(t.getId())) {
                continue;
            }
            Vec3 c = Combat.center(t);
            Gilgamesh.hitstop(t, 4);
            GgNet.dust(level, c, GgNet.BALL, 30, GgNet.RED_BLACK, 14, .3, 1, 1, 0, 0);
            Combat.hurt(caster, t, Gilgamesh.frac(.42));
            Combat.push(t, fw, 3.2, .7);
            Stun.apply(t, 30);
        }
        if (f % 9 == 0) {
            for (int k = -1; k <= 1; k += 2) {
                GgNet.dust(level, q.add(rt.scale(k * (half + 1.5))), GgNet.BALL, 2, GgNet.EARTH, 12, 6, 2.6, .5, 0, .6);
            }
        }
    }

    private static void arrive(ServerLevel level, LivingEntity caster, Vec3 foot, Vec3 fw) {
        Vec3 e = Gilgamesh.w(foot, fw, END, 0, 0);
        GgNet.send(level, GgNet.IMPACT, caster.getId(), e.add(0, 9, 0), 3);
        GgNet.dust(level, e, GgNet.RING, 110, GgNet.EARTH, 30, 8, 2.6, .5, 26, .4);
        GgNet.blast(level, e, 45, GgNet.MIX, GgNet.EA, false, 4.6);
        RuinNet.ring(level, e, 110, 8, false, 52, 0xC9A08A);
        RuinNet.quake(level, e, 1, false, 0);
        RuinNet.tremor(level, e, 1.2f, 24, 100);
        Ruin.bowl(level, e.x, e.z, 40, 20, 16, 0, Ruin.opts().base(foot.y));
        if (BlockRules.canBreak(level)) {
            for (int i = 0; i < 110; i++) {
                double a = Gilgamesh.rr(0, Math.PI * 2), r = Gilgamesh.rr(6, 38), p = Gilgamesh.rr(16, 40);
                lift(level, e.x + Math.cos(a) * r, e.z + Math.sin(a) * r, new Vec3(Math.cos(a) * p, Gilgamesh.rr(12, 36), Math.sin(a) * p));
            }
        }
        for (LivingEntity t : Combat.inRadius(level, e, 44, caster)) {
            double u = Math.min(1, t.position().distanceTo(e) / 44);
            Combat.hurt(caster, t, Gilgamesh.frac(.20 - .13 * u));
            Combat.pushFrom(t, e, 3 - 1.5 * u, 1.1);
            Stun.apply(t, 28);
        }
        SubCommon.sound(level, e, SoundEvents.GENERIC_EXPLODE.value(), 12f, .35f);
        SubCommon.sound(level, e, SoundEvents.LIGHTNING_BOLT_THUNDER, 10f, .4f);
    }

    // The tear drags what is loose, and whoever is near, into it.
    private static void pull(ServerLevel level, LivingEntity caster, Vec3 mid, Vec3 fw, int age) {
        for (int i = 0; i < 2; i++) {
            double f = Gilgamesh.rr(-44, 40), s = (SubCommon.RANDOM.nextBoolean() ? -1 : 1) * Gilgamesh.rr(6, 27);
            Vec3 a = Gilgamesh.w(mid, fw, f, s, 0), d = Gilgamesh.w(mid, fw, f * .8, 0, 0).subtract(a);
            lift(level, a.x, a.z, new Vec3(d.x * .8, Gilgamesh.rr(16, 26), d.z * .8));
        }
        if (age % 10 != 0) {
            return;
        }
        for (LivingEntity t : Combat.inRadius(level, mid, 60, caster)) {
            Vec3 r = t.position().subtract(mid);
            double f = r.x * fw.x + r.z * fw.z;
            if (Math.abs(f) > 54) {
                continue;
            }
            Vec3 line = Gilgamesh.w(mid, fw, f, 0, 0), d = line.subtract(t.position());
            double far = Math.hypot(d.x, d.z);
            if (far < 27) {
                Combat.push(t, d, far > 2 ? .55 : 0, .35);
                if (far < 9) {
                    Combat.hurt(caster, t, Gilgamesh.frac(.008));
                }
            }
        }
    }
}
