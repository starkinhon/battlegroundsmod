// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.toji;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.DomainSpace;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NrCommon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

// Toji at a divine soul's scale, for the villains' tournament video (Stark 2026-12-06: "o que muda nele é a escala, ele
// alcança bem mais longe, destrói mais; no corpo a corpo ele apanha"). The end-game boss's kit (Toji) with the same
// moves, poses, sounds and effects, cut down to a divine soul's reach (escala-destruicao: common craters ~10, specials
// 20-30, the ult ~30): the spin to 24 instead of 64, the chain to 26 instead of 60, the lines to 40-60 instead of
// 100-140. And the divine rules of the tournament: no warning on the ground (the ult's shadow is gone), no screen effect
// (every quake without its impact frame, only the tremor), and no half damage while he runs a move. Only
// boss/TojiDivinoEntity uses it; the boss (Toji) is untouched.
public final class TjDivino {
    public static final String ID = "toji_divino";

    private TjDivino() {
    }

    public static Power create() {
        return new Power(ID, Toji.COLOR, 1.4f, List.of(
                new Ability(220, 0, TjDivino::sumico),
                new Ability(380, 0, TjDivino::nuvem),
                new Ability(560, 0, TjDivino::corrente),
                new Ability(1000, 0, TjDivino::cacador),
                new Ability(320, 0, TjDivino::lanca)),
                Arrays.asList());
    }

