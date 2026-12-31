// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.freezaboss;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.starkinhon.battlegroundsmod.boss.BossFalas;
import com.starkinhon.battlegroundsmod.boss.FreezaTotalEntity;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Sight;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.combat.clash.Clash;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.CargaNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Db;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbScar;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NrCommon;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Freeza, entity of a divine soul, for the villains' tournament video (Stark 2026-12-05): NOT a soul a player wears, not
// the SubAlma, not the end-game boss; only his entity (boss/FreezaDivinoEntity) uses this kit for now, the playable one
// comes in a later update. The approved page (forja/freeza-divina, https://claude.ai/artifact/J5JRxZ6qDLpNvDwFMiGCBU, v4)
// mixes the SubAlma Freeza with the Freeza Poder Total boss: the boss's moves brought down to a divine soul's scale, the
// SubAlma's brought up. The game repeats the page (seconds x 20, its sizes) with the same pieces the boss and the SubAlma
// already draw (RuinNet's fire/dust/smoke volumes, SAW, DEATH_BEAM, TELEKINESIS, ISLAND, the Supernova's sun).
// Rules of the page (Stark): no warning on the ground before a move (aim lines, closing circles, shadows: that is for a
// boss) and nothing drawn on the screen (no impact frame, no flash): only the camera shake, the effects in the world.
// The blast destroys as far as it is seen (the houses under the fire go too).
//   Z  Death Beam (the SubAlma's, 12 a shot) or, at times, the Rajada Mortal (the boss's six beams, no aim lines).
//   X  Telecinese viva (the SubAlma's, stronger: reach 30, the slam's crater up to 6).
//   C  Kienzan Duplo (the boss's): two homing saws; dodged, one comes round and cuts Freeza himself.
//   V  Bola da Morte (the boss's at a divine scale): a ball of 8, fire dome of 22, crater of 18 with lava, cracks to 45.
//   B  Death Psycho Bomb (the SubAlma's): the blast 2x (radius 5), the finishing one radius 14.
//   Shift+Z  Blitz da Cauda (the boss's, no circle behind the target).
//   Shift+X  Ilha Telecinética (the boss's, smaller): an island of radius 8, a crater of 12.
//   Shift+C  Corte do Planeta (the boss's, smaller): a canyon of 40 blocks, then 12 blasts of fire inside it.
//   Shift+V  Supernova (the ult): the SubAlma's sun, landing as a fire dome of 38, a crater of 30, lava cracks to 95.
//   Shift+B  Dois Dedos (the boss's, smaller): the ground cracks red-hot in a radius of 12, a column of fire of 32.
public final class FzDivino {
    public static final String ID = "freeza_divino";
    public static final int COLOR = 0xC050FF;
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final String TELE = "fzd_tele";
    private static final int QUIET = 2 | 16;
    private static final java.util.Map<java.util.UUID, int[]> TELE_SCROLL = new java.util.HashMap<>();
    private static final double TELE_REACH_MIN = 3;
    private static final double TELE_REACH_MAX = 20;
    private static final double TELE_SCROLL_STEP = 1.5;

    private FzDivino() {
    }

    public static Power create() {
        return new Power(ID, COLOR, 1.3f, List.of(
                new Ability(160, 0, FzDivino::beam),
                new Ability(220, 0, FzDivino::telekinesis),
                new Ability(200, 0, FzDivino::kienzan),
                new Ability(900, 0, FzDivino::bola),
                new Ability(600, 0, FzDivino::psychoBomb)),
                Arrays.asList(new Ability(200, 0, FzDivino::blitz), new Ability(400, 0, FzDivino::island), new Ability(500, 0, FzDivino::corte),
                        new Ability(2400, 0, FzDivino::supernova), new Ability(600, 0, FzDivino::dedos)));
    }

    // The camera shake only (the page: no impact frame, no flash on the screen).
    private static void shake(ServerLevel level, Vec3 at, double s) {
        FzEpic.quake(level, at, s, false);
    }

    private static void hold(LivingEntity caster, Vec3 p) {
        caster.setNoGravity(true);
        caster.fallDistance = 0;
        SubCommon.busy(caster, 3);
        if (caster instanceof Player) {
            // A player's own client moves him (setPos on the server never reached his screen: he stayed on the ground,
            // Stark 2026-12-05): flown there with the speed sent each tick, the Supernova's way.
            Vec3 to = p.subtract(caster.position());
            caster.setDeltaMovement(to.x * 0.5, to.y * 0.5, to.z * 0.5);
            caster.hurtMarked = true;
            return;
        }
        caster.setDeltaMovement(Vec3.ZERO);
        caster.setPos(p.x, p.y, p.z);
    }

    // Down from the hover: gravity back, and a player drifts down with slow falling (no fall damage).
    private static void drop(LivingEntity caster) {
        caster.setNoGravity(false);
        if (caster instanceof Player) {
            land(caster);
        }
    }

    private static double ease(double x) {
        x = Mth.clamp(x, 0, 1);
        return 1 - Math.pow(1 - x, 3);
    }

    // Everything under the fire goes, houses too, flattened to the ground (the page: it destroys as far as it is seen).
    private static void raze(ServerLevel level, Vec3 g, double R, int dur) {
        Ruin.bowl(level, g.x, g.z, R, 1.2, dur, 0, Ruin.opts().scorch(0.9).base(g.y));
    }

    // ================= Z: Death Beam, or the Rajada Mortal =================
    private static boolean beam(LivingEntity caster, ServerLevel level) {
        // A mob holds it at times: the six beams (the page's "segurado").
        if (!(caster instanceof Player) && FreezaTotal.RNG.nextFloat() < 0.4f && NrCommon.target(caster, 30) != null) {
            return rajada(caster, level);
        }
        return deathBeam(caster, level);
    }

    // ================= V: Bola da Morte (the boss's, divine scale) =================
    static final double RB = 4;

