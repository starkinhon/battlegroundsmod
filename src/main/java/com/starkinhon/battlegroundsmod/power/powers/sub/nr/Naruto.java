// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.nr;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Db;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Naruto (SubAlma of Naruto, tier 6), the Visualizador's Naruto tab.
// Z Rasengan: the chakra sphere (the Azul's glass, style 4) forms in the palm, he runs 14 blocks and drives it into the
//   target: it grinds for half a second and launches them ~16 blocks spinning like a drill. With clones alive it is the
//   Oodama Rasengan (twice as big, pushes harder).
// X Kage Bunshin: cross seal, three clones of 1 life appear in smoke and fight on their own. X again: he swaps places with
//   the clone closest to the target and punches from behind.
// C Uzumaki Naruto Rendan: four clones appear round the target and kick it up (U, ZU, MA, KI), he jumps over and comes
//   down with his heel: the target hits the ground.
// V Sage Mode: he sits and meditates 3 s (an enemy's hit breaks it), nature energy flows in, orange around the eyes. In the mode
//   (30 s) every punch reaches 2 blocks farther and hits harder (Kawazu Kumite). V again: the Rasenshuriken, thrown; at the
//   target a giant sphere of wind needles tears up the ground. It ends the mode.
// B Henge Armadilha (forja/naruto-kit, Stark 2026-11-11): a clone goes out in a puff where you aim (16 blocks) and
//   turns into a rock. Up to 45 s; when an enemy passes by it, it bursts into smoke, Naruto comes out behind them, molds
//   a Rasengan in a blink and drives it in (the Z's grind and launch). Two armed at most.
// Shift+B: the clone turns into a Fuuma Shuriken and you throw it. If the enemy dodges, it turns into Naruto behind
//   them and hits the Rasengan (the trick against Zabuza); if it hits, the Rasengan comes right after the cut.
public final class Naruto {
    private static final int SAGE_TICKS = 600;
    private static final int CLONE_TICKS = 400;
    private static final int TRAP_TICKS = 900;
    private static final int TRAP_MAX = 2;
    private static final Map<UUID, Integer> TRAPS = new HashMap<>();

    private Naruto() {
    }

    public static Power create() {
        return new Power("naruto", 0xFF8A1A, 1.05f, List.of(
                new Ability(160, 0, Naruto::rasengan),
                new Ability(300, 0, Naruto::kageBunshin),
                new Ability(260, 0, Naruto::rendan),
                new Ability(900, 0, Naruto::sage),
                new Ability(360, 0, Naruto::henge)),
                Arrays.asList(null, null, null, null, new Ability(360, 0, Naruto::fuuma)));
    }

    // The clones that fight (not the Rendan's puppets) of this caster.
    static List<NarutoClone> clones(LivingEntity caster, ServerLevel level) {
        List<NarutoClone> out = new ArrayList<>();
        for (NarutoClone c : level.getEntitiesOfClass(NarutoClone.class, new AABB(caster.blockPosition()).inflate(48))) {
            if (!c.isNoAi() && c.owner().map(caster.getUUID()::equals).orElse(false)) {
                out.add(c);
            }
        }
        return out;
    }

    static NarutoClone spawnClone(LivingEntity caster, ServerLevel level, Vec3 at, float yaw, int ticks, boolean puppet) {
        NarutoClone c = ModEntities.NARUTO_CLONE.get().create(level);
        if (c == null) {
            return null;
        }
        c.moveTo(at.x, at.y, at.z, yaw, 0);
        c.copy(caster, ticks, puppet);
        c.setYHeadRot(yaw);
        c.setYBodyRot(yaw);
        level.addFreshEntity(c);
        NarutoNet.fumaca(level, caster, at.add(0, 0.95, 0), 1, puppet ? 0.87f : 1.02f, 1);
        MoveSound.loose(level, at, ModSounds.NARUTO_FUMACA, 0.8f, MoveSound.vary());
        return c;
    }

    // A point beside the caster: x to his right, z ahead.
    private static Vec3 local(LivingEntity caster, double x, double z) {
        Vec3 f = SubCommon.flat(caster.getLookAngle());
        Vec3 r = f.cross(new Vec3(0, 1, 0));
        return caster.position().add(r.scale(x)).add(f.scale(z));
    }

    // U, ZU, MA, KI: each kick of the Rendan has its own.
    private static final List<Supplier<SoundEvent>> KICKS = List.of(ModSounds.NARUTO_UZUMAKI_1, ModSounds.NARUTO_UZUMAKI_2,
            ModSounds.NARUTO_UZUMAKI_3, ModSounds.NARUTO_UZUMAKI_4);

    // ---------- Z: Rasengan ----------

