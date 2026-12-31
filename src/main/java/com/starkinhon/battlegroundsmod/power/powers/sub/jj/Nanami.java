// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.jj;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Db;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// Nanami (SubAlma of Jujutsu, tier 7), kit remade with Stark (2026-11-27, preview forja/nanami-kit/nanami-shinjuku.js v7):
// the Ratio Technique. The 7:3 mark is now the manga's ruler (a thick black bar with ten parts, the ink splat on the 7:3
// point, "7:3" over it in the Minecraft font, a dot running and swelling as it passes the point). Criticals never flash
// on and off: one impact frame each.
// Passive Expediente: after a minute of fighting his blows weigh more (+20%).
// Z 7:3: he measures the target with his hand and the ruler shows up on them (3 s): his blow on the point is a critical
//   (2x) with the 2 s stun. Press again: he steps in and strikes it. With the cleaver in his hand the mouse's use button
//   is the first Z (client/Keybinds.zShortcut; the cleaver's plain hit no longer marks, Stark 2026-11-29).
// X Collapse (Stark 2026-11-29): aiming at the ground within reach, the crack runs straight 20 blocks ahead, the ground
//   sinks in a chain behind it and the shock along it hurts and throws up whoever is near; aiming above the ground, his
//   fist into the ground at his feet opens a 10 block bowl 3 deep with a shock wave. The wall is gone.
// C Wrapped Blade: 3 fast criticals on the 7:3 point (no need to measure first); the cloth snaps on every blow and on the
//   last it comes loose whole and flies unrolling, and the target is thrown far.
// V Overtime (one press, the preview's horaextra2): he loosens the tie round his fist, the scene goes warm, everyone near
//   gets the 7:3; he goes from target to target striking each point and ends leaping back to where he started, punching
//   the ground's 7:3 point: the area sinks and throws them up.
// B Counter of the Office: stays as it was.
// The 2 s stun of a 7:3 hit is full on bosses of his tier or weaker, shorter on stronger ones (Stark, 2026-11-11).
public final class Nanami {
    private static final int MARK = 60;
    public static final String OVERTIME_FIRST = "jj_overtime_first";
    public static final String COUNTER = "jj_nanami_counter";
    private static final int OVERTIME_RANGE = 12;
    // Who each Nanami marked with 7:3 (with Z or the cleaver; the Overtime marks everyone apart, MARKED_ALL).
    private static final Map<UUID, LivingEntity> MARKED = new HashMap<>();
    // Marks left by the cleaver's click: hitting them doesn't touch the Z's cooldown.
    private static final Set<UUID> BY_BLADE = new HashSet<>();
    // The ones the Overtime marked, per Nanami.
    private static final Map<UUID, Set<LivingEntity>> MARKED_ALL = new HashMap<>();
    // The Nanamis whose Overtime is waiting for the second V.
    private static final Set<UUID> OVERTIME_ON = new HashSet<>();

    private Nanami() {
    }

    public static Power create() {
        return new Power("nanami", 0xD9B86A, 1.05f, List.of(
                new Ability(160, 0, Nanami::ratio),
                new Ability(300, 0, Nanami::collapse),
                new Ability(200, 0, Nanami::blade),
                new Ability(900, 0, Nanami::overtime),
                new Ability(240, 0, Nanami::counterStance)));
    }

    // The stun of a blow on the 7:3 point: 2 s, full on bosses of his tier or weaker, less the stronger they are.
    static void ratioStun(LivingEntity caster, LivingEntity t) {
        int ticks = 40;
        if (JjCommon.isBoss(t)) {
            int gap = Tiers.of(caster) - Tiers.of(t);
            if (gap > 0) {
                ticks = Math.max(16, 40 - 8 * gap);
            }
        }
        Stun.apply(t, ticks, true);
    }

    // The critical (preview critFx2): flash, a gold ring, two cuts crossing, ONE impact frame and a shake.
    private static void critFx(ServerLevel level, LivingEntity t, Vec3 dir, boolean big) {
        Vec3 c = Combat.center(t);
        SubNet.send(level, Jj2Net.NANAMI_CRIT, 0, c, dir, big ? 1 : 0, 0, 0);
        // (once per blow: the blade's cuts have their own sound)
        if (MoveSound.paced(level, t, "nanami_critico", 2)) {
            MoveSound.loose(level, c, ModSounds.NANAMI_CRITICO);
        }
    }

    // The ruler on someone (ticks; 0 takes it off).
    static void ruler(ServerLevel level, LivingEntity t, int ticks) {
        SubNet.send(level, Jj2Net.NANAMI_RULER, t.getId(), t.position(), Vec3.ZERO, ticks, 0, 0);
    }

    // ---------- Z: 7:3 ----------

