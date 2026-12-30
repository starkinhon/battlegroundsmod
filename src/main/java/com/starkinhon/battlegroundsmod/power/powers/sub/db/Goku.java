// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.db;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.clash.Clash;
import com.starkinhon.battlegroundsmod.combat.Charge;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// Goku (SubAlma of Dragon Ball, tier 6), the Visualizador's Goku tab.
// Z Kamehameha: held, the blue ball grows between the cupped hands; let go, the beam comes out, and held again it
//   grows thicker (0.6 to 1.8), pushes the target and blows up at the end. With the Kaioken on it comes out red and 2x.
// X Instant Transmission: instant, he vanishes and appears behind the aimed target with a heavy punch that stuns.
// C Kaioken Rush: one press, the Kaioken flares, he blinks onto the aimed target: a red blur of four hits and a kick.
// V Genki Dama: hands to the sky, the light of everything gathers in a glass ball over him (held up to 60 s; full = it
//   can kill in one hit); thrown, it is guided onto the target (or the crosshair) and blows up into a crater from about
//   7 blocks wide (2 s) to 52 (the full minute), the damage growing with it.
// Taught by Senhor Kaioh on his planet (universe/KaiohTraining: Goku's soul, ~500 blocks up; Stark 2026-11-19; SoulSync.TAUGHT
// keeps them locked for a player until then, mobs and bosses wearing Goku use them freely):
// B Kaioken x3 / x10 / x20: each press goes up a level (faster, harder punches, more life drained); x10 leaves the body
//   heavy when it ends and x20 locks it for a moment. C is the Kaioken Rush.
// Shift+V Mini Genki Dama: the energy of the ground rises in a spiral to the open hand (up to 2.2 s), the ball is thrown
//   guided onto the target, sinks in pulling the dust and bursts into a column of light (mestres/mini-genki.html v3).
public final class Goku {
    private static final int TELE_RANGE = 30;
    private static final int RUSH_RANGE = 20;
    private static final double LOOSE_AIM_DOT = 0.97;
    private static final int RUSH_KAIOKEN_TICKS = 40;
    // The Kaioken's push on the Kamehameha (rebalance 2026-11-20: x1.5 took 61% of a life).
    private static final float KAIOKEN_BEAM = 1.25f;
    private static final int GENKI_FULL = 1200;
    private static final int GENKI_RANGE = 80;
    private static final int LEVEL_TICKS = 320; // 16 s (Stark 2026-11-26: 8 s was too short)
    private static final int[] TIMES = {1, 3, 10, 20};
    // B's Kaioken life cost per second, as a share of the max health, by level (index 1 x3, 2 x10, 3 x20).
    private static final float[] KAIOKEN_DRAIN = {0, 0.006f, 0.010f, 0.015f};
    // It switches off before the health would drop under this share of the max.
    private static final float KAIOKEN_FLOOR = 0.15f;
    private static final Map<UUID, Integer> LEVELS = new HashMap<>();
    // Gathering the Genki Dama he floats this high over the ground (Stark 2026-11-29: the crater of the blast reached
    // him and he sank with it; from up there the aim is better too), hangs a moment after the throw, then glides down.
    private static final double GENKI_HEIGHT = 10;
    private static final int GENKI_HANG = 10;
    private static final int GENKI_GLIDE = 200;
    private static final int MINI_CHARGE = 44;
    private static final int MINI_RANGE = 60;

    private Goku() {
    }

    public static void resetStatics() {
        LEVELS.clear();
    }

