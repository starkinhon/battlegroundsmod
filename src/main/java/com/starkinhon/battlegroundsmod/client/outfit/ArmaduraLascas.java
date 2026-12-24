// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.outfit;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModSounds;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// The pieces of Gilgamesh's armour that broke off (preview src/5cena.js, quebra): each one flies its own way, falls, bounces and
// is gone in about 2 s; the red cloth comes down slowly; a burst of gold chips goes with them. Only for the eyes.
public final class ArmaduraLascas {
    // Triangles that go together, in the camera's space at the moment it broke.
    record Loose(float[] pos, float[] rgb, boolean cloth) {
    }

    private static final class Shard {
        float[] pos, rgb;
        boolean cloth;
        double x, y, z;
        float vx, vy, vz, spin, age, life, phase;
        final Vector3f axis = new Vector3f();
        final Quaternionf turn = new Quaternionf();
    }

    private static final int MAX = 900;
    private static final List<Shard> SHARDS = new ArrayList<>();
    private static final RandomSource RANDOM = RandomSource.createThreadSafe();
    private static final ArmaduraMalha.Brush BRUSH = new ArmaduraMalha.Brush();
    private static MultiBufferSource.BufferSource buffers;
    private static long last;
    private static boolean failed;

    private ArmaduraLascas() {
    }

    static void clear() {
        SHARDS.clear();
    }

    // Splits a piece in its chunks, where the bone has them now.
    static void cut(List<Loose> to, ArmaduraMalha.Piece piece, Matrix4f m) {
        Map<Short, List<Integer>> groups = new HashMap<>();
        for (int t = 0; t < piece.chunk().length; t++) {
            groups.computeIfAbsent(piece.chunk()[t], k -> new ArrayList<>()).add(t);
        }
        for (List<Integer> group : groups.values()) {
            float[] pos = new float[group.size() * 9], rgb = new float[group.size() * 3];
            for (int i = 0; i < group.size(); i++) {
                copy(piece.pos(), piece.rgb(), group.get(i), pos, rgb, i, m);
            }
            to.add(new Loose(pos, rgb, false));
        }
    }

    // The skirt torn in five strips.
    static void cloth(List<Loose> to, float[] from, float[] colors, int cols, Matrix4f m) {
        int each = colors.length / 3 / cols;
        for (int s = 0; s < 5; s++) {
            int a = Math.round(cols * s / 5f) * each, b = Math.round(cols * (s + 1) / 5f) * each;
            float[] pos = new float[(b - a) * 9], rgb = new float[(b - a) * 3];
            for (int t = a; t < b; t++) {
                copy(from, colors, t, pos, rgb, t - a, m);
            }
            to.add(new Loose(pos, rgb, true));
        }
    }

    private static void copy(float[] from, float[] colors, int t, float[] pos, float[] rgb, int i, Matrix4f m) {
        Vector3f v = new Vector3f();
        for (int k = 0; k < 9; k += 3) {
            m.transformPosition(from[t * 9 + k], from[t * 9 + k + 1], from[t * 9 + k + 2], v);
            pos[i * 9 + k] = v.x;
            pos[i * 9 + k + 1] = v.y;
            pos[i * 9 + k + 2] = v.z;
        }
        System.arraycopy(colors, t * 3, rgb, i * 3, 3);
    }

    private static float rr(float a, float b) {
        return a + (b - a) * RANDOM.nextFloat();
    }

    static void burst(LivingEntity who, List<Loose> loose, Vec3 cam, int stage) {
        float tall = who.getBbHeight() / 1.8f;
        for (Loose l : loose) {
            Shard s = shard(l.pos, l.rgb, cam, who);
            s.cloth = l.cloth;
            if (l.cloth) {
                s.vx *= .3f;
                s.vz *= .3f;
                s.vy = rr(.6f, 2.2f);
                s.spin = rr(1, 3);
            }
        }
        // the gold chips
        for (int i = 0; i < 46; i++) {
            float a = rr(0, Mth.TWO_PI), r = rr(.19f, .34f), h = (stage == 1 ? rr(.8f, 1.5f) : rr(.12f, 1.6f)) * tall, c = rr(.016f, .038f);
            float x = (float) (who.getX() - cam.x) + Mth.cos(a) * r, y = (float) (who.getY() - cam.y) + h, z = (float) (who.getZ() - cam.z) + Mth.sin(a) * r;
            Shard s = shard(new float[] {x, y + c, z, x - c, y - c * .6f, z, x + c, y - c * .6f, z}, new float[] {1, .92f, .6f}, cam, who);
            s.vx *= 1.7f;
            s.vy *= 1.7f;
            s.vz *= 1.7f;
            s.life = rr(.4f, .9f);
        }
        who.level().playLocalSound(who.getX(), who.getY() + 1, who.getZ(), ModSounds.GILGAMESH_ACERTA.get(), who.getSoundSource(), 1.1f, stage == 1 ? .85f : .7f, false);
        who.level().playLocalSound(who.getX(), who.getY() + 1, who.getZ(), SoundEvents.ITEM_BREAK, who.getSoundSource(), 1, .6f, false);
    }

