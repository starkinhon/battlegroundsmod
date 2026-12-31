// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.starkinhon.battlegroundsmod.client.fx.ult.RingueCena;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain;
import com.starkinhon.battlegroundsmod.skill.DominioSpec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// Itadori's Expansão de Domínio (power/powers/sub/jj/ItadoriDomain), a boxing ring (Stark 2026-12-31):
// - out in the world: the black dome closing round him with a pale blue rim (it stands, dimmer, while it waits on those
//   running), then the smooth black ball while it is open.
// - inside (its space above the world): the ring in the dark, put together piece by piece (client/fx/ult/RingueCena), and the
//   people in its light; the ropes throw the local player back.
// - the end (it closes, or Gojo or Sukuna break it in the Duelo de Expansões): it breaks like glass, Gojo's way
//   (DomainGlass): cracks run out of one point, then it shatters into pieces that fly, fall and bounce (Stark 2026-11-28).
// Everything is in the domain's frame: his feet at 0, facing +z, y up (localToRel turns it into the world).
public final class ItadoriDomainScene {
    private static final double RD = ItadoriDomain.RADIUS;
    private static final class Dom {
        final int caster;
        final Vec3 center;
        final Vec3 arena;
        float yaw;
        final double start;
        double openAt = -1;
        double closeAt = -1;
        double goneAt = -1;
        boolean part;
        final RingueCena.Estado ringue = new RingueCena.Estado();

        Dom(int caster, Vec3 center, float yaw, double start) {
            this.caster = caster;
            this.center = center;
            this.yaw = yaw;
            this.start = start;
            this.arena = DominioSpec.arena(Minecraft.getInstance().level, center);
        }
    }

    private record Shatter(Vec3 center, double radius, double start) {
    }

    // How long the cracks run before it shatters, when it closes and when a stronger domain breaks it; how long the
    // pieces last after.
    private static final double CLOSE_CRACK = 12, BREAK_CRACK = 4, GLASS_LIFE = 52;

    // The dome breaking like glass, on its own (the domain itself may be gone while the pieces still fall).
    private static final class Glass {
        final int caster;
        final Vec3 center;
        final Vec3 arena;
        final double radius;
        final double start;
        final double crack;
        DomainGlass pattern;
        int played;

        Glass(int caster, Vec3 center, Vec3 arena, double radius, double start, double crack) {
            this.caster = caster;
            this.center = center;
            this.arena = arena;
            this.radius = radius;
            this.start = start;
            this.crack = crack;
        }
    }

    private static final List<Dom> DOMS = new ArrayList<>();
    private static final List<Shatter> SHATTERS = new ArrayList<>();
    private static final List<Glass> GLASS = new ArrayList<>();
    private static VertexBuffer simples;

    private ItadoriDomainScene() {
    }

    // ---------- from the server ----------

