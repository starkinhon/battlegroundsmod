// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gojo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModEffects;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.SkillSounds;
import com.starkinhon.battlegroundsmod.combat.Stamina;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.skill.DominioSpec;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// V (ult): Expansão de Domínio: Vazio Infinito (gojo.dominio.json, see DominioSpec for the phases). The server side:
// Gojo held still in his pose and untouchable (Infinity) until the tunnel is over; the shockwave stopping every attack
// in flight around him, then the white erasing them; everyone within raio paralyzed from the press (and their moves cut off) until
// the domain shatters, also anyone who walks in later. Inside, only Gojo acts: any other attack is erased, nobody else can
// use a skill (blocks), and nobody but Gojo can hurt those caught. When the tunnel starts, Gojo and his target are turned
// face to face, the target 20 blocks straight in front of Gojo, and the clients are told who the target is. No cutscene.
// The inside is a space of its own (DominioSpec.arena): when the tunnel starts, Gojo and everyone caught are taken
// straight up above the build height, the same places relative to each other, onto a floor of their own that holds them
// up (no blocks there, so it works the same opened in the air, on a hill or in a forest), and are brought back where they
// were when it shatters. Players up there may fly for the server (so it never kicks them for floating) but are kept on
// the floor; if the server stops while someone is up there, they are put back on their next login.
// A kill inside is told to the clients, whose screens go to red and white ink, and
// when the target dies the domain shatters. Everything seen is on the clients (client/fx/DomainScene). If Gojo falls, it
// shatters early too.
public final class InfiniteVoid {
    public static final String SKILL = DominioSpec.SKILL;
    // Players this far away get the domain, so they see the ball from outside.
    private static final double VIEW_DISTANCE = 192;
    // Those caught are held in short stretches, so they go free the moment it ends (or Gojo falls).
    private static final int HOLD_STEP = 10;
    // The domain shatters this long after its target dies, once the red and white ink has played.
    private static final int KILL_CLOSE_DELAY = 30;
    // In the tunnel the target stands this far straight in front of Gojo.
    private static final double TARGET_GAP = 20;
    // How long the clients wait to hear of the tunnel's places, so the target has been seen where it was put (the
    // tunnel's direction is measured from it).
    private static final int PLACE_SYNC_TICKS = 4;
    // Someone below the floor by more than this (lag, a knockback) is put back on it.
    private static final double FLOOR_SLACK = 1.5;
    // How fast someone paralyzed up in the air comes down onto the floor, blocks a tick.
    private static final double DROP_STEP = 0.9;
    // Saved on players taken inside, so a server stop never leaves them in the sky (see onLogin).
    private static final String BACK_TAG = "soulsbattlegrounds_void_back";
    // How far past the edge (or above or below the inside's floor) Gojo can be before he counts as gone from it.
    private static final double LEAVE_SLACK = 6;
    private static final double LEAVE_UP = 48;
    // How far past the domain's reach a caught player still resisting must get to be free of it.
    private static final double ESCAPE_SLACK = 1.0;

    // A domain open right now: for the kills inside it and Gojo's Infinity.
    private static final class Active {
        final LivingEntity caster;
        final ServerLevel level;
        final Vec3 center;
        final DominioSpec spec;
        final boolean awakened;
        final Set<LivingEntity> caught = new HashSet<>();
        // Players in creative inside it: taken in with Gojo, but free (see spared).
        final Set<LivingEntity> free = new HashSet<>();
        // The floor of the inside, straight above center.
        final Vec3 arena;
        // Everyone taken inside, and where each was in the world.
        final Map<LivingEntity, Vec3> back = new LinkedHashMap<>();
        // Players who were allowed to fly only for this (so the server never kicks them for floating).
        final Set<ServerPlayer> granted = new HashSet<>();
        boolean inside;
        // Gojo pressed V again: it shatters now.
        boolean cancelled;
        // The domain is over and Brain Damage has been given for after it.
        boolean braindamaged;
        LivingEntity target;
        int age;
        // The Duelo de Expansões (duel/DomainDuel) holds the domain's clock still while the two fight for it in the
        // tunnel (paused), and moves it (offset: ticks taken off the task's own age; the tie jumps to the void, Gojo
        // reopening it winds it back).
        boolean paused;
        int offset;
        // Sukuna won the duel: the domain is his now (handOver), gone without shattering.
        boolean handed;
        // When the target (or the last one caught) died, -1 while they live.
        int killedAt = -1;

        Active(LivingEntity caster, ServerLevel level, Vec3 center, DominioSpec spec, boolean awakened) {
            this.caster = caster;
            this.level = level;
            this.center = center;
            this.spec = spec;
            this.awakened = awakened;
            this.arena = DominioSpec.arena(level, center);
        }
    }

    private static final List<Active> ACTIVE = new ArrayList<>();

