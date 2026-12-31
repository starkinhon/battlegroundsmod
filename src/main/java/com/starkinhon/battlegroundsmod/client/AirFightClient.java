// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import org.lwjgl.glfw.GLFW;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.boss.AirCombat;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.AirFight;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.universe.Flight;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The combat flight on the client (combat/AirFight; forja db-voo-mobs/combate.html, approved by Stark 2026-11-13):
// attack mode (K) on while flying, with someone to fight within reach: locked on them. The camera (the player's own
// turn) stays on them, behind the shoulder; FlightClient steers around them (W closes in, S backs off, A/D circle,
// Space/Shift up and down, Ctrl dodges) and FlightPose stands the body up in the fighting stance.
// K off lets go: the normal flight with the boost, to flee or cross the map.
public final class AirFightClient {
    // Stark 2026-12-02: the lock let go "out of nowhere" with the soul a bit off (a blast threw him past 72 blocks, or the
    // soul backed off for its beam): it keeps the one it has much farther, and finds one again from farther too.
    private static final double REACH = 64;
    private static final double KEEP = 120;
    private static int targetId = -1;
    private static int sent = -2;
    // the ki dash the server asked for (AirFight.MOVE_DASH): at whom, ticks left
    private static int dashTarget = -1;
    private static int dashTicks;
    private static long lastFrame;

    private AirFightClient() {
    }

    // Every client tick from FlightClient, before the flight moves the player: keeps the lock right.
    static void tick(LocalPlayer player, boolean flying) {
        boolean wants = flying && player.getData(ModAttachments.POWER).combat && !player.isSpectator()
                && com.starkinhon.battlegroundsmod.universe.Flight.dbPower(player);
        LivingEntity current = entity(targetId);
        if (!wants) {
            targetId = -1;
        } else if (current == null || !valid(player, current, KEEP) || !targetable(current, true)) {
            LivingEntity best = pick(player);
            targetId = best == null ? -1 : best.getId();
        }
        if (dashTicks > 0) {
            dashTicks--;
        }
        exchangeTick();
        if (sent != targetId) {
            sent = targetId;
            PacketDistributor.sendToServer(new ModPayloads.AirLock(targetId));
        }
    }

    public static void clear() {
        targetId = -1;
        sent = -2;
        dashTicks = 0;
        exTicks = 0;
        camPos = null;
    }

    private static LivingEntity entity(int id) {
        Minecraft minecraft = Minecraft.getInstance();
        if (id < 0 || minecraft.level == null) {
            return null;
        }
        return minecraft.level.getEntity(id) instanceof LivingEntity living ? living : null;
    }

    private static boolean valid(LocalPlayer player, LivingEntity e, double reach) {
        return e.isAlive() && !e.isRemoved() && e != player && !e.isSpectator() && e.distanceToSqr(player) < reach * reach
                && !(e instanceof Player p && p.isCreative()) && Combat.lockable(e)
                && !com.starkinhon.battlegroundsmod.challenge.ArenaParty.clientMate(e);
    }

    private static boolean targetable(LivingEntity living, boolean keep) {
        if (living instanceof SoulBoss soul) {
            return AirCombat.flier(soul);
        }
        if (living instanceof Player other) {
            return FlightClient.flying(other) || Flight.dbPower(other) || (keep && !other.onGround());
        }
        return false;
    }

