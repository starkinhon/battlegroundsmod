// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.starkinhon.battlegroundsmod.client.cutscene.CutscenePlayer;
import com.starkinhon.battlegroundsmod.skill.EsferaSpec;
import com.starkinhon.battlegroundsmod.skill.AnimationSpec;
import com.starkinhon.battlegroundsmod.skill.PoseTimeline;
import com.starkinhon.battlegroundsmod.skill.SkillSpec;
import com.starkinhon.battlegroundsmod.skill.SkillSpecs;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import org.joml.Quaternionf;
import org.joml.Vector3f;

// Body poses of skills on the client. The server says who started which skill; the pose over time
// comes from the skill's spec, so it matches the Forja de Skills page.
public final class SkillAnimations {
    // from: the pose the body was in when this started, blended out over BLEND_TICKS so back-to-back moves (a punch
    // combo) flow into each other. holdAt/holdTicks: a hitstop, the animation stands still for holdTicks from holdAt.
    private record Playing(PoseTimeline spec, int startTick, SkillSpec.Pose from, double holdAt, int holdTicks) {
        double time(double raw) {
            return holdTicks <= 0 || raw <= holdAt ? raw : Math.max(holdAt, raw - holdTicks);
        }

        double end() {
            return spec.animationEnd() + Math.max(0, holdTicks);
        }
    }

    private static final double BLEND_TICKS = 1.5;
    private static final String RELEASE = com.starkinhon.battlegroundsmod.network.ModPayloads.PlaySkillAnimation.RELEASE;
    private static final String STOP = com.starkinhon.battlegroundsmod.network.ModPayloads.PlaySkillAnimation.STOP;
    // Entities holding their guard up (Defense); they stand in the guard pose when no move is playing.
    private static final Set<Integer> GUARDING = new HashSet<>();

    private static final Map<Integer, Playing> PLAYING = new HashMap<>();
    // Skills with a hand-made keyframe animation (KeyframeAnimation) play it instead of the Forja pose: from startTick
    // for endTicks (the last pose held), then blended out over KEYFRAME_OUT ticks. releasedAt: the tick a held skill was
    // let go (its animation waits at its "soltar" mark until then), -1 before.
    private record Keyframed(KeyframeAnimation animation, int startTick, int endTicks, String skill, int releasedAt) {
    }

    private static final Map<Integer, Keyframed> KEYFRAMED = new HashMap<>();
    // In a clash de poderes (client/fx/ClashFx): the attack's animation runs to its strongest pose and stays there
    // until the clash is over (Stark 2026-11-21: they stood there doing nothing). LAST: the last move each entity
    // played, put back on if it had already ended (a ball thrown a while ago).
    private static final Set<Integer> PINNED = new HashSet<>();
    private record Last(String skill, boolean awakened, int tick) {
    }

    private static final Map<Integer, Last> LAST = new HashMap<>();
    private static final int LAST_TICKS = 300;
    // pin putting the last move back on (the one play allowed mid clash)
    private static boolean replaying;
    // The sword moves (combat/SwordArts) are the keyframe animations named "espada.<move>".
    public static final String SWORD_PREFIX = "espada.";
    // The bare-fist base moves (combo, Forte, Barragem, Dash Attack) are the keyframe animations named "soco.<move>"
    // (made with tools/poses).
    public static final String FIST_PREFIX = "soco.";
    // Playful Cloud (Nuvem Brincalhona) two-handed staff moves: "nuvem.<move>".
    public static final String NUVEM_PREFIX = "nuvem.";
    // Sukuna's techniques, baked frame by frame from their 3D previews (forja/sukuna-*): they run to their own end and
    // keep the body square with the aim (the arrow of the Fuga flies where he looks).
    public static final String SUKUNA_PREFIX = "sukuna.";
    // Kokushibo's Moon Breathing forms (espada.lua_forma_N). They run on well after the caster is free again (the forms
    // keep him busy 10 ticks), so walking off past that cuts them short: they blend out from where they are, and the
    // legs never slide frozen in the stance (a weapon never locks walking).
    private static final String MOON_FORM_PREFIX = "espada.lua_forma_";
    private static final int MOON_FORM_FREE = 10;
    // How the right hand is turned about the wrist right now (the sword moves), radians x, y, z: entity id -> angles.
    private static final Map<Integer, float[]> WRIST = new HashMap<>();
    private static final double KEYFRAME_OUT = 6;
    // Entities whose body is kept square with where they look while their move plays (a teleport that turns them
    // around would otherwise leave the body turned sideways, since vanilla only drags it along once the head is far off).
    private static final Set<Integer> SQUARE = new HashSet<>();
    private static final Set<HumanoidModel<?>> SHIFTED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final float DEG = (float) (Math.PI / 180);

    private SkillAnimations() {
    }

    // A signal meant for one animation (PlaySkillAnimation.STOP and RELEASE with a name): nothing happens when another one
    // is playing by now.
    private static void signal(int entityId, String name, boolean stop) {
        Keyframed held = KEYFRAMED.get(entityId);
        Entity who = entity(entityId);
        if (held == null || who == null || !(stop ? held.skill().startsWith(name) : held.skill().equals(name)) || held.releasedAt() >= 0) {
            return;
        }
        if (!stop && held.animation().release() >= 0) {
            KEYFRAMED.put(entityId, new Keyframed(held.animation(), held.startTick(), held.endTicks(), held.skill(), who.tickCount));
        } else if (!PINNED.contains(entityId)) {
            int now = Math.max(0, who.tickCount - held.startTick());
            KEYFRAMED.put(entityId, new Keyframed(held.animation(), held.startTick(), Math.min(held.endTicks(), now), held.skill(), -1));
        }
    }