    public static boolean rasengan(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int id = SubNet.newId();
        boolean big = !clones(caster, level).isEmpty();
        float r = big ? 0.42f : 0.21f;
        int form = 40;
        // Twice the first port's run (Stark, 2026-11-09: the same reach pass as Dragon Ball).
        int dashEnd = 54;
        SubCommon.pose(caster, "naruto.rasengan_molda");
        SubCommon.busy(caster, form + 4);
        if (big) {
            // A clone helps mold it: the Oodama Rasengan.
            MoveSound.loose(level, caster.position(), ModSounds.NARUTO_FUMACA, 0.7f, MoveSound.vary());
        }
        // The Oodama has the same voice, deeper.
        float pitch = big ? 0.86f : 1;
        int[] voice = {MoveSound.held(level, caster.position(), ModSounds.NARUTO_RAS_MOLDA, pitch)};
        LivingEntity[] hit = {null};
        int[] contact = {-1};
        NarutoNet.cena(level, caster, NarutoNet.RASENGAN, 0, caster.position(), caster.getLookAngle(), id, big ? 1 : 0);
        Tasks.add(age -> {
            if (guard.broken()) {
                SubCommon.cutPose(caster, "naruto.rasengan");
                MoveSound.release(level, voice[0]);
                SubNet.send(level, SubNet.RASENGAN, id, caster.position(), Vec3.ZERO, 0, 0, 1);
                NarutoNet.corta(level, caster, NarutoNet.RASENGAN);
                return true;
            }
            Vec3 look = caster.getLookAngle();
            Vec3 hand = DbCommon.hand(caster);
            if (age < form) {
                float k = SubCommon.smooth((age - 6) / 28f);
                SubNet.send(level, SubNet.RASENGAN, id, hand.add(0, 0.22, 0).add(look.scale(0.05)), Vec3.ZERO, (0.04f + 0.17f * k) * r / 0.21f,
                        SubCommon.smooth((age - 6) / 6f), 2);
                return false;
            }
            if (contact[0] < 0) {
                if (age == form) {
                    SubCommon.pose(caster, "naruto.rasengan_corre");
                    MoveSound.release(level, voice[0]);
                    voice[0] = MoveSound.held(level, caster.position(), ModSounds.NARUTO_RAS_CORRE, pitch);
                    NarutoNet.cena(level, caster, NarutoNet.RASENGAN, 1, caster.position(), look, 0, 0);
                }
                Vec3 ball = hand.add(look.scale(0.18)).add(0, 0.05, 0);
                SubNet.send(level, SubNet.RASENGAN, id, ball, Vec3.ZERO, r, 1, 0);
                // Runs with the sphere in front.
                Vec3 run = SubCommon.flat(look).scale(1.3);   // ~18 blocks (Stark, 2026-11-11: reach to fight bosses)
                caster.setDeltaMovement(run.x, Math.min(caster.getDeltaMovement().y, 0.05), run.z);
                caster.hurtMarked = true;
                caster.fallDistance = 0;
                double reach = 1.3 + r + NrCommon.extraReach(caster);
                LivingEntity best = null;
                for (LivingEntity t : Combat.inRadius(level, ball.add(look.scale(reach * 0.5)), reach, caster)) {
                    if (best == null || t.distanceTo(caster) < best.distanceTo(caster)) {
                        best = t;
                    }
                }
                if (best != null) {
                    hit[0] = best;
                    contact[0] = age;
                    caster.setDeltaMovement(Vec3.ZERO);
                    caster.hurtMarked = true;
                    Freeze.hold(best, 10);
                    Freeze.hold(caster, 10);
                    SubCommon.busy(caster, 22);
                    SubCommon.pose(caster, "naruto.rasengan_bate");
                    LivingEntity touched = best;
                    // (grind only starts on the next tick)
                    NarutoNet.cena(level, caster, NarutoNet.RASENGAN, 2, front(best, look), look, best.getId(), 0);
                    NarutoNet.velho(() -> DbCommon.screen(level, Combat.center(touched), 0));
                    MoveSound.release(level, voice[0]);
                    MoveSound.loose(level, best.position(), ModSounds.NARUTO_RAS_BATE, 1, pitch);
                    MoveSound.own(level, best.position(), ModSounds.NARUTO_RAS_MOI);
                    return false;
                }
                if (age >= dashEnd) {
                    SubCommon.cutPose(caster, "naruto.rasengan");
                    MoveSound.release(level, voice[0]);
                    MoveSound.loose(level, ball, ModSounds.NARUTO_FUMACA, 0.6f, MoveSound.vary());
                    SubNet.send(level, SubNet.RASENGAN, id, ball, Vec3.ZERO, r, 1, 1);
                    NarutoNet.velho(() -> SubNet.send(level, SubNet.POOF, 0, ball, Vec3.ZERO, 0.6f, 0, 0));
                    NarutoNet.cena(level, caster, NarutoNet.RASENGAN, 4, ball, look, 0, 0);
                    SubCommon.warn(caster, "naruto.rasengan_miss");
                    return true;
                }
                return false;
            }
            return grind(caster, caster, NarutoNet.RASENGAN, hit[0], level, id, big, r, look, age - contact[0]);
        });
        return true;
    }

    // Where the ball touches t, coming along look.
    private static Vec3 front(LivingEntity t, Vec3 look) {
        return Combat.center(t).add(look.scale(-t.getBbWidth() * 0.5));
    }

    // The Rasengan grinding into t (a = ticks since the contact): small hits for half a second, then the blow that
    // launches them spinning like a drill (who, move: whose ball it is, for the new look). True when it is over. The stun holds a boss too (>= 25 ticks after its half).
    static boolean grind(LivingEntity owner, LivingEntity who, int move, LivingEntity t, ServerLevel level, int id, boolean big, float r, Vec3 look, int a) {
        Vec3 cp = front(t, look);
        if (a == 0) {
            NarutoNet.cena(level, who, move, 2, cp, look, t.getId(), 0);
        }
        if (a < 10) {
            // Grinds against the chest: several small hits.
            SubNet.send(level, SubNet.RASENGAN, id, cp, look, r + 0.12f * SubCommon.smooth(a / 4f), 1, 0);
            if (a % 2 == 0) {
                Combat.hurtMagic(owner, t, big ? 2.6f : 1.8f);
            }
            return false;
        }
        SubNet.send(level, SubNet.RASENGAN, id, cp, Vec3.ZERO, 0, 0, 1);
        Freeze.free(t);
        Combat.hurtMagic(owner, t, big ? 13 : 9);
        // 2.4 s: with the grind, 3 s held (rebalance 2026-11-20, it was 2.6 s)
        Stun.apply(t, 48);
        Combat.push(t, look, big ? 2.0 : 1.6, 0.6);
        NarutoNet.velho(() -> {
            DbCommon.hit(level, cp, 1.6f, Db.KAME);
            DbCommon.screen(level, cp, 18);
        });
        NarutoNet.cena(level, who, move, 3, cp, look, t.getId(), 0);
        MoveSound.loose(level, cp, ModSounds.NARUTO_RAS_SOLTA, 1, big ? 0.86f : 1);
        drill(level, t, 32);
        return true;
    }