    private static boolean bola(LivingEntity caster, ServerLevel level) {
        LivingEntity target = NrCommon.target(caster, 70);
        if (target == null) {
            SubCommon.warn(caster, "no_target");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 start = caster.position();
        Vec3 hover = start.add(0, 6, 0);
        int ball = SubNet.newId();
        FreezaTotal.armor(caster, 100);
        SubCommon.sound(level, start, SoundEvents.BEACON_ACTIVATE, 2f, 0.5f);
        Vec3[] bp = {null};
        Vec3[] from = {null};
        Vec3[] to = {null};
        Destructible.Attack[] clash = {null};
        Tasks.add(age -> {
            if (clash[0] != null && clash[0].gone()) {
                drop(caster);
                return true;
            }
            if (guard.broken() || !caster.isAlive()) {
                drop(caster);
                SubNet.send(level, SubNet.DEATH_BALL, ball, bp[0] != null ? bp[0] : caster.position(), Vec3.ZERO, 0, 0, 1);
                return true;
            }
            // up 6 blocks (0.8 s)
            if (age <= 16) {
                hold(caster, start.lerp(hover, ease(age / 16.0)));
                return false;
            }
            int t = age - 16;
            if (target.isAlive()) {
                caster.lookAt(EntityAnchorArgument.Anchor.EYES, Combat.center(target));
            }
            if (t < 38) {
                hold(caster, hover);
                if (t == 0) {
                    SubCommon.pose(caster, "db.dedo_ceu");
                    SubCommon.sound(level, hover, SoundEvents.WARDEN_SONIC_CHARGE, 3f, 0.5f);
                    Vec3 g = SubCommon.ground(level, start);
                    RuinNet.de(caster, () -> RuinNet.dust(level, g, 8, 3, 60, 16, 0x9A8670));
                }
                // the ball of 8 grows over his finger (1.9 s)
                double k = ease(t / 32.0), r = 0.2 + RB * k;
                bp[0] = DbCommon.raised(caster).add(0, r + 0.4, 0);
                SubNet.send(level, SubNet.DEATH_BALL, ball, bp[0], Vec3.ZERO, (float) r, 0, 0);
                if (t % 8 == 0) {
                    shake(level, bp[0], 0.15 * k + 0.05);
                    SubCommon.sound(level, bp[0], SoundEvents.FIRE_AMBIENT, 2.5f, 0.5f);
                }
                return false;
            }
            if (t == 38) {
                SubCommon.pose(caster, "db.gesto");
                from[0] = bp[0];
                to[0] = SubCommon.ground(level, target.isAlive() ? target.position() : start).add(0, RB * 0.6, 0);
                clash[0] = Destructible.trackClash(level, caster, bp[0], RB,
                        () -> SubNet.send(level, SubNet.DEATH_BALL, ball, clash[0].pos(), Vec3.ZERO, (float) RB, 0, 1)).clash(Clash.ULT, 0xFF4A30, 22f)
                        .clashDraw(p -> SubNet.send(level, SubNet.DEATH_BALL, ball, p, Vec3.ZERO, (float) RB, 0, 0));
                SubCommon.sound(level, bp[0], SoundEvents.WARDEN_SONIC_BOOM, 2.5f, 0.6f);
            }
            hold(caster, hover);
            double L = Math.max(1, from[0].distanceTo(to[0]));
            // slow, 24 blocks a second
            int fly = Math.max(6, (int) Math.round(L / 24 * 20));
            int tt = t - 38;
            Vec3 g = new Vec3(to[0].x, to[0].y - RB * 0.6, to[0].z);
            if (tt <= fly) {
                bp[0] = from[0].lerp(to[0], tt / (double) fly);
                clash[0].move(bp[0]);
                if (tt == fly) {
                    clash[0].end();
                }
                SubNet.send(level, SubNet.DEATH_BALL, ball, bp[0], Vec3.ZERO, (float) RB, 0, 0);
                if (tt % 4 == 0) {
                    shake(level, bp[0], 0.2);
                }
                for (LivingEntity e : FreezaTotal.near(level, bp[0].add(0, -RB, 0), RB * 0.8, 0, RB * 2, caster)) {
                    if (e.distanceToSqr(bp[0]) < RB * RB) {
                        FreezaTotal.hurt(caster, e, 5);
                    }
                }
                if (tt == fly) {
                    // it touches down: the ground glows and cracks, it starts to sink
                    Ruin.bowl(level, g.x, g.z, 5, 3, 10, 0, Ruin.opts().scorch(1.2));
                    RuinNet.tremor(level, g, 0.5, 30, 24);
                    shake(level, g, 0.8);
                }
                return false;
            }
            int sink = tt - fly;
            if (sink < 16) {
                bp[0] = new Vec3(to[0].x, to[0].y - RB * 1.6 * SubCommon.smooth(sink / 16f), to[0].z);
                SubNet.send(level, SubNet.DEATH_BALL, ball, bp[0], Vec3.ZERO, (float) RB, 0, 0);
                shake(level, g, 0.5 + 0.8 * sink / 16.0);
                return false;
            }
            SubNet.send(level, SubNet.DEATH_BALL, ball, bp[0], Vec3.ZERO, (float) RB, 0, 1);
            drop(caster);
            bolaBlast(caster, level, g);
            return true;
        }, () -> drop(caster));
        return true;
    }

    // The page's blast: a fire dome of 22 (15 high), the smoke column rising out of it 1.3 s later, a crater of 18 with
    // lava at the bottom, lava cracks to 45, the ground ring of 70 and the sky's of 60.
    private static void bolaBlast(LivingEntity caster, ServerLevel level, Vec3 g) {
        RuinNet.de(caster, () -> RuinNet.boom(level, g, 22, 15, 110, 16, RuinNet.MODE_FIRE, RuinNet.SHAPE_DOME, 1.1, 0));
        Tasks.later(26, () -> RuinNet.de(caster, () -> RuinNet.boom(level, g.add(0, 3, 0), 11, 40, 140, 52, RuinNet.MODE_SMOKE, RuinNet.SHAPE_MUSHROOM, 0.7, 0x4A3F3A)));
        Ruin.bowl(level, g.x, g.z, 18, 9, 16, 0, Ruin.opts().scorch(1.3).rim(0.3).lava(0.42).base(g.y));
        raze(level, g, 23, 14);
        Ruin.fissures(level, g.x, g.z, 16, 45, 1.6, 5, 3, Ruin.opts().lava(1).width(0.09).seed(7));
        RuinNet.debris(level, g, 18, 30, 1, 160, 1.3);
        RuinNet.ring(level, g, 70, 5, false, 48, 0xB8A890);
        RuinNet.ring(level, g.add(0, 20, 0), 60, 3, true, 32, 0xFFE8D0);
        RuinNet.tremor(level, g, 1.6, 36, 70);
        Tasks.later(8, () -> RuinNet.tremor(level, g, 1.0, 26, 55));
        shake(level, g, 2.4);
        SubCommon.sound(level, g, SoundEvents.GENERIC_EXPLODE.value(), 5f, 0.4f);
        SubCommon.sound(level, g, SoundEvents.WARDEN_SONIC_BOOM, 4f, 0.5f);
        for (LivingEntity e : FreezaTotal.near(level, g, 23, 4, 30, caster)) {
            double d = Math.hypot(e.getX() - g.x, e.getZ() - g.z);
            float dmg = (float) (d < 7 ? 95 : Math.max(22, 95 - (d - 7) * 4.5));
            FreezaTotal.hurt(caster, e, dmg);
            Combat.pushFrom(e, g, 1.4, 1.2);
            FreezaTotal.stun(caster, e, 30);
            DbCommon.hit(level, Combat.center(e), 1.3f, Db.ORANGE);
        }
    }

    // ================= Shift+V: the Supernova's landing =================
    // The SubAlma's sun lands as the page's blast (the boss's volumes): a fire dome of 38 (25 high), the smoke column of
    // 70 rising out of it 1.6 s later, a crater of 30 with lava, lava cracks running 95 blocks, three tremors.
    private static void novaBlast(LivingEntity caster, ServerLevel level, Vec3 at) {
        Vec3 g = SubCommon.ground(level, at);
        RuinNet.de(caster, () -> RuinNet.boom(level, g, 38, 25, 130, 18, RuinNet.MODE_FIRE, RuinNet.SHAPE_DOME, 1.15, 0));
        Tasks.later(32, () -> RuinNet.de(caster, () -> RuinNet.boom(level, g.add(0, 4, 0), 20, 70, 160, 60, RuinNet.MODE_SMOKE, RuinNet.SHAPE_MUSHROOM, 0.7, 0x4A3F3A)));
        Ruin.bowl(level, g.x, g.z, 30, 12, 26, 0, Ruin.opts().scorch(1.4).rim(0.3).lava(0.5).base(g.y));
        raze(level, g, 38, 22);
        Ruin.fissures(level, g.x, g.z, 26, 95, 2.4, 8, 3, Ruin.opts().lava(1).width(0.09).seed(9));
        RuinNet.debris(level, g, 30, 38, 1, 240, 1.6);
        RuinNet.ring(level, g, 130, 7, false, 52, 0xB8A890);
        RuinNet.ring(level, g.add(0, 34, 0), 110, 4, true, 36, 0xFFE8D0);
        RuinNet.tremor(level, g, 2.4, 40, 110);
        Tasks.later(8, () -> RuinNet.tremor(level, g, 1.6, 30, 90));
        Tasks.later(16, () -> RuinNet.tremor(level, g, 1.1, 22, 70));
        shake(level, g, 3.0);
        SubCommon.sound(level, g, SoundEvents.GENERIC_EXPLODE.value(), 6f, 0.3f);
        SubCommon.sound(level, g, SoundEvents.WARDEN_SONIC_BOOM, 5f, 0.4f);
        Tasks.later(5, () -> SubCommon.sound(level, g, SoundEvents.GENERIC_EXPLODE.value(), 5f, 0.6f));
        for (LivingEntity e : FreezaTotal.near(level, g, 38, 4, 40, caster)) {
            double d = Math.hypot(e.getX() - g.x, e.getZ() - g.z);
            float dmg = (float) (d < 10 ? 120 : Math.max(30, 120 - (d - 10) * 3.2));
            FreezaTotal.hurt(caster, e, dmg);
            Combat.pushFrom(e, g, 1.6, 1.4);
            FreezaTotal.stun(caster, e, 30);
            DbCommon.hit(level, Combat.center(e), 1.4f, Db.ORANGE);
        }
    }

    // ================= Shift+C: Corte do Planeta (the boss's, smaller) =================
    // The page: he points and the beam sweeps the ground in 0.9 s, opening a canyon of 40 (3 wide, 5 deep); half a
    // second later it blows up in a chain from end to end, 12 blasts of fire born at the canyon's bottom, as wide as the
    // crater each one digs (radius 4.6), rising out of it like a wall of fire. His body turns with the beam.
    private static boolean corte(LivingEntity caster, ServerLevel level) {
        LivingEntity target = NrCommon.target(caster, 50);
        if (target == null) {
            SubCommon.warn(caster, "no_target");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 f = FreezaTotal.aimDir(caster, target), side = new Vec3(-f.z, 0, f.x);
        Vec3 T = SubCommon.ground(level, target.position());
        Vec3 A = SubCommon.ground(level, T.add(side.scale(-20)).add(f.scale(3))), B = SubCommon.ground(level, T.add(side.scale(20)).add(f.scale(-3)));
        int beam = SubNet.newId();
        FreezaTotal.armor(caster, 30);
        SubCommon.pose(caster, "db.apontar");
        SubCommon.sound(level, caster.position(), SoundEvents.BEACON_POWER_SELECT, 2f, 1.6f);
        Set<Integer> hit = new HashSet<>();
        List<double[]> chain = new ArrayList<>();
        Tasks.add(age -> {
            if (guard.broken() || !caster.isAlive()) {
                SubNet.send(level, SubNet.KI_BEAM, beam, caster.position(), Vec3.ZERO, 0, Db.PINK, 1);
                return true;
            }
            if (age <= 8) {
                Freeze.holdLookFree(caster, 2);
                caster.lookAt(EntityAnchorArgument.Anchor.EYES, A);
                return false;
            }
            int t = age - 8;
            Freeze.holdLookFree(caster, 2);
            if (t == 0) {
                Ruin.trench(level, A, B, 1.6, 5, 18, 0, Ruin.opts().lip(1).seed(5).scorch(1));
                RuinNet.tremor(level, A, 0.4, 50, 50);
                SubCommon.sound(level, A, SoundEvents.WARDEN_SONIC_BOOM, 2.5f, 1.3f);
            }
            if (t <= 18) {
                Vec3 P = SubCommon.ground(level, A.lerp(B, t / 18.0));
                Vec3 tip = DbCommon.hand(caster);
                // the whole body follows the beam (Stark 2026-12-05: it pointed one way and the body turned the other)
                caster.lookAt(EntityAnchorArgument.Anchor.EYES, P);
                caster.setYBodyRot(caster.getYHeadRot());
                SubNet.send(level, SubNet.KI_BEAM, beam, tip, P.subtract(tip), 0.8f, Db.PINK, t == 18 ? 1 : 0);
                RuinNet.debris(level, P, 1.8, 14, 0.9, 4, 0.8);
                if (t % 3 == 0) {
                    shake(level, P, 0.4);
                    SubCommon.sound(level, P, SoundEvents.GENERIC_EXPLODE.value(), 1.6f, 1.5f);
                }
                for (LivingEntity e : Combat.alongLine(level, tip, P, 1.2, caster)) {
                    if (hit.add(e.getId())) {
                        FreezaTotal.hurt(caster, e, 35);
                        Combat.push(e, side, 0.7, 0.6);
                        FreezaTotal.stun(caster, e, 25);
                        shake(level, Combat.center(e), 0.8);
                    }
                }
                for (LivingEntity e : FreezaTotal.near(level, P, 2, 2, 4, caster)) {
                    if (hit.add(e.getId())) {
                        FreezaTotal.hurt(caster, e, 35);
                        FreezaTotal.stun(caster, e, 25);
                    }
                }
                if (t == 18) {
                    SubCommon.pose(caster, "db.gesto");
                    for (int i = 0; i < 12; i++) {
                        double u = (i + 0.5) / 12.0;
                        chain.add(new double[] {t + 10 + i * 1.1, u, i == 0 || i == 11 ? 1 : 0});
                    }
                }
                return false;
            }
            // the chain: the crater first, the fire born at its bottom a moment later (inside the canyon)
            for (int i = 0; i < chain.size(); i++) {
                double[] c = chain.get(i);
                if (c[0] > t) {
                    continue;
                }
                chain.remove(i--);
                boolean big = c[2] > 0;
                Vec3 p = SubCommon.ground(level, A.lerp(B, c[1]));
                Ruin.bowl(level, p.x, p.z, 4.6, 7, 3, 0, Ruin.opts().scorch(1.2).base(p.y));
                // (destruction off: no canyon, the fire is born on the ground)
                Vec3 bottom = BlockRules.canBreak(level) ? p.add(0, -6, 0) : p;
                Tasks.later(3, () -> RuinNet.de(caster, () -> RuinNet.boom(level, bottom, 3.4, 11, 64, 7, RuinNet.MODE_FIRE, RuinNet.SHAPE_DOME, 1.05, 0)));
                RuinNet.debris(level, p, 4, 22, 0.9, 18, 1.1);
                if (i % 4 == 0) {
                    RuinNet.ring(level, p, 12, 1.6, false, 22, 0xB8A890);
                }
                shake(level, p, big ? 1.6 : 0.9);
                SubCommon.sound(level, p, SoundEvents.GENERIC_EXPLODE.value(), big ? 4f : 2.5f, big ? 0.5f : 0.7f);
                for (LivingEntity e : FreezaTotal.near(level, p, 5, 8, 12, caster)) {
                    FreezaTotal.hurt(caster, e, big ? 50 : 32);
                    Combat.pushFrom(e, p, 0.9, 1.0);
                    FreezaTotal.stun(caster, e, 25);
                }
            }
            return chain.isEmpty();
        });
        return true;
    }

    // ================= Shift+B: Gesto dos Dois Dedos (the boss's, smaller) =================
    static final double DR = 12;

    private static boolean dedos(LivingEntity caster, ServerLevel level) {
        LivingEntity target = NrCommon.target(caster, 50);
        if (target == null) {
            SubCommon.warn(caster, "no_target");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 C = SubCommon.ground(level, target.position());
        FreezaTotal.armor(caster, 40);
        SubCommon.pose(caster, "db.dedo_ceu");
        SubCommon.busy(caster, 12);
        SubCommon.sound(level, caster.position(), SoundEvents.ILLUSIONER_CAST_SPELL, 2f, 0.6f);
        Tasks.add(age -> {
            if (guard.broken() || !caster.isAlive()) {
                return true;
            }
            if (age == 8) {
                // the area cracks red-hot (the cracks themselves are the move, no circle drawn on the ground)
                Ruin.fissures(level, C.x, C.z, 0, DR, 2, 0, 1, Ruin.opts().lava(1).width(0.2).seed(11));
                RuinNet.tremor(level, C, 0.4, 25, DR + 4);
                SubCommon.sound(level, C, SoundEvents.ROOTED_DIRT_BREAK, 2.5f, 0.5f);
            }
            if (age > 8 && age < 38) {
                double k = (age - 8) / 30.0;
                if (age % 3 == 0) {
                    shake(level, C, 0.25 + 0.4 * k);
                    RuinNet.debris(level, C, DR, 4, 0.3, 3, 0.5);
                }
                return false;
            }
            if (age < 38) {
                return false;
            }
            // the column of fire of 32 turning into a mushroom, the dust of 16 at its foot
            RuinNet.de(caster, () -> RuinNet.boom(level, C, 9, 32, 110, 20, RuinNet.MODE_FIRE, RuinNet.SHAPE_MUSHROOM, 1.1, 0));
            RuinNet.de(caster, () -> RuinNet.dust(level, C, 16, 7, 90, 10, 0x8A7564));
            Ruin.bowl(level, C.x, C.z, DR, 8, 8, 0, Ruin.opts().scorch(1.3).rim(0.35).base(C.y));
            raze(level, C, 18, 10);
            RuinNet.debris(level, C, DR * 0.9, 30, 0.6, 110, 2);
            RuinNet.ring(level, C, 45, 3, false, 40, 0xB8A890);
            RuinNet.ring(level, C.add(0, 20, 0), 32, 2, true, 28, 0xFFE8D0);
            RuinNet.tremor(level, C, 1.4, 32, 45);
            Tasks.later(7, () -> shake(level, C, 1.0));
            shake(level, C, 2.0);
            SubCommon.sound(level, C, SoundEvents.GENERIC_EXPLODE.value(), 5f, 0.4f);
            SubCommon.pose(caster, "db.gesto");
            for (LivingEntity e : FreezaTotal.near(level, C, 18, 3, 30, caster)) {
                double d = Math.hypot(e.getX() - C.x, e.getZ() - C.z);
                FreezaTotal.hurt(caster, e, d < 5 ? 75 : d < DR ? 40 : 22);
                Vec3 out = SubCommon.flat(e.position().subtract(C));
                Combat.push(e, out.lengthSqr() > 1.0E-4 ? out.normalize() : Vec3.ZERO, 0.5, d < 5 ? 1.8 : 1.1);
                FreezaTotal.stun(caster, e, d < 5 ? 35 : 25);
                DbCommon.hit(level, Combat.center(e), 1.1f, Db.ORANGE);
            }
            return true;
        });
        return true;
    }

    // ================= copied from the boss (FreezaTotal) and the SubAlma (sub/db/Freeza), the warnings and the
    // screen effects taken out, sizes per the page =================

    private static Vec3 lerp(Vec3 a, Vec3 b, double k) {
        return a.add(b.subtract(a).scale(k));
    }

    private static double easeOut3(double t) {
        double u = 1 - Mth.clamp(t, 0, 1);
        return 1 - u * u * u;
    }

    private static Vec3 raisedLeft(LivingEntity caster) {
        Vec3 r = DbCommon.raised(caster), c = caster.position();
        Vec3 f = SubCommon.flat(caster.getLookAngle());
        f = f.lengthSqr() < 1.0E-6 ? new Vec3(0, 0, 1) : f.normalize();
        Vec3 side = new Vec3(-f.z, 0, f.x);
        double off = r.subtract(c).dot(side);
        return r.subtract(side.scale(2 * off));
    }

    private static boolean kienzan(LivingEntity caster, ServerLevel level) {
        LivingEntity target = NrCommon.target(caster, 44);
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubCommon.pose(caster, "db.disco_alto");
        SubCommon.busy(caster, 16);
        FreezaTotal.armor(caster, 16);
        SubCommon.sound(level, caster.position(), SoundEvents.BEACON_ACTIVATE, 1.4f, 1.8f);
        int form = 15;
        int[] ids = {SubNet.newId(), SubNet.newId()};
        Vec3[] p = new Vec3[2];
        Vec3[] v = new Vec3[2];
        boolean[] dead = new boolean[2];
        int[] life = new int[2];
        int[][] slid = {{0}, {0}};
        boolean[] back = new boolean[2];
        double[] near = {1.0E9, 1.0E9};
        boolean[] cutBoss = {false};
        Set<Integer> cut = new HashSet<>();
        Tasks.add(age -> {
            if (age < form) {
                if (guard.broken()) {
                    for (int i = 0; i < 2; i++) {
                        SubNet.send(level, SubNet.SAW, ids[i], DbCommon.raised(caster), UP, 0, Db.PINK, 1);
                    }
                    return true;
                }
                float r = 0.9f * SubCommon.smooth((age - 2) / 12f);
                SubNet.send(level, SubNet.SAW, ids[0], DbCommon.raised(caster).add(0, 0.5, 0), UP, r, Db.PINK, 0);
                SubNet.send(level, SubNet.SAW, ids[1], raisedLeft(caster).add(0, 0.5, 0), UP, r, Db.PINK, 0);
                if (age % 4 == 0) {
                    SubCommon.sound(level, caster.position(), SoundEvents.UI_STONECUTTER_TAKE_RESULT, 1f, 1.5f);
                }
                return false;
            }
            if (age == form) {
                SubCommon.pose(caster, "db.arremesso");
                Vec3 f = FreezaTotal.aimDir(caster, target), side = new Vec3(-f.z, 0, f.x);
                p[0] = DbCommon.raised(caster).add(0, 0.5, 0);
                p[1] = raisedLeft(caster).add(0, 0.5, 0);
                // one out to each side, 14 blocks a second (the page's d.v = (+-9, 0, -10) turned to his aim)
                for (int i = 0; i < 2; i++) {
                    v[i] = side.scale(i == 0 ? 9 : -9).add(f.scale(10)).normalize().scale(0.7);
                }
                SubCommon.sound(level, caster.position(), SoundEvents.TRIDENT_THROW.value(), 1.5f, 1.1f);
            }
            boolean any = false;
            Vec3 bc = Combat.center(caster);
            for (int i = 0; i < 2; i++) {
                if (dead[i]) {
                    continue;
                }
                any = true;
                life[i]++;
                // The page's answer: a target that jumps at the last moment lets the saw go under; it turns round and
                // comes back at Freeza himself (it used to keep circling the target and only cut him by chance).
                boolean alive = target != null && target.isAlive();
                if (alive && !back[i]) {
                    double d = Math.hypot(target.getX() - p[i].x, target.getZ() - p[i].z);
                    if (d < near[i]) {
                        near[i] = d;
                    } else if (near[i] < 2.2 && d > near[i] + 0.8) {
                        back[i] = true;
                    }
                }
                // homing in the flat (a saw turns flat), at most 2.4 rad/s (coming back: a bit tighter, 3.2)
                Vec3 aim = back[i] ? bc : alive ? target.position().add(0, 1.1, 0) : p[i].add(v[i].scale(10));
                double turn = back[i] ? 0.16 : 0.12;
                double a0 = Math.atan2(v[i].x, v[i].z), a1 = Math.atan2(aim.x - p[i].x, aim.z - p[i].z);
                double da = Mth.clamp(Mth.wrapDegrees((a1 - a0) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD, -turn, turn);
                double a = a0 + da;
                v[i] = new Vec3(Math.sin(a) * 0.7, 0, Math.cos(a) * 0.7);
                double gy = DbCommon.groundY(level, p[i]);
                double want = back[i] ? bc.y : (alive ? target.getY() : gy) + 1.15;
                double dy = Mth.clamp(want - p[i].y, -0.25, back[i] ? 0.25 : 0.075);
                Vec3 next = p[i].add(v[i].x, dy, v[i].z);
                if (next.y < gy + 0.5) {
                    next = new Vec3(next.x, gy + 0.5, next.z);
                }
                Vec3 prev = p[i];
                p[i] = next;
                // the page's answer: a disc coming round cuts Freeza himself
                if (!cutBoss[0] && life[i] > 12 && Math.hypot(next.x - bc.x, next.z - bc.z) < 1.5 && Math.abs(next.y - bc.y) < 1.1) {
                    cutBoss[0] = true;
                    cutSelf(caster, level, bc, v[i]);
                    for (int k = 0; k < 2; k++) {
                        if (!dead[k]) {
                            dead[k] = true;
                            SubNet.send(level, SubNet.SAW, ids[k], p[k], UP, 0.9f, Db.PINK, 1);
                        }
                    }
                    break;
                }
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(prev, next).inflate(0.75), e -> Combat.isTarget(e, caster))) {
                    if (!cut.add(e.getId())) {
                        continue;
                    }
                    Vec3 c = Combat.center(e);
                    FreezaTotal.hurt(caster, e, 30);
                    Combat.push(e, v[i], 0.9, 0.55);
                    FreezaTotal.stun(caster, e, 25);
                    SubNet.send(level, SubNet.SLASH, 0, c, v[i].normalize().add(0, 0.25, 0), 0.75f, 0.12f, SubNet.STYLE_PINK);
                    DbCommon.hit(level, c, 0.9f, Db.PINK);
                    shake(level, c, 0.6);
                    SubCommon.sound(level, c, SoundEvents.PLAYER_ATTACK_SWEEP, 1.6f, 1.1f);
                    dead[i] = true;
                }
                // The page: it cuts whole houses on its way, the part over the cut slides off (it went pop on the
                // first wall it met, tested 2026-12-05). It stops only on what nothing breaks (or with destruction off).
                if (SubCommon.solid(level, next)) {
                    BlockPos bp = BlockPos.containing(next);
                    if (!BlockRules.canBreak(level) || com.starkinhon.battlegroundsmod.combat.BeamBore.tough(level, bp, level.getBlockState(bp))) {
                        JjCommon.crater(level, next, 0.9, 0.8, 2);
                        DbCommon.boom(level, next, 0.9f, Db.PINK, FreezaTotal.RNG.nextInt(50));
                        dead[i] = true;
                    }
                }
                if (!dead[i]) {
                    if (cutBlocks(level, prev, next, 0.9f, v[i], slid[i], 48) && life[i] % 3 == 0) {
                        SubCommon.sound(level, next, SoundEvents.WOOD_BREAK, 1.2f, 0.8f);
                    }
                }
                if (life[i] > 90) {
                    dead[i] = true;
                }
                SubNet.send(level, SubNet.SAW, ids[i], next, UP, 0.9f, Db.PINK, dead[i] ? 1 : 0);
                if (life[i] % 5 == 0) {
                    SubCommon.sound(level, next, SoundEvents.UI_STONECUTTER_TAKE_RESULT, 1f, 1.4f);
                }
            }
            return !any;
        });
        return true;
    }

    // The blocks a saw's edge passed through from a to b, in its own flat plane (the SubAlma Kuririn's Kienzan cut):
    // whatever stood on the cut slides off along the throw and falls (at most max blocks per saw). True if any broke.
    private static boolean cutBlocks(ServerLevel level, Vec3 a, Vec3 b, float radius, Vec3 dir, int[] slid, int max) {
        if (!BlockRules.canBreak(level)) {
            return false;
        }
        boolean any = false;
        int steps = Math.max(1, (int) Math.ceil(a.distanceTo(b) / 0.5));
        int r = (int) Math.ceil(radius);
        Vec3 push = SubCommon.flat(dir);
        push = push.lengthSqr() < 1.0E-4 ? Vec3.ZERO : push.normalize();
        for (int s = 1; s <= steps; s++) {
            Vec3 p = a.lerp(b, s / (double) steps);
            BlockPos center = BlockPos.containing(p);
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = center.offset(x, 0, z);
                    if (Vec3.atCenterOf(pos).subtract(p).multiply(1, 0, 1).length() > radius + 0.3) {
                        continue;
                    }
                    BlockState state = level.getBlockState(pos);
                    if (BlockRules.dissolve(level, pos, state)) {
                        continue;
                    }
                    if (state.isAir() || !state.getFluidState().isEmpty() || com.starkinhon.battlegroundsmod.combat.BeamBore.tough(level, pos, state)) {
                        continue;
                    }
                    level.destroyBlock(pos, false);
                    any = true;
                    for (int h = 1; h <= 10 && slid[0] < max; h++) {
                        BlockPos up = pos.above(h);
                        BlockState above = level.getBlockState(up);
                        if (above.isAir() || BlockRules.keeps(above) || !above.getFluidState().isEmpty() || above.getDestroySpeed(level, up) < 0) {
                            break;
                        }
                        slid[0]++;
                        FallingBlockEntity block = FallingBlockEntity.fall(level, up, above);
                        block.dropItem = false;
                        block.setDeltaMovement(push.scale(0.12 + 0.05 * h).add(0, 0.05, 0));
                        block.hurtMarked = true;
                    }
                }
            }
        }
        return any;
    }

