// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4fStack;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexSorting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// Todo's swap (preview todo-shinjuku.html afters.add / AFTER_F, Stark 2026-11-28: "gostei bastante, quero no Todo de
// verdade"): where a body stood before the swap, a copy of it in its pose, pale white with a blue outline, coming apart in
// slices of 1/14 of a block that go each at its own moment, for 0.32 to 0.40 s, drifting a little. The body's own model,
// drawn again where it was through souls_todo_after (the body has already gone to the other place).
public final class TodoAfter {
    private record Ghost(int id, Vec3 pos, Vec3 drift, double born, double life, float seed) {
    }

    private static final List<Ghost> GHOSTS = new ArrayList<>();
    private static MultiBufferSource.BufferSource buffers;

    private TodoAfter() {
    }

    // id's body is copied at pos (its feet before the swap); drift in blocks a second.
    static void add(int id, Vec3 pos, Vec3 drift, float seed) {
        // the preview: life 0.32 + 0.08 * rnd seconds
        GHOSTS.add(new Ghost(id, pos, drift, ScreenFx.now(), (0.32 + 0.08 * seed) * 20, seed * 50));
        if (GHOSTS.size() > 48) {
            GHOSTS.remove(0);
        }
    }

    public static void clear() {
        GHOSTS.clear();
    }

    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != FxShaders.bodyStage() || GHOSTS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double now = ScreenFx.now() + partial;
        GHOSTS.removeIf(g -> now - g.born() > g.life() || now < g.born() - 40);
        ShaderInstance shader = FxShaders.todoAfter;
        if (GHOSTS.isEmpty() || minecraft.level == null || shader == null || FxShaders.flat()) {
            return;
        }
        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
        Vec3 camera = event.getCamera().getPosition();
        if (buffers == null) {
            buffers = MultiBufferSource.immediate(new ByteBufferBuilder(262144));
        }
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        try {
            for (Ghost g : GHOSTS) {
                Entity e = FxAnchor.entity(g.id());
                if (!(e instanceof LivingEntity living) || e.isInvisible()) {
                    continue;
                }
                double age = now - g.born();
                float k = (float) Mth.clamp(age / g.life(), 0, 1);
                Vec3 at = g.pos().add(g.drift().scale(Math.max(0, age) / 20));
                if (at.distanceToSqr(camera) > 128 * 128) {
                    continue;
                }
                Vec3 rel = at.subtract(camera);
                shader.safeGetUniform("A").set(1 - k);
                shader.safeGetUniform("Seed").set(g.seed());
                shader.safeGetUniform("Base").set((float) rel.y);
                draw(dispatcher, living, rel, partial);
                buffers.endBatch();
            }
        } finally {
            RenderSystem.restoreProjectionMatrix();
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
    }

    private static void draw(EntityRenderDispatcher dispatcher, LivingEntity entity, Vec3 rel, float partial) {
        MultiBufferSource after = type -> {
            ResourceLocation texture = FxRenderTypes.textureOf(type);
            if (texture == null) {
                return new Nothing();
            }
            String path = texture.getPath();
            // The body and what it wears (the Customizable Player Models skin is a dynamic/ texture): no shadow, fire,
            // enchant glint or name tag.
            if (!(path.startsWith("textures/") || path.startsWith("skins/") || path.startsWith("dynamic/")) || path.contains("shadow")
                    || path.contains("glint") || path.contains("atlas") || path.contains("font")) {
                return new Nothing();
            }
            return buffers.getBuffer(FxRenderTypes.TODO_AFTER);
        };
        int hurtTime = entity.hurtTime;
        int deathTime = entity.deathTime;
        entity.hurtTime = 0;
        entity.deathTime = 0;
        dispatcher.setRenderShadow(false);
        try {
            dispatcher.render(entity, rel.x, rel.y, rel.z, Mth.lerp(partial, entity.yRotO, entity.getYRot()), partial, new PoseStack(), after,
                    0xF000F0);
        } catch (RuntimeException e) {
            // A renderer that can't be drawn this way just leaves no copy (the rings and the line still show).
        } finally {
            dispatcher.setRenderShadow(true);
            entity.hurtTime = hurtTime;
            entity.deathTime = deathTime;
        }
    }

    // A new one each time it is asked for (an enchanted item joins its glint buffer with its own).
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