    // "skill#part" plays one part of a move with several steps, timed by the server (see EsferaSpec.phase).
    // An empty skill stops whatever is playing (the move was cut off).
    public static void play(int entityId, String skill, boolean awakened) {
        if (skill.startsWith(STOP) || skill.length() > 1 && skill.startsWith(RELEASE)) {
            signal(entityId, skill.substring(1), skill.startsWith(STOP));
            return;
        }
        if (RELEASE.equals(skill)) {
            // Let go: an animation waiting at its "soltar" mark plays the rest; anything else stops.
            Keyframed held = KEYFRAMED.get(entityId);
            Entity who = entity(entityId);
            if (held != null && who != null && held.animation().release() >= 0 && held.releasedAt() < 0) {
                KEYFRAMED.put(entityId, new Keyframed(held.animation(), held.startTick(), held.endTicks(), held.skill(), who.tickCount));
                return;
            }
            skill = "";
        }
        if (!replaying) {
            com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.pose(entityId, skill);
        }
        if (PINNED.contains(entityId) && !replaying) {
            // Mid clash nothing else poses the body, not a move ending by itself nor a new one (Stark 2026-11-21: the
            // pose let go on the Shift): the attack's pose stays until the clash is over.
            return;
        }
        Entity last = entity(entityId);
        if (!skill.isEmpty() && last != null) {
            LAST.put(entityId, new Last(skill, awakened, last.tickCount));
        }
        SQUARE.remove(entityId);
        KEYFRAMED.remove(entityId);
        WRIST.remove(entityId);
        if (skill.isEmpty()) {
            PLAYING.remove(entityId);
            return;
        }
        Entity who = entity(entityId);
        // When holding Playful Cloud, redirect bare-fist moves (soco.*) to its dedicated two-handed staff animations (nuvem.*).
        if (who instanceof LivingEntity living
                && com.starkinhon.battlegroundsmod.item.PlayfulCloudItem.held(living)
                && skill.startsWith(FIST_PREFIX)) {
            String nuvemSkill = NUVEM_PREFIX + skill.substring(FIST_PREFIX.length());
            if (KeyframeAnimation.of(nuvemSkill).isPresent()) {
                skill = nuvemSkill;
            }
        }
        var keyframes = skill.contains("#") || !net.minecraft.resources.ResourceLocation.isValidPath(skill)
                ? java.util.Optional.<KeyframeAnimation>empty() : KeyframeAnimation.of(skill);
        if (keyframes.isPresent() && who != null) {
            KEYFRAMED.put(entityId, new Keyframed(keyframes.get(), who.tickCount, keyframeEnd(skill, awakened), skill, -1));
            if (skill.startsWith(SWORD_PREFIX) || skill.startsWith(FIST_PREFIX) || skill.startsWith(NUVEM_PREFIX)
                    || skill.startsWith(SUKUNA_PREFIX) || keyframes.get().squareBody()) {
                // The cuts and punches are made facing ahead: the body turns with the aim, or they would go off to the side.
                SQUARE.add(entityId);
                return;
            }
            if (!SkillSpecs.exists(skill)) {
                // Only the keyframes (gojo.dominio_relampago): nothing more to read.
                return;
            }
        }
        String[] parts = skill.split("#");
        if (parts.length > 1 && EsferaSpec.SKILL.equals(parts[0])) {
            play(entityId, EsferaSpec.get(awakened).phase(parts[1]));
            return;
        }
        play(entityId, SkillSpecs.get(skill, AnimationSpec.class, awakened));
    }

    public static void play(int entityId, PoseTimeline spec) {
        if (PINNED.contains(entityId) && !replaying) {
            return;
        }
        Entity entity = entity(entityId);
        if (entity != null) {
            // Always from Minecraft's standing pose, never from whatever was showing, so poses can't stack up.
            PLAYING.put(entityId, new Playing(spec, entity.tickCount, SkillSpec.Pose.ZERO, 0, 0));
        }
    }

    // The entities in a clash right now (ClashFx, every tick): new ones go to their attack's strongest pose and stay;
    // the ones out of it carry on from there (the arms come down as the move would have).
    public static void pinOnly(Set<Integer> ids) {
        java.util.Iterator<Integer> it = PINNED.iterator();
        while (it.hasNext()) {
            int id = it.next();
            if (!ids.contains(id)) {
                it.remove();
                unpin(id);
            }
        }
        for (int id : ids) {
            if (PINNED.add(id)) {
                pin(id);
            }
        }
    }

