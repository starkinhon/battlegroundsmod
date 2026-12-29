// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.skill.DestructionBopSpec;

import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

// Bills' Destruction Bop, seen by the two fighters only: a low side shot of the freeze and the flick, pulling back and
// tilting up as the target flies, up beside them in the air while Bills comes back behind them, a close shot of his
// hand slowly reaching their shoulder, then a cut to a wide side shot of the diagonal fall and a backed-off view of
// the hole. Measured from where the target stood, with z from Bills towards it.
public final class BopCutscene {
    private static final double BAR_HEIGHT = 0.11;

    private static int casterId = -1;
    private static int targetId = -1;
    private static DestructionBopSpec spec;
    private static int end;
    private static int age;
    private static Vec3 origin = Vec3.ZERO;
    private static Vec3 forward = new Vec3(0, 0, 1);
    private static Vec3 high = Vec3.ZERO;
    private static Vec3 hole = Vec3.ZERO;
    private static int lockTicks;
    private static boolean lockFacing;
    private static float lockYaw;

    private BopCutscene() {
    }

    public static void start(ModPayloads.BopCutscene move) {
        Minecraft minecraft = Minecraft.getInstance();
        DestructionBopSpec next = DestructionBopSpec.get(move.awakened());
        Entity casterEntity = minecraft.level == null ? null : minecraft.level.getEntity(move.casterId());
        Entity targetEntity = minecraft.level == null ? null : minecraft.level.getEntity(move.targetId());
        if (!next.cutscene().ativa() || casterEntity == null || targetEntity == null) {
            return;
        }
        if (casterId < 0) {
            CutsceneCamera.begin("bop");
        }
        casterId = move.casterId();
        targetId = move.targetId();
        spec = next;
        end = move.endTick();
        age = 0;
        // The server's own spots: here both entities may still be gliding from where they were.
        origin = move.origin();
        forward = move.forward();
        high = move.high();
        hole = move.ground();
        minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        minecraft.options.hideGui = true;
    }

    public static boolean active() {
        return casterId >= 0;
    }

    // Whichever cutscene shows it (this one or the Editor de Cutscenes'), the two don't turn with the mouse until it ends,
    // and whoever is hit keeps facing Bills: carried through the air their camera is free, and turning it turned the body
    // everyone sees.
    public static void lockLook(ModPayloads.BopCutscene move) {
        LocalPlayer viewer = Minecraft.getInstance().player;
        lockTicks = move.endTick();
        lockFacing = viewer != null && viewer.getId() == move.targetId();
        lockYaw = (float) (Mth.atan2(move.forward().x, -move.forward().z) * Mth.RAD_TO_DEG);
    }

    private static void tickLook() {
        if (lockTicks <= 0) {
            return;
        }
        lockTicks--;
        LocalPlayer viewer = Minecraft.getInstance().player;
        if (viewer == null || !viewer.isAlive() || !CutsceneCamera.anyOpen()) {
            lockTicks = 0;
        } else if (lockFacing) {
            viewer.setYRot(lockYaw);
            viewer.setXRot(0);
            viewer.setYHeadRot(lockYaw);
            viewer.setYBodyRot(lockYaw);
        }
    }

    public static void tick() {
        tickLook();
        if (casterId < 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || ++age >= end + Math.max(1, spec.cutscene().voltarTicks())
                || minecraft.level.getEntity(casterId) == null || minecraft.level.getEntity(targetId) == null) {
            stop(minecraft);
            return;
        }
        minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
    }

    public static void stop(Minecraft minecraft) {
        lockTicks = 0;
        casterId = -1;
        targetId = -1;
        CutsceneCamera.end("bop");
    }

