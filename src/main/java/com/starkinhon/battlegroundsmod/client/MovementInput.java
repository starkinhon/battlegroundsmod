// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.movement.Movement;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.skill.TeleporteSpec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

// Turns the keys into the standard moves: back + jump on the ground is the dodge, jump again in the air is the air
// jump, in combat mode left/right + jump on the ground is the side dodge and the dash key dashes, and a double tap of the
// sprint key (Ctrl) teleports to the target (that one also starts combat mode). Runs before the player ticks, so a dodge replaces the normal jump of that same tick.
// The player is moved here right away and the server is told (see Movement); the teleport is done by the server.
public final class MovementInput {
    private static boolean jumpWasDown = false;
    private static boolean sprintWasDown = false;
    // Holding the dash key repeated its clicks (#127): it dashed again on its own every time the cooldown ran out.
    private static boolean dashWasDown = false;
    private static int lastSprintTap = -100;
    // Creative players toggle flying with a double tap; when the air jump is on in creative, that toggle is undone.
    private static boolean undoFlight = false;
    // The Dragon Ball flight: Minecraft's double tap of jump would switch it off in mid air (a fall); it is put back.
    private static boolean flyingBefore = false;

    private MovementInput() {
    }

    public static void tickPre() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Options options = minecraft.options;
        if (player != null && com.starkinhon.battlegroundsmod.convidado.Convidados.e(player)) {
            // a guest's dashes and jumps are its own mod's, which needs these clicks
            FlightClient.tick(false);
            SuperJumpClient.reset();
            jumpWasDown = options.keyJump.isDown();
            sprintWasDown = options.keySprint.isDown();
            dashWasDown = Keybinds.DASH.isDown();
            return;
        }
        boolean down = options.keyJump.isDown();
        boolean pressed = down && !jumpWasDown;
        jumpWasDown = down;
        // A quick tap can press and release Ctrl between two ticks, which isDown misses, so the key's clicks count too.
        // Holding the key makes the system repeat its clicks (#127), so a click only counts when the key was up the
        // tick before (Stark 2026-11-10: holding Ctrl while flying fired the boost over and over and ate the stamina).
        boolean sprintDown = options.keySprint.isDown();
        boolean sprintTap = sprintDown && !sprintWasDown;
        boolean clicked = false;
        while (options.keySprint.consumeClick()) {
            clicked = true;
        }
        if (clicked && !sprintWasDown) {
            sprintTap = true;
        }
        sprintWasDown = sprintDown;
        boolean dashClicked = false;
        while (Keybinds.DASH.consumeClick()) {
            dashClicked = true;
        }
        boolean dash = dashClicked && !dashWasDown;
        dashWasDown = Keybinds.DASH.isDown();
        if (player == null) {
            FlightClient.tick(false);
            SuperJumpClient.reset();
            return;
        }
        flyingBefore = player.getAbilities().flying;
        Movement.tick(player);
        // The Dragon Ball flight moves the player itself and takes the Ctrl taps for its boost while flying.
        if (FlightClient.tick(sprintTap)) {
            sprintTap = false;
        }
        // Shift + Space on the ground: the charged super jump takes the jump key (no dodge from it)
        boolean superJump = SuperJumpClient.tick(player, pressed);
        if (minecraft.screen != null) {
            return;
        }
        boolean combat = player.getData(ModAttachments.POWER).combat;
        // the teleport turned off in the Experiência do jogador menu (Técnicas tab): Ctrl 2x is just sprinting
        if (sprintTap && com.starkinhon.battlegroundsmod.client.fx.FxConfig.teleport()) {
            if (player.tickCount - lastSprintTap <= TeleporteSpec.get().toquesJanelaTicks()) {
                PacketDistributor.sendToServer(new ModPayloads.Teleport());
                lastSprintTap = -100;
            } else {
                lastSprintTap = player.tickCount;
            }
        }
        if (superJump) {
            return;
        }
        float forward = (options.keyUp.isDown() ? 1 : 0) - (options.keyDown.isDown() ? 1 : 0);
        float strafe = (options.keyLeft.isDown() ? 1 : 0) - (options.keyRight.isDown() ? 1 : 0);
        Movement.Kind kind = null;
        if (dash) {
            kind = Movement.Kind.DASH;
        } else if (pressed && player.onGround()) {
            kind = forward < 0 ? Movement.Kind.ESQUIVA : forward == 0 && strafe != 0 && combat ? Movement.Kind.DESVIO : null;
        } else if (pressed) {
            kind = Movement.Kind.PULO_DUPLO;
        }
        if (kind == null || !Movement.allowed(player, kind, 0)) {
            return;
        }
        player.setDeltaMovement(Movement.velocity(player, kind, forward, strafe));
        Movement.spend(player, kind);
        undoFlight = kind == Movement.Kind.PULO_DUPLO && player.getAbilities().mayfly && !player.getAbilities().flying;
        PacketDistributor.sendToServer(new ModPayloads.UseMovement(kind.ordinal(), forward, strafe));
    }

    public static void tickPost() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (undoFlight && player != null && player.getAbilities().flying) {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
        undoFlight = false;
        if (player != null && flyingBefore && !player.getAbilities().flying && player.getAbilities().mayfly && !player.isCreative()
                && !player.isSpectator() && !player.onGround() && Minecraft.getInstance().options.keyJump.isDown()) {
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
        }
        flyingBefore = false;
    }
}
