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
// dodges: Shift + Space on the ground is the super jump, not a dodge.
public final class SuperJumpClient {
    // Ticks charged so far, or -1 when not charging.
    private static int charge = -1;
    // Space is held back from Minecraft until it is let go (a dropped charge).
    private static boolean swallow = false;
    // Release of a tap: Minecraft's normal jump on this tick.
    private static boolean tapJump = false;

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
        if (charge < 0) {
            if (pressed && shift && minecraft.screen == null && ready(player)) {
                charge = 0;
                PacketDistributor.sendToServer(new ModPayloads.SuperJumpCharge(true));
                return true;
            }
            return swallow;
        }
        boolean keep = minecraft.screen == null && shift && SuperJump.canCharge(player) && !player.getAbilities().flying;
        if (!keep) {
            drop();
            return true;
        }
        if (jump) {
            charge++;
            return true;
        }
        // let go
        int held = charge;
        charge = -1;
        if (held < SuperJump.MIN_CHARGE) {
            PacketDistributor.sendToServer(new ModPayloads.SuperJumpCharge(false));
            tapJump = true;
            return true;
        }
        launch(player, held);
        return true;
    }

    private static boolean ready(LocalPlayer player) {
        return SuperJump.canCharge(player) && !player.getAbilities().flying
                && player.level().getGameTime() >= Movement.data(player).superJumpReadyAt;
    }

    private static void launch(LocalPlayer player, int held) {
        double height = SuperJump.height(SuperJump.tier(player), held);
        Vec3 v = player.getDeltaMovement();
        player.setDeltaMovement(v.x, SuperJump.velocityFor(height), v.z);
        player.setOnGround(false);
        player.resetFallDistance();
        Movement.data(player).superJumpReadyAt = player.level().getGameTime() + SuperJump.COOLDOWN;
        // the air jump stays for the way up (to steer); landing gives it back as always
        PacketDistributor.sendToServer(new ModPayloads.SuperJumpLaunch(held));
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
        charge = -1;
        swallow = false;
        tapJump = false;
    }
}