    private static void pin(int id) {
        Entity who = entity(id);
        if (who == null || PLAYING.containsKey(id) || KEYFRAMED.containsKey(id)) {
            // still playing: it runs on to its peak and waits there (capped in apply)
            return;
        }
        Last last = LAST.get(id);
        if (last == null || who.tickCount < last.tick() || who.tickCount - last.tick() > LAST_TICKS) {
            return;
        }
        // Over already (the ball flew a while): back on, straight at its peak.
        replaying = true;
        try {
            play(id, last.skill(), last.awakened());
        } finally {
            replaying = false;
        }
        Keyframed k = KEYFRAMED.get(id);
        if (k != null) {
            KeyframeAnimation a = k.animation();
            if (a.release() >= 0) {
                int start = who.tickCount - (int) Math.ceil(a.length() * 20);
                KEYFRAMED.put(id, new Keyframed(a, start, k.endTicks(), k.skill(), start + (int) Math.round(a.release() * 20)));
            } else {
                KEYFRAMED.put(id, new Keyframed(a, who.tickCount - k.endTicks(), k.endTicks(), k.skill(), -1));
            }
        }
        Playing p = PLAYING.get(id);
        if (p != null) {
            PLAYING.put(id, new Playing(p.spec(), who.tickCount - (int) Math.ceil(p.spec().peak()), p.from(), 0, 0));
        }
    }

    // Out of the clash: the clocks move on so the move goes on from the pose it was held in.
    private static void unpin(int id) {
        Entity who = entity(id);
        if (who == null) {
            return;
        }
        Keyframed k = KEYFRAMED.get(id);
        if (k != null) {
            int shift = (int) Math.floor(who.tickCount - k.startTick() - pinned(k));
            if (shift > 0) {
                KEYFRAMED.put(id, new Keyframed(k.animation(), k.startTick() + shift, k.endTicks(), k.skill(),
                        k.releasedAt() < 0 ? -1 : k.releasedAt() + shift));
            }
        }
        Playing p = PLAYING.get(id);
        if (p != null) {
            int shift = (int) Math.floor(who.tickCount - p.startTick() - cap(p));
            if (shift > 0) {
                PLAYING.put(id, new Playing(p.spec(), p.startTick() + shift, p.from(), p.holdAt(), p.holdTicks()));
            }
        }
    }

    // How far a move may run while held in a clash (its peak, plus any hitstop on the way).
    private static double cap(Playing p) {
        return p.spec().peak() + Math.max(0, p.holdTicks());
    }

    // Ticks since a keyframe animation started, held at its last pose in a clash.
    private static double raw(Entity entity, Keyframed keyframed, float ageInTicks) {
        double raw = ageInTicks - keyframed.startTick();
        if (com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineDomain.SKILL.equals(keyframed.skill())) {
            // The Santuário waiting on those resisting (the escape): Sukuna keeps his sign, the pose stands at the end of
            // the wave and goes on with the cutscene when it opens (Stark 2026-11-23).
            raw -= com.starkinhon.battlegroundsmod.client.fx.SukunaDomainScene.poseDelay(entity.getId());
            // the open one runs on its scene's own clock, slower than the game's, and he keeps the sign to the first cut
            raw = com.starkinhon.battlegroundsmod.client.fx.ShrineOpenScene.pose(entity.getId(), raw, keyframed.endTicks());
        }
        return PINNED.contains(entity.getId()) ? Math.min(raw, pinned(keyframed)) : raw;
    }

    // How far a keyframe animation may run while held in a clash: to its strongest pose (KeyframeAnimation.hold), not
    // to its end, where most moves are back at standing (Stark 2026-12-01: they let go of the pose in the clash).
    private static double pinned(Keyframed keyframed) {
        KeyframeAnimation a = keyframed.animation();
        double end = end(keyframed);
        float release = a.release();
        if (release < 0) {
            return Math.min(end, a.hold() * 20);
        }
        if (keyframed.releasedAt() < 0) {
            // still waiting at its "soltar" mark (seconds stops there by itself)
            return end;
        }
        return Math.min(end, keyframed.releasedAt() - keyframed.startTick() + Math.max(0, a.hold() - release) * 20);
    }

    // Drops every pose this entity had (the local player respawned: same entity id, its clock back to 0).
    public static void forget(int entityId) {
        PINNED.remove(entityId);
        LAST.remove(entityId);
        PLAYING.remove(entityId);
        KEYFRAMED.remove(entityId);
        WRIST.remove(entityId);
        SQUARE.remove(entityId);
        GUARDING.remove(entityId);
        GuardAnim.forget(entityId);
    }

    // Left the world: nothing from it may pose an entity that later gets the same id.
    public static void clear() {
        PINNED.clear();
        LAST.clear();
        PLAYING.clear();
        KEYFRAMED.clear();
        WRIST.clear();
        SQUARE.clear();
        GUARDING.clear();
        GuardAnim.clear();
    }

    public static void guard(int entityId, boolean on) {
        GuardAnim.guard(entityId, on);
        if (on) {
            GUARDING.add(entityId);
        } else {
            GUARDING.remove(entityId);
        }
    }

    // Freezes whatever this entity is playing for a few ticks, starting now (hitstop).
    public static void hold(int entityId, int ticks) {
        Entity entity = entity(entityId);
        Playing playing = PLAYING.get(entityId);
        if (entity != null && playing != null && ticks > 0) {
            double now = playing.time(entity.tickCount - playing.startTick());
            PLAYING.put(entityId, new Playing(playing.spec(), playing.startTick(), playing.from(), now, ticks));
        }
    }

