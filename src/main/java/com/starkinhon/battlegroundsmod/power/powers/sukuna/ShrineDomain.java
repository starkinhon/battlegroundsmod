// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sukuna;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModEffects;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stamina;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Vimana;
import com.starkinhon.battlegroundsmod.skill.DominioSpec;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// V (ult): Expansão de Domínio: Santuário Malevolente, ported from the 3D preview Stark approved (forja/sukuna-dominio,
// v35, 2026-11-09 05:36) with his game rules (05:36 and 05:39):
// - the press: Sukuna is rooted and untouchable, and the same shockwave as Gojo's runs out of him (WAVE ticks to the
//   raio of 40): every attack in flight it reaches stops in the air, and is swallowed when the wave is done. Everyone it
//   reaches is caught: their move is cut off and they are paralyzed; a player with stamina left is told they resist.
// - if it caught someone ("se a expansão pegar mesmo"), the cutscene plays (the approved cut, CUT_LEN ticks, see the
//   client's SukunaDomainScene): everyone caught stays truly paralyzed, nobody can touch Sukuna and nobody but him can
//   touch those caught. The sign plays in the world as normal gameplay; at CUT_DROP (the drop, where the cutscene
//   starts) everyone is taken into a space of its own above the world (DominioSpec.arena, the same as Gojo's), the nearest one 20 blocks in front of him.
// - from CUT_PLAY (the camera back over his shoulder, second 13 of the cutscene) everyone moves freely until it closes,
//   FREE_TICKS later. Inside: the Desmantelar cuts all over cut everyone but Sukuna a little and stun them a little
//   (CUT_EVERY / CUT_STUN; a player still resisting with stamina is not stunned, and their stamina drains), and Clivar,
//   homing, never misses: it cuts everyone but him every CLIVAR_EVERY ticks until the end. Techniques are allowed inside.
// - V again closes it (as Gojo's). V twice (the second press within DOUBLE_TAP ticks) opens it fast: no cutscene, the
//   screen goes from the black aura and the six eyes (cut tick QUICK_FROM) straight to the domain cutting. If the wave
//   caught nobody it opens fast too.
// - the escape (Stark 2026-11-23, same rule as Gojo's): after the wave, a player who still resists with stamina is not
//   held: the Santuário waits (up to escapeTicks, Sukuna still in his sign) while their stamina drains (escapeDrain
//   per second, no slowing: Sukuna has no Blue to pull them, so his is the easier one to run from). Past the raio
//   (+ ESCAPE_SLACK) they are free of it; at zero stamina they are paralyzed like everyone. It opens when nobody is left
//   resisting (or the time is up). A bot Sukuna whose Santuário ends up with nobody caught closes it. Not in the duel's
//   takeover, and the Duelo de Expansões' answer window still counts real ticks (Active.ticks).
// - when it closes everyone is put back where they were in the world, and Sukuna's technique is burnt out (as Gojo's).
public final class ShrineDomain {
    public static final String SKILL = "sukuna.dominio";
    public static final double RADIUS = 40;
    // The shockwave: from the press to the raio.
    public static final int WAVE = 16;
    public static final int DOUBLE_TAP = 8;
    // The cutscene's own clock (Stark's cut in the preview's editor), in ticks after the wave.
    public static final int CUT_INSIDE = 128;
    // The sign (cut 0 to CUT_DROP) is played in the world as normal gameplay, everyone where they are (Stark 2026-12-03:
    // the close on the hands swapped the world for a flat field that had nothing to do with it). The cutscene and the
    // trip into the domain's own space start at the drop.
    public static final int CUT_DROP = 60;
    public static final int CUT_PLAY = 282;
    public static final int CUT_LEN = 428;
    // The fast version shows the cut from here (the black aura and the six eyes) to CUT_RED, then jumps to CUT_PLAY.
    public static final int QUICK_FROM = 124;
    public static final int CUT_RED = 154;
    // How long it lasts once everyone moves (Gojo's void: 30 s).
    public static final int FREE_TICKS = 600;
    // Closing: it cracks and breaks like glass (client SukunaDomainScene, 12 ticks of cracks), the pieces fall, and only
    // then everyone comes back (Stark 2026-11-28: it used to just go black in 12 ticks, "não quebra como vidro").
    public static final int CLOSE_TICKS = 24;
    // The sure hits (Tier 0 values, the attacker's tier scales them like every move, Combat.hurt).
    public static final int CUT_EVERY = 16;
    public static final int CUT_STUN = 8;
    private static final float CUT_DAMAGE = 5;
    // Clivar snaps CLIVAR_FIRST ticks after the play starts (the grid measures the body first), then every CLIVAR_EVERY.
    public static final int CLIVAR_FIRST = 1;
    public static final int CLIVAR_EVERY = 7;
    private static final float CLIVAR_DAMAGE = 4;
    // Stamina a resisting player loses per second inside (percent of the max).
    private static final double RESIST_DRAIN = 8;
    // The escape: how far past the raio they must get. The window and the drain are Gojo's (Stark 2026-11-25: "o mesmo
    // tempo de janela de fuga que a do Gojo, pra ser justo"): from the press up to when his tunnel takes everyone (his
    // fases.choque + fases.branco, 10 s) and his drenoEstaminaPorSegundo, read from gojo.dominio (escapeTicks/escapeDrain).
    private static final double ESCAPE_SLACK = 1.0;
    // Even with nobody resisting, it never opens before this many ticks from the press: the Duelo de Expansões' answer
    // window (DomainDuel.WINDOW) is up by then, and the press no longer reads as instant (Stark 2026-11-25).
    private static final int MIN_OPEN = com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.WINDOW + 4;
    private static final int BURNOUT_TICKS = 200;
    private static final double VIEW_DISTANCE = 192;
    private static final int HOLD_STEP = 10;
    private static final double TARGET_GAP = 20;
    private static final double FLOOR_SLACK = 1.5;
    private static final String BACK_TAG = "soulsbattlegrounds_shrine_back";
    // Payload modes.
    public static final int M_WAVE = 0, M_CUTSCENE = 1, M_QUICK = 2, M_CLOSE = 3, M_GONE = 4;
    // The cutscene from the six eyes on (QUICK_FROM): the Santuário that took Gojo's tunnel over in the duel.
    public static final int M_TAKEOVER = 5;
    // Stark's opening sound starts now, OPENING_LEAD ticks before the cut (client SukunaDomainScene.mix).
    public static final int M_OPENING = 6;
    // Where Stark's opening sits on the cut's clock (his reference video, 2026-12-03): dominio_cutscene.ogg starts 0.96 s
    // before the cut (cut 0, when it is decided). Sent from the press only when the cut will come at MIN_OPEN.
    public static final int OPENING_LEAD = 19;

