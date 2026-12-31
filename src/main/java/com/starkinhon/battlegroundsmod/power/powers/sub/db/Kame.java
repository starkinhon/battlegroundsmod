// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.db;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.clash.Clash;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stamina;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// Mestre Kame (SubAlma of Dragon Ball, tier 7), the approved forja/kame-kit page in the Realista+Anime style.
// Z Suiken (Drunken Fist): he staggers in, hiccups and every stumble is a blow (two crooked punches, a spin, a low sweep
//   and both palms, irregular on purpose), and for 4 s 60% of the melee hits that come slip past him and he slaps back
//   a crooked palm (DbCommon.onIncomingDamage). Z again: the palm right away.
// X Max Power: he swells (1.4x bigger), the shirt bursts, the blue aura rises: punches +40%. X again (or by itself after
//   3 s): the Kamehameha Max from the hip, and he is skinny again.
// C Bankoku Bikkuri Sho: two blue lightning bolts with white cores (and branches) from the hands hold the target shaking
//   for 2.5 s, then a burst knocks it down, stunned long enough to start the Mafuba.
// V Mafuba (only on a stunned target, e.g. right after the C): a gale of green speed lines and a green tornado lift the target spinning (the screen twists round it,
//   flashing white between the cuts), the wind runs into the jar with the target shrinking inside, the lid falls and the
//   魔封波 seal sticks. Sealed 6 s: with 20% of life or less it dies sealed; with more it breaks the jar and comes out
//   with 15% less life. Kame is left on his knees with no stamina.
public final class Kame {
    public static final String MAFUBA_SEALED = "db_mafuba_sealed";
    private static final String MAX_FIRING = "db_kame_max_firing";
    private static final int SUIKEN_TICKS = 80;
    private static final int MAX_TICKS = 200;
    // Sealed in the jar after the lid shuts. The whole Mafuba holds the target 4 s at most (capture 3.4 s + this),
    // the ceiling of a SubAlma ult (rebalance 2026-11-20; it was 6.6 s + 6 s).
    private static final int SEAL_TICKS = 12;
    // A SubAlma's execution reaches 10% of life at most (rebalance 2026-11-20; it was 20%, the same as a divine's).
    private static final float EXECUTE_SHARE = 0.10f;
    // The blow of breaking out of the jar (~12% of the life of a player of Kame's tier).
    private static final float BREAK_DAMAGE = 28f;
    private static final int MAX_AUTO = 92;
    private static final ResourceLocation BIG = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "db_max_power");
    private static final ResourceLocation SHRINK = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "db_mafuba_shrink");

    private Kame() {
    }

    public static Power create() {
        return new Power("kame", 0xFF9A3A, 0.95f, List.of(
                new Ability(200, 0, Kame::suiken),
                new Ability(300, 0, Kame::maxPower),
                new Ability(240, 0, Kame::shock),
                new Ability(1800, 0, Kame::mafuba)));
    }

    // ---------- Z: Suiken ----------

    private static boolean suiken(LivingEntity caster, ServerLevel level) {
        if (SubCommon.hasState(caster, DbCommon.SUIKEN)) {
            // Z again: the crooked palm now, on whoever is in front.
            LivingEntity enemy = SubCommon.aimed(caster, 3.5);
            if (enemy == null) {
                for (LivingEntity t : Combat.inCone(caster, 3.5, 0.3)) {
                    enemy = t;
                    break;
                }
            }
            if (enemy == null) {
                SubCommon.warn(caster, "kame.palm_no_target");
            } else {
                palm(caster, level, enemy);
            }
            DbCommon.cooldown(caster, 0, 8);
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubCommon.setState(caster, DbCommon.SUIKEN, SUIKEN_TICKS);
        MoveSound.own(level, caster.position(), ModSounds.KAME_BEBE);
        LivingEntity foe = SubCommon.aimed(caster, 7);
        GokuNet.cena(level, caster, GokuNet.SUIKEN, 0, caster.position(), caster.getLookAngle(), foe != null ? 1 : 0, 0);
        if (foe != null) {
            SubCommon.pose(caster, "kame.suiken");
            drunkCombo(caster, level, foe, guard);
        }
        boolean[] swaying = {false};
        Tasks.add(age -> {
            if (guard.broken() || !SubCommon.hasState(caster, DbCommon.SUIKEN)) {
                if (guard.broken()) {
                    GokuNet.cena(level, caster, GokuNet.SUIKEN, GokuNet.CORTOU, caster.position(), Vec3.ZERO, 0, 0);
                    SubCommon.cutPose(caster, "kame.bebado");
                } else {
                    SubCommon.letGo(caster, "kame.bebado");
                }
                SubCommon.clearState(caster, DbCommon.SUIKEN);
                DbCommon.cooldown(caster, 0, 200);
                return true;
            }
            // The stagger is one long animation (his legs walk under it), out of the way of the combo, the palm and any
            // other technique, and back on after them.
            boolean other = SubCommon.hasState(caster, MOVING) || caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).busyTicks > 0;
            if (!other && !swaying[0]) {
                SubCommon.pose(caster, "kame.bebado");
            }
            swaying[0] = !other;
            // Walks crooked and changes direction on his own: hard to aim at.
            if (age % 12 == 0) {
                Vec3 side = SubCommon.flat(caster.getLookAngle()).cross(new Vec3(0, 1, 0));
                double s = SubCommon.RANDOM.nextBoolean() ? 0.32 : -0.32;
                caster.setDeltaMovement(caster.getDeltaMovement().add(side.scale(s)));
                caster.hurtMarked = true;
            }
            return false;
        });
        DbCommon.cooldown(caster, 0, 6);
        return false;
    }

    // Each blow with its own time, side, height and push (the irregular rhythm is the trick): two crooked punches, the
    // "almost fell" spin, the low sweep, and both palms with the manga frame.
    private static final int[][] DRUNK = {{19, 0, 25}, {22, 1, 20}, {38, 2, 45}, {41, 3, 30}, {55, 4, 100}};
    // The combo or the palm still on the body: the stagger waits for it.
    private static final String MOVING = "db_suiken_moving";

    private static void drunkCombo(LivingEntity caster, ServerLevel level, LivingEntity foe, SubCommon.Guard guard) {
        int[] next = {0};
        SubCommon.busy(caster, 60);
        SubCommon.setState(caster, MOVING, 66);
        Tasks.add(age -> {
            if (guard.broken() || !foe.isAlive() || next[0] >= DRUNK.length) {
                GokuNet.cena(level, caster, GokuNet.SUIKEN, 2, caster.position(), Vec3.ZERO, 0, 0);
                SubCommon.cutPose(caster, "kame.suiken");
                SubCommon.setState(caster, MOVING, 6);
                return true;
            }
            // Staggering in: closes the gap swaying side to side.
            // Not SubCommon.flat: that one is always 1 long, and the gap is needed.
            Vec3 to = foe.position().subtract(caster.position()).multiply(1, 0, 1);
            double gap = to.length();
            if (gap > 1.3 && gap < 9) {
                Vec3 side = to.normalize().cross(new Vec3(0, 1, 0));
                Vec3 step = to.normalize().scale(Math.min(0.35, gap - 1.2)).add(side.scale(0.12 * Mth.sin(age * 0.36f)));
                caster.setDeltaMovement(step.x, caster.getDeltaMovement().y, step.z);
                caster.hurtMarked = true;
            }
            if (age == 6) {
                MoveSound.own(level, caster.position(), ModSounds.KAME_SOLUCO);
            }
            int[] h = DRUNK[next[0]];
            if (age < h[0]) {
                return false;
            }
            next[0]++;
            if (foe.distanceTo(caster) > 3.2) {
                return false;
            }
            boolean last = h[1] == 4;
            Vec3 at = Combat.center(foe);
            Combat.hurt(caster, foe, last ? 6 : 2.5f);
            Stun.apply(foe, last ? 16 : 10);
            Combat.push(foe, foe.position().subtract(caster.position()), h[2] / 100.0 * (last ? 1.4 : 0.6), last ? 0.5 : 0.1);
            GokuNet.cena(level, caster, GokuNet.SUIKEN, 1, foe.position(), foe.position().subtract(caster.position()), h[1], 0);
            GokuNet.velho(() -> {
                SubNet.send(level, SubNet.KI_BOOM, 0, at, new Vec3(DbCommon.groundY(level, at), 0, 0), last ? 0.55f : 0.3f, Db.WHITE, 1000 + age);
                DbCommon.hit(level, at, last ? 0.9f : 0.5f, Db.WHITE);
                if (last) {
                    DbCommon.screen(level, at, 50);
                }
            });
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(foe, new ModPayloads.Hitstop(foe.getId(), last ? 3 : 1));
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.Hitstop(caster.getId(), last ? 3 : 1));
            MoveSound.loose(level, foe.position(), last ? ModSounds.KAME_EMPURRAO : ModSounds.KAME_TAPA, 1, MoveSound.vary());
            return last;
        });
    }

    // The crooked palm (Z again, or every dodge of the Suiken).
    public static void palm(LivingEntity kame, ServerLevel level, LivingEntity enemy) {
        palm(kame, level, enemy, false);
    }

    // Which side the next new look of a palm or a dodge goes to: never the same twice in a row.
    private static boolean lado;

    // The new look of it: the palm, the dodge, or both at once.
    static void palmaCena(LivingEntity kame, ServerLevel level, LivingEntity enemy, boolean dodge, boolean slap) {
        lado = !lado;
        GokuNet.cena(level, kame, GokuNet.PALMA, 0, enemy.position(), enemy.position().subtract(kame.position()), lado ? 1 : 0, slap ? dodge ? 1 : 0 : 2);
    }

    static void palm(LivingEntity kame, ServerLevel level, LivingEntity enemy, boolean dodge) {
        palmaCena(kame, level, enemy, dodge, true);
        SubCommon.pose(kame, "kame.palma");
        SubCommon.setState(kame, MOVING, 11);
        Combat.hurt(kame, enemy, 4);
        Stun.apply(enemy, 10);
        Combat.push(enemy, enemy.position().subtract(kame.position()), 0.6, 0.15);
        GokuNet.velho(() -> {
            DbCommon.hit(level, Combat.center(enemy), 0.5f, Db.WHITE);
            DbCommon.screen(level, Combat.center(enemy), 4);
        });
        MoveSound.loose(level, enemy.position(), ModSounds.KAME_PALMA, 1, MoveSound.vary());
    }

    // ---------- X: Max Power ----------

    private static boolean maxPower(LivingEntity caster, ServerLevel level) {
        if (SubCommon.hasState(caster, DbCommon.MAX_POWER)) {
            if (!SubCommon.hasState(caster, MAX_FIRING)) {
                kamehamehaMax(caster, level);
            }
            DbCommon.cooldown(caster, 1, 80);
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        // fired[1]: the Kamehameha Max left the hands (the steam is swept back)
        boolean[] fired = {false, false};
        SubCommon.setState(caster, DbCommon.MAX_POWER, MAX_TICKS);
        MAX_SHOT.put(caster.getId(), fired);
        SubCommon.pose(caster, "kame.max");
        SubCommon.busy(caster, 14);
        // No blue aura any more (Stark 2026-11-29, preview approved): steam rising from him, a ring of dust at each pump of
        // the swell and his body throbbing (CargaNet.KAME_MAX, drawn by CargaKame); the FLEX keeps only the shirt (b = 1).
        GokuNet.cena(level, caster, GokuNet.FORCA, 0, caster.position(), Vec3.ZERO, 0, 0);
        GokuNet.velho(() -> {
            SubNet.send(level, SubNet.FLEX, 0, caster.position(), Vec3.ZERO, 0, 1, 0);
            DbCommon.screen(level, Combat.center(caster), 8);
        });
        MoveSound.own(level, caster.position(), ModSounds.KAME_INFLA);
        Tasks.add(age -> {
            boolean on = SubCommon.hasState(caster, DbCommon.MAX_POWER) && !guard.broken();
            // He swells over a second and goes back the same way.
            setSize(caster, on ? 0.4 * SubCommon.smooth(age / 20f) : 0);
            boolean firing = SubCommon.hasState(caster, MAX_FIRING);
            float pumpNow = 0;
            if (on && !firing) {
                // the swell's three pumps, then a weaker one every 1.3 s while he waits
                pumpNow = age == 1 ? 0.7f : age == 8 ? 0.85f : age == 15 ? 1f : age > 15 && (age - 15) % 26 == 0 ? 0.45f : 0;
                if (pumpNow > 0) {
                    if (age > 15) {
                        MoveSound.own(level, caster.position(), ModSounds.KAME_PULSA);
                    }
                    GokuNet.cena(level, caster, GokuNet.FORCA, 1, caster.position(), Vec3.ZERO, pumpNow, 0);
                    GokuNet.velho(() -> DbCommon.screen(level, caster.position(), 4));
                }
            }
            SubNet.send(level, CargaNet.KAME_MAX, caster.getId(), caster.position(), new Vec3(DbCommon.groundY(level, caster.position()), 0, 0),
                    firing ? (fired[1] ? 2 : 1) : 0, pumpNow, on ? 0 : 2);
            if (!on) {
                GokuNet.cena(level, caster, GokuNet.FORCA, GokuNet.CORTOU, caster.position(), Vec3.ZERO, 0, 0);
                SubCommon.cutPose(caster, "kame.max");
                MAX_SHOT.remove(caster.getId());
                SubCommon.clearState(caster, DbCommon.MAX_POWER);
                DbCommon.cooldown(caster, 1, 300);
                return true;
            }
            // Not pressed again: it goes by itself after 3 s (mobs and bosses as soon as someone is in their aim).
            boolean ready = caster instanceof Player ? age >= MAX_AUTO : age >= 60 && age % 10 == 0 && SubCommon.aimed(caster, 30) != null;
            if (ready && !fired[0] && !SubCommon.hasState(caster, MAX_FIRING)) {
                fired[0] = true;
                kamehamehaMax(caster, level);
            }
            return false;
        });
        DbCommon.cooldown(caster, 1, 10);
        return false;
    }

    // The Max Power's flags by caster (CargaKame needs to know when the Kamehameha Max left the hands).
    private static final Map<Integer, boolean[]> MAX_SHOT = new HashMap<>();

    private static void setSize(LivingEntity caster, double extra) {
        AttributeInstance scale = caster.getAttribute(Attributes.SCALE);
        if (scale == null) {
            return;
        }
        scale.removeModifier(BIG);
        if (extra > 0.001) {
            scale.addTransientModifier(new AttributeModifier(BIG, extra, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    // GokuNet.CHARGE's color + 100: the thin charge (GokuFx).
    private static final int THIN_KAME = Db.KAME + 100;

    // X again: the original Kamehameha, the strongest move of the SubAlma; the Max Power ends with it.
    private static void kamehamehaMax(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int cup = 26;
        int beamTicks = 44;
        int ball = SubNet.newId();
        int beam = SubNet.newId();
        SubCommon.setState(caster, MAX_FIRING, cup + beamTicks + 6);
        SubCommon.pose(caster, "kame.kamehameha");
        SubCommon.busy(caster, cup + beamTicks + 4);
        Map<Integer, Integer> hitAt = new HashMap<>();
        GokuNet.cena(level, caster, GokuNet.FORCA, 2, caster.position(), Vec3.ZERO, 0, 0);
        GokuNet.cena(level, caster, GokuNet.KAME_MAX, 0, caster.position(), DbCommon.aim(caster), ball, beam);
        MoveSound.own(level, DbCommon.hands(caster), ModSounds.KAME_MAX_CARGA);
        int[] hum = {0};
        Tasks.add(age -> {
            Vec3 hm = DbCommon.hands(caster);
            Vec3 cupAt = DbCommon.cupped(caster, age, false);
            if (guard.broken()) {
                MoveSound.release(level, hum[0]);
                SubCommon.cutPose(caster, "kame.kamehameha");
                GokuNet.cena(level, caster, GokuNet.KAME_MAX, GokuNet.CORTOU, caster.position(), Vec3.ZERO, 0, 0);
                SubNet.send(level, SubNet.KI_BALL, ball, cupAt, Vec3.ZERO, 0, Db.KAME, 1);
                SubNet.send(level, SubNet.KI_BEAM, beam, hm, Vec3.ZERO, 0, Db.KAME, 1);
                if (age < cup) {
                    SubNet.send(level, GokuNet.CHARGE, ball, cupAt, DbCommon.aim(caster), age / (float) cup, THIN_KAME, 2);
                }
                SubCommon.clearState(caster, DbCommon.MAX_POWER);
                return true;
            }
            SubCommon.busy(caster, 3);
            if (age < cup) {
                caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4, 4, false, false));
                SubNet.send(level, SubNet.KI_BALL, ball, cupAt, Vec3.ZERO, 0.1f + 0.32f * SubCommon.smooth(age / 22f) + 0.03f * Mth.sin(age * 2f), Db.KAME + 48, 0);
                // Goku's charge, thinner and shorter (Stark 2026-11-29: "pra parecer mais fraca")
                SubNet.send(level, GokuNet.CHARGE, ball, cupAt, DbCommon.aim(caster), age / (float) cup, THIN_KAME, 0);
                return false;
            }
            int t = age - cup;
            if (t == 0) {
                SubNet.send(level, SubNet.KI_BALL, ball, cupAt, Vec3.ZERO, 0, Db.KAME, 1);
                SubNet.send(level, GokuNet.CHARGE, ball, cupAt, DbCommon.aim(caster), 1, THIN_KAME, 1);
                boolean[] shot = MAX_SHOT.get(caster.getId());
                if (shot != null) {
                    shot[1] = true;
                }
                GokuNet.cena(level, caster, GokuNet.KAME_MAX, 1, hm, DbCommon.aim(caster), 0, 0);
                GokuNet.velho(() -> DbCommon.screen(level, hm, 45));
                MoveSound.loose(level, hm, ModSounds.KAME_MAX_SOLTA);
                hum[0] = MoveSound.held(level, hm, ModSounds.KAME_MAX_FEIXE, 1);
            }
            boolean end = t >= beamTicks;
            Vec3 dir = caster.getLookAngle();
            Vec3 reach = DbCommon.beamEnd(caster, level, hm, dir, 40, 1.1, false);
            Vec3 to = hm.add(reach.subtract(hm).scale(Math.min(1, t / 5.0)));
            // Clash de poderes: a beam coming the other way (or a ball) locks it into a clash point
            if (Clash.done(beam)) {
                MoveSound.release(level, hum[0]);
                SubCommon.letGo(caster, "kame.kamehameha");
                GokuNet.cena(level, caster, GokuNet.KAME_MAX, GokuNet.CORTOU, caster.position(), Vec3.ZERO, 0, 0);
                SubNet.send(level, SubNet.KI_BEAM, beam, hm, Vec3.ZERO, 0, Db.KAME, 1);
                return true;
            }
            to = Clash.beam(caster, level, beam, hm, to, 1.1, Clash.CARREGADO, 0x62C6FF, 14f);
            if (Clash.locked(beam)) {
                end = false;
            }
            SubNet.send(level, SubNet.KI_BEAM, beam, hm, to.subtract(hm), 1.27f + 0.11f * Mth.sin(t * 0.4f), Db.KAME, end ? 1 : 0);
            DbCommon.hurtAlong(caster, level, hm, to, 1.1, 3, age, 4, hitAt, dir.scale(0.4));
            hum[0] = MoveSound.renew(level, hm, ModSounds.KAME_MAX_FEIXE, 1, hum[0], t, 46);
            if (end) {
                MoveSound.release(level, hum[0]);
                // Breaks more than the first port (Stark, 2026-11-09), like the other beams: a bigger blast and crater.
                Clash.forget(beam);
                SubCommon.letGo(caster, "kame.kamehameha");
                Vec3 fim = to;
                GokuNet.cena(level, caster, GokuNet.KAME_MAX, 2, fim, dir, 0, 0);
                GokuNet.velho(() -> DbCommon.boom(level, fim, 4.6f, Db.KAME, 5, ModSounds.KAME_MAX_FIM));
                double ground = DbCommon.groundY(level, to);
                if (to.y - ground < 4) {
                    JjCommon.crater(level, new Vec3(to.x, ground, to.z), 4.6, 2.4, 36);
                }
                DbCommon.hurtRadius(caster, level, to, 4.2, 14, 1.6, 0.7);
                // Spent: skinny again.
                SubCommon.clearState(caster, DbCommon.MAX_POWER);
                return true;
            }
            return false;
        });
    }

    // ---------- C: Bankoku Bikkuri Sho ----------

    private static boolean shock(LivingEntity caster, ServerLevel level) {
        LivingEntity target = SubCommon.aimed(caster, 12);
        if (target == null) {
            SubCommon.warn(caster, "kame.shock_no_target", 12);
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        int aim = 6;
        // 2 s of shock + 1 s of stun: 3 s, the ceiling of a SubAlma's control (rebalance 2026-11-20, it was 5 s)
        int hold = 40;
        SubCommon.pose(caster, "kame.choque");
        SubCommon.busy(caster, aim + hold + 4);
        GokuNet.cena(level, caster, GokuNet.CHOQUE, 0, caster.position(), target.position().subtract(caster.position()), target.getId(), 0);
        int[] hum = {0};
        Tasks.add(age -> {
            if (age < aim) {
                if (guard.broken()) {
                    SubCommon.cutPose(caster, "kame.choque");
                    GokuNet.cena(level, caster, GokuNet.CHOQUE, GokuNet.CORTOU, caster.position(), Vec3.ZERO, 0, 0);
                }
                return guard.broken();
            }
            int t = age - aim;
            Vec3 body = Combat.center(target);
            // The shock comes at you from the front: a guard stops it and Kame is stunned (rebalance 2026-11-20, the
            // divines' rule).
            if (t == 0 && com.starkinhon.battlegroundsmod.combat.Defense.blockGrab(target, caster)) {
                SubCommon.cutPose(caster, "kame.choque");
                GokuNet.cena(level, caster, GokuNet.CHOQUE, GokuNet.CORTOU, caster.position(), Vec3.ZERO, 0, 0);
                return true;
            }
            if (t == 0) {
                // The two bolts run to the body (drawn from Kame's hands to the target, a new path every tick).
                SubNet.send(level, SubNet.SCREEN, caster.getId(), body, new Vec3(hold, 0, 0), 54, target.getId(), 0);
                GokuNet.cena(level, caster, GokuNet.CHOQUE, 1, body, Vec3.ZERO, 0, 0);
                Stun.apply(target, hold + 6);
                Vec3 at = target.position();
                Freeze.hold(target, hold, a -> at.add((SubCommon.RANDOM.nextDouble() - 0.5) * 0.08, 0, (SubCommon.RANDOM.nextDouble() - 0.5) * 0.08));
                MoveSound.loose(level, body, ModSounds.KAME_CHOQUE_PEGA);
                hum[0] = MoveSound.held(level, body, ModSounds.KAME_CHOQUE_RONDA, 1);
            }
            if (guard.broken() || !target.isAlive()) {
                MoveSound.release(level, hum[0]);
                SubCommon.cutPose(caster, "kame.choque");
                GokuNet.cena(level, caster, GokuNet.CHOQUE, GokuNet.CORTOU, caster.position(), Vec3.ZERO, 0, 0);
                SubNet.send(level, SubNet.SCREEN, caster.getId(), body, new Vec3(0, 0, 0), 54, target.getId(), 0);
                Freeze.free(target);
                return true;
            }
            caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4, 4, false, false));
            if (t % 5 == 0) {
                Combat.hurtMagic(caster, target, 1);
            }
            if (t < hold) {
                return false;
            }
            // The burst that knocks it down.
            Freeze.free(target);
            Combat.hurtMagic(caster, target, 8);
            // A real stun (Stark, 2026-11-09): time to start the Mafuba, which needs a stunned target. It was 20 ticks, under
            // Stun.INTERRUPT_TICKS, so it never counted as a real stun: only the shock's own stun was left, ending 2 ticks
            // after Kame could act again (and on a boss, halved to 23, never real at all). Stark 2026-11-29: "pegou na
            // quinta tentativa". Now a real stun in full (bosses too) plus the opening mark below.
            Stun.apply(target, BURST_STUN, true);
            SubCommon.setState(target, mafubaOpen(caster), MAFUBA_WINDOW);
            Combat.push(target, target.position().subtract(caster.position()), 1.1, 0.45);
            GokuNet.cena(level, caster, GokuNet.CHOQUE, 2, body, Vec3.ZERO, 0, 0);
            GokuNet.velho(() -> {
                SubNet.send(level, SubNet.KI_BOOM, 0, body, new Vec3(DbCommon.groundY(level, body), 0, 0), 0.6f, Db.KAME_W, 1000 + SubCommon.RANDOM.nextInt(100));
                DbCommon.hit(level, body, 0.9f, Db.KAME_W);
                DbCommon.screen(level, body, 46);
            });
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(target, new ModPayloads.Hitstop(target.getId(), 3));
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.Hitstop(caster.getId(), 3));
            MoveSound.release(level, hum[0]);
            MoveSound.loose(level, body, ModSounds.KAME_CHOQUE_ESTOURA);
            return true;
        });
        return true;
    }

    // ---------- V: Mafuba ----------

    private static void shrink(LivingEntity target, double k) {
        AttributeInstance scale = target.getAttribute(Attributes.SCALE);
        if (scale == null) {
            return;
        }
        scale.removeModifier(SHRINK);
        if (k > 0.001) {
            scale.addTransientModifier(new AttributeModifier(SHRINK, -Math.min(0.97, k), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static Vec3 bezier(Vec3 a, Vec3 b, Vec3 c, double t) {
        return a.lerp(b, t).lerp(b.lerp(c, t), t);
    }

    // The Mafuba has a stunned target in the aim right now (the HUD lights the V: SubHud).
    public static boolean mafubaReady(LivingEntity caster) {
        LivingEntity target = mafubaTarget(caster);
        return target != null && mafubaOpenOn(caster, target);
    }

    // Stark 2026-11-26: the C throws the target up and the exact aim kept missing it in the air ("o Mafuba não pega mais
    // no ar"). Now 20 blocks (was 14) and a loose aim that looks for the STUNNED one within ~18 degrees of the crosshair.
    private static final int MAFUBA_RANGE = 20;

    // The C's burst opens the Mafuba on its target for this long (Stark 2026-11-29: right after the C it still said it
    // needed the C), even if the stun is shortened or wears off first. Only for the Kame who cast that C.
    private static final int BURST_STUN = Stun.INTERRUPT_TICKS;
    private static final int MAFUBA_WINDOW = 50;

    private static String mafubaOpen(LivingEntity caster) {
        return "db_kame_mafuba_open_" + caster.getUUID();
    }

    private static boolean mafubaOpenOn(LivingEntity caster, LivingEntity target) {
        return Stamina.stunnable(target) || SubCommon.hasState(target, mafubaOpen(caster));
    }

    private static LivingEntity mafubaTarget(LivingEntity caster) {
        return SubCommon.aimedLoose(caster, MAFUBA_RANGE, 0.95, e -> mafubaOpenOn(caster, e));
    }

    private static boolean mafuba(LivingEntity caster, ServerLevel level) {
        LivingEntity target = mafubaTarget(caster);
        if (target == null) {
            SubCommon.warn(caster, "kame.mafuba_no_target", MAFUBA_RANGE);
            return false;
        }
        // Only on a stunned target (Stark, 2026-11-09): the Bankoku Bikkuri Sho (C) opens it.
        if (!mafubaOpenOn(caster, target)) {
            SubCommon.warn(caster, "kame.mafuba_needs_stun");
            return false;
        }
        SubCommon.clearState(target, mafubaOpen(caster));
        SubCommon.Guard guard = SubCommon.guard(caster);
        boolean boss = target instanceof SoulBoss b && b.isBoss();
        int sealTicks = boss ? SEAL_TICKS * 2 / 3 : SEAL_TICKS;
        // Stance, gale (the tornado grows and lifts it), the swirl in the air, into the jar, the lid.
        int stance = 9;
        int lift = 36;
        int pot = 52;
        int shut = 68;
        int kneel = 60;
        Vec3 look = SubCommon.flat(caster.getLookAngle());
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        Vec3 jar = SubCommon.ground(level, caster.position().add(look.scale(2.4)).add(right.scale(1.6)));
        Vec3 mouth = jar.add(0, 0.8, 0);
        Vec3 start = target.position();
        Vec3 air = start.add(0, 2.6, 0);
        Vec3 mid = air.lerp(mouth, 0.5).add(right.scale(0.5)).add(0, 2.4, 0);
        double floor = SubCommon.ground(level, start).y;
        int jarId = SubNet.newId();
        int gustId = SubNet.newId();
        int streamId = SubNet.newId();
        int swirlId = SubNet.newId();
        int funnelId = SubNet.newId();
        SubCommon.pose(caster, "kame.mafuba");
        SubCommon.busy(caster, shut);
        Freeze.holdLookFree(caster, shut);
        GokuNet.cena(level, caster, GokuNet.MAFUBA, 0, jar, start.subtract(caster.position()), target.getId(), jarId);
        SubNet.send(level, SubNet.JAR, jarId, jar, Vec3.ZERO, 0, 0, 0);
        MoveSound.own(level, jar, ModSounds.KAME_MAFUBA_POTE);
        Stun.apply(target, shut + 4);
        PowerLogic.seal(target, shut + sealTicks);
        Freeze.hold(target, shut, a -> {
            if (a < stance + 8) {
                return start;
            }
            if (a < lift) {
                return start.lerp(air, SubCommon.smooth((a - stance - 8) / (float) (lift - stance - 8)));
            }
            if (a < pot) {
                return air.add(Math.sin(a * 0.15) * 0.2, Math.sin(a * 0.25) * 0.15, 0);
            }
            float k = SubCommon.smooth(Math.min(1, (a - pot) / (float) (shut - pot - 2)));
            return bezier(air, mid, mouth.add(0, 0.25, 0), k).subtract(0, 0.9 * (1 - 0.97 * k), 0);
        });
        boolean[] done = {false};
        Tasks.add(age -> {
            if (done[0]) {
                return true;
            }
            if (guard.broken() && age < shut) {
                SubCommon.cutPose(caster, "kame.mafuba");
                GokuNet.cena(level, caster, GokuNet.MAFUBA, GokuNet.CORTOU, jar, Vec3.ZERO, 0, 0);
                // Kame was cut off before the lid shut: the target drops free.
                SubNet.send(level, SubNet.GALE, gustId, DbCommon.hands(caster), Combat.center(target), 0, 0, 1);
                SubNet.send(level, SubNet.GALE, streamId, mouth, Combat.center(target), 0, 1, 1);
                SubNet.send(level, SubNet.SPIRAL, swirlId, Combat.center(target), Vec3.ZERO, 0, 0, 1);
                SubNet.send(level, SubNet.TORNADO, funnelId, start, Vec3.ZERO, 0, 0, 1);
                SubNet.send(level, SubNet.JAR, jarId, jar, Vec3.ZERO, 1, 0, 1);
                shrink(target, 0);
                Freeze.free(target);
                return true;
            }
            if (!target.isAlive()) {
                SubCommon.cutPose(caster, "kame.mafuba");
                GokuNet.cena(level, caster, GokuNet.MAFUBA, GokuNet.CORTOU, jar, Vec3.ZERO, 0, 0);
                SubNet.send(level, SubNet.JAR, jarId, jar, Vec3.ZERO, 1, 0, 1);
                shrink(target, 0);
                return true;
            }
            Vec3 hm = DbCommon.hands(caster);
            Vec3 c = target.position().add(0, target.getBbHeight() * 0.5, 0);
            if (age == stance) {
                com.starkinhon.battlegroundsmod.combat.UltPrep.done(caster);
                MoveSound.own(level, hm, ModSounds.KAME_MAFUBA_VENTO);
            }
            // The white flash between the cuts, as in the reference.
            if (age == lift || age == pot) {
                GokuNet.velho(() -> DbCommon.screen(level, c, 55));
            }
            float k = Mth.clamp((age - stance) / (float) (lift - stance), 0, 1);
            if (age >= stance && age <= pot) {
                float aw = SubCommon.smooth((age - stance) / 6f);
                SubNet.send(level, SubNet.GALE, gustId, hm, c, aw, 0, age >= pot ? 1 : 0);
            }
            // The tornado round the target: it grows, stays while it spins in the air, then runs over to the jar.
            if (age >= stance + 8 && age <= shut) {
                float grow = SubCommon.smooth((k - 0.15f) / 0.6f);
                float e = age < pot ? 0 : SubCommon.smooth((age - pot) / (float) (shut - pot));
                Vec3 foot = new Vec3(start.x, floor, start.z).lerp(new Vec3(jar.x, jar.y, jar.z), e * 0.6);
                SubNet.send(level, SubNet.TORNADO, funnelId, foot, Vec3.ZERO, 5.5f * grow * (1 - e), SubCommon.smooth((k - 0.15f) / 0.3f) * (1 - e), age >= shut ? 1 : 0);
            }
            // The screen twisting round it.
            if (age >= stance && age <= shut) {
                float amt;
                float rad;
                if (age < lift) {
                    amt = 0.9f * k;
                    rad = 2.6f;
                } else if (age < pot) {
                    amt = 1.15f;
                    rad = 3.4f;
                } else {
                    float q = (age - pot) / (float) (shut - pot);
                    amt = 1 - 0.7f * q;
                    rad = 2.2f * (1 - 0.6f * q);
                }
                SubNet.send(level, SubNet.SPIRAL, swirlId, c, Vec3.ZERO, rad, amt, age >= shut ? 1 : 0);
            }
            // Into the jar: a river of wind from the mouth to the target, shrinking it as it goes.
            if (age >= pot && age <= shut) {
                float q = Mth.clamp((age - pot) / (float) (shut - pot - 2), 0, 1);
                shrink(target, 0.97 * SubCommon.smooth((q - 0.2f) / 0.75f));
                SubNet.send(level, SubNet.GALE, streamId, mouth, c, 1 - SubCommon.smooth((q - 0.85f) / 0.15f), 1 + q, age >= shut ? 1 : 0);
            }
            if (age < shut) {
                return false;
            }
            // The lid falls. EXECUTE_SHARE of life or less: it dies sealed. More: it will break the jar.
            done[0] = true;
            shrink(target, 0);
            boolean dies = target.getHealth() <= target.getMaxHealth() * EXECUTE_SHARE;
            GokuNet.cena(level, caster, GokuNet.MAFUBA, 1, jar, Vec3.ZERO, dies ? 0 : 1, sealTicks);
            SubNet.send(level, SubNet.JAR, jarId, jar, Vec3.ZERO, sealTicks, dies ? 0 : 1, 1);
            // The lid now, the talisman 8 ticks later: one recording.
            MoveSound.loose(level, jar, ModSounds.KAME_MAFUBA_TAMPA);
            Tasks.later(8, () -> {
                GokuNet.velho(() -> DbCommon.screen(level, mouth, 53));
            });
            seal(caster, level, target, jar, sealTicks, dies);
            // The cost: on his knees with no stamina.
            SubCommon.pose(caster, "kame.ajoelhado");
            Freeze.hold(caster, kneel);
            Stamina.exhaust(caster);
            return true;
        });
        return true;
    }

    private static void seal(LivingEntity caster, ServerLevel level, LivingEntity target, Vec3 jar, int sealTicks, boolean dies) {
        SubCommon.setState(target, MAFUBA_SEALED, sealTicks);
        Vec3 inside = jar.add(0, -0.2, 0);
        Freeze.hold(target, sealTicks, a -> inside);
        target.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, sealTicks, 0, false, false));
        Stun.apply(target, sealTicks);
        Tasks.later(sealTicks, () -> {
            SubCommon.clearState(target, MAFUBA_SEALED);
            target.removeEffect(MobEffects.INVISIBILITY);
            Freeze.free(target);
            if (!target.isAlive()) {
                return;
            }
            if (dies) {
                target.hurt(level.damageSources().indirectMagic(caster, caster), Float.MAX_VALUE);
                MoveSound.loose(level, jar, ModSounds.KAME_MAFUBA_APAGA);
                return;
            }
            // It breaks the jar and comes out hurt: a normal blow of the mod now (tier, Escudo and the like count), not 15%
            // of its max health straight past every defense (rebalance 2026-11-20).
            target.teleportTo(jar.x, jar.y + 0.1, jar.z);
            Combat.hurtMagic(caster, target, BREAK_DAMAGE);
            Combat.push(target, target.position().subtract(caster.position()), 0.9, 0.5);
            Stun.apply(target, 14);
            GokuNet.velho(() -> DbCommon.screen(level, jar, 20));
            MoveSound.loose(level, jar, ModSounds.KAME_MAFUBA_QUEBRA);
        });
        if (target instanceof Player) {
            SubCommon.warn(target, "kame.sealed");
        }
    }

    // In the Suiken, Z throws the crooked palm; in the Max Power, X fires the Kamehameha Max (the HUD's "press again", power/PressAgain).
    public static boolean palmReady(LivingEntity caster) {
        return SubCommon.hasState(caster, DbCommon.SUIKEN);
    }

    public static boolean maxReady(LivingEntity caster) {
        return SubCommon.hasState(caster, DbCommon.MAX_POWER) && !SubCommon.hasState(caster, MAX_FIRING);
    }
}