    // Ticks into a move from which walking off cuts its pose short (never, for most of them).
    private static double freeAt(Keyframed keyframed) {
        if (keyframed.skill().startsWith(MOON_FORM_PREFIX)) {
            return MOON_FORM_FREE;
        }
        float free = keyframed.animation().free();
        return free < 0 ? Double.MAX_VALUE : free * 20;
    }

    // How long a hand-made animation runs, the last pose held to the end. Gojo's domain: until the tunnel is over.
    private static int keyframeEnd(String skill, boolean awakened) {
        if (skill.startsWith(SWORD_PREFIX) || skill.startsWith(FIST_PREFIX) || skill.startsWith(NUVEM_PREFIX) || skill.startsWith(SUKUNA_PREFIX)) {
            return KeyframeAnimation.of(skill).map(a -> (int) Math.ceil(a.length() * 20)).orElse(0);
        }
        if (com.starkinhon.battlegroundsmod.skill.DominioSpec.SKILL.equals(skill)) {
            return com.starkinhon.battlegroundsmod.skill.DominioSpec.get(awakened).voidTick();
        }
        if (!SkillSpecs.exists(skill)) {
            // Only a keyframe animation (no spec file): it runs to its own end.
            return KeyframeAnimation.of(skill).map(a -> (int) Math.ceil(a.length() * 20)).orElse(0);
        }
        int spec = (int) Math.ceil(SkillSpecs.get(skill, AnimationSpec.class, awakened).animationEnd());
        // The skill poses made with tools/poses run to their own end too (it can go a little past the spec's).
        return KeyframeAnimation.of(skill).filter(KeyframeAnimation::followLook).map(a -> Math.max(spec, (int) Math.ceil(a.length() * 20)))
                .orElse(spec);
    }

    // The whole body's turn of the keyframe animation playing on this entity right now (its Corpo bone, see
    // KeyframeAnimation.corpo), blended out with the rest; null when there is none. Read by CorpoPose while rendering.
    public static float[] corpo(LivingEntity entity, float partial) {
        if (previewAnimation != null && entity.getId() == previewId) {
            return previewAnimation.corpo(previewSeconds, 1);
        }
        Keyframed keyframed = KEYFRAMED.get(entity.getId());
        if (keyframed == null) {
            return null;
        }
        double raw = raw(entity, keyframed, entity.tickCount + partial);
        double end = end(keyframed);
        if (raw > end + KEYFRAME_OUT || raw < -1) {
            return null;
        }
        float weight = (float) (raw <= end ? 1 : 1 - (raw - end) / KEYFRAME_OUT);
        return keyframed.animation().corpo((float) seconds(keyframed, raw), weight);
    }

    // Seconds into a keyframe animation at raw ticks since it started: it waits at its "soltar" mark until let go.
    private static double seconds(Keyframed keyframed, double raw) {
        float release = keyframed.animation().release();
        if (release < 0) {
            return Math.max(0, raw) / 20;
        }
        if (keyframed.releasedAt() < 0) {
            return Math.min(Math.max(0, raw) / 20, release);
        }
        return release + Math.max(0, raw - (keyframed.releasedAt() - keyframed.startTick())) / 20;
    }

    // Ticks after the start when a keyframe animation reaches its last pose (blended out after that).
    private static double end(Keyframed keyframed) {
        if (keyframed.releasedAt() < 0) {
            return keyframed.endTicks();
        }
        KeyframeAnimation a = keyframed.animation();
        return keyframed.releasedAt() - keyframed.startTick() + Math.max(0, a.length() - a.release()) * 20;
    }

    private static Entity entity(int entityId) {
        var level = Minecraft.getInstance().level;
        return level == null ? null : level.getEntity(entityId);
    }

    private static SkillSpec.Pose pose(Playing playing, double t, double raw) {
        SkillSpec.Pose pose = playing.spec().poseAt(t);
        return raw < BLEND_TICKS ? playing.from().lerp(pose, raw / BLEND_TICKS) : pose;
    }

    // True while the entity has a keyframe animation on screen (FirstPersonAnimation draws the arms from it).
    public static boolean keyframed(LivingEntity entity, float ageInTicks) {
        Keyframed keyframed = KEYFRAMED.get(entity.getId());
        if (keyframed == null) {
            return false;
        }
        double raw = raw(entity, keyframed, ageInTicks);
        return raw >= -1 && raw <= end(keyframed) + KEYFRAME_OUT;
    }

    // True while this entity plays a sword move (its blade leaves a trail, client/fx/BladeTrail).
    public static boolean swordMove(Entity entity, float ageInTicks) {
        Keyframed keyframed = KEYFRAMED.get(entity.getId());
        if (keyframed == null || !keyframed.skill().startsWith(SWORD_PREFIX)) {
            return false;
        }
        double raw = ageInTicks - keyframed.startTick();
        return raw >= -1 && raw <= keyframed.endTicks() + KEYFRAME_OUT;
    }

    // The sword move playing (null when none), and how far into it, in ticks.
    public static String swordMoveName(Entity entity) {
        Keyframed keyframed = KEYFRAMED.get(entity.getId());
        return keyframed == null || !keyframed.skill().startsWith(SWORD_PREFIX) ? null : keyframed.skill();
    }

    // Any keyframe animation currently active on the entity (null when none).
    public static String activeKeyframeName(Entity entity) {
        Keyframed keyframed = KEYFRAMED.get(entity.getId());
        return keyframed == null ? null : keyframed.skill();
    }