    private static int dirCode(double dx, double dz) {
        return Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? 0 : 1) : (dz > 0 ? 2 : 3);
    }

    // ================= Z: Sumiço =================
    // Six hops round the target 9-16 out, a crater of 4 at each, the 7th at the back: the kick's wind cuts a line of 50.

    static boolean sumico(LivingEntity caster, ServerLevel level) {
        LivingEntity target = NrCommon.target(caster, 40);
        if (target == null) {
            SubCommon.warn(caster, "no_target");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 start = caster.position();
        int street = Toji.base(caster);
        SubCommon.pose(caster, "nr.salto");
        Vec3[] hops = new Vec3[6];
        double a0 = Toji.RNG.nextDouble() * Mth.TWO_PI, turn = Toji.RNG.nextBoolean() ? 1 : -1;
        int[] hi = {0};
        Vec3[] kickDir = {null};
        Vec3[] behind = {null};
        Tasks.add(age -> {
            if (guard.broken() || !caster.isAlive()) {
                caster.setInvisible(false);
                return true;
            }
            SubCommon.busy(caster, 3);
            if (age < 5) {
                Toji.still(caster);
                return false;
            }
            if (age == 5) {
                caster.setInvisible(true);
                Intangible.hold(caster, 40);
                Ruin.bowl(level, start.x, start.z, 3, 1, 3, 0, Ruin.opts().rim(0.1));
                RuinNet.ring(level, start, 16, 2, false, 18, Toji.DUST_LIGHT);
                Toji.dust(level, start, 4, 3, 32);
                SubCommon.sound(level, start, SoundEvents.GENERIC_EXPLODE.value(), 1.4f, 1.4f);
                Vec3 tc = target.position();
                for (int i = 0; i < 6; i++) {
                    double a = a0 + turn * i * Mth.TWO_PI / 6 + (Toji.RNG.nextDouble() - 0.5) * 0.5, r = 9 + Toji.RNG.nextDouble() * 7;
                    int x = Mth.floor(tc.x + Math.cos(a) * r), z = Mth.floor(tc.z + Math.sin(a) * r);
                    int g = level.hasChunk(x >> 4, z >> 4) ? Ruin.ground(level, x, z) : street;
                    hops[i] = new Vec3(x + 0.5, g + 1, z + 0.5);
                }
                Toji.send(level, TjNet.GHOST, caster.getId(), start, Vec3.ZERO, caster.getYRot(), 0, 0);
                return false;
            }
            int t = age - 5;
            if (hi[0] < 6) {
                if (t % 4 == 0) {
                    Vec3 p = hops[hi[0]];
                    caster.teleportTo(p.x, p.y, p.z);
                    caster.setDeltaMovement(Vec3.ZERO);
                    Ruin.bowl(level, p.x, p.z, 4, 3, 4, 0, Ruin.opts().rim(0.1).seed(hi[0] + 3));
                    RuinNet.ring(level, p, 14, 1.6, false, 16, Toji.DUST_LIGHT);
                    Toji.dust(level, p, 5, 4, 40);
                    RuinNet.tremor(level, p, 0.3, 30, 20);
                    RuinNet.quake(level, p, 0.5, false, 0xFFFFFF);
                    SubCommon.sound(level, p, SoundEvents.GENERIC_EXPLODE.value(), 1.8f, 1.2f);
                    SubCommon.sound(level, p, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2f, 0.6f);
                    Vec3 next = hi[0] < 5 ? hops[hi[0] + 1] : target.position();
                    Toji.send(level, TjNet.GHOST, caster.getId(), p, Vec3.ZERO, Toji.yaw(next.subtract(p)), hi[0] % 2, 0);
                    hi[0]++;
                }
                return false;
            }
            if (behind[0] == null) {
                Vec3 look = SubCommon.flat(target.getLookAngle());
                look = look.lengthSqr() < 1.0E-4 ? Toji.flatDir(caster.position(), target.position(), caster) : look.normalize();
                behind[0] = target.position().subtract(look.scale(1.8));
                kickDir[0] = look;
                caster.teleportTo(behind[0].x, target.getY(), behind[0].z);
                caster.setDeltaMovement(Vec3.ZERO);
                caster.setInvisible(false);
                Toji.face(caster, look);
                SubCommon.pose(caster, "nr.chute_giro");
                SubCommon.sound(level, behind[0], SoundEvents.ENDERMAN_TELEPORT, 1.2f, 0.5f);
                return false;
            }
            int k = t - 24;
            Toji.still(caster);
            Toji.face(caster, kickDir[0]);
            if (k < 3) {
                return false;
            }
            Vec3 from = caster.position().add(kickDir[0].scale(1.2));
            Vec3 to = from.add(kickDir[0].scale(50));
            boolean hitTarget = false;
            for (LivingEntity e : Toji.line(level, caster.position(), caster.position().add(kickDir[0].scale(4.5)), 1.6, caster.getY() - 1, caster.getY() + 3.5, caster)) {
                Toji.hurt(caster, e, 40);
                Toji.stun(caster, e, 25);
                Combat.push(e, kickDir[0], 3.0, 0.5);
                Toji.hitFx(level, e);
                hitTarget |= e == target;
            }
            Ruin.trench(level, from, to, 2.4, 1, 12, 0, Ruin.opts().base(Toji.base(caster)).lip(0).seed(7));
            RuinNet.debrisLine(level, from, to, 36, 1.1);
            RuinNet.ring(level, from, 18, 1.6, false, 14, Toji.DUST_LIGHT);
            Toji.dust(level, from, 4, 3, 28);
            RuinNet.quake(level, from, 1.0, false, 0xFFFFFF);
            SubCommon.sound(level, from, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3f, 0.4f);
            SubCommon.sound(level, from, SoundEvents.GENERIC_EXPLODE.value(), 2.5f, 0.7f);
            for (int i = 1; i <= 4; i++) {
                Vec3 q = from.add(kickDir[0].scale(i * 12));
                Tasks.later(i * 3, () -> Toji.dust(level, q, 5, 4, 40));
            }
            for (LivingEntity e : Toji.line(level, from.add(kickDir[0].scale(4)), from.add(kickDir[0].scale(20)), 2.0, caster.getY() - 2, caster.getY() + 5, caster)) {
                if (e != target || !hitTarget) {
                    Toji.hurt(caster, e, 22);
                    Combat.push(e, kickDir[0], 1.6, 0.4);
                }
            }
            Intangible.free(caster);
            return true;
        }, () -> caster.setInvisible(false));
        return true;
    }

    // ================= X: Nuvem Brincalhona =================
    // The spin cuts the tops off round him to 24, the slam opens a furrow of 40, the typhoon pulls in from 20 and lets go
    // in a crater of 12.

    static boolean nuvem(LivingEntity caster, ServerLevel level) {
        LivingEntity target = NrCommon.target(caster, 30);
        if (target == null) {
            SubCommon.warn(caster, "no_target");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 c = caster.position();
        int street = Toji.base(caster);
        Toji.weapon(caster, new ItemStack(ModItems.PLAYFUL_CLOUD.get()));
        SubCommon.pose(caster, "nuvem.forte_carga");
        SubCommon.sound(level, c, SoundEvents.CHAIN_PLACE, 2f, 0.6f);
        Vec3 dir0 = Toji.flatDir(c, target.position(), caster);
        Toji.face(caster, dir0);
        Vec3[] slamDir = {dir0};
        float[] spin = {Toji.yaw(dir0)};
        Tasks.add(age -> {
            if (guard.broken() || !caster.isAlive()) {
                caster.setNoGravity(false);
                Toji.weapon(caster, Toji.spear());
                return true;
            }
            // ---- 1. the spin ----
            if (age < 30) {
                Toji.still(caster);
                if (age == 7) {
                    SubCommon.pose(caster, "nuvem.combo3");
                    double a0 = Math.atan2(dir0.z, dir0.x);
                    Ruin.shear(level, c.x, c.z, 6, 22, a0, -Mth.TWO_PI, street + 3, 0.16, 8, 0);
                    RuinNet.ring(level, c.add(0, 4, 0), 30, 2.5, true, 14, 0xD8D4DC);
                    RuinNet.ring(level, c, 24, 2.5, false, 24, Toji.DUST_LIGHT);
                    RuinNet.tremor(level, c, 0.4, 40, 30);
                    RuinNet.quake(level, c, 1.0, false, 0xFFFFFF);
                    SubCommon.sound(level, c, SoundEvents.PLAYER_ATTACK_SWEEP, 3f, 0.5f);
                    SubCommon.sound(level, c, SoundEvents.WARDEN_SONIC_BOOM, 1.2f, 1.6f);
                }
                if (age >= 7 && age <= 17) {
                    spin[0] -= 36;
                    caster.setYRot(spin[0]);
                    caster.setYBodyRot(spin[0]);
                    caster.setYHeadRot(spin[0]);
                }
                if (age == 9) {
                    for (LivingEntity e : Toji.near(level, c, 24, 4, 40, caster)) {
                        double r = Math.hypot(e.getX() - c.x, e.getZ() - c.z);
                        double cut = street + 1 + 3 + 0.16 * r;
                        if (r <= 5) {
                            Toji.hurt(caster, e, 30);
                            Combat.pushFrom(e, c, 1.4, 0.5);
                            Toji.hitFx(level, e);
                        } else if (e.getY() < cut + 1.5 && e.getY() + e.getBbHeight() > cut - 0.5) {
                            Toji.hurt(caster, e, 26);
                            Toji.stun(caster, e, 25);
                            Combat.pushFrom(e, c, 1.0, 0.4);
                            Toji.hitFx(level, e);
                        }
                    }
                }
                if (age == 29) {
                    slamDir[0] = Toji.flatDir(c, target.position(), caster);
                    Toji.face(caster, slamDir[0]);
                    SubCommon.pose(caster, "nuvem.forte_golpe");
                    SubCommon.sound(level, c, SoundEvents.PLAYER_ATTACK_STRONG, 2f, 0.5f);
                }
                return false;
            }
            // ---- 2. the leap and the slam ----
            if (age < 56) {
                int t = age - 30;
                Toji.face(caster, slamDir[0]);
                if (t < 9) {
                    Toji.hold(caster, c.add(0, 8 * Math.sin(t / 9.0 * Math.PI / 2), 0));
                    return false;
                }
                if (t < 12) {
                    Toji.hold(caster, c.add(0, 8 * (1 - (t - 9) / 3.0), 0));
                    return false;
                }
                caster.setNoGravity(false);
                Toji.still(caster);
                if (t == 12) {
                    caster.setPos(c.x, c.y, c.z);
                    Vec3 A = c.add(slamDir[0].scale(1.5));
                    Vec3 B = c.add(slamDir[0].scale(40));
                    Ruin.trench(level, A, B, 4, 4, 9, 0, Ruin.opts().base(street).seed(3));
                    Ruin.fissures(level, A.x, A.z, 4, 18, 2, 0, 3, Ruin.opts().width(0.07).seed(8));
                    RuinNet.de(caster, () -> RuinNet.dust(level, A, 9, 7, 50, 8, Toji.DUST));
                    RuinNet.ring(level, A, 36, 4, false, 30, Toji.DUST_LIGHT);
                    RuinNet.tremor(level, A, 1.0, 40, 45);
                    RuinNet.quake(level, A, 1.6, false, 0xFFFFFF);
                    RuinNet.debrisLine(level, A, B, 40, 1.0);
                    SubCommon.sound(level, A, SoundEvents.GENERIC_EXPLODE.value(), 3.5f, 0.5f);
                    SubCommon.sound(level, A, SoundEvents.ANVIL_LAND, 3f, 0.5f);
                    for (LivingEntity e : Toji.line(level, A, B, 3.0, street - 4, street + 10, caster)) {
                        Toji.hurt(caster, e, 42);
                        Toji.stun(caster, e, 25);
                        Combat.push(e, slamDir[0], 0.6, 0.9);
                        Toji.hitFx(level, e);
                    }
                }
                if (t == 25) {
                    SubCommon.pose(caster, "db.mao_alto");
                }
                return false;
            }
            // ---- 3. the typhoon ----
            if (age < 92) {
                Toji.still(caster);
                spin[0] += 40;
                caster.setYBodyRot(spin[0]);
                if (age % 4 == 0) {
                    SubCommon.sound(level, c, SoundEvents.PLAYER_ATTACK_SWEEP, 2.2f, 0.4f + (age - 56) / 60f);
                }
                if (age % 3 == 0) {
                    double a = Toji.RNG.nextDouble() * Mth.TWO_PI, r = 5 + Toji.RNG.nextDouble() * 15;
                    int x = Mth.floor(c.x + Math.cos(a) * r), z = Mth.floor(c.z + Math.sin(a) * r);
                    int g = level.hasChunk(x >> 4, z >> 4) ? Ruin.ground(level, x, z) : street;
                    RuinNet.de(caster, () -> RuinNet.dust(level, new Vec3(x + 0.5, g + 1, z + 0.5), 4 + Toji.RNG.nextDouble() * 3, 5, 32, 6, Toji.DUST));
                }
                if (age % 10 == 0) {
                    RuinNet.quake(level, c, 0.5, false, 0xFFFFFF);
                    RuinNet.debris(level, c, 14, 10, 0, 10, 0.9);
                }
                for (LivingEntity e : Toji.near(level, c, 20, 6, 30, caster)) {
                    Vec3 in = c.subtract(e.position());
                    Vec3 flat = SubCommon.flat(in);
                    double r = flat.length();
                    if (r < 2) {
                        continue;
                    }
                    Vec3 n = flat.scale(1 / r), tan = new Vec3(-n.z, 0, n.x);
                    Vec3 v = n.scale(0.26).add(tan.scale(0.18)).add(0, 0.05, 0);
                    e.setDeltaMovement(e.getDeltaMovement().scale(0.6).add(v));
                    e.hurtMarked = true;
                }
                return false;
            }
            if (age == 92) {
                Toji.still(caster);
                Ruin.bowl(level, c.x, c.z, 12, 4, 9, 0, Ruin.opts().rim(0.4).base(street).seed(5));
                RuinNet.de(caster, () -> RuinNet.dust(level, c, 18, 10, 80, 10, Toji.DUST));
                RuinNet.ring(level, c, 50, 5, false, 36, Toji.DUST_LIGHT);
                RuinNet.ring(level, c.add(0, 4, 0), 36, 3, true, 20, 0xFFFFFF);
                RuinNet.tremor(level, c, 1.4, 40, 55);
                Tasks.later(8, () -> RuinNet.tremor(level, c, 0.8, 26, 40));
                RuinNet.quake(level, c, 2.0, false, 0xFFFFFF);
                RuinNet.debris(level, c, 14, 24, 0, 60, 1.1);
                SubCommon.sound(level, c, SoundEvents.GENERIC_EXPLODE.value(), 4.5f, 0.4f);
                SubCommon.sound(level, c, SoundEvents.WARDEN_SONIC_BOOM, 2.5f, 0.6f);
                for (LivingEntity e : Toji.near(level, c, 14, 6, 30, caster)) {
                    double r = Math.hypot(e.getX() - c.x, e.getZ() - c.z);
                    Toji.hurt(caster, e, (float) Math.max(25, 50 - r * 1.8));
                    Toji.stun(caster, e, 25);
                    Combat.pushFrom(e, c, 2.0, 0.9);
                    Toji.hitFx(level, e);
                }
                return false;
            }
            Toji.still(caster);
            if (age < 100) {
                return false;
            }
            Toji.weapon(caster, Toji.spear());
            return true;
        }, () -> {
            caster.setNoGravity(false);
            Toji.weapon(caster, Toji.spear());
        });
        return true;
    }

    // ================= C: Corrente de Mil Milhas =================
    // The fan out to 26 (the boss's 60): the same timing, the cut 3 over the street up to 22.

    private static final double CHAIN_MAX = 26;
    private static final double CHAIN_CUT = 22;
    private static final int CHAIN_END = 160;

    static boolean corrente(LivingEntity caster, ServerLevel level) {
        LivingEntity target = NrCommon.target(caster, 34);
        if (target == null) {
            SubCommon.warn(caster, "no_target");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 c = caster.position();
        int street = Toji.base(caster);
        int cutY = street + 3;
        int fan = caster.getId();
        Toji.weapon(caster, ItemStack.EMPTY);
        SubCommon.pose(caster, "db.lanca_alto");
        SubCommon.sound(level, c, SoundEvents.CHAIN_PLACE, 2.5f, 0.5f);
        double[] th = {Math.atan2(target.getZ() - c.z, target.getX() - c.x) + 2.4};
        Ruin.Cutter cut = Ruin.cutter(level);
        Map<Integer, Long> hitAt = new HashMap<>();
        Runnable end = () -> {
            Toji.send(level, TjNet.FAN, fan, c, Vec3.ZERO, 0, 0, 0);
            cut.close();
            Toji.weapon(caster, Toji.spear());
        };
        Tasks.add(age -> {
            if (guard.broken() || !caster.isAlive() || age > CHAIN_END) {
                end.run();
                return true;
            }
            Toji.still(caster);
            caster.setPos(c.x, caster.getY(), c.z);
            double t = age / 20.0, om, R;
            if (age < 22) {
                om = 6.5 * Toji.smooth(age / 12.0);
                R = 3 + 3 * Toji.smooth(age / 20.0);
            } else if (age < 70) {
                double k = Toji.smooth((age - 22) / 48.0);
                om = 6.5 - 2.4 * k;
                R = 6 + (CHAIN_MAX - 6) * k;
            } else if (age < 134) {
                om = 4.1;
                R = CHAIN_MAX + Math.sin(t * 3) * 1.0;
            } else {
                double k = Toji.smooth((age - 134) / 26.0);
                om = 4.1 * (1 - k) + 1;
                R = CHAIN_MAX * (1 - k) + 2;
            }
            double prev = th[0];
            th[0] += om / 20;
            double sy = 3.2 + Math.sin(th[0] * 2) * 1.2 + (R < 12 ? (12 - R) * 0.6 : 0);
            Toji.face(caster, new Vec3(Math.cos(th[0]), 0, Math.sin(th[0])));
            Toji.send(level, TjNet.FAN, fan, c, new Vec3(th[0], R, sy), 1, (float) om, 0);
            if (R > 5) {
                double da = th[0] - prev;
                for (double r = 4; r <= Math.min(R, CHAIN_CUT); r += 0.8) {
                    int steps = Math.max(1, Mth.ceil(Math.abs(da) * r / 0.8));
                    for (int s = 0; s <= steps; s++) {
                        double an = prev + da * s / steps;
                        cut.add(Mth.floor(c.x + Math.cos(an) * r), Mth.floor(c.z + Math.sin(an) * r), cutY);
                    }
                }
            }
            long now = level.getGameTime();
            for (LivingEntity e : Toji.near(level, c, R + 1.5, 3, 14, caster)) {
                double dx = e.getX() - c.x, dz = e.getZ() - c.z, r = Math.sqrt(dx * dx + dz * dz);
                if (r < 3 || e.getY() > street + 1 + 3.6 || now - hitAt.getOrDefault(e.getId(), -100L) < 16) {
                    continue;
                }
                double ang = Math.atan2(dz, dx);
                double off = Mth.wrapDegrees((ang - prev) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
                double sweep = th[0] - prev;
                if (off < -0.2 || off > sweep + 0.1) {
                    continue;
                }
                hitAt.put(e.getId(), now);
                boolean tip = r > R - 3;
                Toji.hurt(caster, e, tip ? 44 : 30);
                Toji.stun(caster, e, 25);
                Vec3 tan = new Vec3(-Math.sin(th[0]), 0, Math.cos(th[0]));
                Combat.push(e, tan.add(dx / r * 0.6, 0, dz / r * 0.6), 2.0, 0.6);
                Toji.hitFx(level, e);
            }
            if (Math.floor(prev / Mth.TWO_PI) != Math.floor(th[0] / Mth.TWO_PI) && R > 12) {
                RuinNet.ring(level, c.add(0, 3, 0), R + 4, 2.5, true, 14, 0xCFCBD6);
                RuinNet.ring(level, c, R + 6, 3, false, 24, Toji.DUST_LIGHT);
                RuinNet.tremor(level, c, 0.3, 50, R + 6);
            }
            if (R > 12 && age % 3 == 0) {
                double a = th[0] - 0.3 - Toji.RNG.nextDouble() * 0.8, r = R * (0.4 + Toji.RNG.nextDouble() * 0.6);
                RuinNet.de(caster, () -> RuinNet.dust(level, new Vec3(c.x + Math.cos(a) * r, street + 1, c.z + Math.sin(a) * r), 4 + Toji.RNG.nextDouble() * 3, 4, 40, 6, Toji.DUST));
            }
            if (age % 5 == 0) {
                Vec3 tipAt = new Vec3(c.x + Math.cos(th[0]) * R, c.y + sy, c.z + Math.sin(th[0]) * R);
                SubCommon.sound(level, tipAt, SoundEvents.PLAYER_ATTACK_SWEEP, 2.2f, 0.5f + (float) (om / 13));
                SubCommon.sound(level, c, SoundEvents.CHAIN_HIT, 1.5f, 0.6f);
            }
            if (age % 8 == 0) {
                RuinNet.quake(level, c, R > 12 ? 0.6 : 0.3, false, 0xFFFFFF);
            }
            return false;
        }, end);
        return true;
    }

    // ================= B: Lança Invertida do Céu =================
    // The same cut of techniques; the thrust opens a corridor of 60 and hurts along 30.

    static boolean lanca(LivingEntity caster, ServerLevel level) {
        LivingEntity target = NrCommon.target(caster, 34);
        if (target == null) {
            SubCommon.warn(caster, "no_target");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        Toji.weapon(caster, Toji.spear());
        boolean torn = DomainSpace.inside(target) || DomainSpace.inside(caster);
        if (torn) {
            DomainSpace.release(target, true);
            DomainSpace.release(caster, true);
            Vec3 at = target.position().add(0, 6, 0);
            Toji.send(level, TjNet.SHARDS, 0, at, Vec3.ZERO, 22, Toji.RNG.nextInt(1000), 0);
            SubCommon.sound(level, at, SoundEvents.GLASS_BREAK, 4f, 0.5f);
            SubCommon.sound(level, at, SoundEvents.GLASS_BREAK, 4f, 0.8f);
            SubCommon.sound(level, at, SoundEvents.WARDEN_SONIC_BOOM, 2f, 1.4f);
            RuinNet.ring(level, at, 60, 4, true, 24, 0xC9D2F0);
        }
        Vec3 start = caster.position();
        Vec3[] dir = {Toji.flatDir(start, target.position(), caster)};
        double close = Math.max(0, caster.distanceTo(target) - 3.2);
        Tasks.add(age -> {
            if (guard.broken() || !caster.isAlive()) {
                return true;
            }
            if (age < 5) {
                Vec3 p = start.add(dir[0].scale(close * Toji.smooth((age + 1) / 5.0)));
                caster.setPos(p.x, caster.getY(), p.z);
                Toji.still(caster);
                Toji.face(caster, dir[0]);
                if (age == 3) {
                    SubCommon.pose(caster, "sub.estocada");
                    SubCommon.sound(level, p, SoundEvents.TRIDENT_RIPTIDE_1.value(), 2f, 0.7f);
                }
                return false;
            }
            Toji.still(caster);
            Toji.face(caster, dir[0]);
            if (age != 6) {
                return age >= 18;
            }
            int street = Toji.base(caster);
            Vec3 A = caster.position().add(dir[0].scale(1.2));
            Vec3 B = A.add(dir[0].scale(60));
            for (LivingEntity e : Toji.line(level, A, A.add(dir[0].scale(30)), 2.6, caster.getY() - 2, caster.getY() + 5, caster)) {
                boolean close1 = e.distanceTo(caster) < 8;
                Toji.hurt(caster, e, close1 ? 46 : 24);
                if (close1) {
                    PowerLogic.seal(e, 50);
                    List<MobEffectInstance> good = new ArrayList<>();
                    for (MobEffectInstance fx : e.getActiveEffects()) {
                        if (fx.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL) {
                            good.add(fx);
                        }
                    }
                    good.forEach(fx -> e.removeEffect(fx.getEffect()));
                }
                Toji.stun(caster, e, 25);
                Combat.push(e, dir[0], 2.2, 0.4);
                Toji.hitFx(level, e);
            }
            Ruin.trench(level, A, B, 4.5, 2, 10, 0, Ruin.opts().base(street).lip(1).seed(12));
            RuinNet.debrisLine(level, A, B, 40, 1.2);
            RuinNet.tremor(level, A, 0.7, 50, 40);
            RuinNet.quake(level, A, 1.3, false, 0xFFFFFF);
            RuinNet.ring(level, A.add(0, 2, 0), 22, 1.6, true, 12, 0xEEF0F4);
            SubCommon.sound(level, A, SoundEvents.TRIDENT_THROW.value(), 3f, 0.5f);
            SubCommon.sound(level, A, SoundEvents.WARDEN_SONIC_BOOM, 2f, 1.2f);
            for (int i = 0; i < 6; i++) {
                Vec3 q = A.add(dir[0].scale(60 * i / 6.0));
                double R = 4.5 + i * 0.6;
                Tasks.later(1 + i * 2, () -> Toji.dust(level, q, R, 5, 44));
            }
            return false;
        });
        return true;
    }

    // ================= V: Caçador de Feiticeiros (ult) =================
    // Back off 28, run it, leap 40 and come down spear first: a crater of 14, cracks to 36, the buildings round it (up to
    // 3, 14-28 out) topple outward. No shadow on the ground.

    static boolean cacador(LivingEntity caster, ServerLevel level) {
        LivingEntity target = NrCommon.target(caster, 60);
        if (target == null) {
            SubCommon.warn(caster, "no_target");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        Toji.weapon(caster, Toji.spear());
        Vec3 away = Toji.flatDir(target.position(), caster.position(), caster);
        Vec3 from = caster.position();
        Vec3 start = from;
        for (double turn : new double[] {0, 25, -25, 50, -50}) {
            Vec3 d = away.yRot((float) Math.toRadians(turn));
            Vec3 spot = target.position().add(d.scale(28));
            int x = Mth.floor(spot.x), z = Mth.floor(spot.z);
            if (!level.hasChunk(x >> 4, z >> 4)) {
                continue;
            }
            int g = Ruin.ground(level, x, z);
            if (Math.abs(g - target.getY()) < 16 && level.getFluidState(new BlockPos(x, g, z)).isEmpty()) {
                start = new Vec3(x + 0.5, g + 1, z + 0.5);
                break;
            }
        }
        Vec3 S = start;
        caster.teleportTo(S.x, S.y, S.z);
        caster.setDeltaMovement(Vec3.ZERO);
        SubCommon.sound(level, from, SoundEvents.ENDERMAN_TELEPORT, 1.5f, 0.5f);
        Toji.send(level, TjNet.GHOST, caster.getId(), from, Vec3.ZERO, caster.getYRot(), 0, 0);
        SubCommon.pose(caster, "jj.dash_charge");
        com.starkinhon.battlegroundsmod.combat.UltPrep.hold(caster, 16);
        Vec3[] jump = {null};
        Vec3[] land = {null};
        Vec3[] runDir = {null};
        Set<Integer> runHit = new HashSet<>();
        Tasks.add(age -> {
            if (guard.broken() || !caster.isAlive()) {
                caster.setNoGravity(false);
                return true;
            }
            if (age < 16) {
                Toji.still(caster);
                Toji.face(caster, Toji.flatDir(S, target.position(), caster));
                if (age % 4 == 0) {
                    Toji.dust(level, S, 3, 2, 22);
                    RuinNet.quake(level, S, 0.3, false, 0xFFFFFF);
                }
                if (age == 1) {
                    RuinNet.ring(level, S, 20, 2.5, false, 22, Toji.DUST_LIGHT);
                    SubCommon.sound(level, S, SoundEvents.WARDEN_HEARTBEAT, 3f, 0.6f);
                }
                return false;
            }
            if (age == 16) {
                com.starkinhon.battlegroundsmod.combat.UltPrep.done(caster);
                Vec3 tg = target.position();
                runDir[0] = Toji.flatDir(S, tg, caster);
                double L = Math.max(8, Math.hypot(tg.x - S.x, tg.z - S.z) - 6);
                jump[0] = S.add(runDir[0].scale(L));
                Ruin.bowl(level, S.x, S.z, 4, 2, 3, 0, Ruin.opts().rim(0.15));
                Ruin.trench(level, S.add(runDir[0].scale(2)), jump[0], 4, 2, 10, 0, Ruin.opts().base(Math.min(S.y, tg.y) - 1).lip(1.2).seed(21));
                RuinNet.debrisLine(level, S, jump[0], 50, 1.1);
                SubCommon.pose(caster, "jj.dash_run");
                SubCommon.sound(level, S, SoundEvents.GENERIC_EXPLODE.value(), 2.5f, 0.8f);
            }
            if (age <= 30) {
                double k = (age - 16) / 14.0;
                Vec3 prev = caster.position();
                Vec3 p = S.lerp(jump[0], k);
                int x = Mth.floor(p.x), z = Mth.floor(p.z);
                double y = level.hasChunk(x >> 4, z >> 4) ? Math.min(Ruin.ground(level, x, z) + 1, Math.max(S.y, jump[0].y) + 2) : p.y;
                caster.setPos(p.x, y, p.z);
                caster.setDeltaMovement(Vec3.ZERO);
                SubCommon.busy(caster, 3);
                Toji.face(caster, runDir[0]);
                for (LivingEntity e : Toji.line(level, prev, caster.position(), 2.4, y - 2, y + 4, caster)) {
                    if (runHit.add(e.getId())) {
                        Toji.hurt(caster, e, 34);
                        Toji.stun(caster, e, 25);
                        Vec3 side = new Vec3(-runDir[0].z, 0, runDir[0].x);
                        Combat.push(e, side.scale(Math.signum((e.getX() - p.x) * side.x + (e.getZ() - p.z) * side.z + 1.0E-4)), 1.8, 0.7);
                        Toji.hitFx(level, e);
                    }
                }
                if (age % 2 == 0) {
                    Toji.dust(level, caster.position().subtract(runDir[0].scale(3)), 4.5, 4, 40);
                    RuinNet.quake(level, caster.position(), 0.6, false, 0xFFFFFF);
                }
                return false;
            }
            if (age == 31) {
                Vec3 J = caster.position();
                land[0] = target.position();
                Ruin.bowl(level, J.x, J.z, 4, 3, 3, 0, Ruin.opts().rim(0.2));
                RuinNet.ring(level, J, 18, 2.5, false, 18, Toji.DUST_LIGHT);
                RuinNet.tremor(level, J, 0.6, 40, 30);
                SubCommon.pose(caster, "jj.slam_leap");
                SubCommon.sound(level, J, SoundEvents.GENERIC_EXPLODE.value(), 2.5f, 0.9f);
                jump[0] = J;
            }
            Vec3 J = jump[0], G = land[0];
            if (age < 47) {
                double k = Toji.smooth((age - 31) / 16.0);
                Vec3 p = J.lerp(G, k).add(0, 40 * Math.sin(k * Math.PI / 2), 0);
                Toji.hold(caster, p);
                return false;
            }
            if (age < 52) {
                Toji.hold(caster, G.add(0, 40, 0));
                if (age == 50) {
                    SubCommon.pose(caster, "sub.cravar");
                }
                return false;
            }
            if (age < 59) {
                double k = Math.pow((age - 51) / 7.0, 2);
                Toji.hold(caster, G.add(0, 40 * (1 - k), 0));
                return false;
            }
            if (age == 59) {
                caster.setNoGravity(false);
                caster.setPos(G.x, G.y, G.z);
                Toji.still(caster);
                impact(caster, level, G);
                return false;
            }
            Toji.still(caster);
            return age >= 76;
        }, () -> caster.setNoGravity(false));
        return true;
    }

    private static void impact(LivingEntity caster, ServerLevel level, Vec3 G) {
        int street = Mth.floor(G.y - 0.5);
        List<int[]> blds = Toji.buildings(level, G.x, G.z, 14, 28, street, 10, 3);
        Ruin.bowl(level, G.x, G.z, 14, 7, 10, 0, Ruin.opts().rim(0.32).base(street).seed(21));
        Ruin.fissures(level, G.x, G.z, 12, 36, 2.5, 3, 5, Ruin.opts().width(0.085).seed(21));
        int seed = Toji.RNG.nextInt(1 << 20);
        for (int[] b : blds) {
            double cx = (b[0] + b[2]) * 0.5, cz = (b[1] + b[3]) * 0.5;
            double d = Math.hypot(cx - G.x, cz - G.z);
            Toji.topple(level, caster, b, street, dirCode(cx - G.x, cz - G.z), 4 + (int) Math.round((d - 14) * 0.5), seed++);
        }
        RuinNet.de(caster, () -> RuinNet.dust(level, G, 24, 14, 110, 12, 0x6A666E));
        RuinNet.de(caster, () -> RuinNet.boom(level, G.add(0, 2, 0), 12, 26, 120, 34, RuinNet.MODE_DUST, RuinNet.SHAPE_MUSHROOM, 0, 0x57535B));
        RuinNet.ring(level, G, 100, 6, false, 48, Toji.DUST_LIGHT);
        RuinNet.ring(level, G.add(0, 14, 0), 70, 3, true, 28, 0xDCD8E4);
        RuinNet.debris(level, G, 16, 28, 0, 110, 1.3);
        RuinNet.tremor(level, G, 2.0, 44, 80);
        Tasks.later(8, () -> RuinNet.tremor(level, G, 1.2, 30, 60));
        RuinNet.quake(level, G, 2.6, false, 0xFFFFFF);
        SubCommon.sound(level, G, SoundEvents.GENERIC_EXPLODE.value(), 5f, 0.3f);
        SubCommon.sound(level, G, SoundEvents.WARDEN_SONIC_BOOM, 4f, 0.5f);
        SubCommon.sound(level, G, SoundEvents.ANVIL_LAND, 4f, 0.3f);
        for (LivingEntity e : Toji.near(level, G, 16, 6, 30, caster)) {
            double r = Math.hypot(e.getX() - G.x, e.getZ() - G.z);
            float dmg = (float) (r < 5 ? 90 : Math.max(36, 90 - (r - 5) * 4.9));
            Toji.hurt(caster, e, dmg);
            Toji.stun(caster, e, 30);
            Combat.pushFrom(e, G, 1.6, 1.0);
            Toji.hitFx(level, e);
        }
    }
}
