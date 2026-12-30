// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.HashMap;
import java.util.Map;

import org.joml.Matrix4fStack;
import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShigPele;
import com.starkinhon.battlegroundsmod.fx.ModParticles;
import com.starkinhon.battlegroundsmod.skill.HakaiSpec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

// Killed by fire (Katon, Meteoro): the body chars black where it stands, then crumbles to ash from the head down and
// the wind carries it off. Vanilla's death (falling over, turning red) is skipped; the body is drawn here instead,
// through the souls_ash shader, and keeps being drawn after the game has removed the entity.
// The Hakai (bills.hakai.json) uses the same body in its own style: it lights up white with purple veins and breaks
// into purple sparks, drawn here too (sparks()), stateless: every spark is a function of its seed and the time.
public final class AshDeath {
    private static final int BURN_TICKS = 12;
    private static final int CRUMBLE_START = 14;
    private static final int CRUMBLE_END = 58;
    private static final int END = 62;

    // Timing in ticks from start: the body lights up (burn), falls apart from crumbleStart to crumbleEnd, and is kept
    // hidden until end. hakai: null for fire; else the Hakai's look.
    private record Ash(LivingEntity entity, long start, float windYaw, int burn, int crumbleStart, int crumbleEnd, int end, Hakai hakai, boolean stone,
            Decay decay) {
    }

    // Shigaraki's Decadência (client/fx/shig): dries grey and cracks from the touch (local to the feet) at speed blocks a
    // second for ticks; if it dies of it, it crumbles to dust from the touch out (crumbleStart..crumbleEnd).
    private record Decay(float tx, float ty, float tz, float speed, int ticks) {
    }

    private record Hakai(int sparks, float rise, float wind, float[] color, float[] white) {
    }

    // how fast a body killed by the Decadência falls apart, from the touch out (blocks a second; souls_ash, style 3)
    private static final double DESFAZ = 2.8;

    private static final Map<Integer, Ash> ASHES = new HashMap<>();
    // the bodies exorcised (the Jujutsu curses, style 4): darken, then evaporate from the top down (CurseVapor)
    private static final java.util.Set<Integer> EXORCISED = new java.util.HashSet<>();
    private static MultiBufferSource.BufferSource buffers;
    private static final java.util.Set<Integer> BROKEN = new java.util.HashSet<>();
    private static boolean drawing;

    private AshDeath() {
    }