    // The mouse turns nobody while the cutscene has the camera (this sensitivity makes vanilla's turn exactly zero).
    public static void onTurn(CalculatePlayerTurnEvent event) {
        if (lockTicks > 0) {
            event.setMouseSensitivity(-0.2 / 0.6);
        }
    }

    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (casterId < 0) {
            return;
        }
        Input input = event.getInput();
        input.forwardImpulse = 0;
        input.leftImpulse = 0;
        input.up = input.down = input.left = input.right = false;
        input.jumping = false;
        input.shiftKeyDown = false;
    }

    // x to the left (seen from Bills), y up from the target's feet, z from Bills towards the target.
    private static Vec3 world(double x, double y, double z) {
        Vec3 left = new Vec3(forward.z, 0, -forward.x);
        return origin.add(left.scale(x)).add(0, y, 0).add(forward.scale(z));
    }

    public static FaceCutscene.Shot shot(float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer viewer = minecraft.player;
        Entity target = minecraft.level == null ? null : minecraft.level.getEntity(targetId);
        if (casterId < 0 || target == null || viewer == null) {
            return null;
        }
        double t = age + partialTick;
        Vec3 live = target.getPosition(partialTick).add(0, target.getBbHeight() * 0.5, 0);
        double up = high.y - origin.y;
        int flick = spec.flickTick();
        int vanish = spec.vanishTick();
        int appear = spec.appearTick();
        int close = spec.closeTick();
        int slap = spec.slapTick();
        int ground = spec.groundTick();

        // The freeze and the flick, low from the side.
        Vec3 freezePos = world(3.2, 0.7, -1.4);
        Vec3 freezeLook = world(0, 1.3, -0.5);
        // Pulled back, looking up after them.
        Vec3 risePos = world(7.5, 1.2, -3.5);
        // Up in the air beside them, Bills behind them in the shot.
        Vec3 airPos = world(5, up + 1.2, -2.2);

        Vec3 pos;
        Vec3 look;
        if (t < flick) {
            pos = freezePos;
            look = freezeLook;
        } else if (t < vanish) {
            double k = smooth((t - flick) / 4);
            pos = freezePos.lerp(risePos, k);
            look = freezeLook.lerp(live, k);
        } else if (t < close) {
            double k = smooth((t - vanish) / Math.max(1, appear - vanish + 1));
            pos = risePos.lerp(airPos, k);
            look = live;
        } else if (t < slap) {
            // Close on the hand and the shoulder, from the side, slowly pushing in.
            double k = (t - close) / Math.max(1, slap - close);
            double z = spec.tapa().atras() * 0.5;
            Vec3 shoulder = world(0, up + 1.45, z);
            pos = world(2.1 - 0.7 * k, up + 1.6 - 0.1 * k, z - 0.5);
            look = shoulder;
        } else {
            // Cut wide, from the side of the diagonal, following them down; then backed off over the hole.
            Vec3 left = new Vec3(forward.z, 0, -forward.x);
            Vec3 fallPos = high.lerp(hole, 0.5).add(left.scale(11 + (high.y - hole.y) * 0.4)).add(0, 1.5, 0);
            Vec3 holePos = hole.add(left.scale(7)).add(forward.scale(4)).add(0, 4.5, 0);
            double k = smooth((t - ground) / 10);
            pos = fallPos.lerp(holePos, k);
            look = live.lerp(hole.add(0, 0.3, 0), smooth((t - ground) / 6));
        }
        Vec3 dir = look.subtract(pos);
        float yaw = (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90;
        float pitch = (float) (-Mth.atan2(dir.y, dir.horizontalDistance()) * Mth.RAD_TO_DEG);
        double blend = blend(t);
        if (blend < 1) {
            Vec3 own = viewer.getEyePosition(partialTick);
            float ownYaw = viewer.getViewYRot(partialTick);
            float ownPitch = viewer.getViewXRot(partialTick);
            pos = own.lerp(pos, blend);
            yaw = ownYaw + (float) (Mth.wrapDegrees(yaw - ownYaw) * blend);
            pitch = (float) Mth.lerp(blend, ownPitch, pitch);
        }
        return new FaceCutscene.Shot(pos, yaw, pitch);
    }

    // Cuts straight in, eases back out over voltarTicks.
    private static double blend(double t) {
        return 1 - smooth((t - end) / Math.max(1, spec.cutscene().voltarTicks()));
    }

    public static void renderGui(GuiGraphics graphics, DeltaTracker delta) {
        if (casterId < 0 || !spec.cutscene().barrasPretas()) {
            return;
        }
        double t = age + delta.getGameTimeDeltaPartialTick(false);
        int height = (int) Math.round(graphics.guiHeight() * BAR_HEIGHT * blend(t));
        if (height > 0) {
            graphics.fill(0, 0, graphics.guiWidth(), height, 0xFF000000);
            graphics.fill(0, graphics.guiHeight() - height, graphics.guiWidth(), graphics.guiHeight(), 0xFF000000);
        }
    }

    private static double smooth(double x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }
}
