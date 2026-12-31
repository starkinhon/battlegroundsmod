// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Byakuya (SubAlma of Bleach), the 2026-11-11 remake in the Realista+Anime style. The approved page
// (forja/bleach/byakuya-remake.html, byakuya.js) is the program: the client plays its timelines (client/fx/BleachFx, Bk)
// and this side does the same thing at the same moments. Ticks below = the page's seconds x 20.
// Z Senbonzakura: held (5 s, 32 blocks), a river of a thousand petal-blades leaves along the aim, bends by itself to the one
//   closest to the aim, chases it and coils round it, cutting (1st update: alive). No target: the straight river along the
//   aim, cutting whoever is in it (not right by him). Let go, it comes back.
// X Gokei: a sure hit (the aimed one, or the closest in front): the petals close a sphere round it while held (it can't
//   get out) and crush it from every side when let go; the more closed, the more damage.
// C Senka: shunpo behind the target (an afterimage stays) and two cuts on its back: a strong stun. A sure hit too.
// B Kido: tap = Hado 4 Byakurai (an instant thin bolt from his finger); hold = Bakudo 81 Danku (a wall of light in front of
//   him that stops what comes through it for 4.4 s).
// V Bankai Senbonzakura Kageyoshi: two rings of giant blades rise round him and turn into a storm of petals for 20 s
//   (Z and X stronger, the storm cuts whoever comes close). V again in the Bankai: Senkei, a thousand swords fence the
//   target in and fly into it. Shift+V in the Bankai: Shukei Hakuteiken, wings of light and one cut with all of it.
public final class Byakuya {
    public static final String BANKAI = "byakuya_bankai";
    private static final String SENKEI = "byakuya_senkei";
    private static final String REST = "byakuya_bankai_rest";
    private static final int BANKAI_TICKS = 400;
    private static final int REST_TICKS = 400;
    // The Gokei's sphere closing (and the longest it holds), and the wait between two Senkei in one Bankai (rebalance
    // 2026-11-20: 3 s let it land every 3 s).
    private static final int GOKEI_CLOSE = 44;
    private static final int SENKEI_WAIT = 200;
    // Z (Stark 2026-11-26: "poderia durar mais, ir mais longe"): 32 blocks (was 22), 5 s held (was 3; Bankai 6.5, was 4).
    public static final float SENBON_RANGE = 32;
    private static final int SENBON_TICKS = 100;
    // The least a Z lasts, held or not.
    static final int SENBON_MIN = 30;
    private static final int SENBON_TICKS_BANKAI = 130;

    private Byakuya() {
    }

    public static Power create() {
        return new Power("byakuya", 0xF4A6C6, 1.0f, List.of(
                new Ability(200, 0, Byakuya::senbonzakura),
                new Ability(200, 0, Byakuya::gokei),
                new Ability(160, 0, Byakuya::senka),
                new Ability(40, 0, Byakuya::bankai),
                new Ability(120, 0, Byakuya::kido)),
                Arrays.asList(null, null, null, new Ability(40, 0, Byakuya::hakuteiken), null));
    }

    public static boolean inBankai(LivingEntity caster) {
        return SubCommon.hasState(caster, BANKAI);
    }

    // What the bot reads (boss/SubKits.Byakuya): the V would do something now (the Bankai, or in it the Senkei once the
    // blades are up), and the Shift+V's Hakuteiken can go.
    public static boolean botVReady(LivingEntity caster) {
        if (!inBankai(caster)) {
            return !SubCommon.hasState(caster, REST);
        }
        return !SubCommon.hasState(caster, SENKEI) && BANKAI_TICKS - SubCommon.remaining(caster, BANKAI) >= 48;
    }

    public static boolean botHakuteikenReady(LivingEntity caster) {
        return inBankai(caster) && BANKAI_TICKS - SubCommon.remaining(caster, BANKAI) >= 48;
    }