    // Who to fight: flying Dragon Ball souls or flying/DB players, prioritizing those flying and in front of the aim.
    private static LivingEntity pick(LocalPlayer player) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return null;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (Entity e : minecraft.level.getEntities(player, player.getBoundingBox().inflate(REACH))) {
            if (!(e instanceof LivingEntity living) || !valid(player, living, REACH) || !targetable(living, false)) {
                continue;
            }
            boolean flier = FlightClient.flying(living);
            Vec3 to = living.position().add(0, living.getBbHeight() / 2, 0).subtract(eye);
            double d = to.length();
            double front = d < 1.0E-3 ? 1 : to.scale(1 / d).dot(look);
            double score = d - front * 8 - (flier ? 24 : 0) - (living instanceof SoulBoss ? 6 : 0);
            if (score < bestScore) {
                bestScore = score;
                best = living;
            }
        }
        return best;
    }

    // The one locked on, or null (no combat flight now).
    public static LivingEntity target() {
        return entity(targetId);
    }

    public static boolean active() {
        return target() != null && FlightClient.velocity() != null;
    }

    // ------------------------------------------------------------------ the moves the server asks for

    static void move(int kind, int target, int ticks) {
        if (kind == AirFight.MOVE_DASH) {
            dashTarget = target;
            dashTicks = ticks;
            FlightClient.dashStart();
        } else if (kind == AirFight.MOVE_EXCHANGE) {
            exOther = target;
            exTicks = ticks;
            if (dashTicks > 0) {
                FlightClient.dashEnd();
            }
            dashTicks = 0;
        } else if (kind == AirFight.MOVE_STOP) {
            if (dashTicks > 0) {
                FlightClient.dashEnd();
            }
            dashTicks = 0;
        }
    }

    // The ki dash's target while it flies, or null.
    public static LivingEntity dashing() {
        return dashTicks > 0 ? entity(dashTarget) : null;
    }

    // ------------------------------------------------------------------ the camera: the approved page's, line by line

    // Stark's 3rd play (2026-11-13): "a prévia tá tão mais fluida... recria a prévia dentro do jogo". The page never
    // turned the player's aim: its locked camera is its own, behind the player on the player-target line, over the
    // shoulder, opening to the side when close so the player never covers the target, looking between the two
    // (placeCam, camKey 'jogador' + combatOn). The player itself just faces the target (look.yaw = the line).
    private static Vec3 camPos, camLook;
    // the punch exchange (AirFight.MOVE_EXCHANGE): seen from below and from the side, like the page's EX camera
    private static int exOther = -1;
    private static int exTicks;
    private static Vec3 exDir;

    private static boolean cutscene(Minecraft mc) {
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(true);
        return com.starkinhon.battlegroundsmod.client.fx.DuelScene.cutscene() || com.starkinhon.battlegroundsmod.client.fx.ShenlongScene.cutscene()
                || com.starkinhon.battlegroundsmod.client.fx.ClashFx.cutscene() || com.starkinhon.battlegroundsmod.client.fx.SurraFx.cinema()
                || com.starkinhon.battlegroundsmod.client.fx.SukunaDomainScene.cutscene() || com.starkinhon.battlegroundsmod.client.fx.ShrineOpenScene.cutscene() || com.starkinhon.battlegroundsmod.client.cutscene.CutscenePlayer.active()
                || HakaiCutscene.active() || EsferaCutscene.active() || GrabCutscene.active() || BopCutscene.active()
                || ShoulderCutscene.active() || FaceCutscene.shot(partial) != null || CutsceneHud.hidden();
    }

    public static void onKey(InputEvent.Key event) {
        if (!active() || event.getAction() != GLFW.GLFW_PRESS && event.getAction() != GLFW.GLFW_REPEAT) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) {
            return;
        }
        var slots = mc.options.keyHotbarSlots;
        for (int i = 0; i < 3 && i < slots.length; i++) {
            if (slots[i].matches(event.getKey(), event.getScanCode())) {
                while (slots[i].consumeClick()) {
                    // keep current hotbar slot
                }
                if (event.getAction() == GLFW.GLFW_PRESS) {
                    sendHotbarMove(i);
                }
            }
        }
    }

    public static void tickPre(ClientTickEvent.Pre event) {
        if (!active()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) {
            return;
        }
        var slots = mc.options.keyHotbarSlots;
        for (int i = 0; i < 3 && i < slots.length; i++) {
            while (slots[i].consumeClick()) {
                sendHotbarMove(i);
            }
        }
    }

    public static boolean barrageKeyHeld() {
        Minecraft mc = Minecraft.getInstance();
        return active() && mc.screen == null && mc.options.keyHotbarSlots.length > 2 && mc.options.keyHotbarSlots[2].isDown();
    }

    private static void sendHotbarMove(int index) {
        int slot = switch (index) {
            case 0 -> PowerData.SLOT_DASH_ATTACK;
            case 1 -> PowerData.SLOT_STRONG;
            case 2 -> PowerData.SLOT_BARRAGE;
            default -> -1;
        };
        if (slot >= 0) {
            if (index == 2) {
                BaseAttacks.holdKey(true);
            }
            PacketDistributor.sendToServer(new ModPayloads.UseAbility(slot));
        }
    }

    // The player faces the target (the aim of every skill goes there too, and the guard covers that side); aiming a throw,
    // the view the mouse turns.
    private static void look(LocalPlayer player, LivingEntity t, float partial) {
        float yaw, pitch;
        if (AirDuelClient.aiming()) {
            if (!wasAiming) {
                wasAiming = true;
                ShoulderSurfingUlt.pitch(player.getXRot());
                ShoulderSurfingUlt.yaw(player.getYRot());
            }
            float[] view = ShoulderSurfingUlt.view();
            if (view == null) {
                return;     // the mouse turns the player itself
            }
            yaw = view[1];
            pitch = view[0];
        } else {
            wasAiming = false;
            Vec3 dv = t.getPosition(partial).add(0, t.getBbHeight() * 0.55, 0).subtract(player.getPosition(partial).add(0, 1.6, 0));
            if (dv.lengthSqr() < 0.04) {
                return;
            }
            yaw = (float) (Mth.atan2(-dv.x, dv.z) * Mth.RAD_TO_DEG);
            pitch = Mth.clamp((float) (-Mth.atan2(dv.y, dv.horizontalDistance()) * Mth.RAD_TO_DEG), -80, 80);
        }
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.yRotO = yaw;
        player.xRotO = pitch;
        player.setYHeadRot(yaw);
        player.yHeadRotO = yaw;
    }

    private static boolean wasAiming;

    // Right before the player's place and look go to the server (LocalPlayerMixin). Shoulder Surfing puts its own look back
    // every tick, so the server never knew who the player was facing and the guard only held blows from one side.
    public static void beforeSend(LocalPlayer player) {
        LivingEntity t = active() && !cutscene(Minecraft.getInstance()) ? target() : null;
        if (t != null) {
            look(player, t, 1);
        }
    }

    public static void onFrame(RenderFrameEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (cutscene(minecraft)) {
            // a cutscene has the camera (the lock must not turn the player under it)
            camPos = null;
            lastFrame = System.nanoTime();
            return;
        }
        long now = System.nanoTime();
        float dt = lastFrame == 0 ? 0.016f : (float) Mth.clamp((now - lastFrame) / 1.0E9, 0, 0.1);
        lastFrame = now;
        if (player == null || minecraft.isPaused() || !active()) {
            camPos = null;
            return;
        }
        LivingEntity t = target();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 head = player.getPosition(partial).add(0, 1.6, 0);
        Vec3 mc = t.getPosition(partial).add(0, t.getBbHeight() * 0.55, 0);
        // someone by the ankles: the view is free, the throw goes where it points
        boolean aiming = AirDuelClient.aiming();
        look(player, t, partial);
        if (aiming) {
            mc = head.add(player.getViewVector(partial).scale(9));
        }
        Vec3 dv = mc.subtract(head);
        double dl = dv.length(), hz = Math.sqrt(dv.x * dv.x + dv.z * dv.z);
        Vec3 want, at;
        LivingEntity other = exTicks > 0 ? entity(exOther) : null;
        if (other != null) {
            Vec3 c = head.add(other.getPosition(partial).add(0, 1, 0)).scale(0.5);
            if (exDir == null) {
                Vec3 line = other.position().subtract(player.position());
                Vec3 side = new Vec3(-line.z, 0, line.x);
                exDir = side.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : side.normalize();
                if (camPos != null && camPos.subtract(c).dot(exDir) < 0) {
                    exDir = exDir.scale(-1);
                }
            }
            want = c.add(exDir.scale(24));
            want = new Vec3(want.x, c.y - 8, want.z);
            at = c;
        } else {
            exDir = null;
            Vec3 flat = hz > 0.8 ? new Vec3(dv.x / hz, 0, dv.z / hz) : Vec3.directionFromRotation(0, player.getYRot());
            Vec3 right = new Vec3(-flat.z, 0, flat.x);
            // exactly the page's numbers (Stark 2026-11-13: "copia exatamente a prévia")
            double el = Mth.clamp(Math.atan2(dv.y, Math.max(hz, 0.01)), -0.5, 0.5);
            Vec3 back = flat.scale(Math.cos(el)).add(0, Math.sin(el), 0);
            double side = 1.3 + 1.6 * Mth.clamp((7 - dl) / 5, 0, 1);
            want = head.add(back.scale(-5.4)).add(0, 0.9, 0).add(right.scale(-side));
            at = head.lerp(mc, Mth.clamp(1 - 2.5 / Math.max(dl, 0.1), 0.45, 0.8));
        }
        if (camPos == null) {
            camPos = want;
            camLook = at;
        }
        // eased in and never faster than 72 b/s: a blow flying round someone's back doesn't whip the view about
        Vec3 pan = camPos.lerp(want, 1 - Math.exp(-(other != null ? 4 : 9) * dt)).subtract(camPos);
        double most = Math.max(72, camPos.distanceTo(want) * 6) * dt;
        camPos = camPos.add(pan.length() > most ? pan.scale(most / pan.length()) : pan);
        camLook = camLook.lerp(at, 1 - Math.exp(-14 * dt));
        // never inside a block: pulled in towards the player's head
        if (minecraft.level != null) {
            var hit = minecraft.level.clip(new net.minecraft.world.level.ClipContext(head, camPos,
                    net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, player));
            if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
                camPos = hit.getLocation().add(head.subtract(hit.getLocation()).normalize().scale(0.3));
            }
        }
    }

    // The locked camera for CameraMixin, or null (vanilla camera).
    public static FaceCutscene.Shot shot() {
        if (camPos == null || camLook == null || !active()) {
            return null;
        }
        Vec3 d = camLook.subtract(camPos);
        double h = Math.sqrt(d.x * d.x + d.z * d.z);
        if (d.lengthSqr() < 1.0E-4) {
            return null;
        }
        float yaw = (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG);
        float pitch = (float) (-Mth.atan2(d.y, h) * Mth.RAD_TO_DEG);
        return new FaceCutscene.Shot(camPos, yaw, pitch);
    }

    // Client tick: the exchange camera runs down.
    static void exchangeTick() {
        if (exTicks > 0) {
            exTicks--;
        }
    }

    // Others: whether that player flies in the combat stance (Flight.COMBAT from the server).
    public static boolean combat(LivingEntity entity) {
        if (entity == Minecraft.getInstance().player) {
            return active();
        }
        return (FlightClient.state(entity) & Flight.COMBAT) != 0;
    }
}