    private InfiniteVoid() {
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        // Opening on Itadori's domain (in it, or caught by it): his breaks first, everyone back in the world.
        com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.giveWay(caster);
        // Answering a Santuário that just opened (the Duelo de Expansões): it gives way first, so everyone is back in the
        // world before the domain reads where it opens.
        LivingEntity answered = com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.answering(caster);
        PowerData data = caster.getData(ModAttachments.POWER);
        boolean awakened = data.awakened;
        DominioSpec spec = DominioSpec.get(awakened);
        Vec3 center = caster.position();
        double radius = spec.radius();
        int wave = spec.ondaTick();
        int white = spec.whiteTick();
        int tunnel = spec.tunnelTick();
        int voidTick = spec.voidTick();
        int close = spec.closeTick();
        int release = close + Math.min(spec.closeTicks(), 16);

        // Gojo stands still through the sign, the white and the tunnel; he moves again when the void opens. His camera
        // stays free (like the Katon): he can look around, and it changes nothing, the domain aims by positions. Rooted
        // too, so the client doesn't even try to walk and get pulled back.
        data.busyTicks = voidTick;
        if (spec.dominio().pararUsuario()) {
            Freeze.holdLookFree(caster, voidTick);
            caster.addEffect(new MobEffectInstance(ModEffects.ENRAIZADO, voidTick, 0, false, false, false));
        }
        Active active = new Active(caster, level, center, spec, awakened);
        ACTIVE.add(active);
        send(level, center, new ModPayloads.GojoDomain(caster.getId(), center, awakened, 0, 0));
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), SKILL, awakened));

        List<ServerPlayer> screen = new ArrayList<>();
        if (caster instanceof ServerPlayer player) {
            screen.add(player);
        }
        Function<String, Vec3> where = onde -> caster.isAlive() ? caster.position().add(0, 1, 0) : spot(active);
        SkillSounds.playDomain(caster, level, spec.sons(), "uso", 0, wave, where, screen);
        SkillSounds.playDomain(caster, level, spec.sons(), "onda", wave, white - wave, where, screen);
        SkillSounds.playDomain(caster, level, spec.sons(), "branco", white, tunnel - white, where, screen);
        // The tunnel's sound starts in the task below, once everyone is up in the domain's space: started here (on a
        // timer) it could land a tick before they were taken up, left down in the world where nobody heard it (Stark
        // 2026-12-02: "simplesmente para do nada na hora do tunel").

        Set<LivingEntity> caught = active.caught;
        boolean[] closing = {false};
        Tasks.add(raw -> {
            if (active.handed) {
                return true;
            }
            if (active.paused) {
                // The duel has the clock: everyone stays up on the floor, and those caught stay caught.
                active.offset++;
                if (active.inside) {
                    floor(active);
                    com.starkinhon.battlegroundsmod.power.powers.DomainSpace.wall(level, center, radius, caster);
                }
                if (raw % HOLD_STEP == 0) {
                    for (LivingEntity victim : caught) {
                        if (victim.isAlive() && !victim.isRemoved() && !Stamina.resists(victim) && spec.acerto().paralisar()) {
                            Freeze.hold(victim, HOLD_STEP + 1);
                        }
                    }
                }
                return false;
            }
            int age = raw - active.offset;
            active.age = age;
            // Gojo left his own domain (a teleport, a pearl, a command): it can't stand without him, it shatters.
            boolean gone = !caster.isAlive() || caster.isRemoved() || caster.level() != level || left(active);
            // The target died (the ink plays first), or everyone caught is dead.
            boolean done = active.killedAt >= 0 && age >= active.killedAt + KILL_CLOSE_DELAY;
            if ((gone || done || active.cancelled) && !closing[0] && age < close) {
                // It shatters now: what it still had going (the tunnel's and the void's sounds, its effects) stops with it.
                closing[0] = true;
                com.starkinhon.battlegroundsmod.combat.SkillStop.stop(caster);
                com.starkinhon.battlegroundsmod.combat.SkillStop.stopDomain(caster);
                send(level, center, new ModPayloads.GojoDomain(caster.getId(), center, awakened, 1, 0));
                SkillSounds.playDomain(caster, level, spec.sons(), "quebra", 0, spec.closeTicks(), onde -> spot(active), screen);
                // Everyone inside is back in the world when it shatters.
                Tasks.later(spec.shatterDelay(), () -> {
                    comeBack(active);
                    brainDamage(active);
                    ACTIVE.remove(active);
                });
                return true;
            }
            if (age >= wave && age < white) {
                // The shockwave stops everything in flight it has reached, until the white swallows it.
                Destructible.holdAround(level, center, spec.waveRadius(age), white - age + 3, caster);
            }
            if (age >= white && age < close) {
                // The white light swallows what was stopped (and anything else inside), without its impact; after that
                // nothing but Gojo's own attacks lasts inside.
                Destructible.eraseAlong(level, center, center, age == white ? radius : spec.whiteRadius(age), caster);
            }
            if (age == tunnel) {
                faceOff(active);
                SkillSounds.playDomain(caster, level, spec.sons(), "tunel", 0, voidTick - tunnel, where, screen);
            }
            if (active.inside) {
                if (age >= close + spec.shatterDelay()) {
                    comeBack(active);
                    brainDamage(active);
                } else {
                    floor(active);
                    if (age < close) {
                        // The black ball in the world is solid from outside: nobody walks in (Stark 2026-11-23).
                        com.starkinhon.battlegroundsmod.power.powers.DomainSpace.wall(level, center, radius, caster);
                    }
                }
            }
            if (age == voidTick) {
                SkillSounds.playDomain(caster, level, spec.sons(), "vazio", 0, close - voidTick, where, screen);
            }
            if (age == close) {
                closing[0] = true;
                SkillSounds.playDomain(caster, level, spec.sons(), "quebra", 0, spec.closeTicks(), onde -> spot(active), screen);
            }
            if (age < release) {
                // Everyone within the domain's reach is paralyzed from the press, not only once the white reaches them.
                double reach = radius;
                DominioSpec.Acerto acerto = spec.acerto();
                for (LivingEntity victim : Combat.inRadius(level, center, reach, caster)) {
                    if (spared(victim) || com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.exempt(caster, victim)) {
                        if (active.free.add(victim) && active.inside) {
                            takeInside(active, victim);
                        }
                        continue;
                    }
                    if (!caught.add(victim)) {
                        continue;
                    }
                    if (victim.hasData(ModAttachments.POWER)) {
                        // Swallowed by the white: whatever they were doing is cut off.
                        PowerLogic.interrupt(victim);
                    }
                    // A boss or bot tries to get out like a player would, on a budget in place of stamina.
                    com.starkinhon.battlegroundsmod.power.powers.DomainEscape.caught(victim, active, center, radius, () -> ACTIVE.contains(active));
                    if (Stamina.resists(victim)) {
                        // A player with stamina left holds off the information for a while (drained below).
                        if (victim instanceof ServerPlayer resisting) {
                            resisting.displayClientMessage(Component.translatable("message.soulsbattlegrounds.domain_resist")
                                    .withStyle(st -> st.withColor(0x8FE6FF)), true);
                        }
                    } else if (acerto.paralisar()) {
                        Freeze.holdLoose(victim, Math.min(HOLD_STEP + 1, release - age), spot -> within(active, spot));
                    }
                    if (active.inside) {
                        // Walked into the black ball later: taken inside too.
                        takeInside(active, victim);
                    }
                }
                if (!active.inside) {
                    // Still in the world (before the tunnel takes everyone up, or after they are back): whoever walked
                    // out of the domain's reach while resisting with stamina is free of it. Not drained, not held, not
                    // taken up into the inside later (Stark 2026-11-20: it pulled them back from outside).
                    caught.removeIf(victim -> escaped(active, victim));
                    // A bot Gojo (boss, bot) whose domain caught nobody, or whose last one got away, closes it: the
                    // dome shatters (its own fade) instead of standing empty in the world (Stark 2026-11-23). Only the
                    // bot: a player's domain stays as it was. Not in a duel (Sukuna is free, not caught, there).
                    if (!(caster instanceof Player) && age < tunnel && caught.isEmpty() && !active.cancelled
                            && com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.foe(caster) == null) {
                        cancel(caster);
                    }
                }
                for (LivingEntity victim : caught) {
                    if (!victim.isAlive() || victim.isRemoved() || victim.level() != level) {
                        continue;
                    }
                    // The infinite information drains a caught player's stamina; while some is left they resist: slowed,
                    // still able to punch (no techniques, see blocks), not paralyzed. At zero they are exhausted and
                    // paralyzed like everyone without stamina (mobs, bosses, players without a power).
                    boolean resisting = Stamina.resists(victim);
                    if (resisting && age < close) {
                        Stamina.drain(victim, acerto.drain() / 20.0);
                        resisting = Stamina.resists(victim);
                    }
                    if (resisting) {
                        if (age % HOLD_STEP == 0) {
                            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, HOLD_STEP + 1, 2, false, false, false));
                        }
                    } else {
                        if (acerto.paralisar() && (age % HOLD_STEP == 0 || !Freeze.isFrozen(victim))) {
                            // A tick of overlap so they never slip free in between.
                            Freeze.holdLoose(victim, Math.min(HOLD_STEP + 1, release - age), spot -> within(active, spot));
                        }
                        if ((age % HOLD_STEP == 0 || !victim.hasEffect(ModEffects.BRAIN_DAMAGE)) && !active.braindamaged) {
                            brainDamage(victim, HOLD_STEP * 3);
                        }
                    }
                    if (age >= voidTick && age < close && acerto.dano() > 0 && acerto.aCadaTicks() > 0
                            && (age - voidTick) % acerto.aCadaTicks() == 0) {
                        Combat.hurt(caster, victim, (float) acerto.dano());
                    }
                }
                if (active.killedAt < 0 && age >= tunnel && !caught.isEmpty() && caught.stream().noneMatch(LivingEntity::isAlive)) {
                    active.killedAt = age;
                }
            }
            if (age >= spec.goneTick()) {
                ACTIVE.remove(active);
                return true;
            }
            return false;
        });
        // A Sukuna whose Santuário opened just before (or who answers within the window) fights Gojo for the domain.
        com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.gojoOpened(caster, level, answered);
        return true;
    }

    // His domain is open and V still closes it (the HUD's "press again", PressAgain).
    public static boolean closable(LivingEntity caster) {
        for (Active active : ACTIVE) {
            if (active.caster == caster && !active.cancelled && active.age < active.spec.closeTick()) {
                return true;
            }
        }
        return false;
    }

    // V again with the domain open: Gojo closes it himself, it shatters right away (everyone back in the world) and he can
    // move again. Returns true when there was one to close.
    public static boolean cancel(LivingEntity caster) {
        for (Active active : ACTIVE) {
            if (active.caster == caster && !active.cancelled && active.age < active.spec.closeTick()) {
                active.cancelled = true;
                if (active.paused) {
                    // Held still by a Duelo de Expansões: it runs again, to shatter.
                    active.paused = false;
                    send(active.level, active.center, new ModPayloads.GojoDomain(caster.getId(), active.center, active.awakened, 5, 0));
                }
                caster.getData(ModAttachments.POWER).busyTicks = 0;
                Freeze.free(caster);
                caster.removeEffect(ModEffects.ENRAIZADO);
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), "", false));
                return true;
            }
        }
        return false;
    }

    // DomainSpace.quebra: the ones who is caught in close now.
    public static boolean quebra(LivingEntity who) {
        boolean any = false;
        for (Active active : java.util.List.copyOf(ACTIVE)) {
            if (active.caster == who || active.caught.contains(who) || active.back.containsKey(who)) {
                any |= cancel(active.caster);
            }
        }
        return any;
    }

    public static boolean caught(LivingEntity who) {
        for (Active active : ACTIVE) {
            if (active.caster == who || active.caught.contains(who) || active.back.containsKey(who)) {
                return true;
            }
        }
        return false;
    }

    // ---- the Duelo de Expansões (duel/DomainDuel) ----

    private static Active of(LivingEntity caster) {
        for (Active active : ACTIVE) {
            if (active.caster == caster && !active.cancelled) {
                return active;
            }
        }
        return null;
    }

    // The Gojo whose domain opened at most window ticks ago with other inside its reach (a Sukuna who can still answer
    // with his own), or null.
    public static LivingEntity openedNear(LivingEntity other, int window) {
        for (Active active : ACTIVE) {
            // The answer window runs the whole time the domain is still out in the world, up to when the tunnel takes
            // everyone (the same 10 s a player has to run out of it): 2 s from the press was too short to answer a boss
            // Gojo's domain at all (playtest 2026-11-25, Stark: "nao ta dando pra duelar expansao com o gojo").
            boolean answerable = active.age <= window || active.age < active.spec.tunnelTick();
            if (active.caster != other && !active.cancelled && !active.handed && !active.paused && !active.inside && answerable
                    && active.caster.isAlive() && active.level == other.level()
                    && other.position().distanceTo(active.center) <= active.spec.radius()) {
                return active.caster;
            }
        }
        return null;
    }

    public static boolean open(LivingEntity caster) {
        Active active = of(caster);
        return active != null && active.age < active.spec.closeTick();
    }

    public static int age(LivingEntity caster) {
        Active active = of(caster);
        return active == null ? -1 : active.age;
    }

    public static int tunnelTick(LivingEntity caster) {
        Active active = of(caster);
        return active == null ? -1 : active.spec.tunnelTick();
    }

    // Holds the domain's clock still (on) or lets it run again (off), here and on the clients (mode 5). Gojo is held
    // still again through what is left of the tunnel when it runs again.
    public static void pause(LivingEntity caster, boolean on) {
        Active active = of(caster);
        if (active == null || active.paused == on) {
            return;
        }
        active.paused = on;
        send(active.level, active.center, new ModPayloads.GojoDomain(caster.getId(), active.center, active.awakened, 5, on ? 1 : 0));
        int voidTick = active.spec.voidTick();
        if (on) {
            // The duel has the clock now: the tunnel's sound fades out (it would reach its peak, the void opening, in the
            // middle of the minigame) and comes back from where it stopped when the clock runs again (Stark 2026-12-02).
            com.starkinhon.battlegroundsmod.combat.SkillStop.stopDomain(caster);
        } else if (caster.isAlive() && !active.cancelled && active.age >= active.spec.tunnelTick() && active.age < voidTick - RESUME_MIN) {
            List<ServerPlayer> screen = caster instanceof ServerPlayer player ? List.of(player) : List.of();
            SkillSounds.playDomain(caster, active.level, active.spec.sons(), "tunel_retoma", 0, voidTick - active.age,
                    onde -> caster.isAlive() ? caster.position().add(0, 1, 0) : spot(active), screen);
        }
        if (!on && caster.isAlive() && active.age < voidTick && active.spec.dominio().pararUsuario()) {
            int left = voidTick - active.age;
            caster.getData(ModAttachments.POWER).busyTicks = left;
            Freeze.holdLookFree(caster, left);
            caster.addEffect(new MobEffectInstance(ModEffects.ENRAIZADO, left, 0, false, false, false));
        }
    }

    // Moves the domain's clock by ticks (positive: back, negative: ahead), here and on the clients (mode 6).
    private static void shift(Active active, int ticks) {
        if (ticks == 0) {
            return;
        }
        active.offset += ticks;
        active.age -= ticks;
        send(active.level, active.center, new ModPayloads.GojoDomain(active.caster.getId(), active.center, active.awakened, 6, ticks));
    }

    // The tie: straight to the void (the tick before it opens, so it opens as always).
    public static void toVoid(LivingEntity caster) {
        Active active = of(caster);
        if (active != null && active.age < active.spec.voidTick() - 1) {
            shift(active, active.age - (active.spec.voidTick() - 1));
        }
    }

    // Gojo reopens the void in the tie: its clock goes back to after ticks into the void, so it lasts again.
    public static void rewindVoid(LivingEntity caster, int after) {
        Active active = of(caster);
        if (active != null && active.age > active.spec.voidTick() + after) {
            shift(active, active.age - (active.spec.voidTick() + after));
        }
    }

    // Sukuna answered with his own domain: no longer caught (he fights Gojo for it), taken inside free like a player in
    // creative until the duel is decided.
    public static void spare(LivingEntity caster, LivingEntity victim) {
        Active active = of(caster);
        if (active == null) {
            return;
        }
        if (active.caught.remove(victim)) {
            Freeze.freeAll(victim);
            victim.removeEffect(ModEffects.BRAIN_DAMAGE);
            victim.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        }
        active.free.add(victim);
        if (active.inside) {
            takeInside(active, victim);
        }
    }

    // Everyone in the domain but Gojo (caught or free), for whoever takes it over.
    public static List<LivingEntity> everyone(LivingEntity caster) {
        Active active = of(caster);
        List<LivingEntity> out = new ArrayList<>();
        if (active != null) {
            out.addAll(active.caught);
            out.addAll(active.free);
        }
        return out;
    }

    // Who was taken up into the domain and where each one was in the world, and the players allowed to fly for it: handed
    // over to the Santuário that takes the domain over (ShrineDomain.startWon), so nobody comes down in between.
    public record Handover(Map<LivingEntity, Vec3> back, Set<ServerPlayer> granted) {
    }

    // How long the clients keep drawing the tunnel after it is taken over: until the Santuário's dark covers the screen.
    private static final int HANDOVER_DROP = 8;
    // The tunnel's sound only comes back after a duel when at least this much of the tunnel is left (a tie goes straight
    // to the void).
    private static final int RESUME_MIN = 10;

    // Sukuna won the Duelo de Expansões (Stark, 2026-11-09): the tunnel is taken over by the red, it never shatters and
    // nobody goes back to the world in between. Gojo's domain is gone right here (no sounds, no holds, no Brain Damage
    // after it), his technique burns out, and everyone stays up where they are for the Santuário to take; the clients drop
    // the tunnel once the Santuário's dark is over the screen (mode 7). Returns who was inside and where they came from.
    public static Handover handOver(LivingEntity caster) {
        Active active = of(caster);
        if (active == null) {
            return new Handover(Map.of(), Set.of());
        }
        active.cancelled = true;
        active.handed = true;
        active.paused = false;
        active.braindamaged = true;
        Handover out = new Handover(new LinkedHashMap<>(active.back), new HashSet<>(active.granted));
        for (LivingEntity entity : active.back.keySet()) {
            if (entity instanceof ServerPlayer player) {
                player.getPersistentData().remove(BACK_TAG);
            }
        }
        active.back.clear();
        active.granted.clear();
        active.inside = false;
        for (LivingEntity victim : active.caught) {
            victim.removeEffect(ModEffects.BRAIN_DAMAGE);
            victim.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        }
        caster.getData(ModAttachments.POWER).busyTicks = 0;
        Freeze.free(caster);
        caster.removeEffect(ModEffects.ENRAIZADO);
        com.starkinhon.battlegroundsmod.combat.SkillStop.stop(caster);
        com.starkinhon.battlegroundsmod.combat.SkillStop.stopDomain(caster);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), "", false));
        burnout(active);
        ACTIVE.remove(active);
        ServerLevel level = active.level;
        Vec3 center = active.center;
        boolean awakened = active.awakened;
        int id = caster.getId();
        Tasks.later(HANDOVER_DROP, () -> send(level, center, new ModPayloads.GojoDomain(id, center, awakened, 7, 0)));
        return out;
    }

    public static int shatterDelay(LivingEntity caster) {
        Active active = of(caster);
        return active == null ? 0 : active.spec.shatterDelay();
    }

    // Gojo won the duel: the one who fought him is caught like everyone (paralyzed, the information, the sure hit).
    public static void seize(LivingEntity caster, LivingEntity victim) {
        Active active = of(caster);
        if (active == null || !victim.isAlive()) {
            return;
        }
        active.free.remove(victim);
        if (active.caught.add(victim)) {
            if (victim.hasData(ModAttachments.POWER)) {
                PowerLogic.interrupt(victim);
            }
            if (!Stamina.resists(victim) && active.spec.acerto().paralisar()) {
                Freeze.holdLoose(victim, HOLD_STEP + 1, spot -> within(active, spot));
            }
        }
    }

    // Players in creative are never caught, but go in with Gojo: they see the sign, the domain opening, the tunnel and
    // the void, and are taken inside like everyone, free like Gojo: no paralysis, no slowness, no stamina drain, no
    // Brain Damage, no damage, skills still theirs (DomainScene spares their screen too). Miwa inside her Simple Domain is
    // spared the same way: the domain's sure hit has no hold on her. Toji too (Stark 2026-11-22: he stood there paralyzed):
    // no cursed energy, nothing for the sure hit to grab; he walks in free and breaks it with the Lança.
    private static boolean spared(LivingEntity entity) {
        return (entity instanceof Player player && player.isCreative())
                || entity instanceof com.starkinhon.battlegroundsmod.boss.TojiEntity
                || com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon.inSimpleDomain(entity)
                // the introduction's Itadori stands on Gojo's side (Stark 2026-11-19): only Sukuna is caught
                || entity instanceof net.minecraft.server.level.ServerPlayer sp && com.starkinhon.battlegroundsmod.intro.Intro.active(sp);
    }

    // Gojo is no longer in his domain: out of the inside once everyone is up there, or away from where it opened.
    private static boolean left(Active active) {
        LivingEntity caster = active.caster;
        double slack = active.spec.radius() + LEAVE_SLACK;
        if (active.inside) {
            Vec3 pos = caster.position();
            double dx = pos.x - active.center.x;
            double dz = pos.z - active.center.z;
            // Jumping or flying up there is fine; the world itself is far below the floor.
            return dx * dx + dz * dz > slack * slack || pos.y < active.arena.y - LEAVE_SLACK || pos.y > active.arena.y + LEAVE_UP;
        }
        return caster.position().distanceToSqr(active.center) > slack * slack;
    }

    // a and b are not in the same space: one is up inside a domain, the other is not (or in another one). Nobody
    // teleports into or out of a domain.
    public static boolean apart(LivingEntity a, LivingEntity b) {
        return insideOf(a) != insideOf(b);
    }

    // Up in the space of a domain of Gojo's (his own or someone else's).
    public static boolean insideAny(LivingEntity entity) {
        return insideOf(entity) != null;
    }

    // The height of the floor when entity is up in the space of a domain of Gojo's, NaN otherwise. There are no blocks
    // up there, so the bosses can't find a path on it: they walk it straight (SoulBossAI.approach) and anywhere at
    // this height counts as ground for their blinks.
    public static double floorY(LivingEntity entity) {
        Active active = insideOf(entity);
        return active != null ? active.arena.y : Double.NaN;
    }

    // A blink of entity's to spot stays in the domain it is up in (always true outside one). Gojo going past the edge
    // would shatter his own domain (see left), so his blinks never land out there.
    public static boolean keepsInside(LivingEntity entity, Vec3 spot) {
        Active active = insideOf(entity);
        if (active == null) {
            return true;
        }
        double dx = spot.x - active.center.x;
        double dz = spot.z - active.center.z;
        double r = active.spec.radius();
        return dx * dx + dz * dz <= r * r;
    }

    private static Active insideOf(LivingEntity entity) {
        for (Active active : ACTIVE) {
            if (active.inside && active.back.containsKey(entity)) {
                return active;
            }
        }
        return null;
    }

    // Infinity: nothing touches Gojo while he makes the sign and the white closes. And nobody but Gojo hurts those caught.
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity hurt = event.getEntity();
        for (Active active : ACTIVE) {
            if (active.caster == hurt && active.age < active.spec.tunnelTick()) {
                event.setCanceled(true);
                return;
            }
            if (active.caster != hurt && active.caught.contains(hurt) && active.age < active.spec.closeTick()
                    && event.getSource().getEntity() != active.caster) {
                event.setCanceled(true);
                return;
            }
        }
    }

    // Caught in a domain someone other than by opened, still going (held in place by it): no grab of by's takes them
    // (combat/Capture.canGrab).
    public static boolean heldByOther(LivingEntity entity, LivingEntity by) {
        for (Active active : ACTIVE) {
            if (active.caster != by && active.caster != entity && active.caught.contains(entity) && !active.free.contains(entity)) {
                return true;
            }
        }
        return false;
    }

    // Caught in someone else's domain: no skills, no boss moves, nothing of their own until it shatters.
    public static boolean blocks(LivingEntity entity) {
        if (ACTIVE.isEmpty()) {
            return false;
        }
        for (Active active : ACTIVE) {
            if (active.caster != entity && active.caught.contains(entity) && active.age < active.spec.closeTick()) {
                return true;
            }
        }
        return false;
    }

    // The tunnel starts: Gojo stands straight where he is and his target is put TARGET_GAP blocks in front of him, the two
    // face to face in a straight line, held so. The clients hear of it a few ticks later, once the target's new place
    // has reached them.
    private static void faceOff(Active active) {
        LivingEntity caster = active.caster;
        // Into the space of its own, everyone where they were relative to each other.
        active.inside = true;
        if (caster.isAlive()) {
            takeInside(active, caster);
        }
        for (LivingEntity victim : active.caught) {
            if (victim.isAlive() && !victim.isRemoved() && victim.level() == active.level) {
                takeInside(active, victim);
            }
        }
        for (LivingEntity watcher : active.free) {
            if (watcher.isAlive() && !watcher.isRemoved() && watcher.level() == active.level) {
                takeInside(active, watcher);
            }
        }
        LivingEntity target = null;
        // In a Duelo de Expansões the target is always Sukuna (taken inside free, see DomainDuel.exempt).
        LivingEntity foe = com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.foe(caster);
        if (foe != null && foe.isAlive() && active.back.containsKey(foe)) {
            target = foe;
        }
        if (target == null && caster instanceof Mob mob && mob.getTarget() != null && active.caught.contains(mob.getTarget()) && mob.getTarget().isAlive()) {
            target = mob.getTarget();
        }
        if (target == null) {
            double best = Double.MAX_VALUE;
            for (LivingEntity victim : active.caught) {
                double d = victim.distanceToSqr(caster);
                if (victim.isAlive() && d < best) {
                    best = d;
                    target = victim;
                }
            }
        }
        active.target = target;
        if (target != null && caster.isAlive()) {
            Vec3 to = target.position().subtract(caster.position());
            Vec3 dir = to.horizontalDistanceSqr() > 1.0E-4 ? new Vec3(to.x, 0, to.z).normalize() : Vec3.directionFromRotation(0, caster.getYRot());
            float yaw = (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90;
            Freeze.face(caster, yaw, 0);
            Vec3 spot = caster.position().add(dir.scale(TARGET_GAP));
            Freeze.place(target, new Vec3(spot.x, active.arena.y, spot.z), Mth.wrapDegrees(yaw + 180), 0);
        }
        int targetId = target != null ? target.getId() : -1;
        Tasks.later(PLACE_SYNC_TICKS, () -> {
            if (ACTIVE.contains(active)) {
                send(active.level, active.center, new ModPayloads.GojoDomain(caster.getId(), active.center, active.awakened, 3, targetId));
            }
        });
    }

    // Takes someone up into the inside: straight above where they stand, onto its floor.
    private static void takeInside(Active active, LivingEntity entity) {
        if (active.back.containsKey(entity)) {
            return;
        }
        Vec3 from = entity.position();
        active.back.put(entity, from);
        if (entity instanceof ServerPlayer player) {
            CompoundTag tag = new CompoundTag();
            tag.putDouble("x", from.x);
            tag.putDouble("y", from.y);
            tag.putDouble("z", from.z);
            player.getPersistentData().put(BACK_TAG, tag);
            if (!player.getAbilities().mayfly) {
                // Standing on nothing for the server: allowed to fly so it never kicks them, kept on the floor below.
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
                active.granted.add(player);
            }
        }
        put(entity, new Vec3(from.x, active.arena.y, from.z));
    }

    // A caught victim who is out of the domain's reach in the world (or in another dimension) and still resisting with
    // stamina: they got away. Those paralyzed never get this far (Freeze.holdLoose keeps them within).
    private static boolean escaped(Active active, LivingEntity victim) {
        if (!victim.isAlive() || victim.isRemoved() || !Stamina.resists(victim)) {
            return false;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.foe(active.caster) == victim) {
            return false;
        }
        boolean out = victim.level() != active.level
                || Combat.center(victim).distanceToSqr(active.center) > (active.spec.radius() + ESCAPE_SLACK) * (active.spec.radius() + ESCAPE_SLACK);
        if (out) {
            victim.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            if (victim instanceof ServerPlayer player) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.domain_escaped")
                        .withStyle(st -> st.withColor(0x8FE6FF)), true);
            }
        }
        return out;
    }

    // spot, put back within the barrier when past it (where a hit can throw someone paralyzed, Freeze.holdLoose).
    private static Vec3 within(Active active, Vec3 spot) {
        double dx = spot.x - active.center.x;
        double dz = spot.z - active.center.z;
        double r = Math.sqrt(dx * dx + dz * dz);
        double max = active.spec.radius() - 1.5;
        if (r <= max) {
            return spot;
        }
        return new Vec3(active.center.x + dx * max / r, spot.y, active.center.z + dz * max / r);
    }

    // The floor of the inside holds up everyone in it (no blocks there). Players move themselves (their client keeps
    // them on it, DomainScene.floor); here they never take fall damage and never fly, and fall back up if they sink.
    private static void floor(Active active) {
        double y = active.arena.y;
        for (LivingEntity entity : active.back.keySet()) {
            if (!entity.isAlive() || entity.isRemoved() || entity.level() != active.level) {
                continue;
            }
            entity.resetFallDistance();
            if (entity != active.caster) {
                // Nobody but Gojo leaves through the barrier (he can: his domain shatters without him).
                Vec3 inside = within(active, entity.position());
                if (inside.distanceToSqr(entity.position()) > 0.25) {
                    if (entity instanceof ServerPlayer player) {
                        put(player, inside);
                    } else {
                        entity.setPos(inside.x, entity.getY(), inside.z);
                    }
                }
            }
            boolean held = entity != active.caster && active.caught.contains(entity) && !active.free.contains(entity);
            if (held && Freeze.heldLoose(entity) && entity.hurtTime <= 0 && entity.getY() > y + 0.05) {
                // Paralyzed up in the air: a hit threw them up just as their hold was renewed, or they were flying when
                // the stamina ran out. The hold kept them there for good, stuck up in the sky (Stark 2026-11-26: "alguém
                // vai parar no teto"). They fall back onto the floor, a step a tick. Only under the domain's own hold: a
                // move of Gojo's carrying them through the air (Azul) keeps them where it takes them.
                put(entity, new Vec3(entity.getX(), Math.max(y, entity.getY() - DROP_STEP), entity.getZ()));
            }
            if (entity instanceof ServerPlayer player) {
                // Nobody caught flies in here (the Voo of Dragon Ball gives them a flight of its own, not one granted
                // here): they stay on the floor like everyone the domain holds.
                if (player.getAbilities().flying && (active.granted.contains(player) || held)) {
                    player.getAbilities().flying = false;
                    player.onUpdateAbilities();
                }
                if (player.getY() < y - FLOOR_SLACK) {
                    put(player, new Vec3(player.getX(), y, player.getZ()));
                }
                continue;
            }
            if (Freeze.isFrozen(entity)) {
                continue;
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

    // It shattered: everyone taken inside is put back where they were in the world.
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
                entity.resetFallDistance();
                put(entity, entry.getValue());
            }
        }
        active.back.clear();
        active.granted.clear();
    }

    // The domain is over: everyone it paralyzed keeps Brain Damage a while more (acerto.danoCerebralDepoisTicks), held
    // still where they stand; whoever was still resisting with stamina walks out free. Gojo's technique burns out.
    private static void brainDamage(Active active) {
        if (active.braindamaged) {
            return;
        }
        active.braindamaged = true;
        int after = active.spec.acerto().brainDamageAfter();
        for (LivingEntity victim : active.caught) {
            if (victim == active.caster || !victim.isAlive() || victim.isRemoved() || victim.level() != active.level) {
                continue;
            }
            victim.removeEffect(ModEffects.BRAIN_DAMAGE);
            if (Stamina.resists(victim) || after <= 0) {
                continue;
            }
            brainDamage(victim, after);
            Freeze.hold(victim, after);
        }
        burnout(active);
    }

    // Like in the anime, after a Domain the caster's technique is burnt out: for acerto.queimarTecnicaTicks no techniques
    // (all of them sealed, the boss's too), only punches. Missing the Domain is a big risk.
    private static void burnout(Active active) {
        LivingEntity caster = active.caster;
        int ticks = active.spec.acerto().burnout();
        if (ticks <= 0 || !caster.isAlive() || caster.isRemoved() || !caster.hasData(ModAttachments.POWER)) {
            return;
        }
        PowerLogic.seal(caster, ticks);
        if (caster instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.technique_burnout", ticks / 20)
                    .withStyle(st -> st.withColor(0xFF5555)), true);
        }
    }

    // Gives Brain Damage for ticks, and tells those who see them, so the letters and numbers rush into their head as long
    // as it lasts (DomainScene.brainGlyphs).
    public static void brainDamage(LivingEntity victim, int ticks) {
        victim.addEffect(new MobEffectInstance(ModEffects.BRAIN_DAMAGE, ticks, 0, false, false, true));
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(victim, new ModPayloads.GojoDomain(victim.getId(), victim.position(), false, 4, ticks));
    }

    // Moves someone, held still or not, keeping how they look.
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

    // A player who logs in still up in a domain's inside (the server stopped while it was open) is put back where they
    // were, and can no longer fly unless they could before.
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

    // Someone dies inside an open domain (the tunnel or the void): everyone inside sees the red and white ink.
    public static void onDeath(LivingDeathEvent event) {
        if (event.isCanceled() || ACTIVE.isEmpty()) {
            return;
        }
        LivingEntity dead = event.getEntity();
        for (Active active : List.copyOf(ACTIVE)) {
            if (dead.level() != active.level || dead == active.caster || active.age < active.spec.tunnelTick()
                    || active.age >= active.spec.closeTick() || !near(active, dead.position(), active.spec.radius() + 1)) {
                continue;
            }
            if (dead == active.target && active.killedAt < 0) {
                active.killedAt = active.age;
            }
            ModPayloads.GojoDomain payload = new ModPayloads.GojoDomain(active.caster.getId(), active.center, active.awakened, 2, dead.getId());
            for (ServerPlayer player : active.level.players()) {
                if (near(active, player.position(), active.spec.radius() + 4) || player == active.caster) {
                    PacketDistributor.sendToPlayer(player, payload);
                }
            }
            return;
        }
    }

    // Where the domain's sounds play when they are not on Gojo: up in its space while everyone is in there (the shatter
    // plays before they come back down), its center in the world otherwise.
    private static Vec3 spot(Active active) {
        return (active.inside ? active.arena : active.center).add(0, 1, 0);
    }

    // pos is within range of the domain, out in the world or inside.
    private static boolean near(Active active, Vec3 pos, double range) {
        return pos.distanceTo(active.center) <= range || pos.distanceTo(active.arena) <= range;
    }

    // The server stopped: anyone still inside is put back on their next login (onLogin).
    public static void clear() {
        ACTIVE.clear();
    }

    // The arenas are taking entity somewhere else (the next fight of a Dungeon, home) or the fight it was in is over: it is
    // out of every domain of Gojo's it is caught in or up in, for good, so the domain's end (comeBack) never puts it back
    // where it was taken in from, in an arena it has already left (the same as ShrineDomain.release; Stark 2026-11-20).
    // putBack: put it down now where it was taken in from; false when the caller moves it anyway. If entity opened one,
    // that one shatters (everyone else comes back as usual). True when entity was in one.
    public static boolean release(LivingEntity entity, boolean putBack) {
        boolean any = cancel(entity);
        for (Active active : ACTIVE) {
            if (active.handed) {
                continue;
            }
            boolean caught = active.caught.remove(entity) | active.free.remove(entity);
            Vec3 from = active.back.remove(entity);
            if (from == null && !caught) {
                continue;
            }
            any = true;
            if (entity != active.caster) {
                // the paralysis of this domain lets go (holds of other moves stay)
                Tasks.as(active.caster, () -> Freeze.free(entity));
            }
            if (entity instanceof ServerPlayer player) {
                player.getPersistentData().remove(BACK_TAG);
                if (active.granted.remove(player)) {
                    player.getAbilities().mayfly = player.isCreative() || player.isSpectator();
                    player.getAbilities().flying = false;
                    player.onUpdateAbilities();
                }
                if (player != active.caster) {
                    // its screen drops the domain without the shatter (as when Sukuna takes it over), the others' goes on
                    PacketDistributor.sendToPlayer(player, new ModPayloads.GojoDomain(active.caster.getId(), active.center, active.awakened, 7, 0));
                }
            }
            if (from != null && putBack && entity.isAlive() && !entity.isRemoved() && entity.level() == active.level) {
                entity.resetFallDistance();
                put(entity, from);
            }
        }
        return any;
    }

    // Aborts any active domain involving entity (e.g. Dungeon stage reset) without teleporting back to old coordinates.
    public static void abortFor(LivingEntity entity) {
        if (ACTIVE.isEmpty() || entity == null) {
            return;
        }
        for (Active active : List.copyOf(ACTIVE)) {
            if (active.caster == entity || active.target == entity || active.caught.contains(entity) || active.back.containsKey(entity)) {
                active.inside = false;
                for (LivingEntity e : active.back.keySet()) {
                    if (e instanceof ServerPlayer p) {
                        p.getPersistentData().remove(BACK_TAG);
                        if (active.granted.contains(p)) {
                            p.getAbilities().mayfly = p.isCreative() || p.isSpectator();
                            p.getAbilities().flying = false;
                            p.onUpdateAbilities();
                        }
                    }
                }
                active.back.clear();
                active.granted.clear();
                send(active.level, active.center, new ModPayloads.GojoDomain(active.caster.getId(), active.center, active.awakened, 3, -1));
                com.starkinhon.battlegroundsmod.combat.SkillStop.stopDomain(active.caster);
                ACTIVE.remove(active);
            }
        }
    }

    private static void send(ServerLevel level, Vec3 center, ModPayloads.GojoDomain payload) {
        Vec3 arena = DominioSpec.arena(level, center);
        for (ServerPlayer player : level.players()) {
            if (player.position().distanceToSqr(center) <= VIEW_DISTANCE * VIEW_DISTANCE
                    || player.position().distanceToSqr(arena) <= VIEW_DISTANCE * VIEW_DISTANCE) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }
}