    static Vec3 hand(LivingEntity caster) {
        Vec3 look = caster.getLookAngle();
        Vec3 right = SubCommon.flat(look).cross(new Vec3(0, 1, 0));
        return caster.position().add(0, caster.getBbHeight() * 0.62, 0).add(right.scale(0.38)).add(look.scale(0.45));
    }

    // A sure hit: the one aimed at, or else the closest in front of him.
    static LivingEntity target(LivingEntity caster, double range) {
        LivingEntity t = SubCommon.aimed(caster, range);
        if (t != null) {
            return t;
        }
        Vec3 look = caster.getLookAngle();
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : Combat.inRadius((ServerLevel) caster.level(), caster.getEyePosition(), range, caster)) {
            Vec3 to = Combat.center(e).subtract(caster.getEyePosition());
            double d = to.length();
            if (d < 0.5 || to.normalize().dot(look) < 0.55 || !Combat.lockable(e) || !caster.hasLineOfSight(e)) {
                continue;
            }
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        return best;
    }

    // ---------- Z: Senbonzakura ----------

    private static boolean senbonzakura(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        boolean big = inBankai(caster);
        // The Bankai's petals cut 20% harder (rebalance 2026-11-20: it was 50%, 47% of a life in one river).
        float damage = big ? 2.4f : 2f;
        int most = big ? SENBON_TICKS_BANKAI : SENBON_TICKS;
        int bossHold = 20 + SubCommon.RANDOM.nextInt(30);
        SubCommon.pose(caster, "byakuya.senbonzakura");
        MoveSound.own(level, caster.position(), ModSounds.BYAKUYA_SENBON_SOLTA);
        int river = MoveSound.held(level, caster.position(), ModSounds.BYAKUYA_SENBON_RIO, 1);
        SubNet.send(level, SubNet.BL_SENBON, caster.getId(), hand(caster), Vec3.ZERO, 0, big ? 1 : 0, 0);
        int[] back = {-1};
        Map<Integer, Integer> lastHit = new HashMap<>();
        int[] chase = {-1};
        int[] retarget = {0};
        Vec3[] lag = {Vec3.ZERO};
        float[] reach = {0};
        float[] coil = {0};
        Tasks.add(age -> {
            if (guard.broken()) {
                MoveSound.release(level, river);
                SubCommon.cutPose(caster, "byakuya.senbonzakura");
                SubNet.send(level, SubNet.BL_SENBON, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 1);
                return true;
            }
            SubCommon.busy(caster, 2);
            boolean held = SubCommon.held(caster, age, bossHold);
            // a tap still gives the river its time to find, reach and coil round the target (Stark 2026-11-30: it was 8
            // ticks, the petals came back before they ever cut)
            if (back[0] < 0 && (age >= most || (age >= SENBON_MIN && !held))) {
                back[0] = age;
                MoveSound.release(level, river);
                MoveSound.own(level, caster.position(), ModSounds.BYAKUYA_SENBON_VOLTA);
                SubCommon.letGo(caster, "byakuya.senbonzakura");
                SubNet.send(level, SubNet.BL_SENBON, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 1);
            }
            if (back[0] < 0 && held) {
                com.starkinhon.battlegroundsmod.combat.Charge.report(caster, age / (double) most);
            }
            Vec3 h = hand(caster);
            Vec3 aim = caster.getLookAngle();
            // 1st update (forja/bleach/byakuya-vivo.js): the river picks the one closest to the aim and chases it. It lets go
            // if the target dies, goes past 32 blocks or ends up behind him; then it looks for another (a short wait).
            LivingEntity tgt = chase[0] >= 0 && level.getEntity(chase[0]) instanceof LivingEntity le ? le : null;
            if (tgt != null && (!tgt.isAlive() || Combat.center(tgt).distanceTo(h) > SENBON_RANGE + 2
                    || Combat.center(tgt).subtract(caster.getEyePosition()).normalize().dot(aim) < 0)) {
                tgt = null;
            }
            if (tgt == null && chase[0] >= 0) {
                chase[0] = -1;
                retarget[0] = age + 10;
                SubNet.send(level, SubNet.BL_SENBON, caster.getId(), caster.position(), Vec3.ZERO, -1, 0, 2);
            }
            if (tgt == null && back[0] < 0 && age >= retarget[0]) {
                tgt = target(caster, SENBON_RANGE);
                if (tgt != null) {
                    chase[0] = tgt.getId();
                    lag[0] = Combat.center(tgt);
                    reach[0] = 0;
                    coil[0] = 0;
                    SubNet.send(level, SubNet.BL_SENBON, caster.getId(), caster.position(), Vec3.ZERO, tgt.getId(), 0, 2);
                }
            }
            if (tgt != null) {
                // the page's numbers: the point it aims at runs after the target with lag (exp 3.5/s), the head comes
                // 45 blocks/s, then 0.35 s to coil; coiled, a cut every 0.1 s on it (and on whoever is stuck right by it)
                lag[0] = lag[0].lerp(Combat.center(tgt), 1 - Math.exp(-0.05 * 3.5));
                double dist = lag[0].distanceTo(h);
                if (back[0] < 0) {
                    reach[0] = (float) Math.min(1, reach[0] + 0.05 * 45 / Math.max(dist, 1));
                    coil[0] = reach[0] >= 1 ? Math.min(1, coil[0] + 0.05f / 0.35f) : 0;
                } else {
                    coil[0] = Math.max(0, coil[0] - 0.05f / 0.15f);
                }
                if (coil[0] > 0.6f && back[0] < 0 && age % 2 == 0) {
                    for (LivingEntity t : Combat.inRadius(level, Combat.center(tgt), 1.6, caster)) {
                        t.invulnerableTime = 0;
                        Combat.hurt(caster, t, damage * 0.5f);
                        SubNet.send(level, SubNet.BL_CUT, caster.getId(), Combat.center(t), Vec3.ZERO, 0, 0, 0);
                        if (MoveSound.paced(level, caster, "byakuya_corta", 3)) {
                            MoveSound.loose(level, Combat.center(t), ModSounds.BYAKUYA_SENBON_CORTA, 0.7f, MoveSound.vary());
                        }
                    }
                }
                return back[0] >= 0 && age - back[0] >= 10;
            }
            // no target: the straight river of before. The page: it grows 45 blocks/s along the aim; whoever is more than 2
            // blocks out and within 1.6 of it takes a cut every 0.08 s (here every 2 ticks)
            float len = Math.min(SENBON_RANGE, age / 20f * 45);
            float backK = back[0] < 0 ? 0 : SubCommon.smooth((age - back[0]) / 9f);
            if (age % 2 == 0) {
                for (LivingEntity t : Combat.alongLine(level, h, h.add(aim.scale(len * (1 - backK))), 1.8, caster)) {
                    Vec3 c = Combat.center(t);
                    double along = c.subtract(h).dot(aim);
                    double side = c.subtract(h).subtract(aim.scale(along)).length();
                    if (along < 2 || side > 1.6 + t.getBbWidth() * 0.5) {
                        continue;
                    }
                    Integer last = lastHit.get(t.getId());
                    if (last != null && age - last < 2) {
                        continue;
                    }
                    lastHit.put(t.getId(), age);
                    t.invulnerableTime = 0;
                    Combat.hurt(caster, t, damage * 0.5f);
                    t.setDeltaMovement(t.getDeltaMovement().add(aim.scale(0.03)));
                    SubNet.send(level, SubNet.BL_CUT, caster.getId(), c, Vec3.ZERO, 0, 0, 0);
                    if (MoveSound.paced(level, caster, "byakuya_corta", 3)) {
                        MoveSound.loose(level, c, ModSounds.BYAKUYA_SENBON_CORTA, 0.7f, MoveSound.vary());
                    }
                }
            }
            return back[0] >= 0 && age - back[0] >= 10;
        });
        return true;
    }