    // The longest the Santuário waits after the wave on those resisting: Gojo's window from the press, less the wave.
    private static int escapeTicks() {
        return Math.max(MIN_OPEN, DominioSpec.get(false).tunnelTick()) - WAVE;
    }

    // What those resisting lose per second while it waits (percent of the max): Gojo's drain.
    private static double escapeDrain() {
        return DominioSpec.get(false).acerto().drain();
    }

    private static final class Active {
        final LivingEntity caster;
        final ServerLevel level;
        final Vec3 center;
        final Vec3 arena;
        final Set<LivingEntity> caught = new HashSet<>();
        final Set<LivingEntity> free = new HashSet<>();
        final Map<LivingEntity, Vec3> back = new LinkedHashMap<>();
        final Set<ServerPlayer> granted = new HashSet<>();
        final Map<LivingEntity, Runnable> holds = new HashMap<>();
        float forward;
        boolean quick;
        boolean decided;
        boolean inside;
        boolean cancelled;
        boolean closing;
        // Gave way to a Duelo de Expansões (duel/DomainDuel): gone without a trace, the duel goes on from here.
        boolean yielded;
        // Ticks already gone by when it started (the domain the duel's winner gets starts after the wave).
        int skip;
        // Taken over from Gojo's domain (the duel): where each one was in the world before his tunnel took them up, and
        // the players his domain already let fly (they stay so, no fall in between).
        Map<LivingEntity, Vec3> origin = Map.of();
        Set<ServerPlayer> inherited = new HashSet<>();
        int age;
        // Real ticks since it started (age without the escape wait), for the Duelo de Expansões' answer window.
        int ticks;
        // Ticks spent waiting on those resisting (the escape), -1 before it started.
        int waited = -1;
        // The opening's sound was sent (M_OPENING) ahead of the cut.
        boolean opening;
        int closeAt = -1;
        int deadAt = -1;

        Active(LivingEntity caster, ServerLevel level, Vec3 center) {
            this.caster = caster;
            this.level = level;
            this.center = center;
            this.arena = DominioSpec.arena(level, center);
            this.forward = caster.getYRot();
        }

        double cut() {
            return ShrineDomain.cut(quick, age);
        }

        // The cutscene is playing: everyone caught held still, Sukuna untouchable.
        boolean scene() {
            return decided && !quick && age - WAVE < CUT_PLAY;
        }
    }

    private static final List<Active> ACTIVE = new ArrayList<>();

    private ShrineDomain() {
    }

    // The cut tick shown at age ticks after the press: -1 during the wave; the fast version runs QUICK_FROM..CUT_RED,
    // then jumps to CUT_PLAY. The client runs the same clock.
    public static double cut(boolean quick, double age) {
        if (age < WAVE) {
            return -1;
        }
        double e = age - WAVE;
        if (!quick) {
            return e;
        }
        double transition = CUT_RED - QUICK_FROM;
        return e < transition ? QUICK_FROM + e : CUT_PLAY + (e - transition);
    }