    private static void cutSelf(LivingEntity caster, ServerLevel level, Vec3 at, Vec3 dir) {
        caster.setHealth(Math.max(1, caster.getHealth() - caster.getMaxHealth() * 0.12f));
        Stun.apply(caster, 60, true);
        if (!FreezaTotal.held(caster)) {
            Freeze.hold(caster, 60);
        }
        SubNet.send(level, SubNet.SLASH, 0, at, dir.normalize().add(0, 0.25, 0), 0.9f, 0.14f, SubNet.STYLE_PINK);
        DbCommon.hit(level, at, 1.2f, Db.PINK);
        shake(level, at, 0.8);
        SubCommon.sound(level, at, SoundEvents.PLAYER_ATTACK_SWEEP, 2f, 0.8f);
        BossFalas.sayNow(caster, "fala.soulsbattlegrounds.freeza_total.cortado");
    }

    private static boolean island(LivingEntity caster, ServerLevel level) {
        LivingEntity target = NrCommon.target(caster, 60);
        if (target == null) {
            SubCommon.warn(caster, "no_target");
            return false;
        }
        // the Ilha Colossal (approved page forja/escala-fim-de-jogo, Stark 2026-11-19): a whole hill 22 across, torn out
        // with its root (a hole up to 12 deep), lifted 36 blocks and thrown: a crater of 16
        // Divine (page forja/freeza-divina): an island of radius 8 lifted 14 blocks, a crater of 12.
        double R = 8, D = 7;
        Vec3 f = FreezaTotal.aimDir(caster, target), side = new Vec3(-f.z, 0, f.x);
        Vec3 S = SubCommon.ground(level, caster.position().add(side.scale(12 * (FreezaTotal.RNG.nextBoolean() ? 1 : -1))).add(f.scale(8)));
        int id = SubNet.newId();
        FreezaTotal.Island is = new FreezaTotal.Island(caster, S, R);
        SubCommon.pose(caster, "db.mao_alto");
        SubCommon.busy(caster, 22);
        FreezaTotal.armor(caster, 24);
        // 0.6 s: the ground cracks in a circle and shakes
        // (no warning on the ground: a divine soul, not a boss)
        SubCommon.sound(level, S, SoundEvents.ROOTED_DIRT_BREAK, 2f, 0.4f);
        List<BlockState> torn = new ArrayList<>();
        Vec3[] TG = {null};
        Vec3[] P0 = {null};
        double[] yaw = {0};
        Tasks.add(age -> {
            if (age < 12) {
                if (age == 0) {
                    // the page: the ground cracks round the piece (0.6 s), earth puffing up along the crack
                    Ruin.fissures(level, S.x, S.z, R - 1.5, R + 1.5, 3, 0, 1, Ruin.opts().width(0.5).seed(13));
                }
                if (age % 3 == 0) {
                    shake(level, S, 0.3);
                    double a = FreezaTotal.RNG.nextDouble() * Mth.TWO_PI;
                    Vec3 rim = SubCommon.ground(level, S.add(Math.cos(a) * R, 0, Math.sin(a) * R));
                    RuinNet.de(caster, () -> RuinNet.dust(level, rim, 2.2, 2.5, 30, 4, 0x86745F));
                }
                return false;
            }
            if (age == 12) {
                SubNet.send(level, FzNet.ISLAND, id, S, Vec3.ZERO, 0, (float) R, (float) D);
                FreezaTotal.ISLANDS.add(is);
                RuinNet.de(caster, () -> RuinNet.dust(level, S.add(0, 6, 0), 18, 10, 70, 10, 0x86745F));
                RuinNet.ring(level, S.add(0, -6, 0), 50, 3, false, 32, 0xB8A890);
                FzEpic.quake(level, S, 1.6, false);
                SubCommon.sound(level, S, SoundEvents.GENERIC_EXPLODE.value(), 1.6f, 0.5f);
                SubCommon.sound(level, S, SoundEvents.ROOTED_DIRT_BREAK, 2.4f, 0.3f);
                return false;
            }
            if (age == 13) {
                // the next tick, so the client has copied the blocks before they go
                tear(level, S, R, D, torn);
            }
            int t = age - 12;
            if (!caster.isAlive() || caster.isRemoved()) {
                is.broken = true;
            }
            if (is.broken) {
                FreezaTotal.ISLANDS.remove(is);
                Vec3 c = is.pos.add(0, -1.2, 0);
                SubNet.send(level, FzNet.ISLAND, id, is.pos, Vec3.ZERO, 3, 0, 0);
                DbCommon.boom(level, c, 3.6f, Db.ORANGE, FreezaTotal.RNG.nextInt(50));
                shake(level, c, 0.5);
                SubCommon.sound(level, c, SoundEvents.GENERIC_EXPLODE.value(), 2f, 0.7f);
                // the rocks rain down where it was: only 8
                Vec3 under = SubCommon.ground(level, new Vec3(c.x, c.y - 0.5, c.z));
                for (LivingEntity e : FreezaTotal.near(level, under, R + 1.5, 2, 12, caster)) {
                    FreezaTotal.hurt(caster, e, 8);
                }
                rain(level, c, torn, 12, 0.35);
                return true;
            }
            yaw[0] += 0.03;
            Vec3 at;
            double tilt;
            if (t <= 32) {
                // torn out: it rises 36 blocks spinning slowly, dropping earth
                at = S.add(0, easeOut3(t / 32.0) * 14, 0);
                tilt = 0.12 * Math.sin(t * 0.1);
                if (t % 4 == 0) {
                    RuinNet.debris(level, at.add(0, -6, 0), R * 0.8, 2, 0, 5, 0.8);
                }
                if (t == 20) {
                    TG[0] = SubCommon.ground(level, target.isAlive() ? target.position() : S.add(f.scale(10)));
                    // 1.4 s: the shadow grows where it will land
                    // (no warning on the ground: a divine soul, not a boss)
                    SubCommon.pose(caster, "db.empurra");
                }
            } else if (t <= 48) {
                at = S.add(0, 14 + 0.4 * Math.sin(t * 0.15), 0);
                tilt = 0.12 * Math.sin(t * 0.1);
            } else if (t <= 65) {
                if (t == 49) {
                    P0[0] = is.pos;
                    SubCommon.sound(level, is.pos, SoundEvents.WARDEN_ATTACK_IMPACT, 3f, 0.4f);
                }
                double k = (t - 48) / 17.0;
                at = lerp(P0[0], TG[0].add(0, D * 0.3, 0), k * k).add(0, Math.sin(k * Math.PI) * 10, 0);
                yaw[0] += 0.17;
                tilt = 0.3 * k;
            } else {
                // the slam: 40 and buried for whoever stayed in the shadow
                FreezaTotal.ISLANDS.remove(is);
                Vec3 g = TG[0];
                SubNet.send(level, FzNet.ISLAND, id, g, Vec3.ZERO, 2, 0, 0);
                Ruin.bowl(level, g.x, g.z, 12, 5, 7, 0, Ruin.opts().rim(0.4));
                RuinNet.debris(level, g, 16, 30, 0, 200, 2);
                RuinNet.de(caster, () -> RuinNet.dust(level, g, 16, 9, 80, 10, 0x86745F));
                RuinNet.ring(level, g, 45, 3, false, 32, 0xB8A890);
                RuinNet.tremor(level, g, 1.6, 28, 60);
                FzEpic.quake(level, g, 2.6, false);
                SubCommon.sound(level, g, SoundEvents.GENERIC_EXPLODE.value(), 5f, 0.4f);
                SubCommon.sound(level, g, SoundEvents.ROOTED_DIRT_BREAK, 4f, 0.3f);
                for (LivingEntity e : FreezaTotal.near(level, g, 12, 2, 10, caster)) {
                    FreezaTotal.hurt(caster, e, 60);
                    Combat.pushFrom(e, g, 1.0, 1.0);
                    FreezaTotal.stun(caster, e, 30);
                    DbCommon.hit(level, Combat.center(e), 1.1f, Db.ORANGE);
                }
                rain(level, g.add(0, 1.5, 0), torn, 40, 1.2);
                return true;
            }
            is.pos = at;
            SubNet.send(level, FzNet.ISLAND, id, at, new Vec3(yaw[0], tilt, 0), 1, (float) R, (float) D);
            if (t % 6 == 0) {
                SubCommon.sound(level, at, SoundEvents.GRAVEL_BREAK, 1.2f, 0.5f);
            }
            return false;
        });
        return true;
    }

