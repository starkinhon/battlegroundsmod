// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.jj;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Charge;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// Itadori (SubAlma of Jujutsu, tier 6), kit remade with Stark (2026-11-27, preview forja/itadori-kit/shinjuku.js, all
// approved): what he learned in Shinjuku.
// Z Punho Divergente (mode, Stark's test 2026-11-28): the cursed energy lights both fists (dense, blue inside, black
//   edge) and lags behind them. No cooldown while it lasts (8 s): it starts when the mode ends. Every plain punch (a click
//   of the combo) lands twice, the punch and a moment later the echo. After the 4th punch the Black Flash ring closes round the target: Z right when it closes is the 5th blow, a
//   Black Flash (the new one, Gojo's look without the cracks on the ground) that throws them far. Missed or late: the
//   mode ends.
// X Teia de Tesoura: his palm on the ground and a web of thin faint threads opens round him; a pair of scissors runs along
//   every spoke turning it into a cut, and every ring it crosses cuts at once. Then the web goes, the ground bursts
//   along the threads, and whoever stands on one is cut and thrown up.
// C Corte de Tesoura (his Dismantle): two hand cuts in the air and the X shows up on the target at middle range, with the
//   ghost scissors snapping, a thread scratching the ground to them. Held (Clivar): scissors open and close in his hand
//   while he charges, he dashes in and lays his palm on them, the "cut here" line goes round them and the scissors close:
//   a far heavier cut that opens the ground behind them.
// V Sangue Perfurante (Choso's Blood Manipulation, the same blood): palms together, a trembling ball, and a thin fast
//   thread that goes through the guard and out the back. Held (Convergence): threads of blood spiral from his body to the
//   hands, the ball grows, and a thick jet follows his aim, ending by raking the ground from far to near.
// B Marca na Alma: no blow and no step: only his own screen blinks, the eyes open and the soul of the one he aims at is
//   marked, pale and trembling inside the body for 8 s. His next strong blow (a technique, a sprinting or falling punch)
//   tears it out: whatever they were doing is undone and they have no power for 3 s.
// Shift+Z Escama Vermelha (Choso's, inherited): fist on the chest, the heart beats, the veins light up under the skin once
//   (0.9 s). 10 s faster and heavier, for 8% of his life.
// Everything seen on a move has a new look (ItadoriNet, client/fx/ult/AtoItadori, 2026-12-31); the old one goes out inside
// ItadoriNet.velho, for low quality, "Luz dos ataques" off or a shader pack.
public final class Itadori {
    // The Divergent mode: 8 s to land the 4 punches; its cooldown only starts when it ends.
    private static final int MODE_TICKS = 160;
    private static final int COOLDOWN = 240;
    private static final int RING_PUNCH = 4;
    // The ring after the 4th punch closes in RING ticks (0.8 s, on the target, big enough to read); the window round it,
    // each side (Stark 2026-11-28: the old 0.5 s ring on the fist was "impossível de acertar").
    private static final int RING = 16;
    private static final int WINDOW = 4;
    private static final int ECHO = 3;
    public static final String ESCAMA = "jj_itadori_escama";
    public static final String SOUL_MARK = "jj_itadori_soul";
    private static final int SOUL_TICKS = 160;
    private static final int B = 4;

    // The Divergent mode of each Itadori.
    private static final class Mode {
        int punches;
        LivingEntity ringOn;
        // the ring's effect is keyed on the Itadori (it sits on his fist, preview TIMING2)
        int casterId;
        long ringStart = -1;
        boolean done;
        // the ring closing (MoveSound.held)
        int voice;
    }

    private static final Map<UUID, Mode> MODES = new HashMap<>();
    // Whose soul each Itadori marked.
    private static final Map<UUID, LivingEntity> MARKED = new HashMap<>();
    // Set while an echo or a Black Flash hurts, so the hook doesn't count it as a punch.
    private static boolean echoing;

    private Itadori() {
    }

    public static Power create() {
        return new Power("itadori", 0xE0473C, 1.15f, List.of(
                new Ability(COOLDOWN, 0, Itadori::divergent),
                new Ability(320, 0, Itadori::teia),
                new Ability(220, 0, Itadori::corte),
                new Ability(600, 0, Itadori::sangue),
                new Ability(400, 0, Itadori::marca)),
                Arrays.asList(new Ability(400, 0, Itadori::escama), null, null, new Ability(3000, 0, ItadoriDomain::use), null));
    }

