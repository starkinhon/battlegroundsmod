// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.List;

import com.starkinhon.battlegroundsmod.client.ui.IdlePoses;
import com.starkinhon.battlegroundsmod.client.ui.SkinDraw;
import com.starkinhon.battlegroundsmod.client.x1.Conversa;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.Util;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// The talk scene with an NPC: right click on an NPC (npc/Talks) stops the player, the camera goes to their shoulder and the
// two look at each other while the NPC gestures. What is on the screen is x1/Conversa.
public final class TalkScreen {
    private TalkScreen() {
    }

    public static Component parse(String json) {
        Minecraft mc = Minecraft.getInstance();
        if (json == null || json.isEmpty() || mc.level == null) {
            return Component.empty();
        }
        try {
            Component c = Component.Serializer.fromJson(json, mc.level.registryAccess());
            return c == null ? Component.empty() : c;
        } catch (RuntimeException e) {
            return Component.literal(json);
        }
    }

    // ---------------------------------------------------------------- from the server

    public static void open(ModPayloads.OpenTalk payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.level.getEntity(payload.npc()) == null) {
            return;
        }
        if (mc.screen != null && !(mc.screen instanceof Conversa)) {
            return;
        }
        camStart(payload.npc());
        // the one it takes the place of lets the camera go
        Conversa c = new Conversa(payload);
        trocando = true;
        mc.setScreen(c);
        trocando = false;
    }

    public static void reply(List<String> lines, boolean accepted) {
        if (Minecraft.getInstance().screen instanceof Conversa c) {
            c.responde(lines, accepted);
        }
    }

    // From the talk itself: whether the line is still being typed, and its end.
    public static void fala(boolean sim) {
        talkingNow = sim;
    }

    public static void para() {
        if (!trocando) {
            camFinish();
        }
        talkingNow = false;
    }

    private static boolean trocando;

    // ---------------------------------------------------------------- the camera on the player's shoulder

    private static final double BACK = 1.75, SIDE = 0.62, UP = 0.12, IN = 0.45, OUT = 0.35;
    private static int camNpc = -1;
    private static long camIn, camOut = -1;
    private static boolean talkingNow;

    public static boolean active() {
        return camNpc >= 0;
    }

    private static void camStart(int npc) {
        Minecraft mc = Minecraft.getInstance();
        if (camNpc < 0) {
            CutsceneCamera.begin("talk");
            camIn = Util.getMillis();
        }
        camNpc = npc;
        camOut = -1;
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        mc.options.hideGui = true;
    }

    // A cut back to the player's own view: a glide out passed through their head (the face filled the screen).
    private static void camFinish() {
        if (camNpc >= 0) {
            camNpc = -1;
            camOut = -1;
            CutsceneCamera.end("talk");
        }
    }

    public static void clear() {
        talkingNow = false;
        camFinish();
    }

    // Behind the player's right shoulder, looking past them at the NPC (a bit left of the middle), pushing in slowly.
    public static FaceCutscene.Shot shot(float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (camNpc < 0) {
            return null;
        }
        Entity npc = mc.level == null ? null : mc.level.getEntity(camNpc);
        LocalPlayer p = mc.player;
        if (npc == null || p == null) {
            camFinish();
            return null;
        }
        long now = Util.getMillis();
        double tin = (now - camIn) / 1000.0;
        double blend = smooth(tin / IN);
        if (camOut >= 0) {
            double to = (now - camOut) / 1000.0;
            if (to >= OUT) {
                camFinish();
                return null;
            }
            blend = Math.min(blend, 1 - smooth(to / OUT));
        }
        Vec3 eyes = p.getEyePosition(partialTick);
        Vec3 face = npc.getPosition(partialTick).add(0, npc.getBbHeight() * 0.62, 0);
        // Keep the player's body/head steady toward the NPC so camera mods (e.g. Shoulder Surfing) don't jitter them.
        Vec3 toNpc = face.subtract(eyes);
        if (toNpc.lengthSqr() > 1.0E-4) {
            float faceYaw = (float) (Mth.atan2(-toNpc.x, toNpc.z) * Mth.RAD_TO_DEG);
            p.setYRot(faceYaw);
            p.yRotO = faceYaw;
            p.setYHeadRot(faceYaw);
            p.yHeadRotO = faceYaw;
            p.yBodyRot = faceYaw;
            p.yBodyRotO = faceYaw;
        }
        Vec3 flat = new Vec3(face.x - eyes.x, 0, face.z - eyes.z);
        flat = flat.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0, p.getViewYRot(partialTick)) : flat.normalize();
        Vec3 right = new Vec3(-flat.z, 0, flat.x);
        double push = 0.12 * smooth(tin / 6);
        Vec3 want = eyes.subtract(flat.scale(BACK - push)).add(right.scale(SIDE)).add(0, UP, 0);
        // not inside a wall (the Kame House, Capsule Corp): stop short of it
        var hit = mc.level.clip(new ClipContext(eyes, want, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p));
        Vec3 position = want;
        if (hit.getType() != HitResult.Type.MISS) {
            Vec3 d = want.subtract(eyes);
            double len = d.length();
            position = eyes.add(d.scale(Math.max(0.2, (hit.getLocation().distanceTo(eyes) - 0.25)) / Math.max(1.0E-4, len)));
        }
        Vec3 aim = face.add(right.scale(0.35));
        Vec3 look = aim.subtract(position);
        float yaw = (float) (Mth.atan2(look.z, look.x) * Mth.RAD_TO_DEG) - 90;
        float pitch = (float) (-Mth.atan2(look.y, look.horizontalDistance()) * Mth.RAD_TO_DEG);
        if (blend < 1) {
            // from beside the head, not from inside it (the eyes): the glide never crosses the player's face
            Vec3 own = eyes.subtract(flat.scale(0.45)).add(right.scale(SIDE)).add(0, UP, 0);
            float ownYaw = p.getViewYRot(partialTick), ownPitch = p.getViewXRot(partialTick);
            position = own.lerp(position, blend);
            yaw = ownYaw + (float) (Mth.wrapDegrees(yaw - ownYaw) * blend);
            pitch = (float) Mth.lerp(blend, ownPitch, pitch);
        }
        return new FaceCutscene.Shot(position, yaw, pitch);
    }

    private static double smooth(double x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    // The NPC's arms in the scene (client/NpcRenderer): the preview's gestures while its line types, its still pose
    // after; null when it is not the one talking. {right xRot, right zRot, left xRot, left zRot}
    public static float[] gesture(int entityId, float ageInTicks) {
        if (camNpc < 0 || camOut >= 0 || entityId != camNpc) {
            return null;
        }
        float u = (ageInTicks / 20f / 2.4f) % 1f;
        SkinDraw.Pose pose = IdlePoses.talking(u, talkingNow);
        return new float[] {pose.rarm[0], -pose.rarm[1], pose.larm[0], -pose.larm[1]};
    }
}