    private static void tear(ServerLevel level, Vec3 S, double R, double D, List<BlockState> torn) {
        if (!BlockRules.canBreak(level)) {
            return;
        }
        int cx = Mth.floor(S.x), cz = Mth.floor(S.z), top = FzIsland.topY(S);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (FzIsland.Column col : FzIsland.columns(S, R, D)) {
            for (int y = top + FzIsland.ABOVE; y > top - col.depth(); y--) {
                at.set(cx + col.dx(), y, cz + col.dz());
                BlockState st = level.getBlockState(at);
                // water and lava go too (BlockRules.dissolve)
                if (com.starkinhon.battlegroundsmod.combat.BlockRules.dissolve(level, at, st)) {
                    continue;
                }
                if (st.isAir() || !st.getFluidState().isEmpty() || com.starkinhon.battlegroundsmod.combat.BlockRules.keeps(st) || st.getDestroySpeed(level, at) < 0) {
                    continue;
                }
                if (torn.size() < 400 && FreezaTotal.RNG.nextFloat() < 0.5f) {
                    torn.add(st);
                }
                BlockRules.air(level, at);
            }
        }
    }

    private static void rain(ServerLevel level, Vec3 c, List<BlockState> torn, int n, double pow) {
        if (torn.isEmpty() || !BlockRules.canBreak(level)) {
            return;
        }
        for (int i = 0; i < n; i++) {
            BlockState st = torn.get(FreezaTotal.RNG.nextInt(torn.size()));
            if (st.is(Blocks.SHORT_GRASS) || st.canBeReplaced()) {
                continue;
            }
            double a = FreezaTotal.RNG.nextDouble() * Mth.TWO_PI, r = FreezaTotal.RNG.nextDouble() * 2.5;
            BlockPos p = BlockPos.containing(c.x + Math.cos(a) * r, c.y + 1 + FreezaTotal.RNG.nextDouble() * 2, c.z + Math.sin(a) * r);
            if (!level.getBlockState(p).isAir()) {
                continue;
            }
            FallingBlockEntity b = FallingBlockEntity.fall(level, p, st);
            b.dropItem = false;
            double k = 0.3 + FreezaTotal.RNG.nextDouble();
            b.setDeltaMovement(Math.cos(a) * pow * k, 0.3 + 0.5 * FreezaTotal.RNG.nextDouble(), Math.sin(a) * pow * k);
            b.hurtMarked = true;
        }
    }