    private static Shard shard(float[] pos, float[] rgb, Vec3 cam, LivingEntity who) {
        Shard s = new Shard();
        float cx = 0, cy = 0, cz = 0;
        int n = pos.length / 3;
        for (int i = 0; i < pos.length; i += 3) {
            cx += pos[i] / n;
            cy += pos[i + 1] / n;
            cz += pos[i + 2] / n;
        }
        for (int i = 0; i < pos.length; i += 3) {
            pos[i] -= cx;
            pos[i + 1] -= cy;
            pos[i + 2] -= cz;
        }
        s.pos = pos;
        s.rgb = rgb;
        s.x = cam.x + cx;
        s.y = cam.y + cy;
        s.z = cam.z + cz;
        float dx = (float) (s.x - who.getX()), dz = (float) (s.z - who.getZ()), d = Mth.sqrt(dx * dx + dz * dz);
        if (d < .02f) {
            float a = rr(0, Mth.TWO_PI);
            dx = Mth.cos(a);
            dz = Mth.sin(a);
            d = 1;
        }
        float out = rr(2.5f, 6.5f) / d;
        Vec3 moving = who.getDeltaMovement();
        s.vx = dx * out + rr(-.9f, .9f) + (float) moving.x * 10;
        s.vy = rr(2.2f, 7.8f);
        s.vz = dz * out + rr(-.9f, .9f) + (float) moving.z * 10;
        s.axis.set(rr(-1, 1), rr(-1, 1), rr(-1, 1) + .01f).normalize();
        s.spin = rr(5, 14);
        s.life = rr(1.7f, 2.6f);
        s.phase = rr(0, 6);
        if (SHARDS.size() >= MAX) {
            SHARDS.removeFirst();
        }
        SHARDS.add(s);
        return s;
    }

    private static boolean solid(ClientLevel level, double x, double y, double z) {
        BlockPos at = BlockPos.containing(x, y, z);
        return !level.getBlockState(at).getCollisionShape(level, at).isEmpty();
    }

    private static boolean move(Shard s, ClientLevel level, float dt) {
        s.age += dt;
        if (s.age >= s.life) {
            return false;
        }
        if (s.cloth) {
            s.vy = Math.max(-1.6f, s.vy - 10 * dt);
            s.vx *= 1 - 1.6f * dt;
            s.vz *= 1 - 1.6f * dt;
            s.x += Mth.sin(s.age * 4 + s.phase) * .56f * dt;
        } else {
            s.vy -= 20.6f * dt;
        }
        s.x += s.vx * dt;
        s.z += s.vz * dt;
        s.y += s.vy * dt;
        if (s.vy < 0 && solid(level, s.x, s.y - .03, s.z)) {
            s.y = Math.max(s.y, Mth.floor(s.y - .03) + 1.03);
            s.vy *= -.32f;
            s.vx *= .55f;
            s.vz *= .55f;
            s.spin *= .45f;
            if (s.vy < .75f) {
                s.vy = 0;
                s.spin = 0;
            }
        }
        if (s.spin != 0) {
            s.turn.premul(new Quaternionf().rotationAxis(s.spin * dt, s.axis));
        }
        return true;
    }

    // A stage listener (BattlegroundsModClient, through world(...)).
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || SHARDS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (failed || level == null) {
            SHARDS.clear();
            return;
        }
        long now = System.nanoTime();
        float dt = mc.isPaused() ? 0 : Math.min(.05f, (now - last) / 1e9f);
        last = now;
        for (Iterator<Shard> it = SHARDS.iterator(); it.hasNext();) {
            if (!move(it.next(), level, dt)) {
                it.remove();
            }
        }
        Vec3 cam = event.getCamera().getPosition();
        Matrix4fStack view = RenderSystem.getModelViewStack();
        view.pushMatrix();
        view.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        try {
            if (buffers == null) {
                buffers = MultiBufferSource.immediate(new ByteBufferBuilder(1 << 18));
            }
            var out = buffers.getBuffer(RenderType.entityCutoutNoCull(OutfitDefs.WHITE));
            Matrix4f m = new Matrix4f();
            for (Shard s : SHARDS) {
                BRUSH.to(out, LevelRenderer.getLightColor(level, BlockPos.containing(s.x, s.y + .1, s.z)));
                m.translation((float) (s.x - cam.x), (float) (s.y - cam.y), (float) (s.z - cam.z)).rotate(s.turn).scale(Math.min(1, (s.life - s.age) / .35f));
                for (int t = 0; t < s.rgb.length / 3; t++) {
                    BRUSH.tri(m, s.pos, t * 9, s.rgb[t * 3], s.rgb[t * 3 + 1], s.rgb[t * 3 + 2], !s.cloth);
                }
            }
            buffers.endBatch();
        } catch (RuntimeException e) {
            failed = true;
            BattlegroundsMod.LOGGER.error("Drawing the broken pieces of the armour failed; they are off until the game restarts", e);
        } finally {
            RenderSystem.restoreProjectionMatrix();
            view.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
    }
}