    public static int swordMoveStart(Entity entity) {
        Keyframed keyframed = KEYFRAMED.get(entity.getId());
        return keyframed == null ? 0 : keyframed.startTick();
    }

    // Holding the guard up (GuardPose from the server).
    public static boolean guarding(Entity entity) {
        return GUARDING.contains(entity.getId());
    }

    // A move or a keyframe animation posing it right now (not the guard).
    public static boolean posing(Entity entity) {
        return PLAYING.containsKey(entity.getId()) || KEYFRAMED.containsKey(entity.getId());
    }

    // Whether a move, a keyframe animation or the guard poses this entity right now (the flight pose waits for it).
    public static boolean busy(Entity entity) {
        return PLAYING.containsKey(entity.getId()) || KEYFRAMED.containsKey(entity.getId()) || GUARDING.contains(entity.getId());
    }

    // How the main hand item is turned about the wrist right now (null: as vanilla holds it). Set while the body is posed.
    public static float[] wrist(Entity entity) {
        return WRIST.get(entity.getId());
    }

    // Dev only (the animation editor of the Souls Dev): poses this entity with this animation at this time, over
    // anything else, while the editor is open. -1 / null: off.
    private static int previewId = -1;
    private static KeyframeAnimation previewAnimation;
    private static float previewSeconds;

    public static void preview(int entityId, KeyframeAnimation animation, float seconds) {
        previewId = animation == null ? -1 : entityId;
        previewAnimation = animation;
        previewSeconds = seconds;
    }

    // Runs with that move's pose of that tick on the body, whatever it is doing now (its picture left standing where it was,
    // client/fx/ult/TojiPecas), drawn at the end of this tick.
    public static void posando(LivingEntity entity, String skill, int tick, Runnable run) {
        int id = entity.getId(), comeco = entity.tickCount + 1 - tick;
        Playing p = PLAYING.remove(id);
        Keyframed k = KEYFRAMED.remove(id);
        boolean preso = PINNED.remove(id), reto = SQUARE.remove(id);
        try {
            var keyframes = KeyframeAnimation.of(skill);
            if (keyframes.isPresent()) {
                KEYFRAMED.put(id, new Keyframed(keyframes.get(), comeco, Integer.MAX_VALUE / 2, skill, -1));
            } else {
                PoseTimeline spec = SkillSpecs.get(skill, AnimationSpec.class, false);
                PLAYING.put(id, new Playing(spec, comeco, spec.poseAt(tick), 0, 0));
            }
            run.run();
        } finally {
            PLAYING.remove(id);
            KEYFRAMED.remove(id);
            WRIST.remove(id);
            SQUARE.remove(id);
            if (p != null) {
                PLAYING.put(id, p);
            }
            if (k != null) {
                KEYFRAMED.put(id, k);
            }
            if (preso) {
                PINNED.add(id);
            }
            if (reto) {
                SQUARE.add(id);
            }
        }
    }

    // The last move this entity started (for the animation editor: it opens on the skill just used), or null.
    public static String lastSkill(int entityId) {
        Last last = LAST.get(entityId);
        return last == null ? null : last.skill();
    }