    // ---------- X: Gokei ----------

    private static boolean gokei(LivingEntity caster, ServerLevel level) {
        LivingEntity target = target(caster, 26);
        if (target == null) {
            SubCommon.warn(caster, "byakuya.gokei_no_target", 26);
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        boolean big = inBankai(caster);
        int id = SubNet.newId();
        int bossHold = 20 + SubCommon.RANDOM.nextInt(40);
        Vec3 center = target.position().add(0, 1, 0);
        Vec3 spot = target.position();
        SubCommon.pose(caster, "byakuya.gokei");
        int closing = MoveSound.held(level, center, ModSounds.BYAKUYA_GOKEI_FECHA, 1);
        SubNet.send(level, SubNet.BL_GOKEI, id, center, Vec3.ZERO, caster.getId(), 0, 0);
        Tasks.add(age -> {
            if (guard.broken()) {
                MoveSound.release(level, closing);
                SubCommon.cutPose(caster, "byakuya.gokei");
                SubNet.send(level, SubNet.BL_GOKEI, id, center, Vec3.ZERO, caster.getId(), 1, 1);
                return true;
            }
            SubCommon.busy(caster, 2);
            // caught inside: it can't get out while the sphere closes (2.2 s now: with the crush's stun the whole Gokei holds
            // ~3 s, the ceiling of a SubAlma's control; rebalance 2026-11-20, it was up to 5.3 s)
            Freeze.hold(target, 2, a -> spot);
            float closed = SubCommon.smooth(age / (float) GOKEI_CLOSE);
            boolean held = SubCommon.held(caster, age, bossHold);
            if (held) {
                com.starkinhon.battlegroundsmod.combat.Charge.report(caster, closed);
            }
            if ((held || age < 6) && age < GOKEI_CLOSE) {
                return false;
            }
            SubCommon.letGo(caster, "byakuya.gokei");
            SubNet.send(level, SubNet.BL_GOKEI, id, center, Vec3.ZERO, caster.getId(), 0, 1);
            // the crush lands 0.16 s after letting go: 40% to 100% of the damage as it closed
            float damage = (8 + 14 * closed) * (big ? 1.35f : 1);
            Tasks.later(3, () -> {
                MoveSound.release(level, closing);
                MoveSound.loose(level, center, ModSounds.BYAKUYA_GOKEI_ESMAGA);
                if (target.isAlive() && caster.isAlive()) {
                    target.invulnerableTime = 0;
                    Combat.hurt(caster, target, damage);
                    Stun.apply(target, 14);
                }
            });
            return true;
        });
        return true;
    }

    // ---------- C: Senka ----------

    private static boolean senka(LivingEntity caster, ServerLevel level) {
        LivingEntity target = target(caster, 18);
        if (target == null) {
            SubCommon.warn(caster, "byakuya.senka_no_target", 18);
            return false;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Porta.locked(caster, target.position())) {
            return false;
        }
        Vec3 from = caster.position();
        Vec3 way = SubCommon.flat(target.position().subtract(from));
        // the page: he shows up 1.4 behind it (seen from where he was), facing it
        Vec3 behind = target.position().add(way.scale(1.4)).add(way.cross(new Vec3(0, 1, 0)).scale(0.2));
        if (SubCommon.solid(level, behind.add(0, 0.5, 0)) || SubCommon.solid(level, behind.add(0, 1.5, 0))) {
            behind = target.position().subtract(way.scale(1.3));
        }
        SubNet.send(level, SubNet.BL_SENKA, caster.getId(), from, Vec3.ZERO, target.getId(), 0, 0);
        Vec3 spot = behind;
        Vec3 face = target.position().subtract(spot);
        float yaw = (float) (Mth.atan2(-face.x, face.z) * Mth.RAD_TO_DEG);
        SubCommon.busy(caster, 14);
        Stun.apply(target, 14);
        Tasks.later(1, () -> {
            if (!caster.isAlive()) {
                return;
            }
            if (caster instanceof ServerPlayer player) {
                player.teleportTo(level, spot.x, spot.y, spot.z, yaw, player.getXRot());
            } else {
                caster.teleportTo(spot.x, spot.y, spot.z);
                caster.setYRot(yaw);
            }
            MoveSound.loose(level, spot, ModSounds.BYAKUYA_SENKA_SOME);
            SubCommon.pose(caster, "byakuya.senka");
        });
        int[] at = {2, 4};
        for (int hit = 0; hit < 2; hit++) {
            int k = hit;
            Tasks.later(at[hit], () -> {
                if (!target.isAlive() || !caster.isAlive()) {
                    return;
                }
                target.invulnerableTime = 0;
                Combat.hurt(caster, target, 6f);
                MoveSound.loose(level, target.position(), k == 0 ? ModSounds.BYAKUYA_SENKA_CORTA_1 : ModSounds.BYAKUYA_SENKA_CORTA_2);
                if (k == 1) {
                    // a strong stun: 1.5 s (bosses still keep at least 25 ticks after the halving)
                    Stun.apply(target, 52);
                }
            });
        }
        return true;
    }

    // ---------- B: Kido (tap Byakurai, hold Danku) ----------

    private static boolean kido(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int bossHold = SubCommon.RANDOM.nextBoolean() ? 0 : 20;
        Tasks.add(age -> {
            if (guard.broken()) {
                return true;
            }
            boolean held = SubCommon.held(caster, age, bossHold);
            if (!held && age < 5) {
                byakurai(caster, level);
                return true;
            }
            if (age >= 5) {
                danku(caster, level);
                return true;
            }
            return false;
        });
        return true;
    }

    private static void byakurai(LivingEntity caster, ServerLevel level) {
        LivingEntity target = target(caster, 30);
        Vec3 at = target != null ? Combat.center(target) : Combat.raycastPoint(caster, 30);
        SubCommon.pose(caster, "byakuya.byakurai");
        SubCommon.busy(caster, 8);
        SubNet.send(level, SubNet.BL_BYAKURAI, caster.getId(), at, Vec3.ZERO, target == null ? 0 : target.getId(), 0, 0);
        // (the bolt leaving at 4 is in it)
        MoveSound.own(level, caster.position(), ModSounds.BYAKUYA_BYAKURAI);
        // the bolt leaves his finger at 0.15 s and is there in 0.04 s
        Tasks.later(4, () -> {
            if (target != null && target.isAlive() && caster.isAlive()) {
                MoveSound.loose(level, at, ModSounds.BYAKUYA_BYAKURAI_BATE);
                Combat.hurtMagic(caster, target, 9);
                Vec3 d = at.subtract(caster.getEyePosition()).normalize();
                target.setDeltaMovement(target.getDeltaMovement().add(d.scale(0.6)).add(0, 0.25, 0));
                target.hurtMarked = true;
            }
        });
    }

    private static void danku(LivingEntity caster, ServerLevel level) {
        SubCommon.pose(caster, "byakuya.danku");
        SubCommon.busy(caster, 6);
        Vec3 feet = caster.position();
        Vec3 face = SubCommon.flat(caster.getLookAngle());
        Vec3 center = feet.add(face.scale(3.2)).add(0, 1.6, 0);
        SubNet.send(level, SubNet.BL_DANKU, caster.getId(), feet, face, 0, 0, 0);
        MoveSound.own(level, center, ModSounds.BYAKUYA_DANKU_ERGUE);
        SubDefense.shield(caster, level, center, face, 2.8, 88, -1, (s, attacker) -> {
            Vec3 hitAt = attacker == null ? center : center.add(SubCommon.flat(attacker.position().subtract(center)).scale(0.2))
                    .add(0, Mth.clamp(attacker.getEyeY() - 0.4 - center.y, -1.4, 1.4), 0);
            SubNet.send(level, SubNet.BL_DANKU, caster.getId(), hitAt, face, 0, 0, 1);
            if (MoveSound.paced(level, caster, "byakuya_danku", 2)) {
                MoveSound.loose(level, hitAt, ModSounds.BYAKUYA_DANKU_BATE);
            }
        });
    }

    // ---------- V: Bankai (V again: Senkei) ----------

    private static boolean bankai(LivingEntity caster, ServerLevel level) {
        if (inBankai(caster)) {
            return senkei(caster, level);
        }
        if (SubCommon.hasState(caster, REST)) {
            SubCommon.warn(caster, "byakuya.bankai_rest", (SubCommon.remaining(caster, REST) + 19) / 20);
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 feet = caster.position();
        SubCommon.setState(caster, BANKAI, BANKAI_TICKS);
        SubCommon.pose(caster, "byakuya.bankai");
        SubCommon.busy(caster, 30);
        // not crushed while the blades rise (the page: 0.45 s to 1.5 s)
        caster.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 32, 2, false, false));
        // (the sword going into the ground at 4 and the blades rising from 9 are in it)
        MoveSound.own(level, feet, ModSounds.BYAKUYA_BANKAI_ERGUE);
        SubNet.send(level, SubNet.BL_KAGEYOSHI, caster.getId(), feet, Vec3.ZERO, 0, 0, 0);
        Map<Integer, Integer> lastHit = new HashMap<>();
        Tasks.add(age -> {
            if (guard.broken() || !inBankai(caster)) {
                SubCommon.clearState(caster, BANKAI);
                SubCommon.setState(caster, REST, REST_TICKS);
                SubNet.send(level, SubNet.BL_KAGEYOSHI, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 1);
                MoveSound.loose(level, caster.position(), ModSounds.BYAKUYA_BANKAI_FIM);
                return true;
            }
            if (age == 42) {
                MoveSound.loose(level, feet, ModSounds.BYAKUYA_BANKAI_PETALAS);
            }
            // the storm (from 2.1 s, 4.2 blocks round him) cuts whoever comes into it
            if (age > 42 && age % 10 == 0) {
                for (LivingEntity t : Combat.inRadius(level, caster.position(), 5, caster)) {
                    if (t.distanceTo(caster) < 1.8) {
                        continue;
                    }
                    Integer last = lastHit.get(t.getId());
                    if (last != null && age - last < 10) {
                        continue;
                    }
                    lastHit.put(t.getId(), age);
                    t.invulnerableTime = 0;
                    Combat.hurt(caster, t, 1.5f);
                    SubNet.send(level, SubNet.BL_CUT, caster.getId(), Combat.center(t), Vec3.ZERO, 0, 0, 0);
                    if (MoveSound.paced(level, caster, "byakuya_corta", 3)) {
                        MoveSound.loose(level, Combat.center(t), ModSounds.BYAKUYA_SENBON_CORTA, 0.6f, MoveSound.vary());
                    }
                }
            }
            return false;
        });
        return true;
    }