    private static final int[] ORDER = {0, 5, 2, 3, 1, 4};

    private static boolean rajada(LivingEntity caster, ServerLevel level) {
        LivingEntity target = NrCommon.target(caster, 30);
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 f = FreezaTotal.aimDir(caster, target);
        // the page's fan: 44 blocks long
        double base = Math.atan2(f.x, f.z), span = 0.42, L = 44;
        Vec3 feet = SubCommon.ground(level, caster.position());
        Vec3[] dirs = new Vec3[6];
        for (int i = 0; i < 6; i++) {
            // the fan turned half a gap, so one line runs right at the target
            double a = base + (i / 5.0 - 0.5) * 2 * span + span / 5;
            dirs[i] = new Vec3(Math.sin(a), 0, Math.cos(a));
            // (no warning on the ground: a divine soul, not a boss)
        }
        SubCommon.pose(caster, "db.apontar");
        SubCommon.busy(caster, 22);
        FreezaTotal.armor(caster, 22);
        SubCommon.sound(level, caster.position(), SoundEvents.BEACON_POWER_SELECT, 1.4f, 1.8f);
        Set<Integer> hit = new HashSet<>();
        Tasks.add(age -> {
            if (guard.broken()) {
                return true;
            }
            if (age < 15) {
                Freeze.holdLookFree(caster, 2);
                if (age == 12) {
                    SubCommon.sound(level, caster.position(), SoundEvents.ILLUSIONER_CAST_SPELL, 1.4f, 2f);
                }
                return false;
            }
            int n = age - 15;
            if (n < 6) {
                fireBeam(caster, level, feet, dirs[ORDER[n]], L, hit);
            }
            return n >= 5;
        });
        return true;
    }

    private static void fireBeam(LivingEntity caster, ServerLevel level, Vec3 feet, Vec3 dir, double L, Set<Integer> hit) {
        Vec3 tip = DbCommon.hand(caster).add(dir.scale(0.3));
        Vec3 E = SubCommon.ground(level, feet.add(dir.scale(L)));
        Vec3 to = E.subtract(tip);
        Vec3 end = boreEnd(caster, level, tip, to.normalize(), to.length(), 0.4);
        DbScar.along(caster, level, tip, end, 0.4);
        SubNet.send(level, SubNet.DEATH_BEAM, 0, tip, end.subtract(tip), 0, 0, 0);
        SubCommon.sound(level, tip, SoundEvents.TRIDENT_THROW.value(), 1.3f, 2f);
        for (LivingEntity t : Combat.alongLine(level, tip, end, 0.55, caster)) {
            if (!hit.add(t.getId())) {
                continue;
            }
            FreezaTotal.hurt(caster, t, 22);
            Combat.push(t, dir, 0.6, 0.45);
            FreezaTotal.stun(caster, t, 25);
            DbCommon.hit(level, Combat.center(t), 0.7f, Db.PINK);
            shake(level, Combat.center(t), 0.6);
        }
        // the page: a pink blast of 4 at the end and a crater of 4 (2 deep), a dust ring every other beam. The blast's
        // seed from 1000 up: a KI_BOOM this big draws the manga impact frame on the screen otherwise (DbFx), and the
        // page has nothing on the screen.
        JjCommon.crater(level, end, 4, 2.2, 8);
        DbCommon.boom(level, end.add(0, 0.3, 0), 3f, Db.PINK, 1000 + FreezaTotal.RNG.nextInt(50));
        if (FreezaTotal.RNG.nextBoolean()) {
            RuinNet.ring(level, end, 12, 1.2, false, 20, 0xB8A890);
        }
        shake(level, end, 0.35);
    }

    // Gone: the afterimage, purple (the page's lilac burst where he was; the afterimage alone is white-blue).
    private static void vanish(ServerLevel level, Vec3 at) {
        SubNet.send(level, SubNet.VANISH, 0, at, Vec3.ZERO, 0, 0, 0);
        DbCommon.hit(level, at, 0.8f, Db.PURPLE);
    }