    public static void event(int caster, Vec3 center, Vec3 dir, float a, float b) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        double now = now();
        int mode = Math.round((float) dir.y);
        Dom d = find(caster);
        switch (mode) {
            case ItadoriDomain.M_SIGN -> {
                if (d != null) {
                    DOMS.remove(d);
                }
                DOMS.add(new Dom(caster, center, (float) dir.x, now - b));
            }
            case ItadoriDomain.M_OPEN -> {
                if (d == null) {
                    d = new Dom(caster, center, (float) dir.x, now - b);
                    DOMS.add(d);
                }
                d.openAt = now;
                d.part = dir.z > 0.5;
                d.yaw = (float) dir.x;
            }
            case ItadoriDomain.M_CLOSE -> {
                if (d != null && d.closeAt < 0) {
                    d.closeAt = now;
                    d.ringue.fecha = d.openAt < 0 ? -1 : (float) (now - d.openAt) / 20;
                }
                if (d == null || d.closeAt == now) {
                    double r = d == null ? RD : d.openAt >= 0 ? RD : Math.max(1, ItadoriDomain.waveRadius(now - d.start));
                    breakGlass(caster, d == null ? center : d.center, d == null ? DominioSpec.arena(mc.level, center) : d.arena, r, now, CLOSE_CRACK);
                }
            }
            case ItadoriDomain.M_COUNT -> {
                if (d != null && d.openAt >= 0) {
                    RingueCena.Estado r = d.ringue;
                    float at = (float) (now - d.openAt) / 20;
                    int n = Math.round((float) dir.z);
                    if (n == ItadoriDomain.N_GLOVES) {
                        r.luvas.put(Math.round(a), at + ItadoriDomain.GLOVES_LEAD / 20f);
                    } else if (n == ItadoriDomain.N_HELD) {
                        r.preso = at;
                    } else if (n == ItadoriDomain.N_LOOSE) {
                        r.solto = at;
                    } else {
                        r.caido = Math.round(a);
                        r.conta = n;
                        r.contaEm = at;
                    }
                }
            }
            case ItadoriDomain.M_GONE -> {
                if (d != null) {
                    d.goneAt = now;
                }
            }
            case ItadoriDomain.M_BREAK -> {
                double r = d == null || d.openAt >= 0 ? RD : Math.max(1, ItadoriDomain.waveRadius(now - d.start));
                if (d != null) {
                    DOMS.remove(d);
                }
                breakGlass(caster, d == null ? center : d.center, d == null ? DominioSpec.arena(mc.level, center) : d.arena, r, now, BREAK_CRACK);
            }
            case ItadoriDomain.M_FAIL -> SHATTERS.add(new Shatter(center.add(0, 1.2, 0), 3, now));
            default -> {
            }
        }
    }

    private static Dom find(int caster) {
        for (Dom d : DOMS) {
            if (d.caster == caster) {
                return d;
            }
        }
        return null;
    }

    public static boolean active() {
        return !DOMS.isEmpty() || !SHATTERS.isEmpty() || !GLASS.isEmpty();
    }

    public static void clear() {
        lit = null;
        DOMS.clear();
        SHATTERS.clear();
        GLASS.clear();
    }

    private static void breakGlass(int caster, Vec3 center, Vec3 arena, double radius, double now, double crack) {
        GLASS.removeIf(g -> g.caster == caster);
        GLASS.add(new Glass(caster, center, arena, radius, now, crack));
    }

    private static double now() {
        return ScreenFx.now() + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }

    // ---------- the light up there ----------

    // The arena is above the build height, where the Mine's light is 0: everything drawn with the world's light there
    // (thrown items, name tags, damage numbers, arrows) went black (Stark 2026-11-28). The open domain's arena (x, y, z),
    // read by the light mixins (EntityRendererMixin, LevelRendererMixin) from any thread, so it is a plain array swapped
    // whole.
    private static volatile double[] lit;

    // Full light at this point: it is in an open Itadori domain's space.
    public static boolean litAt(double x, double y, double z) {
        double[] a = lit;
        if (a == null) {
            return false;
        }
        double dx = x - a[0], dz = z - a[2];
        return y > a[1] - 40 && y < a[1] + 80 && dx * dx + dz * dz < (RD + 24) * (RD + 24);
    }

    // ---------- every tick: the floor under the local player ----------

    public static void tick() {
        if (DOMS.isEmpty() && SHATTERS.isEmpty() && GLASS.isEmpty()) {
            lit = null;
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        double now = ScreenFx.now();
        SHATTERS.removeIf(s -> now - s.start > 40);
        GLASS.removeIf(g -> now - g.start > g.crack + GLASS_LIFE || mc.level == null);
        double[] open = null;
        Iterator<Dom> it = DOMS.iterator();
        while (it.hasNext()) {
            Dom d = it.next();
            if ((d.goneAt >= 0 && now > d.goneAt + 4) || now - d.start > 20 * 60 * 2 || mc.level == null) {
                it.remove();
                continue;
            }
            if (d.openAt >= 0 && d.goneAt < 0 && open == null) {
                open = new double[]{d.arena.x, d.arena.y, d.arena.z};
            }
            if (d.openAt >= 0 && d.goneAt < 0 && mc.player != null) {
                floor(d, mc.player);
            }
        }
        double[] was = lit;
        if (open == null ? was != null : was == null || was[0] != open[0] || was[1] != open[1] || was[2] != open[2]) {
            lit = open;
        }
    }

    // The ring has no blocks: its canvas holds the local player up, so they walk and jump as on the ground, and the ropes give in
    // and throw them back (ItadoriDomain.ropes, the same the server does to mobs).
    private static void floor(Dom d, LocalPlayer player) {
        Vec3 pos = player.position();
        if (!nearArena(d, pos)) {
            return;
        }
        double y = d.arena.y;
        if (pos.y <= y + 0.001 && pos.y > y - 2.5) {
            if (player.getAbilities().flying) {
                player.getAbilities().flying = false;
            }
            player.setPos(pos.x, y, pos.z);
            Vec3 v = player.getDeltaMovement();
            player.setDeltaMovement(v.x, Math.max(0, v.y), v.z);
            player.setOnGround(true);
            player.resetFallDistance();
        }
        double top = y + ItadoriDomain.CEILING - player.getBbHeight();
        if (player.getY() > top && player.getY() < top + 40) {
            player.setPos(player.getX(), top, player.getZ());
            Vec3 v = player.getDeltaMovement();
            player.setDeltaMovement(v.x, Math.min(0, v.y), v.z);
        }
        Vec3[] rope = ItadoriDomain.ropes(d.arena, d.yaw, player.position(), player.getDeltaMovement(), player.getBbWidth(), player.onGround());
        if (rope != null) {
            player.setPos(rope[0].x, player.getY(), rope[0].z);
            player.setDeltaMovement(rope[1]);
        }
    }

    private static boolean nearArena(Dom d, Vec3 p) {
        double dx = p.x - d.arena.x, dz = p.z - d.arena.z;
        return p.y > d.arena.y - 40 && p.y < d.arena.y + 80 && dx * dx + dz * dz < (RD + 24) * (RD + 24);
    }

    // The domain this camera is inside of (open, its space round the camera).
    private static Dom insideNow(Vec3 camera) {
        for (Dom d : DOMS) {
            if (d.openAt >= 0 && d.goneAt < 0 && nearArena(d, camera)) {
                return d;
            }
        }
        return null;
    }

    public static boolean inside() {
        if (DOMS.isEmpty()) {
            return false;
        }
        return insideNow(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()) != null;
    }

    // Seconds since the ring the local player is in began to come together, -1 = in none.
    public static double ring() {
        LocalPlayer player = Minecraft.getInstance().player;
        Dom d = DOMS.isEmpty() || player == null ? null : insideNow(player.position());
        return d == null ? -1 : (now() - d.openAt) / 20;
    }

    private static Matrix4f localToRel(Vec3 origin, float yaw, Vec3 camera) {
        Vec3 o = origin.subtract(camera);
        return new Matrix4f().translation((float) o.x, (float) o.y, (float) o.z).rotateY(-yaw * Mth.DEG_TO_RAD);
    }

    // ---------- inside: the ring, the people ----------

    // Called at the end of the level before the effects (FxWorld): the ring in place of the world.
    public static void backdrop(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        Dom d = insideNow(camera);
        if (d == null) {
            return;
        }
        double now = now();
        List<LivingEntity> fighters = new ArrayList<>();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof LivingEntity living && living.isAlive() && nearArena(d, e.position())) {
                fighters.add(living);
            }
        }
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.set(event.getModelViewMatrix());
        modelView.mul(localToRel(d.arena, d.yaw, camera));
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        try {
            // all round it black
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.disableBlend();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            Vec3 camL = toLocal(d, camera);
            float e = 300;
            float cx = (float) camL.x, cy = (float) camL.y, cz = (float) camL.z;
            float[][] corners = {{-1, -1, -1}, {1, -1, -1}, {1, 1, -1}, {-1, 1, -1}, {-1, -1, 1}, {1, -1, 1}, {1, 1, 1}, {-1, 1, 1}};
            int[][] faces = {{0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7}, {1, 5, 6, 2}, {3, 2, 6, 7}, {4, 5, 1, 0}};
            for (int[] f : faces) {
                for (int i : f) {
                    b.addVertex(cx + corners[i][0] * e, cy + corners[i][1] * e, cz + corners[i][2] * e).setColor(0, 0, 0, 255);
                }
            }
            BufferUploader.drawWithShader(b.buildOrThrow());
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            if (RingueCena.pronto()) {
                float a = (float) (now - d.openAt) / 20;
                RingueCena.quadro(d.ringue, a, new Matrix4f(RenderSystem.getModelViewMatrix()), event.getProjectionMatrix(), toLocal(d, camera), fighters, d.arena, d.yaw, partial);
                RingueCena.fundo(d.ringue, Mth.clamp(30 - (int) Math.floor((now - d.openAt - ItadoriDomain.PLAY) / 20), 0, 30));
            } else {
                if (simples == null) {
                    simples = bake(RingueCena.simples());
                }
                if (simples != null) {
                    RenderSystem.disableCull();
                    simples.bind();
                    simples.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), GameRenderer.getPositionColorShader());
                    VertexBuffer.unbind();
                }
            }
        } finally {
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.restoreProjectionMatrix();
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
        people(event, d, camera, partial, fighters);
    }

    private static Vec3 toLocal(Dom d, Vec3 world) {
        return ItadoriDomain.toLocal(d.arena, d.yaw, world);
    }

    // The people inside, drawn again over the black (Gojo's and Sukuna's way), each in the ring's light where they stand.
    private static void people(RenderLevelStageEvent event, Dom d, Vec3 camera, float partial, List<LivingEntity> fighters) {
        Minecraft mc = Minecraft.getInstance();
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        Entity viewer = event.getCamera().getEntity();
        boolean detached = event.getCamera().isDetached();
        // no world fog on them: the black all round made the far fog (and so the name tags and damage numbers drawn with
        // it) go black inside (Stark 2026-11-28)
        float fogStart = RenderSystem.getShaderFogStart();
        float fogEnd = RenderSystem.getShaderFogEnd();
        net.minecraft.client.renderer.FogRenderer.setupNoFog();
        try {
            dispatcher.setRenderShadow(false);
            for (Entity entity : mc.level.entitiesForRendering()) {
                // everything there, not only the people: thrown items, arrows, stones (the black hid them)
                if (entity.isInvisible() || (entity == viewer && !detached) || !nearArena(d, entity.position())) {
                    continue;
                }
                Vec3 rel = entity.getPosition(partial).subtract(camera);
                float yaw = Mth.rotLerp(partial, entity.yRotO, entity.getYRot());
                dispatcher.render(entity, rel.x, rel.y, rel.z, yaw, partial, new PoseStack(), buffers, 0xF000F0);
                if (RingueCena.pronto()) {
                    float[] c = RingueCena.luz(d.ringue, toLocal(d, entity.getPosition(partial)));
                    RenderSystem.setShaderColor(c[0], c[1], c[2], 1);
                }
                buffers.endBatch();
            }
            RenderSystem.setShaderColor(1, 1, 1, 1);
            if (RingueCena.pronto()) {
                RingueCena.frente(d.ringue, fighters, d.arena, d.yaw, partial);
            }
        } finally {
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShaderFogStart(fogStart);
            RenderSystem.setShaderFogEnd(fogEnd);
            dispatcher.setRenderShadow(true);
            RenderSystem.restoreProjectionMatrix();
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
    }

    // ---------- out in the world: the dome, and the break ----------

    // FxWorld calls this at the end of the level, matrices set to the camera.
    public static void render(Vec3 camera, float partial) {
        if (DOMS.isEmpty() && SHATTERS.isEmpty()) {
            return;
        }
        double now = now();
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        for (Dom d : DOMS) {
            if (d.goneAt >= 0 || (d.openAt >= 0 && nearArena(d, camera))) {
                continue;
            }
            double age = now - d.start;
            double r = ItadoriDomain.waveRadius(age);
            if (r < 0.2) {
                continue;
            }
            // Closing: the dome is whole and dark from outside. While it waits on those running it is dimmer, so they
            // see their way out.
            double a = d.openAt >= 0 ? 0.94 : age < ItadoriDomain.SIGN + ItadoriDomain.WAVE ? 0.9 : 0.55;
            if (d.closeAt >= 0 && now - d.closeAt >= CLOSE_CRACK) {
                // shattered: the glass pieces (glass) take its place
                a = 0;
            }
            if (a <= 0.01) {
                continue;
            }
            modelView.pushMatrix();
            Vec3 o = d.center.subtract(camera);
            modelView.translate((float) o.x, (float) o.y, (float) o.z);
            RenderSystem.applyModelViewMatrix();
            try {
                dome(d.center.subtract(camera).scale(-1), (float) r, (float) a);
            } finally {
                modelView.popMatrix();
                RenderSystem.applyModelViewMatrix();
            }
        }
        for (Shatter s : SHATTERS) {
            double k = (now - s.start) / 34;
            if (k < 0 || k >= 1) {
                continue;
            }
            modelView.pushMatrix();
            Vec3 o = s.center.subtract(camera);
            modelView.translate((float) o.x, (float) o.y, (float) o.z);
            RenderSystem.applyModelViewMatrix();
            try {
                shatter(camera.subtract(s.center), s.radius, k, s.start);
            } finally {
                modelView.popMatrix();
                RenderSystem.applyModelViewMatrix();
            }
        }
    }

    // ---------- the end: it breaks like glass (DomainGlass, Gojo's) ----------

    // FxWorld calls this in the effects' main pass (FxDraw), so the cracks and the edges of the pieces glow.
    public static void glass(Vec3 camera) {
        if (GLASS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        double now = now();
        for (Glass g : GLASS) {
            double t = now - g.start;
            if (t < 0) {
                continue;
            }
            // From up in its space (the ring) it breaks round the arena; out in the world round where he stood.
            double ax = camera.x - g.arena.x, az = camera.z - g.arena.z;
            boolean up = camera.y > g.arena.y - 40 && ax * ax + az * az < (RD + 24) * (RD + 24);
            Vec3 hub = up ? g.arena : g.center;
            float r = (float) (up ? RD : g.radius);
            boolean inside = camera.distanceTo(hub) < r;
            if (g.pattern == null) {
                // It breaks first where this viewer sees it: in front of them from inside, on their side from outside.
                Vector3f impact;
                if (inside) {
                    Vector3f look = mc.gameRenderer.getMainCamera().getLookVector();
                    impact = new Vector3f(look.x, Math.max(look.y, 0) + 0.35f, look.z);
                } else {
                    impact = camera.subtract(hub).toVector3f();
                    impact.y = Math.max(impact.y, r * 0.45f);
                }
                if (impact.lengthSquared() < 1.0E-6f) {
                    impact.set(0, 1, 0);
                }
                g.pattern = new DomainGlass(g.caster * 31 + 4243, impact);
            }
            sounds(g, hub, t, camera.distanceTo(hub) < r + 60);
            Vector3f c = hub.subtract(camera).toVector3f();
            if (t < g.crack) {
                g.pattern.cracks(c, r, (float) t, (float) g.crack, inside);
                continue;
            }
            DomainGlass.Ground ground = (x, z) -> up ? (float) g.arena.y
                    : mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            g.pattern.shards(c, hub, r, (float) (t - g.crack), (float) GLASS_LIFE, inside, false, ground);
        }
    }

    // A crack of glass at each jolt of the cracks (the four of DomainGlass), then it shatters: the sound, the screen.
    private static void sounds(Glass g, Vec3 hub, double t, boolean near) {
        Minecraft mc = Minecraft.getInstance();
        while (g.played < 4 && t >= g.crack * g.played / 4.0) {
            if (near) {
                mc.level.playLocalSound(hub.x, hub.y, hub.z, com.starkinhon.battlegroundsmod.ModSounds.ITADORI_DOM_RACHA.get(),
                        net.minecraft.sounds.SoundSource.PLAYERS, 0.5f + 0.12f * g.played, 1.12f - 0.07f * g.played, false);
            }
            g.played++;
        }
        if (g.played == 4 && t >= g.crack) {
            g.played++;
            if (near) {
                Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
                mc.level.playLocalSound(eye.x, eye.y, eye.z, com.starkinhon.battlegroundsmod.ModSounds.ITADORI_DOM_QUEBRA.get(), net.minecraft.sounds.SoundSource.PLAYERS, 1, 1, false);
                boolean in = eye.distanceTo(hub) < g.radius;
                ScreenFx.fovKick(in ? 12 : 5, 16);
                ScreenFx.warp(hub, (float) g.radius * 1.4f, 0.4f, 30, 0, new Vec3(0, 1, 0), 0xFFFFFF, 0.05f, 16, -1, null, 0);
            }
        }
    }

    private static void premult() {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }

    // The dome (the preview's DOME_F2): black, a pale blue rim where it turns away from the eye.
    private static void dome(Vec3 eye, float r, float alpha) {
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        premult();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        int rings = 24, segs = 48;
        for (int i = 0; i < rings; i++) {
            double t0 = Math.PI * i / rings - Math.PI / 2, t1 = Math.PI * (i + 1) / rings - Math.PI / 2;
            for (int j = 0; j < segs; j++) {
                double p0 = Math.PI * 2 * j / segs, p1 = Math.PI * 2 * (j + 1) / segs;
                domeVert(b, eye, r, t0, p0, alpha);
                domeVert(b, eye, r, t1, p0, alpha);
                domeVert(b, eye, r, t1, p1, alpha);
                domeVert(b, eye, r, t0, p1, alpha);
            }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    private static void domeVert(BufferBuilder b, Vec3 eye, float r, double lat, double lon, float alpha) {
        double nx = Math.cos(lat) * Math.cos(lon), ny = Math.sin(lat), nz = Math.cos(lat) * Math.sin(lon);
        double vx = eye.x - nx * r, vy = eye.y - ny * r, vz = eye.z - nz * r;
        double vl = Math.max(1.0E-4, Math.sqrt(vx * vx + vy * vy + vz * vz));
        double f = Math.abs((nx * vx + ny * vy + nz * vz) / vl);
        double rim = Math.pow(1 - f, 2.5);
        double a = (0.94 + 0.06 * rim) * alpha;
        float cr = (float) (0.35 * rim * 0.8 * a), cg = (float) (0.6 * rim * 0.8 * a), cb = (float) (1.0 * rim * 0.8 * a);
        b.addVertex((float) (nx * r), (float) (ny * r), (float) (nz * r)).setColor(cr, cg, cb, (float) a);
    }

    // The break: the dome in pieces, flying off, turning and falling, fading, a blue light at their edges.
    private static void shatter(Vec3 eye, double radius, double k, double seed) {
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        premult();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        int rings = 10, segs = 20;
        float fade = (float) (1 - sm(0.35, 1, k));
        for (int i = 0; i < rings; i++) {
            double t0 = Math.PI * i / rings - Math.PI / 2, t1 = Math.PI * (i + 1) / rings - Math.PI / 2;
            for (int j = 0; j < segs; j++) {
                double p0 = Math.PI * 2 * j / segs, p1 = Math.PI * 2 * (j + 1) / segs;
                double h = hash(seed + i * 37 + j * 13);
                double tm = (t0 + t1) / 2, pm = (p0 + p1) / 2;
                Vec3 n = new Vec3(Math.cos(tm) * Math.cos(pm), Math.sin(tm), Math.cos(tm) * Math.sin(pm));
                // each piece goes out from the dome, falls, and shrinks a little
                double out = radius * (0.08 + 0.25 * h) * easeOut3(k * 1.4);
                Vec3 c = n.scale(radius + out).add(0, -radius * 0.35 * k * k, 0);
                double shrink = 1 - 0.5 * k;
                double spin = (h - 0.5) * 4 * k;
                float a = fade * (float) (0.75 + 0.25 * h);
                Vec3[] q = {sp(radius, t0, p0), sp(radius, t1, p0), sp(radius, t1, p1), sp(radius, t0, p1)};
                Vec3 mid = n.scale(radius);
                for (Vec3 v : q) {
                    Vec3 rel = v.subtract(mid).scale(shrink);
                    rel = rotate(rel, n, spin);
                    Vec3 p = c.add(rel);
                    double edge = Math.min(1, rel.length() / Math.max(0.01, radius * 0.16 * shrink));
                    float glow = (float) (0.55 * edge * (1 - k));
                    b.addVertex((float) p.x, (float) p.y, (float) p.z).setColor(0.35f * glow * a, 0.6f * glow * a, 1f * glow * a, a * 0.92f);
                }
            }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    private static Vec3 rotate(Vec3 v, Vec3 axis, double ang) {
        double c = Math.cos(ang), s = Math.sin(ang);
        return v.scale(c).add(axis.cross(v).scale(s)).add(axis.scale(axis.dot(v) * (1 - c)));
    }

    private static Vec3 sp(double r, double lat, double lon) {
        return new Vec3(r * Math.cos(lat) * Math.cos(lon), r * Math.sin(lat), r * Math.cos(lat) * Math.sin(lon));
    }

    // ---------- the ring in plain colours, for a card that can't take its shaders ----------

    private static VertexBuffer bake(List<float[]> points) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (float[] p : points) {
            b.addVertex(p[0], p[1], p[2]).setColor(p[3], p[4], p[5], 1);
        }
        MeshData mesh = b.build();
        if (mesh == null) {
            return null;
        }
        VertexBuffer vb = new VertexBuffer(VertexBuffer.Usage.STATIC);
        vb.bind();
        vb.upload(mesh);
        VertexBuffer.unbind();
        return vb;
    }

    private static double easeOut3(double x) {
        double t = Math.max(0, Math.min(1, x));
        return 1 - Math.pow(1 - t, 3);
    }

    private static double sm(double a, double b, double x) {
        double u = Math.max(0, Math.min(1, (x - a) / (b - a)));
        return u * u * (3 - 2 * u);
    }

    private static double hash(double n) {
        double s = Math.sin(n * 127.1 + 311.7) * 43758.5453;
        return s - Math.floor(s);
    }
}
