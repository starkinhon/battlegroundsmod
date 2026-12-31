// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.jj;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModEffects;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stamina;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.DomainEscape;
import com.starkinhon.battlegroundsmod.power.powers.DomainSpace;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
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
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// Itadori's Shift+V: Expansão de Domínio, a boxing ring (Stark 2026-12-31, preview forja/itadori-ringue, look and rules
// approved): whoever is caught can only punch, he keeps every move and is stronger.
// - the sign: both hands mirrored in front of his chin (SIGN ticks), then a black dome closes round him out to the raio
//   of 45 (WAVE ticks): everyone it reaches is caught, their move cut off, held.
// - the escape is the Santuário's, to the tick (Stark: "pra ele n ter vantagem"): those resisting with stamina run free
//   while it waits (Gojo's window and drain, DominioSpec), past the raio they got away, at zero they are held; the bots
//   and bosses run the same way (DomainEscape). Unlike the Santuário, those resisting are slowed like in Gojo's, and the
//   drain starts the moment the dome reaches them, not only once it closed (Stark 2026-12-03: "n deixa lenta").
// - then everyone goes into its own space above the world (DominioSpec.arena), where the ring is put together
//   (client/fx/ItadoriDomainScene, client/fx/ult/RingueCena): the posts, the ropes, the lamps, the bell, and the gloves that shut
//   on their hands. FREE_TICKS (30 s) from the moment everyone moves.
// - those caught: only the base fighting. They run, guard and dodge; no skills, no teleport, no flight, no bows, and what is
//   in their hand hits like a fist. Gojo and Sukuna keep only their own expansion, to answer his.
// - him: every plain punch lands twice (the echo of the Punho Divergente, without its mode), deals DEALT, takes TAKEN, and he
//   is a little bigger. His Black Flash knocks down: a count to 3 on the canvas, then 5 s without falling again.
// - nobody leaves: the ropes give in and throw them back, him too.
// - Duelo de Expansões: his is far weaker. If Gojo or Sukuna opens theirs on him (or he opens his on them) his breaks
//   at once and he is left held for theirs (giveWay, called from InfiniteVoid.use and ShrineDomain.use). With the three
//   at once his goes first and the duel between Gojo and Sukuna goes on as always.
// - when it closes everyone is put back where they were in the world, and his technique is burnt out.
public final class ItadoriDomain {
    public static final double RADIUS = 45;
    public static final int SIGN = 18;
    // The dome closes slower (Stark 2026-11-28: time to run out of it).
    public static final int WAVE = 40;
    // From the open, the ring coming together (the preview's times): the middle lamp, the posts, the ropes, the four lamps,
    // the bell, the gloves; at PLAY everyone moves.
    public static final int LAMP = 6, ROPES = 26, BELL = 47, GLOVES = 52;
    public static final int PLAY = 56;
    private static final int[] POSTS = {15, 18, 21, 24}, LIGHTS = {35, 37, 40, 42};
    public static final int FREE_TICKS = 600;
    public static final int CLOSE_TICKS = 24;
    // Half the ring, from the middle to the ropes, and how far they can give in.
    public static final double HALF = 14;
    public static final double GIVE = 2.7;
    // Under the scoreboard: no one's head goes above it.
    public static final double CEILING = 10.4;
    private static final float DEALT = 1.25f, TAKEN = 0.8f;
    private static final net.minecraft.resources.ResourceLocation BIGGER = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
            com.starkinhon.battlegroundsmod.BattlegroundsMod.MODID, "itadori_ringue");
    // How often his fists are lit again (their look lasts 11 s).
    private static final int LIT_EVERY = 190;
    // The knockdown, from the fall: the body lands, the count, he is let up; and how long until he can fall again.
    private static final int DOWN_LANDS = 8, DOWN_UP = 51, DOWN_FREE = 60, DOWN_AGAIN = 100;
    private static final int[] COUNT = {17, 29, 42};
    // Those resisting with stamina are slowed (Gojo's Slowness III), refreshed every HOLD_STEP.
    private static final int SLOW_AMP = 2;
    private static final double ESCAPE_SLACK = 1.0;
    private static final int MIN_OPEN = com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.WINDOW + 4;
    private static final int BURNOUT_TICKS = 200;
    private static final int BROKEN_HOLD = 30;
    private static final double VIEW_DISTANCE = 192;
    private static final int HOLD_STEP = 10;
    private static final double FLOOR_SLACK = 1.5;
    private static final String BACK_TAG = "soulsbattlegrounds_itadori_domain_back";
    public static final String SKILL = "jj.dominio";
    // Payload modes (Jj2Net.ITA_DOMAIN, dir.y).
    public static final int M_SIGN = 0, M_OPEN = 1, M_CLOSE = 2, M_GONE = 3, M_BREAK = 4, M_FAIL = 5, M_COUNT = 6;
    // M_COUNT, about someone (a = their id): 0 fell, 1 to 3 the count, 4 up; the gloves come (GLOVES_LEAD ticks before they
    // shut); held in his Black Flash, let go of.
    public static final int N_GLOVES = 10, N_HELD = 11, N_LOOSE = 12, GLOVES_LEAD = 4;

    private static int escapeTicks() {
        return Math.max(MIN_OPEN, DominioSpec.get(false).tunnelTick()) - SIGN - WAVE;
    }

    private static double escapeDrain() {
        return DominioSpec.get(false).acerto().drain();
    }

    private static final class Active {
        final LivingEntity caster;
        final ServerLevel level;
        final Vec3 center;
        final Vec3 arena;
        final float yaw;
        final Set<LivingEntity> caught = new HashSet<>();
        final Set<LivingEntity> free = new HashSet<>();
        final Map<LivingEntity, Vec3> back = new LinkedHashMap<>();
        final Set<ServerPlayer> granted = new HashSet<>();
        final Map<LivingEntity, Runnable> holds = new HashMap<>();
        // How deep each one is in the ropes, and since when they were last thrown back.
        final Map<LivingEntity, Rope> ropes = new HashMap<>();
        final Map<LivingEntity, Down> downs = new HashMap<>();
        boolean decided;
        boolean inside;
        boolean cancelled;
        boolean closing;
        int age;
        int waited = -1;
        int openAt = -1;
        int closeAt = -1;
        int deadAt = -1;
        // The sign rumbling (MoveSound.held).
        int voice;

        Active(LivingEntity caster, ServerLevel level, Vec3 center) {
            this.caster = caster;
            this.level = level;
            this.center = center;
            this.arena = DominioSpec.arena(level, center);
            this.yaw = caster.getYRot();
        }

        // Ticks since everyone could move inside, -1 before.
        int play() {
            return openAt < 0 ? -1 : age - openAt - PLAY;
        }
    }

    private static final class Rope {
        double depth;
        int heard = -100, back = -100;
    }

    // Someone his Black Flash threw: since when, when they fell (-1 still flying) and until when they can't fall again.
    private static final class Down {
        final int since;
        int fell = -1;

        Down(int since) {
            this.since = since;
        }
    }

    private static final List<Active> ACTIVE = new ArrayList<>();

    private ItadoriDomain() {
    }

    public static double waveRadius(double age) {
        double k = Mth.clamp((age - SIGN) / (double) WAVE, 0, 1);
        // eased in and out: it slows down near its edge, so those near it can still get out
        return RADIUS * (0.5 - 0.5 * Math.cos(Math.PI * k));
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        for (Active a : ACTIVE) {
            if (a.caster == caster) {
                return false;
            }
        }
        if (underStronger(caster)) {
            // Opened on Gojo's or Sukuna's (in it, or caught by it): his breaks in his hands.
            SubNet.send(level, Jj2Net.ITA_DOMAIN, caster.getId(), caster.position(), new Vec3(caster.getYRot(), M_FAIL, 0), 0, 0, 0);
            Stun.apply(caster, BROKEN_HOLD);
            MoveSound.loose(level, caster.position(), ModSounds.ITADORI_DOM_QUEBRA, 0.8f, 1.15f);
            SubCommon.warn(caster, "itadori.dominio_quebra");
            return true;
        }
        Active active = new Active(caster, level, caster.position());
        ACTIVE.add(active);
        int still = SIGN + WAVE;
        caster.getData(ModAttachments.POWER).busyTicks = still;
        holdCasterFor(active, still);
        SubCommon.pose(caster, SKILL);
        send(active, M_SIGN, 0);
        active.voice = MoveSound.held(level, caster.position(), ModSounds.ITADORI_DOM_SINAL, 1);
        run(active);
        return true;
    }

    private static void holdCasterFor(Active active, int ticks) {
        LivingEntity caster = active.caster;
        Freeze.holdLookFree(caster, ticks);
        caster.addEffect(new MobEffectInstance(ModEffects.ENRAIZADO, ticks, 0, false, false, false));
    }

    // Already in (or caught by) Gojo's void or Sukuna's Santuário, or in their duel.
    private static boolean underStronger(LivingEntity caster) {
        return com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid.insideAny(caster)
                || com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid.blocks(caster)
                || com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineDomain.insideAny(caster)
                || com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpen.open(caster)
                || com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpen.blocks(caster)
                || com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineDomain.blocks(caster)
                || com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineDomain.around(caster)
                || com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.fighting(caster);
    }

    private static void run(Active active) {
        LivingEntity caster = active.caster;
        ServerLevel level = active.level;
        Tasks.add(raw -> {
            if (!ACTIVE.contains(active)) {
                return true;
            }
            int age = raw;
            active.age = age;
            boolean gone = !caster.isAlive() || caster.isRemoved() || caster.level() != level;
            boolean allDead = active.deadAt >= 0 && age >= active.deadAt + 40;
            boolean over = active.openAt >= 0 && age >= active.openAt + PLAY + FREE_TICKS;
            if (!active.closing && (gone || active.cancelled || allDead || over)) {
                close(active);
            }
            if (active.closing) {
                if (age >= active.closeAt + CLOSE_TICKS) {
                    finish(active, true);
                    return true;
                }
                if (active.inside) {
                    floor(active);
                }
                return false;
            }
            if (age < SIGN) {
                keepHeld(active);
                return false;
            }
            if (age < SIGN + WAVE) {
                wave(active, age);
            } else if (!active.decided && !escape(active)) {
                if (caster instanceof Player || active.caught.stream().anyMatch(LivingEntity::isAlive)) {
                    open(active);
                } else {
                    // A bot whose every target ran: no empty ring standing in the world.
                    close(active);
                    return false;
                }
            }
            if (active.decided) {
                inside(active);
            }
            return false;
        });
    }

    // The dome closing: catches everyone it reaches.
    private static void wave(Active active, int age) {
        double front = waveRadius(age + 1);
        Destructible.holdAround(active.level, active.center, front, SIGN + WAVE - age + 4, active.caster);
        for (LivingEntity victim : Combat.inRadius(active.level, active.center, front, active.caster)) {
            catchOne(active, victim);
        }
        for (LivingEntity v : active.caught) {
            if (v.isAlive() && !v.isRemoved() && Stamina.resists(v)) {
                Stamina.drain(v, escapeDrain() / 20.0);
                if (Stamina.resists(v)) {
                    slow(active, v);
                }
            }
        }
        keepHeld(active);
    }

    // Resisting with stamina: slowed while it lasts.
    private static void slow(Active active, LivingEntity v) {
        if (active.age % HOLD_STEP == 0 || !v.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, HOLD_STEP + 1, SLOW_AMP, false, false, false));
        }
    }

    private static void keepHeld(Active active) {
        for (LivingEntity v : active.caught) {
            if (v.isAlive() && !v.isRemoved() && (active.decided || !Stamina.resists(v)) && (active.age % HOLD_STEP == 0 || !Freeze.isFrozen(v))) {
                hold(active, v);
            }
        }
    }

    private static void catchOne(Active active, LivingEntity victim) {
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
        DomainEscape.caught(victim, active, active.center, RADIUS, () -> ACTIVE.contains(active) && !active.closing);
        if (Stamina.resists(victim) && victim instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.itadori.dominio_resiste").withStyle(st -> st.withColor(0x8FB8FF)), true);
        }
        if (active.decided || !Stamina.resists(victim)) {
            hold(active, victim);
        }
        if (active.inside) {
            takeInside(active, victim);
        }
    }

    private static void hold(Active active, LivingEntity victim) {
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

    // The Santuário's escape, the same numbers: true while it still waits on someone resisting with stamina.
    private static boolean escape(Active active) {
        LivingEntity caster = active.caster;
        boolean early = !active.caught.isEmpty() && SIGN + WAVE + Math.max(0, active.waited) < MIN_OPEN;
        if (active.waited < 0) {
            if (!early && active.caught.stream().noneMatch(v -> v.isAlive() && Stamina.resists(v))) {
                return false;
            }
            active.waited = 0;
            // He keeps his sign while it waits.
            int wait = escapeTicks() + 2;
            caster.getData(ModAttachments.POWER).busyTicks = wait;
            holdCasterFor(active, wait);
        }
        if (active.waited >= escapeTicks()) {
            return false;
        }
        active.waited++;
        for (LivingEntity victim : Combat.inRadius(active.level, active.center, RADIUS, caster)) {
            catchOne(active, victim);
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
                v.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                if (v instanceof ServerPlayer player) {
                    player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.domain_escaped").withStyle(st -> st.withColor(0x8FB8FF)), true);
                }
                continue;
            }
            Stamina.drain(v, escapeDrain() / 20.0);
            if (Stamina.resists(v)) {
                waiting = true;
                slow(active, v);
            } else {
                hold(active, v);
            }
        }
        return waiting || early;
    }

    // It opens: everyone into its space, the ring comes together.
    private static void open(Active active) {
        active.decided = true;
        active.openAt = active.age;
        Destructible.eraseAlong(active.level, active.center, active.center, RADIUS, active.caster);
        LivingEntity caster = active.caster;
        caster.getData(ModAttachments.POWER).busyTicks = PLAY;
        holdCasterFor(active, PLAY);
        goInside(active);
        send(active, M_OPEN, 0);
        MoveSound.release(active.level, active.voice);
        SubCommon.pose(caster, "itadori.ringue");
    }

    private static void inside(Active active) {
        if (active.inside) {
            floor(active);
            DomainSpace.wall(active.level, active.center, RADIUS, active.caster);
        }
        int p = active.play();
        if (p < 0) {
            entrance(active, active.age - active.openAt);
            keepHeld(active);
            return;
        }
        LivingEntity caster = active.caster;
        if (p == 0) {
            release(active);
            Freeze.free(caster);
            caster.removeEffect(ModEffects.ENRAIZADO);
            caster.getData(ModAttachments.POWER).busyTicks = 0;
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), "", false));
        }
        if (p == 0) {
            bigger(caster, true);
        }
        if (p % LIT_EVERY == 0) {
            Itadori.light(caster, active.level);
        }
        for (Map.Entry<LivingEntity, Down> e : active.downs.entrySet()) {
            down(active, e.getKey(), e.getValue());
        }
        if (active.deadAt < 0 && !active.caught.isEmpty() && active.caught.stream().noneMatch(LivingEntity::isAlive)) {
            active.deadAt = active.age;
        }
    }

    // The ring coming together, heard.
    private static void entrance(Active active, int t) {
        if (t == LAMP) {
            sound(active, ModSounds.ITADORI_RING_REFLETOR, Vec3.ZERO, 1, 1);
        }
        for (int i = 0; i < 4; i++) {
            Vec3 corner = new Vec3(i % 2 == 0 ? -HALF : HALF, 1, i < 2 ? -HALF : HALF);
            if (t == POSTS[i]) {
                sound(active, ModSounds.ITADORI_RING_POSTE, corner.scale(.5), 0.9f, 1 + 0.03f * i);
            }
            if (t == LIGHTS[i]) {
                sound(active, ModSounds.ITADORI_RING_REFLETOR, corner.scale(.4), 0.9f, 1.05f + 0.03f * i);
            }
        }
        if (t == ROPES) {
            sound(active, ModSounds.ITADORI_RING_CORDAS, Vec3.ZERO, 1, 1);
        } else if (t == LIGHTS[0] + 1) {
            sound(active, ModSounds.ITADORI_RING_PLATEIA, Vec3.ZERO, 1, 1);
        } else if (t == BELL) {
            sound(active, ModSounds.ITADORI_RING_SINO, Vec3.ZERO, 1, 1);
        } else if (t == GLOVES - GLOVES_LEAD) {
            for (LivingEntity v : active.caught) {
                if (!spared(v)) {
                    count(active, v, N_GLOVES);
                }
            }
        } else if (t == GLOVES) {
            for (LivingEntity v : active.caught) {
                if (v.isAlive() && !v.isRemoved()) {
                    MoveSound.loose(active.level, Combat.center(v), ModSounds.ITADORI_RING_LUVA);
                    MoveSound.loose(active.level, Combat.center(v), ModSounds.ITADORI_RING_APAGA, 0.9f, 1);
                    if (v instanceof ServerPlayer player && !stronger(v)) {
                        tell(player);
                    }
                }
            }
        }
    }

    private static void sound(Active active, java.util.function.Supplier<net.minecraft.sounds.SoundEvent> sound, Vec3 local, float volume, float pitch) {
        MoveSound.loose(active.level, active.arena.add(toWorldDir(active.yaw, local)).add(0, 1.5, 0), sound, volume, pitch);
    }

    // Bigger while the ring stands.
    private static void bigger(LivingEntity caster, boolean on) {
        net.minecraft.world.entity.ai.attributes.AttributeInstance scale = caster.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE);
        if (scale == null) {
            return;
        }
        scale.removeModifier(BIGGER);
        if (on) {
            scale.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(BIGGER, 0.09,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    // ---- the knockdown ----

    // His Black Flash closes on target: the lamps go red.
    static void held(LivingEntity caster, LivingEntity target) {
        Active active = ownOpen(caster);
        if (active != null) {
            count(active, target, N_HELD);
        }
    }

    // His Black Flash let go of target (Itadori.blackFlash): in the ring they fall, unless they just did.
    static void knockdown(LivingEntity caster, LivingEntity target) {
        Active active = ownOpen(caster);
        if (active == null) {
            return;
        }
        count(active, target, N_LOOSE);
        if (active.play() < 0 || !active.caught.contains(target)) {
            return;
        }
        Down last = active.downs.get(target);
        if (last != null && (last.fell < 0 || active.age < last.fell + DOWN_FREE + DOWN_AGAIN)) {
            return;
        }
        active.downs.put(target, new Down(active.age));
        MoveSound.loose(active.level, active.arena.add(0, 3, 0), ModSounds.ITADORI_RING_DELIRIO);
    }

    // Flies, comes back off the ropes, drops on the canvas, the count to 3, up.
    private static void down(Active active, LivingEntity v, Down d) {
        if (!v.isAlive() || v.isRemoved() || !active.back.containsKey(v)) {
            return;
        }
        ServerLevel level = active.level;
        if (d.fell < 0) {
            int k = active.age - d.since;
            Rope rope = active.ropes.get(v);
            boolean back = rope != null && rope.back > d.since;
            boolean falls = back ? active.age - rope.back >= 8 : k >= 16 && v.getY() < active.arena.y + 0.4 && (rope == null || rope.depth <= 0);
            if (!falls && k < 40) {
                return;
            }
            d.fell = active.age;
            Vec3 from = v.position(), to = new Vec3(from.x, active.arena.y, from.z), drift = v.getDeltaMovement().multiply(3, 0, 3);
            Vec3 lands = within(active, to.add(drift.length() > 2 ? drift.normalize().scale(2) : drift));
            Stun.apply(v, DOWN_FREE, true);
            Freeze.hold(v, DOWN_UP + 4, a -> from.lerp(lands, Math.min(1, a / (double) DOWN_LANDS)));
            if (v.hasData(ModAttachments.POWER)) {
                PowerLogic.interrupt(v);
            }
            SubCommon.pose(v, "itadori.nocaute");
            count(active, v, 0);
            return;
        }
        int k = active.age - d.fell;
        if (k == DOWN_LANDS) {
            MoveSound.loose(level, v.position(), ModSounds.ITADORI_RING_QUEDA);
            MoveSound.loose(level, active.arena.add(0, 3, 0), ModSounds.ITADORI_RING_SUSTO, 0.9f, 1);
            Itadori.shock(level, v.position(), 0.5f, 0xFFF6E0, 0.8f);
        }
        for (int i = 0; i < 3; i++) {
            if (k == COUNT[i]) {
                count(active, v, i + 1);
                sound(active, ModSounds.ITADORI_RING_CONTA, Vec3.ZERO, 1, 1);
            }
        }
        if (k == DOWN_UP) {
            count(active, v, 4);
        }
    }

    private static void count(Active active, LivingEntity v, int n) {
        for (ServerPlayer player : active.level.players()) {
            if (active.back.containsKey(player) || player.position().distanceToSqr(active.arena) <= VIEW_DISTANCE * VIEW_DISTANCE) {
                SubNet.sendTo(player, Jj2Net.ITA_DOMAIN, active.caster.getId(), active.center, new Vec3(active.yaw, M_COUNT, n), v.getId(), active.age, 0);
            }
        }
    }

    // ---- the ropes ----

    // The world to the ring's own frame (his feet at 0, facing +z), and a direction back.
    public static Vec3 toLocal(Vec3 arena, float yaw, Vec3 world) {
        Vec3 p = world.subtract(arena);
        double a = yaw * Mth.DEG_TO_RAD;
        double cs = Math.cos(a), sn = Math.sin(a);
        return new Vec3(p.x * cs + p.z * sn, p.y, -p.x * sn + p.z * cs);
    }

    public static Vec3 toWorldDir(float yaw, Vec3 local) {
        double a = yaw * Mth.DEG_TO_RAD;
        double cs = Math.cos(a), sn = Math.sin(a);
        return new Vec3(local.x * cs - local.z * sn, local.y, local.x * sn + local.z * cs);
    }

    // How deep in the ropes at (x, z) of the ring's frame: + past them, the bigger of the two sides.
    public static double depth(Vec3 local, double width) {
        return Math.max(Math.abs(local.x), Math.abs(local.z)) - edge(width);
    }

    private static double edge(double width) {
        return HALF - 0.2 - width / 2;
    }

    // One tick of the ropes on whoever leans on them, the same on the server (mobs) and on each client (its own player): it
    // slows them, stops them at GIVE and throws them back. Null when they aren't touched; else where they are and their speed.
    public static Vec3[] ropes(Vec3 arena, float yaw, Vec3 pos, Vec3 speed, double width, boolean ground) {
        Vec3 l = toLocal(arena, yaw, pos);
        if (depth(l, width) <= 0) {
            return null;
        }
        Vec3 v = toLocal(Vec3.ZERO, yaw, speed);
        double e = edge(width);
        double[] x = rope(l.x, v.x, e), z = rope(l.z, v.z, e);
        double up = v.y;
        if (ground && up < 0.2 && (x[1] * l.x < 0 && Math.abs(x[1]) > 0.7 || z[1] * l.z < 0 && Math.abs(z[1]) > 0.7)) {
            up = 0.32;
        }
        return new Vec3[] {arena.add(toWorldDir(yaw, new Vec3(x[0], l.y, z[0]))), toWorldDir(yaw, new Vec3(x[1], up, z[1]))};
    }

    private static double[] rope(double at, double v, double e) {
        double d = Math.abs(at) - e;
        if (d <= 0) {
            return new double[] {at, v};
        }
        double s = Math.signum(at), out = v * s;
        if (out > 0) {
            out *= 0.72;
        }
        out -= 0.2 * d + (d > 1 ? 0.1 : 0);
        if (d > GIVE) {
            d = GIVE;
            out = Math.min(out, -0.5);
        }
        return new double[] {s * (e + d), s * out};
    }

    // Who is in the ropes and how deep, by where they are: the sound of someone thrown on them, and when they come back.
    private static void lean(Active active, LivingEntity v) {
        Rope r = active.ropes.computeIfAbsent(v, k -> new Rope());
        double d = depth(toLocal(active.arena, active.yaw, v.position()), v.getBbWidth());
        if (d > 0.7 && d > r.depth && active.age - r.heard > 14) {
            r.heard = active.age;
            MoveSound.loose(active.level, v.position().add(0, 1.5, 0), ModSounds.ITADORI_RING_CORDA, (float) Math.min(1, 0.45 + 0.25 * d), MoveSound.vary());
        }
        if (d < r.depth && r.depth > 0.8 && active.age - r.back > 10) {
            r.back = active.age;
        }
        r.depth = d;
    }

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
    }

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
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
                active.granted.add(player);
            }
        }
        // where they stood round him, drawn in to fit the ring
        Vec3 rel = toLocal(active.center, active.yaw, from);
        double far = Math.max(Math.abs(rel.x), Math.abs(rel.z)), k = far > HALF - 3 ? (HALF - 3) / far : 1;
        put(entity, active.arena.add(toWorldDir(active.yaw, new Vec3(rel.x * k, 0, rel.z * k))));
    }

    private static Vec3 within(Active active, Vec3 spot) {
        Vec3 l = toLocal(active.arena, active.yaw, spot);
        double max = HALF - 1;
        if (Math.abs(l.x) <= max && Math.abs(l.z) <= max) {
            return spot;
        }
        return active.arena.add(toWorldDir(active.yaw, new Vec3(Mth.clamp(l.x, -max, max), l.y, Mth.clamp(l.z, -max, max))));
    }

    // The canvas holds everyone up, the ropes keep them in.
    private static void floor(Active active) {
        for (LivingEntity entity : active.back.keySet()) {
            if (!entity.isAlive() || entity.isRemoved() || entity.level() != active.level) {
                continue;
            }
            entity.resetFallDistance();
            lean(active, entity);
            double y = active.arena.y;
            if (entity instanceof ServerPlayer player) {
                Vec3 v = player.getDeltaMovement();
                if (v.y < 0 && player.getY() < y + 0.1) {
                    // no block under them: the server's own idea of their fall grows, and a punch's step sent it to them, down
                    // through the canvas
                    player.setDeltaMovement(v.x, 0, v.z);
                }
                if (player.getAbilities().flying && (active.granted.contains(player) || active.caught.contains(player))) {
                    player.getAbilities().flying = false;
                    player.onUpdateAbilities();
                }
                double top = y + CEILING - player.getBbHeight();
                boolean out = depth(toLocal(active.arena, active.yaw, player.position()), player.getBbWidth()) > GIVE + 1;
                if (player.getY() < y - FLOOR_SLACK || out || player.getY() > top + FLOOR_SLACK) {
                    Vec3 in = within(active, player.position());
                    put(player, new Vec3(in.x, Mth.clamp(player.getY(), y, top), in.z));
                }
                continue;
            }
            if (Freeze.isFrozen(entity)) {
                continue;
            }
            Vec3[] rope = ropes(active.arena, active.yaw, entity.position(), entity.getDeltaMovement(), entity.getBbWidth(), entity.getY() <= y + 0.05);
            if (rope != null) {
                entity.setPos(rope[0].x, entity.getY(), rope[0].z);
                entity.setDeltaMovement(rope[1]);
                entity.hurtMarked = true;
            }
            DomainSpace.steer(entity, y);
            double top = active.arena.y + CEILING - entity.getBbHeight();
            if (entity.getY() > top) {
                entity.setPos(entity.getX(), Math.max(y, top), entity.getZ());
                Vec3 v = entity.getDeltaMovement();
                entity.setDeltaMovement(v.x, Math.min(0, v.y), v.z);
            }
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

    // He is his own size again, his fists go out, and whoever is on the canvas gets up.
    private static void endFight(Active active) {
        bigger(active.caster, false);
        if (active.play() >= 0) {
            Itadori.unlight(active.caster, active.level);
        }
        for (Map.Entry<LivingEntity, Down> e : active.downs.entrySet()) {
            if (e.getValue().fell >= 0 && active.age < e.getValue().fell + DOWN_FREE && e.getKey().isAlive()) {
                Freeze.free(e.getKey());
                SubCommon.cutPose(e.getKey(), "itadori.nocaute");
            }
        }
        active.downs.clear();
    }

    private static void hush(Active active) {
        MoveSound.release(active.level, active.voice);
    }

    private static void close(Active active) {
        active.closing = true;
        endFight(active);
        active.closeAt = active.age;
        if (active.inside) {
            MoveSound.loose(active.level, active.arena, ModSounds.ITADORI_DOM_FECHA);
        }
        hush(active);
        release(active);
        LivingEntity caster = active.caster;
        if (caster.isAlive()) {
            caster.getData(ModAttachments.POWER).busyTicks = 0;
            Freeze.free(caster);
            caster.removeEffect(ModEffects.ENRAIZADO);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), "", false));
        }
        com.starkinhon.battlegroundsmod.combat.SkillStop.stop(caster);
        send(active, M_CLOSE, 0);
    }

    // Gone: everyone back in the world, his technique burnt out.
    private static void finish(Active active, boolean burn) {
        for (LivingEntity v : active.caught) {
            v.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        }
        comeBack(active);
        if (burn) {
            burnout(active);
        }
        send(active, M_GONE, 0);
        ACTIVE.remove(active);
    }

    // Gone right now, whatever point it was at (DomainSpace.end).
    public static void end(LivingEntity caster) {
        for (Active active : List.copyOf(ACTIVE)) {
            if (active.caster == caster) {
                hush(active);
                endFight(active);
                release(active);
                finish(active, false);
            }
        }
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
        return (entity instanceof Player player && player.isCreative()) || JjCommon.inSimpleDomain(entity);
    }

    // Gojo and Sukuna can always answer his with theirs (and win): caught, they keep their powers.
    private static boolean stronger(LivingEntity entity) {
        if (!entity.hasData(ModAttachments.POWER)) {
            return false;
        }
        String power = entity.getData(ModAttachments.POWER).power;
        return "strongest".equals(power) || com.starkinhon.battlegroundsmod.power.powers.Sukuna.ID.equals(power);
    }

    // ---- the duel: his breaks ----

    // Gojo or Sukuna (opener) is opening theirs: if opener is in, or caught by, one of his, it breaks right now (everyone
    // back in the world first, so theirs opens from where they really stand) and he is left held for theirs. Call before
    // their domain reads where it opens.
    public static void giveWay(LivingEntity opener) {
        for (Active active : List.copyOf(ACTIVE)) {
            if (active.closing || active.caster == opener) {
                continue;
            }
            boolean in = active.caught.contains(opener) || active.free.contains(opener) || active.back.containsKey(opener)
                    || (!active.inside && opener.level() == active.level && opener.position().distanceTo(active.center) <= RADIUS);
            if (in) {
                shatter(active);
            }
        }
    }

    private static void shatter(Active active) {
        active.closing = true;
        endFight(active);
        hush(active);
        release(active);
        LivingEntity caster = active.caster;
        send(active, M_BREAK, 0);
        comeBack(active);
        if (caster.isAlive()) {
            Freeze.free(caster);
            caster.removeEffect(ModEffects.ENRAIZADO);
            caster.getData(ModAttachments.POWER).busyTicks = 0;
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), "", false));
            Stun.apply(caster, BROKEN_HOLD);
            // (the glass is heard on each client as it cracks: ItadoriDomainScene)
        }
        burnout(active);
        com.starkinhon.battlegroundsmod.combat.SkillStop.stop(caster);
        ACTIVE.remove(active);
    }

    // ---- hooks ----

    // Shift+V again with it open: he closes it.
    public static boolean press(LivingEntity caster) {
        for (Active active : ACTIVE) {
            if (active.caster == caster && !active.closing && !active.cancelled) {
                active.cancelled = true;
                return true;
            }
        }
        return false;
    }

    // Caught before it opens: no skills (Gojo and Sukuna keep theirs, to answer with their domain).
    public static boolean blocks(LivingEntity entity) {
        for (Active active : ACTIVE) {
            if (active.caster != entity && active.caught.contains(entity) && !active.closing && (!active.decided || active.play() < 0)
                    && !stronger(entity)) {
                return true;
            }
        }
        return false;
    }

    // In the ring, with the gloves on: only the base fighting.
    public static boolean gloved(LivingEntity entity) {
        for (Active active : ACTIVE) {
            if (active.inside && !active.closing && active.caster != entity && active.play() >= 0 && active.caught.contains(entity) && !spared(entity)) {
                return true;
            }
        }
        return false;
    }

    // This move is not a punch, and they can only punch (Gojo and Sukuna can still answer with their expansion).
    public static boolean forbids(LivingEntity entity, int slot) {
        return !ACTIVE.isEmpty() && !PowerLogic.isBaseAttack(slot) && gloved(entity)
                && !(com.starkinhon.battlegroundsmod.power.PowerData.isUlt(slot) && stronger(entity));
    }

    public static void tell(ServerPlayer player) {
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.itadori.so_soco").withStyle(st -> st.withColor(0xFF6A5A)), true);
    }

    // In his own ring, the fight on: his plain punches echo (Itadori.onHit).
    static boolean fighting(LivingEntity caster, LivingEntity target) {
        Active active = ownOpen(caster);
        return active != null && active.play() >= 0 && (target == null || active.caught.contains(target));
    }

    // Through the sign and the dome nothing touches him, and nobody but him touches those caught.
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        LivingEntity hurt = event.getEntity();
        for (Active active : ACTIVE) {
            if (!active.closing && active.inside && active.play() >= 0 && event.getSource().getEntity() instanceof LivingEntity by && by != hurt) {
                if (by == active.caster && active.back.containsKey(hurt)) {
                    event.setAmount(event.getAmount() * DEALT);
                } else if (hurt == active.caster && active.back.containsKey(by)) {
                    event.setAmount(event.getAmount() * TAKEN);
                }
            }
            if (active.closing || active.age >= SIGN + WAVE) {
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

    public static boolean apart(LivingEntity a, LivingEntity b) {
        return insideOf(a) != insideOf(b);
    }

    public static boolean insideAny(LivingEntity entity) {
        return insideOf(entity) != null;
    }

    // Up in the ring of his own domain, open.
    private static Active ownOpen(LivingEntity caster) {
        for (Active active : ACTIVE) {
            if (active.caster == caster && active.inside && !active.closing) {
                return active;
            }
        }
        return null;
    }

    public static boolean release(LivingEntity entity, boolean putBack) {
        boolean any = false;
        for (Active active : ACTIVE) {
            if (active.caster == entity && !active.closing) {
                active.cancelled = true;
                any = true;
            }
        }
        for (Active active : ACTIVE) {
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
                if (active.granted.remove(player)) {
                    player.getAbilities().mayfly = player.isCreative() || player.isSpectator();
                    player.getAbilities().flying = false;
                    player.onUpdateAbilities();
                }
                if (player != active.caster) {
                    SubNet.sendTo(player, Jj2Net.ITA_DOMAIN, active.caster.getId(), active.center, new Vec3(active.yaw, M_GONE, 0), 0, 0, 0);
                }
            }
            if (from != null && putBack && entity.isAlive() && !entity.isRemoved() && entity.level() == active.level) {
                entity.resetFallDistance();
                put(entity, from);
            }
        }
        return any;
    }

    public static double floorY(LivingEntity entity) {
        Active active = insideOf(entity);
        return active != null ? active.arena.y : Double.NaN;
    }

    public static boolean keepsInside(LivingEntity entity, Vec3 spot) {
        Active active = insideOf(entity);
        if (active == null) {
            return true;
        }
        return depth(toLocal(active.arena, active.yaw, spot), entity.getBbWidth()) <= 0;
    }

    // DomainSpace.quebra: the ones who is caught in close now.
    public static boolean quebra(LivingEntity who) {
        boolean any = false;
        for (Active active : ACTIVE) {
            if (active.caster == who || active.caught.contains(who) || active.back.containsKey(who)) {
                active.cancelled = true;
                any = true;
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

    // To everyone near where it opened or near its space, and always to those in it (dir: yaw, mode, part).
    private static void send(Active active, int mode, float a) {
        Vec3 center = active.center;
        for (ServerPlayer player : active.level.players()) {
            boolean part = player == active.caster || active.caught.contains(player) || active.free.contains(player);
            boolean near = player.position().distanceToSqr(center) <= VIEW_DISTANCE * VIEW_DISTANCE
                    || player.position().distanceToSqr(active.arena) <= VIEW_DISTANCE * VIEW_DISTANCE;
            if (!near && !part) {
                continue;
            }
            SubNet.sendTo(player, Jj2Net.ITA_DOMAIN, active.caster.getId(), center, new Vec3(active.yaw, mode, part ? 1 : 0), a, active.age, 0);
        }
    }

    // His domain is open and Shift+V (or V) closes it (the HUD's "press again", power/PressAgain).
    public static boolean closable(LivingEntity caster) {
        for (Active active : ACTIVE) {
            if (active.caster == caster && !active.closing && !active.cancelled) {
                return true;
            }
        }
        return false;
    }
}