    private static boolean blitz(LivingEntity caster, ServerLevel level) {
        LivingEntity target = NrCommon.target(caster, 22);
        if (target == null) {
            SubCommon.warn(caster, "no_target");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubCommon.busy(caster, 30);
        FreezaTotal.armor(caster, 12);
        Vec3[] P = {null};
        Vec3[] apex = {null};
        boolean[] struck = {false};
        Tasks.add(age -> {
            if (guard.broken() || !target.isAlive()) {
                caster.setInvisible(false);
                caster.setNoGravity(false);
                return true;
            }
            if (age < 4) {
                return false;
            }
            if (age == 4) {
                // gone: a purple afterimage; he is already where he will come out, unseen
                vanish(level, caster.position().add(0, 1, 0));
                SubCommon.sound(level, caster.position(), SoundEvents.ENDERMAN_TELEPORT, 1.2f, 1.6f);
                Vec3 away = SubCommon.flat(target.position().subtract(caster.position()));
                away = away.lengthSqr() < 1.0E-6 ? FreezaTotal.aimDir(caster, target) : away.normalize();
                P[0] = SubCommon.ground(level, target.position().add(away.scale(1.7)));
                caster.setInvisible(true);
                caster.teleportTo(P[0].x, P[0].y, P[0].z);
                // 0.35 s: the circle closing behind the target, his shimmer in it
                // (no warning on the ground: a divine soul, not a boss)
                return false;
            }
            if (age < 11) {
                caster.setPos(P[0].x, P[0].y, P[0].z);
                caster.setDeltaMovement(Vec3.ZERO);
                return false;
            }
            if (age == 11) {
                caster.setInvisible(false);
                caster.lookAt(EntityAnchorArgument.Anchor.EYES, Combat.center(target));
                if (caster instanceof FreezaTotalEntity fe) {
                    fe.whip();
                }
                SubNet.send(level, FzNet.WHIP, caster.getId(), P[0].add(0, 0.9, 0), FreezaTotal.aimDir(caster, target), 1, 0, 0);
                SubCommon.sound(level, P[0], SoundEvents.PLAYER_ATTACK_SWEEP, 1.8f, 0.6f);
                return false;
            }
            if (age == 14) {
                double d = Math.hypot(target.getX() - P[0].x, target.getZ() - P[0].z);
                if (d < 2.3 && Math.abs(target.getY() - P[0].y) < 2.5) {
                    struck[0] = true;
                    FreezaTotal.hurt(caster, target, 16);
                    target.setDeltaMovement(target.getDeltaMovement().x * 0.2, 1.05, target.getDeltaMovement().z * 0.2);
                    target.hurtMarked = true;
                    FreezaTotal.stun(caster, target, 30);
                    DbCommon.hit(level, Combat.center(target), 0.9f, Db.PURPLE);
                    shake(level, Combat.center(target), 0.6);
                    SubCommon.sound(level, P[0], SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2f, 0.7f);
                    return false;
                }
                // the tail cut the air: his back is open 1.5 s
                Stun.apply(caster, 30, true);
                shake(level, P[0], 0.3);
                BossFalas.sayNow(caster, "fala.soulsbattlegrounds.freeza_total.exposto");
                return true;
            }
            if (!struck[0]) {
                return age > 14;
            }
            if (age == 17) {
                vanish(level, caster.position().add(0, 1, 0));
                caster.setInvisible(true);
                return false;
            }
            if (age < 23) {
                return false;
            }
            if (age == 23) {
                apex[0] = target.position().add(0, 1.8, 0);
                caster.teleportTo(apex[0].x, apex[0].y, apex[0].z);
                caster.setNoGravity(true);
                caster.setInvisible(false);
                SubCommon.pose(caster, "db.joelhada");
                vanish(level, apex[0].add(0, 1, 0));
            }
            if (age < 26) {
                caster.setPos(apex[0].x, apex[0].y, apex[0].z);
                caster.setDeltaMovement(Vec3.ZERO);
                return false;
            }
            // the axe kick: 24, buried in the ground
            if (age == 26) {
                caster.setNoGravity(false);
                FreezaTotal.hurt(caster, target, 24);
                target.setDeltaMovement(0, -2.2, 0);
                target.hurtMarked = true;
                FreezaTotal.stun(caster, target, 30);
                DbCommon.hit(level, Combat.center(target), 1.0f, Db.PURPLE);
                SubCommon.sound(level, target.position(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2f, 0.5f);
            }
            // The crater when the body hits the ground (it was dug the moment the kick landed, with the body still high in
            // the air, tested 2026-12-05); the page has it 0.1 s after the kick.
            double fall = target.getY() - SubCommon.ground(level, target.position()).y;
            if (age < 26 + 14 && !(target.onGround() && age > 26) && fall > 0.6) {
                if (age > 26) {
                    target.setDeltaMovement(0, Math.min(target.getDeltaMovement().y, -2.2), 0);
                    target.hurtMarked = true;
                }
                return false;
            }
            Vec3 g = SubCommon.ground(level, target.position());
            // a divine soul's axe kick (Stark 2026-12-05, twice: "a destruição tá muito fraca"): a crater of 8 with its rim up,
            // the ground thrown out, a dust cloud and its ring
            Ruin.bowl(level, g.x, g.z, 8, 4.5, 6, 0, Ruin.opts().rim(0.4).scorch(0.6).base(g.y));
            Ruin.fissures(level, g.x, g.z, 7, 16, 5, 4, 2, Ruin.opts().width(0.6).seed(31));
            RuinNet.debris(level, g, 8, 34, 0, 110, 1.6);
            RuinNet.de(caster, () -> RuinNet.dust(level, g, 12, 5, 90, 10, 0x86745F));
            RuinNet.ring(level, g, 32, 2.4, false, 28, 0xB8A890);
            RuinNet.tremor(level, g, 0.8, 26, 22);
            // (seed from 1000: the ground-slam blast, which draws no impact frame on the screen)
            DbCommon.boom(level, g.add(0, 0.4, 0), 3f, Db.PURPLE, 1000 + FreezaTotal.RNG.nextInt(50));
            for (LivingEntity e : FreezaTotal.near(level, g, 6, 2, 6, caster)) {
                if (e != target) {
                    FreezaTotal.hurt(caster, e, 14);
                    Combat.pushFrom(e, g, 0.8, 0.7);
                }
            }
            shake(level, g, 1.6);
            SubCommon.sound(level, g, SoundEvents.GENERIC_EXPLODE.value(), 2f, 0.8f);
            return true;
        });
        return true;
    }

    private static boolean deathBeam(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int bossShots = 1 + SubCommon.RANDOM.nextInt(8);
        SubCommon.pose(caster, "db.apontar");
        Tasks.add(age -> {
            if (guard.broken()) {
                return true;
            }
            SubCommon.busy(caster, 3);
            if (age < 2) {
                return false;
            }
            // Held: a burst of 8, one every 3 ticks; the last one pushes.
            int shot = (age - 2) / 3;
            boolean held = caster instanceof Player ? SubCommon.held(caster, age, 0) : shot < bossShots;
            if ((age - 2) % 3 == 0) {
                if (shot > 0 && !held) {
                    return true;
                }
                boolean last = shot >= 7 || (shot > 0 && !(caster instanceof Player) && shot + 1 >= bossShots);
                fire(caster, level, shot, last);
                if (last) {
                    return true;
                }
            }
            return false;
        });
        return true;
    }

    private static void fire(LivingEntity caster, ServerLevel level, int shot, boolean last) {
        Vec3 tip = DbCommon.hand(caster).add(caster.getLookAngle().scale(0.2));
        Vec3 dir = caster.getLookAngle();
        // In the burst some miss: they go low and punch a hole in the ground behind.
        boolean miss = shot > 0 && !last && SubCommon.RANDOM.nextFloat() < 0.3f;
        if (shot > 0) {
            // Each one at a slightly new spot.
            double spread = miss ? 0.2 : 0.06;
            dir = dir.add((SubCommon.RANDOM.nextDouble() - 0.5) * spread, (SubCommon.RANDOM.nextDouble() - 0.5) * spread - (miss ? 0.15 : 0),
                    (SubCommon.RANDOM.nextDouble() - 0.5) * spread).normalize();
        }
        Vec3 end = boreEnd(caster, level, tip, dir, 40, 0.4);
        DbScar.along(caster, level, tip, end, 0.4);
        SubNet.send(level, SubNet.DEATH_BEAM, 0, tip, end.subtract(tip), 0, 0, 0);
        SubCommon.sound(level, tip, SoundEvents.TRIDENT_THROW.value(), 1.2f, 2f);
        SubCommon.sound(level, tip, SoundEvents.ILLUSIONER_CAST_SPELL, 0.8f, 2f);
        boolean hitSomeone = false;
        for (LivingEntity t : Combat.alongLine(level, tip, end, 0.45, caster)) {
            hitSomeone = true;
            Combat.hurtMagic(caster, t, 12f);
            DbCommon.hit(level, Combat.center(t), 0.5f, Db.PINK);
            if (last) {
                t.setDeltaMovement(t.getDeltaMovement().add(dir.x * 1.1, 0.35, dir.z * 1.1));
                t.hurtMarked = true;
            }
        }
        if (last && hitSomeone) {
            shake(level, end, 0.6);
        }
        if (!hitSomeone && end.distanceTo(tip) < 39.5 && SubCommon.solid(level, end.add(dir.scale(0.3)))) {
            JjCommon.crater(level, end, 0.6, 1.5, 3);
        }
    }

    // A Death Beam is one tick long, and the beam bore (BeamBore) eats only the first wall it meets each call: a single
    // shot stopped on the near wall of a house (tested 2026-12-05, the page's beam goes through the house to the target).
    // Asked again while it keeps getting longer, each call bores the next wall.
    private static Vec3 boreEnd(LivingEntity caster, ServerLevel level, Vec3 tip, Vec3 dir, double range, double radius) {
        Vec3 end = DbCommon.beamEnd(caster, level, tip, dir, range, radius, true);
        for (int i = 0; i < 4; i++) {
            Vec3 next = DbCommon.beamEnd(caster, level, tip, dir, range, radius, true);
            if (next.distanceToSqr(tip) <= end.distanceToSqr(tip) + 0.01) {
                break;
            }
            end = next;
        }
        return end;
    }

    private static final int TELE_HOLD = 60;
    private static final int TELE_HOLD_BOSS = 30;
    private static final double TELE_REACH = 12;
    private static final double TELE_STEP = 1.6;
    private static final double TELE_PLOW = 0.3;
    // All the damage one hold can deal (walls, slams and furrows added up).
    private static final float TELE_DAMAGE_MAX = 55;
    private static final double TELE_RANGE = 30;

    private static boolean telekinesis(LivingEntity caster, ServerLevel level) {
        if (SubCommon.hasState(caster, TELE)) {
            return false;
        }
        LivingEntity target = SubCommon.aimed(caster, TELE_RANGE);
        if (target == null) {
            SubCommon.warn(caster, "freeza.tele_no_target", TELE_RANGE);
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        boolean player = caster instanceof Player;
        int most = player ? TELE_HOLD : TELE_HOLD_BOSS;
        double[] reach = {Math.max(4, Math.min(TELE_REACH, caster.getEyePosition().distanceTo(Combat.center(target))))};
        int[] wheel = {0};
        if (caster instanceof net.minecraft.server.level.ServerPlayer sp) {
            TELE_SCROLL.put(sp.getUUID(), wheel);
        }
        Vec3 start = target.position();
        double half = target.getBbHeight() * 0.5;
        SubCommon.setState(caster, TELE, most + 2);
        SubCommon.pose(caster, "db.mao_alto");
        SubCommon.sound(level, start, SoundEvents.ILLUSIONER_PREPARE_MIRROR, 1.2f, 0.7f);
        Vec3[] feet = {start};
        Vec3[] vel = {Vec3.ZERO};
        float[] dealt = {0};
        int[] slamCool = {0};
        int[] wallCool = {0};
        double[] down = {0};
        Runnable release = Freeze.hold(target, most + 4, a -> feet[0]);
        PowerLogic.seal(target, most + 4);
        limp(target, ModPayloads.Limp.PULL, 0, 0);
        Tasks.add(age -> {
            boolean let = player ? !SubCommon.held(caster, age, 0) : age >= most;
            if (guard.broken() || !target.isAlive() || target.isRemoved() || age >= most || (age > 2 && let)) {
                SubCommon.clearState(caster, TELE);
                if (caster instanceof net.minecraft.server.level.ServerPlayer sp) {
                    TELE_SCROLL.remove(sp.getUUID(), wheel);
                    net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new ModPayloads.AzulControl(false));
                }
                release.run();
                target.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).sealedUntil = 0;
                SubNet.send(level, SubNet.TELEKINESIS, target.getId(), Combat.center(target), DbCommon.hand(caster), 0, 2, 1);
                SubCommon.pose(caster, "");
                if (target.isAlive()) {
                    // It falls like a doll from where it is, keeping the speed it had.
                    Vec3 v = vel[0].length() > 2.2 ? vel[0].normalize().scale(2.2) : vel[0];
                    target.setDeltaMovement(v);
                    target.hurtMarked = true;
                    limp(target, ModPayloads.Limp.THROW, 20, (float) Math.min(1, v.length()));
                    fallWatch(caster, level, target, dealt);
                }
                DbCommon.cooldown(caster, 1, 220);
                return true;
            }
            SubCommon.busy(caster, 3);
            slamCool[0]--;
            wallCool[0]--;
            // Where it should be: the aim at the hold distance, or the first block the aim meets before that (aiming at
            // the ground pulls it into the ground). A boss lifts it high and brings it down hard.
            Vec3 aimC;
            if (player) {
                // the wheel: keeps the client's scroll on the target (the hotbar doesn't move) and moves it away or closer
                if (caster instanceof net.minecraft.server.level.ServerPlayer sp) {
                    net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new ModPayloads.AzulControl(true));
                }
                if (wheel[0] != 0) {
                    reach[0] = Math.max(TELE_REACH_MIN, Math.min(TELE_REACH_MAX, reach[0] + wheel[0] * TELE_SCROLL_STEP));
                    wheel[0] = 0;
                }
                Vec3 eye = caster.getEyePosition();
                Vec3 far = eye.add(caster.getLookAngle().scale(reach[0]));
                var hit = Sight.clip(level, new net.minecraft.world.level.ClipContext(eye, far, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                        net.minecraft.world.level.ClipContext.Fluid.NONE, caster));
                aimC = hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS ? hit.getLocation() : far;
            } else {
                aimC = age < most * 0.6 ? start.add(0, 6 + half, 0) : new Vec3(start.x, DbCommon.groundY(level, start.add(0, 2, 0)) - 2, start.z);
            }
            Vec3 want = aimC.subtract(0, half, 0);
            Vec3 c = feet[0];
            Vec3 step = want.subtract(c).scale(0.5);
            if (step.length() > TELE_STEP) {
                step = step.normalize().scale(TELE_STEP);
            }
            Vec3 next = c.add(step);
            double sp = step.length();
            // Through a wall: fast enough, the blocks the body meets break one by one (damage for each); slow, it holds.
            int broke = 0;
            boolean stopped = false;
            for (double y : new double[] {0.5, Math.max(0.9, half * 2 - 0.4)}) {
                for (int s = 1; s <= 3; s++) {
                    Vec3 p = c.lerp(next, s / 3.0).add(0, y, 0);
                    BlockPos bp = BlockPos.containing(p);
                    BlockState st = level.getBlockState(bp);
                    if (st.isAir() || st.getCollisionShape(level, bp).isEmpty()) {
                        continue;
                    }
                    if (sp >= TELE_PLOW && breakable(level, bp, st) && com.starkinhon.battlegroundsmod.combat.BlockRules.canBreak(level)) {
                        JjCommon.breakAt(level, bp, c, SubCommon.RANDOM.nextInt(3) == 0);
                        broke++;
                    } else {
                        stopped = true;
                    }
                }
            }
            if (stopped) {
                next = c;
                // A wall it can't break (destruction off, or a block that never breaks) still hurts when it is slammed
                // into it fast: the blow lands, the block stays (Stark 2026-11-27: has to work with destruction off).
                if (broke == 0 && sp >= TELE_PLOW && wallCool[0] <= 0) {
                    wallCool[0] = 8;
                    float d = Math.min(TELE_DAMAGE_MAX - dealt[0], (float) Mth.clamp(sp * 20 * 0.3, 3, 10));
                    if (d > 0) {
                        Combat.hurt(caster, target, d);
                        dealt[0] += d;
                    }
                    limp(target, ModPayloads.Limp.JOLT, 0, 0.8f);
                    DbCommon.hit(level, Combat.center(target), 0.9f, Db.WHITE);
                    shake(level, Combat.center(target), 0.3);
                    SubCommon.sound(level, Combat.center(target), SoundEvents.ANVIL_LAND, 1f, 0.7f);
                }
            }
            // The ground stops it: coming down fast it is crushed.
            // Real ground only: groundY gives back the point itself when nothing is under it, so high in the air the body
            // counted as dragged along the ground and was hurt by the "furrow" every other tick (Stark 2026-11-27).
            double ground = realGround(level, next);
            double fallSp = c.y - next.y;
            down[0] = Math.max(down[0] * 0.75, fallSp);
            if (next.y < ground) {
                next = new Vec3(next.x, ground, next.z);
                if (down[0] > 0.45 && slamCool[0] <= 0) {
                    slamCool[0] = 7;
                    slam(caster, level, target, next, down[0] * 20, dealt);
                    down[0] = 0;
                }
            }
            vel[0] = next.subtract(c);
            feet[0] = next;
            if (broke > 0) {
                float d = Math.min(TELE_DAMAGE_MAX - dealt[0], (float) (broke * sp * 20 * 0.12));
                if (d > 0) {
                    Combat.hurt(caster, target, d);
                    dealt[0] += d;
                }
                limp(target, ModPayloads.Limp.JOLT, 0, Math.min(1, 0.3f + broke * 0.1f));
                DbCommon.hit(level, Combat.center(target), 0.5f + Math.min(1, broke * 0.1f), Db.WHITE);
                shake(level, Combat.center(target), 0.3);
                SubCommon.sound(level, Combat.center(target), SoundEvents.STONE_BREAK, 1.4f, 0.7f);
            }
            // Dragged along the ground, fast: a furrow behind it.
            double flat = Math.hypot(vel[0].x, vel[0].z);
            if (next.y - ground < 0.45 && flat > 0.22 && age % 2 == 0) {
                JjCommon.crater(level, next, 0.7, 0.55, 2);
                if (dealt[0] < TELE_DAMAGE_MAX) {
                    Combat.hurt(caster, target, 1);
                    dealt[0] += 1;
                }
                SubCommon.sound(level, next, SoundEvents.GRAVEL_BREAK, 1f, 0.8f);
            }
            SubNet.send(level, SubNet.TELEKINESIS, target.getId(), Combat.center(target), DbCommon.hand(caster).add(0, 0.3, 0), 1, 2, 0);
            if (age % 10 == 0) {
                SubCommon.sound(level, target.position(), SoundEvents.BEACON_AMBIENT, 1f, 1.6f);
            }
            return false;
        });
        // The key stays free: the cooldown starts when it lets go.
        DbCommon.cooldown(caster, 1, 6);
        return false;
    }