    // Called after the vanilla pose is set up. Angles are added on top, so the head still follows the aim.
    public static void apply(LivingEntity entity, HumanoidModel<?> model, float ageInTicks) {
        if (previewAnimation != null && entity.getId() == previewId) {
            standStill(model);
            previewAnimation.apply(model, previewSeconds, 1);
            float[] wrist = previewAnimation.wrist(previewSeconds, 1);
            if (wrist == null) {
                WRIST.remove(entity.getId());
            } else {
                WRIST.put(entity.getId(), wrist);
            }
            model.hat.copyFrom(model.head);
            SHIFTED.add(model);
            return;
        }
        // the cutscene of the incursion in Namek poses its own bodies
        if (com.starkinhon.battlegroundsmod.client.fx.nk.IncursaoScene.posa(entity, model)) {
            SHIFTED.add(model);
            return;
        }
        // Gear 5's own moves (and whoever they hold) are posed by their scene
        if (com.starkinhon.battlegroundsmod.client.fx.ult.G5Cena.posa(entity, model, () -> standStill(model))) {
            SHIFTED.add(model);
            return;
        }
        Keyframed keyframed = KEYFRAMED.get(entity.getId());
        if (keyframed != null && ageInTicks != 0) {
            double raw = raw(entity, keyframed, ageInTicks);
            if (keyframed.releasedAt() < 0 && raw > freeAt(keyframed)
                    && raw < keyframed.endTicks() && entity.walkAnimation.speed(ageInTicks - entity.tickCount) > 0.2f) {
                keyframed = new Keyframed(keyframed.animation(), keyframed.startTick(), (int) raw, keyframed.skill(), -1);
                KEYFRAMED.put(entity.getId(), keyframed);
            }
            double end = end(keyframed);
            if (raw > end + KEYFRAME_OUT || raw < -1) {
                KEYFRAMED.remove(entity.getId());
                WRIST.remove(entity.getId());
                SQUARE.remove(entity.getId());
            } else {
                // Where vanilla points the head (the aim), for animations that keep following it.
                float lookX = model.head.xRot;
                float lookY = model.head.yRot;
                // Where walking has the legs, for the moves made on the go (KeyframeAnimation.freeLegs).
                float stepR = model.rightLeg.xRot;
                float stepL = model.leftLeg.xRot;
                standStill(model);
                if (SQUARE.contains(entity.getId())) {
                    entity.yBodyRot = entity.yBodyRotO = entity.getYHeadRot();
                }
                float weight = (float) (raw <= end ? 1 : 1 - (raw - end) / KEYFRAME_OUT);
                float seconds = (float) seconds(keyframed, raw);
                keyframed.animation().apply(model, seconds, weight);
                if (keyframed.animation().freeLegs()) {
                    float walk = Math.min(1, entity.walkAnimation.speed(ageInTicks - entity.tickCount) * 2.5f);
                    step(model.rightLeg, stepR, walk);
                    step(model.leftLeg, stepL, walk);
                }
                // As the move blends out, blend smoothly back into StancePoses or Playful Cloud's two-handed hold.
                if (weight < 1 && StancePoses.wants(entity, model, ageInTicks)) {
                    StancePoses.pose(entity, model, ageInTicks, 1 - weight);
                } else if (weight < 1 && wantsPlayfulCloudIdle(entity, model, ageInTicks)) {
                    blendPlayfulCloudTwoHandIdle(entity, model, ageInTicks, 1 - weight);
                }
                if (keyframed.animation().followLook()) {
                    model.head.xRot += lookX;
                    model.head.yRot += lookY;
                }
                float[] wrist = keyframed.animation().wrist(seconds, weight);
                if (wrist == null) {
                    WRIST.remove(entity.getId());
                } else {
                    // The common sword moves (espada.*, tools/espada) are baked for the grip of Aizen's and Kokushibo's
                    // swords; the 4th value (the move's weight) tells KokushiboSwordRenderer.turnWrist to lift
                    // Minecraft's own swords the 11 degrees they sit lower in the hand.
                    WRIST.put(entity.getId(), keyframed.skill() != null && keyframed.skill().startsWith("espada.")
                            ? new float[] {wrist[0], wrist[1], wrist[2], weight} : wrist);
                }
                model.hat.copyFrom(model.head);
                SHIFTED.add(model);
                return;
            }
        }
        Playing playing = PLAYING.get(entity.getId());
        double raw = playing == null ? -1 : ageInTicks - playing.startTick();
        if (playing != null && PINNED.contains(entity.getId())) {
            raw = Math.min(raw, cap(playing));
        }
        // (raw far below 0: started on an older clock of this id, a body that died and respawned; it would come back
        // to life once the new clock got there)
        if (playing != null && (raw > playing.end() || ageInTicks != 0 && raw < -1)) {
            PLAYING.remove(entity.getId());
            playing = null;
            raw = -1;
        }
        // First person hands are posed with ageInTicks 0, which lands here as t < 0 and leaves the animation running.
        boolean animating = raw >= 0 && raw <= playing.end();
        // The guard (GuardAnim) also poses while it is lowered or breaking, not only while it is up.
        boolean guard = ageInTicks != 0 && GuardAnim.active(entity, ageInTicks);
        // The Editor de Cutscenes can pose the body too, on top of the move or in its place.
        CutscenePlayer.PoseOverride cut = ageInTicks != 0 ? CutscenePlayer.pose(entity) : null;
        if (!animating && !KEYFRAMED.containsKey(entity.getId())) {
            SQUARE.remove(entity.getId());
        } else if (SQUARE.contains(entity.getId())) {
            entity.yBodyRot = entity.yBodyRotO = entity.getYHeadRot();
        }
        if (!animating && !guard && cut == null) {
            if (StancePoses.wants(entity, model, ageInTicks)) {
                WRIST.remove(entity.getId());
                stance(entity, model, ageInTicks);
                return;
            }
            if (wantsPlayfulCloudIdle(entity, model, ageInTicks)) {
                unshift(model);
                applyPlayfulCloudTwoHandIdle(entity, model, ageInTicks);
                return;
            }
            WRIST.remove(entity.getId());
            unshift(model);
            return;
        }
        if (!animating && cut == null) {
            // only the guard: its own poses (remade 2026-11-21, punho primeiro)
            WRIST.remove(entity.getId());
            GuardAnim.apply(entity, model, ageInTicks);
            SHIFTED.add(model);
            return;
        }
        standStill(model);
        SkillSpec.Pose pose = animating ? pose(playing, playing.time(raw), raw) : SkillSpec.Pose.ZERO;
        if (cut != null) {
            pose = cut.replace() ? cut.pose() : pose.plus(cut.pose());
        }
        float lean = (float) pose.tronco() * DEG;
        // Lean around the hips like the page does: the neck and shoulders swing with the body.
        float cos = (float) Math.cos(lean);
        float sin = (float) Math.sin(lean);
        model.body.xRot += lean;
        model.body.y += 12 - 12 * cos;
        model.body.z = -12 * sin;
        model.head.xRot += (float) pose.cabeca() * DEG;
        model.head.y += 12 - 12 * cos;
        model.head.z = -12 * sin;
        // Skill poses (all made in the Forja) open the arm before raising it, like the page; combo punches that twist
        // the chest (giro) and the guard keep the older order they were tuned with.
        boolean forja = (animating || cut != null) && pose.giro() == 0;
        arm(model.rightArm, pose.bracoDir(), lean, cos, sin, 1, forja);
        arm(model.leftArm, pose.bracoEsq(), lean, cos, sin, -1, forja);
        twist(model, (float) pose.giro() * DEG, sin);
        turn(model, (float) pose.corpo() * DEG);
        leg(model.rightLeg, pose.pernaDir(), 1);
        leg(model.leftLeg, pose.pernaEsq(), -1);
        turn((float) pose.pernas() * DEG, model.rightLeg, model.leftLeg);
        model.hat.copyFrom(model.head);
        SHIFTED.add(model);
    }

