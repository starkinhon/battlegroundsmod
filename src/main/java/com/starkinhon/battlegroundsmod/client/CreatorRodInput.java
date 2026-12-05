// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.starkinhon.battlegroundsmod.item.CreatorRodItem;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// Holding a creator rod (item/CreatorRodItem), the left, right and middle clicks are the rod's and nothing else: no
// punch in combat mode, no block broken or placed, no pick block. The mob under the crosshair up to 64 blocks away (a
// boss across the arena too) goes to the server, which does the rest (fight/CreatorRods). Registered at HIGHEST, so
// the punch and the other click listeners never see a click the rod took.
public final class CreatorRodInput {
    private static final double RANGE = 64;
    // A held button repeats (right click every 4 ticks): only a new press counts.
    private static final long[] LAST = new long[3];

    private CreatorRodInput() {
    }

    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getHand() != InteractionHand.MAIN_HAND || !holding(minecraft)) {
            return;
        }
        event.setCanceled(true);
        int button = event.isAttack() ? 0 : event.isUseItem() ? 1 : 2;
        event.setSwingHand(click(minecraft, button) && button != 2);
    }

    // Vanilla only fires the middle click's event with a block or a mob in reach: the rod's middle click (start the team
    // fight) has to work looking at the sky, so it is taken here, before the keys are handled, and never picks a block.
    public static void tick(ClientTickEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null || !holding(minecraft)) {
            return;
        }
        boolean pressed = false;
        while (minecraft.options.keyPickItem.consumeClick()) {
            pressed = true;
        }
        if (pressed) {
            click(minecraft, 2);
        }
    }

    private static boolean holding(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        return player != null && minecraft.level != null && player.getMainHandItem().getItem() instanceof CreatorRodItem;
    }

    // Sends the click; false when it is a held button repeating.
    private static boolean click(Minecraft minecraft, int button) {
        long now = minecraft.level.getGameTime();
        long last = LAST[button];
        LAST[button] = now;
        if (now - last <= 5 && now >= last) {
            return false;
        }
        Entity target = aimed(minecraft.player);
        PacketDistributor.sendToServer(new ModPayloads.CreatorRodClick(button, target != null ? target.getId() : -1));
        return true;
    }

    private static Entity aimed(LocalPlayer player) {
        Vec3 eye = player.getEyePosition(1f);
        Vec3 look = player.getViewVector(1f);
        Vec3 end = eye.add(look.scale(RANGE));
        HitResult block = player.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (block.getType() != HitResult.Type.MISS) {
            end = block.getLocation();
        }
        AABB box = player.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(1);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end, box,
                entity -> entity instanceof LivingEntity && entity != player && !entity.isSpectator() && entity.isPickable(),
                eye.distanceToSqr(end));
        return hit != null ? hit.getEntity() : null;
    }
}