    private static void slam(LivingEntity caster, ServerLevel level, LivingEntity target, Vec3 at, double sp, float[] dealt) {
        // the page's divine slam: a crater of up to 6 (3 deep); the hold's top speed (32 blocks/s) reaches it
        double r = Mth.clamp(sp * 0.19, 2, 6);
        double deep = Mth.clamp(sp * 0.095, 0.8, 3);
        float d = Math.min(TELE_DAMAGE_MAX - dealt[0], (float) Mth.clamp(sp * 1.0, 10, 34));
        if (d > 0) {
            Combat.hurt(caster, target, d);
            dealt[0] += d;
        }
        Stun.apply(target, 25);
        limp(target, ModPayloads.Limp.JOLT, 0, 1);
        DbCommon.hit(level, at.add(0, 0.5, 0), 1.2f, Db.WHITE);
        shake(level, at, 1.0);
        SubNet.send(level, SubNet.KI_BOOM, 0, at.add(0, 0.5, 0), new Vec3(at.y, 0, 0), (float) (r * 0.6), Db.PURPLE, 1000);
        SubCommon.sound(level, at, SoundEvents.ANVIL_LAND, 1.4f, 0.5f);
        SubCommon.sound(level, at, SoundEvents.GENERIC_EXPLODE.value(), 1f, 1.2f);
        JjCommon.crater(level, at, r, deep, (int) (6 + sp * 0.5));
        if (r >= 4) {
            RuinNet.de(caster, () -> RuinNet.dust(level, at, r * 1.5, 3, 50, 8, 0x86745F));
            RuinNet.ring(level, at, r * 4, 1.6, false, 24, 0xB8A890);
        }
    }

    private static void fallWatch(LivingEntity caster, ServerLevel level, LivingEntity target, float[] dealt) {
        double[] vy = {0};
        Tasks.add(age -> {
            if (!target.isAlive() || age > 40) {
                return true;
            }
            if (target.onGround() && age > 1) {
                if (vy[0] > 0.65) {
                    slam(caster, level, target, target.position(), vy[0] * 20 * 0.8, dealt);
                }
                return true;
            }
            vy[0] = Math.max(0, -target.getDeltaMovement().y);
            return false;
        });
    }