    // Nothing playing: the character's standing / walking / running pose (StancePoses). The head keeps following the
    // aim, and an arm holding something keeps Minecraft's way of holding it (only moved with the shoulder).
    private static void stance(LivingEntity entity, HumanoidModel<?> model, float ageInTicks) {
        float lookX = model.head.xRot;
        float lookY = model.head.yRot;
        float[] right = model.rightArmPose != HumanoidModel.ArmPose.EMPTY ? new float[] {model.rightArm.xRot, model.rightArm.yRot, model.rightArm.zRot} : null;
        float[] left = model.leftArmPose != HumanoidModel.ArmPose.EMPTY ? new float[] {model.leftArm.xRot, model.leftArm.yRot, model.leftArm.zRot} : null;
        standStill(model);
        StancePoses.pose(entity, model, ageInTicks, 1);
        model.head.xRot += lookX;
        model.head.yRot += lookY;
        if (right != null) {
            model.rightArm.setRotation(right[0], right[1], right[2]);
        }
        if (left != null) {
            model.leftArm.setRotation(left[0], left[1], left[2]);
        }
        model.hat.copyFrom(model.head);
        SHIFTED.add(model);
    }

    // The leg goes from the move's stance to Minecraft's walk as he picks up speed, hanging from where the hips are.
    private static void step(ModelPart leg, float walking, float walk) {
        leg.xRot += (walking - leg.xRot) * walk;
        leg.yRot *= 1 - walk;
        leg.zRot *= 1 - walk;
        leg.y += (12 - leg.y) * walk;
    }

    // While a move plays, the vanilla pose underneath (walking, punching, sneaking, looking around) is cleared, so the
    // move's pose always starts from Minecraft's default stance with everything at zero.
    private static void standStill(HumanoidModel<?> model) {
        for (ModelPart part : new ModelPart[] {model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg}) {
            part.setRotation(0, 0, 0);
            part.xScale = part.yScale = part.zScale = 1;
        }
        model.head.setPos(0, 0, 0);
        model.body.setPos(0, 0, 0);
        model.rightArm.setPos(-5, 2, 0);
        model.leftArm.setPos(5, 2, 0);
        model.rightLeg.setPos(-1.9f, 12, 0);
        model.leftLeg.setPos(1.9f, 12, 0);
        model.crouching = false;
    }

    // Turns the chest and carries the shoulders around with it, the way vanilla's attack swing does.
    private static void twist(HumanoidModel<?> model, float giro, float leanSin) {
        if (giro == 0) {
            return;
        }
        float yaw = model.body.yRot - giro;
        model.body.yRot = yaw;
        float s = (float) Math.sin(yaw);
        float c = (float) Math.cos(yaw);
        model.rightArm.x = -c * 5;
        model.rightArm.z = s * 5 - 10 * leanSin;
        model.leftArm.x = c * 5;
        model.leftArm.z = -s * 5 - 10 * leanSin;
        model.rightArm.yRot -= giro;
        model.leftArm.yRot -= giro;
    }

    // Turns the posed upper body (chest and arms, as set above) around the vertical, like the Forja's corpo; the head
    // stays as it is so it keeps looking ahead.
    private static void turn(HumanoidModel<?> model, float corpo) {
        if (corpo == 0) {
            return;
        }
        model.body.yRot -= corpo;
        float s = (float) Math.sin(corpo);
        float c = (float) Math.cos(corpo);
        // The neck goes around with the chest (it is off-center when leaning); the head itself does not turn.
        float hx = model.head.x;
        model.head.x = hx * c - model.head.z * s;
        model.head.z = hx * s + model.head.z * c;
        turn(corpo, model.rightArm, model.leftArm);
    }

    // Carries limbs, already posed, around the vertical through the middle of the body.
    private static void turn(float angle, ModelPart... parts) {
        if (angle == 0) {
            return;
        }
        float s = (float) Math.sin(angle);
        float c = (float) Math.cos(angle);
        for (ModelPart part : parts) {
            float x = part.x;
            float z = part.z;
            part.x = x * c - z * s;
            part.z = x * s + z * c;
            Quaternionf q = new Quaternionf().rotationY(-angle).rotateZYX(part.zRot, part.yRot, part.xRot);
            Vector3f euler = q.getEulerAnglesZYX(new Vector3f());
            part.xRot = euler.x;
            part.yRot = euler.y;
            part.zRot = euler.z;
        }
    }

    private static void leg(ModelPart leg, SkillSpec.Braco perna, int outward) {
        if (perna != null) {
            leg.xRot -= (float) perna.frente() * DEG;
            leg.zRot += outward * (float) perna.abrir() * DEG;
        }
    }

