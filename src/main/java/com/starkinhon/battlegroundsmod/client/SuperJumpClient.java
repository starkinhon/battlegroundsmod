// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.starkinhon.battlegroundsmod.movement.Movement;
import com.starkinhon.battlegroundsmod.movement.SuperJump;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The keys of the charged super jump (movement/SuperJump): crouched (Shift) on the ground, press and hold the jump key
// (Space) to charge; let go to jump. Minecraft's own jump is held back while charging (and until Space is let go after
// a dropped charge, so it never hops by itself); a tap shorter than SuperJump.MIN_CHARGE gives the normal jump on
// release. The charge shows on the charge bar beside the stamina (ChargeBar). Runs from MovementInput before the
// dodges. Only standing still (no move key): walking, Shift + Space is still the dodge or the normal jump; a move key
// pressed while charging drops the charge.
public final class SuperJumpClient {
    // Ticks charged so far, or -1 when not charging.
    private static int charge = -1;
    // Space is held back from Minecraft until it is let go (a dropped charge).
    private static boolean swallow = false;
    // Release of a tap: Minecraft's normal jump on this tick.
    private static boolean tapJump = false;
    // On the way up: the Y the jump is aimed at (NaN when not rising) and how long the body has waited under a ceiling
    // the server is tearing through.
    private static double top = Double.NaN;
    private static int holdTicks = 0;
    // A ceiling that doesn't break in this long (a tough block, destruction off, a slow connection): the jump ends there.
    private static final int HOLD_MAX = 20;

    private SuperJumpClient() {
    }

    // How full the charge is (0 to 1) for the charge bar, or -1 when not charging.
    public static float progress() {
        LocalPlayer player = Minecraft.getInstance().player;
        // not during the first ticks: a tap is the normal jump and shouldn't flash the bar
        if (charge < SuperJump.MIN_CHARGE || player == null) {
            return -1;
        }
        return SuperJump.progress(SuperJump.tier(player), charge);
    }

    // Called by MovementInput each tick before the player ticks. pressed: Space went down this tick. Returns true when
    // the jump key belongs to the super jump this tick (no dodge, no air jump from it).
    public static boolean tick(LocalPlayer player, boolean pressed) {
        Minecraft minecraft = Minecraft.getInstance();
        Options options = minecraft.options;
        boolean jump = options.keyJump.isDown();
        boolean shift = options.keyShift.isDown();
        if (!jump) {
            swallow = false;
        }
        rise(player);
        if (charge < 0) {
            if (pressed && shift && !moving(options) && minecraft.screen == null && ready(player)) {
                charge = 0;
                PacketDistributor.sendToServer(new ModPayloads.SuperJumpCharge(true));
                return true;
            }
            return swallow;
        }
        // letting go of Shift once the charge started doesn't drop it (Stark 2026-12-04: Shift let go before or together
        // with Space cancelled the jump): the jump goes when Space is let go
        boolean keep = minecraft.screen == null && !moving(options) && SuperJump.canCharge(player) && !player.getAbilities().flying;
        if (!keep) {
            drop();
            return true;
        }
        if (jump) {
            charge++;
            return true;
        }
        // let go
        int ticks = charge;
        charge = -1;
        if (ticks < SuperJump.MIN_CHARGE) {
            PacketDistributor.sendToServer(new ModPayloads.SuperJumpCharge(false));
            tapJump = true;
            return true;
        }
        launch(player, ticks);
        return true;
    }

    // On the way up: a ceiling in the way holds the body under it (no fall) while the server breaks it, then the jump goes
    // on to the same height (SuperJump tears the shaft).
    private static void rise(LocalPlayer player) {
        if (Double.isNaN(top)) {
            return;
        }
        Vec3 v = player.getDeltaMovement();
        double left = top - player.getY();
        if (!player.isAlive() || player.onGround() && holdTicks == 0 && v.y <= 0 || player.isInWater() || player.getAbilities().flying || left < 1) {
            top = Double.NaN;
            holdTicks = 0;
            return;
        }
        boolean blocked = !player.level().noCollision(player, player.getBoundingBox().move(0, 0.35, 0));
        // the head hit a layer the server hadn't broken yet: the collision took all the speed away, which isn't the top
        // of the jump (Stark 2026-12-04: it hit the ceiling in the first blocks and fell back while the shaft went on)
        boolean bumped = player.verticalCollision && !player.verticalCollisionBelow;
        if (bumped && !blocked) {
            holdTicks = 0;
            player.setDeltaMovement(v.x, SuperJump.velocityFor(left), v.z);
            player.resetFallDistance();
            return;
        }
        if (blocked) {
            if (++holdTicks > HOLD_MAX) {
                top = Double.NaN;
                holdTicks = 0;
                return;
            }
            // pressed against the ceiling, not falling
            player.setDeltaMovement(v.x, 0, v.z);
            player.resetFallDistance();
            return;
        }
        if (holdTicks > 0) {
            // the way is open again: on to the same height
            holdTicks = 0;
            player.setDeltaMovement(v.x, SuperJump.velocityFor(left), v.z);
            return;
        }
        if (v.y <= 0) {
            // the top of the jump
            top = Double.NaN;
        }
    }

    // Standing still: the super jump only charges with no move key held (Stark 2026-12-04: "super pulo só vai se vc
    // tiver parado"), so walking + Space is always the dodge or the normal jump, crouched or not.
    private static boolean moving(Options options) {
        return options.keyUp.isDown() || options.keyDown.isDown() || options.keyLeft.isDown() || options.keyRight.isDown();
    }

    private static boolean ready(LocalPlayer player) {
        return SuperJump.canCharge(player) && !player.getAbilities().flying
                && player.level().getGameTime() >= Movement.data(player).superJumpReadyAt;
    }

    private static void launch(LocalPlayer player, int ticks) {
        double height = SuperJump.height(SuperJump.tier(player), ticks);
        Vec3 v = player.getDeltaMovement();
        player.setDeltaMovement(v.x, SuperJump.velocityFor(height), v.z);
        top = player.getY() + height;
        holdTicks = 0;
        player.setOnGround(false);
        player.resetFallDistance();
        Movement.data(player).superJumpReadyAt = player.level().getGameTime() + SuperJump.COOLDOWN;
        // the air jump stays for the way up (to steer); landing gives it back as always
        PacketDistributor.sendToServer(new ModPayloads.SuperJumpLaunch(ticks));
    }

    // The charge broke (stood up, left the ground, got stunned, a menu opened): nothing happens and Space stays held
    // back until it is let go.
    private static void drop() {
        charge = -1;
        swallow = true;
        PacketDistributor.sendToServer(new ModPayloads.SuperJumpCharge(false));
    }

    // Minecraft's jump: off while charging or held back, on for the one tick of a released tap.
    public static void onMovementInput(MovementInputUpdateEvent event) {
        Input in = event.getInput();
        if (tapJump) {
            tapJump = false;
            in.jumping = true;
            return;
        }
        if (charge >= 0 || swallow) {
            in.jumping = false;
        }
    }

    public static void reset() {
        top = Double.NaN;
        holdTicks = 0;
        charge = -1;
        swallow = false;
        tapJump = false;
    }
}