    private static void limp(LivingEntity target, int phase, int ticks, float strength) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(target, new ModPayloads.Limp(target.getId(), phase, ticks, strength));
    }

    private static final double PSYCHO_RANGE = 25;
    private static final float PSYCHO_DAMAGE = 60;

    private static boolean psychoBomb(LivingEntity caster, ServerLevel level) {
        LivingEntity target = SubCommon.aimed(caster, PSYCHO_RANGE);
        if (target == null) {
            SubCommon.warn(caster, "freeza.psycho_no_target", (int) PSYCHO_RANGE);
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        boolean finish = target.getHealth() <= PSYCHO_DAMAGE;
        double lift = finish ? 18 : 7;
        int point = 6;
        int grip = point + 7;
        int rise = grip + (finish ? 36 : 24);
        int swell = rise + 9;
        int ballId = SubNet.newId();
        Vec3 start = target.position();
        double half = target.getBbHeight() * 0.5;
        SubCommon.pose(caster, "db.apontar");
        SubCommon.busy(caster, swell + 4);
        Runnable[] hold = {null};
        Vec3[] at = {start};
        Tasks.add(age -> {
            boolean gripped = age >= point;
            if (guard.broken() || !target.isAlive() || target.isRemoved()) {
                if (hold[0] != null) {
                    hold[0].run();
                    target.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).sealedUntil = 0;
                    SubNet.send(level, SubNet.TELEKINESIS, target.getId(), Combat.center(target), DbCommon.hand(caster), 0, 3, 1);
                    SubNet.send(level, SubNet.KI_BALL, ballId, at[0], Vec3.ZERO, 0, Db.PINK, 1);
                }
                return true;
            }
            SubCommon.busy(caster, 3);
            if (age == point) {
                // Held: the rim, the sparks, stuck where it stands.
                hold[0] = Freeze.hold(target, swell - point + 2, a -> at[0]);
                PowerLogic.seal(target, swell - point + 2);
                shake(level, Combat.center(target), 0.4);
                SubCommon.sound(level, start, SoundEvents.ILLUSIONER_PREPARE_MIRROR, 1.2f, 1.1f);
            }
            if (age >= grip && age < rise) {
                if (age == grip) {
                    SubCommon.pose(caster, "db.mao_alto");
                }
                // Up, trembling and struggling.
                float k = SubCommon.smooth((age - grip) / (float) (rise - grip));
                Vec3 up = start.add(Math.sin(age * 2.6) * 0.04, lift * k, Math.cos(age * 2.3) * 0.04);
                if (!SubCommon.solid(level, up.add(0, half * 2 + 0.2, 0))) {
                    at[0] = up;
                }
                if (age % 6 == 0) {
                    limp(target, ModPayloads.Limp.JOLT, 0, 0.5f);
                }
            }
            if (age >= swell - 9 && age < swell) {
                // He closes the hand: it swells with light from inside.
                if (age == swell - 9) {
                    SubCommon.pose(caster, "db.gesto");
                    SubCommon.sound(level, at[0], SoundEvents.BEACON_POWER_SELECT, 1.5f, 1.6f);
                }
                float k = (age - (swell - 9)) / 9f;
                SubNet.send(level, SubNet.KI_BALL, ballId, at[0].add(0, half, 0), Vec3.ZERO, 0.25f + 1.1f * k * k, Db.PINK_W, 0);
            }
            if (gripped && age < swell) {
                float strength = age >= swell - 9 ? 1 + 1.5f * (age - (swell - 9)) / 9f : Math.min(1, (age - point) / 6f);
                SubNet.send(level, SubNet.TELEKINESIS, target.getId(), Combat.center(target), DbCommon.hand(caster), strength, 3, 0);
                return false;
            }
            if (age < swell) {
                return false;
            }
            // It bursts in the sky. The telekinesis lets go of the body first: it falls as itself, not as a rag doll.
            hold[0].run();
            limp(target, ModPayloads.Limp.OFF, 0, 0);
            target.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).sealedUntil = 0;
            Vec3 c = at[0].add(0, half, 0);
            SubNet.send(level, SubNet.TELEKINESIS, target.getId(), c, DbCommon.hand(caster), 0, 3, 1);
            SubNet.send(level, SubNet.KI_BALL, ballId, c, Vec3.ZERO, 0, Db.PINK, 1);
            pinkBlast(level, c, finish ? 14 : 5, Db.PINK);
            RuinNet.ring(level, c, finish ? 60 : 22, finish ? 3 : 1.5, true, finish ? 32 : 22, 0xFFD6F6);
            shake(level, c, finish ? 2.0 : 0.8);
            SubCommon.sound(level, c, SoundEvents.GENERIC_EXPLODE.value(), finish ? 5f : 3f, finish ? 0.6f : 0.9f);
            SubCommon.sound(level, c, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 2f, 0.7f);
            if (finish) {
                // the second shockwave a moment later
                Tasks.later(5, () -> {
                    RuinNet.ring(level, c, 90, 4, true, 32, 0xFFD6F6);
                    shake(level, c, 1.4);
                    SubCommon.sound(level, c, SoundEvents.GENERIC_EXPLODE.value(), 3f, 0.5f);
                });
            }
            Combat.hurtMagic(caster, target, finish ? Math.max(PSYCHO_DAMAGE, target.getHealth() + 1) : PSYCHO_DAMAGE);
            for (LivingEntity e : Combat.inRadius(level, c, finish ? 14 : 5, caster)) {
                if (e != target) {
                    Combat.hurtMagic(caster, e, finish ? 10 : 5);
                    Combat.pushFrom(e, c, 1.2, 0.4);
                }
            }
            if (target.isAlive()) {
                // Survived: it falls burnt, thrown by the blast like any blow (no rag doll: only the telekinesis has it,
                // Stark 2026-11-27).
                target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), 40));
                Combat.push(target, target.position().subtract(caster.position()), 1, 0.2);
                Stun.apply(target, 45);
            }
            SubCommon.pose(caster, "");
            return true;
        });
        return true;
    }

    // A pink blast of radius R in the air with nothing on the screen: one KI_BOOM of 2.5 or more draws the manga impact
    // frame (DbFx), seen in the test of 2026-12-05 on the finishing Psycho Bomb, so the blast is built from smaller ones,
    // a ball of them growing out from the middle over a few ticks.
    private static void pinkBlast(ServerLevel level, Vec3 c, double R, int color) {
        DbCommon.boom(level, c, 2.4f, color, FreezaTotal.RNG.nextInt(50));
        int rings = (int) Math.ceil((R - 2.2) / 3.2);
        for (int k = 1; k <= rings; k++) {
            double r = Math.min(R - 2.2, k * 3.2);
            int n = (int) Math.round(Math.max(5, r * 1.6));
            int delay = k;
            Tasks.later(delay, () -> {
                for (int i = 0; i < n; i++) {
                    // spread over a sphere (golden angle), slightly flattened
                    double y = 1 - 2 * (i + 0.5) / n, s = Math.sqrt(1 - y * y), a = i * 2.39996;
                    Vec3 p = c.add(Math.cos(a) * s * r, y * r * 0.8, Math.sin(a) * s * r);
                    // (no sound for each piece: the blast's own sounds play once)
                    SubNet.send(level, SubNet.KI_BOOM, 0, p, new Vec3(DbCommon.groundY(level, p), 0, 0), 2.4f, color, FreezaTotal.RNG.nextInt(50));
                }
            });
        }
    }

    private static boolean supernova(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int id = SubNet.newId();
        int grow = 110;
        float R = 3.48f;
        SubCommon.pose(caster, "db.dedo_ceu_longo");
        // No pink aura any more (Stark 2026-11-29, preview approved): the sun lights the world red, arcs of fire leave its
        // rim, the air shimmers under it and embers rise from the ground to it (CargaNet.SUPERNOVA, drawn by CargaFreeza).
        int sun = caster.getId();
        SubCommon.sound(level, caster.position(), SoundEvents.BEACON_ACTIVATE, 2f, 0.5f);
        Vec3[] pos = {null};
        Vec3[] vel = {null};
        Vec3[] goal = {null};
        LivingEntity[] target = {null};
        double[] speed = {0.25};
        Destructible.Attack[] ball = {null};
        // Stark, 2026-11-26: charged at his feet height the ball was so close to the ground that it burst the moment he
        // threw it. Now he floats up to 3 blocks while it grows (less under a ceiling), so it is born high and leaves
        // clear of the ground; on the throw he drifts back down with slow falling (no fall damage).
        Vec3 base = caster.position();
        Vec3 feet = new Vec3(base.x, DbCommon.groundY(level, base), base.z);
        double lift = NOVA_LIFT;
        for (double y = 0.5; y <= NOVA_LIFT + 0.5; y += 0.5) {
            if (SubCommon.solid(level, base.add(0, caster.getBbHeight() + y, 0))) {
                lift = Math.max(0, y - 0.5);
                break;
            }
        }
        double up = lift;
        // One hold for the whole charge, along the rise. A player's own client flies him up (the velocity sent each tick,
        // no gravity meanwhile) and the server only puts him back when he drifts: a new 2-tick hold every tick, as before,
        // left him on the ground on his own screen and then snapped him up all at once before the throw (Stark
        // 2026-11-27: "aparece alguns blocos pra cima, um glitch").
        boolean player = caster instanceof Player;
        Runnable[] hoverHold = {Freeze.holdDriven(caster, grow, a -> base.add(0, up * SubCommon.smooth(a / 20f), 0), 0.6)};
        if (player) {
            caster.setNoGravity(true);
        }
        Tasks.add(age -> {
            if (age < grow) {
                if (guard.broken() || !caster.isAlive() || caster.isRemoved()) {
                    SubNet.send(level, SubNet.DEATH_BALL, id, caster.position(), Vec3.ZERO, 0, 0, 1);
                    SubNet.send(level, CargaNet.SUPERNOVA, sun, caster.position(), feet, 0, 0, 2);
                    hoverHold[0].run();
                    caster.setNoGravity(false);
                    land(caster);
                    return true;
                }
                Vec3 hover = base.add(0, up * SubCommon.smooth((age + 1) / 20f), 0);
                if (player) {
                    Vec3 to = hover.subtract(caster.position());
                    caster.setDeltaMovement(to.x * 0.5, to.y, to.z * 0.5);
                    caster.hurtMarked = true;
                }
                caster.fallDistance = 0;
                SubCommon.busy(caster, 3);
                float g = SubCommon.smooth((age - 4) / 100f);
                float r = 0.08f + 3.4f * g;
                SubNet.send(level, SubNet.DEATH_BALL, id, DbCommon.raised(caster).add(0, 0.6 + r, 0), Vec3.ZERO, r, 0, 0);
                SubNet.send(level, CargaNet.SUPERNOVA, sun, DbCommon.raised(caster).add(0, 0.6 + r, 0), feet, r, g, 0);
                if (age % 20 == 0) {
                    SubCommon.sound(level, caster.position(), SoundEvents.FIRE_AMBIENT, 2f, 0.4f + g * 0.3f);
                    SubCommon.sound(level, caster.position(), SoundEvents.BEACON_AMBIENT, 2f, 0.4f);
                }
                return false;
            }
            if (age == grow) {
                pos[0] = DbCommon.raised(caster).add(0, 0.6 + R, 0);
                hoverHold[0].run();
                caster.setNoGravity(false);
                caster.setDeltaMovement(Vec3.ZERO);
                caster.hurtMarked = true;
                land(caster);
                target[0] = SubCommon.aimed(caster, 70);
                goal[0] = SubCommon.aimPoint(caster, 50).add(0, R - 0.4, 0);
                Vec3 to = (target[0] != null ? target[0].position() : goal[0]).subtract(pos[0]);
                vel[0] = SubCommon.flat(to).scale(0.25).add(0, 0.125, 0);
                // Clash de poderes: thrown, it can lock with a beam or a ball coming the other way; a hakaizinho erases it.
                ball[0] = Destructible.trackClash(level, caster, pos[0], R,
                        () -> SubNet.send(level, SubNet.DEATH_BALL, id, ball[0].pos(), Vec3.ZERO, R, 0, 1)).hakai().clash(Clash.ULT, 0xFF5A3C, 22f)
                        .clashDraw(p -> {
                            SubNet.send(level, SubNet.DEATH_BALL, id, p, Vec3.ZERO, R, 0, 0);
                            SubNet.send(level, CargaNet.SUPERNOVA, sun, p, feet, R, 1, 1);
                        });
                SubCommon.pose(caster, "db.gesto");
                SubCommon.sound(level, pos[0], SoundEvents.WARDEN_SONIC_CHARGE, 2f, 0.5f);
            }
            int t = age - grow;
            if (ball[0] != null && ball[0].gone()) {
                SubNet.send(level, CargaNet.SUPERNOVA, sun, ball[0].pos(), feet, R, 1, 2);
                return true;
            }
            // Homing: it turns at most 1.5 rad/s toward the target and speeds up to 24 blocks/s, so it visibly curves but
            // walking sideways doesn't shake it off. It aims a ball's radius above the feet (aiming at the chest, a ball
            // this big hits the ground 17 blocks short).
            LivingEntity tg = target[0];
            Vec3 aim = tg != null && tg.isAlive() ? tg.position().add(0, Math.max(1, R - 0.4), 0) : goal[0];
            speed[0] = Math.min(1.2, speed[0] + 0.0275);
            Vec3 cur = vel[0].normalize(), want = aim.subtract(pos[0]);
            want = want.lengthSqr() < 1.0E-6 ? cur : want.normalize();
            double ang = Math.acos(Math.max(-1, Math.min(1, cur.dot(want))));
            double turn = ang > 1.0E-4 ? Math.min(1, 0.075 / ang) : 1;
            Vec3 dir = cur.lerp(want, turn);
            dir = dir.lengthSqr() < 1.0E-6 ? want : dir.normalize();
            vel[0] = dir.scale(speed[0]);
            pos[0] = pos[0].add(vel[0]);
            Vec3 at = pos[0];
            if (ball[0] != null) {
                ball[0].move(at);
            }
            boolean touch = !Combat.inRadius(level, at, R + 0.3, caster).isEmpty();
            // The first half second after the throw it can't burst on the ground (only on someone or a wall ahead).
            // The ground is looked for under the ball's bottom: from its center (8 blocks down at most) a ball floating
            // higher found nothing, took its own center for the ground and burst in the air half a second after the throw
            // (Stark 2026-11-29, "explode sem atingir nada").
            double bottom = at.y - R;
            boolean ground = t >= 10 && bottom < DbCommon.groundY(level, new Vec3(at.x, bottom, at.z)) - 0.4
                    || SubCommon.solid(level, at.add(dir.scale(R * 0.8)));
            if (!touch && !ground && t < 180) {
                SubNet.send(level, SubNet.DEATH_BALL, id, at, Vec3.ZERO, R, 0, 0);
                SubNet.send(level, CargaNet.SUPERNOVA, sun, at, feet, R, 1, 1);
                if (t % 10 == 0) {
                    SubCommon.sound(level, at, SoundEvents.FIRE_AMBIENT, 2.5f, 0.4f);
                }
                return false;
            }
            if (ball[0] != null) {
                ball[0].end();
            }
            SubNet.send(level, SubNet.DEATH_BALL, id, at, Vec3.ZERO, R, 0, 1);
            SubNet.send(level, CargaNet.SUPERNOVA, sun, at, feet, R, 1, 2);
            novaBlast(caster, level, at);
            return true;
        });
        return true;
    }

    private static final double NOVA_LIFT = 10; // the page: he rises 10 blocks with the sun

    private static void land(LivingEntity caster) {
        caster.fallDistance = 0;
        if (caster.onGround()) {
            return;
        }
        caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 600, 0, false, false));
        Tasks.add(a -> {
            caster.fallDistance = 0;
            if (a > 2 && (caster.onGround() || caster.isInWater()) || a > 600 || !caster.isAlive()) {
                caster.removeEffect(net.minecraft.world.effect.MobEffects.SLOW_FALLING);
                return true;
            }
            return false;
        });
    }

    private static double realGround(ServerLevel level, Vec3 feet) {
        Vec3 from = feet.add(0, 1, 0);
        var hit = level.clip(new net.minecraft.world.level.ClipContext(from, from.add(0, -9, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? feet.y - 1000 : hit.getLocation().y;
    }

    private static boolean breakable(ServerLevel level, BlockPos p, BlockState st) {
        return !st.isAir() && st.getFluidState().isEmpty() && !com.starkinhon.battlegroundsmod.combat.BlockRules.keeps(st) && st.getDestroySpeed(level, p) >= 0;
    }
}
