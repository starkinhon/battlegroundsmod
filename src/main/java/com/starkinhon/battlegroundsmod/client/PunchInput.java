// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.CombatMode;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.skill.ComboSpec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// In combat mode, left click with an empty hand throws the next punch of the combo, also into the air (vanilla only
// attacks when the crosshair is on someone). Out of combat mode left click is vanilla. The server picks the target (the
// body's aim, Melee.closestInFront), never the crosshair's block.
// Combat mode never mines (Stark 2026-12-03): with Shoulder Surfing the crosshair often sits on a flower, the grass or
// the ground right under the opponent, and that click (or holding it) used to break the block and throw no punch.
// Holding the click keeps the combo going while someone is in front (tick), like the old held click on a block did.
public final class PunchInput {
    // A held click repeats once it has been down this long (a normal click is shorter, so it is never counted twice).
    private static final int HOLD_REPEAT_AFTER = 6;
    // Set by MinecraftAttackMixin while vanilla's continueAttack runs: the event then comes from a held click on a
    // block, not a new click.
    public static boolean continuing = false;
    private static int heldTicks = 0;

    private PunchInput() {
    }

    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        // riding the dragon: the left click is its fire, whatever the hand holds (animal/dbmob/DbMob.rideFire)
        if (event.isAttack() && player != null && player.getVehicle() instanceof com.starkinhon.battlegroundsmod.animal.dbmob.DbMob dragon
                && dragon.isDragon() && dragon.getControllingPassenger() == player) {
            event.setCanceled(true);
            event.setSwingHand(false);
            PacketDistributor.sendToServer(new ModPayloads.Punch(false));
            return;
        }
        // flying the Vimana: the click is its guns, held too (client/VimanaView)
        // (riding Jinwoo's Kaisel or Tank: the same)
        if (player != null && (player.getVehicle() instanceof com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Vimana
                || player.getVehicle() instanceof com.starkinhon.battlegroundsmod.power.powers.jinwoo.SombraEntity)) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        // Todo in combat mode, Nanami with his cleaver: the use button is the Z (Keybinds.zShortcut), never a block placed or
        // an item used
        if (event.isUseItem() && Keybinds.zShortcut(minecraft)) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        if (!event.isAttack() || event.getHand() != InteractionHand.MAIN_HAND || !punching(player)) {
            return;
        }
        // Never a block broken in combat mode, whatever the crosshair is on.
        event.setCanceled(true);
        event.setSwingHand(false);
        if (continuing) {
            // vanilla's held click on a block (every tick): the repeat is tick's job
            return;
        }
        PacketDistributor.sendToServer(new ModPayloads.Punch(false));
    }

    // After the vanilla keys: a click held down keeps throwing the next punch while someone is in front. The server only
    // takes it near the end of the current hit (Melee.punch, bufferTicks), so the combo keeps its normal pace.
    public static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        boolean held = player != null && minecraft.screen == null && minecraft.mouseHandler.isMouseGrabbed()
                && minecraft.options.keyAttack.isDown() && punching(player) && !player.isUsingItem() && !player.isPassenger()
                && !InoClient.piloting() && !CombatInput.guarding();
        if (!held) {
            heldTicks = 0;
            return;
        }
        heldTicks++;
        if (heldTicks > HOLD_REPEAT_AFTER && someoneAhead(player)) {
            PacketDistributor.sendToServer(new ModPayloads.Punch(false));
        }
    }

    // Left click is the punch: combat mode on, a fighter, nothing in hand that has its own left click.
    private static boolean punching(LocalPlayer player) {
        return player != null && !player.isSpectator() && CombatMode.freeHand(player) && CombatMode.fighter(player)
                && player.getData(ModAttachments.POWER).combat;
    }

    private static boolean someoneAhead(LocalPlayer player) {
        ComboSpec spec = ComboSpec.get();
        double range = Math.max(spec.alcance(), spec.passo().distanciaMax());
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        for (Entity entity : player.level().getEntities(player, player.getBoundingBox().inflate(range + 1))) {
            if (!(entity instanceof LivingEntity living) || !living.isAlive() || living.isSpectator()) {
                continue;
            }
            Vec3 to = entity.position().add(0, entity.getBbHeight() / 2, 0).subtract(eye);
            if (to.length() <= range + entity.getBbWidth() && to.normalize().dot(look) >= spec.passo().cone()) {
                return true;
            }
        }
        return false;
    }
}