    // The body's animation stops for that many ticks (the move holds the position itself).
    static void hitstop(net.minecraft.world.entity.Entity e, int ticks) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(e, new ModPayloads.Hitstop(e.getId(), ticks));
    }

    // The screen's shock ring at pos and a shake (TodoNet.SHOCK, drawn by TodoFx for anyone near).
    static void shock(ServerLevel level, Vec3 pos, float pow, int color, float shake) {
        SubNet.send(level, TodoNet.SHOCK, 0, pos, Vec3.ZERO, pow, color, shake);
    }

    static void sendFlash(ServerLevel level, ModPayloads.BlackFlash payload) {
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(payload.pos()) < 160 * 160) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }

    // The window counts the round trip back (up to 6 ticks), so the timing that looks right on screen is right here too.
    private static int lag(LivingEntity caster) {
        if (caster instanceof ServerPlayer player && player.connection != null) {
            return Math.min(6, Math.round(player.connection.latency() / 50f));
        }
        return 0;
    }

    // ---------- the hook: every blow an Itadori lands ----------

    // Called by JjCommon on every blow of his that lands. plain: a punch of the base fighting (not a technique).
    static void onHit(LivingEntity itadori, ServerLevel level, LivingEntity target, boolean plain) {
        if (echoing) {
            return;
        }
        // Under the Escama the buff shows in the punches (the preview: nothing stays on his body): a red flash with the
        // red shock ring on the screen, and more blood.
        if (plain && SubCommon.hasState(itadori, ESCAMA)) {
            Vec3 onde = JjCommon.contact(itadori, target);
            ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_SCALE_HIT, 0, onde, Vec3.ZERO, 0, 0, 0));
            ItadoriNet.cena(level, itadori, ItadoriNet.ESCAMA, 0, onde, target.position().subtract(itadori.position()), 1,
                    com.starkinhon.battlegroundsmod.combat.Blood.color(target));
            com.starkinhon.battlegroundsmod.combat.Blood.mark(target, com.starkinhon.battlegroundsmod.combat.Blood.PUNCH, 0.6f, itadori);
        }
        // The marked soul: a strong blow tears it out (a technique, or a punch thrown sprinting or falling).
        boolean strong = !plain || itadori.isSprinting() || (itadori.fallDistance > 0 && !itadori.onGround());
        if (strong && MARKED.get(itadori.getUUID()) == target && SubCommon.hasState(target, SOUL_MARK)) {
            rip(itadori, level, target);
        }
        Mode m = MODES.get(itadori.getUUID());
        if (!plain || m == null || m.done || m.ringOn != null || m.punches >= RING_PUNCH) {
            if (plain && ItadoriDomain.fighting(itadori, target)) {
                // in his ring every plain punch lands twice, without the mode
                struck(itadori, level, target);
            }
            return;
        }
        m.punches++;
        struck(itadori, level, target);
        if (m.punches == RING_PUNCH) {
            // the ring opens once the 4th punch's echo has landed
            Tasks.later(ECHO + 1, () -> {
                if (MODES.get(itadori.getUUID()) == m && !m.done && target.isAlive()) {
                    ring(itadori, level, target, m);
                } else {
                    m.done = true;
                }
            });
        }
    }

    // A punch lands, its echo comes a moment later.
    private static void struck(LivingEntity itadori, ServerLevel level, LivingEntity target) {
        // the old look lands with the nails' first-hit burst; the new one has no nails (Stark 2026-12-31)
        Vec3 at = JjCommon.contact(itadori, target);
        ItadoriNet.velho(() -> SubNet.send(level, SubNet.NB_BURST, 0, at, at.subtract(itadori.getEyePosition()).normalize(), 0.22f, 0.4f, 0));
        ItadoriNet.cena(level, itadori, ItadoriNet.PUNHO, 1, at, target.position().subtract(itadori.position()), 0,
                com.starkinhon.battlegroundsmod.combat.Blood.color(target));
        Tasks.later(ECHO, () -> echo(itadori, level, target, false));
    }

    // His fists lit without the mode (his ring), unless the mode has them lit already.
    static void light(LivingEntity itadori, ServerLevel level) {
        if (MODES.containsKey(itadori.getUUID())) {
            return;
        }
        unlight(itadori, level);
        ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_AURA, itadori.getId(), itadori.position(), Vec3.ZERO, 220, 0, 0));
        ItadoriNet.cena(level, itadori, ItadoriNet.PUNHO, 0, itadori.position(), itadori.getLookAngle(), 0, 0);
    }

    static void unlight(LivingEntity itadori, ServerLevel level) {
        if (!MODES.containsKey(itadori.getUUID())) {
            ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_AURA, itadori.getId(), itadori.position(), Vec3.ZERO, 0, 0, 0));
            ItadoriNet.cena(level, itadori, ItadoriNet.PUNHO, 7, itadori.position(), Vec3.ZERO, 0, 0);
        }
    }

    // A cooldown no shorter than ticks on slot (the Divergent's starts when its mode ends).
    private static void cooldownAtLeast(LivingEntity caster, int slot, int ticks) {
        com.starkinhon.battlegroundsmod.power.PowerData data = caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER);
        for (int key : com.starkinhon.battlegroundsmod.power.SkillSwap.cooldownKeys(caster, null, slot)) {
            data.cooldowns[key] = Math.max(data.cooldowns[key], ticks);
        }
        if (caster instanceof ServerPlayer player) {
            PowerLogic.sync(player);
        }
    }

    // ---------- Z: Punho Divergente (mode) ----------

    private static boolean divergent(LivingEntity caster, ServerLevel level) {
        UUID id = caster.getUUID();
        if (MODES.containsKey(id)) {
            // (a bot pressing it again while it lasts: nothing)
            return false;
        }
        Mode m = new Mode();
        MODES.put(id, m);
        SubCommon.Guard guard = SubCommon.guard(caster);
        SubCommon.pose(caster, "itadori.punho");
        SubCommon.busy(caster, 6);
        MoveSound.own(level, caster.position(), ModSounds.ITADORI_PUNHO_LIGA);
        ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_AURA, caster.getId(), caster.position(), Vec3.ZERO, MODE_TICKS + RING + 20, 0, 0));
        ItadoriNet.cena(level, caster, ItadoriNet.PUNHO, 0, caster.position(), caster.getLookAngle(), 0, 0);
        // no cooldown while the mode lasts (it was set by the press itself: taken back next tick)
        Tasks.later(1, () -> {
            if (MODES.get(id) == m) {
                JjCommon.shorten(caster, 0, 0);
            }
        });
        Tasks.add(age -> {
            boolean over = MODES.get(id) != m || guard.broken() || !caster.isAlive()
                    || (age >= MODE_TICKS && m.ringOn == null && m.punches < RING_PUNCH) || age >= MODE_TICKS + RING + 20
                    || (m.done && m.ringOn == null && age > 2);
            if (over) {
                if (MODES.get(id) == m) {
                    MODES.remove(id);
                }
                if (m.ringOn != null) {
                    closeRing(level, m, 2);
                }
                ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_AURA, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 0));
                ItadoriNet.cena(level, caster, ItadoriNet.PUNHO, 7, caster.position(), Vec3.ZERO, 0, 0);
                cooldownAtLeast(caster, 0, COOLDOWN);
                if (caster.isAlive() && ItadoriDomain.fighting(caster, null)) {
                    // (a Black Flash of the mode is still on the screen for a while)
                    Tasks.later(40, () -> {
                        if (caster.isAlive() && ItadoriDomain.fighting(caster, null)) {
                            light(caster, level);
                        }
                    });
                }
                return true;
            }
            return false;
        });
        return true;
    }

    // The echo: the cursed energy landing again a moment after the fist.
    private static void echo(LivingEntity caster, ServerLevel level, LivingEntity t, boolean big) {
        if (!t.isAlive() || !caster.isAlive() || t.distanceTo(caster) > 6) {
            return;
        }
        Vec3 dir = SubCommon.flat(t.position().subtract(caster.position()));
        Vec3 c = Combat.center(t);
        echoing = true;
        try {
            Combat.hurtMagic(caster, t, big ? 6 : 4);
        } finally {
            echoing = false;
        }
        Combat.push(t, dir, big ? 0.6 : 0.35, 0.1);
        ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_ECHO, 0, c, dir, big ? 1 : 0, 0, 0));
        ItadoriNet.cena(level, caster, ItadoriNet.PUNHO, 2, c, dir, 0, 0);
        MoveSound.loose(level, c, ModSounds.ITADORI_ECO);
    }

    // The 5th punch: the ring closes on the target; the echo waits for it.
    private static void ring(LivingEntity caster, ServerLevel level, LivingEntity t, Mode m) {
        m.ringOn = t;
        m.ringStart = level.getGameTime();
        long start = m.ringStart;
        int win = WINDOW + lag(caster);
        m.casterId = caster.getId();
        // dir.x carries the target: the ring is drawn round them (on the fist it jumped about with a barrage)
        ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_RING, caster.getId(), Combat.center(t), new Vec3(t.getId(), 0, 0), RING, WINDOW, 0));
        ItadoriNet.cena(level, caster, ItadoriNet.PUNHO, 3, Combat.center(t), new Vec3(t.getId(), 0, 0), RING, WINDOW);
        m.voice = MoveSound.held(level, t.position(), ModSounds.ITADORI_ANEL, 1);
        boolean mob = !(caster instanceof Player);
        int mobPress = RING + (SubCommon.RANDOM.nextFloat() < 0.65f ? 0 : (SubCommon.RANDOM.nextBoolean() ? -5 : 5));
        Tasks.add(age -> {
            if (m.ringStart != start) {
                return true;
            }
            if (mob && age == mobPress) {
                press(caster, level, m);
                return true;
            }
            if (age > RING + win) {
                // Never pressed: the mode ends there.
                closeRing(level, m, 2);
                SubCommon.warn(caster, "itadori.bf_late");
                return true;
            }
            return false;
        });
    }

    // The ring ends (how 1 = the Black Flash, 2 = missed) and with it the mode.
    private static void closeRing(ServerLevel level, Mode m, int how) {
        if (m.ringOn != null) {
            Vec3 onde = Combat.center(m.ringOn);
            Vec3 quem = new Vec3(m.ringOn.getId(), 0, 0);
            ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_RING, m.casterId, onde, quem, 0, 0, how));
            if (level.getEntity(m.casterId) instanceof LivingEntity caster) {
                ItadoriNet.cena(level, caster, ItadoriNet.PUNHO, 4, onde, Vec3.ZERO, how, 0);
            }
        }
        MoveSound.release(level, m.voice);
        m.voice = 0;
        m.ringOn = null;
        m.ringStart = -1;
        m.done = true;
    }

    // Z in the mode (players): on the ring, the Black Flash press. True when the press was his.
    public static boolean divergentPress(ServerPlayer player) {
        Mode m = MODES.get(player.getUUID());
        if (m == null || !(player.level() instanceof ServerLevel level)) {
            return false;
        }
        if (m.ringOn != null) {
            press(player, level, m);
        }
        return true;
    }

    private static void press(LivingEntity caster, ServerLevel level, Mode m) {
        LivingEntity t = m.ringOn;
        int age = (int) (level.getGameTime() - m.ringStart) - lag(caster);
        boolean timed = Math.abs(age - RING) <= WINDOW;
        if (!timed || t == null || !t.isAlive() || t.distanceTo(caster) > 6) {
            closeRing(level, m, 2);
            SubCommon.warn(caster, age < RING ? "itadori.bf_early" : "itadori.bf_late");
            return;
        }
        closeRing(level, m, 1);
        blackFlash(caster, level, t);
    }

    // The Black Flash, the 5th blow (BlackFlashRenderer, style 3: Gojo's look without the cracks on the ground, Stark
    // 2026-11-28; kind = event + 10 * style).
    private static void blackFlash(LivingEntity caster, ServerLevel level, LivingEntity target) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int fit = 10;
        Vec3 contact = JjCommon.contact(caster, target);
        Vec3 dir = target.position().subtract(caster.position()).normalize();
        Vec3 hold = target.position();
        SubCommon.pose(caster, "itadori.black_flash");
        SubCommon.busy(caster, fit + 6);
        Freeze.hold(caster, fit);
        Freeze.hold(target, fit + 2, a -> hold);
        // first: the client asks the new look if it draws this one
        ItadoriNet.cena(level, caster, ItadoriNet.PUNHO, 5, contact, dir, target.getId(), 0);
        sendFlash(level, new ModPayloads.BlackFlash(31, caster.getId(), contact, dir, 1f, fit));
        // the impact: the screen's red shock ring and a heavy shake, both bodies stopped on the fist
        ItadoriNet.velho(() -> SubNet.send(level, TodoNet.SHOCK, 0, contact, Vec3.ZERO, 0.9f, 0xFF2A3A, 1.3f));
        hitstop(caster, 6);
        hitstop(target, 6);
        Defense.breakGuard(target, caster);
        echoing = true;
        try {
            Combat.hurt(caster, target, 8);
        } finally {
            echoing = false;
        }
        MoveSound.loose(level, contact, ModSounds.ITADORI_BF_BATE);
        ItadoriDomain.held(caster, target);
        Tasks.add(a -> {
            if (!target.isAlive() || guard.broken()) {
                Freeze.free(target);
                return true;
            }
            if (a == fit) {
                Freeze.free(target);
                ItadoriNet.cena(level, caster, ItadoriNet.PUNHO, 6, contact, dir, target.getId(), com.starkinhon.battlegroundsmod.combat.Blood.color(target));
                sendFlash(level, new ModPayloads.BlackFlash(32, caster.getId(), contact, dir, 1f, 0));
                ItadoriNet.velho(() -> SubNet.send(level, TodoNet.SHOCK, 0, contact, Vec3.ZERO, 0.6f, 0xFF2A3A, 0.8f));
                echoing = true;
                try {
                    Combat.hurtMagic(caster, target, 14);
                } finally {
                    echoing = false;
                }
                Stun.apply(target, 30);
                // thrown far: the finisher of the combo
                target.setDeltaMovement(dir.scale(2.8).add(0, 0.6, 0));
                target.hurtMarked = true;
                ItadoriDomain.knockdown(caster, target);
                JjCommon.crater(level, SubCommon.ground(level, contact), 2.4, 1.4, 14);
                MoveSound.loose(level, contact, ModSounds.ITADORI_BF_SOLTA);
                return true;
            }
            return false;
        });
    }

    // ---------- X: Teia de Tesoura ----------

    // Ticks: the palm lands at PALM; the web spreads in 8, the scissors run in 9, and it bursts 2 after.
    private static final int PALM = 5;
    private static final int BURST = PALM + 19;

    // Tap X: the web of 6 blocks, 8 threads; hold it (still down after 4 ticks): the big one, 9 blocks and 12 threads. Used
    // in the air, it waits for him to land on solid ground and only then the palm hits it (up to 5 s; if he never lands,
    // it is called off and the cooldown comes back).
    private static final int WEB_DECIDE = 4;
    private static final int WEB_WAIT = 100;

    private static boolean teia(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        boolean[] big = {false};
        int[] decided = {-1};
        int bossHold = SubCommon.RANDOM.nextFloat() < 0.6f ? 0 : 20;
        Tasks.add(age -> {
            if (guard.broken() || !caster.isAlive()) {
                return true;
            }
            if (decided[0] < 0) {
                boolean held = SubCommon.held(caster, age, bossHold);
                if (held && age < WEB_DECIDE) {
                    return false;
                }
                big[0] = held;
                decided[0] = age;
            }
            if (!onSolidGround(caster, level)) {
                if (age - decided[0] >= WEB_WAIT) {
                    JjCommon.shorten(caster, 1, 0);
                    return true;
                }
                return false;
            }
            slam(caster, level, guard, big[0]);
            return true;
        });
        return true;
    }

    private static boolean onSolidGround(LivingEntity caster, ServerLevel level) {
        if (caster.isInWater() || caster.isInLava()) {
            return false;
        }
        // Up in an expansion (his own, Gojo's, Sukuna's) the floor has no blocks: standing on it is the ground.
        if (com.starkinhon.battlegroundsmod.power.powers.DomainSpace.inside(caster)) {
            return com.starkinhon.battlegroundsmod.power.powers.DomainSpace.grounded(caster);
        }
        if (!caster.onGround()) {
            return false;
        }
        BlockPos below = BlockPos.containing(caster.getX(), caster.getY() - 0.2, caster.getZ());
        return level.getBlockState(below).isFaceSturdy(level, below, net.minecraft.core.Direction.UP);
    }

    private static void slam(LivingEntity caster, ServerLevel level, SubCommon.Guard guard, boolean big) {
        Vec3 fwd = SubCommon.flat(caster.getLookAngle());
        fwd = fwd.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0, caster.getYRot()) : fwd.normalize();
        Vec3 center = SubCommon.ground(level, caster.position().add(fwd.scale(1.1)));
        Vec3 rumo = fwd;
        int seed = SubCommon.RANDOM.nextInt(1 << 20);
        SubCommon.pose(caster, "itadori.teia");
        SubCommon.busy(caster, BURST + 4);
        Freeze.holdLookFree(caster, BURST);
        Tasks.add(age -> {
            if (guard.broken()) {
                Freeze.free(caster);
                if (age > PALM) {
                    ItadoriNet.corta(level, caster, ItadoriNet.TEIA);
                }
                return true;
            }
            if (age == PALM) {
                ItadoriNet.velho(() -> {
                    SubNet.send(level, Jj2Net.ITA_WEB, seed, center, Vec3.ZERO, big ? 1 : 0, 0, 0);
                    DbCommon.screen(level, center, 24);
                });
                ItadoriNet.cena(level, caster, ItadoriNet.TEIA, 0, center, rumo, seed, big ? 1 : 0);
                // (the scissors running along the threads until the burst are in it)
                MoveSound.own(level, center, ModSounds.ITADORI_TEIA_PALMA);
            }
            if (age == BURST) {
                Freeze.free(caster);
                burstWeb(caster, level, center, seed, big);
                return true;
            }
            return false;
        });
    }

    // The web cuts: whoever stands on a thread is cut and thrown up, and the ground jumps along every thread.
    private static void burstWeb(LivingEntity caster, ServerLevel level, Vec3 center, int seed, boolean big) {
        List<ItadoriWeb.Line> lines = ItadoriWeb.lines(seed, big);
        ItadoriNet.cena(level, caster, ItadoriNet.TEIA, 1, center, Vec3.ZERO, 0, 0);
        // the cuts bursting: a shock ring on the screen and a shake, bigger for the held (big) web (Stark 2026-11-28: "tá
        // muito sem impacto")
        ItadoriNet.velho(() -> {
            DbCommon.screen(level, center.add(0, 1, 0), 27);
            shock(level, center.add(0, 0.6, 0), big ? 1.0f : 0.6f, 0x9CC6FF, big ? 1.4f : 0.8f);
        });
        MoveSound.loose(level, center, ModSounds.ITADORI_TEIA_ESTOURA, big ? 1 : 0.85f, big ? 0.92f : 1.06f);
        for (LivingEntity e : Combat.inRadius(level, center.add(0, 0.5, 0), ItadoriWeb.radius(big) + 1.2, caster)) {
            if (Math.abs(e.getY() - center.y) > 2.5) {
                continue;
            }
            double dx = e.getX() - center.x;
            double dz = e.getZ() - center.z;
            boolean on = false;
            for (ItadoriWeb.Line l : lines) {
                if (ItadoriWeb.distance(l, dx, dz) < 0.6 + e.getBbWidth() * 0.5) {
                    on = true;
                    break;
                }
            }
            if (!on) {
                continue;
            }
            Vec3 c = Combat.center(e);
            Combat.hurtMagic(caster, e, 14);
            // the mod's own blood, as Sukuna's cuts spill it, a little less
            com.starkinhon.battlegroundsmod.combat.Blood.mark(e, com.starkinhon.battlegroundsmod.combat.Blood.CLEAVE, 0.7f, caster);
            Stun.apply(e, 25);
            e.setDeltaMovement(e.getDeltaMovement().add(0, 0.95, 0));
            e.hurtMarked = true;
            ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_CUT, 0, c, caster.position().subtract(c), 2, 0, 0));
            ItadoriNet.golpe(level, caster, ItadoriNet.TEIA, 2, e, new Vec3(0, 1, 0), 0);
            hitstop(e, big ? 3 : 2);
        }
        if (!BlockRules.canBreak(level)) {
            return;
        }
        // The blocks along the threads jump (spread over 3 ticks).
        int cap = big ? 200 : 120;
        int n = 0;
        for (ItadoriWeb.Line l : lines) {
            double len = Math.hypot(l.bx() - l.ax(), l.bz() - l.az());
            double step = l.spoke() ? 0.75 : 0.85;
            int k = Math.max(1, (int) Math.round(len / step));
            for (int i = 0; i < k && n < cap; i++, n++) {
                double u = (i + 0.5) / k;
                Vec3 p = center.add(l.ax() + (l.bx() - l.ax()) * u, 0, l.az() + (l.bz() - l.az()) * u);
                double sx = -(l.bz() - l.az()) / len;
                double sz = (l.bx() - l.ax()) / len;
                double sg = SubCommon.RANDOM.nextBoolean() ? 1 : -1;
                double pow = l.spoke() ? 1 : 0.8;
                Tasks.later(1 + n % 3, () -> jump(level, p, sx * sg, sz * sg, pow));
            }
        }
    }

    // One block of the ground under p thrown up (and a little to one side), as the preview's burstLine.
    private static void jump(ServerLevel level, Vec3 p, double sx, double sz, double pow) {
        Vec3 g = SubCommon.ground(level, p);
        BlockPos at = BlockPos.containing(g.x, g.y - 0.5, g.z);
        BlockState s = level.getBlockState(at);
        // water and lava go too (BlockRules.dissolve)
        if (com.starkinhon.battlegroundsmod.combat.BlockRules.dissolve(level, at, s)) {
            return;
        }
        if (s.isAir() || !s.getFluidState().isEmpty() || BlockRules.keeps(s) || s.getDestroySpeed(level, at) < 0) {
            return;
        }
        FallingBlockEntity block = FallingBlockEntity.fall(level, at, s);
        block.dropItem = false;
        double side = 0.6 + SubCommon.RANDOM.nextDouble() * 1.6;
        double up = (4 + SubCommon.RANDOM.nextDouble() * 5) * pow;
        block.setDeltaMovement(new Vec3(sx * side, up, sz * side).scale(1 / 20.0 * 1.6));
        block.hurtMarked = true;
    }

    // ---------- C: Corte de Tesoura (tap) / Clivar (held) ----------

    private static boolean corte(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int bossHold = SubCommon.RANDOM.nextFloat() < 0.6f ? 0 : 20;
        Tasks.add(age -> {
            if (guard.broken()) {
                return true;
            }
            boolean held = SubCommon.held(caster, age, bossHold);
            if (!held && age < 4) {
                cut(caster, level, guard);
                return true;
            }
            if (age >= 4) {
                clivar(caster, level, guard);
                return true;
            }
            return false;
        });
        return true;
    }

    // The tap: two hand cuts in the air, the X on the target at middle range.
    private static void cut(LivingEntity caster, ServerLevel level, SubCommon.Guard guard) {
        LivingEntity t = JjCommon.target(caster, 18);
        if (t == null) {
            SubCommon.warn(caster, "itadori.miss");
            JjCommon.shorten(caster, 2, 40);
            return;
        }
        SubCommon.pose(caster, "itadori.cortes");
        SubCommon.busy(caster, 12);
        MoveSound.own(level, caster.position(), ModSounds.ITADORI_CORTE_ARMA);
        ItadoriNet.cena(level, caster, ItadoriNet.CORTE, 0, Combat.center(t), t.position().subtract(caster.position()), t.getId(), 0);
        Tasks.add(age -> {
            if (guard.broken() || !t.isAlive()) {
                ItadoriNet.corta(level, caster, ItadoriNet.CORTE);
                return true;
            }
            if (age == 4 || age == 7) {
                Vec3 c = Combat.center(t);
                ItadoriNet.velho(() -> {
                    SubNet.send(level, Jj2Net.ITA_CUT, 0, c, caster.position().subtract(c), age == 4 ? 0 : 1, 0, 0);
                    // each cut landing: a small shock and a light shake, the body caught for a tick
                    shock(level, c, 0.3f, 0xFFFFFF, 0.35f);
                });
                ItadoriNet.golpe(level, caster, ItadoriNet.CORTE, age == 4 ? 1 : 2, t, t.position().subtract(caster.position()), 0);
                Combat.hurtMagic(caster, t, 6);
                com.starkinhon.battlegroundsmod.combat.Blood.mark(t, com.starkinhon.battlegroundsmod.combat.Blood.CLEAVE, 0.5f, caster);
                Stun.apply(t, 8);
                hitstop(t, 1);
                MoveSound.loose(level, c, ModSounds.ITADORI_CORTE);
            }
            if (age == 10) {
                Vec3 c = Combat.center(t);
                Vec3 dir = SubCommon.flat(c.subtract(caster.position()));
                Combat.hurtMagic(caster, t, 6);
                Stun.apply(t, 25);
                Combat.push(t, dir, 0.6, 0.35);
                com.starkinhon.battlegroundsmod.combat.Blood.mark(t, com.starkinhon.battlegroundsmod.combat.Blood.CLEAVE, 0.6f, caster);
                ItadoriNet.velho(() -> {
                    DbCommon.screen(level, c, 24);
                    shock(level, c, 0.5f, 0xFFFFFF, 0.55f);
                });
                ItadoriNet.golpe(level, caster, ItadoriNet.CORTE, 3, t, dir, 0);
                hitstop(t, 2);
                MoveSound.loose(level, c, ModSounds.ITADORI_CORTE_X);
                return true;
            }
            return false;
        });
    }

    // Held: the Clivar. Charge with the scissors in his hand, dash in, palm on them, the "cut here" line, the scissors close.
    private static final double CLIVAR_REACH = 12 * 1.6;

    private static void clivar(LivingEntity caster, ServerLevel level, SubCommon.Guard guard) {
        int charge = 14;
        int dash = 5;
        int close = 10;
        SubCommon.pose(caster, "itadori.clivar_carga");
        SubCommon.busy(caster, charge + dash + close + 6);
        ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_HAND_SCISSORS, caster.getId(), caster.position(), Vec3.ZERO, charge + 2, 0, 0));
        ItadoriNet.cena(level, caster, ItadoriNet.CLIVAR, 0, caster.position(), caster.getLookAngle(), charge, 0);
        MoveSound.own(level, caster.position(), ModSounds.ITADORI_CLIV_CARGA);
        int loopId = SubNet.newId();
        LivingEntity[] t = {null};
        Vec3[] at = {caster.position()};
        Vec3[] from = {caster.position()};
        Tasks.add(age -> {
            if (guard.broken() || (t[0] != null && !t[0].isAlive())) {
                SubCommon.cutPose(caster, "itadori.clivar");
                ItadoriNet.corta(level, caster, ItadoriNet.CLIVAR);
                Freeze.free(caster);
                ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_HAND_SCISSORS, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 0));
                if (t[0] != null) {
                    ItadoriNet.velho(() -> SubNet.send(level, SubNet.CUT_LOOP, loopId, t[0].position(), new Vec3(loopR(t[0]), 1, t[0].getId()), 1, 0, 1));
                    Freeze.free(t[0]);
                }
                return true;
            }
            if (age < charge) {
                Charge.report(caster, age / (float) charge);
                caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3, 2, false, false));
                return false;
            }
            if (age == charge) {
                ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_HAND_SCISSORS, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 0));
                // reach 12 x 1.6 (Stark 2026-11-29: he had to be too close to catch someone with it)
                t[0] = JjCommon.target(caster, CLIVAR_REACH);
                if (t[0] == null) {
                    SubCommon.cutPose(caster, "itadori.clivar");
                    ItadoriNet.corta(level, caster, ItadoriNet.CLIVAR);
                    SubCommon.warn(caster, "itadori.miss");
                    JjCommon.shorten(caster, 2, 60);
                    return true;
                }
                from[0] = caster.position();
                SubCommon.pose(caster, "itadori.clivar_corre");
                JjCommon.carry(caster, dash, at);
                Vec3 vai = t[0].position().subtract(caster.position());
                ItadoriNet.cena(level, caster, ItadoriNet.CLIVAR, 1, caster.position(), vai, (float) Math.max(1, vai.length() - 1.1), 0);
                MoveSound.own(level, caster.position(), ModSounds.ITADORI_CLIV_CORRE);
            }
            LivingEntity target = t[0];
            int d = age - charge;
            if (d <= dash) {
                Vec3 to = target.position().subtract(SubCommon.flat(target.position().subtract(from[0])).scale(1.1));
                at[0] = from[0].lerp(to, SubCommon.easeOutCubic(Math.min(1, (d + 1) / (float) dash)));
                if (d < dash) {
                    return false;
                }
                // The palm on them: the loop goes round, they are held while it closes.
                Freeze.free(caster);
                SubCommon.pose(caster, "itadori.clivar");
                Freeze.hold(target, JjCommon.control(caster, target, close + 2));
                // (the scissors closing at 6 are in it)
                MoveSound.own(level, target.position(), ModSounds.ITADORI_CLIV_PRENDE);
                ItadoriNet.velho(() -> {
                    DbCommon.hit(level, JjCommon.contact(caster, target), 0.6f, com.starkinhon.battlegroundsmod.power.powers.sub.db.Db.WHITE);
                    // the preview's contact: speed lines on the screen (no trail behind the dash, it never had one)
                    DbCommon.screen(level, JjCommon.contact(caster, target), 61);
                });
                ItadoriNet.cena(level, caster, ItadoriNet.CLIVAR, 2, target.position(), target.position().subtract(caster.position()), target.getId(), target.getBbWidth());
            }
            int c = d - dash;
            float k = c < 6 ? 0 : Math.min(1, (c - 6) / 4f);
            ItadoriNet.velho(() -> SubNet.send(level, SubNet.CUT_LOOP, loopId, target.position(), new Vec3(loopR(target), 1, target.getId()), k, 0, 0));
            if (c < close) {
                return false;
            }
            ItadoriNet.velho(() -> SubNet.send(level, SubNet.CUT_LOOP, loopId, target.position(), new Vec3(loopR(target), 1, target.getId()), 1, 0, 1));
            Freeze.free(target);
            Vec3 tc = Combat.center(target);
            Vec3 dir = SubCommon.flat(target.position().subtract(caster.position()));
            float reach = 8.5f;
            ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_CLIVAR, 0, tc, dir, reach, 0, 0));
            ItadoriNet.golpe(level, caster, ItadoriNet.CLIVAR, 3, target, dir, 0);
            Defense.breakGuard(target, caster);
            Combat.hurtMagic(caster, target, 26);
            com.starkinhon.battlegroundsmod.combat.Blood.mark(target, com.starkinhon.battlegroundsmod.combat.Blood.CLEAVE, 0.9f, caster);
            Stun.apply(target, JjCommon.isBoss(target) ? 52 : 40);
            Combat.push(target, dir, 1.0, 0.45);
            ItadoriNet.velho(() -> {
                DbCommon.screen(level, tc, 27);
                shock(level, tc, 0.9f, 0x6FA8FF, 1.2f);
            });
            hitstop(caster, 3);
            hitstop(target, 3);
            MoveSound.loose(level, tc, ModSounds.ITADORI_CLIV_CORTA);
            groundCut(caster, level, target.position(), dir, reach);
            return true;
        });
    }

    private static float loopR(LivingEntity t) {
        return t.getBbWidth() * 0.75f + 0.05f;
    }

    // The two cuts opening the ground behind them (preview: from 0.35 to 0.9 to each side, 8.5 long): the blocks jump.
    private static void groundCut(LivingEntity caster, ServerLevel level, Vec3 feet, Vec3 dir, float reach) {
        if (!BlockRules.canBreak(level)) {
            return;
        }
        Vec3 side = new Vec3(-dir.z, 0, dir.x);
        int n = 0;
        for (int sg = -1; sg <= 1; sg += 2) {
            Vec3 a = feet.add(side.scale(sg * 0.35)).add(dir.scale(0.4));
            Vec3 b = feet.add(side.scale(sg * 0.9)).add(dir.scale(reach));
            int k = (int) Math.round(a.distanceTo(b) / 0.7);
            for (int i = 0; i < k; i++) {
                Vec3 p = a.lerp(b, (i + 0.5) / k);
                double s = sg;
                Tasks.later(1 + i / 3, () -> jump(level, p, side.x * s, side.z * s, 0.8));
                n++;
            }
        }
    }

    // ---------- V: Sangue Perfurante (tap) / Convergence (held) ----------

    private static boolean sangue(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int press = 9;
        int full = 22;
        int bossHold = SubCommon.RANDOM.nextFloat() < 0.5f ? 0 : full + press;
        int id = SubNet.newId();
        SubCommon.pose(caster, "itadori.sangue_carga");
        SubCommon.busy(caster, press + full + 30);
        int voice = MoveSound.held(level, caster.position(), ModSounds.ITADORI_SAN_APERTA, 1);
        float[] k = {0};
        int[] fired = {-1};
        int[] pour = {0};
        boolean[] thick = {false};
        float[] aim = {0, 0};
        Vec3[] groove = {null};
        Set<Integer> hit = new HashSet<>();
        ItadoriNet.cena(level, caster, ItadoriNet.SANGUE, 0, caster.position(), caster.getLookAngle(), 0, 0);
        Tasks.add(age -> {
            Vec3 hands = DbCommon.hands(caster);
            if (guard.broken()) {
                MoveSound.release(level, voice);
                SubCommon.cutPose(caster, "itadori.sangue");
                ItadoriNet.velho(() -> {
                    SubNet.send(level, SubNet.BLOOD_BALL, id, hands, Vec3.ZERO, 0, 0, 1);
                    SubNet.send(level, SubNet.BLOOD_SWEEP, id, hands, Vec3.ZERO, 0, 0, 1);
                    SubNet.send(level, SubNet.MAX_CHARGE, caster.getId(), hands, Vec3.ZERO, 0, 0, 1);
                });
                ItadoriNet.corta(level, caster, ItadoriNet.SANGUE);
                return true;
            }
            if (fired[0] < 0) {
                boolean held = SubCommon.held(caster, age, bossHold);
                if (age < press) {
                    // the ball compressed between the palms, trembling
                    ItadoriNet.velho(() -> SubNet.send(level, SubNet.BLOOD_BALL, id, hands, caster.getLookAngle(), 0.22f, 0.3f * age / press, 0));
                    caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3, 2, false, false));
                    return false;
                }
                if (held && age < press + full) {
                    // the Convergence: blood pulled from his body to the hands, the ball growing
                    k[0] = (age - press) / (float) full;
                    if (!thick[0]) {
                        ItadoriNet.cena(level, caster, ItadoriNet.SANGUE, 1, hands, Vec3.ZERO, 0, 0);
                    }
                    thick[0] = true;
                    Charge.report(caster, k[0]);
                    ItadoriNet.velho(() -> {
                        SubNet.send(level, SubNet.MAX_CHARGE, caster.getId(), hands, Vec3.ZERO, k[0], 0, 0);
                        SubNet.send(level, SubNet.BLOOD_BALL, id, hands, caster.getLookAngle(), 0.3f + 0.25f * k[0], k[0], 0);
                    });
                    caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3, 2, false, false));
                    return false;
                }
                fired[0] = age;
                com.starkinhon.battlegroundsmod.combat.UltPrep.done(caster);
                thick[0] = thick[0] && k[0] > 0.3f;
                pour[0] = thick[0] ? 18 : 6;
                ItadoriNet.velho(() -> {
                    SubNet.send(level, SubNet.BLOOD_BALL, id, hands, Vec3.ZERO, 0, 0, 1);
                    SubNet.send(level, SubNet.MAX_CHARGE, caster.getId(), hands, Vec3.ZERO, 1, 0, 1);
                    DbCommon.screen(level, hands, thick[0] ? 30 : 29);
                });
                SubCommon.pose(caster, "itadori.sangue_jato");
                SubCommon.busy(caster, pour[0] + 4);
                MoveSound.release(level, voice);
                MoveSound.own(level, hands, thick[0] ? ModSounds.ITADORI_SAN_JATO : ModSounds.ITADORI_SAN_TIRO);
                aim[0] = caster.getYRot();
                aim[1] = caster.getXRot();
            }
            int t = age - fired[0];
            boolean last = t >= pour[0];
            double len = thick[0] ? 40 : 30;
            Vec3 dir = caster.getLookAngle();
            LivingEntity aimed = caster instanceof Player ? null : JjCommon.target(caster, len);
            if (aimed != null) {
                dir = Combat.center(aimed).subtract(hands).normalize();
            }
            if (thick[0]) {
                // the end, as the preview: the jet sinks only a little (0.1 rad from 0.2 s to 0.65 s), as the liquid starts
                // to feel its weight, so it meets the ground far ahead and rakes it from far to near (Stark 2026-11-28: it
                // used to turn 70 degrees down at once and stop at his feet)
                float u = SubCommon.smooth((t - 4) / 9f);
                float yaw = (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90;
                float pitch = (float) (-Math.asin(Mth.clamp(dir.y, -1, 1)) * Mth.RAD_TO_DEG);
                dir = Vec3.directionFromRotation(pitch + 5.73f * u, yaw);
            }
            // no boring: the jet is made to meet the ground far ahead and rake it (its groove), not to dig a well
            Vec3 end = DbCommon.beamEnd(caster, level, hands, dir, len, thick[0] ? 1.2 : 0.5, true, false);
            ItadoriNet.velho(() -> SubNet.send(level, SubNet.BLOOD_SWEEP, id, hands, end.subtract(hands), thick[0] ? 0.55f : 0.06f, 0, last ? 1 : 0));
            if (t == 0) {
                ItadoriNet.cena(level, caster, ItadoriNet.SANGUE, 2, hands, end.subtract(hands), thick[0] ? 1 : 0, 0);
            } else {
                ItadoriNet.cena(level, caster, ItadoriNet.SANGUE, 3, hands, end.subtract(hands), last ? 1 : 0, 0);
            }
            if (thick[0] && end.distanceTo(hands) < len - 0.5) {
                // where it meets the ground: the groove, cut every half block from the last point to this one, and the
                // blood spilling there
                Vec3 g = SubCommon.ground(level, end);
                if (end.y - g.y < 2.5) {
                    Vec3 from = groove[0] == null || groove[0].distanceTo(g) > 12 ? g : groove[0];
                    int steps = Math.max(1, (int) Math.ceil(from.distanceTo(g) / 0.5));
                    for (int i = 1; i <= steps; i++) {
                        JjCommon.carve(level, from.lerp(g, i / (double) steps), 0.9, hands);
                    }
                    groove[0] = g;
                    if (t % 2 == 0) {
                        ItadoriNet.velho(() -> SubNet.send(level, SubNet.BLOOD_POOL, SubNet.newId(), g, Vec3.ZERO, 200, 0.7f + 0.4f * SubCommon.RANDOM.nextFloat(), 1));
                    }
                    ItadoriNet.cena(level, caster, ItadoriNet.SANGUE, 5, g, dir, 0, 0);
                }
            }
            for (LivingEntity e : Combat.alongLine(level, hands, end, thick[0] ? 1.3 : 0.6, caster)) {
                if (!hit.add(e.getId())) {
                    if (thick[0] && t % 6 == 0) {
                        Combat.hurtMagic(caster, e, 2);
                    }
                    continue;
                }
                Defense.breakGuard(e, caster);
                if (MoveSound.paced(level, caster, "itadori_fura", 3)) {
                    MoveSound.loose(level, Combat.center(e), ModSounds.ITADORI_SAN_FURA);
                }
                Combat.hurtMagic(caster, e, thick[0] ? 26 : 12);
                Stun.apply(e, thick[0] ? 30 : 25);
                Combat.push(e, dir, thick[0] ? 1.4 : 0.3, thick[0] ? 0.4 : 0.05);
                // the blood goes out the back (the mod's own blood, Stark 2026-11-28: nothing glowing)
                com.starkinhon.battlegroundsmod.combat.Blood.mark(e, com.starkinhon.battlegroundsmod.combat.Blood.PIERCE, thick[0] ? 1f : 0.6f, dir, Vec3.ZERO);
                ItadoriNet.golpe(level, caster, ItadoriNet.SANGUE, 4, e, dir, thick[0] ? 1 : 0);
            }
            if (t % 3 == 0) {
                if (MoveSound.paced(level, caster, "itadori_respinga", 6)) {
                    MoveSound.loose(level, end, ModSounds.ITADORI_SAN_RESPINGA);
                }
            }
            if (last) {
                SubCommon.letGo(caster, "itadori.sangue_jato");
            }
            return last;
        });
        return true;
    }

    // ---------- B: Marca na Alma ----------

    private static boolean marca(LivingEntity caster, ServerLevel level) {
        LivingEntity t = JjCommon.target(caster, 24);
        if (t == null) {
            SubCommon.warn(caster, "itadori.alma_nada");
            return false;
        }
        SubCommon.pose(caster, "itadori.alma");
        if (caster instanceof ServerPlayer player) {
            SubNet.sendTo(player, Jj2Net.ITA_LIDS, t.getId(), Combat.center(t), Vec3.ZERO, 0, 0, 0);
        }
        UUID id = caster.getUUID();
        LivingEntity old = MARKED.get(id);
        if (old != null && old != t && SubCommon.hasState(old, SOUL_MARK)) {
            SubCommon.clearState(old, SOUL_MARK);
            ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_SOUL, old.getId(), old.position(), Vec3.ZERO, 0, 0, 0));
            ItadoriNet.corta(level, old, ItadoriNet.ALMA);
        }
        // the soul shows when his eyes open (0.22 s)
        Tasks.later(4, () -> {
            if (!t.isAlive() || !caster.isAlive()) {
                return;
            }
            SubCommon.setState(t, SOUL_MARK, SOUL_TICKS);
            MARKED.put(id, t);
            ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_SOUL, t.getId(), t.position(), Vec3.ZERO, SOUL_TICKS, 0, 0));
            // (of the marked one, whoever marked them: marked again, the one from before goes)
            ItadoriNet.corta(level, t, ItadoriNet.ALMA);
            ItadoriNet.cena(level, t, ItadoriNet.ALMA, 0, t.position(), t.position().subtract(caster.position()), 0, 0);
            MoveSound.loose(level, t.position(), ModSounds.ITADORI_ALMA_MARCA);
            Tasks.add(age -> {
                if (MARKED.get(id) != t) {
                    return true;
                }
                if (!t.isAlive() || !SubCommon.hasState(t, SOUL_MARK)) {
                    MARKED.remove(id);
                    ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_SOUL, t.getId(), t.position(), Vec3.ZERO, 0, 0, 0));
                    ItadoriNet.corta(level, t, ItadoriNet.ALMA);
                    return true;
                }
                return false;
            });
        });
        MoveSound.own(level, caster.position(), ModSounds.ITADORI_ALMA_OLHO);
        return true;
    }

    // A strong blow on the marked soul: torn out of the body (back with a jolt), the move undone, 3 s without power.
    private static void rip(LivingEntity caster, ServerLevel level, LivingEntity t) {
        MARKED.remove(caster.getUUID());
        SubCommon.clearState(t, SOUL_MARK);
        Vec3 dir = SubCommon.flat(t.position().subtract(caster.position()));
        int ticks = JjCommon.control(caster, t, 60);
        ItadoriNet.cena(level, t, ItadoriNet.ALMA, 1, t.position(), dir, ticks, 0);
        PowerLogic.seal(t, ticks);
        Vec3 c = Combat.center(t);
        ItadoriNet.velho(() -> {
            SubNet.send(level, Jj2Net.ITA_SOUL, t.getId(), t.position(), Vec3.ZERO, 0, 0, 0);
            SubNet.send(level, Jj2Net.ITA_RIP, t.getId(), t.position(), dir, 0, 0, 0);
            DbCommon.hit(level, c, 1.2f, com.starkinhon.battlegroundsmod.power.powers.sub.db.Db.WHITE);
        });
        MoveSound.loose(level, c, ModSounds.ITADORI_ALMA_ARRANCA);
        if (caster instanceof Player player) {
            SubCommon.warn(player, "itadori.alma", Math.round(ticks / 20f));
        }
    }

    // ---------- Shift+Z: Escama Vermelha ----------

    private static boolean escama(LivingEntity caster, ServerLevel level) {
        int beat = 7;
        int ticks = 200;
        SubCommon.pose(caster, "itadori.escama");
        SubCommon.busy(caster, 26);
        SubCommon.Guard guard = SubCommon.guard(caster);
        // (the second beat, the blood let loose at 7, is in it)
        MoveSound.own(level, caster.position(), ModSounds.ITADORI_ESCAMA);
        Tasks.later(beat, () -> {
            if (guard.broken() || !caster.isAlive()) {
                return;
            }
            ItadoriNet.velho(() -> SubNet.send(level, Jj2Net.ITA_VEINS, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 0));
            ItadoriNet.cena(level, caster, ItadoriNet.ESCAMA, 0, caster.position(), caster.getLookAngle(), 0, 0);
            SubCommon.setState(caster, ESCAMA, ticks);
            caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, 1, false, false));
            caster.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, ticks, 2, false, false));
            // the forced blood: 8% of his life
            caster.setHealth(Math.max(1, caster.getHealth() - caster.getMaxHealth() * 0.08f));
        });
        return true;
    }

    public static void clear() {
        MODES.clear();
        MARKED.clear();
    }

    // The Black Flash ring is closing round the target and Z is the 5th blow (the HUD's "press again", power/PressAgain).
    public static boolean ringOpen(LivingEntity caster) {
        Mode m = MODES.get(caster.getUUID());
        return m != null && m.ringOn != null;
    }

    // The Divergent mode is on (the bot doesn't press Z again in it, it punches: boss/SubKits.Itadori).
    public static boolean divergentOn(LivingEntity caster) {
        return MODES.containsKey(caster.getUUID());
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        MODES.remove(caster.getUUID());
        MARKED.remove(caster.getUUID());
    }
}