    // Senkei: three rings of swords fence the target in (0.9 s), hold (to 1.3 s) and fly into it (1.85 s).
    private static boolean senkei(LivingEntity caster, ServerLevel level) {
        if (SubCommon.hasState(caster, SENKEI)) {
            SubCommon.warn(caster, "byakuya.senkei_busy");
            return false;
        }
        if (BANKAI_TICKS - SubCommon.remaining(caster, BANKAI) < 48) {
            SubCommon.warn(caster, "byakuya.bankai_rising");
            return false;
        }
        LivingEntity target = target(caster, 24);
        if (target == null) {
            SubCommon.warn(caster, "byakuya.gokei_no_target", 24);
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubCommon.setState(caster, SENKEI, SENKEI_WAIT);
        Vec3 spot = target.position();
        SubCommon.pose(caster, "byakuya.senkei");
        SubCommon.busy(caster, 12);
        SubNet.send(level, SubNet.BL_SENKEI, caster.getId(), spot, Vec3.ZERO, target.getId(), 0, 0);
        MoveSound.own(level, spot, ModSounds.BYAKUYA_SENKEI_CERCA);
        // fenced in: it can't leave until the swords land
        Freeze.hold(target, 37, a -> spot);
        Tasks.later(26, () -> MoveSound.loose(level, spot, ModSounds.BYAKUYA_SENKEI_VOA));
        Tasks.later(37, () -> {
            MoveSound.loose(level, spot, ModSounds.BYAKUYA_SENKEI_CRAVA);
            if (!guard.broken() && target.isAlive()) {
                target.invulnerableTime = 0;
                Combat.hurt(caster, target, 30);
                Stun.apply(target, 22);
            }
        });
        return true;
    }

    // ---------- Shift+V: Shukei Hakuteiken (in the Bankai) ----------

    private static boolean hakuteiken(LivingEntity caster, ServerLevel level) {
        if (!inBankai(caster)) {
            SubCommon.warn(caster, "byakuya.hakuteiken_needs_bankai");
            return false;
        }
        if (BANKAI_TICKS - SubCommon.remaining(caster, BANKAI) < 48) {
            SubCommon.warn(caster, "byakuya.bankai_rising");
            return false;
        }
        LivingEntity target = target(caster, 24);
        if (target == null) {
            SubCommon.warn(caster, "byakuya.gokei_no_target", 24);
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubNet.send(level, SubNet.BL_HAKUTEI, caster.getId(), caster.position(), Vec3.ZERO, target.getId(), 0, 0);
        SubCommon.pose(caster, "byakuya.hakuteiken");
        SubCommon.busy(caster, 30);
        caster.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30, 3, false, false));
        MoveSound.own(level, caster.position(), ModSounds.BYAKUYA_HAKU_ASAS);
        Vec3 start = caster.position();
        Vec3 spot = target.position();
        Freeze.hold(target, 24, a -> spot);
        Vec3 way = SubCommon.flat(spot.subtract(start));
        Vec3 end = spot.subtract(way.scale(1.6)).add(0, 0.9, 0);
        Tasks.add(age -> {
            if (guard.broken()) {
                SubCommon.cutPose(caster, "byakuya.hakuteiken");
                SubNet.send(level, SubNet.BL_HAKUTEI, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 1);
                return true;
            }
            // the page: he rises 1.6 (0.4 s to 0.9 s), flies to the target (to 1.15 s), cuts, comes down
            Vec3 p;
            if (age < 18) {
                p = start.add(0, 1.6 * SubCommon.smooth((age - 8) / 10f), 0);
            } else if (age < 23) {
                float k = SubCommon.smooth((age - 18) / 5f);
                p = start.add(0, 1.6, 0).lerp(end, k);
            } else {
                p = end.add(0, -Math.min(0.9, (age - 23) * 0.2), 0);
            }
            caster.setDeltaMovement(Vec3.ZERO);
            caster.fallDistance = 0;
            if (caster instanceof ServerPlayer player) {
                player.connection.teleport(p.x, p.y, p.z, player.getYRot(), player.getXRot());
            } else {
                caster.teleportTo(p.x, p.y, p.z);
            }
            if (age == 18) {
                MoveSound.own(level, p, ModSounds.BYAKUYA_HAKU_VOA);
            }
            if (age == 23) {
                MoveSound.loose(level, spot, ModSounds.BYAKUYA_HAKU_CORTA);
                if (target.isAlive()) {
                    target.invulnerableTime = 0;
                    Combat.hurt(caster, target, 42);
                    Stun.apply(target, 30);
                }
            }
            if (age >= 28) {
                // all of it in one cut: the Bankai is spent
                Tasks.later(30, () -> SubCommon.clearState(caster, BANKAI));
                return true;
            }
            return false;
        });
        return true;
    }
}