    // The spiral of wind behind someone launched, for ticks.
    static void drill(ServerLevel level, LivingEntity t, int ticks) {
        Tasks.add(age -> {
            boolean end = age >= ticks || !t.isAlive();
            SubNet.send(level, SubNet.DRILL, t.getId(), Combat.center(t), Vec3.ZERO, 0.85f, 0, end ? 1 : 0);
            if (end && t.isAlive()) {
                NarutoNet.velho(() -> SubNet.send(level, SubNet.DUST, 0, t.position(), Vec3.ZERO, 1.4f, 0, 0));
            }
            return end;
        });
    }

    // ---------- X: Kage Bunshin ----------

    private static boolean kageBunshin(LivingEntity caster, ServerLevel level) {
        List<NarutoClone> alive = clones(caster, level);
        if (!alive.isEmpty()) {
            return swap(caster, level, alive);
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubCommon.pose(caster, "naruto.clones");
        SubCommon.busy(caster, 20);
        DbCommon.cooldown(caster, 1, 20);
        NarutoNet.cena(level, caster, NarutoNet.CLONES, 0, caster.position(), caster.getLookAngle(), 0, 0);
        double[][] homes = {{-1.6, 0.6}, {1.6, 0.6}, {0.7, -1.2}};
        List<NarutoClone> mine = new ArrayList<>();
        boolean[] swapped = {false};
        // Whoever he aims at as he seals: the clones go straight for it (Stark 2026-11-29).
        LivingEntity aimed = caster instanceof Mob ? null : SubCommon.aimed(caster, 40);
        float side = (float) (Math.random() * Math.PI * 2);
        Tasks.add(age -> {
            if (age < 18) {
                if (guard.broken()) {
                    NarutoNet.corta(level, caster, NarutoNet.CLONES);
                    return true;
                }
                return false;
            }
            int i = age - 18;
            if (i % 2 == 0 && i / 2 < homes.length) {
                if (guard.broken()) {
                    return true;
                }
                Vec3 at = SubCommon.ground(level, local(caster, homes[i / 2][0], homes[i / 2][1]));
                NarutoClone c = spawnClone(caster, level, at, caster.getYRot(), CLONE_TICKS, false);
                NarutoNet.cena(level, caster, NarutoNet.CLONES, 1, at, Vec3.ZERO, 0, 0);
                if (c != null) {
                    // Three sides of the target, a third of a turn apart.
                    c.slot(side + i / 2 * (float) (Math.PI * 2 / 3));
                    if (aimed != null && aimed.isAlive()) {
                        c.aimAt(aimed);
                    }
                    mine.add(c);
                }
                if (i / 2 == 0) {
                    MoveSound.own(level, caster.position(), ModSounds.NARUTO_CLONES);
                }
                return false;
            }
            if (i < 6) {
                return false;
            }
            mine.removeIf(c -> !c.isAlive() || c.isRemoved());
            if (mine.isEmpty() || !caster.isAlive()) {
                // All gone without a swap: now the cooldown runs.
                if (caster.isAlive() && !swapped[0]) {
                    DbCommon.cooldown(caster, 1, 300);
                }
                return true;
            }
            // Mobs swap by themselves once the clones are on the target.
            if (caster instanceof Mob mob && age == 100 && mob.getTarget() != null) {
                swapped[0] = swap(caster, level, mine);
                if (swapped[0]) {
                    DbCommon.cooldown(caster, 1, 300);
                }
                return true;
            }
            return false;
        });
        return false;
    }

    private static boolean swap(LivingEntity caster, ServerLevel level, List<NarutoClone> alive) {
        LivingEntity target = NrCommon.target(caster, 40);
        Vec3 near = target != null ? target.position() : SubCommon.aimPoint(caster, 40);
        NarutoClone best = null;
        for (NarutoClone c : alive) {
            if (best == null || c.distanceToSqr(near) < best.distanceToSqr(near)) {
                best = c;
            }
        }
        if (best == null || com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Porta.locked(caster, best.position())) {
            return false;
        }
        Vec3 mine = caster.position();
        Vec3 theirs = best.position();
        float yaw = target != null ? NrCommon.yawTo(theirs, target.position()) : best.getYRot();
        NarutoNet.fumaca(level, caster, mine.add(0, 0.95, 0), 1, 1.05f, 1);
        NarutoNet.fumaca(level, caster, theirs.add(0, 0.95, 0), 1, 0.92f, 0.62f);
        NarutoNet.cena(level, caster, NarutoNet.TROCA, 0, theirs, target != null ? target.position().subtract(theirs) : caster.getLookAngle(), 0, 0);
        MoveSound.loose(level, mine, ModSounds.NARUTO_FUMACA, 0.8f, MoveSound.vary());
        best.moveTo(mine.x, mine.y, mine.z, caster.getYRot(), 0);
        NrCommon.teleport(caster, theirs, yaw);
        SubCommon.pose(caster, "naruto.troca");
        if (target != null && target.distanceTo(caster) < 3.5 + NrCommon.extraReach(caster)) {
            LivingEntity t = target;
            Tasks.later(8, () -> {
                if (!caster.isAlive() || !t.isAlive()) {
                    return;
                }
                Combat.hurt(caster, t, 7);
                Stun.apply(t, 20);
                Combat.push(t, t.position().subtract(caster.position()), 1.4, 0.35);
                NarutoNet.velho(() -> {
                    DbCommon.hit(level, Combat.center(t), 0.8f, Db.WHITE);
                    DbCommon.screen(level, Combat.center(t), 15);
                });
                NarutoNet.cena(level, caster, NarutoNet.TROCA, 1, Combat.center(t), t.position().subtract(caster.position()), t.getId(), 0);
                MoveSound.loose(level, t.position(), ModSounds.NARUTO_TROCA_SOCO);
            });
        }
        return true;
    }

    // ---------- C: Uzumaki Naruto Rendan ----------

    private static boolean rendan(LivingEntity caster, ServerLevel level) {
        LivingEntity target = NrCommon.target(caster, 10);
        if (target == null) {
            SubCommon.warn(caster, "naruto.rendan_no_target");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        // A faster choreography: the whole Rendan holds the target ~3 s with the stun after the heel, the ceiling of a
        // SubAlma's control (rebalance 2026-11-20; it was 30/38/46/54, 52, 70, 76 and a 2.6 s stun, 6.4 s in all).
        int[] kicks = {20, 26, 32, 38};
        int jump = 36;
        int heel = 48;
        int land = 54;
        Vec3 base = target.position();
        Vec3 start = caster.position();
        Vec3 face = SubCommon.flat(base.subtract(start));
        Vec3 side = face.cross(new Vec3(0, 1, 0));
        double[][] offs = {{-0.9, -0.5}, {0.9, -0.5}, {-0.9, 0.6}, {0.9, 0.6}};
        NarutoClone[] puppets = new NarutoClone[4];
        SubCommon.pose(caster, "naruto.rendan");
        // Beaten in the air he has his own animation (only on a player's body).
        SubCommon.pose(target, "naruto.rendan_alvo");
        NarutoNet.cena(level, caster, NarutoNet.RENDAN, 0, base, face, target.getId(), 0);
        SubCommon.busy(caster, land + 10);
        Stun.apply(target, 30);
        Freeze.hold(target, land + 2, age -> base.add(0, height(age, kicks, heel, land), 0));
        Vec3 top = base.subtract(face.scale(0.4));
        Freeze.hold(caster, land + 14, age -> {
            if (age < jump) {
                return start;
            }
            double k = Math.min(1, (age - jump) / (double) (heel - jump));
            double sy = height(age, kicks, heel, land);
            if (age < heel) {
                Vec3 p = start.lerp(top, SubCommon.smooth((float) k));
                return p.add(0, Math.sin(k * Math.PI * 0.5) * (sy + 2.2), 0);
            }
            if (age < land) {
                double u = (age - heel) / (double) (land - heel);
                return top.add(0, (height(heel, kicks, heel, land) + 2.2) * (1 - u * u) + 1.6 * u * u, 0);
            }
            double u = SubCommon.smooth((age - land) / 14f);
            return top.add(0, 1.6 * (1 - u), 0).lerp(top.subtract(face.scale(1)), u);
        });
        Tasks.add(age -> {
            if (guard.broken() && age < land) {
                Freeze.free(target);
                Freeze.free(caster);
                SubCommon.cutPose(caster, "naruto.rendan");
                SubCommon.cutPose(target, "naruto.rendan");
                NarutoNet.corta(level, caster, NarutoNet.RENDAN);
                for (NarutoClone c : puppets) {
                    if (c != null) {
                        c.poof();
                    }
                }
                return true;
            }
            if (age >= 10 && age < 14) {
                int i = age - 10;
                Vec3 at = SubCommon.ground(level, base.add(side.scale(offs[i][0])).add(face.scale(offs[i][1])));
                puppets[i] = spawnClone(caster, level, at, NrCommon.yawTo(at, base), 90, true);
                if (puppets[i] != null) {
                    // Each clone springs up off its own kick and lands again (no stiff standing: Stark, 2026-11-11).
                    int k0 = kicks[i] - age;
                    double hop = 1.0 + 0.35 * i;
                    Freeze.hold(puppets[i], land + 10 - age, b -> {
                        double u = (b - k0 + 2) / 13.0;
                        return at.add(0, u > 0 && u < 1 ? Math.sin(u * Math.PI) * hop : 0, 0);
                    });
                }
            }
            for (int i = 0; i < 4; i++) {
                if (age == kicks[i] - 3 && puppets[i] != null) {
                    SubCommon.pose(puppets[i], "naruto.rendan_clone");
                }
                if (age == kicks[i] + 2 && target.isAlive()) {
                    Combat.hurt(caster, target, 2.5f);
                    Stun.apply(target, 12);
                    NarutoNet.velho(() -> {
                        DbCommon.hit(level, target.position().add(0, 0.6, 0), 0.6f, Db.WHITE);
                        DbCommon.screen(level, target.position(), 4);
                    });
                    NarutoNet.cena(level, caster, NarutoNet.RENDAN, 1, target.position(), face, i, 0);
                    MoveSound.loose(level, target.position(), KICKS.get(i));
                }
            }
            if (age == jump) {
                MoveSound.own(level, caster.position(), ModSounds.NARUTO_RENDAN_PULA);
            }
            if (age == heel) {
                NarutoNet.velho(() -> DbCommon.hit(level, target.position().add(0, 1.8, 0), 1, Db.WHITE));
                NarutoNet.cena(level, caster, NarutoNet.RENDAN, 2, target.position(), face, 0, 0);
            }
            if (age == land) {
                Combat.hurt(caster, target, 11);
                Stun.apply(target, 8);
                NarutoNet.velho(() -> {
                    SubNet.send(level, SubNet.DUST, 0, base, Vec3.ZERO, 1.3f, 0, 0);
                    DbCommon.screen(level, base, 20);
                });
                NarutoNet.cena(level, caster, NarutoNet.RENDAN, 3, base, face, 0, 0);
                MoveSound.loose(level, base, ModSounds.NARUTO_RENDAN_CAI);
            }
            if (age == land + 10) {
                for (NarutoClone c : puppets) {
                    if (c != null) {
                        c.poof();
                    }
                }
                return true;
            }
            return false;
        });
        return true;
    }

    // How high the four kicks have lifted the target, then the fall under the heel.
    private static double height(int age, int[] kicks, int heel, int land) {
        double sy = 0;
        for (int t : kicks) {
            sy += 1.15 * SubCommon.easeOutCubic(Math.max(0, Math.min(1, (age - t - 2) / 6f)));
        }
        if (age >= heel) {
            double k = Math.min(1, (age - heel) / (double) (land - heel));
            sy = sy * (1 - k * k);
        }
        return sy;
    }

    // ---------- V: Sage Mode / Rasenshuriken ----------

    private static boolean sage(LivingEntity caster, ServerLevel level) {
        if (SubCommon.hasState(caster, NrCommon.SAGE)) {
            return rasenshuriken(caster, level);
        }
        // He sits on the ground to meditate: pressed in the air he settles onto the ground under him (it hung sitting in
        // the air before); with no ground near (high up, over the void) it can't go off.
        Vec3 start = caster.position();
        // (up in an expansion its floor, with no blocks, is the ground: DomainSpace.grounded)
        boolean grounded = com.starkinhon.battlegroundsmod.power.powers.DomainSpace.grounded(caster);
        Vec3 seat = grounded ? start : SubCommon.ground(level, start);
        if (!grounded && seat.distanceToSqr(start) < 1.0E-4) {
            SubCommon.warn(caster, "naruto.sage_ground");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        // 3 s (was 4.4 s): in a fight with mobs or friends it almost never got to the end (Stark 2026-11-25 test).
        int open = 54;
        int burst = 60;
        SubCommon.pose(caster, "naruto.sabio");
        // A few ticks past the end: the task starts the tick after this one, so a state of exactly 'burst' ran out on its
        // last tick and the end of a quiet meditation read as broken ("Sage Mode: your meditation was broken!", Stark
        // 2026-12-03). The end clears it itself.
        SubCommon.setState(caster, NrCommon.MEDITATE, burst + 10);
        com.starkinhon.battlegroundsmod.combat.UltPrep.hold(caster, burst);
        SubCommon.clearState(caster, NrCommon.MEDITATE_BROKEN);
        Freeze.holdLookFree(caster, burst, age -> start.lerp(seat, SubCommon.smooth(age / 5f)));
        DbCommon.cooldown(caster, 3, 20);
        int voice = MoveSound.held(level, caster.position(), ModSounds.NARUTO_SABIO_MEDITA, 1);
        boolean[] thrown = {false};
        NarutoNet.cena(level, caster, NarutoNet.SABIO, 0, seat, caster.getLookAngle(), 0, 0);
        Tasks.add(age -> {
            if (age < burst) {
                boolean broken = SubCommon.hasState(caster, NrCommon.MEDITATE_BROKEN) || !SubCommon.hasState(caster, NrCommon.MEDITATE);
                if (guard.broken() || broken) {
                    com.starkinhon.battlegroundsmod.combat.UltPrep.done(caster);
                    NarutoNet.corta(level, caster, NarutoNet.SABIO);
                    SubNet.send(level, SubNet.SAGE_GATHER, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 1);
                    if (age >= open) {
                        // the eyes had already opened (last ticks of the sitting): broken, they close too, or the
                        // orange eyes stayed on the whole 30 s with no Sage Mode (Stark 2026-12-03 video)
                        SubNet.send(level, SubNet.EYES, caster.getId(), caster.getEyePosition(), Vec3.ZERO, 0, 0, 0);
                    }
                    Freeze.free(caster);
                    MoveSound.release(level, voice);
                    MoveSound.loose(level, caster.position(), ModSounds.NARUTO_SABIO_QUEBRA);
                    SubCommon.clearState(caster, NrCommon.MEDITATE);
                    if (caster.isAlive()) {
                        SubCommon.cutPose(caster, "naruto.sabio");
                        SubCommon.warn(caster, "naruto.sage_broken");
                        DbCommon.cooldown(caster, 3, 100);
                    }
                    return true;
                }
                SubNet.send(level, SubNet.SAGE_GATHER, caster.getId(), caster.position(), Vec3.ZERO, SubCommon.smooth((age - 8) / 40f), 0, 0);
                // On screen: nobody knew it was working ("Ué, foi?", Stark's friends 2026-11-25). The bar fills while he sits.
                if (age % 4 == 0) {
                    sageBar(caster, age / (float) burst);
                }
                if (age == open) {
                    SubNet.send(level, SubNet.EYES, caster.getId(), caster.getEyePosition(), Vec3.ZERO, SAGE_TICKS + burst - open, 0, 0);
                    MoveSound.own(level, caster.position(), ModSounds.NARUTO_SABIO_OLHO);
                    NarutoNet.cena(level, caster, NarutoNet.SABIO, 1, caster.position(), Vec3.ZERO, 0, 0);
                }
                return false;
            }
            if (age == burst) {
                SubNet.send(level, SubNet.SAGE_GATHER, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 1);
                SubCommon.clearState(caster, NrCommon.MEDITATE);
                SubCommon.setState(caster, NrCommon.SAGE, SAGE_TICKS);
                NarutoNet.velho(() -> {
                    SubNet.send(level, SubNet.SAGE_BURST, 0, caster.position(), Vec3.ZERO, 0, 0, 0);
                    DbCommon.screen(level, caster.position(), 21);
                });
                NarutoNet.cena(level, caster, NarutoNet.SABIO, 2, caster.position(), Vec3.ZERO, 0, 0);
                sageTitle(caster);
                MoveSound.release(level, voice);
                MoveSound.loose(level, caster.position(), ModSounds.NARUTO_SABIO_ABRE);
                for (LivingEntity t : Combat.inRadius(level, Combat.center(caster), 5, caster)) {
                    Combat.pushFrom(t, caster.position(), 1.2, 0.3);
                }
                return false;
            }
            // Once in the mode only dying or changing power ends it. A stun used to end it too (guard.broken counts the
            // interrupts): stunned while using any other move, the 30 s went away at once and V came back with no
            // cooldown at all, so he could sit and meditate again right away.
            if (!caster.isAlive() || caster.isRemoved() || !guard.power().equals(caster.getData(ModAttachments.POWER).power)) {
                SubCommon.clearState(caster, NrCommon.SAGE);
                SubNet.send(level, SubNet.EYES, caster.getId(), caster.getEyePosition(), Vec3.ZERO, 0, 0, 0);
                return true;
            }
            if (!SubCommon.hasState(caster, NrCommon.SAGE)) {
                // The mode ran out (or the Rasenshuriken ended it).
                SubNet.send(level, SubNet.EYES, caster.getId(), caster.getEyePosition(), Vec3.ZERO, 0, 0, 0);
                if (caster instanceof ServerPlayer player && !thrown[0] && !SubCommon.hasState(caster, "nr_rasenshuriken")) {
                    player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.naruto.sage_off").withStyle(ChatFormatting.GRAY), true);
                }
                if (!thrown[0] && !SubCommon.hasState(caster, "nr_rasenshuriken")) {
                    DbCommon.cooldown(caster, 3, 600);
                }
                return true;
            }
            // How long is left and what V does now, on the action bar.
            if (caster instanceof ServerPlayer player && (age - burst) % 20 == 10 && !SubCommon.hasState(caster, "nr_rasenshuriken")) {
                int left = (SubCommon.remaining(caster, NrCommon.SAGE) + 19) / 20;
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.naruto.sage_on", left)
                        .withStyle(s -> s.withColor(0xFF9A2E)), true);
            }
            // Mobs throw the Rasenshuriken on their own once in the mode.
            if (caster instanceof Mob mob && age == burst + 60 && mob.getTarget() != null && mob.distanceTo(mob.getTarget()) < 26) {
                thrown[0] = rasenshuriken(caster, level);
            }
            return false;
        });
        return false;
    }

    // The meditation's bar on the action bar (players only).
    private static void sageBar(LivingEntity caster, float k) {
        if (caster instanceof ServerPlayer player) {
            int bars = Math.max(0, Math.min(10, Math.round(k * 10)));
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.naruto.sage_gather")
                    .append(Component.literal(" §6" + "▮".repeat(bars) + "§8" + "▮".repeat(10 - bars))).withStyle(ChatFormatting.GOLD), true);
        }
    }

    // Sage Mode on: the title in the middle of the screen, with what V does now (the eyes don't show in first person).
    private static void sageTitle(LivingEntity caster) {
        if (caster instanceof ServerPlayer player) {
            player.connection.send(new ClientboundSetTitlesAnimationPacket(3, 30, 10));
            player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("technique.soulsbattlegrounds.modo_sabio.title")
                    .withStyle(s -> s.withColor(0xFF9A2E).withBold(true))));
            player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("message.soulsbattlegrounds.naruto.sage_hint")
                    .withStyle(ChatFormatting.GOLD)));
        }
    }

    private static boolean rasenshuriken(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        LivingEntity target = NrCommon.target(caster, 48);
        Vec3 aim = target != null ? Combat.center(target) : SubCommon.aimPoint(caster, 48).add(0, 1, 0);
        int id = SubNet.newId();
        int throwAt = 60;
        int fly = 18;
        SubCommon.setState(caster, "nr_rasenshuriken", throwAt + fly + 70);
        SubCommon.pose(caster, "naruto.rasenshuriken");
        SubCommon.busy(caster, throwAt + 6);
        Vec3[] from = {null};
        Vec3[] to = {aim};
        // Thrown, a hakaizinho erases it in flight before it opens (Stark 2026-12-03).
        Destructible.Attack[] ball = {null};
        Vec3[] at = {null};
        int voice = MoveSound.held(level, caster.position(), ModSounds.NARUTO_RS_CARGA, 1);
        NarutoNet.cena(level, caster, NarutoNet.RASENSHURIKEN, 0, caster.position(), aim.subtract(caster.position()), id, 0);
        Tasks.add(age -> {
            if (ball[0] != null && ball[0].gone()) {
                return true;
            }
            if (guard.broken() && age < throwAt) {
                SubCommon.cutPose(caster, "naruto.rasenshuriken");
                MoveSound.release(level, voice);
                SubNet.send(level, SubNet.RASENSHURIKEN, id, caster.position(), Vec3.ZERO, 0, 0, 1);
                NarutoNet.corta(level, caster, NarutoNet.RASENSHURIKEN);
                return true;
            }
            Vec3 right = SubCommon.flat(caster.getLookAngle()).cross(new Vec3(0, 1, 0));
            Vec3 over = caster.position().add(0, caster.getBbHeight() + 0.75, 0).add(right.scale(0.3));
            if (age < throwAt) {
                float k = SubCommon.smooth((age - 18) / 30f);
                SubNet.send(level, SubNet.RASENSHURIKEN, id, over, Vec3.ZERO, Math.max(0.01f, k), 1.2f, 0);
                if (target != null && target.isAlive()) {
                    to[0] = Combat.center(target);
                }
                return false;
            }
            if (age == throwAt) {
                from[0] = over;
                MoveSound.release(level, voice);
                MoveSound.loose(level, over, ModSounds.NARUTO_RS_LANCA);
                NarutoNet.cena(level, caster, NarutoNet.RASENSHURIKEN, 1, over, to[0].subtract(over), 0, 0);
                SubCommon.clearState(caster, NrCommon.SAGE);
                at[0] = over;
                ball[0] = Destructible.trackLoose(level, caster, over, 1.2,
                        () -> {
                            SubNet.send(level, SubNet.RASENSHURIKEN, id, at[0], Vec3.ZERO, 1, 1.2f, 1);
                            NarutoNet.cena(level, caster, NarutoNet.RASENSHURIKEN, 3, at[0], Vec3.ZERO, 0, 0);
                        });
            }
            int a = age - throwAt;
            Vec3 p = from[0].lerp(to[0], SubCommon.easeOutCubic(Math.min(1, a / (float) fly)));
            at[0] = p;
            ball[0].move(p);
            if (a < fly && !SubCommon.solid(level, p)) {
                SubNet.send(level, SubNet.RASENSHURIKEN, id, p, Vec3.ZERO, 1, 1.2f, 0);
                return false;
            }
            ball[0].end();
            SubNet.send(level, SubNet.RASENSHURIKEN, id, p, Vec3.ZERO, 1, 1.2f, 1);
            explode(caster, level, p);
            return true;
        });
        return true;
    }

    // The sphere of wind needles: it grows to 9 blocks (it was 6.5; Stark, 2026-11-09, bigger reach and destruction), hurts
    // everyone inside every few ticks and holds them spinning in it, and tears up the ground (a crater of ~7 blocks with
    // clods flying, if the gamerule allows).
    private static final double SPHERE_R = 9;

    private static void explode(LivingEntity caster, ServerLevel level, Vec3 c) {
        int lasts = 58;
        Vec3 ground = SubCommon.ground(level, c);
        NarutoNet.velho(() -> {
            SubNet.send(level, SubNet.WIND_SPHERE, 0, c, new Vec3(ground.y, 0, 0), (float) SPHERE_R, lasts, 0);
            DbCommon.screen(level, c, 5);
        });
        NarutoNet.cena(level, caster, NarutoNet.RASENSHURIKEN, 2, c, Vec3.ZERO, (float) ground.y, lasts);
        MoveSound.loose(level, c, ModSounds.NARUTO_RS_ESTOURA);
        MoveSound.loose(level, c, ModSounds.NARUTO_RS_AGULHAS);
        Tasks.later(4, () -> JjCommon.crater(level, ground, 7, 3.4, 40));
        Tasks.add(age -> {
            float grow = SubCommon.easeOutCubic(age / 9f);
            double r = SPHERE_R * grow;
            if (age % 3 == 0) {
                for (LivingEntity t : Combat.inRadius(level, c, r, caster)) {
                    Combat.hurtMagic(caster, t, 1.7f);
                    Stun.apply(t, 8);
                    Vec3 in = c.subtract(Combat.center(t)).scale(0.05);
                    t.setDeltaMovement(in.x, 0.06, in.z);
                    t.hurtMarked = true;
                }
            }
            if (age >= lasts) {
                for (LivingEntity t : Combat.inRadius(level, c, SPHERE_R + 1.5, caster)) {
                    Combat.hurtMagic(caster, t, 8);
                    Combat.pushFrom(t, c, 1.2, 0.5);
                }
                NarutoNet.velho(() -> DbCommon.screen(level, c, 18));
                return true;
            }
            return false;
        });
    }

    // ---------- B: Henge Armadilha ----------

    private static void trapGone(LivingEntity caster) {
        TRAPS.computeIfPresent(caster.getUUID(), (k, n) -> n > 1 ? n - 1 : null);
    }

    private static boolean henge(LivingEntity caster, ServerLevel level) {
        if (TRAPS.getOrDefault(caster.getUUID(), 0) >= TRAP_MAX) {
            SubCommon.warn(caster, "naruto.henge_full");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 spot = SubCommon.ground(level, SubCommon.aimPoint(caster, 16));
        int id = SubNet.newId();
        SubCommon.pose(caster, "naruto.henge");
        SubCommon.busy(caster, 8);
        TRAPS.merge(caster.getUUID(), 1, Integer::sum);
        Tasks.add(age -> {
            if (age < 6) {
                if (guard.broken()) {
                    trapGone(caster);
                    return true;
                }
                return false;
            }
            if (age == 6) {
                // The clone goes out in a puff and is a rock when the smoke opens.
                NarutoNet.fumaca(level, caster, spot.add(0, 0.8, 0), 1.25f, 0.95f, 1);
                MoveSound.loose(level, spot, ModSounds.NARUTO_FUMACA, 0.8f, MoveSound.vary());
            }
            if (age >= 6 + TRAP_TICKS || !caster.isAlive() || caster.level() != level) {
                SubNet.send(level, SubNet.HENGE, id, spot, Vec3.ZERO, 0, 1, 1);
                NarutoNet.fumaca(level, caster, spot.add(0, 0.7, 0), 0.9f, 0.9f, 0.7f);
                trapGone(caster);
                return true;
            }
            if (age >= 8 && age % 2 == 0) {
                SubNet.send(level, SubNet.HENGE, id, spot, Vec3.ZERO, 0, 1, 0);
            }
            if (age > 16) {
                for (LivingEntity t : Combat.inRadius(level, spot.add(0, 0.8, 0), 3.0, caster)) {
                    if (t instanceof NarutoClone) {
                        continue;
                    }
                    SubNet.send(level, SubNet.HENGE, id, spot, Vec3.ZERO, 0, 1, 1);
                    trapGone(caster);
                    // Behind them: on the side away from where they look (back at the rock if a wall is there).
                    Vec3 at = SubCommon.ground(level, t.position().add(SubCommon.flat(t.getLookAngle()).scale(-1.2)));
                    ambush(caster, level, SubCommon.solid(level, at.add(0, 0.5, 0)) ? spot : at, spot, t, 6);
                    return true;
                }
            }
            return false;
        });
        return true;
    }

    // Shift+B: the clone becomes a Fuuma Shuriken and is thrown (32 blocks).
    private static boolean fuuma(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        LivingEntity lock = NrCommon.target(caster, 32);
        int id = SubNet.newId();
        SubCommon.pose(caster, "naruto.fuuma");
        SubCommon.busy(caster, 12);
        NarutoNet.cena(level, caster, NarutoNet.FUUMA, 0, caster.position(), caster.getLookAngle(), id, 0);
        Vec3[] p = {null};
        Vec3[] v = {null};
        int[] voice = {0};
        Tasks.add(age -> {
            if (age < 6) {
                if (guard.broken()) {
                    NarutoNet.corta(level, caster, NarutoNet.FUUMA);
                    return true;
                }
                return false;
            }
            if (age == 6) {
                Vec3 side = SubCommon.flat(caster.getLookAngle()).cross(new Vec3(0, 1, 0)).scale(0.6);
                p[0] = caster.getEyePosition().add(side).add(0, -0.35, 0);
                Vec3 aim = lock != null && lock.isAlive() ? Combat.center(lock) : SubCommon.aimPoint(caster, 32).add(0, 1, 0);
                v[0] = aim.subtract(p[0]).normalize().scale(0.95);
                NarutoNet.velho(() -> SubNet.send(level, SubNet.POOF, 0, p[0], Vec3.ZERO, 0.9f, 0, 0));
                NarutoNet.cena(level, caster, NarutoNet.FUUMA, 1, p[0], v[0], 0, 0);
                MoveSound.loose(level, p[0], ModSounds.NARUTO_FUUMA_LANCA);
                voice[0] = MoveSound.flying(level, p[0].add(v[0].scale(8)), ModSounds.NARUTO_FUUMA_VOO, 1);
                return false;
            }
            int a = age - 6;
            p[0] = p[0].add(v[0]);
            SubNet.send(level, SubNet.HENGE, id, p[0], v[0], 1, 0.9f, 0);
            for (LivingEntity t : Combat.inRadius(level, p[0], 1.15, caster)) {
                if (t instanceof NarutoClone) {
                    continue;
                }
                // It did not dodge: the cut, and the Rasengan right after it.
                Combat.hurt(caster, t, 6);
                Stun.apply(t, 12);
                NarutoNet.velho(() -> DbCommon.hit(level, p[0], 0.7f, Db.WHITE));
                NarutoNet.cena(level, caster, NarutoNet.FUUMA, 2, p[0], v[0], 0, 0);
                MoveSound.release(level, voice[0]);
                MoveSound.loose(level, p[0], ModSounds.NARUTO_FUUMA_CORTA);
                SubNet.send(level, SubNet.HENGE, id, p[0], v[0], 1, 0.9f, 1);
                Vec3 at = SubCommon.ground(level, Combat.center(t).subtract(SubCommon.flat(v[0]).normalize().scale(1.2)));
                ambush(caster, level, at, p[0], t, 4);
                return true;
            }
            if (lock != null && lock.isAlive()) {
                // Dodged: it has gone past the one it was thrown at, close by. It turns into Naruto behind them.
                Vec3 rel = p[0].subtract(Combat.center(lock));
                if (rel.dot(v[0]) > 0 && rel.length() > 1.4 && rel.length() < 3.6) {
                    SubNet.send(level, SubNet.HENGE, id, p[0], v[0], 1, 0.9f, 1);
                    NarutoNet.cena(level, caster, NarutoNet.FUUMA, 2, p[0], v[0], 0, 0);
                    MoveSound.release(level, voice[0]);
                    ambush(caster, level, SubCommon.ground(level, p[0]), p[0], lock, 6);
                    return true;
                }
            }
            if (a > 34 || SubCommon.solid(level, p[0]) || !caster.isAlive()) {
                SubNet.send(level, SubNet.HENGE, id, p[0], v[0], 1, 0.9f, 1);
                NarutoNet.fumaca(level, caster, p[0], 0.9f, 0.7f, 0.8f);
                NarutoNet.cena(level, caster, NarutoNet.FUUMA, 2, p[0], v[0], 0, 0);
                MoveSound.release(level, voice[0]);
                MoveSound.loose(level, p[0], ModSounds.NARUTO_FUMACA, 0.8f, MoveSound.vary());
                SubCommon.warn(caster, "naruto.fuuma_miss");
                return true;
            }
            return false;
        });
        return true;
    }

    // The clone comes out of the smoke at `at` (smoke at `smoke`), molds a Rasengan in `form` ticks and drives it into t.
    // The surprise holds them the moment it takes (they turn too late).
    private static void ambush(LivingEntity owner, ServerLevel level, Vec3 at, Vec3 smoke, LivingEntity t, int form) {
        NarutoNet.fumaca(level, owner, smoke.add(0, 0.8, 0), 1.3f, 0.9f, 0.7f);
        MoveSound.loose(level, smoke, ModSounds.NARUTO_EMBOSCA);
        NarutoClone c = spawnClone(owner, level, at, NrCommon.yawTo(at, t.position()), 80, true);
        if (c == null) {
            return;
        }
        SubCommon.pose(c, "naruto.emboscada");
        Stun.apply(t, form + 6);
        int id = SubNet.newId();
        NarutoNet.cena(level, c, NarutoNet.EMBOSCA, 0, at, t.position().subtract(at), id, form);
        Tasks.add(age -> {
            if (!c.isAlive() || !t.isAlive() || !owner.isAlive()) {
                SubNet.send(level, SubNet.RASENGAN, id, c.position(), Vec3.ZERO, 0, 0, 1);
                NarutoNet.corta(level, c, NarutoNet.EMBOSCA);
                c.poof();
                return true;
            }
            Vec3 look = SubCommon.flat(t.position().subtract(c.position()));
            if (look.lengthSqr() < 1.0E-6) {
                look = SubCommon.flat(t.getLookAngle());
            }
            c.setYRot(NrCommon.yawTo(c.position(), t.position()));
            c.setYHeadRot(c.getYRot());
            c.setYBodyRot(c.getYRot());
            if (age < form) {
                float k = SubCommon.smooth(age / (float) form);
                SubNet.send(level, SubNet.RASENGAN, id, DbCommon.hand(c).add(look.scale(0.15)), Vec3.ZERO, 0.04f + 0.17f * k, 1, 2);
                return false;
            }
            if (age == form) {
                SubCommon.pose(c, "naruto.rasengan_bate");
                Freeze.hold(t, 12);
                NarutoNet.velho(() -> DbCommon.screen(level, Combat.center(t), 0));
                MoveSound.loose(level, t.position(), ModSounds.NARUTO_RAS_BATE);
                MoveSound.own(level, t.position(), ModSounds.NARUTO_RAS_MOI);
            }
            if (grind(owner, c, NarutoNet.EMBOSCA, t, level, id, false, 0.21f, look, age - form)) {
                Tasks.later(6, c::poof);
                return true;
            }
            return false;
        });
    }

    // The world closed (ServerReset): nothing of it is kept for the next one (old entities, old game times).
    public static void resetStatics() {
        TRAPS.clear();
    }

    // With clones alive X swaps him with one; in the Sage Mode V throws the Rasenshuriken (the HUD's "press again", power/PressAgain).
    public static boolean swapReady(LivingEntity caster, ServerLevel level) {
        return !clones(caster, level).isEmpty();
    }

    public static boolean sageOn(LivingEntity caster) {
        return SubCommon.hasState(caster, NrCommon.SAGE);
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        TRAPS.remove(caster.getUUID());
    }
}