    private static boolean ratio(LivingEntity caster, ServerLevel level) {
        LivingEntity marked = MARKED.get(caster.getUUID());
        if (marked != null && marked.isAlive() && SubCommon.hasState(marked, JjCommon.RATIO) && marked.distanceTo(caster) < 12) {
            crit(caster, level, marked);
            return false;
        }
        LivingEntity t = JjCommon.target(caster, 14);
        if (t == null) {
            SubCommon.warn(caster, "nanami.no_target");
            return false;
        }
        SubCommon.pose(caster, "nanami.mede");
        SubCommon.busy(caster, 6);
        DbCommon.cooldown(caster, 0, 10);
        mark(caster, level, t, false);
        MoveSound.own(level, caster.position(), ModSounds.NANAMI_MEDE);
        return false;
    }

    // The use button with his cleaver (the Z's shortcut, ModPayloads.ZShortcut) only marks: with someone marked, where the
    // Z would strike the critical, it does nothing (Stark 2026-11-29: the second Z only on the Z key).
    public static boolean shortcutIdle(LivingEntity caster) {
        if (!"nanami".equals(caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).power)) {
            return false;
        }
        LivingEntity marked = MARKED.get(caster.getUUID());
        return marked != null && marked.isAlive() && SubCommon.hasState(marked, JjCommon.RATIO) && marked.distanceTo(caster) < 12;
    }

    private static void mark(LivingEntity caster, ServerLevel level, LivingEntity t, boolean blade) {
        SubCommon.setState(t, JjCommon.RATIO, MARK);
        MARKED.put(caster.getUUID(), t);
        if (blade) {
            BY_BLADE.add(caster.getUUID());
        } else {
            BY_BLADE.remove(caster.getUUID());
        }
        ruler(level, t, MARK);
        NanamiNet.cena(level, t, NanamiNet.PONTO, 0, Combat.center(t), SubCommon.flat(t.position().subtract(caster.position())), MARK, caster.getId());
        MoveSound.loose(level, t.position(), ModSounds.NANAMI_MARCA);
        watch(caster, level, t, blade);
    }

    // The mark fades without the critical: the cooldown starts then. Mobs strike it on their own.
    private static void watch(LivingEntity caster, ServerLevel level, LivingEntity t, boolean blade) {
        Tasks.add(age -> {
            if (MARKED.get(caster.getUUID()) != t) {
                return true;
            }
            if (!t.isAlive() || !SubCommon.hasState(t, JjCommon.RATIO) || !caster.isAlive()) {
                MARKED.remove(caster.getUUID());
                ruler(level, t, 0);
                NanamiNet.cena(level, t, NanamiNet.PONTO, NanamiNet.SAIU, t.position(), Vec3.ZERO, 0, 0);
                if (!blade) {
                    DbCommon.cooldown(caster, 0, 140);
                }
                return true;
            }
            if (!blade && !(caster instanceof Player) && age == 16 && t.distanceTo(caster) < 10) {
                crit(caster, level, t);
                return true;
            }
            return false;
        });
    }

    // A blow of his that lands on someone he measured (or that the Overtime marked): the point. Called from the damage
    // hook; true if it was.
    static boolean onPoint(LivingEntity caster, ServerLevel level, LivingEntity t) {
        Set<LivingEntity> all = MARKED_ALL.get(caster.getUUID());
        boolean overtime = all != null && all.contains(t);
        if ((MARKED.get(caster.getUUID()) != t && !overtime) || !SubCommon.hasState(t, JjCommon.RATIO)) {
            return false;
        }
        SubCommon.clearState(t, JjCommon.RATIO);
        ruler(level, t, 0);
        if (overtime) {
            all.remove(t);
        }
        if (MARKED.get(caster.getUUID()) == t) {
            MARKED.remove(caster.getUUID());
            if (!BY_BLADE.remove(caster.getUUID())) {
                DbCommon.cooldown(caster, 0, 160);
            }
        }
        ratioStun(caster, t);
        Vec3 dir = SubCommon.flat(t.position().subtract(caster.position()));
        critFx(level, t, dir, true);
        if (overtime) {
            NanamiNet.cena(level, caster, NanamiNet.HORA, NanamiNet.ACERTOU, Combat.center(t), dir, 0, t.getId());
        } else {
            NanamiNet.cena(level, t, NanamiNet.PONTO, NanamiNet.ACERTOU, Combat.center(t), dir, 0, 0);
        }
        return true;
    }

    private static void crit(LivingEntity caster, ServerLevel level, LivingEntity t) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        boolean overtime = SubCommon.hasState(caster, JjCommon.OVERTIME);
        Vec3 from = caster.position();
        Vec3[] at = {from};
        int step = 4;
        SubCommon.pose(caster, "nanami.critico");
        SubCommon.busy(caster, step + 8);
        JjCommon.carry(caster, step, at);
        MoveSound.own(level, caster.position(), ModSounds.NANAMI_AVANCA);
        NanamiNet.cena(level, t, NanamiNet.PONTO, NanamiNet.AVANCA, from,
                t.position().subtract(SubCommon.flat(t.position().subtract(from)).scale(1.4)).subtract(from), 0, caster.getId());
        SubNet.send(level, SubNet.DASH_TRAIL, caster.getId(), from, Vec3.ZERO, 2, 0, 0);
        Tasks.add(age -> {
            if (guard.broken() || !t.isAlive()) {
                SubCommon.cutPose(caster, "nanami.critico");
                Freeze.free(caster);
                SubNet.send(level, SubNet.DASH_TRAIL, caster.getId(), caster.position(), Vec3.ZERO, 2, 0, 1);
                return true;
            }
            Vec3 to = t.position().subtract(SubCommon.flat(t.position().subtract(from)).scale(1.4));
            at[0] = from.lerp(to, SubCommon.easeOutCubic((age + 1) / (float) step));
            SubNet.send(level, SubNet.DASH_TRAIL, caster.getId(), at[0], Vec3.ZERO, 2, 0, age >= step ? 1 : 0);
            if (age < step) {
                return false;
            }
            Freeze.free(caster);
            Vec3 dir = SubCommon.flat(t.position().subtract(caster.position()));
            NanamiNet.velho(() -> SubNet.send(level, SubNet.ARC, 0, caster.position().add(dir.scale(1.2)).add(0, 1.2, 0), dir, 1.8f, Db.GOLD, 0));
            Defense.breakGuard(t, caster);
            // The hook doubles it and stuns: it is on the point.
            Combat.hurt(caster, t, overtime ? 10 : 9);
            Combat.push(t, dir, 0.9, 0.3);
            return true;
        });
    }

    // ---------- X: Collapse ----------

    // Stark 2026-11-29: the X is two blows now, by where he aims. The ground within his reach (6 blocks): the crack
    // running ahead from the point (groundLine). Above the ground (nothing in reach): his fist into the ground at his
    // feet, the old Collapse but bigger, a 10 block bowl 3 deep opening from him with its shock wave (groundBurst). The
    // wall (hitting a facade to bring it down) is gone: it barely broke anything.
    private static final int LINE = (int) Math.round(12 * 1.7);
    private static final double BURST_R = 10;
    private static final double BURST_DEEP = 3;
    private static final int BURST_T = 9;

    private static boolean collapse(LivingEntity caster, ServerLevel level) {
        Vec3 eye = caster.getEyePosition();
        Vec3 far = eye.add(caster.getLookAngle().scale(6));
        BlockHitResult hit = level.clip(new ClipContext(eye, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return groundBurst(caster, level);
        }
        return groundLine(caster, level, hit.getLocation());
    }

    // The preview's hs(): the body's animation stops for that many ticks.
    private static void hitstop(LivingEntity e, int ticks) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(e,
                new com.starkinhon.battlegroundsmod.network.ModPayloads.Hitstop(e.getId(), ticks));
    }

    // c of the crack: 1 when nothing will break (soulsBlockDestruction off): the crack stays a while and fades on its
    // own instead of going with the blocks that would have fallen (Stark 27/11: works with destruction off too).
    private static float crackStays(ServerLevel level) {
        return BlockRules.canBreak(level) ? 0 : 1;
    }

    // The ground: the crack straight 20 blocks ahead from the 7:3 point (1.7x the 12 it was, Stark 2026-11-29), the
    // ground sinking after it block by block, and a shock along it: whoever is near a step as it breaks is hurt and
    // thrown up (it used to hurt only who sank, and the ground went down under them before it counted).
    private static boolean groundLine(LivingEntity caster, ServerLevel level, Vec3 point) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 fwd = SubCommon.flat(caster.getLookAngle());
        fwd = fwd.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0, caster.getYRot()) : fwd.normalize();
        Vec3 dir = fwd;
        Vec3 g0 = SubCommon.ground(level, point);
        int length = LINE;
        int punch = 7;
        int chain = punch + 8;
        Set<LivingEntity> hit = new HashSet<>();
        SubCommon.pose(caster, "jj.nanami_chao");
        SubCommon.busy(caster, punch + 8);
        Freeze.holdLookFree(caster, punch + 2);
        NanamiNet.cena(level, caster, NanamiNet.CHAO, 0, g0, dir, 0, 0);
        MoveSound.own(level, caster.position(), ModSounds.NANAMI_COL_ERGUE);
        Tasks.add(age -> {
            if (guard.broken() && age < punch) {
                Freeze.free(caster);
                NanamiNet.corta(level, caster, NanamiNet.CHAO);
                return true;
            }
            if (age == punch) {
                Freeze.free(caster);
                NanamiNet.cena(level, caster, NanamiNet.CHAO, NanamiNet.SOCOU, g0, dir, crackStays(level), 0);
                SubNet.send(level, Jj2Net.NANAMI_CRIT, 0, g0.add(0, 0.3, 0), dir, 1, 0, 0);
                SubNet.send(level, Jj2Net.NANAMI_CRACK, SubNet.newId(), g0.add(0, 0.03, 0), dir.scale(length), Direction.UP.get3DDataValue(), 1, crackStays(level));
                MoveSound.loose(level, g0, ModSounds.NANAMI_COL_SOCO);
                hitstop(caster, 2);
            }
            int k = age - chain;
            if (k >= 0 && k < length) {
                // one step of the chain each tick (preview: 0.055 s)
                if (k == 0) {
                    // the whole run is one sound, from the middle of its first half
                    MoveSound.loose(level, g0.add(dir.scale(7)), ModSounds.NANAMI_COL_RACHA);
                }
                Vec3 at = SubCommon.ground(level, g0.add(dir.scale(0.6 + k)));
                // the shock first, on the ground as it was (the crater sinks it right after)
                for (LivingEntity e : Combat.inRadius(level, at.add(0, 0.5, 0), 2.6, caster)) {
                    if (Math.abs(e.getY() - at.y) > 3.5 || !hit.add(e)) {
                        continue;
                    }
                    Combat.hurtMagic(caster, e, 14);
                    ratioStun(caster, e);
                    Vec3 side = SubCommon.flat(e.position().subtract(at));
                    e.setDeltaMovement(side.scale(0.35).add(0, 0.55, 0));
                    e.hurtMarked = true;
                    hitstop(e, 2);
                    if (MoveSound.paced(level, caster, "nanami_sobe", 3)) {
                        MoveSound.loose(level, e.position(), ModSounds.NANAMI_COL_SOBE);
                    }
                }
                JjCommon.crater(level, at, 1.35 + 0.25 * SubCommon.RANDOM.nextDouble(), 1.3 + 0.3 * SubCommon.RANDOM.nextDouble(), 3);
                if (k % 3 == 0) {
                    NanamiNet.velho(() -> DbCommon.screen(level, at, 24));
                }
            }
            return k >= length;
        });
        return true;
    }

    // Above the ground: his fist into the ground at his feet, the 7:3 point under him; the ground opens in a 10 block
    // bowl 3 deep, ring after ring out from him, and the shock wave with it hurts and throws out whoever it reaches (for
    // the fight up close, Stark 2026-11-29).
    private static boolean groundBurst(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 fwd = SubCommon.flat(caster.getLookAngle());
        Vec3 dir = fwd.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0, caster.getYRot()) : fwd.normalize();
        int punch = 7;
        Vec3[] c0 = {null};
        Set<LivingEntity> hit = new HashSet<>();
        SubCommon.pose(caster, "jj.nanami_chao");
        SubCommon.busy(caster, punch + 8);
        Freeze.holdLookFree(caster, punch + 2);
        SubNet.send(level, Jj2Net.NANAMI_RULER, caster.getId() + 2_000_000, SubCommon.ground(level, caster.position()).add(0, 0.04, 0),
                new Vec3(0, 1, 0), punch + 2, 2.6f, 0);
        NanamiNet.cena(level, caster, NanamiNet.RODA, 0, SubCommon.ground(level, caster.position()), dir, 0, 0);
        MoveSound.own(level, caster.position(), ModSounds.NANAMI_COL_ERGUE);
        Tasks.add(age -> {
            if (guard.broken() && age < punch) {
                Freeze.free(caster);
                NanamiNet.corta(level, caster, NanamiNet.RODA);
                return true;
            }
            if (age < punch) {
                return false;
            }
            int w = age - punch;
            if (w == 0) {
                Freeze.free(caster);
                c0[0] = SubCommon.ground(level, caster.position());
                Vec3 c = c0[0];
                NanamiNet.cena(level, caster, NanamiNet.RODA, NanamiNet.SOCOU, c, dir, crackStays(level), 0);
                SubNet.send(level, Jj2Net.NANAMI_CRIT, 0, c.add(0, 0.4, 0), dir, 1, 0, 0);
                NanamiNet.velho(() -> DbCommon.screen(level, c, 24));
                MoveSound.loose(level, c, ModSounds.NANAMI_COL_ABRE);
                hitstop(caster, 3);
                // the middle goes first, under him
                JjCommon.crater(level, c, 2.6, BURST_DEEP, 6);
            }
            Vec3 c = c0[0];
            double r0 = 1.5 + (BURST_R - 1.5) * w / (double) BURST_T;
            double r1 = 1.5 + (BURST_R - 1.5) * Math.min(1, (w + 1) / (double) BURST_T);
            // the ground breaking open along the ring
            int pits = (int) Math.ceil(r1 * Math.PI * 2 / 1.6);
            double spin = SubCommon.RANDOM.nextDouble() * Math.PI * 2;
            for (int i = 0; i < pits; i++) {
                double a = spin + i * Math.PI * 2 / pits;
                Vec3 p = SubCommon.ground(level, c.add(Math.cos(a) * r1, 1.5, Math.sin(a) * r1));
                JjCommon.crater(level, p, 1.5 + 0.3 * SubCommon.RANDOM.nextDouble(), BURST_DEEP * (1 - 0.35 * r1 / BURST_R), i % 6 == 0 ? 1 : 0);
            }
            // the shock wave with it
            for (LivingEntity e : Combat.inRadius(level, c.add(0, 0.5, 0), r1 + 0.8, caster)) {
                double d = Math.hypot(e.getX() - c.x, e.getZ() - c.z);
                if (d < r0 - 1.5 || Math.abs(e.getY() - c.y) > 3.5 || !hit.add(e)) {
                    continue;
                }
                float k = (float) (1 - 0.45 * Math.min(1, d / BURST_R));
                Combat.hurtMagic(caster, e, 16 * k);
                Stun.apply(e, 25);
                Combat.pushFrom(e, c, 1.0 * k, 0.55 * k + 0.25);
                hitstop(e, 3);
            }
            return w >= BURST_T;
        });
        return true;
    }

    // ---------- C: Wrapped Blade ----------

    private static boolean blade(LivingEntity caster, ServerLevel level) {
        LivingEntity t = JjCommon.target(caster, 4.5);
        if (t == null || t.distanceTo(caster) > 4.8) {
            SubCommon.warn(caster, "nanami.miss");
            JjCommon.shorten(caster, 2, 30);
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        int gap = 4;
        SubCommon.pose(caster, "nanami.lamina");
        SubCommon.busy(caster, gap * 3 + 4);
        Freeze.holdLookFree(caster, gap * 3 + 2);
        ruler(level, t, gap * 3 + 4);
        NanamiNet.cena(level, caster, NanamiNet.LAMINAS, 0, caster.position(), SubCommon.flat(t.position().subtract(caster.position())), 0, t.getId());
        Tasks.add(age -> {
            if (guard.broken() || !t.isAlive()) {
                SubCommon.cutPose(caster, "nanami.lamina");
                Freeze.free(caster);
                NanamiNet.corta(level, caster, NanamiNet.LAMINAS);
                ruler(level, t, 0);
                return true;
            }
            if (age == 0 || age % gap != 0) {
                return false;
            }
            int n = age / gap;
            Vec3 dir = SubCommon.flat(t.position().subtract(caster.position()));
            NanamiNet.velho(() -> SubNet.send(level, SubNet.ARC, 0, caster.position().add(dir.scale(1.2)).add(0, n == 2 ? 1.6 : 1.3, 0), dir, 1.6f + 0.2f * n, Db.GOLD, n == 2 ? 1 : 0));
            if (n == 1) {
                Defense.breakGuard(t, caster);
            }
            // Every cut lands on the point: a critical each.
            MoveSound.paced(level, t, "nanami_critico", 2);
            Combat.hurt(caster, t, 5 * 2);
            critFx(level, t, dir, n == 3);
            NanamiNet.cena(level, caster, NanamiNet.LAMINAS, n, Combat.center(t), dir, 0, t.getId());
            // The cloth snaps (and comes loose whole on the last).
            SubNet.send(level, Jj2Net.NANAMI_CLOTH, caster.getId(), DbCommon.hand(caster), dir, n == 3 ? 1 : 0, 0, 0);
            MoveSound.loose(level, t.position(), n == 1 ? ModSounds.NANAMI_LAMINA_1 : n == 2 ? ModSounds.NANAMI_LAMINA_2 : ModSounds.NANAMI_LAMINA_3);
            if (n < 3) {
                Stun.apply(t, 8);
                return false;
            }
            ratioStun(caster, t);
            Combat.push(t, dir, 2.0, 0.45);
            Freeze.free(caster);
            ruler(level, t, 0);
            return true;
        });
        return true;
    }

    // ---------- B: Counter of the Office ----------

    private static boolean counterStance(LivingEntity caster, ServerLevel level) {
        SubCommon.pose(caster, "nanami.guarda");
        // 1.2 s (test with friends, 2026-11-25: 1 s was too tight to read).
        SubCommon.busy(caster, 24);
        SubCommon.setState(caster, COUNTER, 24);
        NanamiNet.cena(level, caster, NanamiNet.CONTRA, 0, caster.position(), SubCommon.flat(caster.getLookAngle()), 0, 0);
        SubNet.send(level, SubNet.GUARD, caster.getId(), caster.position(), Vec3.ZERO, 1, 0, 0);
        MoveSound.own(level, caster.position(), ModSounds.NANAMI_GUARDA);
        SubCommon.Guard guard = SubCommon.guard(caster);
        Tasks.add(age -> {
            boolean on = SubCommon.hasState(caster, COUNTER) && !guard.broken();
            SubNet.send(level, SubNet.GUARD, caster.getId(), caster.position(), Vec3.ZERO, on ? 1 : 0, 0, on ? 0 : 1);
            if (!on) {
                NanamiNet.cena(level, caster, NanamiNet.CONTRA, NanamiNet.BAIXOU, caster.position(), Vec3.ZERO, 0, 0);
                if (age >= 23) {
                    JjCommon.shorten(caster, PowerData.SLOT_EXTRA, 100);
                }
                return true;
            }
            return false;
        });
        return true;
    }

    // A blow caught on the cloth: he answers on the 7:3 point. Called from the damage hook.
    static void counter(LivingEntity nanami, ServerLevel level, LivingEntity enemy) {
        SubCommon.clearState(nanami, COUNTER);
        Vec3 c = Combat.center(nanami).add(SubCommon.flat(enemy.position().subtract(nanami.position())).normalize().scale(0.6));
        NanamiNet.velho(() -> DbCommon.hit(level, c, 0.9f, Db.WHITE));
        NanamiNet.cena(level, nanami, NanamiNet.CONTRA, NanamiNet.APAROU, c, SubCommon.flat(enemy.position().subtract(nanami.position())), 0, enemy.getId());
        MoveSound.loose(level, c, ModSounds.NANAMI_BLOQUEIA);
        SubCommon.pose(nanami, "nanami.resposta");
        Tasks.later(3, () -> {
            if (!enemy.isAlive() || enemy.distanceTo(nanami) > 7) {
                return;
            }
            Vec3 dir = SubCommon.flat(enemy.position().subtract(nanami.position()));
            NanamiNet.velho(() -> SubNet.send(level, SubNet.ARC, 0, nanami.position().add(dir.scale(1.2)).add(0, 1.2, 0), dir, 1.8f, Db.GOLD, 0));
            Defense.breakGuard(enemy, nanami);
            Combat.hurt(nanami, enemy, 14);
            ratioStun(nanami, enemy);
            critFx(level, enemy, dir, true);
            NanamiNet.cena(level, nanami, NanamiNet.CONTRA, NanamiNet.RESPONDEU, Combat.center(enemy), dir, 0, enemy.getId());
            Combat.push(enemy, dir, 1.3, 0.4);
        });
    }


    // ---------- V: Overtime ----------

    // The new Overtime of the approved preview (horaextra2, Stark 2026-11-29: the game still had the old one, two presses
    // and the leap alone). One V plays it all: he loosens the tie and wraps it round his fist, the scene goes warm and
    // everyone near gets the 7:3 one after the other; then he goes from target to target striking each point (a
    // critical each, the last one bigger), and ends leaping back to where he started and punching the ground's 7:3
    // point: the area sinks and throws them up. No crack on the ground (the preview: "o chao ja afunda").
    private static final int OT_TIE = 32;
    private static final int OT_DASH = 3;
    private static final int OT_STRIKE = 4;
    private static final int OT_AIR = 9;
    private static final int OT_MOST = 8;

    private static boolean overtime(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        UUID id = caster.getUUID();
        int life = OT_TIE + OT_MOST * (OT_STRIKE + 1) + OT_AIR + 60;
        SubCommon.setState(caster, JjCommon.OVERTIME, life);
        OVERTIME_ON.add(id);
        MARKED_ALL.put(id, new HashSet<>());
        Vec3 start = caster.position();
        Vec3[] at = {start};
        SubCommon.pose(caster, "nanami.hora_extra");
        SubCommon.busy(caster, OT_TIE + 4);
        Freeze.holdLookFree(caster, life, x -> at[0]);
        NanamiNet.cena(level, caster, NanamiNet.HORA, 0, start, SubCommon.flat(caster.getLookAngle()), life, 0);
        SubNet.send(level, Jj2Net.NANAMI_TIE, caster.getId(), caster.position(), Vec3.ZERO, life, 0, 0);
        SubNet.send(level, Jj2Net.NANAMI_WARM, caster.getId(), caster.position(), Vec3.ZERO, life, 0, 0);
        MoveSound.own(level, caster.position(), ModSounds.NANAMI_HORA_LIGA);
        // the ones he strikes, nearest first and then each the nearest to the last (the preview's chain), and their marks
        List<LivingEntity> foes = new java.util.ArrayList<>();
        // [0] the one being struck (index), [1] the tick its dash began, [2] the leap's first tick (-1 not yet)
        int[] st = {-1, 0, -1};
        Vec3[] from = {start};
        Vec3[] leapFrom = {start};
        Tasks.add(age -> {
            if (guard.broken() || !caster.isAlive()) {
                SubCommon.cutPose(caster, "nanami.hora");
                Freeze.free(caster);
                NanamiNet.corta(level, caster, NanamiNet.HORA);
                endOvertime(caster, level);
                return true;
            }
            SubCommon.busy(caster, 3);
            caster.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 3, 3, false, false));
            if (age == 18) {
                // the near ones, in the order he will go
                List<LivingEntity> near = new java.util.ArrayList<>(Combat.inRadius(level, start, OVERTIME_RANGE, caster));
                Vec3 p = start;
                while (!near.isEmpty() && foes.size() < OT_MOST) {
                    Vec3 q = p;
                    LivingEntity best = near.stream().min(java.util.Comparator.comparingDouble(e -> e.position().distanceToSqr(q))).get();
                    near.remove(best);
                    foes.add(best);
                    p = best.position();
                }
            }
            // the marks pop on one after the other (preview: 0.95 s, then every 0.1 s)
            for (int i = 0; i < foes.size(); i++) {
                if (age == 19 + 2 * i) {
                    LivingEntity e = foes.get(i);
                    SubCommon.setState(e, JjCommon.RATIO, life - age);
                    MARKED_ALL.get(id).add(e);
                    ruler(level, e, life - age);
                    if (MARKED.containsValue(e)) {
                        // one ruler each
                        NanamiNet.cena(level, e, NanamiNet.PONTO, NanamiNet.SAIU, e.position(), Vec3.ZERO, 0, 0);
                    }
                    NanamiNet.cena(level, caster, NanamiNet.HORA, NanamiNet.MARCOU, Combat.center(e), Vec3.ZERO, i, e.getId());
                    shock(level, Combat.center(e), 0xFFE7A0);
                    MoveSound.loose(level, e.position(), ModSounds.NANAMI_MARCA, 0.85f, 1);
                }
            }
            if (age == OT_TIE) {
                com.starkinhon.battlegroundsmod.combat.UltPrep.done(caster);
            }
            if (age < OT_TIE) {
                return false;
            }
            if (st[2] < 0) {
                // from target to target
                if (st[0] < 0 || age - st[1] > OT_STRIKE) {
                    st[0]++;
                    while (st[0] < foes.size() && (!foes.get(st[0]).isAlive() || foes.get(st[0]).distanceTo(caster) > OVERTIME_RANGE + 6)) {
                        st[0]++;
                    }
                    if (st[0] >= foes.size()) {
                        st[2] = age;
                        leapFrom[0] = at[0];
                        SubCommon.pose(caster, "nanami.hora_salto");
                        SubNet.send(level, Jj2Net.NANAMI_RULER, caster.getId() + 1_000_000, SubCommon.ground(level, start).add(0, 0.04, 0),
                                new Vec3(0, 1, 0), OT_AIR + 4, 2.6f, 0);
                        NanamiNet.cena(level, caster, NanamiNet.HORA, NanamiNet.SALTOU, SubCommon.ground(level, start), Vec3.ZERO, OT_AIR, 0);
                        MoveSound.own(level, at[0], ModSounds.NANAMI_HORA_SALTO);
                    } else {
                        st[1] = age;
                        from[0] = at[0];
                        // one cut going, the next one coming back
                        SubCommon.pose(caster, st[0] % 2 == 0 ? "nanami.hora_vai" : "nanami.hora_vem");
                        NanamiNet.cena(level, caster, NanamiNet.HORA, NanamiNet.AVANCA, at[0], foes.get(st[0]).position().subtract(at[0]), st[0], foes.get(st[0]).getId());
                        MoveSound.own(level, at[0], ModSounds.NANAMI_AVANCA);
                        SubNet.send(level, SubNet.DASH_TRAIL, caster.getId(), at[0], Vec3.ZERO, 2, 0, 0);
                    }
                }
                if (st[2] < 0) {
                    LivingEntity t = foes.get(st[0]);
                    int u = age - st[1];
                    Vec3 d = SubCommon.flat(t.position().subtract(from[0]));
                    Vec3 to = t.position().subtract(d.scale(1.05 + t.getBbWidth() * 0.5));
                    at[0] = from[0].lerp(to, SubCommon.easeOutCubic(Math.min(1, (u + 1) / (float) OT_DASH)));
                    face(caster, t.position());
                    SubNet.send(level, SubNet.DASH_TRAIL, caster.getId(), at[0], Vec3.ZERO, 2, 0, u >= OT_DASH ? 1 : 0);
                    if (u == OT_STRIKE - 1) {
                        // the critical on the point (the hook doubles it and stuns: it is marked)
                        boolean last = st[0] == foes.size() - 1;
                        Defense.breakGuard(t, caster);
                        NanamiNet.velho(() -> SubNet.send(level, SubNet.ARC, 0, at[0].add(d.scale(1.2)).add(0, 1.2, 0), d, 1.8f, Db.GOLD, 0));
                        Combat.hurt(caster, t, 10);
                        Combat.push(t, d, 0.6, 0.15);
                        hitstop(caster, last ? 3 : 2);
                        hitstop(t, last ? 3 : 2);
                    }
                    return false;
                }
            }
            // the leap back to where he started, the punch on the ground's 7:3 point
            int u = age - st[2];
            float k = Math.min(1, (u + 1) / (float) OT_AIR);
            Vec3 land = start;
            at[0] = leapFrom[0].lerp(land, k).add(0, Math.sin(k * Math.PI) * 2.6, 0);
            if (u < OT_AIR - 1) {
                return false;
            }
            Freeze.free(caster);
            Vec3 spot = SubCommon.ground(level, land);
            Vec3 fwd = SubCommon.flat(caster.getLookAngle());
            NanamiNet.cena(level, caster, NanamiNet.HORA, NanamiNet.CAIU, spot, fwd, crackStays(level), 0);
            SubNet.send(level, Jj2Net.NANAMI_CRIT, 0, spot.add(0, 0.6, 0), fwd, 1, 0, 0);
            NanamiNet.velho(() -> DbCommon.screen(level, spot, 26));
            hitstop(caster, 4);
            // The whole area sinks (preview: crater 6.5 wide, 2.8 deep, no crack).
            JjCommon.crater(level, spot, 6.5, 2.8, 70);
            Set<LivingEntity> all = MARKED_ALL.getOrDefault(id, Set.of());
            for (LivingEntity e : Combat.inRadius(level, spot.add(0, 0.8, 0), 8, caster)) {
                double dd = e.position().distanceTo(spot);
                float kk = (float) (1 - 0.45 * Math.min(1, dd / 8));
                boolean point = all.contains(e) && SubCommon.hasState(e, JjCommon.RATIO);
                Combat.hurtMagic(caster, e, (point ? 30 : 20) * kk);
                if (point) {
                    ratioStun(caster, e);
                } else {
                    Stun.apply(e, (int) (25 + 10 * kk));
                }
                // thrown up and out of the hole (the preview)
                Combat.pushFrom(e, spot, 0.5, 0.65 + 0.1 * kk);
                hitstop(e, 4);
            }
            MoveSound.loose(level, spot, ModSounds.NANAMI_HORA_CAI);
            endOvertime(caster, level);
            return true;
        });
        return true;
    }

    private static void face(LivingEntity e, Vec3 at) {
        Vec3 d = at.subtract(e.position());
        float yaw = (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG);
        e.setYRot(yaw);
        e.setYHeadRot(yaw);
        e.yBodyRot = yaw;
    }

    // A small shock where a mark pops on (the preview's shock(.., 0.25, '#ffe7a0')).
    private static void shock(ServerLevel level, Vec3 at, int color) {
        NanamiNet.velho(() -> DbCommon.hit(level, at, 0.6f, color));
    }

    // V while the Overtime plays: nothing (it is one press now); true so the press is spent here.
    public static boolean overtimePress(ServerPlayer player) {
        return OVERTIME_ON.contains(player.getUUID());
    }

    private static void endOvertime(LivingEntity caster, ServerLevel level) {
        UUID id = caster.getUUID();
        OVERTIME_ON.remove(id);
        SubCommon.clearState(caster, JjCommon.OVERTIME);
        SubCommon.clearState(caster, OVERTIME_FIRST);
        SubNet.send(level, Jj2Net.NANAMI_TIE, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 0);
        SubNet.send(level, Jj2Net.NANAMI_WARM, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 0);
        Set<LivingEntity> all = MARKED_ALL.remove(id);
        if (all != null) {
            for (LivingEntity e : all) {
                if (e.isAlive() && SubCommon.hasState(e, JjCommon.RATIO) && MARKED.values().stream().noneMatch(m -> m == e)) {
                    SubCommon.clearState(e, JjCommon.RATIO);
                    ruler(level, e, 0);
                }
            }
        }
    }

    // Called on the first hit he lands in Overtime: it cracks the ground under the target.
    static void firstHit(LivingEntity caster, ServerLevel level, LivingEntity target) {
        SubCommon.clearState(caster, OVERTIME_FIRST);
        Vec3 g = SubCommon.ground(level, target.position());
        JjCommon.crater(level, g, 1.6, 0.8, 8);
        MoveSound.loose(level, g, ModSounds.NANAMI_COL_SOBE);
    }

    static void clear() {
        MARKED.clear();
        BY_BLADE.clear();
        MARKED_ALL.clear();
        OVERTIME_ON.clear();
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        MARKED.remove(caster.getUUID());
        BY_BLADE.remove(caster.getUUID());
        MARKED_ALL.remove(caster.getUUID());
        OVERTIME_ON.remove(caster.getUUID());
    }
}