    // The shockwave's front, age ticks after the press.
    public static double waveRadius(double age) {
        double k = Mth.clamp(age / (WAVE - 2.0), 0, 1);
        return RADIUS * (1 - Math.pow(1 - k, 3));
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        for (Active a : ACTIVE) {
            if (a.caster == caster) {
                return false;
            }
        }
        // Opening on Itadori's domain (in it, or caught by it): his breaks first, everyone back in the world.
        com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.giveWay(caster);
        if (com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.sukunaOpened(caster, level)) {
            // Gojo's domain opened just before, with Sukuna inside its reach: the two fight for it (duel/DomainDuel).
            return true;
        }
        PowerData data = caster.getData(ModAttachments.POWER);
        Active active = new Active(caster, level, caster.position());
        ACTIVE.add(active);
        int still = WAVE + CUT_PLAY;
        data.busyTicks = still;
        holdCaster(active, still);
        send(active, M_WAVE, Math.round(caster.getYRot() * 10), -1);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), SKILL, false));
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 1.4f, 0.6f);
        run(active, level);
        return true;
    }

    // Sukuna won the Duelo de Expansões: his Santuário takes over right away, the fast version (no wave, no cutscene:
    // the black aura and the six eyes, then the cutting), with Gojo and everyone who was in Gojo's domain caught in it.
    // It opens where Gojo's did (center, out in the world), but everyone is already up in the space above it from his
    // tunnel (from: who and where they came from): the red takes the tunnel over and they are inside the Santuário without
    // ever touching the ground (Stark, 2026-11-09: the shatter and the trip back to the world in between looked off).
    public static void startWon(LivingEntity caster, ServerLevel level, Vec3 center, java.util.Collection<LivingEntity> victims,
            com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid.Handover from) {
        // The cutscene from the black aura and the six eyes on (Stark, 2026-11-09 18:15: "com o céu vermelho e o Santuário
        // sendo revelado, pra ficar mais épico"): everyone held, Sukuna untouchable, until the camera is back on him.
        // Its space is laid out around Sukuna (the cutscene's shots are framed on him standing at its origin): opened
        // around where he stood in the world, not around Gojo's center, or the close on his face looked at the empty
        // floor with him somewhere behind the Santuário (Stark, 2026-11-09).
        Vec3 at = from.back().getOrDefault(caster, center);
        Active active = new Active(caster, level, at);
        active.skip = WAVE + QUICK_FROM;
        active.origin = from.back();
        active.inherited.addAll(from.granted());
        ACTIVE.add(active);
        int still = CUT_PLAY - QUICK_FROM;
        caster.getData(ModAttachments.POWER).busyTicks = still;
        holdCaster(active, still);
        for (LivingEntity v : victims) {
            if (v != caster && v.isAlive() && !v.isRemoved() && v.level() == level) {
                catchOne(active, v, true);
            }
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), SKILL, false));
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.6f, 0.5f);
        run(active, level);
    }

    // The Sukuna whose Santuário opened at most window ticks ago with other inside its raio, or already taken up into
    // its space (a Gojo who can still answer with his own), or null. While it still waits on those resisting (the 10 s
    // escape, not decided yet) it can always be answered: the answer window is the escape window (playtest 2026-11-25).
    public static LivingEntity openedNear(LivingEntity other, int window) {
        for (Active active : ACTIVE) {
            if (active.caster != other && !active.closing && !active.cancelled && !active.yielded && active.caster.isAlive()
                    && (active.ticks <= window || !active.decided && active.waited >= 0) && active.level == other.level()
                    && (other.position().distanceTo(active.center) <= RADIUS || active.back.containsKey(other))) {
                return active.caster;
            }
        }
        return null;
    }

    // Gives way to the duel: everything it started stops (its holds, the clients' scene) and it is gone, no burnout.
    public static void yieldTo(LivingEntity caster) {
        for (Active active : List.copyOf(ACTIVE)) {
            if (active.caster != caster || active.closing || active.yielded) {
                continue;
            }
            active.yielded = true;
            release(active);
            // Sukuna himself, held in his sign by it: let go of (the duel holds him its own way).
            Freeze.freeAll(caster);
            caster.removeEffect(ModEffects.ENRAIZADO);
            caster.getData(ModAttachments.POWER).busyTicks = 0;
            comeBack(active);
            send(active, M_GONE, 0, -1);
            ACTIVE.remove(active);
        }
    }

    // The middle of the floor of his Santuário while everyone in it moves freely, or null (his arrow in it, Fuga).
    static Vec3 stage(LivingEntity caster) {
        for (Active active : ACTIVE) {
            if (active.caster == caster && active.inside && !active.closing && !active.yielded && active.cut() >= CUT_PLAY) {
                return active.arena;
            }
        }
        return null;
    }

    // Burnt whole by his own arrow (Fuga.burst): gone at once, with no glass, and his technique burns out as in any close.
    static void consume(LivingEntity caster) {
        for (Active active : List.copyOf(ACTIVE)) {
            if (active.caster == caster && !active.yielded) {
                active.yielded = true;
                release(active);
                comeBack(active);
                burnout(active);
                send(active, M_GONE, 0, -1);
                ACTIVE.remove(active);
            }
        }
    }

    // Gone right now, whatever point it was at (DomainSpace.end).
    public static void end(LivingEntity caster) {
        for (Active active : List.copyOf(ACTIVE)) {
            if (active.caster == caster && !active.yielded) {
                active.yielded = true;
                release(active);
                comeBack(active);
                com.starkinhon.battlegroundsmod.combat.SkillStop.stop(caster);
                send(active, M_GONE, 0, -1);
                ACTIVE.remove(active);
            }
        }
    }

    private static void run(Active active, ServerLevel level) {
        LivingEntity caster = active.caster;
        Tasks.add(raw -> {
            if (active.yielded) {
                return true;
            }
            active.ticks = raw + active.skip;
            if (active.waited >= 0 && !active.decided && !active.closing) {
                // Waiting on those resisting: the Santuário's clock stays at the end of the wave.
                active.skip--;
            }
            int age = raw + active.skip;
            active.age = age;
            boolean gone = !caster.isAlive() || caster.isRemoved() || caster.level() != level;
            int end = WAVE + (active.quick ? (CUT_RED - QUICK_FROM) : CUT_PLAY) + FREE_TICKS;
            boolean allDead = active.deadAt >= 0 && age >= active.deadAt + 40;
            if (!active.closing && (gone || active.cancelled || allDead && !Fuga.burning(caster) || (active.decided && age >= end && !Fuga.burning(caster)))) {
                close(active);
            }
            if (active.closing) {
                if (age >= active.closeAt + CLOSE_TICKS) {
                    comeBack(active);
                    burnout(active);
                    send(active, M_GONE, 0, -1);
                    ACTIVE.remove(active);
                    return true;
                }
                if (active.inside) {
                    floor(active);
                }
                return false;
            }
            if (raw == MIN_OPEN - OPENING_LEAD && !active.opening && calm(active)) {
                // Nobody resists: the cut comes at MIN_OPEN, so Stark's opening starts OPENING_LEAD ticks ahead of it.
                active.opening = true;
                send(active, M_OPENING, 0, -1);
            }
            if (age < WAVE) {
                wave(active, age);
            } else if (!active.decided && !escape(active)) {
                if (caster instanceof Player || active.waited < 0 || active.caught.stream().anyMatch(LivingEntity::isAlive)) {
                    decide(active);
                    if (active.waited > 0 && !active.quick) {
                        // It waited: Sukuna held in his sign again for the whole opening, from here.
                        caster.getData(ModAttachments.POWER).busyTicks = CUT_PLAY;
                        holdCaster(active, CUT_PLAY);
                    }
                } else {
                    // A bot whose every target ran: no empty Santuário standing in the world.
                    close(active);
                }
            }
            if (active.decided) {
                inside(active);
            }
            return false;
        });
    }

    private static void holdCaster(Active active, int ticks) {
        LivingEntity caster = active.caster;
        Freeze.holdLookFree(caster, ticks);
        caster.addEffect(new MobEffectInstance(ModEffects.ENRAIZADO, ticks, 0, false, false, false));
    }

    // The shockwave: holds the attacks it reaches, catches everyone in it.
    private static void wave(Active active, int age) {
        double front = waveRadius(age);
        Destructible.holdAround(active.level, active.center, front, WAVE - age + 4, active.caster);
        for (LivingEntity victim : Combat.inRadius(active.level, active.center, front, active.caster)) {
            catchOne(active, victim, true);
        }
        keepHeld(active, age);
    }

    // Everyone caught stays truly still (a tick of overlap so nobody slips free in between).
    private static void keepHeld(Active active, int age) {
        for (LivingEntity v : active.caught) {
            if (v.isAlive() && !v.isRemoved() && (active.decided || !Stamina.resists(v)) && (age % HOLD_STEP == 0 || !Freeze.isFrozen(v))) {
                hold(active, v);
            }
        }
    }

    private static void catchOne(Active active, LivingEntity victim, boolean paralyze) {
        if (victim == active.caster) {
            return;
        }
        if (spared(victim)) {
            if (active.free.add(victim) && active.inside) {
                takeInside(active, victim);
            }
            return;
        }
        if (!active.caught.add(victim)) {
            return;
        }
        if (victim.hasData(ModAttachments.POWER)) {
            PowerLogic.interrupt(victim);
        }
        // A boss or bot tries to get out like a player would, on a budget in place of stamina.
        com.starkinhon.battlegroundsmod.power.powers.DomainEscape.caught(victim, active, active.center, RADIUS, () -> ACTIVE.contains(active));
        if (Stamina.resists(victim) && victim instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.shrine_resist").withStyle(st -> st.withColor(0xFF6070)), true);
        }
        if (paralyze && (active.decided || !Stamina.resists(victim))) {
            // Before it opens, those resisting with stamina are not held (as in Gojo's): they can run from the press.
            hold(active, victim);
        }
        if (active.inside) {
            takeInside(active, victim);
        }
    }

    private static void hold(Active active, LivingEntity victim) {
        // paralyzed, he can't fly it any more
        Vimana.bringDown(victim);
        Runnable old = active.holds.put(victim, Freeze.holdLoose(victim, HOLD_STEP + 1, spot -> within(active, spot)));
        if (old != null) {
            old.run();
        }
    }

    private static void release(Active active) {
        for (Runnable r : active.holds.values()) {
            r.run();
        }
        active.holds.clear();
    }

    // After the wave, before it opens: true while it still waits on someone resisting with stamina. Those resisting run
    // free (not held, not slowed) while their stamina drains; out past the raio they got away; at zero they are held.
    private static boolean escape(Active active) {
        if (active.skip > 0) {
            // The duel's takeover: everyone is already up in its space.
            return false;
        }
        LivingEntity caster = active.caster;
        if (com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.foe(caster) != null) {
            return false;
        }
        // Ticks of waiting it still owes the minimum (MIN_OPEN from the press), whoever resists.
        boolean early = !active.caught.isEmpty() && WAVE + Math.max(0, active.waited) < MIN_OPEN;
        if (active.waited < 0) {
            if (!early && active.caught.stream().noneMatch(v -> v.isAlive() && Stamina.resists(v))) {
                return false;
            }
            active.waited = 0;
        }
        if (active.waited >= escapeTicks()) {
            return false;
        }
        active.waited++;
        // The wave reached all of it: whoever walks in now is caught too.
        for (LivingEntity victim : Combat.inRadius(active.level, active.center, RADIUS, caster)) {
            catchOne(active, victim, true);
        }
        double far = (RADIUS + ESCAPE_SLACK) * (RADIUS + ESCAPE_SLACK);
        boolean waiting = false;
        for (LivingEntity v : List.copyOf(active.caught)) {
            if (!v.isAlive() || v.isRemoved()) {
                continue;
            }
            if (!Stamina.resists(v)) {
                if (active.waited % HOLD_STEP == 0 || !Freeze.isFrozen(v)) {
                    hold(active, v);
                }
                continue;
            }
            Runnable held = active.holds.remove(v);
            if (held != null) {
                held.run();
            }
            if (v.level() != active.level || Combat.center(v).distanceToSqr(active.center) > far) {
                active.caught.remove(v);
                if (v instanceof ServerPlayer player) {
                    player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.domain_escaped")
                            .withStyle(st -> st.withColor(0xFF6070)), true);
                }
                continue;
            }
            Stamina.drain(v, escapeDrain() / 20.0);
            if (Stamina.resists(v)) {
                waiting = true;
            } else {
                hold(active, v);
            }
        }
        return waiting || early;
    }

    // Still waiting for the minimum only (someone caught, nobody resisting, no duel): the cut comes right at MIN_OPEN.
    private static boolean calm(Active active) {
        if (active.decided || active.quick || active.closing || active.cancelled || active.skip > 0) {
            return false;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.foe(active.caster) != null) {
            return false;
        }
        boolean anyone = false;
        for (LivingEntity v : active.caught) {
            if (v.isAlive() && !v.isRemoved()) {
                if (Stamina.resists(v)) {
                    return false;
                }
                anyone = true;
            }
        }
        return anyone;
    }

    // The wave is done: what it stopped is swallowed; the cutscene plays if it caught someone, else it opens fast.
    private static void decide(Active active) {
        active.decided = true;
        Destructible.eraseAlong(active.level, active.center, active.center, RADIUS, active.caster);
        boolean anyone = active.caught.stream().anyMatch(LivingEntity::isAlive);
        if (!anyone) {
            active.quick = true;
        }
        LivingEntity target = nearest(active);
        if (target != null && active.caster.isAlive()) {
            Vec3 to = target.position().subtract(active.caster.position());
            if (to.horizontalDistanceSqr() > 1.0E-4) {
                active.forward = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90;
            }
        }
        if (!active.quick) {
            Freeze.face(active.caster, active.forward, 0);
        }
        int yaw10 = Math.round(active.forward * 10);
        send(active, active.quick ? M_QUICK : active.skip > WAVE ? M_TAKEOVER : M_CUTSCENE, yaw10, target != null ? target.getId() : -1);
        // Everyone goes into the domain's own space when the cutscene starts, at the drop (Stark 07:27: the drop and the
        // drowning play on its clean flat stage, so no block of the world gets in the way). The sign before it stays in
        // the world (CUT_DROP); the fast version and the takeover start past it, so they go in right now as before.
        if (active.cut() >= CUT_DROP) {
            goInside(active);
        }
        if (active.quick) {
            freeCaster(active);
            release(active);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(active.caster, new ModPayloads.PlaySkillAnimation(active.caster.getId(), "", false));
        }
    }

    private static LivingEntity nearest(Active active) {
        LivingEntity caster = active.caster;
        if (caster instanceof Mob mob && mob.getTarget() != null && active.caught.contains(mob.getTarget()) && mob.getTarget().isAlive()) {
            return mob.getTarget();
        }
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        for (LivingEntity v : active.caught) {
            double d = v.distanceToSqr(caster);
            if (v.isAlive() && d < bd) {
                bd = d;
                best = v;
            }
        }
        return best;
    }

    private static void freeCaster(Active active) {
        LivingEntity caster = active.caster;
        caster.getData(ModAttachments.POWER).busyTicks = 0;
        Freeze.free(caster);
        caster.removeEffect(ModEffects.ENRAIZADO);
    }

    // After the wave: the cutscene (everyone held), the trip inside, then the sure hits until it closes.
    private static void inside(Active active) {
        double c = active.cut();
        int age = active.age;
        if (!active.inside && c >= CUT_DROP) {
            goInside(active);
        }
        if (active.inside) {
            floor(active);
        }
        if (active.inside) {
            // The dome in the world is solid from outside: nobody walks in (Stark 2026-11-23; before, whoever walked into
            // where it opened was caught and taken in).
            com.starkinhon.battlegroundsmod.power.powers.DomainSpace.wall(active.level, active.center, RADIUS, active.caster);
        } else {
            for (LivingEntity victim : Combat.inRadius(active.level, active.center, RADIUS, active.caster)) {
                if (!active.back.containsKey(victim)) {
                    catchOne(active, victim, active.scene());
                }
            }
        }
        if (active.scene()) {
            keepHeld(active, age);
            return;
        }
        if (c >= CUT_PLAY && c - 1 < CUT_PLAY && !active.quick) {
            // Second 13: the camera is back over his shoulder, everyone moves.
            freeCaster(active);
            release(active);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(active.caster, new ModPayloads.PlaySkillAnimation(active.caster.getId(), "", false));
        }
        if (c < CUT_PLAY || Fuga.burning(active.caster)) {
            // (his fire arrow takes all of it: the cuts stop, Stark 2026-12-29)
            return;
        }
        int p = (int) Math.round(c - CUT_PLAY);
        boolean clivar = p >= CLIVAR_FIRST && (p - CLIVAR_FIRST) % CLIVAR_EVERY == 0;
        LivingEntity caster = active.caster;
        for (LivingEntity v : active.caught) {
            if (!v.isAlive() || v.isRemoved() || v.level() != active.level) {
                continue;
            }
            boolean resisting = Stamina.resists(v);
            if (resisting) {
                Stamina.drain(v, RESIST_DRAIN / 20.0);
            }
            if (Math.floorMod(p + cutPhase(v.getId()), CUT_EVERY) == 0) {
                domainCut(caster, v, CUT_DAMAGE);
                if (!resisting) {
                    Stun.apply(v, CUT_STUN);
                    // Techniques still work inside, but a charged one gets cut off by each cut that lands (Stark,
                    // 2026-11-09): quick moves come out, holding one is a gamble unless you resist with stamina.
                    if (com.starkinhon.battlegroundsmod.combat.Charge.charging(v)) {
                        com.starkinhon.battlegroundsmod.power.PowerLogic.interrupt(v);
                    }
                }
            }
            if (clivar) {
                domainCut(caster, v, CLIVAR_DAMAGE);
                // the ship under him is cut too (Stark 2026-12-28: he flew the Vimana inside it, out of reach)
                Vimana.carved(v);
                active.level.playSound(null, v.getX(), v.getY() + 1, v.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.7f, 0.6f + 0.3f * (p % 3));
            }
        }
        if (active.deadAt < 0 && !active.caught.isEmpty() && active.caught.stream().noneMatch(LivingEntity::isAlive)) {
            active.deadAt = age;
        }
    }

    // A cut of the domain: its damage only, the hurt's own knockback taken back, like Kokushibo's moons (Stark,
    // 2026-11-09: Madara kept flying across the domain from the cuts). Only the domain's cuts: every other blow inside
    // still throws as usual.
    private static void domainCut(LivingEntity caster, LivingEntity v, float damage) {
        Vec3 motion = v.getDeltaMovement();
        Combat.hurt(caster, v, damage);
        v.setDeltaMovement(motion);
        v.hurtMarked = true;
    }

    // When each one's little cut lands, spread so they don't all land on the same tick (the client draws it the same).
    public static int cutPhase(int id) {
        return Math.floorMod(id * 7 + 3, CUT_EVERY);
    }

    // Into the space of its own: everyone where they were relative to Sukuna, the nearest one TARGET_GAP in front of him.
    private static void goInside(Active active) {
        active.inside = true;
        LivingEntity caster = active.caster;
        if (caster.isAlive()) {
            takeInside(active, caster);
        }
        for (LivingEntity v : List.copyOf(active.caught)) {
            if (v.isAlive() && !v.isRemoved() && v.level() == active.level) {
                takeInside(active, v);
            }
        }
        for (LivingEntity v : List.copyOf(active.free)) {
            if (v.isAlive() && !v.isRemoved() && v.level() == active.level) {
                takeInside(active, v);
            }
        }
        LivingEntity target = nearest(active);
        if (target != null && caster.isAlive()) {
            Vec3 dir = Vec3.directionFromRotation(0, active.forward);
            dir = new Vec3(dir.x, 0, dir.z).normalize();
            Vec3 spot = caster.position().add(dir.scale(TARGET_GAP));
            Freeze.face(caster, active.forward, 0);
            if (Freeze.isFrozen(target)) {
                Freeze.place(target, new Vec3(spot.x, active.arena.y, spot.z), Mth.wrapDegrees(active.forward + 180), 0);
            } else {
                put(target, new Vec3(spot.x, active.arena.y, spot.z));
            }
        }
    }

    private static void takeInside(Active active, LivingEntity entity) {
        if (active.back.containsKey(entity)) {
            return;
        }
        // (his ship stays out in the world: riding it, he would be put back on it there)
        Vimana.bringDown(entity);
        Vec3 from = active.origin.getOrDefault(entity, entity.position());
        active.back.put(entity, from);
        if (entity instanceof ServerPlayer player) {
            CompoundTag tag = new CompoundTag();
            tag.putDouble("x", from.x);
            tag.putDouble("y", from.y);
            tag.putDouble("z", from.z);
            player.getPersistentData().put(BACK_TAG, tag);
            if (active.inherited.remove(player)) {
                // Gojo's domain let them fly for its inside: this one takes that over (and takes it back at the end).
                active.granted.add(player);
            } else if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
                active.granted.add(player);
            }
        }
        // Kept within the barrier's raio around where it opened.
        Vec3 rel = new Vec3(from.x - active.center.x, 0, from.z - active.center.z);
        if (rel.length() > RADIUS - 2) {
            rel = rel.normalize().scale(RADIUS - 2);
        }
        put(entity, new Vec3(active.center.x + rel.x, active.arena.y, active.center.z + rel.z));
    }

    // spot, put back within the barrier when past it (where a hit can throw someone paralyzed, Freeze.holdLoose).
    private static Vec3 within(Active active, Vec3 spot) {
        double dx = spot.x - active.center.x;
        double dz = spot.z - active.center.z;
        double r = Math.sqrt(dx * dx + dz * dz);
        double max = RADIUS - 1.5;
        if (r <= max) {
            return spot;
        }
        return new Vec3(active.center.x + dx * max / r, spot.y, active.center.z + dz * max / r);
    }

    // The floor holds everyone up, and the barrier keeps everyone within its raio.
    private static void floor(Active active) {
        double y = active.arena.y;
        for (LivingEntity entity : active.back.keySet()) {
            if (!entity.isAlive() || entity.isRemoved() || entity.level() != active.level) {
                continue;
            }
            entity.resetFallDistance();
            double dx = entity.getX() - active.center.x;
            double dz = entity.getZ() - active.center.z;
            double r = Math.sqrt(dx * dx + dz * dz);
            boolean out = r > RADIUS - 0.5;
            if (entity instanceof ServerPlayer player) {
                if (player.getAbilities().flying && active.granted.contains(player)) {
                    player.getAbilities().flying = false;
                    player.onUpdateAbilities();
                }
                if (player.getY() < y - FLOOR_SLACK || out) {
                    double k = out ? (RADIUS - 1.5) / r : 1;
                    put(player, new Vec3(active.center.x + dx * k, Math.max(player.getY(), y), active.center.z + dz * k));
                }
                continue;
            }
            if (Freeze.isFrozen(entity)) {
                continue;
            }
            if (out) {
                double k = (RADIUS - 1.5) / r;
                entity.setPos(active.center.x + dx * k, entity.getY(), active.center.z + dz * k);
            }
            // No blocks up here, so no paths: mobs walk straight at whoever they hunt (DomainSpace.steer).
            com.starkinhon.battlegroundsmod.power.powers.DomainSpace.steer(entity, y);
            if (entity.getY() < y) {
                entity.setPos(entity.getX(), y, entity.getZ());
            }
            if (entity.getY() <= y + 1.0E-3) {
                Vec3 v = entity.getDeltaMovement();
                entity.setDeltaMovement(v.x, Math.max(0, v.y), v.z);
                entity.setOnGround(true);
            }
        }
    }

    private static void close(Active active) {
        active.closing = true;
        active.closeAt = active.age;
        release(active);
        if (active.caster.isAlive()) {
            freeCaster(active);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(active.caster, new ModPayloads.PlaySkillAnimation(active.caster.getId(), "", false));
        }
        com.starkinhon.battlegroundsmod.combat.SkillStop.stop(active.caster);
        send(active, M_CLOSE, 0, -1);
    }

    private static void comeBack(Active active) {
        if (!active.inside) {
            return;
        }
        active.inside = false;
        for (Map.Entry<LivingEntity, Vec3> entry : active.back.entrySet()) {
            LivingEntity entity = entry.getKey();
            if (entity instanceof ServerPlayer player) {
                player.getPersistentData().remove(BACK_TAG);
                if (active.granted.contains(player)) {
                    player.getAbilities().mayfly = player.isCreative() || player.isSpectator();
                    player.getAbilities().flying = false;
                    player.onUpdateAbilities();
                }
            }
            if (entity.isAlive() && !entity.isRemoved() && entity.level() == active.level) {
                Vimana.letGo(entity);
                entity.resetFallDistance();
                put(entity, entry.getValue());
            }
        }
        active.back.clear();
        active.granted.clear();
    }

    private static void burnout(Active active) {
        LivingEntity caster = active.caster;
        if (!active.decided || !caster.isAlive() || caster.isRemoved() || !caster.hasData(ModAttachments.POWER)) {
            return;
        }
        PowerLogic.seal(caster, BURNOUT_TICKS);
        if (caster instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.technique_burnout", BURNOUT_TICKS / 20)
                    .withStyle(st -> st.withColor(0xFF5555)), true);
        }
    }

    private static void put(LivingEntity entity, Vec3 pos) {
        if (Freeze.isFrozen(entity)) {
            Freeze.place(entity, pos, entity.getYRot(), entity.getXRot());
        } else if (entity instanceof ServerPlayer player) {
            player.connection.teleport(pos.x, pos.y, pos.z, player.getYRot(), player.getXRot());
        } else {
            entity.teleportTo(pos.x, pos.y, pos.z);
        }
        entity.setDeltaMovement(Vec3.ZERO);
        entity.hurtMarked = true;
    }

    private static boolean spared(LivingEntity entity) {
        return (entity instanceof Player player && player.isCreative())
                || com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon.inSimpleDomain(entity);
    }

    // ---- hooks ----

    // His Santuário is open and V still answers (the fast version or the close: the HUD's "press again", PressAgain).
    public static boolean pressable(LivingEntity caster) {
        for (Active active : ACTIVE) {
            if (active.caster == caster && !active.closing && !active.cancelled) {
                return true;
            }
        }
        return false;
    }

    // V again: the second press within DOUBLE_TAP ticks of the first makes it the fast version; any later press closes it.
    public static boolean press(LivingEntity caster) {
        for (Active active : ACTIVE) {
            if (active.caster != caster || active.closing || active.cancelled) {
                continue;
            }
            if (Fuga.burning(caster)) {
                // it ends with the arrow
                return true;
            }
            if (!active.decided && active.age <= DOUBLE_TAP) {
                if (!active.quick) {
                    active.quick = true;
                }
                return true;
            }
            active.cancelled = true;
            return true;
        }
        return false;
    }

    // Caught while the cutscene plays: no skills, no boss moves.
    public static boolean blocks(LivingEntity entity) {
        for (Active active : ACTIVE) {
            if (active.caster != entity && active.caught.contains(entity) && (!active.decided || active.scene()) && !active.closing) {
                return true;
            }
        }
        return false;
    }

    // While the wave runs and the cutscene plays nothing touches Sukuna, and nobody but him touches those caught.
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        LivingEntity hurt = event.getEntity();
        for (Active active : ACTIVE) {
            if (active.closing || !(active.age < WAVE || active.scene())) {
                continue;
            }
            if (active.caster == hurt) {
                event.setCanceled(true);
                return;
            }
            if (active.caught.contains(hurt) && event.getSource().getEntity() != active.caster) {
                event.setCanceled(true);
                return;
            }
        }
    }

    // a and b are not in the same space (one inside a Santuário, the other out in the world or in another one).
    public static boolean apart(LivingEntity a, LivingEntity b) {
        return insideOf(a) != insideOf(b);
    }

    // Up in the space of a Santuário (his own or someone else's).
    public static boolean insideAny(LivingEntity entity) {
        return insideOf(entity) != null;
    }

    // His Santuário is open (not closing yet).
    public static boolean open(LivingEntity caster) {
        for (Active active : ACTIVE) {
            if (active.caster == caster && !active.closing && !active.yielded) {
                return true;
            }
        }
        return false;
    }

    // A Santuário still open (not closing) with entity within its raio, out in the world: whoever it is coming for.
    public static boolean around(LivingEntity entity) {
        for (Active active : ACTIVE) {
            if (active.caster != entity && !active.closing && !active.yielded && active.level == entity.level()
                    && entity.position().distanceTo(active.center) <= RADIUS) {
                return true;
            }
        }
        return false;
    }

    // Broken from outside (Gojo's Expansão de 0,2 s on Sukuna while his opens): it closes like his own V closes it, on
    // the next tick of its task (holds let go, everyone back in the world). True when there was one.
    public static boolean cancel(LivingEntity caster) {
        boolean any = false;
        for (Active active : ACTIVE) {
            if (active.caster == caster && !active.closing && !active.yielded && !active.cancelled) {
                active.cancelled = true;
                any = true;
            }
        }
        return any;
    }

    // The arenas are taking entity somewhere else (the next fight of a Dungeon, home) or the fight it was in is over: it is
    // out of every Santuário it is caught in or up in, for good. Without this, the Santuário's end (comeBack) put it back
    // where it stood when it was taken in, long after the arena had moved it on (Stark 2026-11-20: Sukuna killed inside his
    // own expansion in the Dungeon, the next arena came up with the party still in it, and they were thrown back to the
    // old arena: the new challenger was left alone, vanished and the run broke). putBack: put it down now where it was
    // taken in from (the arena's floor); false when the caller moves it anyway. If entity opened one, that one closes
    // (everyone else comes back as usual). True when entity was in one.
    public static boolean release(LivingEntity entity, boolean putBack) {
        boolean any = cancel(entity);
        for (Active active : ACTIVE) {
            if (active.yielded) {
                continue;
            }
            boolean caught = active.caught.remove(entity) | active.free.remove(entity);
            Runnable hold = active.holds.remove(entity);
            if (hold != null) {
                hold.run();
            }
            Vec3 from = active.back.remove(entity);
            if (from == null && !caught) {
                continue;
            }
            any = true;
            if (entity instanceof ServerPlayer player) {
                player.getPersistentData().remove(BACK_TAG);
                active.inherited.remove(player);
                if (active.granted.remove(player)) {
                    player.getAbilities().mayfly = player.isCreative() || player.isSpectator();
                    player.getAbilities().flying = false;
                    player.onUpdateAbilities();
                }
                if (player != active.caster) {
                    // its screen lets go of the Santuário (floor, sky, camera) while it may still go on for the others
                    PacketDistributor.sendToPlayer(player, new ModPayloads.SukunaDomain(active.caster.getId(), active.center, M_GONE, 0, -1, false));
                }
            }
            if (from != null) {
                Vimana.letGo(entity);
            }
            if (from != null && putBack && entity.isAlive() && !entity.isRemoved() && entity.level() == active.level) {
                entity.resetFallDistance();
                put(entity, from);
            }
        }
        return any;
    }

    // The height of the floor when entity is up in the Santuário's space, NaN otherwise (see DomainSpace).
    public static double floorY(LivingEntity entity) {
        Active active = insideOf(entity);
        return active != null ? active.arena.y : Double.NaN;
    }

    // A move of entity's to spot stays within the barrier it is up in (always true outside one).
    public static boolean keepsInside(LivingEntity entity, Vec3 spot) {
        Active active = insideOf(entity);
        if (active == null) {
            return true;
        }
        double dx = spot.x - active.center.x;
        double dz = spot.z - active.center.z;
        double r = RADIUS - 1.5;
        return dx * dx + dz * dz <= r * r;
    }

    // spot, put back margin blocks within the barrier of the Santuário entity is up in; the same spot when it is inside it
    // already or entity is in none.
    public static Vec3 within(LivingEntity entity, Vec3 spot, double margin) {
        Active active = insideOf(entity);
        if (active == null) {
            return spot;
        }
        double dx = spot.x - active.center.x, dz = spot.z - active.center.z, r = Math.sqrt(dx * dx + dz * dz), max = RADIUS - margin;
        return r <= max ? spot : new Vec3(active.center.x + dx * max / r, spot.y, active.center.z + dz * max / r);
    }

    // DomainSpace.quebra: the ones who is caught in close now.
    public static boolean quebra(LivingEntity who) {
        boolean any = false;
        for (Active active : ACTIVE) {
            if (!active.yielded && (active.caster == who || active.caught.contains(who) || active.back.containsKey(who))) {
                active.cancelled = true;
                any = true;
            }
        }
        return any;
    }

    public static boolean caught(LivingEntity who) {
        for (Active active : ACTIVE) {
            if (!active.yielded && (active.caster == who || active.caught.contains(who) || active.back.containsKey(who))) {
                return true;
            }
        }
        return false;
    }

    private static Active insideOf(LivingEntity entity) {
        for (Active active : ACTIVE) {
            if (active.inside && active.back.containsKey(entity)) {
                return active;
            }
        }
        return null;
    }

    public static void onLogin(ServerPlayer player) {
        if (!player.getPersistentData().contains(BACK_TAG)) {
            return;
        }
        CompoundTag tag = player.getPersistentData().getCompound(BACK_TAG);
        player.getPersistentData().remove(BACK_TAG);
        player.getAbilities().mayfly = player.isCreative() || player.isSpectator();
        player.getAbilities().flying = player.isSpectator();
        player.onUpdateAbilities();
        player.resetFallDistance();
        player.connection.teleport(tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"), player.getYRot(), player.getXRot());
    }

    public static void clear() {
        ACTIVE.clear();
    }

    private static void send(Active active, int mode, int a, int b) {
        Vec3 center = active.center;
        for (ServerPlayer player : active.level.players()) {
            boolean near = player.position().distanceToSqr(center) <= VIEW_DISTANCE * VIEW_DISTANCE
                    || player.position().distanceToSqr(active.arena) <= VIEW_DISTANCE * VIEW_DISTANCE;
            if (!near && player != active.caster) {
                continue;
            }
            // Those in it see the cutscene: Sukuna, everyone caught, the creative players inside with him.
            boolean part = player == active.caster || active.caught.contains(player) || active.free.contains(player);
            PacketDistributor.sendToPlayer(player, new ModPayloads.SukunaDomain(active.caster.getId(), center, mode, a, b, part));
        }
    }
}