    public static void start(int entityId) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || FxShaders.ash == null || FxShaders.flat() || ASHES.containsKey(entityId)) {
            return;
        }
        if (minecraft.level.getEntity(entityId) instanceof LivingEntity living) {
            if (living instanceof com.starkinhon.battlegroundsmod.animal.jjmob.JjMob) {
                // a curse has its own death (it falls, then evaporates: startExorcize); a fire kill burning it to ash
                // took its place and blocked it, so three curses killed by a Katon crumbled standing (test R5)
                return;
            }
            ASHES.put(entityId, new Ash(living, ScreenFx.now(), (float) (FxWorld.hash(entityId, 1, 3) * Math.PI * 2), BURN_TICKS, CRUMBLE_START,
                    CRUMBLE_END, END, null, false, null));
        }
    }

    // Erased by the Hakai. Plays even without the body shader (a shader pack): the body then just goes, the sparks stay.
    // The body is kept hidden a while after it is gone, so the kill's vanilla death never shows.
    public static void startHakai(int entityId, boolean awakened) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !(minecraft.level.getEntity(entityId) instanceof LivingEntity living)) {
            return;
        }
        HakaiSpec.Desintegrar d = HakaiSpec.get(awakened).desintegrar();
        int burn = Math.max(1, d.brilhoTicks());
        int crumbleEnd = burn + Math.max(1, d.duracaoTicks());
        Hakai look = new Hakai(Math.max(0, d.faiscas()), (float) d.subida(), (float) d.vento(), FxDraw.rgb(FxDraw.parse(d.cor(), 0x9B30FF)),
                FxDraw.rgb(FxDraw.parse(d.cor2(), 0xFFFFFF)));
        ASHES.put(entityId, new Ash(living, ScreenFx.now(), (float) (FxWorld.hash(entityId, 1, 3) * Math.PI * 2), burn, burn, crumbleEnd,
                crumbleEnd + 40, look, false, null));
    }

    // Turned to stone for `ticks` (Vegeta's Explosao Final, alive): the rock climbs from the feet in 1.2 s, the cracks
    // light up in the last second and the stone bursts into pieces. Needs the body shader; without it nothing shows.
    public static void startStone(int entityId, int ticks) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || FxShaders.ash == null || FxShaders.flat() || !(minecraft.level.getEntity(entityId) instanceof LivingEntity living)) {
            com.starkinhon.battlegroundsmod.BattlegroundsMod.LOGGER.warn("Stone body skipped for entity {}: level {}, ash shader {}, flat {}, entity {}", entityId,
                    minecraft.level != null, FxShaders.ash != null, FxShaders.flat(), minecraft.level == null ? null : minecraft.level.getEntity(entityId));
            return;
        }
        int end = Math.max(30, ticks);
        ASHES.put(entityId, new Ash(living, ScreenFx.now(), 0, 24, end - 20, end, end, null, true, null));
    }

    // Shigaraki's Decadência on a living body: grey and cracked from the touch, spreading over ticks; it gets its colour
    // back after (decayOver) unless it dies of it (decayDied: it crumbles to dust from the touch out).
    public static void startDecay(int entityId, Vec3 touch, float speed, int ticks) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || FxShaders.ash == null || FxShaders.flat() || !(minecraft.level.getEntity(entityId) instanceof LivingEntity living)) {
            return;
        }
        Vec3 l = touch.subtract(living.position());
        int far = 1 << 20;
        ASHES.put(entityId, new Ash(living, ScreenFx.now(), 0, ticks, far, far + 1, ticks + 400, null, false,
                new Decay((float) l.x, (float) l.y, (float) l.z, speed, ticks)));
    }

    public static void decayDied(int entityId) {
        Ash a = ASHES.get(entityId);
        if (a == null || a.decay() == null) {
            return;
        }
        int age = (int) (ScreenFx.now() - a.start());
        ASHES.put(entityId, new Ash(a.entity(), a.start(), a.windYaw(), a.burn(), age, age + 30, age + 36, null, false, a.decay()));
        if (ShigPele.on()) {
            Decay d = a.decay();
            ShigPele.desfaz(a.entity(), a.entity().position().add(d.tx(), d.ty(), d.tz()), DESFAZ);
        }
    }

    // Lived through it: the grey fades back over a second.
    public static void decayOver(int entityId) {
        Ash a = ASHES.get(entityId);
        if (a == null || a.decay() == null || a.crumbleStart() < (1 << 20)) {
            return;
        }
        int age = (int) (ScreenFx.now() - a.start());
        ASHES.put(entityId, new Ash(a.entity(), a.start(), a.windYaw(), a.burn(), a.crumbleStart(), a.crumbleEnd(), age + 20, null, false, a.decay()));
    }

    // Died of something else while drying, or left the world: the Decadência lets go of the body at once, so the normal
    // death (or the removal) shows instead of a grey body held standing until the effect's time runs out.
    public static void decayRelease(int entityId) {
        Ash a = ASHES.get(entityId);
        if (a != null && decayHolding(a)) {
            ASHES.remove(entityId);
        }
    }

    // A Decadência still on a living body (not crumbling from it: decayDied moves crumbleStart in).
    private static boolean decayHolding(Ash a) {
        return a.decay() != null && a.crumbleStart() >= (1 << 20);
    }

    // The body under a Decadência that is dead or gone without the server's word (a lost packet, an entity removed on
    // this side only): let it go too. A few ticks of grace, so a kill by the Decadência itself still gets its dust
    // (decayDied arrives right after the death).
    private static boolean decayLost(Ash a) {
        LivingEntity e = a.entity();
        return decayHolding(a) && (e.isRemoved() || e.isDeadOrDying() && e.deathTime > 5);
    }

    // A curse exorcised (animal/jjmob): its body, already fallen (the 'morte' keeps playing through its renderer),
    // darkens to the curse's indigo black and evaporates from the top down along a ragged edge over ticks, vapour
    // rising off the edge (CurseVapor), as the approved preview's JJFX.patch / JJFX.vapor.
    public static void startExorcize(int entityId, int ticks) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || FxShaders.ash == null || FxShaders.flat() || ASHES.containsKey(entityId)
                || !(minecraft.level.getEntity(entityId) instanceof LivingEntity living)) {
            return;
        }
        int t = Math.max(4, ticks);
        ASHES.put(entityId, new Ash(living, ScreenFx.now(), 0, 1, 0, t, t + 4, null, false, null));
        EXORCISED.add(entityId);
    }

    static boolean hasSparks() {
        for (Ash ash : ASHES.values()) {
            if (ash.hakai() != null) {
                return true;
            }
        }
        return false;
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.isPaused()) {
            if (level == null) {
                ASHES.clear();
            }
            return;
        }
        long now = ScreenFx.now();
        ASHES.values().removeIf(a -> {
            boolean gone = now - a.start() > a.end() || a.entity().level() != level || decayLost(a);
            if (gone) {
                EXORCISED.remove(a.entity().getId());
            }
            if (gone && a.stone() && a.entity().level() == level) {
                burst(level, a.entity());
            }
            return gone;
        });
        for (Ash ash : ASHES.values()) {
            if (ash.decay() != null && ShigPele.on()) {
                continue; // its plates and its dust are the remake's
            } else if (ash.decay() != null) {
                decayDust(level, ash, (int) (now - ash.start()));
            } else if (EXORCISED.contains(ash.entity().getId())) {
                // no particles: the vapour is CurseVapor's volume (Stark 2026-11-14)
            } else if (ash.hakai() == null && !ash.stone()) {
                emit(level, ash, (int) (now - ash.start()));
            }
        }
    }

    // The stone bursting: grey pieces thrown out from the whole body, each its own size and speed.
    private static void burst(ClientLevel level, LivingEntity entity) {
        var random = level.getRandom();
        Vec3 feet = entity.position();
        float height = entity.getBbHeight();
        for (int i = 0; i < 70; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            double r = 0.15 + random.nextDouble() * 0.15;
            double speed = 0.05 + random.nextDouble() * 0.15;
            int gray = 0x60 + random.nextInt(0x40);
            int color = gray << 16 | (int) (gray * 0.96) << 8 | (int) (gray * 0.9);
            level.addParticle(ModParticles.dust(color, 0.6f + random.nextFloat() * 1.4f, 20 + random.nextInt(25), 0.92f), feet.x + Math.cos(a) * r,
                    feet.y + 0.1 + random.nextDouble() * height, feet.z + Math.sin(a) * r, Math.cos(a) * speed, 0.05 + random.nextDouble() * 0.15,
                    Math.sin(a) * speed);
        }
    }

    // The Decadência's dust: grey puffs off the edge that crumbles from the touch out.
    private static void decayDust(ClientLevel level, Ash ash, int age) {
        if (age < ash.crumbleStart() || age > ash.crumbleEnd()) {
            return;
        }
        LivingEntity entity = ash.entity();
        var random = level.getRandom();
        Decay d = ash.decay();
        float progress = (age - ash.crumbleStart()) / (float) (ash.crumbleEnd() - ash.crumbleStart());
        float front = progress * (entity.getBbHeight() + 1.2f) * 1.25f;
        Vec3 touch = entity.position().add(d.tx(), d.ty(), d.tz());
        for (int i = 0; i < 9; i++) {
            Vec3 dir = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize();
            Vec3 at = touch.add(dir.scale(front * (0.7 + random.nextDouble() * 0.3)));
            if (at.y < entity.getY() || at.y > entity.getY() + entity.getBbHeight() || Math.abs(at.x - entity.getX()) > entity.getBbWidth()
                    || Math.abs(at.z - entity.getZ()) > entity.getBbWidth()) {
                continue;
            }
            int g = 0x80 + random.nextInt(0x30);
            int color = g << 16 | (int) (g * 0.94f) << 8 | (int) (g * 0.86f);
            level.addParticle(ModParticles.dust(color, 0.9f + random.nextFloat() * 1.3f, 26 + random.nextInt(30), 0.94f), at.x, at.y, at.z,
                    0.03 + (random.nextDouble() - 0.5) * 0.04, 0.02 + random.nextDouble() * 0.05, (random.nextDouble() - 0.5) * 0.04);
        }
    }

    // Ash specks and a few embers flaking off the crumbling edge, blown sideways and up.
    private static void emit(ClientLevel level, Ash ash, int age) {
        LivingEntity entity = ash.entity();
        var random = level.getRandom();
        float height = entity.getBbHeight();
        float width = entity.getBbWidth();
        Vec3 feet = entity.position();
        double windX = Mth.cos(ash.windYaw());
        double windZ = Mth.sin(ash.windYaw());
        if (age < CRUMBLE_START) {
            // Still burning: smoke rising off the charred body.
            for (int i = 0; i < 2; i++) {
                level.addParticle(ModParticles.smoke(), feet.x + (random.nextDouble() - 0.5) * width, feet.y + random.nextDouble() * height,
                        feet.z + (random.nextDouble() - 0.5) * width, windX * 0.02, 0.04, windZ * 0.02);
            }
            return;
        }
        if (age > CRUMBLE_END) {
            return;
        }
        float progress = (age - CRUMBLE_START) / (float) (CRUMBLE_END - CRUMBLE_START);
        double front = feet.y + height * Mth.clamp(1.05 - progress * 1.35, 0, 1);
        for (int i = 0; i < 10; i++) {
            double x = feet.x + (random.nextDouble() - 0.5) * width * 1.1;
            double y = front + (random.nextDouble() - 0.5) * height * 0.18;
            double z = feet.z + (random.nextDouble() - 0.5) * width * 1.1;
            double speed = 0.05 + random.nextDouble() * 0.09;
            int gray = 0x18 + random.nextInt(0x28);
            boolean ember = random.nextFloat() < 0.18f;
            int color = ember ? 0xFF6A1A : gray << 16 | (int) (gray * 0.92) << 8 | (int) (gray * 0.85);
            level.addParticle(ModParticles.dust(color, ember ? 0.5f : 0.8f + random.nextFloat() * 0.9f, 30 + random.nextInt(30), 0.97f),
                    x, y, z, windX * speed + (random.nextDouble() - 0.5) * 0.03, 0.015 + random.nextDouble() * 0.04,
                    windZ * speed + (random.nextDouble() - 0.5) * 0.03);
        }
    }

    // The Hakai's light, drawn with the other world effects (additive, into the bloom): a purple glow around the body
    // while it lights up, a flash of sparks thrown out when it starts, then the body breaking into sparks along the
    // crumbling edge. Each spark is born white-hot where the edge passes, rises and drifts on the wind, cooling to purple
    // and twinkling out. Particles already loose stay in the world: only the birth point follows the body.
    static void sparks(Vec3 camera, double now, float partial) {
        for (Ash ash : ASHES.values()) {
            Hakai look = ash.hakai();
            if (look == null) {
                continue;
            }
            LivingEntity entity = ash.entity();
            double age = now - ash.start();
            Vec3 feet = entity.getPosition(partial);
            if (feet.distanceToSqr(camera) > 120 * 120) {
                continue;
            }
            float height = entity.getBbHeight();
            float width = entity.getBbWidth();
            Vector3f base = feet.subtract(camera).toVector3f();
            int seed = entity.getId() * 31 + (int) ash.start();
            float span = ash.crumbleEnd() - ash.crumbleStart();
            float burn = (float) Mth.clamp(age / ash.burn(), 0, 1);
            float progress = (float) Mth.clamp((age - ash.crumbleStart()) / span, 0, 1);
            float windX = Mth.cos(ash.windYaw());
            float windZ = Mth.sin(ash.windYaw());

            // Glow around the body, strongest as it lights up, going with it.
            if (age < ash.crumbleEnd()) {
                float glow = burn * (1 - progress * progress);
                Vector3f middle = new Vector3f(base).add(0, height * 0.5f * (1 - progress * 0.6f), 0);
                FxDraw.billboard(middle, height * 2.2f, 0, FxDraw.SOFT, 0.15f, look.color(), glow * 0.55f, true);
                FxDraw.billboard(middle, height * 1.1f, 0, FxDraw.SOFT, 0.7f, look.white(), glow * 0.35f, true);
                if (progress > 0) {
                    // The edge itself, a band of light running down the body.
                    float front = height * Mth.clamp(1.05f - progress * 1.35f, 0, 1);
                    Vector3f edge = new Vector3f(base).add(0, front, 0);
                    FxDraw.billboard(edge, width * 2.6f, 0, FxDraw.SOFT, 0.6f, look.color(), 0.6f * (1 - progress * 0.5f), true);
                }
            }

            // The flash of sparks thrown out when it starts.
            int burst = Math.max(0, look.sparks() / 8);
            for (int k = 0; k < burst; k++) {
                float life = 10 + 10 * FxWorld.hash(seed, k, 41);
                float s = (float) age;
                if (s >= life) {
                    continue;
                }
                Vector3f out = FxWorld.sphere(seed + 7, k);
                float reach = (1.2f + 2.2f * FxWorld.hash(seed, k, 42)) * FxWorld.easeOut(s / life);
                Vector3f at = new Vector3f(out).mul(reach).add(base).add(0, height * 0.55f, 0);
                float k01 = s / life;
                float size = 0.12f * (1 - k01) + 0.03f;
                FxDraw.billboard(at, size, 0, FxDraw.SOFT, 0.85f, FxDraw.mix(look.white(), look.color(), Math.min(1, k01 * 2)), 1 - k01, true);
            }

            // The body breaking into sparks along the edge.
            for (int k = 0; k < look.sparks(); k++) {
                float born = ash.crumbleStart() + FxWorld.hash(seed, k, 1) * span - 2;
                // A slower crumble keeps its sparks around longer too.
                float life = (18 + 34 * FxWorld.hash(seed, k, 2)) * Mth.clamp(span / 40f, 1, 1.6f);
                float s = (float) (age - born);
                if (s < 0 || s >= life) {
                    continue;
                }
                float u = (born - ash.crumbleStart()) / span;
                float y0 = height * Mth.clamp(1.05f - u * 1.35f, 0, 1) + (FxWorld.hash(seed, k, 3) - 0.5f) * height * 0.12f;
                float a = FxWorld.hash(seed, k, 4) * Mth.TWO_PI;
                float r = width * 0.55f * Mth.sqrt(FxWorld.hash(seed, k, 5));
                float x0 = Mth.cos(a) * r;
                float z0 = Mth.sin(a) * r;
                float speed = 0.6f + 0.8f * FxWorld.hash(seed, k, 6);
                float rise = look.rise() * speed * s * (1 - 0.35f * s / life);
                float drift = look.wind() * 0.018f * speed * s * s / (1 + s * 0.04f);
                float swirl = 0.15f * Mth.sin(s * 0.25f + k);
                Vector3f at = new Vector3f(base).add(x0 + windX * drift + swirl * -windZ, Math.max(0, y0) + rise, z0 + windZ * drift + swirl * windX);
                float k01 = s / life;
                float twinkle = 0.55f + 0.45f * Mth.sin(s * 0.9f + FxWorld.hash(seed, k, 7) * 6.28f);
                float size = (0.05f + 0.1f * FxWorld.hash(seed, k, 8)) * (1 - 0.6f * k01);
                float[] color = FxDraw.mix(look.white(), look.color(), Math.min(1, s / 6));
                float opacity = Math.min(1, s / 1.5f) * (1 - k01 * k01) * twinkle;
                if (k % 9 == 0) {
                    // Now and then a bigger glint with four little rays.
                    FxDraw.billboard(at, size * 3.2f, 0, FxDraw.FLARE, 4 / 32f, color, opacity * 0.9f, true);
                }
                FxDraw.billboard(at, size, 0, FxDraw.SOFT, 0.85f, color, opacity, true);
            }
        }
    }

    // While its ash plays, the vanilla body is hidden (it would tilt over and flash red).
    public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
        if (!drawing && ASHES.containsKey(event.getEntity().getId()) && ASHES.get(event.getEntity().getId()).entity() == event.getEntity()) {
            event.setCanceled(true);
        }
    }

    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != FxShaders.bodyStage() || ASHES.isEmpty() || FxShaders.ash == null || FxShaders.flat()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
        Vec3 camera = event.getCamera().getPosition();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double now = ScreenFx.now() + partial;
        ShaderInstance shader = FxShaders.ash;
        if (buffers == null) {
            buffers = MultiBufferSource.immediate(new ByteBufferBuilder(262144));
        }

        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        drawing = true;
        try {
            for (Ash ash : ASHES.values()) {
                LivingEntity entity = ash.entity();
                double age = now - ash.start();
                if (age > ash.crumbleEnd() + 2) {
                    continue;
                }
                Vec3 at = entity.getPosition(partial);
                if (at.distanceToSqr(camera) > 160 * 160 || (entity == minecraft.player && minecraft.options.getCameraType().isFirstPerson())) {
                    continue;
                }
                float burn = (float) Mth.clamp(age / ash.burn(), 0, 1);
                float progress = (float) Mth.clamp((age - ash.crumbleStart()) / (ash.crumbleEnd() - ash.crumbleStart()), 0, 1);
                if (ash.stone()) {
                    burn = burn * burn * (3 - 2 * burn);
                }
                Vec3 rel = at.subtract(camera);
                shader.safeGetUniform("AshOrigin").set((float) rel.x, (float) rel.y, (float) rel.z);
                boolean exorcised = EXORCISED.contains(entity.getId());
                // an exorcised curse lies on the ground by then: its edge runs over the body as it lies
                shader.safeGetUniform("AshHeight").set(exorcised ? CurseVapor.lyingHeight(entity.getBbHeight()) : entity.getBbHeight());
                shader.safeGetUniform("Burn").set(burn);
                shader.safeGetUniform("Progress").set(progress);
                shader.safeGetUniform("Style").set(exorcised ? 4f : ash.decay() != null ? 3f : ash.stone() ? 2f : ash.hakai() != null ? 1f : 0f);
                if (exorcised || ash.decay() != null) {
                    // its light where it lies, so a curse dying at night is not lit up (the shader has no lightmap)
                    int packed = dispatcher.getPackedLightCoords(entity, partial);
                    float sky = net.minecraft.client.renderer.LightTexture.sky(packed) / 15f;
                    float block = net.minecraft.client.renderer.LightTexture.block(packed) / 15f;
                    float bright = Math.max(block, sky * minecraft.level.getSkyDarken(partial));
                    shader.safeGetUniform("Bright").set(0.08f + 0.92f * bright);
                }
                if (ash.decay() != null) {
                    Decay d = ash.decay();
                    float front = (float) (age / 20.0 * d.speed());
                    float back = (float) Mth.clamp((age - (ash.end() - 20)) / 20.0, 0, 1);
                    shader.safeGetUniform("Touch").set(d.tx(), d.ty(), d.tz());
                    shader.safeGetUniform("Front").set(front);
                    shader.safeGetUniform("Recover").set(ash.crumbleStart() < (1 << 20) ? 0f : back);
                }
                if (ash.hakai() != null) {
                    float[] c = ash.hakai().color();
                    float[] w = ash.hakai().white();
                    shader.safeGetUniform("GlowColor").set(c[0], c[1], c[2]);
                    shader.safeGetUniform("EdgeColor").set(w[0], w[1], w[2]);
                }
                draw(dispatcher, entity, rel, partial);
                buffers.endBatch();
                if (exorcised) {
                    CurseVapor.draw(rel, entity.getBbWidth(), entity.getBbHeight(), progress, now / 20.0);
                }
            }
        } finally {
            drawing = false;
            ASHES.keySet().removeAll(BROKEN);
            BROKEN.clear();
            RenderSystem.restoreProjectionMatrix();
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
    }

    // The entity's normal model, standing, every part redirected to the ash shader with its own texture.
    @SuppressWarnings("unchecked")
    private static void draw(EntityRenderDispatcher dispatcher, LivingEntity entity, Vec3 rel, float partial) {
        ResourceLocation skin;
        try {
            skin = ((EntityRenderer<Entity>) dispatcher.getRenderer(entity)).getTextureLocation(entity);
        } catch (RuntimeException e) {
            return;
        }
        MultiBufferSource ash = type -> {
            ResourceLocation texture = FxRenderTypes.textureOf(type);
            if (texture == null) {
                texture = skin;
            }
            String path = texture.getPath();
            // Only the body and what it wears: no shadow, fire overlay, enchant glint or name tag.
            // dynamic/: a skin made at runtime (the Customizable Player Models skin is one): without it a CPM player's stone
            // body was thrown away whole and he went invisible (Stark 2026-11-28, Explosão Final).
            if (!(path.startsWith("textures/") || path.startsWith("skins/") || path.startsWith("dynamic/")) || path.contains("shadow") || path.contains("glint")
                    || path.contains("atlas")) {
                // A new one each time: an enchanted item in the hand (the Livro das Almas) asks for its glint and its
                // own buffer and joins the two, and the game refuses joining one buffer to itself ("Duplicate
                // delegates"), which threw the whole stone body away.
                return new Nothing();
            }
            return buffers.getBuffer(FxRenderTypes.ash(texture));
        };
        int deathTime = entity.deathTime;
        int hurtTime = entity.hurtTime;
        entity.deathTime = 0;
        entity.hurtTime = 0;
        // No shadow: with Sodium/Iris installed the blob shadow under the feet reached this redirect with the body's own
        // texture and showed the whole skin flat on the ground (Stark 2026-11-26, Decadência and Hakai on the dummies).
        dispatcher.setRenderShadow(false);
        try {
            dispatcher.render(entity, rel.x, rel.y, rel.z, Mth.lerp(partial, entity.yRotO, entity.getYRot()), partial, new PoseStack(), ash,
                    0xF000F0);
        } catch (RuntimeException e) {
            // A renderer that can't be drawn this way: let vanilla draw it from now on.
            com.starkinhon.battlegroundsmod.BattlegroundsMod.LOGGER.warn("Ash/stone body of {} can't be drawn; vanilla draws it", entity, e);
            BROKEN.add(entity.getId());
        } finally {
            dispatcher.setRenderShadow(true);
            entity.deathTime = deathTime;
            entity.hurtTime = hurtTime;
        }
    }

    private static final class Nothing implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    }
}