    // Hitstop (Stark 2026-11-29: no Goku move had any): the body's animation stops on the hit for that many ticks, the
    // bigger the hit the longer, like Kame's, Piccolo's and Itadori's.
    private static void hitstop(LivingEntity e, int ticks) {
        if (e != null && ticks > 0) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(e, new ModPayloads.Hitstop(e.getId(), ticks));
        }
    }

    public static Power create() {
        return new Power("goku", 0x5AB8FF, 1.1f, List.of(
                new Ability(240, 0, Goku::kamehameha),
                // Stark 2026-11-30 (x1 of the sub-souls): more recharge on the Instant Transmission (was 7 s) and on the
                // Kaioken Rush (was 20 s), which decided the fight.
                new Ability(240, 0, Goku::teleport),
                new Ability(600, 0, Goku::kaioken),
                new Ability(1200, 0, Goku::genki),
                new Ability(600, 0, Goku::kaiokenUp)),
                Arrays.asList(null, null, null, new Ability(500, 0, Goku::miniGenki)));
    }

    // ---------- Z: Kamehameha ----------

    // Public: Mestre Kame teaches this same Kamehameha as a starting technique (Powers.KAMEHAMEHA).
    public static boolean kamehameha(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        boolean kaioken = SubCommon.hasState(caster, DbCommon.KAIOKEN);
        int color = kaioken ? Db.RED : Db.KAME;
        float big = kaioken ? 2 : 1;
        int ball = SubNet.newId();
        int beam = SubNet.newId();
        int most = 60;
        int bossCharge = 20 + SubCommon.RANDOM.nextInt(40);
        int bossBeam = 20 + SubCommon.RANDOM.nextInt(40);
        SubCommon.pose(caster, "goku.kame_carga");
        int golpe = kaioken ? GokuNet.KAME_KAIO : GokuNet.KAME;
        GokuNet.cena(level, caster, golpe, 0, DbCommon.hands(caster), DbCommon.aim(caster), ball, beam);
        // The charge has no aura any more (Stark 2026-11-29, preview approved): light rays leak out of the ball in a crown
        // round the aim, three thin threads circle it and the place turns blue (GokuNet.CHARGE, drawn by GokuFx). It
        // also stops the old charge aura from switching the Kaioken's own aura off when the beam fired.
        int[] fired = {-1};
        float[] charge = {0};
        Map<Integer, Integer> hitAt = new HashMap<>();
        Vec3[] lastEnd = {null};
        // In the Kaioken the same voice, deeper.
        float voice = kaioken ? 0.86f : 1;
        int[] hum = {MoveSound.held(level, DbCommon.hands(caster), ModSounds.GOKU_KAME_CARGA, voice)};
        Tasks.add(age -> {
            if (guard.broken()) {
                MoveSound.release(level, hum[0]);
                SubCommon.cutPose(caster, "goku.kame");
                GokuNet.cena(level, caster, golpe, GokuNet.CORTOU, caster.position(), Vec3.ZERO, 0, 0);
                SubNet.send(level, SubNet.KI_BALL, ball, DbCommon.cupped(caster, age, false), Vec3.ZERO, 0, color, 1);
                SubNet.send(level, SubNet.KI_BEAM, beam, DbCommon.hands(caster), Vec3.ZERO, 0, color, 1);
                if (fired[0] < 0) {
                    SubNet.send(level, GokuNet.CHARGE, ball, DbCommon.cupped(caster, age, false), DbCommon.aim(caster), charge[0], color, 2);
                }
                return true;
            }
            SubCommon.busy(caster, 3);
            Vec3 hm = DbCommon.hands(caster);
            if (fired[0] < 0) {
                // Ka... me... ha... me...
                Vec3 cup = DbCommon.cupped(caster, age, false);
                float k = SubCommon.smooth(age / 50f);
                charge[0] = k;
                boolean held = SubCommon.held(caster, age, bossCharge);
                if (held) {
                    Charge.report(caster, age / (double) most);
                }
                caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4, 3, false, false));
                SubNet.send(level, SubNet.KI_BALL, ball, cup, Vec3.ZERO, (0.06f + 0.16f * k) * big, color + 16, 0);
                SubNet.send(level, GokuNet.CHARGE, ball, cup, DbCommon.aim(caster), k, color, 0);
                if ((held || age < 10) && age < most) {
                    return false;
                }
                fired[0] = age;
                SubNet.send(level, SubNet.KI_BALL, ball, cup, Vec3.ZERO, 0, color, 1);
                SubNet.send(level, GokuNet.CHARGE, ball, cup, DbCommon.aim(caster), charge[0], color, 1);
                SubCommon.pose(caster, "goku.kame");
                GokuNet.cena(level, caster, golpe, 1, hm, DbCommon.aim(caster), charge[0], 0);
                GokuNet.velho(() -> DbCommon.screen(level, hm, 45));
                MoveSound.release(level, hum[0]);
                MoveSound.loose(level, hm, ModSounds.GOKU_KAME_SOLTA, 1, voice);
                hum[0] = MoveSound.held(level, hm, ModSounds.GOKU_KAME_FEIXE, voice);
            }
            int t = age - fired[0];
            boolean held = SubCommon.held(caster, age, fired[0] + bossBeam);
            // Held after letting go: the beam grows thicker (0.6 to 1.8).
            float thick = (0.6f + 1.2f * SubCommon.smooth((t - 4) / 54f)) * big;
            boolean end = t >= 64 || (t >= 16 && !held);
            Vec3 dir = DbCommon.aim(caster);
            double width = thick * 0.6 + 0.4;
            Vec3 reachEnd = DbCommon.beamEnd(caster, level, hm, dir, 40, width, false);
            Vec3 to = hm.add(reachEnd.subtract(hm).scale(Math.min(1, t / 5.0)));
            // Clash de poderes: a beam coming the other way (or a ball) locks it into a clash point
            if (Clash.done(beam)) {
                MoveSound.release(level, hum[0]);
                SubCommon.letGo(caster, "goku.kame");
                SubNet.send(level, SubNet.KI_BEAM, beam, hm, Vec3.ZERO, 0, color, 1);
                GokuNet.cena(level, caster, golpe, GokuNet.CORTOU, caster.position(), Vec3.ZERO, 0, 0);
                return true;
            }
            // in a clash: a special (Stark 2026-12-03: full charge 1.6, let go at once 60% of it), and the Kaioken's level
            // climbs on top of it up to an ult at x20 (Clash.KAIOKEN)
            float clashWeight = kaioken ? Clash.KAIOKEN[Math.min(3, kaiokenLevel(caster))] : Clash.ESPECIAL;
            to = Clash.beam(caster, level, beam, hm, to, width, clashWeight, kaioken ? 0xFF4A3A : 0x62C6FF,
                    (9 + 11 * charge[0]) * (kaioken ? KAIOKEN_BEAM : 1));
            if (Clash.locked(beam)) {
                end = false;
            }
            lastEnd[0] = to;
            SubNet.send(level, SubNet.KI_BEAM, beam, hm, to.subtract(hm), thick, color, end ? 1 : 0);
            float damage = (1.1f + 1.2f * charge[0]) * (float) Math.sqrt(thick / 0.6f) * (kaioken ? KAIOKEN_BEAM : 1);
            java.util.Set<Integer> before = new java.util.HashSet<>(hitAt.keySet());
            DbCommon.hurtAlong(caster, level, hm, to, width, damage, age, 4, hitAt, dir.scale(0.35));
            // Each tick the beam bites (every 4), whoever it bit jolts; its first touch on someone stops both bodies.
            boolean first = false;
            for (Map.Entry<Integer, Integer> bit : hitAt.entrySet()) {
                if (bit.getValue() == age && level.getEntity(bit.getKey()) instanceof LivingEntity bitten) {
                    boolean fresh = !before.contains(bit.getKey());
                    first |= fresh;
                    hitstop(bitten, fresh ? 3 : 1);
                }
            }
            if (first) {
                hitstop(caster, 2);
            }
            hum[0] = MoveSound.renew(level, hm, ModSounds.GOKU_KAME_FEIXE, voice, hum[0], t, 66);
            if (end) {
                MoveSound.release(level, hum[0]);
                Clash.forget(beam);
                SubCommon.letGo(caster, "goku.kame");
                // The blast at the end (Stark, 2026-11-09: a bit bigger), growing with how thick the beam got.
                float blast = (3.6f + 0.9f * thick) * (kaioken ? 1.4f : 1);
                GokuNet.cena(level, caster, golpe, 2, to, dir, blast, thick / big);
                Vec3 fim = to;
                GokuNet.velho(() -> DbCommon.boom(level, fim, blast, color, 4, null));
                MoveSound.loose(level, to, ModSounds.GOKU_KAME_FIM, 1, voice);
                // The ground under the end is torn up: a bowl of blocks, some thrown out.
                double ground = DbCommon.groundY(level, to);
                if (to.y - ground < 4) {
                    JjCommon.crater(level, new Vec3(to.x, ground, to.z), (3.2 + 1.4 * thick) * (kaioken ? 1.3 : 1), 1.5 + thick * 0.7, 18);
                }
                // The end blast: whoever it catches stops longer the thicker the beam got (3 to 6 ticks, one more with the Kaioken).
                int stop = Math.round(3 + 2.5f * (thick / big - 0.6f) / 1.2f) + (kaioken ? 1 : 0);
                for (LivingEntity e : Combat.inRadius(level, to, blast, caster)) {
                    hitstop(e, stop);
                }
                DbCommon.hurtRadius(caster, level, to, blast, (9 + 11 * charge[0]) * (kaioken ? KAIOKEN_BEAM : 1), 1.3, 0.45);
                return true;
            }
            return false;
        });
        return true;
    }

    // ---------- X: Instant Transmission ----------

    private static boolean teleport(LivingEntity caster, ServerLevel level) {
        LivingEntity target = looseAim(caster, TELE_RANGE);
        if (target == null) {
            SubCommon.warn(caster, "goku.tele_no_target", TELE_RANGE);
            return false;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Porta.locked(caster, target.position())) {
            return false;
        }
        // Instant (Stark, 2026-11-09): no wait with the fingers on the forehead. A flick of the fingers, he is gone the
        // same tick and appears behind the target, and the punch lands two ticks later: heavy, a real stun.
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubCommon.busy(caster, 10);
        int faisca = SubNet.newId();
        Vec3 testa = DbCommon.forehead(caster);
        Vec3 from = caster.position();
        Vec3 behind = target.position().subtract(SubCommon.flat(target.getLookAngle()).scale(1.2));
        // In the air the soul's body faces where it flies, not who it fights (in the 2026-11-13 test Goku came out in
        // front of Vegeta): behind is the far side from Goku, at its height.
        boolean flier = com.starkinhon.battlegroundsmod.combat.AirFight.target(caster) == target
                || com.starkinhon.battlegroundsmod.boss.AirCombat.flying(target);
        if (flier || SubCommon.solid(level, behind.add(0, 0.5, 0)) || SubCommon.solid(level, behind.add(0, 1.5, 0))) {
            behind = target.position().add(SubCommon.flat(target.position().subtract(from)).scale(1.2));
        }
        MoveSound.loose(level, behind, ModSounds.GOKU_TELE_SOME);
        Vec3 face = target.position().subtract(behind);
        float yaw = (float) (Mth.atan2(-face.x, face.z) * Mth.RAD_TO_DEG);
        // before he goes: whoever sees it copies his body as it stands
        GokuNet.cena(level, caster, GokuNet.TELE, 0, from, behind.subtract(from), yaw, faisca);
        SubNet.send(level, SubNet.SPARKS, faisca, testa, Vec3.ZERO, 0.25f, Db.GOLD_W, 1);
        GokuNet.velho(() -> SubNet.send(level, SubNet.VANISH, 0, from.add(0, 1, 0), Vec3.ZERO, 0, 0, 0));
        if (caster instanceof ServerPlayer player) {
            player.teleportTo(level, behind.x, behind.y, behind.z, yaw, player.getXRot());
        } else {
            caster.teleportTo(behind.x, behind.y, behind.z);
            caster.setYRot(yaw);
        }
        Vec3 la = behind;
        GokuNet.velho(() -> SubNet.send(level, SubNet.VANISH, 0, la.add(0, 1, 0), Vec3.ZERO, 0, 0, 0));
        // One move: the right fingers still on the forehead, the left fist gets there on tick 2.
        SubCommon.pose(caster, "goku.teletransporte");
        Tasks.later(2, () -> {
            if (guard.broken() || !target.isAlive() || !caster.isAlive()) {
                SubCommon.cutPose(caster, "goku.teletransporte");
                return;
            }
            Combat.hurt(caster, target, 14);
            // A real stun (over Stun.INTERRUPT_TICKS): it cuts off whatever the target was doing. Only this one, no hold
            // on top (one prison at a time).
            Stun.apply(target, 40);
            // Hitstop: both bodies stop on the fist for a moment, then the target flies (the heaviest single punch).
            hitstop(caster, 5);
            hitstop(target, 5);
            Vec3 away = target.position().subtract(caster.position());
            Tasks.later(4, () -> {
                if (target.isAlive()) {
                    Combat.push(target, away, 1.5, 0.3);
                }
            });
            Vec3 c = Combat.center(target);
            GokuNet.cena(level, caster, GokuNet.TELE, 1, c, away, 0, 0);
            GokuNet.velho(() -> {
                DbCommon.hit(level, c, 1.6f, Db.KAME_W);
                DbCommon.boom(level, c, 1.6f, Db.KAME_W, 4, null);
                DbCommon.screen(level, c, 56);
            });
            MoveSound.loose(level, c, ModSounds.GOKU_TELE_SOCO);
        });
        return true;
    }

    // ---------- C: Kaioken Rush ----------

    // One press (Stark 2026-11-26): the Kaioken flares up, he blinks onto the aimed target and lands the four hits and
    // the kick at once. The red lasts only the rush; the long buff stays with B (Kaioken x3 / x10 / x20). With B already
    // on, C just does the rush (and the kick ends B's Kaioken, as before).
    private static boolean kaioken(LivingEntity caster, ServerLevel level) {
        if (SubCommon.hasState(caster, DbCommon.KAIOKEN)) {
            return rush(caster, level);
        }
        if (rushTarget(caster) == null) {
            SubCommon.warn(caster, "goku.rush_no_target", RUSH_RANGE);
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubCommon.setState(caster, DbCommon.KAIOKEN, RUSH_KAIOKEN_TICKS);
        SubNet.send(level, SubNet.KI_AURA, caster.getId(), caster.position(), new Vec3(1, 0, 0), RUSH_KAIOKEN_TICKS, Db.RED, 1);
        outline(level, caster, RUSH_KAIOKEN_TICKS);
        GokuNet.velho(() -> DbCommon.screen(level, Combat.center(caster), 2));
        MoveSound.loose(level, caster.position(), ModSounds.GOKU_KAIO_ACENDE);
        Tasks.add(age -> {
            if (kaiokenLevel(caster) > 0) {
                // B raised it mid-rush: that loop owns the Kaioken (and its aura) now.
                return true;
            }
            if (guard.broken() || !SubCommon.hasState(caster, DbCommon.KAIOKEN) || age >= RUSH_KAIOKEN_TICKS) {
                SubCommon.clearState(caster, DbCommon.KAIOKEN);
                SubNet.send(level, SubNet.KI_AURA, caster.getId(), caster.position(), Vec3.ZERO, 0, Db.RED, 1);
                outline(level, caster, 0);
                return true;
            }
            return false;
        });
        return rush(caster, level);
    }

    // A looser aim for X and C (Stark 2026-11-26: from afar the exact aim missed): ~14 degrees round the crosshair.
    private static LivingEntity looseAim(LivingEntity caster, double range) {
        return SubCommon.aimedLoose(caster, range, LOOSE_AIM_DOT, e -> true);
    }

    private static LivingEntity rushTarget(LivingEntity caster) {
        LivingEntity target = looseAim(caster, RUSH_RANGE);
        if (target == null) {
            for (LivingEntity t : Combat.inCone(caster, 5, 0.4)) {
                return t;
            }
        }
        return target;
    }

    // The rush: four hits from different sides in a red blur, then a kick that launches; the Kaioken ends.
    private static boolean rush(LivingEntity caster, ServerLevel level) {
        LivingEntity target = rushTarget(caster);
        if (target == null) {
            SubCommon.warn(caster, "goku.rush_no_target", RUSH_RANGE);
            return false;
        }
        LivingEntity tgt = target;
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubCommon.busy(caster, 36);
        Stun.apply(tgt, 40);
        // The whole combo is one animation (tools/poses/subalmas/goku.js) and whoever takes it has theirs, the blows on the
        // same ticks as the hits below. Cut short, both stop.
        SubCommon.pose(caster, "goku.rush");
        SubCommon.pose(tgt, "goku.rush_alvo");
        Vec3 c0 = tgt.position();
        Vec3 fwd = SubCommon.flat(c0.subtract(caster.position()));
        Vec3 side = fwd.cross(new Vec3(0, 1, 0));
        // The spots round the target, as on the page: left, right, behind, front-left, then in front for the kick.
        Vec3[] spots = {c0.add(side.scale(-0.9)).add(fwd.scale(0.3)), c0.add(side.scale(0.9)).add(fwd.scale(0.5)), c0.add(fwd.scale(1.1)),
                c0.add(side.scale(-0.7)).add(fwd.scale(-0.8)), c0.add(fwd.scale(-0.95))};
        int[] hits = {4, 10, 16, 22};
        Vec3[] prev = {caster.position().add(0, 1, 0)};
        GokuNet.cena(level, caster, GokuNet.RUSH, 0, caster.position(), c0.subtract(caster.position()), 0, 0);
        for (int i = 0; i < 5; i++) {
            int k = i;
            int at = i < 4 ? hits[i] - 3 : 27;
            Tasks.later(at, () -> {
                if (guard.broken() || !tgt.isAlive()) {
                    SubCommon.cutPose(caster, "goku.rush");
                    SubCommon.cutPose(tgt, "goku.rush");
                    GokuNet.cena(level, caster, GokuNet.RUSH, GokuNet.CORTOU, caster.position(), Vec3.ZERO, 0, 0);
                    return;
                }
                Vec3 spot = spots[k];
                if (SubCommon.solid(level, spot.add(0, 0.5, 0)) || com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Porta.lockedJump(caster, spot)) {
                    spot = caster.position();
                }
                Vec3 face = tgt.position().subtract(spot);
                float yaw = (float) (Mth.atan2(-face.x, face.z) * Mth.RAD_TO_DEG);
                GokuNet.cena(level, caster, GokuNet.RUSH, 1, caster.position(), spot.subtract(caster.position()), k, yaw);
                if (caster instanceof ServerPlayer player) {
                    player.teleportTo(level, spot.x, spot.y, spot.z, yaw, player.getXRot());
                } else {
                    caster.teleportTo(spot.x, spot.y, spot.z);
                    caster.setYRot(yaw);
                }
                Vec3 de = prev[0];
                Vec3 ate = spot.add(0, 1, 0);
                GokuNet.velho(() -> SubNet.send(level, SubNet.STREAK, 0, de, ate.subtract(de), 0.9f, Db.RED, 4));
                prev[0] = ate;
                MoveSound.loose(level, spot, ModSounds.GOKU_KAIO_PISCA, 1, MoveSound.vary());
            });
            Tasks.later(at + 3, () -> {
                if (!tgt.isAlive() || !caster.isAlive()) {
                    return;
                }
                GokuNet.cena(level, caster, GokuNet.RUSH, 2, Combat.center(tgt), tgt.position().subtract(caster.position()), k, 0);
                if (k < 4) {
                    Combat.hurt(caster, tgt, 4);
                    Stun.apply(tgt, 12);
                    // A short stop on each of the four (the last one a little longer, the kick comes next).
                    hitstop(caster, k == 3 ? 3 : 2);
                    hitstop(tgt, k == 3 ? 3 : 2);
                    GokuNet.velho(() -> {
                        DbCommon.hit(level, Combat.center(tgt), 0.7f, Db.RED);
                        DbCommon.screen(level, Combat.center(tgt), 4);
                    });
                    MoveSound.loose(level, tgt.position(), ModSounds.GOKU_KAIO_SOCO, 1, MoveSound.vary());
                } else {
                    Combat.hurt(caster, tgt, 8);
                    // The kick: a longer stop on the foot, then the launch.
                    hitstop(caster, 4);
                    hitstop(tgt, 4);
                    Vec3 away = tgt.position().subtract(caster.position());
                    Tasks.later(3, () -> {
                        if (tgt.isAlive()) {
                            Combat.push(tgt, away, 1.6, 0.7);
                        }
                    });
                    GokuNet.velho(() -> {
                        DbCommon.hit(level, Combat.center(tgt), 1.2f, Db.RED);
                        DbCommon.screen(level, Combat.center(tgt), 3);
                    });
                    MoveSound.loose(level, tgt.position(), ModSounds.GOKU_KAIO_CHUTE);
                    SubCommon.clearState(caster, DbCommon.KAIOKEN);
                }
            });
        }
        return true;
    }

    // ---------- V: Genki Dama ----------

    private static boolean genki(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int id = SubNet.newId();
        int least = 40;
        int bossHold = 140 + SubCommon.RANDOM.nextInt(60);
        Vec3 feet = caster.position();
        SubCommon.pose(caster, "goku.genki");
        // The first 7 s it grows; held longer, the hum goes on over and over until the throw.
        int[] hum = {MoveSound.held(level, feet, ModSounds.GOKU_GENKI_JUNTA, 1), 0};
        com.starkinhon.battlegroundsmod.combat.Hover hover = com.starkinhon.battlegroundsmod.combat.Hover.lift(caster, level, GENKI_HEIGHT);
        int[] thrown = {-1};
        Vec3[] at = {null};
        Vec3[] vel = {Vec3.ZERO};
        LivingEntity[] locked = {null};
        float[] size = {0};
        Destructible.Attack[] ball = {null};
        Tasks.add(age -> {
            if (thrown[0] < 0) {
                if (guard.broken()) {
                    // Hit while gathering (a real stun): it is lost (and half the wait comes back), and he glides down.
                    hover.release(GENKI_GLIDE);
                    SubCommon.cutPose(caster, "goku.genki");
                    SubNet.send(level, SubNet.GENKI, id, caster.position(), feet, size[0], 0, 1);
                    MoveSound.release(level, hum[0]);
                    MoveSound.release(level, hum[1]);
                    MoveSound.loose(level, caster.position(), ModSounds.GOKU_GENKI_PERDE);
                    return true;
                }
                // Rising first (his own speed, the view glides up), then held still up there with the camera free.
                if (hover.tick()) {
                    Freeze.holdLookFree(caster, 2);
                }
                SubCommon.busy(caster, 3);
                if (age > 0 && age % 110 == 0) {
                    // Held for up to a minute: the arms stay up.
                    SubCommon.pose(caster, "goku.genki_segura");
                }
                float grow = SubCommon.smooth((age - 10) / 130f);
                // After the first seconds it keeps swelling slowly the whole minute (the blast grows far more).
                float more = (float) Math.pow(Math.min(1, age / (float) GENKI_FULL), 0.8);
                float r = 0.2f + 3.8f * grow + 3f * more;
                size[0] = r;
                Vec3 top = caster.position().add(0, 3.2 + 4 * grow + 3 * more, 0);
                boolean held = SubCommon.held(caster, age, bossHold);
                if (held) {
                    Charge.report(caster, age / (double) GENKI_FULL);
                }
                if (age >= 120 && (age - 120) % 100 == 0) {
                    // one comes in as the one before goes out
                    hum[1] = hum[0];
                    hum[0] = MoveSound.held(level, top, ModSounds.GOKU_GENKI_RONDA, 1);
                }
                if (age == GENKI_FULL) {
                    MoveSound.own(level, top, ModSounds.GOKU_GENKI_CHEIA);
                }
                if ((held || age < least) && age < GENKI_FULL + 200) {
                    SubNet.send(level, SubNet.GENKI, id, top, caster.position(), r, 1, 0);
                    return false;
                }
                thrown[0] = age;
                at[0] = top;
                // Locked on whoever is aimed at (or the nearest one in front; a boss takes its own target). Nobody: it
                // follows the crosshair the whole way.
                LivingEntity target = SubCommon.aimed(caster, GENKI_RANGE);
                if (target == null) {
                    double best = Double.MAX_VALUE;
                    for (LivingEntity e : Combat.inCone(caster, GENKI_RANGE, 0.93)) {
                        double d = e.distanceToSqr(caster);
                        if (d < best) {
                            best = d;
                            target = e;
                        }
                    }
                }
                if (target == null && caster instanceof Mob mob && mob.getTarget() != null && mob.getTarget().isAlive()) {
                    target = mob.getTarget();
                }
                // A player aiming at nobody: whoever they are fighting, if close enough (in the 2026-11-13 test Goku
                // landed after the rush, the crosshair fell on the ground and the Genki blew up on him).
                if (target == null && caster instanceof net.minecraft.world.entity.player.Player
                        && caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).foughtId >= 0
                        && level.getEntity(caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).foughtId) instanceof LivingEntity fought
                        && fought.isAlive() && Combat.isTarget(fought, caster) && fought.distanceTo(caster) <= GENKI_RANGE) {
                    target = fought;
                }
                locked[0] = target;
                vel[0] = genkiGoal(caster, locked[0]).subtract(top).normalize().scale(0.3);
                // Clash de poderes: thrown, it can lock with a beam or a ball coming the other way; a hakaizinho erases it.
                ball[0] = Destructible.trackClash(level, caster, top, size[0],
                        () -> SubNet.send(level, SubNet.GENKI, id, ball[0].pos(), caster.position(), size[0], 0, 1))
                        .hakai().clash(Clash.ULT, 0x7FD8FF, 16 + 14 * Math.min(1, thrown[0] / (float) GENKI_FULL))
                        .clashDraw(p -> SubNet.send(level, SubNet.GENKI, id, p, caster.position(), (float) ball[0].radius(), 0, 0));
                SubCommon.pose(caster, "goku.genki_lanca");
                MoveSound.release(level, hum[0]);
                MoveSound.release(level, hum[1]);
                MoveSound.loose(level, top, ModSounds.GOKU_GENKI_LANCA);
                hum[0] = MoveSound.held(level, top, ModSounds.GOKU_GENKI_VOO, 1);
            }
            int t = age - thrown[0];
            // Up there for the throw, then he glides down while the ball flies.
            if (t < GENKI_HANG) {
                hover.tick();
            } else {
                hover.release(GENKI_GLIDE);
            }
            if (ball[0] != null && ball[0].gone()) {
                // Taken by a clash (it made the blast) or erased: nothing more here.
                MoveSound.release(level, hum[0]);
                hover.release(GENKI_GLIDE);
                return true;
            }
            // Guided (Stark, 2026-11-09): it turns towards the target every tick, starting slow and speeding up.
            if (locked[0] != null && !locked[0].isAlive()) {
                locked[0] = null;
            }
            Vec3 goal = genkiGoal(caster, locked[0]);
            double speed = 0.3 + 1.0 * SubCommon.smooth(t / 30f);
            Vec3 want = goal.subtract(at[0]);
            if (want.lengthSqr() > 1.0E-4) {
                vel[0] = vel[0].lerp(want.normalize().scale(speed), 0.22);
            }
            Vec3 next = at[0].add(vel[0]);
            float r = size[0];
            // It lands on whoever it touches, on the ground or a wall in its way, or after 12 s in the air.
            boolean touch = !Combat.inRadius(level, next, r * 0.8 + 0.6, caster).isEmpty();
            Vec3 ahead = next.add(vel[0].lengthSqr() > 1.0E-4 ? vel[0].normalize().scale(r * 0.7) : Vec3.ZERO);
            boolean wall = SubCommon.solid(level, next) || SubCommon.solid(level, ahead);
            boolean arrived = locked[0] == null && caster instanceof Mob && next.distanceTo(goal) < r * 0.6 + 0.5;
            at[0] = next;
            if (ball[0] != null) {
                ball[0].move(next);
                ball[0].resize(r);
            }
            if (!touch && !wall && !arrived && t < 240) {
                SubNet.send(level, SubNet.GENKI, id, next, caster.position(), r, 0, 0);
                return false;
            }
            if (ball[0] != null) {
                ball[0].end();
            }
            MoveSound.release(level, hum[0]);
            SubNet.send(level, SubNet.GENKI, id, next, caster.position(), r, 0, 1);
            hover.release(GENKI_GLIDE);
            genkiBlast(caster, level, next, Math.min(1, thrown[0] / (float) GENKI_FULL), thrown[0] >= GENKI_FULL);
            return true;
        }, () -> {
            hover.release(GENKI_GLIDE);
            MoveSound.release(level, hum[0]);
        });
        return true;
    }

    // Where the guided ball heads: the locked target's body, or (nobody locked) the caster's crosshair.
    private static Vec3 genkiGoal(LivingEntity caster, LivingEntity target) {
        if (target != null) {
            return Combat.center(target);
        }
        return Combat.raycastPoint(caster, GENKI_RANGE);
    }

    // The landing (Stark, 2026-11-09: "the more it charges, the more blocks, the more damage"): the blast radius goes from
    // about 7 blocks (2 s) to 52 (the full minute), the damage with it, and the full one can kill in one hit. The dome
    // of the approved explosion is sized to the real radius, so what is seen is what is hit and destroyed.
    private static void genkiBlast(LivingEntity caster, ServerLevel level, Vec3 at, float charge, boolean full) {
        double radius = 3 + 49 * Math.pow(charge, 0.7);
        double ground = DbCommon.groundY(level, at);
        boolean low = at.y - ground < 6;
        Vec3 c = low ? new Vec3(at.x, Math.min(at.y, ground + 1.5), at.z) : at;
        SubNet.send(level, SubNet.GENKI_BOOM, 0, c, new Vec3(low ? ground : c.y - 1, 0, 0), (float) (radius / 7), 0, 0);
        DbCommon.screen(level, c, charge >= 0.25f ? 57 : 47);
        MoveSound.loose(level, c, charge >= 0.6f ? ModSounds.GOKU_GENKI_ESTOURA_G : charge >= 0.12f ? ModSounds.GOKU_GENKI_ESTOURA_M : ModSounds.GOKU_GENKI_ESTOURA_P);
        float dmg0 = (float) (15 + 85 * Math.pow(charge, 0.8));
        // Hitstop: from 4 ticks (2 s of charge) to 10 (the full minute) on whoever it catches, and half on Goku.
        int stop = Math.round(4 + 6 * charge);
        hitstop(caster, Math.max(2, stop / 2));
        for (LivingEntity e : Combat.inRadius(level, c, radius, caster)) {
            hitstop(e, stop);
            double kk = 1 - 0.6 * Math.min(1, Combat.center(e).distanceTo(c) / radius);
            float dmg = (float) (dmg0 * kk);
            if (full) {
                // Full: one hit can kill, even someone stronger.
                dmg = Math.max(dmg, e.getMaxHealth() * 4);
            }
            Combat.hurtMagic(caster, e, dmg);
            Combat.pushFrom(e, c, (1.0 + 1.6 * charge) * kk, 0.6);
        }
        // The crater only when it lands on (or near) the ground; blown up high in the air it leaves the ground alone.
        if (low || at.y - ground < radius * 0.5) {
            DbCommon.bigCrater(level, new Vec3(c.x, ground, c.z), radius * 0.85, Math.max(2, radius * 0.35), (int) Math.max(4, radius / 2));
        }
    }

    // ---------- B: Kaioken x3 / x10 / x20 (Senhor Kaioh) ----------

    // The Kaioken level B raised it to (1 x3, 2 x10, 3 x20), 0 when it is off or only the plain one (C).
    public static int kaiokenLevel(LivingEntity entity) {
        Integer lv = LEVELS.get(entity.getUUID());
        return lv == null || !SubCommon.hasState(entity, DbCommon.KAIOKEN) ? 0 : lv;
    }

    // Each press goes one level up and refreshes the time (16 s). The key stays free until x20; the wait (30 s) starts
    // when it ends. Approved by Stark 2026-11-19: "levemente mais forte", each level with more consequence.
    private static boolean kaiokenUp(LivingEntity caster, ServerLevel level) {
        int lv = kaiokenLevel(caster);
        if (lv >= 3) {
            SubCommon.warn(caster, "goku.kaioken_max");
            return false;
        }
        boolean running = lv > 0;
        lv++;
        LEVELS.put(caster.getUUID(), lv);
        SubCommon.setState(caster, DbCommon.KAIOKEN, LEVEL_TICKS);
        // No pose any more (Stark 2026-11-29: the arms' pose looked wrong, "deixa ele sem pose mesmo").
        outline(level, caster, LEVEL_TICKS);
        SubCommon.busy(caster, 8);
        float scale = lv == 1 ? 1.15f : lv == 2 ? 1.35f : 1.6f;
        SubNet.send(level, SubNet.KI_AURA, caster.getId(), caster.position(), new Vec3(1, 0, 0), LEVEL_TICKS, Db.RED, scale);
        Vec3 c = Combat.center(caster);
        int nivel = lv;
        GokuNet.cena(level, caster, GokuNet.KAIO, 0, caster.position(), Vec3.ZERO, nivel, 0);
        GokuNet.velho(() -> {
            DbCommon.screen(level, c, 2);
            DbCommon.hit(level, c, 0.8f + 0.4f * nivel, Db.RED);
        });
        MoveSound.loose(level, caster.position(), lv == 1 ? ModSounds.GOKU_KAIOX_1 : lv == 2 ? ModSounds.GOKU_KAIOX_2 : ModSounds.GOKU_KAIOX_3);
        if (caster instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.goku.kaioken_x", TIMES[lv])
                    .withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
        }
        if (!running) {
            kaiokenLoop(caster, level);
        }
        DbCommon.cooldown(caster, PowerData.SLOT_EXTRA, 12);
        return false;
    }

    // The Kaioken's thin liquid outline on the body (Stark 2026-11-29, preview approved): red, the same at every level,
    // on while the Kaioken is (C's short one and B's), drawn by GokuFx. ticks 0 takes it off.
    private static void outline(ServerLevel level, LivingEntity caster, int ticks) {
        SubNet.send(level, GokuNet.OUTLINE, caster.getId(), caster.position(), Vec3.ZERO, ticks, 0, 0);
    }

    private static void kaiokenLoop(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int[] peak = {0};
        Tasks.add(age -> {
            boolean on = SubCommon.hasState(caster, DbCommon.KAIOKEN);
            int lv = kaiokenLevel(caster);
            if (guard.broken() || !on || lv == 0) {
                kaiokenEnd(caster, level, Math.max(peak[0], lv));
                return true;
            }
            peak[0] = Math.max(peak[0], lv);
            caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 6, lv, false, false));
            // A share of the max health every second (Stark 2026-12-03: the old fixed 2/3/4 was nothing at Tier 0 and
            // brutal at Tier 10), the same at every tier. Never kills: at the floor it switches off on its own.
            float max = caster.getMaxHealth();
            float drain = max * KAIOKEN_DRAIN[lv];
            float floor = max * KAIOKEN_FLOOR;
            if (age > 0 && age % 20 == 0) {
                if (caster.getHealth() - drain < floor) {
                    SubCommon.clearState(caster, DbCommon.KAIOKEN);
                    SubCommon.warn(caster, "goku.kaioken_limit");
                } else {
                    caster.setHealth(caster.getHealth() - drain);
                }
            }
            if (age % 40 == 20) {
                MoveSound.own(level, caster.position(), ModSounds.GOKU_KAIOX_RONDA);
            }
            if (!(caster instanceof Player) && age >= 30 && age % 10 == 0 && SubCommon.aimed(caster, 7) != null) {
                rush(caster, level);
            }
            return false;
        });
    }

    // The price when it ends (by time, by the rush, by a hit that breaks it): x10 leaves the body heavy, x20 locks it.
    private static void kaiokenEnd(LivingEntity caster, ServerLevel level, int peak) {
        LEVELS.remove(caster.getUUID());
        SubCommon.clearState(caster, DbCommon.KAIOKEN);
        SubNet.send(level, SubNet.KI_AURA, caster.getId(), caster.position(), Vec3.ZERO, 0, Db.RED, 1);
        outline(level, caster, 0);
        GokuNet.cena(level, caster, GokuNet.KAIO, 1, caster.position(), Vec3.ZERO, 0, 0);
        // Stark 2026-11-30: 40 s once it ends (was 30 s), "ele praticamente define uma luta"
        DbCommon.cooldown(caster, PowerData.SLOT_EXTRA, 800);
        if (!caster.isAlive()) {
            return;
        }
        if (peak < 3) {
            MoveSound.loose(level, caster.position(), ModSounds.GOKU_KAIOX_APAGA);
        }
        if (peak >= 2) {
            caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, peak >= 3 ? 100 : 60, peak >= 3 ? 2 : 1, false, true));
            caster.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, peak >= 3 ? 100 : 60, 0, false, true));
        }
        if (peak >= 3) {
            Stun.apply(caster, 30);
            SubCommon.warn(caster, "goku.kaioken_x20_fim");
            MoveSound.loose(level, caster.position(), ModSounds.GOKU_KAIOX_COBRA);
        }
    }

    // ---------- Shift+V: Mini Genki Dama (Senhor Kaioh) ----------

    private static boolean miniGenki(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int id = SubNet.newId();
        int bossHold = 24 + SubCommon.RANDOM.nextInt(20);
        SubCommon.pose(caster, "goku.mini");
        GokuNet.cena(level, caster, GokuNet.MINI, 0, DbCommon.hand(caster), caster.getLookAngle(), id, 0);
        int[] hum = {MoveSound.held(level, caster.position(), ModSounds.GOKU_MINI_CARGA, 1)};
        int[] thrown = {-1};
        Vec3[] at = {null};
        Vec3[] from = {null};
        Vec3[] vel = {Vec3.ZERO};
        LivingEntity[] locked = {null};
        float[] charge = {0};
        float[] size = {0};
        Destructible.Attack[] ball = {null};
        Tasks.add(age -> {
            if (thrown[0] < 0) {
                Vec3 hand = DbCommon.hand(caster);
                Vec3 ground = new Vec3(hand.x, DbCommon.groundY(level, hand), hand.z);
                if (guard.broken()) {
                    // Hit while charging: it is lost.
                    SubCommon.cutPose(caster, "goku.mini");
                    GokuNet.cena(level, caster, GokuNet.MINI, GokuNet.CORTOU, hand, Vec3.ZERO, 0, 0);
                    SubNet.send(level, KaiohNet.MINI_GENKI, id, hand, ground, size[0], 2, 0);
                    MoveSound.release(level, hum[0]);
                    MoveSound.loose(level, hand, ModSounds.GOKU_GENKI_PERDE, 0.7f, 1.4f);
                    return true;
                }
                SubCommon.busy(caster, 3);
                caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4, 2, false, false));
                float k = Math.min(1, age / (float) MINI_CHARGE);
                float u = 1 - k;
                charge[0] = k;
                size[0] = 0.12f + 0.6f * (1 - u * u * u);
                boolean held = SubCommon.held(caster, age, bossHold);
                if (held) {
                    Charge.report(caster, k);
                }
                if (age == MINI_CHARGE) {
                    MoveSound.own(level, hand, ModSounds.GOKU_MINI_CHEIA);
                }
                // Full, it can be held 3 s more before it goes on its own.
                if ((held || age < 10) && age < MINI_CHARGE + 60) {
                    SubNet.send(level, KaiohNet.MINI_GENKI, id, hand, ground, size[0], 0, 1);
                    return false;
                }
                thrown[0] = age;
                at[0] = hand;
                from[0] = hand;
                locked[0] = miniTarget(caster, level);
                vel[0] = genkiGoal(caster, locked[0]).subtract(hand).normalize().scale(0.9);
                // Clash de poderes: thrown, it can lock with a beam or a ball coming the other way; a hakaizinho erases it.
                ball[0] = Destructible.trackClash(level, caster, hand, size[0],
                        () -> SubNet.send(level, KaiohNet.MINI_GENKI, id, ball[0].pos(), caster.position(), size[0], 2, 0))
                        .hakai().clash(Clash.ESPECIAL, 0x9FE4FF, 8 + 6 * charge[0])
                        .clashDraw(p -> SubNet.send(level, KaiohNet.MINI_GENKI, id, p, caster.position(), (float) ball[0].radius(), 1, 0));
                SubCommon.pose(caster, "goku.mini_lanca");
                GokuNet.cena(level, caster, GokuNet.MINI, 1, hand, vel[0], size[0], 0);
                MoveSound.release(level, hum[0]);
                MoveSound.loose(level, hand, ModSounds.GOKU_MINI_LANCA);
                hum[0] = MoveSound.held(level, hand, ModSounds.GOKU_MINI_VOO, 1);
            }
            int t = age - thrown[0];
            if (ball[0] != null && ball[0].gone()) {
                MoveSound.release(level, hum[0]);
                return true;
            }
            // Guided (Stark 2026-11-19: "continua teleguiada"): it leaves towards where the target was and bends after
            // it, faster and tighter than the big one.
            if (locked[0] != null && !locked[0].isAlive()) {
                locked[0] = null;
            }
            Vec3 goal = genkiGoal(caster, locked[0]);
            double speed = 0.9 + 0.7 * SubCommon.smooth(t / 12f);
            Vec3 want = goal.subtract(at[0]);
            if (want.lengthSqr() > 1.0E-4) {
                vel[0] = vel[0].lerp(want.normalize().scale(speed), 0.3);
            }
            Vec3 next = at[0].add(vel[0]);
            float r = size[0];
            boolean touch = !Combat.inRadius(level, next, r + 0.7, caster).isEmpty();
            Vec3 ahead = next.add(vel[0].lengthSqr() > 1.0E-4 ? vel[0].normalize().scale(r) : Vec3.ZERO);
            boolean wall = SubCommon.solid(level, next) || SubCommon.solid(level, ahead);
            boolean arrived = locked[0] == null && caster instanceof Mob && next.distanceTo(goal) < r + 0.5;
            boolean far = next.distanceTo(from[0]) > MINI_RANGE + 20;
            at[0] = next;
            if (ball[0] != null) {
                ball[0].move(next);
                ball[0].resize(r);
            }
            if (!touch && !wall && !arrived && !far && t < 100) {
                SubNet.send(level, KaiohNet.MINI_GENKI, id, next, caster.position(), r, 1, 0);
                return false;
            }
            if (ball[0] != null) {
                ball[0].end();
            }
            MoveSound.release(level, hum[0]);
            SubNet.send(level, KaiohNet.MINI_GENKI, id, next, caster.position(), r, 2, 0);
            miniBlast(caster, level, next, charge[0]);
            return true;
        });
        return true;
    }

    // Who the thrown ball locks on: the aimed one, the nearest in front, a mob's own target, or whoever the player fights.
    private static LivingEntity miniTarget(LivingEntity caster, ServerLevel level) {
        LivingEntity target = SubCommon.aimed(caster, MINI_RANGE);
        if (target == null) {
            double best = Double.MAX_VALUE;
            for (LivingEntity e : Combat.inCone(caster, MINI_RANGE, 0.93)) {
                double d = e.distanceToSqr(caster);
                if (d < best) {
                    best = d;
                    target = e;
                }
            }
        }
        if (target == null && caster instanceof Mob mob && mob.getTarget() != null && mob.getTarget().isAlive()) {
            target = mob.getTarget();
        }
        if (target == null && caster instanceof Player
                && caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).foughtId >= 0
                && level.getEntity(caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).foughtId) instanceof LivingEntity fought
                && fought.isAlive() && Combat.isTarget(fought, caster) && fought.distanceTo(caster) <= MINI_RANGE) {
            target = fought;
        }
        return target;
    }

    // The landing (preview v3): 4 ticks sinking in, pulling the dust (whoever is touched is held there), then the column
    // of light: what is round it and in the column takes the hit, a real stun, thrown up and out, and a small crater.
    private static void miniBlast(LivingEntity caster, ServerLevel level, Vec3 at, float charge) {
        double ground = DbCommon.groundY(level, at);
        boolean low = at.y - ground < 4;
        Vec3 c = low ? new Vec3(at.x, ground, at.z) : at;
        float size = 0.7f + 0.5f * charge;
        Vec3 pe = new Vec3(low ? ground : at.y - 1, at.y, 0);
        GokuNet.cena(level, caster, GokuNet.MINI, 2, at, pe, size, charge);
        GokuNet.velho(() -> SubNet.send(level, KaiohNet.MINI_GENKI_BOOM, 0, c, pe, size, SubCommon.RANDOM.nextInt(1000), 0));
        MoveSound.loose(level, at, ModSounds.GOKU_MINI_SUGA);
        for (LivingEntity e : Combat.inRadius(level, at, 2.5, caster)) {
            Stun.apply(e, 30);
        }
        Tasks.later(4, () -> {
            double radius = 3.5 + 1.5 * charge;
            double column = 2.2 * size;
            double top = c.y + 14 * size;
            float dmg = 10 + 22 * charge;
            GokuNet.velho(() -> DbCommon.screen(level, c, 60));
            MoveSound.loose(level, c, ModSounds.GOKU_MINI_ESTOURA);
            java.util.Set<LivingEntity> hit = new java.util.HashSet<>(Combat.inRadius(level, at, radius, caster));
            // The column hits whoever is in it, up to its top (a flier over the blast too).
            for (LivingEntity e : Combat.inRadius(level, new Vec3(c.x, (c.y + top) / 2, c.z), (top - c.y) / 2 + column, caster)) {
                Vec3 ec = Combat.center(e);
                if (Math.hypot(ec.x - c.x, ec.z - c.z) <= column + e.getBbWidth() / 2 && ec.y >= c.y - 1 && ec.y <= top) {
                    hit.add(e);
                }
            }
            int stop = Math.round(3 + 2 * charge);
            if (!hit.isEmpty()) {
                hitstop(caster, 2);
            }
            for (LivingEntity e : hit) {
                hitstop(e, stop);
                double kk = 1 - 0.5 * Math.min(1, Combat.center(e).distanceTo(at) / radius);
                Combat.hurtMagic(caster, e, (float) (dmg * kk));
                Stun.apply(e, 30);
                Combat.pushFrom(e, c, 1.1 + 0.6 * charge, 0.9);
            }
            if (low) {
                JjCommon.crater(level, c, 2.6 + 1.6 * charge, 1.4 + 1.2 * charge, 16);
            }
        });
    }

    // In the Kaioken below x20, B goes one level up (the HUD's "press again", power/PressAgain).
    public static boolean kaiokenCanRise(LivingEntity caster) {
        int lv = kaiokenLevel(caster);
        return lv > 0 && lv < 3;
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        LEVELS.remove(caster.getUUID());
    }
}