    // frente raises the arm forward; abrir opens it to the side (negative closes it towards the chest).
    // forja: opened first, then raised (the page's X-then-Z), turned into Minecraft's Z-Y-X angles.
    private static void arm(ModelPart arm, SkillSpec.Braco braco, float lean, float cos, float sin, int outward, boolean forja) {
        arm.xRot += lean - (float) braco.frente() * DEG;
        arm.zRot += outward * (float) braco.abrir() * DEG;
        if (forja) {
            Vector3f euler = new Quaternionf().rotationY(arm.yRot).rotateX(arm.xRot).rotateZ(arm.zRot).getEulerAnglesZYX(new Vector3f());
            arm.xRot = euler.x;
            arm.yRot = euler.y;
            arm.zRot = euler.z;
        }
        arm.y += 10 - 10 * cos;
        arm.z = -10 * sin;
    }

    // Before Minecraft poses a player model (PlayerModelMixin): what its own pose never resets goes back to where the
    // player model is built with it (the x and z of the head, body and legs, the side tilt of the head and body, the
    // scale of every part), so nothing a draw left behind carries over to the next one. The same resting places
    // standStill uses (with Customizable Player Models the parts are CPM's own, so not their initial pose).
    public static void rest(HumanoidModel<?> model) {
        model.head.x = 0;
        model.head.z = 0;
        model.head.zRot = 0;
        model.body.x = 0;
        model.body.z = 0;
        model.body.zRot = 0;
        model.rightLeg.x = -1.9f;
        model.rightLeg.z = 0;
        model.leftLeg.x = 1.9f;
        model.leftLeg.z = 0;
        for (ModelPart part : new ModelPart[] {model.head, model.hat, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg}) {
            part.xScale = part.yScale = part.zScale = 1;
        }
    }

    // Vanilla never resets these z offsets, and every player shares one model, so undo them for the next player drawn.
    private static void unshift(HumanoidModel<?> model) {
        if (!SHIFTED.remove(model)) {
            return;
        }
        model.body.z = 0;
        model.head.z = 0;
        // nor the x of the head, body and legs (a pose that turns the hips moves them)
        model.head.x = 0;
        model.body.x = 0;
        model.rightLeg.x = -1.9f;
        model.leftLeg.x = 1.9f;
        // (a hand-made animation may have scaled parts; the model is shared by everyone drawn with it)
        for (ModelPart part : new ModelPart[] {model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg}) {
            part.xScale = part.yScale = part.zScale = 1;
        }
        model.hat.copyFrom(model.head);
        // The attack swing sets the arm z itself.
        if (model.attackTime <= 0) {
            model.rightArm.z = 0;
            model.leftArm.z = 0;
        }
    }

    // Two-handed idle/walk hold for Playful Cloud: Staff 2 is held across the front of the body with both hands.
    private static boolean wantsPlayfulCloudIdle(LivingEntity entity, HumanoidModel<?> model, float ageInTicks) {
        return ageInTicks != 0
                && com.starkinhon.battlegroundsmod.item.PlayfulCloudItem.held(entity)
                && entity.isAlive()
                && !entity.isPassenger()
                && !entity.isUsingItem()
                && !entity.isFallFlying()
                && !entity.isVisuallySwimming()
                && !entity.isSleeping()
                && model.attackTime <= 0;
    }

    private static void applyPlayfulCloudTwoHandIdle(LivingEntity entity, HumanoidModel<?> model, float ageInTicks) {
        float breathe = (float) Math.sin(ageInTicks * 0.09f) * 0.03f;
        float walk = Math.min(1f, entity.walkAnimation.speed(ageInTicks - entity.tickCount));
        float walkBob = (float) Math.sin(entity.walkAnimation.position(ageInTicks - entity.tickCount) * 0.6662f) * 0.08f * walk;

        model.rightArm.xRot = -48f * DEG + breathe + walkBob;
        model.rightArm.yRot = -22f * DEG;
        model.rightArm.zRot = -6f * DEG;

        model.leftArm.xRot = -48f * DEG + breathe + walkBob;
        model.leftArm.yRot = 22f * DEG;
        model.leftArm.zRot = 6f * DEG;

        if (model instanceof net.minecraft.client.model.PlayerModel<?> pm) {
            pm.rightSleeve.copyFrom(model.rightArm);
            pm.leftSleeve.copyFrom(model.leftArm);
        }
        WRIST.remove(entity.getId());
    }

    private static void blendPlayfulCloudTwoHandIdle(LivingEntity entity, HumanoidModel<?> model, float ageInTicks, float weight) {
        float breathe = (float) Math.sin(ageInTicks * 0.09f) * 0.03f;
        model.rightArm.xRot += (-48f * DEG + breathe) * weight;
        model.rightArm.yRot += (-22f * DEG) * weight;
        model.rightArm.zRot += (-6f * DEG) * weight;

        model.leftArm.xRot += (-48f * DEG + breathe) * weight;
        model.leftArm.yRot += (22f * DEG) * weight;
        model.leftArm.zRot += (6f * DEG) * weight;

        if (model instanceof net.minecraft.client.model.PlayerModel<?> pm) {
            pm.rightSleeve.copyFrom(model.rightArm);
            pm.leftSleeve.copyFrom(model.leftArm);
        }
    }
}
